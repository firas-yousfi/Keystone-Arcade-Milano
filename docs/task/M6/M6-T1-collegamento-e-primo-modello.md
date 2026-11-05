# M6 - T1 · Collegamento e primo modello

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | giovedì 12/11 |
| **Ramo** | `m6-t1-collegamento-e-primo-modello` |
| **Dipende da** | M2 - T11, M3 - T1 |
| **Sblocca** | M6 - T2 |

## Obiettivo

Collegare Power BI al database di sviluppo, leggendo solo le viste dello schema `kpi`, e costruire il primo modello con i valori dei KPI già giusti.

## Contesto

- Power BI legge solo le viste dello schema `kpi`, mai le tabelle. La definizione di ogni KPI è nella vista (una sola), non nel report (decisioni §3, principio 2).
- Il database di sviluppo condiviso è nel posto deciso in M3 - T1 e si raggiunge con il ruolo di sola lettura creato in M2 - T3 e T11 (`SELECT` solo sullo schema `kpi`). La password non va nel file né nel repository.
- I dati sono piccoli: la modalità di importazione basta (nessuna esigenza di interrogare il database a ogni clic).
- Il connettore PostgreSQL di Power BI può richiedere un driver sul computer: controlla la documentazione ufficiale del connettore e, se serve installare qualcosa, chiedi a Firas prima.
- Power BI Desktop è gratuito. Per pubblicare sul servizio con un PostgreSQL non raggiungibile da internet serve un gateway; per condividere con ospiti esterni serve Pro o PPU, oppure una licenza gratuita con contenuto in una capacità Fabric F64 o superiore (analisi §5.4; le cifre dei piani non sono verificate). La demo si può fare da Power BI Desktop.
- Il file `.pbix` è un file binario che non si unisce: lo modifica solo Albert e lo consegna a ogni pull request, una alla volta.

**Domande collegate** (testo intero, dall'analisi §11):

- **D9** (nell'elenco al docente del mockup: n. 9): «Licenza per chi guarda i report Power BI.»

## Input

| Cosa | Dove |
|---|---|
| Viste | `docs/lavoro-svolto/M2/viste-kpi.md` (M2 - T11 e T13): `kpi.visitatori_unici`, `kpi.presenze_giornaliere`, `kpi.saturazione`, `kpi.ricavo_per_mq` |
| Definizioni | `docs/lavoro-svolto/M1/schede-kpi.md` (M1 - T2) e la scelta di `docs/decisioni/*definizioni-dei-kpi.md` (M1 - T7) |
| Dove e come ci si collega | `docs/decisioni/*hosting-dell-api-e-del-database.md` (M3 - T1) e `db/LEGGIMI.md` (M2 - T3) |

## Cosa produrre

- `power-bi/arcade-direzione.pbix`: il file con il collegamento e il modello iniziale.
- `docs/lavoro-svolto/M6/collegamento-power-bi.md`: server, database, ruolo (senza password), cosa legge e cosa non legge, come si aggiorna.

## Passi

1. Crea il ramo `m6-t1-collegamento-e-primo-modello` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale cosa serve per collegare Power BI Desktop a PostgreSQL. Se serve installare qualcosa, chiedi a Firas.
3. Collega Power BI con il ruolo di sola lettura e importa **solo** le viste dello schema `kpi`.
4. Costruisci il modello: una tabella per vista, relazioni per edizione e padiglione, una tabella delle edizioni. Nomi in italiano.
5. Metti in una pagina di prova i valori attesi per controllarli (nella sezione «Fatto quando»).
6. Prova che con quel ruolo le tabelle non si leggono: se Power BI le vede, il ruolo è troppo largo e va corretto in M2.
7. Scrivi `docs/lavoro-svolto/M6/collegamento-power-bi.md`. Commit, push e pull request.

## Fatto quando

- Il modello contiene solo viste dello schema `kpi`.
- Visitatori unici: 41.434 (2024) e 49.441 (2025); presenze 45.670 e 54.619.
- Saturazione 66,1% e 70,8%; ricavo per m² (area e maggiorazioni dopo lo sconto) 159 € e 171 €.
- Con il ruolo di sola lettura le tabelle non si leggono.
- Nel file e nel repository non c'è nessuna password.
- Il file `docs/lavoro-svolto/M6/collegamento-power-bi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** apri il file, vai alla pagina di prova e confronta i valori con la tabella del «Fatto quando»; prova ad aggiungere una tabella del database: non deve essere accessibile.

## Cosa NON fare

- Non importare tabelle: solo viste.
- Non salvare password nel file `.pbix`.
- Non calcolare i KPI nel report: la definizione è nella vista.
- Non installare driver senza il sì di Firas.

## Dati

Pulito. Power BI legge le viste, che leggono il pulito. Se un valore non torna, il problema è nelle viste o nelle regole (M2), non nel report

## Consegna

- **Ramo:** `m6-t1-collegamento-e-primo-modello`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Power BI si collega al database leggendo solo le viste dei KPI, con i valori che tornano`
- **Pull request:** titolo `M6 - T1 Collegamento e primo modello`. Nel testo scrivi come ti sei collegato, cosa hai dovuto installare (se qualcosa) e i valori ottenuti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M6 - T1** …` e aggiungi in fondo alla riga `· fatto il 12/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
