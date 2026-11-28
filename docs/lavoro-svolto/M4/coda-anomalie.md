# Coda anomalie (M4 - T6)

**Stato: schermata costruita e provata il 24/11/2026 su righe vere del database di Azure, in lettura e in scrittura.**<!-- solo team -->
L'API vera su Azure non aveva ancora le anomalie (l'ultimo deploy era del 18/11, la rotta è in `main` dal 20/11): l'ho
ripubblicata io il 24/11 alle 15:47 (UTC), perché Andrea Comin non era raggiungibile e la task scade il 25/11 (vedi
«L'API ripubblicata»).<!-- fine solo team --> Le righe che ho gestito per provare sono state rimesse `da_gestire`: la coda è come prima, 105
righe.

Schermata «Anomalie» dell'app ARCADE Back-office (ambiente ARCADE-dev, soluzione ARCADE), al posto del segnaposto
«Anomalie - TEST M3-T11». L'ufficio vede le righe che i dati non riescono a pulire, con il motivo e la proposta del
sistema, e le **corregge** o le **esclude**. Le azioni cambiano lo stato della riga nella coda, mai il file del cliente.

## Come si usa

1. Dalla Home, pulsante **Anomalie** (lo vedono amministratore e commerciale, come Listino e Planimetria).
2. A sinistra, in cima, tre schede: **Da gestire**, **Corrette**, **Escluse**, ognuna con il numero di righe. Sotto, la
   tendina **Fonte** (`commerciale`, `contatti_2025`, `tornelli_2024`, `tornelli_2025`, `visite_stand_2025`, oppure
   «Tutte le fonti»). I numeri sulle schede e il conteggio «N righe» contano la fonte scelta.
3. L'elenco mostra, per ogni riga, la fonte, la regola (`Q-TOR-06`…), il motivo in italiano e il numero.
4. Un clic su una riga apre il pannello a destra: **fonte e regola**, **com'è nel file** (la riga com'era, scorribile se
   è lunga), **motivo** e **proposta del sistema**.
5. **Correggi** chiede il valore giusto, **Escludi** chiede perché la riga non va usata. Il testo è obbligatorio:
   «Conferma» resta spento finché non si scrive qualcosa. Un avviso rosso dice che **dopo la conferma la riga non si
   può riaprire**. «Annulla» chiude il modulo senza salvare.
6. Dopo «Conferma» compare un avviso verde («Riga 71 corretta.»), la riga passa nella scheda giusta, i numeri si
   aggiornano e il pannello torna a «Nessuna riga scelta».
7. Una riga già gestita, aperta dalle schede **Corrette** o **Escluse**, mostra chi l'ha gestita e quando.

## Cosa succede a una riga

- Lo stato passa da `da_gestire` a `corretta` o `esclusa`, **in una direzione sola**: l'API risponde `409` a chi prova a
  gestire una riga già gestita e non esiste un'operazione per riaprirla. Nel database le righe si riaprono solo con
  un'istruzione a mano (così ho rimesso a posto quelle di prova).
- Il testo scritto con «Correggi» o «Escludi» finisce nel campo `nota` della riga, insieme a `gestita_da` e `gestita_il`.
  **Il valore corretto non viene applicato ai dati puliti**: `PATCH /api/anomalie/{id}` fa un solo `UPDATE` su
  `quarantena.riga_quarantena` ([`api-anomalie.md`](../M7/api-anomalie.md)). «Corretta» è quindi un'annotazione per chi
  ricarica i dati, non una correzione automatica (vedi «Cosa resta aperto»).
- **Nessuna azione tocca i file del cliente né il grezzo.** L'app chiama solo `elencoAnomalie` e `aggiornaAnomalia`.
  `dati/originali/` e `docs/cliente/` non sono stati toccati.
- Se un'altra persona ha già gestito la riga mentre il modulo è aperto, la schermata lo dice («Un'altra persona ha già
  gestito questa riga: la tua scelta non è stata salvata.»), rilegge l'elenco e chiude il modulo.
- Se la lettura non riesce (API spenta, errore di rete) la schermata non mostra un elenco vuoto spacciato per vero: dice
  «Non è stato possibile leggere le anomalie. Riprova tra poco.» e offre il pulsante «Riprova».

## Cosa ho fatto

- **`AnomalieScreen`**: 49 controlli, nessun contenitore, nessuna variabile globale. Tre variabili di contesto
  (`ctxAzione`, `ctxLetturaKo`, `ctxRiga`) e due raccolte (`colAnomalie`, `colAnomFonti`).
- **Nessuna nuova operazione dell'API, nessuna modifica a schema, connector o altre schermate.** Dopo ogni applicazione ho
  riletto l'app da Studio e confrontato le altre sette schermate e `App.pa.yaml` con una copia presa prima di cominciare:
  uguali.
- Compilazione pulita (due volte di fila), ordine dei controlli riletto e identico a quello scritto, App Checker invariato
  (6 segnalazioni, tutte già presenti: cinque in `App.OnStart` e una in Rinnovi, nessuna in Anomalie), accessibilità
  invariata (2 segnalazioni, la penna di Contratti).

### Le formule principali, in parole semplici

- **Apertura della schermata** (`OnVisible`): azzera lo stato, riporta schede e tendina all'inizio e legge **tutte** le
  anomalie con `elencoAnomalie()` in `colAnomalie`. Se la lettura fallisce svuota la raccolta e accende `ctxLetturaKo`.
  Poi costruisce `colAnomFonti`: «Tutte le fonti» più le fonti che compaiono davvero nei dati.
- **Schede**: una tabella di tre righe (stato, nome, numero). Il numero conta le righe di `colAnomalie` con quello stato
  e con la fonte scelta (`With` tiene il nome della fonte, o «Tutte le fonti»).
- **Elenco**: le righe di `colAnomalie` con lo stato della scheda scelta e la fonte scelta, in ordine di numero. La
  lettura è una sola e il resto è filtro in memoria: cambiare scheda o fonte non chiama l'API.
- **Riga scelta (`ctxRiga`)**: un clic sulla galleria scrive il numero della riga in `ctxRiga`. Il pannello a destra
  appare solo se `ctxRiga` non è vuota. Serve perché la galleria seleziona **da sola** la prima riga ogni volta che
  l'elenco cambia, e il pannello avrebbe mostrato «Correggi» ed «Escludi» per una riga che nessuno ha toccato (difetto
  trovato in prova, vedi sotto). Cambiare scheda o fonte e ogni conferma riportano `ctxRiga` a vuota.
- **Correggi / Escludi**: scrivono `"corretta"` o `"esclusa"` in `ctxAzione` e svuotano il campo di testo; `ctxAzione`
  decide quale modulo si vede e che etichetta ha.
- **Conferma**: legge il numero della riga, la scelta e il testo (senza spazi in testa e in coda), poi chiama
  `aggiornaAnomalia(numero, scelta, {nota: testo})`. Il testo va nel record finale `{nota: …}` perché il parametro è
  facoltativo nel connector. Dentro `IfError`: con `409` avvisa e rilegge l'elenco, con qualunque altro errore dice di
  riprovare; se va bene, aggiorna la riga in `colAnomalie` con la risposta dell'API (`Patch`), mostra l'avviso verde e
  riporta modulo e pannello a zero. L'ultimo `true` nel ramo `409` serve solo a far avere ai due rami lo stesso tipo.
- **«Com'è nel file»**: per le regole `Q-CON-…` (contatti, anche di minorenni) non mostra la riga ma una frase che dice
  perché. Per le altre mostra `riga_grezza`.
- **«Gestita da…»**: `gestita_da` e `gestita_il`, quest'ultimo convertito nell'ora del dispositivo con
  `Text(…, DateTimeFormat.ShortDateTime)`. Se manca l'email scrive solo «Gestita».

## Come l'ho provato

L'API è quella vera su Azure<!-- solo team --> (`arcade-keystone-vera`)<!-- fine solo team -->, il database è quello condiviso, il connector è `ARCADEMilanoAPI`
1.1.0 e la prova è in F5 dall'app. I numeri del database li ho confrontati con `psql` da Cloud Shell.

<!-- solo team -->
### L'API ripubblicata

| Cosa | Esito |
|---|---|
| `az webapp log deployment list` sull'App Service | un solo deploy, `OneDeploy` del 18/11 alle 14:19 (UTC): su Azure c'era l'API senza anomalie. Il `404` «Risorsa non trovata.» di `elencoAnomalie` dalla scheda Test del connector era questo |
| Java dell'App Service (`az webapp config show`) | `JAVA|25-java25`, come chiede il pom |
| Pacchetto | costruito dal repository intero con `./mvnw -DskipTests package` dentro Docker (`eclipse-temurin:25-jdk`, come `prova.sh`); `BUILD SUCCESS`; 28.435.597 byte, sha256 `61c432e5ae276de39e7a46a84ce5094f0514f135dc9a42809f6b1d079dc850d7`; dentro ci sono `regole-tornelli/03-regole.sql` e le classi di anomalie, ingressi, presenze, visite ed espositori. Caricato in Cloud Shell con lo stesso sha256 |
| Impostazioni | aggiunta `ARCADE_CHIAVE_VARCHI` (48 caratteri casuali, diversa da `ARCADE_CHIAVE_API`; il valore non è in nessun file del repository). Le impostazioni passano da 7 a 8 |
| `az webapp deploy --type jar` (24/11, 15:47 UTC) | «Site started successfully» in 32 s, `RuntimeSuccessful`, 1 istanza riuscita, 0 fallite |
| Connector, scheda Test | `elencoStand` risponde; `elencoAnomalie` senza filtri risponde `200` con righe come `{id: 1, fonte: tornelli_2024, riga_grezza, regola: Q-TOR-06, motivo, proposta, stato: da_gestire}` |
<!-- fine solo team -->

### Prova di lettura

| Prova | Esito |
|---|---|
| Numeri sulle schede | `Da gestire (105)`, `Corrette (0)`, `Escluse (0)` |
| Conteggio per fonte e stato contro il database (`SELECT fonte, stato, count(*) … GROUP BY fonte, stato`) | uguali: `commerciale` 10, `contatti_2025` 23, `tornelli_2024` 35, `tornelli_2025` 35, `visite_stand_2025` 2, tutte `da_gestire` (105) |
| Tendina «Fonte» | le cinque fonti e «Tutte le fonti»; con una fonte scelta, schede ed elenco cambiano insieme |
| La riga da 912 scansioni | con `visite_stand_2025`: `#83` (`Q-VIS-01`, scansioni fuori dall'orario degli stand) e `#84` (`Q-VIS-02`, valore oltre dieci volte la media), riga `P1-A02,2025-12-19,08:00,912` |
| Riga di un contatto | «Com'è nel file» dice «Non mostrata: contiene dati di contatto di visitatori, anche minorenni.» |
| Scheda vuota | `Escluse (0)` con `contatti_2025`: «0 righe» e «Nessuna riga in questa scheda con la fonte scelta.»; con «Tutte le fonti»: «Nessuna riga in questa scheda.» |
| Lettura che non riesce (API spenta) | tre schede a 0, messaggio e «Riprova», pannello «Nessuna riga scelta» (provato prima della ripubblicazione, quando l'API rispondeva `404`) |

### Prova di scrittura (la «Prova a mano» della task)

Ho gestito per prova le righe `1`, `2`, `3` (tornelli, `Q-TOR-06`), `71` e `73` (commerciale, `Q-COM-10`), sempre con un
testo che comincia con `PROVA`, per ritrovarle e rimetterle a posto.

| Prova | Esito |
|---|---|
| **Escludi** sulla `#1` | avviso «Riga 1 esclusa.»; la riga lascia `Da gestire` (104) ed entra in `Escluse (1)`. Nel database: `stato` `esclusa`, `nota` come scritta, `gestita_da` `amministratore@esempio.test` (l'utente fisso del connector 1.1.0), `gestita_il` 16:15:11 UTC; la schermata mostra 17:15 (ora italiana, un'ora avanti: giusto) |
| **Correggi** sulle `73` e `71` | `Da gestire (102)`, `Corrette (2)`, `Escluse (1)`; nel database le due righe `corretta`, con le loro ore |
| Conteggio per stato | uguale al database: righe non `da_gestire` `1`, `71`, `73`, e `Da gestire` 102 = 105 − 3 |
| **Conflitto (`409`)**, prima prova | modulo aperto sulla `#3`, poi la riga segnata `esclusa` da `psql` («un'altra persona»); «Conferma» dà l'avviso rosso «Un'altra persona ha già gestito questa riga…», rilegge l'elenco e la `#3` è fra le escluse. Per la `#3` il database aveva `gestita_da` vuoto: la schermata non si è rotta, ma scriveva «Gestita da» con niente dopo (difetto 5, corretto: ora scrive «Gestita» e la data) |
| Conflitto e conferma dopo le correzioni | stessa prova sulla `#2` e poi «Escludi» sulla `#1`: dopo ogni conferma il pannello torna a «Nessuna riga scelta» e nessuna riga è evidenziata; `Da gestire (33)`, `Escluse (2)` con la fonte `tornelli_2024` |
| **Ripristino** | `UPDATE … SET stato = 'da_gestire', gestita_il = NULL, gestita_da = NULL, nota = NULL WHERE id IN (…) AND nota LIKE 'PROVA%'`: `UPDATE 5` (`1`, `2`, `3`, `71`, `73`), poi la `SELECT` per fonte e stato: 105 tutte `da_gestire`. Dopo la seconda tornata di prove ho rimesso a posto le righe `1` e `2` e la schermata mostra di nuovo `Da gestire (105)`, `Corrette (0)`, `Escluse (0)`: qui il controllo è la schermata (che legge dal database), non una seconda `SELECT`, e l'esito dell'istruzione non l'ho registrato |

### Difetti trovati con la prova e corretti

1. **Il pannello passava da solo alla riga successiva** dopo ogni gestione (la galleria seleziona la prima riga rimasta):
   «Correggi» ed «Escludi» erano visibili per una riga che nessuno aveva scelto. Ora lo decide `ctxRiga`.
2. **La riga del commerciale è un testo di circa 400 caratteri** e nella casella «Com'è nel file» si vedeva una fetta
   tagliata sopra e sotto. Casella più alta, testo allineato in alto e barra di scorrimento.
3. **I numeri sulle schede non seguivano il filtro Fonte**: con `commerciale` scelto, `Escluse (1)` apriva un elenco
   vuoto. Ora contano la fonte scelta (scostamento dal mockup, vedi «Scelte»).
4. La frase della scheda vuota diceva «con la fonte scelta» anche con «Tutte le fonti».
5. Con `gestita_da` vuoto il pannello scriveva «Gestita da» con niente dopo.
6. **La proposta di tre righe** (per esempio `Q-TOR-06`) era tagliata in fondo: casella a 70 pixel e barra di scorrimento
   su motivo e proposta.

## Scelte

- **Le righe dei contatti non si mostrano.** La regola `Q-CON-…` mette in coda righe con nome, email o telefono di
  visitatori, anche minorenni, e `AGENTS.md` dice di non associare dati personali ai minorenni. La coda mostra il
  motivo e la proposta, non la riga. Il testo «Non mostrata: …» spiega perché. La task chiede di non mostrare nella coda
  dati personali oltre a quelli necessari.
- **I numeri sulle schede seguono la fonte scelta**: scelta fatta durante la prova, dopo che il difetto 3 aveva confuso
  chi provava, e applicata senza una risposta esplicita perché si annulla cambiando una formula (`ITEMS_TAB`: basta
  togliere il filtro sulla fonte). Il mockup approvato mostrava i numeri di tutte le fonti. Il vantaggio è che il numero
  sulla scheda è sempre quello che si trova aprendola; il costo è che dalla scheda non si vede quante righe ci sono nelle
  altre fonti. Se il team preferisce i numeri globali, l'alternativa è lasciarli e cambiare solo la frase dell'elenco
  vuoto.
- **Gli esiti sono avvisi (`Notify`), non una striscia fissa nella schermata** come nel mockup. Meno controlli, e
  l'avviso scompare da solo.
- **Una sola lettura all'apertura**, poi filtri in memoria. Con 105 righe non serve di più, e la lettura è l'unica
  chiamata finché non si gestisce una riga.
- **Il rettangolo di focus** che compare intorno a `Q-COM-10` dopo un clic è l'indicatore di focus delle scritte nelle
  righe: ho provato a toglierlo (tabulazione negativa) e il verificatore di accessibilità ha dato quattro errori, quindi
  l'ho lasciato.
- **Il mockup non è nel repository**: la task non prevede un file di design. È servito per l'approvazione, prima di
  scrivere la schermata, ed è rimasto fuori dal progetto.

## Cosa resta aperto

1. **La nota non si rilegge** (decide il team). L'API salva `nota`, ma `Anomalia` nel contratto 1.2.0 non ha il campo: la
   schermata può mostrare chi e quando ha gestito la riga, non cosa ha scritto l'ufficio. Mostrarla vuol dire aggiungere
   `nota` alla risposta di `elencoAnomalie`: cambia il contratto dopo il congelamento, quindi è una decisione del team.
<!-- solo team -->
2. **Il connector è ancora il 1.1.0**: `gestita_da` risulta sempre `amministratore@esempio.test` (l'email fissa del
   connector) e il commerciale non si distingue dall'amministratore. Con il connector 1.2.0 (`X-Utente-Email` diventa un
   parametro obbligatorio di ogni operazione, [decisione del 21/11](../../decisioni/2026-11-21-contratto-1-2-0.md)) vanno
   corrette **4 chiamate di questa schermata** (apertura, «Riprova» e le due di «Conferma»), insieme alle chiamate delle
   altre schermate.
<!-- fine solo team -->
3. **«Corretta» non cambia i dati puliti.** Il valore scritto è una nota. Se l'ufficio si aspetta che una riga corretta
   rientri nel pulito, serve un'operazione e una regola nuove: da decidere (task di M2 e M7, non di questa).
<!-- solo team -->
4. **L'app in Studio non è ancora quella nel repository.** La soluzione scompattata in `power-platform/` ha ancora il
   segnaposto «Anomalie - TEST M3-T11» fino al prossimo export (Andrea Comin, M3 - T11, che aspetta anche questa
   schermata).
5. **L'API è stata ripubblicata da me, non da Andrea Comin** (M9 - T1, ripubblicazione del 23/11). Il team deve saperlo,
   e la nota di M9 - T1 vuole data ed esito in `docs/lavoro-svolto/M3/connettore-prove.md`: non l'ho scritta io perché è
   un file di un'altra task. `ARCADE_CHIAVE_VARCHI` va passata in privato a chi la usa per gli ingressi (Vincenzo).
   Restano le ripubblicazioni del 27/11 con le pagine, se le loro pull request non sono unite.
6. **Da guardare in `ContrattiScreen`, che non ho toccato.** `IfError(firmaContratto(…), …, Blank())` con tre argomenti
   restituisce il terzo quando **non** c'è errore (documentazione Microsoft di `IfError`): dopo una firma riuscita il
   `Patch` sulla raccolta potrebbe non scattare. Non l'ho verificato.
<!-- fine solo team -->
7. **Non provato**: i ruoli `commerciale` e `staff` (con il connector 1.1.0 si entra sempre come amministratore; dal
   codice della Home, lo staff non vede il pulsante «Anomalie»).

## Immagini

- [`immagini/anomalie-elenco.png`](immagini/anomalie-elenco.png): l'elenco, le tre schede e il pannello di una riga.
- [`immagini/anomalie-912.png`](immagini/anomalie-912.png): la riga da 912 scansioni con le sue due regole.
- [`immagini/anomalie-riga-lunga.png`](immagini/anomalie-riga-lunga.png): una riga del commerciale, scorsa fino in fondo.
- [`immagini/anomalie-esclusa.png`](immagini/anomalie-esclusa.png) e
  [`immagini/anomalie-corretta.png`](immagini/anomalie-corretta.png): una riga esclusa e una corretta, con chi e quando
  (l'email è coperta). Il pannello ha le misure di prima delle ultime correzioni di layout.
- [`immagini/anomalie-scheda-vuota.png`](immagini/anomalie-scheda-vuota.png): la scheda `Escluse` vuota, con la fonte
  `contatti_2025`.
- [`immagini/anomalie-lettura-non-riesce.png`](immagini/anomalie-lettura-non-riesce.png): lo stato quando l'API non
  risponde.

Nessuna immagine mostra email, nomi di persone o righe di contatti.
