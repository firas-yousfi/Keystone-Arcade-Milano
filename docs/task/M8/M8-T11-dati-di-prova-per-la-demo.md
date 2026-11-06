# M8 - T11 · Dati di prova per la demo

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | lunedì 30/11 |
| **Ramo** | `m8-t11-dati-di-prova-per-la-demo` |
| **Dipende da** | M7 - T3, M2 - T14 |
| **Sblocca** | M8 - T6, M8 - T7, M8 - T8, M8 - T12 |

## Obiettivo

Preparare con uno script ripetibile gli utenti e i ruoli di prova (commerciale, approvatore, staff, due espositori; l'osservatore guarda il report Power BI e non ha un utente) e i dati d'esempio che servono alle tre prove della demo («prima», «durante», «dopo»), così nessuno li crea a mano e tutti provano sugli stessi.

## Contesto

- Task aggiunta il 31/10 (`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`): le prove M8 - T6, T7 e T8, il cruscotto e il portale hanno bisogno di utenti e dati di prova (M8 - T5 usa i due espositori d'esempio di M2 - T14 e gli utenti di prova di M7 - T3), e oggi ognuno dovrebbe prepararseli da solo (per esempio M8 - T6, passo 2).
- Il contratto 2026 dimostrativo è quello che si firma in M4 - T3: qui non si inventa un secondo contratto, si descrive come ritrovarlo e come rifarlo da capo.
- Utenti e dati sono inventati: niente nomi, email o contatti veri, e niente dati dei minori (analisi §9.3).
- Lo script deve poter creare e togliere i dati di prova senza toccare i dati veri del 2024-25.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Gli utenti e i dati di prova non usano mai gli indirizzi dell'anagrafica: i referenti degli espositori di prova hanno indirizzi del team. L'approvatore (ruolo `amministratore`) rappresenta il direttore commerciale. Il preventivo di approvazione ha sconto 15%, quello di controllo 10%.
- **Novità del 6/11, da M7 - T3 (creare gli utenti).** Per staff ed espositori c'è già `api/arcade/crea-utente.sh` (password casuale, impronta bcrypt, obbligo di cambiarla al primo accesso) con `api/arcade/strumenti/Impronta.java`: puoi basarti su quello. Con `ARCADE_PASSWORD_UTENTE=...` in ambiente la password iniziale è quella che scegli, per le password di demo scritte nel file di esempio con valori finti; l'obbligo di cambiarla si toglie con `UPDATE accesso.utente SET deve_cambiare_password = false` (solo per i dati di demo). Amministratore e commerciale non hanno password (vincolo `ck_utente_password_assente`): si inseriscono senza `password_hash` e usano il connector. Nessuna password o impronta vera nel repository.

## Input

| Cosa | Dove |
|---|---|
| Login e ruoli | `docs/lavoro-svolto/M7/login-ruoli-accessi.md` (M7 - T3) |
| Accessi per espositore | `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md` (M2 - T14) |
| Prove che li usano | `docs/task/M8/M8-T6-prova-prima.md`, `M8-T7-prova-durante.md`, `M8-T8-prova-dopo.md` |

## Cosa produrre

- Nel progetto, nella cartella del caricamento o dei dati di prova scelta in M2 - T6: lo script che crea e toglie utenti, ruoli e dati d'esempio di prova.
- `docs/lavoro-svolto/M8/dati-di-prova.md`: quali utenti e ruoli, come si lancia lo script, come si tolgono i dati, dove si ritrova il contratto 2026 dimostrativo.

## Passi

1. Crea il ramo `m8-t11-dati-di-prova-per-la-demo` da `origin/main` e spingilo.
2. Elenca gli utenti che servono alle prove M8 - T6, T7 e T8: commerciale, approvatore (ruolo `amministratore`), staff, due espositori di prova con il loro stand. L'osservatore non ha un utente: guarda il report Power BI (matrice di M1 - T3, decisione del 4/11).
3. Scrivi lo script (nello stesso linguaggio degli adattatori) che li crea con i ruoli di M7 - T3 e li toglie. Rilanciato, non duplica niente.
4. Aggiungi i dati d'esempio per le prove: due espositori di prova con uno stand ciascuno, e visite di prova a quegli stand.
5. Controlla che dopo la rimozione i dati veri siano intatti (conteggi prima e dopo).
6. Scrivi `docs/lavoro-svolto/M8/dati-di-prova.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Commit, push e pull request.

## Fatto quando

- Lo script crea gli utenti e i dati di prova; rilanciato non duplica niente.
- Dopo la rimozione i conteggi dei dati veri sono quelli di prima.
- Un espositore di prova vede solo il suo stand.
- Il file `docs/lavoro-svolto/M8/dati-di-prova.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Prova a mano:** lancia lo script, entra con ogni utente di prova, toglili e controlla i conteggi.

## Cosa NON fare

- Non usare nomi, email o contatti veri.
- Non toccare i dati veri del 2024-25.
- Non mettere password o chiavi nel repository.
- Non creare dati dei minori.

## Dati

Non lavora sui dati del cliente: crea dati inventati e li toglie. Nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t11-dati-di-prova-per-la-demo`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le prove della demo partono da utenti e dati di prova uguali per tutti, creati e tolti con un comando`
- **Pull request:** titolo `M8 - T11 Dati di prova per la demo`. Nel testo scrivi quali utenti e ruoli, come si toglie tutto e come hai controllato che i dati veri non cambino.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T11** …` e aggiungi in fondo alla riga `· fatto il 30/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
