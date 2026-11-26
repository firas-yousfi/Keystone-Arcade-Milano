# Adattatore della biglietteria (M2 - T6)

Porta `biglietteria_2024.csv` e `biglietteria_2025.csv` nel database: copia fedele nel grezzo, regole di qualità, pulito e
quarantena. Il linguaggio è Node.js (decisione del 2/11/2026, `docs/decisioni/2026-11-02-linguaggio-degli-adattatori.md`).
Cosa fa, i conteggi per regola e le scelte fatte: `docs/lavoro-svolto/M2/adattatore-biglietteria.md`.

## Cosa serve

- Node.js 20.12 o successivo (`node -v`; provato con 24.18.1).
- Il database di sviluppo acceso e con le migrazioni V001–V009 (`db/LEGGIMI.md`): dalla cartella `db/`,
  `docker compose up -d --wait` e `bash applica.sh`. Le credenziali sono quelle di `db/.env`, che non va nel repository.
- Le librerie, dentro la cartella `caricamento/` e nient'altro sul computer (una sola, `pg` 8.23.1):

```
cd caricamento
npm install
```

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run biglietteria
```

Carica i due file di `dati/originali/` e per ognuno stampa le righe nel grezzo, nel pulito e in quarantena e, per ogni
regola `Q-BIG-…`, le righe viste, corrette e in quarantena. Dura pochi secondi. Si può lanciare quando si vuole, anche
due volte di fila: lo stato finale è lo stesso (le uniche cose che cambiano sono le date di lavoro `caricato_il` e
`calcolato_il`).

Altre forme:

```
node biglietteria/carica.mjs percorso/biglietteria_2025.csv    # un file solo, anche fuori da dati/originali/
node biglietteria/carica.mjs --senza-salvare                   # fa tutto e annulla alla fine (per provare)
```

Il nome del file deve essere `biglietteria_AAAA.csv`: l'anno dice l'edizione. Per il 2024 e il 2025 l'adattatore scrive
da sé, se mancano, le righe di `pulito.edizione` (solo anno e giorni: 20–22/12/2024 e 19–21/12/2025). Per un'altra
edizione (il 2026) la riga di `pulito.edizione` deve esserci già (la scrive M2 - T9): se manca, il caricamento si ferma.

## Come si prova

```
npm run biglietteria:prova                  # i controlli sui dati già caricati (sola lettura)
npm run biglietteria:prova -- --tutto       # più: difetti rimessi, rilancio, righe sbagliate su una copia
npm run completa:prova                      # il giro di fine giornata (05-completa.sql), tutto in una transazione annullata
```

`--tutto` cambia il database durante la prova e alla fine ricarica i file veri: il database torna com'era (la prova lo
controlla con un'impronta). Se si interrompe a metà, basta rilanciare `npm run biglietteria`.

La prova ricalcola dai due CSV, con un codice a parte, quello che deve esserci nel database, e lo confronta con quello
che c'è. Esce con 0 se tutto è riuscito, con 1 altrimenti.

### Il comando di prova della task, con i nomi veri delle tabelle

```sql
-- righe nel grezzo (2024: 35719, 2025: 42556)
SELECT file_origine, count(*) FROM grezzo.biglietteria GROUP BY file_origine;
-- somma di Persone nel pulito (2024: 42979, 2025: 51259)
SELECT o.edizione, sum(b.persone) FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) GROUP BY o.edizione;
-- righe in quarantena della biglietteria
SELECT count(*) FROM quarantena.riga_quarantena WHERE fonte LIKE 'biglietteria\_%';
```

Dalla cartella `db/`, con le variabili di `db/.env`:

```
set -a; . ./.env; set +a
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -c "SELECT file_origine, count(*) FROM grezzo.biglietteria GROUP BY file_origine"
```

I nomi della task (`edizione` nel grezzo, `quarantena.riga`, `fonte = 'biglietteria'`) non esistono nello schema v1: il
grezzo distingue le edizioni da `file_origine`, la tabella è `quarantena.riga_quarantena` e la fonte porta l'anno
(`biglietteria_2024`).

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

4. **Prima `--senza-salvare`, poi il caricamento**, nell'ordine biglietteria → tornelli (`caricamento/tornelli/LEGGIMI.md`)
   → commerciale (`npm run commerciale`):

   ```
   node biglietteria/carica.mjs --senza-salvare
   npm run biglietteria
   npm run biglietteria:prova
   ```

5. **Mai `--tutto`.** Durante la prova cambia il database (difetti rimessi, righe sbagliate) e chi lo usa vede numeri
   sbagliati; se si interrompe a metà, restano. Sul database condiviso solo `npm run biglietteria:prova`, che legge e basta.
6. **Tornare al Docker locale:** `cp db/.env.docker-locale db/.env` e togli `PGSSLMODE` (`Remove-Item Env:PGSSLMODE`
   in PowerShell, `unset PGSSLMODE` in bash, o chiudi il terminale): il Docker locale non ha la connessione cifrata e con
   `require` il collegamento non riesce («The server does not support SSL connections»).

## Cosa c'è qui dentro

| File | Cosa fa |
|---|---|
| `carica.mjs` | Legge il CSV senza cambiare niente, apre la transazione, esegue i file SQL in ordine, controlla che nessuna riga si perda e conferma (o annulla) |
| `sql/01-regole-e-tipi.sql` | Scrive in `qualita.regola` le regole `Q-BIG-01` … `Q-BIG-22` e in `pulito.tipo_biglietto` gli 8 tipi (la mappatura 2024 → 2025) |
| `sql/02-prepara.sql` | Mette le righe del file in una tabella di lavoro con i valori già convertiti (data, prezzo, provincia…); le conversioni illeggibili danno `NULL` |
| `sql/03-regole.sql` | Applica le regole una per una e segna, per ogni riga, quali la riguardano e se la mandano in quarantena |
| `sql/04-scrivi.sql` | Scrive pulito, quarantena e contatori (`qualita.conteggio_regola`) |
| `sql/05-completa.sql` | Fine giornata (risposta del cliente del 26/11): completa i Family fra i passaggi dell'API e segnala in quarantena (`Q-ING-01`) quelli accettati il cui biglietto non è nel file; le anomalie risolte si tolgono |
| `province.csv` | Le 21 province: nome in maiuscolo → sigla (Q-BIG-07). È un dato, non codice |
| `prova.mjs` | La prova (sopra) |
| `../comune/database.mjs` | Il collegamento al database, uguale per tutti gli adattatori |

## Cosa succede a ogni lancio

Tutto dentro una sola transazione: se un controllo non torna o una query dà errore, non resta niente a metà.

1. Le regole e i tipi si aggiornano (non si cancella niente).
2. Il grezzo di quel file si cancella e si riscrive: tutte le colonne come testo, con `file_origine` e `numero_riga`.
3. Le regole decidono per ogni riga: pulito oppure quarantena.
4. **Il pulito si aggiorna, non si cancella e si riscrive**: gli ingressi ai varchi (M2 - T7) puntano ai biglietti con una
   chiave esterna, e cancellare farebbe fallire il secondo lancio. Si aggiunge quello che manca, si aggiorna quello che è
   cambiato e si toglie solo quello che nel file non c'è più o che ora è in quarantena (se un ingresso punta ancora a quel
   biglietto, il caricamento si ferma con un errore).
5. **La quarantena** si aggiorna allo stesso modo: l'anomalia che c'è già non perde lo stato, chi l'ha gestita e quando; le
   anomalie ancora `da_gestire` che le regole non trovano più si tolgono; quelle già gestite restano come storia.
6. I contatori della fonte (`biglietteria_2024`, `biglietteria_2025`) si riscrivono, anche gli zeri.
7. Il controllo finale: righe nel file = righe nel grezzo = righe pulite + righe in quarantena = biglietti nel pulito.

## Come si aggiunge o si cambia una regola

1. La regola va prima nel documento delle regole (`docs/lavoro-svolto/M1/regole-di-qualita.md`) e poi in
   `sql/01-regole-e-tipi.sql` (testo, trattamento, motivo, stato).
2. Il blocco che la applica va in `sql/03-regole.sql`, nello stesso ordine del documento. Se manda in quarantena, aggiungi la
   `proposta` in `sql/04-scrivi.sql`.
3. In `prova.mjs` la funzione `valuta` è il secondo calcolo: va aggiornata anche lì, altrimenti la prova se ne accorge.

## Limiti noti

- Il lettore non gestisce le virgolette: un CSV che le contiene fa fermare il caricamento con un messaggio (nei due file
  del cliente non ce n'è nessuna). Anche un file che non è UTF-8 ferma il caricamento, invece di sostituire i caratteri.
- Il lancio per il 2026 (un file a fine giornata) è previsto ma non provato: non c'è ancora un file 2026.
- `node_modules/` non va nel repository (è già in `.gitignore`).
