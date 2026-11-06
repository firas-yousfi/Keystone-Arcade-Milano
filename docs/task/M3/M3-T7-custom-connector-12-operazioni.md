# M3 - T7 · Custom connector (12 operazioni)

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m3-t7-custom-connector-12-operazioni` |
| **Dipende da** | M3 - T3, M3 - T4, M3 - T5, M3 - T6 |
| **Sblocca** | M3 - T10, M3 - T11, M4 - T2, M4 - T6, M5 - T4 |

## Obiettivo

Creare il custom connector con le dodici operazioni, collegato all'API finta, provando ogni operazione. È il ponte fra Power Apps, Power Automate e l'API.

## Contesto

- **Novità del 2/11 per Andrea Comin.** Il connector ha 12 operazioni e non 9: Firas le ha confermate dopo M1 - T5 (`docs/decisioni/2026-11-02-connector-a-12-operazioni.md`). Le tre in più sono `elencoEspositori`, `elencoContratti` e `registraEsitoApprovazione`, descritte in `docs/lavoro-svolto/M1/operazioni-api.md`. Le prove sono dodici; titolo e ramo dicono «12 operazioni». Contro l'API finta le provi tutte; sull'API vera (M3 - T10) ci sono le nove commerciali e le tre di M7 (anomalie e presenze) arrivano dopo il 23/11.
- Il custom connector accetta solo OpenAPI 2.0 e il file deve pesare meno di 1 MB (documentazione Microsoft, «define OpenAPI definition»; analisi §5.3). springdoc genera OpenAPI 3.1 per impostazione predefinita (si può scegliere 3.0, non 2.0).
- Strada A: Power Apps e Power Automate → custom connector → API (analisi §5.3). Il connector e le connessioni vivono nell'ambiente Developer comune (M3 - T3). Dopo un import in un altro ambiente la connessione va rifatta.
- Il connector è premium: serve una licenza Power Apps o Power Automate; il Developer Plan la include per sviluppo e test (analisi §5.4).
- `paconn` (carica i file del connector da riga di comando) e `pac` non sono verificati e vanno installati solo con il sì di Firas: l'importazione dall'interfaccia (Dati → Connettori personalizzati → importa da file OpenAPI) non richiede installazioni.
- Autenticazione: chiave condivisa nell'header `X-Api-Key` più l'email dell'utente in `X-Utente-Email`; il ruolo lo decide l'API.
- **Novità del 6/11 per Andrea Comin (contratto API v1 congelato in M3 - T5).** La specifica `api/specifica/arcade-openapi-2.0.json` è la versione **1.0.0**, con le correzioni delle risposte del cliente (`docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`, sezione 2): importa questa, non la bozza del 4/11. I campi nuovi sono nel listino `validita_preventivo_giorni`, `soglia_sconto_senza_approvazione` e `aliquota_iva`; nella risposta di `creaPreventivo` `valido_fino_al`, `iva_eur` e `totale_con_iva_eur`; alla firma di un preventivo scaduto l'errore `409` «Preventivo scaduto»; in `registraEsitoApprovazione` il commento obbligatorio sempre (senza commento, `422`). **La prova di importazione la fai tu qui**, non in M3 - T5: scrivi l'esito, operazione per operazione, in `docs/lavoro-svolto/M3/connettore-prove.md` (per ogni campo nuovo: si importa e compare nella scheda «Test»). Se l'importazione si lamenta, avvisa Firas: il contratto è congelato e si cambia solo con il suo sì e aumentando la versione. **Quando l'importazione è riuscita avvisa Vincenzo** (API finta, M3 - T6) **e Andrea Asselle** (Power Apps, M4 - T2) che il connector è pronto sul contratto v1.
- **Novità del 6/11 per Andrea Comin (contratto API 1.1.0).** La specifica `api/specifica/arcade-openapi-2.0.json` è passata alla versione **1.1.0** (`docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`): **importa questa, non la 1.0.0**; dove la nota sopra dice 1.0.0 vale la 1.1.0. Cambia una cosa sola, un campo facoltativo: in `VoceListino` c'è `percentuale` (numero, frazione: 0.10 equivale al 10%), presente solo per le tre maggiorazioni, che non hanno `prezzo_unitario_eur`. Dodici operazioni, percorsi, `operationId` e header sono gli stessi. Nell'esito di `docs/lavoro-svolto/M3/connettore-prove.md` scrivi anche che `percentuale` si importa e compare nella scheda «Test» di `leggiListino`.

## Input

| Cosa | Dove |
|---|---|
| Specifica | `api/specifica/arcade-openapi-2.0.json` (versione 1.0.0, congelata in M3 - T5 il 6/11) |
| API finta | indirizzo in `api/finta/LEGGIMI.md` (M3 - T6) |
| Ambiente | `docs/lavoro-svolto/M3/ambiente-developer.md` (M3 - T3) |

## Cosa produrre

- Il connector nell'ambiente Developer, con le dodici operazioni.
- `power-platform/connettore/`: i file del connector esportati (definizione e proprietà) e un `LEGGIMI.md`.
- `docs/lavoro-svolto/M3/connettore-prove.md`: una riga per operazione con la chiamata provata, la risposta e l'esito.

## Passi

1. Crea il ramo `m3-t7-custom-connector-12-operazioni` da `origin/main` e spingilo.
2. Nell'ambiente Developer importa il file OpenAPI 2.0 come nuovo connector personalizzato. Se l'importazione si lamenta, correggi con Andrea Comin e Firas la specifica (M3 - T4) e non solo il connector.
3. Imposta l'indirizzo dell'API finta e l'autenticazione con chiave nell'header.
4. Crea una connessione e prova ogni operazione dalla scheda «Test» del connector: dodici prove, ognuna con la risposta vista.
5. Esporta i file del connector in `power-platform/connettore/` (dall'interfaccia, oppure con gli strumenti da riga di comando se Firas ha dato il sì).
6. Nel documento scrivi l'esito dell'importazione della specifica 1.0.0 con i campi del 6/11 e, quando è riuscita, avvisa Vincenzo e Andrea Asselle (Novità del 6/11).
7. Scrivi `docs/lavoro-svolto/M3/connettore-prove.md`. Commit, push e pull request.

## Fatto quando

- Il connector ha le dodici operazioni.
- Ogni operazione ha una prova riuscita contro l'API finta, scritta nel documento.
- I file del connector sono in `power-platform/connettore/`.
- Nessuna chiave o password nei file.
- La specifica 1.0.0 si importa senza errori, con i campi del 6/11, e l'esito è scritto nel documento; Vincenzo e Andrea Asselle sono stati avvisati.
- Il file `docs/lavoro-svolto/M3/connettore-prove.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -E '^\| ' docs/lavoro-svolto/M3/connettore-prove.md   # una riga per operazione più l'intestazione
git ls-files power-platform/connettore | wc -l
```

## Cosa NON fare

- Non mettere la chiave dell'API nei file del repository.
- Non installare `paconn` o `pac` senza il sì di Firas.
- Non cambiare la specifica solo nel connector: va cambiata nel file della specifica.
- Non esporre più delle dodici operazioni.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t7-custom-connector-12-operazioni`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il connector con le dodici operazioni è provato contro l'API finta`
- **Pull request:** titolo `M3 - T7 Custom connector (12 operazioni)`. Nel testo scrivi le dodici prove, i problemi di importazione e come li hai risolti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T7** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
