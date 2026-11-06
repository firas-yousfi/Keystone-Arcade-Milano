# Congelamento dello schema dei dati: schema v1

Deciso il 6/11/2026 da Firas Yousfi, dopo il SAL 1. Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Questa nota fissa la **versione `schema v1`** del database di ARCADE Milano. Dal 6/11 lo schema è congelato, come chiede la commessa (p. 2) e come dice il piano per il SAL 1. Il resoconto di come è stato fatto e provato è in `docs/lavoro-svolto/M2/congelamento-schema-v1.md`; le colonne una per una sono nel dizionario (`docs/lavoro-svolto/M2/dizionario-dati.md`) e nel diagramma (`docs/lavoro-svolto/M2/diagramma-er.md`).

## 1. Cosa è lo schema v1

Lo schema v1 è l'insieme delle migrazioni di `db/migrazioni/` da `V001__schemi.sql` a `V008__correzioni_v1.sql`, applicate in ordine su un database vuoto. È lo schema v0 (V001–V007, M2 - T3) più le correzioni di V008. Sono sette schemi, 34 tabelle e una vista (`pulito.visite_per_ora`). Il database è PostgreSQL 18, in Docker.

Al SAL 1 nessuna osservazione di cliente e docente sullo schema va oltre le correzioni del punto 2: non ce ne sono altre da accogliere né da scartare.

## 2. Le correzioni rispetto a v0 (tutte in V008)

| # | Dove | Cosa cambia | Da dove viene |
|---|---|---|---|
| 1 | `pulito.ingresso` | `ck_ingresso_persone`: `persone_contate` vale 1 per `ingresso` e `componente_gruppo`, 0 per `rientro`, `doppia_lettura` e `rifiutato` | Scelta 1 del 5/11 (`2026-11-05-risposte-del-cliente-al-sal-1.md`): ogni lettura valida ai varchi è una persona |
| 2 | `pulito.edizione` | Quattro colonne nuove: `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0,10), `soglia_avviso_presenze` (0,90), `aliquota_iva` (0,22, **da confermare**) | Risposte del cliente del 5/11: preventivo, sconti, avviso al 90%, IVA |
| 3 | `commerciale.contratto` | Colonna `creato_il`, vuota nei 198 contratti storici | Validità di 30 giorni del preventivo, 5/11 |
| 4 | `commerciale.aggancio_contratto_2024` | `metodo` ammette `conferma_cliente` | I tre contratti 2024 «da collegare» che il cliente ha indicato (C2024-0028, C2024-0037, C2024-0056), 5/11 |
| 5 | `accesso.ruolo` | Le quattro righe `amministratore`, `commerciale`, `staff`, `espositore` e il nuovo `COMMENT ON TABLE` | Decisione del 4/11 (`2026-11-04-ruoli-migrazioni-e-avvisi-ad-andrea-asselle.md`, punto 2) |
| 6 | `pulito.padiglione.capienza` | Nessuna modifica di schema: valori provvisori P1 14.000, P2 4.200, P3 2.300. Sono dati | Decisione del 6/11 (`2026-11-06-contatti-2025-e-capienze-provvisorie.md`), che sostituisce 15.000 e 4.500 della nota del 5/11 |
| 7 | Disdetta | Nessuna colonna: fuori dalla prima versione | Scelta 3 del 5/11 |

Le colonne `date_confermate` (vero) e `data_limite_vendite` (3/12/2026, apertura meno 15 giorni) del 2026 sono dati e non schema: ci sono già, ma la riga del 2026 la scrive il caricamento dei dati (M2 - T9).

## 3. La regola di modifica

**Lo schema v1 si cambia solo con una migrazione nuova e il sì di Firas.**

- La migrazione nuova ha il numero successivo all'ultima di `db/migrazioni/` (oggi `V009__…`). `V001`–`V008` non si riscrivono, nemmeno per un errore di battitura in un commento.
- Non si rinominano né si cancellano tabelle e colonne che gli adattatori già usano (M2 - T6, T7, T9, T12), né l'API (M3 - T8).
- Chi vuole cambiare lo schema porta a Firas il motivo e la migrazione; senza il suo sì non si unisce. Lo dice anche `AGENTS.md` («Quando fermarti e chiedere»).
- Ogni migrazione nuova si prova da zero due volte con `db/prove/schema-uguale.sh`, si fa girare `db/prove/vincoli.sql`, e aggiorna dizionario e diagramma nella stessa pull request.
- Una cosa che è un dato (una capienza, una data, una soglia) non è una modifica di schema: si cambia con un aggiornamento dei dati.

## 4. Scelte fatte mentre si scriveva V008

1. **`persone_contate = 1` e non `> 0`.** La task proponeva `(tipo IN ('ingresso', 'componente_gruppo')) = (persone_contate > 0)`. Quel vincolo lascerebbe passare un ingresso da 4 persone, cioè proprio il vecchio conteggio del Family che la correzione toglie. V008 scrive il valore esatto: 1 per i due tipi che contano, 0 per gli altri. La prova `vincoli.sql` lo verifica (un ingresso da 4 deve essere rifiutato); con la forma `> 0` la prova si ferma.
2. **I valori del 2026 e le capienze non stanno in V008.** `pulito.edizione` e `pulito.padiglione` sono vuote e le riempiono gli adattatori: M2 - T9 carica già i parametri del 2026 e la planimetria, e gli stand hanno bisogno dei padiglioni. Una migrazione non può correggere righe che non ci sono; inserirle qui avrebbe fatto scontrare V008 con il caricamento. I valori sono scritti qui, nel dizionario e nella nota «Novità del 6/11» di M2 - T9, che dice anche di scrivere le capienze provvisorie.
3. **I quattro parametri dell'edizione sono obbligatori e hanno il valore del 2026 come predefinito**, ognuno con un vincolo sull'intervallo (ad esempio la soglia dello sconto sta fra 0 e 0,20, che è il tetto del cliente). Così la riga del 2026 ha i valori giusti anche se il caricamento non li scrive. Per 2024 e 2025 restano al predefinito e nessuna operazione li usa.
4. **`creato_il` non ha un valore predefinito.** Un `DEFAULT now()` riempirebbe i 198 contratti storici con la data del caricamento. La scrive l'API alla creazione del preventivo.
5. **Le descrizioni dei ruoli** sono scritte dalla matrice ruolo × dato (M1 - T3): il §6 del dizionario non ne aveva una per ruolo. Sono anche nel dizionario, uguali.
6. **Commenti.** V008 aggiorna i commenti delle colonne toccate e quello di `contratto.approvato_da`, che parlava ancora della soglia del 5% accanto alla nuova colonna dello 0,10. Gli altri commenti con la dicitura «IN ATTESA» che il cliente ha risolto il 5/11 non sono toccati (vedi punto 5.4).

## 5. Cosa resta aperto

1. **Tabella dei contatti 2025 nel pulito.** Non è in V008. La forma la sceglie il team in M2 - T15 (entro 10/11); se serve una tabella, è una migrazione nuova (`V009`) con il sì di Firas, prima di M2 - T12. Resta fermo che le e-mail non vanno in chiaro nel pulito (decisione del 6/11) e che entrano solo i contatti utilizzabili. `grezzo.contatti_stand_2025` esiste ed è vuota.
2. **Aliquota IVA.** 0,22 è un valore di partenza: il cliente non l'ha scritta. Se cambia è un aggiornamento dei dati, non dello schema.
3. **Edizione 2027.** Rinnovi e prelazione riguardano il 2027 (nota del 5/11), ma `pulito.edizione` non ha una riga 2027 e le chiavi esterne di `prelazione` la richiedono. È una riga di dati da scrivere quando serve (M4 - T5), non una correzione di schema.
4. **Commenti ancora fermi al v0.** Alcuni commenti hanno ancora la dicitura «IN ATTESA» o «ASSUNZIONE» di domande a cui il cliente ha risposto il 5/11 (per esempio C6, C7 e C8 su `contratto.rinnovo`, `contratto.sconto_pct`, `pagamento.scadenza` e `pagamento.importo_previsto_eur`). Non cambiano il comportamento del database; si possono rinfrescare con una migrazione di soli commenti, se Firas la vuole.
5. **Regola dell'aggancio.** `aggancio_contratto_2024.codice_regola` è obbligatorio. Quale regola scrivere per `conferma_cliente` lo decidono M2 - T8 e M2 - T10.
