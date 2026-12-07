# M8 - T6 · Prova «prima»

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | mercoledì 2/12 |
| **Ramo** | `m8-t6-prova-prima` |
| **Dipende da** | M4 - T3, M4 - T4, M4 - T5, M5 - T1, M5 - T2, M5 - T3, M8 - T11 |
| **Sblocca** | M8 - T9, M8 - T10, M9 - T3 |

## Obiettivo

Provare la fase «prima» da capo a fondo con più persone: preventivo, approvazione, contratto, acconto, sollecito e rinnovo.

## Contesto

- Fase «prima»: vendita di uno stand, dal preventivo al contratto, fino all'incasso e al rinnovo (commessa p. 2; brief p. 6). Questa prova usa i criteri di accettazione della fase.
- Si provano insieme: l'app (M4), i flussi (M5) e il connector con l'API vera (M3). Servono almeno tre persone: chi vende, chi approva, chi osserva.
- Caso di controllo: stand `P1-A07` (144 m², angolo) con arredo base, allaccio 6 kW e sconto 10%: totale a listino 34.116,00 €, imponibile 30.704,40 €. Lo sconto oltre il 10% passa dall'approvazione.
- I contratti di prova entrano nel database di sviluppo. Non esiste un'operazione che li cancelli: prima della demo del 4/12 si ripristina il database dagli script (migrazioni e adattatori) o si usano stand di prova dichiarati. Chiedi al team come farlo prima di iniziare.
- I flussi scrivono solo a indirizzi del team durante le prove.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il preventivo di controllo (sconto 10%, imponibile 30.704,40 €) non richiede più approvazione: per la richiesta di approvazione usa un secondo preventivo con sconto 15% (imponibile 28.998,60 €). Il promemoria parte 7 giorni prima della scadenza. **Le e-mail di prova vanno a indirizzi del team, mai a quelli dell'anagrafica.**
- **Novità del 21/11 per Andrea Asselle.** (1) I contratti di prova del 2026 sono stati cancellati la sera del 21/11 (Andrea Asselle): `P1-A07` è libero. **Correzione del 23/11:** il prossimo contratto non è `C2026-0001`: sul database di Azure ci sono i due contratti dimostrativi firmati di M8 - T11 (`C2026-9001` e `C2026-9002`) e l'API assegna il numero dopo il più alto, quindi il primo preventivo 2026 è `C2026-9003` finché i dati demo ci sono. Chi prova prima di questa task (M4 - T4, M5) lavora su altri stand e cancella a fine prova; entro il 1/12 Andrea Asselle controlla che i contratti 2026 siano solo i due dimostrativi (non «zero»: servono agli espositori demo), così il caso di controllo si crea da capo (la sequenza per togliere un contratto è in `docs/lavoro-svolto/M4/contratto.md`, «Aggiornamento del 21/11 (sera)») (decisione di Firas del 21/11, aggiornata la sera: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`). (2) `npm run demo -- --togli` toglie i contratti di espositori, stand e chiusori `demo.*`: non toglie un preventivo non firmato su uno stand vero, né `C2026-0001` (chiusore `amministratore@esempio.test`). Dopo ogni prova guarda `GET /api/contratti?stato=da firmare`: «chiedi al team come farlo» ha questa risposta. (3) `X-Utente-Email` è un parametro di ogni operazione (contratto 1.2.0): chi vende è `demo.commerciale@esempio.test` e chi approva `demo.approvatore@esempio.test`.
- **Novità del 26/11 per Andrea Asselle (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** **Prima della prova**, nell'app e nei flussi (sono lavori in più; le ore sono una ASSUNZIONE dell'assistente AI, circa 3 h): (1) l'app mostra lo stato `disdetto` nell'elenco dei contratti e dei pagamenti, e l'IVA con l'aliquota del contratto (`aliquota_iva`, `iva_eur`, `totale_con_iva_eur`); (2) l'app mostra il messaggio del `409` quando uno stand è in prelazione; (3) i flussi non hanno più indirizzi scritti dentro: leggono `destinatari` da «Legge il listino» (amministrazione, ufficio commerciale, direttore commerciale); gli indirizzi di prova, del team, si scrivono nella pagina Gestione. **Nella prova**: un preventivo sullo stand di un altro espositore entro la scadenza della prelazione è rifiutato (vale per il 2027); la disdetta di un contratto di prova si fa dalla pagina Gestione e lo stand torna libero (un contratto disdetto non si cancella con `demo -- --togli` se non è di un espositore o stand demo: usa quelli). Gli utenti di prova sono uno per ruolo, con `demo.amministrazione`. Su Azure servono prima la nuova pubblicazione dell'API (in cima a M8 - T4) e `demo.amministrazione` (M8 - T8).
- **Correzione del 26/11 sera per Andrea Asselle (controllo delle task, `docs/decisioni/2026-11-26-controllo-delle-task.md`).** Prima della prova, in più rispetto a quello qui sopra (le ore non cambiano):
  1. **Flussi di M5 - T1…T4.** Firas il 26/11: li controlli e li correggi tu; l'elenco è nella sezione 4 di quella decisione. Per primo: se «Scadenze e solleciti» parte ancora ogni minuto, spegnilo.
  2. **Connector 1.3.0.** Concorda l'ora con Andrea Comin; subito dopo, tutte le chiamate dell'app e dei flussi passano `X-Utente-Email` con l'email dell'utente demo del ruolo di prova (`demo.commerciale@esempio.test` o `demo.approvatore@esempio.test`; **non** `User().Email`). Spostato qui da M4 - T4.
  3. **Approvatore.** In `App.Formulas`, `EmailApprovatore` oggi è la tua email personale: leggila da `destinatari.direttore_commerciale` di `leggiListino`, prima dell'esportazione di Comin, così l'email di una persona non finisce nel repository.
  4. **Entro l'1/12 i contratti 2026 sono solo `C2026-9001` e `C2026-9002`:** togli `C2026-0002`, `C2026-0003`, `C2026-9003` e quelli creati per le prove dei flussi (sequenza in `docs/lavoro-svolto/M4/contratto.md`, «Aggiornamento del 21/11 (sera)», dopo una `SELECT` che dice cosa c'è). Spostato qui da M4 - T4 e M4 - T6.
- **Novità del 27/11 per Andrea Asselle (raccolta di M6, `docs/decisioni/2026-11-27-raccolta-m6.md`): i contratti di prova si vedono nel report di Power BI.** Il 27/11, dopo «Aggiorna», la pagina «Contratti 2026» mostra 3 stand, 76 m², 1,6%, 3 contratti e 11.690 €, mentre i testi di «Contratti 2026» e «Tre edizioni» descrivono i due dimostrativi (2 stand, 28 m², 0,6%). Il terzo firmato è `C2026-9004`: fra i contratti del punto 4 ci sono anche `C2026-9004`, `C2026-9005` e `C2026-9006`, nati dalle prove di M5 - T1. A fine prova togli anche i contratti 2026 creati in questa prova, poi **avvisa Andrea Comin**, che aggiorna il report in M8 - T9 (dal 27/11 Albert non ha più task). Se apri tu il `.pbix`, non salvarlo.
- **Novità del 28/11 per Andrea Asselle (raccolta di M5, `docs/decisioni/2026-11-28-raccolta-m5.md`): due cose sul flusso «Allerta soglia padiglione»** (le ore e la data della task non cambiano).
  1. **Subito, prima che Andrea Comin esporti la soluzione (M8 - T4, entro il 30/11):** togli dalla soluzione le variabili d'ambiente che il flusso non usa più (capienze, destinatario, giorno; quella della soglia resta). Quella del destinatario ha come valore predefinito un indirizzo personale, che con l'esportazione finirebbe nel repository. Anche `EmailApprovatore` (punto 3 della correzione del 26/11) va cambiata prima dell'esportazione.
  2. **Prima che Vincenzo faccia M8 - T7:** controlla se il flusso passa `origine` a `leggiPresenze`; il documento non la nomina. Senza, il flusso legge solo le letture vere (`reale`) e non vede quelle del simulatore (`simulatore`): con `giornoDiProva` al 20/12/2025 gli avvisi partirebbero dai dati del 2025 e la prova sembrerebbe riuscita. Se non la passa, aggiungi una variabile di prova per l'origine, vuota = `reale`, come `giornoDiProva`, oppure di' a Vincenzo che l'avviso si prova sul cruscotto. In tutti e due i casi scrivi l'esito in `docs/lavoro-svolto/M5/allerta-soglia.md`. Non è verificato: è dedotto dal documento, perché il flusso non è in Git.
- **Aggiornamento del 28/11 sera per Andrea Asselle (ricontrollo delle task, `docs/decisioni/2026-11-28-raccolta-m4.md`)** (le ore e la data della task non cambiano).
  1. **Le variabili d'ambiente e `EmailApprovatore` per prime**, poi avvisa Andrea Comin: così può esportare la soluzione in M8 - T4.
  2. **A fine prova togli anche i preventivi 2027 di prova** (il passo 3 ne crea uno), non solo i contratti 2026: finché un espositore demo ha un contratto 2027, la campagna di M8 - T8 non lo invita. Poi **avvisa Alessio**, che aspetta per fare M8 - T8.
  3. **Rinnovi nell'app:** se scrive ancora «data provvisoria, da confermare», togli la dicitura: il cliente ha confermato il 31/3/2027 il 26/11.
  4. **Rifiuto della prelazione:** dalla planimetria dell'app il 2027 non si sceglie. Provalo dalla scheda Test del connector (`creaPreventivo` 2027 di un altro espositore sullo stesso stand, atteso `409`), come ha fatto Alessio dall'API.
- **Importante, 28/11 notte (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`).**
  1. **Non lanciare `npm run demo -- --togli` su Azure e non ripristinare il database dagli script**, anche se il Contesto, la nota del 21/11 e `dati-di-prova.md` lo suggeriscono: toglierebbero tutti gli utenti di prova, gli espositori `ESP9001` e `ESP9002`, i loro stand e contratti, che servono a Vincenzo, Alessio, Babacar e alle chiamate di app e flussi. I contratti che crei si tolgono **solo** con la sequenza SQL di `docs/lavoro-svolto/M4/contratto.md`, «Cosa resta aperto» 2.
  2. **Disdetta:** provala su un contratto nuovo, creato da te per la prova, **mai su `C2026-9001` o `C2026-9002`**; poi toglilo con la stessa sequenza.
  3. **Gli errori non si provano dall'app,** che non lascia scegliere il 25%, né uno stand già venduto, né firmare un preventivo in approvazione: usa la scheda Test del connector (`422` e `409`).
  4. **Passo 3:** l'approvazione si chiede sul secondo preventivo, quello al 15% (28.998,60 €); quello di controllo, al 10%, si firma senza (nota del 5/11).
  5. **Anche dopo le due prove della demo la pulizia è tua** (Firas il 28/11): si fanno il 2/12 pomeriggio e il 3/12 mattina (M8 - T10), quindi dopo questa task. Dopo ognuna: togli i contratti e i preventivi 2026 e 2027 creati nella prova (mai `C2026-9001` e `-9002`); cancella gli eventi del simulatore e le visite fatte col telefono (passo 8 di M8 - T7); riapri le righe di anomalie gestite per prova (`docs/lavoro-svolto/M4/coda-anomalie.md`, «Ripristino»); spegni allerta e solleciti e rimetti le tre righe di stato dell'allerta a «non avvisato», altrimenti il 4/12 l'avviso può non partire. Alla fine `P1-A07` è libero e in «Rinnovi» c'è di nuovo «Rinnova».
- **Novità del 29/11 per Andrea Asselle (raccolta di M7, `docs/decisioni/2026-11-29-raccolta-m7.md`): la firma col dito** (le ore e la data della task non cambiano). La firma disegnata dell'app è stata provata solo con il mouse (`docs/lavoro-svolto/M4/contratto.md`, «Cosa resta aperto» 5). Provala col dito o con la penna su un tablet o un telefono, su un contratto di prova di questa task, che poi togli con gli altri. Scrivi in `prova-prima.md` il dispositivo e l'esito; se alla demo si firma da PC con il mouse, scrivi anche quello.
- **Aggiornamento del 29/11 sera per Andrea Asselle (Firas): il simulatore nelle prove della demo.** Gli eventi del simulatore li azzera Vincenzo, che lo lancia anche (M8 - T7). Il resto della pulizia dopo le due prove resta tuo (nota del 28/11, punto 5).

## Input

| Cosa | Dove |
|---|---|
| Criteri della fase | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6), scenario «prima» |
| App, flussi, connector | `docs/lavoro-svolto/M4/` (T2–T5), `docs/lavoro-svolto/M5/` (T1–T3), `docs/lavoro-svolto/M3/connettore-prove.md` |
| Processo | `docs/lavoro-svolto/M1/processo-di-vendita.md` |
| Utenti e dati di prova | `docs/lavoro-svolto/M8/dati-di-prova.md` (M8 - T11) |

## Cosa produrre

- `docs/lavoro-svolto/M8/prova-prima.md`: tabella `Passo | Chi | Atteso | Ottenuto | Esito` per l'intero scenario, con i problemi trovati e la data della prova.

## Passi

1. Crea il ramo `m8-t6-prova-prima` da `origin/main` e spingilo.
2. Prepara persone e utenti con quelli di M8 - T11 (`docs/lavoro-svolto/M8/dati-di-prova.md`): chi vende è l'utente `commerciale`, chi approva un utente `amministratore`. Chi osserva non ha un utente: guarda l'app, i flussi e il report Power BI (decisione del 4/11). Come si ripuliscono i dati di prova lo dice quel documento; se non copre i contratti che crei in questa prova, chiedi al team.
3. Scenario: crea il preventivo di controllo; chiedi l'approvazione; l'approvatore approva con un commento; firma il contratto; registra l'acconto; simula una scadenza e controlla il sollecito; crea il preventivo di rinnovo.
4. Prova anche gli errori: lo stesso stand una seconda volta (409), sconto 25% (422), firma senza approvazione.
5. Per ogni passo scrivi atteso e ottenuto. Per ogni problema apri una nota in fondo con chi lo deve risolvere.
6. Scrivi `docs/lavoro-svolto/M8/prova-prima.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Commit, push e pull request.

## Fatto quando

- Il preventivo di controllo dà imponibile 30.704,40 €.
- Approvazione, firma, acconto, sollecito e rinnovo funzionano con persone diverse.
- Gli errori 409 (anche quello della prelazione) e 422 e la firma senza approvazione sono rifiutati.
- Il contratto disdetto dalla Gestione risulta `disdetto` nell'app e lo stand è libero.
- Nei flussi non ci sono indirizzi scritti dentro.
- Ogni problema trovato ha una nota con chi lo risolve.
- A prova finita i contratti 2026 sono di nuovo solo `C2026-9001` e `C2026-9002`, e Andrea Comin è stato avvisato per aggiornare il report.
- Il file `docs/lavoro-svolto/M8/prova-prima.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t6-prova-prima` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** esegui lo scenario con almeno tre persone e compila la tabella. La task è finita quando tutti i passi dello scenario passano o hanno una nota.

## Cosa NON fare

- Non usare dati personali veri o indirizzi veri.
- Non lasciare contratti di prova nei dati della demo.
- Non correggere il codice dentro questa task: segnala il problema a chi lo deve risolvere.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t6-prova-prima`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La fase «prima» è provata da capo a fondo con più persone, dal preventivo al rinnovo`
- **Pull request:** titolo `M8 - T6 Prova «prima»`. Nel testo scrivi i passi provati, i problemi trovati e chi li risolve.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T6** …` e aggiungi in fondo alla riga `· fatto il 2/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).

### Aggiornamento M9 - T9 (06/12/2026) — Esito verifica ritardo secondo messaggio (`P6` / `P7`)

L'analisi delle intestazioni SMTP originali (`Mostra originale` su Gmail) sulle 3 esecuzioni di prova (6 messaggi totali, dettagliati in `docs/task/M9/M9-T9-il-secondo-messaggio-dei-solleciti-arriva-in-ritardo.md`) ha confermato che:
- **Power Automate** invia entrambi i messaggi al server Exchange nello stesso secondo (durata esecuzione flusso: 1–4 s).
- Tutti i messaggi riportano `SPF: SOFTFAIL` e `DMARC: 'FAIL'` perché spediti tramite connessione personale `@edu-its.it` (**P6**).
- Il ritardo di **~15 minuti** (`899 s` e `931 s`) rilevato sul secondo messaggio nelle prime due prove è dovuto al **greylisting / throttling** applicato dal server di posta destinatario ai messaggi non autenticati ravvicinati (**P7**), e non a un'anomalia del flusso.
