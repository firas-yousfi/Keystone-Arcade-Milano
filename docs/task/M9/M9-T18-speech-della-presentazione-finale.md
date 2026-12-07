# M9 - T18 · Speech della presentazione finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t18-speech-della-presentazione-finale` |
| **Dipende da** | M9 - T16 |
| **Sblocca** | M9 - T20, M9 - T4 |

## Obiettivo

Scrivere lo speech della presentazione finale dell'11/12: cosa dice ogni relatore, parte per parte, con i tempi, fino al passaggio alla demo.

## Contesto

- **I relatori li sceglie Firas** (tre o quattro persone, da decidere dopo il SAL): la task parte quando Firas te li dice. Se non l'ha ancora fatto, scrivigli; non scegliere tu.
- I fatti dello speech sono quelli della scaletta (`scaletta-presentazione-finale.md`, M9 - T16), ma **l'ordine è quello delle slide** (decisione del 7/12 sera, `docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`): Keystone, il team, cosa ci ha chiesto il cliente, come l'abbiamo costruito, le scelte, la demo dal vivo, i problemi gravi risolti, il 2027, la chiusura. La presentazione (`Presentazione finale/presentazione-finale.pptx`, M9 - T17) le mostra così: **non la aspetti**; se è già unita, controlla che l'ordine coincida. Poi parla chi fa la demo (M9 - T19).
- Il modello è `docs/lavoro-svolto/M8/speech-sal.md`: una sezione per persona, con le sue parti, lo stacco «Passo la parola a…» e i tempi. Il Word per i relatori lo produce Firas in M9 - T20.
- La durata totale è quella confermata da Firas in M9 - T16. Ogni persona dice solo cose che sa spiegare: chi consegna sa spiegare ogni riga (`AGENTS.md`).
- Il passaporto e gli sconti progressivi sono proposte per il 2027, non funzioni. La pagina pubblica sull'affollamento e la Home dell'app sono funzioni solo se M9 - T25 è online (vedi M9 - T16).
- **Domanda probabile nuova:** «perché la pagina pubblica dice "nessun dato"?». Perché le letture vere arrivano dai tornelli e la fiera è il 18–20/12; con lo staff e il simulatore si vede come sarà. Scrivi la risposta nello speech.
- Le risposte alle domande probabili partono da `docs/lavoro-svolto/M8/copione-demo.md` (sezione 4) e si aggiornano con le correzioni di M9 (cambio di password e chiavi, ambiente dopo il 15/12, README).
- **Domanda probabile nuova:** «se all'uscita si legge il QR, perché stimate le presenze?». La risposta viene da `esito-sal2.md` (M9 - T14) e dalla scaletta (M9 - T16): le uscite non ci sono arrivate, quindi la presenza resta una stima; con le uscite sarebbe una misura. Se Firas decide di costruirle, la risposta cambia.
- Niente nomi o email di persone del cliente, password, dati dei minori. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- **Nota dell'8/12.** Parti dalla scaletta aggiornata di M9 - T16 (martedì entro le 10:00), con la durata confermata e i relatori scelti da Firas: se alle 10:00 di martedì mancano, scrivigli. Martedì non sai ancora se M9 - T25 sarà online il 9/12 entro le 11:00: scrivi le due versioni della parte sulla pagina pubblica («funzione online» e «pronta, non ancora online») e mercoledì, dopo M9 - T25, tieni quella vera. Martedì hai anche M9 - T27: falla prima, mentre aspetti la scaletta.

## Input

| Cosa | Dove |
|---|---|
| Parti, contenuti, durata | `docs/lavoro-svolto/M9/scaletta-presentazione-finale.md` (M9 - T16) |
| Ordine delle parti | la decisione del 7/12 (`docs/decisioni/2026-12-07-presentazione-finale-in-powerpoint.md`); la presentazione `Presentazione finale/presentazione-finale.pptx` (M9 - T17), se è già unita |
| Modello | `docs/lavoro-svolto/M8/speech-sal.md` |
| Domande probabili | `docs/lavoro-svolto/M8/copione-demo.md` (sezione 4) |
| Esito del SAL 2 | `docs/lavoro-svolto/M9/esito-sal2.md` (M9 - T14) |

## Cosa produrre

- `docs/lavoro-svolto/M9/speech-presentazione-finale.md`: la tabella dei tempi (ora, parte, relatore, durata), poi una sezione per persona con le sue parti e il passaggio alla demo, e in fondo le risposte alle domande probabili.

## Passi

1. Crea il ramo `m9-t18-speech-della-presentazione-finale` da `origin/main` e spingilo.
2. Chiedi a Firas chi parla e annotalo in cima al file.
3. Assegna le parti della scaletta ai relatori, in modo che parlino tutti più o meno lo stesso tempo e che ogni parte la dica chi la conosce.
4. Scrivi per ogni parte le parole da dire, corte, con il numero chiave e il documento da cui viene.
5. Scrivi gli stacchi e il passaggio alla demo. Scrivi le risposte alle domande probabili.
6. Leggi lo speech ad alta voce con il cronometro: i tempi scritti sono quelli misurati. Se supera la durata, accorcia.
7. Scrivi a Firas che lo speech è unito. Commit, push e pull request.

## Fatto quando

- Ogni parte della scaletta ha un relatore e le sue parole.
- La somma dei tempi sta nella durata confermata da Firas, e i tempi sono misurati con il cronometro.
- Ogni numero coincide con la prova da cui viene.
- Non ci sono dati personali, email, password, chiavi, promesse di funzioni non fatte.
- Il file `docs/lavoro-svolto/M9/speech-presentazione-finale.md` c'è.
- Dopo il merge in `main` il ramo `m9-t18-speech-della-presentazione-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '@' docs/lavoro-svolto/M9/speech-presentazione-finale.md   # 0
grep -c -i -E 'claude|password *[:=]' docs/lavoro-svolto/M9/speech-presentazione-finale.md   # 0
```

## Cosa NON fare

- Non scegliere i relatori da solo.
- Non scrivere parole che il relatore non saprebbe spiegare.
- Non cambiare i numeri delle prove.
- Non dire che passaporto e sconti progressivi ci sono. La pagina pubblica e l'affollamento nell'app si dicono funzioni solo se M9 - T25 è online, e si dice che fino al 18/12 senza accesso la pagina dice «nessun dato».

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t18-speech-della-presentazione-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi parla all'11/12 ha lo speech, con i tempi, per ogni parte della presentazione finale`
- **Pull request:** titolo `M9 - T18 Speech della presentazione finale`. Nel testo scrivi i relatori e il tempo misurato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T18** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
