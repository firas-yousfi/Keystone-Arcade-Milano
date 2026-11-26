# Utenti e dati di prova per la demo (M8 - T11)

Crea e toglie con un comando gli utenti e i dati inventati per le prove «prima», «durante» e «dopo» di M8. Il linguaggio è
Node.js, come gli altri adattatori. Cosa fa, gli utenti e cosa resta aperto: `docs/lavoro-svolto/M8/dati-di-prova.md`.

## Cosa serve

- Node.js 20.12 o successivo e le librerie di `caricamento/` (`npm ci`).
- Il database di sviluppo acceso e con le migrazioni fino a V021 (`db/LEGGIMI.md`), con il commerciale già caricato.
  Le credenziali sono quelle di `db/.env`, che non va nel repository.
- Su Azure `pgcrypto` non è consentita (`azure.extensions`): se lo script non riesce ad accenderla calcola le impronte in Node con
  `bcryptjs` (dipendenza opzionale, si installa con `npm ci` o `npm install bcryptjs`) e scrive la stessa forma `{bcrypt}$2a$12$…`.
  La connessione cifrata si chiede con `DB_SSL=true`.
- Una password di demo per tutti gli utenti di prova (amministratori e commerciale la usano per la pagina Gestione): `ARCADE_PASSWORD_UTENTE=...` nell'ambiente. Se manca, se ne inventa una e
  si stampa una sola volta. Mai una password vera, e mai nel repository.

## Come si lancia

Dalla cartella `caricamento/`:

```
npm run demo                 # crea (rilanciato non duplica niente)
npm run demo -- --togli      # toglie tutto
npm run demo -- --stato      # conta i dati di prova e i dati veri, senza cambiare niente
npm run demo:prova           # la prova dello script (crea, rilancia, controlla, toglie, confronta i conteggi)
```

`--senza-salvare` fa tutto e annulla alla fine. Gli indirizzi dei referenti degli espositori di prova sono finti
(`@esempio.test`): per ricevere le e-mail dei flussi imposta `ARCADE_EMAIL_TEAM_1` e `ARCADE_EMAIL_TEAM_2` con indirizzi del team.
