-- V012__viste_kpi_ricavo_in_euro.sql
-- Aggiunta allo schema v1 (M2 - T11, richiesta di M6 - T2). Richiede il sì di Firas: dopo il congelamento lo schema
-- cambia solo con una migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V011 non si riscrive.
--
-- La pagina Confronto di Power BI ha bisogno in euro dell'imponibile, degli extra e delle sponsorizzazioni, e del
-- numero di contratti. Calcolarli fuori dalla vista (ricavo per m² × m² venduti) dà un valore approssimato, perché
-- il ricavo per m² è già arrotondato: nel 2025 821.723 € invece di 821.730,60 €. Quattro colonne nuove in fondo a
-- `kpi.ricavo_per_mq`; le colonne e i valori che c'erano non cambiano.

CREATE OR REPLACE VIEW kpi.ricavo_per_mq AS
WITH venduto AS (
    SELECT c.edizione, s.codice_padiglione, s.mq, c.id_contratto, c.sconto_pct, c.imponibile_eur
    FROM commerciale.contratto AS c
    JOIN commerciale.stand AS s ON s.codice_stand = c.codice_stand
    WHERE c.stato <> 'annullato'
), ricavi AS (
    SELECT v.edizione, v.codice_padiglione,
           sum(r.importo_eur * (1 - v.sconto_pct)) FILTER (WHERE split_part(r.codice_voce, '-', 1) IN ('SPAZIO', 'MAGG')) AS area_maggiorazioni,
           sum(r.importo_eur * (1 - v.sconto_pct)) FILTER (WHERE split_part(r.codice_voce, '-', 1) <> 'SP') AS con_extra,
           sum(r.importo_eur * (1 - v.sconto_pct)) AS tutto,
           sum(r.importo_eur * (1 - v.sconto_pct)) FILTER (WHERE split_part(r.codice_voce, '-', 1) = 'EX') AS extra,
           sum(r.importo_eur * (1 - v.sconto_pct)) FILTER (WHERE split_part(r.codice_voce, '-', 1) = 'SP') AS sponsorizzazioni
    FROM venduto AS v
    JOIN commerciale.riga_contratto AS r ON r.id_contratto = v.id_contratto
    GROUP BY v.edizione, v.codice_padiglione
), metri AS (
    SELECT edizione, codice_padiglione, sum(mq) AS mq_venduti, count(*) AS contratti, sum(imponibile_eur) AS imponibile
    FROM venduto GROUP BY edizione, codice_padiglione
)
SELECT edizione,
       coalesce(codice_padiglione, 'TUTTI') AS codice_padiglione,
       sum(mq_venduti) AS mq_venduti,
       round(sum(area_maggiorazioni), 2) AS ricavo_eur,
       round(sum(area_maggiorazioni) / nullif(sum(mq_venduti), 0), 2) AS ricavo_per_mq,
       round(sum(con_extra) / nullif(sum(mq_venduti), 0), 2) AS ricavo_per_mq_con_extra,
       round(sum(tutto) / nullif(sum(mq_venduti), 0), 2) AS ricavo_per_mq_con_tutto,
       sum(contratti)::integer AS contratti,
       round(sum(extra), 2) AS ricavo_extra_eur,
       round(sum(sponsorizzazioni), 2) AS ricavo_sponsorizzazioni_eur,
       round(sum(imponibile), 2) AS imponibile_eur
FROM metri
JOIN ricavi USING (edizione, codice_padiglione)
GROUP BY GROUPING SETS ((edizione, codice_padiglione), (edizione));
COMMENT ON VIEW kpi.ricavo_per_mq IS 'Ricavo per m² per edizione e per padiglione (scheda 5 di docs/lavoro-svolto/M1/schede-kpi.md, con la risposta del cliente del 5/11): le righe di area (`SPAZIO-`) e maggiorazione (`MAGG-`) dopo lo sconto del contratto, senza extra (`EX-`) né sponsorizzazioni (`SP-`), diviso i m² degli stand venduti. `ricavo_per_mq_con_extra` e `ricavo_per_mq_con_tutto` sono i confronti. In euro: `ricavo_eur` (area e maggiorazioni), `ricavo_extra_eur`, `ricavo_sponsorizzazioni_eur` dopo lo sconto, e `imponibile_eur`, la somma degli imponibili dei contratti; `contratti` è il numero dei contratti non annullati. `codice_padiglione` = `TUTTI` è il totale dell''edizione. Legge il pulito (M2 - T11, colonne in euro con V012).';
