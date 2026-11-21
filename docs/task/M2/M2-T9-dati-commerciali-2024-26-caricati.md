# M2 - T9 · Dati commerciali 2024-26 caricati

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | martedì 10/11 |
| **Ramo** | `m2-t9-dati-commerciali-2024-26-caricati` |
| **Dipende da** | M1 - T4, M2 - T2, M2 - T4, M2 - T8, M3 - T1 |
| **Sblocca** | M2 - T10, M2 - T11, M2 - T12, M2 - T16, M3 - T9, M6 - T4 |

## Obiettivo

Caricare nel database i fogli commerciali dell'xlsx (anagrafica, planimetria, listino, contratti e righe) con le date convertite, l'aggancio dei contratti 2024 e le righe di pagamento anomale in quarantena.

## Contesto

- Il BAD porta i dati commerciali nel modello condiviso (commessa p. 3). Il file `ARCADE_Commerciale.xlsx` ha sei fogli: `LEGGIMI` (solo una descrizione, non dati) e cinque di dati.
- Le date nei fogli sono numeri seriali Excel (per esempio 45558 = 23/09/2024: giorni dal 30/12/1899).
- I contratti 2024 non hanno `id_espositore`: l'aggancio è in M2 - T8. Nelle righe di contratto i codici sono `SPAZIO` e `MAGG`, nel listino `SPAZIO-P1/P2/P3` e `MAGG-ANGOLO/PENISOLA/ISOLA`: la regola di corrispondenza è in M1 - T1.
- Il 2026 per ora ha solo listino e planimetria: i contratti 2026 non ci sono ancora (il primo si crea in M4 - T3).
- Contratti già controllati e superati (analisi §9.2): nessuno stand venduto due volte per edizione; imponibile = listino × (1 − sconto); somma delle righe = imponibile di listino; area = metri quadri della planimetria; maggiorazione coerente con la posizione. Si rifanno dopo il caricamento.
- Il contratto `C2025-0120` ha la scadenza dell'acconto dopo quella del saldo: è un caso del processo (C8), non un'anomalia dei dati. Si carica com'è, senza quarantena.
- Il metodo di caricamento deve essere uno script ripetibile (non clic a mano). Lo stesso linguaggio degli altri adattatori, deciso in M3 - T1 (`docs/decisioni/*linguaggio-degli-adattatori.md`).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono **crediti ancora aperti** per il cliente: non vanno in quarantena e si caricano come pagamenti con `pagato_il` vuoto. Restano in quarantena gli 8 acconti senza data con saldo pagato e i 2 acconti pagati dopo il saldo. I 3 contratti 2024 «da collegare» li ha confermati il cliente: nessun collegamento in quarantena. Per il 2026 si caricano anche i parametri dell'edizione: `data_limite_vendite` = 3/12/2026 e `date_confermate` = vero (la correzione dello schema è in M2 - T4).
- **Novità del 6/11 per Andrea Comin (schema v1 congelato in M2 - T4).** Le migrazioni da `V001` a `V008` di `db/migrazioni/` sono lo schema v1: si cambia solo con una migrazione nuova e il sì di Firas (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`). Nomi e tipi sono quelli del dizionario aggiornato (`docs/lavoro-svolto/M2/dizionario-dati.md`). Lo schema ha le colonne, i valori li carichi tu: (1) `pulito.edizione` nasce vuota; per il 2026 scrivi `date_confermate` = vero e `data_limite_vendite` = 2026-12-03, e i quattro parametri nuovi (30 giorni, 0,10, 0,90, 0,22) hanno già il valore predefinito. Le righe 2024 e 2025 servono alla chiave esterna di `commerciale.stand.attivo_dal`: se mancano le scrive l'adattatore con `INSERT … ON CONFLICT (anno) DO NOTHING`, come M2 - T6 (ASSUNZIONE, la conferma Firas). (2) `pulito.padiglione.capienza`: scrivi i valori provvisori P1 14.000, P2 4.200, P3 2.300 insieme ai padiglioni della `Planimetria` (decisione del 6/11: sono dati, si cambiano con un aggiornamento e non con lo schema). (3) `commerciale.contratto.creato_il` resta vuota nei 198 contratti storici: non ha un valore predefinito, non metterci la data del caricamento. (4) `commerciale.aggancio_contratto_2024.metodo` ammette anche `conferma_cliente`, per C2024-0028, C2024-0037 e C2024-0056. `accesso.ruolo` ha già le quattro righe: non le scrivere.

- **Novità del 21/11.** La task è fatta: provata su un database nuovo con V001–V017, dopo biglietteria e tornelli (numeri e controlli in `caricamento/commerciale/LEGGIMI.md`, che la task chiedeva e mancava). Il comando di prova qui sotto nominava `quarantena.riga`, che non esiste: è `quarantena.riga_quarantena` (corretto). Il caricamento presuppone i padiglioni scritti dall'adattatore dei tornelli (ordine biglietteria, tornelli, commerciale): ora lo dice invece di fermarsi sul vincolo `fk_stand_padiglione`.

## Input

| Cosa | Dove |
|---|---|
| Fogli | `dati/originali/ARCADE_Commerciale.xlsx`: `Espositori` (135 righe), `Planimetria` (130), `Listino_2026` (20), `Contratti` (198: 88 del 2024 e 110 del 2025), `Righe_contratto` (950) |
| Aggancio 2024 | `caricamento/commerciale/aggancio_contratti_2024.csv` (M2 - T8) |
| Tabelle e schema | `docs/lavoro-svolto/M2/tabelle-commerciali.md`, schema v1 (`db/migrazioni/`) |
| Regole di qualità | `docs/lavoro-svolto/M1/regole-di-qualita.md`, righe `Q-COM-…` |

## Cosa produrre

- `caricamento/commerciale/`: script e `LEGGIMI.md`.
- Tabelle del grezzo (una per foglio, copia fedele) e del commerciale pulito (`espositore`, `stand`, `voce_listino`, `contratto`, `riga_contratto`, `pagamento`).
- Righe di pagamento anomale in quarantena con il motivo.
- `docs/lavoro-svolto/M2/dati-commerciali-caricati.md`: cosa è stato caricato, conteggi per regola, controlli rifatti.

## Passi

1. Crea il ramo `m2-t9-dati-commerciali-2024-26-caricati` da `origin/main` e spingilo.
2. Porta ogni foglio nel grezzo così com'è (un file di testo per foglio generato da uno script, oppure lettura diretta del foglio), con il numero di riga di origine. Il foglio `LEGGIMI` non si carica.
3. Converti le date seriali in date. Controlla con un esempio: 45558 deve diventare 23/09/2024.
4. Applica l'aggancio del 2024 (M2 - T8): `id_espositore` degli 88 contratti agganciati dal file di aggancio (i 3 ex `da-collegare` li ha confermati il cliente il 5/11: nessuna quarantena del collegamento).
5. Riscrivi i codici delle righe di contratto con quelli del listino (`SPAZIO` + padiglione, `MAGG` + posizione).
6. Manda in quarantena, con il motivo in italiano, i pagamenti anomali: acconto senza data di pagamento con saldo pagato (C2024-0006, C2025-0093, C2025-0095, C2025-0141, C2025-0157, C2025-0171, C2025-0189, C2025-0197); acconto pagato dopo il saldo (C2024-0078, C2025-0116). I saldi senza data di pagamento con acconto pagato (C2024-0019, C2024-0027, C2024-0085, C2025-0099, C2025-0102, C2025-0108, C2025-0144, C2025-0169) non vanno in quarantena: per il cliente sono crediti ancora aperti (5/11) e si caricano con `pagato_il` vuoto.
7. Rifai i controlli superati dell'analisi §9.2 sui dati caricati.
8. Rendi lo script ripetibile e scrivi `docs/lavoro-svolto/M2/dati-commerciali-caricati.md`. Commit, push e pull request.

## Fatto quando

- Righe caricate: 135 espositori, 130 stand (115 attivi dal 2024 e 15 dal 2025), 20 voci di listino, 198 contratti (88 + 110), 950 righe di contratto.
- Imponibile totale dopo lo sconto: 706.310,35 € (2024) e 821.730,60 € (2025).
- 88 contratti 2024 su 88 hanno un `id_espositore`; ogni codice di riga è un codice del listino.
- Le 8 + 2 righe di pagamento anomale (acconti senza data e acconti dopo il saldo) sono in quarantena con il motivo; gli 8 saldi senza data sono nel pulito come crediti aperti; nessun collegamento in quarantena (Q-COM-06 a zero).
- I cinque controlli di analisi §9.2 danno zero eccezioni.
- Lo script lanciato due volte dà gli stessi numeri.
- Il file `docs/lavoro-svolto/M2/dati-commerciali-caricati.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (SQL sul database di sviluppo; i nomi esatti sono nel dizionario dati):

```
-- nomi come nel dizionario dati; valori attesi nei commenti
SELECT edizione, count(*), round(sum(imponibile_eur), 2) FROM commerciale.contratto GROUP BY edizione;   -- 2024: 88, 706310.35; 2025: 110, 821730.60
SELECT count(*) FROM quarantena.riga_quarantena WHERE fonte LIKE 'commerciale%';   -- 10
```

## Cosa NON fare

- Non modificare l'xlsx originale né salvarlo con Excel.
- Non cancellare i pagamenti anomali: vanno in quarantena con il motivo.
- Non inventare le date di pagamento mancanti.
- Non mandare in quarantena i contratti con l'acconto che scade dopo il saldo (`C2025-0120`).
- Non caricare contratti 2026: ancora non esistono.
- Non scrivere nel documento nomi o email di referenti.

## Dati

Grezzo e pulito. Parti dal grezzo (i fogli come sono) e produci il commerciale pulito. Anomalie da gestire (analisi §9.3, regole `Q-COM-…`)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Commerciale | Date come numeri seriali Excel | Converti in date |
| Commerciale | Codici `SPAZIO` e `MAGG` che non esistono nel listino | Mappa sui codici del listino |
| Commerciale | Contratti 2024 senza `id_espositore` e `partita_iva`; 25 nomi tutti in maiuscolo | Aggancio di M2 - T8 |
| Commerciale | 8 acconti senza data di pagamento e 2 acconti pagati dopo il saldo; 8 saldi senza data | Gli acconti e i 2 fuori ordine in quarantena con il motivo; gli 8 saldi sono crediti aperti, nel pulito |
| Commerciale | 25 saldi pagati dopo l'apertura | Si caricano; si segnano come ritardi (non sono errori di dato) |

## Consegna

- **Ramo:** `m2-t9-dati-commerciali-2024-26-caricati`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I dati commerciali 2024 e 2025 sono nel database, con l'aggancio degli espositori e i pagamenti dubbi messi da parte`
- **Pull request:** titolo `M2 - T9 Dati commerciali 2024-26 caricati`. Nel testo scrivi i conteggi caricati, le righe in quarantena e i controlli rifatti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T9** …` e aggiungi in fondo alla riga `· fatto il 10/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
