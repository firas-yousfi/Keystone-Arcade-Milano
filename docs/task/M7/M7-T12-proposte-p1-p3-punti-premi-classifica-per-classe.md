# M7 - T12 · Proposte P1-P3: punti, premi, classifica per classe

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m7-t12-proposte-p1-p3-punti-premi-classifica-per-classe` |
| **Dipende da** | M1 - T10, M7 - T7, M7 - T11 |
| **Sblocca** | nessuna |

> **Proposta al cliente.** Questa task si fa solo se il cliente approva (esito del SAL 1, M1 - T10). Finché non c'è l'approvazione non si inizia e le ore non contano nel carico.

## Obiettivo

Solo se il cliente approva (P1-P3): punti, soglie per i premi e classifica per classe di dimensione. Agli espositori solo la loro posizione.

## Contesto

- Proposte (analisi §4.2): P1 punti per stand, P2 premi e sorteggio, P3 classifica live dei primi tre stand con sconto sul padiglione dell'edizione successiva. Quanti punti, quali soglie, chi vede la classifica e quanto vale lo sconto li decide il cliente (C13).
- Una classifica sui conteggi grezzi premia i più grandi: nel 2025 i primi 10 stand per scansioni sono tutti in P1 e grandi in media 90 m² (contro 31 m² per gli 84 con dati; correlazione 0,93). Per questo la classifica è per classe: **L** da 64 m² (13 stand con dati), **M** da 16 a 48 m² (38), **S** fino a 12 m² (33).
- Primi tre per classe nel 2025 senza la riga da 912 scansioni (verificati il 30/10): L `P1-A09` (2.141), `P1-A08` (1.532), `P1-A07` (1.496); M `P1-A12` (1.005), `P1-A03` (947), `P1-A14` (890); S `P2-C07` (250), `P3-B14` (221), `P2-C04` (212).
- Requisito: gli espositori non vedono i dati dei concorrenti: mostrano solo la **posizione**, mai i conteggi degli altri. Il contratto deve prevedere la pubblicazione del nome dei primi tre.
- Per i premi: un concorso a premi in Italia ha regole proprie, da verificare (D8). Per i minori, premi senza dati personali.

**Domande collegate** (testo intero, dall'analisi §11):

- **C13** (nell'elenco al cliente del mockup: n. 10): «Le proposte (analisi §4.2): QR e punti, premi e sorteggio, classifica dei primi tre con sconto, sconti per rinnovo e più stand, percentuale sugli stand migliori, app visitatore. Siete d'accordo? Con quali vincoli?»

## Input

| Cosa | Dove |
|---|---|
| Proposte e classi | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.2 (P1, P2, P3) |
| Approvazione e regole | `docs/decisioni/*esito-sal1.md` (M1 - T10): C13, D8 |
| Visite e QR | `docs/lavoro-svolto/M7/api-visite-e-portale.md` (M7 - T7) e `docs/lavoro-svolto/M7/qr-per-stand.md` (M7 - T11) |

## Cosa produrre

- Nel progetto `api/arcade/`: punti, soglie, `GET /api/classifica` (staff: posizioni e conteggi; espositore: solo la sua classe e posizione).
- `docs/lavoro-svolto/M7/punti-premi-classifica.md`: regole approvate dal cliente, come si calcola la classifica, cosa vede ciascun ruolo.

## Passi

1. Controlla in `docs/decisioni/*esito-sal1.md` cosa il cliente ha approvato di P1, P2 e P3. Per le parti non approvate non iniziare e segna «non fatta, in attesa».
2. Crea il ramo `m7-t12-proposte-p1-p3-punti-premi-classifica-per-classe` da `origin/main` e spingilo.
3. Scrivi nel documento le regole approvate (punti, soglie, sconto) e non le nostre bozze.
4. Classifica per classe L, M, S in base ai metri quadri. Lo staff vede posizioni e conteggi; l'espositore vede solo la propria classe e la propria posizione.
5. Prova con i dati 2025: i primi tre per classe sono quelli del Contesto.
6. Prova l'isolamento: l'espositore A non ottiene i conteggi di B.
7. Scrivi `docs/lavoro-svolto/M7/punti-premi-classifica.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Commit, push e pull request.

## Fatto quando

- I primi tre per classe nel 2025 sono quelli elencati nel Contesto.
- L'espositore vede solo la sua classe e la sua posizione.
- Le regole del documento sono quelle approvate dal cliente, con la fonte.
- `./mvnw test` passa.
- Il file `docs/lavoro-svolto/M7/punti-premi-classifica.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
```

## Cosa NON fare

- Non iniziare senza l'approvazione del cliente.
- Non mostrare agli espositori i conteggi degli altri stand.
- Non usare i nostri numeri d'esempio come regole del cliente.
- Non raccogliere dati personali dei minori per i premi.

## Dati

Pulito. Calcola sulle visite pulite. Anomalie da rispettare (analisi §9.3): riga da 912 scansioni in quarantena; 26 stand senza dati non entrano in classifica

## Consegna

- **Ramo:** `m7-t12-proposte-p1-p3-punti-premi-classifica-per-classe`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La classifica degli stand per classe di dimensione c'è, e gli espositori vedono solo la loro posizione`
- **Pull request:** titolo `M7 - T12 Proposte P1-P3: punti, premi, classifica per classe`. Nel testo scrivi le regole approvate con la fonte, i primi tre per classe e come hai provato l'isolamento.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T12** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
