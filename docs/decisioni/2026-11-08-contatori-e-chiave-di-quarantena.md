# Contatori delle regole e chiave della quarantena: la migrazione V009

Deciso l'8/11/2026 da Firas Yousfi, mentre si scriveva l'adattatore della biglietteria (M2 - T6). Stato: `[DECISO]`: Firas ha detto di sì («Sì, V009») alla proposta qui sotto. Lo schema v1 era congelato dal 6/11 e si cambia solo con una migrazione nuova e il suo sì (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`, §3): questa nota è il motivo scritto di quel sì.

## 1. Cosa è emerso

Scrivendo M2 - T6 sono comparse due cose che lo schema v1 (V001–V008) non permette.

1. **Non c'è dove scrivere i contatori delle regole.** M2 - T6 chiede «per ogni regola, un contatore (righe viste, corrette, in quarantena) nelle tabelle di qualità», e M2 - T16 scrive: «ogni adattatore scrive nelle tabelle di qualità, per ogni regola, righe viste, corrette e in quarantena; il rapporto le somma». Lo schema ha solo `qualita.regola`, che è l'elenco delle regole, non i loro conteggi.
2. **La chiave unica della quarantena non distingue i file.** `quarantena.riga_quarantena` aveva `UNIQUE (tabella_grezza, riga_grezza, parte, codice_regola)`. `grezzo.biglietteria` tiene due file (2024 e 2025) con gli stessi numeri di riga: la riga 5 del 2024 e la riga 5 del 2025, in quarantena per la stessa regola, si scontrano. Provato: con la chiave vecchia il secondo inserimento dà «duplicate key value violates unique constraint». Oggi le righe in quarantena della biglietteria sono zero, ma M2 - T6 deve mandarcele quando serve, e il 2026 arriverà con un file nuovo ogni sera.

## 2. Cosa si fa (V009)

| # | Dove | Cosa |
|---|---|---|
| 1 | `qualita.conteggio_regola` | Tabella nuova: `fonte`, `codice_regola` (chiave primaria insieme; `codice_regola` è chiave esterna verso `qualita.regola`), `righe_viste`, `righe_corrette`, `righe_in_quarantena`, `calcolato_il`. Vincoli: nessun numero negativo e `corrette + in_quarantena ≤ viste`. L'API la legge |
| 2 | `quarantena.riga_quarantena` | La chiave unica comprende `fonte`: `UNIQUE NULLS NOT DISTINCT (fonte, tabella_grezza, riga_grezza, parte, codice_regola)`. Il nome passa da `uq_riga_quarantena_riga_parte_regola` a `uq_riga_quarantena_fonte_riga_parte_regola` |

La `fonte` è il file senza estensione con l'anno, come già per i tornelli e le visite (`tornelli_2025`, `visite_stand_2025`): quindi `biglietteria_2024` e `biglietteria_2025`.

## 3. Alternative scartate

- **Nessuna migrazione, contatori solo nel documento.** Il rapporto di M2 - T16 non avrebbe i contatori e dovrebbe rifare i conti con la logica di ogni adattatore. Scartata.
- **Una tabella del grezzo per anno** (`grezzo.biglietteria_2024` e `_2025`). Sistema la quarantena ma cambia nomi che la task e il dizionario già usano e rompe «le due biglietterie hanno le stesse 11 colonne» (V002). Scartata.
- **Una colonna `file_origine` nella quarantena.** Dice la stessa cosa di `fonte`, che c'è già, con una colonna in più. Scartata.

## 4. Cosa cambia per gli altri

- **La query di prova della task** (`WHERE fonte = 'biglietteria'`) diventa `WHERE fonte LIKE 'biglietteria\_%'`. Lo stesso vale per i nomi delle tabelle: la task scrive `quarantena.riga`, la tabella vera è `quarantena.riga_quarantena`.
- **M2 - T7, T9, T12** (gli altri adattatori) scrivono la quarantena come prima; per i contatori usano `qualita.conteggio_regola` con la loro `fonte`. La chiave unica più larga non toglie niente a loro.
- **M2 - T10** (regole e quarantena) e **M2 - T16** (rapporto) leggono i contatori da qui. M2 - T16 si scrive una vista `qualita.rapporto` che li somma per fonte.
- **M3 - T8 e M4 - T6** (l'API e la coda delle anomalie) non cambiano: l'anomalia si identifica con `id`.
- **Il numero di migrazione.** M2 - T16 pensa a una migrazione per `kpi.rinnovi` «`V008__vista_rinnovi.sql` o il numero successivo»: il numero successivo ora è `V010`.

## 5. Come è provato

- `db/prove/schema-uguale.sh`: il database ricreato da zero due volte con V001–V009 ha lo stesso schema.
- `db/prove/vincoli.sql`: i casi nuovi (la stessa riga con un'altra fonte riesce, con la stessa fonte no; il contatore con numeri negativi o `corrette + in_quarantena > viste` è rifiutato; chiave primaria e chiave esterna; l'API legge i contatori e non li scrive, `ruolo_analisi` non li legge).
- Rimessa la chiave vecchia in una transazione annullata, la riga 5 del 2025 si scontra con la riga 5 del 2024 (il difetto c'è davvero).
- Dizionario dati e diagramma sono aggiornati nella stessa pull request (regola del congelamento, §3).
