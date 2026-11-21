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

## Obiettivo

Costruire la schermata dei pagamenti: registra acconto e saldo, mostra le scadenze e i ritardi. Le date mancanti diventano anomalie, non righe perse.

## Contesto

- Acconto del 30% (`COND-ACCONTO`) e saldo 30 giorni prima dell'apertura. Nei dati la scadenza dell'acconto è sempre firma + 15 giorni, nel listino «alla firma»: il cliente ha risposto il 5/11 (C8) che vale firma + 15 giorni e che «alla firma» è imprecisa.
- Se acconto e saldo scadono lo stesso giorno (chi firma tardi, C8), la schermata lo dice chiaramente.
- Nei dati ci sono solo le date, non gli importi: se il cliente vuole registrare gli importi la schermata li chiede, altrimenti solo le date (C8).
- Nei dati il 61% degli acconti è pagato in ritardo (18 giorni in media, 45 al massimo): i solleciti servono (analisi §8.2). Il flusso dei solleciti è M5 - T2.
- Anomalie già note nei dati storici (acconto senza data con saldo pagato (8) e acconto pagato dopo il saldo (2) finiscono in quarantena in M2 - T9; gli 8 saldi senza data con acconto pagato sono crediti ancora aperti, risposta del cliente del 5/11).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Risposta del cliente (C8): l'acconto scade 15 giorni dopo la firma; si registrano solo le date; se l'acconto cadrebbe dopo il saldo, acconto e saldo scadono entrambi 15 giorni dopo la firma (non più «acconto tagliato al giorno del saldo»). Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono **crediti ancora aperti**: la schermata li mostra come tali, in ritardo, e non li perde. Gli 8 acconti senza data con saldo pagato restano anomalie in quarantena.

- **Novità del 21/11 per Andrea Asselle (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** Come in M4 - T3: `X-Utente-Email` è un parametro di ogni operazione e l'app passa `User().Email`. `registraPagamento` risponde `{pagamento, contratto}` (non il corpo piatto di `operazioni-api.md`) e `GET /api/contratti` dà per ogni pagamento `in_ritardo` e `giorni_di_ritardo`. Provato il 21/11 sui dati veri: 168 contratti su 198 hanno almeno un pagamento in ritardo, e gli 8 saldi senza data sono tutti in ritardo (731 giorni nel 2024, 367 nel 2025).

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
