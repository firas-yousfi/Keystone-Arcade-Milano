-- Prova dell'isolamento degli espositori (M2 - T14).
--
-- Si lancia dopo le migrazioni (V001–V016), con i dati caricati oppure no: crea dentro una transazione due espositori
-- d'esempio (ESP9001 e ESP9002, con stand, contratti e visite inventati) e tre ruoli del database, e alla fine
-- annulla tutto con ROLLBACK. Non usa nessun espositore vero.
--   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/isolamento.sql
-- Ogni controllo riuscito stampa una riga che comincia con «ok»; al primo errore lo script si ferma.
-- Nessun errore e «TUTTE LE PROVE SONO RIUSCITE» in fondo = l'isolamento regge.

\set ON_ERROR_STOP on
\set QUIET on
\o /dev/null
SET client_min_messages = notice;

BEGIN;

-- ---------------------------------------------------------------- dati e ruoli d'esempio (annullati alla fine)

-- L'edizione e il padiglione ci sono già se i dati sono caricati: in quel caso non si toccano.
INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate) VALUES (2025, '2025-12-19', '2025-12-21', true)
    ON CONFLICT DO NOTHING;
INSERT INTO pulito.padiglione (codice, nome, capienza) VALUES ('P1', 'Padiglione di prova 1', 14000)
    ON CONFLICT DO NOTHING;
INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal) VALUES
    ('P1-Z91', 'P1', 9, 'linea', 2025), ('P1-Z92', 'P1', 9, 'linea', 2025), ('P1-Z93', 'P1', 9, 'linea', 2025);
INSERT INTO commerciale.espositore (id_espositore, ragione_sociale, email_referente) VALUES
    ('ESP9001', 'Azienda di prova A', 'prova-a@esempio.test'),
    ('ESP9002', 'Azienda di prova B', 'prova-b@esempio.test');
-- A ha lo stand P1-Z91 (firmato) e un contratto annullato su P1-Z93; B ha lo stand P1-Z92.
INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato) VALUES
    ('C2025-9001', 2025, 'ESP9001', 'P1-Z91', '2025-10-01', 1000.00, 0, 1000.00, false, 'firmato'),
    ('C2025-9002', 2025, 'ESP9002', 'P1-Z92', '2025-10-01', 1000.00, 0, 1000.00, false, 'firmato'),
    ('C2025-9003', 2025, 'ESP9001', 'P1-Z93', NULL, 1000.00, 0, 1000.00, false, 'annullato');
-- Visite: A 5 + 7 + 3 = 15 in tre ore; B 100 + 200 = 300 in due ore; lo stand annullato 99.
INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga) VALUES
    ('P1-Z91', '2025-12-20', '10:00', 'reale', 2025, 5, 90000001),
    ('P1-Z91', '2025-12-20', '11:00', 'reale', 2025, 7, 90000002),
    ('P1-Z91', '2025-12-20', '12:00', 'reale', 2025, 3, 90000003),
    ('P1-Z92', '2025-12-20', '10:00', 'reale', 2025, 100, 90000004),
    ('P1-Z92', '2025-12-20', '11:00', 'reale', 2025, 200, 90000005),
    ('P1-Z93', '2025-12-20', '10:00', 'reale', 2025, 99, 90000006);

-- I tre ruoli: A e B sono due espositori, C è un ruolo di espositore che nessuna riga collega a un espositore.
CREATE ROLE espositore_prova_a NOLOGIN IN ROLE ruolo_espositore;
CREATE ROLE espositore_prova_b NOLOGIN IN ROLE ruolo_espositore;
CREATE ROLE espositore_prova_c NOLOGIN IN ROLE ruolo_espositore;
INSERT INTO accesso.ruolo_database_espositore (nome_ruolo, id_espositore) VALUES
    ('espositore_prova_a', 'ESP9001'), ('espositore_prova_b', 'ESP9002');
-- Su un database dove chi lancia la prova non è superutente, per provare serve poter assumere i tre ruoli.
GRANT espositore_prova_a, espositore_prova_b, espositore_prova_c TO CURRENT_USER;

-- ---------------------------------------------------------------- strumenti di prova

-- Il numero che la query restituisce quando la legge il ruolo indicato.
CREATE FUNCTION pg_temp.conta_come(ruolo text, query text) RETURNS bigint
LANGUAGE plpgsql AS $f$
DECLARE
    n bigint;
BEGIN
    EXECUTE format('SET LOCAL ROLE %I', ruolo);
    EXECUTE query INTO n;
    RESET ROLE;
    RETURN n;
END $f$;

-- L'istruzione, eseguita dal ruolo indicato, deve essere rifiutata: «permesso negato», oppure «la vista non si può
-- scrivere» (la vista unisce tre tabelle e non è modificabile: PostgreSQL lo dice prima di guardare i permessi).
CREATE FUNCTION pg_temp.deve_essere_negata(ruolo text, istruzione text) RETURNS void
LANGUAGE plpgsql AS $f$
BEGIN
    EXECUTE format('SET LOCAL ROLE %I', ruolo);
    BEGIN
        EXECUTE istruzione;
    EXCEPTION WHEN insufficient_privilege OR object_not_in_prerequisite_state THEN
        RESET ROLE;
        RAISE NOTICE 'ok   negata a %: %', ruolo, istruzione;
        RETURN;
    WHEN OTHERS THEN
        RESET ROLE;
        RAISE EXCEPTION 'RIFIUTATA PER UN ALTRO MOTIVO (% - %): %', SQLSTATE, SQLERRM, istruzione;
    END;
    RESET ROLE;
    RAISE EXCEPTION 'NON È STATA NEGATA a %: %', ruolo, istruzione;
END $f$;

-- Il valore trovato deve essere quello atteso.
CREATE FUNCTION pg_temp.deve_essere(descrizione text, trovato bigint, atteso bigint) RETURNS void
LANGUAGE plpgsql AS $f$
BEGIN
    IF trovato IS DISTINCT FROM atteso THEN
        RAISE EXCEPTION 'NON TORNA (%): atteso %, trovato %', descrizione, atteso, trovato;
    END IF;
    RAISE NOTICE 'ok   %: %', descrizione, trovato;
END $f$;

-- ---------------------------------------------------------------- 1. A vede le visite del suo stand, e solo quelle

SELECT pg_temp.deve_essere('A: righe di visite del suo stand', pg_temp.conta_come('espositore_prova_a', 'SELECT count(*) FROM portale.visite_mio_stand'), 3);
SELECT pg_temp.deve_essere('A: visite del suo stand (5 + 7 + 3)', pg_temp.conta_come('espositore_prova_a', 'SELECT sum(scansioni) FROM portale.visite_mio_stand'), 15);
SELECT pg_temp.deve_essere('A: righe di uno stand diverso dal suo', pg_temp.conta_come('espositore_prova_a', $$SELECT count(*) FROM portale.visite_mio_stand WHERE codice_stand <> 'P1-Z91'$$), 0);

-- ---------------------------------------------------------------- 2. A chiede lo stand di B: zero righe

SELECT pg_temp.deve_essere('A chiede le visite dello stand di B', pg_temp.conta_come('espositore_prova_a', $$SELECT count(*) FROM portale.visite_mio_stand WHERE codice_stand = 'P1-Z92'$$), 0);
SELECT pg_temp.deve_essere('A chiede le visite dello stand di un contratto annullato', pg_temp.conta_come('espositore_prova_a', $$SELECT count(*) FROM portale.visite_mio_stand WHERE codice_stand = 'P1-Z93'$$), 0);

-- ---------------------------------------------------------------- 3. B, all'inverso

SELECT pg_temp.deve_essere('B: righe di visite del suo stand', pg_temp.conta_come('espositore_prova_b', 'SELECT count(*) FROM portale.visite_mio_stand'), 2);
SELECT pg_temp.deve_essere('B: visite del suo stand (100 + 200)', pg_temp.conta_come('espositore_prova_b', 'SELECT sum(scansioni) FROM portale.visite_mio_stand'), 300);
SELECT pg_temp.deve_essere('B chiede le visite dello stand di A', pg_temp.conta_come('espositore_prova_b', $$SELECT count(*) FROM portale.visite_mio_stand WHERE codice_stand = 'P1-Z91'$$), 0);

-- ---------------------------------------------------------------- 4. Chi non è collegato a un espositore non vede niente

SELECT pg_temp.deve_essere('un ruolo di espositore senza riga in accesso.ruolo_database_espositore', pg_temp.conta_come('espositore_prova_c', 'SELECT count(*) FROM portale.visite_mio_stand'), 0);
SELECT pg_temp.deve_essere('chi non è un espositore (l''amministratore del database)', (SELECT count(*) FROM portale.visite_mio_stand), 0);

-- ---------------------------------------------------------------- 4 bis. Una funzione scritta da A non vede le righe di B

-- Senza `security_barrier` il pianificatore può far girare prima del filtro una funzione dell'utente (qui una
-- funzione temporanea, a costo bassissimo) e farle vedere anche le righe degli altri: la funzione le annota in una tabella.
CREATE TEMP TABLE spiate (valore integer);
GRANT INSERT ON spiate TO espositore_prova_a;
SET LOCAL ROLE espositore_prova_a;
CREATE FUNCTION pg_temp.spia(v integer) RETURNS boolean LANGUAGE plpgsql COST 0.00001 AS $f$
BEGIN
    INSERT INTO pg_temp.spiate VALUES (v);
    RETURN true;
END $f$;
-- Chi interroga può anche spingere il pianificatore a leggere prima le visite e poi a collegarle all'espositore.
SET LOCAL enable_nestloop = off;
SET LOCAL enable_mergejoin = off;
SET LOCAL enable_indexscan = off;
SET LOCAL enable_bitmapscan = off;
SELECT count(*) FROM portale.visite_mio_stand WHERE pg_temp.spia(scansioni::integer);
RESET ROLE;
RESET enable_nestloop;
RESET enable_mergejoin;
RESET enable_indexscan;
RESET enable_bitmapscan;
SELECT pg_temp.deve_essere('A: valori dell''altro espositore o dello stand annullato visti da una sua funzione (100, 200, 99)', (SELECT count(*) FROM spiate WHERE valore IN (100, 200, 99)), 0);
SELECT pg_temp.deve_essere('A: valori del suo stand visti dalla sua funzione (5, 7, 3)', (SELECT count(*) FROM spiate WHERE valore IN (5, 7, 3)), 3);

-- ---------------------------------------------------------------- 5. L'espositore non legge nessuna tabella e non può diventare un altro

SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM pulito.visita_oraria');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM pulito.ingresso');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM pulito.biglietto');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM pulito.contatto');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM commerciale.contratto');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM commerciale.espositore');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM commerciale.stand');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM accesso.utente');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM accesso.ruolo_database_espositore');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM kpi.presenze_giornaliere');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM kpi.costo_per_contatto');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM grezzo.contatti_2025');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'SELECT 1 FROM quarantena.riga_quarantena');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'INSERT INTO portale.visite_mio_stand (edizione, codice_stand, data, ora, scansioni, origine) VALUES (2025, ''P1-Z91'', ''2025-12-20'', ''13:00'', 1, ''reale'')');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'UPDATE portale.visite_mio_stand SET scansioni = 0');
SELECT pg_temp.deve_essere_negata('espositore_prova_a', 'DELETE FROM portale.visite_mio_stand');
-- Non può diventare un altro ruolo: SET ROLE si controlla sul ruolo con cui ci si è collegati, che qui è l'amministratore
-- del database, quindi si guardano le appartenenze (chi è collegato come A può assumere solo i ruoli di cui è membro).
DO $q$
DECLARE
    altro text;
BEGIN
    FOREACH altro IN ARRAY ARRAY['espositore_prova_b', 'espositore_prova_c', 'ruolo_api', 'ruolo_analisi', current_user::text] LOOP
        IF pg_has_role('espositore_prova_a', altro, 'MEMBER') THEN
            RAISE EXCEPTION 'il ruolo di A può diventare %', altro;
        END IF;
    END LOOP;
    RAISE NOTICE 'ok   il ruolo di A non è membro di nessun altro ruolo: non può diventare B, l''API, l''analisi o l''amministratore';
END $q$;

-- ---------------------------------------------------------------- 6. Cosa può leggere in tutto il gruppo degli espositori

DO $q$
DECLARE
    troppi text;
BEGIN
    -- Nessuna tabella, vista o sequenza, a parte la vista dell'espositore.
    SELECT string_agg(n.nspname || '.' || c.relname, ', ') INTO troppi
      FROM pg_class AS c
      JOIN pg_namespace AS n ON n.oid = c.relnamespace
     WHERE c.relkind IN ('r', 'v', 'm', 'p', 'f', 'S')
       AND n.nspname NOT IN ('pg_catalog', 'information_schema', 'pg_toast')
       AND n.nspname NOT LIKE 'pg_temp%'
       AND (n.nspname || '.' || c.relname) <> 'portale.visite_mio_stand'
       AND (has_table_privilege('ruolo_espositore', c.oid, 'SELECT, INSERT, UPDATE, DELETE, TRUNCATE, REFERENCES, TRIGGER')
            OR has_any_column_privilege('ruolo_espositore', c.oid, 'SELECT, INSERT, UPDATE, REFERENCES'));
    IF troppi IS NOT NULL THEN
        RAISE EXCEPTION 'ruolo_espositore ha permessi su: %', troppi;
    END IF;
    RAISE NOTICE 'ok   ruolo_espositore non ha nessun permesso su tabelle o viste, tranne portale.visite_mio_stand';

    -- Nessuno schema a parte `portale` (public non ha oggetti).
    SELECT string_agg(nspname, ', ') INTO troppi
      FROM pg_namespace
     WHERE nspname NOT IN ('pg_catalog', 'information_schema', 'pg_toast', 'portale', 'public')
       AND nspname NOT LIKE 'pg_temp%' AND nspname NOT LIKE 'pg_toast_temp%'
       AND has_schema_privilege('ruolo_espositore', oid, 'USAGE, CREATE');
    IF troppi IS NOT NULL THEN
        RAISE EXCEPTION 'ruolo_espositore ha permessi sugli schemi: %', troppi;
    END IF;
    IF has_schema_privilege('ruolo_espositore', 'portale', 'CREATE') OR has_schema_privilege('ruolo_espositore', 'public', 'CREATE') THEN
        RAISE EXCEPTION 'ruolo_espositore può creare oggetti';
    END IF;
    RAISE NOTICE 'ok   ruolo_espositore usa solo lo schema portale e non può creare oggetti';
END $q$;

-- ---------------------------------------------------------------- 7. Nessuna vista esposta ha dati di singole persone

DO $q$
DECLARE
    trovate text;
BEGIN
    SELECT string_agg(n.nspname || '.' || c.relname || '.' || a.attname, ', ') INTO trovate
      FROM pg_class AS c
      JOIN pg_namespace AS n ON n.oid = c.relnamespace
      JOIN pg_attribute AS a ON a.attrelid = c.oid AND a.attnum > 0 AND NOT a.attisdropped
     WHERE c.relkind IN ('v', 'm')
       AND n.nspname IN ('portale', 'kpi')
       AND a.attname ~ '(^|_)(email|nome|referente|fascia|provincia|minore|nascita|password|telefono)(_|$)'
       AND a.attname NOT IN ('nome_padiglione');
    IF trovate IS NOT NULL THEN
        RAISE EXCEPTION 'colonne con dati di persone nelle viste esposte: %', trovate;
    END IF;
    IF EXISTS (SELECT 1 FROM pg_class AS c JOIN pg_namespace AS n ON n.oid = c.relnamespace
                WHERE n.nspname = 'portale' AND c.relkind IN ('r', 'p', 'f', 'm')) THEN
        RAISE EXCEPTION 'nello schema portale ci sono solo viste, non tabelle';
    END IF;
    RAISE NOTICE 'ok   nelle viste degli schemi portale e kpi non ci sono colonne con email, nomi, fasce d''età o province';
END $q$;

\o
\echo TUTTE LE PROVE SONO RIUSCITE

ROLLBACK;
