# ARCADE Milano · Analisi definitiva

Aggiornato al 28 ottobre 2026. Autore: Firas Yousfi.

Sostituisce l'analisi preliminare del 25 ottobre. Raccoglie in un solo documento il
materiale del cliente, il documento delle decisioni del 24/10, gli appunti della riunione
del 28/10, la risposta del docente sulla strada A/B e le risposte del team lead. È la base
del mockup per il SAL 1 di venerdì 30 ottobre, a cui sono presenti il cliente e il docente.

**Marcatori**

- **CONFERMATO**: deciso dal team o richiesto dal cliente.
- **PROPOSTA AL CLIENTE**: idea del team da presentare e motivare. Non si costruisce finché
  il cliente non la approva.
- **IN ATTESA**: serve una risposta del cliente, del docente o del team.
- **ASSUNZIONE**: ipotesi di lavoro dichiarata, da far confermare.
- **Dedotto**: ricavato da noi leggendo i file, può essere sbagliato.
- Priorità: **P0** bloccante · **P1** alta · **P2** media · **P3** bassa.

**Fonti, con il nome corto usato qui**

| Nome corto | File | Che cos'è |
|---|---|---|
| Brief | `docs/cliente/2026-10-16-brief-cliente.pdf` | Presentazione del cliente al kickoff del 16/10/2026, 9 pagine |
| Commessa | `docs/cliente/2026-07-15-commessa-its.pdf` | Descrizione della commessa dell'ITS, Rev. 09 del 15/07/2026, 4 pagine |
| Decisioni | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` | Documento di decisioni del 24/10/2026 |
| Riunione | Appunti «Analisi preliminare del progetto» e «domanda e risposta» | Riunione del team del 28/10/2026 e scambio di email con il docente |
| Dati | `dati/originali/` | `ARCADE_Commerciale.xlsx` (6 fogli) e 6 file CSV |

---

## 1. Sintesi

**Il progetto è impostato nel modo giusto rispetto alla commessa. Per il SAL 1 restano tre cose da chiudere.**

**Cosa è deciso**

- Un solo database PostgreSQL, Power BI collegato direttamente alle viste SQL.
- La Power Platform (back-office, flussi, report) è del BAD. API, schema, caricamento,
  cruscotto staff, portale espositori e pagina di scansione sono del BID.
- Il docente propende per la **strada A** (Power Apps → custom connector → API Spring Boot →
  PostgreSQL): la conferma arriva venerdì.
- Il «brief completo» con requisiti tecnici ed endpoint non esiste: endpoint e criteri di
  accettazione li definiamo noi e li dichiariamo al SAL 1.
- Nel back-office l'approvazione dei preventivi non è il cuore della richiesta (parere del
  docente): si semplifica.
- Allo stand si registrano solo **visite anonime**. L'espositore ricava i passaggi dalle
  scansioni del suo QR. Un «contatto» è una visita.

**Cosa si propone al cliente** (da motivare e far approvare, §4.2)

QR per stand con punti fedeltà, premi e sorteggio finale, classifica live dei primi tre
stand con sconto, modello di prezzo con sconti per rinnovo e per più stand, percentuale
sugli stand che vanno meglio, app visitatore unica. L'app visitatore, per ora, si mostra
solo nel mockup.

**Cosa resta da chiudere per venerdì (P0)**

1. **Conferma della strada A** con il docente, più dove si ospita l'API in HTTPS e come si
   converte la specifica da OpenAPI 3.x a 2.0 (§5.3).
2. **Definizione di «visitatore» e «presenza»**, che proponiamo noi (§7). I numeri del
   cliente (54.600 presenze nel 2025, 45.700 nel 2024) si riproducono solo con una
   definizione precisa.
3. **«Presenza in tempo reale»**: i varchi registrano solo ingressi, mai uscite. Con questi
   dati si stima quante persone ci sono dentro con una permanenza media ipotizzata. La
   demo del 4/12 precede l'edizione (18–20/12): serve un simulatore.

---

## 2. Il team e i ruoli

**Squadra**

| Team | Persona | Incarico |
|---|---|---|
| BID | **Firas Yousfi** | Team lead |
| BID | Vincenzo Angellotti | |
| BID | Alessio Bonina | |
| BAD | **Andrea Asselle** | Vice team lead, Power Apps |
| BAD | Albert Spinu Buche | |
| BAD | Andrea Comin | |
| BAD | Babacar Sy | |

Il team si chiama **Keystone** (la chiave di volta: il modello dati è il punto d'incontro
tra BID e BAD). Il logo è in `mockup/LOGO/` (blu e verde acqua: la pietra verde nella K è la chiave di volta). Accanto
all'originale ci sono due ritagli senza i margini trasparenti: `keystone-logo-ritagliato.png`
(logo intero) e `keystone-k.png` (solo la K, usata come icona e nella testata del mockup).

**Ruoli** (dal documento delle decisioni, §4). L'abbinamento delle persone è una
**PROPOSTA** del team lead, da confermare, perché non abbiamo informazioni sulle
competenze di ognuno. Sono confermati i due incarichi di lead e vice e il ruolo di Andrea
Asselle. Il mockup mostra lo stesso abbinamento.

| Ruolo | Responsabilità | Persona |
|---|---|---|
| BID 1 · Data engineer | Adattatori di biglietteria, tornelli e stand; regole di qualità; quarantena; caricamento e simulatore | Vincenzo Angellotti (proposta) |
| BID 2 · Database e KPI | Schema PostgreSQL con le edizioni 2024-26; viste dei KPI; accesso per espositore; tutela dei minori | Alessio Bonina (proposta) |
| BID 3 · API e web | API Spring Boot e specifica OpenAPI; cruscotto staff; portale espositori; pagina di scansione | Firas Yousfi (proposta, team lead) |
| BAD 1 · Power Apps | Listino, planimetria, preventivo, contratto, acconti, prelazione, rinnovo, coda anomalie | **Andrea Asselle** (confermato, vice team lead) |
| BAD 2 · Integrazione | Ambiente Developer; soluzione in Git; custom connector e conversione OpenAPI; invio dati commerciali | Andrea Comin (proposta) |
| BAD 3 · Power BI | Report per la direzione; schede dei KPI; controllo dei numeri | Albert Spinu Buche (proposta) |
| BAD 4 · Power Automate | Approvazione sconti (semplificata), scadenze e solleciti, campagna di rinnovo, allerta soglia | Babacar Sy (proposta) |

**Attenzione al carico del BID 3**: API, cruscotto, portale e pagina di scansione ricadono
su una persona, che è anche team lead. Il BID 1 può affiancarlo sul simulatore e sulla
pagina di scansione, una volta pronto il caricamento. Le stime orarie vanno rifatte con i
nomi (I5).

**Correzione.** Negli appunti della riunione (§4.4) i flussi Power Automate erano assegnati
a persone del BID. Il team lead ha chiarito che **i flussi sono del BAD**, come scrive la
Commessa (p.3).

**Stato scritto settimanale al cliente** dal 16/11: Firas Yousfi e Andrea Asselle
(ASSUNZIONE, in base a lead e vice). Modello a quattro righe: cosa abbiamo fatto, cosa
faremo la settimana dopo, cosa ci blocca, cosa chiediamo al cliente.

---

## 3. Cosa chiede il cliente

| # | Requisito | Fonte |
|---|---|---|
| R1 | Una piattaforma che faccia due cose: **vendere** (preventivo → contratto → incasso → rinnovo) e **capire i numeri** (biglietti, ingressi, visite agli stand) | Brief p.6 |
| R2 | Tre fasi: **prima** (vendita di uno stand), **durante** (affluenza nei padiglioni e visite agli stand «in tempo reale»), **dopo** (riepilogo all'espositore, confronto tra edizioni, rinnovo) | Commessa p.2 |
| R3 | Quattro utenti: ufficio commerciale; direzione (report, confronto edizioni); staff (affluenza «in diretta su uno schermo»); espositori («visite al proprio stand su una pagina semplice») | Brief p.7 |
| R4 | KPI della direzione: visitatori e picco nei padiglioni; saturazione e ricavo/m²; costo per contatto. **Definizioni non fornite**: vanno concordate e motivate | Commessa p.2 |
| R5 | Requisiti trasversali: i numeri tornano tra le viste; anomalie trovate e gestite; gli espositori non vedono i concorrenti; i dati dei minori sono tutelati | Commessa p.2, p.4 |
| R6 | BAD: back-office Power Apps (listino, planimetria, contratti, acconti, prelazione), flussi Power Automate, report Power BI, app di scansione allo stand, dati commerciali al modello condiviso | Commessa p.3 |
| R7 | BID: acquisizione di biglietteria, tornelli e scanner, schema PostgreSQL, API REST Java/Spring Boot, cruscotto staff, portale essenziale per gli espositori | Commessa p.3 |
| R8 | Tecnologie: BAD = Power Platform e Git; BID = PostgreSQL, Java/Spring Boot, interfacce web e Git | Commessa p.3 |
| R9 | Consegna: un solo repository con piattaforma, caricamenti, web, soluzione Power Platform, schema, specifica API e README, più demo dal vivo sulle tre fasi | Commessa p.3 |
| R10 | Calendario: SAL 1 il 30/10 (schema e contratto API congelati); SAL 2 il 13/11 (due edizioni caricate e un contratto 2026 venduto); stato scritto settimanale dal 16/11; finale il 4/12 | Commessa p.2 |
| R11 | Un prodotto che il cliente possa usare, collaborazione tra i team, AI ammessa se ognuno spiega ogni riga | Commessa p.1, p.4 |
| R12 | Dati «così come sono», con errori veri. I nomi sono inventati ma da trattare come dati personali | Brief p.9 |

**Regole commerciali nel `Listino_2026`**: area per padiglione (P1 190 €/m², P2 170 €/m²,
P3 125 €/m²); maggiorazioni sul solo costo dell'area (angolo 10%, penisola 15%, isola 25%);
extra (allaccio elettrico 3 e 6 kW, fibra, arredo al m², pass, parcheggio); sponsorizzazioni
con disponibilità; acconto 30% «alla firma»; saldo 30 giorni prima dell'apertura;
prelazione «fino al 31 marzo 2026» sullo stesso stand.

**Le sei domande del cliente e dove si risponde** (Brief p.8)

| Domanda | Dove si risponde | Cosa mostrano i dati |
|---|---|---|
| Quali padiglioni rendono di più? | Contratti, planimetria, varchi | Ricavo 2025: P1 604.130 €, P2 117.741 €, P3 99.860 €. Ricavo/m² senza sponsor: 213, 201, 200 € |
| In quali giorni il pubblico compra i biglietti? | Biglietteria | Il 62% si compra a dicembre. Il 25–26% è venduto a fine giornata T-30. Il 23–24% dal giorno di apertura |
| Quanti biglietti venduti diventano ingressi? | Biglietteria + tornelli | **96,44% in entrambi gli anni** |
| Quali espositori tornano e quali perdiamo? | Contratti | Nel 2025 sono tornati 70 su 88 (79,5%). I 18 persi valevano 131.210 € nel 2024. I nuovi sono 40 (195.684 €) |
| A che ora i padiglioni sono più pieni? | Varchi | Ingressi per ora e padiglione. Presenze solo con una stima (§7) |
| Come va il 2025 rispetto al 2024? | Tutte le fonti tranne visite e contatti | Biglietti +19,1%, presenze giornaliere +19,5%, imponibile +16,3%, contratti +25% |

---

## 4. Le scelte del team

### 4.1 Scelte confermate e tolte

| # | Scelta | Stato |
|---|---|---|
| 1 | Un solo database PostgreSQL, niente Dataverse | CONFERMATO |
| 2 | Power BI collegato direttamente a PostgreSQL, che legge le viste SQL. Il controllo con una misura DAX è facoltativo | CONFERMATO |
| 3 | Collegamento Power Platform → database: **strada A** (custom connector → API Spring Boot) | ORIENTAMENTO del docente (email), conferma al SAL 1 |
| 4 | Back-office Power Apps, flussi Power Automate e report Power BI sono del BAD | CONFERMATO |
| 5 | Schema, caricamento, API, cruscotto staff, portale espositori sono del BID | CONFERMATO |
| 6 | La pagina di scansione la costruisce il BID | CONFERMATO dal team. La Commessa (p.3) la assegna al BAD: lo scarto va dichiarato al docente |
| 7 | La scansione non si fa in Power Apps (licenze) | CONFERMATO |
| 8 | Architettura a strati: dati grezzi → regole di qualità → pulito o quarantena | ADOTTATO, da riconfermare |
| 9 | Ruoli: tabella utenti in PostgreSQL. Nel back-office amministratori e utenti. «Chi ha chiuso una vendita» è un campo nella tabella. Per il web: staff, espositore | CONFERMATO (riunione e email) |
| 10 | Il «brief completo» non esiste: endpoint e criteri li definiamo noi | CONFERMATO, da dichiarare al SAL 1 |
| 11 | L'approvazione dei preventivi non è il core: si semplifica | CONFERMATO (docente) |
| 12 | Allo stand solo **visite anonime**, nessun modulo con email | CONFERMATO |
| 13 | Un «contatto» è una visita allo stand (scansione del QR) | CONFERMATO |
| 14 | L'app visitatore si mostra solo nel mockup | CONFERMATO |
| 15 | Punti fedeltà, premi, classifica e sconti sono **proposte al cliente** | CONFERMATO come proposte |
| 16 | Un file docs a fine di ogni macrotask | CONFERMATO |
| 17 | Un solo ambiente Developer comune, con la soluzione ARCADE dentro | ADOTTATO |

**Tolto o corretto rispetto ai documenti precedenti**

- Il modulo contatti con email, consenso e interesse allo stand (livelli 2 e 3 del pass):
  rimosso.
- Power Automate al BID: corretto, i flussi restano al BAD.
- «Abbonamento da 3 giorni = ore × 3»: sostituito dai giorni in cui il biglietto è davvero
  entrato (vedi §7).
- Il flusso dell'HTML «il personale dello stand scansiona il biglietto»: superato.

### 4.2 Le proposte al cliente, con le motivazioni

Ogni proposta ha: cosa si propone, perché (dati), cosa serve e cosa chiediamo. Sono
**PROPOSTE AL CLIENTE**: non si costruiscono finché il cliente non risponde.

**P1 · QR per stand e punti fedeltà**

- *Cosa.* Ogni stand espone un QR. Il visitatore lo scansiona con l'app e guadagna punti. Il
  biglietto si scansiona solo all'ingresso. L'espositore ricava i passaggi dal numero di
  scansioni del suo QR. Le visite sono anonime per l'espositore.
- *Perché.* Nel 2025 il 24% degli stand venduti (26 su 110) non ha alcun dato. Le visite
  sono conteggi orari aggregati, senza visitatori unici. Il Brief (p.5) dice che gli
  espositori chiedono quanta gente è passata dal loro stand e che senza quel numero è più
  difficile convincerli a rinnovare. Una scansione fatta dal visitatore non dipende dalla
  diligenza del personale dello stand, e per l'espositore costa solo esporre un QR.
- *Cosa serve e rischi.* Le scansioni contano solo i visitatori che usano l'app: va misurato
  il **tasso di adozione** (utenti dell'app / persone entrate) per non sottostimare gli stand.
  Un QR fisso si può fotografare e scansionare da casa: codice che cambia ogni giorno e ora
  del **server**, non quella del telefono. Proposta anti-abuso: un punto per stand e per
  giorno. Per l'organizzatore la visita è un dato legato a un account (pseudonimo): serve
  l'informativa sulla privacy.
- *Cosa chiediamo.* Siete d'accordo a tracciare le visite per account? Quanti punti e quali
  soglie per i premi?

**P2 · Premi, gadget e sorteggio finale**

- *Cosa.* Soglia di punti per un premio o gadget (anche dei singoli stand) ed estrazione
  finale tra i partecipanti.
- *Perché.* Aumenta le scansioni e quindi la qualità del dato. Le sponsorizzazioni sono già
  a listino (6 pacchetti): «premi degli sponsor» può diventare un pacchetto nuovo.
- *Cosa serve e rischi.* Un concorso a premi in Italia ha regole proprie: **da verificare**
  prima di proporlo (non l'abbiamo verificato). Per i minori: premi senza dati personali.
- *Cosa chiediamo.* Budget dei premi, chi li fornisce, chi gestisce l'estrazione.

**P3 · Classifica live dei primi tre stand, con sconto sul padiglione dell'edizione successiva**

- *Cosa.* Classifica in tempo reale, visibile allo staff e, se il cliente vuole, agli
  espositori e ai visitatori. I primi tre brand ricevono uno sconto sul costo del
  padiglione.
- *Perché.* Spinge gli stand a farsi scansionare e aiuta lo staff a distribuire i visitatori:
  il P1 prende il 69,8% degli ingressi.
- *Cosa serve e rischi.* Una classifica sui conteggi grezzi premia sempre i più grandi: nel
  2025 i primi 10 stand per scansioni sono tutti in P1 e grandi in media 90 m² (contro 31
  m² per gli 84 stand con dati). La correlazione tra scansioni e m² è 0,93. Per questo
  proponiamo **classifiche per classe di dimensione**:

  | Classe | Stand con dati | Primi tre per scansioni 2025 (senza il valore 912) |
  |---|---|---|
  | L, da 64 m² | 13, tutti in P1 | P1-A09 (2.141), P1-A08 (1.532), P1-A07 (1.496) |
  | M, 16–48 m² | 38 (21 in P1, 13 in P2, 4 in P3) | P1-A12 (1.005), P1-A03 (947), P1-A14 (890) |
  | S, fino a 12 m² | 33 (30 in P3, 3 in P2) | P2-C07 (250), P3-B14 (221), P2-C04 (212) |

  Il requisito «gli espositori non vedono i dati dei concorrenti» (Commessa p.2) va
  rispettato: agli espositori mostriamo **solo la posizione in classifica**, mai i
  conteggi degli altri. Il contratto deve prevedere la pubblicazione del nome dei primi tre.
- *Cosa chiediamo.* Chi vede la classifica e che cosa? Come si misura la «performance»?
  Quanto vale lo sconto?

**P4 · Modello di prezzo e sconti**

- *Cosa.* Prezzo base al m², supplemento di posizione, sconto per rinnovo progressivo
  (con gli anni di partecipazione), sconto per più stand, acconto del 30%.
- *Perché.* Le prime tre voci e l'acconto sono già nel listino. Oggi gli sconti non hanno una
  regola: ci sono nel 46% dei contratti 2024-25 (5, 10, 15 o 20%), pesano il 4,8% del
  listino (76.693 €) e il 20% è sceso da 10 contratti nel 2024 a 3 nel 2025. Il rinnovo vale:
  18 espositori persi nel 2025 valevano 131.210 € nel 2024. Lo sconto per più stand serve a
  riempire il P2: 1.328 m² invenduti nel 2025, circa 225.760 € a 170 €/m² di listino
  (prima degli sconti). Oggi nessun espositore ha più di uno stand.
- *Esempio da discutere* (numeri nostri, non del cliente): rinnovo 5% al primo anno, 7,5% al
  secondo, 10% dal terzo consecutivo; più stand 5% sul secondo e 10% dal terzo (solo
  sull'area); tetto cumulato 20%, il massimo osservato.
- *Cosa serve e rischi.* Con due sole edizioni nei dati lo sconto progressivo non è
  osservabile: 31 rinnovi su 70 hanno il 5% e 27 nessuno sconto. Il modello deve includere
  anche **extra e sponsorizzazioni**, che valgono il 31% del ricavo. Dove si applicano gli
  sconti (anche su extra e sponsor, come nei dati?) va chiesto.
- *Cosa chiediamo.* La regola vera degli sconti, chi approva, se lo sconto vale su tutto.

**P5 · Percentuale sugli stand che vanno meglio**

- *Cosa.* L'organizzatore riceve una percentuale (o una maggiorazione) sugli stand con le
  migliori performance, collegata anche alla media delle persone presenti.
- *Perché.* Allinea il compenso al valore che la fiera dà all'espositore.
- *Cosa serve e rischi.* Servono le **vendite degli espositori**, che non sono in nessun
  file: il dato dovrebbe venire dagli espositori stessi. Implica un cambio dei contratti e
  il rischio di rifiuto. Suggeriamo una prova con un indicatore sostitutivo (le visite) nel
  2027, non per il 2026.
- *Cosa chiediamo.* Il cliente è disposto a cambiare i contratti? Come si misurano le vendite?

**P6 · App visitatore unica**

- *Cosa.* Un solo ambiente web per iscrizione e dati personali, biglietto, mappa della
  fiera, scansione dei QR degli stand e punti.
- *Perché.* Mette in un posto la raccolta dei dati e gli incentivi.
- *Cosa serve e rischi.* È **web** (non Power Apps): con circa 50.000 visitatori le
  licenze premium non sono sostenibili. La mappa si può fare solo schematica, dai codici
  della planimetria (P1-B10): la planimetria non ha coordinate. L'età si ricava dalla data
  di nascita, che è autodichiarata e non verifica il consenso dei genitori sotto i 14
  anni. Per i minori: account senza dati personali ulteriori. È fuori dal minimo richiesto:
  **solo nel mockup**.
- *Cosa chiediamo.* Esiste una pianta grafica degli stand? Chi è il titolare del
  trattamento dei dati?

### 4.3 Il minimo che costruiamo comunque

La Commessa chiede «visite agli stand in tempo reale». Qualunque sia la risposta del
cliente, serve un modo per registrare una visita a uno stand: la **pagina di scansione**
del BID. Il backend è lo stesso nelle due varianti (`POST /api/visite`). Cambia solo chi
scansiona:

| Variante | Chi scansiona | Quando |
|---|---|---|
| Visitatore (proposta P1) | Il visitatore scansiona il QR dello stand con la fotocamera | Se il cliente approva P1 |
| Personale dello stand | Il personale scansiona il QR del biglietto del visitatore | Se il cliente non approva P1 |

La scelta della variante è **IN ATTESA** (§11.3, I2).

---

## 5. Tecnologie e architettura

### 5.1 Stack

| Livello | Tecnologia | Chi | Note verificate |
|---|---|---|---|
| Database | PostgreSQL: dati grezzi, puliti, quarantena | BID | |
| API | Java / Spring Boot, REST | BID | springdoc genera OpenAPI 3.1 per impostazione predefinita |
| Back-office | Power Apps | BAD | Connettori premium |
| Flussi | Power Automate | BAD | Nell'ambiente Developer: 750 esecuzioni di flusso al mese |
| Report | Power BI, collegato a PostgreSQL | BAD | Desktop gratuito |
| Collegamento | Custom connector verso l'API | BAD 2 + BID 3 | Solo OpenAPI 2.0, file sotto 1 MB |
| Web | Cruscotto staff, portale espositori, pagina di scansione | BID | Web: nessuna licenza per gli esterni |
| Versionamento | Git, repository unico | Tutti | Soluzione Power Platform con `pac solution unpack` (da verificare) |

### 5.2 Flusso dei dati

```mermaid
flowchart TD
  subgraph Fiera["Lato fiera (BID)"]
    T["Tornelli e simulatore"] --> API
    QR["QR dello stand scansionato dal visitatore (proposta)"] --> API
  end
  API["API Spring Boot, unico ingresso ai dati"] --> DB[("PostgreSQL: grezzo, pulito, quarantena")]
  DB --> V["Viste dei KPI"]
  V --> BI["Power BI per la direzione"]
  V --> W["Cruscotto staff e portale espositori"]
  PA["Power Apps e Power Automate"] --> CC["Custom connector"]
  CC --> API
```

### 5.3 Strada A in dettaglio

Il docente ha scritto di proseguire sulla A e che ne parlerete venerdì. Verificato sulla
documentazione:

- Il custom connector accetta **solo OpenAPI 2.0** e il file deve pesare meno di 1 MB. Il
  formato 3.0 non è supportato ([Microsoft Learn](https://learn.microsoft.com/en-us/connectors/custom-connectors/define-openapi-definition)).
- springdoc genera 3.1 per impostazione predefinita (si può scegliere 3.0, non 2.0:
  [springdoc](https://github.com/springdoc/springdoc-openapi)). Serve quindi **convertire** la
  specifica o **scriverla a mano** per le operazioni del connector. La stima «mezza giornata
  importando il file» del documento delle decisioni non vale più (IN ATTESA: chi lo fa, I4).
- Il connettore PostgreSQL che si evita con la A usa un solo utente e password per tutti,
  scrive una tabella alla volta (nessuna transazione su più tabelle) e richiede la chiave
  primaria esplicita su `Insert row`. Per un database in cloud senza gateway non c'è una
  conferma nella documentazione di Power Apps: con la A non conta.
- Con la A il preventivo intero (testata e righe) arriva in **una chiamata** e l'API lo salva
  in un'unica transazione.

**Operazioni dell'API**

| Gruppo | Operazione | Chi la usa |
|---|---|---|
| Commerciale | Leggere il listino | Power Apps |
| Commerciale | Stand con stato | Power Apps |
| Commerciale | Creare un preventivo con le righe (una transazione) | Power Apps |
| Commerciale | Firmare un contratto | Power Apps |
| Commerciale | Registrare un acconto o un saldo | Power Apps, flussi |
| Commerciale | Chi sono io (ruolo) | Power Apps |
| Fiera | `POST /api/ingressi` (anche a blocchi) | Varchi e simulatore |
| Fiera | `GET /api/presenze?giorno=` | Cruscotto staff, flusso di allerta |
| Fiera | `POST /api/visite` | Pagina di scansione |
| Fiera | `GET /api/espositori/me/visite` | Portale espositori |
| Fiera | `GET /api/classifica` (solo se P3 approvata) | Cruscotto staff, portale |
| Qualità | `GET /api/anomalie`, `PATCH /api/anomalie/{id}` | Coda anomalie in Power Apps |

Sono circa 12 operazioni. Quelle da esporre nel connector sono solo le usate dalla Power
Platform: le 6 commerciali, le 2 delle anomalie e `GET /api/presenze` per l'allerta: **9**.

### 5.4 Ambiente, licenze e hosting

- **Ambiente Developer**, verificato ([Microsoft Learn](https://learn.microsoft.com/en-us/power-platform/developer/plan)):
  dal 15/11/2026 non si creano più ambienti non gestiti; dal 15/12/2026 sono sospesi; dal
  15/01/2027 eliminati. È per sviluppo e test, non per la produzione; gli utenti non
  vengono aggiunti in automatico; gli ambienti inattivi da 30 giorni si disabilitano.
  La consegna del 4/12 precede la sospensione, l'edizione (18–20/12) la segue.
  Dove vive la soluzione dopo il 15/12 è **IN ATTESA** (D4).
- **Licenze.** Il connettore PostgreSQL e il custom connector sono premium: serve la
  licenza Power Apps o Power Automate per chi usa il back-office e per chi possiede i
  flussi. Per i report Power BI condivisi con ospiti esterni, [serve Pro o PPU oppure una
  licenza gratuita con contenuto in una capacità Fabric F64 o superiore](https://learn.microsoft.com/en-us/fabric/enterprise/powerbi/service-admin-power-bi-licensing).
  Per gli utenti interni la regola è analoga secondo fonti non ufficiali. Le cifre dei piani
  non sono verificate.
- **Hosting dell'API**: deve essere raggiungibile da internet in HTTPS (il connector gira
  nel cloud Microsoft). Dove ospitarla è **IN ATTESA** (BID 3, I3).

### 5.5 Ruoli e accessi

| Ruolo | Dove | Vede e fa |
|---|---|---|
| Amministratore | Power Apps | Tutto il back-office, incluse le impostazioni |
| Utente commerciale | Power Apps | Listino, preventivi, contratti, acconti; registra come «chiusore» della vendita |
| Direzione | Power BI | Tutti i report |
| Staff | Cruscotto web | Ruolo operativo comune: affluenza e classifica |
| Espositore | Portale web | Solo le visite del suo stand e la sua posizione in classifica |
| Visitatore | App web (solo mockup) | Il proprio biglietto, la mappa, i propri punti |

---

## 6. Conformità alla commessa

| # | Requisito | Scelta del team | Stato | Cosa serve |
|---|---|---|---|---|
| 1 | Vendita dal preventivo all'incasso | Back-office Power Apps + API | Parzialmente conforme | Regole del listino, sconti, importi incassati (§8) |
| 2 | Prelazione e rinnovo | Campagna di rinnovo | Parzialmente conforme | 2026 o 2027? Prelazione scaduta il 31/03/2026 (C6) |
| 3 | Affluenza in tempo reale per lo staff | Cruscotto + simulatore + stima delle presenze | Parzialmente conforme | Permanenza, capienze, uscite (C2) |
| 4 | Visite agli stand in tempo reale; espositori solo il proprio stand | Pagina di scansione (BID) + portale | Parzialmente conforme | Variante (§4.3), login degli espositori |
| 5 | Riepilogo, confronto edizioni, rinnovo | Portale, Power BI, flusso | Parzialmente conforme | Visite e contatti solo dal 2025 |
| 6 | KPI visitatori e picco | Definizioni proposte (§7) | Da chiarire | Conferma del cliente (C1, C2) |
| 7 | KPI saturazione e ricavo/m² | Definizioni proposte (§7) | Da chiarire | Conferma del cliente (C5) |
| 8 | KPI costo per contatto | Contatto = visita (§7) | Da chiarire | Conferma del cliente (C4) |
| 9 | I numeri tornano tra le viste | Una vista SQL per KPI | Conforme (impostazione) | Dopo le definizioni |
| 10 | Anomalie trovate e gestite | Grezzo → regole → pulito/quarantena; coda anomalie | Parzialmente conforme | Regole del §9 |
| 11 | Gli espositori non vedono i concorrenti | Ruoli in tabella; solo la posizione in classifica | Parzialmente conforme | Autenticazione degli esterni (I8) |
| 12 | Dati dei minori tutelati | Visite anonime, nessun dato condiviso con gli stand, account senza dati personali | Parzialmente conforme | Parere del docente di Copyright (D7) |
| 13 | RBAC e accessi separati | Tabella utenti | Da chiarire | Non è nei documenti del cliente: requisito nostro |
| 14 | Ripartizione BAD/BID | Come in §2 | Conforme | |
| 15 | App di scansione allo stand al BAD | Pagina web del BID | Non conforme alla lettera | Scarto da dichiarare (D3) |
| 16 | Un repository con tutte le parti | Repo unico | Parzialmente conforme | Da creare (M0) |
| 17 | SAL 1 il 30/10: schema e contratto API | Piano di §10 | Parzialmente conforme | Strada A, definizioni, brief |
| 18 | SAL 2 il 13/11: due edizioni caricate, contratto 2026 | Fetta verticale | Parzialmente conforme | Aggancio dei contratti 2024 (C11) |
| 19 | Demo finale sulle tre fasi; prodotto usabile | Test integrato; simulatore | Parzialmente conforme | Ambiente dopo il 15/12 |
| 20 | Collaborazione tra i team | Punti d'incontro; lead e vice | Conforme | |

---

## 7. I KPI: definizioni proposte

Sono **PROPOSTE** da far confermare al cliente. Valori calcolati dai nostri file, non
definitivi. «Disponibili» = stand con `attivo_dal` ≤ edizione.

**Visitatori e presenze**

Il Brief dichiara 54.600 presenze nel 2025 e 45.700 nel 2024. Con nessuna regola semplice
si riproducono esattamente. Calcolando in cinque modi:

| Conteggio | 2024 | 2025 |
|---|---|---|
| A. Persone con biglietto (somma di `Persone`) | 42.979 | 51.259 |
| B. Persone con almeno un ingresso | 41.434 | 49.441 |
| C. Presenze giornaliere (una per biglietto e giorno, Family = 4) | 46.425 | 55.498 |
| D. Passaggi accettati ai varchi | 46.594 | 55.736 |
| E. Passaggi senza doppie letture (stesso codice e varco entro 10 s) | circa 45.670 | circa 54.619 |
| **Dichiarato nel Brief** | **45.700** | **54.600** |

**Proposta**: due numeri, presentati insieme.

- **Visitatori unici** = B (persone che sono entrate almeno una volta, abbonamento contato
  una volta): 41.434 e 49.441.
- **Presenze giornaliere** = C: 46.425 e 55.498. È la misura da usare per picchi e flussi.

*Perché.* B e C sono spiegabili e non dipendono da un parametro arbitrario (come i 10
secondi di E). C si discosta dal Brief del +1,6% (2025) e del +1,6% (2024) e il motivo è la
regola sul Family. E, che li riproduce meglio, è la lettura più vicina ai numeri del cliente
ma resta una deduzione. Mostriamo la **riconciliazione**: venduti (51.259) → entrati
(49.441, il 96,4%) → presenze giornaliere (55.498). I biglietti gratuiti (under 8,
accredito stampa) contano come visitatori e non come ricavo.

Nota: B nel 2025 è sotto i 50.000, mentre il Brief parla di «più di cinquantamila
visitatori». Il cliente va avvisato.

**Abbonamenti da 3 giorni.** In media entrano **1,92 giorni** (2024 e 2025) e il 3% non
entra mai. Moltiplicare per 3 sovrastima le presenze del 62%. Si conta ogni giorno in cui
il biglietto è entrato.

**Picco di presenza**

I varchi registrano solo ingressi. Con una permanenza media ipotizzata si stima quante
persone ci sono dentro (ASSUNZIONE, regolabile da 2 a 5 ore, 4 di default):

| Permanenza | Picco stimato 2025 | Quando |
|---|---|---|
| 2 ore | 15.517 | sabato 20/12, 11:30 |
| 3 ore | 19.145 | sabato 20/12, 12:30 |
| 4 ore | 20.038 (P1 13.936 · P2 4.063 · P3 2.039) | sabato 20/12, 13:30 |
| 5 ore | 20.441 | sabato 20/12, 14:30 |

Il picco orario di **ingressi** è 7.693 passaggi, sabato 20/12 alle 10. Ogni presenza è
attribuita al padiglione del varco d'ingresso (ASSUNZIONE).

**Saturazione**

| Misura | 2024 | 2025 |
|---|---|---|
| m² venduti / disponibili | 66,1% | 70,8% |
| Stand venduti / disponibili | 76,5% (88/115) | 84,6% (110/130) |
| Per padiglione, in m² | P1 95,5% · P2 22,4% · P3 100% | P1 98,5% · P2 28,6% · P3 100% |

**Ricavo per m²**: proposta = ricavo di stand (area, maggiorazioni, extra, dopo lo sconto)
**senza sponsorizzazioni**, diviso i m² venduti: 194 € (2024) e 209 € (2025). Le
sponsorizzazioni non dipendono dai m² (Main Stage, torneo) e si mostrano a parte. Con tutto
l'imponibile: 233 € e 248 €.

**Costo per contatto** (CONFERMATO come definizione del team): contatto = **ogni visita
allo stand**. Costo = importo del contratto dello stand. Esempio sui dati 2025: 18,43 € per
visita (667.336 € di contratti degli 84 stand con dati diviso 36.213 scansioni), 12,2 € se si
considerano solo area e maggiorazioni. Attenzione:

- Nel 2025 «contatti» erano 1.707 lead con email. Con questa definizione non si usano più:
  il confronto con il 2025 si fa sulle **scansioni 2025** (36.213), non sui contatti.
- Dal 2026 le visite contano solo chi usa l'app (vedi tasso di adozione, §4.2 P1).
- I 26 stand senza dati nel 2025 si mostrano come «nessun dato», mai come zero.

**Altri indicatori**: biglietti → ingressi 96,44%; rinnovo 79,5%; crescita 2025/2024
(biglietti +19,1%, presenze +19,5%, imponibile +16,3%).

---

## 8. Regole commerciali proposte

### 8.1 Sconti e approvazioni (PROPOSTA)

Il docente dice che i passaggi di approvazione non sono il core. Proponiamo uno schema
minimo, basato sui dati: il 77% dei contratti ha uno sconto fino al 5% e solo il 12,1% (24
contratti su 198) arriva al 15–20%.

| Sconto richiesto | Chi decide | Contratti 2024-25 |
|---|---|---|
| Fino al 5% | Nessuna approvazione. Decide chi vende e il sistema registra chi | 152 su 198 (76,8%) |
| Oltre il 5% e fino al 20% | **Un solo approvatore**: approva o rifiuta, con un commento (Power Automate) | 46 su 198 (23,2%), circa 23 all'anno |
| Oltre il 20% | Non ammesso nel sistema (il massimo osservato è il 20%) | 0 |

Chi sia l'approvatore (responsabile commerciale o direzione) è **IN ATTESA** (C7). Il
volume è minimo: nulla vicino al limite di 750 esecuzioni al mese.

### 8.2 Preventivo, contratto, acconto e saldo

- **Preventivo**: stand dalla planimetria con il suo stato, area al m² del padiglione,
  maggiorazione di posizione calcolata in automatico sul solo costo dell'area, extra
  (arredo al m²), sponsorizzazioni con disponibilità, sconto, totale.
- **Contratto**: firma con data. Il preventivo non ha un'approvazione a sé.
- **Acconto**: 30% (listino). Nei dati la scadenza è sempre firma + 15 giorni, mentre il
  listino dice «alla firma»: **IN ATTESA** (C8).
- **Saldo**: 30 giorni prima dell'apertura (coerente con i dati).
- **Solleciti** (ASSUNZIONE): un promemoria 3 giorni prima della scadenza e un sollecito il
  giorno dopo. Nei dati il 61% degli acconti è pagato in ritardo (18 giorni in media, 45 al
  massimo): i solleciti servono davvero.
- **Dati dei pagamenti**: nei file ci sono solo le date, non gli importi. Gli 8 contratti
  con acconto senza data e saldo pagato sono date mancanti più che crediti: si trattano
  come anomalia, non come sollecito. Gli 8 saldi senza data di pagamento (3 nel 2024, 5 nel
  2025) sono i veri importi aperti (Appendice A).

### 8.3 Prelazione e rinnovo

La prelazione a listino scade il 31/03/2026: è già passata. Il flusso di rinnovo può
riguardare il 2026 o il 2027 (**IN ATTESA**, C6). Nei contratti 2025 `rinnovo = 1` significa
«ha già esposto nel 2024» (70 contratti su 110).

---

## 9. I dati

I file originali **non si modificano**. La pulizia vive nel sistema (grezzo → regole →
pulito/quarantena). Le anomalie sono «osservate»: alcune potrebbero dipendere da regole
aziendali non documentate.

### 9.1 Formati

| Fonte | Formato |
|---|---|
| `biglietteria_2024` | 35.719 righe, `;`, decimali con virgola, `dd/mm/yyyy hh:mm`, ASCII, 21.500 ordini |
| `biglietteria_2025` | 42.556 righe, stesso schema, UTF-8, 25.500 ordini, tipi di biglietto rinominati |
| `tornelli_2024` | 46.824 righe, `data;ora;varco;codice;esito`, ora locale, esito `1/0`, varchi «P1 Nord» |
| `tornelli_2025` | 55.992 righe, `timestamp_utc,ticket_code,gate_id,result`, UTC, esito `OK/KO`, varchi «P1-Nord» |
| `visite_stand_2025` | 2.451 righe, scansioni orarie per stand, 84 stand |
| `contatti_stand_2025` | 1.707 contatti con email e consenso. Non più usati per il KPI |
| `ARCADE_Commerciale.xlsx` | 6 fogli. Le date sono numeri seriali Excel |

### 9.2 Controlli superati

- ID unici. Nessuna riga duplicata completa. Ogni codice accettato ai varchi esiste in
  biglietteria. Nessun ingresso accettato in un giorno diverso dal «giorno valido». I
  biglietti Business Day entrano solo il venerdì mattina.
- Su tutti i 198 contratti: nessuno stand venduto due volte per edizione; imponibile =
  listino × (1 − sconto); somma delle righe = imponibile di listino; area = m² della
  planimetria; maggiorazione coerente con la posizione.
- Il ricavo del Brief (706k e 822k) è la somma dell'imponibile dopo lo sconto (706.310 € e
  821.731 €). Le righe corrispondono al Brief (circa 78.000 e 103.000).
- I prezzi dell'area crescono con coerenza: P1 165 → 180 → 190, P2 150 → 160 → 170, P3 110 →
  120 → 125 (2024 → 2025 → listino 2026).
- Il «25–26% a 30 giorni dall'apertura» si riproduce con il limite a fine giornata T-30
  (con il limite a inizio giornata: 24,1–24,9%).

### 9.3 Anomalie osservate

| Fonte | Osservazione |
|---|---|
| Biglietteria | Tipi rinominati (8 coppie, vedi tabella sotto) |
| Biglietteria | Fascia d'età vuota in 1.382 righe (2024) e **1.719 (2025)**: sono biglietti senza fascia, non minori. 2.040 persone nel 2025. «famiglia» usata come fascia in 2.327 e 2.794 righe |
| Biglietteria | Province: 64 valori distinti, varianti «MILANO/Milano/MI», circa 6% vuote. I contatti usano le sigle |
| Biglietteria | `Giorno valido` = «3 giorni» (non una data) in 5.602 e 6.815 righe |
| Biglietteria | Il prezzo è netto: EARLY10 dà −10%. SCUOLA e STUDENTI non cambiano il prezzo |
| Biglietteria | Il 36–37% delle righe ha una fascia 0–17. La fascia non è affidabile come età reale: 2.086 biglietti «intero» hanno titolare 8–13 e circa un terzo dei «ridotto 8-14» ha titolare 14–17 |
| Tornelli | Due formati; il 2025 è in UTC (con +1 si riproducono le aperture delle 09:00 e 09:30) |
| Tornelli | Rifiutati: 230 e 256. Codici assenti in biglietteria: 35 per anno, tutti rifiutati (tentativi respinti, non ingressi anomali) |
| Tornelli | Doppie letture entro circa 6 secondi sullo stesso codice e varco: 924 e 1.117 |
| Tornelli | Solo ingressi, nessuna uscita. Un solo passaggio al giorno per i biglietti individuali; i Family generano 3–5 letture distanziate |
| Stand | 26 stand venduti su 110 senza scansioni (10 in P1, 5 in P2, 11 in P3) |
| Stand | 69 ore mancanti su 30 slot per stand (09–18 per 3 giorni) |
| Stand | **Una sola riga anomala**: 912 scansioni alle 08:00 del 19/12/2025 sullo stand P1-A02 (prima dell'apertura e 10 volte sopra il resto) |
| Commerciale | Contratti 2024 senza id espositore e partita IVA (88 su 88) |
| Commerciale | Aggancio per nome: 65 esatti, +14 dopo aver tolto la forma giuridica, 9 residui con varianti (Appendice A) |
| Commerciale | Acconti senza data 8; saldi senza data 8; acconto dopo il saldo 2; 25 saldi pagati dopo l'apertura |
| Contatti 2025 | 9 senza consenso; 14 minori 14–17 con email; 19 email ripetute. Non più usati per il KPI |

**Corrispondenza dei tipi di biglietto** (da confermare, C12). Le descrizioni vengono dal 2025
e valgono per il 2024 per ipotesi:

| Codice 2024 | Significato 2025 |
|---|---|
| Intero | Giornaliero intero |
| Ridotto | Giornaliero ridotto, 8-14 anni |
| Omaggio U8 | Gratuito under 8 |
| Abb. 3gg | Abbonamento 3 giorni |
| Family | Family, 2 adulti + 2 ragazzi |
| Business | Business Day (venerdì mattina) |
| VIP | VIP Experience |
| Stampa | Accredito stampa |

### 9.4 Regole di trattamento proposte (ASSUNZIONI)

- Letture rifiutate: si salvano, non sono ingressi.
- Stesso biglietto, stesso giorno: la prima lettura è l'ingresso e le altre sono rientri.
  Un abbonamento conta una presenza al giorno e un solo visitatore nell'edizione.
- Family: la prima lettura vale 4 persone (colonna `Persone`).
- Ora UTC nel file 2025: si converte in ora italiana (+1 a dicembre).
- Codice assente o giornaliero nel giorno sbagliato: quarantena.
- Scansione fuori orario o 10 volte sopra la media dello stand: quarantena.
- Stand senza scansioni: «nessun dato», mai zero.
- Età mancante o «famiglia»: trattata come minore. Business Day e accredito stampa non
  hanno mai titolari minorenni nei dati: per tipo si possono dedurre adulti (da
  confermare).

### 9.5 Fatti che pesano sull'architettura

1. I varchi sono per **padiglione** (P1 Nord, P1 Sud, P2 Ovest, P3 Est). Non c'è un
   ingresso principale unico. P1 prende il 69,8% degli ingressi.
2. Le visite 2025 sono **conteggi orari**. Dal 2026 una riga per scansione, con visite
   uniche: i due insiemi non sono confrontabili senza una regola.
3. Visite agli stand esistono **solo per il 2025**: il confronto 2024/2025 vale per i KPI
   commerciali e di biglietteria, non per quelli dello stand.
4. **P1 e P3 sono quasi saturi** (98,5% e 100%). La planimetria 2026 è identica alla 2025
   (130 stand): la crescita del 20% l'anno ha spazio solo in P2.

---

## 10. Roadmap

### 10.1 Calendario critico

| Data | Evento | Nota |
|---|---|---|
| Mer 28/10 | Analisi definitiva, risposte del team | |
| Gio 29/10 | Mockup e foto del team. Prova del connector con un OpenAPI finto | |
| **Ven 30/10** | **SAL 1** (cliente e docente presenti) | Schema e contratto API si congelano |
| 2–6/11 | Schema v1, API finta, connector pronto verso il 4–5/11 | |
| **Ven 13/11** | **SAL 2**: due edizioni caricate e un contratto 2026 venduto | Entro oggi tutti devono essere nell'ambiente Developer |
| **Dom 15/11** | Dal 15 non si creano più ambienti Developer non gestiti | |
| 16/11 – 4/12 | Autonomia. Stato scritto: ven 20/11, ven 27/11 e la presentazione del 4/12 | |
| Ven 27/11 | Congelamento delle funzioni | Da qui solo correzioni |
| **Ven 4/12** | **Presentazione finale** (cliente presente) | |
| **Mar 15/12** | Dal 15 gli ambienti Developer non gestiti sono sospesi | |
| 18–20/12 | Edizione 2026 (da confermare, C3) | |
| Ven 15/01/2027 | Dal 15 gli ambienti sospesi vengono eliminati | |

### 10.2 Macrotask

Le persone sono i ruoli del §2. Ogni macrotask finisce con un file in `docs/`
(CONFERMATO). Le stime orarie del documento delle decisioni (BAD circa 53 ore, BID circa 70)
non sono validate: vanno rifatte quando i ruoli hanno un nome.

| Macrotask | Date | Chi | Fatto quando |
|---|---|---|---|
| **M0 · Avvio** | 28–30/10 | Team lead e vice | Repository creato con struttura e README; questo documento in `docs/`; mockup pronto |
| **M1 · Analisi e processo** | 28–30/10 | BAD 1, 3, 4 e BID 2 | Processo di vendita descritto con le regole del listino; schede dei KPI; matrice ruolo × dato; elenco delle operazioni dell'API; presentazione del SAL 1 |
| **M2 · Modello dati e caricamento** | 2–11/11 | BID 1, 2; BAD 2 | Schema PostgreSQL con il 2024-26; adattatori dei varchi e delle vendite; commerciale caricato con l'aggancio 2024; viste dei KPI |
| **M3 · Integrazione** | 2–11/11 | BID 3, BAD 2 | API finta pubblicata; specifica OpenAPI 2.0 pronta; connector che crea un preventivo; soluzione esportata in Git a ogni lavoro finito |
| **M4 · Back-office Power Apps** | 2–25/11 | BAD 1 | Listino e planimetria (6/11); preventivo e contratto (12/11); acconti (20/11); prelazione e rinnovo e coda anomalie (25/11) |
| **M5 · Flussi Power Automate** | 9–27/11 | BAD 4 | Approvazione sconti (13/11); scadenze e solleciti (20/11); rinnovo e allerta soglia (27/11) |
| **M6 · Power BI** | 28/10–27/11 | BAD 3 | Schede KPI (30/10); report 2024-25 (13/11); report completo con il 2026 (27/11) |
| **M7 · Web** | 2/11–27/11 | BID 3 | API della fiera e simulatore (13/11); cruscotto staff (20/11); portale espositori e pagina di scansione (27/11) |
| **M8 · Test e demo** | 23/11–4/12 | Tutti | Numeri uguali ovunque; prova con tutti e sette; README con la nota onesta sulle licenze; demo del 4/12 |
| **M9 · Dopo la consegna** | entro il 15/12 | BAD 2 | Soluzione portata in un ambiente che non venga sospeso (D4) |

### 10.3 Fino a venerdì

| Giorno | Da fare |
|---|---|
| Mer 28 | Analisi definitiva (questo documento). Il team manda la foto e i nomi dei ruoli |
| Gio 29 | Mockup per il SAL 1. Prova del connector con un OpenAPI finto. Elenco delle domande da stampare |
| Ven 30 | SAL 1: strada A con il docente, definizioni dei KPI e domande al cliente |

---

## 11. Domande

### 11.1 Al cliente (SAL 1)

| # | Domanda | Perché | Prio |
|---|---|---|---|
| C1 | **Visitatori e presenze.** Nel Brief le presenze 2025 sono 54.600. Noi contiamo: persone con biglietto 51.259; persone entrate almeno una volta 49.441; presenze giornaliere 55.498 (un abbonamento di tre giorni vale tre volte se entra tre volte). Quale usate? | Ogni KPI parte da qui | P0 |
| C2 | **Uscite e capienza.** I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso? | Cruscotto e picco | P0 |
| C3 | **Edizione 2026.** Confermate il 18–20 dicembre? Orari di apertura e chiusura? | Giorno zero del confronto | P1 |
| C4 | **Costo per contatto.** Va bene: costo = importo del contratto dello stand, contatto = visita (scansione del QR)? | Definizione del KPI | P1 |
| C5 | **Ricavo per m² e saturazione.** Ricavo senza le sponsorizzazioni, saturazione in m² venduti: va bene? | Definizione dei KPI | P1 |
| C6 | **Rinnovo e prelazione.** Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»? | Flusso di rinnovo | P1 |
| C7 | **Sconti.** Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (§4.2 P4)? | Flusso di approvazione | P1 |
| C8 | **Pagamenti.** Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? | Flussi di solleciti | P1 |
| C9 | **Biglietto 2026.** Ha un QR leggibile da telefono? Il Family ha un QR per persona? | Pagina di scansione e app | P1 |
| C10 | **Pianta degli stand.** Esiste una pianta grafica o delle coordinate? | Mappa dell'app | P2 |
| C11 | **Contratti 2024.** Mancano id espositore e partita IVA. Esiste una chiave per collegarli all'anagrafica? | Confronto tra edizioni | P2 |
| C12 | **Dati.** Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (§9.3)? A che servono i codici SCUOLA e STUDENTI? | Regole di pulizia | P2 |
| C13 | **Le proposte** (§4.2): QR e punti, premi e sorteggio, classifica dei primi tre con sconto, sconti per rinnovo e più stand, percentuale sugli stand migliori, app visitatore. Siete d'accordo? Con quali vincoli? | Decisioni del cliente | P1 |
| C14 | Riferimenti e-mail per lo stato settimanale | Commessa p.2 | P3 |

### 11.2 Al docente

| # | Domanda | Prio |
|---|---|---|
| D1 | Conferma della strada A (venerdì) | P0 |
| D2 | Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1? | P0 |
| D3 | La pagina di scansione la costruisce il BID e non il BAD come scrive la Commessa: è accettabile? | P1 |
| D4 | Dove deve vivere la soluzione dopo il 15/12 (tenant, ambiente gestito, licenze premium)? | P1 |
| D5 | Hosting dell'API in HTTPS: ci sono indicazioni o strumenti messi a disposizione? | P1 |
| D6 | La conversione da OpenAPI 3 a 2.0 per il custom connector: strumento o scrittura a mano? | P1 |
| D7 | Minori: soglia dei 14 o dei 18 anni, registrazione con data di nascita, consenso dei genitori (parere del docente di Copyright) | P1 |
| D8 | Sorteggio finale e premi: ci sono regole da rispettare? | P2 |
| D9 | Licenza per chi guarda i report Power BI | P2 |

### 11.3 Interne, ancora aperte

| # | Questione | Prio |
|---|---|---|
| I1 | Confermare l'abbinamento persone-ruoli proposto (§2) | P0 |
| I2 | Variante della pagina di scansione da costruire (§4.3) finché il cliente non risponde | P0 |
| I3 | Dove si ospita l'API | P0 |
| I4 | Chi converte la specifica OpenAPI | P1 |
| I5 | Rifare le stime orarie con i nomi | P1 |
| I6 | Flusso Git (proposta: una microtask, un ramo, una pull request) | P2 |
| I7 | Dati originali nel repository (privato, intatti) | P2 |
| I8 | Autenticazione degli utenti esterni (espositori e staff): «login e ruoli» o chiave condivisa più email? | P1 |

---

## 12. Correzioni, incoerenze e rischi

### 12.1 Errori nei materiali precedenti da non ripetere

1. **«Il brief dice fine novembre»** (documento delle decisioni e HTML). Il Brief del cliente
   dice **18–20 dicembre 2026**. «Fine novembre» è nella Commessa.
2. **«1.719 record relativi ai minori»**: sono biglietti senza fascia d'età. I minori per
   fascia sono 15.384.
3. **«51.259 torna con le oltre cinquantamila presenze»**: il Brief dichiara 54.600.
4. **«Una scansione alle 8» e «un valore da 912»**: sono la stessa riga.
5. **«8 acconti non pagati»**: hanno tutti il saldo pagato. Gli importi aperti sono 8 saldi.
6. **Licenza premium «per l'app visitatore»**: i visitatori non possono avere licenze.
7. **Riferimenti T5 e T6 negli appunti**: non erano dati.
8. **«Stima mezza giornata importando OpenAPI»**: non vale (OpenAPI 2.0).
9. **Acconto «alla firma»**: nei contratti è firma + 15 giorni.

### 12.2 Rischi

| # | Rischio | Nota |
|---|---|---|
| R1 | **Tempi.** Il SAL 1 è fra due giorni; la strada A, le definizioni e le domande sono aperte | |
| R2 | **Ambiente Developer.** Sospeso dal 15/12; solo sviluppo e test; 750 esecuzioni al mese | §5.4 |
| R3 | **Hosting dell'API** ancora da decidere | |
| R4 | **Adozione dell'app.** Le visite contano solo chi la usa; un tasso basso sottostima gli stand | §4.2 P1 |
| R5 | **Abuso dei punti.** QR fotografabili, scansioni ripetute | Codice giornaliero, ora del server |
| R6 | **Classifica e concorrenza.** Collide con «non vedono i concorrenti» se mostra i conteggi | Solo la posizione |
| R7 | **Aggancio 2024.** Esatto per 65 contratti, 23 richiedono normalizzazione | Appendice A |
| R8 | **Carico del BID.** API, cruscotto, portale, pagina di scansione e simulatore ricadono su tre persone | Rifare le stime |
| R9 | **Git e app canvas.** Le app canvas si uniscono male; l'ambiente è la «fonte vera» | |
| R10 | **Privacy.** Account dei visitatori e dati dei minori; nomi ed email nell'anagrafica | Parere del docente (D7) |
| R11 | **Strumenti da riga di comando** (`pac`, ecc.) richiedono installazioni sui computer del team | Da pianificare |

---

## 13. Cosa mostriamo venerdì

Un mockup unico, con quattro etichette su ogni elemento (Confermato / Proposta al
cliente / In attesa / Assunzione). Il SAL dura 20 minuti, quindi il mockup segue questa
scaletta:

| Parte | Minuti | Cosa si vede |
|---|---|---|
| Stato | 1 | Dove siamo e le tre cose da chiudere oggi |
| Team | 1 | Foto, ruoli, team lead e vice |
| Scelte | 2 | Sette scelte con lo stato, lo schema BID e BAD, la strada A |
| Flusso e API | 2 | Le quattro corsie dei dati; l'elenco delle 12 operazioni è a un clic |
| Una giornata in fiera | 4 | La simulazione con i dati veri del 2025 |
| Schermate | 3 | Back-office, portale espositore, app del visitatore (proposta) |
| Numeri e dati | 2 | Sei indicatori, la riconciliazione dei visitatori, cosa c'è da pulire |
| Roadmap | 2 | Le dieci macrotask con le date |
| Proposte e domande | 3 | Sei proposte; le 14 domande al cliente, numerate; quelle al docente a un clic |

Cosa si è tolto dalla versione lunga: i dati sulla quantità di materiale ricevuto, la
tabella dei punti d'incontro tra i team, le tabelle delle tecnologie e dei dettagli dei
dati (restano a un clic o in questo documento), la scheda Power BI e le sei domande del
brief con la loro tabella.

Il mockup è il file `mockup/keystone-arcade-milano.html`, con una copia in PowerPoint
(`mockup/keystone-arcade-milano.pptx`, 25 slide, stessi testi e dati: la simulazione e il
preventivo, che nella pagina si muovono, nel PowerPoint sono immagini ferme). Le foto del
team (`mockup/TEAM/`, una per persona con il nome «Nome Cognome») e il logo
(`mockup/LOGO/`) non sono nel repository: restano sul computer di Firas, con una copia del
PowerPoint che le contiene. La simulazione della giornata in fiera rilegge i dati veri del
2025.

---

## 14. Verifiche esterne e limiti

**Verificato sulla documentazione ufficiale**

- [Power Apps Developer Plan](https://learn.microsoft.com/en-us/power-platform/developer/plan):
  scadenze degli ambienti non gestiti, uso solo per sviluppo e test, limiti di capacità,
  connettori premium inclusi nel piano per lo sviluppo.
- [Connettore PostgreSQL](https://learn.microsoft.com/en-us/connectors/postgresql/):
  Premium, autenticazione di base, 300 chiamate per connessione ogni 60 secondi, azioni su
  singola tabella, chiave primaria esplicita su `Insert row`.
- [Custom connector da una definizione OpenAPI](https://learn.microsoft.com/en-us/connectors/custom-connectors/define-openapi-definition):
  solo OpenAPI 2.0, meno di 1 MB.
- [Licenze Power BI](https://learn.microsoft.com/en-us/fabric/enterprise/powerbi/service-admin-power-bi-licensing):
  ospiti esterni con Pro o PPU, oppure licenza gratuita con capacità Fabric F64 o superiore.
- [springdoc-openapi](https://github.com/springdoc/springdoc-openapi): versione predefinita
  OpenAPI 3.1.

**Non verificato**: cifre dei piani di licenza; licenza per gli utenti interni di Power
BI; `pac` e `paconn`; Copilot in Power Automate; integrazione Git nativa; regole italiane
sui concorsi a premio e sui minori.

**Limiti**: il Brief è stato letto come testo estratto dal PDF, le parti solo grafiche non
sono state viste. L'xlsx è stato letto decodificando l'XML. I numeri di controllo sono
calcoli nostri, non KPI definitivi.

---

## Appendice A — Contratti da guardare

**Acconto senza data di pagamento, con saldo pagato (8)**: C2024-0006, C2025-0093,
C2025-0095, C2025-0141, C2025-0157, C2025-0171, C2025-0189, C2025-0197.

**Saldo senza data di pagamento, con acconto pagato (8)**: C2024-0019, C2024-0027,
C2024-0085, C2025-0099, C2025-0102, C2025-0108, C2025-0144, C2025-0169.

**Acconto pagato dopo il saldo (2)**: C2024-0078, C2025-0116.

**Contratti 2024 che non si agganciano per nome (9)**, con il candidato più vicino (distanza
di una lettera, un solo candidato ciascuno):

| Contratto | Nome nel contratto | Candidato in anagrafica | Nel 2025 |
|---|---|---|---|
| C2024-0001 | Bussola Gears. | Bussola Gear S.r.l.s. (ESP013) | Presente, `rinnovo=1`, stesso stand |
| C2024-0028 | Idra Entertainments. | Idra Entertainment S.r.l.s. (ESP011) | Assente |
| C2024-0037 | Pietra Entertainments. | Pietra Entertainment S.r.l.s. (ESP095) | Assente |
| C2024-0046 | Pixelia Pixels. | Pixelia Pixel S.r.l.s. (ESP006) | Presente, `rinnovo=1`, stesso stand |
| C2024-0056 | Delta Workshops. | Delta Workshop S.r.l.s. (ESP036) | Assente |
| C2024-0064 | Ardesia Markets. | Ardesia Market S.r.l.s. (ESP056) | Presente, `rinnovo=1`, stesso stand |
| C2024-0081 | Isola Snacks. | Isola Snack S.r.l.s. (ESP035) | Presente, `rinnovo=1`, stesso stand |
| C2024-0082 | Tundra Distribuziones. | Tundra Distribuzione S.r.l.s. (ESP055) | Presente, `rinnovo=1`, stesso stand |
| C2024-0084 | Dora Techs. | Dora Tech S.r.l.s. (ESP104) | Presente, `rinnovo=1`, stesso stand |

Il controllo è una prova, non una conferma: il collegamento va comunque verificato a campione.
