# M1 - T4 · Regole di qualità

Autore: Vincenzo Angellotti (BID) · fatto il 2/11/2026 · ramo `m1-t4-regole-di-qualita`

L'elenco di ogni anomalia trovata nei file del cliente, con la condizione per riconoscerla e cosa fa il sistema. È
l'elenco che M2 trasforma in codice: le regole di qualità e la quarantena (M2 - T10), gli adattatori (M2 - T6, T7, T9,
T12), la decisione sui contatti (M2 - T15) e il rapporto «anomalie trovate e gestite» (M2 - T16).

**Fonti.** I sette file di `dati/originali/`, letti in sola lettura; analisi §9.1–§9.5 e Appendice A
(`docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`); decisioni §6
(`docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md`); decisioni del 31/10 §3 e dell'1/11 §1–§2 sui
pagamenti; domande al cliente dell'analisi §11.

## Come si legge la tabella

**Trattamento.**

- **correggi**: il valore si trasforma con una regola scritta (formato, tabella di corrispondenza). Il valore
  originale resta nel grezzo.
- **regola**: il valore resta com'è, ma una regola dice come contarlo o come usarlo. «regola (segnala)» vuol dire che
  la riga è valida e il rapporto la mostra, senza correggerla né metterla in quarantena.
- **quarantena**: la riga non entra nel pulito. Va nella coda delle anomalie (M4 - T6) con il motivo scritto qui, e
  l'ufficio la corregge o la esclude.
- **esclusione**: la riga non si carica, e il motivo resta registrato.

**Stato.**

- **ASSUNZIONE**: la regola l'abbiamo scelta noi per poter andare avanti. Fra parentesi c'è la domanda al cliente o al
  docente che la conferma, se esiste.
- **IN ATTESA (Cn)**: la risposta spetta al cliente. Nel codice la regola va tenuta come parametro.

**Condizione.** I nomi delle colonne sono quelli dei file del cliente, scritti esattamente come sono. «Vuoto» vuol
dire stringa vuota `''`: nei file CSV e nei fogli Excel le celle mancanti sono testo vuoto, non celle assenti.

**Precedenza.** Se una riga soddisfa più regole, vince la quarantena. Nel rapporto di M2 - T16 la riga conta in ogni
regola che la riguarda, ma una volta sola nel totale delle righe in quarantena. Per esempio, i 35 codici assenti per
anno sono anche fra le letture rifiutate.

**Righe osservate.** Contate da me sui file, con il metodo descritto in «Come l'ho provato». Dove il mio conteggio
non coincide con l'analisi o con le decisioni, il numero che scrivo è il mio e la differenza sta in «Numeri che non
tornano».

## 1. Biglietteria

Fonti: `biglietteria_2024.csv` (35.719 righe) e `biglietteria_2025.csv` (42.556 righe), separatore `;`.

| Codice | Fonte | Condizione | Trattamento | Motivo in quarantena | Righe osservate | Stato |
|---|---|---|---|---|---|---|
| Q-BIG-01 | `biglietteria_2024.csv`, `Tipo biglietto` | `Tipo biglietto` in (`Intero`, `Ridotto`, `Omaggio U8`, `Abb. 3gg`, `Family`, `Business`, `VIP`, `Stampa`) | correggi: si sostituisce con il nome 2025 della tabella «Tipi di biglietto» qui sotto (8 coppie) | Non va in quarantena: si corregge con la tabella | 2024: 35.719 (tutte) · 2025: 0 | IN ATTESA (C12) |
| Q-BIG-02 | `biglietteria_2024.csv` e `biglietteria_2025.csv`, `Tipo biglietto` | `Tipo biglietto` non è fra gli 8 nomi 2025, dopo Q-BIG-01 | quarantena | Tipo di biglietto sconosciuto: non è nell'elenco dei tipi dell'edizione | 2024: 0 · 2025: 0 | ASSUNZIONE |
| Q-BIG-03 | `Fascia eta titolare` | `Fascia eta titolare` = `''` | regola: la fascia diventa «non indicata». Per la protezione dei dati la riga si tratta come se il titolare fosse minore (nessun dato personale associato). Nei conteggi per età resta «non indicata», non entra in 0–17 | Non va in quarantena: manca solo la fascia | 2024: 1.382 righe (1.661 persone) · 2025: 1.719 righe (2.040 persone) | ASSUNZIONE (C12, D7) |
| Q-BIG-04 | `Fascia eta titolare` | `Fascia eta titolare` = `famiglia` (compare solo sui biglietti Family) | regola: fascia «famiglia (gruppo)», trattata come minore perché il gruppo comprende ragazzi | Non va in quarantena: è il valore usato per i gruppi | 2024: 2.327 · 2025: 2.794 | ASSUNZIONE (C12, D7) |
| Q-BIG-05 | `Tipo biglietto`, `Fascia eta titolare` | `Tipo biglietto` in (`Business Day (venerdì mattina)`, `Accredito stampa`) e `Fascia eta titolare` = `''` | regola: il titolare si considera adulto, perché questi tipi non hanno mai una fascia sotto i 25 anni. Prevale su Q-BIG-03 | Non va in quarantena: la fascia si deduce dal tipo | 2024: 67 (52 Business, 15 Stampa) · 2025: 82 (69 Business Day, 13 Accredito stampa) | ASSUNZIONE (C12) |
| Q-BIG-06 | `Tipo biglietto`, `Fascia eta titolare` | (`Tipo biglietto` = `Giornaliero intero` e `Fascia eta titolare` = `8-13`) oppure (`Tipo biglietto` = `Giornaliero ridotto 8-14 anni` e `Fascia eta titolare` = `14-17`) | regola: la fascia si tiene com'è, ma non si usa come età reale della persona entrata | Non va in quarantena: la fascia è del titolare, non di chi entra | 2024: 1.779 interi 8-13 e 1.561 ridotti 14-17 · 2025: 2.086 e 1.858 | ASSUNZIONE (C12) |
| Q-BIG-07 | `Provincia` | `Provincia` diverso da `''` e non formato da due lettere maiuscole (per esempio `MILANO`, `Milano`, `Monza e Brianza`) | correggi: si porta alla sigla con la tabella «Province» qui sotto (63 grafie per 21 province) | Non va in quarantena: si corregge con la tabella | 2024: 13.383 · 2025: 16.133 | ASSUNZIONE |
| Q-BIG-08 | `Provincia` | `Provincia` diverso da `''` e non presente nella tabella «Province», né come sigla né come nome | quarantena | Provincia non riconosciuta: il valore non corrisponde a nessuna provincia conosciuta | 2024: 0 · 2025: 0 | ASSUNZIONE |
| Q-BIG-09 | `Provincia` | `Provincia` = `''` | regola: provincia «non indicata», voce a parte nei report per provincia. Non si ricava da altre righe | Non va in quarantena: manca solo la provincia | 2024: 2.158 · 2025: 2.525 | ASSUNZIONE |
| Q-BIG-10 | `Giorno valido` | `Giorno valido` = `3 giorni` (tutti e soli i biglietti `Abb. 3gg` e `Abbonamento 3 giorni`) | regola: il biglietto vale in tutti i giorni dell'edizione. Il giorno valido resta vuoto e la validità è «tutta l'edizione» | Non va in quarantena: è il valore degli abbonamenti | 2024: 5.602 · 2025: 6.815 | ASSUNZIONE (C12) |
| Q-BIG-11 | `Giorno valido` | `Giorno valido` nella forma `gg/mm/aaaa` | correggi: si converte in data. I valori sono solo i tre giorni dell'edizione | Non va in quarantena: si converte il formato | 2024: 30.117 · 2025: 35.741 | ASSUNZIONE |
| Q-BIG-12 | `Data acquisto` | `Data acquisto` nella forma `gg/mm/aaaa hh:mm` | correggi: si converte in data e ora italiana | Non va in quarantena: si converte il formato | 2024: 35.719 · 2025: 42.556 (tutte) | ASSUNZIONE |
| Q-BIG-13 | `Prezzo` | `Prezzo` contiene la virgola decimale (per esempio `20,00`) | correggi: si converte in numero con il punto decimale | Non va in quarantena: si converte il formato | 2024: 35.719 · 2025: 42.556 (tutte) | ASSUNZIONE |
| Q-BIG-14 | `Codice sconto`, `Prezzo` | `Codice sconto` = `EARLY10` | regola: il `Prezzo` è già netto (−10% sul prezzo del tipo). Non si riapplica lo sconto: il ricavo è `Prezzo` | Non va in quarantena: il prezzo è corretto | 2024: 3.124 · 2025: 3.708 | ASSUNZIONE |
| Q-BIG-15 | `Codice sconto`, `Prezzo` | `Codice sconto` in (`SCUOLA`, `STUDENTI`) | regola: il codice si conserva e il prezzo resta quello pieno del tipo. Non si calcola nessuno sconto | Non va in quarantena: il prezzo non cambia | 2024: 6.184 (5.748 a pagamento) · 2025: 7.562 (7.038 a pagamento) | IN ATTESA (C12) |
| Q-BIG-16 | `Codice sconto`, `Prezzo` | `Prezzo` = `0,00` e `Codice sconto` diverso da `''` | regola: il codice non ha effetto e il ricavo è 0 | Non va in quarantena: il biglietto è gratuito comunque | 2024: 678 (242 con `EARLY10`) · 2025: 760 (236 con `EARLY10`) | ASSUNZIONE |
| Q-BIG-17 | `Tipo biglietto`, `Persone` | `Tipo biglietto` in (`Family`, `Family 2 adulti + 2 ragazzi`): `Persone` = 4 | regola: le persone con biglietto sono la somma di `Persone`, non il numero di righe | Non va in quarantena: è il valore atteso del tipo | 2024: 2.420 (persone 42.979) · 2025: 2.901 (persone 51.259) | ASSUNZIONE (C1) |
| Q-BIG-18 | i due file, codifica | il file 2024 è ASCII, il 2025 è UTF-8 (per esempio «venerdì» in `Tipo biglietto`) | correggi: entrambi si leggono in UTF-8, che comprende l'ASCII. Prova: nessun carattere sostituito | Non va in quarantena: riguarda la lettura del file | 2024: 35.719 · 2025: 42.556 (tutte) | ASSUNZIONE |
| Q-BIG-19 | `Provincia` | `Provincia` = `NA` | regola: `NA` è la sigla di Napoli, non un valore mancante. Chi carica il CSV non deve leggere `NA` come vuoto o nullo (molti strumenti lo fanno per impostazione): la colonna si legge come testo, e solo `''` è vuoto (Q-BIG-09) | Non va in quarantena: è una provincia valida | 2024: 442 · 2025: 535 | ASSUNZIONE |

**Tipi di biglietto** (analisi §9.3, da confermare con C12):

| Codice 2024 | Nome 2025 |
|---|---|
| `Intero` | `Giornaliero intero` |
| `Ridotto` | `Giornaliero ridotto 8-14 anni` |
| `Omaggio U8` | `Gratuito under 8` |
| `Abb. 3gg` | `Abbonamento 3 giorni` |
| `Family` | `Family 2 adulti + 2 ragazzi` |
| `Business` | `Business Day (venerdì mattina)` |
| `VIP` | `VIP Experience` |
| `Stampa` | `Accredito stampa` |

**Province.** Le 63 grafie non vuote, uguali nei due anni, sono la sigla oppure il nome con due scritture
(`MILANO` e `Milano`). La regola di Q-BIG-07: nome in maiuscolo, poi sigla.

| Sigla | Grafie che diventano la sigla |
|---|---|
| `MI` | `MILANO`, `Milano` |
| `MB` | `MONZA E BRIANZA`, `Monza e Brianza` |
| `BG` | `BERGAMO`, `Bergamo` |
| `BS` | `BRESCIA`, `Brescia` |
| `CO` | `COMO`, `Como` |
| `CR` | `CREMONA`, `Cremona` |
| `LC` | `LECCO`, `Lecco` |
| `LO` | `LODI`, `Lodi` |
| `PV` | `PAVIA`, `Pavia` |
| `VA` | `VARESE`, `Varese` |
| `TO` | `TORINO`, `Torino` |
| `NO` | `NOVARA`, `Novara` |
| `GE` | `GENOVA`, `Genova` |
| `BO` | `BOLOGNA`, `Bologna` |
| `PR` | `PARMA`, `Parma` |
| `PC` | `PIACENZA`, `Piacenza` |
| `VR` | `VERONA`, `Verona` |
| `PD` | `PADOVA`, `Padova` |
| `FI` | `FIRENZE`, `Firenze` |
| `RM` | `ROMA`, `Roma` |
| `NA` | `NAPOLI`, `Napoli` |

## 2. Tornelli

Fonti: `tornelli_2024.csv` (46.824 righe, `data;ora;varco;codice;esito`) e `tornelli_2025.csv` (55.992 righe,
`timestamp_utc,ticket_code,gate_id,result`). «Biglietteria dello stesso anno» vuol dire `ID biglietto` di
`biglietteria_2024.csv` o `biglietteria_2025.csv`. «Giorno» e «ora» sono sempre in ora italiana, dopo Q-TOR-04.

| Codice | Fonte | Condizione | Trattamento | Motivo in quarantena | Righe osservate | Stato |
|---|---|---|---|---|---|---|
| Q-TOR-01 | `tornelli_2024.csv` e `tornelli_2025.csv`, tutte le colonne | 2024: separatore `;`, data `gg/mm/aaaa` e ora `hh:mm:ss` in due colonne. 2025: separatore `,`, una colonna `timestamp_utc` `aaaa-mm-ggThh:mm:ssZ` | correggi: un solo formato (istante, codice, varco, esito, anno). Le righe finiscono con CRLF e si legge anche quello | Non va in quarantena: si unisce il formato | 2024: 46.824 · 2025: 55.992 (tutte) | ASSUNZIONE |
| Q-TOR-02 | `tornelli_2024.csv`, `varco` | `varco` in (`P1 Nord`, `P1 Sud`, `P2 Ovest`, `P3 Est`) | correggi: lo spazio diventa un trattino, come in `gate_id` del 2025 (`P1-Nord`…) | Non va in quarantena: si unisce il formato | 2024: 46.824 · 2025: 0 | ASSUNZIONE |
| Q-TOR-03 | `tornelli_2024.csv`, `esito` | `esito` in (`1`, `0`) | correggi: `1` diventa `OK` e `0` diventa `KO`, come `result` del 2025 | Non va in quarantena: si unisce il formato | 2024: 46.824 · 2025: 0 | ASSUNZIONE |
| Q-TOR-04 | `tornelli_2025.csv`, `timestamp_utc` | ogni riga del 2025: l'istante è in UTC (finisce con `Z`) | correggi: si converte in ora italiana (fuso Europe/Rome, a dicembre UTC+1). Prova: le prime letture accettate cadono alle 09:00 del venerdì e alle 09:30 di sabato e domenica, come nel 2024 | Non va in quarantena: si converte il fuso | 2024: 0 · 2025: 55.992 (tutte) | ASSUNZIONE (C12) |
| Q-TOR-05 | `esito`, `result` | `esito` = `0` oppure `result` = `KO` | regola: la lettura si salva ma non è un ingresso: non conta per visitatori né presenze | Non va in quarantena: è un tentativo respinto dal varco | 2024: 230 (195 dopo un ingresso già accettato lo stesso giorno, 35 con codice assente) · 2025: 256 (221 e 35) | IN ATTESA (C12) |
| Q-TOR-06 | `codice`, `ticket_code` | il codice non esiste in `ID biglietto` della biglietteria dello stesso anno | quarantena | Il codice letto al varco non è fra i biglietti venduti per questa edizione: tentativo respinto, non è un ingresso | 2024: 35 · 2025: 35 (codici tutti diversi, tutti rifiutati) | ASSUNZIONE (C12) |
| Q-TOR-07 | `codice`, `esito`, biglietteria `Giorno valido` | lettura accettata, `Giorno valido` diverso da `3 giorni` e giorno della lettura diverso da `Giorno valido` | quarantena | Ingresso accettato in un giorno diverso da quello del biglietto | 2024: 0 · 2025: 0 | ASSUNZIONE (C12) |
| Q-TOR-08 | `codice`, `esito`, biglietteria `Tipo biglietto` | lettura accettata di un `Business Day (venerdì mattina)`, nel giorno diverso dal venerdì oppure dalle 13:00 in poi | quarantena | Biglietto Business Day usato fuori dal venerdì mattina | 2024: 0 · 2025: 0 (ultima lettura alle 12:xx) | ASSUNZIONE (C3: la mattina finisce alle 13:00, scelta nostra) |
| Q-TOR-09 | `codice`, `varco`, istante | lettura accettata con lo stesso codice e lo stesso varco di una lettura accettata al massimo 10 secondi prima | regola: è una doppia lettura. Si conserva marcata, ma non è un ingresso né un rientro | Non va in quarantena: è lo stesso passaggio letto due volte | 2024: 924 · 2025: 1.117 | ASSUNZIONE (C12) |
| Q-TOR-10 | `codice`, istante, biglietteria `Tipo biglietto` | lettura accettata di un biglietto non Family, non la prima del giorno per quel codice e non doppia (Q-TOR-09) | regola: è un rientro. Conta come presenza solo la prima lettura del giorno | Non va in quarantena: è un rientro | 2024: 0 · 2025: 0. I rientri li ha respinti il varco: sono i 195 e 221 di Q-TOR-05 | ASSUNZIONE (C12) |
| Q-TOR-11 | `codice`, istante, biglietteria `Tipo biglietto`, `Persone` | lettura accettata di un biglietto Family, non la prima del giorno e non doppia | regola: la prima lettura del giorno vale `Persone` (4), le altre sono i componenti del gruppo e valgono 0 | Non va in quarantena: il Family genera 3–5 letture | 2024: 6.232 · 2025: 7.521 | ASSUNZIONE (C12) |
| Q-TOR-12 | `codice`, istante, biglietteria `Tipo biglietto` | prima lettura accettata del giorno di un `Abbonamento 3 giorni` | regola: una presenza per ogni giorno di ingresso e un solo visitatore nell'edizione | Non va in quarantena: è l'uso atteso dell'abbonamento | 2024: 5.415 abbonamenti entrati, 3.681 in più giorni, 10.406 presenze · 2025: 6.555, 4.503, 12.612 | ASSUNZIONE (C1) |
| Q-TOR-13 | i due file | nei file ci sono solo ingressi: nessun varco o esito di uscita | regola: le persone presenti si stimano con una permanenza media regolabile (M2 - T5). Non si inventano uscite | Non va in quarantena: riguarda tutto il file | 2024: 46.824 · 2025: 55.992 (tutte) | IN ATTESA (C2) |
| Q-TOR-14 | `codice`, istante, biglietteria `Data acquisto` | lettura accettata con istante precedente alla `Data acquisto` del biglietto | regola (segnala): l'ingresso resta valido e conta per visitatori e presenze, la riga si mostra solo nel rapporto. Non si corregge né l'ingresso né l'acquisto. Non va in quarantena perché toglierebbe circa il 13% degli ingressi: quasi tutti sono biglietti di cassa (93,8% e 93,3%) con l'acquisto registrato in mediana circa 3 ore dopo l'ingresso. Resta la domanda al cliente | Non va in quarantena: il biglietto esiste ed è valido per quel giorno | 2024: 6.042 letture (4.853 biglietti, 5.670 alla cassa) · 2025: 7.488 (5.993 biglietti, 6.988 alla cassa) | ASSUNZIONE (domanda nuova, da proporre a Firas) |

## 3. Visite agli stand

Fonte: `visite_stand_2025.csv` (2.451 righe, `codice_stand,data,ora,scansioni`), solo 2025. Gli stand venduti sono i
`codice_stand` dei contratti 2025 nel foglio `Contratti` di `ARCADE_Commerciale.xlsx` (110).

| Codice | Fonte | Condizione | Trattamento | Motivo in quarantena | Righe osservate | Stato |
|---|---|---|---|---|---|---|
| Q-VIS-01 | `visite_stand_2025.csv`, `ora` | `ora` < `09:00` oppure `ora` > `18:00` | quarantena | Scansioni registrate fuori dall'orario degli stand (09–18): probabile errore del lettore, da verificare | 2025: 1 (stand P1-A02, 19/12/2025, 08:00, 912 scansioni) | IN ATTESA (C12) |
| Q-VIS-02 | `visite_stand_2025.csv`, `scansioni` | `scansioni` > 10 × media di `scansioni` delle altre righe dello stesso `codice_stand` | quarantena | Valore oltre dieci volte la media dello stand: da verificare prima di contarlo | 2025: 1 (la stessa riga di Q-VIS-01: la media di P1-A02 senza quella riga è 14,6) | IN ATTESA (C12) |
| Q-VIS-03 | `visite_stand_2025.csv` e `Contratti` | stand con un contratto 2025 che non compare in nessuna riga di `visite_stand_2025.csv` | regola: lo stand ha «nessun dato», mai 0 visite | Non va in quarantena: manca il dato, non la riga | 2025: 26 stand su 110 (10 in P1, 5 in P2, 11 in P3) | IN ATTESA (C12) |
| Q-VIS-04 | `visite_stand_2025.csv`, `data`, `ora` | per uno stand che ha dati, una combinazione giorno (19, 20, 21/12/2025) × ora (09:00…18:00) senza riga | regola: quell'ora ha «nessun dato», non 0. I totali dello stand dicono quante ore mancano | Non va in quarantena: manca il dato, non la riga | 2025: 70 ore su 2.520 (44 stand, al massimo 3 per stand) | ASSUNZIONE (C12) |
| Q-VIS-05 | `visite_stand_2025.csv`, `scansioni` | `scansioni` = 0 | regola: è un valore vero, zero visite in quell'ora, diverso da «nessun dato» | Non va in quarantena: il dato c'è ed è zero | 2025: 159 | ASSUNZIONE |
| Q-VIS-06 | `visite_stand_2025.csv`, tutte le colonne | ogni riga è il totale di un'ora per uno stand, non una singola scansione | regola: il 2025 si carica come conteggi orari. Dal 2026 c'è una riga per scansione, e i due anni non si confrontano senza una regola scritta | Non va in quarantena: riguarda tutto il file | 2025: 2.451 (tutte) | ASSUNZIONE |
| Q-VIS-07 | `visite_stand_2025.csv`, `codice_stand` | `codice_stand` non presente nel foglio `Planimetria` oppure senza contratto 2025 | quarantena | Stand sconosciuto o non venduto nel 2025: le scansioni non si possono attribuire | 2025: 0 | ASSUNZIONE |

## 4. Contatti agli stand

Fonte: `contatti_stand_2025.csv` (1.707 righe). Il file è storico e non si carica finché il team non decide (M2 -
T15): le regole Q-CON-02…04 valgono solo se il file viene caricato. Qui non si decide cosa farne.

| Codice | Fonte | Condizione | Trattamento | Motivo in quarantena | Righe osservate | Stato |
|---|---|---|---|---|---|---|
| Q-CON-01 | `contatti_stand_2025.csv`, tutto il file | ogni riga del file | esclusione: il file non si carica finché non lo decide M2 - T15. Il motivo resta registrato | Non va in quarantena: escluso con motivo «file storico, non più usato per il KPI» | 2025: 1.707 (tutte) | IN ATTESA (M2 - T15) |
| Q-CON-02 | `consenso_marketing` | `consenso_marketing` = `''` (i valori sono solo `SI` e vuoto) | regola: nessun consenso, il contatto non si usa mai per il marketing | Non va in quarantena: manca il consenso, non il dato | 2025: 9 | ASSUNZIONE |
| Q-CON-03 | `fascia_eta`, `email` | `fascia_eta` = `14-17` e `email` diverso da `''` | regola: l'email non si associa al minore e non si usa. Cosa conservare lo decide M2 - T15 | Non va in quarantena: il dato non si usa | 2025: 14 | ASSUNZIONE (D7) |
| Q-CON-04 | `email` | stessa `email` (senza differenze di maiuscole) in più righe | regola: è la stessa persona con più contatti. Ogni riga resta un contatto, le persone si contano per email | Non va in quarantena: non sono righe doppie (`id_contatto` è sempre diverso) | 2025: 19 indirizzi in 38 righe | ASSUNZIONE |

**Aggiornato il 16/11** (scelta del team e di Firas, `docs/decisioni/2026-11-16-contatti-2025.md`). Il testo qui sopra resta com'era il 2/11. Per Q-CON-01…04 ora vale questo:

- **Il file si carica (M2 - T12, migrazione `V011`).** L'e-mail non entra mai nel database: `grezzo.contatti_2025` è il file senza la colonna `email`, e lo script la usa solo in memoria. 1.707 righe = 1.684 in `pulito.contatto` + 23 in quarantena.
- **Q-CON-01:** non vale più. Il file non è più escluso come «storico».
- **Q-CON-02:** **va in quarantena**, motivo «nessun consenso», senza e-mail. Sono 9 righe.
- **Q-CON-03:** **va in quarantena**, motivo «fascia 14–17», senza e-mail. Sono 14 righe. L'e-mail del minore resta solo nel file del cliente in `dati/originali/`.
- **Q-CON-04:** resta «non va in quarantena». Delle 38 righe dei 19 indirizzi, 37 stanno nel pulito e 1 è in quarantena per Q-CON-02 o Q-CON-03. Fra le utilizzabili 18 persone hanno due righe, in stand diversi. La prima in ordine di tempo di ogni persona ha `primo_contatto_in_fiera` = sì, le altre no. Il costo per contatto per stand conta tutte le 1.684 righe; le 1.666 persone sono il totale della fiera.
- **Database.** Il testo di queste regole in `qualita.regola` (`V010`) lo aggiorna M2 - T12 con la `V011`.

## 5. Dati commerciali

Fonte: `ARCADE_Commerciale.xlsx`, fogli `Espositori` (135 righe), `Planimetria` (130), `Listino_2026` (20),
`Contratti` (198: 88 del 2024 e 110 del 2025) e `Righe_contratto` (950). Il sesto foglio, `LEGGIMI`, descrive gli
altri. L'apertura dell'edizione è il 20/12/2024 e il 19/12/2025.

| Codice | Fonte | Condizione | Trattamento | Motivo in quarantena | Righe osservate | Stato |
|---|---|---|---|---|---|---|
| Q-COM-01 | `Contratti`, `data_firma`, `acconto_scadenza`, `acconto_pagato_il`, `saldo_scadenza`, `saldo_pagato_il` | la cella è un numero (numero seriale Excel) | correggi: data = 30/12/1899 + il numero in giorni. Nessun valore ha una parte di ora | Non va in quarantena: si converte il formato | 2024: 88 contratti (436 date) · 2025: 110 contratti (538 date) | ASSUNZIONE |
| Q-COM-02 | `Contratti`, `acconto_pagato_il`, `saldo_pagato_il` | la cella è testo vuoto `''` invece di una data | correggi: diventa «data mancante», poi si applicano Q-COM-10 e Q-COM-11 | Non va in quarantena da sola: decidono Q-COM-10 e Q-COM-11 | 2024: 4 celle (1 acconto, 3 saldi) · 2025: 12 celle (7 acconti, 5 saldi) | ASSUNZIONE |
| Q-COM-03 | `Contratti`, `id_espositore`, `partita_iva` | `edizione` = 2024 e `id_espositore` = `''` e `partita_iva` = `''` | correggi: l'espositore si cerca con l'aggancio per nome (Q-COM-04…06). La partita IVA si prende dall'anagrafica `Espositori` | Non va in quarantena da sola: decide l'aggancio | 2024: 88 su 88 · 2025: 0 su 110 | IN ATTESA (C11) |
| Q-COM-04 | `Contratti`, `ragione_sociale` e `Espositori`, `ragione_sociale` | i due nomi sono uguali dopo averli scritti in minuscolo e tolto punteggiatura e spazi, con un solo espositore che corrisponde | correggi: `id_espositore` e `partita_iva` dall'anagrafica | Non va in quarantena: aggancio sicuro | 2024: 65 (33 identici, 25 diversi solo per le maiuscole, 7 solo per la punteggiatura) | IN ATTESA (C11) |
| Q-COM-05 | `Contratti`, `ragione_sociale` e `Espositori`, `ragione_sociale` | nessun aggancio con Q-COM-04, ma i nomi sono uguali togliendo in fondo la forma giuridica (`S.r.l.`, `S.r.l.s.`, `S.p.A.`, `APS` e le varianti `srl`, `srls`) | correggi: come Q-COM-04, con verifica a campione da scrivere in M2 - T8 | Non va in quarantena: aggancio da verificare a campione | 2024: 14 | IN ATTESA (C11) |
| Q-COM-06 | `Contratti`, `ragione_sociale` | contratto 2024 che non si aggancia né con Q-COM-04 né con Q-COM-05 | quarantena del solo collegamento all'anagrafica, mai del contratto: il contratto e le sue righe restano nel pulito con l'espositore «da collegare», così il ricavo 2024 resta 706.310 €. Il candidato più vicino (una lettera di differenza, Appendice A dell'analisi) lo conferma o lo rifiuta l'ufficio | Contratto 2024 senza espositore: il nome non corrisponde esattamente a nessuna azienda dell'anagrafica. C'è un candidato con una lettera di differenza, da confermare | 2024: 9 (C2024-0001, 0028, 0037, 0046, 0056, 0064, 0081, 0082, 0084) | IN ATTESA (C11) |
| Q-COM-07 | `Contratti`, `ragione_sociale` | `edizione` = 2024 e `ragione_sociale` tutto in maiuscolo (nell'anagrafica non ce n'è nessuno) | correggi: il confronto ignora le maiuscole (Q-COM-04). Si mostra il nome dell'anagrafica, non quello del contratto | Non va in quarantena: tutti e 25 si agganciano | 2024: 25 · 2025: 0 | ASSUNZIONE |
| Q-COM-08 | `Righe_contratto`, `codice_voce` | `codice_voce` = `SPAZIO` (nel `Listino_2026` ci sono solo `SPAZIO-P1`, `SPAZIO-P2`, `SPAZIO-P3`) | correggi: `SPAZIO-` + `padiglione` dello stand del contratto (foglio `Planimetria`). Il prezzo resta quello della riga, perché 2024 e 2025 hanno prezzi diversi dal listino 2026 | Non va in quarantena: si ricava il codice dallo stand | 2024: 88 · 2025: 110 | ASSUNZIONE |
| Q-COM-09 | `Righe_contratto`, `codice_voce` | `codice_voce` = `MAGG` (nel `Listino_2026` ci sono solo `MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`) | correggi: `MAGG-` + `posizione` dello stand in maiuscolo (foglio `Planimetria`). La `descrizione` della riga concorda in tutti i casi | Non va in quarantena: si ricava il codice dallo stand | 2024: 33 · 2025: 41 (in tutto 44 angolo, 26 penisola, 4 isola) | ASSUNZIONE |
| Q-COM-10 | `Contratti`, `acconto_pagato_il`, `saldo_pagato_il` | `acconto_pagato_il` mancante (Q-COM-02) e `saldo_pagato_il` con una data | quarantena del solo pagamento (l'acconto), mai del contratto: il contratto e le sue righe restano nel pulito, così il ricavo resta 706.310 € (2024) e 821.731 € (2025). Nessun sollecito e nessuna registrazione dall'app | Acconto senza data di pagamento, ma il saldo è pagato: non sappiamo se l'acconto è stato pagato. In attesa della risposta del cliente | 2024: 1 · 2025: 7 (Appendice A) | IN ATTESA (C8) |
| Q-COM-11 | `Contratti`, `acconto_pagato_il`, `saldo_pagato_il` | `saldo_pagato_il` mancante (Q-COM-02) e `acconto_pagato_il` con una data | quarantena del solo pagamento (il saldo), mai del contratto: il contratto e le sue righe restano nel pulito, così il ricavo resta 706.310 € (2024) e 821.731 € (2025). Nessun sollecito e nessuna registrazione dall'app | Saldo senza data di pagamento: potrebbe essere un credito aperto o una data non scritta. In attesa della risposta del cliente | 2024: 3 · 2025: 5 (Appendice A) | IN ATTESA (C8) |
| Q-COM-12 | `Contratti`, `acconto_pagato_il`, `saldo_pagato_il` | `acconto_pagato_il` > `saldo_pagato_il` | quarantena dei soli due pagamenti (acconto e saldo), mai del contratto: il contratto e le sue righe restano nel pulito, così il ricavo resta 706.310 € (2024) e 821.731 € (2025) | Acconto pagato dopo il saldo: l'ordine dei pagamenti non torna, da verificare | 2024: 1 (C2024-0078) · 2025: 1 (C2025-0116) | IN ATTESA (C8) |
| Q-COM-13 | `Contratti`, `saldo_pagato_il` | `saldo_pagato_il` ≥ giorno di apertura dell'edizione (20/12/2024, 19/12/2025) | regola (segnala): il pagamento vale e si segna «pagato dopo l'apertura» | Non va in quarantena: il pagamento c'è, solo in ritardo | 2024: 11 · 2025: 14 (totale 25) | IN ATTESA (C8) |
| Q-COM-14 | `Contratti`, `acconto_scadenza`, `saldo_scadenza` | `acconto_scadenza` > `saldo_scadenza` | regola (segnala): non è un errore del dato ma un caso del processo (firma a meno di 15 giorni dal saldo). Non si corregge e non va in quarantena | Non va in quarantena: è un caso del processo | 2024: 0 · 2025: 1 (C2025-0120) | IN ATTESA (C8) |
| Q-COM-15 | `Contratti`, `rinnovo` | `rinnovo` è testo `0` o `1` | correggi: diventa sì o no. Nel 2024 è sempre `0` | Non va in quarantena: si converte il formato | 2024: 88 (tutti `0`) · 2025: 110 (70 `1`, 40 `0`) | IN ATTESA (C6: cosa vuol dire `rinnovo = 1`) |
| Q-COM-16 | `Contratti`, `codice_stand` e `Planimetria`, `codice_stand`, `attivo_dal` | `codice_stand` non presente in `Planimetria`, oppure `attivo_dal` > `edizione` | quarantena | Contratto su uno stand che non esiste in planimetria, o non ancora attivo in quell'edizione | 2024: 0 · 2025: 0 | ASSUNZIONE |
| Q-COM-17 | `Contratti`, `edizione`, `codice_stand` | stessa coppia `edizione` e `codice_stand` in più contratti | quarantena | Stand venduto due volte nella stessa edizione | 2024: 0 · 2025: 0 | ASSUNZIONE |
| Q-COM-18 | `Righe_contratto`, `id_contratto`, `codice_voce` | `id_contratto` non presente in `Contratti`, oppure `codice_voce` non presente nel `Listino_2026` dopo Q-COM-08 e Q-COM-09 | quarantena | Riga di contratto senza contratto o con una voce che non è nel listino | 2024: 0 · 2025: 0 | ASSUNZIONE |

## 6. Numeri che non tornano

I numeri qui sotto non li ho corretti nei documenti. Li segnalo perché Firas decida quale tenere.

| Dove | Cosa dice | Cosa ho contato | Da cosa dipende |
|---|---|---|---|
| Analisi §9.3, doppie letture | «entro circa 6 secondi»: 924 e 1.117 | Con la soglia di 6 secondi: 918 e 1.115. I numeri 924 e 1.117 tornano con 10 secondi | La soglia. In Q-TOR-09 ho scritto 10 secondi perché riproduce il numero dell'analisi: va fissata |
| Analisi §9.3, ore mancanti | 69 ore mancanti | 70 ore mancanti nella griglia 09:00–18:00 (decisioni §6: «circa 70») | 69 è 84 stand × 30 ore − 2.451 righe, contando come ora anche la riga delle 08:00, che è fuori griglia |
| Analisi §9.3, aggancio per nome | 65 esatti, +14 senza la forma giuridica, 9 residui | Gli stessi, se «esatto» ignora maiuscole e punteggiatura. Carattere per carattere sono identici solo 33 | La definizione di «esatto»: in Q-COM-04 l'ho scritta, così M2 - T8 ottiene 65 |
| Analisi §9.3, province | «64 valori distinti» | 63 grafie più il valore vuoto, che diventano 21 province | Se il vuoto si conta fra i valori |
| Decisioni §6, pagamenti | «8 acconti non pagati e un saldo versato prima dell'acconto» | Acconto pagato dopo il saldo: 2 casi (C2024-0078, C2025-0116), come nell'analisi | Le decisioni §6 ne contano uno |
| Decisioni §6, fascia d'età | «vuota nel 4% dei casi» | 3,9% nel 2024 e 4,0% nel 2025 | Arrotondamento, nessuna differenza vera |

## 7. Cosa ho fatto

- Ho trasformato in regole ogni voce dell'analisi §9.3 e §9.4, delle decisioni §6 e dell'Appendice A. Ho aggiunto
  quelle del passo 4 della task: nomi in maiuscolo, `SPAZIO` e `MAGG`, date seriali, virgola decimale, formati di data,
  «3 giorni», `SCUOLA` e `STUDENTI`. Ho aggiunto anche `C2025-0120`, che la regola segnala soltanto.
- Ho aggiunto le anomalie che ho trovato leggendo i file e che l'analisi non ha:
  - **Q-TOR-14**: 6.042 e 7.488 ingressi accettati prima dell'ora di acquisto del biglietto, quasi tutti alla cassa.
    È l'anomalia nuova più grande.
  - **Q-BIG-16**: codici sconto su biglietti gratuiti (678 e 760).
  - **Q-COM-02**: le date di pagamento mancanti sono testo vuoto, non celle vuote. Vale anche per `id_espositore` e
    `partita_iva` del 2024.
  - **Q-VIS-05**: 159 ore con zero scansioni, da tenere distinte da «nessun dato».
  - **Q-BIG-05**: biglietti Business Day e Accredito stampa senza fascia (67 e 82).
  - **Q-BIG-07**: la provincia `Monza e Brianza` scritta in due modi, oltre a MILANO e Milano. In tutto 63 grafie per
    21 province.
  - **Q-BIG-19**: la provincia `NA` (Napoli, 442 e 535 righe) che un caricamento automatico del CSV potrebbe
    leggere come valore mancante.
  - **Q-COM-15**: `rinnovo` scritto come testo.
  - **Q-BIG-18** e **Q-TOR-01**: codifiche e fine riga diversi fra i file.
- Ho aggiunto regole di controllo che oggi danno 0: Q-BIG-02, Q-BIG-08, Q-TOR-07, Q-TOR-08, Q-VIS-07 e Q-COM-16…18.
  Servono per i dati nuovi del 2026 e trasformano in regola i controlli superati dell'analisi §9.2.
- Ho spiegato le letture rifiutate (C12): 195 nel 2024 e 221 nel 2025 sono tentativi di rientrare con un biglietto già
  entrato quello stesso giorno, e le altre 35 per anno hanno un codice che non esiste. Tolte le doppie letture, nessun
  biglietto individuale ha un secondo ingresso accettato nello stesso giorno.

## 8. Come l'ho provato

- **Come ho contato.** Ho scritto degli script in sola lettura, fuori dal repository e mai inseriti nel commit. Leggono
  i sei CSV e il file Excel (aprendo il foglio XML, senza modificare il file) e stampano solo conteggi e valori di
  categoria (tipi, fasce, province, codici, esiti). Non stampano mai nomi, email o referenti. Python non c'è sul
  computer e non ho installato niente: ho usato Node.js e `unzip` di Git Bash.
- **Biglietteria.** Ho contato i valori distinti per colonna e le forme dei valori (cifre sostituite da `9`), e il
  prezzo per tipo e per codice sconto, per vedere che `EARLY10` toglie il 10% e `SCUOLA` e `STUDENTI` no.
- **Tornelli.** Ho unito i due formati, convertito il 2025 in ora italiana, ordinato per codice e istante e misurato la
  distanza dalla lettura precedente dello stesso codice. Ho provato le soglie di 5, 6, 7, 10, 30 e 60 secondi. Ho
  confrontato ogni codice con la biglietteria dello stesso anno.
- **Visite.** Ho costruito la griglia stand × 3 giorni × 10 ore e contato le caselle vuote. Ho confrontato gli stand con
  i contratti 2025 e la `Planimetria`, e calcolato la media di ogni stand senza la riga da controllare.
- **Contatti.** Solo conteggi: consenso vuoto, fascia 14-17 con email, email uguali dopo aver tolto le maiuscole. Gli
  indirizzi non sono mai stati stampati.
- **Commerciale.** Ho convertito i numeri seriali e controllato le condizioni dell'Appendice A, ritrovando gli stessi
  codici di contratto. Ho rifatto l'aggancio per nome in tre passi (identico, senza maiuscole e punteggiatura, senza
  forma giuridica) e controllato che nessuna chiave normalizzata dell'anagrafica corrisponda a due espositori.
- **Comandi di prova della task**, lanciati da Git Bash nella cartella del repository:

  ```
  grep -c '^| Q-' docs/lavoro-svolto/M1/regole-di-qualita.md      # 62 (almeno 30)
  grep -c -E '\|\s*\|' docs/lavoro-svolto/M1/regole-di-qualita.md  # 0 celle vuote
  ```

## 9. Cosa ho deciso

- **Un contratto non va mai in quarantena.** Nelle regole commerciali va in quarantena il pagamento (Q-COM-10…12) o il
  collegamento all'anagrafica (Q-COM-06), mai il contratto con le sue righe. Così il ricavo resta quello del brief:
  706.310 € nel 2024 e 821.731 € nel 2025 (somma di `imponibile_eur`, ricontrollata: 706.310,35 e 821.730,60).
- **Pagamenti senza data** (Q-COM-10, Q-COM-11): seguo la nota dell'1/11. La riga di pagamento va in quarantena, non
  genera solleciti e resta IN ATTESA (C8).
- **Acconto pagato dopo il saldo** (Q-COM-12): quarantena dei due pagamenti, come gli altri pagamenti anomali,
  coerente con M2 - T9 («righe di pagamento anomale in quarantena»).
- **Doppie letture**: la soglia è 10 secondi, perché riproduce il numero dell'analisi (vedi «Numeri che non tornano»).
- **Ingressi prima dell'acquisto** (Q-TOR-14): trattamento «regola», non quarantena. L'ingresso resta valido e viene
  solo segnalato. Il 93,8% (2024) e il 93,3% (2025) sono biglietti di cassa, con l'acquisto registrato in mediana 2,9
  ore dopo l'ingresso. Metterli in quarantena toglierebbe circa il 13% degli ingressi (13,0% e 13,4% delle letture
  accettate) e i visitatori non tornerebbero più con il brief.
- **Fascia vuota**: è «non indicata» nei conteggi per età, ma per la protezione dei dati si tratta come se il titolare
  fosse minore (analisi §9.4). Le due cose non si contraddicono: la prima riguarda i numeri, la seconda i dati
  personali.
- **Provincia vuota**: non si ricava dagli altri biglietti dello stesso ordine, anche se si potrebbe (vedi sotto). Resta
  «non indicata».

## 10. Cosa resta aperto

- **Le decisioni §6 dicono il contrario della nota dell'1/11 sugli acconti senza data.** Le decisioni §6 scrivono «8
  acconti non pagati … Regola: alimentano i solleciti». La nota dell'1/11 dice che i pagamenti senza data vanno in
  quarantena e non generano solleciti, IN ATTESA (C8). Ho seguito la nota dell'1/11, che è più recente e dice di valere
  dove i testi non coincidono. Il testo delle decisioni §6 però resta com'è: lo segnalo a Firas.
- **Ingressi prima dell'acquisto** (Q-TOR-14): non c'è una domanda al cliente che li copra. Propongo a Firas di
  aggiungerli a C12, per esempio: «Alla cassa l'ora di acquisto è quella dell'emissione o del pagamento?». Circa l'8%
  di questi ingressi (507 nel 2024, 634 nel 2025) precede l'acquisto di più di un giorno.
- **Soglia della doppia lettura**: 6 o 10 secondi. Con 6 secondi cambiano di poco i numeri dell'analisi (918 e 1.115).
- **Fine della «mattina»** per il Business Day (Q-TOR-08): ho scelto le 13:00. Gli orari sono in C3.
- **Province negli ordini**: i biglietti dello stesso ordine hanno sempre la stessa provincia, a meno della grafia. In
  1.323 ordini 2024 e 1.580 ordini 2025 un biglietto ha la provincia vuota e un altro dello stesso ordine no. Si
  potrebbe completarla dall'ordine: decide il team, e se sì diventa una regola nuova.
- **Le domande C11 e C12** confermano o cambiano le regole segnate IN ATTESA: tipi di biglietto, rifiuti, stand senza
  dati, riga da 912, `SCUOLA` e `STUDENTI`, aggancio dei contratti 2024.
- **I contatti 2025**: le regole Q-CON-02…04 valgono solo se M2 - T15 decide di caricare il file.
  **Aggiornato il 16/11:** M2 - T15 ha deciso di caricare il file senza e-mail (`docs/decisioni/2026-11-16-contatti-2025.md`). Le regole valgono, con il trattamento della nota sotto la tabella del §4.
- **Biglietti senza ingresso**: 1.272 nel 2024 e 1.515 nel 2025 non hanno nessuna lettura accettata. Non è
  un'anomalia (contano nel ricavo, non nei visitatori), ma va detto nelle schede dei KPI (M1 - T2).
