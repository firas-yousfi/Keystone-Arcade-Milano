# M1 - T10 · Esito del SAL 1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m1-t10-esito-del-sal-1` |
| **Dipende da** | M1 - T8 |
| **Sblocca** | M2 - T5, M3 - T9, M4 - T4, M4 - T5, M4 - T7, M5 - T1, M5 - T2, M5 - T3, M7 - T2, M7 - T11, M7 - T12, M8 - T3, M9 - T1, M7 - T13, M8 - T1, M8 - T2 |

## Obiettivo

Scrivere l'esito del SAL 1 in un solo documento: le risposte scritte del cliente (5/11), quello che si dice a voce al SAL (6/11), le risposte del docente, le decisioni che ne vengono e cosa cambia nel piano. Confermare con il docente le date del SAL 2 e del finale.

## Contesto

- **Le risposte del cliente sono già arrivate, per iscritto, il 5/11**: 24 risposte, e le task sono già aggiornate. Questa task non le raccoglie di nuovo: le mette in ordine in una tabella unica, insieme a quello che si dice al SAL, e dice quali task sbloccano.
- **Dove sta tutto** (la cartella `SAL 1/` è nella radice del repository):

| Cosa | Dove |
|---|---|
| Le risposte del cliente, parola per parola, nell'ordine del cliente. Nel titolo di ogni risposta c'è il numero della domanda e il codice (C1–C14 dell'analisi, N1–N9 le domande nuove). I nomi di aziende e persone sono omessi | `SAL 1/risposte-del-cliente-sal1.md` |
| Le 24 domande, con lo stesso numero, la proposta del team e cosa facciamo «in assenza di indicazioni» | `SAL 1/domande-al-cliente-sal1.md` |
| Cosa le risposte cambiano nelle task: le quattro scelte di Firas (§1), le decisioni del cliente per tema (§2), cosa non è deciso (§3), schema e contratto (§4), le task toccate | `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md` |
| Il mockup e il testo che si presentano al SAL | `SAL 1/keystone-arcade-milano.html` e `SAL 1/testo-presentazione-sal1.docx` |
| La scheda stampata per il SAL, con le domande al docente da compilare | `docs/lavoro-svolto/M1/scheda-sal1.md` (M1 - T8) |
| Hosting dell'API (D4 e D5): la proposta del team, da far confermare al docente | `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md` |

- **Cosa manca ancora**: le risposte del docente (D1–D9, testo qui sotto: non sono nel documento del cliente), ogni cosa che si dice a voce il 6/11 (se cambia una risposta scritta del cliente, vale quella nuova e si segna), e le date del SAL 2 e del finale.
- **Punti rimasti aperti con il cliente** (dalla sezione 3 della nota del 5/11): l'aliquota IVA, le capienze ufficiali dei padiglioni (nel frattempo valgono quelle provvisorie del mockup) e la definizione di «contatto utilizzabile», che è nostra. Vanno in tabella come «in attesa», con chi deve rispondere e entro quando.
- Le principali dipendenze: C2 → M2 - T5 e M5 - T4; C6 → M4 - T5 e M5 - T3; C7 → M5 - T1 e M4 - T7; C8 → M3 - T9 e M4 - T4; C9 e C13 → M7 - T2, M7 - T11 e M7 - T12; C11 → M2 - T8; D1 (strada A) → tutta M3; D4 → M9 - T1. Le task del cliente sono già aggiornate con le risposte: qui si scrive quale task sblocca ogni riga.
- Le risposte non date restano IN ATTESA, con chi deve rispondere e entro quando.
- Le date del SAL 2 (13/11) e del finale (4/12) vanno confermate col docente.
- Le modifiche al piano (date, ore, chi fa cosa) le decide Firas: qui si segnalano, non si fanno.

**Domande al cliente.** Il testo, con lo stesso numero e il codice, è in `SAL 1/domande-al-cliente-sal1.md`; le risposte in `SAL 1/risposte-del-cliente-sal1.md`. Corrispondenza fra il numero del documento e il codice, per riempire la tabella: 1 → SAL1 (data del SAL 1) · 2 → N1 · 3 → C3 · 4 → N2 · 5 → C9 · 6 → C1 · 7 → C2 · 8 → C4 · 9 → C5 · 10 → C7 · 11 → C8 · 12 → N3 · 13 → C6 · 14 → N8 · 15 → N4 · 16 → C13 · 17 → N7 · 18 → C11 · 19 → C12 · 20 → N5 · 21 → N6 · 22 → C10 · 23 → N9 · 24 → C14.

**Domande al docente** (testo intero, dall'analisi §11):

- **D1:** «Conferma della strada A: Power Apps → custom connector → API Spring Boot → PostgreSQL.»
- **D2:** «Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1?»
- **D3:** «La pagina di scansione la costruisce il BID e non il BAD, come scrive la commessa: è accettabile?»
- **D4:** «Dove deve vivere la soluzione dopo il 15/12 (tenant, ambiente gestito, licenze premium)?»
- **D5:** «Hosting dell'API in HTTPS: ci sono indicazioni o strumenti messi a disposizione?»
- **D6:** «La conversione da OpenAPI 3 a 2.0 per il custom connector: strumento o scrittura a mano?»
- **D7:** «Minori: nel passaporto il codice del biglietto basta, senza registrazione, data di nascita né consenso dei genitori: tutela abbastanza i minori, o serve il parere del docente di Copyright?»
- **D8:** «Sconto sul biglietto 2027 in base agli stand visitati: rientra nelle esclusioni dell'art. 6 del DPR 430/2001 (lettera c o c-bis), anche se dipende dalle visite e non da un nuovo acquisto? Oppure è un concorso a premio, con cauzione e comunicazione al Ministero?»
- **D9:** «Licenza per chi guarda i report Power BI.»

Per D8: il cliente ha detto (risposta 16) che il passaporto per questa edizione non si realizza, quindi la domanda non blocca più nessuna task; si scrive la risposta se il docente la dà. D7 serve ancora a M2 - T14, per la soglia dei minori (14 o 18 anni).

## Input

| Cosa | Dove |
|---|---|
| Risposte scritte del cliente (24) | `SAL 1/risposte-del-cliente-sal1.md` |
| Testo delle domande al cliente | `SAL 1/domande-al-cliente-sal1.md` |
| Cosa cambia nelle task e cosa resta aperto | `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md` |
| Scheda con le risposte a voce e quelle del docente | `docs/lavoro-svolto/M1/scheda-sal1.md` (M1 - T8), compilata durante il SAL 1 |
| Elenco task | `docs/task/README-STATO.md` |

## Cosa produrre

- `docs/decisioni/<data>-esito-sal1.md`: una tabella con le 24 domande al cliente e le 9 al docente, quindi 33 righe (`Codice | Risposta | Chi | Data | Cosa sblocca`), le decisioni prese, i punti in attesa, i cambi di piano da fare. Nella colonna `Codice` la riga della data del SAL 1 si chiama `SAL1`; le altre hanno i codici C1–C14, N1–N9 e D1–D9.
- `docs/lavoro-svolto/M1/esito-del-sal-1.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Prima del SAL leggi `SAL 1/risposte-del-cliente-sal1.md` e la nota `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md` (sezioni 1–4): sai già cosa ha risposto il cliente e cosa è cambiato nelle task. Sulla scheda stampata restano da compilare le risposte del docente (D1–D9).
2. Durante il SAL 1 (venerdì 6/11) scrivi sulla scheda stampata quello che si dice a voce, le risposte del docente e le date del SAL 2 e del finale.
3. Crea il ramo `m1-t10-esito-del-sal-1` da `origin/main` e spingilo.
4. Trascrivi in tabella le 24 risposte del cliente copiandole dal file, con le parole del cliente tra virgolette e senza interpretarle (sono già senza nomi di persone e aziende: non aggiungerli). Una risposta vaga si segna «da chiarire». Poi le 9 righe del docente.
5. Per ogni riga scrivi quali task sblocca (usa l'elenco del Contesto e le «Task toccate» della nota del 5/11).
6. Scrivi i punti in attesa (aliquota IVA, capienze ufficiali, definizione di «utilizzabile», più quello che emerge al SAL), ognuno con chi deve rispondere e entro quando.
7. Scrivi in fondo i cambi di piano che servono e passali a Firas: non modificare tu `docs/task/README-STATO.md`.
8. Scrivi `docs/lavoro-svolto/M1/esito-del-sal-1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Commit, push e pull request.

## Fatto quando

- Tutte le 33 domande hanno una riga: risposta oppure «in attesa» con chi e entro quando.
- Date del SAL 2 e del finale confermate o corrette.
- Per ogni risposta c'è la task che sblocca.
- Firas ha letto i cambi di piano proposti.
- Il file `docs/lavoro-svolto/M1/esito-del-sal-1.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -E '^\| (SAL|C|D|N)[0-9]+ ' docs/decisioni/*esito-sal1.md   # deve dire 33
```

## Cosa NON fare

- Non interpretare risposte vaghe: riportale e segnale da chiarire.
- Non riscrivere con parole tue le risposte del cliente: copiale dal file `SAL 1/risposte-del-cliente-sal1.md`.
- Non cambiare priorità, date o ore delle task.
- Non cambiare le definizioni dei KPI: decide il team.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t10-esito-del-sal-1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le risposte del cliente e del docente al SAL 1 sono scritte, con le decisioni e le task che sbloccano`
- **Pull request:** titolo `M1 - T10 Esito del SAL 1`. Nel testo scrivi le risposte che cambiano il piano e quelle ancora in attesa.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T10** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
