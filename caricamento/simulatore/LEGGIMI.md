# Simulatore (M7 - T5)

Rilegge una giornata della fiera 2025 dal pulito e la manda all'API come se arrivasse in diretta, a 1×, 2× o 5×, così
cruscotto, portale e Power BI hanno numeri veri prima dell'edizione. Cosa fa, come è stato provato e cosa resta aperto:
`docs/lavoro-svolto/M7/simulatore.md`.

- **Ingressi:** le letture di `pulito.ingresso` del giorno (`fonte = tornelli_2025`, `origine = reale`) vanno a
  `POST /api/ingressi` in ordine di tempo, a blocchi di al massimo 1.000, con `origine = simulatore` e
  `id_evento = S-T25-<riga del file>`. Rilanciando lo stesso intervallo le letture finiscono in «già viste»: i numeri
  non cambiano.
- **Visite:** i conteggi orari di `pulito.visita_oraria` (edizione 2025, `origine = reale`: la riga da 912 è in
  quarantena e non c'è) diventano altrettante scansioni distribuite in parti uguali dentro l'ora, a `POST /api/visite`,
  anonime e con `origine = simulatore`. L'API non accetta un'ora: ogni visita prende l'ora del server, finisce nel giorno
  di oggi e nell'edizione più vicina (la 2026). Una chiamata per visita: l'API non ha i blocchi per le visite.

## Cosa serve

- Node.js 20.12 o successivo e le librerie del progetto (`npm install` nella cartella `caricamento/`): nessuna nuova.
- Il database con i tornelli e le visite 2025 caricati (`npm run tornelli`, `npm run visite`) e le migrazioni fino a
  `V020`. Il simulatore lo legge con le credenziali di `db/.env` (o dell'ambiente, che vince), come gli adattatori.
- L'API accesa (`bash api/arcade/avvia.sh`) e, nell'ambiente:

| Variabile | Cosa |
|---|---|
| `ARCADE_API_URL` | indirizzo dell'API; se manca `http://localhost:8080` |
| `ARCADE_CHIAVE_VARCHI` | la chiave di `POST /api/ingressi` (quella che `avvia.sh` scrive o prende dall'ambiente) |

La chiave e le password si danno solo dall'ambiente: mai in un file del repository o in un comando scritto nei documenti.

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run simulatore -- --giorno=2025-12-20 --velocita=5 --da=13:00 --a=13:30
```

| Opzione | Valori | Se manca |
|---|---|---|
| `--giorno` | `2025-12-19`, `2025-12-20`, `2025-12-21` | obbligatoria |
| `--velocita` | `1`, `2`, `5` | `1` |
| `--da`, `--a` | ora italiana `HH:MM`; si manda quello che sta in `[da, a)` | `09:00` e `19:00`: il giorno intero, comprese le visite delle 18:00 |
| `--stand=P1-A12` | solo le visite di quello stand | tutti gli stand |
| `--senza-visite`, `--senza-ingressi` | manda solo una delle due cose | tutte e due |
| `--non-locale` | serve se l'API o il database non sono su questo computer (Azure) | il simulatore si ferma |

Il tempo della fiera corre `velocita` volte più veloce: un'ora a 5× dura 12 minuti, il giorno intero (10 ore) 2 ore.
Ogni secondo vero si manda quello che nel tempo della fiera è già successo; ogni 10 minuti della fiera stampa una riga
con le letture accettate, già viste e scartate e le visite registrate. Si ferma con Ctrl+C: quello che è partito resta.

### Il blocco delle visite

Le visite non hanno un identificatore e prendono l'ora del server: rimandarle le conterebbe due volte. Per questo,
prima di partire, il simulatore conta in `pulito.visita` le visite con `origine = simulatore` di oggi. Se ce n'è almeno
una **salta le visite** e scrive:

```
Le visite non partono: visite simulate già presenti oggi: lancia --azzera prima di rimandarle (oggi ce ne sono N).
```

Gli ingressi vanno avanti lo stesso: quelli non raddoppiano. Per rimandare le visite: `--azzera`, poi di nuovo il
simulatore.

## Come si cancellano gli eventi simulati

```
npm run simulatore -- --azzera --senza-salvare   # dice cosa toglierebbe, non cancella niente
npm run simulatore -- --azzera                   # cancella
```

Si collega al database come amministratore (`ruolo_api` non può cancellare) e lavora in una sola transazione, con lo
stesso avviso che l'API prende per ogni blocco di letture. Toglie solo:

| Tabella | Righe |
|---|---|
| `pulito.ingresso` | `fonte = 'api' AND origine = 'simulatore' AND id_evento LIKE 'S-%'` |
| `grezzo.ingressi_api` | `origine = 'simulatore' AND id_evento LIKE 'S-%'` |
| `pulito.visita` | `origine = 'simulatore'` e nate da una chiamata simulata di `grezzo.visite_api` |
| `grezzo.visite_api` | `origine = 'simulatore'` |
| `quarantena.riga_quarantena` | le righe di quelle chiamate (`tabella_grezza` e `riga_grezza`), se ce ne sono |

**`pulito.visita_oraria` non si tocca:** i suoi conteggi con `origine = simulatore` sono i dati demo di M8 - T11.
Nessuna istruzione la nomina, e prima e dopo le cancellazioni il comando conta, nella stessa transazione: le righe e le
scansioni di `pulito.visita_oraria` (tutte e quelle demo), le letture e le visite reali, le letture simulate senza `S-`
(per esempio quelle mandate a mano nelle prove di M7 - T4), il grezzo non simulato e la quarantena delle altre fonti. Se
un numero cambia, annulla tutto e dice quale; se resta una lettura `S-` o una visita simulata, annulla lo stesso.

## Su Azure

Solo dopo `V019`, `V020` e la pubblicazione dell'API del 27/11, e solo con il sì del team. Servono `--non-locale`,
`ARCADE_API_URL` con l'indirizzo dell'App Service, la chiave dei varchi di Azure e, per leggere il pulito e per
azzerare, il database di Azure nell'ambiente (`DB_HOST`, `DB_NOME`, `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE`,
`DB_SSL=true`): la password solo dall'ambiente. A prove finite, `--azzera --non-locale`.

## Come si prova

```
npm run simulatore:prova                 # opzioni, tempi, letture e visite che si manderebbero (sola lettura)
npm run simulatore:prova -- --tutto      # più l'azzeramento su una copia del database, poi cancellata
```

Con `--tutto` la prova copia il database (`CREATE DATABASE … TEMPLATE`): nessuno deve essere collegato a quello di
partenza, quindi l'API va fermata o fatta girare su un'altra copia (`ARCADE_DB_BASE=nome bash avvia.sh`). Sulla copia
mette letture `S-`, una lettura simulata senza `S-`, visite simulate di oggi, righe di quarantena, una lettura e una
visita vere dall'API (la lettura con `id_evento = S-REALE-1`) e un conteggio demo in `pulito.visita_oraria`; controlla il
blocco delle visite, `--senza-salvare`, l'azzeramento, e rimette cinque difetti (una `DELETE` anche su
`pulito.visita_oraria`, una senza la condizione `S-`, una che prende letture vere, una con il solo prefisso senza
l'origine, una che manca): l'azzeramento li deve fermare tutti.

Il rilancio, il confronto con la vista e le visite di `P1-A12` si provano con l'API accesa: i comandi e i numeri sono in
`docs/lavoro-svolto/M7/simulatore.md`.
