-- V007__ruoli_database.sql
-- I due ruoli del database (M2 - T3, passo 5): uno di sola lettura per l'analisi e uno per l'API.
-- Le password non stanno nel repository: arrivano dall'ambiente (db/.env) con \getenv.
-- I ruoli esistono per tutto il server e non per un database solo: se ci sono già, si
-- cambia solo la password, così si può buttare giù il database e rifarlo da zero.
-- Gli attributi `NOSUPERUSER NOCREATEDB NOCREATEROLE` non si scrivono: un ruolo nuovo li ha già spenti e su Azure
-- Database for PostgreSQL l'amministratore non è superutente, quindi `NOSUPERUSER` è rifiutato («permission denied
-- to alter role»). Così lo stesso file vale in Docker e su Azure (docs/decisioni/2026-11-18-database-azure-e-v007.md).

\getenv password_analisi DB_PASSWORD_ANALISI
\getenv password_api DB_PASSWORD_API

SELECT 'CREATE ROLE ruolo_analisi LOGIN'
 WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'ruolo_analisi') \gexec
SELECT 'CREATE ROLE ruolo_api LOGIN'
 WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'ruolo_api') \gexec

ALTER ROLE ruolo_analisi WITH LOGIN PASSWORD :'password_analisi';
ALTER ROLE ruolo_api WITH LOGIN PASSWORD :'password_api';
COMMENT ON ROLE ruolo_analisi IS 'Power BI e analisi: legge solo lo schema kpi.';
COMMENT ON ROLE ruolo_api IS 'L''API Spring Boot: legge tutto, scrive solo dove serve alle operazioni di M1 - T5.';

SELECT format('GRANT CONNECT ON DATABASE %I TO ruolo_analisi, ruolo_api', current_database()) \gexec

-- Analisi: SELECT solo sullo schema kpi, anche per le viste che arriveranno.
GRANT USAGE ON SCHEMA kpi TO ruolo_analisi;
GRANT SELECT ON ALL TABLES IN SCHEMA kpi TO ruolo_analisi;
ALTER DEFAULT PRIVILEGES IN SCHEMA kpi GRANT SELECT ON TABLES TO ruolo_analisi;

-- API: legge tutti gli schemi.
GRANT USAGE ON SCHEMA grezzo, pulito, quarantena, qualita, commerciale, accesso, kpi TO ruolo_api;
GRANT SELECT ON ALL TABLES IN SCHEMA grezzo, pulito, quarantena, qualita, commerciale, accesso, kpi TO ruolo_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA kpi GRANT SELECT ON TABLES TO ruolo_api;

-- API: scrive solo dove serve (proposta, la riguardano M3 - T8 e M7 - T3).
-- Le letture dei varchi e delle visite, e il loro pulito.
GRANT INSERT ON grezzo.ingressi_api, grezzo.visite_api, pulito.ingresso, pulito.visita TO ruolo_api;
-- Preventivi, contratti, pagamenti e prelazioni (le operazioni di M1 - T5).
GRANT INSERT, UPDATE ON commerciale.contratto, commerciale.riga_contratto, commerciale.pagamento, commerciale.prelazione TO ruolo_api;
-- La coda delle anomalie: l'ufficio le gestisce, il caricamento le scrive.
GRANT UPDATE ON quarantena.riga_quarantena TO ruolo_api;
-- Gli utenti si creano con uno script, non dall'API; l'API cambia solo la password al primo accesso.
GRANT UPDATE (password_hash, deve_cambiare_password) ON accesso.utente TO ruolo_api;
