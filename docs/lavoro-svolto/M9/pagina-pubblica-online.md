# M9 - T25 · Pubblicazione e prova online della pagina pubblica

Vincenzo Angellotti (BID) · 9/12/2026 · issue #312 · ramo `m9-t25-pubblicazione-e-prova-online-della-pagina-pubblica`.
Task: `docs/task/M9/M9-T25-pubblicazione-e-prova-online-della-pagina-pubblica.md`.

## In breve

L'API con la chiamata pubblica dell'affollamento (M9 - T22) e la home pubblica nuova (M9 - T24 e T27), con le pagine
interne coerenti (M9 - T28, T29, T27), è **online su Azure dal 9/12 alle 10:31**. Il jar pubblicato è quello costruito
da `main`: dimensione e SHA-256 coincidono con il jar locale.

Online i controlli danno l'esito atteso:
- senza accesso si vedono solo i dati reali di oggi: fino al 18/12 «nessun dato» e `404`, e i parametri
  dell'indirizzo sono ignorati;
- `/api/presenze` resta chiusa (`401`);
- con `demo.staff` l'anteprima del simulatore mostra livelli e avviso, senza numeri.

Su un iPhone vero la home si legge bene.

## Il pacchetto

| | |
|---|---|
| Da dove | `main`, commit `cd45c35` (unione di M9 - T27, #343), sul ramo di questa task senza altre modifiche |
| Comando | `bash prova.sh package`, da `api/arcade/` |
| Test | **403**, 0 falliti, 0 errori, 0 saltati; BUILD SUCCESS |
| Jar | `target/arcade-0.0.1-SNAPSHOT.jar` |
| Dimensione | **28.689.211 byte** |
| SHA-256 | `5DA1788F9CFB4A93AB72E4EF140650F847A43041EDEBA070123CE956A227BBF1` |

Dentro il jar (`unzip -l`, sotto `BOOT-INF/classes/`) ci sono:
- `static/index.html` e `static/js/affollamento.js`;
- `static/css/comune.css`, `static/css/affollamento.css` e `static/css/tema-f.css`;
- i sette caratteri in `static/css/caratteri/` (quattro Chakra Petch, due Orbitron, Press Start 2P) con `OFL.txt`;
- `regole-tornelli/03-regole.sql`.

## La pubblicazione

- **Chi:** Andrea Asselle (BAD), che ha l'accesso ad Azure, con il **sì di Firas**. Non c'erano in corso né una prova
  generale né una demo.
- **Quando:** 9/12/2026, deploy iniziato alle 10:30 e finito alle 10:31 (09:30:13–09:31:44 UTC).
- **Esito:** `RuntimeSuccessful`, 1 istanza.
- **Impronta su Azure:** il jar che gira (`app.jar`, letto da Kudu) è di **28.689.211 byte** e ha lo **stesso SHA-256**
  del jar locale.
- **Non toccati:** il database, le impostazioni dell'App Service e le chiavi.
- **Per tornare indietro:** si ripubblica il jar di M9 - T15, SHA-256 `FCC93392…`
  (`docs/lavoro-svolto/M9/pagina-di-ingresso.md`).

## I controlli online

### Senza accesso, da una finestra privata

| Controllo | Esito |
|---|---|
| `/` | la home nuova, con «Oggi non ci sono ancora dati sull'affollamento»: giusto, la fiera è il 18–20/12 e oggi non ci sono letture vere |
| `/api/affollamento` | `404` |
| `/?origine=simulatore&giorno=2025-12-20` e `/api/affollamento?origine=simulatore&giorno=2025-12-20` | sempre «nessun dato» e `404`: i parametri sono ignorati, nessun avviso e nessun numero |
| `/api/presenze` | `401` |
| I link | «Accedi» in testata e le tre schede dell'area riservata (Gestione, Portale degli espositori, Cruscotto dello staff) aprono le pagine giuste, tutte `200` |

La task parla di **quattro** link dell'area riservata. Con M9 - T27 (decisione dell'8/12,
`docs/decisioni/2026-12-08-home-pubblica-come-il-prototipo-di-alessio.md`) l'accesso sta solo in testata e l'area
riservata ha tre schede. Ho controllato tutti e quattro i collegamenti: «Accedi» e le tre schede.

### Con `demo.staff`

- **Il simulatore:** l'ho lanciato su Azure con il sì di Firas, per il 20/12/2025 dalle 13:00 alle 13:05 a velocità 5.
  Prima, `--azzera --non-locale --senza-salvare` dava 0 righe da togliere. Risultato: 68 letture mandate, 68
  accettate, 0 già viste, 0 scartate; 210 visite registrate, 0 rifiutate.
- **L'anteprima** `/?origine=simulatore&giorno=2025-12-20`: «SIMULATO · DATI DELLE 13:05», l'avviso giallo «Anteprima
  con dati simulati, non è la situazione reale» e i livelli dei tre padiglioni.
- **La risposta di `/api/affollamento`** con gli stessi parametri contiene solo `giorno`, `ora_dati`, `origine` e, per
  ogni padiglione, `padiglione`, `nome` e `livello`. **Nessun campo numerico**: niente `presenti`, `capienza` o
  `percentuale`.
- **L'azzeramento:** subito dopo il controllo, `--azzera --non-locale` ha cancellato:

  | Tabella | Righe cancellate |
  |---|---|
  | quarantena delle letture e delle visite simulate | 0 |
  | `pulito.ingresso` | 68 |
  | `grezzo.ingressi_api` | 68 |
  | `pulito.visita` | 210 |
  | `grezzo.visite_api` | 210 |

  La prova a vuoto dopo (`--senza-salvare`) dà 0 in tutte le tabelle. Restano uguali prima e dopo:
  - 102.746 ingressi reali;
  - 2.504 righe di `pulito.visita_oraria` (54 sono i dati demo con origine simulatore);
  - 9 visite dall'API non simulate;
  - 105 righe di quarantena delle altre fonti.

### Da un telefono vero

**iPhone 15 Pro, Safari, senza accesso:**
- la home si legge senza zoom e non scorre di lato;
- «Oggi non ci sono ancora dati sull'affollamento» si vede;
- la testata sta su una riga e i pulsanti sono comodi da toccare;
- anche la pagina di accesso si vede bene.

Non ho potuto guardare la mappa 3D su un telefono vero: senza dati di oggi non compare. Si vedrà con i dati della fiera
o nell'anteprima del simulatore con lo staff.

## L'accesso degli utenti demo

La mattina del 9/12 nessun utente demo riusciva a entrare: il login rispondeva `401` «Email o password sbagliate».
Server e CSRF funzionavano.

**La causa** non era nel jar. Tra il jar di M9 - T15 e `cd45c35` il login, l'impronta delle password e le variabili
non sono cambiati: nel Java c'è solo l'apertura di `GET /api/affollamento`, e `application.properties`, le migrazioni
e gli script degli utenti sono uguali. Le password sono impronte bcrypt nel formato `{bcrypt}$2a$12$…` in
`accesso.utente.password_hash`. Il problema era nelle password:
- fino al 7/12 tutti gli utenti demo avevano **la stessa password**;
- la rotazione del 7/12 (`docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md`) ha dato a ognuno una password
  temporanea diversa, dalla Gestione;
- con la password comune di prima, quindi, nessuno entrava.

**La soluzione:** con il sì di Firas, Vincenzo è entrato come `demo.approvatore` e ha reimpostato dalla Gestione
(«Nuova password») le password degli utenti demo. Poi ha provato l'accesso con ognuno. Le password le ha il team:
non sono scritte qui.

## Messaggi

Il 9/12 Vincenzo manda i messaggi qui sotto (il testo è nella pull request):
- **ad Alessio Bonina (M9 - T19).** `/` è la home pubblica nuova con l'affollamento, non più la pagina con i quattro
  link. `docs/lavoro-svolto/M8/istruzioni-pc-demo.md` e `docs/lavoro-svolto/M8/piano-b-senza-rete.md` dicono ancora
  che gli utenti demo hanno tutti la stessa password: su Azure non è più vero dal 7/12, e vale solo per il database
  locale del piano B.
- **ad Andrea Comin (M9 - T2).** Il pacchetto di consegna contiene il jar di M9 - T15: va aggiornato con il jar nuovo
  (dimensione e SHA-256 sopra).

## Cosa resta aperto

1. **Pacchetto di consegna (M9 - T2, Andrea Comin):** sostituire il jar con quello nuovo e aggiornare l'impronta.
2. **Istruzioni della demo (M9 - T19, Alessio):** dire che `/` è la home pubblica; correggere la frase sulla «stessa
   password» negli storici di M8 citati sopra (o rimandare a questo file), e dire chi ha le password nuove.
3. **Azure fermo:** dopo le 12:00 del 9/12 Azure non si cambia più fino all'11/12. La prova generale (M9 - T20) e la
   presentazione si fanno sullo stato pubblicato qui.
4. **Android:** provato solo un iPhone. La mappa 3D su telefono si vedrà con i dati veri dal 18/12.
