# M2 - T13 · Viste KPI, seconda parte

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 8 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m2-t13-viste-kpi-seconda-parte` |
| **Dipende da** | M1 - T7, M2 - T5, M2 - T11, M2 - T12 |
| **Sblocca** | M6 - T3, M6 - T5, M7 - T4, M8 - T4 |

## Obiettivo

Scrivere le viste del picco e delle presenze stimate (con la permanenza regolabile) e del costo per contatto, con prove sui valori attesi.

## Contesto

- I varchi registrano solo ingressi: le persone dentro sono una stima con una permanenza media (ASSUNZIONE: 4 ore, regolabile da 2 a 5), attribuita al padiglione del varco d'ingresso. Parametri e capienze: decisione di M2 - T5.
- Costo per contatto: contatto = visita allo stand (scansione), costo = importo del contratto dello stand. Gli stand senza dati sono «nessun dato», mai zero. Il valore da mostrare (con o senza la riga da 912 scansioni) lo ha scelto Firas in M1 - T7.
- Il picco di persone entrate in un'ora nel 2025 è di 8.647, sabato 20/12 alle 10 (prima lettura accettata per biglietto e giorno, Family = 4, come le presenze). Le 7.693 dell'analisi §7 sono le letture accettate ai varchi, comprese doppie letture e componenti dei Family: con le regole di M2 - T7 non sono ingressi (decisione del 2/11). Il picco di presenze stimate a 4 ore è circa 20.000, sabato 20/12 verso le 13:30 (analisi: 20.038, con P1 13.936, P2 4.063, P3 2.039; un ricalcolo del 30/10 dà 19.954: la differenza sotto l'1% dipende dalla convenzione sulla finestra).

**Domande collegate** (testo intero, dall'analisi §11):

- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»
- **C4** (nell'elenco al cliente del mockup: n. 4): «Costo per contatto. Va bene: costo = importo del contratto dello stand, contatto = visita (scansione del QR)?»

## Input

| Cosa | Dove |
|---|---|
| Definizioni e scelte | `docs/lavoro-svolto/M1/schede-kpi.md`, `docs/decisioni/*definizioni-dei-kpi.md` (M1 - T7), `docs/decisioni/*presenze-permanenza-capienze.md` (M2 - T5) |
| Dati puliti | `pulito.ingresso`, `pulito.biglietto`, `pulito.visita_stand`, `commerciale.contratto` |
| Prima parte | `docs/lavoro-svolto/M2/viste-kpi.md` e `db/prove/kpi_parte1.sql` (M2 - T11) |
| Valori attesi | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §7 |

## Cosa produrre

- Migrazione con `kpi.parametro` (la permanenza in minuti, di default 240), `kpi.presenze_stimate` (per edizione, giorno, istante di 5 minuti e padiglione), `kpi.picco_presenza` e `kpi.costo_per_contatto` (per stand, con «nessun dato» dove manca).
- `db/prove/kpi_parte2.sql`: prove sui valori attesi.
- `docs/lavoro-svolto/M2/viste-kpi.md` aggiornato con le nuove viste e la convenzione di calcolo del picco (estremi della finestra inclusi o no).

## Passi

1. Crea il ramo `m2-t13-viste-kpi-seconda-parte` da `origin/main` e spingilo.
2. Scrivi `kpi.parametro` e la vista delle presenze stimate: una persona è presente da quando entra (prima lettura accettata per biglietto e giorno, Family = 4) per la durata della permanenza. Il parametro si cambia senza modificare la vista. La vista ha la colonna `origine` e conta separatamente i dati `reale` e `simulatore`.
3. Scrivi `kpi.picco_presenza`: il massimo per giorno e padiglione con l'ora in cui accade, e il massimo di persone entrate in un'ora (prima lettura accettata per biglietto e giorno, Family = 4).
4. Scrivi `kpi.costo_per_contatto` per gli stand del 2025: importo del contratto diviso visite; per gli stand venduti senza dati il valore è vuoto e una colonna dice «nessun dato».
5. Prova che cambiando la permanenza a 2, 3, 4, 5 ore il picco cambia come nella tabella dell'analisi (entro l'1%) e che il massimo di persone entrate in un'ora è 8.647.
6. Rimetti il difetto: sostituisci temporaneamente il valore degli stand senza dati con zero e controlla che la prova se ne accorga.
7. Aggiorna `docs/lavoro-svolto/M2/viste-kpi.md`. Commit, push e pull request.

## Fatto quando

- Picco a 4 ore: circa 20.000, sabato 20/12 verso le 13:30; per padiglione P1 circa 13.900, P2 circa 4.000, P3 circa 2.000. A 2, 3 e 5 ore: circa 15.500, 19.100–19.150 e 20.400–20.450.
- Picco di persone entrate in un'ora: 8.647, sabato 20/12 alle 10.
- Costo per contatto 2025: il valore deciso in M1 - T7 (18,43 € con tutte le 36.213 scansioni o 18,90 € senza la riga da 912) e 26 stand «nessun dato», nessuno a zero.
- Cambiando la permanenza il picco cambia senza toccare le viste.
- `db/prove/kpi_parte2.sql` non restituisce righe; con il difetto rimesso ne restituisce.
- Il file `docs/lavoro-svolto/M2/viste-kpi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comando esatto nel LEGGIMI.md di db/
psql -f db/prove/kpi_parte2.sql   # nessuna riga = tutti i valori attesi tornano
```

## Cosa NON fare

- Non fissare la permanenza nel codice: è un parametro.
- Non scrivere zero per gli stand senza dati.
- Non contare i contatti con email del 2025.
- Non cambiare le definizioni senza M1 - T7.

## Dati

Pulito. Le viste leggono il pulito. Anomalie da rispettare: riga da 912 in quarantena, stand senza dati, doppie letture e rientri già trattati dagli adattatori

## Consegna

- **Ramo:** `m2-t13-viste-kpi-seconda-parte`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Picco di presenza e costo per contatto escono da viste SQL, con la permanenza regolabile e gli stand senza dati segnalati`
- **Pull request:** titolo `M2 - T13 Viste KPI, seconda parte`. Nel testo scrivi i valori ottenuti, la convenzione sulla finestra e le differenze dai valori attesi.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T13** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
