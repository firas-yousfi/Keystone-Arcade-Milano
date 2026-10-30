# M2 - T16 · Rapporto di qualità dei dati

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m2-t16-rapporto-di-qualita-dei-dati` |
| **Dipende da** | M2 - T6, M2 - T7, M2 - T9, M2 - T10, M2 - T12, M2 - T15 |
| **Sblocca** | nessuna |

## Obiettivo

Produrre il rapporto «anomalie trovate e gestite»: per ogni fonte e regola, quante righe sono state lette, corrette, mandate in quarantena o escluse, prima e dopo la pulizia. È ciò che il cliente chiede di vedere.

## Contesto

- Il cliente valuta che le anomalie dei dati siano state trovate e gestite (commessa p. 4). Oggi nessuna task mostra i numeri: le regole sono in M1 - T4 e M2 - T10, la coda in M4 - T6.
- Ogni adattatore (M2 - T6, T7, T9, T12) scrive nelle tabelle di qualità, per ogni regola, righe viste, corrette e in quarantena. Il rapporto le somma.
- Principio: nessuna riga si perde. Per ogni fonte righe grezze = righe pulite + righe in quarantena + righe escluse.
- I contatti 2025 compaiono nel rapporto solo se la decisione di M2 - T15 li carica.

## Input

| Cosa | Dove |
|---|---|
| Regole e conteggi | tabelle `qualita.*` e `quarantena.riga` (M2 - T10), alimentate dagli adattatori |
| Adattatori | `docs/lavoro-svolto/M2/adattatore-biglietteria.md`, `adattatore-tornelli.md`, `adattatore-visite.md`, `dati-commerciali-caricati.md` |
| Decisione sui contatti | `docs/decisioni/*contatti-2025.md` (M2 - T15) |
| Regole | `docs/lavoro-svolto/M1/regole-di-qualita.md` |

## Cosa produrre

- Una vista `qualita.rapporto` (fonte, regola, righe viste, corrette, in quarantena, escluse, prima, dopo).
- Uno script che produce `docs/lavoro-svolto/M2/rapporto-qualita.md` dalla vista, ripetibile (non si compila a mano).
- `docs/lavoro-svolto/M2/rapporto-qualita.md`: tabella per fonte e regola, riepilogo per fonte (grezzo, pulito, quarantena, escluse) e le anomalie ancora da gestire.

## Passi

1. Crea il ramo `m2-t16-rapporto-di-qualita-dei-dati` da `origin/main` e spingilo.
2. Scrivi la vista `qualita.rapporto` che somma i contatori degli adattatori per fonte e regola. Se un adattatore non scrive i contatori, correggilo con chi lo ha scritto.
3. Scrivi il riepilogo per fonte e la prova «nessuna riga si perde».
4. Scrivi lo script che genera `docs/lavoro-svolto/M2/rapporto-qualita.md` dalla vista (lo stesso comando deve dare lo stesso file).
5. Rimetti il difetto: togli una riga dalla quarantena in una copia del database di prova e controlla che il rapporto mostri la differenza.
6. Leggi il rapporto come lo leggerebbe il cliente: ogni numero ha una regola e ogni regola ha un nome comprensibile. Commit, push e pull request.

## Fatto quando

- Righe grezze per fonte: biglietteria 35.719 e 42.556; tornelli 46.824 e 55.992; visite agli stand 2.451; contratti 198; righe di contratto 950.
- Per ogni fonte righe grezze = righe pulite + quarantena + escluse.
- Righe in quarantena note: 912 scansioni (1 riga) e i pagamenti anomali dei contratti (8 + 8 + 2).
- Lo script rilanciato produce lo stesso file.
- Con il difetto rimesso il rapporto mostra la differenza.
- Il file `docs/lavoro-svolto/M2/rapporto-qualita.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comando esatto nel LEGGIMI.md di caricamento/
node caricamento/qualita/rapporto.mjs   # o il comando nel linguaggio scelto: rigenera docs/lavoro-svolto/M2/rapporto-qualita.md
git diff --stat docs/lavoro-svolto/M2/rapporto-qualita.md   # un secondo lancio non deve cambiare niente
```

## Cosa NON fare

- Non compilare il rapporto a mano.
- Non modificare le regole per far tornare i numeri.
- Non scrivere nel rapporto nomi o email.
- Non nascondere le anomalie ancora da gestire.

## Dati

Grezzo, pulito e quarantena. Il rapporto confronta i tre livelli. Gestisci tutte le anomalie del §9.3 come righe del rapporto, non una per una come codice

## Consegna

- **Ramo:** `m2-t16-rapporto-di-qualita-dei-dati`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente può vedere quante anomalie sono state trovate e gestite, per ogni fonte e regola, prima e dopo`
- **Pull request:** titolo `M2 - T16 Rapporto di qualità dei dati`. Nel testo scrivi i totali per fonte, le righe ancora da gestire e come hai provato che nessuna riga si perde.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T16** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
