# Adattatore dei contatti 2025 (M2 - T12)

Porta `contatti_stand_2025.csv` nel database **senza l'e-mail**, come ha scelto il team con Firas il 16/11/2026
(scelta B, `docs/decisioni/2026-11-16-contatti-2025.md`). Il linguaggio è Node.js (decisione del 2/11/2026). Cosa fa,
i conteggi e le scelte fatte: `docs/lavoro-svolto/M2/adattatore-visite.md`, sezione dei contatti.

## L'e-mail non entra mai nel database

- `carica.mjs` legge il file e usa l'e-mail **solo in memoria**, per riconoscere la stessa persona (stessa e-mail
  senza differenze di maiuscole, Q-CON-04). Ne ricava tre sì/no per riga: «e-mail ripetuta nel file», «primo contatto
  della persona in fiera» e «già contata per questo espositore» (Q-CON-05). Poi l'e-mail si butta: non va nel grezzo,
  nel pulito, in quarantena e nemmeno in una tabella di lavoro.
- `grezzo.contatti_2025` è il file **senza la colonna `email`**. La copia fedele intera resta il file in
  `dati/originali/`. La tabella `grezzo.contatti_stand_2025` di V002, che ha la colonna `email`, resta vuota.
- Prima di confermare, il caricamento controlla che nessun valore scritto nelle tabelle dei contatti contenga «@»;
  se ne trova uno, annulla tutto.
- Nei messaggi d'errore ci sono solo numeri di riga, mai un'e-mail.

## Cosa serve

- Node.js 20.12 o successivo (provato con 24.21.0) e le librerie di `caricamento/` (`npm ci`).
- Il database di sviluppo con le migrazioni fino a **V012**, che crea `grezzo.contatti_2025` e `pulito.contatto` e
  aggiorna il testo di Q-CON-01…04 (`db/LEGGIMI.md`).
- **Il commerciale già caricato** (`npm run commerciale`): stand ed espositori si controllano lì.

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run contatti
node contatti/carica.mjs --senza-salvare     # fa tutto e annulla alla fine (per provare)
```

Il nome del file deve essere `contatti_stand_2025.csv`. Nel 2026 non si raccolgono contatti (risposta N7 del cliente).
Si può lanciare quando si vuole, anche due volte di fila: lo stato finale è lo stesso.

## Le regole

| Regola | Cosa | Trattamento | Righe |
|---|---|---|---|
| Q-CON-01 | «File storico»: non vale più dal 16/11 | `attiva` = falso in `qualita.regola` | 0 |
| Q-CON-02 | `consenso_marketing` diverso da `SI` | quarantena, motivo «Nessun consenso» | 9 |
| Q-CON-03 | `fascia_eta` = `14-17` | quarantena, motivo «Fascia 14–17» | 14 |
| Q-CON-04 | stessa e-mail in più righe | resta nel pulito; il primo contatto in ordine di tempo ha `primo_contatto_in_fiera` = sì, gli altri no | 38 righe di 19 indirizzi: 37 nel pulito (18 con «no»), 1 in quarantena |
| Q-CON-05 | stessa e-mail in più righe utilizzabili dello stesso espositore (risposta del cliente del 26/11) | quarantena: vale solo il primo contatto; presso espositori diversi valgono tutti | 0 |

Il primo contatto di una persona è il suo primo contatto **utilizzabile** in ordine di tempo; a parità di minuto, la
riga che viene prima nel file (nel file del cliente non succede). Il bilancio: 1.707 = 1.684 nel pulito + 23 in
quarantena; 1.666 persone diverse (`primo_contatto_in_fiera` = sì).

Il costo per contatto conta le righe, per stand e per la fiera: 1.684 contatti, uno per indirizzo e per espositore
(risposta del cliente del 26/11, che supera la decisione del 16/11, §7: allora il totale della fiera erano le 1.666
persone diverse). Le persone diverse restano in `primo_contatto_in_fiera`, come informazione.

## Come si prova

```
npm run contatti:prova                  # i controlli sui dati già caricati (sola lettura)
npm run contatti:prova -- --tutto       # più: difetti rimessi, rilancio, righe inventate su una copia
```

La prova ricalcola dal CSV, con un codice a parte, il grezzo, il pulito, la quarantena e i contatori, e cerca le e-mail
del file in **tutte** le colonne di testo del database (le tiene in memoria e non le stampa mai). Le righe inventate
della copia usano un indirizzo `@esempio.invalid`, mai uno del file. **Mai `--tutto` sul database condiviso.**

```sql
SELECT count(*) FROM grezzo.contatti_2025;                                           -- 1707
SELECT count(*), count(*) FILTER (WHERE primo_contatto_in_fiera) FROM pulito.contatto; -- 1684 e 1666
SELECT codice_regola, count(*) FROM quarantena.riga_quarantena
 WHERE fonte = 'contatti_2025' GROUP BY 1 ORDER BY 1;                               -- Q-CON-02 9, Q-CON-03 14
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

4. **L'ordine è biglietteria → tornelli → commerciale → visite → contatti**: i contatti controllano stand ed espositori
   nel commerciale già caricato. Prima `--senza-salvare`, poi il caricamento:

   ```
   node contatti/carica.mjs --senza-salvare
   npm run contatti
   npm run contatti:prova
   ```

5. **Mai `--tutto`.** Durante la prova cambia il database (difetti rimessi, righe inventate su una copia) e chi lo usa
   vede numeri sbagliati; se si interrompe a metà, restano. Sul database condiviso solo `npm run contatti:prova`, che
   legge e basta.
6. **Tornare al Docker locale:** `cp db/.env.docker-locale db/.env` e togli `PGSSLMODE` (`Remove-Item Env:PGSSLMODE`
   in PowerShell, `unset PGSSLMODE` in bash, o chiudi il terminale): il Docker locale non ha la connessione cifrata e con
   `require` il collegamento non riesce («The server does not support SSL connections»).

## Cosa c'è qui dentro

| File | Cosa fa |
|---|---|
| `carica.mjs` | Legge il CSV, ricava in memoria i tre sì/no dall'e-mail e la toglie, scrive il grezzo senza e-mail, esegue i file SQL in ordine, controlla che nessuna riga si perda e che non ci sia nessun «@», e conferma (o annulla) |
| `sql/01-prepara.sql` | Mette le righe in una tabella di lavoro con l'istante in ora italiana e i tre sì/no |
| `sql/02-regole.sql` | Applica Q-CON-02…05 |
| `sql/03-scrivi.sql` | Scrive pulito, quarantena (senza e-mail) e contatori |
| `prova.mjs` | La prova (sopra) |

## Limiti noti

- Una riga che non si legge, fuori dai giorni dell'edizione, con un `id_contatto` ripetuto, uno stand o un espositore
  sconosciuti, o con l'e-mail vuota ferma il caricamento: nessuna regola Q-CON dice come trattarla (nel file del cliente
  non ce n'è nessuna).
- Il lettore non gestisce le virgolette e vuole UTF-8.
- «Utilizzabile» è una nostra definizione che il cliente deve ancora confermare (`docs/decisioni/2026-11-08-esito-sal1.md`).
