# M2 - T10 · Regole di qualità e quarantena

Autore: Alessio Bonina (BID). Data: 16/11/2026.

Questo documento dice cosa è stato fatto per le regole di qualità e per la quarantena, come funzionano, come si aggiunge una regola, come è stato provato e cosa resta aperto. La prova sui dati caricati è stata fatta il 16/11/2026 su un database locale, con i file di `dati/originali/` (sezione «Come l'ho provato»).

## Cosa è stato fatto

1. **Confronto delle regole.** Le 62 regole di `docs/lavoro-svolto/M1/regole-di-qualita.md` sono state confrontate con quelle scritte dagli adattatori in `qualita.regola` e con le regole che ogni adattatore applica davvero. Il risultato è nella tabella qui sotto.
2. **Le 29 regole che mancavano** (`Q-VIS-01`…`Q-VIS-07`, `Q-CON-01`…`Q-CON-04`, `Q-COM-01`…`Q-COM-18`) sono scritte nella migrazione `db/migrazioni/V010__regole_mancanti_e_vista_anomalie.sql`, con il testo del documento di M1.
3. **La vista delle righe da gestire**, `quarantena.righe_da_gestire`, sta nella stessa migrazione.
4. **I controlli** sono in `db/prova/controlli-quarantena.sql`: solo letture, da lanciare sul database di sviluppo.

La migrazione V010 cambia lo schema dopo il congelamento del 6/11 (aggiunge una vista) e per questo ha bisogno del sì di Firas, come per V009.

## Le regole: dove sono e chi le applica

| Gruppo | Regole in M1 - T4 | Nella tabella prima di V010 | Applicate da un adattatore | Note |
|---|---|---|---|---|
| `Q-BIG` (biglietteria) | 19 | 22 | sì, dall'adattatore della biglietteria | Ci sono 3 regole in più del documento di M1: `Q-BIG-20`, `Q-BIG-21`, `Q-BIG-22` |
| `Q-TOR` (tornelli) | 14 | 14 | sì, dall'adattatore dei tornelli | |
| `Q-VIS` (visite agli stand) | 7 | 0 | **no**: non c'è un adattatore delle visite | Da applicare |
| `Q-CON` (contatti) | 4 | 0 | **no**: non c'è un adattatore dei contatti, e il file è storico | Da applicare |
| `Q-COM` (commerciale) | 18 | 0 | **no**: gli script commerciali (aggancio dei contratti 2024 e trasformazione) preparano dati ma non scrivono nel database | Da applicare |

Dopo V010 nella tabella ci sono tutte le 62 regole di M1 più le 3 in più della biglietteria: 65. Le regole di `Q-VIS`, `Q-CON` e `Q-COM` stanno nella tabella ma restano «da applicare» finché non c'è un adattatore che le usa. Gli adattatori che le scriveranno hanno la precedenza: V010 usa `ON CONFLICT DO NOTHING`, quindi non sovrascrive una regola già scritta.

Due righe di V010 non sono la copia del documento di M1 perché il cliente ha risposto il 5/11 (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`):

- `Q-COM-11` (saldo senza data): non è più una quarantena ma una segnalazione (`regola_segnala`), un credito aperto.
- `Q-COM-14` (acconto e saldo): il processo è confermato, acconto e saldo scadono insieme, 15 giorni dopo la firma.

Il campo `stato` di tutte le regole resta quello del documento di M1 (`ASSUNZIONE` o `IN ATTESA`), perché lo schema non ha uno stato «confermata» (vedi «Cosa resta aperto»).

## La quarantena

La quarantena è una tabella sola per tutte le fonti, `quarantena.riga_quarantena`. Biglietteria e tornelli la scrivono con gli stessi campi: fonte, tabella e riga del grezzo, contenuto grezzo, regola, motivo in italiano, proposta, stato. Una riga già presente non viene riscritta: restano lo stato, chi l'ha gestita e quando; si aggiorna solo il testo se è cambiato. Le righe ancora `da_gestire` che le regole non trovano più si tolgono, quelle già gestite restano come storia.

### Gli stati di una riga

| Stato | Significato |
|---|---|
| `da_gestire` | L'anomalia è stata trovata e nessuno l'ha ancora guardata. È lo stato iniziale. `gestita_da` e `gestita_il` sono vuoti. |
| `corretta` | L'ufficio ha deciso come trattarla e l'ha sistemata nella coda, non nel file del cliente. |
| `esclusa` | L'ufficio ha deciso di non usare la riga. Le righe escluse sono righe di questa tabella con questo stato: non si contano due volte. |

Dallo stato `da_gestire` si passa a `corretta` o `esclusa` indicando chi (`gestita_da`) e quando (`gestita_il`). Il database vieta le combinazioni incoerenti: `da_gestire` senza chi e quando, e uno stato gestito senza la data. Non si cancellano righe dalla quarantena.

Chi può cambiare lo stato: secondo la task, l'amministratore e l'utente commerciale (matrice di M1 - T3). Non l'ho riletta nella matrice, e questa regola non sta nel database: la applica l'API (M4 - T6 e M7 - T8). La vista che ho creato è di sola lettura.

### La vista delle righe da gestire

`quarantena.righe_da_gestire` mostra le righe `da_gestire`, per fonte e dalla più vecchia, con: numero dell'anomalia, fonte, tabella e riga del grezzo, parte (acconto, saldo, aggancio, quando non è tutta la riga), regola, motivo, proposta, contenuto grezzo, quando è stata trovata e lo stato della regola (`ASSUNZIONE` o `IN ATTESA`, per far vedere se la regola aspetta ancora una risposta del cliente). `ruolo_api` può leggerla.

## Come si aggiunge una regola

1. Si scrive prima nel documento `docs/lavoro-svolto/M1/regole-di-qualita.md`, con codice (`Q-XXX-NN`), fonte, condizione, trattamento, motivo e stato.
2. Si scrive nella tabella `qualita.regola` (una riga) dallo script SQL dell'adattatore della fonte, con `ON CONFLICT (codice) DO UPDATE`, come fanno biglietteria e tornelli. Non si scrive nel codice un controllo che non sia nella tabella.
3. Il trattamento è uno di: `correggi`, `regola`, `regola_segnala`, `quarantena`, `esclusione`. Il motivo si scrive solo per `quarantena` ed `esclusione`, e per quelle è obbligatorio (lo impone un vincolo).
4. Se la regola manda una riga in quarantena, l'adattatore la scrive con il codice della regola e un motivo leggibile da chi lavora in ufficio, e aggiorna i contatori di `qualita.conteggio_regola`.

## Come l'ho provato

**Provato** su un database PostgreSQL 16 di prova, con un sottoinsieme delle tabelle (`qualita.regola`, `quarantena.riga_quarantena`, `accesso`, e tabelle semplici al posto del grezzo e del pulito), non sullo schema vero e non sul database di sviluppo:

- V010 si applica senza errori e le regole di prova rispettano i vincoli di `qualita.regola` (trattamento, motivo obbligatorio solo per quarantena ed esclusione, stato).
- Una regola già scritta da un altro non viene toccata (`ON CONFLICT DO NOTHING`).
- La vista mostra solo le righe `da_gestire` (con due righe da gestire e una già `corretta`, la vista ne mostra due) e `ruolo_api` può leggerla.
- La query sul numero di righe per fonte e stato, e quella sui motivi vuoti (esito 0), danno il risultato atteso sui dati di prova.
- Il controllo «nessuna riga si perde» segnala una riga persa quando ce n'è una (prova con una riga del grezzo né nel pulito né in quarantena).

**Provato sui dati caricati (16/11/2026).** Database PostgreSQL locale ricreato da zero con `da-zero.sh`: le migrazioni V001–V010 si applicano senza errori sullo schema vero. Poi sono stati caricati i file di `dati/originali/` con `npm run biglietteria` e `npm run tornelli`, e sono stati lanciati i controlli di `db/prova/controlli-quarantena.sql`. Esito del controllo 7 («nessuna riga si perde»):

| Fonte | Righe grezze | Nel pulito | In quarantena | Perse |
|---|---|---|---|---|
| `biglietteria_2024` | 35.719 | 35.719 | 0 | 0 |
| `biglietteria_2025` | 42.556 | 42.556 | 0 | 0 |
| `tornelli_2024` | 46.824 | 46.789 | 35 | 0 |
| `tornelli_2025` | 55.992 | 55.957 | 35 | 0 |
| `visite_stand_2025` | 0 | 0 | 0 | 0 |

Per i tornelli grezze = pulite + quarantena (46.789 + 35 = 46.824 e 55.957 + 35 = 55.992): nessuna riga è insieme nel pulito e in quarantena. `visite_stand_2025` è a zero perché nessun adattatore la carica.

La quarantena ha 70 righe, tutte `da_gestire`: 35 per ciascun anno dei tornelli, tutte con la regola `Q-TOR-06`. La biglietteria non ne ha. Gli altri controlli: motivi vuoti 0 (controllo 2), nessuna riga senza proposta (controllo 3), 65 regole nella tabella, cioè 22 `BIG`, 14 `TOR`, 7 `VIS`, 4 `CON` e 18 `COM` (controllo 4), nessuna differenza tra contatori e quarantena (controllo 6), 70 righe nella vista (controllo 8). Le 29 regole di V010 sono state inserite tutte (65 in totale).

**Non provato**:

- Il confronto con le righe osservate di M1 - T4: non ho controllato se le 70 righe dei tornelli e le 0 della biglietteria coincidono con quelle scritte nel documento di M1.
- Il controllo 7 per la biglietteria collega le righe al pulito con `id_biglietto`: se lo stesso id comparisse in due edizioni, una riga persa potrebbe non risultare. Non ho verificato che gli id siano unici tra 2024 e 2025.
- Il database usato è quello locale, ricreato da zero, e non un database condiviso dal gruppo.
- Le regole di visite, contatti e commerciale non sono provate sui dati, perché nessun adattatore le applica.

Il controllo conta le righe perse e non confronta i totali: l'uguaglianza «grezze = pulite + quarantena» vale solo se una riga non è insieme nel pulito e in quarantena (le righe «segnalate» lo sono).

## Cosa resta aperto

1. **Prove sui dati**: fatte il 16/11/2026 in locale per biglietteria e tornelli (vedi sopra). Da ripetere per visite, contatti e commerciale quando avranno un adattatore, e sul database condiviso, se il gruppo ne ha uno.
2. **Adattatori delle fonti che mancano**: visite agli stand (`Q-VIS`), contatti (`Q-CON`) e commerciale (`Q-COM`). Le regole sono nella tabella, non sono applicate.
3. **Stato «confermata»**: il cliente ha confermato il 5/11 molte regole (per esempio `Q-BIG-01`, `Q-BIG-15`, `Q-TOR-05`, `Q-VIS-01`…`Q-VIS-04`) ma `qualita.regola.stato` accetta solo `ASSUNZIONE` e `IN ATTESA`, e gli script degli adattatori riscrivono lo stato a ogni caricamento. Per segnarle come confermate servono una migrazione nuova e un cambio nei file SQL degli adattatori. Lo decide Firas.
4. **Documento di M1** da aggiornare: le risposte del 5/11 (`Q-TOR-08`, `Q-TOR-11`, `Q-COM-06`, `Q-COM-11`, `Q-COM-14`) e le tre regole in più della biglietteria (`Q-BIG-20`, `-21`, `-22`).
5. **Regola nuova del 5/11** (ingresso accettato prima delle 9:30 di un biglietto che non è Business Day, oggi a zero righe): non ha un codice nel documento di M1 e non è nella tabella. Serve un codice prima di scriverla.
6. **Il motivo vuoto** non è vietato dal database (la colonna è obbligatoria ma accetta anche testo vuoto): lo cattura il controllo 2. Vincolarlo è un cambio di schema.
7. **Nome della tabella**: la scheda della task e il suo comando di prova citano `quarantena.riga`, ma la tabella è `quarantena.riga_quarantena`.
8. **Righe tolte dalla quarantena**: gli adattatori di biglietteria e tornelli, a ogni caricamento, tolgono le righe ancora `da_gestire` che le regole non trovano più (per esempio perché il file è stato corretto). La task dice di non cancellare righe dalla quarantena e di cambiare lo stato. Le righe già gestite restano. Se vale la regola alla lettera, serve decidere con Firas uno stato per queste righe e cambiare gli adattatori.

**Aggiornamento del 21/11/2026.** Il sì di Firas per V010 (la vista `quarantena.righe_da_gestire` e le 29 regole che mancavano), che questo documento dà come necessario, c'è: l'ha confermato (`docs/decisioni/2026-11-21-contratto-1-2-0.md`).
