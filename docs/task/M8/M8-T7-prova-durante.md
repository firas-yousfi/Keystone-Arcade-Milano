# M8 - T7 · Prova «durante»

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | mercoledì 2/12 |
| **Ramo** | `m8-t7-prova-durante` |
| **Dipende da** | M5 - T4, M7 - T5, M7 - T6, M7 - T9, M7 - T10, M8 - T11 |
| **Sblocca** | M8 - T9, M8 - T10 |

## Obiettivo

Provare la fase «durante»: simulatore, cruscotto, allerta di soglia, visite agli stand e portale.

## Contesto

- Fase «durante»: affluenza nei padiglioni e visite agli stand in tempo reale (commessa p. 2). La demo del 4/12 precede l'edizione (18–20/12): si usa il simulatore sui dati del 2025.
- Un'ora di giornata a 5× dura circa 12 minuti: scegli un intervallo che parta da 09:30, perché la stima a 4 ore conta chi è entrato nelle quattro ore prima (per esempio 09:30–14:00 del 20/12/2025, circa 54 minuti).
- L'allerta (flusso M5 - T4) si accende solo per la prova e si spegne dopo, per non consumare esecuzioni (limite 750 al mese).
- Valori di controllo: presenze stimate a 13:30 del 20/12/2025 (4 ore) circa 19.200; picco di persone entrate in un'ora 7.544 alle 10; stand `P1-A12` 1.005 visite.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Valori ricalcolati con la regola nuova delle presenze: a 13:30 con 4 ore circa 19.200 (P1 13.406, P2 3.893, P3 1.944) e picco di persone entrate in un'ora 7.544. Con la capienza provvisoria di P1 (14.000, quella del mockup, allineata al mockup il 6/11) il picco è il 95,8%: l'avviso al 90% sullo schermo dello staff scatta in prova.
- **Novità del 21/11 per Vincenzo.** Questa prova usa cose che sull'API vera ci sono solo dopo la ripubblicazione (Andrea Comin): le presenze e gli ingressi dopo M7 - T4 (25/11), le pagine di cruscotto e scansione il 27/11. Il simulatore (M7 - T5, 30/11) lascia due giorni di margine: se slitta, la prova si fa con le letture del 20/12/2025 mandate da uno script.
- **Novità del 26/11 per Vincenzo (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Le capienze (14.000, 4.200, 2.300) sono **ufficiali**: il cruscotto non scrive più «provvisoria». L'avviso del 90% richiesto dal cliente è quello sullo schermo dello staff: il flusso dell'allerta (M5 - T4) è ancora in corso e può essere solo nell'ambiente, non ancora in Git: se il giorno della prova non c'è, la prova dell'avviso si fa sul cruscotto e si scrive, senza chiedere lavoro in più. Aggiungi due passi: una lettura accettata con un codice inventato (dalla chiave dei varchi) fa salire le presenze; dopo il file della biglietteria, su un database locale, quel codice compare nella coda delle anomalie con `Q-ING-01` e resta contato. Sull'API pubblicata la regola nuova c'è solo dopo la nuova pubblicazione (in cima a M8 - T4).
- **Correzione del 26/11 sera per Vincenzo (controllo delle task, `docs/decisioni/2026-11-26-controllo-delle-task.md`).** I passi 5, 6 e 8 sono riscritti: com'erano non potevano riuscire (provato in locale). (1) La pagina è quella del personale: si inquadra il QR del **biglietto**, non dello stand. (2) La visita conta solo se quel biglietto ha un passaggio accettato **di oggi**: lo mandi tu prima, con la chiave dei varchi (si passa in privato), a `POST /api/ingressi`, uno per biglietto: `{"eventi":[{"id_evento":"S-PROVA-1","codice_biglietto":"T25000001","varco":"P1-Nord","istante":"<adesso, con il fuso>","esito":"OK","origine":"simulatore"}]}`. Vale con l'API ripubblicata dopo `V020`. Un codice inventato risponde «registrata» ma non conta. (3) Una visita di oggi finisce nell'edizione 2026 e il portale di `P1-A12`, che non ha un contratto 2026, resta sul 2025: la visita nuova si guarda sullo stand di prova `P1-Z91`, con `demo.espositore1@esempio.test` (M8 - T11).
- **Novità del 28/11 per Vincenzo (raccolta di M5, `docs/decisioni/2026-11-28-raccolta-m5.md`): l'allerta e il simulatore.** Il flusso adesso c'è ed è descritto in `docs/lavoro-svolto/M5/allerta-soglia.md` (non è ancora in Git). **Prima di accenderlo chiedi ad Andrea Asselle se legge i dati del simulatore:** il documento non dice che passi `origine`, e senza il flusso legge solo le letture vere. In quel caso un avviso che arriva **non prova niente** sul simulatore (con il giorno di prova al 20/12/2025 partirebbe dai dati veri del 2025): l'avviso della simulazione si guarda sul cruscotto, e nella tabella scrivi che il flusso non è provato in tempo reale. Se invece Andrea Asselle aggiunge l'origine di prova, accendi il flusso con `simulatore` e controlla anche che l'avviso **non** arrivi prima che le presenze simulate superino la soglia.
- **Novità del 28/11 notte per Vincenzo (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`).** (1) Il flusso dell'allerta non è tuo: se non riesci ad accenderlo, chiedi ad Andrea Asselle di farlo con te, e poi spegnetelo. (2) Il passo 6 ha bisogno di `C2026-9001` e dell'utente `demo.espositore1`: non lanciare `npm run demo -- --togli`, che li toglie. Alla fine cancella solo gli eventi del simulatore e le due visite fatte col telefono.
- **Novità del 29/11 per Vincenzo (raccolta di M7, `docs/decisioni/2026-11-29-raccolta-m7.md`): il simulatore su Azure e i telefoni** (le ore e la data della task non cambiano). Finora il simulatore è stato provato solo in locale.
  1. **Prima di lanciarlo**, fai in sola lettura la domanda di `docs/lavoro-svolto/M7/simulatore.md`, «Quali portali vedrebbero le visite simulate»: gli espositori che escono le vedono finché non azzeri.
  2. **Cosa serve:** `--non-locale`, l'indirizzo dell'API in `ARCADE_API_URL`, la chiave dei varchi di Azure e, per leggere il pulito e per azzerare, l'amministratore del database di Azure (`DB_HOST`, `DB_NOME`, `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE`, `DB_SSL=true`), tutto solo dall'ambiente; il tuo indirizzo IP va nel firewall del database, anche quello della sede se il 4/12 il simulatore parte da lì. Chiavi e password si chiedono in privato.
  3. **Allerta:** la domanda della nota del 28/11 («chiedi ad Andrea Asselle se legge i dati del simulatore») è chiusa: dal 29/11 il flusso ha la variabile `origineDiProva`. Per la prova: `origineDiProva` = `simulatore`, `giornoDiProva` = `2025-12-20` e, per la soglia bassa, `sogliaDiProva` (per esempio `0,8`); alla fine di nuovo vuote e `0` (`docs/lavoro-svolto/M5/allerta-soglia.md`). Il flusso non è tuo: le variabili si cambiano con Andrea Asselle.
  4. **I due telefoni del passo 5:** uno sia un Android con Chrome, se nel team ce n'è uno. La pagina di scansione lì non è mai stata provata (`docs/lavoro-svolto/M7/pagina-di-scansione.md`). Nella tabella scrivi telefono, browser ed esito.
  5. **Nelle prove della demo (M8 - T10) e il 4/12 il simulatore lo lanci e lo azzeri tu** (Firas il 29/11): serve il database di Azure, che avrai già preparato per questa prova. Le prove sono il 2/12 pomeriggio e il 3/12 mattina; fallo partire quando lo dice il copione (da 09:30 a 14:00 a 5× sono circa 54 minuti) e azzera quando la prova è finita. Il 4/12 controlla prima che l'IP della rete della sede sia nel firewall del database.

## Input

| Cosa | Dove |
|---|---|
| Criteri della fase | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6), scenario «durante» |
| Strumenti | `docs/lavoro-svolto/M7/simulatore.md`, `docs/lavoro-svolto/M7/cruscotto-staff.md`, `docs/lavoro-svolto/M5/allerta-soglia.md`, `docs/lavoro-svolto/M7/pagina-di-scansione.md`, `docs/lavoro-svolto/M7/portale-espositori.md` |

## Cosa produrre

- `docs/lavoro-svolto/M8/prova-durante.md`: tabella `Passo | Atteso | Ottenuto | Esito`, con l'intervallo simulato, il tempo impiegato e i problemi.

## Passi

1. Crea il ramo `m8-t7-prova-durante` da `origin/main` e spingilo.
2. Accendi il flusso dell'allerta con una soglia bassa (provvisoria) e il simulatore sul 20/12/2025, da 09:30 a 14:00 a 5×, con `origine = simulatore`.
3. Guarda il cruscotto, impostato sui dati simulati: le presenze crescono, il picco si ferma intorno alle 13:30, le percentuali cambiano colore alle soglie.
4. Controlla che arrivi un avviso per padiglione e non uno a ogni controllo.
5. Manda un passaggio accettato di oggi per due biglietti di prova (per esempio `T25000001` e `T25000002`), poi da due telefoni apri `scansione.html?stand=P1-Z91`: con uno inquadra il QR del primo biglietto, con l'altro digita il codice del secondo. La visita è registrata con l'ora del server.
6. Entra come `demo.espositore1@esempio.test`: il portale (edizione 2026) mostra le due visite in più.
7. Scrivi `docs/lavoro-svolto/M8/prova-durante.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Spegni il flusso e cancella gli eventi del simulatore. Togli anche le due visite fatte col telefono, che sono `reale`, dal pulito e dal grezzo (`docs/lavoro-svolto/M7/pagina-di-scansione.md`, «Cosa resta aperto» 4). Commit, push e pull request.

## Fatto quando

- Con il simulatore, le presenze stimate a 13:30 sono circa 19.200.
- L'allerta arriva una volta per padiglione.
- Le visite registrate da telefono su `P1-Z91` compaiono nel portale di `demo.espositore1@esempio.test` con l'ora del server.
- Il flusso è spento, gli eventi del simulatore sono cancellati e le visite fatte col telefono sono tolte a fine prova.
- Il file `docs/lavoro-svolto/M8/prova-durante.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t7-prova-durante` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** esegui i passi con il simulatore acceso e compila la tabella.

## Cosa NON fare

- Non lasciare acceso il flusso dell'allerta.
- Non lasciare eventi del simulatore nei dati della demo.
- Non correggere il codice dentro questa task: segnala il problema.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t7-prova-durante`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La fase «durante» è provata con il simulatore: presenze, allerta, visite e portale`
- **Pull request:** titolo `M8 - T7 Prova «durante»`. Nel testo scrivi i passi provati, il tempo impiegato e i problemi trovati.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T7** …` e aggiungi in fondo alla riga `· fatto il 2/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
