# M5 - T2 · Scadenze e solleciti

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m5-t2-scadenze-e-solleciti` |
| **Dipende da** | M1 - T10, M3 - T10, M4 - T4 |
| **Sblocca** | M8 - T6 |

## Da fare per prima (nota del 21/11)

**Per Babacar.** Questa è la tua prima task aperta (scadenza 20/11). Prima di cominciare, perché altri aspettano (decisioni di Firas del 21/11, `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`):

- [x] **Lunedì 23/11: M5 - T1.** La casella di M5 - T1 è spuntata, ma in Git non c'è niente (nessun ramo, `docs/lavoro-svolto/M5/approvazione-sconti.md` è vuoto, nessun flusso nella soluzione esportata il 19/11) e manca la data. Andrea Asselle guarda nell'ambiente `ARCADE-dev` se il tuo flusso c'è già (il controllo è nella sua prima task, M4 - T4). Se c'è, fallo vedere a lei e ad Andrea Comin, che lo esporta in Git (M3 - T11); poi scrivi il documento con le quattro sezioni (cosa hai fatto, come l'hai provato, cosa hai deciso, cosa resta aperto) e metti «fatto il …» nella riga di `README-STATO.md`. Se il flusso non c'è, scrivilo: M5 - T1 si rifà. L'utente da passare a `registraEsitoApprovazione` è `demo.approvatore@esempio.test` (nota «Novità del 21/11» in M5 - T1). **Aggiornamento del 23/11:** il flusso c'è ed è in Git dal 23/11 (PR 202); manca solo il documento con la data (nota del 23/11 in M5 - T1).
- [x] **Lo stato scritto del 20/11 (M8 - T1)** è stato scritto il 23/11. Non lo manda Babacar: lo invia Firas (M8 - T1; correzione del 23/11 a «scrivilo e mandalo»).
- [ ] **Poi questa task** (nota «Novità del 21/11» sotto: promemoria a 7 giorni, edizione 2026, scadenze di prova con `firmaContratto`), **M5 - T3** (dopo l'edizione e il listino 2027 di Alessio, martedì 24/11) e **M5 - T4** (dopo M7 - T4 e la ripubblicazione dell'API vera, 25/11).
- [ ] **Quando Andrea Comin aggiorna il connector alla 1.2.0** (il giorno lo concordate insieme, prima del congelamento del 27/11): da quel momento ogni azione del connector nei tuoi flussi deve passare `X-Utente-Email`, altrimenti l'API risponde `401`. Per l'approvazione è `demo.approvatore@esempio.test` (un amministratore). Correggi i flussi subito dopo e riprovali.
- [ ] Un messaggio di commit dice cosa cambia per chi usa il prodotto, in italiano e su una riga («Il flusso di approvazione degli sconti …»), non `docs(M5-T1): …`.

## Obiettivo

Costruire il flusso che manda un promemoria 7 giorni prima della scadenza di acconto e saldo, un sollecito il giorno dopo e, dopo altri 15 giorni, passa la pratica all'amministrazione, restando sotto le 750 esecuzioni al mese.

## Contesto

- Nei dati il 61% degli acconti è pagato in ritardo (18 giorni in media, 45 al massimo): i solleciti servono davvero (analisi §8.2). Il cliente (5/11) vuole un promemoria una settimana prima della scadenza e un sollecito il giorno dopo; dopo altri 15 giorni la pratica passa all'amministrazione.
- Gli 8 contratti con acconto senza data e saldo pagato sono date mancanti più che crediti: sono anomalie, non solleciti. Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti ancora aperti (risposta C8 del cliente, 5/11): compaiono come tali nell'app e nei report, ma il flusso lavora sull'edizione in corso e non scrive per le edizioni passate.
- Se acconto e saldo scadono lo stesso giorno (chi firma tardi, C8), il flusso manda un solo promemoria per contratto che nomina entrambe le scadenze: due messaggi lo stesso giorno sarebbero un'esecuzione in più per niente.
- Un flusso a ricorrenza giornaliera si avvia una volta al giorno (circa 30 esecuzioni al mese) e cicla sui pagamenti in scadenza: tienilo così e non un flusso per contratto, per restare sotto il limite.
- Le scadenze si leggono con `GET /api/contratti` (`elencoContratti`, `docs/lavoro-svolto/M1/operazioni-api.md`). Se manca nel connector, **fermati** e avvisa il team.
- I flussi stanno nell'ambiente Developer comune (M3 - T3), nella soluzione ARCADE, e usano il custom connector (premium). Nell'ambiente Developer il limite è di 750 esecuzioni di flusso al mese (analisi §5.1): tutti i flussi insieme devono starci.
- Chi possiede i flussi dovrebbe essere un account di servizio del progetto, non una persona (decisioni §5): chiedi al team quale account usare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Tempi decisi dal cliente: **promemoria una settimana prima** della scadenza (non 3 giorni), sollecito il giorno dopo e, dopo altri 15 giorni, la pratica passa all'amministrazione. L'e-mail del referente in anagrafica va bene per tutto, con copia all'ufficio commerciale. **In prova non si scrive agli indirizzi dell'anagrafica:** si usano indirizzi del team. Acconto e saldo scadono insieme (15 giorni dopo la firma) quando l'acconto cadrebbe dopo il saldo: un solo promemoria che nomina entrambe le scadenze.
- **Novità del 21/11 per Babacar (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** (1) Il flusso lavora sull'edizione in corso: chiedi `elencoContratti` con `edizione=2026`. Sui dati veri 168 contratti su 198 hanno un pagamento in ritardo, ma sono tutti del 2024 e del 2025: per loro non si scrive. (2) Per preparare le scadenze di prova usa `firmaContratto` con una `data_firma` scelta (l'API accetta date passate): l'acconto scade 15 giorni dopo la firma e, se il saldo è già passato (nel 2026 è il 18/11), anche il saldo. Scadenza fra 7 giorni: firma di 8 giorni fa. Scaduto da 1 giorno: firma di 16 giorni fa. Scaduto da 16 giorni: firma di 31 giorni fa. (3) `X-Utente-Email` è un parametro di ogni operazione: l'email è quella di un utente attivo di `accesso.utente`. Per leggere i contratti basta il ruolo `commerciale` (per la demo `demo.commerciale@esempio.test`, M8 - T11). (4) Passo 6 e prova a mano parlavano di «3 giorni»: sono 7, come dice il passo 3.

**Domande collegate** (testo intero, dall'analisi §11):

- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»

## Input

| Cosa | Dove |
|---|---|
| Regole dei pagamenti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §8.2; `docs/lavoro-svolto/M1/processo-di-vendita.md` |
| Schermata dei pagamenti | `docs/lavoro-svolto/M4/acconti-e-saldi.md` (M4 - T4) |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Risposta del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10): C8 |

## Cosa produrre

- Il flusso «Scadenze e solleciti» (ricorrenza giornaliera) nella soluzione ARCADE.
- `docs/lavoro-svolto/M5/scadenze-e-solleciti.md`: diagramma, testi dei messaggi in italiano, destinatari, numero di esecuzioni al mese.

## Passi

1. Crea il ramo `m5-t2-scadenze-e-solleciti` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale di Power Automate le azioni che usi (approvazioni, posta, ricorrenza) e scrivi quali sono standard e quali premium.
3. Costruisci il flusso a ricorrenza giornaliera: legge i pagamenti in scadenza e in ritardo e per ognuno manda il messaggio giusto (promemoria a 7 giorni dalla scadenza; sollecito il giorno dopo; passaggio all'amministrazione dopo altri 15 giorni).
4. Scrivi i testi in italiano, gentili e brevi, con contratto, scadenza e importo se registrato.
5. Durante le prove invia solo a indirizzi del team: gli indirizzi dell'anagrafica sono dati personali (anche se inventati).
6. Prova con pagamenti d'esempio: uno a 7 giorni dalla scadenza, uno scaduto da un giorno, uno già pagato (nessun messaggio).
7. Calcola le esecuzioni al mese di questo flusso e di tutti gli altri: la somma sotto 750.
8. Scrivi `docs/lavoro-svolto/M5/scadenze-e-solleciti.md`. Commit, push e pull request.

## Fatto quando

- Un pagamento a 7 giorni dalla scadenza riceve il promemoria; uno scaduto da un giorno il sollecito; uno scaduto da 16 giorni passa all'amministrazione; uno pagato niente.
- Il flusso è uno solo, a ricorrenza giornaliera.
- Le esecuzioni al mese di tutti i flussi sono stimate e sotto 750.
- Nessun messaggio è partito verso indirizzi dell'anagrafica durante le prove.
- Il file `docs/lavoro-svolto/M5/scadenze-e-solleciti.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m5-t2-scadenze-e-solleciti` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** prepara tre pagamenti d'esempio con le scadenze sopra, avvia il flusso a mano e controlla i messaggi ricevuti dal team.

## Cosa NON fare

- Non inviare messaggi agli indirizzi dell'anagrafica durante le prove.
- Non fare un flusso per contratto.
- Non trattare le date mancanti come solleciti: sono anomalie.
- Non riaprire C8 e N4: il cliente ha deciso il 5/11 i tempi (promemoria una settimana prima, sollecito il giorno dopo, passaggio all'amministrazione dopo altri 15 giorni) e che l'e-mail del referente va bene per tutto, con copia all'ufficio commerciale.

## Dati

Pulito. Il flusso legge i pagamenti puliti. Anomalie da rispettare (analisi §9.3): gli acconti senza data (8) e l'acconto dopo il saldo (2) non generano solleciti e sono nella coda delle anomalie; gli 8 saldi senza data sono crediti aperti di edizioni passate e non generano solleciti

## Consegna

- **Ramo:** `m5-t2-scadenze-e-solleciti`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi deve pagare riceve un promemoria prima della scadenza e un sollecito il giorno dopo`
- **Pull request:** titolo `M5 - T2 Scadenze e solleciti`. Nel testo scrivi le esecuzioni stimate al mese e cosa dipende da C8.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M5 - T2** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
