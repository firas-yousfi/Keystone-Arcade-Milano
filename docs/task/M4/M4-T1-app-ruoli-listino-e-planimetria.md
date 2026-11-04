# M4 - T1 · App, ruoli, listino e planimetria

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | venerdì 6/11 |
| **Ramo** | `m4-t1-app-ruoli-listino-e-planimetria` |
| **Dipende da** | M1 - T1, M1 - T3, M1 - T5, M3 - T3, M3 - T4 |
| **Sblocca** | M4 - T2 |

## Obiettivo

Creare l'app canvas del back-office nell'ambiente Developer, con la struttura delle schermate, i pulsanti diversi per ruolo, la schermata del listino e quella della planimetria, con dati d'esempio pronti per essere sostituiti dal connector.

## Contesto

- **Prima di cominciare, due cose che non riguardano l'app** (decisione del 3/11, `docs/decisioni/2026-11-03-pendenze-affidate-ad-andrea-asselle.md`). Ore e data di questa task non cambiano.
  - **Abbonamento Azure.** L'API gira su Azure e l'abbonamento lo apre il team BAD (`docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md`). Verifica come si fa: Azure for Students (per la pagina Microsoft, solo studenti universitari a tempo pieno, un account a persona) oppure un account gratuito con carta. Di' a Firas e a Vincenzo chi lo apre e come, **entro il 5/11**: senza abbonamento Vincenzo non può pubblicare l'API finta, che scade il 6/11. Se nessuno può aprirlo, il piano B a costo zero è Render più Neon (stessa decisione).
  - **Conferme di accesso.** Sei amministratore dell'ambiente ARCADE-dev insieme a Firas. Controlla che ognuno dei sette lo veda da make.powerapps.com e scrivi la data di ognuno nella colonna «Conferma di accesso» di `docs/lavoro-svolto/M3/ambiente-developer.md`, **entro il 13/11**, con una pull request a parte.
- Il back-office commerciale è dell'ufficio commerciale e lo costruisce il BAD 1 in Power Apps (analisi §2, §5.5). Tutto quello che toccano persone esterne è web: qui lavora solo l'ufficio.
- Il ruolo dell'utente lo dà l'API (`GET /api/io`): la Power App mostra i pulsanti in base al ruolo e l'API rifiuta comunque le azioni non ammesse (decisioni §3). Ruoli del back-office: `amministratore` e `commerciale` (l'utente commerciale; matrice di M1 - T3). Staff ed espositori lavorano sul web, non qui: con uno di quei ruoli, o con la risposta `403` di `chiSonoIo` (utente senza ruolo), l'app non mostra pulsanti ma il messaggio «Questo utente non può usare il back-office».
- **Novità del 4/11 per Andrea Asselle.** Se hai staccato il ramo prima delle 18:24 del 4/11, porta nel tuo ramo `origin/main` prima di continuare: la pull request 134 ha cambiato qui gli stati dello stand (tre), il ruolo (`commerciale`) e i campi e le voci del listino (18 voci e 2 condizioni), come la specifica (`docs/decisioni/2026-11-04-nomi-della-specifica-in-m4-t1.md`). La specifica è stata corretta anche il 4/11 (`docs/decisioni/2026-11-04-correzioni-dopo-il-controllo-di-m2-t3-m1-t7-m3-t4.md`): rileggi `api/specifica/arcade-openapi-2.0.json` prima di creare le collection.
- I dati sono piccoli (135 espositori, 130 stand, 20 voci di listino, circa 200 contratti): all'avvio l'app carica le liste intere in una collection, senza filtri lato server né paginazione (decisioni §5).
- Il connector arriva il 9/11 (M3 - T7): fino ad allora le collection hanno dati d'esempio con gli stessi nomi di campo della specifica, così il passaggio al connector cambia solo l'origine.
- L'app vive nella soluzione ARCADE dell'ambiente Developer comune (M3 - T3). Power Apps usa connettori premium: serve la licenza Power Apps o il Developer Plan, per sviluppo e test (analisi §5.4).

## Input

| Cosa | Dove |
|---|---|
| Processo e ruoli | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1); `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) |
| Operazioni e campi | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) e la bozza della specifica `api/specifica/arcade-openapi-2.0.json` |
| Ambiente | `docs/lavoro-svolto/M3/ambiente-developer.md` (M3 - T3) |
| Dati d'esempio | `dati/originali/ARCADE_Commerciale.xlsx`: foglio `Listino_2026` (20 righe) e foglio `Planimetria` (130 stand: `codice_stand`, `padiglione`, `mq`, `posizione`, `attivo_dal`) |

## Cosa produrre

- L'app «ARCADE Back-office» nella soluzione ARCADE dell'ambiente Developer.
- `docs/lavoro-svolto/M4/app-backoffice.md`: elenco delle schermate, pulsanti per ruolo, nome di ogni collection e da quale operazione dell'API verrà alimentata.
- Immagini delle schermate in `docs/lavoro-svolto/M4/immagini/`.

## Passi

1. Crea il ramo `m4-t1-app-ruoli-listino-e-planimetria` da `origin/main` e spingilo.
2. Nell'ambiente Developer crea l'app canvas e le schermate: home, listino, planimetria, preventivi, contratti, pagamenti, rinnovi, anomalie. Quelle dei task successivi restano vuote con il titolo.
3. Crea le collection d'esempio con i nomi dei campi della specifica (listino, stand, utente) e un ruolo scelto da una variabile per provare i pulsanti.
4. Home: i pulsanti cambiano per ruolo. Scrivi nel documento la tabella pulsante → ruoli che lo vedono, coerente con la matrice di M1 - T3. Per `staff`, `espositore` e per il `403` di `chiSonoIo` nessun pulsante e il messaggio del Contesto.
5. Schermata del listino: le 18 voci (`voci` della risposta di `leggiListino`) con `codice`, `voce`, `unita`, `prezzo_unitario_eur` e `disponibilita`. Le 2 condizioni (`condizioni`: `COND-ACCONTO` e `COND-PRELAZ`, con `codice`, `valore` e `nota`) stanno in una collection a parte.
6. Schermata della planimetria: gli stand per padiglione (P1, P2, P3) con metri quadri, posizione e stato (`libero`, `in preventivo` o `venduto`) con un colore diverso per ciascuno.
7. Scrivi `docs/lavoro-svolto/M4/app-backoffice.md` e aggiungi le immagini. Commit, push e pull request.

## Fatto quando

- L'app si apre e, cambiando il ruolo d'esempio, i pulsanti cambiano come nella tabella del documento; con il ruolo `staff` non c'è nessun pulsante e compare il messaggio.
- Il listino mostra le 18 voci d'esempio, con le 2 condizioni a parte, e la planimetria 130 stand per padiglione con i tre stati.
- I nomi delle collection e dei campi coincidono con quelli della specifica: il passaggio al connector non richiede di cambiare le schermate.
- Il documento ha la tabella pulsante → ruoli e le immagini.
- Hai detto a Firas e a Vincenzo chi apre l'abbonamento Azure e come, entro il 5/11. Le conferme di accesso dei sette si scrivono entro il 13/11, in una pull request a parte.
- Il file `docs/lavoro-svolto/M4/app-backoffice.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** apri l'app in modalità di prova, scegli il ruolo `commerciale`, poi `amministratore`, poi `staff`, e controlla i pulsanti della home; apri listino e planimetria e conta le righe (18 voci più 2 condizioni, e 130 stand).

## Cosa NON fare

- Non scrivere le regole di prezzo nell'app: le calcola l'API (M3 - T9); l'app mostra anteprime.
- Non usare dati personali veri nelle collection d'esempio.
- Non creare un'altra app o un altro ambiente: una sola app nella soluzione ARCADE.
- Non modificare il listino: è del cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m4-t1-app-ruoli-listino-e-planimetria`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'app del back-office c'è, con i pulsanti per ruolo, il listino e la planimetria`
- **Pull request:** titolo `M4 - T1 App, ruoli, listino e planimetria`. Nel testo scrivi le schermate fatte, la tabella dei pulsanti per ruolo e come hai provato i due ruoli.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T1** …` e aggiungi in fondo alla riga `· fatto il 6/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
