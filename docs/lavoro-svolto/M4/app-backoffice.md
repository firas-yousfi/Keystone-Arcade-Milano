# App ARCADE Back-office (M4 - T1)

App canvas «ARCADE Back-office» nella soluzione ARCADE dell'ambiente ARCADE-dev, formato tablet
1366 × 768. In questa task ci sono la struttura delle schermate, i pulsanti per ruolo, il listino e la
planimetria, su dati d'esempio che il connector (M3 - T7) sostituirà cambiando solo `App.OnStart`.

## Cosa ho fatto

- Ho creato la soluzione **ARCADE** in ARCADE-dev (non gestita, editore Keystone, prefisso `key`),
  che mancava, e dentro l'app canvas in formato tablet.
- Ho costruito le 8 schermate chieste dalla task. Tre hanno contenuto (Home, Listino, Planimetria);
  le altre cinque hanno solo il titolo e «Indietro» e le riempiono M4 - T2…T6.
- Ho caricato in `App.OnStart` quattro collection d'esempio con i nomi dei campi della specifica
  `api/specifica/arcade-openapi-2.0.json`. I valori di listino e planimetria vengono da
  `dati/originali/ARCADE_Commerciale.xlsx` (fogli `Listino_2026` e `Planimetria`), letti senza
  modificarli; i tre utenti sono finti (`@example.org`), uno per `amministratore`, `commerciale` e
  `staff`.
<!-- solo team -->
- Il 5/11 ho scritto a Firas e Vincenzo per l'abbonamento Azure: Albert Buche Spinu ha già Azure
  for Students (probabilmente anche Baba e Andrea Comin), che comprende anche Azure Database for
  PostgreSQL. Ho proposto che lo usi Albert, con un gruppo di risorse per ARCADE e Vincenzo
  Collaboratore su quel gruppo; piano B Render più Neon (decisione del 2/11).
<!-- fine solo team -->

## Le schermate

| Schermata | Cosa contiene | Task che la completa |
|---|---|---|
| HomeScreen | Testata con utente, ruolo e selettore «Ruolo di prova»; barra laterale con le voci per ruolo, che si apre e si chiude dal pulsante a tre linee; riepilogo «Stand 2026 per padiglione» con contatori e barre per stato | — |
| ListinoScreen | Schede per tipo (Tutte, Aree, Maggiorazioni, Sponsorizzazioni, Extra), ricerca per codice o voce, tabella con codice, voce, unità, prezzo, disponibilità; riquadro «Condizioni». Sola lettura | — |
| PlanimetriaScreen | Filtro per padiglione, contatori per stato, legenda; mappa a 9 file (P1-A…P3-C) con una tessera per stand, colorata per stato, con numero e m²; dettaglio dello stand toccato (padiglione, m², posizione, attivo dal, stato, contratto). Sola lettura | M4 - T2 aggiunge «Crea preventivo» sugli stand liberi |
| PreventiviScreen | Solo titolo e «Indietro» | M4 - T2 |
| ContrattiScreen | Solo titolo e «Indietro» | M4 - T3 |
| PagamentiScreen | Solo titolo e «Indietro» | M4 - T4 |
| RinnoviScreen | Solo titolo e «Indietro» | M4 - T5 |
| AnomalieScreen | Solo titolo e «Indietro» | M4 - T6 |

## Pulsanti per ruolo

Le voci stanno nella barra laterale della Home. Il ruolo si legge da `varRuolo`.

| Pulsante | Apre | `amministratore` | `commerciale` | `staff`, `espositore`, `403` | Riga della matrice (M1 - T3) |
|---|---|---|---|---|---|
| Listino | ListinoScreen | sì | sì | no | 1 (V / V) |
| Planimetria | PlanimetriaScreen | sì | sì | no | 2 (V / V) |
| Preventivi | PreventiviScreen | sì | sì | no | 3 (M / M) |
| Contratti | ContrattiScreen | sì | sì | no | 4 (M / M) |
| Pagamenti | PagamentiScreen | sì | sì | no | 5 (M / M) |
| Rinnovi | RinnoviScreen | sì | sì | no | nessuna riga: stessi diritti dei contratti (ASSUNZIONE) |
| Anomalie | AnomalieScreen | sì | sì | no | 15 (M / M) |
| Approvazione sconti | ContrattiScreen | sì | **no** | no | 6 (M / V): l'esito lo registra solo l'amministratore (ASSUNZIONE sul pulsante) |

Il commerciale vede 7 voci, l'amministratore 8. Con `staff` o `espositore` non c'è nessuna voce e
la Home mostra «Questo utente non può usare il back-office». Lo stesso succede con il `403` di
`chiSonoIo`: senza utente `varRuolo` resta vuoto, quindi non vale né `amministratore` né
`commerciale`.

## Collection e operazioni dell'API

| Collection | Campi (come nella specifica) | Dati d'esempio | Operazione che la alimenterà |
|---|---|---|---|
| `colUtente` | `nome`, `email`, `ruolo`, `id_espositore` (`Utente`) | 3 utenti finti: `amministratore`, `commerciale`, `staff` | `chiSonoIo` · `GET /api/io` |
| `colListino` | `codice`, `voce`, `unita`, `prezzo_unitario_eur`, `disponibilita`, `venduti`, `disponibili` (`VoceListino`) | 18 voci di `Listino_2026` | `leggiListino` · `GET /api/listino` → `voci` |
| `colCondizioni` | `codice`, `valore`, `nota` (`CondizioneListino`) | `COND-ACCONTO`, `COND-PRELAZ` | `leggiListino` · `GET /api/listino` → `condizioni` |
| `colStand` | `codice_stand`, `padiglione`, `nome_padiglione`, `mq`, `posizione`, `attivo_dal`, `stato`, `id_contratto` (`Stand`) | 130 stand di `Planimetria` (P1 45, P2 40, P3 45) | `elencoStand` · `GET /api/stand` |

**Passaggio al connector.** Cambia solo `App.OnStart`: ogni `ClearCollect` prende i dati dalla sua
operazione invece che dai record d'esempio, e `varRuolo` si legge dal record di `chiSonoIo`. Le
schermate non cambiano. Il selettore «Ruolo di prova» ha `Visible: =CountRows(colUtente) > 1`: con
il connector arriva un solo utente e sparisce da solo.

## Variabili

- `varRuolo` (globale): il ruolo. È globale perché nasce in `App.OnStart`, dove `UpdateContext` non
  si può usare.
- `menuChiuso`, `avviaMenu` (contesto della Home): stato della barra laterale e avvio
  dell'animazione.
- `standScelto` (contesto della Planimetria): il record dello stand toccato.

## Come l'ho provato

- Compilazione pulita di tutte le schermate. Dopo ogni modifica ho compilato due volte e ho
  confrontato l'ordine dei controlli letto dalla sessione con quello scritto, schermata per
  schermata: uguale in tutte e otto.
- Verifica di accessibilità: nessun errore.
- App Checker: 3 avvisi `CollectingReadOnlyTable` (vedi «Cosa ho deciso»).
- Prova a mano in Studio, dopo «Esegui OnStart»:
  - ruolo `commerciale` → 7 voci; `amministratore` → 8, con «Approvazione sconti»; `staff` →
    nessuna voce e il messaggio «Questo utente non può usare il back-office»;
  - Listino: 18 voci + 2 condizioni = 20 righe; schede Aree 3, Maggiorazioni 3,
    Sponsorizzazioni 6, Extra 6;
  - Planimetria: 9 file e 130 tessere; contatori 112 liberi, 6 in preventivo, 12 venduti;
    toccando `P1-A07` il dettaglio dice 144 m², angolo, libero, contratto «—»;
  - ogni voce apre la sua schermata e «Indietro» torna alla Home.

![Home come commerciale](immagini/home-commerciale.png)
![Home come amministratore](immagini/home-amministratore.png)
![Home come staff: nessuna voce e il messaggio](immagini/home-staff.png)
![Listino](immagini/listino.png)
![Planimetria](immagini/planimetria.png)

## Cosa ho deciso

Differenze tra la prima versione della task e i documenti di `docs/`. I punti 1-4 li ha decisi
Firas il 4/11 (`docs/decisioni/2026-11-04-nomi-della-specifica-in-m4-t1.md`) e la task è stata
aggiornata<!-- solo team -->; i punti 5-6 sono miei, da confermare<!-- fine solo team -->:

1. **Stati dello stand**: la task dice «libero o venduto»; specifica e M1 - T1 ne hanno tre
   (`libero`, `in preventivo`, `venduto`). Tre colori.
2. **Ruolo**: la task dice «utente commerciale»; il valore è `commerciale`.
3. **Descrizione**: il campo del listino si chiama `voce`.
4. **20 voci**: sono 18 voci + 2 condizioni, come restituisce `GET /api/listino` (CA-11).
5. **«Approvazione sconti»**: l'unico pulsante diverso tra i ruoli, dalla riga 6 della matrice; per
   ora apre ContrattiScreen.
6. **Rinnovi**: nessuna riga in matrice; stessi diritti dei contratti.

Altre scelte:

- **Stati d'esempio**: in ogni padiglione `A01`-`A02` sono `in preventivo`, `A03`-`A06`
  `venduto`, gli altri `libero`. Servono solo a provare i colori: con l'API vera nel 2026 i 130 stand
  arrivano tutti `libero` (CA-13).
- **Sola lettura**: listino e planimetria non si modificano dall'app (matrice righe 1-2, «non
  modificare il listino»). Aggiungere righe servirebbe un'operazione API nuova<!-- solo team --> da decidere con Firas<!-- fine solo team -->.
- **Prezzi**: l'app formatta e basta (percentuali per le maggiorazioni, euro per il resto); nessun
  calcolo.
- **Impaginazione senza contenitori**: ogni controllo è posizionato con `X`/`Y`, calcolati dal
  riquadro a cui appartiene. Gli sfondi delle carte sono rettangoli messi per primi, sotto i testi.
- **Controlli moderni** (schede, badge, pulsanti, ricerca) per l'aspetto; colori dal mockup del
  progetto.
- Scelte diverse dal corso, dichiarate:
  - `ScreenTransition.Cover` invece di `None` per le transizioni tra schermate;
  - un `Timer` per animare l'apertura della barra (in Studio gira solo in anteprima);
  - collection caricate con `ClearCollect` in `OnStart`, come dice la decisione del 24/10 §5,
    invece delle formule con nome che App Checker suggerisce (`CollectingReadOnlyTable`): il
    connector andrà a sostituire proprio quelle righe;
  - `AccessibleLabel: ="A"` sui controlli senza testo e `TabIndex: =0` su tutti: la verifica di
    accessibilità passa, ma un lettore di schermo legge «A», quindi non rende l'app usabile da chi
    non vede.

## Cosa resta aperto

<!-- solo team -->
- Conferma di Firas sui punti 5-6 di «Cosa ho deciso».
- Le due condizioni compaiono nella schermata del listino, nel riquadro «Condizioni»: la decisione
  del 4/11 lasciava la scelta a chi costruisce l'app.
- Abbonamento Azure: la conferma di Albert e la scelta finale di Firas.
- Conferme di accesso dei sette in `docs/lavoro-svolto/M3/ambiente-developer.md`, entro il 13/11,
  in una pull request a parte.
- Passaggio al connector (dal 9/11, M3 - T7).
<!-- fine solo team -->
- La posizione dello stand si vede nel dettaglio, non sulla tessera.
<!-- solo team -->
- I sorgenti `.pa.yaml` dell'app non sono nel repository: la task non li chiede; la cartella
  `power-platform/` nasce con la task che la crea.
<!-- fine solo team -->
