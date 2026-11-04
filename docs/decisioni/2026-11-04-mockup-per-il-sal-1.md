# Il mockup per il SAL 1: foto e logo, durata e domande

Deciso il 4/11/2026 da Firas Yousfi, scrivendo M1 - T9. Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

## 1. Foto e logo dentro un solo file HTML

- **Il problema.** L'HTML del mockup cercava le foto in `TEAM/` e il logo in `LOGO/`, accanto al file. Mandato da solo, mostrava le iniziali e il logo rotto.
- **Cosa si è scelto.** Il file del repository (`mockup/keystone-arcade-milano.html`) non cambia in questo: foto e logo restano fuori dal repository (`AGENTS.md`, `.gitignore`). Per mandare un file solo, uno script fuori dal repository (`_fuori-repository/strumenti-mockup/incorpora-foto.mjs`) fa una copia con le sette foto e i due logo dentro il file, in base64: `_fuori-repository/mockup-con-foto/keystone-arcade-milano.html` (2,6 MB). Il PowerPoint con foto e logo è `_fuori-repository/keystone-arcade-milano-con-foto.pptx`, come prima.
- **Scartato:** mettere le foto nell'HTML del repository. Aggiungerebbe 2,6 MB alla storia di Git per sempre, e `AGENTS.md` e M1 - T9 dicono di non metterle. Se si cambia idea, basta copiare la copia in `mockup/` e cambiare quelle due righe.
- **Limite.** Il file usa ancora i caratteri di Google Fonts: senza internet si vede con i caratteri di riserva, ma funziona uguale.

## 2. Presentazione da 15 a 20 minuti

La scaletta passa da 20 a 15–20 minuti: ogni parte ha un minimo e un massimo (somma 15–20). Stato 1, Team 1, Scelte 1–2, Flusso e API 2, Una giornata in fiera 3–4, Schermate 2–3, Numeri e dati 2, Roadmap 1–2, Proposte e domande 2–3. Nel mockup (HTML e PowerPoint) e in `scheda-sal1.md`. La prova a voce con il cronometro decide se i testi stanno: è ancora da fare.

## 3. Le domande sono già nel documento mandato al cliente

Il documento «Domande al cliente in vista del SAL 1» (4/11, 24 domande, risposte in attesa) contiene le 14 domande C1–C14 e altre 10 di dettaglio. Per non leggerle una per una:

- il mockup mostra il codice C (non il numero d'ordine) e «Nel documento: domanda N»; l'ordine è C1–C14 come nell'analisi;
- sopra la lista c'è una frase che dice che sono già nel documento e che non si leggono una per una;
- i numeri: C1 = 6, C2 = 7, C3 = 3, C4 = 8, C5 = 9, C6 = 13, C7 = 10, C8 = 11, C9 = 5, C10 = 22, C11 = 18, C12 = 19, C13 = 16, C14 = 24.

## 4. Altri allineamenti del mockup

- **Date:** SAL 1 il 6 novembre, piè di pagina senza «Bozza», linea di oggi al 6/11 (SAL 1), senza un traguardo «Oggi» a parte. La roadmap ha le date di `docs/task/README-STATO.md` (M1 fino al 9/11, M2 fino al 20/11, M3 fino al 18/11, M4 fino al 27/11, M5 fino al 30/11, M6 dal 9/11 al 3/12, M7 fino al 30/11, M8 dal 20/11, M9 dal 13/11).
- **Costo per contatto:** 18,90 € come proposta al cliente, con 18,43 € in nota (scelta del team in M1 - T7). Prima diceva 18,43 € «Confermato».
- **Visitatori:** accanto ai 54.600 del brief ci sono i passaggi ai varchi senza doppie letture (54.619) e la frase «è un'ipotesi».
- **La riga da 912 scansioni** è 63 volte la media dello stand, non «circa 10 volte».
- **Passaporto (decisione del 31/10):** punti, premi e sorteggio diventano timbri e sconto sul biglietto 2027 a scalini, senza registrazione. Cambiano la scheda «App del visitatore», le proposte 1, 2 e 6, i passi del flusso degli stand e le domande C9, C13, D7 e D8.
- **C12:** completata con la corrispondenza dei tipi di biglietto e i codici SCUOLA e STUDENTI.
- **D6:** si pone come conferma, perché la specifica è scritta a mano (M3 - T2, 3/11).

## 5. Il nome di Albert

Il nome è **Albert Buche Spinu**, come nel documento Word e nella nota del 24/10. Nel repository era scritto «Albert Spinu Buche» in 16 file: `README.md`, `docs/task/README-STATO.md`, le task M1 - T2, M1 - T7, M2 - T8 e da M6 - T1 a M6 - T5, il mockup (HTML e PowerPoint), le schede dei KPI, la decisione sui KPI del 4/11, l'analisi del 28/10 e il piano del 29/10. Analisi e piano sono memoria: si è corretto solo il nome. La foto locale è ora `mockup/TEAM/Albert Buche Spinu.jpeg`.

Fuori dal repository sono corretti gli script che allineano GitHub e controllano le task. Su GitHub le issue hanno ancora il vecchio nome nel testo «Chi:»: si aggiornano rilanciando `_fuori-repository/aggiorna-su-github.mjs` dopo l'unione.

## Cosa resta aperto

- La prova a voce con il cronometro e il PowerPoint in presentazione (F5): non si sono potuti fare qui.
- «Chi parla» in `scheda-sal1.md` è una proposta, da confermare con il team.
- Il documento Word già mandato dice 18,43 € per il costo per contatto (con 18,90 € in parentesi): non è nel repository e non si è toccato.
