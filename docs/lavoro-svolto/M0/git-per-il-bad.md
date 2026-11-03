# Git per il BAD · come si consegna una task

Una task è un ramo e una pull request. Qui ci sono solo i comandi per consegnarne una, da lanciare in un
terminale aperto nella cartella del repository (Git Bash o PowerShell). Se Git non c'è sul tuo computer, dillo a Firas.

## Una volta sola

Il tuo nome nei commit, quello vero (così si vede chi ha fatto cosa):
```
git config --global user.name "Nome Cognome"
```
La tua email, quella del tuo account GitHub:
```
git config --global user.email "la-tua-email"
```
Scarica il repository in una nuova cartella `Keystone-Arcade-Milano` (la prima volta ti chiede di accedere a GitHub; serve aver accettato l'invito):
```
git clone https://github.com/firas-yousfi/Keystone-Arcade-Milano.git
```

## Ogni task

Il nome del tuo ramo è scritto in cima al file della task, nella riga «Ramo» (`docs/task/Mn/`). Prima scarica da GitHub le novità:
```
git fetch origin
```
Crea il ramo da `origin/main` (la versione di GitHub) senza collegarlo a `main`: così un push non può finire su `main`:
```
git switch -c m1-t2-schede-dei-kpi --no-track origin/main
```
Spingilo subito, così gli altri vedono che la task è presa:
```
git push -u origin m1-t2-schede-dei-kpi
```
Lavora ai file. Il risultato va in `docs/lavoro-svolto/Mn/` e la casella della task si spunta in `docs/task/README-STATO.md`, con la data: tutto nella stessa pull request. Per vedere cosa hai cambiato (deve esserci solo il tuo lavoro):
```
git status
```
Metti nel commit tutto quello che hai cambiato (guarda prima «Cosa non si committa»):
```
git add .
```
Fai il commit: una riga sola, in italiano, che dice cosa cambia per chi usa il prodotto, non quale file hai toccato. Mai una riga `Co-Authored-By`:
```
git commit -m "La coda delle anomalie mostra il motivo di ogni riga in quarantena"
```
Controlla di essere sul tuo ramo: deve scrivere il nome della task, mai `main`:
```
git branch --show-current
```
Spingi. Dopo ogni commit si rifà:
```
git push
```
Quando la pull request è unita (vedi «Come si unisce e si cancella il ramo»), per la task dopo ricominci da `git fetch origin`: non serve tornare su `main`.

## Come si apre la pull request

1. Dopo il push Git stampa un indirizzo `https://github.com/…/pull/new/…`: aprilo. Oppure, su GitHub, Pull requests → New pull request.
2. Controlla che la base sia `main` e che il ramo sia il tuo.
3. Titolo: il codice e il nome della task, come `M1 - T2 Schede dei KPI`.
4. Testo: cosa cambia, come si prova, quali scelte hai fatto.
5. Premi «Create pull request». L'unione in `main` la fai tu: vedi la sezione qui sotto.

## Come si unisce e si cancella il ramo

L'unione la fai tu, ma solo quando la task è finita: hai riletto «Fatto quando» nel file della task, il comando di prova dà l'esito atteso e la casella è spuntata nella pull request. Se non sei sicuro, non unire: scrivi a Firas.

1. Sulla pagina della pull request premi «Merge pull request» e poi «Confirm merge».
2. Premi «Delete branch»: cancella il ramo su GitHub.
3. Sul tuo computer scarica le novità e togli i rami che su GitHub non esistono più:
```
git fetch origin --prune
```
4. Il ramo su cui stai non si può cancellare. Passa alla versione di GitHub (resti senza ramo, va bene: il prossimo lo crei da qui):
```
git switch --detach origin/main
```
5. Cancella il ramo in locale, con il nome della tua task:
```
git branch -d m1-t2-schede-dei-kpi
```
Deve rispondere «Deleted branch». Se risponde «not fully merged», la pull request non risulta unita: fermati e chiedi a Firas. Non usare mai `-D`, che cancella anche quello che non è unito. Fai il passo 5 solo dopo il passo 2: finché il ramo esiste su GitHub, `-d` cancella anche un ramo non unito.

## Se qualcosa va storto

Questi comandi non cancellano lavoro. Per sapere dove sei e cosa hai cambiato basta `git status`. Su Windows può comparire l'avviso «LF will be replaced by CRLF»: non è un errore, si ignora.

Hai messo un file nel commit per sbaglio (prima di `git commit`): lo toglie dalla lista, senza cancellarlo:
```
git restore --staged nome-del-file
```
Il messaggio dell'ultimo commit è sbagliato e non hai ancora spinto: cambia solo il messaggio:
```
git commit --amend -m "Il messaggio giusto"
```
Vuoi mettere da parte le modifiche per un momento (per riaverle: `git stash pop`):
```
git stash
```
Hai fatto un commit su `main` senza accorgertene e non hai spinto: crea un ramo da lì, il lavoro resta tuo, e chiedi a Firas come ripulire `main`:
```
git switch -c nome-del-ramo
```
Se Git rifiuta un push o dà un errore che non capisci, fermati e chiedi a Firas con il testo dell'errore. Non si lavora su `main` e non si forza mai un push.

## Cosa non si committa

- Lo zip della soluzione Power Platform: i comandi per la soluzione nascono in M3 - T11, non sono qui.
- I file `~$…` (Office aperto) e `.DS_Store`.
- Token e password, tuoi o di un servizio.
- Dati personali (nomi, email, contatti) fuori da `dati/originali/`, e niente in `dati/originali/`: lì non si modifica niente.

## Come l'ho provata e cosa resta aperto

Autore: Firas Yousfi (BID) · chiusa il 30/10/2026, con la prova del BAD ancora da fare.

- **Provata da me:** tutti i comandi, in un repository finto in locale. Il ramo parte da `origin/main` senza collegamento, il primo `git push -u` lo collega a se stesso, il commit ha come autore chi lo fa e `main` non cambia. Il comando di prova della task non trova comandi vietati.
- **Deciso:** la pagina non scrive mai il comando per forzare un push, nemmeno per vietarlo, perché il comando di prova della task cerca quella parola nel file. Dice «non si forza mai un push».
- **Da fare:** la prova di una persona del BAD (passo 6 della task). Segue la pagina da zero sul suo computer e apre una pull request di prova; nome e data vanno nella pull request. Rimandata il 30/10.
- **Da correggere in `AGENTS.md` dopo la prova:** «senza collegamento automatico» e `origin/main` non sono spiegati; non dice dove sta il nome del ramo (riga «Ramo» del file della task), né il comando per spingere dopo il primo push, né come impostare nome ed email di Git.
