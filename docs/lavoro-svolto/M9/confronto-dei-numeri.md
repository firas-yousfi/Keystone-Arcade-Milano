# Confronto dei numeri tra SQL, Power BI, cruscotto e portale

**Task:** M9-T12 – Tabella del confronto dei numeri
**Operatore:** Andrea Comin
**Data verifica:** 5 dicembre 2026

## 1. Metodo

Il confronto è stato effettuato usando:
- la query di sola lettura `db/prove/riconciliazione.sql`, eseguita su Azure il 5/12/2026 dopo il via libera del team;
- il report `power-bi/arcade-direzione.pbix`, aggiornato il 3/12/2026 e ricontrollato il 5/12;
- il cruscotto dello staff, già verificato il 4/12;
- il portale espositore dello stand P1-A12, verificato il 5/12.

I valori non esposti da una fonte sono indicati come «non disponibile». I controlli non ripetuti sono indicati come tali. Le percentuali SQL sono riportate anche in forma percentuale per facilitarne il confronto.

## 2. Tabella di confronto

| KPI | Edizione | Vista SQL | Power BI | Cruscotto | Portale | Differenza / note |
|---|---:|---:|---:|---:|---:|---|
| Visitatori unici | 2024 | 41.434 | 41.434 | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Visitatori unici | 2025 | 49.441 | 49.441 | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Presenze | 2024 | 45.670 | 45.670 | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Presenze | 2025 | 54.619 | 54.619 | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Saturazione | 2024 | 66,11% | 66,11% | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Saturazione | 2025 | 70,84% | 70,84% | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Saturazione | 2026 | 0,60% | 0,60% | Non disponibile (8/12) | Non disponibile | Nessuna differenza; 2 stand e 28 m² venduti |
| Saturazione | 2027 | 0,00% | Non disponibile | Non disponibile | Non disponibile | Valore presente nella vista SQL |
| Ricavo per m² | 2024 | 159,15 € | 159,15 € | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Ricavo per m² | 2025 | 170,79 € | 170,79 € | Non disponibile (8/12) | Non disponibile | Nessuna differenza |
| Ricavo per m² | 2026 | Non disponibile | Non disponibile | Non disponibile | Non disponibile | Nessuna riga disponibile nella vista SQL |
| Picco presenze stimate | 2024 | 15.859 | Non disponibile | Verificato l'8/12: coincide | Non disponibile | Picco SQL del 21/12/2024 alle 13:30 ora italiana; nel cruscotto sabato 21/12/2024 alle 13:30: 15.859 |
| Picco presenze stimate | 2025 | 19.243 | 19.243 | Verificato: coincide | Non disponibile | Sabato 20/12/2025 alle 13:30; SQL registra le 12:30 UTC; riletto nel cruscotto l'8/12 |
| Visite agli stand | 2025 | 35.301 | 35.301 | Verificato: coincide | 1.005 per P1-A12 | Il portale mostra il dato del singolo stand, non il totale fiera |
| Contatti | 2025 | 1.684 | 1.684 | Verificato: coincide | Non disponibile | Nessuna differenza |
| Costo per visita | 2025 | 18,90 € | 18,90 € | Verificato: coincide | Non disponibile | Nessuna differenza |
| Costo per contatto | 2025 | 396,28 € | 396,28 € | Verificato: coincide | Non disponibile | Nessuna differenza |

## 3. Verifiche effettuate

### SQL

La query `db/prove/riconciliazione.sql` è stata eseguita su Azure il 5/12/2026 dopo il via libera del team. Ha restituito 16 righe senza errori.

È stata inoltre interrogata direttamente la vista `kpi.ricavo_per_mq` per verificare il dettaglio dei padiglioni. I valori P1, P2, P3 e TUTTI delle edizioni 2024 e 2025 coincidono con quelli mostrati in Power BI.

Per il 2026 la vista non restituisce un ricavo per m². Il valore precedentemente riportato di 174,98 € non è stato confermato e non viene quindi considerato valido in questo confronto.

### Power BI

Il 5/12/2026 sono state controllate le pagine Visitatori e presenze, Saturazione, Ricavo per m², Picco di presenza, Costo per contatto e Tre edizioni.

I valori confrontabili coincidono con quelli SQL. Nella pagina Tre edizioni il 2026 mostra 2 stand venduti, 28 m² e saturazione dello 0,6%; la precedente discrepanza di 3 stand, 76 m² e 1,6% risulta superata.

Il picco 2024 non è esposto nella pagina Power BI controllata.

### Cruscotto staff

Il cruscotto era già stato aperto e verificato il 4/12/2026. I dati visualizzati coincidevano con quelli utilizzati per la riconciliazione. Il controllo non è stato ripetuto il 5/12.

### Portale espositore

Il 5/12/2026 è stato verificato il portale dello stand P1-A12. Il portale mostra 1.005 visite per l'edizione 2025, in accordo con il dato già documentato nella riconciliazione M8.

Il valore del portale riguarda il singolo stand e non è direttamente confrontabile con il totale fiera di 35.301 visite.

## 4. Esito e punti aperti

- I KPI confrontabili tra vista SQL e Power BI coincidono.
- Il cruscotto staff è stato verificato il 4/12 e i dati risultavano coincidenti; l'8/12 si è visto che non mostra i totali annuali (correzione qui sotto).
- Il portale P1-A12 mostra 1.005 visite nell'edizione 2025.
- Il ricavo per m² 2026 non è disponibile nella vista SQL.
- Il picco 2024 non è esposto nella pagina Power BI controllata.
- La saturazione 2027 è presente nella vista SQL ma non è esposta nel report Power BI controllato.
- Non sono state modificate formule KPI, dati applicativi o query di produzione.

**Esito complessivo:** confronto completato per i valori disponibili. Non sono state rilevate differenze nei KPI confrontabili.

### Correzione dell'8/12/2026 sul cruscotto

L'8/12 il cruscotto staff è stato riaperto con le password nuove (utente demo staff). Mostra le presenze stimate per giornata e per padiglione, con la percentuale istantanea: **non ha una pagina con i totali annuali** di visitatori, presenze, saturazione e ricavo per m². Le celle «Verificato: coincide» di quelle righe nella colonna «Cruscotto» erano quindi sbagliate e sono state cambiate in «Non disponibile». Quei totali coincidono tra vista SQL e Power BI (colonne «Vista SQL» e «Power BI», riprovati da Andrea Asselle l'8/12 dopo la pulizia dei dati).

Nel cruscotto sono stati letti i due picchi: sabato 21/12/2024 alle 13:30, 15.859 presenze stimate; sabato 20/12/2025 alle 13:30, 19.243. Coincidono con la vista SQL.

Le righe «Visite agli stand», «Contatti», «Costo per visita» e «Costo per contatto» (2025) non sono state riprovate sul cruscotto l'8/12 e restano come le ha scritte Andrea Comin. Per scelta di Firas dell'8/12 la questione è chiusa, anche se non è stato detto dove sono state lette il 4/12 (`docs/decisioni/2026-12-08-azure-pc-della-presentazione-e-righe-del-cruscotto.md`).

## 5. Riferimenti

- `db/prove/riconciliazione.sql`
- `power-bi/arcade-direzione.pbix`
- `docs/lavoro-svolto/M9/report-aggiornato.md`
- `docs/lavoro-svolto/M8/riconciliazione-numeri.md`
