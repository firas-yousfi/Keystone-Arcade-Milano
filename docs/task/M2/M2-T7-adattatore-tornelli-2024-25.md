# M2 - T7 · Adattatore tornelli 2024-25

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 7 |
| **Entro** | mercoledì 11/11 |
| **Ramo** | `m2-t7-adattatore-tornelli-2024-25` |
| **Dipende da** | M1 - T4, M2 - T4, M2 - T6 |
| **Sblocca** | M2 - T10, M2 - T11, M2 - T16, M7 - T4, M7 - T5 |

## Obiettivo

Caricare i passaggi ai varchi del 2024 e del 2025 nel grezzo, unire i due formati, e produrre pulito e quarantena: rifiuti, doppie letture, rientri e codici assenti trattati con regole scritte.

## Contesto

- Due formati. 2024: `data;ora;varco;codice;esito` (ora locale, esito `1`/`0`, varchi «P1 Nord»), 46.824 righe. 2025: `timestamp_utc,ticket_code,gate_id,result` (ora UTC, `OK`/`KO`, varchi «P1-Nord»), 55.992 righe. Quattro varchi per anno: P1 Nord, P1 Sud, P2 Ovest, P3 Est.
- Il file 2025 è in UTC: con un'ora in più si riproducono le aperture delle 09:00 e delle 09:30. Per l'ora italiana usa il fuso `Europe/Rome` del database, non un «+1» fisso.
- Letture rifiutate: 230 (2024) e 256 (2025) e non sono ingressi. Accettate: 46.594 e 55.736. I codici assenti in biglietteria sono 35 per anno e sono tutti rifiutati (tentativi respinti).
- Doppie letture dello stesso codice e varco entro 10 secondi: 924 e 1.117 (con 6 secondi sarebbero 918 e 1.115: la soglia è un parametro, regola Q-TOR-09 di M1 - T4). I biglietti individuali passano una volta al giorno; i Family generano 3–5 letture distanziate (analisi §9.3).
- Regole di trattamento proposte (analisi §9.4, ASSUNZIONI): le letture rifiutate si salvano e non sono ingressi; stesso biglietto e stesso giorno: la prima lettura è l'ingresso e le altre sono rientri; un abbonamento conta una presenza al giorno e un solo visitatore nell'edizione; il Family vale 4 persone alla prima lettura; codice assente o biglietto giornaliero nel giorno sbagliato: quarantena.
- I controlli passati sui dati: nessun ingresso accettato in un giorno diverso dal giorno valido; i Business Day entrano solo il venerdì mattina. La regola per il giorno sbagliato va scritta comunque.
- Il linguaggio degli adattatori è deciso una volta sola, per tutti, in M3 - T1 (`docs/decisioni/*linguaggio-degli-adattatori.md`): leggilo prima di cominciare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Regola cambiata dal cliente: ogni lettura valida (le doppie letture entro 10 secondi sono confermate) è una persona, al massimo `Persone` al giorno. Nel pulito `ingresso` e `componente_gruppo` hanno `persone_contate = 1` (la correzione del vincolo è in M2 - T4, V008); `rientro` e `doppia_lettura` zero. Le presenze sono quindi **54.619** nel 2025 e **45.670** nel 2024, uguali ai passaggi validi; la misura «Family = 4» (55.498 e 46.425) non si usa più. Prova: dopo le doppie letture nessun biglietto Family ha più di quattro letture valide in un giorno (provato sui dati 2024 e 2025). Orari: il venerdì dalle 9:00 entrano solo i Business Day, il pubblico entra alle 9:30 in tutti e tre i giorni, l'ultimo ingresso è alle 17:30; il Business Day vale fino alle 12:00 (la regola `Q-TOR-08` passa da 13:00 a 12:00, minuto 12:00 compreso). Per il 2026 il formato è quello del 2025 e i varchi arrivano a blocchi ogni pochi minuti.
- **Novità del 6/11 per Vincenzo (schema v1 congelato in M2 - T4).** Le migrazioni da `V001` a `V008` di `db/migrazioni/` sono lo schema v1: si cambia solo con una migrazione nuova e il sì di Firas (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`). Nomi e tipi sono quelli del dizionario aggiornato (`docs/lavoro-svolto/M2/dizionario-dati.md`). Per te cambia `pulito.ingresso.persone_contate` (regola del cliente del 5/11): vale 1 per `ingresso` e `componente_gruppo` e 0 per `rientro`, `doppia_lettura` e `rifiutato`, e `ck_ingresso_persone` rifiuta ogni altro valore, quindi un ingresso da 4 persone non entra. Il Family non pesa più 4 sulla prima lettura: ogni sua lettura valida pesa 1, fino a quattro al giorno. Le altre colonne di `pulito.ingresso` sono quelle del v0. `pulito.varco` e `pulito.padiglione` nascono vuote e servono alle chiavi esterne di `pulito.ingresso`: se mancano le scrive l'adattatore con `INSERT … ON CONFLICT DO NOTHING` (ASSUNZIONE, la conferma Firas); le capienze provvisorie le scrive M2 - T9.

**Domande collegate** (testo intero, dall'analisi §11):

- **C12** (nell'elenco al cliente del mockup: n. 13): «Dati. Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (analisi §9.3)? A che servono i codici SCUOLA e STUDENTI?»

## Input

| Cosa | Dove |
|---|---|
| Passaggi ai varchi | `dati/originali/tornelli_2024.csv` e `tornelli_2025.csv` |
| Biglietti (per controllare i codici) | `pulito.biglietto` prodotto da M2 - T6 |
| Regole da applicare | `docs/lavoro-svolto/M1/regole-di-qualita.md`, righe `Q-TOR-…` (M1 - T4) |
| Schema | `db/migrazioni/` (schema v1) e `docs/lavoro-svolto/M2/dizionario-dati.md` |

## Cosa produrre

- `caricamento/tornelli/`: script e `LEGGIMI.md`.
- Tabelle `grezzo.tornelli_2024` e `grezzo.tornelli_2025` (copie fedeli), `pulito.ingresso` (un formato solo, `accettato`, ingresso o rientro, padiglione del varco) e righe in quarantena.
- Contatori per regola (righe viste, corrette, in quarantena) per il rapporto di M2 - T16.
- `docs/lavoro-svolto/M2/adattatore-tornelli.md`: cosa fa, conteggi per regola, come si rilancia.

## Passi

1. Crea il ramo `m2-t7-adattatore-tornelli-2024-25` da `origin/main` e spingilo.
2. Carica i due file nel grezzo così come sono, ognuno nella sua tabella, con nome del file e numero di riga.
3. Porta i due formati in uno: istante in ora italiana (dal fuso `Europe/Rome`), esito `accettato` sì/no, varco normalizzato (`P1-Nord`, `P1-Sud`, `P2-Ovest`, `P3-Est`), padiglione e `origine = reale`.
4. Applica le regole `Q-TOR-…`: letture rifiutate (salvate, non ingressi); codici assenti in biglietteria (quarantena); doppie letture entro una finestra di 10 secondi sullo stesso codice e varco (parametro, scrivilo nel `LEGGIMI.md`); prima lettura accettata per biglietto e giorno = ingresso, le altre = rientri; biglietto giornaliero nel giorno sbagliato (quarantena).
5. Rendi lo script ripetibile: due lanci, stesso risultato.
6. Rimetti il difetto: su una **copia** di un file (fuori da `dati/originali/`) aggiungi una lettura accettata con un codice che non esiste: deve finire in quarantena.
7. Controlla i totali con i valori attesi (nel «Fatto quando»). Scrivi `docs/lavoro-svolto/M2/adattatore-tornelli.md`. Commit, push e pull request.

## Fatto quando

- Righe nel grezzo: 46.824 (2024) e 55.992 (2025). Accettate 46.594 e 55.736; rifiutate 230 e 256.
- Persone entrate almeno una volta (somma di `Persone` dei biglietti con almeno un ingresso accettato): 41.434 (2024) e 49.441 (2025).
- Presenze (ogni lettura valida è una persona, al massimo `Persone` al giorno): 45.670 e 54.619.
- Codici assenti in biglietteria: 35 per anno, tutti rifiutati.
- Per ogni anno: righe grezze = ingressi + doppie letture + altre letture dello stesso biglietto nello stesso giorno (i componenti dei Family) + rifiutate, senza righe perse: 2024 = 39.438 + 924 + 6.232 + 230 = 46.824; 2025 = 47.098 + 1.117 + 7.521 + 256 = 55.992. Le 35 letture per anno con codice assente sono già fra le rifiutate e vanno anche in quarantena (Q-TOR-06): non si contano due volte.
- Due lanci danno gli stessi numeri; con il codice inventato la quarantena cresce di uno.
- Il file `docs/lavoro-svolto/M2/adattatore-tornelli.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (SQL sul database di sviluppo; i nomi esatti sono nel dizionario dati):

```
-- nomi come nel dizionario dati; valori attesi nei commenti
SELECT edizione, count(*) FROM grezzo.tornelli_2024;   -- 46824
SELECT count(*) FILTER (WHERE accettato) AS accettate, count(*) FILTER (WHERE NOT accettato) AS rifiutate FROM pulito.ingresso WHERE edizione = 2025;   -- 55736 e 256 (più eventuali righe in quarantena)
```

## Cosa NON fare

- Non modificare i CSV originali.
- Non buttare le letture rifiutate: si salvano.
- Non sommare un «+1» fisso all'ora: usa il fuso del database.
- Non contare tre volte un abbonamento da 3 giorni per «ore × 3»: si contano i giorni in cui il biglietto è davvero entrato.
- Non calcolare i KPI qui: sono viste (M2 - T11).

## Dati

Grezzo e pulito. Parti dal grezzo (copia fedele dei due file) e produci pulito e quarantena. Anomalie da gestire (analisi §9.3, regole `Q-TOR-…`)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Tornelli | Due formati; il 2025 è in UTC | Un solo formato, ora italiana dal fuso `Europe/Rome` |
| Tornelli | Letture rifiutate: 230 e 256 | Salvate, non sono ingressi |
| Tornelli | Codici assenti in biglietteria: 35 per anno, tutti rifiutati | Quarantena con il motivo |
| Tornelli | Doppie letture entro 10 secondi: 924 e 1.117 (con 6 secondi: 918 e 1.115) | Una sola lettura entro la finestra (10 secondi, parametro) |
| Tornelli | Più letture dello stesso biglietto nello stesso giorno (i Family 3–5) | Ogni lettura valida = una persona (`ingresso` o `componente_gruppo`); i rientri li respinge già il varco |
| Tornelli | Solo ingressi, nessuna uscita | Nessun trattamento: la presenza è una stima (M2 - T13) |

## Consegna

- **Ramo:** `m2-t7-adattatore-tornelli-2024-25`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I passaggi ai varchi 2024 e 2025 entrano nel database in un solo formato, con rifiuti e codici sconosciuti messi da parte`
- **Pull request:** titolo `M2 - T7 Adattatore tornelli 2024-25`. Nel testo scrivi i conteggi per regola e come hai scelto la finestra delle doppie letture.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T7** …` e aggiungi in fondo alla riga `· fatto il 11/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
