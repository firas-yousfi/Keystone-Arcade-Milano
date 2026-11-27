# M7 - T13 · Proposta passaporto: codici sconto 2027

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | giovedì 26/11 |
| **Ramo** | `m7-t13-proposta-passaporto-codici-sconto-2027` |
| **Dipende da** | M1 - T10, M7 - T12 |
| **Sblocca** | M7 - T14 |

> **Scartata il 27/11/2026 (Firas Yousfi): non si fa.** Il cliente non ha approvato il passaporto il 5/11. Alessio Bonina: nessun ramo e nessun lavoro; la casella resta vuota, il codice non si riusa e le ore non contano nel carico. Quello che segue resta solo come storia della proposta.

## Obiettivo

Solo se il cliente approva il passaporto ARCADE: a fine giornata, ogni biglietto che ha raggiunto una soglia riceve il suo codice sconto per il biglietto 2027, in un formato che la biglietteria del cliente accetta.

## Contesto

- Task aggiunta il 31/10 (`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`): le soglie e le percentuali dello sconto sono in M7 - T12; qui nasce il codice che il visitatore usa all'acquisto.
- Nel 2025 più di un biglietto su quattro usa già un codice sconto (11.270 su 42.556): `EARLY10` (3.708), `SCUOLA` (3.772) e `STUDENTI` (3.790). Il formato dei nostri codici lo concorda il cliente con la sua biglietteria (C13): «come già fa con EARLY10».
- Un solo codice per biglietto, quello della soglia più alta raggiunta. Il codice non deve poter essere indovinato e non contiene dati personali.
- Tabella dei codici sconto 2027: codice, biglietto, percentuale, data.
- Per i minori nessun dato in più: il codice è legato al codice del biglietto.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** **Il cliente non ha approvato il passaporto (5/11).** Per questa edizione resta la variante del personale che scansiona il biglietto: sconti sul biglietto 2027, premi e vantaggi sul rinnovo sono decisioni di marketing, commerciali e legali che oggi il cliente non può prendere, e la classifica va maneggiata con cura. Questa task **non si fa** e le sue ore non contano: resta come proposta per il futuro, anche solo come prototipo se a fine progetto avanza tempo (il cliente lo valuta volentieri).

**Domande collegate** (testo intero, aggiornato il 31/10):

- **C13** (nell'elenco al cliente del mockup: n. 10): «Il passaporto ARCADE, al posto di punti, premi, sorteggio e app visitatore: ogni stand espone un QR, il visitatore si identifica con il codice del biglietto e ogni stand visitato vale un timbro. Siete d'accordo con uno sconto sul biglietto 2027 in base agli stand visitati, con quali percentuali e quale tetto (proposta: 5%, 10%, 15%)? La vostra biglietteria può accettare codici sconto generati da noi, come già fa con EARLY10? Gli espositori accettano di esporre un cartello con il QR? Per i primi tre stand di ogni classe di dimensione vanno bene il titolo, la precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo, e quanto vale lo sconto? Possiamo aggiungere tre righe sulla scansione degli stand all'informativa privacy del biglietto, e chi è il titolare del trattamento? Restano le altre proposte (analisi §4.2): sconti per rinnovo e più stand, percentuale sugli stand migliori. Siete d'accordo? Con quali vincoli?»

## Input

| Cosa | Dove |
|---|---|
| Soglie e percentuali approvate | `docs/lavoro-svolto/M7/passaporto-sconto-classifica.md` (M7 - T12) |
| Approvazione e formato dei codici | `docs/decisioni/*esito-sal1.md` (M1 - T10): C13 |
| Visite | `docs/lavoro-svolto/M7/api-visite-e-portale.md` (M7 - T7) |

## Cosa produrre

- Nel progetto `api/arcade/`: la migrazione della tabella dei codici sconto 2027 e l'operazione che a fine giornata li assegna ai biglietti che hanno raggiunto una soglia.
- `docs/lavoro-svolto/M7/codici-sconto-2027.md`: formato dei codici concordato con la biglietteria, come si assegnano, come si rilanciano senza duplicati.

## Passi

1. Controlla in `docs/decisioni/*esito-sal1.md` che il cliente abbia approvato il passaporto e il formato dei codici. Se no, non iniziare e segna la task «non fatta, in attesa».
2. Crea il ramo `m7-t13-proposta-passaporto-codici-sconto-2027` da `origin/main` e spingilo.
3. Migrazione nuova per la tabella dei codici sconto 2027, con il sì di Firas (schema congelato dal 6/11).
4. L'operazione di fine giornata assegna un codice per biglietto, della soglia più alta raggiunta, e rilanciata non crea duplicati.
5. Prova con visite di prova: un biglietto sotto soglia non ha codice; un biglietto con 10 stand in 3 padiglioni ha il codice del 10%; rilanciando non cambia niente.
6. Scrivi `docs/lavoro-svolto/M7/codici-sconto-2027.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Commit, push e pull request.

## Fatto quando

- Un biglietto sotto soglia non ha codice; uno sopra ha il codice della soglia più alta, uno solo.
- Rilanciando l'operazione i codici non cambiano e non si duplicano.
- Il formato dei codici è quello concordato con la biglietteria, con la fonte.
- Il file `docs/lavoro-svolto/M7/codici-sconto-2027.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t13-proposta-passaporto-codici-sconto-2027` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** assegna i codici con le visite di prova, rilancia l'operazione e controlla che i codici siano gli stessi.

## Cosa NON fare

- Non iniziare senza l'approvazione del cliente.
- Non mettere dati personali nei codici né nella tabella.
- Non creare codici che si possano indovinare.
- Non cambiare lo schema senza il sì di Firas.

## Dati

Pulito. Lavori sulle visite pulite. Le scansioni rifiutate (in quarantena) non contano per le soglie.

## Consegna

- **Ramo:** `m7-t13-proposta-passaporto-codici-sconto-2027`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi raggiunge una soglia del passaporto riceve il suo codice sconto per il biglietto 2027`
- **Pull request:** titolo `M7 - T13 Proposta passaporto: codici sconto 2027`. Nel testo scrivi il formato dei codici, come li hai provati e l'approvazione del cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T13** …` e aggiungi in fondo alla riga `· fatto il 26/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
