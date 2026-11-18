# M6 - T1 · Collegamento e primo modello

Autore: Albert Buche Spinu (BAD). Data: 18/11/2026.

**In corso.** Il database di sviluppo su Azure esiste ma è vuoto (18/11/2026): collegamento, modello e prove si completano quando Andrea Asselle lo segnala pronto (migrazioni V001–V011, dati caricati, utente di sola lettura).

## Come mi collego

| | |
|---|---|
| Server | `arcade-keystone-pg.postgres.database.azure.com`, porta 5432 (Azure Database for PostgreSQL flexible server, Norway East, PostgreSQL 18.6, Burstable B1ms, 32 GiB; creato da Andrea Asselle il 18/11/2026) |
| Database | *da completare* |
| Utente | *da completare*: utente di sola lettura con `ruolo_analisi`. La password non è nel file né nel repository: Power BI Desktop la salva solo sul computer di chi si collega |
| Modalità | Importazione |
| Crittografia | Attiva (TLS obbligatorio su Azure) |
| Power BI Desktop | 2.159.1231.0 64-bit (ottobre 2026) |
| Driver | Nessuna installazione: Npgsql è incluso in Power BI Desktop da dicembre 2019 (pagina ufficiale del connettore PostgreSQL di Power Query, consultata il 18/11/2026). Non è servito il sì di Firas |
| Parametri | `Server` e `Database` nel file: per cambiare database basta cambiare il loro valore |

## Firewall

Regole sul server al 18/11/2026: `ip-andrea` (194.116.118.44) e `ip-albert` (185.28.81.220). La rete della scuola esce su internet con più indirizzi: se Power BI non si collega, il primo controllo è l'IP mostrato nella pagina Networking del server.

## Impostazioni del file

In «File corrente → Caricamento dati» sono spente: importazione delle relazioni dall'origine, rilevamento automatico delle relazioni, data/ora automatica. Le relazioni si fanno a mano.

## Cosa legge e cosa non legge

*da completare*

## Modello

*da completare*

## Valori ottenuti

*da completare*

## Come l'ho provato

*da completare*

## Come si aggiorna

*da completare*

## Cosa resta aperto

1. **Database vuoto.** Aspetto che Andrea applichi V001–V011, carichi i dati e crei l'utente di sola lettura.
2. **Versione 18.** Il server è PostgreSQL 18.6; le viste sono state provate da Alessio sulla 16.
3. **Accesso dai servizi Azure.** Sul server è attiva «Allow public access from any Azure service within Azure» (scelta di Andrea, probabilmente per l'API): apre il database a tutti i servizi Azure, anche di altri abbonamenti. Da decidere con Firas.
4. **Regione.** La decisione di M3 - T1 parla di regione UE; Norway East è nello Spazio economico europeo ma non nell'UE. Da confermare con Firas.
5. **IP che cambiano.** Ogni rete nuova (casa, scuola con più uscite) richiede una regola nel firewall.
6. **D9:** licenza per chi guarda i report; la demo si fa da Power BI Desktop.
7. **Ingressi del simulatore** e **costo per contatto / picco di presenza** (M2 - T13): da rivedere quando arrivano.