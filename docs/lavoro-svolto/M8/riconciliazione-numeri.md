# M8-T4 – Riconciliazione dei numeri

**Data:** 29 novembre 2026  
**Operatore:** Andrea Comin  
**Ambito:** database ARCADE, API e indicatori di reporting

## 1. Obiettivo

Verificare la coerenza degli indicatori di visitatori, presenze, saturazione, ricavi, picchi e visite agli stand, documentando le differenze dovute alle rispettive definizioni.

Non sono state modificate le definizioni dei KPI, i dati sorgente o i report.

## 2. Definizioni adottate

Le viste dello schema `kpi` leggono i dati puliti.

| Indicatore | Definizione |
|---|---|
| Visitatori unici | Persone associate a biglietti con almeno un ingresso accettato, conteggiate una volta nell'edizione |
| Presenze | Persone conteggiate nei passaggi validi ai varchi |
| Saturazione | Metri quadrati degli stand venduti (contratto firmato) divisi per i metri quadrati disponibili |
| Ricavo per m² | Area e maggiorazioni di posizione dopo lo sconto, senza extra e sponsorizzazioni |
| Picco di presenza | Stima delle persone presenti, con permanenza parametrica di 240 minuti e chiusura alle 19:00 |
| Costo per contatto | Imponibile dei contratti firmati rapportato ai contatti (uno per indirizzo e per espositore, `V020`) |
| Costo per visita | Imponibile rapportato alle scansioni reali |

## 3. Visitatori e presenze

Valori già verificati nei precedenti controlli:

| Indicatore | 2024 | 2025 |
|---|---:|---:|
| Persone con biglietto | 42.979 | 51.259 |
| Persone entrate almeno una volta | 41.434 | 49.441 |
| Presenze | 45.670 | 54.619 |

Nel 2025 è entrato almeno una volta il 96,4% delle persone con biglietto.

Le presenze sono superiori ai visitatori unici perché misurano i passaggi validi ai varchi e non le singole persone una sola volta. La differenza non costituisce di per sé un'anomalia.

La migrazione V019 ha corretto le viste affinché le letture del simulatore non vengano conteggiate come ingressi reali.

## 4. Saturazione e ricavo per m²

Valori già verificati:

| Indicatore | 2024 | 2025 |
|---|---:|---:|
| Saturazione | 66,1% | 70,8% |
| Ricavo per m² | 159 € | 171 € |

La saturazione considera esclusivamente gli stand con contratto firmato e i metri quadrati disponibili per l'edizione.

Il ricavo per m² considera le voci di area e maggiorazione dopo lo sconto. Non comprende extra e sponsorizzazioni.

La migrazione V018 ha aggiornato saturazione e ricavo per m² per considerare soltanto i contratti firmati.

## 5. Picco di presenza

Il modello usa una permanenza ipotizzata di quattro ore, regolabile tra 120 e 300 minuti, e considera la chiusura alle 19:00.

Il picco di circa 19.200 persone è stato rilevato per sabato 20 dicembre 2025, intorno alle 13:30, nella finestra di permanenza considerata.

È una stima e non un conteggio diretto delle persone contemporaneamente presenti: i varchi registrano gli ingressi, non le uscite.

Per la riconciliazione va quindi mantenuta distinta la misura delle presenze effettive registrate dal valore stimato di affollamento.

## 6. Visite agli stand e contatti

- Stand P1-A12: 1.005 visite nel 2025.
- Contatti 2025: 1.684.
- Costo per contatto 2025: 396,28 €.
- Costo per visita 2025: 18,90 €.

Il costo utilizza l'imponibile dei contratti firmati. Le visite considerate sono le scansioni reali; i contatti sono distinti per indirizzo e per espositore, secondo la definizione della vista aggiornata con V020.

Gli stand senza visite non devono essere interpretati come aventi costo zero: la vista restituisce lo stato `nessun dato`.

## 7. Modifiche e verifiche tecniche correlate

- V018: KPI di saturazione e ricavo per m² basati sui contratti firmati.
- V019: esclusione delle letture del simulatore dalle viste di presenze e visitatori.
- V020: gestione degli ingressi senza biglietto e dei contatti.
- V021: aggiornamenti della gestione.

La prova automatizzata di V019 utilizza una transazione e termina con `ROLLBACK`, verificando che le letture simulate non alterino le viste e che una lettura reale venga conteggiata.

L'esportazione della soluzione Power Platform è stata completata e ripetuta. Il secondo export ha prodotto lo stesso insieme di modifiche del primo. I file JSON esportati sono stati validati e `git diff --check` non ha segnalato errori di spaziatura.

**Aggiornamento del 2 dicembre 2026 – Power BI e connessione Azure**

- Verificato che il server PostgreSQL Azure fosse attivo.
- Controllate le impostazioni di accesso alla rete.
- Aggiunto l'indirizzo IP client alle regole di accesso del database.
- Rilevati problemi relativi alle credenziali di connessione Power BI.

## 8. Limiti e conclusioni

La riconciliazione SQL è stata eseguita il 2 dicembre 2026 sul database Azure `arcade`, tramite l'utente applicativo `ruolo_api`, dopo la pulizia dei dati di prova.

La query `db/prove/riconciliazione.sql`, di sola lettura, ha restituito 17 righe senza errori.

I risultati principali sono:

| KPI | Edizione | Valore SQL |
|---|---:|---:|
| Visitatori unici | 2024 | 41.434 |
| Presenze | 2024 | 45.670 |
| Saturazione | 2024 | 0,6611 |
| Ricavo per m² | 2024 | 159,15 € |
| Visitatori unici | 2025 | 49.441 |
| Presenze | 2025 | 54.619 |
| Saturazione | 2025 | 0,7084 |
| Ricavo per m² | 2025 | 170,79 € |
| Contatti | 2025 | 1.684 |
| Costo per contatto | 2025 | 396,28 € |
| Costo per visita | 2025 | 18,90 € |
| Visite agli stand | 2025 | 35.301 |
| Picco presenze stimate | 2025 | 19.243 |
| Ricavo per m² | 2026 | 174,98 € |
| Saturazione | 2026 | 0,0366 |

Per il 2027 la vista restituisce una saturazione pari a 0.

Il report Power BI `power-bi/arcade-direzione.pbix` è stato aperto e salvato il 2 dicembre. È stato selezionato il comando Aggiorna, ma non è comparsa una conferma esplicita del completamento né un messaggio di errore. Non è quindi possibile attestare il buon esito dell'aggiornamento o la riconciliazione visiva dei valori.

Restano da verificare il confronto aggiornato con Power BI, il cruscotto e il portale espositore. La precedente discrepanza relativa alla pagina Tre edizioni (3 stand, 76 m² e 1,6% rispetto ai valori attesi di 2 stand, 28 m² e 0,6%) non è stata risolta in questa sessione.

Durante le precedenti prove dell'applicazione è stata inoltre osservata una difficoltà di navigazione: tornando dalla schermata di rinnovo, la selezione dello stand risultava vuota. **Riprodotta e corretta il 5/12 (M9 - T8):** la Planimetria azzerava la scelta a ogni apertura; ora la scelta resta. I passi, la causa e le prove sono in `docs/lavoro-svolto/M9/selezione-stand-rinnovo.md`.

Non sono state modificate le formule dei KPI, le migrazioni o i dati applicativi. I flussi che prevedono invii email non sono stati eseguiti né attivati.

**Esito:** riconciliazione SQL eseguita con successo; confronto complessivo tra database e interfacce ancora parziale.

## 9. Tabella di confronto prima della demo

La tabella va compilata dopo l'aggiornamento di Power BI e le verifiche sul cruscotto e sul portale. I valori SQL devono provenire da `db/prove/riconciliazione.sql`. Non riportare come verificati valori non ancora riletti.

| KPI | Edizione | Vista SQL | Power BI | Cruscotto | Portale | Differenza / note |
|---|---:|---:|---:|---:|---:|---|
| Visitatori unici | Da verificare | — | — | — | — | — |
| Presenze | Da verificare | — | — | — | — | — |
| Saturazione | Da verificare | — | — | — | — | — |
| Ricavo per m² | Da verificare | — | — | — | — | — |
| Picco presenze stimate | Da verificare | — | — | — | — | — |
| Visite agli stand | Da verificare | — | — | — | — | — |
| Contatti | Da verificare | — | — | — | — | — |
| Costo per visita | Da verificare | — | — | — | — | — |
| Costo per contatto | Da verificare | — | — | — | — | — |

Se un indicatore non è esposto in una delle interfacce, indicare «non disponibile» invece di lasciare intendere che il confronto sia stato eseguito.

### 9.1 Mappa delle fonti SQL

| KPI | Vista SQL | Filtro / criterio | Unità |
|---|---|---|---|
| Visitatori unici | `kpi.visitatori_unici` | Nessuno | Persone |
| Presenze | `kpi.presenze_giornaliere` | Somma delle presenze per edizione | Passaggi validi |
| Saturazione | `kpi.saturazione` | `codice_padiglione = 'TUTTI'` | Frazione (0-1) |
| Ricavo per m² | `kpi.ricavo_per_mq` | `codice_padiglione = 'TUTTI'` | Euro/m² |
| Picco presenze stimate | `kpi.picco_presenza` | Origine reale, ambito edizione, padiglione TUTTI, misura presenze stimate | Persone |
| Visite agli stand | `kpi.costo_per_contatto` | `codice_stand = 'TUTTI'` | Scansioni |
| Contatti | `kpi.costo_per_contatto` | `codice_stand = 'TUTTI'` | Contatti |
| Costo per visita | `kpi.costo_per_contatto` | `codice_stand = 'TUTTI'` | Euro |
| Costo per contatto | `kpi.costo_per_contatto` | `codice_stand = 'TUTTI'` | Euro |

**Attenzioni durante il confronto**
- La saturazione considera esclusivamente i contratti firmati.
- I contatti sono conteggiati uno per indirizzo e per espositore.
- Il picco presenze stimate non va confuso con il numero di ingressi in un'ora.
- Le visite agli stand sono scansioni reali.
- La query è di sola lettura e va eseguita soltanto dopo il via libera del team.

### 9.2 Esito verifica Power BI – 2 dicembre 2026

Il report `power-bi/arcade-direzione.pbix` è stato aperto con Power BI Desktop. È stato selezionato il comando **Aggiorna** e il file è stato salvato.

Non è comparsa una conferma esplicita del completamento dell'aggiornamento. Non è stato quindi possibile verificare l'assenza di errori nelle query né confermare i valori aggiornati nelle pagine del report.

Resta da verificare la pagina **Visitatori e presenze**, la pagina **Tre edizioni** e la corrispondenza con i risultati SQL.

La discrepanza già rilevata il 1 dicembre (3 stand, 76 m² e 1,6% contro i valori attesi di 2 stand, 28 m² e 0,6%) resta aperta.

### 9.3 Verifiche cruscotto e portale espositore

Le verifiche di riconciliazione complete tra viste SQL, Power BI, cruscotto e portale espositore non sono state concluse.

Durante le prove precedenti dell'applicazione è stato osservato un problema di navigazione nella procedura di rinnovo: tornando alla schermata precedente, la selezione dello stand risultava vuota.

Il comportamento era stato documentato come criticità da approfondire; il 5/12 è stato riprodotto e corretto (M9 - T8, `docs/lavoro-svolto/M9/selezione-stand-rinnovo.md`). Non sono stati modificati contratti o dati applicativi durante questa verifica.

Gli indicatori non verificati sulle interfacce non vengono dichiarati coincidenti con i valori SQL.