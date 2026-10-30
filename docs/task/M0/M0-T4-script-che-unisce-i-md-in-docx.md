# M0 - T4 · Script che unisce i `.md` in `.docx`

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | lunedì 2/11 |
| **Ramo** | `m0-t4-script-che-unisce-i-md-in-docx` |
| **Dipende da** | M0 - T1 |
| **Sblocca** | nessuna |

## Obiettivo

Un comando che prende il lavoro svolto di una macrotask in `docs/lavoro-svolto/Mn/` e produce `docs/lavoro-svolto/Mn/README-Mn.docx`, il Word per il cliente, con copertina Keystone e indice.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6). Per il cliente è un Word. La raccolta (ultima task di ogni macrotask) lancia questo script.
- Cosa si unisce: tutti i `.md` di `docs/lavoro-svolto/Mn/`, cioè `riepilogo-Mn.md` (una pagina di Firas) più i risultati delle task. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente.
- Si installa solo dentro il progetto: lo script vive in `scripts/raccolta/` con le sue dipendenze lì dentro. `node` è già sul computer.
- Il logo è `mockup/LOGO/keystone-logo-ritagliato.png`; colori blu e verde acqua (analisi §2). Il logo **non è nel repository** (è solo sul computer di Firas, che lancia lo script): se il file manca, lo script fa la copertina senza logo, senza errori.

## Input

| Cosa | Dove |
|---|---|
| Logo (solo sul computer di Firas, non nel repository) | `mockup/LOGO/keystone-logo-ritagliato.png` |
| File d'esempio per la prova | `docs/lavoro-svolto/M0/git-per-il-bad.md` (M0 - T3) |
| Chi lancia lo script | le raccolte di ogni macrotask (M0 - T5, M1 - T11, M2 - T17 …) |

## Cosa produrre

- `scripts/raccolta/raccolta.mjs`, `package.json` e `LEGGIMI.md` di una decina di righe (come si lancia, cosa unisce, cosa non unisce).
- Aggiunta di `node_modules/` a `.gitignore`.
- `docs/lavoro-svolto/M0/script-che-unisce-i-md-in-docx.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m0-t4-script-che-unisce-i-md-in-docx` da `origin/main` e spingilo.
2. Scegli come generare il Word: confronta almeno due librerie npm (una che costruisce `.docx` da codice e un convertitore da Markdown) leggendo la documentazione ufficiale e la data dell'ultima versione. Scrivi la scelta in tre righe nel `LEGGIMI.md`. Installa solo in `scripts/raccolta/` (`npm install` lì dentro, mai `-g`).
3. Lo script riceve la macrotask (`node scripts/raccolta/raccolta.mjs M1`), mette per primo `riepilogo-M1.md`, poi gli altri `.md` di `docs/lavoro-svolto/M1/` in ordine alfabetico (ignora i file che non sono `.md`, come `.gitkeep`).
4. Il Word ha: copertina (logo Keystone, «ARCADE Milano», nome della macrotask, data, «Team Keystone»), indice dai titoli, un titolo per ogni file, tabelle, elenchi e blocchi di codice ben resi, numeri di pagina.
5. Se la macrotask non ha risultati, lo script esce con un errore chiaro e non crea un Word vuoto.
6. Provalo su `M0`: `docs/lavoro-svolto/M0/git-per-il-bad.md` deve diventare un capitolo, con la sua tabella.
7. Apri il Word con Word (o un altro programma) e guarda copertina, indice e una tabella.
8. Aggiungi `node_modules/` a `.gitignore`. Commit, push e pull request.

## Fatto quando

- `node scripts/raccolta/raccolta.mjs M0` crea `docs/lavoro-svolto/M0/README-M0.docx` senza errori.
- Il Word si apre, ha la copertina con il logo, l'indice, e le tabelle sono tabelle.
- Nel Word ci sono solo i file di `docs/lavoro-svolto/M0/`: cerca «Prima di iniziare leggi» con la ricerca di Word, non deve esserci (le istruzioni delle task non vanno al cliente).
- L'installazione è solo in `scripts/raccolta/`; `git status` non mostra `node_modules/`.
- Con `M9` (nessun risultato) lo script si ferma con un messaggio chiaro.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M0
node scripts/raccolta/raccolta.mjs M9 || echo "errore chiaro, come previsto"
git status --short
```

## Cosa NON fare

- Non installare niente sul computer fuori da `scripts/raccolta/` (niente `npm install -g`, niente programmi di conversione).
- Non unire i file di `docs/task/`: sono istruzioni per il team, non vanno al cliente.
- Non mettere dati personali nei documenti di prova.
- Non committare `node_modules/`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m0-t4-script-che-unisce-i-md-in-docx`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Ogni macrotask può diventare un documento Word per il cliente con un solo comando`
- **Pull request:** titolo `M0 - T4 Script che unisce i `.md` in `.docx``. Nel testo scrivi quale libreria hai scelto e perché, come si lancia lo script, cosa hai provato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M0 - T4** …` e aggiungi in fondo alla riga `· fatto il 2/11` (la data vera).
