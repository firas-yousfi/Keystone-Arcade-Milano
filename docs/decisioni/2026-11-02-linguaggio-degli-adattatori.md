# Linguaggio degli adattatori e del simulatore (M3 - T1)

Preparata il 2/11/2026 per Firas Yousfi. Stato: `[DECISO]` il 2/11/2026: Node.js (sezione «Scelta»). La scelta serviva **prima del 10/11**, la scadenza di M2 - T6 (biglietteria), la prima task che la usa. Nasce dalla decisione del 2/11 («il linguaggio degli adattatori si sceglie in M3 - T1», `docs/decisioni/2026-11-02-correzioni-dopo-la-seconda-analisi.md`, punto 3).

## 1. Cosa si sceglie

Un linguaggio solo, scelto una volta, per tutti gli adattatori e per il simulatore:

| Task | Cosa fa | Chi | Ore |
|---|---|---|---|
| M2 - T6 | Biglietteria 2024-25: grezzo, regole, pulito, quarantena | Vincenzo (BID) | 7 |
| M2 - T7 | Tornelli 2024-25: due formati, fuso orario, doppie letture | Vincenzo (BID) | 7 |
| M2 - T8 | Aggancio dei 88 contratti 2024 all'anagrafica | Albert (BAD) | 3 |
| M2 - T9 | Dati commerciali 2024-26 dall'xlsx | Andrea Comin (BAD) | 4 |
| M2 - T12 | Visite agli stand 2025 | Vincenzo (BID) | 3 |
| M7 - T5 | Simulatore: rilegge gli ingressi 2025 e li manda all'API a 1×, 2× e 5× | Vincenzo (BID) | 9 |
| | | **Totale** | **33** |

**Cosa devono saper fare tutti:** leggere CSV e xlsx; scrivere in PostgreSQL nei tre livelli (grezzo, pulito, quarantena); **rilanciarsi** dando sempre lo stesso risultato; e, solo il simulatore, chiamare l'API a blocchi rispettando i tempi (a 5× un'ora di giornata dura circa 12 minuti, M7 - T5).

**Il linguaggio degli adattatori non è quello delle migrazioni e delle viste.** Quelle restano SQL in `db/` in ogni caso.

## 2. Cosa c'è oggi (misurato il 2/11/2026 sul computer di Firas, solo lettura)

| Strumento | Esito |
|---|---|
| Node.js | v24.18.1 (npm 11.16.0) |
| Docker | 29.9.2 |
| Git | 2.54.0 |
| Java (`java -version`) | **non c'è** |
| `psql` | **non c'è** |

I computer degli altri sei non sono misurati. Firas dice (2/11) che tutti i colleghi hanno Node e che Java si può avere su tutti i computer. Nel repository c'è già Node: `scripts/raccolta/` (`engines: node >= 20`), e l'API finta di M3 - T6 è fatta con Prism, che gira su Node. Il BAD «lavora solo con Power Platform» (decisioni del 24/10 §4.2): Java e Node sono nuovi per Albert e Andrea Comin, che hanno 7 ore di adattatori in tutto (M2 - T8 e T9).

## 3. Le tre opzioni

Le ore extra sono mie stime (ASSUNZIONE) e si sommano alle 33 del piano.

### A · Java

Lo stack dell'API (Spring Boot, M3 - T8).

- **Pro:** un linguaggio solo per BID in tutto il repository; driver PostgreSQL e gestione delle transazioni standard.
- **Contro:** un progetto Java per sole 33 ore, con 7 ore in mano al BAD, è sproporzionato: Maven o Gradle, un progetto a parte per gli adattatori, avvio lento per script piccoli, una libreria per l'xlsx da scegliere in M2 - T8 (non verificata). Sul computer di Firas non c'è Java; Firas dice (2/11) di averlo su un altro computer e di poterlo installare anche qui, come il resto del team: non è un blocco, è un'installazione da fare.
- **Cosa serve:** un JDK su ogni computer che lo usa, installato da chi lo usa. Per l'API (M3 - T8) serve comunque.
- **Ore extra:** circa +3 h per partire (progetto, libreria xlsx, prima prova), più il tempo che Albert e Andrea Comin impiegano a imparare Java.

### B · SQL puro con `psql`

Le regole di qualità sono già una tabella; molte trasformazioni sono a insiemi.

- **Pro:** si legge con le competenze SQL del team; nessuna libreria.
- **Contro:** (1) **`psql` non c'è** sul computer di Firas: si userebbe `docker exec` su un contenitore PostgreSQL (Docker c'è); (2) **l'xlsx non si legge in SQL**: M2 - T8 e T9 partono dal foglio Excel e servirebbe una conversione in CSV, fatta a mano da Excel non è riproducibile; (3) **il simulatore non si può scrivere in SQL** (chiamate HTTP, tempi a 1×, 2× e 5×): per M7 - T5 servirebbe comunque un altro linguaggio, e la regola «un solo linguaggio» cade.
- **Cosa serve:** `psql` (nel contenitore) e uno strumento a parte per xlsx e simulatore.
- **Ore extra:** circa +4 h (convertitore xlsx riproducibile e un secondo linguaggio per il simulatore).

### C · Node.js

Già nel repository.

- **Pro:** Node c'è già sul computer di Firas (24.18.1) e nel repository; nessuna compilazione; `fetch` è integrato, quindi il simulatore non ha librerie HTTP; le librerie si installano **dentro il progetto** con `npm install`; è lo stesso strumento dell'API finta (Prism). Può chiamare file SQL per le trasformazioni a insiemi, così le regole restano scritte in SQL dove conviene.
- **Contro:** non è lo stack dell'API (Java): due linguaggi nel repository, uno per l'API e uno per gli strumenti. Albert e Andrea Comin devono avere Node: se manca, serve installarlo o una copia portabile dentro il progetto (da verificare sulla pagina di download di Node).
- **Cosa serve:** Node 20 o successivo (la pagina ufficiale del 2/11 elenca come LTS le versioni 22, 24 e 26). Librerie lette sul registro `npm` il 2/11, senza installare: `pg` 8.23.1 (ultima modifica 30/9/2026) per PostgreSQL; `read-excel-file` 9.3.14 (29/10/2026) per l'xlsx. **`exceljs` 4.4.0 è ferma al 20/12/2024: non la sceglierei.** La scelta definitiva delle librerie e delle loro versioni spetta alla task che le usa, dopo aver letto la documentazione ufficiale.
- **Ore extra:** circa +1 h per fissare cartella, comandi e registro di avanzamento comuni.

## 4. Raccomandazione

**C · Node.js.**

- È l'unica delle tre che copre **tutte e sei** le task senza un secondo linguaggio: legge CSV e xlsx, scrive in PostgreSQL e dà un simulatore con i tempi.
- È già nel repository, sul computer di Firas e, a quanto dice Firas, su quelli di tutti i colleghi. Java si può avere (il 2/11 Firas dice che si installa senza problemi), quindi non è la disponibilità a decidere: è che per 33 ore non vale un progetto Java a parte.
- Costa meno per il BAD: Albert e Andrea Comin devono imparare uno strumento leggero invece di un progetto Maven.
- Il prezzo è avere due linguaggi nel repository (Java per l'API, Node per i caricamenti): è un limite noto da scrivere nel README finale (M8 - T9).

**La regola (scelta C):** un solo linguaggio per tutti gli adattatori e per il simulatore. Gli strumenti stanno in `caricamento/` (AGENTS.md) con un solo `package.json`; `npm install` si fa solo lì dentro; `node_modules/` è già ignorato da Git. Le migrazioni e le viste restano SQL in `db/`.

## 5. Cosa fare dopo la scelta

- **Node:** Firas dice che tutti i colleghi lo hanno (2/11). Non l'ho misurato: chi comincia una task di adattatori controlla che `node -v` risponda 20 o successivo.
- **Java per l'API:** non è un blocco. Firas lo ha su un altro computer e può installarlo su questo, come il resto del team (2/11); l'installazione la fa chi lo usa, non l'assistente AI. Serve per M3 - T8, che scade il 10/11.
- Nessuna task da cambiare: M2 - T6, T7, T8, T9, T12 e M7 - T5 rimandano già a questo documento («nel linguaggio deciso in M3 - T1»). M2 - T6 mette lo script in `caricamento/biglietteria/`: se la scelta è C, un solo `package.json` in `caricamento/` per tutte le cartelle.

## Scelta

Scelta: Node.js (Firas, 2/11/2026). Firas ha lasciato la scelta fra le tre opzioni all'assistente AI, che ha scelto Node.js per i motivi della sezione 4: è l'unico linguaggio che copre tutte e sei le task, simulatore compreso; c'è già nel repository e sul computer di Firas; per il BAD è lo strumento più leggero. Regola: **un solo linguaggio per tutti gli adattatori e per il simulatore.**

## Fonti (consultate il 2/11/2026)

- Versioni di Node.js: <https://nodejs.org/en/about/previous-releases>
- Registro `npm`: `npm view pg`, `npm view read-excel-file`, `npm view exceljs` (versione e data dell'ultima modifica; nessuna installazione)
- Strumenti presenti sul computer di Firas: `node -v`, `npm -v`, `docker --version`, `git --version`, `java -version`, `psql --version`
- Task del piano: `docs/task/M2/` (T6, T7, T8, T9, T12), `docs/task/M7/M7-T5-simulatore.md`, `docs/task/M3/M3-T6-api-finta-in-https.md`
