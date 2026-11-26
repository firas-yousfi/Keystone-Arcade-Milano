# Congelamento delle funzioni di venerdì 27/11/2026

Preparato il 26/11/2026 sera da Firas Yousfi con l'assistente AI (M8 - T3). Vale da **venerdì 27/11**. Stato:
`[DECISO]` da Firas Yousfi con l'unione della pull request di M8 - T3. Lo stato di ogni funzione è quello del 26/11 sera;
come è stato controllato è in `docs/lavoro-svolto/M8/congelamento-delle-funzioni.md`.

## 1. La regola: da qui solo correzioni

- Da venerdì 27/11 non si aggiungono funzioni.
- Si correggono gli errori. Ogni correzione è una pull request che dice qual è l'errore, come si vede e come è stata
  provata.
- Quello della sezione 3 era già previsto prima del congelamento: si finisce entro la data della sua task, senza
  allargarlo.
- Quello che non è un errore e non è nella sezione 3 non si fa: si scrive come prossimo passo.
- Se non è chiaro se è un errore o una funzione nuova, si chiede al team.

## 2. Cosa c'è

**Come si legge.** «C'è»: funziona. «Non ancora online»: è in `main` e provata in locale, sull'API pubblicata arriva dopo
`V020`, `V021` e la nuova pubblicazione (M8 - T4). «In parte»: il resto è nella sezione 3. I criteri `CA` sono quelli di
`docs/lavoro-svolto/M1/criteri-di-accettazione.md`; dove il testo del criterio è superato si veda la sezione 6.

### Prima: vendere uno stand

- **C'è.** Listino e planimetria nell'app, con lo stato di ogni stand. API: CA-11, CA-12, CA-13, CA-14.
- **C'è.** Anagrafica degli espositori. CA-15, CA-16.
- **C'è.** Preventivo con maggiorazioni, extra, sponsorizzazioni, sconto fino al 20%, IVA a parte e validità di 30
  giorni; uno stand o un pacchetto già venduto è rifiutato. CA-19, CA-20; CA-17 e CA-18 per importi e codici.
- **In parte.** Approvazione degli sconti oltre il 10%: l'API e il pulsante «Chiedi approvazione» nell'app ci sono,
  approvazione e rifiuto sono provati dall'app il 26/11; il flusso ha il testo della richiesta da correggere e una
  risposta senza commento lo fa fallire. CA-23, CA-24.
- **C'è.** Firma, chiusore registrato e scadenze di acconto e saldo. CA-25, CA-26.
- **C'è.** Registrazione di acconto e saldo, ritardi, elenco dei contratti. CA-21, CA-22, CA-27, CA-28, CA-29.
- **C'è.** Coda delle anomalie: nell'app e nell'API, con «Correggi» ed «Escludi». CA-30, CA-31, CA-32, CA-33.
- **C'è.** Rinnovo 2027 nell'app: chi può rinnovare, stato e scadenza della prelazione letta dal database, preventivo
  sullo stesso stand (M4 - T5 e T6).
- **Non ancora online.** Prelazione imposta dall'API: fino al 31/3/2027 uno stand lo riconferma solo chi lo aveva.
- **Non ancora online.** Pagina Gestione: listino in CSV, utenti e ruoli, IVA del singolo contratto, disdetta,
  indirizzi dei messaggi, date dell'edizione. L'app di vendita non mostra ancora lo stato `disdetto` e quell'IVA.
- **Non funziona ancora.** Flusso «Scadenze e solleciti» (M5 - T2).
- **In parte.** Flusso «Campagna di rinnovo»: non invita chi ha già pagato (M5 - T3).

Scenario intero «prima» (CA-06): **non ancora provato** (M8 - T6).

### Durante: la fiera

- **C'è.** Ingressi dai varchi a blocchi, con la loro chiave; una lettura mandata due volte conta una volta. CA-36,
  CA-37.
- **Non ancora online.** Un passaggio accettato con un codice non ancora in biglietteria conta subito; la sera si
  completa e quello che resta senza biglietto va fra le anomalie.
- **C'è.** Presenze stimate per padiglione, picco e persone entrate in un'ora. CA-34, CA-35.
- **C'è.** Cruscotto dello staff con l'avviso al 90% sullo schermo.
- **C'è.** Pagina di scansione dello stand e registrazione della visita con l'ora del server. CA-38, CA-39.
- **Non verificabile.** Flusso «Allerta soglia padiglione»: in Git non c'è (M5 - T4). L'avviso chiesto dal cliente è
  quello del cruscotto.
- **Da fare.** Simulatore della giornata (M7 - T5, 30/11).

Scenario intero «durante» (CA-07): **non ancora provato** (M8 - T7).

### Dopo: i risultati

- **C'è.** Portale dell'espositore: visite del proprio stand per giorno e ora, «nessun dato» dove non ce ne sono, niente
  degli altri. CA-40, CA-41, CA-42.
- **C'è.** Report della direzione: visitatori, presenze, saturazione, ricavo per m², confronto, picco, costo per
  contatto e per visita, contratti 2026, tre edizioni e rinnovi (M6 - T1…T4).
- **In parte.** Il report mostra ancora 400,56 € per contatto: con la risposta del cliente sono 396,28 €, da aggiornare
  dopo `V020` insieme a due scritte (M6 - T5).

Scenario intero «dopo» (CA-08): **non ancora provato** (M8 - T8).

### Per tutte le fasi

- **C'è.** Caricamento di biglietteria, tornelli, dati commerciali, visite e contatti, con la quarantena e il motivo di
  ogni riga; i file del cliente restano identici. CA-02.
- **C'è.** Indicatori in un posto solo, le viste SQL. Il confronto fra vista, report, cruscotto e portale (CA-01) è da
  fare (M8 - T4).
- **C'è.** Accessi e ruoli; ogni espositore vede solo il suo stand, nel database e nell'API. CA-09, CA-10, CA-42. I
  tentativi di violazione a mano (CA-03, CA-04) sono da fare (M8 - T5).
- **Da fare.** La demo di 15 minuti (CA-05, M8 - T10).

## 3. Cosa si finisce ancora (era già previsto)

| Cosa | Chi | Task | Entro |
|---|---|---|---|
| `V020` e `V021` su Azure, nuova pubblicazione, connector 1.3.0 | Andrea Comin | M8 - T4 | subito, entro 30/11 |
| `npm run demo` su Azure (`demo.amministrazione`) | Alessio | M8 - T8 | dopo la pubblicazione |
| App: `disdetto`, IVA del contratto, messaggio della prelazione, email in ogni chiamata, approvatore dai destinatari; flussi che leggono i destinatari | Andrea Asselle | M8 - T6 | 2/12 |
| Correzioni ai flussi di M5 - T1…T4 | Andrea Asselle | `2026-11-26-controllo-delle-task.md`, §4 | prima di M8 - T6 |
| Simulatore | Vincenzo | M7 - T5 | 30/11 |
| Report: 396,28 €, scritte, pagina di prova | Albert | M6 - T5 | 2/12 |
| Riconciliazione e isolamento | Andrea Comin, Babacar | M8 - T4, T5 | 30/11 |
| Prove delle tre fasi | Andrea Asselle, Vincenzo, Alessio | M8 - T6, T7, T8 | 2/12 |
| README finale e copione | Andrea Comin, Babacar | M8 - T9, T10 | 3/12 |
| Ultima esportazione della soluzione, consegna e prova | Andrea Comin | M9 - T2, T3 | 8/12 e 9/12 |

## 4. Cosa non c'è, e perché

- **Passaporto** (QR per stand, un timbro al giorno, sconto sul biglietto 2027, codici sconto, classifica per classe):
  il cliente non l'ha approvato il 5/11. M7 - T11, T12, T13; CA-43…CA-48 e CA-50. Si presenta come proposta per il
  futuro con la scheda «App del visitatore» del mockup, senza costruire altro.
- **Sconti per rinnovo progressivo e per più stand:** non approvati il 5/11. M4 - T7, CA-49.
- **Regole fiscali per le aziende estere:** il cliente non le chiede; l'aliquota si cambia sul singolo contratto.
- **Solleciti per i crediti delle edizioni passate:** scelta del cliente (26/11), si mostrano all'amministrazione.
- **Scelta dell'edizione nel portale:** il portale mostra l'ultima edizione dell'espositore; aggiungerla ora sarebbe una
  funzione nuova.
- **Nota di un'anomalia rileggibile nell'app, e correzione che cambia i dati puliti:** «Correggi» registra la decisione,
  non modifica il dato (`docs/lavoro-svolto/M4/coda-anomalie.md`).
- **Più di un approvatore:** il cliente ne vuole uno, il direttore commerciale.

## 5. Limiti noti

- Date e listino 2027 provvisori (il listino lo carica l'ufficio commerciale dalla pagina Gestione).
- La pagina di scansione presume che i codici dei biglietti 2026 siano `T` e cifre.
- La permanenza media di 4 ore è una stima, dichiarata accanto al numero.
- `POST /api/visite` non ha un limite alle chiamate; un biglietto non ancora in biglietteria scansionato due volte lascia
  due righe fra le anomalie.
- Il blocco dopo 5 password sbagliate sta in memoria; un biglietto che si scopre del giorno sbagliato solo la sera non
  viene scartato; la disdetta non si annulla dalla pagina.
- Finché il connector non è la 1.3.0, nell'app tutti risultano lo stesso utente.
- I flussi usano connessioni di singole persone, da rifare nell'ambiente di consegna.
- L'ambiente Developer è sospeso dal 15/12; dopo la consegna il sistema lo valuta Factory Studios.
- Sul database di Azure ci sono contratti di prova da togliere entro l'1/12 (M8 - T6).

## 6. Criteri di accettazione superati da decisioni successive

Il documento dei criteri è del 2/11 e non si riscrive: valgono queste correzioni.

| Criterio | Dice | Vale | Da quando |
|---|---|---|---|
| CA-01 | presenze 46.425 e 55.498; ricavo per m² 194 € e 209 €; picco 8.647 | 45.670 e 54.619; 159 € e 171 €; 7.544 | 5/11 |
| CA-06, CA-17 | con sconto 10% il preventivo è in approvazione | nasce `da firmare`; l'approvazione serve oltre il 10% | 5/11 |
| CA-07, CA-34 | presenze alle 13:30 circa 20.000; picco 8.647 | 19.243; 7.544 | 5/11 e 8/11 |
| CA-07 | si scansiona lo stand `P1-A12` | il personale scansiona il biglietto; la prova usa `P1-Z91` | 16/11 e 26/11 |
| CA-08 | presenze giornaliere +19,5% | +19,6% | 5/11 |
| CA-18, CA-24 | testo esatto del messaggio | stesso codice (`409`, `422`), testo più preciso; il commento è obbligatorio sempre | 6/11 |
| CA-25 | acconto e saldo il 18/11 | acconto 15 giorni dopo la firma; se cade dopo il saldo scadono insieme | 5/11 |
| CA-26 | lo sconto 10% manda in approvazione | serve uno sconto oltre il 10% | 5/11 |
| CA-04 | nessuna email fuori dai contratti e nessuna colonna con «nome» | `nome_padiglione` è il nome di un padiglione; `/api/io` e le anomalie gestite mostrano l'email dell'utente dell'ufficio: non sono dati dei visitatori | 26/11 |
| CA-49 | approvazione oltre il 5% | oltre il 10% | 5/11 |

## 7. Le task non spuntate il 26/11

- M3 - T11: **fatta** (chiusa; la spunta la mette Andrea Comin).
- M4 - T7, M7 - T11, M7 - T12, M7 - T13: **non fatte**, proposte non approvate dal cliente il 5/11.
- M4 - T8, M5 - T5, M6 - T6, M7 - T14, M8 - T12, M9 - T4: **non fatte**, sono le raccolte per il cliente.
- M6 - T5, M7 - T5, M8 - T4, M8 - T5, M8 - T6, M8 - T7, M8 - T8, M8 - T9, M8 - T10, M9 - T2, M9 - T3: **non fatte**,
  sezione 3.
- M9 - T1: **fatta**: la scelta (opzione B, sandbox ITS) è arrivata la sera del 26/11, dopo la prima stesura di questo elenco. Resta da verificare che la sandbox ci sia (M9 - T2).
- M5 - T1, T2, T3, T4 risultano spuntate ma sono **fatte in parte** o non verificabili (sezione 2 e
  `2026-11-26-controllo-delle-task.md`).
