# Elenco delle operazioni dell'API

Documento di M1 - T5, scritto il 2/11/2026. È il contratto dell'API che si congela al SAL 1 del 6/11: da quel giorno si cambia solo con l'accordo di Firas e aumentando la versione.

Ogni chiamata ha uno stato: **Confermato** (serve a una schermata o a un flusso delle task) oppure **Proposta al cliente** (si costruisce solo se il cliente approva). Quello che il cliente non ha ancora deciso è segnato IN ATTESA con il codice della domanda; quello che è una nostra ipotesi è segnato ASSUNZIONE.

## I numeri

| | |
|---|---|
| Righe dell'elenco mostrato al cliente (mockup) | 12 |
| Chiamate | **17**: le 13 del mockup (la riga delle anomalie ne ha due), più `GET /api/passaporto/{codice_biglietto}` (aggiunta del 31/10), più 3 aggiunte da questo documento |
| Nel connector | **12**: le 9 già previste più 3 aggiunte (`elencoEspositori`, `elencoContratti`, `registraEsitoApprovazione`) |
| Proposte al cliente | **2**: `GET /api/classifica` e `GET /api/passaporto/{codice_biglietto}` |
| Voci «schermata o flusso → operazione» senza operazione (MANCA) | 0 |

Le 3 aggiunte al connector servono a task che con le 9 operazioni previste non potevano lavorare: M4 - T2 deve scegliere l'espositore dall'anagrafica; M4 - T3, M4 - T4 e M4 - T5 e i flussi M5 - T1, T2 e T3 devono leggere contratti, scadenze di pagamento e rinnovabili; M5 - T1 deve scrivere l'esito dell'approvazione di uno sconto. Il dettaglio è nella parte 4.

## 1. Tabella riassuntiva

| N. | Chiamata | `operationId` | Gruppo | Chi la usa | Chi può chiamarla | Connector | Stato |
|---|---|---|---|---|---|---|---|
| 1 | `GET /api/io` | `chiSonoIo` | Commerciale | Power Apps, pagine web | ogni utente noto | Sì | Confermato |
| 2 | `GET /api/listino` | `leggiListino` | Commerciale | Power Apps | amministratore, commerciale | Sì | Confermato |
| 3 | `GET /api/stand` | `elencoStand` | Commerciale | Power Apps | amministratore, commerciale | Sì | Confermato |
| 4 | `GET /api/espositori` | `elencoEspositori` | Commerciale | Power Apps | amministratore, commerciale | Sì | Confermato (aggiunta) |
| 5 | `POST /api/preventivi` | `creaPreventivo` | Commerciale | Power Apps | amministratore, commerciale | Sì | Confermato |
| 6 | `GET /api/contratti` | `elencoContratti` | Commerciale | Power Apps, flussi | amministratore, commerciale | Sì | Confermato (aggiunta) |
| 7 | `POST /api/contratti/{id_contratto}/approvazione` | `registraEsitoApprovazione` | Commerciale | flusso di approvazione | amministratore | Sì | Confermato (aggiunta) |
| 8 | `POST /api/contratti/{id_contratto}/firma` | `firmaContratto` | Commerciale | Power Apps | amministratore, commerciale | Sì | Confermato |
| 9 | `POST /api/contratti/{id_contratto}/pagamenti` | `registraPagamento` | Commerciale | Power Apps, flussi | amministratore, commerciale | Sì | Confermato |
| 10 | `GET /api/anomalie` | `elencoAnomalie` | Qualità | Power Apps | amministratore, commerciale | Sì | Confermato |
| 11 | `PATCH /api/anomalie/{id}` | `aggiornaAnomalia` | Qualità | Power Apps | amministratore, commerciale | Sì | Confermato |
| 12 | `GET /api/presenze?giorno=` | `leggiPresenze` | Fiera | cruscotto staff, flusso di allerta | staff, amministratore | Sì | Confermato |
| 13 | `POST /api/ingressi` | `registraIngressi` | Fiera | varchi e simulatore | chiave dei varchi | No | Confermato |
| 14 | `POST /api/visite` | `registraVisita` | Fiera | pagina di scansione, simulatore | nessun login (parte 2) | No | Confermato; chi scansiona: IN ATTESA (C9, C13) |
| 15 | `GET /api/espositori/me/visite` | `leggiVisiteEspositore` | Fiera | portale espositori | espositore | No | Confermato |
| 16 | `GET /api/classifica` | `leggiClassifica` | Fiera | cruscotto staff, portale | staff, amministratore, espositore (solo la sua posizione) | No | Proposta al cliente (C13) |
| 17 | `GET /api/passaporto/{codice_biglietto}` | `leggiPassaporto` | Fiera | pagina di scansione | nessun login (parte 2) | No | Proposta al cliente (C13) |

I nomi `operationId` sono quelli che M3 - T4 mette nella specifica OpenAPI 2.0; le schermate e i flussi delle task successive li citano.

## 2. Regole comuni a tutte le chiamate

**Identificazione.**

- **Connector** (Power Apps e Power Automate): due header, `X-Api-Key` (la chiave condivisa, che dice «sei un'app autorizzata») e `X-Utente-Email` (l'email dell'utente, che dice chi è). Il ruolo lo decide l'API dalla tabella utenti, mai l'app (decisioni, §5). Chi possiede i flussi è un account di servizio con ruolo amministratore. Il modo in cui si autenticano le pagine web (login, sessione) lo decide M7 - T1 e **non fa parte di questo contratto**: i percorsi di login si documentano nel `LEGGIMI.md` dell'API.
- **Varchi e simulatore** (chiamata 13): una chiave dei varchi, diversa da quella del connector, nello stesso header `X-Api-Key`. Non è un utente.
- **Visitatori** (chiamate 14 e 17): nessun login e nessun account. Il visitatore si identifica con il codice del biglietto; il server controlla che il biglietto esista, sia entrato ai tornelli quel giorno e, nella variante del passaporto, che il codice del giorno dello stand sia quello di oggi (M7 - T7 e T11).

**Ruoli.** `amministratore`, `commerciale` (l'utente commerciale), `staff` ed `espositore`. Non ci sono altri ruoli: la matrice ruolo × dato di M1 - T3 (ancora da fare) può cambiare le righe «chi può chiamarla» di questo documento. L'approvatore degli sconti oltre il 10% non è un ruolo: è un parametro del flusso (C7, IN ATTESA) e oggi coincide con un utente `amministratore`.

**Formati.**

- Date `AAAA-MM-GG`; istanti in ISO 8601 con fuso, per esempio `2025-12-20T10:15:00+01:00`.
- Importi in euro, numeri con due decimali, nome del campo che finisce con `_eur`. Percentuali come frazione (`sconto_pct` 0,10 = 10%), come nel foglio `Contratti`.
- I nomi dei campi sono quelli delle colonne dei file del cliente (`codice_stand`, `id_espositore`, `id_contratto`, `sconto_pct`, `imponibile_eur`, `codice_voce`…); quelli nuovi sono in italiano e in `snake_case`.
- I codici delle voci sono quelli del listino (`SPAZIO-P1`, `MAGG-ANGOLO`, `EX-ARR`, `SP-STAGE`…).
- Le liste si restituiscono intere, senza paginazione: i dati sono piccoli (135 espositori, 130 stand, 20 voci di listino, circa 200 contratti; decisioni §5).

**Errori.** Ogni risposta d'errore ha il corpo `{"errore": "testo in italiano"}`. Sempre possibili: `401` «Non autenticato: manca la chiave o l'utente.» e `403` «Il tuo ruolo non può fare questa operazione.» Gli altri sono scritti nella scheda.

**Dati reali e simulati** (decisione del 2/11/2026, `docs/decisioni/2026-11-02-correzioni-dopo-la-seconda-analisi.md`). `POST /api/ingressi`, `POST /api/visite` e `GET /api/presenze` hanno un campo `origine`: `reale` o `simulatore`, predefinito `reale`. Per le presenze è un parametro facoltativo. Le doppie letture si cercano solo dentro la stessa origine. Per le visite chi scansiona è un altro campo, `scansionato_da` (`visitatore` o `stand`).

**Contratti e preventivi.** Un preventivo è un contratto in uno stato: `in approvazione` (sconto oltre il 10% e fino al 20%), `da firmare` (sconto fino al 10%), `firmato`, `acconto pagato`, `saldato`, `annullato`. Lo stato `bozza` esiste solo nell'app: il preventivo si salva in una sola chiamata e nasce già `da firmare` o `in approvazione`. Gli stati sono quelli di `docs/lavoro-svolto/M1/processo-di-vendita.md` (ASSUNZIONE). Gli stati di uno stand sono `libero`, `in preventivo` e `venduto`.

## 3. Le schede

### 1. `GET /api/io`

- **Nome:** `chiSonoIo`.
- **Scopo:** dire all'app chi è l'utente: nome, ruolo ed eventuale espositore a cui è legato.
- **Chi la usa:** Power Apps all'avvio, per mostrare i pulsanti del ruolo (M4 - T1); le pagine web dopo il login.
- **Ruolo:** ogni utente noto.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri e body:** nessuno.
- **Risposta `200`:**

```json
{
  "nome": "(nome dell'utente)",
  "email": "(email dell'utente)",
  "ruolo": "commerciale",
  "id_espositore": null
}
```

`ruolo` vale `amministratore`, `commerciale`, `staff` o `espositore`; `id_espositore` c'è solo per l'espositore.

- **Errori:** `401` «Non autenticato: manca la chiave o l'utente.»; `403` «Utente non riconosciuto: non ha un ruolo.»

### 2. `GET /api/listino`

- **Nome:** `leggiListino`.
- **Scopo:** il listino dell'edizione con le disponibilità attuali delle sponsorizzazioni e i parametri dell'edizione.
- **Chi la usa:** Power Apps: schermata del listino (M4 - T1), preventivo (M4 - T2), rinnovi (M4 - T5), flussi (M5 - T3).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri:**

| Parametro | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `edizione` | intero | no | Predefinito 2026. Nei file esiste solo il `Listino_2026` |

- **Risposta `200`** (le voci sono 18 vendibili; qui ridotte a tre; le condizioni sono 2):

```json
{
  "edizione": 2026,
  "parametri_edizione": {
    "primo_giorno": "2026-12-18",
    "scadenza_saldo": "2026-11-18",
    "data_limite_vendite": null,
    "scadenza_prelazione": "2026-03-31"
  },
  "voci": [
    { "codice": "SPAZIO-P1", "voce": "Area espositiva Console & PC", "unita": "m²", "prezzo_unitario_eur": 190.00, "disponibilita": null },
    { "codice": "EX-ARR", "voce": "Arredo base (al m²)", "unita": "m²", "prezzo_unitario_eur": 25.00, "disponibilita": null },
    { "codice": "SP-STAGE", "voce": "Naming Main Stage", "unita": "pacchetto", "prezzo_unitario_eur": 40000.00, "disponibilita": 1, "venduti": 0, "disponibili": 1 }
  ],
  "condizioni": [
    { "codice": "COND-ACCONTO", "valore": 0.30, "nota": "saldo entro 30 giorni prima dell'apertura" },
    { "codice": "COND-PRELAZ", "valore": null, "nota": "fino al 31 marzo 2026 sullo stesso stand" }
  ]
}
```

`disponibilita`, `venduti` e `disponibili` ci sono solo per le sponsorizzazioni (`SP-…`): `venduti` è la somma delle quantità nelle righe dei contratti non annullati dell'edizione (decisione del 2/11, `docs/decisioni/2026-11-02-sponsorizzazioni-senza-tabella.md`; «non annullati» è un'ASSUNZIONE). `primo_giorno` è il primo giorno di fiera (C3, da confermare); `scadenza_saldo` è `primo_giorno` meno 30 giorni; `data_limite_vendite` è vuoto finché il cliente non risponde a C8; `scadenza_prelazione` è la data del listino (C6). Sono parametri dell'edizione e non stanno nel codice.

- **Errori:** `404` «Non c'è un listino per l'edizione 2025.»

### 3. `GET /api/stand`

- **Nome:** `elencoStand`.
- **Scopo:** la planimetria dell'edizione, con lo stato di ogni stand.
- **Chi la usa:** Power Apps: planimetria (M4 - T1) e scelta dello stand nel preventivo (M4 - T2).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri:**

| Parametro | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `edizione` | intero | no | Predefinito 2026. Gli stand 2026 sono 130, tutti `libero` finché non ci sono contratti 2026 |
| `padiglione` | stringa | no | `P1`, `P2` o `P3` |

- **Risposta `200`** (ridotta a due stand):

```json
[
  { "codice_stand": "P1-A07", "padiglione": "P1", "nome_padiglione": "Console & PC", "mq": 144, "posizione": "angolo", "attivo_dal": 2024, "stato": "libero", "id_contratto": null },
  { "codice_stand": "P1-A01", "padiglione": "P1", "nome_padiglione": "Console & PC", "mq": 36, "posizione": "linea", "attivo_dal": 2024, "stato": "in preventivo", "id_contratto": "C2026-0001" }
]
```

`stato` vale `libero`, `in preventivo` o `venduto` ed è quello dello stand nell'edizione richiesta.

- **Errori:** `404` «Edizione non trovata.»

### 4. `GET /api/espositori`

- **Nome:** `elencoEspositori` (aggiunta di questo documento).
- **Scopo:** l'anagrafica degli espositori, per sceglierne uno nel preventivo. Non contiene referenti né indirizzi: quelli stanno solo nella chiamata 6, per i flussi.
- **Chi la usa:** Power Apps: schermata del preventivo (M4 - T2).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri e body:** nessuno.
- **Risposta `200`** (ridotta a un espositore):

```json
[
  { "id_espositore": "ESP060", "ragione_sociale": "(ragione sociale)", "partita_iva": "(partita IVA)", "settore": "Hardware e periferiche", "citta": "Verona" }
]
```

- **Errori:** nessuno oltre ai comuni.

### 5. `POST /api/preventivi`

- **Nome:** `creaPreventivo`.
- **Scopo:** salvare un preventivo intero (testata e righe) in **una sola chiamata** e in **una sola transazione**: tutto o niente. Il server calcola gli importi; i totali che arrivano dal client non esistono.
- **Chi la usa:** Power Apps: schermata del preventivo (M4 - T2) e pulsante «Rinnova» (M4 - T5).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Body:**

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `edizione` | intero | sì | Per ora 2026 |
| `codice_stand` | stringa | sì | Uno stand `libero` dell'edizione |
| `id_espositore` | stringa | sì | Un espositore dell'anagrafica |
| `sconto_pct` | numero | no | Da 0 a 0,20; predefinito 0. Si toglie dal totale a listino intero |
| `righe` | elenco | no | Solo extra e sponsorizzazioni: ogni elemento ha `codice_voce` (stringa, un `EX-…` o un `SP-…` del listino) e `quantita` (intero, almeno 1) |

L'**area** (`SPAZIO-P1`, `SPAZIO-P2` o `SPAZIO-P3`, dal padiglione dello stand) e la **maggiorazione** (`MAGG-…`, dalla posizione) non si mandano: le aggiunge il server dalla planimetria. La maggiorazione si calcola sul solo costo dell'area. Un solo allaccio elettrico (`EX-EL3` oppure `EX-EL6`) per preventivo, come in tutti i 198 contratti (ASSUNZIONE).

Esempio: lo stand `P1-A07` (144 m², angolo), arredo base, allaccio da 6 kW, sconto 10%.

```json
{
  "edizione": 2026,
  "codice_stand": "P1-A07",
  "id_espositore": "ESP013",
  "sconto_pct": 0.10,
  "righe": [
    { "codice_voce": "EX-ARR", "quantita": 144 },
    { "codice_voce": "EX-EL6", "quantita": 1 }
  ]
}
```

- **Risposta `201`:**

```json
{
  "id_contratto": "C2026-0001",
  "edizione": 2026,
  "stato": "in approvazione",
  "codice_stand": "P1-A07",
  "id_espositore": "ESP013",
  "sconto_pct": 0.10,
  "righe": [
    { "riga": 1, "codice_voce": "SPAZIO-P1", "descrizione": "Area espositiva P1-A07", "quantita": 144, "prezzo_unitario_eur": 190.00, "importo_eur": 27360.00 },
    { "riga": 2, "codice_voce": "MAGG-ANGOLO", "descrizione": "Maggiorazione stand angolo", "quantita": 1, "prezzo_unitario_eur": 2736.00, "importo_eur": 2736.00 },
    { "riga": 3, "codice_voce": "EX-ARR", "descrizione": "Arredo base", "quantita": 144, "prezzo_unitario_eur": 25.00, "importo_eur": 3600.00 },
    { "riga": 4, "codice_voce": "EX-EL6", "descrizione": "Allaccio elettrico 6 kW", "quantita": 1, "prezzo_unitario_eur": 420.00, "importo_eur": 420.00 }
  ],
  "imponibile_listino_eur": 34116.00,
  "imponibile_eur": 30704.40,
  "chiusore": null
}
```

Lo stand passa a `in preventivo`. Con uno sconto fino al 10% il preventivo nasce `da firmare`; oltre il 10% e fino al 20% nasce `in approvazione` e non si può firmare finché non c'è l'approvazione (chiamata 7). L'imponibile è arrotondato al centesimo.

- **Errori:** `404` «Stand o espositore non trovato.»; `409` «Stand già venduto nell'edizione 2026.» (anche se ha già un preventivo attivo); `409` «Sponsorizzazione esaurita: SP-STAGE disponibile 1, già venduto 1.»; `422` «Sconto oltre il 20%: non ammesso.»; `422` «Codice voce non valido: …» (anche un `SPAZIO-…` o un `MAGG-…` mandato dal client); `422` «Quantità non valida.»; `422` «Un solo allaccio elettrico per preventivo.»

### 6. `GET /api/contratti`

- **Nome:** `elencoContratti` (aggiunta di questo documento).
- **Scopo:** elenco dei contratti e dei preventivi, ognuno con le sue righe e i suoi pagamenti, con le scadenze e l'etichetta «in ritardo». Serve a mostrare contratti e scadenze, a leggere un preventivo da approvare, a sapere chi può rinnovare e a decidere a chi mandare un promemoria.
- **Chi la usa:** Power Apps: elenco e dettaglio dei contratti (M4 - T3), acconti e saldi (M4 - T4), rinnovi (M4 - T5); flussi: approvazione (M5 - T1), solleciti (M5 - T2), campagna di rinnovo (M5 - T3).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri** (tutti facoltativi, si combinano):

| Parametro | Tipo | Descrizione |
|---|---|---|
| `edizione` | intero | 2024, 2025 o 2026 |
| `stato` | stringa | Uno degli stati dei contratti |
| `id_espositore` | stringa | Contratti di un espositore |
| `codice_stand` | stringa | Contratti di uno stand |
| `id_contratto` | stringa | Un solo contratto (il flusso di approvazione lo legge così) |

- **Risposta `200`** (un contratto 2025 reale, `C2025-0094`; le righe 3, 4 e 5 sono omesse; l'anagrafica è omessa):

```json
[
  {
    "id_contratto": "C2025-0094",
    "edizione": 2025,
    "stato": "saldato",
    "codice_stand": "P1-A02",
    "espositore": { "id_espositore": "ESP060", "ragione_sociale": "(ragione sociale)", "email_referente": "(indirizzo del referente)" },
    "rinnovo": true,
    "sconto_pct": 0.00,
    "imponibile_listino_eur": 14040.00,
    "imponibile_eur": 14040.00,
    "data_firma": "2025-09-12",
    "chiusore": null,
    "righe": [
      { "riga": 1, "codice_voce": "SPAZIO-P1", "descrizione": "Area espositiva P1-A02", "quantita": 64, "prezzo_unitario_eur": 180.00, "importo_eur": 11520.00 },
      { "riga": 2, "codice_voce": "EX-EL6", "descrizione": "Allaccio elettrico", "quantita": 1, "prezzo_unitario_eur": 420.00, "importo_eur": 420.00 }
    ],
    "pagamenti": [
      { "tipo": "acconto", "scadenza": "2025-09-27", "pagato_il": "2025-10-02", "importo_eur": null, "importo_previsto_eur": 4212.00, "in_ritardo": true, "giorni_di_ritardo": 5 },
      { "tipo": "saldo", "scadenza": "2025-11-19", "pagato_il": "2025-11-29", "importo_eur": null, "importo_previsto_eur": 9828.00, "in_ritardo": true, "giorni_di_ritardo": 10 }
    ]
  }
]
```

`in_ritardo` è un'etichetta calcolata, non uno stato: vale `true` quando la scadenza è passata e `pagato_il` manca (da sollecitare), oppure quando `pagato_il` è dopo la scadenza (pagato in ritardo, come nel 61% degli acconti dei dati); `giorni_di_ritardo` conta i giorni (fino a oggi se non è pagato). `importo_eur` è l'importo registrato (vuoto: nei file i pagamenti hanno solo le date; se il cliente vuole registrare gli importi, IN ATTESA C8); `importo_previsto_eur` è calcolato: acconto 30% dell'imponibile e saldo per differenza (ASSUNZIONE). Nei contratti 2024 `id_espositore` può essere vuoto («da collegare», M2 - T8). Per i preventivi le righe e l'imponibile sono quelli della chiamata 5 e `pagamenti` è vuoto fino alla firma. `email_referente` esce solo qui, per i flussi di M5; l'app non la mostra.

- **Errori:** `404` solo con `id_contratto` che non esiste: «Contratto non trovato.»

### 7. `POST /api/contratti/{id_contratto}/approvazione`

- **Nome:** `registraEsitoApprovazione` (aggiunta di questo documento).
- **Scopo:** scrivere l'esito dell'approvazione di un preventivo con sconto oltre il 10%: approvato o rifiutato, con il commento dell'approvatore.
- **Chi la usa:** il flusso di approvazione (M5 - T1), con l'account di servizio.
- **Ruolo:** amministratore. L'approvatore è un parametro del flusso e non un ruolo (C7, IN ATTESA).
- **Nel connector:** sì. **Stato:** Confermato.
- **Body:**

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `esito` | stringa | sì | `approvato` oppure `rifiutato` |
| `commento` | stringa | sì se `rifiutato` | Il commento dell'approvatore |
| `approvato_da` | stringa | no | Email dell'approvatore (registrata nel contratto) |

```json
{ "esito": "approvato", "commento": "Sconto concordato con la direzione." }
```

- **Risposta `200`:** il contratto aggiornato, come nella chiamata 6. Con `approvato` lo stato passa da `in approvazione` a `da firmare`; con `rifiutato` il preventivo resta modificabile (stato `bozza` nell'app) e lo stand resta `in preventivo`.
- **Errori:** `404` «Contratto non trovato.»; `409` «Il preventivo non è in approvazione.»; `422` «Il commento è obbligatorio quando si rifiuta.»

### 8. `POST /api/contratti/{id_contratto}/firma`

- **Nome:** `firmaContratto`.
- **Scopo:** registrare la firma del contratto: data e chi ha chiuso la vendita; lo stand risulta `venduto` e si calcolano le scadenze di acconto e saldo.
- **Chi la usa:** Power Apps: schermata del contratto (M4 - T3).
- **Ruolo:** amministratore, commerciale. Il «chiusore» è l'utente dell'header `X-Utente-Email`.
- **Nel connector:** sì. **Stato:** Confermato.
- **Body:**

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `data_firma` | data | no | Predefinita: oggi, con la data del server |

- **Risposta `200`:** il contratto, come nella chiamata 6, con `stato` `firmato`, `data_firma`, `chiusore` e i due `pagamenti` con le scadenze. Per un preventivo con sconto 5% sullo stesso stand (imponibile 34.116,00 × 0,95 = 32.410,20 €) firmato il 12/11/2026:

```json
{
  "id_contratto": "C2026-0002",
  "stato": "firmato",
  "imponibile_eur": 32410.20,
  "data_firma": "2026-11-12",
  "chiusore": "(email dell'utente)",
  "pagamenti": [
    { "tipo": "acconto", "scadenza": "2026-11-18", "pagato_il": null, "importo_eur": null, "importo_previsto_eur": 9723.06, "in_ritardo": false, "giorni_di_ritardo": null },
    { "tipo": "saldo", "scadenza": "2026-11-18", "pagato_il": null, "importo_eur": null, "importo_previsto_eur": 22687.14, "in_ritardo": false, "giorni_di_ritardo": null }
  ]
}
```

L'acconto scade alla firma più 15 giorni (27/11) ma mai dopo il saldo (18/11): si taglia al giorno del saldo e le due scadenze coincidono (regola provvisoria, IN ATTESA C8). Il saldo scade 30 giorni prima del primo giorno di fiera.

- **Errori:** `404` «Contratto non trovato.»; `409` «Il preventivo è in approvazione: non si può firmare.»; `409` «Contratto già firmato.»; `409` «Vendite chiuse: la data limite è passata.» (solo quando `data_limite_vendite` è impostata; IN ATTESA C8); `422` «Data di firma non valida.»

### 9. `POST /api/contratti/{id_contratto}/pagamenti`

- **Nome:** `registraPagamento`.
- **Scopo:** registrare il pagamento di un acconto o di un saldo.
- **Chi la usa:** Power Apps: acconti e saldi (M4 - T4); i flussi, per chiudere un sollecito (M5 - T2).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Body:**

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `tipo` | stringa | sì | `acconto` oppure `saldo` |
| `pagato_il` | data | sì | Il giorno del pagamento: senza data il pagamento non si registra |
| `importo_eur` | numero | no | Solo se il cliente vuole registrare gli importi (IN ATTESA C8) |

```json
{ "tipo": "acconto", "pagato_il": "2026-11-16" }
```

- **Risposta `201`:** il pagamento e lo stato del contratto: dopo l'acconto `acconto pagato`, dopo il saldo `saldato`. Un pagamento oltre la scadenza si registra comunque e `in_ritardo` resta `true` nella lettura.

```json
{ "tipo": "acconto", "scadenza": "2026-11-18", "pagato_il": "2026-11-16", "importo_eur": null, "in_ritardo": false, "giorni_di_ritardo": null, "stato_contratto": "acconto pagato" }
```

- **Errori:** `404` «Contratto non trovato.»; `409` «Il contratto non è firmato.»; `409` «Il pagamento di questo tipo è già registrato.»; `422` «Manca la data di pagamento.»

### 10. `GET /api/anomalie`

- **Nome:** `elencoAnomalie`.
- **Scopo:** l'elenco delle righe in quarantena, con la regola e il motivo, per gestirle dall'ufficio.
- **Chi la usa:** Power Apps: coda anomalie (M4 - T6).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri** (facoltativi): `stato` (`da_gestire`, `corretta` o `esclusa`) e `fonte` (per esempio `visite_stand_2025`, `tornelli_2025`, `commerciale`).
- **Risposta `200`** (la riga da 912 scansioni delle 08:00 del 19/12/2025 su `P1-A02`):

```json
[
  {
    "id": 1,
    "fonte": "visite_stand_2025",
    "riga_grezza": "P1-A02,2025-12-19,08:00,912",
    "regola": "Q-VIS-01",
    "motivo": "912 scansioni alle 08:00, prima dell'apertura e 63 volte la media delle altre righe dello stand.",
    "proposta": "Escludere la riga.",
    "stato": "da_gestire",
    "gestita_da": null,
    "gestita_il": null
  }
]
```

La `regola` è un codice `Q-…` di `docs/lavoro-svolto/M1/regole-di-qualita.md`; il `motivo` è scritto in italiano per l'ufficio (M1 - T4, M2 - T10).

- **Errori:** `422` «Stato non valido.» se `stato` non è uno dei tre.

### 11. `PATCH /api/anomalie/{id}`

- **Nome:** `aggiornaAnomalia`.
- **Scopo:** cambiare lo stato di una riga della coda: corretta o esclusa, registrando chi e quando. Cambia la coda, mai il file del cliente né i dati grezzi.
- **Chi la usa:** Power Apps: pulsanti «Correggi» ed «Escludi» (M4 - T6).
- **Ruolo:** amministratore, commerciale.
- **Nel connector:** sì. **Stato:** Confermato.
- **Body:**

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `stato` | stringa | sì | `corretta` oppure `esclusa` |
| `nota` | stringa | no | Cosa è stato fatto |

```json
{ "stato": "esclusa", "nota": "Riga fuori orario, confermata dall'ufficio." }
```

- **Risposta `200`:** la riga aggiornata, come nella chiamata 10, con `gestita_da` (l'utente dell'header) e `gestita_il`.
- **Errori:** `404` «Anomalia non trovata.»; `409` «La riga è già stata gestita.» (ASSUNZIONE: una riga gestita non si riapre); `422` «Stato non valido.»

### 12. `GET /api/presenze?giorno=`

- **Nome:** `leggiPresenze`.
- **Scopo:** le persone presenti in ogni padiglione in un giorno, stimate con una permanenza media, con il picco del giorno, il picco di persone entrate in un'ora e il confronto con la soglia.
- **Chi la usa:** cruscotto dello staff (M7 - T6) e flusso di allerta (M5 - T4).
- **Ruolo:** staff, amministratore.
- **Nel connector:** sì. **Stato:** Confermato.
- **Parametri:**

| Parametro | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `giorno` | data | sì | Il giorno da leggere (per le prove, `2025-12-20`) |
| `origine` | stringa | no | `reale` (predefinita) o `simulatore` |

- **Risposta `200`** (valori del 20/12/2025 dell'analisi §7; capienze e soglia sono provvisorie):

```json
{
  "giorno": "2025-12-20",
  "origine": "reale",
  "permanenza_ore": 4,
  "per_padiglione": [
    { "padiglione": "P1", "presenti": 13936, "capienza": 15000, "percentuale": 0.93, "soglia_superata": true },
    { "padiglione": "P2", "presenti": 4063, "capienza": 4500, "percentuale": 0.90, "soglia_superata": true },
    { "padiglione": "P3", "presenti": 2039, "capienza": 2300, "percentuale": 0.89, "soglia_superata": false }
  ],
  "capienze_provvisorie": true,
  "soglia_pct": 0.90,
  "picco": { "istante": "2025-12-20T13:30:00+01:00", "presenti": 20038 },
  "picco_persone_ora": { "ora": "2025-12-20T10:00:00+01:00", "persone": 8647 }
}
```

Le presenze sono una stima: ogni persona è presente dalla prima lettura accettata del biglietto in quel giorno (Family = 4 persone) per la durata della permanenza, nel padiglione del varco d'ingresso (decisione di M2 - T5: 4 ore regolabile da 2 a 5, ASSUNZIONE). `picco_persone_ora` è il massimo di persone entrate in un'ora, con la stessa regola (decisione del 2/11). Le capienze (P1 15.000, P2 4.500, P3 2.300) e la soglia (0,90) sono esempi nostri finché il cliente non risponde a C2.

- **Errori:** `404` «Nessun dato per il giorno richiesto.»; `422` «Giorno non valido.»

**La curva della giornata: `GET /api/presenze/andamento?giorno=&origine=`** (`leggiAndamento`, aggiunta il 25/11 per il cruscotto, `docs/decisioni/2026-11-25-andamento-delle-presenze-per-il-cruscotto.md`). Non è nel connector né nella specifica. Stessi parametri, stessi ruoli e stessi errori di `leggiPresenze`. Risposta `200` (il 20/12/2025 sui dati veri, `punti` ridotto a un elemento):

```json
{
  "giorno": "2025-12-20",
  "origine": "reale",
  "ora_dati": "2025-12-20T13:30:00+01:00",
  "chiusura": "19:00",
  "padiglioni": [
    { "padiglione": "P1", "nome": "Console & PC" },
    { "padiglione": "P2", "nome": "Esports & Community" },
    { "padiglione": "P3", "nome": "Indie, Retro & Cosplay" }
  ],
  "punti": [ { "istante": "2025-12-20T13:30:00+01:00", "totale": 19243, "per_padiglione": { "P1": 13406, "P2": 3893, "P3": 1944 } } ]
}
```

Un punto ogni 5 minuti, quelli di `kpi.presenze_stimate`. `ora_dati` è l'istante a cui si riferisce `leggiPresenze`. Per oggi e per il simulatore i punti si fermano lì: dopo non è ancora successo niente.

### 13. `POST /api/ingressi`

- **Nome:** `registraIngressi`.
- **Scopo:** ricevere le letture dei tornelli, una o a blocchi, salvare la riga grezza e applicare le stesse regole degli adattatori (rifiuti, doppie letture, rientri, codici assenti). Un solo insieme di regole.
- **Chi la usa:** i varchi in tempo reale e il simulatore (M7 - T4 e T5).
- **Ruolo:** chiave dei varchi.
- **Nel connector:** no. **Stato:** Confermato.
- **Body:** fino a 1.000 letture per chiamata.

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `eventi` | elenco | sì | Ogni elemento ha i campi qui sotto |
| `id_evento` | stringa | sì | Identificatore della lettura: rinviata due volte non si conta due volte |
| `codice_biglietto` | stringa | sì | Il codice del biglietto (nel 2025 per esempio `T25041075`) |
| `varco` | stringa | sì | `P1-Nord`, `P1-Sud`, `P2-Ovest` o `P3-Est` |
| `istante` | istante | sì | ISO 8601 con fuso |
| `esito` | stringa | sì | `OK` oppure `KO` |
| `origine` | stringa | no | `reale` (predefinita) o `simulatore` |

```json
{
  "eventi": [
    { "id_evento": "V-0001", "codice_biglietto": "T25041075", "varco": "P1-Sud", "istante": "2025-12-19T09:00:05+01:00", "esito": "OK", "origine": "reale" }
  ]
}
```

- **Risposta `200`:** una riga per ogni lettura scartata, con il motivo.

```json
{ "ricevute": 1, "accettate": 1, "gia_viste": 0, "scartate": [] }
```

Esempio di lettura scartata: `{ "id_evento": "V-0002", "motivo": "Codice biglietto sconosciuto: in quarantena." }`. Le letture rifiutate dal varco (`KO`) si salvano e non sono ingressi.

- **Errori:** `422` «Troppe letture in una chiamata: al massimo 1.000.»; `422` «Lettura non valida: …»

### 14. `POST /api/visite`

- **Nome:** `registraVisita`.
- **Scopo:** registrare la visita a uno stand, con l'ora del **server** e senza dati personali. È la stessa chiamata nelle due varianti della pagina di scansione.
- **Chi la usa:** la pagina di scansione (M7 - T9) e il simulatore (M7 - T5).
- **Ruolo:** nessun login. Variante del visitatore: il codice del biglietto e il codice del giorno dello stand; variante del personale: il personale scansiona il biglietto.
- **Nel connector:** no. **Stato:** Confermato; la variante (chi scansiona) è IN ATTESA (C9, C13).
- **Body:**

| Campo | Tipo | Obbligatorio | Descrizione |
|---|---|---|---|
| `codice_stand` | stringa | sì | Per esempio `P1-A12` |
| `codice_biglietto` | stringa | no | Obbligatorio per le visite vere; assente nelle visite del simulatore, che sono anonime |
| `codice_giorno` | stringa | no | Solo se si costruisce M7 - T11 (QR dello stand con codice del giorno) |
| `scansionato_da` | stringa | sì | `visitatore` oppure `stand` |
| `origine` | stringa | no | `reale` (predefinita) o `simulatore` |

```json
{ "codice_stand": "P1-A12", "codice_biglietto": "T25000001", "scansionato_da": "visitatore" }
```

- **Risposta:** `201` «registrata», `200` «già timbrata», `422` «rifiutata» con il motivo.

```json
{ "esito": "registrata", "stand_timbrati_oggi": 3, "padiglioni_timbrati": 2, "padiglioni_totali": 3 }
```

Una riga per scansione, con vincolo unico su biglietto, stand e giorno quando il codice del biglietto c'è. Il server controlla che il biglietto esista e sia entrato ai tornelli quel giorno. Nessun dato nuovo sui minori. Le scansioni rifiutate vanno in quarantena con il motivo.

- **Errori:** `404` «Stand sconosciuto.»; `422` «Rifiutata: biglietto non trovato.»; `422` «Rifiutata: il biglietto non è entrato oggi.»; `422` «Rifiutata: codice del giorno non valido.»

### 15. `GET /api/espositori/me/visite`

- **Nome:** `leggiVisiteEspositore`.
- **Scopo:** le visite del **proprio** stand per il portale. L'espositore è quello del login: non c'è un parametro che lo scelga, mai.
- **Chi la usa:** portale degli espositori (M7 - T10).
- **Ruolo:** espositore.
- **Nel connector:** no. **Stato:** Confermato.
- **Parametri:** `edizione` (intero, facoltativo; predefinita l'ultima con dati).
- **Risposta `200`** (lo stand `P1-A12` nel 2025, dati reali; `per_ora` ridotto a un elemento):

```json
{
  "codice_stand": "P1-A12",
  "padiglione": "P1",
  "mq": 48.00,
  "posizione": "penisola",
  "edizione": 2025,
  "granularita": "ora",
  "nessun_dato": false,
  "totale": 1005,
  "per_giorno": [
    { "data": "2025-12-19", "visite": 268 },
    { "data": "2025-12-20", "visite": 412 },
    { "data": "2025-12-21", "visite": 325 }
  ],
  "ora_di_punta": { "data": "2025-12-20", "ora": "12:00", "visite": 90 },
  "per_ora": [ { "data": "2025-12-20", "ora": "12:00", "visite": 90 } ]
}
```

Le visite 2025 sono conteggi orari; dal 2026 sono una riga per scansione: la risposta mostra per ora in tutti e due i casi. Per gli stand venduti senza dati `nessun_dato` è `true` e `totale` è vuoto: mai zero.

`padiglione`, `mq` e `posizione` descrivono il proprio stand e ci sono anche senza visite (aggiunti il 25/11 per il portale, `docs/decisioni/2026-11-25-dati-dello-stand-nel-portale.md`).

- **Errori:** `403` «Questa pagina è solo per gli espositori.»; `404` «Lo stand non ha un contratto in questa edizione.»

### 16. `GET /api/classifica`

- **Nome:** `leggiClassifica`.
- **Scopo:** la classifica degli stand per classe di dimensione (L, M, S), per i conteggi di visite. Lo staff vede posizioni e conteggi; l'espositore vede solo la propria classe e la propria posizione, mai i conteggi degli altri.
- **Chi la usa:** cruscotto dello staff e portale (M7 - T12).
- **Ruolo:** staff, amministratore, espositore (solo la sua posizione).
- **Nel connector:** no. **Stato:** **Proposta al cliente** (P3, C13): si costruisce solo se il cliente approva.
- **Parametri:** `edizione` (intero, facoltativo).
- **Risposta `200`** per l'espositore di `P1-A12` (classe M, 38 stand con dati nel 2025):

```json
{ "edizione": 2025, "classe": "M", "posizione": 1, "su": 38 }
```

Per lo staff: `{ "edizione": 2025, "classi": [ { "classe": "L", "stand": [ { "posizione": 1, "codice_stand": "P1-A09", "visite": 2141 } ] } ] }`, con i primi tre di ogni classe e poi gli altri.

- **Errori:** `404` «Nessuna classifica per l'edizione richiesta.»

### 17. `GET /api/passaporto/{codice_biglietto}`

- **Nome:** `leggiPassaporto`.
- **Scopo:** gli stand e i padiglioni timbrati oggi da un biglietto e lo sconto sul biglietto 2027 raggiunto.
- **Chi la usa:** la pagina di scansione (M7 - T9, T12), dopo ogni timbro.
- **Ruolo:** nessun login: il visitatore si identifica con il codice del biglietto.
- **Nel connector:** no. **Stato:** **Proposta al cliente** (passaporto, C13): si costruisce solo se il cliente approva.
- **Parametri:** `giorno` (data, facoltativo; predefinito oggi).
- **Risposta `200`:**

```json
{ "codice_biglietto": "T25000001", "giorno": "2025-12-20", "stand_timbrati": 5, "padiglioni_timbrati": 2, "sconto_pct_raggiunto": 0.05 }
```

Soglie proposte: 5 stand con almeno 2 padiglioni = 5%; 10 stand in tutti e 3 i padiglioni = 10%; 15 stand in tutti e 3 i padiglioni = 15% (tetto). Percentuali e tetto li decide il cliente (C13); lo sconto non si costruisce prima della risposta del docente su D8 (M7 - T12).

- **Errori:** `404` «Biglietto non trovato.»

## 4. Schermata o flusso → operazione

| Schermata o flusso | Task | Operazioni | Esito |
|---|---|---|---|
| Pulsanti per ruolo, all'avvio dell'app | M4 - T1 | 1 `GET /api/io` | Coperta |
| Listino | M4 - T1 | 2 `GET /api/listino` | Coperta |
| Planimetria con lo stato degli stand | M4 - T1 | 3 `GET /api/stand` | Coperta |
| Preventivo: scelta dello stand | M4 - T2 | 3 `GET /api/stand` | Coperta |
| Preventivo: scelta dell'espositore dall'anagrafica | M4 - T2 | 4 `GET /api/espositori` | **MANCAVA**: aggiunta |
| Preventivo: extra e sponsorizzazioni con la disponibilità | M4 - T2 | 2 `GET /api/listino` (`disponibili`) | Coperta |
| Preventivo: salvataggio | M4 - T2 | 5 `POST /api/preventivi` | Coperta |
| Contratto: elenco e dettaglio con lo stato | M4 - T3 | 6 `GET /api/contratti` | **MANCAVA**: aggiunta |
| Contratto: firma | M4 - T3 | 8 `POST /api/contratti/{id_contratto}/firma` | Coperta |
| Acconti e saldi: scadenze e ritardi | M4 - T4 | 6 `GET /api/contratti` | **MANCAVA**: aggiunta |
| Acconti e saldi: registra un pagamento | M4 - T4 | 9 `POST /api/contratti/{id_contratto}/pagamenti` | Coperta |
| Rinnovi: chi può rinnovare e stato della prelazione | M4 - T5 | 6 `GET /api/contratti` (`edizione` precedente) e 2 `GET /api/listino` (`parametri_edizione`) | **MANCAVA**: aggiunta |
| Rinnovi: pulsante «Rinnova» | M4 - T5 | 5 `POST /api/preventivi` | Coperta |
| Coda anomalie | M4 - T6 | 10 `GET /api/anomalie`, 11 `PATCH /api/anomalie/{id}` | Coperta |
| Flusso di approvazione: leggere il preventivo | M5 - T1 | 6 `GET /api/contratti` (`id_contratto`) | **MANCAVA**: aggiunta |
| Flusso di approvazione: scrivere l'esito | M5 - T1 | 7 `POST /api/contratti/{id_contratto}/approvazione` | **MANCAVA**: aggiunta |
| Flusso di scadenze e solleciti | M5 - T2 | 6 `GET /api/contratti` (scadenze e indirizzi), 9 `POST …/pagamenti` | **MANCAVA**: aggiunta |
| Flusso della campagna di rinnovo | M5 - T3 | 6 `GET /api/contratti` (`edizione` precedente, con l'indirizzo del referente), 2 `GET /api/listino` | **MANCAVA**: aggiunta |
| Flusso di allerta di soglia | M5 - T4 | 12 `GET /api/presenze` | Coperta |
| Cruscotto dello staff | M7 - T6 | 12 `GET /api/presenze` (e 16 `GET /api/classifica`, proposta) | Coperta |
| Portale degli espositori | M7 - T10 | 15 `GET /api/espositori/me/visite` (e 16 `GET /api/classifica`, proposta) | Coperta |
| Pagina di scansione | M7 - T9 | 14 `POST /api/visite` (e 17 `GET /api/passaporto/{codice_biglietto}`, proposta) | Coperta |
| Varchi e simulatore | M7 - T4, T5 | 13 `POST /api/ingressi`, 14 `POST /api/visite` | Coperta |

Cosa **non** è un'operazione di questo contratto: il login delle pagine web (M7 - T3, nel `LEGGIMI.md` dell'API); la generazione dei QR degli stand con il codice del giorno (M7 - T11) e l'assegnazione a fine giornata dei codici sconto 2027 (M7 - T13), che sono operazioni interne; il caricamento dei dati (gli adattatori di M2); i report di Power BI, che leggono le viste dello schema `kpi` e non l'API; gli utenti e i dati di prova (M8 - T11).

## 5. Cosa ho fatto

- Ho riletto l'analisi (§4.3, §5.3, §5.5), il mockup («L'elenco delle operazioni dell'API»), le decisioni, il documento del processo di vendita di M1 - T1 e le task che usano l'API, e ho scritto una scheda per ognuna delle 17 chiamate: nome, metodo e percorso, scopo, chi la usa, ruolo, parametri e body con i tipi, risposta di esempio, errori, connector sì o no, stato.
- Ho costruito la tabella «schermata o flusso → operazione» (parte 4) per ogni schermata di M4, M7 e ogni flusso di M5 e ho trovato 9 voci senza operazione. Le ho coperte con tre chiamate nuove nel connector: `GET /api/espositori`, `GET /api/contratti` e `POST /api/contratti/{id_contratto}/approvazione`.
- Ho messo in testa al documento i numeri (righe, chiamate, connector, proposte).

## 6. Come l'ho provato

- **Nomi dei campi.** Ho confrontato con le intestazioni dei file del cliente tutti i nomi che il documento dice «come nel file»: colonne di `Contratti`, `Righe_contratto`, `Planimetria`, `Listino_2026`, `Espositori` e `visite_stand_2025.csv`. Esistono tutti. I campi di `POST /api/ingressi` sono nomi nuovi, perché i due file dei tornelli hanno formati diversi (`codice` e `ticket_code`, `varco` e `gate_id`).
- **Esempi.** Ho ricalcolato a mano e con uno script il preventivo di `P1-A07` (area 144 × 190 = 27.360, maggiorazione 2.736, arredo 144 × 25 = 3.600, allaccio 420: totale a listino 34.116,00 €; sconto 10% = 30.704,40 €) e la variante al 5% (32.410,20 €, acconto 9.723,06 €, saldo 22.687,14 €). Il contratto `C2025-0094`, le sue righe e le sue date sono quelle del foglio. Le 3 visite di `P1-A12` (268, 412, 325, totale 1.005, punta delle 12:00 con 90) e il picco di persone entrate in un'ora (8.647 alle 10 del 20/12/2025) sono ricalcolati dai file.
- **Codici.** Ogni `codice_voce` degli esempi è un codice del `Listino_2026`; ogni stand e ogni espositore citati esistono nei fogli.
- **Conteggi.** Le schede `###` sono 17, le righe della tabella riassuntiva 17, quelle nel connector 12 e le proposte 2: coincidono con i numeri in testa.
- **Schermate.** Ogni operazione citata nella parte 4 esiste nella tabella riassuntiva e ogni task di M4, M5 e M7 che chiama l'API compare nella parte 4.
- **Riservatezza.** Il documento non contiene nomi, indirizzi o partite IVA: l'anagrafica degli esempi è omessa.

## 7. Cosa ho deciso

1. **Il connector passa da 9 a 12 operazioni** (ASSUNZIONE, da confermare al SAL 1). Le tre in più sono le minime che coprono le schermate e i flussi delle task: nessuna è «per comodità».
2. **Il server aggiunge area e maggiorazione.** Il client manda solo extra e sponsorizzazioni, così non può sbagliare i conti né la superficie.
3. **Il preventivo è un contratto in uno stato.** Nasce `da firmare` (sconto fino al 10%) oppure `in approvazione` (oltre il 10% e fino al 20%); oltre il 20% non si salva. Lo stato `bozza` esiste solo nell'app.
4. **I parametri dell'edizione stanno nel listino** (`primo_giorno`, `scadenza_saldo`, `data_limite_vendite`, `scadenza_prelazione`), per non aggiungere una chiamata solo per tre date.
5. **Le disponibilità delle sponsorizzazioni stanno nel listino** (`venduti`, `disponibili`), con la regola del 2/11: somma delle quantità nei contratti non annullati.
6. **L'esito dell'approvazione lo scrive l'amministratore** (l'account di servizio del flusso): non aggiungo un ruolo «approvatore» perché M1 - T3 vieta di inventare ruoli. L'approvatore resta un parametro del flusso (C7).
7. **Dati reali e simulati** hanno il campo `origine`, e chi scansiona una visita il campo `scansionato_da`: decisioni del 2/11.
8. **Il picco orario è in persone** (8.647), come le presenze: decisione del 2/11.
9. **Visite e ingressi non hanno un utente:** la visita si autentica con il codice del biglietto (e quello del giorno), l'ingresso con la chiave dei varchi. Il login delle pagine web è fuori dal contratto (M7 - T1 e T3).
10. **Liste intere, senza paginazione**, come nelle decisioni §5.
11. **`email_referente` esce solo dalla chiamata 6**, perché serve ai flussi di M5; l'anagrafica della chiamata 4 non ha referenti né indirizzi.
12. **`in_ritardo` vale anche per i pagamenti già fatti dopo la scadenza**, e non solo per quelli mancanti (M1 - T1 lo definisce solo per i mancanti). Così «un pagamento oltre la scadenza risulta in ritardo» (M4 - T4) e il 61% di acconti pagati in ritardo dei dati si leggono dalla stessa etichetta; il sollecito di M5 - T2 usa `pagato_il` vuoto.

## 8. Cosa resta aperto

- **Conferma di Firas sulle 12 operazioni del connector** e da dire ad Andrea Comin e nel SAL 1. Se la conferma arriva, le task di M3 vanno riscritte da «9» a «12» operazioni: titoli e rami di M3 - T4 e T7 (che hanno «9 operazioni» nel nome), testi di M3 - T2, T4, T7 e T10 e gli `operationId` in M3 - T4. Non l'ho fatto in questa task: cambia nomi di rami e di task su GitHub.
- **Annullare un preventivo.** Nessuna schermata di M4 lo chiede, ma senza un'operazione uno stand `in preventivo` non si libera dall'app (lo stato `annullato` del processo non ha una chiamata). Proposta: non aggiungerla ora; se M4 - T2 o T3 ne hanno bisogno, si aggiunge con il sì di Firas prima del 6/11.
- **Ruoli:** la matrice di M1 - T3 (ancora da fare) può cambiare le righe «chi può chiamarla». Il ruolo dell'approvatore (C7): M8 - T11 parla di «approvatore» e «osservatore», che non sono ruoli di M7 - T3: l'approvatore è un utente `amministratore`, l'osservatore non ha un utente (M1 - T3, decisione del 4/11).
- **Dati personali.** Se la matrice di M1 - T3 dice che `email_referente` non deve uscire dall'API nemmeno per i flussi, M5 - T2 e T3 devono cercare un altro modo di avere gli indirizzi.
- **Pagamenti (C8):** registrare o no gli importi; scadenza dell'acconto alla firma o dopo 15 giorni; data limite delle vendite e firma dopo il saldo. Il contratto lascia i campi facoltativi e vuoti.
- **Prelazione e rinnovo (C6):** per quale edizione vale. Il contratto restituisce la data della prelazione e i contratti dell'edizione precedente; la regola la applica l'app.
- **Passaporto, sconto 2027 e classifica (C13, D8):** le chiamate 16 e 17 e il campo `codice_giorno` si costruiscono solo se il cliente approva; lo sconto solo dopo la risposta del docente.
- **Chi scansiona (C9, C13):** la chiamata 14 è la stessa nelle due varianti; cambia solo `scansionato_da`.
- **Capienze e soglia (C2):** i valori di esempio della chiamata 12 sono nostri.
- **Il listino esiste solo per il 2026:** la chiamata 2 per le edizioni 2024 e 2025 risponde `404`. I prezzi di quegli anni sono nelle righe dei contratti.
