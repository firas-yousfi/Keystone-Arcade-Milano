-- 03-regole.sql
-- Le regole Q-TOR-01 … Q-TOR-14, nell'ordine di docs/lavoro-svolto/M1/regole-di-qualita.md. Ogni blocco scrive in
-- `t_esito` una riga per ogni lettura a cui la regola si applica («vista»):
--   corretta       = la regola ha cambiato un valore o ha scritto una decisione nel pulito (il formato unico, il tipo
--                    di passaggio); falso quando la regola conferma o segnala soltanto;
--   in_quarantena  = la regola manda la lettura in quarantena, con il motivo di `qualita.regola` e il dettaglio.
-- Una lettura conta in ogni regola che la riguarda; in quarantena si conta una volta sola (04-scrivi.sql).
-- Parametro: arcade.finestra_secondi, la finestra delle doppie letture (Q-TOR-09), 10 secondi se non si cambia.
-- Lo usano in due: l'adattatore dei file (carica.mjs) e l'API per le letture dei varchi (POST /api/ingressi, M7 - T4),
-- che lo porta nel suo pacchetto. Un solo codice per le regole: chi lo cambia prova tutti e due (npm run
-- tornelli:prova -- --tutto e bash api/arcade/prova.sh).

-- Q-TOR-01 · un solo formato (correggi): ogni riga dei due file.
INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-01', true, false, NULL FROM t_lettura;

-- Q-TOR-02 · varco del 2024 con lo spazio → con il trattino (correggi).
INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-02', true, false, NULL FROM t_lettura
 WHERE current_setting('arcade.fonte') = 'tornelli_2024';

-- Q-TOR-03 · esito del 2024 `1`/`0` → accettato sì/no (correggi).
INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-03', true, false, NULL FROM t_lettura
 WHERE current_setting('arcade.fonte') = 'tornelli_2024';

-- Q-TOR-04 · istante del 2025 in UTC → ora italiana dal fuso Europe/Rome (correggi).
INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-04', true, false, NULL FROM t_lettura
 WHERE current_setting('arcade.fonte') = 'tornelli_2025';

-- Q-TOR-06 · codice assente nella biglietteria dello stesso anno (quarantena). Prima di Q-TOR-05 perché Q-TOR-05
-- deve sapere quali rifiutate restano nel pulito. Per l'API vale solo per le letture respinte: un passaggio accettato
-- dal varco conta subito, anche se il biglietto venduto in giornata arriva col file di stasera (risposta del cliente
-- del 26/11). Nei due file storici il file della biglietteria c'è già.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-TOR-06', false, true,
       r.motivo || ' — codice «' || left(x.codice, 40) || '», lettura ' || CASE WHEN x.accettato THEN 'accettata' ELSE 'respinta' END || ' dal varco'
  FROM t_lettura x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-TOR-06' AND NOT x.biglietto_trovato
   AND NOT (x.accettato AND current_setting('arcade.fonte') = 'api');

-- Q-TOR-05 · lettura rifiutata: si salva nel pulito come `rifiutato`, non è un ingresso. Corretta quando arriva nel
-- pulito; quelle con il codice assente stanno solo in quarantena (Q-TOR-06).
INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-05', biglietto_trovato, false, NULL FROM t_lettura WHERE NOT accettato;

-- Q-TOR-07 · lettura accettata di un biglietto giornaliero nel giorno sbagliato (quarantena).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-TOR-07', false, true,
       r.motivo || ' — letto il ' || to_char(x.giorno, 'DD/MM/YYYY') || ', valido il ' || to_char(x.giorno_valido, 'DD/MM/YYYY')
  FROM t_lettura x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-TOR-07' AND x.accettato AND x.biglietto_trovato
   AND x.giorno_valido IS NOT NULL AND x.giorno <> x.giorno_valido;

-- Q-TOR-08 · Business Day fuori dal venerdì mattina (quarantena): non di venerdì, oppure dalle 12:01 in poi.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-TOR-08', false, true,
       r.motivo || ' — letto ' || to_char(x.giorno, 'DD/MM/YYYY') || ' alle ' || to_char(x.ora, 'HH24:MI:SS')
  FROM t_lettura x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-TOR-08' AND x.accettato AND x.biglietto_trovato AND x.codice_tipo = 'business'
   AND (extract(isodow FROM x.giorno) <> 5 OR x.ora >= time '12:01');

-- Le letture accettate che restano (nessuna quarantena; il biglietto c'è, oppure la lettura è dell'API): su queste
-- si decide il passaggio. Finché il biglietto non c'è il tipo non si sa: non è un Family.
CREATE TEMP TABLE t_valida ON COMMIT DROP AS
SELECT x.* FROM t_lettura x
 WHERE x.accettato AND (x.biglietto_trovato OR current_setting('arcade.fonte') = 'api')
   AND NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena);

-- Q-TOR-09 · doppia lettura: stesso codice e stesso varco di una lettura accettata al massimo N secondi prima (N =
-- arcade.finestra_secondi). A parità di istante decide l'ordine delle righe nel file.
CREATE TEMP TABLE t_passaggio ON COMMIT DROP AS
SELECT v.numero_riga,
       v.istante - lag(v.istante) OVER (PARTITION BY v.codice, v.codice_varco ORDER BY v.istante, v.numero_riga)
           <= make_interval(secs => current_setting('arcade.finestra_secondi')::int) AS doppia
  FROM t_valida v;
UPDATE t_passaggio SET doppia = false WHERE doppia IS NULL;
ALTER TABLE t_passaggio ADD PRIMARY KEY (numero_riga);

INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-09', true, false, NULL FROM t_passaggio WHERE doppia;

-- Le letture che non sono doppie, in ordine nel giorno per ogni biglietto: la prima è l'ingresso.
ALTER TABLE t_passaggio ADD COLUMN rango integer, ADD COLUMN tipo_passaggio text;
UPDATE t_passaggio p SET rango = n.rango
  FROM (SELECT v.numero_riga, row_number() OVER (PARTITION BY v.codice, v.giorno ORDER BY v.istante, v.numero_riga) AS rango
          FROM t_valida v JOIN t_passaggio p2 USING (numero_riga) WHERE NOT p2.doppia) n
 WHERE n.numero_riga = p.numero_riga;
UPDATE t_passaggio p SET tipo_passaggio = CASE
        WHEN p.doppia THEN 'doppia_lettura'
        WHEN p.rango = 1 THEN 'ingresso'
        WHEN v.codice_tipo = 'family' AND p.rango <= v.persone THEN 'componente_gruppo'
        ELSE 'rientro' END
  FROM t_valida v WHERE v.numero_riga = p.numero_riga;

-- Q-TOR-10 · rientro di un biglietto non Family: non conta nelle presenze.
INSERT INTO t_esito
SELECT p.numero_riga, 'Q-TOR-10', true, false, NULL FROM t_passaggio p JOIN t_valida v USING (numero_riga)
 WHERE p.rango > 1 AND v.codice_tipo <> 'family';

-- Q-TOR-11 · lettura successiva di un Family: componente del gruppo (una persona) fino a `Persone` letture nel
-- giorno, rientro oltre.
INSERT INTO t_esito
SELECT p.numero_riga, 'Q-TOR-11', true, false, NULL FROM t_passaggio p JOIN t_valida v USING (numero_riga)
 WHERE p.rango > 1 AND v.codice_tipo = 'family';

-- Q-TOR-12 · prima lettura del giorno di un abbonamento: una presenza per giorno (la regola conferma, non corregge).
INSERT INTO t_esito
SELECT p.numero_riga, 'Q-TOR-12', false, false, NULL FROM t_passaggio p JOIN t_valida v USING (numero_riga)
 WHERE p.rango = 1 AND v.codice_tipo = 'abbonamento_3g';

-- Q-TOR-13 · solo ingressi, nessuna uscita: riguarda tutto il file, non cambia niente.
INSERT INTO t_esito SELECT numero_riga, 'Q-TOR-13', false, false, NULL FROM t_lettura;

-- Q-TOR-14 · lettura accettata prima dell'acquisto del biglietto (segnala): l'ingresso resta valido.
INSERT INTO t_esito
SELECT numero_riga, 'Q-TOR-14', false, false, NULL FROM t_valida WHERE istante < data_acquisto;

-- Le letture che nessuna regola manda in quarantena sono il pulito, con il loro tipo di passaggio.
CREATE TEMP TABLE t_pulita ON COMMIT DROP AS
SELECT x.numero_riga, x.codice, x.codice_varco, x.codice_padiglione, x.istante, x.giorno, x.accettato,
       CASE WHEN NOT x.accettato THEN 'rifiutato' ELSE p.tipo_passaggio END AS tipo_passaggio
  FROM t_lettura x
  LEFT JOIN t_passaggio p USING (numero_riga)
 WHERE NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena);
ALTER TABLE t_pulita ADD PRIMARY KEY (numero_riga);
