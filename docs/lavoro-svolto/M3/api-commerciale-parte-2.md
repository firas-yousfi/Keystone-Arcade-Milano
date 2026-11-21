Autore: Firas Yousfi (BID) · fatto il 10/11/2026 · ramo `m3-t9-api-commerciale-parte-2`

# M3 - T9 · API commerciale, parte 2

L'API ha ora le cinque operazioni di vendita del contratto 1.1.0: `POST /api/preventivi` (`creaPreventivo`), `POST /api/contratti/{id}/approvazione` (`registraEsitoApprovazione`), `POST /api/contratti/{id}/firma` (`firmaContratto`), `POST /api/contratti/{id}/pagamenti` (`registraPagamento`) e `GET /api/contratti` (`elencoContratti`). Il server calcola ogni importo dal database, rifiuta quello che non va e scrive un preventivo, testata e righe, in una sola transazione. Sono 9 delle 12 operazioni del connector: restano anomalie (M7 - T8) e presenze (M7 - T4). Come si avvia e come funziona ogni regola è in `api/arcade/LEGGIMI.md`. Per il SAL 2 (13/11) l'API vera è pronta sul ramo il 10/11, un giorno prima della scadenza della task; restano da fare la pull request e M3 - T10 (connector sull'API vera, 12/11). Se uno dei due slitta vale il piano B (contratto venduto sull'API finta).

## Cosa ho fatto

- **`POST /api/preventivi`.** Area (mq × prezzo del padiglione), maggiorazione sul solo costo dell'area con la percentuale di `commerciale.voce_listino`, extra, sponsorizzazioni, totale a listino, imponibile, IVA a parte e `valido_fino_al`, tutto dal database: i totali che arrivano dal client non si leggono. Sconto fino al 10% `da firmare`, oltre il 10% e fino al 20% `in approvazione`, oltre il 20% `422`. Stand venduto o con un preventivo valido `409`; sponsorizzazione oltre la disponibilità `409`; ruolo non ammesso `403`. Un preventivo scaduto (o una bozza) sullo stand si annulla prima di scrivere quello nuovo, nella stessa transazione.
- **`POST /api/contratti/{id}/approvazione`.** Solo amministratore. Il commento è obbligatorio sempre (`422` se manca). `approvato` porta il preventivo a `da firmare`; `rifiutato` lo annulla (decisione sotto). `409` se non è in approvazione.
- **`POST /api/contratti/{id}/firma`.** Registra la data e chi ha chiuso la vendita (l'utente dell'email), scrive le due scadenze con gli importi previsti. `409` «Preventivo scaduto» e `409` «Vendite chiuse: la data limite è passata.» dopo `data_limite_vendite`.
- **`POST /api/contratti/{id}/pagamenti`** e **`GET /api/contratti`** (righe, pagamenti, scadenze, `in_ritardo`, `giorni_di_ritardo`, i cinque filtri).
- **Dove sta il codice.** `preventivi/` e `contratti/` (controller, servizio con le transazioni, repository), `commerciale/CalcoloPreventivo` e `commerciale/RegolePagamenti` (i conti, senza database, provati da soli), `RegoleContratto.SCADUTO` (il contrario di `OCCUPA`, per i preventivi). `GestoreErrori` risponde `422` e non `400` a un corpo non valido sulle chiamate `/api/`.
- **Test.** 110 test nuovi su 194 (da 84): scenario in più `src/test/resources/scenario-vendite.sql` (altri due stand, il resto del listino, tre contratti 2025) e base `ProvaVendita`. Ogni risposta, anche gli errori, si controlla contro la specifica 1.1.0.
- **Documenti.** `api/arcade/LEGGIMI.md` aggiornato (operazioni, errori, regole di calcolo, dove l'API si discosta dal contratto) e `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`. Una nota «Novità del 10/11» (il rifiuto annulla il preventivo) in M5 - T1, M4 - T2, M4 - T3 e M3 - T6, le task di chi usa l'esito dell'approvazione.
- **Non ho toccato** lo schema (V001–V009), la specifica (1.1.0), il ramo di M2 - T9 né i dati commerciali.

## Come l'ho provato

Su Docker (29.9.2), PostgreSQL 18, `eclipse-temurin:25-jdk`. Dati: lo scenario inventato dei test; i dati veri di M2 - T9 non sono caricati.

| Controllo | Esito |
|---|---|
| Punto di partenza: `bash api/arcade/prova.sh` prima di scrivere codice | 84 test, 0 falliti |
| Test scritti prima del codice (con uno scheletro dei due calcoli che non faceva niente) | 110 test nuovi, 108 falliti per il motivo giusto (le operazioni rispondevano «Risorsa non trovata.»; i calcoli «da scrivere»); i 2 che passavano controllano i ruoli, già protetti |
| **`bash api/arcade/prova.sh`** (il `./mvnw test` della task, dentro Docker) | **`BUILD SUCCESS`, 194 test, 0 falliti**: `AccessoTest` 14, `ApprovazioneTest` 13, `CalcoloPreventivoTest` 12, `RegolePagamentiTest` 6, `ConfigurazioneTest` 4, `ContrattiTest` 13, `EspositoriTest` 4, `FirmaTest` 16, `IoTest` 6, `ListinoTest` 8, `LoginWebTest` 18, `PagamentiTest` 15, `PagineStaticheTest` 3, `PasswordWebTest` 11, `PreventiviTest` 35, `RuoliWebTest` 10, `StandTest` 6 |
| La prima esecuzione con il codice scritto | 4 test falliti su 194, tutti sbagliati nei test e non nel codice: l'indirizzo con `%20`, con cui il filtro non trovava niente (nel test serve lo spazio vero), il `rinnovo` di ESP001 (il mio scenario gli dà un contratto 2025 firmato), e un test di `LoginWebTest` che si aspettava ancora il `404` di un'operazione che non c'era. Corretti i test, rilanciata la suite intera |
| **Preventivo di controllo su `P1-A07`** (144 m², angolo, arredo base, allaccio 6 kW, sconto 10%) | Area 27.360,00 + maggiorazione 2.736,00 + arredo 3.600,00 + allaccio 420,00 = **34.116,00 €** a listino; **imponibile 30.704,40 €**; IVA 6.754,97 €, totale con IVA 37.459,37 €; stato `da firmare`. Acconto 30% = **9.211,32 €**, saldo 21.493,08 € |
| Le stesse cifre, ricalcolate a parte con `awk` (non copiate dalla task) | 34.116 × 0,9 = 30.704,40; × 0,3 = 9.211,32; 30.704,40 × 0,22 = 6.754,968; sconto 15%: 28.998,60 e acconto 8.699,58; sconto 5%: 32.410,20, acconto 9.723,06, saldo 22.687,14; isola `P2-A01`: 24.480 + 6.120; penisola `P3-A01`: 2.500 + 375 |
| **Chiamata vera via HTTP** (l'API avviata come in esercizio, `ruolo_api`, su un database usa e getta `arcade_http` con le migrazioni V001–V009 e gli scenari di prova; chiamata con `curl`; database e contenitore cancellati alla fine) | `POST /api/preventivi` sul corpo di `operazioni-api.md`: `201`, `imponibile_listino_eur` 34116.00, `imponibile_eur` **30704.40**, `iva_eur` 6754.97, `valido_fino_al` 2026-12-10. Un secondo preventivo sullo stesso stand `409`; sconto 25% `422`. Firma del 12/11: `chiusore` = l'email di chi ha chiamato, acconto e saldo entrambi il 27/11 con 9.211,32 e 21.493,08. Acconto pagato il 16/11: stato `acconto pagato`, e lo stesso letto da `GET /api/contratti`. Preventivo al 15%: `in approvazione`, approvazione con il commerciale `403`, con l'amministratore `da firmare`. Nel database: contratto `firmato` con 4 righe e il chiusore. Le 10 connessioni al database erano tutte di `ruolo_api` |
| Secondo preventivo sullo stesso stand dopo la firma | `409` «Stand già venduto nell'edizione 2026.» (`FirmaTest`) |
| Sconto del 25%; sconto 20% esatto | `422` «Sconto oltre il 20%: non ammesso.»; il 20% si accetta e nasce `in approvazione` |
| Con una riga non valida non resta niente nel database | `PreventiviTest.unaRigaCheFallisce_nonLasciaNienteNelDatabase`: su `P1-B01` (preventivo scaduto) la creazione annulla il vecchio, scrive testata e prima riga, e trova esaurita l'ultima sponsorizzazione: `409`, e dopo non c'è nessuna testata né riga nuova e il vecchio è tornato `in approvazione` |
| La firma registra chi ha chiuso la vendita | `FirmaTest`: `chiusore` nella risposta e `chiusore` del database collegato all'utente giusto (commerciale e amministratore) |
| Un pagamento dopo la scadenza ha `in_ritardo` vero | `PagamentiTest`: scadenza 25/1, pagato il 30/1 → `in_ritardo` vero, 5 giorni, nella risposta e in `GET /api/contratti`; pagato il giorno della scadenza → falso |
| Approvazione e rifiuto | `ApprovazioneTest`: un preventivo al 15% `in approvazione` non si firma; con `approvato` diventa `da firmare` e si firma; con `rifiutato` si annulla e se ne crea uno nuovo; senza commento `422` sia con `approvato` sia con `rifiutato` (anche commento vuoto o di soli spazi) |
| Parametri nel database, non nel codice | I test cambiano nel database soglia dello sconto (0,05), aliquota IVA (0,10), validità (10 giorni), percentuale di `MAGG-ANGOLO` (0,20), data limite delle vendite e verificano che i risultati cambino di conseguenza |

**Rimetti il difetto.** Un controllo che passa anche con il difetto dentro non è un controllo. Ho messo i difetti nel codice, uno dopo l'altro o insieme, ho lanciato la suite intera e ho guardato chi se ne accorge; poi ho rimesso il codice (confrontato byte per byte con la copia).

| Difetto | Chi se ne accorge |
|---|---|
| **Tolta la transazione da `creaPreventivo`** (come chiede la task) | 3 test falliti: `unaRigaCheFallisce_nonLasciaNienteNelDatabase` («nessuna testata nuova») e i due test della sponsorizzazione esaurita |
| Controllo delle sponsorizzazioni tolto | `sponsorizzazioneOltreLaDisponibilita_409`, `sponsorizzazione_laQuantitaCheSuperaIPacchettiRimasti…`, `unaRigaCheFallisce…` |
| Preventivi scaduti e bozze non annullati | `unPreventivoScadutoSiAnnullaEIlNuovoSiCrea`, `unaBozzaNonOccupaLoStand…`, `ognunaDelleQuattroPosizioniHaLaSuaMaggiorazione` (su `P3-A01`, che ha una bozza) |
| Commento obbligatorio solo per il rifiuto | `ApprovazioneTest.senzaCommento_422_siaConApprovatoSiaConRifiutato` |
| Data limite delle vendite spostata di un giorno | `FirmaTest.dopoLaDataLimiteDelleVendite_409_venditeChiuse` e `laDataLimiteVieneDalDatabase_nonDalCodice` |
| Pagamento nel giorno della scadenza già «in ritardo» | `PagamentiTest.unPagamentoNelGiornoDellaScadenza_nonEInRitardo` |
| La firma non controlla la scadenza del preventivo | `FirmaTest.unPreventivoScaduto_409` |
| Soglia dello sconto `>=` invece di `>` | `PreventiviTest.laSogliaDelDieciPerCentoEsatta…` e il preventivo di controllo (in cascata, molte prove di firma e pagamento) |
| Acconto e saldo non coincidenti quando l'acconto cadrebbe dopo il saldo | `RegolePagamentiTest.seL_accontoCadrebbeDopoIlSaldo…` e `FirmaTest.firmaDelPreventivoDiControllo…` |

Il primo giro, con nove difetti insieme (soglia e scadenze comprese), ha fatto fallire 38 test: la soglia cambiata trascina molte prove di firma e pagamento e confonde chi ferma cosa. Il secondo giro, con i sei difetti che non si trascinano dietro gli altri (senza soglia e senza scadenze, già fermate dal loro test), ha fatto fallire 11 test e solo quelli attesi, senza danni collaterali.

| Altro | Esito |
|---|---|
| Nel repository non ci sono password né chiavi | Controllati i 3 valori segreti di `db/.env` nei 38 file toccati o nuovi (il controllo riconosce i 3 valori in un file di prova): 0 trovati. Nel codice nessuna chiave: i test la prendono dall'ambiente |
| Nessuna riga di coautore, nessun nome dello strumento nei file toccati | 0 risultati |
| Nessuna installazione sul computer | Java e Maven girano solo nel contenitore; il database di prova e il contenitore della chiamata vera si cancellano alla fine |

**Cosa non ho potuto provare.**
- Le operazioni sui dati veri: M2 - T9 non ha ancora caricato contratti, pagamenti, listino. Le cifre sono provate sullo scenario inventato e sulle formule; con i dati veri (198 contratti storici, 8 saldi senza data, che risulteranno `in_ritardo` come crediti aperti) la lettura di `GET /api/contratti` va rivista una volta.
- Più richieste insieme. Il preventivo si mette in fila con un avviso del database (`pg_advisory_xact_lock`) e le righe del contratto e dei pagamenti si bloccano con `FOR UPDATE`, ma nessuna prova lancia chiamate in parallelo.
- HTTPS e hosting (M3 - T1, M9) e il connector (M3 - T10): la chiamata vera è su `http` locale.

## Cosa ho deciso

1. **Un preventivo rifiutato si annulla** (sì di Firas, 10/11): la specifica 1.1.0 non ha lo stato `bozza` e `RegoleContratto` non fa occupare lo stand alla bozza. Il rifiuto mette il contratto `annullato`, con commento e approvatore nel database; l'app riapre il preventivo come bozza e ne crea uno nuovo. Opzioni e conseguenze in `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`.
2. **Scadenze del pagamento secondo la risposta C8 del 5/11.** Se firma + 15 giorni cade dopo il saldo, acconto e saldo scadono entrambi a firma + 15 giorni (firma il 13/11: entrambi il 28/11). Sostituisce il «tagliata al saldo» di `operazioni-api.md`. Importi: acconto 30% dell'imponibile arrotondato al centesimo (la percentuale è `COND-ACCONTO`), saldo per differenza.
3. **Preventivo scaduto.** Non si approva e non si firma (`409` «Preventivo scaduto», senza punto finale, come nella specifica). Il preventivo nuovo annulla un preventivo scaduto o una bozza sullo stesso stand nella sua transazione (la strada indicata dalla task, al posto del cambio dell'indice): nessuna migrazione.
4. **Transazione e controllo delle sponsorizzazioni.** La disponibilità si conta dopo aver scritto testata e righe, comprese le righe appena scritte, e se è superata la transazione si annulla. In questo modo l'ultima verifica non può essere saltata e la prova della transazione prova qualcosa di vero (una verifica fatta prima di scrivere non avrebbe lasciato niente da annullare).
5. **Ordine degli errori:** contratto, stand o espositore non trovato (`404`), poi dati non validi (`422`), poi stato (`409`). Per la firma: prima la data (`422`), poi stato, scadenza e data limite (`409`).
6. **La data limite delle vendite si confronta con la data di firma** (il giorno limite compreso), e le date di firma e di pagamento non si confrontano con oggi: una firma o un pagamento si possono registrare anche con una data passata o futura. Se la data limite dell'edizione è vuota non ci sono limiti.
7. **«Oggi» è la data del database nel fuso di Milano**, la stessa per la firma, i ritardi e la validità del preventivo.
8. **Stati.** `acconto pagato` e `saldato` si ricavano dalle date dei pagamenti (se c'è la data del saldo `saldato`, anche se manca quella dell'acconto, come nei contratti storici con l'acconto senza data e il saldo pagato). `GET /api/contratti` non mostra mai la `bozza` (esiste solo nell'app); un `stato` sconosciuto dà un elenco vuoto.
9. **`rinnovo`** è vero se lo stesso espositore ha un contratto firmato nell'edizione precedente (`rinnovo = 1` vuol dire «ha già esposto prima», risposta del cliente del 5/11).
10. **Righe del preventivo.** Una voce una volta sola, quantità intera di almeno 1, un solo allaccio elettrico (un `EX-EL…` con quantità 1: sono 146 + 52 righe su 198 contratti nei dati, mai due). Un codice `SPAZIO-…` o `MAGG-…` dal client non vale: le due voci le aggiunge il server dallo stand.
11. **Forma delle risposte.** Quella della specifica: `registraPagamento` risponde `{pagamento, contratto}` e non il corpo piatto con `stato_contratto` di `operazioni-api.md`. Il contratto porta sempre anche `espositore` con l'email del referente (serve ai flussi di M5). `iva_eur`, `totale_con_iva_eur` e `valido_fino_al` solo in `creaPreventivo`.
12. **Un corpo non valido risponde `422`** (la specifica non prevede il `400`), solo per le chiamate `/api/`.
13. **Nel codice restano** il tetto del 20% dello sconto e gli scarti di 15 e 30 giorni delle scadenze: l'edizione non ha colonne per questi. Tutto il resto viene dal database.
14. **Nessuna modifica a schema né contratto.** V009 (contatori della qualità) c'è già: una migrazione nuova sarebbe V010, e non è servita.

## Cosa resta aperto

- **I colleghi devono leggere che `rifiutato` annulla.** Le note «Novità del 10/11» sono scritte nelle loro task: Babacar (flusso di approvazione, M5 - T1), Andrea Asselle (app, M4 - T2 e M4 - T3: «riapri» un rifiuto vuol dire creare un nuovo preventivo con gli stessi dati) e Vincenzo (API finta, M3 - T6: l'esito `rifiutato` deve restituire `annullato`). Andrea Comin (M3 - T10) può spostare il connector sull'API vera.
- **Il commento dell'approvatore non si legge dall'API.** Sta nel database ma la specifica non ha un campo: chi vuole mostrarlo chiede una versione 1.2.0 con due campi facoltativi, solo con il sì di Firas.
- **Un preventivo scaduto si legge com'è scritto.** `GET /api/contratti` non ha `valido_fino_al` (la specifica lo dà solo nella risposta di `creaPreventivo`), quindi un preventivo `in approvazione` scaduto si distingue solo provando ad approvarlo (`409` «Preventivo scaduto»). Se all'app serve saperlo prima, serve un campo (1.2.0).
- **Dati veri.** Quando M2 - T9 sarà unita, ripetere una volta la chiamata vera sui dati caricati (stesso script usato qui) e guardare `GET /api/contratti` sui 198 contratti storici e sugli 8 saldi senza data.
- **Aliquota IVA.** 0,22, da confermare con il cliente: è un parametro dell'edizione (`pulito.edizione.aliquota_iva`), non serve toccare il codice.
- **Prove in parallelo.** Nessuna prova lancia due preventivi insieme sullo stesso stand: la protezione c'è (avviso del database e indice univoco) ma non è provata sotto carico.
- **Disdetta** di un contratto firmato: fuori dalla prima versione (risposta del 5/11).
- **`prova.sh`** dice «migrazioni V001-V008» nel suo commento iniziale ma applica tutte le `V*.sql` (anche V009): non cambia l'esito, il commento si aggiorna alla prossima modifica dello script.

## Aggiornamento del 21/11/2026

Il 21/11 ho ricontrollato questo lavoro dopo che M2 - T9 (dati commerciali) e le altre task sono state unite, con `bash api/arcade/prova.sh` e con una chiamata vera sui dati veri. Il codice di M3 - T9 non aveva difetti: le correzioni sono in un ramo a parte (`m3-t9-correzioni-dopo-il-controllo-del-21-11`), e il contratto è ora la 1.2.0 (`docs/decisioni/2026-11-21-contratto-1-2-0.md`).

- **La suite.** 237 test, 0 falliti, prima delle correzioni: i 194 di questo documento (stesso numero per ogni classe) più 43 di anomalie e visite di Alessio. Con le correzioni, 250 (10 di `Contratto120Test` e 3 di `ConcorrenzaTest`).
- **I dati veri** (chiusa la voce «Dati veri» di «Cosa resta aperto»). Su un database nuovo con V001–V017, dopo biglietteria, tornelli e commerciale, `GET /api/contratti` restituisce **198 contratti**: 2024 (85 saldati e 3 con l'acconto pagato) e 2025 (105 saldati e 5 con l'acconto pagato). Gli **8 saldi senza data sono tutti `in_ritardo`**, con 731 giorni nel 2024 e 367 nel 2025, e sono i contratti «acconto pagato». I contratti con almeno un pagamento in ritardo sono **168**, e un conto separato in SQL (pagato dopo la scadenza, oppure aperto con la scadenza passata) dà lo stesso numero, 168; 166 hanno un pagamento pagato in ritardo. Il preventivo di controllo su `P1-A07` dà imponibile 30.704,40 €, IVA 6.754,97 €, valido fino a 30 giorni dopo; la firma del 21/11 dà acconto e saldo entrambi il 6/12 (firma + 15 giorni, perché il saldo del 2026 è già passato), 9.211,32 € e 21.493,08 €. `registraPagamento` risponde `{pagamento, contratto}`. Il rifiuto porta il contratto a `annullato`, lo stand torna libero e un nuovo preventivo sullo stesso stand passa.
- **Le richieste in parallelo** (chiusa la voce «Prove in parallelo»). `ConcorrenzaTest` lancia le richieste insieme da thread diversi: 12 preventivi sullo stesso stand danno un `201` e undici `409`; sei firme sullo stesso contratto un `200` e cinque `409`; sei pagamenti dell'acconto un `201` e cinque `409`, e nel database restano un solo contratto vivo sullo stand, due scadenze e un solo acconto pagato. **Rimetti il difetto:** senza `pg_advisory_xact_lock` e senza i due `FOR UPDATE` le tre prove falliscono (preventivi e firme rispondono `500` dal database, i pagamenti escono tutti e sei `201`); ho rimesso il codice e l'ho confrontato byte per byte con la copia. La stessa prova, con un database vero e la stessa API, è stata fatta anche a mano con `node` sull'API avviata come in esercizio: stessi esiti.
- **Il commento dell'approvatore** (chiusa la voce «Il commento dell'approvatore non si legge dall'API») e **il preventivo scaduto** (chiusa la voce «Un preventivo scaduto si legge com'è scritto»): con la 1.2.0 `Contratto` ha `approvato_da`, `commento_approvazione` e, in ogni preventivo non firmato, `valido_fino_al`.
- **`prova.sh`**: il commento iniziale dice «tutte le migrazioni», non «V001-V008».
- **Ancora aperto:** l'aliquota IVA (0,22) da confermare con il cliente e la disdetta di un contratto firmato, fuori dalla prima versione.
