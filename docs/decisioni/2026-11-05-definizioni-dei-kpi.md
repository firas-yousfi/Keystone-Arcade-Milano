# Definizioni dei KPI da proporre al cliente

Data della decisione: ______ · Preparata da: Albert Spinu Buche (M1 - T7) · Decide: il team

## Contesto

- La commessa (p. 2) non fornisce le definizioni degli indicatori: vanno concordate con il
  cliente e motivate dal team.
- Le schede dei KPI (M1 - T2, `docs/lavoro-svolto/M1/schede-kpi.md`) descrivono le formule
  ma lasciano aperte tre scelte: quale lettura di «visitatori» usare, quale permanenza
  media usare per il picco, quale valore del costo per contatto mostrare.
- Le definizioni si presentano al cliente al SAL 1 di venerdì 6/11, poi si congelano: la
  scelta va presa prima.
- Dati: grezzo. I valori sono calcoli nostri sui file originali in sola lettura (analisi
  §7, schede di M1 - T2), non KPI definitivi.

## 1. Visitatori e presenze (domanda C1)

Il Brief (p. 3) dichiara 54.600 presenze nel 2025 e 45.700 nel 2024. Nessuna regola
semplice ridà questi numeri. Abbiamo contato in cinque modi.

| | Lettura | 2024 | 2025 | Scarto dal Brief 2024 (45.700) | Scarto dal Brief 2025 (54.600) |
|---|---|---|---|---|---|
| A | Persone con biglietto (somma di `Persone`) | 42.979 | 51.259 | −2.721 (−6,0%) | −3.341 (−6,1%) |
| B | Persone con almeno un ingresso | 41.434 | 49.441 | −4.266 (−9,3%) | −5.159 (−9,4%) |
| C | Presenze giornaliere (una per biglietto e giorno, Family = 4) | 46.425 | 55.498 | +725 (+1,6%) | +898 (+1,6%) |
| D | Passaggi accettati ai varchi | 46.594 | 55.736 | +894 (+2,0%) | +1.136 (+2,1%) |
| E | Passaggi senza doppie letture (stesso codice e varco entro 10 s) | circa 45.670 | circa 54.619 | circa −30 (−0,1%) | circa +19 (0,0%) |

| | Si spiega a un cliente? | Dipende da un parametro arbitrario? | Nota |
|---|---|---|---|
| A | Sì: «quante persone hanno comprato un biglietto». | No. | Conta anche chi non è mai entrato (il 3,6%): misura le vendite, non la fiera. |
| B | Sì: «quante persone diverse sono entrate». | No. | Un abbonamento conta una volta. È la più lontana dal Brief e nel 2025 è sotto i 50.000. |
| C | Sì, con una frase: «una presenza per persona e per giorno in cui è entrata». | No. | È la base del picco e dei flussi per giorno. Lo scarto dal Brief è lo stesso nei due anni (+1,6%): causa probabile la regola sul Family. |
| D | Poco: conta letture, non persone. | No. | Un Family entra con 3–5 letture e una doppia lettura conta due volte: misura il lavoro dei varchi. |
| E | Poco: bisogna spiegare cos'è una doppia lettura. | Sì: la finestra di 10 secondi. Con un'altra soglia il numero cambia. | È la più vicina al Brief, ma conta ancora letture e non persone: la vicinanza è una coincidenza, non una conferma. |

**Opzioni**

| Opzione | Pro | Contro |
|---|---|---|
| 1. B e C insieme (raccomandata) | Risponde alle due domande del cliente: quante persone diverse e quante presenze. Nessun parametro arbitrario. C è la base del picco. | Due numeri da spiegare invece di uno. B nel 2025 è sotto i 50.000. |
| 2. Solo C | Un solo numero, il più vicino al Brief tra quelli spiegabili. | Un abbonamento entrato due giorni conta due volte: non dice quante persone diverse sono venute. |
| 3. Solo E | Quasi uguale al Brief. | Dipende dalla soglia di 10 secondi e conta letture, non persone. Non si può difendere davanti al cliente. |
| 4. Solo A | Semplice, viene dalla sola biglietteria, sopra i 50.000. | Misura le vendite, non chi è entrato. Non serve per picco e flussi. |

**Raccomandazione.** Presentare due numeri insieme, con la riconciliazione:

- 2025: venduti 51.259 → entrati 49.441 (il 96,4%) → presenze giornaliere 55.498.
- 2024: venduti 42.979 → entrati 41.434 (il 96,4%) → presenze giornaliere 46.425.

Il passaggio da B a C è dovuto agli abbonamenti, che entrano in media 1,92 giorni:
ogni giorno di ingresso è una presenza.

**Avviso al cliente.** B nel 2025 è 49.441, sotto i 50.000, mentre il Brief parla di «più
di cinquantamila visitatori». Lo diciamo noi per primi: il numero del Brief è vicino alle
presenze giornaliere (C), non alle persone diverse (B).

**Motivazione di C1.**
1. B e C contano persone e giorni, non letture: si spiegano in una frase e non dipendono da soglie scelte da noi.
2. Insieme rispondono a due domande diverse del cliente: quanti sono venuti e quanto è stata frequentata la fiera.
3. La riconciliazione venduti → entrati → presenze mostra al cliente da dove viene ogni numero, compreso lo scarto dal Brief.

## 2. Permanenza media e picco (domanda C2)

I varchi registrano solo gli ingressi, mai le uscite. Senza le uscite le persone dentro si
possono solo stimare, con una permanenza media dall'ingresso.

| Permanenza media | Picco stimato 2025 | Quando |
|---|---|---|
| 2 ore | 15.517 | sabato 20/12, 11:30 |
| 3 ore | 19.145 | sabato 20/12, 12:30 |
| **4 ore (proposta)** | **20.038** (P1 13.936 · P2 4.063 · P3 2.039) | **sabato 20/12, 13:30** |
| 5 ore | 20.441 | sabato 20/12, 14:30 |

**Opzioni**

| Opzione | Pro | Contro |
|---|---|---|
| 1. Stima con permanenza di 4 ore, regolabile da 2 a 5 (raccomandata) | Risponde a «quante persone ci sono dentro» e permette l'avviso di capienza. Tra 3 e 5 ore il picco cambia meno del 7%: l'ordine di grandezza (circa 20.000) regge. | È un'ASSUNZIONE: va sempre mostrata come stima. Con 2 ore il picco scende di circa un quinto. |
| 2. Solo gli ingressi misurati, per ora | Nessuna assunzione. | Non dice quante persone ci sono dentro: non serve per la capienza né per l'avviso allo staff. |

**Raccomandazione: opzione 1.** Il picco si presenta così:

> Picco stimato: circa 20.000 persone dentro, sabato 20/12/2025 alle 13:30 (P1 13.936,
> P2 4.063, P3 2.039), con una permanenza media di 4 ore. È una stima: con 3–5 ore va da
> 19.145 a 20.441. Picco misurato degli ingressi: 8.647 persone entrate tra le 10:00 e le
> 10:59 (7.693 letture accettate).

Nel 2024, con la stessa regola: 16.511 persone, sabato 21/12 alle 13:30; 7.256 persone
entrate alle 10.

Nel cruscotto e nel report la permanenza è un valore che si può cambiare, e il picco porta
sempre l'etichetta «stima». Uscite, capienza di ogni padiglione e chi riceve l'avviso
restano domande al cliente (C2).

## 3. Costo per contatto (domanda C4)

Definizione proposta: costo = importo del contratto dello stand (`imponibile_eur`);
contatto = visita, cioè una scansione del QR. Nel 2025 solo 84 stand su 110 venduti hanno
scansioni: gli altri 26 sono «nessun dato» e non entrano nel calcolo.

| Opzione | Valore 2025 | Costo | Contatti | Pro | Contro |
|---|---|---|---|---|---|
| 1. Tutte le scansioni (raccomandata) | 18,43 € | 667.336 € | 36.213 | È il valore già nell'analisi e nel mockup: non cambia nulla di quello che il cliente ha visto. Nessuna riga tolta finché il cliente non risponde (C12). | Conta una riga che la nostra regola (§9.4) manda in quarantena: regole e KPI non tornano tra loro. |
| 2. Senza la riga in quarantena | 18,90 € | 667.336 € | 35.301 | Coerente con §9.4: la riga va in quarantena con il motivo, non si butta in silenzio. È il valore che il sistema darà con le regole caricate. | Il mockup va aggiornato (M1 - T9). Il cliente non ha ancora confermato che la riga è un errore (C12). |
| 3. Solo area e maggiorazioni | 12,20 € (tutte) o 12,51 € (senza la riga) | 441.682 € | 36.213 o 35.301 | Misura solo il costo dello spazio. | Lascia fuori extra e sponsorizzazioni che l'espositore paga. Non è «l'importo del contratto» della definizione. Un terzo numero da spiegare. |

**Perché l'analisi manda la riga in quarantena.** Lo stand `P1-A02` ha 912 scansioni alle
08:00 del 19/12/2025: prima dell'apertura (i varchi aprono alle 09:00 e alle 09:30) e circa
10 volte sopra le altre ore dello stand. La regola §9.4 dice: scansione fuori orario o 10
volte sopra la media dello stand, quarantena. La riga è il 2,5% delle scansioni e sposta il
KPI di 0,47 € (+2,6%).

**Raccomandazione: opzione 1.** Il valore del KPI resta 18,43 €, come nell'analisi e nel
mockup, con la nota: «18,90 € senza la riga delle 08:00 del 19/12 su `P1-A02`, che l'analisi
manda in quarantena: in attesa della risposta del cliente (C12)». Se il cliente conferma che
la riga è un errore, il valore passa a 18,90 € con una nuova decisione.

**Motivazione di C4.**
1. Il costo è quello che l'espositore paga davvero (`imponibile_eur`, dopo lo sconto): è il numero che conosce e su cui decide il rinnovo.
2. Il contatto è la scansione del QR perché è l'unico dato di visita che avremo: i contatti con email non si raccolgono più (decisioni §4.1, n. 12 e 13).
3. Gli stand senza scansioni restano «nessun dato» e non entrano nel calcolo, per non abbassare il costo con zeri finti.

## 4. Ricavo per m² e saturazione (domanda C5)

Proposta: ricavo per m² senza le sponsorizzazioni; saturazione in m² venduti. Valori:
ricavo per m² 194 € (2024) e 209 € (2025); saturazione 66,1% (2024) e 70,8% (2025).

**Motivazione di C5.**
1. Le sponsorizzazioni (Main Stage, torneo) non dipendono dai m²: includerle gonfia il ricavo per m² (248 € invece di 209 € nel 2025). Si mostrano a parte.
2. La saturazione si misura in m² perché uno stand da 90 m² e uno da 9 m² non valgono uguale: nel 2025 è 70,8% in m² e 84,6% in numero di stand.
3. Le due misure usano gli stessi m² venduti, quindi tornano tra loro.

## 5. I sei KPI in sintesi

Le formule complete sono nelle schede di M1 - T2. Questa decisione non le cambia: sceglie
solo fra le letture e i valori.

| KPI | Definizione | 2024 | 2025 | Cosa decide il team |
|---|---|---|---|---|
| 1. Visitatori unici | Persone entrate almeno una volta (B) | 41.434 | 49.441 | Lettura (sezione 1) |
| 2. Presenze giornaliere | Una per biglietto e giorno, Family = 4 (C) | 46.425 | 55.498 | Lettura (sezione 1) |
| 3. Picco di presenza | Massimo di persone dentro, stimato con la permanenza media | 16.511 (21/12, 13:30) | 20.038 (20/12, 13:30) | Permanenza (sezione 2) |
| 4. Saturazione | m² venduti / m² disponibili | 66,1% | 70,8% | Conferma (sezione 4) |
| 5. Ricavo per m² | Ricavo di stand senza sponsorizzazioni, dopo lo sconto / m² venduti | 194 € | 209 € | Conferma (sezione 4) |
| 6. Costo per contatto | Importo dei contratti degli stand con dati / scansioni | non esiste | 18,43 € (18,90 € senza la riga in quarantena) | Valore (sezione 3) |

## Scelta del team

Il team spunta un'opzione per punto, poi scrive la scelta e la data.

- Visitatori e presenze: [ ] B e C insieme (raccomandata) · [ ] solo C · [ ] solo E · [ ] solo A · [ ] altro: ______
- Permanenza media: [ ] 4 ore, regolabile da 2 a 5 (raccomandata) · [ ] solo ingressi misurati · [ ] altro: ______
- Costo per contatto: [ ] 18,43 €, con 18,90 € in nota (raccomandata) · [ ] 18,90 € · [ ] 12,20 € o 12,51 € · [ ] altro: ______
- C4 (costo = contratto, contatto = scansione): [ ] confermata · [ ] modificata: ______
- C5 (ricavo senza sponsorizzazioni, saturazione in m²): [ ] confermata · [ ] modificata: ______

Scelta: ______

Data: ______ · Presenti: ______

## Conseguenze

- Le schede dei KPI riportano la scelta: le voci «IN ATTESA … M1 - T7» delle assunzioni
  diventano la scelta del team. Lo stato resta «Proposta al cliente», perché il cliente
  deve ancora confermare.
- Con la raccomandazione il mockup resta a 18,43 €. Se il team sceglie un altro valore,
  Firas aggiorna il mockup (M1 - T9).
- Al SAL 1 si presentano le domande C1, C2, C4 e C5 con la raccomandazione, non cinque
  numeri da scegliere.
- Le task che dipendono da questa decisione (M1 - T8, M1 - T9, M2 - T11, M2 - T13, M6 - T2)
  usano queste definizioni per viste e report.
- Se al SAL 1 il cliente sceglie diversamente, si scrive una nuova decisione e si
  aggiornano le schede.

## Cosa resta aperto

- Risposte del cliente a C1, C2 (uscite, capienze, chi riceve l'avviso), C4, C5 e C12
  (la riga da 912 scansioni).
- Picco 2025: 20.038 nelle schede, 19.954 nel ricalcolo del 30/10 (84 persone, 0,4%).
  Causa probabile: la convenzione sull'estremo della finestra. Da chiarire con Firas.
- Dal 2026 le visite saranno una riga per scansione e conteranno solo chi usa l'app: il
  confronto con il 2025 non è diretto.
- Da verificare: se l'importo dei contratti usato nel costo per contatto comprende anche
  righe di sponsorizzazione. Se sì, va spiegato perché qui entrano e nel ricavo per m² no.
