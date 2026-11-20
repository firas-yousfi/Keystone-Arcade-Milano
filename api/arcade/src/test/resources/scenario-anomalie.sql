-- I dati di prova delle anomalie (M7 - T8), sopra lo scenario di base (scenario.sql). Righe in quarantena come quelle
-- dei dati veri: la scansione delle 08:00 da 912 (due regole sulla stessa riga), un acconto senza data di pagamento, un
-- visita con un biglietto non ancora nel database. L'ultima, la 5, è già stata corretta dal commerciale: serve a provare che una riga già
-- gestita non si cambia. Gli id partono da 1 e sono in questo ordine.

TRUNCATE quarantena.riga_quarantena RESTART IDENTITY CASCADE;

INSERT INTO quarantena.riga_quarantena (fonte, tabella_grezza, riga_grezza, parte, contenuto_grezzo, codice_regola, motivo, proposta) VALUES
    ('visite_stand_2025', 'grezzo.visite_stand_2025', 2451, NULL, 'P1-A02,2025-12-19,08:00,912', 'Q-VIS-01',
     'Scansioni registrate fuori dall''orario degli stand (09–18): probabile errore del lettore, da verificare — stand «P1-A02», 19/12/2025 alle 08:00, 912 scansioni',
     'Il cliente (5/11) ha spiegato che le scansioni prima dell''apertura sono il test del dispositivo: escludere la riga dai conteggi.'),
    ('visite_stand_2025', 'grezzo.visite_stand_2025', 2451, NULL, 'P1-A02,2025-12-19,08:00,912', 'Q-VIS-02',
     'Valore oltre dieci volte la media dello stand: da verificare prima di contarlo — stand «P1-A02», 19/12/2025 alle 08:00: 912 scansioni, la media delle altre righe dello stand è 14,6',
     'Controllare con l''espositore; se è un test o un errore del lettore, escludere la riga.'),
    ('commerciale', 'grezzo.contratti', 93, 'acconto', '{"id_contratto":"C2025-0093","edizione":"2025","codice_stand":"P1-A12","acconto_pagato_il":"","saldo_pagato_il":"46005"}', 'Q-COM-10',
     'Acconto senza data di pagamento mentre il saldo risulta pagato',
     'Chiedere all''amministrazione la data in cui è stato pagato l''acconto'),
    ('api', 'grezzo.visite_api', 7, NULL, 'P1-A12,T-SCONOSCIUTO,visitatore', 'Q-API-02',
     'Biglietto non ancora nel database (venduto lo stesso giorno?): visita registrata, da verificare',
     NULL),
    ('commerciale', 'grezzo.contratti', 95, 'acconto', '{"id_contratto":"C2025-0095","edizione":"2025","codice_stand":"P3-A07","acconto_pagato_il":"","saldo_pagato_il":"45990"}', 'Q-COM-10',
     'Acconto senza data di pagamento mentre il saldo risulta pagato',
     'Chiedere all''amministrazione la data in cui è stato pagato l''acconto');

UPDATE quarantena.riga_quarantena
   SET stato = 'corretta', nota = 'Data trovata in contabilità', gestita_il = '2026-11-10 09:30:00+01',
       gestita_da = (SELECT id_utente FROM accesso.utente WHERE email = 'commerciale@esempio.test')
 WHERE id = 5;
