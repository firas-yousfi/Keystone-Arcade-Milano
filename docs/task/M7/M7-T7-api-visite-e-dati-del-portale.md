# M7 - T7 · API visite e dati del portale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 5 |
| **Entro** | martedì 24/11 |
| **Ramo** | `m7-t7-api-visite-e-dati-del-portale` |
| **Dipende da** | M2 - T12, M2 - T14, M7 - T2, M7 - T3 |
| **Sblocca** | M7 - T9, M7 - T10, M7 - T12, M7 - T5 |

## Obiettivo

Scrivere `POST /api/visite` (la visita a uno stand) e `GET /api/espositori/me/visite` (le visite del proprio stand per il portale).

## Contesto

- Allo stand si registrano solo visite anonime; l'espositore ricava i passaggi dalle scansioni (analisi §4.1 n. 12, 13). `POST /api/visite` è lo stesso nelle due varianti della pagina di scansione (decisione di M7 - T2).
- **Passaporto (aggiornamento del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** `POST /api/visite` riceve il codice dello stand, il codice del biglietto, il codice del giorno (solo se si costruisce M7 - T11) e `scansionato_da` (`visitatore` o `stand`), più `origine` (`reale` o `simulatore`, predefinita `reale`). Risponde «registrata», «già timbrata» o «rifiutata» con il motivo. Una riga per scansione, con vincolo unico su biglietto, stand e giorno quando il codice del biglietto c'è (le scansioni del simulatore sono anonime); le scansioni rifiutate vanno in quarantena con il motivo. Il biglietto deve esistere ed essere entrato ai tornelli quel giorno. Nessun dato nuovo sui minori.
- La visita allo stand conta i biglietti distinti per stand e giorno. Il tasso di adesione (biglietti con almeno un timbro diviso biglietti entrati) è un nuovo indicatore: va esposto accanto al conteggio.
- L'ora della visita è quella del **server**, non quella del telefono (analisi §4.2, P1).
- Un espositore vede solo il suo stand (M2 - T14): `GET /api/espositori/me/visite` usa l'espositore del login, mai un parametro.
- Le visite 2025 sono conteggi orari; dal 2026 una riga per scansione: la risposta deve poter mostrare per ora in tutti e due i casi.
- Esempio per le prove (dati 2025, senza la riga da 912 scansioni): stand `P1-A12` ha 1.005 visite: 268 il 19/12, 412 il 20/12 e 325 il 21/12; l'ora di punta è sabato 20/12 alle 12:00 con 90 visite.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Variante del personale (il passaporto non è approvato): `POST /api/visite` riceve il codice dello stand e il codice del biglietto che il personale scansiona, con `scansionato_da = stand` e l'ora del server; nessun codice del giorno e nessun timbro. Le visite si contano per tutti i biglietti, accrediti stampa compresi. La biglietteria 2026 arriva a file a fine giornata: un biglietto venduto lo stesso giorno può non esserci ancora nel database, e in quel caso la visita si accetta e si segna «da verificare». Il tasso di adesione al passaporto non serve.
- **Novità del 6/11 per Alessio, da M7 - T3 (l'espositore è quello del login).** In `GET /api/espositori/me/visite` l'espositore viene dall'utente in sessione (`@AuthenticationPrincipal UtenteAutenticato utente`, poi `utente.idEspositore()`): mai da un parametro (CA-42). La regola di ruolo c'è già: `/api/espositori/me/**` solo `espositore`; staff, amministratore e commerciale ricevono `403`. Per «A non ottiene niente di B» ci sono già gli utenti di prova `ESPOSITORE` (ESP001) ed `ESPOSITORE_B` (ESP002) e `accedi(...)` in `ProvaBase` e `SessioneWeb` (`api/arcade/src/test`). `POST /api/visite` è senza login e non ha ancora la sua regola (oggi darebbe `401`): la aggiungi tu in `ConfigurazioneSicurezza`; la CSRF non si applica a chi non ha il cookie di sessione.

## Input

| Cosa | Dove |
|---|---|
| Contratto | `api/specifica/arcade-openapi-2.0.json` e `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Decisione | `docs/decisioni/*variante-pagina-di-scansione.md` (M7 - T2) |
| Accessi | `docs/lavoro-svolto/M7/login-ruoli-accessi.md` (M7 - T3) e `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md` (M2 - T14) |
| Visite | `pulito.visita_stand` (M2 - T12) |

## Cosa produrre

- Nel progetto `api/arcade/`: le due operazioni, conformi al contratto.
- Test automatici.
- `docs/lavoro-svolto/M7/api-visite-e-portale.md`: corpo e risposte, esempio con `P1-A12`.

## Passi

1. Crea il ramo `m7-t7-api-visite-e-dati-del-portale` da `origin/main` e spingilo.
2. `POST /api/visite`: registra una visita a uno stand con l'ora del server. Nessun dato personale. Risposta chiara per stand sconosciuto (404).
3. `GET /api/espositori/me/visite`: visite per ora e per giorno e totale del proprio stand.
4. Con i dati 2025, `P1-A12` deve restituire 268, 412 e 325 e l'ora di punta sabato alle 12:00.
5. Prova con due espositori: A non ottiene niente di B (403 o zero righe).
6. Rimetti il difetto: togli il filtro per espositore e controlla che il test fallisca.
7. Scrivi `docs/lavoro-svolto/M7/api-visite-e-portale.md`. Commit, push e pull request.

## Fatto quando

- `P1-A12` nel 2025: 1.005 visite (268, 412, 325), ora di punta sabato 20/12 alle 12:00 con 90.
- Un'altra visita registrata oggi ha l'ora del server.
- L'espositore A non vede lo stand di B.
- `./mvnw test` passa.
- Il file `docs/lavoro-svolto/M7/api-visite-e-portale.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
```

## Cosa NON fare

- Non usare l'ora del telefono.
- Non salvare dati personali con la visita.
- Non permettere a un espositore di scegliere lo stand da chiedere.
- Non cambiare il contratto.

## Dati

Pulito. Legge le visite pulite. Anomalie da rispettare (analisi §9.3): riga da 912 scansioni in quarantena; stand senza dati = «nessun dato»

## Consegna

- **Ramo:** `m7-t7-api-visite-e-dati-del-portale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le visite agli stand si registrano con l'ora del server e ogni espositore legge solo le sue`
- **Pull request:** titolo `M7 - T7 API visite e dati del portale`. Nel testo scrivi i valori di `P1-A12`, come hai provato l'isolamento e i test.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T7** …` e aggiungi in fondo alla riga `· fatto il 24/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
