# M9 - T13 · README allineato alle scelte del 2/12 e letto da una persona esterna

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t13-readme-allineato-alle-scelte-del-2-12-e-letto-da-una-persona-esterna` |
| **Dipende da** | M9 - T2 (solo `trasloco.md`, già unito il 7/12), M9 - T10 (scartata il 7/12), M9 - T14 (fatta il 7/12) |
| **Sblocca** | M9 - T4 |

## Obiettivo

Fare in modo che il README dica quello che vale dopo le scelte del 2/12 e rimandi alle istruzioni di consegna, e farlo leggere a una persona che non conosce il progetto. È la parte di M8 - T9 che non è stata fatta.

## Contesto

- **Nota dell'8/12.** Il README di `main` è già a posto sull'ambiente: non parla più della sandbox ITS (`grep -c -i 'sandbox ITS' README.md` dà 0), dice che il sistema si consegna l'11/12 e poi decide Factory Studios, che dal 15/12 app e flussi dell'ambiente Developer non sono raggiungibili e che API e database restano su Azure; `trasloco.md` è unito (PR #329) e il README lo richiama una volta. I passi 2 e 3 sono quindi già fatti. **Restano:** (a) scrivere che date e listino 2027 sono provvisori (`esito-sal2.md`); (b) la riga sulle uscite fra i limiti noti; (c) la lettura di una persona che non conosce il progetto e `readme-aggiornato.md`. La task resta a martedì 8/12 e non aspetta la fine di M9 - T2 (mercoledì sera): se M9 - T2 cambia `trasloco.md` dopo, controlla solo che il README non dica cose superate.
- **Nota del 3/12 (ordine di M9).** Si fa dopo M9 - T10 e M9 - T14: il README dice se date e listino 2027 sono confermati o provvisori, come risulta da `esito-sal2.md` e `risposte-del-cliente-del-4-12.md` (oggi non lo dice). Se M9 - T10 non serve, vale `esito-sal2.md`.
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). Il README unito il 2/12 (PR 269) è stato controllato contro il codice (comandi, percorsi, versioni, variabili), ma:
  - nel paragrafo «Pubblicazione e continuità dell'ambiente» dice che la sandbox ITS «sarà utilizzata anche come ambiente pulito per installare e provare il pacchetto», e fra i limiti noti che la sua disponibilità «deve essere confermata». Il 2/12 Firas ha deciso il contrario (nota del 2/12 in M9 - T2): non si cerca la sandbox e non si installa niente in un altro ambiente; consegniamo il sistema funzionante l'11/12 e dopo decide Factory Studios; dal 15/12 app e flussi dell'ambiente Developer non sono raggiungibili;
  - non rimanda a `docs/lavoro-svolto/M9/trasloco.md` (M9 - T2), come chiedeva M8 - T9;
  - nessuna persona che non conosce il progetto lo ha letto (passo 7 di M8 - T9).
- Si fa dopo M9 - T2, perché `trasloco.md` deve esistere per essere richiamato.
- **Uscite (SAL 2).** Il 4/12 il cliente ha detto che il QR è letto all'entrata e all'uscita (`esito-sal2.md`, M9 - T14). Il README dice già che le quattro ore sono una stima dichiarata. Se Firas non ha deciso di costruire le uscite, aggiungi ai limiti noti una riga: il cliente ha detto che le uscite si leggono, i dati non ci sono arrivati, e con le uscite la presenza sarebbe una misura (ingressi meno uscite: `docs/decisioni/2026-11-08-presenze-permanenza-capienze.md`, opzione B). Non scrivere che il sistema le usa.
- Nel README non ci sono password, chiavi, indirizzi interni, nomi di persone esterne al team né nomi di strumenti di assistenza.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Il README | `README.md` (sezioni «Pubblicazione e continuità dell'ambiente» e «Limiti noti») |
| Cosa vale ora | la nota del 2/12 in `docs/task/M9/M9-T2-soluzione-e-api-portate-nell-ambiente-scelto.md` e `docs/decisioni/2026-12-02-raccolta-m8.md` (sezione 6) |
| Istruzioni di consegna | `docs/lavoro-svolto/M9/trasloco.md` (M9 - T2) |

## Cosa produrre

- `README.md` corretto.
- `docs/lavoro-svolto/M9/readme-aggiornato.md`: cosa hai cambiato, chi l'ha letto e dove si è bloccato, cosa hai deciso e cosa resta aperto.

## Passi

1. Crea il ramo `m9-t13-readme-allineato-alle-scelte-del-2-12-e-letto-da-una-persona-esterna` da `origin/main` e spingilo.
2. Riscrivi il paragrafo sull'ambiente: sistema consegnato funzionante l'11/12; dopo decide Factory Studios; dal 15/12 app e flussi dell'ambiente Developer non sono raggiungibili; API e database su Azure, con chi li paga e li gestisce da decidere. Togli la sandbox ITS come ambiente pulito e la riga fra i limiti noti.
3. Aggiungi il rimando a `docs/lavoro-svolto/M9/trasloco.md` (se M9 - T2 l'ha già messo, controlla che ci sia una volta sola).
4. Chiedi a una persona che non conosce il progetto di leggere il README per dieci minuti, senza il tuo aiuto: deve dire cosa fa il sistema e come si avvia. Scrivi dove si blocca e correggi.
5. Controlla che non ci siano password, chiavi, indirizzi interni o nomi di strumenti di assistenza: `grep -n -i -E 'claude|password *[:=]' README.md`.
6. Scrivi `docs/lavoro-svolto/M9/readme-aggiornato.md` con il nome di chi ha letto e la data (o solo il ruolo, se preferisce non comparire). Commit, push e pull request.

## Fatto quando

- Il README non dice più che la sandbox ITS sarà l'ambiente pulito e dice cosa vale dopo l'11/12.
- Il README rimanda a `docs/lavoro-svolto/M9/trasloco.md`.
- Una persona che non conosce il progetto l'ha letto e ha capito cosa fa e come si avvia (data scritta nella pull request); i punti dove si è bloccata sono corretti.
- Nel README non ci sono password, chiavi, indirizzi interni o nomi di strumenti di assistenza.
- Il file `docs/lavoro-svolto/M9/readme-aggiornato.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t13-readme-allineato-alle-scelte-del-2-12-e-letto-da-una-persona-esterna` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -i 'sandbox ITS' README.md   # 0 nel paragrafo dell'ambiente
grep -c 'trasloco.md' README.md   # almeno 1
```

## Cosa NON fare

- Non cambiare le scelte del README che non c'entrano con il 2/12 (architettura, licenze, comandi di avvio).
- Non scrivere cifre di licenze non verificate.
- Non nascondere i limiti noti.
- Non scrivere nomi o email di persone esterne al team.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t13-readme-allineato-alle-scelte-del-2-12-e-letto-da-una-persona-esterna`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il README dice cosa succede dopo l'11/12 e rimanda alle istruzioni di consegna, ed è stato letto da chi non conosce il progetto`
- **Pull request:** titolo `M9 - T13 README allineato alle scelte del 2/12`. Nel testo scrivi chi l'ha letto, dove si è bloccato e cosa hai cambiato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T13** …` e aggiungi in fondo alla riga `· fatto il 7/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
