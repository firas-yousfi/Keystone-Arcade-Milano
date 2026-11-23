# M6 - T4 · Report completo con il 2026

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m6-t4-report-completo-con-il-2026` |
| **Dipende da** | M2 - T9, M2 - T16, M4 - T3, M6 - T3 |
| **Sblocca** | M8 - T4, M8 - T8 |

## Obiettivo

Completare il report con il 2026: contratti 2026 venduti, le tre edizioni a confronto e i rinnovi.

## Contesto

- Power BI legge solo le viste dello schema `kpi`, mai le tabelle. La definizione di ogni KPI è nella vista (una sola), non nel report (decisioni §3, principio 2).
- Il 2026 ha il listino e la planimetria; i contratti 2026 nascono con le vendite dal 12/11 (M4 - T3). Il report li mostra man mano che entrano nel database.
- Rinnovi (brief p. 8: «quali espositori tornano e quali perdiamo»): nel 2025 sono tornati 70 espositori su 88 (79,5%); i 18 persi valevano 131.210 € nel 2024; i 40 nuovi 195.684 € (analisi §3). Per il 2026 la regola di rinnovo (2026 o 2027, prelazione) dipende da C6.
- **Vista dei rinnovi.** La scrive M2 - T16 (20/11, decisione del 2/11): leggi i rinnovi da `kpi.rinnovi`. Se a quella data non c'è, non calcolarli in Power BI: scrivilo nel documento e avvisa il team e Vincenzo.
- Il 2026 ha lo stesso numero di stand del 2025 (130): P1 e P3 quasi saturi, spazio solo in P2 (analisi §9.5).
- Il file `.pbix` è un file binario che non si unisce: lo modifica solo Albert e lo consegna a ogni pull request, una alla volta.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il rinnovo riguarda l'edizione **2027**; la prelazione per il 2027 vale con la stessa regola, sugli espositori 2026, con la scadenza come parametro (risposta C6 del cliente). Contratti 2026: nessuno consegnato dal cliente; l'unico è quello venduto nella demo del SAL 2.
- **Novità del 21/11 per Albert.** (1) «L'unico contratto 2026 è quello venduto nella demo del SAL 2»: non c'è più (cancellato il 18/11). Dalla sera del 21/11 i contratti 2026 sono zero (i quattro di prova sono stati cancellati): il report 2026 mostra solo quelli che entrano con le prove e con la demo. (2) `kpi.saturazione` e `kpi.ricavo_per_mq` contano come venduto ogni contratto non annullato, anche un preventivo non firmato o scaduto da 30 giorni, mentre l'API e l'app contano solo i firmati: sul 2024 e sul 2025 nessuna differenza (sono tutti firmati), sul 2026 sì. Firas ha deciso il 21/11 (`docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`) di contare solo i contratti `firmato`: la migrazione `db/migrazioni/V018__kpi_solo_contratti_firmati.sql` va applicata anche sul database di Azure (Andrea Asselle o Vincenzo, da Cloud Shell). **Aggiornamento del 23/11:** V018 è applicata sul database di Azure dal 21/11 sera (`docs/lavoro-svolto/M4/acconti-e-saldi.md`, «V018 sul database di Azure»; Alessio la ricontrolla il 24/11, nota in M8 - T8): il 2026 conta solo i firmati. «I contratti 2026 sono zero» non vale più: sul database di Azure ci sono i due contratti dimostrativi firmati `C2026-9001` e `C2026-9002` di M8 - T11 (1.000 € ciascuno, 12 e 16 m², visite `simulatore` del 18–20/12/2026). Il report 2026 li mostra: scrivi nel documento che sono dimostrativi, per non farli passare per vendite vere.

**Domande collegate** (testo intero, dall'analisi §11):

- **C6** (nell'elenco al cliente del mockup: n. 6): «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?»

## Input

| Cosa | Dove |
|---|---|
| Modello e report | `power-bi/arcade-direzione.pbix` (M6 - T3) |
| Contratti 2026 | viste del commerciale (M2 - T9) alimentate da M4 - T3 e dalle vendite successive |
| Rinnovi | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §3 e §8.3; risposta C6 in `docs/decisioni/*esito-sal1.md` |

## Cosa produrre

- Le pagine «Contratti 2026», «Tre edizioni» e «Rinnovi» nel file `.pbix`.
- `docs/lavoro-svolto/M6/report-power-bi.md` aggiornato.

## Passi

1. Crea il ramo `m6-t4-report-completo-con-il-2026` da `origin/main` e spingilo.
2. Pagina «Contratti 2026»: stand venduti, metri quadri, imponibile, per padiglione, e saturazione 2026.
3. Pagina «Tre edizioni»: 2024, 2025 e 2026 a confronto sugli stessi indicatori.
4. Pagina «Rinnovi»: espositori tornati, persi (con il valore) e nuovi, 2024→2025 e (se i dati ci sono) 2025→2026.
5. Se la vista dei rinnovi manca, scrivilo nel documento e avvisa il team e Alessio; non calcolare i rinnovi nel report.
6. Scrivi `docs/lavoro-svolto/M6/report-power-bi.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Controlla: 70 su 88 (79,5%), 18 persi per 131.210 €, 40 nuovi per 195.684 €. Aggiorna il documento. Commit, push e pull request.

## Fatto quando

- I contratti 2026 firmati finora compaiono nel report.
- Rinnovi 2024→2025: 70 su 88 (79,5%); persi 18 per 131.210 €; nuovi 40 per 195.684 €.
- Le tre edizioni sono confrontate sugli stessi indicatori e i numeri sono uguali a quelli delle viste.
- Se manca una vista, il documento lo dice con chi è stato avvisato.
- Il file `docs/lavoro-svolto/M6/report-power-bi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m6-t4-report-completo-con-il-2026` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** confronta ogni numero con le viste SQL; controlla che il contratto 2026 del SAL 2 compaia.

## Cosa NON fare

- Non calcolare i rinnovi nel report se la vista manca.
- Non mostrare dati personali degli espositori.
- Non cambiare la regola del rinnovo: è quella del cliente (5/11).

## Dati

Pulito. Il report legge le viste. Anomalie da rispettare: aggancio dei contratti 2024 (M2 - T8), pagamenti anomali in quarantena

## Consegna

- **Ramo:** `m6-t4-report-completo-con-il-2026`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il report completo mostra il 2026, le tre edizioni e i rinnovi`
- **Pull request:** titolo `M6 - T4 Report completo con il 2026`. Nel testo scrivi cosa hai potuto mostrare, i buchi segnalati e i confronti con le viste.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M6 - T4** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
