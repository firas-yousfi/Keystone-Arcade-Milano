# Caricamento di biglietteria e tornelli sul database condiviso su Azure

Autore: Vincenzo Angellotti (BID) · fatto il 18/11/2026 · ramo `documenta-caricamento-su-azure`

Non è una task: è il racconto del primo caricamento della biglietteria e dei tornelli sul database condiviso su Azure
(Azure Database for PostgreSQL), con i passi da ripetere. I passi brevi sono nei LEGGIMI dei due adattatori, nella
sezione «Sul database condiviso su Azure».

## Cosa ho fatto

- Sono partito da `main` aggiornato (commit `c73d961`) e da `caricamento/` ho lanciato `npm ci`. Il codice degli
  adattatori non è cambiato: è lo stesso che carica il Docker locale.
- Ho messo da parte il `db/.env` del Docker locale in `db/.env.docker-locale`. Il `.gitignore` ignora solo `db/.env`:
  `git check-ignore` sulla copia non stampava niente, cioè la copia sarebbe potuta finire in un commit. L'ho esclusa solo
  sul mio computer, in `.git/info/exclude`, e ho ricontrollato con `git check-ignore -v` prima di andare avanti.
- In `db/.env` ho scritto i valori del database condiviso: `DB_HOST`, `DB_PORTA`, `DB_NOME`, `DB_AMMINISTRATORE` e
  `DB_PASSWORD_AMMINISTRATORE`. `caricamento/comune/database.mjs` legge già `DB_HOST` (senza, si collega al Docker locale).
- Ho lanciato tutto con `PGSSLMODE=require`: Azure vuole la connessione cifrata e la libreria `pg` legge la variabile
  dall'ambiente, senza toccare il codice.
- Il primo tentativo si è fermato con `ETIMEDOUT`: il nome del server si risolveva, ma la porta 5432 non rispondeva.
  Era il firewall del server, che non conosceva ancora l'IP pubblico del mio computer. Aggiunto l'IP alle regole, lo
  stesso comando è andato.
- In quest'ordine: `node biglietteria/carica.mjs --senza-salvare`, `npm run biglietteria`, `npm run biglietteria:prova`,
  `npm run tornelli`, `npm run tornelli:prova`. Non ho applicato migrazioni: lo schema sul database condiviso c'era già.
- Non ho caricato il commerciale, le visite né i contatti (sotto, «Cosa resta aperto»).

## Come l'ho provato

I numeri attesi sono quelli dei LEGGIMI dei due adattatori, gli stessi che il giorno stesso ho ottenuto sul Docker
locale. I numeri ottenuti li stampano i due caricamenti e li ricontrollano le due prove, che ricalcolano tutto dai CSV
con un codice a parte e leggono soltanto.

| Controllo | Esito |
|---|---|
| `node biglietteria/carica.mjs --senza-salvare` | uscita 0; 35.719 e 42.556 righe, nessuna in quarantena, annullato alla fine |
| `npm run biglietteria` | uscita 0 |
| Biglietteria: righe nel grezzo, 2024 e 2025 | 35.719 e 42.556 (attese 35.719 e 42.556) |
| Biglietteria: somma di Persone nel pulito, 2024 e 2025 | 42.979 e 51.259 (attese 42.979 e 51.259) |
| Biglietteria: righe in quarantena | 0 |
| `npm run biglietteria:prova` (senza `--tutto`) | uscita 0, «Tutti i controlli sono riusciti» |
| `npm run tornelli` | uscita 0, finestra delle doppie letture 10 s |
| Tornelli: righe nel grezzo, 2024 e 2025 | 46.824 e 55.992 (attese 46.824 e 55.992) |
| Tornelli: letture accettate | 46.594 e 55.736 (attese 46.594 e 55.736) |
| Tornelli: letture rifiutate nel pulito | 195 e 221 (attese 195 e 221) |
| Tornelli: in quarantena (Q-TOR-06, codice assente) | 35 e 35 (attese 35 e 35) |
| Tornelli: doppie letture | 924 e 1.117 (attese 924 e 1.117) |
| Tornelli: presenze | 45.670 e 54.619 (attese 45.670 e 54.619) |
| Tornelli: persone entrate almeno una volta | 41.434 e 49.441 (attese 41.434 e 49.441) |
| `npm run tornelli:prova` (senza `--tutto`) | uscita 0, «Tutti i controlli sono riusciti» |
| `git status` dopo il caricamento | nessun file nuovo da mettere nel repository: `db/.env` e la sua copia sono ignorati |

## Cosa ho deciso

- **Mai `--tutto` sul database condiviso.** `npm run biglietteria:prova -- --tutto` e `npm run tornelli:prova -- --tutto`
  cambiano il database durante la prova: rimettono i difetti, rilanciano e caricano copie con righe sbagliate, e solo
  alla fine ricaricano i file veri. Chi usa il database in quel momento (Power BI, l'API, l'app) vedrebbe numeri
  sbagliati, e se la prova si interrompe a metà i numeri sbagliati restano. Sul database condiviso si lancia solo la
  prova senza `--tutto`, che legge e basta.
- **Prima `--senza-salvare`.** Il primo lancio su un database nuovo è sempre la prova a vuoto: controlla il
  collegamento, il firewall, la password e i numeri, e alla fine annulla tutto. Solo se va si lancia il caricamento vero.
- **L'ordine è biglietteria → tornelli → commerciale.** I tornelli controllano i codici letti ai varchi nella
  biglietteria già caricata: senza, il caricamento dei tornelli si ferma.

## Cosa resta aperto

1. **Il commerciale** (`npm run commerciale`) sul database condiviso: **fatto**, l'ha caricato Andrea Comin.
2. **Le visite agli stand e i contatti**: **fatto** la sera del 18/11, dopo M2 - T12 e con la V012 applicata
   (sezione «18/11 sera: V012, visite e contatti», in fondo).
3. **La password di `arcade_admin`** sul database condiviso è debole per un server raggiungibile da Internet: è da
   valutare con il team.
4. **`db/.env.docker-locale` non è nel `.gitignore`.** Oggi chi fa la copia la deve escludere a mano su ogni computer
   (`.git/info/exclude`). Una regola `db/.env.*` (con `!db/.env.example`) nel `.gitignore` la escluderebbe per tutti: è
   una modifica da proporre a Firas, in una pull request a parte.

## 18/11 sera: V012, visite e contatti

Dopo l'unione di M2 - T12 (#173) ho applicato la V012 sul database condiviso e ho caricato le visite agli stand 2025 e
i contatti 2025, con gli stessi passi del pomeriggio: `db/.env` con i valori di Azure (la copia del Docker locale in
`db/.env.docker-locale`), `PGSSLMODE=require`, mai `--tutto`. Alla fine `db/.env` è tornato al Docker locale.

### Prima, solo letture

In una transazione `READ ONLY`, annullata alla fine:

- **Migrazioni già applicate.** Non c'è una tabella che le registra: `db/applica.sh` applica i file che gli si danno e
  non tiene traccia di quelli già applicati. Le ho riconosciute dalle tabelle e dalle viste che ognuna crea: su Azure
  c'erano V001–V011 (comprese le quattro viste KPI di V011), niente di V012.
- **Ruoli.** `ruolo_api` e `ruolo_analisi` esistono, con login e senza poteri speciali. `arcade_admin` non è superutente
  ma è proprietario di tutti gli schemi e delle tabelle che V012 tocca, e in `kpi` le viste nuove diventano leggibili da
  sole per `ruolo_analisi` e `ruolo_api`.
- **Dati.** Il commerciale era già caricato (130 stand, 135 espositori, 110 contratti 2025 firmati), con biglietteria
  e tornelli. Visite e contatti erano vuoti.

### Come ho applicato V012

`db/applica.sh` non serve per Azure: lancia `psql` dentro il container Docker locale e non usa `DB_HOST`, e `psql` sul
computer non c'è. V012 non ha comandi di `psql` (nessuna riga che comincia con `\`), quindi l'ho eseguita con la
libreria `pg` del progetto e lo stesso collegamento degli adattatori, da uno script temporaneo **fuori dal repository**:

1. **Prova annullata**, come `--senza-salvare`: `BEGIN`, il file V012 intero, 13 controlli, `ROLLBACK`. I controlli:
   le due tabelle e la vista esistono; Q-CON-01 non è più attiva, Q-CON-02 e Q-CON-03 vanno in quarantena, Q-CON-04 è
   una regola; `ruolo_api` legge `pulito.contatto` e `grezzo.contatti_2025`; `ruolo_analisi` legge
   `kpi.stand_senza_dati` e non legge `pulito.contatto`; `pulito.contatto` è vuota e la vista non ha righe (non ci sono
   ancora visite). Dopo il `ROLLBACK` su Azure non c'era niente di nuovo: nessuna delle tre tabelle e le regole Q-CON come
   prima.
2. **`COMMIT`**: lo stesso file in una sola transazione, come fa `applica.sh`, con gli stessi 13 controlli prima di
   confermare. Poi gli stessi controlli in sola lettura.

La vista `kpi.stand_senza_dati` l'ha confermata Firas.

### Come l'ho provato

| Controllo | Esito |
|---|---|
| V012, prova annullata | 13 controlli su 13; dopo il `ROLLBACK` nessuna tabella nuova e regole Q-CON come prima |
| V012, `COMMIT` e ricontrollo in sola lettura | 13 controlli su 13, prima e dopo |
| `node visite/carica.mjs --senza-salvare` | uscita 0; gli stessi numeri del Docker locale, annullato alla fine |
| `npm run visite` | uscita 0 |
| Visite: righe nel grezzo = pulito + quarantena | 2.451 = 2.450 + 1 (attese 2.451 = 2.450 + 1); la riga ha 2 voci in quarantena, Q-VIS-01 e Q-VIS-02 |
| Visite: scansioni nel grezzo e nel pulito | 36.213 e 35.301 (attese 36.213 e 35.301) |
| Visite: fasce mancanti, «nessun dato» | 70 (attese 70) |
| `kpi.stand_senza_dati` | 26: P1 10, P2 5, P3 11 (attesi 26: 10, 5, 11) |
| `npm run visite:prova` (senza `--tutto`) | uscita 0, «Tutti i controlli sono riusciti» (18 controlli) |
| `node contatti/carica.mjs --senza-salvare` | uscita 0; gli stessi numeri del Docker locale, annullato alla fine |
| `npm run contatti` | uscita 0 |
| Contatti: grezzo = pulito + quarantena | 1.707 = 1.684 + 23 (attesi 1.707 = 1.684 + 23): 9 Q-CON-02 e 14 Q-CON-03 |
| Contatti: `primo_contatto_in_fiera` = sì | 1.666, e 18 no (attesi 1.666) |
| Nessuna e-mail nel database | nessuna e-mail del file in 202 colonne di testo; nessun «@» nelle tabelle dei contatti |
| `npm run contatti:prova` (senza `--tutto`) | uscita 0, «Tutti i controlli sono riusciti» (12 controlli) |
| `db/.env` alla fine | di nuovo il Docker locale, senza `DB_HOST` |

### Cosa resta aperto

1. **Contratti: 199 su Azure, 198 in locale.** I 2025 firmati sono 110 in tutti e due, quindi visite, contatti e la
   vista non cambiano. Il contratto in più non l'ho guardato: probabilmente è un contratto 2026 venduto dal sistema. Da
   guardare con chi ha venduto dal sistema.
2. **Applicare una migrazione su Azure** oggi richiede uno script a parte: `db/applica.sh` vale solo per il Docker
   locale. Se le migrazioni su Azure diventano più d'una, conviene che lo script sappia usare `DB_HOST`: da proporre a
   Firas.
3. **V013 su Azure (18/11): Q-COM-11 e Q-COM-13 risultano «non contata»** perché il commerciale non si può rilanciare
   finché il suo controllo finale conta anche i contratti venduti dal sistema (199 invece di 198): dettagli nel punto 4
   di `docs/lavoro-svolto/M2/rapporto-qualita.md`.
