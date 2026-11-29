# Prelazione e rinnovo (M4 - T5)

**Stato: schermata costruita e provata il 23/11/2026, dall'elenco fino al preventivo di rinnovo salvato e allo stato
«esercitata».** Le ultime prove sono state possibili dopo il caricamento dell'edizione 2027 e del listino 2027 sul
database di Azure (Alessio Bonina, 23/11 alle 15:43, scelta 2 della
[decisione del 21/11](../../decisioni/2026-11-21-controllo-delle-task-aperte.md); vedi
[edizione-2027.md](../M8/edizione-2027.md)): finché mancavano, l'app lo diceva e teneva spento il pulsante. Non è stato
possibile provare il ruolo `staff` (vedi «Non provato»).

Schermata «Rinnovi» dell'app ARCADE Back-office (ambiente ARCADE-dev, soluzione ARCADE), al posto del segnaposto di
M4 - T1. Elenca gli espositori che hanno un contratto 2026 firmato, con lo stand e lo stato della prelazione per il
**2027**, e permette di aprire il preventivo di rinnovo sullo stesso stand.

## La regola e cosa dipende da C6

La **prelazione** è il diritto degli espositori «venuti l'anno prima» di rinnovare lo stesso stand fino a una scadenza.
Il cliente ha risposto a C6 il 5/11 ([risposte del cliente](../../decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md)):

- il rinnovo riguarda l'edizione **2027**, cioè quella dopo la fiera di dicembre;
- per il 2027 vale la stessa regola del 2026, sugli espositori 2026, **con la scadenza come parametro**;
- `rinnovo = 1` nei contratti vuol dire «ha già esposto nell'edizione precedente».

Come l'app applica la regola:

| Stato | Quando |
|---|---|
| **esercitata** | esiste un contratto 2027 dello stesso espositore che non sia annullato |
| **valida** | altrimenti, se oggi è entro la scadenza della prelazione |
| **scaduta** | altrimenti |

La scadenza è la formula con nome `ScadenzaPrelazione` in `App.Formulas`. Dal 26/11 la **legge dal database**, con
`leggiListino({edizione: EdizioneRinnovo})`, dal campo `parametri_edizione.scadenza_prelazione` (colonna
`pulito.edizione.scadenza_prelazione`); per il 2027 vale **31/03/2027**, scritto da Alessio il 24/11 (PR #215). Fino al
23/11 era una data scritta dentro la formula (vedi «Aggiornamento del 25 e 26/11»). Il cliente ha risposto «per il 2027 varrà
la stessa regola, sugli espositori 2026» e che va bene tenere la scadenza come parametro
(`SAL 1/risposte-del-cliente-sal1.md`, domanda 13). La data per il 2027, **31/03/2027, il cliente l'ha confermata il
26/11**: fino ad allora lo stand lo riconferma solo chi lo aveva, e lo impone anche l'API. App e flusso di M5 - T3
leggono il valore dallo stesso posto, `leggiListino`: è uno solo, nel database.

<!-- solo team -->
**Cosa abbiamo notato confrontando con il 2026 (23/11).** Nel 2026 la prelazione finiva il **31/03/2026**
(`ARCADE_Commerciale.xlsx`, foglio `Listino_2026`, riga `COND-PRELAZ`: «fino al 31 marzo 2026 sullo stesso stand») e la
fiera apriva il **18/12/2026** (Brief del cliente, risposta C3): **262 giorni prima**, circa otto mesi e mezzo. Per il 2027
la stessa data di calendario è il 31/03/2027, che cade 261 giorni prima del 17/12/2027 (le date del 2027 sono provvisorie:
le ha caricate Alessio); mantenendo invece la stessa distanza dalla fiera sarebbe il 30/03/2027. Le due letture di «stessa
regola» differiscono di un giorno, quindi il valore pratico non cambia. Il confronto dice solo che il 31/03/2027 è coerente
con il 2026: non dice se il cliente vuole una prelazione 2027 che finisce davvero a fine marzo.
<!-- fine solo team -->

## Cosa ho fatto

- **Costruito `RinnoviScreen`** (39 controlli, senza contenitori). L'elenco legge `elencoContratti` con
  `edizione=2026` e tiene i contratti «firmato», «acconto pagato» e «saldato». Per ogni riga mostra espositore,
  contratto, stand (m² e posizione da `colStand`), badge dello stato e pulsante «Rinnova».
- **Filtro** per stato (Tutti, valida, scaduta, esercitata) e **riepilogo** con i tre conteggi. A destra, la regola con la
  data di scadenza letta dalla formula e la spiegazione del pulsante.
- **«Rinnova»** compare solo sulle righe con prelazione valida, per amministratore e commerciale. Sulle altre righe c'è la
  scritta «dalla planimetria» (scaduta) o «già rinnovato» (esercitata).
- **Avviso sul 2027.** Se l'edizione 2027 non è nel database, un riquadro giallo lo dice e «Rinnova» resta spento. Lo
  rileva `elencoStand` sul 2027, che risponde `404` quando l'edizione manca. `elencoContratti` con `edizione=2027` non
  serve a questo: non controlla l'edizione e restituisce un elenco vuoto.
- **Preventivo di rinnovo.** «Rinnova» imposta lo stand del 2027 e l'espositore e apre `PreventiviScreen`, che resta la
  schermata di M4 - T2: il titolo diventa «Edizione 2027 · rinnovo», l'espositore è già scelto e `creaPreventivo` parte
  con l'edizione 2027. Provato il 23/11 (prove 7 e 8).
- **Nessuna nuova operazione dell'API.** Non ho toccato API, schema, connector né le schermate Home, Listino, Contratti,
  Pagamenti e Anomalie (i loro file risultano uguali a prima, confronto con una copia presa all'inizio). Le due schermate
  che ho modificato sono elencate qui sotto.

### Cosa ho cambiato nelle schermate già esistenti

- `App.Formulas`: tre formule nuove, `EdizioneRinnovo` (= `Edizione + 1`), `ScadenzaPrelazione` ed
  `EdizionePreventivo` (l'edizione del 2026, oppure quella del rinnovo se `varRinnovo` non è vuota). La versione del
  23/11 di `ScadenzaPrelazione` era `DateValue("2027-03-31")`; dal 26/11 legge il database (sezione «Aggiornamento del
  25 e 26/11»).
- **Una sola variabile globale nuova, `varRinnovo`**: l'id dell'espositore che rinnova, vuota per un preventivo normale.
  La scrive «Rinnova»; la svuota `PlanimetriaScreen.OnVisible`, che è l'unico altro ingresso a `PreventiviScreen`; la
  legge `PreventiviScreen`.
- `PreventiviScreen`: titolo, `creaPreventivo` e le due riletture dello stand dopo «Salva» usano
  `EdizionePreventivo`; il menu dell'espositore ha il valore predefinito preso da `varRinnovo`. **In rinnovo le
  riletture non toccano `colStand`**, che è del 2026 e la leggono Home e Planimetria: rileggono solo lo stand del 2027.

## Come l'ho provato (23/11/2026)

Da Studio in anteprima. Le prove 3 e 4 cambiano la data scritta dentro la formula: valgono per la versione del 23/11; dal
26/11 la scadenza viene dal database e la prova è nella sezione «Aggiornamento del 25 e 26/11». Nel database non c'erano contratti 2026 firmati: ho creato e firmato due contratti di prova,
`C2026-0004` (ESP002, stand P1-A03) e `C2026-0005` (ESP003, stand P1-A04), con sconto 0%.

| # | Prova | Esito |
|---|---|---|
| 1 | Apertura senza contratti 2026 firmati | «0 espositori», conteggi a 0 e il messaggio «Nessun contratto 2026 firmato…» |
| 2 | Apertura con i due contratti | due righe con stand, m² e posizione, badge «valida»; conteggi 2 / 0 / 0; riquadro giallo sul 2027; pulsanti «Rinnova» grigi |
| 3 | Scadenza portata a 31/03/2026 (solo per la prova) | le due righe diventano «scaduta», al posto del pulsante «dalla planimetria»; conteggi 0 / 2 / 0; la regola a destra scrive 31/03/2026 |
| 4 | Scadenza rimessa a 31/03/2027 | riletta da Studio: la formula è tornata e il file è uguale a quello verificato prima della prova |
| 5 | Filtro «scaduta» con le due righe «valida» | «0 espositori» e il messaggio «Nessun espositore con questo stato.»; il riepilogo resta 2 / 0 / 0 |
| 6 | Apertura dopo il caricamento del 2027 (Alessio, 15:43) | il riquadro giallo non c'è più; quattro righe «valida», conteggi 4 / 0 / 0, pulsanti «Rinnova» accesi (screenshot sotto) |
| 7 | «Rinnova» sulla riga ESP002, stand P1-A03 | si apre il preventivo: titolo «Edizione 2027 · rinnovo», stand P1-A03 «libero», espositore ESP002 già scelto, anteprima di 10.488,00 € di imponibile (48 m² × 190,00 € più penisola al 15%, listino 2027 uguale al 2026) |
| 8 | «Salva» con sconto 0% | il preventivo 2027 è stato salvato: tornando su «Rinnovi» la riga di ESP002 risulta «esercitata». Non ho lo screenshot della schermata subito dopo «Salva» |
| 9 | «Rinnovi» dopo il salvataggio | conteggi 3 / 0 / 1; la riga di ESP002 ha il badge blu «esercitata» e la scritta «già rinnovato» al posto del pulsante; le altre tre restano «valida». Il contratto 2027 è `C2027-0001`, ma l'etichetta lo tagliava («rinnovo C…») |
| 10 | Dopo aver accorciato il testo della riga e riavviato l'app | la riga di ESP002 si legge per intero, `ESP002 · C2026-0004 → C2027-0001`; le righe «Demo» ora mostrano m² e posizione (screenshot sotto) |
| 11 | Dopo un rinnovo, Home → Planimetria → «Crea preventivo» su uno stand libero (senza salvare) | il titolo è «Edizione 2026», senza «rinnovo»: `varRinnovo` si azzera. Confermato da Andrea, senza screenshot |
| 12 | «Rinnova» su un secondo espositore, `ESP9001` sullo stand `P1-Z91` (dati dimostrativi di Alessio), senza salvare | si apre il preventivo con titolo «Edizione 2027 · rinnovo», stand P1-Z91 «libero» (12 m², linea), espositore `ESP9001` già scelto e anteprima di 2.280,00 € (12 m² × 190,00 €, linea senza maggiorazione). Con la prova 7 sono due espositori e due stand diversi, come chiede la prova a mano della task |

![Elenco con due espositori e senza edizione 2027](immagini/rinnovi-elenco-senza-2027.png)
![Prelazione scaduta (data di prova 31/03/2026)](immagini/rinnovi-scaduta.png)
![Elenco dopo il caricamento del 2027: quattro righe valide](immagini/rinnovi-elenco-con-2027.png)
![Preventivo di rinnovo sullo stand P1-A03](immagini/rinnovi-preventivo-rinnovo.png)
![Elenco con una riga esercitata](immagini/rinnovi-esercitata.png)
![Preventivo di rinnovo sul secondo espositore, stand P1-Z91](immagini/rinnovi-preventivo-rinnovo-p1-z91.png)

Nelle immagini i nomi degli espositori sono coperti (AGENTS.md).

**Le righe «Demo».** Dal caricamento dei dati dimostrativi di Alessio (`caricamento/demo`, M8) l'elenco ha due righe in più:
`ESP9001` e `ESP9002`, con i contratti `C2026-9001` e `C2026-9002` sugli stand `P1-Z91` e `P1-Z92`. Sono contratti 2026
firmati veri e propri, quindi per l'app sono rinnovabili. All'inizio non mostravano m² e posizione, perché lo stand non era
in `colStand`, la raccolta che l'app riempie all'avvio, e l'app era partita prima che i dati dimostrativi esistessero.
Dopo il riavvio li mostrano (12 m² · linea e 16 m² · angolo). Conseguenza da ricordare: **m² e posizione dell'elenco sono
quelli letti all'avvio dell'app**, non a ogni apertura di «Rinnovi»; stato e pulsante invece si rileggono a ogni apertura.

**Una correzione trovata con le prove.** La prima versione cercava l'edizione mancante guardando `elencoContratti`, che non
risponde mai `404`: l'avviso non sarebbe scattato. Ora guarda `elencoStand`. Il primo screenshot mostrava anche
l'etichetta «Prelazione» a capo: l'ho allargata.

**Controlli tecnici:** compilazione pulita due volte, ordine dei controlli riletto da Studio dopo ogni applicazione
(identico a quello scritto in tutte le schermate), accessibilità invariata (le 2 segnalazioni su `penContrFirma` sono di
M4 - T3), App Checker con 6 avvertenze `CollectingReadOnlyTable` invece di 5: la nuova è `RinnoviScreen.OnVisible`, perché
le raccolte `colRinnovi` e `colRinnovi27` si riempiono a ogni apertura e non si modificano mai. Il rimedio indicato sarebbe una
formula con nome, ma leggerebbe i contratti una volta sola e non si aggiornerebbe quando se ne firma uno.

**Non provato:**

- il ruolo `staff`: il pulsante «Rinnova» è visibile solo per amministratore e commerciale, ma non l'ho provato con lo
  staff. Gli utenti demo con i loro ruoli arrivano con il connector 1.2.0 (Andrea Comin), che l'app non usa ancora;
- «Rinnova» sugli altri espositori (per esempio `ESP9002`): provato su due espositori (prove 7 e 12), non su tutti;
- il caso in cui `elencoStand` del 2027 fallisca mentre si preme «Rinnova» (il messaggio c'è nella formula, ma non l'ho
  provocato);
- la rilettura dello stato di uno stand 2027 dopo il `409`, per lo stesso motivo.

**Una segnalazione non riprodotta.** In una prima prova la voce «valida» del filtro risultava non selezionabile. Riprovando
il filtro funziona. Non ne ho trovato la causa: in Studio il menu ha le stesse proprietà di quello di «Contratti». Se
ricapita, serve uno screenshot con il menu aperto.

## Aggiornamento del 25 e 26/11: la scadenza viene dal database

**Perché.** Il 23/11 la scadenza era una data scritta nella formula, perché `pulito.edizione.scadenza_prelazione` era vuota
anche per il 2027. La decisione del 21/11 (scelta 2) fu corretta il 23/11: la colonna c'è dalla V003 e l'API la restituisce
in `parametri_edizione`. Alessio ha scritto `2027-03-31` su Azure il 24/11 (PR #215), quindi la formula la può leggere.

**Cosa ho cambiato in Studio.**<!-- solo team --> L'ho applicato il 24/11 sera, ma **non era arrivato al salvataggio**: il 26/11, rileggendo
Studio, la formula aveva ancora la data scritta dentro e Rinnovi non aveva le modifiche (le correzioni di Anomalie
invece c'erano). Non so dire perché sia andato perso. L'ho rifatto il 26/11, controllato (compilazione pulita due
volte, riletto identico, controlli nello stesso ordine) e **salvato e pubblicato il 26/11**. La versione di questo
documento del 25/11 diceva «pubblicato il 25/11»: non era vero.<!-- fine solo team -->

- `ScadenzaPrelazione` in `App.Formulas` è ora
  `IfError(DateValue(ARCADEMilanoAPI.leggiListino({edizione: EdizioneRinnovo}).parametri_edizione.scadenza_prelazione), Blank())`.
  Se la lettura non riesce o il campo manca, il valore è vuoto: l'app non inventa una data.
- `RinnoviScreen`, con la scadenza vuota: la colonna «Prelazione» scrive «da definire» al posto di «valida» o «scaduta»;
  l'avviso giallo, che prima scattava solo per l'edizione 2027 mancante, compare anche in questo caso; la frase della
  regola dice la data solo se c'è (senza «fino al…» quando è vuota).

**Come l'ho provato:**

| # | Prova | Esito |
|---|---|---|
| 1 | 24/11 sera, scadenza ancora vuota nel database (`leggiListino` per il 2027 senza `scadenza_prelazione`), Rinnovi in F5 | si comporta come descritto sopra per la scadenza vuota. Confermato da Andrea, senza screenshot |
| 2 | 25/11, da Cloud Shell: `SELECT anno, scadenza_prelazione FROM pulito.edizione WHERE anno = 2027;` | `2027 \| 2027-03-31`, una riga |
| 3 | `leggiListino` per il 2027 dalla scheda Test del connector | `parametri_edizione` contiene `"scadenza_prelazione": "2027-03-31"`, insieme a `primo_giorno` 2027-12-17, `scadenza_saldo` 2027-11-17 e `data_limite_vendite` 2027-12-02 |
| 4 | 25/11, Rinnovi in F5 | due righe «valida» (`ESP9001` e `ESP9002`, i contratti 2026 dimostrativi), conteggi 2 / 0 / 0, «Rinnova» visibile, la regola scrive «fino al 31/03/2027 (data provvisoria, da confermare)», nessun avviso giallo (screenshot sotto).<!-- solo team --> **Non provava che l'app leggesse il database**: la formula aveva ancora la data scritta dentro, perché la modifica non era stata salvata (l'ho scoperto il 26/11)<!-- fine solo team --> |
| 5 | 26/11, dopo aver rifatto la modifica e averla salvata, Rinnovi in F5 | senza la data nella formula, lo stesso risultato: «valida», «Rinnova» visibile, «fino al 31/03/2027», nessun avviso giallo. Confermato da Andrea, senza un nuovo screenshot |

![Rinnovi con la scadenza 31/03/2027: screenshot del 25/11, quando la data era ancora nella formula; la schermata è la stessa dopo la modifica del 26/11](immagini/rinnovi-scadenza-dal-database.png)

Nell'immagine ci sono solo le due righe dimostrative di Alessio (`Demo Uno S.r.l.`, `Demo Due S.r.l.`): nomi inventati, niente
da coprire. L'elenco ha due righe e non quattro come nelle prove del 23/11, perché i contratti di allora non ci sono più.

**Non provato:** il caso in cui la lettura fallisce mentre la scadenza è nel database (la formula restituisce un valore
vuoto, ma non ho tolto la rete per vederlo); e quando la formula si rilegge se la data cambia nel database con l'app già
aperta.

## Cosa ho deciso

- **Una sola variabile globale, `varRinnovo`** (scelta di Andrea): era la strada che aggiunge meno cose da spiegare e resta nel
  vocabolario del corso. Le alternative erano il parametro di `Navigate`, che non è nel corso e che `App.Formulas` non
  può leggere, e rendere `Edizione` una variabile di tutta l'app, che avrebbe toccato sei schermate a pochi giorni dal
  congelamento. Scartato anche un mini-preventivo dentro «Rinnovi», che duplicava più di mille righe.
- **Scadenza 31/03/2027** (confermata dal cliente il 26/11), nel database (`pulito.edizione`) e letta in un solo punto dell'app (la formula con
  nome) senza essere sparsa nelle schermate: la data è un parametro e non va scritta nel codice (regola di M1 - T1,
  `processo-di-vendita.md` §6). Il 23/11 era scritta nella formula perché nel database mancava; dal 26/11 non più.
<!-- solo team -->
- **La conferma della scadenza spetta a Firas, non a Babacar** (scelta di Andrea, 23/11). Nessun documento assegna questa
  conferma: l'ha stabilito Andrea. M5 - T3 usa il valore, non lo decide.
<!-- fine solo team -->
- **«Rinnova» solo con prelazione valida** (scelta di Andrea): dopo la scadenza non c'è più la precedenza sullo stesso stand
  e lo stand si vende dalla planimetria.
- **«Esercitata» = un contratto 2027 non annullato dello stesso espositore.** La decisione del 21/11 dice «esiste un
  contratto 2027»; ho escluso gli annullati perché un contratto annullato non occupa niente. Un preventivo 2027 ancora da
  firmare conta già come esercitata<!-- solo team -->: è una lettura mia, da confermare<!-- fine solo team -->.
- **L'anteprima del preventivo 2027 usa i prezzi di `colListino`, cioè quelli del 2026.** Il listino 2027 provvisorio è una
  copia del 2026, quindi coincide; quando i prezzi cambieranno l'app avvisa già da sola se l'imponibile calcolato
  dall'API è diverso dalla stima.
- **`Default` e non `DefaultSelectedItems`** per l'espositore già scelto: `ModernDropdown` ha solo `Default` (verificato con
  `describe_control`).
- **I nomi delle colonne di `AddColumns` sono identificatori**, non stringhe: con le virgolette questa versione dà errore.

<!-- solo team -->
## Aggiornamento del 29/11 (M8 - T6): la data non è più «provvisoria»

Il cliente ha confermato il 26/11 la scadenza della prelazione al 31/3/2027. Nella scheda Rinnovi la frase che la scrive
non dice più «(data provvisoria, da confermare)»: ora dice «…fino al 31/03/2027. Dopo quella data lo stand si vende dalla
planimetria.». La data continua a venire dal database (`parametri_edizione.scadenza_prelazione`); se non è definita la
frase dice «scadenza non ancora definita».

**Il `409` della prelazione.** Quando un altro espositore prova a prendere uno stand in prelazione, l'API risponde `409`
«Stand in prelazione fino al *data*: può riconfermarlo solo l'espositore dell'edizione precedente.» e l'app mostra
quel testo nel riquadro d'errore dei preventivi (titolo «Conflitto con lo stato attuale»). Non serve altro nell'app.
Dalla planimetria il 2027 non si sceglie, quindi il rifiuto si prova dalla scheda Test del connector (`creaPreventivo`
2027, altro espositore, stesso stand): è in M8 - T6.

Provato in anteprima da Andrea Asselle il 29/11 (la frase di Rinnovi); salvato e pubblicato lo stesso giorno.

## Cosa resta aperto

1. **Scadenza della prelazione 2027: da confermare, e la conferma spetta a Firas.** Il cliente non ha dato la data; il
   confronto con il 2026 è in «La regola». Nessun documento dice chi la conferma: è una scelta di Andrea (23/11) che
   spetti a Firas e non a Babacar. M5 - T3 (Babacar) legge lo stesso valore dalla stessa chiamata, `leggiListino`, e non lo
   decide. Se Firas la cambia, si cambia la riga dell'edizione 2027 nel database **e** la costante `SCADENZA_PRELAZIONE` in
   `caricamento/edizione-2027/carica.mjs`: lo script la riscrive a ogni rilancio ([edizione-2027.md](../M8/edizione-2027.md)).
   L'app e il flusso non cambiano.
   **Chiuso il 26/11, era «da chiarire con Firas»:** la decisione del 21/11 (scelta 2) e la task dicevano che l'edizione non
   ha una colonna per la scadenza, ma `pulito.edizione.scadenza_prelazione` esiste dalla V003 e `GET /api/listino` la
   restituisce in `parametri_edizione`. La scelta 2 è stata corretta il 23/11
   (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`, riga 1), Alessio ha scritto la data e la formula
   `ScadenzaPrelazione` la legge (sezione «Aggiornamento del 25 e 26/11»). La costante nella formula non c'è più.
2. **La tabella `commerciale.prelazione`** (V005) è vuota e l'app non la usa: il suo commento dice che «valida»,
   «scaduta» ed «esercitata» si calcolano da `id_contratto_nuovo` e dalla scadenza, mentre la decisione del 21/11 le fa
   ricavare dai contratti dell'edizione, senza nuove operazioni. Il flusso di M5 - T3 (Babacar) deve sapere che lo stato
   «esercitata» di «Rinnovi» nasce da un contratto 2027 non annullato, non da quella tabella.
3. **Dati di prova nel database.** Il 23/11 Andrea Asselle ha tolto da Cloud Shell (`psql`) i contratti della prova:
   `C2026-0004` (ESP002, P1-A03), `C2026-0005` (ESP003, P1-A04) e il contratto 2027 `C2027-0001`. Prima due controlli
   (4 pagamenti, 5 righe, nessuna riga in `prelazione`), poi una transazione con `DELETE 4`, `DELETE 5` e `DELETE 3` e il
   `COMMIT`; la `SELECT` dopo mostra quattro contratti 2026 e nessuno nel 2027, così P1-A03 non è più occupato nel 2027 e
   le prove di Babacar per M5 - T3 non partono con ESP002 già «esercitata». **Restano** `C2026-0002` e `C2026-0003` (prove
   di M4 - T4, da togliere entro il 1/12 dopo le prove di M5) e `C2026-9001` e `C2026-9002` (dimostrativi di Alessio, si
   tolgono con `npm run demo -- --togli`). I contratti 2026 saranno zero solo quando saranno tolti tutti e quattro; M8 - T6
   ha bisogno di P1-A07 libero e lo è.
4. **Connector 1.2.0:** quando Andrea Comin lo aggiorna, ogni chiamata deve passare `X-Utente-Email` con l'utente demo.
   «Rinnovi» ne fa tre a ogni apertura (`elencoStand` 2027, `elencoContratti` 2027 e 2026) e una a ogni «Rinnova»
   (`elencoStand` 2027): vanno corrette insieme alle altre schermate. Dal 26/11 c'è anche `leggiListino` dentro la formula
   `ScadenzaPrelazione` in `App.Formulas`: va corretta insieme alle altre quando il connector passa alla 1.2.0.
5. **Sorgenti in Git:** la cartella `power-platform/ARCADE` è l'esportazione di Andrea Comin del 23/11. Di `RinnoviScreen`
   ha solo lo scheletro di M4 - T1, e non ha `varRinnovo` né le modifiche a `App.Formulas`, `PreventiviScreen` e
   `PlanimetriaScreen`: va riesportata con la procedura di M3 - T11 (non è in questa pull request). In quella esportazione
   `AnomalieScreen` ha ancora il titolo di prova «Anomalie - TEST M3-T11», che in Studio è «Anomalie».
<!-- fine solo team -->
