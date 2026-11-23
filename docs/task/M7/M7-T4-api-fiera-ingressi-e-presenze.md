# M7 - T4 · API fiera: ingressi e presenze

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 6 |
| **Entro** | lunedì 23/11 |
| **Ramo** | `m7-t4-api-fiera-ingressi-e-presenze` |
| **Dipende da** | M2 - T5, M2 - T7, M2 - T13, M3 - T8 |
| **Sblocca** | M5 - T4, M7 - T5, M7 - T6 |

## Da fare per prima (nota del 21/11)

**Per Vincenzo.** Questa è la tua prima task aperta (scade lunedì 23/11) e non era ancora iniziata il 21/11: blocca M5 - T4, M7 - T5, M7 - T6, M8 - T7 e la prova di `leggiPresenze` dal connector. Parti lunedì mattina. Decisioni di Firas del 21/11 (`docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`):

- [x] **Lunedì 23/11: crea il ramo e comincia da qui** (fatta il 23/11, PR 203) (nota «Novità del 21/11» sotto: il parametro `X-Utente-Email` del contratto 1.2.0, i permessi del database che ci sono già).
- [ ] **Quando la pull request è unita, avvisa Andrea Comin** perché ripubblichi l'API vera con le presenze e gli ingressi (mercoledì 25/11): finché non lo fa, sull'API vera le due operazioni non ci sono e M5 - T4 e M7 - T6 non si possono provare.
- [ ] **Dopo, M7 - T9** (pagina di scansione) con le tre scelte di Firas scritte nella nota «Novità del 21/11» di quella task: lo stand dall'indirizzo (`?stand=P1-A12`), il Family conta una visita per stand e giorno, il biglietto non ancora nel database resta «da verificare». I passi e il «Fatto quando» di M7 - T9 vanno letti con la variante del personale, non con quella del visitatore.

## Obiettivo

Scrivere le operazioni della fiera: `POST /api/ingressi` (anche a blocchi) e `GET /api/presenze?giorno=` con la stima delle persone presenti.

## Contesto

- I varchi (o il simulatore) mandano ogni lettura all'API, che salva la riga grezza e applica le stesse regole degli adattatori: rifiuti, doppie letture, rientri, codici assenti (M2 - T7). Un solo insieme di regole, non due.
- Ogni lettura ha: codice del biglietto, varco, istante (ISO 8601 con fuso), esito, un identificatore dell'evento (per non contare due volte la stessa lettura se viene rinviata) e l'`origine` (`reale` o `simulatore`, predefinita `reale`). Le doppie letture e i rientri si cercano solo fra letture della stessa origine: così le letture del simulatore non si confondono con quelle vere del 2025 già caricate (decisione del 2/11). Per la stima delle presenze vale la decisione di M2 - T5 (permanenza media regolabile, 4 ore di default, ASSUNZIONE).
- `GET /api/presenze?giorno=` restituisce per padiglione le persone presenti stimate, il picco del giorno e il confronto con le soglie. È usata da cruscotto (M7 - T6) e allerta (M5 - T4); è nel connector.
- **Attenzione al calendario.** La stima delle presenze è la vista `kpi.presenze_stimate` di M2 - T13 (entro 20/11) e questa task è entro 23/11, dopo la vista (dal 31/10: prima era entro 17/11, cioè prima della vista). Se la vista non c'è ancora, **fermati** e avvisa Firas.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Per il 2026 i varchi mandano le letture **a blocchi ogni pochi minuti** (il cliente le vuole durante la giornata: lo staff guarda l'affluenza in diretta); il formato è quello del 2025. Regola nuova delle presenze: ogni lettura valida è una persona, quindi il picco di persone entrate in un'ora (20/12/2025, ore 10) è 7.544 e le presenze stimate a 13:30 con 4 ore sono 19.243. Capienze (provvisorie) e soglia di avviso (0,90) vengono dal database.
- **Novità del 6/11 per Vincenzo, da M7 - T3 (login e ruoli).** `GET /api/presenze` ha già la sua regola in `api/arcade/.../accesso/ConfigurazioneSicurezza.java`: amministratore (con la chiave del connector) e staff (con il login web) sì, commerciale ed espositore `403`; tu scrivi solo l'operazione. `POST /api/ingressi` invece **non ha ancora né la sua chiave né la sua regola**: la chiave dei varchi è diversa da quella del connector, e oggi quella richiesta riceve `401`. Aggiungi la regola per `POST /api/ingressi` e un controllo per la chiave dei varchi, sul modello di `FiltroChiaveApi` (variabile d'ambiente propria, per esempio `ARCADE_CHIAVE_VARCHI`; mai nel repository; confronto a tempo costante). I varchi non hanno sessione né cookie e mandano `X-Api-Key`: la CSRF non si applica. Come si provano gli accessi: `ProvaBase` e `SessioneWeb` in `api/arcade/src/test` e `api/arcade/LEGGIMI.md`, «Il login web».
- **Novità del 21/11 per Vincenzo (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** (1) `leggiPresenze` ha ora il parametro `X-Utente-Email` nella specifica (1.2.0): le operazioni restano conformi, la prova `ValidatoreSpecifica` controlla ogni risposta. (2) La task non era iniziata il 21/11 (nessun ramo) e blocca M5 - T4, M7 - T5, M7 - T6, M8 - T7 e la prova di `leggiPresenze` dal connector: parti lunedì 23/11. I permessi del database ci sono (`INSERT` su `grezzo.ingressi_api` e `pulito.ingresso` da V007, su `quarantena.riga_quarantena` da V017); se ne serve un altro è una migrazione nuova (V019: V018 c'è già, `kpi_solo_contratti_firmati`) e il sì di Firas. (3) Dopo il merge l'API vera va ripubblicata (Andrea Comin, 25/11): fino ad allora sull'API vera le due operazioni non ci sono.

## Input

| Cosa | Dove |
|---|---|
| Contratto | `api/specifica/arcade-openapi-2.0.json` e `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Regole sui tornelli | `docs/lavoro-svolto/M2/adattatore-tornelli.md` (M2 - T7) |
| Presenze stimate | `docs/lavoro-svolto/M2/viste-kpi.md` e la vista `kpi.presenze_stimate` (M2 - T13) |
| Decisione | `docs/decisioni/*presenze-permanenza-capienze.md` (M2 - T5) |

## Cosa produrre

- Nel progetto `api/arcade/`: le due operazioni, conformi al contratto, con le regole condivise con l'adattatore dei tornelli.
- Test automatici.
- `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md`: corpo delle richieste, risposte, regole, esempi.

## Passi

1. Crea il ramo `m7-t4-api-fiera-ingressi-e-presenze` da `origin/main` e spingilo.
2. Controlla che la vista delle presenze stimate (M2 - T13) esista. Se no, fermati e avvisa Firas.
3. `POST /api/ingressi`: accetta una lettura o un blocco di letture (per esempio fino a 1.000), salva la riga grezza e applica le regole. Una lettura con lo stesso identificatore di evento non si conta due volte. Risposte chiare per le righe scartate.
4. `GET /api/presenze?giorno=&origine=` (`origine` facoltativa, predefinita `reale`): restituisce le presenze stimate per padiglione, il picco e il confronto con la soglia, leggendo la vista.
5. Prova con il caso del 20/12/2025: mandate le letture del giorno con `origine = simulatore`, le presenze stimate alle 13:30 (4 ore) sono circa 19.200 e il picco di persone entrate in un'ora è 7.544, gli stessi valori dei dati veri già caricati (`origine = reale`), che non cambiano.
6. Scrivi i test (compresa la lettura rinviata due volte e il codice sconosciuto). Rimetti il difetto: togli il controllo dell'identificatore e verifica che il test fallisca.
7. Scrivi `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md`. Commit, push e pull request.

## Fatto quando

- Una lettura inviata due volte con lo stesso identificatore conta una volta.
- Un blocco di 1.000 letture è accettato e le righe scartate sono indicate con il motivo.
- Dopo le letture simulate del 20/12/2025: presenze stimate a 13:30 circa 19.200 (4 ore) e picco di persone entrate in un'ora 7.544; con `origine = reale` i valori sono quelli di prima.
- Le regole sono quelle dell'adattatore dei tornelli (un solo codice per le regole).
- `./mvnw test` passa.
- Il file `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
# poi, con le letture del 20/12/2025 (via simulatore o script di prova):
curl -s -H 'X-Api-Key: <chiave>' -H 'X-Utente-Email: <utente>' 'http://localhost:8080/api/presenze?giorno=2025-12-20'
```

## Cosa NON fare

- Non duplicare le regole degli adattatori: un solo codice.
- Non fissare la permanenza nel codice: è un parametro.
- Non contare due volte una lettura rinviata.
- Non cambiare il contratto.

## Dati

Grezzo e pulito. L'API salva la lettura grezza e produce il pulito con le regole di M2 - T7. Anomalie da gestire (analisi §9.3): letture rifiutate, doppie letture, codici assenti, rientri

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Tornelli | Doppie letture e rientri | Come in M2 - T7 |
| Tornelli | Codici assenti in biglietteria | Quarantena con il motivo |
| Tornelli | Fuso orario: le letture arrivano con il fuso | Si salva l'istante e si legge in ora italiana |

## Consegna

- **Ramo:** `m7-t4-api-fiera-ingressi-e-presenze`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I varchi mandano le letture all'API e lo staff vede le presenze stimate per padiglione`
- **Pull request:** titolo `M7 - T4 API fiera: ingressi e presenze`. Nel testo scrivi come hai gestito le letture rinviate, i valori del 20/12/2025 e la segnalazione sul calendario.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T4** …` e aggiungi in fondo alla riga `· fatto il 23/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
