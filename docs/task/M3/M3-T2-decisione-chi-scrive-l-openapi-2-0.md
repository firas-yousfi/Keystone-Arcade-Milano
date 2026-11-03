# M3 - T2 · Decisione: chi scrive l'OpenAPI 2.0

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin prepara; decide il team |
| **Squadra** | BAD |
| **Ore** | 1 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m3-t2-decisione-chi-scrive-l-openapi-2-0` |
| **Dipende da** | M0 - T1, M1 - T5 |
| **Sblocca** | M3 - T4 |

## Obiettivo

Preparare per il team la scelta su come ottenere la specifica OpenAPI 2.0 per il connector: scritta a mano per le dodici operazioni oppure convertita da quella che genera springdoc. Andrea Comin porta le opzioni, il team decide.

## Contesto

- **Novità del 2/11 per Andrea Comin.** Il connector ha 12 operazioni e non 9: Firas le ha confermate dopo M1 - T5 (`docs/decisioni/2026-11-02-connector-a-12-operazioni.md`). Le tre in più sono `elencoEspositori`, `elencoContratti` e `registraEsitoApprovazione`, descritte in `docs/lavoro-svolto/M1/operazioni-api.md`. Scrivi le opzioni per 12 operazioni.
- Il custom connector accetta solo OpenAPI 2.0 e il file deve pesare meno di 1 MB (documentazione Microsoft, «define OpenAPI definition»; analisi §5.3). springdoc genera OpenAPI 3.1 per impostazione predefinita (si può scegliere 3.0, non 2.0).
- Proposta di partenza: scrivere a mano la specifica solo per le dodici operazioni usate dalla Power Platform (9 commerciali, 2 delle anomalie, `GET /api/presenze`): è piccola e resta sotto 1 MB.
- La stima «mezza giornata importando il file» del documento delle decisioni non vale più (analisi §5.3): con OpenAPI 2.0 serve convertire o scrivere a mano. Questa task decide chi fa cosa (analisi I4).
- Conseguenza sul lavoro: se si scrive a mano, la specifica è una fonte di verità a parte da tenere allineata all'API; se si converte, serve uno strumento (e probabilmente una installazione dentro il progetto).

**Domande collegate** (testo intero, dall'analisi §11):

- **D6** (nell'elenco al docente del mockup: n. 6): «La conversione da OpenAPI 3 a 2.0 per il custom connector: strumento o scrittura a mano?»

## Input

| Cosa | Dove |
|---|---|
| Limiti del connector | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.3; pagina Microsoft «Create a custom connector from an OpenAPI definition» |
| Operazioni nel connector | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Cosa genera springdoc | documentazione di springdoc-openapi, versioni di OpenAPI supportate |

## Cosa produrre

- `docs/decisioni/<data>-openapi-2-0-chi-la-scrive.md`: opzioni con pro e contro (a mano, convertita con strumento), stima in ore, raccomandazione, riga «Scelta: …» per il team.
- `docs/lavoro-svolto/M3/decisione-chi-scrive-l-openapi-2-0.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t2-decisione-chi-scrive-l-openapi-2-0` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale di Microsoft e di springdoc le versioni di OpenAPI accettate e quelle prodotte. Scrivi link e data.
3. Cerca almeno uno strumento di conversione da OpenAPI 3.x a 2.0 e scrivi cosa serve per usarlo (installazione, licenza). Non installarlo.
4. Scrivi le opzioni: (A) a mano per le dodici operazioni; (B) convertita da springdoc con uno strumento. Per ognuna ore stimate, rischio di disallineamento, cosa serve.
5. Scrivi la raccomandazione (la proposta di partenza è A).
6. Scrivi `docs/lavoro-svolto/M3/decisione-chi-scrive-l-openapi-2-0.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Il team compila «Scelta: ______» con la data. Commit, push e pull request.

## Fatto quando

- Due opzioni con ore stimate, rischio di disallineamento e fonti con data.
- La raccomandazione e la riga «Scelta:» compilata dal team.
- È scritto chi fa la specifica (M3 - T4) e come si tiene allineata all'API.
- Il file `docs/lavoro-svolto/M3/decisione-chi-scrive-l-openapi-2-0.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*openapi-2-0-chi-la-scrive.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non installare strumenti di conversione sul computer.
- Non scrivere la specifica in questa task: è M3 - T4.
- Non scegliere al posto del team.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t2-decisione-chi-scrive-l-openapi-2-0`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È scelto come si ottiene la specifica OpenAPI 2.0 per il connector`
- **Pull request:** titolo `M3 - T2 Decisione: chi scrive l'OpenAPI 2.0`. Nel testo scrivi le due opzioni, le fonti consultate (con data) e la raccomandazione.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T2** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
