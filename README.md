# ARCADE Milano

Piattaforma per vendere gli stand di ARCADE Milano (preventivo, contratto, incasso, rinnovo) e per
capire i numeri della fiera (biglietti, ingressi, visite agli stand). Cliente: Factory Studios.
Progetto del team **Keystone** (BID e BAD).

Le tre fasi della fiera:

- **Prima**: vendita di uno stand, dal preventivo al contratto.
- **Durante**: affluenza nei padiglioni e visite agli stand in tempo reale.
- **Dopo**: riepilogo all'espositore, confronto tra edizioni, rinnovo.

## Il team

| Squadra | Persone |
|---|---|
| BID | Firas Yousfi (team lead), Vincenzo Angellotti, Alessio Bonina |
| BAD | Andrea Asselle (vice team lead), Albert Buche Spinu, Andrea Comin, Babacar Sy |

## Come si lavora

Prima di fare qualsiasi cosa leggi [`AGENTS.md`](AGENTS.md): lingua, file intoccabili, commit, ramo e
pull request, quando fermarsi e chiedere.

- Le task e il loro stato: [`docs/task/README-STATO.md`](docs/task/README-STATO.md). Ogni task ha il suo file in `docs/task/Mn/`.
- Il risultato di ogni task va in `docs/lavoro-svolto/Mn/`: è lo storico di quello che è stato fatto.

## Cartelle

| Cartella | Cosa c'è |
|---|---|
| `docs/task/` | Lista e descrizione delle task |
| `docs/lavoro-svolto/` | Il lavoro svolto, task per task |
| `docs/cliente/` | Brief e commessa del cliente |
| `docs/analisi/` | Analisi: requisiti, KPI, dati, roadmap, domande |
| `docs/decisioni/` | Le decisioni prese e il loro perché |
| `docs/piano/` | Il piano approvato con ore e scadenze |
| `dati/originali/` | I dati del cliente, intatti (non si modificano mai) |
| `SAL 1/`, `SAL 2/` | Una cartella per ogni SAL, con quello che serve per presentarlo. In `SAL 1/`: il mockup (una sola pagina HTML, con foto del team e logo dentro il file), il testo della presentazione, le domande al cliente e le sue risposte |

Le altre cartelle (`db/`, `caricamento/`, `api/`, `power-platform/`, `power-bi/`, `scripts/`) nascono con le task
che le creano. Il README completo, con architettura e scelte, si scrive a fine progetto (M8 - T9).

## Date

SAL 1 venerdì 6/11 · SAL 2 venerdì 13/11 · presentazione finale venerdì 4/12.
