# M2 - T8 · Aggancio dei contratti 2024

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | lunedì 9/11 |
| **Ramo** | `m2-t8-aggancio-dei-contratti-2024` |
| **Dipende da** | M0 - T2, M2 - T2, M2 - T4, M3 - T1 |
| **Sblocca** | M2 - T9, M2 - T16 |

## Obiettivo

Collegare gli 88 contratti 2024, che non hanno `id_espositore` né `partita_iva`, all'anagrafica degli espositori, con un metodo che si può rilanciare e un campione verificato. Dove manca la prova il collegamento non si inventa: resta in quarantena (regola Q-COM-06, C11); i tre casi senza prova nel 2025 li ha confermati il cliente il 5/11.

## Contesto

- Nei contratti 2024 mancano `id_espositore` e `partita_iva` in tutti gli 88 (analisi §9.3). Senza il collegamento non si possono confrontare le edizioni né contare i rinnovi (R4: «quali espositori tornano e quali perdiamo»).
- L'aggancio si fa per nome, in tre passi (verificati il 30/10 sui file originali): 65 contratti si agganciano uguagliando i nomi senza maiuscole, punti e spazi (fra questi i 25 scritti tutti in maiuscolo, per esempio «ZENIT STUDIOS S.P.A.»; nell'anagrafica non ce ne sono); altri 14 dopo aver tolto la forma giuridica (S.r.l., S.p.A., APS…); 9 restano con varianti di una lettera e si decidono a mano.
- I 9 residui (analisi, Appendice A), con l'unico candidato a distanza di una lettera: C2024-0001 → ESP013; C2024-0028 → ESP011; C2024-0037 → ESP095; C2024-0046 → ESP006; C2024-0056 → ESP036; C2024-0064 → ESP056; C2024-0081 → ESP035; C2024-0082 → ESP055; C2024-0084 → ESP104. Sei sono presenti nel 2025 con `rinnovo = 1` e lo stesso stand (prova indipendente, ricontrollata sui dati il 2/11): si collegano. Tre (C2024-0028, C2024-0037, C2024-0056) non hanno un contratto 2025: si collegano lo stesso, perché il cliente li ha confermati il 5/11 (domanda 18; sostituisce la decisione del 2/11).
- Il controllo è una prova, non una conferma: il collegamento va comunque verificato a campione. Se esiste una chiave per collegare i contratti all'anagrafica, il cliente può dirlo (C11).
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente ha risposto (domanda 18): nel 2024 l'identificativo non veniva registrato, il collegamento per nome è la strada giusta e il metodo funziona; per i tre casi senza prova nel 2025 (C2024-0028 → ESP011, C2024-0037 → ESP095, C2024-0056 → ESP036) ha indicato lui l'espositore corrispondente, e nessuno dei tre ha rinnovato. Decisione del 5/11: si trattano come confermati dal cliente e si collegano. Gli agganciati sono **88 su 88**; nulla è `da-collegare` né in quarantena (`Q-COM-06` a zero). Nel database il `metodo` dell'aggancio è `conferma_cliente` (valore aggiunto da M2 - T4) con `verificato = true`; nel CSV è `cliente`.

**Domande collegate** (testo intero, dall'analisi §11):

- **C11** (nell'elenco al cliente del mockup: n. 12): «Contratti 2024. Mancano id espositore e partita IVA. Esiste una chiave per collegarli all'anagrafica?»

## Input

| Cosa | Dove |
|---|---|
| Contratti e anagrafica | `dati/originali/ARCADE_Commerciale.xlsx`: foglio `Contratti` (`id_contratto`, `edizione`, `ragione_sociale`, `codice_stand`, `rinnovo`…) e foglio `Espositori` (`id_espositore`, `ragione_sociale`) |
| Tabelle commerciali | `docs/lavoro-svolto/M2/tabelle-commerciali.md` (M2 - T2) e schema v1 (M2 - T4) |
| Casi residui | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`, Appendice A |

## Cosa produrre

- `caricamento/commerciale/aggancio_contratti_2024.csv`: una riga per contratto 2024 con `id_contratto`, `id_espositore`, `metodo` (`nome`, `nome-senza-forma`, `a-mano` con prova, `cliente` per i tre casi confermati il 5/11, `nessuno`) e `verifica` (`ok` o `da-collegare`; per `da-collegare` l'`id_espositore` resta vuoto).
- Lo script che lo produce, ripetibile, nel linguaggio deciso in M3 - T1.
- `docs/lavoro-svolto/M2/aggancio-contratti-2024.md`: metodo, conteggi per passo, i nove casi (sei collegati con la prova, tre in quarantena), esito del campione.

## Passi

1. Crea il ramo `m2-t8-aggancio-dei-contratti-2024` da `origin/main` e spingilo.
2. Primo passo: uguaglia i nomi senza maiuscole, punti e spazi. Scrivi quanti contratti agganci e quanti dei 25 in maiuscolo.
3. Secondo passo: togli la forma giuridica (S.r.l., S.r.l.s., S.p.A., APS, S.a.s., S.n.c.) e riprova solo sui residui.
4. Terzo passo: per i nove residui scrivi il candidato a una lettera di distanza e cerca la prova: stesso stand nel 2025 con `rinnovo = 1`. Con la prova collega (`a-mano`, `ok`); senza prova non collegare, salvo i tre casi che il cliente ha confermato il 5/11 (`cliente`, `ok`); un caso nuovo senza prova: `da-collegare`, `id_espositore` vuoto, quarantena del collegamento (Q-COM-06).
5. Controlla che nessun `id_espositore` sia assegnato a due contratti 2024 (nessun espositore ha più di uno stand) e che ogni `id_espositore` esista nel foglio `Espositori`.
6. Prova incrociata: i contratti 2025 con `rinnovo = 1` devono avere l'espositore agganciato nel 2024.
7. Verifica un campione di almeno dieci contratti a mano (scrivi quali e come).
8. Scrivi `docs/lavoro-svolto/M2/aggancio-contratti-2024.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Scrivi il documento. Commit, push e pull request.

## Fatto quando

- 88 contratti su 88 agganciati: 65 per nome, 14 senza forma giuridica, 6 a mano con prova, 3 con la conferma del cliente (5/11); nessuno `da-collegare`.
- 88 `id_espositore` distinti (nessuno ripetuto) e tutti presenti in `Espositori`.
- Espositori presenti sia nel 2024 sia nel 2025: 70, uguali ai 70 contratti 2025 con `rinnovo = 1`. Contratti 2024 senza un 2025: 18, del valore di 131.210 € (`imponibile_eur`). Contratti 2025 di espositori nuovi: 40, del valore di 195.684 €.
- I tre casi senza prova nel 2025 li ha confermati il cliente il 5/11 (domanda C11): metodo `cliente`, nessuna quarantena.
- Rilanciato lo script, il file è identico.
- Il file `docs/lavoro-svolto/M2/aggancio-contratti-2024.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cut -d, -f2 caricamento/commerciale/aggancio_contratti_2024.csv | tail -n +2 | sort | uniq -d | wc -l   # id_espositore ripetuti: deve dire 0
tail -n +2 caricamento/commerciale/aggancio_contratti_2024.csv | wc -l   # deve dire 88
grep -c 'da-collegare' caricamento/commerciale/aggancio_contratti_2024.csv   # 0 (i tre casi li ha confermati il cliente il 5/11)
```

## Cosa NON fare

- Non modificare l'xlsx originale: l'aggancio sta in un file a parte.
- Non inventare un `id_espositore`: se non c'è la prova né la conferma del cliente, `da-collegare`.
- Non usare l'ordine alfabetico o l'indice di riga per agganciare.
- Non scrivere nel documento nomi di referenti o email.

## Dati

Grezzo. Lavori sui fogli `Contratti` ed `Espositori` in sola lettura. Anomalia da gestire (analisi §9.3, regola «aggancio per nome»)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Commerciale | Contratti 2024 senza `id_espositore` e `partita_iva` (88 su 88) | Aggancio per nome in tre passi, nove casi: sei con la prova, tre confermati dal cliente |
| Commerciale | 25 nomi di contratto 2024 tutti in maiuscolo (nell'anagrafica nessuno) | Si confrontano ignorando le maiuscole |
| Commerciale | Nomi con punto finale o forma giuridica diversa (es. «Bussola Gears.» e «Bussola Gear S.r.l.s.») | Si tolgono punti, spazi e forma giuridica; i residui a mano |

## Consegna

- **Ramo:** `m2-t8-aggancio-dei-contratti-2024`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I contratti 2024 sono collegati agli espositori, e si vede chi è tornato nel 2025 e chi no`
- **Pull request:** titolo `M2 - T8 Aggancio dei contratti 2024`. Nel testo scrivi i conteggi per passo, i nove casi (sei con prova, tre confermati dal cliente) e il campione che hai verificato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T8** …` e aggiungi in fondo alla riga `· fatto il 9/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
