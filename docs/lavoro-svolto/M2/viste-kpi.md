# M2 - T11 · Viste KPI, prima parte

Autore: Alessio Bonina (BID). Data: 18/11/2026.

Le prime quattro viste dello schema `kpi`: visitatori unici, presenze giornaliere, saturazione, ricavo per m². Sono nella migrazione `db/migrazioni/V011__viste_kpi_1.sql`, che cambia lo schema dopo il congelamento del 6/11 e ha bisogno del sì di Firas. Le viste leggono solo il pulito (`pulito.*` e `commerciale.*`) e non hanno dati propri. Le definizioni sono quelle di `docs/lavoro-svolto/M1/schede-kpi.md` e di `docs/decisioni/2026-11-04-definizioni-dei-kpi.md`, con le risposte del cliente del 5/11. Dipende dal caricamento dei dati commerciali (M2 - T9, `npm run commerciale`).

## Le viste

| Vista | Grana | Colonne |
|---|---|---|
| `kpi.visitatori_unici` | edizione | `edizione`, `biglietti_venduti`, `persone_con_biglietto`, `biglietti_entrati`, `visitatori_unici` |
| `kpi.presenze_giornaliere` | edizione, giorno, padiglione | `edizione`, `giorno`, `codice_padiglione`, `presenze` |
| `kpi.saturazione` | edizione, padiglione (e `TUTTI` per il totale) | `edizione`, `codice_padiglione`, `mq_venduti`, `mq_disponibili`, `stand_venduti`, `stand_disponibili`, `saturazione` |
| `kpi.ricavo_per_mq` | edizione, padiglione (e `TUTTI`) | `edizione`, `codice_padiglione`, `mq_venduti`, `ricavo_eur`, `ricavo_per_mq`, `ricavo_per_mq_con_extra`, `ricavo_per_mq_con_tutto` |

**Definizioni.**

- **Visitatori unici**: somma di `persone` dei biglietti con almeno un ingresso accettato; un abbonamento conta una volta, un Family conta le sue persone. L'edizione è quella dell'ordine. Le colonne `persone_con_biglietto` e `visitatori_unici` sono la riconciliazione 51.259 → 49.441 (e le presenze, 54.619, sono nell'altra vista).
- **Presenze**: somma di `persone_contate` dei passaggi ai varchi: una persona per ogni lettura valida (`ingresso` e `componente_gruppo`), tolte doppie letture e letture rifiutate. Il totale dell'edizione è la somma delle righe.
- **Saturazione**: m² degli stand con un contratto non annullato nell'edizione, diviso i m² degli stand con `attivo_dal` ≤ edizione. È una frazione (0,7084 = 70,8%).
- **Ricavo per m²**: righe di area (`SPAZIO-`) e maggiorazione (`MAGG-`) moltiplicate per (1 − sconto del contratto), senza extra (`EX-`) né sponsorizzazioni (`SP-`), diviso i m² degli stand venduti. Le colonne `con_extra` e `con_tutto` sono i confronti.

## Valori ottenuti

Tutti uguali ai valori attesi.

| KPI | 2024 | 2025 |
|---|---|---|
| Visitatori unici (persone con biglietto) | 41.434 (42.979) | 49.441 (51.259) |
| Presenze (passaggi validi) | 45.670 | 54.619 |
| Saturazione | 66,1%: 3.028 su 4.580 m², stand 88 su 115 | 70,8%: 3.313 su 4.677 m², stand 110 su 130 |
| Ricavo per m² | 159,15 € | 170,79 € |
| Con extra / con tutto | 194,47 € / 233,26 € | 209,23 € / 248,03 € |
| Ricavo per m², P1 / P2 / P3 | 170,16 / 142,81 / 105,96 € | 182,09 / 164,59 / 117,99 € |

Saturazione per padiglione (non era tra i valori attesi, la scrivo per completezza): 2025 P1 98,5%, P2 28,6%, P3 100%; 2024 P1 95,5%, P2 22,4%, P3 100%.

## Come l'ho provato

Su un database PostgreSQL 16 con V001–V011 e i dati veri caricati dagli adattatori (biglietteria, tornelli, commerciale):

- `db/prove/kpi_parte1.sql`: una query per valore atteso, che restituisce una riga solo se il valore non torna. Con le viste giuste **non restituisce righe**.
- Difetto rimesso: ho sostituito temporaneamente (in una transazione poi annullata) la vista delle presenze con una che conta tutte le letture, anche rifiutate e doppie. La prova restituisce due righe (2024: atteso 45.670, trovato 46.789; 2025: atteso 54.619, trovato 55.957). Annullata la transazione, la prova torna a zero righe.
- Permessi: con `SET ROLE ruolo_analisi` le quattro viste si leggono e `pulito.biglietto` e `commerciale.contratto` no (`permission denied for schema`). `ruolo_api` legge le viste. I permessi non servono in V011: li danno i privilegi di default di V007.

**Database di sviluppo di Alessio (18/11/2026).** Dopo `npm run commerciale` (M2 - T9) e l'applicazione di V011, `db/prove/kpi_parte1.sql` non ha restituito righe nei cinque controlli. La prova dei permessi del ruolo `ruolo_analisi` è stata fatta solo sul database di prova. Non provato sul database di Firas e di Andrea (non condiviso). La casella di M2 - T11 in `docs/task/README-STATO.md` è spuntata.

## Cosa resta aperto

1. **Sì di Firas a V011** (schema congelato).
2. **Ingressi del simulatore.** `pulito.ingresso` ha la colonna `origine` (`reale` o `simulatore`) e le viste non la filtrano: oggi è tutto `reale`, ma quando il simulatore scriverà nella stessa tabella le presenze dell'edizione includerebbero le righe di prova. Decide Firas se filtrare (`origine = 'reale'`) in questa vista.
3. **Edizione 2026.** La saturazione mostra l'edizione 2026 con 0 stand venduti (nessun contratto ancora); visitatori, presenze e ricavo non hanno righe 2026.
4. **Saturazione come frazione**, non in percentuale: la formattazione spetta a Power BI e alle app.
5. **Cartella delle prove.** La task cita `db/prove/` ed è quella usata qui, ma nei lavori di M2 - T9 e T10 ho messo `controlli-commerciale.sql` e `controlli-quarantena.sql` in una cartella `db/prova/` che non esisteva: da spostare in `db/prove/` (e correggere i due documenti), se Firas è d'accordo.
6. **Costo per contatto e picco di presenza** non sono in questa parte (M2 - T13).
