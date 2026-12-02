# Le risposte del cliente del 26/11: correzioni e pagina Gestione

Lavoro di Firas Yousfi del 26/11/2026, con l'assistente AI. Non è una task di `README-STATO.md`: nasce dalle risposte
del cliente. Il perché delle scelte è in `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`.

## Cosa è stato fatto

**Correzioni**
- Costo per contatto: un indirizzo per espositore. Sul 2025 sono 1.684 contatti e **396,28 €** (erano 1.666 e
  400,56 €); i valori per stand non cambiano.
- Ingressi: un passaggio accettato con un codice non ancora in biglietteria conta subito. A fine giornata il
  caricatore della biglietteria completa i Family e mette in coda anomalie (`Q-ING-01`) quelli senza biglietto.
- Prelazione: l'API ora rifiuta (`409`) chi non aveva lo stand, fino alla scadenza. Prima lo lasciava vendere.
- Capienze, IVA e prelazione 2027 confermate; utenti di prova con `demo.amministrazione`.

**Pagina Gestione** (`/gestione.html`)
- Listino in CSV da scaricare e ricaricare; utenti e ruoli; aliquota IVA del contratto; disdetta; indirizzi dei
  messaggi automatici; date dell'edizione.
- Amministratore e commerciale entrano dal web con la password. La chiave del connector non apre la pagina; dopo 5
  password sbagliate l'email aspetta 15 minuti; chi viene disattivato perde subito la pagina e le operazioni di
  vendita.

**Contratto e database**
- Specifica 1.3.0, sempre 12 operazioni. Migrazioni `V020` e `V021`.

## Come è stato provato

| Prova | Esito |
|---|---|
| `bash api/arcade/prova.sh` | 378 test, 0 falliti (prima del lavoro erano 327) |
| `bash api/specifica/valida.sh` | specifica valida |
| Dati veri 2024–2025 caricati in un database usa e getta | presenze 45.670 e 54.619, visitatori 41.434 e 49.441, picco 19.243: invariati; costo per contatto 396,28 €, per visita 18,90 € |
| Prove dei caricatori (biglietteria, tornelli, visite, contatti, rapporto, demo) e `npm run completa:prova` | tutte riuscite |
| Prove SQL di `db/prove/` | riuscite |
| Difetti rimessi apposta (chiave del connector, blocco dei tentativi, voce del listino in uso, confine dei 90 giorni, saldo già pagato, stand disdetto, Family a fine giornata, sessione di un disattivato) | tutti visti dalle prove |
| Pagina Gestione nel browser, in locale, anche a 375 px | listino, utenti, IVA, disdetta, indirizzi e date funzionano |

La pagina non è stata provata in Firefox né sull'ambiente di Azure.

## Cosa è stato deciso strada facendo

- Un contratto disdetto registra ancora l'acconto, e il saldo solo se è dovuto tutto. Un'edizione già cominciata non
  si disdice.
- Finché il biglietto non è in elenco non è un Family: conta la prima lettura del giorno, il resto si sistema la sera.
- `db/prove/vincoli.sql` falliva già su `main` (inseriva una regola scritta da `V010`): ora usa codici di prova.
- Il rapporto di qualità (`docs/lavoro-svolto/M2/rapporto-qualita.md`) è stato rigenerato: cambiano il testo di
  `Q-TOR-06` e c'è la riga di `Q-CON-05`.

## Cosa resta aperto

**Aggiornamento del 2/12:** Azure (`V020`, `V021` e API ripubblicata il 27/11), app di vendita (stato «disdetto», IVA e connector 1.3.0) e flussi (destinatari dal listino) sono fatti (27–29/11, `prova-prima.md` e `prova-dopo.md`). Restano i due limiti in fondo; il report è in `riconciliazione-numeri.md`.

- **Azure:** l'API pubblicata il 26/11 non ha queste modifiche (`/gestione.html` risponde 404, controllato la sera del
  26/11): applicare `V020` e `V021` e poi pubblicarla di nuovo (in cima a M8 - T4); creare il primo amministratore con
  la password (`crea-utente.sh` lavora sul database locale: per Azure serve il passo nelle istruzioni di consegna).
- **App di vendita:** mostrare lo stato `disdetto` e l'IVA del contratto; connector alla 1.3.0.
- **Flussi:** leggere i destinatari da `GET /api/listino` invece di avere gli indirizzi scritti dentro.
- **Power BI:** aggiornare i dati (costo per contatto 396,28 €) e controllare la dicitura «stima».
- **Limiti:** il blocco dei tentativi sta in memoria e chi conosce l'email di un amministratore può tenerlo fuori 15
  minuti; un biglietto che si scopre del giorno sbagliato solo la sera non viene scartato.
