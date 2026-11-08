# M2 - T1 · Diagramma ER e dizionario dati v0

Autore: Alessio Bonina (BID) · fatto il 2/11/2026 · ramo `m2-t1-diagramma-er-e-dizionario-dati-v0`

Il modello dati condiviso di ARCADE Milano: edizioni 2024-26, stand, contratti, biglietti, ingressi, visite, utenti,
qualità. Qui ci sono i diagrammi per area e il resoconto della task; ogni colonna, con tipo, chiave e provenienza, è in
`docs/lavoro-svolto/M2/dizionario-dati.md`. Nato come v0 (M2 - T1, 2/11), è aggiornato allo schema v1 (M2 - T4, 6/11, Firas Yousfi): lo schema SQL è in `db/migrazioni/` e le correzioni di `V008__correzioni_v1.sql` sono nei diagrammi e nella sezione «Schema v1» in fondo.

## Gli strati e gli schemi

```mermaid
flowchart LR
F["File del cliente e API"] --> G["grezzo: copia fedele, tutto testo"]
G --> R["qualita: regole Q-…"]
R --> P["pulito: un solo formato"]
R --> Q["quarantena: riga e motivo"]
P --> C["commerciale e accesso"]
P --> K["kpi: viste (M2 - T11, T13)"]
C --> K
```

| Schema | Cosa contiene | Tabelle |
|---|---|---|
| `grezzo` | Una tabella per fonte, valori come nel file | `biglietteria`, `tornelli_2024`, `tornelli_2025`, `visite_stand_2025`, `contatti_stand_2025` (vuota fino a M2 - T15), `espositori`, `planimetria`, `listino_2026`, `contratti`, `righe_contratto`, `leggimi_commerciale`, `ingressi_api`, `visite_api` |
| `pulito` | Riferimenti della fiera, biglietti, ingressi, visite | `edizione`, `padiglione`, `varco`, `tipo_biglietto`, `ordine`, `biglietto`, `ingresso`, `visita_oraria`, `visita`, vista `visite_per_ora` |
| `commerciale` | Vendita degli stand (colonne in M2 - T2) | `espositore`, `stand`, `voce_listino`, `contratto`, `riga_contratto`, `pagamento`, `prelazione`, `aggancio_contratto_2024` |
| `accesso` | Utenti e ruoli | `ruolo`, `utente` |
| `qualita` | Le regole di M1 - T4 e i contatori per regola (V009) | `regola`, `conteggio_regola` |
| `quarantena` | Le righe scartate, per tutte le fonti | `riga_quarantena` |
| `kpi` | Le viste lette da Power BI e dalle web app | (M2 - T11, M2 - T13) |

Nei diagrammi i nomi sono quelli delle tabelle senza lo schema (Mermaid non accetta il punto nei nomi); nelle tabelle
commerciali compaiono solo le chiavi, come chiede la task.

## Area commerciale

```mermaid
erDiagram
    edizione ||--o{ contratto : "vende"
    edizione ||--o{ voce_listino : "ha il listino"
    edizione ||--o{ prelazione : "per"
    padiglione ||--o{ stand : "contiene"
    stand ||--o{ contratto : "venduto con"
    stand ||--o{ prelazione : "riservato con"
    espositore |o--o{ contratto : "firma"
    espositore ||--o{ prelazione : "ha"
    contratto ||--|{ riga_contratto : "si compone di"
    contratto ||--o{ pagamento : "acconto e saldo"
    contratto ||--o| aggancio_contratto_2024 : "solo 2024"
    espositore |o--o{ aggancio_contratto_2024 : "trovato con"
    utente |o--o{ contratto : "chiusore"

    edizione {
        smallint anno PK
        date primo_giorno
        date ultimo_giorno
        date data_limite_vendite "2026: 3/12"
        date scadenza_prelazione "C6"
        smallint validita_preventivo_giorni "30"
        numeric soglia_sconto_senza_approvazione "0,10"
        numeric soglia_avviso_presenze "0,90"
        numeric aliquota_iva "0,22 da confermare"
    }
    padiglione {
        text codice PK "P1 P2 P3"
        text nome
        integer capienza "provvisoria"
    }
    stand {
        text codice_stand PK
        text codice_padiglione FK
        smallint attivo_dal FK
    }
    espositore {
        text id_espositore PK
        text partita_iva UK
    }
    voce_listino {
        smallint edizione PK, FK
        text codice PK
    }
    contratto {
        text id_contratto PK
        smallint edizione FK "UQ con codice_stand"
        text codice_stand FK
        text id_espositore FK "vuoto nel 2024"
        integer chiusore FK
        timestamptz creato_il "vuota nei 198 storici"
    }
    riga_contratto {
        text id_contratto PK, FK
        smallint riga PK
        text codice_voce "codice del listino"
    }
    pagamento {
        text id_contratto PK, FK
        text tipo PK "acconto o saldo"
    }
    prelazione {
        smallint edizione PK, FK
        text codice_stand PK, FK
        text id_espositore FK
    }
    aggancio_contratto_2024 {
        text id_contratto PK, FK
        text id_espositore FK "vuoto: da collegare"
        text metodo "anche conferma_cliente"
        text codice_regola FK
    }
    utente {
        integer id_utente PK
    }
```

## Area fiera: biglietti, ingressi, visite

```mermaid
erDiagram
    edizione ||--o{ ordine : "vende"
    ordine ||--|{ biglietto : "contiene"
    tipo_biglietto ||--o{ biglietto : "classifica"
    biglietto ||--o{ ingresso : "letto ai varchi"
    varco ||--o{ ingresso : "registra"
    padiglione ||--|{ varco : "ha"
    padiglione ||--o{ ingresso : "del varco"
    stand ||--o{ visita_oraria : "conteggi 2025"
    stand ||--o{ visita : "scansioni dal 2026"
    biglietto |o--o{ visita : "visitatore"
    edizione ||--o{ visita_oraria : "di"
    edizione ||--o{ visita : "di"
    padiglione ||--o{ stand : "contiene"
    grezzo_visite_api ||--o| visita : "diventa"
    grezzo_ingressi_api ||--o| ingresso : "diventa"

    edizione {
        smallint anno PK
        date primo_giorno
        date ultimo_giorno
        boolean date_confermate
    }
    tipo_biglietto {
        text codice PK
        text nome UK "nome 2025"
        text nome_2024 UK
        smallint persone
        text validita "giorno o edizione"
        boolean titolare_adulto
    }
    ordine {
        text id_ordine PK
        smallint edizione FK
        timestamptz data_acquisto
        text canale
        text codice_sconto
    }
    biglietto {
        text id_biglietto PK
        text id_ordine FK
        text codice_tipo FK
        date giorno_valido "vuoto: abbonamento"
        numeric prezzo_eur
        smallint persone
        text fascia_eta
        text provincia
        boolean trattato_come_minore
    }
    padiglione {
        text codice PK
        text nome
        integer capienza
    }
    varco {
        text codice PK "P1-Nord"
        text nome_2024 UK "P1 Nord"
        text codice_padiglione FK
    }
    ingresso {
        bigint id_ingresso PK
        text fonte "UQ con riga_grezza"
        bigint riga_grezza
        text id_evento UK "solo API"
        text codice_biglietto FK
        text codice_varco FK
        text codice_padiglione FK
        timestamptz istante
        date giorno
        boolean accettato
        text tipo_passaggio "ingresso rientro ..."
        smallint persone_contate "1 per ingresso e componente_gruppo, 0 gli altri"
        text origine "reale o simulatore"
    }
    stand {
        text codice_stand PK
    }
    visita_oraria {
        text codice_stand PK, FK
        date data PK
        time ora PK
        text origine PK
        smallint edizione FK
        integer scansioni
    }
    visita {
        bigint id_visita PK
        bigint id_ricezione FK, UK
        text codice_stand FK
        smallint edizione FK
        timestamptz istante "ora del server"
        date giorno
        text codice_biglietto FK "vuoto se simulata"
        text scansionato_da "visitatore o stand"
        text origine "reale o simulatore"
    }
    grezzo_visite_api {
        bigint id_ricezione PK
    }
    grezzo_ingressi_api {
        bigint id_ricezione PK
    }
```

## Area accesso e qualità

```mermaid
erDiagram
    ruolo ||--o{ utente : "assegna"
    espositore |o--o{ utente : "solo ruolo espositore"
    regola ||--o{ riga_quarantena : "manda in quarantena"
    regola ||--o{ conteggio_regola : "conta le righe"
    utente |o--o{ riga_quarantena : "gestisce"
    regola ||--o{ aggancio_contratto_2024 : "decide"

    ruolo {
        text codice PK "amministratore commerciale staff espositore"
        text descrizione
    }
    utente {
        integer id_utente PK
        text email UK
        text nome
        text codice_ruolo FK
        text id_espositore FK "solo espositore"
        boolean attivo
        timestamptz creato_il
    }
    espositore {
        text id_espositore PK
    }
    regola {
        text codice PK "Q-VIS-01"
        text fonte
        text condizione
        text trattamento
        text motivo
        text stato "ASSUNZIONE o IN ATTESA"
        text domanda
        boolean attiva
    }
    riga_quarantena {
        bigint id PK
        text fonte "UQ con tabella riga parte regola"
        text tabella_grezza
        bigint riga_grezza
        text parte "acconto saldo aggancio"
        text contenuto_grezzo
        text codice_regola FK
        text motivo
        text proposta
        text stato "da_gestire corretta esclusa"
        timestamptz rilevata_il
        integer gestita_da FK
        timestamptz gestita_il
        text nota
    }
    conteggio_regola {
        text fonte PK
        text codice_regola PK "FK"
        integer righe_viste
        integer righe_corrette
        integer righe_in_quarantena
        timestamptz calcolato_il
    }
    aggancio_contratto_2024 {
        text id_contratto PK
        text codice_regola FK
    }
```

## Cosa ho fatto

- Ho letto `AGENTS.md`, la task, l'analisi (§5.2, §5.5, §7, §9), le decisioni del 24/10 (§3, §4.4), quelle del 1/11 e
del 2/11, le regole di qualità di M1 - T4, l'elenco delle operazioni API di M1 - T5 e il `LEGGIMI.md` dei dati.
- Dei file del cliente ho letto solo le intestazioni e la forma dei valori (cifre e lettere sostituite da segnaposto),
con uno script in sola lettura. Non ho stampato nomi, email o referenti, non ho caricato niente e non ho toccato
`dati/originali/`.
- Ho scritto il modello in sette schemi e 34 tabelle più una vista (13 nel grezzo, 9 nel pulito, 8 nel commerciale, 2
nell'accesso, una ciascuno per qualità e quarantena), con le 18 entità minime della task:

| Entità della task | Tabella |
|---|---|
| edizione | `pulito.edizione` |
| padiglione | `pulito.padiglione` |
| stand | `commerciale.stand` |
| espositore | `commerciale.espositore` |
| contratto | `commerciale.contratto` |
| riga di contratto | `commerciale.riga_contratto` |
| pagamento | `commerciale.pagamento` |
| voce di listino | `commerciale.voce_listino` |
| ordine | `pulito.ordine` |
| biglietto | `pulito.biglietto` |
| tipo di biglietto | `pulito.tipo_biglietto` |
| varco | `pulito.varco` |
| ingresso | `pulito.ingresso` (grezzo: `grezzo.tornelli_2024`, `grezzo.tornelli_2025`, `grezzo.ingressi_api`) |
| visita allo stand | `pulito.visita_oraria`, `pulito.visita`, vista `pulito.visite_per_ora` |
| utente | `accesso.utente` |
| ruolo | `accesso.ruolo` |
| riga in quarantena | `quarantena.riga_quarantena` |
| regola di qualità | `qualita.regola` |
| contatore di una regola (righe viste, corrette, in quarantena) | `qualita.conteggio_regola` (V009) |

- Ho scritto il dizionario dati e la prova inversa (dizionario, §8): per ogni file e ogni foglio, dove va ogni colonna
nel grezzo e nel pulito.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| Righe dei file contate con lo script, confrontate con il `LEGGIMI.md` | Uguali: biglietteria 35.719 e 42.556, tornelli 46.824 e 55.992, visite 2.451; fogli 135, 130, 20, 198, 950 e 5 |
| `ID biglietto` unico in ogni file e fra il 2024 e il 2025 | Sì: 42.556 distinti nel 2025, nessun codice del 2024 ripetuto nel 2025 (prefissi `T24` e `T25`) |
| `ID ordine` con lo stesso prefisso per anno (`O24`, `O25`) | Sì: unico anche fra le edizioni |
| `Data acquisto`, `Canale`, `Codice sconto` uguali dentro ogni ordine | Sì: 0 ordini con valori diversi nei due anni. `Tipo biglietto` e `Provincia` invece cambiano dentro l'ordine: stanno nel biglietto |
| `Persone` costante per tipo di biglietto | Sì: 4 per Family, 1 per gli altri sette tipi, nei due anni |
| Chiavi naturali del commerciale | Uniche: `id_espositore` (135), `partita_iva` dell'anagrafica (135, tutte di 11 cifre), `codice_stand` (130), `codice` del listino (20), `id_contratto` (198), (`id_contratto`, `riga`) (950), (`edizione`, `codice_stand`) (198). Nessuna riga di contratto senza contratto |
| `id_espositore` e `partita_iva` nei contratti 2024 | Vuoti in 88 su 88: per questo `commerciale.contratto.id_espositore` non è obbligatoria e c'è `commerciale.aggancio_contratto_2024` |
| Tipi delle celle dell'xlsx | Date e importi sono numeri (date seriali), `rinnovo` è una cella booleana, le date di pagamento mancanti sono testo vuoto (8 + 8): coerente con M1 - T4 |
| Tornelli e visite hanno un identificativo di riga? | No: per questo la chiave del grezzo è (`file_origine`, `numero_riga`) |
| Le tre edizioni sono rappresentabili | Sì: `pulito.edizione` ha 2024, 2025 e 2026; ordini, contratti e visite hanno l'edizione; le date 2024 e 2025 sono quelle dei file (20–22/12/2024, 19–21/12/2025) |
| Visite 2025 (orarie) e future (per scansione) convivono | Sì: `pulito.visita_oraria` e `pulito.visita`, lette insieme da `pulito.visite_per_ora` |
| Prova inversa: ogni colonna dei file ha un posto nel grezzo | Sì: 87 colonne in 6 file CSV e 6 fogli (11 + 11 della biglietteria, 5, 4, 4, 9; poi 7, 6, 6, 15, 7 e 2 dei fogli), tutte nelle tabelle del §8 del dizionario, e ogni colonna del grezzo citata nel §8 esiste nella sua tabella. Controllato con uno script, fuori dal repository, che confronta le intestazioni del `LEGGIMI.md` di `dati/originali/` con il §8: 0 errori |
| Ogni tabella ha la chiave primaria, ogni chiave esterna punta a qualcosa | Sì: lo stesso script legge le 34 tabelle e le 33 chiavi esterne del dizionario; ogni tabella ha una colonna `PK` e ogni `FK` punta a una colonna `PK` o `UQ` che esiste: 0 errori |
| Rimetti il difetto (tre prove su una copia del dizionario) | Tolta la riga `Codice sconto` dal §8: «colonna senza posto», uscita 1. Chiave esterna verso `pulito.varco.codicex`: «FK verso niente», uscita 1. Colonna `posizione` rinominata nel grezzo: «grezzo inesistente», uscita 1. Sul file vero: 0 errori, uscita 0 |
| I diagrammi Mermaid si disegnano | Sì: i quattro blocchi (uno di flusso e tre `erDiagram`) si disegnano senza errori con la riga di comando di Mermaid; ho guardato l'immagine dell'area fiera. L'anteprima su GitHub va guardata nella pull request |
| Comando di prova della task | `grep -c '^erDiagram' docs/lavoro-svolto/M2/diagramma-er.md` → 3; `grep -c '^\| ' docs/lavoro-svolto/M2/dizionario-dati.md` → 364 righe di tabella |
| Cosa non ho potuto provare | Lo schema vero: niente SQL in questa task (è M2 - T3). L'anteprima nella pull request la guardo dopo il push |

## Cosa ho deciso

1. **Chiavi naturali del cliente quando sono uniche e stabili**: `ID biglietto`, `ID ordine`, `codice_stand`,
`id_espositore`, `id_contratto`, (`id_contratto`, `riga`). Sono uniche nei file (vedi sopra), sono quelle che
usano l'API (M1 - T5) e la coda anomalie, e un codice come `C2025-0094` si legge da solo. Chiavi progressive
(`bigint`) solo dove il cliente non ne dà una: ingressi, visite per scansione, utenti, quarantena e righe ricevute
dall'API. Per i tipi di biglietto un codice nostro corto (`intero`, `family`…), perché il nome cambia fra il 2024 e il
2025.
2. **Grezzo: una tabella per fonte, tutto testo, chiave (`file_origine`, `numero_riga`).** È la copia fedele: nessuna
conversione, il vuoto resta vuoto, e la quarantena può indicare la riga esatta. La biglietteria è una tabella sola per
i due anni perché le colonne sono le stesse; i tornelli sono due tabelle perché i formati sono diversi, e la
conversione sta nell'adattatore (decisioni §3).
3. **Nomi italiani anche nel grezzo.** Le intestazioni inglesi di `tornelli_2025.csv` diventano `istante_utc`,
`codice_biglietto`, `codice_varco`, `esito`; il nome originale è citato nel dizionario. I valori non cambiano.
4. **Visite: due tabelle e una vista, non una tabella con la granularità.** Le due granularità hanno chiavi e vincoli
diversi: per i conteggi orari la chiave è stand, giorno, ora e lo 0 è un valore vero; per le scansioni c'è una riga per
visita, il vincolo unico su biglietto, stand e giorno vale solo quando il biglietto c'è (le visite simulate sono
anonime) e conta l'ora del server. In una tabella sola servirebbero colonne vuote a metà e vincoli condizionati. La vista
`pulito.visite_per_ora` le legge insieme, con la colonna `granularita` che ricorda che i due insiemi non si confrontano
senza una regola (Q-VIS-06).
5. **Ingressi: grezzo come arriva, pulito in un solo formato.** Il pulito ha `istante` in `timestamptz`, `accettato`
sì/no, `tipo_passaggio` (ingresso, rientro, doppia lettura, componente del gruppo, rifiutato), `persone_contate`
(Family = 4 solo sulla prima lettura del giorno), il padiglione del varco e `origine`. Le letture rifiutate restano nel
pulito con `accettato` falso; quelle con un codice che non esiste vanno in quarantena (Q-TOR-06), così la chiave
esterna verso il biglietto vale sempre. `giorno` è una colonna perché serve alla «prima lettura del giorno» in ora
italiana.
6. **Un ordine e un biglietto.** `Data acquisto`, `Canale` e `Codice sconto` sono dell'ordine (uguali in tutti i
biglietti dell'ordine); tipo, giorno, prezzo, persone, fascia e provincia sono del biglietto. L'abbonamento ha
`giorno_valido` vuoto e il tipo dice `validita` = `edizione`.
7. **Tutela dei minori nel dato.** `pulito.biglietto.trattato_come_minore` dice, con le regole Q-BIG-03…05, a quali
biglietti non si associano dati personali. Le visite non hanno dati personali: solo il codice del biglietto.
8. **Aggancio dei contratti 2024 in una tabella a sé** (`commerciale.aggancio_contratto_2024`), con il metodo e la
regola usati: il contratto resta com'è, l'aggancio si rilancia (M2 - T8) e quello che non si aggancia va in quarantena
come collegamento, mai come contratto (Q-COM-06).
9. **Quarantena unica** per tutte le fonti, con la riga com'era (`contenuto_grezzo`), il riferimento alla riga del
grezzo e `parte` per quando va in quarantena solo un pezzo (il pagamento o l'aggancio, non il contratto). Una riga
per riga grezza, parte e regola: il totale delle righe in quarantena conta le righe distinte (M1 - T4, «Precedenza»).
10. **Parametri dell'edizione in `pulito.edizione`**: date di apertura, `data_limite_vendite` (vuota, C8) e
`scadenza_prelazione` (C6), come in `GET /api/listino`. La scadenza del saldo non si salva: si calcola.
11. **`origine` su ingressi e visite** (`reale` o `simulatore`, predefinita `reale`) e `scansionato_da` sulle visite,
come nella decisione del 2/11.

## Cosa resta aperto

- **Colonne delle tabelle commerciali:** le scrive Andrea Asselle in M2 - T2. Qui ci sono solo le chiavi; due sono
proposte da confermare con lei: `voce_listino` con chiave (`edizione`, `codice`) e `prelazione` con chiave
(`edizione`, `codice_stand`). Da decidere anche come `riga_contratto.codice_voce` si collega al listino, che esiste
solo per il 2026 mentre le righe sono del 2024 e del 2025.
- **Vincolo «un contratto per stand ed edizione» e preventivi annullati:** se un preventivo annullato resta come
contratto `annullato`, il vincolo unico va limitato ai contratti non annullati (indice parziale in M2 - T3).
- **Ruoli e accessi:** la matrice di M1 - T3 non c'è ancora e può cambiare i quattro ruoli; come si autenticano staff
ed espositori sul web lo decide M7 - T1 (oggi nessuna colonna per password o chiavi).
- **Contatti 2025:** `grezzo.contatti_stand_2025` c'è solo perché ogni colonna abbia un posto e resta vuota fino a
M2 - T15. Se si decide di non caricarli mai, la tabella si può togliere in M2 - T3.
- **Date del 2026 (C3)** e **capienze dei padiglioni (C2, M2 - T5):** le colonne ci sono, i valori arrivano dal cliente.
- **`pulito.ingresso.codice_padiglione`** ripete il padiglione del varco perché la task lo chiede nel pulito: in M2 - T3
serve un controllo che sia sempre uguale a quello di `pulito.varco`.
- **Granularità della quarantena:** una riga per riga grezza, parte e regola è una mia proposta; la conferma M2 - T10.
- **Colonne dei file che non so dove mettere:** nessuna. L'unica scelta da confermare è il foglio `LEGGIMI` dell'xlsx,
che ho messo nel grezzo (`grezzo.leggimi_commerciale`) ma non nel pulito, perché descrive gli altri fogli e non
contiene dati.

## Schema v1 (M2 - T4, 6/11/2026)

Aggiornamento di Firas Yousfi. I diagrammi sopra mostrano lo schema v1, cioè le migrazioni V001–V008. Rispetto alla v0 sono cambiati:

| Tabella | Cosa cambia |
|---|---|
| `edizione` | Quattro parametri nuovi: validità del preventivo, soglia dello sconto, soglia dell'avviso sulle presenze, aliquota IVA |
| `contratto` | Colonna `creato_il` |
| `aggancio_contratto_2024` | `metodo` ammette anche `conferma_cliente` |
| `ingresso` | `persone_contate` vale 1 per `ingresso` e `componente_gruppo`, 0 per gli altri tipi di passaggio |
| `padiglione` | Nessuna colonna nuova: la capienza ha valori provvisori, che sono dati |
| `ruolo` | Le quattro righe sono scritte da V008 (non si vedono nel diagramma) |

Nessuna tabella nuova, nessuna tolta, nessuna colonna rinominata: 34 tabelle e una vista. Le sezioni «Cosa ho fatto», «Come l'ho provato», «Cosa ho deciso» e «Cosa resta aperto» sopra sono il resoconto di M2 - T1 e non si riscrivono: dove dicono altro, valgono questa sezione e il dizionario. Il resoconto del congelamento è in `docs/lavoro-svolto/M2/congelamento-schema-v1.md`.
