# M8-T8 · Prova dopo

Data della prova: 28 novembre 2026
Operatore: Andrea Comin
Ambiente: ARCADE Milano · Power Platform
Ruolo utilizzato: Commerciale di prova

## Obiettivo

Eseguire la prova funzionale successiva alle attività di riconciliazione, verificando i percorsi disponibili nell'applicazione e documentando gli esiti, i limiti di accesso e le anomalie riscontrate.

La prova è stata condotta senza modificare il codice, senza alterare il listino e senza inviare comunicazioni a espositori reali.

## Esito sintetico

La prova del rinnovo ha prodotto un preventivo 2027 con importi coerenti tra anteprima e valori restituiti dall'API.

Non è stato possibile completare l'intero collaudo previsto: alcune funzionalità non risultavano accessibili con il ruolo o nell'ambiente disponibili. In particolare non sono stati trovati il Portale Espositore e i report Power BI; il listino era in sola lettura e il flusso campagna non mostrava un'azione di invio email.

## Registro delle prove

| Passo | Atteso | Ottenuto | Esito |
|---|---|---|---|
| Rinnovo stesso stand | Creazione di un preventivo 2027 per lo stesso espositore e stand | Creato il preventivo C2027-0001 per Demo Due S.r.l., stand P1-Z92, con stato da firmare | Superato |
| Coerenza importi rinnovo | Anteprima coerente con i valori calcolati dall'API | Imponibile 3.344,00 €, IVA 735,68 €, totale 4.079,68 €. I valori API coincidono con l'anteprima | Superato |
| Stato rinnovo | Preventivo creato e consultabile senza firma automatica | C2027-0001 risulta da firmare; non è stata apposta alcuna firma | Superato |
| Portale Espositore | Consultazione P1-A12 e verifica visite totali 1.005, con valori giornalieri 268, 412 e 325 | Nella soluzione ARCADE Milano e nell'elenco generale delle app non è stata trovata un'app Portale Espositore accessibile all'operatore | Non verificabile |
| Report Power BI | Verifica rinnovi 70/88 (79,5%), 18 persi per 131.210 € e 40 nuovi per 195.684 €, oltre agli indicatori di confronto | In Power BI era disponibile soltanto l'area di lavoro personale; non sono stati trovati report ARCADE | Non verificabile |
| Esportazione e modifica listino 2027 | Esportazione CSV, modifica temporanea di un prezzo, caricamento e verifica del prezzo nel rinnovo, quindi ripristino del valore originale | La schermata Listino indicava sola lettura per il ruolo Commerciale di prova. Non erano visibili funzioni di esportazione o importazione CSV. Nessun prezzo è stato modificato | Bloccato |
| Rifiuto prelazione per altro espositore | Impedire la vendita dello stesso stand a un altro espositore fino al 31/03/2027 | Dalla planimetria è stato possibile aprire un nuovo preventivo soltanto per l'edizione 2026. Non è stato possibile impostare l'edizione 2027 e completare il caso di prova sullo stesso stand | Non verificabile |
| Invio campagna | Inviti inviati esclusivamente ai due indirizzi del team, senza contattare espositori | Il flusso Campagna di rinnovo è attivo, ma nel designer ispezionato non è stata individuata un'azione di invio email né sono risultati visibili destinatari. Il flusso non è stato eseguito | Non verificabile |

## Dettaglio del rinnovo

È stato aperto il percorso Rinnovi e generato il preventivo:

- Codice: C2027-0001
- Espositore: Demo Due S.r.l.
- Stand: P1-Z92
- Prodotto: P1 Console & PC
- Superficie: 16 m²
- Prezzo unitario: 190 €/m²
- Imponibile base: 3.040,00 €
- Maggiorazione angolo 10%: 304,00 €
- Imponibile: 3.344,00 €
- IVA 22%: 735,68 €
- Totale: 4.079,68 €
- Validità: 28/12/2026
- Stato: da firmare

Il totale e l'imponibile visualizzati nell'anteprima coincidono con quelli restituiti dall'API. Il preventivo è rimasto non firmato.

Nella schermata Rinnovi è stata inoltre osservata la regola di prelazione: gli espositori 2026 possono rinnovare lo stesso stand per il 2027 fino al 31/03/2027; successivamente lo stand può essere venduto dalla planimetria.

## Altre schermate ispezionate

### Listino

La schermata mostrava le voci e i relativi prezzi, ma riportava la dicitura Sola lettura. Non sono state effettuate modifiche.

### Contratti

Sono stati consultati gli otto contratti dell'edizione 2026. Tra quelli visibili figuravano C2026-9002 per Demo Due S.r.l. e stand P1-Z92 e C2026-9001 per Demo Uno S.r.l. e stand P1-Z91. Non sono state apportate modifiche.

### Pagamenti

La schermata mostrava tre contratti firmati. Per C2026-9004 erano visibili un acconto di 2.907 € e un saldo di 6.783 €, entrambi con scadenza 12/12/2026 e non ancora registrati come pagati. Non sono stati registrati pagamenti.

### Anomalie

È stata consultata la coda delle anomalie, che mostrava 111 righe relative alla fonte tornelli_2024 e alla regola Q-TOR-06. Nessuna anomalia è stata modificata.

### Campagna di rinnovo

Il flusso risulta attivo, con proprietario Babacar Sy. Nel designer sono stati osservati il trigger manuale con i parametri edizione rinnovo e conferma invio, una variabile e una condizione sulla conferma. Non è stata individuata un'azione di invio email nella struttura ispezionata. Il flusso non è stato avviato.

## Problemi e azioni necessarie

1. Verificare che il Portale Espositore sia pubblicato nell'ambiente corretto e assegnato all'operatore che deve eseguire il test.
2. Rendere disponibile il workspace Power BI ARCADE e i relativi report.
3. Concordare con un amministratore o con il responsabile commerciale una sessione con permessi adeguati per esportare, modificare temporaneamente e ripristinare il listino 2027.
4. Individuare un percorso di test che consenta di selezionare l'edizione 2027 e verificare il rifiuto della prelazione per un altro espositore sullo stesso stand.
5. Verificare il flusso Campagna di rinnovo con il proprietario: devono essere presenti l'azione di invio e i soli due destinatari interni autorizzati. Eseguire il test esclusivamente verso gli indirizzi del team.

## Decisioni e cautele

- Nessuna correzione di codice è stata eseguita nell'ambito di questa prova.
- Nessun preventivo è stato firmato.
- Nessun pagamento è stato registrato.
- Nessun prezzo del listino è stato modificato.
- Nessuna campagna è stata avviata.
- Nessuna comunicazione è stata inviata a contatti di espositori.
- Gli esiti non verificabili sono riportati come tali e non sono considerati superati.

## Conclusione

La prova del rinnovo e della coerenza degli importi tra anteprima e API è riuscita. Il collaudo complessivo resta parziale perché non sono stati disponibili alcuni strumenti, permessi o percorsi necessari per completare tutte le verifiche previste.

Le attività indicate nella sezione Problemi e azioni necessarie devono essere completate con i responsabili degli ambienti e dei flussi prima di considerare conclusa l'intera prova.
