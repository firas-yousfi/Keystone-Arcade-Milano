# M5-T2 · Flusso Power Automate: Scadenze e solleciti

## Cosa fa

Ogni mattina il flusso controlla le rate di acconto e saldo dei contratti **2026** non ancora pagate e manda il messaggio giusto:

| Quando scade la rata | Messaggio | A chi |
|---|---|---|
| fra 7 giorni | promemoria | referente dell'espositore, copia all'ufficio commerciale |
| ieri (1 giorno fa) | sollecito | referente dell'espositore, copia all'ufficio commerciale |
| 16 giorni fa (1 + altri 15) | la pratica passa all'amministrazione | amministrazione, copia all'ufficio commerciale |
| già pagata | niente | |

Se acconto e saldo scadono lo stesso giorno (succede a chi firma tardi: risposta C8 del cliente) parte **un solo messaggio** che li elenca tutti e due.

## Dove sta

- **Ambiente e soluzione:** `ARCADE-dev`, soluzione `ARCADE`.
- **Flusso:** `Scadenze e solleciti`, uno solo, a ricorrenza giornaliera alle 8:30 ora italiana (circa 30 esecuzioni al mese).
- **Dati:** contratti dell'edizione 2026 letti con `elencoContratti`, destinatari letti con `leggiListino`, entrambi con `X-Utente-Email` (connector 1.3.0).

## Come funziona

```mermaid
flowchart TD
    A[Ogni giorno alle 8:30] --> B[Calcola oggi, +7 giorni, -1 giorno, -16 giorni]
    B --> C[Legge il listino: destinatari]
    C --> D[Elenca i contratti 2026]
    D --> E{Indirizzi presenti?}
    E -- no --> Z[Nessun messaggio, il flusso finisce non riuscito con il motivo]
    E -- sì --> F[Tiene i contratti firmati e con acconto pagato]
    F --> G[Per ogni contratto]
    G --> H[Rate non pagate con scadenza fra 7 giorni]
    H -->|ce ne sono| H1[Un promemoria con l'elenco delle rate]
    G --> I[Rate non pagate con scadenza ieri]
    I -->|ce ne sono| I1[Un sollecito con l'elenco delle rate]
    G --> J[Rate non pagate con scadenza 16 giorni fa]
    J -->|ce ne sono| J1[Un messaggio all'amministrazione con l'elenco delle rate]
```

Passi in parole:

1. Il flusso calcola le tre date partendo da oggi **in ora italiana**.
2. Legge il listino per avere gli indirizzi di amministrazione e ufficio commerciale e legge i contratti dell'edizione 2026 (non filtra per stato nella chiamata).
3. Tiene i contratti `firmato` e `acconto pagato`: chi ha pagato l'acconto deve ancora ricevere i messaggi del saldo.
4. Per ogni contratto cerca le rate con `pagato_il` vuoto e `scadenza` uguale a una delle tre date. Per ogni data manda al massimo un messaggio, con l'elenco di tutte le rate di quel giorno.
5. Se mancano gli indirizzi dei destinatari non manda niente e finisce «non riuscito» con il motivo scritto.

## Testi dei messaggi

Tutti in italiano, brevi, con contratto, stand e rate (tipo, importo previsto se registrato, scadenza).

**Promemoria** · oggetto «[ARCADE 2026] Promemoria di pagamento, contratto *codice*»

> Gentile *ragione sociale*, vi ricordiamo che per il contratto *codice* (stand *stand*) fra 7 giorni scade il termine di pagamento per: *elenco delle rate*. Cordiali saluti, Ufficio commerciale ARCADE Milano

**Sollecito** · oggetto «[ARCADE 2026] Sollecito di pagamento, contratto *codice*»

> Gentile *ragione sociale*, per il contratto *codice* (stand *stand*) ieri è scaduto il termine di pagamento per: *elenco delle rate*. Se il pagamento è già stato fatto, vi chiediamo di ignorare questo messaggio. Cordiali saluti, Ufficio commerciale ARCADE Milano

**Passaggio all'amministrazione** · oggetto «[ARCADE 2026] Pratica da seguire: pagamento scaduto da 16 giorni, contratto *codice*»

> Il contratto *codice* (stand *stand*) dell'espositore *ragione sociale* ha pagamenti scaduti da 16 giorni e non incassati: *elenco delle rate*. Il promemoria e il sollecito sono già stati mandati. La pratica passa all'amministrazione. Ufficio commerciale ARCADE Milano

Ogni rata dell'elenco è scritta così: «acconto: € 2.907,00, scadenza 12/12/2026».

## Destinatari

Gli indirizzi non sono scritti nel flusso:

- **amministrazione** e **ufficio commerciale** si leggono da «Legge il listino» (campo `destinatari`, scritto dall'amministrazione nella pagina Gestione);
- **referente** dell'espositore: `espositore.email_referente` del contratto.

Il flusso ha un interruttore **`inProva`** (acceso nella soluzione di prova):

| | In prova (`inProva` acceso) | In produzione (`inProva` spento) |
|---|---|---|
| Promemoria e sollecito | all'ufficio commerciale, oggetto con «[PROVA]» | al referente, copia all'ufficio commerciale |
| Passaggio all'amministrazione | all'amministrazione, copia all'ufficio commerciale | uguale |

In prova non si scrive mai agli indirizzi dell'anagrafica.

## Azioni, licenze e limiti

| Cosa | Classificazione | Come l'ho verificato |
|---|---|---|
| Connector `ARCADE Milano` (custom) | **Premium** | pagina Microsoft «Limits of automated, scheduled, and instant flows»: serve una licenza premium o di prova per far girare un flusso con un connector personalizzato |
| Office 365 Outlook (invio messaggio) | **Standard** | pagina Microsoft del connector Office 365 Outlook |
| Ricorrenza, Componi, Seleziona, Filtra matrice, Variabili, Condizione, Per ogni | azioni integrate | **non verificate una per una** sulla documentazione; non cambiano la licenza, perché il flusso è già premium per il connector |

**Esecuzioni al mese.** Questo flusso: 1 al giorno, circa **30** (31 a dicembre). Con le altre task: «Approvazione sconti» 1–2 al mese in esercizio (circa 12 preventivi oltre il 10% l'anno), «Campagna di rinnovo» manuale (1–2 al mese), «Allerta soglia padiglione» (M5-T4) 360 nei tre giorni della fiera (`allerta-soglia.md`). La somma è sotto 40 in un mese normale e circa 395 nel mese della fiera, prove escluse. Il limite è di **750 esecuzioni di flusso al mese**: è quello che Microsoft dà per l'ambiente Developer (pagina «About the Power Apps Developer Plan», consultata il 28/11) ed è il numero dell'analisi §5.1. Le 10.000 richieste ogni 24 ore della pagina «Limits of automated, scheduled, and instant flows» sono un altro limite, che vale in più.

## Come l'ho provato

Prove del 28/11 in `ARCADE-dev`, lanciando il flusso a mano. Il flusso ha una variabile `giornoDiProva` (vuota = oggi) che si imposta solo per le prove: così non servono contratti firmati con una data nel passato. Prova su `C2026-9004` (firmato il 27/11, acconto e saldo con scadenza il 12/12/2026). Alla fine ho rimesso la variabile vuota.

| Giorno di prova | Caso | Esito |
|---|---|---|
| 5/12 | rate con scadenza fra 7 giorni | un solo promemoria con acconto e saldo, a una casella del team; gli altri due rami saltati |
| 13/12 | scadute da 1 giorno | solo il sollecito |
| 28/12 | scadute da 16 giorni | solo il messaggio all'amministrazione, con copia all'ufficio commerciale |
| 5/12, acconto pagato | già pagato | un promemoria con la sola rata del saldo |
| 5/12, acconto e saldo pagati | già pagato | nessun messaggio |
| oggi | listino senza indirizzi<!-- solo team --> (prima versione)<!-- fine solo team --> | il flusso si ferma con il motivo e non manda niente |

I contratti `C2026-9001` e `C2026-9002` non hanno rate di pagamento e non generano messaggi. Il flusso chiede all'API solo l'edizione 2026: nell'esecuzione del 28/11 tutti i contratti restituiti erano del 2026, nessuno del 2024 o del 2025.

**Non provato direttamente:** un contratto 2025 con una rata scaduta (non l'ho creato; il filtro è sull'edizione nella chiamata); l'invio al referente vero in produzione (in prova non si scrive agli indirizzi dell'anagrafica).

## Cosa ho deciso

- **Un messaggio per contratto e per data**, con l'elenco delle rate: acconto e saldo insieme non fanno due messaggi.
- **Niente filtro per stato nella chiamata:** il flusso tiene `firmato` e `acconto pagato` perché dopo il primo pagamento il contratto cambia stato e il saldo deve ancora arrivare. Non sono trattati i contratti `saldato`, `annullato`, `disdetto`, `da firmare`.
- **Date in ora italiana** (alle 8:30 non cambia, ma tra mezzanotte e l'una il giorno sarebbe quello prima).
- **Passaggio all'amministrazione dopo 16 giorni** dalla scadenza (1 + altri 15), come ha deciso il cliente il 5/11.
- **Solo l'edizione 2026:** i crediti aperti delle edizioni passate li vede l'amministrazione e non generano solleciti (risposta del cliente del 26/11).
- **Gli indirizzi stanno in Gestione**, non nel flusso. Il flusso si ferma se mancano.

## Cosa resta aperto

1. **Esportazione in Git.** Il flusso è nell'ambiente e non ancora in `power-platform/`: lo esporta Andrea Comin in M9 - T2.
2. **Account che manda i messaggi.** Oggi l'invio usa la connessione Outlook di chi ha creato il flusso. Serve un account di servizio, deciso dal team.
3. **Stato finale del flusso.** È spento fuori dalle prove: va deciso quando accenderlo (per la demo del 4/12) e quando spegnere `inProva`.
4. **Produzione.** Con `inProva` spento i messaggi vanno ai referenti veri: va provato con i referenti dei due espositori demo, senza scrivere all'anagrafica.
5. **Utente delle chiamate.** `X-Utente-Email` è un valore fisso di prova (utente commerciale demo): va scelto l'utente definitivo.
<!-- solo team -->
6. **Contratto di prova** `C2026-9004` (con acconto e saldo pagati): da togliere con gli altri entro l'1/12.
<!-- fine solo team -->
7. **Edizione 2025:** provato solo per costruzione (vedi sopra).
8. **Cosa dipende da C8.** I tempi dei solleciti (promemoria a 7 giorni, sollecito il giorno dopo, passaggio dopo altri 15) e il messaggio unico per acconto e saldo insieme sono la risposta del cliente del 5/11.
