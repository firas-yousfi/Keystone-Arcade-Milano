Autore: Vincenzo Angellotti (BID) · scritta il 16/11/2026 · ramo `m2-t15-decisione-contatti-2025`

# M2 - T15 · Decisione: contatti 2025, caricarli o no

La nota di decisione è `docs/decisioni/2026-11-16-contatti-2025.md`. Contiene le tre opzioni, i conteggi, la raccomandazione, la riga «Scelta:» compilata dal team, le conseguenze e i punti decisi da Firas. Qui sotto c'è lo storico della task.

## Cosa ho fatto

- Ho controllato le dipendenze: M1 - T3 (matrice) è spuntata il 3/11, M1 - T4 (regole di qualità) il 2/11.
- Ho letto:
  - la task;
  - le decisioni del 5/11 (risposte del cliente) e del 6/11 (contatti in M2 - T12; congelamento dello schema);
  - l'analisi §4.1 n. 12 e 13, §7 e §9.3;
  - la matrice ruolo × dato (riga 19, regole 6, 7 e 9);
  - le regole Q-CON-01…04;
  - le migrazioni che riguardano i contatti (`V002`, `V004`, `V007`, `V010`);
  - le task che dipendono da questa: M2 - T12, T13, T16 e M6 - T3.
- Ho contato le anomalie in sola lettura (vedi sotto).
- Ho scritto le tre opzioni A, B e C. Per ognuna: cosa serve, pro, contro, rischio per i dati personali, cosa si perde.
- Ho scritto la raccomandazione (B) e ho segnalato la contraddizione fra «Cosa NON fare» e la novità del 5/11: vale la novità. La task non l'ho cambiata.
- Ho portato a Firas tre punti aperti, ognuno con una mia proposta: schema, KPI per stand, e-mail nel grezzo. Il 16/11 il team e Firas hanno deciso. Ho scritto nella nota la «Scelta», i tre punti decisi e le conseguenze.
- Ho spuntato M2 - T15 in `README-STATO.md`.

## Come l'ho provato

- **Conteggi.** Uno script Python fuori dal repository legge `dati/originali/contatti_stand_2025.csv` con la libreria standard e stampa solo numeri: nessuna e-mail e nessuna riga è uscita, né in chat né nei documenti.
  - 1.707 righe;
  - 9 senza consenso;
  - 14 nella fascia 14–17, tutte con e-mail;
  - 19 indirizzi ripetuti in 38 righe;
  - nessuna riga sia senza consenso sia 14–17;
  - 1.684 righe utilizzabili e 1.666 persone;
  - le 18 righe in più sono tutte su stand diversi, senza istanti uguali.

  I numeri coincidono con l'analisi §9.3, con Q-CON-04 e con le note del 5/11 e del 6/11.
- **Calcoli.** Il costo per contatto totale: 667.336 € / 1.666 = 400,56 €. Sulle 1.684 righe sarebbe 396,28 €, che serve solo come confronto.
- **File del cliente.** Dopo i conteggi, `git status` su `dati/` è pulito: il file non è cambiato.
- **Contenuto della nota.** Ho cercato «@» nella nota: zero risultati, nessun indirizzo (in questo file compare solo in questa frase).
- **Comando della task.**

  ```
  $ grep -n 'Scelta:' docs/decisioni/*contatti-2025.md
  docs/decisioni/2026-11-16-contatti-2025.md:52:**Scelta:** B. L'email non entra mai nel database: il grezzo copia il file senza la colonna email (l'originale resta in dati/originali/), l'adattatore la usa solo in memoria per segnare primo_contatto_in_fiera (sì/no). Minori 14–17 e senza consenso in quarantena, senza email. Costo per contatto per stand su 1.684 righe utilizzabili; 1.666 sono le persone diverse in fiera. (team e Firas, 16/11/2026)
  ```

  La riga ha la lettera, il testo e la data.

## Cosa ho deciso

Ho raccomandato B. Il team e Firas hanno scelto **B** il 16/11/2026:

- l'e-mail non entra mai nel database: il grezzo copia il file senza la colonna `email`, e la copia fedele intera resta in `dati/originali/`;
- l'adattatore usa l'e-mail solo in memoria, per segnare `primo_contatto_in_fiera`;
- i 14–17 e i contatti senza consenso vanno in quarantena, senza e-mail;
- il costo per contatto per stand si calcola sulle 1.684 righe utilizzabili, mentre 1.666 sono le persone diverse in fiera, cioè il totale.

Firas ha approvato la migrazione `V011` (`grezzo.contatti_2025` senza e-mail, `pulito.contatto` con `primo_contatto_in_fiera`, niente impronta). La fa M2 - T12 (Vincenzo).

## Cosa resta aperto

Segnalati a Firas, da correggere:

- **M2 - T13 e M6 - T3 dicono «non usare i contatti».** È la frase «Non contare / Non usare i contatti con email del 2025», più il passo 4 di M6 - T3, «una visita, non un'email». Vanno contro la novità del 5/11 e contro questa scelta.
- **Q-CON-02 e Q-CON-03 dicono «Non va in quarantena».** Lo dicono le regole di qualità e `qualita.regola` (`V010`), mentre le righe senza consenso e dei 14–17 vanno in quarantena.
- **I conteggi di M2 - T12 non tornano con la scelta.** Il «Fatto quando» di M2 - T12 e la nota del 6/11 dicono «1.666 nel pulito, 41 in quarantena». Con questa scelta sono 1.684 nel pulito (1.666 con `primo_contatto_in_fiera` sì) e 23 in quarantena.

Altri punti:

- **La definizione di «utilizzabile»**, che deve confermare il cliente.
- **Le ore di M2 - T12** (3 h) con i contatti e la `V011` in più: se non bastano, lo dico a Firas.
