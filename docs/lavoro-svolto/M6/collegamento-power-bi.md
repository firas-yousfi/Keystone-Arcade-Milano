# M6 - T1 · Collegamento e primo modello

Autore: Albert Buche Spinu (BAD). Data: 18/11/2026.

Power BI Desktop si collega al database di sviluppo su Azure con l'utente di sola lettura `ruolo_analisi`, importa solo le quattro viste dello schema `kpi` e mostra i valori attesi per il 2024 e il 2025. File: `power-bi/arcade-direzione.pbix`.

## Come mi collego

| | |
|---|---|
| Server | Azure Database for PostgreSQL, versione 18.6<!-- solo team -->: `arcade-keystone-pg.postgres.database.azure.com`, porta 5432 (flexible server, Norway East, Burstable B1ms, 32 GiB; creato da Andrea Asselle il 18/11/2026)<!-- fine solo team --> |
| Database | `arcade` |
| Utente | `ruolo_analisi` (sola lettura). La password non è nel file né nel repository: Power BI Desktop la salva solo sul computer di chi si collega |
| Modalità | Importazione |
| Crittografia | Attiva (TLS obbligatorio su Azure) |
| Power BI Desktop | 2.159.1231.0 64-bit (ottobre 2026) |
| Driver | Nessuna installazione: Npgsql è incluso in Power BI Desktop da dicembre 2019 (pagina ufficiale del connettore PostgreSQL di Power Query, consultata il 18/11/2026).<!-- solo team --> Non è servito il sì di Firas<!-- fine solo team --> |
| Parametri | `Server` e `Database` nel file: per cambiare database basta cambiare il loro valore |

<!-- solo team -->
## Firewall

Regole sul server al 18/11/2026: `ip-andrea` (194.116.118.44) e `ip-albert` (185.28.81.220). La rete della scuola esce su internet con più indirizzi: se Power BI non si collega, il primo controllo è l'IP mostrato nella pagina Networking del server. Da scuola `Test-NetConnection arcade-keystone-pg.postgres.database.azure.com -Port 5432` ha dato `TcpTestSucceeded : True`.

<!-- fine solo team -->
## Impostazioni del file

In «File corrente → Caricamento dati» sono spente: importazione delle relazioni dall'origine, rilevamento automatico delle relazioni, data/ora automatica. Le relazioni sono fatte a mano.

## Cosa legge e cosa non legge

Con `ruolo_analisi` lo strumento di navigazione mostra solo lo schema `kpi` con le quattro viste (`visitatori_unici`, `presenze_giornaliere`, `saturazione`, `ricavo_per_mq`), lo schema `public` vuoto e gli schemi di sistema (`information_schema`, `pg_catalog`). Gli schemi `pulito` e `commerciale` non compaiono. Il modello importa solo le quattro viste di `kpi`.

## Modello

- **Quattro query, una per vista**, con nomi in italiano: `Visitatori unici`, `Presenze giornaliere`, `Saturazione`, `Ricavo per mq`. Le colonne hanno il nome della vista. `edizione` è un numero intero in tutte e quattro.
- **`Edizioni` e `Padiglioni`** sono ricavate in Power Query dalle quattro query delle viste (unione delle colonne `edizione` e `codice_padiglione`, valori distinti; per i padiglioni è esclusa la riga `TUTTI`). Non leggono niente fuori dallo schema `kpi`.
- **Sette relazioni uno a molti**, direzione singola: `Edizioni[edizione]` verso le quattro viste; `Padiglioni[codice_padiglione]` verso `Presenze giornaliere`, `Saturazione` e `Ricavo per mq`.
- **Riepilogo:** «Somma» solo dove sommare è giusto (`presenze` e le colonne di `Visitatori unici`); «Non riepilogare» su `edizione`, su tutte le colonne di `Saturazione` e `Ricavo per mq` (frazioni e riga `TUTTI`, che sommata conterebbe tutto due volte).
- **Misure.** Prendono il valore della vista, non ricalcolano nessun KPI:
  - `Totale visitatori unici = SUM('Visitatori unici'[visitatori_unici])`
  - `Totale presenze = SUM('Presenze giornaliere'[presenze])` (la vista dice che il totale dell'edizione è la somma delle righe)
  - `Saturazione %` e `Ricavo per m²`: il valore del padiglione se è filtrato, altrimenti la riga `TUTTI` della vista.
- **Pagina «Prova valori»:** tabella con edizione e le quattro misure (senza riga dei totali, perché sommare le edizioni non dà un KPI), accanto i valori attesi.

## Valori ottenuti

Aggiornamento del 18/11/2026, dopo il caricamento di biglietteria e tornelli (Vincenzo) e del commerciale. **Tutti uguali ai valori attesi.**

| KPI | 2024 | 2025 |
|---|---|---|
| Visitatori unici | 41.434 | 49.441 |
| Presenze | 45.670 | 54.619 |
| Saturazione | 66,1% | 70,8% |
| Ricavo per m² | 159 € | 171 € |

L'edizione 2026 compare con saturazione 0,0% e senza gli altri valori: non ci sono ancora contratti né biglietti, come già segnalato in M2 - T11.

## Come l'ho provato

1. **Collegamento:** da Power BI Desktop con `ruolo_analisi`, crittografia attiva: lo strumento di navigazione si apre.
2. **Cosa si vede:** solo le quattro viste di `kpi` (sopra).
3. **Tabelle non leggibili:** con un'istruzione SQL nel connettore, `SELECT * FROM pulito.biglietto LIMIT 1` dà `PostgreSQL: 42501: permission denied for schema pulito`; `SELECT * FROM commerciale.contratto LIMIT 1` dà `permission denied for schema commerciale`. Le due query di prova non sono rimaste nel file.
4. **Password non nel file:** cancellate le autorizzazioni in «Impostazioni origine dati», all'aggiornamento Power BI chiede di nuovo utente e password.
5. **Valori:** dopo «Aggiorna», la pagina «Prova valori» mostra gli otto valori della tabella sopra, uguali agli attesi.

**Prova a mano:** aprire il file, inserire la password di `ruolo_analisi` quando la chiede, «Aggiorna», pagina «Prova valori»: confrontare la tabella con i valori attesi accanto.

## Come si aggiorna

Power BI Desktop → Home → Aggiorna. Serve l'IP del computer nelle regole del firewall del server e la password di `ruolo_analisi` inserita la prima volta su quel computer.

## Cosa resta aperto

<!-- solo team -->
1. **V007 su Azure.** La correzione (tolto `NOSUPERUSER NOCREATEDB NOCREATEROLE`) è nel ramo di Andrea `correzione-v007-ruoli-su-azure`, non in questa pull request.
2. **Accesso dai servizi Azure.** Sul server è attiva «Allow public access from any Azure service within Azure» (scelta di Andrea, probabilmente per l'API): apre il database a tutti i servizi Azure, anche di altri abbonamenti. Da decidere con Firas.
3. **Regione.** La decisione di M3 - T1 parla di regione UE; Norway East è nello Spazio economico europeo ma non nell'UE. Da confermare con Firas.
4. **IP che cambiano.** Ogni rete nuova (casa, scuola con più uscite) richiede una regola nel firewall.
5. **Password di `ruolo_analisi` da cambiare.** È passata in una foto: va cambiata insieme a quella di `arcade_admin`, poi aggiornata in Power BI (Impostazioni origine dati → Modifica autorizzazioni).
<!-- fine solo team -->
6. **D9:** licenza per chi guarda i report; la demo si fa da Power BI Desktop.
