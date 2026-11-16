-- 04-scrivi.sql
-- Scrive il pulito, la quarantena e i contatori di un file. Il risultato dipende solo dal file, dalla biglietteria
-- e dalle regole: lanciato due volte dà le stesse righe, con gli stessi numeri progressivi.
--
-- Perché si aggiorna e non si cancella per riscrivere: `id_ingresso` è un numero progressivo. Cancellando e
-- ricaricando ogni lancio darebbe numeri nuovi, e chi li usa (le viste di M2 - T11, l'API) vedrebbe un'altra tabella.
-- Così una lettura tiene il suo numero; si aggiorna quello che è cambiato, si aggiunge quello che manca e si toglie
-- solo quello che nel file non c'è più o che ora è in quarantena.
--
-- Parametri (set_config): arcade.fonte (`tornelli_2024` o `tornelli_2025`).

-- 1. Pulito: una riga per lettura, nel formato unico. `persone_contate` è 1 per `ingresso` e `componente_gruppo`
--    (ogni lettura valida è una persona, regola del cliente del 5/11), 0 per gli altri passaggi.
INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                             accettato, tipo_passaggio, persone_contate, origine)
SELECT current_setting('arcade.fonte'), numero_riga, NULL, codice, codice_varco, codice_padiglione, istante, giorno,
       accettato, tipo_passaggio, CASE WHEN tipo_passaggio IN ('ingresso', 'componente_gruppo') THEN 1 ELSE 0 END, 'reale'
  FROM t_pulita
ON CONFLICT (fonte, riga_grezza) DO UPDATE SET
    codice_biglietto = EXCLUDED.codice_biglietto, codice_varco = EXCLUDED.codice_varco,
    codice_padiglione = EXCLUDED.codice_padiglione, istante = EXCLUDED.istante, giorno = EXCLUDED.giorno,
    accettato = EXCLUDED.accettato, tipo_passaggio = EXCLUDED.tipo_passaggio,
    persone_contate = EXCLUDED.persone_contate, origine = EXCLUDED.origine
WHERE (pulito.ingresso.codice_biglietto, pulito.ingresso.codice_varco, pulito.ingresso.codice_padiglione,
       pulito.ingresso.istante, pulito.ingresso.giorno, pulito.ingresso.accettato, pulito.ingresso.tipo_passaggio,
       pulito.ingresso.persone_contate, pulito.ingresso.origine)
      IS DISTINCT FROM (EXCLUDED.codice_biglietto, EXCLUDED.codice_varco, EXCLUDED.codice_padiglione,
       EXCLUDED.istante, EXCLUDED.giorno, EXCLUDED.accettato, EXCLUDED.tipo_passaggio,
       EXCLUDED.persone_contate, EXCLUDED.origine);

DELETE FROM pulito.ingresso i
 WHERE i.fonte = current_setting('arcade.fonte')
   AND NOT EXISTS (SELECT 1 FROM t_pulita p WHERE p.numero_riga = i.riga_grezza);

-- 2. Quarantena: una riga per ogni regola che manda in quarantena una lettura. Se l'anomalia c'è già non si toccano
--    lo stato, chi l'ha gestita e quando è stata rilevata; si aggiorna solo il testo se è cambiato. Le anomalie
--    ancora `da_gestire` che le regole non trovano più si tolgono; quelle già gestite restano come storia.
INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta)
SELECT current_setting('arcade.fonte'), 'grezzo.' || current_setting('arcade.fonte'), e.numero_riga, NULL, x.contenuto,
       e.codice_regola, e.motivo,
       CASE e.codice_regola
            WHEN 'Q-TOR-06' THEN 'Nessun ingresso da contare. Se il codice è di un biglietto venduto, chiedere alla biglietteria la riga che manca; altrimenti escludere la riga.'
            WHEN 'Q-TOR-07' THEN 'Controllare il biglietto con la biglietteria; se il giorno è davvero un altro, escludere la riga.'
            WHEN 'Q-TOR-08' THEN 'Controllare l''orario con chi gestisce i varchi; se il Business Day è entrato fuori orario, escludere la riga.'
       END
  FROM t_esito e JOIN t_lettura x USING (numero_riga)
 WHERE e.in_quarantena
ON CONFLICT ON CONSTRAINT uq_riga_quarantena_fonte_riga_parte_regola DO UPDATE SET
    contenuto_grezzo = EXCLUDED.contenuto_grezzo, motivo = EXCLUDED.motivo, proposta = EXCLUDED.proposta
WHERE (quarantena.riga_quarantena.contenuto_grezzo, quarantena.riga_quarantena.motivo, quarantena.riga_quarantena.proposta)
      IS DISTINCT FROM (EXCLUDED.contenuto_grezzo, EXCLUDED.motivo, EXCLUDED.proposta);

DELETE FROM quarantena.riga_quarantena q
 WHERE q.fonte = current_setting('arcade.fonte') AND q.tabella_grezza = 'grezzo.' || current_setting('arcade.fonte')
   AND q.stato = 'da_gestire' AND q.parte IS NULL
   AND NOT EXISTS (SELECT 1 FROM t_esito e
                    WHERE e.in_quarantena AND e.numero_riga = q.riga_grezza AND e.codice_regola = q.codice_regola);

-- 3. Contatori (M2 - T16): per ogni regola dei tornelli, righe viste, corrette e in quarantena. Si riscrivono tutti,
--    anche gli zeri: il rapporto deve mostrare ogni regola.
DELETE FROM qualita.conteggio_regola WHERE fonte = current_setting('arcade.fonte');
INSERT INTO qualita.conteggio_regola (fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena)
SELECT current_setting('arcade.fonte'), r.codice,
       count(e.numero_riga), count(*) FILTER (WHERE e.corretta), count(*) FILTER (WHERE e.in_quarantena)
  FROM qualita.regola r LEFT JOIN t_esito e ON e.codice_regola = r.codice
 WHERE r.codice LIKE 'Q-TOR-%'
 GROUP BY r.codice;
