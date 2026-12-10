# M9 · Dopo la consegna: riepilogo

Autore: Firas Yousfi (team Keystone) · 10/12/2026 · task M9 - T4

L'11/12 consegniamo il sistema funzionante; dopo lo valuta e decide Factory Studios. Il pacchetto è il repository: soluzione Power Platform, API, database, caricamenti, simulatore e report Power BI (`trasloco.md`). API e database stanno nell'abbonamento Azure for Students di Albert Buche Spinu; dopo la consegna li paga e li gestisce il cliente. **Dal 15/12 app e flussi dell'ambiente Developer non sono raggiungibili.** Dove un capitolo dice altro, vale questa pagina.

**Fatto**

- **Sistema:** app e flusso corretti, contratti di prova tolti, report aggiornato, numeri confrontati, chiavi e password cambiate (non quella dell'API verso il database), isolamento e minori controllati, README aggiornato, presentazione preparata.
- **Sito e app:** affollamento sulla pagina pubblica e nell'app, grafica nuova delle pagine interne, collegamento all'app commerciale, rifinitura (M9 - T31) e disegni di sfondo (M9 - T32). Questa versione è online dal 10/12 alle 16:25; 405 prove automatiche, nessuna fallita.
- **Non fatte:** M9 - T3, scartata il 2/12; M9 - T10, scartata il 7/12.

**Numeri, 2024 e 2025:** visitatori unici 41.434 e 49.441; presenze 45.670 e 54.619; saturazione 66,11% e 70,84%; ricavo per m² 159,15 e 170,79 €; picco di presenze stimate 15.859 e 19.243.

**Domande del 4/12** (`esito-sal2.md`): su codici dei biglietti 2026, date e listino 2027 non c'è risposta, restano **provvisori**; il QR letto anche in uscita, detto a voce, non cambia il sistema senza i dati (Firas, 7/12).

**Decisioni** (`docs/decisioni/`): `2026-12-02-raccolta-m8.md`, `2026-12-07-livelli-di-affollamento.md`, `2026-12-07-grafica-della-pagina-pubblica.md`, `2026-12-07-tema-f-per-le-pagine-interne.md`, `2026-12-08-azure-pc-della-presentazione-e-righe-del-cruscotto.md`, `2026-12-10-disegni-di-sfondo.md`.

**Limiti noti**

- Presenze stimate con 4 ore di permanenza, senza le uscite; messaggi da un account personale, con Spam o ritardi di circa 15 minuti.
- La soglia dell'allerta sta in una variabile del flusso, il 70% di «affollato» in tre posti; fino al 18/12 la pagina pubblica dice «nessun dato» a chi non ha l'accesso.
- Non provati: blocco dopo cinque password su Azure, ricostruzione in un ambiente pulito, documenti M1–M2 per intero, Word M4–M7 aperti in Word.
- `POST /api/visite` senza limite, biglietto sconosciuto accettato, tre righe `Q-API-02` che esclude l'ufficio, disdetta non annullabile.
- L'app è per tablet e computer; lo script dei dati demo non cambia le password esistenti; i totali 2026 in € non si confrontano; il report Power BI online usa una prova gratuita di 60 giorni.

**Cosa resta.** Al cliente: confermare codici, date, listino e dati delle uscite, creare un account di servizio, concordare il passaggio di Azure. Per il 2027 restano proposte passaporto, sconti progressivi e uso delle uscite.

<!-- solo team -->
Dopo l'11/12 Firas toglie le regole del firewall di Azure ancora aperte (`trasloco.md`, sezione 5).

Da decidere: dire al cliente che i personaggi dei disegni sono di altri titolari (`docs/decisioni/2026-12-10-disegni-di-sfondo.md`, «Rischi»).
<!-- fine solo team -->
