# M7 - T3 · API: login, ruoli, accessi

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | martedì 17/11 |
| **Ramo** | `m7-t3-api-login-ruoli-accessi` |
| **Dipende da** | M1 - T3, M2 - T3, M3 - T8, M7 - T1 |
| **Sblocca** | M7 - T6, M7 - T7, M7 - T8, M7 - T10, M8 - T5, M8 - T11 |

## Obiettivo

Scrivere nell'API il login di staff ed espositori, i ruoli e il controllo degli accessi, compresa la chiave del connector. Scegliere come si costruiscono le pagine web.

## Contesto

- La scelta di come ci si autentica è in M7 - T1: **A**, login con utenti e ruoli in tabella per staff ed espositori, chiave condivisa più email per il connector (`docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`; le conseguenze per l'API sono nella sezione 7). I ruoli sono in una tabella utenti in PostgreSQL (`accesso.utente`): amministratore e utente commerciale (usati dal connector con chiave più email), staff ed espositore (web).
- Un espositore è legato al suo `id_espositore` e vede solo il suo stand (la regola è nel database, M2 - T14, e nell'API). Lo staff ha un ruolo operativo comune: affluenza e classifica (analisi §5.5).
- Le pagine web (cruscotto, portale, pagina di scansione) stanno nella stessa applicazione Spring Boot dell'API (`api/arcade/`) e sono in italiano (decisioni §2, applicazioni). Come si costruiscono le pagine (generate dal server o pagine statiche con JavaScript che chiamano l'API) lo sceglie Firas in M7 - T3 e vale per T6, T9 e T10.
- Il contratto API è congelato alla versione 1.0.0 (M3 - T5): i percorsi di login delle pagine web non fanno parte delle dodici operazioni del connector, ma vanno documentati nel `LEGGIMI.md` dell'API.

## Input

| Cosa | Dove |
|---|---|
| Decisione | `docs/decisioni/*autenticazione-staff-ed-espositori.md` (M7 - T1) |
| Regole | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) |
| API | `api/arcade/` (M3 - T8) |
| Schema | tabella `accesso.utente` (schema v1) |

## Cosa produrre

- Nel progetto `api/arcade/`: login, sessione, ruoli e controlli di accesso.
- `docs/decisioni/<data>-tecnologia-delle-pagine-web.md`: come si costruiscono le pagine e perché.
- `docs/lavoro-svolto/M7/login-ruoli-accessi.md`: percorsi di login, ruoli, cosa vede ogni ruolo, come si crea un utente di prova.
- Test automatici degli accessi.

## Passi

1. Crea il ramo `m7-t3-api-login-ruoli-accessi` da `origin/main` e spingilo.
2. Implementa la scelta di M7 - T1. Per le password usa quanto indica la documentazione ufficiale di Spring Security della versione usata (hash, non testo in chiaro).
3. Aggiungi i ruoli e i controlli: un espositore che chiede dati di uno stand non suo riceve 403.
4. Tieni la chiave del connector (header `X-Api-Key` più `X-Utente-Email`) come in M3 - T8 e falla convivere con il login web.
5. Scegli come si costruiscono le pagine web e scrivilo nella decisione.
6. Crea due espositori e uno staff d'esempio per le prove, senza dati personali veri.
7. Scrivi i test: login giusto, password sbagliata, nessuna sessione, ruolo non ammesso, espositore A su stand di B. Rimetti il difetto: togli un controllo e verifica che il test fallisca.
8. Scrivi `docs/lavoro-svolto/M7/login-ruoli-accessi.md`. Commit, push e pull request.

## Fatto quando

- `./mvnw test` passa.
- Password sbagliata: errore; nessuna sessione: 401; ruolo non ammesso: 403.
- L'espositore A che chiede lo stand di B riceve 403.
- La chiave del connector continua a funzionare per le dodici operazioni.
- Nessuna password o chiave nel repository; le password nel database sono hash.
- Il file `docs/lavoro-svolto/M7/login-ruoli-accessi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
```

## Cosa NON fare

- Non salvare password in chiaro.
- Non mettere chiavi o password nel repository.
- Non usare dati personali veri negli utenti di prova.
- Non cambiare le dodici operazioni del connector.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t3-api-login-ruoli-accessi`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Staff ed espositori entrano dal web con un login e ognuno vede solo quello che il suo ruolo permette`
- **Pull request:** titolo `M7 - T3 API: login, ruoli, accessi`. Nel testo scrivi la scelta per le pagine web, come hai provato gli accessi e i test.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T3** …` e aggiungi in fondo alla riga `· fatto il 17/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
