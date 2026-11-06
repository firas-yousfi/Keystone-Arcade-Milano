-- Lo scenario di prova delle quattro operazioni: dati inventati, nessun dato del cliente.
-- Lo carica FixtureDatabase prima di ogni prova, con l'utente amministratore del database di prova
-- (che si chiama arcade_test: la prima riga cancella le tabelle, mai lanciarlo sul database vero).

TRUNCATE pulito.edizione, pulito.padiglione, commerciale.espositore, accesso.utente RESTART IDENTITY CASCADE;

INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite, scadenza_prelazione) VALUES
    (2024, '2024-12-20', '2024-12-22', true, NULL, NULL),
    (2025, '2025-12-19', '2025-12-21', true, NULL, NULL),
    (2026, '2026-12-18', '2026-12-20', true, '2026-12-03', '2026-03-31');

INSERT INTO pulito.padiglione (codice, nome, capienza) VALUES
    ('P1', 'Padiglione di prova 1', 14000),
    ('P2', 'Padiglione di prova 2', 4200),
    ('P3', 'Padiglione di prova 3', 2300);

-- Cinque stand: quattro già nel 2024, uno solo dal 2025.
INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal) VALUES
    ('P1-A01', 'P1', 36, 'linea', 2024),
    ('P1-A02', 'P1', 12, 'angolo', 2024),
    ('P1-B01', 'P1', 9, 'linea', 2024),
    ('P2-A01', 'P2', 144, 'isola', 2024),
    ('P3-A01', 'P3', 20, 'penisola', 2025);

-- Tre espositori con il referente e l'email, che l'API non deve mai restituire. Il terzo non ha partita IVA,
-- settore né città.
INSERT INTO commerciale.espositore (id_espositore, ragione_sociale, partita_iva, settore, citta, referente, email_referente) VALUES
    ('ESP001', 'Azienda di prova 1', '00000000001', 'Hardware', 'Verona', 'Referente di prova 1', 'referente1@esempio.test'),
    ('ESP002', 'Azienda di prova 2', '00000000002', 'Software', 'Milano', 'Referente di prova 2', 'referente2@esempio.test'),
    ('ESP003', 'Azienda di prova 3', NULL, NULL, NULL, 'Referente di prova 3', 'referente3@esempio.test');

-- Un utente per ruolo e uno disattivato. Le impronte delle password sono finte (qui l'API non le legge).
INSERT INTO accesso.utente (email, nome, codice_ruolo, id_espositore, attivo, password_hash, deve_cambiare_password) VALUES
    ('amministratore@esempio.test', 'Amministratore di prova', 'amministratore', NULL, true, NULL, false),
    ('commerciale@esempio.test', 'Commerciale di prova', 'commerciale', NULL, true, NULL, false),
    ('disattivato@esempio.test', 'Commerciale disattivato', 'commerciale', NULL, false, NULL, false),
    ('staff@esempio.test', 'Staff di prova', 'staff', NULL, true, '{bcrypt}da-sostituire', false),
    ('espositore@esempio.test', 'Espositore di prova A', 'espositore', 'ESP001', true, '{bcrypt}da-sostituire', false),
    ('espositore2@esempio.test', 'Espositore di prova B', 'espositore', 'ESP002', true, '{bcrypt}da-sostituire', false),
    ('staff.nuovo@esempio.test', 'Staff con password temporanea', 'staff', NULL, true, '{bcrypt}da-sostituire', true),
    ('staff.disattivato@esempio.test', 'Staff disattivato', 'staff', NULL, false, '{bcrypt}da-sostituire', false),
    -- Un'impronta senza bcrypt (la password in chiaro): l'API non deve mai accettarla.
    ('staff.inchiaro@esempio.test', 'Staff con la password in chiaro', 'staff', NULL, true, '{noop}in-chiaro-di-prova', false);
-- Le impronte «da-sostituire» le scrive FixtureDatabase, con una password diversa a ogni esecuzione dei test.

-- Il listino 2026: area, maggiorazione (una percentuale, senza prezzo in euro), extra, due sponsorizzazioni,
-- le due condizioni. Il 2024 e il 2025 non hanno listino.
INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, prezzo_unitario_eur, disponibilita, note, categoria, percentuale) VALUES
    (2026, 'SPAZIO-P1', 'Area espositiva di prova', 'm²', 190.00, NULL, NULL, 'area', NULL),
    (2026, 'MAGG-ANGOLO', 'Maggiorazione angolo', '% su area', NULL, NULL, NULL, 'maggiorazione', 0.10),
    (2026, 'EX-ARR', 'Arredo base', 'm²', 25.00, NULL, NULL, 'extra', NULL),
    (2026, 'SP-STAGE', 'Naming Main Stage', 'pacchetto', 40000.00, 1, NULL, 'sponsorizzazione', NULL),
    (2026, 'SP-TORNEO', 'Torneo', 'pacchetto', 8000.00, 2, NULL, 'sponsorizzazione', NULL),
    (2026, 'COND-ACCONTO', 'Acconto', '%', NULL, NULL, 'saldo entro 30 giorni prima dell''apertura', 'condizione', 0.30),
    (2026, 'COND-PRELAZ', 'Prelazione', NULL, NULL, NULL, 'fino al 31 marzo 2026 sullo stesso stand', 'condizione', NULL);

-- Cinque contratti 2026, uno per stato; le date relative a now() fanno scadere il preventivo di 40 giorni.
--   C2026-0001 firmato                          -> P1-A01 venduto
--   C2026-0002 da firmare, creato 10 giorni fa  -> P1-A02 in preventivo (30 giorni di validità)
--   C2026-0003 in approvazione, creato 40 giorni fa -> scaduto: P1-B01 libero, il pacchetto non conta
--   C2026-0004 annullato                        -> P2-A01 libero
--   C2026-0005 bozza                            -> P3-A01 libero
INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, creato_il) VALUES
    ('C2026-0001', 2026, 'ESP001', 'P1-A01', '2026-09-01', 14840.00, 0, 14840.00, false, 'firmato', NULL),
    ('C2026-0002', 2026, 'ESP002', 'P1-A02', NULL, 40000.00, 0, 40000.00, false, 'da firmare', now() - interval '10 days'),
    ('C2026-0003', 2026, 'ESP002', 'P1-B01', NULL, 8000.00, 0, 8000.00, false, 'in approvazione', now() - interval '40 days'),
    ('C2026-0004', 2026, 'ESP003', 'P2-A01', NULL, 8000.00, 0, 8000.00, false, 'annullato', now() - interval '5 days'),
    ('C2026-0005', 2026, 'ESP003', 'P3-A01', NULL, 8000.00, 0, 8000.00, false, 'bozza', now());

INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, prezzo_unitario_eur, importo_eur) VALUES
    ('C2026-0001', 1, 'SPAZIO-P1', 'Area espositiva', 36, 190.00, 6840.00),
    ('C2026-0001', 2, 'SP-TORNEO', 'Torneo', 1, 8000.00, 8000.00),
    ('C2026-0002', 1, 'SP-STAGE', 'Naming Main Stage', 1, 40000.00, 40000.00),
    ('C2026-0003', 1, 'SP-TORNEO', 'Torneo', 1, 8000.00, 8000.00),
    ('C2026-0004', 1, 'SP-TORNEO', 'Torneo', 1, 8000.00, 8000.00),
    ('C2026-0005', 1, 'SP-TORNEO', 'Torneo', 1, 8000.00, 8000.00);
