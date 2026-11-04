-- V003__pulito.sql
-- Pulito: un solo formato, con le regole di qualità applicate. Le chiavi esterne verso `commerciale.stand` si aggiungono in V005, quando lo stand esiste. Nessun dato: solo struttura.

CREATE TABLE pulito.edizione (
    anno smallint NOT NULL,
    primo_giorno date NOT NULL,
    ultimo_giorno date NOT NULL,
    date_confermate boolean NOT NULL DEFAULT false,
    data_limite_vendite date,
    scadenza_prelazione date,
    CONSTRAINT pk_edizione PRIMARY KEY (anno),
    CONSTRAINT ck_edizione_anno CHECK (anno BETWEEN 2024 AND 2099),
    CONSTRAINT ck_edizione_giorni CHECK (primo_giorno <= ultimo_giorno)
);
COMMENT ON TABLE pulito.edizione IS 'Le tre edizioni della fiera. Il 2026 è il giorno zero del confronto. La scadenza del saldo non si salva: è `primo_giorno` meno 30 giorni.';
COMMENT ON COLUMN pulito.edizione.anno IS 'Anno dell''edizione: 2024, 2025, 2026';
COMMENT ON COLUMN pulito.edizione.primo_giorno IS 'Primo giorno di fiera';
COMMENT ON COLUMN pulito.edizione.ultimo_giorno IS 'Ultimo giorno di fiera (`primo_giorno` ≤ `ultimo_giorno`)';
COMMENT ON COLUMN pulito.edizione.date_confermate IS 'Falso finché il cliente non conferma le date (2026: C3)';
COMMENT ON COLUMN pulito.edizione.data_limite_vendite IS 'Oltre questa data non si firma più un contratto; vuota finché il cliente non risponde (C8, IN ATTESA)';
COMMENT ON COLUMN pulito.edizione.scadenza_prelazione IS 'Fine della prelazione sullo stesso stand per l''edizione (2026: 31/03/2026, C6 IN ATTESA)';

CREATE TABLE pulito.padiglione (
    codice text NOT NULL,
    nome text NOT NULL,
    capienza integer,
    CONSTRAINT pk_padiglione PRIMARY KEY (codice),
    CONSTRAINT ck_padiglione_codice CHECK (codice ~ '^P[0-9]+$'),
    CONSTRAINT ck_padiglione_nome CHECK (nome <> ''),
    CONSTRAINT ck_padiglione_capienza CHECK (capienza > 0)
);
COMMENT ON TABLE pulito.padiglione IS 'I padiglioni della fiera.';
COMMENT ON COLUMN pulito.padiglione.codice IS '`P1`, `P2`, `P3`';
COMMENT ON COLUMN pulito.padiglione.nome IS 'Nome del padiglione (`Console & PC`…)';
COMMENT ON COLUMN pulito.padiglione.capienza IS 'Persone ammesse insieme nel padiglione; vuota finché il cliente non risponde (C2, M2 - T5)';

CREATE TABLE pulito.varco (
    codice text NOT NULL,
    nome_2024 text NOT NULL,
    codice_padiglione text NOT NULL,
    CONSTRAINT pk_varco PRIMARY KEY (codice),
    CONSTRAINT uq_varco_nome_2024 UNIQUE (nome_2024),
    CONSTRAINT uq_varco_codice_padiglione UNIQUE (codice, codice_padiglione),
    CONSTRAINT fk_varco_padiglione FOREIGN KEY (codice_padiglione) REFERENCES pulito.padiglione (codice),
    CONSTRAINT ck_varco_codice CHECK (codice LIKE codice_padiglione || '-%'),
    CONSTRAINT ck_varco_nome_2024 CHECK (nome_2024 LIKE codice_padiglione || ' %')
);
COMMENT ON TABLE pulito.varco IS 'I varchi: sono per padiglione, non c''è un ingresso unico (analisi §9.5).';
COMMENT ON COLUMN pulito.varco.codice IS 'Codice del varco nel formato unico, con il trattino (`P1-Nord`)';
COMMENT ON COLUMN pulito.varco.nome_2024 IS 'Lo stesso varco scritto come nel 2024 (`P1 Nord`), per la conversione Q-TOR-02';
COMMENT ON COLUMN pulito.varco.codice_padiglione IS 'Padiglione del varco';

CREATE TABLE pulito.tipo_biglietto (
    codice text NOT NULL,
    nome text NOT NULL,
    nome_2024 text NOT NULL,
    persone smallint NOT NULL,
    validita text NOT NULL,
    titolare_adulto boolean NOT NULL,
    CONSTRAINT pk_tipo_biglietto PRIMARY KEY (codice),
    CONSTRAINT uq_tipo_biglietto_nome UNIQUE (nome),
    CONSTRAINT uq_tipo_biglietto_nome_2024 UNIQUE (nome_2024),
    CONSTRAINT ck_tipo_biglietto_persone CHECK (persone > 0),
    CONSTRAINT ck_tipo_biglietto_validita CHECK (validita IN ('giorno', 'edizione'))
);
COMMENT ON TABLE pulito.tipo_biglietto IS 'Gli 8 tipi di biglietto, con il nome del 2025 e quello del 2024 (Q-BIG-01, IN ATTESA C12).';
COMMENT ON COLUMN pulito.tipo_biglietto.codice IS 'Codice nostro, corto e stabile fra le edizioni: `intero`, `ridotto`, `omaggio_u8`, `abbonamento_3g`, `family`, `business`, `vip`, `stampa`';
COMMENT ON COLUMN pulito.tipo_biglietto.nome IS 'Nome del 2025 (`Giornaliero intero`…)';
COMMENT ON COLUMN pulito.tipo_biglietto.nome_2024 IS 'Nome del 2024 (`Intero`…)';
COMMENT ON COLUMN pulito.tipo_biglietto.persone IS 'Persone coperte: 4 per il Family, 1 per gli altri (Q-BIG-17)';
COMMENT ON COLUMN pulito.tipo_biglietto.validita IS '`giorno` (vale nel `giorno_valido`) oppure `edizione` (abbonamento, vale tutti i giorni: Q-BIG-10)';
COMMENT ON COLUMN pulito.tipo_biglietto.titolare_adulto IS 'Vero per Business Day e Accredito stampa: il titolare si considera adulto anche senza fascia (Q-BIG-05)';

CREATE TABLE pulito.ordine (
    id_ordine text NOT NULL,
    edizione smallint NOT NULL,
    data_acquisto timestamptz NOT NULL,
    canale text NOT NULL,
    codice_sconto text,
    CONSTRAINT pk_ordine PRIMARY KEY (id_ordine),
    CONSTRAINT fk_ordine_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT ck_ordine_canale CHECK (canale IN ('Online', 'Cassa', 'Rivenditore partner')),
    CONSTRAINT ck_ordine_codice_sconto CHECK (codice_sconto <> '')
);
COMMENT ON TABLE pulito.ordine IS 'Un ordine del cliente. `Data acquisto`, `Canale` e `Codice sconto` sono uguali per tutti i biglietti dello stesso ordine (controllato sui due file): stanno qui, non nel biglietto.';
COMMENT ON COLUMN pulito.ordine.id_ordine IS 'Codice dell''ordine del cliente (`O24…`, `O25…`): unico anche fra le due edizioni';
COMMENT ON COLUMN pulito.ordine.edizione IS 'Edizione dell''ordine';
COMMENT ON COLUMN pulito.ordine.data_acquisto IS 'Istante d''acquisto in ora italiana (Q-BIG-12)';
COMMENT ON COLUMN pulito.ordine.canale IS '`Online`, `Cassa`, `Rivenditore partner`';
COMMENT ON COLUMN pulito.ordine.codice_sconto IS '`EARLY10`, `SCUOLA`, `STUDENTI`; vuoto = nessun codice. Il prezzo è già netto (Q-BIG-14…16)';

CREATE TABLE pulito.biglietto (
    id_biglietto text NOT NULL,
    id_ordine text NOT NULL,
    codice_tipo text NOT NULL,
    giorno_valido date,
    prezzo_eur numeric(12,2) NOT NULL,
    persone smallint NOT NULL,
    fascia_eta text NOT NULL,
    provincia text,
    trattato_come_minore boolean NOT NULL,
    CONSTRAINT pk_biglietto PRIMARY KEY (id_biglietto),
    CONSTRAINT fk_biglietto_ordine FOREIGN KEY (id_ordine) REFERENCES pulito.ordine (id_ordine),
    CONSTRAINT fk_biglietto_tipo FOREIGN KEY (codice_tipo) REFERENCES pulito.tipo_biglietto (codice),
    CONSTRAINT ck_biglietto_prezzo CHECK (prezzo_eur >= 0),
    CONSTRAINT ck_biglietto_persone CHECK (persone > 0),
    CONSTRAINT ck_biglietto_fascia CHECK (fascia_eta IN ('0-7', '8-13', '14-17', '18-24', '25-34', '35-44', '45+', 'famiglia', 'non indicata')),
    CONSTRAINT ck_biglietto_provincia CHECK (provincia ~ '^[A-Z]{2}$'),
    CONSTRAINT ck_biglietto_minore CHECK (fascia_eta NOT IN ('0-7', '8-13', '14-17') OR trattato_come_minore),
    CONSTRAINT ck_biglietto_adulto CHECK (fascia_eta NOT IN ('18-24', '25-34', '35-44', '45+') OR NOT trattato_come_minore)
);
COMMENT ON TABLE pulito.biglietto IS 'Un biglietto venduto.';
COMMENT ON COLUMN pulito.biglietto.id_biglietto IS 'Codice del biglietto (`T24…`, `T25…`), lo stesso letto ai varchi. Unico in ogni file e fra le due edizioni';
COMMENT ON COLUMN pulito.biglietto.id_ordine IS 'Ordine del biglietto';
COMMENT ON COLUMN pulito.biglietto.codice_tipo IS 'Tipo, dopo la conversione dei nomi 2024 (Q-BIG-01)';
COMMENT ON COLUMN pulito.biglietto.giorno_valido IS 'Giorno in cui vale; vuoto per l''abbonamento, che vale tutta l''edizione (Q-BIG-10, Q-BIG-11)';
COMMENT ON COLUMN pulito.biglietto.prezzo_eur IS 'Prezzo pagato, netto, con il punto decimale (Q-BIG-13). 0 per i gratuiti';
COMMENT ON COLUMN pulito.biglietto.persone IS 'Persone coperte (> 0)';
COMMENT ON COLUMN pulito.biglietto.fascia_eta IS '`0-7`, `8-13`, `14-17`, `18-24`, `25-34`, `35-44`, `45+`, `famiglia`, `non indicata` (il vuoto diventa `non indicata`: Q-BIG-03, Q-BIG-04)';
COMMENT ON COLUMN pulito.biglietto.provincia IS 'Sigla di due lettere (Q-BIG-07); vuota = «non indicata» (Q-BIG-09)';
COMMENT ON COLUMN pulito.biglietto.trattato_come_minore IS 'Vero se la fascia è 0-17, `famiglia` o `non indicata`, salvo `titolare_adulto` del tipo (Q-BIG-03…05). Serve alla tutela dei minori (M2 - T14): a queste righe non si associano dati personali';

CREATE INDEX ix_biglietto_ordine ON pulito.biglietto (id_ordine);

CREATE TABLE pulito.ingresso (
    id_ingresso bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    fonte text NOT NULL,
    riga_grezza bigint NOT NULL,
    id_evento text,
    codice_biglietto text NOT NULL,
    codice_varco text NOT NULL,
    codice_padiglione text NOT NULL,
    istante timestamptz NOT NULL,
    giorno date NOT NULL,
    accettato boolean NOT NULL,
    tipo_passaggio text NOT NULL,
    persone_contate smallint NOT NULL,
    origine text NOT NULL DEFAULT 'reale',
    CONSTRAINT pk_ingresso PRIMARY KEY (id_ingresso),
    CONSTRAINT uq_ingresso_fonte_riga UNIQUE (fonte, riga_grezza),
    CONSTRAINT uq_ingresso_id_evento UNIQUE (id_evento),
    CONSTRAINT fk_ingresso_biglietto FOREIGN KEY (codice_biglietto) REFERENCES pulito.biglietto (id_biglietto),
    CONSTRAINT fk_ingresso_varco FOREIGN KEY (codice_varco, codice_padiglione) REFERENCES pulito.varco (codice, codice_padiglione),
    CONSTRAINT ck_ingresso_fonte CHECK (fonte IN ('tornelli_2024', 'tornelli_2025', 'api')),
    CONSTRAINT ck_ingresso_riga CHECK (riga_grezza >= 1),
    CONSTRAINT ck_ingresso_id_evento CHECK ((fonte = 'api') = (id_evento IS NOT NULL)),
    CONSTRAINT ck_ingresso_giorno CHECK (giorno = (istante AT TIME ZONE 'Europe/Rome')::date),
    CONSTRAINT ck_ingresso_passaggio CHECK (tipo_passaggio IN ('ingresso', 'rientro', 'doppia_lettura', 'componente_gruppo', 'rifiutato')),
    CONSTRAINT ck_ingresso_rifiutato CHECK ((tipo_passaggio = 'rifiutato') = (NOT accettato)),
    CONSTRAINT ck_ingresso_persone CHECK ((tipo_passaggio = 'ingresso') = (persone_contate > 0)),
    CONSTRAINT ck_ingresso_origine CHECK (origine IN ('reale', 'simulatore'))
);
COMMENT ON TABLE pulito.ingresso IS 'Una riga per ogni lettura ai varchi, nel formato unico, sia dai due file sia dall''API. Le letture rifiutate restano qui con `accettato` falso: sono tentativi respinti, non ingressi (Q-TOR-05). Le letture con un codice che non è in biglietteria vanno in quarantena (Q-TOR-06).';
COMMENT ON COLUMN pulito.ingresso.id_ingresso IS 'Numero progressivo della lettura';
COMMENT ON COLUMN pulito.ingresso.fonte IS '`tornelli_2024`, `tornelli_2025` o `api`';
COMMENT ON COLUMN pulito.ingresso.riga_grezza IS 'Riga del grezzo da cui viene: `numero_riga` per i file, `id_ricezione` per l''API';
COMMENT ON COLUMN pulito.ingresso.id_evento IS 'Identificatore della lettura dell''API: una lettura mandata due volte non si conta due volte. Vuoto per i file';
COMMENT ON COLUMN pulito.ingresso.codice_biglietto IS 'Biglietto letto';
COMMENT ON COLUMN pulito.ingresso.codice_varco IS 'Varco nel formato unico (Q-TOR-02)';
COMMENT ON COLUMN pulito.ingresso.codice_padiglione IS 'Padiglione del varco: la chiave esterna sulla coppia con `codice_varco` obbliga a ripetere quello di `pulito.varco`';
COMMENT ON COLUMN pulito.ingresso.istante IS 'Istante della lettura. 2024: `data` + `ora` in ora italiana; 2025: UTC convertito (Q-TOR-01, Q-TOR-04)';
COMMENT ON COLUMN pulito.ingresso.giorno IS 'Giorno della lettura in ora italiana: serve a «prima lettura del giorno» e alle presenze giornaliere';
COMMENT ON COLUMN pulito.ingresso.accettato IS 'Vero se il varco ha fatto passare (Q-TOR-03)';
COMMENT ON COLUMN pulito.ingresso.tipo_passaggio IS '`ingresso` (prima lettura accettata del giorno), `rientro` (Q-TOR-10), `doppia_lettura` (stesso codice e varco entro 10 s, Q-TOR-09), `componente_gruppo` (letture successive di un Family, Q-TOR-11), `rifiutato` (Q-TOR-05)';
COMMENT ON COLUMN pulito.ingresso.persone_contate IS 'Persone che la lettura porta nelle presenze: `persone` del biglietto per l''`ingresso` (Family = 4), 0 per tutti gli altri tipi di passaggio';
COMMENT ON COLUMN pulito.ingresso.origine IS '`reale` o `simulatore`, predefinita `reale`. Le doppie letture si cercano solo dentro la stessa origine';

CREATE INDEX ix_ingresso_biglietto ON pulito.ingresso (codice_biglietto);
CREATE INDEX ix_ingresso_giorno_padiglione ON pulito.ingresso (giorno, codice_padiglione);

CREATE TABLE pulito.visita_oraria (
    codice_stand text NOT NULL,
    data date NOT NULL,
    ora time NOT NULL,
    origine text NOT NULL DEFAULT 'reale',
    edizione smallint NOT NULL,
    scansioni integer NOT NULL,
    numero_riga integer NOT NULL,
    CONSTRAINT pk_visita_oraria PRIMARY KEY (codice_stand, data, ora, origine),
    CONSTRAINT uq_visita_oraria_riga UNIQUE (numero_riga),
    CONSTRAINT fk_visita_oraria_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT ck_visita_oraria_scansioni CHECK (scansioni >= 0),
    CONSTRAINT ck_visita_oraria_ora CHECK (extract(minute FROM ora) = 0 AND extract(second FROM ora) = 0),
    CONSTRAINT ck_visita_oraria_origine CHECK (origine IN ('reale', 'simulatore')),
    CONSTRAINT ck_visita_oraria_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE pulito.visita_oraria IS 'I conteggi orari del 2025: una riga per stand, giorno e ora. Lo 0 è un valore vero (Q-VIS-05); un''ora senza riga è «nessun dato» (Q-VIS-04).';
COMMENT ON COLUMN pulito.visita_oraria.codice_stand IS 'Stand';
COMMENT ON COLUMN pulito.visita_oraria.data IS 'Giorno';
COMMENT ON COLUMN pulito.visita_oraria.ora IS 'Inizio dell''ora (09:00…18:00)';
COMMENT ON COLUMN pulito.visita_oraria.origine IS '`reale` o `simulatore`, predefinita `reale` (nel 2025 sempre `reale`)';
COMMENT ON COLUMN pulito.visita_oraria.edizione IS 'Edizione';
COMMENT ON COLUMN pulito.visita_oraria.scansioni IS 'Scansioni nell''ora, ≥ 0';
COMMENT ON COLUMN pulito.visita_oraria.numero_riga IS 'Riga del grezzo da cui viene';

CREATE TABLE pulito.visita (
    id_visita bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    id_ricezione bigint NOT NULL,
    codice_stand text NOT NULL,
    edizione smallint NOT NULL,
    istante timestamptz NOT NULL,
    giorno date NOT NULL,
    codice_biglietto text,
    scansionato_da text NOT NULL,
    origine text NOT NULL DEFAULT 'reale',
    CONSTRAINT pk_visita PRIMARY KEY (id_visita),
    CONSTRAINT uq_visita_ricezione UNIQUE (id_ricezione),
    CONSTRAINT uq_visita_biglietto_stand_giorno UNIQUE (codice_biglietto, codice_stand, giorno),
    CONSTRAINT fk_visita_ricezione FOREIGN KEY (id_ricezione) REFERENCES grezzo.visite_api (id_ricezione),
    CONSTRAINT fk_visita_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT fk_visita_biglietto FOREIGN KEY (codice_biglietto) REFERENCES pulito.biglietto (id_biglietto),
    CONSTRAINT ck_visita_giorno CHECK (giorno = (istante AT TIME ZONE 'Europe/Rome')::date),
    CONSTRAINT ck_visita_scansionato_da CHECK (scansionato_da IN ('visitatore', 'stand')),
    CONSTRAINT ck_visita_origine CHECK (origine IN ('reale', 'simulatore')),
    CONSTRAINT ck_visita_simulata_anonima CHECK (origine <> 'simulatore' OR codice_biglietto IS NULL)
);
COMMENT ON TABLE pulito.visita IS 'Una riga per scansione: le visite dal 2026 (pagina di scansione) e quelle del simulatore.';
COMMENT ON COLUMN pulito.visita.id_visita IS 'Numero progressivo della visita';
COMMENT ON COLUMN pulito.visita.id_ricezione IS 'Visita ricevuta da cui viene';
COMMENT ON COLUMN pulito.visita.codice_stand IS 'Stand visitato';
COMMENT ON COLUMN pulito.visita.edizione IS 'Edizione';
COMMENT ON COLUMN pulito.visita.istante IS 'Ora del server alla ricezione';
COMMENT ON COLUMN pulito.visita.giorno IS 'Giorno in ora italiana';
COMMENT ON COLUMN pulito.visita.codice_biglietto IS 'Biglietto del visitatore; vuoto nelle visite simulate, che sono anonime';
COMMENT ON COLUMN pulito.visita.scansionato_da IS '`visitatore` o `stand` (C9, C13)';
COMMENT ON COLUMN pulito.visita.origine IS '`reale` o `simulatore`, predefinita `reale`';

CREATE INDEX ix_visita_stand_giorno ON pulito.visita (codice_stand, giorno);

CREATE VIEW pulito.visite_per_ora AS
SELECT codice_stand,
       edizione,
       data,
       ora,
       scansioni AS visite,
       'ora'::text AS granularita,
       origine
  FROM pulito.visita_oraria
UNION ALL
SELECT codice_stand,
       edizione,
       giorno AS data,
       (date_trunc('hour', istante AT TIME ZONE 'Europe/Rome'))::time AS ora,
       count(*)::integer AS visite,
       'scansione'::text AS granularita,
       origine
  FROM pulito.visita
 GROUP BY codice_stand, edizione, giorno, date_trunc('hour', istante AT TIME ZONE 'Europe/Rome'), origine;
COMMENT ON VIEW pulito.visite_per_ora IS 'Le visite ora per ora: per il 2025 i conteggi orari come sono, dal 2026 le scansioni contate per stand, giorno e ora. `granularita` ricorda che i due insiemi non si confrontano senza una regola (Q-VIS-06). La usano il portale e le viste KPI.';
COMMENT ON COLUMN pulito.visite_per_ora.codice_stand IS 'Stand';
COMMENT ON COLUMN pulito.visite_per_ora.edizione IS 'Edizione';
COMMENT ON COLUMN pulito.visite_per_ora.data IS 'Giorno';
COMMENT ON COLUMN pulito.visite_per_ora.ora IS 'Inizio dell''ora';
COMMENT ON COLUMN pulito.visite_per_ora.visite IS 'Scansioni nell''ora';
COMMENT ON COLUMN pulito.visite_per_ora.granularita IS '`ora` (dato nato orario, 2025) oppure `scansione` (dato nato per scansione, dal 2026)';
COMMENT ON COLUMN pulito.visite_per_ora.origine IS '`reale` o `simulatore`';
