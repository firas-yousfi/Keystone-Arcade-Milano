# M9 - T29 · Rifinitura delle pagine interne

Fatto l'8/12 da Alessio (BID). Task: `docs/task/M9/M9-T29-rifinitura-delle-pagine-interne.md`, issue #326, ramo `m9-t29-rifinitura-delle-pagine-interne`.

## Cosa ho fatto

Ho guardato le pagine interne con il tema F (accesso, scansione, Gestione, cruscotto) a 360 px e, per Gestione, a più larghezze, cercando testi sovrapposti o tagliati, scorrimento orizzontale e componenti che stonano con il resto. Le pagine erano già in buono stato. Ho trovato un solo difetto che si vede: il pulsante «Scegli file» dei moduli di caricamento (Gestione, scheda Listino) era il grigio standard del browser e non seguiva lo stile degli altri pulsanti del tema.

La correzione è una regola in `api/arcade/src/main/resources/static/css/tema-f.css`, nella sezione «Moduli e pulsanti»: il pulsante prende gli stessi colori, bordo, angoli e carattere dei pulsanti del tema, usando solo le variabili già presenti (`--ink`, `--soft`, `--line`, `--f-body`). Non ho toccato JavaScript, Java, `arcade.css`, `index.html`, `affollamento.*`, `mockup/`, né id, nomi, `aria` e dati nell'HTML. Niente animazioni, sfocature o font da internet.

## Prima / dopo

| Dove | Cosa si vedeva | Cosa ho cambiato |
|---|---|---|
| Gestione, scheda Listino, campo «File CSV» | Il pulsante «Scegli file» era grigio di sistema, diverso dai pulsanti del tema | Regola `input[type="file"]::file-selector-button` con i colori del tema; il campo non supera mai la larghezza della scheda (`max-width: 100%`) |

Schermate in `docs/lavoro-svolto/M9/immagini/`:

- prima, 360 px: `rifinitura-gestione-listino-prima-360.png`
- dopo: `rifinitura-gestione-listino-dopo-320.png`, `-360.png`, `-768.png`, `-1280.png`, `-1440.png`

Le schermate sono fatte con gli strumenti di sviluppo del browser in modalità dispositivo, con la larghezza nominale indicata nel nome; la dimensione in pixel del file può differire perché l'anteprima è ridotta.

## Come l'ho provato

- API in locale con `bash avvia.sh` (Docker acceso), database locale, mai Azure. Pagine lette dopo ogni riavvio con Ctrl+F5.
- Utenti di prova: un amministratore (`admin.t29`), creato con `crea-utente.sh`; staff ed espositore (`staff.t29`, `espositore.t29`) sono stati creati e poi tolti prima della fine. Nessuna password nei file.
- Contrasto: `node contrasto-tema-f.mjs` dà «Tutte le 19 coppie sono sopra il minimo»; il valore più basso è 3,82:1 per il bordo dei campi sui riquadri (il minimo per quel caso è 3:1). Tutti i testi sono sopra 4,5:1.
- Test: `bash prova.sh` dà `Tests run: 401, Failures: 0, Errors: 0, Skipped: 0` e `BUILD SUCCESS`.
- Controllo a mano a 360 px delle pagine accesso, scansione (`scansione.html?stand=P1-A12`), Gestione (Listino) e cruscotto (20/12/2025, «Dati reali», parte alta), senza altri difetti visibili. Schermate «prima» a 360 px: `rifinitura-accedi-prima-360.png`, `rifinitura-scansione-prima-360.png`, `rifinitura-cruscotto-prima-360.png`. Accesso a 320 px: `rifinitura-accedi-dopo-320.png`.

## Cosa non ho potuto provare

- Il portale dell'espositore: non ho creato un utente espositore per le schermate finali. La regola nuova riguarda solo i campi di tipo file; il portale non ne ha, per quanto ho visto, ma non l'ho verificato.
- Le schermate «prima» a 1280 px e le schermate «dopo» a 320, 768, 1280 e 1440 px delle pagine diverse da Gestione.
- Il cruscotto a 360 px solo nella parte alta; la parte dei grafici l'ho vista a circa 776 px.
- Safari, Firefox e telefono vero.

## Cosa resta aperto

- Il pulsante «Attiva la fotocamera» (pieno e chiaro) e «Registra la visita» (solo bordo) della pagina di scansione hanno stili diversi per azioni dello stesso peso: lasciato com'è, da decidere.
- A 360 px l'intestazione del cruscotto occupa quattro righe e lascia poco spazio sopra ai grafici: si potrebbe compattare, ma non è un difetto che taglia o sovrappone testi.
- Nota sull'ambiente di prova: su un database locale creato prima di cambiare le password in `db/.env`, l'accesso web e `prova.sh` falliscono con «password authentication failed» per `ruolo_api` e `arcade_admin`, e l'accesso mostra «Email o password sbagliate» anche con la password giusta. Si risolve allineando le password dei ruoli a quelle del `.env` (`ALTER ROLE`). Sullo stesso database mancava la migrazione V021, che serve per creare l'amministratore con password.

## Dati

Non ho usato dati del cliente. Nelle schermate non ci sono dati personali, solo pagine con valori di esempio. Gli utenti di prova sono stati tolti dal database locale con `DELETE FROM accesso.utente WHERE email LIKE '%t29%'` (ultima volta `DELETE 1`); nel database locale restano 5 utenti, che non sono quelli di questa prova. Non ho il conteggio degli utenti di prima di cominciare, quindi non posso dimostrare che il numero sia uguale a quello iniziale.
