# M6 - T5 · Controllo con misura DAX

Autore: Albert Buche Spinu (BAD). Data: 27/11/2026.

Nel file `power-bi/arcade-direzione.pbix` c'è una pagina nuova, «Controllo», che ricalcola con misure DAX il ricavo per m² e il costo per contatto e li confronta con le viste SQL. Le misure leggono **solo le righe di dettaglio** delle viste (padiglioni e stand) e mai la riga `TUTTI`; il valore della vista è proprio la riga `TUTTI`. Così il ricalcolo non usa il numero che deve controllare. I **visitatori unici non sono ricalcolati**: la vista non ha righe di dettaglio (sotto, «Visitatori unici»). I numeri vengono dal database di sviluppo su Azure, dopo V020, e sono da validare.

<!-- solo team -->
Nella stessa pull request ci sono le correzioni del 26/11 al report (`docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md` e `docs/decisioni/2026-11-26-controllo-delle-task.md`), descritte in «Correzioni del 26/11».

<!-- fine solo team -->
## Da quali dati

Il modello ha già le viste con tutte le righe (M6 - T1, T3): nessuna query nuova.

| Indicatore | Tabella del modello (vista) | Righe usate dalla misura | Valore della vista |
|---|---|---|---|
| Ricavo per m² | `Ricavo per mq` (`kpi.ricavo_per_mq`) | P1, P2, P3 di ogni edizione: `ricavo_eur` e `mq_venduti` | `ricavo_per_mq` della riga `TUTTI` |
| Costo per contatto | `Costo per contatto` (`kpi.costo_per_contatto`) | i 110 stand del 2025 con `dati` = `ok` (84): `importo_eur` e `contatti` | `costo_per_contatto` della riga `TUTTI` |
| Visitatori unici | `Visitatori unici` (`kpi.visitatori_unici`) | nessuna: la vista ha una riga per edizione | — |

Nella vista tabella di Power BI, dopo «Aggiorna»: `Ricavo per mq` 10 righe (2024 e 2025 con P1, P2, P3 e `TUTTI`; 2026 con P1 e `TUTTI`), `Costo per contatto` 111 righe (110 stand e `TUTTI`).

## Misure

Le misure stanno nella tabella della loro vista. Il ricalcolo è arrotondato a 2 decimali con `ROUND`, perché la vista salva i valori già arrotondati: senza, la differenza sul 2024 sarebbe 0,0018 € (481.911,85 ÷ 3.028 = 159,1518…). Il valore della vista è letto con `SELECTEDVALUE`, quindi resta vuoto se nella riga del visual ci sono più edizioni.

**`Ricavo per mq`**

```dax
Ricavo per m² DAX =
ROUND (
    DIVIDE (
        CALCULATE ( SUM ( 'Ricavo per mq'[ricavo_eur] ), 'Ricavo per mq'[codice_padiglione] <> "TUTTI" ),
        CALCULATE ( SUM ( 'Ricavo per mq'[mq_venduti] ), 'Ricavo per mq'[codice_padiglione] <> "TUTTI" )
    ),
    2
)

Ricavo per m² vista =
CALCULATE (
    SELECTEDVALUE ( 'Ricavo per mq'[ricavo_per_mq] ),
    'Ricavo per mq'[codice_padiglione] = "TUTTI"
)

Ricavo per m² differenza = [Ricavo per m² DAX] - [Ricavo per m² vista]
```

**`Costo per contatto`**: l'importo e i contatti dei soli stand con dati. Gli stand «nessun dato» hanno l'importo del contratto ma non i contatti, quindi il filtro `dati` = `ok` serve in tutti e due i `CALCULATE`.

```dax
Costo per contatto DAX =
ROUND (
    DIVIDE (
        CALCULATE (
            SUM ( 'Costo per contatto'[importo_eur] ),
            'Costo per contatto'[codice_stand] <> "TUTTI",
            'Costo per contatto'[dati] = "ok"
        ),
        CALCULATE (
            SUM ( 'Costo per contatto'[contatti] ),
            'Costo per contatto'[codice_stand] <> "TUTTI",
            'Costo per contatto'[dati] = "ok"
        )
    ),
    2
)

Costo per contatto vista =
CALCULATE (
    SELECTEDVALUE ( 'Costo per contatto'[costo_per_contatto] ),
    'Costo per contatto'[codice_stand] = "TUTTI"
)

Costo per contatto differenza = [Costo per contatto DAX] - [Costo per contatto vista]
```

Formato di tutte e sei: valuta (€), 2 decimali.

## La pagina «Controllo»

- **Tabella del ricavo per m²**: `Ricavo per mq[edizione]` (non riepilogata), `Ricavo per m² DAX`, `Ricavo per m² vista`, `Ricavo per m² differenza`. Filtro dell'oggetto visivo: edizione 2024 e 2025 (il 2026 ha un padiglione solo, quindi il confronto non direbbe niente). Senza totali.
- **Tabella del costo per contatto**: `Costo per contatto[edizione]` (non riepilogata) e le tre misure. La vista ha solo il 2025. Senza totali.
- **Casella di testo** sui visitatori unici non ricalcolati.

## Confronto con le viste

Vista SQL: query del 27/11 con `ruolo_analisi`, come istruzione SQL nel connettore PostgreSQL di Power BI Desktop, senza `;`, «Annulla» sull'anteprima (numeri dopo le query 1–16 di `report-power-bi.md`). Misura: valore letto sulla pagina «Controllo» dopo «Aggiorna».

| Indicatore | Righe di dettaglio | Ricalcolo | Vista (`TUTTI`) | Misura DAX | Differenza |
|---|---|---|---|---|---|
| Ricavo per m² 2024 | P1 386.265,00 € / 2.270 m², P2 59.409,00 € / 416 m², P3 36.237,85 € / 342 m² | 481.911,85 ÷ 3.028 | 159,15 € | 159,15 € | 0,00 € |
| Ricavo per m² 2025 | P1 426.460,50 € / 2.342 m², P2 87.560,00 € / 532 m², P3 51.798,60 € / 439 m² | 565.819,10 ÷ 3.313 | 170,79 € | 170,79 € | 0,00 € |
| Costo per contatto 2025 | 84 stand `ok`: 667.335,95 €, 1.684 contatti (35.301 visite) | 667.335,95 ÷ 1.684 | 396,28 € | 396,28 € | 0,00 € |
| Visitatori unici | nessuna | — | 41.434 · 49.441 | — | non ricalcolati |

Gli stand «nessun dato» sono 26, con 154.394,65 € di importo e visite e contatti vuoti: con gli 84 stand `ok` fanno 821.730,60 €, l'imponibile dei 110 stand firmati (M6 - T2).

```sql
-- 17. Costo per contatto: stand raggruppati per dati
SELECT dati, count(*) AS stand, sum(importo_eur) AS importo,
       sum(visite) AS visite, sum(contatti) AS contatti
FROM kpi.costo_per_contatto
WHERE edizione = '2025' AND codice_stand <> 'TUTTI'
GROUP BY dati

-- 18. Costo per contatto: riga della fiera
SELECT importo_eur, visite, contatti, costo_per_visita, costo_per_contatto
FROM kpi.costo_per_contatto
WHERE edizione = '2025' AND codice_stand = 'TUTTI'

-- 19. Ricavo per m²: padiglioni e TUTTI
SELECT edizione, codice_padiglione, mq_venduti, ricavo_eur, ricavo_per_mq
FROM kpi.ricavo_per_mq
WHERE edizione IN ('2024', '2025')
ORDER BY 1, 2
```

Risultati del 27/11: (17) `nessun dato` 26 stand, 154.394,65 €, visite e contatti vuoti; `ok` 84 stand, 667.335,95 €, 35.301 visite, 1.684 contatti. (18) 667.335,95 €, 35.301 visite, 1.684 contatti, 18,90 €, 396,28 €: V020 è applicata su Azure. (19) i valori della tabella qui sopra.

## Come l'ho provato

1. **Viste su Azure:** query 17–19 con `ruolo_analisi`, prima di scrivere le misure.
2. **Righe nel modello:** vista tabella di Power BI, 10 righe in `Ricavo per mq` e 111 in `Costo per contatto`, dopo «Aggiorna».
3. **Pagina «Controllo»:** le tre differenze sono 0,00 €.
4. **Difetto rimesso:** in `Costo per contatto DAX` ho tolto il filtro `dati` = `ok` dal primo `CALCULATE`, quello dell'importo. La misura è diventata **487,96 €** (821.730,60 ÷ 1.684, cioè l'importo di tutti i 110 stand diviso per i contatti dei soli 84 con dati) e la differenza **91,68 €**. Rimessa la formula, la differenza è tornata a 0,00 €.
5. **Perché il difetto è sul costo per contatto.** Sul ricavo per m² togliere il filtro `<> "TUTTI"` non fa vedere niente: la riga `TUTTI` raddoppia sia il ricavo sia i m² e il rapporto resta uguale. Questo controllo dimostra che la riga `TUTTI` della vista è la somma dei suoi padiglioni, non che la vista legga bene il pulito.

**Prova a mano:** aprire il file, «Aggiorna», pagina «Controllo»: le tre differenze sono zero. Togliere `'Costo per contatto'[dati] = "ok"` dal primo `CALCULATE` di `Costo per contatto DAX`: la differenza diventa 91,68 €. Rimettere la formula.

## Visitatori unici

`kpi.visitatori_unici` ha una riga per edizione (M2 - T11): biglietti venduti, persone con biglietto, biglietti entrati, visitatori unici. Una misura DAX che rilegge quella riga ricalcolerebbe il totale con sé stesso, e la task dice di non farlo. Da Power BI non si arriva ai biglietti: `ruolo_analisi` non legge `pulito.biglietto`. Neanche `kpi.presenze_giornaliere` aiuta, perché le presenze contano i passaggi ai varchi (54.619) e non le persone (49.441).

Per un controllo vero serve una vista di dettaglio, per esempio una riga per biglietto con almeno un ingresso accettato e le sue `persone` (senza codici né dati personali)<!-- solo team -->: da chiedere ad Alessio, con una migrazione nuova e il sì di Firas<!-- fine solo team -->. Senza quella vista il punto resta aperto.

<!-- solo team -->
## Correzioni del 26/11

1. **Costo per contatto dopo V020.** «Aggiorna» dopo V020 su Azure: la pagina «Costo per contatto» mostra **396,28 €** e **1.684** contatti (prima 400,56 € e 1.666); costo per visita 18,90 € e 26 stand «nessun dato» non cambiano.
2. **Etichetta e testo.** La misura `Persone diverse` è rinominata **`Contatti fiera`** (la formula non cambia: legge `contatti` della riga `TUTTI`, che dopo V020 sono i contatti e non le persone diverse). L'etichetta della scheda è «Contatti lasciati agli stand». Nella casella di testo la frase sulle 1.666 persone diverse è sostituita da: «Il totale della fiera divide l'importo degli 84 stand con dati per i contatti (1.684): un contatto è un indirizzo lasciato a un espositore, quindi la stessa persona conta una volta per ogni espositore a cui lascia il contatto.»
3. **«Prova valori» nascosta** (Nascondi pagina): nel report pubblicato non si vede più.
4. **«Stima» accanto alle presenze stimate** (domanda 12): pagina «Picco di presenza», scheda «Picco di presenze stimate, tutta la fiera», scheda «Stima delle presenze», grafico «Presenze stimate nel giorno, per padiglione», testo «Presenze stimate.». Nella matrice del picco per giorno e padiglione la colonna «Picco» è rinominata «Picco stimato».
5. **Formattazione della sezione «M6 - T4»** in `docs/lavoro-svolto/M6/report-power-bi.md`: rimessi titoli, tabelle, blocchi di codice e nomi in codice; il testo non cambia (solo «contratti firmato» → «firmati»). Nella riga 7 del documento il rimando alle sezioni ora cita anche M6 - T4.

La sezione «M6 - T3» di `report-power-bi.md` riporta ancora i valori del 24/11 (400,56 €, 1.666 persone diverse, misura `Persone diverse`): ho aggiunto in fondo a quella sezione «Aggiornamento del 27/11/2026: contatti dopo V020», senza riscrivere la prova del 23-24/11.

<!-- fine solo team -->
## Cosa resta aperto

1. **Visitatori unici** non ricalcolati: serve una vista di dettaglio (sopra).<!-- solo team --> Il primo punto del «Fatto quando» è fatto per due indicatori su tre.<!-- fine solo team -->
2. **Il controllo del ricavo per m²** verifica che `TUTTI` sia la somma dei padiglioni, non il calcolo dei padiglioni dal pulito: per quello servirebbero le righe dei contratti, che `ruolo_analisi` non legge.
3. **Costo per visita** non ricalcolato<!-- solo team -->: la task chiede tre indicatori<!-- fine solo team -->. Si fa con lo stesso schema (`visite` al posto di `contatti`, atteso 18,90 €).
<!-- solo team -->
4. **Password di `ruolo_analisi`** da cambiare (M6 - T1, punto aperto 5).
<!-- fine solo team -->
