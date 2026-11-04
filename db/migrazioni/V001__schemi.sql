-- V001__schemi.sql
-- I sette schemi del database (M2 - T3). Un solo database PostgreSQL: Power BI e le web app
-- leggono le viste dello schema `kpi`, non le tabelle (analisi §5.2).

CREATE SCHEMA grezzo;
COMMENT ON SCHEMA grezzo IS 'Copia fedele dei file e delle chiamate: tutto testo, nessuna conversione.';
CREATE SCHEMA pulito;
COMMENT ON SCHEMA pulito IS 'Dati in un solo formato, con le regole di qualità applicate.';
CREATE SCHEMA quarantena;
COMMENT ON SCHEMA quarantena IS 'Righe scartate dalle regole di qualità, con il motivo.';
CREATE SCHEMA qualita;
COMMENT ON SCHEMA qualita IS 'Le regole di qualità dei dati (M1 - T4).';
CREATE SCHEMA commerciale;
COMMENT ON SCHEMA commerciale IS 'Vendita degli stand: espositori, stand, listino, contratti, pagamenti, prelazioni.';
CREATE SCHEMA accesso;
COMMENT ON SCHEMA accesso IS 'Utenti e ruoli dell''applicazione.';
CREATE SCHEMA kpi;
COMMENT ON SCHEMA kpi IS 'Le viste dei KPI: le uniche che leggono Power BI e le web app. Le viste arrivano con M2 - T11 e T13.';
