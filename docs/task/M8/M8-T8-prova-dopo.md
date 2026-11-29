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

- [x] **Entro lunedì 23/11: gli utenti di demo sul database di Azure** (fatto il 23/11, PR 206 e 207; `demo.commerciale` e `demo.approvatore` non sono provati su Azure: nota del 23/11 sotto). M8 - T11 non è stata provata lì. Lancia `npm run demo` (cartella `caricamento/`) contro il database condiviso: serve `pgcrypto` consentito in `azure.extensions`; se non lo è, crea gli utenti con `api/arcade/crea-utente.sh`. Se non riesci a collegarti, chiedi ad Andrea Asselle di aprire il tuo indirizzo nel firewall, o lancia da Cloud Shell. Servono: `demo.commerciale@esempio.test` e `demo.approvatore@esempio.test` (app e flussi), `demo.staff@esempio.test` e i due espositori (M8 - T5, T7). Scrivi l'esito in `docs/lavoro-svolto/M8/dati-di-prova.md` («Cosa resta aperto», Azure).
- [x] **Entro martedì 24/11 (M4 - T5 è del 25/11): l'edizione 2027 e il listino 2027, provvisori** (fatto il 23/11, PR 206: `docs/lavoro-svolto/M8/edizione-2027.md`). Oggi nel database non ci sono e `creaPreventivo` per il 2027 risponde che manca il listino. Uno script ripetibile e senza modifiche allo schema, come gli altri adattatori (una transazione, rilanciabile con gli stessi numeri): `caricamento/edizione-2027/carica.mjs` con il suo `LEGGIMI.md`. Scrive una riga in `pulito.edizione` per il 2027 con date provvisorie e `date_confermate` falso (**ASSUNZIONE** da dire nel documento: 17–19/12/2027, venerdì–domenica come il 2026, e `data_limite_vendite` quindici giorni prima dell'apertura) e copia le voci di `commerciale.voce_listino` del 2026 con `edizione = 2027` (prezzi del 2026, da confermare con il cliente). Prova: su un database di prova `GET /api/listino?edizione=2027` risponde e `creaPreventivo` sul 2027 non dice più «manca il listino»; poi caricalo sul database di Azure. Documento: `docs/lavoro-svolto/M8/edizione-2027.md` (cosa hai fatto, come l'hai provato, cosa hai deciso, cosa resta aperto). Servono a M4 - T5, M5 - T3 e a questa task.

## Da fare per prima (nota del 23/11)

**Per Alessio.** Decisioni di Firas del 23/11 dopo la revisione (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`). Sono lavori in più rispetto a questa task: le ore di `README-STATO.md` non cambiano (le stime sono una ASSUNZIONE dell'assistente AI, da confermare).

- [x] **Mar 24/11: controllo di V018 su Azure** (fatto il 27/11, esito in `docs/lavoro-svolto/M8/dati-di-prova.md`; circa 0,5 h). Andrea Asselle l'ha applicata il 21/11 sera (`docs/lavoro-svolto/M4/acconti-e-saldi.md`), ma la sua tabella «prima/dopo» non distingue le due versioni: allora i contratti 2026 erano zero. Da Cloud Shell, come `ruolo_analisi`: `SELECT pg_get_viewdef('kpi.saturazione'::regclass) LIKE '%firmato%';` deve dire vero; e `SELECT edizione, stand_venduti FROM kpi.saturazione WHERE edizione = 2026;` deve dare 2 (solo i due dimostrativi firmati; se `C2026-0002` «in approvazione» e `C2026-0003` «da firmare» ci sono ancora, la versione vecchia darebbe 4). Se non torna, avvisa il team e Andrea Asselle e riapplicala con le regole di Cloud Shell del loro documento (ogni comando finisce con `;`). Scrivi data ed esito in `docs/lavoro-svolto/M8/dati-di-prova.md`.
- [x] **Mar 24/11: la scadenza della prelazione 2027** (fatto il 24/11: `UPDATE` su Azure e PR 215; circa 1 h). La colonna `pulito.edizione.scadenza_prelazione` c'è dalla V003 ed è vuota (correzione del 23/11: il 21/11 era scritto che non c'era). Scrivi `2027-03-31` su Azure con un `UPDATE` di dati, senza migrazione: è provvisoria (dedotta dal 31/03/2026, il cliente non l'ha data) e la conferma è del team. Cambia `caricamento/edizione-2027/carica.mjs` e la sua prova perché un rilancio non la riporti vuota, e aggiorna la tabella di `docs/lavoro-svolto/M8/edizione-2027.md` (oggi dice «vuota»). Controlla che `GET /api/listino?edizione=2027` la restituisca in `parametri_edizione.scadenza_prelazione`. Poi la leggono l'app (nota del 23/11 in M4 - T6) e il flusso di M5 - T3.
- [x] **Mer 25/11: V019** (circa 3 h, prima che Vincenzo lanci il simulatore). `kpi.presenze_giornaliere` e `kpi.visitatori_unici` (`V011`) non guardano `origine`: le letture del simulatore (M7 - T5) fanno passare il 2025 da 54.619 a 75.932 presenze (misura di Vincenzo in `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md`). Scrivi `db/migrazioni/V019__kpi_solo_letture_reali.sql` con `CREATE OR REPLACE VIEW` delle due viste filtrate su `origine = 'reale'`, stesse colonne, nomi e ordine (come V018: i permessi restano), e la prova sul modello di `db/prove/kpi_solo_firmati.sql`: in una transazione aggiunge letture `simulatore` e controlla che le due viste non cambino; contro V001–V018 deve fallire (rimetti il difetto). `kpi_parte1.sql`, `kpi_parte2.sql`, `isolamento.sql` e `bash api/arcade/prova.sh` devono restare verdi. **Non toccare il portale** (`portale.visite_mio_stand`, `pulito.visite_per_ora`): i dati demo sono `simulatore` e si devono vedere. È una migrazione dopo il congelamento dello schema: serve il sì del team, che lo dà leggendo la migrazione nella pull request. Poi applicala su Azure da Cloud Shell e controlla che il 2024 e il 2025 diano ancora 45.670 e 54.619 presenze. Scrivi il documento in `docs/lavoro-svolto/M8/`.
- [x] **Ven 27/11: l'utente del portale per l'espositore di `P1-A12`** (fatto il 27/11, esito in `docs/lavoro-svolto/M8/dati-di-prova.md`; circa 0,5 h). Il passo 2 di questa task entra come quell'espositore, e M8 - T11 crea solo `ESP9001` e `ESP9002`. Dopo la ripubblicazione con le pagine (27/11) crealo con lo stesso metodo dei demo (Cloud Shell, `DB_SSL=true`), con un indirizzo del team e mai quello dell'anagrafica, e prova `GET /api/espositori/me/visite`: 1.005 visite (268, 412, 325). La password scelta passa ai colleghi fuori dal repository.
- [ ] **Subito: `dati-di-prova.md` riga 62** dice che hai provato su PostgreSQL 16, mentre il repository usa la 18 (`db/docker-compose.yml`): scrivi con quale versione hai provato davvero. Gli altri due difetti di quel documento (la frase troncata di riga 73 e la voce 1 di «Cosa resta aperto») li ha corretti la revisione del 23/11.

## Obiettivo

Provare la fase «dopo»: riepilogo all'espositore, confronto fra edizioni e rinnovo.

## Contesto

- Fase «dopo»: riepilogo all'espositore, confronto fra edizioni, rinnovo (commessa p. 2). Il riepilogo è il portale (M7 - T10), il confronto è il report di Power BI (M6), il rinnovo è la schermata dell'app e la campagna (M4 - T5, M5 - T3).
- Valori di controllo: `P1-A12` 1.005 visite nel 2025 (268, 412, 325); rinnovi 2024→2025: 70 su 88 (79,5%), 18 persi per 131.210 €, 40 nuovi per 195.684 €; crescita 2025 su 2024: biglietti +19,1%, presenze +19,6% (54.619 su 45.670: era scritto 19,5%, correzione del 23/11), imponibile +16,3%, contratti +25%.
- La campagna di rinnovo si prova con indirizzi del team.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** La fase «dopo» riguarda il rinnovo per l'edizione **2027**. Nelle prove le e-mail vanno a indirizzi del team, non a quelli dell'anagrafica. Non c'è classifica degli stand: l'espositore vede solo le visite del proprio stand.
- **Novità del 21/11 per Alessio (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).** Il rinnovo 2027 ha bisogno nel database dell'edizione e del listino 2027, che oggi non ci sono (`creaPreventivo` per il 2027 risponde che manca il listino). Li carichi tu, come dati provvisori, prima di M4 - T5 (25/11): una riga in `pulito.edizione` con date provvisorie e le voci del listino con `edizione = 2027`, copia di quelle del 2026 (prezzi da confermare con il cliente). Nessuna modifica allo schema.
- **Novità del 26/11 per Alessio (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** (1) `V020` e `V021` su Azure le applica Andrea Comin (in cima a M8 - T4): aiutalo se non entra nel database. Dopo, per poter entrare nella pagina Gestione su Azure, rilancia `npm run demo` con `DB_SSL=true` (come il 23/11): aggiunge `demo.amministrazione` con la password di `ARCADE_PASSWORD_UTENTE`, che non va nel repository; agli altri utenti di prova la password si dà dalla pagina (circa 0,5 h, ASSUNZIONE). (2) La prelazione al 31/3/2027 è confermata; le date 2027 (17–19/12) restano provvisorie, perché il cliente scrive «per ora» (corretto il 26/11 sera: era scritto che erano confermate); il listino 2027 resta quello del 2026 e il vero lo carica l'ufficio commerciale dalla pagina Gestione: nella prova scarica il listino 2027 in CSV, cambia un prezzo, ricaricalo e controlla che il preventivo di rinnovo lo usi, poi rimetti il prezzo. (3) Nel rinnovo, un preventivo 2027 sullo stand di un altro espositore è rifiutato fino al 31/3/2027.
- **Novità del 27/11 per Alessio (raccolta di M6, `docs/decisioni/2026-11-27-raccolta-m6.md`).** Quando apri il report (passo 3): il 27/11 il file si apriva su «Controllo», una pagina di verifica, quindi passa a «Confronto» e a «Rinnovi». Finché M8 - T6 non toglie i contratti di prova, dopo «Aggiorna» le pagine del 2026 mostrano un contratto in più dei due dimostrativi: i numeri che controlli tu (2025 su 2024 e rinnovi) non cambiano. Non salvare né committare il `.pbix`: lo aggiorna Andrea Comin in M8 - T9.
- **Novità del 28/11 per Alessio (ricontrollo delle task, `docs/decisioni/2026-11-28-raccolta-m4.md`): come finire le prove che restano** (le ore e la data della task non cambiano). Aspetta che Andrea Asselle ti dica che M8 - T6 è finita, poi in quest'ordine:
  1. **Togli `C2027-0001`** (il rinnovo di prova di Demo Due): con un contratto 2027 la campagna non invita quell'espositore e parte un invito solo (sequenza in `docs/lavoro-svolto/M4/contratto.md`, dopo una `SELECT` che dice cosa c'è).
  2. **Campagna:** il flusso è stato corretto il 28/11 e ora manda l'invito (`docs/lavoro-svolto/M5/campagna-di-rinnovo.md`). Attesi due inviti, ai due indirizzi del team. Se non puoi lanciarlo, chiedi ad Andrea Asselle di lanciarlo con te.
  3. **Listino 2027:** si scarica e si ricarica dalla **pagina web `gestione.html`**, non dalla schermata Listino dell'app, che è in sola lettura. Entra con `demo.amministrazione` o `demo.commerciale` e la password degli utenti di prova. Dopo la prova rimetti il prezzo e togli il preventivo 2027 che hai creato.
  4. **Prelazione:** basta la prova dall'API che hai già fatto (`409`): dalla planimetria dell'app il 2027 non si sceglie.
  5. **Prezzo cambiato:** l'anteprima del preventivo 2027 nell'app usa ancora i prezzi del 2026: che il listino ricaricato vale si vede **dopo «Salva»**, dal valore dell'API (l'app avvisa che non coincide con l'anteprima).
  6. **Non lanciare `npm run demo -- --togli`:** toglie gli utenti e gli espositori di prova che servono agli altri. Si toglie solo il preventivo, con la sequenza del punto 1.
- **Novità del 29/11 per Alessio (raccolta di M7, `docs/decisioni/2026-11-29-raccolta-m7.md`): i controlli di isolamento e sui minori che mancano** (le ore e la data della task non cambiano). In `docs/lavoro-svolto/M8/prova-isolamento-e-minori.md` non risultano fatti sull'ambiente pubblicato, e il cliente questi due punti li valuta. Li chiediamo a te perché hai le password degli utenti di prova.
  1. Sull'API di Azure entra nel portale come `demo.espositore1@esempio.test` e poi come `demo.espositore2@esempio.test`: ognuno vede solo il suo stand (`P1-Z91` il primo, `P1-Z92` il secondo). Aggiungendo all'indirizzo di `portale.html` `?codice_stand=` con lo stand dell'altro non cambia niente; con quella sessione, aprendo `/api/stand` nello stesso browser, la risposta è `403`.
  2. Dalla pagina `accedi.html` prova a entrare con un utente che non esiste (`prova.inesistente@esempio.test`): atteso `401` «Email o password sbagliate.». Il `403` scritto nella prova di M8 - T5 è la risposta a una chiamata senza il token della pagina: la password non è stata nemmeno guardata.
  3. Con la sessione di un espositore prova anche una chiamata dello staff e una dell'ufficio: `/api/presenze?giorno=2025-12-20` e `/api/contratti` rispondono `403`.
  4. Premi «Esci», poi riapri `portale.html` e `/api/espositori/me/visite`: il portale torna all'accesso e l'API risponde `401`.
  5. Da Cloud Shell, come `ruolo_analisi` (l'utente di Power BI), prova a leggere due tabelle fuori da `kpi`: `SELECT * FROM commerciale.contratto LIMIT 1;` e `SELECT * FROM pulito.visita LIMIT 1;` devono dare «permission denied».
  6. Minori: guarda cosa ricevono un espositore (`/api/espositori/me/visite`), lo staff (`/api/presenze?giorno=2025-12-20`) e Power BI (le viste di `kpi`): niente email, nomi o fasce d'età di singole persone, e niente da `contatti_stand_2025`. L'email del proprio utente in `/api/io` non conta.

  Scrivi l'esito di ogni controllo in `docs/lavoro-svolto/M8/prova-dopo.md`. Se un tentativo riesce, avvisa subito il team.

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
- Il listino 2027 ricaricato dalla pagina Gestione vale nel preventivo di rinnovo.
- Il preventivo 2027 di un altro espositore sullo stesso stand è rifiutato (prelazione).
- Due indirizzi del team ricevono l'invito e nessun indirizzo dell'anagrafica.
- Il file `docs/lavoro-svolto/M8/prova-dopo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t8-prova-dopo` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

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
