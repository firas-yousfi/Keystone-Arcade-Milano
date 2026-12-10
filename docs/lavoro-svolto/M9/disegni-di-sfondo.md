Autore: Firas Yousfi (BID) · fatto il 10/12/2026 · ramo m9-t32-disegni-di-sfondo

# M9 - T32 · Disegni di sfondo nel sito

## Cosa ho fatto

- Quindici immagini `.webp` (circa 1,2 MB in tutto) in `static/immagini/disegni/`. Ogni pagina ne scarica due.
- In `index.html`, `accedi.html`, `portale.html`, `cruscotto.html` e `gestione.html`, dentro `.fondo`: un velo scuro e
  le immagini. La scansione non è cambiata.
- `comune.css`: come si vedono i disegni (telefono e computer) e tre colori nuovi per il velo e il contorno.
- `gestione.css`: la coppia della scheda aperta; le linguette non scelte hanno il fondo pieno.
- `affollamento.css`: un fondo scuro dietro il titolo «Area riservata», che sul computer finiva sopra un disegno.

Scelta, pagine e rischi: `docs/decisioni/2026-12-10-disegni-di-sfondo.md`.

## Come l'ho provato

Sito in locale (`avvia.sh` sul database `arcade_anteprima`), Firefox senza finestra, con tre utenti di prova
(`amministratore.t32`, `espositore.t32`, `staff.t32`) cancellati alla fine: 5 utenti prima e 5 dopo.

| Controllo | Esito |
|---|---|
| `bash prova.sh package` | BUILD SUCCESS, 405 test, 0 falliti, 0 errori |
| `node contrasto-tema-f.mjs` | 23 coppie su 23 sopra il minimo, uscita 0 |
| Dieci schermate (home, accesso, scansione, cinque schede della Gestione, portale, cruscotto) | ognuna con la sua coppia, la scansione senza |
| Larghezze 390, 768, 1024, 1366, 1536 e 1920 px | nessuno scorrimento di lato; l'altezza delle pagine non cambia con i disegni |
| Contrasto del testo misurato sui pixel, con e senza disegni | nessun testo scende sotto il minimo per colpa dei disegni |
| Console del browser | nessun errore |

La misura sui pixel ha trovato un difetto, corretto: «Area riservata» scendeva a 2,3:1 (minimo 3) sopra un disegno.

Non ho provato: la larghezza di 320 px, lo zoom al 200%, un telefono vero.

## Il pacchetto consegnato il 10/12

<!-- solo team -->
Costruito con `bash prova.sh clean package` (405 test, BUILD SUCCESS) da `main` più le modifiche di questa task, allora
non ancora nel repository (scelta di Firas; sono in `main` dal 10/12, pull request #355): `arcade-0.0.1-SNAPSHOT.jar`, 29.910.670 byte, SHA-256
`21bbf3e2d1e3dfdb0f63e69141e478a84e3ae32957523331d62e4f3c97a5495e`.
<!-- fine solo team -->

Provato avviando il solo jar sul database locale: pagine pubbliche `200`, dati chiusi senza accesso (`401`), ogni ruolo
vede solo il suo (`403` sul resto), e presenze, visite dello stand, utenti e listino dell'API uguali a quelli del
database.

## La pubblicazione su Azure

- **Chi e quando:** Firas Yousfi,<!-- solo team --> dalla Cloud Shell con `az webapp deploy --type jar`,<!-- fine solo team --> il 10/12 alle 16:25 (15:25 UTC).<!-- solo team -->
  Prima del comando la dimensione e lo SHA-256 del file caricato coincidevano con quelli sopra.<!-- fine solo team -->
- **Esito:** `RuntimeSuccessful`, 1 istanza. Database, impostazioni e chiavi non toccati.
- **Controlli online, senza accesso:** i 46 file delle pagine sono identici a quelli del jar; pagine e disegni `200`;
  `/api/io`, `/api/presenze`, `/web/sessione` e `/web/gestione/utenti` `401`; `/api/affollamento` risponde «Nessun
  dato» come prima. Home e accesso guardati nel browser.

## Cosa resta aperto

- Nel cruscotto i disegni si vedono poco: i riquadri occupano tutta la larghezza.
<!-- solo team -->
- I diritti sui personaggi (vedi la decisione).
<!-- fine solo team -->
- Online, con un accesso vero: Gestione, portale e cruscotto.
