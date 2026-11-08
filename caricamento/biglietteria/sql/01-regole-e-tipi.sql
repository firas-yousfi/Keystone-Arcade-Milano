-- 01-regole-e-tipi.sql
-- Le regole di qualità della biglietteria e i tipi di biglietto stanno in tabella, non nel codice
-- (decisioni del 24/10, §3). Si scrivono a ogni lancio e il risultato è sempre lo stesso: se la riga c'è,
-- si aggiorna; non si cancella niente.
--
-- Le regole da Q-BIG-01 a Q-BIG-19 sono quelle di docs/lavoro-svolto/M1/regole-di-qualita.md (M1 - T4):
-- stessi codici, stesso trattamento, stesso motivo, stesso stato. La condizione e la fonte sono le parole
-- della tabella di M1. `prova.mjs` controlla che codici, trattamento, motivo e stato siano uguali a quelli
-- del documento.
-- Le regole Q-BIG-20, Q-BIG-21 e Q-BIG-22 sono nuove (M2 - T6): coprono le righe che nessuna regola di M1
-- sa correggere (campo obbligatorio vuoto, valore illeggibile, identificativo ripetuto), che la task manda
-- in quarantena. Vanno aggiunte al documento di M1 a cura di M2 - T10.

INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
('Q-BIG-01', '`biglietteria_2024.csv`, `Tipo biglietto`',
 '`Tipo biglietto` in (`Intero`, `Ridotto`, `Omaggio U8`, `Abb. 3gg`, `Family`, `Business`, `VIP`, `Stampa`)',
 'correggi', NULL, 'IN ATTESA', 'C12'),
('Q-BIG-02', '`biglietteria_2024.csv` e `biglietteria_2025.csv`, `Tipo biglietto`',
 '`Tipo biglietto` non è fra gli 8 nomi 2025, dopo Q-BIG-01',
 'quarantena', 'Tipo di biglietto sconosciuto: non è nell''elenco dei tipi dell''edizione', 'ASSUNZIONE', NULL),
('Q-BIG-03', '`Fascia eta titolare`',
 '`Fascia eta titolare` = `''''`',
 'regola', NULL, 'ASSUNZIONE', 'C12, D7'),
('Q-BIG-04', '`Fascia eta titolare`',
 '`Fascia eta titolare` = `famiglia` (compare solo sui biglietti Family)',
 'regola', NULL, 'ASSUNZIONE', 'C12, D7'),
('Q-BIG-05', '`Tipo biglietto`, `Fascia eta titolare`',
 '`Tipo biglietto` in (`Business Day (venerdì mattina)`, `Accredito stampa`) e `Fascia eta titolare` = `''''`',
 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-BIG-06', '`Tipo biglietto`, `Fascia eta titolare`',
 '(`Tipo biglietto` = `Giornaliero intero` e `Fascia eta titolare` = `8-13`) oppure (`Tipo biglietto` = `Giornaliero ridotto 8-14 anni` e `Fascia eta titolare` = `14-17`)',
 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-BIG-07', '`Provincia`',
 '`Provincia` diverso da `''''` e non formato da due lettere maiuscole (per esempio `MILANO`, `Milano`, `Monza e Brianza`)',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-08', '`Provincia`',
 '`Provincia` diverso da `''''` e non presente nella tabella «Province», né come sigla né come nome',
 'quarantena', 'Provincia non riconosciuta: il valore non corrisponde a nessuna provincia conosciuta', 'ASSUNZIONE', NULL),
('Q-BIG-09', '`Provincia`',
 '`Provincia` = `''''`',
 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-10', '`Giorno valido`',
 '`Giorno valido` = `3 giorni` (tutti e soli i biglietti `Abb. 3gg` e `Abbonamento 3 giorni`)',
 'regola', NULL, 'ASSUNZIONE', 'C12'),
('Q-BIG-11', '`Giorno valido`',
 '`Giorno valido` nella forma `gg/mm/aaaa`',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-12', '`Data acquisto`',
 '`Data acquisto` nella forma `gg/mm/aaaa hh:mm`',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-13', '`Prezzo`',
 '`Prezzo` contiene la virgola decimale (per esempio `20,00`)',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-14', '`Codice sconto`, `Prezzo`',
 '`Codice sconto` = `EARLY10`',
 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-15', '`Codice sconto`, `Prezzo`',
 '`Codice sconto` in (`SCUOLA`, `STUDENTI`)',
 'regola', NULL, 'IN ATTESA', 'C12'),
('Q-BIG-16', '`Codice sconto`, `Prezzo`',
 '`Prezzo` = `0,00` e `Codice sconto` diverso da `''''`',
 'regola', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-17', '`Tipo biglietto`, `Persone`',
 '`Tipo biglietto` in (`Family`, `Family 2 adulti + 2 ragazzi`): `Persone` = 4',
 'regola', NULL, 'ASSUNZIONE', 'C1'),
('Q-BIG-18', 'i due file, codifica',
 'il file 2024 è ASCII, il 2025 è UTF-8 (per esempio «venerdì» in `Tipo biglietto`)',
 'correggi', NULL, 'ASSUNZIONE', NULL),
('Q-BIG-19', '`Provincia`',
 '`Provincia` = `NA`',
 'regola', NULL, 'ASSUNZIONE', NULL),
-- Nuove (M2 - T6)
('Q-BIG-20', 'i due file, `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`, `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`',
 'uno dei campi obbligatori è vuoto (`Fascia eta titolare`, `Provincia` e `Codice sconto` possono esserlo)',
 'quarantena', 'Campo obbligatorio vuoto: la riga non si può caricare senza questo valore', 'ASSUNZIONE', NULL),
('Q-BIG-21', 'i due file, `Data acquisto`, `Canale`, `Giorno valido`, `Prezzo`, `Persone`, `Fascia eta titolare`',
 'un valore non si legge nel formato atteso o non è fra quelli ammessi: data o prezzo illeggibili, `Persone` non intero positivo o diverso da quelle del tipo, `Canale` o fascia fuori elenco, `Giorno valido` che non è una data né `3 giorni` o non è adatto al tipo',
 'quarantena', 'Valore non leggibile o non ammesso: la riga non si può convertire nel formato unico', 'ASSUNZIONE', NULL),
('Q-BIG-22', 'i due file, `ID ordine`, `ID biglietto`',
 '`ID biglietto` presente in più righe del file, o già usato in un''altra edizione; `ID ordine` già usato in un''altra edizione, oppure con data di acquisto, canale o codice sconto diversi fra i suoi biglietti',
 'quarantena', 'Identificativo ripetuto o ordine incoerente: la riga non si può collegare con certezza a un solo biglietto o a un solo ordine', 'ASSUNZIONE', NULL)
ON CONFLICT (codice) DO UPDATE SET
    fonte = EXCLUDED.fonte, condizione = EXCLUDED.condizione, trattamento = EXCLUDED.trattamento,
    motivo = EXCLUDED.motivo, stato = EXCLUDED.stato, domanda = EXCLUDED.domanda;

-- La mappatura dei tipi (Q-BIG-01): gli 8 tipi con il nome del 2025 e quello del 2024. `persone` e
-- `validita` sono quelle di Q-BIG-17 e Q-BIG-10; `titolare_adulto` è quello di Q-BIG-05.
INSERT INTO pulito.tipo_biglietto (codice, nome, nome_2024, persone, validita, titolare_adulto) VALUES
('intero',         'Giornaliero intero',            'Intero',     1, 'giorno',   false),
('ridotto',        'Giornaliero ridotto 8-14 anni', 'Ridotto',    1, 'giorno',   false),
('omaggio_u8',     'Gratuito under 8',              'Omaggio U8', 1, 'giorno',   false),
('abbonamento_3g', 'Abbonamento 3 giorni',          'Abb. 3gg',   1, 'edizione', false),
('family',         'Family 2 adulti + 2 ragazzi',   'Family',     4, 'giorno',   false),
('business',       'Business Day (venerdì mattina)', 'Business',  1, 'giorno',   true),
('vip',            'VIP Experience',                'VIP',        1, 'giorno',   false),
('stampa',         'Accredito stampa',              'Stampa',     1, 'giorno',   true)
ON CONFLICT (codice) DO UPDATE SET
    nome = EXCLUDED.nome, nome_2024 = EXCLUDED.nome_2024, persone = EXCLUDED.persone,
    validita = EXCLUDED.validita, titolare_adulto = EXCLUDED.titolare_adulto;
