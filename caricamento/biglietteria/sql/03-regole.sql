-- 03-regole.sql
-- Le regole Q-BIG-01 … Q-BIG-22, una per una, nell'ordine di docs/lavoro-svolto/M1/regole-di-qualita.md.
-- Ogni blocco scrive in `t_esito` una riga per ogni riga del file a cui la regola si applica («vista»):
--   corretta       = la regola ha cambiato un valore o ha scritto una decisione nel pulito;
--                    falso quando la regola conferma soltanto un valore (per esempio il prezzo già netto di EARLY10);
--   in_quarantena  = la regola manda la riga in quarantena (e il motivo è quello della tabella
--                    `qualita.regola`, con il dettaglio della riga).
-- Una riga conta in ogni regola che la riguarda (M1 - T4, «Precedenza»); le righe in quarantena si contano
-- una volta sola nel totale (04-scrivi.sql).
-- Il testo delle regole non sta qui: sta in `qualita.regola` (01-regole-e-tipi.sql).

-- Q-BIG-01 · tipo con il nome 2024 → nome 2025 (correggi). Vista: il tipo è scritto col nome 2024.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-01', true, false, NULL FROM t_riga WHERE tipo_con_nome_2024;

-- Q-BIG-02 · tipo sconosciuto, dopo Q-BIG-01 (quarantena). Il tipo vuoto è del campo obbligatorio (Q-BIG-20).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-BIG-02', false, true, r.motivo || ' — Tipo biglietto «' || left(x.tipo_biglietto, 40) || '»'
FROM t_riga x CROSS JOIN qualita.regola r
WHERE r.codice = 'Q-BIG-02' AND x.codice_tipo IS NULL AND btrim(x.tipo_biglietto) <> '';

-- Q-BIG-03 · fascia vuota → «non indicata», trattata come minore. Prevale Q-BIG-05: per i tipi con
-- titolare adulto la regola è vista ma non corregge.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-03', NOT COALESCE(titolare_adulto, false), false, NULL FROM t_riga WHERE fascia = '';

-- Q-BIG-04 · fascia «famiglia» → trattata come minore.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-04', true, false, NULL FROM t_riga WHERE fascia = 'famiglia';

-- Q-BIG-05 · Business Day e Accredito stampa senza fascia → titolare adulto.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-05', true, false, NULL FROM t_riga WHERE fascia = '' AND titolare_adulto;

-- Q-BIG-06 · la fascia del titolare non è l'età di chi entra: si tiene com'è, la regola non corregge.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-06', false, false, NULL FROM t_riga
WHERE (codice_tipo = 'intero' AND fascia = '8-13') OR (codice_tipo = 'ridotto' AND fascia = '14-17');

-- Q-BIG-07 · provincia scritta con il nome → sigla (correggi). Corretta se il nome si riconosce.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-07', sigla IS NOT NULL, false, NULL FROM t_riga
WHERE provincia <> '' AND provincia !~ '^[A-Z]{2}$';

-- Q-BIG-08 · provincia che non si riconosce, né come sigla né come nome (quarantena).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-BIG-08', false, true, r.motivo || ' — Provincia «' || left(x.provincia, 40) || '»'
FROM t_riga x CROSS JOIN qualita.regola r
WHERE r.codice = 'Q-BIG-08' AND x.provincia <> '' AND x.sigla IS NULL;

-- Q-BIG-09 · provincia vuota → «non indicata» (nel pulito la provincia resta vuota).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-09', true, false, NULL FROM t_riga WHERE provincia = '';

-- Q-BIG-10 · «3 giorni» → abbonamento: il giorno valido resta vuoto, il biglietto vale tutta l'edizione.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-10', true, false, NULL FROM t_riga WHERE giorno_valido = '3 giorni';

-- Q-BIG-11 · giorno valido `gg/mm/aaaa` → data (correggi). Corretta se la data esiste.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-11', giorno IS NOT NULL, false, NULL FROM t_riga
WHERE giorno_valido ~ '^[0-9]{2}/[0-9]{2}/[0-9]{4}$';

-- Q-BIG-12 · data di acquisto `gg/mm/aaaa hh:mm` → istante in ora italiana (correggi).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-12', istante IS NOT NULL, false, NULL FROM t_riga
WHERE data_acquisto ~ '^[0-9]{2}/[0-9]{2}/[0-9]{4} [0-9]{2}:[0-9]{2}$';

-- Q-BIG-13 · prezzo con la virgola → numero con il punto (correggi).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-13', prezzo_eur IS NOT NULL, false, NULL FROM t_riga
WHERE prezzo LIKE '%,%';

-- Q-BIG-14 · EARLY10: il prezzo è già netto, non si riapplica lo sconto (la regola non corregge).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-14', false, false, NULL FROM t_riga WHERE codice_sconto = 'EARLY10';

-- Q-BIG-15 · SCUOLA e STUDENTI: il codice si conserva, il prezzo non cambia (la regola non corregge).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-15', false, false, NULL FROM t_riga WHERE codice_sconto IN ('SCUOLA', 'STUDENTI');

-- Q-BIG-16 · biglietto gratuito con un codice sconto: il codice non ha effetto (la regola non corregge).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-16', false, false, NULL FROM t_riga WHERE prezzo_eur = 0 AND codice_sconto <> '';

-- Q-BIG-17 · Family: `Persone` = 4, le persone sono la somma di `Persone` (la regola non corregge).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-17', false, false, NULL FROM t_riga WHERE codice_tipo = 'family' AND persone_n = 4;

-- Q-BIG-18 · codifica: il file si legge come UTF-8 (il programma si ferma se un byte non lo è). Vista: ogni
-- riga; corretta: la riga ha caratteri non ASCII (per esempio «venerdì»), letti senza sostituzioni.
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-18', con_non_ascii, false, NULL FROM t_riga;

-- Q-BIG-19 · `NA` è Napoli e non un vuoto (la regola non corregge: la colonna si legge come testo).
INSERT INTO t_esito
SELECT numero_riga, 'Q-BIG-19', false, false, NULL FROM t_riga WHERE provincia = 'NA';

-- Q-BIG-20 · campo obbligatorio vuoto (quarantena). Un campo di soli spazi è vuoto.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-BIG-20', false, true, r.motivo || ' — manca: ' || m.campi
FROM t_riga x
CROSS JOIN qualita.regola r
CROSS JOIN LATERAL (
    SELECT string_agg(v.nome, ', ' ORDER BY v.ordine) AS campi
    FROM (VALUES (1, 'ID ordine', x.id_ordine), (2, 'ID biglietto', x.id_biglietto), (3, 'Data acquisto', x.data_acquisto),
                 (4, 'Canale', x.canale), (5, 'Tipo biglietto', x.tipo_biglietto), (6, 'Giorno valido', x.giorno_valido),
                 (7, 'Prezzo', x.prezzo), (8, 'Persone', x.persone)) AS v(ordine, nome, valore)
    WHERE btrim(v.valore) = ''
) m
WHERE r.codice = 'Q-BIG-20' AND m.campi IS NOT NULL;

-- Q-BIG-21 · valore illeggibile o non ammesso (quarantena). Prima si raccolgono i problemi di ogni riga, poi
-- si scrive una riga sola per regola con tutti i dettagli.
CREATE TEMP TABLE t_problema21 ON COMMIT DROP AS
SELECT numero_riga, 1 AS ordine, 'Data acquisto «' || left(data_acquisto, 40) || '»' AS dettaglio
  FROM t_riga WHERE btrim(data_acquisto) <> '' AND istante IS NULL
UNION ALL
SELECT numero_riga, 2, 'Giorno valido «' || left(giorno_valido, 40) || '»'
  FROM t_riga WHERE btrim(giorno_valido) <> '' AND giorno_valido <> '3 giorni' AND giorno IS NULL
UNION ALL
SELECT numero_riga, 3, 'Giorno valido «' || left(giorno_valido, 40) || '» non adatto al tipo'
  FROM t_riga WHERE (validita = 'edizione' AND giorno IS NOT NULL) OR (validita = 'giorno' AND giorno_valido = '3 giorni')
UNION ALL
SELECT numero_riga, 4, 'Prezzo «' || left(prezzo, 40) || '»'
  FROM t_riga WHERE btrim(prezzo) <> '' AND prezzo_eur IS NULL
UNION ALL
SELECT numero_riga, 5, 'Persone «' || left(persone, 40) || '»'
  FROM t_riga WHERE btrim(persone) <> '' AND persone_n IS NULL
UNION ALL
SELECT numero_riga, 6, 'Persone «' || persone || '» diverse da quelle del tipo (' || persone_tipo || ')'
  FROM t_riga WHERE persone_n IS NOT NULL AND persone_tipo IS NOT NULL AND persone_n <> persone_tipo
UNION ALL
SELECT numero_riga, 7, 'Canale «' || left(canale, 40) || '»'
  FROM t_riga WHERE btrim(canale) <> '' AND canale NOT IN ('Online', 'Cassa', 'Rivenditore partner')
UNION ALL
SELECT numero_riga, 8, 'Fascia eta titolare «' || left(fascia, 40) || '»'
  FROM t_riga WHERE fascia <> '' AND fascia NOT IN ('0-7', '8-13', '14-17', '18-24', '25-34', '35-44', '45+', 'famiglia');

INSERT INTO t_esito
SELECT p.numero_riga, 'Q-BIG-21', false, true, r.motivo || ' — ' || string_agg(p.dettaglio, '; ' ORDER BY p.ordine)
FROM t_problema21 p CROSS JOIN qualita.regola r
WHERE r.codice = 'Q-BIG-21'
GROUP BY p.numero_riga, r.motivo;

-- Q-BIG-22 · identificativo ripetuto o ordine incoerente (quarantena). Se un ID biglietto compare in più
-- righe, o un ordine ha dati diversi fra i suoi biglietti, non si sa quale riga è giusta: vanno in
-- quarantena tutte.
CREATE TEMP TABLE t_problema22 ON COMMIT DROP AS
SELECT x.numero_riga, 1 AS ordine, 'ID biglietto presente in ' || d.n || ' righe del file' AS dettaglio
  FROM t_riga x
  JOIN (SELECT id_biglietto, count(*) AS n FROM t_riga WHERE btrim(id_biglietto) <> '' GROUP BY id_biglietto HAVING count(*) > 1) d
    ON d.id_biglietto = x.id_biglietto
UNION ALL
SELECT x.numero_riga, 2, 'ordine con data di acquisto, canale o codice sconto diversi fra i suoi biglietti'
  FROM t_riga x
  JOIN (SELECT id_ordine FROM t_riga WHERE btrim(id_ordine) <> ''
        GROUP BY id_ordine HAVING count(DISTINCT (data_acquisto, canale, codice_sconto)) > 1) d
    ON d.id_ordine = x.id_ordine
UNION ALL
SELECT x.numero_riga, 3, 'ID biglietto già usato nell''edizione ' || o.edizione
  FROM t_riga x
  JOIN pulito.biglietto b ON b.id_biglietto = x.id_biglietto
  JOIN pulito.ordine o ON o.id_ordine = b.id_ordine
 WHERE o.edizione <> current_setting('arcade.anno')::smallint
UNION ALL
SELECT x.numero_riga, 4, 'ID ordine già usato nell''edizione ' || o.edizione
  FROM t_riga x
  JOIN pulito.ordine o ON o.id_ordine = x.id_ordine
 WHERE o.edizione <> current_setting('arcade.anno')::smallint;

INSERT INTO t_esito
SELECT p.numero_riga, 'Q-BIG-22', false, true, r.motivo || ' — ' || string_agg(p.dettaglio, '; ' ORDER BY p.ordine)
FROM t_problema22 p CROSS JOIN qualita.regola r
WHERE r.codice = 'Q-BIG-22'
GROUP BY p.numero_riga, r.motivo;

-- Le righe che nessuna regola manda in quarantena sono il pulito.
CREATE TEMP TABLE t_pulita ON COMMIT DROP AS
SELECT * FROM t_riga x
WHERE NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena);
ALTER TABLE t_pulita ADD PRIMARY KEY (numero_riga);
