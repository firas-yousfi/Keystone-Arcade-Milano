# Definizioni dei KPI da proporre al cliente

Data della decisione: 4/11/2026 · Preparata da: Albert Spinu Buche (M1 - T7) · Decide: il team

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

Il Brief (p. 3) dichiara 54.600 presenze nel 2025 e 45.700 nel 2024. Abbiamo contato in
cinque modi.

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
| C | Sì, con una frase: «una presenza per persona e per giorno in cui è entrata». | No. | È la base del picco e dei flussi per giorno. Lo scarto dal Brief è lo stesso nei due anni (+1,6%). |
| D | Poco: conta letture, non persone. | No. | Un Family entra con 3–5 letture e una doppia lettura conta due volte: misura il lavoro dei varchi. |
| E | Poco: conta passaggi ai varchi, non persone. | Sì, la finestra per le doppie letture, ma pesa poco: con finestre da 6 a 60 secondi il valore resta entro lo 0,1% del Brief in tutti e due gli anni (2025: da 54.621 a 54.592; 2024: da 45.676 a 45.653). | È la lettura più vicina al Brief in tutti e due gli anni. IPOTESI: il Brief conta i passaggi ai varchi senza doppie letture. |

**Opzioni**

| Opzione | Pro | Contro |
|---|---|---|
| 1. B e C insieme (raccomandata) | Risponde alle due domande del cliente: quante persone diverse e quante presenze. Nessun parametro arbitrario. C è la base del picco. | Due numeri da spiegare invece di uno. B nel 2025 è sotto i 50.000. |
| 2. Solo C | Un solo numero, che conta persone e giorni. | Un abbonamento entrato due giorni conta due volte: non dice quante persone diverse sono venute. |
| 3. Solo E | Riproduce il Brief entro lo 0,1% in tutti e due gli anni, quasi senza dipendere dalla finestra. | Conta passaggi, non persone: un Family vale le sue letture e non 4 persone. Serve a riconciliare con il Brief, non come KPI. |
| 4. Solo A | Semplice, viene dalla sola biglietteria, sopra i 50.000. | Misura le vendite, non chi è entrato. Non serve per picco e flussi. |

**Raccomandazione.** Presentare due numeri insieme, con la riconciliazione e, accanto, i
passaggi ai varchi senza doppie letture:

- 2025: venduti 51.259 → entrati 49.441 (il 96,4%) → presenze giornaliere 55.498.
  Passaggi ai varchi senza doppie letture (E): circa 54.619, contro i 54.600 del Brief.
- 2024: venduti 42.979 → entrati 41.434 (il 96,4%) → presenze giornaliere 46.425.
  Passaggi ai varchi senza doppie letture (E): circa 45.670, contro i 45.700 del Brief.

Il passaggio da B a C è dovuto agli abbonamenti, che entrano in media 1,92 giorni:
ogni giorno di ingresso è una presenza.

**Avviso al cliente.** Il 54.600 del Brief sembra contare i passaggi ai varchi senza doppie
letture (E), non le persone: è un'IPOTESI, che il cliente deve confermare. Le persone
diverse entrate nel 2025 sono 49.441, sotto i 50.000, mentre il Brief parla di «più di
cinquantamila visitatori». Lo diciamo noi per primi.

**Motivazione di C1.**
1. B e C contano persone e giorni, non letture: si spiegano in una frase e non dipendono da soglie scelte da noi.
2. Insieme rispondono a due domande diverse del cliente: quanti sono venuti e quanto è stata frequentata la fiera.
3. La riconciliazione, con i passaggi ai varchi accanto, mostra al cliente da dove viene ogni numero e come si arriva al suo 54.600.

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
08:00 del 19/12/2025: prima dell'apertura (i varchi aprono alle 09:00 e alle 09:30) e 63
volte la media delle altre righe dello stand (14,6 scansioni). La regola §9.4 dice:
scansione fuori orario o 10 volte sopra la media dello stand, quarantena. La riga è il 2,5%
delle scansioni e sposta il KPI di 0,47 € (+2,6%).

**Sponsorizzazioni nell'importo.** Dei 667.336 € dei contratti degli 84 stand con dati,
122.850 € (il 18,4%, in 13 contratti) sono sponsorizzazioni. Senza, il costo per contatto
sarebbe 15,04 € (tutte le scansioni) o 15,42 € (senza la riga in quarantena). La
definizione C4 prende l'importo intero del contratto: le sponsorizzazioni restano dentro e
la nota lo dichiara. Nel ricavo per m² invece sono escluse (sezione 4), perché non
dipendono dai m².

**Raccomandazione: opzione 1.** Il valore del KPI resta 18,43 €, come nell'analisi e nel
mockup, con la nota: «18,90 € senza la riga delle 08:00 del 19/12 su `P1-A02`, che l'analisi
manda in quarantena: in attesa della risposta del cliente (C12)».

**Motivazione di C4.**
1. Il costo è quello che l'espositore paga davvero (`imponibile_eur`, dopo lo sconto, sponsorizzazioni comprese): è il numero che conosce e su cui decide il rinnovo.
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

| KPI | Definizione | 2024 | 2025 |
|---|---|---|---|
| 1. Visitatori unici | Persone entrate almeno una volta (B) | 41.434 | 49.441 |
| 2. Presenze giornaliere | Una per biglietto e giorno, Family = 4 (C) | 46.425 | 55.498 |
| 3. Picco di presenza | Massimo di persone dentro, stimato con permanenza di 4 ore (regolabile da 2 a 5) | 16.511 (21/12, 13:30) | 20.038 (20/12, 13:30) |
| 4. Saturazione | m² venduti / m² disponibili | 66,1% | 70,8% |
| 5. Ricavo per m² | Ricavo di stand senza sponsorizzazioni, dopo lo sconto / m² venduti | 194 € | 209 € |
| 6. Costo per contatto | Importo dei contratti degli stand con dati (sponsorizzazioni comprese) / scansioni, senza la riga in quarantena | non esiste | 18,90 € (18,43 € con la riga in quarantena) |

## Scelta del team

- Visitatori e presenze: [x] B e C insieme (raccomandata) · [ ] solo C · [ ] solo E · [ ] solo A · [ ] altro: ______
- Permanenza media: [x] 4 ore, regolabile da 2 a 5 (raccomandata) · [ ] solo ingressi misurati · [ ] altro: ______
- Costo per contatto: [ ] 18,43 €, con 18,90 € in nota (raccomandata) · [x] 18,90 €, con 18,43 € in nota · [ ] 12,20 € o 12,51 € · [ ] altro: ______
- C4 (costo = contratto, contatto = scansione): [x] confermata, con la nota che l'importo del contratto comprende le sponsorizzazioni · [ ] modificata: ______
- C5 (ricavo senza sponsorizzazioni, saturazione in m²): [x] confermata · [ ] modificata: ______

Scelta: visitatori unici (B) e presenze giornaliere (C) presentati insieme, con la riconciliazione e i passaggi ai varchi senza doppie letture (E) accanto; permanenza media di 4 ore, regolabile da 2 a 5, sempre mostrata come «stima»; costo per contatto 18,90 €, con la nota «18,43 € con la riga delle 08:00 del 19/12 su P1-A02, che la regola manda in quarantena: in attesa di C12»; C4 confermata, con la nota che l'importo del contratto comprende le sponsorizzazioni; C5 confermata.

**Perché sul costo per contatto il team sceglie diversamente dalla raccomandazione.** Il
sistema darà comunque 18,90 €: la regola Q-VIS-01 manda la riga in quarantena, M2 - T12 la
prevede e le viste leggono il pulito. Con 18,43 € servirebbe un caso speciale, mentre M8 -
T4 deve provare che vista, Power BI, cruscotto e portale danno lo stesso numero. Il cliente
vede comunque tutti e due i valori. Se risponde a C12 che la riga è vera, il KPI torna a
18,43 € da solo.

Data: 4/11/2026

## Conseguenze

- Le schede dei KPI riportano la scelta: le voci «IN ATTESA … M1 - T7» delle assunzioni
  diventano la scelta del team. Lo stato resta «Proposta al cliente», perché il cliente
  deve ancora confermare.
- Il costo per contatto passa da 18,43 € a 18,90 €: Firas aggiorna il mockup (M1 - T9) e
  la scheda del SAL, con 18,43 € in nota.
- Al SAL 1 si presentano le domande C1, C2, C4 e C5 con la scelta del team, non cinque
  numeri da scegliere.
- Le task che dipendono da questa decisione (M1 - T8, M1 - T9, M2 - T11, M2 - T13, M6 - T2)
  usano queste definizioni per viste e report.
- Se al SAL 1 il cliente sceglie diversamente, si scrive una nuova decisione e si
  aggiornano le schede.

## Cosa resta aperto

- Risposte del cliente a C1, C2 (uscite, capienze, chi riceve l'avviso), C4, C5 e C12
  (la riga da 912 scansioni).
- L'ipotesi che il Brief conti i passaggi ai varchi senza doppie letture (E) va confermata
  dal cliente.
- Dal 2026 le visite saranno una riga per scansione e conteranno solo chi usa l'app: il
  confronto con il 2025 non è diretto.
