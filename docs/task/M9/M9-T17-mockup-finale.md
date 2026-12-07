# M9 - T17 · Mockup finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 6 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t17-mockup-finale` |
| **Dipende da** | M9 - T12, M9 - T14, M9 - T16, M9 - T23 |
| **Sblocca** | M9 - T20, M9 - T4 |

## Obiettivo

Fare la presentazione finale dell'11/12 in PowerPoint (decisione di Firas del 7/12 sera, `docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`): racconta chi siamo (Keystone e tutto il team), cosa ci ha chiesto il cliente e come l'abbiamo fatto, passa all'applicazione dal vivo e, dopo la demo, torna nello stesso PowerPoint con i problemi risolti e la chiusura.

## Contesto

- Decisione di Firas del 3/12: il mockup finale è «tipo quello del SAL 1 e del SAL 2» e deve raccontare tutto il team, cosa è stato fatto, le tecnologie, le decisioni e gli errori e come sono stati risolti; poi si mostra come funziona l'applicazione. I contenuti sono quelli di M9 - T16 (`scaletta-presentazione-finale.md`): qui non se ne inventano altri.
- **La grafica è quella della pagina pubblica, la variante F** (decisione di Firas del 7/12: `docs/decisioni/2026-12-07-mockup-finale-con-la-grafica-del-sito.md`): `mockup/sito/variante-f.html`, `variante-f.css` e `variante-f.js`, con i colori come variabili e solo il tema scuro. Non è più quella del SAL 1. Parti da F così com'è: M9 - T27 (ora di Vincenzo) rifinisce lo stesso giorno la home vera e **non la aspetti**; a fine lavoro rileggi cosa ha cambiato in `css/affollamento.css` (la pagina vera: M9 - T24 è già unita; `mockup/sito/variante-f.css` non cambia) e porti le correzioni dei componenti che usi. BAD e BID si distinguono con due colori presi dalle variabili di F, con contrasto del testo di almeno 4,5:1. **Dal 7/12 sera i colori sono quelli della palette sobria della presentazione** (blu notte e verde acqua del logo, celeste per il BID e corallo per il BAD, senza viola né neon), non quelli accesi di F: `docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`.
- **Nota dell'8/12.** Martedì non si sa ancora se M9 - T25 sarà online il 9/12 entro le 11:00. Prepara la parte sulla pagina pubblica nei due modi («funzione online» e «pronta, non ancora online») e tieni quello vero mercoledì, dopo M9 - T25, con una correzione al file. I contenuti li prendi dalla scaletta aggiornata di M9 - T16 (martedì entro le 10:00): fino ad allora lavora sulla grafica e sulla struttura.
- **Il formato è un PowerPoint** (decisione del 7/12 sera): il file è uno solo, `Presentazione finale/presentazione-finale.pptx`, con foto del team e logo dentro (come `SAL 2/presentazione-sal2.pptx`). Lo script che lo rifà, le foto e il logo sono sul computer di Firas, in `_fuori-repository/` (non nel repository: `AGENTS.md`, riga «Mockup e materiali di ogni SAL»).
- La cartella è nuova e ha un nome suo: `Presentazione finale/` alla radice del repository (decisione del 6/11: la presentazione finale non è un SAL). `AGENTS.md` va aggiornato con la riga corrispondente.
- **Cosa non c'è non si mostra come se ci fosse.** Passaporto e sconti progressivi stanno solo in «Per il 2027», come proposte. **La pagina pubblica con l'affollamento e la Home dell'app sono funzioni** (M9 - T21…T27), ma solo se M9 - T25 è online il 9/12: se lo è, stanno in «come funziona l'applicazione», con una nota («fino al 18/12 senza accesso la pagina dice "nessun dato": i livelli si vedono con lo staff e il simulatore, dati simulati»); se non lo è, stanno in «Per il 2027» come «pronta, non ancora online».
- Le schermate dell'applicazione servono come ripiego se la demo non parte (M9 - T19): niente email, dati personali, dati di minori, password.
- Ogni numero coincide con la prova da cui viene (`docs/lavoro-svolto/M9/confronto-dei-numeri.md` di M9 - T12 per i confronti; le prove di M8 per gli altri). Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Contenuti, parti e tempi | `docs/lavoro-svolto/M9/scaletta-presentazione-finale.md` (M9 - T16) |
| Grafica | `mockup/sito/variante-f.html`, `variante-f.css`, `variante-f.js` (variante F); la home vera, rifinita da M9 - T27, è in `api/arcade/src/main/resources/static/css/affollamento.css` |
| Struttura delle pagine e foto dentro il file | `SAL 1/keystone-arcade-milano.html` |
| Stile e testi già detti al cliente | `SAL 2/presentazione-sal2.pptx` e `docs/lavoro-svolto/M8/presentazione-sal.md` |
| Cosa ha risposto il cliente il 4/12 | `docs/lavoro-svolto/M9/esito-sal2.md` (M9 - T14) |
| Numeri | `docs/lavoro-svolto/M9/confronto-dei-numeri.md` (M9 - T12) |
| Foto del team e logo | `_fuori-repository/` (solo sul computer di Firas) |

## Cosa produrre

- `Presentazione finale/presentazione-finale.pptx`: un solo file, con foto e logo dentro, che si apre in PowerPoint su qualsiasi computer. Slide, nell'ordine di Firas: **Keystone** (chi siamo), **il team** (tutti e sette, con la squadra e cosa ha fatto ognuno), **cosa ci ha chiesto il cliente e cosa abbiamo fatto**, **le tecnologie e le scelte**, **«Apriamo l'applicazione»** (la demo dal vivo), **i problemi gravi trovati e risolti**, **per il 2027**, **la chiusura**. Le schermate delle tre fasi non sono qui: stanno nel piano B.
- `Presentazione finale/presentazione-finale-piano-b.pptx`: tutte le slide, visibili e in ordine (le nove più «Le altre scelte» e le schermate di prima, durante e dopo); si usa al posto del file principale se la demo dal vivo non parte.
- `docs/lavoro-svolto/M9/mockup-finale.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.
- `AGENTS.md`: la riga di `Presentazione finale/` c'è già (aggiornata il 7/12 con la grafica del sito); a fine lavoro controlla che dica il vero e che la data della presentazione finale sia nella tabella delle date.

## Passi

1. Crea il ramo `m9-t17-mockup-finale` da `origin/main` e spingilo.
2. Parti dalla variante F (`mockup/sito/variante-f.*`) per la grafica e dall'ordine di Firas del 7/12 per le slide; i testi sono quelli della scaletta.
3. Aggiungi le schermate dell'applicazione (le tre fasi) prese dall'app vera, senza dati personali. Per la pagina pubblica prendi la schermata dalla pagina vera se M9 - T24 è unita, altrimenti da `variante-f.html` con lo scenario «dati simulati», e scrivilo sotto la schermata.
4. Controlla ogni numero contro la sua prova.
5. Apri il file su un altro computer, senza le cartelle delle foto: foto e logo si vedono.
6. Controlla `AGENTS.md` (la riga di `Presentazione finale/` c'è già) e scrivi `docs/lavoro-svolto/M9/mockup-finale.md`. Commit, push e pull request.
7. Scrivi a Vincenzo (M9 - T18) che il mockup è unito: controlla che l'ordine delle parti coincida con quello dello speech.

## Fatto quando

- Il file `Presentazione finale/presentazione-finale.pptx` si apre in PowerPoint su un altro computer con foto e logo, e le slide sono nell'ordine della decisione del 7/12.
- Tutti e sette i membri del team ci sono, con la squadra giusta.
- La grafica ha l'impostazione della variante F (`mockup/sito/`) ma con la palette sobria della decisione del 7/12 sera (`docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`), non quella del SAL 1; niente scritta in fondo alle slide e margini uguali in tutte.
- Ogni numero coincide con la sua prova.
- Non ci sono email, password, dati personali o di minori, né funzioni non fatte presentate come fatte.
- `AGENTS.md` dice che cosa c'è in `Presentazione finale/`.
- Il file `docs/lavoro-svolto/M9/mockup-finale.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t17-mockup-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
unzip -p "Presentazione finale/presentazione-finale.pptx" 'ppt/slides/*.xml' 'ppt/notesSlides/*.xml' | grep -a -o -E '[A-Za-z0-9._-]+@[A-Za-z0-9.-]+' | wc -l   # 0
unzip -p "Presentazione finale/presentazione-finale.pptx" 'ppt/slides/*.xml' 'ppt/notesSlides/*.xml' | grep -a -c -i -E 'password *[:=]'   # 0
```

## Cosa NON fare

- Non mostrare dati personali veri, indirizzi email o schermate con password.
- Non presentare passaporto e sconti progressivi come funzioni: sono proposte. Non presentare la pagina pubblica come online se M9 - T25 non lo è.
- Non cambiare un numero per farlo tornare: se non coincide con la prova, scrivi la causa.
- Non rifare il PowerPoint del SAL 2 né toccare `SAL 2/`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t17-mockup-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La presentazione finale in PowerPoint racconta il team, le scelte e i problemi risolti, e lascia il posto alla demo dal vivo`
- **Pull request:** titolo `M9 - T17 Mockup finale`. Nel testo scrivi su quale computer hai aperto il file.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T17** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
