# M4 - T7 · Proposta P4: sconti per rinnovo e più stand

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | mercoledì 25/11 |
| **Ramo** | `m4-t7-proposta-p4-sconti-per-rinnovo-e-piu-stand` |
| **Dipende da** | M1 - T10, M4 - T2 |
| **Sblocca** | nessuna |

> **Scartata il 27/11/2026 (Firas Yousfi): non si fa.** Il cliente non ha approvato la proposta il 5/11. Andrea Asselle: nessun ramo e nessun lavoro; la casella resta vuota, il codice non si riusa e le ore non contano nel carico. Quello che segue resta solo come storia della proposta.

## Obiettivo

Solo se il cliente approva (P4): aggiungere all'app lo sconto per rinnovo progressivo e per più stand, con un tetto del 20%.

## Contesto

- Oggi gli sconti non hanno una regola: ci sono nel 46% dei contratti 2024-25 (5, 10, 15 o 20%) e pesano il 4,8% del listino (76.693 €). Il 20% è sceso da 10 contratti nel 2024 a 3 nel 2025 (analisi §4.2, P4).
- Esempio da discutere (numeri nostri, non del cliente): rinnovo 5% al primo anno, 7,5% al secondo, 10% dal terzo consecutivo; più stand 5% sul secondo e 10% dal terzo, solo sull'area; tetto cumulato 20%, il massimo osservato.
- Con due sole edizioni nei dati lo sconto progressivo non è osservabile: 31 rinnovi su 70 hanno il 5% e 27 nessuno sconto. Dove si applica lo sconto (anche su extra e sponsorizzazioni) va chiesto.
- Oggi nessun espositore ha più di uno stand.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** **Il cliente non ha approvato (5/11).** Sconti sul biglietto 2027, premi e vantaggi sul rinnovo sono decisioni di marketing, commerciali e legali che oggi non può prendere. Questa task **non si fa** e le sue ore non contano: resta come proposta per il futuro, anche solo come prototipo se a fine progetto avanza tempo (il cliente lo valuta volentieri). La soglia del 10% sulle approvazioni e il tetto del 20% restano quelli di M3 - T9 e M5 - T1.

**Domande collegate** (testo intero, dall'analisi §11):

- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»

## Input

| Cosa | Dove |
|---|---|
| Proposta e motivazioni | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.2, P4 |
| Approvazione del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10) |
| Preventivo | `docs/lavoro-svolto/M4/preventivo.md` (M4 - T2) |

## Cosa produrre

- Nell'app: lo sconto proposto in base agli anni di partecipazione e al numero di stand, sempre modificabile e sempre sotto il tetto.
- `docs/lavoro-svolto/M4/sconti-rinnovo-e-piu-stand.md`: la regola approvata dal cliente (non la nostra bozza) e come l'app la applica.

## Passi

1. Controlla in `docs/decisioni/*esito-sal1.md` che il cliente abbia approvato P4 e con quali regole. Se non ha approvato, non iniziare: segna la task «non fatta, in attesa».
2. Crea il ramo `m4-t7-proposta-p4-sconti-per-rinnovo-e-piu-stand` da `origin/main` e spingilo.
3. Scrivi la regola approvata (non la bozza) nel documento, con gli esempi di calcolo.
4. Nell'app proponi lo sconto sul preventivo di rinnovo e su più stand, rispettando il tetto del 20% e la regola di approvazione sopra il 10%.
5. Scrivi `docs/lavoro-svolto/M4/sconti-rinnovo-e-piu-stand.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
6. Prova con un espositore al terzo anno e uno con due stand. Commit, push e pull request.

## Fatto quando

- L'approvazione del cliente è citata nel documento, con le regole vere.
- Un espositore al terzo anno consecutivo vede lo sconto previsto dalla regola approvata.
- Nessuno sconto supera il 20%; sopra il 10% il preventivo va in approvazione.
- Il file `docs/lavoro-svolto/M4/sconti-rinnovo-e-piu-stand.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m4-t7-proposta-p4-sconti-per-rinnovo-e-piu-stand` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** crea un preventivo di rinnovo per un espositore al terzo anno e uno con due stand: lo sconto proposto è quello della regola approvata.

## Cosa NON fare

- Non iniziare senza l'approvazione del cliente.
- Non usare i nostri numeri d'esempio come se fossero del cliente.
- Non superare il tetto del 20%.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m4-t7-proposta-p4-sconti-per-rinnovo-e-piu-stand`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'app propone lo sconto per rinnovo e per più stand secondo la regola approvata dal cliente`
- **Pull request:** titolo `M4 - T7 Proposta P4: sconti per rinnovo e più stand`. Nel testo scrivi la regola approvata, con la data e la fonte, e come l'hai provata.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T7** …` e aggiungi in fondo alla riga `· fatto il 25/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
