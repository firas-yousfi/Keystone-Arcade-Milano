-- V012__contatti_2025_e_stand_senza_dati.sql
-- Aggiunta allo schema v1 (M2 - T12). Dopo il congelamento lo schema cambia solo con una migrazione nuova e il sì di
-- Firas (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V011 non si riscrivono.
--
-- Il numero: la decisione del 16/11 (docs/decisioni/2026-11-16-contatti-2025.md) e la task la chiamano `V011`, ma
-- `V011` esiste già (viste KPI di M2 - T11, unita il 18/11). Il contenuto è quello approvato, con il numero dopo.
--
-- Tre cose:
-- 1. I contatti 2025, scelta B del 16/11, approvata da Firas: `grezzo.contatti_2025` (il file senza la colonna
--    `email`) e `pulito.contatto` (i contatti utilizzabili, con `primo_contatto_in_fiera`). L'e-mail non entra mai
--    nel database: lo script dei contatti la legge solo in memoria. `grezzo.contatti_stand_2025` di V002 non si usa.
-- 2. Il testo di Q-CON-01…04 in `qualita.regola` (scritto in V010) diventa quello della nota del 16/11 in
--    docs/lavoro-svolto/M1/regole-di-qualita.md: Q-CON-01 non vale più, Q-CON-02 e Q-CON-03 vanno in quarantena.
-- 3. La vista `kpi.stand_senza_dati`: gli stand venduti senza nessuna visita registrata, «nessun dato», mai zero
--    (Q-VIS-03). La chiede la task M2 - T12; **questa parte aspetta il sì di Firas**, che il 16/11 ha approvato solo
--    le due tabelle dei contatti e il testo delle regole.

-- 1. I contatti 2025.
CREATE TABLE grezzo.contatti_2025 (
    file_origine text NOT NULL,
    numero_riga integer NOT NULL,
    caricato_il timestamptz NOT NULL DEFAULT now(),
    id_contatto text NOT NULL,
    codice_stand text NOT NULL,
    id_espositore text NOT NULL,
    istante text NOT NULL,
    fascia_eta text NOT NULL,
    provincia text NOT NULL,
    consenso_marketing text NOT NULL,
    interesse text NOT NULL,
    CONSTRAINT pk_contatti_2025 PRIMARY KEY (file_origine, numero_riga),
    CONSTRAINT ck_contatti_2025_file CHECK (file_origine <> ''),
    CONSTRAINT ck_contatti_2025_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE grezzo.contatti_2025 IS 'Contatti raccolti agli stand nel 2025 (`contatti_stand_2025.csv`), senza la colonna `email`: l''e-mail non entra mai nel database (scelta B del 16/11, docs/decisioni/2026-11-16-contatti-2025.md). La copia fedele intera è il file in `dati/originali/`.';
COMMENT ON COLUMN grezzo.contatti_2025.file_origine IS 'File da cui arriva la riga';
COMMENT ON COLUMN grezzo.contatti_2025.numero_riga IS 'Riga nel file, 1 = prima riga di dati dopo l''intestazione';
COMMENT ON COLUMN grezzo.contatti_2025.caricato_il IS 'Istante del caricamento';
COMMENT ON COLUMN grezzo.contatti_2025.id_contatto IS 'Codice del contatto';
COMMENT ON COLUMN grezzo.contatti_2025.codice_stand IS 'Stand che ha raccolto il contatto';
COMMENT ON COLUMN grezzo.contatti_2025.id_espositore IS 'Espositore dello stand';
COMMENT ON COLUMN grezzo.contatti_2025.istante IS 'Colonna `timestamp` del file, `aaaa-mm-gg hh:mm` in ora italiana, come nel file';
COMMENT ON COLUMN grezzo.contatti_2025.fascia_eta IS 'Fascia d''età del visitatore';
COMMENT ON COLUMN grezzo.contatti_2025.provincia IS 'Provincia del visitatore';
COMMENT ON COLUMN grezzo.contatti_2025.consenso_marketing IS '`SI` oppure vuoto';
COMMENT ON COLUMN grezzo.contatti_2025.interesse IS 'Interesse dichiarato';

CREATE TABLE pulito.contatto (
    id_contatto text NOT NULL,
    edizione smallint NOT NULL,
    codice_stand text NOT NULL,
    id_espositore text NOT NULL,
    istante timestamptz NOT NULL,
    fascia_eta text NOT NULL,
    provincia text NOT NULL,
    interesse text NOT NULL,
    primo_contatto_in_fiera boolean NOT NULL,
    numero_riga integer NOT NULL,
    CONSTRAINT pk_contatto PRIMARY KEY (id_contatto),
    CONSTRAINT uq_contatto_riga UNIQUE (edizione, numero_riga),
    CONSTRAINT fk_contatto_edizione FOREIGN KEY (edizione) REFERENCES pulito.edizione (anno),
    CONSTRAINT fk_contatto_stand FOREIGN KEY (codice_stand) REFERENCES commerciale.stand (codice_stand),
    CONSTRAINT fk_contatto_espositore FOREIGN KEY (id_espositore) REFERENCES commerciale.espositore (id_espositore),
    CONSTRAINT ck_contatto_fascia CHECK (fascia_eta <> '' AND fascia_eta <> '14-17'),
    CONSTRAINT ck_contatto_riga CHECK (numero_riga >= 1)
);
COMMENT ON TABLE pulito.contatto IS 'I contatti utilizzabili raccolti agli stand: consenso `SI` e fascia diversa da 14–17 (Q-CON-02, Q-CON-03; le altre righe sono in quarantena). Senza e-mail e senza impronta dell''e-mail. Il costo per contatto per stand conta tutte le righe; le persone diverse in fiera sono le righe con `primo_contatto_in_fiera`.';
COMMENT ON COLUMN pulito.contatto.id_contatto IS 'Codice del contatto';
COMMENT ON COLUMN pulito.contatto.edizione IS 'Edizione (dal nome del file)';
COMMENT ON COLUMN pulito.contatto.codice_stand IS 'Stand che ha raccolto il contatto';
COMMENT ON COLUMN pulito.contatto.id_espositore IS 'Espositore dello stand';
COMMENT ON COLUMN pulito.contatto.istante IS 'Istante del contatto (il file lo dà in ora italiana, al minuto)';
COMMENT ON COLUMN pulito.contatto.fascia_eta IS 'Fascia d''età; mai 14–17 (ck_contatto_fascia)';
COMMENT ON COLUMN pulito.contatto.provincia IS 'Provincia del visitatore';
COMMENT ON COLUMN pulito.contatto.interesse IS 'Interesse dichiarato';
COMMENT ON COLUMN pulito.contatto.primo_contatto_in_fiera IS 'Sì sul primo contatto in ordine di tempo di ogni persona (stessa e-mail senza differenze di maiuscole; a parità di minuto, la riga prima nel file), no sugli altri (Q-CON-04). L''e-mail serve solo durante il caricamento, in memoria';
COMMENT ON COLUMN pulito.contatto.numero_riga IS 'Riga del grezzo da cui viene';

-- L'API legge anche le tabelle nuove, come ogni altra tabella (V007 ha dato la SELECT solo a quelle già esistenti).
GRANT SELECT ON grezzo.contatti_2025, pulito.contatto TO ruolo_api;

-- 2. Q-CON-01…04 come nella nota del 16/11.
UPDATE qualita.regola SET
    condizione = 'ogni riga del file — Non vale più dal 16/11: il file si carica senza e-mail (M2 - T12, docs/decisioni/2026-11-16-contatti-2025.md)',
    attiva = false
 WHERE codice = 'Q-CON-01';
UPDATE qualita.regola SET
    condizione = '`consenso_marketing` = `''''` (i valori sono solo `SI` e vuoto) — Trattamento: il contatto non si usa e va in quarantena, senza e-mail',
    trattamento = 'quarantena',
    motivo = 'Nessun consenso: il contatto non si usa',
    stato = 'ASSUNZIONE', domanda = NULL
 WHERE codice = 'Q-CON-02';
UPDATE qualita.regola SET
    condizione = '`fascia_eta` = `14-17` — Trattamento: il contatto di un minore non si usa e va in quarantena, senza e-mail; l''e-mail resta solo nel file del cliente',
    trattamento = 'quarantena',
    motivo = 'Fascia 14–17: il contatto di un minore non si usa',
    stato = 'ASSUNZIONE', domanda = 'D7'
 WHERE codice = 'Q-CON-03';
UPDATE qualita.regola SET
    condizione = 'stessa `email` (senza differenze di maiuscole) in più righe — Trattamento: è la stessa persona con più contatti. Ogni riga resta un contatto; il primo in ordine di tempo ha `primo_contatto_in_fiera` = sì, gli altri no — Non va in quarantena: non sono righe doppie (`id_contatto` è sempre diverso)'
 WHERE codice = 'Q-CON-04';

-- 3. Gli stand venduti senza nessuna visita registrata, solo nelle edizioni che hanno visite: nel 2024 gli scanner
--    non c'erano (il 2025 è il primo anno, risposta del cliente del 5/11) e un'edizione non ancora cominciata non ha
--    dati per nessuno; lì «nessun dato» non direbbe niente del singolo stand.
CREATE VIEW kpi.stand_senza_dati AS
SELECT c.edizione,
       c.codice_stand,
       s.codice_padiglione AS padiglione,
       p.nome AS nome_padiglione,
       c.id_contratto,
       c.id_espositore,
       'nessun dato'::text AS visite
  FROM commerciale.contratto AS c
  JOIN commerciale.stand AS s ON s.codice_stand = c.codice_stand
  JOIN pulito.padiglione AS p ON p.codice = s.codice_padiglione
 WHERE c.stato = 'firmato'
   AND EXISTS (SELECT 1 FROM pulito.visite_per_ora AS v WHERE v.edizione = c.edizione AND v.origine = 'reale')
   AND NOT EXISTS (SELECT 1 FROM pulito.visite_per_ora AS v
                    WHERE v.codice_stand = c.codice_stand AND v.edizione = c.edizione AND v.origine = 'reale');
COMMENT ON VIEW kpi.stand_senza_dati IS 'Stand venduti (contratto firmato) senza nessuna visita reale registrata nell''edizione: «nessun dato», mai 0 visite (Q-VIS-03; risposta del cliente del 5/11: nel 2025 non tutti gli espositori hanno usato lo scanner). Solo le edizioni con almeno una visita reale: il 2024 non aveva scanner. Legge il pulito: una riga in quarantena non conta come dato. Le visite del simulatore non contano. M2 - T12.';
