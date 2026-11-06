Autore: Firas Yousfi (BID) · fatto il 6/11/2026 · ramo `m2-t4-congelamento-schema-v1`

# M2 - T4 · Congelamento schema v1

Dopo il SAL 1 lo schema dei dati è stato corretto con le risposte del cliente (5/11) e le decisioni del 4/11 e del 6/11, ed è stato fissato come **`schema v1`**: le migrazioni `V001`–`V008` di `db/migrazioni/`. Da qui si cambia solo con una migrazione nuova e il sì di Firas. La decisione, con la regola di modifica, è in `docs/decisioni/2026-11-06-congelamento-schema-v1.md`; le colonne una per una sono nel dizionario (`docs/lavoro-svolto/M2/dizionario-dati.md`) e nel diagramma (`docs/lavoro-svolto/M2/diagramma-er.md`).

Al SAL 1 non ci sono osservazioni sullo schema oltre alle correzioni elencate qui sotto: quindi non c'è nessuna osservazione non accolta.

## Cosa ho fatto

- Ho scritto `db/migrazioni/V008__correzioni_v1.sql` senza toccare `V001`–`V007`:
  1. `pulito.ingresso`: `ck_ingresso_persone` ora vuole `persone_contate` = 1 per `ingresso` e `componente_gruppo` e 0 per `rientro`, `doppia_lettura` e `rifiutato`.
  2. `pulito.edizione`: `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0,10), `soglia_avviso_presenze` (0,90) e `aliquota_iva` (0,22, da confermare), obbligatorie, con il valore predefinito e un vincolo sull'intervallo.
  3. `commerciale.contratto.creato_il`, vuota nei 198 storici e senza valore predefinito.
  4. `commerciale.aggancio_contratto_2024`: `metodo` ammette `conferma_cliente`.
  5. `accesso.ruolo`: le quattro righe `amministratore`, `commerciale`, `staff`, `espositore` con la descrizione, e il nuovo `COMMENT ON TABLE`.
  6. I commenti delle colonne toccate, compreso quello di `padiglione.capienza` (valori provvisori) e di `contratto.approvato_da` (la soglia non è più il 5%).
  7. Nessuna colonna per la disdetta.
- Ho lasciato fuori da V008 i **dati**: la riga del 2026 (`date_confermate` vero, `data_limite_vendite` 2026-12-03) e le capienze provvisorie (P1 14.000, P2 4.200, P3 2.300). `pulito.edizione` e `pulito.padiglione` nascono vuote; i valori sono scritti nella decisione, nel dizionario e nella nota di M2 - T9.
- Ho aggiornato `db/prove/vincoli.sql` (da v0 a v1) e `db/prove/schema-uguale.sh` (controlla anche che `accesso.ruolo` abbia 4 righe), e `db/LEGGIMI.md`.
- Ho aggiornato diagramma e dizionario, con una sezione «Schema v1» in fondo a ciascuno.
- Ho spuntato `- [x] **M2 - T4** … · fatto il 6/11` in `docs/task/README-STATO.md`, senza cambiare persona, ore e date.
- Ho scritto la nota «Novità del 6/11 (schema v1 congelato in M2 - T4)» nelle task che usano lo schema: M2 - T6, M2 - T7, M2 - T9, M2 - T12 e M3 - T8.

## Come l'ho provato

Su PostgreSQL 18.6 in Docker (Docker 29.9.2, Windows), con `db/.env` di prova fuori dal repository.

| Controllo | Esito |
|---|---|
| **Il v0 su Docker, prima di cambiare niente.** `bash da-zero.sh` e `prove/vincoli.sql` sulle migrazioni V001–V007 | Applicate senza errori; 83 righe «ok» e «TUTTE LE PROVE SONO RIUSCITE». È la prima volta su Docker e sulla 18: la task del v0 le aveva provate solo su PostgreSQL 16 locale |
| V008 applicata da sola sul database del v0 (`bash applica.sh migrazioni/V008__correzioni_v1.sql`) | «Fatto.»; `select count(*) from accesso.ruolo` = 4 |
| **Due ricreazioni da zero con V001–V008**, `bash prove/schema-uguale.sh` | «ok: lo schema è identico» (`pg_dump --schema-only` prima e dopo). In ogni giro `accesso.ruolo` ha 4 righe |
| `prove/vincoli.sql` sullo schema v1 | Uscita 0; 110 righe «ok», nessun errore; ultima riga «TUTTE LE PROVE SONO RIUSCITE». Ogni caso che deve fallire dice anche quale vincolo scatta |
| Un utente `staff` e uno `espositore` di prova si creano con i ruoli di V008 | Sì (in `vincoli.sql`, senza inserire i ruoli a mano); un ruolo `direzione` è rifiutato da `fk_utente_ruolo` |
| Dopo la prova, il database | Resta solo `accesso.ruolo` con 4 righe: la prova gira in una transazione annullata |
| **Rimetti il difetto, nove volte**, in una copia di V008 su un database di prova (controllo senza difetti: passa) | Tutti fermati da `vincoli.sql` (uscita 3): senza le quattro righe di `accesso.ruolo` (D1); vecchio vincolo di `persone_contate` (D2); il vincolo `> 0` della task, che lascia passare un ingresso da 4 persone (D3); metodo senza `conferma_cliente` (D4); `creato_il` con `DEFAULT now()` (D5); soglia dello sconto predefinita 0,05 (D6); un quinto ruolo `direzione` (D7); `aliquota_iva` che accetta il vuoto (D8); commento di `approvato_da` fermo al 5% (D9) |
| Dizionario contro database (script fuori dal repository che legge `information_schema`) | 35 tabelle e viste, 287 colonne, 0 errori su nome, tipo, ordine e obbligatorietà. Rimessi i difetti: il dizionario del v0 contro il database v1 dà 2 errori (282 colonne contro 287); una colonna rinominata, un tipo sbagliato e una riga tolta sono trovati tutti, con uscita 1 |
| Numeri dello schema v1, contati sul database | 34 tabelle e una vista in sette schemi, 280 colonne nelle tabelle (287 con la vista), 34 chiavi primarie, 32 esterne, 12 di unicità, 108 `CHECK` (104 nel v0) |
| Comando di prova della task: `grep -c 'schema v1' docs/decisioni/*congelamento-schema-v1.md` | 5 (almeno 1) |
| Comando di prova della task: `docker exec arcade-db psql -U <DB_AMMINISTRATORE> -d <DB_NOME> -tAc "select count(*) from accesso.ruolo"` | 4 |
| Nel repository non ci sono password | `git grep` dei tre valori di `db/.env` nei file tracciati e nuovi: 0 risultati; rimessa a mano una password in un file, la ricerca la trova. `db/.env` è ignorato da git |
| Nomi vietati e co-autore | Nessun «Co-Authored-By» né il nome dello strumento nei file nuovi e nelle righe aggiunte |
| File intoccabili | Nessuna modifica a `dati/originali/`, `docs/cliente/`, `docs/analisi/`, `docs/piano/`; in `docs/decisioni/` c'è solo la nota nuova; in `docs/lavoro-svolto/` cambiano solo diagramma e dizionario (come chiede la task) e nasce questo file |

**Cosa non ho potuto provare.** I diagrammi Mermaid non sono stati disegnati: per farlo serve uno strumento da installare (regola 6) e ho scritto le righe nuove con la stessa sintassi di quelle esistenti. L'anteprima su GitHub si guarda nella pull request. Docker Desktop non era acceso: l'ho avviato con il suo comando (`docker desktop start`), senza installare niente.

## Cosa ho deciso

Le scelte, con il perché, sono nella sezione 4 della decisione. In breve:

1. `persone_contate = 1` e non `> 0` come proponeva la task: il vincolo `> 0` lascerebbe passare un ingresso da 4 persone.
2. I valori del 2026 e le capienze provvisorie non stanno in V008, perché sono dati e le tabelle sono vuote: li scrive il caricamento (M2 - T9).
3. I parametri dell'edizione sono obbligatori con il valore del 2026 come predefinito; `creato_il` invece non ha un predefinito, per non riempire i 198 storici con la data del caricamento.
4. La tabella dei contatti 2025 nel pulito non è in V008: la forma la sceglie M2 - T15 e, se serve, è una `V009` con il sì di Firas.
5. Le descrizioni dei quattro ruoli vengono dalla matrice ruolo × dato (M1 - T3): il dizionario non ne aveva una per ruolo.

## Cosa resta aperto

- **Tabella dei contatti 2025 nel pulito.** Da decidere in M2 - T15 (entro 10/11); se serve è `V009`, prima che M2 - T12 carichi i contatti.
- **Chi scrive le righe di riferimento.** Per le chiavi esterne servono le righe di `pulito.edizione` (2024 e 2025) e di `pulito.padiglione`, `pulito.varco`, `pulito.tipo_biglietto`, che nessuna task assegna in modo esplicito. Nelle note di M2 - T6, T7 e T9 ho scritto che le scrive chi le trova mancanti, con `INSERT … ON CONFLICT DO NOTHING`, e l'ho segnato ASSUNZIONE: Firas la conferma o la cambia.
- **Aliquota IVA.** 0,22 è un valore di partenza: il cliente non l'ha scritta.
- **Riga dell'edizione 2027.** Rinnovo e prelazione la richiedono (chiave esterna di `prelazione`): è un dato da scrivere in M4 - T5, non una correzione di schema.
- **Regola dell'aggancio `conferma_cliente`.** `aggancio_contratto_2024.codice_regola` è obbligatorio: quale regola scrivere per i tre contratti confermati lo decidono M2 - T8 e M2 - T10.
- **Commenti fermi al v0.** Alcuni commenti dicono ancora «IN ATTESA» per domande risolte il 5/11 (`contratto.rinnovo`, `contratto.sconto_pct`, `pagamento.scadenza`, `pagamento.importo_previsto_eur`). Non cambiano il comportamento: una migrazione di soli commenti, se Firas la vuole.
- **Chi non è stato avvisato.** Le task che leggono lo schema e non hanno la nota del 6/11 sono M2 - T8, T10, T11, T13, T14, T16 e M3 - T9, M7 - T3, T4, T7, T8: la richiesta era per M2 - T6, T7, T9, T12 e M3 - T8.
- **Pull request.** La apre Firas. Nel testo: cosa cambia rispetto a v0 (le sette correzioni sopra) e che nessuna osservazione del SAL 1 sullo schema è stata scartata.
