# M3 - T3 · Ambiente Developer

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m3-t3-ambiente-developer` |
| **Dipende da** | M0 - T1 |
| **Sblocca** | M3 - T7, M3 - T11, M4 - T1, M9 - T1 |

## Obiettivo

Creare (o verificare) l'ambiente Developer comune della Power Platform, con due amministratori (te e un'altra persona) e gli altri cinque come maker, e scrivere come si entra. Tutti devono esserci entro il 13/11.

## Contesto

- Un solo ambiente Developer comune, con la soluzione ARCADE dentro (analisi §4.1 n. 17). La fonte vera è l'ambiente: Git serve da storico e backup.
- Scadenze (documentazione Microsoft, analisi §5.4): dal 15/11/2026 non si creano più ambienti Developer non gestiti; dal 15/12/2026 quelli esistenti sono sospesi; dal 15/01/2027 eliminati. Gli ambienti inattivi da 30 giorni si disabilitano. È per sviluppo e test, non per la produzione. Gli utenti non vengono aggiunti in automatico: si aggiungono a mano.
- Per questo l'ambiente va creato **prima del 15/11** e tutti devono essere dentro entro il 13/11. Dove vive la soluzione dopo il 15/12 lo decide M9 - T1.
- I flussi dell'ambiente Developer hanno un limite di 750 esecuzioni al mese (analisi §5.1).
- Licenze: il connettore PostgreSQL e il custom connector sono premium; il Developer Plan li include per sviluppo e test (analisi §5.4). Le cifre dei piani non sono state verificate.

**Domande collegate** (testo intero, dall'analisi §11):

- **D4** (nell'elenco al docente del mockup: n. 4): «Dove deve vivere la soluzione dopo il 15/12 (tenant, ambiente gestito, licenze premium)?»

## Input

| Cosa | Dove |
|---|---|
| Scadenze e limiti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.4 e §10.1; `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §5 «Ambiente comune e versionamento» |
| Persone | sei colleghi più te: Firas, Vincenzo, Alessio, Andrea Asselle, Albert, Andrea Comin, Babacar |
| Documentazione ufficiale | pagina Microsoft del Power Apps Developer Plan e aggiunta di utenti a un ambiente |

## Cosa produrre

- L'ambiente Developer creato o verificato, con due amministratori e tutti gli altri come maker.
- `docs/lavoro-svolto/M3/ambiente-developer.md`: nome, indirizzo (URL) dell'ambiente, chi è amministratore e chi maker, passi per entrare, scadenze, cosa non fare. Senza password.

## Passi

1. Crea il ramo `m3-t3-ambiente-developer` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale quali account Microsoft servono per il Developer Plan (di lavoro o di scuola? personali?) e scrivilo. Se serve un account che i colleghi non hanno, dillo subito a Firas.
3. Crea l'ambiente Developer (oppure verifica quello che esiste) e annota nome e indirizzo.
4. Aggiungi come amministratori te e un'altra persona (così l'ambiente non resta bloccato), e gli altri cinque come maker. Ognuno deve accettare.
5. Chiedi a ognuno di aprire l'ambiente da make.powerapps.com e di confermare che lo vede. Scrivi la data in cui ognuno è dentro.
6. Scrivi `docs/lavoro-svolto/M3/ambiente-developer.md` con le scadenze del 15/11, 15/12 e 15/01 e la regola dei 30 giorni di inattività (chi apre l'ambiente almeno ogni tanto lo tiene vivo).
7. Commit, push e pull request.

## Fatto quando

- L'ambiente esiste e ha due amministratori.
- Tutti i sette sono dentro, con la data di conferma per ciascuno (entro il 13/11).
- Il documento ha l'indirizzo, i passi, le scadenze e cosa non fare, e non contiene password.
- Il file `docs/lavoro-svolto/M3/ambiente-developer.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -E '15/11|15/12|15/01' docs/lavoro-svolto/M3/ambiente-developer.md   # almeno 3
```

## Cosa NON fare

- Non scrivere password o chiavi nel documento.
- Non creare più di un ambiente comune.
- Non rimandare a dopo il 15/11: dopo non se ne creano più.
- Non usarlo per la produzione.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t3-ambiente-developer`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'ambiente comune della Power Platform esiste e ci sono tutti e sette, con le scadenze scritte`
- **Pull request:** titolo `M3 - T3 Ambiente Developer`. Nel testo scrivi l'indirizzo dell'ambiente (non le credenziali), chi è dentro e i problemi di account.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T3** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
