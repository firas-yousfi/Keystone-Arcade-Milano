# Dove vive la soluzione dopo il 15/12

**Preparato il:** 23/11/2026  
**Progetto:** ARCADE Milano  
**Task:** M9 - T1  
**Stato:** `[DECISO]` il 26/11/2026: opzione B (riga «Scelta:» nella sezione 6).

## Aggiornamento del 26/11: cosa si decide adesso

Aggiunto da Firas Yousfi con l'assistente AI. Dove questa sezione dice altro rispetto alle sezioni sotto, vale questa.

- **La domanda è cambiata** (Firas, 23/11 sera): dopo il 15/12 il sistema lo valuta Factory Studios, il team lo consegna l'11/12. Non si sceglie dove tenerlo, ma **cosa si consegna** (soluzione esportata, API, database con migrazioni e adattatori, istruzioni: M9 - T2) e **in quale ambiente pulito si prova il pacchetto** (M9 - T2 e T3).
- **Candidati per l'ambiente pulito:**
  - **B**, sandbox ITS: chi è l'amministratore che può confermarla non risulta nei documenti del progetto, va chiesto;
  - **C**, un ambiente di Factory Studios: dipende dal cliente e dai suoi tempi;
  - **E**, un ambiente di prova standard (*trial*): dura 30 giorni, con una sola proroga di 30, e chi può crearlo lo decidono le impostazioni del tenant; il blocco dei Developer non lo tocca. Le pagine lette non dicono se lì funzionano connettori premium, custom connector e importazione della soluzione: **da provare prima di sceglierlo**;
  - **A** non è un ambiente pulito (è quello di oggi) e **D** non permette di provare app e flussi.
- **Licenze:** con la sandbox non si paga un ambiente in più, ma le licenze degli utenti sono le stesse di A (sette utenti: 121,10 € al mese).
- **Azure:** API e database stanno nell'abbonamento Azure for Students di Albert. Il 16/11 il credito era di circa 79 € e il piano B1 costa circa 11,83 € al mese (`2026-11-16-regione-e-pubblicazione-dell-api-vera.md`, §5). Se dopo la consegna restano accesi, chi li paga e li gestisce lo decide Factory Studios.

## 1. Situazione

L'ambiente `ARCADE-dev` è un ambiente Developer condiviso nel tenant ITS, usato dai sette membri del team.

Microsoft ha stabilito che:
- dal 15/11/2026 non si creano più ambienti Developer non gestiti;
- dal 15/12/2026 gli ambienti Developer non gestiti esistenti vengono sospesi;
- dal 15/01/2027 gli ambienti sospesi vengono eliminati.

La sospensione rende non disponibili app, flussi, siti e dati dell'ambiente. Le soluzioni esportate prima della sospensione non vengono invece eliminate.

La risposta del docente a D4 (8/11/2026) lascia la decisione al team.

## 2. Opzioni

### A. Convertire ARCADE-dev in ambiente gestito

Si abilita Managed Environments sull'ambiente esistente.

**Vantaggi**
- Conserva app, flussi e dati nell'ambiente attuale.
- Riduce il lavoro di trasferimento e riconfigurazione.
- L'ambiente Developer gestito non viene sospeso dalla modifica annunciata.

**Svantaggi**
- Tutti gli utenti che utilizzano app o flussi devono avere una licenza idonea.
- Il Developer Plan gratuito non comprende i diritti di utilizzo di Managed Environments.
- Richiede l'intervento di un amministratore e la verifica delle licenze di tutti gli utenti.

**Costo indicativo**
Power Apps Premium: 17,30 € per utente al mese, con pagamento annuale, IVA esclusa.
Se tutti e sette i membri del team necessitassero di questa licenza, il costo equivalente sarebbe 121,10 € al mese, con impegno annuale. Il numero effettivo di utenti da licenziare deve essere verificato.

### B. Esportare la soluzione e importarla in una sandbox ITS esistente

Si esporta la soluzione da ARCADE-dev e la si importa in un ambiente sandbox o altro ambiente supportato già disponibile nel tenant ITS.

**Vantaggi**
- Evita la sospensione di ARCADE-dev senza doverlo convertire.
- Permette di continuare a lavorare nel tenant ITS.
- Non richiede di creare un nuovo ambiente Developer.

**Svantaggi**
- Bisogna rifare o verificare connessioni, riferimenti e variabili.
- Serve un amministratore che confermi disponibilità e capacità della sandbox.
- I connettori premium continuano a richiedere licenze adeguate per gli utenti.

**Costo indicativo**
Nessun nuovo costo di ambiente se si riutilizza una sandbox già disponibile e con capacità sufficiente. Restano le licenze Power Apps necessarie per l'utilizzo dei connettori premium, le stesse dell'opzione A. Il prezzo pubblicato di Power Apps Premium è 17,30 € per utente al mese, pagamento annuale, IVA esclusa (sette utenti: 121,10 € al mese).

### C. Importare la soluzione nel tenant di Factory Studios

Factory Studios mette a disposizione un proprio ambiente Power Platform, preferibilmente di produzione, e le licenze necessarie.

**Vantaggi**
- Il cliente diventa proprietario dell'ambiente e ne controlla accessi e continuità.
- È la strada più adatta se il sistema deve essere usato anche dopo l'edizione.
- La gestione delle licenze e degli utenti può essere affidata al cliente.

**Svantaggi**
- Serve l'autorizzazione e la collaborazione del cliente.
- Bisogna trasferire la soluzione e riconfigurare le connessioni.
- Il cliente deve verificare licenze, capacità, sicurezza e amministrazione.

**Costo indicativo**
A carico di Factory Studios, secondo le licenze già possedute o quelle che deciderà di acquistare. Come riferimento pubblico, Power Apps Premium costa 17,30 € per utente al mese, pagamento annuale, IVA esclusa.

### D. Conservare soltanto documentazione ed export

Si conserva la soluzione esportata, il codice e la documentazione, senza mantenere un ambiente operativo.

**Vantaggi**
- Nessun nuovo costo di ambiente o licenza per mantenere un'app in esecuzione.
- Il lavoro svolto rimane archiviato e può essere ripreso.

**Svantaggi**
- App e flussi non sono utilizzabili durante l'edizione.
- Non è una soluzione operativa per il 18–20 dicembre.

Questa opzione è soltanto un piano di conservazione, non una soluzione per l'evento.

## 3. Licenze: cosa verificare

Microsoft include Managed Environments nei diritti di alcune licenze, tra cui Power Apps Premium e Power Automate Premium. Quando l'ambiente è gestito, ogni utente che utilizza app o flussi deve avere una licenza idonea o una copertura equivalente.

Per ARCADE occorre considerare anche i connettori premium utilizzati dall'app, tra cui il custom connector e PostgreSQL. La sandbox non elimina questi requisiti.

Prezzi pubblici Microsoft consultati il 23/11/2026:
- Power Apps Premium: 17,30 €/utente/mese, pagamento annuale, IVA esclusa.
- Power Automate Premium: 13,00 €/utente/mese, pagamento annuale, IVA esclusa.

Ricontrollati il 26/11 sulle stesse pagine: invariati. Microsoft ha annunciato il 9/9/2026 che dal 1/1/2027 il listino di Power Apps Premium passa da 20 a 22 dollari per utente al mese e che gli altri prodotti, quindi anche Power Automate Premium, restano al prezzo di oggi; il prezzo in euro del 2027 non è nelle pagine lette.

I prezzi sono riferimenti pubblici e non un preventivo per il tenant ITS o per Factory Studios. Prima di acquistare licenze bisogna verificare gli utenti effettivi e le licenze già assegnate.

## 4. API e database

La decisione M3-T1 del 2/11/2026 ha scelto provvisoriamente Azure per l'hosting.

La configurazione prevista è:
- API: Azure App Service Linux, livello Basic B1;
- database: Azure Database for PostgreSQL Flexible Server B1ms;
- regione: UE, preferibilmente la stessa per API e database.

La sospensione di ARCADE-dev riguarda l'ambiente Power Platform e non sospende automaticamente le risorse Azure.

Per il 18–20/12 si propone di mantenere API e database su Azure, verificando che abbonamento, credito e risorse siano attivi e coprano l'intero evento.

Dopo il 20/12 le risorse Azure potranno restare attive finché Factory Studios vorrà utilizzare il sistema. Servono una conferma del titolare dell'abbonamento, del budget e delle responsabilità di gestione e backup.

## 5. Cosa fare e scadenze

La finestra per creare nuovi ambienti Developer non gestiti è terminata il 15/11/2026: non è possibile rispettare retroattivamente quella scadenza.

Prima del 15/12/2026 il team deve:
1. scegliere l'ambiente di destinazione;
2. assicurarsi che l'export aggiornato della soluzione sia conservato;
3. importare la soluzione, se si sceglie un ambiente diverso;
4. riconfigurare e provare connessioni, flussi e connettori;
5. verificare le licenze degli utenti;
6. confermare che API e database Azure siano raggiungibili.

## 6. Raccomandazione

Per l'edizione del 18–20 dicembre raccomando l'opzione B: importare la soluzione in una sandbox ITS già esistente, se l'amministratore ne conferma disponibilità, capacità e licenze.

Non raccomando la conversione di ARCADE-dev senza una verifica preventiva dei costi annuali delle licenze. Se Factory Studios intende continuare a utilizzare il sistema dopo l'edizione, raccomando di pianificare il passaggio al tenant del cliente.

La decisione finale spetta al team.

**Scelta: opzione B, la soluzione si esporta e si importa in una sandbox ITS già esistente, per l'edizione del 18–20 dicembre, a condizione che ce ne sia una con capacità e licenze adeguate.** Scelta del team BAD, comunicata da Andrea Comin e riportata da Firas Yousfi il 26/11/2026.

Cosa ne segue:

- la sandbox è anche l'ambiente pulito in cui si installa e si prova il pacchetto di consegna (M9 - T2 e T3);
- il pacchetto di consegna dell'11/12 resta quello della sezione «Aggiornamento del 26/11»: soluzione esportata, API, database con migrazioni e adattatori, istruzioni;
- che la sandbox ci sia, con capacità e licenze, **non è ancora verificato**: va fatto prima del 7/12, quando comincia M9 - T2. Se manca, si torna dal team;
- se Factory Studios vorrà continuare a usare il sistema, si valuterà il trasferimento nel suo tenant (opzione C): dopo la consegna decide Factory Studios.

## 7. Fonti ufficiali

Consultate il 23/11/2026.

- Microsoft Learn, Important changes (deprecations) coming in Power Platform:
  https://learn.microsoft.com/en-us/power-platform/important-changes-coming
- Microsoft Learn, Licensing requirements for managed environments:
  https://learn.microsoft.com/en-us/power-platform/admin/managed-environment-licensing
- Microsoft Learn, Create and manage environments:
  https://learn.microsoft.com/en-us/power-platform/admin/create-environment
- Microsoft, prezzi Power Apps:
  https://www.microsoft.com/it-it/power-platform/products/power-apps/pricing
- Microsoft, prezzi Power Automate:
  https://www.microsoft.com/it-it/power-platform/products/power-automate/pricing
- Microsoft Learn, strategia degli ambienti Power Platform:
  https://learn.microsoft.com/power-platform/guidance/adoption/environment-strategy

Consultate il 26/11/2026: la pagina delle modifiche in arrivo e le due pagine dei prezzi qui sopra, più:

- Microsoft, «New pricing for Power Apps Premium»:
  https://www.microsoft.com/en-us/licensing/news/power-apps-premium-price-update
- Microsoft Learn, ambienti di prova (*trial environments*):
  https://learn.microsoft.com/en-us/power-platform/admin/trial-environments