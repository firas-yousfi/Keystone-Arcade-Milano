-- V005__commerciale.sql
-- Il processo di vendita dello stand: espositori, stand, listino, contratti, righe, pagamenti, prelazioni. Le colonne sono quelle di M2 - T2. La chiave esterna `contratto.chiusore` si aggiunge in V006.

CREATE TABLE commerciale.espositore (
    id_espositore text NOT NULL,
    ragione_sociale text NOT NULL,
    partita_iva text,
    settore text,
    citta text,
    referente text,
    email_referente text NOT NULL,
    CONSTRAINT pk_espositore PRIMARY KEY (id_espositore),
    CONSTRAINT uq_espositore_partita_iva UNIQUE (partita_iva),
    CONSTRAINT ck_espositore_id CHECK (id_espositore ~ '^ESP[0-9]{3,}$'),
    CONSTRAINT ck_espositore_ragione_sociale CHECK (ragione_sociale <> ''),
    CONSTRAINT ck_espositore_partita_iva CHECK (partita_iva ~ '^[0-9]{11}$'),
    CONSTRAINT ck_espositore_email CHECK (email_referente ~ '^[^@[:space:]]+@[^@[:space:]]+$')
);
COMMENT ON TABLE commerciale.espositore IS 'Le aziende che espongono o sono in trattativa. Le colonne sono quelle di M2 - T2.';
COMMENT ON COLUMN commerciale.espositore.id_espositore IS 'Codice dell''espositore, formato `ESP001`';
COMMENT ON COLUMN commerciale.espositore.ragione_sociale IS 'Nome dell''azienda. Nei contratti 2024 il nome è l''unico legame con l''espositore (M2 - T8)';
COMMENT ON COLUMN commerciale.espositore.partita_iva IS '11 cifre, unica se presente. È testo perché 4 partite IVA su 135 cominciano con uno zero. Facoltativa (M2 - T2): un''azienda può non averla';
COMMENT ON COLUMN commerciale.espositore.settore IS 'Settore dell''azienda (10 valori nel foglio)';
COMMENT ON COLUMN commerciale.espositore.citta IS 'Città (14 valori nel foglio)';
COMMENT ON COLUMN commerciale.espositore.referente IS 'Persona di contatto. Dato personale';
COMMENT ON COLUMN commerciale.espositore.email_referente IS 'Indirizzo del referente. Dato personale. Serve ai flussi che scrivono all''espositore (M5)';

CREATE TABLE commerciale.stand (
    codice_stand text NOT NULL,
    codice_padiglione text NOT NULL,
    mq numeric(8,2) NOT NULL,
    posizione text NOT NULL,
    attivo_dal smallint NOT NULL,
    CONSTRAINT pk_stand PRIMARY KEY (codice_stand),
    CONSTRAINT fk_stand_padiglione FOREIGN KEY (codice_padiglione) REFERENCES pulito.padiglione (codice),
    CONSTRAINT fk_stand_attivo_dal FOREIGN KEY (attivo_dal) REFERENCES pulito.edizione (anno),
    CONSTRAINT ck_stand_codice CHECK (codice_stand ~ '^P[0-9]+-[A-Z0-9]+$'),
    CONSTRAINT ck_stand_padiglione CHECK (codice_stand LIKE codice_padiglione || '-%'),
    CONSTRAINT ck_stand_mq CHECK (mq > 0),
    CONSTRAINT ck_stand_posizione CHECK (posizione IN ('linea', 'angolo', 'penisola', 'isola'))
);
COMMENT ON TABLE commerciale.stand IS 'La planimetria: gli stand che si possono vendere. Lo stand è lo stesso in ogni edizione; se sia libero, in preventivo o venduto dipende dall''edizione e si ricava dal contratto, quindi non è una colonna.';
COMMENT ON COLUMN commerciale.stand.codice_stand IS 'Codice dello stand, formato `P1-A01`';
COMMENT ON COLUMN commerciale.stand.codice_padiglione IS '`P1`, `P2` o `P3`: è l''inizio del codice dello stand';
COMMENT ON COLUMN commerciale.stand.mq IS 'Metri quadri, maggiori di 0. Nei dati sempre interi, da 4 a 144';
COMMENT ON COLUMN commerciale.stand.posizione IS '`linea`, `angolo`, `penisola` o `isola`';
COMMENT ON COLUMN commerciale.stand.attivo_dal IS 'Primo anno in cui lo stand è disponibile (2024 o 2025). È un anno e non una data';

CREATE TABLE commerciale.voce_listino (
    edizione smallint NOT NULL,
    codice text NOT NULL,
    voce text NOT NULL,
    unita text,
    prezzo_unitario_eur numeric(12,2),
    disponibilita integer,
    note text,
    categoria text NOT NULL,
    percentuale numeric(5,4),
    CONSTRAINT pk_voce_listino PRIMARY KEY (edizione, codice),
    CONSTRAINT fk_voce_listino_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT ck_voce_listino_categoria CHECK (categoria IN ('area', 'maggiorazione', 'extra', 'sponsorizzazione', 'condizione')),
    CONSTRAINT ck_voce_listino_codice CHECK (categoria = CASE split_part(codice, '-', 1) WHEN 'SPAZIO' THEN 'area' WHEN 'MAGG' THEN 'maggiorazione' WHEN 'EX' THEN 'extra' WHEN 'SP' THEN 'sponsorizzazione' WHEN 'COND' THEN 'condizione' ELSE 'sconosciuta' END),
    CONSTRAINT ck_voce_listino_prezzo CHECK (prezzo_unitario_eur >= 0),
    CONSTRAINT ck_voce_listino_disponibilita CHECK (disponibilita > 0 AND categoria = 'sponsorizzazione' OR disponibilita IS NULL),
    CONSTRAINT ck_voce_listino_percentuale CHECK (percentuale BETWEEN 0 AND 1 AND prezzo_unitario_eur IS NULL AND categoria IN ('maggiorazione', 'condizione') OR percentuale IS NULL),
    CONSTRAINT ck_voce_listino_maggiorazione CHECK (categoria <> 'maggiorazione' OR percentuale IS NOT NULL),
    CONSTRAINT ck_voce_listino_in_euro CHECK (categoria NOT IN ('area', 'extra', 'sponsorizzazione') OR prezzo_unitario_eur IS NOT NULL)
);
COMMENT ON TABLE commerciale.voce_listino IS 'Il listino: le 18 voci vendibili (area, maggiorazioni, extra, sponsorizzazioni) e le 2 condizioni (`COND-ACCONTO`, `COND-PRELAZ`). Nei file esiste solo il listino 2026.';
COMMENT ON COLUMN commerciale.voce_listino.edizione IS 'Edizione del listino. Oggi solo 2026. Fa parte della chiave, come propone il dizionario';
COMMENT ON COLUMN commerciale.voce_listino.codice IS 'Codice della voce, per esempio `SPAZIO-P1`, `MAGG-ANGOLO`, `EX-EL3`, `SP-TORNEO`';
COMMENT ON COLUMN commerciale.voce_listino.voce IS 'Nome leggibile della voce, per esempio «Naming Main Stage». È l''unico nome che capisce chi vende';
COMMENT ON COLUMN commerciale.voce_listino.unita IS '`m²`, `% su area`, `cad.`, `pacchetto` o `%`. Vuota per `COND-PRELAZ`';
COMMENT ON COLUMN commerciale.voce_listino.prezzo_unitario_eur IS 'Prezzo in euro. Vuoto per le voci a percentuale (che vanno in `percentuale`) e per `COND-PRELAZ`';
COMMENT ON COLUMN commerciale.voce_listino.disponibilita IS 'Quanti pacchetti si possono vendere per edizione. Solo i 6 codici `SP-…` hanno un numero. Vuota vuol dire nessun limite e mai 0';
COMMENT ON COLUMN commerciale.voce_listino.note IS 'Nota del listino (per `COND-PRELAZ`: «fino al 31 marzo 2026 sullo stesso stand»)';
COMMENT ON COLUMN commerciale.voce_listino.categoria IS '`area` (3 voci), `maggiorazione` (3), `extra` (6), `sponsorizzazione` (6), `condizione` (2). Si ricava dall''inizio del codice';
COMMENT ON COLUMN commerciale.voce_listino.percentuale IS 'Valore tra 0 e 1 delle voci a percentuale: 0,10 / 0,15 / 0,25 per le maggiorazioni e 0,30 per `COND-ACCONTO`. Nel foglio stanno in `prezzo_unitario_eur`, che non sono euro';

CREATE TABLE commerciale.contratto (
    id_contratto text NOT NULL,
    edizione smallint NOT NULL,
    id_espositore text,
    partita_iva text,
    codice_stand text NOT NULL,
    data_firma date,
    imponibile_listino_eur numeric(12,2) NOT NULL,
    sconto_pct numeric(5,4) NOT NULL,
    imponibile_eur numeric(12,2) NOT NULL,
    rinnovo boolean NOT NULL,
    stato text NOT NULL,
    chiusore integer,
    approvato_da text,
    commento_approvazione text,
    CONSTRAINT pk_contratto PRIMARY KEY (id_contratto),
    CONSTRAINT fk_contratto_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT fk_contratto_espositore FOREIGN KEY (id_espositore) REFERENCES commerciale.espositore (id_espositore),
    CONSTRAINT fk_contratto_stand FOREIGN KEY (codice_stand) REFERENCES commerciale.stand (codice_stand),
    CONSTRAINT ck_contratto_id CHECK (id_contratto ~ '^C[0-9]{4}-[0-9]{4}$' AND substr(id_contratto, 2, 4) = edizione::text),
    CONSTRAINT ck_contratto_partita_iva CHECK (partita_iva ~ '^[0-9]{11}$'),
    CONSTRAINT ck_contratto_imponibile_listino CHECK (imponibile_listino_eur >= 0),
    CONSTRAINT ck_contratto_sconto CHECK (sconto_pct BETWEEN 0 AND 0.20),
    CONSTRAINT ck_contratto_imponibile CHECK (abs(imponibile_eur - imponibile_listino_eur * (1 - sconto_pct)) <= 0.005),
    CONSTRAINT ck_contratto_stato CHECK (stato IN ('bozza', 'in approvazione', 'da firmare', 'firmato', 'annullato')),
    CONSTRAINT ck_contratto_firma CHECK ((stato = 'firmato') = (data_firma IS NOT NULL)),
    CONSTRAINT ck_contratto_approvato_da CHECK (approvato_da ~ '^[^@[:space:]]+@[^@[:space:]]+$')
);
COMMENT ON TABLE commerciale.contratto IS 'La vendita di uno stand a un espositore in un''edizione. Il preventivo è un contratto in uno stato (M1 - T5): non esiste una tabella a parte. `acconto pagato` e `saldato` non si salvano: l''API li calcola dalle date di `pagamento`.';
COMMENT ON COLUMN commerciale.contratto.id_contratto IS 'Codice del contratto, formato `C2025-0089`. Le quattro cifre dopo `C` sono l''edizione';
COMMENT ON COLUMN commerciale.contratto.edizione IS '2024, 2025 o 2026';
COMMENT ON COLUMN commerciale.contratto.id_espositore IS 'Chi compra. Vuoto nei 88 contratti 2024 finché M2 - T8 non li aggancia; resta vuoto per i 3 «da collegare». IN ATTESA (C11)';
COMMENT ON COLUMN commerciale.contratto.partita_iva IS 'Vuota nel foglio per i 88 contratti 2024; dopo l''aggancio la riempie l''anagrafica (Q-COM-03). IN ATTESA (C11)';
COMMENT ON COLUMN commerciale.contratto.codice_stand IS 'Lo stand venduto';
COMMENT ON COLUMN commerciale.contratto.data_firma IS 'Giorno della firma. Vuota finché il contratto non è firmato';
COMMENT ON COLUMN commerciale.contratto.imponibile_listino_eur IS 'Totale a listino: area, maggiorazione, extra e sponsorizzazioni';
COMMENT ON COLUMN commerciale.contratto.sconto_pct IS 'Sconto tra 0 e 0,20; nei dati 0, 0,05, 0,10, 0,15 o 0,20. Vale sul totale intero, extra e sponsorizzazioni compresi. IN ATTESA (C7)';
COMMENT ON COLUMN commerciale.contratto.imponibile_eur IS 'Importo dopo lo sconto';
COMMENT ON COLUMN commerciale.contratto.rinnovo IS 'L''espositore ha già esposto nell''edizione precedente. Per il 2026 l''edizione precedente sarebbe il 2025: non confermato, IN ATTESA (C6)';
COMMENT ON COLUMN commerciale.contratto.stato IS '`bozza`, `in approvazione`, `da firmare`, `firmato`, `annullato`. I 198 contratti storici sono tutti `firmato`';
COMMENT ON COLUMN commerciale.contratto.chiusore IS 'Chi ha chiuso la vendita: un utente, non un ruolo. Vuoto nei 198 contratti storici';
COMMENT ON COLUMN commerciale.contratto.approvato_da IS 'Email dell''approvatore dello sconto oltre il 5%, come nel corpo dell''approvazione (M1 - T5): è un parametro del flusso e può non essere un utente dell''app. IN ATTESA (C7)';
COMMENT ON COLUMN commerciale.contratto.commento_approvazione IS 'Commento dell''approvatore (nell''API si chiama `commento`); obbligatorio se lo sconto è rifiutato';

CREATE UNIQUE INDEX uq_contratto_edizione_stand ON commerciale.contratto (edizione, codice_stand) WHERE stato <> 'annullato';
CREATE INDEX ix_contratto_espositore ON commerciale.contratto (id_espositore);

CREATE TABLE commerciale.riga_contratto (
    id_contratto text NOT NULL,
    riga smallint NOT NULL,
    codice_voce text NOT NULL,
    descrizione text,
    quantita numeric(10,2) NOT NULL,
    prezzo_unitario_eur numeric(12,2) NOT NULL,
    importo_eur numeric(12,2) NOT NULL,
    CONSTRAINT pk_riga_contratto PRIMARY KEY (id_contratto, riga),
    CONSTRAINT fk_riga_contratto_contratto FOREIGN KEY (id_contratto) REFERENCES commerciale.contratto (id_contratto),
    CONSTRAINT ck_riga_contratto_riga CHECK (riga >= 1),
    CONSTRAINT ck_riga_contratto_codice CHECK (codice_voce ~ '^(SPAZIO|MAGG|EX|SP)-[A-Z0-9]+$'),
    CONSTRAINT ck_riga_contratto_quantita CHECK (quantita > 0),
    CONSTRAINT ck_riga_contratto_prezzo CHECK (prezzo_unitario_eur >= 0),
    CONSTRAINT ck_riga_contratto_importo CHECK (abs(importo_eur - quantita * prezzo_unitario_eur) <= 0.005)
);
COMMENT ON TABLE commerciale.riga_contratto IS 'Le voci vendute in un contratto, una per riga: area, maggiorazione, extra e sponsorizzazioni (le sponsorizzazioni non hanno una tabella: sono righe con codice `SP-…`). `codice_voce` non è un riferimento a `voce_listino`: è una regola (Q-COM-18).';
COMMENT ON COLUMN commerciale.riga_contratto.id_contratto IS 'Il contratto della riga';
COMMENT ON COLUMN commerciale.riga_contratto.riga IS 'Numero della riga nel contratto, da 1 a 8 nei dati';
COMMENT ON COLUMN commerciale.riga_contratto.codice_voce IS 'Il codice del listino. Per `SPAZIO` e `MAGG` il foglio non lo dice: si ricava (Q-COM-08, Q-COM-09). Non è un riferimento a `voce_listino`: i listini 2024 e 2025 non esistono nei file';
COMMENT ON COLUMN commerciale.riga_contratto.descrizione IS 'Etichetta stampata sul contratto. Non serve al calcolo';
COMMENT ON COLUMN commerciale.riga_contratto.quantita IS 'Quante unità, maggiore di 0. m² per l''area e per `EX-ARR`, cad. per `EX-PASS` ed `EX-PARK`; per le maggiorazioni e le sponsorizzazioni è sempre 1';
COMMENT ON COLUMN commerciale.riga_contratto.prezzo_unitario_eur IS 'Prezzo di quell''edizione: il contratto conserva i prezzi con cui è stato firmato. Per la maggiorazione è l''importo in euro e non la percentuale';
COMMENT ON COLUMN commerciale.riga_contratto.importo_eur IS 'Quantità per prezzo';

CREATE TABLE commerciale.pagamento (
    id_contratto text NOT NULL,
    tipo text NOT NULL,
    scadenza date NOT NULL,
    importo_previsto_eur numeric(12,2) NOT NULL,
    pagato_il date,
    importo_eur numeric(12,2),
    CONSTRAINT pk_pagamento PRIMARY KEY (id_contratto, tipo),
    CONSTRAINT fk_pagamento_contratto FOREIGN KEY (id_contratto) REFERENCES commerciale.contratto (id_contratto),
    CONSTRAINT ck_pagamento_tipo CHECK (tipo IN ('acconto', 'saldo')),
    CONSTRAINT ck_pagamento_importo_previsto CHECK (importo_previsto_eur >= 0),
    CONSTRAINT ck_pagamento_importo CHECK (importo_eur >= 0 AND pagato_il IS NOT NULL OR importo_eur IS NULL)
);
COMMENT ON TABLE commerciale.pagamento IS 'Acconto e saldo di un contratto firmato: quando scadono, quanto vanno pagati e quando sono stati pagati. Non ha un foglio: nasce dalle quattro date di `Contratti`. Non c''è nessun vincolo d''ordine fra le due scadenze né fra le due date di pagamento (nel 2025 c''è un acconto che scade dopo il saldo: `C2025-0120`).';
COMMENT ON COLUMN commerciale.pagamento.id_contratto IS 'Il contratto';
COMMENT ON COLUMN commerciale.pagamento.tipo IS '`acconto` oppure `saldo`: una riga ciascuno';
COMMENT ON COLUMN commerciale.pagamento.scadenza IS 'Quando va pagato. Nei dati: acconto = firma + 15 giorni, saldo = primo giorno di fiera − 30 giorni. Se l''acconto sia «alla firma» o 15 giorni dopo: IN ATTESA (C8)';
COMMENT ON COLUMN commerciale.pagamento.importo_previsto_eur IS 'Quanto va pagato, scritto alla firma e poi invariato: acconto = 30% di `imponibile_eur` arrotondato al centesimo, saldo = imponibile − acconto. ASSUNZIONE, da confermare con Firas';
COMMENT ON COLUMN commerciale.pagamento.pagato_il IS 'Quando è stato pagato. Vuota solo se non è ancora pagato';
COMMENT ON COLUMN commerciale.pagamento.importo_eur IS 'L''importo pagato, nome come nell''API. Vuoto finché il cliente non decide se registra gli importi: IN ATTESA (C8). Nei file i pagamenti hanno solo le date';

CREATE TABLE commerciale.prelazione (
    edizione smallint NOT NULL,
    codice_stand text NOT NULL,
    id_espositore text NOT NULL,
    id_contratto_nuovo text,
    CONSTRAINT pk_prelazione PRIMARY KEY (edizione, codice_stand),
    CONSTRAINT fk_prelazione_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT fk_prelazione_stand FOREIGN KEY (codice_stand) REFERENCES commerciale.stand (codice_stand),
    CONSTRAINT fk_prelazione_espositore FOREIGN KEY (id_espositore) REFERENCES commerciale.espositore (id_espositore),
    CONSTRAINT fk_prelazione_contratto_nuovo FOREIGN KEY (id_contratto_nuovo) REFERENCES commerciale.contratto (id_contratto)
);
COMMENT ON TABLE commerciale.prelazione IS 'Il diritto dell''espositore di un''edizione di tenere lo stesso stand nell''edizione successiva (listino: `COND-PRELAZ`). I fogli non hanno nessuna riga di prelazione: la tabella nasce vuota. «Valida», «scaduta» ed «esercitata» si calcolano da `id_contratto_nuovo` e da `pulito.edizione.scadenza_prelazione`.';
COMMENT ON COLUMN commerciale.prelazione.edizione IS 'Per quale edizione vale il diritto: 2026 o 2027. IN ATTESA (C6)';
COMMENT ON COLUMN commerciale.prelazione.codice_stand IS 'Lo stand, lo stesso dell''edizione precedente';
COMMENT ON COLUMN commerciale.prelazione.id_espositore IS 'Chi ha il diritto: l''espositore che aveva lo stand nell''edizione precedente';
COMMENT ON COLUMN commerciale.prelazione.id_contratto_nuovo IS 'Il contratto nato dall''esercizio della prelazione. Se vuoto, la prelazione è «valida» o «scaduta»; se c''è, è «esercitata». ASSUNZIONE';

CREATE TABLE commerciale.aggancio_contratto_2024 (
    id_contratto text NOT NULL,
    id_espositore text,
    metodo text NOT NULL,
    codice_regola text NOT NULL,
    verificato boolean NOT NULL DEFAULT false,
    CONSTRAINT pk_aggancio_contratto_2024 PRIMARY KEY (id_contratto),
    CONSTRAINT fk_aggancio_contratto FOREIGN KEY (id_contratto) REFERENCES commerciale.contratto (id_contratto),
    CONSTRAINT fk_aggancio_espositore FOREIGN KEY (id_espositore) REFERENCES commerciale.espositore (id_espositore),
    CONSTRAINT fk_aggancio_regola FOREIGN KEY (codice_regola) REFERENCES qualita.regola (codice),
    CONSTRAINT ck_aggancio_metodo CHECK (metodo IN ('nome_uguale', 'senza_forma_giuridica', 'stesso_stand_2025', 'da_collegare')),
    CONSTRAINT ck_aggancio_da_collegare CHECK ((metodo = 'da_collegare') = (id_espositore IS NULL))
);
COMMENT ON TABLE commerciale.aggancio_contratto_2024 IS 'Il collegamento fra gli 88 contratti 2024 (senza `id_espositore` né `partita_iva`) e l''anagrafica, che si costruisce in M2 - T8. Sta in una tabella a sé così si vede come è stato fatto ogni aggancio, e il contratto non va mai in quarantena (Q-COM-06): finisce in quarantena solo il collegamento.';
COMMENT ON COLUMN commerciale.aggancio_contratto_2024.id_contratto IS 'Contratto 2024';
COMMENT ON COLUMN commerciale.aggancio_contratto_2024.id_espositore IS 'Espositore trovato; vuoto se «da collegare»';
COMMENT ON COLUMN commerciale.aggancio_contratto_2024.metodo IS '`nome_uguale` (Q-COM-04), `senza_forma_giuridica` (Q-COM-05), `stesso_stand_2025` (decisione del 2/11, punto 5), `da_collegare` (Q-COM-06)';
COMMENT ON COLUMN commerciale.aggancio_contratto_2024.codice_regola IS 'Regola che ha deciso l''aggancio';
COMMENT ON COLUMN commerciale.aggancio_contratto_2024.verificato IS 'Vero se è nel campione verificato a mano (M2 - T8)';

ALTER TABLE pulito.visita_oraria ADD CONSTRAINT fk_visita_oraria_stand FOREIGN KEY (codice_stand) REFERENCES commerciale.stand (codice_stand);
ALTER TABLE pulito.visita ADD CONSTRAINT fk_visita_stand FOREIGN KEY (codice_stand) REFERENCES commerciale.stand (codice_stand);
