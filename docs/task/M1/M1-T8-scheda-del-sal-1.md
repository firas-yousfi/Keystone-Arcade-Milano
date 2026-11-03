# M1 - T8 · Scheda del SAL 1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Babacar Sy |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | giovedì 5/11 |
| **Ramo** | `m1-t8-scheda-del-sal-1` |
| **Dipende da** | M1 - T2, M1 - T5, M1 - T6, M1 - T7 |
| **Sblocca** | M1 - T9, M1 - T10 |

## Obiettivo

Preparare la scheda del SAL 1 di venerdì 6/11: la scaletta di 20 minuti, le domande al cliente e al docente stampabili con spazio per le risposte, gli scarti che dichiariamo e cosa si congela.

## Contesto

- Il SAL 1 (cliente e docente presenti) è la presentazione di analisi, processo, schema dati e contratto API; schema e contratto si congelano (commessa p. 2).
- Scaletta del mockup (analisi §13): Stato 1 min, Team 1, Scelte 2, Flusso e API 2, Una giornata in fiera 4, Schermate 3, Numeri e dati 2, Roadmap 2, Proposte e domande 3 = 20 minuti.
- Scarti da dichiarare: la pagina di scansione la costruisce il BID e non il BAD (D3); il brief completo non esiste e gli endpoint li definiamo noi (D2); l'approvazione dei preventivi è semplificata; il collegamento è la strada A (D1); «RBAC» e gli accessi separati sono un requisito nostro; la domanda del brief «in quali giorni il pubblico compra i biglietti» non ha un report: la data d'acquisto c'è in biglietteria, ma non è prevista una vista (decisione del 2/11).
- Nel mockup i numeri delle domande al cliente coincidono con i codici C solo fino al 9: il 10 è C13, l'11 è C10, il 12 è C11, il 13 è C12, il 14 è C14. Nella scheda stampa il codice e il numero del mockup.
- Priorità (analisi §11): P0 bloccante: C1, C2, D1, D2. P1 alta: C3, C4, C5, C6, C7, C8, C9, C13, D3, D4, D5, D6, D7. P2 media: C10, C11, C12, D8, D9. P3 bassa: C14.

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
| Scaletta e cosa si mostra | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §13; `mockup/keystone-arcade-milano.html` |
| Domande | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §11.1 e §11.2 (testo intero qui sotto) |
| Scelte e scarti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4.1, §12.1 |
| Risultati di M1 | `docs/lavoro-svolto/M1/schede-kpi.md`, `operazioni-api.md`, `criteri-di-accettazione.md`, `docs/decisioni/*definizioni-dei-kpi.md` |

## Cosa produrre

- `docs/lavoro-svolto/M1/scheda-sal1.md`, stampabile: (1) scaletta con minuti e chi parla; (2) le 14 domande al cliente in tabella `Codice | N. mockup | Domanda | Priorità | Risposta` con spazio per scrivere; (3) le 9 domande al docente nella stessa forma; (4) gli scarti dichiarati; (5) cosa si congela (schema v1 e contratto API v1) e come.

## Passi

1. Crea il ramo `m1-t8-scheda-del-sal-1` da `origin/main` e spingilo.
2. Scrivi la scaletta di 20 minuti con i minuti di ogni parte e chi parla (i nomi li decidi con Firas).
3. Copia le 23 domande **identiche** nel testo (sono qui sopra) in due tabelle: al cliente e al docente. Aggiungi codice, numero del mockup per il cliente, priorità e una colonna «Risposta» vuota.
4. Scrivi gli scarti dichiarati in sei frasi, ognuna con la sua domanda dove c'è (D1, D2, D3).
5. Scrivi cosa si congela al SAL 1 (schema v1 in M2 - T4, contratto API v1 in M3 - T5) e che dopo il congelamento si cambia solo con l'accordo di Firas.
6. Leggi la scheda ad alta voce con un cronometro: i 20 minuti devono bastare. Se no, taglia.
7. Scrivi `docs/lavoro-svolto/M1/scheda-sal1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Commit, push e pull request.

## Fatto quando

- Le 23 domande ci sono, con il testo intero, il codice e (per il cliente) il numero del mockup.
- La scaletta somma 20 minuti.
- Ci sono i sei scarti e cosa si congela.
- Almeno una persona del team ha fatto la prova a voce con il cronometro.
- Il file `docs/lavoro-svolto/M1/scheda-sal1.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -E '^\| (C|D)[0-9]+ ' docs/lavoro-svolto/M1/scheda-sal1.md   # deve dire 23
```

## Cosa NON fare

- Non cambiare il testo delle domande.
- Il testo di C8, C9, C13, D7 e D8 è stato aggiornato da Firas il 31/10 (data limite delle vendite e passaporto ARCADE): copialo com'è.
- Non aggiungere domande nuove senza Firas.
- Non promettere date o funzioni al cliente.
- Non stampare dati personali.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m1-t8-scheda-del-sal-1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La scheda del SAL 1 ha la scaletta, le domande per cliente e docente e gli scarti dichiarati`
- **Pull request:** titolo `M1 - T8 Scheda del SAL 1`. Nel testo scrivi le domande che hai riordinato o accorpato e perché.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M1 - T8** …` e aggiungi in fondo alla riga `· fatto il 5/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
