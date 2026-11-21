# Connettore ARCADE Milano

Questa cartella contiene la definizione del connettore personalizzato **ARCADE Milano** di Power Platform (ambiente `ARCADE-dev`), costruito sulle dodici operazioni dell'API ARCADE (OpenAPI 2.0, versione 1.1.0). Dal 18/11/2026 punta all'**API vera** (M3 - T10); le prove sono in `docs/lavoro-svolto/M3/connettore-prove.md`.

> **Novità del 21/11/2026 (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** L'email dell'utente è un parametro obbligatorio di ogni operazione (`X-Utente-Email`): il passo 3 qui sotto (il criterio «Set HTTP header» con l'email fissa) **non serve più** e va tolto dal connettore, e la sezione «Punti aperti» sull'email è chiusa. Per aggiornare il connettore si riparte da `api/specifica/arcade-openapi-2.0.json` (versione 1.2.0), con l'host dell'API vera e la sicurezza a chiave API; il file `ARCADE-Milano.swagger.json` si riesporta da Power Apps (lo fa Andrea Comin, M3 - T10).

## Contenuto

| File | Cosa contiene |
|---|---|
| `ARCADE-Milano.swagger.json` | Definizione OpenAPI 2.0 del connettore, riesportata da Power Apps il 18/11/2026: dodici operazioni, host dell'API vera (`arcade-keystone-vera-…`), sicurezza con chiave API |

## Come si ricrea il connettore

1. In Power Apps, ambiente `ARCADE-dev`, apri **Connettori personalizzati** e scegli **Nuovo connettore personalizzato > Importa un file OpenAPI**, poi seleziona `ARCADE-Milano.swagger.json`. L'host è già quello dell'API vera.
2. Scheda **Sicurezza**: tipo **Chiave API**, parametro `X-Api-Key`, posizione **Intestazione**.
3. Scheda **Definizione**, sezione **Criteri**: aggiungi un criterio con il modello **Set HTTP header**, intestazione `X-Utente-Email`, valore `amministratore@esempio.test`, azione se esiste già `override`, su tutte le operazioni. È un valore di prova: l'API riconosce l'utente dall'email e solo l'amministratore può chiamare `registraEsitoApprovazione`. Salva il criterio e poi il connettore.
4. Crea una connessione: nel campo **Chiave API** (non nel nome della connessione) va la chiave dell'API vera, che si passa in privato e non va scritta nei file.

## Come si prova

- Nella scheda **Test** i testi si scrivono **senza virgolette**: con le virgolette l'API riceve il codice con le virgolette dentro (per esempio lo stand non viene trovato).
- Il blocco `righe` di `creaPreventivo` ha **una sola riga** e non si possono aggiungere altre: un preventivo con più righe (per esempio arredo e allaccio) si prova da un flusso di Power Automate, passando le righe come elenco intero.
- Per vedere quale email sta usando il connettore, prova `chiSonoIo`: la pagina del criterio può mostrare un valore diverso da quello salvato.

## Cosa questa cartella non contiene

- Il criterio `X-Utente-Email` **non è nel file swagger**: sta nelle proprietà del connettore, che l'esportazione non scarica. Per questo il punto 3 va rifatto a mano.
- Non c'è un'esportazione completa della soluzione `ARCADE`. Il connettore è già nella soluzione; l'esportazione con `pac` è la task M3 - T11.
- Nessuna chiave, password o altro segreto: i valori citati sono solo valori di prova.

## Condivisione negli ambienti Developer

La condivisione del connettore non è possibile in `ARCADE-dev` («La condivisione non è supportata negli ambienti di sviluppo.»). Chi non lo vede può importare la propria copia dal file di questa cartella, seguendo i passi sopra.

## Punti aperti per Firas Yousfi

- `X-Utente-Email` non è dichiarato nel contratto: il criterio usa un valore fisso di prova, quindi in Power Apps tutti gli utenti risultano lo stesso utente. Per l'uso reale va deciso, prima del congelamento delle funzioni del 27/11, se dichiarare l'intestazione come parametro delle operazioni (contratto 1.2.0).
- Per l'esportazione completa della soluzione va deciso se usare `pac` (non installato senza approvazione).
