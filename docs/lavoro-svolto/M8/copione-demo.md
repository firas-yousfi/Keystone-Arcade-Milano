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
   - **Vincenzo** deve avviare il simulatore **circa 50 minuti prima dell'inizio della demo** (con `origineDiProva = simulatore`), in modo che al minuto 6 (inizio fase *Durante*) il cruscotto dello staff mostri già la fascia delle **13:30** (~**19.200** presenze stimate e avviso soglia).
   - Al termine delle prove cronometrate e della demo del 4/12, **Vincenzo** azzera il simulatore.
2. **Pulizia dati di prova (a cura di Andrea Asselle):**
   - Dopo le due prove con il cronometro (2/12 e 3/12), scrivere nel gruppo del team che la prova è conclusa: **Andrea Asselle** rimuove i preventivi, i contratti e le letture creati durante le prove (non eseguire `npm run demo -- --togli`).
3. **Stato del database e dell'ambiente:**
   - Database PostgreSQL su Azure allineato alle migrazioni `V001`–`V021` (con `V018` per saturazione/ricavo su contratti firmati, `V019` per esclusione letture simulate dai KPI reali, `V020` per ingressi senza biglietto e contatti, `V021` per gestione).
   - Flusso Power Automate **Allerta soglia padiglione** attivo; flussi email non critici verificati.
4. **Account e schede browser già pronte prima di iniziare:**
   - **Scheda 1 — App Power Apps (Commerciale):** loggato come `demo.commerciale`.
   - **Scheda 2 — App Power Apps (Direttore Commerciale):** loggato come `demo.approvatore` (approvatore letto da Gestionale/listino).
   - **Scheda 3 — Cruscotto Staff & Pagina Scansione:** loggato come `demo.staff` + pagina scansione stand `P1-A12`.
   - **Scheda 4 — Portale Espositore:** due sessioni separate (`demo.espositore1` per `ESP9001` su stand `P1-Z91` e `demo.espositore2` per `ESP9002` su stand `P1-Z92`).
   - **Scheda 5 — Report Power BI:** aperto sulla pagina di confronto edizioni 2024–2025 e dettagli 2025.
   - **Scheda 6 — Pagina `gestione.html` (opzionale su richiesta di Firas):** loggato come `demo.amministrazione` per mostrare listino, utenti, disdetta e aliquote IVA.

---

## 2. Scaletta minuto per minuto (15 minuti totali)

*(Nota sull'assegnazione relatori: i ruoli parlanti sono ripartiti tra **Firas Yousfi**, **Babacar Sy** e **Andrea Asselle**, confermabili prima della prova generale del 2/12).*

| Minuto | Chi parla | Cosa si fa (azioni e clic) | Cosa si vede a schermo | Numero chiave |
|---|---|---|---|---|
| **0:00 – 1:00** *(Prima · 1/5)* | Firas Yousfi | Introduzione alla piattaforma end-to-end e apertura dell'app commerciale (`demo.commerciale`) sulla planimetria e listino stand. | Planimetria interattiva con stato stand (`libero`, `opzionato`, `venduto`) e anagrafica espositori. | **88** stand totali a listino |
| **1:00 – 2:00** *(Prima · 2/5)* | Andrea Asselle | Selezione dello stand **`P1-A07`** (`144 m²`, angolo, arredo base, allaccio 6 kW), creazione preventivo con **sconto 10%**. | Calcolo automatico listino (`34.116,00 €`), sconto 10%, imponibile (`30.704,40 €`), IVA a parte, validità 30 giorni; nasce direttamente in stato **`da firmare`** senza blocco approvazione. | **30.704,40 €** (imponibile scontato 10%) |
| **2:00 – 3:00** *(Prima · 3/5)* | Andrea Asselle | Creazione secondo preventivo con **sconto 15%** e clic su **`Chiedi approvazione`**; passaggio alla scheda del Direttore Commerciale (`demo.approvatore`) che approva con commento. | Il 15% porta l'imponibile a `28.998,60 €` e mette il preventivo **`in approvazione`**; con l'approvazione motivata passa a **`da firmare`**. | **28.998,60 €** (sconto **15%** > soglia 10%) |
| **3:00 – 4:00** *(Prima · 4/5)* | Andrea Asselle | Firma del contratto, registrazione dell'acconto (`18/11` / entro 15 gg dalla firma) e dimostrazione del flusso **Rinnovo 2027** su uno stand 2025. | Contratto **`firmato`**, stand **`venduto`**, stato **`acconto pagato`**; sul rinnovo 2027 il sistema verifica la prelazione fino al **31/03/2027** ed evita doppie assegnazioni (`409`). | Prelazione fino al **31/03/2027** |
| **4:00 – 5:00** *(Prima · 5/5)* | Babacar Sy | Apertura della **Coda anomalie** (`Correggi` / `Escludi`) e breve cenno alla pagina `gestione.html` (`demo.amministrazione`). | Elenco righe scartate in quarantena con motivo esplicito (`Q-BIG`, `Q-TOR`) senza alterare i file sorgente del cliente; in `gestione.html` gestione listino, utenti, IVA e stato `disdetto`. | **0** file sorgente modificati |
| **5:00 – 6:00** *(Durante · 1/5)* | Babacar Sy | Apertura del **Cruscotto Staff** (`demo.staff`) con il simulatore già portato da Vincenzo alle **13:30** di sabato 20/12. | Grafico affluenza oraria per padiglione con permanenza stimata di **4 ore** (regolabile 120–300 min) e avviso soglia **90%** sul cruscotto. | **~19.200** presenze stimate alle 13:30 |
| **6:00 – 7:30** *(Durante · 2/5)* | Babacar Sy | Controllo dei passaggi ai varchi e invio di una **lettura duplicata** dello stesso biglietto. | I passaggi validi aumentano le presenze in tempo reale; la seconda lettura dello stesso biglietto viene intercettata senza falsare i contatori. | **54.619** presenze 2025 (**49.441** visitatori unici) |
| **7:30 – 9:00** *(Durante · 3/5)* | Babacar Sy | Apertura della **Pagina di scansione** dello stand **`P1-A12`**, scansione di un biglietto valido e di un codice non ancora in biglietteria. | La visita viene registrata con l'ora del server; il codice non ancora in biglietteria conta subito e viene riconciliato la sera (fino a quarantena se resta senza biglietto). | **1.005** visite su stand **`P1-A12`** |
| **9:00 – 10:00** *(Durante · 4/5)* | Babacar Sy | Verifica della tutela dei minori (fasce `0-7`, `8-13`, `14-17`) e del blocco delle chiamate API non autorizzate. | Nessun dato personale o email associato ai biglietti minori (`trattato_come_minore = true`); `contatti_2025` isolati senza colonna `email`. | **100%** minori anonimizzati |
| **10:00 – 11:30** *(Dopo · 1/4)* | Firas Yousfi | Accesso al **Portale Espositore** come `demo.espositore1` (`ESP9001`, stand `P1-Z91`) e tentativo di accesso ai dati di `ESP9002` (`P1-Z92`). | `ESP9001` vede solo le proprie visite per giorno e ora (`1.102` visite) e stato `nessun dato` dove non ci sono passaggi; il tentativo su `ESP9002` fallisce con **`403`**. | **1.102** visite `P1-Z91` vs **729** `P1-Z92` (**`403`** blocco) |
| **11:30 – 13:00** *(Dopo · 2/4)* | Firas Yousfi | Apertura del **Report Power BI** sul confronto tra l'edizione 2024 e l'edizione 2025. | Indicatori comparativi 2024 vs 2025 calcolati sulle viste `kpi` da soli contratti firmati (`V018`). | Saturazione **70,8%** (vs 66,1%) · Ricavo **171 €/m²** (vs 159 €) |
| **13:00 – 14:00** *(Dopo · 3/4)* | Firas Yousfi | Analisi della scheda costi e ritorni commerciali dell'edizione 2025 in Power BI. | Contatti raccolti, costo per contatto e costo per visita calcolati sull'imponibile dei contratti firmati. | **396,28 €** costo/contatto (**1.684** contatti) · **18,90 €** costo/visita |
| **14:00 – 15:00** *(Chiusura · 1/1)* | Firas Yousfi | Sintesi finale di qualità del codice, sicurezza, collaborazione tra team e **proposte future** (non incluse nell'attuale rilascio). | Riepilogo architetturale e presentazione della scheda mockup **App del visitatore / Passaporto** e sconti progressivi come evoluzioni future per il 2027. | **70 su 88** stand venduti · **3** fasi integrate |

---

## 3. Piano B senza rete (continuità garantita)

Se durante la presentazione del 4 dicembre manca la connessione Internet, cade Azure o un connettore Power Platform non risponde, la demo prosegue **senza interruzioni** su due livelli:

1. **Livello 1 — Ambiente locale completo (se manca Internet ma il PC è operativo):**
   - **Database:** istanza PostgreSQL locale con lo stesso schema `V001`–`V021` e gli stessi dati di prova (`ESP9001`, `ESP9002`, dati 2024/2025).
   - **API e Pagine Web:** backend avviato in locale (`http://localhost:3000`) con Cruscotto Staff, Pagina di scansione stand `P1-A12`, Portale Espositore (`ESP9001` / `ESP9002`) e Pagina `gestione.html` perfettamente funzionanti offline.
   - **Power BI Desktop:** file `.pbix` aperto in locale con i dati già importati dalle viste `kpi`, così tutti i grafici (saturazione `70,8%`, ricavo `171 €/m²`, picco `~19.200`, costo per contatto `396,28 €`) sono navigabili e filtrabili dal vivo senza rete.
2. **Livello 2 — Registrazioni dello schermo (se un servizio cloud come Power Apps / Power Automate non è raggiungibile):**
   - Durante le due prove cronometrate del **2/12 pomeriggio** e **3/12 mattina** vengono registrati **3 video brevi (MP4)** salvati in locale sul PC di presentazione:
     - `01-prima-preventivo-approvazione.mp4`: creazione preventivo `P1-A07` (`30.704,40 €`), preventivo al 15% (`28.998,60 €`), approvazione del Direttore Commerciale, firma contratto, acconto e rinnovo 2027.
     - `02-durante-cruscotto-scansione.mp4`: avanzamento simulatore alle 13:30 (`~19.200` presenze), blocco doppia lettura varco e scansione stand `P1-A12` (`1.005` visite).
     - `03-dopo-portale-isolamento-bi.mp4`: accesso `ESP9001`, tentativo bloccato (`403`) su `ESP9002` e navigazione report Power BI (`70,8%`, `171 €/m²`, `396,28 €`).

---

## 4. Le 10 domande più probabili (cliente e docente) e risposte

1. **Perché avete scelto l'architettura «Strada A» invece di rifare tutto da zero o usare solo fogli Excel?**
   - *Risposta:* La Strada A unisce un database PostgreSQL centralizzato (con regole di qualità e vincoli di integrità) a Power Apps, Power Automate e Power BI già presenti nell'ecosistema Microsoft del cliente, garantendo tempi rapidi di consegna, costi contenuti e manutenibilità anche dopo il 15 dicembre.
2. **Come gestite le licenze Microsoft (Power Apps, Power Automate, Power BI) per gli utenti del cliente?**
   - *Risposta:* L'operatività interna (commerciale, direttore commerciale, amministrazione) utilizza le licenze Microsoft aziendali già in dotazione per l'app e i flussi, mentre gli **espositori** e lo **staff ai varchi/stand** accedono tramite portale web e API dedicate senza richiedere licenze Power Platform individuali per centinaia di utenti esterni.
3. **Come garantite che i dati dei minori (14–17 anni) e i contatti del 2025 siano protetti?**
   - *Risposta:* Nel database (`V003__pulito.sql`) i vincoli `ck_biglietto_minore` e `ck_biglietto_adulto` impongono `trattato_come_minore = true` per tutte le fasce `0-7`, `8-13`, `14-17`, `famiglia` e `non indicata`, vietando l'associazione di dati personali. Inoltre, `grezzo.contatti_2025` e `pulito.contatto` non hanno colonna `email` e i minori restano confinati in quarantena senza mai essere esposti agli espositori.
4. **Perché la pagina di scansione dello stand è stata sviluppata dalla squadra BID e non dentro Power Apps?**
   - *Risposta:* Perché durante la fiera la scansione ai varchi e agli stand deve essere istantanea da smartphone/tablet, registrare l'orario ufficiale del server senza dipendere dall'orologio del dispositivo e funzionare senza richiedere licenze Power Apps a ogni operatore di stand.
5. **Perché nel report Power BI il costo per contatto 2025 è 396,28 € invece di 400,56 €?**
   - *Risposta:* Come concordato con il cliente il 26/11, il costo per contatto (`396,28 €` su `1.684` contatti) è calcolato sull'imponibile dei soli contratti effettivamente firmati (`V018`), escludendo contratti annullati o bozze non firmate.
6. **Che differenza c'è tra visitatori unici (49.441), presenze (54.619) e il picco stimato alle 13:30 (~19.200)?**
   - *Risposta:* Sono tre metriche distinte e documentate in `riconciliazione-numeri.md`: i **visitatori unici** (`49.441`) sono le singole persone entrate almeno una volta; le **presenze** (`54.619`) sono tutti i passaggi validi ai varchi; il **picco alle 13:30** (`~19.200`) è una stima dell'affollamento contemporaneo basata su una permanenza media parametrica di **4 ore** (240 minuti), poiché i tornelli registrano gli ingressi e non le uscite.
7. **Cosa succede se un visitatore viene scansionato allo stand prima che il suo biglietto risulti caricato in biglietteria?**
   - *Risposta:* Con la migrazione `V020` il passaggio viene comunque accettato e conteggiato subito per non rallentare l'operatività in fiera; la sera, al caricamento completo della biglietteria, il sistema riconcilia il codice e sposta in quarantena solo eventuali codici rimasti privi di biglietto valido.
8. **Cosa succede se un espositore prova a modificare l'URL o a interrogare l'API per vedere le visite di un concorrente?**
   - *Risposta:* L'API filtra ogni richiesta sull'identità autenticata (`X-Utente-Email` / sessione): come verificato nelle prove di isolamento (`M8 - T5`), un espositore (`ESP9001`) vede esclusivamente il proprio stand (`P1-Z91`) e qualsiasi tentativo verso un altro espositore (`ESP9002`) o senza sessione restituisce `401` o `403`.
9. **Perché l'ambiente Azure Developer viene sospeso dal 15 dicembre e come continua a lavorare il cliente?**
   - *Risposta:* L'ambiente Developer è l'ambiente temporaneo di sviluppo e collaudo fino al 15 dicembre; per l'esercizio definitivo dell'edizione 18–20 dicembre il sistema viene esportato e consegnato nell'ambiente di produzione/sandbox indicato dal cliente (opzione B concordata il 26/11).
10. **Che fine hanno fatto il Passaporto digitale e gli sconti progressivi per chi prenota più stand o rinnova?**
    - *Risposta:* Come deciso dal cliente nel SAL del 5/11, queste funzionalità non rientrano nel perimetro di questa prima consegna: sono state documentate e inserite nella scheda mockup **App del visitatore** come proposte evolutive pronte da attivare per l'edizione 2027.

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
- **Conferma finale dell'ordine dei relatori:** Firas Yousfi e Andrea Asselle confermeranno durante la prova del 2/12 l'eventuale scambio dei minuti parlati e l'inclusione dal vivo della pagina `gestione.html` al minuto 4:00.
