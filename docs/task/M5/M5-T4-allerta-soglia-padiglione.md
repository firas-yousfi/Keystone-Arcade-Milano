# M5 - T4 · Allerta soglia padiglione

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m5-t4-allerta-soglia-padiglione` |
| **Dipende da** | M2 - T5, M3 - T7, M7 - T4 |
| **Sblocca** | M8 - T7 |

## Obiettivo

Costruire il flusso che legge le presenze nei padiglioni e avvisa quando superano la soglia, senza consumare il limite di esecuzioni.

## Contesto

- Fase «durante»: lo staff non ha in tempo reale il numero di persone presenti in ogni padiglione (brief p. 5). Il flusso legge `GET /api/presenze?giorno=` (nel connector) e avvisa sopra soglia.
- Le presenze sono una stima con permanenza media (M2 - T5). La soglia è una percentuale della capienza: le capienze provvisorie sono quelle del mockup (P1 14.000, P2 4.200, P3 2.300), valori nostri; le capienze vere le comunicherà il cliente (C2, 5/11).
- Limite di 750 esecuzioni al mese per tutti i flussi: un controllo ogni 5 minuti per 10 ore sono 120 esecuzioni al giorno, 360 nei tre giorni dell'edizione. Per questo il flusso si attiva solo nei giorni dell'evento e nelle prove.
- Un avviso per ogni attraversamento della soglia, non uno ogni controllo.
- **Prova senza il simulatore (correzione del 1/11, `docs/decisioni/2026-11-01-correzioni-dopo-il-controllo-delle-task.md`).** Il simulatore (M7 - T5) è consegnato il 30/11, dopo questa task e dopo il congelamento del 27/11: qui non lo si usa. Si prova su giorni già caricati: `GET /api/presenze?giorno=2025-12-20` (M7 - T4) legge le letture del 2025, che sono nel database da M2 - T7. Il giorno da leggere è un parametro del flusso. La prova in tempo reale, con le letture che arrivano durante la giornata, è la prova «durante» con il simulatore (M8 - T7, 2/12).
- I flussi stanno nell'ambiente Developer comune (M3 - T3), nella soluzione ARCADE, e usano il custom connector (premium). Nell'ambiente Developer il limite è di 750 esecuzioni di flusso al mese (analisi §5.1): tutti i flussi insieme devono starci.
- Chi possiede i flussi dovrebbe essere un account di servizio del progetto, non una persona (decisioni §5): chiedi al team quale account usare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Risposta del cliente (C2): l'avviso al 90% va bene e **deve comparire sullo schermo dello staff** in fiera: lo costruisce il cruscotto (M7 - T6). Questo flusso resta come avviso in più, ai destinatari che il cliente non ha ancora indicato. Le capienze le comunicherà il cliente: fino ad allora sono valori provvisori (P1 14.000, P2 4.200, P3 2.300) che si cambiano senza toccare il flusso, come la soglia (0,90). Con la regola nuova delle presenze il picco di P1 a 4 ore nel 2025 è 13.406, il 95,8% di 14.000: con le capienze provvisorie del mockup l'avviso scatta anche senza abbassare la soglia.
- **Novità del 21/11 per Babacar (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** `leggiPresenze` vuole `X-Utente-Email` come parametro e può chiamarla solo un utente `amministratore` (con la chiave del connector) o `staff` (con il login web): per il flusso usa `demo.approvatore@esempio.test` (M8 - T11). L'operazione non c'è ancora sull'API vera (il 18/11 dava `403`): arriva con M7 - T4 (23/11) e con la pubblicazione dell'API vera (Andrea Comin, 25/11), e il flusso si prova da allora.

**Domande collegate** (testo intero, dall'analisi §11):

- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»

## Input

| Cosa | Dove |
|---|---|
| Decisione su presenze e capienze | `docs/decisioni/*presenze-permanenza-capienze.md` (M2 - T5) |
| Operazione | `GET /api/presenze?giorno=` (`docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5)) e l'implementazione di M7 - T4 |
| Giorni di prova | `GET /api/presenze?giorno=` sul 2025 (letture caricate in M2 - T7, operazione di M7 - T4). Il simulatore (M7 - T5) non c'è ancora: si usa in M8 - T7 |

## Cosa produrre

- Il flusso «Allerta soglia padiglione» nella soluzione ARCADE.
- `docs/lavoro-svolto/M5/allerta-soglia.md`: soglie, destinatari, intervallo di controllo, quando si attiva e si spegne, esecuzioni al giorno.

## Passi

1. Crea il ramo `m5-t4-allerta-soglia-padiglione` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale di Power Automate le azioni che usi (approvazioni, posta, ricorrenza) e scrivi quali sono standard e quali premium.
3. Costruisci il flusso a ricorrenza ogni 5 minuti: legge le presenze per padiglione e confronta con la soglia (soglia = percentuale della capienza, parametri del flusso).
4. Manda un solo avviso per padiglione a ogni attraversamento verso l'alto; riarma l'avviso quando la presenza scende sotto la soglia.
5. Il flusso è spento di default: si accende solo nei giorni dell'evento e per le prove.
6. Prova su `GET /api/presenze?giorno=2025-12-20` con una soglia bassa: l'avviso arriva quando le presenze stimate superano la soglia e, se il flusso gira più volte di seguito, non si ripete. Poi su un giorno sotto soglia l'avviso si riarma. Scrivi nel documento che la prova in tempo reale è in M8 - T7.
7. Scrivi `docs/lavoro-svolto/M5/allerta-soglia.md` con le esecuzioni al giorno. Commit, push e pull request.

## Fatto quando

- Su `GET /api/presenze?giorno=2025-12-20` con una soglia bassa arriva un avviso quando la presenza stimata di un padiglione supera la soglia, e uno solo anche se il flusso gira più volte; su un giorno sotto soglia l'avviso si riarma.
- Il flusso è spento di default e le esecuzioni al giorno sono scritte nel documento (120 con il controllo ogni 5 minuti per 10 ore).
- Soglie e destinatari sono parametri, non scritti nel flusso.
- Il documento dice quali capienze sono provvisorie e cosa dipende da C2.
- Il file `docs/lavoro-svolto/M5/allerta-soglia.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m5-t4-allerta-soglia-padiglione` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** accendi il flusso, imposta una soglia bassa e il giorno 20/12/2025, controlla che arrivi un avviso per padiglione e non uno a ogni controllo; cambia giorno con uno sotto soglia e controlla che l'avviso si riarmi; poi spegni il flusso.

## Cosa NON fare

- Non lasciare il flusso acceso fuori dai giorni dell'evento.
- Non scrivere nel flusso capienze o destinatari.
- Non presentare come vere le capienze del mockup.
- Non scrivere nel flusso capienze o soglia: sono parametri e le capienze vere le dà il cliente (5/11).

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m5-t4-allerta-soglia-padiglione`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Lo staff riceve un avviso quando un padiglione supera la soglia, senza ripetizioni`
- **Pull request:** titolo `M5 - T4 Allerta soglia padiglione`. Nel testo scrivi le esecuzioni al giorno, come hai provato sui giorni del 2025 e cosa dipende da C2.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M5 - T4** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
