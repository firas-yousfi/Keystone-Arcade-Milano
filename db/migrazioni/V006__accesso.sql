-- V006__accesso.sql
-- Utenti e ruoli, con l'impronta della password per staff ed espositori (decisione del 3/11/2026). In fondo le due chiavi esterne che puntano a `accesso.utente` e non si potevano mettere prima.

CREATE TABLE accesso.ruolo (
    codice text NOT NULL,
    descrizione text NOT NULL,
    CONSTRAINT pk_ruolo PRIMARY KEY (codice),
    CONSTRAINT ck_ruolo_codice CHECK (codice ~ '^[a-z]+$')
);
COMMENT ON TABLE accesso.ruolo IS 'I ruoli dell''applicazione (M1 - T3, M1 - T5): `amministratore`, `commerciale`, `staff`, `espositore`. Il ruolo lo decide l''API da qui, mai l''app. Le righe non sono nelle migrazioni: le inserisce chi carica gli utenti.';
COMMENT ON COLUMN accesso.ruolo.codice IS '`amministratore`, `commerciale`, `staff`, `espositore`';
COMMENT ON COLUMN accesso.ruolo.descrizione IS 'Cosa fa il ruolo';

CREATE TABLE accesso.utente (
    id_utente integer GENERATED ALWAYS AS IDENTITY NOT NULL,
    email text NOT NULL,
    nome text NOT NULL,
    codice_ruolo text NOT NULL,
    id_espositore text,
    attivo boolean NOT NULL DEFAULT true,
    creato_il timestamptz NOT NULL DEFAULT now(),
    password_hash text,
    deve_cambiare_password boolean NOT NULL DEFAULT true,
    CONSTRAINT pk_utente PRIMARY KEY (id_utente),
    CONSTRAINT uq_utente_email UNIQUE (email),
    CONSTRAINT fk_utente_ruolo FOREIGN KEY (codice_ruolo) REFERENCES accesso.ruolo (codice),
    CONSTRAINT fk_utente_espositore FOREIGN KEY (id_espositore) REFERENCES commerciale.espositore (id_espositore),
    CONSTRAINT ck_utente_email CHECK (email = lower(email) AND email ~ '^[^@[:space:]]+@[^@[:space:]]+$'),
    CONSTRAINT ck_utente_nome CHECK (nome <> ''),
    CONSTRAINT ck_utente_espositore CHECK ((codice_ruolo = 'espositore') = (id_espositore IS NOT NULL)),
    CONSTRAINT ck_utente_password_vuota CHECK (password_hash <> ''),
    CONSTRAINT ck_utente_password_obbligatoria CHECK (codice_ruolo NOT IN ('staff', 'espositore') OR password_hash IS NOT NULL),
    CONSTRAINT ck_utente_password_assente CHECK (codice_ruolo NOT IN ('amministratore', 'commerciale') OR password_hash IS NULL)
);
COMMENT ON TABLE accesso.utente IS 'Gli utenti dell''applicazione. Amministratore e commerciale entrano da Power Apps con la chiave condivisa e l''email (nessuna password qui); staff ed espositori entrano dal web con email e password (decisione del 3/11/2026, `docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`): in questa tabella c''è solo l''impronta della password, mai la password.';
COMMENT ON COLUMN accesso.utente.id_utente IS 'Numero progressivo dell''utente';
COMMENT ON COLUMN accesso.utente.email IS 'Email dell''utente, in minuscolo: è quella dell''header `X-Utente-Email` con cui il connector dice chi è (M1 - T5), e quella del login web';
COMMENT ON COLUMN accesso.utente.nome IS 'Nome da mostrare';
COMMENT ON COLUMN accesso.utente.codice_ruolo IS 'Ruolo: lo decide l''API da qui, mai l''app';
COMMENT ON COLUMN accesso.utente.id_espositore IS 'Espositore dell''utente: obbligatorio se il ruolo è `espositore`, vuoto altrimenti. È ciò che fa vedere a ogni espositore solo il suo stand (M2 - T14)';
COMMENT ON COLUMN accesso.utente.attivo IS 'Falso per un utente disattivato';
COMMENT ON COLUMN accesso.utente.creato_il IS 'Quando è stato creato';
COMMENT ON COLUMN accesso.utente.password_hash IS 'Impronta della password (bcrypt, con il codificatore di Spring Security): mai la password in chiaro. Obbligatoria per `staff` ed `espositore`, vuota per `amministratore` e `commerciale`';
COMMENT ON COLUMN accesso.utente.deve_cambiare_password IS 'Vero alla creazione: la password temporanea va cambiata al primo accesso';

ALTER TABLE quarantena.riga_quarantena ADD CONSTRAINT fk_riga_quarantena_gestita_da FOREIGN KEY (gestita_da) REFERENCES accesso.utente (id_utente);
ALTER TABLE commerciale.contratto ADD CONSTRAINT fk_contratto_chiusore FOREIGN KEY (chiusore) REFERENCES accesso.utente (id_utente);
