# M1 - T7 · Decisione: definizioni dei KPI da proporre

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Spinu Buche prepara; decide il team |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | giovedì 5/11 |
| **Ramo** | `m1-t7-decisione-definizioni-dei-kpi` |
| **Dipende da** | M1 - T2 |
| **Sblocca** | M1 - T8, M1 - T9, M2 - T11, M2 - T13, M6 - T2 |

## Obiettivo

Preparare per il team la scelta fra le cinque letture di «visitatori» e fissare permanenza media e formule dei sei KPI. Albert porta le opzioni e la raccomandazione, il team decide, la decisione si scrive.

## Contesto

- La commessa dice che le definizioni degli indicatori non sono fornite e vanno concordate con il cliente e motivate dai team (commessa p. 2).
- I 54.600 del Brief non si riproducono con nessuna regola semplice. L'analisi §7 calcola cinque conteggi, A–E, e propone due numeri: visitatori unici (B) e presenze giornaliere (C). La permanenza media è un'ASSUNZIONE: 4 ore, regolabile da 2 a 5.
- Il costo per contatto ha due valori: 18,43 € se si contano tutte le 36.213 scansioni del file, 18,90 € se si lascia fuori la riga da 912 scansioni delle 08:00 del 19/12/2025 su `P1-A02`, che l'analisi stessa manda in quarantena (§9.4). Con solo area e maggiorazioni sono 12,2 € e 12,5 €. L'analisi e il mockup mostrano 18,43 €.
- La decisione va presa prima del SAL 1 (venerdì 6/11) perché le definizioni si presentano al cliente.

**Domande collegate** (testo intero, dall'analisi §11):

- **C1** (nell'elenco al cliente del mockup: n. 1): «Visitatori e presenze. Nel Brief le presenze 2025 sono 54.600. Noi contiamo: persone con biglietto 51.259; persone entrate almeno una volta 49.441; presenze giornaliere 55.498 (un abbonamento di tre giorni vale tre volte se entra tre volte). Quale usate?»
- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»
- **C4** (nell'elenco al cliente del mockup: n. 4): «Costo per contatto. Va bene: costo = importo del contratto dello stand, contatto = visita (scansione del QR)?»
- **C5** (nell'elenco al cliente del mockup: n. 5): «Ricavo per m² e saturazione. Ricavo senza le sponsorizzazioni, saturazione in m² venduti: va bene?»

## Input

| Cosa | Dove |
|---|---|
| Schede dei KPI | `docs/lavoro-svolto/M1/schede-kpi.md` (M1 - T2) |
| Cinque conteggi e proposta | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §7 |
| Regole di trattamento | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §9.4 |
| Cosa dice il cliente | `docs/cliente/2026-07-15-commessa-its.pdf` p. 2; `docs/cliente/2026-10-16-brief-cliente.pdf` p. 3 |

## Cosa produrre

- `docs/decisioni/<data della decisione>-definizioni-dei-kpi.md`: contesto, opzioni con pro e contro, raccomandazione, «Scelta: …» (la scrive il team), conseguenze.
- Aggiornamento di `docs/lavoro-svolto/M1/schede-kpi.md` dopo la scelta, nella stessa pull request.

## Passi

1. Crea il ramo `m1-t7-decisione-definizioni-dei-kpi` da `origin/main` e spingilo.
2. Leggi le schede (M1 - T2) e l'analisi §7.
3. Scrivi la tabella delle cinque letture con i valori 2024 e 2025: A persone con biglietto 42.979 e 51.259; B persone con almeno un ingresso 41.434 e 49.441; C presenze giornaliere 46.425 e 55.498; D passaggi accettati ai varchi 46.594 e 55.736; E passaggi senza doppie letture circa 45.670 e 54.619. Per ognuna: si spiega a un cliente? dipende da un parametro arbitrario? quanto dista dal Brief?
4. Scrivi la raccomandazione: due numeri presentati insieme (B e C) con la riconciliazione 51.259 → 49.441 → 55.498. Avvisa che B nel 2025 è sotto i 50.000 mentre il Brief parla di più di cinquantamila visitatori.
5. Scrivi la permanenza media proposta (4 ore, regolabile) e come si presenta il picco.
6. Costo per contatto: scrivi le tre opzioni (18,43 € con la riga da 912; 18,90 € senza; 12,2 € o 12,5 € con solo area e maggiorazioni) con pro e contro, e il motivo per cui l'analisi propone la quarantena.
7. Per C4 e C5 scrivi la motivazione in tre righe ciascuna.
8. Porta il documento al team con la riga «Scelta: ______» vuota. Il team la compila e scrive la data.
9. Dopo la scelta aggiorna le schede in `docs/lavoro-svolto/M1/schede-kpi.md` e avvisa Firas di aggiornare il mockup (M1 - T9). Commit, push e pull request.

## Fatto quando

- Il documento ha la tabella A–E con i valori, la raccomandazione, le opzioni del costo per contatto e le motivazioni di C1, C4 e C5.
- La riga «Scelta:» è compilata dal team con la data.
- Le schede dei KPI riportano la scelta (stessi valori in schede e decisione).
- Il file `docs/lavoro-svolto/M1/schede-kpi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*definizioni-dei-kpi.md   # la riga deve avere il testo, non il vuoto
```

## Cosa NON fare

- Non scegliere al posto del team.
- Non cambiare le formule oltre la scelta.
- Non mostrare al cliente cinque numeri senza una raccomandazione.
- Non scrivere SQL o DAX.

## Dati

Grezzo. I valori sono calcoli nostri sui file originali, in sola lettura (vedi M1 - T2). La riga da 912 scansioni è l'anomalia che pesa sul costo per contatto

## Consegna

- **Ramo:** `m1-t7-decisione-definizioni-dei-kpi`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Per ogni KPI è scelta la definizione da proporre al cliente, con il motivo`
- **Pull request:** titolo `M1 - T7 Decisione: definizioni dei KPI da proporre`. Nel testo scrivi la raccomandazione, le opzioni scartate e cosa cambia nelle schede dei KPI.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T7** …` e aggiungi in fondo alla riga `· fatto il 5/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
