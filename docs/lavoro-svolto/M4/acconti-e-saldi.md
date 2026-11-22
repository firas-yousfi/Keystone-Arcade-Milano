# Acconti e saldi (M4 - T4)

**Stato: in corso, aggiornato il 22/11/2026.** Per ora questo documento racconta solo le tre cose «da fare per prima» che Firas ha
scritto nella task ([decisione del 21/11](../../decisioni/2026-11-21-controllo-delle-task-aperte.md)). La schermata dei
pagamenti non è ancora fatta: le sue sezioni (come si registra un pagamento, cosa si considera in ritardo, come si
trattano le date mancanti) si aggiungono qui quando sarà pronta.

## Da fare per prima (nota del 21/11)

### 1. Il flusso «Approvazione sconti» di M5 - T1 nell'ambiente ARCADE-dev

Controllo in **sola lettura** fatto la sera del 21/11. **Il risultato completo, con ogni azione del flusso e i problemi
trovati, è nel documento a parte
[controllo-flusso-approvazione-sconti.md](controllo-flusso-approvazione-sconti.md)** (Firas ha chiesto di averlo
separato). Qui il riepilogo:

- **Il flusso esiste** in `ARCADE-dev`: è di Babacar (creato il 19/11, ultima modifica il 20/11 alle 17:18), acceso, con
  avvio «Power Apps (V2)» e l'approvatore come parametro.
- **Una sola esecuzione** in 28 giorni, fallita con `404` per un id inventato (`CTR-001`): non è mai stato provato su un
  contratto vero. Non l'ho lanciato né modificato.
- **6 problemi**, letti dal disegno: soglie 10 e 20 contro una frazione (sempre il primo ramo), `approvato_da` che non è
  un'email, ramo «fino al 10%» sbagliato, «approvato» fuori dalla condizione, testo con «0,15 %», e manca
  `X-Utente-Email` del contratto 1.2.0.
- **Non è collegato all'app** e io non posso collegarlo (non ho i permessi sulle connessioni di Babacar): nessuna task
  prevede il pulsante «Chiedi approvazione».
- **Esito:** la sera del 21/11 ho scritto a Firas; a Babacar non ancora.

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
- **Il flusso è descritto a parole e non con screenshot**, nel documento a parte, perché le schermate mostrano il nome
  di una persona e il lavoro è di Babacar.

## Cosa resta aperto

1. **Il flusso di M5 - T1:** la prova su un preventivo nuovo al 15% (su uno stand che non sia P1-A07), chi lo collega
   all'app, l'approvatore reale per la demo e le correzioni di Babacar sono nel
   [documento a parte](controllo-flusso-approvazione-sconti.md), «Cosa resta aperto». Da fare qui: **avvisare Babacar**.
2. **Tolgo `C2026-0001`, su P1-A07**, e i contratti di prova che resteranno dopo le prove di questa task, entro il 1/12,
   con lo stesso SQL; poi controllo che i contratti 2026 siano zero. Da scrivere qui.
3. **La schermata dei pagamenti** non è ancora iniziata. Per provarla serve un contratto firmato su uno stand che non
   sia P1-A07.
