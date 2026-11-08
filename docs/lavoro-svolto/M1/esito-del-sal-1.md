# M1 - T10 · Esito del SAL 1

Autore: Firas Yousfi (BID) · scritta l'8/11/2026 · ramo `m1-t11-raccolta-m1`

L'esito del SAL 1 di venerdì 6/11: le 24 risposte scritte del cliente e le 9 domande al docente in una tabella, con le decisioni, i punti in attesa e i cambi di piano. Il documento completo è `docs/decisioni/2026-11-08-esito-sal1.md`: qui c'è il resoconto della task. La prima consegna (`esito-sal-1.md`) non seguiva la task: era un riassunto di 19 righe, con data 3/11 (prima del SAL), senza la tabella delle 33 domande e con affermazioni che nessun documento del repository conferma (una firma congiunta sui documenti di avanzamento, la validazione del docente, nessuno scostamento sulle scadenze). È sostituita da questo file e tolta.

## Cosa ho fatto

- Ho letto le 24 risposte del cliente (`SAL 1/risposte-del-cliente-sal1.md`), la nota del 5/11 e le note del 6/11 (congelamento di schema e contratto, contatti 2025 e capienze, pagine web).
- Ho scritto la tabella delle 33 righe (`Codice | Risposta | Chi | Data | Cosa sblocca`): una riga `SAL1`, N1–N9, C1–C14 e D1–D9. Le 24 righe del cliente hanno le sue parole tra virgolette, copiate dal file, e dove la risposta non dice una cosa c'è «da chiarire» (capienze, definizione di «utilizzabili», aliquota dell'IVA).
- Per ogni riga ho scritto le task che sblocca, riprese dalle sezioni 1, 2 e 4 della nota del 5/11.
- Le risposte del docente me le ha comunicate Firas l'8/11: D1 è la scelta A, e per le altre domande (D2–D9) il team può agire come vuole, con le scelte ottimali per la nostra applicazione. Anche le date del SAL 2 (13/11) e del finale (4/12) non sono variate.
- In fondo ci sono le decisioni prese (con il nome del file), sei punti in attesa, ognuno con chi risponde e entro quando, e i cambi di piano da passare a Firas. Non ho modificato nessuna data, ora o persona.

## Come l'ho provato

- Il comando della task, `grep -c -E '^\| (SAL|C|D|N)[0-9]+ ' docs/decisioni/*esito-sal1.md`, dice **33**; l'insieme dei codici è esatto (SAL1, N1–N9, C1–C14, D1–D9, senza doppioni).
- Uno script fuori dal repository genera la tabella e controlla che ogni citazione del cliente compaia parola per parola nel file delle risposte: le trovate sono tutte. Con una parola cambiata in una citazione («131 stand» al posto di «130») lo script si ferma e non scrive il file.
- Nel nuovo documento non ci sono email, nomi di persone né il nome di strumenti: la ricerca dà 0 corrispondenze.

## Cosa ho deciso

- **Le risposte del docente sono quelle comunicate da Firas.** Non sono scritte altrove nel repository e la scheda stampata del SAL non è stata trascritta: per D1 c'è la sintesi della scelta A, per D2–D9 la frase «il team sceglie da sé». Non ho aggiunto risposte che nessuno ha dato.
- **Le scadenze dei punti in attesa sono una proposta**, legata alla task che ha bisogno della risposta (per esempio l'aliquota dell'IVA entro l'11/11, perché la usa M3 - T9). Le cambia Firas.
- **«Cosa sblocca»** segue la nota del 5/11. Dove la risposta non cambia nessuna task c'è scritto.

## Cosa resta aperto

- Aliquota dell'IVA, capienze ufficiali e definizione di «utilizzabile»: aspettano il cliente.
- Firas non ha ancora letto i cambi di piano proposti, come chiede «Fatto quando» di M1 - T10.
