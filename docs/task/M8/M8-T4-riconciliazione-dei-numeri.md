# M8 - T4 · Riconciliazione dei numeri

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | lunedì 30/11 |
| **Ramo** | `m8-t4-riconciliazione-dei-numeri` |
| **Dipende da** | M2 - T11, M2 - T13, M6 - T4, M7 - T6, M7 - T10 |
| **Sblocca** | M8 - T9 |

## Quando Andrea Asselle ha finito M4 - T6 (nota del 27/11)

**Aggiornamento del 28/11 sera (ricontrollo delle task, `docs/decisioni/2026-11-28-raccolta-m4.md`).** Andrea Asselle conferma che M4 - T6 è completata: la task si può fare. L'esportazione (punto 2) si fa **solo dopo** che Andrea Asselle ti ha scritto di aver fatto le due cose della nota del 28/11 qui sotto, e mentre esporti Andrea Asselle non modifica app e flussi. Se quando cominci non sono ancora fatte, fai la riconciliazione (punti 4 e 5) e chiudi la task: il «Fatto quando» non chiede l'esportazione, che va in una seconda pull request (punti 2 e 3). **Due numeri non sono più quelli scritti sotto:** `commerciale.destinatario` non dà più 0 (dal 28/11 ci sono gli indirizzi di prova, scritti dalla pagina Gestione), e i contratti 2026 cambiano mentre Andrea Asselle fa M8 - T6: nella tabella dichiara quelli che trovi.

**Per Andrea Comin.** Firas il 27/11: questa task la fai quando Andrea Asselle ha finito M4 - T6. Non è finita: in `main` la casella è vuota e mancano `db/prove/riconciliazione.sql` e `docs/lavoro-svolto/M8/riconciliazione-numeri.md`. In quest'ordine:

1. Aggiorna `main` e crea di nuovo il ramo `m8-t4-riconciliazione-dei-numeri` da `origin/main` (quello della PR 236 è già unito e cancellato).
2. **Esporta di nuovo la soluzione** (completa M3 - T11, già spuntata). In Studio salva e pubblica l'app, poi esporta e scompatta in `power-platform/ARCADE/` come in `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`. Prima del commit guarda il `git diff`:
   - `AnomalieScreen.pa.yaml` dice «Anomalie», non «Anomalie - TEST M3-T11» (oggi riga 43);
   - `RinnoviScreen.pa.yaml` ha la schermata di M4 - T5 (oggi ha 4 controlli);
   - c'è il lavoro di M4 - T6 finito da Andrea Asselle;
   - il connector dentro la soluzione è 1.3.0 (oggi è 1.1.0).

   **Nota del 28/11 (raccolta di M5, `docs/decisioni/2026-11-28-raccolta-m5.md`): prima di esportare, nessun indirizzo di persone nella soluzione.** Chiedi ad Andrea Asselle che siano già fatte due cose: (a) tolte dalla soluzione le variabili d'ambiente che l'allerta dei padiglioni non usa più (capienze, destinatario, giorno; quella della soglia resta): la variabile del destinatario ha come valore predefinito un indirizzo personale (`docs/lavoro-svolto/M5/allerta-soglia.md`, «Cosa resta aperto» 2); (b) `EmailApprovatore` in `App.Formulas` letta dai destinatari (M8 - T6, punto 3 della correzione del 26/11). Nel `git diff` non deve comparire l'indirizzo email di nessuna persona: se compare, non fare il commit.
3. **Prova della modifica minima** (anche questa da M3 - T11): due esportazioni di fila senza toccare niente, il `git diff` deve essere vuoto; poi cambia una riga e il `git diff` mostra solo quella. Scrivi l'esito nella procedura e riscrivi la sua sezione 16 («Cosa resta aperto»).
4. Fai la riconciliazione (sotto, «Passi» da 2 a 8). Per il 2026 leggi la nota del 27/11 in «Contesto».
5. In «Da fare subito» le migrazioni su Azure, la ripubblicazione dell'API e il connector 1.3.0 risultano fatti (PR 236 e M8 - T8): controllali e spunta le voci. La query di controllo sui valori, se non l'hai già lanciata, falla.

## Da fare subito (nota del 26/11)

**Per Andrea Comin.** Firas il 26/11: le migrazioni da portare su Azure stanno in una task ancora da fare, perché si facciano subito. Sono lavori in più rispetto a questa task (circa 2 h in tutto, ASSUNZIONE dell'assistente AI): le ore di `README-STATO.md` non cambiano. L'API pubblicata il 26/11 ha cruscotto, portale e scansione ma **non** le modifiche delle risposte del cliente (`/gestione.html` risponde 404): va pubblicata di nuovo, e in quest'ordine.

- [ ] **Prima applica `V020` e `V021` sul database di Azure.** L'API nuova legge colonne che nascono con `V021`: pubblicata senza, le chiamate sui contratti danno errore. Da Cloud Shell (Bash), dopo aver caricato i due file di `db/migrazioni/` (aggiorna prima il tuo `main`); la password di `arcade_admin` la chiede `psql`, non va scritta nel comando né in chat:

  ```bash
  export PGSSLMODE=require
  psql --host=arcade-keystone-pg.postgres.database.azure.com --port=5432 --username=arcade_admin --dbname=arcade -v ON_ERROR_STOP=1 --single-transaction -f V020__ingressi_senza_biglietto_e_contatti.sql
  psql --host=arcade-keystone-pg.postgres.database.azure.com --port=5432 --username=arcade_admin --dbname=arcade -v ON_ERROR_STOP=1 --single-transaction -f V021__gestione.sql
  ```

  Ogni file è una transazione: se qualcosa non va non resta niente. Si lanciano una volta sola (la seconda dà errore e non cambia niente).
- [ ] **Controlla** con `psql`: `SELECT contatti, costo_per_contatto FROM kpi.costo_per_contatto WHERE edizione = 2025 AND codice_stand = 'TUTTI';` dà 1684 e 396.28; `SELECT edizione, sum(presenze) FROM kpi.presenze_giornaliere GROUP BY 1 ORDER BY 1;` dà 45670 e 54619; `SELECT count(*) FROM commerciale.destinatario;` dà 0.
- [ ] **Poi pubblica di nuovo l'API** e controlla che `/gestione.html` risponda; `ARCADE_CAPIENZE_PROVVISORIE` non deve essere `true` (le capienze sono ufficiali). **Prima di caricare il pacchetto** (spostato qui da M9 - T1): costruiscilo dal repository intero, con gli stessi montaggi di `api/arcade/prova.sh`, e controlla con `unzip -l` che `regole-tornelli/03-regole.sql` sia nel jar, altrimenti Maven non dà errore e l'API non parte; `ARCADE_CHIAVE_VARCHI` su Azure c'è dal 24/11 e non va cambiata. Dopo, scrivi data ed esito in `docs/lavoro-svolto/M3/connettore-prove.md`.
- [ ] **Porta il connector alla 1.3.0** (sempre 12 operazioni) con `api/specifica/arcade-openapi-2.0.json`. **Correzione del 26/11 sera: prima concorda l'ora con Andrea Asselle.** In tutte le 12 operazioni `X-Utente-Email` è obbligatoria: finché app e flussi non la passano, si fermano. Importa la specifica con l'host dell'API vera e la chiave, togli il criterio «Set HTTP header», avvisa Asselle che aggiorni subito app e flussi (M8 - T6), riprova `chiSonoIo` con `demo.commerciale@esempio.test` e `demo.approvatore@esempio.test` (devono dare i ruoli `commerciale` e `amministratore`), riesporta `power-platform/connettore/ARCADE-Milano.swagger.json` e scrivi data ed esito in `docs/lavoro-svolto/M3/connettore-prove.md`.
- [x] **Spunta `M3 - T11`** in `docs/task/README-STATO.md`: fatto il 27/11 (Firas). Quello che mancava è nei punti 2 e 3 della nota del 27/11 qui sopra.
- [ ] **Se non entri nel database di Azure**, passa subito il primo punto ad Alessio, che ha applicato `V019`, e dillo al team.

## Obiettivo

Provare che gli stessi indicatori hanno lo stesso valore nella vista SQL, in Power BI, nel cruscotto e nel portale, e scrivere la tabella del confronto.

## Contesto

- Requisito minimo trasversale: i numeri devono tornare tra le diverse viste (commessa p. 2). Ogni KPI ha una sola definizione, scritta in una vista SQL; Power BI, cruscotto e portale leggono la stessa vista (decisioni §3).
- Riconciliazione del 2025: persone con biglietto 51.259 → entrate almeno una volta 49.441 (96,4%) → presenze 54.619. Per il 2024: 42.979 → 41.434 → 45.670.
- Valori di controllo (M1 - T2, M2 - T11 e T13): saturazione 66,1% e 70,8%; ricavo per m² (area e maggiorazioni dopo lo sconto) 159 € e 171 €; picco a 4 ore circa 19.200 sabato 20/12 verso le 13:30; stand `P1-A12` 1.005 visite nel 2025.
- Un numero che non torna non si «sistema» nel report: si trova la causa (vista, regola, dato) e la si corregge nel posto giusto.
- **Novità del 21/11 per Andrea Comin (decisione di Firas del 21/11: `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).** Per il 2026 `kpi.saturazione` e `kpi.ricavo_per_mq` contano come venduto ogni contratto non annullato (anche un preventivo non firmato o scaduto), mentre l'API e l'app contano solo i firmati: sul 2024 e sul 2025 nessuna differenza, con i contratti 2026 sì. Firas ha deciso il 21/11 di contare solo i firmati: la migrazione è `db/migrazioni/V018__kpi_solo_contratti_firmati.sql` e va applicata anche sul database di Azure (Andrea Asselle o Vincenzo, da Cloud Shell). **Aggiornamento del 23/11:** V018 è applicata sul database di Azure dal 21/11 sera (`docs/lavoro-svolto/M4/acconti-e-saldi.md`; Alessio la ricontrolla il 24/11, nota in M8 - T8), quindi una differenza sul 2026 non ha più questa causa. Sul 2026 ci sono due contratti dimostrativi firmati (`C2026-9001`, `C2026-9002`) e visite `simulatore` (M8 - T11): dichiarali nella tabella. Per le presenze serve V019 (nota del 23/11 in M8 - T8, entro il 25/11): senza, le letture del simulatore (M7 - T5) fanno passare il 2025 da 54.619 a 75.932 presenze e il confronto non torna. Il comando di prova qui sotto usava `psql`, che sul computer non c'è (c'è Docker): corretto con il comando dell'`db/LEGGIMI.md`.
- **Novità del 26/11 per Andrea Comin (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Aggiungi alla tabella il costo per contatto della fiera 2025: **396,28 €** su 1.684 contatti (un indirizzo per espositore, `V020`), uguale in vista e Power BI; il costo per visita resta 18,90 €. Presenze, visitatori e picco non cambiano. Su Azure il confronto si fa dopo `V020`.
- **Correzione del 26/11 sera per Andrea Comin.** Il report si corregge in M6 - T5 (2/12), dopo questa task. Il 396,28 € lo leggi facendo «Aggiorna» sul tuo computer dopo `V020`, **senza salvare né committare il `.pbix`**, che lo modifica solo Albert; se non riesci ad aggiornarlo, chiedi ad Albert. Nella pagina «Costo per contatto» la scritta «persone diverse» è ancora vecchia: scrivilo nella tabella.
- **Novità del 27/11 per Andrea Comin (raccolta di M6, `docs/decisioni/2026-11-27-raccolta-m6.md`).** M6 - T5 è in `main`: la scritta «persone diverse» è corretta, quindi l'ultima frase della nota qui sopra non vale più. Quando apri il report: (1) il 27/11 il file si apriva su «Controllo», una pagina di verifica: passa a «Visitatori e presenze»; (2) finché M8 - T6 non toglie i contratti di prova, dopo «Aggiorna» «Contratti 2026» mostra 3 stand, 76 m², 1,6%, 3 contratti e 11.690 €, e i testi della pagina parlano ancora dei due dimostrativi: nella tabella dichiara il terzo (`C2026-9004`), non è un errore del report; (3) in questa task non salvare né committare il `.pbix`: dal 27/11 il report passa a te (Albert non ha più task), ma l'aggiornamento si fa in M8 - T9, dopo M8 - T6.

## Input

| Cosa | Dove |
|---|---|
| Viste | `docs/lavoro-svolto/M2/viste-kpi.md` e `db/prove/` (M2 - T11, T13) |
| Report | `power-bi/arcade-direzione.pbix` e `docs/lavoro-svolto/M6/report-power-bi.md` (M6 - T4) |
| Cruscotto e portale | `docs/lavoro-svolto/M7/cruscotto-staff.md` e `docs/lavoro-svolto/M7/portale-espositori.md` (M7 - T6, T10) |
| Criteri | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6) |

## Cosa produrre

- `docs/lavoro-svolto/M8/riconciliazione-numeri.md`: tabella `KPI | edizione | vista SQL | Power BI | cruscotto | portale | differenza`, e il metodo per ripeterla.
- `db/prove/riconciliazione.sql`: la query che estrae dalle viste i valori da confrontare.

## Passi

1. Crea il ramo `m8-t4-riconciliazione-dei-numeri` da `origin/main` e spingilo.
2. Scrivi la query `db/prove/riconciliazione.sql` che estrae dalle viste i valori della tabella.
3. Per ogni KPI leggi il valore in Power BI, nel cruscotto (dove c'è) e nel portale (dove c'è) e scrivilo nella tabella.
4. Per le presenze: sul giorno 20/12/2025, già caricato, il valore del cruscotto alle 13:30 deve essere quello della vista alla stessa ora (il simulatore si prova in M8 - T7).
5. Per il portale: `P1-A12` deve mostrare 1.005 visite, come la vista.
6. Per ogni differenza diversa da zero cerca la causa e scrivila; non correggere il report per far tornare il numero.
7. Scrivi `docs/lavoro-svolto/M8/riconciliazione-numeri.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Scrivi il metodo in modo che un'altra persona possa ripetere la tabella. Commit, push e pull request.

## Fatto quando

- Visitatori unici 41.434 e 49.441, presenze 45.670 e 54.619, riconciliazione 51.259 → 49.441 → 54.619: uguali in vista, Power BI e dove compaiono altrove.
- Saturazione 66,1% e 70,8%; ricavo per m² 159 € e 171 €: uguali in vista e Power BI.
- Presenze del cruscotto alle 13:30 del 20/12/2025 uguali a quelle della vista alla stessa ora.
- `P1-A12`: 1.005 visite nel portale e nella vista.
- Costo per contatto 2025: 396,28 € in vista e Power BI.
- Ogni differenza diversa da zero ha una causa scritta.
- Il file `docs/lavoro-svolto/M8/riconciliazione-numeri.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t4-riconciliazione-dei-numeri` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comando esatto nel LEGGIMI.md di db/
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/riconciliazione.sql   # (dalla cartella db/; psql non è sul computer, è nel contenitore)
# estrae i valori dalle viste da confrontare con report, cruscotto e portale
```

## Cosa NON fare

- Non correggere un numero nel report o nella pagina per farlo tornare: cerca la causa.
- Non cambiare le definizioni dei KPI.
- Non usare dati personali.

## Dati

Pulito. Confronti numeri che nascono dal pulito. Se un valore non torna, controlla prima la quarantena e le regole (analisi §9.4)

## Consegna

- **Ramo:** `m8-t4-riconciliazione-dei-numeri`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Gli stessi indicatori hanno lo stesso valore nella vista SQL, in Power BI, nel cruscotto e nel portale`
- **Pull request:** titolo `M8 - T4 Riconciliazione dei numeri`. Nel testo scrivi la tabella del confronto, le differenze trovate e le loro cause.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T4** …` e aggiungi in fondo alla riga `· fatto il 30/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
