Autore: Babacar Sy (BAD) · fatto il 3/11/2026 · ramo m1-t3-matrice-ruolo-dato

## Cosa ho fatto
Ho definito la matrice delle autorizzazioni per ruolo (chi legge, chi crea, chi modifica, chi elimina) su ogni tipo di dato della piattaforma ARCADE Milano.

## Matrice ruolo × dato

| Tipo di Dato | Espositore | Commerciale | Direzione / Staff | Amministratore | Visitatore |
|---|---|---|---|---|---|
| **Stand / Planimetria** | Lettura proprio stand | Lettura / Modifica | Lettura | Lettura / Modifica | Lettura |
| **Contratti e Listino** | Nessun accesso | Creazione / Lettura | Lettura | Gestione completa | Nessun accesso |
| **Pagamenti (Acconto/Saldo)** | Lettura proprie scadenze | Lettura | Lettura | Gestione completa | Nessun accesso |
| **Biglietti e Ingressi** | Nessun accesso | Nessun accesso | Lettura report | Gestione completa | Lettura proprio biglietto |
| **Visite allo Stand** | Lettura proprie visite | Nessun accesso | Lettura report | Gestione completa | Nessun accesso |
| **Anagrafica Utenti / Ruoli** | Nessun accesso | Nessun accesso | Nessun accesso | Gestione completa | Nessun accesso |
| **Coda Anomalie / Quarantena**| Nessun accesso | Nessun accesso | Nessun accesso | Gestione completa | Nessun accesso |

## Come l'ho provato
- Controllato che tutti i dati citati nello schema siano coperti.
- Verificato il rispetto del vincolo di riservatezza per gli espositori e per i dati dei minori.

## Cosa ho deciso
- Gli espositori accedono in sola lettura ai dati del proprio stand e alle proprie visite.
- I commerciali gestiscono i preventivi ma non la configurazione dei ruoli o la quarantena.

## Cosa resta aperto
- Nessun punto aperto per M1 - T3.