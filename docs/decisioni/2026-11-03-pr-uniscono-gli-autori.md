# Le pull request le unisce chi le apre

Deciso il 3/11/2026 da Firas Yousfi. Stato: `[DECISO]`. Corregge la regola 6 di `AGENTS.md` («L'unione in `main` la fa Firas»). La protezione di `main` del 30/10 (`docs/decisioni/2026-10-30-protezione-del-main.md`) non cambia.

## Cosa si decide

- Chi consegna una task apre la pull request, la unisce in `main` e cancella il ramo, su GitHub («Delete branch») e in locale.
- Unisce solo quando la task è finita: ha riletto «Fatto quando», il comando di prova dà l'esito atteso e la casella è spuntata nella stessa pull request.
- Le decisioni segnate «decide Firas» restano sue. Nel dubbio non si unisce: si chiede a Firas.
- In locale si cancella con `git branch -d`, mai `-D`, **dopo** aver cancellato il ramo su GitHub e lanciato `git fetch origin --prune`. Provato su un repository usa e getta: finché il ramo esiste su GitHub, `-d` cancella anche un ramo non unito (con un avviso); dopo il `--prune` rifiuta ogni ramo che non è in `origin/main`.

## Perché

Dal 2/11 cinque pull request su sette (115, 116, 119, 120, 121) erano già state unite dagli autori. Il ruleset di `main` non è applicato (GitHub Free, 0 approvazioni richieste). La regola scritta e quella seguita erano diverse: ora coincidono.

## Cosa cambia

- `AGENTS.md`, regola 6.
- `docs/lavoro-svolto/M0/git-per-il-bad.md`: la sezione «Come si unisce e si cancella il ramo».
- `docs/task/README-STATO.md`: «Come si legge».
- Le 80 task non ancora fatte hanno in fondo alla «Consegna» la riga «Unione». Le 14 task già fatte restano com'erano; `M0-T3` dice ancora «L'unione in `main` la fa Firas» ed è storico.

Persone, ore e date non cambiano.

## Cosa resta aperto

Nessuno controlla una consegna prima dell'unione: il controllo di Firas passa dopo. Il 3/11 ha trovato due task unite incomplete, M1 - T3 (matrice ruolo × dato) e M1 - T8 (scheda del SAL 1). M1 - T8 era spuntata ed è tornata da fare nella stessa pull request di questa nota. Se serve un controllo prima dell'unione, si alza il numero di approvazioni del ruleset, quando sarà applicato.
