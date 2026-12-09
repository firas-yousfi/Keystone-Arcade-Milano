# M9 - T30 · Link all'app commerciale dalla Gestione

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 1 (ASSUNZIONE dell'assistente AI: Firas la conferma) |
| **Entro** | mercoledì 9/12 |
| **Ramo** | `m9-t30-link-all-app-commerciale` |
| **Dipende da** | M9 - T25 |
| **Sblocca** | M9 - T19, M9 - T20, M9 - T31 |

## Obiettivo

Dalla pagina Gestione, chi è entrato apre con un clic l'app commerciale (l'app di Power Apps con la planimetria 3D) in
una nuova scheda, senza cercarla. Dopo la modifica si ripubblica l'API su Azure.

## Contesto

- Issue #345. Firas ha dato il sì il 9/12.
- **Eccezione al congelamento di Azure.** M9 - T25 dice che dopo le 12:00 di mercoledì 9/12 Azure non si cambia più
  fino all'11/12. Per questa task **Firas ha concesso il 9/12 un'eccezione**: si ripubblica oggi. Vale solo per il jar
  di questa task, non per altre modifiche.
- **Chi pubblica.** Come per M9 - T15 e M9 - T25 pubblica Andrea Asselle, che ha l'accesso ad Azure. Il sì e il momento
  li dà Firas: non durante una prova generale o una demo.
- **Dove va il link.** Nella testata della Gestione, accanto a «Esci», dentro il riquadro di chi è entrato (`#chi`): lo
  script lo mostra solo dopo l'accesso, quindi il link non compare a chi non è entrato. Si vede anche quando la pagina
  rifiuta il ruolo (staff ed espositori): nasconderlo vorrebbe dire toccare lo script, che questa task non tocca.
- **L'indirizzo dell'app** lo dà Vincenzo. Finché non c'è, al suo posto c'è un segnaposto, e il jar non si pubblica.
- **La home pubblica non cambia**: il link è solo nella Gestione.

## Input

| Cosa | Dove |
|---|---|
| La pagina | `api/arcade/src/main/resources/static/gestione.html` |
| Lo stile del pulsante a pillola | `api/arcade/src/main/resources/static/css/comune.css` (`.pulsante`) |
| La testata delle pagine interne | `css/arcade.css` (`.barra-in`, `.chi`) e `css/tema-f.css` |
| Le prove delle pagine statiche | `api/arcade/src/test/java/it/keystone/arcade/PagineStaticheTest.java` |
| Come si pubblica e si controlla l'impronta | `docs/lavoro-svolto/M9/pagina-pubblica-online.md` (M9 - T25) |

## Cosa produrre

- In `gestione.html`, nella testata accanto a «Esci», un link con lo stile del pulsante a pillola di `comune.css`:
  testo «Apri l'app commerciale (planimetria 3D)», `target="_blank"`, `rel="noopener"`, `aria-label` «Apri l'app
  commerciale con la planimetria 3D (si apre in una nuova scheda)».
- Una prova in `PagineStaticheTest`: `gestione.html` ha il link con `target="_blank"` e `rel="noopener"`, `index.html`
  non lo ha.
- Il jar costruito da `main` dopo l'unione, pubblicato su Azure da Andrea Asselle col sì di Firas, con dimensione e
  SHA-256 uguali a quelli locali.
- `docs/lavoro-svolto/M9/link-app-commerciale.md` con cosa è cambiato, come è stato provato (anche a 320 px), la
  pubblicazione e cosa resta aperto.

## Passi

1. Crea il ramo `m9-t30-link-all-app-commerciale` da `origin/main` e spingilo.
2. Aggiungi il link in `gestione.html` con il segnaposto al posto dell'indirizzo. Controlla la testata da 320 a 1440 px:
   non deve scorrere di lato né andare a capo male.
3. Aggiungi la prova e lancia `bash prova.sh` da `api/arcade/`: tutti i test verdi.
4. Quando Vincenzo dà l'indirizzo dell'app, mettilo al posto del segnaposto e riprova.
5. Storico, casella, commit, push e pull request. Dopo l'unione: jar da `main`, pubblicazione col sì di Firas,
   controllo dell'impronta e del link online.

## Fatto quando

- In `gestione.html` c'è il link all'app commerciale con l'indirizzo vero, `target="_blank"` e `rel="noopener"`.
- `index.html` non ha il link.
- A 320 px la testata della Gestione non scorre di lato e non va a capo male.
- `bash prova.sh` dà tutti i test verdi, e il numero è scritto nello storico.
- Il jar su Azure ha la stessa dimensione e lo stesso SHA-256 del jar locale, e online il link apre l'app in una nuova
  scheda.
- Il file `docs/lavoro-svolto/M9/link-app-commerciale.md` c'è.
- Dopo il merge il ramo è cancellato, su GitHub e in locale (`git branch -d`, mai `-D`).

**Comando di prova:** da `api/arcade/`, `bash prova.sh` dà BUILD SUCCESS con 0 test falliti.

## Cosa NON fare

- Non toccare il JavaScript, gli `id` e le classi letti dagli script, l'API, la sicurezza e la home pubblica.
- Non pubblicare con il segnaposto, senza il sì di Firas o durante una prova generale o una demo.
- Non toccare il database di Azure, le impostazioni dell'App Service o le chiavi.
- Non scrivere nello storico password, chiavi, l'indirizzo di Azure o dati personali.

## Dati

Non lavora sui dati: cambia solo una pagina. Nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t30-link-all-app-commerciale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Dalla Gestione si apre l'app commerciale con la planimetria 3D in una nuova scheda`
- **Pull request:** titolo `M9 - T30 Link all'app commerciale dalla Gestione`, con `Closes #345` nel testo.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T30** …` e aggiungi in
  fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale
  (regola 6 di `AGENTS.md`).
