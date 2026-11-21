# Caricamento dei dati commerciali (M2 - T9)

Porta nel database `dati/originali/ARCADE_Commerciale.xlsx` (espositori, planimetria, listino 2026, contratti 2024 e 2025, righe di contratto). Il file originale si legge soltanto: non si modifica e non si salva con Excel.

## Prima di lanciarlo

1. Il database acceso, con le migrazioni applicate (`db/LEGGIMI.md`) e `db/.env` al suo posto.
2. **I padiglioni devono esserci già.** Li scrive l'adattatore dei tornelli: l'ordine è **biglietteria, tornelli, commerciale** (`npm run biglietteria`, `npm run tornelli`, `npm run commerciale`). Su un database con le sole migrazioni il caricamento si ferma subito e lo dice («Mancano i padiglioni P1, P2, P3…»). Questo adattatore scrive solo le capienze provvisorie (P1 14.000, P2 4.200, P3 2.300), e solo dove sono vuote.

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run commerciale
```

Lancia in fila tre passi: `aggancio-contratti-2024.mjs` (88 contratti 2024 agganciati all'anagrafica, M2 - T8), `trasforma-commerciale.mjs` (date seriali in date, codici delle righe riscritti con quelli del listino, pagamenti anomali separati: scrive i file di `commerciale/output/`, che non sono nel repository) e `carica.mjs` (grezzo, pulito, quarantena e contatori, in una sola transazione).

`node commerciale/carica.mjs --senza-salvare` fa tutto e annulla alla fine, per provare. Si può rilanciare quando si vuole: i dati si riscrivono senza doppioni.

## Cosa deve risultare

Il caricamento si ferma e annulla tutto se i numeri non sono questi:

| | |
|---|---|
| Espositori | 135 |
| Stand | 130 (115 attivi dal 2024, 15 dal 2025) |
| Voci di listino | 20 |
| Contratti | 198 (88 del 2024 e 110 del 2025) |
| Righe di contratto | 950 |
| Pagamenti | 386 (188 acconti e 198 saldi) |
| Imponibile dopo lo sconto | 706.310,35 € (2024) e 821.730,60 € (2025) |
| Aggancio dei contratti 2024 | 88 su 88, nessuno in quarantena |
| Pagamenti in quarantena | 10: 8 acconti senza data con il saldo pagato (`Q-COM-10`) e 2 acconti pagati dopo il saldo (`Q-COM-12`) |
| Saldi senza data | 8, nel pulito come crediti aperti (per il cliente, 5/11) |

## Come si prova

Dopo il caricamento, dalla cartella `db/`:

```
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prova/controlli-commerciale.sql
```

Sono dieci controlli di sola lettura, con il valore atteso scritto sopra ognuno. I due conti della task, con i nomi giusti delle tabelle:

```sql
SELECT edizione, count(*), round(sum(imponibile_eur), 2) FROM commerciale.contratto GROUP BY edizione;   -- 2024: 88, 706310.35; 2025: 110, 821730.60
SELECT count(*) FROM quarantena.riga_quarantena WHERE fonte LIKE 'commerciale%';                          -- 10
```

(La tabella della quarantena è `quarantena.riga_quarantena`, non `quarantena.riga`.)

## Su Windows

I CSV di questa cartella (`aggancio_contratti_2024.csv`) e di `biglietteria/` e `tornelli/` devono avere il fine riga LF: lo garantisce `.gitattributes` (`caricamento/**/*.csv text eol=lf`). Con CRLF gli script confrontano una prima riga con `\r` in fondo e si fermano con «intestazione inattesa».

## Dove sta il resto

Cosa è stato fatto e deciso: `docs/lavoro-svolto/M2/dati-commerciali-caricati.md` (il caricamento) e `docs/lavoro-svolto/M2/dati-commerciali-caricamento.md` (la trasformazione). La regola `Q-COM-…` di ogni anomalia: `docs/lavoro-svolto/M1/regole-di-qualita.md`.
