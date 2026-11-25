# M8 - T2 · Stato scritto del 27/11

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m8-t2-stato-scritto-del-27-11` |
| **Dipende da** | M1 - T10 |
| **Sblocca** | nessuna |

## Obiettivo

Scrivere in quattro righe lo stato del progetto della settimana, da mandare al cliente venerdì 27/11. Lo invia Firas.

## Contesto

- **Novità del 25/11 (decisione di Firas, `docs/decisioni/2026-11-25-stato-e-domande-insieme.md`).** La task passa da Babacar Sy a Firas Yousfi. Lo stato è scritto il 25/11 e parte con le domande al cliente in un messaggio solo, al posto di quello del 23/11 mai partito.

- Dal 16/11 al 4/12 i team lavorano in autonomia e i team leader tengono aggiornato il cliente con un breve stato scritto ogni settimana (commessa p. 2). Gli stati scritti sono venerdì 20/11 e venerdì 27/11; poi c'è la presentazione del 4/12 (analisi §10.1).
- Chi lo scrive: Firas e Andrea Asselle (lead e vice; ASSUNZIONE, analisi §2). Questa task prepara il testo; lo invia Firas.
- Modello a quattro righe: cosa abbiamo fatto, cosa faremo la settimana dopo, cosa ci blocca, cosa chiediamo al cliente (analisi §2).
- Destinatari dello stato settimanale (risposta C14 del cliente, 5/11): gli stessi della mail del cliente, cioè i due referenti per l'organizzazione indicati nella commessa (p. 1), con il tutor del corso in copia. Il formato in quattro righe va bene.
- Il testo va al cliente: niente sigle interne (M3 - T4…), niente nomi di strumenti di assistenza, niente dati personali.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** **Destinatari e formato.** Destinatari: i due referenti per l'organizzazione indicati nella Commessa (p. 1), con il tutor del corso in copia; il formato in quattro righe è confermato. Nomi e indirizzi non si scrivono nel repository.
- **Novità del 23/11 (revisione, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).** Le domande al cliente (capienze, IVA, «contatto utilizzabile», le tre sul 2027, e le altre) sono raccolte in `docs/lavoro-svolto/M8/domande-al-cliente.md`. Firas ha deciso (23/11) di mandare per iscritto le dodici che il cliente può risolvere, con lo stato del 23/11 (M8 - T1, riscritto perché non era ancora partito) e risposta entro venerdì 27/11, la data di questo stato. Questo stato non le ripete: alla riga «Chiediamo al cliente» dice a che punto sono, cioè quali risposte sono arrivate e quali restano da chiedere il 4/12, all'incontro con il cliente. Non cambia il lavoro di Babacar.

**Domande collegate** (testo intero, dall'analisi §11):

- **C14** (nell'elenco al cliente del mockup: n. 14): «Riferimenti e-mail per lo stato settimanale.»

## Input

| Cosa | Dove |
|---|---|
| Cosa è stato fatto | `docs/task/README-STATO.md` (task spuntate), risultati in `docs/lavoro-svolto/M1/` … `docs/lavoro-svolto/M7/`, decisioni in `docs/decisioni/` |
| Cosa blocca | risposte in attesa in `docs/decisioni/*esito-sal1.md`; `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §12.2 (rischi) |
| Modello | docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md §2, riga «Stato scritto settimanale» |

## Cosa produrre

- `docs/lavoro-svolto/M8/stato-2026-11-27.md`: quattro righe in italiano, con la data in testa.

## Passi

1. Crea il ramo `m8-t2-stato-scritto-del-27-11` da `origin/main` e spingilo.
2. Guarda in `docs/task/README-STATO.md` quali task sono state spuntate dall'ultimo stato.
3. Scrivi le quattro righe: **Fatto** (risultati che il cliente capisce, non nomi di task), **Prossima settimana**, **Ci blocca** (ogni blocco con chi può sbloccarlo), **Chiediamo al cliente** (domande precise e quelle ancora in attesa, per esteso).
4. Rileggi come lo leggerebbe il cliente: nessuna sigla interna.
5. Scrivi `docs/lavoro-svolto/M8/stato-2026-11-27.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
6. Passa il testo a Firas, che lo invia. Commit, push e pull request.

## Fatto quando

- Il file ha le quattro righe, ognuna di poche frasi.
- Ogni blocco ha il nome di chi può sbloccarlo.
- Le richieste al cliente sono domande complete.
- Nessuna sigla interna, nessun dato personale.
- Il file `docs/lavoro-svolto/M8/stato-2026-11-27.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t2-stato-scritto-del-27-11` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
wc -w docs/lavoro-svolto/M8/stato-2026-11-27.md   # circa 150 parole al massimo
```

## Cosa NON fare

- Non scrivere più di quattro righe di contenuto.
- Non nascondere i blocchi.
- Non promettere date che non hai concordato con Firas.
- Non mandarlo tu: lo invia Firas.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t2-stato-scritto-del-27-11`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente riceve lo stato scritto di venerdì 27 novembre`
- **Pull request:** titolo `M8 - T2 Stato scritto del 27/11`. Nel testo scrivi cosa hai messo fra i blocchi e le richieste al cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T2** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
