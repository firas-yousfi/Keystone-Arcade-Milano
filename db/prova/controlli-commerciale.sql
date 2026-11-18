-- controlli-commerciale.sql
-- I controlli di M2 - T9 sui dati commerciali caricati. Solo letture: non cambiano niente.
-- Si lanciano sul database di sviluppo dopo `npm run commerciale` (dalla cartella caricamento):
--   psql "$DATABASE_URL" -f db/prova/controlli-commerciale.sql
-- Cosa deve uscire è scritto sopra ogni controllo. La spiegazione è in docs/lavoro-svolto/M2/dati-commerciali-caricati.md.

\echo '1. Righe per tabella: espositori 135, stand 130, voci 20, contratti 198 (88 del 2024), righe contratto 950, agganci 88'
SELECT 'espositori' AS tabella, count(*) AS righe FROM commerciale.espositore
UNION ALL SELECT 'stand', count(*) FROM commerciale.stand
UNION ALL SELECT 'voci listino', count(*) FROM commerciale.voce_listino
UNION ALL SELECT 'contratti', count(*) FROM commerciale.contratto
UNION ALL SELECT 'contratti 2024', count(*) FROM commerciale.contratto WHERE edizione = 2024
UNION ALL SELECT 'righe contratto', count(*) FROM commerciale.riga_contratto
UNION ALL SELECT 'pagamenti', count(*) FROM commerciale.pagamento
UNION ALL SELECT 'agganci 2024', count(*) FROM commerciale.aggancio_contratto_2024;

\echo '2. Il grezzo è una copia fedele: righe per foglio (135, 130, 20, 198, 950)'
SELECT 'Espositori' AS foglio, count(*) AS righe FROM grezzo.espositori
UNION ALL SELECT 'Planimetria', count(*) FROM grezzo.planimetria
UNION ALL SELECT 'Listino_2026', count(*) FROM grezzo.listino_2026
UNION ALL SELECT 'Contratti', count(*) FROM grezzo.contratti
UNION ALL SELECT 'Righe_contratto', count(*) FROM grezzo.righe_contratto;

\echo '3. Contratti per edizione e stato'
SELECT edizione, stato, count(*) AS contratti, round(sum(imponibile_eur), 2) AS imponibile_eur
FROM commerciale.contratto
GROUP BY 1, 2
ORDER BY 1, 2;

\echo '4. Contratti il cui imponibile non è la somma delle loro righe (la differenza va spiegata): deve dire 0 righe, o ogni riga va capita'
SELECT c.id_contratto, c.imponibile_listino_eur, sum(r.importo_eur) AS somma_righe
FROM commerciale.contratto AS c
JOIN commerciale.riga_contratto AS r USING (id_contratto)
GROUP BY c.id_contratto, c.imponibile_listino_eur
HAVING abs(c.imponibile_listino_eur - sum(r.importo_eur)) > 0.01
ORDER BY 1;

\echo '5. Contratti senza espositore: deve dire 0 (aggancio 88 su 88, compresi i tre confermati dal cliente)'
SELECT count(*) AS senza_espositore FROM commerciale.contratto WHERE id_espositore IS NULL;

\echo '6. Pagamenti di contratti firmati: acconto e saldo, e quanti non hanno ancora una data di pagamento (crediti aperti)'
SELECT tipo, count(*) AS pagamenti, count(*) FILTER (WHERE pagato_il IS NULL) AS senza_data_pagamento
FROM commerciale.pagamento
GROUP BY 1
ORDER BY 1;

\echo '7. Quarantena commerciale per regola e stato (Q-COM-10: 8, Q-COM-12: 2; nessuna riga di Q-COM-06)'
SELECT codice_regola, parte, stato, count(*) AS righe
FROM quarantena.riga_quarantena
WHERE fonte = 'commerciale'
GROUP BY 1, 2, 3
ORDER BY 1, 2;

\echo '8. Righe commerciali in quarantena senza motivo: deve dire 0'
SELECT count(*) AS senza_motivo
FROM quarantena.riga_quarantena
WHERE fonte = 'commerciale' AND (motivo IS NULL OR btrim(motivo) = '');

\echo '9. Il 2026 e i padiglioni: edizione 18-20/12/2026 con date confermate e limite vendite 3/12; capienze provvisorie'
SELECT anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite FROM pulito.edizione ORDER BY anno;
SELECT codice, nome, capienza FROM pulito.padiglione ORDER BY codice;

\echo '10. Stand usati due volte nella stessa edizione (contratti non annullati): deve dire 0 righe'
SELECT edizione, codice_stand, count(*) AS contratti
FROM commerciale.contratto
WHERE stato <> 'annullato'
GROUP BY 1, 2
HAVING count(*) > 1;
