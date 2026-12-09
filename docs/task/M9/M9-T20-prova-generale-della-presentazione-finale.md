# M9 - T20 · Prova generale della presentazione finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | mercoledì 9/12 |
| **Ramo** | `m9-t20-prova-generale-della-presentazione-finale` |
| **Dipende da** | M9 - T2 (solo il passo 5, la rotazione di password e chiavi), M9 - T17, M9 - T18, M9 - T19, M9 - T25, M9 - T26 |
| **Sblocca** | M9 - T4 |

## Obiettivo

Provare la presentazione finale dell'11/12 una volta intera con i relatori, mockup, speech e demo, scrivere i tempi misurati, correggere quello che si inceppa e preparare i Word per i relatori e per chi porta il PC.

## Contesto

- **Nota dell'8/12.** Mercoledì la catena è: M9 - T25 (online entro le 11:00), poi M9 - T19 (Alessio, fino a circa le 14:00), poi questa task (dalle 15:00). Se uno dei tre slitta, la prova generale passa a giovedì 10/12 mattina e M9 - T4 al pomeriggio.
- **Nota del 9/12.** Dopo `docs/decisioni/2026-12-09-presentazione-finale-in-html.md` la presentazione che si proietta è
  `Presentazione finale/presentazione-finale.html`, e i due PowerPoint sono il piano B; i relatori sono due: Vincenzo
  Angellotti presenta le slide e Andrea Asselle fa la demo. Dove questa scheda dice altro (il `.pptx` come presentazione
  principale, «tre o quattro» relatori) vale la decisione. In sala si provano anche l'HTML a schermo intero, le note e il
  cronometro (tasti **F**, **N**, **T**), i pulsanti della demo, il ritorno con Alt+Tab e la cartella `foto/` sul PC. Si
  confermano le due scelte che la decisione lascia aperte (l'ordine delle slide e la frase sulle uscite): **decide Firas**.
  Lo strumento per i Word, adattato allo speech a due voci, è `_fuori-repository/presentazione-sal/crea-word-finale.mjs`.
- Questa task è il passo 6 di M8 - T13 (la prova con il cronometro) per la presentazione finale. Per il SAL 2 la sezione «Prove con il cronometro» di `copione-demo.md` non ha tempi scritti: qui si scrivono.
- Si fa dopo il cambio di password e chiavi di M9 - T2: la prova usa i valori nuovi. Le password si danno ai relatori in privato.
- La prova mostra anche la pagina pubblica online (anteprima con lo staff e il simulatore) e la Home e «Affollamento» dell'app, come scritto in `istruzioni-demo-finale.md` (M9 - T19).
- Se M9 - T25 non è online entro mercoledì 9/12 alle 11:00, la prova generale passa a giovedì 10/12 mattina e M9 - T4 al pomeriggio. Dopo le 12:00 di mercoledì Azure non si cambia più fino all'11/12.
- I relatori sono tre o quattro (li ha scelti Firas). Chi porta il PC e chi approva alla demo devono esserci.
- **Word per i relatori.** Gli strumenti per produrli sono in `_fuori-repository/presentazione-sal/` (sul computer di Firas): leggono `speech-sal.md` e `istruzioni-pc-demo.md`. Vanno adattati per leggere `speech-presentazione-finale.md` e `istruzioni-demo-finale.md`; i Word vanno in `Presentazione finale/` (`speech-finale.docx`, `istruzioni-demo-finale.docx`). Il PowerPoint della presentazione c'è già (`presentazione-finale.pptx`, M9 - T17): i Word sono solo lo speech e le istruzioni della demo.
- La prova si fa **prima** di scrivere «fatto»: se i tempi superano la durata, si accorcia lo speech o la demo, non si corre.
- Niente dati personali, email, password nel file e nelle schermate. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Presentazione | `Presentazione finale/presentazione-finale.pptx` e, come piano B, `presentazione-finale-piano-b.pptx` (M9 - T17): da provare in sala, con il passaggio alla demo e il ritorno alle slide, e con il passaggio al piano B |
| Speech e durata | `docs/lavoro-svolto/M9/speech-presentazione-finale.md` (M9 - T18) |
| Istruzioni della demo | `docs/lavoro-svolto/M9/istruzioni-demo-finale.md` (M9 - T19) |
| Strumenti per i Word | `_fuori-repository/presentazione-sal/` (solo sul computer di Firas) |
| Modello del cronometro | `docs/lavoro-svolto/M8/copione-demo.md` (sezione 5) |

## Cosa produrre

- `docs/lavoro-svolto/M9/prova-generale-finale.md`: data, chi c'era, i tempi misurati per ogni parte (speech e demo), cosa si è inceppato, cosa è stato corretto, cosa resta aperto.
- `Presentazione finale/speech-finale.docx` e `Presentazione finale/istruzioni-demo-finale.docx`.

## Passi

1. Crea il ramo `m9-t20-prova-generale-della-presentazione-finale` da `origin/main` e spingilo.
2. Metti d'accordo con i relatori un'ora per la prova (mercoledì 9/12 al più tardi: il 10/12 resta per correggere).
3. Accendi tutto seguendo `istruzioni-demo-finale.md`, a partire dalla rete della sede. Metti il mockup a schermo intero.
4. Fai la presentazione intera, con il cronometro: parti dello speech, passaggio alla demo, demo. Scrivi i tempi per parte.
5. Se supera la durata, accorcia; se un numero della demo non coincide con quello scritto, scrivi la causa e non cambiarlo. Rifai le parti corrette.
6. Prova una volta il piano B senza rete, con il Wi-Fi spento davvero: i comandi del piano B che non erano stati provati (`piano-b-senza-rete.md`, `istruzioni-pc-demo.md`), Power BI Desktop con il `.pbix` senza rete e il comando degli ingressi di oggi. Registra i tre video dello schermo del piano B di livello 2 (`copione-demo.md`, sezione 3) e tienili sul PC della demo.
7. Adatta gli strumenti e produci i due Word; controlla il testo dai file (`unzip -p … word/document.xml`): nessun indirizzo email, nessuna password.
8. Scrivi `prova-generale-finale.md`. Commit, push e pull request.

## Fatto quando

- La presentazione intera è stata fatta una volta con i relatori e sta nella durata confermata da Firas (tempi scritti per parte).
- Il piano B senza rete è stato provato una volta e i tre video del piano B di livello 2 sono sul PC della demo.
- Ogni numero detto e mostrato coincide con la prova da cui viene.
- I due Word ci sono in `Presentazione finale/` e non hanno email o password.
- Il file `docs/lavoro-svolto/M9/prova-generale-finale.md` c'è e dice chi c'era, i tempi, cosa si è corretto e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t20-prova-generale-della-presentazione-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '@' docs/lavoro-svolto/M9/prova-generale-finale.md   # 0
grep -c -i -E 'claude|password *[:=]' docs/lavoro-svolto/M9/prova-generale-finale.md   # 0
```

## Cosa NON fare

- Non scrivere «fatto» senza i tempi misurati.
- Non toccare Azure, nemmeno il firewall, senza il tuo sì; non lanciare `npm run demo -- --togli`.
- Non cambiare un numero per farlo tornare.
- Non scrivere password nei Word.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire. Per la demo si usano solo dati dimostrativi.

## Consegna

- **Ramo:** `m9-t20-prova-generale-della-presentazione-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La presentazione finale è stata provata con i relatori, con i tempi scritti e i Word pronti`
- **Pull request:** titolo `M9 - T20 Prova generale della presentazione finale`. Nel testo scrivi i tempi e chi c'era.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T20** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
