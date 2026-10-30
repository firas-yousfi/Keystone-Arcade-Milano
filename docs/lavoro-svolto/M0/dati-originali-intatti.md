# M0 - T2 · Dati originali intatti

Autore: Firas Yousfi (BID) · fatto il 30/10/2026 · ramo `m0-t2-dati-originali-intatti`

## Cosa ho fatto

- `dati/originali/SHA256SUMS.txt`: l'impronta sha256 dei sette file del cliente, una riga per file.
- `dati/originali/LEGGIMI.md`: i sette file con righe e colonne di ognuno (intestazioni citate come stanno nei
  file), la regola «qui dentro non si modifica niente» e il comando di controllo.
- Non ho toccato nessun file del cliente. In `dati/originali/` ci sono nove voci: sette file di dati, le impronte e
  il `LEGGIMI.md`.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| `sha256sum -c SHA256SUMS.txt` in `dati/originali/` | `OK` per tutti e sette i file |
| `ls -A \| wc -l` in `dati/originali/` | 9 |
| `SHA256SUMS.txt` | 7 righe |
| Confronto con la copia originale dei file consegnati, fuori dal progetto | nessuna differenza (`diff` vuoto) |
| Confronto con una seconda copia, anch'essa fuori dal progetto | nessuna differenza |
| Clone nuovo di `origin/main` (commit `aaa3710`), con `core.autocrlf=true`, il caso peggiore di Windows, e `SHA256SUMS.txt` copiato dentro perché non era ancora nel repository | `sha256sum -c`: 7 `OK` su 7 |
| `git check-attr text` su `SHA256SUMS.txt`, `LEGGIMI.md` e `tornelli_2024.csv` | `text: unset` per tutti: Git non li tocca |

**Rimetti il difetto.** Il controllo deve accorgersi di un file alterato. Sempre su copie nel clone di prova:

| Difetto | Esito |
|---|---|
| Un carattere cambiato in `tornelli_2024.csv` | 6 `OK`, 1 `FAILED` (`tornelli_2024.csv`), uscita 1 |
| `tornelli_2024.csv` con i fine riga CRLF cambiati in LF, 46.825 righe, 46.825 byte in meno | 6 `OK`, 1 `FAILED` (`tornelli_2024.csv`), uscita 1 |
| Cartella vuota con solo `SHA256SUMS.txt`: un controllo che non legge niente passa tutto? | no: 7 `FAILED`, uscita 1 |

**Due prove sbagliate prima di quelle giuste.** La prima prova del difetto sui fine riga dava `OK` per tutti: il
difetto non c'era. In Git Bash `sed` e `tr` non cambiano i fine riga di un file (lo trattano come testo) e, in più,
avevo scelto un file che era già LF. Ho contato i fine riga byte per byte con Node: i CRLF ci sono **solo** nei due
file dei tornelli (46.824 + 1 righe e 55.992 + 1 righe); i quattro CSV della biglietteria, delle visite e dei
contatti sono LF. Ho rifatto la prova con Node su `tornelli_2024.csv`, controllando prima che la copia fosse
diversa dall'originale (byte e `cmp`). Anche `grep -c` sui CR in Git Bash dà conti non affidabili: per i fine riga
si conta con Node.

## Cosa ho deciso

- **Il `*` in `SHA256SUMS.txt` resta.** La task chiedeva righe `impronta  nome` con due spazi. `sha256sum` in Git
  Bash scrive `impronta *nome`: il `*` indica la lettura byte per byte, che è la cosa giusta per file con CRLF, e
  `sha256sum -c` lo legge senza problemi. Senza il `*` il controllo, su Windows, leggerebbe i file come testo.
  L'ho scritto nel `LEGGIMI.md`.
- **Due righe sulla provenienza.** Il `LEGGIMI.md` dice che i file arrivano dal cliente e che la copia di
  riferimento è quella di Firas fuori dal progetto. Non scrive una data di consegna: non c'è in nessun documento.

## Cosa resta aperto

1. **La data di consegna dei file** non è scritta da nessuna parte. Se serve al `LEGGIMI.md`, la scrive Firas.
2. **Il clone di prova con il file vero.** Dopo il commit e il push del ramo, il controllo va rifatto su un clone
   del ramo (con `SHA256SUMS.txt` vero, non copiato): lo scrivo nella pull request.
