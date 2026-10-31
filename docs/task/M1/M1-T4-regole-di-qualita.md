# M1 - T4 · Regole di qualità

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m1-t4-regole-di-qualita` |
| **Dipende da** | M0 - T2 |
| **Sblocca** | M2 - T3, M2 - T6, M2 - T7, M2 - T9, M2 - T10, M2 - T12, M2 - T15 |

## Obiettivo

Elencare in una tabella ogni anomalia osservata nei file del cliente, con la condizione per riconoscerla e cosa fa il sistema: correggere, applicare una regola o mandare la riga in quarantena. È l'elenco che M2 trasforma in codice.

## Contesto

- Requisito del cliente: le anomalie dei dati devono essere trovate e gestite (commessa p. 2 e p. 4). Il cliente vuole vedere «anomalie trovate e gestite»: conteggi per regola, prima e dopo (rapporto di M2 - T16).
- Architettura: dati grezzi (copia fedele) → regole di qualità in tabella → pulito oppure quarantena con il motivo (analisi §9, decisioni §3).
- Le anomalie dell'analisi §9.3 sono «osservate»: alcune potrebbero dipendere da regole aziendali non documentate. I trattamenti di §9.4 sono ASSUNZIONI da far confermare (C12).
- Se leggendo i file trovi un'anomalia che l'analisi non ha, va aggiunta alla tabella, non ignorata.
- Le righe in quarantena le gestisce l'ufficio con la coda anomalie (M4 - T6): il motivo va scritto in italiano chiaro.

**Domande collegate** (testo intero, dall'analisi §11):

- **C11** (nell'elenco al cliente del mockup: n. 12): «Contratti 2024. Mancano id espositore e partita IVA. Esiste una chiave per collegarli all'anagrafica?»
- **C12** (nell'elenco al cliente del mockup: n. 13): «Dati. Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (analisi §9.3)? A che servono i codici SCUOLA e STUDENTI?»

## Input

| Cosa | Dove |
|---|---|
| Anomalie e trattamenti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §9.1–§9.5 e Appendice A; `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §6 |
| Biglietteria | `dati/originali/biglietteria_2024.csv` e `biglietteria_2025.csv`: `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`, `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`, `Fascia eta titolare`, `Provincia`, `Codice sconto` |
| Tornelli | `tornelli_2024.csv` (`data;ora;varco;codice;esito`) e `tornelli_2025.csv` (`timestamp_utc,ticket_code,gate_id,result`) |
| Visite e contatti | `visite_stand_2025.csv` (`codice_stand,data,ora,scansioni`); `contatti_stand_2025.csv` (`id_contatto`, `codice_stand`, `id_espositore`, `timestamp`, `email`, `fascia_eta`, `provincia`, `consenso_marketing`, `interesse`) |
| Commerciale | `dati/originali/ARCADE_Commerciale.xlsx`: fogli `Espositori`, `Planimetria`, `Listino_2026`, `Contratti`, `Righe_contratto` |

## Cosa produrre

- `docs/lavoro-svolto/M1/regole-di-qualita.md`: una tabella con le colonne **Codice** (`Q-BIG-01`, `Q-TOR-01`, `Q-VIS-01`, `Q-CON-01`, `Q-COM-01`…), **Fonte** (file, foglio, colonna), **Condizione** (scritta in modo da diventare una query), **Trattamento** (`correggi`, `regola`, `quarantena` o `esclusione`), **Motivo in quarantena** (testo italiano per l'ufficio), **Righe osservate** (2024 e 2025 dove si conoscono), **Stato** (ASSUNZIONE o IN ATTESA con il codice della domanda).

## Passi

1. Crea il ramo `m1-t4-regole-di-qualita` da `origin/main` e spingilo.
2. Parti dalla tabella di analisi §9.3 e dalle regole di §9.4: ogni voce diventa una riga con il suo codice.
3. Aggiungi le anomalie dei dati commerciali che l'analisi ha solo nell'Appendice A: acconti senza data (8), saldi senza data (8), acconto pagato dopo il saldo (2), saldi pagati dopo l'apertura (25), nomi dei contratti 2024 non agganciabili (9). Aggiungi anche l'acconto che scade dopo il saldo (1 caso nel 2025, `C2025-0120`): non è un errore del dato ma un caso del processo (C8), quindi la regola lo **segnala** e non lo corregge né lo manda in quarantena.
4. Aggiungi quelle che trovi leggendo i file: nomi in maiuscolo nei contratti 2024 (25 contratti, per esempio «ZENIT STUDIOS S.P.A.»; nell'anagrafica non ce ne sono); codici `SPAZIO` e `MAGG` nelle righe di contratto che non esistono nel listino (`SPAZIO-P1`/`P2`/`P3`, `MAGG-ANGOLO`/`PENISOLA`/`ISOLA`); date come numeri seriali Excel; prezzi con la virgola decimale e date `dd/mm/yyyy hh:mm` nella biglietteria; `Giorno valido` = «3 giorni»; codici sconto `SCUOLA` e `STUDENTI` che non cambiano il prezzo.
5. Per ogni riga scrivi la **condizione** in modo che chi programma la trasformi in una query senza chiederti niente, per esempio «`result = 'KO'`» oppure «`ticket_code` non esiste in `biglietteria_2025.csv`».
6. Scegli il trattamento. Una riga non si butta mai in silenzio: o si corregge con una regola scritta, o va in quarantena con il motivo, o si esclude con il motivo registrato.
7. Dove l'analisi ha un numero, scrivilo; dove manca, conta tu sui file in sola lettura e scrivi come hai contato. Se non hai contato, scrivi «da contare».
8. Scrivi `docs/lavoro-svolto/M1/regole-di-qualita.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Segna con ASSUNZIONE o IN ATTESA le regole da far confermare (C11, C12). Commit, push e pull request.

## Fatto quando

- Ogni anomalia di analisi §9.3 e §9.4 ha la sua riga.
- Ogni riga ha tutte e sette le colonne, senza celle vuote.
- Ci sono almeno: tipi di biglietto rinominati (8 coppie); fascia d'età vuota (1.382 e 1.719) e «famiglia» (2.327 e 2.794); province (64 valori; `MILANO`, `Milano`, `MI`; vuote 2.158 e 2.525); «3 giorni» (5.602 e 6.815); letture rifiutate (230 e 256); codici assenti (35 per anno); doppie letture (924 e 1.117); fuso UTC; riga da 912 scansioni; 26 stand senza dati; 69 ore mancanti; contratti 2024 senza id e partita IVA (88 su 88); aggancio per nome (65 + 14 + 9); nomi in maiuscolo (25); `SPAZIO` e `MAGG`; date seriali; pagamenti (8, 8, 2, 25); contatti (9 senza consenso, 14 minori, 19 email ripetute).
- Le regole da confermare hanno il marcatore e il codice della domanda.
- Il file `docs/lavoro-svolto/M1/regole-di-qualita.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^| Q-' docs/lavoro-svolto/M1/regole-di-qualita.md   # almeno 30
grep -c -E '\|\s*\|' docs/lavoro-svolto/M1/regole-di-qualita.md   # celle vuote: deve dire 0
```

## Cosa NON fare

- Non correggere nessun file e non scrivere codice.
- Non buttare via righe senza registrare il motivo.
- Non inventare conteggi: scrivi «da contare».
- Non decidere cosa fare dei contatti 2025: è M2 - T15.
- Non scrivere nomi o email reali nei motivi di quarantena.

## Dati

Grezzo. Leggi i sette file di `dati/originali/` in sola lettura per contare e controllare le condizioni. Gestisci tutte le anomalie dell'analisi §9.3: sono proprio l'oggetto di questa task

## Consegna

- **Ramo:** `m1-t4-regole-di-qualita`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Ogni anomalia dei dati del cliente ha una regola scritta: correggere, applicare una regola o mettere in quarantena`
- **Pull request:** titolo `M1 - T4 Regole di qualità`. Nel testo scrivi le anomalie che hai aggiunto rispetto all'analisi e le regole su cui non sei sicuro (C11, C12).
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T4** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
