# M8 - T5 · Prova di isolamento e minori

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | lunedì 30/11 |
| **Ramo** | `m8-t5-prova-di-isolamento-e-minori` |
| **Dipende da** | M2 - T14, M7 - T3, M7 - T10 |
| **Sblocca** | M8 - T9 |

## Obiettivo

Provare che gli espositori non vedono i dati dei concorrenti e che i dati dei minori non escono: tentativi di vedere quello che non si deve, che devono tutti fallire.

## Contesto

- Requisiti minimi trasversali (commessa p. 2): gli espositori non devono vedere i dati dei concorrenti; i dati dei minori devono essere tutelati. Il cliente valuta questi due punti (commessa p. 4).
- Le regole sono in M1 - T3, il database le applica (M2 - T14) e l'API e il portale le rispettano (M7). Qui si tenta di violarle.
- Si lavora con utenti di prova, non con dati personali veri.
- Se un tentativo **riesce** (cioè c'è una perdita di dati), è un blocco: avvisa il team subito, non aspettare la fine della task.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il passaporto non si realizza: le prove su timbri e classifica non servono. Restano quelle sull'isolamento degli espositori e sui minori: nessun contatto raccolto dai minorenni e nessun dato dei minori che esce dal sistema. Il titolare del trattamento è Factory Studios.
- **Novità del 16/11 (scelta del team e di Firas, `docs/decisioni/2026-11-16-contatti-2025.md`).** I contatti 2025 sono nel database in `grezzo.contatti_2025` e `pulito.contatto`, senza colonna `email`, e i 14–17 stanno solo in quarantena, senza e-mail. Al passo 6:
  - cerca anche `contatti_2025` e `contatto` in ogni risposta dell'API e nelle viste esposte;
  - controlla che nessuna tabella dei contatti abbia una colonna `email`;
  - controlla che l'espositore non veda i contatti, nemmeno del proprio stand (`docs/lavoro-svolto/M1/matrice-ruolo-dato.md`, riga 19).
- **Novità del 21/11.** I dati di demo di M8 - T11 (gli utenti `demo.*`, gli espositori `ESP9001` e `ESP9002`) sono sul database di Azure dal 23/11 (Alessio, `docs/lavoro-svolto/M8/dati-di-prova.md`, voce 5 di «Cosa resta aperto»; `pgcrypto` non è consentita su Azure, quindi le impronte sono calcolate con `bcryptjs`). Su Azure il login è provato per lo staff e per l'espositore 1, non per l'espositore 2; `demo.commerciale` e `demo.approvatore` non hanno password: si provano dal connector con la chiave e l'email (prova di Andrea Comin dopo la ripubblicazione, nota del 23/11 in M9 - T1). La task resta a Babacar per ora: Firas la passerà ad Alessio più avanti, se serve (`docs/decisioni/2026-11-21-controllo-delle-task-aperte.md`).
- **Novità del 26/11 per Babacar (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Solo fatti nuovi, nessun lavoro in più. C'è la pagina `gestione.html` con le chiamate `/web/gestione/**`: che staff, espositori e chiave del connector non la aprano lo provano già i test (`GestioneAccessoTest`). Nei database creati da adesso con `npm run demo` anche amministratori e commerciali di prova hanno una password, e c'è `demo.amministrazione`. **Su Azure** `demo.commerciale` e `demo.approvatore` restano senza password finché non gliela si dà dalla pagina Gestione, e `demo.amministrazione` arriva quando Alessio rilancia lo script (M8 - T8).
- **Correzione del 26/11 sera (nessun lavoro in più).** L'ufficio (amministratore e commerciale) vede per scelta l'email del referente nei contratti e quelle degli utenti nella pagina Gestione: non è una perdita. Il «Fatto quando» è precisato così.
- **Novità del 28/11 per Babacar (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`). Solo fatti nuovi, nessun lavoro in più.** Su Azure adesso tutti e sei gli utenti di prova hanno la password, con `demo.amministrazione` (`docs/lavoro-svolto/M8/dati-di-prova.md`, «Su Azure il 27/11/2026»): supera quanto scritto sopra. Dopo 5 password sbagliate in 15 minuti un'email resta bloccata per 15 minuti: per i tentativi con la password sbagliata usa un'email inventata, altrimenti blocchi l'accesso a chi sta facendo le altre prove.

## Input

| Cosa | Dove |
|---|---|
| Regole | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3); `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md` (M2 - T14) |
| Accessi | `docs/lavoro-svolto/M7/login-ruoli-accessi.md` (M7 - T3) e `docs/lavoro-svolto/M7/portale-espositori.md` (M7 - T10) |
| Criteri | `docs/lavoro-svolto/M1/criteri-di-accettazione.md` (M1 - T6) |

## Cosa produrre

- `docs/lavoro-svolto/M8/prova-isolamento-e-minori.md`: tabella `Tentativo | Come | Atteso | Ottenuto | Esito`, almeno dieci tentativi.

## Passi

1. Crea il ramo `m8-t5-prova-di-isolamento-e-minori` da `origin/main` e spingilo.
2. Prepara due espositori di prova (A e B) e un utente staff.
3. Tentativi sull'API: A chiede le visite di B; A chiede la classifica con i conteggi; A prova una operazione dello staff; nessuna sessione; sessione scaduta. Se il passaporto è approvato: un biglietto non entrato ai tornelli non può timbrare, e un secondo timbro dello stesso biglietto, stesso stand e stesso giorno è rifiutato.
4. Tentativi sul portale: da una sessione di A apri a mano l'indirizzo di B; cambia un parametro nell'indirizzo; prova a scaricare dati di altri.
5. Tentativi sul database: con il ruolo dell'espositore A leggi le visite di B e le tabelle; con il ruolo di sola lettura di Power BI prova a leggere le tabelle.
6. Minori: cerca in ogni risposta dell'API e in ogni vista esposta le colonne `email`, nome o fascia d'età di singole persone; cerca `contatti_stand_2025` in qualsiasi risposta. Non devono esserci.
7. Per ogni tentativo scrivi cosa ti aspettavi e cosa è successo. Se un tentativo riesce, avvisa il team e fermati.
8. Scrivi `docs/lavoro-svolto/M8/prova-isolamento-e-minori.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Commit, push e pull request.

## Fatto quando

- Almeno dieci tentativi scritti con atteso e ottenuto.
- Tutti i tentativi di vedere quello che non si deve falliscono (403, zero righe o errore).
- Nessuna risposta data a un espositore, allo staff o a Power BI contiene email, nomi o fasce d'età di singole persone, e nessuna risposta contiene dati di minori.
- Se un tentativo è riuscito, c'è la segnalazione al team e la correzione.
- Il file `docs/lavoro-svolto/M8/prova-isolamento-e-minori.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t5-prova-di-isolamento-e-minori` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** esegui i tentativi con gli utenti di prova e riempi la tabella. La task è finita quando tutti i tentativi di violazione falliscono.

## Cosa NON fare

- Non usare dati personali veri.
- Non correggere la prova per farla passare: se riesce, è una perdita di dati da correggere.
- Non tenere per te un tentativo riuscito.

## Dati

Pulito. Lavori con utenti e dati di prova. Anomalie da rispettare (analisi §9.3): contatti 2025 con 14 minori di 14-17 anni con email: non devono comparire

## Consegna

- **Ramo:** `m8-t5-prova-di-isolamento-e-minori`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È provato che gli espositori non vedono i concorrenti e che i dati dei minori non escono`
- **Pull request:** titolo `M8 - T5 Prova di isolamento e minori`. Nel testo scrivi la tabella dei tentativi e ogni segnalazione fatta al team.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T5** …` e aggiungi in fondo alla riga `· fatto il 30/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
