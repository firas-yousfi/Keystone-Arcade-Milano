# M1 - T9 · Mockup e stato aggiornati

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | giovedì 5/11 |
| **Ramo** | `m1-t9-mockup-e-stato-aggiornati` |
| **Dipende da** | M1 - T7, M1 - T8 |
| **Sblocca** | nessuna |

## Obiettivo

Aggiornare il mockup (pagina HTML e PowerPoint) per il SAL 1 del 6/11: date, sezione sviluppo, numeri delle domande e valori decisi in M1 - T7.

## Contesto

- Il mockup sta in due file con gli stessi testi e dati: `SAL 1/keystone-arcade-milano.html` (pagina interattiva) e `mockup/keystone-arcade-milano.pptx` (PowerPoint di 25 slide, con immagini ferme al posto di simulazione, preventivo e portale). Ogni modifica va fatta in tutti e due.
- Dicono ancora «SAL 1, 30 ottobre 2026» e «Bozza al 28 ottobre 2026». Il SAL 1 è venerdì 6/11.
- Le domande al cliente dal n. 10 non corrispondono ai codici C dell'analisi (il 10 è C13, l'11 è C10, il 12 è C11, il 13 è C12). La domanda sui dati (n. 13) non chiede i tipi di biglietto né i codici SCUOLA e STUDENTI, che C12 chiede.
- Il costo per contatto mostrava 18,43 €. Dopo la scelta di M1 - T7 e la risposta del cliente (la riga da 912 scansioni è il test del dispositivo) è 18,90 €.
- **Passaporto e domande (aggiunta del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Le proposte P1, P2 e P6 (QR e punti, premi e sorteggio, app visitatore) diventano il passaporto ARCADE: stesse schermate del visitatore, senza registrazione, con il codice del biglietto. L'«app visitatore» resta solo nel mockup. Cambiano anche il testo delle domande C8, C9, C13, D7 e D8 (vedi M1 - T8): il numero e l'ordine nel mockup restano quelli di ora.
- Foto e logo sono dentro `SAL 1/keystone-arcade-milano.html`, un solo file che si apre su qualsiasi computer. I loro file (`LOGO/` e `TEAM/`) e il PowerPoint stanno solo sul computer di Firas, in `_fuori-repository/` (decisione del 6/11, `docs/decisioni/2026-11-06-cartelle-dei-sal-e-mockup-con-foto.md`, che sostituisce quelle del 4/11 e del 5/11).
- **Novità del 6/11.** Il mockup è un solo file, `SAL 1/keystone-arcade-milano.html`: il PowerPoint non è più nel repository, quindi dove sopra si parla di «due file» o di PowerPoint vale solo l'HTML. Il mockup è stato aggiornato il 4/11, il 5/11 con le risposte del cliente e il 6/11 con foto e logo dentro. La task è fatta: l'ha verificata Firas il 6/11. I file del SAL 1 stanno ora nella cartella `SAL 1/` (mockup, testo della presentazione, domande e risposte del cliente).
- **Durata e domande (4/11).** La presentazione dura da 15 a 20 minuti. Le domande al cliente sono già nel documento «Domande al cliente in vista del SAL 1» del 4/11 (24 domande, risposte in attesa): nel mockup si mostrano con il codice C e il numero nel documento, e non si leggono una per una.
- La prova a voce con il cronometro della scaletta del SAL (`docs/lavoro-svolto/M1/scheda-sal1.md`, M1 - T8) si fa qui, perché il testo da dire è nel mockup. M1 - T8 è spuntata senza questa prova (decisione del 3/11, `docs/decisioni/2026-11-03-pendenze-affidate-ad-andrea-asselle.md`). Ore e data di questa task non cambiano.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Con le risposte del cliente cambiano nel mockup: i **numeri** (presenze 54.619 e 45.670; picco di persone entrate in un'ora 7.544; presenze stimate a 4 ore 19.243; ricavo per m² 159 € e 171 €; costo per contatto con due indicatori), le **regole** (sconti con soglia al 10% e approvazione del direttore commerciale; acconto 15 giorni dopo la firma; data limite delle vendite 3/12; preventivo di 30 giorni e IVA a parte; avviso al 90% sullo schermo dello staff) e le **proposte** (il passaporto non è approvato: la scheda «App del visitatore», le proposte P1, P2 e P6 e le domande C9 e C13 passano a «risposta del cliente: non ora»).

## Input

| Cosa | Dove |
|---|---|
| Mockup, pagina HTML | `SAL 1/keystone-arcade-milano.html`: titolo e testi, sezione «Dove siamo», funzione `domande()` con gli array `cli` e `doc` in fondo al file, sezione «I numeri e i dati» |
| Mockup, PowerPoint | `mockup/keystone-arcade-milano.pptx`: slide 1 (titolo), 3 «Dove siamo», 14 «I numeri e i dati» (costo per contatto), 22 e 23 «Cosa ci serve sapere» (domande al cliente), 25 (chiusura). Il piè di pagina sta nello schema delle diapositive. I numeri delle slide sono quelli di oggi: se qualcuno le sposta, cerca il titolo |
| Scelta sui KPI | `docs/decisioni/*definizioni-dei-kpi.md` (M1 - T7) |
| Testo delle domande | `docs/lavoro-svolto/M1/scheda-sal1.md` (M1 - T8) e analisi §11 |

## Cosa produrre

- I file `SAL 1/keystone-arcade-milano.html` e `mockup/keystone-arcade-milano.pptx` modificati. Nessun file nuovo.
- `docs/lavoro-svolto/M1/mockup-e-stato-aggiornati.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m1-t9-mockup-e-stato-aggiornati` da `origin/main` e spingilo.
2. Pagina HTML, le date: `grep -n "ottobre" "SAL 1/keystone-arcade-milano.html"`. Cambia «30 ottobre» in «6 novembre» nel titolo e nei testi, e togli «Bozza al 28 ottobre 2026» dal piè di pagina (decisione del 4/11): resta «Dati 2024 e 2025 della commessa, sintetici.»
3. PowerPoint, le date: Home → Sostituisci, cerca «ottobre». Cambia le stesse scritte nelle slide 1, 3 e 25. Il piè di pagina «Keystone · ARCADE Milano · SAL 1, 30 ottobre 2026» sta nello schema: Visualizza → Schema diapositiva, layout `BASE`, e la ricerca non lo trova.
4. Controlla in tutti e due la parte «Dove siamo» e «Sviluppo»: da lunedì 2 novembre, SAL 2 il 13/11, finale il 4/12.
5. Allinea le domande al cliente: nell'HTML riordina l'array `cli` nell'ordine C1–C14 oppure mostra il codice C accanto al numero; nel PowerPoint (slide 22 e 23) fai lo stesso. Usa il testo dell'analisi §11.1.
6. Completa la domanda sui dati, in tutti e due, con la corrispondenza dei tipi di biglietto e i codici SCUOLA e STUDENTI (C12).
7. Metti nel costo per contatto, in tutti e due, il valore scelto in M1 - T7.
8. Apri l'HTML nel browser, scorri tutte le sezioni e guarda la console: nessun errore. Avvia il PowerPoint in presentazione (F5): nessun testo esce dal suo riquadro. Poi leggi ad alta voce con un cronometro la scaletta di `scheda-sal1.md` sul testo del mockup: la presentazione deve stare tra 15 e 20 minuti, se no taglia il testo. Scrivi nella tabella della scaletta di `scheda-sal1.md` chi parla in ogni parte.
9. Scrivi `docs/lavoro-svolto/M1/mockup-e-stato-aggiornati.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
10. Commit, push e pull request.

## Fatto quando

- Nei due file non compaiono «30 ottobre» né «28 ottobre», nemmeno nel piè di pagina del PowerPoint.
- Le 14 domande al cliente hanno lo stesso ordine e gli stessi codici dell'analisi, nell'HTML e nel PowerPoint.
- Il costo per contatto è quello deciso in M1 - T7, in tutti e due.
- L'HTML si apre senza errori in console e le 25 slide si vedono per intero.
- La scaletta di `scheda-sal1.md`, letta a voce con il cronometro sul testo del mockup, sta tra 15 e 20 minuti (prova rimasta aperta da M1 - T8) e la tabella dice chi parla in ogni parte.
- Il file `docs/lavoro-svolto/M1/mockup-e-stato-aggiornati.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** per la pagina HTML (Git Bash, dalla cartella del repository). Per il PowerPoint: Home → Sostituisci, cerca `ottobre` e controlla anche lo schema delle diapositive.

```
grep -c -E '30 ottobre|28 ottobre' "SAL 1/keystone-arcade-milano.html"   # deve dire 0
```

## Cosa NON fare

- Non cambiare il design né la struttura, in nessuno dei due file.
- Non toccare i dati della simulazione (`const D`) né i numeri dei grafici del PowerPoint.
- Non aggiungere funzioni né slide nuove.
- Non cambiare i valori dei KPI senza la decisione di M1 - T7.
- Non mettere i file delle foto del team e del logo (`LOGO/`, `TEAM/`) nel repository: sono solo sul computer di Firas, in `_fuori-repository/`. Le immagini stanno solo dentro `SAL 1/keystone-arcade-milano.html` (decisione del 6/11).

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t9-mockup-e-stato-aggiornati`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il mockup riporta il SAL 1 del 6 novembre e le domande con gli stessi numeri dell'analisi`
- **Pull request:** titolo `M1 - T9 Mockup e stato aggiornati`. Nel testo scrivi cosa hai cambiato nel mockup, nell'HTML e nel PowerPoint, e come lo hai controllato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T9** …` e aggiungi in fondo alla riga `· fatto il 5/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
