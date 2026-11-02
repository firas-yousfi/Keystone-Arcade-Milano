# M2 - T2 · Bozza tabelle commerciali

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m2-t2-bozza-tabelle-commerciali` |
| **Dipende da** | M1 - T1 |
| **Sblocca** | M2 - T3, M2 - T8, M2 - T9 |

## Obiettivo

Scrivere la bozza delle tabelle del processo di vendita: espositore, stand, voce di listino, contratto, righe di contratto, pagamenti e prelazione. Le sponsorizzazioni non hanno una tabella: sono righe di contratto con codice `SP-…`. Le conosce chi vende gli stand: il BID le trasforma in schema.

## Contesto

- **Prima di cominciare, una cosa che non riguarda le tabelle** (decisione del 2/11): l'API gira su Azure e l'abbonamento Azure lo apre il team BAD. **Chi lo apre lo sceglie Andrea Asselle**, Azure for Students (per la pagina, studenti universitari a tempo pieno) oppure un account gratuito: vedi `docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md`. Serve prima che Vincenzo pubblichi l'API finta (entro 6/11): senza abbonamento non si può pubblicare. Di' a Firas e a Vincenzo chi hai scelto. Ore e data di questa task non cambiano.
- Il processo di vendita lo conoscono il BAD 1 e il BAD 2: per questo le tabelle commerciali le abbozzano loro (decisioni §4.4). Il BID le trasforma in SQL in M2 - T3.
- Regole che i dati rispettano già, da tenere come regole di validità (analisi §9.2): nessuno stand venduto due volte nella stessa edizione; imponibile = imponibile di listino × (1 − sconto); somma delle righe = imponibile di listino; area = metri quadri della planimetria; maggiorazione coerente con la posizione.
- Sponsorizzazioni: nel foglio `Righe_contratto` sono righe con `codice_voce` `SP-…` (32 righe in 29 contratti, quantità sempre 1), richiamate dal listino con lo stesso codice. Non hanno una tabella propria: avrebbe gli stessi campi di `riga_contratto` e M2 - T9 non la carica. Decisione del 2/11/2026 in `docs/decisioni/2026-11-02-sponsorizzazioni-senza-tabella.md`.
- Campi che i fogli non hanno e il sistema sì: chi ha chiuso la vendita (campo sul contratto, non un ruolo), stato del preventivo, approvazione dello sconto oltre il 5%, importo pagato (se il cliente registra gli importi: C8).
- `rinnovo = 1` nei contratti 2025 significa «ha già esposto nel 2024» (70 contratti su 110); per il 2026 non è confermato (C6).

**Domande collegate** (testo intero, dall'analisi §11):

- **C6** (nell'elenco al cliente del mockup: n. 6): «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?»
- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»
- **C11** (nell'elenco al cliente del mockup: n. 12): «Contratti 2024. Mancano id espositore e partita IVA. Esiste una chiave per collegarli all'anagrafica?»

## Input

| Cosa | Dove |
|---|---|
| Fogli commerciali | `dati/originali/ARCADE_Commerciale.xlsx`: `Espositori` (`id_espositore`, `ragione_sociale`, `partita_iva`, `settore`, `citta`, `referente`, `email_referente`), `Planimetria`, `Listino_2026`, `Contratti`, `Righe_contratto` |
| Processo e formule | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1) |
| Regole di validità e pagamenti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §8.2, §9.2; `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §4.4 |

## Cosa produrre

- `docs/lavoro-svolto/M2/tabelle-commerciali.md`: per ogni tabella (`espositore`, `stand`, `voce_listino`, `contratto`, `riga_contratto`, `pagamento`, `prelazione`) lo scopo, le colonne (nome, tipo, obbligatoria, descrizione, colonna del foglio da cui viene o «nuova»), le chiavi, le regole di validità e una riga d'esempio; in più una sezione «Sponsorizzazioni» con la regola sulla disponibilità.

## Passi

1. Crea il ramo `m2-t2-bozza-tabelle-commerciali` da `origin/main` e spingilo.
2. Per ogni foglio scrivi la tabella corrispondente, colonna per colonna, con il tipo (testo, numero, data, importo) e se è obbligatoria.
3. `riga_contratto`: il codice della riga deve essere un codice del listino (`SPAZIO-P1`…`MAGG-ISOLA`…). Nei fogli le righe hanno `SPAZIO` e `MAGG` senza suffisso: scrivi come si ricava il codice del listino (padiglione dello stand; descrizione della maggiorazione), come in M1 - T1.
4. `pagamento`: una riga per acconto e una per saldo, con scadenza, data di pagamento (facoltativa) e importo (se si registra: C8). Le due scadenze non hanno un ordine obbligato: nel 2025 c'è un acconto che scade dopo il saldo (`C2025-0120`) e nel 2026 chi firma dal 4/11 sarà nello stesso caso (C8).
5. Sponsorizzazioni (nessuna tabella): sono righe di `riga_contratto` con codice `SP-…` e la disponibilità sta in `voce_listino` (`SP-STAGE` 1, `SP-TORNEO` 3, `SP-COSPLAY` 1, `SP-BADGE` 1, `SP-SOCIAL` 10, `SP-INDIE` 1). Scrivi la regola che impedisce di vendere più pacchetti della disponibilità: per ogni edizione e per ogni codice `SP-…`, la somma delle quantità nelle righe dei contratti non annullati non supera la disponibilità della voce di listino. Conta la somma delle quantità, non il numero di righe; «non annullati» è un'ASSUNZIONE: un preventivo non ancora firmato tiene occupato il pacchetto. Scrivila come frase che si prova con una query.
6. Scrivi le regole di validità come frasi che si possono provare con una query.
7. Per ogni campo nuovo rispetto ai fogli scrivi il motivo (per esempio «chiusore»: serve a sapere chi ha chiuso la vendita).
8. Scrivi `docs/lavoro-svolto/M2/tabelle-commerciali.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Segna con IN ATTESA le colonne che dipendono da risposte del cliente (C6, C8, C11). Commit, push e pull request.

## Fatto quando

- Le sette tabelle sono descritte con tutte le colonne dei fogli corrispondenti più quelle nuove motivate.
- Le cinque regole di validità dell'analisi §9.2 ci sono tutte, scritte in modo da poterle provare con una query.
- La regola sulla disponibilità delle sponsorizzazioni è scritta in modo da poterla provare con una query.
- Il codice delle righe di contratto è un codice del listino.
- Le colonne in attesa del cliente hanno il marcatore IN ATTESA e il codice della domanda.
- Il file `docs/lavoro-svolto/M2/tabelle-commerciali.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

## Cosa NON fare

- Non scrivere SQL.
- Non cambiare i nomi delle colonne dei fogli senza motivo scritto.
- Non decidere le domande C6, C8, C11: segnale in attesa.
- Non mettere nomi o email reali negli esempi: usa codici (`ESP001`).

## Dati

Grezzo. Lavori in sola lettura sull'xlsx del cliente, senza ripulirlo

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Commerciale | Codici `SPAZIO` e `MAGG` senza padiglione né posizione | La tabella ha un codice del listino: scrivi come si ricava |
| Commerciale | Contratti 2024 senza `id_espositore` e `partita_iva` (88 su 88) | Ammetti il collegamento mancante nel grezzo; l'aggancio è M2 - T8 |
| Commerciale | Date come numeri seriali Excel | Le colonne data sono di tipo data |
| Commerciale | 8 acconti e 8 saldi senza data di pagamento; 2 acconti pagati dopo il saldo | La data di pagamento è facoltativa; le righe anomale vanno in quarantena (M2 - T9) |

## Consegna

- **Ramo:** `m2-t2-bozza-tabelle-commerciali`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le tabelle del processo di vendita sono descritte da chi lo conosce, pronte per lo schema`
- **Pull request:** titolo `M2 - T2 Bozza tabelle commerciali`. Nel testo scrivi i campi nuovi rispetto ai fogli e perché.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T2** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
