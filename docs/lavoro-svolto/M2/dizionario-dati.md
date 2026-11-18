# M2 - T1, M2 - T3 e M2 - T4 · Dizionario dati (schema v1)

Autore: Alessio Bonina (BID) · scritto il 2/11/2026 (M2 - T1), completato con le tabelle commerciali e l'accesso il 4/11/2026 (M2 - T3, ramo `m2-t3-ddl-dello-schema-v0`)

Aggiornato allo schema v1 il 6/11/2026 da Firas Yousfi (M2 - T4, ramo `m2-t4-congelamento-schema-v1`): le correzioni sono in `db/migrazioni/V008__correzioni_v1.sql` e il riepilogo è nella sezione «M2 - T4 · Schema v1», in fondo.

Il dizionario del modello dati condiviso di ARCADE Milano: ogni tabella, ogni colonna, il tipo PostgreSQL, la chiave,
se è obbligatoria, cosa vuol dire e da quale colonna di quale file del cliente arriva. I diagrammi, le scelte e le
prove sono in `docs/lavoro-svolto/M2/diagramma-er.md`. È lo schema v1: lo schema SQL è in `db/migrazioni/` (V001–V007 di M2 - T3, V008 di M2 - T4, V009 di M2 - T6) ed è congelato dal
6/11. Ogni tabella e colonna di questo file esiste nelle migrazioni, con lo stesso nome.

## Come si legge

- **Schemi.** Le tabelle stanno in sette schemi PostgreSQL, quelli proposti in M2 - T3: `grezzo` (copia fedele dei
file), `pulito` (un solo formato, regole applicate), `quarantena` (righe scartate con il motivo), `qualita` (le
regole), `commerciale` (vendita degli stand), `accesso` (utenti e ruoli), `kpi` (le viste, da M2 - T11 e T13). Il nome
completo di una tabella è `schema.tabella`.
- **Chiave.** `PK` chiave primaria; `FK → schema.tabella.colonna` chiave esterna; `UQ` valore unico (fra parentesi le
colonne che insieme sono uniche).
- **Obbligatoria.** «sì» vuol dire `NOT NULL`. Nel grezzo tutte le colonne del cliente sono «sì» perché nei file le
celle mancanti sono testo vuoto `''`, non celle assenti (M1 - T4): il vuoto si conserva com'è.
- **Da quale colonna di quale file.** Le intestazioni del cliente sono citate esattamente come sono nei file. «nuova»
vuol dire che la colonna non viene da un file: la scrive il sistema, e la descrizione dice perché serve. I codici
`Q-…` sono le regole di `docs/lavoro-svolto/M1/regole-di-qualita.md`.
- **Nomi.** In italiano e in `snake_case` (`AGENTS.md`). Anche quando l'intestazione del cliente è in inglese
(`tornelli_2025.csv`) la colonna del grezzo ha un nome italiano; il valore invece resta quello del file.
- **Tipi.** Istanti `timestamptz`, date `date`, importi `numeric(12,2)` (M2 - T3), codici e testi `text`.

## 1. Grezzo

Una tabella per fonte, una riga per riga del file, tutti i valori come testo, senza nessuna conversione. Le prime tre
colonne sono uguali in tutte le tabelle dei file:

- `file_origine`: il nome del file da cui arriva la riga, per esempio `biglietteria_2024.csv`;
- `numero_riga`: la posizione della riga nel file o nel foglio, contando 1 la prima riga di dati dopo l'intestazione;
- `caricato_il`: quando l'adattatore ha caricato la riga.

`(file_origine, numero_riga)` è la chiave primaria: i file dei tornelli e delle visite non hanno un identificativo di
riga, e anche dove c'è (`ID biglietto`) la chiave della riga del file resta la stessa per tutte le fonti. È anche il
riferimento che la quarantena usa per indicare la riga.

### grezzo.biglietteria

Le due edizioni hanno le stesse 11 colonne (`biglietteria_2024.csv`, `biglietteria_2025.csv`): una sola tabella,
distinte da `file_origine`.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga nel file, 1 = prima riga di dati | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `id_ordine` | `text` | | sì | Codice dell'ordine, come nel file | `ID ordine` · `biglietteria_2024.csv`, `biglietteria_2025.csv` |
| `id_biglietto` | `text` | | sì | Codice del biglietto, come nel file | `ID biglietto` · stessi file |
| `data_acquisto` | `text` | | sì | Data e ora d'acquisto, `gg/mm/aaaa hh:mm` | `Data acquisto` · stessi file |
| `canale` | `text` | | sì | Canale di vendita | `Canale` · stessi file |
| `tipo_biglietto` | `text` | | sì | Tipo di biglietto con il nome dell'anno (8 nomi diversi nel 2024 e nel 2025) | `Tipo biglietto` · stessi file |
| `giorno_valido` | `text` | | sì | Giorno di validità `gg/mm/aaaa` oppure `3 giorni` | `Giorno valido` · stessi file |
| `prezzo` | `text` | | sì | Prezzo con la virgola decimale, già netto | `Prezzo` · stessi file |
| `persone` | `text` | | sì | Persone coperte dal biglietto (`1` o `4`) | `Persone` · stessi file |
| `fascia_eta_titolare` | `text` | | sì | Fascia d'età del titolare, può essere vuota o `famiglia` | `Fascia eta titolare` · stessi file |
| `provincia` | `text` | | sì | Provincia come scritta (sigla o nome), può essere vuota. `NA` è Napoli, non un vuoto (Q-BIG-19) | `Provincia` · stessi file |
| `codice_sconto` | `text` | | sì | Codice sconto, può essere vuoto | `Codice sconto` · stessi file |

### grezzo.tornelli_2024

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga nel file | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `data` | `text` | | sì | Giorno della lettura, `gg/mm/aaaa`, ora italiana | `data` · `tornelli_2024.csv` |
| `ora` | `text` | | sì | Ora della lettura, `hh:mm:ss`, ora italiana | `ora` · `tornelli_2024.csv` |
| `varco` | `text` | | sì | Varco con lo spazio (`P1 Nord`) | `varco` · `tornelli_2024.csv` |
| `codice` | `text` | | sì | Codice del biglietto letto | `codice` · `tornelli_2024.csv` |
| `esito` | `text` | | sì | `1` accettato, `0` rifiutato | `esito` · `tornelli_2024.csv` |

### grezzo.tornelli_2025

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga nel file | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `istante_utc` | `text` | | sì | Istante della lettura in UTC, `aaaa-mm-ggThh:mm:ssZ` | `timestamp_utc` · `tornelli_2025.csv` |
| `codice_biglietto` | `text` | | sì | Codice del biglietto letto | `ticket_code` · `tornelli_2025.csv` |
| `codice_varco` | `text` | | sì | Varco con il trattino (`P1-Nord`) | `gate_id` · `tornelli_2025.csv` |
| `esito` | `text` | | sì | `OK` accettato, `KO` rifiutato | `result` · `tornelli_2025.csv` |

### grezzo.visite_stand_2025

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga nel file | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `codice_stand` | `text` | | sì | Stand delle scansioni | `codice_stand` · `visite_stand_2025.csv` |
| `data` | `text` | | sì | Giorno, `aaaa-mm-gg` | `data` · `visite_stand_2025.csv` |
| `ora` | `text` | | sì | Inizio dell'ora, `hh:mm` | `ora` · `visite_stand_2025.csv` |
| `scansioni` | `text` | | sì | Scansioni in quell'ora (conteggio orario, non una riga per scansione) | `scansioni` · `visite_stand_2025.csv` |

### grezzo.contatti_stand_2025

La tabella esiste perché ogni colonna dei file del cliente abbia un posto, ma **resta vuota**: il file è storico e non
si carica finché il team non decide in M2 - T15 (Q-CON-01). Contiene dati personali (email) e dati di minori (14-17):
se si carica, valgono le regole di M2 - T14.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga nel file | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `id_contatto` | `text` | | sì | Codice del contatto | `id_contatto` · `contatti_stand_2025.csv` |
| `codice_stand` | `text` | | sì | Stand che ha raccolto il contatto | `codice_stand` · `contatti_stand_2025.csv` |
| `id_espositore` | `text` | | sì | Espositore dello stand | `id_espositore` · `contatti_stand_2025.csv` |
| `istante` | `text` | | sì | Istante del contatto, come nel file | `timestamp` · `contatti_stand_2025.csv` |
| `email` | `text` | | sì | Email del visitatore (dato personale) | `email` · `contatti_stand_2025.csv` |
| `fascia_eta` | `text` | | sì | Fascia d'età del visitatore | `fascia_eta` · `contatti_stand_2025.csv` |
| `provincia` | `text` | | sì | Provincia del visitatore | `provincia` · `contatti_stand_2025.csv` |
| `consenso_marketing` | `text` | | sì | `SI` oppure vuoto | `consenso_marketing` · `contatti_stand_2025.csv` |
| `interesse` | `text` | | sì | Interesse dichiarato | `interesse` · `contatti_stand_2025.csv` |

### grezzo.espositori

Fogli di `ARCADE_Commerciale.xlsx`: `file_origine` è `ARCADE_Commerciale.xlsx`, una tabella per foglio, `numero_riga`
è la riga del foglio dopo l'intestazione. I numeri e le date restano il valore della cella scritto come testo: le date
sono numeri seriali Excel (Q-COM-01).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga del foglio | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `id_espositore` | `text` | | sì | Codice dell'espositore (`ESP001`…) | `id_espositore` · foglio `Espositori` |
| `ragione_sociale` | `text` | | sì | Nome dell'azienda | `ragione_sociale` · foglio `Espositori` |
| `partita_iva` | `text` | | sì | Partita IVA, 11 cifre | `partita_iva` · foglio `Espositori` |
| `settore` | `text` | | sì | Settore dell'azienda | `settore` · foglio `Espositori` |
| `citta` | `text` | | sì | Città dell'azienda | `citta` · foglio `Espositori` |
| `referente` | `text` | | sì | Nome del referente (dato personale) | `referente` · foglio `Espositori` |
| `email_referente` | `text` | | sì | Email del referente (dato personale) | `email_referente` · foglio `Espositori` |

### grezzo.planimetria

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga del foglio | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `codice_stand` | `text` | | sì | Codice dello stand (`P1-A01`) | `codice_stand` · foglio `Planimetria` |
| `padiglione` | `text` | | sì | Codice del padiglione (`P1`, `P2`, `P3`) | `padiglione` · foglio `Planimetria` |
| `nome_padiglione` | `text` | | sì | Nome del padiglione | `nome_padiglione` · foglio `Planimetria` |
| `mq` | `text` | | sì | Superficie in m² | `mq` · foglio `Planimetria` |
| `posizione` | `text` | | sì | `linea`, `angolo`, `penisola` o `isola` | `posizione` · foglio `Planimetria` |
| `attivo_dal` | `text` | | sì | Prima edizione in cui lo stand esiste (`2024`, `2025`) | `attivo_dal` · foglio `Planimetria` |

### grezzo.listino_2026

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga del foglio | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `codice` | `text` | | sì | Codice della voce (`SPAZIO-P1`, `MAGG-ANGOLO`, `SP-STAGE`, `EX-ARR`, `COND-ACCONTO`…) | `codice` · foglio `Listino_2026` |
| `voce` | `text` | | sì | Descrizione della voce | `voce` · foglio `Listino_2026` |
| `unita` | `text` | | sì | Unità (`m²`, `% su area`, `pacchetto`, `cad.`, `%`), può essere vuota | `unita` · foglio `Listino_2026` |
| `prezzo_unitario_eur` | `text` | | sì | Prezzo, oppure frazione per maggiorazioni e acconto (`0.1`, `0.3`), può essere vuoto | `prezzo_unitario_eur` · foglio `Listino_2026` |
| `disponibilita` | `text` | | sì | Pacchetti disponibili per le sponsorizzazioni, `da planimetria` per le aree, altrimenti vuoto | `disponibilita` · foglio `Listino_2026` |
| `note` | `text` | | sì | Note della voce, può essere vuota | `note` · foglio `Listino_2026` |

### grezzo.contratti

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga del foglio | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `id_contratto` | `text` | | sì | Codice del contratto (`C2025-0094`) | `id_contratto` · foglio `Contratti` |
| `edizione` | `text` | | sì | Anno dell'edizione | `edizione` · foglio `Contratti` |
| `id_espositore` | `text` | | sì | Codice dell'espositore, vuoto in tutti gli 88 contratti 2024 | `id_espositore` · foglio `Contratti` |
| `ragione_sociale` | `text` | | sì | Nome dell'azienda scritto nel contratto | `ragione_sociale` · foglio `Contratti` |
| `partita_iva` | `text` | | sì | Partita IVA, vuota nei contratti 2024 | `partita_iva` · foglio `Contratti` |
| `codice_stand` | `text` | | sì | Stand venduto | `codice_stand` · foglio `Contratti` |
| `data_firma` | `text` | | sì | Data di firma, numero seriale Excel | `data_firma` · foglio `Contratti` |
| `imponibile_listino_eur` | `text` | | sì | Imponibile a listino, prima dello sconto | `imponibile_listino_eur` · foglio `Contratti` |
| `sconto_pct` | `text` | | sì | Sconto come frazione (`0.05`) | `sconto_pct` · foglio `Contratti` |
| `imponibile_eur` | `text` | | sì | Imponibile dopo lo sconto | `imponibile_eur` · foglio `Contratti` |
| `acconto_scadenza` | `text` | | sì | Scadenza dell'acconto, numero seriale | `acconto_scadenza` · foglio `Contratti` |
| `acconto_pagato_il` | `text` | | sì | Pagamento dell'acconto, numero seriale o vuoto | `acconto_pagato_il` · foglio `Contratti` |
| `saldo_scadenza` | `text` | | sì | Scadenza del saldo, numero seriale | `saldo_scadenza` · foglio `Contratti` |
| `saldo_pagato_il` | `text` | | sì | Pagamento del saldo, numero seriale o vuoto | `saldo_pagato_il` · foglio `Contratti` |
| `rinnovo` | `text` | | sì | `1` oppure `0` (cella booleana del foglio) | `rinnovo` · foglio `Contratti` |

### grezzo.righe_contratto

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga del foglio | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `id_contratto` | `text` | | sì | Contratto della riga | `id_contratto` · foglio `Righe_contratto` |
| `riga` | `text` | | sì | Numero della riga dentro il contratto | `riga` · foglio `Righe_contratto` |
| `codice_voce` | `text` | | sì | Codice della voce: `SPAZIO` e `MAGG` senza suffisso (Q-COM-08, Q-COM-09) | `codice_voce` · foglio `Righe_contratto` |
| `descrizione` | `text` | | sì | Descrizione della riga | `descrizione` · foglio `Righe_contratto` |
| `quantita` | `text` | | sì | Quantità | `quantita` · foglio `Righe_contratto` |
| `prezzo_unitario_eur` | `text` | | sì | Prezzo unitario dell'edizione del contratto | `prezzo_unitario_eur` · foglio `Righe_contratto` |
| `importo_eur` | `text` | | sì | Importo della riga | `importo_eur` · foglio `Righe_contratto` |

### grezzo.leggimi_commerciale

Il foglio `LEGGIMI` dell'xlsx: descrive gli altri fogli. Si copia perché il grezzo è la copia fedele di tutto il file,
ma non va nel pulito.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga del foglio | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `foglio` | `text` | | sì | Nome del foglio descritto | `Foglio` · foglio `LEGGIMI` |
| `contenuto` | `text` | | sì | Cosa contiene il foglio | `Contenuto` · foglio `LEGGIMI` |

### grezzo.ingressi_api

Le letture che arrivano dai varchi e dal simulatore con `POST /api/ingressi` (M7 - T4, T5), così come arrivano. Non ha
`file_origine`: la chiave è un numero progressivo della ricezione.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_ricezione` | `bigint` | PK | sì | Numero progressivo della lettura ricevuta | nuova |
| `ricevuto_il` | `timestamptz` | | sì | Istante in cui l'API ha ricevuto la lettura (ora del server) | nuova |
| `id_evento` | `text` | | sì | Identificatore della lettura mandato dal varco | campo `id_evento` di `POST /api/ingressi` (M1 - T5) |
| `codice_biglietto` | `text` | | sì | Codice del biglietto letto | campo `codice_biglietto` di `POST /api/ingressi` |
| `varco` | `text` | | sì | Varco, come mandato | campo `varco` di `POST /api/ingressi` |
| `istante` | `text` | | sì | Istante della lettura, ISO 8601 con fuso, come mandato | campo `istante` di `POST /api/ingressi` |
| `esito` | `text` | | sì | `OK` o `KO`, come mandato | campo `esito` di `POST /api/ingressi` |
| `origine` | `text` | | no | `reale` o `simulatore`, come mandato (vuoto = `reale`) | campo `origine` di `POST /api/ingressi` |

### grezzo.visite_api

Le visite che arrivano dalla pagina di scansione e dal simulatore con `POST /api/visite` (M7 - T7, T9, T5).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_ricezione` | `bigint` | PK | sì | Numero progressivo della visita ricevuta | nuova |
| `ricevuto_il` | `timestamptz` | | sì | Istante in cui l'API ha ricevuto la visita: è l'ora della visita (ora del server, mai del telefono) | nuova |
| `codice_stand` | `text` | | sì | Stand, come mandato | campo `codice_stand` di `POST /api/visite` (M1 - T5) |
| `codice_biglietto` | `text` | | no | Biglietto del visitatore; vuoto nelle visite del simulatore | campo `codice_biglietto` di `POST /api/visite` |
| `codice_giorno` | `text` | | no | Codice del giorno dello stand, solo con M7 - T11 (proposta) | campo `codice_giorno` di `POST /api/visite` |
| `scansionato_da` | `text` | | sì | `visitatore` o `stand`, come mandato | campo `scansionato_da` di `POST /api/visite` |
| `origine` | `text` | | no | `reale` o `simulatore`, come mandato (vuoto = `reale`) | campo `origine` di `POST /api/visite` |

## 2. Pulito: riferimenti della fiera

### pulito.edizione

Le tre edizioni. Il 2026 è il giorno zero del confronto. Le date del 2024 e del 2025 sono i tre giorni dei tornelli e
della biglietteria (`data` di `tornelli_2024.csv`: 20, 21 e 22/12/2024; `data` di `visite_stand_2025.csv` e
`Giorno valido`: 19, 20 e 21/12/2025). Quelle del 2026 (18–20/12/2026) vengono dal brief e il cliente le ha confermate il 5/11 (C3).
La scadenza del saldo non si salva: è `primo_giorno` meno 30 giorni (M1 - T5, `GET /api/listino`).
Dallo schema v1 (V008) la tabella porta anche i parametri dell'edizione che l'API legge da qui. I valori predefiniti sono
quelli del 2026; per il 2024 e il 2025 non servono a nessuna operazione. La tabella nasce vuota: i valori del 2026
(`date_confermate` vero, `data_limite_vendite` 3/12/2026) li scrive il caricamento dei dati (M2 - T9).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `anno` | `smallint` | PK | sì | Anno dell'edizione: 2024, 2025, 2026 | nuova (è il valore di `edizione` del foglio `Contratti`) |
| `primo_giorno` | `date` | | sì | Primo giorno di fiera | nuova |
| `ultimo_giorno` | `date` | | sì | Ultimo giorno di fiera (`primo_giorno` ≤ `ultimo_giorno`) | nuova |
| `date_confermate` | `boolean` | | sì | Falso finché il cliente non conferma le date. Per il 2026 le ha confermate il 5/11 (18–20 dicembre 2026, C3): il caricamento dei dati (M2 - T9) la mette a vero (predefinito false) | nuova |
| `data_limite_vendite` | `date` | | no | Oltre questa data non si firma più un contratto: 15 giorni prima dell'apertura, per il 2026 il 3/12/2026 (risposta del cliente del 5/11, C8). È un parametro: la data non sta nel codice | nuova |
| `scadenza_prelazione` | `date` | | no | Fine della prelazione sullo stesso stand per l'edizione (2026: 31/03/2026, C6 IN ATTESA) | `note` della voce `COND-PRELAZ` · foglio `Listino_2026` |
| `validita_preventivo_giorni` | `smallint` | | sì | Giorni di validità di un preventivo non firmato, contati da `commerciale.contratto.creato_il`; dopo, il preventivo scade e lo stand o il pacchetto tornano liberi. Predefinito 30. Nuova nello schema v1 | nuova |
| `soglia_sconto_senza_approvazione` | `numeric(5,4)` | | sì | Sconto massimo che decide chi vende, come frazione (0,10 = 10%). Oltre la soglia e fino al 20% approva il direttore commerciale con un commento. Predefinito 0,10. Nuova nello schema v1 | nuova |
| `soglia_avviso_presenze` | `numeric(5,4)` | | sì | Quota della capienza di un padiglione oltre la quale compare l'avviso sullo schermo dello staff, come frazione (0,90 = 90%). Predefinito 0,90. Nuova nello schema v1 | nuova |
| `aliquota_iva` | `numeric(5,4)` | | sì | Aliquota IVA che il preventivo mostra a parte, come frazione (0,22 = 22%). **Da confermare**: il cliente chiede di mostrare l'IVA ma non ha scritto l'aliquota. Predefinito 0,22. Nuova nello schema v1 | nuova |

### pulito.padiglione

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | `P1`, `P2`, `P3` | `padiglione` · foglio `Planimetria` |
| `nome` | `text` | | sì | Nome del padiglione (`Console & PC`…) | `nome_padiglione` · foglio `Planimetria` |
| `capienza` | `integer` | | no | Persone ammesse insieme nel padiglione. Valori provvisori nostri (decisione del 6/11/2026: P1 14.000, P2 4.200, P3 2.300): le capienze vere le comunica il cliente (C2) e si cambiano con un aggiornamento dei dati, senza toccare lo schema | nuova |

### pulito.varco

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | Codice del varco nel formato unico, con il trattino (`P1-Nord`) | `gate_id` · `tornelli_2025.csv` |
| `nome_2024` | `text` | UQ | sì | Lo stesso varco scritto come nel 2024 (`P1 Nord`), per la conversione Q-TOR-02 | `varco` · `tornelli_2024.csv` |
| `codice_padiglione` | `text` | FK → `pulito.padiglione.codice` | sì | Padiglione del varco: i varchi sono per padiglione, non c'è un ingresso unico (analisi §9.5) | nuova (dalle prime due lettere del codice) |

### pulito.tipo_biglietto

Gli 8 tipi, con il nome del 2025 e quello del 2024 (Q-BIG-01, tabella «Tipi di biglietto» di M1 - T4, IN ATTESA C12).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | Codice nostro, corto e stabile fra le edizioni: `intero`, `ridotto`, `omaggio_u8`, `abbonamento_3g`, `family`, `business`, `vip`, `stampa` | nuova |
| `nome` | `text` | UQ | sì | Nome del 2025 (`Giornaliero intero`…) | `Tipo biglietto` · `biglietteria_2025.csv` |
| `nome_2024` | `text` | UQ | sì | Nome del 2024 (`Intero`…) | `Tipo biglietto` · `biglietteria_2024.csv` |
| `persone` | `smallint` | | sì | Persone coperte: 4 per il Family, 1 per gli altri (Q-BIG-17) | `Persone` · biglietteria (costante per tipo) |
| `validita` | `text` | | sì | `giorno` (vale nel `giorno_valido`) oppure `edizione` (abbonamento, vale tutti i giorni: Q-BIG-10) | nuova |
| `titolare_adulto` | `boolean` | | sì | Vero per Business Day e Accredito stampa: il titolare si considera adulto anche senza fascia (Q-BIG-05) | nuova |

## 3. Pulito: biglietti e ingressi

### pulito.ordine

`Data acquisto`, `Canale` e `Codice sconto` sono sempre uguali per tutti i biglietti dello stesso ordine (controllato
sui due file): stanno nell'ordine, non nel biglietto.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_ordine` | `text` | PK | sì | Codice dell'ordine del cliente (`O24…`, `O25…`): unico anche fra le due edizioni | `ID ordine` · biglietteria |
| `edizione` | `smallint` | FK → `pulito.edizione.anno` | sì | Edizione dell'ordine | nuova (dal file: `biglietteria_2024.csv` → 2024) |
| `data_acquisto` | `timestamptz` | | sì | Istante d'acquisto in ora italiana (Q-BIG-12) | `Data acquisto` · biglietteria |
| `canale` | `text` | | sì | `Online`, `Cassa`, `Rivenditore partner` | `Canale` · biglietteria |
| `codice_sconto` | `text` | | no | `EARLY10`, `SCUOLA`, `STUDENTI`; vuoto = nessun codice. Il prezzo è già netto (Q-BIG-14…16) | `Codice sconto` · biglietteria |

### pulito.biglietto

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_biglietto` | `text` | PK | sì | Codice del biglietto (`T24…`, `T25…`), lo stesso letto ai varchi. Unico in ogni file e fra le due edizioni | `ID biglietto` · biglietteria |
| `id_ordine` | `text` | FK → `pulito.ordine.id_ordine` | sì | Ordine del biglietto | `ID ordine` · biglietteria |
| `codice_tipo` | `text` | FK → `pulito.tipo_biglietto.codice` | sì | Tipo, dopo la conversione dei nomi 2024 (Q-BIG-01) | `Tipo biglietto` · biglietteria |
| `giorno_valido` | `date` | | no | Giorno in cui vale; vuoto per l'abbonamento, che vale tutta l'edizione (Q-BIG-10, Q-BIG-11) | `Giorno valido` · biglietteria |
| `prezzo_eur` | `numeric(12,2)` | | sì | Prezzo pagato, netto, con il punto decimale (Q-BIG-13). 0 per i gratuiti | `Prezzo` · biglietteria |
| `persone` | `smallint` | | sì | Persone coperte (> 0) | `Persone` · biglietteria |
| `fascia_eta` | `text` | | sì | `0-7`, `8-13`, `14-17`, `18-24`, `25-34`, `35-44`, `45+`, `famiglia`, `non indicata` (il vuoto diventa `non indicata`: Q-BIG-03, Q-BIG-04) | `Fascia eta titolare` · biglietteria |
| `provincia` | `text` | | no | Sigla di due lettere (Q-BIG-07); vuota = «non indicata» (Q-BIG-09) | `Provincia` · biglietteria |
| `trattato_come_minore` | `boolean` | | sì | Vero se la fascia è 0-17, `famiglia` o `non indicata`, salvo `titolare_adulto` del tipo (Q-BIG-03…05). Serve alla tutela dei minori (M2 - T14): a queste righe non si associano dati personali | nuova |

### pulito.ingresso

Una riga per ogni lettura ai varchi, nel formato unico, sia dai due file sia dall'API. Le letture rifiutate restano
qui con `accettato` falso: sono tentativi respinti, non ingressi (Q-TOR-05). Le letture con un codice che non è in
biglietteria vanno in quarantena (Q-TOR-06), quindi qui il codice c'è sempre.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_ingresso` | `bigint` | PK | sì | Numero progressivo della lettura | nuova |
| `fonte` | `text` | UQ (`fonte`, `riga_grezza`) | sì | `tornelli_2024`, `tornelli_2025` o `api` | nuova |
| `riga_grezza` | `bigint` | UQ (`fonte`, `riga_grezza`) | sì | Riga del grezzo da cui viene: `numero_riga` per i file, `id_ricezione` per l'API | nuova |
| `id_evento` | `text` | UQ | no | Identificatore della lettura dell'API: una lettura mandata due volte non si conta due volte. Vuoto per i file | `id_evento` · `grezzo.ingressi_api` |
| `codice_biglietto` | `text` | FK → `pulito.biglietto.id_biglietto` | sì | Biglietto letto | `codice` · `tornelli_2024.csv`; `ticket_code` · `tornelli_2025.csv` |
| `codice_varco` | `text` | FK → `pulito.varco.codice` | sì | Varco nel formato unico (Q-TOR-02) | `varco` · `tornelli_2024.csv`; `gate_id` · `tornelli_2025.csv` |
| `codice_padiglione` | `text` | FK → `pulito.padiglione.codice` | sì | Padiglione del varco, copiato da `pulito.varco` (le presenze si attribuiscono al padiglione d'ingresso) | nuova |
| `istante` | `timestamptz` | | sì | Istante della lettura. 2024: `data` + `ora` in ora italiana; 2025: UTC convertito (Q-TOR-01, Q-TOR-04) | `data`, `ora` · `tornelli_2024.csv`; `timestamp_utc` · `tornelli_2025.csv` |
| `giorno` | `date` | | sì | Giorno della lettura in ora italiana: serve a «prima lettura del giorno» e alle presenze giornaliere | nuova (da `istante`) |
| `accettato` | `boolean` | | sì | Vero se il varco ha fatto passare (Q-TOR-03) | `esito` · `tornelli_2024.csv` (`1`/`0`); `result` · `tornelli_2025.csv` (`OK`/`KO`) |
| `tipo_passaggio` | `text` | | sì | `ingresso` (prima lettura accettata del giorno), `rientro` (Q-TOR-10), `doppia_lettura` (stesso codice e varco entro 10 s, Q-TOR-09), `componente_gruppo` (letture successive di un Family, Q-TOR-11), `rifiutato` (Q-TOR-05) | nuova |
| `persone_contate` | `smallint` | | sì | Persone che la lettura porta nelle presenze: 1 per `ingresso` e `componente_gruppo` (ogni lettura valida è una persona: un Family porta fino a quattro letture, non una lettura da quattro), 0 per `rientro`, `doppia_lettura` e `rifiutato` (schema v1, V008; nel v0 era `persone` del biglietto per l'`ingresso`) | nuova |
| `origine` | `text` | | sì | `reale` o `simulatore`, predefinita `reale`. Le doppie letture si cercano solo dentro la stessa origine | nuova (per i file); `origine` · `grezzo.ingressi_api` |

## 4. Pulito: visite agli stand

Due tabelle, perché le due granularità hanno chiavi e vincoli diversi (motivo in `diagramma-er.md`, «Cosa ho
deciso»), e una vista che le legge insieme ora per ora.

### pulito.visita_oraria

I conteggi orari del 2025: una riga per stand, giorno e ora.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice_stand` | `text` | PK; FK → `commerciale.stand.codice_stand` | sì | Stand | `codice_stand` · `visite_stand_2025.csv` |
| `data` | `date` | PK | sì | Giorno | `data` · `visite_stand_2025.csv` |
| `ora` | `time` | PK | sì | Inizio dell'ora (09:00…18:00) | `ora` · `visite_stand_2025.csv` |
| `origine` | `text` | PK | sì | `reale` o `simulatore`, predefinita `reale` (nel 2025 sempre `reale`) | nuova |
| `edizione` | `smallint` | FK → `pulito.edizione.anno` | sì | Edizione | nuova (dal file: 2025) |
| `scansioni` | `integer` | | sì | Scansioni nell'ora, ≥ 0. Lo 0 è un valore vero (Q-VIS-05); un'ora senza riga è «nessun dato» (Q-VIS-04) | `scansioni` · `visite_stand_2025.csv` |
| `numero_riga` | `integer` | UQ | sì | Riga del grezzo da cui viene | `numero_riga` · `grezzo.visite_stand_2025` |

### pulito.visita

Una riga per scansione: le visite dal 2026 (pagina di scansione) e quelle del simulatore.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_visita` | `bigint` | PK | sì | Numero progressivo della visita | nuova |
| `id_ricezione` | `bigint` | UQ; FK → `grezzo.visite_api.id_ricezione` | sì | Visita ricevuta da cui viene | `id_ricezione` · `grezzo.visite_api` |
| `codice_stand` | `text` | FK → `commerciale.stand.codice_stand` | sì | Stand visitato | `codice_stand` · `grezzo.visite_api` |
| `edizione` | `smallint` | FK → `pulito.edizione.anno` | sì | Edizione | nuova (dal giorno) |
| `istante` | `timestamptz` | | sì | Ora del server alla ricezione | `ricevuto_il` · `grezzo.visite_api` |
| `giorno` | `date` | UQ (`codice_biglietto`, `codice_stand`, `giorno`) quando `codice_biglietto` c'è | sì | Giorno in ora italiana | nuova (da `istante`) |
| `codice_biglietto` | `text` | FK → `pulito.biglietto.id_biglietto`; UQ (`codice_biglietto`, `codice_stand`, `giorno`) quando c'è | no | Biglietto del visitatore; vuoto nelle visite simulate, che sono anonime | `codice_biglietto` · `grezzo.visite_api` |
| `scansionato_da` | `text` | | sì | `visitatore` o `stand` (C9, C13) | `scansionato_da` · `grezzo.visite_api` |
| `origine` | `text` | | sì | `reale` o `simulatore`, predefinita `reale` | `origine` · `grezzo.visite_api` |

### pulito.visite_per_ora (vista)

Unisce le due tabelle in una lettura unica: per `pulito.visita_oraria` le righe come sono, per `pulito.visita` il
conteggio delle scansioni per stand, giorno e ora. È quella che usano il portale (`GET /api/espositori/me/visite`, che
mostra «per ora» in tutti e due i casi) e le viste KPI. È scritta in `db/migrazioni/V003__pulito.sql`.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice_stand` | `text` | | sì | Stand | dalle due tabelle |
| `edizione` | `smallint` | | sì | Edizione | dalle due tabelle |
| `data` | `date` | | sì | Giorno | dalle due tabelle |
| `ora` | `time` | | sì | Inizio dell'ora | dalle due tabelle |
| `visite` | `integer` | | sì | Scansioni nell'ora | `scansioni` oppure conteggio delle righe |
| `granularita` | `text` | | sì | `ora` (dato nato orario, 2025) oppure `scansione` (dato nato per scansione, dal 2026): dice che i due insiemi non si confrontano senza una regola (Q-VIS-06) | nuova |
| `origine` | `text` | | sì | `reale` o `simulatore` | dalle due tabelle |

## 5. Commerciale

Le otto tabelle della vendita degli stand. Le colonne le ha descritte Andrea Asselle in M2 - T2 (`docs/lavoro-svolto/M2/tabelle-commerciali.md`) e sono state unite qui in M2 - T3. Le migrazioni sono in `db/migrazioni/V005__commerciale.sql`. Le chiavi esterne verso `accesso.utente` sono aggiunte in `V006__accesso.sql`, perché l'accesso nasce dopo.

### commerciale.espositore

Le aziende che espongono o sono in trattativa. Le colonne sono quelle di M2 - T2.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_espositore` | `text` | PK | sì | Codice dell'espositore, formato `ESP001` | `id_espositore` · foglio `Espositori` |
| `ragione_sociale` | `text` |  | sì | Nome dell'azienda. Nei contratti 2024 il nome è l'unico legame con l'espositore (M2 - T8) | `ragione_sociale` · foglio `Espositori` |
| `partita_iva` | `text` | UQ | no | 11 cifre, unica se presente. È testo perché 4 partite IVA su 135 cominciano con uno zero. Facoltativa (M2 - T2): un'azienda può non averla | `partita_iva` · foglio `Espositori` |
| `settore` | `text` |  | no | Settore dell'azienda (10 valori nel foglio) | `settore` · foglio `Espositori` |
| `citta` | `text` |  | no | Città (14 valori nel foglio) | `citta` · foglio `Espositori` |
| `referente` | `text` |  | no | Persona di contatto. Dato personale | `referente` · foglio `Espositori` |
| `email_referente` | `text` |  | sì | Indirizzo del referente. Dato personale. Serve ai flussi che scrivono all'espositore (M5) | `email_referente` · foglio `Espositori` |

### commerciale.stand

La planimetria: gli stand che si possono vendere. Lo stand è lo stesso in ogni edizione; se sia libero, in preventivo o venduto dipende dall'edizione e si ricava dal contratto, quindi non è una colonna.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice_stand` | `text` | PK | sì | Codice dello stand, formato `P1-A01` | `codice_stand` · foglio `Planimetria` |
| `codice_padiglione` | `text` | FK → `pulito.padiglione.codice` | sì | `P1`, `P2` o `P3`: è l'inizio del codice dello stand | `padiglione` · foglio `Planimetria` (nome del dizionario) |
| `mq` | `numeric(8,2)` |  | sì | Metri quadri, maggiori di 0. Nei dati sempre interi, da 4 a 144 | `mq` · foglio `Planimetria` |
| `posizione` | `text` |  | sì | `linea`, `angolo`, `penisola` o `isola` | `posizione` · foglio `Planimetria` |
| `attivo_dal` | `smallint` | FK → `pulito.edizione.anno` | sì | Primo anno in cui lo stand è disponibile (2024 o 2025). È un anno e non una data | `attivo_dal` · foglio `Planimetria` |

### commerciale.voce_listino

Il listino: le 18 voci vendibili (area, maggiorazioni, extra, sponsorizzazioni) e le 2 condizioni (`COND-ACCONTO`, `COND-PRELAZ`). Nei file esiste solo il listino 2026.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `edizione` | `smallint` | PK; FK → `pulito.edizione.anno` | sì | Edizione del listino. Oggi solo 2026. Fa parte della chiave, come propone il dizionario | nuova |
| `codice` | `text` | PK | sì | Codice della voce, per esempio `SPAZIO-P1`, `MAGG-ANGOLO`, `EX-EL3`, `SP-TORNEO` | `codice` · foglio `Listino_2026` |
| `voce` | `text` |  | sì | Nome leggibile della voce, per esempio «Naming Main Stage». È l'unico nome che capisce chi vende | `voce` · foglio `Listino_2026` |
| `unita` | `text` |  | no | `m²`, `% su area`, `cad.`, `pacchetto` o `%`. Vuota per `COND-PRELAZ` | `unita` · foglio `Listino_2026` |
| `prezzo_unitario_eur` | `numeric(12,2)` |  | no | Prezzo in euro. Vuoto per le voci a percentuale (che vanno in `percentuale`) e per `COND-PRELAZ` | `prezzo_unitario_eur` · foglio `Listino_2026` |
| `disponibilita` | `integer` |  | no | Quanti pacchetti si possono vendere per edizione. Solo i 6 codici `SP-…` hanno un numero. Vuota vuol dire nessun limite e mai 0 | `disponibilita` · foglio `Listino_2026` |
| `note` | `text` |  | no | Nota del listino (per `COND-PRELAZ`: «fino al 31 marzo 2026 sullo stesso stand») | `note` · foglio `Listino_2026` |
| `categoria` | `text` |  | sì | `area` (3 voci), `maggiorazione` (3), `extra` (6), `sponsorizzazione` (6), `condizione` (2). Si ricava dall'inizio del codice | nuova |
| `percentuale` | `numeric(5,4)` |  | no | Valore tra 0 e 1 delle voci a percentuale: 0,10 / 0,15 / 0,25 per le maggiorazioni e 0,30 per `COND-ACCONTO`. Nel foglio stanno in `prezzo_unitario_eur`, che non sono euro | nuova, da `prezzo_unitario_eur` · foglio `Listino_2026` |

### commerciale.contratto

La vendita di uno stand a un espositore in un'edizione. Il preventivo è un contratto in uno stato (M1 - T5): non esiste una tabella a parte. `acconto pagato` e `saldato` non si salvano: l'API li calcola dalle date di `pagamento`.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_contratto` | `text` | PK | sì | Codice del contratto, formato `C2025-0089`. Le quattro cifre dopo `C` sono l'edizione | `id_contratto` · foglio `Contratti` |
| `edizione` | `smallint` | FK → `pulito.edizione.anno` | sì | 2024, 2025 o 2026 | `edizione` · foglio `Contratti` |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | no | Chi compra. Vuoto nei 88 contratti 2024 finché M2 - T8 non li aggancia; resta vuoto per i 3 «da collegare». IN ATTESA (C11) | `id_espositore` · foglio `Contratti` |
| `partita_iva` | `text` |  | no | Vuota nel foglio per i 88 contratti 2024; dopo l'aggancio la riempie l'anagrafica (Q-COM-03). IN ATTESA (C11) | `partita_iva` · foglio `Contratti` |
| `codice_stand` | `text` | FK → `commerciale.stand.codice_stand` | sì | Lo stand venduto | `codice_stand` · foglio `Contratti` |
| `data_firma` | `date` |  | no | Giorno della firma. Vuota finché il contratto non è firmato | `data_firma` · foglio `Contratti` |
| `imponibile_listino_eur` | `numeric(12,2)` |  | sì | Totale a listino: area, maggiorazione, extra e sponsorizzazioni | `imponibile_listino_eur` · foglio `Contratti` |
| `sconto_pct` | `numeric(5,4)` |  | sì | Sconto tra 0 e 0,20; nei dati 0, 0,05, 0,10, 0,15 o 0,20. Vale sul totale intero, extra e sponsorizzazioni compresi. IN ATTESA (C7) | `sconto_pct` · foglio `Contratti` |
| `imponibile_eur` | `numeric(12,2)` |  | sì | Importo dopo lo sconto | `imponibile_eur` · foglio `Contratti` |
| `rinnovo` | `boolean` |  | sì | L'espositore ha già esposto nell'edizione precedente. Per il 2026 l'edizione precedente sarebbe il 2025: non confermato, IN ATTESA (C6) | `rinnovo` · foglio `Contratti` |
| `stato` | `text` |  | sì | `bozza`, `in approvazione`, `da firmare`, `firmato`, `annullato`. I 198 contratti storici sono tutti `firmato` | nuova |
| `chiusore` | `integer` | FK → `accesso.utente.id_utente` | no | Chi ha chiuso la vendita: un utente, non un ruolo. Vuoto nei 198 contratti storici | nuova |
| `approvato_da` | `text` |  | no | Email dell'approvatore dello sconto oltre la soglia dell'edizione (`pulito.edizione.soglia_sconto_senza_approvazione`, 10%): il direttore commerciale. È quella del corpo dell'approvazione (M1 - T5), un parametro del flusso: può non essere un utente dell'app | nuova |
| `commento_approvazione` | `text` |  | no | Commento dell'approvatore (nell'API si chiama `commento`); obbligatorio se lo sconto è rifiutato | nuova |
| `creato_il` | `timestamptz` |  | no | Quando è stato creato il preventivo o il contratto: da qui si contano i giorni di validità del preventivo (`pulito.edizione.validita_preventivo_giorni`). Vuota nei 198 contratti storici e senza valore predefinito: la scrive l'API alla creazione. Nuova nello schema v1 | nuova |

### commerciale.riga_contratto

Le voci vendute in un contratto, una per riga: area, maggiorazione, extra e sponsorizzazioni (le sponsorizzazioni non hanno una tabella: sono righe con codice `SP-…`). `codice_voce` non è un riferimento a `voce_listino`: è una regola (Q-COM-18).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_contratto` | `text` | PK; FK → `commerciale.contratto.id_contratto` | sì | Il contratto della riga | `id_contratto` · foglio `Righe_contratto` |
| `riga` | `smallint` | PK | sì | Numero della riga nel contratto, da 1 a 8 nei dati | `riga` · foglio `Righe_contratto` |
| `codice_voce` | `text` |  | sì | Il codice del listino. Per `SPAZIO` e `MAGG` il foglio non lo dice: si ricava (Q-COM-08, Q-COM-09). Non è un riferimento a `voce_listino`: i listini 2024 e 2025 non esistono nei file | `codice_voce` · foglio `Righe_contratto`, corretto |
| `descrizione` | `text` |  | no | Etichetta stampata sul contratto. Non serve al calcolo | `descrizione` · foglio `Righe_contratto` |
| `quantita` | `numeric(10,2)` |  | sì | Quante unità, maggiore di 0. m² per l'area e per `EX-ARR`, cad. per `EX-PASS` ed `EX-PARK`; per le maggiorazioni e le sponsorizzazioni è sempre 1 | `quantita` · foglio `Righe_contratto` |
| `prezzo_unitario_eur` | `numeric(12,2)` |  | sì | Prezzo di quell'edizione: il contratto conserva i prezzi con cui è stato firmato. Per la maggiorazione è l'importo in euro e non la percentuale | `prezzo_unitario_eur` · foglio `Righe_contratto` |
| `importo_eur` | `numeric(12,2)` |  | sì | Quantità per prezzo | `importo_eur` · foglio `Righe_contratto` |

### commerciale.pagamento

Acconto e saldo di un contratto firmato: quando scadono, quanto vanno pagati e quando sono stati pagati. Non ha un foglio: nasce dalle quattro date di `Contratti`. Non c'è nessun vincolo d'ordine fra le due scadenze né fra le due date di pagamento (nel 2025 c'è un acconto che scade dopo il saldo: `C2025-0120`).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_contratto` | `text` | PK; FK → `commerciale.contratto.id_contratto` | sì | Il contratto | nuova (da `Contratti.id_contratto`) |
| `tipo` | `text` | PK | sì | `acconto` oppure `saldo`: una riga ciascuno | nuova (dalle colonne `acconto_…` e `saldo_…` di `Contratti`) |
| `scadenza` | `date` |  | sì | Quando va pagato. Nei dati: acconto = firma + 15 giorni, saldo = primo giorno di fiera − 30 giorni. Se l'acconto sia «alla firma» o 15 giorni dopo: IN ATTESA (C8) | `acconto_scadenza`, `saldo_scadenza` · foglio `Contratti` |
| `importo_previsto_eur` | `numeric(12,2)` |  | sì | Quanto va pagato, scritto alla firma e poi invariato: acconto = 30% di `imponibile_eur` arrotondato al centesimo, saldo = imponibile − acconto. ASSUNZIONE, da confermare con Firas | nuova |
| `pagato_il` | `date` |  | no | Quando è stato pagato. Vuota solo se non è ancora pagato | `acconto_pagato_il`, `saldo_pagato_il` · foglio `Contratti` |
| `importo_eur` | `numeric(12,2)` |  | no | L'importo pagato, nome come nell'API. Vuoto finché il cliente non decide se registra gli importi: IN ATTESA (C8). Nei file i pagamenti hanno solo le date | nuova |

### commerciale.prelazione

Il diritto dell'espositore di un'edizione di tenere lo stesso stand nell'edizione successiva (listino: `COND-PRELAZ`). I fogli non hanno nessuna riga di prelazione: la tabella nasce vuota. «Valida», «scaduta» ed «esercitata» si calcolano da `id_contratto_nuovo` e da `pulito.edizione.scadenza_prelazione`.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `edizione` | `smallint` | PK; FK → `pulito.edizione.anno` | sì | Per quale edizione vale il diritto: 2026 o 2027. IN ATTESA (C6) | nuova |
| `codice_stand` | `text` | PK; FK → `commerciale.stand.codice_stand` | sì | Lo stand, lo stesso dell'edizione precedente | nuova |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | sì | Chi ha il diritto: l'espositore che aveva lo stand nell'edizione precedente | nuova |
| `id_contratto_nuovo` | `text` | FK → `commerciale.contratto.id_contratto` | no | Il contratto nato dall'esercizio della prelazione. Se vuoto, la prelazione è «valida» o «scaduta»; se c'è, è «esercitata». ASSUNZIONE | nuova |

### commerciale.aggancio_contratto_2024

Il collegamento fra gli 88 contratti 2024 (senza `id_espositore` né `partita_iva`) e l'anagrafica, che si costruisce in M2 - T8. Sta in una tabella a sé così si vede come è stato fatto ogni aggancio, e il contratto non va mai in quarantena (Q-COM-06): finisce in quarantena solo il collegamento.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_contratto` | `text` | PK; FK → `commerciale.contratto.id_contratto` | sì | Contratto 2024 | `id_contratto` · foglio `Contratti` |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | no | Espositore trovato; vuoto se «da collegare» | nuova |
| `metodo` | `text` |  | sì | `nome_uguale` (Q-COM-04), `senza_forma_giuridica` (Q-COM-05), `stesso_stand_2025` (decisione del 2/11, punto 5), `conferma_cliente` (l'espositore lo ha indicato il cliente il 5/11: C2024-0028, C2024-0037 e C2024-0056; schema v1), `da_collegare` (Q-COM-06) | nuova |
| `codice_regola` | `text` | FK → `qualita.regola.codice` | sì | Regola che ha deciso l'aggancio | nuova |
| `verificato` | `boolean` |  | sì | Vero se è nel campione verificato a mano (M2 - T8) (predefinito false) | nuova |

## 6. Accesso

I ruoli sono i quattro di M1 - T5 (`amministratore`, `commerciale`, `staff`, `espositore`). La matrice ruolo × dato (M1 - T3) è nel repository. Staff ed espositori entrano dal web con email e password (decisione del 3/11/2026): per questo `accesso.utente` ha `password_hash` e `deve_cambiare_password`. Le migrazioni sono in `db/migrazioni/V006__accesso.sql`.

### accesso.ruolo

I ruoli dell'applicazione (M1 - T3, M1 - T5): `amministratore`, `commerciale`, `staff`, `espositore`. Il ruolo lo decide l'API da qui, mai l'app. Le quattro righe sono scritte da `V008__correzioni_v1.sql` (decisione del 4/11), così il primo utente creato non dà errore sulla chiave esterna. `direzione` non è un ruolo: la direzione guarda Power BI e non ha un utente.

| Ruolo | Descrizione (colonna `descrizione`) |
|---|---|
| `amministratore` | Power Apps: gestisce preventivi, contratti, pagamenti, utenti e coda delle anomalie, scrive l'esito dell'approvazione degli sconti e vede presenze, visite e KPI. È anche il ruolo dell'account di servizio dei flussi |
| `commerciale` | Power Apps: prepara preventivi e contratti, registra i pagamenti, legge l'anagrafica e gestisce la coda delle anomalie; vede l'esito dell'approvazione di uno sconto ma non lo scrive |
| `staff` | Cruscotto web, con email e password: vede le presenze per padiglione e le visite agli stand |
| `espositore` | Portale web, con email e password: vede solo le visite del proprio stand |

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | `amministratore`, `commerciale`, `staff`, `espositore` | nuova |
| `descrizione` | `text` |  | sì | Cosa fa il ruolo | nuova |

### accesso.utente

Gli utenti dell'applicazione. Amministratore e commerciale entrano da Power Apps con la chiave condivisa e l'email (nessuna password qui); staff ed espositori entrano dal web con email e password (decisione del 3/11/2026, `docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`): in questa tabella c'è solo l'impronta della password, mai la password.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_utente` | `integer` | PK | sì | Numero progressivo dell'utente | nuova |
| `email` | `text` | UQ | sì | Email dell'utente, in minuscolo: è quella dell'header `X-Utente-Email` con cui il connector dice chi è (M1 - T5), e quella del login web | nuova |
| `nome` | `text` |  | sì | Nome da mostrare | nuova |
| `codice_ruolo` | `text` | FK → `accesso.ruolo.codice` | sì | Ruolo: lo decide l'API da qui, mai l'app | nuova |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | no | Espositore dell'utente: obbligatorio se il ruolo è `espositore`, vuoto altrimenti. È ciò che fa vedere a ogni espositore solo il suo stand (M2 - T14) | nuova |
| `attivo` | `boolean` |  | sì | Falso per un utente disattivato (predefinito true) | nuova |
| `creato_il` | `timestamptz` |  | sì | Quando è stato creato | nuova |
| `password_hash` | `text` |  | no | Impronta della password (bcrypt, con il codificatore di Spring Security): mai la password in chiaro. Obbligatoria per `staff` ed `espositore`, vuota per `amministratore` e `commerciale` | nuova |
| `deve_cambiare_password` | `boolean` |  | sì | Vero alla creazione: la password temporanea va cambiata al primo accesso (predefinito true) | nuova |

## 7. Qualità e quarantena

### qualita.regola

Una riga per regola di `docs/lavoro-svolto/M1/regole-di-qualita.md` (oggi 62, da `Q-BIG-01` a `Q-COM-18`). La
completa e la verifica M2 - T10.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | Codice della regola (`Q-VIS-01`) | colonna «Codice» di M1 - T4 |
| `fonte` | `text` | | sì | File e colonne a cui si applica | colonna «Fonte» di M1 - T4 |
| `condizione` | `text` | | sì | Quando la regola scatta | colonna «Condizione» di M1 - T4 |
| `trattamento` | `text` | | sì | `correggi`, `regola`, `regola_segnala`, `quarantena`, `esclusione` | colonna «Trattamento» di M1 - T4 |
| `motivo` | `text` | | no | Motivo scritto per l'ufficio, solo per `quarantena` ed `esclusione` | colonna «Motivo in quarantena» di M1 - T4 |
| `stato` | `text` | | sì | `ASSUNZIONE` o `IN ATTESA` | colonna «Stato» di M1 - T4 |
| `domanda` | `text` | | no | Domanda al cliente o al docente che la conferma (`C12`, `D7`) | colonna «Stato» di M1 - T4 |
| `attiva` | `boolean` | | sì | Falso se la regola viene tolta: la riga resta per lo storico | nuova |

### quarantena.riga_quarantena

Una tabella unica per tutte le fonti: è la coda delle anomalie (`GET /api/anomalie`, M4 - T6). Le righe «escluse»
sono righe di questa tabella con stato `esclusa` (decisione del 2/11, punto 7).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id` | `bigint` | PK | sì | Numero progressivo dell'anomalia (`id` di `GET /api/anomalie`) | nuova |
| `fonte` | `text` | UQ (`fonte`, `tabella_grezza`, `riga_grezza`, `parte`, `codice_regola`) | sì | Fonte della riga: il file senza estensione, con l'anno quando i file sono più d'uno (`biglietteria_2024`, `tornelli_2025`, `visite_stand_2025`; `commerciale`, `api`…). Dalla V009 fa parte della chiave unica | nuova |
| `tabella_grezza` | `text` | UQ (stessa) | sì | Tabella del grezzo da cui viene (`grezzo.visite_stand_2025`) | nuova |
| `riga_grezza` | `bigint` | UQ (stessa) | sì | `numero_riga` o `id_ricezione` della riga nel grezzo. In una tabella del grezzo che tiene più file (`grezzo.biglietteria`) il numero ricomincia da 1 in ogni file: il file lo dice `fonte` | nuova |
| `parte` | `text` | UQ (stessa) | no | Quale parte della riga è in quarantena quando non è tutta la riga: `acconto`, `saldo` (Q-COM-10…12), `aggancio` (Q-COM-06). Vuota = tutta la riga | nuova |
| `contenuto_grezzo` | `text` | | sì | La riga com'era nel file o nella chiamata (`P1-A02,2025-12-19,08:00,912`) | la riga del file |
| `codice_regola` | `text` | FK → `qualita.regola.codice`; UQ (stessa) | sì | Regola che l'ha mandata qui | nuova |
| `motivo` | `text` | | sì | Motivo in italiano per l'ufficio | `motivo` · `qualita.regola` |
| `proposta` | `text` | | no | Cosa propone il sistema («Escludere la riga.») | nuova |
| `stato` | `text` | | sì | `da_gestire` (predefinito), `corretta`, `esclusa` | nuova |
| `rilevata_il` | `timestamptz` | | sì | Quando la regola l'ha trovata | nuova |
| `gestita_da` | `integer` | FK → `accesso.utente.id_utente` | no | Chi l'ha gestita; vuoto se `da_gestire` | nuova |
| `gestita_il` | `timestamptz` | | no | Quando è stata gestita; vuoto se `da_gestire` | nuova |
| `nota` | `text` | | no | Cosa ha fatto l'ufficio | nuova |

### qualita.conteggio_regola

Aggiunta dalla V009 (M2 - T6, con il sì di Firas dell'8/11/2026). Per ogni fonte e per ogni regola, quante righe
l'adattatore ha visto, corretto e mandato in quarantena nell'ultimo caricamento. L'adattatore ricalcola le righe della
sua fonte a ogni lancio; la somma per il rapporto «anomalie trovate e gestite» è la vista di M2 - T16.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `fonte` | `text` | PK (`fonte`, `codice_regola`) | sì | Il file senza estensione, con l'anno (`biglietteria_2024`, `biglietteria_2025`). Lo stesso valore di `quarantena.riga_quarantena.fonte` | nuova |
| `codice_regola` | `text` | PK (stessa); FK → `qualita.regola.codice` | sì | Regola (`Q-BIG-07`) | nuova |
| `righe_viste` | `integer` | | sì | Righe del file per cui la condizione della regola è vera (la colonna «Righe osservate» di M1 - T4). Una riga conta in ogni regola che la riguarda | nuova |
| `righe_corrette` | `integer` | | sì | Fra le viste, quelle in cui la regola ha cambiato un valore o ha scritto una decisione nel pulito. Zero per le regole che confermano soltanto un valore (il prezzo già netto di `EARLY10`) | nuova |
| `righe_in_quarantena` | `integer` | | sì | Fra le viste, quelle mandate in quarantena da questa regola. Una riga in quarantena per più regole conta in ognuna, ma una volta sola nelle righe che mancano dal pulito | nuova |
| `calcolato_il` | `timestamptz` | | sì | Quando l'adattatore ha scritto il contatore (predefinito: adesso) | nuova |

Vincoli: `righe_viste`, `righe_corrette` e `righe_in_quarantena` non sono negativi, e `righe_corrette` più
`righe_in_quarantena` non supera `righe_viste` (`ck_conteggio_regola_valori`); `fonte` non è vuota
(`ck_conteggio_regola_fonte`). L'API (`ruolo_api`) la legge; `ruolo_analisi` no.

## 8. Prova inversa: ogni colonna dei file ha un posto

Per ogni file originale, dove va ogni colonna nel grezzo e, se si carica, nel pulito. Nessuna colonna resta senza posto.

### biglietteria_2024.csv e biglietteria_2025.csv (11 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `ID ordine` | `grezzo.biglietteria.id_ordine` | `pulito.ordine.id_ordine`, `pulito.biglietto.id_ordine` |
| `ID biglietto` | `grezzo.biglietteria.id_biglietto` | `pulito.biglietto.id_biglietto` |
| `Data acquisto` | `grezzo.biglietteria.data_acquisto` | `pulito.ordine.data_acquisto` |
| `Canale` | `grezzo.biglietteria.canale` | `pulito.ordine.canale` |
| `Tipo biglietto` | `grezzo.biglietteria.tipo_biglietto` | `pulito.biglietto.codice_tipo` (con `pulito.tipo_biglietto.nome` e `nome_2024`) |
| `Giorno valido` | `grezzo.biglietteria.giorno_valido` | `pulito.biglietto.giorno_valido` |
| `Prezzo` | `grezzo.biglietteria.prezzo` | `pulito.biglietto.prezzo_eur` |
| `Persone` | `grezzo.biglietteria.persone` | `pulito.biglietto.persone` |
| `Fascia eta titolare` | `grezzo.biglietteria.fascia_eta_titolare` | `pulito.biglietto.fascia_eta` |
| `Provincia` | `grezzo.biglietteria.provincia` | `pulito.biglietto.provincia` |
| `Codice sconto` | `grezzo.biglietteria.codice_sconto` | `pulito.ordine.codice_sconto` |

### tornelli_2024.csv (5 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `data` | `grezzo.tornelli_2024.data` | `pulito.ingresso.istante`, `pulito.ingresso.giorno` |
| `ora` | `grezzo.tornelli_2024.ora` | `pulito.ingresso.istante` |
| `varco` | `grezzo.tornelli_2024.varco` | `pulito.ingresso.codice_varco` (con `pulito.varco.nome_2024`) |
| `codice` | `grezzo.tornelli_2024.codice` | `pulito.ingresso.codice_biglietto` |
| `esito` | `grezzo.tornelli_2024.esito` | `pulito.ingresso.accettato` |

### tornelli_2025.csv (4 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `timestamp_utc` | `grezzo.tornelli_2025.istante_utc` | `pulito.ingresso.istante`, `pulito.ingresso.giorno` |
| `ticket_code` | `grezzo.tornelli_2025.codice_biglietto` | `pulito.ingresso.codice_biglietto` |
| `gate_id` | `grezzo.tornelli_2025.codice_varco` | `pulito.ingresso.codice_varco` |
| `result` | `grezzo.tornelli_2025.esito` | `pulito.ingresso.accettato` |

### visite_stand_2025.csv (4 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `codice_stand` | `grezzo.visite_stand_2025.codice_stand` | `pulito.visita_oraria.codice_stand` |
| `data` | `grezzo.visite_stand_2025.data` | `pulito.visita_oraria.data` |
| `ora` | `grezzo.visite_stand_2025.ora` | `pulito.visita_oraria.ora` |
| `scansioni` | `grezzo.visite_stand_2025.scansioni` | `pulito.visita_oraria.scansioni` |

### contatti_stand_2025.csv (9 colonne)

Non si carica finché M2 - T15 non decide: nel pulito non c'è niente.

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_contatto` | `grezzo.contatti_stand_2025.id_contatto` | nessuno (M2 - T15) |
| `codice_stand` | `grezzo.contatti_stand_2025.codice_stand` | nessuno (M2 - T15) |
| `id_espositore` | `grezzo.contatti_stand_2025.id_espositore` | nessuno (M2 - T15) |
| `timestamp` | `grezzo.contatti_stand_2025.istante` | nessuno (M2 - T15) |
| `email` | `grezzo.contatti_stand_2025.email` | nessuno (M2 - T15) |
| `fascia_eta` | `grezzo.contatti_stand_2025.fascia_eta` | nessuno (M2 - T15) |
| `provincia` | `grezzo.contatti_stand_2025.provincia` | nessuno (M2 - T15) |
| `consenso_marketing` | `grezzo.contatti_stand_2025.consenso_marketing` | nessuno (M2 - T15) |
| `interesse` | `grezzo.contatti_stand_2025.interesse` | nessuno (M2 - T15) |

### ARCADE_Commerciale.xlsx, foglio Espositori (7 colonne)

Le colonne del commerciale hanno ora un nome: stanno nelle tabelle di `commerciale` descritte nel §5.

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_espositore` | `grezzo.espositori.id_espositore` | `commerciale.espositore.id_espositore` |
| `ragione_sociale` | `grezzo.espositori.ragione_sociale` | `commerciale.espositore` |
| `partita_iva` | `grezzo.espositori.partita_iva` | `commerciale.espositore.partita_iva` |
| `settore` | `grezzo.espositori.settore` | `commerciale.espositore` |
| `citta` | `grezzo.espositori.citta` | `commerciale.espositore` |
| `referente` | `grezzo.espositori.referente` | `commerciale.espositore` |
| `email_referente` | `grezzo.espositori.email_referente` | `commerciale.espositore` |

### ARCADE_Commerciale.xlsx, foglio Planimetria (6 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `codice_stand` | `grezzo.planimetria.codice_stand` | `commerciale.stand.codice_stand` |
| `padiglione` | `grezzo.planimetria.padiglione` | `commerciale.stand.codice_padiglione`, `pulito.padiglione.codice` |
| `nome_padiglione` | `grezzo.planimetria.nome_padiglione` | `pulito.padiglione.nome` |
| `mq` | `grezzo.planimetria.mq` | `commerciale.stand` |
| `posizione` | `grezzo.planimetria.posizione` | `commerciale.stand` |
| `attivo_dal` | `grezzo.planimetria.attivo_dal` | `commerciale.stand.attivo_dal` |

### ARCADE_Commerciale.xlsx, foglio Listino_2026 (6 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `codice` | `grezzo.listino_2026.codice` | `commerciale.voce_listino.codice` |
| `voce` | `grezzo.listino_2026.voce` | `commerciale.voce_listino` |
| `unita` | `grezzo.listino_2026.unita` | `commerciale.voce_listino` |
| `prezzo_unitario_eur` | `grezzo.listino_2026.prezzo_unitario_eur` | `commerciale.voce_listino` |
| `disponibilita` | `grezzo.listino_2026.disponibilita` | `commerciale.voce_listino` |
| `note` | `grezzo.listino_2026.note` | `commerciale.voce_listino`; per `COND-PRELAZ` anche `pulito.edizione.scadenza_prelazione` |

### ARCADE_Commerciale.xlsx, foglio Contratti (15 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_contratto` | `grezzo.contratti.id_contratto` | `commerciale.contratto.id_contratto` |
| `edizione` | `grezzo.contratti.edizione` | `commerciale.contratto.edizione` |
| `id_espositore` | `grezzo.contratti.id_espositore` | `commerciale.contratto.id_espositore` (per il 2024 da `commerciale.aggancio_contratto_2024`) |
| `ragione_sociale` | `grezzo.contratti.ragione_sociale` | serve all'aggancio 2024 (M2 - T8); nel pulito si mostra il nome dell'anagrafica (Q-COM-07) |
| `partita_iva` | `grezzo.contratti.partita_iva` | `commerciale.contratto`; per il 2024 dall'anagrafica (Q-COM-03) |
| `codice_stand` | `grezzo.contratti.codice_stand` | `commerciale.contratto.codice_stand` |
| `data_firma` | `grezzo.contratti.data_firma` | `commerciale.contratto` |
| `imponibile_listino_eur` | `grezzo.contratti.imponibile_listino_eur` | `commerciale.contratto` |
| `sconto_pct` | `grezzo.contratti.sconto_pct` | `commerciale.contratto` |
| `imponibile_eur` | `grezzo.contratti.imponibile_eur` | `commerciale.contratto` |
| `acconto_scadenza` | `grezzo.contratti.acconto_scadenza` | `commerciale.pagamento` riga `acconto` |
| `acconto_pagato_il` | `grezzo.contratti.acconto_pagato_il` | `commerciale.pagamento` riga `acconto` |
| `saldo_scadenza` | `grezzo.contratti.saldo_scadenza` | `commerciale.pagamento` riga `saldo` |
| `saldo_pagato_il` | `grezzo.contratti.saldo_pagato_il` | `commerciale.pagamento` riga `saldo` |
| `rinnovo` | `grezzo.contratti.rinnovo` | `commerciale.contratto` |

### ARCADE_Commerciale.xlsx, foglio Righe_contratto (7 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_contratto` | `grezzo.righe_contratto.id_contratto` | `commerciale.riga_contratto.id_contratto` |
| `riga` | `grezzo.righe_contratto.riga` | `commerciale.riga_contratto.riga` |
| `codice_voce` | `grezzo.righe_contratto.codice_voce` | `commerciale.riga_contratto.codice_voce` |
| `descrizione` | `grezzo.righe_contratto.descrizione` | `commerciale.riga_contratto` |
| `quantita` | `grezzo.righe_contratto.quantita` | `commerciale.riga_contratto` |
| `prezzo_unitario_eur` | `grezzo.righe_contratto.prezzo_unitario_eur` | `commerciale.riga_contratto` |
| `importo_eur` | `grezzo.righe_contratto.importo_eur` | `commerciale.riga_contratto` |

### ARCADE_Commerciale.xlsx, foglio LEGGIMI (2 colonne)

Il foglio non contiene dati: descrive gli altri cinque. Si copia nel grezzo come tutto il resto, ma non va nel pulito.

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `Foglio` | `grezzo.leggimi_commerciale.foglio` | nessuno: è una descrizione, non un dato |
| `Contenuto` | `grezzo.leggimi_commerciale.contenuto` | nessuno: è una descrizione, non un dato |

## M2 - T3 · Lo schema in SQL

### Cosa ho fatto

- Ho scritto lo schema v0 in sette migrazioni (`db/migrazioni/V001` … `V007`): 7 schemi, 34 tabelle e la vista `pulito.visite_per_ora`, con 34 chiavi primarie, 32 chiavi esterne, 12 vincoli di unicità, 104 `CHECK`, 19 indici e un `COMMENT ON` in italiano per ogni tabella.
- Le tabelle commerciali (§5) hanno le colonne di M2 - T2; l'accesso (§6) ha `password_hash` e `deve_cambiare_password` come da decisione del 3/11.
- Ho aggiunto `db/docker-compose.yml` (PostgreSQL 18, ascolta solo su `127.0.0.1`), `db/.env.example`, `db/applica.sh` (applica le migrazioni in ordine, ognuna in una transazione), `db/da-zero.sh` e `db/LEGGIMI.md`. `db/.env` è nel `.gitignore`.
- I due ruoli del database sono in `V007`: `ruolo_analisi` (solo `SELECT` sullo schema `kpi`, anche per le viste future) e `ruolo_api` (`SELECT` ovunque; `INSERT` nelle tabelle che l'API riceve; `INSERT` e `UPDATE` sul commerciale; `UPDATE` della sola password in `accesso.utente`). Le password arrivano da `db/.env`.
- Ho aggiornato questo dizionario: §5 e §6 con tutte le colonne, §4 con la vista scritta, §8 con i nomi veri delle colonne commerciali.

### Come l'ho provato

| Controllo | Esito |
|---|---|
| Tutte le migrazioni su un database vuoto, un comando | Sì, nessun errore: 34 tabelle e 1 vista |
| Due ricreazioni da zero, `pg_dump --schema-only` prima e dopo | Identiche (4.189 righe). `pg_dump` scrive una riga `\restrict` con un valore a caso a ogni esecuzione: `db/prove/schema-uguale.sh` la ignora |
| Un contratto doppio per lo stesso stand e la stessa edizione | Fallisce per `uq_contratto_edizione_stand`; un preventivo annullato non tiene occupato lo stand |
| Sconto del 25% | Fallisce per `ck_contratto_sconto`; il 20% è accettato |
| `staff` o `espositore` senza `password_hash` | Fallisce; `commerciale` e `amministratore` senza password sono accettati |
| Il caso `C2025-0120` (acconto che scade dopo il saldo) | Accettato: nessun `CHECK` sull'ordine delle scadenze |
| Altri vincoli | Listino, biglietti, ingressi, visite, quarantena, tipi dei dati e permessi dei due ruoli: 71 prove in `db/prove/vincoli.sql`, ognuna controlla anche **quale** vincolo scatta. Esito finale: «TUTTE LE PROVE SONO RIUSCITE» |
| Il database dopo le prove è vuoto | Sì: la prova gira in una transazione annullata |
| Dizionario contro database: stesse tabelle, stesse colonne, stessi tipi | 35 tabelle e 282 colonne, 0 errori. Controllato con uno script (fuori dal repository) che legge `information_schema`; con una colonna rinominata nel dizionario segnala 2 errori e esce con 1 |
| Nel repository non ci sono password | `.env.example` ha solo `cambiami`; `db/.env` è ignorato |
| Documentazione ufficiale | Versione 18.6 stabile (pagina delle versioni di PostgreSQL, novembre 2026); `\getenv`, `\gexec`, `--single-transaction` e `ON_ERROR_STOP` di `psql`; `docker compose up --wait` e `down -v` |

**Cosa non ho potuto provare.** Non c'è Docker in questo ambiente e Docker Hub non si raggiunge: le prove sono state fatte su PostgreSQL 16.15 installato nel sistema, con gli stessi file. Non sono state provate su Docker: `docker-compose.yml`, `applica.sh` nel modo normale e `da-zero.sh`, e neppure la 18 (le funzioni usate sono tutte della 15 o successive). `applica.sh` è stato provato con la variabile `ARCADE_PSQL`, che sostituisce `docker compose exec`. Va rifatta la prova sul computer di chi ha Docker: `bash db/prove/schema-uguale.sh`, poi `prove/vincoli.sql`.

### Cosa ho deciso

1. **Script `psql`, non Flyway.** Le migrazioni sono file `V001__…` che anche Flyway sa leggere, ma le password dei ruoli vengono dall'ambiente con `\getenv` e non c'è niente da installare. Se M3 sceglie Flyway, i file non cambiano.
2. **Il cappio fra gli schemi si scioglie con `ALTER TABLE`.** Visite e commerciale, contratti e utenti, quarantena e utenti si richiamano a vicenda: la chiave esterna si aggiunge nella migrazione dell'area che nasce dopo (`V005`, `V006`).
3. **`pulito.ingresso` richiama il varco con una chiave esterna composta** (`codice_varco`, `codice_padiglione`), così il padiglione dell'ingresso non può contraddire il varco.
4. **Un contratto per stand ed edizione** è un indice univoco parziale (`WHERE stato <> 'annullato'`): un contratto annullato libera lo stand.
5. **`partita_iva` dell'espositore è facoltativa** (M2 - T2) ma, se c'è, è di 11 cifre e unica.
6. **Nessuna riga nelle tabelle**, nemmeno i quattro ruoli di `accesso.ruolo` o le 62 regole di `qualita.regola`: la task chiede solo struttura. Le regole di qualità le inserisce M2 - T10; i quattro ruoli di `accesso.ruolo` una migrazione nuova di M2 - T4 (decisione del 4/11).
7. **Grant dell'API proposti da me**, dalla matrice ruolo × dato e dall'elenco delle operazioni (M1 - T5): vanno guardati al SAL 1.
8. **Tolleranza di 0,005 € nel ricalcolo del contratto** (imponibile = listino × (1 − sconto)): Excel e PostgreSQL possono arrotondare in modo diverso un caso al centesimo.

### Cosa resta aperto

- **Quattro righe di `accesso.ruolo`**: non sono nelle migrazioni v0. Decisione del 4/11: le scrive M2 - T4 in una migrazione nuova, prima dei primi utenti (M2 - T14, M7 - T3, M8 - T11).
- **Ruolo `direzione`**: non è un ruolo (decisione del 4/11). La direzione guarda il report Power BI e non ha un utente nell'API; il modello ha quattro ruoli (M1 - T5) e la matrice è stata corretta.
- **Vincoli che guardano più tabelle** e quindi non sono in SQL, da mettere nell'API o in un controllo: lo stand deve essere attivo (`attivo_dal`) non dopo l'edizione del contratto (Q-COM-16); la somma delle sponsorizzazioni non supera la disponibilità del listino; un pagamento solo per un contratto firmato; acconto più saldo uguale all'imponibile; `giorno_valido` del biglietto compatibile con la validità del tipo.
- **Docker e PostgreSQL 18** non provati (vedi sopra).
- **Date e orari del congelamento** del 6/11: la v0 si discute al SAL 1 e si corregge in M2 - T4.
- **Decisioni IN ATTESA del cliente** che cambiano colonne o vincoli: C2 (capienza dei padiglioni), C3 (date 2026), C6 (prelazione), C8 (limite vendite), C11, C12.

## M2 - T4 · Schema v1

Scritto il 6/11/2026 da Firas Yousfi. Lo schema v1 è lo schema v0 (V001–V007) più `db/migrazioni/V008__correzioni_v1.sql`. Dal 6/11 è congelato: si cambia solo con una migrazione nuova e il sì di Firas (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`). Il resoconto è in `docs/lavoro-svolto/M2/congelamento-schema-v1.md`. Il testo della sezione «M2 - T3» sopra è lo storico di M2 - T3: dove dice altro (le quattro righe di `accesso.ruolo` «non nelle migrazioni», `persone_contate` uguale a `persone` del biglietto, «Date e orari del congelamento»), vale questa sezione.

### Cosa cambia rispetto a v0

| Dove | Cosa | Da dove viene |
|---|---|---|
| `pulito.ingresso` | Il vincolo `ck_ingresso_persone` ora dice che `persone_contate` è 1 per `ingresso` e `componente_gruppo` e 0 per gli altri tipi di passaggio. Prima era `persone` del biglietto per l'`ingresso` (Family = 4) e 0 per `componente_gruppo` | Scelta di Firas del 5/11: ogni lettura valida ai varchi è una persona |
| `pulito.edizione` | Quattro colonne nuove: `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0,10), `soglia_avviso_presenze` (0,90), `aliquota_iva` (0,22, da confermare). Sono obbligatorie e hanno il valore predefinito tra parentesi, con un vincolo sull'intervallo ciascuna | Risposte del cliente del 5/11 (sconti, preventivo, avviso, IVA) |
| `commerciale.contratto` | Colonna `creato_il` (`timestamptz`, può restare vuota, nessun valore predefinito) | Validità di 30 giorni del preventivo, 5/11 |
| `commerciale.aggancio_contratto_2024` | `ck_aggancio_metodo` ammette anche `conferma_cliente` | I tre contratti 2024 che il cliente ha collegato (5/11) |
| `pulito.padiglione` | Nessuna modifica di schema: cambia solo il commento di `capienza`. I valori provvisori (P1 14.000, P2 4.200, P3 2.300) sono dati | Decisione del 6/11 |
| `accesso.ruolo` | Quattro righe: `amministratore`, `commerciale`, `staff`, `espositore`, con la descrizione scritta nel §6 | Decisione del 4/11 |
| Disdetta | Nessuna colonna: è fuori dalla prima versione | Risposte del cliente, 5/11 |

### Cosa non è nella migrazione, perché è un dato

`pulito.edizione` e `pulito.padiglione` nascono vuote e le righe le scrivono gli adattatori. I valori che spettano a quel caricamento (M2 - T9) sono: per il 2026 `date_confermate` vero e `data_limite_vendite` 3/12/2026 (apertura meno 15 giorni); per i padiglioni `capienza` 14.000 (P1), 4.200 (P2), 2.300 (P3).

### I numeri dello schema v1

Contati sul database ricreato da zero: 34 tabelle e una vista in sette schemi, 280 colonne nelle tabelle (287 con le 7 della vista), 34 chiavi primarie, 32 chiavi esterne, 12 vincoli di unicità e 108 `CHECK`. Nel v0 erano 275 colonne (282 con la vista) e 104 `CHECK`; chiavi primarie, esterne e di unicità non cambiano. Il controllo «dizionario contro database» (tabelle, colonne, tipi, ordine e obbligatorietà) dà 0 errori.

## M2 - T6 · V009

Scritta l'8/11/2026 per l'adattatore della biglietteria, con il sì di Firas (`docs/decisioni/2026-11-08-contatori-e-chiave-di-quarantena.md`). Aggiunge allo schema v1 due cose, in `db/migrazioni/V009__contatori_e_chiave_quarantena.sql`:

| Dove | Cosa | Perché |
|---|---|---|
| `qualita.conteggio_regola` | Tabella nuova (§7): per fonte e regola, righe viste, corrette e in quarantena | La task chiede un contatore per regola e M2 - T16 lo somma nel rapporto; nello schema v1 non c'era dove scriverlo |
| `quarantena.riga_quarantena` | La chiave unica `uq_riga_quarantena_riga_parte_regola` diventa `uq_riga_quarantena_fonte_riga_parte_regola`: comprende anche `fonte` | `grezzo.biglietteria` tiene due file con gli stessi numeri di riga: senza la fonte la riga 5 del 2024 e la riga 5 del 2025, in quarantena per la stessa regola, si scontravano (provato: con la chiave vecchia il secondo inserimento dà «duplicate key») |

Numeri dello schema con la V009, contati sul database ricreato da zero: 35 tabelle e una vista in sette schemi, 286 colonne nelle tabelle, 35 chiavi primarie, 33 chiavi esterne, 12 vincoli di unicità e 110 `CHECK` (la nuova tabella porta una chiave primaria, una chiave esterna e due `CHECK`; la chiave unica della quarantena cambia ma resta una). Colonne della nuova tabella controllate contro `information_schema`: sei, con tipo e obbligatorietà del §7.

## M2 - T12 · V012

Scritta il 18/11/2026 per l'adattatore delle visite e dei contatti 2025, in `db/migrazioni/V012__contatti_2025_e_stand_senza_dati.sql`. Le due tabelle dei contatti e il testo delle regole Q-CON sono la scelta B del 16/11 con il sì di Firas (`docs/decisioni/2026-11-16-contatti-2025.md`, che la chiama `V011`: `V011` c'era già, viste KPI di M2 - T11). La vista `kpi.stand_senza_dati` la chiede la task M2 - T12 e l'ha confermata Firas il 18/11/2026.

| Dove | Cosa | Perché |
|---|---|---|
| `grezzo.contatti_2025` | Tabella nuova: il file dei contatti senza la colonna `email` | L'e-mail non entra mai nel database (scelta B). `grezzo.contatti_stand_2025` di V002, che ha `email`, resta vuota e non si usa |
| `pulito.contatto` | Tabella nuova: i contatti utilizzabili, con `primo_contatto_in_fiera` | Costo per contatto per stand sulle 1.684 righe; le 1.666 persone diverse sono il totale della fiera |
| `qualita.regola` | Q-CON-01 non più attiva; Q-CON-02 e Q-CON-03 in quarantena con il motivo; Q-CON-04 con `primo_contatto_in_fiera` | Nota del 16/11 in `docs/lavoro-svolto/M1/regole-di-qualita.md` |
| `kpi.stand_senza_dati` | Vista nuova: gli stand venduti senza nessuna visita reale, «nessun dato» | Q-VIS-03: nessun dato non vuol dire zero visite |

### grezzo.contatti_2025

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `file_origine` | `text` | PK | sì | File da cui arriva la riga | nuova |
| `numero_riga` | `integer` | PK | sì | Riga nel file, 1 = prima riga di dati | nuova |
| `caricato_il` | `timestamptz` | | sì | Istante del caricamento | nuova |
| `id_contatto` | `text` | | sì | Codice del contatto | `id_contatto` · `contatti_stand_2025.csv` |
| `codice_stand` | `text` | | sì | Stand che ha raccolto il contatto | `codice_stand` · `contatti_stand_2025.csv` |
| `id_espositore` | `text` | | sì | Espositore dello stand | `id_espositore` · `contatti_stand_2025.csv` |
| `istante` | `text` | | sì | `aaaa-mm-gg hh:mm` in ora italiana, come nel file | `timestamp` · `contatti_stand_2025.csv` |
| `fascia_eta` | `text` | | sì | Fascia d'età | `fascia_eta` · `contatti_stand_2025.csv` |
| `provincia` | `text` | | sì | Provincia | `provincia` · `contatti_stand_2025.csv` |
| `consenso_marketing` | `text` | | sì | `SI` oppure vuoto | `consenso_marketing` · `contatti_stand_2025.csv` |
| `interesse` | `text` | | sì | Interesse dichiarato | `interesse` · `contatti_stand_2025.csv` |

La colonna `email` del file non ha un posto, di proposito: lo script la usa solo in memoria.

### pulito.contatto

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_contatto` | `text` | PK | sì | Codice del contatto | `id_contatto` · `grezzo.contatti_2025` |
| `edizione` | `smallint` | FK → `pulito.edizione.anno`; UQ (`edizione`, `numero_riga`) | sì | Edizione | nuova (dal nome del file: 2025) |
| `codice_stand` | `text` | FK → `commerciale.stand.codice_stand` | sì | Stand che ha raccolto il contatto | `codice_stand` · `grezzo.contatti_2025` |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | sì | Espositore dello stand | `id_espositore` · `grezzo.contatti_2025` |
| `istante` | `timestamptz` | | sì | Istante del contatto, dal fuso Europe/Rome | `istante` · `grezzo.contatti_2025` |
| `fascia_eta` | `text` | | sì | Fascia d'età, mai `14-17` (`ck_contatto_fascia`) | `fascia_eta` · `grezzo.contatti_2025` |
| `provincia` | `text` | | sì | Provincia | `provincia` · `grezzo.contatti_2025` |
| `interesse` | `text` | | sì | Interesse dichiarato | `interesse` · `grezzo.contatti_2025` |
| `primo_contatto_in_fiera` | `boolean` | | sì | Sì sul primo contatto utilizzabile in ordine di tempo di ogni persona (stessa e-mail senza differenze di maiuscole), no sugli altri (Q-CON-04) | nuova (dall'e-mail del file, in memoria) |
| `numero_riga` | `integer` | UQ (`edizione`, `numero_riga`) | sì | Riga del grezzo da cui viene | `numero_riga` · `grezzo.contatti_2025` |

Il consenso non ha una colonna: nel pulito c'è solo chi ha `SI` (gli altri sono in quarantena, Q-CON-02).

### kpi.stand_senza_dati (vista)

| Colonna | Tipo PostgreSQL | Descrizione | Da dove |
|---|---|---|---|
| `edizione` | `smallint` | Edizione | `commerciale.contratto.edizione` |
| `codice_stand` | `text` | Stand venduto senza visite | `commerciale.contratto.codice_stand` |
| `padiglione` | `text` | Padiglione dello stand | `commerciale.stand.codice_padiglione` |
| `nome_padiglione` | `text` | Nome del padiglione | `pulito.padiglione.nome` |
| `id_contratto` | `text` | Contratto firmato dello stand | `commerciale.contratto.id_contratto` |
| `id_espositore` | `text` | Espositore | `commerciale.contratto.id_espositore` |
| `visite` | `text` | Sempre `nessun dato`, mai 0 | nuova |

Uno stand è venduto se ha un contratto `firmato` nell'edizione; è senza dati se in `pulito.visite_per_ora` non ha nessuna riga con `origine = 'reale'`. Contano solo le edizioni con almeno una visita reale: nel 2024 gli scanner non c'erano (risposta del cliente del 5/11) e un'edizione non ancora cominciata non ha dati per nessuno.

Numeri dello schema con la V012, contati sul database ricreato da zero il 18/11/2026: 37 tabelle e 7 viste in sette schemi, 307 colonne nelle tabelle, 37 chiavi primarie, 36 chiavi esterne, 13 vincoli di unicità e 114 `CHECK`. Rispetto alla V009: due tabelle (11 + 10 colonne), due chiavi primarie, tre chiavi esterne, un vincolo di unicità e quattro `CHECK`; le viste in più sono quella di V010, le quattro di V011 e questa.

## M2 - T16 · V013

Scritta il 18/11/2026 per il rapporto di qualità dei dati, in `db/migrazioni/V013__rapporto_qualita_e_rinnovi.sql`. Tre viste, nessuna tabella: i dati non cambiano. `kpi.rinnovi` ha il sì di Firas nella decisione del 2/11 (`docs/decisioni/2026-11-02-correzioni-dopo-la-seconda-analisi.md`, punto 4); **`qualita.riepilogo_fonti` e `qualita.rapporto` aspettano il sì di Firas** (le chiede la task M2 - T16). Definizioni e prove: `docs/lavoro-svolto/M2/rapporto-qualita.md` e `docs/lavoro-svolto/M2/vista-rinnovi.md`.

### qualita.riepilogo_fonti (vista)

| Colonna | Tipo PostgreSQL | Descrizione |
|---|---|---|
| `ordine` | `integer` | Ordine della riga nel rapporto |
| `fonte` | `text` | Fonte, come in `quarantena.riga_quarantena.fonte` e `qualita.conteggio_regola.fonte` |
| `oggetto` | `text` | Che cosa si conta (biglietti venduti, letture ai varchi, contratti, pagamenti…) |
| `prefisso_regole` | `text` | Le regole della fonte (`Q-BIG-`, `Q-TOR-`, `Q-VIS-`, `Q-CON-`, `Q-COM-`) |
| `principale` | `boolean` | Vero sulla riga della fonte che dà il prima e dopo a `qualita.rapporto` |
| `tabella_grezza` | `text` | Tabella del grezzo |
| `righe_grezze` | `integer` | Prima: righe del file |
| `righe_pulite` | `integer` | Dopo: righe nel pulito (per il commerciale solo quelle che vengono dal file) |
| `righe_in_quarantena` | `integer` | Righe (o parti di contratto) in quarantena, ognuna una volta |
| `voci_in_quarantena` | `integer` | Voci di quarantena (una per regola) |
| `righe_escluse` | `integer` | Righe in quarantena con stato `esclusa` |
| `voci_da_gestire` | `integer` | Voci con stato `da_gestire` |
| `torna` | `boolean` | Grezzo = pulito + quarantena |

### qualita.rapporto (vista)

| Colonna | Tipo PostgreSQL | Descrizione |
|---|---|---|
| `fonte` | `text` | Fonte |
| `codice_regola` | `text` | Regola (`qualita.regola.codice`) |
| `descrizione` | `text` | La condizione della regola, senza il trattamento |
| `trattamento` | `text` | Come in `qualita.regola` |
| `motivo` | `text` | Motivo della quarantena, se la regola ci manda |
| `attiva` | `boolean` | Come in `qualita.regola` |
| `contata` | `boolean` | Falso se l'adattatore non scrive il contatore della regola |
| `righe_viste`, `righe_corrette`, `righe_in_quarantena` | `integer` | I contatori di `qualita.conteggio_regola` (0 se non contata) |
| `voci_da_gestire`, `voci_corrette_ufficio`, `voci_escluse` | `integer` | Voci di quarantena della regola per stato |
| `prima`, `dopo` | `integer` | Righe grezze e pulite della fonte (riga `principale` del riepilogo) |

### kpi.rinnovi (vista)

| Colonna | Tipo PostgreSQL | Descrizione |
|---|---|---|
| `edizione`, `edizione_precedente` | `smallint` | La coppia di edizioni consecutive, tutte e due concluse |
| `id_espositore` | `text` | Espositore (per i contratti 2024 anche dall'aggancio di M2 - T8) |
| `stato` | `text` | `tornato`, `perso` o `nuovo` |
| `contratto_precedente`, `valore_precedente_eur` | `text`, `numeric` | Contratto e imponibile nell'edizione prima |
| `contratto`, `valore_eur` | `text`, `numeric` | Contratto e imponibile nell'edizione dopo |
| `rinnovo_dichiarato` | `boolean` | Il `rinnovo` scritto sul contratto dopo |
| `rinnovo_coerente` | `boolean` | Falso se il `rinnovo` dichiarato non corrisponde allo stato |

Numeri dello schema con la V013, contati sul database ricreato da zero il 18/11/2026: 37 tabelle e 10 viste in sette schemi; tabelle, colonne delle tabelle e vincoli come con la V012 (307 colonne, 37 chiavi primarie, 36 chiavi esterne, 13 vincoli di unicità, 114 `CHECK`).
