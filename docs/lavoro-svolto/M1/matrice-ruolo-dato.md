Autore: Firas Yousfi (BID) · fatto il 3/11/2026 · ramo `m1-t3-matrice-ruolo-dato`

# M1 - T3 · Matrice ruolo × dato

**Nota del 2/12/2026:** dal 5/11 la soglia di approvazione è il **10%** (`aggiornamenti-del-5-11.md`): dove questo documento dice 5%, vale 10%.

Chi vede e chi può fare cosa, per ruolo, su ogni tipo di dato. Da qui nascono la tabella utenti (M2 - T3), l'accesso per espositore e la tutela dei minori (M2 - T14), le scelte di autenticazione (M7 - T1), i pulsanti delle app (M4 - T1) e i controlli dell'API (M7 - T3). La prima consegna del 3/11 (Babacar Sy) non seguiva la task: aveva 7 righe su almeno 15 e nessuna regola su concorrenti e minori. Questa versione la sostituisce.

**Marcatori.** **ASSUNZIONE**: l'abbiamo scelta noi, il cliente non l'ha detta. **IN ATTESA**: dipende da una risposta, col codice della domanda.

## 1. I ruoli, dove lavorano e come entrano

| Ruolo | Dove lavora | Come entra | Nell'API |
|---|---|---|---|
| Amministratore | Power Apps | Account Microsoft del team nell'ambiente Developer. L'app chiama l'API con la chiave condivisa e l'email dell'utente | `amministratore` |
| Commerciale | Power Apps | Come l'amministratore | `commerciale` |
| Direzione | Power BI | Licenza Power BI (D9, IN ATTESA). Il report si collega al database con un utente di sola lettura sullo schema `kpi` | Nessuno: non passa dall'API (ASSUNZIONE) |
| Staff | Cruscotto web | Login della pagina web: come si autentica lo decide M7 - T1, non questo documento | `staff` |
| Espositore | Portale web | Come lo staff (M7 - T1). Ogni espositore ha un solo stand per edizione | `espositore` |
| Visitatore | Solo mockup | Nessun account: con il passaporto (proposta, C13) si identifica con il codice del biglietto | Nessuno |

Il ruolo lo decide l'API dalla tabella utenti, mai l'app (decisioni del 24/10, §3 e punto 12). Non ci sono altri ruoli. Non sono ruoli, e non compaiono nella matrice come colonne:

- **La chiave dei varchi**: scrive gli ingressi (`POST /api/ingressi`), non è un utente.
- **L'account di servizio dei flussi**: ha il ruolo `amministratore`. Per la demo «approvatore» è un utente `amministratore` e «osservatore» è la direzione che guarda il report Power BI e non ha un utente nell'API, come dice la tabella sopra (decisione del 4/11).
- **«Chi ha chiuso la vendita»**: è un campo del contratto, non un ruolo.

## 2. La matrice

`M` vede e modifica · `V` vede · `V*` vede solo il proprio · `-` niente. Le celle descrivono quello che il ruolo può fare attraverso l'app, l'API, il database o il report. Nessuna cella è vuota.

| N. | Dato | Amministratore | Commerciale | Direzione | Staff | Espositore | Visitatore (solo mockup) |
|---|---|---|---|---|---|---|---|
| 1 | Listino 2026: voci, prezzi, disponibilità | V | V | - | - | - | - |
| 2 | Planimetria e stato degli stand | V | V | - | - | - | V |
| 3 | Preventivi | M | M | - | - | - | - |
| 4 | Contratti: firma, stato, scadenze | M | M | - | - | - | - |
| 5 | Pagamenti: acconti e saldi | M | M | - | - | - | - |
| 6 | Esito dell'approvazione di uno sconto oltre il 5% | M | V | - | - | - | - |
| 7 | Anagrafica degli espositori: azienda, partita IVA, città | V | V | - | - | - | - |
| 8 | Referenti degli espositori: `referente`, `email_referente` | V | V | - | - | - | - |
| 9 | Ingressi ai varchi: letture con il codice del biglietto | - | - | - | - | - | - |
| 10 | Presenze per padiglione (stima, aggregate) | V | - | V | V | - | - |
| 11 | Visite al proprio stand | V | - | V | V | V* | - |
| 12 | Visite agli stand degli altri espositori | V | - | V | V | - | - |
| 13 | Classifica: la propria posizione | V | - | - | V | V* | - |
| 14 | Classifica: i conteggi degli altri stand | V | - | - | V | - | - |
| 15 | Coda delle anomalie (quarantena) | M | M | - | - | - | - |
| 16 | Utenti e ruoli | M | V* | - | V* | V* | - |
| 17 | KPI aggregati: viste dello schema `kpi` e report | V | - | V | - | - | - |
| 18 | Biglietti singoli: `Fascia eta titolare`, `Provincia`, `Codice sconto` | - | - | - | - | - | V* |
| 19 | Contatti 2025 (`contatti_stand_2025.csv`, storico) | - | - | - | - | - | - |
| 20 | Dati personali dei minori | - | - | - | - | - | - |
| 21 | Passaporto: timbri e sconto 2027 del biglietto | - | - | - | - | - | V* |

**Note alle righe.**

- **1, 2.** L'amministratore ha `V` e non `M`: oggi nessuna operazione dell'API scrive il listino o la planimetria, che si cambiano solo con il caricamento dei dati (M2 - T9). Se servono dall'app è una chiamata nuova e la decide Firas (ASSUNZIONE).
- **4.** Il commerciale vede tutti i contratti e non solo i suoi: `GET /api/contratti` non filtra per chi ha chiuso la vendita (ASSUNZIONE).
- **6.** Scrive l'esito solo l'amministratore (l'account del flusso). Chi sia l'approvatore vero è **IN ATTESA (C7)**; il commerciale vede lo stato del preventivo, non può approvarlo.
- **8.** Dati personali di persone, anche se inventati. `email_referente` esce solo da `GET /api/contratti`, perché serve ai flussi di M5 (M1 - T5, §7 punto 11): risolve il punto aperto di M1 - T5 sul «dato personale nei flussi».
- **9.** Le letture le scrive la chiave dei varchi (e il simulatore) e le legge solo l'API per calcolare le presenze. Nessun ruolo le consulta una per una.
- **10-12.** Lo staff vede conteggi di tutti gli stand perché la classifica gli serve (analisi §5.5); la direzione li vede nei report (costo per contatto per stand, M6 - T3). L'espositore mai.
- **13, 14.** Solo se il cliente approva la classifica: **IN ATTESA (C13)**. L'espositore vede solo la propria classe e la propria posizione.
- **16.** `V*` per commerciale, staff ed espositore: `GET /api/io` restituisce il proprio nome e ruolo. Solo l'amministratore crea e cambia utenti e ruoli.
- **17.** La direzione e l'amministratore vedono solo numeri aggregati. Anche i conteggi per fascia d'età o provincia sono aggregati (nessun singolo biglietto): ASSUNZIONE.
- **18.** Il dettaglio per biglietto non lo vede nessun ruolo. Il visitatore vedrebbe il proprio biglietto solo nel mockup.
- **19.** Il file è storico e non si carica finché il team non decide (M2 - T15, IN ATTESA). Se verrà caricato lo vedrà solo l'amministratore, e senza l'email dei 14-17 (regola 6 della sezione 3).
  **Aggiornato il 16/11** (scelta del team e di Firas, `docs/decisioni/2026-11-16-contatti-2025.md`). La riga 19 della tabella resta com'era; ora vale questo:
  - **Dove stanno.** I contatti 2025 sono nel database in `grezzo.contatti_2025` e `pulito.contatto`, **senza e-mail**. I 14–17 e i contatti senza consenso stanno solo in quarantena, senza e-mail.
  - **Chi li legge.** `pulito.contatto` non è letto da nessuna operazione dell'API. I contatti escono solo **aggregati per stand** nelle viste `kpi` (costo per contatto, Power BI).
  - **L'espositore** non li vede. **ASSUNZIONE**, da confermare con Firas: se l'espositore deve vedere il numero di contatti del proprio stand nel portale.
  - **Ruoli.** Dalla PR #136 (`docs/decisioni/2026-11-04-ruoli-migrazioni-e-avvisi-ad-andrea-asselle.md` §1) i ruoli sono amministratore, commerciale, staff ed espositore. La direzione non è un ruolo dell'applicazione: guarda il report Power BI con l'utente di sola lettura su `kpi`.
- **20.** Nessun ruolo, nemmeno l'amministratore. Vedi la sezione 3, regola 6.
- **21.** Solo se il cliente approva il passaporto: **IN ATTESA (C13)**. Il visitatore non ha un account: il codice del biglietto basta, e non vede i timbri degli altri.

## 3. Le regole su concorrenti e minori

Ogni regola si prova con una chiamata o una query e dice cosa deve succedere. Le prove vere le fa M8 - T5.

**Concorrenti** (requisito del cliente: «gli espositori non vedono i dati dei concorrenti»)

1. **Un espositore che chiede le visite di uno stand non suo riceve sempre quelle del proprio.** `GET /api/espositori/me/visite` non ha un parametro che scelga lo stand: con `?codice_stand=` dello stand di un altro, la risposta resta quella del proprio stand (CA-03, CA-42).
2. **Un espositore che interroga il database con il suo ruolo legge solo le righe del proprio stand.** Per lo stand di un altro la query restituisce zero righe (M2 - T14).
3. **Della classifica l'espositore riceve solo `classe`, `posizione` e `su`.** Mai un conteggio di visite di un altro stand, nemmeno sommato per padiglione.
4. **Un espositore che chiama `GET /api/presenze`, `GET /api/stand` o un'altra operazione commerciale riceve `403`** (CA-14, CA-35). Lo stesso vale per lo staff sulle operazioni commerciali (CA-12, CA-22, CA-31).
5. **Il commerciale che chiama `POST /api/contratti/{id_contratto}/approvazione` riceve `403`**: scrive l'esito solo l'amministratore (CA-23).

**Minori e dati personali** (requisito del cliente: «i dati dei minori sono tutelati»)

6. **Per un titolare minore nessun dato che lo riguarda esce dal sistema.** Non lo vede nessun ruolo, nemmeno l'amministratore: né `Fascia eta titolare` né `Provincia` riferite a un singolo biglietto, né l'`email` dei 14-17 dei contatti 2025. Titolare minore vuol dire fascia `0-7`, `8-13`, `14-17`, `famiglia` o vuota (regole Q-BIG-03 e Q-BIG-04 di M1 - T4; il Business Day e l'accredito stampa senza fascia sono adulti, Q-BIG-05). La soglia è **ASSUNZIONE: 18 anni**, più severa del minimo di legge (14); la conferma è **D7** (vedi sezione 4).
7. **Nessuna risposta dell'API, vista, report o pagina contiene email, nomi o fasce d'età di singoli visitatori**: le visite sono conteggi anonimi per stand e ora (CA-04). La sola email di persone che l'API restituisce è `email_referente` degli espositori, e solo ad amministratore e commerciale (riga 8).
8. **Power BI, con l'utente di sola lettura, legge le viste dello schema `kpi` e nient'altro**: una `SELECT` su una tabella con quell'utente dà errore (M6 - T1).
9. **Il file dei contatti 2025 non è in nessuna tabella, vista o chiamata finché M2 - T15 non decide di caricarlo.**
   **Aggiornato il 16/11:** regola superata. M2 - T15 ha deciso di caricare i contatti senza e-mail (`docs/decisioni/2026-11-16-contatti-2025.md`; vedi la nota alla riga 19). La regola 6 resta: l'e-mail dei 14–17 non entra nel database.
10. **Un'app che dichiara un ruolo non lo ottiene.** Una chiamata con la chiave giusta e un'email che non è fra gli utenti riceve `403`; senza chiave riceve `401` (CA-10).

## 4. Dove viene fatta rispettare

| Righe e regole | Dove | Come |
|---|---|---|
| 1-8, 15 (e regola 10) | API e Power Apps | L'API decide il ruolo dalla tabella utenti e risponde `403` se non è fra quelli della chiamata (`docs/lavoro-svolto/M1/operazioni-api.md`, tabella 1). L'app mostra i pulsanti dopo `GET /api/io`, ma l'API ricontrolla |
| 6 (e regola 5) | API e flusso | `registraEsitoApprovazione` solo `amministratore`. Nell'app non c'è un pulsante di approvazione per il commerciale |
| 8 (e regola 7) | API e viste SQL | `email_referente` solo nella risposta di `GET /api/contratti`. `GET /api/espositori` e le viste `kpi` non lo contengono |
| 9 | API | Solo `POST /api/ingressi` con la chiave dei varchi. Non c'è nessuna operazione che legga una lettura singola |
| 10, 17 (e regola 8) | Power BI e vista SQL | Report sull'utente di sola lettura con `SELECT` solo sullo schema `kpi` (M2 - T3, M6 - T1); il cruscotto usa `GET /api/presenze` (staff e amministratore) |
| 11, 12 (e regole 1, 2) | API, vista SQL, portale | L'espositore è quello del login e non c'è un parametro che scelga lo stand; la vista SQL filtra per espositore (M2 - T14); il portale non ha un selettore di stand (M7 - T10) |
| 13, 14 (e regola 3) | API | `GET /api/classifica` restituisce all'espositore solo `classe`, `posizione` e `su`; i conteggi solo a staff e amministratore |
| 16 | API | `GET /api/io`; la tabella utenti la scrive solo l'amministratore |
| 18, 20 (e regola 6) | Viste SQL e API | Nessuna vista e nessuna operazione espongono la fascia o la provincia di un singolo biglietto; gli adattatori non portano nel pulito l'email dei 14-17 |
| 19 (e regola 9) | Adattatori | M2 - T15 decide; finché non decide, gli adattatori non lo caricano |
| 21 | Pagina di scansione e API | Solo il codice del biglietto, nessun account; l'API controlla che il biglietto esista e sia entrato quel giorno |
| 2, 3, 4, 5 | Power Apps | I pulsanti per ruolo di M4 - T1 |

## 5. Le domande collegate

- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»
- **D7** (nell'elenco al docente del mockup: n. 7): «Minori: nel passaporto il codice del biglietto basta, senza registrazione, data di nascita né consenso dei genitori: tutela abbastanza i minori, o serve il parere del docente di Copyright?»

## Cosa ho fatto

- Ho riletto la task e confrontato la consegna del 3/11 con «Fatto quando»: la matrice aveva 7 righe su almeno 15, direzione e staff in una colonna, celle a parole, nessuna regola su concorrenti e minori, nessun «dove viene fatta rispettare», e C7 e D7 assenti.
- Ho riscritto il documento con le quattro parti richieste: ruoli e ingresso, matrice (21 tipi di dato, 6 ruoli), dieci regole su concorrenti e minori, dove si fa rispettare ciascuna.
- Ho preso le fonti dal repository: analisi §4.2, §5.5, §6 (n. 11-13) e §9.3; decisioni del 24/10 (§3 e punto 12); `operazioni-api.md`, `criteri-di-accettazione.md`, `regole-di-qualita.md`; le task M2 - T14, M6 - T1, M7 - T10; le intestazioni dei file del cliente per sapere quali campi sono dati personali. Il PDF della commessa non l'ho aperto (strumento mancante): i suoi due requisiti sono quelli citati nell'analisi §6.
- Non ho copiato nomi o email reali e non ho scritto codice o SQL.

## Come l'ho provato

- Il comando della task (`grep -nE '\|\s*\|'` sul file) non trova celle vuote.
- Ho confrontato la matrice con la colonna «Chi può chiamarla» di `operazioni-api.md` per tutte e 17 le chiamate: i ruoli coincidono, e nessuna riga di quel documento va cambiata. Per provare il confronto ho cambiato una cella in una copia: se ne accorge.
- Ho controllato che C7 e D7 siano identiche, parola per parola, a quelle della task.
- Ho contato nel testo: 21 righe di dati, 6 ruoli, 10 regole (5 sui concorrenti, 5 su minori e dati personali), nessuna email e nessun nome di strumento.

## Cosa ho deciso

- **Direzione e staff sono due ruoli**, come nell'analisi §5.5. La direzione non passa dall'API: legge solo `kpi` con l'utente di sola lettura.
- **Il visitatore ha celle solo dove il mockup lo mostra** (mappa, proprio biglietto, passaporto): nel sistema vero non ha account.
- **L'approvatore è un utente `amministratore`** finché C7 non risponde. Non ho creato il ruolo «approvatore».
- **Soglia dei minori a 18 anni** (ASSUNZIONE), e fascia vuota o «famiglia» trattate come minore, come in M1 - T4.
- **`email_referente` esce solo da `GET /api/contratti`**, per amministratore e commerciale.
- **Nessun ruolo vede le singole letture ai varchi** né i dati dei minori, nemmeno l'amministratore.

## Cosa resta aperto

- **C7**: chi approva oltre il 5% e se lo sconto vale su extra e sponsorizzazioni. Finché non risponde, l'approvatore è un utente `amministratore`.
- **D7**: la soglia dei minori (14 o 18 anni) e se il codice del biglietto basta nel passaporto.
- **C13**: classifica e passaporto (righe 13, 14, 21) esistono solo se il cliente approva.
- **D9**: la licenza per chi guarda i report Power BI (la direzione).
- **M7 - T1** decide come si autenticano staff ed espositori; la matrice non cambia.
- **M2 - T15** decide se i contatti 2025 si caricano (riga 19).
  **Aggiornato il 16/11:** deciso, i contatti si caricano senza e-mail (`docs/decisioni/2026-11-16-contatti-2025.md`).
- **M8 - T11** usa «approvatore» e «osservatore»: l'approvatore è un utente `amministratore`; l'osservatore è la direzione che guarda Power BI e non ha un utente (decisione del 4/11).
- **Listino e planimetria dall'app** (righe 1 e 2): oggi nessuna chiamata li scrive. Se servono, è una chiamata nuova e la decide Firas prima del congelamento del contratto (6/11).
