# M3 - T10 · Connector sull'API vera

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | giovedì 12/11 |
| **Ramo** | `m3-t10-connector-sull-api-vera` |
| **Dipende da** | M3 - T7, M3 - T9 |
| **Sblocca** | M4 - T4, M4 - T5, M5 - T1, M5 - T2, M5 - T3 |

## Obiettivo

Spostare il connector dall'API finta all'API vera e provare che crea un preventivo da capo a fondo. L'API vera di M3 - T8 e T9 ha le nove operazioni commerciali (chi sono io, listino, stand, anagrafica degli espositori, preventivo, elenco dei contratti, esito dell'approvazione, firma, pagamento); le altre tre del connector (`elencoAnomalie`, `aggiornaAnomalia`, `leggiPresenze`) le scrive M7 - T8 e M7 - T4 dopo il 23/11 e si riprovano lì.

## Contesto

- **Novità del 2/11 per Andrea Comin.** Il connector ha 12 operazioni e non 9: Firas le ha confermate dopo M1 - T5 (`docs/decisioni/2026-11-02-connector-a-12-operazioni.md`). Le tre in più sono `elencoEspositori`, `elencoContratti` e `registraEsitoApprovazione`, descritte in `docs/lavoro-svolto/M1/operazioni-api.md`. Sull'API vera del 12/11 ci sono le nove operazioni commerciali (le tre nuove le scrivono M3 - T8 e T9); le altre tre le scrive M7.
- Il connector è stato provato contro l'API finta (M3 - T7). L'API vera è nella versione commerciale di M3 - T8 e T9.
- L'indirizzo dell'API vera dipende da dove è ospitata (M3 - T1). Dopo il cambio di indirizzo la connessione va rifatta.
- Il preventivo è l'operazione che serve al SAL 2 del 13/11: un contratto 2026 venduto.
- **Piano B per il SAL 2 (aggiunta del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Se l'API vera di M3 - T9 non è pronta l'11/11, per il SAL 2 (13/11) il contratto 2026 si vende sull'API finta (M3 - T6), a cui il connector (M3 - T7) è già collegato: lo si dichiara al cliente e M3 - T10 sposta il connector sull'API vera appena c'è.

- **Novità del 21/11 per Andrea Comin (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** Il contratto è la 1.2.0: l'email dell'utente non è più una definizione di sicurezza ma un parametro obbligatorio di ogni operazione (`X-Utente-Email`, nell'intestazione). Nel connector: aggiorna la definizione dal file `api/specifica/arcade-openapi-2.0.json` (host e chiave API come ora), **togli il criterio «Set HTTP header»** per `X-Utente-Email` (con il valore fisso tutti gli utenti risultavano lo stesso; **non da solo**: senza l'email l'API risponde `401`, quindi concorda il giorno con Andrea Asselle e Babacar, che nell'app e nel flusso la passano subito dopo: nota in M9 - T1), riesporta `power-platform/connettore/ARCADE-Milano.swagger.json` e riprova `chiSonoIo`, `creaPreventivo` e `registraEsitoApprovazione` passando email diverse (una di ruolo `commerciale` e una di ruolo `amministratore`). Nel file esportato il 19/11 il criterio ha `commerciale@esempio.test`, mentre `connettore-prove.md` e il LEGGIMI dicono `amministratore@esempio.test`: con la 1.2.0 il problema non esiste più. Il contratto porta anche `approvato_da`, `commento_approvazione` e, in ogni preventivo non firmato, `valido_fino_al`. (5) Firas ha deciso il 21/11 (`docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`) che la ripubblicazione dell'API vera è tua, perché è cambiata dal 18/11: il 23/11 con la 1.2.0, le anomalie e le visite; il 25/11 con le presenze e gli ingressi (dopo M7 - T4); il 27/11 con le pagine (cruscotto, portale, scansione). Dopo ognuna riprova dal connector `elencoAnomalie`, `aggiornaAnomalia` e `leggiPresenze`, che erano «da riprovare».

## Input

| Cosa | Dove |
|---|---|
| Connector | `power-platform/connettore/` e l'ambiente Developer (M3 - T7) |
| API vera | `api/arcade/` e il suo indirizzo (M3 - T8, T9) |
| Prove della parte 2 | valori attesi di M3 - T9 (preventivo su `P1-A07`) |

## Cosa produrre

- Il connector che punta all'API vera.
- `docs/lavoro-svolto/M3/connettore-prove.md` aggiornato: le nove operazioni commerciali provate sull'API vera, con il preventivo end-to-end; le tre di M7 segnate «da riprovare».

## Passi

1. Crea il ramo `m3-t10-connector-sull-api-vera` da `origin/main` e spingilo.
2. Cambia l'indirizzo del connector con quello dell'API vera e rifai la connessione con la chiave di sviluppo.
3. Riprova le nove operazioni commerciali (`chiSonoIo`, `leggiListino`, `elencoStand`, `elencoEspositori`, `creaPreventivo`, `elencoContratti`, `registraEsitoApprovazione`, `firmaContratto`, `registraPagamento`) e segna «da riprovare» le tre di M7. Per il preventivo: stand `P1-A07`, arredo base, allaccio 6 kW, sconto 10%: imponibile 30.704,40 €.
4. Prova gli errori: stesso stand due volte (409), sconto 25% (422), utente senza ruolo (403).
5. Aggiorna `docs/lavoro-svolto/M3/connettore-prove.md` e riesporta i file in `power-platform/connettore/`. Commit, push e pull request.

## Fatto quando

- Le nove operazioni commerciali rispondono dall'API vera; le tre di M7 (anomalie e presenze) sono segnate «da riprovare» nel documento.
- Il preventivo su `P1-A07` dà imponibile 30.704,40 € dal connector.
- Gli errori 409, 422 e 403 sono riprodotti dal connector.
- Nessuna chiave nei file esportati.
- Il file `docs/lavoro-svolto/M3/connettore-prove.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -E '^\| ' docs/lavoro-svolto/M3/connettore-prove.md   # una riga per operazione più intestazione
git diff --stat power-platform/connettore   # i file esportati riflettono il nuovo indirizzo
```

## Cosa NON fare

- Non lasciare l'indirizzo dell'API finta nel connector.
- Non mettere la chiave nei file esportati.
- Non cambiare la specifica da qui.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t10-connector-sull-api-vera`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il connector parla con l'API vera e crea un preventivo da capo a fondo`
- **Pull request:** titolo `M3 - T10 Connector sull'API vera`. Nel testo scrivi l'indirizzo scelto (non la chiave), le prove e gli errori riprodotti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T10** …` e aggiungi in fondo alla riga `· fatto il 12/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
