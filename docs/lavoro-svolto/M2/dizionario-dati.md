# M2 - T1 · Dizionario dati v0

Autore: Alessio Bonina (BID) · fatto il 2/11/2026 · ramo `m2-t1-diagramma-er-e-dizionario-dati-v0`

Il dizionario del modello dati condiviso di ARCADE Milano: ogni tabella, ogni colonna, il tipo PostgreSQL, la chiave,
se è obbligatoria, cosa vuol dire e da quale colonna di quale file del cliente arriva. I diagrammi, le scelte e le
prove sono in `docs/lavoro-svolto/M2/diagramma-er.md`. È la versione v0: lo schema SQL lo scrive M2 - T3 (5/11) e
si congela in M2 - T4 (6/11).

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
`Giorno valido`: 19, 20 e 21/12/2025). Quelle del 2026 (18–20/12/2026) vengono dal brief e sono da confermare (C3).
La scadenza del saldo non si salva: è `primo_giorno` meno 30 giorni (M1 - T5, `GET /api/listino`).

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `anno` | `smallint` | PK | sì | Anno dell'edizione: 2024, 2025, 2026 | nuova (è il valore di `edizione` del foglio `Contratti`) |
| `primo_giorno` | `date` | | sì | Primo giorno di fiera | nuova |
| `ultimo_giorno` | `date` | | sì | Ultimo giorno di fiera (`primo_giorno` ≤ `ultimo_giorno`) | nuova |
| `date_confermate` | `boolean` | | sì | Falso finché il cliente non conferma le date (2026: C3) | nuova |
| `data_limite_vendite` | `date` | | no | Oltre questa data non si firma più un contratto; vuota finché il cliente non risponde (C8, IN ATTESA) | nuova |
| `scadenza_prelazione` | `date` | | no | Fine della prelazione sullo stesso stand per l'edizione (2026: 31/03/2026, C6 IN ATTESA) | `note` della voce `COND-PRELAZ` · foglio `Listino_2026` |

### pulito.padiglione

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | `P1`, `P2`, `P3` | `padiglione` · foglio `Planimetria` |
| `nome` | `text` | | sì | Nome del padiglione (`Console & PC`…) | `nome_padiglione` · foglio `Planimetria` |
| `capienza` | `integer` | | no | Persone ammesse insieme nel padiglione; vuota finché il cliente non risponde (C2, M2 - T5) | nuova |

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
| `persone_contate` | `smallint` | | sì | Persone che la lettura porta nelle presenze: `persone` del biglietto per l'`ingresso` (Family = 4), 0 per tutti gli altri tipi di passaggio | nuova |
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
mostra «per ora» in tutti e due i casi) e le viste KPI. Si scrive con lo schema in M2 - T3.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice_stand` | `text` | | sì | Stand | dalle due tabelle |
| `edizione` | `smallint` | | sì | Edizione | dalle due tabelle |
| `data` | `date` | | sì | Giorno | dalle due tabelle |
| `ora` | `time` | | sì | Inizio dell'ora | dalle due tabelle |
| `visite` | `integer` | | sì | Scansioni nell'ora | `scansioni` oppure conteggio delle righe |
| `granularita` | `text` | | sì | `ora` (dato nato orario, 2025) oppure `scansione` (dato nato per scansione, dal 2026): dice che i due insiemi non si confrontano senza una regola (Q-VIS-06) | nuova |
| `origine` | `text` | | sì | `reale` o `simulatore` | dalle due tabelle |

## 5. Commerciale (solo nomi e chiavi)

Le colonne di queste tabelle le descrive Andrea Asselle in M2 - T2 (`docs/lavoro-svolto/M2/tabelle-commerciali.md`) e
si uniscono qui in M2 - T3. Qui ci sono solo le chiavi, perché le tabelle della fiera e dell'accesso le richiamano.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `commerciale.espositore.id_espositore` | `text` | PK | sì | Codice dell'espositore (`ESP001`) | `id_espositore` · foglio `Espositori` |
| `commerciale.espositore.partita_iva` | `text` | UQ | sì | Partita IVA: unica nei 135 espositori | `partita_iva` · foglio `Espositori` |
| `commerciale.stand.codice_stand` | `text` | PK | sì | Codice dello stand | `codice_stand` · foglio `Planimetria` |
| `commerciale.stand.codice_padiglione` | `text` | FK → `pulito.padiglione.codice` | sì | Padiglione dello stand | `padiglione` · foglio `Planimetria` |
| `commerciale.stand.attivo_dal` | `smallint` | FK → `pulito.edizione.anno` | sì | Prima edizione dello stand | `attivo_dal` · foglio `Planimetria` |
| `commerciale.voce_listino.edizione` | `smallint` | PK; FK → `pulito.edizione.anno` | sì | Edizione del listino (oggi solo 2026). Chiave proposta, da confermare in M2 - T2 | nuova |
| `commerciale.voce_listino.codice` | `text` | PK | sì | Codice della voce (`SPAZIO-P1`…) | `codice` · foglio `Listino_2026` |
| `commerciale.contratto.id_contratto` | `text` | PK | sì | Codice del contratto; il preventivo è un contratto in uno stato (M1 - T5) | `id_contratto` · foglio `Contratti` |
| `commerciale.contratto.edizione` | `smallint` | FK → `pulito.edizione.anno`; UQ (`edizione`, `codice_stand`) | sì | Edizione | `edizione` · foglio `Contratti` |
| `commerciale.contratto.codice_stand` | `text` | FK → `commerciale.stand.codice_stand`; UQ (`edizione`, `codice_stand`) | sì | Stand: un solo contratto per stand ed edizione | `codice_stand` · foglio `Contratti` |
| `commerciale.contratto.id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | no | Espositore; vuoto finché un contratto 2024 non è agganciato (M2 - T8) | `id_espositore` · foglio `Contratti` |
| `commerciale.contratto.chiusore` | `integer` | FK → `accesso.utente.id_utente` | no | Chi ha chiuso la vendita (un campo, non un ruolo); vuoto per i contratti 2024 e 2025 | nuova |
| `commerciale.riga_contratto.id_contratto` | `text` | PK; FK → `commerciale.contratto.id_contratto` | sì | Contratto della riga | `id_contratto` · foglio `Righe_contratto` |
| `commerciale.riga_contratto.riga` | `smallint` | PK | sì | Numero della riga nel contratto | `riga` · foglio `Righe_contratto` |
| `commerciale.riga_contratto.codice_voce` | `text` | | sì | Codice del listino, ricavato per `SPAZIO` e `MAGG` (Q-COM-08, Q-COM-09). Il collegamento a `voce_listino` lo decide M2 - T2: il listino esiste solo per il 2026 | `codice_voce` · foglio `Righe_contratto` |
| `commerciale.pagamento.id_contratto` | `text` | PK; FK → `commerciale.contratto.id_contratto` | sì | Contratto del pagamento | nuova (da `Contratti`) |
| `commerciale.pagamento.tipo` | `text` | PK | sì | `acconto` o `saldo`: una riga ciascuno | nuova (dalle colonne `acconto_…` e `saldo_…` di `Contratti`) |
| `commerciale.prelazione.edizione` | `smallint` | PK; FK → `pulito.edizione.anno` | sì | Edizione per cui vale la prelazione (C6, IN ATTESA). Chiave proposta, da confermare in M2 - T2 | nuova |
| `commerciale.prelazione.codice_stand` | `text` | PK; FK → `commerciale.stand.codice_stand` | sì | Stand in prelazione | nuova |
| `commerciale.prelazione.id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | sì | Espositore che ha la prelazione | nuova |

### commerciale.aggancio_contratto_2024

Il collegamento fra gli 88 contratti 2024 (senza `id_espositore` né `partita_iva`) e l'anagrafica, che si costruisce
in M2 - T8. Sta in una tabella a sé così si vede come è stato fatto ogni aggancio, e il contratto non va mai in
quarantena (Q-COM-06): finisce in quarantena solo il collegamento.

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_contratto` | `text` | PK; FK → `commerciale.contratto.id_contratto` | sì | Contratto 2024 | `id_contratto` · foglio `Contratti` |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | no | Espositore trovato; vuoto se «da collegare» | nuova |
| `metodo` | `text` | | sì | `nome_uguale` (Q-COM-04), `senza_forma_giuridica` (Q-COM-05), `stesso_stand_2025` (decisione del 2/11, punto 5), `da_collegare` (Q-COM-06) | nuova |
| `codice_regola` | `text` | FK → `qualita.regola.codice` | sì | Regola che ha deciso l'aggancio | nuova |
| `verificato` | `boolean` | | sì | Vero se è nel campione verificato a mano (M2 - T8) | nuova |

## 6. Accesso

I ruoli sono i quattro di M1 - T5 (`amministratore`, `commerciale`, `staff`, `espositore`). La matrice ruolo × dato
(M1 - T3) è ancora in lavorazione e può cambiarli. Come si autenticano staff ed espositori sul web lo decide M7 - T1:
qui non ci sono colonne per password o chiavi.

### accesso.ruolo

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `codice` | `text` | PK | sì | `amministratore`, `commerciale`, `staff`, `espositore` | nuova |
| `descrizione` | `text` | | sì | Cosa fa il ruolo | nuova |

### accesso.utente

| Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file |
|---|---|---|---|---|---|
| `id_utente` | `integer` | PK | sì | Numero progressivo dell'utente | nuova |
| `email` | `text` | UQ | sì | Email dell'utente, in minuscolo: è quella dell'header `X-Utente-Email` con cui il connector dice chi è (M1 - T5) | nuova |
| `nome` | `text` | | sì | Nome da mostrare | nuova |
| `codice_ruolo` | `text` | FK → `accesso.ruolo.codice` | sì | Ruolo: lo decide l'API da qui, mai l'app | nuova |
| `id_espositore` | `text` | FK → `commerciale.espositore.id_espositore` | no | Espositore dell'utente: obbligatorio se il ruolo è `espositore`, vuoto altrimenti. È ciò che fa vedere a ogni espositore solo il suo stand (M2 - T14) | nuova |
| `attivo` | `boolean` | | sì | Falso per un utente disattivato | nuova |
| `creato_il` | `timestamptz` | | sì | Quando è stato creato | nuova |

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
| `fonte` | `text` | | sì | Fonte della riga (`visite_stand_2025`, `tornelli_2025`, `commerciale`, `api`…) | nuova |
| `tabella_grezza` | `text` | UQ (`tabella_grezza`, `riga_grezza`, `parte`, `codice_regola`) | sì | Tabella del grezzo da cui viene (`grezzo.visite_stand_2025`) | nuova |
| `riga_grezza` | `bigint` | UQ (stessa) | sì | `numero_riga` o `id_ricezione` della riga nel grezzo | nuova |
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

Le colonne pulite del commerciale le scrive M2 - T2: «M2 - T2» vuol dire che la colonna va nella tabella indicata, con
il nome che decide M2 - T2.

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_espositore` | `grezzo.espositori.id_espositore` | `commerciale.espositore.id_espositore` |
| `ragione_sociale` | `grezzo.espositori.ragione_sociale` | `commerciale.espositore` (M2 - T2) |
| `partita_iva` | `grezzo.espositori.partita_iva` | `commerciale.espositore.partita_iva` |
| `settore` | `grezzo.espositori.settore` | `commerciale.espositore` (M2 - T2) |
| `citta` | `grezzo.espositori.citta` | `commerciale.espositore` (M2 - T2) |
| `referente` | `grezzo.espositori.referente` | `commerciale.espositore` (M2 - T2) |
| `email_referente` | `grezzo.espositori.email_referente` | `commerciale.espositore` (M2 - T2) |

### ARCADE_Commerciale.xlsx, foglio Planimetria (6 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `codice_stand` | `grezzo.planimetria.codice_stand` | `commerciale.stand.codice_stand` |
| `padiglione` | `grezzo.planimetria.padiglione` | `commerciale.stand.codice_padiglione`, `pulito.padiglione.codice` |
| `nome_padiglione` | `grezzo.planimetria.nome_padiglione` | `pulito.padiglione.nome` |
| `mq` | `grezzo.planimetria.mq` | `commerciale.stand` (M2 - T2) |
| `posizione` | `grezzo.planimetria.posizione` | `commerciale.stand` (M2 - T2) |
| `attivo_dal` | `grezzo.planimetria.attivo_dal` | `commerciale.stand.attivo_dal` |

### ARCADE_Commerciale.xlsx, foglio Listino_2026 (6 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `codice` | `grezzo.listino_2026.codice` | `commerciale.voce_listino.codice` |
| `voce` | `grezzo.listino_2026.voce` | `commerciale.voce_listino` (M2 - T2) |
| `unita` | `grezzo.listino_2026.unita` | `commerciale.voce_listino` (M2 - T2) |
| `prezzo_unitario_eur` | `grezzo.listino_2026.prezzo_unitario_eur` | `commerciale.voce_listino` (M2 - T2) |
| `disponibilita` | `grezzo.listino_2026.disponibilita` | `commerciale.voce_listino` (M2 - T2) |
| `note` | `grezzo.listino_2026.note` | `commerciale.voce_listino` (M2 - T2); per `COND-PRELAZ` anche `pulito.edizione.scadenza_prelazione` |

### ARCADE_Commerciale.xlsx, foglio Contratti (15 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_contratto` | `grezzo.contratti.id_contratto` | `commerciale.contratto.id_contratto` |
| `edizione` | `grezzo.contratti.edizione` | `commerciale.contratto.edizione` |
| `id_espositore` | `grezzo.contratti.id_espositore` | `commerciale.contratto.id_espositore` (per il 2024 da `commerciale.aggancio_contratto_2024`) |
| `ragione_sociale` | `grezzo.contratti.ragione_sociale` | serve all'aggancio 2024 (M2 - T8); nel pulito si mostra il nome dell'anagrafica (Q-COM-07) |
| `partita_iva` | `grezzo.contratti.partita_iva` | `commerciale.contratto` (M2 - T2); per il 2024 dall'anagrafica (Q-COM-03) |
| `codice_stand` | `grezzo.contratti.codice_stand` | `commerciale.contratto.codice_stand` |
| `data_firma` | `grezzo.contratti.data_firma` | `commerciale.contratto` (M2 - T2) |
| `imponibile_listino_eur` | `grezzo.contratti.imponibile_listino_eur` | `commerciale.contratto` (M2 - T2) |
| `sconto_pct` | `grezzo.contratti.sconto_pct` | `commerciale.contratto` (M2 - T2) |
| `imponibile_eur` | `grezzo.contratti.imponibile_eur` | `commerciale.contratto` (M2 - T2) |
| `acconto_scadenza` | `grezzo.contratti.acconto_scadenza` | `commerciale.pagamento` riga `acconto` (M2 - T2) |
| `acconto_pagato_il` | `grezzo.contratti.acconto_pagato_il` | `commerciale.pagamento` riga `acconto` (M2 - T2) |
| `saldo_scadenza` | `grezzo.contratti.saldo_scadenza` | `commerciale.pagamento` riga `saldo` (M2 - T2) |
| `saldo_pagato_il` | `grezzo.contratti.saldo_pagato_il` | `commerciale.pagamento` riga `saldo` (M2 - T2) |
| `rinnovo` | `grezzo.contratti.rinnovo` | `commerciale.contratto` (M2 - T2) |

### ARCADE_Commerciale.xlsx, foglio Righe_contratto (7 colonne)

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `id_contratto` | `grezzo.righe_contratto.id_contratto` | `commerciale.riga_contratto.id_contratto` |
| `riga` | `grezzo.righe_contratto.riga` | `commerciale.riga_contratto.riga` |
| `codice_voce` | `grezzo.righe_contratto.codice_voce` | `commerciale.riga_contratto.codice_voce` |
| `descrizione` | `grezzo.righe_contratto.descrizione` | `commerciale.riga_contratto` (M2 - T2) |
| `quantita` | `grezzo.righe_contratto.quantita` | `commerciale.riga_contratto` (M2 - T2) |
| `prezzo_unitario_eur` | `grezzo.righe_contratto.prezzo_unitario_eur` | `commerciale.riga_contratto` (M2 - T2) |
| `importo_eur` | `grezzo.righe_contratto.importo_eur` | `commerciale.riga_contratto` (M2 - T2) |

### ARCADE_Commerciale.xlsx, foglio LEGGIMI (2 colonne)

Il foglio non contiene dati: descrive gli altri cinque. Si copia nel grezzo come tutto il resto, ma non va nel pulito.

| Colonna del file | Grezzo | Pulito |
|---|---|---|
| `Foglio` | `grezzo.leggimi_commerciale.foglio` | nessuno: è una descrizione, non un dato |
| `Contenuto` | `grezzo.leggimi_commerciale.contenuto` | nessuno: è una descrizione, non un dato |
