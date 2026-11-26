-- 04-scrivi.sql
-- Scrive il pulito, la quarantena e i contatori di un file. Il risultato dipende solo dal file e dalle
-- regole: lanciato due volte dà le stesse righe.
--
-- Perché si aggiorna e non si cancella per riscrivere: dal pulito dei biglietti dipendono altre tabelle
-- (gli ingressi ai varchi di M2 - T7 puntano ai biglietti con una chiave esterna). Cancellare e ricaricare
-- farebbe fallire il secondo lancio. Così si aggiorna quello che è cambiato, si aggiunge quello che manca e
-- si toglie solo quello che nel file non c'è più o che le regole ora mandano in quarantena.
--
-- Parametri (set_config): arcade.anno (l'edizione) e arcade.fonte (per esempio `biglietteria_2025`).

-- 1. Ordini: uno per `ID ordine`. Data, canale e codice sconto sono uguali in tutte le righe dell'ordine,
--    altrimenti l'ordine è in quarantena (Q-BIG-22); qui si prende il valore comune.
INSERT INTO pulito.ordine (id_ordine, edizione, data_acquisto, canale, codice_sconto)
SELECT id_ordine, current_setting('arcade.anno')::smallint, min(istante), min(canale), min(NULLIF(codice_sconto, ''))
FROM t_pulita
GROUP BY id_ordine
ON CONFLICT (id_ordine) DO UPDATE SET
    edizione = EXCLUDED.edizione, data_acquisto = EXCLUDED.data_acquisto,
    canale = EXCLUDED.canale, codice_sconto = EXCLUDED.codice_sconto
WHERE (pulito.ordine.edizione, pulito.ordine.data_acquisto, pulito.ordine.canale, pulito.ordine.codice_sconto)
      IS DISTINCT FROM (EXCLUDED.edizione, EXCLUDED.data_acquisto, EXCLUDED.canale, EXCLUDED.codice_sconto);

-- 2. Biglietti. Il giorno valido resta vuoto per l'abbonamento (Q-BIG-10); la fascia vuota diventa
--    «non indicata» (Q-BIG-03); la provincia vuota resta vuota (Q-BIG-09); sono minori le fasce 0-17,
--    «famiglia» e la fascia vuota, salvo i tipi con titolare adulto (Q-BIG-03, Q-BIG-04, Q-BIG-05).
INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone,
                              fascia_eta, provincia, trattato_come_minore)
SELECT id_biglietto, id_ordine, codice_tipo,
       CASE WHEN validita = 'edizione' THEN NULL ELSE giorno END,
       prezzo_eur, persone_n,
       CASE WHEN fascia = '' THEN 'non indicata' ELSE fascia END,
       sigla,
       CASE WHEN fascia IN ('0-7', '8-13', '14-17', 'famiglia') THEN true
            WHEN fascia = '' THEN NOT titolare_adulto
            ELSE false END
FROM t_pulita
ON CONFLICT (id_biglietto) DO UPDATE SET
    id_ordine = EXCLUDED.id_ordine, codice_tipo = EXCLUDED.codice_tipo, giorno_valido = EXCLUDED.giorno_valido,
    prezzo_eur = EXCLUDED.prezzo_eur, persone = EXCLUDED.persone, fascia_eta = EXCLUDED.fascia_eta,
    provincia = EXCLUDED.provincia, trattato_come_minore = EXCLUDED.trattato_come_minore
WHERE (pulito.biglietto.id_ordine, pulito.biglietto.codice_tipo, pulito.biglietto.giorno_valido,
       pulito.biglietto.prezzo_eur, pulito.biglietto.persone, pulito.biglietto.fascia_eta,
       pulito.biglietto.provincia, pulito.biglietto.trattato_come_minore)
      IS DISTINCT FROM (EXCLUDED.id_ordine, EXCLUDED.codice_tipo, EXCLUDED.giorno_valido,
       EXCLUDED.prezzo_eur, EXCLUDED.persone, EXCLUDED.fascia_eta,
       EXCLUDED.provincia, EXCLUDED.trattato_come_minore);

-- 3. Quello che nel file non c'è più, o che ora è in quarantena, esce dal pulito di questa edizione. Se un
--    ingresso dei file dei varchi punta ancora al biglietto il caricamento si ferma: nessun ingresso perde il suo
--    biglietto di nascosto. (Fino a V019 lo faceva la chiave esterna. Le letture dell'API invece possono restare senza
--    biglietto, e allora 05-completa.sql le segnala.)
DO $$
DECLARE
    quanti integer;
BEGIN
    SELECT count(DISTINCT b.id_biglietto) INTO quanti
      FROM pulito.biglietto b
      JOIN pulito.ordine o ON o.id_ordine = b.id_ordine
      JOIN pulito.ingresso i ON i.codice_biglietto = b.id_biglietto AND extract(year FROM i.giorno) = o.edizione
     WHERE o.edizione = current_setting('arcade.anno')::smallint AND i.fonte <> 'api'
       AND NOT EXISTS (SELECT 1 FROM t_pulita p WHERE p.id_biglietto = b.id_biglietto);
    IF quanti > 0 THEN
        RAISE EXCEPTION '% biglietti con ingressi registrati non ci sono più nel file: il caricamento si ferma', quanti;
    END IF;
END $$;
DELETE FROM pulito.biglietto b USING pulito.ordine o
WHERE o.id_ordine = b.id_ordine AND o.edizione = current_setting('arcade.anno')::smallint
  AND NOT EXISTS (SELECT 1 FROM t_pulita p WHERE p.id_biglietto = b.id_biglietto);
DELETE FROM pulito.ordine o
WHERE o.edizione = current_setting('arcade.anno')::smallint
  AND NOT EXISTS (SELECT 1 FROM t_pulita p WHERE p.id_ordine = o.id_ordine);

-- 4. Quarantena: una riga per ogni regola che manda in quarantena una riga del file. Se l'anomalia c'è già
--    non si toccano lo stato, chi l'ha gestita e quando è stata rilevata (l'ufficio può averla già
--    gestita); si aggiorna solo il testo se è cambiato. Le anomalie ancora `da_gestire` che le regole non
--    trovano più (per esempio perché il file è stato corretto) si tolgono; quelle già gestite restano come
--    storia della decisione dell'ufficio.
INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta)
SELECT current_setting('arcade.fonte'), 'grezzo.biglietteria', e.numero_riga, NULL, x.contenuto, e.codice_regola, e.motivo,
       CASE e.codice_regola
            WHEN 'Q-BIG-02' THEN 'Controllare il tipo con la biglietteria; se il tipo non esiste, escludere la riga.'
            WHEN 'Q-BIG-08' THEN 'Controllare la provincia con la biglietteria; se non si può ricavare, escludere la riga.'
            WHEN 'Q-BIG-20' THEN 'Chiedere alla biglietteria il valore mancante; se non c''è, escludere la riga.'
            WHEN 'Q-BIG-21' THEN 'Chiedere alla biglietteria il valore giusto; se non c''è, escludere la riga.'
            WHEN 'Q-BIG-22' THEN 'Controllare con la biglietteria quale riga è quella giusta ed escludere le altre.'
       END
FROM t_esito e JOIN t_riga x USING (numero_riga)
WHERE e.in_quarantena
ON CONFLICT ON CONSTRAINT uq_riga_quarantena_fonte_riga_parte_regola DO UPDATE SET
    contenuto_grezzo = EXCLUDED.contenuto_grezzo, motivo = EXCLUDED.motivo, proposta = EXCLUDED.proposta
WHERE (quarantena.riga_quarantena.contenuto_grezzo, quarantena.riga_quarantena.motivo, quarantena.riga_quarantena.proposta)
      IS DISTINCT FROM (EXCLUDED.contenuto_grezzo, EXCLUDED.motivo, EXCLUDED.proposta);

DELETE FROM quarantena.riga_quarantena q
WHERE q.fonte = current_setting('arcade.fonte') AND q.tabella_grezza = 'grezzo.biglietteria'
  AND q.stato = 'da_gestire' AND q.parte IS NULL
  AND NOT EXISTS (SELECT 1 FROM t_esito e
                  WHERE e.in_quarantena AND e.numero_riga = q.riga_grezza AND e.codice_regola = q.codice_regola);

-- 5. Contatori (M2 - T16): per ogni regola della biglietteria, righe viste, corrette e in quarantena.
--    Si riscrivono tutti, anche gli zeri: il rapporto deve mostrare ogni regola.
DELETE FROM qualita.conteggio_regola WHERE fonte = current_setting('arcade.fonte');
INSERT INTO qualita.conteggio_regola (fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena)
SELECT current_setting('arcade.fonte'), r.codice,
       count(e.numero_riga), count(*) FILTER (WHERE e.corretta), count(*) FILTER (WHERE e.in_quarantena)
FROM qualita.regola r LEFT JOIN t_esito e ON e.codice_regola = r.codice
WHERE r.codice LIKE 'Q-BIG-%'
GROUP BY r.codice;
