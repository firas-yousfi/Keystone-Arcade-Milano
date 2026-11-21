# M3 - T6 · API finta in HTTPS

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | venerdì 6/11 |
| **Ramo** | `m3-t6-api-finta-in-https` |
| **Dipende da** | M3 - T1, M3 - T4, M3 - T5 |
| **Sblocca** | M3 - T7 |

## Obiettivo

Mettere online un'API finta che risponde con dati d'esempio generati dalla specifica, nell'indirizzo HTTPS scelto in M3 - T1, così il connector si può provare senza aspettare l'API vera.

## Contesto

- Il connector si testa contro un'API finta che nasce dalla specifica (decisioni §5, «aiuti gratuiti»): così Andrea Comin non aspetta il codice vero (M3 - T8).
- Prism (Stoplight) fa il mock server da specifiche OpenAPI 2.0 e 3.x: `prism mock -d <specifica>` genera risposte dinamiche dagli schemi; `-p` sceglie la porta, `-h` l'indirizzo (documentazione di Prism, verificata il 30/10).
- L'API finta serve solo per sviluppo: non contiene dati veri.
- Dove si ospita è deciso in M3 - T1. Se serve installare qualcosa sul computer, chiedi a Firas.
- Scelto il 2/11 in M3 - T1: Azure App Service (Linux, livello gratuito F1) all'indirizzo `https://<nome>-finta.azurewebsites.net`; `<nome>` si sceglie alla creazione e si scrive nel `LEGGIMI.md`. **L'abbonamento Azure è quello di Albert Buche Spinu (Azure for Students), con un gruppo di risorse per ARCADE su cui tu hai il ruolo Collaboratore** (decisione del 5/11, `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md`): Albert crea il gruppo, il piano App Service e il server PostgreSQL e ti invita come ospite; tu accetti l'invito e pubblichi. Prima del passo 4 controlla di poterci pubblicare; se l'invito non funziona o non ci riesci, avvisa Firas e non cercare un altro posto da solo (il piano B è Render più Neon).
- **Novità del 6/11 per Vincenzo (contratto API v1 congelato in M3 - T5).** La specifica è ora la versione **1.0.0**, con le correzioni delle risposte del cliente (`docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`, sezione 2). L'API finta deve rispondere secondo questa: ci sono nel listino `validita_preventivo_giorni`, `soglia_sconto_senza_approvazione` e `aliquota_iva`; nella risposta di `creaPreventivo` `valido_fino_al`, `iva_eur` e `totale_con_iva_eur`; alla firma di un preventivo scaduto l'errore `409` «Preventivo scaduto»; in `registraEsitoApprovazione` il commento obbligatorio sempre (senza commento, `422`). Usa la 1.0.0, non la bozza del 4/11, e controlla che le risposte d'esempio abbiano i campi nuovi. Quando Andrea Comin ti avvisa (M3 - T7) che il connector è pronto sul contratto v1, non devi cambiare niente se l'API finta già risponde così.
- **Novità del 6/11 per Vincenzo (contratto API 1.1.0).** La specifica è passata alla versione **1.1.0** (`docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`): dove la nota sopra dice 1.0.0, vale la 1.1.0. Cambia una cosa sola: nel listino le tre maggiorazioni (`MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`) hanno il campo facoltativo `percentuale` (0.10, 0.15, 0.25) e non hanno `prezzo_unitario_eur`. L'API finta lo genera dalla specifica come gli altri campi.
- **Novità del 10/11 per Vincenzo (API di M3 - T9, `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`).** L'API vera risponde a `registraEsitoApprovazione` così: `approvato` → il contratto con `stato` `da firmare`; `rifiutato` → il contratto con `stato` `annullato` (nella specifica non esiste `bozza`: se l'API finta la restituisse uscirebbe dal contratto). Commento mancante `422`; preventivo non in approvazione `409`. Per le altre risposte vale la specifica 1.1.0, che l'API vera controlla in ogni test.

- **Novità del 21/11 (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** La task l'ha fatta Firas il 16/11 (era di Vincenzo): la casella è spuntata con questa nota. La «Novità del 10/11» (l'esito `rifiutato` che restituisce `annullato`) con l'API finta non si può rispettare: è Prism in modalità dinamica, lo `stato` esce a caso fra quelli ammessi e non c'è nessuna logica. Quella regola si prova sull'API vera (`docs/lavoro-svolto/M3/connettore-prove.md`). Con la 1.2.0 la specifica dichiara `X-Utente-Email` come parametro obbligatorio di ogni operazione: senza l'email la finta risponde `422` (senza la chiave resta `401`); `prova.mjs` ha 27 controlli e dodici difetti. La finta pubblicata su Azure è ancora quella della 1.1.0 finché non si ripubblica: non serve, il connector parla con l'API vera.

## Input

| Cosa | Dove |
|---|---|
| Specifica | `api/specifica/arcade-openapi-2.0.json` (versione 1.0.0, congelata in M3 - T5 il 6/11) |
| Dove ospitarla | `docs/decisioni/*hosting-dell-api-e-del-database.md` (M3 - T1) e `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md` (chi ha l'abbonamento) |
| Documentazione | pagine ufficiali di Prism (`mock`, modalità dinamica) |

## Cosa produrre

- `api/finta/`: `package.json` con Prism come dipendenza **del progetto**, uno script di avvio e `LEGGIMI.md` (come si avvia, dove gira, l'indirizzo).
- L'API finta raggiungibile all'indirizzo HTTPS scelto.
- `docs/lavoro-svolto/M3/api-finta-in-https.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t6-api-finta-in-https` da `origin/main` e spingilo.
2. Crea `api/finta/` e installa Prism **solo lì dentro** (`npm install --save-dev @stoplight/prism-cli`, mai `-g`). Controlla il nome del pacchetto e la versione sulla documentazione ufficiale.
3. Scrivi lo script di avvio che usa la specifica e la modalità dinamica.
4. Pubblicala nel posto scelto in M3 - T1, in HTTPS.
5. Prova ogni operazione con una chiamata (curl o browser) e controlla che la risposta abbia i campi della specifica.
6. Scrivi `docs/lavoro-svolto/M3/api-finta-in-https.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Scrivi l'indirizzo nel `LEGGIMI.md` e avvisa Andrea Comin. Commit, push e pull request.

## Fatto quando

- Un indirizzo HTTPS raggiungibile da fuori risponde a tutte le dodici operazioni.
- Le risposte hanno i campi della specifica; i dati sono finti.
- Prism è installato solo in `api/finta/`: `git status` non mostra `node_modules/` (ignorato).
- Andrea Comin ha provato a chiamarla dal proprio computer.
- Il file `docs/lavoro-svolto/M3/api-finta-in-https.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
curl -s -o /dev/null -w '%{http_code}\n' https://<indirizzo-scelto>/api/listino   # 200
curl -s https://<indirizzo-scelto>/api/io | head -c 300   # JSON coerente con la specifica
```

## Cosa NON fare

- Non mettere dati veri nell'API finta.
- Non installare Prism sul computer: solo in `api/finta/`.
- Non cambiare la specifica per far funzionare il mock.
- Non lasciare l'API finta online dopo la fine dello sviluppo senza dirlo.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t6-api-finta-in-https`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `C'è un'API finta in HTTPS che risponde come il contratto, per provare il connector`
- **Pull request:** titolo `M3 - T6 API finta in HTTPS`. Nel testo scrivi l'indirizzo scelto, come l'hai pubblicata e cosa hai provato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T6** …` e aggiungi in fondo alla riga `· fatto il 6/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
