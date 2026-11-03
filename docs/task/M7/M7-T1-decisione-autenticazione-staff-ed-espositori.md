# M7 - T1 · Decisione: autenticazione di staff ed espositori

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 6/11 |
| **Ramo** | `m7-t1-decisione-autenticazione-staff-ed-espositori` |
| **Dipende da** | M1 - T3, M1 - T5 |
| **Sblocca** | M7 - T3 |

## Obiettivo

Scegliere come si autenticano lo staff e gli espositori sul web: login e ruoli in tabella, oppure una chiave condivisa più l'email. Si decide prima di congelare il contratto API.

## Contesto

- Domanda interna I8 (analisi §11.3): «Autenticazione degli utenti esterni (espositori e staff): 'login e ruoli' o chiave condivisa più email?». Il contratto API si congela al SAL 1 (6/11): la scelta va fatta prima.
- Gli utenti esterni non hanno un account del cliente (decisioni §2, applicazioni): staff ed espositori entrano dal web. Il connector della Power Platform usa invece una chiave condivisa più l'email dell'utente, e il ruolo lo decide l'API (decisioni §5).
- Requisiti che la scelta deve rispettare: l'espositore vede solo il suo stand (commessa p. 2) e il ruolo sta in una tabella utenti in PostgreSQL (analisi §4.1 n. 9; matrice di M1 - T3).
- Una chiave condivisa è meno sicura delle chiavi personali: se la si sceglie per qualcuno, va scritta come limite noto nel README (decisioni §5).

## Input

| Cosa | Dove |
|---|---|
| Ruoli e accessi | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3); `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.5 |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Idee della strada A | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §5 |

## Cosa produrre

- `docs/decisioni/<data>-autenticazione-staff-ed-espositori.md`: opzioni con pro e contro, raccomandazione, «Scelta: …», conseguenze su API (M7 - T3), cruscotto (M7 - T6) e portale (M7 - T10).
- `docs/lavoro-svolto/M7/decisione-autenticazione-staff-ed-espositori.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m7-t1-decisione-autenticazione-staff-ed-espositori` da `origin/main` e spingilo.
2. Scrivi almeno due opzioni: (A) login con utenti e ruoli in tabella (password con hash, sessione) per staff ed espositori; (B) chiave condivisa più email, anche per il web. Per ciascuna: sicurezza, lavoro in ore, cosa vede un espositore, come si crea un utente, come si recupera una password.
3. Per (A) leggi la documentazione ufficiale di Spring Security della versione usata e scrivi cosa si usa per le password e le sessioni.
4. Scrivi la raccomandazione (la proposta di partenza è A per il web e la chiave per il connector).
5. Scrivi `docs/lavoro-svolto/M7/decisione-autenticazione-staff-ed-espositori.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
6. Scrivi la «Scelta: …» con la data. Commit, push e pull request.

## Fatto quando

- Il documento ha due opzioni con pro, contro e ore, e una raccomandazione.
- La riga «Scelta:» è compilata con la data.
- È scritto cosa cambia per API, cruscotto e portale.
- Il file `docs/lavoro-svolto/M7/decisione-autenticazione-staff-ed-espositori.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*autenticazione-staff-ed-espositori.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non salvare password in chiaro.
- Non scegliere una chiave condivisa per gli espositori senza scriverne il limite.
- Non scrivere codice in questa task.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t1-decisione-autenticazione-staff-ed-espositori`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È scelto come entrano sul web lo staff e gli espositori`
- **Pull request:** titolo `M7 - T1 Decisione: autenticazione di staff ed espositori`. Nel testo scrivi le opzioni e la scelta, con le conseguenze sulle altre task.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T1** …` e aggiungi in fondo alla riga `· fatto il 6/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
