# M1 - T2 · Schede dei sei KPI

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m1-t2-schede-dei-kpi` |
| **Dipende da** | M0 - T1 e M0 - T2 (repository e dati originali già nel repository) |
| **Sblocca** | M1 - T7, M1 - T8, M2 - T5, M2 - T11, M6 - T2 |

## Obiettivo

Scrivere una scheda per ognuno dei sei indicatori della direzione: definizione, formula,
grana, assunzioni ed esempio sui dati 2025. Ogni numero deve potersi spiegare e
ricalcolare: le schede sono la base delle viste SQL (M2) e dei report Power BI (M6).

## Contesto

- **Perché serve.** La commessa dice che il cliente non ha fornito le definizioni degli
  indicatori: le deve proporre e motivare il team (commessa, p. 2). Il cliente le
  conferma al SAL 1 di venerdì 6/11.
- **Requisito del cliente.** I numeri devono tornare tra le diverse viste (commessa, p. 2 e
  p. 4). Per questo ogni KPI ha una sola definizione, scritta una volta sola come vista SQL
  e letta da Power BI, cruscotto e portale (`docs/decisioni/`, «Tre principi», punto 2;
  analisi §5.2).
- **Perché sei e non cinque.** La commessa elenca: visitatori e picco di presenza,
  saturazione e ricavo per m², costo per contatto. Noi dividiamo «visitatori» in due
  (visitatori unici e presenze giornaliere), perché i 54.600 del Brief si riproducono solo
  con una definizione precisa (analisi §7).
- **Che stato hanno.** Le definizioni dell'analisi §7 sono **proposte da far confermare**,
  non scelte definitive. Quale delle cinque letture di «visitatori» adottare lo decide
  Firas in M1 - T7: qui le descrivi tutte senza sceglierne una.

## Input

| Cosa | Dove |
|---|---|
| Definizioni proposte, valori calcolati, regole di trattamento | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`, §7 (tutto), §9.4, §9.5 |
| Domande al cliente C1, C2, C4, C5 | stesso file, §11.1 |
| Cosa chiede la direzione | `docs/cliente/2026-07-15-commessa-its.pdf`, p. 2; `docs/cliente/2026-10-16-brief-cliente.pdf`, p. 3 e p. 8 |
| Come si mostrano i sei KPI | `mockup/keystone-arcade-milano.html`, sezione «I numeri e i dati» |
| Biglietti | `dati/originali/biglietteria_2024.csv`, `biglietteria_2025.csv`. Colonne: `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`, `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`, `Fascia eta titolare`, `Provincia`, `Codice sconto` |
| Passaggi ai varchi | `dati/originali/tornelli_2024.csv` (`data;ora;varco;codice;esito`, esito `1`/`0`) e `tornelli_2025.csv` (`timestamp_utc,ticket_code,gate_id,result`, risultato `OK`/`KO`, ora in UTC) |
| Visite agli stand | `dati/originali/visite_stand_2025.csv` (`codice_stand,data,ora,scansioni`) |
| Stand, contratti, righe | `dati/originali/ARCADE_Commerciale.xlsx`, fogli `Planimetria` (`codice_stand`, `padiglione`, `mq`, `posizione`, `attivo_dal`), `Contratti` (`id_contratto`, `edizione`, `codice_stand`, `imponibile_listino_eur`, `sconto_pct`, `imponibile_eur`) e `Righe_contratto` (`id_contratto`, `codice_voce`, `quantita`, `prezzo_unitario_eur`, `importo_eur`) |

## Cosa produrre

Un solo file: `docs/lavoro-svolto/M1/schede-kpi.md`, in Markdown. Comincia con una riga che dice
«Definizioni proposte, da far confermare al cliente» e la data. Poi sei schede, nell'ordine
di questa tabella, ognuna con un titolo di terzo livello (`### 1. Visitatori unici`) e
**tutte e undici le voci** nello stesso ordine:

```
### 1. Visitatori unici
- **Domanda del cliente**: la domanda del Brief a cui risponde
- **Definizione**: una frase
- **Formula**: con i nomi esatti di file e colonne
- **Grana**: per edizione, per giorno, per ora e padiglione, per stand
- **Fonte**: file, fogli e colonne usati
- **Regole di trattamento**: quali regole del §9.4 dell'analisi applica
- **Assunzioni**: ognuna con il marcatore PROPOSTA AL CLIENTE, ASSUNZIONE o IN ATTESA
- **Valore di controllo**: 2024 e 2025, e come l'hai ricalcolato
- **Esempio**: un calcolo spiegato passo per passo sui dati 2025
- **Cosa chiediamo al cliente**: la domanda scritta per esteso
- **Stato**: Proposta al cliente, Assunzione o Confermato
```

**Valori di controllo** (ricalcolati il 30/10 sui file originali; sono nostri calcoli, non
KPI definitivi):

| # | KPI | Definizione proposta | 2024 | 2025 |
|---|---|---|---|---|
| 1 | Visitatori unici | Persone entrate almeno una volta: somma di `Persone` dei biglietti con almeno un ingresso accettato; un abbonamento conta una volta | 41.434 | 49.441 |
| 2 | Presenze giornaliere | Una presenza per biglietto e giorno con ingresso accettato; il Family vale 4 | 46.425 | 55.498 |
| 3 | Picco di presenza | Persone dentro nello stesso momento, stimate con una permanenza media (2–5 ore, 4 di default); la presenza va al padiglione del varco d'ingresso | non calcolato nell'analisi: calcolalo con la stessa regola | circa 20.000 a 4 ore, sabato 20/12 verso le 13:30 (analisi: 20.038; un ricalcolo del 30/10 dà 19.954). Picco di persone entrate in un'ora: 8.647 (prima lettura per biglietto e giorno, Family = 4), sabato 20/12 alle 10; le 7.693 dell'analisi §7 sono le letture accettate ai varchi, comprese doppie letture e componenti dei Family |
| 4 | Saturazione | m² venduti diviso m² disponibili (stand con `attivo_dal` ≤ edizione) | 66,1% (3.028 su 4.580 m²; stand 88 su 115) | 70,8% (3.313 su 4.677 m²; stand 110 su 130) |
| 5 | Ricavo per m² | Righe di contratto non `SP-*` per (1 − `sconto_pct`), diviso m² venduti: senza sponsorizzazioni | 194 € (con sponsor 233 €) | 209 € (con sponsor 248 €) |
| 6 | Costo per contatto | `imponibile_eur` del contratto dello stand diviso le visite allo stand; contatto = visita | non esiste: le visite sono solo del 2025 | 18,43 € con tutte le 36.213 scansioni del file, **18,90 € senza la riga di 912 scansioni** (in quarantena, §9.4). Con solo area e maggiorazioni: 12,2 € e 12,5 € |

## Passi

1. Leggi `AGENTS.md` e, nell'analisi, §7, §9.4 e §11.1 (le domande C1, C2, C4, C5).
2. Crea il ramo e spingilo subito:
   ```
   git switch -c m1-t2-schede-dei-kpi --no-track origin/main
   git push -u origin m1-t2-schede-dei-kpi
   ```
3. Crea `docs/lavoro-svolto/M1/schede-kpi.md` con la riga iniziale e le sei schede vuote (le undici voci
   in ordine).
4. Compila le schede nell'ordine della tabella. Nella **Formula** scrivi nomi esatti, per
   esempio: «somma di `Persone` di `biglietteria_2025.csv` per i biglietti con almeno una
   lettura `OK` in `tornelli_2025.csv`».
5. Ricalcola ogni valore di controllo dai file di `dati/originali/`, **in sola lettura**: con
   uno script usa e getta fuori dal repository oppure con un foglio di calcolo che lavora
   su una copia. Nella scheda scrivi in due o tre righe come l'hai fatto.
6. Se un valore non coincide con la tabella, non correggere la tabella: scrivi nella scheda
   il tuo valore, la differenza e la causa probabile (per il picco può essere una
   convenzione, come l'inclusione dell'estremo della finestra) e avvisa Firas.
7. Per il costo per contatto riporta **entrambi** i valori, con e senza la riga di 912
   scansioni, e non scegliere: la scelta spetta a M1 - T7.
8. Per ogni KPI scrivi le assunzioni con il loro marcatore e la domanda al cliente per
   esteso. Le domande sono queste:
   - **C1** (schede 1 e 2): «Nel Brief le presenze 2025 sono 54.600. Noi contiamo: persone con
     biglietto 51.259; persone entrate almeno una volta 49.441; presenze giornaliere 55.498
     (un abbonamento di tre giorni vale tre volte se entra tre volte). Quale usate?»
   - **C2** (scheda 3): «I varchi registrano solo gli ingressi. Esistono le uscite?
     Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)?
     Qual è la capienza di ogni padiglione e chi riceve l'avviso?»
   - **C5** (schede 4 e 5): «Ricavo per m² senza le sponsorizzazioni, saturazione in m²
     venduti: va bene?»
   - **C4** (scheda 6): «Costo per contatto: va bene costo = importo del contratto dello
     stand, contatto = visita (scansione del QR)?»

   Nel mockup queste domande sono i numeri 1, 2, 4 e 5 dell'elenco al cliente.
9. Lancia il comando di prova (qui sotto), poi commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M1/schede-kpi.md` esiste e contiene sei schede.
- Ogni scheda ha tutte le undici voci.
- I valori di controllo coincidono con la tabella, oppure ogni differenza è spiegata nella
  scheda.
- Per il costo per contatto ci sono entrambi i valori (18,43 € e 18,90 €) e nessuna scelta.
- Le visite del 2024 non sono inventate e gli stand senza visite sono «nessun dato», mai
  zero.
- Nessuna formula usa i 1.707 contatti con email del 2025.

**Comando di prova** (Git Bash, dalla cartella del repository). Ogni riga deve dire `6`:

```
for v in "Domanda del cliente" Definizione Formula Grana Fonte "Regole di trattamento" Assunzioni "Valore di controllo" Esempio "Cosa chiediamo al cliente" Stato; do echo "$v: $(grep -c "^- \*\*$v\*\*" docs/lavoro-svolto/M1/schede-kpi.md)"; done
grep -c '^### ' docs/lavoro-svolto/M1/schede-kpi.md
```

## Cosa NON fare

- Non scegliere tra le cinque letture di «visitatori» (A, B, C, D, E dell'analisi §7): è
  M1 - T7 e decide il team.
- Non cambiare le formule dell'analisi. Se ti sembra sbagliata, scrivilo nella scheda e
  avvisa Firas.
- Non scrivere SQL, DAX o codice: le viste sono M2 - T11 e M2 - T13, i report sono M6.
- Non modificare né salvare niente in `dati/originali/`.
- Non usare `contatti_stand_2025.csv`: con la definizione adottata un contatto è una visita.
- Non scrivere nomi, email o altri dati personali nelle schede.

## Dati

Lavori su dati **grezzi**, in sola lettura. Il sistema con pulito e quarantena nasce in M2:
qui applichi a mano le regole di trattamento dell'analisi §9.4. Anomalie da gestire nei
calcoli:

| Fonte | Anomalia | Come si tratta nei numeri |
|---|---|---|
| Biglietteria | Un biglietto Family vale 4 persone | Si somma la colonna `Persone`, non le righe |
| Biglietteria | Gli abbonamenti hanno `Giorno valido` = «3 giorni» (non è una data) | Si contano i giorni in cui il biglietto è davvero entrato, mai «ore × 3» |
| Tornelli | Letture rifiutate (230 nel 2024, 256 nel 2025) | Non sono ingressi |
| Tornelli | Più letture dello stesso biglietto nello stesso giorno, e doppie letture entro pochi secondi | Una presenza per biglietto e giorno: la prima lettura accettata |
| Tornelli | Codici assenti in biglietteria (35 per anno, tutti rifiutati) | Non entrano nei conteggi |
| Tornelli | Due formati; il 2025 è in UTC | Per l'ora locale del picco si aggiunge un'ora (dicembre) |
| Tornelli | Solo ingressi, nessuna uscita | Il picco è una stima con permanenza media (ASSUNZIONE) |
| Visite agli stand | 912 scansioni alle 08:00 del 19/12/2025 su `P1-A02`, prima dell'apertura | Quarantena: si riportano i due valori del costo per contatto |
| Visite agli stand | 26 stand venduti su 110 senza scansioni; 69 ore mancanti | «Nessun dato», mai zero |

## Consegna

- **Ramo:** `m1-t2-schede-dei-kpi`.
- **Messaggio di commit** (una riga): `Le schede dei sei KPI spiegano come si calcola ogni numero della direzione`
- **Pull request:** titolo `M1 - T2 Schede dei sei KPI`. Nel testo scrivi cosa contiene il file,
  quali valori non coincidevano con la tabella e perché, e quali assunzioni hai dovuto fare
  tu.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta
  `- [x] **M1 - T2** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
