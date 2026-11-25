-- Prova di V019: `kpi.presenze_giornaliere` e `kpi.visitatori_unici` contano solo le letture `reale`.
--
-- Le letture del simulatore (M7 - T5) si salvano con `origine = 'simulatore'`: prima di V019 si sommavano a quelle vere
-- (il 2025 passava da 54.619 a 75.932 presenze). Si lancia dopo le migrazioni (V001–V019), con i dati caricati oppure no:
-- crea dentro una transazione un ordine e due biglietti 2025 inventati, aggiunge letture del simulatore e controlla che le
-- due viste non cambino; poi aggiunge una lettura vera e controlla che cambino. Alla fine annulla tutto con ROLLBACK.
-- Non usa nessun dato vero.
--   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/kpi_solo_letture_reali.sql
-- Ogni controllo riuscito stampa una riga che comincia con «ok»; al primo errore si ferma. Contro V001–V018 (senza V019)
-- il primo controllo sul simulatore fallisce: è la prova che la prova vede il difetto.
\set ON_ERROR_STOP on
BEGIN;

-- Un varco che esiste già, oppure uno inventato se il database è vuoto.
INSERT INTO pulito.varco (codice, nome_2024, codice_padiglione)
SELECT 'PROVA-V019', 'Varco di prova V019', 'P1'
WHERE NOT EXISTS (SELECT 1 FROM pulito.varco);

INSERT INTO pulito.ordine (id_ordine, edizione, data_acquisto, canale)
VALUES ('ORD-PROVA-V019', 2025, '2025-12-01 10:00+01', 'Online');
INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta,
                              provincia, trattato_come_minore)
VALUES ('T-PROVA-V019-A', 'ORD-PROVA-V019', 'intero', NULL, 0, 1, '18-24', NULL, false),
       ('T-PROVA-V019-B', 'ORD-PROVA-V019', 'intero', NULL, 0, 3, '18-24', NULL, false);

-- Una misura di quello che le due viste dicono sul 2025 (e la riga dell'ordine di prova).
CREATE FUNCTION pg_temp.misura(OUT presenze_2025 bigint, OUT persone_entrate integer, OUT biglietti_entrati integer)
LANGUAGE plpgsql AS $f$
BEGIN
    SELECT coalesce(sum(presenze), 0) INTO presenze_2025 FROM kpi.presenze_giornaliere WHERE edizione = 2025;
    SELECT coalesce(v.visitatori_unici, 0), coalesce(v.biglietti_entrati, 0)
      INTO persone_entrate, biglietti_entrati
      FROM (SELECT 1) AS uno
      LEFT JOIN kpi.visitatori_unici AS v ON v.edizione = 2025;
END
$f$;

CREATE TEMP TABLE misura_prima AS SELECT * FROM pg_temp.misura();

-- 1. Letture del simulatore (accettate, persone contate) sui due biglietti: le viste non devono cambiare.
INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante,
                             giorno, accettato, tipo_passaggio, persone_contate, origine)
SELECT 'api', 990001 + n, 'prova-v019-sim-' || n, b, v.codice, v.codice_padiglione, '2025-12-20 10:00+01',
       '2025-12-20', true, 'ingresso', 1, 'simulatore'
FROM (VALUES (1, 'T-PROVA-V019-A'), (2, 'T-PROVA-V019-B')) AS t(n, b)
CROSS JOIN (SELECT codice, codice_padiglione FROM pulito.varco ORDER BY codice LIMIT 1) AS v;

DO $p$
DECLARE prima record; dopo record;
BEGIN
    SELECT * INTO prima FROM misura_prima;
    SELECT * INTO dopo FROM pg_temp.misura();
    IF dopo.presenze_2025 IS DISTINCT FROM prima.presenze_2025 THEN
        RAISE EXCEPTION 'kpi.presenze_giornaliere conta il simulatore: % presenze 2025 invece di %', dopo.presenze_2025, prima.presenze_2025;
    END IF;
    RAISE NOTICE 'ok: kpi.presenze_giornaliere non cambia con le letture del simulatore (% presenze 2025)', dopo.presenze_2025;
    IF dopo.persone_entrate IS DISTINCT FROM prima.persone_entrate OR dopo.biglietti_entrati IS DISTINCT FROM prima.biglietti_entrati THEN
        RAISE EXCEPTION 'kpi.visitatori_unici conta il simulatore: % persone e % biglietti entrati invece di % e %',
            dopo.persone_entrate, dopo.biglietti_entrati, prima.persone_entrate, prima.biglietti_entrati;
    END IF;
    RAISE NOTICE 'ok: kpi.visitatori_unici non cambia con le letture del simulatore (% persone, % biglietti)', dopo.persone_entrate, dopo.biglietti_entrati;
END
$p$;

-- 2. Controllo contrario: una lettura vera sul biglietto B (3 persone) deve cambiare le due viste.
INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante,
                             giorno, accettato, tipo_passaggio, persone_contate, origine)
SELECT 'api', 990101, 'prova-v019-reale-1', 'T-PROVA-V019-B', v.codice, v.codice_padiglione, '2025-12-20 11:00+01',
       '2025-12-20', true, 'ingresso', 1, 'reale'
FROM (SELECT codice, codice_padiglione FROM pulito.varco ORDER BY codice LIMIT 1) AS v;

DO $p$
DECLARE prima record; dopo record;
BEGIN
    SELECT * INTO prima FROM misura_prima;
    SELECT * INTO dopo FROM pg_temp.misura();
    IF dopo.presenze_2025 <> prima.presenze_2025 + 1 THEN
        RAISE EXCEPTION 'una lettura vera deve aggiungere 1 presenza: % invece di %', dopo.presenze_2025, prima.presenze_2025 + 1;
    END IF;
    IF dopo.persone_entrate <> prima.persone_entrate + 3 OR dopo.biglietti_entrati <> prima.biglietti_entrati + 1 THEN
        RAISE EXCEPTION 'una lettura vera sul biglietto da 3 persone deve aggiungere 3 persone e 1 biglietto: % e % invece di % e %',
            dopo.persone_entrate, dopo.biglietti_entrati, prima.persone_entrate + 3, prima.biglietti_entrati + 1;
    END IF;
    RAISE NOTICE 'ok: una lettura vera cambia le due viste (+1 presenza, +3 persone, +1 biglietto)';
END
$p$;

-- 3. Le colonne, i nomi e l'ordine delle due viste sono quelli di V011.
DO $p$
DECLARE a text; b text;
BEGIN
    SELECT string_agg(column_name || ' ' || data_type, ', ' ORDER BY ordinal_position) INTO a
      FROM information_schema.columns WHERE table_schema = 'kpi' AND table_name = 'presenze_giornaliere';
    SELECT string_agg(column_name || ' ' || data_type, ', ' ORDER BY ordinal_position) INTO b
      FROM information_schema.columns WHERE table_schema = 'kpi' AND table_name = 'visitatori_unici';
    IF a IS DISTINCT FROM 'edizione smallint, giorno date, codice_padiglione text, presenze integer' THEN
        RAISE EXCEPTION 'colonne di kpi.presenze_giornaliere cambiate: %', a;
    END IF;
    IF b IS DISTINCT FROM 'edizione smallint, biglietti_venduti integer, persone_con_biglietto integer, biglietti_entrati integer, visitatori_unici integer' THEN
        RAISE EXCEPTION 'colonne di kpi.visitatori_unici cambiate: %', b;
    END IF;
    RAISE NOTICE 'ok: le colonne delle due viste sono quelle di V011';
END
$p$;

-- 4. I permessi restano quelli di prima: ruolo_analisi e ruolo_api leggono ancora le due viste.
DO $p$
BEGIN
    IF NOT (has_table_privilege('ruolo_analisi', 'kpi.presenze_giornaliere', 'SELECT')
        AND has_table_privilege('ruolo_analisi', 'kpi.visitatori_unici', 'SELECT')
        AND has_table_privilege('ruolo_api', 'kpi.presenze_giornaliere', 'SELECT')
        AND has_table_privilege('ruolo_api', 'kpi.visitatori_unici', 'SELECT')) THEN
        RAISE EXCEPTION 'un permesso di lettura sulle due viste è andato perso';
    END IF;
    RAISE NOTICE 'ok: ruolo_analisi e ruolo_api leggono ancora le due viste';
END
$p$;

ROLLBACK;
\echo 'ok: la prova di V019 è finita e la transazione è annullata'
