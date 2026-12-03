# M9 - T15 · Pagina d'ingresso dell'API

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | domenica 6/12 |
| **Ramo** | `m9-t15-pagina-d-ingresso-dell-api` |
| **Dipende da** | M7 - T9 |
| **Sblocca** | M9 - T2, M9 - T10, M9 - T4 |

## Obiettivo

Chi apre l'indirizzo base dell'API oggi legge «Risorsa non trovata.». Deve trovare una pagina semplice con i link alle pagine che ci sono: accesso, Gestione, portale degli espositori e cruscotto dello staff.

## Contesto

- La task nasce da un messaggio di Vincenzo a Firas del 3/12: l'indirizzo base risponde «Risorsa non trovata», e una `index.html` minima con i link costa circa mezz'ora. Firas ha detto che la fa lui. Le ore sono una ASSUNZIONE dell'assistente AI (1 h perché lo script che allinea GitHub legge solo ore intere): Firas le conferma.
- Il comportamento di oggi è scritto in `api/arcade/LEGGIMI.md`: «Si entra da `/accedi.html`: `/` da sola risponde "Risorsa non trovata."». Il testo del 404 sta in `GestoreErrori.java`; `/api/…` deve continuare a rispondere con quel JSON.
- La sicurezza lascia già passare senza accesso `GET /` e `GET /*.html` (`ConfigurazioneSicurezza.java`, intorno alla riga 104): la pagina d'ingresso non cambia l'accesso a niente. I link sono solo link: ogni pagina chiede l'accesso come prima.
- Le pagine che ci sono sono in `api/arcade/src/main/resources/static/`: `accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html` e `scansione.html` (si apre con `?stand=P1-A12` e senza accesso: nella pagina d'ingresso si può solo spiegare, non fare il link).
- **Azure.** La demo del 4/12 gira sull'API già pubblicata: non si ripubblica prima del SAL. Dopo il SAL, ripubblicare l'API su Azure si fa **solo col sì di Firas**, in un momento deciso con lui. Se parte anche M9 - T10 (che tocca `js/scansione.js`), si ripubblica una volta sola.
- Niente librerie nuove: si usano `css/arcade.css` e il modo di scrivere le altre pagine. Nessun indirizzo email, nessun dato personale, nessuna chiave nella pagina.

## Input

| Cosa | Dove |
|---|---|
| Pagine esistenti e loro stile | `api/arcade/src/main/resources/static/accedi.html` e `css/arcade.css` |
| Cosa lascia passare la sicurezza | `api/arcade/src/main/java/it/keystone/arcade/accesso/ConfigurazioneSicurezza.java` |
| Elenco delle pagine e comportamento di `/` | `api/arcade/LEGGIMI.md` (sezione sulle pagine) |
| Come si provano i test dell'API | `api/arcade/LEGGIMI.md` (Java non è installato sul computer di tutti: i comandi con Docker sono lì) |

## Cosa produrre

- `api/arcade/src/main/resources/static/index.html`: titolo «ARCADE Milano», una riga che dice cos'è, e i link a `accedi.html`, `gestione.html`, `portale.html` e `cruscotto.html`, ognuno con una riga su chi lo usa (ufficio vendite, espositori, staff). Link relativi, mai indirizzi interi.
- La riga di `api/arcade/LEGGIMI.md` sull'indirizzo base, corretta: `/` mostra la pagina d'ingresso, `/api/…` sconosciuto risponde ancora 404 in JSON.
- Un test in `AccessoTest.java`: `GET /` risponde 200 e contiene i quattro link; `GET /api/non-esiste` risponde ancora 404 con «Risorsa non trovata.».
- `docs/lavoro-svolto/M9/pagina-di-ingresso.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto (anche: quando si ripubblica l'API).

## Passi

1. Crea il ramo `m9-t15-pagina-d-ingresso-dell-api` da `origin/main` e spingilo.
2. Scrivi `index.html` con lo stesso stile di `accedi.html`.
3. Correggi la riga di `LEGGIMI.md` e aggiungi il test.
4. Avvia l'API in locale come dice il `LEGGIMI.md`, apri `/` e clicca ogni link: ognuno porta alla sua pagina. Apri anche `/api/non-esiste`: 404 in JSON, come prima.
5. Lancia i test dell'API (comando nel `LEGGIMI.md`): passano tutti, compreso il nuovo.
6. Scrivi `docs/lavoro-svolto/M9/pagina-di-ingresso.md`. Commit, push e pull request.
7. Scrivi a Firas: la pagina è unita; **ripubblicare l'API su Azure lo decide lui** (prima dell'esportazione di M9 - T2 (domenica 6/12), se vuole che il pacchetto la contenga).

## Fatto quando

- Su un'API avviata in locale `/` mostra la pagina e i quattro link portano alle pagine giuste.
- `/api/non-esiste` risponde ancora 404 con «Risorsa non trovata.».
- I test dell'API passano.
- Nella pagina non ci sono email, dati personali, chiavi o indirizzi interni.
- Firas sa che la pagina c'è e ha deciso quando ripubblicare l'API (scritto in `pagina-di-ingresso.md`).
- Il file `docs/lavoro-svolto/M9/pagina-di-ingresso.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t15-pagina-d-ingresso-dell-api` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri `/` da un browser in una finestra privata, senza essere entrato: vedi la pagina; clicca «Accedi» e arrivi all'accesso.

## Cosa NON fare

- Non ripubblicare l'API su Azure e non toccare il database senza il sì di Firas; non farlo prima del SAL del 4/12.
- Non cambiare l'accesso: la pagina d'ingresso non mostra dati e non apre pagine che chiedono l'accesso.
- Non mettere nella pagina password, chiavi, indirizzi email o l'indirizzo di Azure.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t15-pagina-d-ingresso-dell-api`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'indirizzo base dell'API mostra una pagina con i link ad accedi, Gestione, portale e cruscotto invece di «Risorsa non trovata»`
- **Pull request:** titolo `M9 - T15 Pagina d'ingresso dell'API`. Nel testo scrivi come hai provato i link e cosa hai detto a Firas sulla ripubblicazione.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T15** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
