-- kpi_parte2.sql
-- Prova di M2 - T13: i valori delle viste KPI della seconda parte (presenze stimate, picco, costo per contatto).
-- Ogni query restituisce una riga solo se il valore NON è quello atteso: nessuna riga = tutto torna.
-- Si lancia su un database con i dati caricati (biglietteria, tornelli, commerciale, visite, contatti). Dentro una
-- transazione cambia i parametri di `kpi.parametro` (permanenza e chiusura) e alla fine ANNULLA tutto con ROLLBACK:
-- i parametri restano quelli di prima.
--   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/kpi_parte2.sql
-- I valori attesi sono quelli di docs/decisioni/2026-11-08-presenze-permanenza-capienze.md, di docs/analisi §7 e di
-- docs/task/M2/M2-T13 (regola del 5/11: ogni lettura valida è una persona). Tolleranza sui picchi: 1%.

BEGIN;

\echo '1. Parametri (attesi: una riga, permanenza 240 minuti, chiusura 19:00)'
SELECT count(*) AS righe, min(permanenza_minuti) AS permanenza_minuti, min(chiusura) AS chiusura
FROM kpi.parametro
HAVING count(*) <> 1 OR min(permanenza_minuti) <> 240 OR min(chiusura) <> time '19:00';

\echo '2. Picco di presenze stimate a 4 ore, sabato 20/12/2025 (attese: totale ~19.243 alle 13:30; P1 ~13.406, P2 ~3.893, P3 ~1.944)'
SELECT a.codice_padiglione, a.atteso, p.valore AS trovato, p.giorno, (p.istante AT TIME ZONE 'Europe/Rome')::time AS ora
FROM (VALUES ('TUTTI', 19243), ('P1', 13406), ('P2', 3893), ('P3', 1944)) AS a (codice_padiglione, atteso)
LEFT JOIN kpi.picco_presenza AS p ON p.edizione = 2025 AND p.origine = 'reale' AND p.ambito = 'edizione'
     AND p.misura = 'presenze_stimate' AND p.codice_padiglione = a.codice_padiglione
WHERE p.valore IS NULL OR abs(p.valore - a.atteso) > a.atteso * 0.01
   OR p.giorno <> date '2025-12-20'
   OR (a.codice_padiglione = 'TUTTI' AND (p.istante AT TIME ZONE 'Europe/Rome')::time <> time '13:30');

\echo '3. Persone entrate in un''ora (attese: 7.544, sabato 20/12/2025 alle 10)'
SELECT p.valore AS trovato, p.giorno, (p.istante AT TIME ZONE 'Europe/Rome')::time AS ora
FROM (SELECT 1) AS x
LEFT JOIN kpi.picco_presenza AS p ON p.edizione = 2025 AND p.origine = 'reale' AND p.ambito = 'edizione'
     AND p.misura = 'entrati_in_un_ora' AND p.codice_padiglione = 'TUTTI'
WHERE p.valore IS DISTINCT FROM 7544 OR p.giorno <> date '2025-12-20'
   OR (p.istante AT TIME ZONE 'Europe/Rome')::time <> time '10:00';

\echo '4. Cambiando la permanenza il picco cambia (attesi, tolleranza 1%: 2 ore 14.245; 3 ore 18.124; 4 ore 19.243; 5 ore 19.760)'
UPDATE kpi.parametro SET permanenza_minuti = 120;
SELECT 120 AS permanenza_minuti, 14245 AS atteso, p.valore AS trovato
FROM (SELECT 1) AS x
LEFT JOIN kpi.picco_presenza AS p ON p.edizione = 2025 AND p.origine = 'reale' AND p.ambito = 'edizione'
     AND p.misura = 'presenze_stimate' AND p.codice_padiglione = 'TUTTI'
WHERE p.valore IS NULL OR abs(p.valore - 14245) > 14245 * 0.01;
UPDATE kpi.parametro SET permanenza_minuti = 180;
SELECT 180 AS permanenza_minuti, 18124 AS atteso, p.valore AS trovato
FROM (SELECT 1) AS x
LEFT JOIN kpi.picco_presenza AS p ON p.edizione = 2025 AND p.origine = 'reale' AND p.ambito = 'edizione'
     AND p.misura = 'presenze_stimate' AND p.codice_padiglione = 'TUTTI'
WHERE p.valore IS NULL OR abs(p.valore - 18124) > 18124 * 0.01;
UPDATE kpi.parametro SET permanenza_minuti = 240;
SELECT 240 AS permanenza_minuti, 19243 AS atteso, p.valore AS trovato
FROM (SELECT 1) AS x
LEFT JOIN kpi.picco_presenza AS p ON p.edizione = 2025 AND p.origine = 'reale' AND p.ambito = 'edizione'
     AND p.misura = 'presenze_stimate' AND p.codice_padiglione = 'TUTTI'
WHERE p.valore IS NULL OR abs(p.valore - 19243) > 19243 * 0.01;
UPDATE kpi.parametro SET permanenza_minuti = 300;
SELECT 300 AS permanenza_minuti, 19760 AS atteso, p.valore AS trovato
FROM (SELECT 1) AS x
LEFT JOIN kpi.picco_presenza AS p ON p.edizione = 2025 AND p.origine = 'reale' AND p.ambito = 'edizione'
     AND p.misura = 'presenze_stimate' AND p.codice_padiglione = 'TUTTI'
WHERE p.valore IS NULL OR abs(p.valore - 19760) > 19760 * 0.01;
UPDATE kpi.parametro SET permanenza_minuti = 240;

\echo '5. Dalla chiusura in poi le presenze sono zero (attese: nessuna presenza all''ora di chiusura o dopo; mezz''ora prima ce ne sono)'
SELECT p.edizione, p.giorno, p.ora, p.codice_padiglione, p.presenze
FROM kpi.presenze_stimate AS p, kpi.parametro AS q
WHERE p.ora >= q.chiusura AND p.presenze <> 0;
SELECT 'chiusura 19:00: prima della chiusura non c''è nessuno' AS errore
WHERE (SELECT sum(presenze) FROM kpi.presenze_stimate WHERE edizione = 2025 AND giorno = date '2025-12-20' AND ora = time '18:30') IS NOT DISTINCT FROM 0
   OR (SELECT sum(presenze) FROM kpi.presenze_stimate WHERE edizione = 2025 AND giorno = date '2025-12-20' AND ora = time '19:00') IS DISTINCT FROM 0;
UPDATE kpi.parametro SET chiusura = time '13:00';
SELECT 'chiusura 13:00: alle 13:00 non è zero, o alle 12:55 lo è' AS errore
WHERE (SELECT sum(presenze) FROM kpi.presenze_stimate WHERE edizione = 2025 AND giorno = date '2025-12-20' AND ora = time '13:00') IS DISTINCT FROM 0
   OR (SELECT sum(presenze) FROM kpi.presenze_stimate WHERE edizione = 2025 AND giorno = date '2025-12-20' AND ora = time '12:55') IS NOT DISTINCT FROM 0;
SELECT 'chiusura 13:00: dopo le 13:00 ci sono righe' AS errore
WHERE EXISTS (SELECT 1 FROM kpi.presenze_stimate WHERE edizione = 2025 AND ora > time '13:00');

\echo '6. Costo per contatto 2025 (attesi: 396,28 € per contatto e 18,90 € per visita sui 84 stand con dati; 35.301 visite, 1.684 contatti, uno per indirizzo e per espositore (V020); 26 stand «nessun dato» con valori vuoti, nessuno a zero; 110 stand)'
SELECT t.costo_per_contatto, t.costo_per_visita, t.visite, t.contatti, t.dati
FROM (SELECT 1) AS x
LEFT JOIN kpi.costo_per_contatto AS t ON t.edizione = 2025 AND t.codice_stand = 'TUTTI'
WHERE t.costo_per_contatto IS DISTINCT FROM 396.28 OR t.costo_per_visita IS DISTINCT FROM 18.90
   OR t.visite IS DISTINCT FROM 35301 OR t.contatti IS DISTINCT FROM 1684;
SELECT dati, count(*) AS stand, count(*) FILTER (WHERE visite IS NOT NULL OR contatti IS NOT NULL OR costo_per_visita IS NOT NULL OR costo_per_contatto IS NOT NULL) AS con_valori
FROM kpi.costo_per_contatto
WHERE edizione = 2025 AND codice_stand <> 'TUTTI' AND dati = 'nessun dato'
GROUP BY dati
HAVING count(*) <> 26 OR count(*) FILTER (WHERE visite IS NOT NULL OR contatti IS NOT NULL OR costo_per_visita IS NOT NULL OR costo_per_contatto IS NOT NULL) <> 0;
SELECT count(*) AS stand, count(*) FILTER (WHERE dati = 'ok') AS con_dati
FROM kpi.costo_per_contatto
WHERE edizione = 2025 AND codice_stand <> 'TUTTI'
HAVING count(*) <> 110 OR count(*) FILTER (WHERE dati = 'ok') <> 84;
SELECT codice_stand, dati, costo_per_visita, costo_per_contatto
FROM kpi.costo_per_contatto
WHERE costo_per_visita = 0 OR costo_per_contatto = 0 OR visite = 0 OR contatti = 0;
SELECT edizione, count(*) AS righe FROM kpi.costo_per_contatto WHERE edizione <> 2025 GROUP BY edizione;

ROLLBACK;
