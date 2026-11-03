# M8 - T4 · Riconciliazione dei numeri

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | lunedì 30/11 |
| **Ramo** | `m8-t4-riconciliazione-dei-numeri` |
| **Dipende da** | M2 - T11, M2 - T13, M6 - T4, M7 - T6, M7 - T10 |
| **Sblocca** | M8 - T9 |

## Obiettivo

Provare che gli stessi indicatori hanno lo stesso valore nella vista SQL, in Power BI, nel cruscotto e nel portale, e scrivere la tabella del confronto.

## Contesto

- Requisito minimo trasversale: i numeri devono tornare tra le diverse viste (commessa p. 2). Ogni KPI ha una sola definizione, scritta in una vista SQL; Power BI, cruscotto e portale leggono la stessa vista (decisioni §3).
- Riconciliazione del 2025: persone con biglietto 51.259 → entrate almeno una volta 49.441 (96,4%) → presenze giornaliere 55.498. Per il 2024: 42.979 → 41.434 → 46.425.
- Valori di controllo (M1 - T2, M2 - T11 e T13): saturazione 66,1% e 70,8%; ricavo per m² senza sponsorizzazioni 194 € e 209 €; picco a 4 ore circa 20.000 sabato 20/12 verso le 13:30; stand `P1-A12` 1.005 visite nel 2025.
- Un numero che non torna non si «sistema» nel report: si trova la causa (vista, regola, dato) e la si corregge nel posto giusto.

## Input

| Cosa | Dove |
|---|---|
| Viste | `docs/lavoro-svolto/M2/viste-kpi.md` e `db/prove/` (M2 - T11, T13) |
| Report | `power-bi/arcade-direzione.pbix` e `docs/lavoro-svolto/M6/report-power-bi.md` (M6 - T4) |
| Cruscotto e portale | `docs/lavoro-svolto/M7/cruscotto-staff.md` e `docs/lavoro-svolto/M7/portale-espositori.md` (M7 - T6, T10) |
| Criteri | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6) |

## Cosa produrre

- `docs/lavoro-svolto/M8/riconciliazione-numeri.md`: tabella `KPI | edizione | vista SQL | Power BI | cruscotto | portale | differenza`, e il metodo per ripeterla.
- `db/prove/riconciliazione.sql`: la query che estrae dalle viste i valori da confrontare.

## Passi

1. Crea il ramo `m8-t4-riconciliazione-dei-numeri` da `origin/main` e spingilo.
2. Scrivi la query `db/prove/riconciliazione.sql` che estrae dalle viste i valori della tabella.
3. Per ogni KPI leggi il valore in Power BI, nel cruscotto (dove c'è) e nel portale (dove c'è) e scrivilo nella tabella.
4. Per le presenze: sul giorno 20/12/2025, già caricato, il valore del cruscotto alle 13:30 deve essere quello della vista alla stessa ora (il simulatore si prova in M8 - T7).
5. Per il portale: `P1-A12` deve mostrare 1.005 visite, come la vista.
6. Per ogni differenza diversa da zero cerca la causa e scrivila; non correggere il report per far tornare il numero.
7. Scrivi `docs/lavoro-svolto/M8/riconciliazione-numeri.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Scrivi il metodo in modo che un'altra persona possa ripetere la tabella. Commit, push e pull request.

## Fatto quando

- Visitatori unici 41.434 e 49.441, presenze giornaliere 46.425 e 55.498, riconciliazione 51.259 → 49.441 → 55.498: uguali in vista, Power BI e dove compaiono altrove.
- Saturazione 66,1% e 70,8%; ricavo per m² 194 € e 209 €: uguali in vista e Power BI.
- Presenze del cruscotto alle 13:30 del 20/12/2025 uguali a quelle della vista alla stessa ora.
- `P1-A12`: 1.005 visite nel portale e nella vista.
- Ogni differenza diversa da zero ha una causa scritta.
- Il file `docs/lavoro-svolto/M8/riconciliazione-numeri.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comando esatto nel LEGGIMI.md di db/
psql -f db/prove/riconciliazione.sql   # estrae i valori dalle viste da confrontare con report, cruscotto e portale
```

## Cosa NON fare

- Non correggere un numero nel report o nella pagina per farlo tornare: cerca la causa.
- Non cambiare le definizioni dei KPI.
- Non usare dati personali.

## Dati

Pulito. Confronti numeri che nascono dal pulito. Se un valore non torna, controlla prima la quarantena e le regole (analisi §9.4)

## Consegna

- **Ramo:** `m8-t4-riconciliazione-dei-numeri`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Gli stessi indicatori hanno lo stesso valore nella vista SQL, in Power BI, nel cruscotto e nel portale`
- **Pull request:** titolo `M8 - T4 Riconciliazione dei numeri`. Nel testo scrivi la tabella del confronto, le differenze trovate e le loro cause.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T4** …` e aggiungi in fondo alla riga `· fatto il 30/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
