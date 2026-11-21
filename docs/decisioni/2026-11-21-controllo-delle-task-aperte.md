# Controllo delle task aperte e scelte del 21/11/2026

Fatto il 21/11/2026 da Firas Yousfi con l'assistente AI: le 42 task aperte di `docs/task/README-STATO.md` (40 dopo le spunte di M4 - T3 e M5 - T1 del 21/11) sono state lette contro lo stato vero del repository, del codice, del database e dei documenti. Firas ha confermato le sette scelte della sezione 2. Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Completa `docs/decisioni/2026-11-21-contratto-1-2-0.md`, che non si riscrive (salvo la riga sui contratti di prova, corretta lì dalla scelta 4 di qui).

## 1. Cosa è stato fatto

- **Le note «Novità del 21/11»** sono scritte nelle task che cambiano per il contratto 1.2.0 e per quello che il controllo ha trovato: M3 - T10, M4 - T3, T4, T5, T6, T8, M5 - T1, T2, T3, T4, M6 - T4, M7 - T4, T6, T9, T10, T14, M8 - T4, T5, T6, T7, T8, T10 e M9 - T1. Due correzioni sono nel testo: il «3 giorni» di M5 - T2 (sono 7) e il comando di prova di M8 - T4, che usava `psql` (sul computer non c'è: c'è Docker).
- **Cosa deve fare ognuno è scritto nella sua prima task aperta**, in una sezione «Da fare per prima» sopra l'obiettivo, con le date: Andrea Asselle in M4 - T4 (il controllo di M5 - T1 nell'ambiente, V018 su Azure, i contratti di prova entro il 1/12), Andrea Comin in M9 - T1 (le due strade, le ripubblicazioni dell'API vera del 23, 25 e 27/11, il connector 1.2.0, M3 - T11), Alessio in M8 - T8 (gli utenti demo su Azure, l'edizione e il listino 2027), Vincenzo in M7 - T4 (si parte lunedì 23/11, poi M7 - T9) e Babacar in M5 - T2, la sua prima task aperta (il controllo e il documento di M5 - T1, lo stato del 20/11). Le due task di Firas scadute (M2 - T17 e M3 - T12) si fanno dopo, ognuna sul suo ramo.
- **Migrazione `V018__kpi_solo_contratti_firmati.sql`** (scelta 1), con la sua prova `db/prove/kpi_solo_firmati.sql`.
- **M8 - T5 resta a Babacar Sy (BAD)** per ora: Firas la passerà ad Alessio Bonina più avanti, se serve. Fino al 27/11 a Babacar restano i flussi (M5 - T2, T3, T4, e M5 - T1 se va rifatta) e lo stato scritto: 17 h, 23 se M5 - T1 va rifatta. Spostare un flusso sarebbe una decisione a parte.
- **README-STATO:** la casella di M5 - T1 resta spuntata ma con «da verificare»: manca la data e manca il documento, e in Git non c'è nessun flusso (sezione 3).

## 2. Le sette scelte di Firas

| # | Scelta | Task | Chi |
|---|---|---|---|
| 1 | **«Venduto» vuol dire contratto firmato.** `kpi.saturazione` e `kpi.ricavo_per_mq` contavano ogni contratto non annullato, anche un preventivo non firmato o scaduto da 30 giorni, mentre l'API e l'app lo danno libero (`kpi.rinnovi` e `kpi.costo_per_contatto` contavano già solo i firmati). Sul 2024 e sul 2025 non cambia niente (sono tutti firmati: 88 su 115 e 110 su 130 stand, 706.310,35 € e 821.730,60 €). Migrazione V018 con il sì di Firas (schema) | M6 - T4, M8 - T4 | V018 e la prova sono in questo ramo; applicarla anche sul database di Azure: Andrea Asselle o Vincenzo, da Cloud Shell |
| 2 | **Rinnovo 2027:** l'edizione e il listino 2027 non sono nel database (`creaPreventivo` risponde che manca il listino). Li carica Alessio come dati provvisori (copia del 2026; date e prezzi da confermare con il cliente), prima di M4 - T5 (25/11). Gli espositori rinnovabili sono quelli con un contratto 2026 firmato; la scadenza della prelazione è una variabile dell'app e del flusso (nessuna colonna nell'edizione); «esercitata» = esiste un contratto 2027 dello stesso espositore. Nessuna modifica allo schema né al connector | M4 - T5, M5 - T3, M8 - T8 | Alessio |
| 3 | **Pagina di scansione:** il codice dello stand arriva dall'indirizzo (`?stand=P1-A12`, un segnalibro per stand sul telefono dello staff); il Family conta una visita per stand e giorno; il biglietto non ancora nel database resta «da verificare» (era in attesa della conferma di Firas entro il 24/11) | M7 - T9 | Vincenzo |
| 4 | **Contratti di prova 2026** (`C2026-0001` firmato su `P1-A07`, `-0002` in approvazione, `-0003` e `-0004` da firmare): restano fino a quando M4 - T4, M5 - T1 e M5 - T2 sono provati; poi li toglie Andrea Asselle entro il 1/12 (SQL in `docs/lavoro-svolto/M4/contratto.md`), così M8 - T6 crea il caso di controllo su `P1-A07`. Corregge «si cancellano adesso» di `2026-11-21-contratto-1-2-0.md`, perché M4 - T4 ha bisogno di un contratto firmato | M4 - T4, M8 - T6 | Andrea Asselle, entro il 1/12 |
| 5 | **Ripubblicazione dell'API vera** (l'ultima è del 18/11): il 23/11 con la 1.2.0, le anomalie e le visite; il 25/11 con presenze e ingressi (dopo M7 - T4); il 27/11 con le pagine (cruscotto, portale, scansione). Dopo ognuna si riprovano dal connector `elencoAnomalie`, `aggiornaAnomalia` e `leggiPresenze`. Nessuna task lo prevedeva | M3 - T10, M4 - T6, M5 - T4, M7 - T4, T6, T9, T10, M8 - T7 | Andrea Comin |
| 6 | **Utenti dell'app e dei flussi per la demo:** dal contratto 1.2.0 l'email passata deve essere di un utente attivo di `accesso.utente`. Per la demo si usano quelli di M8 - T11: `demo.commerciale@esempio.test` (vendita, lettura dei contratti) e `demo.approvatore@esempio.test` (approvazione, e `leggiPresenze`, che vuole un amministratore). Si creano sul database di Azure (non provato lì: serve `pgcrypto` in `azure.extensions`, altrimenti `api/arcade/crea-utente.sh`). Un utente di servizio vero per i flussi si decide dopo la demo | M4 - T3, T4, M5 - T1…T4, M8 - T5, T6 | Alessio |
| 7 | **M9 - T1:** riunione del team lunedì 23/11 sulle due strade rimaste (ambiente gestito con licenze premium, oppure soluzione importata in un altro ambiente) | M9 - T1 | Firas, con il team |

## 3. Cosa il controllo ha trovato e non si risolve con una nota

- **M5 - T1.** In `README-STATO.md` la casella è spuntata (commit `b97909d` del 21/11, senza «fatto il»), ma in `main` non c'è niente: nessun ramo, il documento `docs/lavoro-svolto/M5/approvazione-sconti.md` è vuoto (2 byte), la soluzione esportata il 19/11 ha solo l'app e il connector. Può darsi che il flusso sia stato costruito nell'ambiente `ARCADE-dev` e mai esportato: lo verifica Andrea Asselle, che amministra l'ambiente. Il documento di M4 - T3 (21/11) dice che `C2026-0002` «si sblocca con M5 - T1», cioè non ha ancora visto il flusso funzionare.
- **M9 - T1.** La finestra per creare ambienti Developer non gestiti si è chiusa il 15/11; la sospensione è il 15/12 e la cancellazione dal 15/1/2027 (Microsoft Learn). L'edizione è il 18–20/12.
- **Calendario.** La demo del 4/12 dipende da M4 - T4, M5 - T1…T3 e dalle ripubblicazioni dell'API: M8 - T6, T7 e T8 finiscono il 2/12 e M8 - T10 ha due prove con il cronometro fra il 2 e il 3/12.
- **`docs/lavoro-svolto/M1/operazioni-api.md`** è un documento consegnato e non si riscrive: i suoi punti sulla soglia del 5% e sull'acconto «tagliato» al giorno del saldo sono superati dalle risposte del cliente del 5/11 (`2026-11-05-risposte-del-cliente-al-sal-1.md`), dalla decisione del 10/11 (`2026-11-10-preventivo-rifiutato-si-annulla.md`) e dall'API (`docs/lavoro-svolto/M3/api-commerciale-parte-2.md`). Lo dice anche `docs/lavoro-svolto/M4/contratto.md`.

## 4. Come è stato controllato (V018)

- **La prova prima della migrazione.** `db/prove/kpi_solo_firmati.sql` crea in una transazione un preventivo «da firmare», uno «in approvazione» (creato 40 giorni fa, quindi scaduto), uno annullato e un contratto firmato, e guarda le due viste prima e dopo. Contro V001–V017 **fallisce**: «kpi.saturazione conta come venduti i preventivi non firmati: stand 2 invece di 0, m² 20.00 invece di 0». Con V018 passa, con il database vuoto e con i dati veri caricati.
- **I valori storici non cambiano.** Sui dati veri dopo V018: saturazione 66,1% (88 su 115) e 70,8% (110 su 130), ricavo per m² 159,15 € e 170,79 €, 88 e 110 contratti, imponibili 706.310,35 € e 821.730,60 €; `db/prove/kpi_parte1.sql` e `kpi_parte2.sql` danno tutti i controlli a «0 rows», `isolamento.sql` passa.
- **Le colonne, i nomi e l'ordine delle viste sono quelli di prima**: solo il filtro (`c.stato = 'firmato'` al posto di `<> 'annullato'`), quindi `CREATE OR REPLACE VIEW` basta e i permessi restano.

## 5. Fonti

- Microsoft Learn, «Important changes (deprecations) coming in Power Platform»: https://learn.microsoft.com/en-us/power-platform/important-changes-coming (consultata il 21/11/2026).
- Microsoft Learn, «Power Platform environments overview»: https://learn.microsoft.com/en-us/power-platform/admin/environments-overview (consultata il 21/11/2026).
