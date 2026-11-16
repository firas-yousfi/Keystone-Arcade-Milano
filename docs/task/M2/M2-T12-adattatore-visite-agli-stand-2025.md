# M2 - T12 · Adattatore visite agli stand 2025

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | mercoledì 18/11 |
| **Ramo** | `m2-t12-adattatore-visite-agli-stand-2025` |
| **Dipende da** | M1 - T4, M2 - T4, M2 - T9, M2 - T10, M2 - T15, M3 - T1 |
| **Sblocca** | M2 - T13, M2 - T14, M2 - T16, M6 - T3, M7 - T7 |

## Obiettivo

Caricare le visite agli stand del 2025 nel grezzo e produrre pulito e quarantena: la riga con 912 scansioni alle 08:00 in quarantena, gli stand senza dati segnati «nessun dato» e mai zero. Caricare anche i contatti raccolti agli stand nel 2025, solo quelli utilizzabili (decisione di Firas del 6/11).

## Contesto

- Il file ha 2.451 righe di conteggi orari (`codice_stand,data,ora,scansioni`) per 84 stand, nei giorni 19, 20 e 21 dicembre 2025, dalle 09:00 alle 18:00: 30 fasce per stand, quindi 2.520 attese. Delle 2.451 righe una è fuori griglia (le 08:00 di cui sotto), le altre 2.450 sono nella griglia: le fasce mancanti sono 70 (analisi §9.3 scrive 69, perché conta anche la riga delle 08:00; M1 - T4 lo segnala).
- Una sola riga è anomala: 912 scansioni alle 08:00 del 19/12/2025 sullo stand `P1-A02` (prima dell'apertura e 63 volte la media delle altre righe dello stand, 14,6 scansioni). Il totale del file è 36.213 scansioni, 35.301 senza quella riga.
- 26 stand venduti nel 2025 su 110 non hanno nessun dato (10 in P1, 5 in P2, 11 in P3). Nessun dato non vuol dire zero visite (analisi §9.4).
- Dal 2026 le visite saranno una riga per scansione, con visite uniche: i due insiemi non sono confrontabili senza una regola (analisi §9.5). Il modello deve distinguere la granularità.
- Il linguaggio degli adattatori è deciso una volta sola, per tutti, in M3 - T1 (`docs/decisioni/*linguaggio-degli-adattatori.md`): leggilo prima di cominciare.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il cliente ha spiegato i dati delle visite. La riga da 912 scansioni alle 08:00 del 19/12/2025 è il test del dispositivo prima dell'apertura: va esclusa dai conteggi e segnalata. I 26 stand senza dati non hanno avuto zero visite: il 2025 è stato il primo anno degli scanner e non tutti gli espositori li hanno usati. Un'ora senza riga è dato mancante, non zero (di solito lo scanner era spento o senza rete). Gli stand restano aperti fino alle 19:00: la fascia 18:00 è 18–19, e la griglia 09:00–18:00 è di dieci fasce orarie.
- **Novità del 6/11 (decisione di Firas): qui si caricano anche i contatti 2025.** Non c'è una task a parte: M2 - T15 resta la decisione sulla forma (entro 10/11) e il caricamento lo fai tu in questa task, dopo la sua «Scelta». Il file è `dati/originali/contatti_stand_2025.csv`: 1.707 righe, con e-mail, fascia d'età, provincia, consenso marketing e interesse. Per il cliente un contatto è un lead con e-mail e si contano solo i contatti «davvero utilizzabili» (risposta 8, C4): consenso `SI`, non minorenne (fascia 14–17 esclusa), una persona per e-mail. Sui dati sono 1.666 persone; le altre 41 righe (9 senza consenso, 14 minorenni, le e-mail ripetute) restano fuori dal pulito, in quarantena con il motivo. Le regole sono le `Q-CON-…` di `docs/lavoro-svolto/M1/regole-di-qualita.md`. I nomi sono inventati ma sono dati personali: le e-mail non in chiaro nel pulito e mai nei documenti. Le ore restano 3, come nel piano: se il caricamento ne richiede di più lo dici a Firas.
- **Novità del 6/11 per Vincenzo (schema v1 congelato in M2 - T4).** Le migrazioni da `V001` a `V008` di `db/migrazioni/` sono lo schema v1: si cambia solo con una migrazione nuova e il sì di Firas (`docs/decisioni/2026-11-06-congelamento-schema-v1.md`). Nomi e tipi sono quelli del dizionario aggiornato (`docs/lavoro-svolto/M2/dizionario-dati.md`). I conteggi orari del 2025 vanno in `pulito.visita_oraria` (la task la chiama `pulito.visita_stand`; nello schema il nome è questo) e le scansioni dal 2026 in `pulito.visita`: non cambiano rispetto al v0. **Nel pulito lo schema v1 non ha la tabella dei contatti.** La forma la sceglie M2 - T15 (entro 10/11); se serve una tabella la crea una migrazione nuova (`V009`) con il sì di Firas, prima che tu carichi i contatti. Le e-mail non vanno in chiaro nel pulito. `grezzo.contatti_stand_2025` esiste ed è vuota.
- **Novità del 16/11 (scelta del team e di Firas, `docs/decisioni/2026-11-16-contatti-2025.md`).** Per i contatti 2025 vale la scelta B, che supera i numeri e la forma scritti sopra. L'e-mail **non entra mai nel database**:
  - **Grezzo.** È `grezzo.contatti_2025`, cioè il file senza la colonna `email`. L'originale intero resta in `dati/originali/`. `grezzo.contatti_stand_2025` di `V002` non si usa.
  - **E-mail.** Lo script la legge solo in memoria, per segnare `primo_contatto_in_fiera` (sì/no): sì sul primo contatto in ordine di tempo di ogni persona.
  - **Pulito.** `pulito.contatto` ha le **1.684** righe utilizzabili, senza e-mail né impronta; `primo_contatto_in_fiera` vale sì su **1.666** righe e no su 18. Le 18 righe della stessa persona in stand diversi restano nel pulito (Q-CON-04).
  - **Quarantena.** Ci vanno **23** righe, senza e-mail: 9 senza consenso (Q-CON-02) e 14 della fascia 14–17 (Q-CON-03). I conti tornano: 1.707 = 1.684 + 23.
  - **Migrazione.** Le due tabelle le crea una migrazione nuova, **`V011`**, approvata da Firas il 16/11 (non `V009`, che esiste già). La stessa `V011` aggiorna in `qualita.regola` il testo di Q-CON-01…04 scritto in `V010`.
  - **Cosa è superato.** Dove questa task dice «copia fedele», «così com'è», «1.666 nel pulito», «41 in quarantena», «una persona per e-mail nel pulito» o «atteso: 1666», vale questa novità. La prova attesa è: 1.707 righe nel grezzo, 1.684 nel pulito, 1.666 con `primo_contatto_in_fiera`, 23 in quarantena.

**Domande collegate** (testo intero, dall'analisi §11):

- **C12** (nell'elenco al cliente del mockup: n. 13): «Dati. Perché 230 e 256 letture sono rifiutate? Perché 26 stand non hanno dati? La riga con 912 scansioni alle 08:00 del 19/12/2025 è un errore? Confermate la corrispondenza dei tipi di biglietto (analisi §9.3)? A che servono i codici SCUOLA e STUDENTI?»

## Input

| Cosa | Dove |
|---|---|
| Visite | `dati/originali/visite_stand_2025.csv`: `codice_stand`, `data`, `ora`, `scansioni` |
| Stand e contratti 2025 | `commerciale.stand`, `commerciale.contratto` (M2 - T9) |
| Regole da applicare | `docs/lavoro-svolto/M1/regole-di-qualita.md`, righe `Q-VIS-…` |
| Schema | `db/migrazioni/` (schema v1) |
| Contatti | `dati/originali/contatti_stand_2025.csv`: 1.707 righe (`grezzo.contatti_stand_2025` esiste ed è vuota) |
| Forma dei contatti | `docs/decisioni/*contatti-2025.md` (M2 - T15): dove stanno e in che forma. Se serve una tabella nel pulito, la migrazione va in V008 prima del congelamento di M2 - T4, oppure dopo con il sì di Firas |

## Cosa produrre

- `caricamento/visite/`: script e `LEGGIMI.md`.
- `grezzo.visite_stand_2025` (copia fedele), `pulito.visita_stand` con la colonna di granularità (`ora` per il 2025) e la riga da 912 in quarantena.
- Una vista degli stand venduti senza dati (`nessun dato`).
- `caricamento/contatti/`: script e `LEGGIMI.md`. `grezzo.contatti_stand_2025` (copia fedele), i contatti utilizzabili nella tabella del pulito scelta in M2 - T15 e le altre righe in quarantena con il motivo.
- `docs/lavoro-svolto/M2/adattatore-visite.md`: cosa fa, conteggi per regola, come si rilancia.

## Passi

1. Crea il ramo `m2-t12-adattatore-visite-agli-stand-2025` da `origin/main` e spingilo.
2. Carica il file nel grezzo così com'è, con numero di riga.
3. Regola «fuori orario»: una scansione prima delle 09:00 va in quarantena (copre la riga da 912). Regola «valore anomalo»: un valore circa 10 volte sopra la media dello stand va in quarantena con il motivo; scrivi la soglia nel `LEGGIMI.md`.
4. Le 70 fasce mancanti: restano «nessun dato» per quella fascia (ASSUNZIONE), non si inventano zeri. Scrivilo nel documento.
5. Crea la vista degli stand venduti nel 2025 senza dati: 26, con padiglione.
6. Scrivi nel pulito la granularità `ora` e `origine = reale`, così che le scansioni del 2026 e quelle del simulatore possano convivere.
7. Contatti 2025, dopo la «Scelta» di M2 - T15: carica il file nel grezzo così com'è, applica le regole `Q-CON-…` (consenso, minorenni, una persona per e-mail), metti nel pulito solo gli utilizzabili e il resto in quarantena con il motivo. I conti per regola devono tornare a 1.707. Non scrivere e-mail o nomi nei documenti.
8. Rendi lo script ripetibile. Scrivi `docs/lavoro-svolto/M2/adattatore-visite.md`, che spiega anche i contatti. Commit, push e pull request.

## Fatto quando

- Righe nel grezzo: 2.451, 84 stand, totale 36.213 scansioni.
- La riga da 912 (`P1-A02`, 19/12/2025, 08:00) è in quarantena con il motivo; nel pulito il totale è 35.301.
- Gli stand venduti senza dati sono 26: 10 in P1, 5 in P2, 11 in P3. Nessuno ha uno zero al posto di «nessun dato».
- Le fasce mancanti sono 70 (84 × 30 − 2.450 righe nella griglia 09:00–18:00).
- Contatti: 1.707 righe nel grezzo, 1.666 persone utilizzabili nel pulito, le altre 41 righe in quarantena con il motivo.
- Due lanci dello script danno gli stessi numeri.
- Il file `docs/lavoro-svolto/M2/adattatore-visite.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (SQL sul database di sviluppo; i nomi esatti sono nel dizionario dati):

```
-- nomi come nel dizionario dati; valori attesi nei commenti
SELECT count(*), sum(scansioni) FROM grezzo.visite_stand_2025;   -- 2451 e 36213
SELECT sum(scansioni) FROM pulito.visita_stand;   -- 35301
SELECT padiglione, count(*) FROM kpi.stand_senza_dati GROUP BY 1;   -- P1 10, P2 5, P3 11
SELECT count(*) FROM grezzo.contatti_stand_2025;   -- 1707
-- contatti utilizzabili: una persona per e-mail, nella tabella scelta in M2 - T15 (atteso: 1666)
```

## Cosa NON fare

- Non modificare il CSV originale.
- Non scrivere zero dove manca il dato.
- Non buttare la riga da 912: va in quarantena con il motivo.
- Non usare i contatti 2025 per sostituire le visite.
- Non copiare e-mail o nomi dei contatti nei documenti, nei messaggi di commit o nella pull request.
- Non caricare i contatti prima della «Scelta» di M2 - T15.
- Non scegliere il linguaggio da solo.

## Dati

Grezzo e pulito. Parti dal grezzo (copia fedele del file) e produci pulito e quarantena. Anomalie da gestire (analisi §9.3, regole `Q-VIS-…`)

| Fonte | Anomalia | Come si tratta |
|---|---|---|
| Visite | 912 scansioni alle 08:00 del 19/12/2025 su `P1-A02` | Quarantena (fuori orario e 63 volte la media) |
| Visite | 70 fasce orarie mancanti su 2.520 (69 se si conta anche la riga delle 08:00) | «Nessun dato» per quella fascia, non zero (ASSUNZIONE) |
| Visite | 26 stand venduti nel 2025 senza scansioni | «Nessun dato», mai zero |
| Visite | Conteggi orari nel 2025, una riga per scansione dal 2026 | Colonna di granularità |
| Contatti | 9 senza consenso, 14 minorenni con e-mail, e-mail ripetute (analisi §9.3) | Quarantena con il motivo; nel pulito una persona per e-mail |

## Consegna

- **Ramo:** `m2-t12-adattatore-visite-agli-stand-2025`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le visite agli stand 2025 e i contatti utilizzabili entrano nel database; gli stand senza dati sono «nessun dato», mai zero`
- **Pull request:** titolo `M2 - T12 Adattatore visite agli stand 2025`. Nel testo scrivi i conteggi, la soglia per i valori anomali che hai scelto e le fasce mancanti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T12** …` e aggiungi in fondo alla riga `· fatto il 18/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
