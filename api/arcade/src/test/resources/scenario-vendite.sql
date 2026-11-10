-- Dati in più per le prove di vendita (preventivi, approvazione, firma, pagamenti, elenco dei contratti).
-- Si caricano SOPRA scenario.sql, solo nelle prove che ne hanno bisogno (ProvaVendita): le prove delle prime
-- quattro operazioni contano gli stand e le voci dello scenario di base e non devono vederli.
-- Dati inventati. Le date lontane (2099) servono a avere pagamenti sicuramente non in ritardo, qualunque giorno
-- si lanci la prova.

-- Due stand liberi: quello della prova di controllo (144 m², angolo) e uno in linea.
INSERT INTO commerciale.stand (codice_stand, codice_padiglione, mq, posizione, attivo_dal) VALUES
    ('P1-A07', 'P1', 144, 'angolo', 2024),
    ('P1-A09', 'P1', 20, 'linea', 2024);

-- Il resto del listino 2026 che serve ai calcoli: le aree degli altri padiglioni, le altre due maggiorazioni,
-- i due allacci elettrici, i pass e una sponsorizzazione da dieci pacchetti.
INSERT INTO commerciale.voce_listino (edizione, codice, voce, unita, prezzo_unitario_eur, disponibilita, note, categoria, percentuale) VALUES
    (2026, 'SPAZIO-P2', 'Area espositiva di prova 2', 'm²', 170.00, NULL, NULL, 'area', NULL),
    (2026, 'SPAZIO-P3', 'Area espositiva di prova 3', 'm²', 125.00, NULL, NULL, 'area', NULL),
    (2026, 'MAGG-PENISOLA', 'Maggiorazione penisola', '% su area', NULL, NULL, NULL, 'maggiorazione', 0.15),
    (2026, 'MAGG-ISOLA', 'Maggiorazione isola', '% su area', NULL, NULL, NULL, 'maggiorazione', 0.25),
    (2026, 'EX-EL3', 'Allaccio elettrico 3 kW', 'cad.', 250.00, NULL, NULL, 'extra', NULL),
    (2026, 'EX-EL6', 'Allaccio elettrico 6 kW', 'cad.', 420.00, NULL, NULL, 'extra', NULL),
    (2026, 'EX-PASS', 'Pass espositore aggiuntivo', 'cad.', 20.00, NULL, NULL, 'extra', NULL),
    (2026, 'SP-SOCIAL', 'Pacchetto contenuti social', 'pacchetto', 3000.00, 10, NULL, 'sponsorizzazione', NULL);

-- Tre contratti 2025 (l'edizione precedente), uno per caso:
--   C2025-0001 ESP001 firmato, acconto e saldo pagati in ritardo -> stato «saldato»
--   C2025-0002 ESP002 firmato, acconto pagato in tempo, saldo non pagato e scaduto -> «acconto pagato», in ritardo
--   C2025-0003 ESP003 annullato: non conta per il rinnovo
INSERT INTO commerciale.contratto (id_contratto, edizione, id_espositore, codice_stand, data_firma, imponibile_listino_eur, sconto_pct, imponibile_eur, rinnovo, stato, creato_il) VALUES
    ('C2025-0001', 2025, 'ESP001', 'P1-A01', '2025-09-12', 14040.00, 0, 14040.00, false, 'firmato', NULL),
    ('C2025-0002', 2025, 'ESP002', 'P1-A02', '2025-09-20', 10000.00, 0, 10000.00, false, 'firmato', NULL),
    ('C2025-0003', 2025, 'ESP003', 'P1-B01', NULL, 5000.00, 0, 5000.00, false, 'annullato', NULL);

INSERT INTO commerciale.riga_contratto (id_contratto, riga, codice_voce, descrizione, quantita, prezzo_unitario_eur, importo_eur) VALUES
    ('C2025-0001', 1, 'SPAZIO-P1', 'Area espositiva', 64, 180.00, 11520.00),
    ('C2025-0001', 2, 'EX-EL6', 'Allaccio elettrico', 1, 420.00, 420.00);

INSERT INTO commerciale.pagamento (id_contratto, tipo, scadenza, importo_previsto_eur, pagato_il, importo_eur) VALUES
    ('C2025-0001', 'acconto', '2025-09-27', 4212.00, '2025-10-02', NULL),
    ('C2025-0001', 'saldo', '2025-11-19', 9828.00, '2025-11-29', NULL),
    ('C2025-0002', 'acconto', '2025-10-05', 3000.00, '2025-10-04', NULL),
    ('C2025-0002', 'saldo', '2025-11-19', 7000.00, NULL, NULL),
    -- Il contratto firmato dello scenario di base: scadenze lontane, niente pagato -> «firmato», non in ritardo.
    ('C2026-0001', 'acconto', '2099-01-15', 4452.00, NULL, NULL),
    ('C2026-0001', 'saldo', '2099-02-01', 10388.00, NULL, NULL);
