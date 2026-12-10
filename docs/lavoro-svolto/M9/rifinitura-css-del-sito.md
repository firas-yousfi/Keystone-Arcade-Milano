Autore: Alessio Bonina (BID) · fatto il 9/12/2026 · ramo m9-t31-rifinitura-css-del-sito

# M9 - T31 · Rifinitura CSS del sito

## Cosa ho fatto

Ho rifinito solo l'aspetto della home e delle cinque pagine interne, cambiando soltanto tre fogli di stile. HTML, JavaScript, Java e API non sono stati toccati.

- **comune.css** (fermo, nessun movimento, nessun `url()` nuovo): scrollbar sottile nei colori del sito, selezione del testo magenta, ombra morbida sotto la testata, un velo viola attorno alle schede in vetro, pulsanti con bagliore rosa sotto il mouse e `:active` che li schiaccia un poco, bordo viola sui pulsanti con `aria-pressed="true"`, nessuna reazione sui pulsanti spenti.
- **tema-f.css** (fermo): nelle tabelle la riga sotto il mouse si illumina, i campi sotto il mouse prendono il bordo magenta, alone più morbido sulle barre dei giorni e sulle colonne delle ore del portale.
- **affollamento.css** (solo home, qui c'è il movimento): ingresso della riga di stato, del titolo, dell'avviso e dell'area riservata (salgono e compaiono una volta sola), sfumatura della parola evidenziata del titolo che scorre piano, bagliore rosa sulle schede dell'area riservata sotto il mouse. La mappa 3D non ha nessun effetto nuovo.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| `node contrasto-tema-f.mjs` | Verde: 23 coppie su 23 sopra il minimo, uscita 0 |
| Ricerca di `animation`, `transition`, `@keyframes`, `url(` in comune.css | Solo i sette `@font-face` dei caratteri |
| Ricerca di animazioni, `url(`, `backdrop-filter`, `prefers-color-scheme`, `@import`, `http` in tema-f.css | Nessuna riga |
| Nomi dei `@keyframes` di affollamento.css | I cinque di prima più `ingresso-home` e `sfumatura-titolo`, nessuno doppio |
| `bash prova.sh` | BUILD SUCCESS, 405 test, 0 falliti, 0 errori |
| Home, animazioni in corso con «Ferma animazioni» premuto | 0 |
| Home, animazioni in corso senza premerlo | 25 |
| Contrast issues di Chrome (CSS overview) | Vuota su accedi, scansione, Gestione, portale e cruscotto |
| Gestione (amministratore, scheda «Listino») a larghezza normale e a 320 px | Nessun testo tagliato, nessuno scorrimento di lato; il pulsante dell'app commerciale c'è ancora |
| Portale (espositore) a larghezza normale e a 320 px | Nessun testo tagliato, nessuno scorrimento di lato |
| Cruscotto (staff, 20/12/2025, «Dati reali») a larghezza normale e a 320 px | Nessun testo tagliato, nessuno scorrimento di lato |
| Utenti di prova (admin.t31, staff.t31, espositore.t31) | Creati nel database locale e cancellati: `DELETE 3`, utenti 5 prima e 5 dopo |

Non ho provato: le schermate «prima» e «dopo» (non fatte), le larghezze di 360, 768, 1024 e 1440 px su Gestione, portale e cruscotto, il focus con la tastiera su ogni elemento, lo zoom al 200%.

## Cosa ho deciso

- Il movimento sta solo in affollamento.css, come da scheda: comune.css e tema-f.css restano fermi, per le due prove di PagineStaticheTest e per le decisioni del 7/12 e dell'8/12. Nelle pagine interne gli effetti al passaggio del mouse sono quindi cambi immediati di colore, bordo e ombra.
- La mappa 3D della home non ha animazioni nuove, per non farla sfarfallare.
- Nessun colore di testo nuovo: le coppie di contrasto non sono cambiate e contrasto-tema-f.mjs non è stato toccato.

<!-- solo team -->
## Cosa resta aperto

- Le schermate prima e dopo non ci sono.
- Le larghezze e i controlli elencati sopra come «non provati» vanno ripetuti, se serve, prima della pubblicazione.
- La pubblicazione su Azure non è di questa task: serve il sì di Firas, anche per l'eccezione al congelamento.
## Il jar costruito da main

Dopo l'unione della pull request #350 (commit di merge 0c607b3) ho costruito il jar da main con `bash prova.sh package`: 405 test, 0 falliti, BUILD SUCCESS.

| Dato | Valore |
|---|---|
| File | target/arcade-0.0.1-SNAPSHOT.jar |
| Dimensione | 28.690.919 byte |
| SHA-256 | 866e2d57e1b42ee0c3dcc7a250545bc2db24ddfb840cf9d186729563697117b6 |

Firas ha deciso che la pull request la univo io e ha dato il sì alla pubblicazione su Azure, con l'eccezione al congelamento solo per questo jar. Il messaggio per la pubblicazione è stato mandato il 9/12 a chi ha l'accesso ad Azure; l'esito del deploy lo scrive chi pubblica. Le schermate prima e dopo non servono (Firas, 9/12).


## Pubblicazione su Azure

Il 10/12 Alessio ha riferito che il jar è stato pubblicato su Azure da chi ha l'accesso, col sì di Firas. Il deploy e i suoi controlli (dimensione, SHA-256, pagine online) li ha fatti chi pubblica: qui non li ripeto e non li ho ricontrollati. Nessuna password, chiave o indirizzo è scritto in questo file.

<!-- fine solo team -->
## Chiusura (10/12, Firas Yousfi)

**Online<!-- solo team --> davvero<!-- fine solo team --> dalle 16:25 del 10/12.**<!-- solo team --> Nel pomeriggio, confrontando i file, su Azure c'erano ancora i tre fogli di stile di prima di questa task. Sono saliti con il pacchetto di M9 - T32, che li contiene (SHA-256 `21bbf3e2…a5495e`); dopo la pubblicazione i file online coincidono con quelli del pacchetto.<!-- fine solo team -->

I controlli che qui sopra risultavano non fatti, sul pacchetto pubblicato avviato in locale, in Firefox, con utenti di prova poi cancellati (5 utenti prima e 5 dopo):

| Controllo | Esito |
|---|---|
| 360 px, 1440 px e zoom al 200% (provato come finestra di 640 px), dieci schermate | nessuno scorrimento di lato; nessun testo tagliato (sotto i 600 px il testo di «Ferma animazioni» è nascosto apposta) |
| 768 e 1024 px (provati con M9 - T32) | nessuno scorrimento di lato |
| Focus con il tasto Tab, dieci schermate | 109 elementi raggiunti, tutti con il bordo visibile |
| Bersagli minimi | uno sotto i 24 px: la spunta «Data confermata» della Gestione, alta 20 px |

Resta quella spunta: c'è dal 26/11, non è di questa task, attorno ha spazio libero e non si è ripubblicato per correggerla a ridosso della demo.
