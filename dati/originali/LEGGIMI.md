# Dati originali del cliente

Qui ci sono i file di dati consegnati dal cliente, Factory Studios, così come sono, con gli errori dei dati
veri. Nomi, email e contatti sono inventati ma si trattano come dati personali: il repository è privato.
La copia di riferimento è quella dei file consegnati che Firas tiene fuori dal progetto.

## Qui dentro non si modifica niente

Non si correggono a mano, non si rinominano, non si cancellano e non si aprono per risalvarli con Excel o altri
programmi: i byte cambiano anche se i dati restano uguali. Se un dato è sbagliato lo si tratta nel sistema, con
regole e script che si possono rilanciare (vedi `AGENTS.md`, sezione «I dati»). In questa cartella ci sono solo
i sette file di dati, `SHA256SUMS.txt` e questo file.

## Come si controlla

```
cd dati/originali
sha256sum -c SHA256SUMS.txt
```

Deve dire `OK` per tutti e sette i file. Se uno dice `FAILED`, quel file non è più quello del cliente: non
correggerlo, ripristinalo dall'originale. Se il problema compare solo su un computer nuovo, controlla che
`.gitattributes` abbia la riga `dati/originali/** -text` (serve perché Git non cambi i fine riga).

In `SHA256SUMS.txt` il nome di ogni file è preceduto da un `*`: è il modo standard di `sha256sum` per dire che
il file è letto byte per byte. Va lasciato, perché due file hanno i fine riga CRLF e una lettura «di testo»
li altererebbe.

## I file CSV

Tutti in UTF-8, senza BOM. Le righe di dati sono senza l'intestazione.

| File | Cosa contiene | Separatore | Fine riga | Righe di dati | Colonne |
|---|---|---|---|---|---|
| `biglietteria_2024.csv` | Biglietti venduti nel 2024 | `;` | LF | 35.719 | 11 |
| `biglietteria_2025.csv` | Biglietti venduti nel 2025 | `;` | LF | 42.556 | 11 |
| `tornelli_2024.csv` | Passaggi ai varchi nel 2024 | `;` | CRLF | 46.824 | 5 |
| `tornelli_2025.csv` | Passaggi ai varchi nel 2025 | `,` | CRLF | 55.992 | 4 |
| `visite_stand_2025.csv` | Scansioni ai singoli stand nel 2025 | `,` | LF | 2.451 | 4 |
| `contatti_stand_2025.csv` | Contatti raccolti agli stand nel 2025 (storico) | `,` | LF | 1.707 | 9 |

Intestazioni, come stanno nei file:

- `biglietteria_2024.csv` e `biglietteria_2025.csv`: `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`,
  `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`, `Fascia eta titolare`, `Provincia`, `Codice sconto`.
- `tornelli_2024.csv`: `data`, `ora`, `varco`, `codice`, `esito`.
- `tornelli_2025.csv`: `timestamp_utc`, `ticket_code`, `gate_id`, `result`.
- `visite_stand_2025.csv`: `codice_stand`, `data`, `ora`, `scansioni`.
- `contatti_stand_2025.csv`: `id_contatto`, `codice_stand`, `id_espositore`, `timestamp`, `email`,
  `fascia_eta`, `provincia`, `consenso_marketing`, `interesse`.

`contatti_stand_2025.csv` è storico: non si carica finché Firas non decide.

## Il file Excel

`ARCADE_Commerciale.xlsx` ha sei fogli. Le righe di dati sono senza l'intestazione.

| Foglio | Cosa contiene | Righe di dati | Colonne |
|---|---|---|---|
| `LEGGIMI` | Descrive gli altri fogli | 5 | `Foglio`, `Contenuto` |
| `Espositori` | Anagrafica delle aziende che hanno esposto almeno una volta o sono in trattativa | 135 | `id_espositore`, `ragione_sociale`, `partita_iva`, `settore`, `citta`, `referente`, `email_referente` |
| `Planimetria` | Stand disponibili, per padiglione | 130 | `codice_stand`, `padiglione`, `nome_padiglione`, `mq`, `posizione`, `attivo_dal` |
| `Listino_2026` | Listino in vigore per l'edizione 2026 | 20 | `codice`, `voce`, `unita`, `prezzo_unitario_eur`, `disponibilita`, `note` |
| `Contratti` | Contratti firmati 2024 e 2025, con scadenze e date di pagamento | 198 | `id_contratto`, `edizione`, `id_espositore`, `ragione_sociale`, `partita_iva`, `codice_stand`, `data_firma`, `imponibile_listino_eur`, `sconto_pct`, `imponibile_eur`, `acconto_scadenza`, `acconto_pagato_il`, `saldo_scadenza`, `saldo_pagato_il`, `rinnovo` |
| `Righe_contratto` | Righe di ciascun contratto (area, maggiorazioni, extra, sponsorizzazioni) | 950 | `id_contratto`, `riga`, `codice_voce`, `descrizione`, `quantita`, `prezzo_unitario_eur`, `importo_eur` |
