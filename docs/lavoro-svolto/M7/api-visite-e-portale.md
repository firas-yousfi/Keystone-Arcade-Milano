# M7 - T7 · API visite e dati del portale

Autore: Alessio Bonina (BID). Data: 20/11/2026.

Due operazioni nel progetto `api/arcade/`: `POST /api/visite` (la visita a uno stand, con l'ora del server) e `GET /api/espositori/me/visite` (le visite del proprio stand, per il portale). Il contratto è quello delle schede 14 e 15 di `docs/lavoro-svolto/M1/operazioni-api.md`; non l'ho cambiato. Le due operazioni non sono nella specifica OpenAPI (`arcade-openapi-2.0.json`) per scelta di M1: non passano dal connector.

## Cosa ho fatto

- **Codice** (`api/arcade/src/main/java/it/keystone/arcade/visite/`): `ControllerVisite` e `ServizioVisite`/`RepositoryVisite` per la scrittura; `ControllerVisiteEspositore` e `RepositoryVisiteEspositore` per la lettura.
- **Sicurezza** (`ConfigurazioneSicurezza`): `POST /api/visite` è `permitAll` (la pagina di scansione e il simulatore non hanno un utente). Senza cookie di sessione la CSRF non si applica. Il `403` di `/api/espositori/me/**` ha ora il messaggio della scheda 15, «Questa pagina è solo per gli espositori.».
- **Migrazione `V017__quarantena_visite_api.sql`**: le regole `Q-API-01` e `Q-API-02` in `qualita.regola` e il permesso `INSERT` su `quarantena.riga_quarantena` a `ruolo_api`. Serve perché `ruolo_api` poteva solo aggiornare la quarantena (V007) e il catalogo non aveva regole dell'API. Schema congelato: Firas ha dato il sì ed è applicata su Azure dal 20/11/2026.
- **Test**: `VisiteTest` (14 prove), `VisiteEspositoreTest` (11 prove), dati in `scenario-visite.sql`. Ho cambiato una riga di `RuoliWebTest` (l'espositore ora riceve `200` e non più `404`).

## `POST /api/visite`

Corpo: `codice_stand` (obbligatorio), `codice_biglietto`, `codice_giorno`, `scansionato_da` (`visitatore` o `stand`, obbligatorio), `origine` (`reale` se manca, o `simulatore`). Ogni altro campo si ignora e non si salva. L'ora non si manda: la mette il server (`ricevuto_il` nel grezzo, da cui si ricavano `istante` e `giorno` della visita).

```json
{ "codice_stand": "P1-A12", "codice_biglietto": "T25000001", "scansionato_da": "visitatore" }
```

| Caso | Risposta | Cosa si scrive |
|---|---|---|
| Biglietto noto, entrato oggi ai tornelli | `201` `{ "esito": "registrata", "stand_timbrati_oggi": 3, "padiglioni_timbrati": 2, "padiglioni_totali": 3 }` | grezzo + `pulito.visita` |
| Stesso biglietto, stesso stand, stesso giorno | `200` `{ "esito": "già timbrata", … }` | solo grezzo |
| Stand sconosciuto | `404` «Stand sconosciuto.» | niente |
| Biglietto noto ma non entrato oggi | `422` «Rifiutata: il biglietto non è entrato oggi.» | grezzo + quarantena `Q-API-01` |
| Visita vera senza `codice_biglietto` | `422` «Rifiutata: manca il codice del biglietto.» | grezzo + quarantena `Q-API-01` |
| `simulatore` con un `codice_biglietto` | `422` «Rifiutata: le visite del simulatore sono anonime, senza codice del biglietto.» | grezzo + quarantena `Q-API-01` |
| Biglietto **non ancora nel database** | `201` `registrata` | grezzo + quarantena `Q-API-02` («da verificare»); non conta come visita finché il biglietto non arriva |
| `simulatore` senza biglietto | `201` `registrata` | grezzo + `pulito.visita` anonima |
| Campi mancanti o valori non validi, corpo non JSON | `422` | niente |

I tre numeri della risposta ci sono solo per `scansionato_da = visitatore` con un biglietto noto: il personale non timbra e il simulatore è anonimo. L'unicità (biglietto, stand, giorno) è garantita dal vincolo `uq_visita_biglietto_stand_giorno` con `ON CONFLICT DO NOTHING`: vale anche se arrivano due chiamate insieme. La chiamata arrivata resta sempre nel grezzo (`grezzo.visite_api`), qualunque sia l'esito.

## `GET /api/espositori/me/visite`

L'espositore è `utente.idEspositore()` del login: non c'è nessun parametro che lo scelga, e un `codice_stand` o `id_espositore` nell'indirizzo si ignora. Parametro `edizione` (facoltativo; se manca, l'ultima edizione in cui l'espositore ha visite, altrimenti l'ultima in cui ha un contratto). Lo stand è quello del suo contratto non annullato né disdetto (la disdetta c'è dal 26/11) in quell'edizione. Risposta per `P1-A12` nel 2025:

```json
{
  "codice_stand": "P1-A12", "edizione": 2025, "granularita": "ora", "nessun_dato": false, "totale": 1005,
  "per_giorno": [ { "data": "2025-12-19", "visite": 268 }, { "data": "2025-12-20", "visite": 412 }, { "data": "2025-12-21", "visite": 325 } ],
  "ora_di_punta": { "data": "2025-12-20", "ora": "12:00", "visite": 90 },
  "per_ora": [ { "data": "2025-12-19", "ora": "09:00", "visite": 30 }, … ]
}
```

Errori: `403` «Questa pagina è solo per gli espositori.» (staff, amministratore, commerciale); `404` «Lo stand non ha un contratto in questa edizione.» (anche per un'edizione che non è un numero: «Edizione non trovata.»). Uno stand venduto senza nessuna visita ha `nessun_dato: true`, `per_giorno` e `per_ora` vuoti e niente `totale` né `ora_di_punta`: mai zero. I dati vengono da `pulito.visite_per_ora`: i conteggi orari del 2025 e, dal 2026, le scansioni contate per ora. Non esiste `pulito.visita_stand`, nominata nel testo della task: ho usato la vista che c'è. A parità, l'ora di punta è la prima in ordine di giorno e ora. La riga da 912 scansioni è in quarantena e non compare.

## Come l'ho provato

- **Sul database (verificato).** Ho ricreato un database da V001 a V017 con i dati veri e provato le query dell'API con `SET ROLE ruolo_api` (il ruolo con cui gira): per `P1-A12` nel 2025 escono 268, 412 e 325 (1.005) e l'ora di punta è sabato 20/12 alle 12:00 con 90; l'espositore ESP002 ha solo `P1-A13`; l'inserimento nel grezzo e nel pulito, il duplicato (una sola riga, `ON CONFLICT`), la visita anonima del simulatore, la riga in quarantena e il conteggio dei timbri funzionano con i permessi di `ruolo_api`. Lo scenario dei test (`scenario.sql` più `scenario-visite.sql`) si carica senza errori e dà 1.005, 1.000 e 500 visite ai tre stand.
- **Test Java (eseguiti con `bash prova.sh`, 20/11/2026).** `Tests run: 219, Failures: 0, Errors: 0`, `BUILD SUCCESS`: tutta la suite, comprese le 25 prove nuove (`VisiteTest` 14, `VisiteEspositoreTest` 11). Le ho lanciate sul computer di Alessio, in Docker con PostgreSQL e le migrazioni da V001 a V017.
- **Il difetto rimesso (passo 6 della task).** Due prove, ognuna con il codice poi ripristinato e la suite rilanciata (di nuovo 219 su 219):
  1. Tolto da `RepositoryVisiteEspositore.standDi` il filtro sui contratti annullati: 5 prove su 11 falliscono, l'espositore A riceve `P1-A10` (contratto annullato, 500 visite) invece di `P1-A12` (1.005).
  2. Tolto il filtro per espositore (`id_espositore`) da `standDi`: `unEspositoreNonVedeLoStandDiUnAltro` fallisce, l'espositore B riceve lo stand `P1-A12` e i dati di A (1.005 visite).<!-- solo team -->
  Nel primo tentativo il difetto 2 non era stato applicato davvero (la prova passava): il controllo della riga ha mostrato l'errore, e la prova è stata rifatta.<!-- fine solo team -->
- Non provato su Azure (V017 c'è dal 20/11/2026, ma i test non girano lì).

## Cosa ho deciso

- **Biglietto non ancora nel database.** La scheda 14 elenca «Rifiutata: biglietto non trovato.», ma la risposta del cliente del 5/11 dice di accettare la visita e segnarla «da verificare» (la biglietteria arriva a file a fine giornata). Ho seguito la più recente: un biglietto che non c'è si accetta (`201`) e va in quarantena con `Q-API-02`. «Rifiutata: biglietto non trovato.» non viene mai usato. Non conta come visita nel pulito finché il biglietto non arriva (`pulito.visita` ha una chiave verso `pulito.biglietto`). ASSUNZIONE.
- **Il controllo «è entrato oggi»** vale anche per la scansione del personale e per gli accrediti stampa: tutti i biglietti si contano, ma servono un biglietto noto e un ingresso accettato quel giorno.
- **Edizione della visita.** Quella che comprende il giorno della chiamata; fuori dai giorni della fiera (prove, demo) la più vicina. ASSUNZIONE.
- **Origine.** Il `GET` conta insieme visite reali e del simulatore (nel 2026 dopo la demo si vedranno nel portale). Se si vuole solo `reale`, basta un filtro in `RepositoryVisiteEspositore.perOra`.
- **Codice del giorno.** Se arriva si salva nel grezzo e non si controlla: serve solo con M7 - T11, che non è costruita. Il motivo «codice del giorno non valido» non esiste.
- **Più stand.** La risposta ha un solo `codice_stand`. Nei dati veri nessun espositore ha più di uno stand per edizione. Se ne avesse due, esce quello con il codice più basso. Da decidere se capita.

## Cosa resta aperto

1. **V017** (schema congelato): Firas ha dato il sì e l'ho applicata su Azure il 20/11/2026, quindi la quarantena di `POST /api/visite` può scrivere lì (senza il permesso la chiamata rispondeva `500`).
2. **L'isolamento è nell'API, non nel database.** L'API gira come `ruolo_api`, che legge tutto: il filtro per espositore sta in `RepositoryVisiteEspositore` (la vista `portale.visite_mio_stand` di M2 - T14 richiederebbe un `SET ROLE` per richiesta, non fatto). È ciò che i test «A non vede B» controllano; punto già aperto in `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md`.
3. **Staff con cookie.** Se la pagina di scansione è usata da un utente già entrato (cookie di sessione), la `POST` deve mandare anche il token CSRF come le altre pagine. Senza cookie non serve. La pagina di scansione lo fa (M7 - T9).
4. **Rate limit e abusi.** `POST /api/visite` è aperta a chiunque conosca il codice di uno stand e di un biglietto entrato oggi: non c'è un limite alle chiamate. M7 - T9 non l'ha aggiunto: resta un limite noto.
