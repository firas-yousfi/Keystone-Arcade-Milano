-- V008__correzioni_v1.sql
-- Schema v1 (M2 - T4, 6/11/2026): le correzioni dopo il SAL 1, decise il 5/11 e il 6/11
-- (docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md, sezione 4, e
-- docs/decisioni/2026-11-06-contatti-2025-e-capienze-provvisorie.md).
-- Da questa migrazione lo schema è congelato: si cambia solo con una migrazione nuova e il sì di Firas
-- (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V007 non si riscrivono.
--
-- Qui ci sono la struttura e le quattro righe di `accesso.ruolo`. I valori del 2026 (limite delle
-- vendite, date confermate) e le capienze provvisorie dei padiglioni sono dati: `pulito.edizione` e
-- `pulito.padiglione` nascono vuote e le righe le scrivono gli adattatori (M2 - T9).

-- 1. Presenze: ogni lettura valida ai varchi è una persona (scelta del cliente, 5/11).
--    `ingresso` e `componente_gruppo` valgono 1; `rientro`, `doppia_lettura` e `rifiutato` valgono 0.
ALTER TABLE pulito.ingresso DROP CONSTRAINT ck_ingresso_persone;
ALTER TABLE pulito.ingresso ADD CONSTRAINT ck_ingresso_persone
    CHECK (persone_contate = CASE WHEN tipo_passaggio IN ('ingresso', 'componente_gruppo') THEN 1 ELSE 0 END);
COMMENT ON COLUMN pulito.ingresso.persone_contate IS 'Persone che la lettura porta nelle presenze: 1 per `ingresso` e `componente_gruppo` (ogni lettura valida è una persona: un Family porta fino a quattro letture, non una lettura da quattro), 0 per `rientro`, `doppia_lettura` e `rifiutato`';

-- 2. Parametri dell'edizione. I valori predefiniti sono quelli del 2026; per il 2024 e il 2025 le
--    colonne non servono a nessuna operazione e restano al predefinito.
ALTER TABLE pulito.edizione
    ADD COLUMN validita_preventivo_giorni smallint NOT NULL DEFAULT 30,
    ADD COLUMN soglia_sconto_senza_approvazione numeric(5,4) NOT NULL DEFAULT 0.10,
    ADD COLUMN soglia_avviso_presenze numeric(5,4) NOT NULL DEFAULT 0.90,
    ADD COLUMN aliquota_iva numeric(5,4) NOT NULL DEFAULT 0.22,
    ADD CONSTRAINT ck_edizione_validita_preventivo CHECK (validita_preventivo_giorni > 0),
    ADD CONSTRAINT ck_edizione_soglia_sconto CHECK (soglia_sconto_senza_approvazione BETWEEN 0 AND 0.20),
    ADD CONSTRAINT ck_edizione_soglia_presenze CHECK (soglia_avviso_presenze > 0 AND soglia_avviso_presenze <= 1),
    ADD CONSTRAINT ck_edizione_aliquota_iva CHECK (aliquota_iva BETWEEN 0 AND 1);
COMMENT ON TABLE pulito.edizione IS 'Le tre edizioni della fiera. Il 2026 è il giorno zero del confronto. Porta anche i parametri dell''edizione che l''API legge da qui: limite delle vendite, validità del preventivo, soglia dello sconto, soglia dell''avviso sulle presenze e aliquota IVA. La scadenza del saldo non si salva: è `primo_giorno` meno 30 giorni.';
COMMENT ON COLUMN pulito.edizione.date_confermate IS 'Falso finché il cliente non conferma le date. Per il 2026 le ha confermate il 5/11 (18–20 dicembre 2026, C3): il caricamento dei dati (M2 - T9) la mette a vero';
COMMENT ON COLUMN pulito.edizione.data_limite_vendite IS 'Oltre questa data non si firma più un contratto: 15 giorni prima dell''apertura, per il 2026 il 3/12/2026 (risposta del cliente del 5/11, C8). È un parametro: la data non sta nel codice';
COMMENT ON COLUMN pulito.edizione.validita_preventivo_giorni IS 'Giorni di validità di un preventivo non firmato, contati da `commerciale.contratto.creato_il`; dopo, il preventivo scade e lo stand o il pacchetto tornano liberi. Predefinito 30';
COMMENT ON COLUMN pulito.edizione.soglia_sconto_senza_approvazione IS 'Sconto massimo che decide chi vende, come frazione (0,10 = 10%). Oltre la soglia e fino al 20% approva il direttore commerciale con un commento. Predefinito 0,10';
COMMENT ON COLUMN pulito.edizione.soglia_avviso_presenze IS 'Quota della capienza di un padiglione oltre la quale compare l''avviso sullo schermo dello staff, come frazione (0,90 = 90%). Predefinito 0,90';
COMMENT ON COLUMN commerciale.contratto.approvato_da IS 'Email dell''approvatore dello sconto oltre la soglia dell''edizione (`pulito.edizione.soglia_sconto_senza_approvazione`, 10%): il direttore commerciale. È quella del corpo dell''approvazione (M1 - T5), un parametro del flusso: può non essere un utente dell''app';
COMMENT ON COLUMN pulito.edizione.aliquota_iva IS'Aliquota IVA che il preventivo mostra a parte, come frazione (0,22 = 22%). DA CONFERMARE: il cliente chiede di mostrare l''IVA ma non ha scritto l''aliquota. Predefinito 0,22 (aliquota ordinaria italiana)';

-- 3. Preventivi: quando è stato creato. Vuota nei 198 contratti storici e senza valore predefinito,
--    così il caricamento dei dati storici non la riempie con la data del caricamento: la scrive l'API.
ALTER TABLE commerciale.contratto ADD COLUMN creato_il timestamptz;
COMMENT ON COLUMN commerciale.contratto.creato_il IS 'Quando è stato creato il preventivo o il contratto: da qui si contano i giorni di validità del preventivo (`pulito.edizione.validita_preventivo_giorni`). Vuota nei 198 contratti storici; la scrive l''API alla creazione';

-- 4. Aggancio dei contratti 2024: il cliente ha indicato lui l'espositore dei tre casi «da collegare».
ALTER TABLE commerciale.aggancio_contratto_2024 DROP CONSTRAINT ck_aggancio_metodo;
ALTER TABLE commerciale.aggancio_contratto_2024 ADD CONSTRAINT ck_aggancio_metodo
    CHECK (metodo IN ('nome_uguale', 'senza_forma_giuridica', 'stesso_stand_2025', 'conferma_cliente', 'da_collegare'));
COMMENT ON COLUMN commerciale.aggancio_contratto_2024.metodo IS '`nome_uguale` (Q-COM-04), `senza_forma_giuridica` (Q-COM-05), `stesso_stand_2025` (decisione del 2/11, punto 5), `conferma_cliente` (l''espositore lo ha indicato il cliente il 5/11: C2024-0028, C2024-0037 e C2024-0056), `da_collegare` (Q-COM-06)';

-- 5. Capienza dei padiglioni: nessuna correzione di schema. I valori provvisori (decisione del 6/11:
--    P1 14.000, P2 4.200, P3 2.300) sono dati e si cambiano con un aggiornamento dei dati.
COMMENT ON COLUMN pulito.padiglione.capienza IS 'Persone ammesse insieme nel padiglione. Valori provvisori nostri (decisione del 6/11/2026: P1 14.000, P2 4.200, P3 2.300): le capienze vere le comunica il cliente (C2) e si cambiano con un aggiornamento dei dati, senza toccare lo schema';

-- 6. I quattro ruoli. Senza queste righe il primo utente creato darebbe errore sulla chiave esterna
--    `fk_utente_ruolo`. `direzione` non è un ruolo: la direzione guarda Power BI e non ha un utente.
INSERT INTO accesso.ruolo (codice, descrizione) VALUES
    ('amministratore', 'Power Apps: gestisce preventivi, contratti, pagamenti, utenti e coda delle anomalie, scrive l''esito dell''approvazione degli sconti e vede presenze, visite e KPI. È anche il ruolo dell''account di servizio dei flussi'),
    ('commerciale', 'Power Apps: prepara preventivi e contratti, registra i pagamenti, legge l''anagrafica e gestisce la coda delle anomalie; vede l''esito dell''approvazione di uno sconto ma non lo scrive'),
    ('staff', 'Cruscotto web, con email e password: vede le presenze per padiglione e le visite agli stand'),
    ('espositore', 'Portale web, con email e password: vede solo le visite del proprio stand');
COMMENT ON TABLE accesso.ruolo IS 'I ruoli dell''applicazione (M1 - T3, M1 - T5): `amministratore`, `commerciale`, `staff`, `espositore`. Il ruolo lo decide l''API da qui, mai l''app. Le quattro righe sono scritte da V008. `direzione` non è un ruolo: la direzione guarda Power BI e non ha un utente.';
