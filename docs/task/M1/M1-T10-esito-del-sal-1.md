# M1 - T10 · Esito del SAL 1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m1-t10-esito-del-sal-1` |
| **Dipende da** | M1 - T8 |
| **Sblocca** | M2 - T5, M3 - T9, M4 - T4, M4 - T5, M4 - T7, M5 - T1, M5 - T2, M5 - T3, M7 - T2, M7 - T11, M7 - T12, M8 - T3, M9 - T1, M7 - T13, M8 - T1, M8 - T2 |

## Obiettivo

Scrivere cosa hanno risposto cliente e docente al SAL 1, quali decisioni ne vengono e cosa cambia nel piano. Confermare con il docente le date del SAL 2 e del finale.

## Contesto

- Quasi ogni task successiva aspetta una risposta. Le principali: C2 → M2 - T5 e M5 - T4; C6 → M4 - T5 e M5 - T3; C7 → M5 - T1 e M4 - T7; C8 → M3 - T9 e M4 - T4; C9 e C13 → M7 - T2, M7 - T11 e M7 - T12; C11 → M2 - T8; D1 (strada A) → tutta M3; D4 → M9 - T1.
- Le risposte non date restano IN ATTESA, con chi deve rispondere e entro quando.
- Le date del SAL 2 (13/11) e del finale (4/12) vanno confermate col docente.
- Le modifiche al piano (date, ore, chi fa cosa) le decide Firas: qui si segnalano, non si fanno.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Le risposte scritte del cliente alle 24 domande sono già in `mockup/risposte-del-cliente-sal1.md` e i loro effetti sulle task in `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`: parti da lì. Al SAL scrivi solo quello che si dice a voce e le risposte del docente (D1–D9). Il comando di prova conta le righe C e D (23): le righe N1–N9 delle domande nuove si aggiungono in più.

**Domande collegate** (testo intero, dall'analisi §11):

- **C1** (nell'elenco al cliente del mockup: n. 1): «Visitatori e presenze. Nel Brief le presenze 2025 sono 54.600. Noi contiamo: persone con biglietto 51.259; persone entrate almeno una volta 49.441; presenze giornaliere 55.498 (un abbonamento di tre giorni vale tre volte se entra tre volte). Quale usate?»
- **C2** (nell'elenco al cliente del mockup: n. 2): «Uscite e capienza. I varchi registrano solo gli ingressi. Esistono le uscite? Altrimenti accettate una stima con permanenza media (proponiamo 4 ore, regolabile)? Qual è la capienza di ogni padiglione e chi riceve l'avviso?»
- **C3** (nell'elenco al cliente del mockup: n. 3): «Edizione 2026. Confermate il 18–20 dicembre? Orari di apertura e chiusura?»
- **C4** (nell'elenco al cliente del mockup: n. 4): «Costo per contatto. Va bene: costo = importo del contratto dello stand, contatto = visita (scansione del QR)?»
- **C5** (nell'elenco al cliente del mockup: n. 5): «Ricavo per m² e saturazione. Ricavo senza le sponsorizzazioni, saturazione in m² venduti: va bene?»
- **C6** (nell'elenco al cliente del mockup: n. 6): «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?»
- **C7** (nell'elenco al cliente del mockup: n. 7): «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?»
- **C8** (nell'elenco al cliente del mockup: n. 8): «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?»
- **C9** (nell'elenco al cliente del mockup: n. 9): «Biglietto 2026. Ha un QR leggibile da telefono e un codice leggibile dal visitatore, da inserire nella pagina del passaporto? Il Family ha un codice per persona?»
- **C10** (nell'elenco al cliente del mockup: n. 11): «Pianta degli stand. Esiste una pianta grafica o delle coordinate?»
- **C11** (nell'elenco al cliente del mockup: n. 12): «Contratti 2024. Mancano id espositore e partita IVA. Esiste una chiave per collegarli all'anagrafica?»
- **C12** (nell'elenco al cliente del mockup: n. 13): «Dati. Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (analisi §9.3)? A che servono i codici SCUOLA e STUDENTI?»
- **C13** (nell'elenco al cliente del mockup: n. 10): «Il passaporto ARCADE, al posto di punti, premi, sorteggio e app visitatore: ogni stand espone un QR, il visitatore si identifica con il codice del biglietto e ogni stand visitato vale un timbro. Siete d'accordo con uno sconto sul biglietto 2027 in base agli stand visitati, con quali percentuali e quale tetto (proposta: 5%, 10%, 15%)? La vostra biglietteria può accettare codici sconto generati da noi, come già fa con EARLY10? Gli espositori accettano di esporre un cartello con il QR? Per i primi tre stand di ogni classe di dimensione vanno bene il titolo, la precedenza nella scelta dello stand 2027 e uno sconto sul rinnovo, e quanto vale lo sconto? Possiamo aggiungere tre righe sulla scansione degli stand all'informativa privacy del biglietto, e chi è il titolare del trattamento? Restano le altre proposte (analisi §4.2): sconti per rinnovo e più stand, percentuale sugli stand migliori. Siete d'accordo? Con quali vincoli?»
- **C14** (nell'elenco al cliente del mockup: n. 14): «Riferimenti e-mail per lo stato settimanale.»
- **D1** (nell'elenco al docente del mockup: n. 1): «Conferma della strada A: Power Apps → custom connector → API Spring Boot → PostgreSQL.»
- **D2** (nell'elenco al docente del mockup: n. 2): «Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1?»
- **D3** (nell'elenco al docente del mockup: n. 3): «La pagina di scansione la costruisce il BID e non il BAD, come scrive la commessa: è accettabile?»
- **D4** (nell'elenco al docente del mockup: n. 4): «Dove deve vivere la soluzione dopo il 15/12 (tenant, ambiente gestito, licenze premium)?»
- **D5** (nell'elenco al docente del mockup: n. 5): «Hosting dell'API in HTTPS: ci sono indicazioni o strumenti messi a disposizione?»
- **D6** (nell'elenco al docente del mockup: n. 6): «La conversione da OpenAPI 3 a 2.0 per il custom connector: strumento o scrittura a mano?»
- **D7** (nell'elenco al docente del mockup: n. 7): «Minori: nel passaporto il codice del biglietto basta, senza registrazione, data di nascita né consenso dei genitori: tutela abbastanza i minori, o serve il parere del docente di Copyright?»
- **D8** (nell'elenco al docente del mockup: n. 8): «Sconto sul biglietto 2027 in base agli stand visitati: rientra nelle esclusioni dell'art. 6 del DPR 430/2001 (lettera c o c-bis), anche se dipende dalle visite e non da un nuovo acquisto? Oppure è un concorso a premio, con cauzione e comunicazione al Ministero?»
- **D9** (nell'elenco al docente del mockup: n. 9): «Licenza per chi guarda i report Power BI.»

## Input

| Cosa | Dove |
|---|---|
| Scheda con le risposte | `docs/lavoro-svolto/M1/scheda-sal1.md` (M1 - T8), compilata durante il SAL 1 |
| Elenco task | `docs/task/README-STATO.md` |

## Cosa produrre

- `docs/decisioni/<data>-esito-sal1.md`: una tabella con le 23 domande (`Codice | Risposta | Chi | Data | Cosa sblocca`), le decisioni prese, i punti in attesa, i cambi di piano da fare.
- `docs/lavoro-svolto/M1/esito-del-sal-1.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Durante il SAL 1 (venerdì 6/11) scrivi le risposte sulla scheda stampata.
2. Crea il ramo `m1-t10-esito-del-sal-1` da `origin/main` e spingilo.
3. Trascrivi le risposte in tabella, con le parole del cliente tra virgolette. Una risposta vaga si segna «da chiarire».
4. Per ogni risposta scrivi quali task sblocca (usa l'elenco del Contesto).
5. Chiedi al docente le date del SAL 2 e del finale e scrivi la risposta.
6. Scrivi in fondo i cambi di piano che servono e passali a Firas: non modificare tu `docs/task/README-STATO.md`.
7. Scrivi `docs/lavoro-svolto/M1/esito-del-sal-1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Commit, push e pull request.

## Fatto quando

- Tutte le 23 domande hanno una riga: risposta oppure «in attesa» con chi e entro quando.
- Date del SAL 2 e del finale confermate o corrette.
- Per ogni risposta c'è la task che sblocca.
- Firas ha letto i cambi di piano proposti.
- Il file `docs/lavoro-svolto/M1/esito-del-sal-1.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -E '^\| (C|D)[0-9]+ ' docs/decisioni/*esito-sal1.md   # deve dire 23
```

## Cosa NON fare

- Non interpretare risposte vaghe: riportale e segnale da chiarire.
- Non cambiare priorità, date o ore delle task.
- Non cambiare le definizioni dei KPI: decide il team.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t10-esito-del-sal-1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le risposte del cliente e del docente al SAL 1 sono scritte, con le decisioni e le task che sbloccano`
- **Pull request:** titolo `M1 - T10 Esito del SAL 1`. Nel testo scrivi le risposte che cambiano il piano e quelle ancora in attesa.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T10** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
