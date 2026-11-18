-- kpi_parte1.sql
-- Prova di M2 - T11: i valori delle quattro viste KPI (visitatori unici, presenze, saturazione, ricavo per m²).
-- Ogni query restituisce una riga solo se il valore NON è quello atteso: nessuna riga = tutto torna.
-- Solo letture. Si lancia su un database con i dati caricati (biglietteria, tornelli, commerciale):
--   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/kpi_parte1.sql
-- I valori attesi sono quelli di docs/analisi §7 e di docs/task/M2/M2-T11 (con le risposte del cliente del 5/11).

\echo '1. Visitatori unici (attesi: 2024 41.434, 2025 49.441; persone con biglietto 42.979 e 51.259)'
SELECT a.edizione, a.visitatori_unici AS atteso, v.visitatori_unici AS trovato, a.persone_con_biglietto AS atteso_biglietto, v.persone_con_biglietto AS trovato_biglietto
FROM (VALUES (2024, 41434, 42979), (2025, 49441, 51259)) AS a (edizione, visitatori_unici, persone_con_biglietto)
LEFT JOIN kpi.visitatori_unici AS v ON v.edizione = a.edizione
WHERE v.visitatori_unici IS DISTINCT FROM a.visitatori_unici OR v.persone_con_biglietto IS DISTINCT FROM a.persone_con_biglietto;

\echo '2. Presenze, passaggi validi (attese: 2024 45.670, 2025 54.619)'
SELECT a.edizione, a.presenze AS atteso, p.presenze AS trovato
FROM (VALUES (2024, 45670), (2025, 54619)) AS a (edizione, presenze)
LEFT JOIN (SELECT edizione, sum(presenze) AS presenze FROM kpi.presenze_giornaliere GROUP BY edizione) AS p ON p.edizione = a.edizione
WHERE p.presenze IS DISTINCT FROM a.presenze;

\echo '3. Saturazione (attese: 2024 3.028 su 4.580 m², 88 stand su 115, 66,1%; 2025 3.313 su 4.677 m², 110 su 130, 70,8%)'
SELECT a.edizione, a.mq_venduti AS atteso_venduti, s.mq_venduti AS trovato_venduti, a.mq_disponibili AS atteso_disponibili,
       s.mq_disponibili AS trovato_disponibili, s.stand_venduti, s.stand_disponibili, s.saturazione
FROM (VALUES (2024, 3028, 4580, 88, 115, 0.661), (2025, 3313, 4677, 110, 130, 0.708)) AS a (edizione, mq_venduti, mq_disponibili, stand_venduti, stand_disponibili, saturazione)
LEFT JOIN kpi.saturazione AS s ON s.edizione = a.edizione AND s.codice_padiglione = 'TUTTI'
WHERE s.mq_venduti IS DISTINCT FROM a.mq_venduti OR s.mq_disponibili IS DISTINCT FROM a.mq_disponibili
   OR s.stand_venduti IS DISTINCT FROM a.stand_venduti OR s.stand_disponibili IS DISTINCT FROM a.stand_disponibili
   OR round(s.saturazione, 3) IS DISTINCT FROM a.saturazione;

\echo '4. Ricavo per m², area e maggiorazioni dopo lo sconto (atteso totale: 2024 159,15; 2025 170,79; con extra 194,47 e 209,23; con tutto 233,26 e 248,03; per padiglione 2025 P1 182,09, P2 164,59, P3 117,99; 2024 P1 170,16, P2 142,81, P3 105,96)'
SELECT a.edizione, a.codice_padiglione, a.ricavo_per_mq AS atteso, r.ricavo_per_mq AS trovato,
       a.con_extra AS atteso_con_extra, r.ricavo_per_mq_con_extra AS trovato_con_extra,
       a.con_tutto AS atteso_con_tutto, r.ricavo_per_mq_con_tutto AS trovato_con_tutto
FROM (VALUES (2024, 'TUTTI', 159.15, 194.47, 233.26), (2025, 'TUTTI', 170.79, 209.23, 248.03),
             (2025, 'P1', 182.09, NULL, NULL), (2025, 'P2', 164.59, NULL, NULL), (2025, 'P3', 117.99, NULL, NULL),
             (2024, 'P1', 170.16, NULL, NULL), (2024, 'P2', 142.81, NULL, NULL), (2024, 'P3', 105.96, NULL, NULL))
      AS a (edizione, codice_padiglione, ricavo_per_mq, con_extra, con_tutto)
LEFT JOIN kpi.ricavo_per_mq AS r ON r.edizione = a.edizione AND r.codice_padiglione = a.codice_padiglione
WHERE r.ricavo_per_mq IS DISTINCT FROM a.ricavo_per_mq
   OR (a.con_extra IS NOT NULL AND r.ricavo_per_mq_con_extra IS DISTINCT FROM a.con_extra)
   OR (a.con_tutto IS NOT NULL AND r.ricavo_per_mq_con_tutto IS DISTINCT FROM a.con_tutto);

\echo '5. Il totale delle presenze per giorno e padiglione non deve avere righe senza edizione o con presenze negative'
SELECT * FROM kpi.presenze_giornaliere WHERE edizione IS NULL OR presenze < 0;
