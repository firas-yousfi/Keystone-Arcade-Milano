-- 01-regole-e-varchi.sql
-- Le regole di qualità dei tornelli, i padiglioni e i varchi stanno in tabella, non nel codice (decisioni del 24/10,
-- §3). Si scrivono a ogni lancio e il risultato è sempre lo stesso; non si cancella niente.
--
-- Le regole da Q-TOR-01 a Q-TOR-14 sono quelle di docs/lavoro-svolto/M1/regole-di-qualita.md (M1 - T4): stessi
-- codici, stesso trattamento, stesso motivo, stesso stato. `prova.mjs` controlla che siano uguali a quelli del
-- documento. Due condizioni sono già scritte con la regola del cliente del 5/11
-- (docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md), che il documento di M1 non ha ancora:
--   Q-TOR-08  il Business Day vale fino alle 12:00 (minuto 12:00 compreso), non fino alle 13:00;
--   Q-TOR-11  ogni lettura valida di un Family è una persona, fino a `Persone` letture al giorno (non «Family = 4»
--             sulla prima lettura).

INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
('Q-TOR-01', '`tornelli_2024.csv` e `tornelli_2025.csv`, tutte le colonne',
 '2024: separatore `;`, data `gg/mm/aaaa` e ora `hh:mm:ss` in due colonne. 2025: separatore `,`, una colonna `timestamp_utc` `aaaa-mm-ggThh:mm:ssZ`',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-TOR-02', '`tornelli_2024.csv`, `varco`',
 '`varco` in (`P1 Nord`, `P1 Sud`, `P2 Ovest`, `P3 Est`)',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-TOR-03', '`tornelli_2024.csv`, `esito`',
 '`esito` in (`1`, `0`)',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-TOR-04', '`tornelli_2025.csv`, `timestamp_utc`',
 'ogni riga del 2025: l''istante è in UTC (finisce con `Z`)',
 'correggi', NULL, 'ASSUNZIONE', 'C12'),
('Q-TOR-05', '`esito`, `result`',
 '`esito` = `0` oppure `result` = `KO`',
 'regola', NULL, 'IN ATTESA', 'C12'),
('Q-TOR-06', '`codice`, `ticket_code`',
 'il codice non esiste in `ID biglietto` della biglietteria dello stesso anno. Per le letture dell''API solo se il varco le ha respinte: quelle accettate contano subito (risposta del cliente del 26/11, Q-ING-01)',
 'quarantena', 'Il codice letto al varco non è fra i biglietti venduti per questa edizione: tentativo respinto, non è un ingresso', 'ASSUNZIONE', 'C12'),
('Q-TOR-07', '`codice`, `esito`, biglietteria `Giorno valido`',
 'lettura accettata, `Giorno valido` diverso da `3 giorni` e giorno della lettura diverso da `Giorno valido`',
 'quarantena', 'Ingresso accettato in un giorno diverso da quello del biglietto', 'ASSUNZIONE', 'C12'),
('Q-TOR-08', '`codice`, `esito`, biglietteria `Tipo biglietto`',
 'lettura accettata di un `Business Day (venerdì mattina)`, nel giorno diverso dal venerdì oppure dopo le 12:00 (dalle 12:01 in poi: il minuto 12:00 è compreso; regola del cliente del 5/11)',
 'quarantena', 'Biglietto Business Day usato fuori dal venerdì mattina', 'ASSUNZIONE', 'C3'),
('Q-TOR-09', '`codice`, `varco`, istante',
 'lettura accettata con lo stesso codice e lo stesso varco di una lettura accettata al massimo 10 secondi prima (la finestra è un parametro dell''adattatore)',
 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-TOR-10', '`codice`, istante, biglietteria `Tipo biglietto`',
 'lettura accettata di un biglietto non Family, non la prima del giorno per quel codice e non doppia (Q-TOR-09)',
 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-TOR-11', '`codice`, istante, biglietteria `Tipo biglietto`, `Persone`',
 'lettura accettata di un biglietto Family, non la prima del giorno e non doppia: è un componente del gruppo e conta una persona, come la prima lettura, fino a `Persone` letture al giorno; le letture oltre sono rientri (regola del cliente del 5/11)',
 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-TOR-12', '`codice`, istante, biglietteria `Tipo biglietto`',
 'prima lettura accettata del giorno di un `Abbonamento 3 giorni`',
 'regola', NULL, 'ASSUNZIONE', 'C1'),
('Q-TOR-13', 'i due file',
 'nei file ci sono solo ingressi: nessun varco o esito di uscita',
 'regola', NULL, 'IN ATTESA', 'C2'),
('Q-TOR-14', '`codice`, istante, biglietteria `Data acquisto`',
 'lettura accettata con istante precedente alla `Data acquisto` del biglietto',
 'regola_segnala', NULL, 'ASSUNZIONE', NULL)
ON CONFLICT (codice) DO UPDATE SET
    fonte = EXCLUDED.fonte, condizione = EXCLUDED.condizione, trattamento = EXCLUDED.trattamento,
    motivo = EXCLUDED.motivo, stato = EXCLUDED.stato, domanda = EXCLUDED.domanda;

-- Padiglioni e varchi: da varchi.csv (copiato dal foglio `Planimetria` di ARCADE_Commerciale.xlsx), che carica.mjs
-- mette in `t_varchi`. Si aggiunge solo quello che manca: se un padiglione o un varco c'è già (scritto da un'altra
-- task) non si tocca. La capienza resta vuota: la scrive chi carica i dati commerciali (M2 - T9).
INSERT INTO pulito.padiglione (codice, nome)
SELECT DISTINCT padiglione, nome_padiglione FROM t_varchi
ON CONFLICT (codice) DO NOTHING;

INSERT INTO pulito.varco (codice, nome_2024, codice_padiglione)
SELECT varco, nome_2024, padiglione FROM t_varchi
ON CONFLICT DO NOTHING;

-- Se un padiglione o un varco c'era già con un altro nome o un altro padiglione, ci si ferma: non si sceglie di
-- nascosto quale dei due è giusto.
DO $$
DECLARE
    diversi text;
BEGIN
    SELECT string_agg(d, '; ') INTO diversi FROM (
        SELECT 'padiglione ' || p.codice || ': nel database «' || p.nome || '», in varchi.csv «' || t.nome_padiglione || '»' AS d
          FROM pulito.padiglione p JOIN (SELECT DISTINCT padiglione, nome_padiglione FROM t_varchi) t ON t.padiglione = p.codice
         WHERE p.nome <> t.nome_padiglione
        UNION ALL
        SELECT 'varco ' || v.codice || ': nel database ' || v.nome_2024 || ' / ' || v.codice_padiglione
               || ', in varchi.csv ' || t.nome_2024 || ' / ' || t.padiglione
          FROM pulito.varco v JOIN t_varchi t ON t.varco = v.codice
         WHERE (v.nome_2024, v.codice_padiglione) <> (t.nome_2024, t.padiglione)
    ) x;
    IF diversi IS NOT NULL THEN
        RAISE EXCEPTION 'Padiglioni o varchi diversi da varchi.csv: %', diversi;
    END IF;
END $$;
