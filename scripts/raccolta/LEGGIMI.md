# Raccolta: dal lavoro svolto al Word per il cliente

```
node scripts/raccolta/raccolta.mjs M1
```

Crea `docs/lavoro-svolto/M1/README-M1.docx`: copertina con logo, indice con i numeri di pagina, un capitolo per ogni file, tabelle, elenchi e codice impaginati, «Pagina X di Y» in fondo. La prima volta: `cd scripts/raccolta && npm install` (le librerie restano in quella cartella).

- **Cosa unisce.** Solo i `.md` di `docs/lavoro-svolto/Mn/`: per primo `riepilogo-Mn.md`, poi gli altri in ordine alfabetico. Non unisce `docs/task/`, che sono istruzioni del team. Se la cartella non ha file `.md` si ferma con un errore e non crea il Word.
- **Cosa lascia fuori.** I controlli interni sul lavoro fra colleghi, elencati per nome in `NON_PER_IL_CLIENTE` dentro `raccolta.mjs` (26/11/2026; dal 2/12/2026 anche `copione-demo.md`, `presentazione-sal.md`, `speech-sal.md`, `istruzioni-demo.md`, `istruzioni-pc-demo.md` e `piano-b-senza-rete.md`, la preparazione della demo, `preparazione-prove-demo.md` e `pulizia-dopo-le-prove.md`, la preparazione delle prove, e dal 3/12/2026 `scaletta-presentazione-finale.md`, `mockup-finale.md`, `speech-presentazione-finale.md`, `istruzioni-demo-finale.md` e `prova-generale-finale.md`, i file interni della presentazione finale; dal 10/12/2026 `prove-di-grafica.md`, `rifinitura-frontend.md` e `pagina-pubblica-online.md`, il lavoro interno sulla pagina pubblica). Un controllo interno nuovo va aggiunto lì.
- **Parti per il solo team.** Dentro un `.md` che va al cliente, quello che è del team (indirizzi dei server e IP, password, controlli interni) sta fra `<!-- solo team -->` e `<!-- fine solo team -->`, scritti esattamente così: nel repository si legge, nel Word non entra (27/11/2026). Per righe intere i due marcatori stanno ciascuno su una riga; dentro una cella di tabella o una frase stanno nella riga. Un marcatore senza il compagno o scritto in un altro modo ferma lo script. Lo script non riconosce da solo cosa è riservato: dopo averlo lanciato, il Word si rilegge.
- **Logo.** Lo legge da `_fuori-repository/LOGO/keystone-logo-ritagliato.png`, che sta solo sul computer di Firas: senza quel file la copertina è senza logo, senza errori. Per questo il Word è ignorato da Git e non va su GitHub: si rigenera con lo stesso comando.
- **Immagini.** Entrano i PNG e i JPEG locali citati nei `.md`; le altre diventano la loro descrizione, con un avviso. Dentro una tabella un'immagine si stringe quanto la sua cella, e nessuna è più alta di 620 pixel (29/11/2026).
- **Indice.** I numeri di pagina sono stimati dalla libreria. Se in Word un numero non torna, tasto destro sull'indice e «Aggiorna campo».
- **Scelta delle librerie.** `docx` 9.15.0 (27/10/2026) costruisce il Word da codice e dà il controllo di copertina, indice, testata e piè di pagina. `markdown-docx` 1.7.1 (11/10/2026) converte da solo, ma espone solo tema e metadati: niente copertina né indice. Il Markdown lo legge `marked` 18.1.2 (26/10/2026).
