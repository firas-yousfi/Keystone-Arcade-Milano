# M8 - T10 · Copione della demo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | giovedì 3/12 |
| **Ramo** | `m8-t10-copione-della-demo` |
| **Dipende da** | M8 - T3, M8 - T6, M8 - T7, M8 - T8 |
| **Sblocca** | nessuna |

## Obiettivo

Scrivere il copione della demo del 4/12: tre fasi in 15 minuti, chi parla, cosa si clicca, quali numeri compaiono, e un piano B senza rete.

## Contesto

- La presentazione finale del 4/12 è con il cliente presente e una demo dal vivo che copre le tre fasi: prima (vendita di uno stand, dal preventivo al contratto), durante (affluenza e visite agli stand in tempo reale), dopo (riepilogo all'espositore, confronto fra edizioni, rinnovo) (commessa p. 3 e p. 4).
- La demo precede l'edizione (18–20/12): per il «durante» si usa il simulatore sui dati del 2025.
- Il cliente valuta un prodotto che dovrà usare, non un esercizio: sistema end-to-end, numeri che tornano, anomalie gestite, isolamento degli espositori, minori tutelati, qualità del codice e collaborazione tra i team (commessa p. 4). Il copione deve far vedere questi punti.
- Piano B senza rete: se manca la rete o un servizio, la demo continua con quello che gira in locale (database, API e pagine) o con registrazioni dello schermo fatte nelle prove.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Nel «prima» l'approvazione si mostra con uno sconto del 15% (il 10% non la richiede). Non promettere il passaporto: il cliente lo valuta come proposta per il futuro e solo se esiste un prototipo si può citare come tale. La fase «dopo» riguarda il 2027.
- **Novità del 21/11 per Babacar.** Le due prove con il cronometro cadono dopo M8 - T6, T7 e T8, che finiscono il 2/12: la prima prova il pomeriggio del 2/12, la seconda la mattina del 3/12, una delle due con il piano B. Se una fase non è pronta, il copione la mostra con le registrazioni dello schermo fatte nelle prove.
- **Novità del 26/11 per Babacar (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Solo fatti nuovi, nessun lavoro in più. Il costo per contatto della fiera 2025 è **396,28 €** (non più 400,56 €). C'è la pagina `gestione.html` (listino, utenti, disdetta, IVA): si può mostrare, se Firas la vuole nella demo. Il cliente ha risposto a tutte le domande il 26/11: il 4/12 restano solo le proposte per il futuro (passaporto; sconti per rinnovo e per più stand).
- **Novità del 28/11 per Babacar (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`). Un fatto nuovo, nessun lavoro in più.** I contratti, i preventivi e le letture creati nelle due prove con il cronometro li toglie Andrea Asselle (Firas il 28/11): quando una prova è finita scrivilo nel gruppo, come per le altre. Non lanciare `npm run demo -- --togli`.
- **Novità del 29/11 per Babacar. Un fatto nuovo, nessun lavoro in più.** Il simulatore, nelle due prove con il cronometro e il 4/12, lo lancia e lo azzera Vincenzo (Firas il 29/11): nella preparazione del copione scrivi quando deve farlo partire.

## Input

| Cosa | Dove |
|---|---|
| Prove | `docs/lavoro-svolto/M8/prova-prima.md`, `prova-durante.md`, `prova-dopo.md` e `prova-isolamento-e-minori.md`, `riconciliazione-numeri.md` |
| Criteri | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6) |
| Cosa c'è e cosa no | `docs/decisioni/*congelamento-delle-funzioni.md` (M8 - T3) |

## Cosa produrre

- `docs/lavoro-svolto/M8/copione-demo.md`: tabella minuto per minuto `Minuto | Chi parla | Cosa si fa | Cosa si vede | Numero chiave`, la preparazione dei dati, il piano B e le domande probabili con le risposte.

## Passi

1. Crea il ramo `m8-t10-copione-della-demo` da `origin/main` e spingilo.
2. Dividi i 15 minuti: prima 5, durante 5, dopo 4, chiusura 1. Scrivi chi parla (i nomi li decidi con Firas e Andrea Asselle).
3. Per ogni minuto scrivi cosa si clicca e il numero che il pubblico deve vedere (per esempio 30.704,40 €, circa 19.200 alle 13:30, 1.005 visite di `P1-A12`, 70 su 88). Il simulatore a 5× impiega circa 54 minuti da 09:30 a 14:00: fallo partire prima della demo, così al «durante» il cruscotto è già alle 13:30.
4. Scrivi la preparazione: stato del database, simulatore da lanciare, utenti da avere pronti, flusso dell'allerta da accendere.
5. Scrivi il piano B senza rete: cosa gira in locale e quali registrazioni dello schermo si mostrano.
6. Aggiungi le dieci domande più probabili del cliente e del docente con la risposta (strada A, licenze, minori, perché la pagina di scansione è del BID…).
7. Scrivi `docs/lavoro-svolto/M8/copione-demo.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Fai due prove complete con il cronometro e scrivi i tempi. Commit, push e pull request.

## Fatto quando

- Il copione ha tre fasi, 15 minuti, chi parla e cosa si vede minuto per minuto.
- Due prove con il cronometro entro i 15 minuti (tempi scritti).
- C'è il piano B senza rete e almeno dieci domande probabili con risposta.
- Ogni numero del copione coincide con quello della prova relativa.
- Il file `docs/lavoro-svolto/M8/copione-demo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t10-copione-della-demo` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** esegui la demo seguendo il copione due volte con il cronometro, anche una volta in modalità piano B, e scrivi i tempi.

## Cosa NON fare

- Non mostrare dati personali veri.
- Non promettere funzioni non fatte (le proposte non approvate).
- Non scrivere un copione che dipende da un servizio senza il piano B.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t10-copione-della-demo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La demo del 4 dicembre ha un copione di 15 minuti con il piano B senza rete`
- **Pull request:** titolo `M8 - T10 Copione della demo`. Nel testo scrivi i tempi delle prove, il piano B e le domande previste.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T10** …` e aggiungi in fondo alla riga `· fatto il 3/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
