# M8 - T13 · Presentazione e istruzioni per il SAL

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 6 |
| **Entro** | giovedì 3/12 |
| **Ramo** | `m8-t13-presentazione-e-istruzioni-per-il-sal` |
| **Dipende da** | M8 - T6, M8 - T7, M8 - T8, M8 - T10 |
| **Sblocca** | M9 - T14 |

## Obiettivo

Preparare la presentazione del SAL di venerdì 4/12: al massimo 7 slide, lo speech e le istruzioni per avviare la demo. Tutta la presentazione, slide e demo, dura al massimo 12–15 minuti.

## Contesto

- **Nota del 3/12 (Firas).** Alla demo lo sconto lo approva **Andrea Comin**, non Firas, e i relatori sono Andrea Comin, Albert e Babacar (`istruzioni-pc-demo.md`, `speech-sal.md`). I tre file di `SAL 2/` vanno bene così e la task è spuntata «fatto il 3/12». I tempi delle prove con il cronometro non sono scritti nel repository (`copione-demo.md`, sezione 5): la prova generale della presentazione finale è M9 - T20.
- La commessa chiede una presentazione finale con demo dal vivo sulle tre fasi (prima, durante, dopo). Il cliente valuta un prodotto che dovrà usare: sistema end-to-end, numeri che tornano, anomalie gestite, isolamento degli espositori, minori tutelati, qualità del codice e collaborazione tra i team (commessa p. 4).
- Il copione di M8 - T10 dura 15 minuti di sola demo: qui va accorciato. Riparto di partenza: circa 4 minuti di slide e 8–10 di demo; se i 12–15 minuti comprendono le domande, la demo scende a circa 8. Il copione resta la base: numeri, passaggi e risposte previste si prendono da lì (corretti il 2/12, `docs/decisioni/2026-12-02-raccolta-m8.md`).
- **Rete.** Il simulatore e Power BI Desktop si collegano direttamente al database di Azure, che accetta i servizi Azure e tre indirizzi della scuola (verificati il 18/11: 10 collegamenti su 10, `docs/decisioni/2026-11-18-database-azure-e-v007.md`). Per il 4/12 non è verificato. Le istruzioni dicono, in quest'ordine: la rete della sede; se non risponde, l'hotspot del telefono; l'IP dell'hotspot va aperto prima nel firewall di Azure (lo fa chi ha accesso, **solo con il sì di Firas**: Azure non si tocca); se nemmeno così, il piano B.
- **Per la demo.** Approva uno di noi (utente dell'organizzazione scritto in Gestione come `direttore_commerciale` da Andrea Asselle). Il simulatore lo lancia e lo azzera Vincenzo, circa 50 minuti prima. Nel cruscotto la giornata si sceglie a mano (20/12/2025 e «Simulati»). La scansione si fa su `P1-Z91`, non su `P1-A12`. Dopo ogni prova Andrea Asselle toglie i dati creati e spegne allerta e solleciti (M8 - T6, punto 5).
- **Relatori (Firas, 2/12 sera):** Andrea Comin, Albert Buche Spinu e Babacar Sy, che fanno anche la demo. La parte «Prima» era di Andrea Asselle ed è passata a Babacar. Firas non parla: approva lo sconto e decide il piano B.
- Android con Chrome è provato da Firas; Safari su iPhone e Samsung Internet in M8 - T7.
- Il 4/12 il cliente è presente: quello che ci deve ancora dire va in una slide «Cosa ci serve da voi»: forma dei codici dei biglietti 2026 (`T` e cifre, da confermare), date ufficiali e listino 2027. Dopo l'11/12 il sistema lo valuta il cliente: nessuna domanda su ambiente e licenze.
- Il passaporto e gli sconti progressivi non sono realizzati: si citano solo come proposte per il futuro (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).

## Input

| Cosa | Dove |
|---|---|
| Copione, piano B e risposte previste | `docs/lavoro-svolto/M8/copione-demo.md` (M8 - T10) |
| Numeri provati | `prova-prima.md`, `prova-durante.md`, `prova-dopo.md` e `riconciliazione-numeri.md` in `docs/lavoro-svolto/M8/` |
| Cosa c'è e cosa no | `docs/decisioni/2026-11-26-congelamento-delle-funzioni.md` |
| Grafica | `SAL 1/keystone-arcade-milano.html` (il mockup del SAL 1) |
| Commessa | `docs/cliente/2026-07-15-commessa-its.pdf` |

## Cosa produrre

- `docs/lavoro-svolto/M8/presentazione-sal.md`: il testo delle slide (titolo, tre o quattro righe, numero chiave, uno per slide con il titolo `## Slide N`) e, in fondo, cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.
- Le slide, al massimo 7, come pagina HTML o PowerPoint; foto del team e logo restano fuori dal repository (`AGENTS.md`). Stile da fiera gaming con colori smorzati: sfondi sfumati, carte con bordo colorato, due colori ben diversi per BAD e BID.
- `docs/lavoro-svolto/M8/speech-sal.md`: lo speech, slide per slide e minuto per minuto per la demo, con chi parla e i tempi. Il Word `speech-sal.docx` è uno solo, con una sezione per persona: le sue slide, lo stacco «Passo la parola a…», poi la sua parte della demo.
- `docs/lavoro-svolto/M8/istruzioni-demo.md`: come avviare la demo, passo per passo, e `docs/lavoro-svolto/M8/istruzioni-pc-demo.md` (con il suo Word, `istruzioni-pc-demo.docx`): le istruzioni per chi porta il PC, con dentro il piano B senza rete di Vincenzo (`piano-b-senza-rete.md`, M8 - T11): un solo file per l'avvio in ordine, la presentazione, il piano B e i due file SQL.

Questi file sono interni: non vanno nel Word di M8 (elenco `NON_PER_IL_CLIENTE` in `scripts/raccolta/raccolta.mjs`).

## Passi

1. Crea il ramo `m8-t13-presentazione-e-istruzioni-per-il-sal` da `origin/main` e spingilo.
2. Fissa i tempi: slide, demo e domande, in totale al massimo 15 minuti.
3. Scrivi le slide (al massimo 7). Traccia: cos'è ARCADE Milano e le tre fasi; l'architettura e i dati (strada A, un solo database); i numeri che tornano fra vista, report, cruscotto e portale; qualità (anomalie, isolamento, minori, test automatici) e collaborazione fra BID e BAD; limiti noti e cosa succede dal 15/12; cosa ci serve da voi e proposte per il futuro; la demo.
4. Scrivi lo speech: le parole per ogni slide e, per la demo, minuto per minuto cosa si clicca, cosa si dice e il numero che si vede. Accorcia il copione di M8 - T10 senza cambiare i numeri.
5. Scrivi le istruzioni della demo: ordine di avvio (rete, simulatore, allerta, approvatore, account e schede del browser, cruscotto), cosa controllare prima, quando passare al piano B, e la pulizia dopo (dati creati, simulatore azzerato, flussi spenti). I comandi senza password né chiavi.
6. Fai le prove con il cronometro di M8 - T10 con slide e speech: la presentazione intera sta in 15 minuti. Una persona che non ha scritto le istruzioni le segue una volta senza chiedere; correggi dove si blocca.
7. Scrivi `docs/lavoro-svolto/M8/presentazione-sal.md`. Commit, push e pull request.

## Fatto quando

- Le slide sono al massimo 7.
- La presentazione intera, slide e demo, sta in 15 minuti in due prove (tempi scritti).
- Ogni numero delle slide e dello speech coincide con quello della prova relativa.
- Una persona che non ha scritto le istruzioni le ha seguite fino alla demo senza chiedere (nome e data nella pull request).
- Slide, speech e istruzioni non contengono dati personali, password, chiavi o indirizzi email.
- Il file `docs/lavoro-svolto/M8/presentazione-sal.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t13-presentazione-e-istruzioni-per-il-sal` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^## Slide' docs/lavoro-svolto/M8/presentazione-sal.md   # al massimo 7
grep -c '@' docs/lavoro-svolto/M8/presentazione-sal.md docs/lavoro-svolto/M8/speech-sal.md docs/lavoro-svolto/M8/istruzioni-demo.md docs/lavoro-svolto/M8/istruzioni-pc-demo.md   # 0 in ognuno, tranne istruzioni-pc-demo.md: 1 (il dominio finto «@esempio.test» nel file SQL del piano B, non un indirizzo vero)
```

## Cosa NON fare

- Non superare i 15 minuti.
- Non promettere funzioni non fatte (passaporto, sconti progressivi).
- Non toccare Azure, nemmeno il firewall, senza il sì di Firas; non lanciare `npm run demo -- --togli`.
- Non mostrare dati personali veri né schermate con indirizzi email.
- Non scrivere password o chiavi nelle istruzioni.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t13-presentazione-e-istruzioni-per-il-sal`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La presentazione del 4 dicembre ha slide, speech e istruzioni per avviare la demo`
- **Pull request:** titolo `M8 - T13 Presentazione e istruzioni per il SAL`. Nel testo scrivi i tempi delle prove e chi ha seguito le istruzioni.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T13** …` e aggiungi in fondo alla riga `· fatto il 3/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
