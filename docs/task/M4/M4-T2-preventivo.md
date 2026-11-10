# M4 - T2 · Preventivo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | giovedì 12/11 |
| **Ramo** | `m4-t2-preventivo` |
| **Dipende da** | M1 - T1, M3 - T7, M4 - T1 |
| **Sblocca** | M4 - T3, M4 - T7 |

## Obiettivo

Costruire nell'app la schermata del preventivo: stand dalla planimetria, maggiorazione, extra, sponsorizzazioni, sconto e totale in anteprima. Il salvataggio è una sola chiamata al connector.

## Contesto

- Fase «prima»: vendita di uno stand, dal preventivo al contratto (commessa p. 2). Con la strada A il preventivo intero (testata e righe) parte in una sola chiamata e l'API lo salva in un'unica transazione (analisi §5.3).
- L'app mostra un'anteprima; gli importi veri li calcola il server (M3 - T9), che rifiuta stand già venduti (409), sconti oltre il 20% (422) e sponsorizzazioni oltre la disponibilità (409).
- Sconti (C7, risposta del 5/11): fino al 10% nessuna approvazione; oltre il 10% e fino al 20% l'approvazione del direttore commerciale (flusso M5 - T1); oltre il 20% non ammesso.
- Regole di prezzo (M1 - T1): area = metri quadri × prezzo del padiglione; maggiorazione sul solo costo dell'area (angolo 10%, penisola 15%, isola 25%); extra del listino (arredo base 25 € al m²).
- Il connector è disponibile dal 9/11 contro l'API finta; l'API vera arriva l'11/11 (M3 - T9) e il connector definitivo il 12/11 (M3 - T10): sviluppa contro il connector e fai la prova di salvataggio vero quando è pronto.
- **Novità del 4/11 per Andrea Asselle** (specifica corretta, `docs/decisioni/2026-11-04-correzioni-dopo-il-controllo-di-m2-t3-m1-t7-m3-t4.md`). In `creaPreventivo` la `quantita` di ogni riga è un numero intero, almeno 1. Lo sconto (`sconto_pct`) è una frazione, non una percentuale: 0,10 vale 10%, massimo 0,20; l'app mostra 10% e manda 0,10. Il preventivo salvato nasce con `stato` `in approvazione` o `da firmare`.
- L'app vive nella soluzione ARCADE dell'ambiente Developer comune (M3 - T3). Power Apps usa connettori premium: serve la licenza Power Apps o il Developer Plan, per sviluppo e test (analisi §5.4).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il preventivo mostra anche l'**IVA a parte** (`iva_eur` e `totale_con_iva_eur`; aliquota dal listino: 0,22, da confermare) e la **validità** (`valido_fino_al`, 30 giorni dalla creazione): un preventivo non firmato entro 30 giorni scade. Contratti e pagamenti restano sull'imponibile. Il preventivo di controllo (sconto 10%, imponibile 30.704,40 €) non richiede più approvazione: per provare l'approvazione usa uno sconto del 15% (imponibile 28.998,60 €).
- **Novità del 6/11 per Andrea Asselle (contratto API v1 congelato in M3 - T5).** I campi del preventivo della Novità del 5/11 sono ora nel contratto, versione **1.0.0** (`api/specifica/arcade-openapi-2.0.json`, `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`): `valido_fino_al`, `iva_eur` e `totale_con_iva_eur` nella risposta di `creaPreventivo`, con le stesse regole dello sconto (fino al 10% `da firmare`, oltre il 10% e fino al 20% `in approvazione`). Quando Andrea Comin ti avvisa (M3 - T7) che il connector è pronto sul contratto v1, i nomi che trovi nel connector sono questi.
- **Novità del 6/11 per Andrea Asselle (contratto API 1.1.0).** La specifica è passata alla versione **1.1.0** (`docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`): dove la nota sopra dice 1.0.0 vale la 1.1.0. Nel listino le maggiorazioni di posizione (`MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`) non hanno un prezzo in euro: hanno il campo `percentuale` (frazione, 0,10 = 10%), che è una percentuale sul prezzo dell'area (unità «% su area»). Per l'anteprima della maggiorazione leggi la percentuale dal listino e non scriverla nell'app: è un parametro. Quando Andrea Comin ti avvisa (M3 - T7) che il connector è pronto, il campo è nel connector.
- **Novità del 10/11 per Andrea Asselle (API di M3 - T9, `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`).** Se il direttore commerciale rifiuta lo sconto, l'API porta il preventivo a `annullato` e lo stand torna libero: la «bozza» esiste solo nell'app. «Riaprire» un preventivo rifiutato vuol dire quindi ricomporlo nell'app con gli stessi dati (stand, espositore, righe) e rimandarlo con `POST /api/preventivi` (`creaPreventivo`), per esempio con uno sconto che non richiede approvazione: nasce con un numero di contratto nuovo e il vecchio resta `annullato`. Se nel frattempo un altro ha preso lo stand, la risposta è `409` «Stand già venduto nell'edizione 2026.».

## Input

| Cosa | Dove |
|---|---|
| Regole di prezzo | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1) |
| Operazioni usate | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5): `leggiListino`, `elencoStand`, `creaPreventivo` (nomi come nella specifica) |
| App e collection | `docs/lavoro-svolto/M4/app-backoffice.md` (M4 - T1) |
| Connector | `docs/lavoro-svolto/M3/connettore-prove.md` (M3 - T7, T10) |

## Cosa produrre

- La schermata «Preventivo» nell'app.
- `docs/lavoro-svolto/M4/preventivo.md`: come si usa, cosa calcola l'anteprima, come vengono gestiti gli errori, immagini.

## Passi

1. Crea il ramo `m4-t2-preventivo` da `origin/main` e spingilo.
2. Scegli lo stand dalla planimetria (solo quelli liberi nell'edizione 2026) e l'espositore dall'anagrafica.
3. Aggiungi le scelte: allaccio elettrico (nessuno, 3 kW, 6 kW), fibra, arredo base (al m²), pass aggiuntivi, parcheggio, sponsorizzazioni con la disponibilità, sconto (0, 5, 10, 15, 20%).
4. Mostra l'anteprima: area, maggiorazione, extra, totale a listino, sconto, imponibile.
5. Il pulsante «Salva» fa **una sola chiamata** `creaPreventivo` con testata e righe. Mostra all'utente i messaggi di errore dell'API (409, 422, 403) in italiano.
6. Con sconto oltre il 10% mostra che il preventivo è «in approvazione».
7. Prova con il preventivo di controllo e con i tre errori. Scrivi `docs/lavoro-svolto/M4/preventivo.md`. Commit, push e pull request.

## Fatto quando

- Preventivo di controllo: stand `P1-A07` (144 m², angolo) con arredo base e allaccio 6 kW e sconto 10%: totale a listino 34.116,00 €, imponibile 30.704,40 €.
- L'anteprima dell'app e il valore calcolato dall'API coincidono sul caso di controllo.
- Un secondo preventivo sullo stesso stand e la stessa edizione dà il messaggio «stand già venduto» (409).
- Uno sconto del 25% non si può selezionare o viene rifiutato dall'API con un messaggio chiaro (422).
- Il salvataggio è una sola chiamata (controlla nella cronologia delle chiamate del connector).
- Il file `docs/lavoro-svolto/M4/preventivo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** crea il preventivo di controllo nell'app e confronta l'anteprima con la risposta dell'API; poi ripeti con lo stesso stand e con sconto 25% e leggi i messaggi.

## Cosa NON fare

- Non calcolare gli importi veri nell'app: li calcola l'API.
- Non salvare testata e righe con chiamate separate.
- Non permettere lo sconto oltre il 20%.
- Non usare dati personali veri.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m4-t2-preventivo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Dall'app si compone un preventivo completo e lo si salva con una sola chiamata`
- **Pull request:** titolo `M4 - T2 Preventivo`. Nel testo scrivi come hai provato il preventivo di controllo e gli errori.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T2** …` e aggiungi in fondo alla riga `· fatto il 12/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
