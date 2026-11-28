# M5-T3 · Flusso Power Automate: Campagna di rinnovo

## Cosa fa

Invita gli espositori del 2026 a rinnovare per il **2027**. Parte **solo a mano**, con una casella di conferma: se la conferma è «No» non legge e non manda niente.

L'invito dice l'edizione, lo stand che l'espositore ha oggi, se la prelazione è ancora valida e come rispondere. Chi ha già un contratto 2027 non viene invitato. Un espositore con più stand riceve un solo invito, che li elenca tutti.

## Dove sta e come si avvia

- **Ambiente e soluzione:** `ARCADE-dev`, soluzione `ARCADE`.
- **Flusso:** `Campagna di rinnovo`, a pulsante (nessuna ricorrenza: non parte da solo).
- **Dati che chiede chi lo lancia:**
  - `EdizioneRinnovo` (testo, `2027`): l'edizione da rinnovare. L'edizione dei contratti da cui si parte è quella prima (2026) ed è calcolata dal flusso.
  - `ConfermaInvio` (Sì/No): senza «Sì» non succede niente.
- **Dati letti:** `leggiListino` per l'edizione 2027 (scadenza della prelazione in `parametri_edizione.scadenza_prelazione` e indirizzi dei destinatari) ed `elencoContratti` per le due edizioni, entrambi con `X-Utente-Email` (connector 1.3.0).

## Come funziona

```mermaid
flowchart TD
    A[Pulsante: EdizioneRinnovo e ConfermaInvio] --> B{ConfermaInvio è Sì?}
    B -- no --> Z[Fine: non legge e non manda niente]
    B -- sì --> C[Legge il listino 2027: scadenza della prelazione e destinatari]
    C --> D[Elenca i contratti dell'edizione prima e di quella nuova]
    D --> E[Rinnovabili: contratti firmati, con acconto pagato o saldati, senza contratto nell'edizione nuova]
    E --> F[Un invito per espositore]
    F --> G{Indirizzo dell'ufficio commerciale presente?}
    G -- no --> Y[Nessun invito: il flusso finisce non riuscito con il motivo]
    G -- sì --> H[Invia l'invito, copia all'ufficio commerciale]
```

Passi in parole:

1. Se `ConfermaInvio` non è «Sì» il flusso finisce subito.
2. Con la conferma, legge il listino della nuova edizione e i contratti della precedente e della nuova.
3. Sono **rinnovabili** i contratti `firmato`, `acconto pagato` e `saldato` dell'edizione precedente il cui espositore **non** ha un contratto (né annullato né disdetto) nell'edizione nuova. «Esercitata» la prelazione vuol dire proprio avere già un contratto nell'edizione nuova.
4. Un invito per espositore, con l'elenco dei suoi stand.
5. Il testo della prelazione dipende dalla scadenza letta dal listino: «valida fino al …», «scaduta il …» oppure «non ancora fissata».
6. Se manca l'indirizzo dell'ufficio commerciale nel listino non parte nessun invito e il flusso finisce «non riuscito» con il motivo scritto.

## Testo dell'invito

Oggetto: «Invito a rinnovare per ARCADE Milano *edizione*»

> Gentile *ragione sociale*, vi invitiamo a rinnovare la partecipazione ad ARCADE Milano *edizione*. Stand *edizione precedente*: *stand*. *La prelazione sul vostro stand è valida fino al 31/03/2027.* Per confermare il rinnovo e mantenere lo stand, rispondete a questa email o contattate l'ufficio commerciale entro la scadenza indicata. Cordiali saluti, Ufficio commerciale ARCADE Milano

In prova l'oggetto comincia con «[PROVA]».

## Destinatari

Gli indirizzi non sono scritti nel flusso:

- **referente** dell'espositore: `espositore.email_referente` del contratto;
- **copia**: l'ufficio commerciale, letto dal listino (`destinatari`, scritto nella pagina Gestione).

Il flusso ha un interruttore **`inProva`**, acceso nella soluzione di prova. Con `inProva` acceso invita **solo i due espositori demo** (`ESP9001` e `ESP9002`, i cui referenti sono due caselle del team): così in prova non si scrive mai agli indirizzi dell'anagrafica. Spento, invita tutti i rinnovabili.

## Azioni, licenze e limiti

| Cosa | Classificazione | Come l'ho verificato |
|---|---|---|
| Connector `ARCADE Milano` (custom) | **Premium** | pagina Microsoft «Limits of automated, scheduled, and instant flows»: serve una licenza premium o di prova per un flusso con un connector personalizzato |
| Office 365 Outlook (invio messaggio) | **Standard** | pagina Microsoft del connector Office 365 Outlook |
| Pulsante, Componi, Seleziona, Filtra matrice, Variabili, Condizione, Per ogni | azioni integrate | **non verificate una per una** sulla documentazione; non cambiano la licenza, perché il flusso è già premium per il connector |

**Esecuzioni al mese.** Il flusso è manuale: 1 o 2 lanci al mese per una campagna (per esempio il lancio e un secondo giro), più le prove (nel mese delle prove circa 5). Con le altre task la somma è sotto 40 in un mese normale e circa 395 nel mese della fiera (360 sono di «Allerta soglia padiglione», `allerta-soglia.md`), prove escluse. Il limite è di **750 esecuzioni di flusso al mese**: è quello che Microsoft dà per l'ambiente Developer (pagina «About the Power Apps Developer Plan», consultata il 28/11) ed è il numero dell'analisi §5.1. Le 10.000 richieste ogni 24 ore della pagina «Limits of automated, scheduled, and instant flows» sono un altro limite, che vale in più.

## Come l'ho provato

Prove in `ARCADE-dev`, lanciando il flusso dal pulsante con `2027`:

| Quando | Caso | Esito |
|---|---|---|
| 27/11, ore 18:10 | **senza conferma** (`ConfermaInvio` = No) | esecuzione riuscita in meno di un secondo: tutte le azioni di lettura e di invio saltate, nessun messaggio |
| 27/11, ore 18:12 | **con conferma**, listino senza indirizzi<!-- solo team --> (versione precedente)<!-- fine solo team --> | letti il listino 2027 («prelazione valida fino al 31/03/2027») e i contratti; trovati 3 espositori rinnovabili; il flusso si ferma con «indirizzo mancante» e non manda nessun invito |
| 28/11, ore 19:41 | **con conferma**, listino con gli indirizzi | un invito a `ESP9001` (Demo Uno, stand `P1-Z91`), con la copia all'ufficio commerciale e la prelazione «valida fino al 31/03/2027» |

Nell'esecuzione delle 19:41 i rinnovabili erano `ESP9001` e `ESP004`. In prova si invitano solo i demo, quindi `ESP004` non è stato invitato (e non ha ricevuto niente). `ESP9002` (Demo Due) è stato **escluso perché ha già un contratto 2027**, creato nelle prove di un'altra task: è la prova che la regola «chi ha già rinnovato non viene invitato» funziona.

**Non dimostrato:** gli inviti a *due* indirizzi di prova (il «Fatto quando» della task li chiede): ne è partito uno, perché il secondo espositore demo era già stato rinnovato. Non provato nemmeno l'invio ai referenti veri in produzione (in prova non si scrive agli indirizzi dell'anagrafica).

## Cosa ho deciso

- **Un invito per espositore**, con l'elenco dei suoi stand, e non uno per contratto.
- **Rinnovabili** = contratti firmati dell'edizione precedente, compresi quelli con acconto pagato o saldati (l'API ricava questi stati dai pagamenti)<!-- solo team -->: erano esclusi dalla versione precedente, che filtrava solo `firmato`<!-- fine solo team -->.
- **Non si invita** chi ha già un contratto, non annullato né disdetto, nell'edizione nuova.
- **Edizione precedente calcolata** (edizione − 1), non scritta nel flusso.
- **La scadenza della prelazione si legge dal listino** dell'edizione nuova e il testo dice se è valida o scaduta. Non cambio la regola della prelazione: è quella del cliente (5/11).
- **Conferma obbligatoria** per ogni lancio.

## Cosa resta aperto

1. **Esportazione in Git.** Il flusso non è ancora in `power-platform/`: lo esporta Andrea Comin in M9 - T2.
2. **Due inviti di prova.** Ne è partito uno perché `ESP9002` ha già un contratto 2027. Si può rifare con due inviti se quel contratto di prova viene annullato.
3. **Account che manda gli inviti.** Oggi l'invio usa la connessione Outlook di chi ha creato il flusso, e le risposte all'invito («rispondete a questa email») arrivano alla casella di quell'account. Serve un account di servizio o un indirizzo di risposta dell'ufficio commerciale, deciso dal team.
4. **Produzione.** Con `inProva` spento gli inviti vanno ai referenti veri: l'interruttore e gli ID demo scritti nel flusso vanno tolti dopo la prova finale.
5. **Utente delle chiamate.** `X-Utente-Email` è un valore fisso di prova (utente commerciale demo): va scelto l'utente definitivo.
6. **Cosa dipende da C6.** L'edizione da rinnovare (2027), gli espositori 2026 come destinatari e la scadenza della prelazione come parametro vengono dalla risposta del cliente del 5/11. La data, **31/03/2027, l'ha confermata il cliente il 26/11**: fino ad allora lo stand lo riconferma solo chi lo aveva. Se il cliente cambiasse una di queste regole, il flusso va riletto.
