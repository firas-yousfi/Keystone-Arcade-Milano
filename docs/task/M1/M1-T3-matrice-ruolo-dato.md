# M1 - T3 · Matrice ruolo × dato

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m1-t3-matrice-ruolo-dato` |
| **Dipende da** | M0 - T1 |
| **Sblocca** | M2 - T3, M2 - T14, M2 - T15, M4 - T1, M7 - T1, M7 - T3, M7 - T10 |

## Obiettivo

Scrivere chi vede e chi può fare cosa, per ruolo, su ogni tipo di dato. È la regola da cui nascono la tabella utenti, l'accesso per espositore, i pulsanti delle app e i controlli dell'API.

## Contesto

- Requisiti del cliente: gli espositori non vedono i dati dei concorrenti, i dati dei minori sono tutelati (commessa p. 2 e p. 4). «RBAC e accessi separati» è un requisito nostro (analisi §6 n. 13).
- Ruoli (analisi §5.5): amministratore e utente commerciale in Power Apps, direzione in Power BI, staff ed espositore sul web, visitatore solo nel mockup.
- «Chi ha chiuso una vendita» è un campo nella tabella dei contratti, non un ruolo (analisi §4.1 n. 9). I ruoli stanno in una tabella utenti in PostgreSQL; la Power App mostra i pulsanti per ruolo e l'API controlla di nuovo il ruolo sulle azioni delicate (decisioni §3).
- Allo stand ci sono solo visite anonime: l'espositore ricava i passaggi dalle scansioni. Della classifica (proposta) gli espositori vedono solo la posizione, mai i conteggi degli altri (analisi §4.2, P3).
- Minori: nessun dato personale in più. Nei contatti 2025 ci sono 14 minori di 14-17 anni con email (analisi §9.3).

**Domande collegate** (testo intero, dall'analisi §11):

- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»
- **D7** (nell'elenco al docente del mockup: n. 7): «Minori: nel passaporto il codice del biglietto basta, senza registrazione, data di nascita né consenso dei genitori: tutela abbastanza i minori, o serve il parere del docente di Copyright?»

## Input

| Cosa | Dove |
|---|---|
| Ruoli e accessi | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.5, §4.2 (P1, P3), §6 (n. 11, 12, 13), §9.3 |
| Architettura dei ruoli | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §2 n. 12 e §3 |
| Requisiti del cliente | `docs/cliente/2026-07-15-commessa-its.pdf` p. 2 e p. 4 |
| Come appaiono ruoli e schermate | `mockup/keystone-arcade-milano.html`, sezioni «Il flusso dei dati e l'API del BID» e «Le schermate» |
| Campi con dati personali | `dati/originali/ARCADE_Commerciale.xlsx` foglio `Espositori` (`referente`, `email_referente`); `dati/originali/contatti_stand_2025.csv` (`email`, `fascia_eta`, `provincia`); `dati/originali/biglietteria_2025.csv` (`Fascia eta titolare`, `Provincia`) |

## Cosa produrre

- `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` con: (1) i ruoli, dove lavorano e come entrano; (2) la matrice, righe = tipi di dato, colonne = ruoli, celle `M` (vede e modifica), `V` (vede), `V*` (vede solo il proprio) e `-` (niente); (3) le regole su concorrenti e minori in frasi che si possono provare; (4) per ogni cella non banale, dove viene fatta rispettare (pulsante Power Apps, controllo dell'API, vista SQL, filtro del portale).

## Passi

1. Crea il ramo `m1-t3-matrice-ruolo-dato` da `origin/main` e spingilo.
2. Elenca i tipi di dato, almeno: listino; planimetria e stato degli stand; preventivi; contratti; pagamenti (acconti e saldi); anagrafica espositori; ingressi ai varchi; presenze per padiglione; visite al proprio stand; visite agli altri stand; classifica (posizione e conteggi); coda anomalie; utenti e ruoli; contatti 2025 (storico); dati dei minori.
3. Per ogni coppia ruolo-dato scegli `M`, `V`, `V*` o `-`. Non lasciare celle vuote.
4. Scrivi le regole come frasi che si possono provare, per esempio «un espositore che chiede le visite di uno stand non suo riceve un errore 403». La prova la fa M8 - T5.
5. Chi può registrare l'approvazione di uno sconto oltre il 5%? Non è deciso (C7): scrivilo come IN ATTESA.
6. Per i minori elenca i campi che non devono mai uscire dal sistema. La soglia (14 o 18 anni) è un'ASSUNZIONE: scrivi anche la domanda D7.
7. Per ogni regola scrivi dove sarà fatta rispettare (Power Apps, API, vista SQL, portale).
8. Scrivi `docs/lavoro-svolto/M1/matrice-ruolo-dato.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Rileggi: ogni requisito su concorrenti e minori ha almeno una regola. Commit, push e pull request.

## Fatto quando

- La matrice non ha celle vuote e comprende tutti i ruoli (visitatore segnato «solo mockup»).
- Ogni cella non banale dice dove viene fatta rispettare.
- Ci sono almeno quattro frasi verificabili su concorrenti e minori.
- Le assunzioni hanno il marcatore e le domande C7 e D7 sono scritte per esteso.
- Il file `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -nE '\|\s*\|' docs/lavoro-svolto/M1/matrice-ruolo-dato.md || echo "nessuna cella vuota"
```

## Cosa NON fare

- Non decidere l'autenticazione degli utenti web: è M7 - T1.
- Non scrivere codice o SQL.
- Non mostrare all'espositore i conteggi degli altri stand nemmeno aggregati: solo la posizione.
- Non inventare ruoli nuovi.
- Non copiare nel documento nomi o email reali.

## Dati

Grezzo. Non carichi niente: leggi solo le intestazioni dei file per sapere quali campi sono dati personali. Decidi nella matrice chi li può vedere

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Anagrafica (`Espositori`) | `referente` e `email_referente`: dati personali di persone | Scrivi chi li vede (proposta: amministratore e utente commerciale) |
| Contatti 2025 | 1.707 contatti con email; 14 minori di 14-17 anni; 9 senza consenso; 19 email ripetute | Storico: non si usa per i KPI. Cosa farne lo decide M2 - T15 |
| Biglietteria | `Fascia eta titolare` e `Provincia` sono dati personali indiretti | Scrivi chi li vede e a che livello di dettaglio |

## Consegna

- **Ramo:** `m1-t3-matrice-ruolo-dato`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Per ogni ruolo è scritto cosa può vedere e fare, con le regole su concorrenti e minori`
- **Pull request:** titolo `M1 - T3 Matrice ruolo × dato`. Nel testo scrivi le celle in cui hai dovuto scegliere tu e le domande ancora aperte (C7, D7).
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T3** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
