# M6 - T2 · Report 2024-25

Autore: Albert Buche Spinu (BAD). Data: 20/11/2026.

Il file `power-bi/arcade-direzione.pbix` ha quattro pagine nuove per la direzione: «Visitatori e presenze», «Saturazione», «Ricavo per m²» e «Confronto». Il report legge solo le quattro viste dello schema `kpi` (M2 - T11) con il modello di M6 - T1 e nessuna tabella. Le definizioni sono quelle concordate con il cliente il 5/11 (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`). I numeri vengono dal database di sviluppo su Azure e **sono da validare**. <!-- solo team -->Il report è stato consegnato in due pull request: la prima (#184) senza imponibile e contratti, che la vista non aveva; la seconda li aggiunge dopo la migrazione V014 (colonne in euro di `kpi.ricavo_per_mq`, Alessio Bonina), applicata su Azure il 20/11. <!-- fine solo team -->Il report lo consultano solo la direzione e l'ufficio commerciale di Factory Studios.

Le pagine «Picco di presenza» e «Costo per contatto» sono di M6 - T3 e le pagine «Contratti 2026», «Tre edizioni» e «Rinnovi» di M6 - T4: sono descritte nelle due sezioni in fondo a questo documento.

## Le pagine

Le quattro pagine hanno lo stesso filtro di pagina: edizione 2024 e 2025. La 2026 è esclusa perché non ha ancora dati (M2 - T11, punto aperto 3). Ogni pagina ha una casella di testo con le definizioni dei suoi numeri e la riga «Fonte: viste `kpi.*`. Definizioni concordate con il cliente il 5/11; numeri da validare.» La pagina «Prova valori» di M6 - T1 resta com'era.

| Pagina | Cosa mostra | Vista | Domanda del brief (p. 8) |
|---|---|---|---|
| Visitatori e presenze | Biglietti, persone con biglietto, visitatori unici e presenze per edizione; riconciliazione persone con biglietto → visitatori unici → presenze | `kpi.visitatori_unici`, `kpi.presenze_giornaliere` | Quanti biglietti diventano ingressi |
| Saturazione | m² e stand venduti su disponibili, saturazione, per padiglione e totale | `kpi.saturazione` | Quali padiglioni rendono di più (riempimento) |
| Ricavo per m² | Ricavo di area e maggiorazioni dopo lo sconto, m² venduti e ricavo per m², per padiglione e totale; a parte extra e sponsorizzazioni, per m² e in euro | `kpi.ricavo_per_mq`, `kpi.saturazione` (m²) | Quali padiglioni rendono di più (ricavo) |
| Confronto | Valori 2024 e 2025 di sette indicatori e variazione 2025 su 2024 | tutte e quattro | Come va il 2025 rispetto al 2024 |

### Visitatori e presenze

- **Tabella**, una riga per edizione: biglietti venduti, persone con biglietto, biglietti entrati, visitatori unici, presenze. Senza riga dei totali (sommare le edizioni non dà un KPI).
- **Istogramma a colonne raggruppate «Dal biglietto alla presenza»**, un gruppo per edizione: persone con biglietto → visitatori unici → presenze (2024: 42.979 → 41.434 → 45.670; 2025: 51.259 → 49.441 → 54.619). Scende di chi non è mai entrato e risale per chi è entrato più giorni.
- **Casella di testo** con le tre definizioni.

### Saturazione

- **Matrice**: righe P1, P2, P3 e «Totale», colonne 2024 e 2025. Valori: m² venduti, m² disponibili, stand venduti, stand disponibili, saturazione. La riga «Totale» è la riga `TUTTI` della vista, non una somma o una media.
- **Grafico a barre raggruppate «Saturazione per padiglione»**, una barra per edizione.
- **Casella di testo**: definizione; nel 2025 il P3 passa da 30 a 45 stand ed è pieno in tutte e due le edizioni.

### Ricavo per m²

- **Matrice**: righe P1, P2, P3 e «Totale», colonne 2024 e 2025. Valori: ricavo di area e maggiorazioni (€), m² venduti, ricavo per m².
- **Grafico a barre raggruppate «Ricavo per m² per padiglione»**, una barra per edizione.
- **Tabella «Con extra e sponsorizzazioni (solo confronto)»**, una riga per edizione: ricavo per m², con extra, con tutto; in euro area e maggiorazioni, extra, sponsorizzazioni e imponibile (la somma delle tre). Il KPI resta il ricavo per m² senza extra né sponsorizzazioni.
- **Casella di testo** con la definizione.

### Confronto

- **Matrice «2025 rispetto al 2024»** con i valori sulle righe e le colonne 2024 e 2025: biglietti venduti, visitatori unici, presenze, saturazione, ricavo per m², numero contratti, imponibile.
- **Sette schede «Variazione 2025 su 2024»**: biglietti venduti, visitatori unici, presenze, saturazione (in punti), ricavo per m², contratti, imponibile.
- **Casella di testo**: definizione di contratti e imponibile; la saturazione cambia in punti, non in percentuale.

## Misure

Tutte le misure prendono il valore della vista e non ricalcolano nessun KPI. Ogni misura sta nella tabella della sua vista. `Totale visitatori unici`, `Totale presenze`, `Saturazione %` e `Ricavo per m²` c'erano già (M6 - T1); a `Ricavo per m²` ho cambiato solo il formato, da 0 a 2 decimali, per confrontarlo con la vista (159,15 e non 159).

**Colonne di `Visitatori unici`** (la vista ha una riga per edizione, quindi con un'edizione filtrata la somma è il valore della riga):

```dax
Biglietti venduti = SUM ( 'Visitatori unici'[biglietti_venduti] )
Persone con biglietto = SUM ( 'Visitatori unici'[persone_con_biglietto] )
Biglietti entrati = SUM ( 'Visitatori unici'[biglietti_entrati] )
```

**Colonne di `Saturazione` e `Ricavo per mq`**, con lo schema di `Saturazione %`: il valore del padiglione se un padiglione è filtrato, altrimenti la riga `TUTTI` della vista. Qui `SUM` sarebbe sbagliato, perché sommerebbe i padiglioni e `TUTTI`.

```dax
m² venduti =
IF (
    ISFILTERED ( Padiglioni[codice_padiglione] ),
    SELECTEDVALUE ( Saturazione[mq_venduti] ),
    CALCULATE (
        SELECTEDVALUE ( Saturazione[mq_venduti] ),
        Saturazione[codice_padiglione] = "TUTTI"
    )
)
```

Con lo stesso schema: `m² disponibili` (`mq_disponibili`), `Stand venduti` (`stand_venduti`), `Stand disponibili` (`stand_disponibili`) nella tabella `Saturazione`; `Ricavo area e maggiorazioni` (`ricavo_eur`), `Ricavo per m² con extra` (`ricavo_per_mq_con_extra`), `Ricavo per m² con tutto` (`ricavo_per_mq_con_tutto`), `Numero contratti` (`contratti`), `Ricavo extra` (`ricavo_extra_eur`), `Ricavo sponsorizzazioni` (`ricavo_sponsorizzazioni_eur`) e `Imponibile` (`imponibile_eur`) nella tabella `Ricavo per mq`. La misura dei contratti si chiama `Numero contratti` perché Power BI non distingue maiuscole e minuscole e `Contratti` si scontrava con la colonna `contratti`. Le quattro colonne nuove di V014 hanno il riepilogo «Non riepilogare», come le altre colonne della tabella (M6 - T1).

**Variazioni 2025 su 2024.** Sono l'unico calcolo del report: il rapporto fra il valore 2025 e il valore 2024 della stessa misura. Non cambiano la definizione di nessun KPI.

```dax
Variazione presenze =
VAR anno2024 = CALCULATE ( [Totale presenze], Edizioni[edizione] = 2024 )
VAR anno2025 = CALCULATE ( [Totale presenze], Edizioni[edizione] = 2025 )
RETURN DIVIDE ( anno2025 - anno2024, anno2024 )
```

Con lo stesso schema: `Variazione biglietti venduti` e `Variazione visitatori unici` (tabella `Visitatori unici`), `Variazione ricavo per m²`, `Variazione contratti` e `Variazione imponibile` (`Ricavo per mq`). Una `Variazione stand venduti`, usata nella prima versione al posto dei contratti, è stata tolta. La saturazione fa eccezione: è già una percentuale, quindi la variazione è la differenza in punti, non il rapporto.

```dax
Variazione saturazione in punti =
VAR anno2024 = CALCULATE ( [Saturazione %], Edizioni[edizione] = 2024 )
VAR anno2025 = CALCULATE ( [Saturazione %], Edizioni[edizione] = 2025 )
RETURN ( anno2025 - anno2024 ) * 100
```

`DIVIDE` dà vuoto invece di un errore se il 2024 manca. Se in un oggetto visivo sono filtrati più padiglioni insieme, le misure con `SELECTEDVALUE` restano vuote invece di dare un numero sbagliato.

## Domande del brief

| Domanda (brief p. 8) | Risposta |
|---|---|
| Quali padiglioni rendono di più | Pagine «Saturazione» e «Ricavo per m²» |
| In quali giorni il pubblico compra i biglietti | **Non coperta.** Non ha una vista e non si costruisce: è uno scarto dichiarato al SAL 1 (M1 - T8, decisione del 2/11). Nel report non c'è nessun numero al suo posto |
| Quanti biglietti diventano ingressi | Pagina «Visitatori e presenze» (riconciliazione) |
| Quali espositori tornano e quali si perdono | Pagina «Rinnovi» (M6 - T4) |
| A che ora i padiglioni sono più pieni | Pagina «Picco di presenza» (M6 - T3) |
| Come va il 2025 rispetto al 2024 | Pagina «Confronto» |

## Confronto fra report e vista SQL

Atteso: sezione «Fatto quando» della task e `docs/lavoro-svolto/M2/viste-kpi.md`. Vista SQL: query sotto, lanciate il 20/11. Report: valore letto sulla pagina dopo «Aggiorna».

| Valore | Atteso 2024 · 2025 | Vista SQL 2024 · 2025 | Report 2024 · 2025 | Esito |
|---|---|---|---|---|
| Biglietti venduti | — | 35.719 · 42.556 | 35.719 · 42.556 | uguale |
| Persone con biglietto | 42.979 · 51.259 | 42.979 · 51.259 | 42.979 · 51.259 | uguale |
| Biglietti entrati | — | 34.447 · 41.041 | 34.447 · 41.041 | uguale |
| Visitatori unici | 41.434 · 49.441 | 41.434 · 49.441 | 41.434 · 49.441 | uguale |
| Presenze | 45.670 · 54.619 | 45.670 · 54.619 | 45.670 · 54.619 | uguale |
| Saturazione, totale | 66,1% · 70,8% | 66,1% · 70,8% | 66,1% · 70,8% | uguale |
| m² venduti / disponibili, totale | 3.028 / 4.580 · 3.313 / 4.677 | uguale all'atteso | uguale all'atteso | uguale |
| Stand venduti / disponibili, totale | 88 / 115 · 110 / 130 | uguale all'atteso | uguale all'atteso | uguale |
| Saturazione P1 / P2 / P3 | 95,5 / 22,4 / 100 · 98,5 / 28,6 / 100 | uguale all'atteso | uguale all'atteso | uguale |
| Ricavo per m², totale | 159,15 · 170,79 | 159,15 · 170,79 | 159,15 · 170,79 | uguale |
| Ricavo per m² P1 / P2 / P3 | 170,16 / 142,81 / 105,96 · 182,09 / 164,59 / 117,99 | uguale all'atteso | uguale all'atteso | uguale |
| Ricavo per m² con extra | 194,47 · 209,23 | 194,47 · 209,23 | 194,47 · 209,23 | uguale |
| Ricavo per m² con tutto | 233,26 · 248,03 | 233,26 · 248,03 | 233,26 · 248,03 | uguale |
| Ricavo area e maggiorazioni, totale | — | 481.911,85 · 565.819,10 | 481.911,85 · 565.819,10 | uguale |
| Variazione biglietti venduti | +19,1% | 35.719 → 42.556 | 19,1% | uguale |
| Variazione presenze | +19,6% | 45.670 → 54.619 | 19,6% | uguale |
| Contratti | — | 88 · 110 | 88 · 110 | uguale |
| Imponibile | — | 706.310,35 · 821.730,60 | 706.310,35 · 821.730,60 | uguale |
| Extra · sponsorizzazioni (€) | — | 106.948,50 · 117.450,00 / 127.361,50 · 128.550,00 | uguale alla vista | uguale |
| Variazione contratti | +25% | 88 → 110 | 25,0% | uguale |
| Variazione imponibile | +16,3% | 706.310,35 → 821.730,60 | 16,3% | uguale |

Anche le altre variazioni del report tornano con i valori della vista: visitatori unici 19,3%, saturazione +4,7 punti, ricavo per m² 7,3%.

Dettaglio per padiglione dalle viste `kpi.saturazione` e `kpi.ricavo_per_mq` (query 3 e 4), uguale nelle matrici del report:

| Padiglione | 2024: m² venduti / disp. | 2024: stand | 2024: ricavo € | 2024: imponibile € | 2025: m² venduti / disp. | 2025: stand | 2025: ricavo € | 2025: imponibile € |
|---|---|---|---|---|---|---|---|---|
| P1 | 2.270 / 2.378 | 42 / 45 | 386.265,00 | 536.516,00 | 2.342 / 2.378 | 44 / 45 | 426.460,50 | 604.129,50 |
| P2 | 416 / 1.860 | 16 / 40 | 59.409,00 | 97.827,00 | 532 / 1.860 | 21 / 40 | 87.560,00 | 117.741,00 |
| P3 | 342 / 342 | 30 / 30 | 36.237,85 | 71.967,35 | 439 / 439 | 45 / 45 | 51.798,60 | 99.860,10 |
| Totale (`TUTTI`) | 3.028 / 4.580 | 88 / 115 | 481.911,85 | 706.310,35 | 3.313 / 4.677 | 110 / 130 | 565.819,10 | 821.730,60 |

In tutte le colonne la somma dei padiglioni è uguale alla riga `TUTTI`, e i m² venduti sono gli stessi nelle due viste. In ogni riga area e maggiorazioni + extra + sponsorizzazioni = imponibile, e i contratti sono uguali agli stand venduti: le viste sono coerenti fra loro. L'imponibile 2025 per padiglione (604.129,50, 117.741,00, 99.860,10 €) è il «ricavo per padiglione» della task.

## Query di controllo

Si lanciano con l'utente `ruolo_analisi`, che legge solo le viste. Le ho lanciate come istruzione SQL nel connettore PostgreSQL di Power BI Desktop (Recupera dati → Database PostgreSQL, parametri `Server` e `Database`, Opzioni avanzate), senza caricarle nel modello («Annulla» sull'anteprima). In Power BI la query va scritta senza il `;` finale: il connettore la mette dentro un'altra query e il punto e virgola dà `42601: syntax error`.

```sql
-- 1. Visitatori
SELECT edizione, biglietti_venduti, persone_con_biglietto, biglietti_entrati, visitatori_unici
FROM kpi.visitatori_unici
WHERE edizione IN (2024, 2025)
ORDER BY edizione

-- 2. Presenze: il totale dell'edizione è la somma delle righe
SELECT edizione, SUM(presenze) AS presenze
FROM kpi.presenze_giornaliere
WHERE edizione IN (2024, 2025)
GROUP BY edizione
ORDER BY edizione

-- 3. Saturazione, per padiglione e TUTTI
SELECT edizione, codice_padiglione, mq_venduti, mq_disponibili,
       stand_venduti, stand_disponibili,
       ROUND((saturazione * 100)::numeric, 1) AS saturazione_pct
FROM kpi.saturazione
WHERE edizione IN (2024, 2025)
ORDER BY edizione, codice_padiglione

-- 4. Ricavo per m², per padiglione e TUTTI
SELECT edizione, codice_padiglione, mq_venduti,
       ROUND(ricavo_eur::numeric, 2)               AS ricavo_eur,
       ROUND(ricavo_per_mq::numeric, 2)            AS ricavo_per_mq,
       ROUND(ricavo_per_mq_con_extra::numeric, 2)  AS con_extra,
       ROUND(ricavo_per_mq_con_tutto::numeric, 2)  AS con_tutto
FROM kpi.ricavo_per_mq
WHERE edizione IN (2024, 2025)
ORDER BY edizione, codice_padiglione

-- 5. Colonne in euro di V014, per padiglione e TUTTI
SELECT edizione, codice_padiglione, mq_venduti, ricavo_eur, ricavo_per_mq,
       contratti, ricavo_extra_eur, ricavo_sponsorizzazioni_eur, imponibile_eur
FROM kpi.ricavo_per_mq
WHERE edizione IN (2024, 2025)
ORDER BY edizione, codice_padiglione
```

## Come l'ho provato

1. **Collegamento:** «Aggiorna» in Power BI Desktop dal PC della scuola, con `ruolo_analisi`: nessun errore. Le query 1–4 sono arrivate al database (il primo tentativo, con il `;`, ha dato un errore di sintassi di PostgreSQL, quindi il collegamento funzionava).
2. **Viste:** query 1–4, risultati nella colonna «Vista SQL». Dopo V014, query 5: le colonne di prima sono identiche, quelle nuove sono nella tabella di confronto. Prima di V014, `information_schema.columns` mostrava `ricavo_per_mq` con sette colonne.
3. **Misure:** ogni misura nuova messa per un momento nella tabella della pagina «Prova valori» (una riga per edizione, nessun padiglione) e confrontata con la vista, poi tolta. Senza padiglione le misure di saturazione e ricavo danno la riga `TUTTI`.
4. **Pagine:** ogni numero della tabella di confronto letto sulla sua pagina, colonna «Report».
5. **Totali:** nelle matrici la riga «Totale» è la riga `TUTTI` della vista (70,8%, non la media dei padiglioni; 170,79 €, non la media dei ricavi per m²).
6. **Dati personali:** il modello contiene solo le quattro viste aggregate. Nessun nome, e-mail o codice di biglietto.

**Prova a mano:** aprire il file, «Aggiorna», lanciare le query 1–5 con `ruolo_analisi` e confrontare ogni numero con le pagine del report.

## Cosa ho deciso

- **Edizione 2026 fuori dal report**, con un filtro di pagina: non ha dati e una saturazione allo 0% sarebbe fuorviante.
- **Totali dalla riga `TUTTI`**, mai somme dei padiglioni. Nelle matrici i subtotali di riga sono accesi (riga «Totale» = `TUTTI`) e quelli di colonna spenti, perché sommerebbero il 2024 e il 2025. Le tabelle non hanno la riga dei totali.
- **Filtro «`codice_padiglione` non è `TUTTI`» sugli oggetti visivi per padiglione**, sulla colonna della vista (`Saturazione[codice_padiglione]`, `'Ricavo per mq'[codice_padiglione]`) e mai su `Padiglioni`. La tabella `Padiglioni` non ha `TUTTI` (M6 - T1), quindi le righe `TUTTI` delle viste finivano sotto un padiglione vuoto e il totale compariva due volte. Il filtro sulla colonna della vista non tocca la riga «Totale», perché la misura lo sostituisce con `codice_padiglione = "TUTTI"`. Un filtro su `Padiglioni` invece rende vero `ISFILTERED` anche nella riga «Totale» e la svuota (provato: con il filtro «non è (Vuoto)» su `Padiglioni` il totale restava vuoto). Nella matrice del ricavo i filtri sono due, uno per vista, perché i m² vengono da `Saturazione`.
- **Variazioni calcolate in Power BI** come rapporto fra due valori della stessa vista; la saturazione come differenza in punti.
- **Imponibile e contratti dalla vista, non calcolati in Power BI.** Moltiplicare il ricavo per m² arrotondato per i m² dava 821.723 € invece di 821.730,60 €: per questo le colonne in euro sono state aggiunte alla vista (V014) invece di costruirle nel report.
- **Extra e sponsorizzazioni** mostrati a parte, per m² e in euro, in una tabella separata dal KPI.
- **Etichetta «numeri da validare»** su tutte le pagine: definizioni concordate il 5/11<!-- solo team -->, ma V011 non è ancora approvata<!-- fine solo team -->.

<!-- solo team -->
## Buchi segnalati

1. **Imponibile: risolto con V014.** All'inizio nessuna vista aveva l'imponibile (+16,3% nella task) e calcolarlo in Power BI avrebbe definito un numero fuori dalla vista. Segnalato a Firas il 20/11; Alessio ha aggiunto a `kpi.ricavo_per_mq` le colonne `imponibile_eur`, `ricavo_extra_eur` e `ricavo_sponsorizzazioni_eur` (V014), applicata su Azure il 20/11.
2. **Contratti: risolto con V014.** All'inizio il report mostrava gli stand venduti (88 → 110). Ora usa la colonna `contratti` della vista, che dà gli stessi numeri.
3. **Biglietti +19,1%: risolto.** È `biglietti_venduti` (35.719 → 42.556), cioè i biglietti e non le persone: un Family è un biglietto solo. `persone_con_biglietto` dà +19,3% (42.979 → 51.259) e nel Confronto non si usa, per non confondere i due numeri.
4. **Ricavo per padiglione nella task.** I valori 2025 della task (P1 604.130 €, P2 117.741 €, P3 99.860 €) sono il ricavo «con tutto», non il ricavo di area e maggiorazioni: ricavo per m² con tutto × m² venduti dà P1 604.119 €, P2 117.742 €, P3 99.859 € (le differenze sono arrotondamenti). Il report mostra il ricavo della vista: P1 426.460,50 €, P2 87.560,00 €, P3 51.798,60 €.
5. **Numeri vecchi nella task.** Il «Contesto» cita ancora la riconciliazione che finisce con 55.498: dal 5/11 le presenze sono 54.619, e il report usa quelle.
6. **Giorni d'acquisto.** Domanda del brief senza vista, scartata al SAL 1 (M1 - T8): nessun numero nel report.

## Cosa resta aperto

1. **Commento di V014.** Il `COMMENT ON VIEW` di `kpi.ricavo_per_mq` dice «colonne in euro con V012», ma la migrazione è V014: segnalato ad Alessio.
2. **Ingressi del simulatore** (M2 - T11, punto aperto 2): se il simulatore scrive in `pulito.ingresso` e la vista non filtra `origine = 'reale'`, le presenze del report cambiano.
3. **Licenze** per chi guarda il report (D9): nota nel README finale (M8 - T9).
4. **Password di `ruolo_analisi`** da cambiare (M6 - T1, punto aperto 5).
5. **Consegna in ritardo:** la scadenza era il 18/11.
6. **Password di `arcade_admin`:** usata per applicare V014; va cambiata insieme a quella di `ruolo_analisi` (M6 - T1, punto aperto 5).

<!-- fine solo team -->
---

## M6 - T3 · Picco di presenza e costo per contatto

Autore: Albert Buche Spinu (BAD). Data: 24/11/2026.

Due pagine nuove nello stesso file `power-bi/arcade-direzione.pbix`: «Picco di presenza» e «Costo per contatto». Leggono le tre viste della seconda parte di M2 - T13 (V015, Alessio Bonina): `kpi.presenze_stimate`, `kpi.picco_presenza` e `kpi.costo_per_contatto`, più la tabella `kpi.parametro`, da cui leggono la permanenza. Il report non ricalcola nessun KPI: ogni numero è una riga delle viste. Le definizioni sono quelle del 5/11 (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`) e, per i contatti, quella del 16/11 (`docs/decisioni/2026-11-16-contatti-2025.md`). I numeri vengono dal database di sviluppo su Azure e sono da validare.

### Le pagine

| Pagina | Cosa mostra | Vista | Domanda del brief (p. 8) |
|---|---|---|---|
| Picco di presenza | Presenze stimate nel giorno per padiglione, il picco con l'ora per giorno e padiglione, le persone entrate in un'ora, la permanenza usata | `kpi.presenze_stimate`, `kpi.picco_presenza`, `kpi.parametro` | A che ora i padiglioni sono più pieni |
| Costo per contatto | Per stand: importo del contratto, visite, contatti, costo per visita e per contatto, con «nessun dato» dove manca; i valori della fiera | `kpi.costo_per_contatto` | Costo per contatto (C4) |

Le due pagine hanno il filtro di pagina **edizione = 2025**. La pagina del picco ha anche **`origine` = `reale`** su `Picco presenza` e su `Presenze stimate`. Ogni pagina ha una casella di testo con le definizioni e la riga della fonte.

#### Picco di presenza

- **Scheda con cinque valori**, in alto:
  - picco di presenze stimate, tutta la fiera: **19.243**, sabato 20/12 alle 13:30;
  - massimo di persone entrate in un'ora: **7.544**, sabato 20/12 alle 10:00;
  - «Stima delle presenze: **Permanenza usata: 4 ore**», letta da `kpi.parametro.permanenza_minuti` (240) e non scritta a mano.
- **Filtro dei dati sul giorno** (selezione singola) e **grafico ad area in pila «Presenze stimate nel giorno, per padiglione»**: asse `istante`, somma di `presenze`, legenda `codice_padiglione`. Le aree dei padiglioni sono una sopra l'altra, quindi la cima è il totale della fiera. Il 20/12 arriva a 19.243 alle 13:30 e torna a zero alle 19:00.
- **Matrice «Picco di presenze stimate per giorno e padiglione»**: righe i giorni, colonne P1, P2, P3 e `TUTTI`, valori picco e ora. Filtri dell'oggetto visivo: `ambito` = `giorno`, `misura` = `presenze_stimate`. Senza totali, perché `TUTTI` è già una colonna e sommare i giorni non dà un KPI. Il filtro del giorno non la tocca (lavora su `Presenze stimate`, che non ha relazioni con `Picco presenza`): mostra sempre i tre giorni.
- **Casella di testo**: presenze stimate (solo ingressi, una persona per lettura valida, permanenza nel padiglione del varco, zero dalle 19:00, passo di 5 minuti, il picco della fiera è il massimo del totale nello stesso istante e non la somma dei picchi), persone entrate in un'ora (ora piena dell'orologio), la permanenza che si cambia solo nel database.

#### Costo per contatto

- **Scheda con cinque valori della fiera**, tutti dalla riga `TUTTI` della vista: costo per contatto utilizzabile **400,56 €**, costo per visita **18,90 €**, persone diverse che hanno lasciato un contatto **1.666**, visite agli stand **35.301**, stand venduti senza dati **26**.
- **Tabella per stand**: stand, padiglione, importo del contratto, visite, contatti, costo per visita, costo per contatto. Filtro dell'oggetto visivo `codice_stand` non è `TUTTI`, senza totali. Gli stand senza dati mostrano la scritta **«nessun dato» in grigio** in visite, contatti e nei due costi; l'importo del contratto si vede sempre.
- **Casella di testo**: contatto (lead lasciato allo stand da un visitatore con consenso e non minorenne, senza e-mail; 1.684 contatti degli stand e 1.666 persone diverse nel totale), visita (scansione del QR senza la riga di prova da 912 scansioni), costo (importo del contratto firmato; i valori della fiera solo sugli 84 stand con dati), «nessun dato» (dato mancante, non zero).

### Modello

- Le tre viste si chiamano nel modello `Presenze stimate`, `Picco presenza` e `Costo per contatto`; la tabella si chiama `Parametro`. Tutte usano i parametri `Server` e `Database` di M6 - T1.
- **Relazioni:** solo `edizione` → `Edizioni[edizione]` (molti a uno, filtro singolo) per le tre viste. Nessuna relazione con `Padiglioni`, perché `Picco presenza` e `Costo per contatto` hanno le righe `TUTTI` (lo stesso problema di M6 - T2). `Parametro` è senza relazioni.
- **Tipi e formati:** `edizione` numero intero, come in `Edizioni`; `giorno` data (formato «sabato 20 dicembre 2025»); `istante` data/ora con formato `hh:nn`; colonne numeriche con «Non riepilogare»; importi e costi in euro con 2 decimali; conteggi interi con il separatore delle migliaia.

### Misure

Ogni misura sta nella tabella della sua vista e legge una riga della vista con `SELECTEDVALUE`. Se il filtro lascia più righe (per esempio due edizioni) la misura resta vuota invece di dare un numero sbagliato, come in M6 - T2.

**`Parametro`**

```dax
Permanenza testo =
VAR ore = SELECTEDVALUE ( Parametro[permanenza_minuti] ) / 60
RETURN
    "Permanenza usata: "
        & IF ( ore = INT ( ore ), FORMAT ( ore, "0" ), FORMAT ( ore, "0.0" ) )
        & " ore"
```

**`Picco presenza`**: il picco dell'edizione per tutta la fiera, dati reali.

```dax
Picco fiera =
CALCULATE (
    SELECTEDVALUE ( 'Picco presenza'[valore] ),
    'Picco presenza'[ambito] = "edizione",
    'Picco presenza'[codice_padiglione] = "TUTTI",
    'Picco presenza'[misura] = "presenze_stimate",
    'Picco presenza'[origine] = "reale"
)

Picco fiera quando =
VAR t = [Picco fiera istante]
RETURN
    IF ( ISBLANK ( t ), BLANK (), FORMAT ( t, "dddd dd/mm" ) & " alle " & FORMAT ( t, "hh:nn" ) )
```

Con lo stesso schema: `Picco fiera istante` (`istante` invece di `valore`), `Entrati in un'ora` e `Entrati in un'ora quando` (`misura` = `entrati_in_un_ora`).

**`Costo per contatto`**: le misure «testo» della tabella per stand scrivono «nessun dato» se il valore della vista è vuoto, mai zero.

```dax
Costo per contatto testo =
VAR v = SELECTEDVALUE ( 'Costo per contatto'[costo_per_contatto] )
RETURN IF ( ISBLANK ( v ), "nessun dato", FORMAT ( v, "#,##0.00 €" ) )

Colore riga =
IF ( SELECTEDVALUE ( 'Costo per contatto'[dati] ) = "nessun dato", "#8A8A8A", "#252423" )

Costo per contatto fiera =
CALCULATE ( SELECTEDVALUE ( 'Costo per contatto'[costo_per_contatto] ), 'Costo per contatto'[codice_stand] = "TUTTI" )

Stand nessun dato =
CALCULATE (
    COUNTROWS ( 'Costo per contatto' ),
    'Costo per contatto'[dati] = "nessun dato",
    'Costo per contatto'[codice_stand] <> "TUTTI"
)
```

Con lo stesso schema: `Costo per visita testo`, `Visite testo` e `Contatti testo` (formato `#,##0`); `Costo per visita fiera`, `Persone diverse` (`contatti` della riga `TUTTI`) e `Visite fiera`. `Colore riga` è il colore del carattere, con la formattazione condizionale «Valore del campo», delle quattro colonne «testo» della tabella.

### Confronto fra report e vista SQL

Atteso: «Fatto quando» della task e `docs/lavoro-svolto/M2/viste-kpi.md` (seconda parte). Vista SQL: query 6–11 qui sotto, lanciate il 23/11 sul database di sviluppo su Azure. Report: valore letto sulla pagina.

| Valore (2025) | Atteso | Vista SQL | Report | Esito |
|---|---|---|---|---|
| Permanenza, chiusura | 4 ore, 19:00 | 240 minuti, 19:00 | «Permanenza usata: 4 ore» | uguale |
| Picco a 4 ore, tutta la fiera | ~19.200, sabato 20/12 verso le 13:30 (19.243 in M2 - T13) | 19.243, 20/12 13:30 | 19.243, sabato 20/12 alle 13:30 | uguale |
| Picco P1 / P2 / P3 | ~13.400 / ~3.900 / ~1.900 (13.406 / 3.893 / 1.944) | 13.406 / 3.893 / 1.944, tutti alle 13:30 | uguale, nella riga del 20/12 della matrice | uguale |
| Persone entrate in un'ora | 7.544, sabato 20/12 alle 10 | 7.544, 20/12 10:00 (P1 5.269, P2 1.485, P3 790) | 7.544, sabato 20/12 alle 10:00 | uguale |
| Picco degli altri giorni, tutta la fiera | — | 19/12: 14.464 alle 13:10; 21/12: 15.451 alle 13:30 | uguale nella matrice | uguale |
| Costo per contatto utilizzabile, fiera | 400,56 € | 400,56 € | 400,56 € | uguale |
| Costo per visita, fiera | 18,90 € | 18,9 € | 18,90 € | uguale |
| Persone diverse | 1.666 | 1.666 | 1.666 | uguale |
| Visite | 35.301 | 35.301 | 35.301 | uguale |
| Importo dei soli stand con dati | 667.335,95 € (M2 - T13) | 667.335,95 € | — (non mostrato) | — |
| Stand con dati / «nessun dato» | 84 / 26 | 84 / 26 | 26 nella scheda e 26 righe «nessun dato» nella tabella | uguale |
| Contatti degli stand con dati | 1.684 | 1.684 | somma non mostrata (la tabella non ha totali) | — |
| Valori a zero | nessuno | 0 | nessuno | uguale |

Il «Contesto» della task dà valori arrotondati («circa 19.200», «P1 circa 13.400»): il report mostra quelli esatti della vista. I 26 stand «nessun dato» hanno l'importo del contratto (`con_importo` = 26 nella query 11) e tutti gli altri valori vuoti.

### Query di controllo

Come le query 1–5: connettore PostgreSQL di Power BI Desktop, Opzioni avanzate, utente `ruolo_analisi`, senza `;`, «Annulla» sull'anteprima. `ruolo_analisi` legge anche `kpi.parametro` (privilegi di default di V007).

```sql
-- 6. Parametri
SELECT id, permanenza_minuti, chiusura FROM kpi.parametro

-- 7a. Nomi usati nella vista del picco
SELECT DISTINCT origine, ambito, misura FROM kpi.picco_presenza

-- 7b. Tipo di istante
SELECT DISTINCT pg_typeof(istante)::text AS tipo FROM kpi.picco_presenza

-- 7c. Padiglioni delle presenze stimate (nessuna riga TUTTI)
SELECT DISTINCT codice_padiglione FROM kpi.presenze_stimate

-- 8. Picco dell'edizione 2025
SELECT ambito, giorno, codice_padiglione, misura, valore, istante
FROM kpi.picco_presenza
WHERE edizione = 2025 AND origine = 'reale' AND ambito = 'edizione'
ORDER BY misura, codice_padiglione

-- 9. Picco per giorno 2025
SELECT giorno, codice_padiglione, misura, valore, istante
FROM kpi.picco_presenza
WHERE edizione = 2025 AND origine = 'reale' AND ambito = 'giorno'
ORDER BY misura, giorno, codice_padiglione

-- 10. Costo per contatto, riga della fiera
SELECT edizione, importo_eur, visite, contatti, costo_per_visita, costo_per_contatto, dati
FROM kpi.costo_per_contatto
WHERE codice_stand = 'TUTTI'

-- 11. Stand con dati e senza dati
SELECT dati, COUNT(*) AS stand, SUM(visite) AS visite, SUM(contatti) AS contatti,
       COUNT(importo_eur) AS con_importo, COUNT(costo_per_contatto) AS con_costo,
       SUM(CASE WHEN costo_per_contatto = 0 OR costo_per_visita = 0 THEN 1 ELSE 0 END) AS a_zero
FROM kpi.costo_per_contatto
WHERE codice_stand <> 'TUTTI'
GROUP BY dati
```

Risultati del 23/11: (6) una riga, 240 e 19:00; (7a) `origine` solo `reale`, `ambito` `edizione` e `giorno`, `misura` `presenze_stimate` ed `entrati_in_un_ora`; (7b) `timestamp with time zone`; (7c) P1, P2, P3; (8)–(11) i valori della tabella di confronto. La query 11 dà `nessun dato` 26 stand, visite e contatti vuoti, 26 con importo, 0 con costo, 0 a zero; `ok` 84 stand, 35.301 visite, 1.684 contatti, 0 a zero.

### Come l'ho provato

1. **Viste su Azure:** query 6–11 con `ruolo_analisi` il 23/11, prima di toccare il report. Tutti i valori sono uguali a quelli di M2 - T13.<!-- solo team --> Alessio aveva scritto che `db/prove/kpi_parte2.sql` non è stato eseguito su Azure: queste query confermano almeno i valori che usa il report.<!-- fine solo team -->
2. **Misure:** ogni misura nuova messa per un momento in una tabella della pagina «Prova valori», con una riga per edizione, e confrontata con la vista, poi tolta. Il 2025 dà i valori della tabella di confronto. Il 2024 dà 15.859 (sabato 21/12 alle 13:30) e 6.281 (sabato 21/12 alle 10:00), uguali alla vista. Il 2026 non ha righe e le misure restano vuote.
3. **Pagine:** ogni numero della tabella di confronto letto sulla sua pagina, colonna «Report». Il grafico del 20/12 arriva a 19.243 alle 13:30 e scende a zero alle 19:00.
4. **«nessun dato»:** 26 nella scheda; nella tabella, ordinata per costo per contatto, le righe «nessun dato» sono 26, in grigio, e nessuna cella è a zero.
5. **Totali:** i valori della fiera vengono dalla riga `TUTTI`. Prima di spegnere i totali, la tabella per stand sommava i contatti degli stand (1.684), non le persone diverse (1.666); la matrice del picco sommava i picchi dei tre giorni (34.259 per P1). Tutti e due i totali sono spenti.
6. **Dati personali:** nessuna e-mail e nessun nome nel modello. `Costo per contatto` ha i codici del contratto e dell'espositore, che la pagina non mostra.

**Prova a mano:** aprire il file, «Aggiorna», lanciare le query 6–11 con `ruolo_analisi` e confrontare i numeri con le due pagine; contare le righe «nessun dato» della tabella (26).

### Cosa ho deciso

- **«Contatto» secondo la decisione del 16/11**<!-- solo team -->, non secondo il passo 4 della task («una visita, non un'email»)<!-- fine solo team -->: nella pagina il contatto è un lead lasciato allo stand da un visitatore con consenso e non minorenne, e nessuna e-mail arriva al report.<!-- solo team --> Anche la riga «Non usare i contatti con email del 2025» di «Cosa NON fare» è superata dalla stessa decisione.<!-- fine solo team -->
- **Valori della fiera dalla riga `TUTTI`**, mai sommati in Power BI. Per gli stand i contatti sono le righe (1.684 in tutto); per la fiera sono le persone diverse (1.666). La somma degli stand darebbe un altro costo per contatto.
- **«nessun dato» come testo**, con misure che scrivono la parola quando la vista ha il valore vuoto, e **in grigio** con la misura `Colore riga`. Le colonne di visite, contatti e costi sono quindi testo: ordinarle mette i valori in ordine alfabetico, non numerico. Si ordina per stand o per importo.
- **La permanenza letta da `kpi.parametro`.** È una tabella e non una vista, ma è nello schema `kpi`, `ruolo_analisi` la legge e la task la indica come fonte della permanenza. Così la pagina scrive la permanenza vera senza scriverla a mano. **Nessun selettore**: la tabella ha un solo valore (240) e il report non la cambia.
- **Solo il 2025** in tutte e due le pagine: è l'edizione con i valori attesi. La vista del picco ha anche il 2024, ma nessuno l'ha confrontato con un valore atteso; la vista del costo ha solo il 2025.
- **`origine` = `reale`** sia nei filtri di pagina sia dentro le misure del picco, così i dati del simulatore non entrano nemmeno se un giorno saranno nelle viste.
- **Relazioni solo con `Edizioni`**, non con `Padiglioni`, per le righe `TUTTI`. Per i padiglioni si usa la colonna `codice_padiglione` della vista.
- **Una matrice per il picco per giorno e padiglione** invece di una tabella separata per il picco dell'edizione: nella query 8 i picchi di P1, P2 e P3 sono tutti alle 13:30 del 20/12, lo stesso istante del picco della fiera, quindi la riga del 20/12 della matrice dà già i valori del «Fatto quando».

<!-- solo team -->
### Testi della task da allineare

1. Il passo 4 («una visita, non un'email») e la riga «Non usare i contatti con email del 2025» sono superati dalla decisione del 16/11, come dice la task stessa nelle Novità.
2. Il «Contesto» dà il picco arrotondato («circa 19.200»): il valore della vista è 19.243.

<!-- fine solo team -->
### Cosa resta aperto

1. **Fuso orario di `istante`.** La vista dà `timestamp with time zone`. Power Query l'ha caricata come data/ora nell'ora del PC (13:30 sul PC della scuola, in Italia). Se il report venisse aggiornato da un PC o da un servizio con un altro fuso orario, le ore si sposterebbero. Se servirà, si converte la colonna in Power Query a un fuso fisso.
2. **Il 2024 del picco** (15.859 e 6.281) c'è nella vista ma non nel report, perché non è stato confrontato con nessun valore atteso.
3. **Cambiare la permanenza dal cruscotto** richiede un permesso in più (M2 - T13, punto aperto 2; M7 - T4). Il report la mostra soltanto.
4. **«Utilizzabile»** è una nostra definizione che il cliente deve ancora confermare (M2 - T12, punto aperto 7).
<!-- solo team -->
5. **`db/prove/kpi_parte2.sql` su Azure** non è stato eseguito (M2 - T13). Le query 6–11 confermano i valori usati dal report, non tutta la prova.
6. **Password di `ruolo_analisi`** da cambiare (M6 - T1, punto aperto 5).

<!-- fine solo team -->
### Aggiornamento del 27/11/2026: contatti dopo V020

Il 26/11 il cliente ha risposto che il costo per contatto della fiera conta un indirizzo per espositore, non una persona una volta sola (`docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`). Dopo V020 la riga `TUTTI` di `kpi.costo_per_contatto` ha **1.684 contatti e 396,28 €** (prima 1.666 persone diverse e 400,56 €); costo per visita (18,90 €), visite (35.301), stand «nessun dato» (26) e valori per stand non cambiano. Dopo «Aggiorna» la pagina «Costo per contatto» mostra 396,28 € e 1.684. Le tabelle qui sopra restano quelle del 23/11. La distinzione fra i contatti degli stand (1.684) e le persone diverse della fiera (1.666), in «Costo per contatto» e in «Cosa ho deciso», non vale più: anche per la fiera i contatti sono le righe.

Cambi al report fatti in M6 - T5 (`docs/lavoro-svolto/M6/controllo-dax.md`):

- la misura `Persone diverse` si chiama **`Contatti fiera`** (stessa formula: `contatti` della riga `TUTTI`); l'etichetta della scheda è «Contatti lasciati agli stand»;
- nella casella di testo la frase sulle 1.666 persone diverse è sostituita da: «Il totale della fiera divide l'importo degli 84 stand con dati per i contatti (1.684): un contatto è un indirizzo lasciato a un espositore, quindi la stessa persona conta una volta per ogni espositore a cui lascia il contatto.»;
- la pagina «Prova valori» è nascosta;
- nella matrice del picco per giorno e padiglione la colonna «Picco» si chiama «Picco stimato».

---

## M6 - T4 · Report completo con il 2026

Autore: Albert Buche Spinu (BAD). Data: 25/11/2026.

Tre pagine nuove nello stesso file `power-bi/arcade-direzione.pbix`: «Contratti 2026», «Tre edizioni» e «Rinnovi». Leggono `kpi.saturazione` e `kpi.ricavo_per_mq` (dalla V018 contano solo i contratti firmati, decisione di Firas del 21/11) e la vista nuova `kpi.rinnovi` (M2 - T16, V013, applicata su Azure il 18/11). Il report non ricalcola nessun KPI: chi è tornato, perso o nuovo lo decide la vista; il report conta le righe e somma i valori. I numeri vengono dal database di sviluppo su Azure e sono da validare.

I contratti 2026 di oggi sono dimostrativi. Sul database di Azure ci sono solo `C2026-9001` e `C2026-9002` di M8 - T11 (1.000 € ciascuno, senza sconto, sugli stand di prova `P1-Z91` da 12 m² e `P1-Z92` da 16 m²). Non sono vendite vere e le pagine lo scrivono.<!-- solo team --> Il «contratto 2026 del SAL 2» citato dalla task è stato cancellato il 18/11; i contratti di prova di M4 - T3 il 21/11 e non sono ancora stati ricreati (nella vista non ci sono i 144 m² di `P1-A07`).<!-- fine solo team -->

### Le pagine

| Pagina | Filtro di pagina | Cosa mostra | Vista | Domanda del brief (p. 8) |
|---|---|---|---|---|
| Contratti 2026 | edizione = 2026 | Stand venduti, m², saturazione, contratti e imponibile; matrice per padiglione | `kpi.saturazione`, `kpi.ricavo_per_mq` | Contratti 2026 venduti |
| Tre edizioni | edizione = 2024, 2025, 2026 | Gli stessi otto indicatori commerciali per le tre edizioni; saturazione per padiglione | `kpi.saturazione`, `kpi.ricavo_per_mq` | Come va il 2026 rispetto agli anni prima |
| Rinnovi | edizione = 2025 | Tasso di rinnovo, tornati, persi e nuovi con il valore; tabella per stato | `kpi.rinnovi` | Quali espositori tornano e quali perdiamo |

Ogni pagina ha una casella di testo con le definizioni e la riga «Fonte: viste `kpi.*`. Definizioni concordate con il cliente il 5/11; numeri da validare.»

#### Contratti 2026

- **Scheda con cinque valori**: Stand venduti, m² venduti, Saturazione %, Contratti, Imponibile. Senza padiglione le misure danno la riga `TUTTI`.
- **Matrice per padiglione**, copiata dalla pagina «Saturazione» con il suo filtro `Saturazione[codice_padiglione]` non è `TUTTI`: m² venduti e disponibili, stand venduti e disponibili, saturazione, riga «Totale» = `TUTTI`.
- **Casella di testo**: fonte delle due viste, «venduto» = firmato, i due contratti dimostrativi, i 132 stand (con i due di prova), il perché di «nessun dato», P2 e P3 senza stand venduti.

#### Tre edizioni

- **Matrice «Tre edizioni a confronto»**, valori sulle righe, colonne 2024, 2025 e 2026, senza totali (sommerebbero le edizioni): stand venduti, stand disponibili, m² venduti, m² disponibili, saturazione, ricavo per m², contratti, imponibile.
- **Grafico a barre «Saturazione per padiglione»**, copiato dalla pagina «Saturazione»: una barra per edizione.
- **Casella di testo**: indicatori e viste, totali dalla riga `TUTTI`, 2026 dimostrativo, 2027 escluso, visitatori solo nella pagina «Confronto».

#### Rinnovi

- **Scheda con sette valori**: Tasso di rinnovo, Espositori 2024, Tornati nel 2025, Persi, Valore dei persi (2024), Nuovi nel 2025, Valore dei nuovi (2025).
- **Tabella «Espositori per stato»**: stato, espositori, valore 2024, valore 2025, con i totali. I totali sono gli imponibili 2024 e 2025 della pagina «Tre edizioni».
- **Casella di testo**: definizioni di tornato, perso, nuovo, valore e tasso; coerenza del rinnovo dichiarato; 2025 → 2026 non calcolato (il rinnovo riguarda il 2027, risposta C6).

### Modello

- **`Rinnovi`** (vista `kpi.rinnovi`), con i parametri `Server` e `Database` di M6 - T1. Tipi: `edizione` e `edizione_precedente` numero intero; `valore_precedente_eur` e `valore_eur` decimale fisso; `rinnovo_dichiarato` e `rinnovo_coerente` vero/falso; codici e `stato` testo. Colonne numeriche con «Non riepilogare». 128 righe (70 + 18 + 40).
- **Relazione** solo `Rinnovi[edizione]` → `Edizioni[edizione]` (molti a uno, filtro singolo, attiva). Nessuna relazione con `Padiglioni`.
- **Colonne nascoste** nella visualizzazione report: `id_espositore`, `contratto_precedente`, `contratto`. Non sono dati personali (codici, nessun nome né e-mail), ma nelle pagine non servono.
- **`Edizioni` non è cambiata**: è la `Table.Combine` delle colonne `edizione` di `Visitatori unici`, `Presenze giornaliere`, `Saturazione` e `Ricavo per mq`, con Distinti. Dopo «Aggiorna» ha 2024, 2025, 2026 e 2027, perché `kpi.saturazione` ha anche il 2027 (0 stand venduti). `Rinnovi` non serve nella `Table.Combine`: ha solo il 2025.
- **«Aggiorna» su tutto il modello**: «Chiudi e applica» aveva caricato solo `Rinnovi`, e la saturazione 2026 restava allo 0,0% vecchio. Dopo «Aggiorna» è 0,6%, come la vista.

### Misure

**`Rinnovi`**: contano le righe della vista per stato o sommano i suoi valori. L'unico calcolo è il tasso di rinnovo, rapporto fra due conteggi della stessa vista, come le variazioni di M6 - T2.

```dax
Tornati = CALCULATE ( COUNTROWS ( Rinnovi ), Rinnovi[stato] = "tornato" )

Espositori edizione precedente =
CALCULATE ( COUNTROWS ( Rinnovi ), Rinnovi[stato] IN { "tornato", "perso" } )

Tasso di rinnovo = DIVIDE ( [Tornati], [Espositori edizione precedente] )

Valore persi = CALCULATE ( SUM ( Rinnovi[valore_precedente_eur] ), Rinnovi[stato] = "perso" )

Rinnovo dichiarato diverso =
COALESCE ( CALCULATE ( COUNTROWS ( Rinnovi ), Rinnovi[rinnovo_coerente] = FALSE () ), 0 )

Valore persi testo = FORMAT ( [Valore persi], "#,##0.00 €" )
```

Con lo stesso schema: `Persi` e `Nuovi` (`stato` = `perso`, `nuovo`); `Valore nuovi` (`valore_eur`, `nuovo`); `Valore tornati edizione precedente` e `Valore tornati edizione` (`tornato`); `Espositori` (`COUNTROWS ( Rinnovi )`), `Valore edizione precedente` e `Valore edizione` (`SUM` delle due colonne) per la tabella per stato; `Valore nuovi testo`. In `Rinnovo dichiarato diverso` lo zero è un vero zero (nessuna incoerenza), non un dato mancante. Le due misure «testo» dei valori servono perché la scheda nuova abbreviava gli euro («€ 131,21K») e in questa versione di Power BI non ha l'impostazione «Unità di visualizzazione».

**`Ricavo per mq`**: tre misure «testo», con lo schema di M6 - T3. Scrivono «nessun dato» quando la vista non ha il valore, mai zero.

```dax
Imponibile testo =
VAR v = [Imponibile]
RETURN IF ( ISBLANK ( v ), "nessun dato", FORMAT ( v, "#,##0.00 €" ) )
```

Con lo stesso schema: `Numero contratti testo` (formato `#,##0`) e `Ricavo per m² testo` (`#,##0.00 €`).

### Confronto fra report e vista SQL

Atteso: «Fatto quando» della task e `docs/lavoro-svolto/M2/rapporto-qualita.md` (rinnovi). Vista SQL: query 13–15 qui sotto, lanciate il 25/11 sul database di sviluppo su Azure. Report: valore letto sulla pagina dopo «Aggiorna».

**Rinnovi 2024 → 2025 (`kpi.rinnovi`)**

| Valore | Atteso | Vista SQL | Report | Esito |
|---|---|---|---|---|
| Tornati / espositori 2024 | 70 su 88 | 70 tornati, 18 persi | 70 · 88 | uguale |
| Tasso di rinnovo | 79,5% | 70 / 88 | 79,5% | uguale |
| Persi, valore 2024 | 18 per 131.210 € | 18 · 131.210,00 | 18 · 131.210,00 € | uguale |
| Nuovi, valore 2025 | 40 per 195.684 € | 40 · 195.684,45 | 40 · 195.684,45 € | uguale |
| Tornati, valore 2024 · 2025 | — | 575.100,35 · 626.046,15 | 575.100,35 € · 626.046,15 € | uguale |
| Rinnovo dichiarato diverso dallo stato | nessuno | `dichiarato_si` 70 sui tornati, 0 sui nuovi; `rinnovo_coerente` sempre vero | 0 | uguale |
| Totali della tabella per stato | imponibile 2024 e 2025 | 706.310,35 · 821.730,60 | 128 · 706.310,35 € · 821.730,60 € | uguale |

Tornati + persi = 575.100,35 + 131.210,00 = 706.310,35 € (imponibile 2024); tornati + nuovi = 626.046,15 + 195.684,45 = 821.730,60 € (imponibile 2025): `kpi.rinnovi` e `kpi.ricavo_per_mq` sono coerenti, e il «valore» della vista è l'imponibile del contratto.

**Tre edizioni (`kpi.saturazione`, `kpi.ricavo_per_mq`, riga `TUTTI`)**

| Valore | Vista SQL 2024 · 2025 · 2026 | Report 2024 · 2025 · 2026 | Esito |
|---|---|---|---|
| Stand venduti / disponibili | 88 / 115 · 110 / 130 · 2 / 132 | uguale | uguale |
| m² venduti / disponibili | 3.028 / 4.580 · 3.313 / 4.677 · 28 / 4.705 | uguale | uguale |
| Saturazione | 66,1% · 70,8% · 0,6% | uguale | uguale |
| Ricavo per m² | 159,15 · 170,79 · nessuna riga | 159,15 € · 170,79 € · nessun dato | uguale |
| Contratti | 88 · 110 · nessuna riga | 88 · 110 · nessun dato | uguale |
| Imponibile | 706.310,35 · 821.730,60 · nessuna riga | 706.310,35 € · 821.730,60 € · nessun dato | uguale |
| Saturazione P1 / P2 / P3 | 95,5 / 22,4 / 100 · 98,5 / 28,6 / 100 · 1,2 / 0 / 0 | uguale nel grafico | uguale |

I valori 2024 e 2025 sono gli stessi di M6 - T2: la V018 non li ha cambiati.

**Contratti 2026 (matrice per padiglione)**

| Padiglione | m² venduti / disp. | Stand venduti / disp. | Saturazione | Report |
|---|---|---|---|---|
| P1 | 28 / 2.406 | 2 / 47 | 1,2% | uguale |
| P2 | (vuoto) / 1.860 | 0 / 40 | 0,0% | uguale |
| P3 | (vuoto) / 439 | 0 / 45 | 0,0% | uguale |
| Totale (`TUTTI`) | 28 / 4.705 | 2 / 132 | 0,6% | uguale |

### Query di controllo

Come le query 1–11: connettore PostgreSQL di Power BI Desktop, Opzioni avanzate, utente `ruolo_analisi`, senza `;`, «Annulla» sull'anteprima.

```sql
-- 12. Colonne delle viste usate
SELECT table_name, column_name, data_type
FROM information_schema.columns
WHERE table_schema = 'kpi' AND table_name IN ('rinnovi', 'saturazione', 'ricavo_per_mq')
ORDER BY table_name, ordinal_position

-- 13. Saturazione, tre edizioni
SELECT edizione, codice_padiglione, mq_venduti, mq_disponibili,
       stand_venduti, stand_disponibili,
       ROUND((saturazione * 100)::numeric, 1) AS saturazione_pct
FROM kpi.saturazione
WHERE edizione IN (2024, 2025, 2026)
ORDER BY edizione, codice_padiglione

-- 14. Ricavo e imponibile, tre edizioni
SELECT edizione, codice_padiglione, mq_venduti, contratti,
       ROUND(ricavo_eur::numeric, 2) AS ricavo_eur,
       ROUND(ricavo_per_mq::numeric, 2) AS ricavo_per_mq,
       ricavo_extra_eur, ricavo_sponsorizzazioni_eur, imponibile_eur
FROM kpi.ricavo_per_mq
WHERE edizione IN (2024, 2025, 2026)
ORDER BY edizione, codice_padiglione

-- 15. Rinnovi per edizione e stato
SELECT edizione, edizione_precedente, stato,
       COUNT(*) AS espositori,
       SUM(valore_precedente_eur) AS valore_precedente_eur,
       SUM(valore_eur) AS valore_eur,
       SUM(CASE WHEN rinnovo_dichiarato THEN 1 ELSE 0 END) AS dichiarato_si,
       COUNT(rinnovo_dichiarato) AS dichiarato_non_vuoto
FROM kpi.rinnovi
GROUP BY edizione, edizione_precedente, stato
ORDER BY edizione, stato

-- 16. Definizione di kpi.ricavo_per_mq (l'anteprima la tronca: il testo intero è in V018)
SELECT definition FROM pg_views
WHERE schemaname = 'kpi' AND viewname = 'ricavo_per_mq'
```

Risultati del 25/11: (12) `kpi.rinnovi` ha `edizione`, `edizione_precedente`, `id_espositore`, `stato`, `contratto_precedente`, `valore_precedente_eur`, `contratto`, `valore_eur`, `rinnovo_dichiarato` e `rinnovo_coerente` (l'ultima compare in Power Query: l'anteprima della query era troncata); nessun nome né e-mail. (13) e (14) i valori delle tabelle di confronto; la query 14 non ha nessuna riga 2026. (15) solo righe 2025 ← 2024: nuovo 40, perso 18, tornato 70, nessuna riga 2026. (16) l'inizio della definizione, uguale a `db/migrazioni/V018__kpi_solo_contratti_firmati.sql`.

### Come l'ho provato

1. **Viste su Azure:** query 12–16 con `ruolo_analisi` il 25/11, prima di toccare il report.
2. **Misure:** le misure dei rinnovi messe per un momento in una tabella della pagina «Prova valori», con una riga per edizione, e confrontate con la query 15, poi tolte. Il 2025 dà i valori della tabella di confronto; il 2024 è vuoto (0 solo in `Rinnovo dichiarato diverso`).
3. **Aggiornamento:** «Aggiorna» su tutto il modello dopo l'aggiunta di `Rinnovi`; la riga 2026 della saturazione passa da 0,0% a 0,6%, come la vista.
4. **Pagine:** ogni numero delle tabelle di confronto letto sulla sua pagina, colonna «Report».
5. **Totali:** nelle matrici la riga «Totale» è la riga `TUTTI` (2 / 132 stand, 0,6%; non la media dei padiglioni). Nella matrice delle tre edizioni i totali sono spenti. Nella tabella per stato dei rinnovi i totali sono accesi e danno gli imponibili 2024 e 2025.
6. **Dati personali:** `Rinnovi` ha solo codici di espositore e di contratto, nascosti nella visualizzazione report; nessun nome né e-mail nel modello.

**Prova a mano:** aprire il file, «Aggiorna», lanciare le query 12–16 con `ruolo_analisi` e confrontare i numeri con le tre pagine; nella pagina «Contratti 2026» controllare che compaiano i due contratti dimostrativi (2 stand, 28 m²).

### Cosa ho deciso

- **I rinnovi si leggono da `kpi.rinnovi`** (c'è dal 18/11): nessun calcolo dei rinnovi in Power BI, solo conteggi e somme delle righe della vista e il tasso come rapporto fra due conteggi.
- **Solo 2024 → 2025 nella pagina «Rinnovi»**: la vista non ha righe 2025 → 2026 e per il cliente il rinnovo riguarda l'edizione 2027 (risposta C6 del 5/11). Mostrare i due contratti dimostrativi come «rinnovi 2026» sarebbe fuorviante.
- **«Nessun dato» e non zero** per contratti, imponibile e ricavo per m² del 2026: la vista non ha la riga, e calcolarli in Power BI definirebbe un numero fuori dalla vista.
- **Indicatori commerciali nelle tre edizioni**: stand, m², saturazione, ricavo per m², contratti e imponibile. I visitatori 2026 non esistono (la fiera è a dicembre e le visite dimostrative hanno `origine` simulatore); visitatori e presenze 2024-2025 restano nella pagina «Confronto».
- **2027 escluso dal filtro della pagina «Tre edizioni»**: è nel database ma senza contratti, e una saturazione allo 0% sarebbe fuorviante (come il 2026 in M6 - T2). Le pagine di M6 - T2 e M6 - T3 hanno già un filtro di pagina sulle loro edizioni.
- **Due stand di prova contati fra i disponibili**: è quello che dà la vista; il report non lo corregge, lo dice nelle caselle di testo e qui sotto.
- **Tabella per stato con i totali accesi**: a differenza delle altre tabelle, qui la somma ha senso (128 espositori diversi nelle due edizioni, imponibile 2024 e 2025).

### Buchi segnalati

1. **`kpi.ricavo_per_mq` non ha righe 2026.** La vista unisce metri e ricavi con un join interno, e ricavi parte da `commerciale.riga_contratto`: i contratti dimostrativi non hanno righe di contratto, quindi il padiglione P1 del 2026 sparisce, compresi contratti e imponibile, che pure sono in metri. Un contratto venduto dall'app ha le sue righe e comparirebbe. Però `kpi.saturazione` conta un contratto firmato senza righe e `kpi.ricavo_per_mq` no.<!-- solo team --> Segnalato ad Alessio il 25/11.<!-- fine solo team -->
2. **Planimetria 2026 con 132 stand invece di 130.** Lo script di M8 - T11 crea gli stand `P1-Z91` e `P1-Z92` (28 m²), che `kpi.saturazione` conta fra i disponibili del P1 (47 stand, 2.406 m²). Finché ci sono i dati demo, la saturazione 2026 è calcolata su una planimetria con due stand di prova.<!-- solo team --> Segnalato ad Alessio il 25/11.<!-- fine solo team -->
3. **Edizione 2027 nel database.** `kpi.saturazione` ha righe 2027 (0 stand venduti): esclusa dal report con i filtri di pagina.

<!-- solo team -->
### Testi della task da allineare

1. «Prova a mano: controlla che il contratto 2026 del SAL 2 compaia»: quel contratto è stato cancellato il 18/11; al suo posto ci sono i due contratti dimostrativi di M8 - T11 (Novità del 21/11 e del 23/11 nella task).
2. «Il 2026 ha lo stesso numero di stand del 2025 (130)»: nella vista sono 132, con i due stand di prova.
3. Passi 5 e 6 (vista dei rinnovi mancante): non servono, `kpi.rinnovi` c'è dal 18/11.
4. Nella sezione M6 - T2 di questo documento, «Domande del brief», la riga «Quali espositori tornano e quali si perdono» ora ha la risposta: pagina «Rinnovi» (M6 - T4).

<!-- fine solo team -->
### Cosa resta aperto

1. **Contratti 2026 veri:** il report li mostrerà man mano che entrano nel database firmati.<!-- solo team --> I contratti di prova di M4 - T4 e M5 (da ricreare e togliere entro il 1/12) e i dati demo di M8 - T11 (`npm run demo -- --togli`) cambiano i numeri 2026 quando ci sono.<!-- fine solo team -->
2. **Righe 2026 di `kpi.ricavo_per_mq`** con i contratti dimostrativi (buco 1)<!-- solo team -->: decide Alessio se cambiare la vista o se va bene così<!-- fine solo team -->.
3. **Rinnovi 2026 → 2027 e prelazione** con la scadenza come parametro (risposta C6): nessuna vista ancora; quando ci sarà, la pagina «Rinnovi» si estende.
<!-- solo team -->
4. **Password di `ruolo_analisi`** da cambiare (M6 - T1, punto aperto 5).
5. **Rami di M6 - T2 e M6 - T3:** al 25/11 `git log` mostrava ancora `origin/m6-t2-report-2024-25` e `origin/m6-t3-report-picco-e-costo-per-contatto`; da controllare con `git fetch origin --prune` e, se ci sono ancora, da cancellare (regola 6 di `AGENTS.md`).
<!-- fine solo team -->
