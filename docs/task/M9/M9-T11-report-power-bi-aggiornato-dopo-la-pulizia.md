# M9 - T11 · Report Power BI aggiornato dopo la pulizia

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 1 |
| **Entro** | giovedì 3/12, la sera |
| **Ramo** | `m9-t11-report-power-bi-aggiornato-dopo-la-pulizia` |
| **Dipende da** | M9 - T7 |
| **Sblocca** | M9 - T12, M9 - T4 |

## Obiettivo

Aggiornare il report Power BI dopo che Andrea Asselle ha tolto i contratti di prova e salvarlo sulla pagina del confronto 2024–2025, così la demo del 4/12 lo apre già aggiornato. È quello che M8 - T9 chiedeva sul report e non è stato fatto.

## Contesto

- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). Il 2/12 il `.pbix` è stato aggiornato e salvato **prima** della pulizia, senza una conferma che l'aggiornamento fosse finito (`riconciliazione-numeri.md`, §9.2), e si apre su «Tre edizioni».
- La demo apre il file **già aggiornato, sulla pagina del confronto 2024–2025**, e non preme «Aggiorna» davanti al pubblico (`istruzioni-demo.md`, sezione 7). M8 - T9 diceva «Visitatori e presenze»: per la demo vale la pagina del confronto.
- Con un contratto di prova firmato nel database, «Tre edizioni» e «Contratti 2026» danno 3 stand, 76 m² e 1,6% invece di 2, 28 e 0,6% (P9 di `prova-prima.md`). Dopo la pulizia di M9 - T7 devono dare 2, 28 e 0,6%.
- La task parte da un messaggio di Andrea Asselle, a pulizia fatta. Se non è ancora arrivato, non aggiornare: i numeri sarebbero sbagliati.
- Il 1/12 due interrogazioni sono andate in timeout. Se succede ancora, scrivilo e non salvare valori vecchi.
- Il database di Azure accetta i servizi Azure e gli indirizzi della scuola. Se serve aprire un altro indirizzo, chiedi a Firas: Azure non si tocca senza il suo sì.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Il report | `power-bi/arcade-direzione.pbix` e `docs/lavoro-svolto/M6/report-power-bi.md` |
| Come lo usa la demo | `docs/lavoro-svolto/M8/istruzioni-demo.md` (sezione 7) |
| Valori attesi | `docs/lavoro-svolto/M8/riconciliazione-numeri.md` (§8) |

## Cosa produrre

- `power-bi/arcade-direzione.pbix` aggiornato e salvato sulla pagina del confronto 2024–2025.
- `docs/lavoro-svolto/M9/report-aggiornato.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.

## Passi

1. Crea il ramo `m9-t11-report-power-bi-aggiornato-dopo-la-pulizia` da `origin/main` e spingilo.
2. Quando Andrea Asselle ti scrive che il database è pulito, apri il `.pbix` con Power BI Desktop e premi «Aggiorna». La password di `ruolo_analisi` non va nel file né nel repository.
3. Aspetta che finisca e guarda che non ci siano errori. Se compare un timeout, riprova; se resta, scrivilo e fermati.
4. Controlla «Tre edizioni» e «Contratti 2026»: 2 stand, 28 m², 0,6%. Controlla il confronto 2024–2025 con le viste: visitatori unici 41.434 e 49.441, presenze 45.670 e 54.619, saturazione 66,1% e 70,8%, ricavo per m² 159 € e 171 €.
5. Salva stando sulla pagina del confronto 2024–2025. Committa il `.pbix`.
6. Scrivi `docs/lavoro-svolto/M9/report-aggiornato.md` con l'ora dell'aggiornamento e i valori letti. Commit, push e pull request.

## Fatto quando

- L'aggiornamento è finito senza errori (scritto nel documento, con l'ora).
- «Tre edizioni» e «Contratti 2026» mostrano 2 stand, 28 m² e 0,6%.
- Il confronto 2024–2025 mostra i valori delle viste.
- Il file si apre sulla pagina del confronto 2024–2025.
- Nel file e nel documento non ci sono password.
- Il file `docs/lavoro-svolto/M9/report-aggiornato.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t11-report-power-bi-aggiornato-dopo-la-pulizia` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri il file salvato, senza premere «Aggiorna», e guarda le pagine dei passi 4 e 5.

## Cosa NON fare

- Non aggiornare prima del messaggio di Andrea Asselle.
- Non correggere il report per far tornare un numero: se non torna, scrivi la causa.
- Non cambiare le formule dei KPI né le pagine del report.
- Non scrivere password nel file e non aprire indirizzi nel firewall di Azure senza il sì di Firas.

## Dati

Legge le viste `kpi` dal database di Azure con `ruolo_analisi`: nessun dato personale.

## Consegna

- **Ramo:** `m9-t11-report-power-bi-aggiornato-dopo-la-pulizia`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il report Power BI mostra i numeri senza i contratti di prova e si apre sul confronto 2024–2025`
- **Pull request:** titolo `M9 - T11 Report Power BI aggiornato dopo la pulizia`. Nel testo scrivi l'ora dell'aggiornamento e i valori letti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T11** …` e aggiungi in fondo alla riga `· fatto il 3/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
