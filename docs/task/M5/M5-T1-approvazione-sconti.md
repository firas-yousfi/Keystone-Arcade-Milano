# M5 - T1 · Approvazione sconti

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | venerdì 13/11 |
| **Ramo** | `m5-t1-approvazione-sconti` |
| **Dipende da** | M1 - T10, M3 - T9, M3 - T10 |
| **Sblocca** | M8 - T6 |

## Obiettivo

Costruire il flusso che fa approvare gli sconti: fino al 10% nessuna approvazione, dal 10% al 20% l'approvazione del direttore commerciale con commento, oltre il 20% non ammesso. L'esito torna all'API.

## Contesto

- L'approvazione dei preventivi non è il cuore della richiesta (parere del docente): si semplifica a un solo passaggio (analisi §4.1 n. 11, §8.1). I numeri: l'87,9% dei contratti ha uno sconto fino al 10% (174 su 198) e solo il 12,1% (24 su 198) arriva al 15–20%; sopra il 10% sono circa 12 contratti all'anno: nulla vicino al limite di 750 esecuzioni al mese.
- Schema deciso dal cliente (C7, 5/11): fino al 10% decide chi vende e il sistema registra chi; oltre il 10% e fino al 20% il direttore commerciale approva o rifiuta con un commento; oltre il 20% non ammesso (l'API lo rifiuta con 422 e il flusso non parte).
- L'approvatore è il direttore commerciale (C7, 5/11): resta un parametro del flusso, non scritto nel flusso.
- **Attesa dell'approvazione (decisione del 1/11, `docs/decisioni/2026-11-01-correzione-data-limite-saldi-e-approvazione.md`).** Nessun documento definisce tempi di risposta, promemoria o sostituto dell'approvatore, e C7 non li chiede. Nella prima versione non ci sono: se l'approvatore non risponde, il preventivo resta «in approvazione» e il commerciale può ripiegare su uno sconto fino al 10%, che non richiede approvazione. Scrivilo come limite noto nel documento.
- L'esito (approvato o rifiutato, con il commento) deve tornare all'API perché il preventivo possa essere firmato: si usa `POST /api/contratti/{id}/approvazione` (`registraEsitoApprovazione`, `docs/lavoro-svolto/M1/operazioni-api.md`). Se manca nel connector, **fermati** e avvisa il team.
- I flussi stanno nell'ambiente Developer comune (M3 - T3), nella soluzione ARCADE, e usano il custom connector (premium). Nell'ambiente Developer il limite è di 750 esecuzioni di flusso al mese (analisi §5.1): tutti i flussi insieme devono starci.
- Chi possiede i flussi dovrebbe essere un account di servizio del progetto, non una persona (decisioni §5): chiedi al team quale account usare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Soglia e approvatore decisi dal cliente (C7): fino al 10% decide chi vende; dal 10% al 20% approva il **direttore commerciale**, con un commento; oltre il 20% non si scende. L'approvatore resta un parametro del flusso, il suo indirizzo non si scrive nel flusso e in prova è una persona del team. Vale ancora la decisione dell'1/11: nessun tempo di risposta, promemoria o sostituto.
- **Novità del 6/11 (contratto API v1 congelato in M3 - T5).** Il commento è obbligatorio **sempre**, anche quando il direttore commerciale approva: `registraEsitoApprovazione` risponde `422` senza commento, sia con `approvato` sia con `rifiutato` (`docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`, sezione 6). Il flusso deve quindi chiedere il commento all'approvatore in entrambi i casi e mandarlo nella chiamata.
- **Novità del 10/11 per Babacar (API di M3 - T9, `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`).** Con l'esito `rifiutato` l'API porta il preventivo a `annullato` (non a «bozza»: lo stato `bozza` esiste solo nell'app), scrive il commento e lo stand torna libero; chi vende lo riapre creando un nuovo preventivo. Con `approvato` il preventivo passa a `da firmare`. Il flusso non deve aspettarsi, dopo un rifiuto, lo stato `in approvazione` o `da firmare`. `registraEsitoApprovazione` risponde `409` «Il preventivo non è in approvazione.» se l'esito è già stato scritto e `409` «Preventivo scaduto» se sono passati 30 giorni dalla creazione: il flusso mostra il messaggio. Il commento resta obbligatorio sempre.

- **Novità del 21/11 per Babacar (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** La task è scaduta il 13/11. In `README-STATO.md` la casella è spuntata (commit `b97909d`, senza «fatto il»), ma in Git non c'è niente: nessun ramo, la soluzione esportata il 19/11 non ha flussi e `docs/lavoro-svolto/M5/approvazione-sconti.md` è vuoto. Se il flusso è già nell'ambiente `ARCADE-dev`, Andrea Asselle lo verifica e Andrea Comin lo esporta in Git (M3 - T11); poi Babacar scrive il documento con le quattro sezioni (cosa hai fatto, come l'hai provato, cosa hai deciso, cosa resta aperto) e scrive la data. Finché non ci sono il documento e la data la casella non vale. Dal contratto 1.2.0: (1) `registraEsitoApprovazione` vuole `X-Utente-Email` come parametro: il flusso passa l'email di un utente `amministratore` attivo di `accesso.utente` (per la demo `demo.approvatore@esempio.test`, che rappresenta il direttore commerciale: M8 - T11); con un `commerciale` l'API risponde `403`, con un'email che non c'è «Utente non riconosciuto». (2) Il commento e chi ha deciso si leggono dal contratto (`approvato_da`, `commento_approvazione`): la «Novità del 10/11» diceva di no. Il flusso li può rimandare a chi ha chiesto lo sconto. (3) `valido_fino_al` c'è in ogni preventivo non firmato: il flusso non chiede l'approvazione di un preventivo già scaduto (l'API risponde `409` «Preventivo scaduto»). Per provarlo crea un preventivo con sconto 15% su uno stand che non sia `P1-A07`: `C2026-0002` è stato cancellato il 21/11 sera con gli altri contratti di prova. Resta in approvazione finché il flusso non lo approva o lo rifiuta.
- **Aggiornamento del 23/11 (revisione, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).** Il flusso c'è nell'ambiente ed è in Git dal 23/11 (PR 202, `power-platform/ARCADE/Workflows/Approvazionesconti-….json`): Andrea Asselle l'ha verificato il 21/11 sera e il 22/11 (`docs/lavoro-svolto/M4/controllo-flusso-approvazione-sconti.md`): l'approvazione di un 15% arriva fino alla registrazione dell'esito. Le soglie ora sono giuste (più di 0,10 e fino a 0,20) e `approvato_da` è l'email. Restano per questa task: (1) il testo della richiesta nel file esportato (righe 110 e 112) non ha gli spazi e mette lo sconto dopo «% (inserire commento obbligatorio)»: l'approvatore legge «Sconto richiesto: % (…)0.15»; (2) il rifiuto, lo sconto fino al 10% e quello oltre il 20% non sono provati; (3) `X-Utente-Email` dopo il connector 1.2.0; (4) il documento `docs/lavoro-svolto/M5/approvazione-sconti.md` (ancora di 2 byte) e «fatto il …» in `README-STATO.md`. Per questo la casella è tornata vuota: torna spuntata con il documento e la data. Il pulsante nell'app lo costruisce Andrea Asselle (nota del 23/11 in M4 - T6).

**Domande collegate** (testo intero, dall'analisi §11):

- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»

## Input

| Cosa | Dove |
|---|---|
| Regola e numeri | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §8.1 |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) e la specifica 1.0.0 (`api/specifica/arcade-openapi-2.0.json`) |
| Connector provato | `docs/lavoro-svolto/M3/connettore-prove.md` (M3 - T10) |
| Risposta del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10): C7 |

## Cosa produrre

- Il flusso «Approvazione sconti» nella soluzione ARCADE.
- `docs/lavoro-svolto/M5/approvazione-sconti.md`: diagramma del flusso, parametri (approvatore), come si avvia dall'app, esiti e messaggi, numero di esecuzioni attese al mese.

## Passi

1. Crea il ramo `m5-t1-approvazione-sconti` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale di Power Automate le azioni che usi (approvazioni, posta, ricorrenza) e scrivi quali sono standard e quali premium.
3. Disegna il flusso sulla carta: avvio dall'app (pulsante «Chiedi approvazione» sul preventivo con sconto oltre il 10%), lettura del preventivo dal connector, avvio dell'approvazione con un solo approvatore e commento, scrittura dell'esito nell'API.
4. Costruisci il flusso con l'approvatore come parametro e un messaggio in italiano con stand, espositore, sconto e totale.
5. Gestisci i tre casi: sconto 10% (il flusso non serve), sconto 15% (approvazione), sconto 25% (l'API rifiuta già alla creazione).
6. Prova i tre casi con preventivi d'esempio e con l'approvatore impostato su una persona del team. Scrivi nel documento il risultato di ognuno.
7. Calcola le esecuzioni attese al mese (circa 12 preventivi oltre il 10% all'anno più le prove) e scrivile.
8. Scrivi `docs/lavoro-svolto/M5/approvazione-sconti.md`. Commit, push e pull request.

## Fatto quando

- Sconto 15%: l'approvatore riceve la richiesta con commento, approva o rifiuta e l'esito si vede sul preventivo.
- Sconto 25%: il preventivo è rifiutato dall'API e il flusso non parte.
- Sconto 10%: nessuna approvazione richiesta.
- L'approvatore è un parametro, non scritto nel flusso.
- Il documento stima le esecuzioni al mese (molto sotto 750), dice cosa dipende da C7 e scrive il limite noto sull'attesa dell'approvazione.
- Il file `docs/lavoro-svolto/M5/approvazione-sconti.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m5-t1-approvazione-sconti` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** crea tre preventivi di prova con sconto 10%, 15% e 25% e controlla gli esiti nell'app; l'approvatore è una persona del team.

## Cosa NON fare

- Non scrivere nel flusso il nome dell'approvatore.
- Non costruire promemoria, tempi di risposta o sostituto dell'approvatore: non sono definiti (decisione del 1/11).
- Non permettere sconti oltre il 20%.
- Non inviare richieste a persone fuori dal team durante le prove.
- Non riaprire C7: il cliente ha deciso il 5/11 la soglia al 10%, l'approvazione del direttore commerciale fino al 20% e che oltre il 20% non si scende.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m5-t1-approvazione-sconti`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Gli sconti oltre il 10% passano dal direttore commerciale con commento e l'esito torna al preventivo`
- **Pull request:** titolo `M5 - T1 Approvazione sconti`. Nel testo scrivi i tre casi provati, le esecuzioni stimate al mese e cosa dipende ancora da C7.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M5 - T1** …` e aggiungi in fondo alla riga `· fatto il 13/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
