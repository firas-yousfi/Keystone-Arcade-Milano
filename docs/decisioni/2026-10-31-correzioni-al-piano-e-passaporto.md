# Correzioni al piano, data limite delle vendite e passaporto ARCADE

Deciso il 31/10/2026 da Firas Yousfi. Parte dal documento di Vincenzo «Correzioni al piano e raccolta visite» (31/10) e dalla segnalazione fatta scrivendo M1 - T1: nessuna domanda al cliente chiede se c'è una data oltre la quale non si vendono più stand.

Stato: `[DECISO]` le modifiche al piano e alle task. `[DA CONFERMARE]` con il cliente, al SAL 1 del 6/11, il passaporto e la regola sui pagamenti. `[DA CONFERMARE]` con il docente la lettura dell'art. 6 del DPR 430/2001.

## 1. Le sei correzioni del documento, verificate

Le cifre sono state ricontrollate su `docs/task/README-STATO.md`, sui file delle task e con un calcolo del carico: capacità del piano (BID 12 ore a settimana fino al 27/11, poi 8; BAD 8) contro le ore dovute entro la fine di ogni settimana, sommando le ore non usate prima.

| # | Esito | Cosa si è fatto |
|---|---|---|
| 1 SAL 2 senza margine | Vera: M2-T9 (11/11) → M3-T9 (12/11) → M3-T10 e M4-T3 (12/11), e il SAL 2 è il 13/11 | M2-T8 al 9/11, M2-T9 al 10/11, M3-T9 all'11/11. Piano B scritto in M3-T9, M3-T10 e M4-T3: se l'API vera non è pronta, il contratto del SAL 2 si vende sull'API finta |
| 2 Asselle oltre la capacità | Vera (46 h), ma spostare le task di dicembre non bastava: il buco è nelle prime quattro settimane | M1-T10, M8-T1, M8-T2 e M8-T10 (8 h) a Babacar |
| 3 Vincenzo a picchi | Vera (7, 16 e 20 ore) | M7-T4 al 23/11, M7-T5 al 30/11 |
| 4 Consegne il giorno del congelamento | Vera | M7-T9 e M7-T10 al 25/11, M7-T6 al 26/11. Le proposte M7-T11 e M7-T12 al 26/11, non al 20/11 come nel documento: dipendono da M7-T9 |
| 5 Ordine invertito in M1 | **Non vera**: M1-T7 dipende da M1-T2, perché dopo la scelta aggiorna le schede dei KPI | L'ordine resta. Il problema vero era Albert, con 12 ore dovute in tre giorni su 8: M1-T6 (4 h) passa a Firas |
| 6 P1 e account | Vera: M7-T11 legava i punti a un account e nessuna task lo crea | Il passaporto (sezione 4) |

Le tre cose mancanti:

- **Visite nel simulatore:** vero. M7-T5 le rimanda (+2 h, ora 9 h).
- **Tecnologia delle pagine web:** è già assegnata. La sceglie Firas in M7 - T3 e vale per T6, T9 e T10; le pagine stanno nell'applicazione Spring Boot dell'API. Nessuna task nuova.
- **Dati di prova per la demo:** in parte coperti (M8 - T6, passo 2). Nuova task M8 - T11 (Alessio, 2 h): da lei dipendono M8 - T6, T7 e T8.

Il SAL 1 nell'analisi del 28/10 è ancora scritto al 30/10. L'analisi non si riscrive: questa nota è l'aggiornamento. Il SAL 1 è venerdì 6/11.

## 2. Cosa il documento non vedeva

- **M7-T4 (17/11) dipendeva da M2-T13 (20/11).** La task lo segnalava ma non lo risolveva. Ora M7-T4 è al 23/11.
- **Il carico non era fattibile per cinque persone su sette,** non due. Il margine peggiore (capacità accumulata meno ore dovute) è passato da −7 (Vincenzo) e −6 (Albert, Asselle, Comin) a −4 (Comin, 9/11), −3 (Asselle), −2 (Albert, Asselle) e −1 (Alessio, Firas). Vincenzo ora è sempre in positivo.
- **Resta un rischio:** nelle settimane del 2/11 e del 9/11 il BAD ha 68 ore dovute su 64, e la catena del SAL 2 pesa su Andrea Comin. Il piano B esiste per questo.
- M9-T1 (decisione su dove vive la soluzione) passa dal 13/11 al 20/11 per alleggerire Comin: serve a M9-T2 solo l'11/12.

## 3. Data limite delle vendite e pagamenti dopo il saldo (estensione di C8)

Dai fogli `Contratti` del 2024 e 2025:

- In tutti i 198 contratti l'acconto scade 15 giorni dopo la firma, e il saldo 30 giorni prima dell'apertura.
- Nel 2024 l'ultima firma è del 31/10, 20 giorni prima della scadenza del saldo (20/11). Nel 2025 è del 6/11, 13 giorni prima (19/11).
- Un solo contratto ha l'acconto che scade dopo il saldo: `C2025-0120` (firma 6/11, acconto 21/11, saldo 19/11, acconto pagato il 16/11, saldo pagato il 22/11). Nessuna regola di qualità lo segnalava: non è l'anomalia «acconto pagato dopo il saldo» (2 casi).
- Nel 2026, con apertura il 18/12 (C3, da confermare), il saldo scade il 18/11. Chi firma dal 4/11 ha l'acconto dopo il saldo. Il contratto del SAL 2 (13/11) lo ha il 28/11.

**Decisione:** a C8 si aggiungono due frasi: «C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?». Il numero delle domande al cliente non cambia. Regola provvisoria, **IN ATTESA (C8)**: la scadenza dell'acconto è firma + 15 giorni ma mai dopo quella del saldo; dopo una data limite delle vendite, parametro dell'edizione (proposta 5/11, come nel 2025), non si firma più (409 «vendite chiuse»). Nello schema: `data_limite_vendite` nell'edizione e nessun vincolo che ordini le due scadenze dei pagamenti.

Task toccate: M1-T1, M1-T4, M1-T5, M1-T8, M1-T10, M2-T1, M2-T2, M2-T3, M2-T9, M3-T9, M4-T4, M5-T2.

## 4. Il passaporto ARCADE

Ogni stand espone un QR; il visitatore lo inquadra, si identifica con il **codice del biglietto** (senza account e senza dati nuovi) e ogni stand visitato vale un timbro. Il server controlla che il biglietto esista, sia entrato ai tornelli quel giorno e non abbia già un timbro di quello stand. Lo sconto sul biglietto 2027 è a scalini (proposta 5%, 10%, 15%, percentuali del cliente). Sostituisce P1, P2 e P6; resta la classifica per classe (P3). Se il cliente non approva, resta la variante del personale che scansiona il biglietto, con lo stesso `POST /api/visite`.

Verificato sui dati 2025: le 55.736 letture OK ai tornelli hanno tutte il codice in biglietteria. Il 26,5% dei biglietti usa già un codice sconto, ma solo l'8,7% è `EARLY10` (gli altri sono `SCUOLA` e `STUDENTI`). Il 36% ha un titolare sotto i 18 anni.

Task toccate: M7-T2, T5, T7, T9, T11, T12 (riscritte), **M7-T13** (nuova: codici sconto 2027, proposta), M2-T14, M8-T5, M1-T5 (le chiamate diventano 14), M1-T6, M1-T8 (testo di C9, C13, D7 e D8), M1-T9, M7-T14 (la raccolta) e M8-T3.

Limiti da dichiarare:

- **Lettura legale non confermata.** Il documento di Vincenzo legge l'art. 6 come esclusione dalle manifestazioni a premio. Dalle fonti secondarie la lettera c-bis riguarda buoni dati a fronte di una spesa e usabili per una spesa successiva: il nostro sconto dipende dalle visite, non da un nuovo acquisto. Non è un parere legale e il testo vigente non è stato letto. D8 lo chiede al docente; M7-T12 non costruisce lo sconto prima della risposta.
- **Family:** un biglietto per quattro persone (2.901 biglietti, il 6,8%) ha un solo passaporto.
- **Biglietti gratuiti e accrediti** (2.414 under 8 e 290 accrediti stampa nel 2025): se ricevono lo sconto è da decidere con il cliente. Non è ancora in C13.
- **Le visite contano solo chi partecipa:** va mostrato il tasso di adesione accanto ai conteggi.

## 5. Cosa resta da fare

- **GitHub** (dopo l'unione): assegnatari di M1-T6 (Firas), M1-T10, M8-T1, M8-T2 e M8-T10 (Babacar); colonna Scadenza di 16 task; titoli di M7-T11 e M7-T12; issue nuove M7-T13 (con la label `proposta`) e M8-T11; testo «Chi:» nel corpo delle issue.
- **Mockup** (HTML e PowerPoint): lo aggiorna Firas in M1 - T9.
- **Avvisare il team** delle persone e delle date cambiate.

## 6. L'ordine dei codici (aggiornato il 31/10)

Le due task nuove erano nate dopo le raccolte e avevano i codici in coda: M7 - T14 e M8 - T12. Su richiesta di Firas i codici sono stati scambiati, così in ogni macrotask la raccolta resta l'ultima task:

| Macrotask | Prima | Ora |
|---|---|---|
| M7 | T13 Raccolta M7, T14 Proposta passaporto: codici sconto 2027 | **T13** Proposta passaporto: codici sconto 2027, **T14** Raccolta M7 |
| M8 | T11 Raccolta M8, T12 Dati di prova per la demo | **T11** Dati di prova per la demo, **T12** Raccolta M8 |

Persone, ore e date non cambiano. Le due raccolte ora dipendono anche dalla task nuova, e quella di M8 aspetta `dati-di-prova.md`. Il piano del 29/10 (`docs/piano/2026-10-29-piano-task-ore-e-scadenze.md`) elenca ancora i vecchi codici delle raccolte: è memoria e non si riscrive. Su GitHub lo scambio lo porta lo script che allinea le issue (titoli, testi, etichette, assegnatari e scadenze si scambiano fra le due issue di ogni coppia).
