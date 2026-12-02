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

## 8. Limiti e conclusioni

I valori riportati sono quelli già ottenuti e verificati nei precedenti controlli del progetto. In questa sessione non è stata eseguita una nuova interrogazione completa del database né un nuovo aggiornamento di Power BI.

Le differenze tra visitatori unici, presenze e picco stimato dipendono dalle definizioni degli indicatori e non vanno corrette forzando i numeri a coincidere.

Non sono state modificate le formule dei KPI, le migrazioni, i dati o i report.

I flussi Power Platform che prevedono invii email sono stati soltanto esaminati: non sono stati eseguiti né attivati.

**Esito:** riconciliazione documentale completata sulla base dei valori già verificati e delle definizioni ufficiali. Restano fuori da questa verifica una nuova interrogazione completa del database e un confronto live aggiornato con Power BI.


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
### 9.2 Checklist aggiornamento Power BI

Da eseguire dopo la conferma della pulizia dei dati di prova.

- [ ] Aprire `power-bi/arcade-direzione.pbix` con Power BI Desktop.
- [ ] Verificare che il report si apra senza errori.
- [ ] Se richiesto, verificare la connessione alla fonte dati.
- [ ] Selezionare **Aggiorna**.
- [ ] Attendere il completamento dell'aggiornamento.
- [ ] Verificare che non siano presenti errori di caricamento.
- [ ] Controllare la pagina **Visitatori e presenze**.
- [ ] Controllare i KPI relativi alle edizioni 2024 e 2025.
- [ ] Verificare **Contratti 2026** e **Tre edizioni**.
- [ ] Confrontare i valori con la query SQL di riconciliazione.
- [ ] Annotare eventuali differenze nella tabella della sezione 9.
- [ ] Salvare il report aggiornato.

**Nota:** i valori attesi già documentati (2 stand, 28 m² e 0,6% per Tre edizioni) sono riferimenti da riconfermare dopo l'aggiornamento, non risultati già verificati.

**Attenzione:** salvare nella pagina **Visitatori e presenze**, non in **Controllo**.

### 9.3 Checklist cruscotto e portale espositore

Da eseguire dopo il via libera del team e la disponibilità delle credenziali.

**Cruscotto ARCADE Back-office**
- [ ] Accedere con il profilo autorizzato.
- [ ] Verificare l'edizione selezionata.
- [ ] Individuare gli indicatori disponibili.
- [ ] Annotare i valori nella tabella della sezione 9.
- [ ] Segnare «non disponibile» per gli indicatori non esposti.
- [ ] Confrontare i risultati con SQL e Power BI.

**Portale espositore**
- [ ] Accedere con le credenziali demo fornite da Alessio.
- [ ] Aprire lo stand P1-A12.
- [ ] Verificare i dati e gli indicatori effettivamente visibili all'espositore.
- [ ] Annotare i valori nella tabella della sezione 9.
- [ ] Segnare «non disponibile» per gli indicatori non esposti.
- [ ] Confrontare i risultati con SQL, Power BI e cruscotto.

**Regole**
- Non modificare preventivi, contratti o dati durante la verifica.
- Non inviare comunicazioni reali agli espositori.
- Annotare schermate o errori che impediscono il confronto.
### 9.4 Esito aggiornamento Power BI – 1 dicembre 2026

L'aggiornamento del report è stato eseguito con le credenziali disponibili. Le altre query sono state aggiornate, mentre due query hanno restituito un errore di connessione per timeout:

- `Presenze giornaliere`
- `Ricavo per mq`

Nella pagina **Tre edizioni**, il grafico 2026 mostra:

| Indicatore | Valore visualizzato |
|---|---:|
| Stand venduti | 3 |
| Stand disponibili | 132 |
| m² venduti | 76 |
| m² disponibili | 4.705 |
| Saturazione | 1,6% |

I valori attesi dopo la pulizia dei dati di prova erano 2 stand, 28 m² e 0,6% di saturazione, riferiti ai contratti dimostrativi `C2026-9001` e `C2026-9002`.

È stata quindi rilevata una discrepanza tra i valori attesi e quelli visualizzati dal report. La causa non è stata verificata e non sono state apportate modifiche ai dati o al report.

La verifica viene lasciata in sospeso: i risultati delle due query in errore e la discrepanza sulla saturazione devono essere approfonditi prima di considerare completato il controllo Power BI.
