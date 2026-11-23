-- I dati di prova degli ingressi e delle presenze (M7 - T4), sopra lo scenario di base (scenario.sql). Tutto inventato.
-- I varchi e le regole Q-TOR-… non sono qui: li scrive FixtureDatabase.caricaRegoleDeiTornelli() con il file SQL
-- dell'adattatore dei tornelli, così i test usano le stesse regole dei dati veri.
--
-- Biglietti dell'edizione 2025 (19 dicembre venerdì, 20 sabato, 21 domenica) e uno del 2026:
--   T-INT-1 … T-INT-5   intero, valido il 20/12/2025
--   T-FAM               family da 4 persone, valido il 20/12/2025
--   T-ABB               abbonamento, valido tutti i giorni
--   T-BUS               Business Day, valido venerdì 19/12/2025
--   T-26                intero del 2026: nel 2025 è un codice assente
--   T-M-1 … T-M-990     interi del 20/12/2025, per il blocco da 1.000 letture

TRUNCATE grezzo.ingressi_api, quarantena.riga_quarantena RESTART IDENTITY CASCADE;

INSERT INTO pulito.tipo_biglietto (codice, nome, nome_2024, persone, validita, titolare_adulto) VALUES
    ('intero', 'Giornaliero intero', 'Intero', 1, 'giorno', false),
    ('family', 'Family (prova)', 'Family (prova 2024)', 4, 'giorno', false),
    ('abbonamento_3g', 'Abbonamento 3 giorni (prova)', 'Abbonamento (prova 2024)', 1, 'edizione', false),
    ('business', 'Business Day (prova)', 'Business (prova 2024)', 1, 'giorno', true)
ON CONFLICT (codice) DO NOTHING;

INSERT INTO pulito.ordine (id_ordine, edizione, data_acquisto, canale, codice_sconto) VALUES
    ('O-ING-25', 2025, '2025-11-01T10:00:00+01:00', 'Online', NULL),
    ('O-ING-26', 2026, '2026-11-01T10:00:00+01:00', 'Online', NULL);

INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, provincia, trattato_come_minore)
SELECT 'T-INT-' || n, 'O-ING-25', 'intero', date '2025-12-20', 20.00, 1, '25-34', 'MI', false FROM generate_series(1, 5) AS n
UNION ALL
SELECT 'T-M-' || n, 'O-ING-25', 'intero', date '2025-12-20', 20.00, 1, '25-34', 'MI', false FROM generate_series(1, 990) AS n;
INSERT INTO pulito.biglietto (id_biglietto, id_ordine, codice_tipo, giorno_valido, prezzo_eur, persone, fascia_eta, provincia, trattato_come_minore) VALUES
    ('T-FAM', 'O-ING-25', 'family', '2025-12-20', 60.00, 4, 'famiglia', 'MI', false),
    ('T-ABB', 'O-ING-25', 'abbonamento_3g', NULL, 45.00, 1, '25-34', 'MI', false),
    ('T-BUS', 'O-ING-25', 'business', '2025-12-19', 30.00, 1, 'non indicata', 'MI', false),
    ('T-26', 'O-ING-26', 'intero', '2026-12-18', 20.00, 1, '25-34', 'MI', false);
