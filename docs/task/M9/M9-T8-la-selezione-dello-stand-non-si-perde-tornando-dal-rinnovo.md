# M9 - T8 · La selezione dello stand non si perde tornando dal rinnovo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | lunedì 7/12 |
| **Ramo** | `m9-t8-la-selezione-dello-stand-non-si-perde-tornando-dal-rinnovo` |
| **Dipende da** | M4 - T5, M9 - T5 |
| **Sblocca** | M9 - T2, M9 - T6, M9 - T19, M9 - T4 |

## Obiettivo

Riprodurre il difetto osservato durante M8 - T4: tornando dalla schermata di rinnovo, la selezione dello stand risulta vuota. Se c'è, correggerlo; se non si riproduce o non si corregge in poco tempo, scriverlo fra i limiti noti con i passi per vederlo.

## Contesto

- **Nota del 3/12 (ordine di M9).** Si fa dopo M9 - T5 (stessa persona) e prima di M9 - T2. Quando hai finito aggiorna anche le righe di `docs/lavoro-svolto/M8/riconciliazione-numeri.md` (§8 e §9.3) che descrivono il difetto.
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). Il difetto è scritto solo in `docs/lavoro-svolto/M8/riconciliazione-numeri.md` (§8 e §9.3) come «difficoltà di navigazione… da approfondire», senza i passi per rifarlo, e nessuna task lo prende: M9 - T5 copre P3, P5 e P8.
- La schermata è `RinnoviScreen` (`power-platform/ARCADE/CanvasApps-sorgenti/Src/RinnoviScreen.pa.yaml`, M4 - T5).
- **Non si toccano app e flussi prima del SAL del 4/12.** Falla dopo M9 - T5 e pubblica una volta sola: l'esportazione di M9 - T2 (Andrea Comin) viene dopo tutte e due.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Dove è scritto il difetto | `docs/lavoro-svolto/M8/riconciliazione-numeri.md` (§8 e §9.3) |
| La schermata | `docs/lavoro-svolto/M4/prelazione-e-rinnovo.md` e `RinnoviScreen.pa.yaml` |

## Cosa produrre

- L'app corretta e pubblicata, oppure il limite noto scritto.
- `docs/lavoro-svolto/M9/selezione-stand-rinnovo.md`: i passi per rifare il difetto, cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.

## Passi

1. Crea il ramo `m9-t8-la-selezione-dello-stand-non-si-perde-tornando-dal-rinnovo` da `origin/main` e spingilo.
2. Riproduci: con il ruolo Commerciale scegli uno stand dalla planimetria, apri «Rinnovo», torna indietro. Scrivi i passi esatti e cosa vedi.
3. Se la selezione torna vuota, cerca dove si perde (la variabile della selezione azzerata all'apertura o alla chiusura di `RinnoviScreen`) e correggi.
4. Se non si riproduce, scrivilo con i passi provati; se non si corregge, scrivilo fra i limiti noti.
5. Prova che la correzione non rompe il rinnovo di `ESP9001`: se crei un preventivo di prova, toglilo con la sequenza di `docs/lavoro-svolto/M4/contratto.md`.
6. Quando hai finito questa task e M9 - T5, avvisa Andrea Comin che può esportare la soluzione.
7. Scrivi `docs/lavoro-svolto/M9/selezione-stand-rinnovo.md`. Commit, push e pull request.

## Fatto quando

- Il difetto è riprodotto con i passi scritti, oppure è scritto che non si riproduce e con quali passi si è provato.
- Se c'è, dopo la correzione la selezione dello stand resta dopo il ritorno dal rinnovo (provato).
- Se non si corregge, è fra i limiti noti.
- Andrea Comin è stato avvisato.
- Il file `docs/lavoro-svolto/M9/selezione-stand-rinnovo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t8-la-selezione-dello-stand-non-si-perde-tornando-dal-rinnovo` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** i passi 2 e 5, nell'app.

## Cosa NON fare

- Non toccare l'app prima del SAL del 4/12.
- Non cambiare le regole del rinnovo né la prelazione.
- Non lasciare contratti di prova nei dati e non lanciare `npm run demo -- --togli`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t8-la-selezione-dello-stand-non-si-perde-tornando-dal-rinnovo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Tornando dal rinnovo l'app tiene lo stand scelto`
- **Pull request:** titolo `M9 - T8 La selezione dello stand non si perde tornando dal rinnovo`. Nel testo scrivi i passi per vedere il difetto e come hai provato la correzione.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T8** …` e aggiungi in fondo alla riga `· fatto il 7/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
