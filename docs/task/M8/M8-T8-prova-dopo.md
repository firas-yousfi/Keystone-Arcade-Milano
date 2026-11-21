# M8 - T8 · Prova «dopo»

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | mercoledì 2/12 |
| **Ramo** | `m8-t8-prova-dopo` |
| **Dipende da** | M4 - T5, M5 - T3, M6 - T4, M7 - T10, M8 - T11 |
| **Sblocca** | M8 - T9, M8 - T10 |

## Da fare per prima (nota del 21/11)

**Per Alessio.** Questa è la tua unica task aperta, e scade il 2/12. Ma due cose vengono prima, perché altri aspettano (decisioni di Firas del 21/11, `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`):

- [ ] **Entro lunedì 23/11: gli utenti di demo sul database di Azure.** M8 - T11 non è stata provata lì. Lancia `npm run demo` (cartella `caricamento/`) contro il database condiviso: serve `pgcrypto` consentito in `azure.extensions`; se non lo è, crea gli utenti con `api/arcade/crea-utente.sh`. Se non riesci a collegarti, chiedi ad Andrea Asselle di aprire il tuo indirizzo nel firewall, o lancia da Cloud Shell. Servono: `demo.commerciale@esempio.test` e `demo.approvatore@esempio.test` (app e flussi), `demo.staff@esempio.test` e i due espositori (M8 - T5, T7). Scrivi l'esito in `docs/lavoro-svolto/M8/dati-di-prova.md` («Cosa resta aperto», Azure).
- [ ] **Entro martedì 24/11 (M4 - T5 è del 25/11): l'edizione 2027 e il listino 2027, provvisori.** Oggi nel database non ci sono e `creaPreventivo` per il 2027 risponde che manca il listino. Uno script ripetibile e senza modifiche allo schema, come gli altri adattatori (una transazione, rilanciabile con gli stessi numeri): `caricamento/edizione-2027/carica.mjs` con il suo `LEGGIMI.md`. Scrive una riga in `pulito.edizione` per il 2027 con date provvisorie e `date_confermate` falso (**ASSUNZIONE** da dire nel documento: 17–19/12/2027, venerdì–domenica come il 2026, e `data_limite_vendite` quindici giorni prima dell'apertura) e copia le voci di `commerciale.voce_listino` del 2026 con `edizione = 2027` (prezzi del 2026, da confermare con il cliente). Prova: su un database di prova `GET /api/listino?edizione=2027` risponde e `creaPreventivo` sul 2027 non dice più «manca il listino»; poi caricalo sul database di Azure. Documento: `docs/lavoro-svolto/M8/edizione-2027.md` (cosa hai fatto, come l'hai provato, cosa hai deciso, cosa resta aperto). Servono a M4 - T5, M5 - T3 e a questa task.

## Obiettivo

Provare la fase «dopo»: riepilogo all'espositore, confronto fra edizioni e rinnovo.

## Contesto

- Fase «dopo»: riepilogo all'espositore, confronto fra edizioni, rinnovo (commessa p. 2). Il riepilogo è il portale (M7 - T10), il confronto è il report di Power BI (M6), il rinnovo è la schermata dell'app e la campagna (M4 - T5, M5 - T3).
- Valori di controllo: `P1-A12` 1.005 visite nel 2025 (268, 412, 325); rinnovi 2024→2025: 70 su 88 (79,5%), 18 persi per 131.210 €, 40 nuovi per 195.684 €; crescita 2025 su 2024: biglietti +19,1%, presenze +19,5%, imponibile +16,3%, contratti +25%.
- La campagna di rinnovo si prova con indirizzi del team.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** La fase «dopo» riguarda il rinnovo per l'edizione **2027**. Nelle prove le e-mail vanno a indirizzi del team, non a quelli dell'anagrafica. Non c'è classifica degli stand: l'espositore vede solo le visite del proprio stand.
- **Novità del 21/11 per Alessio (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).** Il rinnovo 2027 ha bisogno nel database dell'edizione e del listino 2027, che oggi non ci sono (`creaPreventivo` per il 2027 risponde che manca il listino). Li carichi tu, come dati provvisori, prima di M4 - T5 (25/11): una riga in `pulito.edizione` con date provvisorie e le voci del listino con `edizione = 2027`, copia di quelle del 2026 (prezzi da confermare con il cliente). Nessuna modifica allo schema.

## Input

| Cosa | Dove |
|---|---|
| Criteri della fase | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6), scenario «dopo» |
| Strumenti | `docs/lavoro-svolto/M7/portale-espositori.md`, `docs/lavoro-svolto/M6/report-power-bi.md`, `docs/lavoro-svolto/M4/prelazione-e-rinnovo.md`, `docs/lavoro-svolto/M5/campagna-di-rinnovo.md` |

## Cosa produrre

- `docs/lavoro-svolto/M8/prova-dopo.md`: tabella `Passo | Atteso | Ottenuto | Esito` e i problemi.

## Passi

1. Crea il ramo `m8-t8-prova-dopo` da `origin/main` e spingilo.
2. Entra nel portale come espositore di `P1-A12` e controlla riepilogo e visite (1.005; 268, 412, 325).
3. Apri il report di Power BI e controlla il confronto 2025 su 2024 e i rinnovi (70 su 88; 18 persi per 131.210 €; 40 nuovi per 195.684 €).
4. Dall'app apri «Rinnovi», scegli un espositore d'esempio e crea il preventivo di rinnovo.
5. Lancia la campagna di rinnovo con due indirizzi del team e controlla i messaggi.
6. Scrivi `docs/lavoro-svolto/M8/prova-dopo.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Scrivi atteso e ottenuto per ogni passo. Commit, push e pull request.

## Fatto quando

- Il portale di `P1-A12` mostra 1.005 visite, 268, 412 e 325.
- Il report mostra rinnovi 70 su 88, 18 persi per 131.210 € e 40 nuovi per 195.684 €.
- Il preventivo di rinnovo si apre sullo stesso stand.
- Due indirizzi del team ricevono l'invito e nessun indirizzo dell'anagrafica.
- Il file `docs/lavoro-svolto/M8/prova-dopo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** esegui i passi e compila la tabella.

## Cosa NON fare

- Non scrivere agli indirizzi dell'anagrafica.
- Non correggere il codice dentro questa task: segnala il problema.
- Non usare dati personali veri.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t8-prova-dopo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La fase «dopo» è provata: riepilogo dell'espositore, confronto fra edizioni e rinnovo`
- **Pull request:** titolo `M8 - T8 Prova «dopo»`. Nel testo scrivi i passi provati e i problemi trovati.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T8** …` e aggiungi in fondo alla riga `· fatto il 2/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
