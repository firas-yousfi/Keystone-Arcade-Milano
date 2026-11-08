# Presenze, permanenza media e capienze dei padiglioni (M2 - T5)

Preparata l'8/11/2026 da Firas Yousfi per il team. Stato: `[DECISO]` l'8/11/2026: Firas, per il team, ha approvato la raccomandazione così com'è (ultima riga). Anche l'orario di chiusura è deciso: sta in `kpi.parametro` (sezione 8). Non sostituisce nessuna decisione già presa. Dove la task e le note precedenti dicono cose diverse sulle capienze vale la decisione del 6/11 (sezione 2). Tutte le cifre sono ricalcolate l'8/11 dai file del cliente, in sola lettura, e non copiate dalla task (sezione 6).

## 1. Cosa si decide

1. **Come si calcolano le persone presenti** nei padiglioni (sezione 3).
2. **La permanenza media**: valore di partenza e intervallo in cui si può regolare (sezione 4).
3. **Le capienze dei padiglioni**: valori e fonte (sezione 5).
4. **Come si presenta il numero** (sezione 7).
5. **Un punto in più, emerso dal calcolo**: cosa fa la stima dopo la chiusura (sezione 8).

## 2. Cosa è già deciso

| Punto | Cosa vale | Chi e quando |
|---|---|---|
| Uscite | Non esistono: «i varchi registrano solo gli ingressi» | Cliente, C2, 5/11 |
| Metodo | La stima con una permanenza media regolabile «ci sta bene» (il cliente non ha dato un numero suo: la domanda proponeva 4 ore). Il numero per padiglione è una stima e va presentato come tale: il varco dice da quale padiglione è entrata una persona, non dove si trova | Cliente, C2, 5/11 |
| Chi è una presenza | Ogni lettura valida ai varchi è una persona: esito OK, tolte le doppie letture (stesso codice e stesso varco entro 10 secondi), al massimo `Persone` al giorno per biglietto | Cliente, N5 e C1, 5/11; scelta 1 di Firas, 5/11 |
| Padiglione di una presenza | Quello del varco d'ingresso (ASSUNZIONE dell'analisi §7, coerente con la risposta del cliente) | Team |
| Capienze | Le comunicherà il cliente. Intanto valori provvisori nostri, che si cambiano senza toccare il sistema: **P1 14.000, P2 4.200, P3 2.300**, quelli del mockup. Sostituiscono i 15.000, 4.500 e 2.300 della nota del 5/11 | Cliente, C2, 5/11; Firas, 6/11 (`2026-11-06-contatti-2025-e-capienze-provvisorie.md`) |
| Avviso | Al 90% della capienza, sullo schermo dello staff (M7 - T6). La soglia 0,90 è un parametro dell'edizione (`pulito.edizione.soglia_avviso_presenze`, migrazione V008) | Cliente, C2, 5/11 |
| Date e orari 2026 | 18–20 dicembre. Venerdì dalle 9:00 entrano solo i Business Day (fino alle 12:00); il pubblico entra alle 9:30; ultimo ingresso alle 17:30; gli stand restano aperti fino alle 19:00 | Cliente, C3, 5/11 |

## 3. Le opzioni per calcolare le persone presenti

| | Come funziona | Pro | Contro |
|---|---|---|---|
| **A · Stima con permanenza media** | Ogni lettura valida è una persona, presente da quando entra per la durata della permanenza, nel padiglione del varco | È quella che il cliente ha accettato. Usa solo i dati che abbiamo. La permanenza è un parametro e si cambia senza toccare le viste (M2 - T13). Un solo numero da spiegare | La permanenza vera non la conosciamo (ASSUNZIONE): fra 2 e 5 ore il picco cambia del 38,7%. Il numero per padiglione dice da dove sono entrate le persone, non dove sono. Dopo la chiusura la stima resta sopra zero per ore (sezione 8) |
| **B · Ingressi meno uscite** | La presenza è gli ingressi meno le uscite; la permanenza non serve | Sarebbe una misura e non una stima | **Il cliente ha risposto che le uscite non esistono.** Servirebbero lettori in uscita: fuori dal progetto. Esclusa; si riapre solo se il cliente li installa |
| **C · Mista: A più una verifica a campione** | Come A, e durante l'edizione lo staff conta a mano le persone di un padiglione in due o tre momenti; il team regola la permanenza finché la stima combacia | Lega il parametro a un dato | Serve personale in fiera. La prima occasione è l'edizione stessa (18–20/12), dopo la demo del 4/12. Nessuna task la prevede. Il risultato è comunque un numero solo da mettere nel parametro |

**Raccomandazione: A.** C non va esclusa: si può fare durante l'edizione senza cambiare niente, perché la permanenza è già un parametro.

## 4. Quanto pesa la permanenza (tabella di sensibilità, edizione 2025)

Picco delle presenze stimate nell'intera edizione. Convenzione e controlli nella sezione 6. Il picco cade sempre sabato 20/12/2025.

| Permanenza | Picco stimato | Alle (ora locale) | P1 | P2 | P3 | Rispetto alla riga sopra |
|---|---|---|---|---|---|---|
| 2 ore | 14.245 | 12:00 | 9.925 | 2.860 | 1.460 | — |
| 3 ore | 18.124 | 12:30 | 12.619 | 3.655 | 1.850 | +27,2% |
| 4 ore | **19.243** | 13:30 | 13.406 | 3.893 | 1.944 | +6,2% |
| 5 ore | 19.760 | 14:30 | 13.769 | 4.001 | 1.990 | +2,7% |

- **Da 2 a 3 ore il picco sale del 27%, da 4 a 5 del 2,7%.** Più la finestra si allunga, più il picco si sposta dal mezzogiorno al primo pomeriggio.
- Il picco di **persone entrate in un'ora** non dipende dalla permanenza: 7.544, sabato 20/12 fra le 10 e le 11.
- A 4 ore il picco degli altri giorni è più basso: venerdì 19/12 14.424 (alle 13:00), domenica 21/12 15.451 (alle 13:30).
- **Intervallo.** Quello proposto al cliente è 2–5 ore e resta tale. Sotto le 2 ore ci sembra poco per una fiera di tre padiglioni con 130 stand; oltre le 5 ore non ho calcolato niente (da 4 a 5 il picco cresce già solo del 2,7%).

## 5. Capienze e avviso al 90%

Quota della capienza provvisoria raggiunta al picco di ogni padiglione (mezz'ora di punta di quel padiglione, qualunque giorno):

| Padiglione | Capienza provvisoria | Soglia del 90% | 2 ore | 3 ore | 4 ore | 5 ore |
|---|---|---|---|---|---|---|
| P1 | 14.000 | 12.600 | 70,9% | 90,1% | 95,8% | 98,4% |
| P2 | 4.200 | 3.780 | 68,1% | 87,0% | 92,7% | 95,3% |
| P3 | 2.300 | 2.070 | 63,5% | 80,4% | 84,5% | 86,5% |

Mezz'ore in cui la soglia del 90% è raggiunta o superata, nell'intera edizione:

| | 2 ore | 3 ore | 4 ore | 5 ore |
|---|---|---|---|---|
| P1 | 0 | 1 | 3 | 5 |
| P2 | 0 | 0 | 2 | 4 |
| P3 | 0 | 0 | 0 | 0 |

- **Nessun padiglione supera la capienza**, nemmeno a 5 ore (il massimo è P1 al 98,4%).
- **A 4 ore l'avviso scatta su P1 e anche su P2** (92,7%): le note delle altre task parlano solo di P1.
- **A 3 ore P1 è a 90,1%**: l'avviso scatta per una mezz'ora sola, sul filo. A 2 ore non scatta mai. La permanenza scelta decide quindi se l'avviso si vede nella prova e nella demo.
- **L'avviso scatta solo sabato.** A 4 ore venerdì e domenica ogni padiglione resta sotto l'80% (P1 72,0% e 76,8%).
- **Le capienze sono nostre, non del cliente** (ASSUNZIONE, fonte: mockup, decisione del 6/11). A 4 ore l'avviso smette di scattare se le capienze ufficiali di P1 e di P2 superano circa 14.895 e 4.325 persone, e scatterebbe anche su P3 se fosse sotto circa 2.160. Le capienze ufficiali le aspettiamo da Factory Studios, tramite Firas, entro il 26/11 (`2026-11-08-esito-sal1.md`, punti in attesa).
- Dove stanno: `pulito.padiglione.capienza`, valori che si cambiano con un aggiornamento dei dati, senza toccare lo schema (V008).

## 6. Convenzione di calcolo e come l'ho verificata

- **Dati:** `dati/originali/tornelli_2025.csv` (55.992 letture, 55.736 con esito OK e 256 KO) e la colonna `Persone` di `biglietteria_2025.csv`. L'ora del file è UTC: l'ora locale di dicembre è un'ora in più.
- **Lettura valida:** esito OK e non doppia lettura (stesso codice e stesso varco, entro 10 secondi dall'ultima lettura accettata). Restano **54.619** letture: sono le presenze. Il tetto «al massimo `Persone` al giorno» non toglie nessuna lettura (0), come diceva la nota del 5/11. Nessuna lettura accettata ha un codice assente in biglietteria.
- **Presenti all'istante t:** le letture valide con istante in (t − permanenza, t]: l'estremo iniziale è escluso e quello finale incluso. Si guarda ogni mezz'ora (:00 e :30), come nella tabella del 5/11. Il picco è il massimo di tutta l'edizione.
- **Padiglione:** il prefisso del varco (`P1-Nord` è P1).
- **Controlli.** Il calcolo riproduce: 54.619 presenze, 49.441 visitatori unici (le persone dei biglietti entrati almeno una volta), 7.544 persone nell'ora di punta, i quattro picchi della sezione 4 con gli orari, e a 4 ore 13.406 + 3.893 + 1.944 = 19.243.
- **Rimetti il difetto.** Senza le doppie letture le presenze sono 54.677 e i picchi cambiano; con l'ora UTC al posto dell'ora locale i picchi slittano di un'ora; con il tetto fisso a una persona al giorno le presenze sono 47.098; con la regola vecchia (una presenza per biglietto e giorno, il Family vale `Persone`) escono le cifre vecchie dell'analisi (15.517, 19.145, 20.038, 20.441 e 8.647 persone in un'ora), cioè il metodo è lo stesso e cambia solo la regola.
- **Altre convenzioni.** Con gli estremi della finestra tutti e due inclusi i picchi crescono di una persona (0,01%). Con un passo di 5 minuti (quello di `kpi.presenze_stimate`, M2 - T13) a 3, 4 e 5 ore non cambia niente, e a 2 ore il picco è 14.306 alle 11:45 (+0,43%); con un passo di 1 minuto 14.314 (+0,48%). Tutto entro l'1% che M2 - T13 chiede.

## 7. Come si presenta il numero

Proposta, nella linea della risposta del cliente («una stima, presentata come tale»):

1. Accanto a ogni numero di presenze c'è la parola **«stima»** e la permanenza in uso (per esempio «stima con permanenza di 4 ore»). L'API lo permette già: `GET /api/presenze` restituisce `permanenza_ore`.
2. Per padiglione si scrive **«persone entrate da questo padiglione nelle ultime 4 ore»**, non «persone nel padiglione»: il varco dice da dove è entrata una persona, non dove si trova.
3. La capienza porta la dicitura **«provvisoria»** finché `capienze_provvisorie` è vero (il campo c'è già nel contratto 1.1.0).
4. **Cruscotto dello staff:** un numero solo, intero, calcolato con la permanenza di partenza, con la quota della capienza e l'avviso. Non un intervallo: si legge da lontano. **Report (M6 - T3):** la permanenza usata è scritta nella pagina e c'è un selettore 2/3/4/5 ore. **Documenti e presentazioni:** cifre arrotondate («circa 19.200»).
5. Non si mescolano mai le **persone entrate in un'ora** (7.544, una misura) con le **presenze stimate** (19.243, una stima): sono due numeri diversi.

## 8. Un punto in più: cosa fa la stima dopo la chiusura

Nel 2025 l'ultimo ingresso è alle 17:29 e le letture cominciano alle 09:00 (venerdì) o alle 09:30: coincide con la risposta C3. Ma con una permanenza fissa il modello tiene «dentro» le persone per ore dopo la chiusura. Sabato 20/12/2025:

| Permanenza | Presenti stimati alle 19:00 (chiusura degli stand) | alle 20:00 | Il modello arriva a zero alle |
|---|---|---|---|
| 2 ore | 262 | 0 | 19:29 |
| 3 ore | 756 | 262 | 20:29 |
| 4 ore | 1.271 | 756 | 21:29 |
| 5 ore | 1.801 | 1.271 | 22:29 |

Il picco e l'avviso non cambiano (sono a mezzogiorno e nel primo pomeriggio), ma uno schermo guardato alle 19:30 mostrerebbe oltre mille presenti in una fiera chiusa.

- **(i) Lasciare com'è.** Nessun lavoro. Dopo le 19:00 la cifra non ha senso fino a sera tardi.
- **(ii) Azzerare le presenze alla chiusura.** Serve un orario di chiusura (19:00 secondo C3, che però parla degli stand: la chiusura della fiera è ASSUNZIONE). **Nello schema v1 non c'è**: dove metterlo l'ha deciso Firas l'8/11 (vedi sotto).

**Raccomandazione: (ii).**

**Dove sta l'orario: deciso l'8/11/2026 da Firas, su raccomandazione** («mettilo dove lo consigli tu»). Sta in **`kpi.parametro`**, accanto alla permanenza.

| Dove | Pro | Contro |
|---|---|---|
| **`kpi.parametro`** (scelta) | Non cambia né lo schema v1 né il contratto 1.1.0. È la tabella dove sta già la permanenza. Si cambia con un aggiornamento dei dati | La tabella la crea M2 - T13 e deve poter tenere due valori; come lo fa (due colonne o una riga per parametro) lo scrive M2 - T13 |
| Una colonna di `pulito.edizione` | Sta con le altre date e soglie dell'edizione | Cambia lo schema dopo il congelamento del 6/11: serve una migrazione nuova e un sì di Firas, per un valore che non ha altri usi |
| Nel codice della vista | Niente da creare | Vietato: i parametri non stanno nel codice |

La regola:
- **Un orario solo per tutti i giorni dell'edizione: 19:00, ora locale** (ASSUNZIONE: C3 dà l'orario degli stand e la fiera chiude con loro). Se il cliente comunicherà un'altra ora, si cambia il dato.
- **Dall'orario di chiusura in poi le presenze stimate di quel giorno sono zero.** Una lettura conta solo nel giorno in cui avviene: nessuna presenza passa la notte.
- **Provato sul 2025.** I picchi non cambiano (14.245, 18.124, 19.243 e 19.760; a 4 ore 13.406 + 3.893 + 1.944): sono tutti prima delle 19:00. Alle 19:00 le presenze stimate di sabato 20/12 sono zero, mezz'ora prima a 4 ore sono più di zero. Rimettendo il difetto la prova se ne accorge: con la chiusura alle 13:00 i picchi a 4 e 5 ore cambiano (18.125); con la chiusura dichiarata ma non applicata, alle 19:00 trova 1.271 al posto di zero.

## 9. Conseguenze sulle altre task

| Task | Cosa usa o cambia di questa decisione |
|---|---|
| **M2 - T13** (viste) | `kpi.parametro` con la permanenza in minuti (240) **e l'orario di chiusura (19:00, ora locale, uguale per tutti i giorni)**: dalla chiusura in poi le presenze stimate del giorno sono zero. `kpi.presenze_stimate` a passi di 5 minuti per padiglione del varco. Le prove sulle permanenze 2, 3, 4 e 5 ore devono dare i valori della sezione 4 entro l'1% (la chiusura non li cambia); il massimo di persone in un'ora, 7.544; e alle 19:00 di sabato 20/12/2025 le presenze stimate sono zero |
| **M7 - T4** (API) | `GET /api/presenze` restituisce `permanenza_ore`, capienza, percentuale, `soglia_superata`, `capienze_provvisorie` e `soglia_pct` dal database. La permanenza **non** è un parametro della chiamata: il contratto 1.1.0 e lo schema v1 non cambiano |
| **M7 - T6** (cruscotto) | Le diciture della sezione 7. Con 4 ore e le capienze provvisorie l'avviso scatta in prova su P1 e su P2 |
| **M5 - T4** (allerta) | Nella prova sul 20/12/2025 a 4 ore la soglia è raggiunta da P1 e da P2 e non da P3 |
| **M8 - T7 e T10** (prove e demo) | La nota del 5/11 diceva che per far vedere l'avviso serviva abbassare capienza o soglia: con le capienze del 6/11 scatta senza ritoccare niente, ma solo con 4 o 5 ore. Con 3 ore è sul filo, con 2 non scatta |
| **M6 - T3** (report) | Scrive la permanenza usata nella pagina; selettore 2/3/4/5 ore se la vista li espone |
| **M8 - T9** (README finale) | Limiti noti: capienze e permanenza media sono ipotesi finché il cliente non risponde |

## 10. Cosa dipende ancora dal cliente e cosa non so

- **Capienze ufficiali:** le comunica Factory Studios, tramite Firas, entro il 26/11. Finché mancano sono provvisorie e marcate così.
- **La permanenza vera:** non esiste nessun dato. Il cliente ha accettato la stima senza dire un numero. Solo un conteggio in fiera (opzione C) o le uscite (opzione B) la legherebbero a una misura.
- **Il tetto «Persone al giorno»** non toglie niente nel 2025. Nel 2026 si vedrà con le letture a blocchi e con il simulatore.
- **Solo un'edizione.** I picchi vengono dal 2025, l'unica edizione con i varchi. Il 2026 può essere più alto o più basso: la tabella dice quanto pesa la permanenza, non quanta gente verrà.

## Raccomandazione

1. **Metodo: A**, stima con permanenza media (C si può aggiungere durante l'edizione).
2. **Permanenza: 4 ore di partenza, regolabile da 2 a 5**, come parametro del database e mai nel codice. Perché 4: è la proposta che il cliente ha accettato; sta a metà dell'intervallo, quindi si può correggere da entrambe le parti; per un avviso di affollamento sbagliare per eccesso è meno grave che per difetto. Il prezzo: a 4 ore l'avviso scatta su P1 e su P2, e se la permanenza vera è più bassa sarà un avviso in anticipo.
3. **Capienze: P1 14.000, P2 4.200, P3 2.300**, marcate «provvisorie» (ASSUNZIONE, fonte: mockup, decisione del 6/11), fino alle capienze ufficiali.
4. **Presentazione:** sezione 7.
5. **Chiusura:** azzerare le presenze all'orario di chiusura (sezione 8, opzione ii). L'orario sta in `kpi.parametro`: 19:00 per tutti i giorni (deciso da Firas l'8/11, su raccomandazione).

## Scelta

Il team scrive qui «come da raccomandazione» oppure cosa cambia, con la data. La riga sotto è quella che ha scritto Firas a nome del team.

Scelta: come da raccomandazione (Firas, per il team, 8/11/2026). Chiusura: l'orario sta in `kpi.parametro`, 19:00 per tutti i giorni (Firas, su raccomandazione, 8/11/2026).

## Fonti

- Risposte del cliente: `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`, `docs/decisioni/2026-11-08-esito-sal1.md` (C1, C2, C3, N2, N5).
- Capienze provvisorie: `docs/decisioni/2026-11-06-contatti-2025-e-capienze-provvisorie.md`; colonne in `db/migrazioni/V003__pulito.sql` e `V008__correzioni_v1.sql`.
- Contratto: `api/specifica/arcade-openapi-2.0.json` (1.1.0), operazione `leggiPresenze`.
- Analisi §7 (KPI) e §9.3 (anomalie dei tornelli): `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`.
- Dati: `dati/originali/tornelli_2025.csv`, `dati/originali/biglietteria_2025.csv`, letti in sola lettura l'8/11/2026 con uno strumento che sta fuori dal repository (`_fuori-repository/strumenti-di-controllo/verifica-presenze-m2t5.mjs`).
