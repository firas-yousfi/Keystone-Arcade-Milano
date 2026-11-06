# M2 - T5 · Decisione: presenze, permanenza, capienze

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina prepara; decide il team |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m2-t5-decisione-presenze-permanenza-capienze` |
| **Dipende da** | M1 - T2, M1 - T10 |
| **Sblocca** | M2 - T13, M5 - T4, M7 - T4 |

## Obiettivo

Preparare per il team la scelta su come si calcolano le persone presenti nei padiglioni, con quale permanenza media e con quali capienze, secondo la risposta del cliente. Alessio porta le opzioni, il team decide.

## Contesto

- I varchi registrano solo ingressi (analisi §9.3): le persone dentro sono una stima con una permanenza media, oppure servono le uscite. La proposta è 4 ore, regolabile da 2 a 5 (ASSUNZIONE). Ogni presenza è attribuita al padiglione del varco d'ingresso (ASSUNZIONE).
- Picco del 2025 secondo l'analisi §7: 15.517 persone a 2 ore, 19.145 a 3, 20.038 a 4, 20.441 a 5, sempre sabato 20/12 (un ricalcolo del 4/11, istante per istante, dà 15.532–15.534, 19.146, 20.039 e 20.442: stessa giornata e stessa mezz'ora, differenze sotto lo 0,2%; i 19.954 del ricalcolo del 30/10 non si riproducono).
- Le capienze del mockup (P1 14.000, P2 4.200, P3 2.300) sono valori provvisori nostri, non del cliente. Servono per l'allerta di soglia (M5 - T4) e per il cruscotto (M7 - T6).
- Se il cliente ha le uscite, la presenza è ingressi meno uscite e la permanenza non serve.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente ha risposto: le uscite non esistono; la stima con permanenza media regolabile va bene e va presentata come stima, perché il varco dice da quale padiglione è entrata una persona e non dove si trova; le capienze le comunicherà lui e fino ad allora valgono valori provvisori, che si cambiano senza toccare il sistema (P1 14.000, P2 4.200, P3 2.300, marcati «provvisori»); l'avviso al 90% va bene e compare sullo schermo dello staff (M7 - T6). **La regola delle presenze è cambiata:** ogni lettura valida (senza doppie letture) è una persona, al massimo `Persone` al giorno, non più «la prima lettura vale 4». **Sensibilità ricalcolata** per il 20/12/2025 (finestra (t − permanenza, t], passo di mezz'ora; con la regola vecchia lo stesso metodo riproduce 15.517, 19.145, 20.038 e 20.441): 2 ore 14.245 (12:00), 3 ore 18.124 (12:30), 4 ore 19.243 (13:30; P1 13.406, P2 3.893, P3 1.944), 5 ore 19.760 (14:30). Con la capienza provvisoria di 14.000 (quella del mockup, allineata al mockup il 6/11) il picco di P1 è il 95,8%: l'avviso al 90% scatta in prova.

**Domande collegate** (testo intero, dall'analisi §11):

- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»
- **C3** (nell'elenco al cliente del mockup: n. 3): «Edizione 2026. Confermate il 18–20 dicembre? Orari di apertura e chiusura?»

## Input

| Cosa | Dove |
|---|---|
| Risposta del cliente su uscite e capienze | `docs/decisioni/*esito-sal1.md` (M1 - T10) |
| Definizioni dei KPI scelte | `docs/decisioni/*definizioni-dei-kpi.md` (M1 - T7); `docs/lavoro-svolto/M1/schede-kpi.md` |
| Come si presentano le presenze | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §7; `SAL 1/keystone-arcade-milano.html` sezione «Una giornata in fiera» |
| Dati per la sensibilità | `dati/originali/tornelli_2025.csv` (`timestamp_utc,ticket_code,gate_id,result`) e `biglietteria_2025.csv` (`ID biglietto`, `Persone`) |

## Cosa produrre

- `docs/decisioni/<data>-presenze-permanenza-capienze.md`: opzioni (stima con permanenza, uscite se esistono, mista) con pro e contro; parametri (permanenza di default e intervallo; capienze per padiglione con la fonte); come si presenta il numero; conseguenze su vista (M2 - T13), API (M7 - T4), cruscotto (M7 - T6) e allerta (M5 - T4); riga «Scelta: …» per il team.
- `docs/lavoro-svolto/M2/decisione-presenze-permanenza-capienze.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m2-t5-decisione-presenze-permanenza-capienze` da `origin/main` e spingilo.
2. Leggi le risposte C2 e C3 in `docs/decisioni/*esito-sal1.md`. Se non ci sono, scrivi «in attesa» e prepara le opzioni per entrambi i casi.
3. Capienze: se il cliente le ha date, scrivi la fonte; se no, scrivi «capienze provvisorie» con il marcatore ASSUNZIONE e i valori d'esempio del mockup.
4. Scrivi una tabella di sensibilità: picco per permanenza di 2, 3, 4 e 5 ore. Usa i valori ricalcolati del 5/11 (Contesto, «Novità del 5/11») e spiega la convenzione di calcolo che segui.
5. Scrivi le opzioni con pro e contro e una raccomandazione.
6. Porta il documento al team con la riga «Scelta: ______» vuota; il team la compila con la data.
7. Scrivi `docs/lavoro-svolto/M2/decisione-presenze-permanenza-capienze.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Commit, push e pull request.

## Fatto quando

- Il documento ha opzioni, tabella di sensibilità, parametri (permanenza e capienze con fonte o ASSUNZIONE) e conseguenze.
- La riga «Scelta:» è compilata dal team con la data.
- Se C2 non ha risposta, il documento dice cosa si fa nel frattempo e chi la deve dare.
- Il file `docs/lavoro-svolto/M2/decisione-presenze-permanenza-capienze.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*presenze-permanenza-capienze.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non scegliere al posto del team.
- Non inventare capienze: se non sono del cliente, sono provvisorie e marcate.
- Non scrivere codice.

## Dati

Grezzo. I valori della tabella sono calcoli in sola lettura sui tornelli 2025, con l'ora UTC convertita in ora italiana (un'ora in più a dicembre)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Tornelli | Solo ingressi: nessuna uscita | La presenza è una stima: la permanenza è un parametro, non un dato |
| Tornelli | Più letture dello stesso biglietto nello stesso giorno (i Family 3–5) | Conta ogni lettura valida (senza doppie letture) come una persona, al massimo `Persone` al giorno: il Family vale fino a 4 persone (risposta del cliente, 5/11) |

## Consegna

- **Ramo:** `m2-t5-decisione-presenze-permanenza-capienze`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Per le persone presenti nei padiglioni sono scelti permanenza media e capienze, con il motivo`
- **Pull request:** titolo `M2 - T5 Decisione: presenze, permanenza, capienze`. Nel testo scrivi le opzioni, la raccomandazione e cosa dipende ancora dal cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T5** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
