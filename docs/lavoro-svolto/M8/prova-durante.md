# M8 - T7 · Prova «durante»

Autore: Vincenzo Angellotti (BID). Prova fatta il 1/12/2026 sull'ambiente pubblicato (Azure), dalle 16:14 alle 21:35 circa.
L'allerta l'ha gestita Andrea Asselle. Il documento dice cosa è stato fatto, come è stato provato, cosa è stato deciso e
cosa resta aperto.

## In breve

| | |
|---|---|
| Intervallo simulato | 20/12/2025, dalle 09:30 alle 14:00 (`[09:30, 14:00)`), a 5×, `origine = simulatore` |
| Tempo impiegato dal simulatore | **54 min 0 s** (partito alle 16:14:35, finito alle 17:08:36) |
| Mandato | 19.970 letture in 2.846 blocchi (tutte accettate dall'API, 0 già viste, 0 scartate); 9.198 visite registrate, 0 rifiutate |
| Presenze stimate alle 13:30 | **19.243** (P1 13.406, P2 3.893, P3 1.944), uguali ai dati veri |
| Picco di persone entrate in un'ora | **7.544** alle 10:00, uguale ai dati veri |
| Allerta (soglia di prova 80%) | **3 avvisi, uno per padiglione**, nessuna ripetizione |
| Visite da telefono su `P1-Z91` | 2, alle 21:16 (ora del server); il portale passa da 1.102 a **1.104** |
| Pulizia | Le due visite da telefono tolte per id, poi `--azzera`: nessun evento simulato rimasto; portale di `P1-Z91` di nuovo a 1.102; dati veri invariati |

## Cosa ho fatto

1. **Controllo prima di partire, in sola lettura su Azure** (una transazione `READ ONLY`):
   - la domanda di `docs/lavoro-svolto/M7/simulatore.md`, «Quali portali vedrebbero le visite simulate»: **nessuno**. I
     contratti 2026 validi erano solo `C2026-9001` (`P1-Z91`) e `C2026-9002` (`P1-Z92`), su stand senza visite nel 2025;
   - nessun evento simulato nel database (letture e visite, pulito e grezzo), nessuna lettura simulata del 20/12/2025;
     `S-PROVA-1` e `S-PROVA-2` mai usati;
   - `C2026-9001` firmato su `P1-Z91`; `demo.staff` e `demo.espositore1` (`ESP9001`) attivi, con password;
   - visite di partenza di `P1-Z91`: 1.102 (i 27 conteggi demo del 2026 di M8 - T11), nessuna visita singola.
2. **Simulatore** su Azure, da `caricamento/`, con `--giorno=2025-12-20 --velocita=5 --da=09:30 --a=14:00 --non-locale`.
   Indirizzo dell'API, chiave dei varchi e amministratore del database solo dall'ambiente, caricati da un file fuori dal
   repository con `node --env-file` (le variabili sono quelle che il simulatore legge).
3. **Due passaggi accettati di oggi**, subito dopo la partenza (16:14:41), a `POST /api/ingressi` con la chiave dei varchi:
   `S-PROVA-1`/`T25000001` e `S-PROVA-2`/`T25000002`, varco `P1-Nord`, esito `OK`, `origine = simulatore`. Risposta `200`:
   2 ricevute, 2 accettate.
4. **Cruscotto** (`demo.staff`): giornata del 20/12/2025 con «Simulati», e il giorno di oggi con i due passaggi di prova.
5. **Allerta** (flusso di M5 - T4, Andrea Asselle): acceso alle 16:15 con `origineDiProva = simulatore`,
   `giornoDiProva = 2025-12-20`, `sogliaDiProva = 0,8`.
6. **Due telefoni** su `scansione.html?stand=P1-Z91`, con il QR dei due biglietti.
7. **Portale** (`demo.espositore1`): visite di `P1-Z91`.
8. **Pulizia:** le due visite fatte col telefono (per id, dal pulito e dal grezzo), poi l'azzeramento del simulatore;
   controlli dopo. Il flusso l'ha spento Andrea Asselle alle 21:40, con variabili e stato rimessi.

## Passi

| Passo | Atteso | Ottenuto | Esito |
|---|---|---|---|
| 1. Ramo | `m8-t7-prova-durante` da `origin/main`, spinto | Creato con `--no-track` e spinto prima di tutto | ✅ |
| Prima di partire: portali esposti | Nessun espositore vede le visite simulate | Nessuno (0 contratti 2026 validi su stand con visite 2025) | ✅ |
| Prima di partire: eventi simulati | Nessuno | 0 letture e 0 visite simulate, pulito e grezzo | ✅ |
| 2. Simulatore 09:30–14:00 a 5× | Circa 54 minuti, letture accettate | 54 min 0 s; 19.970 letture accettate, 0 scartate; 9.198 visite, 0 rifiutate | ✅ |
| 2. Allerta accesa | Flusso con soglia bassa sui dati simulati | Acceso alle 16:15 da Andrea Asselle (soglia 0,8, origine `simulatore`, giorno 20/12/2025) | ✅ |
| 3. Presenze alle 13:30 | Circa 19.200 | 19.243 (P1 13.406, P2 3.893, P3 1.944), uguali a `reale` | ✅ |
| 3. Picco | Intorno alle 13:30 | Presenze stimate: picco 19.243 alle 13:30; persone entrate in un'ora: 7.544 dalle 10:00. Uguali a `reale` | ✅ |
| 3. Curva | Le presenze crescono come quelle vere | Nella vista, dalle 09:30 alle 13:55, 0 punti diversi tra `reale` e `simulatore` (ogni 5 minuti, per padiglione) | ✅ |
| 3. Colori alle soglie | Le percentuali cambiano colore (affollato dal 70%, soglia al 90%) | Verificati sul 20/12/2025 con «Dati reali»: la giornata simulata è azzerata e nella vista è identica alla reale in tutti i punti. Banda rossa in alto «Soglia del 90% superata: P1 al 95,8% · P2 al 92,7%»; P1 95,8% e P2 92,7% con etichetta rossa «soglia superata»; P3 84,5% con etichetta gialla «affollato»; 19.243 alle 13:30 e 7.544 dalle 10:00 | ✅ |
| 3. Giornata nel cruscotto | Il cruscotto mostra i dati simulati | Sì, ma la giornata va scelta a mano: 20/12/2025 e «Simulati» (o l'indirizzo con `?giorno=2025-12-20&origine=simulatore`). Aperto senza scelta mostra oggi con i dati reali | ⚠️ (vedi Problemi) |
| 4. Un avviso per padiglione | Un avviso per padiglione, non uno a ogni controllo | 3 email alla casella del team: P1 alle 16:45 (11.577 su 14.000, 82,7%), P2 alle 16:45 (3.372 su 4.200, 80,3%), P3 alle 16:55 (1.911 su 2.300, 83,1%). Nessuna ripetizione | ✅ |
| 4. Nessun avviso prima della soglia | L'avviso arriva solo dopo che le presenze simulate superano la soglia | Ogni avviso è al primo controllo dopo il passaggio dell'80% (vedi sotto) | ✅ |
| 4. Esecuzione del flusso | Condizione vera: email e stato aggiornato | Nella cronologia: «Condizione» vera, «Invia un messaggio di posta elettronica (v2)» e «Aggiorna una riga» riusciti | ✅ |
| 5. Passaggi di oggi | `200`, 2 accettate | `200`: ricevute 2, accettate 2, già viste 0, scartate 0. Nel cruscotto di oggi: 2 presenti in P1 alle 16:15 | ✅ |
| 5. Telefono 1 | «Visita registrata» con l'ora del server | iPhone 15 Pro, Safari, QR di `T25000001`: «Visita registrata» alle 21:16 | ✅ |
| 5. Telefono 2 | «Visita registrata» con l'ora del server | Samsung Galaxy S25, Samsung Internet, QR di `T25000002`: «Visita registrata» alle 21:16 | ✅ |
| 5. Telefono Android con Chrome | Provare la pagina su Chrome per Android (Novità del 29/11, punto 4) | Provato da Firas Yousfi dopo la prova | ✅ |
| 5. Nel database | Due visite `reale` su `P1-Z91`, ora del server | 2 righe in `pulito.visita` (21:16:02 e 21:16:42), `scansionato_da = stand`; 2 chiamate nel grezzo; nessuna quarantena | ✅ |
| 6. Portale | Le due visite in più, edizione 2026 | `demo.espositore1`: 1.104 visite (1.102 + 2), «martedì 1 dicembre: 2», fascia delle 21 con 2. Le visite simulate non compaiono | ✅ |
| 8. Visite da telefono tolte | Solo quelle due, dal pulito e dal grezzo | Contate in sola lettura, poi tolte per id (prima a secco): 2 dal pulito e 2 dal grezzo; visite orarie e quarantena invariate | ✅ |
| 8. Azzeramento | Solo gli eventi simulati | 19.972 letture (le 19.970 del simulatore e `S-PROVA-1`/`S-PROVA-2`) e 9.198 visite, pulito e grezzo; quarantena 0. Invariati: `visita_oraria` 2.504 righe e 37.132 scansioni (54 demo), letture reali 102.746, quarantena delle altre fonti 105 | ✅ |
| 8. Dopo la pulizia | Nessun evento simulato; portale a 1.102; dati veri come prima | 0 letture e 0 visite simulate, `S-PROVA` assenti; 20/12/2025 `reale`: 19.243 alle 13:30, 7.544 in un'ora; presenze 2025: 54.619. Portale di `demo.espositore1`: 1.102 visite in 3 giorni, il 1° dicembre non c'è più | ✅ |
| 8. Flusso spento | Flusso spento, variabili vuote e `0` | Confermato da Andrea Asselle alle 21:40: flusso spento, `origineDiProva` e `giornoDiProva` vuote, `sogliaDiProva` a `0`, stato dei tre padiglioni rimesso a non avvisato | ✅ |

### Avvisi e soglia

Il simulatore è partito alle 16:14:35 con l'orologio della fiera alle 09:30 e un minuto vero vale cinque minuti della
fiera. Sulla curva del 20/12/2025 (uguale per `reale` e `simulatore`) il primo punto sopra l'80% della capienza è:

| Padiglione | Sopra l'80% dalle (fiera) | Ora vera corrispondente | Avviso arrivato |
|---|---|---|---|
| P1 | 11:55 | 16:43:35 | 16:45 |
| P2 | 12:05 | 16:45:35 | 16:45 |
| P3 | 12:30 | 16:50:35 | 16:55 |

Ogni avviso arriva al primo controllo del flusso (ogni 5 minuti) dopo il passaggio della soglia; nessuno prima. I valori
delle email non sono un punto della griglia di 5 minuti: per il simulatore l'API dà le presenze all'ultima lettura
arrivata (`docs/lavoro-svolto/M7/simulatore.md`). P2 alle 16:45 è già all'80,3% perché l'ultima lettura era fra il
punto delle 12:00 e quello delle 12:05.

## Immagini

Il cruscotto sul 20/12/2025 con «Dati reali» (identico al simulato, che è azzerato), alle 13:30:

![Cruscotto del 20/12/2025: banda rossa per P1 e P2, P3 affollato, 19.243 alle 13:30](immagini/cruscotto-20-12-2025-dati-reali.png)

| Cruscotto, oggi con i due passaggi di prova | Esecuzione del flusso |
|---|---|
| ![Cruscotto di oggi: 2 presenti in P1 alle 16:15](immagini/cruscotto-oggi-ingressi-di-prova.png) | ![Esecuzione del flusso: condizione vera, email e riga di stato](immagini/allerta-esecuzione-flusso.png) |

| iPhone 15 Pro, Safari | Galaxy S25, Samsung Internet |
|---|---|
| ![iPhone con Safari: visita registrata alle 21:16](immagini/iphone15pro-safari-registrata.png) | ![Galaxy S25 con Samsung Internet: visita registrata alle 21:16](immagini/s25-samsung-internet-registrata.png) |

| Portale di `P1-Z91` dopo le due visite | Portale di `P1-Z91` dopo la pulizia |
|---|---|
| ![Portale di P1-Z91: 1.104 visite, 2 il 1 dicembre alle 21](immagini/portale-p1-z91.png) | ![Portale di P1-Z91 dopo la pulizia: 1.102 visite in 3 giorni](immagini/portale-p1-z91-dopo-pulizia.png) |

L'immagine del Galaxy S25 è ritagliata sul solo riquadro «Visita registrata».

| Avviso P1 | Avviso P2 | Avviso P3 |
|---|---|---|
| ![Avviso del padiglione P1](immagini/allerta-p1.png) | ![Avviso del padiglione P2](immagini/allerta-p2.png) | ![Avviso del padiglione P3](immagini/allerta-p3.png) |

Nelle immagini non ci sono dati personali: niente indirizzi email, nomi di visitatori o contatti. Gli utenti sono quelli
di prova.

## Come l'ho provato

- **Numeri:** in sola lettura sul database di Azure (transazioni `READ ONLY`), sulle viste `kpi.presenze_stimate` e
  `kpi.picco_presenza`, confrontando `reale` e `simulatore` sul 20/12/2025, e su `kpi.presenze_giornaliere` per il totale
  2025. Il portale l'ho ricontrollato su `pulito.visite_per_ora`, la vista che legge.
- **Avanzamento:** dalle righe che il simulatore stampa ogni 10 minuti della fiera (09:30 → 10:20 → 11:10 → 12:00 →
  12:50 → 13:40 → 14:00), tutte con 0 scartate.
- **Telefoni, cruscotto, portale e allerta:** a mano, con le schermate qui sopra. Le email le ha ricevute la casella del
  team.
<!-- solo team -->
- **Cancellazione delle visite da telefono:** con uno script temporaneo, fuori dal repository, in una sola transazione:
  prende solo gli `id_visita` dati (9199 e 9200), e solo se sono visite `reale` di oggi su `P1-Z91` di `T25000001` o
  `T25000002` senza righe in quarantena; cancella quelle righe di `pulito.visita` e le loro chiamate di
  `grezzo.visite_api` (`id_ricezione` 9205 e 9206); annulla se le visite reali e le chiamate reali non calano
  esattamente di 2 o se `visita_oraria` o la quarantena cambiano. Prima a secco, poi davvero.
<!-- fine solo team -->

## Cosa ho deciso

- **Intervallo 09:30–14:00**, come suggerisce la task: la stima a 4 ore conta chi è entrato nelle quattro ore prima, e
  14:00 chiude dopo il picco delle 13:30. Circa 54 minuti, come nel copione della demo.
- **I due passaggi di oggi con `origine = simulatore` e `id_evento` che comincia con `S-`**: così `--azzera` li toglie
  con gli altri eventi del simulatore e non serve un'altra cancellazione.
- **Le visite da telefono si tolgono per id**, dopo un conteggio in sola lettura, e non con una condizione larga: la
  pagina non manda `origine` e le salva come `reale`, come le visite vere.
- **Le credenziali** si caricano con `node --env-file` da un file fuori dal repository, solo nei comandi che servono.

## Problemi trovati

1. **Android con Chrome:** non provato nella prova del 1/12; lo ha provato poi Firas Yousfi. Provati nella prova:
   Safari su iPhone e Samsung Internet su Galaxy S25 (anche il 26/11, `docs/lavoro-svolto/M7/pagina-di-scansione.md`).
2. **Mittente delle email dell'allerta:** arrivano dall'account Outlook collegato al flusso (quello di Babacar), non da
   un account di servizio. È il punto 3 di «Cosa resta aperto» di `docs/lavoro-svolto/M5/allerta-soglia.md`: decide il
   team.
3. **Nel cruscotto la giornata simulata va scelta a mano:** senza scelta il cruscotto apre oggi con i dati reali. Per la
   demo va scelto 20/12/2025 e «Simulati», oppure aperto l'indirizzo con `?giorno=2025-12-20&origine=simulatore`. Va
   scritto nel copione (M8 - T10). Nessuna correzione del codice in questa task.

## Cosa resta aperto

1. **Mittente dei messaggi dell'allerta:** arrivano dall'account di chi ha creato il flusso, non da un account di servizio (problema 2): decide il team.
2. **Cruscotto:** la giornata simulata si sceglie a mano (problema 3); il 2/12 è stata scritta nel copione della demo.
