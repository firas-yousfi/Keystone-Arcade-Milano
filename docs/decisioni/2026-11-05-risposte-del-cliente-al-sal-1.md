# Le risposte del cliente al SAL 1: cosa cambia nelle task

Deciso il 5/11/2026 da Firas Yousfi, dopo aver letto le risposte scritte di Factory Studios (`mockup/risposte-del-cliente-sal1.md`) al documento di 24 domande (`mockup/domande-al-cliente-sal1.md`). Stato: `[DECISO]`. Persone, ore, date e titoli delle task non cambiano.

Completa e, dove dice cose diverse, **sostituisce**: la decisione del 31/10 (data limite delle vendite, passaporto), quella dell'1/11 (8 saldi senza data, attesa dell'approvazione), quelle del 2/11 (tre contratti 2024 «da collegare», giorni d'acquisto e rinnovi) e quella del 4/11 sulle definizioni dei KPI (`2026-11-04-definizioni-dei-kpi.md`). Quei testi non si riscrivono. Non si riscrivono neanche i documenti di `docs/lavoro-svolto/` già consegnati (processo di vendita, regole di qualità, operazioni dell'API, tabelle commerciali, schede dei KPI): li supera questa nota, come sempre. Si aggiornano le task non ancora fatte e, per lo schema e il contratto, **M2 - T4 e M3 - T5**, che esistono apposta per fissare le versioni v1 dopo il SAL.

Nei testi del cliente il numero della domanda è quello del documento (1–24); C1–C14 e N1–N9 sono i codici interni (tabella in fondo a `domande-al-cliente-sal1.md`).

## 1. Le quattro scelte di Firas

| # | Scelta | Cosa vale |
|---|---|---|
| 1 | **Presenze:** si adotta la regola del cliente | Ogni lettura valida ai varchi (tolte le doppie letture entro 10 secondi) è una persona, al massimo `Persone` al giorno: il Family fino a quattro. Le **presenze** sono i passaggi validi: **54.619** nel 2025 e **45.670** nel 2024, uguali ai 54.600 e 45.700 del Brief. Un abbonamento di tre giorni conta tre presenze. I **visitatori unici** (persone entrate almeno una volta: 49.441 e 41.434) restano accanto, con la riconciliazione 51.259 → 49.441 → 54.619. La misura «una presenza per biglietto e giorno, Family = 4» (55.498 e 46.425) esce. Provato sui dati: dopo le doppie letture nessun Family ha più di quattro letture in un giorno, quindi il tetto non toglie nulla |
| 2 | **Costo per contatto:** due indicatori e contatti caricati | Il contatto è un lead con e-mail. Si mostrano **entrambi** i numeri: costo per contatto e costo per visita (18,43 €, o 18,90 € senza la riga da 912). Si caricano i contatti 2025 contando solo gli **utilizzabili**: consenso `SI`, non minorenni (fascia 14–17), una persona per e-mail, cioè 1.666 su 1.707. Il costo è l'importo del contratto dello stand (tutto quello che ha pagato l'espositore): 667.336 € sugli 84 stand con dati, quindi **400,56 € per contatto utilizzabile** (390,94 € su tutti i 1.707, a titolo di confronto). Per gli stand senza dati gli indicatori restano vuoti, mai zero. **Ricavo per m²:** area e maggiorazioni di posizione, dopo lo sconto, diviso i m² venduti, senza sponsorizzazioni **né extra**: **159,15 €** (2024) e **170,79 €** (2025); per padiglione 2025 P1 182,09 €, P2 164,59 €, P3 117,99 € (2024: 170,16, 142,81 e 105,96). I numeri del cliente (159 € e 171 €) tornano. La saturazione non cambia (66,1% e 70,8%) |
| 3 | **Preventivo e contratto** | La scadenza dei 30 giorni la calcola l'API (colonna `creato_il`): un preventivo non firmato dopo 30 giorni scade e lo stand o il pacchetto tornano liberi; la bozza non blocca nulla. Il preventivo mostra l'**IVA a parte**; contratti e pagamenti restano sull'imponibile. **Nessuna operazione nuova nel connector** (restano 12). La **disdetta** di un contratto firmato è fuori dalla prima versione: si scrive come limite noto nel README finale (fino a 90 giorni dall'apertura l'acconto si trattiene, dopo si deve l'intero importo; per il 2026 il limite è il 19 settembre) |
| 4 | **Tre contratti 2024 «da collegare»** | Sono collegati: il cliente ha indicato lui l'espositore di C2024-0028 (ESP011), C2024-0037 (ESP095) e C2024-0056 (ESP036). Aggancio **88 su 88**, metodo `conferma_cliente`, nessuna quarantena del collegamento |

## 2. Cosa il cliente ha deciso, per tema

| Tema | Risposta del cliente | Cosa si fa | Task |
|---|---|---|---|
| Date e orari | Edizione 18–20 dicembre 2026 (il «fine novembre» della Commessa è un errore). Venerdì dalle 9:00 entrano solo i Business Day (fino alle 12:00); il pubblico entra alle 9:30 in tutti i giorni; ultimo ingresso 17:30; gli stand restano aperti fino alle 19:00 (la fascia 18:00 delle visite è 18–19) | `date_confermate` vero; regola Q-TOR-08 a 12:00 (non 13:00) | M2 - T4, T7, T12 |
| Stand 2026 | Nessun contratto 2026 consegnato: si parte con 130 stand liberi; il primo contratto 2026 lo vendiamo noi nella demo del SAL 2. Le 7 aziende senza contratto sono trattative | Nessun cambiamento | — |
| Dati 2026 | Fornitori e formato come nel 2025. Varchi: letture a blocchi ogni pochi minuti. Biglietteria: file a fine giornata. Il simulatore per la demo del 4/12 va bene | Adattatori rilanciabili ogni sera | M2 - T6, T7; M7 - T4, T5 |
| Biglietto | QR con il codice del biglietto, stampato anche in chiaro; il Family ha un solo codice | Nessun cambiamento | — |
| Uscite, capienze, avviso | Nessuna uscita; la stima con permanenza regolabile va bene ed è presentata come stima. Le capienze le comunica il cliente: nel frattempo valori provvisori, modificabili senza toccare il sistema. L'avviso al 90% va bene e compare **sullo schermo dello staff** | Capienze provvisorie in `pulito.padiglione.capienza` (P1 15.000, P2 4.500, P3 2.300); soglia 0,90 come parametro; avviso nel cruscotto | M2 - T4, T5; M7 - T4, T6; M5 - T4 |
| Sconti | Soglia al **10%** al posto del 5%: fino al 10% decide chi vende; dal 10% al 20% approva il **direttore commerciale** con un commento; oltre il 20% non si scende; lo sconto vale sul totale, extra e sponsorizzazioni compresi | Soglia come parametro dell'edizione (0,10); approvatore = direttore commerciale | M3 - T9; M4 - T2, T3; M5 - T1 |
| Pagamenti | Acconto entro 15 giorni dalla firma. Bastano le date. Gli **8 saldi senza data sono crediti ancora aperti**: non dati mancanti. Le vendite chiudono 15 giorni prima dell'apertura: per il 2026 il **3 dicembre**, come parametro. Se l'acconto cadrebbe dopo il saldo, acconto e saldo scadono entrambi 15 giorni dopo la firma | `data_limite_vendite` 2026 = 3/12/2026; scadenza dell'acconto = firma + 15 giorni; se supera la scadenza del saldo (apertura − 30 giorni) la scadenza del saldo diventa la stessa (non più «acconto tagliato al saldo»); gli 8 saldi sono pagamenti con `pagato_il` vuoto nel pulito | M2 - T4, T9; M3 - T9; M4 - T4; M5 - T2 |
| Importi e IVA | Acconto 30% dell'imponibile dopo lo sconto, saldo per differenza; prezzi IVA esclusa; sul preventivo l'IVA si mostra a parte | Campi `iva_eur` e `totale_con_iva_eur` nella risposta del preventivo; aliquota come parametro (0,22, **da confermare**: il cliente non l'ha scritta) | M2 - T4; M3 - T5, T9; M4 - T2 |
| Rinnovo | La fase «dopo» riguarda il 2027. La prelazione 2026 è scaduta il 31 marzo; per il 2027 vale la stessa regola sugli espositori 2026, con la scadenza come parametro. `rinnovo = 1` vuol dire «ha già esposto nell'edizione precedente» (verificato: 70 su 70) | Rinnovo e prelazione per l'edizione 2027 | M4 - T5; M5 - T3; M6 - T4; M8 - T8 |
| Solleciti | Promemoria **una settimana** prima della scadenza (non 3 giorni), sollecito il giorno dopo; dopo altri 15 giorni la pratica passa all'amministrazione. L'e-mail del referente va bene per tutto, con copia all'ufficio commerciale. **In prova non si scrive agli indirizzi dell'anagrafica**: si usano indirizzi nostri | Flusso a tre passi; indirizzi di prova nostri | M5 - T2, T3; M8 - T6, T8, T11 |
| Passaporto | Per questa edizione **non si realizza**: resta il personale dello stand che scansiona il biglietto del visitatore. Sconti sul biglietto 2027, premi e vantaggi sul rinnovo sono decisioni che il cliente oggi non può prendere; la classifica va maneggiata con cura. Se avanza tempo a fine progetto, il passaporto si presenta come proposta per il futuro, anche come prototipo. Titolare del trattamento dei dati dei visitatori: **Factory Studios**. Le visite si contano per tutti i biglietti, accrediti stampa compresi; dai minorenni non si raccolgono contatti | M7 - T2 si chiude sulla variante del personale. M7 - T11, T12, T13 e M4 - T7 restano come proposte **non approvate** (non si costruiscono) | M7 - T2, T7, T9, T11–T14; M8 - T3, T5, T10, T11; M4 - T7 |
| Dati ricevuti | Rifiuti ai varchi: rientri con biglietto già entrato e codici inesistenti, come spiegato da noi. I 26 stand senza visite non hanno avuto zero visite (scanner non usato). La riga da 912 scansioni è il test del dispositivo prima dell'apertura: esclusa e segnalata. La corrispondenza dei tipi di biglietto è corretta. `SCUOLA` e `STUDENTI` sono codici di campagna e non danno sconto: l'unico sconto è `EARLY10`. Doppie letture entro 10 secondi: lo stesso passaggio. Un'ora senza riga nelle visite è dato mancante, non zero | Le regole di qualità restano; stato da «in attesa» a «confermato» | M2 - T6, T7, T10, T12, T16 |
| Ingressi prima dell'acquisto | Per la cassa conta l'ora di chiusura della vendita (le casse registrano a blocchi): l'orario non è affidabile, la data sì. L'ingresso resta valido e la riga si segnala nel rapporto | Regola Q-TOR-14 confermata | M2 - T16 |
| Pianta | Nessuna pianta digitale: va bene lo schema a griglia dai codici | Nessun cambiamento | — |
| Report | Pochi utenti, tutti interni a Factory Studios (direzione e ufficio commerciale). Gli espositori non accedono a Power BI: vedono i loro dati nel portale | Nota sulle licenze nel README finale | M8 - T9 |
| Stato scritto | Destinatari: i due referenti della Commessa (p. 1), con il tutor del corso in copia; formato in quattro righe | Nomi e indirizzi non si scrivono nel repository | M8 - T1, T2 |

## 3. Cosa non è deciso, e va tenuto d'occhio

- **Aliquota IVA.** Il cliente dice «mostrate l'IVA» ma non l'aliquota. Il parametro parte da 0,22 (l'aliquota ordinaria italiana) ed è da confermare.
- **Chi carica i contatti 2025.** Nessuna task li carica nel grezzo (`grezzo.contatti_stand_2025` c'è ed è vuota) e nessuna ha le ore per farlo. Firas dice a M2 - T15 chi li carica; se serve una tabella nel pulito, la migrazione va in M2 - T4 (V008) prima del congelamento, oppure dopo con il sì di Firas.
- **«Utilizzabile».** La definizione (consenso `SI`, non minorenne, una persona per e-mail) è nostra: il cliente ha detto solo «davvero utilizzabili».
- **Crediti aperti di edizioni passate.** Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) compaiono come crediti aperti nell'app e nei report. Il flusso dei solleciti lavora sull'edizione in corso e non scrive per quelli: scelta nostra, non del cliente.
- **Biglietteria 2026 a fine giornata.** Con la variante del personale che scansiona il biglietto, un biglietto venduto lo stesso giorno può non essere ancora nel database: la visita si accetta lo stesso e si segna «da verificare» (M7 - T7). Scelta nostra.
- **Avviso al 90% nella demo.** Con la regola nuova il picco di P1 a 4 ore è 13.406 persone, l'89% della capienza provvisoria di 15.000: sotto la soglia. Per far vedere l'avviso nella demo serve una capienza provvisoria più bassa o una soglia più bassa in prova: lo decidono M8 - T7 e M8 - T10, con il sì di Firas.
- **Picco in persone.** Il picco di persone entrate in un'ora (20/12/2025, ore 10) passa da 8.647 a **7.544**; le presenze stimate a 13:30 con permanenza di 4 ore da 20.038 a **19.243** (P1 13.406, P2 3.893, P3 1.944). Il metodo, rifatto con la regola vecchia, dà le cifre vecchie (15.517, 19.145, 20.038, 20.441 e 8.647).

## 4. Schema e contratto (da fissare in M2 - T4 e M3 - T5)

**Schema v1 (migrazione V008):**
- `pulito.ingresso`: il vincolo `ck_ingresso_persone` obbligava `persone_contate` a zero per `componente_gruppo`. Con la regola nuova `ingresso` e `componente_gruppo` hanno `persone_contate = 1`, `rientro` e `doppia_lettura` zero.
- `pulito.edizione`: il 2026 ha `data_limite_vendite = 2026-12-03` e `date_confermate = true`; colonne nuove `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0,10), `soglia_avviso_presenze` (0,90) e `aliquota_iva` (0,22, da confermare).
- `commerciale.contratto`: colonna `creato_il` (vuota nei 198 storici), per la validità di 30 giorni.
- `commerciale.aggancio_contratto_2024`: `metodo` ammette `conferma_cliente`.
- `pulito.padiglione.capienza`: valori provvisori, che si cambiano con un aggiornamento dei dati e non con lo schema.
- Nessuna colonna per la disdetta.

**Contratto API v1 (`info.version` 1.0.0):**
- Il listino restituisce anche i parametri dell'edizione: `data_limite_vendite`, `validita_preventivo_giorni`, `soglia_sconto_senza_approvazione`, `aliquota_iva`.
- La risposta del preventivo ha `valido_fino_al`, `iva_eur` e `totale_con_iva_eur`; la firma di un preventivo scaduto dà `409` «Preventivo scaduto».
- Un preventivo con sconto oltre il 10% (e fino al 20%) nasce `in approvazione`; fino al 10% nasce `da firmare`.
- Le presenze usano la regola nuova e capienza e soglia vengono dal database.
- `POST /api/visite` ha `scansionato_da = stand`. `GET /api/classifica` e `GET /api/passaporto/{codice_biglietto}` non entrano nella v1.
- Nessuna operazione nuova: il connector resta a 12.

## Correzione sul costo per visita

Nella tabella del punto 1 il costo per visita compare come 18,43 €, «o 18,90 € senza la riga da 912». Nella risposta alla domanda 19 (punto c) il cliente scrive che le 912 scansioni delle 08:00 su `P1-A02` sono il test del dispositivo prima dell'apertura e vanno escluse dai conteggi. Il valore da mostrare è quindi **18,90 €**, come già scelto dal team in M1 - T7 (4/11); 18,43 € resta solo come confronto, con la riga inclusa. Per questo sono corrette M2 - T13 e M6 - T3, e il mockup mostra 18,90 €.

## Task toccate

M1 - T9, T10, T11; M2 - T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16; M3 - T5, T8, T9; M4 - T2, T3, T4, T5, T6, T7; M5 - T1, T2, T3, T4; M6 - T1, T2, T3, T4, T5; M7 - T2, T4, T5, T6, T7, T9, T10, T11, T12, T13, T14; M8 - T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11; M9 - T3; `docs/task/README-STATO.md` (data, obiettivi di M5 - T1, M5 - T2 e M6 - T3, e la dicitura «non approvata il 5/11» su M4 - T7, M7 - T11, T12 e T13). Persone, ore e date non cambiano.

Nelle task la modifica è quasi sempre un punto «Novità del 5/11» nel «Contesto», con le correzioni dirette delle frasi e dei numeri che le prove usano (sconti, scadenze, picchi, conteggi).
