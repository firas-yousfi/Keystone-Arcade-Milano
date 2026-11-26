# M2 - T16 · Rapporto di qualità dei dati

Autore: Vincenzo Angellotti (BID) · fatto il 18/11/2026 (entro 20/11) · ramo `m2-t16-rapporto-di-qualita-dei-dati`

Il rapporto «anomalie trovate e gestite»: per ogni fonte e regola quante righe sono state lette, corrette, mandate in
quarantena o escluse, prima e dopo la pulizia, e le anomalie ancora da gestire. **La sezione «Il rapporto» qui sotto
non è scritta a mano**: la genera `node caricamento/qualita/rapporto.mjs` dalle viste del database, e un secondo lancio
non la cambia. Il resto di questo documento (cosa ho fatto, come l'ho provato, cosa resta aperto) è scritto a mano.
La vista dei rinnovi ha il suo documento: `docs/lavoro-svolto/M2/vista-rinnovi.md`.

## Cosa ho fatto

- **Dipendenze.** M2 - T6, T7, T8, T10, T12 e T15 sono spuntate. **M2 - T9 no**, ma il caricamento del commerciale è
  unito (#168, #170): sono andato avanti, ed è nei punti aperti.
- **Il database.** Solo il Docker locale (`db/.env` senza `DB_HOST`). Prima l'ho ricreato da zero con V001–V012 e ho
  ricaricato biglietteria, tornelli, commerciale, visite e contatti.
- **`db/migrazioni/V013__rapporto_qualita_e_rinnovi.sql`**, tre viste e nessuna tabella:
  - `qualita.riepilogo_fonti`: per ogni fonte righe grezze (prima), pulite (dopo), in quarantena, voci di
    quarantena, escluse, da gestire, e `torna` (grezzo = pulito + quarantena). Una riga in quarantena conta una volta
    anche se più regole la riguardano (la riga da 912 delle visite ha due voci);
  - `qualita.rapporto`: per ogni fonte e regola i contatori degli adattatori (`qualita.conteggio_regola`), le voci di
    quarantena per stato e il prima e dopo della fonte. Tutte le regole della fonte compaiono, anche quelle senza
    contatore (`contata` falso), per non nascondere niente;
  - `kpi.rinnovi` (sotto e in `vista-rinnovi.md`).
  - **`qualita.riepilogo_fonti` e `qualita.rapporto` aspettano il sì di Firas**: le chiede la task, ma dopo il
    congelamento ogni vista nuova è una migrazione. Per `kpi.rinnovi` il sì è la decisione del 2/11.
- **I contatori del commerciale.** `caricamento/commerciale/carica.mjs` (Andrea Comin e Alessio, #168 e #170) scriveva
  i contatori solo per Q-COM-04, 05, 06, 10 e 12. Ho aggiunto Q-COM-11 (saldo senza data e acconto pagato: 8 crediti
  aperti) e Q-COM-13 (saldo pagato dopo l'apertura: 25), contati dai file che la preparazione scrive già
  (`output/pagamenti.csv`, `output/controllo_saldi_tardivi.csv`). **Non cambia niente di quello che si carica**: grezzo,
  pulito e quarantena restano uguali, provato con `npm run commerciale` («Tutto torna») e con
  `db/prova/controlli-commerciale.sql`. Q-COM-13 dice «≥ giorno di apertura», la preparazione conta «>»: nessun saldo
  cade proprio il giorno di apertura, quindi i numeri sono gli stessi.
- **`caricamento/qualita/`**: `rapporto.mjs` (genera il rapporto), `prova.mjs` (la prova), `LEGGIMI.md`; in
  `caricamento/package.json` gli script `rapporto` e `rapporto:prova`.
- **Il commerciale nel bilancio.** La quarantena del commerciale tocca una parte del contratto (l'acconto), non la
  riga: i 198 contratti restano tutti nel pulito e le 10 parti in quarantena si contano nella riga «pagamenti»
  (2 per contratto: 396 = 386 + 10). Nel pulito si contano solo le righe che vengono dal file: un contratto venduto dal
  sistema (su Azure ce n'è uno in più) non è una riga del file e non entra nel bilancio.
- Nel rapporto non ci sono nomi, e-mail o contenuto delle righe: solo fonti, codici e descrizioni delle regole,
  conteggi, motivi e proposte.

## Perché il «Fatto quando» su due punti è superato

Il «Fatto quando» della task dice ancora «i pagamenti anomali dei contratti (8 + 8 + 2)» e «i 3 collegamenti dei
contratti 2024 senza prova (Q-COM-06)» in quarantena. Valgono invece:

- **La Novità del 5/11 nella stessa task** (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`):
  gli 8 saldi senza data non sono quarantena ma **crediti aperti**, contati a parte con il motivo (Q-COM-11: 8); i 3
  collegamenti dei contratti 2024 non sono più in quarantena (Q-COM-06 a zero), perché il cliente li ha confermati.
- **Il #170** (caricamento commerciale): 88 contratti 2024 su 88 collegati a un espositore (65 per nome uguale, 14
  senza forma giuridica, 6 per lo stesso stand del 2025, 3 per conferma del cliente), nessuno in quarantena.

Quindi in quarantena per il commerciale restano **8 acconti senza data (Q-COM-10) e 2 acconti pagati dopo il saldo
(Q-COM-12)**. I 3 contratti 2024 di allora (C2024-0028, C2024-0037, C2024-0056) ora sono collegati e in `kpi.rinnovi`
risultano fra i persi, perché non hanno un contratto 2025: la frase della task «restano fra i persi» vale ancora.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| Righe grezze: biglietteria, tornelli, visite, contratti, righe di contratto | 35.719 e 42.556; 46.824 e 55.992; 2.451; 198; 950 |
| Per ogni fonte grezzo = pulito + quarantena | sì, per tutte le 12 righe del riepilogo |
| Contatti | 1.707 = 1.684 + 23 (9 Q-CON-02, 14 Q-CON-03); Q-CON-04 38 righe, 18 con `primo_contatto_in_fiera` = no |
| Quarantena nota | la riga da 912 (1 riga, 2 voci); 35 + 35 Q-TOR-06; commerciale 8 Q-COM-10 + 2 Q-COM-12; Q-COM-06 a zero |
| Contate a parte | 8 crediti aperti (Q-COM-11), 25 saldi dopo l'apertura (Q-COM-13) |
| `kpi.rinnovi` 2024 → 2025 | tornati 70 su 88 (79,5%), persi 18 per 131.210 €, nuovi 40 per 195.684 € (195.684,45); rinnovo dichiarato sempre coerente |
| `node caricamento/qualita/rapporto.mjs` lanciato due volte | il secondo lancio: «nessuna differenza»; `git diff --stat` vuoto |
| Database ricreato da zero con V001–V013 e ricaricato | `node qualita/rapporto.mjs --controlla`: «Il rapporto è aggiornato» |
| `npm run rapporto:prova -- --tutto` | uscita 0: 11 controlli, i due difetti visti sulla copia, copia cancellata, database vero identico |
| Nel rapporto niente e-mail né nomi | nessuna «@» e nessuno dei nomi ed e-mail di espositori e referenti dell'anagrafica |
| Le prove degli adattatori (`biglietteria:prova`, `tornelli:prova`, `visite:prova`, `contatti:prova`), `db/prove/kpi_parte1.sql`, `db/prova/controlli-*.sql` | riuscite: V013 e i due contatori nuovi non cambiano niente |

**I difetti rimessi**, su una copia del database (`CREATE DATABASE arcade_prova_rapporto TEMPLATE …`), ognuno in una
transazione annullata:

- **una riga tolta dalla quarantena** (tornelli 2025, Q-TOR-06): la prova se ne accorge («nessuna riga si perde») e il
  rapporto mostra la differenza: `| tornelli_2025 | letture ai varchi | 55.992 | 55.957 | 34 | 0 | 34 | **NO** (55.992 ≠ 55.957 + 34) |`;
- **un `rinnovo` cambiato** (un contratto 2025 «tornato» con `rinnovo` = 0): la prova se ne accorge e il rapporto mostra
  **1** nella colonna «Rinnovo dichiarato diverso dallo stato».

## Cosa resta aperto

1. **La spunta di M2 - T9** è di Firas: il caricamento commerciale è unito (#168, #170), la casella no.
2. **Il sì di Firas per `qualita.riepilogo_fonti` e `qualita.rapporto`** in V013 (per `kpi.rinnovi` c'è la decisione
   del 2/11). Se non le vuole, si tolgono da V013 prima di unire.
3. **Da avvisare Alessio** (#168, #170): ho aggiunto i contatori di Q-COM-11 e Q-COM-13 in
   `caricamento/commerciale/carica.mjs`. Restano 11 regole Q-COM senza contatore (prima erano 13): Q-COM-01, 02, 03,
   07, 08, 09, 14, 15, 16, 17 e 18. Nel rapporto sono «non contata». Per Q-COM-10 e Q-COM-12 «viste» conta tutti i 198 contratti, mentre
   gli altri adattatori contano le righe a cui la regola si applica.
4. **Su Azure V013 è applicata (18/11). Q-COM-11 e Q-COM-13 risultano «non contata»**: il commerciale non si può
   rilanciare finché il suo controllo finale conta anche i contratti venduti dal sistema (199 invece di 198), quindi i
   due contatori nuovi non sono stati scritti. Per questo su Azure `npm run rapporto:prova` dà due errori attesi.
5. **Il «Fatto quando» della task** va allineato alla Novità del 5/11 (sopra).
6. **`db/prove/vincoli.sql`** non riesce dalla V010 (già nei punti aperti di M2 - T12, da segnalare ad Alessio).
7. **Le anomalie da gestire** sono 105 voci (sotto): le gestisce l'ufficio dalla coda (M4 - T6).

## Il rapporto

<!-- INIZIO RAPPORTO GENERATO: non modificare a mano, si rigenera con `npm run rapporto` (cartella caricamento/) -->

### Riepilogo per fonte

Prima = righe del file del cliente (grezzo); dopo = righe nel pulito. Una riga in quarantena conta una volta anche se più regole la riguardano. Le escluse sono righe della quarantena che l'ufficio ha escluso.

| Fonte | Che cosa | Prima (grezzo) | Dopo (pulito) | In quarantena | Escluse | Voci da gestire | Grezzo = pulito + quarantena |
|---|---|---|---|---|---|---|---|
| biglietteria_2024 | biglietti venduti | 35.719 | 35.719 | 0 | 0 | 0 | sì |
| biglietteria_2025 | biglietti venduti | 42.556 | 42.556 | 0 | 0 | 0 | sì |
| tornelli_2024 | letture ai varchi | 46.824 | 46.789 | 35 | 0 | 35 | sì |
| tornelli_2025 | letture ai varchi | 55.992 | 55.957 | 35 | 0 | 35 | sì |
| visite_stand_2025 | conteggi orari agli stand | 2.451 | 2.450 | 1 | 0 | 2 | sì |
| contatti_2025 | contatti agli stand | 1.707 | 1.684 | 23 | 0 | 23 | sì |
| commerciale | contratti | 198 | 198 | 0 | 0 | 0 | sì |
| commerciale | pagamenti (acconto e saldo di ogni contratto) | 396 | 386 | 10 | 0 | 10 | sì |
| commerciale | righe di contratto | 950 | 950 | 0 | 0 | 0 | sì |
| commerciale | espositori | 135 | 135 | 0 | 0 | 0 | sì |
| commerciale | stand (planimetria) | 130 | 130 | 0 | 0 | 0 | sì |
| commerciale | voci del listino 2026 | 20 | 20 | 0 | 0 | 0 | sì |

**Nessuna riga si perde**: per tutte le 12 righe del riepilogo grezzo = pulito + quarantena.

### Per fonte e regola

Viste = righe a cui la regola si applica; corrette = righe in cui la regola ha cambiato un valore o scritto una decisione nel pulito; in quarantena = righe che la regola ha messo da parte (i contatori li scrive ogni adattatore). «non contata»: l'adattatore non scrive il contatore di quella regola.

#### biglietteria_2024 · biglietti venduti: prima 35.719, dopo 35.719

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-BIG-01 | `Tipo biglietto` in (`Intero`, `Ridotto`, `Omaggio U8`, `Abb. 3gg`, `Family`, `Business`, `VIP`, `Stampa`) | si corregge | 35.719 | 35.719 | 0 | 0 | 0 |
| Q-BIG-02 | `Tipo biglietto` non è fra gli 8 nomi 2025, dopo Q-BIG-01 | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-03 | `Fascia eta titolare` = `''` | regola | 1.382 | 1.315 | 0 | 0 | 0 |
| Q-BIG-04 | `Fascia eta titolare` = `famiglia` (compare solo sui biglietti Family) | regola | 2.327 | 2.327 | 0 | 0 | 0 |
| Q-BIG-05 | `Tipo biglietto` in (`Business Day (venerdì mattina)`, `Accredito stampa`) e `Fascia eta titolare` = `''` | regola | 67 | 67 | 0 | 0 | 0 |
| Q-BIG-06 | (`Tipo biglietto` = `Giornaliero intero` e `Fascia eta titolare` = `8-13`) oppure (`Tipo biglietto` = `Giornaliero ridotto 8-14 anni` e `Fascia eta titolare` = `14-17`) | regola | 3.340 | 0 | 0 | 0 | 0 |
| Q-BIG-07 | `Provincia` diverso da `''` e non formato da due lettere maiuscole (per esempio `MILANO`, `Milano`, `Monza e Brianza`) | si corregge | 13.383 | 13.383 | 0 | 0 | 0 |
| Q-BIG-08 | `Provincia` diverso da `''` e non presente nella tabella «Province», né come sigla né come nome | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-09 | `Provincia` = `''` | regola | 2.158 | 2.158 | 0 | 0 | 0 |
| Q-BIG-10 | `Giorno valido` = `3 giorni` (tutti e soli i biglietti `Abb. 3gg` e `Abbonamento 3 giorni`) | regola | 5.602 | 5.602 | 0 | 0 | 0 |
| Q-BIG-11 | `Giorno valido` nella forma `gg/mm/aaaa` | si corregge | 30.117 | 30.117 | 0 | 0 | 0 |
| Q-BIG-12 | `Data acquisto` nella forma `gg/mm/aaaa hh:mm` | si corregge | 35.719 | 35.719 | 0 | 0 | 0 |
| Q-BIG-13 | `Prezzo` contiene la virgola decimale (per esempio `20,00`) | si corregge | 35.719 | 35.719 | 0 | 0 | 0 |
| Q-BIG-14 | `Codice sconto` = `EARLY10` | regola | 3.124 | 0 | 0 | 0 | 0 |
| Q-BIG-15 | `Codice sconto` in (`SCUOLA`, `STUDENTI`) | regola | 6.184 | 0 | 0 | 0 | 0 |
| Q-BIG-16 | `Prezzo` = `0,00` e `Codice sconto` diverso da `''` | regola | 678 | 0 | 0 | 0 | 0 |
| Q-BIG-17 | `Tipo biglietto` in (`Family`, `Family 2 adulti + 2 ragazzi`): `Persone` = 4 | regola | 2.420 | 0 | 0 | 0 | 0 |
| Q-BIG-18 | il file 2024 è ASCII, il 2025 è UTF-8 (per esempio «venerdì» in `Tipo biglietto`) | si corregge | 35.719 | 0 | 0 | 0 | 0 |
| Q-BIG-19 | `Provincia` = `NA` | regola | 442 | 0 | 0 | 0 | 0 |
| Q-BIG-20 | uno dei campi obbligatori è vuoto (`Fascia eta titolare`, `Provincia` e `Codice sconto` possono esserlo) | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-21 | un valore non si legge nel formato atteso o non è fra quelli ammessi: data o prezzo illeggibili, `Persone` non intero positivo o diverso da quelle del tipo, `Canale` o fascia fuori elenco, `Giorno valido` che non è una data né `3 giorni` o non è adatto al tipo | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-22 | `ID biglietto` presente in più righe del file, o già usato in un'altra edizione; `ID ordine` già usato in un'altra edizione, oppure con data di acquisto, canale o codice sconto diversi fra i suoi biglietti | quarantena | 0 | 0 | 0 | 0 | 0 |

#### biglietteria_2025 · biglietti venduti: prima 42.556, dopo 42.556

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-BIG-01 | `Tipo biglietto` in (`Intero`, `Ridotto`, `Omaggio U8`, `Abb. 3gg`, `Family`, `Business`, `VIP`, `Stampa`) | si corregge | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-02 | `Tipo biglietto` non è fra gli 8 nomi 2025, dopo Q-BIG-01 | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-03 | `Fascia eta titolare` = `''` | regola | 1.719 | 1.637 | 0 | 0 | 0 |
| Q-BIG-04 | `Fascia eta titolare` = `famiglia` (compare solo sui biglietti Family) | regola | 2.794 | 2.794 | 0 | 0 | 0 |
| Q-BIG-05 | `Tipo biglietto` in (`Business Day (venerdì mattina)`, `Accredito stampa`) e `Fascia eta titolare` = `''` | regola | 82 | 82 | 0 | 0 | 0 |
| Q-BIG-06 | (`Tipo biglietto` = `Giornaliero intero` e `Fascia eta titolare` = `8-13`) oppure (`Tipo biglietto` = `Giornaliero ridotto 8-14 anni` e `Fascia eta titolare` = `14-17`) | regola | 3.944 | 0 | 0 | 0 | 0 |
| Q-BIG-07 | `Provincia` diverso da `''` e non formato da due lettere maiuscole (per esempio `MILANO`, `Milano`, `Monza e Brianza`) | si corregge | 16.133 | 16.133 | 0 | 0 | 0 |
| Q-BIG-08 | `Provincia` diverso da `''` e non presente nella tabella «Province», né come sigla né come nome | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-09 | `Provincia` = `''` | regola | 2.525 | 2.525 | 0 | 0 | 0 |
| Q-BIG-10 | `Giorno valido` = `3 giorni` (tutti e soli i biglietti `Abb. 3gg` e `Abbonamento 3 giorni`) | regola | 6.815 | 6.815 | 0 | 0 | 0 |
| Q-BIG-11 | `Giorno valido` nella forma `gg/mm/aaaa` | si corregge | 35.741 | 35.741 | 0 | 0 | 0 |
| Q-BIG-12 | `Data acquisto` nella forma `gg/mm/aaaa hh:mm` | si corregge | 42.556 | 42.556 | 0 | 0 | 0 |
| Q-BIG-13 | `Prezzo` contiene la virgola decimale (per esempio `20,00`) | si corregge | 42.556 | 42.556 | 0 | 0 | 0 |
| Q-BIG-14 | `Codice sconto` = `EARLY10` | regola | 3.708 | 0 | 0 | 0 | 0 |
| Q-BIG-15 | `Codice sconto` in (`SCUOLA`, `STUDENTI`) | regola | 7.562 | 0 | 0 | 0 | 0 |
| Q-BIG-16 | `Prezzo` = `0,00` e `Codice sconto` diverso da `''` | regola | 760 | 0 | 0 | 0 | 0 |
| Q-BIG-17 | `Tipo biglietto` in (`Family`, `Family 2 adulti + 2 ragazzi`): `Persone` = 4 | regola | 2.901 | 0 | 0 | 0 | 0 |
| Q-BIG-18 | il file 2024 è ASCII, il 2025 è UTF-8 (per esempio «venerdì» in `Tipo biglietto`) | si corregge | 42.556 | 1.663 | 0 | 0 | 0 |
| Q-BIG-19 | `Provincia` = `NA` | regola | 535 | 0 | 0 | 0 | 0 |
| Q-BIG-20 | uno dei campi obbligatori è vuoto (`Fascia eta titolare`, `Provincia` e `Codice sconto` possono esserlo) | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-21 | un valore non si legge nel formato atteso o non è fra quelli ammessi: data o prezzo illeggibili, `Persone` non intero positivo o diverso da quelle del tipo, `Canale` o fascia fuori elenco, `Giorno valido` che non è una data né `3 giorni` o non è adatto al tipo | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-BIG-22 | `ID biglietto` presente in più righe del file, o già usato in un'altra edizione; `ID ordine` già usato in un'altra edizione, oppure con data di acquisto, canale o codice sconto diversi fra i suoi biglietti | quarantena | 0 | 0 | 0 | 0 | 0 |

#### tornelli_2024 · letture ai varchi: prima 46.824, dopo 46.789

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-TOR-01 | 2024: separatore `;`, data `gg/mm/aaaa` e ora `hh:mm:ss` in due colonne. 2025: separatore `,`, una colonna `timestamp_utc` `aaaa-mm-ggThh:mm:ssZ` | si corregge | 46.824 | 46.824 | 0 | 0 | 0 |
| Q-TOR-02 | `varco` in (`P1 Nord`, `P1 Sud`, `P2 Ovest`, `P3 Est`) | si corregge | 46.824 | 46.824 | 0 | 0 | 0 |
| Q-TOR-03 | `esito` in (`1`, `0`) | si corregge | 46.824 | 46.824 | 0 | 0 | 0 |
| Q-TOR-04 | ogni riga del 2025: l'istante è in UTC (finisce con `Z`) | si corregge | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-05 | `esito` = `0` oppure `result` = `KO` | regola | 230 | 195 | 0 | 0 | 0 |
| Q-TOR-06 | il codice non esiste in `ID biglietto` della biglietteria dello stesso anno. Per le letture dell'API solo se il varco le ha respinte: quelle accettate contano subito (risposta del cliente del 26/11, Q-ING-01) | quarantena | 35 | 0 | 35 | 35 | 0 |
| Q-TOR-07 | lettura accettata, `Giorno valido` diverso da `3 giorni` e giorno della lettura diverso da `Giorno valido` | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-08 | lettura accettata di un `Business Day (venerdì mattina)`, nel giorno diverso dal venerdì oppure dopo le 12:00 (dalle 12:01 in poi: il minuto 12:00 è compreso; regola del cliente del 5/11) | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-09 | lettura accettata con lo stesso codice e lo stesso varco di una lettura accettata al massimo 10 secondi prima (la finestra è un parametro dell'adattatore) | regola | 924 | 924 | 0 | 0 | 0 |
| Q-TOR-10 | lettura accettata di un biglietto non Family, non la prima del giorno per quel codice e non doppia (Q-TOR-09) | regola | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-11 | lettura accettata di un biglietto Family, non la prima del giorno e non doppia: è un componente del gruppo e conta una persona, come la prima lettura, fino a `Persone` letture al giorno; le letture oltre sono rientri (regola del cliente del 5/11) | regola | 6.232 | 6.232 | 0 | 0 | 0 |
| Q-TOR-12 | prima lettura accettata del giorno di un `Abbonamento 3 giorni` | regola | 10.406 | 0 | 0 | 0 | 0 |
| Q-TOR-13 | nei file ci sono solo ingressi: nessun varco o esito di uscita | regola | 46.824 | 0 | 0 | 0 | 0 |
| Q-TOR-14 | lettura accettata con istante precedente alla `Data acquisto` del biglietto | si segnala | 6.042 | 0 | 0 | 0 | 0 |

#### tornelli_2025 · letture ai varchi: prima 55.992, dopo 55.957

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-TOR-01 | 2024: separatore `;`, data `gg/mm/aaaa` e ora `hh:mm:ss` in due colonne. 2025: separatore `,`, una colonna `timestamp_utc` `aaaa-mm-ggThh:mm:ssZ` | si corregge | 55.992 | 55.992 | 0 | 0 | 0 |
| Q-TOR-02 | `varco` in (`P1 Nord`, `P1 Sud`, `P2 Ovest`, `P3 Est`) | si corregge | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-03 | `esito` in (`1`, `0`) | si corregge | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-04 | ogni riga del 2025: l'istante è in UTC (finisce con `Z`) | si corregge | 55.992 | 55.992 | 0 | 0 | 0 |
| Q-TOR-05 | `esito` = `0` oppure `result` = `KO` | regola | 256 | 221 | 0 | 0 | 0 |
| Q-TOR-06 | il codice non esiste in `ID biglietto` della biglietteria dello stesso anno. Per le letture dell'API solo se il varco le ha respinte: quelle accettate contano subito (risposta del cliente del 26/11, Q-ING-01) | quarantena | 35 | 0 | 35 | 35 | 0 |
| Q-TOR-07 | lettura accettata, `Giorno valido` diverso da `3 giorni` e giorno della lettura diverso da `Giorno valido` | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-08 | lettura accettata di un `Business Day (venerdì mattina)`, nel giorno diverso dal venerdì oppure dopo le 12:00 (dalle 12:01 in poi: il minuto 12:00 è compreso; regola del cliente del 5/11) | quarantena | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-09 | lettura accettata con lo stesso codice e lo stesso varco di una lettura accettata al massimo 10 secondi prima (la finestra è un parametro dell'adattatore) | regola | 1.117 | 1.117 | 0 | 0 | 0 |
| Q-TOR-10 | lettura accettata di un biglietto non Family, non la prima del giorno per quel codice e non doppia (Q-TOR-09) | regola | 0 | 0 | 0 | 0 | 0 |
| Q-TOR-11 | lettura accettata di un biglietto Family, non la prima del giorno e non doppia: è un componente del gruppo e conta una persona, come la prima lettura, fino a `Persone` letture al giorno; le letture oltre sono rientri (regola del cliente del 5/11) | regola | 7.521 | 7.521 | 0 | 0 | 0 |
| Q-TOR-12 | prima lettura accettata del giorno di un `Abbonamento 3 giorni` | regola | 12.612 | 0 | 0 | 0 | 0 |
| Q-TOR-13 | nei file ci sono solo ingressi: nessun varco o esito di uscita | regola | 55.992 | 0 | 0 | 0 | 0 |
| Q-TOR-14 | lettura accettata con istante precedente alla `Data acquisto` del biglietto | si segnala | 7.488 | 0 | 0 | 0 | 0 |

#### visite_stand_2025 · conteggi orari agli stand: prima 2.451, dopo 2.450

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-VIS-01 | `ora` < `09:00` oppure `ora` > `18:00` | quarantena | 1 | 0 | 1 | 1 | 0 |
| Q-VIS-02 | `scansioni` > 10 × media di `scansioni` delle altre righe dello stesso `codice_stand` | quarantena | 1 | 0 | 1 | 1 | 0 |
| Q-VIS-03 | stand con un contratto 2025 che non compare in nessuna riga di `visite_stand_2025.csv` | regola | 26 | 0 | 0 | 0 | 0 |
| Q-VIS-04 | per uno stand che ha dati, una combinazione giorno (19, 20, 21/12/2025) × ora (09:00…18:00) senza riga | regola | 70 | 0 | 0 | 0 | 0 |
| Q-VIS-05 | `scansioni` = 0 | regola | 159 | 0 | 0 | 0 | 0 |
| Q-VIS-06 | ogni riga è il totale di un'ora per uno stand, non una singola scansione | regola | 2.451 | 0 | 0 | 0 | 0 |
| Q-VIS-07 | `codice_stand` non presente nel foglio `Planimetria` oppure senza contratto 2025 | quarantena | 0 | 0 | 0 | 0 | 0 |

#### contatti_2025 · contatti agli stand: prima 1.707, dopo 1.684

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-CON-01 (non vale più) | ogni riga del file | esclusione | 0 | 0 | 0 | 0 | 0 |
| Q-CON-02 | `consenso_marketing` = `''` (i valori sono solo `SI` e vuoto) | quarantena | 9 | 0 | 9 | 9 | 0 |
| Q-CON-03 | `fascia_eta` = `14-17` | quarantena | 14 | 0 | 14 | 14 | 0 |
| Q-CON-04 | stessa `email` (senza differenze di maiuscole) in più righe | regola | 38 | 18 | 0 | 0 | 0 |
| Q-CON-05 | stessa `email` (senza differenze di maiuscole) in più righe utilizzabili dello stesso `id_espositore` | quarantena | 0 | 0 | 0 | 0 | 0 |

#### commerciale · contratti: prima 198, dopo 198

| Regola | Che cosa controlla | Trattamento | Viste | Corrette | In quarantena | Da gestire | Escluse |
|---|---|---|---|---|---|---|---|
| Q-COM-01 | la cella è un numero (numero seriale Excel) | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-02 | la cella è testo vuoto `''` invece di una data | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-03 | `edizione` = 2024 e `id_espositore` = `''` e `partita_iva` = `''` | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-04 | i due nomi sono uguali dopo averli scritti in minuscolo e tolto punteggiatura e spazi, con un solo espositore che corrisponde | si corregge | 88 | 65 | 0 | 0 | 0 |
| Q-COM-05 | nessun aggancio con Q-COM-04, ma i nomi sono uguali togliendo in fondo la forma giuridica (`S.r.l.`, `S.r.l.s.`, `S.p.A.`, `APS` e le varianti `srl`, `srls`) | si corregge | 23 | 14 | 0 | 0 | 0 |
| Q-COM-06 | contratto 2024 che non si aggancia né con Q-COM-04 né con Q-COM-05 | quarantena | 9 | 9 | 0 | 0 | 0 |
| Q-COM-07 | `edizione` = 2024 e `ragione_sociale` tutto in maiuscolo (nell'anagrafica non ce n'è nessuno) | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-08 | `codice_voce` = `SPAZIO` (nel `Listino_2026` ci sono solo `SPAZIO-P1`, `SPAZIO-P2`, `SPAZIO-P3`) | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-09 | `codice_voce` = `MAGG` (nel `Listino_2026` ci sono solo `MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`) | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-10 | `acconto_pagato_il` mancante (Q-COM-02) e `saldo_pagato_il` con una data | quarantena | 198 | 0 | 8 | 8 | 0 |
| Q-COM-11 | `saldo_pagato_il` mancante (Q-COM-02) e `acconto_pagato_il` con una data | si segnala | 8 | 0 | 0 | 0 | 0 |
| Q-COM-12 | `acconto_pagato_il` > `saldo_pagato_il` | quarantena | 198 | 0 | 2 | 2 | 0 |
| Q-COM-13 | `saldo_pagato_il` ≥ giorno di apertura dell'edizione (20/12/2024, 19/12/2025) | si segnala | 25 | 0 | 0 | 0 | 0 |
| Q-COM-14 | `acconto_scadenza` > `saldo_scadenza` | si segnala | non contata | — | — | 0 | 0 |
| Q-COM-15 | `rinnovo` è testo `0` o `1` | si corregge | non contata | — | — | 0 | 0 |
| Q-COM-16 | `codice_stand` non presente in `Planimetria`, oppure `attivo_dal` > `edizione` | quarantena | non contata | — | — | 0 | 0 |
| Q-COM-17 | stessa coppia `edizione` e `codice_stand` in più contratti | quarantena | non contata | — | — | 0 | 0 |
| Q-COM-18 | `id_contratto` non presente in `Contratti`, oppure `codice_voce` non presente nel `Listino_2026` dopo Q-COM-08 e Q-COM-09 | quarantena | non contata | — | — | 0 | 0 |

### Contate a parte: segnalazioni che non sono quarantena

| Fonte | Regola | Che cosa | Righe |
|---|---|---|---|
| tornelli_2024 | Q-TOR-14 | lettura accettata con istante precedente alla `Data acquisto` del biglietto | 6.042 |
| tornelli_2025 | Q-TOR-14 | lettura accettata con istante precedente alla `Data acquisto` del biglietto | 7.488 |
| commerciale | Q-COM-11 | `saldo_pagato_il` mancante (Q-COM-02) e `acconto_pagato_il` con una data | 8 |
| commerciale | Q-COM-13 | `saldo_pagato_il` ≥ giorno di apertura dell'edizione (20/12/2024, 19/12/2025) | 25 |

### Anomalie ancora da gestire

Le voci di quarantena con stato `da_gestire`, per fonte e regola, con il motivo e la proposta per l'ufficio. Qui non c'è il contenuto delle righe: si legge nella coda delle anomalie (`quarantena.righe_da_gestire`).

| Fonte | Regola | Voci | Righe | Motivo | Proposta |
|---|---|---|---|---|---|
| commerciale | Q-COM-10 | 8 | 8 | Acconto senza data di pagamento, ma il saldo è pagato: non sappiamo se l'acconto è stato pagato. In attesa della risposta del cliente | Chiedere all'amministrazione la data in cui è stato pagato l'acconto |
| commerciale | Q-COM-12 | 2 | 2 | Acconto pagato dopo il saldo: l'ordine dei pagamenti non torna, da verificare | Controllare le date dei due pagamenti con l'amministrazione |
| contatti_2025 | Q-CON-02 | 9 | 9 | Nessun consenso: il contatto non si usa | Nessuna azione: senza consenso il contatto non si usa. Resta qui come traccia, senza e-mail. |
| contatti_2025 | Q-CON-03 | 14 | 14 | Fascia 14–17: il contatto di un minore non si usa | Nessuna azione: il contatto di un minore non si usa. L'e-mail resta solo nel file del cliente. |
| tornelli_2024 | Q-TOR-06 | 35 | 35 | Il codice letto al varco non è fra i biglietti venduti per questa edizione: tentativo respinto, non è un ingresso | Nessun ingresso da contare. Se il codice è di un biglietto venduto, chiedere alla biglietteria la riga che manca; altrimenti escludere la riga. |
| tornelli_2025 | Q-TOR-06 | 35 | 35 | Il codice letto al varco non è fra i biglietti venduti per questa edizione: tentativo respinto, non è un ingresso | Nessun ingresso da contare. Se il codice è di un biglietto venduto, chiedere alla biglietteria la riga che manca; altrimenti escludere la riga. |
| visite_stand_2025 | Q-VIS-01 | 1 | 1 | Scansioni registrate fuori dall'orario degli stand (09–18): probabile errore del lettore, da verificare | Il cliente (5/11) ha spiegato che le scansioni prima dell'apertura sono il test del dispositivo: escludere la riga dai conteggi. |
| visite_stand_2025 | Q-VIS-02 | 1 | 1 | Valore oltre dieci volte la media dello stand: da verificare prima di contarlo | Controllare con l'espositore; se è un test o un errore del lettore, escludere la riga. |

Totale: 105 voci da gestire.

### Rinnovi (`kpi.rinnovi`)

| Edizione | Tornati | Persi | Nuovi | Rinnovo dichiarato diverso dallo stato |
|---|---|---|---|---|
| 2024 → 2025 | 70 su 88 (79,5%) | 18 per 131.210 € | 40 per 195.684 € | nessuno |

<!-- FINE RAPPORTO GENERATO -->

**Aggiornamento del 21/11/2026.** Il sì di Firas per `qualita.riepilogo_fonti` e `qualita.rapporto` in V013 (punto 2 sopra) c'è: ha confermato V013 intera, con le tre viste (`docs/decisioni/2026-11-21-contratto-1-2-0.md`).
