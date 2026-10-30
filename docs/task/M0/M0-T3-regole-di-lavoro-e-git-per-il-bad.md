# M0 - T3 · Regole di lavoro e pagina Git per il BAD

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | domenica 1/11 |
| **Ramo** | `m0-t3-regole-di-lavoro-e-git-per-il-bad` |
| **Dipende da** | M0 - T1 |
| **Sblocca** | nessuna |

## Obiettivo

Rileggere le regole di lavoro del team e scrivere una pagina di Git per chi del BAD non lo usa ogni giorno, provandola su un caso vero. Alla fine ognuno sa creare il ramo, spingerlo e aprire la pull request senza chiedere.

## Contesto

- `AGENTS.md` (30/10) contiene le regole: lingua, file intoccabili, autore dei commit, ramo e pull request, quando fermarsi. Qui si controlla che siano chiare e si colmano i buchi.
- Il repository è unico per BID e BAD (commessa p. 3) e ci va anche la soluzione Power Platform (M3 - T11): anche il BAD usa Git tutti i giorni.
- Una task è un ramo e una pull request (analisi I6). I commit sono della persona che li fa, mai con co-autori. Ognuno deve saper spiegare ogni riga che consegna (commessa p. 4).
- Il modello di file per le task non serve: ogni file di task è già completo. L'unione in `main` la fa Firas.

## Input

| Cosa | Dove |
|---|---|
| Regole di lavoro | `AGENTS.md` |
| Elenco task | `docs/task/README-STATO.md` |
| Comandi per la soluzione Power Platform (solo da richiamare, non da copiare) | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md`, §5 «Ambiente comune e versionamento» |

## Cosa produrre

- `docs/lavoro-svolto/M0/git-per-il-bad.md`: una pagina, in italiano, con i comandi veri uno per riga.
- Correzioni a `AGENTS.md`, solo se la prova ne trova di necessarie.

## Passi

1. Crea il ramo `m0-t3-regole-di-lavoro-e-git-per-il-bad` da `origin/main` e spingilo.
2. Rileggi `AGENTS.md` come se fossi una persona del BAD che non ha mai usato un ramo: segna ogni frase che non capiresti.
3. Scrivi `docs/lavoro-svolto/M0/git-per-il-bad.md` con questi titoli: «Una volta sola» (nome ed email di Git, clone del repository), «Ogni task» (crea il ramo da `origin/main` senza collegamento automatico, controlla cosa è cambiato, commit, push), «Come si apre la pull request» (passi sul sito di GitHub), «Se qualcosa va storto» (comandi che non cancellano lavoro; mai `--force`; mai lavorare su `main`) e «Cosa non si committa» (zip della soluzione, file `~$…`, token, dati personali).
4. Ogni comando in un blocco da una riga, copiabile così com'è, con una frase che spiega perché.
5. Per la soluzione Power Platform scrivi solo un rimando a M3 - T11: i comandi nascono lì.
6. Provala: una persona del BAD (Andrea Asselle va bene) segue la pagina da zero sul proprio computer e apre una pull request di prova che modifica una riga di un file di prova. Se si blocca, correggi la pagina e rifai.
7. Correggi `AGENTS.md` solo se la prova ha trovato un buco; nella pull request scrivi cosa hai cambiato e perché.
8. Commit, push e pull request.

## Fatto quando

- La pagina esiste e sta in non più di due schermate.
- Una persona del BAD l'ha seguita da sola fino alla pull request di prova, senza chiedere aiuto: nome e data scritti nella pull request.
- Nessun comando vietato dalle regole (`--force`, creazione del ramo con collegamento a `origin/main`).
- Il file `docs/lavoro-svolto/M0/git-per-il-bad.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
wc -l docs/lavoro-svolto/M0/git-per-il-bad.md   # circa 100 righe al massimo
grep -n -e '--force' -e 'checkout -b' docs/lavoro-svolto/M0/git-per-il-bad.md || echo "nessun comando vietato"
```

## Cosa NON fare

- Non spiegare Git in astratto: solo i comandi che servono per consegnare una task.
- Non scrivere istruzioni di installazione: chi non ha Git lo dice a Firas (`AGENTS.md`: niente installazioni senza chiedere).
- Non lavorare su `main`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m0-t3-regole-di-lavoro-e-git-per-il-bad`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi del BAD non ha mai usato Git ha una pagina con i comandi per consegnare una task`
- **Pull request:** titolo `M0 - T3 Regole di lavoro e pagina Git per il BAD`. Nel testo scrivi chi ha provato la pagina, cosa non era chiaro e cosa hai cambiato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M0 - T3** …` e aggiungi in fondo alla riga `· fatto il 1/11` (la data vera).
