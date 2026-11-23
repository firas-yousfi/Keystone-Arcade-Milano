# M5 - T3 · Campagna di rinnovo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m5-t3-campagna-di-rinnovo` |
| **Dipende da** | M1 - T10, M3 - T10, M4 - T5 |
| **Sblocca** | M8 - T6, M8 - T8 |

## Obiettivo

Costruire il flusso che invita gli espositori a rinnovare, per l'edizione e con la prelazione stabilite dalla risposta del cliente (C6).

## Contesto

- La prelazione a listino scade il 31/03/2026 ed è già passata. Il cliente ha risposto il 5/11 (C6): il flusso di rinnovo riguarda il 2027, sugli espositori 2026 (analisi §8.3).
- Nei contratti 2025 `rinnovo = 1` significa «ha già esposto nel 2024» (70 su 110).
- I destinatari sono i referenti dell'anagrafica (`referente`, `email_referente`): dati personali, anche se i nomi sono inventati. Durante le prove si scrive solo a indirizzi del team.
- Gli espositori rinnovabili si leggono con `GET /api/contratti` sull'edizione precedente (`elencoContratti`, `docs/lavoro-svolto/M1/operazioni-api.md`). Se manca nel connector, **fermati** e avvisa il team.
- I flussi stanno nell'ambiente Developer comune (M3 - T3), nella soluzione ARCADE, e usano il custom connector (premium). Nell'ambiente Developer il limite è di 750 esecuzioni di flusso al mese (analisi §5.1): tutti i flussi insieme devono starci.
- Chi possiede i flussi dovrebbe essere un account di servizio del progetto, non una persona (decisioni §5): chiedi al team quale account usare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Risposta del cliente (C6): il rinnovo riguarda l'edizione **2027**; la prelazione 2026 è scaduta il 31 marzo e per il 2027 vale la stessa regola, sugli espositori 2026, con la scadenza come parametro. L'e-mail del referente in anagrafica va bene, con copia all'ufficio commerciale; **in prova non si scrive agli indirizzi dell'anagrafica**: si usano indirizzi del team.
- **Novità del 21/11 per Babacar (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).** Il rinnovo è per il 2027, ma nel database non c'è l'edizione 2027 e non c'è il suo listino: `creaPreventivo` per il 2027 risponde che manca il listino, e nessuna task li carica. Li carica Alessio come dati e non come schema (una riga in `pulito.edizione` con date provvisorie e le voci del listino 2027, copia di quello del 2026 con i prezzi da confermare con il cliente). Gli espositori rinnovabili sono quelli con un contratto 2026 firmato (`elencoContratti` con `edizione=2026`), non quelli del 2025. La scadenza della prelazione sta in `pulito.edizione.scadenza_prelazione` e `leggiListino` la restituisce in `parametri_edizione.scadenza_prelazione` (correzione del 23/11: il 21/11 era scritto che la colonna non c'era): leggila da lì, è la stessa dell'app (M4 - T5). Alessio scrive il valore 2027, provvisorio (31/03/2027), entro il 24/11 (nota del 23/11 in M8 - T8). «Esercitata» vuol dire che esiste un contratto 2027 dello stesso espositore. Per leggere i contratti basta il ruolo `commerciale` (`demo.commerciale@esempio.test`, M8 - T11): `X-Utente-Email` è un parametro di ogni operazione (contratto 1.2.0).

**Domande collegate** (testo intero, dall'analisi §11):

- **C6** (nell'elenco al cliente del mockup: n. 6): «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?»

## Input

| Cosa | Dove |
|---|---|
| Risposta del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10): C6 |
| Schermata dei rinnovi | `docs/lavoro-svolto/M4/prelazione-e-rinnovo.md` (M4 - T5) |
| Anagrafica | `dati/originali/ARCADE_Commerciale.xlsx`, foglio `Espositori`: `id_espositore`, `ragione_sociale`, `referente`, `email_referente` |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |

## Cosa produrre

- Il flusso «Campagna di rinnovo» nella soluzione ARCADE.
- `docs/lavoro-svolto/M5/campagna-di-rinnovo.md`: a chi scrive, quando, il testo dell'invito in italiano, come si ferma, numero di esecuzioni.

## Passi

1. Crea il ramo `m5-t3-campagna-di-rinnovo` da `origin/main` e spingilo.
2. Usa la risposta C6 del cliente (5/11, Contesto): edizione 2027 e scadenza della prelazione come parametri del flusso.
3. Controlla sulla documentazione ufficiale di Power Automate le azioni che usi (approvazioni, posta, ricorrenza) e scrivi quali sono standard e quali premium.
4. Scrivi il testo dell'invito in italiano: edizione, stato della prelazione, stand attuale, come rispondere.
5. Costruisci il flusso: un'esecuzione manuale (non automatica) che prende gli espositori rinnovabili e invia l'invito. Un flusso lanciato per errore non deve scrivere a tutti: serve una conferma.
6. Prova con due indirizzi del team al posto di quelli dell'anagrafica.
7. Scrivi `docs/lavoro-svolto/M5/campagna-di-rinnovo.md`. Commit, push e pull request.

## Fatto quando

- Con la conferma il flusso invia l'invito a due indirizzi di prova; senza conferma non invia niente.
- Il testo dell'invito è in italiano e riporta edizione e stato della prelazione.
- Nessun messaggio è partito verso indirizzi dell'anagrafica.
- Il documento dice cosa dipende da C6.
- Il file `docs/lavoro-svolto/M5/campagna-di-rinnovo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m5-t3-campagna-di-rinnovo` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** lancia il flusso con due indirizzi del team: senza conferma non parte niente, con conferma arrivano due inviti.

## Cosa NON fare

- Non scrivere agli indirizzi dell'anagrafica durante le prove.
- Non avviare il flusso in automatico.
- Non cambiare la regola della prelazione: è quella del cliente (5/11).

## Dati

Pulito. Il flusso legge l'anagrafica pulita. I referenti sono dati personali: usati solo nel flusso, mai copiati in documenti

## Consegna

- **Ramo:** `m5-t3-campagna-di-rinnovo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Gli espositori rinnovabili ricevono un invito a rinnovare, dopo una conferma`
- **Pull request:** titolo `M5 - T3 Campagna di rinnovo`. Nel testo scrivi come hai provato il flusso senza scrivere agli indirizzi veri e cosa dipende da C6.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M5 - T3** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
