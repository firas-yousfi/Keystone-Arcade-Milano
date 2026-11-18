-- V011__viste_kpi_1.sql
-- Aggiunta allo schema v1 (M2 - T11). Richiede il sì di Firas: dopo il congelamento lo schema cambia solo
-- con una migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md).
--
-- Le prime quattro viste dello schema `kpi`: visitatori unici, presenze giornaliere, saturazione, ricavo per m².
-- Le definizioni sono quelle di docs/lavoro-svolto/M1/schede-kpi.md e di docs/decisioni/2026-11-04-definizioni-dei-kpi.md,
-- con le risposte del cliente del 5/11 (presenze = passaggi validi ai varchi; ricavo per m² senza sponsorizzazioni
-- e senza extra). Le viste leggono solo il pulito. Non sono tabelle: non cambiano i dati.
-- I permessi: `ruolo_analisi` e `ruolo_api` leggono le viste dello schema `kpi` per i privilegi di default di V007.

-- 1. Visitatori unici: le persone entrate almeno una volta nell'edizione.
CREATE VIEW kpi.visitatori_unici AS
WITH biglietti AS (
    SELECT o.edizione, b.id_biglietto, b.persone
    FROM pulito.biglietto AS b
    JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
), entrati AS (
    SELECT DISTINCT codice_biglietto FROM pulito.ingresso WHERE accettato
)
SELECT g.edizione,
       count(*)::integer AS biglietti_venduti,
       sum(g.persone)::integer AS persone_con_biglietto,
       count(e.codice_biglietto)::integer AS biglietti_entrati,
       coalesce(sum(g.persone) FILTER (WHERE e.codice_biglietto IS NOT NULL), 0)::integer AS visitatori_unici
FROM biglietti AS g
LEFT JOIN entrati AS e ON e.codice_biglietto = g.id_biglietto
GROUP BY g.edizione;
COMMENT ON VIEW kpi.visitatori_unici IS 'Visitatori unici per edizione (scheda 1 di docs/lavoro-svolto/M1/schede-kpi.md, scelta B di M1 - T7): la somma di `persone` dei biglietti con almeno un ingresso accettato; un abbonamento conta una volta, un Family conta le sue persone. Le colonne `biglietti_venduti` e `persone_con_biglietto` sono la riconciliazione: persone con biglietto, poi persone entrate (`visitatori_unici`), poi le presenze di `kpi.presenze_giornaliere`. Legge il pulito (M2 - T11).';

-- 2. Presenze giornaliere: i passaggi validi ai varchi (risposta del cliente del 5/11).
CREATE VIEW kpi.presenze_giornaliere AS
SELECT o.edizione,
       i.giorno,
       i.codice_padiglione,
       sum(i.persone_contate)::integer AS presenze
FROM pulito.ingresso AS i
JOIN pulito.biglietto AS b ON b.id_biglietto = i.codice_biglietto
JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
GROUP BY o.edizione, i.giorno, i.codice_padiglione;
COMMENT ON VIEW kpi.presenze_giornaliere IS 'Presenze per edizione, giorno e padiglione (scheda 2 di docs/lavoro-svolto/M1/schede-kpi.md, con la risposta del cliente del 5/11): i passaggi validi ai varchi, cioè una persona per ogni lettura valida tolte le doppie letture e le letture rifiutate; un Family entra con una lettura per persona. Il totale dell''edizione è la somma delle righe. Legge il pulito (M2 - T11).';

-- 3. Saturazione: m² venduti su m² disponibili, per edizione e per padiglione.
CREATE VIEW kpi.saturazione AS
WITH stand_edizione AS (
    SELECT e.anno AS edizione,
           s.codice_padiglione,
           s.mq,
           EXISTS (SELECT 1 FROM commerciale.contratto AS c
                   WHERE c.edizione = e.anno AND c.codice_stand = s.codice_stand AND c.stato <> 'annullato') AS venduto
    FROM pulito.edizione AS e
    JOIN commerciale.stand AS s ON s.attivo_dal <= e.anno
)
SELECT edizione,
       coalesce(codice_padiglione, 'TUTTI') AS codice_padiglione,
       sum(mq) FILTER (WHERE venduto) AS mq_venduti,
       sum(mq) AS mq_disponibili,
       (count(*) FILTER (WHERE venduto))::integer AS stand_venduti,
       count(*)::integer AS stand_disponibili,
       round(coalesce(sum(mq) FILTER (WHERE venduto), 0) / sum(mq), 4) AS saturazione
FROM stand_edizione
GROUP BY GROUPING SETS ((edizione, codice_padiglione), (edizione));
COMMENT ON VIEW kpi.saturazione IS 'Saturazione per edizione e per padiglione (scheda 4 di docs/lavoro-svolto/M1/schede-kpi.md): i m² degli stand con un contratto non annullato diviso i m² degli stand con `attivo_dal` non dopo l''edizione. `codice_padiglione` = `TUTTI` è il totale dell''edizione. La saturazione è una frazione (0,708 = 70,8%). Legge il pulito (M2 - T11).';

-- 4. Ricavo per m²: area e maggiorazioni di posizione dopo lo sconto, senza sponsorizzazioni né extra.
CREATE VIEW kpi.ricavo_per_mq AS
WITH venduto AS (
    SELECT c.edizione, s.codice_padiglione, s.mq, c.id_contratto, c.sconto_pct
    FROM commerciale.contratto AS c
    JOIN commerciale.stand AS s ON s.codice_stand = c.codice_stand
    WHERE c.stato <> 'annullato'
), ricavi AS (
    SELECT v.edizione, v.codice_padiglione,
           sum(r.importo_eur * (1 - v.sconto_pct)) FILTER (WHERE split_part(r.codice_voce, '-', 1) IN ('SPAZIO', 'MAGG')) AS area_maggiorazioni,
           sum(r.importo_eur * (1 - v.sconto_pct)) FILTER (WHERE split_part(r.codice_voce, '-', 1) <> 'SP') AS con_extra,
           sum(r.importo_eur * (1 - v.sconto_pct)) AS tutto
    FROM venduto AS v
    JOIN commerciale.riga_contratto AS r ON r.id_contratto = v.id_contratto
    GROUP BY v.edizione, v.codice_padiglione
), metri AS (
    SELECT edizione, codice_padiglione, sum(mq) AS mq_venduti FROM venduto GROUP BY edizione, codice_padiglione
)
SELECT edizione,
       coalesce(codice_padiglione, 'TUTTI') AS codice_padiglione,
       sum(mq_venduti) AS mq_venduti,
       round(sum(area_maggiorazioni), 2) AS ricavo_eur,
       round(sum(area_maggiorazioni) / nullif(sum(mq_venduti), 0), 2) AS ricavo_per_mq,
       round(sum(con_extra) / nullif(sum(mq_venduti), 0), 2) AS ricavo_per_mq_con_extra,
       round(sum(tutto) / nullif(sum(mq_venduti), 0), 2) AS ricavo_per_mq_con_tutto
FROM metri
JOIN ricavi USING (edizione, codice_padiglione)
GROUP BY GROUPING SETS ((edizione, codice_padiglione), (edizione));
COMMENT ON VIEW kpi.ricavo_per_mq IS 'Ricavo per m² per edizione e per padiglione (scheda 5 di docs/lavoro-svolto/M1/schede-kpi.md, con la risposta del cliente del 5/11): le righe di area (`SPAZIO-`) e maggiorazione (`MAGG-`) dopo lo sconto del contratto, senza extra (`EX-`) né sponsorizzazioni (`SP-`), diviso i m² degli stand venduti. `ricavo_per_mq_con_extra` e `ricavo_per_mq_con_tutto` sono i confronti. `codice_padiglione` = `TUTTI` è il totale dell''edizione. Legge il pulito (M2 - T11).';
