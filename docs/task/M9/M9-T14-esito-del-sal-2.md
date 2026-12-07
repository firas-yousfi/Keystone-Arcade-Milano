# M9 - T14 · Esito del SAL 2

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 1 |
| **Entro** | martedì 8/12, ore 12:00 |
| **Ramo** | `m9-t14-esito-del-sal-2` |
| **Dipende da** | M8 - T13 |
| **Sblocca** | M9 - T10, M9 - T13, M9 - T17, M9 - T4 |

## Obiettivo

Scrivere cosa ha risposto il cliente al SAL del 4/12, in particolare alle due richieste della slide «Cosa ci serve da voi», quali decisioni ne vengono e cosa cambia. Se la risposta cambia qualcosa, scrivere tu a Vincenzo: da questa task parte M9 - T10.

## Contesto

- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). Per il SAL 1 l'esito era una task (M1 - T10); per il SAL 2 nessuna task diceva chi scrive cosa ha risposto il cliente.
- La slide 7 la presenti tu, con due richieste: **(1)** la forma dei codici dei biglietti 2026, oggi `T` e cifre; **(2)** le date ufficiali e il listino 2027, che l'ufficio carica da solo dalla pagina Gestione (`docs/lavoro-svolto/M8/presentazione-sal.md`). Prendi le note il 4/12, mentre le ricordi: la task è per martedì 8/12, ore 12:00.
- **Listino 2027 (domanda 3).** Non fa partire M9 - T10: lo carica l'ufficio commerciale dalla pagina Gestione. Scrivi cosa ha risposto il cliente (pronto, per quando, oppure «i prezzi restano quelli del 2026») e dillo a Firas.
- **Uscite (detto al SAL 2).** Il 4/12 il cliente ha detto che il QR del biglietto viene letto all'entrata e all'uscita dalla fiera. Finora aveva risposto il contrario: le uscite non esistono (5/11, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`; 26/11, punto 12 di `docs/lavoro-svolto/M8/risposte-del-cliente-2026-11-26.md`). Per questo la presenza nei padiglioni è una stima con permanenza di 4 ore, e l'opzione «ingressi meno uscite» è esclusa: `docs/decisioni/2026-11-08-presenze-permanenza-capienze.md` la riapre solo se il cliente installa i lettori in uscita. Scrivi nell'esito come l'hai sentito: quali varchi, per quale edizione (2026, e se anche 2024 e 2025), se i dati delle uscite ci arrivano e in che forma. È la domanda 4 del file `SAL 2/domande-al-cliente-sal2.md`. Cosa cambia nel sistema non lo scrivi: lo decide Firas.
- Se il cliente non ha risposto a una domanda, scrivi «non risposto». Non inventare e non riscrivere le sue parole: riportale come le hai sentite.
- Il file va nel Word per il cliente di M9: niente nomi né email di persone del cliente (di' «il referente di Factory Studios»), niente dati personali.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Le domande | `docs/lavoro-svolto/M8/presentazione-sal.md` (slide 7) |
| Un esito già scritto | `docs/lavoro-svolto/M1/esito-del-sal-1.md` e `docs/decisioni/2026-11-08-esito-sal1.md` |
| Le quattro domande mandate al cliente dopo il SAL | `SAL 2/domande-al-cliente-sal2.md` (scrivi l'esito sulle stesse quattro domande: codici dei biglietti 2026, date 2027, listino 2027, uscite) |

## Cosa produrre

- `docs/lavoro-svolto/M9/esito-sal2.md`: tabella `Domanda o tema | Cosa ha risposto il cliente | Cosa cambia | Chi lo fa`, una riga per le uscite (vedi Contesto), le decisioni che ne vengono e cosa resta aperto.
- `docs/lavoro-svolto/M8/domande-al-cliente.md` aggiornato: le quattro domande di `SAL 2/domande-al-cliente-sal2.md` (codici, date 2027, listino 2027, uscite) con la risposta (o «non risposto»); oggi il file dice «Non restano domande senza risposta».

## Passi

1. Crea il ramo `m9-t14-esito-del-sal-2` da `origin/main` e spingilo.
2. Scrivi `docs/lavoro-svolto/M9/esito-sal2.md` con le note del 4/12: le due risposte e ogni altra richiesta o osservazione del cliente.
3. **Se la forma dei codici o le date del 2027 cambiano:** scrivi a Vincenzo il messaggio qui sotto e metti nel file «inviato a Vincenzo il …». Scrivi anche a Firas.
4. **Se non cambia niente:** non scrivere a Vincenzo; scrivilo nell'esito («codici confermati `T` e cifre, date 2027 ancora provvisorie») e **scrivi a Firas**, così sa che M9 - T10 non serve e la scarta lui in `README-STATO.md`: «Ciao Firas, al SAL il cliente non ha cambiato niente (codici `T` e cifre, date 2027 ancora provvisorie): M9 - T10 non serve. La scarti tu?». Metti nel file «avvisato Firas il …».
5. Se il cliente ha chiesto altro, scrivilo nell'esito e dillo a Firas: non aggiungere task da solo.
6. **Uscite:** scrivi sempre a Firas, qualunque cosa il cliente abbia detto, perché riapre una scelta già fatta: «Ciao Firas, al SAL il cliente ha detto che il QR è letto all'entrata e all'uscita: [come l'ho sentito]. Decidi tu se e cosa cambia». Metti nel file «avvisato Firas il …». Non scrivere a Vincenzo per le uscite: M9 - T10 riguarda solo codici e date.
7. Commit, push e pull request.

## Il messaggio per Vincenzo (passo 3)

> Ciao Vincenzo, al SAL del 4/12 il cliente ha risposto alle due domande della slide 7: **codici dei biglietti 2026:** [la risposta, con le sue parole]; **date e listino 2027:** [la risposta]. Tocca a te M9 - T10, entro mercoledì 9/12: se cambia la forma dei codici, correggi `FORMA_BIGLIETTO` in `js/scansione.js` e riprova la pagina di scansione; se le date 2027 sono confermate, aggiorna la riga dell'edizione e `date_confermate`. Ripubblicare l'API e toccare il database di Azure solo col sì di Firas. Il testo intero è in `docs/lavoro-svolto/M9/esito-sal2.md`.

## Fatto quando

- Le due risposte sono scritte, o è scritto «non risposto».
- Se qualcosa cambia, Vincenzo ha ricevuto il messaggio (data nel file) e Firas lo sa; se non cambia niente, è scritto e Firas ha ricevuto il messaggio «M9 - T10 non serve» (data nel file).
- Nel file non ci sono nomi o email di persone del cliente.
- Le uscite sono scritte come le hai sentite (o «non so»), e Firas lo sa (data nel file).
- Il file `docs/lavoro-svolto/M9/esito-sal2.md` c'è e dice cosa ha risposto il cliente, quali decisioni ne vengono e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t14-esito-del-sal-2` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** rileggi la tabella accanto alle slide: ogni risposta è dove la domanda era.

## Cosa NON fare

- Non inventare una risposta che il cliente non ha dato.
- Non scrivere nomi o email di persone del cliente.
- Non aggiungere o togliere task dal piano: dillo a Firas.
- Non decidere cosa cambia per le uscite (API, simulatore, viste, cruscotto): lo decide Firas.
- Non toccare il codice né il database di Azure: lo fa Vincenzo, con il sì di Firas.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t14-esito-del-sal-2`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il team sa cosa ha risposto il cliente al SAL del 4/12 e cosa cambia`
- **Pull request:** titolo `M9 - T14 Esito del SAL 2`. Nel testo scrivi le due risposte e se hai scritto a Vincenzo.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T14** …` e aggiungi in fondo alla riga `· fatto il 8/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
