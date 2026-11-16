Autore: Vincenzo Angellotti (BID) · scritta il 16/11/2026 · ramo `m7-t2-decisione-variante-della-pagina-di-scansione`

# M7 - T2 · Decisione: variante della pagina di scansione

La nota di decisione è `docs/decisioni/2026-11-16-variante-pagina-di-scansione.md`. Contiene le due varianti con costi e rischi, la raccomandazione, la riga «Scelta:», le conseguenze e le fonti. Qui sotto c'è lo storico della task.

## Cosa ho fatto

- Ho controllato che M1 - T10 (esito del SAL 1) fosse spuntata in `docs/task/README-STATO.md`: lo è, fatta l'8/11.
- Ho letto i documenti indicati dalla task:
  - l'analisi §4.1, §4.2 (P1 e P6) e §4.3;
  - le risposte del cliente del 5/11 (`2026-11-05-risposte-del-cliente-al-sal-1.md`);
  - l'esito del SAL 1 (`2026-11-08-esito-sal1.md`: C9, C12, C13, N7 e D3);
  - l'operazione 14 `POST /api/visite` in `docs/lavoro-svolto/M1/operazioni-api.md`.
- Ho letto anche le task M7 - T7 e M7 - T9, che dipendono da questa, e la nota sul congelamento del contratto API del 6/11.
- Ho scritto le due varianti, il personale che scansiona il biglietto (A) e il passaporto del visitatore (B). Per ognuna ho indicato chi scansiona, cosa serve, cosa vede chi scansiona e cosa vede l'espositore, i rischi e il costo in ore.
- Ho scritto cosa resta uguale (chiamata, tabella, ora del server, visite anonime) e cosa cambia, e ho registrato la scelta già fatta dal cliente il 5/11.
- Ho spuntato M7 - T2 in `README-STATO.md`.

## Come l'ho provato

- Non c'è codice. Ho controllato ogni affermazione della nota contro il documento che cita: ogni riga dice la sua fonte, e quello che non viene da un documento è segnato ASSUNZIONE.
- Le ore vengono da `README-STATO.md`: M7 - T7 5 h, T9 6 h, T11 4 h, T12 4 h, T13 2 h. Quanto costi M7 - T9 nelle due varianti è un'ASSUNZIONE, perché il piano le dà 6 ore in ogni caso.
- Comando della task:

  ```
  $ grep -n 'Scelta:' docs/decisioni/*variante-pagina-di-scansione.md
  docs/decisioni/2026-11-16-variante-pagina-di-scansione.md:37:**Scelta:** variante del personale (risposta del cliente, 5/11). Il personale dello stand scansiona il QR del biglietto del visitatore, oppure ne digita il codice. Il passaporto non si realizza per questa edizione. Confermata dal team il 16/11/2026.
  ```

  La riga ha il testo, la fonte e la data.
- Ho cercato «email» e «modulo» nella nota: compaiono solo per dire che non ci sono.

## Cosa ho deciso

- **Variante del personale** (risposta del cliente, 5/11): il personale dello stand scansiona il QR del biglietto del visitatore, oppure ne digita il codice stampato in chiaro. La scelta non è mia: l'ha fatta il cliente (C13) e il team l'ha confermata il 16/11/2026. La nota ne scrive le conseguenze:
  - M7 - T7: `scansionato_da = stand` e visita «da verificare» per un biglietto venduto in giornata;
  - M7 - T9: pagina dello staff, senza timbri né codice del giorno;
  - M7 - T11, T12 e T13: non si fanno.
- Le visite restano anonime: nessun modulo con email.

## Cosa resta aperto

- **Da dove la pagina dello staff prende il codice dello stand**, visto che `POST /api/visite` non ha login. Lo decide M7 - T9, che deve anche correggere il suo passo 5 (nella variante del personale si digita il codice del biglietto, non quello dello stand).
- **Il Family**, che ha un solo codice: con il vincolo unico su biglietto, stand e giorno vale una visita per stand al giorno. È una domanda per Firas.
- **La visita «da verificare»** per i biglietti venduti in giornata è una scelta del team: la conferma Firas entro il 24/11 (`2026-11-08-esito-sal1.md`).
- **Il passaporto come proposta per il futuro**, se a fine progetto avanza tempo (C13).
