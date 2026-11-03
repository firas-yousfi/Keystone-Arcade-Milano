# M2 - T17 · Raccolta M2

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m2-t17-raccolta-m2` |
| **Dipende da** | M2 - T1, M2 - T2, M2 - T3, M2 - T4, M2 - T5, M2 - T6, M2 - T7, M2 - T8, M2 - T9, M2 - T10, M2 - T11, M2 - T12, M2 - T13, M2 - T14, M2 - T15, M2 - T16, M0 - T4 |
| **Sblocca** | la macrotask successiva |

## Obiettivo

Scrivere il riepilogo di M2 e produrre `docs/lavoro-svolto/M2/README-M2.docx`, il documento Word per il cliente. Chiude la macrotask: dopo questa task tutti sanno cosa è stato fatto e cosa resta.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6; analisi §4.1 n. 16). Per il cliente quel file è un Word.
- Il Word unisce i file `.md` di `docs/lavoro-svolto/M2/`: per primo `riepilogo-M2.md` (una pagina scritta qui), poi gli altri in ordine alfabetico. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente. Lo script è quello di M0 - T4.
- Le scelte motivate stanno già in `docs/decisioni/`: nel riepilogo si richiamano con il nome del file, non si ricopiano.
- Risultati attesi di M2: `diagramma-er.md`, `dizionario-dati.md`, `tabelle-commerciali.md`, `adattatore-biglietteria.md`, `adattatore-tornelli.md`, `adattatore-visite.md`, `aggancio-contratti-2024.md`, `dati-commerciali-caricati.md`, `regole-e-quarantena.md`, `viste-kpi.md`, `accesso-espositore-e-minori.md`, `rapporto-qualita.md`, `congelamento-schema-v1.md`, `decisione-presenze-permanenza-capienze.md`, `decisione-contatti-2025.md` e `vista-rinnovi.md`.

## Input

| Cosa | Dove |
|---|---|
| Lavoro svolto di M2 | i file `.md` di `docs/lavoro-svolto/M2/` |
| Elenco e stato delle task | `docs/task/README-STATO.md` |
| Decisioni della macrotask | `docs/decisioni/` |
| Script | `scripts/raccolta/raccolta.mjs` (M0 - T4) e `scripts/raccolta/LEGGIMI.md` |

## Cosa produrre

- `docs/lavoro-svolto/M2/riepilogo-M2.md`: una pagina, in italiano.
- `docs/lavoro-svolto/M2/README-M2.docx`: il Word per il cliente, generato dallo script.

## Passi

1. Crea il ramo `m2-t17-raccolta-m2` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Controlla in `docs/task/README-STATO.md` che tutte le task di M2 siano spuntate. Una task proposta al cliente e non approvata si scrive nel riepilogo come «non fatta, in attesa del cliente».
3. Scrivi `docs/lavoro-svolto/M2/riepilogo-M2.md`: cosa è stato fatto (M2, modello dati e caricamento), le decisioni prese (con il nome del file in `docs/decisioni/`), i numeri che il cliente può vedere, i limiti noti e cosa resta.
4. Lancia lo script: `node scripts/raccolta/raccolta.mjs M2`.
5. Apri il Word: copertina con logo, indice, tabelle leggibili.
6. Cercalo per intero: non devono comparire email o nomi di persone esterne al team, né il nome dello strumento di assistenza.
7. Commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M2/README-M2.docx` esiste e si apre.
- Il riepilogo sta in una pagina e dice fatto, decisioni, limiti e cosa resta.
- Tutte le task di M2 sono spuntate in `docs/task/README-STATO.md` o motivate nel riepilogo.
- Nessun dato personale nel documento.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M2 && ls -l docs/lavoro-svolto/M2/README-M2.docx
```

## Cosa NON fare

- Non riscrivere i risultati delle altre task: se c'è un errore, si corregge nel file della task e si rilancia lo script.
- Non aggiungere o togliere task dal piano.
- Non ricopiare nel riepilogo il testo delle decisioni.
- Non scrivere dati personali nel documento per il cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m2-t17-raccolta-m2`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente ha il documento di avanzamento di M2, modello dati e caricamento`
- **Pull request:** titolo `M2 - T17 Raccolta M2`. Nel testo scrivi cosa contiene il riepilogo e cosa non era finito.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T17** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
