-- Prova dei vincoli dello schema v0 (M2 - T3, passo 7).
--
-- Si lancia dopo le migrazioni (come nel LEGGIMI.md). Mette qualche riga di prova dentro una
-- transazione e alla fine la annulla: il database resta vuoto (la task chiede solo la struttura).
--
-- Ogni caso che deve fallire dice anche QUALE vincolo deve scattare: se la riga viene rifiutata
-- da un altro vincolo, la prova si ferma. Ogni caso che deve riuscire dice perché.
-- Ogni riuscita stampa una riga che comincia con «ok»; al primo errore lo script si ferma.

\set ON_ERROR_STOP on
\set QUIET on
-- i risultati delle SELECT di servizio non servono: restano solo le righe «ok» (messaggi)
\o /dev/null
SET client_min_messages = notice;

BEGIN;

-- ---------------------------------------------------------------- strumenti di prova

-- L'istruzione deve fallire, e per il vincolo indicato (per un NOT NULL: «NOT NULL colonna»).
CREATE FUNCTION pg_temp.deve_fallire(istruzione text, vincolo_atteso text) RETURNS void
LANGUAGE plpgsql AS $f$
DECLARE
    vincolo text;
    colonna text;
    codice text;
BEGIN
    BEGIN
        EXECUTE istruzione;
    EXCEPTION WHEN OTHERS THEN
        GET STACKED DIAGNOSTICS vincolo = CONSTRAINT_NAME, colonna = COLUMN_NAME, codice = RETURNED_SQLSTATE;
        -- 23502 = not_null_violation: dalla versione 18 il NOT NULL ha un nome, prima no
        IF codice = '23502' THEN
            vincolo := 'NOT NULL ' || colonna;
        END IF;
        IF vincolo IS DISTINCT FROM vincolo_atteso THEN
            RAISE EXCEPTION 'FALLITA PER UN ALTRO MOTIVO: attesa "%", scattata "%" (%)', vincolo_atteso, vincolo, SQLERRM;
        END IF;
        RAISE NOTICE 'ok   fallisce: %', vincolo_atteso;
        RETURN;
    END;
    RAISE EXCEPTION 'NON È FALLITA (doveva scattare %): %', vincolo_atteso, istruzione;
END $f$;

-- L'istruzione deve riuscire.
CREATE FUNCTION pg_temp.deve_riuscire(istruzione text, perche text) RETURNS void
LANGUAGE plpgsql AS $f$
BEGIN
    EXECUTE istruzione;
    RAISE NOTICE 'ok   riesce:   %', perche;
END $f$;

-- ---------------------------------------------------------------- righe di prova (annullate alla fine)

INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate) VALUES
    (2024, '2024-12-20', '2024-12-22', true),
    (2025, '2025-12-19', '2025-12-21', true),
    (2026, '2026-12-18', '2026-12-20', false);
INSERT INTO pulito.padiglione (codice, nome) VALUES ('P1', 'Padiglione di prova 1'), ('P2', 'Padiglione di prova 2');
INSERT INTO pulito.varco (codice, nome_2024, codice_padiglione) VALUES ('P1-Nord', 'P1 Nord', 'P1'), ('P2-Ovest', 'P2 Ovest', 'P2');
INSERT INTO pulito.tipo_biglietto (codice, nome, nome_2024, persone, validita, titolare_adulto)
    VALUES ('intero', 'Giornaliero intero', 'Intero', 1, 'giorno', false);
INSERT INTO pulito.ordine (id_ordine, edizione, data_acquisto, canale) VALUES ('O25-0001', 2025, '2025-11-01 10:00+01', 'Online');
INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, trattato_come_minore)
    VALUES ('T25-0001', 'O25-0001', 'intero', '2025-12-19', 20.00, 1, '25-34', false);
INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal) VALUES
    ('P1-A01', 'P1', 18, 'linea', 2024),
    ('P1-A02', 'P1', 12, 'angolo', 2024),
    ('P1-B01', 'P1', 9, 'linea', 2024),
    ('P1-B02', 'P1', 9, 'linea', 2024),
    ('P1-B03', 'P1', 9, 'linea', 2024);
INSERT INTO commerciale.espositore (id_espositore, ragione_sociale, partita_iva, email_referente) VALUES
    ('ESP001', 'Azienda di prova 1', '00000000001', 'prova1@esempio.test'),
    ('ESP002', 'Azienda di prova 2', NULL, 'prova2@esempio.test');
INSERT INTO accesso.ruolo (codice, descrizione) VALUES
    ('amministratore', 'prova'), ('commerciale', 'prova'), ('staff', 'prova'), ('espositore', 'prova');

-- ---------------------------------------------------------------- contratti

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2025-0001', 2025, 'ESP001', 'P1-A01', '2025-07-18', 1000.00, 0, 1000.00, true, 'firmato')
$q$, 'un contratto firmato');

-- Un solo contratto per stand ed edizione.
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2025-0002', 2025, 'ESP002', 'P1-A01', '2025-07-19', 1000.00, 0, 1000.00, false, 'firmato')
$q$, 'uq_contratto_edizione_stand');

-- Lo stesso stand in un'altra edizione si può vendere.
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2024-0001', 2024, NULL, 'P1-A01', '2024-07-01', 1000.00, 0, 1000.00, false, 'firmato')
$q$, 'lo stesso stand in un''altra edizione, e un contratto senza espositore (2024, M2 - T8)');

-- Un preventivo annullato non tiene occupato lo stand (il vincolo vale per i contratti non annullati).
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0001', 2026, 'ESP001', 'P1-A02', 500.00, 0, 500.00, false, 'annullato'),
           ('C2026-0002', 2026, 'ESP002', 'P1-A02', 500.00, 0, 500.00, false, 'da firmare')
$q$, 'un preventivo annullato e uno nuovo sullo stesso stand');

-- Sconto fra 0 e 20%: il 25% fallisce (l'imponibile è coerente, così scatta solo questo vincolo).
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0003', 2026, 'ESP001', 'P1-A01', 1000.00, 0.25, 750.00, false, 'da firmare')
$q$, 'ck_contratto_sconto');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0004', 2026, 'ESP001', 'P1-A01', 1000.00, 0.20, 800.00, false, 'in approvazione')
$q$, 'uno sconto del 20%');

SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0005', 2026, 'ESP001', 'P1-B03', 1000.00, 0.10, 950.00, false, 'da firmare')
$q$, 'ck_contratto_imponibile');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2025-0009', 2026, 'ESP001', 'P1-B03', 1000.00, 0, 1000.00, false, 'da firmare')
$q$, 'ck_contratto_id');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0006', 2026, 'ESP001', 'P1-B03', 1000.00, 0, 1000.00, false, 'firmato')
$q$, 'ck_contratto_firma');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0007', 2026, 'ESP001', 'P1-B03', 1000.00, 0, 1000.00, false, 'venduto')
$q$, 'ck_contratto_stato');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0008', 2026, 'ESP999', 'P1-B01', 1000.00, 0, 1000.00, false, 'da firmare')
$q$, 'fk_contratto_espositore');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, chiusore)
    VALUES ('C2026-0009', 2026, 'ESP001', 'P1-B02', 1000.00, 0, 1000.00, false, 'da firmare', 999999)
$q$, 'fk_contratto_chiusore');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand,
        imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato)
    VALUES ('C2026-0010', 2026, 'ESP001', NULL, 1000.00, 0, 1000.00, false, 'da firmare')
$q$, 'NOT NULL codice_stand');

-- Righe e pagamenti.
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, prezzo_unitario_eur, importo_eur)
    VALUES ('C2025-0001', 1, 'SPAZIO-P1', 'Area espositiva P1-A01', 18, 55.55, 999.90)
$q$, 'una riga con importo = quantità per prezzo');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, quantita, prezzo_unitario_eur, importo_eur)
    VALUES ('C2025-0001', 2, 'EX-EL3', 1, 100.00, 90.00)
$q$, 'ck_riga_contratto_importo');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, quantita, prezzo_unitario_eur, importo_eur)
    VALUES ('C2025-0001', 3, 'SPAZIO', 1, 100.00, 100.00)
$q$, 'ck_riga_contratto_codice');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, quantita, prezzo_unitario_eur, importo_eur)
    VALUES ('C2025-0001', 1, 'EX-EL6', 1, 100.00, 100.00)
$q$, 'pk_riga_contratto');

-- Nessun vincolo d'ordine fra le scadenze: nel 2025 un acconto scade dopo il saldo (C2025-0120).
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.pagamento (id_contratto, tipo, scadenza, importo_previsto_eur, pagato_il)
    VALUES ('C2025-0001', 'acconto', '2025-11-30', 300.00, '2025-12-01'),
           ('C2025-0001', 'saldo',   '2025-11-19', 700.00, NULL)
$q$, 'un acconto che scade dopo il saldo, e pagato dopo il saldo');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.pagamento (id_contratto, tipo, scadenza, importo_previsto_eur, pagato_il, importo_eur)
    VALUES ('C2024-0001', 'acconto', '2024-07-16', 300.00, NULL, 300.00)
$q$, 'ck_pagamento_importo');

-- ---------------------------------------------------------------- utenti: password di staff ed espositori

SELECT pg_temp.deve_fallire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo) VALUES ('staff1@esempio.test', 'Staff di prova', 'staff')
$q$, 'ck_utente_password_obbligatoria');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, id_espositore) VALUES ('esp1@esempio.test', 'Espositore di prova', 'espositore', 'ESP001')
$q$, 'ck_utente_password_obbligatoria');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo) VALUES ('commerciale1@esempio.test', 'Commerciale di prova', 'commerciale')
$q$, 'un commerciale senza password_hash');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, password_hash)
    VALUES ('staff2@esempio.test', 'Staff di prova 2', 'staff', '{bcrypt}$2a$10$impronta.di.prova.non.una.password.vera')
$q$, 'uno staff con password_hash');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, id_espositore, password_hash)
    VALUES ('esp2@esempio.test', 'Espositore di prova 2', 'espositore', 'ESP002', '{bcrypt}$2a$10$impronta.di.prova.non.una.password.vera')
$q$, 'un espositore con password_hash e con il suo espositore');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, password_hash)
    VALUES ('amministratore1@esempio.test', 'Amministratore di prova', 'amministratore', '{bcrypt}$2a$10$x')
$q$, 'ck_utente_password_assente');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, password_hash)
    VALUES ('esp3@esempio.test', 'Espositore senza espositore', 'espositore', '{bcrypt}$2a$10$x')
$q$, 'ck_utente_espositore');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, password_hash)
    VALUES ('staff3@esempio.test', 'Staff con password vuota', 'staff', '')
$q$, 'ck_utente_password_vuota');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO accesso.utente (email, nome, codice_ruolo, password_hash)
    VALUES ('Staff4@Esempio.test', 'Email con le maiuscole', 'staff', '{bcrypt}$2a$10$x')
$q$, 'ck_utente_email');
DO $q$
BEGIN
    IF (SELECT deve_cambiare_password FROM accesso.utente WHERE email = 'staff2@esempio.test') IS NOT TRUE THEN
        RAISE EXCEPTION 'deve_cambiare_password doveva valere vero per un utente nuovo';
    END IF;
    RAISE NOTICE 'ok   deve_cambiare_password vale vero per un utente nuovo';
END $q$;

-- ---------------------------------------------------------------- listino

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, prezzo_unitario_eur, categoria) VALUES
        (2026, 'SPAZIO-P1', 'Area P1', 'm²', 190.00, 'area');
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, categoria, percentuale) VALUES
        (2026, 'MAGG-ANGOLO', 'Maggiorazione angolo', '% su area', 'maggiorazione', 0.10);
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, prezzo_unitario_eur, disponibilita, categoria) VALUES
        (2026, 'SP-STAGE', 'Naming Main Stage', 'pacchetto', 12000.00, 1, 'sponsorizzazione')
$q$, 'un''area, una maggiorazione a percentuale e una sponsorizzazione con disponibilità');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, prezzo_unitario_eur, disponibilita, categoria)
    VALUES (2026, 'SP-BADGE', 'Badge', 3000.00, 0, 'sponsorizzazione')
$q$, 'ck_voce_listino_disponibilita');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, prezzo_unitario_eur, disponibilita, categoria)
    VALUES (2026, 'SPAZIO-P2', 'Area P2', 150.00, 5, 'area')
$q$, 'ck_voce_listino_disponibilita');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, prezzo_unitario_eur, categoria, percentuale)
    VALUES (2026, 'SPAZIO-P3', 'Area P3', 110.00, 'area', 0.10)
$q$, 'ck_voce_listino_percentuale');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.voce_listino (edizione, codice, voce, prezzo_unitario_eur, categoria)
    VALUES (2026, 'ALTRO-X', 'Prefisso sconosciuto', 10.00, 'extra')
$q$, 'ck_voce_listino_codice');

-- ---------------------------------------------------------------- fiera: biglietti, ingressi, visite

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('tornelli_2025', 1, 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:00:00+01', '2025-12-19', true, 'ingresso', 1)
$q$, 'un ingresso: l''origine vale «reale» se non la scrivo, il giorno è quello italiano');
DO $q$
BEGIN
    IF (SELECT origine FROM pulito.ingresso WHERE riga_grezza = 1) <> 'reale' THEN
        RAISE EXCEPTION 'origine doveva valere reale';
    END IF;
    RAISE NOTICE 'ok   origine predefinita: reale';
END $q$;
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('tornelli_2025', 2, 'T25-0001', 'P1-Nord', 'P2', '2025-12-19 09:00:00+01', '2025-12-19', true, 'ingresso', 1)
$q$, 'fk_ingresso_varco');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('tornelli_2025', 3, 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 23:30:00+00', '2025-12-19', true, 'ingresso', 1)
$q$, 'ck_ingresso_giorno');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate, origine)
    VALUES ('tornelli_2025', 4, 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:00:00+01', '2025-12-19', true, 'ingresso', 1, 'finta')
$q$, 'ck_ingresso_origine');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('api', 5, 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:00:00+01', '2025-12-19', true, 'ingresso', 1)
$q$, 'ck_ingresso_id_evento');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('tornelli_2025', 6, 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:00:00+01', '2025-12-19', false, 'ingresso', 1)
$q$, 'ck_ingresso_rifiutato');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('tornelli_2025', 1, 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:05:00+01', '2025-12-19', true, 'rientro', 0)
$q$, 'uq_ingresso_fonte_riga');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('tornelli_2025', 7, 'T25-9999', 'P1-Nord', 'P1', '2025-12-19 09:00:00+01', '2025-12-19', true, 'ingresso', 1)
$q$, 'fk_ingresso_biglietto');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('api', 8, 'EVT-1', 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:10:00+01', '2025-12-19', true, 'doppia_lettura', 0)
$q$, 'una lettura dell''API con il suo id_evento');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante, giorno,
                                 accettato, tipo_passaggio, persone_contate)
    VALUES ('api', 9, 'EVT-1', 'T25-0001', 'P1-Nord', 'P1', '2025-12-19 09:10:00+01', '2025-12-19', true, 'doppia_lettura', 0)
$q$, 'uq_ingresso_id_evento');

SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, trattato_come_minore)
    VALUES ('T25-0002', 'O25-0001', 'intero', '2025-12-19', 10.00, 1, '8-13', false)
$q$, 'ck_biglietto_minore');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, provincia, trattato_come_minore)
    VALUES ('T25-0003', 'O25-0001', 'intero', '2025-12-19', 20.00, 1, '25-34', 'Milano', false)
$q$, 'ck_biglietto_provincia');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, provincia, trattato_come_minore)
    VALUES ('T25-0004', 'O25-0001', 'intero', NULL, 0.00, 1, 'non indicata', 'NA', true)
$q$, 'un biglietto gratuito, senza giorno, senza fascia, con provincia NA (Napoli)');

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO pulito.visita_oraria (codice_stand, data, ora, edizione, scansioni, numero_riga)
    VALUES ('P1-A01', '2025-12-19', '09:00', 2025, 0, 1)
$q$, 'un''ora con zero scansioni (è un dato vero)');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.visita_oraria (codice_stand, data, ora, edizione, scansioni, numero_riga)
    VALUES ('P1-A01', '2025-12-19', '09:00', 2025, 5, 2)
$q$, 'pk_visita_oraria');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.visita_oraria (codice_stand, data, ora, edizione, scansioni, numero_riga)
    VALUES ('P1-A01', '2025-12-19', '10:30', 2025, 5, 3)
$q$, 'ck_visita_oraria_ora');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.visita_oraria (codice_stand, data, ora, edizione, scansioni, numero_riga)
    VALUES ('P9-Z99', '2025-12-19', '11:00', 2025, 5, 4)
$q$, 'fk_visita_oraria_stand');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.visita_oraria (codice_stand, data, ora, edizione, scansioni, numero_riga)
    VALUES ('P1-A01', '2025-12-19', '12:00', 2025, -1, 5)
$q$, 'ck_visita_oraria_scansioni');

INSERT INTO grezzo.visite_api (codice_stand, scansionato_da)
SELECT 'P1-A01', 'stand' FROM generate_series(1, 5);
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto, scansionato_da)
    SELECT id_ricezione, 'P1-A01', 2026, '2026-12-18 10:15:00+01', '2026-12-18', NULL, 'stand'
      FROM (SELECT id_ricezione FROM grezzo.visite_api ORDER BY id_ricezione LIMIT 3) AS prime_tre
$q$, 'tre visite anonime dello stesso stand e giorno (il vincolo unico vale solo se c''è il biglietto)');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto, scansionato_da)
    SELECT id_ricezione, 'P1-A02', 2026, '2026-12-18 11:00:00+01', '2026-12-18', 'T25-0001', 'visitatore'
      FROM (SELECT id_ricezione FROM grezzo.visite_api ORDER BY id_ricezione OFFSET 3 LIMIT 1) AS quarta
$q$, 'una visita con biglietto');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO pulito.visita (id_ricezione, codice_stand, edizione, istante, giorno, codice_biglietto, scansionato_da)
    SELECT id_ricezione, 'P1-A02', 2026, '2026-12-18 12:00:00+01', '2026-12-18', 'T25-0001', 'visitatore'
      FROM (SELECT id_ricezione FROM grezzo.visite_api ORDER BY id_ricezione OFFSET 4 LIMIT 1) AS quinta
$q$, 'uq_visita_biglietto_stand_giorno');
SELECT pg_temp.deve_fallire($q$
    UPDATE pulito.visita SET origine = 'simulatore' WHERE codice_biglietto = 'T25-0001'
$q$, 'ck_visita_simulata_anonima');
DO $q$
BEGIN
    IF (SELECT visite FROM pulito.visite_per_ora WHERE granularita = 'scansione' AND codice_stand = 'P1-A01') <> 3 THEN
        RAISE EXCEPTION 'la vista doveva contare 3 scansioni nell''ora delle 10';
    END IF;
    IF (SELECT visite FROM pulito.visite_per_ora WHERE granularita = 'ora' AND codice_stand = 'P1-A01') <> 0 THEN
        RAISE EXCEPTION 'la vista doveva mostrare il conteggio orario com''è';
    END IF;
    RAISE NOTICE 'ok   la vista pulito.visite_per_ora unisce i conteggi orari e le scansioni';
END $q$;

-- ---------------------------------------------------------------- grezzo, qualità, quarantena

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO grezzo.tornelli_2024 (file_origine, numero_riga, data, ora, varco, codice, esito)
    VALUES ('tornelli_2024.csv', 1, '20/12/2024', '09:00:01', 'P1 Nord', '', '1')
$q$, 'il grezzo conserva il vuoto com''è (testo vuoto)');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO grezzo.tornelli_2024 (file_origine, numero_riga, data, ora, varco, codice, esito)
    VALUES ('tornelli_2024.csv', 2, '20/12/2024', '09:00:02', 'P1 Nord', NULL, '1')
$q$, 'NOT NULL codice');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO grezzo.tornelli_2024 (file_origine, numero_riga, data, ora, varco, codice, esito)
    VALUES ('tornelli_2024.csv', 1, '20/12/2024', '09:00:03', 'P1 Nord', 'T24-0001', '1')
$q$, 'pk_tornelli_2024');

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
        ('Q-VIS-01', 'visite_stand_2025.csv, ora', 'ora fuori dall''orario degli stand', 'quarantena', 'Scansioni fuori orario', 'IN ATTESA', 'C12'),
        ('Q-BIG-07', 'Provincia', 'provincia non di due lettere', 'correggi', NULL, 'ASSUNZIONE', NULL)
$q$, 'una regola di quarantena con il motivo e una di correzione senza');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato)
    VALUES ('Q-VIS-02', 'f', 'c', 'quarantena', NULL, 'IN ATTESA')
$q$, 'ck_regola_motivo');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, stato)
    VALUES ('Q-X-1', 'f', 'c', 'correggi', 'ASSUNZIONE')
$q$, 'ck_regola_codice');

SELECT pg_temp.deve_riuscire($q$
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo)
    VALUES ('visite_stand_2025', 'grezzo.visite_stand_2025', 7, NULL, 'P1-A02,2025-12-19,08:00,912', 'Q-VIS-01', 'Scansioni fuori orario')
$q$, 'una riga in quarantena (stato da_gestire per predefinito)');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo)
    VALUES ('visite_stand_2025', 'grezzo.visite_stand_2025', 7, NULL, 'P1-A02,2025-12-19,08:00,912', 'Q-VIS-01', 'Scansioni fuori orario')
$q$, 'uq_riga_quarantena_riga_parte_regola');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo)
    VALUES ('visite_stand_2025', 'grezzo.visite_stand_2025', 7, 'saldo', 'P1-A02,2025-12-19,08:00,912', 'Q-VIS-01', 'Un''altra parte della stessa riga')
$q$, 'la stessa riga con un''altra parte');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo, stato)
    VALUES ('visite_stand_2025', 'grezzo.visite_stand_2025', 8, 'x', 'Q-VIS-01', 'm', 'corretta')
$q$, 'ck_riga_quarantena_gestione');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo, stato, gestita_il, gestita_da)
    VALUES ('visite_stand_2025', 'grezzo.visite_stand_2025', 9, 'x', 'Q-VIS-01', 'm', 'corretta', now(), 999999)
$q$, 'fk_riga_quarantena_gestita_da');
SELECT pg_temp.deve_fallire($q$
    INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, contenuto_grezzo, codice_regola, motivo)
    VALUES ('visite_stand_2025', 'grezzo.visite_stand_2025', 10, 'x', 'Q-ZZZ-99', 'm')
$q$, 'fk_riga_quarantena_regola');

SELECT pg_temp.deve_fallire($q$
    INSERT INTO commerciale.aggancio_contratto_2024 (id_contratto, id_espositore, metodo, codice_regola)
    VALUES ('C2024-0001', 'ESP001', 'da_collegare', 'Q-VIS-01')
$q$, 'ck_aggancio_da_collegare');
SELECT pg_temp.deve_riuscire($q$
    INSERT INTO commerciale.aggancio_contratto_2024 (id_contratto, id_espositore, metodo, codice_regola)
    VALUES ('C2024-0001', NULL, 'da_collegare', 'Q-VIS-01')
$q$, 'un contratto «da collegare» senza espositore');

-- ---------------------------------------------------------------- tipi dei dati

DO $q$
DECLARE
    sbagliate text;
BEGIN
    -- gli importi sono numeric(12,2)
    SELECT string_agg(table_schema || '.' || table_name || '.' || column_name, ', ') INTO sbagliate
      FROM information_schema.columns
     WHERE table_schema IN ('pulito', 'commerciale')
       AND column_name LIKE '%\_eur' ESCAPE '\'
       AND (data_type <> 'numeric' OR numeric_precision <> 12 OR numeric_scale <> 2);
    IF sbagliate IS NOT NULL THEN
        RAISE EXCEPTION 'importi che non sono numeric(12,2): %', sbagliate;
    END IF;
    RAISE NOTICE 'ok   tutti gli importi sono numeric(12,2)';

    -- gli istanti di ingressi e visite sono timestamptz
    SELECT string_agg(table_name || '.' || column_name, ', ') INTO sbagliate
      FROM information_schema.columns
     WHERE table_schema = 'pulito' AND table_name IN ('ingresso', 'visita') AND column_name = 'istante'
       AND data_type <> 'timestamp with time zone';
    IF sbagliate IS NOT NULL THEN
        RAISE EXCEPTION 'istanti che non sono timestamptz: %', sbagliate;
    END IF;
    RAISE NOTICE 'ok   gli istanti di ingressi e visite sono timestamptz';

    -- l'origine ha «reale» come valore predefinito in ingressi, visite orarie e visite
    SELECT string_agg(table_name, ', ') INTO sbagliate
      FROM information_schema.columns
     WHERE table_schema = 'pulito' AND table_name IN ('ingresso', 'visita_oraria', 'visita') AND column_name = 'origine'
       AND column_default IS DISTINCT FROM '''reale''::text';
    IF sbagliate IS NOT NULL THEN
        RAISE EXCEPTION 'origine senza il predefinito «reale»: %', sbagliate;
    END IF;
    RAISE NOTICE 'ok   l''origine di ingressi e visite vale «reale» se non è scritta';
END $q$;

-- ---------------------------------------------------------------- ruoli del database

-- Una vista di prova nello schema kpi (annullata alla fine): i privilegi si danno da soli.
CREATE VIEW kpi.vista_di_prova AS SELECT 1 AS uno;

SET LOCAL ROLE ruolo_analisi;
SELECT uno FROM kpi.vista_di_prova;
DO $q$
BEGIN
    PERFORM 1 FROM pulito.biglietto;
    RAISE EXCEPTION 'ruolo_analisi non doveva leggere pulito.biglietto';
EXCEPTION WHEN insufficient_privilege THEN
    RAISE NOTICE 'ok   fallisce: ruolo_analisi non legge le tabelle (solo lo schema kpi)';
END $q$;
DO $q$
BEGIN
    PERFORM 1 FROM commerciale.contratto;
    RAISE EXCEPTION 'ruolo_analisi non doveva leggere commerciale.contratto';
EXCEPTION WHEN insufficient_privilege THEN
    RAISE NOTICE 'ok   fallisce: ruolo_analisi non legge i contratti';
END $q$;
DO $q$
BEGIN
    CREATE TABLE kpi.abusiva (x integer);
    RAISE EXCEPTION 'ruolo_analisi non doveva creare tabelle';
EXCEPTION WHEN insufficient_privilege THEN
    RAISE NOTICE 'ok   fallisce: ruolo_analisi non crea niente';
END $q$;
RESET ROLE;
\echo ok   riesce:   ruolo_analisi legge la vista nello schema kpi

SET LOCAL ROLE ruolo_api;
SELECT count(*) FROM commerciale.contratto;
UPDATE accesso.utente SET deve_cambiare_password = false WHERE email = 'staff2@esempio.test';
DO $q$
BEGIN
    DELETE FROM commerciale.contratto;
    RAISE EXCEPTION 'ruolo_api non doveva cancellare i contratti';
EXCEPTION WHEN insufficient_privilege THEN
    RAISE NOTICE 'ok   fallisce: ruolo_api non cancella i contratti';
END $q$;
DO $q$
BEGIN
    UPDATE accesso.utente SET codice_ruolo = 'amministratore' WHERE email = 'staff2@esempio.test';
    RAISE EXCEPTION 'ruolo_api non doveva cambiare il ruolo di un utente';
EXCEPTION WHEN insufficient_privilege THEN
    RAISE NOTICE 'ok   fallisce: ruolo_api non cambia i ruoli degli utenti';
END $q$;
RESET ROLE;
\echo ok   riesce:   ruolo_api legge i contratti e cambia la password di un utente

-- ---------------------------------------------------------------- fine: si annulla tutto

ROLLBACK;
\o

DO $q$
DECLARE
    righe bigint;
BEGIN
    SELECT (SELECT count(*) FROM commerciale.contratto) + (SELECT count(*) FROM accesso.utente)
         + (SELECT count(*) FROM pulito.ingresso) + (SELECT count(*) FROM pulito.edizione) INTO righe;
    IF righe <> 0 THEN
        RAISE EXCEPTION 'dopo l''annullamento nel database ci sono % righe', righe;
    END IF;
    RAISE NOTICE 'ok   dopo la prova il database è vuoto: solo struttura';
    RAISE NOTICE 'TUTTE LE PROVE SONO RIUSCITE';
END $q$;
