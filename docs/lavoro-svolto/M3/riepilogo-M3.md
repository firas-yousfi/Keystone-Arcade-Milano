# M3 · Integrazione: riepilogo

Autore: Firas Yousfi (team Keystone) · 21/11/2026 · task M3 - T12

M3 ha collegato le app e i flussi al database: il contratto dell'API, un'API finta per provare, l'API vera, il connector per la Power Platform e la soluzione in Git. Delle task da M3 - T1 a M3 - T11 dieci sono spuntate in `docs/task/README-STATO.md`; M3 - T11 è consegnata ma non chiusa (limiti noti). Il 21/11 abbiamo ricontrollato: 250 test dell'API verdi, specifica valida, API finta 27 controlli su 27. I capitoli hanno la data della loro task: dove dicono altro, vale questa pagina.

**Fatto.**

- Contratto dell'API: specifica OpenAPI 2.0 con 12 operazioni, validata con uno strumento. Congelata il 6/11 (1.0.0, poi 1.1.0 con la percentuale delle maggiorazioni) e portata il 21/11 alla 1.2.0: l'utente che chiama è un parametro di ogni operazione e il contratto dice chi ha approvato uno sconto, il suo commento e fino a quando vale il preventivo (`specifica-openapi-2-0-12-operazioni.md`, `congelamento-contratto-api-v1.md`).
- API vera (Spring Boot 4.1.2, Java 25): 11 operazioni su 12 scritte e provate, mancano le presenze (M7 - T4). Il server calcola ogni importo dal database. Preventivo di controllo su `P1-A07` con sconto 10%: 34.116,00 € a listino, 30.704,40 € di imponibile. Sui 198 contratti storici gli 8 saldi senza data risultano in ritardo. Dodici preventivi, sei firme e sei pagamenti lanciati insieme: passa il primo, gli altri ricevono 409 (`api-commerciale-parte-1.md`, `api-commerciale-parte-2.md`).
- API finta online su Azure: 27 controlli e 12 difetti messi apposta che la prova scopre (`api-finta-in-https.md`).
- Connector «ARCADE Milano» con le 12 operazioni: provato sull'API finta (tutte e 12, il 17/11) e sull'API vera (le 9 commerciali, il 18/11), con gli errori 409, 422 e 403 (`connettore-prove.md`).
- Ambiente Developer comune e soluzione ARCADE (app e connector) nel repository in formato leggibile, con la procedura per esportarla (`ambiente-developer.md`, `procedura-soluzione-in-git.md`).

**Decisioni** (in `docs/decisioni/`): `2026-11-02-hosting-dell-api-e-del-database.md`, `2026-11-03-openapi-2-0-chi-la-scrive.md`, `2026-11-06-congelamento-contratto-api-v1.md`, `2026-11-10-preventivo-rifiutato-si-annulla.md`, `2026-11-16-regione-e-pubblicazione-dell-api-vera.md` e `2026-11-21-contratto-1-2-0.md`.

**Limiti noti.**

- M3 - T11 non è chiusa: mancano la prova che una piccola modifica all'app si veda in Git come tale (l'app è un file binario) e una nuova esportazione dopo il connector 1.2.0.
- L'API pubblicata su Azure è quella del 18/11, con le 9 operazioni commerciali. La 1.2.0, le anomalie e le visite si pubblicano il 23/11, le presenze il 25/11: fino ad allora il connector dà a tutti la stessa email. L'API finta pubblicata è ancora la 1.1.0.
- L'aliquota IVA (22%) è da confermare. L'ambiente Developer si sospende il 15/12: dove vive la soluzione dopo lo decide il team (M9 - T1).

**Cosa resta.** Chiudere M3 - T11, scrivere le presenze e gli ingressi (M7 - T4) e usare il connector nelle app e nei flussi (M4, M5). Congelamento delle funzioni il 27/11, presentazione finale il 4/12.
