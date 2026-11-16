# Correzioni dopo la scelta sui contatti 2025

Proposta il 16/11/2026 da Vincenzo Angellotti a Firas Yousfi, dopo la scelta B di M2 - T15 (`docs/decisioni/2026-11-16-contatti-2025.md`). Non è una task. Non cambiano chi fa cosa, ore, date, dipendenze né «Cosa NON fare»: nelle task c'è solo un paragrafo «Novità del 16/11» nel «Contesto», e nei documenti di M1 una nota «Aggiornato il 16/11». Il testo vecchio non è stato cancellato.

## File toccati

| File | Perché |
|---|---|
| `docs/task/M2/M2-T12-adattatore-visite-agli-stand-2025.md` | Diceva «copia fedele», «1.666 nel pulito, 41 in quarantena» e migrazione `V009`. La Novità dice cosa vale ora: e-mail mai nel database, `grezzo.contatti_2025` e `pulito.contatto` creati con `V011`, 1.684 righe nel pulito (1.666 con `primo_contatto_in_fiera`) e 23 in quarantena |
| `docs/task/M2/M2-T13-viste-kpi-seconda-parte.md` | Diceva «contatto = visita» e «Non contare i contatti con email del 2025». La Novità dice: contatto = riga di `pulito.contatto`, costo per stand su 1.684 righe, 400,56 € sulle 1.666 persone come totale della fiera, costo per visita invariato |
| `docs/task/M6/M6-T3-report-picco-e-costo-per-contatto.md` | Il passo 4 diceva «una visita, non un'email» e «Cosa NON fare» diceva «Non usare i contatti con email del 2025». La Novità dice: contatto = riga di `pulito.contatto`, costo per stand su 1.684, 400,56 € come totale, costo per visita invariato |
| `docs/task/M2/M2-T16-rapporto-di-qualita-dei-dati.md` | Diceva che i contatti compaiono «solo se M2 - T15 li carica». La Novità dà i conteggi: 1.707 = 1.684 + 23 (9 Q-CON-02, 14 Q-CON-03), 18 righe Q-CON-04 segnate e non scartate, Q-CON-01 superata |
| `docs/task/M8/M8-T5-prova-di-isolamento-e-minori.md` | Il passo 6 cercava solo `contatti_stand_2025`. La Novità aggiunge `contatti_2025` e `contatto`, e chiede di controllare che non ci sia nessuna colonna `email` e che l'espositore non veda i contatti |
| `docs/lavoro-svolto/M1/regole-di-qualita.md` | Q-CON-01 diceva «IN ATTESA», Q-CON-02 e Q-CON-03 «Non va in quarantena», e la riga 285 «valgono solo se si carica». Una nota «Aggiornato il 16/11» sotto la tabella del §4 e sotto la riga 285 dice: Q-CON-01 superata, Q-CON-02 e Q-CON-03 in quarantena senza e-mail, Q-CON-04 nel pulito con `primo_contatto_in_fiera` |
| `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` | La riga 19 diceva «storico, nessun ruolo», la regola 9 «non è in nessuna tabella» e la riga 142 «M2 - T15 decide». Le note «Aggiornato il 16/11» dicono: `pulito.contatto` non è letto da nessuna operazione dell'API; i contatti escono solo aggregati per stand nelle viste `kpi` (Power BI); l'espositore non li vede; regola 9 superata, regola 6 invariata. Ricordano anche che la direzione non è un ruolo (PR #136) |
| `docs/decisioni/2026-11-16-correzioni-dopo-la-scelta-sui-contatti.md` | Questa nota |

## Non toccati, di proposito

- **Il database.** `V010` (`qualita.regola`, testo di Q-CON-01…04) non è toccata: la aggiorna M2 - T12 con la migrazione `V011`.
- **I documenti da non riscrivere.** `docs/decisioni/2026-11-06-*`, `docs/analisi/`, `docs/piano/` e `docs/task/README-STATO.md`.
- **Le task già spuntate.** Sono storico.
- **Le task aperte che non contraddicono la scelta.** M2 - T14, M2 - T17, M6 - T5 e M8 - T11.

## Da confermare con Firas

- **ASSUNZIONE:** se l'espositore deve vedere il numero di contatti del proprio stand nel portale. Oggi la risposta scritta è no (matrice, nota alla riga 19).
