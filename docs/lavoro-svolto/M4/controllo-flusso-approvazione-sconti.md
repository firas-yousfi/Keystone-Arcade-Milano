# Controllo del flusso «Approvazione sconti» di M5 - T1 (21/11/2026)

Controllo fatto da Andrea Asselle, che amministra l'ambiente `ARCADE-dev`, perché lo chiede la nota di Firas in
[M4 - T4](../../task/M4/M4-T4-acconti-e-saldi.md) («Da fare per prima», decisione del
[21/11](../../decisioni/2026-11-21-controllo-delle-task-aperte.md)). Firas ha chiesto di averne il risultato in un file
a parte. Il lavoro di M5 - T1 è di Babacar: questo documento non lo sostituisce, dice com'è il flusso oggi.

## Perché è stato fatto

In `main` di M5 - T1 non c'era niente: nessun ramo, la soluzione esportata il 19/11 senza flussi, e
`docs/lavoro-svolto/M5/approvazione-sconti.md` vuoto, ma la casella in `README-STATO.md` risultava spuntata (commit
`b97909d`, senza «fatto il»). Il flusso poteva essere stato costruito solo nell'ambiente.

## Cosa ho guardato e come

Tutto **in sola lettura**, da Power Automate: la pagina dei dettagli del flusso, la cronologia delle esecuzioni e,
aprendo l'editor solo per leggere, il disegno. **Non l'ho lanciato, non l'ho modificato e non l'ho salvato.** In più ho
controllato dall'app in Studio se il flusso è collegato.

## Cosa c'è

| | |
|---|---|
| Flusso | «Approvazione sconti», nella soluzione ARCADE di `ARCADE-dev` |
| Proprietario | Babacar Sy: proprietario principale e unico comproprietario |
| Date | creato il 19/11/2026 alle 13:24, ultima modifica il 20/11/2026 alle 17:18 |
| Stato e tipo | acceso; istantaneo, con avvio «Power Apps (V2)» |
| Input | `contrattoId` (testo) e `approvatoreEmail` (email): l'approvatore è un **parametro** |
| Connessioni | «ARCADE Milano» e «Standard approvals», tutte e due valide |
| Esecuzioni in 28 giorni | **una sola**, il 20/11 alle 17:17 (663 ms): fallita |
| Altri flussi | nessun altro nell'elenco della soluzione (non ci sono quelli di M5 - T2, T3 e T4) |

L'esecuzione fallita è una prova con un id inventato, `CTR-001`: il primo passo («Elenca i contratti», cioè
`elencoContratti`) ha avuto dall'API `404` con `{"errore": "Contratto non trovato."}`, che è la risposta giusta per un id
che non esiste. Quindi **nessuna esecuzione è mai arrivata oltre il primo passo**, e l'ultima modifica è di un minuto
dopo: il flusso non è mai stato provato su un contratto vero.

## Com'è fatto

```
Avvio: Power Apps (V2), con contrattoId e approvatoreEmail
1. Elenca i contratti (id_contratto = contrattoId)
2. Per ogni contratto letto:
   Componi: sconto_pct
   Condizione: sconto ≤ 10
     Sì → Registra esito: approvato, «Approvazione automatica…», approvato_da = «Sistema (approvazione automatica)»
     No → Condizione 2: sconto ≤ 20
            Sì → Avvia e attendi un'approvazione (primo a rispondere, assegnata a approvatoreEmail)
                 Condizione 3: Risultato = Approve
                    Sì → (vuoto)
                    No → Per ogni risposta: Registra esito: rifiutato (commento dell'approvatore, approvato_da = approvatoreEmail)
                 Per ogni risposta: Registra esito: approvato (commento, approvato_da = approvatoreEmail)   ← fuori dalla condizione
            No → Registra esito: rifiutato, «Sconto non ammesso: supera il 20%», approvato_da = «Sistema (rifiuto automatico)»
```

## Le azioni una per una

I valori letti nell'editor, con i nomi che le azioni hanno nel flusso. Dove il nome di un campo è troncato nello
schermo lo dico.

| # | Azione | Campi e valori |
|---|---|---|
| 0 | **Power Apps (V2)** (avvio) | input `contrattoId` (testo) e `approvatoreEmail` (indirizzo di posta) |
| 1 | **Elenca i contratti** (connector «ARCADE Milano») | `id_contratto` = `contrattoId`; `edizione`, `stato`, `id_espositore` e `codice_stand` vuoti |
| 2 | **Applica a ogni** | sull'output «Corpo» del passo 1 |
| 2a | **Componi** | Input = `sconto_pct` |
| 2b | **Condizione** | l'Output di «Componi» **è minore o uguale a** `10` |
| 2c | «Se sì»: **Registra l'esito dell'approvazione** | `id_contratto` = `contrattoId`; `esito` = `approvato`; `commento` = «Approvazione automatica: sconto entro la soglia del 10%»; `approvato_da` = «Sistema (approvazione automatica)» |
| 2d | «Se no»: **Condizione 2** | l'Output di «Componi» è minore o uguale a `20` |
| 2e | Condizione 2, «Se sì»: **Avvia e attendi un'approvazione** | Tipo di approvazione = «Approva/Rifiuta - Primo a rispondere»; Titolo = «Approvazione sconto contratto » + `contrattoId`; Assegnato a = `approvatoreEmail`; Dettagli = «Espositore: » + il nome dell'espositore (`espositore/ragi…`, troncato) + « - Sconto richiesto: » + `sconto_pct` + « % (inserire commento obbligatorio)»; il collegamento e la descrizione dell'elemento sono vuoti |
| 2f | Subito dopo: **Condizione 3** | il Risultato dell'approvazione **è uguale a** `Approve`; il ramo «Se sì» è **vuoto** |
| 2g | Condizione 3, «Se no»: **For each 1** sulle «Risposte» → **Registra l'esito dell'approvazione 3** | `id_contratto` = `contrattoId`; `esito` = `rifiutato`; `commento` = il commento della risposta («Risposte Com…», troncato); `approvato_da` = `approvatoreEmail` |
| 2h | Dopo la Condizione 3 (fuori da qualunque ramo di quella condizione): **For each** sulle «Risposte» → **Registra l'esito dell'approvazione 1** | `id_contratto` = `contrattoId`; `esito` = `approvato`; `commento` = il commento della risposta; `approvato_da` = `approvatoreEmail` |
| 2i | Condizione 2, «Se no»: **Registra l'esito dell'approvazione 2** | `id_contratto` = `contrattoId`; `esito` = `rifiutato`; `commento` = «Sconto non ammesso: supera il limite massimo consentito del 20%.»; `approvato_da` = «Sistema (rifiuto automatico)» |

## L'esecuzione fallita, nei dettagli

- **Avvio e durata:** 20 novembre alle 17:17 (letto il giorno dopo come «1 giorno fa»), 663 ms; stato «Non riuscito». È
  l'unica esecuzione della cronologia di 28 giorni.
- **Passo fallito:** «Elenca i contratti». Messaggio: «L'azione 'Elenca_i_contratti' non è riuscita»; l'esito del
  passo è «NotFound».
- **Input:** `id_contratto` = `CTR-001`. **Output:** corpo `{"errore": "Contratto non trovato."}` e codice di stato `404`.
- **Dopo:** il passo seguente, «Applica a ogni», non è stato eseguito, e con lui tutto quello che c'è dentro.
- **Nella pagina del flusso:** il riquadro «Tendenze errori di esecuzione flusso (ultimi 7 giorni)» mostra un errore.
- **Piano:** «Utente che esegue il flusso», come riporta la pagina dei dettagli; non ho altro da dire su cosa comporti.

## Confronto con il «Fatto quando» di M5 - T1

| Requisito di [M5 - T1](../../task/M5/M5-T1-approvazione-sconti.md) | Stato al 21/11 |
|---|---|
| Sconto 15%: l'approvatore riceve la richiesta con commento, approva o rifiuta e l'esito si vede sul preventivo | **Non verificato, e dal disegno non funziona:** il flusso non arriva alla richiesta (problema 1 sotto) |
| Sconto 25%: il preventivo è rifiutato dall'API e il flusso non parte | L'API rifiuta già alla creazione (`422`), quindi il flusso non parte: è merito dell'API (M3 - T9). Il ramo «oltre il 20%» del flusso non serve |
| Sconto 10%: nessuna approvazione richiesta | Se il flusso fosse chiamato registrerebbe un esito su un preventivo già «da firmare» (problema 3); non deve essere chiamato |
| L'approvatore è un parametro, non scritto nel flusso | ✅ `approvatoreEmail` |
| Il documento stima le esecuzioni al mese, dice cosa dipende da C7 e scrive il limite noto sull'attesa | ❌ il documento non c'è |
| `docs/lavoro-svolto/M5/approvazione-sconti.md` c'è e dice cosa è stato fatto, provato e cosa resta aperto | ❌ su `main` è vuoto |

## Cosa funziona

- L'approvatore è un parametro, e non un nome scritto nel flusso.
- Il commento dell'approvatore arriva all'API (obbligatorio sempre, anche quando approva).
- Dopo un rifiuto registra «rifiutato», e l'API porta il preventivo ad «annullato».
- Le due connessioni sono valide e il primo passo parla con l'API vera.

## Cosa non funziona

Letto dal disegno, **non provato sul flusso**:

1. **Le soglie sono 10 e 20, ma `sconto_pct` è una frazione** (0,10 e 0,20). Ogni sconto possibile è «≤ 10»: il flusso
   prende sempre il primo ramo e non arriva mai alla richiesta di approvazione. La soglia dovrebbe essere 0,10, oppure il
   parametro `soglia_sconto_senza_approvazione` che il listino già restituisce.
2. **`approvato_da` nei due rami automatici** è «Sistema (…)», che non è un'email: l'API risponde `422` «Indirizzo
   dell'approvatore non valido» (controllo in `ServizioContratti.approva`, prima dei controlli sullo stato).
3. **Il ramo «fino al 10%» è sbagliato anche nell'idea.** Fino al 10% il preventivo nasce già «da firmare», non «in
   approvazione», quindi registrare un esito darebbe `409` «Il preventivo non è in approvazione»; per M5 - T1 con
   sconto fino al 10% il flusso non serve.
4. **«Per ogni risposta → approvato» sta fuori dalla «Condizione 3»**: dopo un rifiuto il flusso registra «rifiutato» e
   subito dopo prova a registrare «approvato» (`409`). L'esito resta giusto, ma l'esecuzione finisce in errore.
5. **Il testo dell'approvazione** dice «Sconto richiesto: `sconto_pct` %» e mostrerebbe «0,15 %» invece di «15 %».
6. **Manca `X-Utente-Email`** del contratto 1.2.0: il connector nel repository è ancora 1.1.0. Quando Andrea Comin lo
   aggiorna, ogni chiamata a `registraEsitoApprovazione` vuole l'email di un amministratore attivo di `accesso.utente`
   (`demo.approvatore@esempio.test`).

Per i punti 1 e 2 la lettura più probabile è che il primo ramo fallisca con `422` anche per uno sconto del 15%, senza
richiesta di approvazione: lo conferma la prova su un preventivo nuovo.

## Non è collegato all'app

Nell'app non c'è nessuna chiamata a un flusso e nessun pulsante «Chiedi approvazione»; nessuna task di M4 lo assegna. Lo prevedono però il passo 3 di M5 - T1 («avvio dall'app (pulsante «Chiedi
approvazione» sul preventivo con sconto oltre il 10%)») e lo scenario di M8 - T6 («chiedi l'approvazione»): il flusso
è pensato per partire dall'app, e va collegato prima del congelamento delle funzioni (27/11). Ho provato ad aggiungere il flusso dall'app in Studio e non si può: «Non hai le
autorizzazioni per una o più connessioni nel flusso», perché le connessioni sono di Babacar e non sono condivise con
me. Il tentativo non ha cambiato niente: ho riletto la sessione dell'app e i file erano identici, senza flussi né fonti
di dati nuove. Per partire dall'app, il flusso vuole due valori: l'id del contratto e l'email dell'approvatore.

## Cosa non ho fatto

- **Non ho lanciato il flusso**, per non scrivere esiti su un contratto prima di sapere a chi arriva la richiesta
  (M5 - T1: niente richieste a persone fuori dal team durante le prove).
- Non l'ho corretto, non l'ho collegato all'app e non l'ho esportato in Git: sono lavori di Babacar, di Firas (chi
  costruisce il collegamento) e di Andrea Comin (M3 - T11).

## Esito

La sera del 21/11 ho scritto a Firas quello che ho trovato; a Babacar, proprietario del flusso, ho scritto dopo (vedi l'aggiornamento del 22/11, più sotto).
Il flusso esiste nell'ambiente `ARCADE-dev` e non nel repository; alla data del controllo non è collegato all'app e dal disegno non arriva mai alla richiesta di
approvazione.

**Aggiornamento del 22/11.** Ho poi avvisato Babacar di correggere il flusso e di leggere questo documento; il 22/11
mi ha risposto di averlo sistemato. L'ho verificato lo stesso giorno: vedi «Seconda verifica» qui sotto.

## Seconda verifica, 22/11 (dopo la correzione)

Da Power Automate, **in sola lettura**: non ho lanciato né modificato niente. La cronologia delle esecuzioni degli
ultimi 28 giorni mostra cinque esecuzioni, tutte del 22/11 tra le 13:22 e le 14:31: un «Test non riuscito» (13:22, 41
minuti), tre «Annullato» (14:13, 14:16 e 14:31, da 14 a 20 minuti: rimaste in attesa della risposta all'approvazione) e
una **«Riuscito»** (14:24, 5 minuti e mezzo). Il disegno nuovo parte ancora da «Power Apps (V2)» e ora ha come secondo
passo «Elenca i contratti»; non l'ho riletto per intero, quindi non so dire cos'altro è cambiato.

L'esecuzione delle 14:24, passo per passo:

| Passo | Esito |
|---|---|
| Power Apps (V2), «Elenca i contratti» | riusciti, 0 secondi |
| «Applica a ogni» (1 di 1), «Condizione» | `true` |
| «Avvia e attendi un'approvazione» | riuscito, 5 minuti: ha risposto una persona del team |
| «Condizione 2» | `true` |
| «Registra l'esito dell'approvazione» | **riuscito**: `id_contratto` `C2026-0003`, `esito` `approvato`, `commento` «Sconto 15% approvato», `approvato_da` un indirizzo email (lo screenshot era tagliato sotto `approvato_da`) |
| Ramo «Se no» (rifiuto): «Applica a ogni 3» e una condizione (vista aprendo l'esecuzione, non è nello screenshot) | **ignorato**, non eseguito: cliccandoci sopra dice «Ignorato» |

**Cosa dice.** Il flusso **approva un preventivo al 15% fino alla registrazione dell'esito** e `registraEsitoApprovazione`
ha accettato la chiamata (passo verde, esecuzione «Riuscita»). Lo screenshot del ramo «Se sì» di «Condizione 2» era
tagliato in basso: **non vedo** il codice di risposta né gli eventuali passi successivi. Un'altra schermata dello stesso ramo mostra il
record del contratto di P1-A02 (sconto 0,15, imponibile 10.357,25 €, cioè 12.185 € meno il 15%, `pagamenti` vuoto), con
ogni probabilità la risposta della registrazione: mancano il titolo del passo e lo `stato`. Sul database `C2026-0003` risulta «da firmare» (controllo da Cloud Shell, 22/11), come dopo
un'approvazione. L'ha creato un'altra persona del team per provare il flusso.

I sei problemi del 21/11:

| # | Problema | Dopo la correzione |
|---|---|---|
| 1 | Soglie 10 e 20 contro una frazione | **Non verificabile**: per il 15% il risultato è `true` anche con il disegno vecchio. Serve una prova con uno sconto fino al 10% (non deve chiedere approvazione) |
| 2 | `approvato_da` non è un'email | **Risolto**: ora è un indirizzo email e la chiamata riesce |
| 3 | Il ramo fino al 10% registra un esito su un preventivo già «da firmare» | **Non verificabile**: non eseguito |
| 4 | «Approvato» fuori dalla condizione | **La struttura è cambiata**: «Condizione 2» ha un ramo «Se sì» che registra l'approvazione e un ramo «Se no» separato per il rifiuto. **Il rifiuto non è provato** |
| 5 | Testo con «0,15 %» | **Non verificabile**: il testo della richiesta non l'ho visto |
| 6 | Manca `X-Utente-Email` | **Resta aperto** fino al connector 1.2.0 (Andrea Comin) |

Non provati: il rifiuto, lo sconto fino al 10% e quello oltre il 20%. Non visti: i passi dopo «Registra l'esito». Il collegamento all'app l'ho ricontrollato la sera del 22/11: l'app non ha nessuna chiamata al flusso, e il pulsante
«Approvazione sconti» della Home apre solo la schermata Contratti. La prova del 22/11 è quindi partita da Power
Automate e non dall'app. Negli screenshot da cui ho letto i passi compaiono nome ed email di una persona: non sono scritti qui.

## Cosa resta aperto

1. **Provare il rifiuto e gli sconti fino al 10% e oltre il 20%**, e rileggere il disegno nuovo per intero (soglie e
   testo della richiesta). L'approvazione del 15% è provata (sopra). Per il rifiuto si può usare `C2026-0002`, che è
   ancora «in approvazione». «Esegui» funziona solo per chi ha i permessi sulle connessioni, che sono di Babacar.
2. **Chi collega il flusso all'app**, e dove: oggi non c'è né il pulsante né la chiamata. Decide Firas.
3. **L'approvatore della demo** deve essere una persona reale con una casella che riceve e risponde alle richieste di
   approvazione: gli utenti `demo.*@esempio.test` sono utenti del database e non è detto che abbiano una casella. Da
   chiarire con Firas e Babacar.
4. **Le correzioni** dei punti 1-5 sono di Babacar: fatte il 22/11 e verificate solo in parte (vedi «Seconda
   verifica»); il punto 6 dopo l'aggiornamento del connector di Andrea Comin.
5. **Il documento di M5 - T1** (`approvazione-sconti.md`) è ancora vuoto: finché non ci sono il documento e la data, la
   casella della task non vale (nota di Firas in M5 - T1).
6. **L'esportazione in Git** del flusso (M3 - T11), a cura di Andrea Comin, **avvisato il 22/11**. L'export va fatto dopo che Babacar ha salvato e pubblicato il flusso e dopo
   il connector 1.2.0.
