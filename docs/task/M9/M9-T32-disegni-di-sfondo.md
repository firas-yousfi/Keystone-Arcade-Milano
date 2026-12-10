# M9 - T32 · Disegni di sfondo nel sito

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | giovedì 10/12 |
| **Ramo** | `m9-t32-disegni-di-sfondo` |
| **Dipende da** | M9 - T31 |
| **Sblocca** | M9 - T4 |

## Obiettivo

Mettere dietro le pagine del sito i disegni di personaggi scelti da Firas, senza cambiare nessuna funzione. Scelta,
pagine e rischi: `docs/decisioni/2026-12-10-disegni-di-sfondo.md`.

## Contesto

- Issue #357.

## Cosa produrre

- Le immagini in `api/arcade/src/main/resources/static/immagini/disegni/`.
- Le righe in `index.html`, `accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html` e le regole in
  `comune.css`, `gestione.css`, `affollamento.css`.
- La decisione e lo storico `docs/lavoro-svolto/M9/disegni-di-sfondo.md`.

## Fatto quando

- Ogni pagina mostra la sua coppia, la scansione nessuna.
- Nessun testo scende sotto il contrasto minimo per colpa di un disegno, e non c'è scorrimento di lato.
- `bash prova.sh` (da `api/arcade/`) dà BUILD SUCCESS con almeno 405 test e 0 falliti.

## Consegna

- **Messaggio di commit:** `Le pagine del sito hanno i disegni dei personaggi sullo sfondo, una coppia per ogni schermata`
- **Pull request:** titolo `M9 - T32 Disegni di sfondo nel sito`.
- **Dopo l'unione:** il pacchetto si costruisce da `main` (`bash prova.sh package`), si scrivono dimensione e SHA-256 e
  lo pubblica chi ha l'accesso ad Azure, col sì di Firas.
