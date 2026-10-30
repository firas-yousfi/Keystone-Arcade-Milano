# M7 - T11 · Proposta P1: QR per stand e codice del giorno

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m7-t11-proposta-p1-qr-per-stand-e-codice-del-giorno` |
| **Dipende da** | M1 - T10, M7 - T9 |
| **Sblocca** | M7 - T12 |

> **Proposta al cliente.** Questa task si fa solo se il cliente approva (esito del SAL 1, M1 - T10). Finché non c'è l'approvazione non si inizia e le ore non contano nel carico.

## Obiettivo

Solo se il cliente approva (P1): ogni stand ha un QR e un codice che cambia ogni giorno, calcolato con l'ora del server, per contare le visite e limitare gli abusi.

## Contesto

- Proposta P1 (analisi §4.2): ogni stand espone un QR; il visitatore lo scansiona con l'app e guadagna punti. Un QR fisso si può fotografare e scansionare da casa: per questo il codice cambia ogni giorno e conta l'ora del server, non quella del telefono. Proposta anti-abuso: un punto per stand e per giorno.
- Le scansioni contano solo i visitatori che usano l'app: va misurato il tasso di adozione (utenti dell'app divisi persone entrate) per non sottostimare gli stand.
- Per l'organizzatore la visita è legata a un account (pseudonimo): serve l'informativa sulla privacy. Per i minori, account senza dati personali ulteriori.
- Si costruisce solo dopo l'approvazione del cliente (C13, esito del SAL 1).

**Domande collegate** (testo intero, dall'analisi §11):

- **C13** (nell'elenco al cliente del mockup: n. 10): «Le proposte (analisi §4.2): QR e punti, premi e sorteggio, classifica dei primi tre con sconto, sconti per rinnovo e più stand, percentuale sugli stand migliori, app visitatore. Siete d'accordo? Con quali vincoli?»

## Input

| Cosa | Dove |
|---|---|
| Proposta | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.2, P1 |
| Approvazione | `docs/decisioni/*esito-sal1.md` (M1 - T10) |
| Pagina di scansione | `docs/lavoro-svolto/M7/pagina-di-scansione.md` (M7 - T9) |

## Cosa produrre

- Nel progetto `api/arcade/`: il QR di ogni stand con codice del giorno e il controllo del codice in `POST /api/visite`.
- `docs/lavoro-svolto/M7/qr-per-stand.md`: come si genera il codice del giorno, come si stampano i QR, come si controlla.

## Passi

1. Controlla che il cliente abbia approvato P1 in `docs/decisioni/*esito-sal1.md`. Se no, non iniziare e segna la task «non fatta, in attesa».
2. Crea il ramo `m7-t11-proposta-p1-qr-per-stand-e-codice-del-giorno` da `origin/main` e spingilo.
3. Il codice del giorno si ricava da stand, data (del server) e un segreto tenuto nell'ambiente, non nel repository. Scrivi come.
4. Genera il QR di ogni stand (130) con il codice del giorno. Controlla la documentazione della libreria che usi; installala solo nel progetto.
5. `POST /api/visite` accetta solo il codice del giorno e conta un punto per stand e per giorno e account.
6. Prova: il codice di ieri è rifiutato; il codice di oggi vale; due scansioni lo stesso giorno contano una.
7. Scrivi `docs/lavoro-svolto/M7/qr-per-stand.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Scrivi il documento. Commit, push e pull request.

## Fatto quando

- Il codice di ieri è rifiutato, quello di oggi accettato.
- Due scansioni dello stesso stand lo stesso giorno contano un punto.
- Il segreto non è nel repository.
- L'approvazione del cliente è citata nel documento.
- Il file `docs/lavoro-svolto/M7/qr-per-stand.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** scansiona un QR con il codice di oggi (visita registrata), con quello di ieri (rifiutato) e due volte lo stesso giorno (un punto).

## Cosa NON fare

- Non iniziare senza l'approvazione del cliente.
- Non mettere il segreto nel repository.
- Non usare l'ora del telefono.
- Non salvare dati personali dei minori.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m7-t11-proposta-p1-qr-per-stand-e-codice-del-giorno`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Ogni stand ha un QR con un codice che cambia ogni giorno e conta una visita al giorno`
- **Pull request:** titolo `M7 - T11 Proposta P1: QR per stand e codice del giorno`. Nel testo scrivi come hai generato il codice, come hai provato gli abusi e l'approvazione del cliente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T11** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
