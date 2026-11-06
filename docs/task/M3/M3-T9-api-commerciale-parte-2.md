# M3 - T9 · API commerciale, parte 2

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 8 |
| **Entro** | mercoledì 11/11 |
| **Ramo** | `m3-t9-api-commerciale-parte-2` |
| **Dipende da** | M1 - T1, M1 - T10, M2 - T9, M3 - T8 |
| **Sblocca** | M3 - T10, M4 - T3, M5 - T1, M9 - T2 |

## Obiettivo

Scrivere le operazioni di vendita: creare un preventivo con le righe in una sola transazione, firmare il contratto, registrare acconto e saldo, leggere i contratti con le scadenze e i ritardi e registrare l'esito dell'approvazione di uno sconto. Il server calcola gli importi e rifiuta quello che non va.

## Contesto

- Con la strada A il preventivo intero (testata e righe) arriva in **una chiamata** e l'API lo salva in un'unica transazione: tutto o niente (analisi §5.3, decisioni §5).
- Regole del listino 2026 (M1 - T1): area = `mq` × prezzo del padiglione (190, 170, 125 €/m²); maggiorazione sul solo costo dell'area (angolo 10%, penisola 15%, isola 25%); extra e sponsorizzazioni come da listino con le loro disponibilità; imponibile = totale a listino × (1 − sconto).
- Sconti (risposta del cliente, 5/11): fino al 10% nessuna approvazione; oltre il 10% e fino al 20% l'approvazione del direttore commerciale; oltre il 20% non ammesso. L'API non accetta mai lo sconto oltre il 20% (422).
- Pagamenti (risposta C8 del cliente, 5/11): acconto 30% dell'imponibile dopo lo sconto, con scadenza firma + 15 giorni; saldo 30 giorni prima dell'apertura e, se l'acconto cadrebbe dopo il saldo, acconto e saldo scadono entrambi 15 giorni dopo la firma. Si registrano solo le date. La firma dopo `data_limite_vendite` (apertura − 15 giorni: per il 2026 il 3/12/2026, parametro dell'edizione) è rifiutata con 409 «vendite chiuse»; la data non sta nel codice.
- **Piano B per il SAL 2 (aggiunta del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Se l'API vera di M3 - T9 non è pronta l'11/11, per il SAL 2 (13/11) il contratto 2026 si vende sull'API finta (M3 - T6), a cui il connector (M3 - T7) è già collegato: lo si dichiara al cliente e M3 - T10 sposta il connector sull'API vera appena c'è.
- Controlli nell'API (decisioni §5): stand già venduto, limite di sconto, scrittura tutto o niente, registro delle modifiche. Se serve una tabella in più per il registro, migrazione nuova con il sì di Firas (schema congelato).
- L'esito dell'approvazione di un preventivo con sconto oltre il 10% lo scrive il flusso M5 - T1 con `POST /api/contratti/{id}/approvazione` (`registraEsitoApprovazione`, `docs/lavoro-svolto/M1/operazioni-api.md`).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il preventivo ha una **validità di 30 giorni** dalla creazione (`creato_il`, `valido_fino_al` nella risposta): dopo, scade, lo stand o il pacchetto tornano liberi e la firma dà `409` «Preventivo scaduto». La bozza non blocca nulla. Mostra anche l'**IVA a parte** (`iva_eur`, `totale_con_iva_eur`, aliquota dal parametro dell'edizione: 0,22, da confermare); contratti e pagamenti restano sull'imponibile. La soglia di approvazione è un parametro dell'edizione (0,10): fino al 10% `da firmare`, oltre il 10% e fino al 20% `in approvazione`. Il preventivo di controllo (sconto 10%, imponibile 30.704,40 €) non richiede approvazione: per provare l'approvazione usa uno sconto del 15% (imponibile 28.998,60 €, acconto 8.699,58 €). La disdetta di un contratto firmato è fuori dalla prima versione.
- **Novità del 6/11 da M3 - T8 (contratto 1.1.0 e preventivi scaduti).** (1) La specifica è la **1.1.0** (`docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`): le maggiorazioni hanno la `percentuale` nel listino. Calcola la maggiorazione nel preventivo con la percentuale che leggi dal database (`commerciale.voce_listino.percentuale`), come fa `GET /api/listino`, e non scriverla nel codice. (2) **Un preventivo scaduto va annullato prima di crearne uno nuovo.** `GET /api/stand` e `GET /api/listino` (M3 - T8, `RegoleContratto`) considerano libero lo stand e libero il pacchetto di un preventivo `in approvazione` o `da firmare` creato da più di `validita_preventivo_giorni`, ma la riga resta nel database e l'indice `uq_contratto_edizione_stand` vale per tutti i contratti non `annullato`: un nuovo preventivo sullo stesso stand darebbe un errore del database. In `creaPreventivo`, se lo stand ha un preventivo scaduto, mettilo `annullato` nella stessa transazione e poi inserisci il nuovo. Se preferisci cambiare l'indice serve una migrazione nuova e il sì di Firas.

**Domande collegate** (testo intero, dall'analisi §11):

- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»
- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»

## Input

| Cosa | Dove |
|---|---|
| Contratto | `api/specifica/arcade-openapi-2.0.json` (1.0.0) e `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Regole di vendita | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1) |
| Schema e dati | `db/migrazioni/`; `commerciale.*` caricato (M2 - T9) |
| Esito del SAL 1 | `docs/decisioni/*esito-sal1.md` (M1 - T10): risposte a C7 e C8 |
| Parte 1 | `api/arcade/` (M3 - T8) |

## Cosa produrre

- Nel progetto `api/arcade/`: `POST /api/preventivi`, `POST /api/contratti/{id}/firma`, `POST /api/contratti/{id}/pagamenti`, `GET /api/contratti` e `POST /api/contratti/{id}/approvazione`, conformi al contratto.
- Test automatici, compresi i casi di errore e la transazione.
- Aggiornamento di `api/arcade/LEGGIMI.md`.
- `docs/lavoro-svolto/M3/api-commerciale-parte-2.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t9-api-commerciale-parte-2` da `origin/main` e spingilo.
2. Preventivo: il server calcola area, maggiorazione, extra, sponsorizzazioni, totale a listino e imponibile dai dati del database, **senza fidarsi dei totali** che arrivano dal client. Testata e righe in una transazione: se una riga fallisce non si salva niente.
3. Errori: stand già venduto nell'edizione 409; sconto oltre il 20% 422; sponsorizzazione oltre la disponibilità 409; ruolo non ammesso 403.
4. Sconto oltre il 10%: il preventivo nasce in stato «in approvazione» e non si può firmare finché non è approvato (l'approvatore è il direttore commerciale, risposta C7 del 5/11).
5. Firma: registra la data e chi ha chiuso la vendita (l'utente dell'email), mette lo stand come venduto nell'edizione. Solo utente commerciale e amministratore.
6. Pagamenti: acconto e saldo con scadenza calcolata e, se richiesto, importo e data.
7. `GET /api/contratti`: contratti e preventivi con righe, pagamenti, scadenze, `in_ritardo` e `giorni_di_ritardo`, con i filtri `edizione`, `stato`, `id_espositore`, `codice_stand` e `id_contratto`. `POST /api/contratti/{id}/approvazione`: l'esito (`approvato` o `rifiutato` con commento) porta il preventivo da «in approvazione» a «da firmare» oppure lo riapre; solo amministratore; 409 se il preventivo non è in approvazione, 422 se manca il commento di un rifiuto.
8. Scrivi i test, compreso quello della transazione (una riga sbagliata → niente nel database). Rimetti il difetto: togli la transazione e controlla che il test lo segnali.
9. Scrivi `docs/lavoro-svolto/M3/api-commerciale-parte-2.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
10. Aggiorna il `LEGGIMI.md`. Commit, push e pull request.

## Fatto quando

- `./mvnw test` passa.
- Preventivo di prova su `P1-A07` (144 m², angolo) con arredo base e allaccio 6 kW e sconto 10%: totale a listino 34.116,00 € (27.360 area + 2.736 maggiorazione + 3.600 arredo + 420 allaccio) e imponibile 30.704,40 €. Acconto 30% dell'imponibile (ASSUNZIONE): 9.211,32 €.
- Un secondo preventivo sullo stesso stand e la stessa edizione dopo la firma dà 409.
- Uno sconto del 25% dà 422.
- Con una riga non valida non resta niente nel database (transazione).
- La firma registra chi ha chiuso la vendita.
- `GET /api/contratti` restituisce il contratto firmato con le righe e le due scadenze; un pagamento registrato dopo la scadenza ha `in_ritardo` vero.
- Con l'esito `approvato` un preventivo al 15% passa da «in approvazione» a «da firmare» e si può firmare; con `rifiutato` si riapre; senza commento dà 422, sia con `approvato` sia con `rifiutato` (decisione del 6/11: il direttore commerciale approva o rifiuta sempre con un commento).
- Il file `docs/lavoro-svolto/M3/api-commerciale-parte-2.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
# poi la chiamata di prova del preventivo su P1-A07 (corpo come in operazioni-api.md): l'imponibile deve essere 30704.40
```

## Cosa NON fare

- Non fidarti dei totali inviati dall'app: li calcola il server.
- Non salvare testata e righe in chiamate separate.
- Non accettare sconti oltre il 20%.
- Non cambiare lo schema o il contratto senza il sì di Firas (è anche l'autore: scrivilo comunque nella decisione).
- Non riaprire C7 e C8: il cliente le ha decise il 5/11 (sconti al 10% e fino al 20%; acconto e saldo, data limite delle vendite). Sono in `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`.

## Dati

Pulito. Leggi e scrivi sul commerciale pulito. Anomalie da rispettare: gli acconti senza data (8) e i pagamenti fuori ordine (2) sono in quarantena e gli 8 saldi senza data sono crediti aperti nel pulito e non si ricreano da qui

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Commerciale | Codici `SPAZIO` e `MAGG` senza suffisso nei dati storici | Per i contratti nuovi l'API usa i codici del listino |
| Commerciale | Acconto: scadenza firma + 15 giorni nei dati storici, «alla firma» nel listino | Scadenza parametrica; la scelta dipende da C8 |

## Consegna

- **Ramo:** `m3-t9-api-commerciale-parte-2`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'API crea un preventivo completo in una sola operazione, firma il contratto e registra acconto e saldo`
- **Pull request:** titolo `M3 - T9 API commerciale, parte 2`. Nel testo scrivi i casi di errore provati, le scelte su sconto e pagamenti e cosa dipende ancora dal cliente (C7, C8).
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T9** …` e aggiungi in fondo alla riga `· fatto il 11/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
