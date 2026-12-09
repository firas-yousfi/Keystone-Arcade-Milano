# La presentazione finale è una pagina HTML con i colori del sito, e parlano in due

Decisione di Firas Yousfi del 9/12/2026, riportata da Vincenzo Angellotti in M9 - T18. Stato: `[DECISO]`.
Riguarda M9 - T17, M9 - T18, M9 - T19 e M9 - T20. Sostituisce in parte
`2026-12-07-presentazione-finale-in-powerpoint.md`: quel file non si riscrive, qui c'è cosa cambia.

## La scelta

- **Il formato.** L'11/12 si proietta `Presentazione finale/presentazione-finale.html`, una pagina HTML, e non più il
  PowerPoint. Si apre nel browser e si mette a schermo intero con **F**. Ci si muove con le frecce, **N** mostra le
  note di chi parla e **T** avvia il cronometro. I pulsanti della slide della demo aprono le pagine della demo in una
  scheda nuova; finita la demo si torna alla presentazione con Alt+Tab.
- **I colori sono quelli del sito**, cioè la variante F di `mockup/sito/` (viola, magenta e azzurro sul fondo scuro), gli
  stessi della home pubblica e delle pagine interne. Non valgono più i colori «più sobri» del 7/12.
- **I relatori sono due.** Vincenzo Angellotti presenta le slide; Andrea Asselle fa tutta la demo dal vivo e la racconta
  mentre la fa. Prima erano previsti tre o quattro relatori, scelti da Firas (scheda di M9 - T18).
- **I due PowerPoint del 7/12 restano come piano B.** `presentazione-finale.pptx` e `presentazione-finale-piano-b.pptx`
  rimangono in `Presentazione finale/`, e non cambiano. Se la demo dal vivo non parte si usa
  `presentazione-finale-piano-b.pptx`, con le schermate vere.
- **Foto del team e logo fuori dal repository.** L'HTML li legge da una cartella `foto/` accanto al file (`foto/` con le
  sette foto e `keystone.png`), che sta solo sul PC della presentazione e **non si mette mai nel repository**. Senza la
  cartella la slide del team mostra le iniziali, e la pagina funziona lo stesso. Una versione dell'HTML con le immagini
  incorporate esiste fuori dal repository e non ci entra.
- **Gli indirizzi della demo stanno nell'HTML.** I pulsanti della demo hanno l'indirizzo dell'API su Azure (home,
  cruscotto con il simulatore, portale) e il link «Riproduci» dell'app ARCADE. Restano: servono ai pulsanti, il
  repository è privato e l'indirizzo di Azure è già in altri cinque file (il connector, i sorgenti dell'app, due
  storici). La regola di M9 - T25, niente indirizzo di Azure, vale solo per lo storico.

## Perché

- **Un solo colore per tutto.** La demo mostra il sito e le pagine interne con la variante F: la presentazione con gli
  stessi colori non cambia aspetto quando si passa alla demo e si torna.
- **Il ritorno dopo la demo.** Il 7/12 si era scelto il PowerPoint perché «con una pagina HTML si doveva tornare a una
  scheda del browser». Ora la demo si apre in schede nuove, e la presentazione resta sulla slide dove si era: si torna
  con Alt+Tab, come con il PowerPoint.
- **Due voci.** Nella demo nessuno si passa la parola: chi la fa la racconta, e la parte sulle slide ha un'altra sola
  voce.
- **Foto e logo.** Nel PowerPoint erano dentro il file; qui l'HTML li legge da fuori, così le foto delle persone non
  entrano nel repository.

## Da confermare alla prova generale (M9 - T20)

L'HTML e lo speech cambiano altre due scelte del 7/12. Il 9/12 Firas ha confermato il formato, i colori, i due relatori e
il piano B, ma **non** queste due in modo esplicito: si confermano alla prova generale.

1. **L'ordine delle slide.** Il 7/12: Keystone, il team, la richiesta, come l'abbiamo costruito, le scelte, la demo, i
   problemi risolti, il 2027, la chiusura. Nell'HTML: «18 dicembre, ore 9:00», la richiesta, come l'abbiamo costruito,
   oltre la commessa, la demo, gli errori, il 2027, il conto alla rovescia, il team (dove si resta durante le domande).
   La slide «le scelte» non c'è.
2. **Le uscite.** Il 7/12: nelle slide e nello speech non si dice che mancano le uscite né che la presenza è una stima.
   Nell'HTML, alla slide 7, c'è «I tornelli ci danno solo gli ingressi: la presenza è una stima. → Con le uscite diventa
   una misura.», e lo speech lo dice nella demo «Durante» e alla slide 7. La scheda di M9 - T18 chiede comunque la
   risposta alla domanda «se all'uscita si legge il QR, perché stimate le presenze?».

## Cosa cambia

| Dove | Cosa |
|---|---|
| M9 - T17 | Il PowerPoint resta, ma come piano B: non è più il file che si proietta |
| M9 - T18 | Lo speech (`docs/lavoro-svolto/M9/speech-presentazione-finale.md`) segue le slide dell'HTML, con due relatori |
| M9 - T19 | La demo parte dalla slide 5 dell'HTML (pulsanti che aprono app, sito, cruscotto e portale) e si torna con Alt+Tab. Il piano B è `presentazione-finale-piano-b.pptx` |
| M9 - T20 | In sala si provano l'HTML a schermo intero, le note e il cronometro, i pulsanti della demo, il ritorno con Alt+Tab, la cartella `foto/` sul PC e il passaggio al piano B. Il Word per i relatori segue lo speech a due voci |
| `AGENTS.md` | La riga di `Presentazione finale/` dice `presentazione-finale.html`, i due relatori, la cartella `foto/` fuori dal repository e i `.pptx` come piano B |

Restano da allineare, fuori da M9 - T18:
- la riga dell'11/12 in «Date da ricordare» di `AGENTS.md` e di `docs/task/README-STATO.md`, che dice ancora
  «presentazione in PowerPoint e demo»;
- la riga di `mockup/sito/` in `AGENTS.md`, che dice ancora che la presentazione ha «una palette più sobria».

## Cosa non cambia

- Della decisione del 7/12 restano:
  - i due PowerPoint e come si rifanno;
  - per il 2027 solo proposte vere;
  - la chiusura senza un «grazie»;
  - nelle slide, solo i problemi gravi e già risolti.
- I numeri sono quelli delle prove, con la fonte scritta nello speech («Da dove vengono i numeri»).
- Passaporto e sconti progressivi sono proposte per il 2027, non funzioni. La pagina pubblica è online dal 9/12 (M9 -
  T25), e fino al 18/12, senza accesso, dice «nessun dato».
- `SAL 1/` e `SAL 2/` non si toccano.
