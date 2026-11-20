-- V017__quarantena_visite_api.sql
-- Aggiunta allo schema v1 (M7 - T7). Richiede il sì di Firas: dopo il congelamento lo schema cambia solo con una
-- migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V016 non si riscrivono.
--
-- `POST /api/visite` deve mandare in quarantena le scansioni rifiutate e quelle con un biglietto non ancora nel
-- database («da verificare», risposta del cliente del 5/11). Oggi `ruolo_api` può solo aggiornare la quarantena (V007)
-- e nel catalogo delle regole non c'è nessuna regola dell'API. Qui:
--   1. due regole, `Q-API-01` e `Q-API-02`, con lo stesso formato di quelle di V010;
--   2. il permesso di scrivere righe nella quarantena a `ruolo_api`, e solo quello.

INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
('Q-API-01', '`POST /api/visite`, tutta la chiamata', 'la scansione è rifiutata: il biglietto non è entrato ai tornelli quel giorno, o manca il codice del biglietto in una visita vera — Trattamento: la chiamata resta nel grezzo e va in quarantena con il motivo; non diventa una visita', 'quarantena', 'Scansione rifiutata dall''API: il motivo è scritto nella riga', 'ASSUNZIONE', NULL),
('Q-API-02', '`POST /api/visite`, `codice_biglietto`', 'il biglietto non è ancora nel database — Trattamento: la biglietteria 2026 arriva a file a fine giornata, un biglietto venduto lo stesso giorno può non esserci: la visita si accetta (risposta «registrata») e la riga va in quarantena come «da verificare»; non conta come visita finché il biglietto non arriva', 'quarantena', 'Biglietto non ancora nel database (venduto lo stesso giorno?): visita da verificare quando arriva il file della biglietteria', 'ASSUNZIONE', NULL)
ON CONFLICT (codice) DO NOTHING;

GRANT INSERT ON quarantena.riga_quarantena TO ruolo_api;
