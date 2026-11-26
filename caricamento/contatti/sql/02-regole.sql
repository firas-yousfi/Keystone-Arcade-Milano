-- 02-regole.sql
-- Le regole Q-CON-02 … Q-CON-04 (e Q-CON-05, risposta del cliente del 26/11) come nella nota del 16/11 in docs/lavoro-svolto/M1/regole-di-qualita.md (testo in
-- qualita.regola dalla V012). Q-CON-01 («file storico») non vale più: non scrive niente. Ogni blocco scrive in
-- `t_esito` una riga per ogni riga del file a cui la regola si applica («vista»):
--   corretta       = la regola ha scritto una decisione nel pulito (Q-CON-04: `primo_contatto_in_fiera` = no);
--   in_quarantena  = la regola manda la riga in quarantena, con il motivo di `qualita.regola` e il dettaglio.
-- Una riga conta in ogni regola che la riguarda; nel bilancio grezzo = pulito + quarantena conta una volta sola.
-- Nei motivi niente e-mail e niente dati della persona: solo il codice del contatto e lo stand.

-- Q-CON-02 · nessun consenso al marketing (quarantena).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-CON-02', false, true,
       r.motivo || ' — contatto «' || x.id_contatto || '», stand «' || x.codice_stand || '»'
  FROM t_riga x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-CON-02' AND x.consenso_marketing <> 'SI';

-- Q-CON-03 · fascia 14–17 (quarantena).
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-CON-03', false, true,
       r.motivo || ' — contatto «' || x.id_contatto || '», stand «' || x.codice_stand || '»'
  FROM t_riga x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-CON-03' AND x.fascia_eta = '14-17';

-- Q-CON-05 · lo stesso indirizzo già contato per questo espositore (quarantena): ogni indirizzo vale una volta per
-- espositore (risposta del cliente del 26/11). Prima di Q-CON-04, che deve sapere chi è in quarantena.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-CON-05', false, true,
       r.motivo || ' — contatto «' || x.id_contatto || '», stand «' || x.codice_stand || '»'
  FROM t_riga x CROSS JOIN qualita.regola r
 WHERE r.codice = 'Q-CON-05' AND x.doppione;

-- Q-CON-04 · la stessa e-mail in più righe del file (regola): ogni riga resta un contatto. Corretta quando la riga
-- resta nel pulito con `primo_contatto_in_fiera` = no.
INSERT INTO t_esito
SELECT x.numero_riga, 'Q-CON-04',
       NOT x.primo AND NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena),
       false, NULL
  FROM t_riga x
 WHERE x.email_ripetuta;

-- Le righe che vanno nel pulito.
CREATE TEMP TABLE t_pulita ON COMMIT DROP AS
SELECT x.* FROM t_riga x
 WHERE NOT EXISTS (SELECT 1 FROM t_esito e WHERE e.numero_riga = x.numero_riga AND e.in_quarantena);
