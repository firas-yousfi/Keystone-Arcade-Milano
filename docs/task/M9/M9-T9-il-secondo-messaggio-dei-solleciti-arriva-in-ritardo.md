# M9 - T9 — Verifica ritardo invio secondo messaggio (`Scadenze e solleciti`)

- **Autore:** Babacar Sy
- **Data verifica:** 06/12/2026 (analisi log cronologia Power Automate e intestazioni SMTP dei messaggi `[PROVA]` del 30/11/2026)
- **Flusso analizzato:** `Scadenze e solleciti` (ambiente `ARCADE-dev`)
- **Problemi collegati:** **P6** (mittente legato a connessione personale `@edu-its.it` con `SPF SOFTFAIL` / `DMARC FAIL`) e **P7** (ritardo di ~15 minuti sul recapito del secondo messaggio)

---

## 1. Obiettivo della verifica

Stabilire con certezza se il ritardo di circa 15 minuti osservato sul recapito del secondo messaggio nelle prove di M8 sia causato:
1. da un blocco o rallentamento interno al ciclo *Per ogni contratto* di **Power Automate**, oppure
2. dal **server di posta / ricezione (SMTP)** a valle dell'invio da parte del flusso.

---

## 2. Metodologia e dati raccolti

Sono state analizzate **3 esecuzioni** del flusso `Scadenze e solleciti` in modalità prova (`inProva = true`, destinatario di test `keystone.milano111@gmail.com`) relative ai due contratti dimostrativi (`C2026-9004` e `C2026-9005`), confrontando:
- la durata complessiva dell'esecuzione nella cronologia di Power Automate;
- le intestazioni tecniche (`Mostra originale` su Gmail: timestamp di creazione su Microsoft Exchange `eurprd04.prod.outlook.com`, timestamp di ricezione `Received:` su Google SMTP e stato di autenticazione `SPF` / `DMARC`).

### Tabella riepilogativa delle 3 prove (6 messaggi totali)

| Prova | Messaggio | Tipo avviso | Contratto | Creato su Exchange (ora IT) | Ricevuto su Gmail (ora IT) | Ritardo di consegna | Stato SPF / DMARC |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Prova 1** (21:46) | Msg 1 | Promemoria di pagamento | `C2026-9005` | 21:46:55 | 21:46:59 | **4 secondi** | `SPF: SOFTFAIL` / `DMARC: FAIL` |
| **Prova 1** (21:46) | Msg 2 | Promemoria di pagamento | `C2026-9004` | 21:46:51 | 22:01:50 | **899 secondi (~15 min)** | `SPF: SOFTFAIL` / `DMARC: FAIL` |
| **Prova 2** (22:09) | Msg 1 | Sollecito di pagamento | `C2026-9005` | 22:09:51 | 22:09:55 | **4 secondi** | `SPF: SOFTFAIL` / `DMARC: FAIL` |
| **Prova 2** (22:09) | Msg 2 | Sollecito di pagamento | `C2026-9004` | 22:09:51 | 22:25:22 | **931 secondi (~15 min 31 s)** | `SPF: SOFTFAIL` / `DMARC: FAIL` |
| **Prova 3** (22:29) | Msg 1 | Passaggio amministrazione | `C2026-9004` | 22:29:11 | 22:29:14 | **3 secondi** | `SPF: SOFTFAIL` / `DMARC: FAIL` |
| **Prova 3** (22:29) | Msg 2 | Passaggio amministrazione | `C2026-9005` | 22:29:10 | 22:29:14 | **4 secondi** | `SPF: SOFTFAIL` / `DMARC: FAIL` |

---

## 3. Analisi tecnica dei risultati

1. **Power Automate non introduce alcun ritardo:**
   - Tutte le esecuzioni nella cronologia completano l'intero flusso in **1–4 secondi** (`Riuscito`).
   - Dalle intestazioni `Date:` di Exchange risulta che i due messaggi di ciascuna prova vengono presi in carico dal server SMTP nello **stesso secondo** (es. `22:09:51` per entrambi i messaggi nella Prova 2; `22:29:10` e `22:29:11` nella Prova 3).
2. **Causa reale del ritardo (~15 minuti) sul secondo messaggio (collegamento diretto P6 -> P7):**
   - Il connettore *Office 365 Outlook* del flusso utilizza l'account personale `babacar.sy@edu-its.it` (**P6**). I messaggi spediti da Exchange verso Gmail risultano sistematicamente non allineati (`SPF: SOFTFAIL`, `DMARC: 'FAIL'`).
   - Quando due email ravvicinate con lo stesso mittente non autenticato e struttura simile raggiungono lo stesso server destinatario (`keystone.milano111@gmail.com`) nello stesso secondo, il server ricevente applica un **greylisting / throttling temporaneo** sul secondo invio, differendone l'accettazione di circa **15 minuti** (`899 s` nella Prova 1, `931 s` nella Prova 2).
   - Nella Prova 3, inviata 20 minuti dopo sullo stesso canale ormai già riconosciuto temporaneamente dal ricevente, entrambi i messaggi sono stati consegnati in **3–4 secondi**.

---

## 4. Stato finale e pulizia ambiente

- Parametro `giornoDiProva` ripristinato a valore vuoto (`""`) e salvato nel flusso `Scadenze e solleciti`.
- Flusso `Scadenze e solleciti` disattivato (`Stato: No`) al termine delle verifiche per evitare esecuzioni pianificate non richieste.
- **Raccomandazione per la messa in produzione:** sostituire la connessione personale *Office 365 Outlook* con una casella condivisa istituzionale dotata di record SPF/DKIM/DMARC allineati (risoluzione di **P6**), eliminando così alla radice anche i differimenti da *greylisting* (**P7**).
