# M3 - T8 · API commerciale, parte 1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 5 |
| **Entro** | martedì 10/11 |
| **Ramo** | `m3-t8-api-commerciale-parte-1` |
| **Dipende da** | M2 - T4, M3 - T1, M3 - T5 |
| **Sblocca** | M3 - T9, M7 - T3, M7 - T4, M7 - T8 |

## Obiettivo

Creare il progetto Spring Boot dell'API, collegarlo al database e scrivere le prime quattro operazioni: chi sono io, leggere il listino, elenco degli stand con il loro stato e anagrafica degli espositori.

## Contesto

- L'API è unico ingresso ai dati per le app (analisi §5.2). Stack del BID: Java e Spring Boot (commessa p. 3). Una sola applicazione ospiterà anche il cruscotto e il portale (M7).
- Spring Boot 4.1.0 (documentazione ufficiale, verificata il 30/10) richiede Java 17 o successivo (fino a 26) e Maven 3.6.3 o successivo, oppure Gradle 8.14 o successivo. Scegli una versione LTS di Java e scrivi quale nel `LEGGIMI.md`.
- Il contratto da rispettare è la specifica congelata (M3 - T5): nomi dei percorsi, campi, errori e header.
- Il ruolo dell'utente lo decide l'API dalla tabella utenti (`accesso.utente`): la chiave condivisa dice «sei un'app autorizzata», l'email nell'header dice chi sei (decisioni §5).
- I dati sono piccoli (135 espositori, 130 stand, 20 voci di listino, circa 200 contratti): le liste si restituiscono intere, senza paginazione (decisioni §5).
- Il database è quello dello schema v1 (M2 - T4), nel posto deciso in M3 - T1. Password e chiave dell'API vengono dall'ambiente, mai dal repository.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Cambia il contenuto di due risposte. `GET /api/listino` restituisce anche i parametri dell'edizione `data_limite_vendite`, `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0,10) e `aliquota_iva` (0,22, da confermare), come nel contratto v1 (M3 - T5). `GET /api/stand`: un preventivo non firmato dopo 30 giorni è scaduto e lo stand risulta libero (stato `libero`), non `in preventivo`.
- **Novità del 6/11 (schema v1 congelato in M2 - T4).** Le migrazioni da `V001` a `V008` di `db/migrazioni/` sono lo schema v1: si cambia solo con una migrazione nuova e il sì di Firas (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`); nomi e tipi sono nel dizionario aggiornato (`docs/lavoro-svolto/M2/dizionario-dati.md`). Per l'API: i parametri che il listino restituisce (`data_limite_vendite`, `validita_preventivo_giorni`, `soglia_sconto_senza_approvazione`, `aliquota_iva`) sono colonne di `pulito.edizione`; `commerciale.contratto.creato_il` la scrive l'API alla creazione del preventivo (il database non ha un valore predefinito e `ruolo_api` può già scriverla); `accesso.ruolo` ha le quattro righe, quindi un utente si crea senza errori di chiave esterna.

## Input

| Cosa | Dove |
|---|---|
| Contratto | `api/specifica/arcade-openapi-2.0.json` (1.0.0) e `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Database | `db/migrazioni/` (schema v1) e dati commerciali caricati (M2 - T9) |
| Hosting | `docs/decisioni/*hosting-dell-api-e-del-database.md` (M3 - T1) |
| Ruoli | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) |

## Cosa produrre

- `api/arcade/`: progetto Spring Boot con Maven (con il Maven Wrapper dentro il progetto), `application.properties` senza segreti, `LEGGIMI.md` (come si avvia, variabili d'ambiente, versioni).
- Operazioni `GET /api/io`, `GET /api/listino`, `GET /api/stand`, `GET /api/espositori` conformi al contratto.
- Test automatici delle quattro operazioni.
- `docs/lavoro-svolto/M3/api-commerciale-parte-1.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t8-api-commerciale-parte-1` da `origin/main` e spingilo.
2. Genera il progetto con Spring Initializr (start.spring.io) dentro `api/arcade/`: Java LTS, Maven, dipendenze Web, Validation, accesso al database (JDBC o JPA: scegli e scrivi il motivo) e driver PostgreSQL. Usa il Maven Wrapper (`mvnw`) così non serve installare Maven.
3. Collega il database con variabili d'ambiente (indirizzo, utente, password).
4. Scrivi il controllo dell'accesso: senza chiave 401; con chiave ma senza utente noto 403.
5. `GET /api/io`: ruolo e nome dell'utente dall'email nell'header. `GET /api/listino`: le voci di `Listino_2026`. `GET /api/stand`: i 130 stand con padiglione, metri quadri, posizione e stato nell'edizione 2026 (libero, in preventivo o venduto). `GET /api/espositori`: l'anagrafica (`id_espositore`, `ragione_sociale`, `partita_iva`, `settore`, `citta`), senza referenti né indirizzi.
6. Scrivi i test: risposta conforme alla specifica per ognuna delle quattro, 401 senza chiave, 403 per utente sconosciuto.
7. Rimetti il difetto: togli il controllo della chiave e controlla che il test lo segnali.
8. Scrivi `docs/lavoro-svolto/M3/api-commerciale-parte-1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Scrivi il `LEGGIMI.md`. Commit, push e pull request.

## Fatto quando

- `./mvnw test` passa.
- `GET /api/listino` restituisce 18 voci e 2 condizioni; `GET /api/stand` restituisce 130 stand, tutti liberi nel 2026 prima dei contratti nuovi. `GET /api/espositori` restituisce 135 espositori, senza referenti né indirizzi. Se M2 - T9 (che carica planimetria e listino) non è ancora pronta, prova con i due fogli caricati a mano nel database di sviluppo, solo per la prova e non nel repository, e scrivilo nel documento.
- Senza chiave la risposta è 401; con utente sconosciuto 403.
- I campi delle risposte coincidono con la specifica 1.0.0.
- Nel repository non ci sono password né chiavi.
- Il file `docs/lavoro-svolto/M3/api-commerciale-parte-1.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
# avvio come da LEGGIMI.md, poi:
curl -s -H 'X-Api-Key: <chiave di sviluppo>' -H 'X-Utente-Email: <utente di prova>' http://localhost:8080/api/listino | head -c 300
```

## Cosa NON fare

- Non mettere password o chiavi nel repository.
- Non cambiare il contratto: se non torna, dillo a Firas e si aumenta la versione.
- Non installare Maven o Java fuori dal progetto senza chiedere (usa il wrapper).
- Non esporre dati personali che la matrice di M1 - T3 non permette.

## Dati

Pulito. Leggi dal commerciale pulito (M2 - T9). Se mancano dati, guarda prima la quarantena

## Consegna

- **Ramo:** `m3-t8-api-commerciale-parte-1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'API risponde con chi sei, il listino e l'elenco degli stand con il loro stato`
- **Pull request:** titolo `M3 - T8 API commerciale, parte 1`. Nel testo scrivi versioni scelte, come hai provato i controlli di accesso e le differenze dal contratto.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T8** …` e aggiungi in fondo alla riga `· fatto il 10/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
