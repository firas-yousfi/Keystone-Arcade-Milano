# Controllo delle task del 26/11/2026

Fatto il 26/11/2026 da Firas Yousfi con l'assistente AI, dopo le risposte del cliente: le consegne segnate come fatte
dopo la revisione del 23/11 e le task aperte di `docs/task/README-STATO.md` sono state lette contro i file in `main`, il
codice e la specifica 1.3.0. Stato: `[DECISO]` da Firas Yousfi la sera del 26/11. Persone, ore e date di
`README-STATO.md` non cambiano, e le sue caselle non sono state toccate.

## 1. Cosa ha deciso Firas

- **M7 - T9** è provata da telefono: è a posto.
- **M5 - T1…T4:** le controlla e le corregge **Andrea Asselle** (sezione 4). Nessun lavoro nuovo a Babacar.
- **M9 - T1** si corregge; la scelta resta del team, **entro il 3/12** (serve a M8 - T9).
- Gli altri errori trovati si correggono nelle task (sezione 3).

## 2. Le consegne segnate come fatte

| Task | Esito |
|---|---|
| M4 - T6, M6 - T3, M7 - T9 | Tornano |
| M6 - T4 | Torna; la sua sezione di `report-power-bi.md` ha perso la formattazione |
| M5 - T1 | Non finita: flusso in Git con il testo della richiesta rotto, il documento dichiara prove non eseguite, manca «fatto il» |
| M5 - T2 | Non finita: il flusso non è in Git e il controllo del 24/11 ha trovato errori |
| M5 - T3 | Non finita: il flusso non è in Git e salta chi ha già pagato |
| M5 - T4 | Non c'è: né flusso né documento in Git |
| M9 - T1 | Unita e giustamente non spuntata: la riga «Scelta:» non è compilata |
| M3 - T11 | Chiusa (parola di Firas); la spunta la mette Andrea Comin (M8 - T4) |

## 3. Cosa è stato corretto

| Task | Cosa non tornava | Correzione |
|---|---|---|
| M8 - T7 | La scansione su `P1-A12` non poteva comparire nel portale, e il passo descriveva la vecchia variante | Stand di prova `P1-Z91`, passaggio accettato di oggi prima della scansione, visite tolte a fine prova |
| M7 - T5 | Chiedeva le visite simulate «alle 12:00 del 20/12», ma l'API dà l'ora del server | Si confronta quante sono; la cancellazione non tocca i dati demo |
| M8 - T4 | Il connector 1.3.0 fermerebbe app e flussi senza un accordo; 396,28 € in Power BI chiesto prima di M6 - T5 | Accordo con Andrea Asselle prima del connector; il valore si legge dopo «Aggiorna», senza salvare |
| M6 - T5 | Dopo `V020` il report chiama «persone diverse» i contatti; pagina di prova visibile | Etichetta, testo, pagina nascosta e formattazione del documento |
| M8 - T8 | Dava per confermate le date 2027 | Confermata solo la prelazione |
| M8 - T3 | Note superate da disdetta, vendite del giorno, connector | Nota del 26/11 |
| M4 - T4, M4 - T6 | Lavoro chiesto in task chiuse | Spostato in M8 - T6, insieme all'email dell'approvatore scritta nell'app |
| M8 - T5 | Il «Fatto quando» sulle email sarebbe fallito per le risposte fatte apposta per l'ufficio | Precisato |
| M8 - T9 | Credito Azure scritto come «8,5 mesi» (100 dollari contati come euro); mancava un limite | Circa 79 € il 16/11, cioè circa sei mesi e mezzo; formato dei codici 2026 fra i limiti |
| M4 - T8, M5 - T5 | Il Word per il cliente avrebbe unito i controlli interni sui colleghi | `scripts/raccolta/raccolta.mjs` li salta |
| M9 - T1 | Date del 15/11 passate, ripubblicazioni superate, documento senza la domanda del 23/11 | Task e documenti aggiornati |

## 4. M5: cosa controllare e correggere (Andrea Asselle)

**Subito.** Il 24/11 «Scadenze e solleciti» partiva ogni minuto e nessun documento dice che è stato spento: se è ancora
così, va spento prima di creare scadenze di prova, altrimenti la stessa email parte a ripetizione.

Il dettaglio di T1 e T2 è nel controllo del 24/11 (`docs/lavoro-svolto/M5/controllo-m5-t1-t2.md`).

- **M5 - T1, Approvazione sconti.** Testo della richiesta senza spazi, con lo sconto nel posto sbagliato e senza stand e
  totale; una risposta senza commento fa fallire il flusso; non controlla stato e validità del preventivo né gli errori
  dell'API. Il rifiuto è provato dal 26/11 (`docs/lavoro-svolto/M4/chiedi-approvazione.md`); sconto fino al 10% e oltre
  il 20% no. Nel documento restano solo le prove fatte davvero.
- **M5 - T2, Scadenze e solleciti.** Ricorrenza giornaliera; niente filtro `stato = firmato` (esclude chi ha pagato
  l'acconto); il campo è `pagato_il`, non `data_pagamento`; il nome è `espositore.ragione_sociale`; tre testi diversi e
  il passaggio all'amministrazione; un solo messaggio quando acconto e saldo scadono insieme.
- **M5 - T3, Campagna di rinnovo.** Il flusso filtra `stato = firmato` e non invita chi è «acconto pagato» o «saldato»
  (l'API ricava quei due stati dai pagamenti; l'app li tiene tutti e tre, `prelazione-e-rinnovo.md`). Nel documento
  mancano il testo dell'invito, cosa dipende da C6, le esecuzioni e cosa resta aperto.
- **M5 - T4, Allerta soglia.** In Git non c'è né il flusso né `allerta-soglia.md`: la PR 227 cambia solo la casella e il
  suo commit è vuoto. Le capienze (14.000, 4.200, 2.300) sono **ufficiali** dal 26/11: il documento non le dà come
  provvisorie. Il ramo `m5-t4-allerta-soglia-padiglione` si cancella a task finita.
- **Per tutti.** `X-Utente-Email` in ogni chiamata con il connector 1.3.0; destinatari letti da `leggiListino`; nessun
  indirizzo email di persone nei documenti (oggi ce ne sono nei tre documenti di M5); flussi in Git con l'esportazione di
  Andrea Comin (M9 - T2); contratti di prova tolti entro l'1/12; casella e «fatto il» solo con documento e prove. Quello
  che non si riesce a finire prima della demo si dice al team.

## 5. Come è stato controllato

- Persone, ore, date e dipendenze coincidono fra `README-STATO.md` e i 94 file delle task.
- La prova «durante» è stata riprodotta in locale, su una copia del database poi eliminata: senza un passaggio di oggi la
  scansione dà `422`; con il passaggio la visita è registrata; il portale di `P1-A12` resta sul 2025 con 1.005 visite;
  quello di `P1-Z91` passa da 1.102 a 1.103.
- Lo script del Word è stato provato con e senza l'elenco dei controlli interni: senza, tornano nel documento.
- Il 26/11 sono state lette le pagine Microsoft citate in `2026-11-23-dove-vive-la-soluzione-dopo-il-15-12.md`.
- L'API online rispondeva `404` a `/gestione.html`: non era ancora ripubblicata.
- Il dubbio sulla firma in `coda-anomalie.md` («Cosa resta aperto», 6) non è un difetto: nel sorgente il ripiego è una
  catena e `IfError` ha due argomenti.

## 6. Cosa non è verificato

- Power Automate, Power Apps e il database di Azure non sono stati aperti: i flussi che non sono in Git sono giudicati
  dai documenti.
- Il report è stato letto nei file del `.pbix`, non aperto in Power BI Desktop. I test dell'API non sono stati rilanciati.
- Le task chiuse prima del 23/11 non sono state ricontrollate (controlli del 21/11 e del 23/11).
