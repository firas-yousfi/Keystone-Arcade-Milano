# M7 - T5 · Simulatore

Autore: Vincenzo Angellotti (BID) · fatto il 28/11/2026 (entro 30/11) · ramo `m7-t5-simulatore`

Uno strumento da riga di comando, in Node come gli adattatori, che rilegge una giornata della fiera 2025 dal pulito e la
manda all'API come se arrivasse in diretta, a 1×, 2× o 5×: le letture dei varchi a `POST /api/ingressi` e le visite agli
stand a `POST /api/visite`, sempre con `origine = simulatore`. Ha anche il comando che cancella gli eventi simulati.
Nessuna migrazione, nessun cambiamento all'API né al contratto. Comandi esatti: `caricamento/simulatore/LEGGIMI.md`.

## 1. Cosa ho fatto

| File | Cosa |
|---|---|
| `caricamento/simulatore/simula.mjs` | Il simulatore e `--azzera` |
| `caricamento/simulatore/prova.mjs` | La prova automatica (`npm run simulatore:prova`, con `-- --tutto` anche l'azzeramento su una copia) |
| `caricamento/simulatore/LEGGIMI.md` | Opzioni, blocco delle visite, azzeramento, Azure, prova |
| `caricamento/package.json` | I comandi `simulatore` e `simulatore:prova`. Nessuna libreria nuova (`pg` c'era, `fetch` è di Node) |

### Ingressi

- **Da dove:** `pulito.ingresso` del giorno, `fonte = tornelli_2025`, `origine = reale`. Per il 20/12 sono 21.809 letture,
  84 rifiutate dal varco (si mandano come `KO`). Le 14 letture del file con un codice sconosciuto sono in quarantena e non
  si rimandano: sul 2025 il cambiamento di `V020` (un passaggio accettato senza biglietto conta) non sposta niente.
- **Come:** in ordine di tempo, con l'istante vero del 2025 in ora italiana (`2025-12-20T13:00:05.000+01:00`). Ogni
  secondo vero si manda quello che nel tempo della fiera è già successo, in un blocco di al massimo 1.000 letture: mai
  una chiamata per lettura.
- **Identificatore stabile:** `id_evento = S-T25-<riga del file>` (`pulito.ingresso.riga_grezza`). Il prefisso `S-` è
  quello chiesto dalla Novità del 23/11, punto 3; rimandando lo stesso intervallo l'API conta le letture in «già viste».

### Visite

- **Da dove:** `pulito.visita_oraria`, edizione 2025, `origine = reale`. La riga da 912 è in quarantena e qui non c'è
  (il massimo è 177); i conteggi demo di M8 - T11 (`origine = simulatore`) non si leggono.
- **Come:** ogni conteggio orario diventa altrettante visite, distribuite in parti uguali dentro l'ora (la i-esima a metà
  del suo spicchio: lo stesso conteggio dà sempre gli stessi istanti), sullo stesso orologio degli ingressi. Si manda solo
  quello che sta in `[da, a)`: dalle 12:00 alle 12:30 sono 45 delle 90 visite di P1-A12.
- **Anonime e con l'ora del server** (Correzione del 26/11 sera): niente codice del biglietto, `scansionato_da = stand`.
  `POST /api/visite` non accetta un'ora, quindi ogni visita finisce nel giorno di oggi e nell'edizione più vicina, la
  2026. Una chiamata per visita, fino a 8 insieme: l'API non ha i blocchi per le visite.
- **Blocco del rilancio** (scelta di Vincenzo del 28/11, strada B): prima di partire il simulatore conta in `pulito.visita`
  le visite con `origine = simulatore` di oggi; se ce n'è almeno una salta le visite e scrive «visite simulate già
  presenti oggi: lancia --azzera prima di rimandarle». Gli ingressi vanno avanti: quelli non raddoppiano.

## 2. Le opzioni

| Opzione | Valori | Se manca |
|---|---|---|
| `--giorno` | `2025-12-19`, `2025-12-20`, `2025-12-21` | obbligatoria |
| `--velocita` | `1`, `2`, `5` | `1` |
| `--da`, `--a` | ora italiana `HH:MM`, intervallo `[da, a)` | `09:00` e `19:00` |
| `--stand=P1-A12` | solo le visite di quello stand | tutti |
| `--senza-visite`, `--senza-ingressi` | una sola delle due cose | tutte e due |
| `--azzera` (con `--senza-salvare`: conta e annulla) | cancella gli eventi simulati | — |
| `--non-locale` | per un'API o un database che non sono su questo computer | si ferma |

Dall'ambiente: `ARCADE_API_URL` (predefinito `http://localhost:8080`) e `ARCADE_CHIAVE_VARCHI`; il database è quello di
`caricamento/comune/database.mjs` (`db/.env` o l'ambiente). Le chiavi e le password solo dall'ambiente.

Esempi, dalla cartella `caricamento/`:

```
npm run simulatore -- --giorno=2025-12-20 --velocita=5 --da=13:00 --a=13:30
npm run simulatore -- --giorno=2025-12-20 --velocita=5
npm run simulatore -- --giorno=2025-12-20 --velocita=5 --da=12:00 --a=13:00 --stand=P1-A12 --senza-ingressi
npm run simulatore -- --azzera --senza-salvare
npm run simulatore -- --azzera
```

## 3. Come si cancellano gli eventi simulati

`--azzera` si collega come amministratore del database (`ruolo_api` non può cancellare) e lavora in una sola transazione,
con lo stesso avviso che l'API prende per ogni blocco di letture. Le uniche istruzioni che cancellano sono in
`AZZERAMENTO`, in `simula.mjs`:

| Tabella | Condizione |
|---|---|
| `quarantena.riga_quarantena` | righe di `grezzo.ingressi_api` o `grezzo.visite_api` che sono chiamate del simulatore (di solito nessuna) |
| `pulito.ingresso` | `fonte = 'api' AND origine = 'simulatore' AND id_evento LIKE 'S-%'` |
| `grezzo.ingressi_api` | `origine = 'simulatore' AND id_evento LIKE 'S-%'` |
| `pulito.visita` | `origine = 'simulatore'` e nata da una chiamata simulata di `grezzo.visite_api` |
| `grezzo.visite_api` | `origine = 'simulatore'` |

**Perché i conteggi demo di `pulito.visita_oraria` non si toccano:**

1. Nessuna istruzione nomina `pulito.visita_oraria`.
2. Nella stessa transazione, prima e dopo le cancellazioni, il comando conta quello che non deve cambiare (`NON_SI_TOCCA`):
   righe e scansioni di `pulito.visita_oraria`, tutte e quelle con `origine = simulatore`; letture e visite reali; il
   grezzo non simulato; le letture simulate senza `S-`; la quarantena delle altre fonti. Le condizioni sono scritte a
   parte, non copiate dalle `DELETE`. Se un numero cambia, annulla tutto e dice quale.
3. Dopo, controlla che non resti nessuna lettura `S-` simulata e nessuna visita simulata; se ne resta una, annulla.
4. La prova rimette cinque difetti (sezione 4) e l'azzeramento li ferma tutti.

## 4. Come l'ho provato

In locale, PostgreSQL in Docker. Il database di sviluppo `arcade` non aveva `V019`–`V021`: non l'ho toccato. Ho lavorato
su una copia, `arcade_sim` (`CREATE DATABASE … TEMPLATE arcade`), con `V019`, `V020` e `V021` applicate e i dati demo
(`npm run demo`: 6 utenti, C2026-9001 e C2026-9002, 54 conteggi demo in `pulito.visita_oraria`), come su Azure. L'API
girava su quella copia (`ARCADE_DB_BASE=arcade_sim bash avvia.sh`).

### Prova automatica

`DB_NOME=arcade_sim npm run simulatore:prova -- --tutto`: **30 controlli su 30 riusciti** (ultimo lancio
del 28/11, con l'API spenta). Senza API:

- opzioni e rifiuti; un'ora a 5× = 12 minuti; istanti in ora italiana;
- le letture del 20/12 sono quelle del pulito (21.809, 84 `KO`), in ordine, con `id_evento` unici e uguali a ogni lettura;
  330 fra le 13:00 e le 13:30; nessuna fuori dalle 09:00–19:00;
- visite: 90 per P1-A12 alle 12:00 del 20/12, 412 nel giorno; 35.301 nel 2025, la riga da 912 assente;
- **azzeramento su una copia della copia**, poi cancellata, con 50 letture `S-`, una lettura simulata senza `S-`, 4
  chiamate di visita simulate (3 nel pulito), 2 righe di quarantena, una lettura vera dall'API con `id_evento = S-REALE-1`
  e origine vuota, una visita vera e un conteggio demo in più: il blocco delle visite scatta; `--senza-salvare` non
  cancella; tolti esattamente gli eventi simulati; restano `pulito.visita_oraria` (righe, scansioni, demo), la lettura
  senza `S-`, la lettura vera `S-REALE-1`, la visita vera, le presenze 2025 (54.619);
- **difetti rimessi**, uno alla volta: una `DELETE` anche su `pulito.visita_oraria`; la `DELETE` delle letture senza la
  condizione `S-`; una che prende anche le letture vere del 20/12; quella del grezzo con il solo prefisso, senza l'origine;
  la `DELETE` del grezzo che manca. Ogni volta l'azzeramento si ferma, nomina il conto sbagliato e non resta niente.

### Con l'API

| Prova | Atteso | Trovato |
|---|---|---|
| Base, `GET /api/presenze?giorno=2025-12-20` (`reale`) | 19.243 alle 13:30, 7.544 alle 10 | 19.243 alle 13:30; 7.544 alle 10:00 |
| 13:00–13:30 a 5× | 6 minuti | 6 min 0 s; 330 letture in 212 blocchi, tutte accettate; 1.269 visite registrate, edizione 2026, giorno 28/11/2026 |
| Lo stesso intervallo rilanciato | numeri uguali | 330 «già viste», 0 accettate; visite saltate con il messaggio (1.269 già presenti); risposta `simulatore` identica byte per byte; nel pulito ancora 330 letture `S-` e 1.269 visite |
| `--azzera --senza-salvare`, poi `--azzera` | solo eventi simulati | 330 letture dal pulito e 660 dal grezzo (il grezzo tiene anche le chiamate rilanciate), 1.269 visite e 1.269 chiamate; `visita_oraria` 2.504 righe e 37.132 scansioni, 54 demo, prima e dopo; quarantena delle altre fonti 105; poi `simulatore` dà «Nessun dato» |
| P1-A12, 12:00–13:00 a 5×, solo visite | 90 visite in circa 12 minuti | **90** in **12 min 0 s**, registrate con l'ora del server (dalle 21:20 alle 21:32 del 28/11); poi azzerate |
| Giorno intero del 20/12 a 5× | 2 ore; presenze a 13:30 come la vista (circa 19.200), picco in un'ora 7.544 | **120 min 0 s**; 21.809 letture in 4.160 blocchi, tutte accettate, 0 scartate; 14.371 visite registrate, 0 rifiutate (412 su P1-A12). `simulatore`: picco **19.243 alle 13:30**, picco in un'ora **7.544 alle 10:00**, come `reale`. In `kpi.presenze_stimate` le curve `reale` e `simulatore` coincidono in tutti i 363 punti del giorno |
| Presenti per padiglione | quelli della vista all'istante mostrato | P1 1.449, P2 413, P3 207: l'API, per il simulatore, li mostra all'ultima lettura arrivata (17:29:53, punto delle 17:30), non al picco come per un giorno passato `reale`; la vista dà gli stessi numeri alle 17:30 per tutte e due le origini |
| Dati veri dopo il giorno intero | `reale` uguale a prima; 54.619 nel 2025 | risposta `reale` identica byte per byte a quella di partenza; `kpi.presenze_giornaliere` 2025: 54.619 |
| Azzeramento dopo il giorno intero | solo eventi simulati | 21.809 letture (pulito e grezzo), 14.371 visite e 14.371 chiamate, quarantena 0; `visita_oraria` 2.504 righe, 37.132 scansioni, 54 demo, prima e dopo; letture reali 102.746 e quarantena delle altre fonti 105 invariate; `reale` ancora identica, `simulatore` dà «Nessun dato» |

### Quali portali vedrebbero le visite simulate

Il portale (`GET /api/espositori/me/visite`) legge `pulito.visite_per_ora`, che comprende anche `pulito.visita`; e se
l'espositore ha un contratto 2026 non annullato né disdetto su uno stand con visite 2026, si apre sul 2026. Le visite
simulate finiscono nel 2026 sullo stand vero del 2025. Le vedrebbe, finché non si azzera, l'espositore che ha **un
contratto 2026 non annullato né disdetto su uno stand che ha visite nel 2025**, firmato o no.

- **In locale:** nessuno. I soli contratti 2026 sono i dimostrativi C2026-9001 (P1-Z91) e C2026-9002 (P1-Z92), stand
  senza visite nel 2025: il simulatore non ci manda niente.
<!-- solo team -->
- **Su Azure:** da controllare prima di lanciarlo, in sola lettura (C2026-9004 c'è solo là, e restano i contratti di prova
  di M4). La domanda:

```
SELECT c.id_contratto, c.codice_stand, c.stato
  FROM commerciale.contratto c
 WHERE c.edizione = 2026 AND c.stato NOT IN ('annullato', 'disdetto')
   AND EXISTS (SELECT 1 FROM pulito.visita_oraria v
                WHERE v.codice_stand = c.codice_stand AND v.edizione = 2025 AND v.origine = 'reale');
```
<!-- fine solo team -->

## 5. Cosa ho deciso

1. **Gli ingressi si rileggono dal pulito**, non dal file: sono già passati per le regole di M2 - T7 (UTC, doppie letture,
   rifiuti) e la task lo chiede per le visite. Le doppie letture e i rientri si rimandano: l'API li riconosce di nuovo.
2. **L'intervallo predefinito è 09:00–19:00**, non 09:00–18:00: i conteggi delle visite hanno l'ora delle 18:00 e la
   chiusura di `kpi.parametro` è alle 19:00. A 5× il giorno intero dura 2 ore, non 108 minuti. Le letture del 20/12
   stanno tutte dentro.
3. **Visite in parti uguali dentro l'ora**, senza caso: stessi istanti a ogni lancio e un conto esatto per intervallo.
4. **Il blocco del rilancio delle visite** (sezione 1), scelto da Vincenzo il 28/11 al posto di un marcatore nel campo
   `codice_giorno` (avrebbe usato un campo del contratto per un altro scopo).
5. **`--non-locale` obbligatorio** per un'API o un database fuori da questo computer: la task dice di non puntare alla
   produzione senza dirlo.
6. **L'azzeramento toglie anche le righe di quarantena** delle chiamate simulate: sono eventi del simulatore, e una
   lettura simulata in quarantena resterebbe nella coda delle anomalie. Sul 2025 non ce ne sono.

## 6. Cosa resta aperto

1. **Azure.** Non è ancora stato lanciato sull'ambiente pubblicato: si fa nella prova «durante» (M8 - T7).<!-- solo team --> Lanciarlo
   solo con il sì di Vincenzo: prima la domanda della sezione 4 sui portali, poi la prova, poi `--azzera --non-locale`.
   Servono la chiave dei varchi di Azure e l'amministratore del database, solo dall'ambiente.<!-- fine solo team -->
2. **Le visite simulate stanno nel 2026 con la data di oggi.** Il portale le mostra come visite del 2026, non del
   20/12/2025; finché non si azzera, gli espositori della sezione 4 le vedono. Per vederle «all'ora giusta» servirebbe
   un'ora nella chiamata, cioè cambiare il contratto: non l'ho fatto.
3. **Il grezzo dei rilanci.** Ogni rilancio aggiunge le chiamate a `grezzo.ingressi_api` (copia fedele di quello che
   arriva): l'azzeramento le toglie.
<!-- solo team -->
4. Questa task finisce dopo il congelamento del 27/11: la dichiara M8 - T3 (Novità del 23/11, punto 5).
<!-- fine solo team -->
