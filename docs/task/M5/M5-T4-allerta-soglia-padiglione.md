# M5 - T4 · Allerta soglia padiglione

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | venerdì 27/11 |
| **Ramo** | `m5-t4-allerta-soglia-padiglione` |
| **Dipende da** | M2 - T5, M3 - T7, M7 - T4 |
| **Sblocca** | M8 - T7 |

## Obiettivo

Costruire il flusso che legge le presenze nei padiglioni e avvisa quando superano la soglia, senza consumare il limite di esecuzioni.

## Contesto

- Fase «durante»: lo staff non ha in tempo reale il numero di persone presenti in ogni padiglione (brief p. 5). Il flusso legge `GET /api/presenze?giorno=` (nel connector) e avvisa sopra soglia.
- Le presenze sono una stima con permanenza media (M2 - T5). La soglia è una percentuale della capienza: le capienze del mockup (P1 15.000, P2 4.500, P3 2.300) sono esempi nostri; quelle vere e chi riceve l'avviso li ha chiesti C2 al cliente.
- Limite di 750 esecuzioni al mese per tutti i flussi: un controllo ogni 5 minuti per 10 ore sono 120 esecuzioni al giorno, 360 nei tre giorni dell'edizione. Per questo il flusso si attiva solo nei giorni dell'evento e nelle prove.
- Un avviso per ogni attraversamento della soglia, non uno ogni controllo.
- I flussi stanno nell'ambiente Developer comune (M3 - T3), nella soluzione ARCADE, e usano il custom connector (premium). Nell'ambiente Developer il limite è di 750 esecuzioni di flusso al mese (analisi §5.1): tutti i flussi insieme devono starci.
- Chi possiede i flussi dovrebbe essere un account di servizio del progetto, non una persona (decisioni §5): chiedi a Firas quale account usare.

**Domande collegate** (testo intero, dall'analisi §11):

- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»

## Input

| Cosa | Dove |
|---|---|
| Decisione su presenze e capienze | `docs/decisioni/*presenze-permanenza-capienze.md` (M2 - T5) |
| Operazione | `GET /api/presenze?giorno=` (`docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5)) e l'implementazione di M7 - T4 |
| Simulatore | `caricamento/simulatore/` (M7 - T5): serve per la prova |

## Cosa produrre

- Il flusso «Allerta soglia padiglione» nella soluzione ARCADE.
- `docs/lavoro-svolto/M5/allerta-soglia.md`: soglie, destinatari, intervallo di controllo, quando si attiva e si spegne, esecuzioni al giorno.

## Passi

1. Crea il ramo `m5-t4-allerta-soglia-padiglione` da `origin/main` e spingilo.
2. Controlla sulla documentazione ufficiale di Power Automate le azioni che usi (approvazioni, posta, ricorrenza) e scrivi quali sono standard e quali premium.
3. Costruisci il flusso a ricorrenza ogni 5 minuti: legge le presenze per padiglione e confronta con la soglia (soglia = percentuale della capienza, parametri del flusso).
4. Manda un solo avviso per padiglione a ogni attraversamento verso l'alto; riarma l'avviso quando la presenza scende sotto la soglia.
5. Il flusso è spento di default: si accende solo nei giorni dell'evento e per le prove.
6. Prova con il simulatore (M7 - T5) alla velocità 5× sul 20/12/2025: l'avviso arriva quando le presenze stimate superano la soglia provvisoria e non si ripete a ogni controllo.
7. Scrivi `docs/lavoro-svolto/M5/allerta-soglia.md` con le esecuzioni al giorno. Commit, push e pull request.

## Fatto quando

- Con il simulatore sul 20/12/2025 arriva un avviso quando la presenza stimata di un padiglione supera la soglia, e uno solo per attraversamento.
- Il flusso è spento di default e le esecuzioni al giorno sono scritte nel documento (120 con il controllo ogni 5 minuti per 10 ore).
- Soglie e destinatari sono parametri, non scritti nel flusso.
- Il documento dice quali capienze sono provvisorie e cosa dipende da C2.
- Il file `docs/lavoro-svolto/M5/allerta-soglia.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** accendi il flusso, lancia il simulatore a 5× sul 20/12/2025 con una soglia bassa e controlla che arrivi un avviso per padiglione, non uno a ogni controllo; poi spegni il flusso.

## Cosa NON fare

- Non lasciare il flusso acceso fuori dai giorni dell'evento.
- Non scrivere nel flusso capienze o destinatari.
- Non presentare come vere le capienze del mockup.
- Non decidere C2: segna IN ATTESA.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m5-t4-allerta-soglia-padiglione`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Lo staff riceve un avviso quando un padiglione supera la soglia, senza ripetizioni`
- **Pull request:** titolo `M5 - T4 Allerta soglia padiglione`. Nel testo scrivi le esecuzioni al giorno, come hai provato con il simulatore e cosa dipende da C2.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M5 - T4** …` e aggiungi in fondo alla riga `· fatto il 27/11` (la data vera).
