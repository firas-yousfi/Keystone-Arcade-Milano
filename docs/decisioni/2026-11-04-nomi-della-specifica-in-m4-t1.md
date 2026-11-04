# Nomi della specifica in M4 - T1: stati dello stand, ruolo, campi del listino e voci

Deciso il 4/11/2026 da Firas Yousfi, dopo la segnalazione di un collega che lavora a M4 - T1 e segue la specifica `api/specifica/arcade-openapi-2.0.json` (M3 - T4, unita il 4/11). Stato: `[DECISO]`. Persone, ore, date e titoli delle task non cambiano.

## 1. Cosa non combaciava

| Punto | Task | Specifica e documenti |
|---|---|---|
| Stato dello stand | M4 - T1, passo 6: «libero o venduto» | `Stand.stato` ha tre valori: `libero`, `in preventivo`, `venduto` (`operazioni-api.md`, `processo-di-vendita.md`) |
| Campi del listino | M4 - T1, passo 5: «codice, descrizione, unità, prezzo e disponibilità» | `VoceListino` ha `codice`, `voce`, `unita`, `prezzo_unitario_eur`, `disponibilita`. `descrizione` esiste solo nelle righe del preventivo |
| Ruolo | M4 - T1, Contesto e prova a mano: «utente commerciale» | Il valore di `Utente.ruolo` è `commerciale` (specifica, matrice di M1 - T3, database, criteri di accettazione) |
| Voci del listino | M4 - T1, «Fatto quando» e prova a mano: «20 voci»; M3 - T8: «`GET /api/listino` restituisce 20 voci» | Il foglio `Listino_2026` ha 20 righe: 18 voci vendibili e 2 condizioni (`COND-ACCONTO`, `COND-PRELAZ`). La specifica le tiene in due elenchi, `voci` (18) e `condizioni` (2) |

I primi tre punti li ha segnalati il collega; il quarto è uscito cercando la stessa famiglia di errore (i conteggi).

## 2. Perché ha ragione la specifica

Le righe di M4 - T1 sono del 30/10, scritte prima della specifica. La specifica, `operazioni-api.md`, `processo-di-vendita.md`, la matrice ruolo × dato, il dizionario dati, le migrazioni del database e il foglio `Listino_2026` del cliente dicono tutti la stessa cosa: nessun documento contraddice un altro, sbaglia solo la task. Il foglio del cliente, riletto in sola lettura il 4/11, ha le intestazioni `codice`, `voce`, `unita`, `prezzo_unitario_eur`, `disponibilita`, `note`.

## 3. Cosa si è scelto

- **Ruolo: si cambia solo M4 - T1.** «Utente commerciale» è il nome della persona in tutto il progetto (analisi §5.5, `operazioni-api.md`, `processo-di-vendita.md`, mockup e sette task) e resta com'è. Sbaglia dove la parola va scelta nell'app, cioè la prova a mano di M4 - T1, che ora dice `commerciale`. Scartato: cambiare tutte le occorrenze, perché tocca sei task in più (una già fatta) senza vantaggio per chi lavora.
- **«20 voci di listino» come dimensione dei dati non si tocca** (M2 - T9, M3 - T8 nel Contesto, M4 - T1 nel Contesto, decisioni del 24/10): conta le righe della tabella `voce_listino`, che le contiene tutte e 20.

## 4. Cosa cambia

- `docs/task/M4/M4-T1-app-ruoli-listino-e-planimetria.md`: Contesto (ruoli), passi 5 e 6, «Fatto quando» e prova a mano.
- `docs/task/M3/M3-T8-api-commerciale-parte-1.md`: «Fatto quando», `GET /api/listino` restituisce 18 voci e 2 condizioni.
- Non si toccano `docs/task/README-STATO.md` (la riga di M4 - T1 non ha le diciture sbagliate), `docs/lavoro-svolto/` e il mockup. Lo script che allinea GitHub non serve: costruisce le issue da `README-STATO.md`.

## 5. Come si è controllato

Ricerca del testo nelle task, in `docs/lavoro-svolto/`, nel mockup (pagina e presentazione), in `docs/analisi/`, `docs/piano/`, `docs/decisioni/`, `api/` e `db/`. In più, i nomi tra apici delle task da M3 a M8 confrontati con la specifica e il dizionario dati: nessun altro nome fuori posto. Limite: la prosa delle altre task non è stata riletta riga per riga.

## Cosa resta aperto

Chi costruisce l'app decide se le due condizioni compaiono nella schermata del listino o solo nella collection: la task dice solo che stanno a parte.
