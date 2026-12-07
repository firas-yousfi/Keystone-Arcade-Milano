# M9 - T19 · Istruzioni per avviare e far vedere la demo finale

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | mercoledì 9/12 |
| **Ramo** | `m9-t19-istruzioni-per-avviare-e-far-vedere-la-demo-finale` |
| **Dipende da** | M9 - T2 (solo il passo 5, la rotazione di password e chiavi), M9 - T5, M9 - T8, M9 - T9, M9 - T16, M9 - T25 (solo per la parte sulla pagina pubblica), M9 - T26 |
| **Sblocca** | M9 - T20, M9 - T4 |

## Obiettivo

Scrivere come si avvia la demo dell'11/12 e come la si fa vedere durante la presentazione finale: ordine di avvio, cosa aprire in ogni parte, cosa si dice vedere, quando passare al piano B, e cosa fare dopo.

## Contesto

- La demo dell'11/12 è la parte «come funziona l'applicazione» della presentazione finale (Firas, 3/12). Si parte dalle istruzioni già usate al SAL 2: `docs/lavoro-svolto/M8/istruzioni-pc-demo.md` (avvio in ordine, schede del browser, durante la presentazione, piano B) e `istruzioni-demo.md`; il copione è `copione-demo.md`.
- **Cosa c'è di nuovo dopo il 4/12 (M9 - T21…T27).** (1) `/` è la home pubblica con l'affollamento: senza accesso, fino al 18/12, dice «Oggi non ci sono ancora dati sull'affollamento» (la fiera è il 18–20/12 e non ci sono letture vere); i livelli si vedono entrando come `demo.staff` e aprendo `/?origine=simulatore&giorno=2025-12-20`, e il simulatore deve aver già girato sul database online. (2) Nell'app c'è la Home con i pulsanti per ruolo e la schermata «Affollamento» (M9 - T26), solo per amministratore e staff. Scrivi dove si aprono, cosa si vede e il valore atteso. La parte sulla pagina pubblica la scrivi quando M9 - T25 è online (mercoledì entro le 11:00): prima fai le parti che non ne dipendono (stato dei dati, firma, avvio, piano B).
- **Cosa cambia rispetto al 4/12, da verificare e scrivere:**
  - M9 - T2 cambia password e chiavi: il piano B (`piano-b-senza-rete.md`, file `piano-b.env` passato in privato), il simulatore, la connessione di Power BI e gli account della demo vanno riprovati con i valori nuovi. Le password nuove non si scrivono nelle istruzioni: si chiedono a Firas in privato.
  - M9 - T5, T8 e T9 correggono l'app e il flusso: se un passo del copione cambia (chi ha approvato, la selezione dello stand dopo il rinnovo, il secondo messaggio dei solleciti), cambia anche qui.
  - **La firma del contratto e la data limite delle vendite (5/12).** L'app firma senza passare nessuna data (`firmaContratto` con l'id del contratto e l'email) e l'API usa la data di oggi del server: se l'edizione ha una data limite delle vendite e oggi è dopo, risponde 409 «Vendite chiuse» (`ServizioContratti.java`). Per il 2026 la data limite è il 3/12/2026 (risposta del cliente C8, 5/11): la imposta il caricamento (`caricamento/commerciale/carica.mjs`) e la usano gli scenari dei test. Il 4/12, al SAL 2, la firma nella demo ha funzionato (Firas, 5/12): **non è scritto come** (un contratto 2027? la data cambiata dalla pagina Gestione?) e nessuno ha riletto il valore sul database vero (Vincenzo, 5/12, ha solo letto i test). Non dare niente per scontato: controlla in sola lettura la data limite del 2026 (pagina Gestione, riga «Fine delle vendite») e quale contratto è stato firmato il 4/12. Se il 2026 è chiuso, la demo dell'11/12 firma un contratto 2027: edizione e listino 2027 ci sono e la data limite 2027 è il 2/12/2027, ma fino al 31/3/2027 c'è la prelazione, quindi si firma il rinnovo per chi ha firmato lo stand nel 2026 (M9 - T6, passo 5, prova che a un altro espositore è bloccato). **Non cambiare la data limite del 2026 per far funzionare la demo**: è la regola del cliente e sta su Azure; si cambia solo col sì di Firas.
  - I dati creati dalla demo del 4/12 devono essere tolti. Controlla con `npm run demo -- --stato` (dalla cartella `caricamento/`, sola lettura) che il database abbia solo i contratti dimostrativi e che Power BI mostri 2 stand, 28 m² e 0,6%. Se non è così, chiedi ad Andrea Asselle di fare la pulizia (sezione «Dopo la demo» di `istruzioni-pc-demo.md`): su Azure ci vuole il sì di Firas. **Mai `npm run demo -- --togli` senza il suo sì.**
  - L'approvatore alla demo e il suo telefono: confermali con Firas (al SAL 2 approvava Andrea Comin).
  - La rete del luogo della presentazione finale non è nota: le istruzioni dicono, in quest'ordine, la rete della sede, l'hotspot, il piano B; l'indirizzo dell'hotspot nel firewall di Azure si apre **solo con il sì di Firas**.
- Il 3/12 pomeriggio i colleghi hanno provato la demo del SAL 2: funzionava tutto e i tempi andavano bene (Firas); i tempi non sono scritti nel repository, quelli della presentazione finale li scrive M9 - T20.
- **`gestione.html` dal vivo.** Per il SAL 2 il copione va bene com'è (Firas, 3/12): la pagina Gestione è «opzionale su richiesta di Firas» (`copione-demo.md`, scheda 6). Per l'11/12 chiedi a Firas se la mostrate; se sì, provala sul browser della demo (non risulta provata in Firefox: `docs/lavoro-svolto/M8/risposte-del-cliente-e-pagina-gestione.md`).
- Le parti da far vedere sono quelle della scaletta (M9 - T16); i relatori li sceglie Firas e l'ordine segue lo speech (M9 - T18).
- Niente password, chiavi, indirizzi email o dati personali nelle istruzioni. I comandi sono quelli già provati, mai inventati. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Le istruzioni del SAL 2 | `docs/lavoro-svolto/M8/istruzioni-pc-demo.md` e `istruzioni-demo.md` |
| Copione, risposte e piano B | `docs/lavoro-svolto/M8/copione-demo.md` e `piano-b-senza-rete.md` |
| Stato dei dati dopo il 4/12 | `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md` e `docs/lavoro-svolto/M8/preparazione-prove-demo.md` |
| Cosa cambia per il cambio di password e chiavi | `docs/lavoro-svolto/M9/trasloco.md` (M9 - T2) |
| Parti da far vedere | `docs/lavoro-svolto/M9/scaletta-presentazione-finale.md` (M9 - T16) |

## Cosa produrre

- `docs/lavoro-svolto/M9/istruzioni-demo-finale.md`: il file unico per chi porta il PC, nello stesso ordine di `istruzioni-pc-demo.md`: il giorno prima (10/12) cosa preparare, la mattina dell'11/12 come si avvia tutto in ordine, le schede e i profili del browser, durante la presentazione cosa apri e cosa si vede in ogni parte, se qualcosa non va, piano B, dopo la demo. Con i numeri attesi in ogni parte.

## Passi

1. Crea il ramo `m9-t19-istruzioni-per-avviare-e-far-vedere-la-demo-finale` da `origin/main` e spingilo.
2. Leggi le istruzioni del SAL 2 e `copione-demo.md`. Scrivi per ogni passo se resta uguale o cambia, e perché.
3. Controlla lo stato dei dati con `npm run demo -- --stato` (dalla cartella `caricamento/`, sola lettura) e scrivi cosa trovi. Se i dati del 4/12 ci sono ancora, scrivi a Firas e ad Andrea Asselle.
4. La firma dell'11/12: leggi la data limite delle vendite del 2026 (sola lettura) e cosa è stato firmato il 4/12. Scrivi in `istruzioni-demo-finale.md` quale contratto si firma l'11/12 (un 2026 se è ancora aperto, altrimenti il rinnovo 2027 del titolare) e provalo dall'app fino alla firma. Il contratto di prova si toglie con Andrea Asselle, col sì di Firas. Se il flusso del copione cambia, scrivi a Firas e a Vincenzo (M9 - T18, lo speech).
5. Dopo il cambio di password e chiavi di M9 - T2, riprova l'avvio in ordine e il piano B con i valori nuovi (chiedili a Firas). Scrivi cosa hai riprovato e cosa no.
6. Scrivi `istruzioni-demo-finale.md`. Fai seguire una volta le istruzioni a una persona che non le ha scritte, senza aiuto: scrivi dove si è bloccata e correggi.
7. Commit, push e pull request. Scrivi a Firas che sono pronte: la prova generale è M9 - T20.

## Fatto quando

- Ogni passo del SAL 2 è confermato o cambiato, con il motivo.
- Lo stato dei dati dopo il 4/12 è scritto (con la data e l'esito di `--stato`).
- È scritto quale contratto si firma l'11/12, con la data limite delle vendite del 2026 letta (e la data in cui l'hai letta); la firma è stata provata dall'app e il contratto di prova è tolto.
- Avvio e piano B sono stati riprovati con le password e le chiavi nuove, oppure è scritto cosa non è stato riprovato.
- Una persona che non ha scritto le istruzioni le ha seguite fino alla demo senza chiedere (nome e data nella pull request).
- Nel file non ci sono password, chiavi, indirizzi email o dati personali.
- Il file `docs/lavoro-svolto/M9/istruzioni-demo-finale.md` c'è.
- Dopo il merge in `main` il ramo `m9-t19-istruzioni-per-avviare-e-far-vedere-la-demo-finale` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '@' docs/lavoro-svolto/M9/istruzioni-demo-finale.md   # 0, tranne il dominio finto del file SQL del piano B se lo riporti
grep -c -i -E 'claude|password *[:=]' docs/lavoro-svolto/M9/istruzioni-demo-finale.md   # 0
```

## Cosa NON fare

- Non toccare Azure, nemmeno il firewall, senza il sì di Firas; non lanciare `npm run demo -- --togli`.
- Non scrivere password o chiavi nelle istruzioni.
- Non cambiare un numero della demo per farlo tornare.
- Non promettere funzioni non fatte.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire. Per la demo si usano solo dati dimostrativi.

## Consegna

- **Ramo:** `m9-t19-istruzioni-per-avviare-e-far-vedere-la-demo-finale`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi porta il PC all'11/12 sa avviare la demo e farla vedere, con i numeri giusti e il piano B`
- **Pull request:** titolo `M9 - T19 Istruzioni per avviare e far vedere la demo finale`. Nel testo scrivi chi ha seguito le istruzioni e cosa hai riprovato dopo il cambio di password.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T19** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
