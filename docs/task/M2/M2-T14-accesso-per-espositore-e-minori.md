# M2 - T14 · Accesso per espositore e minori

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m2-t14-accesso-per-espositore-e-minori` |
| **Dipende da** | M1 - T3, M2 - T4, M2 - T12 |
| **Sblocca** | M7 - T7, M8 - T5, M8 - T11 |

## Obiettivo

Far sì che ogni espositore veda solo il suo stand e che i dati dei minori non escano: regole nel database, provate con due espositori.

## Contesto

- Requisiti minimi trasversali (commessa p. 2): gli espositori non devono vedere i dati dei concorrenti; i dati dei minori devono essere tutelati.
- La matrice di M1 - T3 dice chi vede cosa. L'API è l'unico ingresso ai dati (analisi §5.2), ma la regola non deve dipendere solo dall'API: il database deve rifiutare.
- Allo stand ci sono solo visite anonime. Dei conteggi degli altri stand l'espositore non vede niente, nemmeno aggregato; della classifica (proposta) solo la posizione.
- Minori: nessun dato personale in più. Soglia 14 o 18 anni: ASSUNZIONE, in attesa del parere (D7).
- **Passaporto (aggiornamento del 31/10, `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Se il cliente approva il passaporto la visita è legata al codice del biglietto: nessun account visitatore e nessun dato in più sui minori. Della classifica l'espositore vede solo la sua posizione: provalo con due espositori.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Titolare del trattamento dei dati dei visitatori: **Factory Studios**. Le visite si contano per tutti i biglietti, accrediti stampa compresi; dai minorenni non si raccolgono contatti. Il passaporto non si realizza (risposta del cliente): resta la variante del personale che scansiona il biglietto, quindi nessun dato in più sui minori e nessuna classifica da proteggere. Gli espositori non accedono a Power BI: vedono i loro dati solo nel portale.

**Domande collegate** (testo intero, dall'analisi §11):

- **D7** (nell'elenco al docente del mockup: n. 7): «Minori: nel passaporto il codice del biglietto basta, senza registrazione, data di nascita né consenso dei genitori: tutela abbastanza i minori, o serve il parere del docente di Copyright?»

## Input

| Cosa | Dove |
|---|---|
| Regole | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) |
| Schema e visite | `db/migrazioni/` (schema v1) e la tabella delle visite agli stand (M2 - T12) |
| Visite | `pulito.visita_stand` (M2 - T12), collegamento stand-espositore in `commerciale.contratto` |

## Cosa produrre

- Migrazione con le regole di accesso (sicurezza a livello di riga o viste filtrate: scegli e scrivi il motivo) e i ruoli del database per l'espositore.
- `db/prove/isolamento.sql`: la prova con due espositori.
- `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md`: come funziona, cosa è protetto e come si prova.

## Passi

1. Crea il ramo `m2-t14-accesso-per-espositore-e-minori` da `origin/main` e spingilo.
2. Scegli il meccanismo (sicurezza a livello di riga di PostgreSQL oppure viste che filtrano per espositore) leggendo la documentazione ufficiale. Scrivi la scelta e il motivo nel documento.
3. Implementa: un espositore vede le visite del suo stand e nient'altro; i campi dei minori non compaiono in nessuna vista esposta.
4. Scrivi `db/prove/isolamento.sql` con due espositori d'esempio: A chiede i dati di B e ottiene zero righe o un errore.
5. Rimetti il difetto: togli temporaneamente la regola e controlla che la prova fallisca.
6. Controlla che nessuna vista esposta contenga `email`, nome o fascia d'età di singole persone.
7. Scrivi `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Scrivi il documento. Commit, push e pull request.

## Fatto quando

- Con il ruolo dell'espositore A, le visite dello stand di B sono zero righe o errore.
- Con il ruolo dell'espositore A, le visite del suo stand sono quelle giuste.
- Con la regola tolta la prova fallisce; rimessa passa.
- Nessuna vista esposta ha colonne con email o dati di singole persone.
- Il file `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
psql -f db/prove/isolamento.sql   # comando esatto nel LEGGIMI.md di db/; nessun errore = l'isolamento regge
```

## Cosa NON fare

- Non basare l'isolamento solo sull'API.
- Non dare agli espositori accesso a tabelle: solo a viste o righe filtrate.
- Non usare dati reali di espositori nelle prove: due espositori d'esempio.
- Non decidere la soglia dei minori: ASSUNZIONE, in attesa di D7.

## Dati

Pulito. Lavori sul pulito, ma non carichi dati. Anomalie da rispettare: minori e contatti con email (analisi §9.3): nessun dato personale esce

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Contatti 2025 | 14 minori di 14-17 anni con email | Non devono comparire in nessuna vista esposta |
| Biglietteria | Fascia d'età e provincia di singoli biglietti | Non esposti agli espositori |

## Consegna

- **Ramo:** `m2-t14-accesso-per-espositore-e-minori`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Ogni espositore vede solo il suo stand e i dati dei minori non escono dal database`
- **Pull request:** titolo `M2 - T14 Accesso per espositore e minori`. Nel testo scrivi il meccanismo scelto, come hai provato l'isolamento e cosa resta in attesa (D7).
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T14** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
