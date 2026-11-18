-- 03-scrivi.sql
-- Scrive il pulito, la quarantena e i contatori del file. Il risultato dipende solo dal file, dal commerciale e dalle
-- regole: lanciato due volte dà le stesse righe.
--
-- Il pulito si cancella e si riscrive: `pulito.visita_oraria` non ha un numero progressivo e nessuna tabella punta
-- alle sue righe, quindi riscriverle non cambia niente per chi le legge. Si toccano solo le righe reali
-- dell'edizione: quelle del simulatore (`origine = 'simulatore'`) restano.
--
-- Parametri (set_config): arcade.anno, arcade.fonte (`visite_stand_2025`).

-- 1. Pulito: una riga per stand, giorno e ora. Le ore senza riga restano senza riga: «nessun dato», non zero
--    (Q-VIS-04).
DELETE FROM pulito.visita_oraria
 WHERE edizione = current_setting('arcade.anno')::smallint AND origine = 'reale';
INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga)
SELECT codice_stand, data, ora, 'reale', current_setting('arcade.anno')::smallint, scansioni, numero_riga
  FROM t_pulita;

-- 2. Quarantena: una voce per ogni regola che manda in quarantena una riga (la riga da 912 ne ha due, Q-VIS-01 e
--    Q-VIS-02). Se l'anomalia c'è già non si toccano lo stato, chi l'ha gestita e quando è stata rilevata; si
--    aggiorna solo il testo se è cambiato. Le anomalie ancora `da_gestire` che le regole non trovano più si tolgono;
--    quelle già gestite restano come storia.
INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta)
SELECT current_setting('arcade.fonte'), 'grezzo.visite_stand_2025', e.numero_riga, NULL, x.contenuto,
       e.codice_regola, e.motivo,
       CASE e.codice_regola
            WHEN 'Q-VIS-01' THEN 'Il cliente (5/11) ha spiegato che le scansioni prima dell''apertura sono il test del dispositivo: escludere la riga dai conteggi.'
            WHEN 'Q-VIS-02' THEN 'Controllare con l''espositore; se è un test o un errore del lettore, escludere la riga.'
            WHEN 'Q-VIS-07' THEN 'Controllare il codice dello stand nella planimetria e il contratto dell''edizione; se lo stand non era venduto, escludere la riga.'
       END
  FROM t_esito e JOIN t_riga x USING (numero_riga)
 WHERE e.in_quarantena
ON CONFLICT ON CONSTRAINT uq_riga_quarantena_fonte_riga_parte_regola DO UPDATE SET
    contenuto_grezzo = EXCLUDED.contenuto_grezzo, motivo = EXCLUDED.motivo, proposta = EXCLUDED.proposta
WHERE (quarantena.riga_quarantena.contenuto_grezzo, quarantena.riga_quarantena.motivo, quarantena.riga_quarantena.proposta)
      IS DISTINCT FROM (EXCLUDED.contenuto_grezzo, EXCLUDED.motivo, EXCLUDED.proposta);

DELETE FROM quarantena.riga_quarantena q
 WHERE q.fonte = current_setting('arcade.fonte') AND q.tabella_grezza = 'grezzo.visite_stand_2025'
   AND q.stato = 'da_gestire' AND q.parte IS NULL
   AND NOT EXISTS (SELECT 1 FROM t_esito e
                    WHERE e.in_quarantena AND e.numero_riga = q.riga_grezza AND e.codice_regola = q.codice_regola);

-- 3. Contatori (M2 - T16): per ogni regola delle visite, righe viste, corrette e in quarantena. Si riscrivono tutti,
--    anche gli zeri. Q-VIS-03 e Q-VIS-04 non contano righe del file ma quello che manca, letto dal pulito appena
--    scritto: Q-VIS-03 gli stand venduti senza nessuna riga (kpi.stand_senza_dati), Q-VIS-04 le fasce giorno × ora
--    (3 giorni × 10 ore, 09:00…18:00) senza riga degli stand che hanno dati.
DELETE FROM qualita.conteggio_regola WHERE fonte = current_setting('arcade.fonte');
WITH mancanti AS (
    SELECT 'Q-VIS-03' AS codice_regola, count(*)::int AS viste
      FROM kpi.stand_senza_dati WHERE edizione = current_setting('arcade.anno')::smallint
    UNION ALL
    SELECT 'Q-VIS-04', count(*)::int
      FROM (SELECT DISTINCT codice_stand FROM t_pulita) s
     CROSS JOIN pulito.edizione e
     CROSS JOIN LATERAL generate_series(e.primo_giorno, e.ultimo_giorno, interval '1 day') AS g(giorno)
     CROSS JOIN generate_series(9, 18) AS o(ora)
     WHERE e.anno = current_setting('arcade.anno')::smallint
       AND NOT EXISTS (SELECT 1 FROM t_pulita p
                        WHERE p.codice_stand = s.codice_stand AND p.data = g.giorno::date AND p.ora = make_time(o.ora, 0, 0))
)
INSERT INTO qualita.conteggio_regola (fonte, codice_regola, righe_viste, righe_corrette, righe_in_quarantena)
SELECT current_setting('arcade.fonte'), r.codice,
       coalesce(m.viste, count(e.numero_riga)::int), count(*) FILTER (WHERE e.corretta), count(*) FILTER (WHERE e.in_quarantena)
  FROM qualita.regola r
  LEFT JOIN t_esito e ON e.codice_regola = r.codice
  LEFT JOIN mancanti m ON m.codice_regola = r.codice
 WHERE r.codice LIKE 'Q-VIS-%'
 GROUP BY r.codice, m.viste;
