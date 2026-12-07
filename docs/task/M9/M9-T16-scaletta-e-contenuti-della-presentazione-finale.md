# M9 - T16 · Scaletta e contenuti della presentazione finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | martedì 8/12, ore 10:00 |
| **Ramo** | `m9-t16-scaletta-e-contenuti-della-presentazione-finale` |
| **Dipende da** | M8 - T12 |
| **Sblocca** | M9 - T17, M9 - T18, M9 - T19, M9 - T4 |

## Obiettivo

Decidere cosa si racconta nella presentazione finale dell'11/12 e raccogliere, per ogni parte, i contenuti veri con la fonte nel repository. Il mockup finale (M9 - T17) e lo speech (M9 - T18) li prendono da qui, così nessuno scrive a memoria.

## Contesto

- **Nota dell'8/12: la scaletta del 5/12 va aggiornata.** Il file `scaletta-presentazione-finale.md` è già sul ramo di questa task (commit del 5/12, senza pull request): i numeri vanno bene, ma non sa di quello che è successo dopo. (1) La parte 7 dice che la pagina pubblica sull'affollamento è «solo una proposta» e la parte 6 non ha né la pagina pubblica né la Home dell'app: dal 7/12 sono funzioni (M9 - T21…T28) se M9 - T25 è online il 9/12 (`docs/decisioni/2026-12-07-mockup-finale-con-la-grafica-del-sito.md`); martedì non lo sai ancora, quindi scrivi i due casi («online» e «pronta, non ancora online»). (2) La parte 4 non ha le decisioni del 7/12: livelli di affollamento, grafica (variante F) e tema F per le pagine interne. (3) Sulle uscite `esito-sal2.md` c'è dal 7/12: il cliente non ha risposto per iscritto, a voce ha detto che il QR si legge all'entrata e all'uscita, e Firas ha deciso di non cambiare il sistema: togli «da confermare con Albert». (4) La durata proposta (20 minuti, demo 5) la conferma Firas. (5) Se citi il numero dei test, rileggilo: 401 il 7/12. **Scadenza martedì 8/12 ore 10:00**, perché M9 - T17 (Firas) e M9 - T18 (Vincenzo) partono da qui: aggiorna il file, apri la pull request e avvisa Firas.
- La presentazione finale è venerdì 11/12, con la consegna del progetto (Firas, 3/12). Viene dopo il SAL 2 del 4/12, che ha avuto sette slide e una demo di circa 13 minuti (`docs/lavoro-svolto/M8/presentazione-sal.md`). Le task di M9 si cominciano dal 4/12, subito dopo il SAL: questa può partire il 4/12 pomeriggio.
- **Cosa deve raccontare (Firas, 3/12):** chi siamo (tutto il team), cosa abbiamo fatto, le tecnologie usate, le decisioni e gli errori e come li abbiamo risolti; poi si fa vedere come funziona l'applicazione (la demo, M9 - T19).
- La fanno i BID perché hanno meno ore. I relatori sono tre o quattro persone e li sceglie Firas più avanti: per questo la scaletta è per parti, non per persona.
- La durata non è scritta da nessuna parte. Il SAL 2 era di 12–15 minuti. Scrivi nella scaletta una durata proposta e chiedi a Firas di confermarla prima di passarla a Vincenzo (M9 - T18).
- **Gli errori sono quelli veri, e si cercano nei documenti, non si ricordano.** Per esempio: le correzioni dopo la revisione (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`), la riga anomala di 912 scansioni alle 08:00 del 19/12/2025 (`docs/decisioni/2026-11-04-definizioni-dei-kpi.md`), i contratti di prova che facevano divergere «Tre edizioni» (`docs/lavoro-svolto/M8/prova-prima.md`, P9), il costo per contatto da 18,43 € a 18,90 €, i flussi e le prove di M8 (`prova-prima.md`, `prova-durante.md`, `prova-dopo.md`). Per ogni errore: cosa è andato storto, come ce ne siamo accorti, come l'abbiamo risolto, dove sta scritto.
- Le tecnologie si prendono dal `README.md` (sezione architettura), non a memoria.
- Il passaporto e gli sconti progressivi **non sono realizzati**: si citano solo come proposte per il 2027, mai come funzioni.
- **La pagina pubblica con l'affollamento, la Home e la schermata «Affollamento» dell'app** (M9 - T21…T27, decise il 7/12) si fanno fra il 7 e il 9/12: scrivile come funzioni solo se M9 - T25 è online (controlla `docs/task/README-STATO.md`), altrimenti come «pronta, non ancora online». Scrivi anche che fino al 18/12, senza accesso, la pagina dice «nessun dato» (non ci sono letture vere: la fiera è il 18–20/12) e che i livelli si vedono con lo staff e il simulatore. La decisione sui livelli (`docs/decisioni/2026-12-07-livelli-di-affollamento.md`, opzione B) e quella sulla grafica (`docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`) vanno nella parte 4 (decisioni).
- **Uscite.** Il 4/12 il cliente ha detto che il QR del biglietto è letto all'entrata e all'uscita (`docs/lavoro-svolto/M9/esito-sal2.md`, M9 - T14: se non c'è ancora, scrivi «detto al SAL 2, da confermare» e chiedi ad Albert). Il sistema non le usa: la presenza è una stima con permanenza di 4 ore. Nella parte 7 scrivilo come limite e proposta per il 2027, mai come funzione: con le uscite la presenza sarebbe una misura (`docs/decisioni/2026-11-08-presenze-permanenza-capienze.md`, opzione B). Se Firas decide di costruirle, la scaletta lo dice.
- Niente dati personali, nomi o email di persone del cliente, password, chiavi e nomi di strumenti di assistenza (`AGENTS.md`). Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Cosa è stato fatto, per macrotask | `docs/lavoro-svolto/M1/` … `M8/`, i file `riepilogo-M1.md` … `riepilogo-M8.md` |
| Tecnologie e architettura | `README.md` |
| Decisioni | `docs/decisioni/` |
| Errori e limiti | `docs/lavoro-svolto/M8/prova-prima.md`, `prova-durante.md`, `prova-dopo.md`, `riconciliazione-numeri.md`, `congelamento-delle-funzioni.md` |
| Il team e le squadre | `README.md` e `AGENTS.md` |
| Cosa è stato già detto al cliente | `docs/lavoro-svolto/M8/presentazione-sal.md` e `speech-sal.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/scaletta-presentazione-finale.md`, con queste parti, ognuna con tre-cinque righe di contenuto e la fonte (file) di ogni fatto:
  1. **Chi siamo:** tutto il team (sette persone, due squadre), cosa ha fatto ciascuno in una riga.
  2. **Cosa abbiamo fatto:** le tre fasi (prima, durante, dopo) e i numeri che tornano, con i valori delle prove.
  3. **Le tecnologie usate**, ognuna con a cosa serve.
  4. **Le decisioni** più importanti, con il motivo.
  5. **Gli errori e come li abbiamo risolti**, almeno cinque, veri e con la fonte.
  6. **Come funziona l'applicazione:** il filo della demo (rimando a M9 - T19), con la pagina pubblica dell'affollamento e la Home dell'app.
  7. **Cosa non c'è e le proposte per il 2027.**
- In cima, la durata proposta e il tempo per ogni parte, e una riga «Relatori: da decidere (Firas)».

## Passi

1. Crea il ramo `m9-t16-scaletta-e-contenuti-della-presentazione-finale` da `origin/main` e spingilo.
2. Leggi i riepiloghi di M1–M8 e il README. Per ogni parte scrivi il contenuto con la fonte.
3. Per gli errori, cerca nelle decisioni e nelle prove: scrivi solo quelli che trovi scritti, con file e punto.
4. Controlla ogni numero contro la prova da cui viene: se non coincide, scrivi quello della prova e segnala la differenza.
5. Proponi la durata e i tempi per parte. Scrivi a Firas: durata da confermare e relatori da scegliere.
6. Commit, push e pull request.

## Fatto quando

- Le sette parti ci sono, ognuna con la fonte di ogni fatto.
- Ci sono almeno cinque errori veri, ognuno con cosa è andato storto, come è stato risolto e dove sta scritto.
- Ogni numero coincide con la prova da cui viene.
- La durata è proposta e Firas l'ha confermata (o ha dato un'altra).
- Non ci sono dati personali, email, password, chiavi, promesse di funzioni non fatte, né nomi di strumenti di assistenza.
- Il file `docs/lavoro-svolto/M9/scaletta-presentazione-finale.md` c'è.
- Dopo il merge in `main` il ramo `m9-t16-scaletta-e-contenuti-della-presentazione-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '@' docs/lavoro-svolto/M9/scaletta-presentazione-finale.md   # 0
grep -c -i -E 'claude|password *[:=]' docs/lavoro-svolto/M9/scaletta-presentazione-finale.md   # 0
```

## Cosa NON fare

- Non inventare un errore: se non è scritto da nessuna parte, non c'è.
- Non promettere funzioni non fatte (passaporto, sconti progressivi): sono solo proposte. La pagina pubblica e l'affollamento nell'app sono funzioni solo se M9 - T25 è online.
- Non scegliere i relatori: li sceglie Firas.
- Non cambiare i numeri delle prove per farli tornare.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire. Non scrivere nomi di persone del cliente né dati dei minori.

## Consegna

- **Ramo:** `m9-t16-scaletta-e-contenuti-della-presentazione-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La presentazione finale dell'11/12 ha una scaletta con chi siamo, cosa abbiamo fatto, le tecnologie, le decisioni e gli errori`
- **Pull request:** titolo `M9 - T16 Scaletta e contenuti della presentazione finale`. Nel testo scrivi la durata proposta e quali errori hai messo.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T16** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
