# Adattatore dei tornelli (M2 - T7)

Porta `tornelli_2024.csv` e `tornelli_2025.csv` nel database: copia fedele nel grezzo (una tabella per anno), regole di
qualità `Q-TOR-…`, un solo formato in `pulito.ingresso` e quarantena. Il linguaggio è Node.js (decisione del 2/11/2026,
`docs/decisioni/2026-11-02-linguaggio-degli-adattatori.md`). Cosa fa, i conteggi per regola e le scelte fatte:
`docs/lavoro-svolto/M2/adattatore-tornelli.md`.

## Cosa serve

- Node.js 20.12 o successivo (`node -v`; provato con 24.16.0).
- Il database di sviluppo acceso e con le migrazioni V001–V009 (`db/LEGGIMI.md`): dalla cartella `db/`,
  `docker compose up -d --wait` e `bash applica.sh`. Le credenziali sono quelle di `db/.env`, che non va nel repository.
- **La biglietteria già caricata** (`npm run biglietteria`, M2 - T6): i codici letti ai varchi si controllano lì. Se nel
  pulito non c'è nessun biglietto dell'anno, il caricamento si ferma invece di mandare tutto in quarantena.
- Le librerie, dentro la cartella `caricamento/` e nient'altro sul computer (una sola, `pg` 8.23.1): `npm install`.

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run tornelli
```

Carica i due file di `dati/originali/` e per ognuno stampa le righe nel grezzo, nel pulito e in quarantena, i passaggi
per tipo con le presenze e, per ogni regola `Q-TOR-…`, le righe viste, corrette e in quarantena. Si può lanciare quando
si vuole, anche due volte di fila: lo stato finale è lo stesso, con gli stessi numeri progressivi (`id_ingresso`); cambiano
solo le date di lavoro `caricato_il` e `calcolato_il`.

Altre forme:

```
node tornelli/carica.mjs percorso/tornelli_2025.csv    # un file solo, anche fuori da dati/originali/
node tornelli/carica.mjs --finestra=6                  # un'altra finestra per le doppie letture (secondi)
node tornelli/carica.mjs --senza-salvare               # fa tutto e annulla alla fine (per provare)
```

Il nome del file deve essere `tornelli_2024.csv` o `tornelli_2025.csv`: l'anno dice il formato e l'edizione. Le letture
del 2026 non arrivano da un file ma dall'API (M7): `pulito.ingresso.fonte` ammette solo `tornelli_2024`, `tornelli_2025` e
`api`.

## La finestra delle doppie letture (parametro)

Una lettura accettata con lo stesso codice e lo stesso varco di una lettura accettata **al massimo 10 secondi prima** è
una doppia lettura (Q-TOR-09): resta nel pulito come `doppia_lettura` e non conta. Si confronta con la lettura accettata
precedente dello stesso codice allo stesso varco, anche se era a sua volta doppia.

- **Valore: 10 secondi**, la costante `FINESTRA_SECONDI` in `carica.mjs`. Si cambia per un lancio con `--finestra=N`.
- Perché 10: riproduce i numeri dell'analisi (§9.3), 924 nel 2024 e 1.117 nel 2025, e il cliente ha confermato le doppie
  letture entro 10 secondi (risposte del 5/11). Con 6 secondi, la soglia scritta nell'analisi, sarebbero 918 e 1.115:
  la prova lo controlla.

## Varchi e padiglioni (`varchi.csv`)

| Varco (formato unico) | Nome nel 2024 | Padiglione | Nome del padiglione |
|---|---|---|---|
| `P1-Nord` | `P1 Nord` | `P1` | Console & PC |
| `P1-Sud` | `P1 Sud` | `P1` | Console & PC |
| `P2-Ovest` | `P2 Ovest` | `P2` | Esports & Community |
| `P3-Est` | `P3 Est` | `P3` | Indie, Retro & Cosplay |

Da dove viene:

- **I varchi** sono i quattro valori di `gate_id` di `tornelli_2025.csv` e di `varco` di `tornelli_2024.csv` (contati
  sui file: nessun altro valore). Il nome 2024 è lo stesso varco con lo spazio al posto del trattino (Q-TOR-02).
- **Il padiglione del varco** è il prefisso del codice (`P1-Nord` → `P1`): i varchi sono per padiglione (analisi §9.5;
  dizionario dati, `pulito.varco.codice_padiglione`, «dalle prime due lettere del codice»).
- **Il nome del padiglione** è copiato dalle colonne `padiglione` e `nome_padiglione` del foglio `Planimetria` di
  `dati/originali/ARCADE_Commerciale.xlsx` (letto il 13/11/2026: 45 stand in P1, 40 in P2, 45 in P3, un solo nome per
  padiglione).

L'adattatore scrive padiglioni e varchi con `ON CONFLICT DO NOTHING`: aggiunge solo quelli che mancano, senza
capienza (la scrive chi carica i dati commerciali, M2 - T9). Se un padiglione o un varco c'è già con un altro nome o
un altro padiglione, il caricamento si ferma e dice quale: non sceglie di nascosto.

## Come si prova

```
npm run tornelli:prova                  # i controlli sui dati già caricati (sola lettura)
npm run tornelli:prova -- --tutto       # più: difetti rimessi, rilancio, finestra a 6 s, codice inventato su una copia
```

La prova ricalcola dai CSV (tornelli e biglietteria), con un codice a parte che non usa l'SQL dell'adattatore, quello che
deve esserci nel database, lettura per lettura, e lo confronta con quello che c'è. Controlla anche i numeri della task,
le regole contro il documento di M1 e i varchi contro `varchi.csv`. `--tutto` cambia il database durante la prova e alla
fine ricarica i file veri: il database torna com'era (la prova lo controlla con un'impronta). Se si interrompe a metà,
basta rilanciare `npm run tornelli`. Esce con 0 se tutto è riuscito, con 1 altrimenti.

### Il comando di prova della task, con i nomi veri

`edizione` non esiste né in `grezzo.tornelli_2024` né in `pulito.ingresso`: l'anno lo dice la tabella del grezzo e, nel
pulito, `fonte` (`tornelli_2024`, `tornelli_2025`).

```sql
-- righe nel grezzo (46824 e 55992)
SELECT count(*) FROM grezzo.tornelli_2024;
SELECT count(*) FROM grezzo.tornelli_2025;
-- accettate e rifiutate nel pulito: 2024 46594 e 195, 2025 55736 e 221
SELECT fonte, count(*) FILTER (WHERE accettato) AS accettate, count(*) FILTER (WHERE NOT accettato) AS rifiutate
  FROM pulito.ingresso GROUP BY fonte ORDER BY fonte;
-- in quarantena: 35 per anno (codice assente, tutte rifiutate: 195 + 35 = 230, 221 + 35 = 256)
SELECT fonte, codice_regola, count(*) FROM quarantena.riga_quarantena WHERE fonte LIKE 'tornelli\_%' GROUP BY 1, 2;
-- presenze (45670 e 54619) e passaggi per tipo
SELECT fonte, tipo_passaggio, count(*), sum(persone_contate) FROM pulito.ingresso GROUP BY 1, 2 ORDER BY 1, 2;
-- persone entrate almeno una volta (41434 e 49441)
SELECT i.fonte, sum(b.persone) FROM pulito.biglietto b
  JOIN (SELECT DISTINCT fonte, codice_biglietto FROM pulito.ingresso WHERE tipo_passaggio = 'ingresso') i
    ON i.codice_biglietto = b.id_biglietto
 GROUP BY i.fonte;
```

Dalla cartella `db/`, con le variabili di `db/.env`:

```
set -a; . ./.env; set +a
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -c "SELECT count(*) FROM grezzo.tornelli_2024"
```

## Sul database condiviso su Azure

È il database di tutti: Power BI, l'API e l'app lo leggono mentre carichi. Il primo caricamento, con i numeri:
`docs/lavoro-svolto/M2/caricamento-su-azure.md`.

1. **Il firewall.** Il server accetta solo gli IP scritti nelle sue regole: manda ad Andrea Asselle l'IP pubblico del tuo
   computer (per esempio `curl https://api.ipify.org`) e aspetta che l'abbia aggiunto. `ETIMEDOUT` nel messaggio
   «Non riesco a collegarmi al database» vuol dire che l'IP non è nel firewall: il consiglio su `docker compose` vale
   solo per il Docker locale.
2. **`db/.env`.** Dalla radice del repository, metti da parte quello del Docker locale con
   `cp db/.env db/.env.docker-locale`. Il `.gitignore` ignora solo `db/.env`: escludi la copia sul tuo computer aggiungendo
   la riga `db/.env.docker-locale` a `.git/info/exclude`, e controlla che `git check-ignore -v db/.env.docker-locale`
   stampi una riga. Poi in `db/.env`:

   ```
   DB_HOST=arcade-keystone-pg.postgres.database.azure.com
   DB_PORTA=5432
   DB_NOME=arcade
   DB_AMMINISTRATORE=arcade_admin
   DB_PASSWORD_AMMINISTRATORE=<la password che ti dà il team>
   ```

3. **La connessione cifrata.** Azure la vuole: nel terminale da cui lanci, prima dei comandi, imposta `PGSSLMODE`
   (la libreria `pg` la legge dall'ambiente).

   ```
   $env:PGSSLMODE = "require"     # PowerShell
   export PGSSLMODE=require       # bash
   ```

4. **Prima la biglietteria, poi i tornelli, poi il commerciale** (`npm run commerciale`): i tornelli controllano i codici
   nella biglietteria già caricata (`caricamento/biglietteria/LEGGIMI.md`). Prima `--senza-salvare`, poi il caricamento:

   ```
   node tornelli/carica.mjs --senza-salvare
   npm run tornelli
   npm run tornelli:prova
   ```

5. **Mai `--tutto`.** Durante la prova cambia il database (difetti rimessi, codice inventato, finestra a 6 s) e chi lo usa
   vede numeri sbagliati; se si interrompe a metà, restano. Sul database condiviso solo `npm run tornelli:prova`, che
   legge e basta.
6. **Tornare al Docker locale:** `cp db/.env.docker-locale db/.env` e togli `PGSSLMODE` (`Remove-Item Env:PGSSLMODE`
   in PowerShell, `unset PGSSLMODE` in bash, o chiudi il terminale): il Docker locale non ha la connessione cifrata e con
   `require` il collegamento non riesce («The server does not support SSL connections»).

## Cosa c'è qui dentro

| File | Cosa fa |
|---|---|
| `carica.mjs` | Legge il CSV senza cambiare niente, apre la transazione, scrive il grezzo, esegue i file SQL in ordine, controlla che nessuna riga si perda e conferma (o annulla) |
| `sql/01-regole-e-varchi.sql` | Scrive in `qualita.regola` le regole `Q-TOR-01` … `Q-TOR-14`; aggiunge padiglioni e varchi che mancano |
| `sql/02-prepara.sql` | Porta le righe del file nel formato unico (istante e giorno in ora italiana dal fuso `Europe/Rome`, varco con il trattino, esito sì/no) con accanto il biglietto dello stesso anno |
| `sql/03-regole.sql` | Applica le regole una per una e decide il passaggio di ogni lettura |
| `sql/04-scrivi.sql` | Scrive pulito, quarantena e contatori (`qualita.conteggio_regola`) |
| `varchi.csv` | I 4 varchi con padiglione e nome del padiglione (sopra). È un dato, non codice |
| `prova.mjs` | La prova (sopra) |
| `../comune/database.mjs` | Il collegamento al database, uguale per tutti gli adattatori |

## Cosa succede a ogni lancio

Tutto dentro una sola transazione: se un controllo non torna o una query dà errore, non resta niente a metà.

1. Le regole si aggiornano; padiglioni e varchi si aggiungono se mancano (non si cancella niente).
2. Il grezzo di quel file si cancella e si riscrive, con `file_origine` e `numero_riga`.
3. Il formato unico (Q-TOR-01…04). Una riga che non si legge (data, ora, varco o esito fuori formato) ferma il
   caricamento con il numero della riga: nessuna regola di M1 dice come trattarla (nei file del cliente non ce n'è).
4. Le regole, in quest'ordine:
   - codice assente nella biglietteria dello stesso anno → quarantena (Q-TOR-06), qualunque sia l'esito (per le letture
     dell'API, che usano le stesse regole, solo se respinte: quelle accettate contano subito, vedi `05-completa.sql` della
     biglietteria);
   - lettura rifiutata → nel pulito come `rifiutato`, non conta (Q-TOR-05);
   - lettura accettata nel giorno sbagliato (Q-TOR-07) o Business Day fuori dal venerdì fino alle 12:00 (Q-TOR-08) →
     quarantena;
   - sulle letture accettate che restano: doppia lettura entro la finestra (Q-TOR-09); poi, per biglietto e giorno in
     ordine di tempo, la prima è l'`ingresso`, le successive di un Family sono `componente_gruppo` fino a `Persone`
     letture (Q-TOR-11), le altre sono `rientro` (Q-TOR-10);
   - segnalate soltanto: prima lettura del giorno di un abbonamento (Q-TOR-12), lettura prima dell'acquisto (Q-TOR-14),
     nessuna uscita nei file (Q-TOR-13).
5. **Il pulito si aggiorna, non si cancella e si riscrive**: ogni lettura tiene il suo `id_ingresso`. `persone_contate`
   è 1 per `ingresso` e `componente_gruppo`, 0 per gli altri (regola del cliente del 5/11, vincolo di V008).
6. **La quarantena** si aggiorna allo stesso modo della biglietteria: un'anomalia già gestita dall'ufficio non perde lo
   stato; quelle ancora `da_gestire` che le regole non trovano più si tolgono.
7. I contatori della fonte (`tornelli_2024`, `tornelli_2025`) si riscrivono, anche gli zeri.
8. Il controllo finale: righe nel file = righe nel grezzo = righe pulite + righe in quarantena = letture nel pulito.

## Come si aggiunge o si cambia una regola

1. La regola va prima nel documento delle regole (`docs/lavoro-svolto/M1/regole-di-qualita.md`) e poi in
   `sql/01-regole-e-varchi.sql`.
2. Il blocco che la applica va in `sql/03-regole.sql`. Se manda in quarantena, aggiungi la `proposta` in `sql/04-scrivi.sql`.
3. In `prova.mjs` la funzione `valuta` è il secondo calcolo: va aggiornata anche lì, altrimenti la prova se ne accorge.

## Limiti noti

- Il lettore non gestisce le virgolette e vuole UTF-8: altrimenti il caricamento si ferma con un messaggio (nei due
  file del cliente non ci sono virgolette e i caratteri sono tutti ASCII).
- Una lettura con un biglietto che la biglietteria ha messo in quarantena risulta «codice assente» (Q-TOR-06): il
  biglietto non è nel pulito. Oggi la quarantena della biglietteria è vuota.
- `node_modules/` non va nel repository (è già in `.gitignore`).
