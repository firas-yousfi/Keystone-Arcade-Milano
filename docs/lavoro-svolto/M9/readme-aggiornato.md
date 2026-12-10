# README aggiornato – M9-T13

## Modifiche effettuate

Il README è stato allineato alle decisioni del 2 dicembre 2026:
- consegna del sistema a Factory Studios prevista per l'11 dicembre;
- nessuna installazione in una sandbox ITS o in un altro ambiente del team;
- indisponibilità delle app e dei flussi nell'ambiente Power Platform Developer dal 15 dicembre;
- API e database restano su Azure; gestione e costi successivi alla consegna da concordare con Factory Studios.

È stato mantenuto il collegamento alla documentazione della consegna (`trasloco.md`), che compare una sola volta, nella tabella della documentazione.

### Correzione del 7 dicembre (Firas Yousfi)

La prima versione di questo documento diceva che il testo sulle letture QR in uscita era stato aggiornato, ma nel README non c'era nessuna riga sulle uscite e nemmeno sulle date e sul listino 2027. Nei «Limiti noti e aspetti da completare» ci sono ora due righe in più:
- **Uscite:** il cliente ha detto al SAL 2 che il QR è letto all'entrata e all'uscita, ma i dati delle uscite non sono arrivati e il sistema non le usa; con quei dati la presenza sarebbe una misura (opzione B dell'8/11). Non c'è scritto che il sistema le usa.
- **Date e listino 2027:** sono provvisori perché il cliente non ha risposto (`esito-sal2.md`); si cambiano dalla pagina di gestione, senza toccare il codice.

## Controlli

Eseguiti il 7/12 sul README di questo ramo:
- `grep -c -i sandbox README.md`: 0; `grep -c trasloco.md README.md`: 1.
- Nessuna corrispondenza per il nome dello strumento di assistenza e del suo produttore, né per `password *[:=]`; nessun indirizzo email e nessun indirizzo diverso da `http://localhost:8080`.
- Tutti i file e le cartelle citati esistono (script `db/applica.sh`, `db/da-zero.sh`, `api/arcade/avvia.sh`, i `LEGGIMI.md`, le cinque pagine web, `power-bi/arcade-direzione.pbix`, `power-platform/ARCADE` e `connettore`, `trasloco.md`); `caricamento/package.json` ha gli script `simulatore` e `demo` e richiede Node 20.12; l'API usa Java 25 Temurin nel container Docker.
- Le date e il listino 2027 scritti nel README sono quelli di `esito-sal2.md`.

## Lettura esterna

Il README è stato letto il 7/12 da Firas Yousfi, team lead: **non è una persona che non conosce il progetto**, come chiede il terzo punto di «Fatto quando». Per decisione di Firas, questa lettura conta come lettura esterna. Che cosa ha capito e dove si è bloccato non è stato scritto, e Firas non ha chiesto altre correzioni oltre a quelle di questa pull request. Una lettura di chi è davvero estraneo al progetto non c'è stata.

## Decisioni e punti aperti

- Le decisioni successive alla consegna dell'11 dicembre spettano a Factory Studios.
- La gestione e il pagamento delle risorse Azure dopo la consegna devono essere concordati.
- Le modalità di raccolta e trasmissione dei dati QR in uscita devono essere chiarite; finché non arrivano, il sistema non cambia (decisione di Firas del 7/12, `esito-sal2.md`).
- La lettura del 7/12 è di Firas e conta come esterna per sua decisione; se serve una lettura di chi non conosce il progetto, resta da fare.
