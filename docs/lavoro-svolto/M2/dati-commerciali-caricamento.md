# M2 - T9 · Dati commerciali 2024-26: trasformazione e preparazione caricamento

Autore: Andrea Comin (BAD) · fatto il 10/11/2026 · ramo `m2-t9-dati-commerciali-2024-26-caricati`

## Risultato

Creato `caricamento/commerciale/trasforma-commerciale.mjs`, che legge in sola lettura il file originale e genera i CSV di staging in `caricamento/commerciale/output/`.

Conteggi verificati:
- Espositori: 135
- Stand: 130
- Listino 2026: 20
- Contratti 2024-2025: 198
- Righe contratto: 950
- Pagamenti puliti: 386
- Pagamenti in quarantena: 10
- Saldi tardivi mantenuti: 25 (11 nel 2024, 14 nel 2025)
- Agganci contratti 2024: 88

Importi imponibili verificati:
- 2024: 706.310,35 EUR
- 2025: 821.730,60 EUR

## File generati

- `espositori.csv`
- `stand.csv`
- `listino.csv`
- `contratti.csv`
- `righe_contratto.csv`
- `pagamenti.csv`
- `quarantena_pagamenti.csv`
- `controllo_saldi_tardivi.csv`
- `agganci_contratti_2024.csv`

## Qualità dei dati

- 8 acconti senza data mentre il saldo risulta pagato: quarantena Q-COM-10.
- 2 acconti pagati dopo il saldo: quarantena Q-COM-12.
- 8 saldi ancora aperti mantenuti nei dati puliti con data di pagamento vuota.
- 25 saldi pagati dopo l'apertura mantenuti nei dati puliti e segnalati nel controllo Q-COM-13.
- Gli 88 agganci 2024 sono presenti: 65 per nome, 14 senza forma giuridica, 6 con prova sul rinnovo 2025, 3 confermati dal cliente.

## Blocchi ancora aperti

1. I codici regola per i 6 agganci `stesso_stand_2025` e i 3 `conferma_cliente` devono essere definiti con Firas. Non sono stati inventati.
2. Il caricamento effettivo nel database non è stato eseguito: nell'ambiente Windows utilizzato non è disponibile un'istanza PostgreSQL. L'installazione di Docker Desktop non è compatibile con la versione attuale di Windows.
3. Restano da completare i controlli SQL previsti dalla sezione 9.2 dell'analisi e la verifica di idempotenza del caricamento.

## Nota

Il file Excel originale in `dati/originali/` non è stato modificato. I CSV sono file di staging e non costituiscono prova di caricamento nel database.
