Autore: Firas Yousfi (BID) · scritta il 4/11/2026 · ramo `m1-t9-mockup-e-stato-aggiornati`

# M1 - T9 · Mockup e stato aggiornati

Il mockup per il SAL 1 di venerdì 6/11 (pagina HTML e PowerPoint) ha le date giuste, le domande con i codici dell'analisi, i valori decisi in M1 - T7 e la presentazione da 15 a 20 minuti. Le scelte stanno in `docs/decisioni/2026-11-04-mockup-per-il-sal-1.md`.

## Cosa ho fatto

- **Date.** «SAL 1, 6 novembre 2026» nella testata, in «Dove siamo», nel piè di pagina di ogni slide e nella copertina; in fondo non c'è più «Bozza». La linea di oggi nella roadmap è al 6/11 (SAL 1). La roadmap ha le date di `README-STATO.md` (prima aveva ancora quelle del piano del 28/10). «Sviluppo» dice già «da lunedì 2 novembre, SAL 2 il 13/11, finale il 4/12».
- **Scaletta da 15 a 20 minuti.** Ogni parte ha un minimo e un massimo (1, 1, 1–2, 2, 3–4, 2–3, 2, 1–2, 2–3: somma 15–20), nell'HTML, nel PowerPoint e in `scheda-sal1.md`. In quella scheda «Chi parla» è compilato con una proposta, con tutti e sette i nomi.
- **Domande al cliente.** Ordine C1–C14, con il codice C al posto del numero d'ordine e «Nel documento: domanda N», perché le domande sono già nel documento «Domande al cliente in vista del SAL 1» del 4/11 (24 domande, risposte in attesa). Sopra la lista c'è una frase che lo dice. C12 ha la corrispondenza dei tipi di biglietto e i codici SCUOLA e STUDENTI. Nella scheda del SAL le righe sono nello stesso ordine.
- **Valori di M1 - T7.** Costo per contatto 18,90 € come proposta al cliente, con 18,43 € in nota (prima: 18,43 € «Confermato»). Accanto ai 54.600 del brief ci sono i passaggi ai varchi senza doppie letture (54.619), segnati come ipotesi. La riga da 912 scansioni è «63 volte la media dello stand» nella coda anomalie e nell'evento della simulazione.
- **Passaporto.** Punti, premi e sorteggio diventano timbri e sconto sul biglietto 2027 a scalini, senza registrazione: scheda «App del visitatore», proposte 1, 2 e 6, passi del flusso degli stand, domande C9, C13, D7 e D8. D6 si pone come conferma (la specifica è scritta a mano).
- **Il nome di Albert** è «Albert Buche Spinu» (come nel Word già mandato): corretto in 16 file del repository, nel mockup e negli script fuori dal repository. Dettaglio in `docs/decisioni/2026-11-04-mockup-per-il-sal-1.md`, sezione 5.
- **Foto e logo in un solo file.** Lo script `_fuori-repository/strumenti-mockup/incorpora-foto.mjs` crea `_fuori-repository/mockup-con-foto/keystone-arcade-milano.html` (2,6 MB) con le sette foto e i due logo dentro, in base64. Il file del repository non li ha. Il PowerPoint con foto è `_fuori-repository/keystone-arcade-milano-con-foto.pptx`.
- **PowerPoint.** `crea-pptx.mjs` legge date, domande, persone e roadmap dall'HTML; i testi fissi che aveva dentro li ho allineati. Il file del repository è stato rifatto (25 slide, senza foto) e quello con foto anche.

## Come l'ho provato

- `grep -c -E '30 ottobre|28 ottobre' mockup/keystone-arcade-milano.html` dice **0**. Nei file XML del PowerPoint «ottobre» non compare (nemmeno nel piè di pagina dello schema), e il piè di pagina dice «SAL 1, 6 novembre 2026».
- Un controllo mio, fuori dal repository, verifica: nessuna data vecchia; domande C1–C14 e D1–D9 in ordine; il numero «nel documento» di ognuna uguale a quello del documento Word (14 su 14); scaletta 15–20; 18,90 € e la nota di 18,43 €; nelle copie con foto, le sette foto e i logo dentro. Sui file nuovi dà 0 problemi. Su `origin/main` ne trova 31. Rimessi cinque difetti in una copia (una data vecchia, un numero di domanda sbagliato, un minuto in più nella scaletta, il costo vecchio, una foto tolta) li trova tutti.
- **Copia con foto, aperta da sola** (un solo file in una cartella vuota, nel browser): 7 foto su 7 caricate, 0 iniziali, logo e icona della scheda a posto, nessuna richiesta a `TEAM/` o `LOGO/`. L'HTML del repository nella stessa cartella: 0 foto, 7 iniziali, 3 logo rotti, come prima.
- Nel browser, sulla copia con foto: la simulazione parte (09:00 → 09:10), il preventivo con sconto 10% dà imponibile 6.156 € per P1-A01, la scheda «App del visitatore» mostra timbro e sconto, le 14 domande al cliente e le 9 al docente ci sono, nessun errore in console.
- PowerPoint: 25 slide; i 279 testi fissi ci sono tutti anche nell'HTML (lo script lo controlla da solo).
- Un'idea dei tempi: il testo visibile delle sezioni, letto tutto ad alta voce (130 parole al minuto), fa circa 17 minuti, di cui 4 sono le domande, che non si leggono. Non è la prova della task.

## Cosa ho deciso

- Foto e logo restano fuori dal repository: l'HTML con le foto dentro è una copia, non il file del repository (motivi in `docs/decisioni/2026-11-04-mockup-per-il-sal-1.md`).
- Le domande al cliente non si leggono: il documento è già stato mandato. Il mockup le tiene per ordine e per rimando.
- La roadmap segue `README-STATO.md`, non il piano del 29/10.

## Cosa resta aperto

- **La prova a voce con il cronometro** e **il PowerPoint in presentazione (F5)**, per vedere che nessun testo esca dal suo riquadro: non si possono fare qui, e il PowerPoint non l'ho potuto vedere. Per questo la casella di M1 - T9 in `README-STATO.md` **non è spuntata**: si spunta dopo la prova, con la data vera.
- **Chi parla**: la tabella di `scheda-sal1.md` ha una proposta, da confermare con il team.
- **Il documento Word già mandato** dice 18,43 € per il costo per contatto (con 18,90 € in parentesi). Non è nel repository.
- La copia con foto usa i caratteri di Google Fonts: senza internet si vede con quelli di riserva.
- Le risposte del cliente alle domande (C1–C14) sono in attesa.

## Correzioni dello stesso giorno (sera del 4/11)

Scrivendo il testo della presentazione (`mockup/testo-presentazione-sal1.docx`) sono usciti due punti vecchi nel mockup, corretti nel ramo `m1-t9-correzioni-del-mockup`:

- **Operazioni dell'API.** La frase diceva «Dodici operazioni, nove nel connector». Per la decisione del 2/11 (`docs/decisioni/2026-11-02-connector-a-12-operazioni.md`) le chiamate sono 17 e 12 passano dal connector. Ora la frase dice «Diciassette chiamate, dodici nel connector» e la tabella ha 16 righe (17 chiamate, perché le anomalie sono due): sono nuove l'elenco degli espositori, l'elenco dei contratti, l'esito dell'approvazione di uno sconto e il passaporto (proposta). Nel PowerPoint la tabella ha righe più basse per stare nella slide.
- **«Oggi» nella roadmap.** Il traguardo «Oggi» al 4/11 non c'è più: il SAL 1 è già segnato al 6/11 e la linea verticale ora sta lì. Nel PowerPoint la linea era rimasta al 28/10 (non l'avevo spostata): ora è al 6/11.
- **Il testo della presentazione** è `mockup/testo-presentazione-sal1.docx`: una persona per pagina, 15–20 minuti, con cosa mostrare e cliccare tra parentesi e blocchi «Se avete tempo». Non ha il logo, perché sta nel repository. Il testo base è circa 1.900 parole, cioè circa 15 minuti di parlato.
- **Lo script del PowerPoint** ora legge l'HTML anche con i «a capo» di Windows: con quelli non trovava i dati e si fermava.

Controllo: lo stesso script di prima ora verifica anche le 17 chiamate e le 12 nel connector, la roadmap senza «Oggi» e la linea al 6/11. Sul mockup unito il 4/11 dà 9 problemi, sul nuovo 0; con una riga tolta dalla tabella e «Oggi» rimesso, li trova.
