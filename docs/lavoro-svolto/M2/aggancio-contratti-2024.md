# M2 - T8 · Aggancio dei contratti 2024

Autore: Albert Buche Spinu (BAD) · fatto il 9/11/2026 · ramo `m2-t8-aggancio-dei-contratti-2024`

Gli 88 contratti 2024 non hanno `id_espositore` né `partita_iva` (analisi §9.3, regola Q-COM-03). Ora sono collegati
all'anagrafica degli espositori: **88 su 88**, nessuno da collegare. Con il collegamento si confrontano le edizioni e si
vede chi è tornato nel 2025 e chi no (R4).

## Cosa ho fatto

- `caricamento/commerciale/aggancio-contratti-2024.mjs`: lo script, in Node.js come gli altri adattatori (decisione del
  2/11). Legge in sola lettura i fogli `Contratti` ed `Espositori` di `dati/originali/ARCADE_Commerciale.xlsx`, aggancia,
  fa i controlli e scrive il CSV solo se tornano tutti. Non usa il database e non installa niente: l'xlsx è un archivio
  zip di file XML e si apre con i moduli di Node (`node:fs`, `node:zlib`), come aveva fatto M1 - T4. Stampa solo codici e
  conteggi, mai nomi di aziende o di persone.
- `caricamento/commerciale/aggancio_contratti_2024.csv`: una riga per contratto 2024, con `id_contratto`,
  `id_espositore`, `metodo` e `verifica`, in ordine di `id_contratto`.
- Spuntato `M2 - T8` in `docs/task/README-STATO.md`.

Si rilancia così, dalla cartella `caricamento` (serve solo Node 20 o successivo):

```
node commerciale/aggancio-contratti-2024.mjs              # aggancia, controlla e scrive il CSV
node commerciale/aggancio-contratti-2024.mjs --campione   # in più stampa i dieci contratti da verificare a mano
```

## Il metodo, in tre passi

1. **Nome** (Q-COM-04). I due nomi, del contratto e dell'anagrafica, si confrontano in minuscolo e senza punti, spazi e
   altra punteggiatura. Si aggancia solo se il nome corrisponde a **un solo** espositore.
2. **Nome senza forma giuridica** (Q-COM-05), solo sui contratti rimasti. In fondo al nome si toglie la forma giuridica
   (`S.r.l.`, `S.r.l.s.`, `S.p.A.`, `APS`, `S.a.s.`, `S.n.c.`, anche senza punti, come `srl` e `srls`), poi si
   confronta come al passo 1. Prima della forma ci vuole uno spazio o una virgola: un nome che finisce per «…sas» non
   perde le ultime lettere.
3. **I nove residui** (Q-COM-06). Per ognuno lo script controlla che il candidato dell'analisi (Appendice A) sia
   **l'unico** espositore a una lettera di distanza, poi cerca la prova: un contratto 2025 dello stesso espositore,
   sullo stesso stand, con `rinnovo = 1`.
   - Con la prova: `a-mano`, `ok`.
   - Senza prova ma confermato dal cliente il 5/11 (domanda C11, n. 18; `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`): `cliente`, `ok`.
   - Senza prova e senza conferma: `nessuno`, `da-collegare`, `id_espositore` vuoto (quarantena del solo collegamento,
     mai del contratto). Oggi non succede; lo script lo sa fare per un caso nuovo.

Non si usa mai l'ordine alfabetico né il numero di riga.

## I conteggi

| Passo | Metodo nel CSV | Contratti |
|---|---|---|
| 1. Nome | `nome` | 65, di cui 25 scritti tutti in maiuscolo |
| 2. Nome senza forma giuridica | `nome-senza-forma` | 14 |
| 3. A mano, con la prova nel 2025 | `a-mano` | 6 |
| 3. Confermati dal cliente il 5/11 | `cliente` | 3 |
| Da collegare | `nessuno` | 0 |
| **Totale** | | **88** |

## I nove casi

| Contratto 2024 | Stand | Candidato a una lettera | Prova nel 2025 | Esito |
|---|---|---|---|---|
| C2024-0001 | P1-B10 | ESP013 | sì | `a-mano`, `ok` |
| C2024-0028 | P1-B14 | ESP011 | no, nessun contratto 2025 | `cliente`, `ok` |
| C2024-0037 | P1-B08 | ESP095 | no, nessun contratto 2025 | `cliente`, `ok` |
| C2024-0046 | P3-B10 | ESP006 | sì | `a-mano`, `ok` |
| C2024-0056 | P3-A01 | ESP036 | no, nessun contratto 2025 | `cliente`, `ok` |
| C2024-0064 | P1-C10 | ESP056 | sì | `a-mano`, `ok` |
| C2024-0081 | P2-B06 | ESP035 | sì | `a-mano`, `ok` |
| C2024-0082 | P1-C14 | ESP055 | sì | `a-mano`, `ok` |
| C2024-0084 | P1-B13 | ESP104 | sì | `a-mano`, `ok` |

Per tutti e nove lo script ha trovato **un solo** espositore a una lettera di distanza, ed è il candidato dell'analisi.
I tre senza prova non hanno rinnovato: l'espositore l'ha indicato il cliente. La task, nella parte «Cosa produrre», li
chiamava ancora «in quarantena»: era la decisione del 2/11, sostituita il 5/11.

## Chi è tornato nel 2025

| | Contratti | `imponibile_eur` |
|---|---|---|
| Espositori presenti nel 2024 e nel 2025 | 70, uguali ai 70 contratti 2025 con `rinnovo = 1` | |
| Contratti 2024 di espositori che non tornano nel 2025 | 18 | 131.210 € |
| Contratti 2025 di espositori nuovi | 40 | 195.684 € |

## Come l'ho provato

**Sui dati veri** (9/11/2026, Git Bash su Windows, dalla cartella del repository):

| Controllo | Esito |
|---|---|
| I controlli dello script (conteggi per passo, i nove candidati unici a una lettera, nessun `id_espositore` ripetuto, tutti presenti in `Espositori`, prova incrociata con il 2025, chi torna e chi no) | Tutti `ok`; «Scritto … (88 righe)» |
| Comando di prova della task: `id_espositore` ripetuti | 0 |
| Comando di prova della task: righe del CSV | 88 |
| Comando di prova della task: `grep -c 'da-collegare'` | 0 |
| Rilancio: copia del CSV in `/tmp/prima.csv`, CSV cancellato, script rilanciato, `cmp` con la copia | identico |
| `sha256sum -c SHA256SUMS.txt` in `dati/originali/` dopo i lanci | 7 `OK` su 7 |

La prova incrociata va nei due sensi: ogni contratto 2025 con `rinnovo = 1` ha l'espositore agganciato nel 2024, e ogni
espositore del 2024 che ha un contratto 2025 ha `rinnovo = 1`. È una prova indipendente dal nome, perché `rinnovo` e
`id_espositore` del 2025 li ha scritti il cliente.

**Una prova sbagliata prima di quella giusta.** La prima prova del rilancio era `node … > /dev/null` seguito da `cmp`, e
diceva «identico». Ma Git Bash ha risposto `stdout is not a tty`: con l'uscita mandata in `/dev/null` lo script non era
partito, e `cmp` aveva confrontato il file vecchio con sé stesso. L'ho rifatta cancellando prima il CSV: se lo script
non lo riscrive, `cmp` non trova il file e fallisce.

**Campione verificato a mano.** Dieci contratti, scelti dallo script con `--campione` (per ogni metodo i primi in ordine
di codice: tre per nome, di cui uno in maiuscolo, tre senza forma giuridica, due a mano, due del cliente). Per ognuno ho
confrontato `ragione_sociale` nel foglio `Contratti` con quella dell'espositore agganciato nel foglio `Espositori`, su una
copia dell'xlsx fuori dal repository: in tutti e dieci è la stessa azienda. I nomi non sono scritti qui.

| Contratto 2024 | Espositore | Metodo | Cosa cambia fra i due nomi | Esito |
|---|---|---|---|---|
| C2024-0004 | ESP066 | `nome` | solo le maiuscole (contratto tutto in maiuscolo) | stessa azienda |
| C2024-0002 | ESP034 | `nome` | niente | stessa azienda |
| C2024-0003 | ESP029 | `nome` | niente | stessa azienda |
| C2024-0007 | ESP072 | `nome-senza-forma` | nel contratto manca «S.r.l.» | stessa azienda |
| C2024-0015 | ESP060 | `nome-senza-forma` | nel contratto manca «S.r.l.» | stessa azienda |
| C2024-0020 | ESP065 | `nome-senza-forma` | nel contratto manca «S.r.l.» | stessa azienda |
| C2024-0001 | ESP013 | `a-mano` | una «s» in più nel contratto, e manca la forma giuridica | stessa azienda |
| C2024-0046 | ESP006 | `a-mano` | una «s» in più nel contratto, e manca la forma giuridica | stessa azienda |
| C2024-0028 | ESP011 | `cliente` | una «s» in più nel contratto, e manca la forma giuridica | stessa azienda |
| C2024-0037 | ESP095 | `cliente` | una «s» in più nel contratto, e manca la forma giuridica | stessa azienda |

Per i due `a-mano` il contratto 2025 sullo stesso stand con `rinnovo` vero non l'ho cercato a mano: lo trova lo script
(«prova 2025: sì» per tutti e sei gli `a-mano`). Per i due `cliente` l'espositore è quello indicato nella task, dalla
risposta del cliente del 5/11.

## Cosa ho deciso

- **Niente libreria per l'xlsx.** Nessun adattatore legge già un xlsx e `caricamento/package.json` ha solo `pg`: leggere
  l'XML con i moduli di Node evita di cambiare le dipendenze di tutti. Lo script legge solo testo e numeri; date e
  formati non servono all'aggancio.
- **Niente database.** La task chiede il CSV; lo carica M2 - T9 in `commerciale.aggancio_contratto_2024`. Così lo script
  si rilancia senza Docker acceso.
- **Il CSV si scrive solo se tutti i controlli tornano**, compresi i numeri della task. Se i dati cambiano (per esempio
  un file nuovo del cliente) lo script si ferma e dice cosa non torna, invece di scrivere un aggancio diverso senza
  dirlo.
- **Lo script non si fida della tabella dei nove casi**: controlla che ogni candidato sia l'unico a una lettera (sul
  nome normalizzato e su quello senza forma giuridica) e cerca la prova nei dati. La conferma del cliente vale solo dove
  la prova manca.
- **Forma giuridica:** oltre a quelle di Q-COM-05 tolgo `S.a.s.` e `S.n.c.`, come chiede il passo 3 della task.
- **Metodo nel CSV e nel database.** Nel CSV i valori sono quelli della task (`nome`, `nome-senza-forma`, `a-mano`,
  `cliente`, `nessuno`); nel database il metodo dei tre confermati è `conferma_cliente`, con `verificato = true`
  (schema v1, M2 - T4).

## Cosa resta aperto

1. **Il codice di regola dei tre confermati.** In `commerciale.aggancio_contratto_2024` la colonna `codice_regola` è
   obbligatoria e il congelamento dello schema v1 lascia a M2 - T8 e M2 - T10 la scelta del codice per
   `conferma_cliente`. Il CSV della task non ha questa colonna. Proposta: `Q-COM-06`, la regola dei residui, con il
   metodo che dice come si è chiuso. Da confermare con Firas. Per M2 - T9 e M2 - T10.
2. **Q-COM-06 ora conta zero collegamenti in quarantena** e Q-COM-03…06 sono ancora IN ATTESA (C11) in M1 - T4: il
   cliente ha risposto il 5/11. Lo stato si aggiorna in M2 - T10, come per `Q-BIG-01` e `Q-BIG-15`.
3. **`docs/lavoro-svolto/M2/tabelle-commerciali.md` (M2 - T2) dice ancora «3 da collegare»** per `contratto.id_espositore`:
   è di prima del 5/11. Non l'ho cambiato (è il lavoro di M2 - T2): lo segnalo a Firas.
4. **Da `metodo` del CSV a `metodo` del database** lo fa M2 - T9, che carica il file: `cliente` diventa
   `conferma_cliente`.
5. **I numeri attesi sono scritti nello script** (`ATTESI`). Se il cliente manda un file nuovo vanno ricontrollati: lo
   script si fermerà e lo dirà.
