# M9 - T3 · Prova dopo il trasloco

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | mercoledì 9/12 |
| **Ramo** | `m9-t3-prova-dopo-il-trasloco` |
| **Dipende da** | M8 - T6, M9 - T2 |
| **Sblocca** | nessuna |

> **Scartata il 2/12/2026 (Firas Yousfi): non si fa.** Non c'è nessun trasloco: consegniamo il sistema funzionante l'11/12 e dopo decide Factory Studios. Andrea Comin: nessun ramo e nessun lavoro; la casella resta vuota, il codice non si riusa e le ore non contano nel carico. I valori di controllo e il controllo finale dei numeri passano a M9 - T2 (passo 5). Quello che segue resta solo come storia.

## Obiettivo

Provare che app, flussi, connector, report e pagine web funzionano nel nuovo ambiente, con gli stessi numeri di prima.

## Contesto

- Il trasloco (M9 - T2) cambia ambiente, indirizzi e connessioni: una funzione che funzionava può non funzionare più. Si ripetono le prove principali.
- Valori di controllo: preventivo di `P1-A07` con arredo base, allaccio 6 kW e sconto 10%: imponibile 30.704,40 €; visitatori unici 41.434 e 49.441; presenze 45.670 e 54.619; presenze a 13:30 del 20/12/2025 circa 19.200 (simulatore); `P1-A12` 1.005 visite; costo per contatto 2025 396,28 €.
- Si prova prima della consegna dell'11/12, quindi prima del 15/12: dopo la sospensione l'ambiente vecchio non c'è più. **Novità del 23/11:** la task passa dal 14/12 a mercoledì 9/12, perché la consegna del progetto è venerdì 11/12 (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).
- **Novità del 23/11 sera (Firas).** Dopo il 15/12 sarà Factory Studios a valutare come usare il sistema. Le prove di questa task si fanno sull'installazione di M9 - T2 (l'ambiente pulito, installato seguendo solo le istruzioni), con gli stessi numeri di prima: è la prova che Factory Studios può rifare da sé. Titolo, ore e data non cambiano.
- **Novità del 26/11 per Andrea Comin (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Fra le prove c'è la pagina Gestione: accesso dell'amministratore, scarico del listino, un utente di prova aggiunto e disattivato. In Power BI il costo per contatto 2025 è **396,28 €**.
- **Novità del 28/11 per Andrea Comin (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`): cosa serve nell'ambiente nuovo prima di provare** (le ore e la data della task non cambiano). (1) Gli utenti e i dati di prova (script dei dati demo): le chiamate dei flussi passano utenti `demo.*`. (2) Gli indirizzi del team nella pagina Gestione: senza, solleciti e rinnovo si fermano. (3) L'utente del portale dell'espositore di `P1-A12`, che serve per le 1.005 visite: **lo script dei dati demo non lo crea** (come è stato fatto il 27/11 è in `docs/lavoro-svolto/M8/dati-di-prova.md`). (4) La visita dalla pagina di scansione conta solo se quel biglietto ha un passaggio accettato **di oggi**: mandalo prima (passo 5 di M8 - T7). (5) L'allerta: guarda l'esito di M8 - T7; se il flusso non legge il simulatore, provala con il giorno e la soglia di prova (`docs/lavoro-svolto/M5/allerta-soglia.md`).

## Input

| Cosa | Dove |
|---|---|
| Traslocato | `docs/lavoro-svolto/M9/trasloco.md` (M9 - T2) |
| Prove da ripetere | `docs/lavoro-svolto/M8/prova-prima.md`, `prova-durante.md`, `prova-dopo.md`, `riconciliazione-numeri.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/prova-dopo-il-trasloco.md`: tabella `Funzione | Atteso | Ottenuto | Esito` per app, flussi, connector, report, cruscotto, portale e pagina di scansione.

## Passi

1. Crea il ramo `m9-t3-prova-dopo-il-trasloco` da `origin/main` e spingilo.
2. App: crea il preventivo di controllo e firmalo (con un contratto di prova da togliere dopo).
3. Flussi: approvazione di uno sconto del 15% e sollecito (verso indirizzi del team); allerta con il simulatore.
4. Connector: le dodici operazioni provate.
5. Power BI: aggiorna e controlla i valori di controllo.
6. Cruscotto, portale e pagina di scansione: controlla `P1-A12` (1.005) e la registrazione di una visita.
7. Scrivi `docs/lavoro-svolto/M9/prova-dopo-il-trasloco.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Scrivi atteso e ottenuto per ogni funzione; per ogni problema una nota con chi lo risolve. Commit, push e pull request.

## Fatto quando

- Il preventivo di controllo dà imponibile 30.704,40 € nel nuovo ambiente.
- Approvazione, sollecito e allerta funzionano.
- Le dodici operazioni del connector rispondono.
- Power BI, cruscotto e portale mostrano gli stessi numeri di prima.
- Ogni problema ha una nota con chi lo risolve.
- Il file `docs/lavoro-svolto/M9/prova-dopo-il-trasloco.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t3-prova-dopo-il-trasloco` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** ripeti le funzioni principali nel nuovo ambiente e compila la tabella.

## Cosa NON fare

- Non aspettare la consegna dell'11/12 per provare.
- Non lasciare contratti di prova nei dati.
- Non correggere il codice dentro questa task: segnala il problema.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t3-prova-dopo-il-trasloco`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Dopo il trasloco app, flussi, connector, report e pagine web funzionano con gli stessi numeri`
- **Pull request:** titolo `M9 - T3 Prova dopo il trasloco`. Nel testo scrivi le funzioni provate e i problemi trovati con chi li risolve.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T3** …` e aggiungi in fondo alla riga `· fatto il 9/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
