# Rapporto di qualità dei dati (M2 - T16)

Genera `docs/lavoro-svolto/M2/rapporto-qualita.md` dalle viste del database: per ogni fonte e regola quante righe sono
state lette, corrette, mandate in quarantena o escluse, prima e dopo la pulizia; le segnalazioni contate a parte; le
anomalie ancora da gestire; i rinnovi. Il rapporto non si compila a mano. Cosa c'è dietro e come è stato provato: lo
stesso `docs/lavoro-svolto/M2/rapporto-qualita.md` (le parti scritte a mano) e `docs/lavoro-svolto/M2/vista-rinnovi.md`.

## Cosa serve

- Node.js 20.12 o successivo (provato con 24.21.0) e le librerie di `caricamento/` (`npm ci`).
- Il database con le migrazioni fino a **V013**, che crea le viste `qualita.riepilogo_fonti`, `qualita.rapporto` e
  `kpi.rinnovi` (`db/LEGGIMI.md`).
- Tutte le fonti caricate, in quest'ordine: `npm run biglietteria`, `npm run tornelli`, `npm run commerciale`,
  `npm run visite`, `npm run contatti`. Il rapporto mostra quello che c'è: una fonte non caricata risulta a zero.

## Come si lancia

Il comando della task, dalla cartella del repository (Git Bash):

```
node caricamento/qualita/rapporto.mjs                        # rigenera docs/lavoro-svolto/M2/rapporto-qualita.md
git diff --stat docs/lavoro-svolto/M2/rapporto-qualita.md    # un secondo lancio non cambia niente
```

Oppure dalla cartella `caricamento/`:

```
npm run rapporto
node qualita/rapporto.mjs --controlla     # non scrive: esce con 1 se il file non è aggiornato
```

Lo script riscrive **solo** il blocco fra i due segni `INIZIO RAPPORTO GENERATO` e `FINE RAPPORTO GENERATO`: il testo
scritto a mano sopra e sotto resta. Il blocco dipende solo dai dati: niente date di calcolo, niente nomi, e-mail o
contenuto delle righe. Per questo due lanci di fila danno lo stesso file.

## Come si prova

```
npm run rapporto:prova                  # i controlli sul database (sola lettura)
npm run rapporto:prova -- --tutto       # più i difetti rimessi su una copia del database (solo Docker locale)
```

La prova controlla i numeri del «Fatto quando» (aggiornati, vedi il rapporto), che per ogni fonte grezzo = pulito +
quarantena, i rinnovi, che il rapporto nel repository sia quello che esce dai dati, che due generazioni diano lo
stesso testo e che nel rapporto non ci sia nessuna e-mail e nessun nome dell'anagrafica.

Con `--tutto` crea una copia del database (`CREATE DATABASE arcade_prova_rapporto TEMPLATE …`) e ci rimette due difetti,
ognuno in una transazione annullata: una riga tolta dalla quarantena e un `rinnovo` cambiato. La prova e il rapporto se
ne devono accorgere. Alla fine la copia si cancella e la prova controlla che il database vero non sia cambiato.
**`--tutto` si rifiuta di partire se `db/.env` punta a un database che non è il Docker locale.** Sul database condiviso
si lancia solo `npm run rapporto:prova`, che legge e basta.

## Le viste (V013)

| Vista | Cosa dice |
|---|---|
| `qualita.riepilogo_fonti` | Per ogni fonte: righe grezze (prima), pulite (dopo), in quarantena, voci di quarantena, escluse, da gestire, e `torna` (grezzo = pulito + quarantena) |
| `qualita.rapporto` | Per ogni fonte e regola: righe viste, corrette e in quarantena (i contatori degli adattatori), le voci di quarantena per stato, il prima e il dopo. `contata` falso: l'adattatore non scrive il contatore di quella regola |
| `kpi.rinnovi` | Per ogni espositore se è tornato, perso o nuovo fra due edizioni concluse, con il valore del contratto (`docs/lavoro-svolto/M2/vista-rinnovi.md`) |

Per il commerciale la quarantena tocca una parte del contratto (l'acconto), non la riga intera: i contratti restano
tutti nel pulito e le parti in quarantena si contano nella riga «pagamenti» (due per contratto). Nel pulito del
commerciale si contano solo le righe che vengono dal file: i contratti venduti dal sistema non entrano nel bilancio.

## Cosa c'è qui dentro

| File | Cosa fa |
|---|---|
| `rapporto.mjs` | Legge le tre viste e la coda della quarantena, scrive il blocco del rapporto |
| `prova.mjs` | La prova (sopra) |

## Limiti noti

- Il rapporto somma i contatori che scrivono gli adattatori (`qualita.conteggio_regola`). Il commerciale non scrive i
  contatori di 11 regole Q-COM: nel rapporto compaiono come «non contata».
- «Viste» non vuol dire la stessa cosa per tutti gli adattatori: per Q-COM-10 e Q-COM-12 il commerciale conta tutti i
  198 contratti controllati, gli altri contano le righe a cui la regola si applica.
