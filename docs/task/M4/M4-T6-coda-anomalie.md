# M4 - T6 · Coda anomalie

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | mercoledì 25/11 |
| **Ramo** | `m4-t6-coda-anomalie` |
| **Dipende da** | M2 - T10, M3 - T7, M7 - T8 |
| **Sblocca** | nessuna |

## Obiettivo

Costruire la schermata con le righe in quarantena: l'ufficio le corregge o le esclude. Le azioni cambiano lo stato della coda, mai il file del cliente.

## Contesto

- Le righe che i dati non riescono a pulire vanno in quarantena con il motivo (analisi §9). La coda è il punto dove l'ufficio le gestisce (decisioni §3).
- Le due operazioni dell'API per la coda sono `GET /api/anomalie` e `PATCH /api/anomalie/{id}` (M7 - T8). Stati: da gestire, corretta, esclusa.
- Il mockup ha già una tabella d'esempio (fonte, riga, motivo, proposta, azione): è il punto di partenza.
- I motivi vanno scritti in italiano chiaro per l'ufficio (M1 - T4, M2 - T10).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** La coda ha meno righe di quelle previste: i 3 collegamenti dei contratti 2024 sono confermati dal cliente e gli 8 saldi senza data sono crediti aperti (si vedono in M4 - T4), quindi non sono in quarantena. In coda restano, fra le altre, la riga da 912 scansioni, i codici assenti nei tornelli, gli 8 acconti senza data e i 2 acconti pagati dopo il saldo.
- **Novità del 21/11 per Andrea Asselle (contratto 1.2.0, `docs/decisioni/2026-11-21-contratto-1-2-0.md`).** `elencoAnomalie` e `aggiornaAnomalia` sono in `main` dal 20/11 (M7 - T8), ma l'API vera pubblicata il 18/11 non le ha: dopo la ripubblicazione (Andrea Comin, 23/11) riprovale dal connector e scrivilo nel documento (in M3 - T10 erano «da riprovare»). Le chiama anche un utente `commerciale` (per la demo `demo.commerciale@esempio.test`); `X-Utente-Email` è un parametro di ogni operazione.

**Domande collegate** (testo intero, dall'analisi §11):

- **C12** (nell'elenco al cliente del mockup: n. 13): «Dati. Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (analisi §9.3)? A che servono i codici SCUOLA e STUDENTI?»

## Input

| Cosa | Dove |
|---|---|
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5): `elencoAnomalie`, `aggiornaAnomalia` |
| Quarantena e stati | `docs/lavoro-svolto/M2/regole-e-quarantena.md` (M2 - T10) |
| Mockup | `SAL 1/keystone-arcade-milano.html`, sezione «I numeri e i dati», «La coda delle anomalie» |

## Cosa produrre

- La schermata «Anomalie»: elenco con fonte, riga, motivo, proposta e azioni «Correggi» ed «Escludi».
- `docs/lavoro-svolto/M4/coda-anomalie.md`: come si usa, cosa succede a una riga, immagini.

## Passi

1. Crea il ramo `m4-t6-coda-anomalie` da `origin/main` e spingilo.
2. Elenca le righe `da_gestire` per fonte, con il motivo e la proposta.
3. «Correggi» chiede il valore corretto e chiama `aggiornaAnomalia` con stato `corretta`; «Escludi» chiede il motivo e mette stato `esclusa`.
4. Mostra quante righe ci sono per stato.
5. Prova con le righe già in quarantena (per esempio la riga da 912 scansioni e i pagamenti anomali).
6. Scrivi `docs/lavoro-svolto/M4/coda-anomalie.md`. Commit, push e pull request.

## Fatto quando

- L'elenco mostra tutte le righe `da_gestire` con fonte e motivo.
- «Correggi» ed «Escludi» cambiano lo stato nella coda e la riga esce dall'elenco.
- Nessuna azione modifica i file del cliente.
- Il conteggio per stato torna con la tabella di quarantena.
- Il file `docs/lavoro-svolto/M4/coda-anomalie.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** escludi una riga di prova e correggine un'altra; controlla il conteggio per stato e che la riga sparisca dall'elenco.

## Cosa NON fare

- Non modificare il file del cliente né i dati grezzi.
- Non cancellare righe: si cambia lo stato.
- Non mostrare nella coda dati personali oltre a quelli necessari.

## Dati

Grezzo, pulito e quarantena. L'app non tocca il grezzo: lavora sulla quarantena. Anomalie in coda: tutte quelle che le regole di analisi §9.3 mandano in quarantena (riga da 912 scansioni, codici assenti nei tornelli, pagamenti anomali…)

## Consegna

- **Ramo:** `m4-t6-coda-anomalie`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'ufficio vede le righe in quarantena e le corregge o le esclude senza toccare i file del cliente`
- **Pull request:** titolo `M4 - T6 Coda anomalie`. Nel testo scrivi come hai provato le azioni e il conteggio per stato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T6** …` e aggiungi in fondo alla riga `· fatto il 25/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
