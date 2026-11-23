# M4 - T5 · Prelazione e rinnovo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | mercoledì 25/11 |
| **Ramo** | `m4-t5-prelazione-e-rinnovo` |
| **Dipende da** | M1 - T10, M3 - T10, M4 - T3 |
| **Sblocca** | M5 - T3, M8 - T6, M8 - T8 |

## Obiettivo

Costruire la schermata del rinnovo: quali espositori possono rinnovare e lo stato della prelazione. Dopo la risposta del cliente (C6) si sa per quale edizione.

## Contesto

- Il listino dice «prelazione fino al 31 marzo 2026 sullo stesso stand»: è già scaduta. Il cliente ha risposto il 5/11 (C6): il rinnovo riguarda il 2027, cioè l'edizione dopo la fiera di dicembre; per il 2027 vale la stessa regola della prelazione, sugli espositori 2026, con la scadenza come parametro dell'edizione.
- Nei contratti 2025 `rinnovo = 1` significa «ha già esposto nel 2024» (70 contratti su 110); i contratti 2025 sono 110 e gli espositori del 2024 non tornati sono 18, del valore di 131.210 € (analisi §3).
- Il flusso che invita gli espositori a rinnovare è M5 - T3: l'app mostra chi è rinnovabile e lo stato.
- Il 2026 ha lo stesso numero di stand (130) del 2025: P1 e P3 sono quasi saturi, c'è spazio solo in P2 (analisi §9.5).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Risposta del cliente (C6): il rinnovo riguarda l'edizione **2027** (la fase «dopo» della demo apre il rinnovo per l'edizione successiva). La prelazione 2026 è scaduta il 31 marzo; per il 2027 vale la stessa regola, sugli espositori 2026, con la scadenza come parametro dell'edizione. `rinnovo = 1` vuol dire «ha già esposto nell'edizione precedente».
- **Novità del 21/11 per Andrea Asselle (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).** Come in M5 - T3: (1) per il 2027 mancano nel database l'edizione e il listino (`creaPreventivo` risponde che manca il listino): li carica Alessio come dati provvisori, e il pulsante «Rinnova» si prova solo dopo. (2) «Cosa produrre» dice «espositori del 2025»: per la risposta C6 sono quelli con un contratto 2026 firmato (`elencoContratti` con `edizione=2026`). (3) «Scadenza della prelazione come parametro dell'edizione»: **correzione del 23/11:** la colonna c'è, `pulito.edizione.scadenza_prelazione` (V003), e `leggiListino` la restituisce in `parametri_edizione.scadenza_prelazione`; per il 2026 e per il 2027 è vuota. Alessio scrive il 31/03/2027 (provvisorio, da confermare con il cliente) entro il 24/11 e l'app la legge da lì (nota del 23/11 in M4 - T6), come il flusso di M5 - T3: è quello che chiede la risposta C6 («scadenza come parametro dell'edizione»). Finché l'app usa la formula `ScadenzaPrelazione` con la data scritta dentro, il terzo punto del «Fatto quando» non è rispettato. (4) Lo stato «esercitata» non ha un'operazione né una colonna da leggere: vuol dire che esiste un contratto 2027 dello stesso espositore (`elencoContratti` con `edizione=2027`). Nessuna operazione nuova, quindi il connector non cambia.

**Domande collegate** (testo intero, dall'analisi §11):

- **C6** (nell'elenco al cliente del mockup: n. 6): «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?»

## Input

| Cosa | Dove |
|---|---|
| Risposta del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10): C6 |
| Regole | `docs/lavoro-svolto/M1/processo-di-vendita.md` (M1 - T1); `dati/originali/ARCADE_Commerciale.xlsx` foglio `Listino_2026`, riga `COND-PRELAZ` |
| Contratto e app | `docs/lavoro-svolto/M4/contratto.md` (M4 - T3) |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |

## Cosa produrre

- La schermata «Rinnovi»: elenco degli espositori del 2025 con lo stand, stato della prelazione (valida, scaduta, esercitata) e pulsante per creare il preventivo di rinnovo sullo stesso stand.
- `docs/lavoro-svolto/M4/prelazione-e-rinnovo.md`: regole usate, cosa dipende da C6.

## Passi

1. Crea il ramo `m4-t5-prelazione-e-rinnovo` da `origin/main` e spingilo.
2. Usa la risposta C6 del cliente (5/11, Contesto): rinnovo per l'edizione 2027, scadenza della prelazione come parametro dell'edizione.
3. Costruisci l'elenco: espositori con un contratto nell'edizione precedente, con lo stand, e lo stato della prelazione calcolato sulla data.
4. Il pulsante «Rinnova» apre il preventivo (M4 - T2) già compilato con lo stesso stand.
5. Se per mostrare l'elenco serve un'operazione che l'API non ha, **fermati** e dillo a Firas e ad Andrea Comin (il connector cambia).
6. Scrivi `docs/lavoro-svolto/M4/prelazione-e-rinnovo.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Prova su due espositori d'esempio. Scrivi il documento. Commit, push e pull request.

## Fatto quando

- L'elenco mostra gli espositori rinnovabili con stand e stato della prelazione.
- Il pulsante «Rinnova» apre un preventivo sullo stesso stand.
- Il documento dice che il rinnovo vale per il 2027 (risposta C6 del 5/11) e che la scadenza della prelazione è un parametro dell'edizione.
- Il file `docs/lavoro-svolto/M4/prelazione-e-rinnovo.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** apri «Rinnovi», scegli due espositori d'esempio e premi «Rinnova»: il preventivo si apre con lo stand giusto.

## Cosa NON fare

- Non cambiare la regola della prelazione: è quella del cliente (5/11).
- Non inviare messaggi agli espositori: è M5 - T3.
- Non toccare i contratti storici.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m4-t5-prelazione-e-rinnovo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'app mostra chi può rinnovare lo stand e lo stato della prelazione`
- **Pull request:** titolo `M4 - T5 Prelazione e rinnovo`. Nel testo scrivi per quale edizione hai costruito il rinnovo e cosa dipende ancora da C6.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M4 - T5** …` e aggiungi in fondo alla riga `· fatto il 25/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
