-- 02-regole.sql
-- Le regole Q-VIS-01 … Q-VIS-07 che guardano una riga del file, nell'ordine di
-- docs/lavoro-svolto/M1/regole-di-qualita.md, salvo Q-VIS-07 che viene prima di Q-VIS-05. Ogni blocco scrive in `t_esito` una riga per ogni riga del file a cui
-- la regola si applica («vista»):
--   corretta       = la regola ha cambiato un valore; qui nessuna lo fa: le regole delle visite confermano,
--                    segnalano o mandano in quarantena;
--   in_quarantena  = la regola manda la riga in quarantena, con il motivo di `qualita.regola` e il dettaglio.
-- Una riga conta in ogni regola che la riguarda; nel bilancio grezzo = pulito + quarantena conta una volta sola.
-- Q-VIS-03 (stand venduti senza dati) e Q-VIS-04 (fasce senza riga) non guardano una riga del file, ma quello che
-- manca: si contano in 03-scrivi.sql, dopo aver scritto il pulito.
-- Parametro: arcade.soglia_anomalo, la soglia di Q-VIS-02 (10 volte la media dello stand).

-- Q-VIS-01 · scansioni fuori dall'orario degli stand, prima delle 09:00 o dopo la fascia delle 18:00 (quarantena).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-VIS-01', false, true,
       r.motivo || ' — stand «' || x.codice_stand || '», ' || to_char(x.data, 'DD/MM/YYYY') || ' alle ' || to_char(x.ora, 'HH24:MI')
         || ', ' || x.scansioni || ' scansioni'
  FROM t_riga x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-VIS-01' AND (x.ora < time '09:00' OR x.ora > time '18:00');

-- Q-VIS-02 · più di `soglia` volte la media delle altre righe dello stesso stand (quarantena).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-VIS-02', false, true,
       r.motivo || ' — stand «' || x.codice_stand || '», ' || to_char(x.data, 'DD/MM/YYYY') || ' alle ' || to_char(x.ora, 'HH24:MI')
         || ': ' || x.scansioni || ' scansioni, la media delle altre righe dello stand è '
         || replace(to_char(x.media_altre, 'FM999990.0'), '.', ',')
  FROM t_riga x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-VIS-02' AND x.media_altre IS NOT NULL
   AND x.scansioni > current_setting('arcade.soglia_anomalo')::numeric * x.media_altre;

-- Q-VIS-07 · stand che non è nella planimetria o non è venduto nell'edizione (quarantena). Prima di Q-VIS-05,
-- che deve sapere quali righe restano nel pulito.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-VIS-07', false, true,
       r.motivo || ' — stand «' || left(x.codice_stand, 40) || '»'
         || CASE WHEN x.stand_noto THEN ' senza contratto firmato nel ' || current_setting('arcade.anno') ELSE ' non è nella planimetria' END
  FROM t_riga x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-VIS-07' AND NOT (x.stand_noto AND x.stand_venduto);

-- Q-VIS-05 · zero scansioni: è un valore vero, diverso da «nessun dato» (regola, non corregge). Solo le righe che
-- restano nel pulito.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-VIS-05', false, false, NULL FROM t_riga x
 WHERE x.scansioni = 0 AND NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena);

-- Q-VIS-06 · ogni riga è un conteggio orario, non una scansione: il 2025 si carica in pulito.visita_oraria (regola).
INSERT INTO t_esito SELECT numero_riga, 'Q-VIS-06', false, false, NULL FROM t_riga;

-- Le righe che vanno nel pulito.
CREATE TEMP TABLE t_pulita ON COMMIT DROP AS
SELECT x.* FROM t_riga x
 WHERE NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena);
