# M9 - T8 · La selezione dello stand non si perde tornando dal rinnovo

Autore: Andrea Asselle · Squadra: BAD · Data: 5/12/2026

In M8 si era visto che, tornando alla Planimetria dopo il Rinnovo, lo stand scelto non c'era più. Il difetto è riprodotto, la causa è trovata e la correzione è provata e pubblicata. Il documento dice come rifarlo, cosa ho fatto, come l'ho provato, cosa ho deciso e cosa resta aperto.

## Come rifare il difetto

Con l'app aperta in anteprima e il ruolo di prova **commerciale**:

1. In **Planimetria** (vista 2D) clicca su uno stand libero, per esempio `P1-A10`. A destra compare il suo dettaglio.
2. Dal menu a sinistra vai in **Rinnovi**.
3. Dal menu a sinistra torna in **Planimetria**.

**Prima della correzione:** il pannello a destra è vuoto, come se non si fosse scelto nessuno stand. **Dopo:** mostra ancora `P1-A10`.

## Cosa ho fatto

- **Causa.** In `PlanimetriaScreen`, la formula che parte a ogni apertura della schermata (`OnVisible`) finiva con `UpdateContext({standScelto: Blank()})`: azzerava la scelta ogni volta che si entrava. Non dipende dal Rinnovo. Per come è scritta la formula succede a ogni rientro in Planimetria da qualunque altra schermata, ma l'ho provato solo dal Rinnovo.
- **Correzione.** Ora la formula, dopo aver ricaricato l'elenco degli stand, rilegge lo stand scelto da quell'elenco: `If(IsBlank(standScelto), Blank(), LookUp(colStand, codice_stand = standScelto.codice_stand))`. La scelta resta, e lo stato dello stand (libero, in preventivo, venduto) è quello aggiornato. Se lo stand non c'è più nell'elenco, il pannello è vuoto.
- **«Nuovo preventivo».** Il pulsante nella schermata Preventivi ora porta in Planimetria con la scelta svuotata (`Navigate(PlanimetriaScreen, ScreenTransition.Cover, {standScelto: Blank()})`). Prima il pannello ripartiva vuoto per l'azzeramento in `OnVisible`, che adesso non c'è più: senza questa riga, dopo «Nuovo preventivo» sarebbe rimasto lo stand appena venduto.
- **Due ritocchi trovati nella prova, nella schermata Preventivi del rinnovo.** Non dipendono dalla correzione: c'erano già. Nel preventivo di rinnovo la barra in alto diceva «Edizione 2026» mentre il preventivo è del 2027, e la pillola «Edizione 2027 · rinnovo» era troppo stretta e il testo veniva tagliato. Ora la barra segue l'edizione del preventivo (`EdizionePreventivo`, 2027 nel rinnovo) e la pillola è larga 300 con il testo di 280, senza andare a capo.
- **Pubblicazione.** L'app è stata pubblicata il 5/12, **una volta sola**, insieme alle correzioni di M9 - T5 (`docs/lavoro-svolto/M9/correzioni-app-e-flusso.md`).
- **Documenti.** Aggiornati i paragrafi di `docs/lavoro-svolto/M8/riconciliazione-numeri.md` (§8 e §9.3) che descrivevano il difetto.

## Come l'ho provato

Dall'app in anteprima, con il ruolo di prova commerciale.

| Prova | Esito |
|---|---|
| Passi sopra, **prima** della correzione | **Difetto riprodotto:** il pannello è vuoto |
| Gli stessi passi, **dopo**, vista 2D | resta `P1-A10` |
| Vista 3D: filtro P1, clic su `P1-A10`, Rinnovi, Planimetria | il pannello mostra ancora `P1-A10`; entrando in P1 lo stand è evidenziato nella vista 3D. La vista riparte dalla panoramica con il filtro «Tutti» (vedi «Cosa resta aperto») |
| Rinnovo di `ESP9001`: **Rinnova** | si apre Preventivi con lo stand del 2027 (`P1-Z91`), l'espositore `ESP9001`, la barra «Edizione 2027» e la pillola «Edizione 2027 · rinnovo» su una riga, senza taglio. Non ho creato il preventivo di rinnovo |
| «Nuovo preventivo» dopo aver creato un preventivo su `P1-A10` | in Planimetria il pannello è **vuoto** |

Il preventivo di prova di «Nuovo preventivo» era `C2026-9006`, creato su `P1-A10`. L'ho tolto con la sequenza di `docs/lavoro-svolto/M4/contratto.md` da Cloud Shell: prima ho contato le righe (0 pagamenti, 2 righe, 1 contratto), poi `DELETE` in una transazione e `COMMIT`. Dopo, nel 2026 restano `C2026-9001`, `C2026-9002` e `C2026-9005`.

Dopo il salvataggio ho chiuso e riaperto lo studio e riletto l'app: i file sono identici a quelli provati. App Checker dà 6 avvisi (le sei raccolte lette e mai aggiornate, già presenti) e accessibilità 2 (la penna della firma, già presente): nessuno nuovo.

## Cosa ho deciso

- **Rileggere la scelta invece di azzerarla**, così non resta uno stato vecchio dello stand dopo un preventivo.
- **Il pulsante «Nuovo preventivo» riparte da vuoto, «Cambia stand dalla planimetria» e «Scegli dalla planimetria» no:** per come è scritta la formula, in quei due casi lo stand scelto prima resta nel pannello, che è un comportamento naturale, e non l'ho cambiato (non l'ho provato).
- **Non ho toccato la vista 3D:** il filtro del padiglione e lo zoom non fanno parte della scelta dello stand.
- **I due ritocchi del rinnovo li ho fatti qui** perché stanno nella schermata che pubblicavo comunque, e sono solo di aspetto: nessuna regola del rinnovo né la prelazione è cambiata.
- **La larghezza della pillola va misurata, non stimata.** La prima correzione era troppo stretta (220 per un testo che ne chiede circa 250): l'ho ricalcolata dallo screenshot e l'ho provata.

## Cosa resta aperto

1. **Vista 3D.** Tornando in Planimetria, la vista 3D riparte dalla panoramica con il filtro «Tutti», anche se il padiglione era P1. Lo stand scelto resta (pannello e evidenziazione), ma l'inquadratura no. Non l'ho toccato: è un limite noto.
2. **Altri percorsi non provati.** Ho provato il ritorno dal Rinnovo e il pulsante «Nuovo preventivo» di Preventivi. Il codice è lo stesso per le altre schermate del menu e per i pulsanti «Cambia stand dalla planimetria» e «Scegli dalla planimetria», ma non li ho provati uno per uno.
3. **Il rinnovo non è stato portato fino a «Crea preventivo».** Ho controllato che si apra e che mostri lo stand e l'edizione giusti. Non ho creato nessun contratto 2027.
4. **Avviso ad Andrea Comin.** Lo avviso il 5/12, dopo la pubblicazione, perché esporti la soluzione (M9 - T2); aggiorno anche il punto 1 di «Cosa resta aperto» di `correzioni-app-e-flusso.md`.
5. **`C2026-9005`** (`P1-A07`, sconto 10%, «da firmare») resta nel database: è il caso di controllo della demo del SAL e decide Firas (vedi `correzioni-app-e-flusso.md`). *(Aggiornato il 7/12: tolto col sì di Firas, vedi `pulizia-e-prova-di-controllo-7-12.md`.)*
