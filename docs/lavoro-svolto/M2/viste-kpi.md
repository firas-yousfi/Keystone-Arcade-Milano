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

## Seconda parte: presenze stimate, picco e costo per contatto (M2 - T13, 20/11/2026)

Autore: Alessio Bonina (BID). La migrazione è `db/migrazioni/V015__viste_kpi_2.sql` (V012 e V013 c'erano già e V014 è il ricavo in euro di M2 - T11): cambia lo schema dopo il congelamento, quindi aveva bisogno del sì di Firas (dato; applicata su Azure il 20/11/2026). Una tabella e tre viste, tutte nello schema `kpi`, che leggono solo il pulito.

| Oggetto | Grana | Colonne |
|---|---|---|
| `kpi.parametro` (tabella) | una riga sola | `id`, `permanenza_minuti` (240), `chiusura` (19:00) |
| `kpi.presenze_stimate` | edizione, origine, giorno, istante di 5 minuti, padiglione | `edizione`, `origine`, `giorno`, `ora`, `istante`, `codice_padiglione`, `presenze` |
| `kpi.picco_presenza` | edizione, origine, ambito (`giorno` o `edizione`), padiglione (e `TUTTI`), misura | `edizione`, `origine`, `ambito`, `giorno`, `codice_padiglione`, `misura`, `valore`, `istante` |
| `kpi.costo_per_contatto` | stand (e `TUTTI` per la fiera) | `edizione`, `codice_stand`, `codice_padiglione`, `id_contratto`, `id_espositore`, `importo_eur`, `visite`, `contatti`, `costo_per_visita`, `costo_per_contatto`, `dati` |

**Convenzione di calcolo del picco.**

- Ogni lettura valida è una persona (`persone_contate`, come nelle presenze) ed è presente da quando entra per la permanenza, nel padiglione del varco d'ingresso. Una lettura conta solo nel giorno in cui avviene.
- La finestra è **(istante − permanenza, istante]**: l'istante in cui la lettura avviene conta, l'istante in cui scade la permanenza no. Gli istanti sono ogni 5 minuti, in ora locale, dall'ora piena prima della prima lettura del giorno fino alla chiusura. Per essere esatta a passi di 5 minuti, ogni lettura è portata al primo multiplo di 5 minuti non prima di lei (la permanenza è sempre un multiplo di 5: lo vieta il vincolo della tabella).
- La **chiusura** (`kpi.parametro.chiusura`, 19:00 per tutti i giorni, decisione dell'8/11): dall'istante di chiusura in poi le presenze stimate sono zero.
- Il picco `TUTTI` è il massimo del totale dei padiglioni nello stesso istante, non la somma dei picchi. A parità di valore vale il primo istante. `ambito` = `edizione` è il giorno migliore dell'edizione.
- **Persone entrate in un'ora** (`misura` = `entrati_in_un_ora`): ora piena dell'orologio (10:00 = dalle 10:00 alle 10:59), ora locale; `istante` è l'inizio dell'ora.
- `origine` tiene separati i dati reali e quelli del simulatore: le viste non li mescolano. Le prove guardano solo `reale`.

**Costo per contatto.** Il costo è l'`imponibile_eur` del contratto firmato. Un contatto è una riga di `pulito.contatto` (decisione del 16/11), una visita è una scansione di `pulito.visita_oraria` senza la riga in quarantena (la riga da 912 scansioni, il test del dispositivo). Gli stand venduti senza visite hanno `dati` = `nessun dato` e **tutti i valori vuoti, mai zero**; `dati` = `nessun contatto` se ci sono visite ma nessun contatto (oggi non succede). La riga `TUTTI` divide l'imponibile dei soli stand con dati per le visite e per le **persone diverse** (`primo_contatto_in_fiera`): in `contatti` ci sono le persone diverse, 1.666, non le 1.684 righe. Solo le edizioni che hanno visite reali o contatti, quindi oggi solo il 2025.

### Valori ottenuti (2025, dati reali)

| Cosa | Atteso | Ottenuto |
|---|---|---|
| Picco a 4 ore, totale | ~19.243, sabato 20/12 alle 13:30 | **19.243**, 20/12 alle 13:30 |
| Picco a 4 ore, P1 / P2 / P3 | ~13.406 / 3.893 / 1.944 | **13.406 / 3.893 / 1.944** |
| Picco a 2 ore | ~14.245 (12:00) | **14.306** (11:45), +0,43% |
| Picco a 3 ore | ~18.124 (12:30) | **18.124** (12:30) |
| Picco a 5 ore | ~19.760 (14:30) | **19.760** (14:30) |
| Persone entrate in un'ora | 7.544, sabato 20/12 alle 10 | **7.544**, 20/12 alle 10:00 (P1 5.269, P2 1.485, P3 790) |
| Costo per contatto (fiera) | 400,56 € | **400,56 €** (667.335,95 € su 1.666 persone) |
| Costo per visita (fiera) | 18,90 € | **18,90 €** (su 35.301 visite) |
| Stand con dati / «nessun dato» | 84 / 26 | **84 / 26**, nessun valore a zero |

L'unica differenza dai valori attesi è il picco a 2 ore: 14.306 alle 11:45 invece di 14.245 a mezzogiorno, perché la vista guarda ogni 5 minuti e il ricalcolo del 5/11 ogni mezz'ora (la decisione dell'8/11 lo prevedeva: +0,43%, entro l'1%). Alle 19:00 di sabato 20/12 le presenze stimate sono zero e alle 18:55 sono 1.308. Il 2024 (stessi varchi) dà un picco di 15.859 alle 13:30 di sabato 21/12 e 6.281 persone entrate in un'ora: non sono valori attesi della task e non li ho confrontati con nulla.

### Come l'ho provato

Su un database PostgreSQL 16 ricreato da zero con V001–V015 (compresa la V014, per verificare che non si scontri con le altre) e i dati veri caricati dagli adattatori (biglietteria, tornelli, commerciale, visite, contatti):

- `db/prove/kpi_parte2.sql`: una query per valore atteso, che restituisce una riga solo se il valore non torna. Con le viste giuste **non restituisce righe**. Dentro una transazione cambia permanenza (2, 3, 4, 5 ore) e chiusura (13:00) e alla fine fa `ROLLBACK`: i parametri restano come prima.
- **Difetto rimesso:** in una transazione ho sostituito la vista del costo per contatto con una che scrive zero al posto del vuoto per gli stand senza dati. La prova restituisce 27 righe (26 stand «nessun dato» con costo a zero, più il controllo sui valori vuoti). Annullata la transazione, la prova torna a zero righe.
- La permanenza si cambia con un `UPDATE kpi.parametro` e il picco cambia senza toccare le viste (provato a 2, 3, 4 e 5 ore). Con la chiusura alle 13:00 le presenze alle 13:00 sono zero e dopo non ci sono righe.
- Permessi: `ruolo_analisi` legge `kpi.costo_per_contatto` e `kpi.parametro` (privilegi di default di V007). Il calcolo del picco richiede circa 3 secondi sul database di prova.
- Non provato su Azure: V011, V014 e V015 ci sono (V015 dal 20/11/2026, verificato che le viste siano nate), ma `db/prove/kpi_parte2.sql` non è stato eseguito lì, né sul database di Firas e di Andrea.

### Cosa resta aperto (seconda parte)

1. **V015** (schema congelato): Firas ha dato il sì e l'ho applicata su Azure il 20/11/2026.
2. **Chi cambia i parametri.** `kpi.parametro` si cambia con un `UPDATE` dell'amministratore; `ruolo_api` e `ruolo_analisi` la leggono soltanto. Se il cruscotto dovrà cambiare la permanenza serve un permesso in più (M7 - T4): oggi la decisione dell'8/11 dice che non è un parametro della chiamata.
3. **Il picco a 2 ore** differisce dell'0,43% dall'analisi per il passo di 5 minuti (è nelle convenzioni della decisione dell'8/11 e nella tolleranza della task).
4. **Costo per contatto della fiera:** divide l'imponibile dei soli 84 stand con dati (667.335,95 €), non dei 110 firmati (821.730,60 €). Gli stand venduti senza visite non entrano nella media: è quello che dà 400,56 € e 18,90 €. Se si volesse dividere tutto l'imponibile, i valori salirebbero.
5. **Capienze e percentuale della capienza** non sono nelle viste: le legge l'API da `pulito.padiglione.capienza` (M7 - T4).
6. **Ingressi del simulatore:** le viste di M2 - T11 non filtrano `origine` (resta il punto 2 di «Cosa resta aperto», più sotto), questa seconda parte sì, perché tiene `origine` come colonna.

## Cosa resta aperto

1. **Sì di Firas a V011** (schema congelato).
2. **Ingressi del simulatore.** `pulito.ingresso` ha la colonna `origine` (`reale` o `simulatore`) e le viste non la filtrano: oggi è tutto `reale`, ma quando il simulatore scriverà nella stessa tabella le presenze dell'edizione includerebbero le righe di prova. Decide Firas se filtrare (`origine = 'reale'`) in questa vista.
3. **Edizione 2026.** La saturazione mostra l'edizione 2026 con 0 stand venduti (nessun contratto ancora); visitatori, presenze e ricavo non hanno righe 2026.
4. **Saturazione come frazione**, non in percentuale: la formattazione spetta a Power BI e alle app.
5. **Cartella delle prove.** La task cita `db/prove/` ed è quella usata qui, ma nei lavori di M2 - T9 e T10 ho messo `controlli-commerciale.sql` e `controlli-quarantena.sql` in una cartella `db/prova/` che non esisteva: da spostare in `db/prove/` (e correggere i due documenti), se Firas è d'accordo.
6. **Costo per contatto e picco di presenza** sono nella seconda parte, qui sopra (M2 - T13).

## Aggiornamento del 21/11/2026: «venduto» vuol dire firmato

`kpi.saturazione` (V011) e `kpi.ricavo_per_mq` (V011, V014) contavano come venduto ogni contratto non annullato, quindi anche un preventivo «da firmare» o «in approvazione», scaduto o no (l'assunzione 2 di «Saturazione» e il testo sopra: «un contratto non annullato»). `kpi.rinnovi` (V013) e `kpi.costo_per_contatto` (V015) contavano già solo i firmati, e l'API e l'app danno libero lo stand di un preventivo scaduto: con i contratti 2026 i numeri non tornavano. Sul 2024 e sul 2025 non cambia niente, perché sono tutti firmati. Firas ha deciso il 21/11 (`docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`) che «venduto» vuol dire contratto firmato: lo fa la migrazione `V018__kpi_solo_contratti_firmati.sql` (stesse colonne, solo il filtro). La prova è `db/prove/kpi_solo_firmati.sql`: prima di V018 fallisce (stand 2 invece di 0 e 20 m² invece di 0, per un preventivo da firmare e uno scaduto), dopo passa.
