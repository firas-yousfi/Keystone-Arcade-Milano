# M2 - T6 · Adattatore biglietteria 2024-25

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 7 |
| **Entro** | martedì 10/11 |
| **Ramo** | `m2-t6-adattatore-biglietteria-2024-25` |
| **Dipende da** | M1 - T4, M2 - T3, M2 - T4, M3 - T1 |
| **Sblocca** | M2 - T7, M2 - T10, M2 - T11, M2 - T16 |

## Obiettivo

Caricare la biglietteria 2024 e 2025 nel grezzo, applicare le regole di qualità e produrre pulito e quarantena, con script che si possono rilanciare e danno sempre lo stesso risultato.

## Contesto

- Ogni fonte ha il suo adattatore: i formati strani restano confinati lì (decisioni §3). Il grezzo è una copia fedele; la pulizia la fanno le regole, mai modifiche a mano al file (analisi §9).
- Formato: separatore `;`, prezzo con la virgola decimale, `dd/mm/yyyy hh:mm`; il 2024 è ASCII, il 2025 è UTF-8 (per esempio «Business Day (venerdì mattina)»). Righe: 35.719 (2024, 21.500 ordini) e 42.556 (2025, 25.500 ordini).
- Tipi di biglietto rinominati fra i due anni. Corrispondenza (le descrizioni sono del 2025; per il 2024 la corrispondenza è confermata dal cliente il 5/11, C12): `Intero` → Giornaliero intero; `Ridotto` → Giornaliero ridotto 8-14 anni; `Omaggio U8` → Gratuito under 8; `Abb. 3gg` → Abbonamento 3 giorni; `Family` → Family 2 adulti + 2 ragazzi; `Business` → Business Day (venerdì mattina); `VIP` → VIP Experience; `Stampa` → Accredito stampa.
- Il Family vale 4 persone (colonna `Persone`; 2.420 righe nel 2024 e 2.901 nel 2025). Per gli abbonamenti `Giorno valido` è «3 giorni» e non una data (5.602 e 6.815 righe).
- Fascia d'età vuota in 1.382 righe (2024) e 1.719 (2025): sono biglietti senza fascia, non minori. «famiglia» usata come fascia in 2.327 e 2.794. Regola proposta (analisi §9.4, ASSUNZIONE): età mancante o «famiglia» è trattata come minore; Business Day e Accredito stampa non hanno mai titolari minorenni, quindi si deducono adulti.
- Province: 64 valori distinti, con `MILANO`, `Milano`, `MI` per la stessa provincia, e circa il 6% vuote (2.158 e 2.525). I codici sconto sono `EARLY10` (−10%), `SCUOLA` e `STUDENTI` (non cambiano il prezzo: C12). Il prezzo è netto.
- Il linguaggio degli adattatori è deciso una volta sola, per tutti, in M3 - T1 (`docs/decisioni/*linguaggio-degli-adattatori.md`): leggilo prima di cominciare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente ha confermato la corrispondenza dei tipi di biglietto 2024 → 2025 (domanda 19) e ha spiegato i codici sconto: `SCUOLA` e `STUDENTI` sono codici di campagne con scuole e università, non danno sconto e servono a capire da quale canale arrivano i visitatori; l'unico codice che dà uno sconto è `EARLY10`. Il Family ha un solo codice per tutto il gruppo (domanda 5). Per il 2026 i fornitori restano quelli del 2025: il formato è quello dei file 2025 e la biglietteria arriva a file a fine giornata, quindi l'adattatore si deve poter rilanciare ogni sera (domanda 4).
- **Novità del 6/11 per Vincenzo (schema v1 congelato in M2 - T4).** Le migrazioni da `V001` a `V008` di `db/migrazioni/` sono lo schema v1: si cambia solo con una migrazione nuova e il sì di Firas (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`). Nomi e tipi sono quelli del dizionario aggiornato (`docs/lavoro-svolto/M2/dizionario-dati.md`). Per la biglietteria `pulito.ordine`, `pulito.biglietto` e `pulito.tipo_biglietto` sono rimasti come nel v0. `pulito.edizione` e `pulito.tipo_biglietto` nascono vuote: le righe dell'edizione 2024 e 2025 (20–22/12/2024 e 19–21/12/2025) servono alla chiave esterna di `pulito.ordine`, e se mancano le scrive l'adattatore con `INSERT … ON CONFLICT (anno) DO NOTHING`, così non si pesta con M2 - T9 (ASSUNZIONE, la conferma Firas). Non scrivere i quattro parametri nuovi dell'edizione (validità del preventivo, soglia dello sconto, soglia dell'avviso, aliquota IVA): hanno già il valore predefinito.

**Domande collegate** (testo intero, dall'analisi §11):

- **C12** (nell'elenco al cliente del mockup: n. 13): «Dati. Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (analisi §9.3)? A che servono i codici SCUOLA e STUDENTI?»

## Input

| Cosa | Dove |
|---|---|
| Biglietteria | `dati/originali/biglietteria_2024.csv` e `biglietteria_2025.csv` (separatore `;`, prezzo con virgola, `dd/mm/yyyy hh:mm`): `ID ordine`, `ID biglietto`, `Data acquisto`, `Canale`, `Tipo biglietto`, `Giorno valido`, `Prezzo`, `Persone`, `Fascia eta titolare`, `Provincia`, `Codice sconto` |
| Regole da applicare | `docs/lavoro-svolto/M1/regole-di-qualita.md`, righe `Q-BIG-…` (M1 - T4) |
| Schema | `db/migrazioni/` e `docs/lavoro-svolto/M2/dizionario-dati.md` (schema v1, M2 - T4): nomi di tabelle e colonne come nel dizionario dati (`docs/lavoro-svolto/M2/dizionario-dati.md`) |
| Anomalie e trattamenti | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §9.3 e §9.4 |

## Cosa produrre

- `caricamento/biglietteria/`: lo script (nel linguaggio deciso da Firas) e un `LEGGIMI.md` con il comando per lanciarlo.
- Tabelle `grezzo.biglietteria` (copia fedele, tutte le colonne come testo, con file di origine e numero di riga), `pulito.biglietto`, la mappatura dei tipi (8 coppie) e le righe in `quarantena`.
- Per ogni regola, un contatore (righe viste, corrette, in quarantena) nelle tabelle di qualità: servirà al rapporto di M2 - T16.
- `docs/lavoro-svolto/M2/adattatore-biglietteria.md`: cosa fa, regole applicate con i conteggi, come si rilancia.

## Passi

1. Crea il ramo `m2-t6-adattatore-biglietteria-2024-25` da `origin/main` e spingilo.
2. Leggi in `docs/decisioni/*linguaggio-degli-adattatori.md` (M3 - T1) il linguaggio degli adattatori.
3. Carica i due file nel grezzo così come sono: tutte le colonne come testo, più nome del file e numero di riga. Nessuna conversione.
4. Scrivi le regole `Q-BIG-…` nella tabella delle regole e applicale una per una: tipo (mappatura), prezzo (virgola → numero), data di acquisto (testo → istante in ora italiana), `Giorno valido` (data oppure abbonamento), fascia d'età e minorenni, province (una sigla per provincia: `MILANO`, `Milano` e `MI` diventano `MI`; vuote restano «non indicata»).
5. Le righe che nessuna regola sa correggere (campo obbligatorio vuoto, prezzo non numerico, tipo sconosciuto) vanno in quarantena con il motivo in italiano.
6. Rendi lo script ripetibile: lanciato due volte dà lo stesso risultato (per ogni edizione si ripulisce e si ricarica).
7. Rimetti il difetto: su una **copia** di un file (fuori da `dati/originali/`) aggiungi una riga con un tipo di biglietto inventato e rilancia: la riga deve finire in quarantena con il motivo.
8. Scrivi `docs/lavoro-svolto/M2/adattatore-biglietteria.md` con i conteggi per regola. Commit, push e pull request.

## Fatto quando

- Righe nel grezzo: 35.719 (2024) e 42.556 (2025); ordini 21.500 e 25.500; `ID biglietto` tutti distinti.
- Somma di `Persone` nel pulito: 42.979 (2024) e 51.259 (2025). Righe con `Persone` = 4: solo Family (2.420 e 2.901).
- Righe con `Giorno valido` = «3 giorni»: 5.602 e 6.815, pari agli abbonamenti.
- Per ogni anno: righe grezze = righe pulite + righe in quarantena.
- Lanciato due volte, lo script dà gli stessi numeri; con la riga inventata la quarantena cresce di uno e il motivo è leggibile.
- Il file `docs/lavoro-svolto/M2/adattatore-biglietteria.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (SQL sul database di sviluppo; i nomi esatti sono nel dizionario dati):

```
-- nomi come nel dizionario dati; valori attesi nei commenti
SELECT edizione, count(*) FROM grezzo.biglietteria GROUP BY edizione;   -- 2024: 35719, 2025: 42556
SELECT edizione, sum(persone) FROM pulito.biglietto GROUP BY edizione;   -- 42979 e 51259 (più eventuali righe in quarantena: sommale e confronta)
SELECT count(*) FROM quarantena.riga WHERE fonte = 'biglietteria';
```

## Cosa NON fare

- Non modificare i CSV originali, nemmeno una virgola.
- Non buttare righe senza il motivo in quarantena.
- Non fare i calcoli dei KPI qui: sono viste (M2 - T11).
- Non scrivere nomi o email reali nei motivi.
- Non scegliere il linguaggio da solo.

## Dati

Grezzo e pulito. Parti dal grezzo (copia fedele dei due file) e produci il pulito e la quarantena. Anomalie da gestire (analisi §9.3, regole `Q-BIG-…`)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Biglietteria | Tipi rinominati fra 2024 e 2025 (8 coppie) | Correggi con la tabella di mappatura |
| Biglietteria | Fascia d'età vuota (1.382 e 1.719) e «famiglia» usata come fascia (2.327 e 2.794) | Regola: minore per prudenza; Business Day e Accredito stampa adulti |
| Biglietteria | Province: 64 valori, varianti di Milano, circa 6% vuote | Una sigla per provincia; vuote «non indicata» |
| Biglietteria | `Giorno valido` = «3 giorni» (5.602 e 6.815) | Abbonamento: nessuna data; i giorni validi nascono dai tornelli (M2 - T7) |
| Biglietteria | Prezzo con virgola, data `dd/mm/yyyy hh:mm` | Numero e istante in ora italiana |
| Biglietteria | Il Family vale 4 persone | Si somma `Persone`, non le righe |

## Consegna

- **Ramo:** `m2-t6-adattatore-biglietteria-2024-25`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La biglietteria 2024 e 2025 entra nel database pulita, con le righe dubbie in quarantena e il motivo`
- **Pull request:** titolo `M2 - T6 Adattatore biglietteria 2024-25`. Nel testo scrivi i conteggi per regola, le righe in quarantena e le scelte che hai fatto sulla fascia d'età.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T6** …` e aggiungi in fondo alla riga `· fatto il 10/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
