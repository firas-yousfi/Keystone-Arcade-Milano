# M9 - T5 · Correzioni all'app e al flusso dopo il SAL

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | lunedì 7/12 |
| **Ramo** | `m9-t5-correzioni-all-app-e-al-flusso-dopo-il-sal` |
| **Dipende da** | M8 - T6 |
| **Sblocca** | M9 - T2, M9 - T6, M9 - T8, M9 - T19, M9 - T4 |

## Obiettivo

Dopo la demo del 4/12, correggere i punti rimasti aperti dalla prova «prima» e dall'allerta: l'app mostra chi ha approvato, «Chiedi approvazione» non manda due richieste, e il messaggio dell'allerta è scritto giusto.

## Contesto

- **Nota del 3/12 (ordine di M9).** Si fa subito dopo il SAL, prima di M9 - T8 (stessa persona) e di M9 - T2. Scrivi l'esito di P3, P5 e P8 anche nella riga corrispondente di `docs/lavoro-svolto/M8/prova-prima.md` (oggi dice «aperti») e allinea le righe «invito a Demo Due» e «direttore per la demo», superate: alla demo approva Andrea Comin (deciso il 3/12).
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`). Sono tre punti che non servono alla demo: **non si toccano app e flussi prima del 4/12**, perché una modifica a poche ore dalla demo è un rischio.
- **P5.** L'app non mostra chi ha approvato né il suo commento. L'API li dà (`approvato_da`, `commento_approvazione`). È l'ultimo punto del punto 4 di «Cosa resta aperto» di `docs/lavoro-svolto/M4/contratto.md`.
- **P8.** In Contratti il pulsante «Chiedi approvazione» resta acceso dopo l'invio: premendolo di nuovo parte una seconda richiesta per lo stesso contratto. Da confermare (`docs/lavoro-svolto/M8/prova-prima.md`).
- **P3.** L'app dice «Richiesta inviata» anche se il flusso poi fallisce, perché il flusso non risponde all'app. Lo risolvi tu, se riesci: l'app mostra l'errore. Se no, resta fra i limiti noti (`prova-prima.md`).
- **Allerta.** Il messaggio dice «soglia di affollamento del 80%» (flusso «Allerta soglia padiglione», M5 - T4). «del 80%» è sbagliato, mentre «del 90%» è giusto: per non dipendere dal numero riscrivi la frase con la soglia fra parentesi, «ha superato la soglia di affollamento (80%)».
- **L'ultima esportazione della soluzione (M9 - T2, Andrea Comin) si fa dopo questa task:** avvisa Andrea Comin quando hai finito e pubblicato.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Problemi trovati | `docs/lavoro-svolto/M8/prova-prima.md` (P3, P5, P8) |
| App | `docs/lavoro-svolto/M4/contratto.md` e `docs/lavoro-svolto/M4/chiedi-approvazione.md` |
| Allerta | `docs/lavoro-svolto/M5/allerta-soglia.md` |

## Cosa produrre

- L'app e il flusso corretti, pubblicati nell'ambiente.
- `docs/lavoro-svolto/M9/correzioni-app-e-flusso.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.

## Passi

1. Crea il ramo `m9-t5-correzioni-all-app-e-al-flusso-dopo-il-sal` da `origin/main` e spingilo.
2. P5: nel dettaglio di Contratti mostra approvatore e commento (letti dall'API, già nel connector).
3. P8: spegni il pulsante «Chiedi approvazione» dopo l'invio, finché lo stato del contratto non cambia, e controlla che una seconda pressione non crei una seconda richiesta.
4. P3: se riesci, fai in modo che l'app mostri l'errore quando il flusso fallisce.
5. Allerta: riscrivi la frase della soglia come nel contesto.
6. Prova: un preventivo di prova con sconto 15%, «Chiedi approvazione», approvazione con commento (l'app li mostra), una seconda pressione del pulsante (non parte una seconda richiesta); l'allerta con il giorno e la soglia di prova (`docs/lavoro-svolto/M5/allerta-soglia.md`): il messaggio arriva alla casella del team con la frase giusta.
7. Pulizia: togli il contratto di prova (sequenza di `docs/lavoro-svolto/M4/contratto.md`), rimetti vuote le variabili dell'allerta, spegni il flusso e rimetti le tre righe di stato a «non avvisato».
8. Avvisa Andrea Comin che può esportare la soluzione.
9. Scrivi `docs/lavoro-svolto/M9/correzioni-app-e-flusso.md`. Commit, push e pull request.

## Fatto quando

- In Contratti si vedono approvatore e commento di un contratto approvato (provato con un preventivo di prova).
- Premere due volte «Chiedi approvazione» non crea due richieste.
- Il messaggio dell'allerta non dice «del 80%».
- P3: l'app mostra l'errore quando il flusso fallisce, oppure è scritto fra i limiti noti.
- I contratti di prova sono tolti, il flusso è spento e Andrea Comin è stato avvisato.
- Il file `docs/lavoro-svolto/M9/correzioni-app-e-flusso.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t5-correzioni-all-app-e-al-flusso-dopo-il-sal` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** i passi 6 e 7, nell'app e nel flusso.

## Cosa NON fare

- Non toccare app e flussi prima del SAL del 4/12.
- Non cambiare le regole dell'approvazione (oltre il 10% fino al 20%).
- Non mandare messaggi a indirizzi veri: solo alla casella del team.
- Non lasciare contratti di prova nei dati e non lanciare `npm run demo -- --togli`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t5-correzioni-all-app-e-al-flusso-dopo-il-sal`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'app mostra chi ha approvato e non manda due richieste, e l'avviso di soglia è scritto giusto`
- **Pull request:** titolo `M9 - T5 Correzioni all'app e al flusso dopo il SAL`. Nel testo scrivi cosa hai corretto e come l'hai provato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T5** …` e aggiungi in fondo alla riga `· fatto il 7/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
