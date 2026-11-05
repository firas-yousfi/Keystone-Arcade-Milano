# ARCADE Milano · Domande al cliente in vista del SAL 1

Documento del 4/11/2026 preparato dal team Keystone per Factory Studios in vista del SAL 1 del 6/11/2026: le 24 domande hanno qui il testo del Word. Le risposte del cliente, con lo stesso numero, sono in [`risposte-del-cliente-sal1.md`](risposte-del-cliente-sal1.md).

**Codici di riferimento.** C1–C14 sono le domande al cliente dell'analisi (`docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`, §11.1; testo aggiornato in `docs/lavoro-svolto/M1/scheda-sal1.md`). N1–N9 sono domande nuove, nate dall'analisi del lavoro fatto e delle task: la tabella in fondo dà la corrispondenza.

## Premessa

Gentili referenti di Factory Studios,

il team Keystone sta completando l'analisi e il disegno della piattaforma ARCADE Milano, che presenteremo al SAL 1 (analisi, processo, schema dati e contratto API). Al termine del SAL 1 schema dati e contratto API vengono congelati, come previsto dalla Commessa (Rev. 09 del 15/07/2026).

Per non fondare il lavoro su ipotesi che solo voi potete confermare, abbiamo raccolto in questo documento le domande ancora aperte. Ciascuna è accompagnata da una nostra proposta e dall'ipotesi con cui proseguiremo in assenza di indicazioni diverse: in molti casi può pertanto bastare una semplice conferma.

Ci scusiamo per il numero elevato di domande: abbiamo ritenuto opportuno sottoporle per iscritto e in anticipo, affinché non andassero ad appesantire il nostro primo incontro. Le domande contrassegnate come prioritarie incidono su schema dati e contratto API, che al SAL 1 vengono congelati: vi saremmo grati di ricevere un riscontro prima dell'incontro o nel corso dello stesso; le altre potranno essere evase anche successivamente.

Le cifre citate sono calcolate dai file consegnati al kickoff del 16 ottobre 2026 (dati commerciali, biglietteria, tornelli, visite agli stand). Nel documento non compaiono dati personali contenuti nei file.

## A. Calendario

### Domanda 1 · Conferma della data del SAL 1

Priorità: **prioritaria**

**Contesto**

La Commessa (Rev. 09 del 15/07/2026) indicava il SAL 1 per venerdì 30 ottobre 2026. Il nostro calendario di lavoro è impostato su **venerdì 6 novembre 2026**, ma non abbiamo ancora ricevuto una conferma della data.

**Domanda**

- a) Il SAL 1 si terrà venerdì 6 novembre 2026?
- b) In caso contrario, quale data e quale orario? (La Commessa indica un orario d'aula indicativo 14–18.)

**Proposta del team**

Mantenere venerdì 6 novembre 2026, con la presentazione di analisi, processo, schema dati e contratto API.

**In assenza di indicazioni**

Proseguiamo con il calendario del 6 novembre 2026 e vi chiediamo di segnalarci appena possibile eventuali variazioni.

## B. Edizione 2026 e dati in arrivo

### Domanda 2 · Stand 2026 già venduti o in trattativa

Priorità: **prioritaria** · Riferimento: N1

**Contesto**

Il Brief (p. 3) indica che le vendite dell'edizione 2026 sono già aperte, e il listino 2026 prevede la prelazione degli espositori dell'edizione precedente fino al 31 marzo 2026. I file consegnati contengono però solo i contratti 2024 (88) e 2025 (110), nessun contratto 2026. In anagrafica ci sono inoltre 7 aziende senza alcun contratto.

**Domanda**

- a) Esistono già stand 2026 venduti, prenotati o in trattativa?
- b) Se sì, potete inviarci i relativi contratti nello stesso formato dei file 2024-25?
- c) Le 7 aziende in anagrafica senza contratto sono trattative in corso?

**Proposta del team**

Se esistono, caricare i contratti 2026 come gli altri, così che lo stato degli stand rifletta la situazione reale.

**In assenza di indicazioni**

Consideriamo tutti i 130 stand della planimetria 2026 liberi.

### Domanda 3 · Date e orari dell'edizione 2026

Priorità: **dopo il SAL 1** · Riferimento: C3

**Contesto**

Il Brief (p. 3) indica l'edizione dal 18 al 20 dicembre 2026, con 130 stand disponibili; la Commessa (p. 1) parla di tre giorni «a fine novembre».

Dai varchi 2024 e 2025 risulta che i primi ingressi avvengono alle 09:00 del venerdì e alle 09:30 di sabato e domenica, e che l'ultima lettura accettata è alle 17:29. I biglietti Business Day risultano usati solo il venerdì, con ultima lettura alle 12:00.

**Domanda**

- a) Confermate le date 18–20 dicembre 2026?
- b) Quali sono gli orari di apertura e chiusura nei tre giorni?
- c) Fino a che ora vale il biglietto Business Day (venerdì mattina)?

**Proposta del team**

Date 18–20 dicembre 2026; orari come quelli osservati (venerdì dalle 09:00, sabato e domenica dalle 09:30, chiusura intorno alle 17:30); Business Day fino alle 13:00.

**In assenza di indicazioni**

Usiamo queste date e questi orari. La scadenza del saldo (30 giorni prima dell'apertura, cioè il 18 novembre 2026) è calcolata dal primo giorno di fiera.

### Domanda 4 · Biglietteria e tornelli 2026: i dati in arrivo

Priorità: **prioritaria** · Riferimento: N2

**Contesto**

Per l'edizione di dicembre la piattaforma dovrà ricevere i biglietti venduti e i passaggi ai varchi. I file 2025 hanno un formato diverso da quelli 2024 (per i varchi: separatore, ora in UTC, esito OK/KO al posto di 1/0) e non sappiamo come i dati saranno forniti nel 2026.

**Domanda**

- a) Chi fornirà i dati di biglietteria e dei varchi 2026 (quali fornitori)?
- b) Possono inviarli alla nostra piattaforma durante la giornata, oppure li ricevete come file a fine giornata?
- c) Il formato sarà quello dei file 2025?

**Proposta del team**

Mantenere il formato 2025 e, se il fornitore lo consente, l'invio in tempo reale a blocchi.

**In assenza di indicazioni**

Assumiamo file nel formato 2025 a fine giornata. Per la dimostrazione del 4 dicembre, che precede l'edizione, useremo un simulatore che rilegge i passaggi del 2025.

### Domanda 5 · Biglietto 2026: QR e codice leggibile

Priorità: **prioritaria** · Riferimento: C9

**Contesto**

Per la pagina di scansione e per il passaporto (domanda 16) il visitatore deve poter leggere il proprio biglietto con il telefono o digitarne il codice. Nel 2025 i biglietti Family (quattro persone: 2.901, il 6,8% dei biglietti) hanno un solo codice, letto ai varchi da 3 a 5 volte nella giornata (97% dei casi).

**Domanda**

- a) Il biglietto 2026 avrà un QR leggibile da telefono e un codice leggibile da chi lo possiede?
- b) Il biglietto Family avrà un codice per persona o uno solo?

**Proposta del team**

Un codice per biglietto: con il Family, un solo passaporto per gruppo.

**In assenza di indicazioni**

Assumiamo QR e codice leggibile, e un solo codice per biglietto Family.

## C. Indicatori della direzione

### Domanda 6 · Visitatori e presenze

Priorità: **prioritaria** · Riferimento: C1

**Contesto**

Il Brief (p. 3) indica 54.600 presenze nel 2025 e 45.700 nel 2024 (e, a p. 2, «più di cinquantamila visitatori»). Dai file di biglietteria e dei tornelli ricaviamo cinque conteggi diversi:

| Conteggio | 2024 | 2025 |
|---|---:|---:|
| Persone con biglietto (un Family vale 4) | 42.979 | 51.259 |
| Persone entrate almeno una volta | 41.434 | 49.441 |
| Presenze giornaliere (una per biglietto e per giorno di ingresso) | 46.425 | 55.498 |
| Passaggi ai varchi senza doppie letture (stesso codice e varco entro 10 secondi) | 45.670 | 54.619 |
| Dichiarato nel Brief | 45.700 | 54.600 |

**Domanda**

- a) Quale misura usate per «visitatori» e quale per «presenze»?
- b) I 54.600 del Brief corrispondono ai passaggi ai varchi?

**Proposta del team**

Presentare due numeri insieme: visitatori unici (persone entrate almeno una volta) e presenze giornaliere, con la riconciliazione dai biglietti venduti agli ingressi.

**In assenza di indicazioni**

Presentiamo questi due numeri, con la riconciliazione.

### Domanda 7 · Uscite, capienze e avvisi

Priorità: **prioritaria** · Riferimento: C2

**Contesto**

I varchi registrano solo gli ingressi: non esistono letture di uscita. Per mostrare allo staff quante persone sono presenti in ogni padiglione possiamo solo stimarlo, ipotizzando una permanenza media.

**Domanda**

- a) Esistono dati sulle uscite?
- b) In caso contrario, la stima con una permanenza media di 4 ore (regolabile da 2 a 5) è accettabile?
- c) Qual è la capienza di ciascun padiglione?
- d) A quale percentuale della capienza deve scattare l'avviso (proponiamo il 90%) e chi deve riceverlo?

**Proposta del team**

Stima con permanenza di 4 ore, regolabile; avviso al 90% della capienza.

**In assenza di indicazioni**

Usiamo la stima a 4 ore e capienze provvisorie e indicative (P1 Console & PC 15.000, P2 Esports & Community 4.500, P3 Indie, Retro & Cosplay 2.300), da sostituire con le vostre non appena disponibili.

### Domanda 8 · Costo per contatto

Priorità: **dopo il SAL 1** · Riferimento: C4

**Contesto**

La Commessa (p. 2) indica il costo per contatto generato presso gli stand come indicatore chiave, con definizione da concordare. Nel 2025 sono disponibili due dati distinti raccolti agli stand: 36.213 visite (scansioni) e 1.707 contatti con e-mail.

**Domanda**

Per il costo per contatto va bene: costo = importo del contratto dello stand, contatto = visita (scansione del QR)? Oppure per voi un contatto è un lead con e-mail?

**Proposta del team**

Contatto = visita. Sugli 84 stand con dati del 2025: 667.336 € di contratti su 36.213 visite = 18,43 € per visita (18,90 € escludendo una lettura anomala di 912 scansioni, vedi domanda 19). Con i contatti con e-mail il valore sarebbe 390,94 € (667.336 € su 1.707 contatti).

**In assenza di indicazioni**

Usiamo la visita come contatto.

### Domanda 9 · Ricavo per m² e saturazione

Priorità: **dopo il SAL 1** · Riferimento: C5

**Contesto**

Proponiamo: **ricavo per m²** = ricavi di stand (area, maggiorazioni ed extra, dopo lo sconto) senza le sponsorizzazioni, diviso i m² venduti; **saturazione** = m² venduti su m² disponibili. Valori sui dati consegnati: ricavo per m² 194 € nel 2024 e 209 € nel 2025 (con le sponsorizzazioni sarebbero 233 € e 248 €); saturazione 66,1% nel 2024 e 70,8% nel 2025.

**Domanda**

Va bene questa definizione? Le sponsorizzazioni vanno escluse dal ricavo per m², perché non dipendono dalla superficie (per esempio il Main Stage o il torneo)?

**Proposta del team**

Ricavo per m² senza le sponsorizzazioni, che si mostrano a parte; saturazione in m² venduti.

**In assenza di indicazioni**

Usiamo queste definizioni.

## D. Regole commerciali

### Domanda 10 · Sconti e approvazioni

Priorità: **dopo il SAL 1** · Riferimento: C7

**Contesto**

Nei contratti 2024 e 2025 uno sconto è presente in 92 contratti su 198 (5, 10, 15 o 20%) e supera il 5% in 46. Vale in tutto 76.693 €, il 4,8% del listino, e non supera mai il 20%. Si applica al totale del contratto, extra e sponsorizzazioni compresi.

**Domanda**

- a) Qual è la regola degli sconti?
- b) Chi approva gli sconti oltre il 5%?
- c) Lo sconto vale anche su extra e sponsorizzazioni?
- d) Confermate la griglia proposta?

**Proposta del team**

Fino al 5%: decide chi vende, senza approvazione, e il sistema registra chi. Oltre il 5% e fino al 20%: un solo approvatore, che approva o rifiuta con un commento. Oltre il 20%: non ammesso. Lo sconto vale sul totale del contratto, come nei dati.

**In assenza di indicazioni**

Applichiamo la griglia con un solo approvatore e lo sconto sul totale del contratto.

### Domanda 11 · Pagamenti e data limite delle vendite

Priorità: **prioritaria** · Riferimento: C8

**Contesto**

Il listino prevede l'acconto del 30% «alla firma» e il saldo entro 30 giorni prima dell'apertura. In tutti i 198 contratti 2024-25 l'acconto scade 15 giorni dopo la firma e il saldo 30 giorni prima dell'apertura.

Con l'apertura del 18 dicembre 2026 il saldo scadrebbe il 18 novembre: un contratto firmato dopo il 3 novembre avrebbe l'acconto in scadenza oltre il saldo.

Nei file, inoltre, 8 contratti hanno il saldo senza data di pagamento (3 nel 2024, 5 nel 2025) e sono riportate solo le date, non gli importi pagati.

**Domanda**

- a) L'acconto è dovuto alla firma o entro 15 giorni dalla firma?
- b) Volete registrare nel sistema gli importi pagati o solo le date?
- c) Gli 8 saldi senza data sono crediti ancora aperti?
- d) Esiste una data oltre la quale non si vendono più stand?
- e) Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?

**Proposta del team**

Acconto a 15 giorni dalla firma e comunque non oltre la scadenza del saldo; registrazione delle sole date. Come regola di partenza per la data limite: 15 giorni prima della scadenza del saldo. Per il 2026 sarebbe il 3 novembre, già trascorso: per questo non la applichiamo finché non ci indicate la vostra.

**In assenza di indicazioni**

Nessuna data limite applicata. Gli 8 saldi senza data sono trattati come dati mancanti, senza solleciti.

### Domanda 12 · Importi di acconto e saldo, IVA

Priorità: **prioritaria** · Riferimento: N3

**Contesto**

Il listino indica l'acconto al 30%, ma i contratti riportano solo l'«imponibile». Non è scritto su quale importo si calcola l'acconto né come si determina il saldo.

**Domanda**

- a) Il 30% di acconto si calcola sull'importo dopo lo sconto?
- b) Il saldo è la differenza?
- c) I prezzi del listino sono IVA esclusa, e il preventivo deve mostrare anche l'IVA?

**Proposta del team**

30% dell'imponibile scontato, saldo = resto, preventivo con il solo imponibile come nei contratti. Esempio: stand di 144 m² in P1 in posizione d'angolo, con arredo base, allaccio da 6 kW e sconto del 10%: imponibile 30.704,40 €, acconto 9.211,32 €, saldo 21.493,08 €.

**In assenza di indicazioni**

Procediamo come nella proposta.

### Domanda 13 · Rinnovo e prelazione

Priorità: **dopo il SAL 1** · Riferimento: C6

**Contesto**

Il listino 2026 prevede la prelazione degli espositori dell'edizione precedente «fino al 31 marzo 2026 sullo stesso stand»: la data è trascorsa. Nei contratti 2025 il campo «rinnovo» vale 1 in 70 contratti su 110: tutti e 70 hanno un contratto 2024, e nessuno dei 40 con valore 0.

**Domanda**

- a) Il rinnovo riguarda l'edizione 2026 o la 2027?
- b) La prelazione vale ancora?
- c) «rinnovo = 1» significa «ha già esposto nell'edizione precedente»?

**Proposta del team**

«Rinnovo» = ha esposto nell'edizione precedente; la scadenza della prelazione è un parametro dell'edizione.

**In assenza di indicazioni**

Applichiamo la regola con la scadenza come parametro; la campagna di rinnovo usa l'edizione che ci indicherete.

### Domanda 14 · Regole del preventivo

Priorità: **dopo il SAL 1** · Riferimento: N8

**Contesto**

Nel 2025 ogni pacchetto di sponsorizzazione è venduto al massimo della disponibilità del listino (per esempio 10 pacchetti di contenuti social, 3 sponsor torneo, 1 naming del Main Stage).

**Domanda**

- a) Per quanto tempo un preventivo non firmato tiene occupati lo stand o un pacchetto di sponsorizzazione?
- b) Un contratto firmato può essere annullato? Cosa succede a un acconto già pagato?
- c) La disponibilità dei pacchetti di sponsorizzazione del listino vale per ogni edizione?

**Proposta del team**

Nessuna scadenza automatica del preventivo; annullamenti gestiti dall'ufficio commerciale; disponibilità dei pacchetti per edizione.

**In assenza di indicazioni**

Procediamo come nella proposta.

### Domanda 15 · Referenti, promemoria e solleciti

Priorità: **dopo il SAL 1** · Riferimento: N4

**Contesto**

L'anagrafica riporta il nome e l'e-mail di un referente per tutte le 135 aziende. Proponiamo un promemoria 3 giorni prima della scadenza di acconto e saldo e un sollecito il giorno dopo la scadenza.

**Domanda**

Possiamo usare l'e-mail del referente in anagrafica per promemoria e solleciti e per l'accesso dell'espositore al portale delle visite? Chi, nell'ufficio commerciale, riceve la copia?

**Proposta del team**

Sì, con copia all'ufficio commerciale.

**In assenza di indicazioni**

Usiamo l'e-mail del referente in anagrafica.

## E. Proposta: il passaporto ARCADE

### Domanda 16 · Passaporto ARCADE e sconto sul biglietto 2027

Priorità: **prioritaria** · Riferimento: C13

**Contesto**

Proponiamo il **passaporto ARCADE**: ogni stand espone un QR; il visitatore lo inquadra con il telefono e inserisce il codice del proprio biglietto, senza registrazione né dati personali aggiuntivi; ogni stand visitato vale un timbro (uno per stand e per giorno). Il sistema verifica che il biglietto esista e sia entrato quel giorno.

In base agli stand timbrati si può prevedere uno sconto sul biglietto 2027 a scalini e una classifica per classe di dimensione degli stand. Nel 2025 oltre un biglietto su quattro (26,5%) usa già un codice sconto (EARLY10: 8,7%).

**Domanda**

- a) Siete d'accordo con il passaporto, al posto di punti, premi, sorteggio e app per i visitatori?
- b) Siete d'accordo con uno sconto sul biglietto 2027 in base agli stand visitati? Con quali percentuali e quale tetto (proposta: 5%, 10%, 15%)?
- c) La vostra biglietteria può accettare codici sconto generati da noi, come già fa con EARLY10?
- d) Gli espositori accettano di esporre un cartello con il QR?
- e) Per i primi tre stand di ogni classe di dimensione vanno bene il titolo, la precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo? Quanto vale lo sconto?
- f) Possiamo aggiungere tre righe sulla scansione degli stand all'informativa privacy del biglietto? Chi è il titolare del trattamento?
- g) Le altre proposte (sconti per rinnovo e per più stand, percentuale sugli stand migliori): siete d'accordo? Con quali vincoli?

**Proposta del team**

Passaporto con sconto a scalini sul biglietto 2027 (5%, 10%, 15%) e classifica per classe. Lo sconto verrebbe attivato solo dopo la verifica della sua compatibilità con la normativa sulle manifestazioni a premio. Agli espositori mostriamo solo la loro posizione in classifica, mai i dati degli altri.

**In assenza di indicazioni**

Non realizziamo il passaporto: la visita a uno stand viene registrata dal personale dello stand, che scansiona il biglietto del visitatore.

### Domanda 17 · Biglietti gratuiti e accrediti nel passaporto

Priorità: **dopo il SAL 1** · Riferimento: N7

**Contesto**

Da valutare solo se approvate il passaporto. Nel 2025 i biglietti gratuiti sono 2.704 (2.414 «Gratuito under 8» e 290 «Accredito stampa»), il 6,4% dei biglietti.

**Domanda**

I biglietti gratuiti e gli accrediti ricevono timbri e sconto sul biglietto 2027?

**Proposta del team**

Timbri sì; sconto 2027 solo ai biglietti a pagamento.

**In assenza di indicazioni**

Gratuiti e accrediti esclusi dallo sconto.

## F. Chiarimenti sui dati ricevuti

### Domanda 18 · Contratti 2024 e anagrafica

Priorità: **dopo il SAL 1** · Riferimento: C11

**Contesto**

Nei contratti 2024 mancano l'id espositore e la partita IVA (88 contratti su 88), mentre l'anagrafica li ha.

**Domanda**

Esiste una chiave per collegare i contratti 2024 all'anagrafica? In alternativa, confermate il collegamento per nome?

**Proposta del team**

Collegamento per nome: 65 contratti con nome identico (ignorando maiuscole e punteggiatura), 14 che coincidono togliendo la forma giuridica (S.r.l., S.p.A. e simili), 9 con una sola lettera di differenza. Per 6 di questi il contratto 2025 con rinnovo sullo stesso stand conferma l'abbinamento; per 3 (C2024-0028, C2024-0037, C2024-0056) no, e resterebbero da collegare con il vostro aiuto.

**In assenza di indicazioni**

Procediamo come nella proposta.

### Domanda 19 · Rifiuti, stand senza dati, tipi di biglietto

Priorità: **dopo il SAL 1** · Riferimento: C12

**Contesto**

Nei file dei varchi risultano 230 letture rifiutate nel 2024 e 256 nel 2025. Nel 2025 26 stand venduti su 110 non hanno alcuna visita. Una riga delle visite riporta 912 scansioni alle 08:00 del 19/12/2025 sullo stand P1-A02, prima dell'apertura e molto sopra gli altri valori dello stand. I tipi di biglietto hanno nomi diversi nei due anni; la corrispondenza che proponiamo è:

| Tipo 2024 | Tipo 2025 |
|---|---|
| Intero | Giornaliero intero |
| Ridotto | Giornaliero ridotto 8-14 anni |
| Omaggio U8 | Gratuito under 8 |
| Abb. 3gg | Abbonamento 3 giorni |
| Family | Family 2 adulti + 2 ragazzi |
| Business | Business Day (venerdì mattina) |
| VIP | VIP Experience |
| Stampa | Accredito stampa |

**Domanda**

- a) Perché alcune letture sono rifiutate? Noi ne spieghiamo 195 (2024) e 221 (2025) come tentativi di rientro con un biglietto già entrato nello stesso giorno, e 35 per anno con codici che non esistono in biglietteria.
- b) Perché 26 stand non hanno visite?
- c) La riga con 912 scansioni è un errore?
- d) Confermate la corrispondenza dei tipi di biglietto?
- e) A cosa servono i codici sconto SCUOLA e STUDENTI (3.772 e 3.790 biglietti nel 2025, senza effetto sul prezzo)?

**Proposta del team**

Le letture rifiutate sono tentativi respinti e non ingressi; la riga da 912 è un errore del lettore, esclusa dai conteggi e segnalata; gli stand senza visite sono «nessun dato», mai zero; i tipi corrispondono come in tabella.

**In assenza di indicazioni**

Procediamo come nella proposta.

### Domanda 20 · Letture ai varchi e visite agli stand

Priorità: **dopo il SAL 1** · Riferimento: N5

**Contesto**

Un biglietto Family (quattro persone, un solo codice) genera nello stesso giorno da 3 a 5 letture allo stesso varco. In 924 casi nel 2024 e 1.117 nel 2025 lo stesso codice è letto più volte allo stesso varco entro 10 secondi. Nei dati delle visite 2025, per 44 degli 84 stand mancano da 1 a 3 ore su 30 (09:00–18:00, tre giorni): 70 ore in tutto su 2.520.

**Domanda**

- a) Le 3–5 letture di un Family sono i componenti del gruppo?
- b) Due letture dello stesso codice e dello stesso varco entro 10 secondi sono lo stesso passaggio?
- c) Un'ora senza riga nelle visite significa dato mancante o zero visite?

**Proposta del team**

a) Sì: la prima lettura vale 4 persone, le altre 0. b) Sì, stesso passaggio. c) Dato mancante, non zero.

**In assenza di indicazioni**

Procediamo come nella proposta.

### Domanda 21 · Passaggi prima dell'acquisto del biglietto

Priorità: **dopo il SAL 1** · Riferimento: N6

**Contesto**

Nel 2025 in 7.488 casi (13,4% degli ingressi) il passaggio al tornello risulta registrato prima dell'ora di acquisto del biglietto (6.042 nel 2024, 13,0%). Circa il 93% riguarda biglietti venduti alla cassa, in mediana 2,9 ore prima.

**Domanda**

L'ora registrata per le vendite alla cassa è quella di emissione del biglietto o quella di chiusura della vendita?

**Proposta del team**

L'ingresso resta valido; la riga è solo segnalata nel rapporto sulla qualità dei dati.

**In assenza di indicazioni**

Procediamo come nella proposta.

### Domanda 22 · Pianta degli stand

Priorità: **dopo il SAL 1** · Riferimento: C10

**Contesto**

La planimetria consegnata riporta, per ognuno dei 130 stand, codice, padiglione, metri quadrati, posizione e anno di attivazione, ma non coordinate.

**Domanda**

Esiste una pianta grafica degli stand o un elenco di coordinate?

**Proposta del team**

Se non esiste, uno schema a griglia ricavato dai codici degli stand (per esempio P1-B10).

**In assenza di indicazioni**

Usiamo lo schema a griglia.

## G. Altro

### Domanda 23 · Chi consulta i report

Priorità: **dopo il SAL 1** · Riferimento: N9

**Contesto**

I report per la direzione sono realizzati con Power BI. Il tipo di licenza necessaria dipende da chi li consulta, in particolare se sono persone interne o esterne all'azienda.

**Domanda**

Quante persone della direzione consulteranno i report? Appartengono tutte a Factory Studios?

**Proposta del team**

Solo direzione interna.

**In assenza di indicazioni**

Nel README finale descriviamo i requisiti di licenza in base a questa ipotesi.

### Domanda 24 · Riferimenti e-mail per lo stato settimanale

Priorità: **dopo il SAL 1** · Riferimento: C14

**Contesto**

La Commessa (p. 2) prevede, dal 16 novembre al 4 dicembre, un breve stato scritto settimanale per il cliente; i riferimenti e-mail vanno richiesti al cliente.

**Domanda**

A quali indirizzi e-mail dobbiamo inviare lo stato scritto settimanale?

**Proposta del team**

Quattro righe a settimana: cosa abbiamo fatto, cosa faremo la settimana dopo, cosa ci blocca, cosa chiediamo.

**In assenza di indicazioni**

Lo inviamo tramite il tutor del corso.

## Corrispondenza con i codici

| N. | Argomento | Priorità | Riferimento |
|---:|---|---|---|
| 1 | Conferma della data del SAL 1 | prioritaria | — |
| 2 | Stand 2026 già venduti o in trattativa | prioritaria | N1 |
| 3 | Date e orari dell'edizione 2026 | dopo il SAL 1 | C3 |
| 4 | Biglietteria e tornelli 2026: i dati in arrivo | prioritaria | N2 |
| 5 | Biglietto 2026: QR e codice leggibile | prioritaria | C9 |
| 6 | Visitatori e presenze | prioritaria | C1 |
| 7 | Uscite, capienze e avvisi | prioritaria | C2 |
| 8 | Costo per contatto | dopo il SAL 1 | C4 |
| 9 | Ricavo per m² e saturazione | dopo il SAL 1 | C5 |
| 10 | Sconti e approvazioni | dopo il SAL 1 | C7 |
| 11 | Pagamenti e data limite delle vendite | prioritaria | C8 |
| 12 | Importi di acconto e saldo, IVA | prioritaria | N3 |
| 13 | Rinnovo e prelazione | dopo il SAL 1 | C6 |
| 14 | Regole del preventivo | dopo il SAL 1 | N8 |
| 15 | Referenti, promemoria e solleciti | dopo il SAL 1 | N4 |
| 16 | Passaporto ARCADE e sconto sul biglietto 2027 | prioritaria | C13 |
| 17 | Biglietti gratuiti e accrediti nel passaporto | dopo il SAL 1 | N7 |
| 18 | Contratti 2024 e anagrafica | dopo il SAL 1 | C11 |
| 19 | Rifiuti, stand senza dati, tipi di biglietto | dopo il SAL 1 | C12 |
| 20 | Letture ai varchi e visite agli stand | dopo il SAL 1 | N5 |
| 21 | Passaggi prima dell'acquisto del biglietto | dopo il SAL 1 | N6 |
| 22 | Pianta degli stand | dopo il SAL 1 | C10 |
| 23 | Chi consulta i report | dopo il SAL 1 | N9 |
| 24 | Riferimenti e-mail per lo stato settimanale | dopo il SAL 1 | C14 |
