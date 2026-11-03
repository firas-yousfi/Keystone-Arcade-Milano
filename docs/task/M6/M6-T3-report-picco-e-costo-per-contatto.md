# M6 - T3 · Report picco e costo per contatto

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Spinu Buche |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | martedì 24/11 |
| **Ramo** | `m6-t3-report-picco-e-costo-per-contatto` |
| **Dipende da** | M2 - T12, M2 - T13, M6 - T2 |
| **Sblocca** | M6 - T4 |

## Obiettivo

Aggiungere al report il picco di presenza per padiglione e il costo per contatto per stand, con «nessun dato» dove manca.

## Contesto

- Power BI legge solo le viste dello schema `kpi`, mai le tabelle. La definizione di ogni KPI è nella vista (una sola), non nel report (decisioni §3, principio 2).
- Brief p. 8: «a che ora i padiglioni sono più pieni?». I varchi registrano solo ingressi: le presenze sono una stima con una permanenza media (decisione di M2 - T5). Il picco del 2025 a 4 ore è circa 20.000, sabato 20/12 verso le 13:30 (P1 circa 13.900, P2 circa 4.000, P3 circa 2.000). Il picco di persone entrate in un'ora è 8.647, sabato 20/12 alle 10.
- Costo per contatto: contatto = visita allo stand, costo = importo del contratto dello stand (definizione proposta, C4). Il valore mostrato è quello deciso in M1 - T7 (18,43 € con tutte le scansioni o 18,90 € senza la riga da 912). Gli stand venduti senza dati (26 su 110) sono «nessun dato», mai zero.
- La permanenza è un parametro del database (`kpi.parametro`): il report non la cambia. Mostra la permanenza di default; se la vista espone più valori (2, 3, 4, 5 ore), un selettore.
- Il file `.pbix` è un file binario che non si unisce: lo modifica solo Albert e lo consegna a ogni pull request, una alla volta.

**Domande collegate** (testo intero, dall'analisi §11):

- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»
- **C4** (nell'elenco al cliente del mockup: n. 4): «Costo per contatto. Va bene: costo = importo del contratto dello stand, contatto = visita (scansione del QR)?»

## Input

| Cosa | Dove |
|---|---|
| Modello e report | `power-bi/arcade-direzione.pbix` (M6 - T2) |
| Viste | `docs/lavoro-svolto/M2/viste-kpi.md` (M2 - T11 e T13): `kpi.presenze_stimate`, `kpi.picco_presenza`, `kpi.costo_per_contatto` |
| Decisioni | `docs/decisioni/*presenze-permanenza-capienze.md` (M2 - T5) e `*definizioni-dei-kpi.md` (M1 - T7) |

## Cosa produrre

- Le pagine «Picco di presenza» (per giorno e padiglione, con l'ora) e «Costo per contatto» (per stand, con «nessun dato») nel file `.pbix`.
- `docs/lavoro-svolto/M6/report-power-bi.md` aggiornato.

## Passi

1. Crea il ramo `m6-t3-report-picco-e-costo-per-contatto` da `origin/main` e spingilo.
2. Pagina «Picco di presenza»: andamento delle presenze stimate nel giorno per padiglione, il picco con l'ora, la permanenza usata in evidenza.
3. Pagina «Costo per contatto»: per stand, con importo del contratto, visite e costo. Gli stand senza dati mostrano la scritta «nessun dato» in grigio, mai zero.
4. Spiega nella pagina cosa vuol dire «contatto» (una visita, non un'email).
5. Scrivi `docs/lavoro-svolto/M6/report-power-bi.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
6. Controlla i valori con quelli del Contesto e delle viste. Aggiorna il documento. Commit, push e pull request.

## Fatto quando

- Picco a 4 ore circa 20.000 sabato 20/12 verso le 13:30 (P1 circa 13.900, P2 circa 4.000, P3 circa 2.000); picco di persone entrate in un'ora 8.647 alle 10.
- Costo per contatto 2025 uguale al valore deciso in M1 - T7; 26 stand con «nessun dato» e nessuno con zero.
- La permanenza usata è scritta nella pagina.
- Ogni numero è uguale a quello della vista SQL.
- Il file `docs/lavoro-svolto/M6/report-power-bi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** controlla il picco e il costo per contatto contro le viste, e conta gli stand «nessun dato» (26).

## Cosa NON fare

- Non scrivere zero per gli stand senza dati.
- Non cambiare la permanenza dal report.
- Non usare i contatti con email del 2025.

## Dati

Pulito. Il report legge le viste. Anomalie da rispettare (analisi §9.3): riga da 912 scansioni in quarantena; 26 stand senza dati; due formati dei tornelli già unificati

## Consegna

- **Ramo:** `m6-t3-report-picco-e-costo-per-contatto`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il report mostra il picco di presenza per padiglione e il costo per contatto con «nessun dato» dove manca`
- **Pull request:** titolo `M6 - T3 Report picco e costo per contatto`. Nel testo scrivi il confronto con le viste e come hai mostrato gli stand senza dati.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M6 - T3** …` e aggiungi in fondo alla riga `· fatto il 24/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
