-- V002__grezzo.sql
-- Grezzo: la copia fedele dei file e delle chiamate, tutto testo, senza nessuna conversione. Le celle mancanti dei file sono testo vuoto, non NULL: il vuoto si conserva com'è (M1 - T4). Nessun dato: solo struttura.

CREATE TABLE grezzo.biglietteria (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    id_ordine text NOT NULL,
    id_biglietto text NOT NULL,
    data_acquisto text NOT NULL,
    canale text NOT NULL,
    tipo_biglietto text NOT NULL,
    giorno_valido text NOT NULL,
    prezzo text NOT NULL,
    persone text NOT NULL,
    fascia_eta_titolare text NOT NULL,
    provincia text NOT NULL,
    codice_sconto text NOT NULL,
    CONSTRAINT pk_biglietteria PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_biglietteria_file CHECK (file_origine <> ''),
    CONSTRAINT ck_biglietteria_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.biglietteria IS 'Le due biglietterie (2024 e 2025), stesse 11 colonne, una riga per biglietto così come sta nel file; le due edizioni si distinguono da file_origine.';
COMMENT ON COLUMN grezzo.biglietteria.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.biglietteria.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.biglietteria.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.biglietteria.id_ordine IS 'Codice dell''ordine, come nel file';
COMMENT ON COLUMN grezzo.biglietteria.id_biglietto IS 'Codice del biglietto, come nel file';
COMMENT ON COLUMN grezzo.biglietteria.data_acquisto IS 'Data e ora d''acquisto, `gg/mm/aaaa hh:mm`';
COMMENT ON COLUMN grezzo.biglietteria.canale IS 'Canale di vendita';
COMMENT ON COLUMN grezzo.biglietteria.tipo_biglietto IS 'Tipo di biglietto con il nome dell''anno (8 nomi diversi nel 2024 e nel 2025)';
COMMENT ON COLUMN grezzo.biglietteria.giorno_valido IS 'Giorno di validità `gg/mm/aaaa` oppure `3 giorni`';
COMMENT ON COLUMN grezzo.biglietteria.prezzo IS 'Prezzo con la virgola decimale, già netto';
COMMENT ON COLUMN grezzo.biglietteria.persone IS 'Persone coperte dal biglietto (`1` o `4`)';
COMMENT ON COLUMN grezzo.biglietteria.fascia_eta_titolare IS 'Fascia d''età del titolare, può essere vuota o `famiglia`';
COMMENT ON COLUMN grezzo.biglietteria.provincia IS 'Provincia come scritta (sigla o nome), può essere vuota. `NA` è Napoli, non un vuoto (Q-BIG-19)';
COMMENT ON COLUMN grezzo.biglietteria.codice_sconto IS 'Codice sconto, può essere vuoto';

CREATE TABLE grezzo.tornelli_2024 (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    data text NOT NULL,
    ora text NOT NULL,
    varco text NOT NULL,
    codice text NOT NULL,
    esito text NOT NULL,
    CONSTRAINT pk_tornelli_2024 PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_tornelli_2024_file CHECK (file_origine <> ''),
    CONSTRAINT ck_tornelli_2024_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.tornelli_2024 IS 'Letture dei tornelli del 2024 (`tornelli_2024.csv`), una riga per lettura, come nel file.';
COMMENT ON COLUMN grezzo.tornelli_2024.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.tornelli_2024.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.tornelli_2024.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.tornelli_2024.data IS 'Giorno della lettura, `gg/mm/aaaa`, ora italiana';
COMMENT ON COLUMN grezzo.tornelli_2024.ora IS 'Ora della lettura, `hh:mm:ss`, ora italiana';
COMMENT ON COLUMN grezzo.tornelli_2024.varco IS 'Varco con lo spazio (`P1 Nord`)';
COMMENT ON COLUMN grezzo.tornelli_2024.codice IS 'Codice del biglietto letto';
COMMENT ON COLUMN grezzo.tornelli_2024.esito IS '`1` accettato, `0` rifiutato';

CREATE TABLE grezzo.tornelli_2025 (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    istante_utc text NOT NULL,
    codice_biglietto text NOT NULL,
    codice_varco text NOT NULL,
    esito text NOT NULL,
    CONSTRAINT pk_tornelli_2025 PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_tornelli_2025_file CHECK (file_origine <> ''),
    CONSTRAINT ck_tornelli_2025_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.tornelli_2025 IS 'Letture dei tornelli del 2025 (`tornelli_2025.csv`), una riga per lettura, come nel file.';
COMMENT ON COLUMN grezzo.tornelli_2025.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.tornelli_2025.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.tornelli_2025.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.tornelli_2025.istante_utc IS 'Istante della lettura in UTC, `aaaa-mm-ggThh:mm:ssZ`';
COMMENT ON COLUMN grezzo.tornelli_2025.codice_biglietto IS 'Codice del biglietto letto';
COMMENT ON COLUMN grezzo.tornelli_2025.codice_varco IS 'Varco con il trattino (`P1-Nord`)';
COMMENT ON COLUMN grezzo.tornelli_2025.esito IS '`OK` accettato, `KO` rifiutato';

CREATE TABLE grezzo.visite_stand_2025 (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    codice_stand text NOT NULL,
    data text NOT NULL,
    ora text NOT NULL,
    scansioni text NOT NULL,
    CONSTRAINT pk_visite_stand_2025 PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_visite_stand_2025_file CHECK (file_origine <> ''),
    CONSTRAINT ck_visite_stand_2025_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.visite_stand_2025 IS 'Conteggi orari delle scansioni agli stand del 2025 (`visite_stand_2025.csv`): una riga per stand, giorno e ora, non una per scansione.';
COMMENT ON COLUMN grezzo.visite_stand_2025.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.visite_stand_2025.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.visite_stand_2025.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.visite_stand_2025.codice_stand IS 'Stand delle scansioni';
COMMENT ON COLUMN grezzo.visite_stand_2025.data IS 'Giorno, `aaaa-mm-gg`';
COMMENT ON COLUMN grezzo.visite_stand_2025.ora IS 'Inizio dell''ora, `hh:mm`';
COMMENT ON COLUMN grezzo.visite_stand_2025.scansioni IS 'Scansioni in quell''ora (conteggio orario, non una riga per scansione)';

CREATE TABLE grezzo.contatti_stand_2025 (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    id_contatto text NOT NULL,
    codice_stand text NOT NULL,
    id_espositore text NOT NULL,
    istante text NOT NULL,
    email text NOT NULL,
    fascia_eta text NOT NULL,
    provincia text NOT NULL,
    consenso_marketing text NOT NULL,
    interesse text NOT NULL,
    CONSTRAINT pk_contatti_stand_2025 PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_contatti_stand_2025_file CHECK (file_origine <> ''),
    CONSTRAINT ck_contatti_stand_2025_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.contatti_stand_2025 IS 'Contatti raccolti agli stand nel 2025 (`contatti_stand_2025.csv`). Resta vuota finché M2 - T15 non decide: il file è storico e contiene dati personali, anche di minori.';
COMMENT ON COLUMN grezzo.contatti_stand_2025.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.contatti_stand_2025.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.contatti_stand_2025.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.contatti_stand_2025.id_contatto IS 'Codice del contatto';
COMMENT ON COLUMN grezzo.contatti_stand_2025.codice_stand IS 'Stand che ha raccolto il contatto';
COMMENT ON COLUMN grezzo.contatti_stand_2025.id_espositore IS 'Espositore dello stand';
COMMENT ON COLUMN grezzo.contatti_stand_2025.istante IS 'Istante del contatto, come nel file';
COMMENT ON COLUMN grezzo.contatti_stand_2025.email IS 'Email del visitatore (dato personale)';
COMMENT ON COLUMN grezzo.contatti_stand_2025.fascia_eta IS 'Fascia d''età del visitatore';
COMMENT ON COLUMN grezzo.contatti_stand_2025.provincia IS 'Provincia del visitatore';
COMMENT ON COLUMN grezzo.contatti_stand_2025.consenso_marketing IS '`SI` oppure vuoto';
COMMENT ON COLUMN grezzo.contatti_stand_2025.interesse IS 'Interesse dichiarato';

CREATE TABLE grezzo.espositori (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    id_espositore text NOT NULL,
    ragione_sociale text NOT NULL,
    partita_iva text NOT NULL,
    settore text NOT NULL,
    citta text NOT NULL,
    referente text NOT NULL,
    email_referente text NOT NULL,
    CONSTRAINT pk_espositori PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_espositori_file CHECK (file_origine <> ''),
    CONSTRAINT ck_espositori_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.espositori IS 'Foglio `Espositori` di `ARCADE_Commerciale.xlsx`, una riga per riga del foglio. Numeri e date restano il valore della cella scritto come testo.';
COMMENT ON COLUMN grezzo.espositori.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.espositori.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.espositori.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.espositori.id_espositore IS 'Codice dell''espositore (`ESP001`…)';
COMMENT ON COLUMN grezzo.espositori.ragione_sociale IS 'Nome dell''azienda';
COMMENT ON COLUMN grezzo.espositori.partita_iva IS 'Partita IVA, 11 cifre';
COMMENT ON COLUMN grezzo.espositori.settore IS 'Settore dell''azienda';
COMMENT ON COLUMN grezzo.espositori.citta IS 'Città dell''azienda';
COMMENT ON COLUMN grezzo.espositori.referente IS 'Nome del referente (dato personale)';
COMMENT ON COLUMN grezzo.espositori.email_referente IS 'Email del referente (dato personale)';

CREATE TABLE grezzo.planimetria (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    codice_stand text NOT NULL,
    padiglione text NOT NULL,
    nome_padiglione text NOT NULL,
    mq text NOT NULL,
    posizione text NOT NULL,
    attivo_dal text NOT NULL,
    CONSTRAINT pk_planimetria PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_planimetria_file CHECK (file_origine <> ''),
    CONSTRAINT ck_planimetria_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.planimetria IS 'Foglio `Planimetria` di `ARCADE_Commerciale.xlsx`, una riga per stand.';
COMMENT ON COLUMN grezzo.planimetria.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.planimetria.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.planimetria.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.planimetria.codice_stand IS 'Codice dello stand (`P1-A01`)';
COMMENT ON COLUMN grezzo.planimetria.padiglione IS 'Codice del padiglione (`P1`, `P2`, `P3`)';
COMMENT ON COLUMN grezzo.planimetria.nome_padiglione IS 'Nome del padiglione';
COMMENT ON COLUMN grezzo.planimetria.mq IS 'Superficie in m²';
COMMENT ON COLUMN grezzo.planimetria.posizione IS '`linea`, `angolo`, `penisola` o `isola`';
COMMENT ON COLUMN grezzo.planimetria.attivo_dal IS 'Prima edizione in cui lo stand esiste (`2024`, `2025`)';

CREATE TABLE grezzo.listino_2026 (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    codice text NOT NULL,
    voce text NOT NULL,
    unita text NOT NULL,
    prezzo_unitario_eur text NOT NULL,
    disponibilita text NOT NULL,
    note text NOT NULL,
    CONSTRAINT pk_listino_2026 PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_listino_2026_file CHECK (file_origine <> ''),
    CONSTRAINT ck_listino_2026_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.listino_2026 IS 'Foglio `Listino_2026` di `ARCADE_Commerciale.xlsx`, una riga per voce o condizione del listino.';
COMMENT ON COLUMN grezzo.listino_2026.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.listino_2026.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.listino_2026.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.listino_2026.codice IS 'Codice della voce (`SPAZIO-P1`, `MAGG-ANGOLO`, `SP-STAGE`, `EX-ARR`, `COND-ACCONTO`…)';
COMMENT ON COLUMN grezzo.listino_2026.voce IS 'Descrizione della voce';
COMMENT ON COLUMN grezzo.listino_2026.unita IS 'Unità (`m²`, `% su area`, `pacchetto`, `cad.`, `%`), può essere vuota';
COMMENT ON COLUMN grezzo.listino_2026.prezzo_unitario_eur IS 'Prezzo, oppure frazione per maggiorazioni e acconto (`0.1`, `0.3`), può essere vuoto';
COMMENT ON COLUMN grezzo.listino_2026.disponibilita IS 'Pacchetti disponibili per le sponsorizzazioni, `da planimetria` per le aree, altrimenti vuoto';
COMMENT ON COLUMN grezzo.listino_2026.note IS 'Note della voce, può essere vuota';

CREATE TABLE grezzo.contratti (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    id_contratto text NOT NULL,
    edizione text NOT NULL,
    id_espositore text NOT NULL,
    ragione_sociale text NOT NULL,
    partita_iva text NOT NULL,
    codice_stand text NOT NULL,
    data_firma text NOT NULL,
    imponibile_listino_eur text NOT NULL,
    sconto_pct text NOT NULL,
    imponibile_eur text NOT NULL,
    acconto_scadenza text NOT NULL,
    acconto_pagato_il text NOT NULL,
    saldo_scadenza text NOT NULL,
    saldo_pagato_il text NOT NULL,
    rinnovo text NOT NULL,
    CONSTRAINT pk_contratti PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_contratti_file CHECK (file_origine <> ''),
    CONSTRAINT ck_contratti_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.contratti IS 'Foglio `Contratti` di `ARCADE_Commerciale.xlsx`, una riga per contratto. Le date sono numeri seriali Excel (Q-COM-01).';
COMMENT ON COLUMN grezzo.contratti.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.contratti.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.contratti.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.contratti.id_contratto IS 'Codice del contratto (`C2025-0094`)';
COMMENT ON COLUMN grezzo.contratti.edizione IS 'Anno dell''edizione';
COMMENT ON COLUMN grezzo.contratti.id_espositore IS 'Codice dell''espositore, vuoto in tutti gli 88 contratti 2024';
COMMENT ON COLUMN grezzo.contratti.ragione_sociale IS 'Nome dell''azienda scritto nel contratto';
COMMENT ON COLUMN grezzo.contratti.partita_iva IS 'Partita IVA, vuota nei contratti 2024';
COMMENT ON COLUMN grezzo.contratti.codice_stand IS 'Stand venduto';
COMMENT ON COLUMN grezzo.contratti.data_firma IS 'Data di firma, numero seriale Excel';
COMMENT ON COLUMN grezzo.contratti.imponibile_listino_eur IS 'Imponibile a listino, prima dello sconto';
COMMENT ON COLUMN grezzo.contratti.sconto_pct IS 'Sconto come frazione (`0.05`)';
COMMENT ON COLUMN grezzo.contratti.imponibile_eur IS 'Imponibile dopo lo sconto';
COMMENT ON COLUMN grezzo.contratti.acconto_scadenza IS 'Scadenza dell''acconto, numero seriale';
COMMENT ON COLUMN grezzo.contratti.acconto_pagato_il IS 'Pagamento dell''acconto, numero seriale o vuoto';
COMMENT ON COLUMN grezzo.contratti.saldo_scadenza IS 'Scadenza del saldo, numero seriale';
COMMENT ON COLUMN grezzo.contratti.saldo_pagato_il IS 'Pagamento del saldo, numero seriale o vuoto';
COMMENT ON COLUMN grezzo.contratti.rinnovo IS '`1` oppure `0` (cella booleana del foglio)';

CREATE TABLE grezzo.righe_contratto (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    id_contratto text NOT NULL,
    riga text NOT NULL,
    codice_voce text NOT NULL,
    descrizione text NOT NULL,
    quantita text NOT NULL,
    prezzo_unitario_eur text NOT NULL,
    importo_eur text NOT NULL,
    CONSTRAINT pk_righe_contratto PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_righe_contratto_file CHECK (file_origine <> ''),
    CONSTRAINT ck_righe_contratto_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.righe_contratto IS 'Foglio `Righe_contratto` di `ARCADE_Commerciale.xlsx`, una riga per voce venduta in un contratto.';
COMMENT ON COLUMN grezzo.righe_contratto.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.righe_contratto.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.righe_contratto.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.righe_contratto.id_contratto IS 'Contratto della riga';
COMMENT ON COLUMN grezzo.righe_contratto.riga IS 'Numero della riga dentro il contratto';
COMMENT ON COLUMN grezzo.righe_contratto.codice_voce IS 'Codice della voce: `SPAZIO` e `MAGG` senza suffisso (Q-COM-08, Q-COM-09)';
COMMENT ON COLUMN grezzo.righe_contratto.descrizione IS 'Descrizione della riga';
COMMENT ON COLUMN grezzo.righe_contratto.quantita IS 'Quantità';
COMMENT ON COLUMN grezzo.righe_contratto.prezzo_unitario_eur IS 'Prezzo unitario dell''edizione del contratto';
COMMENT ON COLUMN grezzo.righe_contratto.importo_eur IS 'Importo della riga';

CREATE TABLE grezzo.leggimi_commerciale (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    foglio text NOT NULL,
    contenuto text NOT NULL,
    CONSTRAINT pk_leggimi_commerciale PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_leggimi_commerciale_file CHECK (file_origine <> ''),
    CONSTRAINT ck_leggimi_commerciale_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.leggimi_commerciale IS 'Foglio `LEGGIMI` di `ARCADE_Commerciale.xlsx`: descrive gli altri fogli. Si copia perché il grezzo è la copia fedele del file, ma non va nel pulito.';
COMMENT ON COLUMN grezzo.leggimi_commerciale.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.leggimi_commerciale.numero_riga IS 'Riga nel file o nel foglio, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.leggimi_commerciale.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.leggimi_commerciale.foglio IS 'Nome del foglio descritto';
COMMENT ON COLUMN grezzo.leggimi_commerciale.contenuto IS 'Cosa contiene il foglio';

CREATE TABLE grezzo.ingressi_api (
    id_ricezione bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    ricevuto_il timestamptz NOT NULL DEFAULT now(),
    id_evento text NOT NULL,
    codice_biglietto text NOT NULL,
    varco text NOT NULL,
    istante text NOT NULL,
    esito text NOT NULL,
    origine text,
    CONSTRAINT pk_ingressi_api PRIMARY KEY (id_ricezione)
);
COMMENT ON TABLE grezzo.ingressi_api IS 'Letture dei varchi e del simulatore ricevute con `POST /api/ingressi` (M7 - T4, T5), così come arrivano.';
COMMENT ON COLUMN grezzo.ingressi_api.id_ricezione IS 'Numero progressivo della lettura ricevuta';
COMMENT ON COLUMN grezzo.ingressi_api.ricevuto_il IS 'Istante in cui l''API ha ricevuto la lettura (ora del server)';
COMMENT ON COLUMN grezzo.ingressi_api.id_evento IS 'Identificatore della lettura mandato dal varco';
COMMENT ON COLUMN grezzo.ingressi_api.codice_biglietto IS 'Codice del biglietto letto';
COMMENT ON COLUMN grezzo.ingressi_api.varco IS 'Varco, come mandato';
COMMENT ON COLUMN grezzo.ingressi_api.istante IS 'Istante della lettura, ISO 8601 con fuso, come mandato';
COMMENT ON COLUMN grezzo.ingressi_api.esito IS '`OK` o `KO`, come mandato';
COMMENT ON COLUMN grezzo.ingressi_api.origine IS '`reale` o `simulatore`, come mandato (vuoto = `reale`)';

CREATE TABLE grezzo.visite_api (
    id_ricezione bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    ricevuto_il timestamptz NOT NULL DEFAULT now(),
    codice_stand text NOT NULL,
    codice_biglietto text,
    codice_giorno text,
    scansionato_da text NOT NULL,
    origine text,
    CONSTRAINT pk_visite_api PRIMARY KEY (id_ricezione)
);
COMMENT ON TABLE grezzo.visite_api IS 'Visite ricevute dalla pagina di scansione e dal simulatore con `POST /api/visite` (M7 - T7, T9, T5), così come arrivano.';
COMMENT ON COLUMN grezzo.visite_api.id_ricezione IS 'Numero progressivo della visita ricevuta';
COMMENT ON COLUMN grezzo.visite_api.ricevuto_il IS 'Istante in cui l''API ha ricevuto la visita: è l''ora della visita (ora del server, mai del telefono)';
COMMENT ON COLUMN grezzo.visite_api.codice_stand IS 'Stand, come mandato';
COMMENT ON COLUMN grezzo.visite_api.codice_biglietto IS 'Biglietto del visitatore; vuoto nelle visite del simulatore';
COMMENT ON COLUMN grezzo.visite_api.codice_giorno IS 'Codice del giorno dello stand, solo con M7 - T11 (proposta)';
COMMENT ON COLUMN grezzo.visite_api.scansionato_da IS '`visitatore` o `stand`, come mandato';
COMMENT ON COLUMN grezzo.visite_api.origine IS '`reale` o `simulatore`, come mandato (vuoto = `reale`)';
