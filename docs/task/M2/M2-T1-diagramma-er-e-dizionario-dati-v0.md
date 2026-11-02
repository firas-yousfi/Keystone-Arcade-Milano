# M2 - T1 · Diagramma ER e dizionario dati v0

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m2-t1-diagramma-er-e-dizionario-dati-v0` |
| **Dipende da** | M0 - T2 |
| **Sblocca** | M2 - T3, M3 - T4 |

## Obiettivo

Disegnare il modello dati condiviso (edizioni 2024-26, stand, contratti, biglietti, ingressi, visite, utenti) con un diagramma ER e un dizionario dati: chiavi, tipi e cosa vuol dire ogni colonna.

## Contesto

- Il punto d'incontro tra BID e BAD è il modello dati: il BID lo progetta e lo alimenta, il BAD porta i dati commerciali (commessa p. 1). Un solo database PostgreSQL (analisi §4.1 n. 1).
- Architettura a strati: dati grezzi (copia fedele) → regole di qualità → dati puliti oppure quarantena. Ogni fonte ha il suo adattatore: i formati strani restano lì (decisioni §3).
- Lo schema v0 si scrive in M2 - T3 (5/11) e si congela in M2 - T4 (6/11). Le tabelle commerciali le descrive Andrea Asselle in M2 - T2: qui disegni solo nomi e chiavi, le colonne si uniscono in M2 - T3.
- Fatti che pesano sul modello (analisi §9.5): i varchi sono per padiglione (P1 Nord, P1 Sud, P2 Ovest, P3 Est) e registrano solo ingressi; le visite 2025 sono conteggi orari mentre dal 2026 sono una riga per scansione; le visite esistono solo per il 2025; i 130 stand della planimetria 2026 sono gli stessi del 2025 (115 attivi dal 2024, 15 dal 2025).
- Nomi in italiano e in `snake_case` (`AGENTS.md`).

## Input

| Cosa | Dove |
|---|---|
| Flusso dei dati e ruoli | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.2, §5.5, §9.1, §9.5; `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §3 |
| Biglietteria | `dati/originali/biglietteria_2024.csv` e `biglietteria_2025.csv` (separatore `;`, prezzo con virgola, `dd/mm/yyyy hh:mm`): `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`, `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`, `Fascia eta titolare`, `Provincia`, `Codice sconto` |
| Tornelli | `tornelli_2024.csv` (`data;ora;varco;codice;esito`, esito `1`/`0`) e `tornelli_2025.csv` (`timestamp_utc,ticket_code,gate_id,result`, `OK`/`KO`, ora in UTC) |
| Visite e contatti | `visite_stand_2025.csv` (`codice_stand,data,ora,scansioni`); `contatti_stand_2025.csv` (`id_contatto`, `codice_stand`, `id_espositore`, `timestamp`, `email`, `fascia_eta`, `provincia`, `consenso_marketing`, `interesse`) |
| Commerciale | `dati/originali/ARCADE_Commerciale.xlsx`: fogli `Espositori`, `Planimetria`, `Listino_2026`, `Contratti`, `Righe_contratto` |

## Cosa produrre

- `docs/lavoro-svolto/M2/diagramma-er.md`: diagrammi Mermaid (`erDiagram`) per area: commerciale, fiera (biglietti, ingressi, visite), accesso e qualità.
- `docs/lavoro-svolto/M2/dizionario-dati.md`: una tabella per ogni tabella del modello, con le colonne `Colonna | Tipo PostgreSQL | Chiave | Obbligatoria | Descrizione | Da quale colonna di quale file`.

## Passi

1. Crea il ramo `m2-t1-diagramma-er-e-dizionario-dati-v0` da `origin/main` e spingilo.
2. Elenca entità e relazioni leggendo le intestazioni e qualche riga di ogni file. Entità minime: edizione, padiglione, stand, espositore, contratto, riga di contratto, pagamento, voce di listino, ordine, biglietto, tipo di biglietto, varco, ingresso, visita allo stand, utente, ruolo, riga in quarantena, regola di qualità.
3. Scegli le chiavi. Usa le chiavi naturali del cliente quando sono uniche e stabili (`codice_stand`, `id_espositore`, `id_contratto`, `ID biglietto`) e scrivi perché.
4. Tabella `edizione` (2024, 2025, 2026) con le date di apertura: il 2026 è il giorno zero del confronto (C3, edizione da confermare). Aggiungi `data_limite_vendite` (parametro dell'edizione, può restare vuoto: C8): oltre quella data non si firma più.
5. Visite agli stand: scegli come tenere insieme i conteggi orari del 2025 e le scansioni del 2026 (una tabella con una colonna di granularità, oppure due tabelle e una vista). Scrivi il motivo della scelta. Visite e ingressi hanno la colonna `origine` (`reale` o `simulatore`, predefinita `reale`): serve al simulatore di M7 - T5.
6. Ingressi: prevedi il grezzo (come arriva: ora locale o UTC, esito `1/0` o `OK/KO`, varco «P1 Nord» o «P1-Nord») e il pulito (un solo formato, `accettato` sì/no, ingresso o rientro, padiglione del varco, `origine`).
7. Utenti e ruoli: una tabella utenti con il ruolo (la matrice è in M1 - T3, in lavorazione) e un campo «chi ha chiuso la vendita» sul contratto.
8. Quarantena: una tabella unica per tutte le fonti (fonte, riga grezza, regola, motivo, stato).
9. Scrivi il dizionario: ogni colonna ha tipo, chiave e descrizione in italiano. Poi fai la prova inversa: ogni colonna di ogni file originale deve avere un posto nel grezzo.
10. Scrivi `docs/lavoro-svolto/M2/diagramma-er.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
11. Commit, push e pull request.

## Fatto quando

- Il diagramma Mermaid si vede su GitHub (anteprima della pull request).
- Per ogni file originale c'è una tabella «file → tabella del grezzo» che mostra dove va ogni colonna: nessuna colonna senza posto.
- Ogni chiave primaria e ogni chiave esterna è dichiarata nel dizionario.
- Tutte e tre le edizioni (2024, 2025, 2026) sono rappresentabili; le visite 2025 (orarie) e quelle future (per scansione) convivono.
- Il file `docs/lavoro-svolto/M2/diagramma-er.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^erDiagram' docs/lavoro-svolto/M2/diagramma-er.md   # almeno 1
grep -c '^| ' docs/lavoro-svolto/M2/dizionario-dati.md   # righe del dizionario: tutte le colonne
```

## Cosa NON fare

- Non scrivere SQL (è M2 - T3).
- Non descrivere le colonne delle tabelle commerciali: le scrive Andrea Asselle in M2 - T2.
- Non usare nomi in inglese.
- Non unire grezzo e pulito nella stessa tabella.
- Non togliere colonne dei file del cliente: nel grezzo restano tutte.

## Dati

Grezzo. Leggi intestazioni e qualche riga dei file per capire tipi e chiavi; non carichi niente. Le anomalie ti dicono quali colonne servono al modello

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Tornelli | Due formati (ora locale `data;ora` e UTC `timestamp_utc`), esiti `1/0` e `OK/KO`, varchi «P1 Nord» e «P1-Nord» | Il grezzo tiene i valori come arrivano; il pulito ha un solo formato: prevedi le colonne |
| Visite | 2025 conteggi orari, dal 2026 una riga per scansione | Prevedi entrambe le granularità |
| Biglietteria | `Giorno valido` è una data oppure «3 giorni» | Prevedi come si rappresenta un abbonamento |
| Commerciale | Contratti 2024 senza `id_espositore` e `partita_iva` (88 su 88) | Prevedi il collegamento che si costruisce in M2 - T8 |

## Consegna

- **Ramo:** `m2-t1-diagramma-er-e-dizionario-dati-v0`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il modello dati ha un diagramma e un dizionario che dicono dove va ogni colonna dei file del cliente`
- **Pull request:** titolo `M2 - T1 Diagramma ER e dizionario dati v0`. Nel testo scrivi le scelte di modello che hai fatto (chiavi, visite, ingressi) e le colonne dei file che non sai dove mettere.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T1** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
