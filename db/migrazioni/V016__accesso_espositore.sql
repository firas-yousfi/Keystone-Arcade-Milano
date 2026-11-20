-- V016__accesso_espositore.sql
-- Aggiunta allo schema v1 (M2 - T14). Richiede il sì di Firas: dopo il congelamento lo schema cambia solo con una
-- migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V015 non si riscrivono.
--
-- Ogni espositore vede solo le visite del suo stand, e il database lo fa rispettare anche se l'API sbaglia.
-- Il meccanismo è una vista filtrata, non la sicurezza a livello di riga: il perché è in
-- docs/lavoro-svolto/M2/accesso-espositore-e-minori.md. In breve:
--   * l'espositore entra nel database con un suo ruolo (membro di `ruolo_espositore`) e non ha il permesso di leggere
--     nessuna tabella: solo la vista `portale.visite_mio_stand`;
--   * la vista riconosce l'espositore dal ruolo con cui è collegato (`current_user`), che non si può cambiare con una
--     variabile di sessione, e lo cerca in `accesso.ruolo_database_espositore`, che l'espositore non legge.
-- Nessuna vista esposta ha e-mail, nomi o fasce d'età di singole persone (le visite sono conteggi per stand e ora).

-- 1. Lo schema dell'espositore, a parte da `kpi`: i privilegi di default di V007 danno a Power BI e all'API la lettura
--    di tutto ciò che nasce in `kpi`, e qui non deve succedere.
CREATE SCHEMA portale;
COMMENT ON SCHEMA portale IS 'Le viste che leggono gli espositori (M2 - T14): solo i dati del proprio stand. Nessun privilegio di default: ogni oggetto si concede a mano.';

-- 2. Il ruolo di gruppo: senza accesso, può solo leggere la vista qui sotto. Ogni espositore ha un ruolo suo, membro di questo.
SELECT 'CREATE ROLE ruolo_espositore NOLOGIN'
 WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'ruolo_espositore') \gexec
COMMENT ON ROLE ruolo_espositore IS 'Gruppo dei ruoli degli espositori (M2 - T14): legge solo `portale.visite_mio_stand`. Un ruolo per espositore (`espositore_esp011`), membro di questo e scritto in accesso.ruolo_database_espositore.';

-- 3. Quale ruolo del database è di quale espositore.
CREATE TABLE accesso.ruolo_database_espositore (
    nome_ruolo text NOT NULL,
    id_espositore text NOT NULL,
    CONSTRAINT pk_ruolo_database_espositore PRIMARY KEY (nome_ruolo),
    CONSTRAINT uq_ruolo_database_espositore_espositore UNIQUE (id_espositore),
    CONSTRAINT fk_ruolo_database_espositore_espositore FOREIGN KEY (id_espositore) REFERENCES commerciale.espositore (id_espositore),
    CONSTRAINT ck_ruolo_database_espositore_nome CHECK (nome_ruolo ~ '^espositore_[a-z0-9_]+$')
);
COMMENT ON TABLE accesso.ruolo_database_espositore IS 'Il ruolo del database di ogni espositore (M2 - T14). La vista `portale.visite_mio_stand` cerca qui il ruolo con cui è collegato chi la legge. Non è `accesso.utente`: quella tabella è per il login del portale, questa per i permessi nel database. Le righe non sono nelle migrazioni: le inserisce chi crea il ruolo. Gli espositori non la leggono.';
COMMENT ON COLUMN accesso.ruolo_database_espositore.nome_ruolo IS 'Nome del ruolo del database, formato `espositore_esp011` (minuscolo, `espositore_` e il codice dell''espositore)';
COMMENT ON COLUMN accesso.ruolo_database_espositore.id_espositore IS 'L''espositore a cui il ruolo dà accesso. Un ruolo per espositore';

-- 4. Le visite del proprio stand: i conteggi orari (anonimi) degli stand che l'espositore ha nei contratti non annullati.
--    `security_barrier`: senza, il pianificatore può far girare prima del filtro una funzione scritta da chi interroga
--    (anche una funzione temporanea) e quella funzione vedrebbe le righe degli altri espositori. Documentazione ufficiale di
--    PostgreSQL, «Rules and Privileges» (https://www.postgresql.org/docs/current/rules-privileges.html).
CREATE VIEW portale.visite_mio_stand WITH (security_barrier = true) AS
SELECT v.edizione,
       v.codice_stand,
       v.data,
       v.ora,
       v.scansioni,
       v.origine
FROM pulito.visita_oraria AS v
JOIN commerciale.contratto AS c
  ON c.edizione = v.edizione AND c.codice_stand = v.codice_stand AND c.stato <> 'annullato'
JOIN accesso.ruolo_database_espositore AS r
  ON r.id_espositore = c.id_espositore
WHERE r.nome_ruolo = current_user::text;
COMMENT ON VIEW portale.visite_mio_stand IS 'Le visite del proprio stand per ora (M2 - T14; matrice di M1 - T3, riga 11): per l''espositore collegato con il suo ruolo (`current_user` in accesso.ruolo_database_espositore) le righe di `pulito.visita_oraria` degli stand dei suoi contratti non annullati; per chiunque altro zero righe. Solo conteggi anonimi per stand e ora: nessun dato di singole persone. `origine` distingue le visite reali da quelle del simulatore.';
COMMENT ON COLUMN portale.visite_mio_stand.edizione IS 'Edizione';
COMMENT ON COLUMN portale.visite_mio_stand.codice_stand IS 'Lo stand dell''espositore';
COMMENT ON COLUMN portale.visite_mio_stand.data IS 'Giorno';
COMMENT ON COLUMN portale.visite_mio_stand.ora IS 'Ora piena, locale (la fascia comincia a quest''ora)';
COMMENT ON COLUMN portale.visite_mio_stand.scansioni IS 'Visite in quella fascia oraria';
COMMENT ON COLUMN portale.visite_mio_stand.origine IS '`reale` o `simulatore`';

-- 5. I permessi: solo lo schema e la vista. Nessuna tabella.
GRANT USAGE ON SCHEMA portale TO ruolo_espositore;
GRANT SELECT ON portale.visite_mio_stand TO ruolo_espositore;
