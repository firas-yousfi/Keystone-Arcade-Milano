# Acconti e saldi (M4 - T4)

**Stato: in corso, 21/11/2026.** Per ora questo documento racconta solo le tre cose «da fare per prima» che Firas ha
scritto nella task ([decisione del 21/11](../../decisioni/2026-11-21-controllo-delle-task-aperte.md)). La schermata dei
pagamenti non è ancora fatta: le sue sezioni (come si registra un pagamento, cosa si considera in ritardo, come si
trattano le date mancanti) si aggiungono qui quando sarà pronta.

## Da fare per prima (nota del 21/11)

### 1. Il flusso «Approvazione sconti» di M5 - T1 nell'ambiente ARCADE-dev

Il controllo è in **sola lettura**: ho guardato i dettagli del flusso, la cronologia delle esecuzioni e, aprendo
l'editor solo per leggere, il disegno. Non l'ho lanciato e non l'ho modificato.

**Cosa c'è**

| | |
|---|---|
| Flusso | «Approvazione sconti», nella soluzione ARCADE di `ARCADE-dev` |
| Proprietario | Babacar Sy: proprietario principale e unico comproprietario |
| Date | creato il 19/11/2026 alle 13:24, ultima modifica il 20/11/2026 alle 17:18 |
| Stato e tipo | acceso; istantaneo, con avvio «Power Apps (V2)» |
| Input | `contrattoId` (testo) e `approvatoreEmail` (email): l'approvatore è un **parametro**, come chiede M5 - T1 |
| Connessioni | «ARCADE Milano» e «Standard approvals», tutte e due valide |
| Esecuzioni in 28 giorni | **una sola**, il 20/11 alle 17:17 (663 ms): fallita |
| Altri flussi | nessuno per M5 - T2, T3 e T4 nell'elenco della soluzione |

L'esecuzione fallita è una prova con un id inventato, `CTR-001`: il primo passo («Elenca i contratti», cioè
`elencoContratti`) ha avuto dall'API `404` «Contratto non trovato.», che è la risposta giusta. Quindi **nessuna
esecuzione è mai arrivata oltre il primo passo**, e l'ultima modifica è di un minuto dopo: il flusso non è mai stato
provato su un contratto vero.

**Com'è fatto**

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

**Cosa funziona:** l'approvatore è un parametro e non un nome scritto nel flusso; il commento dell'approvatore arriva
all'API (obbligatorio sempre, anche se approva); dopo un rifiuto registra «rifiutato», e l'API porta il preventivo ad
«annullato».

**Cosa non funziona** (letto dal disegno, non provato sul flusso):

1. **Le soglie sono 10 e 20, ma `sconto_pct` è una frazione** (0,10 e 0,20). Ogni sconto possibile è «≤ 10»: il flusso
   prende sempre il primo ramo e non arriva mai alla richiesta di approvazione.
2. **`approvato_da` nei due rami automatici** è «Sistema (…)», che non è un'email: l'API risponde `422` «Indirizzo
   dell'approvatore non valido» (controllo in `ServizioContratti.approva`).
3. **Il ramo «fino al 10%» è sbagliato anche nell'idea.** Fino al 10% il preventivo nasce già «da firmare», non «in
   approvazione», quindi registrare un esito darebbe `409`; per M5 - T1 con sconto fino al 10% il flusso non serve.
4. **«Per ogni risposta → approvato» sta fuori dalla «Condizione 3»**: dopo un rifiuto il flusso registra «rifiutato» e
   subito dopo prova a registrare «approvato» (`409`). L'esito resta giusto, ma l'esecuzione finisce in errore.
5. **Il testo dell'approvazione** dice «Sconto richiesto: `sconto_pct` %» e mostrerebbe «0,15 %» invece di «15 %».
6. **Manca `X-Utente-Email`** del contratto 1.2.0: il connector nel repository è ancora 1.1.0. Quando Andrea Comin lo
   aggiorna, ogni chiamata a `registraEsitoApprovazione` vuole l'email di un amministratore attivo di `accesso.utente`
   (`demo.approvatore@esempio.test`).

Per l'1 e il 2 la lettura più probabile è che il primo ramo fallisca con `422` anche per uno sconto del 15%: lo
conferma la prova su un preventivo nuovo (vedi «Cosa resta aperto»).

**Non è collegato all'app.** Nell'app non c'è nessuna chiamata a un flusso e nessun pulsante «Chiedi approvazione»;
nessuna task di M4 lo prevede (lo cita solo il passo 3 di M5 - T1). Ho provato ad aggiungere il flusso dall'app in
Studio e non si può: «Non hai le autorizzazioni per una o più connessioni nel flusso», perché le connessioni sono di
Babacar e non sono condivise. Il tentativo non ha cambiato niente: ho riletto la sessione dell'app e i file erano
identici, senza flussi né fonti di dati nuove.

**Esito.** La sera del 21/11 ho scritto a Firas quello che ho trovato; da riferire anche a Babacar, che è il
proprietario del flusso. Il flusso è nell'ambiente e non nel repository: l'esportazione in Git (M3 - T11) spetta ad
Andrea Comin.

### 2. V018 sul database di Azure

Da Cloud Shell con `psql`, come `arcade_admin`, la sera del 21/11. [V018](../../../db/migrazioni/V018__kpi_solo_contratti_firmati.sql)
ridefinisce `kpi.saturazione` e `kpi.ricavo_per_mq` con `CREATE OR REPLACE VIEW`: «venduto» vuol dire contratto
**firmato**, non più «non annullato». Non tocca i dati e non cambia colonne, nomi o ordine.

| Controllo | Prima | Dopo |
|---|---|---|
| Saturazione 2024 | 0,6611 (88 stand su 115) | uguale |
| Saturazione 2025 | 0,7084 (110 su 130) | uguale |
| Saturazione 2026 | 0 su 130 | uguale |
| Ricavo per m² 2024 | 159,15 € (88 contratti, 706.310,35 €) | uguale |
| Ricavo per m² 2025 | 170,79 € (110 contratti, 821.730,60 €) | uguale |

**Il primo tentativo è andato a metà.** Ho scritto `BEGIN` senza il punto e virgola: `psql` l'ha attaccato al primo
`CREATE`, il comando unito ha dato `syntax error at or near "CREATE"` e **nessuna transazione è partita**. Le altre
tre istruzioni sono andate in automatico: `COMMENT` su `kpi.saturazione`, la nuova `kpi.ricavo_per_mq` e il suo
`COMMENT`. Risultato: `kpi.saturazione` ancora con la definizione vecchia, e una `ROLLBACK;` non ha cambiato niente
(«there is no transaction in progress»). Ho rilanciato l'intero file in una transazione, perché `CREATE OR REPLACE` e
`COMMENT` si possono ripetere.

**Come l'ho verificata:**

- `pg_get_viewdef` contiene `firmato` in tutte e due le viste (prima del rilancio: `saturazione` no, `ricavo_per_mq`
  sì, come previsto);
- gli **md5 dei commenti** coincidono con quelli calcolati dal file nel repository (`40564d4734b68c1197efb50e9249b6f2`
  per `kpi.saturazione` e `a3df38f149f93cd07611d7fcfb2009da` per `kpi.ricavo_per_mq`), quindi i commenti sono arrivati
  interi anche se il terminale ha mostrato un incolla confuso;
- le due `SELECT` dei KPI danno gli stessi valori di prima;
- con **`ruolo_analisi`** (quello di Power BI) le stesse `SELECT` funzionano con gli stessi valori, e
  `SELECT count(*) FROM commerciale.contratto` risponde `permission denied for schema commerciale`: legge solo le viste
  dello schema `kpi`.

**Regola per la prossima migrazione da Cloud Shell:** `BEGIN;` con il punto e virgola, aspettare il prompt `arcade=*>`
prima di incollare, e controllare l'esito con una query.

### 3. I contratti di prova 2026

- **La sera del 21/11 ho cancellato i quattro contratti di prova** (`C2026-0001` firmato su P1-A07, `C2026-0002`,
  `C2026-0003` e `C2026-0004` su P1-A08), seguendo la decisione delle 17:14, prima che Firas la correggesse con quella
  delle 18:12. Il procedimento è in [contratto.md](contratto.md): due `SELECT` di controllo (solo quei quattro
  contratti, 2 pagamenti e 13 righe), poi in una transazione `DELETE 2`, `DELETE 13` e `DELETE 4`, e `COMMIT`. I
  contratti 2026 erano zero e l'app mostrava 130 stand liberi. Alle 18:43 Firas ha preso atto della cancellazione e ha
  aggiornato le task.
- **Regole in vigore:** nessun contratto di prova da tenere; `P1-A07` deve restare libero per il caso di controllo di
  M8 - T6; chi prova crea un preventivo su **uno stand che non sia P1-A07**, lo firma se serve e lo cancella a fine
  prova; entro il **1/12** si controlla che i contratti 2026 siano zero.
- **Cosa ho ricreato dopo:** per provare il flusso e preparare i pagamenti ho creato dall'app un preventivo al 10% su
  P1-A07, che ha preso `C2026-0001`, e uno al 15% su P1-A09, `C2026-0002`, «in approvazione». Li ho creati **prima di
  leggere** la regola delle 18:43: quello su P1-A07 va quindi tolto (vedi «Cosa resta aperto»).

## Cosa ho deciso

- **Non correggo il flusso e non lo collego all'app.** È di Babacar (M5 - T1) e nessuna task assegna il pulsante
  «Chiedi approvazione»; io segnalo, e la decisione su chi lo costruisce è di Firas.
- **Non l'ho lanciato** per non registrare esiti su un contratto, finché non è chiaro cosa fa il primo ramo.
- **V018 rilanciata per intero** dopo l'incidente, invece di completare a mano la sola vista mancante: è più semplice
  da controllare, e gli md5 provano che il risultato è quello del file.
- **Il flusso nel documento è descritto a parole e non con screenshot**, perché le schermate mostrano il nome di una
  persona e il lavoro è di Babacar.

## Cosa resta aperto

1. **Provare il flusso su un preventivo nuovo al 15%** (nota di Firas in M4 - T4), su uno stand che non sia P1-A07. Con
   quello che ho letto mi aspetto un errore `422` al primo ramo, senza richiesta di approvazione. Da fare solo se
   «Esegui» funziona per un utente che non è comproprietario: le connessioni sono di Babacar.
2. **Chi collega il flusso all'app**, e dove: oggi non c'è né il pulsante né la chiamata. Decide Firas.
3. **L'approvatore della demo** deve essere una persona reale con una casella che riceve e risponde alle richieste di
   approvazione: gli utenti `demo.*@esempio.test` sono utenti del database e non è detto che abbiano una casella. Da
   chiarire con Firas e Babacar.
4. **Correzioni al flusso** (punti 1-6 sopra): le fa Babacar; l'email del contratto 1.2.0 dopo l'aggiornamento del
   connector di Andrea Comin.
5. **Tolgo `C2026-0001`, su P1-A07**, e i contratti di prova che resteranno dopo le prove di questa task, entro il
   1/12, con lo stesso SQL; poi controllo che i contratti 2026 siano zero. Da scrivere qui.
6. **La schermata dei pagamenti** non è ancora iniziata. Per provarla serve un contratto firmato su uno stand che non
   sia P1-A07.
