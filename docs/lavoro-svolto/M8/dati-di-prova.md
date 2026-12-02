# M8 - T11 · Dati di prova per la demo

Autore: Alessio Bonina (BID). Data: 20/11/2026.

Uno script, `caricamento/demo/demo.mjs`, crea e toglie con un comando gli utenti e i dati inventati che servono alle prove M8 - T6 («prima»), T7 («durante») e T8 («dopo»), così nessuno li prepara a mano e tutti provano sugli stessi. Il linguaggio è Node.js, come gli adattatori (decisione del 2/11). Non tocca i dati veri del 2024-25.

## Cosa ho fatto

- `caricamento/demo/demo.mjs`: crea, toglie e conta (`--togli`, `--stato`, `--senza-salvare`). Tutto in una transazione.
- `caricamento/demo/prova.mjs`: la prova dello script (19 controlli).
- `caricamento/demo/LEGGIMI.md` e due comandi in `caricamento/package.json`: `npm run demo` e `npm run demo:prova`.
- Nessuna migrazione e nessun cambio al codice dell'API.

## Utenti di prova

| Email | Ruolo | Per cosa | Password |
|---|---|---|---|
| `demo.commerciale`<!-- solo team -->`@esempio.test`<!-- fine solo team --> | `commerciale` | chi vende: preventivo, firma, pagamenti; pagina Gestione | quella scelta (nel connector entra con la chiave e l'email) |
| `demo.approvatore`<!-- solo team -->`@esempio.test`<!-- fine solo team --> | `amministratore` | chi approva gli sconti oltre il 10% (rappresenta il direttore commerciale); pagina Gestione | quella scelta (nel connector entra con la chiave e l'email) |
| `demo.amministrazione`<!-- solo team -->`@esempio.test`<!-- fine solo team --> | `amministratore` | amministrazione; pagina Gestione | quella scelta |
| `demo.staff`<!-- solo team -->`@esempio.test`<!-- fine solo team --> | `staff` | presenze e scansioni | quella scelta |
| `demo.espositore1`<!-- solo team -->`@esempio.test`<!-- fine solo team --> | `espositore` (`ESP9001`) | vede solo il suo stand | quella scelta |
| `demo.espositore2`<!-- solo team -->`@esempio.test`<!-- fine solo team --> | `espositore` (`ESP9002`) | vede solo il suo stand | quella scelta |

L'osservatore non ha un utente: guarda l'app, i flussi e il report Power BI (decisione del 4/11). Dal 26/11 anche amministratori e commerciale hanno una password, per la pagina Gestione (`caricamento/demo/demo.mjs`); il 27/11 su Azure il login web con quella password dà `200` per tutti e sei gli utenti. Per staff ed espositori la password è quella di `ARCADE_PASSWORD_UTENTE` (come `crea-utente.sh`); l'obbligo di cambiarla al primo accesso è spento (`deve_cambiare_password = false`: solo per i dati di demo). L'impronta è `{bcrypt}$2a$12$…`, come quella di `crea-utente.sh`; la calcola il database con `pgcrypto`, acceso e spento dentro la transazione se non c'era già. Nel repository non c'è nessuna password né impronta.

## Dati di prova

| Cosa | Valore |
|---|---|
| Espositori | `ESP9001` «Demo Uno S.r.l.» e `ESP9002` «Demo Due S.r.l.» (nomi, settore e città inventati) |
| Referenti | indirizzi finti `demo.referente1`<!-- solo team -->`@esempio.test`<!-- fine solo team --> e `demo.referente2`<!-- solo team -->`@esempio.test`<!-- fine solo team -->; con `ARCADE_EMAIL_TEAM_1` e `ARCADE_EMAIL_TEAM_2` si usano indirizzi del team. Mai quelli dell'anagrafica |
| Stand | `P1-Z91` (12 m², linea) di `ESP9001`, `P1-Z92` (16 m², angolo) di `ESP9002`: codici che nei dati veri non esistono |
| Contratti | `C2026-9001` e `C2026-9002`, edizione 2026, firmati, 1.000,00 € senza sconto, firmati dal commerciale di prova |
| Visite | 27 conteggi orari ciascuno (18, 19 e 20/12/2026, dalle 09 alle 17), origine `simulatore`: `P1-Z91` 1.102 visite, `P1-Z92` 729 |

Nessun dato di minori e nessuna riga di quarantena.

## Come si lancia

Dalla cartella `caricamento/` (con il database acceso, `db/.env` e il commerciale caricato):

```
ARCADE_PASSWORD_UTENTE=una-password-finta npm run demo
```

Rilanciato non duplica niente: le righe che ci sono restano come sono (le password degli utenti già creati non cambiano; per cambiarle si toglie e si ricrea). `npm run demo -- --stato` conta senza cambiare niente.

## Come si tolgono

<!-- solo team -->
**Dal 28/11 e fino alla demo del 4/12 questo comando non si lancia sul database di Azure:** le prove di più persone usano gli stessi utenti ed espositori di prova, e il comando li toglie tutti, con `C2026-9001` e `C2026-9002`. I contratti di una prova si tolgono uno per uno con la sequenza di `docs/lavoro-svolto/M4/contratto.md`, «Cosa resta aperto» 2, dopo una `SELECT` che dice cosa c'è (`docs/decisioni/2026-11-28-ricontrollo-delle-task.md`).
<!-- fine solo team -->

```
npm run demo -- --togli
```

Toglie visite, contratti, stand, espositori e utenti di prova. Toglie anche i **contratti firmati dagli utenti di prova**, per esempio il contratto 2026 della prova «prima» (`chiusore` = commerciale di prova): è un contratto di prova. Non toglie un utente che ha gestito una riga di quarantena (la riga non si cancella e deve dire chi l'ha gestita): lo stampa e resta.

## Dove si ritrova il contratto 2026 dimostrativo

Non l'ho inventato qui: è quello che si firma in M4 - T3 (stand `P1-A07`, arredo base, allaccio 6 kW). Per rifarlo da capo: se lo hai firmato come `demo.commerciale`<!-- solo team -->`@esempio.test`<!-- fine solo team -->, `npm run demo -- --togli` lo toglie e il numero riparte; poi rilancia lo script e rifai il preventivo di controllo (sconto 10%, imponibile 30.704,40 €) e quello di approvazione (sconto 15%, 28.998,60 €). Un preventivo non firmato non ha chi l'ha chiuso e `--togli` non lo vede: vedi «Cosa resta aperto».

## Come l'ho provato

Su PostgreSQL 16 con V001–V017 e i dati veri caricati dagli adattatori (135 espositori, 130 stand, 198 contratti e 386 pagamenti del 2024-25, 2.450 righe di visite, 105 righe di quarantena). `node demo/prova.mjs`: **TUTTE LE PROVE SONO RIUSCITE** (19 controlli):

- crea: 5 utenti, 2 espositori, 2 stand, 2 contratti, 54 conteggi orari; i dati veri restano identici;
- rilanciato: nessun utente nuovo e conteggi uguali;
- ruoli giusti; amministratore e commerciale senza password; le tre impronte sono `{bcrypt}$2a$12$…` di 68 caratteri e la password scelta le apre; `pgcrypto` lasciato com'era; nessuna password in chiaro;
- un espositore di prova vede solo il suo stand: con la stessa regola dell'API (gli stand dei suoi contratti non annullati) `ESP9001` ha solo `P1-Z91` (1.102 visite) e `ESP9002` solo `P1-Z92` (729). Ho eseguito come `ruolo_api` anche le tre query di `GET /api/espositori/me/visite` (edizione, stand, visite per ora): stessi numeri;
- togli a secco (`--senza-salvare`) non cambia niente; togli davvero: tutto sparito, **conteggi dei dati veri identici a prima** (utenti, espositori, stand, contratti e pagamenti 2024-25, visite orarie, quarantena), anche il contratto firmato dal commerciale di prova;
- un utente che ha gestito una riga di quarantena resta e viene detto; tolta la riga, `--togli` lo toglie.
- **Difetto messo apposta**: nel `--togli` ho allargato la cancellazione delle visite a tutta l'edizione 2025: la prova è fallita (2 controlli: nei dati veri le visite orarie erano 0 invece di 2.450). Rimesso il file, torna tutto verde.
- **Prova a mano con l'API (20/11/2026)**: su un database locale in Docker con V001–V017 ho creato gli utenti con `node demo/demo.mjs`, acceso l'API in Docker (`avvia.sh`, con `ARCADE_COOKIE_SICURO=false`) e fatto il login dal terminale con curl. Lo staff, l'espositore 1 e l'espositore 2 entrano (200). `GET /api/espositori/me/visite` dà all'espositore 1 solo `P1-Z91` con 1.102 visite (18, 19 e 20 dicembre) e all'espositore 2 solo `P1-Z92` con 729. Non ho provato a mano l'amministratore e il commerciale di prova (senza password: entrano dal connector con la chiave) e il 403 di un espositore sulle altre chiamate, che coprono i test dell'API;

Cosa non è stato provato: l'ultimo punto della prova a mano (amministratore, commerciale e il `403` di un espositore) e, su Azure, quanto scritto nella voce 5 di «Cosa resta aperto».

## Cosa ho deciso

- Contratti e visite dei due espositori sono nell'**edizione 2026**, non nel 2025: nel 2025 cambierebbero i numeri dei KPI su cui si riconciliano i dati veri (M8 - T4). Le visite sono `simulatore`, così si distinguono da quelle vere.
- I contratti di prova hanno numeri alti (`C2026-9001`, `C2026-9002`): l'API assegna il numero dopo il più alto, quindi **finché i dati di prova ci sono, il primo preventivo 2026 è `C2026-9003`**. Dopo `--togli` la numerazione riparte da `C2026-0001`. Per i contratti delle prove M8 conviene quindi toglierli prima: lancia `--togli`, rilancia e fai i preventivi.
- Non ho creato un contratto per la prova «prima»: il contratto 2026 dimostrativo resta quello di M4 - T3.
- Non ho creato i ruoli del database per espositore (M2 - T14): il portale legge dall'API, che applica il filtro per espositore.

<!-- solo team -->
## Su Azure il 27/11/2026 (M8 - T8)

- **Demo rilanciata** dopo V020, V021 e la ripubblicazione dell'API (PR #236): da 5 a 6 utenti di prova (nuovo `demo.amministrazione`); gli altri dati di prova e i dati veri invariati.
- **Password a mano** per `demo.commerciale` e `demo.approvatore`: esistevano senza password dal 23/11 e lo script, per un utente già presente, non cambia niente (`ON CONFLICT DO NOTHING`). Ho messo la stessa password degli altri con un `UPDATE` sul solo campo vuoto.
- **Login web** sull'API vera di Azure: `200` per tutti e sei. Il corpo di `POST /web/login` è un modulo (`email` e `password`), non un JSON.
- **Utente del portale di `P1-A12`** (espositore ESP025): creato con un indirizzo del team (non quello dell'anagrafica, non scritto qui) e la stessa password. `GET /api/espositori/me/visite` dà 1.005 visite: 268, 412 e 325.
- **V018 su Azure** (controllo previsto il 24/11, fatto il 27/11): `kpi.saturazione` contiene `firmato`; per il 2026 `stand_venduti` dà 3 nel totale. Sono i contratti firmati `C2026-9001`, `C2026-9002` e `C2026-9004`; i «da firmare» e gli annullati non contano. La task scriveva 2: il terzo non è dei demo.
- Dettagli, atteso e ottenuto: `docs/lavoro-svolto/M8/prova-dopo.md`.

<!-- fine solo team -->

## Cosa resta aperto

Il 2/12 le prove su Azure sono fatte: login dei sei utenti di prova, espositore 2, rifiuto di un espositore sulle chiamate che non sono sue e utente del portale di `P1-A12` (esito in `prova-dopo.md`). Restano i preventivi non firmati creati nelle prove, che `--togli` non vede.

<!-- solo team -->
1. **Prova a mano con l'API accesa** (login di ogni utente, un espositore vede solo il suo stand): fatta il 20/11 su un database locale (vedi «Come l'ho provato») e il 23/11 su Azure per lo staff e per l'espositore 1 (voce 5); V014–V017 sono su Azure dal 20/11. Restano `demo.commerciale` e `demo.approvatore` (senza password: si provano dal connector con la chiave e l'email), l'espositore 2 e il `403` di un espositore, tutti su Azure.
2. **Preventivi non firmati** creati nelle prove M8: non hanno chi li ha chiusi, quindi `--togli` non li vede. Non c'è un'operazione dell'API che li cancelli. Se serve ripulirli, serve una decisione di Firas (per esempio togliere i contratti 2026 non firmati di `P1-A07`).
3. **Numerazione dei contratti** (vedi sopra): i contratti di prova alzano il prossimo numero. Se Firas preferisce numeri bassi, si può cambiare l'elenco nello script.
4. **Indirizzi del team**: vanno impostati con `ARCADE_EMAIL_TEAM_1` e `ARCADE_EMAIL_TEAM_2` prima che i flussi scrivano agli espositori di prova.
5. **Azure**: provato il 23/11/2026 da Cloud Shell. `pgcrypto` non è consentita (`azure.extensions`: «not allow-listed»), quindi `demo.mjs`, se non riesce ad accenderla, calcola le impronte in Node con `bcryptjs` (dipendenza opzionale; stessa forma `{bcrypt}$2a$12$…`). Questa parte l'ho provata prima su un database locale con `pgcrypto` spento apposta: le tre impronte sono di 68 caratteri e il database le accetta. Su Azure: prova a secco (`--senza-salvare`) e poi creazione, con 5 utenti, 2 espositori, 2 stand, 2 contratti e 54 conteggi orari di prova; i dati veri sono rimasti uguali e un secondo controllo (`--stato`) ha trovato gli stessi numeri. **Login su Azure** (23/11/2026, da Git Bash, sull'API pubblicata `arcade-keystone-vera`): lo staff e l'espositore 1 entrano (200) e `GET /api/io` dell'espositore 1 risponde con i suoi dati. `GET /api/espositori/me/visite` risponde 404 «Risorsa non trovata»: l'API pubblicata sembra non avere ancora M7 - T7 (su `main` dal 20/11), da ripubblicare (la pubblica Andrea Comin). Finché non è ripubblicata, la pagina delle visite dell'espositore non si può provare su Azure. Non ho provato l'espositore 2 su Azure. La password di staff ed espositori l'ho scelta io e la passo ai colleghi fuori dal repository.
<!-- fine solo team -->
