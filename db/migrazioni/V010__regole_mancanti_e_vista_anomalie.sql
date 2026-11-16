-- V010__regole_mancanti_e_vista_anomalie.sql
-- Aggiunta allo schema v1 (M2 - T10). Richiede il sì di Firas: dopo il congelamento lo schema cambia solo
-- con una migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V009 non si riscrivono.
--
-- Due cose:
-- 1. Le 29 regole di `docs/lavoro-svolto/M1/regole-di-qualita.md` che non erano ancora in `qualita.regola`
--    (`Q-VIS-01`…`Q-VIS-07`, `Q-CON-01`…`Q-CON-04`, `Q-COM-01`…`Q-COM-18`: le `Q-BIG` e le `Q-TOR` le scrivono gli
--    adattatori della biglietteria e dei tornelli). Il testo è quello del documento di M1; due righe tengono conto
--    della risposta del cliente del 5/11 (docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md): `Q-COM-11`
--    non è più una quarantena ma una segnalazione, e `Q-COM-14` ha il processo confermato. Lo `stato` è quello del
--    documento di M1 (`ASSUNZIONE` o `IN ATTESA`): lo schema non ha ancora uno stato «confermata».
--    `ON CONFLICT DO NOTHING`: se un adattatore scrive già una di queste regole, resta la sua.
-- 2. La vista `quarantena.righe_da_gestire`: le anomalie ancora da gestire, per l'ufficio (M4 - T6).
--    Non è una tabella nuova e non cambia i dati.

INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
('Q-VIS-01', '`visite_stand_2025.csv`, `ora`', '`ora` < `09:00` oppure `ora` > `18:00`', 'quarantena', 'Scansioni registrate fuori dall''orario degli stand (09–18): probabile errore del lettore, da verificare', 'IN ATTESA', 'C12'),
('Q-VIS-02', '`visite_stand_2025.csv`, `scansioni`', '`scansioni` > 10 × media di `scansioni` delle altre righe dello stesso `codice_stand`', 'quarantena', 'Valore oltre dieci volte la media dello stand: da verificare prima di contarlo', 'IN ATTESA', 'C12'),
('Q-VIS-03', '`visite_stand_2025.csv` e `Contratti`', 'stand con un contratto 2025 che non compare in nessuna riga di `visite_stand_2025.csv` — Trattamento: lo stand ha «nessun dato», mai 0 visite — Non va in quarantena: manca il dato, non la riga', 'regola', NULL, 'IN ATTESA', 'C12'),
('Q-VIS-04', '`visite_stand_2025.csv`, `data`, `ora`', 'per uno stand che ha dati, una combinazione giorno (19, 20, 21/12/2025) × ora (09:00…18:00) senza riga — Trattamento: quell''ora ha «nessun dato», non 0. I totali dello stand dicono quante ore mancano — Non va in quarantena: manca il dato, non la riga', 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-VIS-05', '`visite_stand_2025.csv`, `scansioni`', '`scansioni` = 0 — Trattamento: è un valore vero, zero visite in quell''ora, diverso da «nessun dato» — Non va in quarantena: il dato c''è ed è zero', 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-VIS-06', '`visite_stand_2025.csv`, tutte le colonne', 'ogni riga è il totale di un''ora per uno stand, non una singola scansione — Trattamento: il 2025 si carica come conteggi orari. Dal 2026 c''è una riga per scansione, e i due anni non si confrontano senza una regola scritta — Non va in quarantena: riguarda tutto il file', 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-VIS-07', '`visite_stand_2025.csv`, `codice_stand`', '`codice_stand` non presente nel foglio `Planimetria` oppure senza contratto 2025', 'quarantena', 'Stand sconosciuto o non venduto nel 2025: le scansioni non si possono attribuire', 'ASSUNZIONE', NULL),
('Q-CON-01', '`contatti_stand_2025.csv`, tutto il file', 'ogni riga del file — Trattamento: il file non si carica finché non lo decide M2 - T15. Il motivo resta registrato', 'esclusione', 'File storico, non più usato per il KPI', 'IN ATTESA', 'M2 - T15'),
('Q-CON-02', '`consenso_marketing`', '`consenso_marketing` = `''''` (i valori sono solo `SI` e vuoto) — Trattamento: nessun consenso, il contatto non si usa mai per il marketing — Non va in quarantena: manca il consenso, non il dato', 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-CON-03', '`fascia_eta`, `email`', '`fascia_eta` = `14-17` e `email` diverso da `''''` — Trattamento: l''email non si associa al minore e non si usa. Cosa conservare lo decide M2 - T15 — Non va in quarantena: il dato non si usa', 'regola', NULL, 'ASSUNZIONE', 'D7'),
('Q-CON-04', '`email`', 'stessa `email` (senza differenze di maiuscole) in più righe — Trattamento: è la stessa persona con più contatti. Ogni riga resta un contatto, le persone si contano per email — Non va in quarantena: non sono righe doppie (`id_contatto` è sempre diverso)', 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-COM-01', '`Contratti`, `data_firma`, `acconto_scadenza`, `acconto_pagato_il`, `saldo_scadenza`, `saldo_pagato_il`', 'la cella è un numero (numero seriale Excel) — Trattamento: data = 30/12/1899 + il numero in giorni. Nessun valore ha una parte di ora — Non va in quarantena: si converte il formato', 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-COM-02', '`Contratti`, `acconto_pagato_il`, `saldo_pagato_il`', 'la cella è testo vuoto `''''` invece di una data — Trattamento: diventa «data mancante», poi si applicano Q-COM-10 e Q-COM-11 — Non va in quarantena da sola: decidono Q-COM-10 e Q-COM-11', 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-COM-03', '`Contratti`, `id_espositore`, `partita_iva`', '`edizione` = 2024 e `id_espositore` = `''''` e `partita_iva` = `''''` — Trattamento: l''espositore si cerca con l''aggancio per nome (Q-COM-04…06). La partita IVA si prende dall''anagrafica `Espositori` — Non va in quarantena da sola: decide l''aggancio', 'correggi', NULL, 'IN ATTESA', 'C11'),
('Q-COM-04', '`Contratti`, `ragione_sociale` e `Espositori`, `ragione_sociale`', 'i due nomi sono uguali dopo averli scritti in minuscolo e tolto punteggiatura e spazi, con un solo espositore che corrisponde — Trattamento: `id_espositore` e `partita_iva` dall''anagrafica — Non va in quarantena: aggancio sicuro', 'correggi', NULL, 'IN ATTESA', 'C11'),
('Q-COM-05', '`Contratti`, `ragione_sociale` e `Espositori`, `ragione_sociale`', 'nessun aggancio con Q-COM-04, ma i nomi sono uguali togliendo in fondo la forma giuridica (`S.r.l.`, `S.r.l.s.`, `S.p.A.`, `APS` e le varianti `srl`, `srls`) — Trattamento: come Q-COM-04, con verifica a campione da scrivere in M2 - T8 — Non va in quarantena: aggancio da verificare a campione', 'correggi', NULL, 'IN ATTESA', 'C11'),
('Q-COM-06', '`Contratti`, `ragione_sociale`', 'contratto 2024 che non si aggancia né con Q-COM-04 né con Q-COM-05 — Trattamento: del solo collegamento all''anagrafica, mai del contratto: il contratto e le sue righe restano nel pulito con l''espositore «da collegare», così il ricavo 2024 resta 706.310 €. Il candidato più vicino (una lettera di differenza, Appendice A dell''analisi) lo conferma o lo rifiuta l''ufficio', 'quarantena', 'Contratto 2024 senza espositore: il nome non corrisponde esattamente a nessuna azienda dell''anagrafica. C''è un candidato con una lettera di differenza, da confermare', 'IN ATTESA', 'C11'),
('Q-COM-07', '`Contratti`, `ragione_sociale`', '`edizione` = 2024 e `ragione_sociale` tutto in maiuscolo (nell''anagrafica non ce n''è nessuno) — Trattamento: il confronto ignora le maiuscole (Q-COM-04). Si mostra il nome dell''anagrafica, non quello del contratto — Non va in quarantena: tutti e 25 si agganciano', 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-COM-08', '`Righe_contratto`, `codice_voce`', '`codice_voce` = `SPAZIO` (nel `Listino_2026` ci sono solo `SPAZIO-P1`, `SPAZIO-P2`, `SPAZIO-P3`) — Trattamento: `SPAZIO-` + `padiglione` dello stand del contratto (foglio `Planimetria`). Il prezzo resta quello della riga, perché 2024 e 2025 hanno prezzi diversi dal listino 2026 — Non va in quarantena: si ricava il codice dallo stand', 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-COM-09', '`Righe_contratto`, `codice_voce`', '`codice_voce` = `MAGG` (nel `Listino_2026` ci sono solo `MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`) — Trattamento: `MAGG-` + `posizione` dello stand in maiuscolo (foglio `Planimetria`). La `descrizione` della riga concorda in tutti i casi — Non va in quarantena: si ricava il codice dallo stand', 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-COM-10', '`Contratti`, `acconto_pagato_il`, `saldo_pagato_il`', '`acconto_pagato_il` mancante (Q-COM-02) e `saldo_pagato_il` con una data — Trattamento: del solo pagamento (l''acconto), mai del contratto: il contratto e le sue righe restano nel pulito, così il ricavo resta 706.310 € (2024) e 821.731 € (2025). Nessun sollecito e nessuna registrazione dall''app', 'quarantena', 'Acconto senza data di pagamento, ma il saldo è pagato: non sappiamo se l''acconto è stato pagato. In attesa della risposta del cliente', 'IN ATTESA', 'C8'),
('Q-COM-11', '`Contratti`, `acconto_pagato_il`, `saldo_pagato_il`', '`saldo_pagato_il` mancante (Q-COM-02) e `acconto_pagato_il` con una data — Trattamento (risposta del cliente del 5/11, documento di M1 da aggiornare): non è quarantena; il saldo senza data è un credito aperto, si segnala; il contratto e le sue righe restano nel pulito, così il ricavo non cambia', 'regola_segnala', NULL, 'IN ATTESA', 'C8'),
('Q-COM-12', '`Contratti`, `acconto_pagato_il`, `saldo_pagato_il`', '`acconto_pagato_il` > `saldo_pagato_il` — Trattamento: dei soli due pagamenti (acconto e saldo), mai del contratto: il contratto e le sue righe restano nel pulito, così il ricavo resta 706.310 € (2024) e 821.731 € (2025)', 'quarantena', 'Acconto pagato dopo il saldo: l''ordine dei pagamenti non torna, da verificare', 'IN ATTESA', 'C8'),
('Q-COM-13', '`Contratti`, `saldo_pagato_il`', '`saldo_pagato_il` ≥ giorno di apertura dell''edizione (20/12/2024, 19/12/2025) — Trattamento: il pagamento vale e si segna «pagato dopo l''apertura» — Non va in quarantena: il pagamento c''è, solo in ritardo', 'regola_segnala', NULL, 'IN ATTESA', 'C8'),
('Q-COM-14', '`Contratti`, `acconto_scadenza`, `saldo_scadenza`', '`acconto_scadenza` > `saldo_scadenza` — Trattamento: non è un errore del dato ma un caso del processo (firma a meno di 15 giorni dal saldo). Non si corregge e non va in quarantena. Dal 5/11 il cliente ha confermato il processo: acconto e saldo scadono insieme, 15 giorni dopo la firma (documento di M1 da aggiornare) — Non va in quarantena: è un caso del processo', 'regola_segnala', NULL, 'IN ATTESA', 'C8'),
('Q-COM-15', '`Contratti`, `rinnovo`', '`rinnovo` è testo `0` o `1` — Trattamento: diventa sì o no. Nel 2024 è sempre `0` — Non va in quarantena: si converte il formato', 'correggi', NULL, 'IN ATTESA', 'C6'),
('Q-COM-16', '`Contratti`, `codice_stand` e `Planimetria`, `codice_stand`, `attivo_dal`', '`codice_stand` non presente in `Planimetria`, oppure `attivo_dal` > `edizione`', 'quarantena', 'Contratto su uno stand che non esiste in planimetria, o non ancora attivo in quell''edizione', 'ASSUNZIONE', NULL),
('Q-COM-17', '`Contratti`, `edizione`, `codice_stand`', 'stessa coppia `edizione` e `codice_stand` in più contratti', 'quarantena', 'Stand venduto due volte nella stessa edizione', 'ASSUNZIONE', NULL),
('Q-COM-18', '`Righe_contratto`, `id_contratto`, `codice_voce`', '`id_contratto` non presente in `Contratti`, oppure `codice_voce` non presente nel `Listino_2026` dopo Q-COM-08 e Q-COM-09', 'quarantena', 'Riga di contratto senza contratto o con una voce che non è nel listino', 'ASSUNZIONE', NULL)
ON CONFLICT (codice) DO NOTHING;

CREATE VIEW quarantena.righe_da_gestire AS
SELECT q.id,
       q.fonte,
       q.tabella_grezza,
       q.riga_grezza,
       q.parte,
       q.codice_regola,
       q.motivo,
       q.proposta,
       q.contenuto_grezzo,
       q.rilevata_il,
       r.stato AS stato_regola
FROM quarantena.riga_quarantena AS q
JOIN qualita.regola AS r ON r.codice = q.codice_regola
WHERE q.stato = 'da_gestire'
ORDER BY q.fonte, q.rilevata_il, q.id;
COMMENT ON VIEW quarantena.righe_da_gestire IS 'Le righe in quarantena con stato `da_gestire`, per fonte e da quella più vecchia: la coda dell''ufficio (M2 - T10). Sola lettura: lo stato di una riga lo cambia l''API (M4 - T6, M7 - T8), non questa vista. `stato_regola` dice se la regola che l''ha mandata qui è ancora un''assunzione o aspetta una risposta del cliente.';

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'ruolo_api') THEN
        GRANT SELECT ON quarantena.righe_da_gestire TO ruolo_api;
    END IF;
END
$$;
