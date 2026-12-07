# M9 - T15 · Pagina d'ingresso dell'API

Autore: Vincenzo Angellotti (BID) · fatto il 5/12/2026 · ramo `m9-t15-pagina-d-ingresso-dell-api`

## Cosa ho fatto

- `api/arcade/src/main/resources/static/index.html`: la pagina che si vede aprendo l'indirizzo base dell'API, al
  posto di «Risorsa non trovata.». Ha il titolo «ARCADE Milano», una riga che dice cos'è e quattro link relativi,
  ognuno con una riga su chi lo usa: `accedi.html` (tutti), `gestione.html` (ufficio vendite e amministrazione),
  `portale.html` (espositori), `cruscotto.html` (staff). Per `scansione.html` c'è solo una frase: si apre dal QR
  dello stand, quindi non ha un link. Stessa struttura di `accedi.html` (barra, `main.accesso`, `panel`, `note`), solo
  `css/arcade.css`, nessun JavaScript e nessuna libreria nuova.
- `api/arcade/LEGGIMI.md`: la frase «Si entra da `/accedi.html`: `/` da sola risponde "Risorsa non trovata."» ora dice
  che `/` mostra la pagina d'ingresso e che un percorso `/api/…` sconosciuto risponde ancora `404` in JSON.
- `AccessoTest.java`: il test `indirizzoBase_mostraLaPaginaDIngresso_eL_apiSconosciutaResta404`. Senza chiave né
  sessione, `GET /` risponde 200 e porta a `index.html`, `GET /index.html` contiene i quattro link, e
  `GET /api/non-esiste` (con la chiave) risponde ancora 404 con «Risorsa non trovata.».
- Non ho toccato la sicurezza: `GET /` e `GET /*.html` erano già pubblici (`ConfigurazioneSicurezza.java`). Ogni
  pagina chiede l'accesso come prima.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| `bash prova.sh -Dtest=AccessoTest` | 15 test, 0 falliti, compreso quello nuovo |
| `bash prova.sh` (tutti i test) | 379 test, 377 passano, 2 falliscono (`ApprovazioneTest` e `Contratto120Test`). Non dipendono da questa task: vedi «Cosa resta aperto» |
| API in locale con `ARCADE_COOKIE_SICURO=false bash avvia.sh`, `curl` su `/` senza chiave né cookie | 200, `text/html`, titolo «ARCADE Milano» |
| `curl` su `/accedi.html`, `/gestione.html`, `/portale.html`, `/cruscotto.html` | 200 per tutte, ognuna con il suo titolo |
| Browser senza sessione (`GET /web/sessione` risponde 401): apro `/`, clicco «Accedi» | arriva a `accedi.html` (riquadro «Entra») |
| Stesso browser: clicco «Gestione», «Portale degli espositori», «Cruscotto dello staff» | ogni link carica la sua pagina (`gestione.html`, `portale.html`, `cruscotto.html`: 200), che senza sessione rimanda a `accedi.html` come prima |
| `/api/non-esiste` dal browser e con `curl`, senza chiave | 401 in JSON «Non autenticato: manca la chiave o l'utente.», come prima: senza chiave non si dice se il percorso esiste |
| `/api/non-esiste` con la chiave giusta e un'email inventata | 403 in JSON «Utente non riconosciuto: non ha un ruolo.» |
| `grep -c '@' index.html` | 0 |
| `grep -c azurewebsites index.html` | 0 |
| `grep -c http index.html` (indirizzi interi) | 0 |
| Chiavi o password in `index.html` | nessuna: c'è solo la parola «password» nella frase «si entra con email e password» |
| `bash prova.sh package`, dopo aver portato `main` (con la PR #301) nel ramo | 379 test, 0 falliti, BUILD SUCCESS; il pacchetto `target/arcade-0.0.1-SNAPSHOT.jar` contiene `static/index.html`, `static/gestione.html` e `regole-tornelli/03-regole.sql` |
| Jar locale e jar pubblicato su Azure: dimensione e SHA-256 | coincidono: 28.590.210 byte, SHA-256 `FCC93392B76EE77AA76DA52900A2C942848E1E641FA9A6076F90BEA6D72C06CB` |
| Su Azure, dopo la pubblicazione: `/` | 200, pagina «ARCADE Milano» con i quattro link |
| Su Azure: clic su «Accedi» | apre `accedi.html` |
| Su Azure: clic su «Gestione», «Portale degli espositori», «Cruscotto dello staff» senza accesso | ognuno carica la sua pagina e rimanda ad `accedi.html`, come prima |
| Su Azure: `/api/non-esiste` senza chiave | 401 in JSON, come prima (il 404 con la chiave è provato dai test) |
| Su Azure: accesso con l'utente di prova `demo.staff` | entra come «Demo Staff» e si apre il cruscotto dello staff: con il giorno di oggi mostra «Nessun dato per il giorno richiesto.», come previsto; con il 20/12/2025 mostra i dati |

**Rimetti il difetto.** Ho tolto per prova il link a `portale.html` da `index.html`: `bash prova.sh -Dtest=AccessoTest`
dà 1 test fallito su 15, proprio il nuovo, perché manca `href="portale.html"`. Ho rimesso il link (file identico alla
copia fatta prima, `cmp` senza differenze) e il test è tornato verde.

## Cosa ho deciso

- **La ripubblicazione su Azure.** Firas ha deciso il 5/12 che la ripubblicazione su Azure la fa Vincenzo, dopo
  l'unione in `main` e prima dell'esportazione di M9 - T2 (domenica 6/12).
- **La pubblicazione su Azure.** Vincenzo non ha l'accesso ad Azure: l'API l'ha pubblicata Andrea Asselle il
  5/12/2026, con il deploy iniziato alle 16:40 e finito alle 16:42, esito `RuntimeSuccessful` (1 istanza riuscita,
  0 fallite). Il jar pubblicato è quello costruito su questo ramo con `bash prova.sh package`, prima dell'unione in
  `main`: dimensione e SHA-256 coincidono con il jar locale. Dopo la pubblicazione Vincenzo ha fatto i controlli
  online scritti in «Come l'ho provato».
- **Il test controlla `/` e `/index.html` separatamente.** MockMvc non segue l'inoltro che Spring Boot fa da `/` a
  `index.html`: su `/` si controlla il 200 e che porti a `index.html`, i link si leggono da `/index.html`. Nell'API
  avviata davvero `/` mostra la pagina (provato con `curl` e dal browser).
- **Il 404 resta nel test che c'era e nel nuovo.** Il test `percorsoSconosciuto_404_conIlCorpoDellaSpecifica` non
  l'ho toccato. Il nuovo ripete il controllo per legare le due cose: la pagina d'ingresso non cambia il 404 di `/api/…`.
- **Nessun JavaScript e nessun CSS nuovo.** La pagina non chiama l'API e non mostra dati: bastano le classi che ci
  sono già in `css/arcade.css`.

## Cosa resta aperto

1. **I due test di vendita rossi per la data: corretti con la PR #301.** Nello scenario di prova
   (`src/test/resources/scenario.sql`) l'edizione 2026 ha `data_limite_vendite = '2026-12-03'`: dal 4/12 la firma di
   un contratto «oggi» rispondeva 409 «Vendite chiuse: la data limite è passata.» e fallivano
   `ApprovazioneTest.approvato_unPreventivoAl15PassaDaInApprovazioneADaFirmare_eSiPuoFirmare` e
   `Contratto120Test.unContrattoFirmato_nonHaPiuValidoFinoAl`. Con la PR #301 (decisione di Firas del 5/12) i due
   test firmano con `{"data_firma":"2026-11-12"}`, come `FirmaTest`; la data limite resta il 3/12. Dopo aver portato
   `main` in questo ramo, `bash prova.sh package` dà 379 test, 0 falliti, e costruisce il pacchetto. Non resta aperto.
2. **Il 404 di `/api/non-esiste` a mano.** Nel database locale non c'è nessun utente: con la chiave e un'email
   inventata la risposta è 403, e per arrivare al 404 servirebbe creare un utente (`crea-utente.sh`), cioè toccare il
   database. Il 404 con «Risorsa non trovata.» è provato dai due test.
3. **La finestra privata.** L'assistente AI che ha fatto la prova nel browser non apre una finestra privata vera: ho
   usato una scheda senza sessione su `localhost:8080` (`/web/sessione` risponde 401). Prima di unire, Vincenzo
   ripete la prova a mano da una finestra privata.
