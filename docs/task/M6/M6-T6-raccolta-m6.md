# M6 - T6 · Raccolta M6

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | giovedì 3/12 |
| **Ramo** | `m6-t6-raccolta-m6` |
| **Dipende da** | M6 - T1, M6 - T2, M6 - T3, M6 - T4, M6 - T5, M0 - T4 |
| **Sblocca** | la macrotask successiva |

## Obiettivo

Scrivere il riepilogo di M6 e produrre `docs/lavoro-svolto/M6/README-M6.docx`, il documento Word per il cliente. Chiude la macrotask: dopo questa task tutti sanno cosa è stato fatto e cosa resta.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6; analisi §4.1 n. 16). Per il cliente quel file è un Word.
- Il Word unisce i file `.md` di `docs/lavoro-svolto/M6/`: per primo `riepilogo-M6.md` (una pagina scritta qui), poi gli altri in ordine alfabetico. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente. Lo script è quello di M0 - T4.
- Le scelte motivate stanno già in `docs/decisioni/`: nel riepilogo si richiamano con il nome del file, non si ricopiano.
- Risultati attesi di M6: `collegamento-power-bi.md`, `report-power-bi.md`, `controllo-dax.md` (se fatto).

## Input

| Cosa | Dove |
|---|---|
| Lavoro svolto di M6 | i file `.md` di `docs/lavoro-svolto/M6/` |
| Elenco e stato delle task | `docs/task/README-STATO.md` |
| Decisioni della macrotask | `docs/decisioni/` |
| Script | `scripts/raccolta/raccolta.mjs` (M0 - T4) e `scripts/raccolta/LEGGIMI.md` |

## Cosa produrre

- `docs/lavoro-svolto/M6/riepilogo-M6.md`: una pagina, in italiano.
- `docs/lavoro-svolto/M6/README-M6.docx`: il Word per il cliente, generato dallo script.

## Passi

1. Crea il ramo `m6-t6-raccolta-m6` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Controlla in `docs/task/README-STATO.md` che tutte le task di M6 siano spuntate. Una task proposta al cliente e non approvata si scrive nel riepilogo come «non fatta, in attesa del cliente».
3. Scrivi `docs/lavoro-svolto/M6/riepilogo-M6.md`: cosa è stato fatto (M6, report Power BI), le decisioni prese (con il nome del file in `docs/decisioni/`), i numeri che il cliente può vedere, i limiti noti e cosa resta.
4. Lancia lo script: `node scripts/raccolta/raccolta.mjs M6`.
5. Apri il Word: copertina con logo, indice, tabelle leggibili.
6. Cercalo per intero: non devono comparire email o nomi di persone esterne al team, né il nome dello strumento di assistenza.
7. Commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M6/README-M6.docx` esiste e si apre.
- Il riepilogo sta in una pagina e dice fatto, decisioni, limiti e cosa resta.
- Tutte le task di M6 sono spuntate in `docs/task/README-STATO.md` o motivate nel riepilogo.
- Nessun dato personale nel documento.
- Dopo il merge in `main` il ramo `m6-t6-raccolta-m6` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M6 && ls -l docs/lavoro-svolto/M6/README-M6.docx
```

## Cosa NON fare

- Non riscrivere i risultati delle altre task: se c'è un errore, si corregge nel file della task e si rilancia lo script.
- Non aggiungere o togliere task dal piano.
- Non ricopiare nel riepilogo il testo delle decisioni.
- Non scrivere dati personali nel documento per il cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m6-t6-raccolta-m6`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente ha il documento di avanzamento di M6, report Power BI`
- **Pull request:** titolo `M6 - T6 Raccolta M6`. Nel testo scrivi cosa contiene il riepilogo e cosa non era finito.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M6 - T6** …` e aggiungi in fondo alla riga `· fatto il 3/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
