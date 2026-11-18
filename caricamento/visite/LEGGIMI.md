# Adattatore delle visite agli stand 2025 (M2 - T12)

Porta `visite_stand_2025.csv` nel database: copia fedele nel grezzo, regole di qualità `Q-VIS-…`, conteggi orari in
`pulito.visita_oraria` e quarantena. Il linguaggio è Node.js (decisione del 2/11/2026,
`docs/decisioni/2026-11-02-linguaggio-degli-adattatori.md`). Cosa fa, i conteggi per regola e le scelte fatte:
`docs/lavoro-svolto/M2/adattatore-visite.md`. I contatti 2025 hanno un adattatore a parte: `caricamento/contatti/`.

## Cosa serve

- Node.js 20.12 o successivo (`node -v`; provato con 24.21.0).
- Il database di sviluppo acceso e con le migrazioni fino a V012 (`db/LEGGIMI.md`): dalla cartella `db/`,
  `docker compose up -d --wait` e `bash applica.sh`. Le credenziali sono quelle di `db/.env`, che non va nel repository.
- **Il commerciale già caricato** (`npm run commerciale`, M2 - T9): stand e contratti 2025 si controllano lì, e
  `pulito.visita_oraria` ha una chiave esterna verso `commerciale.stand`. Senza contratti firmati del 2025 il
  caricamento si ferma invece di mandare tutto in quarantena.
- Le librerie, dentro la cartella `caricamento/` e nient'altro sul computer: `npm ci`.

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run visite
```

Stampa le righe nel grezzo, nel pulito e in quarantena, le scansioni, le fasce mancanti, gli stand venduti senza dati
per padiglione e, per ogni regola `Q-VIS-…`, le righe viste, corrette e in quarantena. Si può lanciare quando si vuole,
anche due volte di fila: lo stato finale è lo stesso (cambiano solo le date di lavoro `caricato_il` e `calcolato_il`).

Altre forme:

```
node visite/carica.mjs percorso/visite_stand_2025.csv    # un altro file, anche fuori da dati/originali/
node visite/carica.mjs --senza-salvare                   # fa tutto e annulla alla fine (per provare)
```

Il nome del file deve essere `visite_stand_2025.csv`. Dal 2026 le visite non arrivano da un file di conteggi orari ma
dall'API, una riga per scansione, in `pulito.visita` (M7).

## La soglia del valore anomalo (Q-VIS-02)

Una riga con **più di 10 volte la media delle altre righe dello stesso stand** va in quarantena. È la costante
`SOGLIA_ANOMALO` in `carica.mjs`.

- Perché 10: è la soglia della regola di M1 (`docs/lavoro-svolto/M1/regole-di-qualita.md`).
- Sul file del cliente separa bene: la riga da 912 scansioni (`P1-A02`, 19/12/2025, 08:00) è 62,5 volte la media delle
  altre 29 righe dello stand (14,6); la seconda riga più alta del file, rispetto al suo stand, è 4,05 volte (`P2-C14`,
  25 contro 6,2). Con una soglia fra 4,1 e 62 il risultato non cambia.
- La stessa riga è anche fuori orario (Q-VIS-01): in quarantena ha due voci, una per regola, ma nel bilancio conta una
  volta sola (2.451 = 2.450 + 1).

## «Nessun dato» non è zero

- **Un'ora senza riga** di uno stand che ha dati resta senza riga in `pulito.visita_oraria` (Q-VIS-04): non si
  inventano zeri. Le fasce sono 3 giorni × 10 ore (09:00…18:00; la fascia delle 18:00 è 18–19). Mancano 70 fasce.
- **Uno stand venduto senza nessuna riga** è «nessun dato» nella vista `kpi.stand_senza_dati` (Q-VIS-03): 26 stand,
  10 in P1, 5 in P2, 11 in P3. La vista guarda solo le edizioni che hanno visite (nel 2024 gli scanner non c'erano).
- **Uno zero nel file** è un valore vero, zero visite in quell'ora (Q-VIS-05): 159 righe.

## La granularità

`pulito.visita_oraria` sono i conteggi orari (il 2025), `pulito.visita` le scansioni singole (dal 2026 e il
simulatore). Lo schema v1 le tiene in due tabelle perché hanno chiavi diverse; la vista `pulito.visite_per_ora` le
legge insieme con la colonna `granularita` (`ora` oppure `scansione`) e `origine` (`reale` oppure `simulatore`). Le
righe di questo adattatore hanno `origine = 'reale'`.

## Come si prova

```
npm run visite:prova                  # i controlli sui dati già caricati (sola lettura)
npm run visite:prova -- --tutto       # più: difetti rimessi, rilancio, righe sbagliate su una copia
```

La prova ricalcola dal CSV, con un codice a parte, quello che deve esserci nel database, riga per riga, e lo confronta
con quello che c'è. `--tutto` cambia il database durante la prova e alla fine ricarica il file vero: il database torna
com'era (la prova lo controlla con un'impronta). **Mai `--tutto` sul database condiviso.** Se si interrompe a metà,
basta rilanciare `npm run visite`. Esce con 0 se tutto è riuscito, con 1 altrimenti.

### Il comando di prova della task, con i nomi veri

La task chiama la tabella `pulito.visita_stand`: nello schema v1 è `pulito.visita_oraria`.

```sql
SELECT count(*), sum(scansioni::int) FROM grezzo.visite_stand_2025;          -- 2451 e 36213
SELECT sum(scansioni) FROM pulito.visita_oraria;                             -- 35301
SELECT padiglione, count(*) FROM kpi.stand_senza_dati GROUP BY 1 ORDER BY 1; -- P1 10, P2 5, P3 11
SELECT riga_grezza, codice_regola, motivo FROM quarantena.riga_quarantena
 WHERE fonte = 'visite_stand_2025';                                          -- la riga 2451, Q-VIS-01 e Q-VIS-02
```

Dalla cartella `db/`, con le variabili di `db/.env`:

```
set -a; . ./.env; set +a
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -c "SELECT sum(scansioni) FROM pulito.visita_oraria"
```

## Sul database condiviso su Azure

È il database di tutti: Power BI, l'API e l'app lo leggono mentre carichi. Il caricamento del 18/11, con i numeri:
`docs/lavoro-svolto/M2/caricamento-su-azure.md`. La V012 è già applicata su Azure (18/11): `db/applica.sh` vale solo
per il Docker locale.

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

4. **L'ordine è biglietteria → tornelli → commerciale → visite → contatti**: le visite controllano stand e contratti
   2025 nel commerciale già caricato. Prima `--senza-salvare`, poi il caricamento:

   ```
   node visite/carica.mjs --senza-salvare
   npm run visite
   npm run visite:prova
   ```

5. **Mai `--tutto`.** Durante la prova cambia il database (difetti rimessi, uno zero inventato, una copia con righe
   sbagliate) e chi lo usa vede numeri sbagliati; se si interrompe a metà, restano. Sul database condiviso solo
   `npm run visite:prova`, che legge e basta.
6. **Tornare al Docker locale:** `cp db/.env.docker-locale db/.env` e togli `PGSSLMODE` (`Remove-Item Env:PGSSLMODE`
   in PowerShell, `unset PGSSLMODE` in bash, o chiudi il terminale): il Docker locale non ha la connessione cifrata e con
   `require` il collegamento non riesce («The server does not support SSL connections»).

## Cosa c'è qui dentro

| File | Cosa fa |
|---|---|
| `carica.mjs` | Legge il CSV senza cambiare niente, apre la transazione, scrive il grezzo, esegue i file SQL in ordine, controlla che nessuna riga si perda e conferma (o annulla) |
| `sql/01-prepara.sql` | Mette le righe del file in una tabella di lavoro con giorno, ora e scansioni convertiti, lo stand del commerciale e la media delle altre righe dello stand |
| `sql/02-regole.sql` | Applica le regole Q-VIS che guardano una riga e decide quali vanno in quarantena |
| `sql/03-scrivi.sql` | Scrive pulito, quarantena e contatori; conta Q-VIS-03 e Q-VIS-04 (quello che manca) |
| `prova.mjs` | La prova (sopra) |
| `../comune/database.mjs` | Il collegamento al database, uguale per tutti gli adattatori |

## Cosa succede a ogni lancio

Tutto dentro una sola transazione: se un controllo non torna o una query dà errore, non resta niente a metà.

1. Si controlla che ci siano l'edizione 2025, i contratti firmati del 2025 e le 7 regole Q-VIS (V010).
2. Il grezzo del file si cancella e si riscrive, con `file_origine` e `numero_riga`.
3. Una riga che non si legge (stand vuoto, data, ora o scansioni fuori formato), un giorno fuori dall'edizione o due
   righe per lo stesso stand, giorno e ora fermano il caricamento con il numero della riga: nessuna regola di M1 dice
   come trattarle (nel file del cliente non ce ne sono).
4. Le regole: fuori orario (Q-VIS-01) e valore anomalo (Q-VIS-02) in quarantena; stand sconosciuto o non venduto
   (Q-VIS-07) in quarantena; zero vero (Q-VIS-05) e conteggio orario (Q-VIS-06) segnati.
5. **Il pulito si cancella e si riscrive** (solo le righe reali del 2025): `pulito.visita_oraria` non ha numeri
   progressivi e nessuna tabella punta alle sue righe. Le righe del simulatore restano.
6. **La quarantena si aggiorna**: un'anomalia già gestita dall'ufficio non perde lo stato; quelle ancora `da_gestire`
   che le regole non trovano più si tolgono.
7. I contatori della fonte `visite_stand_2025` si riscrivono, anche gli zeri. Q-VIS-03 conta gli stand senza dati,
   Q-VIS-04 le fasce mancanti.
8. Il controllo finale: righe nel file = righe nel grezzo = righe pulite + righe in quarantena = righe nel pulito.

## Come si aggiunge o si cambia una regola

1. La regola va prima nel documento delle regole (`docs/lavoro-svolto/M1/regole-di-qualita.md`) e poi in
   `qualita.regola` con una migrazione nuova (le Q-VIS le ha scritte V010).
2. Il blocco che la applica va in `sql/02-regole.sql`. Se manda in quarantena, aggiungi la `proposta` in
   `sql/03-scrivi.sql`.
3. In `prova.mjs` la funzione `valuta` è il secondo calcolo: va aggiornata anche lì, altrimenti la prova se ne accorge.

## Limiti noti

- Il lettore non gestisce le virgolette e vuole UTF-8: altrimenti il caricamento si ferma con un messaggio (nel file
  del cliente non ci sono virgolette e i caratteri sono tutti ASCII).
- La media di Q-VIS-02 è quella delle altre righe dello stand **nel file**, anche quelle che poi vanno in quarantena:
  è la condizione scritta in M1. Uno stand con una riga sola non ha una media e Q-VIS-02 non si applica.
- `node_modules/` non va nel repository (è già in `.gitignore`).
