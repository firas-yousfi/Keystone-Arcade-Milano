# M2 - T10 · Regole di qualità e quarantena

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 5 |
| **Entro** | giovedì 12/11 |
| **Ramo** | `m2-t10-regole-di-qualita-e-quarantena` |
| **Dipende da** | M1 - T4, M2 - T6, M2 - T7, M2 - T9 |
| **Sblocca** | M2 - T11, M2 - T12, M2 - T16, M4 - T6, M7 - T8 |

## Obiettivo

Completare e verificare le regole di qualità e la quarantena in modo che valgano per tutte le fonti: una tabella delle regole, una tabella della quarantena con riga e motivo, stati chiari per chi gestisce le anomalie.

## Contesto

- La commessa vuole le anomalie «trovate e gestite» (p. 2 e p. 4). Le regole stanno in una tabella, non nel codice dei singoli adattatori (decisioni §3).
- Gli adattatori (M2 - T6, T7, T9) scrivono nella stessa quarantena e nelle stesse tabelle di conteggio: qui si controlla che lo facciano allo stesso modo e si colmano le lacune.
- La quarantena la gestisce l'ufficio con la coda anomalie (M4 - T6) e l'API (M7 - T8): ogni riga ha uno stato (`da_gestire`, `corretta`, `esclusa`) con chi e quando. Un'azione cambia lo stato nella coda, mai il file del cliente.
- Dopo il congelamento (6/11) lo schema non si cambia senza Firas: se serve una colonna, migrazione nuova e sì di Firas.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente ha confermato queste regole di M1 - T4, che passano da «IN ATTESA» o «ASSUNZIONE» a confermate: `Q-BIG-01` (tipi di biglietto), `Q-BIG-15` (`SCUOLA` e `STUDENTI` non danno sconto), `Q-TOR-05`, `Q-TOR-06`, `Q-TOR-09`, `Q-TOR-10`, `Q-TOR-12`, `Q-TOR-14`, `Q-VIS-01`…`Q-VIS-04`. Cambiano: `Q-TOR-08` (Business Day fino alle 12:00, non 13:00), `Q-TOR-11` (ogni lettura valida del Family è una persona, non «la prima vale 4»), `Q-COM-06` (a zero: il cliente ha confermato i tre contratti), `Q-COM-11` (saldo senza data: **non** quarantena, ma credito aperto, trattamento «segnala»). `Q-COM-10` (acconto senza data) e `Q-COM-12` (acconto dopo il saldo) restano in quarantena; `Q-COM-14` è un caso del processo che ora ha una regola (acconto e saldo scadono insieme, 15 giorni dopo la firma). Nuova regola di controllo, oggi a zero righe: ingresso accettato prima delle 9:30 di un biglietto che non è Business Day.

## Input

| Cosa | Dove |
|---|---|
| Regole scritte | `docs/lavoro-svolto/M1/regole-di-qualita.md` (M1 - T4) |
| Adattatori | `caricamento/biglietteria/`, `caricamento/tornelli/`, `caricamento/commerciale/` (M2 - T6, T7, T9) |
| Schema | `db/migrazioni/` (schema v1) |
| Come si usa la coda | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.3 (coda anomalie), mockup sezione «I numeri e i dati», «La coda delle anomalie» |

## Cosa produrre

- La tabella delle regole (`qualita.regola`) con una riga per ogni `Q-…` di M1 - T4: codice, fonte, condizione in parole, trattamento, testo del motivo.
- La tabella della quarantena (`quarantena.riga`): fonte, riga grezza, regola, motivo, stato, chi, quando.
- Una vista per l'ufficio che mostra le righe `da_gestire` con fonte, motivo e proposta.
- `docs/lavoro-svolto/M2/regole-e-quarantena.md`: come funziona, come si aggiunge una regola, gli stati.

## Passi

1. Crea il ramo `m2-t10-regole-di-qualita-e-quarantena` da `origin/main` e spingilo.
2. Confronta le regole di `docs/lavoro-svolto/M1/regole-di-qualita.md` con la tabella: ogni `Q-…` deve esserci e avere un adattatore che la applica. Scrivi l'elenco di quelle che mancano.
3. Controlla che ogni adattatore scriva la quarantena con gli stessi campi e che il motivo sia leggibile da una persona dell'ufficio.
4. Definisci gli stati della riga in quarantena e chi può cambiarli (amministratore e utente commerciale; matrice di M1 - T3).
5. Crea la vista delle righe da gestire. Provala con una riga d'esempio.
6. Prova la regola «nessuna riga si perde»: per ogni fonte, righe grezze = pulite + quarantena (le «escluse» sono righe della quarantena con stato `esclusa`: non si contano due volte).
7. Scrivi `docs/lavoro-svolto/M2/regole-e-quarantena.md`. Commit, push e pull request.

## Fatto quando

- Ogni regola `Q-…` di M1 - T4 è nella tabella e applicata da un adattatore (o segnata «da applicare» con motivo).
- Tutte le righe in quarantena hanno fonte, motivo e stato.
- Per ogni fonte, righe grezze = pulite + quarantena (le «escluse» sono già in quarantena).
- La vista delle righe da gestire funziona.
- Il file `docs/lavoro-svolto/M2/regole-e-quarantena.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (SQL sul database di sviluppo):

```
-- nomi come nel dizionario dati
SELECT fonte, stato, count(*) FROM quarantena.riga GROUP BY 1, 2 ORDER BY 1, 2;
SELECT count(*) FROM quarantena.riga WHERE motivo IS NULL OR motivo = '';   -- deve dire 0
```

## Cosa NON fare

- Non applicare regole nel codice che non siano nella tabella.
- Non cancellare righe dalla quarantena: si cambia lo stato.
- Non cambiare lo schema senza il sì di Firas.
- Non toccare i file del cliente.

## Dati

Grezzo e pulito. Lavori sulle tabelle già caricate dagli adattatori. Anomalie: tutte quelle di analisi §9.3, per il lato «dove va la riga e con quale motivo»

## Consegna

- **Ramo:** `m2-t10-regole-di-qualita-e-quarantena`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le regole di qualità e la quarantena sono uguali per tutte le fonti, e l'ufficio vede cosa c'è da gestire`
- **Pull request:** titolo `M2 - T10 Regole di qualità e quarantena`. Nel testo scrivi le regole che mancavano, le righe in quarantena per fonte e come hai provato che nessuna riga si perde.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T10** …` e aggiungi in fondo alla riga `· fatto il 12/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
