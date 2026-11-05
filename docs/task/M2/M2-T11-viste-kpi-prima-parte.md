# M2 - T11 · Viste KPI, prima parte

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 8 |
| **Entro** | giovedì 12/11 |
| **Ramo** | `m2-t11-viste-kpi-prima-parte` |
| **Dipende da** | M1 - T2, M1 - T7, M2 - T6, M2 - T7, M2 - T9, M2 - T10 |
| **Sblocca** | M2 - T13, M6 - T1, M6 - T2, M6 - T5, M8 - T4 |

## Obiettivo

Scrivere le viste SQL di quattro KPI (visitatori unici, presenze giornaliere, saturazione, ricavo per m²), una vista per KPI, con prove che confrontano i valori attesi. Power BI, cruscotto e portale leggeranno queste viste e nient'altro.

## Contesto

- I numeri devono tornare tra le viste (commessa p. 2): ogni KPI ha una sola definizione, scritta come vista SQL (decisioni §3, principio 2). Power BI legge le viste, non le tabelle.
- Le definizioni sono quelle di `docs/lavoro-svolto/M1/schede-kpi.md` e della scelta di Firas in M1 - T7.
- Visitatori unici = persone entrate almeno una volta (un abbonamento conta una volta); presenze = passaggi validi (ogni lettura valida è una persona, tolte le doppie letture; il Family fino a 4 al giorno); saturazione = m² venduti su m² disponibili (stand con `attivo_dal` ≤ edizione); ricavo per m² = area e maggiorazioni di posizione dopo lo sconto, senza sponsorizzazioni né extra, diviso i m² venduti.
- Le viste leggono il pulito: biglietti e ingressi (M2 - T6, T7) e dati commerciali (M2 - T9).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Due cambi chiesti dal cliente. **Presenze** = passaggi validi ai varchi (ogni lettura valida è una persona, tolte le doppie letture): 45.670 (2024) e 54.619 (2025), non più «una per biglietto e giorno, Family = 4» (46.425 e 55.498); i **visitatori unici** restano 41.434 e 49.441, con la riconciliazione 51.259 → 49.441 → 54.619. **Ricavo per m²** = area e maggiorazioni di posizione, dopo lo sconto, senza sponsorizzazioni **né extra**, diviso i m² venduti: 159,15 € (2024) e 170,79 € (2025); per padiglione 2025 P1 182,09 €, P2 164,59 €, P3 117,99 € (2024: 170,16 €, 142,81 €, 105,96 €). Si tengono come confronto i ricavi con gli extra (194,47 € e 209,23 €) e con tutto l'imponibile (233,26 € e 248,03 €). La saturazione non cambia.

**Domande collegate** (testo intero, dall'analisi §11):

- **C1** (nell'elenco al cliente del mockup: n. 1): «Visitatori e presenze. Nel Brief le presenze 2025 sono 54.600. Noi contiamo: persone con biglietto 51.259; persone entrate almeno una volta 49.441; presenze giornaliere 55.498 (un abbonamento di tre giorni vale tre volte se entra tre volte). Quale usate?»
- **C5** (nell'elenco al cliente del mockup: n. 5): «Ricavo per m² e saturazione. Ricavo senza le sponsorizzazioni, saturazione in m² venduti: va bene?»

## Input

| Cosa | Dove |
|---|---|
| Definizioni | `docs/lavoro-svolto/M1/schede-kpi.md` (M1 - T2) e `docs/decisioni/*definizioni-dei-kpi.md` (M1 - T7) |
| Dati puliti | `pulito.biglietto`, `pulito.ingresso`, tabelle `commerciale.*` (M2 - T6, T7, T9) |
| Regole di qualità | `docs/lavoro-svolto/M2/regole-e-quarantena.md` (M2 - T10) |
| Valori attesi | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §7 |

## Cosa produrre

- `db/migrazioni/V008__viste_kpi_1.sql` (o il numero successivo): `kpi.visitatori_unici`, `kpi.presenze_giornaliere`, `kpi.saturazione`, `kpi.ricavo_per_mq`.
- `db/prove/kpi_parte1.sql`: una query per vista che restituisce righe solo se il valore atteso non torna.
- `docs/lavoro-svolto/M2/viste-kpi.md`: per ogni vista colonne, definizione, grana e valori attesi.

## Passi

1. Crea il ramo `m2-t11-viste-kpi-prima-parte` da `origin/main` e spingilo.
2. Scrivi le quattro viste nello schema `kpi`, ognuna con `COMMENT ON VIEW` che rimanda alla scheda del KPI. Grana: per edizione; presenze anche per giorno e padiglione; saturazione e ricavo anche per padiglione.
3. Scrivi `db/prove/kpi_parte1.sql`: per ogni valore atteso una query che restituisce una riga solo se il valore è sbagliato.
4. Rimetti il difetto: cambia temporaneamente una regola (per esempio conta anche le letture rifiutate) e controlla che la prova se ne accorga. Poi rimetti tutto.
5. Il ruolo di sola lettura lo ha creato M2 - T3 (`SELECT` solo sullo schema `kpi`): controlla che legga le viste appena scritte (se serve, aggiungi i permessi sulle viste) e provalo: deve poter leggere le viste e non le tabelle.
6. Scrivi `docs/lavoro-svolto/M2/viste-kpi.md`. Commit, push e pull request.

## Fatto quando

- Visitatori unici: 41.434 (2024) e 49.441 (2025).
- Presenze (passaggi validi): 45.670 e 54.619.
- Saturazione: 66,1% (3.028 su 4.580 m²; stand 88 su 115) nel 2024 e 70,8% (3.313 su 4.677 m²; stand 110 su 130) nel 2025.
- Ricavo per m² (area e maggiorazioni, dopo lo sconto): 159,15 € e 170,79 €; a confronto, senza sponsorizzazioni 194,47 € e 209,23 € e con tutto l'imponibile 233,26 € e 248,03 €.
- `db/prove/kpi_parte1.sql` non restituisce righe; con il difetto rimesso ne restituisce.
- Il ruolo di sola lettura legge `kpi.*` e non legge le tabelle.
- Il file `docs/lavoro-svolto/M2/viste-kpi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comando esatto nel LEGGIMI.md di db/
psql -f db/prove/kpi_parte1.sql   # nessuna riga = tutti i valori attesi tornano
```

## Cosa NON fare

- Non calcolare i KPI nelle app o in Power BI: la definizione è qui.
- Non leggere i file grezzi: le viste leggono il pulito.
- Non dare agli analisti accesso alle tabelle.
- Non cambiare le definizioni senza M1 - T7.

## Dati

Pulito. Le viste leggono il pulito. Se un valore non torna con quelli attesi, controlla prima la quarantena e le regole (analisi §9.4), poi la vista

## Consegna

- **Ramo:** `m2-t11-viste-kpi-prima-parte`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Visitatori, presenze, saturazione e ricavo per m² escono da viste SQL con i valori che tornano`
- **Pull request:** titolo `M2 - T11 Viste KPI, prima parte`. Nel testo scrivi le viste, i valori ottenuti e le differenze dai valori attesi.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T11** …` e aggiungi in fondo alla riga `· fatto il 12/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
