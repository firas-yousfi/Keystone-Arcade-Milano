# M7 - T2 · Decisione: variante della pagina di scansione

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti prepara; decide il team |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m7-t2-decisione-variante-della-pagina-di-scansione` |
| **Dipende da** | M1 - T10 |
| **Sblocca** | M7 - T7, M7 - T9 |

## Obiettivo

Preparare per il team la scelta della variante della pagina di scansione: il visitatore scansiona il QR dello stand, oppure il personale scansiona il biglietto. Vincenzo porta le opzioni, il team decide.

## Contesto

- Il minimo che costruiamo comunque: la pagina di scansione e `POST /api/visite` (analisi §4.3). Cambia solo chi scansiona.
- **Aggiornamento del 31/10 (`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** La variante del visitatore diventa il **passaporto ARCADE**: nessun account, il visitatore si identifica con il codice del biglietto e il server controlla che il biglietto esista, sia entrato ai tornelli quel giorno e non abbia già un timbro di quello stand. Nella raccomandazione considera il passaporto come la variante del visitatore; il personale che scansiona il biglietto resta il ripiego, con lo stesso `POST /api/visite`.
- Variante visitatore (proposta P1): ogni stand espone un QR, il visitatore lo scansiona con l'app e guadagna punti; il biglietto si scansiona solo all'ingresso. Si costruisce solo se il cliente approva. Variante personale: il personale dello stand scansiona il QR del biglietto del visitatore (flusso del mockup, superato dalla proposta).
- Dipende dalle risposte del cliente: se il biglietto 2026 ha un QR leggibile da telefono (C9) e se approva le proposte (C13).
- Allo stand si registrano solo visite anonime: nessun modulo con email (analisi §4.1 n. 12).
- La pagina di scansione la costruisce il BID e non il BAD come scrive la commessa (p. 3): scarto dichiarato (D3).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente ha risposto (domande 16 e 17): per questa edizione il passaporto non si realizza e resta la variante **del personale che scansiona il biglietto** del visitatore. La scelta è quindi fatta: nel documento scrivi «Scelta: variante del personale (risposta del cliente, 5/11)» e le conseguenze su M7 - T7 e T9; M7 - T11, T12 e T13 non si fanno. Resta valido il resto: il QR del biglietto contiene il codice, stampato anche in chiaro; il Family ha un solo codice; le visite si contano per tutti i biglietti, accrediti stampa compresi; dai minorenni non si raccolgono contatti.

**Domande collegate** (testo intero, dall'analisi §11):

- **C9** (nell'elenco al cliente del mockup: n. 9): «Biglietto 2026. Ha un QR leggibile da telefono e un codice leggibile dal visitatore, da inserire nella pagina del passaporto? Il Family ha un codice per persona?»
- **C13** (nell'elenco al cliente del mockup: n. 10): «Il passaporto ARCADE, al posto di punti, premi, sorteggio e app visitatore: ogni stand espone un QR, il visitatore si identifica con il codice del biglietto e ogni stand visitato vale un timbro. Siete d'accordo con uno sconto sul biglietto 2027 in base agli stand visitati, con quali percentuali e quale tetto (proposta: 5%, 10%, 15%)? La vostra biglietteria può accettare codici sconto generati da noi, come già fa con EARLY10? Gli espositori accettano di esporre un cartello con il QR? Per i primi tre stand di ogni classe di dimensione vanno bene il titolo, la precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo, e quanto vale lo sconto? Possiamo aggiungere tre righe sulla scansione degli stand all'informativa privacy del biglietto, e chi è il titolare del trattamento? Restano le altre proposte (analisi §4.2): sconti per rinnovo e più stand, percentuale sugli stand migliori. Siete d'accordo? Con quali vincoli?»

## Input

| Cosa | Dove |
|---|---|
| Varianti e proposte | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.2 (P1, P6), §4.3 |
| Risposte del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10): C9, C13 |
| Operazione | `POST /api/visite` in `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |

## Cosa produrre

- `docs/decisioni/<data>-variante-pagina-di-scansione.md`: opzioni con pro e contro, cosa serve per ognuna, raccomandazione, «Scelta: …» per il team, conseguenze su M7 - T7, T9, T11, T12 e T13.
- `docs/lavoro-svolto/M7/decisione-variante-della-pagina-di-scansione.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m7-t2-decisione-variante-della-pagina-di-scansione` da `origin/main` e spingilo.
2. Leggi le risposte C9 e C13 in `docs/decisioni/*esito-sal1.md`. Se mancano, preparale come «in attesa» e proponi una variante provvisoria.
3. Scrivi le due varianti: chi scansiona, cosa serve (QR dello stand e codice del giorno; QR del biglietto 2026), cosa vede l'espositore, rischi (tasso di adozione dell'app; QR fotografabile), costo in ore.
4. Scrivi cosa è uguale (`POST /api/visite`, tabella delle visite, ora del server) e cosa cambia (pagina, QR, punti).
5. Scrivi `docs/lavoro-svolto/M7/decisione-variante-della-pagina-di-scansione.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
6. Scrivi una raccomandazione netta. Il team compila «Scelta: ______» con la data. Commit, push e pull request.

## Fatto quando

- Il documento ha due varianti con costi e rischi e una raccomandazione.
- La riga «Scelta:» è compilata dal team con la data.
- Sono nominate le task che cambiano a seconda della scelta.
- Il file `docs/lavoro-svolto/M7/decisione-variante-della-pagina-di-scansione.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*variante-pagina-di-scansione.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non scegliere al posto del team.
- Non iniziare a costruire la variante visitatore senza l'approvazione del cliente.
- Non prevedere moduli con email: le visite sono anonime.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t2-decisione-variante-della-pagina-di-scansione`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È scelto chi scansiona allo stand: il visitatore con il QR dello stand o il personale con il biglietto`
- **Pull request:** titolo `M7 - T2 Decisione: variante della pagina di scansione`. Nel testo scrivi le due varianti, la raccomandazione e cosa dipende dalle risposte del cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T2** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
