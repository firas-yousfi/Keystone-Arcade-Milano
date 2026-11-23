# M6 - T3 · Report picco e costo per contatto

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | martedì 24/11 |
| **Ramo** | `m6-t3-report-picco-e-costo-per-contatto` |
| **Dipende da** | M2 - T12, M2 - T13, M6 - T2 |
| **Sblocca** | M6 - T4 |

## Obiettivo

Aggiungere al report il picco di presenza per padiglione e il costo per contatto e il costo per visita per stand, con «nessun dato» dove manca.

## Contesto

- Power BI legge solo le viste dello schema `kpi`, mai le tabelle. La definizione di ogni KPI è nella vista (una sola), non nel report (decisioni §3, principio 2).
- Brief p. 8: «a che ora i padiglioni sono più pieni?». I varchi registrano solo ingressi: le presenze sono una stima con una permanenza media (decisione di M2 - T5). Il picco del 2025 a 4 ore è circa 19.200, sabato 20/12 verso le 13:30 (P1 circa 13.400, P2 circa 3.900, P3 circa 1.900). Il picco di persone entrate in un'ora è 7.544, sabato 20/12 alle 10.
- Costo per contatto (risposta C4 del cliente, 5/11): contatto = lead con e-mail utilizzabile, costo = importo del contratto dello stand; si mostra anche il costo per visita (18,90 €: la riga da 912 scansioni è il test del dispositivo e il cliente chiede di escluderla; con quella riga sarebbero 18,43 €). Gli stand venduti senza dati (26 su 110) sono «nessun dato», mai zero.
- La permanenza è un parametro del database (`kpi.parametro`): il report non la cambia. Mostra la permanenza di default; se la vista espone più valori (2, 3, 4, 5 ore), un selettore.
- Il file `.pbix` è un file binario che non si unisce: lo modifica solo Albert e lo consegna a ogni pull request, una alla volta.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Costo per contatto: il cliente chiama contatto un lead con e-mail e chiede di mostrare **entrambi** i numeri, costo per contatto e costo per visita. Sui 84 stand con dati: 400,56 € per contatto utilizzabile (1.666 persone: consenso `SI`, non minorenni, una per e-mail) e 18,90 € per visita (la riga da 912 scansioni è il test del dispositivo e il cliente chiede di escluderla; con quella riga sarebbero 18,43 €). Per gli stand senza dati i due indicatori restano vuoti, mai zero. Il picco in persone è stato ricalcolato con la regola nuova delle presenze (ogni lettura valida è una persona).
- **Novità del 16/11 (scelta del team e di Firas, `docs/decisioni/2026-11-16-contatti-2025.md`).** Un contatto è **una riga di `pulito.contatto`**, cioè un lead con consenso e non minorenne, senza e-mail; il report lo legge dalla vista `kpi.costo_per_contatto` di M2 - T13.
  - **Per stand.** Il costo per contatto si calcola sulle righe dello stand: **1.684** in tutto.
  - **Totale della fiera.** **400,56 €**, sulle **1.666** persone diverse.
  - **Costo per visita.** Resta com'è (18,90 €).
  - **Cosa è superato.** Il passo 4 («una visita, non un'email») e la riga «Non usare i contatti con email del 2025» in «Cosa NON fare»: nella pagina, contatto = lead utilizzabile lasciato allo stand, e nessuna e-mail arriva al report.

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

- Picco a 4 ore circa 19.200 sabato 20/12 verso le 13:30 (P1 circa 13.400, P2 circa 3.900, P3 circa 1.900); picco di persone entrate in un'ora 7.544 alle 10.
- Costo per contatto utilizzabile (400,56 €) e costo per visita (18,90 €) del 2025 uguali ai valori delle viste di M2 - T13; 26 stand con «nessun dato» e nessuno con zero.
- La permanenza usata è scritta nella pagina.
- Ogni numero è uguale a quello della vista SQL.
- Il file `docs/lavoro-svolto/M6/report-power-bi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m6-t3-report-picco-e-costo-per-contatto` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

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
