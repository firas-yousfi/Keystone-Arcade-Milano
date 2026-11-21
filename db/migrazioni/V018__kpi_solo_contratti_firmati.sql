-- V018__kpi_solo_contratti_firmati.sql
-- Aggiunta allo schema v1 (decisione di Firas del 21/11/2026, docs/decisioni/2026-11-21-controllo-delle-task-aperte.md).
-- Richiede il sì di Firas, che c'è: dopo il congelamento lo schema cambia solo con una migrazione nuova
-- (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V011 e V014 non si riscrivono.
--
-- `kpi.saturazione` e `kpi.ricavo_per_mq` contavano come «venduto» ogni contratto non annullato, quindi anche un
-- preventivo «in approvazione» o «da firmare», scaduto da 30 giorni o no. L'API e l'app danno libero lo stand di un
-- preventivo scaduto, e `kpi.rinnovi` e `kpi.costo_per_contatto` contano già solo i contratti firmati: con i contratti 2026 della demo
-- i numeri di Power BI, del cruscotto e dell'app non tornavano. Da qui «venduto» vuol dire `stato = 'firmato'`
-- (`acconto pagato` e `saldato` non sono stati salvati: sono contratti firmati).
--
-- Sul 2024 e sul 2025 i valori non cambiano (198 contratti, tutti firmati: 88 stand su 115 e 110 su 130, 706.310,35 € e
-- 821.730,60 €). Colonne, nomi e ordine delle viste sono quelli di prima: solo il filtro.
-- Prova: db/prove/kpi_solo_firmati.sql. Va applicata anche sul database di Azure (Cloud Shell).

CREATE OR REPLACE VIEW kpi.saturazione AS
WITH stand_edizione AS (
    SELECT e.anno AS edizione,
           s.codice_padiglione,
           s.mq,
           EXISTS (SELECT 1 FROM commerciale.contratto AS c
                   WHERE c.edizione = e.anno AND c.codice_stand = s.codice_stand AND c.stato = 'firmato') AS venduto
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
COMMENT ON VIEW kpi.saturazione IS 'Saturazione per edizione e per padiglione (scheda 4 di docs/lavoro-svolto/M1/schede-kpi.md): i m² degli stand con un contratto firmato diviso i m² degli stand con `attivo_dal` non dopo l''edizione. `codice_padiglione` = `TUTTI` è il totale dell''edizione. La saturazione è una frazione (0,708 = 70,8%). Dalla V018 «venduto» vuol dire firmato: un preventivo non firmato non conta. Legge il pulito (M2 - T11).';

CREATE OR REPLACE VIEW kpi.ricavo_per_mq AS
WITH venduto AS (
    SELECT c.edizione, s.codice_padiglione, s.mq, c.id_contratto, c.sconto_pct, c.imponibile_eur
    FROM commerciale.contratto AS c
    JOIN commerciale.stand AS s ON s.codice_stand = c.codice_stand
    WHERE c.stato = 'firmato'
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
COMMENT ON VIEW kpi.ricavo_per_mq IS 'Ricavo per m² per edizione e per padiglione (scheda 5 di docs/lavoro-svolto/M1/schede-kpi.md, con la risposta del cliente del 5/11): le righe di area (`SPAZIO-`) e maggiorazione (`MAGG-`) dopo lo sconto del contratto, senza extra (`EX-`) né sponsorizzazioni (`SP-`), diviso i m² degli stand venduti. `ricavo_per_mq_con_extra` e `ricavo_per_mq_con_tutto` sono i confronti. In euro: `ricavo_eur` (area e maggiorazioni), `ricavo_extra_eur`, `ricavo_sponsorizzazioni_eur` dopo lo sconto, e `imponibile_eur`, la somma degli imponibili dei contratti; `contratti` è il numero dei contratti firmati. `codice_padiglione` = `TUTTI` è il totale dell''edizione. Dalla V018 «venduto» vuol dire firmato: un preventivo non firmato non conta. Legge il pulito (M2 - T11, colonne in euro con V014).';
