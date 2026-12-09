# M9 - T4 · Raccolta M9

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | giovedì 10/12 |
| **Ramo** | `m9-t4-raccolta-m9` |
| **Dipende da** | M9 - T1, M9 - T2, M9 - T5, M9 - T6, M9 - T7, M9 - T8, M9 - T9, M9 - T10, M9 - T11, M9 - T12, M9 - T13, M9 - T14, M9 - T15, M9 - T16, M9 - T17, M9 - T18, M9 - T19, M9 - T20, M9 - T21, M9 - T22, M9 - T23, M9 - T24, M9 - T25, M9 - T26, M9 - T27, M9 - T28, M9 - T29, M9 - T31, M0 - T4 |
| **Sblocca** | nessuna (M9 è l'ultima macrotask) |

## Obiettivo

Scrivere il riepilogo di M9 e produrre `docs/lavoro-svolto/M9/README-M9.docx`, il documento Word per il cliente. Chiude la macrotask: dopo questa task tutti sanno cosa è stato fatto e cosa resta.

## Contesto

- A fine di ogni macrotask il team scrive un file per aggiornare tutti (decisioni, §2 n. 6; analisi §4.1 n. 16). Per il cliente quel file è un Word.
- Il Word unisce i file `.md` di `docs/lavoro-svolto/M9/`: per primo `riepilogo-M9.md` (una pagina scritta qui), poi gli altri in ordine alfabetico. Le istruzioni delle task stanno in `docs/task/` e non vanno al cliente. Lo script è quello di M0 - T4.
- Le scelte motivate stanno già in `docs/decisioni/`: nel riepilogo si richiamano con il nome del file, non si ricopiano.
- Risultati attesi di M9: `decisione-dove-vive-la-soluzione-dopo-il-15-12.md`, `trasloco.md`, `correzioni-app-e-flusso.md`, `controlli-isolamento-e-minori.md`, `pulizia-dopo-le-prove.md`, `selezione-stand-rinnovo.md`, `solleciti-in-ritardo.md`, `risposte-del-cliente-del-4-12.md`, `report-aggiornato.md`, `confronto-dei-numeri.md`, `readme-aggiornato.md`, `esito-sal2.md`, `pagina-di-ingresso.md` e, dal 7/12, `livelli-di-affollamento.md`, `api-affollamento.md`, `pagina-pubblica.md`, `tema-f-pagine-interne.md`, `rifinitura-pagine-interne.md` e `home-e-affollamento-nell-app.md`. I file interni (la preparazione delle prove e della presentazione finale: `pulizia-dopo-le-prove.md`, `scaletta-presentazione-finale.md`, `mockup-finale.md`, `speech-presentazione-finale.md`, `istruzioni-demo-finale.md`, `prova-generale-finale.md`; e il lavoro sulla pagina pubblica: `prove-di-grafica.md`, `rifinitura-frontend.md` e `pagina-pubblica-online.md`, che ha l'impronta del jar e i controlli su Azure) non vanno nel Word: i primi sono già in `NON_PER_IL_CLIENTE` di `scripts/raccolta/raccolta.mjs`, gli ultimi tre li aggiungi tu al passo 4.
- **Novità del 23/11.** La consegna del progetto è venerdì 11/12: la raccolta passa dal 15/12 a giovedì 10/12 (era martedì 8/12 dal 3/12: le task della pagina pubblica chiudono il 9/12), dopo tutte le altre task di M9 e il giorno prima della consegna (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).
- **Novità del 23/11 sera (Firas).** Il riepilogo dice che dopo la consegna dell'11/12 il sistema lo valuta Factory Studios, cosa contiene il pacchetto di consegna (M9 - T2) e che API e database stanno nell'abbonamento Azure for Students di Albert.

- **Novità del 2/12.** M9 - T3 è scartata e M9 - T2 non installa in un altro ambiente: il riepilogo dice che il sistema si consegna funzionante l'11/12, che dal 15/12 app e flussi dell'ambiente Developer non sono raggiungibili e che dopo decide Factory Studios; M9 - T3 si scrive «non fatta: scartata il 2/12».
- **Novità del 4/12 (SAL 2).** Il cliente ha avuto quattro domande (`SAL 2/domande-al-cliente-sal2.md`: codici dei biglietti 2026, date 2027, listino 2027, uscite). Il riepilogo dice cosa ha risposto (rimando a `esito-sal2.md`, non si ricopia), cosa è ancora provvisorio (date, listino, codici) e cosa Firas ha deciso per le uscite; se le uscite non si costruiscono, stanno fra i limiti noti e le proposte per il 2027.

## Input

| Cosa | Dove |
|---|---|
| Lavoro svolto di M9 | i file `.md` di `docs/lavoro-svolto/M9/` |
| Elenco e stato delle task | `docs/task/README-STATO.md` |
| Decisioni della macrotask | `docs/decisioni/` |
| Script | `scripts/raccolta/raccolta.mjs` (M0 - T4) e `scripts/raccolta/LEGGIMI.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/riepilogo-M9.md`: una pagina, in italiano.
- `docs/lavoro-svolto/M9/README-M9.docx`: il Word per il cliente, generato dallo script.

## Passi

1. Crea il ramo `m9-t4-raccolta-m9` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Controlla in `docs/task/README-STATO.md` che tutte le task di M9 siano spuntate. Una task proposta al cliente e non approvata si scrive nel riepilogo come «non fatta, in attesa del cliente». Una task scartata da Firas (M9 - T3 e, se non serve, M9 - T10) si scrive «non fatta: scartata il …».
3. Scrivi `docs/lavoro-svolto/M9/riepilogo-M9.md`: cosa è stato fatto (M9, dopo la consegna), le decisioni prese (con il nome del file in `docs/decisioni/`), i numeri che il cliente può vedere, i limiti noti e cosa resta. Fra i limiti noti metti i punti che nessuna task chiude (elenco in `docs/decisioni/2026-12-03-presentazione-finale-e-ordine-di-m9.md`, sezione 6) e quelli del 7/12 (la soglia del flusso «Allerta soglia padiglione» resta nella sua variabile d'ambiente: `livelli-di-affollamento.md`, «Cosa resta aperto»; il 70% di «affollato» è scritto in tre posti; fino al 18/12 la pagina pubblica dice «nessun dato» a chi non ha l'accesso, perché non ci sono letture vere) e, fra i marcatori «solo team», le regole del firewall di Azure ancora aperte (indirizzo di Andrea Comin, indirizzi dell'hotspot): le toglie Firas dopo l'11/12.
4. Aggiungi `prove-di-grafica.md`, `rifinitura-frontend.md` e `pagina-pubblica-online.md` a `NON_PER_IL_CLIENTE` in `scripts/raccolta/raccolta.mjs` (e alla riga di commento sopra). Lancia lo script: `node scripts/raccolta/raccolta.mjs M9`. Se dopo il 2/12 sono cambiati file di `docs/lavoro-svolto/M8/` (M9 - T6 aggiorna `prova-dopo.md`, M9 - T12 `riconciliazione-numeri.md`), aggiorna prima «Cosa resta» di `riepilogo-M8.md` (dice ancora «contratti di prova da togliere»; resta in una pagina, sotto le 425 parole) e lancia anche `node scripts/raccolta/raccolta.mjs M8`.
5. Apri in Word il Word di M9 e, se l'hai rigenerato, quello di M8: copertina con logo, indice, tabelle leggibili.
6. Cercalo per intero: non devono comparire email o nomi di persone esterne al team, né il nome dello strumento di assistenza. Le email si cercano con `grep -o -E '[A-Za-z0-9._-]+@[A-Za-z0-9.-]+'` sui file `.md` di M9, non con `@` da solo (`@keyframes` e `@import` di `tema-f-pagine-interne.md` non sono email). Nessun indirizzo, nemmeno finto: i file di M9 scrivono gli utenti di prova senza dominio.
7. Commit, push e pull request.

## Fatto quando

- `docs/lavoro-svolto/M9/README-M9.docx` esiste e si apre.
- Il riepilogo sta in una pagina e dice fatto, decisioni, limiti e cosa resta.
- Tutte le task di M9 sono spuntate in `docs/task/README-STATO.md` o motivate nel riepilogo.
- Nessun dato personale nel documento.
- Se i file di M8 sono cambiati, il Word di M8 è rigenerato e «Cosa resta» di `riepilogo-M8.md` non dice più cose già fatte.
- Dopo il merge in `main` il ramo `m9-t4-raccolta-m9` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
node scripts/raccolta/raccolta.mjs M9 && ls -l docs/lavoro-svolto/M9/README-M9.docx
```

## Cosa NON fare

- Non riscrivere i risultati delle altre task: se c'è un errore, si corregge nel file della task e si rilancia lo script.
- Non aggiungere o togliere task dal piano.
- Non ricopiare nel riepilogo il testo delle decisioni.
- Non scrivere dati personali nel documento per il cliente.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t4-raccolta-m9`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente ha il documento di avanzamento di M9, dopo la consegna`
- **Pull request:** titolo `M9 - T4 Raccolta M9`. Nel testo scrivi cosa contiene il riepilogo e cosa non era finito.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T4** …` e aggiungi in fondo alla riga `· fatto il 10/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
