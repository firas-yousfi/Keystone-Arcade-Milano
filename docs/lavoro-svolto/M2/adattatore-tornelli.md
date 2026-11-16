# M2 - T7 · Adattatore tornelli 2024-25

Autore: Vincenzo Angellotti (BID) · fatto il 16/11/2026 (entro 11/11) · ramo `m2-t7-adattatore-tornelli-2024-25`

L'adattatore porta i passaggi ai varchi del 2024 e del 2025 nel database di sviluppo. Fa una copia fedele nel grezzo
(una tabella per anno), applica le regole di qualità `Q-TOR-…`, scrive un solo formato in `pulito.ingresso` e mette da
parte in quarantena le letture da scartare. Scrive anche i contatori per regola che servono al rapporto di M2 - T16. È
scritto in Node.js (decisione del 2/11/2026), sta in `caricamento/tornelli/` e si rilancia con un comando solo. Come si
usa: `caricamento/tornelli/LEGGIMI.md`.

## 1. Cosa ho fatto

- **Grezzo.** `grezzo.tornelli_2024` e `grezzo.tornelli_2025` sono copie fedeli dei due file: tutte le colonne come testo,
  con `file_origine` e `numero_riga`. La prova controlla riga per riga che il testo nel database sia uguale alla riga
  del file.
- **Un formato solo.** L'istante e il giorno sono in ora italiana. Il 2024 si legge come ora locale e il 2025 come UTC;
  per tutti e due la conversione usa il fuso `Europe/Rome` del database, non un «+1» fisso. Il varco ha il trattino
  (`P1 Nord` → `P1-Nord`), l'esito diventa `accettato` sì/no (`1`/`OK` → sì), poi c'è il padiglione del varco e
  `origine = reale`. Tutte le letture sono di dicembre, quindi nessuna cade nel cambio d'ora (la prova lo controlla).
- **Varchi e padiglioni.** I 4 varchi stanno in `caricamento/tornelli/varchi.csv`, con il loro padiglione e il nome del
  padiglione preso dalla `Planimetria` del file commerciale. L'adattatore scrive in `pulito.varco` e `pulito.padiglione`
  solo quelli che mancano (`ON CONFLICT DO NOTHING`), senza capienza. Se ne trova uno con un altro nome, si ferma.
- **Regole.** Le 14 regole `Q-TOR-01` … `Q-TOR-14` di M1 - T4 sono in `qualita.regola` e si applicano una per una in
  `sql/03-regole.sql`.
- **Pulito.** `pulito.ingresso` ha una riga per ogni lettura che non va in quarantena, con `tipo_passaggio` (`ingresso`,
  `componente_gruppo`, `rientro`, `doppia_lettura`, `rifiutato`). `persone_contate` vale 1 per `ingresso` e
  `componente_gruppo` e 0 per gli altri tipi (regola del cliente del 5/11, vincolo di V008). Il pulito si aggiorna e
  non si cancella: ogni lettura tiene il suo `id_ingresso`.
- **Quarantena.** In `quarantena.riga_quarantena` vanno le letture con un codice che non esiste nella biglietteria
  dello stesso anno (`Q-TOR-06`), con il motivo e il codice letto. Andrebbero lì anche quelle nel giorno sbagliato
  (`Q-TOR-07`) e i Business Day fuori dal venerdì mattina (`Q-TOR-08`), ma sui file del cliente queste due regole danno
  zero.
- **Contatori.** In `qualita.conteggio_regola`, per `tornelli_2024` e `tornelli_2025`, ci sono le righe viste, corrette e
  in quarantena di tutte le 14 regole, anche quando sono zero.
- **Ripetibile.** Ogni file si carica dentro una sola transazione. Due lanci di fila danno lo stesso database (§4).

## 2. Come si rilancia

```
cd db
docker compose up -d --wait
bash applica.sh                         # V001–V009
cd ../caricamento
npm install                             # una volta: pg 8.23.1 dentro caricamento/
npm run biglietteria                    # M2 - T6: i codici si controllano lì
npm run tornelli                        # i due file di dati/originali/
npm run tornelli:prova -- --tutto
```

La finestra delle doppie letture è di **10 secondi** (`FINESTRA_SECONDI` in `carica.mjs`). Per un lancio si può
cambiare con `--finestra=N`.

## 3. Le regole applicate, con i conteggi

Per ogni regola ci sono tre numeri: **viste · corrette · in quarantena**, letti da `qualita.conteggio_regola`.

| Regola | Cosa fa | 2024 | 2025 |
|---|---|---|---|
| `Q-TOR-01` | formato unico | 46.824 · 46.824 · 0 | 55.992 · 55.992 · 0 |
| `Q-TOR-02` | varco 2024 con lo spazio → con il trattino | 46.824 · 46.824 · 0 | 0 · 0 · 0 |
| `Q-TOR-03` | data e ora locali 2024 → istante | 46.824 · 46.824 · 0 | 0 · 0 · 0 |
| `Q-TOR-04` | istante UTC 2025 → ora italiana | 0 · 0 · 0 | 55.992 · 55.992 · 0 |
| `Q-TOR-05` | lettura rifiutata: si salva, non è un ingresso | 230 · 195 · 0 | 256 · 221 · 0 |
| `Q-TOR-06` | codice assente in biglietteria → quarantena | 35 · 0 · 35 | 35 · 0 · 35 |
| `Q-TOR-07` | biglietto giornaliero nel giorno sbagliato → quarantena | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-TOR-08` | Business Day fuori dal venerdì fino alle 12:00 → quarantena | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-TOR-09` | doppia lettura entro 10 s, stesso codice e varco | 924 · 924 · 0 | 1.117 · 1.117 · 0 |
| `Q-TOR-10` | altra lettura nel giorno di un biglietto non Family → rientro | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-TOR-11` | altra lettura nel giorno di un Family → componente del gruppo | 6.232 · 6.232 · 0 | 7.521 · 7.521 · 0 |
| `Q-TOR-12` | prima lettura del giorno di un abbonamento (solo segnalata) | 10.406 · 0 · 0 | 12.612 · 0 · 0 |
| `Q-TOR-13` | nei file non ci sono uscite (solo segnalata) | 46.824 · 0 · 0 | 55.992 · 0 · 0 |
| `Q-TOR-14` | lettura prima dell'acquisto (solo segnalata) | 6.042 · 0 · 0 | 7.488 · 0 · 0 |

Le 230 e 256 rifiutate sono 195 e 221 nel pulito come `rifiutato`, più le 35 per anno con codice assente. Quelle 35 sono
tutte rifiutate e vanno in quarantena: non si contano due volte. `Q-TOR-10` dà zero perché tutte le letture valide in
più nello stesso giorno sono di biglietti Family. `Q-TOR-14` dà gli stessi 6.042 e 7.488 di M1 - T4.

### I numeri del «Fatto quando»

| | 2024 | 2025 | Atteso |
|---|---|---|---|
| Righe nel grezzo | 46.824 | 55.992 | 46.824 e 55.992 ✓ |
| Accettate · rifiutate | 46.594 · 230 | 55.736 · 256 | ✓ |
| Codici assenti, tutti rifiutati, in quarantena | 35 | 35 | 35 per anno ✓ |
| Ingressi + doppie + componenti + rifiutate | 39.438 + 924 + 6.232 + 230 = 46.824 | 47.098 + 1.117 + 7.521 + 256 = 55.992 | ✓ |
| Presenze (`sum(persone_contate)`) | 45.670 | 54.619 | ✓ |
| Persone entrate almeno una volta | 41.434 | 49.441 | ✓ |
| Righe nel pulito + quarantena | 46.789 + 35 | 55.957 + 35 | nessuna riga persa ✓ |
| Doppie letture con la finestra a 6 s | 918 | 1.115 | ✓ |

Il comando di prova della task usa `edizione`, che non esiste né nel grezzo né in `pulito.ingresso`: l'anno lo dicono il
nome della tabella del grezzo e la colonna `fonte` del pulito. Le query con i nomi veri sono nel `LEGGIMI.md`.

## 4. Come l'ho provato

Ho provato su PostgreSQL 18.7 in Docker e Node 24.16.0, su Windows, partendo da un database con V001–V009 appena
applicate. L'ordine è stato: `npm run biglietteria`, due lanci di `npm run tornelli`, `npm run tornelli:prova -- --tutto`.

1. **Due lanci.** I due lanci di `npm run tornelli` hanno stampato esattamente lo stesso testo (confrontato con `diff`).
2. **La prova (66 controlli, esce con 0).** La prova ricalcola dai CSV dei tornelli e della biglietteria quello che deve
   esserci nel database, con un codice in JavaScript che non usa l'SQL dell'adattatore. Poi lo confronta lettura per
   lettura: istante, giorno, varco, padiglione, esito, passaggio e persone. Controlla anche il grezzo riga per riga,
   la quarantena (righe e motivo), i contatori, le regole contro il documento di M1 e i varchi contro `varchi.csv`.
3. **Rimetto il difetto.** In una transazione che poi si annulla, la prova rimette nove difetti, uno alla volta: una
   lettura persa dal pulito, un «+1» fisso al posto del fuso, una doppia lettura contata come componente del gruppo,
   una rifiutata diventata accettata, un esito cambiato nel grezzo, un varco nel padiglione sbagliato, una riga di
   quarantena tolta, un contatore sbagliato, una regola con un altro trattamento. Ogni volta il controllo giusto diventa
   rosso, e annullati i difetti tornano tutti verdi.
4. **Rilancio.** C'è un'impronta (md5) di tutto quello che l'adattatore scrive (grezzo, pulito, varchi, padiglioni,
   quarantena, contatori, regole), senza le date di lavoro. Dopo due lanci di fila è identica: 205.681 righe.
5. **Finestra a 6 secondi**, senza salvare: le doppie letture sono 918 e 1.115 e nel database non resta niente.
6. **Il codice inventato, come chiede la task.** Ho fatto una copia di `tornelli_2025.csv` in una cartella temporanea,
   fuori da `dati/originali/`, e ho aggiunto la lettura accettata `2025-12-20T10:00:00Z,T25999999,P1-Nord,OK`. La
   quarantena dei tornelli 2025 passa da 35 a 36 (riga 55.993, `Q-TOR-06`), con il motivo «Il codice letto al varco non
   è fra i biglietti venduti per questa edizione: tentativo respinto, non è un ingresso — codice «T25999999», lettura
   accettata dal varco». Il pulito resta di 55.957 righe.
7. **Il database torna com'era.** Alla fine la prova ricarica i file veri. L'impronta è quella di prima e tutti i
   controlli sui dati ripassano.

Due correzioni alla prova, fatte durante questo giro (`caricamento/tornelli/prova.mjs`):

- Il controllo «pulito lettura per lettura» preparava il messaggio di errore anche quando tutto tornava, e leggeva
  `attese[-1].riga`: la prova si interrompeva proprio quando il pulito era giusto. Ora il messaggio si prepara solo se
  c'è una riga diversa. Ho protetto allo stesso modo il confronto del grezzo (`letture[i]?.linea`).
- Il difetto «una regola con un altro trattamento» portava `Q-TOR-06` a `regola` ma le lasciava il motivo. Il vincolo
  `ck_regola_motivo` (V004) lo rifiutava prima che la prova potesse controllarlo. Ora il difetto toglie anche il motivo,
  così è una regola valida per lo schema ma diversa da quella di M1, e la prova se ne accorge.

## 5. Le scelte che ho fatto

1. **Finestra delle doppie letture: 10 secondi.** Con 10 secondi tornano i numeri dell'analisi (§9.3), 924 e 1.117, e il
   cliente ha confermato le doppie letture entro 10 secondi (risposte del 5/11). Con 6 secondi, la soglia scritta
   nell'analisi, sarebbero 918 e 1.115. È un parametro (`--finestra=N`). Ogni lettura si confronta con la lettura
   accettata precedente dello stesso codice allo stesso varco, anche se quella era a sua volta doppia.
2. **Ordine delle regole.** Prima il codice assente (quarantena, qualunque sia l'esito), poi rifiutate, giorno sbagliato
   e Business Day. Sulle letture che restano si applicano doppie letture, ingresso e componenti del gruppo. Una riga
   così finisce in un posto solo: o nel pulito o in quarantena.
3. **Business Day fino alle 12:00, minuto 12:00 compreso** (regola del cliente del 5/11), non fino alle 13:00 come nel
   documento di M1 - T4. Sui dati dà zero in tutti e due i casi.
4. **Il Family.** Ogni sua lettura valida pesa 1, fino a `Persone` letture al giorno: la prima è `ingresso`, le altre
   sono `componente_gruppo`. Oltre `Persone` sarebbe un `rientro` da 0, ma sui dati non succede mai.
5. **Il pulito si aggiorna, non si cancella e riscrive**, come nella biglietteria: le viste e le altre tabelle possono
   puntare a `id_ingresso`. Una riga di quarantena già gestita dall'ufficio non perde il suo stato.
6. **Nessuna conversione di nascosto.** Una riga che non si legge (data, ora, varco o esito fuori formato) ferma il
   caricamento con il numero della riga, perché nessuna regola di M1 dice come trattarla. Lo stesso vale per
   un'intestazione diversa, per le virgolette o per un file che non è UTF-8.

## 6. Cosa resta aperto

1. **`Q-TOR-08` nel documento di M1 - T4** dice ancora 13:00; l'adattatore usa le 12:00 del cliente. Il documento non
   l'ho riscritto: va aggiornato in M2 - T10, con Firas.
2. **Fine riga su Windows (riguarda M2 - T6).** Con `core.autocrlf=true`, Git scrive `caricamento/biglietteria/province.csv`
   sul disco con `\r\n`. `biglietteria/carica.mjs` divide solo su `\n`, vede l'intestazione `nome;sigla\r` e si ferma
   con «province.csv: intestazione inattesa». Sul mio computer ho riportato la copia locale a `\n` (per Git non cambia
   niente: è `i/lf w/lf`). La correzione vera va proposta a Firas: o una riga in `.gitattributes`
   (`caricamento/**/*.csv text eol=lf`), o la divisione su `/\r?\n/` nel caricatore della biglietteria. I file del
   cliente non hanno il problema, perché sono già protetti da `dati/originali/** -text`, e il caricatore dei tornelli
   gestisce già `\r\n`.
3. **Il 2026** arriva dall'API (M7), non da un file: `pulito.ingresso.fonte` ammette `api`, ma qui non è provato.
4. **Presenze contemporanee e permanenza** non sono calcolate qui: nei file ci sono solo ingressi (`Q-TOR-13`) e i KPI
   sono viste (M2 - T11 e T13).
5. **Una lettura con un biglietto messo in quarantena dalla biglietteria** risulterebbe «codice assente» (`Q-TOR-06`).
   Oggi la quarantena della biglietteria è vuota, quindi il caso non c'è.
6. **Domanda C12** (perché 230 e 256 letture sono rifiutate): l'adattatore le salva come `rifiutato`, ma il motivo dei
   rifiuti lo può dire solo il cliente.
