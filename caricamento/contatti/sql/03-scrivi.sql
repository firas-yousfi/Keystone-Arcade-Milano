-- 03-scrivi.sql
-- Scrive il pulito, la quarantena e i contatori del file, sempre senza e-mail. Il risultato dipende solo dal file,
-- dal commerciale e dalle regole: lanciato due volte dà le stesse righe.
--
-- Il pulito si cancella e si riscrive: `pulito.contatto` non ha un numero progressivo e nessuna tabella punta alle
-- sue righe. Si toccano solo i contatti dell'edizione.
--
-- Parametri (set_config): arcade.anno, arcade.fonte (`contatti_2025`).

-- 1. Pulito: i contatti utilizzabili. Il primo contatto di ogni persona ha `primo_contatto_in_fiera` = sì.
DELETE FROM pulito.contatto WHERE edizione = current_setting('arcade.anno')::smallint;
INSERT INTO pulito.contatto (id_contatto, edizione, codice_stand, id_espositore, istante, fascia_eta, provincia, interesse,
                             primo_contatto_in_fiera, numero_riga)
SELECT id_contatto, current_setting('arcade.anno')::smallint, codice_stand, id_espositore, istante, fascia_eta, provincia,
       interesse, primo, numero_riga
  FROM t_pulita;

-- 2. Quarantena: una voce per ogni regola che manda in quarantena una riga, con la riga senza e-mail. Se l'anomalia
--    c'è già non si toccano lo stato, chi l'ha gestita e quando è stata rilevata; si aggiorna solo il testo se è
--    cambiato. Le anomalie ancora `da_gestire` che le regole non trovano più si tolgono.
INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta)
SELECT current_setting('arcade.fonte'), 'grezzo.contatti_2025', e.numero_riga, NULL, x.contenuto,
       e.codice_regola, e.motivo,
       CASE e.codice_regola
            WHEN 'Q-CON-02' THEN 'Nessuna azione: senza consenso il contatto non si usa. Resta qui come traccia, senza e-mail.'
            WHEN 'Q-CON-03' THEN 'Nessuna azione: il contatto di un minore non si usa. L''e-mail resta solo nel file del cliente.'
            WHEN 'Q-CON-05' THEN 'Nessuna azione: l''indirizzo è già contato una volta per questo espositore.'
       END
  FROM t_esito e JOIN t_riga x USING (numero_riga)
 WHERE e.in_quarantena
ON CONFLICT ON CONSTRAINT uq_riga_quarantena_fonte_riga_parte_regola DO UPDATE SET
    contenuto_grezzo = EXCLUDED.contenuto_grezzo, motivo = EXCLUDED.motivo, proposta = EXCLUDED.proposta
WHERE (quarantena.riga_quarantena.contenuto_grezzo, quarantena.riga_quarantena.motivo, quarantena.riga_quarantena.proposta)
      IS DISTINCT FROM (EXCLUDED.contenuto_grezzo, EXCLUDED.motivo, EXCLUDED.proposta);

DELETE FROM quarantena.riga_quarantena q
 WHERE q.fonte = current_setting('arcade.fonte') AND q.tabella_grezza = 'grezzo.contatti_2025'
   AND q.stato = 'da_gestire' AND q.parte IS NULL
   AND NOT EXISTS (SELECT 1 FROM t_esito e
                    WHERE e.in_quarantena AND e.numero_riga = q.riga_grezza AND e.codice_regola = q.codice_regola);

-- 3. Contatori (M2 - T16): per ogni regola dei contatti, righe viste, corrette e in quarantena; anche gli zeri e anche
--    Q-CON-01, che non vale più e resta a zero.
DELETE FROM qualita.conteggio_regola WHERE fonte = current_setting('arcade.fonte');
INSERT INTO qualita.conteggio_regola (fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena)
SELECT current_setting('arcade.fonte'), r.codice,
       count(e.numero_riga), count(*) FILTER (WHERE e.corretta), count(*) FILTER (WHERE e.in_quarantena)
  FROM qualita.regola r LEFT JOIN t_esito e ON e.codice_regola = r.codice
 WHERE r.codice LIKE 'Q-CON-%'
 GROUP BY r.codice;
