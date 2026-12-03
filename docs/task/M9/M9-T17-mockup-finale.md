# M9 - T17 · Mockup finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 6 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t17-mockup-finale` |
| **Dipende da** | M9 - T12, M9 - T14, M9 - T16 |
| **Sblocca** | M9 - T18, M9 - T20, M9 - T4 |

## Obiettivo

Fare il mockup della presentazione finale dell'11/12: una pagina interattiva, come quelle di SAL 1 e SAL 2, che racconta chi siamo, cosa abbiamo fatto, le tecnologie, le decisioni e gli errori con come li abbiamo risolti, e porta alla demo in cui si fa vedere come funziona l'applicazione.

## Contesto

- Decisione di Firas del 3/12: il mockup finale è «tipo quello del SAL 1 e del SAL 2» e deve raccontare tutto il team, cosa è stato fatto, le tecnologie, le decisioni e gli errori e come sono stati risolti; poi si mostra come funziona l'applicazione. I contenuti sono quelli di M9 - T16 (`scaletta-presentazione-finale.md`): qui non se ne inventano altri.
- La grafica è quella già vista dal cliente: `SAL 1/keystone-arcade-milano.html` (una pagina HTML con foto del team e logo dentro, che si apre anche su un altro computer) e le slide di `SAL 2/presentazione-sal2.pptx` (stile da fiera gaming con colori smorzati, BAD e BID in due colori ben diversi). Gli strumenti per rifare il file con le foto sono sul computer di Firas, in `_fuori-repository/` (non nel repository: `AGENTS.md`, riga «Mockup e materiali di ogni SAL»).
- La cartella è nuova e ha un nome suo: `Presentazione finale/` alla radice del repository (decisione del 6/11: la presentazione finale non è un SAL). `AGENTS.md` va aggiornato con la riga corrispondente.
- **Cosa non c'è non si mostra come se ci fosse.** Passaporto, sconti progressivi e pagina pubblica con l'affollamento dei padiglioni in tempo reale (proposta di Vincenzo del 3/12) stanno solo in «Per il 2027», come proposte.
- Le schermate dell'applicazione servono come ripiego se la demo non parte (M9 - T19): niente email, dati personali, dati di minori, password.
- Ogni numero coincide con la prova da cui viene (`docs/lavoro-svolto/M9/confronto-dei-numeri.md` di M9 - T12 per i confronti; le prove di M8 per gli altri). Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Contenuti, parti e tempi | `docs/lavoro-svolto/M9/scaletta-presentazione-finale.md` (M9 - T16) |
| Grafica e struttura di partenza | `SAL 1/keystone-arcade-milano.html` |
| Stile e testi già detti al cliente | `SAL 2/presentazione-sal2.pptx` e `docs/lavoro-svolto/M8/presentazione-sal.md` |
| Cosa ha risposto il cliente il 4/12 | `docs/lavoro-svolto/M9/esito-sal2.md` (M9 - T14) |
| Numeri | `docs/lavoro-svolto/M9/confronto-dei-numeri.md` (M9 - T12) |
| Foto del team e logo | `_fuori-repository/` (solo sul computer di Firas) |

## Cosa produrre

- `Presentazione finale/mockup-finale.html`: un solo file, con foto e logo dentro, che si apre su qualsiasi computer. Parti, nell'ordine della scaletta: **chi siamo** (tutti e sette, con la squadra), **cosa abbiamo fatto**, **le tecnologie**, **le decisioni**, **gli errori e come li abbiamo risolti**, **come funziona l'applicazione** (le tre fasi con le schermate e il rimando alla demo dal vivo), **per il 2027**.
- `docs/lavoro-svolto/M9/mockup-finale.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.
- La riga nuova in `AGENTS.md` (cartella `Presentazione finale/`) e la data della presentazione finale nella tabella delle date.

## Passi

1. Crea il ramo `m9-t17-mockup-finale` da `origin/main` e spingilo.
2. Parti dal HTML di SAL 1: tieni la grafica, sostituisci i testi con quelli della scaletta.
3. Aggiungi le schermate dell'applicazione (le tre fasi) prese dall'app vera, senza dati personali.
4. Controlla ogni numero contro la sua prova.
5. Apri il file su un altro computer, senza le cartelle delle foto: foto e logo si vedono.
6. Aggiorna `AGENTS.md` e scrivi `docs/lavoro-svolto/M9/mockup-finale.md`. Commit, push e pull request.
7. Scrivi a Vincenzo (M9 - T18) che il mockup è unito: lo speech segue le sue parti.

## Fatto quando

- Il file `Presentazione finale/mockup-finale.html` si apre su un altro computer con foto e logo, e le parti sono nell'ordine della scaletta.
- Tutti e sette i membri del team ci sono, con la squadra giusta.
- Ogni numero coincide con la sua prova.
- Non ci sono email, password, dati personali o di minori, né funzioni non fatte presentate come fatte.
- `AGENTS.md` dice che cosa c'è in `Presentazione finale/`.
- Il file `docs/lavoro-svolto/M9/mockup-finale.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t17-mockup-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -o -E '[A-Za-z0-9._-]+@[A-Za-z0-9.-]+' "Presentazione finale/mockup-finale.html"   # 0
grep -c -i -E 'password *[:=]' "Presentazione finale/mockup-finale.html"   # 0
```

## Cosa NON fare

- Non mostrare dati personali veri, indirizzi email o schermate con password.
- Non presentare passaporto, sconti progressivi o l'affollamento in tempo reale come funzioni: sono proposte.
- Non cambiare un numero per farlo tornare: se non coincide con la prova, scrivi la causa.
- Non rifare il PowerPoint del SAL 2 né toccare `SAL 2/`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t17-mockup-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il mockup finale racconta il team, le scelte e gli errori del progetto e porta alla demo dell'applicazione`
- **Pull request:** titolo `M9 - T17 Mockup finale`. Nel testo scrivi su quale computer hai aperto il file.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T17** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
