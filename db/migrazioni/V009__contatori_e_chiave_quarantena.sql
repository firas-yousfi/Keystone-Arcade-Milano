-- V009__contatori_e_chiave_quarantena.sql
-- Aggiunta allo schema v1 (M2 - T6, 8/11/2026), con il sì di Firas del 8/11/2026
-- (docs/decisioni/2026-11-08-contatori-e-chiave-di-quarantena.md). V001–V008 non si riscrivono.
--
-- Due cose, trovate scrivendo l'adattatore della biglietteria:
-- 1. La task chiede per ogni regola un contatore (righe viste, corrette, in quarantena) «nelle tabelle di
--    qualità», e M2 - T16 lo somma nel rapporto: nello schema v1 non c'era dove scriverlo.
-- 2. `grezzo.biglietteria` tiene due file (2024 e 2025) con gli stessi numeri di riga. La chiave unica della
--    quarantena non distingueva i file: la riga 5 del 2024 e la riga 5 del 2025, in quarantena per la stessa
--    regola, si sarebbero scontrate. Ora la chiave comprende `fonte`, che porta l'anno (`biglietteria_2024`).

-- 1. I contatori per fonte e per regola.
CREATE TABLE qualita.conteggio_regola (
    fonte text NOT NULL,
    codice_regola text NOT NULL,
    righe_viste integer NOT NULL,
    righe_corrette integer NOT NULL,
    righe_in_quarantena integer NOT NULL,
    calcolato_il timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_conteggio_regola PRIMARY KEY (fonte, codice_regola),
    CONSTRAINT fk_conteggio_regola_regola FOREIGN KEY (codice_regola) REFERENCES qualita.regola (codice),
    CONSTRAINT ck_conteggio_regola_fonte CHECK (fonte <> ''),
    CONSTRAINT ck_conteggio_regola_valori CHECK (
        righe_viste >= 0 AND righe_corrette >= 0 AND righe_in_quarantena >= 0
        AND righe_corrette + righe_in_quarantena <= righe_viste)
);
COMMENT ON TABLE qualita.conteggio_regola IS 'Per ogni fonte e per ogni regola, quante righe l''adattatore ha visto, corretto e mandato in quarantena nell''ultimo caricamento. L''adattatore ricalcola le sue righe a ogni lancio (cancella e riscrive quelle della sua fonte). La somma per il rapporto «anomalie trovate e gestite» è la vista di M2 - T16.';
COMMENT ON COLUMN qualita.conteggio_regola.fonte IS 'Il file di origine senza estensione, con l''anno: `biglietteria_2024`, `biglietteria_2025`. Lo stesso valore di `quarantena.riga_quarantena.fonte`';
COMMENT ON COLUMN qualita.conteggio_regola.codice_regola IS 'Regola (`Q-BIG-07`)';
COMMENT ON COLUMN qualita.conteggio_regola.righe_viste IS 'Righe del file per cui la condizione della regola è vera (la colonna «Righe osservate» di M1 - T4). Una riga conta in ogni regola che la riguarda';
COMMENT ON COLUMN qualita.conteggio_regola.righe_corrette IS 'Tra le righe viste, quelle in cui la regola ha cambiato un valore o ha scritto una decisione nel pulito (tipo ricondotto al nome 2025, prezzo in numero, fascia «non indicata», provincia in sigla…). Zero per le regole che confermano soltanto un valore (per esempio il prezzo già netto di EARLY10)';
COMMENT ON COLUMN qualita.conteggio_regola.righe_in_quarantena IS 'Tra le righe viste, quelle mandate in quarantena da questa regola. Una riga in quarantena per più regole conta in ognuna, ma una volta sola nelle righe che mancano dal pulito';
COMMENT ON COLUMN qualita.conteggio_regola.calcolato_il IS 'Quando l''adattatore ha scritto il contatore';

-- L'API legge anche i contatori, come legge ogni altra tabella (V007 ha dato la SELECT solo alle tabelle
-- già esistenti).
GRANT SELECT ON qualita.conteggio_regola TO ruolo_api;

-- 2. La chiave unica della quarantena comprende la fonte.
ALTER TABLE quarantena.riga_quarantena DROP CONSTRAINT uq_riga_quarantena_riga_parte_regola;
ALTER TABLE quarantena.riga_quarantena ADD CONSTRAINT uq_riga_quarantena_fonte_riga_parte_regola
    UNIQUE NULLS NOT DISTINCT (fonte, tabella_grezza, riga_grezza, parte, codice_regola);
COMMENT ON COLUMN quarantena.riga_quarantena.fonte IS 'Fonte della riga: il file senza estensione, con l''anno quando i file sono più d''uno (`biglietteria_2024`, `tornelli_2025`, `visite_stand_2025`; `commerciale`, `api`…). Insieme a `tabella_grezza`, `riga_grezza`, `parte` e `codice_regola` identifica l''anomalia';
COMMENT ON COLUMN quarantena.riga_quarantena.riga_grezza IS '`numero_riga` della riga nel file, o `id_ricezione` per le chiamate. In una tabella del grezzo che tiene più file (`grezzo.biglietteria`) il numero ricomincia da 1 in ogni file: il file lo dice `fonte`';
