-- 05-completa.sql
-- Il giro di fine giornata (risposta del cliente del 26/11): i passaggi accettati ai varchi contano subito, anche se
-- il biglietto non è ancora in elenco; arrivato il file della biglietteria si completano i dati. Tocca solo le letture
-- dell'API dell'edizione del file (`arcade.anno`, con set_config). Si può rilanciare: il risultato non cambia.

-- 1. Family: finché il biglietto non c'era la prima lettura del giorno era l'ingresso e le altre rientri. Ora che si
--    sa che è un Family, le letture successive sono componenti del gruppo fino a `persone` al giorno, come vuole la
--    regola Q-TOR-11. Le doppie letture e le respinte non si toccano.
WITH di_famiglia AS (
    SELECT i.id_ingresso, b.persone,
           row_number() OVER (PARTITION BY i.codice_biglietto, i.giorno, i.origine ORDER BY i.istante, i.id_ingresso) AS rango
      FROM pulito.ingresso AS i
      JOIN pulito.biglietto AS b ON b.id_biglietto = i.codice_biglietto
      JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine AND o.edizione = extract(year FROM i.giorno)
     WHERE i.fonte = 'api' AND i.accettato AND i.tipo_passaggio <> 'doppia_lettura' AND b.codice_tipo = 'family'
       AND o.edizione = current_setting('arcade.anno')::smallint
), nuovi AS (
    SELECT id_ingresso,
           CASE WHEN rango = 1 THEN 'ingresso' WHEN rango <= persone THEN 'componente_gruppo' ELSE 'rientro' END AS tipo,
           CASE WHEN rango <= persone THEN 1 ELSE 0 END AS persone_contate
      FROM di_famiglia
)
UPDATE pulito.ingresso AS i
   SET tipo_passaggio = n.tipo, persone_contate = n.persone_contate
  FROM nuovi AS n
 WHERE n.id_ingresso = i.id_ingresso
   AND (i.tipo_passaggio, i.persone_contate::integer) IS DISTINCT FROM (n.tipo, n.persone_contate);

-- 2. Anomalie (Q-ING-01): i codici accettati e reali che nel file non ci sono. Una voce per codice, sulla sua prima
--    lettura; la lettura continua a contare. Le letture del simulatore non si segnalano.
CREATE TEMP TABLE t_senza_biglietto ON COMMIT DROP AS
SELECT DISTINCT ON (i.codice_biglietto) i.codice_biglietto, i.riga_grezza, i.giorno
  FROM pulito.ingresso AS i
 WHERE i.fonte = 'api' AND i.accettato AND i.origine = 'reale'
   AND extract(year FROM i.giorno) = current_setting('arcade.anno')::smallint
   AND NOT EXISTS (SELECT 1 FROM pulito.biglietto AS b
                     JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
                    WHERE b.id_biglietto = i.codice_biglietto AND o.edizione = extract(year FROM i.giorno))
 ORDER BY i.codice_biglietto, i.istante, i.id_ingresso;

INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta)
SELECT 'api', 'grezzo.ingressi_api', s.riga_grezza, NULL,
       concat_ws(',', g.id_evento, g.codice_biglietto, g.varco, g.istante, g.esito, coalesce(g.origine, '')),
       'Q-ING-01',
       'Passaggio valido al varco ma il biglietto non è nel file della biglietteria — codice «' || left(s.codice_biglietto, 40)
           || '», ' || to_char(s.giorno, 'DD/MM/YYYY'),
       'Chiedere alla biglietteria la riga del biglietto; il passaggio resta contato.'
  FROM t_senza_biglietto AS s
  JOIN grezzo.ingressi_api AS g ON g.id_ricezione = s.riga_grezza
ON CONFLICT ON CONSTRAINT uq_riga_quarantena_fonte_riga_parte_regola DO NOTHING;

-- 3. Le anomalie ancora da gestire il cui biglietto adesso c'è si tolgono; quelle già gestite restano come storia.
DELETE FROM quarantena.riga_quarantena AS q
 USING pulito.ingresso AS i
 WHERE q.codice_regola = 'Q-ING-01' AND q.stato = 'da_gestire' AND q.tabella_grezza = 'grezzo.ingressi_api'
   AND i.fonte = 'api' AND i.riga_grezza = q.riga_grezza
   AND extract(year FROM i.giorno) = current_setting('arcade.anno')::smallint
   AND EXISTS (SELECT 1 FROM pulito.biglietto AS b
                 JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
                WHERE b.id_biglietto = i.codice_biglietto AND o.edizione = extract(year FROM i.giorno));
