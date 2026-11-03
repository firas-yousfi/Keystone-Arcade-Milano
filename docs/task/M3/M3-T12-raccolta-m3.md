# M3 - T12 · Raccolta M3

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | mercoledì 18/11 |
| **Ramo** | `m3-t12-raccolta-m3` |
| **Dipende da** | M3 - T1, M3 - T2, M3 - T3, M3 - T4, M3 - T5, M3 - T6, M3 - T7, M3 - T8, M3 - T9, M3 - T10, M3 - T11, M0 - T4 |
| **Sblocca** | la macrotask successiva |

## Obiettivo

Scrivere il riepilogo di M3 e produrre `docs/lavoro-svolto/M3/README-M3.docx`, il documento Word per il cliente. Chiude la macrotask: dopo questa task tutti sanno cosa è stato fatto e cosa resta.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6; analisi §4.1 n. 16). Per il cliente quel file è un Word.
- Il Word unisce i file `.md` di `docs/lavoro-svolto/M3/`: per primo `riepilogo-M3.md` (una pagina scritta qui), poi gli altri in ordine alfabetico. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente. Lo script è quello di M0 - T4.
- Le scelte motivate stanno già in `docs/decisioni/`: nel riepilogo si richiamano con il nome del file, non si ricopiano.
- Risultati attesi di M3: `decisione-hosting-dell-api-in-https.md`, `decisione-chi-scrive-l-openapi-2-0.md`, `ambiente-developer.md`, `specifica-openapi-2-0-12-operazioni.md`, `congelamento-contratto-api-v1.md`, `api-finta-in-https.md`, `connettore-prove.md`, `api-commerciale-parte-1.md`, `api-commerciale-parte-2.md` e `procedura-soluzione-in-git.md`.

## Input

| Cosa | Dove |
|---|---|
| Lavoro svolto di M3 | i file `.md` di `docs/lavoro-svolto/M3/` |
| Elenco e stato delle task | `docs/task/README-STATO.md` |
| Decisioni della macrotask | `docs/decisioni/` |
| Script | `scripts/raccolta/raccolta.mjs` (M0 - T4) e `scripts/raccolta/LEGGIMI.md` |

## Cosa produrre

- `docs/lavoro-svolto/M3/riepilogo-M3.md`: una pagina, in italiano.
- `docs/lavoro-svolto/M3/README-M3.docx`: il Word per il cliente, generato dallo script.

## Passi

1. Crea il ramo `m3-t12-raccolta-m3` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Controlla in `docs/task/README-STATO.md` che tutte le task di M3 siano spuntate. Una task proposta al cliente e non approvata si scrive nel riepilogo come «non fatta, in attesa del cliente».
3. Scrivi `docs/lavoro-svolto/M3/riepilogo-M3.md`: cosa è stato fatto (M3, integrazione), le decisioni prese (con il nome del file in `docs/decisioni/`), i numeri che il cliente può vedere, i limiti noti e cosa resta.
4. Lancia lo script: `node scripts/raccolta/raccolta.mjs M3`.
5. Apri il Word: copertina con logo, indice, tabelle leggibili.
6. Cercalo per intero: non devono comparire email o nomi di persone esterne al team, né il nome dello strumento di assistenza.
7. Commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M3/README-M3.docx` esiste e si apre.
- Il riepilogo sta in una pagina e dice fatto, decisioni, limiti e cosa resta.
- Tutte le task di M3 sono spuntate in `docs/task/README-STATO.md` o motivate nel riepilogo.
- Nessun dato personale nel documento.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M3 && ls -l docs/lavoro-svolto/M3/README-M3.docx
```

## Cosa NON fare

- Non riscrivere i risultati delle altre task: se c'è un errore, si corregge nel file della task e si rilancia lo script.
- Non aggiungere o togliere task dal piano.
- Non ricopiare nel riepilogo il testo delle decisioni.
- Non scrivere dati personali nel documento per il cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t12-raccolta-m3`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente ha il documento di avanzamento di M3, integrazione`
- **Pull request:** titolo `M3 - T12 Raccolta M3`. Nel testo scrivi cosa contiene il riepilogo e cosa non era finito.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T12** …` e aggiungi in fondo alla riga `· fatto il 18/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
