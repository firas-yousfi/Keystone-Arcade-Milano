# M0 - T1 · Repository, README e README-STATO

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | domenica 1/11 |
| **Ramo** | `m0-t1-repository-readme-e-stato` |
| **Dipende da** | nessuna |
| **Sblocca** | M0 - T2, M0 - T3, M0 - T4, M1 - T1, M1 - T2, M1 - T3, M1 - T5, M3 - T1, M3 - T2, M3 - T3 |

## Obiettivo

Pubblicare su GitHub il repository già preparato in locale: creare il repository vuoto e privato, collegarlo e fare il push, invitare i colleghi e creare il project con una task per ogni riga della lista. Dopo questa task il team lavora per rami e pull request.

## Contesto

- La commessa chiede un unico repository con piattaforma, caricamenti, interfacce web, soluzione Power Platform, schema dati, specifica API e README (commessa p. 3; analisi R9).
- Il repository è privato e sull'account di Firas (piano del 29/10). I dati contengono nomi ed email: sono inventati ma vanno trattati come dati personali (brief p. 9).
- Il repository locale c'è già (30/10): `git init` e il primo commit su `main` sono fatti, con Firas come unico autore. Mancano il repository su GitHub e il push: li fai tu, dal tuo account.
- Nome del repository: `Keystone-Arcade-Milano`, sull'account `firas-yousfi`.
- `README.md`, `AGENTS.md`, `docs/task/README-STATO.md`, `.gitignore` e `.gitattributes` sono già scritti: qui si controllano e si pubblicano.
- La lista `docs/task/README-STATO.md` è la base del project di GitHub: una task del project per ogni riga, con una colonna «Scadenza» di tipo data. Le task si assegnano alle persone con uno script che legge la stessa lista e sta **fuori dal repository** (`_fuori-repository/assegna-task.mjs`, solo sul computer di Firas): i colleghi non lo hanno e Firas lo elimina quando tutti hanno accettato l'invito.
- Le foto del team e il logo (`mockup/TEAM/`, `mockup/LOGO/`) restano solo sul computer di Firas: Git le ignora e non vanno su GitHub. Nel mockup condiviso (pagina HTML e PowerPoint) le foto non si vedono (compaiono le iniziali) e il logo non c'è: la versione del PowerPoint con foto e logo resta solo sul computer di Firas.

## Input

| Cosa | Dove |
|---|---|
| Regole di lavoro | `AGENTS.md` |
| Elenco delle task, con una breve descrizione e le caselle | `docs/task/README-STATO.md` |
| Descrizione completa di ogni task | `docs/task/M0/` … `docs/task/M9/` |
| Esclusioni e fine riga | `.gitignore` e `.gitattributes` |
| Script per assegnare le task (fuori dal repository) | `_fuori-repository/assegna-task.mjs` e `_fuori-repository/LEGGIMI-assegna-task.md` |

## Cosa produrre

- Repository privato su GitHub con `main` e il primo commit (autore: te).
- Il project su GitHub con una task per ogni riga di `docs/task/README-STATO.md` (92), assegnate alla persona scritta in «Chi».
- I sei colleghi invitati come collaboratori.
- `docs/lavoro-svolto/M0/repository-readme-e-stato.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Leggi `README.md`, `AGENTS.md` e `docs/task/README-STATO.md` fino in fondo: sono scritti per tutto il team. Cambia solo quello che non ti torna.
2. Controlla il repository locale: `git log --oneline` mostra un solo commit, `git log -1 --format='%an'` risponde `Firas Yousfi`, `git status` è pulito.
3. Se Git non ha il tuo nome e la tua email per i prossimi commit, configurali: `git config --global user.name "Firas Yousfi"` e `git config --global user.email "<la tua email>"`.
4. Controlla che Git non cambi i file del cliente: `git check-attr text dati/originali/tornelli_2024.csv` deve rispondere `text: unset`.
5. Su GitHub crea un repository **vuoto**, privato, di nome `Keystone-Arcade-Milano`: senza README, senza `.gitignore`, senza licenza (ci sono già).
6. Collegalo e pubblica (al posto di `<tuo-utente>` scrivi il tuo nome utente GitHub, per esempio `firas-yousfi`):
   ```
   git remote add origin https://github.com/<tuo-utente>/Keystone-Arcade-Milano.git
   git push -u origin main
   ```
7. Su GitHub controlla che ci siano `AGENTS.md`, `docs/task/`, `docs/lavoro-svolto/`, `dati/originali/` e `mockup/` (con i soli file `keystone-arcade-milano.html` e `keystone-arcade-milano.pptx`), e che non ci siano `_fuori-repository/`, `mockup/TEAM/`, `mockup/LOGO/`, file `~$…` o `.DS_Store`.
8. In Settings → Collaborators invita Vincenzo, Alessio, Andrea Asselle, Albert, Andrea Comin e Babacar.
9. Crea il project (Projects → New project): una task per ogni riga di `docs/task/README-STATO.md`, con il titolo `M1 - T2 · Schede dei sei KPI`, la breve descrizione «Cosa fare» e il link al file `docs/task/Mn/…`, più una colonna «Scadenza» di tipo data con la data «entro» di ogni riga. Sono 92 righe.
10. Quando i colleghi hanno accettato l'invito, assegna le task: scrivi i loro nomi utente GitHub in `_fuori-repository/utenti.json` e lancia `node _fuori-repository/assegna-task.mjs --utente <tuo-utente>` (istruzioni, token compreso, in `_fuori-repository/LEGGIMI-assegna-task.md`). Rilancialo ogni volta che qualcuno accetta l'invito: quelle già assegnate non cambiano. Quando tutti hanno accettato e le task sono assegnate, elimina lo script, il suo LEGGIMI e il token.
11. Spunta `M0 - T1` in `docs/task/README-STATO.md` con la data e fai un secondo commit direttamente su `main`: è l'ultima volta che si lavora su `main`.

## Fatto quando

- Il repository esiste su GitHub, è privato e `main` ha il primo commit con te come autore.
- Git non cambia i fine riga di `dati/originali/` (`text: unset`).
- Nessun file spazzatura nel repository.
- Il project ha 92 task, una per riga della lista, con il link al file della task e la colonna «Scadenza» compilata.
- I sei colleghi hanno ricevuto l'invito. Ogni task è assegnata alla persona scritta in «Chi»; quelle di chi non ha ancora accettato restano senza assegnatario finché non accetta. Se hai usato il token, lo hai eliminato.
- Il file `docs/lavoro-svolto/M0/repository-readme-e-stato.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
git log --oneline
git log -1 --format='%an'
git check-attr text dati/originali/tornelli_2024.csv
git ls-files | grep -E '~\$|\.DS_Store|_fuori-repository' || echo "nessun file spazzatura"
git ls-files | wc -l
```

## Cosa NON fare

- Non aggiungere README, `.gitignore` o licenza dalla pagina di creazione di GitHub.
- Non salvare il token in nessun file e non incollarlo da nessuna parte.
- Non mettere `_fuori-repository/` nel repository.
- Non aggiungere righe `Co-Authored-By` né «generated with» ai commit.
- Non invitare persone esterne al team.
- Non mettere nel repository le foto del team, il logo o lo script delle assegnazioni: restano in cartelle che Git ignora.
- Non lavorare di nuovo direttamente su `main` dopo il secondo commit.

## Dati

Grezzo. Pubblichi `dati/originali/` così come sono, senza ripulirli: il repository è privato perché contengono nomi, email e contatti (inventati, ma da trattare come dati personali). Nessuna anomalia da gestire in questa task

## Consegna

- **Ramo:** `m0-t1-repository-readme-e-stato`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il repository è pubblicato su GitHub e la prima task è spuntata`
- **Pull request:** questa task non ha pull request: il secondo commit su `main` lo fai tu direttamente. Dalla task successiva valgono ramo e pull request.
- **Casella:** spunta `- [x] **M0 - T1** …` in `docs/task/README-STATO.md` con `· fatto il 1/11` (la data vera), nel secondo commit su `main`.
