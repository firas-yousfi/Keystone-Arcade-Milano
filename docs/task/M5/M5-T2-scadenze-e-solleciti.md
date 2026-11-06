# M5 - T2 · Scadenze e solleciti

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m5-t2-scadenze-e-solleciti` |
| **Dipende da** | M1 - T10, M3 - T10, M4 - T4 |
| **Sblocca** | M8 - T6 |

## Obiettivo

Costruire il flusso che manda un promemoria 7 giorni prima della scadenza di acconto e saldo, un sollecito il giorno dopo e, dopo altri 15 giorni, passa la pratica all'amministrazione, restando sotto le 750 esecuzioni al mese.

## Contesto

- Nei dati il 61% degli acconti è pagato in ritardo (18 giorni in media, 45 al massimo): i solleciti servono davvero (analisi §8.2). Il cliente (5/11) vuole un promemoria una settimana prima della scadenza e un sollecito il giorno dopo; dopo altri 15 giorni la pratica passa all'amministrazione.
- Gli 8 contratti con acconto senza data e saldo pagato sono date mancanti più che crediti: sono anomalie, non solleciti. Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti ancora aperti (risposta C8 del cliente, 5/11): compaiono come tali nell'app e nei report, ma il flusso lavora sull'edizione in corso e non scrive per le edizioni passate.
- Se acconto e saldo scadono lo stesso giorno (chi firma tardi, C8), il flusso manda un solo promemoria per contratto che nomina entrambe le scadenze: due messaggi lo stesso giorno sarebbero un'esecuzione in più per niente.
- Un flusso a ricorrenza giornaliera si avvia una volta al giorno (circa 30 esecuzioni al mese) e cicla sui pagamenti in scadenza: tienilo così e non un flusso per contratto, per restare sotto il limite.
- Le scadenze si leggono con `GET /api/contratti` (`elencoContratti`, `docs/lavoro-svolto/M1/operazioni-api.md`). Se manca nel connector, **fermati** e avvisa Firas e Andrea Comin.
- I flussi stanno nell'ambiente Developer comune (M3 - T3), nella soluzione ARCADE, e usano il custom connector (premium). Nell'ambiente Developer il limite è di 750 esecuzioni di flusso al mese (analisi §5.1): tutti i flussi insieme devono starci.
- Chi possiede i flussi dovrebbe essere un account di servizio del progetto, non una persona (decisioni §5): chiedi a Firas quale account usare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Tempi decisi dal cliente: **promemoria una settimana prima** della scadenza (non 3 giorni), sollecito il giorno dopo e, dopo altri 15 giorni, la pratica passa all'amministrazione. L'e-mail del referente in anagrafica va bene per tutto, con copia all'ufficio commerciale. **In prova non si scrive agli indirizzi dell'anagrafica:** si usano indirizzi del team. Acconto e saldo scadono insieme (15 giorni dopo la firma) quando l'acconto cadrebbe dopo il saldo: un solo promemoria che nomina entrambe le scadenze.

**Domande collegate** (testo intero, dall'analisi §11):

- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»

## Input

| Cosa | Dove |
|---|---|
| Regole dei pagamenti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §8.2; `docs/lavoro-svolto/M1/processo-di-vendita.md` |
| Schermata dei pagamenti | `docs/lavoro-svolto/M4/acconti-e-saldi.md` (M4 - T4) |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Risposta del cliente | `docs/decisioni/*esito-sal1.md` (M1 - T10): C8 |

## Cosa produrre

- Il flusso «Scadenze e solleciti» (ricorrenza giornaliera) nella soluzione ARCADE.
- `docs/lavoro-svolto/M5/scadenze-e-solleciti.md`: diagramma, testi dei messaggi in italiano, destinatari, numero di esecuzioni al mese.

## Passi

1. Crea il ramo `m5-t2-scadenze-e-solleciti` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale di Power Automate le azioni che usi (approvazioni, posta, ricorrenza) e scrivi quali sono standard e quali premium.
3. Costruisci il flusso a ricorrenza giornaliera: legge i pagamenti in scadenza e in ritardo e per ognuno manda il messaggio giusto (promemoria a 7 giorni dalla scadenza; sollecito il giorno dopo; passaggio all'amministrazione dopo altri 15 giorni).
4. Scrivi i testi in italiano, gentili e brevi, con contratto, scadenza e importo se registrato.
5. Durante le prove invia solo a indirizzi del team: gli indirizzi dell'anagrafica sono dati personali (anche se inventati).
6. Prova con pagamenti d'esempio: uno a 3 giorni dalla scadenza, uno scaduto da un giorno, uno già pagato (nessun messaggio).
7. Calcola le esecuzioni al mese di questo flusso e di tutti gli altri: la somma sotto 750.
8. Scrivi `docs/lavoro-svolto/M5/scadenze-e-solleciti.md`. Commit, push e pull request.

## Fatto quando

- Un pagamento a 7 giorni dalla scadenza riceve il promemoria; uno scaduto da un giorno il sollecito; uno scaduto da 16 giorni passa all'amministrazione; uno pagato niente.
- Il flusso è uno solo, a ricorrenza giornaliera.
- Le esecuzioni al mese di tutti i flussi sono stimate e sotto 750.
- Nessun messaggio è partito verso indirizzi dell'anagrafica durante le prove.
- Il file `docs/lavoro-svolto/M5/scadenze-e-solleciti.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** prepara tre pagamenti d'esempio con le scadenze sopra, avvia il flusso a mano e controlla i messaggi ricevuti dal team.

## Cosa NON fare

- Non inviare messaggi agli indirizzi dell'anagrafica durante le prove.
- Non fare un flusso per contratto.
- Non trattare le date mancanti come solleciti: sono anomalie.
- Non riaprire C8 e N4: il cliente ha deciso il 5/11 i tempi (promemoria una settimana prima, sollecito il giorno dopo, passaggio all'amministrazione dopo altri 15 giorni) e che l'e-mail del referente va bene per tutto, con copia all'ufficio commerciale.

## Dati

Pulito. Il flusso legge i pagamenti puliti. Anomalie da rispettare (analisi §9.3): gli acconti senza data (8) e l'acconto dopo il saldo (2) non generano solleciti e sono nella coda delle anomalie; gli 8 saldi senza data sono crediti aperti di edizioni passate e non generano solleciti

## Consegna

- **Ramo:** `m5-t2-scadenze-e-solleciti`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi deve pagare riceve un promemoria prima della scadenza e un sollecito il giorno dopo`
- **Pull request:** titolo `M5 - T2 Scadenze e solleciti`. Nel testo scrivi le esecuzioni stimate al mese e cosa dipende da C8.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M5 - T2** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
