# M8 - T8 · V019: le presenze e i visitatori contano solo le letture reali

Autore: Alessio Bonina (BID) · scritta il 25/11/2026 (entro 25/11) · ramo `v019-kpi-solo-letture-reali`

## Perché

`kpi.presenze_giornaliere` e `kpi.visitatori_unici` (V011) non guardavano `origine`. Le letture del simulatore (M7 - T5, `POST /api/ingressi` con `origine = 'simulatore'`) si sommavano a quelle vere: Vincenzo ha misurato che il 2025 passa da 54.619 a 75.932 presenze (`docs/lavoro-svolto/M7/api-ingressi-e-presenze.md`, «Cosa resta aperto» 1). Con il simulatore acceso per la demo, cruscotto e Power BI avrebbero mostrato numeri falsi.

## Cosa cambia

Una migrazione nuova, `db/migrazioni/V019__kpi_solo_letture_reali.sql` (dopo il congelamento lo schema cambia solo con una migrazione nuova, e serve il sì del team: lo dà leggendola nella pull request).

- `kpi.presenze_giornaliere`: aggiunto `WHERE i.origine = 'reale'`.
- `kpi.visitatori_unici`: nel conteggio dei biglietti entrati aggiunto `AND origine = 'reale'`.
- Stesse colonne, stessi nomi e stesso ordine, con `CREATE OR REPLACE VIEW`: i permessi di `ruolo_analisi` e `ruolo_api` restano quelli di prima.
- Aggiornati i due `COMMENT ON VIEW` (dicono che le letture del simulatore non contano).
- **Non toccati** `portale.visite_mio_stand` e `pulito.visite_per_ora`: i dati demo sono `simulatore` e si devono vedere.

Sul 2024 e sul 2025 i valori non cambiano: tutte le righe caricate sono `reale`.

## La prova

`db/prove/kpi_solo_letture_reali.sql`, sul modello di `kpi_solo_firmati.sql`. Dentro una transazione, annullata alla fine, crea un ordine e due biglietti 2025 inventati (uno da 1 persona, uno da 3) e controlla:

1. con due letture del simulatore le presenze 2025 e i visitatori unici non cambiano;
2. con una lettura vera sul biglietto da 3 persone cambiano (+1 presenza, +3 persone, +1 biglietto);
3. le colonne delle due viste sono quelle di V011;
4. `ruolo_analisi` e `ruolo_api` leggono ancora le due viste.

```
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/kpi_solo_letture_reali.sql
```

## Come l'ho provata

Su una copia del database con i dati veri (PostgreSQL 16, senza Docker):

- Senza V019 la prova **fallisce** al primo controllo: «kpi.presenze_giornaliere conta il simulatore: 54621 presenze 2025 invece di 54619».
- Con V019 passano tutti i controlli.
- Con V019 i totali veri restano uguali: presenze 45.670 (2024) e 54.619 (2025); visitatori unici 41.434 e 49.441.
- V019 rilanciata una seconda volta: nessun errore.
- `kpi_parte1.sql`, `kpi_parte2.sql` e `isolamento.sql` restano verdi.

## Cosa non ho provato

- `bash api/arcade/prova.sh`: nel mio ambiente non ci sono Java e Maven, quindi non l'ho potuta lanciare. V019 cambia solo due viste in lettura; da lanciare in locale prima di unire la pull request.
- Le prove sono su PostgreSQL 16 locale partendo da V001–V017 più V019: V018 non cambia queste due viste, ma la catena completa V001–V019 non l'ho ricreata da zero.

## Su Azure

Applicata il 25/11/2026 da Cloud Shell sul database `arcade` (utente `arcade_admin`, connessione cifrata), con `psql -v ON_ERROR_STOP=1 --single-transaction`: due `CREATE VIEW` e due `COMMENT`, nessun errore. Il file usato aveva lo stesso SQL della migrazione (le due viste e i due commenti), senza le righe di commento in testa; l'ho controllato con un `md5sum` contro lo stesso testo preparato prima.

- Prima e dopo: presenze 45.670 (2024) e 54.619 (2025), visitatori unici 41.434 e 49.441. Non cambia niente, come previsto: sul database di Azure non ci sono letture del simulatore.
- Le due viste contengono il filtro `reale`.
- `ruolo_analisi` e `ruolo_api` leggono ancora tutte e due le viste (`SELECT`).

Non ho provato il simulatore su Azure: con la V019 applicata può partire (Vincenzo, M7 - T5).
