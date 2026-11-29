# M8 - T9 · README finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | giovedì 3/12 |
| **Ramo** | `m8-t9-readme-finale` |
| **Dipende da** | M8 - T3, M8 - T4, M8 - T5, M8 - T6, M8 - T7, M8 - T8, M9 - T1 |
| **Sblocca** | nessuna |

## Obiettivo

Scrivere il README finale del repository: architettura, scelte, strada A, nota onesta sulle licenze e limiti noti. È quello che il cliente e il docente leggono per primo.

## Contesto

- La commessa chiede un unico repository con README che motiva le scelte (commessa p. 3; decisioni §10). Il README che c'è oggi è solo l'ingresso (M0 - T1).
- Scelte da spiegare: un solo database PostgreSQL; Power BI sulle viste; strada A (Power Apps → connector → API Spring Boot → PostgreSQL); architettura a strati (grezzo → regole → pulito o quarantena); ruoli in tabella; BAD per Power Platform, BID per dati e web; pagina di scansione al BID (scarto dichiarato).
- Nota onesta sulle licenze (analisi §5.4, decisioni §5): il Developer Plan è per sviluppo e test e non per la produzione; in produzione gli utenti del back-office servono con licenze Power Apps premium; chi possiede i flussi serve una licenza (meglio un account di servizio); per condividere i report con ospiti esterni serve Power BI Pro o PPU, oppure una licenza gratuita con contenuto in una capacità Fabric F64 o superiore; fuori da Microsoft si pagano il database PostgreSQL e dove gira l'API. Le cifre dei piani non sono verificate.
- Limiti noti: ambiente Developer sospeso dal 15/12/2026; chiave condivisa del connector meno sicura delle chiavi personali; la permanenza media è una stima (le capienze sono ufficiali dal 26/11); app visitatore solo nel mockup.
- Niente nome di strumenti di assistenza nel README. Chi ha fatto cosa: i nomi del team sono in `docs/task/README-STATO.md`.
- **Novità del 23/11 sera (Firas).** La consegna del progetto è l'11/12 e dopo il 15/12 sarà Factory Studios a valutare come usare il sistema. Nei limiti noti scrivi che dopo la consegna non lo gestiamo noi, e che API e database stanno nell'abbonamento Azure for Students di Albert (il 16/11 il credito era di circa 79 € e il piano B1 costa circa 11,83 € al mese, quindi circa sei mesi e mezzo se il resto sta nelle offerte gratuite: `docs/decisioni/2026-11-16-regione-e-pubblicazione-dell-api-vera.md` §5; corretto il 26/11, era scritto «8,5 mesi»): chi li paga e li gestisce lo decide Factory Studios. Il README rimanda alle istruzioni di consegna di M9 - T2 (`docs/lavoro-svolto/M9/trasloco.md`, 8/12).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Nel README finale dichiara i limiti noti: la disdetta dei contratti firmati non è nella prima versione (fino a 90 giorni dall'apertura l'acconto si trattiene, dopo si deve l'intero importo); il passaporto non è realizzato (proposta per il futuro); l'aliquota IVA è un parametro da confermare; i crediti aperti di edizioni passate non generano solleciti; la biglietteria 2026 arriva a fine giornata. Licenze: i report Power BI li consultano poche persone interne a Factory Studios (direzione e ufficio commerciale), mai gli espositori. Titolare del trattamento dei dati dei visitatori: Factory Studios.
- **Novità del 26/11 per Andrea Comin (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** **Supera la nota del 5/11 sui limiti.** La disdetta c'è (pagina Gestione); l'IVA è confermata al 22% e si cambia sul singolo contratto; le capienze sono ufficiali; le vendite del giorno non fermano le presenze (il passaggio accettato conta subito e la sera si completa); il listino lo carica l'ufficio commerciale e gli utenti l'amministratore, dalla pagina `gestione.html`: raccontala fra le parti del sistema. Limiti noti nuovi: il blocco dopo 5 password sbagliate sta in memoria (chi conosce l'email di un amministratore può tenerlo fuori 15 minuti); un biglietto che si scopre del giorno sbagliato solo la sera non viene scartato; la permanenza di 4 ore è una stima dichiarata. I crediti delle edizioni passate senza solleciti sono una scelta confermata dal cliente, non un limite.
- **Correzione del 26/11 sera per Andrea Comin.** Fra i limiti noti c'è anche il formato dei codici dei biglietti 2026, che la pagina di scansione presume (`T` e cifre, `docs/lavoro-svolto/M7/pagina-di-scansione.md`, «Cosa resta aperto» 1).
- **Novità del 27/11 per Andrea Comin (Firas): l'aggiornamento del report Power BI passa a te**, perché Albert non ha più task. Quando Andrea Asselle ti avvisa che i contratti di prova sono stati tolti (M8 - T6), e comunque prima della demo del 4/12:
  1. apri `power-bi/arcade-direzione.pbix` con Power BI Desktop e premi «Aggiorna» (la password di `ruolo_analisi` non va nel file né nel repository);
  2. controlla che «Contratti 2026» e «Tre edizioni» mostrino quello che dicono i testi (2 stand, 28 m², 0,6%);
  3. salva il file stando sulla pagina «Visitatori e presenze» (il 27/11 si apriva su «Controllo», una pagina di verifica);
  4. committa il `.pbix`, spingi e apri la pull request.
- **Novità del 29/11 per Andrea Comin (raccolta di M7, `docs/decisioni/2026-11-29-raccolta-m7.md`): finire il confronto dei numeri prima della demo** (le ore e la data della task non cambiano). In `docs/lavoro-svolto/M8/riconciliazione-numeri.md` i valori sono ripresi da controlli precedenti: non c'è stata una nuova lettura del database né un aggiornamento di Power BI. Quando aggiorni il report qui sopra:
  1. leggi gli stessi indicatori nelle viste, in Power BI, nel cruscotto e nel portale sull'ambiente pubblicato (i valori attesi sono nel «Fatto quando» di M8 - T4) e aggiungi al documento la tabella `KPI | edizione | vista SQL | Power BI | cruscotto | portale | differenza`. Per cruscotto e portale servono l'utente staff di prova e quello del portale di `P1-A12`: le password si chiedono ad Alessio in privato;
  2. scrivi `db/prove/riconciliazione.sql`, la query che estrae dalle viste i valori della tabella: M8 - T4 la chiede e non c'è;
  3. correggi due frasi superate del documento: i contatti sono uno per indirizzo **e per espositore**, non le «persone diverse» (`V020`); la saturazione conta solo i contratti **firmati**, non tutti i «non annullati» (`V018`).

## Input

| Cosa | Dove |
|---|---|
| Scelte e motivi | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md`; `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §4, §5, §6, §12; `docs/decisioni/` |
| Cosa c'è e come si avvia | `docs/lavoro-svolto/M2/`, `docs/lavoro-svolto/M3/`, `docs/lavoro-svolto/M4/`, `docs/lavoro-svolto/M5/`, `docs/lavoro-svolto/M6/`, `docs/lavoro-svolto/M7/`, `db/LEGGIMI.md`, `api/arcade/LEGGIMI.md` |
| Prove e numeri | `docs/lavoro-svolto/M8/` (T4–T8) e `docs/decisioni/*congelamento-delle-funzioni.md` |

## Cosa produrre

- `README.md` alla radice, sostituendo quello iniziale: cos'è, architettura (con un diagramma), le scelte e i motivi, come si avvia ogni parte, come si verificano i numeri, nota sulle licenze, limiti noti.
- `docs/lavoro-svolto/M8/readme-finale.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m8-t9-readme-finale` da `origin/main` e spingilo.
2. Parti da `README.md` di M0 - T1 e dalle decisioni: scrivi cos'è ARCADE Milano e le tre fasi.
3. Disegna l'architettura (diagramma Mermaid) con i quattro percorsi dei dati (prima, durante, gli stand, dopo) e le scelte.
4. Per ogni scelta scrivi il motivo in due righe e rimanda al file di `docs/decisioni/`.
5. Spiega come si avvia ogni parte (database, API, simulatore, pagine web, app, flussi, report) con i comandi che si trovano nei `LEGGIMI.md`.
6. Scrivi la nota onesta sulle licenze e i limiti noti.
7. Fai leggere il README a una persona che non conosce il progetto: deve capire cosa fa e come si avvia in dieci minuti. Correggi dove si blocca.
8. Scrivi `docs/lavoro-svolto/M8/readme-finale.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Commit, push e pull request.

## Fatto quando

- Il README ha: cos'è, architettura con diagramma, scelte con i motivi, come si avvia, come si verificano i numeri, licenze, limiti.
- Ogni scelta rimanda al file di `docs/decisioni/`.
- Una persona che non conosce il progetto ha capito cosa fa e come si avvia in dieci minuti (nome e data nella pull request).
- Nel README non ci sono password, chiavi o nomi di strumenti di assistenza.
- Il report Power BI è aggiornato dopo la pulizia dei contratti di prova e si apre su «Visitatori e presenze».
- Il file `docs/lavoro-svolto/M8/readme-finale.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m8-t9-readme-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c -i -E 'licenz' README.md   # almeno 1
grep -c 'mermaid' README.md   # almeno 1
```

## Cosa NON fare

- Non mettere password, chiavi o indirizzi interni nel README.
- Non scrivere cifre delle licenze che non hai verificato.
- Non nascondere i limiti.
- Non scrivere nomi o email di persone esterne al team.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m8-t9-readme-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il README spiega cosa fa il sistema, come si avvia, le scelte fatte e i limiti, con una nota onesta sulle licenze`
- **Pull request:** titolo `M8 - T9 README finale`. Nel testo scrivi chi ha letto il README da zero, dove si è bloccato e cosa hai cambiato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M8 - T9** …` e aggiungi in fondo alla riga `· fatto il 3/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
