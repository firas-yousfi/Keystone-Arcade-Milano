# M4 - T8 · Raccolta M4

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m4-t8-raccolta-m4` |
| **Dipende da** | M4 - T1, M4 - T2, M4 - T3, M4 - T4, M4 - T5, M4 - T6, M4 - T7, M0 - T4 |
| **Sblocca** | la macrotask successiva |

## Obiettivo

Scrivere il riepilogo di M4 e produrre `docs/lavoro-svolto/M4/README-M4.docx`, il documento Word per il cliente. Chiude la macrotask: dopo questa task tutti sanno cosa è stato fatto e cosa resta.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6; analisi §4.1 n. 16). Per il cliente quel file è un Word.
- Il Word unisce i file `.md` di `docs/lavoro-svolto/M4/`: per primo `riepilogo-M4.md` (una pagina scritta qui), poi gli altri in ordine alfabetico. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente. Lo script è quello di M0 - T4.
- Le scelte motivate stanno già in `docs/decisioni/`: nel riepilogo si richiamano con il nome del file, non si ricopiano.
- Risultati attesi di M4: `app-backoffice.md`, `preventivo.md`, `contratto.md`, `acconti-e-saldi.md`, `prelazione-e-rinnovo.md`, `coda-anomalie.md` e `sconti-rinnovo-e-piu-stand.md` (solo se il cliente approva la proposta P4 e la task è fatta).
- **Novità del 21/11.** M4 - T7 (proposta P4) non è stata approvata il 5/11 e non si fa: la raccolta non la aspetta. Si chiude quando M4 - T3, T4, T5 e T6 sono fatte e documentate (i codici non si rinumerano).
- **Novità del 27/11.** M4 - T7 è scartata: nel riepilogo si scrive «non fatta: proposta non approvata dal cliente», non «in attesa del cliente».
- **Novità del 26/11.** Fra i documenti di M4 c'è anche `chiedi-approvazione.md`. `controllo-flusso-approvazione-sconti.md` è un controllo interno: lo script non lo mette nel Word.

## Input

| Cosa | Dove |
|---|---|
| Lavoro svolto di M4 | i file `.md` di `docs/lavoro-svolto/M4/` |
| Elenco e stato delle task | `docs/task/README-STATO.md` |
| Decisioni della macrotask | `docs/decisioni/` |
| Script | `scripts/raccolta/raccolta.mjs` (M0 - T4) e `scripts/raccolta/LEGGIMI.md` |

## Cosa produrre

- `docs/lavoro-svolto/M4/riepilogo-M4.md`: una pagina, in italiano.
- `docs/lavoro-svolto/M4/README-M4.docx`: il Word per il cliente, generato dallo script.

## Passi

1. Crea il ramo `m4-t8-raccolta-m4` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Controlla in `docs/task/README-STATO.md` che tutte le task di M4 siano spuntate. Una task proposta al cliente e non approvata si scrive nel riepilogo come «non fatta, in attesa del cliente».
3. Scrivi `docs/lavoro-svolto/M4/riepilogo-M4.md`: cosa è stato fatto (M4, back-office Power Apps), le decisioni prese (con il nome del file in `docs/decisioni/`), i numeri che il cliente può vedere, i limiti noti e cosa resta.
4. Lancia lo script: `node scripts/raccolta/raccolta.mjs M4`.
5. Apri il Word: copertina con logo, indice, tabelle leggibili.
6. Cercalo per intero: non devono comparire email o nomi di persone esterne al team, né il nome dello strumento di assistenza.
7. Commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M4/README-M4.docx` esiste e si apre.
- Il riepilogo sta in una pagina e dice fatto, decisioni, limiti e cosa resta.
- Tutte le task di M4 sono spuntate in `docs/task/README-STATO.md` o motivate nel riepilogo.
- Nessun dato personale nel documento.
- Dopo il merge in `main` il ramo `m4-t8-raccolta-m4` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M4 && ls -l docs/lavoro-svolto/M4/README-M4.docx
```

## Cosa NON fare

- Non riscrivere i risultati delle altre task: se c'è un errore, si corregge nel file della task e si rilancia lo script.
- Non aggiungere o togliere task dal piano.
- Non ricopiare nel riepilogo il testo delle decisioni.
- Non scrivere dati personali nel documento per il cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m4-t8-raccolta-m4`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente ha il documento di avanzamento di M4, back-office Power Apps`
- **Pull request:** titolo `M4 - T8 Raccolta M4`. Nel testo scrivi cosa contiene il riepilogo e cosa non era finito.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T8** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
