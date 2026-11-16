# M2 - T16 · Rapporto di qualità dei dati

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 6 |
| **Entro** | venerdì 20/11 |
| **Ramo** | `m2-t16-rapporto-di-qualita-dei-dati` |
| **Dipende da** | M2 - T6, M2 - T7, M2 - T8, M2 - T9, M2 - T10, M2 - T12, M2 - T15 |
| **Sblocca** | M6 - T4 |

## Obiettivo

Produrre il rapporto «anomalie trovate e gestite»: per ogni fonte e regola, quante righe sono state lette, corrette, mandate in quarantena o escluse, prima e dopo la pulizia. È ciò che il cliente chiede di vedere. In più la vista dei rinnovi (`kpi.rinnovi`), che serve al report di M6 - T4 e alla demo (decisione del 2/11).

## Contesto

- Il cliente valuta che le anomalie dei dati siano state trovate e gestite (commessa p. 4). Oggi nessuna task mostra i numeri: le regole sono in M1 - T4 e M2 - T10, la coda in M4 - T6.
- Ogni adattatore (M2 - T6, T7, T9, T12) scrive nelle tabelle di qualità, per ogni regola, righe viste, corrette e in quarantena. Il rapporto le somma.
- Principio: nessuna riga si perde. Per ogni fonte righe grezze = righe pulite + righe in quarantena (le escluse sono righe della quarantena con stato `esclusa`).
- I contatti 2025 compaiono nel rapporto solo se la decisione di M2 - T15 li carica.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Cambiano i conteggi della quarantena: i 3 collegamenti dei contratti 2024 non sono più in quarantena (`Q-COM-06` a zero) e gli 8 saldi senza data non sono in quarantena ma crediti aperti (il rapporto li conta a parte, con il motivo). Restano in quarantena gli 8 acconti senza data, i 2 acconti dopo il saldo e le righe note dei tornelli e delle visite. Entrano nel rapporto anche i contatti 2025 (utilizzabili e non). `kpi.rinnovi` non cambia: 70 su 88.
- **Novità del 16/11 (scelta del team e di Firas, `docs/decisioni/2026-11-16-contatti-2025.md`).** I contatti 2025 si caricano (M2 - T12), quindi entrano nel rapporto:
  - 1.707 righe nel grezzo = 1.684 nel pulito + 23 in quarantena (9 Q-CON-02 senza consenso, 14 Q-CON-03 fascia 14–17);
  - 18 righe Q-CON-04 (la stessa persona in stand diversi) segnate con `primo_contatto_in_fiera` = no, non scartate;
  - Q-CON-01 («file storico») non vale più.
  
  L'e-mail non è nel database, quindi il rapporto non la può mostrare.

## Input

| Cosa | Dove |
|---|---|
| Regole e conteggi | tabelle `qualita.*` e `quarantena.riga` (M2 - T10), alimentate dagli adattatori |
| Adattatori | `docs/lavoro-svolto/M2/adattatore-biglietteria.md`, `adattatore-tornelli.md`, `adattatore-visite.md`, `dati-commerciali-caricati.md` |
| Decisione sui contatti | `docs/decisioni/*contatti-2025.md` (M2 - T15) |
| Regole | `docs/lavoro-svolto/M1/regole-di-qualita.md` |

## Cosa produrre

- Una vista `qualita.rapporto` (fonte, regola, righe viste, corrette, in quarantena, escluse, prima, dopo).
- Una vista `kpi.rinnovi` in una migrazione nuova (`V008__vista_rinnovi.sql` o il numero successivo; il sì di Firas è la decisione del 2/11): per ogni espositore se è tornato (contratto 2024 e 2025), perso (solo 2024, con il valore del contratto) o nuovo (solo 2025, con il valore del contratto), e `docs/lavoro-svolto/M2/vista-rinnovi.md` con definizione, colonne e valori attesi.
- Uno script che produce `docs/lavoro-svolto/M2/rapporto-qualita.md` dalla vista, ripetibile (non si compila a mano).
- `docs/lavoro-svolto/M2/rapporto-qualita.md`: tabella per fonte e regola, riepilogo per fonte (grezzo, pulito, quarantena, escluse) e le anomalie ancora da gestire.

## Passi

1. Crea il ramo `m2-t16-rapporto-di-qualita-dei-dati` da `origin/main` e spingilo.
2. Scrivi la vista `qualita.rapporto` che somma i contatori degli adattatori per fonte e regola. Se un adattatore non scrive i contatori, correggilo con chi lo ha scritto.
3. Scrivi il riepilogo per fonte e la prova «nessuna riga si perde».
4. Scrivi lo script che genera `docs/lavoro-svolto/M2/rapporto-qualita.md` dalla vista (lo stesso comando deve dare lo stesso file).
5. Rimetti il difetto: togli una riga dalla quarantena in una copia del database di prova e controlla che il rapporto mostri la differenza.
6. Scrivi la vista `kpi.rinnovi` leggendo `commerciale.contratto` con l'aggancio di M2 - T8: un espositore è «tornato» se ha un contratto 2024 e uno 2025 (`rinnovo = 1`), «perso» se ha il 2024 e non il 2025, «nuovo» se ha il 2025 con `rinnovo = 0`; i 3 contratti 2024 senza collegamento (M2 - T8) restano fra i persi. Prova: tornati 70 su 88 (79,5%), persi 18 per 131.210 €, nuovi 40 per 195.684 €; rimetti il difetto cambiando un `rinnovo` e controlla che la prova se ne accorga. Scrivi `docs/lavoro-svolto/M2/vista-rinnovi.md`.
7. Leggi il rapporto come lo leggerebbe il cliente: ogni numero ha una regola e ogni regola ha un nome comprensibile. Commit, push e pull request.

## Fatto quando

- Righe grezze per fonte: biglietteria 35.719 e 42.556; tornelli 46.824 e 55.992; visite agli stand 2.451; contratti 198; righe di contratto 950.
- Per ogni fonte righe grezze = righe pulite + quarantena (le escluse sono già in quarantena).
- Righe in quarantena note: 912 scansioni (1 riga); 70 letture dei tornelli con codice assente (35 + 35, regola Q-TOR-06); i pagamenti anomali dei contratti (8 + 8 + 2); i 3 collegamenti dei contratti 2024 senza prova (Q-COM-06).
- Lo script rilanciato produce lo stesso file.
- `kpi.rinnovi`: tornati 70 su 88 (79,5%), persi 18 per 131.210 €, nuovi 40 per 195.684 €; con il difetto rimesso la prova se ne accorge.
- Il file `docs/lavoro-svolto/M2/vista-rinnovi.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Con il difetto rimesso il rapporto mostra la differenza.
- Il file `docs/lavoro-svolto/M2/rapporto-qualita.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comando esatto nel LEGGIMI.md di caricamento/
node caricamento/qualita/rapporto.mjs   # o il comando nel linguaggio scelto: rigenera docs/lavoro-svolto/M2/rapporto-qualita.md
git diff --stat docs/lavoro-svolto/M2/rapporto-qualita.md   # un secondo lancio non deve cambiare niente
```

## Cosa NON fare

- Non compilare il rapporto a mano.
- Non modificare le regole per far tornare i numeri.
- Non scrivere nel rapporto nomi o email.
- Non nascondere le anomalie ancora da gestire.

## Dati

Grezzo, pulito e quarantena. Il rapporto confronta i tre livelli. Gestisci tutte le anomalie del §9.3 come righe del rapporto, non una per una come codice

## Consegna

- **Ramo:** `m2-t16-rapporto-di-qualita-dei-dati`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il cliente può vedere quante anomalie sono state trovate e gestite, per ogni fonte e regola, prima e dopo`
- **Pull request:** titolo `M2 - T16 Rapporto di qualità dei dati`. Nel testo scrivi i totali per fonte, le righe ancora da gestire e come hai provato che nessuna riga si perde.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T16** …` e aggiungi in fondo alla riga `· fatto il 20/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
