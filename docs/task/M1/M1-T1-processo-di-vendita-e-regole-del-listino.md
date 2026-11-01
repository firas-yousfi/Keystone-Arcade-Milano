# M1 - T1 · Processo di vendita e regole del listino

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | martedì 3/11 |
| **Ramo** | `m1-t1-processo-di-vendita-e-regole-del-listino` |
| **Dipende da** | M0 - T1, M0 - T2 |
| **Sblocca** | M1 - T5, M1 - T6, M2 - T2, M3 - T9, M4 - T1, M4 - T2 |

## Obiettivo

Descrivere in un documento come si vende uno stand (preventivo, contratto, acconto, saldo, rinnovo) con le regole di prezzo del listino 2026 scritte in modo che si possano programmare. È la base di M2 - T2, M3 - T9, M4 e M5.

## Contesto

- Il cliente chiede di vendere «dal preventivo al contratto, fino all'incasso e al rinnovo» (brief p. 6). È la fase «prima» della commessa (p. 2).
- Le regole stanno nel foglio `Listino_2026` dell'xlsx. Non vanno inventate: se un dato manca, è una domanda al cliente.
- I contratti scrivono `SPAZIO` e `MAGG` senza suffisso; il listino ha `SPAZIO-P1`, `SPAZIO-P2`, `SPAZIO-P3` e `MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`. Il processo deve dire come si passa dagli uni agli altri (padiglione dello stand; descrizione «Maggiorazione angolo/penisola/isola»).
- L'approvazione dei preventivi non è il cuore della richiesta (parere del docente): si semplifica (analisi §4.1 n. 11). Schema proposto (analisi §8.1, PROPOSTA AL CLIENTE): fino al 5% nessuna approvazione; oltre il 5% e fino al 20% un solo approvatore con commento; oltre il 20% non ammesso.
- Acconto: il listino dice «alla firma» (`COND-ACCONTO`, 30%), nei contratti la scadenza è sempre firma + 15 giorni (IN ATTESA, C8). Saldo: 30 giorni prima dell'apertura. Solleciti: promemoria 3 giorni prima della scadenza e sollecito il giorno dopo (ASSUNZIONE, analisi §8.2).
- **Firma tardiva e data limite delle vendite (aggiunta del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Con apertura il 18/12 (C3, da confermare) il saldo 2026 scade il 18/11: chi firma dal 4/11 ha l'acconto (firma + 15 giorni) dopo il saldo, e il contratto del SAL 2 (13/11) è già in questo caso. Nei dati succede una volta, nel 2025 (`C2025-0120`: firma 6/11, acconto che scade il 21/11, saldo il 19/11). L'ultima firma è arrivata 20 giorni prima del saldo nel 2024 e 13 nel 2025. Scrivi nel processo la regola provvisoria, **IN ATTESA (C8)**: la scadenza dell'acconto è firma + 15 giorni ma mai dopo quella del saldo; dopo una data limite delle vendite non si firma più. La data limite è un parametro dell'edizione e si scrive come formula: scadenza del saldo − 15 giorni, che per il 2026 dà il 3/11, come esempio e non come data decisa. Nel 2026 il parametro resta vuoto finché il cliente non risponde a C8, altrimenti il contratto del SAL 2 (13/11) prende l'errore 409 (correzione del 1/11 al posto del 5/11 proposto il 31/10: `docs/decisioni/2026-11-01-correzione-data-limite-saldi-e-approvazione.md`).
- Prelazione: «fino al 31 marzo 2026 sullo stesso stand» (`COND-PRELAZ`): è già passata. Il rinnovo riguarda il 2026 o il 2027? (C6).

**Domande collegate** (testo intero, dall'analisi §11):

- **C6** (nell'elenco al cliente del mockup: n. 6): «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?»
- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»
- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»

## Input

| Cosa | Dove |
|---|---|
| Listino | `dati/originali/ARCADE_Commerciale.xlsx`, foglio `Listino_2026`: `codice`, `voce`, `unita`, `prezzo_unitario_eur`, `disponibilita`, `note` (20 righe) |
| Stand | foglio `Planimetria`: `codice_stand`, `padiglione`, `nome_padiglione`, `mq`, `posizione`, `attivo_dal` (130 stand) |
| Contratti | fogli `Contratti` (`id_contratto`, `edizione`, `id_espositore`, `ragione_sociale`, `partita_iva`, `codice_stand`, `data_firma`, `imponibile_listino_eur`, `sconto_pct`, `imponibile_eur`, `acconto_scadenza`, `acconto_pagato_il`, `saldo_scadenza`, `saldo_pagato_il`, `rinnovo`) e `Righe_contratto` (`id_contratto`, `riga`, `codice_voce`, `descrizione`, `quantita`, `prezzo_unitario_eur`, `importo_eur`) |
| Regole commerciali e controlli superati | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`, §3 (regole nel `Listino_2026`), §8 (sconti, acconto, saldo, prelazione), §9.2 |
| Cosa chiede il cliente | `docs/cliente/2026-10-16-brief-cliente.pdf` p. 6; `docs/cliente/2026-07-15-commessa-its.pdf` p. 2 |

## Cosa produrre

- `docs/lavoro-svolto/M1/processo-di-vendita.md`, in Markdown, con sette parti: (1) schema del processo (Mermaid) con chi fa cosa; (2) stati di uno stand e di un contratto; (3) regole di calcolo del preventivo con formula e tre esempi svolti; (4) tabella di corrispondenza fra codici dei contratti e del listino; (5) pagamenti (acconto, saldo, solleciti); (6) prelazione e rinnovo; (7) punti aperti con la domanda per esteso.

## Passi

1. Crea il ramo `m1-t1-processo-di-vendita-e-regole-del-listino` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Leggi per intero `Listino_2026` e i fogli `Planimetria`, `Contratti`, `Righe_contratto`. Capisci ogni colonna prima di scrivere.
3. Scrivi il processo a passi numerati: chi fa cosa (ufficio commerciale, approvatore, direzione) e cosa cambia nello stato dello stand e del contratto. Gli stati sono una tua proposta: marcali ASSUNZIONE.
4. Scrivi la formula del preventivo: area = `mq` × prezzo del padiglione (`SPAZIO-P1`/`P2`/`P3`); maggiorazione = area × percentuale della posizione (`angolo` 10%, `penisola` 15%, `isola` 25%, `linea` nessuna) **sul solo costo dell'area**; extra come da listino (l'arredo base è 25 € al m²); sponsorizzazioni con la loro disponibilità; totale a listino; imponibile = totale a listino × (1 − `sconto_pct`).
5. Tre esempi svolti con stand veri: `P1-A01` (36 m², linea), `P1-A07` (144 m², angolo), `P2-A03` (96 m², penisola). I valori di controllo sono nel «Fatto quando».
6. Controlla la formula su due contratti 2025 veri (uno con `MAGG`, uno senza): area, maggiorazione, extra e `imponibile_listino_eur` devono tornare. Nei contratti passati i prezzi dell'area sono quelli di allora (2025: 180, 160, 120 €/m²), non quelli del listino 2026. Scrivi id e valori nel documento.
7. Scrivi la tabella di corrispondenza dei codici: `SPAZIO` + padiglione dello stand → `SPAZIO-P1`/`P2`/`P3`; `MAGG` + descrizione → `MAGG-ANGOLO`/`MAGG-PENISOLA`/`MAGG-ISOLA`. Controlla che tutti i 14 codici distinti di `Righe_contratto` (`SPAZIO`, `MAGG`, `EX-EL3`, `EX-EL6`, `EX-FIBRA`, `EX-ARR`, `EX-PASS`, `EX-PARK`, `SP-STAGE`, `SP-TORNEO`, `SP-COSPLAY`, `SP-BADGE`, `SP-SOCIAL`, `SP-INDIE`) abbiano un codice del listino.
8. Scrivi i pagamenti: acconto 30% e saldo 30 giorni prima dell'apertura, con la formula delle scadenze; i solleciti come ASSUNZIONE. Includi il caso della firma tardiva e la data limite delle vendite (vedi il Contesto).
9. Scrivi i punti aperti (C6, C7, C8) con la domanda per esteso e il marcatore IN ATTESA.
10. Lancia il comando di prova, poi commit, push e pull request.
11. Scrivi `docs/lavoro-svolto/M1/processo-di-vendita.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.

## Fatto quando

- Il documento ha le sette parti.
- I tre esempi tornano: `P1-A01` = 6.840 € (36 × 190); `P1-A07` = 30.096 € (144 × 190 = 27.360 più 10% = 2.736); `P2-A03` = 18.768 € (96 × 170 = 16.320 più 15% = 2.448).
- La formula riproduce `imponibile_listino_eur` di due contratti 2025 (scritti nel documento con id e valori).
- Ognuno dei 14 codici di `Righe_contratto` ha il suo codice del listino nella tabella di corrispondenza.
- Ogni scelta non confermata ha il marcatore PROPOSTA AL CLIENTE, ASSUNZIONE o IN ATTESA.
- Il file `docs/lavoro-svolto/M1/processo-di-vendita.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^## ' docs/lavoro-svolto/M1/processo-di-vendita.md   # almeno 7
grep -c -e '6.840' -e '30.096' -e '18.768' docs/lavoro-svolto/M1/processo-di-vendita.md   # almeno 3
grep -c -E 'SPAZIO-P1|MAGG-ANGOLO' docs/lavoro-svolto/M1/processo-di-vendita.md   # almeno 1
```

## Cosa NON fare

- Non inventare prezzi, percentuali o regole: se manca un dato, scrivi la domanda.
- Non disegnare le schermate di Power Apps (M4) né scrivere Power Fx o SQL.
- Non cambiare il listino: è del cliente.
- Non toccare `dati/originali/`.
- Non scrivere nomi o email di espositori nel documento.

## Dati

Grezzo. Lavori in sola lettura sull'xlsx (`dati/originali/ARCADE_Commerciale.xlsx`), senza ripulirlo. Le date sono numeri seriali Excel (45558 = 23/09/2024: giorni dal 30/12/1899)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Commerciale | Codici `SPAZIO` e `MAGG` nelle righe di contratto, senza padiglione né posizione | Scrivi la regola di corrispondenza con i codici del listino |
| Commerciale | Acconto: scadenza firma + 15 giorni nei dati, «alla firma» nel listino | Segnala come IN ATTESA (C8) |
| Commerciale | Date come numeri seriali Excel | Nel documento scrivi sempre la data leggibile |
| Commerciale | Prezzi dell'area diversi per edizione: 2024 165/150/110, 2025 180/160/120, listino 2026 190/170/125 | Per il 2026 vale il listino; i contratti passati restano ai prezzi di allora |

## Consegna

- **Ramo:** `m1-t1-processo-di-vendita-e-regole-del-listino`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il processo di vendita dello stand è scritto con le regole del listino, pronto da programmare`
- **Pull request:** titolo `M1 - T1 Processo di vendita e regole del listino`. Nel testo scrivi le scelte che hai dovuto fare tu e i punti rimasti in attesa del cliente (C6, C7, C8).
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T1** …` e aggiungi in fondo alla riga `· fatto il 3/11` (la data vera).
