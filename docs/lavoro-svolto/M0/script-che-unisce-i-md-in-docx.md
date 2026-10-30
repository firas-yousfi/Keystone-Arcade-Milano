# M0 - T4 · Script che unisce i `.md` in `.docx`

Autore: Firas Yousfi (BID) · fatto il 30/10/2026 · ramo `m0-t4-script-che-unisce-i-md-in-docx`

## Cosa ho fatto

- `scripts/raccolta/raccolta.mjs`, `package.json`, `package-lock.json` e `LEGGIMI.md`. Si lancia con
  `node scripts/raccolta/raccolta.mjs M0` e crea `docs/lavoro-svolto/M0/README-M0.docx`.
- Il Word ha: copertina con il logo Keystone, «ARCADE Milano», il nome della macrotask, «Team Keystone» e la data;
  l'indice con i numeri di pagina; un capitolo per ogni file; tabelle con la riga d'intestazione che si ripete,
  elenchi, citazioni e blocchi di codice; testata e «Pagina X di Y». I colori sono quelli del logo: blu notte e
  verde acqua.
- In `.gitignore` ho aggiunto `node_modules/` e `docs/lavoro-svolto/*/README-*.docx`.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| `node scripts/raccolta/raccolta.mjs M0` | crea `README-M0.docx`, 3 file uniti, uscita 0 |
| Il file è un Word valido? | zip integro, 21 parti XML tutte ben formate, nessuno stile definito due volte |
| Tabelle | 3 nel Word, 3 nei `.md`; ognuna è una tabella vera, larga quanto il testo |
| Logo | 1 immagine nella copertina |
| Indice | 16 voci, ognuna con il suo segnalibro; i numeri di pagina ci sono |
| Il testo dei `.md` c'è tutto? | 134 voci di testo, 0 mancanti |
| «Prima di iniziare leggi» nel Word | assente: ci sono solo i file di `docs/lavoro-svolto/M0/` |
| Nel Word compaiono nomi di strumenti? | no, nemmeno nei metadati (autore: Firas Yousfi) |
| `node scripts/raccolta/raccolta.mjs M9` | errore chiaro, uscita 1, nessun file creato |
| Argomento mancante o sbagliato (`M10`, `../M0`) | messaggio d'uso, uscita 2 |
| Clone nuovo, `npm ci`, senza logo | copertina senza logo, nessun errore |
| `git status` | `node_modules/` e il Word non compaiono |
| File di prova con elenchi annidati e numerati che ripartono, caselle, citazione, codice con tabulazioni e `<` `&` `>`, tabella con allineamenti, link, immagine presente e mancante, file senza titolo, `riepilogo-M7.md` | tutto presente nell'ordine giusto, 0 voci mancanti, XML ben formato |

**Rimetti il difetto.** Con una frase aggiunta a un `.md` dopo aver generato il Word, il controllo del testo
segnala 1 voce mancante. Con «Prima di iniziare leggi» scritto in un file di `docs/lavoro-svolto/M0/`, la
ricerca la trova nel Word. Ho tolto il difetto e rigenerato: tornano 0 mancanti e «assente».

**Cosa non ho potuto provare.** Su questo computer non ci sono né Word né LibreOffice, quindi non ho visto il
documento disegnato: ho controllato la struttura del file, non l'aspetto. Copertina, indice e una tabella (passo 7
della task) li guarda Firas aprendo il Word.

## Cosa ho deciso

- **`docx` per costruire il Word e `marked` per leggere il Markdown**, non un convertitore già fatto.
  `markdown-docx` espone solo tema e metadati: non fa copertina con logo, indice né piè di pagina. Le versioni e le
  date sono nel `LEGGIMI.md`.
- **Il Word non va su GitHub.** Ha il logo dentro e il logo non deve stare nel repository: `.gitignore` ignora
  `README-*.docx`. Il Word si rigenera con un comando e lo manda Firas. Se invece lo si vuole nel repository, il
  logo ci finisce dentro il Word.
- **I numeri di pagina dell'indice li scrive lo script (stimati)**, non Word. L'alternativa, chiedere a Word di
  aggiornarli all'apertura, fa comparire al cliente un avviso sui «campi che potrebbero fare riferimento ad altri
  file».
- **Ordine dei capitoli: alfabetico, come scritto nella task**, con `riepilogo-Mn.md` per primo.
- **Il nome della macrotask** è il titolo di `docs/task/README-STATO.md` senza la parte tra parentesi, che è per il
  team (date dei SAL e simili).

## Cosa resta aperto

1. **Guardare il Word di M0** con Word: copertina con logo, indice, una tabella. Se un numero di pagina
   dell'indice non torna: tasto destro sull'indice e «Aggiorna campo».
2. **L'ordine alfabetico non segue i codici delle task.** Nel Word di M0 i capitoli vengono T2, T3, T1. Per
   cambiarlo, i nomi dei file dovrebbero avere un prefisso: lo decide Firas.
3. **M0 - T5:** nel Word di M0 compare `nome.cognome@esempio.it`, l'indirizzo d'esempio della pagina Git, e la task
   chiede di cercare le email nel documento. Va cambiato nella pagina Git o tolto prima della raccolta.
