# M5-T4 · Flusso Power Automate: Allerta soglia padiglione

## Cosa fa

Durante la fiera controlla ogni 5 minuti le presenze stimate in ogni padiglione e manda **un avviso** quando un padiglione supera la soglia. Finché il padiglione resta sopra la soglia non ne manda altri. Quando le presenze scendono sotto la soglia l'avviso si **riarma**: se risalgono, ne arriva uno nuovo.

Il flusso è **spento di default**: si accende solo nelle ore di apertura dei giorni dell'evento e per le prove.

L'avviso al 90% che compare sullo schermo dello staff lo costruisce il cruscotto (M7-T6, risposta C2 del cliente del 5/11). Questa email è un avviso in più.

## Dove sta

- **Ambiente e soluzione:** `ARCADE-dev`, soluzione `ARCADE`.
- **Flusso:** `Allerta soglia padiglione`, a ricorrenza ogni 5 minuti.
- **Dati letti:** `leggiPresenze` (presenze per padiglione, capienza e percentuale), `leggiListino` (destinatario), con `X-Utente-Email` (connector 1.3.0).
- **Memoria dell'avviso:** una tabella Dataverse con tre righe, una per padiglione, che dice se il padiglione è già stato avvisato (`key_allertato`).

## Come funziona

```mermaid
flowchart TD
    A[Ogni 5 minuti] --> B[Giorno da leggere: oggi in ora italiana, o il giorno impostato]
    B --> C[Soglia: parametro del flusso, 0,90]
    C --> D[Legge il listino: destinatario]
    D --> E[Legge le presenze del giorno]
    E -- nessun dato per il giorno --> E1[Fine senza avvisi: il flusso risulta riuscito]
    E -- altro errore --> E2[Fine: il flusso risulta non riuscito]
    E --> F[Legge lo stato avvisato dei tre padiglioni]
    F --> G[Per ogni padiglione]
    G --> H{presenze / capienza >= soglia<br/>e non ancora avvisato?}
    H -- sì --> I[Manda l'avviso e segna avvisato]
    H -- no --> J{sotto la soglia<br/>e già avvisato?}
    J -- sì --> K[Riarma: segna non avvisato]
    J -- no --> L[Niente]
```

Passi in parole:

1. Il flusso calcola il giorno da leggere (oggi in ora italiana, a meno che sia impostato un giorno) e la soglia.
2. Legge il destinatario dal listino e le presenze del giorno per padiglione. Se l'API risponde «Nessun dato per il giorno richiesto» (404: succede la mattina, prima del primo ingresso) il flusso finisce senza avvisi e risulta riuscito. Con qualsiasi altro errore finisce «non riuscito» e non manda niente.
3. Per ogni padiglione confronta presenze e capienza con la soglia, usando lo stato salvato in Dataverse.
4. Se il padiglione è sopra la soglia e non è ancora stato avvisato, manda l'avviso e segna «avvisato». Se è sotto la soglia ed è segnato «avvisato», lo riarma. In ogni altro caso non fa niente.

## Parametri

| Parametro | Valore | Dove si cambia |
|---|---|---|
| Soglia | 0,90 (frazione della capienza) | variabile d'ambiente `Soglia allerta padiglione` |
| Giorno da leggere | oggi in ora italiana; per le prove si imposta `giornoDiProva` | variabile del flusso `giornoDiProva` (nessuna variabile d'ambiente<!-- solo team -->: quella di prima valeva sempre 20/12/2025<!-- fine solo team -->) |
| Capienze | dall'API (14.000, 4.200, 2.300: ufficiali dal 26/11) | non sono nel flusso: le dà `leggiPresenze` |
| Origine delle letture | `reale`; per provare con il simulatore si imposta `origineDiProva` = `simulatore` | variabile del flusso `origineDiProva` |
| Destinatario | l'ufficio commerciale del listino | pagina Gestione («Indirizzi dei messaggi») |

Il flusso ha tre variabili solo per le prove: `giornoDiProva` (vuota = oggi), `sogliaDiProva` (0 = usa il parametro) e `origineDiProva` (vuota = `reale`). Servono per provare un giorno del 2025 con una soglia più bassa senza toccare i parametri veri, e per far leggere al flusso le letture del simulatore invece di quelle vere. Alla fine delle prove vanno rimesse a vuoto, a 0 e a vuoto.

## Testo dell'avviso

Oggetto: «[ARCADE] Allerta soglia: padiglione *P1*»

> Il padiglione *P1* ha superato la soglia di affollamento (*90*%). Presenze stimate: *13.406* su una capienza di *14.000* (*95,8*%). Giorno: *20/12/2025*. Le presenze sono una stima: ogni ingresso valido conta come una persona per la permanenza media. Ufficio commerciale ARCADE Milano

## Azioni, licenze e limiti

| Cosa | Classificazione | Come l'ho verificato |
|---|---|---|
| Connector `ARCADE Milano` (custom) | **Premium** | pagina Microsoft «Limits of automated, scheduled, and instant flows»: serve una licenza premium o di prova per un flusso con un connector personalizzato |
| Microsoft Dataverse (tabella dello stato) | **Premium** | pagina Microsoft del connector Microsoft Dataverse |
| Office 365 Outlook (invio messaggio) | **Standard** | pagina Microsoft del connector Office 365 Outlook |
| Ricorrenza, Componi, Filtra matrice, Variabili, Condizione, Per ogni | azioni integrate | **non verificate una per una** sulla documentazione; non cambiano la licenza |

**Esecuzioni.** Un controllo ogni 5 minuti sono 12 all'ora:

- **10 ore di apertura:** **120 esecuzioni al giorno**, 360 nei tre giorni dell'edizione.
- **Acceso tutto il giorno:** 288 al giorno, 864 nei tre giorni: sopra il limite di 750 al mese (analisi §5.1). Per questo il flusso si accende la mattina e si spegne la sera, e resta spento negli altri giorni.
- **Con le altre task:** T1 + T2 + T3 sono sotto 40 al mese; nel mese della fiera in tutto circa 395 (360 + 31 + 2 + 2), prove escluse. Il limite di **750 esecuzioni di flusso al mese** è quello che Microsoft dà per l'ambiente Developer (pagina «About the Power Apps Developer Plan», consultata il 28/11); le 10.000 richieste ogni 24 ore della pagina «Limits of automated, scheduled, and instant flows» sono un altro limite, che vale in più.

Il flusso non ha una finestra oraria: se resta acceso di notte continua a girare.

## Come l'ho provato

Prove del 28/11 in `ARCADE-dev`, lanciando il flusso a mano. Il giorno e la soglia di prova si impostano con le due variabili. Gli avvisi sono arrivati a una casella del team.

| Giorno letto | Soglia | Caso | Esito |
|---|---|---|---|
| 19/12/2025 | 0,80 | sotto soglia (P1 72,1%, P2 67,6%, P3 66,3%) | nessun avviso |
| 20/12/2025 | 0,80 | sopra soglia (P1 95,8%, P2 92,7%, P3 84,5%) | **3 avvisi**, uno per padiglione |
| 20/12/2025 | 0,80 | secondo controllo subito dopo | **nessun avviso**: non si ripete |
| 19/12/2025 | 0,80 | di nuovo sotto soglia | nessun avviso, aggiornamenti dello stato riusciti (riarmo) |
| oggi (28/11/2026, senza variabili di prova) | 0,90 | giorno senza letture | l'API risponde 404 «Nessun dato per il giorno richiesto»: il flusso finisce riuscito, senza avvisi |
| oggi (29/11/2026, senza variabili di prova), dopo aver aggiunto `origineDiProva` | 0,90 | giorno senza letture | stesso esito: 404 gestito, esecuzione riuscita, nessun avviso. Il flusso passa `origine` = `reale` quando la variabile è vuota |

L'ultima riga è il caso normale, con il giorno non impostato<!-- solo team -->: **la prima versione dava errore** e il flusso risultava «non riuscito»<!-- fine solo team -->. Ora il 404 è gestito. Dopo questa modifica ho ripetuto le prove del 20/12 (3 avvisi, poi nessuna ripetizione) e del 19/12 (riarmo) con il flusso finale, e ho rimesso le variabili di prova a vuoto e a 0.

Con la soglia normale (0,90) il 20/12/2025 sono sopra soglia P1 e P2, ma non P3 (84,5%): è il risultato dell'esecuzione del 28/11 alle 19:53.

**Prova del 5/12/2026, dopo aver cambiato la frase** («soglia di affollamento (80%)» al posto di «del 80%», M9 - T5): giorno 20/12/2025, soglia 0,80, con P1 e P2 già «avvisati» e P3 no. È partito **un solo avviso**, per P3, alla casella del team, con la frase giusta (letto nell'esecuzione e nella casella). Poi ho rimesso a vuoto le variabili di prova, spento il flusso e riportato le tre righe di stato a «non avvisato».

Nelle prove il flusso, acceso, ha eseguito anche alcuni controlli da solo ogni 5 minuti (la ricorrenza parte subito dopo l'accensione): con le stesse impostazioni, il risultato non cambia perché lo stato è salvato.

**Prova in tempo reale** (con le letture che arrivano durante la giornata): non fatta qui, è la prova «durante» con il simulatore (M8-T7).

## Cosa ho deciso

<!-- solo team -->
- **Corretto il flusso esistente** invece di rifarlo: la parte difficile, la memoria dell'avviso in Dataverse, era già giusta.
<!-- fine solo team -->
- **Capienze dall'API**, non scritte come parametri: sono ufficiali dal 26/11 (`capienze_provvisorie` è falso) e restano modificabili nel database senza toccare il flusso.
- **Destinatario dal listino**: ho scelto l'ufficio commerciale. Non c'è un indirizzo scritto nel flusso. Il 26/11 il cliente ha detto che per l'avviso del 90% non serve un indirizzo, perché deve comparire sullo schermo dello staff: l'email è un avviso in più, nostro.
- **Il giorno è oggi in ora italiana.**<!-- solo team --> Ho tolto la variabile d'ambiente del giorno, che valeva sempre 20/12/2025 e in fiera avrebbe fatto leggere le presenze di un anno prima.<!-- fine solo team --> Per le prove c'è `giornoDiProva`. La soglia resta un parametro, come chiede la task.
- **Il 404 non è un errore.** Un giorno senza letture (per esempio la mattina, prima del primo ingresso) fa finire il flusso «riuscito» e senza avvisi. Gli altri errori restano «non riuscito».
- **L'origine delle letture è una variabile di prova** (`origineDiProva`, vuota = `reale`): prima il flusso passava `reale` fisso e non avrebbe mai visto il simulatore. Per provare l'allerta con il simulatore (M8 - T7) si imposta `simulatore`, insieme al giorno.
- **Testo in italiano** con padiglione, presenze, capienza, percentuale, soglia e giorno.

## Cosa resta aperto

1. **Esportazione in Git.** Il flusso e la tabella Dataverse dello stato non sono ancora in `power-platform/`: li esporta Andrea Comin in M9 - T2.
<!-- solo team -->
2. **Variabili d'ambiente nella soluzione.** Tolte il 29/11: ho cancellato le cinque che il flusso non usa più (le tre capienze, il giorno e il destinatario, che aveva come valore predefinito un indirizzo personale). Resta solo quella della soglia.
<!-- fine solo team -->
3. **Account di invio.** Oggi l'invio usa la connessione Outlook di chi ha creato il flusso. Serve un account di servizio, deciso dal team.
4. **Quando accenderlo.** Spento fuori dalle prove e dai giorni dell'evento (18–20/12/2026): va deciso chi lo accende e lo spegne ogni giorno.
5. **Prova in tempo reale** con il simulatore: M8 - T7. Il flusso ora sa leggere il simulatore (`origineDiProva` = `simulatore`), ma non l'ho provato: non ci sono ancora letture del simulatore da leggere.
6. **Utente delle chiamate.** `X-Utente-Email` è un valore fisso di prova: `leggiPresenze` vuole un amministratore o lo staff, e va scelto l'utente definitivo.
7. **Cosa dipende da C2.** Capienze (ufficiali dal 26/11), soglia (il cliente ha accettato il 90% il 5/11 e il 26/11) e stima con permanenza media di 4 ore (regolabile). Se il cliente cambia una di queste regole, il flusso non va toccato: si cambiano nel database e nei parametri.
