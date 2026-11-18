# M2 - T16 · Vista dei rinnovi (`kpi.rinnovi`)

Autore: Vincenzo Angellotti (BID) · fatto il 18/11/2026 (entro 20/11) · ramo `m2-t16-rapporto-di-qualita-dei-dati`

La vista dice, per ogni espositore, se fra un'edizione e la successiva è tornato, è stato perso o è nuovo, con il
valore del contratto. Serve al report di M6 - T4 e alla demo (decisione del 2/11,
`docs/decisioni/2026-11-02-correzioni-dopo-la-seconda-analisi.md`, punto 4: è il sì di Firas per questa vista). È in
`db/migrazioni/V013__rapporto_qualita_e_rinnovi.sql`, insieme alle due viste del rapporto di qualità
(`docs/lavoro-svolto/M2/rapporto-qualita.md`). La task diceva `V008__vista_rinnovi.sql` «o il numero successivo»: il
numero libero era V013.

## Definizione

Per ogni coppia di edizioni consecutive **già concluse** (oggi solo 2024 → 2025), ogni espositore con un contratto
firmato in almeno una delle due:

| Stato | Quando | Valore |
|---|---|---|
| `tornato` | ha un contratto nell'edizione precedente e uno in quella dopo | i due contratti |
| `perso` | ha il contratto solo nell'edizione precedente | `valore_precedente_eur` |
| `nuovo` | ha il contratto solo nell'edizione dopo | `valore_eur` |

- **L'espositore dei contratti 2024** viene da `commerciale.contratto` e, se manca, dall'aggancio di M2 - T8
  (`commerciale.aggancio_contratto_2024`). Oggi tutti e 88 i contratti 2024 hanno l'espositore (#170). Un contratto
  senza espositore resterebbe fra i persi.
- **Lo stato dipende dai contratti che ci sono, non dal flag `rinnovo`.** La task dice «tornato (`rinnovo = 1`)» e
  «nuovo con `rinnovo = 0`»: il cliente il 5/11 ha confermato che `rinnovo = 1` vuol dire «ha già esposto
  nell'edizione precedente», e sui dati è vero per tutti (70 su 70). La vista quindi decide lo stato dai contratti e
  confronta il flag in una colonna a parte, `rinnovo_coerente`: se un `rinnovo` è sbagliato si vede, invece di
  spostare in silenzio un espositore da uno stato all'altro.
- **Il valore** è l'imponibile del contratto (`imponibile_eur`, dopo lo sconto). È la colonna che dà i numeri della
  task: sull'imponibile di listino i persi sarebbero 137.114 €. Verificato su tutti i 198 contratti: la somma delle
  righe del contratto è l'imponibile di listino e, tolto lo sconto, l'imponibile.
- **Solo edizioni concluse** (`ultimo_giorno` prima di oggi): durante le vendite «perso» vorrebbe dire «non ancora
  rinnovato». La coppia 2025 → 2026 comparirà da sola dopo il 20/12/2026.
- Solo contratti `firmato`.

## Colonne

| Colonna | Tipo | Cosa è |
|---|---|---|
| `edizione` | `smallint` | L'edizione dopo (2025) |
| `edizione_precedente` | `smallint` | L'edizione prima (2024) |
| `id_espositore` | `text` | Espositore |
| `stato` | `text` | `tornato`, `perso` o `nuovo` |
| `contratto_precedente` | `text` | Contratto nell'edizione prima, se c'è |
| `valore_precedente_eur` | `numeric` | Imponibile del contratto prima |
| `contratto` | `text` | Contratto nell'edizione dopo, se c'è |
| `valore_eur` | `numeric` | Imponibile del contratto dopo |
| `rinnovo_dichiarato` | `boolean` | Il `rinnovo` scritto sul contratto dopo |
| `rinnovo_coerente` | `boolean` | Falso se il `rinnovo` dichiarato non corrisponde allo stato |

La leggono `ruolo_analisi` (Power BI) e `ruolo_api`, per i privilegi di default dello schema `kpi` (V007).

## Valori attesi (2024 → 2025)

```sql
SELECT count(*) FILTER (WHERE stato = 'tornato') AS tornati, count(contratto_precedente) AS contratti_2024,
       count(*) FILTER (WHERE stato = 'perso') AS persi, sum(valore_precedente_eur) FILTER (WHERE stato = 'perso') AS valore_persi,
       count(*) FILTER (WHERE stato = 'nuovo') AS nuovi, sum(valore_eur) FILTER (WHERE stato = 'nuovo') AS valore_nuovi,
       count(*) FILTER (WHERE NOT rinnovo_coerente) AS incoerenti
  FROM kpi.rinnovi WHERE edizione = 2025;
```

| | Atteso | Ottenuto |
|---|---|---|
| Tornati | 70 su 88 (79,5%) | 70 su 88 (79,5%) |
| Persi | 18 per 131.210 € | 18 per 131.210,00 € |
| Nuovi | 40 per 195.684 € | 40 per 195.684,45 € |
| Rinnovo dichiarato diverso dallo stato | 0 | 0 |

70 + 40 = 110, i contratti 2025; 70 + 18 = 88, i contratti 2024. I 3 contratti 2024 che il 2/11 erano «da collegare»
(C2024-0028, C2024-0037, C2024-0056) ora sono collegati per conferma del cliente e sono fra i 18 persi: non hanno un
contratto 2025.

## Come l'ho provato

- `npm run rapporto:prova` (cartella `caricamento/`) controlla i quattro numeri e la coerenza del `rinnovo`.
- **Il difetto rimesso**: su una copia del database, un contratto 2025 «tornato» con `rinnovo` cambiato a 0. La prova se
  ne accorge («il rinnovo dichiarato sui contratti corrisponde sempre allo stato» non riesce) e il rapporto di qualità
  mostra **1** nella colonna «Rinnovo dichiarato diverso dallo stato». Gli altri numeri restano gli stessi, perché lo
  stato viene dai contratti.
- Il database ricreato da zero con V001–V013 e ricaricato dà gli stessi numeri.

## Cosa resta aperto

1. **Su Azure** la vista arriva con V013, dopo l'unione.
2. **Valore con o senza extra.** Il valore è l'imponibile del contratto, cioè tutte le sue righe (area, maggiorazioni,
   extra) con lo sconto. Se M6 - T4 vuole solo lo spazio, serve una colonna in più: lo dirà chi fa il report.
3. **2025 → 2026**: la coppia compare dopo il 20/12/2026; nel frattempo i rinnovi della campagna 2026 si seguono con la
   prelazione (M4 - T5), non con questa vista.
