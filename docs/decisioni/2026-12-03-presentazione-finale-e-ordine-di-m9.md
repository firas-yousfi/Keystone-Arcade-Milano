# La presentazione finale dell'11/12, l'ordine delle task di M9 e i buchi rimasti

Preparata da Firas Yousfi con l'assistente AI il 3/12/2026 (sera), dopo `git fetch origin --prune` (`origin/main` = `bd14e37`). Lo stato è quello di `origin/main`, non quello dei messaggi. Le ore delle sei task nuove sono una stima dell'assistente AI, da confermare; persone, ore e date delle task che c'erano già non cambiano.

## 1. Cosa ha deciso Firas (3/12)

- **I documenti del SAL 2 vanno bene così.** I tre file di `SAL 2/` non si rigenerano e non si cambiano. M8 - T13 è spuntata «fatto il 3/12».
- **La presentazione finale è venerdì 11/12**, con la consegna. Le task di M9 si cominciano **dal 4/12, dopo il SAL**, e si fanno **in ordine**: l'ordine è quello delle righe di `README-STATO.md` e delle «Dipende da» (sezione 3).
- **Il mockup finale** è come quelli dei SAL e deve raccontare: chi siamo (tutto il team), cosa abbiamo fatto, le tecnologie usate, le decisioni e gli errori e come li abbiamo risolti; poi si fa vedere come funziona l'applicazione. Lo fa il **BID** (ha meno ore). I relatori saranno tre o quattro: **li sceglie Firas dopo**.
- **Pagina d'ingresso dell'API.** Vincenzo ha scritto che l'indirizzo base risponde «Risorsa non trovata» e ha proposto una `index.html` minima con i link ad accedi, Gestione, portale e cruscotto (circa mezz'ora): la crea lui (M9 - T15).
- **Proposta per il 2027.** La pagina pubblica con l'affollamento dei padiglioni in tempo reale (proposta di Vincenzo) si cita solo nella presentazione finale, fra le proposte: non è una funzione e non entra nel SAL 2 (i documenti del 4/12 non cambiano).

## 2. Le task nuove di M9

| Task | Chi | Ore | Entro | Parte da | Cosa |
|---|---|---|---|---|---|
| M9 - T15 Pagina d'ingresso dell'API | Vincenzo | 1 | 7/12 | dopo il SAL | `index.html` con i link; ripubblicare l'API su Azure solo col sì di Firas |
| M9 - T16 Scaletta e contenuti della presentazione finale | Alessio | 3 | 7/12 | 4/12, dopo il SAL | le sette parti con la fonte di ogni fatto, almeno cinque errori veri; durata da confermare |
| M9 - T17 Mockup finale | Firas | 6 | 8/12 | T16, T12, T14 | `Presentazione finale/mockup-finale.html`, un solo file con foto e logo |
| M9 - T18 Speech della presentazione finale | Vincenzo | 3 | 9/12 | T16, T17, relatori scelti da Firas | una sezione per relatore, con i tempi misurati |
| M9 - T19 Istruzioni per avviare e far vedere la demo finale | Alessio | 3 | 9/12 | T2, T5, T8, T9, T16 | avvio in ordine, cosa aprire in ogni parte, dati dopo il 4/12, password nuove, piano B |
| M9 - T20 Prova generale della presentazione finale | Firas | 3 | 10/12 | T2, T17, T18, T19 | una prova intera con i relatori e il cronometro, Word per i relatori, piano B e video |

Carico del BID in M9 dopo le task nuove: Firas 6 + 3 + 1 (T4), Vincenzo 1 + 3 (+ 2 se parte T10), Alessio 3 + 3 + 2 (T6). Le cartelle e i nomi dei file nuovi sono scritti nelle task: `Presentazione finale/` alla radice, i testi in `docs/lavoro-svolto/M9/`. I file interni della presentazione (scaletta, mockup, speech, istruzioni, prova generale) e `pulizia-dopo-le-prove.md` sono in `NON_PER_IL_CLIENTE` di `scripts/raccolta/raccolta.mjs`: non vanno nel Word di M9.

## 3. L'ordine di lavoro

Le righe di M9 in `README-STATO.md` sono in questo ordine (i codici non cambiano):

1. **Fatte il 3/12:** T1, T7, T11.
2. **Dal 4/12 al 7/12**, in questo ordine: T14 (Albert, esito del SAL), T5 poi T8 (Andrea Asselle), T9 (Babacar), T12 (Andrea Comin), T15 (Vincenzo), T16 (Alessio).
3. **8/12:** T2 (Andrea Comin: dopo T5, T8, T9, T12 e T15) e T17 (Firas).
4. **9/12:** T6 (Alessio, dopo T2: le password cambiano lì), T10 (Vincenzo, solo se Albert gli scrive), T13 (Andrea Comin, dopo T2, T10 e T14), T18 (Vincenzo), T19 (Alessio).
5. **10/12:** T20 (Firas, prova generale), T4 (Firas, raccolta M9).
6. **11/12:** consegna e presentazione finale. M9 - T3 è scartata e sta in fondo.

## 4. Come si sono cercati i buchi, e cosa non si può garantire

Un agente di sola lettura ha letto `docs/lavoro-svolto/M7`, `M8` e `M9`, le decisioni da novembre a dicembre, `README.md` e `AGENTS.md`, e ha confrontato ogni cosa dichiarata aperta («da fare», «da verificare», «non provato», «resta», «limite noto») con le task non spuntate. Le voci che pesano di più le ho rilette nei file (T2, T3, T4, T6, T7, T10, `pulizia-dopo-le-prove.md`, `copione-demo.md`, `domande-al-cliente.md`). **Il controllo trova solo quello che è scritto**: una cosa mai scritta in nessun documento non si può trovare, quindi «nessun buco» non è dimostrabile; è dimostrabile che ogni cosa scritta ha ora una task, un limite noto confermato da Firas o una voce nella sezione 7.

## 5. Buchi chiusi

| Buco | Dove è chiuso |
|---|---|
| L'utente del portale di `P1-A12` (serve alle 1.005 visite; lo script dei dati demo non lo crea) e due note di M9 - T3 (scartata) erano andate perse; la sua password non era fra quelle da cambiare | nota in M9 - T2 e riga in «Fatto quando» |
| Babacar, proprietario di «Scadenze e solleciti» e della «Campagna di rinnovo», non era avvisato del cambio delle chiavi | M9 - T2 |
| Nessuno accende il simulatore per le presenze delle 13:30 (T12, T2) | M9 - T12 (messaggio a Vincenzo nel testo) e M9 - T2 |
| Credito di Azure for Students di Albert per il 18–20/12 «da verificare»; regole del firewall aperte per il 3–4/12 (indirizzo di Andrea Comin, hotspot) | M9 - T2 (`trasloco.md`) e M9 - T4 (riepilogo, solo team) |
| M9 - T6 stava prima del cambio delle password che usa; M9 - T8 non dipendeva da T5; M9 - T10 e T13 non dipendevano da T2, T10 e T14; T5, T8, T9 e T2 non sbloccavano chi li aspetta | «Dipende da» e «Sblocca» corretti |
| La descrizione di M9 - T7 diceva che nel 2027 resta `C2027-0001`: non esiste (`pulizia-dopo-le-prove.md`) | M9 - T7 corretta |
| T5, T8 e T9 chiudevano P3, P5, P8, P7 e il difetto della selezione solo nel loro file; `prova-prima.md` e `riconciliazione-numeri.md` restavano «aperti» | nota in M9 - T5, T8, T9 e T12 |
| `domande-al-cliente.md` dice «non restano domande» ma la slide 7 ne ha due | M9 - T14 |
| Il README non dice se date e listino 2027 sono provvisori o confermati, e M9 - T10 rimandava al README | M9 - T13 |
| `riepilogo-M8.md` dice ancora «contratti di prova da togliere»; il Word di M8 va rigenerato perché M9 - T6 e T12 cambiano file di M8; i Word di M8 e M9 vanno aperti in Word | M9 - T4 |
| `pulizia-dopo-le-prove.md` sarebbe finito nel Word per il cliente: ha i codici dei contratti e i comandi sul database, come `preparazione-prove-demo.md`, che è già esclusa | `NON_PER_IL_CLIENTE` |
| `prova.sh`: l'ultimo esito è del 26/11 | M9 - T15 (i test dell'API si rilanciano) |
| Piano B: Wi-Fi spento, `.pbix` senza rete, comando degli ingressi di oggi; tre video del livello 2 | M9 - T20 (passo 6) |
| La Gestione dal vivo e Firefox non provato | M9 - T19 |
| `README-STATO.md`: data, riga di M9 - T11 che lo script GitHub non leggeva («entro 3/12, la sera»), BOM, riga vuota, tabella delle date | corretti |

## 6. Accettati come limiti noti (Firas li conferma)

Sono già scritti nei documenti indicati; nessuna task li chiude e nessuno li presenta come funzioni.

- I messaggi di «Scadenze e solleciti» arrivano dall'account di chi ha creato il flusso e sono finiti in Spam (P6, `prova-prima.md`): si risolve con un account di servizio, che sceglie il cliente. M9 - T9 lo scrive solo se dipende dal ritardo di P7.
- Lo script dei dati demo non imposta la password agli utenti già esistenti (`prova-dopo.md`, `dati-di-prova.md`): le password si cambiano da Gestione (M9 - T2, passo 5).
- Il blocco dopo cinque tentativi di accesso non è provato su Azure; cosa vede l'ufficio non è controllato (`prova-isolamento-e-minori.md`).
- `POST /api/visite` senza limite, biglietto sconosciuto come risposta valida, tre righe `Q-API-02` che esclude l'ufficio, disdetta non annullabile: scritti in `pagina-di-scansione.md`, nel congelamento delle funzioni e nel README.
- Passaporto, sconti progressivi e pagina pubblica sull'affollamento sono solo proposte; le licenze e l'inquadramento legale del passaporto li pensa il cliente (`risposte-del-cliente-2026-11-26.md`).
- Le istruzioni di `trasloco.md` non sono eseguite da zero in un altro ambiente, e l'importazione con i connettori premium non è mai provata (scelta del 2/12: non si installa niente altrove).
- I documenti di M1 e M2 non sono controllati per intero (`2026-11-29-raccolta-m7.md`); un'app con utenti veri è un'evoluzione a parte.
- I Word di M4–M7 sono controllati dal file, non aperti in Word.
- I totali in € dei contratti 2026 non si possono confrontare: restano due contratti dimostrativi. M9 - T12 rilegge ricavo per m² e costo per contatto.

## 7. Da fare prima del SAL del 4/12 (nessuna task)

Sono controlli del 4/12 mattina, che nessuna task dice di fare:

- `npm run demo -- --stato` (dalla cartella `caricamento/`) **non è stato lanciato** (`pulizia-dopo-le-prove.md`): da chi ha Node; sola lettura.
- L'«approva» con **Andrea Comin non è mai stato provato**: c'è solo il rifiuto del 2/12. Si prova con Andrea Asselle e si toglie il contratto creato.
- **Le prove con il cronometro non sono scritte nel repository** (`copione-demo.md`, sezione 5: i tempi sono «da registrare») e **i tre video del piano B di livello 2 non risultano registrati**: se esistono, vanno scritti.
- Il copione lascia da decidere se la pagina `gestione.html` si mostra dal vivo al minuto 4:00 della parte di Babacar.
- La slide 3 dice che vista, Power BI, cruscotto e portale coincidono: la tabella completa è M9 - T12, del 7/12.

## 8. Non verificato

Non ho aperto Azure, Power Apps, i Word o il PowerPoint; le ore delle task nuove sono una stima; non so chi sia la persona che leggerà il README (M9 - T13) né dove si farà la presentazione dell'11/12 (rete della sede).
