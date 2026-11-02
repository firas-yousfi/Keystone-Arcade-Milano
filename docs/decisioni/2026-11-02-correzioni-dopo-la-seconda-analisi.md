# Correzioni dopo la seconda analisi delle task

Fatto il 2/11/2026 da Firas Yousfi, dopo che Andrea Asselle ha trovato il «sei regole» al posto di «cinque» in M2 - T2. Tutte le 94 task sono state riguardate di nuovo: struttura, rami e consegne, giorni della settimana, domande citate, file prodotti e attesi, dipendenze, conteggi dichiarati. In più ogni numero citato nelle task è stato ricalcolato dai file del cliente (`dati/originali/`).

Stato: `[DECISO]` le correzioni della sezione 2 e le decisioni della sezione 3.

## 1. Cosa è stato ricalcolato dai dati

Tornano tutti: righe, ordini e codici sconto di biglietteria; letture dei tornelli e varchi; visite agli stand (2.451 righe, 36.213 scansioni, 84 stand, `P1-A12` 1.005 visite); contratti, righe, imponibili, saturazione, ricavo per m² con e senza sponsorizzazioni, sconti, ritardi degli acconti, classi L, M, S e primi tre per classe, correlazione 0,93, costo per contatto (18,43 € e 18,90 €), visitatori unici e presenze giornaliere. Le differenze trovate sono nella sezione 2 (69 fasce, 90 m²) e nella sezione 3 (7.693).

## 2. Correzioni fatte (19 file di task più `README-STATO.md`)

| Task | Errore | Correzione |
|---|---|---|
| M2 - T12 | «69 fasce mancanti»: la riga delle 08:00 è fuori dalla griglia 09:00–18:00, quindi nella griglia ci sono 2.450 righe e le mancanti sono **70** (84 × 30 − 2.450). M1 - T4 lo aveva segnalato, la task no | 70, con la nota che l'analisi conta anche la riga delle 08:00 |
| M2 - T7 | «righe grezze = ingressi + rientri + rifiutate + quarantena» non torna: mancano le doppie letture (regola Q-TOR-09) e le 35 letture con codice assente sono già fra le rifiutate | Uguaglianza riscritta con i numeri: 39.438 + 924 + 6.232 + 230 = 46.824 (2024) e 47.098 + 1.117 + 7.521 + 256 = 55.992 (2025) |
| M2 - T7 | «doppie letture entro circa 6 secondi: 924 e 1.117»: con 6 secondi sono 918 e 1.115; 924 e 1.117 tornano con 10 | 10 secondi, come Q-TOR-09 |
| M2 - T16 | Le righe in quarantena «note» non includevano le 70 letture dei tornelli con codice assente (Q-TOR-06) | Aggiunte |
| M2 - T11 | Passo 5 «crea il ruolo di sola lettura»: lo crea già M2 - T3 | Passo 5 dice di controllare il ruolo e dargli i permessi sulle viste |
| M1 - T5 | «13 chiamate, 1 proposta» e «almeno 13 schede», ma dopo l'aggiunta del passaporto sono **14 chiamate e 2 proposte** | Numeri e comando di prova aggiornati |
| M3 - T3 | Obiettivo: «due amministratori e i sei colleghi come maker» (8 persone), il passo 4 dice cinque maker (7 persone in tutto) | «gli altri cinque» |
| M3 - T10 | «le nove operazioni rispondono dall'API vera» il 12/11: sull'API vera ci sono solo le sei commerciali (M3 - T8 e T9); anomalie e presenze le scrivono M7 - T8 e M7 - T4 dopo il 23/11 | Sei operazioni provate, le tre di M7 segnate «da riprovare» |
| M4 - T3 | Il contratto del SAL 2 si prova con il preventivo di controllo (sconto 10%), che nasce «in approvazione» e non si può firmare finché non c'è M5 - T1 (13/11, dopo M4 - T3 e il giorno del SAL 2) | Il contratto si firma con sconto 5% (imponibile 32.410,20 €); il 10% resta «in approvazione» e la firma è rifiutata |
| M7 - T6 | Prova e «Fatto quando» con il simulatore, che arriva il 30/11 (M7 - T5) dopo questa task (26/11) | Prova sul giorno 20/12/2025 già caricato; la prova in diretta resta in M8 - T7 (come già per M5 - T4) |
| M8 - T4 | Passo 4 con il simulatore, nello stesso giorno in cui arriva (30/11) e senza dipendenza | Prova sul giorno già caricato |
| M7 - T2 | «conseguenze su … T12 e T14»: dopo lo scambio dei codici del 31/10 la task dei codici sconto è T13 e T14 è la raccolta | T13 |
| M7 - T12 | «primi 10 stand grandi in media 90 m²»: sono 92,8 | 93 m² |
| Raccolte M1, M2, M3, M4, M7, M8, M9 | «Risultati attesi» incompleti: mancavano 2, 3, 7, 1, 2, 2 e 1 file prodotti dalle task della macrotask (per esempio `dati-di-prova.md`, le specifiche e i congelamenti) | Elenchi completi, uguali ai file di «Cosa produrre» |

## 3. Decisioni di Firas del 2/11 e cosa è cambiato

1. **Il picco orario è in persone: 8.647.** Il 7.693 dell'analisi §7 sono le letture accettate ai varchi alle 10 di sabato 20/12/2025, comprese doppie letture e componenti dei Family. Con le regole di M2 - T7 (un ingresso per biglietto e giorno, Family = 4 persone) le persone sono 8.647 (6.622 biglietti). Cambiato in M1 - T2, M2 - T13, M6 - T3, M7 - T4, M7 - T5 e M8 - T7.
2. **Dati reali e simulati hanno un campo `origine`.** Il simulatore (M7 - T5) rilegge il 2025, che è già nel database (M2 - T7): ingressi e visite hanno la colonna `origine` (`reale` o `simulatore`, predefinita `reale`) e `GET /api/presenze` ha il parametro facoltativo `origine`. Le doppie letture si cercano solo dentro la stessa origine. Le visite simulate sono anonime (i conteggi 2025 non hanno il codice del biglietto), si rileggono dal pulito (la riga da 912 non si rimanda) e il vincolo unico su biglietto, stand e giorno vale solo quando il codice c'è. Per le visite chi scansiona diventa un altro campo, `scansionato_da` (`visitatore` o `stand`), perché `origine` ora vuol dire reale o simulatore. Cambiati M1 - T5 (prima del congelamento del contratto), M3 - T4, M2 - T1, T3, T7, T12 e T13, M7 - T4, T5, T6, T7 e T11, M8 - T7 e T10. M8 - T7 parte da 09:30 e non da 12:00, perché la stima a 4 ore conta chi è entrato nelle quattro ore prima (09:30–14:00 a 5× sono circa 54 minuti: per la demo il simulatore parte prima, M8 - T10).
3. **Il linguaggio degli adattatori si sceglie in M3 - T1** (Firas, 4/11), insieme all'hosting, con tre opzioni: Java, SQL puro con `psql`, Node.js. M3 - T1 passa da 1 a 2 ore. M2 - T6, T8, T9 e T12 ne dipendono; M2 - T6, T7 e T9 e M7 - T5 non dicono più «fermati se manca».
4. **Giorni d'acquisto e rinnovi.** La domanda del brief «in quali giorni il pubblico compra i biglietti» non ha una vista: è uno scarto dichiarato al SAL 1 (sesto scarto in M1 - T8) e non si costruisce. I rinnovi invece non sono dati mancanti (70 su 88 si ricalcolano dal foglio dei contratti) ma servono alla demo (M6 - T4, M8 - T8, M8 - T10): la vista `kpi.rinnovi` la scrive Vincenzo in M2 - T16, che passa da 4 a 6 ore, con una migrazione nuova (`V008`) e `docs/lavoro-svolto/M2/vista-rinnovi.md`. M6 - T4 ne dipende.
5. **I 9 contratti 2024 senza aggancio per nome:** 6 si collegano (hanno un contratto 2025 con lo stesso stand e `rinnovo = 1`, ricontrollato sui dati) e 3 (C2024-0028, C2024-0037, C2024-0056, nessun contratto 2025) restano «da collegare» nella quarantena del collegamento (Q-COM-06 di M1 - T4, che contava 9: ora 3, IN ATTESA C11). M2 - T8: 85 agganciati su 88; M2 - T9 e T16 contano i 3 collegamenti in quarantena.
6. **M3 - T8 e M2 - T9** (10/11): M3 - T8 restituisce 20 voci e 130 stand, che carica M2 - T9 lo stesso giorno. Nessuna data cambia: se M2 - T9 non è pronta, M3 - T8 prova con listino e planimetria caricati a mano nel database di sviluppo.
7. **Punti minori, tutti fatti:** M2 - T14 non cita più le viste di M2 - T11 e T13; M8 - T11 non dice più di servire M8 - T5; in M2 - T10 e T16 le righe «escluse» sono righe della quarantena con stato `esclusa` e non si contano due volte; i file e i rami di M7 - T11 e T12 hanno i nomi del passaporto (`m7-t11-proposta-passaporto-qr-per-stand-e-un-timbro-al-giorno`, `m7-t12-proposta-passaporto-sconto-2027-e-classifica-per-classe`).

**Ore.** M3 - T1 (Firas) +1 h e M2 - T16 (Vincenzo) +2 h. Il margine di Firas scende di un'ora: 0 a fine settimana del 2/11, −2 al 9/11 e al 23/11. Vincenzo resta in positivo in tutte le settimane del piano attuale.

**GitHub.** Dopo l'unione si rilancia lo script che allinea le issue: porta le ore nuove (M3 - T1 e M2 - T16) e i link ai file di M7 - T11 e T12 rinominati.
