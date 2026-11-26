# M8 - T3 · Congelamento delle funzioni

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m8-t3-congelamento-delle-funzioni` |
| **Dipende da** | M1 - T10 |
| **Sblocca** | M8 - T9, M8 - T10 |

## Obiettivo

Congelare le funzioni venerdì 27/11: scrivere cosa c'è, cosa non c'è e cosa si può ancora fare. Da qui solo correzioni.

## Contesto

- Calendario critico (analisi §10.1): venerdì 27/11 congelamento delle funzioni; da qui solo correzioni fino alla presentazione del 4/12.
- Le proposte al cliente (passaporto con QR, timbri e sconto 2027, classifica, sconti, percentuale) si costruiscono solo se il cliente approva; quelle non approvate o non finite restano fuori e vanno dichiarate.
- La demo del 4/12 deve coprire le tre fasi (commessa p. 2): prima, durante, dopo.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Nell'elenco di «cosa non c'è» ci sono, con il motivo del cliente: il passaporto con QR, timbri e sconto sul biglietto 2027, la classifica degli stand, gli sconti per rinnovo e per più stand (M4 - T7) e la disdetta dei contratti firmati (fuori dalla prima versione). Il cliente li vuole come proposta per il futuro, anche come prototipo se avanza tempo.
- **Novità del 23/11 (revisione, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).** In «cosa si può ancora fare» vanno anche: il simulatore (M7 - T5, 30/11, 9 h: una funzione nuova dopo il congelamento, che la prova «durante» usa), le ripubblicazioni dell'API (27/11 con le pagine), il connector 1.2.0 con le chiamate dell'app e dei flussi da correggere insieme, la V019 (25/11) e il pulsante «Chiedi approvazione» (26/11). In «cosa non c'è» o «limiti noti»: le date e il listino 2027 sono provvisori (da confermare con il cliente), i biglietti venduti in giornata non contano nelle presenze in diretta finché non arriva il file (M7 - T5), e i contratti 2026 sul database sono due dimostrativi.
- **Correzione del 26/11 sera (risposte del cliente e controllo delle task, `docs/decisioni/2026-11-26-controllo-delle-task.md`).** Valgono queste righe, anche dove le note del 5/11 e del 23/11 dicono altro. (1) La **disdetta c'è** (pagina Gestione), come il listino, gli utenti e l'IVA del singolo contratto; sull'API online solo dopo la nuova pubblicazione (in cima a M8 - T4). (2) Le vendite del giorno contano: un passaggio accettato entra subito nelle presenze. (3) Il connector è la **1.3.0**, da importare (M8 - T4); V019 e il pulsante «Chiedi approvazione» sono fatti. (4) Capienze, IVA e prelazione al 31/3/2027 sono confermate; date e listino 2027 restano provvisori. (5) Sul database di Azure, oltre ai due contratti dimostrativi, ci sono contratti di prova da togliere entro l'1/12 (M8 - T6). (6) M5 - T1…T4 risultano spuntate ma non sono finite: si dichiara solo quello che funziona il giorno del congelamento. (7) Limite noto: la pagina di scansione presume che i codici 2026 siano `T` e cifre; se il cliente li fa diversi si corregge una riga e si ripubblica.

## Input

| Cosa | Dove |
|---|---|
| Stato di ogni task | `docs/task/README-STATO.md` |
| Approvazioni del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10) |
| Criteri | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6) |

## Cosa produrre

- `docs/decisioni/<data>-congelamento-delle-funzioni.md`: elenco delle funzioni presenti, di quelle non fatte (con il motivo), e la regola «da qui solo correzioni».
- `docs/lavoro-svolto/M8/congelamento-delle-funzioni.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m8-t3-congelamento-delle-funzioni` da `origin/main` e spingilo.
2. Controlla in `docs/task/README-STATO.md` cosa è spuntato e cosa no. Per ogni task non spuntata scrivi: fatta in parte, non fatta, in attesa del cliente.
3. Scrivi l'elenco delle funzioni che ci sono per ogni fase (prima, durante, dopo), collegate ai criteri di accettazione che passano.
4. Scrivi l'elenco di quello che non c'è e perché (per esempio proposta non approvata).
5. Scrivi la regola: dopo il congelamento si correggono errori, non si aggiungono funzioni; ogni correzione è una pull request con la descrizione dell'errore.
6. Scrivi `docs/lavoro-svolto/M8/congelamento-delle-funzioni.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Commit, push e pull request.

## Fatto quando

- Il documento elenca le funzioni per fase con il criterio di accettazione relativo.
- Elenca le funzioni non fatte con il motivo.
- Ha la regola «da qui solo correzioni».
- Il file `docs/lavoro-svolto/M8/congelamento-delle-funzioni.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t3-congelamento-delle-funzioni` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^- ' docs/decisioni/*congelamento-delle-funzioni.md   # voci dell'elenco
```

## Cosa NON fare

- Non aggiungere funzioni nuove dopo questa data.
- Non dichiarare «fatta» una funzione che non passa i criteri.
- Non nascondere le funzioni mancanti.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t3-congelamento-delle-funzioni`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Dal 27 novembre le funzioni sono congelate e si sa cosa c'è e cosa no`
- **Pull request:** titolo `M8 - T3 Congelamento delle funzioni`. Nel testo scrivi le funzioni presenti e quelle escluse, con il motivo.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T3** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
