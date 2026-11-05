# M1 - T11 · Raccolta M1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m1-t11-raccolta-m1` |
| **Dipende da** | M1 - T1, M1 - T2, M1 - T3, M1 - T4, M1 - T5, M1 - T6, M1 - T7, M1 - T8, M1 - T9, M1 - T10, M0 - T4 |
| **Sblocca** | la macrotask successiva |

## Obiettivo

Scrivere il riepilogo di M1 e produrre `docs/lavoro-svolto/M1/README-M1.docx`, il documento Word per il cliente. Chiude la macrotask: dopo questa task tutti sanno cosa è stato fatto e cosa resta.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6; analisi §4.1 n. 16). Per il cliente quel file è un Word.
- Il Word unisce i file `.md` di `docs/lavoro-svolto/M1/`: per primo `riepilogo-M1.md` (una pagina scritta qui), poi gli altri in ordine alfabetico. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente. Lo script è quello di M0 - T4.
- Le scelte motivate stanno già in `docs/decisioni/`: nel riepilogo si richiamano con il nome del file, non si ricopiano.
- Risultati attesi di M1: `processo-di-vendita.md`, `schede-kpi.md`, `matrice-ruolo-dato.md`, `regole-di-qualita.md`, `operazioni-api.md`, `criteri-di-accettazione.md`, `scheda-sal1.md`, `mockup-e-stato-aggiornati.md` e `esito-del-sal-1.md`.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** I documenti di `docs/lavoro-svolto/M1/` sono stati scritti prima delle risposte del cliente: nel Word metti, prima dei capitoli, una pagina «Aggiornamenti del 5/11» con le differenze principali (sconti con soglia al 10%, pagamenti, presenze, passaporto non approvato) e il rimando alla decisione.

## Input

| Cosa | Dove |
|---|---|
| Lavoro svolto di M1 | i file `.md` di `docs/lavoro-svolto/M1/` |
| Elenco e stato delle task | `docs/task/README-STATO.md` |
| Decisioni della macrotask | `docs/decisioni/` |
| Script | `scripts/raccolta/raccolta.mjs` (M0 - T4) e `scripts/raccolta/LEGGIMI.md` |

## Cosa produrre

- `docs/lavoro-svolto/M1/riepilogo-M1.md`: una pagina, in italiano.
- `docs/lavoro-svolto/M1/README-M1.docx`: il Word per il cliente, generato dallo script.

## Passi

1. Crea il ramo `m1-t11-raccolta-m1` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Controlla in `docs/task/README-STATO.md` che tutte le task di M1 siano spuntate. Una task proposta al cliente e non approvata si scrive nel riepilogo come «non fatta, in attesa del cliente».
3. Scrivi `docs/lavoro-svolto/M1/riepilogo-M1.md`: cosa è stato fatto (M1, analisi e processo), le decisioni prese (con il nome del file in `docs/decisioni/`), i numeri che il cliente può vedere, i limiti noti e cosa resta.
4. Lancia lo script: `node scripts/raccolta/raccolta.mjs M1`.
5. Apri il Word: copertina con logo, indice, tabelle leggibili.
6. Cercalo per intero: non devono comparire email o nomi di persone esterne al team, né il nome dello strumento di assistenza.
7. Commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M1/README-M1.docx` esiste e si apre.
- Il riepilogo sta in una pagina e dice fatto, decisioni, limiti e cosa resta.
- Tutte le task di M1 sono spuntate in `docs/task/README-STATO.md` o motivate nel riepilogo.
- Nessun dato personale nel documento.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M1 && ls -l docs/lavoro-svolto/M1/README-M1.docx
```

## Cosa NON fare

- Non riscrivere i risultati delle altre task: se c'è un errore, si corregge nel file della task e si rilancia lo script.
- Non aggiungere o togliere task dal piano.
- Non ricopiare nel riepilogo il testo delle decisioni.
- Non scrivere dati personali nel documento per il cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t11-raccolta-m1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente ha il documento di avanzamento di M1, analisi e processo`
- **Pull request:** titolo `M1 - T11 Raccolta M1`. Nel testo scrivi cosa contiene il riepilogo e cosa non era finito.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T11** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
