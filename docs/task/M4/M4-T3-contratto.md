# M4 - T3 · Contratto

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | giovedì 12/11 |
| **Ramo** | `m4-t3-contratto` |
| **Dipende da** | M3 - T9, M4 - T2 |
| **Sblocca** | M4 - T4, M4 - T5, M6 - T4, M8 - T6 |

## Obiettivo

Costruire la schermata del contratto: firma con data e stato dello stand. Firmare il primo contratto 2026 per il SAL 2 del 13/11.

## Contesto

- Il contratto è la firma di un preventivo (analisi §8.2). Il preventivo non ha un'approvazione a sé; con sconto oltre il 10% deve essere approvato prima della firma (M5 - T1).
- Chi chiude la vendita è un campo del contratto: lo scrive l'API dall'email dell'utente (analisi §4.1 n. 9). Nella risposta `chiusore` è quell'email, in testo; nei contratti storici è vuoto.
- Al SAL 2 (venerdì 13/11) serve «un contratto 2026 venduto»: questa task lo produce. L'API vera arriva l'11/11 (M3 - T9) e il connector definitivo il 12/11 (M3 - T10): organizza la prova per il 12/11.
- **Piano B per il SAL 2 (aggiunta del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Se l'API vera di M3 - T9 non è pronta l'11/11, per il SAL 2 (13/11) il contratto 2026 si vende sull'API finta (M3 - T6), a cui il connector (M3 - T7) è già collegato: lo si dichiara al cliente e M3 - T10 sposta il connector sull'API vera appena c'è.
- Per il 2026 c'è solo il listino: lo stand da vendere è uno qualsiasi dei 130 (tutti liberi nel 2026).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Un preventivo scaduto (30 giorni dalla creazione) non si può firmare: l'API risponde `409` «Preventivo scaduto» e l'app mostra il messaggio. La disdetta di un contratto firmato è fuori dalla prima versione.
- **Novità del 10/11 per Andrea Asselle (API di M3 - T9, `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`).** `GET /api/contratti` mostra come `annullato` i preventivi rifiutati dal direttore commerciale; la bozza non compare mai nell'elenco. Il commento dell'approvatore sta nel database ma la specifica 1.1.0 non ha un campo per leggerlo: l'app non può mostrarlo. Un preventivo scaduto resta `in approvazione` o `da firmare` nell'elenco finché non si prova ad approvarlo o firmarlo: l'approvazione e la firma rispondono `409` «Preventivo scaduto» (come nella Novità del 5/11).

- **Novità del 21/11 per Andrea Asselle (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** (1) Ogni operazione del connector ha il parametro `X-Utente-Email`: l'app passa l'email di chi la usa (`User().Email`) e `firmaContratto` la scrive come `chiusore`. Il criterio con l'email fissa lo toglie Andrea Comin (M3 - T10): finché non l'ha fatto il parametro non cambia niente. (2) Il commento dell'approvatore **si può mostrare**: `Contratto` ha `approvato_da` e `commento_approvazione` (la «Novità del 10/11» diceva di no). (3) Per ogni preventivo non firmato `GET /api/contratti` dà `valido_fino_al`, anche se la data è passata: l'app lo riconosce scaduto senza provare ad approvarlo o firmarlo (resta il `409` «Preventivo scaduto»). (4) I contratti di prova di M4 - T2 (`C2026-0001`, `-0002`, `-0003` e quello su `P1-A08`) si cancellano dal database condiviso (lo fa Andrea Asselle da Cloud Shell: Firas lo ha deciso il 21/11). `P1-A07` è lo stand del preventivo di controllo della demo e deve restare libero: per provare la firma crea un preventivo su un altro stand e cancellalo a fine prova.

## Input

| Cosa | Dove |
|---|---|
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5): `firmaContratto` |
| Preventivo | `docs/lavoro-svolto/M4/preventivo.md` (M4 - T2) |
| Processo | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1) |

## Cosa produrre

- La schermata «Contratti» con elenco, dettaglio e pulsante «Firma».
- Un contratto 2026 firmato per il SAL 2.
- `docs/lavoro-svolto/M4/contratto.md`: come si firma, cosa succede allo stand, immagini.

## Passi

1. Crea il ramo `m4-t3-contratto` da `origin/main` e spingilo.
2. Schermata dei contratti: elenco con stand, espositore, edizione, imponibile, stato (i sei dell'API: `in approvazione`, `da firmare`, `firmato`, `acconto pagato`, `saldato`, `annullato`).
3. Dettaglio con pulsante «Firma» visibile solo agli utenti che possono firmare (utente commerciale e amministratore).
4. La firma chiama `firmaContratto`; dopo la firma lo stand risulta venduto nella planimetria e il contratto riporta data e chi ha chiuso la vendita.
5. Prova con un preventivo sullo stesso stand del controllo di M4 - T2 (`P1-A07`, arredo base, allaccio 6 kW) ma con **sconto 5%**: totale a listino 34.116,00 €, imponibile 32.410,20 €, e firmalo. Con uno sconto del 15% (imponibile 28.998,60 €) il preventivo nasce «in approvazione» e non si può firmare finché non c'è l'approvazione di M5 - T1 (13/11, dopo questa task); quello di controllo al 10% non richiede approvazione e si può firmare. Controlla che un secondo preventivo sullo stesso stand sia rifiutato.
6. Scrivi `docs/lavoro-svolto/M4/contratto.md`. Commit, push e pull request.

## Fatto quando

- Esiste almeno un contratto 2026 firmato, con data e chiusore, su un preventivo con sconto fino al 10% (oltre il 10% la firma aspetta l'approvazione di M5 - T1).
- Il preventivo con sconto 15% resta «in approvazione» e la firma è rifiutata.
- Dopo la firma lo stand risulta venduto nella planimetria del 2026.
- Un utente senza il ruolo giusto non vede il pulsante «Firma» e l'API rifiuta la chiamata (403).
- Il contratto firmato si vede nell'elenco e nel dettaglio.
- Il file `docs/lavoro-svolto/M4/contratto.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** firma il preventivo con sconto 5% (quello al 15% è «in approvazione» e la firma deve essere rifiutata); riapri la planimetria e controlla che lo stand sia venduto; prova con un utente senza ruolo.

## Cosa NON fare

- Non firmare contratti con dati personali veri.
- Non permettere la firma di un preventivo in approvazione.
- Non modificare un contratto già firmato dall'app.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m4-t3-contratto`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Un contratto 2026 si firma dall'app e lo stand risulta venduto`
- **Pull request:** titolo `M4 - T3 Contratto`. Nel testo scrivi il contratto firmato per il SAL 2 (codice, non nomi) e come hai provato i ruoli.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T3** …` e aggiungi in fondo alla riga `· fatto il 12/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
