# Variante della pagina di scansione (M7 - T2)

Preparata il 16/11/2026 da Vincenzo Angellotti per il team. Stato: `[DECISO]`. La scelta l'ha fatta il cliente nelle risposte scritte al SAL 1 (5/11, domande 16 e 17), e il team l'ha confermata il 16/11/2026. Il contratto dell'API (1.1.0) e lo schema dei dati non cambiano. Persone, ore e date delle task non cambiano. Ogni affermazione dice da quale documento viene. Quello che non viene da un documento è segnato **ASSUNZIONE**.

## 1. La domanda

Chi registra la visita a uno stand: il visitatore, che scansiona il QR dello stand (il **passaporto ARCADE**, proposta P1), oppure il personale dello stand, che scansiona il biglietto del visitatore? Il minimo si costruisce comunque: una pagina di scansione e `POST /api/visite` (analisi §4.3). Cambia solo chi scansiona.

## 2. Cosa non cambia, qualunque sia la scelta

- **La chiamata.** `POST /api/visite` è la stessa nelle due varianti, con `codice_stand`, `codice_biglietto`, `scansionato_da` e `origine` (`docs/lavoro-svolto/M1/operazioni-api.md`, operazione 14).
- **La tabella delle visite.** C'è una riga per scansione, con un vincolo unico su biglietto, stand e giorno quando il codice del biglietto c'è. Le scansioni rifiutate vanno in quarantena con il motivo (stessa fonte).
- **L'ora.** È sempre quella del server, mai quella del telefono (stessa fonte; analisi §4.2 P1).
- **Visite anonime.** Allo stand non c'è nessun modulo con email e nessun dato personale (analisi §4.1 n. 12; il modulo contatti è «rimosso», §4.1). Dai minorenni non si raccoglie nessun dato nuovo (`operazioni-api.md`, operazione 14; risposta del cliente N7).
- **Chi costruisce la pagina.** La costruisce il BID e non il BAD, come invece scrive la commessa (p. 3). È lo scarto D3, e il docente ha lasciato la scelta al team (`2026-11-08-esito-sal1.md`, D3).
- **Il biglietto 2026.** Il QR contiene il codice del biglietto, che è stampato anche in chiaro. Il Family ha un solo codice per tutto il gruppo (risposta del cliente C9, 5/11).

## 3. Le due varianti

| | **A. Personale dello stand** | **B. Visitatore (passaporto ARCADE)** |
|---|---|---|
| Chi scansiona | Il personale dello stand inquadra il QR del biglietto del visitatore. Se il QR non si legge, digita il codice stampato in chiaro (M7 - T9, novità del 5/11) | Il visitatore inquadra il QR dello stand e si identifica con il codice del biglietto (decisione del 31/10; analisi §4.2 P1) |
| Cosa serve | Il QR del biglietto 2026 leggibile da telefono: c'è (C9). Un telefono con la pagina per ogni stand | Un cartello con il QR in ogni stand e un codice del giorno contro le foto del QR (M7 - T11). L'informativa privacy del biglietto. L'adesione degli espositori e della biglietteria agli sconti 2027 (domanda C13) |
| `POST /api/visite` | `scansionato_da = stand`, nessun `codice_giorno` (`2026-11-05-risposte-del-cliente-al-sal-1.md` §4 «Schema e contratto»; `2026-11-06-congelamento-contratto-api-v1.md`) | `scansionato_da = visitatore` più `codice_giorno` (`operazioni-api.md`, operazione 14) |
| Cosa vede chi scansiona | Lo staff vede «visita registrata» oppure il motivo del rifiuto (M7 - T9, novità del 5/11) | Il visitatore vede «Stand timbrati oggi: N · padiglioni: k su 3» oppure il motivo del rifiuto (M7 - T9, aggiornamento del 31/10) |
| Cosa vede l'espositore | Nel portale, le visite al proprio stand (`GET /api/espositori/me/visite`). Mai quelle degli altri stand (commessa p. 2) | Lo stesso. In più, con la classifica, solo la propria posizione (analisi §4.2 P3) |
| Rischi | Il conteggio dipende da quanto è diligente il personale: nel 2025 il 24% degli stand venduti (26 su 110) non ha dati, e il cliente conferma che lì lo scanner non è stato usato (analisi §4.2 P1; risposta C12 b). La biglietteria 2026 arriva a fine giornata, quindi un biglietto venduto in giornata può non essere ancora nel database (`2026-11-05-risposte-del-cliente-al-sal-1.md` §3, «Biglietteria 2026 a fine giornata») | Le visite contano solo chi usa la pagina, quindi bisogna misurare il tasso di adozione per non sottostimare gli stand. Un QR fisso si può fotografare e scansionare da casa, quindi servono il codice del giorno e l'ora del server. La visita è legata a un codice di biglietto, quindi serve l'informativa (analisi §4.2 P1) |
| Costo in ore | **11 ore**: M7 - T9 (6 h) e M7 - T7 (5 h), da `docs/task/README-STATO.md` | **25 ore**: le 11 della variante A più M7 - T11 (4 h), M7 - T12 (4 h) e M7 - T13 (2 h), da `README-STATO.md`. **ASSUNZIONE:** il piano dà 6 ore a M7 - T9 qualunque sia la variante, e nessun documento dice se la pagina del visitatore costa di più o di meno. Nel conteggio «14 ore» delle proposte non approvate (`2026-11-08-esito-sal1.md`) c'è anche M4 - T7 (4 h), che però riguarda gli sconti per rinnovo e più stand e non il passaporto: qui non la conto |
| Stato | Approvata dal cliente il 5/11 | Non approvata per questa edizione. Il cliente accetta che a fine progetto il passaporto venga presentato come proposta per il futuro, anche come prototipo (C13) |

## 4. Raccomandazione

**Variante A, il personale dello stand che scansiona il biglietto.** È quella che il cliente ha chiesto per questa edizione (C13: «restiamo sull'impostazione della commessa»). Funziona con il biglietto 2026 così com'è (C9) e costa 14 ore meno della B. Il suo rischio maggiore, cioè gli stand che non usano lo scanner, non si risolve con il codice. Si riduce mostrando allo staff gli stand senza visite (**ASSUNZIONE**: è un suggerimento per M7 - T6, nessun documento lo chiede).

## Scelta

**Scelta:** variante del personale (risposta del cliente, 5/11). Il personale dello stand scansiona il QR del biglietto del visitatore, oppure ne digita il codice. Il passaporto non si realizza per questa edizione. Confermata dal team il 16/11/2026.

## 5. Conseguenze

- **M7 - T7 (API visite e dati del portale).** `POST /api/visite` riceve `scansionato_da = stand` e non riceve `codice_giorno`. Fonti: `2026-11-05-risposte-del-cliente-al-sal-1.md` §4 «Schema e contratto», `2026-11-06-congelamento-contratto-api-v1.md` e la novità del 5/11 nella task M7 - T7.
  - Un biglietto venduto in giornata e non ancora nel database dà una visita accettata e segnata «da verificare». Fonte: `2026-11-05-risposte-del-cliente-al-sal-1.md` §3, «Biglietteria 2026 a fine giornata», dove è indicata come scelta del team; la conferma Firas entro il 24/11 (`2026-11-08-esito-sal1.md`).
  - Le visite si contano per tutti i biglietti, accrediti stampa compresi (N7). Il tasso di adesione al passaporto non serve (M7 - T7).
- **M7 - T9 (Pagina di scansione).** La pagina da telefono è dello staff dello stand. Legge il QR del biglietto e, se serve, accetta il codice digitato a mano. Non ha codice del giorno né timbri e non risponde al visitatore. Conferma «visita registrata» con l'ora del server (novità del 5/11 nella task M7 - T9).
- **M7 - T11, T12 e T13 (proposte passaporto).** Non si fanno: sono proposte non approvate il 5/11 e non contano nel carico (`2026-11-05-risposte-del-cliente-al-sal-1.md` §2, riga «Passaporto»; `README-STATO.md`). Se a fine progetto avanza tempo, si possono presentare come proposta per il futuro (C13). Il campo `codice_giorno` resta facoltativo nel contratto e non si usa.
- **Nessun modulo con email.** Né la pagina né l'API raccolgono email, nomi o altri contatti: le visite restano anonime (analisi §4.1 n. 12).

## 6. Cosa resta aperto

- **Come la pagina sa di quale stand si tratta.** `POST /api/visite` è senza login (`operazioni-api.md`, operazione 14) e richiede `codice_stand`. Nessun documento dice da dove la pagina dello staff prenda il codice dello stand. Lo decide M7 - T9, che deve anche correggere il passo 5: nella variante A si digita il codice del biglietto, non quello dello stand. **ASSUNZIONE:** non l'ho verificato con chi fa M7 - T9.
- **Il Family.** Ha un solo codice (C9), e il vincolo unico su biglietto, stand e giorno conta un Family come una sola visita per stand al giorno, anche se entrano quattro persone. Nessun documento dice se sia giusto. **ASSUNZIONE:** è una domanda per Firas, non una decisione di questa task.

## Fonti

- `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.1, §4.2 (P1, P3, P6), §4.3
- `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`
- `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`
- `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`
- `docs/decisioni/2026-11-08-esito-sal1.md` (C9, C12, C13, N7, D3)
- `docs/lavoro-svolto/M1/operazioni-api.md`, operazione 14 (`POST /api/visite`)
- `docs/task/README-STATO.md` e le task M7 - T7 e M7 - T9
