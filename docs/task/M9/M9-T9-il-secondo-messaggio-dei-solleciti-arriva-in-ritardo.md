# M9 - T9 · Il secondo messaggio dei solleciti arriva in ritardo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | sabato 5/12 |
| **Ramo** | `m9-t9-il-secondo-messaggio-dei-solleciti-arriva-in-ritardo` |
| **Dipende da** | M5 - T2, M9 - T7 |
| **Sblocca** | M9 - T2, M9 - T19, M9 - T4 |

## Obiettivo

Capire perché in due prove su tre il secondo messaggio del flusso «Scadenze e solleciti» è arrivato circa quindici minuti dopo il primo, anche se il flusso finiva in 4 secondi, e scrivere cosa dire al cliente: una causa, oppure le misure fatte e il limite noto.

## Contesto

- **Nota del 3/12 (ordine di M9).** Il messaggio di Andrea Asselle (M9 - T7) è già arrivato il 3/12 (`docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md`): puoi cominciare dopo il SAL. Scrivi l'esito di P7 anche nella riga corrispondente di `docs/lavoro-svolto/M8/prova-prima.md`. Si fa prima di M9 - T2 e di M9 - T19.
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). È il problema **P7** di `docs/lavoro-svolto/M8/prova-prima.md`: «causa non nota», assegnato a Babacar, aperto e senza una task. Nella terza esecuzione i due messaggi sono arrivati insieme.
- **La task parte da un messaggio di Andrea Asselle**, che te lo scrive a fine M9 - T7 (database pulito): finché non ti arriva, non fare niente. Il suo testo dice le stesse cose di questa task.
- Il flusso è spento fuori dalle prove e si accende solo per provarlo (`docs/lavoro-svolto/M5/scadenze-e-solleciti.md`). Con l'interruttore `inProva` acceso i messaggi restano alla casella del team.
- **Non si toccano app e flussi prima del SAL del 4/12.** Le prove si fanno dopo. Se per la causa serve cambiare il flusso, avvisa Andrea Comin: l'esportazione di M9 - T2 viene dopo.
- Un'ipotesi da controllare per prima (non verificata): il ritardo non è del flusso ma dell'invio dall'account personale che ha creato il flusso, la stessa causa di P6 (messaggi in Spam).
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Il problema | `docs/lavoro-svolto/M8/prova-prima.md` (P6 e P7) |
| Il flusso e le sue prove | `docs/lavoro-svolto/M5/scadenze-e-solleciti.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/solleciti-in-ritardo.md`: tabella `Esecuzione | Ora di invio (cronologia del flusso) | Ora di arrivo (intestazioni del messaggio) | Ritardo`, e cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.

## Passi

1. Crea il ramo `m9-t9-il-secondo-messaggio-dei-solleciti-arriva-in-ritardo` da `origin/main` e spingilo.
2. Con `inProva` acceso, lancia il flusso tre volte a distanza di qualche minuto con le stesse due scadenze di prova, solo verso la casella del team.
3. Per ogni esecuzione scrivi l'ora in cui il flusso ha spedito ciascun messaggio (cronologia) e l'ora scritta nelle intestazioni del messaggio ricevuto («Date» e «Received»). Così si vede se il ritardo è prima o dopo l'invio.
4. Se il ritardo c'è sempre dopo l'invio e dipende dal mittente, è P6: scrivilo fra i limiti noti con le misure e dillo al team (l'account di servizio lo sceglie Factory Studios).
5. Se il ritardo è nel flusso, cerca nelle azioni (attese, ripetizioni, limiti di velocità) e correggi; avvisa Andrea Comin.
6. Pulizia: spegni il flusso, rimetti `inProva` com'era e togli le scadenze di prova.
7. Scrivi `docs/lavoro-svolto/M9/solleciti-in-ritardo.md`. Commit, push e pull request.

## Fatto quando

- Ci sono le misure di almeno tre esecuzioni (invio e arrivo di ogni messaggio).
- La causa è scritta, oppure è scritto che non è stata trovata e il ritardo è fra i limiti noti.
- Se hai cambiato il flusso, Andrea Comin è stato avvisato.
- Il flusso è spento e le scadenze di prova sono tolte.
- Il file `docs/lavoro-svolto/M9/solleciti-in-ritardo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t9-il-secondo-messaggio-dei-solleciti-arriva-in-ritardo` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** i passi 2 e 3, sul flusso.

## Cosa NON fare

- Non toccare i flussi prima del SAL del 4/12.
- Non mandare messaggi a indirizzi veri: solo alla casella del team, con `inProva` acceso.
- Non cambiare le date dei solleciti (7 giorni prima, il giorno dopo, altri 15 giorni).
- Non lasciare scadenze di prova nei dati e non lanciare `npm run demo -- --togli`.

## Dati

Non lavora sui dati del cliente: usa scadenze di prova da togliere.

## Consegna

- **Ramo:** `m9-t9-il-secondo-messaggio-dei-solleciti-arriva-in-ritardo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Si sa perché il secondo messaggio dei solleciti arriva con quindici minuti di ritardo`
- **Pull request:** titolo `M9 - T9 Il secondo messaggio dei solleciti arriva in ritardo`. Nel testo scrivi la tabella delle misure e la causa.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T9** …` e aggiungi in fondo alla riga `· fatto il 5/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
