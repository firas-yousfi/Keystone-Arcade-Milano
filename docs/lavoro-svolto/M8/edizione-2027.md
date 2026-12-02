# Edizione 2027 e listino 2027, provvisori (M8 - T8)

Il rinnovo (M4 - T5, M5 - T3) ha bisogno nel database dell'edizione 2027 e del suo listino. Il 23/11/2026 non c'erano: `GET /api/stand?edizione=2027` rispondeva 404 e il pulsante «Rinnova» restava spento. Li ho caricati io, come dati provvisori, con la nota del 21/11 di M8 - T8 (decisione di Firas, `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`). Nessuna modifica allo schema.

## Cosa ho fatto

Uno script, `caricamento/edizione-2027/carica.mjs` (il suo `LEGGIMI.md` dice come si lancia). Fa due cose in una sola transazione:

- scrive una riga in `pulito.edizione` per il 2027;
- copia le voci di `commerciale.voce_listino` del 2026 con `edizione = 2027`: 20 voci, con i prezzi del 2026.

È rilanciabile: la seconda volta non cambia niente e non sovrascrive mai quello che c'è già (un'edizione 2027 con le date confermate resta com'è, una voce 2027 con il prezzo cambiato resta com'è). Ha `--stato` (mostra senza cambiare) e `--senza-salvare` (fa tutto e annulla).

Per lanciarlo su Azure ho aggiunto a `caricamento/comune/database.mjs` la variabile `DB_SSL` (`true` cifra la connessione, `senza-verifica` la cifra senza controllare il certificato). Senza la variabile non cambia niente per gli altri adattatori.

## Cosa ho deciso (assunzioni, da confermare con il cliente)

| Dato | Valore del 2027 | Perché |
|---|---|---|
| Giorni | 17, 18 e 19 dicembre 2027 | venerdì–domenica come il 2026 (18–20/12/2026) |
| `date_confermate` | falso | le date non sono del cliente |
| `data_limite_vendite` | 2/12/2027 | quindici giorni prima dell'apertura, come nel 2026 (3/12 per l'apertura del 18/12) |
| `scadenza_prelazione` | 31/3/2027 | provvisoria, chiesta da M4 - T5 (la domanda 5 al cliente è ancora aperta); l'API la dà in `leggiListino` e l'app e il flusso la leggono da lì. Nel 2026 è vuota |
| Validità del preventivo, soglie, aliquota IVA | quelle del 2026 (30 giorni, 0,10, 0,90, 0,22) | copiate dall'edizione 2026 |
| Listino | le 20 voci del 2026, prezzi del 2026 | provvisorio; le sponsorizzazioni portano anche la disponibilità del 2026 |

Gli stand non si copiano: la tabella ha già `attivo_dal` e un'edizione ha gli stand con `attivo_dal` non dopo quell'anno, quindi nel 2027 compaiono tutti (nell'elenco che ho guardato i primi erano liberi, perché non ci sono contratti 2027).

## Come l'ho provato

- **Prova dello script** (`node edizione-2027/prova.mjs`), su una copia del database con i dati veri: **TUTTE LE PROVE SONO RIUSCITE** (14 controlli). Tra questi: a secco non scrive niente; l'edizione ha le date e la data limite attese; le voci del 2027 sono uguali a quelle del 2026 in ogni colonna; il 2026, i contratti e gli stand non cambiano; il rilancio dà gli stessi numeri; un prezzo cambiato nel 2027 non viene sovrascritto; con le date confermate l'edizione non si tocca; alla fine il database è com'era.
- **Difetto messo apposta**: ho cambiato `DO NOTHING` in `DO UPDATE` sulle voci: la prova è fallita (2 controlli: rilancio e prezzo). Rimesso il file, torna tutta verde.
- **Con l'API** (Alessio, sul suo database locale con l'API in Docker): `GET /api/listino?edizione=2027` risponde con le date provvisorie, la data limite del 2/12/2027 e i prezzi del 2026; `GET /api/stand?edizione=2027` risponde con gli stand liberi.
- **Su Azure** (23/11/2026, da Cloud Shell, con `DB_SSL=true`): `--stato` prima: nessuna edizione 2027 e 20 voci nel 2026; poi lo script: 20 voci nuove; `--stato` dopo: l'edizione 2027 con le date provvisorie e 20 voci, il 2026 invariato.

## Cosa resta aperto

- **Date e prezzi sono provvisori**: vanno confermati con il cliente. Quando le date saranno certe: aggiornare la riga e mettere `date_confermate` a vero; quando ci sarà il listino 2027, cambiare i prezzi (lo script non li sovrascrive).
- **Provato dopo**: `POST /api/preventivi` per il 2027 è stato provato il 28/11 e il 2/12 (`prova-prima.md`, `prova-dopo.md`): il preventivo di rinnovo si crea e il listino ricaricato dalla pagina Gestione vale. Il 23/11 avevo controllato il database, non l'API su Azure.
- **Confermata dal cliente il 26/11** (punto 5 di `risposte-del-cliente-2026-11-26.md`): la scadenza della prelazione (31/3/2027) non è più provvisoria. Cosa era successo il 24/11: va confermata con il cliente (domanda 5, ancora aperta). All'inizio l'avevo lasciata vuota, come nel 2026, ritenendo che fosse una variabile dell'app: era un errore mio, la decisione del 21/11 (corretta il 23/11) e il codice dell'API (`RepositoryListino`) la vogliono nel database. L'ho scritta su Azure il 24/11/2026 con un `UPDATE` (risposta `UPDATE 1`) e ho aggiornato lo script, che altrimenti al rilancio l'avrebbe rimessa a vuota.
- La prelazione 2027 (`commerciale.prelazione`) non è stata toccata.
