# Edizione 2027 e listino 2027, provvisori (M8 - T8)

Scrive nel database l'edizione 2027 e le voci del listino 2027, che servono al rinnovo (M4 - T5, M5 - T3): senza,
`GET /api/stand?edizione=2027` risponde 404 e `POST /api/preventivi` per il 2027 dice che manca il listino.
Cosa ho deciso, come l'ho provato e cosa resta aperto: `docs/lavoro-svolto/M8/edizione-2027.md`.

## Cosa scrive

- Una riga in `pulito.edizione` per il 2027: 17, 18 e 19 dicembre 2027 (venerdì–domenica come il 2026), `date_confermate`
  falso, `data_limite_vendite` quindici giorni prima dell'apertura (2/12/2027). Validità del preventivo, soglie e aliquota
  IVA sono quelle del 2026. `scadenza_prelazione` è il 31/3/2027, provvisoria: l'API la dà in `leggiListino` e l'app e il flusso del
  rinnovo la leggono da lì. **Sono assunzioni, da confermare con il cliente.**
- Le voci di `commerciale.voce_listino` del 2026 copiate con `edizione = 2027`, con i **prezzi del 2026** (da confermare).

Nessuna modifica allo schema. Una sola transazione. Rilanciato non cambia niente, e non sovrascrive mai quello che c'è già:
un'edizione 2027 con le date confermate resta com'è, una voce 2027 con il prezzo cambiato resta com'è.

## Come si lancia

Dalla cartella `caricamento/` (Node.js 20.12 o successivo e `npm ci`), con le credenziali di `db/.env` o nell'ambiente
(`DB_HOST`, `DB_PORTA`, `DB_NOME`, `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE`):

```
node edizione-2027/carica.mjs --stato            # mostra cosa c'è, senza cambiare niente
node edizione-2027/carica.mjs --senza-salvare    # fa tutto e annulla alla fine
node edizione-2027/carica.mjs                    # scrive
node edizione-2027/prova.mjs                     # la prova dello script (su un database di sviluppo)
```

Per Azure serve la connessione cifrata: `DB_SSL=true` (se il controllo del certificato fallisce, `DB_SSL=senza-verifica`).
La password del database non va mai nel repository.
