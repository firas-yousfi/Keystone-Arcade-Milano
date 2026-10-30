# ARCADE Milano · Decisioni e organizzazione del lavoro (lato BAD)

Aggiornato al 24 ottobre 2026. Documento di sintesi della sessione di progettazione del team BAD.

**Come leggere gli stati**

- `[DECISO]` scelta fatta esplicitamente dal team.
- `[ADOTTATO]` proposta dell'assistente AI accolta e da cui si è proseguito. Da riconfermare nel team.
- `[DA CONFERMARE]` proposta o ipotesi non ancora discussa con il team o con il cliente.
- `[DA DECIDERE]` scelta aperta: vantaggi e svantaggi sono scritti nel documento e va decisa insieme al BID.

---

## 1. Contesto e scadenze

Factory Studios (cliente fittizio) organizza ARCADE Milano: festival di videogioco e cultura pop, tre giorni, tre padiglioni, oltre 100 espositori, più di 50.000 presenze. La piattaforma deve coprire tre fasi: **prima** (vendita stand, dal preventivo al contratto), **durante** (affluenza e visite agli stand in tempo reale), **dopo** (riepilogo espositore, confronto edizioni, rinnovo).

**Persone.** BAD: Andrea Asselle, Andrea Comin, Baba Sy, Albert Buche Spinu. BID: Alessio, Vince, un terzo da definire. I ruoli sotto non sono ancora assegnati a nomi.

| Data | Evento | Cosa serve |
|---|---|---|
| Ven 30 ott | SAL 1 (cliente presente) | Analisi, processo, schema dati e contratto API. Schema e contratto vengono congelati |
| Ven 13 nov | SAL 2 | Demo con le edizioni 2024 e 2025 caricate e un contratto 2026 venduto |
| 16 nov – 4 dic | Autonomia | Stato scritto settimanale al cliente, a cura dei team leader |
| Ven 4 dic | Presentazione finale (cliente presente) | Demo dal vivo di prima, durante, dopo |

**Requisiti trasversali del brief:** i numeri tornano tra le viste, le anomalie dei dati sono trovate e gestite, gli espositori non vedono i concorrenti, i dati dei minori sono tutelati, RBAC e accessi separati, un unico repository Git con README che motiva le scelte. Gli assistenti AI sono ammessi senza limiti, purché ognuno sappia spiegare ogni riga consegnata.

---

## 2. Decisioni prese

| # | Decisione | Stato |
|---|---|---|
| 1 | Un solo database: PostgreSQL. Niente Dataverse | `[DECISO]` |
| 2 | Come Power Apps e Power Automate arrivano a PostgreSQL: strada A (via API del BID) o strada B (connettore PostgreSQL diretto). Vedi sezione 5 | `[DA DECIDERE]` |
| 3 | Power BI si collega direttamente a PostgreSQL | `[DECISO]` |
| 4 | Il lato BAD si divide in **4 persone** (BID resta a 3) | `[DECISO]` |
| 5 | La scansione allo stand **non** si fa in Power Apps (problemi di licenze): sarà una pagina web | `[DECISO]` |
| 6 | A fine di ogni macrotask il team scrive un file docs per aggiornare tutti | `[DECISO]` |
| 7 | Se si sceglie la strada A: **custom connector snello** (6 chiamate API a grana grossa). Con la strada B non serve | `[DA DECIDERE]` |
| 8 | Applicazioni: quante e per chi, vedi la tabella «Le applicazioni» qui sotto | `[DECISO]` |
| 9 | Architettura a strati con pulizia dei dati come parte del sistema (sezione 3) | `[ADOTTATO]` |
| 10 | Il portale espositori e il cruscotto staff li costruisce il BID 3, non il BAD | `[ADOTTATO]` |
| 11 | Il BAD contribuisce al portale con definizioni dei KPI e mockup, non con codice | `[ADOTTATO]` |
| 12 | Ruoli: una tabella utenti con i ruoli in PostgreSQL. La Power App mostra i pulsanti in base al ruolo. Con la strada A l'API rifiuta anche le azioni delicate (approvare uno sconto, firmare un contratto, registrare un acconto) | `[DECISO]` |
| 13 | Power BI legge le viste SQL per gli indicatori principali. Il ricalcolo con una misura DAX è un controllo facoltativo | `[DECISO]` |
| 14 | Un solo ambiente Developer comune ai quattro del BAD, con la soluzione ARCADE dentro (sezione 5) | `[ADOTTATO]` |
| 15 | La pagina di scansione allo stand: la costruisce il BAD (come nel brief) o il BID 3, con il BAD che definisce campi e regole? | `[DA DECIDERE]` |

**Scartato, con motivo**

- SharePoint e CSV come archivio dei dati commerciali: non reggono i volumi e le relazioni tra tabelle, e creano due copie dei dati. Non esiste un piano B fuori da Power Platform: si lavora su Power Platform.
- Un solo flusso Power Automate che fa da ponte: restituisce solo testo a Power Apps, debug più lungo, nessun vantaggio sulle ore.
- Tag NFC o beacon per le visite: costo di hardware.
- Portale espositori costruito anche dal BAD: due versioni degli stessi grafici, rischio che i numeri non tornino.

### Le applicazioni: quante e per chi `[DECISO]`

**Regola.** Dentro l'ufficio si usa Power Platform e le licenze premium si pagano solo per quelle persone. Tutto quello che toccano persone esterne (espositori, visitatori, personale agli stand) è web: gli utenti esterni non hanno un account del cliente e con oltre 50.000 visitatori le licenze non sarebbero sostenibili.

| Applicazione | Chi la usa | Tecnologia | Chi la costruisce | Licenza premium |
|---|---|---|---|---|
| Back-office commerciale (listino, planimetria, preventivi, contratti, acconti, prelazione) | Ufficio commerciale | Power Apps | BAD 1 | Sì, per gli utenti dell'ufficio |
| Flussi (approvazioni, scadenze, solleciti, rinnovo) | Nessuno li apre | Power Automate | BAD 4 | Sì, per chi possiede i flussi (account di servizio) |
| Report direzione (confronto edizioni, saturazione, ricavo/m², costo per contatto) | Direzione, direttamente in Power BI, senza web app | Power BI | BAD 3 | Da verificare per chi guarda i report |
| Pagina di scansione allo stand | Personale degli espositori | Pagina web | BAD | No |
| Cruscotto staff in fiera (presenze nei padiglioni, picchi, in tempo reale) | Staff in fiera | Web app Spring Boot | BID 3 | No |
| Portale espositori (visite allo stand, riepilogo, rinnovo) | Espositori, ognuno vede solo il suo stand | Stessa web app, ruoli diversi (da confermare con BID 3) | BID 3 | No |
| Pass visitatori (QR, affluenza, mappa, incentivi) | Visitatori | Pagina web da telefono | Da decidere, extra opzionale dopo il SAL 2 | No |

**Come ci siamo arrivati.** Il brief assegna al BAD back-office Power Apps, flussi, report Power BI per la direzione e app di scansione allo stand. Al BID assegna acquisizione dati, schema PostgreSQL, API Spring Boot, cruscotto operativo per lo staff e portale essenziale per gli espositori. L'idea iniziale del team aveva tre app e non includeva il cruscotto staff, che invece è richiesto dal brief ("affluenza nei padiglioni e visite agli stand in tempo reale"). L'app per i visitatori non è nel brief: è un'aggiunta utile alla raccolta dati e non deve passare davanti al minimo richiesto. La scansione allo stand non è in Power Apps perché ogni espositore dovrebbe avere una licenza.

---

## 3. Architettura

```mermaid
flowchart TD
  F1[Biglietteria] --> RAW
  F2[Tornelli] --> RAW
  F3[Commerciale] --> RAW
  F4[Scansioni stand] --> RAW
  subgraph ING["Ingestione e pulizia - BID 1"]
    RAW[Raw: copia fedele] --> REG[Regole di qualita in tabella]
    REG --> PUL[Pulito: formati uniformi]
    REG --> Q[Quarantena: riga e motivo]
    Q --> REV[Coda anomalie - Power Apps]
  end
  PUL --> MOD[Modello condiviso e viste KPI - BID 2]
  MOD --> API[API REST con ruoli - BID 3]
  MOD --> PBI[Power BI direzione - BAD 3]
  API --> A1[Back-office Power Apps - BAD 1, 2, 4]
  API --> A2[Portale espositori - BID 3]
  API --> A3[Cruscotto staff - BID 3]
  API --> A4[Pass visitatore - BAD 3 + BID 3]
  API --> AUT[Power Automate - BAD 4]
```

Il diagramma mostra la strada A (vedi sezione 5).

**Tre principi**

1. Ogni fonte ha un proprio adattatore: i formati strani restano confinati lì.
2. Ogni KPI ha una sola definizione, scritta in una vista SQL. Power BI e le web app leggono la stessa vista, così i numeri tornano. Il ricalcolo con una misura DAX in Power BI è un controllo facoltativo, solo per visitatori, ricavo/m² e costo per contatto.
3. I ruoli stanno in una tabella utenti in PostgreSQL. La Power App li usa per mostrare i pulsanti giusti. Con la strada A l'API controlla di nuovo il ruolo sulle azioni delicate. Con la strada B restano i pulsanti più i permessi nel database.

**Come si aggiunge una feature**

| Se aggiungi | Tocchi | Non tocchi |
|---|---|---|
| Una fonte (es. sensori di conteggio) | Adattatore, regole di qualità, una tabella di fatti | API e app esistenti |
| Un KPI (es. biglietti mai passati ai tornelli) | Una riga nel catalogo KPI e una vista | Tabelle e adattatori |
| Un'app (es. agenda della fiera) | Un nuovo consumatore dell'API, con il suo ruolo | Pulizia e modello |
| Un'automazione (es. grazie dopo l'evento) | Un flusso che usa il connector | Tutto il resto |

---

## 4. Organizzazione del lavoro

### 4.1 Ruoli BID (3 persone)

| Ruolo | Responsabilità |
|---|---|
| BID 1 · Data engineer | Adattatori di biglietteria, tornelli, stand; regole di qualità; quarantena e report qualità; caricamento in tempo reale di varchi e scanner |
| BID 2 · Database e KPI | Schema PostgreSQL con le edizioni 2024-26; catalogo KPI e viste (visitatori, picco, ricavo/m², costo per contatto); accesso per espositore e tutela dei minori; con la strada B, vincoli e trigger nel database al posto dei controlli dell'API |
| BID 3 · API e web | REST API Spring Boot con login e ruoli, specifica OpenAPI; cruscotto staff; portale espositori; API pubblica in HTTPS; per la Power Platform, solo con la strada A, le chiamate API dedicate (circa sei) |

### 4.2 Ruoli BAD (4 persone)

| Ruolo | Responsabilità |
|---|---|
| BAD 1 · Power Apps | Listino 2026 (stand e sponsorizzazioni) e planimetria con stato stand; preventivo, contratto, acconti; prelazione e rinnovo 2027; coda anomalie |
| BAD 2 · Integrazione | Ambiente Developer e soluzione Power Platform in Git; lista delle chiamate API e contratto con BID 3; custom connector (solo con la strada A); invio dei dati commerciali al modello |
| BAD 3 · Power BI | Report direzione (confronto 2024-25-26, saturazione, ricavo/m², costo per contatto); scheda KPI e controllo facoltativo con una misura DAX sui tre indicatori principali; controllo dati commerciali con BID 1; pace e previsione |
| BAD 4 · Power Automate | Approvazione preventivi e sconti; scadenze acconti e solleciti; campagna prelazione e rinnovo 2027; allerta soglia padiglione |

`[DA DECIDERE]` La pagina web di scansione è su **BAD 3** nelle stime e nella mappa pubblicata, già aggiornata. Il brief la assegna al BAD, ma il BAD lavora solo con Power Platform e una pagina web è lavoro da BID. Va concordata con il BID: se la costruisce il BID 3 dentro la sua web app, il BAD definisce i campi del modulo, la qualifica del contatto (caldo, tiepido, freddo) e le regole sui minori. Attenzione al carico del BID 3 (circa 30 ore su 70 del BID).

### 4.3 Punti d'incontro BID e BAD

| Tema | Chi fa cosa |
|---|---|
| Modello dati | Lo disegna BID 2, il BAD porta i dati commerciali |
| KPI | Una formula per indicatore, scritta come vista SQL |
| Contratto API | BID 3 lo scrive, BAD 2 lo usa. Congelato il 30 ott |
| Qualità dei dati | BID 1 trova le anomalie, BAD 3 le valida |
| Test e demo finale | Numeri uguali ovunque, prova con tutti e 7 |

### 4.4 Supporto del BAD a BID 2 (database e KPI)

- BAD 1 + BAD 2: bozza delle tabelle commerciali (espositore, stand, contratto, acconto, prelazione, sponsorizzazione), perché sono loro a conoscere il processo di vendita.
- BAD 3: scheda per ogni KPI (definizione, formula, grana, assunzioni) prima della vista SQL; poi, se c'è tempo, controllo con una misura DAX.
- BAD 3: profiling dei CSV in Power Query con lista dei problemi, come input per lo schema.
- BAD 4 + BAD 2: matrice ruolo × dato; nella scansione, niente email se il visitatore è minorenne o senza consenso.

---

## 5. Collegamento Power Platform ↔ PostgreSQL: strada A o strada B `[DA DECIDERE]`

Le strade sono alternative. Il custom connector e l'API vanno insieme (strada A); il connettore PostgreSQL pronto non ha bisogno né dell'uno né dell'altra (strada B). Le chiamate partono sempre dalla Power Platform verso l'API del BID, mai al contrario.

```
Strada A (via API)   Power App / flusso → custom connector → API del BID → PostgreSQL
Strada B (diretta)   Power App / flusso → connettore PostgreSQL già pronto → PostgreSQL
```

In entrambe i casi Power BI resta collegato direttamente a PostgreSQL, e la licenza è la stessa: entrambi i connettori sono premium.

| Aspetto | Strada A: via API | Strada B: connettore PostgreSQL diretto |
|---|---|---|
| Lavoro del BAD | Custom connector, circa mezza giornata importando il file OpenAPI, più la connessione | Solo la connessione |
| Lavoro del BID | L'API esiste già per le web app; in più le chiamate API per la Power Platform (circa 6, a grana grossa) | Nessuno per la Power Platform. Il BID 2 scrive vincoli e trigger se si vogliono controlli |
| Controlli sulle scritture | In un punto solo, nel codice dell'API, validi per tutte le app (stand già venduto, limite di sconto per ruolo, scrittura tutto o niente, registro delle modifiche) | Nel database (vincoli, trigger, permessi per tabella) oppure nella Power App, dove sono aggirabili e vanno ripetuti in ogni app e flusso |
| Esposizione del database | Dall'esterno si vede solo l'API | Il database deve essere raggiungibile dal cloud Microsoft (internet con protezioni o gateway), con utente e password per la Power Platform |
| Limiti tecnici | Nessuno noto oltre a quelli dell'API | Solo autenticazione base; 300 chiamate al minuto per connessione |
| Dopo l'import in un altro ambiente | La connessione va rifatta | La connessione va rifatta |
| Licenza per gli utenti | Premium | Premium |

**Raccomandazione dell'assistente AI (non ancora decisa dal team).** Strada A per tutto il lato Power Apps e Power Automate, soprattutto per due motivi: il database non è esposto e c'è un solo punto d'accesso. Non per il prezzo, che è uguale, e non per la privacy tra espositori, che riguarda il portale web. Il mix (lettura diretta, scrittura via API) è sconsigliato: due connettori, due connessioni e due modi di parlare coi dati. La strada B è accettabile se il database sta in un servizio cloud già protetto e serve consegnare più in fretta, a patto che i controlli stiano nel database.

**Chi decide e quando.** Andrea con BID 3 e BID 2, entro il SAL 1 (30 ottobre), perché la scelta cambia il contratto API da congelare.


**Idee operative per la strada A** `[DA CONFERMARE]`

- Poche chiamate API a grana grossa, costruiti sulle azioni di business e non su ogni tabella. Esempi discussi: lettura listino, stand con stato, creazione preventivo con le righe nel body, firma contratto, registrazione acconto, chi sono io (ruolo).
- I dati sono piccoli (135 espositori, 130 stand, 20 voci di listino, circa 200 contratti): all'avvio Power Apps carica le liste intere in una collection. Niente filtri lato server né paginazione.
- Una chiave condivisa più l'email dell'utente in un header. Il ruolo lo decide l'API. È meno sicuro delle chiavi personali: va scritto nel README come limite noto.
- La soluzione Power Platform si esporta in formato *unpacked* nel repo fin dalla prima settimana, non l'ultimo giorno.

**Licenze**

- Il **Power Apps Developer Plan** è gratuito e include connettori predefiniti, personalizzati e on-premises, con tre ambienti developer. Serve per sviluppo e test: in produzione gli utenti avrebbero bisogno di Power Apps Premium. Gli utenti vedono un banner dev/test e gli ambienti hanno limiti di infrastruttura (ad esempio la cancellazione dopo un periodo di inattività).
- Nel README scrivere in una frase onesta che in produzione servono licenze Premium per gli utenti del back-office.
- Il connettore PostgreSQL e il custom connector sono entrambi premium: la licenza serve con la strada A e con la B. Microsoft: serve una licenza Power Apps o Power Automate a sé per i connettori premium, on-premises e custom ([FAQ licenze](https://learn.microsoft.com/en-us/power-platform/admin/powerapps-flow-licensing-faq)).
- La licenza premium serve a chi usa la Power App (ufficio commerciale) e a chi possiede i flussi, meglio con un account di servizio del progetto. Espositori, visitatori e personale agli stand non toccano Power Platform: nessuna licenza.
- Un'app con soli connettori standard (SharePoint, Excel, Lists) gira con una licenza Microsoft 365 di base, ma non basta per PostgreSQL. I piani M365 inclusi vanno verificati nella guida alle licenze.
- Da verificare: come si contano i flussi (per utente o per flusso) e la licenza per chi guarda i report Power BI pubblicati.
- Il documento per il cliente deve dichiarare il costo delle licenze premium per lo staff commerciale.

**Domande e risposte sulle licenze**

- *Chi ha commissionato il progetto deve pagare a parte il connettore PostgreSQL?* No. La licenza Power Apps o Power Automate dell'utente include l'accesso ai connettori premium, quindi il costo è uno solo, la licenza. Le cifre dei piani non sono state verificate.
- *Per usare l'app serve per forza la licenza premium?* Sì, per ogni utente della Power App, con il connettore PostgreSQL e con il custom connector. Un'app con soli connettori standard no, ma la nostra non lo è.
- *Cosa si paga in più fuori da Microsoft?* Il database PostgreSQL e il posto dove gira l'API (hosting).
- Power BI Desktop è gratuito. Pubblicando sul servizio con un PostgreSQL locale serve il gateway.

**Ambiente Developer** `[DECISO]`: non esiste un'alternativa fuori da Power Platform, il lavoro si fa tutto lì.

**Aiuti gratuiti per risparmiare ore** `[DA CONFERMARE]`

- `springdoc` su Spring Boot genera in automatico il file OpenAPI (BID 3).
- L'assistente AI produce i file del connector (`apiDefinition.swagger.json`, `apiProperties.json`) e `paconn` li carica da riga di comando.
- Copilot in Power Automate crea un flusso da una descrizione, meglio in inglese. La licenza richiesta non è chiara: da verificare nel tenant.
- I 4 flussi hanno lo stesso scheletro (trigger, chiamata al connector, condizione, notifica): se ne costruisce uno bene e gli altri si ottengono con "Salva con nome".
- BID 3 pubblica presto un'API finta con dati di esempio, così BAD 2 testa il connector senza aspettare il codice vero.

**Ambiente comune e versionamento** `[ADOTTATO]`

- Un solo ambiente Developer, creato da una persona del BAD. Gli altri tre si aggiungono a mano come maker; una seconda persona è amministratore, così l'ambiente non resta bloccato. Solo chi viene aggiunto ci lavora ([Developer Plan](https://learn.microsoft.com/en-us/power-platform/developer/plan)).
- La soluzione ARCADE si crea dentro quell'ambiente e tutti lavorano sugli stessi oggetti. La fonte vera è l'ambiente; Git serve da storico e backup.
- Il file zip della soluzione su GitHub non si può unire: è un blocco binario, e due zip in conflitto si sovrascrivono. Si usa `pac solution unpack`, che produce una cartella di file di testo. Power Apps e flussi stanno in file diversi, quindi il merge di solito funziona; i file condivisi della soluzione possono dare conflitti e l'interno delle app canvas è difficile da unire a mano.
- Si lavora insieme nell'ambiente: uno sulla Power App, un altro sui flussi, senza problemi. Ogni export contiene l'intera soluzione com'è in quel momento, quindi anche il lavoro non finito dell'altro. La regola «uno alla volta» vale solo per il momento del commit, che dura due minuti.
- Sequenza dopo ogni lavoro finito: `git pull`; `pac solution export --name ARCADE --path ARCADE.zip --overwrite`; `pac solution unpack --zipfile ARCADE.zip --folder solution/ARCADE`; `git add solution`; `git commit -m "<cosa hai fatto>"`; `git push`. Lo zip resta sul computer (`.gitignore`) e nel repository va solo la cartella scompattata, che dà uno storico leggibile con `git log` e `git diff`. Le opzioni esatte vanno controllate con `pac solution export --help` e `pac solution unpack --help`.
- Prima di dire «ho finito», salvare e pubblicare quello che si è fatto nell'ambiente: l'export prende solo ciò che è salvato. Da verificare con una prova sulle app canvas.
- L'integrazione Git nativa di Power Platform supporta GitHub ma richiede Dataverse e ambienti gestiti ([FAQ](https://learn.microsoft.com/en-us/power-platform/alm/git-integration/faqs)), che a loro volta chiedono la licenza premium per far girare gli oggetti. Non la usiamo.
- Scadenza: dal 15 novembre non si possono più creare ambienti Developer non gestiti, e quelli esistenti vengono sospesi dal 15 dicembre ed eliminati dal 15 gennaio. La consegna del 4 dicembre arriva prima della sospensione.

---

## 6. Dati: cosa abbiamo trovato e come lo gestiamo

Anomalie rilevate nei file grezzi `[ADOTTATO]`.

| Fonte | Problema | Trattamento |
|---|---|---|
| Biglietteria | Tipi di biglietto con nomi diversi nel 2024 e nel 2025 | Correggi (tabella di mappatura) |
| Biglietteria | Fascia d'età vuota nel 4% dei casi; «famiglia» usata come fascia | Correggi |
| Biglietteria | Province scritte MILANO e Milano, 6% vuote; i contatti usano le sigle | Correggi |
| Biglietteria | Un biglietto Family vale 4 persone: nel 2025 sono 51.259 persone su 42.556 righe | Regola: visitatori = somma di `Persone` |
| Tornelli | Due formati diversi; il 2025 è in UTC, un'ora indietro | Correggi |
| Tornelli | 230 (2024) e 256 (2025) letture rifiutate | Regola: non sono ingressi |
| Tornelli | 35 letture per anno con un codice assente in biglietteria | Quarantena |
| Commerciale | Contratti 2024 senza id espositore né partita IVA (88 su 88) | Correggi: collegamento per ragione sociale normalizzata, da verificare a campione |
| Commerciale | 8 acconti non pagati e un saldo versato prima dell'acconto | Regola: alimentano i solleciti |
| Stand | 26 stand su 110 senza nessuna scansione | Regola: nessun dato non vuol dire zero contatti |
| Stand | Circa 70 ore mancanti, una scansione alle 8 prima dell'apertura, un valore da 912 contro una media di 15 | Quarantena |
| Contatti | 9 senza consenso e 14 minori di 14-17 anni con l'email | Regola: mai usati per il marketing |

**Verifica della previsione.** Le vendite dei biglietti seguono la stessa curva nel 2024 e nel 2025: a 30 giorni dall'apertura si è al 25-26% del totale, con ogni definizione provata (tutti i biglietti, solo a pagamento, ricavo, persone). Il metodo *pace* (vendite di oggi contro l'edizione precedente allo stesso giorno, totale finale scalato) funziona sui nostri dati. Circa il 23% dei biglietti si compra dal giorno di apertura in poi.

**Assunzioni da concordare con il cliente** `[DA CONFERMARE]`

- Visitatori = somma di `Persone`, esclusi gli ingressi rifiutati. Il dato 2025 (51.259) torna con le «oltre cinquantamila presenze» del brief.
- I biglietti gratuiti (under 8, accredito stampa) contano come visitatori ma non come ricavo.
- La definizione operativa di visitatori, picco, saturazione, ricavo/m² e costo per contatto va concordata col cliente e motivata nel README.
- Trappole già note: il multi-day non vale tre visitatori diversi; il 2025 va convertito dal fuso UTC.

---

## 7. Raccolta dati e incentivi

**Perché.** Oggi ci sono 1.707 contatti su circa 51.000 presenze (3%) e 26 stand su 110 senza dati. Senza dati non si dimostra a un espositore che la fiera ha funzionato, e senza dimostrazione non rinnova. Più di un biglietto 2025 su quattro usa già un codice sconto, quindi uno sconto funziona come leva.

**Come** `[ADOTTATO]` per l'impianto, `[DA CONFERMARE]` per i dettagli.

- Metodo consigliato: lo stand scansiona il QR del biglietto. La visita viene sempre contata, in modo anonimo. Il modulo contatto con email, consenso e interesse si apre solo se il biglietto non è di un minore.
- Il pass del visitatore è opzionale: la raccolta dati non dipende dal fatto che il visitatore lo apra.
- Alternative scartate: il visitatore scansiona il QR dello stand (qualità media), contatore manuale +1 (qualità bassa).

| Livello | Il visitatore dà | Riceve | La fiera ottiene |
|---|---|---|---|
| 0 · Entra | Niente di nuovo | L'ingresso di sempre | Presenze per ora e padiglione, anonime |
| 1 · Apre il pass | Il codice del biglietto, senza email | Affluenza live, mappa, passaporto con i timbri | Percorso tra gli stand, visite uniche per stand |
| 2 · Lascia l'email | Email, interessi, consenso marketing | Sconto sul biglietto 2027, estrazione premi sponsor, riepilogo personale | Contatti per la prevendita 2027 |
| 3 · Condivide con uno stand | Consenso valido solo per quello stand | Gadget, demo o concorso dello stand | Lead qualificato per l'espositore |

**Ordine di costruzione del pass** `[DA CONFERMARE]`

| # | Funzione | Ore | Nota |
|---|---|---|---|
| 1 | Pass con QR del biglietto | 4 | Base di tutto |
| 2 | Affluenza live per padiglione | 5 | Usa i tornelli già caricati |
| 3 | Mappa schematica degli stand | 5 | Costruita dai codici della planimetria (es. P1-B10) |
| 4 | Passaporto: 5 stand visitati danno sconto 2027 | 4 | Usa il codice sconto già presente in biglietteria |
| 5 | Estrazione con premi degli sponsor | 2 | Si vende come pacchetto sponsorizzazione nel listino |

Per il SAL 2 ci si ferma alle prime due (9 ore). Le altre solo se il resto è in anticipo.

**Minori.** Sotto i 14 anni serve il consenso del genitore; da 14 in su il minore può consentire da solo ai servizi online (art. 2-quinquies del Codice privacy). Sul marketing ai minori le linee europee invitano a evitare la profilazione. Regola nostra, più severa del minimo: sotto i 18 anni solo livelli 0 e 1, senza email agli stand. `[DA CONFERMARE]` con il docente di Copyright.

---

## 8. Stime e calendario

Le ore sono stime dell'assistente AI. Capacità del BAD stimata a circa 190 ore (4 persone × 8 ore a settimana × 6 settimane): l'ipotesi delle 8 ore va verificata.

| Scenario | Ore BAD |
|---|---|
| Idea originale con 3 app complete | circa 67 |
| Piano di integrazione, senza aiuti | 45 (58 con +30% di margine) |
| Stesso piano con gli aiuti gratuiti | 34 |
| Opzione 1, connector snello | 30 (fino a 33 se manca l'OpenAPI) |
| **Architettura finale, totale BAD** | **circa 53**: 30 integrazione e flussi, 12 Power BI, 4 coda anomalie, 7 scansione e pass base |
| Architettura finale, totale BID | circa 70: 24 BID 1, 16 BID 2, 30 BID 3 |

**Piano indicativo**

| Quando | Cosa |
|---|---|
| Lun 26 ott | BAD 2 manda a BID 3 la lista delle chiamate API; l'ambiente Developer c'è già, si importa un OpenAPI di prova. BID 3 conferma dove gira l'API e pubblica un'API finta |
| Mer 28 ott | Tutti i quattro del BAD aprono l'ambiente Developer da make.powerapps.com |
| Ven 30 ott | SAL 1: analisi, processo, schema dati, contratto API. Congelamento |
| 2-6 nov | Connector pronto verso il 4-5 nov. Poi partono flussi e schermate |
| Ven 13 nov | SAL 2: demo di una fetta verticale, dal preventivo al contratto 2026 firmato, con 2024 e 2025 caricati. Completamento pieno stimato verso il 16 nov |
| 16 nov – 4 dic | Autonomia, stato scritto settimanale, test completo con tutti e 7 |
| Ven 4 dic | Presentazione finale e demo |

---

## 9. Rischi e domande aperte

| # | Tema | Cosa fare | Chi | Entro |
|---|---|---|---|---|
| 1 | L'API deve essere raggiungibile da internet in HTTPS: il connector gira nel cloud Microsoft e i telefoni dei visitatori devono raggiungerla | Decidere dove si ospita (hosting o tunnel) | BID 3 | Lun 26 ott |
| 2 | Ambienti Developer: dal 15 novembre non se ne creano di nuovi, dal 15 dicembre quelli esistenti sono sospesi | Esportare la soluzione su GitHub con regolarità. La consegna del 4 dicembre arriva prima della sospensione | BAD 2 | Sempre |
| 3 | File OpenAPI non disponibile da BID 3 | Aggiungere `springdoc`. Senza, +3-4 ore a BAD 2 | BID 3 | Prima del 30 ott |
| 4 | Data di apertura 2026: i dati sono di dicembre, il brief dice fine novembre | Chiedere al cliente. Serve per il giorno zero del confronto | Team leader | Prossimo incontro |
| 5 | Esiste già un QR sul biglietto che gli stand possano scansionare? | Chiedere al cliente | Team leader | Prossimo incontro |
| 6 | Gestione dell'email dei 14-17enni | Chiedere al cliente e al docente di Copyright | Team leader | Prima del SAL 1 |
| 7 | Definizione dei KPI e assunzioni sui dati | Proporre e farsi confermare | BAD 3 + BID 2 | SAL 1 |
| 8 | Due team leader per lo stato settimanale al cliente | Nominarli | Team | Questa settimana |
| 9 | Licenza di Copilot in Power Automate | Verificare nel tenant | BAD 4 | Quando serve |
| 10 | Chi costruisce la pagina di scansione allo stand | Concordarlo con il BID. Nel brief è del BAD; il BAD non può farla in Power Apps per le licenze | Team leader | SAL 1 |
| 11 | Strada A o strada B per il collegamento Power Platform ↔ PostgreSQL | Decidere con BID 3 e BID 2 usando la tabella della sezione 5 | Andrea + BID 3 + BID 2 | SAL 1 (30 ott) |
| 12 | Costo delle licenze premium per lo staff commerciale | Dichiararlo al cliente; verificare i piani e i report Power BI | Team leader | Prima del SAL 1 |

---

## 10. Regole di lavoro del team

- A fine di ogni macrotask si scrive un file docs per aggiornare il team `[DECISO]`.
- Ogni settimana uno stato scritto al cliente: i riferimenti e-mail si chiedono al cliente o al tutor.
- Un solo repository Git con piattaforma, caricamenti, interfacce web, soluzione Power Platform, schema dati, specifica API e README che motiva le scelte.
- Si può usare l'AI senza limiti, ma ognuno deve saper spiegare ogni riga consegnata.
- Prima di dichiarare un numero giusto: stesso valore in tutte le viste, con la vista SQL come definizione unica e, per i tre indicatori principali, il controllo con la misura DAX.

---

## 11. Fonti consultate nella sessione

- [Power Apps Developer Plan](https://learn.microsoft.com/sl-si/power-platform/developer/plan) e [prezzi Power Apps](https://powerapps.microsoft.com/en-za/pricing)
- [FAQ licenze Power Platform](https://learn.microsoft.com/en-us/power-platform/admin/powerapps-flow-licensing-faq): serve una licenza a sé per i connettori premium, on-premises e custom
- [Connettore PostgreSQL per Power Platform](https://learn.microsoft.com/en-us/connectors/postgresql/): premium, autenticazione solo base, limite di 300 chiamate al minuto per connessione
- [paconn CLI](https://learn.microsoft.com/en-us/connectors/custom-connectors/paconn-cli) e [Copilot in Power Automate](https://learn.microsoft.com/en-au/power-automate/get-started-with-copilot)
- [Consenso digitale del minore, Agenda Digitale](https://www.agendadigitale.eu/sicurezza/il-consenso-digitale-del-minore-dopo-il-decreto-gdpr-101-2018/)
- [Pace delle vendite e previsione, Ticket Fairy](https://www.ticketfairy.com/guides/see-your-ticket-sales-pace-and-sell-out-forecast) e [lead retrieval per le fiere](https://www.momencio.com/why-you-need-a-lead-retrieval-app-for-trade-shows/)
