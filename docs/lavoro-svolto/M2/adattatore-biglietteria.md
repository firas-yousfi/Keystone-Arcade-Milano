# M2 - T6 · Adattatore biglietteria 2024-25

Autore: Firas Yousfi (la task è assegnata a Vincenzo Angellotti, BID) · fatto l'8/11/2026 · ramo `m2-t6-adattatore-biglietteria-2024-25`

L'adattatore porta la biglietteria 2024 e 2025 nel database di sviluppo: copia fedele nel grezzo, regole di qualità `Q-BIG-…`, pulito e quarantena, con i contatori per regola che servono al rapporto di M2 - T16. È scritto in Node.js (decisione del 2/11/2026), sta in `caricamento/biglietteria/` e si rilancia con un comando solo. Come si usa: `caricamento/biglietteria/LEGGIMI.md`.

## 1. Cosa ho fatto

- **Grezzo.** `grezzo.biglietteria` ha una copia fedele dei due file: tutte le colonne come testo, `file_origine` e `numero_riga`, i vuoti come testo vuoto, nessuna conversione. Ho controllato riga per riga che il testo nel database sia uguale alla riga del file.
- **Regole.** Le 19 regole `Q-BIG-01` … `Q-BIG-19` di M1 - T4 sono in `qualita.regola`, con gli stessi codici, trattamento, motivo e stato del documento (la prova li confronta con il documento). Ne ho aggiunte tre, `Q-BIG-20`, `Q-BIG-21` e `Q-BIG-22`, per le righe che nessuna regola di M1 sa correggere (§4). Le regole si applicano una per una in `sql/03-regole.sql`.
- **Pulito.** `pulito.ordine` (47.000 ordini), `pulito.biglietto` (78.275 biglietti) e `pulito.tipo_biglietto` con la mappatura degli 8 tipi (nome 2024 → nome 2025). Le righe di `pulito.edizione` per il 2024 (20–22/12/2024) e il 2025 (19–21/12/2025) le scrive l'adattatore se mancano, con `ON CONFLICT (anno) DO NOTHING`.
- **Quarantena.** `quarantena.riga_quarantena`, una riga per ogni regola che manda in quarantena una riga del file, con il motivo in italiano (il motivo della regola più il valore che l'ha fatta scattare) e la proposta. Sui due file del cliente le righe in quarantena sono **zero**: nessuna delle cinque regole di quarantena scatta.
- **Contatori.** `qualita.conteggio_regola`: per ogni fonte (`biglietteria_2024`, `biglietteria_2025`) e per ognuna delle 22 regole, righe viste, corrette e in quarantena, anche quando sono zero. La tabella non c'era nello schema v1: l'ha aggiunta la migrazione `V009`, con il sì di Firas (`docs/decisioni/2026-11-08-contatori-e-chiave-di-quarantena.md`).
- **Ripetibile.** Ogni file si carica dentro una sola transazione. Lanciato due volte dà lo stesso database (§5).

## 2. Come si rilancia

```
cd caricamento
npm install                    # una volta: installa pg 8.23.1 dentro caricamento/
npm run biglietteria           # carica i due file di dati/originali/ (pochi secondi)
npm run biglietteria:prova -- --tutto
```

Il database deve essere acceso e con V001–V009 (`db/LEGGIMI.md`). Per il 2026 vale lo stesso comando con un file `biglietteria_2026.csv` (e `pulito.edizione` già scritta da M2 - T9): non l'ho potuto provare, perché il file non c'è.

## 3. Le regole applicate, con i conteggi

Per ogni regola e per ogni fonte, tre numeri: **viste · corrette · in quarantena**.

- **viste**: righe del file per cui la condizione della regola è vera (la colonna «Righe osservate» di M1 - T4). Una riga conta in ogni regola che la riguarda.
- **corrette**: fra le viste, quelle in cui la regola ha cambiato un valore o ha scritto una decisione nel pulito. Per le regole che confermano soltanto un valore (il prezzo già netto di `EARLY10`, la fascia del titolare che non è l'età di chi entra) le corrette sono zero.
- **in quarantena**: fra le viste, quelle mandate in quarantena da questa regola.

| Regola | Trattamento | 2024 | 2025 |
|---|---|---|---|
| `Q-BIG-01` tipo 2024 → nome 2025 | correggi | 35.719 · 35.719 · 0 | 0 · 0 · 0 |
| `Q-BIG-02` tipo sconosciuto | quarantena | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-BIG-03` fascia vuota → «non indicata», trattata come minore | regola | 1.382 · 1.315 · 0 | 1.719 · 1.637 · 0 |
| `Q-BIG-04` fascia «famiglia» → minore | regola | 2.327 · 2.327 · 0 | 2.794 · 2.794 · 0 |
| `Q-BIG-05` Business Day e Accredito stampa senza fascia → adulto | regola | 67 · 67 · 0 | 82 · 82 · 0 |
| `Q-BIG-06` fascia del titolare ≠ età reale (solo segnalata) | regola | 3.340 · 0 · 0 | 3.944 · 0 · 0 |
| `Q-BIG-07` provincia scritta con il nome → sigla | correggi | 13.383 · 13.383 · 0 | 16.133 · 16.133 · 0 |
| `Q-BIG-08` provincia non riconosciuta | quarantena | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-BIG-09` provincia vuota → «non indicata» | regola | 2.158 · 2.158 · 0 | 2.525 · 2.525 · 0 |
| `Q-BIG-10` «3 giorni» → abbonamento, giorno valido vuoto | regola | 5.602 · 5.602 · 0 | 6.815 · 6.815 · 0 |
| `Q-BIG-11` giorno valido `gg/mm/aaaa` → data | correggi | 30.117 · 30.117 · 0 | 35.741 · 35.741 · 0 |
| `Q-BIG-12` data di acquisto → istante in ora italiana | correggi | 35.719 · 35.719 · 0 | 42.556 · 42.556 · 0 |
| `Q-BIG-13` prezzo con la virgola → numero | correggi | 35.719 · 35.719 · 0 | 42.556 · 42.556 · 0 |
| `Q-BIG-14` `EARLY10`: il prezzo è già netto | regola | 3.124 · 0 · 0 | 3.708 · 0 · 0 |
| `Q-BIG-15` `SCUOLA` e `STUDENTI`: nessuno sconto | regola | 6.184 · 0 · 0 | 7.562 · 0 · 0 |
| `Q-BIG-16` biglietto gratuito con un codice sconto | regola | 678 · 0 · 0 | 760 · 0 · 0 |
| `Q-BIG-17` Family: `Persone` = 4 | regola | 2.420 · 0 · 0 | 2.901 · 0 · 0 |
| `Q-BIG-18` codifica: UTF-8, nessun carattere sostituito | correggi | 35.719 · 0 · 0 | 42.556 · 1.663 · 0 |
| `Q-BIG-19` `NA` è Napoli, non un vuoto | regola | 442 · 0 · 0 | 535 · 0 · 0 |
| `Q-BIG-20` campo obbligatorio vuoto (nuova) | quarantena | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-BIG-21` valore illeggibile o non ammesso (nuova) | quarantena | 0 · 0 · 0 | 0 · 0 · 0 |
| `Q-BIG-22` identificativo ripetuto o ordine incoerente (nuova) | quarantena | 0 · 0 · 0 | 0 · 0 · 0 |

I numeri sono quelli della tabella `qualita.conteggio_regola`. Quelli di `Q-BIG-01` … `Q-BIG-19` sono uguali alla colonna «Righe osservate» di M1 - T4 (la prova li legge dal documento e li confronta). Tre note per leggerli:

- `Q-BIG-03` vede 1.382 e 1.719 righe e ne corregge 1.315 e 1.637: le altre 67 e 82 sono quelle di `Q-BIG-05`, che prevale (il titolare di un Business Day o di un Accredito stampa si considera adulto).
- `Q-BIG-18` vede tutte le righe e corregge quelle con caratteri non ASCII: nessuna nel 2024 (il file è ASCII) e 1.663 nel 2025, che sono i biglietti «Business Day (venerdì mattina)».
- `Q-BIG-19`: le righe con la provincia `NA` scritta così sono 442 e 535 e restano `NA`; le righe con provincia vuota, che sono un'altra cosa, restano senza provincia (2.158 e 2.525). Con le grafie «Napoli» e «NAPOLI» le righe con provincia `NA` nel pulito sono 679 e 855.

### Cosa c'è nel database

| | 2024 | 2025 |
|---|---|---|
| Righe nel grezzo | 35.719 | 42.556 |
| Ordini | 21.500 | 25.500 |
| Biglietti nel pulito | 35.719 | 42.556 |
| Righe in quarantena | 0 | 0 |
| Somma di `Persone` nel pulito | 42.979 | 51.259 |
| Righe con `Persone` = 4, tutte Family | 2.420 | 2.901 |
| Giorno valido «3 giorni» = abbonamenti = `giorno_valido` vuoto nel pulito | 5.602 | 6.815 |
| Primo e ultimo acquisto (ora italiana) | 03/07/2024 07:57 – 22/12/2024 16:00 | 02/07/2025 07:41 – 21/12/2025 16:00 |

Righe grezze = righe pulite + righe in quarantena, per ogni anno. Gli ID biglietto sono distinti dentro ogni file e anche fra i due anni (78.275 in tutto).

## 4. Le scelte che ho fatto

**La fascia d'età (per il testo della pull request).**

| Caso | Nel pulito `fascia_eta` | `trattato_come_minore` | Righe 2024 · 2025 |
|---|---|---|---|
| Fascia 0-7, 8-13, 14-17 | quella del file | sì | 13.115 · 15.384 |
| Fascia «famiglia» (solo Family) | `famiglia` | sì | 2.327 · 2.794 |
| Fascia vuota | `non indicata` | sì | 1.315 · 1.637 |
| Fascia vuota, Business Day o Accredito stampa | `non indicata` | **no** (adulto) | 67 · 82 |
| Fasce 18-24 e oltre | quella del file | no | il resto |

In tutto i biglietti trattati come minori sono 16.757 nel 2024 e 19.815 nel 2025. «Non indicata» non entra mai nelle fasce 0-17 dei conteggi per età: le due cose (i numeri e la tutela dei dati) restano separate, come in M1 - T4. Le persone coperte dalle fasce vuote sono 1.661 e 2.040, come nell'analisi. Fra le fasce vuote ci sono anche 93 e 107 Family: restano «non indicata» e minori, come tutte le fasce vuote.

**Altre scelte.**

1. **Tre regole nuove.** La task manda in quarantena «campo obbligatorio vuoto, prezzo non numerico, tipo sconosciuto», ma in M1 - T4 ci sono solo il tipo (`Q-BIG-02`) e la provincia (`Q-BIG-08`). Ho aggiunto: `Q-BIG-20` (un campo obbligatorio è vuoto: `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`, `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`); `Q-BIG-21` (un valore non si legge o non è ammesso: data o prezzo illeggibili, `Persone` non intero positivo o diverso da quelle del tipo, `Canale` o fascia fuori elenco, `Giorno valido` che non è una data né «3 giorni» o non è adatto al tipo); `Q-BIG-22` (`ID biglietto` ripetuto, già usato in un'altra edizione, o un ordine con data, canale o codice sconto diversi fra i suoi biglietti). Se un identificativo è ripetuto o un ordine è incoerente non si sa quale riga è giusta: vanno in quarantena **tutte** le righe coinvolte. Un campo di soli spazi conta come vuoto. Non toccano nessuna riga dei file del cliente (contano zero).
2. **Il pulito si aggiorna, non si cancella e riscrive.** Gli ingressi ai varchi (M2 - T7) punteranno ai biglietti con una chiave esterna: cancellare e ricaricare farebbe fallire il rilancio.
3. **La quarantena già gestita non si perde.** Se l'ufficio ha già cambiato lo stato di un'anomalia, un nuovo lancio non la tocca; si tolgono solo le `da_gestire` che le regole non trovano più.
4. **`pulito.edizione`: solo anno e giorni.** Gli altri campi restano al valore predefinito, così il risultato non dipende da chi scrive per primo (io o M2 - T9). Di conseguenza `date_confermate` del 2024 e del 2025 è falso (vedi §7).
5. **`fonte` porta l'anno** (`biglietteria_2024`), come `tornelli_2025` e `visite_stand_2025`; la query di prova della task con `fonte = 'biglietteria'` diventa `LIKE 'biglietteria\_%'`.
6. **Il tipo vuoto è del campo obbligatorio** (`Q-BIG-20`), non del tipo sconosciuto (`Q-BIG-02`), per non contare la stessa riga due volte.
7. **Le province sono un dato.** L'elenco nome → sigla sta in `caricamento/biglietteria/province.csv` (21 righe), non nel codice; la regola è quella di M1: nome in maiuscolo, poi sigla. Una sigla in minuscolo (`mi`) non è nell'elenco delle grafie di M1 e finirebbe in quarantena (`Q-BIG-08`).
8. **Date.** `Data acquisto` è convertita da ora italiana (Europe/Rome) a istante. Nei due file nessun acquisto cade nell'ora ambigua del cambio d'ora (la prova lo controlla), quindi la conversione non ha casi dubbi.
9. **Un solo lancio alla volta** (blocco consultivo del database) e **nessuna conversione di nascosto**: un file che non è UTF-8, con virgolette, con un numero sbagliato di colonne o con un'intestazione diversa ferma il caricamento con un messaggio.

## 5. Come l'ho provato

Tutto da `npm run biglietteria:prova -- --tutto` (87 controlli, 26 secondi, esce con 0). La prova ricalcola dai CSV, con un codice che non usa quello dell'adattatore né il suo SQL, quello che deve esserci nel database; le tabelle di M1 (regole, tipi, province) le legge dal documento, non da `province.csv`.

1. **Il database contro il CSV (35 controlli sui dati caricati).** Per ogni anno: righe, ordini e biglietti distinti; grezzo uguale riga per riga al file; somma di `Persone`; `Persone` = 4 solo sul Family; «3 giorni» = abbonamenti = giorno valido vuoto; righe grezze = pulite + quarantena; **ogni biglietto** del pulito uguale a quello calcolato (tipo 2025, giorno, prezzo, persone, fascia, provincia, minore) e **ogni ordine** (canale, sconto, istante d'acquisto controllato con la tabella dei fusi di Node, non con quella del database); i tre giorni validi sono quelli dell'edizione; i contatori di tutte le 22 regole uguali al secondo calcolo e, per `Q-BIG-01` … `Q-BIG-19`, alla colonna «Righe osservate» di M1 - T4. In più: le regole di `qualita.regola` e gli 8 tipi uguali a quelli di M1. Prima di tutto la prova controlla di aver letto le tabelle di M1 (19 regole, 8 tipi, 21 province): un confronto con una tabella vuota passerebbe sempre.
2. **Rimetto il difetto (11 controlli).** In una transazione che si annulla ho messo, uno alla volta, dieci difetti nel database (un biglietto in meno nel pulito, un Family con una persona sola, un prezzo cambiato nel grezzo, un acquisto spostato di un'ora, Monza scritta come Milano, un abbonamento con la data, un titolare senza fascia non più trattato come minore, un contatore sbagliato, una regola con un altro trattamento, una riga in quarantena che il file non giustifica): ogni volta il controllo giusto è diventato rosso. Poi, annullati, i controlli sono tornati tutti verdi.
3. **Rimetto il difetto nel codice.** Sette modifiche al codice dell'adattatore, una alla volta, ognuna seguita dal caricamento e dalla prova: tipo sconosciuto non più in quarantena, provincia sconosciuta non più in quarantena, prezzo vuoto non più campo obbligatorio, virgola del prezzo tolta invece di diventare punto, ora italiana dimenticata (UTC), fascia vuota sempre minore anche per Business e Stampa, Monza con la sigla di Milano. In tutte la prova è diventata rossa (le tre di quarantena solo con `--tutto`, perché i file del cliente non hanno righe da mandarci). Al primo giro un errore nel mio script di prova ha stampato «riusciti» dopo un'interruzione: l'ho corretto, e ora una prova interrotta esce con 1. Dopo ogni modifica i file sono tornati identici agli originali (`cmp`).
4. **Stesso risultato.** Un'impronta di tutto quello che l'adattatore scrive (grezzo, pulito, tipi, edizioni, quarantena con id e `rilevata_il`, contatori, regole; senza le date di lavoro) dopo due lanci di fila: identica (203.626 righe). È identica anche dopo aver ricreato il database da zero.
5. **La riga inventata, come chiede la task.** Su una copia di `biglietteria_2025.csv` in una cartella temporanea ho aggiunto una riga con il tipo «Tipo Inventato»: la quarantena della biglietteria 2025 passa da 0 a 1 riga (`Q-BIG-02`) e il motivo è «Tipo di biglietto sconosciuto: non è nell'elenco dei tipi dell'edizione — Tipo biglietto «Tipo Inventato»». Il pulito resta di 42.556 righe. I file di `dati/originali/` non sono stati toccati.
6. **Righe sbagliate di ogni tipo.** Su un'altra copia: tipo inventato, provincia «Atlantide», prezzo vuoto, prezzo «abc» con `Persone` «x», un `ID biglietto` già presente, un ordine con due canali. Risultato: 8 righe in quarantena (le 7 aggiunte più la riga originale che condivide l'ID), con le regole `Q-BIG-02`, `08`, `20`, `21` e quattro volte `22`; 42.563 righe lette = 42.555 pulite + 8 in quarantena. Poi ricarico i file veri e l'impronta torna quella di prima.
7. **Il rilancio con i tornelli già caricati.** Con un ingresso di prova che punta a `T24000001` il rilancio riesce e non cambia niente; con un file da cui quel biglietto è tolto il caricamento si ferma con l'errore della chiave esterna e il database resta com'era (78.275 biglietti, 47.000 ordini). Poi ho tolto le righe di prova.
8. **Lo schema.** `bash db/prove/schema-uguale.sh`: il database ricreato da zero due volte con V001–V009 ha lo stesso schema. `db/prove/vincoli.sql` (con i casi nuovi di V009): «TUTTE LE PROVE SONO RIUSCITE». Rimessa la chiave unica vecchia della quarantena in una transazione annullata, la riga 5 del 2025 si scontra con la riga 5 del 2024: il difetto c'era.
9. **Il comando di prova della task**, con i nomi veri delle tabelle, ha dato:

   | Interrogazione | Esito |
   |---|---|
   | righe nel grezzo per `file_origine` | 35.719 (2024) e 42.556 (2025) |
   | `sum(persone)` nel pulito per edizione | 42.979 e 51.259 |
   | righe in quarantena della biglietteria | 0 |

I numeri della task li ho ricalcolati dai CSV e non copiati: tornano tutti (righe, ordini, ID distinti, somme di `Persone`, Family, «3 giorni», fasce vuote e «famiglia», province).

## 6. Come leggere il codice

Per chi consegna e deve saper spiegare ogni riga (`AGENTS.md`): `carica.mjs` legge il file e apre la transazione; i quattro file SQL fanno, in ordine, 1) regole e tipi, 2) la tabella di lavoro con i valori convertiti (le funzioni `leggi_…` danno `NULL` se un valore non si legge), 3) una query per regola che riempie `t_esito` (una riga per ogni regola che riguarda una riga: corretta? in quarantena? motivo?), 4) la scrittura di pulito, quarantena e contatori. Il pulito è l'insieme delle righe che nessuna regola manda in quarantena. `prova.mjs` rifà gli stessi conti in JavaScript con un codice diverso e li confronta.

## 7. Cosa resta aperto

1. **Lo stato di `Q-BIG-01` e `Q-BIG-15`.** Il cliente li ha confermati il 5/11, ma in M1 - T4 e quindi in `qualita.regola` sono ancora `IN ATTESA`: lo schema ammette solo `ASSUNZIONE` e `IN ATTESA`, non «confermata». Ho lasciato i valori di M1. Per M2 - T10: aggiornare lo stato (e, se serve un valore nuovo, una migrazione `V010` con il sì di Firas).
2. **Le regole nuove `Q-BIG-20`, `Q-BIG-21`, `Q-BIG-22`** vanno scritte anche nel documento di M1 - T4 (non l'ho riscritto) e sono da confermare dal team, in particolare «quarantena per tutte le righe coinvolte» in `Q-BIG-22`. Per M2 - T10.
3. **`date_confermate` del 2024 e del 2025 è falso.** Sono edizioni passate con date certe, ma la colonna ha il valore predefinito perché la riga la può scrivere anche M2 - T9 e il risultato non deve dipendere dall'ordine. Se M2 - T9 vuole il vero, lo scrive lei (con un `UPDATE`, perché `DO NOTHING` non cambia le righe esistenti).
4. **Le altre fonti** (M2 - T7, T9, T12) scrivono i contatori in `qualita.conteggio_regola` con la loro `fonte` e la quarantena con la chiave a cinque colonne; la vista `qualita.rapporto` è di M2 - T16. Il numero della prossima migrazione è `V010`.
5. **I codici sconto sconosciuti** (diversi da `EARLY10`, `SCUOLA`, `STUDENTI`) non sono una regola e passano nel pulito com'erano; nessuna riga ne ha. Lo stesso per un prezzo che non corrisponde al listino del tipo (M1 - T4 non ne parla).
6. **Il 2026** (un file a fine giornata) è previsto ma non provato: manca il file. Il caricamento per un'edizione che non è il 2024 o il 2025 si ferma se la riga di `pulito.edizione` non c'è.
7. **Node 20.12** è il minimo che ho scritto nel `package.json` (serve `process.loadEnvFile`); ho provato solo con Node 24.18.1 e PostgreSQL 18 in Docker su Windows.
8. **La prova legge M1 - T4 dal documento**: se la forma delle sue tabelle cambia, la prova si ferma e va aggiornata.
