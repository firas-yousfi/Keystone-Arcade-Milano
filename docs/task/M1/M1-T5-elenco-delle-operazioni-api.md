# M1 - T5 · Elenco delle operazioni API

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m1-t5-elenco-delle-operazioni-api` |
| **Dipende da** | M0 - T1, M1 - T1 |
| **Sblocca** | M1 - T6, M1 - T8, M3 - T1, M3 - T2, M3 - T4, M3 - T5, M4 - T1, M7 - T1 |

## Obiettivo

Scrivere l'elenco completo delle operazioni dell'API, con metodo, percorso, input, output, errori e ruolo che può chiamarle, e dire quali vanno nel custom connector. È il contratto che si congela al SAL 1.

## Contesto

- Il brief completo con requisiti tecnici ed endpoint non esiste (la commessa p. 3 dice che arriva al kickoff, ma non è arrivato): endpoint e criteri li definiamo noi e lo dichiariamo al SAL 1 (analisi §4.1 n. 10).
- Strada A: Power Apps e Power Automate → custom connector → API Spring Boot → PostgreSQL (analisi §5.3). Il connector accetta solo OpenAPI 2.0 e il file deve pesare meno di 1 MB: per questo nel connector vanno solo le operazioni che la Power Platform usa davvero.
- L'analisi §5.3 parla di «circa 12 operazioni»: nel mockup sono 12 righe, ma `anomalie` è una riga con due chiamate (GET e PATCH), quindi le chiamate sono 13. Nel connector ne vanno 9: le 6 commerciali, le 2 delle anomalie e `GET /api/presenze`. `GET /api/classifica` è proposta al cliente: si costruisce solo se approva.
- **Attenzione, possibili buchi.** M4 - T4, M4 - T5, M5 - T2 e M5 - T3 devono leggere scadenze di pagamento, contratti e rinnovabili, e M5 - T1 deve scrivere l'esito dell'approvazione di uno sconto: nessuna delle 9 operazioni lo fa in modo esplicito. Controlla se «stand con stato», «creare un preventivo» e «registrare un acconto o un saldo» bastano. Se no, aggiungi le operazioni, scrivi nel documento che il connector passa da 9 a 10 (o più) e dillo ad Andrea Comin (M3 - T4 e T7) e nel SAL 1.
- **Passaporto (aggiunta del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** `POST /api/visite` riceve il codice dello stand, il codice del biglietto, il codice del giorno (solo se si costruisce M7 - T11) e `scansionato_da` (`visitatore` o `stand`), più `origine` (`reale` o `simulatore`, predefinita `reale`), e risponde «registrata», «già timbrata» o «rifiutata» con il motivo. `GET /api/passaporto/{codice_biglietto}` (stand e padiglioni timbrati oggi, sconto raggiunto) è una proposta come `GET /api/classifica`: le chiamate diventano 14 e nel connector non vanno.
- **Dati reali e simulati (decisione del 2/11/2026, `docs/decisioni/2026-11-02-correzioni-dopo-la-seconda-analisi.md`).** `POST /api/ingressi`, `POST /api/visite` e `GET /api/presenze?giorno=` hanno un campo `origine` (`reale` o `simulatore`, predefinito `reale`; per le presenze è un parametro facoltativo): le letture del simulatore (M7 - T5) non si confondono con i dati veri del 2025 già caricati. Le doppie letture si cercano solo dentro la stessa origine. Per le visite chi scansiona è un altro campo, `scansionato_da`.
- Autenticazione del connector: una chiave condivisa più l'email dell'utente in un header; il ruolo lo decide l'API (decisioni §5, DA CONFERMARE). Le web app per staff ed espositori hanno un login: lo decide M7 - T1.

**Domande collegate** (testo intero, dall'analisi §11):

- **D1** (nell'elenco al docente del mockup: n. 1): «Conferma della strada A: Power Apps → custom connector → API Spring Boot → PostgreSQL.»
- **D2** (nell'elenco al docente del mockup: n. 2): «Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1?»

## Input

| Cosa | Dove |
|---|---|
| Operazioni e chi le usa | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.3 (tabella delle operazioni), §5.5 (ruoli), §4.3 (pagina di scansione) |
| Idee operative della strada A | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §5 |
| Elenco mostrato al cliente | `mockup/keystone-arcade-milano.html`, sezione «Il flusso dei dati e l'API del BID», «L'elenco delle operazioni dell'API» |
| Processo di vendita | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1) |
| Nomi dei campi | colonne dei file in `dati/originali/` (per esempio `codice_stand`, `id_contratto`, `sconto_pct`, `imponibile_listino_eur`) |

## Cosa produrre

- `docs/lavoro-svolto/M1/operazioni-api.md`: una tabella riassuntiva e una scheda `###` per ogni chiamata. Ogni scheda ha: nome, metodo e percorso, scopo in una frase, chi la usa, ruolo che può chiamarla, parametri e body con i tipi, risposta di esempio in JSON, errori (codice HTTP e messaggio in italiano), nel connector sì/no, stato (Confermato o Proposta al cliente).

## Passi

1. Crea il ramo `m1-t5-elenco-delle-operazioni-api` da `origin/main` e spingilo.
2. Scrivi i percorsi, partendo da quelli dell'analisi (`/api/ingressi`, `/api/presenze?giorno=`, `/api/visite`, `/api/espositori/me/visite`, `/api/classifica`, `/api/passaporto/{codice_biglietto}`, `/api/anomalie`, `/api/anomalie/{id}`) e proponi i nomi di quelli commerciali (per esempio `GET /api/listino`, `GET /api/stand`, `POST /api/preventivi`, `POST /api/contratti/{id}/firma`, `POST /api/contratti/{id}/pagamenti`, `GET /api/io`).
3. Per ogni chiamata scrivi input e output con i nomi dei campi che ci saranno nel database: usa i nomi delle colonne dei file del cliente.
4. Per il preventivo: una sola chiamata con testata e righe, salvata in un'unica transazione. Scrivi il body con un esempio per `P1-A07`.
5. Errori: per ogni chiamata 401 (non autenticato), 403 (ruolo non ammesso) e, dove serve, 404, 409 (per esempio stand già venduto) e 422 (per esempio sconto oltre il 20%). Messaggi in italiano. Per la firma di un contratto dopo la data limite delle vendite: 409 «vendite chiuse» (C8, in attesa).
6. Controlla che ogni schermata e ogni flusso abbia l'operazione che gli serve: back-office (M4), approvazione sconti (M5 - T1), solleciti e rinnovo (M5 - T2 e T3), allerta (M5 - T4), cruscotto (M7 - T6), portale (M7 - T10), pagina di scansione (M7 - T9), coda anomalie (M4 - T6). Scrivi una tabella «schermata o flusso → operazione». Dove manca scrivi MANCA e proponi come coprirla.
7. Segna quali operazioni vanno nel connector. Scrivi in testa al documento i numeri: righe, chiamate, nel connector, proposte.
8. Scrivi `docs/lavoro-svolto/M1/operazioni-api.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Commit, push e pull request.

## Fatto quando

- Ogni chiamata ha la sua scheda con tutte le voci.
- In testa al documento ci sono i numeri: quante righe, quante chiamate (14 salvo aggiunte: le 13 del mockup più `GET /api/passaporto/{codice_biglietto}`), quante nel connector (9 salvo aggiunte), quante proposte (2: `GET /api/classifica` e `GET /api/passaporto/{codice_biglietto}`).
- La tabella «schermata o flusso → operazione» non ha MANCA senza una proposta.
- Il body del preventivo ha testata e righe.
- Il file `docs/lavoro-svolto/M1/operazioni-api.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^### ' docs/lavoro-svolto/M1/operazioni-api.md   # almeno 14
grep -n 'MANCA' docs/lavoro-svolto/M1/operazioni-api.md || echo "nessun buco"
```

## Cosa NON fare

- Non scrivere la specifica OpenAPI 2.0: è M3 - T4.
- Non scrivere codice Java.
- Non decidere l'autenticazione degli utenti web: è M7 - T1.
- Non togliere operazioni previste dal piano.
- Non inventare campi che non esistono nei dati o nei documenti.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t5-elenco-delle-operazioni-api`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le operazioni dell'API sono elencate con input, output ed errori, e si sa quali vanno nel connector`
- **Pull request:** titolo `M1 - T5 Elenco delle operazioni API`. Nel testo scrivi le operazioni che hai aggiunto o spostato rispetto all'analisi §5.3 e perché.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T5** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
