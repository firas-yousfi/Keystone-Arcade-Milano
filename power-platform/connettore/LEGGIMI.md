# Connettore ARCADE Milano

Questa cartella contiene la definizione del connettore personalizzato **ARCADE Milano** di Power Platform (ambiente `ARCADE-dev`), costruito sulle dodici operazioni dell'API ARCADE (OpenAPI 2.0, versione 1.1.0).

## Contenuto

| File | Cosa contiene |
|---|---|
| `ARCADE-Milano.swagger.json` | Definizione OpenAPI 2.0 del connettore, scaricata da Power Apps: dodici operazioni, host dell'API finta, sicurezza con chiave API |

## Come si ricrea il connettore

1. In Power Apps, ambiente `ARCADE-dev`, apri **Connettori personalizzati** e scegli **Nuovo connettore personalizzato > Importa un file OpenAPI**, poi seleziona `ARCADE-Milano.swagger.json`.
2. Scheda **Sicurezza**: tipo **Chiave API**, parametro `X-Api-Key`, posizione **Intestazione**.
3. Scheda **Definizione**, sezione **Criteri**: aggiungi un criterio con il modello **Set HTTP header**, intestazione `X-Utente-Email`, valore `test@esempio.it`, azione se esiste già `override`, su tutte le operazioni.
4. Salva il connettore e crea una connessione. Con l'API finta il valore della chiave non viene controllato: va bene un valore qualsiasi, per esempio `una-qualunque`.

## Cosa questa cartella non contiene

- Il criterio `X-Utente-Email` **non è nel file swagger**: sta nelle proprietà del connettore, che l'esportazione dalla pagina dei connettori personalizzati non scarica. Per questo il punto 3 va rifatto a mano.
- Il connettore non è ancora nella soluzione `ARCADE`, quindi non c'è un'esportazione completa della soluzione.
- Nessuna chiave, password o altro segreto: i valori citati sono solo valori di prova per l'API finta.

## Punti aperti per Firas Yousfi

- `X-Utente-Email` è obbligatorio per l'API finta ma non è dichiarato nel contratto. Il criterio usa un valore fisso di prova; per l'uso reale va deciso se dichiarare l'intestazione come parametro delle operazioni (contratto 1.2.0).
- Se serve un'esportazione completa, va deciso se aggiungere il connettore alla soluzione `ARCADE` e se usare `pac` (non installato senza approvazione).