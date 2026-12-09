# Regole per chi lavora con un assistente AI

Valgono per tutte le persone del team Keystone (BID e BAD) e per gli assistenti AI che
usano. Ogni task comincia con «Prima di iniziare leggi AGENTS.md»: queste regole vengono
prima di quello che c'è scritto nella task.

Il progetto è ARCADE Milano, per Factory Studios: una piattaforma che serve a vendere gli
stand (preventivo, contratto, incasso, rinnovo) e a capire i numeri (biglietti, ingressi,
visite agli stand). Il lavoro è diviso in macrotask `M0`–`M9`; ognuna ha le sue microtask.

## Dove sta cosa

| Cosa | Dove |
|---|---|
| Elenco di tutte le task, con una breve descrizione e le caselle da spuntare | `docs/task/README-STATO.md` |
| Descrizione completa di ogni task | `docs/task/Mn/Mn-Tx-nome.md` (una cartella per macrotask) |
| Lavoro svolto: il risultato di ogni task, lo storico | `docs/lavoro-svolto/Mn/` (per esempio `docs/lavoro-svolto/M1/schede-kpi.md`) |
| Materiali del cliente (brief e commessa) | `docs/cliente/` |
| Analisi: requisiti, KPI, dati, roadmap, domande | `docs/analisi/` |
| Decisioni già prese e quelle future | `docs/decisioni/` |
| Piano approvato con ore e scadenze | `docs/piano/` |
| Dati consegnati dal cliente | `dati/originali/` |
| Mockup e materiali di ogni SAL | Una cartella per SAL: `SAL 1/` (6/11) e `SAL 2/` (4/12). In `SAL 1/`: `keystone-arcade-milano.html` (il mockup mostrato al cliente, pagina interattiva, da qui si prende la grafica dei mockup dei SAL: un solo file con le foto del team e il logo dentro, che si apre anche su un altro computer), `testo-presentazione-sal1.docx` (cosa dice ogni persona), `domande-al-cliente-sal1.md` e `risposte-del-cliente-sal1.md`. Il PowerPoint di SAL 1 e i file delle foto e del logo (`LOGO/`, `TEAM/`) non sono nel repository: restano solo sul computer di Firas, in `_fuori-repository/`. **SAL 2 (4/12), scelta di Firas del 2/12:** nel repository c'è anche il PowerPoint, e in `SAL 2/` ci sono tre file: `presentazione-sal2.pptx` (le sette slide, con le foto del team dentro; ritoccato a mano in PowerPoint, quindi non si rigenera sopra), `speech-sal2.docx` (cosa dice ogni persona) e `istruzioni-demo-sal2.docx` (come avviare la demo, con il piano B). I testi sono in `docs/lavoro-svolto/M8/` (`speech-sal.md`, `istruzioni-pc-demo.md`). **Presentazione finale (11/12), scelta di Firas del 3/12:** nella cartella `Presentazione finale/` c'è `presentazione-finale.html` (la presentazione che si proietta: una pagina HTML con i colori del sito, la variante F di `mockup/sito/`, che si apre nel browser a schermo intero, con le note di chi parla e i pulsanti che aprono la demo in una scheda nuova; scelta di Firas del 9/12, al posto del PowerPoint del 7/12, M9 - T18, `docs/decisioni/2026-12-09-presentazione-finale-in-html.md`). Le foto del team e il logo **non** sono nel repository: l'HTML li legge da una cartella `foto/` accanto al file, che sta solo sul PC della presentazione e non si mette mai nel repository; senza la cartella mostra le iniziali. Parlano in due: Vincenzo presenta le slide, Andrea Asselle fa tutta la demo. Ci sono anche, come **piano B**, i due PowerPoint del 7/12 (M9 - T17, `docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`): `presentazione-finale.pptx` (le sole slide da mostrare, con le foto del team e il logo dentro, palette sobria; lo rifà uno script che sta solo sul computer di Firas, in `_fuori-repository/`, e dopo un ritocco a mano non si riesegue sopra) e `presentazione-finale-piano-b.pptx` (tutte le slide, visibili e in ordine, comprese le schermate di prima, durante e dopo al posto della demo: si usa se la demo dal vivo non parte) e c'è, dalla prova generale del 9/12, `speech-finale.docx`; `istruzioni-demo-finale.docx` si fa quando M9 - T19 è unita (M9 - T20); i testi sono in `docs/lavoro-svolto/M9/` (`speech-presentazione-finale.md`, `istruzioni-demo-finale.md`) |
| Schema del database, migrazioni, prove SQL | `db/` |
| Script di caricamento dei dati e simulatore | `caricamento/` |
| API Spring Boot e pagine web; specifica OpenAPI; API finta | `api/arcade/`, `api/specifica/`, `api/finta/` |
| Soluzione Power Platform scompattata e connector | `power-platform/` |
| Report Power BI | `power-bi/` |
| Prove di grafica della pagina pubblica: varianti statiche da aprire con un doppio clic; la variante F (scelta il 7/12) è la grafica della home pubblica (anche la presentazione finale ne usa i colori: `Presentazione finale/presentazione-finale.html`) | `mockup/sito/` |
| Script di servizio (documento Word) | `scripts/` |

Le cartelle di codice nascono con la task che le crea: non crearle prima.

## Lingua

- Tutto in italiano: nomi nel codice (`titoloLavoro`, `stand`, `ingresso`), nomi di
  tabelle e colonne, commenti, README, documentazione, messaggi di commit, titoli e testi
  delle pull request.
- Per l'assistente AI scrivi sempre «assistente AI». Il nome dello strumento non compare
  mai nel repository: né nei testi, né nei nomi di file o cartelle. Le istruzioni per gli
  assistenti stanno solo in questo file: niente file di istruzioni di uno strumento
  specifico.

## File intoccabili

- `dati/originali/` e `docs/cliente/`: non si modificano, non si correggono a mano, non si
  rinominano, non si cancellano. Se un dato è sbagliato lo si tratta nel sistema.
- `docs/analisi/`, `docs/decisioni/`, `docs/piano/`: sono la memoria del progetto. Non si
  riscrivono per comodità: una correzione si propone al team.
- Le intestazioni e le chiavi dei file del cliente (nomi di fogli, colonne, codici) si
  citano esattamente come sono.

## I dati

- Si lavora su tre livelli: **grezzo** (copia fedele del file del cliente), **regole**
  (tabella delle regole di qualità) e **pulito** oppure **quarantena** (riga scartata con
  il motivo). La pulizia la fanno script riproducibili, mai modifiche a mano.
- Ogni task che tocca i dati dice se lavora su grezzo o su pulito e quali anomalie deve
  gestire. Una riga non si butta mai in silenzio: o si corregge con una regola scritta, o
  va in quarantena con il motivo.
- Nomi, email e contatti sono inventati ma si trattano come dati personali. Il repository è
  privato. Non finiscono in screenshot, presentazioni o documenti per il cliente. Ai
  minorenni non si associano dati personali. All'assistente AI dai le intestazioni e poche
  righe, non interi file di contatti o di anagrafica.
- Il file `contatti_stand_2025.csv` è storico: non si carica finché il team non decide.

## Autore e commit

- L'autore di un commit è la persona che lo fa, con il suo nome e la sua email di Git.
- Mai una riga `Co-Authored-By`, mai «generated with» o simili, né nei commit né nella
  descrizione di una pull request né nei metadati di un documento o di un pacchetto. Se un
  assistente AI le aggiunge, le togli prima di consegnare.
- Il messaggio di commit è **una riga sola**, in italiano, e dice cosa cambia per chi usa
  il prodotto, non quale file hai toccato: «La coda delle anomalie mostra il motivo di ogni
  riga in quarantena», non «aggiunto file».

## Ramo e pull request

1. Una task è un ramo e una pull request. Il ramo si chiama come la task, in minuscolo:
   `m1-t2-schede-dei-kpi`.
2. Il ramo si crea sempre da `origin/main` senza collegamento automatico, e si spinge
   subito:
   ```
   git switch -c m1-t2-schede-dei-kpi --no-track origin/main
   git push -u origin m1-t2-schede-dei-kpi
   ```
   Non lavorare mai direttamente su `main`.
3. Dopo ogni commit spingi il ramo.
4. La pull request ha come titolo il codice e il nome della task (`M1 - T2 Schede dei KPI`)
   e nel testo dice cosa cambia, come si prova e quali scelte hai fatto.
5. Ogni task, anche quella di codice o di decisione, finisce con un file `.md` in
   `docs/lavoro-svolto/Mn/` che dice cosa hai fatto, come l'hai provato, cosa hai deciso e
   cosa resta aperto: è lo storico del progetto e la base del documento di fine macrotask.
   Il nome del file è scritto nella task. Mettilo nella stessa pull request e spunta la
   casella della task in `docs/task/README-STATO.md` con la data. I codici delle task non si
   rinumerano.
6. La pull request la apri e la unisci tu, quando la task è finita: hai riletto «Fatto quando»,
   il comando di prova dà l'esito atteso e hai spuntato la casella. Premi «Merge pull request»;
   poi **cancella il ramo**, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): è l'ultimo passo della task, non un'opzione. Un ramo già unito che resta su `origin` fa sembrare la task ancora presa e fa perdere tempo a chi cerca la successiva. Per controllare: `git fetch origin --prune`, poi `git branch -r --merged origin/main` (elenca anche i rami appena creati e ancora vuoti: cancella solo il tuo, già unito).
   Se non sei sicuro che la task sia finita, non unire: chiedi al team. Le decisioni segnate
   «decide il team» restano del team. La task successiva è la prima non spuntata che non ha
   già un ramo su `origin`.
7. Non cambiare chi fa cosa, le ore o le date di una task: se non tornano, dillo al team.

## Quando fermarti e chiedere

Fermati e chiedi al team, senza provare «per vedere», quando:

- la task è segnata «decide il team»: porti le opzioni con pro e contro, la scelta è del team;
- una decisione cambia lo schema dei dati o il contratto dell'API dopo il loro
  congelamento (6/11), o cambia una definizione di KPI;
- stai per toccare `dati/originali/`, i file del cliente o i dati personali dei minori;
- due viste, due report o due calcoli danno numeri diversi;
- serve installare qualcosa sul computer, pagare un servizio o usare una licenza;
- la task dice una cosa e un documento in `docs/` ne dice un'altra.

## Come si lavora

- Si installa solo dentro la cartella del progetto, dove si può cancellare e rifare con un
  comando. Mai installazioni globali sul computer: se uno strumento le richiede, chiedi.
- Prima di usare una libreria, un framework o uno strumento da riga di comando controlla la
  documentazione ufficiale della versione che usiamo: le versioni cambiano e la memoria di
  un assistente AI è più vecchia.
- Le scelte motivate si scrivono in `docs/decisioni/<data>-<argomento>.md`, non in una
  chat. Il README dice come si lavora, la decisione dice perché.
- La task dice cosa produrre e dove: non spargere file fuori dai posti indicati.

## Spiegare ogni riga

L'assistente AI è ammesso senza limiti, a una condizione: chi consegna sa spiegare ogni
riga che consegna, e perché è fatta così. Prima di aprire una pull request rileggi tutto
quello che l'assistente AI ha scritto. Se non lo sai spiegare, non è finito.

## Date da ricordare

| Data | Cosa |
|---|---|
| Venerdì 6/11 | SAL 1: analisi, processo, schema dati e contratto API (poi si congelano) |
| Venerdì 13/11 | Data prevista per il SAL 2 (ora è il 4/12): due edizioni caricate e un contratto 2026 venduto |
| Venerdì 20/11 e 27/11 | Stato scritto al cliente |
| Venerdì 27/11 | Congelamento delle funzioni: da qui solo correzioni |
| Venerdì 4/12 | SAL 2: presentazione con demo sulle tre fasi |
| Venerdì 11/12 | Consegna del progetto e presentazione finale (presentazione in HTML e demo) |
