# M8 - T13 · Presentazione del SAL (4 dicembre)

Autore: Firas Yousfi, con l'assistente AI. Data: 2/12/2026. File interno: non va nel Word.

Sette slide per un SAL di 12–15 minuti con la demo dal vivo. Il file PowerPoint è `_fuori-repository/presentazione-sal/presentazione-sal.pptx`: non è nel
repository perché ha il logo e le foto del team (`AGENTS.md`); lo crea `_fuori-repository/presentazione-sal/crea-pptx.mjs`, che legge lo speech da `speech-sal.md` e
lo mette nelle note di ogni slide. Stile da fiera gaming con colori smorzati (non neon): sfondi scuri sfumati, carte con bordo colorato, senza aloni, foto dei relatori nello stesso riquadro rettangolare, tutte riempite allo stesso modo (si ritaglia quello che avanza, senza fasce vuote); nella slide 2 il BAD è magenta e il BID azzurro, in due corsie separate. Le slide 1–5 vanno prima della demo, la 6 e la 7 dopo. Lo speech e le istruzioni per chi porta il PC sono in due Word (`speech-sal.docx` e `istruzioni-pc-demo.docx`, creati da `crea-word.mjs`) nella stessa cartella.

## Slide 1 · ARCADE Milano

*Andrea Comin, 0:45.* Titolo «ARCADE Milano» e «Vendere gli stand, capire i numeri: prima, durante e dopo la fiera». Tre voci: **Prima**, vendita di uno stand dal preventivo al
contratto; **Durante**, affluenza e visite agli stand in tempo reale; **Dopo**, riepilogo all'espositore, confronto fra edizioni, rinnovo.

## Slide 2 · Un database, una definizione per ogni numero

*Andrea Comin, 1:00.* Schema in due corsie. **BAD** (magenta): Power Apps, connector, flussi Power Automate, Power BI. **BID** (azzurro): pagine web e fiera (cruscotto, portale, scansione, varchi, simulatore), API, PostgreSQL con i tre strati grezzo → regole → pulito o quarantena. Tre carte: una definizione per indicatore; ruoli in tabella; strada A (app → connector → API → database).

## Slide 3 · Gli stessi numeri, dalla stessa vista

*Albert, 0:50.* Sei numeri. Visitatori unici **49.441** (2024: 41.434). Presenze **54.619** (45.670). Saturazione **70,8%** (66,1%). Ricavo per m² **171 €** (159 €).
Picco del 20/12/2025 **19.243** alle 13:30, stima a 4 ore. Costo per contatto 2025 **396,28 €** (per visita 18,90 €). Nota: «Vista SQL, Power BI, cruscotto e portale leggono
la stessa definizione.»

## Slide 4 · Dati puliti, persone protette

*Babacar, 0:45.* Tre carte: anomalie gestite (quarantena con il motivo); isolamento (ogni espositore vede solo il suo stand, provato con due espositori); minori (nessun dato
personale, contatti 14–17 in quarantena senza email). Fascia in basso: **378** test automatici, 0 falliti (26/11); ogni task ha il suo ramo e la sua pull request; 7 persone, 3 del
BID e 4 del BAD.

## Slide 5 · Demo dal vivo: tre fasi, tre persone

*Andrea Comin, 0:10.* Tre colonne con la foto di chi parla. **Prima**, Babacar: preventivo da 30.704,40 €, sconto del 15% con approvazione, firma. **Durante**, Andrea Comin:
cruscotto con 19.243 presenze alle 13:30, un avviso per padiglione, visita registrata dal telefono. **Dopo**, Albert Buche Spinu: portale (ognuno vede solo il suo stand), confronto
2024–2025 in Power BI, rinnovi 70 su 88.

## Slide 6 · Cosa non c'è, e cosa succede dopo l'11/12

*Andrea Comin, 0:50.* Limiti noti: il picco è una stima (permanenza di 4 ore non misurata); codici dei biglietti 2026 ipotizzati (una T e cifre); messaggi automatici da un account
personale; blocco dopo 5 password sbagliate in memoria. Dopo la consegna: l'11/12 il repository con le istruzioni per rifare tutto da zero; dal 15/12 l'ambiente Developer si
sospende e app e flussi vanno importati altrove; API e database su Azure, chi li gestisce lo decide Factory Studios.

## Slide 7 · Cosa ci serve da voi

*Albert, 0:40.* Due richieste: (1) il formato dei codici dei biglietti 2026, oggi «T» e cifre; (2) le date ufficiali e il listino 2027, che l'ufficio carica da solo dalla pagina Gestione. Per il futuro, proposte non costruite: passaporto del visitatore e sconti progressivi. «Grazie. Domande?»

## Cosa ho fatto, come l'ho provato, cosa ho deciso, cosa resta aperto

- **Fatto.** Le sette slide, nello stile del SAL 1, con lo speech di `speech-sal.md` nelle note. Le istruzioni per avviare la demo sono in `istruzioni-demo.md`.
- **Provato.** Dal file e non a video: il PowerPoint ha 7 slide, 7 note con il testo, nessun elemento fuori dalla slide e nessun testo sovrapposto a un altro; ogni numero delle slide si
  ritrova nei documenti di prova di M8 (`grep`). **Non l'ho aperto in PowerPoint** (qui non c'è un modo di mostrarlo): le dimensioni dei testi sono una stima, vanno guardate slide per slide.
- **Deciso.** I relatori sono Andrea Comin, Albert Buche Spinu e Babacar Sy (la parte «Prima» era di Andrea Asselle, passata a Babacar il 2/12). Non c'è la domanda su ambiente e licenze dopo il 15/12: dopo l'11/12 ci pensa il cliente. Il tempo: circa 4 minuti di slide e 7–8 di demo, 13 in tutto (massimo 15). La domanda sui codici dei biglietti 2026 sta nella slide 7. Il passaporto e gli sconti sono solo proposte.
  La slide 3 mostra i numeri dalle viste; il confronto con Power BI, cruscotto e portale è in M8 - T4.
- **Aperto.** Aprire le slide in PowerPoint e i due Word in Word (qui non si possono aprire) e correggere dove un testo esce dal riquadro; le prove con il cronometro (slide e demo insieme); riguardare la slide 3
  quando Andrea Comin chiude M8 - T4; una persona che non ha scritto le istruzioni le segue una volta (nome e data nella pull request).
