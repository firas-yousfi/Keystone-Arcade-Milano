# M1 - T6 · Criteri di accettazione

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | giovedì 5/11 |
| **Ramo** | `m1-t6-criteri-di-accettazione` |
| **Dipende da** | M1 - T1, M1 - T5 |
| **Sblocca** | M1 - T8 |

## Obiettivo

Scrivere cosa vuol dire «funziona» per prima, durante e dopo e per ogni operazione dell'API, in frasi che si possono provare. Il brief completo con i criteri non esiste: li definiamo noi e li dichiariamo al SAL 1.

## Contesto

- La commessa dice cosa valuta il cliente (p. 4): che il sistema funzioni end-to-end, che i numeri tornino tra le viste, che le anomalie siano gestite, che gli espositori non vedano i concorrenti, che i dati dei minori siano tutelati, la qualità del codice e la collaborazione.
- La demo finale del 4/12 copre le tre fasi: prima (vendita di uno stand, dal preventivo al contratto), durante (affluenza e visite agli stand in tempo reale), dopo (riepilogo all'espositore, confronto fra edizioni, rinnovo).
- Le prove di M8 (T5, T6, T7, T8) e la demo useranno questi criteri: devono essere abbastanza precisi da dire sì o no.

**Domande collegate** (testo intero, dall'analisi §11):

- **D2** (nell'elenco al docente del mockup: n. 2): «Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1?»

## Input

| Cosa | Dove |
|---|---|
| Cosa valuta il cliente | `docs/cliente/2026-07-15-commessa-its.pdf` p. 2 e p. 4 |
| Requisiti e conformità | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §3 (R2, R5, R10), §6 |
| Operazioni dell'API | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Processo di vendita | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1) |
| Numeri di riconciliazione | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §7 (51.259 persone con biglietto → 49.441 entrate → 55.498 presenze giornaliere) |

## Cosa produrre

- `docs/lavoro-svolto/M1/criteri-di-accettazione.md`: (1) cinque criteri trasversali; (2) uno scenario di demo per ognuna delle tre fasi; (3) per ogni chiamata dell'API almeno un criterio di successo e uno di errore; (4) una sezione «solo se approvate» per le proposte. Ogni criterio è una riga `- **CA-01** Dato … quando … allora …` con il modo di provarlo.

## Passi

1. Crea il ramo `m1-t6-criteri-di-accettazione` da `origin/main` e spingilo.
2. Scrivi i cinque criteri trasversali: i numeri tornano (stesso valore in vista SQL, Power BI, cruscotto e portale, con la riconciliazione 51.259 → 49.441 → 55.498); anomalie trovate e gestite; gli espositori non vedono i concorrenti; i dati dei minori sono tutelati; il sistema funziona end-to-end.
3. Scrivi lo scenario «prima»: preventivo → contratto → acconto → sollecito → rinnovo. Scenario «durante»: ingressi dal simulatore → cruscotto → allerta; visite → portale. Scenario «dopo»: riepilogo dell'espositore, confronto fra edizioni, rinnovo.
4. Per ogni chiamata di `docs/lavoro-svolto/M1/operazioni-api.md` scrivi almeno un criterio di successo e uno di errore (per esempio «dato uno stand già venduto nel 2026, quando si crea un preventivo per quello stand, allora la risposta è 409»).
5. Per ogni criterio scrivi come si prova in meno di cinque minuti: un comando, una chiamata o una schermata. Se non sai come si prova, il criterio è vago: riscrivilo.
6. Metti le proposte (passaporto con QR e codice del biglietto, sconto 2027, classifica) in una sezione a parte «solo se approvate dal cliente».
7. Numera i criteri `CA-01`, `CA-02`… senza buchi. Commit, push e pull request.

## Fatto quando

- Ogni criterio ha un numero, la forma «dato, quando, allora» e il modo di provarlo.
- Ogni chiamata dell'API ha almeno due criteri.
- Le tre fasi hanno ciascuna uno scenario e i cinque criteri trasversali ci sono tutti.
- Nessun criterio vago: niente «veloce», «facile», «bene» senza un numero.
- Il file `docs/lavoro-svolto/M1/criteri-di-accettazione.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '^- \*\*CA-' docs/lavoro-svolto/M1/criteri-di-accettazione.md   # almeno 35
grep -n -i -E 'veloce|facile|intuitiv' docs/lavoro-svolto/M1/criteri-di-accettazione.md || echo "nessun criterio vago"
```

## Cosa NON fare

- Non scrivere test automatici o codice.
- Non cambiare le operazioni dell'API: se ne manca una, dillo a Firas.
- Non trattare le proposte (P1-P6) come requisiti: hanno la loro sezione.
- Non scrivere criteri che non si possono provare.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t6-criteri-di-accettazione`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Cosa vuol dire «funziona» è scritto in criteri che si possono provare, per le tre fasi e per ogni operazione`
- **Pull request:** titolo `M1 - T6 Criteri di accettazione`. Nel testo scrivi i criteri su cui vuoi un parere e quelli che dipendono da risposte del cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T6** …` e aggiungi in fondo alla riga `· fatto il 5/11` (la data vera).
