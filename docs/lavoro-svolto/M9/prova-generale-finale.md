# M9 - T20 · Prova generale della presentazione finale

Autore: Firas Yousfi (BID) · ramo `m9-t20-prova-generale-della-presentazione-finale` · task: `docs/task/M9/M9-T20-prova-generale-della-presentazione-finale.md`

**Stato (9/12/2026, sera): fatta.** La presentazione è stata provata una volta, intera, con i relatori e il cronometro, e il
piano B senza rete funziona. Resta solo il Word delle istruzioni, che aspetta M9 - T19 (ultima sezione). Quello che è scritto
qui viene da quanto Firas ha riferito dopo la prova.

## In breve

- **Quando:** mercoledì 9/12/2026, in serata.
- **Cosa:** la presentazione intera in HTML (`Presentazione finale/presentazione-finale.html`) con le due voci dello speech
  (`docs/lavoro-svolto/M9/speech-presentazione-finale.md`) e la demo, con il cronometro.
- **Tempi:** corrispondono a quelli previsti dallo speech, quindi stanno nei 15:00 (14:15 più 45 secondi di margine).
- **Cosa si è inceppato:** niente. L'HTML funzionava.
- **Piano B senza rete:** provato, funziona; i tre video del piano B vanno bene.
- **Scelta:** alla presentazione finale dell'11/12 si usa l'HTML. I due PowerPoint restano come piano B.

## Chi c'era

| Ruolo | Persona |
|---|---|
| Presenta le slide | Vincenzo Angellotti |
| Fa la demo | Andrea Asselle |
| Ha provato e cronometrato | Firas Yousfi |

## Cosa c'era prima della prova

Controllato sul repository la sera del 9/12.

| Cosa | Stato |
|---|---|
| M9 - T2, passo 5 (password e chiavi nuove) | fatto l'8/12; i valori nuovi si danno ai relatori **in privato**, mai in questo file |
| M9 - T17, T18, T25, T26, T30 | unite in `main` |
| M9 - T19 (`istruzioni-demo-finale.md`) | **non ancora unita**: Alessio la sta finendo, il file sta sul suo ramo |
| M9 - T31 (rifinitura CSS del sito) | unita in `main` il 9/12 (pull request 350 e 351); la pubblicazione su Azure è nel suo storico, `docs/lavoro-svolto/M9/rifinitura-css-del-sito.md` |

## Le due conferme di Firas

La decisione `docs/decisioni/2026-12-09-presentazione-finale-in-html.md` lasciava da confermare in sala due scelte. Firas ha
detto dopo la prova che è «già tutto confermato»: le registro come confermate il 9/12.

1. **L'ordine delle slide:** «18 dicembre, ore 9:00», la richiesta, come l'abbiamo costruito, oltre la commessa, la demo, gli
   errori, il 2027, il conto alla rovescia, il team. Non c'è la slide «le scelte». **Confermato.**
2. **Le uscite:** alla slide 7 e nella demo «Durante» si dice che i tornelli danno solo gli ingressi e che la presenza è una
   stima. **Confermato.**

## I tempi, parte per parte

Durata dello speech (M9 - T18): 14:15 più 0:45 di margine, cioè 15:00.

**Firas ha riferito che i tempi misurati corrispondono a quelli previsti.** I secondi esatti di ogni parte non sono stati
scritti: nella colonna «Misurato» c'è «come previsto», non un numero. Nessuna parte ha superato il previsto, quindi non
si è accorciato niente e non c'è stata una seconda prova.

| Slide | Parte | Chi | Previsto | Misurato |
|---|---|---|---|---|
| 1 | Apertura ad effetto: il problema | Vincenzo | 1:00 | come previsto |
| 2 | La richiesta e la risposta | Vincenzo | 1:15 | come previsto |
| 3 | Come l'abbiamo costruito | Vincenzo | 0:45 | come previsto |
| 4 | Oltre la commessa | Vincenzo | 0:45 | come previsto |
| 5 | Demo · Prima: vendere lo stand | Asselle | 2:30 | come previsto |
| 5 | Demo · Durante: la fiera in tempo reale | Asselle | 2:30 | come previsto |
| 5 | Demo · Dopo: i risultati | Asselle | 2:00 | come previsto |
| 6 | Errori trovati e risolti | Vincenzo | 1:15 | come previsto |
| 7 | Cosa non c'è, cosa proponiamo | Vincenzo | 0:45 | come previsto |
| 8 | Chiusura ad effetto | Vincenzo | 1:15 | come previsto |
| 9 | Il team, poi le domande | Vincenzo | 0:15 | come previsto |
| | **Totale** | | **14:15** | come previsto |

Il passaggio dalle slide alla demo e il ritorno con Alt+Tab non sono stati misurati a parte: lo speech non li scrive come parti
a sé, e il totale di 14:15 è la somma delle sole parti della tabella. Gli orari di inizio di ogni parte sono quelli di
`presentazione-finale.html` (`data-t` di ogni slide).

## La demo e l'HTML

- Il percorso della demo (Prima, Durante, Dopo) è stato fatto una volta, intero. Firas riferisce che non si è inceppato nulla.
  I passi non sono stati spuntati uno per uno.
- L'HTML funzionava: schermo intero, frecce, note, cronometro e pulsanti della demo, come descrive lo speech.

## Cosa si è inceppato e cosa è stato corretto

Niente. Nessuna correzione allo speech, alla demo o all'HTML.

## Il piano B senza rete

Firas riferisce che il piano B funziona e che i tre video del piano B di livello 2 vanno bene. Il piano B è descritto in
`docs/lavoro-svolto/M8/piano-b-senza-rete.md` e `docs/lavoro-svolto/M8/istruzioni-pc-demo.md`; se la demo dal vivo non parte
si usa `Presentazione finale/presentazione-finale-piano-b.pptx`. I singoli comandi non sono stati elencati uno per uno.

## I Word per i relatori

| File | Fatto |
|---|---|
| `Presentazione finale/speech-finale.docx` | fatto il 9/12, dallo speech con i tempi misurati |
| `Presentazione finale/istruzioni-demo-finale.docx` | **non ancora**: si fa dal file finale di M9 - T19, quando è unita |

Si fanno con `_fuori-repository/presentazione-sal/crea-word-finale.mjs` (sul computer di Firas, fuori dal repository). Il testo dello
speech è stato controllato dal file (`unzip -p … word/document.xml`): nessuna email, nessuna password.

## Cosa resta aperto

1. **`istruzioni-demo-finale.docx`.** Si fa quando M9 - T19 è unita, con lo stesso strumento, e si controlla il testo come
   quello dello speech. Per scelta di Firas del 9/12 M9 - T20 si chiude lo stesso: la casella in `docs/task/README-STATO.md`
   lo dice nella riga.
2. **Per scelta di Firas non sono scritti qui:** chi approvava lo sconto, chi portava il PC e la rete usata, l'indirizzo del
   report Power BI nell'HTML e la cartella `foto/` sul PC della presentazione, e la riconferma dei numeri del report
   (saturazione 70,8% contro 66,1%, ricavo 171 contro 159 euro al metro quadro, costo per contatto 396,28 euro, 70 espositori su 88).
