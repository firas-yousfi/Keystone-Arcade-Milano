# M9 - T18 · Speech della presentazione finale

Autore: Vincenzo Angellotti (BID) · fatto il 9/12/2026 · ramo `m9-t18-speech-della-presentazione-finale`

**Relatori** (9/12): **Vincenzo Angellotti** presenta le slide; **Andrea Asselle** fa tutta la demo dal vivo, dal PC collegato al proiettore, e la racconta mentre la fa. Due voci sole: niente passaggi di parola durante la demo.

**Durata:** 15 minuti: 3:45 di apertura, 7:00 di demo dal vivo, 3:30 di chiusura e 45 secondi di margine. I tempi sono **misurati**: alla prova generale del 9/12 (M9 - T20), con il cronometro, corrispondono a quelli scritti qui.

**Cosa si proietta:** la presentazione in HTML `presentazione-finale.html`, con i colori del sito. Si apre nel browser e si mette a schermo intero con **F**. Ci si muove con **→** e **←**, **N** mostra le note di chi parla e **T** avvia il cronometro. I pulsanti della slide 5 aprono la demo in una scheda nuova; finita la demo si torna con **Alt+Tab**.

Come si legge: il testo normale è quello da dire; *le righe in corsivo sono le azioni sullo schermo*.

## La tabella dei tempi

| Ora | Slide | Parte | Chi | Durata |
|---|---|---|---|---|
| 0:00 | 1 | Apertura ad effetto: il problema | Vincenzo | 1:00 |
| 1:00 | 2 | La richiesta e la risposta | Vincenzo | 1:15 |
| 2:15 | 3 | Come l'abbiamo costruito | Vincenzo | 0:45 |
| 3:00 | 4 | Oltre la commessa | Vincenzo | 0:45 |
| 3:45 | 5 | Demo · Prima: vendere lo stand | Asselle | 2:30 |
| 6:15 | 5 | Demo · Durante: la fiera in tempo reale | Asselle | 2:30 |
| 8:45 | 5 | Demo · Dopo: i risultati | Asselle | 2:00 |
| 10:45 | 6 | Errori trovati e risolti | Vincenzo | 1:15 |
| 12:00 | 7 | Cosa non c'è, cosa proponiamo | Vincenzo | 0:45 |
| 12:45 | 8 | Chiusura ad effetto | Vincenzo | 1:15 |
| 14:00 | 9 | Il team, poi le domande | Vincenzo | 0:15 |

Tempi per persona: Vincenzo 7:15 (slide 1–4 e 6–9) · Asselle 7:00 (tutta la demo). Totale 14:15: restano 45 secondi di margine per gli imprevisti della demo dal vivo.

## Prima di cominciare (preparazione)

La demo segue le istruzioni di M9 - T19 (Alessio, `istruzioni-demo-finale.md`): se un dettaglio qui sotto non coincide, vale T19.

- **Simulatore (Vincenzo):** la mattina dell'11/12 lo lancio da casa, prima di uscire: giorno 20/12/2025, velocità 5×, dalle 9:30 alle 13:30. Quando ha finito, il cruscotto «Simulati» del 20/12/2025 mostra le 13:30. Lo azzero io dopo la demo.
- **Passaggio di oggi (Vincenzo):** prima della presentazione mando il passaggio ai varchi del biglietto `T25000001` (id `S-PROVA-1`, origine simulatore), altrimenti la scansione allo stand risponde «il biglietto non è entrato oggi».
- **Chi tocca cosa:** Vincenzo cambia le slide (telecomando o tastiera) e porta la presentazione fino alla slide 5; da lì Asselle guida il PC e il telefono della scansione, e a fine demo torna sulla presentazione con Alt+Tab.
- **Schede aperte e utenti già entrati**, nell'ordine della demo. Le password stanno nel posto privato del team, mai a schermo:
  1. app Power Apps: un utente commerciale con la licenza (Asselle);
  2. Approvazioni: chi fa il direttore commerciale scritto in Gestione;
  3. sito, home pubblica, **in una finestra privata** (così si vede come un visitatore);
  4. cruscotto come `demo.staff`, sul 20/12/2025 con «Simulati»;
  5. telefono con la pagina di scansione dello stand `P1-Z91` (mai `P1-A12`: le sue 1.005 visite non vanno toccate);
  6. portale come `demo.espositore1` (ESP9001, stand `P1-Z91`);
  7. Power BI, sulla pagina del confronto delle edizioni.
- **Piano B:** se manca la rete o Azure non risponde, si passa alla presentazione `presentazione-finale-piano-b.pptx` con le schermate vere, oppure al sistema in locale (`piano-b-senza-rete.md`).

---

## Vincenzo · apertura, richiesta, architettura, oltre la commessa (0:00 – 3:45)

**[0:00] Slide 1 · «18 dicembre, ore 9:00.» · 1:00**

*Slide 1 già a schermo intero. Si aspetta il silenzio.*

Diciotto dicembre, ore nove. *(pausa)* Si aprono i cancelli di ARCADE Milano: tre giorni, tre padiglioni, centotrenta stand, più di cinquantamila presenze.

*→ compare «Fino a ieri».*

Fino a ieri tutto questo si gestiva con Excel, file separati ed email. La biglietteria, i tornelli, gli scanner degli stand e gli espositori non si parlavano: nessuno sapeva davvero quanta gente c'era, né quale numero fosse quello giusto.

*→ compare «Da oggi».*

Da oggi c'è un solo sistema, per fare due cose: vendere gli stand e capire i numeri. Prima, durante e dopo la fiera.


**[1:00] Slide 2 · La richiesta e la risposta · 1:15**

*→ slide 2. Si indica una riga alla volta.*

Ci avete chiesto cinque cose, e per ognuna c'è una prova.

Vendere gli stand: c'è l'app Back-office, con il preventivo, lo sconto oltre il 10% che passa dall'approvazione, la firma, l'acconto e il rinnovo. Il preventivo di controllo su P1-A07 dà 30.704,40 euro, lo stesso valore calcolato a mano.

Sapere quanta gente c'è: il cruscotto dello staff, con l'avviso al 90%. Alle 13:30 del 20 dicembre 2025 dice 19.243 presenze, uguali ai dati veri.

Le visite a ogni espositore: il portale, dove ognuno vede solo il suo stand. P1-A12, per esempio, ha 1.005 visite in tre giorni.

Confrontare le edizioni: il report Power BI per la direzione e la campagna di rinnovo. Nel 2025 hanno rinnovato 70 espositori su 88.

E i numeri che tornano: oggi vista SQL, Power BI, cruscotto e portale danno lo stesso valore. Zero differenze.

**[2:15] Slide 3 · Come l'abbiamo costruito · 0:45**

*→ slide 3.*

Come ci siamo riusciti? Con un database solo e un'API sola. Le regole e i controlli stanno nell'API, in un posto solo; l'app, i flussi, il sito e Power BI la usano tutti. Per questo ogni schermata mostra lo stesso numero. I dati entrano grezzi, passano dalle regole e diventano puliti; quello che non torna va in quarantena, con il motivo, e non si butta mai.

**[3:00] Slide 4 · Oltre la commessa · 0:45**

*→ slide 4.*

Oltre a quello che ci avete chiesto, abbiamo aggiunto quattro cose che ci sembravano utili per la fiera. Una pagina pubblica, «La fiera adesso», che dice ai visitatori quanto è pieno ogni padiglione: è online dal 9 dicembre. Un simulatore, che rilegge la giornata vera del 2025 come se fosse dal vivo. La planimetria in 3D. E la scansione delle visite direttamente dal telefono dell'espositore. Ma è meglio vederle: Andrea, tocca a te.

---

## Asselle · tutta la demo (3:45 – 10:45)

**[3:45] Slide 5 · Demo «Prima: vendere lo stand» · 2:30**

*→ slide 5. Clic su «Apri l'app commerciale» (o Alt+Tab sulla scheda dell'app). Si apre la Home dell'app.*

Siamo nell'ufficio vendite. Questa è l'app Back-office.

*Menu → Planimetria → vista 3D. Si entra in un padiglione.*

Questa è la planimetria in 3D: in verde gli stand liberi, in giallo quelli in preventivo, in rosso i venduti. Tocco uno stand e vedo subito metri quadri, tipo e prezzo di listino.

*Si sceglie lo stand indicato in T19 e si crea il preventivo con lo sconto del 15%.*

Faccio un preventivo e metto uno sconto del 15%. Oltre il 10% il sistema non mi lascia firmare: serve l'approvazione del direttore commerciale.

*Clic su «Chiedi approvazione». Si passa alla scheda Approvazioni: il direttore approva con un commento.*

La richiesta arriva al direttore, che approva e scrive il motivo. Tutto resta tracciato.

*Si torna nell'app: il preventivo è «da firmare». Firma e acconto.*

Ora si firma: lo stand diventa venduto, e l'acconto del 30% si registra qui. Le vendite 2026 sono chiuse dal 3 dicembre, quindi questo è già un contratto 2027, con la prelazione per chi aveva lo stand fino al 31 marzo 2027. Se due persone provano ad assegnare lo stesso stand, il sistema lo blocca.

Ora che lo stand è venduto, vediamo la fiera.

**[6:15] Demo «Durante: la fiera in tempo reale» · 2:30**

*Alt+Tab sulla finestra privata con la home pubblica (o «Apri il sito» dalla slide 5).*

Questa è la pagina che vede un visitatore, dal telefono o dal computer, senza registrarsi. Oggi dice «Oggi non ci sono ancora dati sull'affollamento», ed è giusto: i dati veri arrivano dai tornelli, e la fiera comincia il 18. Dal primo ingresso, ogni padiglione avrà il suo livello, regolare, affollato o pieno, e la pagina dirà dove conviene andare. Solo livelli, nessun numero.

*Alt+Tab sul cruscotto (demo.staff), 20/12/2025, «Simulati», ore 13:30.*

Per farvi vedere come sarà, lo staff usa il simulatore: rilegge la giornata vera del 20 dicembre 2025. Alle 13:30 ci sono circa diciannovemila persone in fiera, e un padiglione supera il 90% della capienza: il cruscotto lo segnala subito. È una stima, perché i tornelli registrano gli ingressi e non le uscite: ogni persona conta per quattro ore dal varco da cui è entrata.

*(Se c'è tempo: «Apri il sito» con `?origine=simulatore&giorno=2025-12-20` da staff: la home con i livelli e l'avviso giallo «Anteprima con dati simulati».)*

*Si prende il telefono con la pagina di scansione dello stand P1-Z91 e si scansiona il biglietto T25000001.*

E questo è l'espositore. Dal suo telefono scansiona il biglietto di un visitatore: «visita registrata», con l'ora del server e non quella del telefono. Non serve nessuna licenza: è una pagina web. Se il biglietto non fosse entrato oggi dai tornelli, la visita verrebbe rifiutata.

E questa visita adesso la vede l'espositore.

**[8:45] Demo «Dopo: i risultati» · 2:00**

*Alt+Tab sul portale (demo.espositore1).*

Sono l'espositore dello stand P1-Z91. Nel portale vedo le visite al mio stand, giorno per giorno e ora per ora: c'è anche quella appena registrata.

*Nella barra degli indirizzi si aggiunge `codice_stand=P1-Z92` e si ricarica.*

E se provassi a guardare il concorrente cambiando l'indirizzo? Vedo sempre e solo il mio stand: chi sei lo decide l'accesso, non l'indirizzo.

*Alt+Tab su Power BI, pagina del confronto delle edizioni.*

Questa è la direzione. Il report confronta le edizioni: nel 2025 la saturazione degli spazi è al 70,8%, contro il 66,1% del 2024, e il ricavo è di 171 euro al metro quadro, contro 159. Ogni contatto raccolto agli stand è costato 396,28 euro, e 70 espositori su 88 hanno già rinnovato.

Questi sono i risultati. Vincenzo, ti ripasso la parola.

---

## Vincenzo · errori risolti, cosa non c'è, chiusura e il team (10:45 – 14:15)

*Alt+Tab sulla presentazione, → slide 6.*

**[10:45] Slide 6 · Errori trovati e risolti · 1:15**

Questi numeri li possiamo mostrare con tranquillità perché li abbiamo messi alla prova, e abbiamo trovato degli errori veri. Ve ne raccontiamo tre.

Il simulatore veniva contato come se fossero visitatori: le presenze 2025 salivano da 54.619 a 75.932. Ora gli indicatori contano solo le letture reali.

I preventivi non firmati venivano contati come venduti, e gonfiavano saturazione e ricavo. Ora venduto vuol dire contratto firmato.

E il costo per contatto si calcolava sulle persone, 400,56 euro, invece che sui contatti: ora è 396,28, un contatto per indirizzo e per espositore.

Oggi, tra vista SQL, Power BI, cruscotto e portale: zero differenze.

**[12:00] Slide 7 · Cosa non c'è, cosa proponiamo per il 2027 · 0:45**

*→ slide 7.*

Vi diciamo anche cosa non c'è. Il passaporto del visitatore, gli sconti progressivi e la classifica non sono stati approvati: se li volete, si possono riprendere. I tornelli ci danno solo gli ingressi, quindi la presenza è una stima: con le uscite diventerebbe una misura. I messaggi dei flussi partono dall'account di una persona: meglio un account di servizio. E il connettore usa una chiave condivisa, da sostituire con credenziali personali. Dal 15 dicembre l'ambiente di sviluppo si sospende: dove ospitare il sistema lo decide Factory Studios.

**[12:45] Slide 8 · Conto alla rovescia · 1:15**

*→ slide 8. Il conto alla rovescia scorre fino alle 9:00 del 18 dicembre. Si lascia scorrere qualche secondo in silenzio.*

Tra una settimana, alle nove, i tornelli di ARCADE Milano si accendono.

*Clic su «Accendi la fiera» (oppure →): i padiglioni P1, P2 e P3 si accendono uno dopo l'altro.*

E in quel momento, senza che nessuno apra un file Excel, la pagina della fiera si colora da sola: P1, P2, P3, minuto per minuto.

*(pausa)*

Prima, durante e dopo la fiera: un solo sistema. Ogni numero che avete visto oggi ha la sua prova scritta nel repository.

**[14:00] Slide 9 · Il team · 0:15**

*→ slide 9: il team, con le foto e il logo. Restiamo tutti e sette davanti, e su questa slide si resta durante le domande.*

Noi siamo Keystone: sette persone, due squadre. Il nome viene dalla chiave di volta, la pietra che tiene insieme l'arco: per noi è il modello dati.

---

## Le domande probabili, e chi risponde

**«Perché la pagina pubblica dice "nessun dato"?»** (Vincenzo)
Perché i dati veri arrivano dai tornelli, e la fiera è il 18–20 dicembre. Fino ad allora, chi non è entrato vede solo la situazione reale di oggi, cioè nessun dato. Con l'accesso dello staff e il simulatore si vede come sarà.

**«Se all'uscita si legge il QR, perché stimate le presenze?»** (Vincenzo)
Perché le letture delle uscite non ci sono arrivate: abbiamo solo gli ingressi. Per questo ogni persona conta per quattro ore dal varco da cui è entrata, ed è una stima. Con le uscite diventerebbe una misura, ed è una delle proposte per il 2027.

**«Che differenza c'è fra visitatori unici, presenze e picco?»** (Vincenzo)
Sono tre misure diverse: 49.441 visitatori unici (le persone), 54.619 presenze (i passaggi validi ai varchi) e il picco delle 13:30, circa 19.200, che è la stima delle persone in fiera nello stesso momento.

**«Perché la scansione dello stand è una pagina web e non sta in Power Apps?»** (Vincenzo)
Perché in fiera deve essere immediata dal telefono, usare l'ora del server e non richiedere una licenza Power Apps a ogni persona allo stand.

**«E se scansiono un biglietto che non è ancora in biglietteria?»** (Vincenzo)
La pagina risponde «registrata», ma la visita va in quarantena e non conta finché il biglietto non arriva con la biglietteria di fine giornata.

**«Il sito è accessibile?»** (Vincenzo)
È fatto per le regole europee di accessibilità (WCAG 2.2 AA): contrasto del testo misurato, si usa con la sola tastiera, si legge da telefono senza zoom e le animazioni si fermano con un pulsante.

**«Servono licenze Microsoft?»** (Asselle)
Per sviluppo e prove abbiamo usato il piano Developer. In produzione chi usa l'app e i flussi ha bisogno delle licenze Power Apps e Power Automate adatte, e chi legge il report di una licenza Power BI. Espositori e staff usano solo il sito: per loro nessuna licenza. Il 26/11 avete scritto che alle licenze pensate voi.

**«La planimetria 3D si apre dal sito?»** (Asselle)
Sì, dalla Gestione c'è il pulsante che apre l'app, ma serve un utente dell'organizzazione con la licenza: chi non ce l'ha vede la schermata di accesso Microsoft.

**«Come proteggete i dati dei minori?»** (Vincenzo)
Il database segna come minori le fasce 0-7, 8-13 e 14-17 e nei biglietti non ci sono dati personali. I contatti 2025 non hanno la colonna email, e i 14–17 anni restano in quarantena: non arrivano mai agli espositori.

**«Un espositore può vedere i dati di un concorrente?»** (Vincenzo)
No. L'API ricava l'espositore dall'accesso e ignora l'indirizzo: le chiamate che non gli spettano rispondono 403, e senza accesso 401.

**«Perché il costo per contatto è 396,28 e non 400,56 euro?»** (Vincenzo)
Perché dal 26/11 un contatto si conta una volta per indirizzo e per espositore: i contatti sono 1.684, non 1.666 persone.

**«Cosa succede dopo il 15 dicembre?»** (Vincenzo)
Si sospende l'ambiente di sviluppo della Power Platform. Il sistema ve lo consegniamo l'11/12 con il README per rifarlo da zero; dove ospitarlo lo decidete voi.

**«Il passaporto e gli sconti progressivi ci sono?»** (Asselle)
No: non sono stati approvati al SAL del 5/11. Sono proposte per il 2027.

## Da dove vengono i numeri

| Numero | Dove si verifica |
|---|---|
| 30.704,40 € (P1-A07) | `docs/lavoro-svolto/M8/prova-prima.md` (30/11) |
| 19.243 presenze alle 13:30 | `docs/lavoro-svolto/M8/prova-durante.md` (1/12) |
| 1.005 visite P1-A12 · 70 su 88 rinnovi | `docs/lavoro-svolto/M8/prova-dopo.md` |
| 0 differenze | `docs/lavoro-svolto/M9/confronto-dei-numeri.md` (5/12) |
| 54.619 → 75.932 | `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md` |
| 400,56 € → 396,28 €, 1.684 contatti | `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md` |
| 70,8% / 66,1%, 171 / 159 €/m² | `docs/lavoro-svolto/M8/copione-demo.md` e `docs/lavoro-svolto/M9/report-aggiornato.md`: da ricontrollare sul report alla prova generale |
| 49.441 visitatori unici, 54.619 presenze | `docs/lavoro-svolto/M8/riconciliazione-numeri.md` |

## Cosa ho deciso

Le scelte sono di Firas, del 9/12; le motivazioni sono in `docs/decisioni/2026-12-09-presentazione-finale-in-html.md`.

- **La presentazione è in HTML, con i colori del sito.** Si proietta `Presentazione finale/presentazione-finale.html`, al
  posto del PowerPoint del 7/12 (`docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`).
- **I PowerPoint restano come piano B.** `presentazione-finale.pptx` e `presentazione-finale-piano-b.pptx` stanno accanto
  all'HTML e non cambiano.
- **I relatori sono due.** Vincenzo presenta le slide; Andrea Asselle fa tutta la demo.
- **Foto del team e logo fuori dal repository.** L'HTML li legge da una cartella `foto/` accanto al file, che resta solo
  sul PC della presentazione. Senza la cartella, la slide del team mostra le iniziali.
- **L'indirizzo di Azure e il link «Riproduci» dell'app ARCADE restano nell'HTML.** Servono ai pulsanti della demo, il
  repository è privato e l'indirizzo di Azure è già in altri cinque file. La regola di M9 - T25, niente indirizzo di
  Azure, vale solo per lo storico, e infatti questo file non lo contiene.

**Come ho controllato i due file** (9/12):
- i due comandi di prova della scheda di M9 - T18 danno 0 sullo speech: niente chiocciole, quindi niente email, e né il
  nome dello strumento né password scritte. Il secondo comando dà 0 anche sull'HTML;
- nell'HTML non c'è nessuna immagine incorporata (`data:image`). Le chiocciole dell'HTML sono solo regole CSS (caratteri,
  animazioni, larghezze dello schermo), nessuna email; le righe lunghe in base64 sono i caratteri `woff2`;
- nessun file di `foto/` è nel repository;
- aperto in Chrome scorrendo tutte le nove slide e con le note aperte:
  - senza `foto/`, nessun errore JavaScript; la console segnala solo gli otto file di `foto/` che mancano, e la slide
    del team mostra le iniziali;
  - con una cartella `foto/` di prova (fuori dal repository), 0 errori.

## Cosa resta aperto

- **Confermato da Firas alla prova generale del 9/12:**
  - l'ordine delle slide: Keystone e il team sono alla fine, non all'inizio come il 7/12, e non c'è «le scelte»;
  - la frase sulla presenza come stima, per le uscite che mancano (slide 7 e demo «Durante»), che il 7/12 era tolta.

  Dettagli in `docs/decisioni/2026-12-09-presentazione-finale-in-html.md`.
- **Tempi** misurati con il cronometro alla prova generale del 9/12 (M9 - T20): corrispondono a quelli della tabella.
- **Percorso della demo «Prima»:** stand, cliente e importi del contratto 2027 da allineare alle istruzioni di M9 - T19.
- **Power BI:** l'indirizzo del report va scritto in cima a `presentazione-finale.html` (oggi il pulsante è spento).
