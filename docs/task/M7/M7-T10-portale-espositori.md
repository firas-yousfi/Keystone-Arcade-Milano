# M7 - T10 · Portale espositori

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 8 |
| **Entro** | mercoledì 25/11 |
| **Ramo** | `m7-t10-portale-espositori` |
| **Dipende da** | M1 - T3, M7 - T3, M7 - T7 |
| **Sblocca** | M8 - T4, M8 - T5, M8 - T7, M8 - T8 |

## Obiettivo

Costruire il portale degli espositori: login, visite per ora del proprio stand, riepilogo. Nessun dato dei concorrenti.

## Contesto

- Gli espositori «vedono le visite al proprio stand su una pagina semplice» (brief p. 7) e vogliono sapere quanta gente è passata dal loro stand (brief p. 5). Senza quel numero è più difficile convincerli a rinnovare.
- Requisito: gli espositori non vedono i dati dei concorrenti (commessa p. 2). Del confronto con gli altri non vedono nulla: la classifica (proposta P3, M7 - T12) non è stata approvata dal cliente il 5/11.
- Le visite 2025 sono conteggi orari. Gli stand venduti senza dati (26 su 110) mostrano «nessun dato», mai zero.
- Le pagine web (cruscotto, portale, pagina di scansione) stanno nella stessa applicazione Spring Boot dell'API (`api/arcade/`) e sono in italiano (decisioni §2, applicazioni). Come si costruiscono le pagine (generate dal server o pagine statiche con JavaScript che chiamano l'API) lo sceglie Firas in M7 - T3 e vale per T6, T9 e T10.
- Esempio per le prove (dati 2025): `P1-A12` (48 m², penisola): 1.005 visite (268 il 19/12, 412 il 20/12, 325 il 21/12), ora di punta sabato 20/12 alle 12:00 con 90 visite. Il mockup ha una vista d'esempio (sezione «Le schermate», «Portale espositore»).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** La classifica non si realizza: gli espositori vedono solo le visite del proprio stand, per ora, e il riepilogo. Il portale è l'unico posto dove vedono i loro dati: non accedono ai report Power BI.
- **Novità del 6/11, da M7 - T3 (il login è pronto).** Il flusso della pagina: `GET /web/sessione` (con `401` mostra il login e il server scrive il cookie `XSRF-TOKEN`) → `POST /web/login` (modulo con `email` e `password`, intestazione `X-XSRF-TOKEN` presa dal cookie) → se `deve_cambiare_password` è vero, prima di tutto `POST /web/password` (JSON con `password_attuale` e `password_nuova`) → `GET /api/espositori/me/visite`. Una risposta `401` riporta al login; ogni richiesta che cambia qualcosa porta `X-XSRF-TOKEN`. Tutti i percorsi, i messaggi e i limiti sono in `api/arcade/LEGGIMI.md`, «Il login web». Gli utenti di prova: `bash api/arcade/crea-utente.sh espositore@esempio.test "Espositore di prova" espositore ESP001`. Per «A non vede B» usa le due sessioni di `ProvaBase` (`accedi(ESPOSITORE)` e `accedi(ESPOSITORE_B)`).
- **Novità del 21/11.** Come in M7 - T6: il portale sta nell'applicazione dell'API, quindi per vederlo dall'indirizzo https dell'API vera serve la ripubblicazione dopo il merge (Andrea Comin, 27/11); in prova locale `ARCADE_COOKIE_SICURO=false`. Gli utenti `demo.*` di M8 - T11 sono sul database di Azure dal 23/11 (Alessio, `docs/lavoro-svolto/M8/dati-di-prova.md`). L'utente dell'espositore di `P1-A12`, che serve a M8 - T8 (passo 2), non c'è: lo crea Alessio entro il 27/11 (nota del 23/11 in M8 - T8); in locale si fa con `bash api/arcade/crea-utente.sh <email> "<nome>" espositore <id_espositore>`.

## Input

| Cosa | Dove |
|---|---|
| Dati | `GET /api/espositori/me/visite` (M7 - T7) |
| Accessi | `docs/lavoro-svolto/M7/login-ruoli-accessi.md` (M7 - T3) |
| Regole | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) |
| Grafica di partenza | `SAL 1/keystone-arcade-milano.html`, sezione «Le schermate», «Portale espositore» |

## Cosa produrre

- Le pagine del portale nell'applicazione `api/arcade/`: login, visite per ora e giorno del proprio stand, riepilogo.
- `docs/lavoro-svolto/M7/portale-espositori.md`: cosa vede l'espositore, cosa non vede, immagini.

## Passi

1. Crea il ramo `m7-t10-portale-espositori` da `origin/main` e spingilo.
2. Pagina di login (come deciso in M7 - T1) e pagina principale con il nome dello stand, metri quadri e posizione.
3. Grafico delle visite per ora, con un selettore del giorno, e il riepilogo: totale, giorno di punta, ora di punta.
4. Per gli stand senza dati mostra «nessun dato».
5. Controlla che nessuna chiamata della pagina possa chiedere un altro stand.
6. Prova con due espositori: A non vede niente di B nemmeno cambiando l'indirizzo nel browser.
7. Scrivi `docs/lavoro-svolto/M7/portale-espositori.md` con le immagini. Commit, push e pull request.

## Fatto quando

- L'utente di `P1-A12` vede 268, 412 e 325 visite nei tre giorni, totale 1.005, ora di punta sabato alle 12:00.
- L'utente di uno stand senza dati vede «nessun dato».
- L'espositore A, cambiando l'indirizzo nel browser, non vede lo stand di B (403 o niente).
- Nessun numero degli altri stand compare in nessuna pagina.
- Il file `docs/lavoro-svolto/M7/portale-espositori.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t10-portale-espositori` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** entra come espositore di `P1-A12` e confronta i numeri; poi, da quella sessione, prova ad aprire a mano l'indirizzo di un altro stand.

## Cosa NON fare

- Non mostrare conteggi di altri stand, nemmeno aggregati.
- Non mostrare zero dove manca il dato.
- Non usare dati personali veri negli utenti di prova.

## Dati

Pulito. Mostra visite pulite. Anomalie da rispettare (analisi §9.3): riga da 912 scansioni in quarantena; 26 stand senza dati

## Consegna

- **Ramo:** `m7-t10-portale-espositori`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Ogni espositore vede le visite del suo stand per ora e il riepilogo, e niente degli altri`
- **Pull request:** titolo `M7 - T10 Portale espositori`. Nel testo scrivi come hai provato l'isolamento e i valori di `P1-A12`.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T10** …` e aggiungi in fondo alla riga `· fatto il 25/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
