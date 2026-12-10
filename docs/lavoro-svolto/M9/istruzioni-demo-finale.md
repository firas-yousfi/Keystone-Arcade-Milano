# Istruzioni per chi porta il PC alla demo finale dell'11/12

Autore: Alessio Bonina (BID), con l'assistente AI. Data: 9/12/2026. Task: M9 - T19. File interno: non va nel Word del cliente.

Parte dalle istruzioni del SAL 2 (`docs/lavoro-svolto/M8/istruzioni-pc-demo.md`) e dal piano B di Vincenzo Angellotti (`piano-b-senza-rete.md`). Dove un passo è uguale lo dico, dove cambia scrivo perché. Le password e le chiavi non sono scritte qui: si chiedono a Firas, in privato, e non si incollano mai in un file o in una chat.

Stato al 10/12: Alessio ha fatto le prove sul suo PC; le parti segnate **DA PROVARE** restano come elenco da rifare sul PC di Albert, che userà la demo l'11/12 (vedi l'ultima sezione); nella tabella finale c'è l'elenco.

## 0. Cosa è cambiato rispetto al SAL 2 (4/12)

| Passo del SAL 2 | Per l'11/12 | Perché |
|---|---|---|
| Utenti e password della demo | Cambiano | M9 - T2 (passo 5) ha ruotato password e chiavi: i valori nuovi si chiedono a Firas in privato |
| Chi approva lo sconto | Andrea Comin, dal suo telefono (confermato da Firas il 9/12) | Come al SAL 2 |
| Pagina Gestione | Si mostra dal vivo (Firas, 9/12) | Prima era «opzionale». Va provata sul browser della demo: non risulta provata in Firefox |
| Contratto da firmare | **Il rinnovo 2027** di chi ha firmato nel 2026, non un contratto 2026 | Vedi sezione 1: le vendite 2026 sono chiuse dal 3/12 |
| Dati prima della demo | Già puliti (sezione 1) | Controllati il 9/12 |
| Home pubblica `/` e schermata «Affollamento» nell'app | Nuovi | M9 - T25 e T26: sezione 4 |
| Piano B | Da riprovare con le chiavi nuove | M9 - T2 cambia il file `piano-b.env` |
| Scaletta e parti | Seguono `scaletta-presentazione-finale.md` (M9 - T16) | I relatori li sceglie Firas |

## 1. Stato dei dati e contratto da firmare

Letto il 9/12/2026, in sola lettura.

- **Stato dei dati.** `npm run demo -- --stato` (dalla cartella `caricamento/`) dà: dati di prova 6 utenti, 2 espositori, 2 stand, 2 contratti, 54 visite orarie. Sono i soli due contratti dimostrativi (C2026-9001 su P1-Z91 e C2026-9002 su P1-Z92): i dati creati dal SAL del 4/12 non ci sono più. Power BI deve mostrare 2 stand, 28 m² e 0,6%: **DA PROVARE** (dopo «Aggiorna» da Power BI Desktop; la prova di Power BI spetta a chi ha l'accesso).
- **Data limite delle vendite 2026.** Dalla pagina Gestione, scheda Date, letta il 9/12/2026: fine delle vendite **3/12/2026**, edizione confermata, fiera 18–20/12/2026. Le vendite 2026 sono chiuse: firmare un contratto 2026 darebbe 409 «Vendite chiuse».
- **Edizione 2027.** Fiera 17–19/12/2027, fine delle vendite 2/12/2027, prelazione fino al 31/03/2027, date non confermate.
- **Cosa si firma l'11/12.** Il rinnovo 2027 di ESP9001, titolare di P1-Z91 nel 2026. A un altro espositore la prelazione lo blocca (409): è il controllo 4 di M9 - T6.
- **Non risolto.** Firas ha detto il 9/12 che la firma del 4/12 era stata sul 2026, ma la data limite era già il 3/12. Non è scritto come abbia funzionato. Non si cambia la data limite del 2026: sta su Azure ed è la regola del cliente; si cambia solo col sì di Firas.
- **Prova della firma dall'app fino alla fine: DA PROVARE.** Il contratto di prova lo toglie Andrea Asselle, con il sì di Firas. Mai `npm run demo -- --togli` senza il suo sì.

## 2. Il giorno prima (10/12): cosa preparare

Uguale al SAL 2, con queste differenze:

1. Piano B: rifare la preparazione (fase 1 del piano B) **con il `piano-b.env` nuovo** di M9 - T2, e provarlo con il Wi-Fi spento davvero. **DA PROVARE.**
2. Tre video della demo e PDF delle slide sul PC e sul telefono. Se i passi del copione sono cambiati, i video vanno rifatti.
3. Due profili del browser con le pagine nei preferiti, aperte dal PC della demo: accesso, cruscotto, portale, **Gestione**, pagina pubblica.
4. Password di Azure degli utenti demo: le dà Firas in privato; nel gestore di password o su un foglio, mai in un file.
5. Power BI Desktop con `arcade-direzione.pbix`, aggiornato una volta e salvato: la connessione usa la password nuova di `ruolo_analisi`. Il giorno della demo non si aggiorna.
6. PowerPoint con la presentazione finale, guardata una volta. Il PC: notifiche spente, aggiornamenti sospesi, schermo 1920 × 1080, zoom 100%, batteria al 100%.
7. Approvatore: Andrea Comin, telefono carico e con l'app Approvazioni.

## 3. La mattina dell'11/12: come si avvia, in ordine

1. Accendi il PC, collegalo al proiettore, alla rete e al mouse (la firma si disegna con il mouse).
2. Prova della rete: dai preferiti apri accesso, cruscotto, portale, Gestione e l'app. Si aprono in pochi secondi. Se no: hotspot; se nemmeno con l'hotspot, piano B (sezione 6).
3. Apri e accedi: Profilo 1 (app, poi cruscotto), Profilo 2 o finestra privata (portale), Power BI Desktop, per ultimo PowerPoint.
4. Il simulatore parte 50 minuti prima dell'inizio, dal PC di Vincenzo. Per chi porta il PC non c'è niente da fare. **DA PROVARE** con le chiavi nuove.
5. Nel cruscotto: giorno 20/12/2025 e «Simulati». Il picco del giorno è **19.243 alle 13:30** (numero del SAL 2: da riconfermare).
6. Telefono 1: scansione dello stand P1-Z91, fotocamera consentita. **Non scansionare**: una scansione in più cambia le visite da 1.102 a 1.103.
7. Prova secca di un minuto, solo guardare: cruscotto 19.243, portale 1.102 visite, Power BI sul confronto 2024–2025 senza «Aggiorna».
8. Notifiche spente, slide 1 in presentazione (F5), le altre schede aperte nell'ordine della demo.

## 4. Schede e profili del browser

Staff ed espositore usano lo stesso indirizzo: nello stesso browser il secondo accesso cancella il primo. Il portale va in un altro profilo o in una finestra privata. Non cambiare profilo a metà demo.

| # | Cosa | Dove | Utente |
|---|---|---|---|
| 1 | Slide, in presentazione | PowerPoint | |
| 2 | App del back-office (Planimetria) | Profilo 1 | Account dell'organizzazione di chi la usa; l'app lavora con il ruolo demo.commerciale |
| 3 | Cruscotto, 20/12/2025, «Simulati» | Profilo 1 | demo.staff |
| 4 | Portale dell'espositore | Profilo 2 o finestra privata | demo.espositore1 |
| 5 | Power BI Desktop, confronto 2024–2025 | Programma | |
| 6 | Gestione (se la mostrate) | Profilo con demo.amministrazione | demo.amministrazione |
| 7 | Home pubblica `/` | Finestra privata, senza accesso | nessuno |
| 8 | Schermata «Affollamento» nell'app | Profilo 1 | demo.staff o amministratore |

**Nuovo – home pubblica `/` (M9 - T25): DA SCRIVERE quando è online (mercoledì 9/12 entro le 11:00).** Senza accesso, fino al 18/12, dice «Oggi non ci sono ancora dati sull'affollamento». I livelli si vedono entrando come demo.staff e aprendo `/?origine=simulatore&giorno=2025-12-20`, con il simulatore già passato sul database online. Valori attesi: da scrivere dopo la prova.

**Nuovo – Home e «Affollamento» nell'app (M9 - T26): DA PROVARE.** Solo per amministratore e staff. Dove si aprono e il valore atteso vanno scritti dopo la prova.

## 5. Durante la presentazione: cosa apri e cosa si vede

Alt + Tab per passare fra slide e schede, senza chiudere la presentazione. Le parti e i relatori sono quelli della scaletta (M9 - T16) e dello speech (M9 - T18); qui si dice solo cosa apri.

| Parte | Cosa apri | Cosa si vede / cosa fai |
|---|---|---|
| Slide iniziali | Scheda 1 | Niente, le slide avanzano con la tastiera. Prima della demo tieni pronta la scheda 2 |
| Prima | Scheda 2: app, Planimetria | **Il rinnovo 2027**: richiesta di sconto, approvazione di Andrea Comin dal telefono (la richiesta la manda chi parla, una volta sola), firma con il mouse. **DA PROVARE** il flusso intero con il 2027 |
| Durante | Scheda 3: cruscotto; telefono 2 con gli avvisi; telefono 1 sulla scansione | Un solo passaggio: scansione del QR di T25000001. Picco 19.243 alle 13:30 |
| Dopo | Scheda 4: portale (1.103 visite), scheda 5: Power BI | Nel portale `?codice_stand=P1-Z92` nell'indirizzo. In Power BI non premere «Aggiorna» |
| Gestione (opzionale, ora confermata) | Scheda 6 | Date, indirizzi, listino: solo guardare, non salvare niente |
| Chiusura | Scheda 1 | Niente, le schede restano aperte per le domande |

Regola dei 30 secondi: se un passo non risponde in 30 secondi, chi parla dice «passiamo alla registrazione» e tu avvii il video della parte. Decide Firas.

## 6. Se qualcosa non va

Come nel SAL 2:

| Cosa | Cosa fai |
|---|---|
| Una pagina non si apre | Hotspot del telefono e ricarica |
| Nemmeno con l'hotspot, o Azure non risponde | Piano B (sezione 7). Decide Firas |
| L'app Power Apps non risponde | Video della parte «Prima» |
| «Visita non registrata: il biglietto non è entrato oggi» | Vincenzo rimanda il passaggio di oggi per T25000001 |
| La richiesta di approvazione non arriva | Si controlla in Gestione, scheda Indirizzi, l'utente scritto per l'approvatore; intanto il video |
| Cruscotto vuoto | È sul giorno di oggi: scegli 20/12/2025 e «Simulati» |
| Login rifiutato più volte | Dopo 5 password sbagliate l'email aspetta 15 minuti: usa un altro utente |
| Il PC non parte | PDF delle slide e video dal telefono |

Nuovo: se la firma risponde «Vendite chiuse» (409), il contratto scelto è del 2026. Si firma il rinnovo 2027 (sezione 1) e si dice a Firas.

## 7. Piano B senza rete

Valgono i comandi di `docs/lavoro-svolto/M8/istruzioni-pc-demo.md` (sezioni 6 e 7) e di `piano-b-senza-rete.md`, che non ripeto qui perché una copia andrebbe fuori allineamento. Cambia solo il file `piano-b.env`, che Firas passa in privato dopo la rotazione di M9 - T2.

**Da riprovare con i valori nuovi (DA PROVARE):** avvio di Docker e API, login dei tre utenti, simulatore, controlli SQL (righe 1–9 ok, 10–12 a 0). Il piano B parte solo se internet manca davvero o Azure non risponde.

## 8. Dopo la demo

- Togliere il contratto di prova della firma e ogni dato creato dalla demo: lo fa Andrea Asselle, su Azure solo col sì di Firas (sezione «Dopo la demo» di `istruzioni-pc-demo.md`). Poi controllare con `--stato` che restino i due contratti dimostrativi.
- Cancellare `piano-b.env` dal PC.
- Chiudere le sessioni dei profili del browser.

## 9. Cosa non è stato fatto

| Punto | Stato |
|---|---|
| Stato dei dati con `--stato` | Fatto il 9/12 |
| Data limite 2026 letta | Fatto il 9/12 (3/12/2026, vendite chiuse) |
| Firma del rinnovo 2027 provata dall'app fino in fondo | **Non fatto** |
| Avvio in ordine e piano B con le chiavi nuove | **Non fatto** |
| Power BI dopo «Aggiorna» (2 stand, 28 m², 0,6%) | **Non fatto** |
| Parte sulla home pubblica (M9 - T25) | **Da scrivere** quando è online |
| Home e «Affollamento» nell'app (M9 - T26) | **Da provare** |
| Una persona che non ha scritto le istruzioni le segue senza aiuto | **Non fatto** (nome e data vanno nella pull request) |
| Gestione dal vivo sul browser della demo | **Da provare** |


## Prove sul PC e lettura delle istruzioni

- Alessio ha fatto le prove (avvio, schede e piano B, con le password e le chiavi nuove) sul suo PC.
- Alla presentazione dell'11/12 si usa il PC di Albert: le stesse prove le rifà Albert sul suo PC, perché è lì che gira la demo.
- La lettura da parte di una persona che non ha scritto le istruzioni la fa Albert l'11/12/2026, seguendo questo file senza aiuto. Se qualcosa non torna, lo scrive qui.
- Nel file non ci sono password, chiavi o indirizzi email.
