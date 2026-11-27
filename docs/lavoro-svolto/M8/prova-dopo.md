# M8 - T8 · Prova «dopo» (prima parte, 27/11/2026)

Autore: Alessio Bonina (BID) · scritta il 27/11/2026 (entro 2/12) · ramo `m8-t8-prova-dopo`

**Stato: non finita.** I passi 4 e 5 non si possono fare finché le app e i flussi non sono riattivati. Questo documento dice cosa ho provato, cosa no e perché; si aggiorna quando i passi 4 e 5 sono fatti.

## Cosa ho fatto

- Rilanciato `npm run demo` sul database di Azure (27/11), dopo la PR #236 di Andrea Comin (V020 e V021 applicate e API ripubblicata: le due migrazioni le ho trovate su Azure; dell'API ho provato solo login e visite). Il comando è lo stesso della prova del 23/11, con la versione di `main` del 26/11.
- Creato l'utente del portale per l'espositore di `P1-A12` (ESP025), con un indirizzo del team e non con quello dell'anagrafica.
- Controllato su Azure V018, V019, V020 e V021 (oggetti presenti) e i totali dei KPI dopo V020 e V021.
- Provato i passi 2 e 3 della task come sotto.

## I passi, con atteso e ottenuto

| Passo | Atteso | Ottenuto | Stato |
|---|---|---|---|
| 1. Ramo | `m8-t8-prova-dopo` da `origin/main` | creato | fatto |
| 2. Portale di `P1-A12` | 1.005 visite, 268, 412 e 325 | Sull'API vera di Azure, `GET /api/espositori/me/visite` con l'utente del portale: `totale` 1.005; per giorno 268 (19/12/2025), 412 (20/12) e 325 (21/12); ora di punta il 20/12 alle 12:00 con 90 visite. L'accesso dalla pagina `accedi.html` è riuscito; i numeri visti a video non li ho annotati | fatto sull'API; la pagina l'ho aperta, ma non ho il confronto dei numeri a video |
| 3. Report Power BI, rinnovi | 70 su 88; 18 persi per 131.210 €; 40 nuovi per 195.684 € | Sulla vista `kpi.rinnovi` di Azure, per il 2025: `tornato` 70, `perso` 18 per 131.210,00 €, `nuovo` 40 per 195.684,45 €; 70 + 18 = 88 contratti del 2024 | fatto sulla vista; il report a video non l'ho aperto (serve Power BI Desktop e la password di `ruolo_analisi`) |
| 4. Preventivo di rinnovo dall'app | un preventivo di rinnovo creato | non fatto | **bloccato**: nella PR #236 Andrea Comin scrive che la riattivazione delle app e dei flussi resta subordinata all'aggiornamento delle chiamate per passare `X-Utente-Email` |
| 5. Campagna di rinnovo | messaggi ai due indirizzi del team | non fatto | **bloccato**, stesso motivo |
| 6 e 7. Documento e pull request | questo documento e la PR | fatti | fatto |

## Altri controlli di Azure (voci «Da fare per prima»)

- **V018** (27/11): `kpi.saturazione` contiene `firmato` (vero). Per il 2026 `stand_venduti` dà 3 nel totale (P1 3, P2 0, P3 0). La task scriveva 2; il terzo è il contratto firmato `C2026-9004`, che non è uno dei miei due demo (`C2026-9001` e `C2026-9002`). I contratti «da firmare» (`C2026-0002`, `C2026-0003`, `C2026-9006`) e quelli annullati non entrano nel conteggio: la versione vecchia li avrebbe contati. Quindi V018 è applicata.
- **V019** (25/11): applicata, `docs/lavoro-svolto/M8/v019-kpi-solo-letture-reali.md`.
- **Dopo V020 e V021** (27/11): presenze 45.670 (2024) e 54.619 (2025), visitatori unici 41.434 e 49.441, e il filtro `reale` è ancora nelle due viste. V021 controllata il 27/11: su `commerciale.contratto` ci sono `aliquota_iva`, `disdetto_il` e `dovuto_disdetta_eur`, e esiste la tabella `commerciale.destinatario`. V020 controllata lo stesso giorno: c'è la regola `Q-CON-05` (quarantena), la vista `kpi.costo_per_contatto` e il commento nuovo di `pulito.contatto`. Non ho controllato i valori delle righe.

## Cosa ho deciso

- Alle due utenze `demo.commerciale` e `demo.approvatore`, che esistevano senza password, ho messo la stessa password degli altri utenti di prova con un `UPDATE` sul solo campo vuoto. Lo script demo non lo fa per gli utenti già presenti (vedi «Cosa resta aperto»).
- Per l'utente del portale ho usato lo stesso metodo dei demo (Cloud Shell, connessione cifrata, impronta `bcrypt` calcolata in Node perché `pgcrypto` non è consentita su Azure) e la stessa password. L'indirizzo è del team e non è scritto qui.

## Come l'ho provato

- Login web sull'API vera di Azure per tutti e sei gli utenti di prova: `200`. Il corpo del login è un modulo (`email` e `password` come campi), non un JSON.
- Visite dell'espositore: una richiesta autenticata a `GET /api/espositori/me/visite` con la sessione dell'utente del portale.
- Rinnovi, V018 e KPI: interrogazioni SQL da Cloud Shell sulle viste `kpi`, con l'utente amministratore. La task chiede `ruolo_analisi`: non ne conosco la password, ma le viste sono le stesse.

## Cosa resta aperto

1. **Passi 4 e 5**: da fare quando app e flussi sono riattivati con `X-Utente-Email` (Andrea Comin).
2. **Report a video**: aprire `power-bi/arcade-direzione.pbix`, premere «Aggiorna» (nel messaggio di Andrea Comin il refresh di Power BI risulta ancora da fare) e controllare 70 su 88, 18 persi e 40 nuovi.
3. **Lo script demo non mette la password agli utenti che esistono già** (`ON CONFLICT DO NOTHING`): `demo.commerciale` e `demo.approvatore` erano senza password dal 23/11 e ho dovuto metterla a mano. Una correzione possibile è aggiornare la password solo quando è vuota. Non l'ho fatta: è una modifica allo script, da decidere.
4. **Contratti 2026 che non sono dei demo** (`C2026-0002`, `C2026-0003`, `C2026-9003`, `C2026-9004`, `C2026-9005`, `C2026-9006`): non so chi li ha creati. Cambiano i numeri 2026 (per esempio 3 stand venduti invece di 2). Secondo il report di M6 - T4 i contratti di prova di M4 - T4 e M5 vanno tolti entro l'1/12. Non li ho toccati.
5. **`bash api/arcade/prova.sh`**: non lanciato (non ho Java e Maven nel mio ambiente); vale anche per la V019.
6. **Password dei demo**: va passata a chi deve usarla, a voce o in un messaggio privato, mai nel repository.
