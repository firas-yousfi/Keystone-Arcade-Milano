Autore: Firas Yousfi (BID) · fatto il 6/11/2026 · ramo `m7-t3-api-login-ruoli-accessi`

# M7 - T3 · API: login, ruoli, accessi

Staff ed espositori entrano dal web con email e password, l'API apre una sessione e ognuno vede solo quello che il suo ruolo permette. Amministratore e commerciale continuano a entrare dal connector con la chiave e l'email (decisione del 3/11, M7 - T1, scelta A). Tutto sta in `api/arcade/`; i percorsi, le variabili e i limiti sono in `api/arcade/LEGGIMI.md`, sezione «Il login web».

## Percorsi di login

Non fanno parte delle dodici operazioni del connector: il contratto (1.1.0) non cambia.

| Percorso | Cosa fa |
|---|---|
| `GET /web/sessione` | Chi sono, con la sessione (`nome`, `email`, `ruolo`, `id_espositore`, `deve_cambiare_password`); senza sessione `401`. Fa nascere il cookie `XSRF-TOKEN` |
| `POST /web/login` | Modulo con `email` e `password` e l'intestazione `X-XSRF-TOKEN`. `200` con la risposta di `/web/sessione`; `401` «Email o password sbagliate.», sempre uguale |
| `POST /web/logout` | `204`, chiude la sessione |
| `POST /web/password` | JSON con `password_attuale` e `password_nuova`; `204`, oppure `422` con il motivo. Dopo il cambio l'utente ha di nuovo il suo ruolo |

## Ruoli e cosa vede ognuno

| | amministratore | commerciale | staff | espositore |
|---|---|---|---|---|
| Come entra | connector (chiave + email) | connector | login web | login web |
| `GET /api/io` | sì | sì | sì | sì |
| Listino, stand, espositori, preventivi, contratti, firma, pagamenti, anomalie | sì | sì | no | no |
| Esito dell'approvazione di uno sconto | sì | no | no | no |
| `GET /api/presenze` | sì | no | sì | no |
| `GET /api/espositori/me/visite` | no | no | no | sì |

La tabella viene da `docs/lavoro-svolto/M1/operazioni-api.md` (colonna «Chi può chiamarla») e dalla matrice di M1 - T3. Le regole sono scritte anche per le operazioni che non ci sono ancora: oggi rispondono `404` (ruolo ammesso, chiamata che arriva con le task successive) o `403` (ruolo non ammesso).

**L'espositore e il suo stand.** `GET /api/espositori/me/visite` (M7 - T7) non avrà un parametro che scelga lo stand: l'espositore è quello della sessione, `utente.idEspositore()` (criterio CA-42). Le altre chiamate che lascerebbero chiedere uno stand (`GET /api/stand` e le altre commerciali) sono dei ruoli commerciali: per un espositore è `403`, e la risposta non contiene niente degli altri stand.

## Come creare un utente di prova

Staff ed espositori: `bash api/arcade/crea-utente.sh staff@esempio.test "Staff di prova" staff` oppure `… espositore@esempio.test "Espositore di prova" espositore ESP001`. Lo script inventa una password temporanea (la scrive una sola volta), calcola l'impronta bcrypt dentro un contenitore Docker con la libreria di Spring Security e inserisce l'utente con l'obbligo di cambiare la password. Amministratore e commerciale non hanno password e si inseriscono senza `password_hash`. Gli indirizzi sono finti (`@esempio.test`): nessun dato personale vero. Nei test le password si inventano a ogni esecuzione e nel database finiscono solo le impronte.

## Cosa ho fatto

- **Login e sessione** con Spring Security: `formLogin` su `POST /web/login`, `logout` su `POST /web/logout`, risposte JSON con il corpo `{"errore": "..."}`. Il controllo della password è un `DaoAuthenticationProvider`, che con un utente sconosciuto fa lo stesso lavoro di bcrypt, così il tempo di risposta non dice quali email esistono.
- **Password.** Solo impronte bcrypt nel formato `{bcrypt}…`, costo 12 per le password nuove (`ARCADE_PASSWORD_COSTO`). Il codificatore accetta soltanto bcrypt: un'impronta con un altro prefisso, come `{noop}` (la password in chiaro), non è mai accettata.
- **Sessione e cookie.** `ARCADE_SESSIONE`, `HttpOnly`, `Secure`, `SameSite=Strict`, mai nell'indirizzo, 12 ore dall'ultima richiesta. Al login l'identificatore cambia. Le chiamate del connector e le risposte `401` non creano sessioni.
- **CSRF** per chi si identifica con il cookie: token nel cookie `XSRF-TOKEN`, rimandato in `X-XSRF-TOKEN` (la ricetta della documentazione di Spring Security per le pagine JavaScript). Non si applica a chi manda la chiave del connector né a chi non ha il cookie di sessione; il login lo richiede sempre.
- **Chiave del connector e login web convivono.** `FiltroChiaveApi` ora autentica solo `amministratore` e `commerciale`: con la chiave e l'email di uno staff o di un espositore si riceve lo stesso `403` di un'email sconosciuta, così chi ha la chiave non può spacciarsi per un espositore né scoprire chi è staff. Una richiesta con la chiave è una chiamata del connector qualunque sessione abbia.
- **Password temporanea.** Chi ha `deve_cambiare_password` vero non ha il suo ruolo ma solo l'autorità `PASSWORD_DA_CAMBIARE`: può chiedere chi è, cambiare la password e uscire; il resto è `403` «Devi cambiare la password prima di continuare.».
- **Cambio della password:** serve la password attuale; la nuova ha da 10 caratteri a 72 byte ed è diversa dall'attuale; la sessione prende un identificatore nuovo.
- **La matrice dei ruoli** per tutte le operazioni (anche quelle che arrivano dopo) in `ConfigurazioneSicurezza`; pagine statiche pubbliche (solo `GET`).
- **Decisione sulle pagine web** (`docs/decisioni/2026-11-06-tecnologia-delle-pagine-web.md`): pagine statiche con JavaScript (opzione B), **proposta in attesa della conferma di Firas**.
- **Test.** 84 test (erano 40): `LoginWebTest` (18), `PasswordWebTest` (11), `RuoliWebTest` (10), `PagineStaticheTest` (3) e quelli già esistenti, aggiornati. `SessioneWeb` è un browser finto con cookie, sessione e token.
- **Script:** `api/arcade/crea-utente.sh` e `api/arcade/strumenti/Impronta.java`.
- **Note «Novità del 6/11»** in M7 - T4, T6, T7, T8, T9, T10 e M8 - T11.

## Come l'ho provato

Su Docker, PostgreSQL 18.6, `eclipse-temurin:25-jdk`.

| Controllo | Esito |
|---|---|
| `bash api/arcade/prova.sh` (il `./mvnw test` della task, dentro Docker) | `BUILD SUCCESS`, 84 test, 0 falliti |
| Login giusto, password sbagliata, utente sconosciuto, disattivato, senza password, impronta senza bcrypt | Login giusto `200` con il ruolo; tutti gli altri `401` con lo stesso messaggio e senza sessione. Un utente con `{noop}` nel database non entra nemmeno con la sua «password» |
| Nessuna sessione | `401` su `/api/io` e su `/web/sessione`; nessuna sessione né cookie né dopo un `401` né dopo una chiamata del connector |
| Ruolo non ammesso | `403` «Il tuo ruolo non può fare questa operazione.» per staff ed espositore su listino, stand ed espositori e su tutte le operazioni del connector; per commerciale ed espositore su `/api/presenze`; per tutti tranne l'espositore su `/api/espositori/me/visite` |
| L'espositore A chiede lo stand di B | `GET /api/stand`, `?padiglione=P1` e con l'edizione: `403`, e il corpo non contiene niente di P1-A02, C2026 o ESP002. Vale anche al contrario per B |
| La chiave del connector per le dodici operazioni | Amministratore e commerciale passano con la chiave (le tre operazioni scritte: `200`; le altre: `404`, ammessi ma non ancora scritte); la CSRF non li ferma |
| Password nel database | Solo impronte `{bcrypt}$2…`; dopo un cambio l'impronta è diversa e non contiene la password |
| **Rimetti il difetto, dodici volte** (una riga cambiata, `prova.sh`, file rimesso; il controllo senza difetti passa con 84 su 84) | Fermati dai test: la password con un prefisso sconosciuto (`{noop}`) accettata; niente protezione CSRF (4 test falliti); la chiave del connector valida anche per staff ed espositori; «le mie visite» aperte a ogni utente; le presenze aperte a ogni utente; **un controllo di ruolo tolto su listino, stand ed espositori** (come chiede la task, 6 falliti); il cambio password che non controlla la password attuale; la password temporanea che dà già il ruolo; la password nuova salvata in chiaro; una risposta `401` che crea una sessione (3 falliti); il filtro del cookie del token tolto (32 falliti). **Il dodicesimo, «un utente sconosciuto ha un messaggio diverso», passava**: le difese contro la scoperta delle email sono due (Spring Security nasconde «utente non trovato» e il gestore scrive sempre lo stesso messaggio) e un guasto solo non cambia nulla. Togliendo tutte e due le difese i test falliscono (2 test), quindi il test c'è |
| **Prova a mano con `curl`** su un'API vera in Docker (come in esercizio: ruolo `ruolo_api`, chiave dall'ambiente, cookie `Secure`, costo bcrypt 12) su un database usa e getta, con tre utenti creati da `crea-utente.sh` | Tutto come atteso. **Cookie veri:** `XSRF-TOKEN` con `Path=/; Secure; SameSite=Strict` (senza `HttpOnly`, perché JavaScript lo deve leggere); `ARCADE_SESSIONE` con `Path=/; Secure; HttpOnly; SameSite=Strict`; il login scrive in ordine la cancellazione del token vecchio, il cookie di sessione e il token nuovo. **Login:** senza token `403`; password sbagliata `401`; giusto `200` con `deve_cambiare_password: true`. **Password temporanea:** `/api/io` `200`, `/api/presenze` e `/api/listino` `403` «Devi cambiare la password…»; password nuova di 5 caratteri `422`; cambio giusto `204`; l'identificatore di sessione cambia; il vecchio non vale più (`401`); `/api/presenze` diventa `404` (ammesso). **Tempi con bcrypt 12:** password sbagliata di un utente vero 0,393 e 0,397 s, utente inesistente 0,399 e 0,397 s; stessa risposta. **Isolamento:** gli espositori A e B vedono ognuno il proprio `id_espositore`; A su `/api/stand`, `?padiglione=P1`, `/api/espositori`, `/api/listino`, `/api/presenze`: `403` senza niente di P1-A02 né ESP002; `/api/espositori/me/visite`: `404` (ammesso). **Connector:** chiave e commerciale `200` (`/api/io`, `/api/stand`), nessun cookie scritto; chiave con l'email dello staff `403`; chiave sbagliata `401`; `POST /api/preventivi` con la chiave e senza token `404` (la CSRF non lo ferma). **Furto di sessione:** login con un cookie di sessione inventato: l'identificatore dopo il login è nuovo e il cookie inventato non apre niente (`401`). **Uscita:** senza token `403`; con token `204` e cookie cancellato; il cookie vecchio poi dà `401`. **Nel database:** `{bcrypt}$2a$12$…`, 68 caratteri, per le tre password temporanee e per quella cambiata; la password temporanea è lunga 24 caratteri. **Log dell'API:** 55 righe, nessuna con la chiave, con la password del database, con le password temporanee o con un'impronta `$2a$` |
| Nel repository non ci sono password né chiavi | `git grep` dei tre valori di `db/.env` nei file tracciati e nuovi: 0 risultati. Le password di prova dei test si inventano a ogni esecuzione |

**Cosa non ho potuto provare.** Il browser vero: la pagina di login la scrive M7 - T10; qui ho provato le chiamate, con un browser finto nei test e con `curl` nella prova a mano.

## Cosa ho deciso

1. **Pagine statiche con JavaScript (B)**, proposta nella decisione dedicata: le tre pagine mostrano dati che arrivano dall'API, la grafica del mockup si riusa, non serve nessuno strumento in più. Resta da confermare.
2. **La chiave del connector vale solo per amministratore e commerciale.** Prima (M3 - T8) valeva per ogni utente attivo. Staff ed espositori hanno una password: lasciare la chiave valida per loro sarebbe stata una porta aperta intorno al login.
3. **Il «403» di «l'espositore A chiede lo stand di B»** vale per le chiamate che lasciano chiedere uno stand, che sono dei ruoli commerciali. Per le visite del proprio stand l'espositore non ha un parametro (CA-42 e `operazioni-api.md`): nessuno stand diverso dal suo si può nemmeno chiedere. Le due fonti (la task e i criteri di accettazione) si conciliano così; M7 - T7 la rispetta.
4. **Una sola catena di sicurezza** per connector e web, invece di due: la differenza sta nel modo di identificarsi e nella CSRF. Un solo posto con la matrice dei ruoli.
5. **L'impronta con un altro prefisso non si accetta.** Il codificatore predefinito di Spring Security accetterebbe `{noop}` e altri formati deboli se qualcuno li scrivesse nel database; qui sono rifiutati.
6. **La sessione dura 12 ore** dall'ultima richiesta: copre una giornata di apertura anche per lo schermo del cruscotto. M7 - T6 la rivede.
7. **Messaggio uguale per ogni login fallito**, perché non si scopra quali email esistono; stesso lavoro di bcrypt per l'utente sconosciuto.
8. **Password nuova da 10 caratteri a 72 byte** (ASSUNZIONE): bcrypt guarda solo i primi 72 byte.
9. **Costo di bcrypt 12** (ASSUNZIONE): la documentazione consiglia circa un secondo di verifica; `ARCADE_PASSWORD_COSTO` lo regola sul computer che ospita l'API.

## Cosa resta aperto

- **Conferma di Firas sulle pagine web** (A, B o C): la decisione è `[PROPOSTO]` con la raccomandazione B.
- **L'amministratore non apre le pagine web.** Non ha una password (vincolo `ck_utente_password_assente` di V006) e il login web è di staff ed espositori. Il cruscotto e il portale sono quindi di staff ed espositori; l'amministratore legge le presenze dal connector e dai report. M7 - T6 scrive «solo il ruolo staff (e l'amministratore) vede il cruscotto» (matrice di M1 - T3): se serve che l'amministratore apra il cruscotto, serve una password per lui, cioè una migrazione nuova (`V009`) con il sì di Firas.
- **Recupero della password manuale** e **nessun blocco dopo i tentativi sbagliati** (limiti noti della decisione del 3/11).
- **Il login non è stato provato con HTTPS vero:** i cookie sono `Secure`; in locale su `http` servono `ARCADE_COOKIE_SICURO=false`. L'hosting in HTTPS è M3 - T1/M9.
- **`POST /api/ingressi` e `POST /api/visite`** non hanno ancora le loro regole di accesso (la chiave dei varchi e il «nessun login»): le scrivono M7 - T4 e M7 - T7; nelle loro task c'è la nota.
- **`GET /api/classifica` e `GET /api/passaporto`** non entrano nella 1.x e non hanno regole.
- **Intestazioni di sicurezza delle pagine** (per esempio una `Content-Security-Policy`): non in questa task.
