# M8 - T6 · Prova «prima»

**BOZZA del 29/11/2026. La prova dello scenario non è ancora stata fatta**: i passi con «—» in «Ottenuto» non sono provati. Il documento si completa durante la prova e si consegna con la pull request di M8 - T6.

## Cosa ho fatto

Prima della prova, le correzioni che M8 - T6 chiedeva (note del 26/11 e del 28/11):

- **Connector 1.3.0.** `X-Utente-Email` passa in tutte le chiamate dell'app (formula `EmailUtente`, 24 punti, pubblicata il 27/11) e in tutti e quattro i flussi di M5.
- **Approvatore dal listino (29/11).** L'app non scrive più l'indirizzo del direttore commerciale: lo legge da «Legge il listino» (`destinatari.direttore_commerciale`) a ogni pressione di «Chiedi approvazione». Dettagli e prove in [chiedi-approvazione.md](../M4/chiedi-approvazione.md).
- **Variabili d'ambiente (29/11).** Tolte dalla soluzione le cinque che l'allerta non usa più (tre capienze, giorno, destinatario). Resta la soglia.
- **Allerta e simulatore (29/11).** Il flusso passava `origine` fissa a `reale`: ora c'è la variabile di prova `origineDiProva` (vuota = `reale`). Per provare con il simulatore (M8 - T7) si imposta `simulatore`. Dettagli in [allerta-soglia.md](../M5/allerta-soglia.md).
- **Flussi senza indirizzi scritti dentro.** I destinatari si leggono dal listino. Restano scritti solo due indirizzi di prova fittizi per `X-Utente-Email`.
- **Parti dell'app (29/11, pubblicata alle 16:12 circa).**
  - Stato `disdetto` nel filtro e nei badge di Contratti, e nell'elenco di Pagamenti ([contratto.md](../M4/contratto.md), [acconti-e-saldi.md](../M4/acconti-e-saldi.md)).
  - IVA con l'aliquota del contratto nel dettaglio di Contratti (`aliquota_iva`, `iva_eur`, `totale_con_iva_eur`).
  - Rinnovi: tolta la dicitura «data provvisoria, da confermare», perché il cliente ha confermato il 31/3/2027 ([prelazione-e-rinnovo.md](../M4/prelazione-e-rinnovo.md)).
  - Il messaggio del `409` della prelazione non ha richiesto modifiche: l'app mostra già il testo dell'API.
  - **`X-Utente-Email` per ruolo di prova:** commerciale usa `demo.commerciale`, amministratore `demo.approvatore`, staff `demo.staff` (formula `EmailUtente`, [contratto.md](../M4/contratto.md)). Provato in anteprima con i tre ruoli e con una firma.

Le correzioni dell'app chieste da M8 - T6 sono finite.

## Persone e utenti

| Ruolo nella prova | Chi | Utente |
|---|---|---|
| Chi vende | Andrea Asselle (decisione del 30/11) | utente demo `commerciale` |
| Chi approva (il direttore commerciale) | Alessio Bonina (decisione del 30/11) | utente dell'organizzazione scritto in Gestione come `direttore_commerciale` |
| Chi osserva | da decidere (30/11) | nessun utente: guarda l'app, i flussi e il report Power BI |

## Scenario, passo per passo

Caso di controllo: stand `P1-A07` (144 m², angolo), arredo base, allaccio 6 kW, sconto 10%: totale a listino 34.116,00 €, imponibile 30.704,40 €. Per l'approvazione si usa un secondo preventivo con sconto 15% (imponibile 28.998,60 €).

| # | Passo | Chi | Atteso | Ottenuto | Esito |
|---|---|---|---|---|---|
| 1 | Preventivo di controllo su `P1-A07`, sconto 10% | vende | imponibile 30.704,40 €; senza approvazione, «da firmare» | — | da fare |
| 2 | Secondo preventivo, sconto 15% | vende | imponibile 28.998,60 €; «in approvazione» | — | da fare |
| 3 | «Chiedi approvazione» | vende | la richiesta parte e arriva al direttore scritto in Gestione | provato il 29/11 su altri stand (`C2026-9007`, `C2026-9008`): la richiesta arriva all'indirizzo di Gestione | da rifare nello scenario |
| 4 | Il direttore **approva** con un commento | approva | contratto «da firmare», approvatore e commento salvati | `C2026-9007`: «da firmare», commento salvato (29/11) | da rifare nello scenario |
| 5 | Il direttore **rifiuta** con un commento (su un altro preventivo) | approva | contratto «annullato», stand libero | `C2026-9008`: «annullato», stand libero (29/11) | da rifare nello scenario |
| 6 | Firma del contratto, disegnata sullo schermo | vende | «firmato», stand «venduto», chiusore registrato; la firma si disegna col dito, con la penna e con il mouse | Andrea Asselle il 30/11: la firma disegnata funziona su un tablet Samsung S7, sia con la penna sia con il dito, e anche da PC con il mouse. Dichiarato da lei, non ancora su un contratto dello scenario | da rifare nello scenario, firmando dal tablet |
| 7 | Acconto | vende | «acconto pagato» | — | da fare |
| 8 | Scadenza e sollecito (variabile `giornoDiProva` di «Scadenze e solleciti») | osserva | promemoria, sollecito e passaggio all'amministrazione arrivano solo a indirizzi del team | provato il 28/11 su `C2026-9004`: i tre messaggi ai tre giorni di prova | da rifare nello scenario |
| 9 | «Rinnova» | vende | si apre un preventivo 2027 sullo stesso stand | — | da fare |
| 10 | Campagna di rinnovo | osserva | un invito a un espositore demo senza contratto 2027 | provato il 28/11: un invito a `ESP9001`, `ESP9002` escluso perché già rinnovato | da rifare dopo la pulizia dei 2027 |

### Errori (dalla scheda Test del connector: l'app non lascia sceglierli)

| # | Prova | Atteso | Ottenuto | Esito |
|---|---|---|---|---|
| E1 | `creaPreventivo` sullo stesso stand una seconda volta | `409` «Stand già venduto…» | scheda Test del connector, 30/11: `P1-Z91` 2026, già firmato, per `ESP9002`: `409`; non è nato nessun preventivo. Il testo del messaggio non è stato riportato | OK sullo stato; testo da confermare |
| E2 | `creaPreventivo` con sconto 25% | `422` | scheda Test del connector, 30/11: `P1-A04`, `ESP9001`, `sconto_pct` 0.25: `422`; non è nato nessun preventivo. Il testo del messaggio non è stato riportato | OK sullo stato; testo da confermare |
| E3 | Firma di un preventivo «in approvazione» | rifiutata | — | da fare |
| E4 | `creaPreventivo` 2027 di un altro espositore sullo stesso stand, entro la prelazione | `409` | scheda Test del connector, 30/11: `P1-Z91` 2027, `ESP9002` (lo stand era di `ESP9001` nel 2026): `409`; non è nato nessun preventivo. Il testo del messaggio non è stato riportato | OK sullo stato; testo da confermare |
| E5 | Richiesta di approvazione con un indirizzo che non è un utente dell'organizzazione | richiesta non creata; il flusso finisce «non riuscito» con il motivo | provato il 28/11: `InvalidApprovalCreateRequestAssignedToNoValidUsers`, poi corretto il flusso | OK |

### Disdetta

| # | Prova | Atteso | Ottenuto | Esito |
|---|---|---|---|---|
| D1 | Disdetta, da Gestione, di un contratto nuovo creato per la prova (mai `C2026-9001` o `C2026-9002`) | «disdetto» nell'app e stand libero | — | da fare |

## Problemi trovati (finora)

| # | Problema | Chi lo risolve | Stato |
|---|---|---|---|
| P1 | Con il direttore in Gestione su un indirizzo esterno (Gmail) la richiesta di approvazione non viene creata: Approvals accetta solo utenti dell'organizzazione | chi scrive gli indirizzi in Gestione | risolto il 29/11: il direttore è un utente `edu-its`; per la demo va scelto chi risponde |
| P2 | Se la richiesta non viene creata il flusso «Approvazione sconti» finiva «Riuscito» | Andrea Asselle | corretto il 28/11 |
| P3 | L'app dice «Richiesta inviata» anche se il flusso poi fallisce: il flusso non risponde all'app | da decidere | aperto: si vede solo dalla cronologia del flusso |
<!-- solo team -->
| P4 | Le modifiche all'app fatte dall'esterno non accendono «Salva» in Studio e Ctrl+S non scrive: la modifica del 28/11 sera si era persa | Andrea Asselle | trovato e risolto il 29/11 (vedi chiedi-approvazione.md) |
<!-- fine solo team -->

## Come l'ho provato

Per ora solo le prove di preparazione, dall'anteprima di Studio e dalla cronologia dei flussi, sull'API vera di Azure (28 e 29/11). Lo scenario completo, con tre persone, si fa con la tabella di sopra: la data e l'esito di ogni passo vanno scritti qui.

## Cosa ho deciso

- Il caso di controllo si firma **senza approvazione** (sconto 10%, nota del 5/11); l'approvazione si prova sul secondo preventivo, al 15%.
- Gli errori si provano dalla scheda Test del connector, perché l'app non lascia scegliere il 25%, né uno stand già venduto, né firmare un preventivo in approvazione.
- La disdetta si prova su un contratto nuovo, mai sui due dimostrativi.
- I contratti e i preventivi di prova si tolgono **uno per uno** con la sequenza di [contratto.md](../M4/contratto.md), mai con `npm run demo -- --togli` e mai ripristinando il database: toglierebbero utenti ed espositori di prova che servono alle altre prove e alla demo.

## Cosa resta aperto

1. **Fare la prova dello scenario** con almeno tre persone e completare le tabelle.
2. **Chi osserva e il direttore commerciale per la demo** (vedi sotto): le correzioni dell'app sono finite, restano le scelte sulle persone.
3. **Il direttore commerciale per la demo:** va scelto con il team (deve essere un utente dell'organizzazione).
4. **Alla fine della prova**, togliere i contratti 2026 di prova (devono restare solo `C2026-9001` e `C2026-9002`) e i preventivi 2027 creati, poi avvisare Andrea Comin (report Power BI) e Alessio Bonina (M8 - T8).
5. **Dopo ogni prova della demo** (2/12 pomeriggio e 3/12 mattina): togliere i dati creati, riaprire le anomalie gestite per prova, spegnere allerta e solleciti e rimettere le tre righe di stato dell'allerta a «non avvisato».
