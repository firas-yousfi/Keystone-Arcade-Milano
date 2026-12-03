# M8 - T13 · Speech del SAL (4 dicembre)

Autore: Firas Yousfi, con l'assistente AI. Data: 2/12/2026. File interno: non va nel Word del cliente. Il Word dello speech si crea con `_fuori-repository/presentazione-sal/crea-word.mjs`.

Tre persone parlano e fanno la demo: **Andrea Comin**, **Albert Buche Spinu** e **Babacar Sy** (decisione di Firas, 2/12 sera). La presentazione intera, slide e demo, dura **circa 12–13 minuti**, al massimo 15.
Ognuno ha la sua parte: prima le sue slide, poi lo stacco *«Passo la parola a…»*, poi quello che dice durante la demo. Le parti in *corsivo* sono quello che si fa sullo schermo.
Come si avvia la demo è in `istruzioni-demo.md` e `istruzioni-pc-demo.md`. I numeri sono quelli delle prove di M8 (`prova-prima.md`, `prova-durante.md`, `prova-dopo.md`).

## Il tempo

| Da | Cosa | Chi | Durata |
|---|---|---|---|
| 0:00 | Slide 1: ARCADE Milano e le tre fasi | Andrea Comin | 0:45 |
| 0:45 | Slide 2: come è fatto | Andrea Comin | 1:00 |
| 1:45 | Slide 3: i numeri | Albert | 0:50 |
| 2:35 | Slide 4: dati puliti, persone protette | Babacar | 0:45 |
| 3:20 | Slide 5: la demo, tre fasi, tre persone | Andrea Comin | 0:10 |
| 3:30 | **Demo: Prima** | Babacar | 2:35 |
| 6:05 | **Demo: Durante** | Andrea Comin | 2:05 |
| 8:10 | **Demo: Dopo** | Albert | 2:10 |
| 10:20 | Slide 6: cosa non c'è e dopo l'11/12 | Andrea Comin | 0:50 |
| 11:10 | Slide 7: cosa ci serve da voi | Albert | 0:40 |
| 11:50 | Saluto e domande | Andrea Comin | 0:05 |

Totale 11:55 senza i passaggi di mano e senza imprevisti. Con i passaggi si arriva a circa 12–13 minuti: restano 2 o 3 minuti di margine.
Andrea Comin parla circa 5 minuti, Albert 3:40, Babacar 3:20.

**Se si è in ritardo,** si taglia in quest'ordine: (1) le due righe sulla coda delle anomalie in «Prima»; (2) i tre avvisi in «Durante»; (3) la prova del `codice_stand` in «Dopo»; (4) la slide 2 si ferma alla prima frase. I numeri chiave non si tagliano.

## Andrea Comin

Parli circa 5 minuti: le slide 1, 2 e 5, la demo «Durante», la slide 6 e il saluto. Dopo di te parlano Albert (slide 3) e Babacar (slide 4).

### Prima della demo

#### Slide 1 · ARCADE Milano e le tre fasi (0:45)

«Buongiorno. Siamo il team Keystone: tre del percorso BID e quattro del BAD. Oggi vi presentiamo ARCADE Milano, una piattaforma che serve a due cose: vendere gli stand e capire i numeri della fiera. Copre le tre fasi che ci avete chiesto. **Prima**: la vendita di uno stand, dal preventivo al contratto. **Durante**: l'affluenza e le visite agli stand, in tempo reale. **Dopo**: il riepilogo all'espositore, il confronto fra le edizioni e il rinnovo. Parliamo in tre: Babacar, Albert e io. Quattro minuti di slide e il resto dal vivo.»

#### Slide 2 · Come è fatto (1:00)

«Come è fatto, in una riga: Power Apps, un connector, un'API in Java e **un solo database** PostgreSQL. Ogni numero ha una sola definizione, scritta in una vista; Power BI, cruscotto e portale leggono la stessa vista, quindi non possono dire cose diverse. I dati dei vostri file passano da tre strati: grezzo, regole, e poi pulito oppure quarantena. Una riga che non torna non sparisce mai in silenzio. I ruoli sono in tabella: amministratore, commerciale, staff, espositore. Il BAD ha costruito app, flussi e report; il BID i dati, l'API e le pagine web.»

> Passo la parola ad Albert, per i numeri.

*Ascolti Albert (slide 3) e Babacar (slide 4).*

#### Slide 5 · La demo, tre fasi, tre persone (0:10)

«Tre fasi, tre persone: Babacar la vendita, io la fiera, Albert i risultati.»

> Passo la parola a Babacar, per la demo «Prima».

*Ascolti la demo «Prima» di Babacar.*

### La demo · Durante (2:05)

*Scheda 3, il cruscotto. Giorno 20/12/2025 e «Simulati». Prima: telefono 1 pronto sulla pagina di scansione, telefono 2 con i tre avvisi, QR del biglietto `T25000001` su un secondo schermo.*

1. (0:25) «Durante la fiera lo staff guarda il cruscotto. Qui stiamo riproducendo il 20 dicembre 2025: un simulatore rilegge gli ingressi veri e li manda all'API come se arrivassero adesso.»
2. (0:30) «Il picco: **19.243 persone alle 13:30**. Il padiglione 1 è al 95,8 per cento della capienza, il 2 al 92,7, il 3 è affollato all'84,5. Oltre il 90 per cento la banda diventa rossa.»
3. (0:25) *Sul telefono 2: i tre avvisi.* «Quando un padiglione supera la soglia parte un avviso, **uno per padiglione**, non uno a ogni controllo.»
4. (0:35) *Telefono 1: `scansione.html?stand=P1-Z91`, QR del biglietto `T25000001`.* «Allo stand il personale scansiona il biglietto dal telefono: *Visita registrata*, con l'**ora del server** e non quella del telefono.»
5. (0:10) «Quella visita è già nei numeri dell'espositore.»

> Passo la parola ad Albert, per i risultati.

*Ascolti la demo «Dopo» di Albert, che finisce con «Torniamo alle slide».*

### Dopo la demo

#### Slide 6 · Cosa non c'è, e dopo l'11/12 (0:50)

«Cosa sappiamo che non c'è. Il picco è una stima: la permanenza di quattro ore non è misurata. Il formato dei codici dei biglietti 2026 lo abbiamo ipotizzato: una T e delle cifre. I messaggi automatici partono dall'account di una persona e vanno spostati su un account di servizio. Il blocco dopo cinque password sbagliate sta in memoria. **L'11 dicembre consegniamo** il repository, con le istruzioni per rifare tutto da zero. **Dal 15 dicembre** l'ambiente Developer di Microsoft si sospende: app e flussi vanno importati in un altro ambiente. L'API e il database sono su Azure: chi li gestisce da lì in poi lo decide Factory Studios.»

> Passo la parola ad Albert, per quello che ci serve da voi.

*Ascolti la slide 7 di Albert.*

#### Saluto (0:05)

«Grazie. Siamo a disposizione per le domande.»

## Albert

Parli circa 3 minuti e 40: la slide 3, la demo «Dopo» e la slide 7. Prima di te parla Andrea Comin (slide 1 e 2).

### Prima della demo

#### Slide 3 · I numeri (0:50)

«Gli indicatori che la direzione ci ha chiesto. **Visitatori unici**: 41.434 nel 2024 e 49.441 nel 2025. **Presenze**, cioè i passaggi validi ai varchi: 45.670 e 54.619. **Saturazione** degli stand: dal 66,1 al 70,8 per cento. **Ricavo per metro quadro**: da 159 a 171 euro. Il picco del 20 dicembre 2025 è una stima: 19.243 persone alle 13:30, con una permanenza di quattro ore che voi ci avete confermato come valore di partenza. Il **costo per contatto** del 2025 è 396 euro e 28 centesimi, su 1.684 contatti. Sono letti da una sola vista: nella demo li ritrovate nel cruscotto e nel portale.»

> Passo la parola a Babacar, per i dati e le persone.

*Ascolti la slide 4 di Babacar, la slide 5 di Andrea Comin, la demo «Prima» di Babacar e la demo «Durante» di Andrea Comin.*

### La demo · Dopo (2:10)

*Scheda 4, il portale, finestra privata, `demo.espositore1`. Power BI aperto sul confronto 2024–2025, già aggiornato: non premere «Aggiorna».*

1. (0:30) «Questo è il portale dell'espositore Demo Uno: vede solo il suo stand, **P1-Z91**, con le visite per giorno e per ora. Sono 1.103: una in più, quella di prima.»
2. (0:25) *Nell'indirizzo si aggiunge `?codice_stand=P1-Z92`.* «Se provo a chiedere lo stand di un altro cambiando l'indirizzo, il sistema ignora la richiesta e mostra comunque solo il mio. Gli altri espositori non si vedono.»
3. (0:35) *Scheda 5, Power BI, confronto 2024–2025.* «Per la direzione: la saturazione passa dal 66,1 al 70,8 per cento, il ricavo per metro quadro da 159 a 171 euro, il costo per contatto è 396 euro e 28.»
4. (0:35) *Pagina dei rinnovi.* «E il rinnovo: **70 espositori su 88** del 2024 sono tornati, il 79,5 per cento; 18 persi, per 131 mila euro; 40 nuovi, per 195 mila. Nell'app, chi ha uno stand nel 2026 ha la prelazione per rinnovarlo fino al 31 marzo 2027.»
5. (0:05) «Torniamo alle slide.»

> Passo la parola ad Andrea Comin, per le slide finali.

*Ascolti la slide 6 di Andrea Comin.*

### Dopo la demo

#### Slide 7 · Cosa ci serve da voi (0:40)

«Due cose ci servono da voi. **Primo**: confermateci il formato dei codici dei biglietti 2026. **Secondo**: le date ufficiali e il listino 2027, che il vostro ufficio commerciale può caricare da solo dalla pagina Gestione. Per il futuro restano il passaporto del visitatore e gli sconti progressivi: li abbiamo solo come proposte, non li abbiamo costruiti.»

> Passo la parola ad Andrea Comin, per il saluto.

## Babacar

Parli circa 3 minuti e 20: la slide 4 e la demo «Prima». Prima di te parlano Andrea Comin (slide 1 e 2) e Albert (slide 3).

### Prima della demo

#### Slide 4 · Dati puliti, persone protette (0:45)

«I dati dei file hanno gli errori dei dati veri. Quello che non torna finisce in **quarantena con il motivo**, e l'ufficio lo corregge o lo esclude dall'app: nessuna riga sparisce. **Ogni espositore vede solo il suo stand**: l'abbiamo provato con due espositori sull'ambiente pubblicato. I **minori** sono tutelati: non si associano dati personali e i contatti fra 14 e 17 anni restano in quarantena, senza email. Dietro ci sono 378 test automatici senza errori e una pull request per ogni task. Ora vi facciamo vedere come funziona.»

> Passo la parola ad Andrea Comin, per presentare la demo.

*Ascolti la slide 5 di Andrea Comin: ti passa la parola per la demo.*

### La demo · Prima (2:35)

*Scheda 2, l'app. Planimetria. Andrea Comin ha l'app Approvazioni aperta sul telefono: è lui il direttore commerciale.*

1. (0:20) «Siamo nell'app del back-office. Scelgo lo stand **P1-A07**: 144 metri quadri, angolo, libero.»
2. (0:30) *Nuovo preventivo: arredo base, allaccio 6 kW, sconto 10%.* «Il listino fa 34.116 euro, con il 10 per cento l'imponibile è **30.704 euro e 40**. Il preventivo nasce *da firmare*: fino al 10 per cento non serve approvazione.»
3. (0:25) *Secondo preventivo sullo stand P1-A09, sconto 15%, pulsante Chiedi approvazione, **una volta sola**.* «Con il 15 per cento l'imponibile è **28.998 euro e 60** e il preventivo va *in approvazione*.»
4. (0:25) «Il direttore commerciale, qui Andrea Comin, riceve la richiesta.» *Andrea Comin approva dal telefono, con il commento «approvo».* «Il preventivo passa a *da firmare*.»
5. (0:30) *Contratto del primo preventivo: firma con il mouse.* «Firmo: contratto *firmato*, lo stand risulta *venduto* e l'acconto ha la sua scadenza.»
6. (0:25) *Scheda Anomalie.* «E se un dato non torna? Qui la coda: ogni riga scartata ha il suo motivo e l'ufficio la corregge o la esclude.»

> Passo la parola ad Andrea Comin, per la fiera.

*Ascolti la demo «Durante» di Andrea Comin e la demo «Dopo» di Albert.*

## Cosa ho fatto, come l'ho provato, cosa ho deciso, cosa resta aperto

- **Fatto.** Lo speech è scritto per tre persone, con i tempi, sulle slide di `presentazione-sal.md` e sul copione di M8 - T10 accorciato da 15 a circa 7 minuti di demo. Il Word (`speech-sal.docx`) ha una sezione per persona: le sue slide, lo stacco «Passo la parola a…», poi la sua parte della demo.
- **Provato.** Non ancora: nessuna prova a voce con il cronometro. I tempi sono stimati sulle parole (circa 140 al minuto). Le prove di M8 - T10, con slide e demo insieme, dicono se si sta nei 15 minuti.
- **Deciso.** I relatori sono Andrea Comin, Albert Buche Spinu e Babacar Sy (Firas, 2/12 sera): ognuno prende una fase della demo e le slide della sua parte. La parte «Prima» era di Andrea Asselle e Firas l'ha passata a Babacar. Firas non parla e decide il piano B; lo sconto lo approva Andrea Comin dal telefono (cambiato il 3/12: prima era Firas). Il passaporto e gli sconti si citano solo come proposte. La domanda su ambiente e licenze dopo il 15/12 è tolta: dopo l'11/12 ci pensa il cliente.
- **Aperto.** Albert, Andrea Comin e Babacar non hanno provato la demo: le prove servono soprattutto a loro. Babacar deve avere l'app aperta con il suo account e vederla prima con Andrea Asselle. La prova con il cronometro; i numeri della slide 3 vanno riletti quando Andrea Comin chiude il confronto dei numeri (M8 - T4).
