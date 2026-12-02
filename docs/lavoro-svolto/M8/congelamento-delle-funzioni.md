# M8 - T3 · Congelamento delle funzioni

Autore: Firas Yousfi (BID), con l'assistente AI. Data: 26/11/2026.

Da venerdì 27 novembre le funzioni sono congelate: si correggono gli errori e si finisce quello che era già previsto,
non si aggiunge altro. L'elenco di cosa c'è e cosa no, fase per fase, è in
`docs/decisioni/2026-11-26-congelamento-delle-funzioni.md`.

## Cosa ho fatto

- Ho scritto le funzioni presenti per le tre fasi (prima, durante, dopo), ognuna con il suo stato e il criterio di
  accettazione.
- Ho scritto cosa si finisce ancora, cosa non c'è e perché, e i limiti noti.
- Ho confrontato i criteri di accettazione del 2/11 con le decisioni successive e ho segnato quelli superati.
- Per ogni task non spuntata ho scritto se è fatta, fatta in parte, non fatta o non approvata dal cliente.

## Come l'ho provato (26/11)

| Prova | Esito |
|---|---|
| `bash api/arcade/prova.sh` | 378 test, 0 falliti |
| Impronte dei file del cliente | 7 su 7 uguali |
| Database usa e getta da zero: 21 migrazioni e i cinque caricatori | tutti riusciti |
| Prove dei caricatori (biglietteria, tornelli, visite, contatti, rapporto, completa, edizione 2027, demo) | tutte riuscite |
| `db/prove/vincoli.sql` su un database vuoto | 122 controlli, tutti riusciti |
| `isolamento.sql`, `kpi_parte1.sql`, `kpi_parte2.sql`, `kpi_solo_firmati.sql`, `kpi_solo_letture_reali.sql` | riuscite |
| Indicatori letti dalle viste | visitatori 41.434 e 49.441; presenze 45.670 e 54.619; saturazione 66,1% e 70,8%; ricavo per m² 159,15 € e 170,79 €; costo per contatto 396,28 € e per visita 18,90 €; rinnovi 70, persi 18, nuovi 40; `P1-A12` 1.005 visite; picco 19.243 presenze e 7.544 persone in un'ora |
| Criteri CA-04 e CA-09…CA-42, con chiamate vere all'API in locale su quei dati | 29 su 35 passano; i 6 che no (CA-04, 17, 18, 24, 25, 34) sono superati dalle decisioni nella sezione 6 del congelamento. CA-26 è provato con uno sconto del 15%, perché il 10% non manda più in approvazione; di CA-34 non è provata la parte sulla permanenza a 2 ore |
| API pubblicata | cruscotto, portale e scansione rispondono; `/gestione.html` dà `404`: le modifiche del 26/11 non sono ancora online |

I database di prova sono stati cancellati.

**Non provato da me:** l'app di vendita, i flussi e il report in Power BI. Per l'app e il report valgono i documenti di
M4 e M6; per i flussi il controllo del 26/11. Nessuno degli scenari interi delle tre fasi è ancora stato provato: sono
M8 - T6, T7 e T8.

## Cosa ho deciso

- Quello che era previsto prima del congelamento e non è finito si finisce entro la data della sua task, e non conta
  come funzione nuova: il simulatore, le modifiche all'app per disdetta e IVA, le correzioni ai flussi, il report.
- Il passaporto si presenta come proposta con la scheda già nel mockup: nessun prototipo da costruire.
- Una funzione che è in `main` ma non sull'API pubblicata è scritta «non ancora online», non «fatta».
- I criteri del 2/11 non si riscrivono: le correzioni stanno nel congelamento.

## Cosa resta aperto

**Aggiornamento del 2/12:** la pubblicazione e il connector 1.3.0 sono fatti (27/11); i flussi e le tre fasi sono provati (M8 - T6, T7 e T8). Restano il confronto dal vivo dei numeri e il README finale (M8 - T4 e T9). Le voci qui sotto sono quelle del 26/11.

- La pubblicazione con le modifiche del 26/11 e il connector 1.3.0 (M8 - T4). Dopo, le funzioni «non ancora online» vanno
  riprovate sull'indirizzo pubblicato.
- I flussi automatici: finché non sono corretti e provati non si mostrano nella demo.
- Le prove delle tre fasi (M8 - T6, T7, T8), la riconciliazione e l'isolamento (M8 - T4, T5).
