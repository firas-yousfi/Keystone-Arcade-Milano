# M7 - T10 · Portale espositori

Autore: Firas Yousfi (BID). Data: 25/11/2026.

Gli espositori entrano con email e password e vedono le visite del proprio stand: per ora, per giorno e il riepilogo. Le pagine stanno nell'applicazione dell'API (`api/arcade/src/main/resources/static/`), come deciso in M7 - T3: file statici con JavaScript che chiamano l'API.

## Cosa vede l'espositore

| Parte della pagina | Cosa c'è |
|---|---|
| Testa | Il proprio nome utente e «Esci» |
| Il tuo stand | Codice, metri quadri, posizione, padiglione, edizione |
| Riepilogo | Visite totali, giorno di punta, ora di punta, visite nell'ora di punta |
| Visite per giorno | Una barra per giorno con il numero |
| Visite per ora | Barre dalle 9 alle 18, di un giorno o della somma dei giorni (selettore) |
| Stand senza dati | La scritta «nessun dato»: nessun riepilogo, nessun grafico, nessuno zero |

![Accesso](immagini/portale-accesso.jpg)

![Il portale dell'espositore di P1-A12, dati 2025](immagini/portale-p1-a12.jpg)

![Uno stand venduto senza dati](immagini/portale-nessun-dato.jpg)

## Cosa non vede

- Nessun dato di un altro stand, nemmeno sommato: niente classifica, medie o presenze del padiglione.
- La pagina non sceglie uno stand: chiama `GET /api/espositori/me/visite` senza parametri, e l'API prende lo stand dal login.
- Nelle pagine non è scritto nessun dato: HTML, CSS e JavaScript sono pubblici e vuoti, i numeri arrivano solo dalle chiamate.
- Nessun dato di visitatori: le visite sono conteggi per ora.

## Cosa c'è

| File | Cosa fa |
|---|---|
| `accedi.html`, `js/accedi.js` | Accesso, cambio obbligatorio della password temporanea, rimando alla pagina del ruolo. È anche l'accesso del cruscotto (M7 - T6) |
| `portale.html`, `js/portale.js` | Il portale |
| `js/api.js` | Chiamate con la sessione e il token CSRF, comuni alle pagine |
| `css/arcade.css` | Colori e componenti del mockup, chiaro e scuro, computer e telefono |
| `visite/` (Java) | La risposta delle visite ha in più `padiglione`, `mq`, `posizione` del proprio stand (`docs/decisioni/2026-11-25-dati-dello-stand-nel-portale.md`) |

## Come si prova

Serve Docker e `db/.env`. Le prove automatiche, da `api/arcade/`:

```
bash prova.sh
```

Esito del 25/11: 321 prove, 0 fallite. Due sono nuove (i dati del proprio stand; le pagine pubbliche e senza dati) e sono state viste fallire prima di scrivere il codice. La seconda è stata riprovata scrivendo apposta un codice di stand in `portale.js`: fallisce.

A mano, con i dati veri del 2025 in un database a parte (`arcade_anteprima`: migrazioni di `db/`, poi `npm run biglietteria`, `tornelli`, `commerciale`, `visite` con `DB_NOME=arcade_anteprima`):

```
ARCADE_DB_BASE=arcade_anteprima bash crea-utente.sh <email> "<nome>" espositore <id_espositore>
ARCADE_COOKIE_SICURO=false ARCADE_DB_BASE=arcade_anteprima bash avvia.sh
```

Poi `http://localhost:8080/accedi.html`.

| Prova | Esito |
|---|---|
| Espositore di `P1-A12` | 268, 412, 325; totale 1.005; ora di punta sabato 20/12 alle 12:00 con 90 |
| Espositore di `P1-A13` | Solo il suo stand (1.137); nella pagina non compare niente di `P1-A12` |
| Espositore di uno stand senza dati (`P1-A04`) | «nessun dato» (gli stand venduti senza dati sono 26, come atteso) |
| A aggiunge `?codice_stand=P1-A13` all'indirizzo della pagina o della chiamata | Resta `P1-A12` |
| A chiama `/api/stand`, `/api/espositori`, `/api/contratti`, `/api/presenze` | `403` |
| Staff apre `portale.html` | «Questa pagina è solo per gli espositori.» |
| Dopo «Esci», o senza sessione, `portale.html` | Torna all'accesso |
| Password sbagliata; password temporanea; due password nuove diverse | Messaggio; chiede di cambiarla; messaggio |
| Telefono (375 px), chiaro e scuro | Nessuno scorrimento di lato |

## Cosa ho deciso

- **Grafico senza librerie:** barre in HTML e CSS come nel mockup. Niente da indirizzi esterni.
- **Caratteri:** il mockup carica Archivo e IBM Plex Sans da Google; le pagine non caricano niente da fuori e usano quelli di sistema, se i due non sono sul computer.
- **Senza logo:** i file del logo non entrano nel repository (decisione del 6/11). In testa c'è «ARCADE Milano» scritto.
- **Riepilogo:** quattro riquadri come nel mockup, con i tre numeri chiesti dalla task (totale, giorno di punta, ora di punta) e le visite di quell'ora. Il giorno di punta lo calcola la pagina da `per_giorno`; a parità vale il primo, come per l'ora di punta.
- **Selettore del giorno:** parte da «Tutti i giorni», come nel mockup.
- **Un'ora senza registrazioni** mostra un trattino, non zero.
- **Staff:** dopo l'accesso va al cruscotto, aggiunto con M7 - T6 in `js/api.js` (`PAGINE_DEL_RUOLO`).

## Cosa resta aperto

<!-- solo team -->
1. **Azure:** il portale si vede all'indirizzo https solo dopo la ripubblicazione dell'API (Andrea Comin, 27/11). L'utente dell'espositore di `P1-A12` su Azure lo crea Alessio entro il 27/11.
<!-- fine solo team -->
2. **Edizione:** il portale non ha un selettore. Mostra l'ultima edizione in cui l'espositore ha visite: se un espositore avrà visite del 2026 (anche del simulatore), il 2025 non si vedrà più. Dopo il 27/11 aggiungerlo sarebbe una funzione nuova.
3. **Firefox:** queste prove sono state fatte con il motore di Chrome; il portale è stato riprovato in Firefox il 25/11 con il cruscotto (M7 - T6). Il salvataggio delle password in Firefox non è provato.
4. **Radice del sito:** `/` risponde «Risorsa non trovata.»; si entra da `/accedi.html`.
5. **Intestazioni di sicurezza** delle pagine (`Content-Security-Policy`): non fatte, come già segnato in M7 - T3. Le pagine non hanno script o stili scritti dentro l'HTML.
