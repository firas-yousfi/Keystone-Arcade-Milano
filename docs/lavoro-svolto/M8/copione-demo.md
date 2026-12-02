# M8 - T10 · Copione della demo (4 dicembre 2026)

Autore: Babacar Sy · Squadra: BAD · Data: 30/11/2026.

## Cosa ho fatto

Ho redatto il copione completo della presentazione finale al cliente del **4 dicembre 2026** (durata totale **15 minuti**, suddivisi in: **Prima** 5 min, **Durante** 5 min, **Dopo** 4 min, **Chiusura** 1 min), allineando tutti i numeri alle prove e alla riconciliazione ufficiale (`prova-prima.md`, `riconciliazione-numeri.md`, `prova-isolamento-e-minori.md`), definendo la preparazione pre-demo con i ruoli operativi del team, il **Piano B senza rete** (ambiente locale + registrazioni dello schermo) e le **10 domande più probabili** di cliente e docente con le relative risposte.

## Come l'ho provato

Ho incrociato ogni valore economico, operativo e statistico con i documenti verificati di M8 (`prova-prima.md`, `riconciliazione-numeri.md`, `2026-11-26-congelamento-delle-funzioni.md`, `2026-11-26-risposte-del-cliente-e-pagina-gestione.md`) e impostato il protocollo delle **due prove cronometrate** (pomeriggio del 2/12 e mattina del 3/12, di cui una interamente in modalità **Piano B senza rete**) con registrazione dei tempi nella sezione dedicata qui sotto.

---

## 1. Preparazione prima della demo (checklist operativa)

1. **Simulatore (a cura di Vincenzo):**
   - Il simulatore a velocità `5x` impiega circa **54 minuti** per avanzare dalle `09:30` alle `14:00`.
   - **Vincenzo** deve avviare il simulatore **circa 50 minuti prima dell'inizio della demo** (da `caricamento/`, con `--giorno=2025-12-20 --velocita=5 --da=09:30 --a=14:00 --non-locale`; indirizzo dell'API, chiave dei varchi e amministratore del database dall'ambiente, mai dal repository), in modo che al minuto 6 (inizio fase *Durante*) il cruscotto dello staff mostri già la fascia delle **13:30** (~**19.200** presenze stimate e avviso soglia).
   - Al termine delle prove cronometrate e della demo del 4/12, **Vincenzo** azzera il simulatore.
   - **Rete:** il simulatore e Power BI Desktop si collegano direttamente al database di Azure, e il firewall del database ha aperti i servizi Azure e tre indirizzi della scuola. Se la rete della sede blocca il collegamento, il PC della demo usa l'hotspot del telefono; l'IP pubblico dell'hotspot va aperto prima nel firewall (da chi ha accesso ad Azure) e provato il giorno prima. I passi saranno nel file di istruzioni della demo.
   - **Allerta (a cura di Andrea Asselle):** per mostrarla sul simulatore si impostano `origineDiProva` = `simulatore`, `giornoDiProva` = `2025-12-20` e `sogliaDiProva` (per esempio `0,8`) e si accende il flusso; alla fine le variabili tornano vuote e `0`, il flusso si spegne e le tre righe di stato tornano a «non avvisato» (`docs/lavoro-svolto/M5/allerta-soglia.md`).
2. **Pulizia dati di prova (a cura di Andrea Asselle):**
   - Dopo le due prove con il cronometro (2/12 e 3/12), scrivere nel gruppo del team che la prova è conclusa: **Andrea Asselle** rimuove i preventivi, i contratti e le letture creati durante le prove (non eseguire `npm run demo -- --togli`).
3. **Stato del database e dell'ambiente:**
   - Database PostgreSQL su Azure allineato alle migrazioni `V001`–`V021` (con `V018` per saturazione/ricavo su contratti firmati, `V019` per esclusione letture simulate dai KPI reali, `V020` per ingressi senza biglietto e contatti, `V021` per gestione).
   - Flusso Power Automate **Allerta soglia padiglione** attivo; flussi email non critici verificati.
4. **Account e schede browser già pronte prima di iniziare:**
   - **Scheda 1 — App Power Apps (Commerciale):** loggato come `demo.commerciale`.
   - **Scheda 2 — Approvazioni (Direttore Commerciale):** la richiesta arriva alla persona scritta in Gestione come `direttore_commerciale`: per la demo approva uno di noi, con un utente dell'organizzazione, dalla sua casella o dall'app Approvazioni, con un commento (`prova-prima.md`, problema P1).
   - **Scheda 3 — Cruscotto Staff & Pagina Scansione:** loggato come `demo.staff` + pagina scansione dello stand `P1-Z91` (non `P1-A12`: ogni visita registrata lì cambierebbe le 1.005 e andrebbe tolta dopo). Il cruscotto apre sul giorno di oggi con i dati reali: scegli il 20/12/2025 e «Simulati», oppure apri l'indirizzo con `?giorno=2025-12-20&origine=simulatore`.
   - **Scheda 4 — Portale Espositore:** due sessioni separate (`demo.espositore1` per `ESP9001` su stand `P1-Z91` e `demo.espositore2` per `ESP9002` su stand `P1-Z92`).
   - **Scheda 5 — Report Power BI:** aperto sulla pagina di confronto edizioni 2024–2025 e dettagli 2025.
   - **Scheda 6 — Pagina `gestione.html` (opzionale su richiesta di Firas):** loggato come `demo.amministrazione` per mostrare listino, utenti, disdetta e aliquote IVA.

---

## 2. Scaletta minuto per minuto (15 minuti totali)

*(I relatori sono quelli scelti da Firas il 2/12 sera per la presentazione: **Babacar Sy** la parte «Prima», **Andrea Comin** la parte «Durante» e la chiusura, **Albert Buche Spinu** la parte «Dopo». Le slide e i tempi della presentazione sono in `speech-sal.md` (M8 - T13); i minuti qui sotto sono quelli del copione da 15 minuti.)*

| Minuto | Chi parla | Cosa si fa (azioni e clic) | Cosa si vede a schermo | Numero chiave |
|---|---|---|---|---|
| **0:00 – 1:00** *(Prima · 1/5)* | Babacar Sy | Introduzione alla piattaforma end-to-end e apertura dell'app commerciale (`demo.commerciale`) sulla planimetria e listino stand. | Planimetria interattiva con stato stand (`libero`, `in preventivo`, `venduto`) e anagrafica espositori. | **130** stand in planimetria |
| **1:00 – 2:00** *(Prima · 2/5)* | Babacar Sy | Selezione dello stand **`P1-A07`** (`144 m²`, angolo, arredo base, allaccio 6 kW), creazione preventivo con **sconto 10%**. | Calcolo automatico listino (`34.116,00 €`), sconto 10%, imponibile (`30.704,40 €`), IVA a parte, validità 30 giorni; nasce direttamente in stato **`da firmare`** senza blocco approvazione. | **30.704,40 €** (imponibile scontato 10%) |
| **2:00 – 3:00** *(Prima · 3/5)* | Babacar Sy | Creazione secondo preventivo con **sconto 15%** e clic su **`Chiedi approvazione`**; il direttore commerciale scritto in Gestione riceve la richiesta (Approvazioni) e approva con un commento. | Il 15% porta l'imponibile a `28.998,60 €` e mette il preventivo **`in approvazione`**; con l'approvazione motivata passa a **`da firmare`**. | **28.998,60 €** (sconto **15%** > soglia 10%) |
| **3:00 – 4:00** *(Prima · 4/5)* | Babacar Sy | Firma del contratto, registrazione dell'acconto (30% dell'imponibile) e dimostrazione del **rinnovo 2027** su uno stand del 2026. | Contratto **`firmato`**, stand **`venduto`**, stato **`acconto pagato`**; sul rinnovo 2027 il sistema verifica la prelazione fino al **31/03/2027** ed evita doppie assegnazioni (`409`). | Prelazione fino al **31/03/2027** |
| **4:00 – 5:00** *(Prima · 5/5)* | Babacar Sy | Apertura della **Coda anomalie** (`Correggi` / `Escludi`) e breve cenno alla pagina `gestione.html` (`demo.amministrazione`). | Elenco righe scartate in quarantena con motivo esplicito (`Q-BIG`, `Q-TOR`) senza alterare i file sorgente del cliente; in `gestione.html` gestione listino, utenti, IVA e stato `disdetto`. | **0** file sorgente modificati |
| **5:00 – 6:00** *(Durante · 1/5)* | Andrea Comin | Apertura del **Cruscotto Staff** (`demo.staff`) con il simulatore già portato da Vincenzo alle **13:30** di sabato 20/12. | Grafico affluenza oraria per padiglione con permanenza stimata di **4 ore** (regolabile 120–300 min) e avviso soglia **90%** sul cruscotto. | **~19.200** presenze stimate alle 13:30 |
| **6:00 – 7:30** *(Durante · 2/5)* | Andrea Comin | Controllo dei passaggi ai varchi. **Vincenzo manda la lettura** duplicata dello stesso biglietto, con la chiave dei varchi, `origine = simulatore` e un id che comincia per `S-` (così `--azzera` la toglie: mai una lettura `reale`); Andrea Comin mostra l'esito. | I passaggi validi aumentano le presenze in tempo reale; la seconda lettura dello stesso biglietto viene intercettata senza falsare i contatori. | **54.619** presenze 2025 (**49.441** visitatori unici) |
| **7:30 – 9:00** *(Durante · 3/5)* | Andrea Comin | Apertura della **Pagina di scansione** dello stand **`P1-Z91`** (non `P1-A12`: non ha un contratto 2026 e la visita non si vedrebbe nel portale) e scansione del biglietto `T25000001`. **Vincenzo manda prima il passaggio di oggi** di quel biglietto (`S-PROVA-1`, `origine = simulatore`, con la chiave dei varchi). | La visita viene registrata con l'ora del server. Senza un passaggio di oggi la pagina risponde «il biglietto non è entrato oggi» (`422`). Un codice non ancora in biglietteria avrebbe la risposta «registrata», ma la visita va in quarantena (`Q-API-02`) e **non conta**. | **+1** visita su `P1-Z91` (1.102 → 1.103) |
| **9:00 – 10:00** *(Durante · 4/5)* | Andrea Comin | Verifica della tutela dei minori (fasce `0-7`, `8-13`, `14-17`) e del blocco delle chiamate API non autorizzate. | Il database impone `trattato_come_minore = true` per le fasce `0-7`, `8-13` e `14-17` (per `famiglia` e `non indicata` lo imposta il caricatore) e nei biglietti non ci sono colonne personali; i contatti 2025 non hanno colonna `email` e i 14–17 stanno solo in quarantena; senza accesso le chiamate danno `401`. | **0** colonne `email` nei contatti 2025 |
| **10:00 – 11:30** *(Dopo · 1/4)* | Albert Buche Spinu | Accesso al **Portale Espositore** come `demo.espositore1` (`ESP9001`, stand `P1-Z91`) e tentativo di vedere `P1-Z92` cambiando l'indirizzo. | `ESP9001` vede solo le proprie visite per giorno e ora (`1.102` visite; un trattino dove non c'è nessuna registrazione); con `codice_stand=P1-Z92` nell'indirizzo vede comunque solo `P1-Z91`, mentre `/api/stand` e `/api/contratti` danno **`403`**. | **1.102** visite di `P1-Z91`; `P1-Z92` (729) non si vede |
| **11:30 – 13:00** *(Dopo · 2/4)* | Albert Buche Spinu | Apertura del **Report Power BI** sul confronto tra l'edizione 2024 e l'edizione 2025. | Indicatori comparativi 2024 vs 2025 calcolati sulle viste `kpi` da soli contratti firmati (`V018`). | Saturazione **70,8%** (vs 66,1%) · Ricavo **171 €/m²** (vs 159 €) |
| **13:00 – 14:00** *(Dopo · 3/4)* | Albert Buche Spinu | Analisi della scheda costi e ritorni commerciali dell'edizione 2025 in Power BI. | Contatti raccolti, costo per contatto e costo per visita calcolati sull'imponibile dei contratti firmati. | **396,28 €** costo/contatto (**1.684** contatti) · **18,90 €** costo/visita |
| **14:00 – 15:00** *(Chiusura · 1/1)* | Andrea Comin | Sintesi finale di qualità del codice, sicurezza, collaborazione tra team e **proposte future** (non incluse nell'attuale rilascio). | Riepilogo architetturale e presentazione della scheda mockup **App del visitatore / Passaporto** e sconti progressivi come evoluzioni future per il 2027. | **70 su 88** espositori rinnovati (79,5%) · **3** fasi integrate |

---

## 3. Piano B senza rete (continuità garantita)

Se durante la presentazione del 4 dicembre manca la connessione Internet, cade Azure o un connettore Power Platform non risponde, la demo prosegue **senza interruzioni** su due livelli:

1. **Livello 1 — Ambiente locale completo (se manca Internet ma il PC è operativo):**
   - **Database:** istanza PostgreSQL locale con lo stesso schema `V001`–`V021` e gli stessi dati di prova (`ESP9001`, `ESP9002`, dati 2024/2025). Da preparare prima (migrazioni e adattatori, `db/LEGGIMI.md`) e da provare nella prova del 3/12.
   - **API e Pagine Web:** backend avviato in locale (`http://localhost:8090`; procedura di Vincenzo in `piano-b-senza-rete.md`, riunita con le istruzioni della demo in `istruzioni-pc-demo.md`) con Cruscotto Staff, Pagina di scansione dello stand `P1-Z91`, Portale Espositore (`ESP9001` / `ESP9002`) e Pagina `gestione.html` perfettamente funzionanti offline.
   - **Power BI Desktop:** file `.pbix` aperto in locale con i dati già importati dalle viste `kpi`, così tutti i grafici (saturazione `70,8%`, ricavo `171 €/m²`, picco `~19.200`, costo per contatto `396,28 €`) sono navigabili e filtrabili dal vivo senza rete.
2. **Livello 2 — Registrazioni dello schermo (se un servizio cloud come Power Apps / Power Automate non è raggiungibile):**
   - Durante le due prove cronometrate del **2/12 pomeriggio** e **3/12 mattina** vengono registrati **3 video brevi (MP4)** salvati in locale sul PC di presentazione:
     - `01-prima-preventivo-approvazione.mp4`: creazione preventivo `P1-A07` (`30.704,40 €`), preventivo al 15% (`28.998,60 €`), approvazione del Direttore Commerciale, firma contratto, acconto e rinnovo 2027.
     - `02-durante-cruscotto-scansione.mp4`: avanzamento simulatore alle 13:30 (`~19.200` presenze), blocco doppia lettura varco e scansione dello stand `P1-Z91`.
     - `03-dopo-portale-isolamento-bi.mp4`: accesso `ESP9001`, tentativo bloccato (`403`) su `ESP9002` e navigazione report Power BI (`70,8%`, `171 €/m²`, `396,28 €`).

---

## 4. Le 10 domande più probabili (cliente e docente) e risposte

1. **Perché avete scelto l'architettura «Strada A» invece di rifare tutto da zero o usare solo fogli Excel?**
   - *Risposta:* La Strada A unisce un database PostgreSQL centralizzato (con regole di qualità e vincoli di integrità) a Power Apps, Power Automate e Power BI già presenti nell'ecosistema Microsoft del cliente, garantendo tempi rapidi di consegna, costi contenuti e manutenibilità anche dopo il 15 dicembre.
2. **Come gestite le licenze Microsoft (Power Apps, Power Automate, Power BI) per gli utenti del cliente?**
   - *Risposta:* Il Developer Plan serve per sviluppo e prove, non per la produzione. In produzione gli utenti del back-office (commerciale, direttore commerciale, amministrazione) hanno bisogno di licenze Power Apps Premium, i flussi di un account con la licenza adatta e i report Power BI di licenze Pro o equivalenti (il README ha la nota completa, senza cifre non verificate). Il cliente ha scritto il 26/11 «alle licenze pensiamo noi». Gli **espositori** e lo **staff ai varchi e agli stand** usano pagine web e API e non hanno bisogno di licenze Power Platform.
3. **Come garantite che i dati dei minori (14–17 anni) e i contatti del 2025 siano protetti?**
   - *Risposta:* Nel database `trattato_come_minore = true` è imposto dai vincoli (`V003__pulito.sql`) per le fasce `0-7`, `8-13` e `14-17`; per `famiglia` e `non indicata` lo imposta il caricatore della biglietteria. Nei biglietti non ci sono colonne personali e che nessun dato di titolari minori esca lo garantisce l'API. `grezzo.contatti_2025` e `pulito.contatto` non hanno colonna `email` e i 14–17 restano in quarantena, mai esposti agli espositori.
4. **Perché la pagina di scansione dello stand è stata sviluppata dalla squadra BID e non dentro Power Apps?**
   - *Risposta:* Perché durante la fiera la scansione ai varchi e agli stand deve essere istantanea da smartphone/tablet, registrare l'orario ufficiale del server senza dipendere dall'orologio del dispositivo e funzionare senza richiedere licenze Power Apps a ogni operatore di stand.
5. **Perché nel report Power BI il costo per contatto 2025 è 396,28 € invece di 400,56 €?**
   - *Risposta:* Perché dal 26/11 un contatto si conta una volta per indirizzo e per espositore (`V020`): i contatti sono 1.684 e non più 1.666 persone diverse, e il costo per contatto è 667.335,95 € / 1.684 = **396,28 €**. L'imponibile è lo stesso (contratti firmati degli stand con dati). È la risposta del cliente del 26/11 (`2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).
6. **Che differenza c'è tra visitatori unici (49.441), presenze (54.619) e il picco stimato alle 13:30 (~19.200)?**
   - *Risposta:* Sono tre metriche distinte e documentate in `riconciliazione-numeri.md`: i **visitatori unici** (`49.441`) sono le singole persone entrate almeno una volta; le **presenze** (`54.619`) sono tutti i passaggi validi ai varchi; il **picco alle 13:30** (`~19.200`) è una stima dell'affollamento contemporaneo basata su una permanenza media parametrica di **4 ore** (240 minuti), poiché i tornelli registrano gli ingressi e non le uscite.
7. **Cosa succede se un visitatore viene scansionato allo stand prima che il suo biglietto risulti caricato in biglietteria?**
   - *Risposta:* Allo stand la pagina risponde «registrata», ma la visita va in quarantena (`Q-API-02`, «da verificare») e **non conta** finché il biglietto non arriva con la biglietteria di fine giornata. Quello che conta subito è il **passaggio ai varchi**: con la migrazione `V020` una lettura accettata si conta anche se il biglietto non è ancora in elenco, per non rallentare l'operatività in fiera.
8. **Cosa succede se un espositore prova a modificare l'URL o a interrogare l'API per vedere le visite di un concorrente?**
   - *Risposta:* L'API ricava l'espositore dal login e ignora l'indirizzo: se `ESP9001` aggiunge il `codice_stand` di un altro stand vede comunque solo il suo (`P1-Z91`). Le chiamate che non sono sue (`/api/stand`, `/api/presenze`, `/api/contratti`) rispondono `403` e senza accesso `401`; provato il 2/12 su Azure (`prova-dopo.md`).
9. **Perché l'ambiente Azure Developer viene sospeso dal 15 dicembre e come continua a lavorare il cliente?**
   - *Risposta:* A scadere è l'ambiente Power Platform Developer (app, flussi, connector): sospeso dal 15/12 e eliminato dal 15/1/2027. API e database su Azure non sono toccati dalla sospensione. Dopo la consegna dell'11/12 sarà Factory Studios a valutare come usare il sistema. Il 26/11 il team ha indicato come strada l'esportazione della soluzione e la sua importazione in una sandbox ITS già esistente (opzione B); non la verifichiamo noi: dopo l'11/12 Factory Studios verifica come usare il sistema e se tenerlo.
10. **Che fine hanno fatto il Passaporto digitale e gli sconti progressivi per chi prenota più stand o rinnova?**
    - *Risposta:* Come deciso dal cliente nel SAL del 5/11, queste funzionalità non rientrano nel perimetro di questa consegna: sono proposte per il futuro, documentate nella scheda mockup **App del visitatore** e non realizzate.

---

## 5. Prove con il cronometro (da compilare dopo le esecuzioni)

*(Regola operativa: al termine di ogni prova avvisare nel gruppo del team affinché **Andrea Asselle** rimuova i record creati e **Vincenzo** azzeri il simulatore).*

| Prova | Data e fascia | Modalità | Tempo totale | Esito e note |
|---|---|---|---|---|
| **Prova 1** | 02/12/2026 (pomeriggio) | Ambiente completo (Azure + Power Platform + Power BI) | *Da registrare dopo la prova (target ≤ 15:00)* | Pianificata dopo chiusura M8 - T6, T7, T8 |
| **Prova 2** | 03/12/2026 (mattina) | **Piano B senza rete** (ambiente locale + Power BI Desktop + registrazioni MP4) | *Da registrare dopo la prova (target ≤ 15:00)* | Pianificata prima del merge finale di M8 - T10 |

---

## Cosa ho deciso

Ho strutturato il copione su **15 minuti esatti** (`5 + 5 + 4 + 1`) ancorando ogni passaggio ai numeri riconciliati del repository (`30.704,40 €`, `28.998,60 €`, `~19.200`, `1.005`, `70,8%`, `171 €/m²`, `396,28 €`, `18,90 €`), assegnando chiaramente i compiti pre-demo a **Vincenzo** (avvio simulatore 50 minuti prima e azzeramento) e **Andrea Asselle** (pulizia record dopo le prove) e includendo un **Piano B a due livelli** (locale + video MP4) per garantire la presentazione anche in totale assenza di rete.

## Cosa resta aperto

- **Esecuzione delle due prove cronometrate (2/12 pomeriggio e 3/12 mattina):** i tempi effettivi e le 3 registrazioni schermo MP4 del Piano B verranno inseriti nella tabella della Sezione 5 non appena completate le due prove sul sistema integrato dopo la chiusura di `M8 - T6`, `M8 - T7` e `M8 - T8`.
- **Relatori e `gestione.html`:** i relatori li ha scelti Firas il 2/12 sera (Babacar «Prima», Andrea Comin «Durante» e chiusura, Albert «Dopo»). Resta da decidere l'inclusione dal vivo della pagina `gestione.html` al minuto 4:00.
## Correzioni del 2/12

Firas Yousfi ha corretto il 2/12 i punti che non tornavano con le prove: stand 130 e non 88; «70 su 88» sono i rinnovi; il costo per contatto cambia per `V020` e non per `V018`; `codice_stand` è ignorato (`403` solo sulle chiamate non consentite); i minori e `famiglia`/`non indicata`; scansione su `P1-Z91`; porta 8080; stati degli stand; approvazione dal direttore in Gestione; acconto; licenze e ambiente dopo il 15/12; firewall e scelta della giornata nel cruscotto. L'elenco con i motivi è in `docs/decisioni/2026-12-02-raccolta-m8.md`. I tempi delle due prove con il cronometro restano da scrivere (sezione 5). I relatori del SAL sono Andrea Comin, Albert Buche Spinu e Babacar Sy (`speech-sal.md`), e nella scaletta qui sopra parlano così: Babacar «Prima», Andrea Comin «Durante» e chiusura, Albert «Dopo».
