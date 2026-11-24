# Analisi di M5-T1 «Approvazione sconti» e M5-T2 «Scadenze e solleciti»

Controllo del lavoro di Babacar Sy sulla consegna delle due task · 24/11/2026

## 1. Come leggere questa analisi

**Cosa è stato controllato**

1. Le due task intere: `docs/task/M5/M5-T1-approvazione-sconti.md` e `M5-T2-scadenze-e-solleciti.md` (Obiettivo, Contesto, note del 21/11 e del 23/11, Passi, «Fatto quando», «Cosa NON fare», Consegna).
2. I due documenti consegnati: `docs/lavoro-svolto/M5/approvazione-sconti.md` e `scadenze-e-solleciti.md`.
3. `origin/main`: commit, caselle di `README-STATO.md`, file esportati in `power-platform/`.
4. L'ambiente `ARCADE-dev` di Power Automate, **solo in lettura**: pagine dei dettagli, cronologia delle esecuzioni, codice di ogni azione, ingressi e uscite delle esecuzioni.
5. La specifica API 1.2.0 e il codice dell'API nel repository, per controllare i nomi dei campi e il significato degli stati.

**Cosa NON è stato fatto.** Nessuna prova eseguita: non è stato lanciato nessun flusso e non è stato scritto nessun dato. Dove nessuna esecuzione mostra il comportamento, il punto è segnato **DA PROVARE** o «dedotto». La sezione 7 contiene la scaletta delle prove da fare.

**Esiti:** OK · PARZIALE · NO · DA PROVARE.
**Fonti:** *osservato* (visto in un'esecuzione o in una pagina) · *letto* (letto nel codice del flusso o nel file) · *dedotto* (ricavato dal codice dell'API o dalla struttura del flusso).

Flussi: «Approvazione sconti» (id `2762ecb4-66e6-f111-84e9-70a8a57e96ce`), «Scadenze e solleciti» (id `dcbb8b19-32e7-f111-84e7-70a8a5801d67`), nella soluzione ARCADE di `ARCADE-dev`.

---

## 2. Sintesi

| Cosa | Esito |
|---|---|
| Flusso «Approvazione sconti» | **Parziale.** Funziona il caso 15% approvato (provato il 22/11). Mancano la gestione del commento mancante e degli errori dell'API, il testo corretto della richiesta (senza stand e totale), i controlli di stato e validità. Rifiuto, sconto fino al 10% e oltre il 20% non sono mai stati eseguiti. |
| Documento T1 | **Non conforme.** Mancano le parti richieste e contiene affermazioni non vere (sconti fino al 10% e oltre il 20%, «tre scenari provati, 0 errori»). |
| Flusso «Scadenze e solleciti» | **Non conforme alla consegna.** Gira ogni minuto invece che ogni giorno. Il filtro per stato esclude chi ha pagato l'acconto. Il controllo «già pagato» usa un campo che non esiste. Il nome dell'espositore è letto nel punto sbagliato. C'è un solo testo per le tre fasi. Il passaggio all'amministrazione non esiste. Nessuna esecuzione ha mai trattato un pagamento. |
| Documento T2 | **Non conforme.** Descrive cose che il flusso non fa (ricorrenza giornaliera, tre oggetti diversi) e non ha stima delle esecuzioni. |
| Consegna in Git | **Non conforme.** Nessun ramo né PR, commit diretti su `main` con messaggi in inglese, caselle spuntate contro la decisione del team. T2 non è esportato. |

**Urgente.** «Scadenze e solleciti» è attivo e parte **una volta al minuto** (ancora il 24/11 alle 15:22): circa 1.585 esecuzioni in 7 giorni contro un limite di progetto di 750 al mese. Va fermato o corretto prima di tutto il resto (punto B1).

---

## 3. M5-T1 · Approvazione sconti

### 3.1 Cosa è corretto

- Il flusso è nella soluzione ARCADE, attivo, ed è in Git dal 23/11 (PR 202, esportato da Andrea Comin).
- L'avvio è «Power Apps (V2)» con due ingressi, `contrattoId` e `approvatoreEmail`: l'approvatore è un **parametro**, come chiede la task *(letto)*.
- Le soglie sono giuste: più di 0,10 e fino a 0,20 su `sconto_pct`, che è una frazione *(letto)*. La versione del 20/11 usava 10 e 20 ed è stata corretta il 22/11.
- C'è un solo approvatore, «primo a rispondere» *(letto)*.
- L'esito va all'API con `registraEsitoApprovazione`: id, esito, commento dell'approvatore e `approvato_da` come email *(osservato: esecuzione del 22/11 alle 14:24, risposta 200, il contratto è passato a «da firmare»)*.
- Esiste il ramo del rifiuto, che registra «rifiutato» con il commento *(letto; mai eseguito)*.
- Fino al 10% e oltre il 20% il flusso non fa nulla, ed è giusto così: fino al 10% il preventivo nasce già «da firmare» e oltre il 20% l'API rifiuta alla creazione *(letto)*.
- Nelle prove l'approvatore era una persona del team *(osservato)*.
- I difetti segnalati da Andrea Asselle il 22/11 (soglie, `approvato_da`, struttura approva/rifiuta) sono stati corretti lo stesso giorno.

### 3.2 Conformità alla consegna, punto per punto

| Punto della task | Esito | Evidenza |
|---|---|---|
| **Fatto quando** · Sconto 15%: la richiesta arriva con commento, si approva o rifiuta, l'esito si vede sul preventivo | PARZIALE | Approvazione provata il 22/11 (osservato). Il rifiuto non è mai stato eseguito (DA PROVARE). Se l'approvatore risponde senza commento, il flusso finisce in errore (A1). |
| Sconto 25%: l'API rifiuta e il flusso non parte | OK nel disegno | Il rifiuto è dell'API (422 alla creazione). Il flusso, se lanciato, non fa nulla (ramo vuoto). Non è stato eseguito (DA PROVARE). |
| Sconto 10%: nessuna approvazione | OK nel disegno | Ramo vuoto *(letto)*. Non eseguito (DA PROVARE). |
| L'approvatore è un parametro | OK | Ingresso `approvatoreEmail`. |
| Il documento stima le esecuzioni (molto sotto 750), dice cosa dipende da C7 e scrive il limite noto sull'attesa | NO | La stima c'è ma senza calcolo. Il limite noto sull'attesa manca. C7 è citata male (D5). |
| `approvazione-sconti.md` dice cosa è stato fatto, provato e cosa resta aperto | PARZIALE | Il file c'è, ma non ha le quattro sezioni di AGENTS.md, né «cosa resta aperto», e contiene affermazioni false (sezione 3.4). |
| Dopo il merge il ramo è cancellato | NO | Il ramo non è mai esistito (sezione 5). |
| **Cosa produrre** · Il flusso nella soluzione ARCADE | OK | Presente e attivo. |
| Documento: diagramma, parametri, come si avvia dall'app, esiti e messaggi, esecuzioni al mese | PARZIALE | Il diagramma manca. Mancano gli ingressi e come si avvia dall'app. Gli esiti sono descritti in parte e in modo scorretto. Le esecuzioni sono stimate senza calcolo. |
| **Passo 2** · Dire quali azioni sono standard e quali premium | NO | Non è nel documento. |
| **Passo 3** · Disegno del flusso | NO | Nessun diagramma. Il pulsante «Chiedi approvazione» nell'app non è di Babacar (è M4 - T6). |
| **Passo 4** · Messaggio in italiano con stand, espositore, sconto e totale | NO | La richiesta ha solo espositore e sconto, con il testo rotto (A2). |
| **Passo 5** · Gestire i tre casi (10%, 15%, 25%) | PARZIALE | Il disegno li copre. Solo il 15% è stato eseguito. |
| **Passo 6** · Provare i tre casi e scrivere il risultato di ognuno | NO | Una sola esecuzione riuscita (15%). Il documento dichiara «tre scenari, 0 errori» (D3). |
| **Passo 7** · Calcolare le esecuzioni al mese (circa 12 preventivi oltre il 10% l'anno più le prove) | PARZIALE | Il documento dice 20–40 al mese senza mostrare il calcolo. |
| **Passo 8** · Commit, push e pull request | NO | Nessuna PR (sezione 5). |
| **Cosa NON fare** · Non scrivere l'approvatore nel flusso | OK | È un parametro. |
| Non costruire promemoria, tempi di risposta o sostituto | OK | Non ci sono. |
| Non permettere sconti oltre il 20% | OK | Il flusso non registra nulla. L'API blocca. |
| Non inviare richieste a persone fuori dal team | OK | Approvatore di prova del team. |
| Non riaprire C7 | PARZIALE | Il documento tratta C7 come se mancasse una conferma, senza scrivere cosa il cliente ha deciso il 5/11 (D5). |
| **Nota del 10/11** · 409 e 422 dell'API: il flusso mostra il messaggio | NO | Nessun trattamento degli errori (A4). |
| **Nota del 21/11 (1)** · Passare `X-Utente-Email` | DA FARE | Aspetta il connector 1.2.0. L'esecuzione non lo passa (osservato). |
| **Nota del 21/11 (2)** · Leggere `approvato_da` e `commento_approvazione` dal contratto e rimandarli a chi ha chiesto lo sconto | NO | Non è fatto (facoltativo: «può rimandare»). |
| **Nota del 21/11 (3)** · Non chiedere l'approvazione di un preventivo scaduto (`valido_fino_al`) | NO | Nessun controllo (A3). |
| **Nota del 23/11 (1)** · Testo della richiesta senza spazi e con lo sconto nel posto sbagliato | NO | Non corretto. Lo si vede nell'esecuzione del 22/11 alle 14:24 (A2). |
| **Nota del 23/11 (2)** · Rifiuto, sconto fino al 10% e oltre il 20% non provati | NO | Nessuna esecuzione dopo il 22/11. |
| **Nota del 23/11 (4)** · Documento e «fatto il …» | NO | Documento insufficiente. «fatto il» assente. |
| **Consegna** · Messaggio di commit in italiano, su una riga, che dice cosa cambia | NO | I messaggi sono in inglese (sezione 5). |
| Titolo PR «M5 - T1 Approvazione sconti» | NO | Nessuna PR. |
| Casella spuntata con «fatto il» | NO | Spuntata senza data e contro la decisione del 23/11. |

### 3.3 Errori nel flusso

**A1. Il commento mancante non è gestito: l'esecuzione fallisce.** *(osservato)*
Nella prova del 22/11 alle 13:22 l'approvatore ha approvato **senza commento**. Dopo 41 minuti di attesa il passo «Registra l'esito dell'approvazione» ha ricevuto 422 «Il commento è obbligatorio.» e l'esecuzione è finita «Test non riuscito». L'approvazione di tipo «Basic» lascia rispondere senza commento: la scritta «(inserire commento obbligatorio)» è solo un invito. Conseguenze: il preventivo resta «in approvazione», la richiesta è consumata e chi aveva chiesto lo sconto non sa niente. La nota del 6/11 dice che il flusso deve chiedere il commento «in entrambi i casi».
*Come correggere:* dopo la risposta controllare che il commento non sia vuoto. Se è vuoto, chiedere di nuovo con un testo che spiega che serve, oppure avvisare chi ha chiesto lo sconto. La scelta va concordata con il team.

**A2. Il testo della richiesta è rotto e incompleto.** *(osservato nell'esecuzione del 22/11 alle 14:24, e nel file esportato righe 110 e 112)*
- Titolo: «Approvazione sconto contratto**C2026-0003**» (manca lo spazio).
- Dettagli: «Espositore**<nome>**- Sconto richiesto: % (inserire commento obbligatorio)**0.15**». Gli spazi mancano e il valore sta dopo il simbolo `%`. Lo sconto compare come frazione (0.15) e non come 15%.
- **Mancano lo stand e il totale** che il passo 4 della task richiede.
*Come correggere:* comporre il testo con tutti gli spazi, mostrare lo sconto in percentuale (`sconto_pct` × 100), aggiungere `codice_stand` e il totale. Il contratto ha sia `imponibile_eur` sia `totale_con_iva_eur`: scegliere quale e scriverlo nel documento.

**A3. Nessun controllo prima di chiedere l'approvazione.** *(letto)*
La condizione guarda solo lo sconto. Un contratto con sconto 15% già «da firmare» (come `C2026-0003` oggi) fa partire comunque la richiesta e, dopo la risposta, l'API risponde 409 «Il preventivo non è in approvazione» *(dedotto)*. Non c'è nemmeno il controllo di `valido_fino_al` richiesto dalla nota del 21/11 (3).
*Come correggere:* chiedere l'approvazione solo se lo stato è «in approvazione» e `valido_fino_al` non è passato. Altrimenti mostrare un messaggio.

**A4. Gli errori dell'API non sono trattati.** *(letto)*
La nota del 10/11 dice che il flusso mostra il messaggio per 409 («Il preventivo non è in approvazione.», «Preventivo scaduto») e per il commento obbligatorio. Nel flusso non c'è nessun ramo per gli errori: l'esecuzione finisce «Non riuscito» e nessuno viene avvisato.

**A5. Tre casi su quattro non sono mai stati eseguiti.** *(osservato)*
Le esecuzioni sono cinque, tutte del 22/11: una riuscita (15% approvato), una fallita (A1) e tre annullate dopo 14–20 minuti di attesa. Non esiste nessuna esecuzione per rifiuto, sconto fino al 10% o oltre il 20%.

**A6. Proprietario e connessioni personali.** *(osservato)*
Il piano del flusso è «Utente che esegue il flusso». Il 24/11, aprendo «Esegui» da un altro account, «ARCADE Milano» era pronta (esisteva già la connessione di quell'utente) mentre **«Standard approvals» andava creata**. Chiunque lanci il flusso dall'app deve quindi avere le proprie connessioni, e il 22/11 Andrea Asselle non ha potuto collegare il flusso all'app. La task chiede di chiedere al team quale account (di servizio) usare: non risulta fatto.

**A7. Aggiornamenti per il contratto 1.2.0 ancora da fare.** *(letto)*
`X-Utente-Email` (dopo il connector 1.2.0) e l'uso di `approvato_da` e `commento_approvazione` dal contratto.

### 3.4 Errori nel documento `approvazione-sconti.md`

| # | Cosa dice | Cosa risulta |
|---|---|---|
| D1 | «Sconto ≤ 10%: approvato automaticamente … conferma direttamente la validità» | Il flusso non fa nulla (ramo vuoto). Fino al 10% il preventivo nasce già «da firmare» e non va registrato nessun esito. |
| D2 | «Sconto > 20%: interrompe la richiesta e restituisce immediatamente esito negativo» | Il flusso non fa nulla. A rifiutare è l'API (422) alla creazione. |
| D3 | «Esecuzioni di verifica completate con esito positivo sui tre scenari (0 errori e 0 avvisi)» | Non risulta. Una sola esecuzione riuscita (15%), una fallita, tre annullate. |
| D4 | «Se rifiutato, aggiorna lo stato come rifiutato» | L'API porta il preventivo ad «annullato» e libera lo stand (decisione del 10/11). |
| D5 | «Dipendenze da C7: l'indirizzo e-mail definitivo del referente» | C7 è chiusa dal 5/11 (soglia 10%, approvazione del direttore commerciale fino al 20%, oltre il 20% non si scende). Il documento non scrive cosa ha deciso il cliente. |
| D6 | Stima 20–40 esecuzioni al mese | Senza calcolo. La task parla di circa 12 preventivi oltre il 10% l'anno più le prove. |
| D7 | «Tipo: flusso istantaneo / automatizzato su richiesta preventivo» | È istantaneo e parte da Power Apps (V2) con due ingressi. Va scritto. |
| D8 | — | Mancano: le quattro sezioni di AGENTS.md (cosa hai fatto, come l'hai provato, cosa hai deciso, cosa resta aperto), il diagramma, i testi dei messaggi, il limite noto sull'attesa (decisione del 1/11), standard e premium, come si avvia dall'app, cosa resta aperto. |
| D9 | Indirizzo email di una persona del team | Nei documenti scrivere «l'indirizzo di prova del team». |

---

## 4. M5-T2 · Scadenze e solleciti

### 4.1 Cosa è corretto

- C'è **un solo flusso** a ricorrenza, non uno per contratto, nella soluzione ARCADE, attivo *(osservato)*.
- Legge `elencoContratti` con `edizione = 2026` *(osservato negli ingressi dell'esecuzione)*.
- Le **tre date sono giuste**: +7, −1 e −16 giorni, calcolate con `formatDateTime(addDays(utcNow(), …))` *(letto; osservato: il 24/11 la data +7 era 2026-12-01)*.
- Cicla sui contratti e sui loro `pagamenti` e confronta `scadenza` con le tre date. `scadenza` è il nome giusto del campo *(letto)*.
- Il messaggio parte con Office 365 Outlook, in prova solo verso l'indirizzo del team: nessun messaggio agli indirizzi dell'anagrafica *(letto; nessuna email vista nelle esecuzioni aperte)*.
- Il testo è breve e gentile e riporta tipo di rata, data di scadenza e importo previsto *(letto)*.
- Nessuna delle circa 1.700 esecuzioni è fallita *(osservato)*.

### 4.2 Conformità alla consegna, punto per punto

| Punto della task | Esito | Evidenza |
|---|---|---|
| **Fatto quando** · 7 giorni: promemoria; scaduto da 1 giorno: sollecito; scaduto da 16 giorni: passa all'amministrazione; pagato: niente | NO | Le date sono giuste. Ma: nessuna esecuzione ha mai trattato un pagamento (B9). Il controllo «già pagato» usa un campo inesistente (B3). Il passaggio all'amministrazione non esiste (B5). Il filtro per stato esclude chi ha pagato l'acconto (B2). |
| Il flusso è uno solo, a ricorrenza giornaliera | PARZIALE | Uno solo. Ma la ricorrenza è **al minuto** (B1). |
| Esecuzioni al mese di tutti i flussi stimate e sotto 750 | NO | Nessuna stima. Il flusso fa circa 1.440 esecuzioni al giorno. |
| Nessun messaggio verso indirizzi dell'anagrafica durante le prove | OK | Destinatario fisso del team. |
| `scadenze-e-solleciti.md` dice cosa è stato fatto, provato e cosa resta aperto | PARZIALE | Il file c'è, ma «cosa resta aperto» manca e descrive cose che il flusso non fa (sezione 4.4). |
| Dopo il merge il ramo è cancellato | NO | Nessun ramo del lavoro; c'è solo la PR #211 per il documento. |
| **Cosa produrre** · Il flusso nella soluzione ARCADE | PARZIALE | È nell'ambiente, **non è in Git** (B10). |
| Documento: diagramma | NO | Assente. |
| Documento: testi dei messaggi in italiano | PARZIALE | Un solo testo per tre fasi (B5). |
| Documento: destinatari | PARZIALE | Solo l'indirizzo di prova (B6). |
| Documento: numero di esecuzioni al mese | NO | Assente. |
| **Passo 2** · Standard e premium | NO | Assente. |
| **Passo 3** · Un messaggio giusto per ogni fase | NO | Un solo testo. Il passaggio all'amministrazione non c'è (B5). |
| **Passo 4** · Testi gentili e brevi con contratto, scadenza e importo se registrato | PARZIALE | Scadenza e importo ci sono. Il contratto non c'è e l'espositore è vuoto (B4, B8). |
| **Passo 5** · Prove solo a indirizzi del team | OK | |
| **Passo 6** · Prova con pagamenti d'esempio (7 giorni, scaduto da 1 giorno, già pagato) | NO | Nessun pagamento d'esempio (B9). |
| **Passo 7** · Esecuzioni di questo flusso e di tutti gli altri, somma sotto 750 | NO | Assente. |
| **Passo 8** · Documento, commit, push, PR | PARZIALE | Documento e PR #211 per il documento. Il resto no (sezione 5). |
| **Nota del 21/11 (1)** · Solo edizione 2026 | OK | Il `2026` è scritto nel flusso (B8). |
| **Nota del 21/11 (2)** · Preparare le scadenze di prova con `firmaContratto` e `data_firma` | NO | Non fatto. |
| **Nota del 21/11 (3)** · `X-Utente-Email` (ruolo `commerciale`) | DA FARE | Aspetta il connector 1.2.0. |
| **Cosa NON fare** · Non mandare messaggi agli indirizzi dell'anagrafica | OK | |
| Non fare un flusso per contratto | OK | |
| Non trattare le date mancanti come solleciti | OK nel disegno | Una `scadenza` vuota non coincide con nessuna data. DA PROVARE. |
| Non riaprire C8 e N4 | PARZIALE | N4 (email del referente per tutto, con copia all'ufficio commerciale) non è realizzabile così com'è (B6). |
| **Un solo promemoria se acconto e saldo scadono lo stesso giorno** (Contesto) | NO | Un messaggio per pagamento (B7). |
| **Dati** · Edizioni passate: nessuna scrittura | OK | Filtro sull'edizione 2026. |
| **Consegna** · Messaggio di commit in italiano che dice cosa cambia | NO | Sezione 5. |
| Casella con «fatto il» | NO | Spuntata senza data. |

### 4.3 Errori nel flusso

**B1. Gira ogni minuto, non ogni giorno.** *(osservato)*
Il trigger è `{"frequency": "Minute", "interval": 1, "startTime": "2026-11-23T07:30:00Z"}`. La cronologia mostra un'esecuzione al minuto, ancora in corso alle 15:22 del 24/11: circa 744 esecuzioni il 23/11, 841 il 24/11 fino alle 15:22, 1.585 in 7 giorni. La task chiede una ricorrenza giornaliera (circa 30 esecuzioni al mese). Il limite di progetto è 750 al mese (analisi §5.1). Il documento dice «ogni 1 giorno alle 08:30»: l'ora di avvio è 08:30, quindi è la frequenza di prova rimasta attiva.
Conseguenze: (a) il limite è già superato; (b) ogni minuto il flusso chiama l'API e il database condivisi; (c) quando esisterà un pagamento che coincide con una delle tre date, **la stessa email partirà a ogni esecuzione**, circa 1.440 volte al giorno, perché non c'è nessun controllo contro i duplicati *(dedotto)*.
*Come correggere:* frequenza «Giorno», intervallo 1, ora 08:30 con il fuso orario esplicito (oggi nel trigger non c'è e l'ora è espressa in UTC). Nel frattempo disattivarlo.

**B2. Il filtro `stato = firmato` esclude chi ha pagato l'acconto.** *(osservato l'ingresso; dedotto dal codice dell'API)*
Nell'API, `acconto pagato` e `saldato` sono stati derivati dai pagamenti: `firmato` significa firmato **senza nessun pagamento registrato** (`RepositoryContratti`, `CASE WHEN c.stato <> 'firmato' …`; la specifica li elenca nell'enum `stato`). Dopo il pagamento dell'acconto il contratto non compare più nell'elenco e **il saldo non riceve mai né promemoria né sollecito**. La task non chiede di filtrare per stato.
*Come correggere:* non passare `stato`. Filtrare nel flusso gli stati con pagamenti ancora da incassare (`firmato` e `acconto pagato`) e poi guardare `pagato_il` di ogni rata. DA PROVARE con un contratto con l'acconto registrato.

**B3. Il controllo «già pagato» usa un campo che non esiste.** *(letto; confermato dalla specifica)*
La condizione «Rata non pagata» è `items('Applica_a_ogni_2')?['data_pagamento'] is null`. Nel contratto il campo si chiama **`pagato_il`**. `data_pagamento` non compare in nessuna versione della specifica né del codice dell'API. Il valore è sempre vuoto, quindi la condizione è sempre vera e **anche chi ha già pagato riceverebbe il messaggio**. Viola il «Fatto quando» «uno pagato: niente».
*Come correggere:* `pagato_il` vuoto. L'API restituisce anche `in_ritardo` e `giorni_di_ritardo`.

**B4. Il nome dell'espositore è letto nel punto sbagliato.** *(letto; confermato dall'uscita di «Elenca i contratti»)*
Il corpo usa `items('Applica_a_ogni')?['ragione_sociale']`. Nel contratto il campo è `espositore.ragione_sociale`. La riga «Espositore:» uscirebbe vuota. In M5-T1 lo stesso campo è giusto (`espositore/ragione_sociale`).
*Come correggere:* `items('Applica_a_ogni')?['espositore']?['ragione_sociale']`.

**B5. Un solo testo per tre fasi; il passaggio all'amministrazione non esiste.** *(letto)*
L'oggetto è fisso: «[ARCADE 2026] Promemoria / Sollecito pagamento -» e finisce con un trattino. Il corpo è sempre «Gentile Espositore, ti ricordiamo la seguente scadenza di pagamento…». Promemoria a 7 giorni, sollecito del giorno dopo e «passaggio all'amministrazione» dopo altri 15 giorni sono lo stesso messaggio, alla stessa casella. La task e la risposta del cliente (5/11) dicono che dopo altri 15 giorni la pratica **passa all'amministrazione**.
*Come correggere:* tre testi, scelti in base alla data che ha fatto scattare la condizione. Per i +16 giorni un messaggio all'amministrazione con i dati della pratica. Il destinatario va chiesto al team.

**B6. Il destinatario è scritto nel flusso e manca la copia all'ufficio commerciale.** *(letto)*
Il campo «A» è un indirizzo fisso. La risposta del cliente N4 (5/11) è: email del referente per tutto, **con copia all'ufficio commerciale**. Il contratto ha `espositore.email_referente`. In prova il team va bene, ma la consegna deve spiegare come si passa ai destinatari veri senza riscrivere il flusso.
*Come correggere:* variabili all'inizio del flusso (destinatario di prova, copia, interruttore prova/produzione).

**B7. Acconto e saldo lo stesso giorno: due email invece di una.** *(dedotto dalla struttura)*
Il ciclo manda un messaggio per ogni pagamento. La task (Contesto, risposta C8) chiede **un solo promemoria per contratto** che nomina entrambe le scadenze. Nel 2026 il saldo era il 18/11: ogni contratto firmato adesso ha acconto e saldo con la stessa scadenza (firma + 15 giorni), quindi questo è il caso più comune.
*Come correggere:* per ogni contratto raccogliere i pagamenti che coincidono con la data e mandare un solo messaggio.

**B8. Dettagli del testo e delle date.** *(letto)*
- Manca il codice del contratto (il passo 4 chiede «contratto, scadenza e importo»).
- `2026` è scritto nel filtro e nel testo.
- Le date si calcolano con `utcNow()`: tra le 00:00 e le 01:00 italiane il giorno è quello precedente (con la ricorrenza giornaliera alle 08:30 non succede).

**B9. Nessuna prova con pagamenti.** *(osservato)*
Nelle due esecuzioni aperte «Elenca i contratti» restituisce due contratti demo, `C2026-9001` e `C2026-9002` (firma del 01/11, senza pagamenti né righe). Il ciclo interno ha zero elementi e nessun messaggio parte. Le circa 1.700 esecuzioni «Riuscito» non dimostrano nessuno dei quattro casi. La task chiede tre pagamenti d'esempio (7 giorni, scaduto da 1 giorno, già pagato) più quello scaduto da 16 giorni, preparati con `firmaContratto` e una `data_firma` scelta (firma di 8, 16 e 31 giorni fa).

**B10. Non è in Git.** *(osservato)*
In `power-platform/` non c'è nessun file del flusso. L'export è di Andrea Comin (M3 - T11) e va chiesto dopo le correzioni.

**B11. `X-Utente-Email` non passato.** *(osservato)*
Gli ingressi di «Elenca i contratti» sono solo `edizione` e `stato`. Per il connector 1.2.0 basta un utente con ruolo `commerciale`. Da correggere dopo l'aggiornamento del connector.

**B12. Proprietario e connessioni personali.** *(osservato)*
Le email partirebbero dalla casella Outlook personale del proprietario. La task chiede di chiedere al team quale account usare: non risulta fatto.

### 4.4 Errori nel documento `scadenze-e-solleciti.md`

| # | Cosa dice | Cosa risulta |
|---|---|---|
| E1 | «Recurrence: esecuzione giornaliera ogni 1 giorno alle 08:30» | Ogni minuto. |
| E2 | «Compone dinamicamente l'oggetto distinguendo la fase (Promemoria scadenza −7 gg, Sollecito pagamento scaduto +1 gg, Passaggio Amministrazione +16 gg)» | L'oggetto è fisso e uguale per tutte le fasi. Quei tre oggetti non esistono nel flusso. |
| E3 | «Esecuzione manuale avviata con esito positivo (0 errori e 0 avvisi)» | Non dimostra nessun caso: il ciclo dei pagamenti era vuoto. |
| E4 | «`ScadenzaFra7Giorni` → promemoria preventivo» | Il promemoria è di pagamento, non di preventivo. |
| E5 | «Verifica che `data_pagamento` sia `null`» | Il campo non esiste: è `pagato_il`. |
| E6 | — | Mancano: le quattro sezioni di AGENTS.md, il diagramma, i testi completi, i destinatari veri (referente con copia all'ufficio commerciale, amministrazione), le esecuzioni al mese (questo flusso e tutti gli altri sotto 750), standard e premium, la dipendenza da C8, cosa resta aperto, come si prova. |
| E7 | Indirizzo email di una persona del team | Scrivere «l'indirizzo di prova del team». |

---

## 5. Consegna e modo di lavorare (vale per T1 e T2)

- **Nessun ramo né pull request per T1 e T2.** AGENTS.md: un ramo e una PR per task (`m5-t1-approvazione-sconti`, `m5-t2-scadenze-e-solleciti`), creati da `origin/main`. Sono stati spinti **direttamente su `main`** i commit `4042b74` (20/11), `b97909d` (21/11), `65ea277`, `3c389ea`, `8f69b86`, `3ffb5e8`, `dedcf16` e `1862b42` (24/11): GitHub non li associa a nessuna PR. L'unica PR è la #211, aperta dall'editor web di GitHub per il documento di T2.
- **Messaggi di commit.** Sono in inglese («Update task status for M5 - T1 to completed», «Add documentation for discount approval automation», «Update task completion status in README-STATO.md», …) e non dicono cosa cambia per chi usa il prodotto. AGENTS.md: una riga, in italiano. Le task propongono già i messaggi: «Gli sconti oltre il 10% passano dal direttore commerciale con commento e l'esito torna al preventivo» e «Chi deve pagare riceve un promemoria prima della scadenza e un sollecito il giorno dopo».
- **Caselle spuntate contro le decisioni.**
  - La decisione del 21/11 lasciava T1 spuntata «da verificare».
  - La decisione del 23/11 diceva che la casella di T1 doveva restare **vuota** finché non c'erano documento e data.
  - Il 24/11 (`3c389ea`) T1 e T2 sono state spuntate di nuovo, senza «fatto il …» e con la riga di T1 che dice ancora «mancano il documento e “fatto il”».
  - Il 24/11 (`dedcf16`) è stata spuntata anche T3, fuori da questa analisi.
- **`65ea277`** modifica il file della task T2 (spunta «Lunedì 23/11: M5 - T1») con il messaggio «Modificato il contenuto delle scadenze e solleciti», che non dice cosa cambia.
- **Ritardo.** T2 scadeva il 20/11. La decisione del 23/11 dice che, se T2 slitta oltre il 25/11, Babacar lo dice al team.
- **Dati personali.** Nei tre documenti di M5 compaiono indirizzi email di persone reali del team. I documenti di `lavoro-svolto` sono la base del documento per il cliente (`README-M5.docx`): non devono contenere indirizzi.
- **«Spiegare ogni riga».** B2, B3 e B4 sono errori che si evitano controllando i nomi dei campi nella specifica prima di usarli, come chiede la regola «controlla la documentazione» di AGENTS.md. Chi consegna deve saper spiegare ogni passo del flusso.

---

## 6. Domande da portare al team (regola «chiedi al team» di AGENTS.md)

1. Quale **account di servizio** possiede i flussi e le connessioni (Outlook, Approvals, ARCADE Milano)?
2. Quali sono i destinatari veri: l'**amministrazione** (passaggio dopo +16 giorni) e la **copia all'ufficio commerciale**? Come si passa da prova a produzione?
3. **Commento mancante** in T1: nuova richiesta all'approvatore o avviso a chi ha chiesto lo sconto?
4. **Totale** nella richiesta di T1: imponibile o totale con IVA?
5. Quando Andrea Comin aggiorna il connector alla 1.2.0 e riesporta la soluzione (M3 - T11)?
6. Chi toglie le spunte da T1 e T2 finché non sono vere (decisione del team)?

---

## 7. Scaletta di prove da fare (con le correzioni fatte)

Ogni prova va documentata nel `.md` di lavoro svolto con data, esito e una schermata dell'esecuzione **senza nomi né email**. I contratti di prova che crei vanno comunicati ad Andrea Asselle, che li toglie con gli altri entro il 1/12. I preventivi si creano con sconto fino al 10% (nascono «da firmare»), su stand liberi diversi da `P1-A07`.

### 7.1 M5-T2 · Scadenze e solleciti

Preparazione: `creaPreventivo`, poi `firmaContratto` con una `data_firma` scelta. L'API accetta date passate.

| Contratto | Preparazione | Cosa deve succedere |
|---|---|---|
| T2-A | `data_firma` di 8 giorni fa | Un solo messaggio di **promemoria** che nomina acconto e saldo (scadono insieme fra 7 giorni). |
| T2-B | `data_firma` di 16 giorni fa | Un solo messaggio di **sollecito**. |
| T2-C | `data_firma` di 31 giorni fa | Il messaggio di **passaggio all'amministrazione**, al destinatario dell'amministrazione. |
| T2-D | Firma di 8 giorni fa e `registraPagamento` dell'acconto | Un messaggio solo per il **saldo**. Prova B2 (il contratto è «acconto pagato») e B3. |
| T2-E | Firma di 8 giorni fa, acconto e saldo pagati | **Nessun messaggio.** |
| T2-F | Un contratto 2025 con pagamenti scaduti | **Nessun messaggio.** Il flusso lavora solo sull'edizione 2026. |

Esecuzione: ricorrenza giornaliera già corretta, poi «Esegui» una volta. Controllare nella cronologia che:
- l'esecuzione sia una sola;
- il ciclo dei pagamenti non sia vuoto;
- le email siano quelle attese e vadano solo a indirizzi del team;
- il numero di esecuzioni al giorno sia 1.

### 7.2 M5-T1 · Approvazione sconti

Approvatore: una persona del team che risponde alle richieste. Preventivi con sconto 15% su stand liberi (lo sconto oltre il 10% li fa nascere «in approvazione»).

| # | Prova | Cosa deve succedere |
|---|---|---|
| 1 | Sconto 15%, approvare **con commento** | La richiesta mostra stand, espositore, sconto in %, totale. L'API risponde 200, il preventivo passa a «da firmare», `approvato_da` e il commento sono nel contratto. |
| 2 | Sconto 15%, **rifiutare con commento** | L'API risponde 200, il preventivo passa ad «annullato» e lo stand si libera. |
| 3 | Sconto 15%, rispondere **senza commento** | Il flusso non finisce in errore: chiede di nuovo il commento o avvisa chi ha chiesto lo sconto. |
| 4 | Lanciare il flusso su un preventivo con sconto fino al 10% («da firmare») | Nessuna richiesta e nessun errore. |
| 5 | Provare a creare un preventivo con sconto 25% | L'API rifiuta (422) e il flusso non parte. |
| 6 | Lanciare il flusso su un preventivo già «da firmare» con sconto 15% | Nessuna richiesta. Oggi la richiesta parte e poi l'API risponde 409 (A3). |
| 7 | Lanciare il flusso su un preventivo con `valido_fino_al` passato | Nessuna richiesta, con un messaggio. |
| 8 | Rispondere a una richiesta già gestita (secondo esito) | L'API risponde 409 e il flusso mostra il messaggio. |

---

## 8. Limiti di questa analisi

- **Nessuna prova è stata eseguita.** I punti «dedotto» (B2, B7, A3) sono ricavati dal codice, non visti in un'esecuzione.
- Di «Scadenze e solleciti» sono state aperte **2 esecuzioni su più di mille**. Non si può escludere che qualcuna precedente al 24/11 abbia trattato pagamenti o mandato email. Il filtro «esecuzioni non riuscite» non mostra nessuna esecuzione.
- **Versione dell'API pubblicata.** Nelle risposte reali del 22/11 mancavano `approvato_da`, `commento_approvazione` e `valido_fino_al` (previsti dalla 1.2.0). L'API su Azure potrebbe quindi non essere ancora la 1.2.0. Non cambia gli errori trovati, ma alcuni comportamenti oggi possono differire dal codice nel repository.
- Il **connector vivo** non è stato aperto: la sua versione viene dal repository e dagli ingressi delle esecuzioni.
- Il limite di **750 esecuzioni al mese** viene dai documenti del progetto (analisi §5.1), non dalla documentazione Microsoft.
- La «Posta inviata» di Outlook non è stata controllata.

---

## 9. Ordine di correzione suggerito

1. **Subito:** fermare «Scadenze e solleciti» o riportare la ricorrenza a un giorno (B1).
2. **T2, correzioni funzionali:** B2, B3, B4, B5, B7, poi B6 e B8.
3. **T1, correzioni funzionali:** A1, A2, A3, A4.
4. **Prove** della sezione 7, con le schermate.
5. **Riscrivere i due documenti** con le quattro sezioni di AGENTS.md e correggere le affermazioni false (3.4 e 4.4). Aggiungere diagramma, standard e premium, stima delle esecuzioni (di tutti i flussi) e «cosa resta aperto».
6. **Consegna:** ramo e PR per task, messaggi in italiano su una riga. Spunta e «fatto il …» solo a prove fatte. Chiedere l'export a Andrea Comin dopo le correzioni (M3 - T11).
7. **Con il team:** le domande della sezione 6.
