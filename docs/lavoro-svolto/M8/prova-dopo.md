# M8-T8 · Prova «dopo»

Data aggiornamento: 2 dicembre 2026
Operatori: Alessio Bonina (BID), Andrea Comin (BAD)
Branch: `m8-t8-prova-dopo`

## Stato

**Prova completata il 2 dicembre.**

Sono state eseguite verifiche sui dati Azure, sulle API e sull'applicazione Back-office. Il rinnovo 2027 è stato creato e i relativi importi sono risultati coerenti tra anteprima e API.

Aggiornamento del 9/12 (M9 - T6): i valori delle risposte di espositore e analisi, `portale.html` da disconnesso e la sessione chiusa dopo il login sono stati verificati e risultano superati (esito in `docs/lavoro-svolto/M9/controlli-isolamento-e-minori.md`); il rifiuto di prelazione dall'app, provato il 10/12 con Babacar, risulta superato. Situazione del 2/12: restavano non verificati, e non erano considerati superati: i valori delle risposte che vedono espositore e analisi (minori; lo staff è stato controllato il 2/12), la pagina `portale.html` da disconnesso, una sessione chiusa dopo il login e il rifiuto di prelazione dall'app (provato dall'API). Il listino 2027, la prelazione e la campagna di rinnovo sono stati provati il 2/12 (tabella al punto 3).

## 1. Attività svolte da Alessio Bonina il 27/11

### Ambiente e dati demo

- Rilanciato `npm run demo` sul database Azure dopo la PR #236 di Andrea Comin, con V020 e V021 applicate e API ripubblicata.
- Verificata su Azure la presenza delle migrazioni V018, V019, V020 e V021.
- Creato l'utente del portale per l'espositore `P1-A12` (ESP025), utilizzando un indirizzo del team e non quello presente nell'anagrafica.
- Controllati i totali dei KPI dopo V020 e V021.

### Portale espositore e visite

Sull'API reale di Azure, con l'utente del portale, è stata eseguita una richiesta autenticata a `GET /api/espositori/me/visite`.

Risultati restituiti dall'API:

- Totale visite: 1.005
- 19/12/2025: 268
- 20/12/2025: 412
- 21/12/2025: 325
- Ora di punta: 20/12 alle 12:00, con 90 visite

Il 28/11 Alessio ha aperto `portale.html` con lo stesso utente. La pagina mostra lo stand P1-A12 (48 m², penisola, padiglione P1, edizione 2025), 1.005 visite in 3 giorni, 268 il 19/12, 412 il 20/12 e 325 il 21/12, e come ora di punta sabato 20 dicembre alle 12:00 con 90 visite. I numeri a video coincidono con quelli dell'API.

### KPI rinnovi

Sulla vista Azure `kpi.rinnovi`, per il 2025, sono stati rilevati:

- Tornati: 70
- Persi: 18, per 131.210,00 €
- Nuovi: 40, per 195.684,45 €
- Contratti 2024 di riferimento: 88

Il calcolo 70 + 18 = 88 è coerente.

La verifica è stata eseguita sulla vista SQL con l'utente amministratore. Il 28/11 Alessio ha aperto `power-bi/arcade-direzione.pbix` in Power BI Desktop. La pagina dei rinnovi (edizione 2025) mostra tasso di rinnovo 79,5%, espositori 2024 88, tornati 70, persi 18 per 131.210,00 €, nuovi 40 per 195.684,45 €; la tabella dà nuovo 40, perso 18, tornato 70, totale 128. Poi Alessio ha premuto «Aggiorna» con l'utente `ruolo_analisi` sul database `arcade` di Azure: la connessione è stata accettata, Power BI non ha dato errori e i valori sono rimasti gli stessi. Power BI non mostra un messaggio di fine aggiornamento, quindi la riuscita si desume dall'assenza di errori.

### Migrazioni e controlli Azure

- **V018 (27/11):** `kpi.saturazione` contiene il campo `firmato`. Per il 2026 `stand_venduti` restituisce 3 nel totale: P1 3, P2 0, P3 0. Il terzo stand è il contratto firmato `C2026-9004`, diverso dai due demo `C2026-9001` e `C2026-9002`. I contratti da firmare (`C2026-0002`, `C2026-0003`, `C2026-9006`) e quelli annullati non entrano nel conteggio. V018 risulta applicata.
- **V019 (25/11):** applicata. Riferimento: `docs/lavoro-svolto/M8/v019-kpi-solo-letture-reali.md`.
- **Dopo V020 e V021 (27/11):** presenze 45.670 per il 2024 e 54.619 per il 2025; visitatori unici 41.434 e 49.441. Il filtro `reale` è presente nelle due viste.
- **V021:** su `commerciale.contratto` sono presenti `aliquota_iva`, `disdetto_il` e `dovuto_disdetta_eur`; esiste la tabella `commerciale.destinatario`.
- **V020:** presenti la regola `Q-CON-05` (quarantena), la vista `kpi.costo_per_contatto` e il nuovo commento di `pulito.contatto`. Non sono stati controllati i valori delle righe.

### Login e modalità di verifica

- Login web sull'API reale di Azure per tutti e sei gli utenti di prova: risposta HTTP 200.
- Il corpo del login è un modulo con campi `email` e `password`, non un JSON.
- Le visite sono state verificate con una richiesta autenticata a `GET /api/espositori/me/visite`.
- Rinnovi, V018 e KPI sono stati verificati con interrogazioni SQL sulle viste `kpi`, utilizzando l'utente amministratore. Non è stata utilizzata la password di `ruolo_analisi`.

<!-- solo team -->
### Decisioni tecniche e utenze demo

- Per le utenze `demo.commerciale` e `demo.approvatore`, già presenti ma senza password, è stata impostata la stessa password degli altri utenti di prova, aggiornando soltanto il campo vuoto.
- Per l'utente del portale è stato utilizzato lo stesso metodo dei demo, tramite Cloud Shell e connessione cifrata. L'impronta bcrypt è stata calcolata in Node perché `pgcrypto` non è consentita su Azure.
- L'indirizzo dell'utente portale è del team e non è riportato in questo documento.
- Le password non sono riportate nel repository e devono essere comunicate privatamente a chi deve usare gli account.

<!-- fine solo team -->

## 2. Attività svolte da Andrea Comin il 28/11

### Rinnovo dall'app Back-office

Con il ruolo Commerciale di prova è stato aperto il percorso Rinnovi e creato il preventivo:

- Codice: `C2027-0001`
- Espositore: Demo Due S.r.l.
- Stand: P1-Z92
- Prodotto: P1 Console & PC
- Superficie: 16 m²
- Prezzo unitario: 190 €/m²
- Imponibile base: 3.040,00 €
- Maggiorazione angolo 10%: 304,00 €
- Imponibile: 3.344,00 €
- IVA 22%: 735,68 €
- Totale: 4.079,68 €
- Validità: 28/12/2026
- Stato: da firmare

I valori dell'anteprima coincidono con quelli restituiti dall'API:

- Imponibile API: 3.344,00 €
- IVA API: 735,68 €
- Totale API: 4.079,68 €

Il preventivo è rimasto non firmato.

Nella schermata Rinnovi è stata osservata la regola di prelazione: gli espositori 2026 possono rinnovare lo stesso stand per il 2027 fino al 31/03/2027; successivamente lo stand può essere venduto dalla planimetria.

### Altre schermate ispezionate

**Listino**

La schermata mostrava le voci e i relativi prezzi, ma riportava la dicitura Sola lettura per il ruolo utilizzato. L'esportazione e l'importazione del listino in CSV non sono nell'app ma nella pagina Gestione, provata il 2/12 (tabella al punto 3). Nessun prezzo è stato modificato.

**Contratti**

Sono stati consultati gli otto contratti dell'edizione 2026. Tra quelli visibili figuravano `C2026-9002` per Demo Due S.r.l. e stand P1-Z92 e `C2026-9001` per Demo Uno S.r.l. e stand P1-Z91. Non sono state apportate modifiche.

**Pagamenti**

La schermata mostrava tre contratti firmati. Per `C2026-9004` erano visibili un acconto di 2.907 € e un saldo di 6.783 €, entrambi con scadenza 12/12/2026 e non ancora registrati come pagati. Non sono stati registrati pagamenti.

**Anomalie**

La coda mostrava 111 righe relative alla fonte `tornelli_2024` e alla regola `Q-TOR-06`. Nessuna anomalia è stata modificata.

**Portale Espositore**

Nella soluzione ARCADE Milano e nell'elenco generale delle app non è stata trovata un'app Portale Espositore accessibile all'operatore. Questo non annulla la verifica API di Alessio; la visualizzazione a video è stata poi verificata da lui il 28/11 con l'utente del portale (tabella al punto 3).

**Power BI**

In Power BI era disponibile soltanto l'area di lavoro personale. Non sono stati trovati report ARCADE accessibili all'operatore. I valori dei KPI sono stati verificati da Alessio sulla vista SQL `kpi.rinnovi` e, il 28/11, nel report a video (tabella al punto 3).

**Campagna di rinnovo**

Il flusso risulta attivo, con proprietario Babacar Sy. Nel designer sono stati osservati:
- trigger manuale con i parametri `edizione rinnovo` e `conferma invio`;
- una variabile;
- una condizione sulla conferma.

Il 28/11, nella struttura ispezionata, l'azione di invio e i destinatari non erano visibili e il flusso non è stato avviato; il 2/12 il proprietario del flusso l'ha avviato e i messaggi sono partiti (tabella al punto 3).

## 3. Registro complessivo delle prove

| Passo | Atteso | Ottenuto | Esito |
|---|---|---|---|
| Ramo | `m8-t8-prova-dopo` creato da `origin/main` | Branch creato e pubblicato | Fatto |
| Portale P1-A12 | 1.005 visite, con valori giornalieri 268, 412 e 325 | API Azure e pagina `portale.html` verificate da Alessio (1.005; 268, 412, 325; punta sabato 20 alle 12:00 con 90 visite). Andrea non ha trovato l'app Portale Espositore tra quelle accessibili | Superato |
| KPI rinnovi | 70/88 (79,5%), 18 persi per 131.210 € e 40 nuovi per 195.684 € circa | Valori verificati sulla vista SQL `kpi.rinnovi` e nel report a video dopo «Aggiorna» da Azure con `ruolo_analisi` (nessun errore, valori invariati) | Superato |
| Preventivo rinnovo | Creazione di un preventivo 2027 | Creato `C2027-0001` per Demo Due S.r.l., stand P1-Z92 | Superato |
| Coerenza importi | Anteprima coerente con i valori API | Imponibile 3.344,00 €, IVA 735,68 €, totale 4.079,68 €, coincidenti con l'API | Superato |
| Listino 2027 | Esportare CSV, modificare temporaneamente un prezzo, caricare il file e verificare il rinnovo; ripristinare il prezzo originale | Il 2/12, con `demo.amministrazione` dalla pagina Gestione: scaricato il listino 2027 (uguale al 2026, area P1 a 190,00 €/m²); caricato per il 2027 un file identico con la sola area P1 a 191,00; riscaricato il 2027 e visto 191,00. Creato il preventivo di rinnovo di Demo Due (P1-Z92, 16 m²): area 3.056,00 €, maggiorazione angolo 305,60 €, imponibile 3.361,60 €, IVA 739,55 €, totale 4.101,15 €, uguali al calcolo atteso (con 190,00 sarebbero 3.344,00 €). Ripristinato il listino originale e controllato dall'API che P1 sia di nuovo 190,00. Preventivo di prova `C2027-0001` tolto dal database (0 contratti 2027) | Superato |
| Rifiuto prelazione | Rifiutare un altro espositore sullo stesso stand fino al 31/03/2027 | Provata da Alessio il 28/11 sull'API: `POST /api/preventivi` per il 2027 con l'espositore `ESP9002` sullo stand `P1-Z91` (firmato nel 2026 da `ESP9001`) risponde 409 «Stand in prelazione fino al 31/03/2027: può riconfermarlo solo l'espositore dell'edizione precedente.». Nessun preventivo creato. Dall'app, dalla planimetria, il 2027 non era selezionabile. Il 10/12, con Babacar, provata di nuovo dall'app (M9 - T6): vendita impedita come atteso, preventivo di prova creato e già tolto | Superato |
| Campagna rinnovo | Invio esclusivamente ai due indirizzi del team | Il 2/12 alle 13:03 il proprietario del flusso ha rilanciato la campagna dopo la pulizia di M8 - T6 e la rimozione di `C2027-0001`. Sono partite due e-mail con oggetto «[PROVA] Invito a rinnovare per ARCADE Milano 2027»: una per Demo Uno (stand P1-Z91, prelazione al 31/03/2027), arrivata in Posta in arrivo, e una per Demo Due (stand P1-Z92), finita in Spam («Viola le linee guida sul mittente raccomandate da Google»). I destinatari sono gli indirizzi del team, messi al posto di quelli dell'anagrafica; un indirizzo del team compare anche in copia sull'invito di Demo Due. Non verificato: se siano partiti altri messaggi | Superato |
| Isolamento espositori | Ogni espositore vede solo il suo stand | Il 2/12 `demo.espositore1` vede solo P1-Z91 (1.102 visite) e `demo.espositore2` solo P1-Z92 (729 visite); aggiungere `codice_stand` all'indirizzo non cambia il risultato; `/api/stand` rifiutata con «Il tuo ruolo non può fare questa operazione.»; un utente sconosciuto riceve l'errore generico «Email o password sbagliate.» | Superato |
| Ruolo non consentito | Un espositore non vede presenze e contratti | Con la sessione di `demo.espositore1`, `/api/presenze?giorno=2025-12-20` e `/api/contratti` rispondono 403 «Il tuo ruolo non può fare questa operazione.» | Superato |
| Senza sessione | Nessun dato senza accesso | Da disconnesso, `/api/espositori/me/visite` risponde «Non autenticato: manca la chiave o l'utente.». La pagina `portale.html` da disconnesso non era stata riprovata il 2/12; il 9/12 (M9 - T6) rimanda all'accesso senza mostrare dati e, dopo login e uscita di `demo.espositore1`, `/api/espositori/me/visite` risponde 401 | Superato |
| Utente di analisi | `ruolo_analisi` non legge i dati grezzi | Da Cloud Shell, `SELECT` su `commerciale.contratto` e `pulito.visita` danno «permission denied for schema» per entrambi | Superato |
| Minori | Nessun dato personale o fascia d'età verso espositore e analisi | Per `ruolo_analisi` le uniche colonne con nomi come email, nome, cognome, nascita, età, fascia o telefono sono `nome_padiglione` in `kpi.stand_senza_dati` (non è una persona); il 2/12 ho controllato i nomi delle colonne; il 9/12 (M9 - T6) anche i valori delle 10 viste kpi (nessuna email, nessun nome o fascia d'età di persone) e la risposta di `/api/espositori/me/visite` per intero. La risposta di `/api/espositori/me/visite` ha solo dati dello stand (codice, padiglione, mq, posizione, edizione), totali e conteggi per giorno e ora. Staff: con `demo.staff`, la risposta di `/api/presenze?giorno=2025-12-20` ha solo dati aggregati (giorno, origine, permanenza, presenti, capienza e percentuale per padiglione, picco e persone per ora): nessun nome, email o fascia d'età di singole persone | Superato |

## 4. Problemi e attività ancora aperte

1. **Portale:** fatto il 28/11, i numeri a video sono uguali a quelli dell'API.
2. **Power BI:** fatto il 28/11, il report a video dopo «Aggiorna» mostra 70/88, 18 persi e 40 nuovi.
3. **Listino:** provato il 2/12 (vedi la tabella). Ripristinato e controllato; il preventivo di prova è stato tolto.
4. **Prelazione:** provata il 28/11 sull'API (vedi la tabella). Resta da provare lo stesso rifiuto dall'app (previsto il 10/12, M9 - T6 controllo 4), se la planimetria permetterà di scegliere il 2027.
5. **Campagna:** provata il 2/12 (vedi la tabella). Un invito è finito in Spam perché il messaggio parte da un account aziendale e Gmail lo giudica contrario alle sue linee guida: con indirizzi veri potrebbe succedere lo stesso. Resta da controllare con i proprietari che solleciti e allerte non mandino messaggi a indirizzi veri.
<!-- solo team -->
6. **Script demo:** lo script non imposta la password agli utenti già esistenti a causa di `ON CONFLICT DO NOTHING`. Per `demo.commerciale` e `demo.approvatore` è stato necessario intervenire manualmente sui campi vuoti. Una possibile correzione è aggiornare la password soltanto quando è vuota; non è stata eseguita e richiede una decisione separata.
7. **Contratti di prova 2026:** non è nota l'origine dei contratti `C2026-0002`, `C2026-0003`, `C2026-9003`, `C2026-9004`, `C2026-9005` e `C2026-9006`. Questi incidono sui conteggi 2026. Secondo il report M6-T4, i contratti di prova di M4-T4 e M5 devono essere rimossi entro l'1/12. Non sono stati modificati.
8. **Test API automatizzati:** `bash api/arcade/prova.sh` non è stato eseguito nell'ambiente di Alessio per assenza di Java e Maven; vale anche per la V019.

<!-- fine solo team -->

## 5. Decisioni e cautele

- Nessuna correzione di codice è stata eseguita nell'ambito di questa prova.
- Nessun preventivo è stato firmato.
- Nessun pagamento è stato registrato.
- Nessun prezzo del listino è stato modificato.
- Nessuna campagna è stata avviata il 28/11; il 2/12 il proprietario del flusso l'ha rilanciata, con destinatari solo del team (tabella al punto 3).
- Nessuna comunicazione è stata inviata a contatti di espositori.
- Le password non sono riportate nel repository.
- I contratti di prova non sono stati modificati.
- Gli esiti parziali, bloccati o non verificati non sono considerati superati.

## 6. Conclusione

Le verifiche Azure di Alessio hanno confermato i dati delle visite e dei KPI sulle API e sulle viste SQL. Andrea ha completato la prova del rinnovo nell'app Back-office, verificando la coerenza degli importi tra anteprima e API.

Il 2/12 sono stati provati anche il listino 2027, il rifiuto di prelazione per un altro espositore e la campagna di rinnovo verso i soli indirizzi del team: la prova «dopo» è superata. Restano non verificati i punti elencati nello Stato.

Per la campagna resta da controllare con i proprietari dei flussi che solleciti e allerta non mandino messaggi a indirizzi veri.
