# M6 - T1 · Collegamento e primo modello

Autore: Albert Buche Spinu (BAD). Data: 18/11/2026.

**In corso.** Collegamento, modello, pagina di prova e prove dei permessi sono fatti. Mancano i valori: sul database di Azure le viste ci sono, ma i dati non sono ancora caricati (Vincenzo per biglietteria e tornelli, Alessio per il commerciale). Quando ci sono, basta «Aggiorna» e il confronto con i valori attesi.

## Come mi collego

| | |
|---|---|
| Server | `arcade-keystone-pg.postgres.database.azure.com`, porta 5432 (Azure Database for PostgreSQL flexible server, Norway East, PostgreSQL 18.6, Burstable B1ms, 32 GiB; creato da Andrea Asselle il 18/11/2026) |
| Database | `arcade` |
| Utente | `ruolo_analisi` (sola lettura). La password non è nel file né nel repository: Power BI Desktop la salva solo sul computer di chi si collega |
| Modalità | Importazione |
| Crittografia | Attiva (TLS obbligatorio su Azure) |
| Power BI Desktop | 2.159.1231.0 64-bit (ottobre 2026) |
| Driver | Nessuna installazione: Npgsql è incluso in Power BI Desktop da dicembre 2019 (pagina ufficiale del connettore PostgreSQL di Power Query, consultata il 18/11/2026). Non è servito il sì di Firas |
| Parametri | `Server` e `Database` nel file: per cambiare database basta cambiare il loro valore |

## Firewall

Regole sul server al 18/11/2026: `ip-andrea` (194.116.118.44) e `ip-albert` (185.28.81.220). La rete della scuola esce su internet con più indirizzi: se Power BI non si collega, il primo controllo è l'IP mostrato nella pagina Networking del server. Da scuola `Test-NetConnection arcade-keystone-pg.postgres.database.azure.com -Port 5432` ha dato `TcpTestSucceeded : True`.

## Impostazioni del file

In «File corrente → Caricamento dati» sono spente: importazione delle relazioni dall'origine, rilevamento automatico delle relazioni, data/ora automatica. Le relazioni sono fatte a mano.

## Cosa legge e cosa non legge

Con `ruolo_analisi` lo strumento di navigazione mostra solo lo schema `kpi` con le quattro viste (`visitatori_unici`, `presenze_giornaliere`, `saturazione`, `ricavo_per_mq`), lo schema `public` vuoto e gli schemi di sistema (`information_schema`, `pg_catalog`). Gli schemi `pulito` e `commerciale` non compaiono. Il modello importa solo le quattro viste di `kpi`.

## Modello

- **Quattro query, una per vista**, con nomi in italiano: `Visitatori unici`, `Presenze giornaliere`, `Saturazione`, `Ricavo per mq`. Le colonne hanno il nome della vista. `edizione` è un numero intero in tutte e quattro.
- **`Edizioni` e `Padiglioni`** sono ricavate in Power Query dalla vista `kpi.saturazione` (riferimento alla query `Saturazione`, valori distinti; per i padiglioni è esclusa la riga `TUTTI`). Non leggono niente fuori dallo schema `kpi`.
- **Sette relazioni uno a molti**, direzione singola: `Edizioni[edizione]` verso le quattro viste; `Padiglioni[codice_padiglione]` verso `Presenze giornaliere`, `Saturazione` e `Ricavo per mq`.
- **Riepilogo:** «Somma» solo dove sommare è giusto (`presenze` e le colonne di `Visitatori unici`); «Non riepilogare» su `edizione`, su tutte le colonne di `Saturazione` e `Ricavo per mq` (frazioni e riga `TUTTI`, che sommata conterebbe tutto due volte).
- **Misure.** Prendono il valore della vista, non ricalcolano nessun KPI:
  - `Totale visitatori unici = SUM('Visitatori unici'[visitatori_unici])`
  - `Totale presenze = SUM('Presenze giornaliere'[presenze])` (la vista dice che il totale dell'edizione è la somma delle righe)
  - `Saturazione %` e `Ricavo per m²`: il valore del padiglione se è filtrato, altrimenti la riga `TUTTI` della vista.
- **Pagina «Prova valori»:** tabella con edizione e le quattro misure, accanto i valori attesi.

## Valori ottenuti

*Da completare quando i dati sono caricati.* Valori attesi: visitatori unici 41.434 (2024) e 49.441 (2025); presenze 45.670 e 54.619; saturazione 66,1% e 70,8%; ricavo per m² 159 € e 171 €.

## Come l'ho provato

1. **Collegamento:** da Power BI Desktop con `ruolo_analisi`, crittografia attiva: lo strumento di navigazione si apre.
2. **Cosa si vede:** solo le quattro viste di `kpi` (sopra).
3. **Tabelle non leggibili:** con un'istruzione SQL nel connettore, `SELECT * FROM pulito.biglietto LIMIT 1` dà `PostgreSQL: 42501: permission denied for schema pulito`; `SELECT * FROM commerciale.contratto LIMIT 1` dà `permission denied for schema commerciale`. Le due query di prova non sono rimaste nel file.
4. **Password non nel file:** cancellate le autorizzazioni in «Impostazioni origine dati», all'aggiornamento Power BI chiede di nuovo utente e password.
5. **Valori:** *da fare* con i dati caricati.

## Come si aggiorna

Power BI Desktop → Home → Aggiorna. Serve l'IP del computer nelle regole del firewall del server e la password di `ruolo_analisi` inserita la prima volta su quel computer.

## Cosa resta aperto

1. **Dati non caricati.** Le viste ci sono (V011 applicata dopo il sì di