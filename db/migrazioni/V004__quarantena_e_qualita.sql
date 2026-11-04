-- V004__quarantena_e_qualita.sql
-- Le regole di qualità (M1 - T4) e la coda delle anomalie. La chiave esterna verso `accesso.utente` si aggiunge in V006.

CREATE TABLE qualita.regola (
    codice text NOT NULL,
    fonte text NOT NULL,
    condizione text NOT NULL,
    trattamento text NOT NULL,
    motivo text,
    stato text NOT NULL,
    domanda text,
    attiva boolean NOT NULL DEFAULT true,
    CONSTRAINT pk_regola PRIMARY KEY (codice),
    CONSTRAINT ck_regola_codice CHECK (codice ~ '^Q-[A-Z]{3}-[0-9]{2}$'),
    CONSTRAINT ck_regola_trattamento CHECK (trattamento IN ('correggi', 'regola', 'regola_segnala', 'quarantena', 'esclusione')),
    CONSTRAINT ck_regola_motivo CHECK ((trattamento IN ('quarantena', 'esclusione')) = (motivo IS NOT NULL)),
    CONSTRAINT ck_regola_stato CHECK (stato IN ('ASSUNZIONE', 'IN ATTESA'))
);
COMMENT ON TABLE qualita.regola IS 'Una riga per regola di `docs/lavoro-svolto/M1/regole-di-qualita.md` (oggi 62, da `Q-BIG-01` a `Q-COM-18`). La completa e la verifica M2 - T10.';
COMMENT ON COLUMN qualita.regola.codice IS 'Codice della regola (`Q-VIS-01`)';
COMMENT ON COLUMN qualita.regola.fonte IS 'File e colonne a cui si applica';
COMMENT ON COLUMN qualita.regola.condizione IS 'Quando la regola scatta';
COMMENT ON COLUMN qualita.regola.trattamento IS '`correggi`, `regola`, `regola_segnala`, `quarantena`, `esclusione`';
COMMENT ON COLUMN qualita.regola.motivo IS 'Motivo scritto per l''ufficio, solo per `quarantena` ed `esclusione`';
COMMENT ON COLUMN qualita.regola.stato IS '`ASSUNZIONE` o `IN ATTESA`';
COMMENT ON COLUMN qualita.regola.domanda IS 'Domanda al cliente o al docente che la conferma (`C12`, `D7`)';
COMMENT ON COLUMN qualita.regola.attiva IS 'Falso se la regola viene tolta: la riga resta per lo storico';

CREATE TABLE quarantena.riga_quarantena (
    id bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
    fonte text NOT NULL,
    tabella_grezza text NOT NULL,
    riga_grezza bigint NOT NULL,
    parte text,
    contenuto_grezzo text NOT NULL,
    codice_regola text NOT NULL,
    motivo text NOT NULL,
    proposta text,
    stato text NOT NULL DEFAULT 'da_gestire',
    rilevata_il timestamptz NOT NULL DEFAULT now(),
    gestita_da integer,
    gestita_il timestamptz,
    nota text,
    CONSTRAINT pk_riga_quarantena PRIMARY KEY (id),
    CONSTRAINT uq_riga_quarantena_riga_parte_regola UNIQUE NULLS NOT DISTINCT (tabella_grezza, riga_grezza, parte, codice_regola),
    CONSTRAINT fk_riga_quarantena_regola FOREIGN KEY (codice_regola) REFERENCES qualita.regola (codice),
    CONSTRAINT ck_riga_quarantena_tabella CHECK (tabella_grezza ~ '^grezzo\.[a-z0-9_]+$'),
    CONSTRAINT ck_riga_quarantena_riga CHECK (riga_grezza >= 1),
    CONSTRAINT ck_riga_quarantena_parte CHECK (parte IN ('acconto', 'saldo', 'aggancio')),
    CONSTRAINT ck_riga_quarantena_stato CHECK (stato IN ('da_gestire', 'corretta', 'esclusa')),
    CONSTRAINT ck_riga_quarantena_gestione CHECK ((stato = 'da_gestire') = (gestita_il IS NULL) AND (stato <> 'da_gestire' OR gestita_da IS NULL))
);
COMMENT ON TABLE quarantena.riga_quarantena IS 'Una tabella unica per tutte le fonti: è la coda delle anomalie (`GET /api/anomalie`, M4 - T6). Le righe «escluse» sono righe di questa tabella con stato `esclusa` (decisione del 2/11, punto 7).';
COMMENT ON COLUMN quarantena.riga_quarantena.id IS 'Numero progressivo dell''anomalia (`id` di `GET /api/anomalie`)';
COMMENT ON COLUMN quarantena.riga_quarantena.fonte IS 'Fonte della riga (`visite_stand_2025`, `tornelli_2025`, `commerciale`, `api`…)';
COMMENT ON COLUMN quarantena.riga_quarantena.tabella_grezza IS 'Tabella del grezzo da cui viene (`grezzo.visite_stand_2025`)';
COMMENT ON COLUMN quarantena.riga_quarantena.riga_grezza IS '`numero_riga` o `id_ricezione` della riga nel grezzo';
COMMENT ON COLUMN quarantena.riga_quarantena.parte IS 'Quale parte della riga è in quarantena quando non è tutta la riga: `acconto`, `saldo` (Q-COM-10…12), `aggancio` (Q-COM-06). Vuota = tutta la riga';
COMMENT ON COLUMN quarantena.riga_quarantena.contenuto_grezzo IS 'La riga com''era nel file o nella chiamata (`P1-A02,2025-12-19,08:00,912`)';
COMMENT ON COLUMN quarantena.riga_quarantena.codice_regola IS 'Regola che l''ha mandata qui';
COMMENT ON COLUMN quarantena.riga_quarantena.motivo IS 'Motivo in italiano per l''ufficio';
COMMENT ON COLUMN quarantena.riga_quarantena.proposta IS 'Cosa propone il sistema («Escludere la riga.»)';
COMMENT ON COLUMN quarantena.riga_quarantena.stato IS '`da_gestire` (predefinito), `corretta`, `esclusa`';
COMMENT ON COLUMN quarantena.riga_quarantena.rilevata_il IS 'Quando la regola l''ha trovata';
COMMENT ON COLUMN quarantena.riga_quarantena.gestita_da IS 'Chi l''ha gestita; vuoto se `da_gestire`';
COMMENT ON COLUMN quarantena.riga_quarantena.gestita_il IS 'Quando è stata gestita; vuoto se `da_gestire`';
COMMENT ON COLUMN quarantena.riga_quarantena.nota IS 'Cosa ha fatto l''ufficio';

CREATE INDEX ix_riga_quarantena_stato ON quarantena.riga_quarantena (stato, rilevata_il);
