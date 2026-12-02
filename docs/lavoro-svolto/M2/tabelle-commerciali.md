# M2 - T2 · Bozza tabelle commerciali

**Nota del 2/12/2026:** dal 5/11 la soglia di approvazione è il **10%** (`docs/lavoro-svolto/M1/aggiornamenti-del-5-11.md`): dove questo documento dice 5%, vale 10%.

Autore: Andrea Asselle (BAD) · fatto il 3/11/2026 · ramo `m2-t2-bozza-tabelle-commerciali`

Le sette tabelle del processo di vendita dello stand: espositore, stand, voce di listino, contratto, riga di contratto,
pagamento e prelazione. Le conosce chi vende gli stand: qui sono descritte colonna per colonna, con le regole che i dati
rispettano già, e il BID le trasforma in SQL in M2 - T3. Le usano anche M2 - T8 (aggancio dei contratti 2024) e M2 - T9
(caricamento).

**Marcatori.** Dove una cosa non è un fatto, ha un marcatore, lo stesso di M1 - T1:

- **ASSUNZIONE**: l'abbiamo scelta noi per poter andare avanti. Il cliente non l'ha detta.
- **IN ATTESA**: non lo sappiamo e la risposta spetta al cliente. Ha il codice della domanda (C6, C7, C8, C11).

Quello che non ha un marcatore sta nei fogli del cliente, nell'analisi o nelle regole di qualità, ed è stato controllato
sui dati (vedi «Come l'ho provato»).

**Fonti.** `dati/originali/ARCADE_Commerciale.xlsx`, fogli `Espositori`, `Planimetria`, `Listino_2026`, `Contratti` e
`Righe_contratto`, letti in sola lettura e senza ripulirli; `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1);
`docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5); `docs/lavoro-svolto/M1/regole-di-qualita.md` (M1 - T4, codici
`Q-COM-…`); `docs/lavoro-svolto/M2/dizionario-dati.md` (M2 - T1); analisi §8.2, §9.2 e §11;
`docs/decisioni/2026-11-02-sponsorizzazioni-senza-tabella.md`. Le date dell'xlsx sono numeri seriali Excel: qui sono
scritte gg/mm/aaaa e le colonne data sono di tipo data.

## Come si legge

- **Tipi.** `testo`, `numero`, `importo` (euro, due decimali), `data` e `sì/no`. «Testo, a scelta» è un testo con un
  elenco chiuso di valori, scritto nella descrizione. I tipi del database li sceglie M2 - T3.
  `sì/no` è un tipo in più rispetto ai quattro della task: serve a `rinnovo`, che nel foglio è vero o falso.
- **Obbligatoria.** «sì» vuol dire che la colonna deve sempre avere un valore. «no» vuol dire che può restare vuota.
- **Dal foglio.** Il foglio e la colonna da cui viene, oppure «nuova» se non esiste nei fogli. I nomi sono quelli dei
  fogli e del dizionario di M2 - T1; l'unico nome cambiato è `padiglione`, che nel dizionario è `codice_padiglione`.
- **Esempi.** Solo codici (`ESP001`, `C2025-0089`). Nomi, email e partite IVA dei fogli sono dati personali e non
  compaiono.

## 1. Mappa delle tabelle

| Tabella | Foglio | Righe nel foglio | A cosa serve |
|---|---|---|---|
| `espositore` | `Espositori` | 135 | Le aziende che espongono o sono in trattativa |
| `stand` | `Planimetria` | 130 | Gli stand della fiera, uguali in ogni edizione |
| `voce_listino` | `Listino_2026` | 20 | Le voci che si vendono (18) e le due condizioni del listino |
| `contratto` | `Contratti` | 198 | La vendita di uno stand a un espositore in un'edizione; il preventivo è un contratto in uno stato |
| `riga_contratto` | `Righe_contratto` | 950 | Le voci vendute in un contratto: area, maggiorazione, extra, sponsorizzazioni |
| `pagamento` | quattro date di `Contratti` | 380 con data | Acconto e saldo di un contratto: scadenza, importo, data di pagamento |
| `prelazione` | nessuno | 0 | Il diritto di tenere lo stesso stand nell'edizione successiva |

**Relazioni.**

- Un espositore ha da zero a più contratti; un contratto ha un solo espositore (`contratto.id_espositore`).
- Uno stand ha un contratto per edizione (`contratto.codice_stand`).
- Un contratto ha da una a otto righe (`riga_contratto.id_contratto`) e, dalla firma, due pagamenti: acconto e saldo.
- Il codice di una riga è un codice di `voce_listino` (regola, non riferimento: vedi 2.5).
- La prelazione lega uno stand e un espositore a un'edizione, e a un contratto nuovo se la prelazione viene esercitata.
- Le tabelle `pulito.edizione`, `pulito.padiglione` e `accesso.utente` sono di M2 - T1: qui si richiamano e non si
  descrivono.
- Le sponsorizzazioni non hanno una tabella: sono righe di `riga_contratto` con codice `SP-…` (sezione 4).

## 2. Le sette tabelle

### 2.1 `espositore`

**Scopo.** L'anagrafica delle aziende. Serve a sapere chi compra gli stand e a chi scrivere (rinnovo, solleciti).

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `id_espositore` | testo | sì | Codice dell'espositore, formato `ESP001` (135 distinti) | `Espositori.id_espositore` |
| `ragione_sociale` | testo | sì | Nome dell'azienda. Nei contratti 2024 il nome è l'unico legame con l'espositore (M2 - T8) | `Espositori.ragione_sociale` |
| `partita_iva` | testo | no | 11 cifre, unica se presente. È testo e non numero perché 4 partite IVA su 135 cominciano con uno zero. Nei dati è sempre compilata; il dizionario la dà obbligatoria, qui è facoltativa perché un'azienda può non averla | `Espositori.partita_iva` |
| `settore` | testo | no | Settore dell'azienda (10 valori nel foglio) | `Espositori.settore` |
| `citta` | testo | no | Città (14 valori nel foglio) | `Espositori.citta` |
| `referente` | testo | no | Persona di contatto. Dato personale | `Espositori.referente` |
| `email_referente` | testo | sì | Indirizzo del referente. Dato personale. Serve ai flussi che scrivono all'espositore (M5) | `Espositori.email_referente` |

**Chiavi.** Chiave: `id_espositore`. Unica: `partita_iva`, quando c'è.

**Regole.** `id_espositore` e `partita_iva` non si ripetono. Ogni contratto 2025 punta a un espositore che esiste
(110 su 110, con la stessa partita IVA e lo stesso nome dell'anagrafica).

**Esempio.** `id_espositore` = `ESP001` · `ragione_sociale` = (nome dell'azienda) · `partita_iva` = (11 cifre) ·
`settore` = (settore) · `citta` = (città) · `referente` = (nome del referente) · `email_referente` = (indirizzo).

### 2.2 `stand`

**Scopo.** La planimetria: gli stand che si possono vendere. Lo stand è lo stesso in ogni edizione; se sia libero,
in preventivo o venduto dipende dall'edizione e si ricava dal contratto, quindi non è una colonna.

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `codice_stand` | testo | sì | Codice dello stand, formato `P1-A01` (130 distinti) | `Planimetria.codice_stand` |
| `codice_padiglione` | testo, a scelta | sì | `P1`, `P2` o `P3`. È l'inizio del codice dello stand (130 su 130) | `Planimetria.padiglione`, nome cambiato come nel dizionario |
| `mq` | numero | sì | Metri quadri, maggiori di 0. Nei dati sempre interi, da 4 a 144 | `Planimetria.mq` |
| `posizione` | testo, a scelta | sì | `linea` (75 stand), `angolo` (34), `penisola` (18), `isola` (3) | `Planimetria.posizione` |
| `attivo_dal` | numero | sì | Primo anno in cui lo stand è disponibile: 2024 per 115 stand, 2025 per 15. È un anno e non una data | `Planimetria.attivo_dal` |

Il nome del padiglione (`Planimetria.nome_padiglione`: «Console & PC», «Esports & Community», «Indie, Retro &
Cosplay») non sta qui: è in `pulito.padiglione.nome`, perché dipende solo dal padiglione e si ripeteva su 130 righe.

**Chiavi.** Chiave: `codice_stand`. Riferimenti: `codice_padiglione` a `pulito.padiglione`; `attivo_dal` a
`pulito.edizione`.

**Regole.** Un contratto non può essere su uno stand non ancora attivo: `attivo_dal` ≤ edizione del contratto (regola
Q-COM-16 di M1 - T4, 0 eccezioni nei dati).

**Esempio.** `codice_stand` = `P1-C01` · `codice_padiglione` = `P1` · `mq` = 18 · `posizione` = `angolo` · `attivo_dal` = 2024.

### 2.3 `voce_listino`

**Scopo.** Il listino: le 18 voci vendibili (area, maggiorazioni, extra, sponsorizzazioni) e le 2 condizioni
(`COND-ACCONTO`, `COND-PRELAZ`). Nei file esiste solo il listino 2026.

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `edizione` | numero | sì | Edizione del listino. Oggi solo 2026. Fa parte della chiave, come propone il dizionario | nuova |
| `codice` | testo | sì | Codice della voce, per esempio `SPAZIO-P1`, `MAGG-ANGOLO`, `EX-EL3`, `SP-TORNEO` | `Listino_2026.codice` |
| `voce` | testo | sì | Nome leggibile della voce, per esempio «Naming Main Stage». È l'unico nome che capisce chi vende | `Listino_2026.voce` |
| `unita` | testo | no | `m²`, `% su area`, `cad.`, `pacchetto` o `%`. Vuota per `COND-PRELAZ` | `Listino_2026.unita` |
| `prezzo_unitario_eur` | importo | no | Prezzo in euro. Vuoto per le voci a percentuale (che vanno in `percentuale`) e per `COND-PRELAZ` | `Listino_2026.prezzo_unitario_eur` |
| `disponibilita` | numero | no | Quanti pacchetti si possono vendere per edizione. Solo i 6 codici `SP-…` hanno un numero. **Vuota vuol dire nessun limite e mai 0.** Il «da planimetria» delle tre aree non è un numero e diventa vuoto | `Listino_2026.disponibilita` |
| `note` | testo | no | Nota del listino (per `COND-PRELAZ`: «fino al 31 marzo 2026 sullo stesso stand») | `Listino_2026.note` |
| `categoria` | testo, a scelta | sì | `area` (3 voci), `maggiorazione` (3), `extra` (6), `sponsorizzazione` (6), `condizione` (2). Si ricava dall'inizio del codice | nuova |
| `percentuale` | numero | no | Valore tra 0 e 1 delle voci a percentuale: 0,10 / 0,15 / 0,25 per le maggiorazioni e 0,30 per `COND-ACCONTO`. Nel foglio stanno in `prezzo_unitario_eur`, che non sono euro | nuova, da `Listino_2026.prezzo_unitario_eur` |

**Chiavi.** Chiave: `edizione` e `codice` insieme. `edizione` richiama `pulito.edizione`.

**Regole.** `disponibilita` ha un numero solo se `categoria` è `sponsorizzazione`. `percentuale` ha un valore solo per
`MAGG-…` e `COND-ACCONTO`; `prezzo_unitario_eur` solo per le voci in euro. Il codice di ogni riga di contratto è un
codice di questa tabella (2.5).

**Esempio.** `edizione` = 2026 · `codice` = `MAGG-ANGOLO` · `voce` = «Maggiorazione stand angolo» · `unita` = «% su area»
· `prezzo_unitario_eur` = (vuoto) · `disponibilita` = (vuoto) · `note` = «applicata al solo costo area» · `categoria` =
`maggiorazione` · `percentuale` = 0,10.

### 2.4 `contratto`

**Scopo.** La vendita di uno stand a un espositore in un'edizione. Il preventivo è un contratto in uno stato (M1 - T5):
non esiste una tabella a parte.

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `id_contratto` | testo | sì | Codice del contratto, formato `C2025-0089` (198 distinti). Le quattro cifre dopo `C` sono l'edizione | `Contratti.id_contratto` |
| `edizione` | numero | sì | 2024, 2025 o 2026 | `Contratti.edizione` |
| `id_espositore` | testo | no | Chi compra. Vuoto nei 88 contratti 2024 finché M2 - T8 non li aggancia; resta vuoto per i 3 «da collegare». IN ATTESA (C11) | `Contratti.id_espositore` |
| `partita_iva` | testo | no | Vuota nel foglio per i 88 contratti 2024; dopo l'aggancio la riempie l'anagrafica (Q-COM-03). IN ATTESA (C11) | `Contratti.partita_iva` |
| `codice_stand` | testo | sì | Lo stand venduto | `Contratti.codice_stand` |
| `data_firma` | data | no | Giorno della firma. Vuota finché il contratto non è firmato | `Contratti.data_firma` |
| `imponibile_listino_eur` | importo | sì | Totale a listino: area, maggiorazione, extra e sponsorizzazioni | `Contratti.imponibile_listino_eur` |
| `sconto_pct` | numero | sì | Sconto tra 0 e 0,20; nei dati 0, 0,05, 0,10, 0,15 o 0,20. Vale sul totale intero, extra e sponsorizzazioni compresi, come nei dati. IN ATTESA (C7) | `Contratti.sconto_pct` |
| `imponibile_eur` | importo | sì | Importo dopo lo sconto | `Contratti.imponibile_eur` |
| `rinnovo` | sì/no | sì | L'espositore ha già esposto nell'edizione precedente. Nel 2025 vale per 70 contratti su 110 e, secondo l'analisi, vuol dire «ha esposto nel 2024»; nel 2024 per nessuno. Per il 2026 l'edizione precedente sarebbe il 2025: non confermato, IN ATTESA (C6) | `Contratti.rinnovo` |
| `stato` | testo, a scelta | sì | `bozza`, `in approvazione`, `da firmare`, `firmato`, `annullato`. Vedi sotto | nuova |
| `chiusore` | numero | no | Chi ha chiuso la vendita: un utente (`accesso.utente`), non un ruolo. Vuoto nei 198 contratti storici | nuova |
| `approvato_da` | testo | no | Email dell'approvatore dello sconto oltre il 5%, come nel corpo dell'approvazione (M1 - T5): è un parametro del flusso e può non essere un utente dell'app. Chi può approvare (responsabile commerciale o direzione): IN ATTESA (C7) | nuova |
| `commento_approvazione` | testo | no | Commento dell'approvatore (nell'API si chiama `commento`); obbligatorio se lo sconto è rifiutato | nuova |

**`stato`.** Il database salva cinque stati. `acconto pagato` e `saldato`, che M1 - T1 e M1 - T5 elencano fra gli
stati, **non si salvano**: l'API li calcola dalle date di `pagamento`, così lo stesso dato non sta in due posti e
non si può contraddire. Le risposte dell'API non cambiano. Nella prima versione dell'API il preventivo nasce `da
firmare` (sconto fino al 5%) o `in approvazione` (oltre il 5% e fino al 20%), e `annullato` non ha un'operazione
(M1 - T5). `bozza` è lo stato dopo il rifiuto dell'approvatore, come in M1 - T1 §2; M1 - T5 la chiama `bozza` solo
nell'app (ASSUNZIONE, da chiarire con Firas). I 198 contratti storici sono tutti `firmato`.

**Chiavi.** Chiave: `id_contratto`. Riferimenti: `edizione` a `pulito.edizione`; `codice_stand` a `stand`;
`id_espositore` a `espositore`; `chiusore` a `accesso.utente`. Unica: `edizione` e `codice_stand` insieme, come nel
dizionario (vedi «Cosa resta aperto» per i contratti annullati).

**Colonne del foglio che non sono qui.** Le quattro date di pagamento (`acconto_scadenza`, `acconto_pagato_il`,
`saldo_scadenza`, `saldo_pagato_il`) sono in `pagamento`. `ragione_sociale` resta nel grezzo: serve all'aggancio del
2024, e nel pulito il nome si legge dall'anagrafica (Q-COM-07).

**Regole.** Quelle di §9.2 (sezione 3). `data_firma` c'è solo se `stato` è `firmato`. Uno sconto oltre il 20% non si
salva. Un contratto ha righe di `pagamento` solo se è `firmato`.

**Esempio.** `id_contratto` = `C2025-0089` · `edizione` = 2025 · `id_espositore` = `ESP001` · `partita_iva` = (11
cifre) · `codice_stand` = `P1-C01` · `data_firma` = 18/07/2025 · `imponibile_listino_eur` = 4.484,00 · `sconto_pct` = 0
· `imponibile_eur` = 4.484,00 · `rinnovo` = sì · `stato` = `firmato` · `chiusore`, `approvato_da`,
`commento_approvazione` = (vuoti, è un contratto storico).

### 2.5 `riga_contratto`

**Scopo.** Le voci vendute in un contratto, una per riga.

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `id_contratto` | testo | sì | Il contratto della riga | `Righe_contratto.id_contratto` |
| `riga` | numero | sì | Numero della riga nel contratto, da 1 a 8 nei dati | `Righe_contratto.riga` |
| `codice_voce` | testo | sì | Il **codice del listino**. Per `SPAZIO` e `MAGG` il foglio non lo dice: si ricava (vedi sotto) | `Righe_contratto.codice_voce`, corretto |
| `descrizione` | testo | no | Etichetta stampata sul contratto. Non serve al calcolo | `Righe_contratto.descrizione` |
| `quantita` | numero | sì | Quante unità, maggiore di 0. L'unità la dà `voce_listino.unita`: m² per l'area e per `EX-ARR`, cad. per `EX-PASS` ed `EX-PARK`; per le maggiorazioni e le sponsorizzazioni è sempre 1 | `Righe_contratto.quantita` |
| `prezzo_unitario_eur` | importo | sì | Prezzo di quell'edizione: il contratto conserva i prezzi con cui è stato firmato. Per la maggiorazione è l'importo in euro e non la percentuale | `Righe_contratto.prezzo_unitario_eur` |
| `importo_eur` | importo | sì | Quantità per prezzo | `Righe_contratto.importo_eur` |

**Come si ricava `codice_voce`.** Nel foglio 14 codici diversi; 12 sono già codici del listino. Gli altri due:

- **Regola A, area.** `SPAZIO` + il padiglione dello stand del contratto dà `SPAZIO-P1`, `SPAZIO-P2` o `SPAZIO-P3`
  (nel foglio: 198 righe, di cui 86 diventano `SPAZIO-P1`, 37 `SPAZIO-P2` e 75 `SPAZIO-P3`). Q-COM-08.
- **Regola B, maggiorazione.** `MAGG` + la posizione nella descrizione («Maggiorazione angolo», «penisola», «isola») dà
  `MAGG-ANGOLO` (44 righe), `MAGG-PENISOLA` (26) o `MAGG-ISOLA` (4). Uno stand in linea non ha nessuna riga `MAGG`.
  Q-COM-09.
- La chiave è il codice e non la descrizione: `EX-EL3` ed `EX-EL6` hanno la stessa descrizione («Allaccio
  elettrico») e i kW stanno solo nel codice.

**Chiavi.** Chiave: `id_contratto` e `riga` insieme. `id_contratto` richiama `contratto`. `codice_voce` **non è un
riferimento** a `voce_listino`: la chiave del listino ha l'edizione e i listini 2024 e 2025 non esistono nei file. È una
regola: ogni codice è un codice di `voce_listino` (Q-COM-18).

**Regole.** `importo_eur` = `quantita` × `prezzo_unitario_eur` in tutte le 950 righe. Le regole di §9.2 sulle righe
(somma, area, maggiorazione) sono nella sezione 3. Osservata, non obbligatoria: la quantità di `EX-ARR` è i mq dello
stand (123 righe su 123).

**Esempio.** `id_contratto` = `C2025-0089` · `riga` = 1 · `codice_voce` = `SPAZIO-P1` (nel foglio `SPAZIO`) ·
`descrizione` = «Area espositiva P1-C01» · `quantita` = 18 · `prezzo_unitario_eur` = 180,00 · `importo_eur` = 3.240,00.

### 2.6 `pagamento`

**Scopo.** Acconto e saldo di un contratto firmato: quando scadono, quanto vanno pagati e quando sono stati pagati.
Non ha un foglio: nasce dalle quattro date di `Contratti`.

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `id_contratto` | testo | sì | Il contratto | nuova (da `Contratti.id_contratto`) |
| `tipo` | testo, a scelta | sì | `acconto` oppure `saldo`: una riga ciascuno | nuova (dalle colonne `acconto_…` e `saldo_…`) |
| `scadenza` | data | sì | Quando va pagato. Nei dati: acconto = firma + 15 giorni (198 su 198), saldo = primo giorno di fiera − 30 giorni (198 su 198). Se l'acconto sia «alla firma» o 15 giorni dopo, e come si paga se si firma dopo la scadenza del saldo: IN ATTESA (C8). Per i contratti nuovi l'API taglia la scadenza dell'acconto al giorno del saldo (M1 - T1 §5): nessun vincolo d'ordine fra le due scadenze | `Contratti.acconto_scadenza`, `Contratti.saldo_scadenza` |
| `importo_previsto_eur` | importo | sì | Quanto va pagato, scritto alla firma e poi invariato (dopo la firma il prezzo non cambia): acconto = 30% di `imponibile_eur` (percentuale di `COND-ACCONTO`) arrotondato al centesimo, saldo = imponibile − acconto. Nome come nell'API. ASSUNZIONE; **da confermare con Firas** (vedi «Cosa resta aperto») | nuova |
| `pagato_il` | data | no | Quando è stato pagato. Vuota solo se non è ancora pagato | `Contratti.acconto_pagato_il`, `Contratti.saldo_pagato_il` |
| `importo_eur` | importo | sì, se c'è `pagato_il` | L'importo pagato, nome come nell'API. Vuoto finché il cliente non decide se registra gli importi: IN ATTESA (C8). Nei file i pagamenti hanno solo le date | nuova |

**Chiavi.** Chiave: `id_contratto` e `tipo` insieme. `id_contratto` richiama `contratto`.

**Regole.** Un contratto ha le due righe di `pagamento` solo se è `firmato`: fino alla firma i pagamenti non ci sono. Per
ogni contratto con le due righe, `importo_previsto_eur` dell'acconto + del saldo = `imponibile_eur`. Se `pagato_il` c'è,
`importo_eur` c'è, per i pagamenti nuovi (C8). Nessun vincolo fra le due scadenze né fra le due date di pagamento.

**Anomalie dei dati storici (non sono vincoli).** In 380 pagamenti su 396 c'è la data. Gli 8 acconti senza data
(`C2024-0006`, `C2025-0093`, `C2025-0095`, `C2025-0141`, `C2025-0157`, `C2025-0171`, `C2025-0189`, `C2025-0197`), gli
8 saldi senza data (`C2024-0019`, `C2024-0027`, `C2024-0085`, `C2025-0099`, `C2025-0102`, `C2025-0108`, `C2025-0144`,
`C2025-0169`) e i 2 acconti pagati dopo il saldo (`C2024-0078`, `C2025-0116`) vanno in quarantena, il solo pagamento e
mai il contratto (Q-COM-10, 11, 12; li carica M2 - T9). Se gli 8 saldi senza data siano crediti aperti o date mancanti
lo dice C8: Firas ha deciso di non scegliere finché il cliente non risponde (quarantena, nessun sollecito). L'acconto
che scade dopo il saldo (`C2025-0120`) è un caso del processo e non un errore (Q-COM-14).

**Esempio.** Acconto di `C2025-0089` (imponibile 4.484,00 €): `id_contratto` = `C2025-0089` · `tipo` = `acconto` ·
`scadenza` = 02/08/2025 · `importo_previsto_eur` = 1.345,20 · `pagato_il` = 01/09/2025 · `importo_eur` = (vuoto). Il
saldo vale 3.138,80 € entro il 19/11/2025.

### 2.7 `prelazione`

**Scopo.** Il diritto dell'espositore di un'edizione di tenere lo stesso stand nell'edizione successiva (listino:
`COND-PRELAZ`, «fino al 31 marzo 2026 sullo stesso stand»). I fogli non hanno nessuna riga di prelazione, solo la colonna
`rinnovo` dei contratti: la tabella nasce vuota e porta ciò che i fogli non hanno, cioè per quale edizione vale il diritto
e se è stato esercitato. La regola programmabile è quella di M1 - T1 §6 (ASSUNZIONE).

| Colonna | Tipo | Obbligatoria | Descrizione | Dal foglio |
|---|---|---|---|---|
| `edizione` | numero | sì | Per quale edizione vale il diritto: 2026 o 2027. IN ATTESA (C6) | nuova |
| `codice_stand` | testo | sì | Lo stand, lo stesso dell'edizione precedente | nuova |
| `id_espositore` | testo | sì | Chi ha il diritto: l'espositore che aveva lo stand nell'edizione precedente | nuova |
| `id_contratto_nuovo` | testo | no | Il contratto nato dall'esercizio della prelazione. Se vuoto, la prelazione è «valida» o «scaduta» secondo `pulito.edizione.scadenza_prelazione`; se c'è, è «esercitata». ASSUNZIONE | nuova |

**Chiavi.** Chiave: `edizione` e `codice_stand` insieme, come nel dizionario. Riferimenti: `codice_stand` a `stand`;
`id_espositore` a `espositore`; `id_contratto_nuovo` a `contratto`.

**Regole.** Per ogni edizione e stand c'è al più una prelazione. L'espositore è quello del contratto dello stesso stand
nell'edizione precedente (si prova confrontando `id_espositore` con quel contratto). Se `id_contratto_nuovo` c'è, quel
contratto è dell'edizione, sullo stesso stand e dello stesso espositore. La scadenza non è in questa tabella: è
`pulito.edizione.scadenza_prelazione` (2026: 31/03/2026, IN ATTESA C6); «valida / scaduta / esercitata» si calcolano,
come lo stato dei pagamenti, e M4 - T5 le mostra così.

**Esempio.** Illustrativo, costruito dal contratto 2025 `C2025-0094` (stand `P1-A02`, `rinnovo` = sì): `edizione` = 2026
· `codice_stand` = `P1-A02` · `id_espositore` = `ESP060` · `id_contratto_nuovo` = (vuoto). La tabella è vuota: non è un
dato.

## 3. Regole di validità

Le cinque dell'analisi §9.2 sui contratti. Ognuna si prova con una query che non deve trovare nessuna riga fuori regola;
qui la query è scritta a parole. L'esito è quello sui 198 contratti e 950 righe del grezzo.

1. **Nessuno stand è venduto due volte nella stessa edizione.** Per ogni edizione e stand c'è al più un contratto non
   annullato. *Prova:* raggruppo i contratti non annullati per edizione e stand: nessun gruppo ha più di un contratto.
   *Esito:* 198 coppie, tutte con un solo contratto (Q-COM-17).
2. **Imponibile = imponibile di listino × (1 − sconto).** *Prova:* per ogni contratto ricalcolo
   `imponibile_listino_eur` × (1 − `sconto_pct`) arrotondato al centesimo e lo confronto con `imponibile_eur`: nessuna
   differenza. *Esito:* 198 su 198, di cui 92 con uno sconto.
3. **La somma delle righe è l'imponibile di listino.** *Prova:* per ogni contratto sommo `importo_eur` delle sue
   righe e lo confronto con `imponibile_listino_eur`. *Esito:* 198 su 198.
4. **L'area è i metri quadri della planimetria.** *Prova:* ogni contratto ha una sola riga con codice `SPAZIO-P1`,
   `SPAZIO-P2` o `SPAZIO-P3` e la sua `quantita` è uguale ai `mq` dello stand del contratto. *Esito:* 198 su 198.
5. **La maggiorazione è coerente con la posizione.** *Prova:* uno stand in linea non ha righe `MAGG-…`; uno stand in
   angolo, penisola o isola ha una sola riga con il codice della sua posizione, quantità 1 e importo uguale alla
   percentuale della posizione per l'importo dell'area (10%, 15%, 25%). *Esito:* 198 su 198 (74 maggiorazioni).

**La sesta regola della task non c'è.** La task diceva «sei regole», ma §9.2 ne elenca cinque, come il suo «Contesto» e
M2 - T9: era un errore di conteggio, corretto da Firas il 2/11
(`docs/decisioni/2026-11-02-sponsorizzazioni-senza-tabella.md`, punto 1).

**Altre regole, ricavate da M1 - T1, M1 - T4 e dai dati.**

- Gli id non si ripetono: `id_espositore`, `id_contratto`, `codice_stand`, (`id_contratto`, `riga`) e (`id_contratto`, `tipo`).
- Ogni riga ha un contratto, e il suo `codice_voce` è un codice di `voce_listino`, dopo le regole A e B (Q-COM-18):
  950 righe su 950.
- `importo_eur` di una riga = `quantita` × `prezzo_unitario_eur`: 950 righe su 950.
- Uno stand esiste in planimetria ed è attivo nell'edizione del contratto (Q-COM-16): 198 su 198.
- `data_firma` c'è solo se `stato` è `firmato`; un contratto ha le righe di `pagamento` solo se è `firmato`.
- Le due righe di `pagamento` sommano l'imponibile (`importo_previsto_eur`).
- Se `pagato_il` c'è, `importo_eur` c'è (per i pagamenti nuovi; IN ATTESA C8).
- Osservata, non obbligatoria: ogni contratto ha un solo allaccio elettrico (`EX-EL3` o `EX-EL6`).

## 4. Sponsorizzazioni

Le sponsorizzazioni **non hanno una tabella** (decisione di Firas del 2/11/2026,
`docs/decisioni/2026-11-02-sponsorizzazioni-senza-tabella.md`): una tabella avrebbe gli stessi campi di `riga_contratto`,
cioè due posti per lo stesso dato. Sono righe di `riga_contratto` con codice `SP-STAGE`, `SP-TORNEO`, `SP-COSPLAY`,
`SP-BADGE`, `SP-SOCIAL` o `SP-INDIE`; nei fogli sono 32 righe in 29 contratti, tutte con quantità 1, e nessun contratto
ripete lo stesso pacchetto. La disponibilità sta in `voce_listino.disponibilita`: `SP-STAGE` 1, `SP-TORNEO` 3,
`SP-COSPLAY` 1, `SP-BADGE` 1, `SP-SOCIAL` 10, `SP-INDIE` 1. Sono le sole voci con un limite di vendita.

**Regola.** Per ogni edizione e per ogni codice `SP-…`, la somma delle `quantita` nelle righe dei contratti non
annullati non supera la `disponibilita` della voce di listino. Conta la somma delle quantità, non il numero di righe.

**«Non annullati» è un'ASSUNZIONE:** un preventivo non ancora firmato tiene occupato il pacchetto. Per il 2024 e il 2025
si usa la disponibilità del listino 2026 (ASSUNZIONE di M1 - T1: la disponibilità è il massimo di pacchetti per
edizione).

**Come si prova.** Prendo le righe con codice `SP-…` dei contratti che non sono `annullato`, le raggruppo per edizione e
codice, sommo le quantità di ogni gruppo e le confronto con la disponibilità del codice. La regola vale se nessun
gruppo la supera. L'API fa lo stesso controllo quando si crea un preventivo: «Sponsorizzazione esaurita: SP-STAGE
disponibile 1, già venduto 1.» (M1 - T5).

**Esito sui dati.**

| Pacchetto | Disponibilità | Venduti 2024 | Venduti 2025 |
|---|---|---|---|
| `SP-STAGE` | 1 | 1 | 1 |
| `SP-TORNEO` | 3 | 3 | 3 |
| `SP-COSPLAY` | 1 | 1 | 1 |
| `SP-BADGE` | 1 | 1 | 1 |
| `SP-SOCIAL` | 10 | 8 | 10 |
| `SP-INDIE` | 1 | 1 | 1 |

Nessun gruppo supera la disponibilità; nel 2025 tutti i pacchetti sono al massimo.

## 5. Colonne nuove rispetto ai fogli e perché

| Colonna | Perché serve |
|---|---|
| `voce_listino.edizione` | Il listino cambia da un'edizione all'altra (le aree costano 165, 180 e 190 €/m² nel P1 nel 2024, 2025 e 2026). Oggi c'è solo il 2026; con questa colonna un listino nuovo si aggiunge senza cambiare lo schema. La propone Alessio nel dizionario |
| `voce_listino.categoria` | Distingue le 18 voci vendibili dalle 2 condizioni e dice a quale gruppo della formula appartiene una voce (area, maggiorazione, extra, sponsorizzazione). Si ricava dall'inizio del codice. Non si chiama `tipo` per non confonderla con il tipo di dato |
| `voce_listino.percentuale` | Nel foglio le percentuali (0,10, 0,15, 0,25, 0,30) stanno in una colonna che si chiama `prezzo_unitario_eur` e non sono euro. Separarle evita di leggere 0,10 come 10 centesimi |
| `contratto.stato` | Dice a che punto è la vendita (preventivo, in approvazione, da firmare, firmato, annullato). I fogli hanno solo contratti firmati |
| `contratto.chiusore` | Serve a sapere chi ha chiuso la vendita. È un campo del contratto e non un ruolo, perché lo stesso utente può chiudere vendite diverse |
| `contratto.approvato_da` | Registra chi ha approvato uno sconto oltre il 5% |
| `contratto.commento_approvazione` | Il motivo scritto dall'approvatore, obbligatorio quando rifiuta |
| `pagamento.id_contratto`, `pagamento.tipo` | Le quattro date di `Contratti` diventano due righe per contratto: così acconto e saldo hanno ognuno scadenza, importo e data di pagamento, e un contratto che non è ancora firmato non ha pagamenti |
| `pagamento.importo_previsto_eur` | Quanto va pagato è parte dell'accordo firmato e non deve cambiare se cambia una percentuale: si scrive alla firma, come il prezzo nelle righe di contratto. È la colonna che l'API chiama `importo_previsto_eur` |
| `pagamento.importo_eur` | L'importo pagato, se il cliente decide di registrarlo (C8). Nei fogli ci sono solo le date |
| `prelazione` (tutte le colonne) | I fogli non hanno nessuna riga di prelazione. Servono l'edizione per cui vale il diritto, lo stand, chi lo ha e, se è esercitato, il contratto nuovo |

**Colonne dei fogli che cambiano posto o nome.**

- `Planimetria.padiglione` → `stand.codice_padiglione` (nome del dizionario) e `Planimetria.nome_padiglione` →
  `pulito.padiglione.nome`.
- `Contratti.acconto_scadenza`, `acconto_pagato_il`, `saldo_scadenza`, `saldo_pagato_il` → `pagamento`.
- `Contratti.ragione_sociale` resta nel grezzo.
- `Righe_contratto.codice_voce` → `riga_contratto.codice_voce`, con il codice del listino al posto di `SPAZIO` e `MAGG`.
- `Listino_2026.prezzo_unitario_eur` delle voci a percentuale → `voce_listino.percentuale`.
- `Listino_2026.disponibilita` = «da planimetria» (le tre aree) → vuoto.

## Cosa ho fatto

- Letto in sola lettura i cinque fogli dell'xlsx (135 espositori, 130 stand, 20 voci di listino, 198 contratti, 950
  righe di contratto) e le parti dell'analisi indicate dalla task (§8.2, §9.2, §11). Dopo il `git fetch` ho letto anche
  quello che il team aveva già unito in `main`: il dizionario di M2 - T1, le operazioni API di M1 - T5, i criteri di
  M1 - T6, le regole di qualità di M1 - T4 e le decisioni del 2/11.
- Descritto le sette tabelle: scopo, colonne con tipo, obbligatoria, descrizione e foglio di origine (52 colonne in
  tutto), chiavi, regole di validità ed esempio.
- Scritto le cinque regole di §9.2 e quella sulla disponibilità delle sponsorizzazioni, ognuna con la prova a parole e
  l'esito sui dati.
- Scritto come si ricava il codice del listino delle righe di contratto (regole A e B) e dove vanno le colonne dei fogli
  che non restano nella loro tabella.
- Segnato IN ATTESA (C6, C7, C8, C11), ognuna con il suo codice, le colonne che dipendono dalle domande al cliente.
- Spuntato M2 - T2 in `docs/task/README-STATO.md`.

## Come l'ho provato

Gli script di prova stanno fuori dal repository e leggono l'xlsx in sola lettura. Prima di fidarmi di un controllo ho
guardato quanto leggeva: 135 espositori, 130 stand, 20 voci di listino, 198 contratti e 950 righe di contratto.

**Sui dati** (63 controlli, tutti riusciti)

| Controllo | Esito |
|---|---|
| Le cinque regole di §9.2 sui 198 contratti e 950 righe (sezione 3) | Tutte vere, senza eccezioni |
| Regole A e B: ogni riga ha un codice del listino | 950 righe su 950, con 18 codici diversi |
| `importo_eur` = `quantita` × `prezzo_unitario_eur` | 950 righe su 950 |
| Un solo prezzo al m² per edizione e padiglione | Sì: 165 / 150 / 110 nel 2024, 180 / 160 / 120 nel 2025 |
| Sponsorizzazioni: somma delle quantità per edizione e codice contro la disponibilità | Mai oltre; nel 2025 tutti i pacchetti sono al massimo |
| Stand esistente e attivo nell'edizione del contratto (Q-COM-16) | 198 su 198 |
| `acconto_scadenza` = `data_firma` + 15 giorni; `saldo_scadenza` = primo giorno di fiera − 30 giorni | 198 su 198 per tutti e due |
| Acconto che scade dopo il saldo | Solo `C2025-0120` |
| Pagamenti senza data / acconti dopo il saldo | 8 + 8, e 2: `C2024-0078`, `C2025-0116` (gli id sono ricalcolati e corrispondono) |
| Acconto 30% + saldo = imponibile al centesimo | 198 su 198 |
| Id degli espositori, dei contratti e degli stand | Unici e nel formato atteso |
| Celle vuote nei fogli | Solo `id_espositore` e `partita_iva` dei contratti (88, tutti del 2024), 8 date di acconto, 8 di saldo; nel listino 1 `unita`, 1 prezzo, 11 `disponibilita`, 15 `note` |
| 2025: `id_espositore`, partita IVA e nome dei contratti contro l'anagrafica | 110 su 110 uguali |
| `rinnovo` nel foglio | Vero/falso per tutte le 198 celle: 70 vere, tutte nel 2025 |
| Date | `data_firma` e le quattro date di pagamento sono di tipo data in tutte le celle |

**Sul documento** (120 controlli, tutti riusciti)

| Controllo | Esito |
|---|---|
| Le sette sezioni delle tabelle hanno le colonne nell'ordine atteso: 7 + 5 + 9 + 14 + 7 + 6 + 4 | 52 colonne, ognuna con tipo, obbligatoria, descrizione e foglio di origine |
| Tipi ammessi e obbligatoria «sì» o «no» | Solo i tipi della task, nessun tipo del database |
| Ogni intestazione dei cinque fogli compare come `Foglio.colonna` | 41 su 41 |
| Ogni colonna che il dizionario di M2 - T1 nomina nelle sette tabelle c'è anche qui, con lo stesso nome | Sì |
| Ogni id di contratto, `ESPnnn` e codice stand citato esiste nei fogli | Sì |
| La tabella delle sponsorizzazioni contro i dati | Uguale |
| Gli importi e le date dell'esempio `C2025-0089` | Ricalcolati dai dati |
| I conteggi scritti nel testo (75 / 34 / 18 / 3 stand, 86 / 37 / 75, 44 / 26 / 4, 92, 74, 380 su 396, 70 su 110…) | Tutti ricalcolati |
| Ogni percorso di file citato esiste nel repository | Sì |
| Ogni marcatore di attesa ha il codice della domanda; le colonne che dipendono da C6, C7, C8 e C11 lo hanno | Sì |
| Nome, email o partita IVA veri nel testo (135 espositori e 198 contratti) | Nessuno |
| SQL, nome dello strumento, righe di coautore, email | Nessuno |
| `sha256sum -c SHA256SUMS.txt` in `dati/originali/` | 7 `OK` su 7 |
| `git status` | Cambiano solo questo documento e `docs/task/README-STATO.md` (una riga); `desktop.ini` non è incluso |

**Rimetti il difetto.** Un controllo che passa anche con il difetto dentro non è un controllo. Ho messo 32 difetti, uno
alla volta, in copie del documento (fuori dal repository) e ho guardato se lo script se ne accorge. Al primo giro 3
difetti non venivano trovati: il controllo sugli stand accettava solo i padiglioni `P1`, `P2` e `P3` (uno stand di un
quarto padiglione passava), nella prova togliavo una sola delle due menzioni di `Planimetria.nome_padiglione` e il
segnaposto non emergeva perché ce n'era già uno nella bozza. Ho corretto controllo e prova e rifatto tutto: 32 su 32.

| Difetto messo nella copia | Lo script se ne accorge |
|---|---|
| Tolta una colonna dalla tabella `espositore`; aggiunta una colonna in più a `stand` | Sì |
| Cambiato un tipo in un tipo del database; cambiata l'obbligatorietà in «forse»; tolto il «Dal foglio» di una colonna | Sì |
| Rinominata `chiusore` in `venduto_da` (il dizionario dice `chiusore`) | Sì |
| Tolta ogni menzione di `Planimetria.nome_padiglione`; tolta quella di `Contratti.saldo_pagato_il` | Sì |
| Cambiati nel testo i conteggi: 92 con sconto, 86 `SPAZIO-P1`, 380 su 396, 70 su 110 | Sì |
| Cambiato nella tabella delle sponsorizzazioni un venduto (8 in 9) o una disponibilità (3 in 4) | Sì |
| Cambiato l'id di un contratto con pagamento anomalo in quello di un altro contratto | Sì |
| Cambiato l'acconto dell'esempio (1.345,20 in 1.345,30) | Sì |
| Cambiato lo stand dell'esempio in uno che non esiste; cambiato l'espositore dell'esempio in uno che non esiste | Sì |
| Messo nel testo il nome vero di un'azienda, una partita IVA vera, una email | Sì |
| Scritta una parola di SQL, una riga di coautore, il nome dello strumento | Sì |
| Tolto il codice della domanda da `id_espositore` (C11), da `rinnovo` (C6), da `importo_eur` (C8) | Sì |
| Tolto il titolo della sezione «Sponsorizzazioni»; tolta una «Prova» dalle cinque regole | Sì |
| Cambiato un percorso citato in uno che non esiste | Sì |
| Tolta la riga dell'autore; lasciato un segnaposto | Sì |

## Cosa ho deciso

- **Sette tabelle e cinque regole.** Come ha deciso Firas il 2/11: le sponsorizzazioni sono righe di contratto e il
  «sei» della task era un errore di conteggio. La tabella `prelazione` resta, con le colonne che dipendono da C6 IN
  ATTESA.
- **Nomi come nei fogli e nel dizionario.** Dopo il `git fetch` ho trovato il dizionario di M2 - T1 e le operazioni API
  di M1 - T5, già in `main`: usano `id_espositore`, `codice_stand`, `id_contratto`, `chiusore`, `tipo`, `importo_eur` e
  `importo_previsto_eur`. Li ho tenuti, così lo schema, l'API e questo documento dicono le stesse cose.
- **`contratto.id_espositore` facoltativo.** La task chiede di ammettere il collegamento mancante nel grezzo; i 3 contratti
  2024 «da collegare» restano senza espositore anche nel pulito (Q-COM-06).
- **Cinque stati salvati, sette mostrati.** `acconto pagato` e `saldato` si ricavano da `pagamento`: una sola fonte per le
  date. È una scelta che si scosta da M1 - T1 §2 solo nel modo di salvare i dati: le risposte dell'API restano quelle di
  M1 - T5.
- **`importo_previsto_eur` scritto alla firma.** È parte dell'accordo firmato, come il prezzo di una riga. Il saldo è
  imponibile − acconto; M1 - T1 dice «acconto versato», e coincide se l'acconto è pagato per intero.
- **Dopo la firma il prezzo non cambia nel sistema** (ASSUNZIONE): la firma è possibile solo da `da firmare`, cioè con
  sconto fino al 5% o già approvato, ed è l'accordo fra venditore e compratore.
- **`voce_listino` con l'edizione nella chiave**, come propone Alessio. Il codice delle righe è collegato per regola e
  non per riferimento, perché i listini 2024 e 2025 non esistono nei file.
- **`prelazione` senza `esito` e senza scadenza propria.** Valida, scaduta ed esercitata si calcolano da
  `id_contratto_nuovo` e da `pulito.edizione.scadenza_prelazione`, come l'etichetta «in ritardo» dei pagamenti.
- **`chiusore` e `approvato_da`.** `chiusore` è un utente dell'app (numero); `approvato_da` è un testo con l'email, perché
  l'approvatore è un parametro del flusso e non sempre un utente.
- **Il marcatore C7 sta nelle descrizioni** di `approvato_da` e `sconto_pct`, non sulle colonne: a dipendere dal cliente
  sono il ruolo di chi approva e su cosa vale lo sconto, non l'esistenza delle colonne. La task elenca solo C6, C8 e
  C11, ma M1 - T1 segna già C7 IN ATTESA.
- **`espositore.partita_iva` facoltativa**, diversa dal dizionario.

## Cosa resta aperto

1. **C6, C7, C8, C11** aspettano il cliente (SAL 1 del 6/11): rinnovo e prelazione, sconti e approvatore, pagamenti,
   chiave per i contratti 2024.
2. **Per Firas.**
   - Rinominare `chiusore` in `venduto_da`? Costerebbe M1 - T5, M1 - T6 e il dizionario: se si fa, prima del
     congelamento del 6/11. Intanto resta `chiusore`.
   - `importo_previsto_eur`: M1 - T5 lo descrive «calcolato» e M2 - T9 non lo carica per i 198 pagamenti storici. Se
     resta scritto alla firma, serve un passo in M2 - T9 (calcolo con la stessa regola) e una parola in M1 - T5. Se
     preferisce calcolarlo sempre, la colonna si toglie.
   - `GET /api/contratti` ha il filtro `stato` (M1 - T5, M3 - T9): per `acconto pagato` e `saldato` va calcolato dalle
     date di `pagamento`.
   - Lo stato salvato dopo un rifiuto dell'approvatore: M1 - T1 dice `bozza`, M1 - T5 la chiama `bozza` solo nell'app.
3. **Per Alessio (M2 - T3).** `partita_iva` facoltativa; `voce_listino` con `edizione` nella chiave; `prelazione` senza
   `esito`; il vincolo unico (`edizione`, `codice_stand`) del dizionario non lascia un secondo contratto dopo uno
   `annullato`: deve valere solo per i contratti non annullati.
4. **Per M2 - T8 e M2 - T9.** L'aggancio dei 88 contratti 2024: 65 per nome (Q-COM-04), 14 senza forma giuridica
   (Q-COM-05) e 9 residui, di cui 6 si collegano e 3 restano «da collegare». Il caricamento dei pagamenti anomali in
   quarantena (8 acconti e 8 saldi senza data, 2 acconti dopo il saldo).
5. **`disponibilita` vuota in Power Apps.** La documentazione ufficiale dice che un valore vuoto è «nessun valore» e
   non dice che valga 0; il comportamento nei calcoli si prova in M4.
