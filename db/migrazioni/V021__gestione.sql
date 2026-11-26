-- V021__gestione.sql
-- Quello che serve alla pagina «Gestione» (docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md),
-- approvata da Firas Yousfi il 26/11 anche se lo schema è congelato. Va applicata anche sul database di Azure.

-- ------------------------------------------------------------------ 1. Accesso

-- Amministratore e commerciale possono avere una password, per entrare in Gestione (cambia la decisione del 3/11).
-- Senza password usano solo l'app, con la chiave del connector, come prima.
ALTER TABLE accesso.utente DROP CONSTRAINT ck_utente_password_assente;
COMMENT ON TABLE accesso.utente IS 'Gli utenti dell''applicazione. Amministratore e commerciale entrano da Power Apps con la chiave condivisa e l''email, e se hanno una password anche dal web (pagina Gestione, dal 26/11); staff ed espositori entrano dal web con email e password. In questa tabella c''è solo l''impronta della password, mai la password.';
GRANT INSERT ON accesso.utente TO ruolo_api;
GRANT UPDATE (nome, codice_ruolo, id_espositore, attivo) ON accesso.utente TO ruolo_api;

-- ------------------------------------------------------------------ 2. IVA del singolo contratto e disdetta

ALTER TABLE commerciale.contratto
    ADD COLUMN aliquota_iva numeric(5,4),
    ADD COLUMN disdetto_il date,
    ADD COLUMN dovuto_disdetta_eur numeric(12,2),
    DROP CONSTRAINT ck_contratto_stato,
    DROP CONSTRAINT ck_contratto_firma,
    ADD CONSTRAINT ck_contratto_stato CHECK (stato IN ('bozza', 'in approvazione', 'da firmare', 'firmato', 'annullato', 'disdetto')),
    ADD CONSTRAINT ck_contratto_firma CHECK ((stato IN ('firmato', 'disdetto')) = (data_firma IS NOT NULL)),
    ADD CONSTRAINT ck_contratto_aliquota_iva CHECK (aliquota_iva BETWEEN 0 AND 1),
    ADD CONSTRAINT ck_contratto_disdetta CHECK ((stato = 'disdetto') = (disdetto_il IS NOT NULL)
                                                AND (stato = 'disdetto') = (dovuto_disdetta_eur IS NOT NULL)),
    ADD CONSTRAINT ck_contratto_dovuto_disdetta CHECK (dovuto_disdetta_eur >= 0);
COMMENT ON COLUMN commerciale.contratto.aliquota_iva IS 'Aliquota IVA di questo contratto, come frazione, decisa dall''amministrazione (aziende estere); vuota vuol dire quella dell''edizione. Contratti e pagamenti restano sull''imponibile';
COMMENT ON COLUMN commerciale.contratto.disdetto_il IS 'Data della disdetta di un contratto firmato (stato `disdetto`)';
COMMENT ON COLUMN commerciale.contratto.dovuto_disdetta_eur IS 'Quanto è dovuto dopo la disdetta: l''acconto fino a 90 giorni prima dell''apertura compresi, dopo l''intero imponibile. Si fissa al momento della disdetta';

-- Un contratto disdetto libera lo stand, come uno annullato.
DROP INDEX commerciale.uq_contratto_edizione_stand;
CREATE UNIQUE INDEX uq_contratto_edizione_stand ON commerciale.contratto (edizione, codice_stand)
    WHERE stato NOT IN ('annullato', 'disdetto');

CREATE OR REPLACE VIEW portale.visite_mio_stand WITH (security_barrier = true) AS
SELECT v.edizione,
       v.codice_stand,
       v.data,
       v.ora,
       v.scansioni,
       v.origine
FROM pulito.visita_oraria AS v
JOIN commerciale.contratto AS c
  ON c.edizione = v.edizione AND c.codice_stand = v.codice_stand AND c.stato NOT IN ('annullato', 'disdetto')
JOIN accesso.ruolo_database_espositore AS r
  ON r.id_espositore = c.id_espositore
WHERE r.nome_ruolo = current_user::text;

-- ------------------------------------------------------------------ 3. Listino caricato dall'ufficio commerciale

-- Il caricamento sostituisce il listino di un'edizione: serve anche cancellare. È l'unica tabella in cui l'API
-- cancella delle righe.
GRANT INSERT, UPDATE, DELETE ON commerciale.voce_listino TO ruolo_api;

-- ------------------------------------------------------------------ 4. Destinatari dei messaggi automatici

CREATE TABLE commerciale.destinatario (
    codice text NOT NULL,
    email text NOT NULL,
    CONSTRAINT pk_destinatario PRIMARY KEY (codice),
    CONSTRAINT ck_destinatario_codice CHECK (codice IN ('amministrazione', 'ufficio_commerciale', 'direttore_commerciale')),
    CONSTRAINT ck_destinatario_email CHECK (email ~ '^[^@[:space:]]+@[^@[:space:]]+$')
);
COMMENT ON TABLE commerciale.destinatario IS 'Chi riceve i messaggi automatici, in un posto solo (risposta del cliente del 26/11): si scrivono dalla pagina Gestione e i flussi li leggono da `GET /api/listino`. La tabella nasce vuota: nel repository non ci sono indirizzi. L''avviso del 90% non ha un indirizzo: è sullo schermo dello staff.';
COMMENT ON COLUMN commerciale.destinatario.codice IS '`amministrazione`, `ufficio_commerciale` o `direttore_commerciale`';
COMMENT ON COLUMN commerciale.destinatario.email IS 'Indirizzo del destinatario';
GRANT SELECT, INSERT, UPDATE, DELETE ON commerciale.destinatario TO ruolo_api;

-- ------------------------------------------------------------------ 5. Date dell'edizione

GRANT UPDATE (primo_giorno, ultimo_giorno, date_confermate, data_limite_vendite) ON pulito.edizione TO ruolo_api;
