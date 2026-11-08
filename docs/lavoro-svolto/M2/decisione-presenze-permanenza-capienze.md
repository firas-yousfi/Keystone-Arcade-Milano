# Decisione: presenze, permanenza, capienze

**Task:** M2 - T5 · **Autore:** Firas Yousfi · **Data:** 8/11/2026 · **Ramo:** `m2-t5-decisione-presenze-permanenza-capienze`

**Stato: fatta l'8/11/2026.** La task è «prepara, decide il team». Il documento per il team era pronto e la riga «Scelta:» di `docs/decisioni/2026-11-08-presenze-permanenza-capienze.md` è stata compilata lo stesso giorno: **«come da raccomandazione»**, scritto da Firas a nome del team (la scadenza era lunedì 9/11). La casella di M2 - T5 in `docs/task/README-STATO.md` è spuntata con la data. Resta da confermare un solo punto, dove sta l'orario di chiusura (sezione «Cosa resta aperto»).

## Cosa ho fatto

- **`docs/decisioni/2026-11-08-presenze-permanenza-capienze.md`**: le tre opzioni (stima con permanenza media, ingressi meno uscite, mista) con pro e contro; la tabella di sensibilità del picco per permanenza di 2, 3, 4 e 5 ore; le capienze con la fonte e la quota raggiunta; come si presenta il numero; le conseguenze su M2 - T13, M7 - T4, M7 - T6, M5 - T4, M8 - T7 e T10, M6 - T3 e M8 - T9; una raccomandazione; la riga «Scelta:» vuota.
- **Ho riletto le risposte del cliente** (C2 e C3, in `2026-11-05-risposte-del-cliente-al-sal-1.md` e `2026-11-08-esito-sal1.md`): le uscite non esistono, la stima con permanenza regolabile va bene, le capienze le darà il cliente, l'avviso al 90% va sullo schermo dello staff. C2 ha quindi una risposta e il documento non dice «in attesa»; in attesa restano solo le capienze ufficiali.
- **Ho ricalcolato i numeri** dai file del cliente (sola lettura) con uno strumento che sta fuori dal repository, come gli altri: `_fuori-repository/strumenti-di-controllo/verifica-presenze-m2t5.mjs`. La task vieta di scrivere codice; nel repository non c'è codice.
- **Non ho toccato** `README-STATO.md`, la specifica, lo schema, `dati/originali/` né altre task.

## Come l'ho provato

1. **Le cifre della task tornano, ricalcolate e non copiate.** Presenze 2025 **54.619** (letture OK 55.736, meno le doppie letture entro 10 secondi; il tetto «al massimo `Persone` al giorno» non toglie niente); visitatori unici **49.441**; persone nell'ora di punta **7.544** (20/12 alle 10); picchi **14.245** (12:00), **18.124** (12:30), **19.243** (13:30) e **19.760** (14:30) a 2, 3, 4 e 5 ore; a 4 ore P1 13.406, P2 3.893, P3 1.944 (somma 19.243). Lo strumento li controlla: **8 controlli su 8**.
2. **Rimetti il difetto.** Quattro difetti in memoria: senza le doppie letture, con l'ora UTC al posto dell'ora locale, con il tetto fisso a una persona al giorno, con la regola vecchia (una presenza per biglietto e giorno). **Ognuno fa fallire il controllo** (7, 5, 7 e 7 controlli su 8). Il quarto riproduce esattamente le cifre vecchie dell'analisi (15.517, 19.145, 20.038, 20.441 e 8.647 persone in un'ora): il metodo è lo stesso di allora e cambia solo la regola.
3. **Altre convenzioni.** Con gli estremi della finestra inclusi i picchi crescono di una persona; con il passo di 5 minuti (quello di M2 - T13) cambia solo il picco a 2 ore, 14.306 alle 11:45 (+0,43%); con il passo di 1 minuto 14.314 (+0,48%). Tutto entro l'1% che M2 - T13 chiede.
4. **Comando di prova della task.** `grep -n 'Scelta:' docs/decisioni/*presenze-permanenza-capienze.md` trova una sola riga. Prima della scelta era vuota (era giusto così); dopo, l'8/11, ha il testo «come da raccomandazione» con la data.
5. **Il documento non nomina lo strumento di assistenza** (nessuna delle parole vietate in `AGENTS.md`).

## Cosa ho deciso

- **Capienze: valgono 14.000, 4.200 e 2.300**, non i 15.000 e 4.500 della nota del 5/11: lo dice la decisione del 6/11 (`2026-11-06-contatti-2025-e-capienze-provvisorie.md`): «dove la nota del 5/11 dice 15.000 e 89%, vale questa decisione». Il documento lo scrive.
- **Convenzione di calcolo:** finestra (t − permanenza, t], istante guardato ogni mezz'ora, ora locale = UTC + 1, padiglione del varco d'ingresso. È quella che riproduce la tabella del 5/11.
- **Raccomandazione al team** (non una scelta): opzione A, permanenza di 4 ore regolabile da 2 a 5 come parametro del database, capienze provvisorie marcate come tali, le diciture della sezione 7, e azzerare le presenze alla chiusura se Firas conferma dove sta l'orario.
- **Ho aggiunto un punto che la task non chiedeva**, perché esce dal calcolo: dopo la chiusura il modello tiene «dentro» le persone per ore (a 4 ore, 1.271 presenti alle 19:00, zero solo alle 21:29).

## Cosa resta aperto

1. **La scelta è fatta** («come da raccomandazione», 8/11): 4 ore di permanenza regolabile da 2 a 5, capienze provvisorie 14.000 / 4.200 / 2.300, presentazione come stima, azzeramento alla chiusura. La riga l'ha scritta Firas a nome del team; se il team vuole cambiare qualcosa, si corregge quella riga.
2. **Le capienze ufficiali** le comunica Factory Studios, tramite Firas, entro il 26/11. A 4 ore l'avviso smette di scattare se quelle di P1 e P2 superano circa 14.895 e 4.325.
3. **L'orario di chiusura.** Nello schema v1 non c'è. Se il team sceglie di azzerare le presenze alla chiusura, dove metterlo lo decide Firas (M2 - T13 crea `kpi.parametro`). Non l'ho deciso io.
4. **Frasi che dicono «solo P1».** Le task M5 - T4 e M7 - T6 parlano dell'avviso su P1: a 4 ore scatta anche su P2 (92,7%). Non le ho riscritte; è nella sezione 9 del documento di decisione e lo vede chi le fa.
5. **La permanenza vera non ha nessun dato.** È una ASSUNZIONE finché non c'è un conteggio in fiera o un'uscita. I picchi vengono dall'unica edizione con i varchi, il 2025.
