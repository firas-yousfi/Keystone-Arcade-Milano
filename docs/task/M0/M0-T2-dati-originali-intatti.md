# M0 - T2 · Dati originali intatti

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | domenica 1/11 |
| **Ramo** | `m0-t2-dati-originali-intatti` |
| **Dipende da** | M0 - T1 |
| **Sblocca** | M1 - T1, M1 - T2, M1 - T4, M2 - T1, M2 - T8 |

## Obiettivo

Mettere le impronte sha256 dei file del cliente e provare che nel repository sono identici agli originali ricevuti. Da qui in poi qualunque modifica a quei file si vede subito.

## Contesto

- Il cliente consegna i dati «così come sono», con gli errori dei dati veri (brief p. 9). La pulizia vive nel sistema, con script riproducibili, mai nei file (analisi §9). Per questo i file originali non si modificano mai.
- Git su Windows può cambiare i fine riga dei file di testo. `tornelli_2024.csv` usa CRLF. Il file `.gitattributes` (30/10) dice a Git di non toccare `dati/originali/`.
- Sono esclusi dal repository i due file spazzatura `.DS_Store` e `~$ARCADE_Commerciale.xlsx` (stanno in `_fuori-repository/`).
- La copia dei documenti che Firas tiene fuori dal progetto è l'originale di riferimento.
- Il repository è privato perché i file contengono nomi ed email (analisi I7).

## Input

| Cosa | Dove |
|---|---|
| File del cliente | `dati/originali/`: `ARCADE_Commerciale.xlsx`, `biglietteria_2024.csv`, `biglietteria_2025.csv`, `contatti_stand_2025.csv`, `tornelli_2024.csv`, `tornelli_2025.csv`, `visite_stand_2025.csv` |
| Righe di dati (senza intestazione) | biglietteria 2024: 35.719 · biglietteria 2025: 42.556 · tornelli 2024: 46.824 · tornelli 2025: 55.992 · visite agli stand: 2.451 · contatti: 1.707 |
| Fogli dell'xlsx | `LEGGIMI`, `Espositori` (135 righe), `Planimetria` (130), `Listino_2026` (20), `Contratti` (198), `Righe_contratto` (950) |
| Fine riga | `.gitattributes` |
| Originale di riferimento | la tua copia dei file consegnati dal cliente, fuori dal progetto |

## Cosa produrre

- `dati/originali/SHA256SUMS.txt`: una riga per file (`impronta  nome`), solo i sette file di dati.
- `dati/originali/LEGGIMI.md`: da dove arrivano i file, righe e colonne di ognuno, la regola «qui dentro non si modifica niente» e il comando di verifica.
- `docs/lavoro-svolto/M0/dati-originali-intatti.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m0-t2-dati-originali-intatti` da `origin/main` e spingilo (comandi in `AGENTS.md`).
2. Calcola le impronte: `cd dati/originali && sha256sum ARCADE_Commerciale.xlsx biglietteria_2024.csv biglietteria_2025.csv contatti_stand_2025.csv tornelli_2024.csv tornelli_2025.csv visite_stand_2025.csv > SHA256SUMS.txt`.
3. Calcola le stesse impronte sulla tua copia originale fuori dal progetto e confrontale con `diff`: devono essere uguali.
4. Scrivi `LEGGIMI.md` con l'elenco dei sette file, le righe e le colonne di ognuno (usa i numeri della tabella Input e le intestazioni dei file), la regola e il comando `cd dati/originali && sha256sum -c SHA256SUMS.txt`.
5. Prova il caso peggiore: clona il repository in una cartella temporanea fuori dal progetto e lancia `sha256sum -c SHA256SUMS.txt` lì dentro. Tutti `OK`. Se un file dà `FAILED` (di solito i fine riga) controlla `.gitattributes`.
6. Rimetti il difetto: nel clone di prova cambia un carattere in una **copia** di un CSV e rilancia il controllo. Deve dire `FAILED`: se dice `OK` il controllo non serve a niente.
7. Scrivi `docs/lavoro-svolto/M0/dati-originali-intatti.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Sposta la cartella di prova in `_fuori-repository/` con `mv`. Commit, push e pull request.

## Fatto quando

- `SHA256SUMS.txt` ha sette righe.
- `sha256sum -c SHA256SUMS.txt` dice `OK` per tutti i file, anche in un clone nuovo.
- Il confronto con la copia originale non mostra differenze.
- Con un file alterato il controllo dà `FAILED` (prova fatta).
- In `dati/originali/` ci sono solo i sette file, `SHA256SUMS.txt` e `LEGGIMI.md`.
- Il file `docs/lavoro-svolto/M0/dati-originali-intatti.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd dati/originali
sha256sum -c SHA256SUMS.txt
ls -A | wc -l   # deve dire 9: sette file di dati, SHA256SUMS.txt, LEGGIMI.md
```

## Cosa NON fare

- Non aprire e risalvare i file con Excel o altri programmi: cambiano i byte anche se i dati restano gli stessi.
- Non correggere a mano nessun dato.
- Non mettere `.DS_Store` o `~$…` nel repository.
- Non usare le impronte nella pull request al posto del file: devono stare in `SHA256SUMS.txt`.

## Dati

Grezzo. Lavori sui file originali, in sola lettura. Non correggi niente: le anomalie le descrive l'analisi (§9.3) e le trasformano in regole M1 - T4 e M2

## Consegna

- **Ramo:** `m0-t2-dati-originali-intatti`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I dati del cliente hanno le impronte che provano che non sono stati toccati`
- **Pull request:** titolo `M0 - T2 Dati originali intatti`. Nel testo scrivi cosa hai confrontato (copia originale e clone nuovo) e cosa hai trovato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M0 - T2** …` e aggiungi in fondo alla riga `· fatto il 1/11` (la data vera).
