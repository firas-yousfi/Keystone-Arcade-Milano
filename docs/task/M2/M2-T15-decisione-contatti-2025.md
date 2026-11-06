# M2 - T15 · Decisione: contatti 2025, caricarli o no

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti prepara; decide il team |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | martedì 10/11 |
| **Ramo** | `m2-t15-decisione-contatti-2025` |
| **Dipende da** | M1 - T3, M1 - T4 |
| **Sblocca** | M2 - T12, M2 - T16 |

## Obiettivo

Preparare per il team la scelta su cosa fare del file dei contatti 2025: lasciarlo come storico o caricarlo nel database, e in che forma. Vincenzo porta le opzioni, il team decide.

## Contesto

- `contatti_stand_2025.csv` ha 1.707 contatti raccolti agli stand nel 2025, con email, fascia d'età, provincia, consenso marketing e interesse. Il brief dice che i nomi sono inventati ma vanno trattati come dati personali (brief p. 9).
- Anomalie: 9 contatti senza consenso, 14 minori di 14-17 anni con email, 19 email ripetute (analisi §9.3). Con la definizione del cliente (5/11: un contatto è un lead con e-mail, non una visita) il file serve per il costo per contatto.
- Il modulo contatti con email, consenso e interesse è stato tolto dal progetto: allo stand si registrano solo visite anonime (analisi §4.1 n. 12).
- I minori vanno tutelati (commessa p. 2) e il consenso dei genitori sotto i 14 anni non è verificabile con una data di nascita autodichiarata (analisi §4.2, P6).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Firas ha deciso il 5/11 di **caricare** i contatti 2025: il cliente chiede il costo per contatto con i lead e di contare solo i contatti «davvero utilizzabili». La task prepara la forma. Utilizzabile (definizione nostra, da confermare): consenso `SI`, non minorenne (fascia 14–17 esclusa, 14 righe), una persona per e-mail. Sui dati: 1.707 righe, 9 senza consenso, 1.684 righe utilizzabili e 1.666 persone distinte; sui 84 stand con dati il costo per contatto utilizzabile è 400,56 € (390,94 € su tutti i 1.707). La task dice dove stanno i contatti (le e-mail non in chiaro nel pulito, se serve una tabella la migrazione va in M2 - T4) e **chi li carica**: nessuna task li carica oggi nel grezzo, e lo dice a Firas. Le regole `Q-CON-02`…`Q-CON-04` valgono. **Novità del 6/11:** Firas ha deciso che li carica M2 - T12 (Vincenzo), dopo la «Scelta» di questa task: qui basta dire dove stanno e in che forma.

## Input

| Cosa | Dove |
|---|---|
| Contatti | `dati/originali/contatti_stand_2025.csv`: `id_contatto`, `codice_stand`, `id_espositore`, `timestamp`, `email`, `fascia_eta`, `provincia`, `consenso_marketing`, `interesse` |
| Perché non servono più | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.1 (n. 12 e 13), §7 (costo per contatto), §9.3 |
| Regole sui minori | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) e `docs/lavoro-svolto/M1/regole-di-qualita.md` (M1 - T4) |

## Cosa produrre

- `docs/decisioni/<data>-contatti-2025.md`: opzioni con pro e contro, raccomandazione, riga «Scelta: …» per il team, conseguenze sulle altre task.
- `docs/lavoro-svolto/M2/decisione-contatti-2025.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m2-t15-decisione-contatti-2025` da `origin/main` e spingilo.
2. Scrivi le opzioni: (A) non caricarli, restano solo in `dati/originali/` come storico; (B) caricarli in una tabella a parte senza usarli per i KPI, senza email e senza i minori; (C) caricarli completi. Per ognuna: cosa serve, rischio per i dati personali, cosa si perde.
3. Conta in sola lettura le anomalie (9, 14, 19) e scrivi come le hai contate.
4. Scrivi una raccomandazione (sii netto: una delle tre).
5. Scrivi cosa cambia nelle altre task per ogni opzione (adattatore da fare o no, matrice, rapporto di qualità).
6. Porta il documento al team con «Scelta: ______» vuota. Il team la compila con la data.
7. Scrivi `docs/lavoro-svolto/M2/decisione-contatti-2025.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Commit, push e pull request.

## Fatto quando

- Il documento ha tre opzioni con pro e contro, il conteggio delle anomalie, una raccomandazione e le conseguenze.
- La riga «Scelta:» è compilata dal team con la data.
- Se la scelta è B o C, il caricamento è in M2 - T12 (decisione di Firas del 6/11): non c'è una task nuova.
- Il file `docs/lavoro-svolto/M2/decisione-contatti-2025.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*contatti-2025.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non caricare i contatti prima della decisione.
- Non copiare email o nomi nel documento.
- Non scegliere al posto del team.
- Non usare i contatti per il costo per contatto.

## Dati

Grezzo. Leggi `contatti_stand_2025.csv` in sola lettura, solo per contare. Anomalie del §9.3 da considerare

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Contatti 2025 | 9 senza consenso marketing | Mai usabili per il marketing |
| Contatti 2025 | 14 minori di 14-17 anni con email | Non devono entrare nel database con la email |
| Contatti 2025 | 19 email ripetute | Duplicati: un contatto per persona se si caricano |

## Consegna

- **Ramo:** `m2-t15-decisione-contatti-2025`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Per i contatti 2025 è scelto se caricarli o lasciarli come storico, con il motivo`
- **Pull request:** titolo `M2 - T15 Decisione: contatti 2025, caricarli o no`. Nel testo scrivi le tre opzioni, la raccomandazione e cosa cambia nelle altre task.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T15** …` e aggiungi in fondo alla riga `· fatto il 10/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
