# Contratti di prova tolti da Azure e prova di controllo su P1-A07 (7/12/2026)

**Chi:** Andrea Asselle (BAD), con il sì di Firas per le operazioni su Azure scritte nel suo messaggio del 7/12.
**Cosa chiude:** le voci «Rimozione dei contratti di prova» e «Verifica del preventivo di controllo P1-A07» della sezione 8 di `docs/lavoro-svolto/M9/trasloco.md` (M9 - T2, di Andrea Comin), e il punto «`C2026-9005` da decidere» di `correzioni-app-e-flusso.md` e `selezione-stand-rinnovo.md`.

## Cosa è stato fatto

1. **Contratti di prova tolti.** La sera del 7/12 nel 2026 c'erano, oltre ai due dimostrativi, tre contratti di prova, tutti sull'espositore `ESP001`:

   | Contratto | Stand | Stato | Sconto | Imponibile |
   |---|---|---|---|---|
   | `C2026-9005` | `P1-A07` | da firmare | 10% | 30.704,40 € |
   | `C2026-9006` | `P1-A04` | in approvazione | 15% | 23.277,25 € |
   | `C2026-9008` | `P1-A08` | da firmare | 10% | 28.242,00 € |

   `C2026-9006` e `C2026-9008` sono nati dopo il 5/12: non sono i contratti con lo stesso numero di cui parlano i documenti di M9 - T5 e T8, che erano già stati tolti. Chi li ha creati non è scritto da nessuna parte: probabilmente vengono dalle prove del connector del 7/12, ma non l'ho verificato.
2. **Prova di controllo su `P1-A07`.** Con lo stand libero, Andrea Asselle ha creato nell'app il preventivo `C2026-9003`: arredo base, allaccio 6 kW, sconto 10%. Imponibile **30.704,40 €**, stato «da firmare», 4 righe, 0 pagamenti. Poi l'ha tolto.
3. **Power BI.** Dopo «Aggiorna» la pagina «Contratti 2026» mostra 2 stand venduti, 28 m² venduti e saturazione 0,6%. Il riquadro «Contratti» dice «nessun dato», come spiega il testo della pagina (`kpi.ricavo_per_mq` non ha righe 2026 perché i due dimostrativi non hanno righe di contratto). File non salvato: `power-bi/arcade-direzione.pbix` è identico a prima.

## Come l'ho provato

Le operazioni sono quelle di `docs/lavoro-svolto/M4/contratto.md`: contare, `DELETE` in transazione nell'ordine pagamenti, righe, contratti, poi `COMMIT`.

- **Tre contratti di prova.** Prima delle `DELETE` ho letto i contratti del 2026 e contato le righe (0 pagamenti, 9 righe, 3 contratti) e controllato che `prelazione` e `aggancio_contratto_2024`, le altre due tabelle con una chiave esterna verso `commerciale.contratto`, non avessero righe collegate (0 e 0). Poi le `DELETE` hanno dato **0, 9 e 3**, e solo dopo il `COMMIT`. Questa parte è stata fatta da uno script Node sul PC di Andrea Asselle (collegamento di `caricamento/comune/database.mjs`, connessione cifrata), nella stessa transazione, e non da Cloud Shell come scrive il documento. Lo script dava il `COMMIT` solo se i tre numeri coincidevano.
- **Preventivo `C2026-9003`.** Andrea Asselle ha lanciato da Cloud Shell, come `arcade_admin`, una query alla volta: lettura del contratto (`P1-A07`, «da firmare», sconto 0,1000, imponibile 30.704,40), conteggio (0 pagamenti, 4 righe), `BEGIN;`, poi `DELETE 0`, `DELETE 4`, `DELETE 1` e `COMMIT`.
- **Controllo finale, da Cloud Shell come admin.** `SELECT id_contratto, codice_stand, stato FROM commerciale.contratto WHERE edizione >= 2026 ORDER BY id_contratto;` dà due righe: `C2026-9001` e `C2026-9002`, tutti e due «firmato». Per i tre contratti tolti, 0 righe di contratto e 0 pagamenti.
- **Dati di prova.** `npm run demo -- --stato` (conta e non cambia niente): di prova 6 utenti, 2 espositori, 2 stand, 2 contratti, 54 visite orarie; veri 3 utenti, 135 espositori, 130 stand, 198 contratti 2024–2025, 386 pagamenti 2024–2025, 2.450 visite, 114 righe in quarantena. Non ho usato `--togli`.

## Cosa ho deciso

- **Tolti tutti e tre i contratti con il sì di Firas.** `C2026-9005` era il caso di controllo della demo del SAL e la decisione era di Firas (`correzioni-app-e-flusso.md`, `dati-di-prova.md`); il sì è arrivato il 7/12.
- **Il controllo su `P1-A07` l'ha fatto Andrea Asselle al posto di Andrea Comin**, perché Firas l'ha chiesto così.
- **Per Power BI ho controllato solo la pagina «Contratti 2026».** I valori di controllo su cruscotto e portale (sezione 8 di `trasloco.md`) non sono stati guardati.

## Cosa resta aperto

1. **Prova del connector 1.3.0 da ripetere** (Babacar Sy), ora che il database è pulito (`trasloco.md`, sezione 8). Chi la fa deve scrivere data di firma e contratti usati in `docs/lavoro-svolto/M3/connettore-prove.md` e toglierli con la sequenza di `contratto.md`.
2. **Valori di controllo in cruscotto e portale**, e ripetizione della prova della modifica minima: restano a chi chiude M9 - T2.
3. **Rotazione di password e chiavi, e ultima esportazione** (Andrea Comin), che aspetta che il database sia pulito: ora lo è.
4. **Power BI Desktop del PC di Andrea Asselle era più vecchio del file.** Il `.pbix` era stato salvato con una versione più recente e Power BI Desktop rifiutava di aprirlo: Andrea Asselle ha scaricato l'ultima versione dal sito Microsoft. Per chi apre il report su un altro PC vale lo stesso. Il 7/12 ho usato la password di `ruolo_analisi` presa dal file `db/.env`, e la rotazione (punto 3) obbliga a rifare «Modifica autorizzazioni» sul PC.
5. **Chi ha creato `C2026-9006` e `C2026-9008`** non si sa: se nascono dalle prove del connector, la regola «toglili a fine prova» (M8 - T6) non è stata seguita.
