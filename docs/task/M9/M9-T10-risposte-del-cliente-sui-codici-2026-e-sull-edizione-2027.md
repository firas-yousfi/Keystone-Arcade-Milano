# M9 - T10 · Risposte del cliente sui codici dei biglietti 2026 e sull'edizione 2027

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | mercoledì 9/12 |
| **Ramo** | `m9-t10-risposte-del-cliente-sui-codici-2026-e-sull-edizione-2027` |
| **Dipende da** | M7 - T9, M9 - T2, M9 - T14, M9 - T15 |
| **Sblocca** | M9 - T13, M9 - T4 |

> **Scartata il 7/12/2026 (Firas Yousfi): non si fa.** Il cliente non ha risposto alle domande del SAL 2 (`docs/lavoro-svolto/M9/esito-sal2.md`, M9 - T14): restano i codici `T` e cifre e le date provvisorie del 2027, quindi non c'è niente da adeguare. Vincenzo Angellotti: nessun ramo e nessun lavoro; la casella resta vuota, il codice non si riusa e le ore non contano nel carico. Se il cliente risponde dopo e la risposta cambia qualcosa, lo decide Firas. Quello che segue resta solo come storia.

## Obiettivo

Adeguare il sistema a quello che il cliente risponde il 4/12 alle due domande della slide «Cosa ci serve da voi»: la forma dei codici dei biglietti 2026 e le date dell'edizione 2027. **La task parte da un messaggio di Albert** (M9 - T14), che scrive l'esito del SAL e ti avvisa solo se la risposta cambia qualcosa. Se il messaggio non arriva, i codici sono `T` e cifre e le date provvisorie restano: non c'è lavoro da fare e Firas la segna «non serviva». **Se martedì 8/12 alle 12:00 non ti è arrivato niente, scrivi tu a Firas** («Ciao Firas, non mi è arrivato nessun messaggio di Albert per M9 - T10: se al SAL il cliente non ha cambiato niente la task non serve. La scarti tu? Se invece qualcosa è cambiato, lo chiedo ad Albert.») e non fare altro finché non risponde: la scartata la segna lui.

## Contesto

- **Nota del 3/12 (ordine di M9).** Si fa dopo M9 - T2 (che cambia chiavi e password) e dopo M9 - T15 (anche quella ripubblica l'API: se possibile si ripubblica una volta sola, col sì di Firas). Se cambi il codice dopo che M9 - T2 ha consegnato, scrivi ad Andrea Comin: `trasloco.md` va riletto. Il README dice se date e listino 2027 sono provvisori o confermati: lo scrive M9 - T13 dopo di te.
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). Le due domande sono nella presentazione (`docs/lavoro-svolto/M8/presentazione-sal.md`, slide 7); le risposte arrivano dopo il SAL e le scrive Albert (M9 - T14); questa task le applica.
- **Codici 2026.** La pagina di scansione presume `T` e cifre (nel 2024 e nel 2025 sono `T` e 8 cifre: `docs/lavoro-svolto/M7/pagina-di-scansione.md`, «Cosa resta aperto» 1). Se la forma cambia si corregge una riga, `FORMA_BIGLIETTO` in `js/scansione.js`, e si ripubblica l'API.
- **Edizione 2027.** Date e prezzi sono provvisori (`docs/lavoro-svolto/M8/edizione-2027.md`). Il listino lo carica l'ufficio commerciale dalla pagina Gestione: non è lavoro del team. Resta da aggiornare la riga dell'edizione e mettere `date_confermate` a vero.
- **Le domande al cliente sono quattro** (`SAL 2/domande-al-cliente-sal2.md`). Questa task applica la **1** (codici) e la **2** (date 2027). La **3** (listino 2027) non è lavoro del team: lo carica l'ufficio commerciale dalla pagina Gestione, e finché non lo fa i prezzi restano provvisori. La **4** (uscite) la decide Firas: se la risposta chiede di cambiare API, simulatore o viste, non si fa qui.
- **Azure non si tocca senza il sì di Firas**: ripubblicare l'API e aggiornare la riga dell'edizione sono due modifiche di Azure. Prima di farle scrivigli cosa cambia.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Le domande | `docs/lavoro-svolto/M8/presentazione-sal.md` (slide 7) e `SAL 2/domande-al-cliente-sal2.md` (domande 1 e 2) |
| Pagina di scansione | `api/arcade/src/main/resources/static/js/scansione.js` e `docs/lavoro-svolto/M7/pagina-di-scansione.md` |
| Edizione 2027 | `docs/lavoro-svolto/M8/edizione-2027.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/risposte-del-cliente-del-4-12.md`: cosa ha risposto il cliente (chi, quando, con quali parole), cosa hai cambiato, come l'hai provato e cosa resta aperto; oppure «nessuna modifica» con la risposta.
- Se serve, il codice corretto e le prove dell'API che passano (`bash api/arcade/prova.sh`).

## Passi

1. Crea il ramo `m9-t10-risposte-del-cliente-sui-codici-2026-e-sull-edizione-2027` da `origin/main` e spingilo.
2. Leggi il messaggio di Albert e `docs/lavoro-svolto/M9/esito-sal2.md`: dicono cosa ha risposto il cliente il 4/12, parola per parola.
3. Codici: se la forma cambia, correggi `FORMA_BIGLIETTO` e le prove della pagina; prova con un codice nuovo e con uno vecchio.
4. Edizione 2027: se le date sono confermate, aggiorna la riga e `date_confermate` come in `edizione-2027.md` (con il sì di Firas), e riscrivi lo script dei dati se la sovrascrive.
5. Se hai cambiato il codice, ripubblica l'API (con il sì di Firas) e riprova da Azure la pagina di scansione.
6. Scrivi `docs/lavoro-svolto/M9/risposte-del-cliente-del-4-12.md`. Commit, push e pull request.

## Fatto quando

- La risposta del cliente è richiamata dall'esito di Albert (`esito-sal2.md`), con la data.
- Se la forma dei codici cambia, la pagina accetta i nuovi e rifiuta quelli sbagliati (provato); altrimenti è scritto «nessuna modifica».
- Se le date 2027 sono confermate, la riga dell'edizione le ha e `date_confermate` è vero; altrimenti è scritto che restano provvisorie e lo dice il README.
- Nel file è scritto cosa ha risposto il cliente sul listino 2027 e sulle uscite (anche «non risposto»), con rimando a `esito-sal2.md`: il listino resta provvisorio finché l'ufficio non lo carica.
- Il file `docs/lavoro-svolto/M9/risposte-del-cliente-del-4-12.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t10-risposte-del-cliente-sui-codici-2026-e-sull-edizione-2027` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** il passo 3 con il codice nuovo, dalla pagina `scansione.html`.

## Cosa NON fare

- Non cambiare la forma dei codici senza una risposta scritta del cliente.
- Non caricare il listino 2027: lo carica l'ufficio commerciale.
- Non ripubblicare l'API né toccare il database di Azure senza il sì di Firas.
- Non costruire niente per le uscite (API, simulatore, viste): le decide Firas.
- Non lasciare visite di prova nei dati.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t10-risposte-del-cliente-sui-codici-2026-e-sull-edizione-2027`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il sistema usa la forma dei codici dei biglietti 2026 e le date del 2027 che il cliente ha confermato`
- **Pull request:** titolo `M9 - T10 Risposte del cliente sui codici 2026 e sull'edizione 2027`. Nel testo scrivi la risposta del cliente e cosa è cambiato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T10** …` e aggiungi in fondo alla riga `· fatto il 9/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
