# Autenticazione di staff ed espositori sul web (M7 - T1)

Preparata il 3/11/2026 per Firas Yousfi. Stato: `[DECISO]` il 3/11/2026: Firas ha scelto A (sezione «Scelta»). La scelta doveva arrivare in tempo per M2 - T3, che scade giovedì 5/11, perché cambia lo schema dei dati (sezione 7); lo schema e il contratto dell'API si congelano venerdì 6/11. Le ore sono stime mie (ASSUNZIONE). Le fonti sono in fondo, consultate il 3/11/2026.

## 1. La domanda

Domanda interna I8 (analisi §11.3): «Autenticazione degli utenti esterni (espositori e staff): "login e ruoli" o chiave condivisa più email?». Vale per due ruoli, `staff` ed `espositore`, che entrano dal web (matrice ruolo × dato, M1 - T3). Non hanno un account del cliente.

Requisiti che la scelta deve rispettare:

- **Un espositore vede solo il suo stand** (commessa p. 2). Nella matrice è la riga 11 («visite al proprio stand», `V*`) e la regola 1 della sezione 3.
- **Il ruolo sta in una tabella utenti in PostgreSQL** (`accesso.utente`) e lo decide l'API, mai l'app.
- Una chiave condivisa è meno sicura delle chiavi personali: se la si sceglie per qualcuno, è un limite noto da scrivere nel README (decisioni del 24/10, §5).

## 2. Cosa non cambia, qualunque sia la scelta

- **Amministratore e commerciale** usano il connector: chiave condivisa `X-Api-Key` più l'email in `X-Utente-Email`; il ruolo lo decide l'API dalla tabella utenti. È già deciso (24/10, §5) e resta un limite noto: chi conosce la chiave può dichiararsi qualunque utente per email.
- **I varchi e il simulatore** scrivono gli ingressi con una chiave dei varchi, che non è un utente.
- **I visitatori** non hanno login: la pagina di scansione usa il codice del biglietto.
- **Le dodici operazioni del connector e il contratto API v1 non cambiano**: il login delle pagine web non fa parte del contratto (operazioni-api, regole comuni) e si documenta nel `LEGGIMI.md` dell'API.

## 3. Le opzioni

| | **A · Login con utenti e ruoli in tabella** | **B · Chiave condivisa più email, anche per il web** |
|---|---|---|
| Come funziona | Ogni utente ha email e password. L'API controlla l'hash e apre una sessione (cookie). Il ruolo e l'espositore vengono dalla riga dell'utente | La pagina manda la chiave condivisa e l'email dell'utente a ogni chiamata, come il connector |
| **Sicurezza** | Le password stanno nel database solo come hash (bcrypt). Una sessione scade. Un espositore può entrare solo con la sua password | **La chiave sta nella pagina**: chiunque apra il portale la vede. L'email non è un segreto: chi digita l'email di un altro espositore vede le sue visite |
| **Cosa vede un espositore** | Solo il suo stand: l'`id_espositore` viene dalla riga dell'utente che ha fatto il login, non da un parametro | Quello dell'email scritta: **il requisito «non vede i concorrenti» non è rispettato**. Si scriverebbe come limite noto, ma resta un requisito del cliente non soddisfatto |
| **Come si crea un utente** | Con uno script (nessuna delle 17 chiamate dell'API crea utenti): per la demo lo fa M8 - T11, per l'edizione uno script che parte dall'anagrafica. Password temporanea, da cambiare al primo accesso | Basta una riga nella tabella con l'email, senza segreto |
| **Come si recupera una password** | Nel piano non c'è un servizio di posta: la prima versione ha il recupero manuale (l'amministratore reimposta con lo script e consegna una password temporanea). Non c'è il «ho dimenticato la password» automatico | Non c'è una password: se la chiave trapela, si cambia per tutti insieme |
| **Lavoro** | Circa 4 h in M7 - T3 (già nelle sue 4 ore) più circa 1 h per la pagina «cambia password» | Circa 1,5 h in M7 - T3 |
| **Limite noto da scrivere** | Recupero password manuale; nessun blocco dopo i tentativi sbagliati nella prima versione (ASSUNZIONE); cookie solo in HTTPS (l'indirizzo è HTTPS, M3 - T1) | La chiave è visibile nel browser e l'email non basta a provare chi è: nessun isolamento fra espositori |

## 4. Cosa dice la documentazione di Spring Security

Il progetto usa Spring Boot 4.1.0 (M3 - T8). Ho letto le pagine della **versione 7.0** del riferimento di Spring Security; quale 7.x porta Spring Boot 4.1.0 lo fissa M3 - T8 con le dipendenze, e M7 - T3 deve rileggere le stesse pagine per quella versione.

- **Password.** Mai in chiaro. Si usa `PasswordEncoderFactories.createDelegatingPasswordEncoder()`: la codifica predefinita è **bcrypt**, e la documentazione dice che i default possono essere aggiornati senza rompere gli utenti esistenti. `BCryptPasswordEncoder` usa un sale casuale di 16 byte e un parametro `strength` da 4 a 31, predefinito 10. La documentazione consiglia di regolare il costo in modo che una verifica richieda circa un secondo sul sistema che si usa. Argon2 c'è, ma richiede BouncyCastle: una dipendenza in più.
- **Sessione.** La stessa pagina consiglia di scambiare la password con una credenziale breve (una sessione) invece di verificarla a ogni richiesta, perché l'hash è volutamente lento. Dopo il login, la protezione contro il furto della sessione («session fixation») è attiva: il comportamento predefinito è `changeSessionId`, cioè il contenitore cambia l'identificatore della sessione.
- **Cosa non ho trovato.** Nelle pagine che ho letto non c'è un recupero password già pronto né un'interfaccia per creare gli utenti: restano lavoro nostro (sezione 7).

## 5. Altre strade, scartate (ASSUNZIONE: non approfondite)

- **Chiave personale per utente.** È di fatto la A, con una password generata dal sistema invece che scelta dall'utente: stesse ore, nessun vantaggio per gli espositori.
- **Link per email, senza password.** Serve un servizio di posta che nel piano non c'è.
- **Account Microsoft del cliente** (Entra ID). Gli utenti esterni non ne hanno uno (decisioni del 24/10, §2).

## 6. Raccomandazione

**A per il web (staff ed espositori), chiave condivisa più email per il connector**: è la proposta di partenza della task.

- È l'unica che rispetta il requisito del cliente: l'espositore vede solo il suo stand perché il server lo sa dal login, non da quello che scrive la pagina.
- Non costa ore in più: sta nelle 4 ore di M7 - T3 e nelle 8 di M7 - T10; l'aggiunta è la pagina «cambia password».
- Il limite della chiave condivisa resta confinato al connector, dove gli utenti sono persone del team che entrano in Power Apps con il loro account Microsoft.

## 7. Conseguenze della scelta A

- **Schema dei dati** (decisione da prendere prima di M2 - T3, in scadenza giovedì 5/11, e del congelamento di M2 - T4, venerdì 6/11). `accesso.utente` non ha oggi nessuna colonna per le password (dizionario, sezione 6). Servono due colonne: `password_hash` (testo, obbligatoria se il ruolo è `staff` o `espositore`, vuota per `amministratore` e `commerciale`, che usano il connector) e `deve_cambiare_password` (booleano, vero alla creazione). Se si aspetta dopo il 6/11 sarà una migrazione nuova e serve l'accordo di Firas.
- **API, M7 - T3.** Pagina e percorso di login e di logout; sessione con cookie; il ruolo e l'`id_espositore` vengono dalla riga dell'utente; l'hash si controlla con il codificatore delegante. Le chiamate del web (`GET /api/presenze`, `GET /api/espositori/me/visite`, `GET /api/classifica`) accettano la sessione; quelle del connector accettano chiave più email; `GET /api/io` le accetta tutte e due. I percorsi di login vanno nel `LEGGIMI.md` dell'API e non nelle dodici operazioni.
- **Cruscotto, M7 - T6.** Pagina di accesso dello staff. Lo schermo unico che si legge da lontano ha un utente `staff` dedicato: la durata della sessione per quel schermo si decide in M7 - T6 (ASSUNZIONE: una sessione per la giornata di apertura).
- **Portale, M7 - T10.** Pagina di accesso, uscita e «cambia password»; l'espositore non sceglie mai lo stand.
- **Demo, M8 - T11.** Gli utenti di prova (staff, due espositori) si creano con lo script, con password di prova scritte nel file di esempio del progetto, mai password vere.
- **README (M8 - T9).** Due limiti noti: la chiave condivisa del connector e il recupero password manuale.

Con la B, scartata: le conseguenze sarebbero le stesse tranne lo schema (nessuna colonna nuova) e va scritto nel README che l'isolamento fra espositori non è garantito; M7 - T10 e la regola 1 della matrice andrebbero riviste.

## Scelta

**Scelta:** A. Login con utenti e ruoli in tabella per staff ed espositori; chiave condivisa più email per il connector (Firas Yousfi, 3 novembre 2026).

**Da fare dopo la scelta**

- **Alessio, in M2 - T3** (giovedì 5/11): le colonne `password_hash` e `deve_cambiare_password` in `accesso.utente`. È scritto nella task.
- **M7 - T3**: implementare la scelta con le pagine della documentazione di Spring Security per la versione del progetto. È scritto nella task.
- **README (M8 - T9)**: i limiti noti, cioè la chiave condivisa del connector (sezione 2) e quelli dell'opzione A (sezione 3).

## Fonti (consultate il 3/11/2026)

- Spring Security, archiviazione delle password: <https://docs.spring.io/spring-security/reference/7.0/features/authentication/password-storage.html>
- Spring Security, `BCryptPasswordEncoder` e gli altri codificatori: <https://docs.spring.io/spring-security/reference/7.0/features/integrations/cryptography.html>
- Spring Security, gestione delle sessioni e protezione dal furto di sessione: <https://docs.spring.io/spring-security/reference/7.0/servlet/authentication/session-management.html>
- Documenti interni: `docs/lavoro-svolto/M1/matrice-ruolo-dato.md`, `docs/lavoro-svolto/M1/operazioni-api.md`, `docs/lavoro-svolto/M2/dizionario-dati.md` (sezione 6), `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` (§2 e §5).
