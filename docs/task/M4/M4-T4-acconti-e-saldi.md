# M4 - T4 · Acconti e saldi

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m4-t4-acconti-e-saldi` |
| **Dipende da** | M1 - T10, M3 - T10, M4 - T3 |
| **Sblocca** | M5 - T2, M8 - T6 |

## Da fare per prima (nota del 21/11)

**Per Andrea Asselle.** Questa è la tua prima task aperta. Prima di cominciare, e perché altri aspettano, quattro cose (decisioni di Firas del 21/11, `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`):

- [x] **Entro lunedì 23/11: M5 - T1 nell'ambiente `ARCADE-dev`** (fatto il 21/11 sera e il 22/11: `docs/lavoro-svolto/M4/controllo-flusso-approvazione-sconti.md`). In Git non c'è niente (nessun ramo, il documento è vuoto, la soluzione esportata il 19/11 non ha flussi), ma la casella di M5 - T1 è spuntata. In Power Automate, Soluzioni → ARCADE → Flussi cloud, guarda se c'è il flusso di approvazione sconti di Babacar: di chi è, quando è stato modificato, se è acceso, quante esecuzioni riuscite e fallite, come parte, a chi manda l'approvazione, quale email passa a `registraEsitoApprovazione` (deve essere un amministratore: `demo.approvatore@esempio.test`), se passa il commento e cosa fa dopo un rifiuto. `C2026-0002` non c'è più (cancellato il 21/11 sera con gli altri contratti di prova): per provarlo crea con `demo.commerciale@esempio.test` un preventivo con sconto 15% su uno stand che non sia `P1-A07` (resta in approvazione) e guarda se il flusso lo approva o lo rifiuta. Guarda anche se ci sono flussi per M5 - T2, T3 e T4. Scrivi l'esito in due righe a Firas e a Babacar; se il flusso c'è, avvisa Andrea Comin per esportarlo in Git (M3 - T11).
- [x] **Dopo il merge della pull request con V018: la migrazione sul database di Azure** (fatta il 21/11 sera: `docs/lavoro-svolto/M4/acconti-e-saldi.md`, «V018 sul database di Azure»; Alessio la ricontrolla il 24/11, nota del 23/11 in M8 - T8). Da Cloud Shell, come per V011: applica `db/migrazioni/V018__kpi_solo_contratti_firmati.sql` (ricrea `kpi.saturazione` e `kpi.ricavo_per_mq`, stesse colonne, conta solo i contratti firmati) e controlla con `ruolo_analisi` che i valori storici non siano cambiati: saturazione 66,1% e 70,8%, ricavo per m² 159,15 € e 170,79 €. Scrivi data ed esito nel documento di questa task.
- **Spostato in M8 - T6 il 26/11 (non si fa da qui). I contratti di prova 2026.** I quattro che c'erano (da `C2026-0001` a `C2026-0004`) li hai cancellati tu la sera del 21/11: i contratti 2026 sono zero e `P1-A07` è libero. Per provare i pagamenti di questa task crea un preventivo con `demo.commerciale@esempio.test` su uno stand che non sia `P1-A07`, firmalo e registra acconto e saldo; a fine prova toglilo con la stessa sequenza (due `SELECT` di controllo, poi in una transazione pagamenti, righe e contratto: `docs/lavoro-svolto/M4/contratto.md`, «Aggiornamento del 21/11 (sera)»). Entro il 1/12 controlla che i contratti 2026 siano solo i due dimostrativi `C2026-9001` e `C2026-9002` di M8 - T11 (correzione del 23/11: «zero» non è più possibile, quei due servono agli espositori demo), perché M8 - T6 deve poter creare il caso di controllo su `P1-A07`. Scrivilo nel documento.
- **Spostato in M8 - T6 il 26/11 (non si fa da qui; il connector è ora la 1.3.0). Quando Andrea Comin aggiorna il connector alla 1.2.0** (il giorno lo concordate insieme, prima del congelamento del 27/11): da quel momento ogni chiamata deve passare `X-Utente-Email`, altrimenti l'API risponde `401`. Correggi subito dopo tutte le schermate insieme, con l'email dell'utente demo che corrisponde al «Ruolo di prova» (`demo.commerciale@esempio.test` o `demo.approvatore@esempio.test`; **non** `User().Email`: scelta 6 di `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`), e riprova.

## Obiettivo

Costruire la schermata dei pagamenti: registra acconto e saldo, mostra le scadenze e i ritardi. Le date mancanti diventano anomalie, non righe perse.

## Contesto

- Acconto del 30% (`COND-ACCONTO`) e saldo 30 giorni prima dell'apertura. Nei dati la scadenza dell'acconto è sempre firma + 15 giorni, nel listino «alla firma»: il cliente ha risposto il 5/11 (C8) che vale firma + 15 giorni e che «alla firma» è imprecisa.
- Se acconto e saldo scadono lo stesso giorno (chi firma tardi, C8), la schermata lo dice chiaramente.
- Nei dati ci sono solo le date, non gli importi: se il cliente vuole registrare gli importi la schermata li chiede, altrimenti solo le date (C8).
- Nei dati il 61% degli acconti è pagato in ritardo (18 giorni in media, 45 al massimo): i solleciti servono (analisi §8.2). Il flusso dei solleciti è M5 - T2.
- Anomalie già note nei dati storici (acconto senza data con saldo pagato (8) e acconto pagato dopo il saldo (2) finiscono in quarantena in M2 - T9; gli 8 saldi senza data con acconto pagato sono crediti ancora aperti, risposta del cliente del 5/11).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Risposta del cliente (C8): l'acconto scade 15 giorni dopo la firma; si registrano solo le date; se l'acconto cadrebbe dopo il saldo, acconto e saldo scadono entrambi 15 giorni dopo la firma (non più «acconto tagliato al giorno del saldo»). Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono **crediti ancora aperti**: la schermata li mostra come tali, in ritardo, e non li perde. Gli 8 acconti senza data con saldo pagato restano anomalie in quarantena.

- **Novità del 21/11 per Andrea Asselle (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** (1) Come in M4 - T3: `X-Utente-Email` è un parametro di ogni operazione, con l'email di un utente attivo (per la demo quelli di M8 - T11). (2) `registraPagamento` risponde `{pagamento, contratto}` (non il corpo piatto di `operazioni-api.md`) e `GET /api/contratti` dà per ogni pagamento `in_ritardo` e `giorni_di_ritardo`. Provato il 21/11 sui dati veri: 168 contratti su 198 hanno almeno un pagamento in ritardo e gli 8 saldi senza data sono tutti in ritardo (731 giorni nel 2024, 367 nel 2025). (3) Non c'è più nessun contratto di prova: i quattro (da `C2026-0001` a `C2026-0004`) sono stati cancellati la sera del 21/11 e il prossimo ricomincia da `C2026-0001`. Per provare i pagamenti crea un preventivo su uno stand che non sia `P1-A07`, firmalo e cancellalo a fine prova (`docs/lavoro-svolto/M4/contratto.md`, «Aggiornamento del 21/11 (sera)»); `P1-A07` resta libero per il caso di controllo di M8 - T6 (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).

**Domande collegate** (testo intero, dall'analisi §11):

- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»

## Input

| Cosa | Dove |
|---|---|
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5): `registraPagamento` e `elencoContratti` (le scadenze) |
| Regole sui pagamenti | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1); `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §8.2 |
| Contratti | `docs/lavoro-svolto/M4/contratto.md` (M4 - T3) |

## Cosa produrre

- La schermata «Pagamenti»: per contratto, scadenze, stato (da pagare, pagato, in ritardo), registrazione di un pagamento.
- `docs/lavoro-svolto/M4/acconti-e-saldi.md`: come si registra un pagamento, cosa si considera in ritardo, come si trattano le date mancanti.

## Passi

1. Crea il ramo `m4-t4-acconti-e-saldi` da `origin/main` e spingilo.
2. Schermata: per ogni contratto firmato, acconto e saldo con scadenza, data di pagamento (se pagato) e importo (se il cliente lo vuole: C8).
3. Il pulsante «Registra pagamento» chiama l'API. Un pagamento senza data non si registra: l'app lo segnala come anomalia e non lo perde.
4. Mostra lo stato «in ritardo» quando la scadenza è passata e non c'è la data di pagamento.
5. Se per mostrare le scadenze serve leggere i pagamenti e l'API non ha l'operazione, **fermati** e dillo a Firas e ad Andrea Comin: cambia il numero di operazioni del connector.
6. Prova con il contratto 2026 firmato in M4 - T3: registra l'acconto e controlla lo stato.
7. Scrivi `docs/lavoro-svolto/M4/acconti-e-saldi.md`. Commit, push e pull request.

## Fatto quando

- Per il contratto 2026 di prova l'acconto registrato compare come pagato con la data.
- Un pagamento senza data è rifiutato con un messaggio chiaro.
- Un pagamento oltre la scadenza risulta «in ritardo».
- Il documento dice cosa succede con le date mancanti e cosa dipende da C8.
- Il file `docs/lavoro-svolto/M4/acconti-e-saldi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** registra l'acconto del contratto di prova; prova a registrarne uno senza data; cambia la data di sistema o usa un contratto con scadenza passata e controlla lo stato «in ritardo».

## Cosa NON fare

- Non inventare una data di pagamento mancante.
- Non riaprire C8: il cliente ha risposto il 5/11 (acconto entro 15 giorni dalla firma; bastano le date; i saldi senza data sono crediti aperti; se la scadenza dell'acconto cadrebbe dopo quella del saldo, scadono entrambi 15 giorni dopo la firma). Scrivile nel documento come regole confermate, senza il marcatore IN ATTESA.
- Non modificare i pagamenti storici caricati dal cliente.

## Dati

Pulito. Lavori sui pagamenti caricati e su quelli nuovi. Anomalie da gestire (analisi §9.3): acconti senza data (8) e acconto dopo il saldo (2) in quarantena, saldi senza data (8) come crediti aperti, saldi pagati dopo l'apertura (25)

## Consegna

- **Ramo:** `m4-t4-acconti-e-saldi`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'app registra acconti e saldi, mostra i ritardi e non perde i pagamenti senza data`
- **Pull request:** titolo `M4 - T4 Acconti e saldi`. Nel testo scrivi come hai gestito le date mancanti e cosa dipende ancora da C8.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T4** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
