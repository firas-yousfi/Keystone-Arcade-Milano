# La presentazione finale è un PowerPoint, con la demo dal vivo in mezzo

Decisione di Firas Yousfi del 7/12/2026 (sera), scritta con l'assistente AI. Stato: `[DECISO]`.
Riguarda M9 - T17. Cambia il **formato** del file, **l'ordine** delle slide e **i colori**; i contenuti sono quelli della scaletta di M9 - T16.

## La scelta

- Il file è `Presentazione finale/presentazione-finale.pptx`, un **PowerPoint**, e non più `mockup-finale.html`. Si presenta così: le slide, poi si passa all'applicazione dal vivo (Alt+Tab) per la demo, poi si torna **nello stesso PowerPoint** per i problemi e la chiusura.
- **Nove slide da presentare**, nell'ordine che ha chiesto Firas: 1 Keystone (chi siamo e cosa vuol dire il nome), 2 il team (sette foto, cosa ha fatto ognuno, come ci siamo divisi il lavoro), 3 cosa ci ha chiesto il cliente e cosa abbiamo consegnato (una prova per riga), 4 come l'abbiamo costruito, 5 le scelte, 6 «Apriamo l'applicazione» (poi la demo), 7 **i problemi gravi trovati e risolti, in una sola slide**, 8 cosa non c'è e cosa proponiamo per il 2027, 9 chiusura.
- **Due file, senza slide nascoste** (scelta di Firas, 7/12 sera, dopo aver approvato la presentazione): `presentazione-finale.pptx` ha solo le nove slide da mostrare, senza collegamenti; `presentazione-finale-piano-b.pptx` ha **tutte** le slide, visibili e in ordine, tredici: le nove più «Le altre scelte» (dopo le scelte) e le schermate di «prima», «durante» e «dopo» (dopo «Apriamo l'applicazione»; nella versione online anche «La fiera adesso»). Il piano B si apre al posto del file principale se la demo dal vivo non parte (M9 - T19): ci si passa dalla slide «Apriamo l'applicazione» e si va avanti in ordine. Nel piano B quella slide dice «Ora vi mostriamo l'applicazione» e la fascia «Dopo le schermate». Prima c'erano quattro slide nascoste dentro il file, e non si capiva perché.
- **I problemi: solo quelli gravi e risolti.** Sono sei degli otto della scaletta (§5): il simulatore contato come visitatori, i contratti non firmati contati come venduti, il costo per contatto, il report Power BI con un 2026 diverso, la richiesta di approvazione che non partiva, il pulsante «Chiedi approvazione» che mancava. Restano fuori il costo per visita (18,43 € contro 18,90 €) e la modifica all'app che non si salvava: risolti, ma meno gravi. L'errore ancora aperto (messaggi dei flussi che possono finire in Spam) non è fra i problemi: sta nella slide «Cosa non c'è» come limite con la proposta, un account di servizio. Le due slide dei problemi di prima sono diventate una, e il posto liberato resta per quello che Firas vorrà aggiungere.
- **Le uscite non si scrivono.** Nelle slide non c'è scritto che mancano le scansioni all'uscita né che le presenze sono una stima: al SAL del 4/12 il cliente ha detto che il QR è letto all'entrata e all'uscita (`docs/lavoro-svolto/M9/esito-sal2.md`). Per questo sono tolte la riga «Le uscite» fra i limiti, la scelta dell'8/11 sulle presenze fra le scelte (al suo posto c'è quella del 16/11 sull'email dei contatti) e le parole «stima» e «stimate» dalle slide e dalle note. **Il sistema però non cambia:** finché non arrivano i dati delle uscite, le presenze si calcolano ancora con la permanenza di 4 ore (decisione dell'8/11), come scrive `esito-sal2.md`. Se il cliente o la commissione lo chiedono, la risposta è quella.
- **Per il 2027 solo proposte vere** (scelta di Firas, 7/12 sera). Nella slide «Cosa non c'è» la colonna di destra ha solo cose che proponiamo al cliente: riprendere passaporto, sconti progressivi e classifica, un account di servizio per i messaggi dei flussi, credenziali personali al posto della chiave condivisa. Sono tolte le domande a cui il cliente non ha ancora risposto (date e listino 2027): restano i valori provvisori di `docs/lavoro-svolto/M9/esito-sal2.md`, che il cliente cambia dalla pagina Gestione quando vuole, ma non sono una proposta e non stanno in slide.
- **I colori sono più sobri** (scelta di Firas dopo aver visto la prima versione, che usava i colori accesi della variante F: viola, magenta e azzurro vivo). Ora: blu notte e verde acqua del logo, celeste per il BID e corallo morbido per il BAD, nessun viola e nessun colore al neon. Resta l'impostazione della variante F (schede di vetro, sfondo scuro con macchie di colore). Gli sfondi sono dieci, diversi fra loro (macchie, griglia, puntini, anelli come l'arco della chiave di volta), perché lo stesso sfondo ripetuto stancava.
- **La chiusura non finisce con un «grazie»** (scelta di Firas, 7/12 sera, dopo aver approvato la presentazione): l'ultima slide chiude con la promessa del progetto, «Un solo sistema per vendere gli stand e capire i numeri. Prima, durante e dopo la fiera.», e si apre alle domande («Ora le vostre domande.»). Nell'ultima slide i nomi stanno su due righe, prima il BID e poi il BAD, senza che un nome vada a capo a metà.
- **Niente scritta in fondo alle slide** («Keystone · ARCADE Milano · presentazione finale · 11 dicembre 2026») e niente numero di slide (con le nascoste al loro posto i numeri avrebbero dei salti). I margini sono gli stessi in tutte le slide: 0,6" in alto, a sinistra, a destra e in basso, e 0,24" fra una scheda e l'altra.
- **Niente collegamenti e lingua.** Nei file non ci sono collegamenti né slide nascoste, quindi niente testo sottolineato o colorato di blu (PowerPoint lo fa con ogni testo che ha un collegamento). Il testo è segnato come italiano e senza controllo ortografico: nomi e sigle (BID, BAD, Keystone, API) non devono avere la riga rossa.

## Perché

- Si presenta con la demo dal vivo in mezzo: serve un file che si apre in PowerPoint, passa alla demo e **riprende dalla slide dove si era**. Con una pagina HTML si doveva tornare a una scheda del browser.
- Il PowerPoint è già il formato del SAL 2 e sta nel repository (`AGENTS.md`, riga di `SAL 2/`).
- Un cliente che deve convincersi vede prima chi siamo e cosa ha chiesto lui, poi il sistema, poi gli errori già corretti: dire solo quelli gravi e risolti mostra controllo, e non lascia in vista cose ancora aperte come se fossero chiuse.
- Un file con le sole slide da mostrare e uno con tutte, visibili, evitano slide nascoste che confondono chi apre il file; senza numero di slide non ci sono salti.

## Cosa cambia

| Dove | Cosa |
|---|---|
| M9 - T17 | Il file è `presentazione-finale.pptx`; l'ordine e i colori sono quelli di sopra. Le prove della task sono adattate al PowerPoint (`unzip -p` al posto di `grep` sull'HTML) |
| M9 - T18 | Lo speech segue le slide nell'ordine sopra e **non finisce con un «grazie»**: chiude con la frase del progetto e passa alle domande. La scaletta di M9 - T16 resta la fonte dei fatti, ma lo speech non dice che mancano le uscite né che la presenza è una stima |
| M9 - T19 | La demo parte da «Apriamo l'applicazione» e finisce tornando alla stessa slide, nello **stesso** PowerPoint (Alt+Tab). Se non parte, si apre `presentazione-finale-piano-b.pptx` e si va avanti con le schermate vere |
| M9 - T20 | Il PowerPoint c'è, in due file: vanno provati tutti e due in sala (carattere Segoe UI, schermo, passaggio alla demo e ritorno, passaggio al piano B). Resta da scrivere il Word per i relatori |
| `AGENTS.md` | La riga di `Presentazione finale/` dice `presentazione-finale.pptx`; la data dell'11/12 dice «presentazione in PowerPoint e demo» |
| `docs/task/README-STATO.md` | La data dell'11/12 dice «presentazione in PowerPoint e demo» |

## Cosa supera

- `2026-12-07-mockup-finale-con-la-grafica-del-sito.md`: vale ancora l'impostazione della variante F, **non** i suoi colori («due colori presi dalle variabili di F»): ora la palette è quella sobria di sopra, con il testo sempre almeno a 4,5:1 di contrasto.
- `2026-12-03-presentazione-finale-e-ordine-di-m9.md`, riga di M9 - T17: il file non è `mockup-finale.html`.

## Come si rifà il file

Il file nasce da uno script che sta in `_fuori-repository/strumenti-mockup/presentazione-finale/` (solo sul computer di Firas, con le foto e il logo). **Se Firas ritocca il PowerPoint a mano, lo script non si riesegue sopra**: come per `SAL 2/presentazione-sal2.pptx`, da quel momento le correzioni si fanno a mano. Per ogni file le versioni sono due, «pronta, non ancora online» (nel repository) e «online» (nella cartella degli strumenti, con la scheda «La fiera adesso» in più e, nel piano B, la slide con la pagina pubblica): dopo M9 - T25 (9/12, ore 11:00) si tiene quella vera e si butta l'altra.

## Cosa non cambia

- I contenuti sono quelli della scaletta di M9 - T16, e ogni numero coincide con la sua prova (`docs/lavoro-svolto/M9/mockup-finale.md`).
- Passaporto e sconti progressivi sono proposte, e la pagina pubblica è «pronta, non ancora online» finché M9 - T25 non lo è.
- `SAL 1/` e `SAL 2/` non si toccano.
