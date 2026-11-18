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

1. **Il commerciale** (`npm run commerciale`) sul database condiviso lo carica Andrea Comin, con gli stessi passi:
   prima `--senza-salvare`, mai `--tutto`.
2. **Le visite agli stand e i contatti** si caricano dopo M2 - T12, che oggi non è ancora finita: l'adattatore non c'è.
   Per i contatti 2025 la forma l'ha scelta il team il 16/11 (opzione B, `docs/decisioni/2026-11-16-contatti-2025.md`).
3. **La password di `arcade_admin`** sul database condiviso è debole per un server raggiungibile da Internet: è da
   valutare con il team.
4. **`db/.env.docker-locale` non è nel `.gitignore`.** Oggi chi fa la copia la deve escludere a mano su ogni computer
   (`.git/info/exclude`). Una regola `db/.env.*` (con `!db/.env.example`) nel `.gitignore` la escluderebbe per tutti: è
   una modifica da proporre a Firas, in una pull request a parte.
