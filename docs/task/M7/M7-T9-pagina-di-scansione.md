# M7 - T9 · Pagina di scansione

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 6 |
| **Entro** | mercoledì 25/11 |
| **Ramo** | `m7-t9-pagina-di-scansione` |
| **Dipende da** | M7 - T2, M7 - T7 |
| **Sblocca** | M7 - T11, M8 - T7 |

## Obiettivo

Costruire la pagina web da telefono che registra una visita allo stand, nella variante scelta in M7 - T2, con l'ora del server.

## Contesto

- La pagina di scansione la costruisce il BID, non il BAD come scrive la commessa (p. 3): scarto dichiarato (D3). Non si fa in Power Apps per le licenze (analisi §4.1 n. 7).
- È una pagina web in italiano, da telefono, senza accessi per i visitatori. Registra con `POST /api/visite` (M7 - T7) e non salva dati personali.
- Leggere un QR con la fotocamera dal browser richiede una pagina servita in HTTPS (contesto sicuro) e il permesso della fotocamera: verifica nella documentazione dei browser. La libreria per leggere il QR si sceglie leggendo la documentazione e si installa solo dentro il progetto.
- Due varianti (decisione di M7 - T2): il visitatore scansiona il QR dello stand; oppure il personale scansiona il QR del biglietto. Se il biglietto 2026 non ha un QR leggibile (C9), la seconda non si può fare.
- **Passaporto (aggiornamento del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Nella variante del visitatore la pagina chiede il codice del biglietto alla prima scansione (il telefono lo ricorda) e risponde in parole semplici: «Stand timbrati oggi: N · padiglioni: k su 3», oppure il motivo del rifiuto (biglietto non trovato, non entrato oggi, già timbrato). Il codice è scritto sul biglietto (nel 2025 per esempio `T25000001`): non si salva altro.
- Le pagine web (cruscotto, portale, pagina di scansione) stanno nella stessa applicazione Spring Boot dell'API (`api/arcade/`) e sono in italiano (decisioni §2, applicazioni). Come si costruiscono le pagine (generate dal server o pagine statiche con JavaScript che chiamano l'API) lo sceglie Firas in M7 - T3 e vale per T6, T9 e T10.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Variante del personale (il passaporto non è approvato): la pagina da telefono è dello **staff dello stand**, che inquadra il QR del biglietto del visitatore (contiene il codice, stampato anche in chiaro: la digitazione a mano è il ripiego). Nessun codice del giorno, nessun timbro e nessuna risposta al visitatore: la pagina conferma allo staff «visita registrata». L'ora è quella del server. Le visite valgono per tutti i biglietti, accrediti stampa compresi.
- **Novità del 6/11 per Vincenzo, da M7 - T3 (pagina pubblica).** La pagina di scansione è un file statico in `api/arcade/src/main/resources/static/` e le pagine statiche sono pubbliche (solo `GET`): non contiene dati e non ha login. Chiama `POST /api/visite` senza sessione; quella chiamata non ha ancora la sua regola (la scrive M7 - T7: oggi darebbe `401`). Decisione sulle pagine (pagine statiche con JavaScript, scelta di Firas del 6/11): `docs/decisioni/2026-11-06-tecnologia-delle-pagine-web.md`.
- **Novità del 21/11 per Vincenzo (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).** I passi, il «Fatto quando» e la «Prova a mano» qui sotto descrivono ancora la variante del visitatore (il QR di uno stand, per esempio `P1-A12`): la scelta confermata il 16/11 è quella del personale, che inquadra il QR del biglietto del visitatore (`docs/decisioni/2026-11-16-variante-pagina-di-scansione.md`). Vale la «Novità del 5/11»: la prova è «scansiono il QR di un biglietto (per esempio `T25000001`) e la visita è registrata con l'ora del server per lo stand della pagina», e anche con il codice digitato a mano se la fotocamera non parte. Per il punto lasciato aperto dalla decisione (da dove la pagina prende il codice dello stand): dall'indirizzo, `…/scansione.html?stand=P1-A12`, un segnalibro per stand sul telefono dello staff; senza `stand` la pagina chiede di sceglierlo e lo ricorda. Altre due scelte, confermate da Firas: il Family (un solo codice) conta una visita per stand e giorno; un biglietto venduto in giornata e non ancora nel database dà `201` «registrata» ma non conta come visita finché il biglietto non arriva (quarantena `Q-API-02`, già così in `POST /api/visite`). La fotocamera vuole HTTPS: la pagina è quella dell'API vera, che va ripubblicata dopo il merge (Andrea Comin, 27/11).

**Domande collegate** (testo intero, dall'analisi §11):

- **C9** (nell'elenco al cliente del mockup: n. 9): «Biglietto 2026. Ha un QR leggibile da telefono e un codice leggibile dal visitatore, da inserire nella pagina del passaporto? Il Family ha un codice per persona?»

## Input

| Cosa | Dove |
|---|---|
| Variante | `docs/decisioni/*variante-pagina-di-scansione.md` (M7 - T2) |
| API | `POST /api/visite` (M7 - T7) |
| Hosting | `docs/decisioni/*hosting-dell-api-e-del-database.md` (M3 - T1): serve HTTPS |

## Cosa produrre

- La pagina di scansione nell'applicazione `api/arcade/`.
- `docs/lavoro-svolto/M7/pagina-di-scansione.md`: come si usa, browser provati, cosa succede se la fotocamera non parte, immagini.

## Passi

1. Crea il ramo `m7-t9-pagina-di-scansione` da `origin/main` e spingilo.
2. Controlla che M7 - T2 abbia la «Scelta:» compilata. Se no, fermati.
3. Pagina semplice: un pulsante per attivare la fotocamera, lettura del QR, conferma «visita registrata» con il nome dello stand.
4. La pagina chiama `POST /api/visite`; l'ora è quella del server.
5. Se la fotocamera non parte (permesso negato, browser non adatto) la pagina lo dice in italiano e offre di digitare il codice dello stand.
6. Provala su almeno due telefoni diversi e due browser, con il QR di uno stand (per esempio `P1-A12`).
7. Scrivi `docs/lavoro-svolto/M7/pagina-di-scansione.md`. Commit, push e pull request.

## Fatto quando

- Scansionando il QR di `P1-A12` su un telefono la visita è registrata con l'ora del server.
- Con la fotocamera negata la pagina lo spiega e si può digitare il codice.
- Provata su due telefoni e due browser, scritti nel documento.
- Nessun dato personale salvato.
- Il file `docs/lavoro-svolto/M7/pagina-di-scansione.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t9-pagina-di-scansione` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** da un telefono, apri la pagina in HTTPS e scansiona il QR di `P1-A12`; poi nega il permesso della fotocamera e digita il codice.

## Cosa NON fare

- Non usare l'ora del telefono.
- Non raccogliere email o altri dati personali.
- Non costruire la variante visitatore senza l'approvazione del cliente.
- Non installare librerie fuori dal progetto.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t9-pagina-di-scansione`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Da un telefono si registra la visita a uno stand scansionando un QR, con l'ora del server`
- **Pull request:** titolo `M7 - T9 Pagina di scansione`. Nel testo scrivi la variante costruita, i telefoni provati e cosa succede se la fotocamera non parte.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T9** …` e aggiungi in fondo alla riga `· fatto il 25/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
