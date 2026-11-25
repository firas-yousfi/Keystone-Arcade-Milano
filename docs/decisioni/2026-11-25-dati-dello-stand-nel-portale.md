# I dati del proprio stand nella risposta delle visite (M7 - T10)

Preparata il 25/11/2026 per Firas Yousfi, costruendo M7 - T10. Stato: `[DECISO]` il 25/11/2026 da Firas Yousfi.

## La domanda

Il portale deve mostrare il nome dello stand, i metri quadri e la posizione (M7 - T10, passo 2; il mockup li ha sotto il titolo). `GET /api/espositori/me/visite` restituiva solo `codice_stand`, e `GET /api/stand` all'espositore risponde `403` (matrice ruolo × dato, riga 2: la planimetria non è per gli espositori). La pagina non aveva da dove prenderli.

## Le opzioni

| Opzione | Cosa comporta |
|---|---|
| **A · Tre campi in più nella risposta delle visite** (`padiglione`, `mq`, `posizione`) | Aggiunta facoltativa a un'operazione che c'è già, con lo stesso controllo: lo stand è quello del login |
| B · Un'operazione nuova, `GET /api/espositori/me/stand` | La risposta delle visite resta com'era, ma c'è un'operazione in più da proteggere, documentare e provare |
| C · Solo il codice dello stand | L'API non cambia, e il passo 2 della task resta a metà |

## La scelta

**A.** La specifica OpenAPI congelata (`api/specifica/arcade-openapi-2.0.json`) non cambia e la versione resta quella: questa operazione non passa dal connector e non è nella specifica (`2026-11-06-congelamento-contratto-api-v1.md`, §4). Il suo contratto è la scheda 15 di `docs/lavoro-svolto/M1/operazioni-api.md`, aggiornata.

I nomi sono quelli di `GET /api/stand` (`padiglione`, `mq`, `posizione`), per non avere due modi di chiamare la stessa cosa. Sono i dati del **proprio** stand: della planimetria e degli stand degli altri l'espositore continua a non vedere niente.

## Cosa cambia per gli altri

Chi legge la risposta e ignora i campi che non conosce non si accorge di niente. Il simulatore e l'app di Power Apps non chiamano questa operazione.
