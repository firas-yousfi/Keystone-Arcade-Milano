# M7 - T12 · Proposta passaporto: sconto 2027 a scalini e classifica per classe

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | giovedì 26/11 |
| **Ramo** | `m7-t12-proposta-passaporto-sconto-2027-e-classifica-per-classe` |
| **Dipende da** | M1 - T10, M7 - T7, M7 - T11 |
| **Sblocca** | M7 - T13 |

> **Scartata il 27/11/2026 (Firas Yousfi): non si fa.** Il cliente non ha approvato il passaporto il 5/11. Alessio Bonina: nessun ramo e nessun lavoro; la casella resta vuota, il codice non si riusa e le ore non contano nel carico. Quello che segue resta solo come storia della proposta.

## Obiettivo

Solo se il cliente approva il passaporto ARCADE: le soglie dello sconto sul biglietto 2027 e la classifica per classe di dimensione, con `GET /api/passaporto/{codice_biglietto}` e `GET /api/classifica`. Agli espositori solo la loro posizione.

## Contesto

- Il passaporto sostituisce punti, premi e sorteggio (P1, P2): al posto dei punti ci sono i **timbri** (uno per stand e per giorno, M7 - T11) e al posto del sorteggio uno **sconto sul biglietto 2027 a scalini** (aggiornamento del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`). Percentuali e tetto li decide il cliente (C13).
- Soglie proposte, nella giornata: 5 stand con almeno 2 padiglioni = 5%; 10 stand in tutti e 3 i padiglioni = 10%; 15 stand in tutti e 3 i padiglioni = 15% (tetto). La condizione sui padiglioni porta gente anche in P2 e P3: oggi P1 prende il 69,8% degli ingressi.
- La classifica resta la proposta P3: una classifica sui conteggi grezzi premia i più grandi (nel 2025 i primi 10 stand per scansioni sono tutti in P1 e grandi in media 93 m² (92,8), contro 31 m² per gli 84 con dati; correlazione 0,93). Per questo è per classe: **L** da 64 m² (13 stand con dati), **M** da 16 a 48 m² (38), **S** fino a 12 m² (33).
- Primi tre per classe nel 2025 senza la riga da 912 scansioni (verificati il 30/10): L `P1-A09` (2.141), `P1-A08` (1.532), `P1-A07` (1.496); M `P1-A12` (1.005), `P1-A03` (947), `P1-A14` (890); S `P2-C07` (250), `P3-B14` (221), `P2-C04` (212).
- Requisito: gli espositori non vedono i dati dei concorrenti: mostrano solo la **posizione**, mai i conteggi degli altri. Il contratto deve prevedere la pubblicazione del nome dei primi tre. Ai primi tre di ogni classe: titolo «Stand più visitato di ARCADE 2026», precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo, da decidere con il cliente (C13).
- Lo sconto sul biglietto 2027 non è un concorso a premio solo se rientra nelle esclusioni dell'art. 6 del DPR 430/2001. È una lettura nostra da far confermare al docente (D8), non un parere legale: finché il docente non risponde, lo sconto non si costruisce.
- Minori: nessun dato personale in più; la visita è legata al codice del biglietto.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** **Il cliente non ha approvato il passaporto (5/11).** Per questa edizione resta la variante del personale che scansiona il biglietto: sconti sul biglietto 2027, premi e vantaggi sul rinnovo sono decisioni di marketing, commerciali e legali che oggi il cliente non può prendere, e la classifica va maneggiata con cura. Questa task **non si fa** e le sue ore non contano: resta come proposta per il futuro, anche solo come prototipo se a fine progetto avanza tempo (il cliente lo valuta volentieri).

**Domande collegate** (testo intero, aggiornato il 31/10):

- **C13** (nell'elenco al cliente del mockup: n. 10): «Il passaporto ARCADE, al posto di punti, premi, sorteggio e app visitatore: ogni stand espone un QR, il visitatore si identifica con il codice del biglietto e ogni stand visitato vale un timbro. Siete d'accordo con uno sconto sul biglietto 2027 in base agli stand visitati, con quali percentuali e quale tetto (proposta: 5%, 10%, 15%)? La vostra biglietteria può accettare codici sconto generati da noi, come già fa con EARLY10? Gli espositori accettano di esporre un cartello con il QR? Per i primi tre stand di ogni classe di dimensione vanno bene il titolo, la precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo, e quanto vale lo sconto? Possiamo aggiungere tre righe sulla scansione degli stand all'informativa privacy del biglietto, e chi è il titolare del trattamento? Restano le altre proposte (analisi §4.2): sconti per rinnovo e più stand, percentuale sugli stand migliori. Siete d'accordo? Con quali vincoli?»
- **D8** (nell'elenco al docente del mockup: n. 8): «Sconto sul biglietto 2027 in base agli stand visitati: rientra nelle esclusioni dell'art. 6 del DPR 430/2001 (lettera c o c-bis), anche se dipende dalle visite e non da un nuovo acquisto? Oppure è un concorso a premio, con cauzione e comunicazione al Ministero?»

## Input

| Cosa | Dove |
|---|---|
| Proposte e classi | `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md` e `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.2 (P3) |
| Approvazione e regole | `docs/decisioni/*esito-sal1.md` (M1 - T10): C13, D8 |
| Visite e QR | `docs/lavoro-svolto/M7/api-visite-e-portale.md` (M7 - T7) e `docs/lavoro-svolto/M7/qr-per-stand.md` (M7 - T11) |

## Cosa produrre

- Nel progetto `api/arcade/`: le soglie dello sconto, `GET /api/passaporto/{codice_biglietto}` (stand e padiglioni timbrati oggi, sconto raggiunto) e `GET /api/classifica` (staff: posizioni e conteggi; espositore: solo la sua classe e posizione).
- `docs/lavoro-svolto/M7/passaporto-sconto-classifica.md`: regole approvate dal cliente, come si calcola lo sconto e la classifica, cosa vede ciascun ruolo.

## Passi

1. Controlla in `docs/decisioni/*esito-sal1.md` cosa il cliente ha approvato del passaporto, e la risposta del docente a D8. Per le parti non approvate non iniziare e segna «non fatta, in attesa». Se il docente dice che servono cauzione e comunicazione, non costruire lo sconto e fermati: la scelta è da decidere con il team.
2. Crea il ramo `m7-t12-proposta-passaporto-sconto-2027-e-classifica-per-classe` da `origin/main` e spingilo.
3. Scrivi nel documento le regole approvate (soglie, percentuali, premi agli stand) e non le nostre bozze.
4. `GET /api/passaporto/{codice_biglietto}`: stand e padiglioni timbrati oggi e sconto raggiunto, secondo le soglie approvate.
5. Classifica per classe L, M, S in base ai metri quadri. Lo staff vede posizioni e conteggi; l'espositore vede solo la propria classe e la propria posizione.
6. Prova con i dati 2025: i primi tre per classe sono quelli del Contesto. Prova lo sconto con visite di prova (il 2025 non ha visite per biglietto).
7. Prova l'isolamento: l'espositore A non ottiene i conteggi di B.
8. Scrivi `docs/lavoro-svolto/M7/passaporto-sconto-classifica.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Commit, push e pull request.

## Fatto quando

- I primi tre per classe nel 2025 sono quelli elencati nel Contesto.
- Con visite di prova, un biglietto con 5 stand in 2 padiglioni ha il 5% e uno con 15 stand in 3 padiglioni il 15%, e non di più.
- L'espositore vede solo la sua classe e la sua posizione.
- Le regole del documento sono quelle approvate dal cliente, con la fonte.
- `./mvnw test` passa.
- Il file `docs/lavoro-svolto/M7/passaporto-sconto-classifica.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t12-proposta-passaporto-sconto-2027-e-classifica-per-classe` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
```

## Cosa NON fare

- Non iniziare senza l'approvazione del cliente.
- Non costruire lo sconto prima della risposta del docente a D8.
- Non mostrare agli espositori i conteggi degli altri stand.
- Non usare i nostri numeri d'esempio come regole del cliente.
- Non raccogliere dati personali dei minori.

## Dati

Pulito. Calcola sulle visite pulite. Anomalie da rispettare (analisi §9.3): riga da 912 scansioni in quarantena; 26 stand senza dati non entrano in classifica

## Consegna

- **Ramo:** `m7-t12-proposta-passaporto-sconto-2027-e-classifica-per-classe`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il passaporto mostra lo sconto 2027 raggiunto e la classifica per classe, e gli espositori vedono solo la loro posizione`
- **Pull request:** titolo `M7 - T12 Proposta passaporto: sconto 2027 a scalini e classifica per classe`. Nel testo scrivi le regole approvate con la fonte, i primi tre per classe e come hai provato l'isolamento.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T12** …` e aggiungi in fondo alla riga `· fatto il 26/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
