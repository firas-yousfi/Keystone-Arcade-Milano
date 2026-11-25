-- V019__kpi_solo_letture_reali.sql
-- Aggiunta allo schema v1 (M8 - T8, nota del 23/11 in docs/task/M8/M8-T8-prova-dopo.md; la correzione l'aveva chiesta
-- docs/lavoro-svolto/M7/api-ingressi-e-presenze.md, «Cosa resta aperto» 1). Dopo il congelamento lo schema cambia solo con
-- una migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md): V011 non si riscrive.
--
-- `kpi.presenze_giornaliere` e `kpi.visitatori_unici` (V011) non guardavano `origine`: le letture del simulatore (M7 - T5,
-- `POST /api/ingressi` con `origine = 'simulatore'`) si sommavano a quelle vere e il 2025 passava da 54.619 a 75.932
-- presenze. Da qui le due viste contano solo le letture `reale`. Sul 2024 e sul 2025 i valori non cambiano (tutte le
-- righe caricate sono `reale`).
--
-- Si usa CREATE OR REPLACE VIEW: stesse colonne, stessi nomi e stesso ordine, quindi i permessi (`ruolo_analisi`,
-- `ruolo_api`) restano quelli di prima. Il portale non si tocca (`portale.visite_mio_stand`, `pulito.visite_per_ora`):
-- le visite simulate dei dati demo si devono vedere.

CREATE OR REPLACE VIEW kpi.presenze_giornaliere AS
SELECT o.edizione,
       i.giorno,
       i.codice_padiglione,
       sum(i.persone_contate)::integer AS presenze
FROM pulito.ingresso AS i
JOIN pulito.biglietto AS b ON b.id_biglietto = i.codice_biglietto
JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
WHERE i.origine = 'reale'
GROUP BY o.edizione, i.giorno, i.codice_padiglione;

CREATE OR REPLACE VIEW kpi.visitatori_unici AS
WITH biglietti AS (
    SELECT o.edizione, b.id_biglietto, b.persone
    FROM pulito.biglietto AS b
    JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
), entrati AS (
    SELECT DISTINCT codice_biglietto
    FROM pulito.ingresso
    WHERE accettato AND origine = 'reale'
)
SELECT g.edizione,
       count(*)::integer AS biglietti_venduti,
       sum(g.persone)::integer AS persone_con_biglietto,
       count(e.codice_biglietto)::integer AS biglietti_entrati,
       coalesce(sum(g.persone) FILTER (WHERE e.codice_biglietto IS NOT NULL), 0)::integer AS visitatori_unici
FROM biglietti AS g
LEFT JOIN entrati AS e ON e.codice_biglietto = g.id_biglietto
GROUP BY g.edizione;

COMMENT ON VIEW kpi.presenze_giornaliere IS 'Presenze per edizione, giorno e padiglione (scheda 2 di docs/lavoro-svolto/M1/schede-kpi.md, con la risposta del cliente del 5/11): i passaggi validi ai varchi, cioè una persona per ogni lettura valida tolte le doppie letture e le letture rifiutate; un Family entra con una lettura per persona. Conta solo le letture `reale`: quelle del simulatore (`origine = ''simulatore''`) non si sommano (V019). Il totale dell''edizione è la somma delle righe. Legge il pulito (M2 - T11).';
COMMENT ON VIEW kpi.visitatori_unici IS 'Visitatori unici per edizione (scheda 1 di docs/lavoro-svolto/M1/schede-kpi.md, scelta B di M1 - T7): la somma di `persone` dei biglietti con almeno un ingresso accettato e `reale` (le letture del simulatore non contano, V019); un abbonamento conta una volta, un Family conta le sue persone. Le colonne `biglietti_venduti` e `persone_con_biglietto` sono la riconciliazione: persone con biglietto, poi persone entrate (`visitatori_unici`), poi le presenze di `kpi.presenze_giornaliere`. Legge il pulito (M2 - T11).';
