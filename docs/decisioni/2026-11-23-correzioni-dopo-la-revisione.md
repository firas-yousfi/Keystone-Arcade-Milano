# Correzioni dopo la revisione del 23/11/2026 e chi fa cosa

Fatto il 23/11/2026 da Firas Yousfi con l'assistente AI: il lavoro unito dopo la sera del 21/11 (M4 - T4, M4 - T5, M3 - T11, M7 - T4, M8 - T1, le PR 206 e 207 di Alessio) e le 34 task aperte di `docs/task/README-STATO.md` sono stati letti contro il codice, il database e i file. Stato: `[DECISO]` per le correzioni e per le assegnazioni (le ha chieste Firas il 23/11, con la sola condizione che nessun lavoro nuovo vada a Babacar). Le ore e le date delle task non cambiano.

Completa `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`, di cui corregge due righe (scelta 2 e scelta 4) con un rimando qui. Le note nelle task e `README-STATO.md` sono corretti nello stesso ramo.

## 1. Cosa è stato trovato

| # | Cosa | Prova | Corretto in |
|---|---|---|---|
| 1 | **La prelazione ha la sua colonna.** La scelta 2 del 21/11 e le note di M4 - T5 e M5 - T3 dicono che l'edizione non ne ha una | `db/migrazioni/V003__pulito.sql` riga 10; `RepositoryListino.java` righe 34 e 91 (`leggiListino` la restituisce in `parametri_edizione.scadenza_prelazione`). È vuota per il 2026 (`caricamento/commerciale/carica.mjs` riga 110 non la scrive) e per il 2027 (`docs/lavoro-svolto/M8/edizione-2027.md`) | scelta 2 del 21/11, M4 - T5, M5 - T3 |
| 2 | **Le viste KPI contano anche le letture del simulatore.** `kpi.presenze_giornaliere` e `kpi.visitatori_unici` non guardano `origine` | `V011__viste_kpi_1.sql` non contiene la parola `origine`; misura di Vincenzo: il 2025 passa da 54.619 a 75.932 presenze (+21.313, `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md`, «Cosa resta aperto» 1) | V019 (sezione 2) |
| 3 | **Nessuno costruisce il pulsante «Chiedi approvazione».** L'app non chiama il flusso | `HomeScreen.pa.yaml` riga 304 apre solo Contratti; nei sorgenti non c'è nessun `.Run(`; lo richiedono M5 - T1 (passo 3) e M8 - T6 (passo 3) | M4 - T6 |
| 4 | **M3 - T11 non è chiusa.** In `main` c'è il titolo di prova | `AnomalieScreen.pa.yaml` riga 43 dice «Anomalie - TEST M3-T11» (anche dentro l'`.msapp`); `RinnoviScreen` ha 4 controlli contro i 39 di M4 - T5; mancano `varRinnovo` e `ScadenzaPrelazione` | M3 - T11 |
| 5 | **La ripubblicazione dell'API può non partire.** `main` richiede `ARCADE_CHIAVE_VARCHI` dal 23/11 alle 12:15 | `ProprietaArcade.java` riga 40 (`@NotBlank`), `api/arcade/LEGGIMI.md` riga 37; il pacchetto vuole `caricamento/tornelli/sql` (`pom.xml` riga 87). Nessuna nota a Comin lo dice | M9 - T1 |
| 6 | **«Contratti 2026 zero» non è più vero.** Sul database di Azure ci sono i due contratti dimostrativi firmati `C2026-9001` e `C2026-9002` (M8 - T11, 1.000 € ciascuno), e il prossimo preventivo 2026 si chiama `C2026-9003` | `docs/lavoro-svolto/M8/dati-di-prova.md` righe 33 e 78; `RepositoryPreventivi.java` riga 153 (numero = massimo + 1) | scelta 4 del 21/11, M4 - T4, M6 - T4, M8 - T4, M8 - T6 |
| 7 | **M8 - T8 dice «presenze +19,5%».** Sono +19,6% | 54.619 / 45.670 = +19,595%; M6 - T2 e `report-power-bi.md` riga 123 dicono già 19,6% (il 19,5% è dell'analisi del 28/10, che non si riscrive) | M8 - T8 |
| 8 | **`dati-di-prova.md`**: la frase di riga 73 finiva con i due punti e senza elenco; la voce 1 di «Cosa resta aperto» (riga 84) diceva da fare una prova già fatta il 20/11 | stesso file, righe 71 e 88 | `dati-di-prova.md` |
| 9 | **Note scadute**: «V018 non è applicata» (M6 - T4, M8 - T4: è applicata dal 21/11 sera), «i dati demo non sono su Azure» (M8 - T5, M7 - T10: ci sono dal 23/11), «in Git non c'è niente» (M5 - T1, M5 - T2: il flusso è in Git dal 23/11, `power-platform/ARCADE/Workflows/`), «migrazione nuova V018» (M7 - T4: sarà V019), `README-STATO.md` «aggiornato al 21 novembre» | `docs/lavoro-svolto/M4/acconti-e-saldi.md`; `dati-di-prova.md` riga 88; PR 202; `V018__kpi_solo_contratti_firmati.sql` esiste già | le stesse task |
| 10 | **Il testo della richiesta di approvazione, nel flusso esportato, è sbagliato**: manca lo spazio e `sconto_pct` viene dopo «% (inserire commento obbligatorio)» | `Workflows/Approvazionesconti-….json` righe 110 e 112 | M5 - T1 (nota; il flusso è suo) |
| 11 | **M5 - T1 non ha il documento né la data.** La casella era spuntata «da verificare» | `docs/lavoro-svolto/M5/approvazione-sconti.md` è ancora di 2 byte | `README-STATO.md`: la casella torna vuota finché non ci sono documento e data |

Controllato e a posto: giorni della settimana, date, ore e persone coincidono fra `README-STATO.md` e i 94 file delle task; le dipendenze esistono e scadono prima; `bash api/arcade/prova.sh` dà 319 test, 0 falliti; i numeri di M4 - T4, M7 - T4 e M8 - T8 ricalcolati dai file originali tornano (21.823 letture del 20/12/2025, P1-A12 = 268 + 412 + 325 = 1.005, imponibili 706.310,35 € e 821.730,60 €, rinnovi 70 su 88, 18 persi per 131.210 €, 40 nuovi per 195.684,45 €, 8 saldi senza data).

## 2. Chi fa cosa (i buchi)

Nessun lavoro nuovo a Babacar. Le ore stimate sono una **ASSUNZIONE** dell'assistente AI, da confermare: non cambiano le ore delle task di `README-STATO.md`.

| Cosa | Chi | Entro | Stima | Dove è scritto |
|---|---|---|---|---|
| Controllo di V018 su Azure con una `SELECT` che distingue le due versioni | Alessio | mar 24/11 | 0,5 h | M8 - T8 |
| Scadenza della prelazione 2027 scritta in `pulito.edizione` (31/03/2027, provvisoria, da confermare con il cliente) e nello script `caricamento/edizione-2027/` | Alessio | mar 24/11 | 1 h | M8 - T8 |
| **V019**: `kpi.presenze_giornaliere` e `kpi.visitatori_unici` contano solo `origine = 'reale'`; prova sul modello di `db/prove/kpi_solo_firmati.sql`; poi su Azure da Cloud Shell. Il portale non si tocca: i dati demo sono `simulatore` e si devono vedere | Alessio | mer 25/11 (prima del simulatore) | 3 h | M8 - T8, M7 - T5, M8 - T4 |
| `ARCADE_CHIAVE_VARCHI` e pacchetto completo a ogni ripubblicazione; prova di `demo.commerciale` e `demo.approvatore` con la chiave e l'email dopo la ripubblicazione | Andrea Comin | ogni ripubblicazione; prova entro mer 25/11 | 1 h | M9 - T1 |
| Pulsante «Chiedi approvazione» che avvia il flusso dal contratto «in approvazione» | Andrea Asselle | gio 26/11 | 3 h | M4 - T6 |
| La formula `ScadenzaPrelazione` legge `leggiListino` (e non una costante) | Andrea Asselle | ven 27/11 | 1 h | M4 - T6 |
| Le domande al cliente sul 2027 (date dell'edizione, scadenza della prelazione, listino): le scrive Asselle, le aggiunge Firas allo stato del 27/11 | Andrea Asselle, Firas | mer 25/11 | 0,5 h | M4 - T6, M8 - T2 |
| Il 1/12 i contratti 2026 sono solo `C2026-9001` e `C2026-9002` (non zero) | Andrea Asselle | mar 1/12 | — | M8 - T6 |
| Utente del portale per l'espositore di `P1-A12` su Azure (M8 - T8, passo 2): con un indirizzo del team, mai quello dell'anagrafica | Alessio | ven 27/11 | 0,5 h | M8 - T8, M7 - T10 |
| Letture in quarantena `Q-TOR-06` dei biglietti venduti in giornata: Vincenzo porta le opzioni, decide il team | Vincenzo | mar 1/12 | 1 h | M7 - T5 |
| Il simulatore (M7 - T5, 30/11) e le ripubblicazioni cadono dopo il congelamento: si scrivono in «cosa si può ancora fare» | Firas | ven 27/11 | — | M8 - T3 |
| M3 - T11: Andrea Comin aspetta la risposta di Andrea Asselle per fare l'ultima esportazione; la casella resta vuota finché non c'è | Andrea Comin, Andrea Asselle | — | — | M3 - T11 |

**Scadenza della prelazione 2027.** La data la dà il cliente; fino ad allora vale il 31/03/2027 provvisorio, che il team conferma o cambia. Chi la legge (app, flusso di M5 - T3) la legge da `leggiListino`: cambia in un punto solo.

**Pulsante e connessioni.** Il flusso è di Babacar e le connessioni sono sue (`docs/lavoro-svolto/M4/controllo-flusso-approvazione-sconti.md`, «Non è collegato all'app»). Asselle, che amministra l'ambiente, lo collega con le proprie connessioni; se non può, lo dice al team, che decide.

## 3. Decisioni di Firas e cosa resta aperto

- **M5 - T4** (4 h) **resta a Babacar**: decisione di Firas del 23/11, la task è del team BAD. Il carico resta da guardare: Babacar ha 16 h fra il 24 e il 27/11 (M5 - T2 6 + T3 5 + T4 4 + M8 - T2 1), con M5 - T2 già in ritardo di tre giorni e senza ramo su `origin`. Se M5 - T2 slitta oltre il 25/11, Babacar lo dice al team.
- **La consegna del progetto è venerdì 11/12** (indicata da Firas il 23/11; è nelle date di `AGENTS.md` e di `README-STATO.md`). Prima M9 - T2 era l'11/12, lo stesso giorno, e M9 - T3 (14/12) e M9 - T4 (15/12) cadevano dopo. Le date di M9 sono anticipate (decisione di Firas, 23/11): **M9 - T2 dall'11/12 a martedì 8/12, M9 - T3 dal 14/12 a mercoledì 9/12, M9 - T4 dal 15/12 a giovedì 10/12**. Il trasloco comincia dopo la demo del 4/12 (lunedì 7/12), M9 - T3 e M9 - T4 stanno prima della consegna con un giorno di margine, e la sospensione del 15/12 e l'edizione del 18–20/12 restano dove sono. Cambiate in `README-STATO.md` e nelle tre task. Nessun'altra task ha una data dopo il 4/12 (l'ultima è M8 - T12, il 4/12), e nessuna dopo la consegna dell'11/12: il calendario è coerente.
- **M8 - T1** (`docs/lavoro-svolto/M8/stato-2026-11-20.md`): ha 357 parole (il comando di prova dice circa 150), non ha le quattro sezioni di `AGENTS.md`, dice «pubblicate le API … visite e anomalie» (l'API vera è del 18/11) e nomina V018 e Pagamenti, che sono del 21 e del 22/11. Il commit `76597cd` non dice cosa cambia per chi usa il prodotto. Non risulta se è stato spedito, quindi non è stato riscritto: se non è partito, lo stato del 27/11 (M8 - T2) lo sostituisce e M8 - T1 si chiude con il testo vero del 20/11. M5 - T2 diceva a Babacar «scrivilo e mandalo», M8 - T1 dice «lo invia Firas»: vale M8 - T1.
- **M9 - T1** (ramo `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12`, non unito): dice che l'opzione B costa «nessun nuovo costo», ma le licenze sono le stesse di A (7 × 17,30 € = 121,10 € al mese); non nomina l'amministratore della sandbox; non dice che Azure è l'abbonamento Student di Albert (100 $ di credito: a circa 11,83 € al mese di B1 durano 8,5 mesi circa, `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md` §4). Il prezzo di 17,30 € risulta sul sito Microsoft Irlanda; il 13,00 € di Power Automate Premium non risulta (solo 15 $); Microsoft ha annunciato +2 $ dal 1/1/2027. Sono osservazioni per Comin prima della decisione del team.

## 4. Il ramo si cancella dopo il merge

La regola 6 di `AGENTS.md` lo diceva già («poi cancella il ramo»), ma non basta: il 23/11 su `origin` c'erano due rami già uniti, `m3-t11-soluzione-arcade-in-git` (PR 202) e `m3-t11-export-aggiornato-canvas` (PR 204), e un ramo unito fa sembrare la task ancora presa («la successiva è la prima non spuntata che non ha già un ramo su `origin`»). Per questo, il 23/11:

- `AGENTS.md` (regola 6) e `docs/task/README-STATO.md` («Come si legge») dicono che cancellare il ramo, su GitHub e in locale, è l'ultimo passo della task, e danno il comando per controllare (`git fetch origin --prune`, poi `git branch -r --merged origin/main`).
- Ognuna delle 35 task aperte ha in «Fatto quando» un criterio con il nome del suo ramo: dopo il merge il ramo non c'è più su `origin`; se c'è ancora, la task non è finita.
- I due rami di M3 - T11 sono stati cancellati su `origin` dopo aver controllato che i loro commit (`6f897ef` e `b975fe1`) fossero in `origin/main`. `m4-t6-coda-anomalie` e `m6-t3-report-picco-e-costo-per-contatto` risultano «già in `main`» solo perché sono appena nati e vuoti: sono in corso e non si toccano.

## 5. «Chiedi al team», non «chiedi a Firas»

Il 23/11 Firas ha cambiato in tutte le istruzioni «chiedi a Firas» in «chiedi al team». Controllato e corretto: `AGENTS.md` (4 punti: la correzione dei file intoccabili, le regole 6 e 7 e «Quando fermarti e chiedere»), `docs/lavoro-svolto/M0/git-per-il-bad.md` (5) e le task aperte M3 - T11, M4 - T6, M5 - T1…T4, M6 - T4, M7 - T5, M8 - T5, M8 - T6 e M8 - T8 (34 frasi in 13 file, più 3 in questa decisione). Lasciato com'era, di proposito:

- **Chi fa o decide davvero una cosa:** Firas invia gli stati al cliente (M8 - T1, M8 - T2), ha approvato `pac`, e le migrazioni già approvate «con il sì di Firas» (`db/LEGGIMI.md`, le decisioni di novembre) sono storia.
- **Le istruzioni nelle task già fatte** (M3 - T3, T4, T6, T8, M4 - T1, T4, T5, M6 - T1, M7 - T4): sono lo storico e non si rilanciano.
- **L'etichetta `decide-firas`** delle issue su GitHub e il testo «la scelta è di Firas» che lo script scrive nelle issue delle task con una decisione: sono nello script, fuori dal repository (sezione 6).

## 6. Le task su GitHub

Lo script `_fuori-repository/aggiorna-su-github.mjs` (non è nel repository) allinea le issue e il progetto «Keystone-Arcade-Milano · Task» (#11) a `README-STATO.md`. Letto per intero: cambia solo titolo, testo, etichette gestite (M0–M9, BID, BAD, `decide-firas`, `proposta`), assegnatario e il campo data «Scadenza», e crea le issue che mancano. **Non tocca mai lo stato**: non apre né chiude issue (nessuna modifica con `state`, righe 129–137 e 168) e non scrive la colonna di stato del progetto (solo il campo «Scadenza», riga 156), quindi le task in corso e già fatte restano come sono.

Simulato il 23/11 contro `README-STATO.md` di `origin/main`, senza token: **3 task da aggiornare su 94**, #92 (M9 - T2), #93 (M9 - T3) e #94 (M9 - T4), solo testo e scadenza (11/12 → 8/12, 14/12 → 9/12, 15/12 → 10/12). Nessuna issue nuova, nessun titolo, nessuna etichetta, nessun assegnatario.

Il piano vero si legge da GitHub e serve il token (`$env:GITHUB_TOKEN` nella finestra del terminale, mai in un file né in chat): `node _fuori-repository/aggiorna-su-github.mjs` mostra il piano senza scrivere; solo se dice le stesse tre task, `--esegui`; poi il piano deve dire 0. Lo script non riapre le issue: M5 - T1 è tornata aperta in `README-STATO.md`, e se la sua issue su GitHub è chiusa si riapre a mano.

## 7. Cosa non è verificato

- **V018 su Azure.** `acconti-e-saldi.md` la dice applicata il 21/11 sera, con gli md5 dei commenti. Gli md5 ricalcolati dal file coincidono (`40564d4734b68c1197efb50e9249b6f2` e `a3df38f149f93cd07611d7fcfb2009da`): provano il testo, non Azure. Il controllo è assegnato ad Alessio.
- **Azure e Power Platform:** non si aprono da qui.
- **I KPI sui dati veri** (saturazione 66,1% e 70,8%, 168 contratti su 198 con un pagamento in ritardo, presenze per padiglione, costo per contatto): il database locale è vuoto, non sono stati ricalcolati.
- **Le fonti Microsoft** di M9 - T1: date e esenzione degli ambienti gestiti confermate solo da fonti secondarie, non dalla pagina di Microsoft Learn.
