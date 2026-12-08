# Rotazione di password e chiavi (7/12/2026)

**Chi:** Andrea Asselle (BAD), con il sì di Firas per Azure. È il passo 5 di M9 - T2 (Andrea Comin), fatto da Andrea Asselle perché Firas l'ha chiesto così.
**Nessun valore è scritto in questo documento, nel repository o in una chat.** I valori nuovi li ha ricevuti Firas in privato e li gira lui a chi serve.

## Cosa è cambiato

| Cosa | Dove | Esito |
|---|---|---|
| `ARCADE_CHIAVE_API` | impostazioni dell'App Service `arcade-keystone-vera` | cambiata; l'API accetta la nuova (`200` su `/api/io`) e rifiuta la vecchia (`401`) |
| `ARCADE_CHIAVE_VARCHI` | stesso posto | cambiata; il server ha i valori nuovi (confrontati senza stamparli) |
| password di `ruolo_analisi` | database `arcade` | cambiata; l'accesso con la nuova funziona e `kpi.saturazione` dà 16 righe |
| password di `arcade_admin` | database `arcade` | cambiata dal portale di Azure; l'accesso con la nuova funziona |
| chiave nella connessione dell'app | connessioni «ARCADE Milano», «ARCADE Vera» e «Arcade flusso» (di Andrea Asselle) | aggiornata in «Modifica»; l'app carica stand e contatori |
| password degli utenti di Gestione | pagina Gestione, pulsante «Nuova password» | cambiate per `demo.staff`, `demo.approvatore`, `demo.commerciale`, `demo.espositore1`, `demo.espositore2`, «Prova portale P1-A12» e `demo.amministrazione` |

**Non toccati, di proposito:** gli utenti «Amministratore di prova» e «Commerciale di prova», che non hanno una password per il web (entrano dal connector con la chiave e l'email: dare loro una password avrebbe creato una credenziale nuova), e `ARCADE_DB_PASSWORD` (la password di `ruolo_api`, che l'API usa per il database): non era nella lista di Firas.

## Come l'ho provato

- **Come sono stati generati i valori.** Nel PowerShell dell'operatore, con byte casuali del sistema, 40 caratteri alfanumerici. Si copiano dagli appunti e non si stampano; compaiono una sola volta quando vanno passati a Firas.
- **Chiavi.** `az webapp config appsettings set` con `-o none`, perché senza quell'opzione il comando stampa tutte le impostazioni, valori compresi. Poi il confronto del valore sul server con quello generato (`True True`) e due chiamate a `/api/io`, con la chiave nuova e con la vecchia (`200` e `401`).
- **`ruolo_analisi`.** Da Cloud Shell come `arcade_admin`, `\password ruolo_analisi`. Poi un accesso nuovo come `ruolo_analisi`: `SELECT current_user` e `SELECT count(*) FROM kpi.saturazione` (16).
- **`arcade_admin`.** Vedi «Cosa è andato storto». Alla fine un accesso nuovo come `arcade_admin` con `SELECT current_user`.
- **Connessioni.** In make.powerapps.com, pagina «Connessioni» dell'ambiente `ARCADE-dev`, menu della connessione, «Modifica», chiave nuova. La prima prova, dopo aver aggiornato solo «ARCADE Milano», ha dato `Non autenticato: manca la chiave o l'utente` nell'app; dopo aver aggiornato anche le altre due e riaperto Studio, la Planimetria mostra gli stand e i contatori.
- **Gestione.** «Nuova password» genera una password temporanea (16 caratteri), che si vede una sola volta in un riquadro in fondo alla pagina; chi entra deve sceglierne una sua al primo accesso (almeno 10 caratteri). `demo.approvatore` è entrato e ne ha scelta una sua; per `demo.amministrazione` la pagina non permette di cambiare la propria password, quindi si è fatto da `demo.approvatore`.

## Cosa è andato storto

- **`arcade_admin` è rimasta bloccata.** Dopo `\password arcade_admin` né la password nuova né la vecchia entravano più. Il comando `az postgres flexible-server update --admin-password` ha risposto «The location is restricted from performing this operation» (regola dell'abbonamento «Azure for Students»). Ha funzionato «Reset password» nella pagina Overview del server, dal portale di Azure. Non so dire con certezza la causa del blocco: sospetto una password diversa da quella voluta incollata dagli appunti. Per la prossima rotazione: per `arcade_admin` usare direttamente il portale, e nel client controllare gli appunti prima di incollare.
- **`\c` con lo stesso utente non chiede la password:** riusa quella della connessione aperta, quindi dopo un cambio dà «password authentication failed» anche se il cambio è riuscito. La prova va fatta con un `psql` nuovo.
- **Windows PowerShell 5.1** non ha `RandomNumberGenerator.Fill`: si usa `Create()` e `GetBytes`.
- **Quattro copie della chiave dell'API.** Ci sono quattro connessioni al connector: tre di Andrea Asselle e «ARCADE Milano Connessione» di Babacar Sy, usata dai flussi. Ognuna ha la sua copia della chiave: dopo ogni rotazione vanno aggiornate tutte.

## Verifiche dell'8/12/2026

Dopo la rotazione sono state riprovate le parti che dipendono dai valori nuovi:

| Cosa | Chi | Esito |
|---|---|---|
| Connessione di Babacar Sy al connector e connessioni dei quattro flussi | Babacar Sy | chiave nuova inserita; nessuna connessione rossa; stato dei flussi invariato («Approvazione sconti» e «Campagna di rinnovo» accesi, «Scadenze e solleciti» e «Allerta soglia padiglione» spenti) |
| Le due connessioni «ARCADE Milano» di Andrea Comin | Andrea Comin | aggiornate; **prima** la planimetria era vuota, **dopo** mostra 132 stand: ogni persona ha le sue connessioni e vanno aggiornate tutte |
| Connector 1.3.0, cinque scritture | Babacar Sy | riuscite con la chiave nuova (`docs/lavoro-svolto/M3/connettore-prove.md`) |
| «Approvazione sconti» dall'app | Andrea Comin | riuscita: contratto `C2026-9004`, richiesta ricevuta, approvata per email con un commento, contratto «da firmare» con approvatore e commento salvati |
| «Campagna di rinnovo» | Babacar Sy | riuscita alle 12:40, `inProva` acceso, due inviti «[PROVA]» ai due espositori demo |
| Simulatore su Azure | Vincenzo Angellotti | chiave dei varchi e password di `arcade_admin` nuove: 68 letture accettate, 210 visite, poi `--azzera --non-locale` con gli stessi numeri; i dati reali non sono cambiati |
| Portale di `P1-A12` | Babacar Sy | password nuova; 1.005 visite (268 + 412 + 325) |
| Power BI | Andrea Asselle | dal suo PC, dopo «Aggiorna»: «Contratti 2026» 2 stand, 28 m², 0,6%; tutti gli indicatori 2024 e 2025 della pagina «Confronto» uguali a quelli attesi |
| Power BI dal PC di Andrea Comin | Andrea Comin | **non riuscito**: la porta 5432 del server non è raggiungibile da quel PC (il suo indirizzo non è tra le regole del firewall di Azure). Si prova sul PC della presentazione |

## Cosa resta aperto

1. **Utenti demo con password temporanea:** chi entra la prima volta deve scegliere la sua password. Quelli che servono alla presentazione dell'11/12 vanno fatti entrare una volta prima (decide Firas se lasciarle temporanee o metterle definitive). Vale anche per l'utente del portale di `P1-A12`.
2. **`db/.env` di chi ne ha uno con quelle password:** le password di `arcade_admin` e `ruolo_analisi` sono cambiate, i loro file vanno aggiornati a mano. Per gli script di `caricamento/` da un PC verso Azure servono anche `DB_HOST` e `DB_SSL=true`: senza, il server rifiuta la connessione (errore 28000, trovato l'8/12).
3. **`ARCADE_DB_PASSWORD`** (password di `ruolo_api`) non è stata cambiata: non era nella lista. Se la rotazione deve comprenderla, va cambiata sul database e nell'App Service insieme.
4. **I flussi spenti** («Scadenze e solleciti» e «Allerta soglia padiglione») non sono stati provati con la chiave nuova, perché non girano da soli: si provano quando si accendono per la fiera.
5. **Power BI sul PC della presentazione:** la guida di M9 - T19 per chi porta il PC dice come collegarsi (rete della sede, hotspot, piano B); il collegamento si prova su quel PC prima dell'11/12.
