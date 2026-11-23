# M7 - T6 · Cruscotto staff

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 8 |
| **Entro** | giovedì 26/11 |
| **Ramo** | `m7-t6-cruscotto-staff` |
| **Dipende da** | M7 - T3, M7 - T4 |
| **Sblocca** | M8 - T4, M8 - T7 |

## Obiettivo

Costruire il cruscotto dello staff: presenze per padiglione, picco, soglie, su uno schermo unico che si legge da lontano.

## Contesto

- Fase «durante»: lo staff guarda l'affluenza in diretta su uno schermo (brief p. 7). Il cruscotto legge `GET /api/presenze` e mostra le persone presenti per padiglione rispetto alla capienza.
- Per la stima delle presenze vale la decisione di M2 - T5 (permanenza media regolabile, 4 ore di default, ASSUNZIONE).
- Le capienze sono provvisorie finché il cliente non le dà (C2): il cruscotto le mostra con la dicitura «provvisoria». Quelle del mockup (P1 14.000, P2 4.200, P3 2.300) sono i nostri valori provvisori.
- Le pagine web (cruscotto, portale, pagina di scansione) stanno nella stessa applicazione Spring Boot dell'API (`api/arcade/`) e sono in italiano (decisioni §2, applicazioni). Come si costruiscono le pagine (generate dal server o pagine statiche con JavaScript che chiamano l'API) lo sceglie Firas in M7 - T3 e vale per T6, T9 e T10.
- Il mockup ha già la «console» della giornata in fiera (sezione «Una giornata in fiera»): è il punto di partenza per grafica e colori dei padiglioni.
- Solo il ruolo staff (e l'amministratore) vede il cruscotto (matrice di M1 - T3).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente vuole l'**avviso al 90% sullo schermo dello staff**: il cruscotto lo mostra da solo, con soglia e capienze dal database (valori provvisori, che il cliente comunicherà). Con la regola nuova delle presenze il picco di P1 a 4 ore nel 2025 è 13.406, il 95,8% di 14.000 (capienza provvisoria del mockup): l'avviso al 90% scatta in prova. Le presenze per padiglione sono una stima e vanno presentate come tali: il varco dice da quale padiglione è entrata una persona, non dove si trova.
- **Novità del 6/11, da M7 - T3 (login e sessione).** Il login è pronto: `GET /web/sessione`, `POST /web/login`, `POST /web/logout`, `POST /web/password` (`api/arcade/LEGGIMI.md`, «Il login web»). Il cruscotto è dello **staff**: entra con email e password. L'amministratore non ha una password (vincolo `ck_utente_password_assente`) e quindi non apre le pagine web: legge le presenze dal connector e dai report. La sessione dura 12 ore dall'ultima richiesta (`ARCADE_SESSIONE_DURATA`) e lo schermo che chiede `GET /api/presenze` ogni pochi secondi la tiene viva; se vuoi una durata diversa per l'utente dello schermo (decisione del 3/11, ASSUNZIONE: una sessione per la giornata di apertura) la decidi qui. Se una chiamata risponde `401` la pagina torna al login. La pagina è un file statico in `api/arcade/src/main/resources/static/` (decisione `docs/decisioni/2026-11-06-tecnologia-delle-pagine-web.md`).
- **Novità del 21/11.** Il cruscotto sta nell'applicazione dell'API: per aprirlo dall'indirizzo https dell'API vera su uno schermo, l'API va ripubblicata dopo il merge (Andrea Comin, 27/11). In prova locale serve `ARCADE_COOKIE_SICURO=false` (un cookie «solo HTTPS» su `http` non viene rimandato: `api/arcade/LEGGIMI.md`). Legge `GET /api/presenze`, che arriva con M7 - T4 (23/11): fino ad allora non c'è niente da leggere.

## Input

| Cosa | Dove |
|---|---|
| Dati | `GET /api/presenze` (M7 - T4) |
| Accessi | `docs/lavoro-svolto/M7/login-ruoli-accessi.md` (M7 - T3) |
| Grafica di partenza | `SAL 1/keystone-arcade-milano.html`, sezione «Una giornata in fiera» |
| Capienze e soglie | `docs/decisioni/*presenze-permanenza-capienze.md` (M2 - T5) |

## Cosa produrre

- La pagina del cruscotto nell'applicazione `api/arcade/`.
- `docs/lavoro-svolto/M7/cruscotto-staff.md`: cosa mostra, aggiornamento, come si prova sul giorno 20/12/2025 già caricato, immagini.

## Passi

1. Crea il ramo `m7-t6-cruscotto-staff` da `origin/main` e spingilo.
2. Pagina con: presenze per padiglione (numero grande), percentuale sulla capienza con colore a soglie, picco del giorno con l'ora, totale, ora dei dati.
3. Aggiornamento automatico ogni pochi secondi. Un selettore del giorno e uno dell'origine dei dati (reali o simulati, predefinito reali) servono alle prove.
4. Deve entrare in una sola schermata a 1920×1080, senza scorrere, leggibile da lontano, con contrasto adeguato.
5. Accesso solo per staff e amministratore.
6. Provalo sul giorno 20/12/2025, già caricato da M2 - T7 (selettore del giorno): la curva della giornata sale e il picco a 4 ore cade verso le 13:30. Il simulatore (M7 - T5) arriva il 30/11, dopo questa task: la prova con le letture che arrivano in diretta è in M8 - T7.
7. Scrivi `docs/lavoro-svolto/M7/cruscotto-staff.md` con le immagini. Commit, push e pull request.

## Fatto quando

- Sul giorno 20/12/2025 la curva delle presenze sale e il picco a 4 ore è circa 19.200 verso le 13:30.
- La pagina entra in 1920×1080 senza scorrimento.
- Un espositore che apre il cruscotto riceve 403.
- Le capienze provvisorie portano la dicitura «provvisoria».
- Il file `docs/lavoro-svolto/M7/cruscotto-staff.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t6-cruscotto-staff` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri il cruscotto a 1920×1080 sul giorno 20/12/2025 e guarda i numeri; poi prova con l'utente espositore.

## Cosa NON fare

- Non presentare come vere le capienze provvisorie.
- Non mostrare dati di singole persone.
- Non rendere visibile il cruscotto agli espositori.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t6-cruscotto-staff`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Lo staff vede su uno schermo le persone presenti in ogni padiglione, il picco e le soglie`
- **Pull request:** titolo `M7 - T6 Cruscotto staff`. Nel testo scrivi come hai provato sul giorno caricato e cosa è provvisorio.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T6** …` e aggiungi in fondo alla riga `· fatto il 26/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
