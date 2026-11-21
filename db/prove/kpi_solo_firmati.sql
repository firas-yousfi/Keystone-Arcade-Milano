-- Prova di V018: nelle viste dei KPI «venduto» vuol dire contratto firmato (decisione del 21/11/2026).
--
-- `kpi.saturazione` e `kpi.ricavo_per_mq` contavano come venduto ogni contratto non annullato, quindi anche un preventivo
-- «in approvazione» o «da firmare», scaduto o no, mentre l'API e l'app danno libero lo stand di un preventivo scaduto.
-- Sul 2024 e sul 2025 non cambia niente (sono tutti firmati); con i contratti 2026 sì.
--
-- Si lancia dopo le migrazioni (V001–V018), con i dati caricati oppure no: crea dentro una transazione tre contratti 2026
-- inventati (un preventivo «da firmare», uno «in approvazione» e un contratto «firmato», su quattro stand inventati) e
-- guarda le due viste prima e dopo. Alla fine annulla tutto con ROLLBACK. Non usa nessun dato vero.
--   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/kpi_solo_firmati.sql
-- Ogni controllo riuscito stampa una riga che comincia con «ok»; al primo errore lo script si ferma.
-- Nessun errore e «TUTTE LE PROVE SONO RIUSCITE» in fondo = i preventivi non firmati non contano come venduti.

\set ON_ERROR_STOP on
\set QUIET on
\o /dev/null
SET client_min_messages = notice;

BEGIN;

-- L'edizione, il padiglione e le righe di contratto di prova: se le edizioni ci sono già non si toccano.
INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate) VALUES
    (2025, '2025-12-19', '2025-12-21', true), (2026, '2026-12-18', '2026-12-20', true)
    ON CONFLICT DO NOTHING;
INSERT INTO pulito.padiglione (codice, nome, capienza) VALUES ('P1', 'Padiglione di prova 1', 14000)
    ON CONFLICT DO NOTHING;
INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal) VALUES
    ('P1-Z81', 'P1', 10, 'linea', 2025), ('P1-Z82', 'P1', 10, 'linea', 2025),
    ('P1-Z83', 'P1', 10, 'linea', 2025), ('P1-Z84', 'P1', 10, 'linea', 2025);
INSERT INTO commerciale.espositore (id_espositore, ragione_sociale, email_referente) VALUES
    ('ESP9801', 'Azienda di prova', 'prova-kpi@esempio.test');

-- Una misura di tutto quello che le due viste dicono sul padiglione P1 del 2026 (0 dove la vista non ha la riga).
CREATE FUNCTION pg_temp.misura(OUT stand_venduti integer, OUT mq_venduti numeric, OUT contratti integer, OUT imponibile numeric)
LANGUAGE plpgsql AS $f$
BEGIN
    SELECT coalesce(s.stand_venduti, 0), coalesce(s.mq_venduti, 0)
      INTO stand_venduti, mq_venduti
      FROM (SELECT 1) AS uno
      LEFT JOIN kpi.saturazione AS s ON s.edizione = 2026 AND s.codice_padiglione = 'P1';
    SELECT coalesce(r.contratti, 0), coalesce(r.imponibile_eur, 0)
      INTO contratti, imponibile
      FROM (SELECT 1) AS uno
      LEFT JOIN kpi.ricavo_per_mq AS r ON r.edizione = 2026 AND r.codice_padiglione = 'P1';
END $f$;

CREATE TEMP TABLE misure (momento text PRIMARY KEY, stand_venduti integer, mq_venduti numeric, contratti integer, imponibile numeric);
INSERT INTO misure SELECT 'prima', * FROM pg_temp.misura();

-- Due preventivi non firmati (1.000 € l'uno, con la loro riga di area) e uno annullato.
INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, creato_il) VALUES
    ('C2026-9801', 2026, 'ESP9801', 'P1-Z81', NULL, 1000.00, 0, 1000.00, false, 'da firmare', now()),
    ('C2026-9802', 2026, 'ESP9801', 'P1-Z82', NULL, 1000.00, 0, 1000.00, false, 'in approvazione', now() - interval '40 days'),
    ('C2026-9803', 2026, 'ESP9801', 'P1-Z83', NULL, 1000.00, 0, 1000.00, false, 'annullato', now());
INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, prezzo_unitario_eur, importo_eur) VALUES
    ('C2026-9801', 1, 'SPAZIO-P1', 'Area espositiva', 10, 100.00, 1000.00),
    ('C2026-9802', 1, 'SPAZIO-P1', 'Area espositiva', 10, 100.00, 1000.00),
    ('C2026-9803', 1, 'SPAZIO-P1', 'Area espositiva', 10, 100.00, 1000.00);
INSERT INTO misure SELECT 'con i preventivi', * FROM pg_temp.misura();

-- Un contratto firmato (1.000 €).
INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato) VALUES
    ('C2026-9804', 2026, 'ESP9801', 'P1-Z84', '2026-11-20', 1000.00, 0, 1000.00, false, 'firmato');
INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, prezzo_unitario_eur, importo_eur) VALUES
    ('C2026-9804', 1, 'SPAZIO-P1', 'Area espositiva', 10, 100.00, 1000.00);
INSERT INTO misure SELECT 'con il firmato', * FROM pg_temp.misura();

-- ---------------------------------------------------------------- i controlli

\o
DO $prova$
DECLARE
    prima misure%ROWTYPE;
    preventivi misure%ROWTYPE;
    firmato misure%ROWTYPE;
BEGIN
    SELECT * INTO prima FROM misure WHERE momento = 'prima';
    SELECT * INTO preventivi FROM misure WHERE momento = 'con i preventivi';
    SELECT * INTO firmato FROM misure WHERE momento = 'con il firmato';

    -- 1. Un preventivo «da firmare», uno «in approvazione» (scaduto da 10 giorni) e uno annullato non cambiano niente.
    IF preventivi.stand_venduti <> prima.stand_venduti OR preventivi.mq_venduti <> prima.mq_venduti THEN
        RAISE EXCEPTION 'kpi.saturazione conta come venduti i preventivi non firmati: stand % invece di %, m² % invece di %',
            preventivi.stand_venduti, prima.stand_venduti, preventivi.mq_venduti, prima.mq_venduti;
    END IF;
    RAISE NOTICE 'ok   kpi.saturazione: i preventivi non firmati non sono venduti (stand % e % m² come prima)', prima.stand_venduti, prima.mq_venduti;
    IF preventivi.contratti <> prima.contratti OR preventivi.imponibile <> prima.imponibile THEN
        RAISE EXCEPTION 'kpi.ricavo_per_mq conta i preventivi non firmati: contratti % invece di %, imponibile % invece di %',
            preventivi.contratti, prima.contratti, preventivi.imponibile, prima.imponibile;
    END IF;
    RAISE NOTICE 'ok   kpi.ricavo_per_mq: i preventivi non firmati non fanno ricavo (% contratti e % € come prima)', prima.contratti, prima.imponibile;

    -- 2. Il contratto firmato conta, una volta sola.
    IF firmato.stand_venduti <> prima.stand_venduti + 1 OR firmato.mq_venduti <> prima.mq_venduti + 10 THEN
        RAISE EXCEPTION 'kpi.saturazione non conta il contratto firmato: stand % (attesi %), m² % (attesi %)',
            firmato.stand_venduti, prima.stand_venduti + 1, firmato.mq_venduti, prima.mq_venduti + 10;
    END IF;
    RAISE NOTICE 'ok   kpi.saturazione: il contratto firmato è un stand venduto in più e 10 m² in più';
    IF firmato.contratti <> prima.contratti + 1 OR firmato.imponibile <> prima.imponibile + 1000 THEN
        RAISE EXCEPTION 'kpi.ricavo_per_mq non conta il contratto firmato: contratti % (attesi %), imponibile % (atteso %)',
            firmato.contratti, prima.contratti + 1, firmato.imponibile, prima.imponibile + 1000;
    END IF;
    RAISE NOTICE 'ok   kpi.ricavo_per_mq: il contratto firmato è un contratto in più e 1.000 € in più';
END
$prova$;

ROLLBACK;

\echo 'TUTTE LE PROVE SONO RIUSCITE'
