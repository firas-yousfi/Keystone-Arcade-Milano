# M7 - T11 · Proposta passaporto: QR per stand e un timbro al giorno

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | giovedì 26/11 |
| **Ramo** | `m7-t11-proposta-passaporto-qr-per-stand-e-un-timbro-al-giorno` |
| **Dipende da** | M1 - T10, M7 - T9 |
| **Sblocca** | M7 - T12 |

> **Scartata il 27/11/2026 (Firas Yousfi): non si fa.** Il cliente non ha approvato il passaporto il 5/11. Vincenzo Angellotti: nessun ramo e nessun lavoro; la casella resta vuota, il codice non si riusa e le ore non contano nel carico. Quello che segue resta solo come storia della proposta.

## Obiettivo

Solo se il cliente approva il passaporto ARCADE: ogni stand ha un QR con un codice che cambia ogni giorno, calcolato con l'ora del server, e il visitatore timbra lo stand con il codice del suo biglietto: un timbro per stand e per giorno.

## Contesto

- Il passaporto sostituisce le proposte P1 (QR e punti), P2 (premi e sorteggio) e P6 (app visitatore) dell'analisi §4.2: ogni stand espone un QR, il visitatore si identifica con il **codice del biglietto**, senza account e senza dati nuovi, e ogni stand visitato vale un timbro (aggiornamento del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`). Se il cliente non approva resta la variante del personale che scansiona il biglietto: stessa operazione `POST /api/visite`, cambia solo `scansionato_da`.
- Un QR fisso si può fotografare e scansionare da casa: per questo il codice dello stand cambia ogni giorno e conta l'ora del server, non quella del telefono. In più il server controlla che il biglietto esista, sia entrato ai tornelli quel giorno e non abbia già un timbro di quello stand oggi (controlli di M7 - T7).
- Il codice del biglietto ha il formato di biglietteria e tornelli (nel 2025 `T25000001`: le 55.736 letture OK ai tornelli hanno tutte il codice in biglietteria). Il formato 2026 va confermato (C9).
- Le visite contano solo chi partecipa: va misurato il **tasso di adesione** (biglietti con almeno un timbro diviso biglietti entrati) per non sottostimare gli stand.
- Si costruisce solo dopo l'approvazione del cliente (C13, esito del SAL 1).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** **Il cliente non ha approvato il passaporto (5/11).** Per questa edizione resta la variante del personale che scansiona il biglietto: sconti sul biglietto 2027, premi e vantaggi sul rinnovo sono decisioni di marketing, commerciali e legali che oggi il cliente non può prendere, e la classifica va maneggiata con cura. Questa task **non si fa** e le sue ore non contano: resta come proposta per il futuro, anche solo come prototipo se a fine progetto avanza tempo (il cliente lo valuta volentieri).

**Domande collegate** (testo intero, aggiornato il 31/10):

- **C13** (nell'elenco al cliente del mockup: n. 10): «Il passaporto ARCADE, al posto di punti, premi, sorteggio e app visitatore: ogni stand espone un QR, il visitatore si identifica con il codice del biglietto e ogni stand visitato vale un timbro. Siete d'accordo con uno sconto sul biglietto 2027 in base agli stand visitati, con quali percentuali e quale tetto (proposta: 5%, 10%, 15%)? La vostra biglietteria può accettare codici sconto generati da noi, come già fa con EARLY10? Gli espositori accettano di esporre un cartello con il QR? Per i primi tre stand di ogni classe di dimensione vanno bene il titolo, la precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo, e quanto vale lo sconto? Possiamo aggiungere tre righe sulla scansione degli stand all'informativa privacy del biglietto, e chi è il titolare del trattamento? Restano le altre proposte (analisi §4.2): sconti per rinnovo e più stand, percentuale sugli stand migliori. Siete d'accordo? Con quali vincoli?»

## Input

| Cosa | Dove |
|---|---|
| Proposta | `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md` e `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.2 (P1, P2, P6) |
| Approvazione | `docs/decisioni/*esito-sal1.md` (M1 - T10) |
| Pagina di scansione | `docs/lavoro-svolto/M7/pagina-di-scansione.md` (M7 - T9) |
| API delle visite | `docs/lavoro-svolto/M7/api-visite-e-portale.md` (M7 - T7) |

## Cosa produrre

- Nel progetto `api/arcade/`: il QR di ogni stand con codice del giorno e il controllo del codice in `POST /api/visite`.
- `docs/lavoro-svolto/M7/qr-per-stand.md`: come si genera il codice del giorno, come si stampano i QR, come si controlla e cosa risponde il server in ogni caso.

## Passi

1. Controlla che il cliente abbia approvato il passaporto in `docs/decisioni/*esito-sal1.md`. Se no, non iniziare e segna la task «non fatta, in attesa».
2. Crea il ramo `m7-t11-proposta-passaporto-qr-per-stand-e-un-timbro-al-giorno` da `origin/main` e spingilo.
3. Il codice del giorno si ricava da stand, data (del server) e un segreto tenuto nell'ambiente, non nel repository. Scrivi come.
4. Genera il QR di ogni stand (130) con il codice del giorno. Controlla la documentazione della libreria che usi; installala solo nel progetto.
5. `POST /api/visite` (M7 - T7) controlla il codice del giorno dello stand; i controlli sul biglietto restano quelli di M7 - T7. Un timbro per biglietto, stand e giorno.
6. Prova: il codice di ieri è rifiutato; il codice di oggi vale; due scansioni lo stesso giorno dello stesso biglietto contano una (risposta «già timbrata»).
7. Scrivi `docs/lavoro-svolto/M7/qr-per-stand.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Commit, push e pull request.

## Fatto quando

- Il codice di ieri è rifiutato, quello di oggi accettato.
- Due scansioni dello stesso stand con lo stesso biglietto lo stesso giorno contano un timbro.
- Il segreto non è nel repository.
- L'approvazione del cliente è citata nel documento.
- Il file `docs/lavoro-svolto/M7/qr-per-stand.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t11-proposta-passaporto-qr-per-stand-e-un-timbro-al-giorno` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** scansiona un QR con il codice di oggi (visita registrata), con quello di ieri (rifiutato) e due volte lo stesso giorno con lo stesso biglietto (un timbro).

## Cosa NON fare

- Non iniziare senza l'approvazione del cliente.
- Non creare account dei visitatori: l'identità è il codice del biglietto.
- Non mettere il segreto nel repository.
- Non usare l'ora del telefono.
- Non salvare dati personali dei minori.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t11-proposta-passaporto-qr-per-stand-e-un-timbro-al-giorno`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Ogni stand ha un QR con un codice che cambia ogni giorno e il visitatore lo timbra con il codice del biglietto`
- **Pull request:** titolo `M7 - T11 Proposta passaporto: QR per stand e un timbro al giorno`. Nel testo scrivi come hai generato il codice, come hai provato gli abusi e l'approvazione del cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T11** …` e aggiungi in fondo alla riga `· fatto il 26/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
