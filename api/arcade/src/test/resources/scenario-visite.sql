-- I dati di prova delle visite (M7 - T7), sopra lo scenario di base (scenario.sql). Tutto inventato.
--
-- Il 2025 ha i conteggi orari degli stand, con le stesse cifre di P1-A12 nei dati veri (268 + 412 + 325 = 1.005,
-- ora di punta sabato 20/12 alle 12:00 con 90), così la prova non dipende dai dati del cliente:
--   P1-A12  ESP001, contratto firmato        -> 1.005 visite
--   P1-A13  ESP002, contratto firmato        -> 1.000 visite (777 + 223): ESP001 non deve mai vederle
--   P1-A10  ESP001, contratto ANNULLATO      -> 500 visite: ESP001 non deve vederle (se il filtro sui contratti
--                                               annullati manca, A10 verrebbe prima di A12)
-- ESP001 nel 2026 ha lo stand P1-A01 (firmato, scenario di base) senza nessuna visita: «nessun dato».
--
-- Per `POST /api/visite` c'è un'edizione che comprende il giorno di oggi (2099, per non toccare le altre), un
-- varco, due biglietti entrati oggi ai tornelli e uno che esiste ma non è entrato. Il biglietto «T-SCONOSCIUTO»
-- non è nel database.

TRUNCATE grezzo.visite_api, quarantena.riga_quarantena RESTART IDENTITY CASCADE;

INSERT INTO pulito.edizione (anno, primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite, scadenza_prelazione) VALUES
    (2099, (now() AT TIME ZONE 'Europe/Rome')::date, (now() AT TIME ZONE 'Europe/Rome')::date, true, NULL, NULL);

-- Misure e posizioni diverse per ogni stand: il portale le mostra, e una prova deve distinguere il proprio dagli altri.
INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal) VALUES
    ('P1-A10', 'P1', 96, 'angolo', 2024),
    ('P1-A12', 'P1', 48, 'penisola', 2024),
    ('P1-A13', 'P1', 64, 'linea', 2024);

INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, creato_il) VALUES
    ('C2025-9001', 2025, 'ESP001', 'P1-A12', '2025-10-01', 1000.00, 0, 1000.00, false, 'firmato', NULL),
    ('C2025-9002', 2025, 'ESP002', 'P1-A13', '2025-10-01', 1000.00, 0, 1000.00, false, 'firmato', NULL),
    ('C2025-9003', 2025, 'ESP001', 'P1-A10', NULL, 1000.00, 0, 1000.00, false, 'annullato', now() - interval '5 days');

-- Conteggi orari 2025: stand, giorno, ora, scansioni (numero_riga progressivo).
INSERT INTO pulito.visita_oraria (codice_stand, data, ora, origine, edizione, scansioni, numero_riga)
SELECT v.codice_stand, v.data::date, v.ora::time, 'reale', 2025, v.scansioni, row_number() OVER ()
FROM (VALUES
    -- P1-A12, venerdì 19/12: 268
    ('P1-A12', '2025-12-19', '09:00', 30), ('P1-A12', '2025-12-19', '10:00', 50), ('P1-A12', '2025-12-19', '11:00', 60),
    ('P1-A12', '2025-12-19', '12:00', 70), ('P1-A12', '2025-12-19', '13:00', 20), ('P1-A12', '2025-12-19', '14:00', 15),
    ('P1-A12', '2025-12-19', '15:00', 10), ('P1-A12', '2025-12-19', '16:00', 8), ('P1-A12', '2025-12-19', '17:00', 3),
    ('P1-A12', '2025-12-19', '18:00', 2),
    -- P1-A12, sabato 20/12: 412, ora di punta 12:00 con 90
    ('P1-A12', '2025-12-20', '09:00', 40), ('P1-A12', '2025-12-20', '10:00', 60), ('P1-A12', '2025-12-20', '11:00', 80),
    ('P1-A12', '2025-12-20', '12:00', 90), ('P1-A12', '2025-12-20', '13:00', 88), ('P1-A12', '2025-12-20', '14:00', 30),
    ('P1-A12', '2025-12-20', '15:00', 10), ('P1-A12', '2025-12-20', '16:00', 8), ('P1-A12', '2025-12-20', '17:00', 4),
    ('P1-A12', '2025-12-20', '18:00', 2),
    -- P1-A12, domenica 21/12: 325
    ('P1-A12', '2025-12-21', '09:00', 20), ('P1-A12', '2025-12-21', '10:00', 40), ('P1-A12', '2025-12-21', '11:00', 50),
    ('P1-A12', '2025-12-21', '12:00', 60), ('P1-A12', '2025-12-21', '13:00', 58), ('P1-A12', '2025-12-21', '14:00', 40),
    ('P1-A12', '2025-12-21', '15:00', 30), ('P1-A12', '2025-12-21', '16:00', 15), ('P1-A12', '2025-12-21', '17:00', 8),
    ('P1-A12', '2025-12-21', '18:00', 4),
    -- P1-A13 (ESP002): 1.000
    ('P1-A13', '2025-12-19', '11:00', 777), ('P1-A13', '2025-12-20', '11:00', 223),
    -- P1-A10 (contratto annullato di ESP001): 500
    ('P1-A10', '2025-12-19', '10:00', 500)
) AS v (codice_stand, data, ora, scansioni);

-- Per `POST /api/visite`: un varco, un tipo, un ordine di oggi e tre biglietti.
INSERT INTO pulito.varco (codice, nome_2024, codice_padiglione) VALUES ('P1-Nord', 'P1 Nord', 'P1');
INSERT INTO pulito.tipo_biglietto (codice, nome, nome_2024, persone, validita, titolare_adulto) VALUES
    ('intero', 'Giornaliero intero', 'Intero', 1, 'giorno', false)
ON CONFLICT (codice) DO NOTHING;
INSERT INTO pulito.ordine (id_ordine, edizione, data_acquisto, canale, codice_sconto) VALUES
    ('O-VIS-1', 2099, now(), 'Online', NULL);
INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, provincia, trattato_come_minore) VALUES
    ('T-ENTRATO-1', 'O-VIS-1', 'intero', (now() AT TIME ZONE 'Europe/Rome')::date, 20.00, 1, '25-34', 'MI', false),
    ('T-ENTRATO-2', 'O-VIS-1', 'intero', (now() AT TIME ZONE 'Europe/Rome')::date, 20.00, 1, '35-44', 'MI', false),
    ('T-NONENTRATO', 'O-VIS-1', 'intero', (now() AT TIME ZONE 'Europe/Rome')::date, 20.00, 1, '25-34', 'MI', false);
INSERT INTO pulito.ingresso (fonte, riga_grezza, id_evento, codice_biglietto, codice_varco, codice_padiglione, istante, giorno, accettato, tipo_passaggio, persone_contate, origine) VALUES
    ('api', 1, 'EV-VIS-1', 'T-ENTRATO-1', 'P1-Nord', 'P1', now(), (now() AT TIME ZONE 'Europe/Rome')::date, true, 'ingresso', 1, 'reale'),
    ('api', 2, 'EV-VIS-2', 'T-ENTRATO-2', 'P1-Nord', 'P1', now(), (now() AT TIME ZONE 'Europe/Rome')::date, true, 'ingresso', 1, 'reale');
