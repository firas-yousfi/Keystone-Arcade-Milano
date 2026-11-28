# Preventivo nell'app (M4 - T2)

Schermata «Preventivo» dell'app ARCADE Back-office (ambiente ARCADE-dev, soluzione ARCADE). Si sceglie uno
stand libero dalla planimetria e l'espositore dall'anagrafica, si aggiungono extra, sponsorizzazioni e sconto,
e si vede un'anteprima. «Salva» fa **una sola chiamata** `creaPreventivo` con testata e righe; gli importi
veri li calcola l'API.

## Cosa ho fatto

- **Collegato l'app al connector** «ARCADE Milano» (nell'app si chiama `ARCADEMilanoAPI`). In `App.OnStart`
  ho sostituito i dati d'esempio di listino, condizioni e stand con le chiamate `leggiListino` e
  `elencoStand`, e ho aggiunto l'anagrafica con `elencoEspositori`. Restano d'esempio solo i tre utenti
  (`colUtente`) e il ruolo di prova (`varRuolo`), perché servono a provare i pulsanti per ruolo.
- **Costruito la schermata Preventivo** (`PreventiviScreen`, 92 controlli, senza contenitori).
- **Aggiunto «Crea preventivo»** al pannello dello stand della Planimetria, solo per gli stand `libero` e solo
  per `commerciale` e `amministratore`.
- **Corretto il Listino**: le maggiorazioni ora leggono `percentuale` (contratto 1.1.0) e non più
  `prezzo_unitario_eur`, che per quelle voci è vuoto.
- **La Planimetria ricarica gli stand** dall'API ogni volta che si apre.

## Come si usa

1. Da **Planimetria** si tocca uno stand libero e si preme **Crea preventivo**. Se si arriva da Home →
   Preventivi senza aver scelto uno stand, la schermata dice «Nessuno stand scelto» e propone «Scegli dalla
   planimetria».
2. Si sceglie l'**espositore** (il menu parte vuoto: finché non lo si sceglie, «Salva» è disattivato).
3. **Extra:** allaccio elettrico (Nessuno, 3 kW, 6 kW), fibra, arredo base (quantità = m² dello stand),
   pass aggiuntivi (0-20), parcheggio (0-3).
4. **Sponsorizzazioni:** sei pacchetti, con la disponibilità letta dal listino come tetto della quantità.
5. **Sconto:** 0, 5, 10, 15 o 20%. Il 25% non si può scegliere.
6. Nell'**anteprima** compaiono area, maggiorazione, extra, sponsorizzazioni, totale a listino, sconto,
   imponibile, IVA a parte e totale con IVA. Con sconto oltre il 10% il badge diventa «In approvazione» e
   compare l'avviso che serve il direttore commerciale.
7. **Salva.** Dopo il salvataggio compare il riquadro verde con i valori calcolati dall'API (numero del
   contratto, stato, imponibile a listino, imponibile, IVA, totale con IVA, validità) e la frase che dice se
   l'anteprima coincide. «Nuovo preventivo» riporta alla Planimetria.

![Caso di controllo](immagini/preventivo-caso-di-controllo.png)
![Sconto 15%: in approvazione](immagini/preventivo-approvazione.png)

## Cosa calcola l'anteprima

L'anteprima è una stima. I valori sono formule con nome in `App.Formulas`, che leggono il listino e le scelte
fatte, e che non scrivono mai nell'API. Prezzi, percentuali, aliquota IVA e validità **non sono scritti
nell'app**: arrivano dal listino.

| Voce | Formula | Dove prende i valori |
|---|---|---|
| Area | m² dello stand × prezzo della voce `SPAZIO-P1`, `SPAZIO-P2` o `SPAZIO-P3` | stand scelto, `colListino` |
| Maggiorazione | area × `percentuale` della voce `MAGG-ANGOLO`, `MAGG-PENISOLA` o `MAGG-ISOLA`; stand in `linea`: nessuna (0,00 €) | posizione dello stand, `colListino` |
| Extra | somma di quantità × prezzo delle righe `EX-` scelte | `colRighe`, `colListino` |
| Sponsorizzazioni | somma di quantità × prezzo delle righe `SP-` scelte | `colRighe`, `colListino` |
| Totale a listino | area + maggiorazione + extra + sponsorizzazioni | |
| Sconto | totale a listino × sconto scelto | |
| Imponibile | totale a listino × (1 − sconto) | |
| IVA, a parte | imponibile × aliquota (`aliquota_iva`, 0,22, confermata dal cliente il 26/11) | `colParametri` |
| Totale con IVA | imponibile × (1 + aliquota) | |
| Stato alla creazione | «Da firmare» fino alla soglia, «In approvazione» oltre (`soglia_sconto_senza_approvazione`, 0,10) | `colParametri` |
| Validità | `validita_preventivo_giorni` (30); dopo il salvataggio, `valido_fino_al` dell'API | `colParametri`, risposta |

Le righe mandate all'API sono solo extra e sponsorizzazioni, con `quantita` intera di almeno 1. L'area e la
maggiorazione le aggiunge il server partendo dallo stand. Lo sconto viaggia come frazione (0,10, non 10).

## Come vengono gestiti gli errori

L'errore di una chiamata al connector arriva all'app come `FirstError`, con il codice HTTP in
`Details.HttpStatusCode` e il testo dell'API in `Details.HttpResponse` (un JSON con il campo `errore`). La
formula di «Salva» legge questi due valori e li mostra in un riquadro rosato sotto il pulsante. Il testo è
**quello dell'API**, già in italiano; cambia solo il titolo.

| Codice | Titolo del riquadro | Testo (dall'API) |
|---|---|---|
| 409 | Conflitto con lo stato attuale | «Stand già venduto nell'edizione 2026.» (vale anche per sponsorizzazioni oltre la disponibilità) |
| 422 | Dati non validi | «Sconto oltre il 20%: non ammesso.» |
| 403 | Operazione non consentita | «Utente non riconosciuto: non ha un ruolo.» |
| 401 | Accesso non riuscito | «Non autenticato: manca la chiave o l'utente.» |
| altro | Errore | il testo dell'API; se non si legge, «Non è stato possibile salvare il preventivo. Riprova tra poco.» |

Dopo un **409** l'app ricarica gli stand, la carta dello stand mostra lo stato vero e «Salva» si disattiva.
«Salva» resta visibile e attivo negli altri errori, così si può correggere e riprovare.

![Errore 409](immagini/preventivo-errore-409.png)
![Errore 403](immagini/preventivo-errore-403.png)

Nelle foto di approvazione e degli errori si vede una casellina «0» fuori posto a sinistra delle
sponsorizzazioni: era un campo spostato per sbaglio in Studio, corretto dopo.

## Come l'ho provato

Dal vivo, in Studio, sull'API vera (connessione «ARCADE Milano»).<!-- solo team --> I contratti creati sono nel database
condiviso (vedi «Cosa resta aperto»).<!-- fine solo team -->

| Prova | Come | Esito |
|---|---|---|
| Caso di controllo | `P1-A07` (144 m², angolo), arredo base, allaccio 6 kW, sconto 10% | Anteprima 34.116,00 € a listino e **30.704,40 €** di imponibile. L'API: contratto `C2026-0001`, «da firmare», imponibile a listino 34.116,00 €, imponibile 30.704,40 €, IVA 6.754,97 €, totale con IVA 37.459,37 €, valido fino al 20/12/2026. L'app dice che coincidono |
| Sconto 15% | `P1-A09`, stesse scelte | `C2026-0002`, **«in approvazione»**, imponibile 28.998,60 €, IVA 6.379,69 €, totale con IVA 35.378,29 €; l'avviso del direttore commerciale compare |
| Maggiorazione | `P1-A08` (144 m², linea) e `P1-A11` (36 m², penisola), senza salvare | linea: maggiorazione «(nessuna)» 0,00 €; penisola: area 6.840,00 € + 15% = 1.026,00 €, totale 7.866,00 € |
| Errore 409 | con la lista stand ancora «libero», il preventivo sullo stesso stand creato prima dal Test del connector (`P1-A10`, poi `P1-A08`); poi «Salva» nell'app | riquadro «Conflitto con lo stato attuale», «Stand già venduto nell'edizione 2026.». Live monitor: 409 |
| Errore 422 | opzione 25% aggiunta **in modo temporaneo** ai tasti dello sconto; «Salva» | «Dati non validi», «Sconto oltre il 20%: non ammesso.». L'opzione è stata tolta; **non ho una foto** |
| Errore 403 | email del criterio del connector cambiata in `nessuno@esempio.test` e poi rimessa al valore di prima; «Salva» su `P1-A11` | «Operazione non consentita», «Utente non riconosciuto: non ha un ruolo.» |
| Una sola chiamata | Live monitor aperto mentre si salva `P1-A09` | **una** riga di rete `creaPreventivo`, stato 201, 416 ms, dal pulsante `btnPrevSalva`. Dopo il salvataggio l'app rilegge gli stand con `elencoStand`: è una lettura, non un secondo salvataggio |
| Dati dopo il salvataggio | Planimetria dopo i salvataggi | 126 liberi, 4 in preventivo; `P1-A10` mostra il contratto `C2026-0003` |

![Live monitor: una sola chiamata](immagini/live-monitor-una-chiamata.png)
![Live monitor: errore 409](immagini/live-monitor-errore-409.png)
![Planimetria con stand in preventivo](immagini/planimetria-stand-in-preventivo.png)
![Preventivo, stand libero e espositore da scegliere](immagini/preventivo-stand-libero.png)

Controlli sull'app:

- **Compilazione** pulita su tutti i file.
- **Accessibilità:** nessun errore (`AccessibleLabel` sui controlli senza testo; i controlli moderni non hanno
  `TabIndex`).
- **App Checker:** 5 avvisi `CollectingReadOnlyTable`: `colUtente`, `colListino`, `colCondizioni` (già in M4 - T1),
  `colParametri` e `colEspositori`. Sono raccolte lette una volta all'avvio, come stabilito il 24/10.
- **Ordine dei controlli** (che fa da sovrapposizione): riletto dalla sessione e uguale a quello scritto, 0
  differenze, in due letture consecutive e dopo il salvataggio. Vedi «Cosa ho deciso».

## Cosa ho deciso

Scelte di Andrea Asselle (20/11)<!-- solo team -->, da confermare dove segnato<!-- fine solo team -->:

1. **Dopo «Salva» la lista degli stand si ricarica** con `elencoStand`. Per questo il 409 non si può provocare
   ripetendo lo stesso stand dall'app: l'ho provato creando il contratto dal Test del connector.
2. **Funzioni fuori dal corso**, perché servono davvero: `Sum` (totali delle righe scelte) e `ParseJSON` (per
   leggere il messaggio dell'API dall'errore). `ShowColumns` non serve più: il menu degli espositori usa
   `ItemDisplayText`. Già nel vocabolario di Andrea: `IfError`, `With`, `Collect`.
<!-- solo team -->
3. **Nessuna esportazione della soluzione in Git** in questa pull request: la task non la chiede, e Firas
   decide quando farla per tutta M4.
4. **Connessione.** L'app usa la connessione «ARCADE Milano» del connector. Delle tre connessioni dell'account
   di Andrea, «Arcade flusso» e «ARCADE Milano» danno 200 e «ARCADE Vera» dà 401 (chiave non valida).
<!-- fine solo team -->
5. **Variabili.** `varStandPreventivo` (globale: la scrivono Planimetria e Preventivi, la leggono due
   schermate), `ctxSconto`, `ctxEsito` e `ctxErrore` (di contesto), e la raccolta `colRighe` (le scelte fatte).
   Le altre sono formule con nome.
6. **Salva disattivato** se non c'è l'espositore o se lo stand non è più `libero`.
7. **Ruolo e utenti.** `colUtente` e `varRuolo` restano d'esempio: lo scelgo io<!-- solo team -->, da confermare,<!-- fine solo team --> perché il
   selettore «Ruolo di prova» serve a provare i pulsanti. Il connector manda sempre la stessa email
   (`amministratore@esempio.test`), quindi in Power Apps tutti risultano lo stesso utente.
8. **L'ordine dei controlli** si rimescola quando si applicano molti controlli nuovi insieme. Ho applicato la
   schermata a gruppi (31, 69, poi 92 controlli) e ripetuto l'applicazione dopo ogni gruppo, verificando
   l'ordine riletto dalla sessione. Con tutti i controlli insieme la rilettura cambiava a ogni lettura.
9. **Dati vecchi in Studio.** Dopo aver cambiato `OnStart` la mappa risultava vuota finché non ho eseguito di
   nuovo `OnStart`: Studio tiene in memoria le raccolte dell'esecuzione precedente. Vale ogni volta che si
   cambia `OnStart`.
10. **Live monitor.** Si apre da «Strumenti avanzati → Apri monitoraggio live»
    ([documentazione Microsoft](https://learn.microsoft.com/en-us/power-apps/maker/monitor-canvasapps)).
    Resta disattivato finché è acceso il coauthoring; l'ho spento per le prove (lo dice un thread della
    community, non la documentazione ufficiale).
11. **Immagini senza dati personali.** Nei riquadri con l'espositore il nome è coperto, come chiede AGENTS.md.

## Cosa resta aperto

1. **Blocco dello stand durante la bozza.** La bozza esiste solo nell'app: lo stand diventa «in preventivo» solo
   con «Salva». Due commerciali possono aprire la stessa bozza e vedere lo stand libero; il secondo a
   salvare riceve il 409, quindi **non si vende mai due volte** lo stesso stand.<!-- solo team --> Per mostrarlo occupato
   mentre qualcuno lo compila serve una riserva sul server (nuova operazione dell'API con scadenza, contratto
   1.2.0 e schema): **decide Firas.** Opzioni: lasciare così; riserva con scadenza; ricarica automatica della
   Planimetria ogni 30 secondi (senza toccare l'API, mostra lo stand occupato dopo «Salva» e non durante la
   bozza; non fatta).<!-- fine solo team -->
<!-- solo team -->
2. **Email fissa nel connector.** Serve il contratto 1.2.0 con `X-Utente-Email` come parametro (già in
   `connettore-prove.md`); decide Firas prima del 27/11.
3. **Aliquota IVA 0,22**: chiuso, confermata dal cliente il 26/11.
4. **Connessioni nell'account di Andrea:** «ARCADE Vera» ha una chiave non valida (401) e «Arcade flusso» ha un
   nome che fa pensare a un flusso che non c'è più. Da sistemare quando le task sono chiuse.
5. **Contratti di prova nel database condiviso:** `C2026-0001` (`P1-A07`), `C2026-0002` (`P1-A09`),
   `C2026-0003` (`P1-A10`) e uno su `P1-A08`, creati dal Test del connector. Vanno cancellati o riusati
   (`C2026-0001` può servire a M4 - T3 per la firma): non l'ho cancellato io, non ho accesso al database.
<!-- fine solo team -->
6. **Non provato dal vivo:** l'aggiornamento della carta dello stand e la disattivazione di «Salva» dopo un 409
   (si prova creando un altro contratto di prova), e il messaggio 401 dentro l'app (visto solo da una sonda).
   Il 422 è provato ma senza foto.
7. **«Riaprire» un preventivo rifiutato** (ricomporlo e rimandarlo) non è in questa task.
<!-- solo team -->
8. **Esportazione della soluzione** in `power-platform/ARCADE/`: non fatta, decide Firas.
9. **I sorgenti `.pa.yaml` dell'app** non sono nel repository: la task non li chiede.
<!-- fine solo team -->
