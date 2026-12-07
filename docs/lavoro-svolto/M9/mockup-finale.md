# Presentazione finale in PowerPoint (M9 - T17, 7/12/2026)

**Chi:** Firas Yousfi (BID), con l'assistente AI. Ramo `m9-t17-mockup-finale`.
**Cosa chiude:** M9 - T17. Sblocca M9 - T18 (speech), M9 - T19 (demo), M9 - T20 (prova generale) e M9 - T4.
È un file interno: non va nel Word per il cliente.

## Cosa è stato fatto

- **`Presentazione finale/presentazione-finale.pptx`**: un PowerPoint, non una pagina HTML (decisione di Firas del 7/12 sera, `docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`). Foto del team e logo sono dentro il file (2,7 MB). Autore Firas Yousfi, azienda Keystone.
- **Nove slide da presentare**, nell'ordine chiesto da Firas: 1 Keystone, 2 il team (sette foto, cosa ha fatto ognuno, come ci siamo divisi il lavoro), 3 cosa ci ha chiesto il cliente e cosa abbiamo consegnato (una prova per riga), 4 come l'abbiamo costruito, 5 le scelte, 6 «Apriamo l'applicazione», **demo dal vivo**, 7 i problemi gravi e risolti (una sola slide, sei problemi), 8 cosa non c'è e cosa proponiamo per il 2027, 9 chiusura.
- **Due file, senza slide nascoste:** `presentazione-finale.pptx` ha solo le nove slide da mostrare (nessuna slide nascosta, nessun collegamento); `presentazione-finale-piano-b.pptx` ha tutte le slide, visibili e in ordine (tredici): le nove più «Le altre scelte» e le schermate di «prima», «durante» e «dopo». Il piano B si usa al posto del file principale se la demo non parte (M9 - T19). Le schermate sono quelle della prova: niente email, password, dati di minori.
- **Due versioni** della parte sulla pagina pubblica, per ognuno dei due file: «pronta, non ancora online» (nel repository; la pagina sta nella slide «Cosa non c'è») e «online» (nella cartella degli strumenti, `_fuori-repository/strumenti-mockup/presentazione-finale/uscita/`: nel file principale una scheda in più in «Apriamo l'applicazione», nel piano B anche la slide «La fiera adesso»). **Dopo M9 - T25 (9/12, ore 11:00) si tiene quella vera e si butta l'altra.**
- **Grafica:** l'impostazione della variante F di `mockup/sito/` (schede di vetro, fondo scuro con macchie di colore) ma con una **palette sobria**: blu notte e verde acqua del logo, celeste per il BID, corallo morbido per il BAD, niente viola e niente neon. Dieci sfondi diversi. Caratteri Segoe UI, Segoe UI Black e Consolas.
- **Note del relatore in ogni slide:** il tempo di ogni slide (in tutto 14 minuti, demo di 5 compresa), i fatti e il file di ogni prova. Non sono il discorso: quello è M9 - T18.

## Cosa ho cambiato dopo la prima versione (richieste di Firas, 7/12 sera)

| Richiesta | Cosa ho fatto |
|---|---|
| Colori troppo neon e troppo viola | Palette nuova (sopra), filo delle schede e macchie di colore più spenti, testo bianco appena meno acceso |
| Parole sottolineate | Erano due cose: i collegamenti messi sul **testo** (PowerPoint li sottolinea e li colora di blu) e la lingua del file («inglese»), che dava la riga rossa dell'ortografia alle parole italiane e ai nomi. Ora i collegamenti stanno su forme trasparenti sopra le schede e i pulsanti, e tutto il testo è segnato italiano e senza controllo ortografico |
| Togliere «Keystone · ARCADE Milano · presentazione finale · 11 dicembre 2026» | Tolta da tutte le slide; tolto anche il numero di slide, perché con le nascoste in ordine avrebbe dei salti |
| Slide 6: schermate tagliate e sfocate | Ora sono intere (nessun ritaglio), dentro una cornice scura, e ridotte alla dimensione giusta (circa 220 punti per pollice), così PowerPoint non deve rimpicciolirle di sette volte. Anche nelle slide nascoste non sono ingrandite oltre 150 punti per pollice |
| Slide 6: la fascia «Dopo la demo torniamo qui» non ha lo stesso margine | Ha gli stessi bordi, lo stesso raggio e lo stesso filo delle schede sopra, e lo stesso spazio (0,24") |
| Slide 9: le ultime schede al limite del margine in basso | I margini sono uguali in tutte le slide: 0,6" in alto, a sinistra, a destra e in basso. Lo script lo controlla su ogni scheda, immagine e testo: nessun avviso |
| Slide nascoste non in ordine | Prima le ho messe al loro posto; poi Firas ha chiesto due file e le slide nascoste non ci sono più (vedi sotto) |
| Le due slide dei problemi diventano una | Una sola, con sei problemi; il posto liberato resta per quello che Firas vorrà aggiungere |
| Non scrivere che mancano le uscite e che la presenza è una stima | Tolte la riga «Le uscite» fra i limiti, la scelta dell'8/11 fra le scelte (al suo posto quella del 16/11 sull'email dei contatti) e le parole «stima» e «stimate» da slide e note. **Il sistema non cambia:** le presenze si calcolano ancora con la permanenza di 4 ore (`esito-sal2.md`) |
| Sfondo troppo ripetitivo | Dieci sfondi diversi: macchie, passaggi di colore, puntini, griglia e anelli concentrici (l'arco della chiave di volta) |

## Dopo l'approvazione (7/12 sera)

Firas ha approvato la presentazione e ha chiesto altre cose:

- **Chiusura senza «grazie».** L'ultima slide ora dice «Un solo sistema per vendere gli stand e capire i numeri. Prima, durante e dopo la fiera.» e poi «Ora le vostre domande.». La seconda scheda non ripete più la frase del progetto: dice che ogni numero mostrato ha la sua prova scritta nel repository (vero: i 72 numeri sono stati cercati nei documenti).
- **Nomi su due righe:** il BID su una riga (Firas Yousfi, Vincenzo Angellotti, Alessio Bonina) e il BAD su un'altra (Andrea Asselle, Andrea Comin, Albert Buche Spinu, Babacar Sy), senza nomi spezzati.
- **Due file al posto delle slide nascoste:** il principale ha solo le slide da mostrare; il piano B ha tutte le slide, visibili. Le schermate di prima, durante e dopo e «Le altre scelte» stanno solo nel piano B. Nel piano B la slide «Apriamo l'applicazione» dice «Ora vi mostriamo l'applicazione» e la fascia «Dopo le schermate»; i pulsanti «Torna» e i collegamenti non ci sono più.

## Come l'ho provato

| Prova | Esito |
|---|---|
| Ogni numero del testo e delle note cercato nei documenti | 72 numeri distinti, 0 non trovati. Con tre numeri sbagliati messi apposta (30.704,41; 19.244; 396,29) il controllo li segnala tutti e tre |
| Le coppie numero-fatto delle slide 3, 7 e 10 lette a mano contro le prove | Coincidono: 30.704,40 € (P1-A07), 19.243 presenze alle 13:30 (13.406 + 3.893 + 1.944), 1.005 visite (268 + 412 + 325), 70 su 88 (79,5%), 396,28 € e 1.684 contatti, 2 stand, 28 m² e 0,6% |
| Comando della task per email e password sul `.pptx` (`unzip -p … \| grep`) | 0 e 0. Su un file fatto apposta con un indirizzo e una password dà 1 e 1 |
| Metadati e nome dello strumento nei file XML | Autore e ultima modifica «Firas Yousfi», azienda «Keystone»; nessun nome dello strumento |
| Collegamenti e slide nascoste | Nessun collegamento e nessuna slide nascosta in tutti e due i file: 9 slide nel principale, 13 nel piano B (14 nella versione online) |
| Lingua | Tutto il testo e le note in `it-IT`, con `noProof` (nessuna riga rossa) |
| Contrasto del testo sul fondo | Da 6,58:1 a 17,43:1 (rosso 6,58, verde acqua 7,33, celeste 8,38, corallo chiaro 8,81); testo scuro sulle pillole da 5,87:1; bianco sulla fascia verde acqua e blu 5,11:1 (minimo 4,5:1) |
| Testo che non entra, riquadri che si sovrappongono, margini | Lo script stima la larghezza di ogni testo, controlla i riquadri e i margini: nessun avviso in tutte e due le versioni. Le 13 slide guardate una per una nelle anteprime del browser |
| Ritaglio delle foto | Calcolato su ogni foto in modo che il viso stia al centro del cerchio (riquadro letto nell'XML) |

**Provato da Firas il 7/12:** ha aperto `presentazione-finale.pptx` in PowerPoint sul suo computer, ha corretto a mano la fascia «Dopo la demo torniamo qui» della slide 6 e ha salvato (era più larga della sua immagine sfumata: 12,133" contro 12,086"). **Non provato, e va fatto:** il piano B in PowerPoint (da qui non si può aprire: sul computer non ci sono Python né LibreOffice e l'apertura automatica di PowerPoint non è stata consentita), quindi **le anteprime sono immagini fatte dallo stesso script e non PowerPoint**; l'apertura su un altro computer, senza le cartelle delle foto (le immagini sono dentro il file, ma va guardato); i caratteri Segoe UI su un Mac; la validazione dello schema del file.

## Cosa ho deciso

- **Formato, ordine e colori:** quelli di Firas (decisione del 7/12 sera). I contenuti sono solo quelli della scaletta di M9 - T16.
- **Problemi: solo gravi e risolti** (scelta di Firas). Sono sei degli otto della scaletta (§5): simulatore contato come visitatori, contratti non firmati contati come venduti, costo per contatto, Power BI con un 2026 diverso, richiesta di approvazione che non partiva, pulsante «Chiedi approvazione» mancante. Fuori: il costo per visita (18,43 € contro 18,90 €) e la modifica che non si salvava, risolti ma meno gravi. Chi vuole rimetterli lo dice.
- **L'errore ancora aperto** (i messaggi dei flussi partono dall'account di una persona e possono finire in Spam) non è fra i problemi ma nella slide «Cosa non c'è», come limite con la proposta (un account di servizio).
- **Per il 2027 solo proposte vere** (Firas, 7/12 sera): nella slide «Cosa non c'è» è stata tolta la riga su date e listino 2027, perché il cliente non ha ancora risposto e una domanda aperta non è una proposta. Restano i valori provvisori di `esito-sal2.md`. Le righe rimaste riempiono lo spazio fino al margine in basso.
- **Scelta sostituita:** al posto della scelta dell'8/11 sulle presenze (che parlava di stima e di uscite) c'è quella del 16/11: l'email dei contatti non entra nel database, e i minori e chi non ha dato il consenso vanno in quarantena (`docs/decisioni/2026-11-16-contatti-2025.md`).
- **Tempi:** circa 14 minuti con la demo sempre in 5 (scaletta aggiornata il 7/12); i relatori non li ho scelti.
- **Power BI:** la slide «dopo» del piano B mostra una **ricostruzione grafica dei numeri della vista**, con la scritta «non è la schermata di Power BI». Se qualcuno del BAD manda una schermata vera, senza dati personali, si sostituisce.
- **Schermate del cruscotto e del portale:** sono quelle delle prove di M8 e M7, con la grafica chiara di allora; i numeri sono giusti. La pagina pubblica (solo versione online) è quella vera di M9 - T24 con dati simulati.

## Cosa resta aperto

1. **Approvato da Firas il 7/12**, dopo la sua correzione a mano della fascia della slide 6: casella di M9 - T17 spuntata in `docs/task/README-STATO.md`.
2. **Prova su un altro computer e in sala** (M9 - T20; finora il file è stato aperto solo sul computer di Firas): PowerPoint, caratteri, schermo, passaggio alla demo con Alt+Tab e ritorno a «Apriamo l'applicazione»; da provare anche il piano B.
3. **Mercoledì, dopo M9 - T25:** tenere una sola versione (quella vera) e controllare la slide «Cosa non c'è».
4. **Uscite e presenze:** nelle slide non se ne parla, ma il sistema conta ancora le presenze con la permanenza di 4 ore finché non arrivano i dati delle uscite (`esito-sal2.md`, punto «Uscite nel 2026»). Se qualcuno lo chiede, la risposta è quella.
5. **M9 - T27 (Vincenzo)** non è ancora unita: `api/arcade/src/main/resources/static/css/affollamento.css` è uguale a prima (ultimo commit `df10d9f`). A fine lavoro va riletta; la presentazione ha una palette sua e quindi non porta correzioni di componenti.
6. **Se Firas ritocca il PowerPoint a mano,** lo script (`_fuori-repository/strumenti-mockup/presentazione-finale/`) non si riesegue sopra. È successo il 7/12 su `presentazione-finale.pptx`: lo script è stato corretto (la fascia riempie esattamente la scheda) e il piano B è stato rigenerato già giusto, mentre il file principale è rimasto quello salvato da Firas, con la fascia della slide 6 più stretta di 0,024" per lato delle schede sopra; tutte le altre slide hanno le stesse misure dello script.
7. **Speech (M9 - T18) e istruzioni della demo (M9 - T19)** seguono l'ordine delle slide; le righe delle task sono già aggiornate.
8. **Schermate in grafica nuova** del cruscotto e del portale, se si vuole che siano identiche al sito (M9 - T28 porta il tema F alle pagine interne): oggi sono in grafica chiara.
