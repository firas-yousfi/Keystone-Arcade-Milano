Autore: Firas Yousfi (BID) · scritta il 3/11/2026 · ramo `m7-t1-decisione-autenticazione-staff-ed-espositori`

# M7 - T1 · Decisione: autenticazione di staff ed espositori

La nota di decisione è `docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`: ha le opzioni, la raccomandazione, le conseguenze e la riga «Scelta:». Qui sotto c'è lo storico della task.

## Cosa ho fatto

- Ho riletto la task e i documenti che la riguardano: la matrice ruolo × dato (M1 - T3), le operazioni dell'API (M1 - T5), il dizionario dati (M2 - T1), le decisioni del 24/10 (§2 e §5) e le task che dipendono da questa scelta (M7 - T3, T6, T10).
- Ho scritto due opzioni: **A**, login con utenti e ruoli in tabella (hash della password e sessione), e **B**, chiave condivisa più email anche per il web. Per ognuna: sicurezza, cosa vede un espositore, come si crea un utente, come si recupera una password, ore.
- Ho letto le pagine della versione 7.0 di Spring Security su password e sessioni e ho scritto cosa si usa: codificatore delegante con bcrypt, parametro di costo regolato a circa un secondo, sessione al posto della password a ogni richiesta, protezione dal furto di sessione attiva di default.
- Ho scritto la raccomandazione: **A per il web, chiave condivisa più email per il connector**, e cosa cambia per API, cruscotto, portale, schema dei dati e demo.
- Ho trovato una conseguenza che la task non nomina: `accesso.utente` non ha colonne per le password, e lo schema si scrive e si congela fra il 5 e il 6/11. La scelta va fatta in tempo per M2 - T3.

## Come l'ho provato

- Non c'è codice da provare (la task lo vieta). Ho controllato il contenuto contro i documenti: le colonne di `accesso.utente` (nessuna per password o chiavi), le righe 11 e 16 della matrice, le regole comuni di `operazioni-api.md` (il login del web non fa parte delle dodici operazioni) e le scadenze delle task (M2 - T3 il 5/11, M2 - T4 e il contratto il 6/11, M7 - T3 il 17/11).
- Le frasi sulle password e sulle sessioni sono riprese dalle pagine ufficiali di Spring Security 7.0, consultate il 3/11/2026; i link sono nella nota. La versione esatta di Spring Security di Spring Boot 4.1.0 non l'ho verificata: la fissa M3 - T8.
- Le ore sono stime mie.
<!-- solo team -->
- Il comando della task (`grep -n 'Scelta:' docs/decisioni/*autenticazione-staff-ed-espositori.md`) mostra la riga compilata. Prima della scelta passava anche con «______»: da solo non prova niente, quindi ho controllato che il testo dica A, la data e Firas.
<!-- fine solo team -->

## Cosa ho deciso

**A, il 3/11/2026** (Firas Yousfi): login con utenti e ruoli in tabella per staff ed espositori, chiave condivisa più email per il connector. Motivo: è l'unica che rispetta il requisito «l'espositore non vede i concorrenti», e non costa ore in più. Ho scritto la scelta in M2 - T3 (le due colonne nuove) e in M7 - T3.

**Cambiata in parte il 26/11** (risposte del cliente): anche amministratore e commerciale possono avere una password, per la pagina Gestione (`docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).

## Cosa resta aperto

<!-- solo team -->
- **Alessio aggiunge le due colonne** (`password_hash` e `deve_cambiare_password`) a `accesso.utente` in M2 - T3, in scadenza giovedì 5/11, prima del congelamento del 6/11.
<!-- fine solo team -->
- **Creazione degli utenti. Chiusa il 26/11:** gli utenti li aggiunge l'amministratore dalla pagina Gestione; il primo amministratore si crea con uno script.
- **Recupero password.** È manuale: l'amministratore dà una password nuova dalla pagina Gestione.
- **Schermo unico dello staff.** La sessione dura 12 ore dall'ultima richiesta: con lo schermo acceso non scade (M7 - T6).
<!-- solo team -->
- **Versione di Spring Security.** M7 - T3 rilegge le pagine per la versione che porta il progetto.
<!-- fine solo team -->
