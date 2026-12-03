# M9 - T7 · Prova «approva» e pulizia dei contratti di prova

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | giovedì 3/12 |
| **Ramo** | `m9-t7-prova-approva-e-pulizia-dei-contratti-di-prova` |
| **Dipende da** | M8 - T6 |
| **Sblocca** | M9 - T9, M9 - T11, M9 - T12, M9 - T4 |

## Obiettivo

Dopo le prove del 3/12, provare l'approvazione con chi approverà alla demo e togliere dal database di Azure i contratti creati per provare, così che il 4/12 ci siano solo quelli dimostrativi. Finché i contratti di prova ci sono, il report Power BI conta più stand venduti del dovuto, e l'aggiornamento del report (M9 - T11) e il confronto dei numeri (M9 - T12) non si possono fare. Alla fine scrivi tu ad Andrea Comin e a Babacar: da questa task parte il lavoro che viene dopo.

## Contesto

- **Correzione del 3/12 (a task fatta).** Nel database del 2027 non c'è nessun contratto: `C2027-0001` non esiste (`docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md`). Dove sotto compare, vale «nel 2027 nessun contratto». Alla demo approva Andrea Comin, non Firas (PR 277).
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). `docs/lavoro-svolto/M8/preparazione-prove-demo.md` è una **bozza**: dice che la prova di approvazione e la pulizia si scrivono dopo le prove del 3/12, ma nessuna task le chiedeva.
- Prima della demo il database deve avere solo `C2026-9001` e `C2026-9002` nel 2026 (`istruzioni-demo.md`, sezione 2, punto 2). Il 2/12 ci sono anche `C2026-9003`, `C2026-9004`, `C2026-9005` e `C2026-9006` (tabella di `preparazione-prove-demo.md`), più quelli che nascono nelle prove del 3/12.
- Il report, dopo «Aggiorna», conta i contratti firmati: con uno di prova firmato la pagina «Tre edizioni» dà 3 stand, 76 m² e 1,6% invece di 2, 28 e 0,6% (`riconciliazione-numeri.md`, §8, e P9 di `prova-prima.md`).
- **Il sì di Firas per cancellare c'è già: è questa task.** I contratti elencati qui si tolgono senza chiedere. Per tutto il resto di Azure vale la regola di sempre (niente senza il sì di Firas). `npm run demo -- --togli` non si lancia, fino al 4/12.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| La bozza da chiudere | `docs/lavoro-svolto/M8/preparazione-prove-demo.md` |
| Sequenza di pulizia | `docs/lavoro-svolto/M4/contratto.md` («Cosa resta aperto», punto 2) |
| Cosa deve restare | `docs/lavoro-svolto/M8/istruzioni-demo.md` (sezione 2) |

## Cosa produrre

- `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md`: cosa hai fatto, come l'hai provato (conteggi prima e dopo), cosa hai deciso e cosa resta aperto.
- La bozza `preparazione-prove-demo.md` chiusa: «Esito della pulizia» scritto e la parola «Bozza» tolta.

## Passi

1. Crea il ramo `m9-t7-prova-approva-e-pulizia-dei-contratti-di-prova` da `origin/main` e spingilo.
2. **Prova «approva»** (dopo le prove del 3/12): un preventivo con sconto del 15%, «Chiedi approvazione» una volta sola, e la risposta «approva» di chi approverà alla demo, cioè Firas: per la prova scrivi il suo indirizzo come direttore commerciale in Gestione e avvisalo quando parte la richiesta. Il contratto deve passare a «da firmare». Scrivi data ed esito.
3. Elenca i contratti da togliere (quelli della tabella, quelli nati il 3/12 e quello del punto 2) e conta le righe in `commerciale.pagamento`, `commerciale.riga_contratto` e `commerciale.contratto`.
4. Cancella in una transazione, nell'ordine di `contratto.md` (pagamenti, righe, contratti); fai `COMMIT` solo se i conteggi delle `DELETE` coincidono con quelli del passo 3, altrimenti `ROLLBACK` e scrivilo a Firas.
5. Controlla in sola lettura: nel 2026 restano `C2026-9001` e `C2026-9002`, nel 2027 nessun contratto; `npm run demo -- --stato` non segnala altro.
6. Il database è pulito: manda i due messaggi qui sotto (ad Andrea Comin e a Babacar) e scrivi a Firas che hai finito. Non serve che Firas giri i messaggi: li mandi tu.
7. Scrivi `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md` (con la data dei due messaggi) e chiudi la bozza di M8. Commit, push e pull request.

## I messaggi da mandare (passo 6)

**Ad Andrea Comin** (3/12, a pulizia fatta):

> Ciao Andrea, il database di Azure è pulito: nel 2026 restano solo `C2026-9001` e `C2026-9002`, nel 2027 nessun contratto. Tocca a te M9 - T11: aggiorna Power BI e salva il file sul confronto 2024–2025, prima del SAL di domani.

**A Babacar** (lo stesso giorno):

> Ciao Babacar, il database di Azure è pulito. Dopo il SAL del 4/12 tocca a te M9 - T9, entro lunedì 7/12: capire perché in due prove su tre il secondo messaggio di «Scadenze e solleciti» è arrivato circa quindici minuti dopo il primo (P7 di `prova-prima.md`). Lancia il flusso tre volte con `inProva` acceso, solo verso la casella del team, e scrivi l'ora di invio e quella di arrivo di ogni messaggio. Prima del SAL non toccare i flussi. Se per la causa devi cambiare il flusso, avvisa Andrea Comin: l'esportazione di M9 - T2 viene dopo. Il resto è nella task, in `docs/task/M9/`.

## Fatto quando

- La prova «approva» è scritta con data ed esito: il contratto è passato a «da firmare».
- I conteggi delle `DELETE` coincidono con quelli di prima (scritti nel documento).
- Nel 2026 restano solo `C2026-9001` e `C2026-9002`; nel 2027 nessun contratto.
- Andrea Comin e Babacar hanno ricevuto il loro messaggio (data scritta nel documento) e Firas sa che hai finito.
- Il file `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t7-prova-approva-e-pulizia-dei-contratti-di-prova` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** i passi 2 e 5.

## Cosa NON fare

- Non toccare `C2026-9001` e `C2026-9002`.
- Non lanciare `npm run demo -- --togli`.
- Non toccare app e flussi prima del SAL: la prova «approva» li usa, non li cambia.
- Non cancellare altri contratti oltre a quelli elencati e non mandare messaggi a indirizzi veri: solo alla casella del team.

## Dati

Lavora su dati di prova: nessun dato personale.

## Consegna

- **Ramo:** `m9-t7-prova-approva-e-pulizia-dei-contratti-di-prova`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Dopo le prove del 3/12 il database ha solo i contratti dimostrativi e l'approvazione è provata con chi approverà alla demo`
- **Pull request:** titolo `M9 - T7 Prova «approva» e pulizia dei contratti di prova`. Nel testo scrivi i conteggi prima e dopo e l'esito della prova.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T7** …` e aggiungi in fondo alla riga `· fatto il 3/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
