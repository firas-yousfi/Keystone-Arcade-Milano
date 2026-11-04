# ARCADE Milano · Piano delle task (bozza da confermare)

Aggiornato al 29 ottobre 2026. Autore: Firas Yousfi, team Keystone.

Stato: **bozza**. Non è ancora `docs/README-STATO.md`: quel file nasce da questo dopo l'approvazione.

## Come leggere

- Una microtask è un ramo, una pull request e un file `docs/Mn/Mn-Tx-nome.md` (cartella della macrotask).
- L'ultima microtask di ogni macrotask è di Firas: unisce i `.md` della cartella in `docs/Mn/README-Mn.docx`, il file per il cliente.
- Ore: al massimo circa 8 a task. «Rev.» è il revisore dell'altra squadra, dove si toccano schema, contratto API, KPI o qualità dei dati.
- «Decide Firas»: chi prepara porta le opzioni, la scelta è del team lead.
- Le righe in corsivo, **proposta**, sono idee al cliente: si costruiscono solo se approva al SAL 1 e non contano nel carico.
- Sigle: Asselle e Comin sono Andrea Asselle e Andrea Comin; Albert è Albert Buche Spinu.

## Cosa è cambiato rispetto alla proposta del 29/10

1. **BID a 12 ore a settimana dal 2/11 al 27/11** (poi 8). I BAD restano a 8. Le date non cambiano.
2. **Comin non fa pagine web**: il portale espositori resta a Firas.
3. **Il repository è sull'account di Firas**, privato.
4. Per far stare i conti ho spostato tre cose: lo script di raccolta (M0 - T4) e l'API finta (M3 - T6) vanno a Vincenzo, che ha ore libere nella prima settimana; il controllo con la misura DAX (M6 - T5) passa al 2/12 e la raccolta M6 al 3/12.

## M0 · Avvio

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M0 - T1 Repository, README e README-STATO | Firas (BID 3) · 3 h | 30/10 | Crea il repository privato vuoto sul tuo account GitHub (nome da confermare, proposta `ARCADE-Milano`) e invita i sei colleghi. Struttura delle cartelle, README, `docs/README-STATO.md` con M0-M9, `AGENTS.md`. Il primo commit su `main` è tuo. |
| M0 - T2 Dati originali intatti | Vincenzo (BID 1) · 2 h | 2/11 | CSV e xlsx in `dati/originali/` senza toccarli, con file di impronte sha256. Repository privato. |
| M0 - T3 Regole di lavoro e modello di microtask | Babacar (BAD 4) · 3 h | 2/11 | Nome ramo, titolo PR, chi rivede cosa, modello del `.md` di ogni microtask. Una pagina di Git per il BAD. |
| M0 - T4 Script che unisce i `.md` in `.docx` | Vincenzo · 3 h · Rev. Firas | 2/11 | Legge `docs/Mn/` e produce il Word della macrotask con copertina Keystone e indice. Installato solo nel progetto. |
| M0 - T5 Raccolta M0 | Firas · 1 h | 3/11 | Primo `README-M0.docx` per il cliente. |

## M1 · Analisi e processo (SAL 1 il 6/11)

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M1 - T1 Processo di vendita e regole del listino | Asselle (BAD 1) · 3 h | 3/11 | Preventivo, contratto, acconto 30%, saldo a 30 giorni, rinnovo, con maggiorazioni ed extra del `Listino_2026`. |
| M1 - T2 Schede dei sei KPI | Albert (BAD 3) · 6 h · Rev. Alessio | 4/11 | Per ogni KPI: definizione, formula, grana, assunzioni, esempio sui dati 2025. |
| M1 - T3 Matrice ruolo × dato | Babacar · 4 h · Rev. Alessio | 4/11 | Chi vede e fa cosa (amministratore, commerciale, direzione, staff, espositore). Regole su minori e concorrenti. |
| M1 - T4 Regole di qualità | Vincenzo · 4 h · Rev. Albert | 4/11 | Anomalie osservate in tabella: fonte, condizione, trattamento (correggi, regola, quarantena). |
| M1 - T5 Elenco delle operazioni API | Firas · 3 h · Rev. Comin | 4/11 | 12 operazioni, 9 nel connector: metodo, percorso, input, output, errori, ruolo che può chiamarle. |
| M1 - T6 Criteri di accettazione | Albert · 4 h · Rev. Firas | 5/11 | Il brief completo non esiste: scrive cosa vuol dire «funziona» per prima, durante, dopo e per ogni operazione. |
| M1 - T7 Decisione: definizioni dei KPI da proporre | Albert prepara, decide Firas · 2 h · Rev. Alessio | 5/11 | Sceglie tra le cinque letture di «visitatori» e fissa permanenza e formule. Motivazione per le domande C1, C4, C5. |
| M1 - T8 Scheda del SAL 1 | Babacar · 3 h | 5/11 | Scaletta di 20 minuti, domande stampabili con spazio per le risposte, scarti che dichiariamo (pagina di scansione, brief assente). |
| M1 - T9 Mockup e stato aggiornati | Firas · 1 h | 5/11 | SAL 1 al 6/11, sezione «Sviluppo», domande. |
| M1 - T10 Esito del SAL 1 | Asselle · 2 h | 9/11 | Risposte di cliente e docente, decisioni, piano aggiornato. Conferma col docente le date del SAL 2 e del finale. |
| M1 - T11 Raccolta M1 | Firas · 1 h | 9/11 | `README-M1.docx`. |

## M2 · Modello dati e caricamento

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M2 - T1 Diagramma ER e dizionario dati v0 | Alessio (BID 2) · 4 h · Rev. Albert | 4/11 | Edizioni 2024-26, stand, contratti, biglietti, ingressi, visite, utenti. Chiavi e tipi. |
| M2 - T2 Bozza tabelle commerciali | Asselle · 3 h · Rev. Alessio | 4/11 | Colonne e regole di espositore, stand, listino, contratto, righe, acconti, prelazione, sponsor. |
| M2 - T3 DDL dello schema v0 | Alessio · 5 h · Rev. Asselle | 5/11 | Grezzo, pulito, quarantena, commerciale, utenti e ruoli, con migrazioni ripetibili. |
| M2 - T4 Congelamento schema v1 | Alessio · 1 h · Rev. Comin | 6/11 | Correzioni dal SAL 1 e versione fissata. |
| M2 - T5 Decisione: presenze, permanenza, capienze | Alessio prepara, decide Firas · 2 h | 9/11 | Permanenza di default (4 h), capienze provvisorie, uso delle uscite se esistono (C2). |
| M2 - T6 Adattatore biglietteria 2024-25 | Vincenzo · 7 h · Rev. Babacar | 10/11 | Tipi rinominati, province, fasce d'età, Family = 4 persone, «3 giorni». |
| M2 - T7 Adattatore tornelli 2024-25 | Vincenzo · 7 h · Rev. Babacar | 11/11 | Due formati, UTC → ora italiana, rifiuti, doppie letture, codici assenti in quarantena. |
| M2 - T8 Aggancio dei contratti 2024 | Albert · 3 h · Rev. Alessio | 10/11 | Tabella contratti → anagrafica: 65 esatti, 14 senza forma giuridica, 9 a mano. |
| M2 - T9 Dati commerciali 2024-26 caricati | Comin (BAD 2) · 4 h · Rev. Alessio | 11/11 | I 6 fogli (date seriali Excel) con l'aggancio. Pagamenti anomali in quarantena. |
| M2 - T10 Regole di qualità e quarantena | Alessio · 5 h · Rev. Albert | 12/11 | Tabella delle regole e della quarantena (riga e motivo), valida per tutte le fonti. |
| M2 - T11 Viste KPI, prima parte | Alessio · 8 h · Rev. Albert | 12/11 | Visitatori unici, presenze giornaliere, saturazione, ricavo/m². Una vista per KPI. |
| M2 - T12 Adattatore visite agli stand 2025 | Vincenzo · 3 h · Rev. Babacar | 18/11 | Conteggi orari. 912 scansioni alle 08:00 in quarantena. 26 stand «nessun dato», mai zero. |
| M2 - T13 Viste KPI, seconda parte | Alessio · 8 h · Rev. Albert | 20/11 | Picco e presenze stimate (permanenza regolabile), costo per contatto. |
| M2 - T14 Accesso per espositore e minori | Alessio · 4 h · Rev. Babacar | 20/11 | Ogni espositore vede solo il suo stand. Minori senza dati personali. Prova con due espositori. |
| M2 - T15 Raccolta M2 | Firas · 1 h | 20/11 | `README-M2.docx`. |

## M3 · Integrazione

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M3 - T1 Decisione: hosting dell'API in HTTPS | Firas · 1 h · Rev. Comin | 4/11 | Confronta le opzioni (servizio cloud o tunnel). Deve essere raggiungibile dal cloud Microsoft e dai telefoni. |
| M3 - T2 Decisione: chi scrive l'OpenAPI 2.0 | Comin prepara, decide Firas · 1 h | 4/11 | A mano o convertita da springdoc 3.1. Proposta: a mano per le 9 operazioni. |
| M3 - T3 Ambiente Developer | Comin · 2 h | 4/11 | Crea o verifica l'ambiente, due amministratori, i sei colleghi come maker. Tutti dentro entro il 13/11. |
| M3 - T4 Specifica OpenAPI 2.0 (9 operazioni) | Comin · 5 h · Rev. Firas | 5/11 | Bozza sotto 1 MB, validata. |
| M3 - T5 Congelamento contratto API v1 | Firas · 1 h · Rev. Comin | 6/11 | Dopo il SAL 1. Versione fissata. |
| M3 - T6 API finta in HTTPS | Vincenzo · 3 h · Rev. Comin | 6/11 | Risponde con dati d'esempio generati dalla specifica, nel posto scelto in T1. |
| M3 - T7 Custom connector (9 operazioni) | Comin · 5 h · Rev. Firas | 9/11 | Collegato all'API finta, ogni operazione provata. |
| M3 - T8 API commerciale, parte 1 | Firas · 5 h | 10/11 | Progetto Spring Boot, accesso al database, «chi sono io», listino, stand con stato. |
| M3 - T9 API commerciale, parte 2 | Firas · 8 h | 12/11 | Preventivo con righe in una transazione, firma del contratto, acconto e saldo. |
| M3 - T10 Connector sull'API vera | Comin · 3 h · Rev. Firas | 12/11 | Il connector crea un preventivo end-to-end. |
| M3 - T11 Soluzione ARCADE in Git | Comin · 3 h · Rev. Asselle | 18/11 | `pac solution unpack` nel repository e procedura dopo ogni lavoro finito. |
| M3 - T12 Raccolta M3 | Firas · 1 h | 18/11 | `README-M3.docx`. |

## M4 · Back-office Power Apps

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M4 - T1 App, ruoli, listino e planimetria | Asselle · 4 h | 6/11 | Struttura e pulsanti per ruolo. Schermate con dati d'esempio, pronte al connector. |
| M4 - T2 Preventivo | Asselle · 6 h | 12/11 | Stand dalla planimetria, maggiorazione, extra, sconto, totale. Salva con una chiamata. |
| M4 - T3 Contratto | Asselle · 3 h | 12/11 | Firma con data e stato dello stand. Primo contratto 2026 per il SAL 2. |
| M4 - T4 Acconti e saldi | Asselle · 5 h | 20/11 | Registra i pagamenti. Le date mancanti diventano anomalie. |
| M4 - T5 Prelazione e rinnovo | Asselle · 5 h | 25/11 | Rinnovabili e stato della prelazione, dopo la risposta C6. |
| M4 - T6 Coda anomalie | Asselle · 5 h · Rev. Vincenzo | 25/11 | Righe in quarantena: correggi o escludi. Mai il file del cliente. |
| M4 - T7 *Proposta P4:* sconti per rinnovo e più stand | Asselle · 4 h | 25/11 | Solo se il cliente approva. |
| M4 - T8 Raccolta M4 | Firas · 1 h | 27/11 | `README-M4.docx`. |

## M5 · Flussi Power Automate

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M5 - T1 Approvazione sconti | Babacar · 6 h | 13/11 | Fino al 5% nessuna approvazione. Dal 5 al 20% un solo approvatore, con commento (da confermare, C7). Oltre il 20% non ammesso. |
| M5 - T2 Scadenze e solleciti | Babacar · 6 h | 20/11 | Promemoria 3 giorni prima e sollecito il giorno dopo. Sotto le 750 esecuzioni al mese. |
| M5 - T3 Campagna di rinnovo | Babacar · 5 h | 27/11 | Invita gli espositori, dopo C6. |
| M5 - T4 Allerta soglia padiglione | Babacar · 4 h | 27/11 | Legge `GET /api/presenze` e avvisa sopra soglia. |
| M5 - T5 Raccolta M5 | Firas · 1 h | 30/11 | `README-M5.docx`. |

## M6 · Power BI

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M6 - T1 Collegamento e primo modello | Albert · 3 h | 12/11 | Power BI sul database di sviluppo, legge solo le viste. |
| M6 - T2 Report 2024-25 | Albert · 8 h | 18/11 | Visitatori, presenze, saturazione, ricavo/m², confronto edizioni. |
| M6 - T3 Report picco e costo per contatto | Albert · 6 h | 24/11 | Per padiglione e per stand, con «nessun dato». |
| M6 - T4 Report completo con il 2026 | Albert · 6 h | 27/11 | Contratti 2026, tre edizioni, rinnovi. |
| M6 - T5 Controllo con misura DAX | Albert · 4 h · Rev. Alessio | 2/12 | Visitatori, ricavo/m², costo per contatto uguali alla vista SQL. Facoltativo. |
| M6 - T6 Raccolta M6 | Firas · 1 h | 3/12 | `README-M6.docx`. |

## M7 · Web

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M7 - T1 Decisione: autenticazione di staff ed espositori | Firas · 1 h · Rev. Comin | 6/11 | Login e ruoli in tabella o chiave condivisa più email. Prima del congelamento del contratto. |
| M7 - T2 Decisione: variante della pagina di scansione | Vincenzo prepara, decide Firas · 1 h | 9/11 | Visitatore o personale, dopo le risposte C9 e C13. Stesso `POST /api/visite`. |
| M7 - T3 API: login, ruoli, accessi | Firas · 4 h | 17/11 | Staff, espositore, chiave del connector. |
| M7 - T4 API fiera: ingressi e presenze | Vincenzo · 6 h | 17/11 | `POST /api/ingressi` anche a blocchi. `GET /api/presenze?giorno=` con la stima. |
| M7 - T5 Simulatore | Vincenzo · 7 h | 20/11 | Rilegge i dati 2025 e li invia all'API a 1×, 2×, 5×. |
| M7 - T6 Cruscotto staff | Firas · 8 h | 20/11 | Presenze per padiglione, picco, soglie, schermo unico. |
| M7 - T7 API visite e dati del portale | Alessio · 5 h · Rev. Babacar | 24/11 | `POST /api/visite`, `GET /api/espositori/me/visite`. |
| M7 - T8 API anomalie | Alessio · 4 h · Rev. Asselle | 24/11 | `GET /api/anomalie`, `PATCH /api/anomalie/{id}`. |
| M7 - T9 Pagina di scansione | Vincenzo · 6 h · Rev. Babacar | 27/11 | Variante scelta in T2. Ora del server. |
| M7 - T10 Portale espositori | Firas · 8 h · Rev. Babacar | 27/11 | Login, visite per ora del proprio stand, riepilogo. Nessun dato dei concorrenti. |
| M7 - T11 *Proposta P1:* QR per stand e codice del giorno | Vincenzo · 4 h | 27/11 | Solo se il cliente approva. |
| M7 - T12 *Proposte P1-P3:* punti, premi, classifica per classe | Alessio · 4 h | 27/11 | Agli espositori solo la loro posizione. Solo se il cliente approva. |
| M7 - T13 Raccolta M7 | Firas · 1 h | 30/11 | `README-M7.docx`. |

## M8 · Test e demo

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M8 - T1 Stato scritto del 20/11 | Asselle · 1 h | 20/11 | Quattro righe: fatto, prossima settimana, bloccanti, richieste al cliente. Lo invia Firas. |
| M8 - T2 Stato scritto del 27/11 | Asselle · 1 h | 27/11 | Come sopra. |
| M8 - T3 Congelamento delle funzioni | Firas · 1 h | 27/11 | Da qui solo correzioni. |
| M8 - T4 Riconciliazione dei numeri | Comin · 5 h · Rev. Alessio | 30/11 | Stessi valori in vista SQL, Power BI, cruscotto, portale (51.259 → 49.441 → 55.498). |
| M8 - T5 Prova di isolamento e minori | Babacar · 4 h · Rev. Alessio | 30/11 | Tentativi di vedere stand altrui e dati di minori: devono fallire. |
| M8 - T6 Prova «prima» | Asselle · 4 h | 2/12 | Preventivo, contratto, acconto, sollecito, rinnovo, con più persone. |
| M8 - T7 Prova «durante» | Vincenzo · 4 h | 2/12 | Simulatore, cruscotto, allerta. Visite, portale. |
| M8 - T8 Prova «dopo» | Alessio · 3 h | 2/12 | Riepilogo espositore, confronto edizioni, rinnovo. |
| M8 - T9 README finale | Comin · 4 h · Rev. Firas | 3/12 | Architettura, scelte, strada A, nota onesta sulle licenze, limiti noti. |
| M8 - T10 Copione della demo | Asselle · 4 h | 3/12 | Tre fasi, 15 minuti, piano B senza rete. |
| M8 - T11 Raccolta M8 | Firas · 1 h | 4/12 | `README-M8.docx`, pronto per la presentazione. |

## M9 · Dopo la consegna

| Task | Chi | Entro | Cosa deve fare |
|---|---|---|---|
| M9 - T1 Decisione: dove vive la soluzione dopo il 15/12 | Comin prepara, decide Firas · 2 h | 13/11 | Risposta del docente (D4), prima dello stop del 15/11 agli ambienti nuovi. Include dove gira l'API per il 18-20/12. |
| M9 - T2 Soluzione e API portate nell'ambiente scelto | Comin · 6 h | 11/12 | Export, import, connessioni rifatte. |
| M9 - T3 Prova dopo il trasloco | Comin · 3 h | 14/12 | App, flussi e connector funzionano. |
| M9 - T4 Raccolta M9 | Firas · 1 h | 15/12 | `README-M9.docx`. |
