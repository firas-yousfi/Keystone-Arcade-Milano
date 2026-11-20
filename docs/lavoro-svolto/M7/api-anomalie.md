# M7 - T8 · API anomalie

Autore: Alessio Bonina (BID). Data: 20/11/2026.

Due operazioni nel progetto `api/arcade/`: `GET /api/anomalie` (la coda delle righe in quarantena) e `PATCH /api/anomalie/{id}` (l'ufficio segna una riga come corretta o esclusa). Il contratto è quello di `docs/lavoro-svolto/M1/operazioni-api.md` (schede 10 e 11) e di `api/specifica/arcade-openapi-2.0.json`; non l'ho cambiato. Non ho cancellato righe di quarantena, non ho toccato il grezzo e non ho scritto nessuna migrazione.

## Cosa ho fatto

- **Codice** (`api/arcade/src/main/java/it/keystone/arcade/anomalie/`): `ControllerAnomalie`, `ServizioAnomalie`, `RepositoryAnomalie` e i due record `Anomalia` e `AggiornamentoAnomalia`.
- **Ruoli**: le regole c'erano già in `ConfigurazioneSicurezza` (amministratore e commerciale sì; staff ed espositore `403`). Non le ho cambiate.
- **Test**: `AnomalieTest` (18 prove), dati in `scenario-anomalie.sql`. Ho aggiornato solo due commenti di `RuoliWebTest`.

## `GET /api/anomalie`

Parametri, tutti facoltativi (un valore vuoto vale come nessun filtro):

| Parametro | Valori | Se è sbagliato |
|---|---|---|
| `stato` | `da_gestire`, `corretta`, `esclusa` | `422` «Stato non valido.» |
| `fonte` | il nome della fonte, per esempio `visite_stand_2025`, `commerciale`, `api` (il nome esatto) | nessun errore: l'elenco è vuoto |

I filtri si possono usare insieme. L'elenco è in ordine di `id`. Ogni riga ha:

- `id`, `fonte`, `regola` (il codice, per esempio `Q-VIS-01`), `motivo`, `stato`;
- `riga_grezza`: la riga com'era nel file o nella chiamata (`contenuto_grezzo` nel database);
- `proposta`: c'è solo se la regola ne ha una;
- `gestita_da` (l'email dell'utente) e `gestita_il` (l'istante, in UTC): ci sono solo dopo la gestione, per una riga `da_gestire` mancano.

```json
[
  {
    "id": 81,
    "fonte": "visite_stand_2025",
    "riga_grezza": "P1-A02,2025-12-19,08:00,912",
    "regola": "Q-VIS-01",
    "motivo": "Scansioni registrate fuori dall'orario degli stand (09–18): probabile errore del lettore, da verificare — stand «P1-A02», 19/12/2025 alle 08:00, 912 scansioni",
    "proposta": "Il cliente (5/11) ha spiegato che le scansioni prima dell'apertura sono il test del dispositivo: escludere la riga dai conteggi.",
    "stato": "da_gestire"
  }
]
```

## `PATCH /api/anomalie/{id}`

Corpo:

```json
{ "stato": "esclusa", "nota": "Test del dispositivo, confermato dal cliente" }
```

`stato` è obbligatorio e può essere solo `corretta` o `esclusa` (non si può rimettere `da_gestire`). `nota` è facoltativa; una nota vuota non si salva. Risposta `200`: l'anomalia aggiornata, con `gestita_da` (l'utente che ha chiamato) e `gestita_il` (adesso, ora del database).

| Caso | Risposta |
|---|---|
| Riga da gestire, stato valido | `200`, la riga con stato, chi e quando |
| Il numero non corrisponde a nessuna riga (o non è un numero) | `404` «Anomalia non trovata.» |
| `stato` mancante, vuoto, `da_gestire` o sconosciuto; corpo che non è JSON | `422` «Stato non valido.» (il corpo non JSON ha il messaggio generale) |
| Riga già corretta o esclusa | `409` «La riga è già stata gestita.» |
| Staff o espositore | `403` |

Gli errori hanno sempre lo stesso ordine: prima `404`, poi `422`, poi `409`. Una riga già gestita non si riapre e non si cambia: è l'assunzione scritta nel contratto, e se l'ufficio vorrà poter cambiare idea servirà una decisione di Firas. Se due chiamate arrivano insieme sulla stessa riga, il `WHERE stato = 'da_gestire'` dell'`UPDATE` ne fa passare una sola e l'altra riceve `409` (questo caso non ha una prova a parte). Si cambiano solo stato, nota, chi e quando: la riga resta nella quarantena e il grezzo non si tocca.

## Come ho controllato

I test partono da cinque righe inventate come quelle vere: la scansione delle 08:00 con 912 (con le sue due regole, `Q-VIS-01` e `Q-VIS-02`), un acconto senza data di pagamento, una visita con un biglietto non ancora nel database e una riga già corretta dal commerciale. Controllano l'elenco e i suoi filtri, il formato delle risposte contro la specifica, ogni caso della tabella di sopra, e che dopo la gestione la riga resti nel database con la sua nota.

- `bash prova.sh` (20/11/2026): **237 prove, 0 errori, BUILD SUCCESS**.
- **Difetto messo apposta**: ho tolto dalla regola dei ruoli le due righe `/api/anomalie` e `/api/anomalie/**`. Il test `staffEdEspositore_403_inLetturaEInScrittura` è fallito (lo staff leggeva l'elenco con `200`: 18 prove, 1 fallita). Ho rimesso la riga e la prova torna verde.

Non ho potuto provare l'operazione sul database di Azure; i test girano su un database creato dalle migrazioni V001–V017.
