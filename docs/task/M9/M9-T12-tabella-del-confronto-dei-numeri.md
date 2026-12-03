# M9 - T12 · Tabella del confronto dei numeri

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | domenica 6/12 |
| **Ramo** | `m9-t12-tabella-del-confronto-dei-numeri` |
| **Dipende da** | M9 - T7, M9 - T11 |
| **Sblocca** | M9 - T2, M9 - T17, M9 - T4 |

## Obiettivo

Compilare la tabella del confronto fra la vista SQL, Power BI, il cruscotto e il portale: è la parte di M8 - T4 che non è stata fatta. Il controllo finale di M9 - T2 (passo 6) riusa i suoi valori.

## Contesto

- **Nota del 3/12 (ordine di M9).** Domenica 6/12, per prima cosa, scrivi a Vincenzo: «Ciao Vincenzo, mi serve il simulatore acceso e azzerato sul 20/12/2025 per rileggere nel cruscotto le presenze delle 13:30 (M9 - T12) e, lo stesso giorno, per il controllo finale di M9 - T2. Me lo scrivi quando è pronto?». Se non è pronto, scrivi «non riletto». Dove `riconciliazione-numeri.md` (§8 e §9.3) dice ancora «da verificare», scrivi il rimando alla tabella nuova. I numeri di questa tabella sono quelli del mockup finale (M9 - T17).
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 7). In `docs/lavoro-svolto/M8/riconciliazione-numeri.md` la riconciliazione dalle viste SQL c'è (17 valori, 2/12), ma la tabella del §9 è tutta «da verificare» e il documento dice «confronto ancora parziale».
- I «Fatto quando» di M8 - T4 ancora da provare: visitatori unici, presenze, saturazione e ricavo per m² uguali in vista e Power BI; presenze del cruscotto alle 13:30 del 20/12/2025 uguali a quelle della vista; `P1-A12` con 1.005 visite nel portale e nella vista; costo per contatto 2025 396,28 € in vista e Power BI; ogni differenza diversa da zero con la causa scritta.
- Si fa dopo la pulizia (M9 - T7) e dopo l'aggiornamento del report (M9 - T11). Sul 2026 dichiara i due contratti dimostrativi. La differenza di «Tre edizioni» (3 stand, 76 m², 1,6%) deve essere sparita: se c'è ancora, scrivi la causa.
- Cruscotto e portale servono l'utente staff e quello del portale di `P1-A12`: le password si chiedono ad Alessio in privato. Per le 13:30 del 20/12/2025 serve il simulatore (Vincenzo): se non lo rilanci, scrivi «non riletto» e non un valore.
- La query `db/prove/riconciliazione.sql` è di sola lettura. Azure non si tocca senza il sì di Firas: chiedilo prima di lanciarla lì.
- **Il tuo indirizzo IP nel firewall di Azure.** Il 2/12 hai scritto di averlo aggiunto alle regole di accesso (`riconciliazione-numeri.md`). Dopo il SAL scrivi a Firas se serve ancora: si toglie solo col suo sì.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Tabella da compilare e mappa delle fonti | `docs/lavoro-svolto/M8/riconciliazione-numeri.md` (§9 e §9.1) |
| Query | `db/prove/riconciliazione.sql` |
| Report aggiornato | `power-bi/arcade-direzione.pbix` e `docs/lavoro-svolto/M9/report-aggiornato.md` (M9 - T11) |
| Cruscotto e portale | `docs/lavoro-svolto/M7/cruscotto-staff.md` e `docs/lavoro-svolto/M7/portale-espositori.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/confronto-dei-numeri.md`: la tabella `KPI | edizione | vista SQL | Power BI | cruscotto | portale | differenza`, il metodo per ripeterla, cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.
- Un rimando a quel file in `riconciliazione-numeri.md` (§9).

## Passi

1. Crea il ramo `m9-t12-tabella-del-confronto-dei-numeri` da `origin/main` e spingilo.
2. Con il sì di Firas, lancia `db/prove/riconciliazione.sql` e prendi i valori della colonna «vista SQL».
3. Per ogni KPI leggi il valore in Power BI (il file di M9 - T11), nel cruscotto e nel portale, dove ci sono. Se un KPI non è esposto, scrivi «non disponibile»; se non l'hai riletto, «non riletto».
4. Per ogni differenza diversa da zero cerca la causa e scrivila. Non correggere il report per far tornare il numero.
5. Scrivi `docs/lavoro-svolto/M9/confronto-dei-numeri.md` e il rimando nel §9 di `riconciliazione-numeri.md`. Commit, push e pull request.
6. Dopo il SAL scrivi a Firas se l'indirizzo IP del tuo computer nel firewall di Azure va tolto.

## Fatto quando

- La tabella ha un valore (o «non disponibile» o «non riletto») in ogni cella, e nessun valore non riletto è dato per verificato.
- Ogni differenza diversa da zero ha una causa scritta.
- Visitatori unici, presenze, saturazione, ricavo per m², costo per contatto e `P1-A12` sono uguali nelle interfacce in cui compaiono, oppure c'è la causa.
- Firas ha ricevuto la tua domanda sull'indirizzo IP.
- Il file `docs/lavoro-svolto/M9/confronto-dei-numeri.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t12-tabella-del-confronto-dei-numeri` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella `db/`, con Docker avviato):

```
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/riconciliazione.sql
```

## Cosa NON fare

- Non correggere un numero nel report o nella pagina per farlo tornare: cerca la causa.
- Non cambiare le definizioni dei KPI.
- Non scrivere password o dati personali nel documento.
- Non registrare visite nel portale e non lasciare dati di prova nel database.
- Non lanciare la query su Azure prima del sì di Firas.

## Dati

Pulito. Confronti numeri che nascono dal pulito; se un valore non torna, guarda prima la quarantena e le regole.

## Consegna

- **Ramo:** `m9-t12-tabella-del-confronto-dei-numeri`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Gli stessi indicatori hanno lo stesso valore nella vista SQL, in Power BI, nel cruscotto e nel portale`
- **Pull request:** titolo `M9 - T12 Tabella del confronto dei numeri`. Nel testo scrivi la tabella, le differenze trovate e le loro cause.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T12** …` e aggiungi in fondo alla riga `· fatto il 6/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
