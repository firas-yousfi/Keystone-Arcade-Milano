# M1 - T1 · Processo di vendita e regole del listino

**Nota del 2/12/2026:** dal 5/11 la soglia di approvazione è il **10%** (`aggiornamenti-del-5-11.md`): dove questo documento dice 5%, vale 10%.

Autore: Andrea Asselle (BAD) · fatto il 1/11/2026 · ramo `m1-t1-processo-di-vendita-e-regole-del-listino`

Come si vende uno stand a ARCADE Milano, dal preventivo al rinnovo, con le regole di prezzo del listino 2026 scritte in
modo che si possano programmare. Serve a chi scrive le tabelle commerciali (M2 - T2), l'API (M3 - T9), l'app del
back-office (M4) e i flussi (M5).

**Marcatori.** Dove una regola non è un fatto, ha un marcatore:

- **ASSUNZIONE**: l'abbiamo scelta noi per poter andare avanti. Il cliente non l'ha detta.
- **PROPOSTA AL CLIENTE**: la proponiamo, e la costruiamo solo se il cliente la conferma.
- **IN ATTESA**: non lo sappiamo e la risposta spetta al cliente. Nel codice va tenuta come parametro, non come regola
  fissa.

Quello che non ha un marcatore sta nel listino 2026, nel brief del cliente o è stato osservato nei dati e controllato
(i controlli sono in «Come l'ho provato»).

**Fonti.** `dati/originali/ARCADE_Commerciale.xlsx`, fogli `Listino_2026`, `Planimetria`, `Contratti` e
`Righe_contratto`, letti in sola lettura e senza ripulirli; brief del cliente p. 3 e p. 6; commessa p. 2; analisi §8;
decisione di Firas del 31/10/2026 (`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).
Le date del file Excel sono numeri seriali (giorni dal 30/12/1899): qui sono sempre scritte gg/mm/aaaa.

## 1. Schema del processo

Il brief chiede di vendere «dal preventivo al contratto, fino all'incasso e al rinnovo» (p. 6). I passi sono questi; il
dettaglio di ogni passo è nostro (ASSUNZIONE), salvo dove è indicato altro.

| Chi | Cosa fa nel processo |
|---|---|
| Espositore | Compra lo stand, firma il contratto, paga acconto e saldo |
| Ufficio commerciale (utente commerciale del back-office) | Sceglie lo stand, prepara il preventivo, fa firmare il contratto, registra firma e pagamenti. Il sistema registra chi ha chiuso la vendita |
| Approvatore | Per gli sconti oltre il 5% approva o rifiuta, con un commento. Chi sia (responsabile commerciale o direzione): IN ATTESA (C7) |
| Direzione | Non interviene nel processo: guarda ricavi, saturazione e rinnovi nei report |
| Sistema | Calcola totale e scadenze, controlla alla firma che le vendite siano ancora aperte, manda promemoria e solleciti |

```mermaid
flowchart TD
    subgraph UC["Ufficio commerciale"]
        A["Sceglie uno stand libero dalla planimetria"]
        B["Prepara il preventivo: stand, extra, sponsorizzazioni, sconto"]
        F["Registra la firma del contratto con la data"]
        G["Registra le date di pagamento di acconto e saldo"]
    end
    subgraph SI["Sistema"]
        C["Calcola il totale a listino e l'imponibile"]
        D{"Sconto richiesto"}
        N{"Vendite ancora aperte"}
        H["Calcola le scadenze di acconto e saldo"]
        I["Manda promemoria e solleciti"]
    end
    subgraph AP["Approvatore: chi è IN ATTESA"]
        E["Approva o rifiuta, con un commento"]
    end
    subgraph DI["Direzione"]
        L["Guarda ricavi, saturazione e rinnovi nei report"]
    end
    X["Non ammesso: si rifà il preventivo"]
    Z["Firma rifiutata: vendite chiuse, IN ATTESA"]
    M["Dopo la fiera: rinnovo e prelazione, IN ATTESA"]
    A --> B --> C --> D
    D -->|"fino al 5%"| N
    D -->|"oltre il 5% e fino al 20%"| E
    D -->|"oltre il 20%"| X
    E -->|"approva"| N
    N -->|"sì"| F
    N -->|"no, dopo la data limite"| Z
    E -->|"rifiuta"| B
    X --> B
    F --> H --> G
    H --> I
    G --> M
    M --> L
```

1. L'ufficio commerciale sceglie dalla `Planimetria` uno stand libero dell'edizione.
2. Prepara il preventivo: stand, extra, sponsorizzazioni, eventuale sconto.
3. Il sistema calcola il totale a listino e l'imponibile (parte 3).
4. Sconto (PROPOSTA AL CLIENTE, parte 3.5): fino al 5% decide chi vende; oltre il 5% e fino al 20% un approvatore
   approva o rifiuta con un commento; oltre il 20% non è ammesso.
5. Se l'espositore accetta, prima della firma il sistema controlla che le vendite siano ancora aperte: dopo la data
   limite delle vendite la firma è rifiutata (parte 5, IN ATTESA). Se sono aperte, l'ufficio commerciale registra la
   firma del contratto con la data e lo stand risulta venduto.
6. Il sistema calcola le scadenze: acconto a firma + 15 giorni, saldo 30 giorni prima del primo giorno di fiera
   (parte 5).
7. L'ufficio commerciale registra le date in cui acconto e saldo sono pagati. Il sistema manda un promemoria 3 giorni
   prima della scadenza e un sollecito il giorno dopo (ASSUNZIONE).
8. Dopo la fiera si propone il rinnovo (parte 6, IN ATTESA).

## 2. Stati di uno stand e di un contratto

Tutti gli stati di questa parte sono una nostra proposta (**ASSUNZIONE**): nessun documento del cliente li definisce.

**Stand**

| Stato | Vuol dire | Come ci si arriva |
|---|---|---|
| `libero` | Nessun preventivo attivo e nessun contratto per l'edizione | Stato iniziale; dopo un preventivo annullato |
| `in preventivo` | C'è un preventivo attivo | Quando si crea il preventivo |
| `venduto` | C'è un contratto firmato | Alla firma |

Uno stand ha **un solo preventivo attivo** per edizione (ASSUNZIONE). Nei dati nessuno stand è stato venduto più di
una volta nella stessa edizione: 88 stand diversi nel 2024 e 110 nel 2025.

**Contratto**

| Stato | Vuol dire |
|---|---|
| `bozza` | Preventivo in preparazione |
| `in approvazione` | Sconto oltre il 5% e fino al 20%: aspetta l'approvatore |
| `da firmare` | Preventivo definitivo, pronto per la firma |
| `firmato` | Firmato, con `data_firma` |
| `acconto pagato` | C'è la data di pagamento dell'acconto |
| `saldato` | C'è la data di pagamento del saldo |
| `annullato` | L'espositore non accetta |

| Da | A | Quando | Chi | Stato dello stand |
|---|---|---|---|---|
| (nuovo) | `bozza` | Si crea il preventivo | Ufficio commerciale | `libero` → `in preventivo` |
| `bozza` | `da firmare` | Sconto fino al 5% | Ufficio commerciale | `in preventivo` |
| `bozza` | `in approvazione` | Sconto oltre il 5% e fino al 20% | Ufficio commerciale | `in preventivo` |
| `in approvazione` | `da firmare` | L'approvatore approva | Approvatore | `in preventivo` |
| `in approvazione` | `bozza` | L'approvatore rifiuta, con un commento | Approvatore | `in preventivo` |
| `bozza`, `da firmare` | `annullato` | L'espositore non accetta | Ufficio commerciale | → `libero` |
| `da firmare` | `firmato` | L'espositore firma e le vendite sono ancora aperte (data limite, parte 5) | Ufficio commerciale | → `venduto` |
| `firmato` | `acconto pagato` | Si registra la data dell'acconto | Ufficio commerciale | `venduto` |
| `acconto pagato` | `saldato` | Si registra la data del saldo | Ufficio commerciale | `venduto` |

- Uno sconto oltre il 20% non si può salvare.
- Dopo la data limite delle vendite la firma è rifiutata e il contratto resta `da firmare` (IN ATTESA, C8).
- **Attesa dell'approvazione.** Nell'attesa il contratto resta `in approvazione` e lo stand `in preventivo`. Il commerciale
  può sempre ripiegare su uno sconto fino al 5%, che non richiede approvazione. Tempi di risposta, promemoria
  all'approvatore e sostituto dell'approvatore non sono definiti e nessuna domanda al cliente li copre (C7 non li chiede):
  nella prima versione non ci sono (decisione del 01/11/2026,
  `docs/decisioni/2026-11-01-correzione-data-limite-saldi-e-approvazione.md`).
- Lo stato dei pagamenti si ricava dalle due date. L'ordine non è obbligato: nei dati ci sono due contratti con
  l'acconto pagato dopo il saldo (`C2024-0078`, `C2025-0116`).
- «In ritardo» non è uno stato: è un'etichetta che si calcola quando la scadenza è passata e la data di pagamento manca.

## 3. Regole di calcolo del preventivo

### 3.1 Il listino 2026

Il listino è il foglio `Listino_2026`: 20 righe, di cui 18 voci vendibili e 2 condizioni (`COND-ACCONTO`,
`COND-PRELAZ`). È del cliente e non si cambia. L'edizione 2026 è dal 18 al 20 dicembre 2026 (brief p. 3; la conferma è
la domanda C3).

| Codice | Voce | Prezzo | Unità | Disponibilità |
|---|---|---|---|---|
| `SPAZIO-P1` | Area espositiva Console & PC | 190 € | m² | da planimetria |
| `SPAZIO-P2` | Area espositiva Esports & Community | 170 € | m² | da planimetria |
| `SPAZIO-P3` | Area espositiva Indie, Retro & Cosplay | 125 € | m² | da planimetria |
| `MAGG-ANGOLO` | Maggiorazione stand angolo | 10% | sull'area | |
| `MAGG-PENISOLA` | Maggiorazione stand penisola | 15% | sull'area | |
| `MAGG-ISOLA` | Maggiorazione stand isola | 25% | sull'area | |
| `EX-EL3` | Allaccio elettrico 3 kW | 250 € | cad. | |
| `EX-EL6` | Allaccio elettrico 6 kW | 420 € | cad. | |
| `EX-FIBRA` | Connessione fibra dedicata | 600 € | cad. | |
| `EX-ARR` | Arredo base | 25 € | m² | |
| `EX-PASS` | Pass espositore aggiuntivo | 20 € | cad. | |
| `EX-PARK` | Parcheggio carico/scarico | 60 € | cad. | |
| `SP-STAGE` | Naming Main Stage | 40.000 € | pacchetto | 1 |
| `SP-TORNEO` | Sponsor torneo esports | 15.000 € | pacchetto | 3 |
| `SP-COSPLAY` | Sponsor contest cosplay | 8.000 € | pacchetto | 1 |
| `SP-BADGE` | Logo su braccialetto d'ingresso | 12.000 € | pacchetto | 1 |
| `SP-SOCIAL` | Pacchetto contenuti social | 3.000 € | pacchetto | 10 |
| `SP-INDIE` | Sponsor Indie Showcase | 6.000 € | pacchetto | 1 |

### 3.2 La formula

```
area              = mq × prezzo al m² del padiglione dello stand     (SPAZIO-P1, SPAZIO-P2 o SPAZIO-P3)
maggiorazione     = area × percentuale della posizione               (angolo 0,10 · penisola 0,15 · isola 0,25 · linea 0)
extra             = somma di quantità × prezzo unitario              (codici EX-)
sponsorizzazioni  = somma di quantità × prezzo del pacchetto         (codici SP-)
totale a listino  = area + maggiorazione + extra + sponsorizzazioni
imponibile        = totale a listino × (1 − sconto_pct)              (arrotondato al centesimo)
```

**Come si leggono le righe di un contratto.** Ogni contratto ha più righe nel foglio `Righe_contratto` e ogni riga ha un
`codice_voce`. `SPAZIO` non è il nome di una colonna: è uno dei valori di `codice_voce`, e vuol dire «area». Le parole
della formula corrispondono a questi codici:

| Nella formula | `codice_voce` nelle righe di contratto | Cosa rappresenta | Come si calcola la riga |
|---|---|---|---|
| area | `SPAZIO` | L'area espositiva dello stand. Nel listino la stessa voce ha tre nomi, `SPAZIO-P1`, `SPAZIO-P2` e `SPAZIO-P3`, uno per padiglione: stessa cosa con due nomi (parte 4) | mq × prezzo al m² del padiglione |
| maggiorazione | `MAGG` | Il supplemento per gli stand in angolo, penisola o isola. Gli stand in `linea` non ce l'hanno | Percentuale della posizione × area; quantità 1 |
| extra | `EX-EL3`, `EX-EL6` | Allaccio elettrico da 3 kW o da 6 kW. Ogni contratto ne ha uno solo (198 su 198) | 1 × 250 € oppure 1 × 420 € |
| | `EX-FIBRA` | Connessione fibra dedicata (65 righe) | 1 × 600 € |
| | `EX-ARR` | Arredo base dello stand (123 contratti su 198) | mq dello stand × 25 € |
| | `EX-PASS` | Pass espositore aggiuntivi: ci sono in tutti i contratti, da 2 a 20 | Quantità × 20 € |
| | `EX-PARK` | Parcheggio carico/scarico, da 1 a 3 | Quantità × 60 € |
| sponsorizzazioni | `SP-STAGE`, `SP-TORNEO`, `SP-COSPLAY`, `SP-BADGE`, `SP-SOCIAL`, `SP-INDIE` | Pacchetti di sponsorizzazione, con disponibilità limitata | Quantità × prezzo del pacchetto |

Il listino non dice cosa comprenda l'arredo base né quanti pass siano già inclusi nello stand: per il prezzo non serve,
perché conta solo la quantità scritta nella riga.

- La maggiorazione si calcola **sul solo costo dell'area**, mai su extra e sponsorizzazioni (nota del listino:
  «applicata al solo costo area»).
- Lo sconto si toglie dal **totale a listino intero**, extra e sponsorizzazioni compresi. È quello che c'è nei dati. Se
  debba valere anche su extra e sponsorizzazioni è la domanda C7 (IN ATTESA).
- Arredo base: la quantità è i m² dello stand (osservato in tutte le 123 righe `EX-ARR`).
- Disponibilità delle sponsorizzazioni: la leggiamo come il massimo di pacchetti vendibili per edizione (ASSUNZIONE).
  Nel 2024 e nel 2025 non è mai stata superata e nel 2025 tutti i pacchetti sono stati venduti fino alla disponibilità.
- Arrotondamento al centesimo: per tutti i 92 contratti con sconto l'`imponibile_eur` coincide con il totale per
  (1 − sconto) arrotondato al centesimo.

**Prezzi di edizioni diverse.** Ogni contratto conserva i prezzi dell'edizione in cui è stato firmato; per il 2026 vale
il listino.

| Voce | 2024 | 2025 | Listino 2026 |
|---|---|---|---|
| Area P1 / P2 / P3 (€/m²) | 165 / 150 / 110 | 180 / 160 / 120 | 190 / 170 / 125 |
| Extra (allacci, fibra, arredo, pass, parcheggio) | uguali al 2026 | uguali al 2026 | |
| Sponsorizzazioni | 90% del 2026 (per esempio `SP-STAGE` 36.000 €) | uguali al 2026 | |

### 3.3 Tre esempi svolti (listino 2026, solo area e maggiorazione)

| Stand | mq | Posizione | Area | Maggiorazione | Totale |
|---|---|---|---|---|---|
| `P1-A01` | 36 | linea | 36 × 190 = 6.840 € | nessuna | **6.840 €** |
| `P1-A07` | 144 | angolo | 144 × 190 = 27.360 € | 10% = 2.736 € | **30.096 €** |
| `P2-A03` | 96 | penisola | 96 × 170 = 16.320 € | 15% = 2.448 € | **18.768 €** |

### 3.4 Prova sui contratti 2025

Prezzo dell'area del 2025 nel P1: 180 €/m². La formula riproduce `imponibile_listino_eur` di questi tre contratti e di
tutti i 198 del file (vedi «Come l'ho provato»).

| Contratto | Stand | Righe | Totale a listino | Sconto | Imponibile |
|---|---|---|---|---|---|
| `C2025-0089` (firma 18/07/2025) | `P1-C01`, 18 mq, angolo | `SPAZIO` (area) 18 mq × 180 = 3.240 · `MAGG` (maggiorazione angolo) 10% di 3.240 = 324 · `EX-EL3` (allaccio 3 kW) 1 × 250 = 250 · `EX-ARR` (arredo base) 18 mq × 25 = 450 · `EX-PASS` (pass aggiuntivi) 11 × 20 = 220 | **4.484 €** (= `imponibile_listino_eur`) | 0% | 4.484 € |
| `C2025-0094` (firma 12/09/2025) | `P1-A02`, 64 mq, linea | `SPAZIO` (area) 64 mq × 180 = 11.520 · nessuna `MAGG` (stand in linea) · `EX-EL6` (allaccio 6 kW) 1 × 420 = 420 · `EX-ARR` (arredo base) 64 mq × 25 = 1.600 · `EX-PASS` (pass aggiuntivi) 16 × 20 = 320 · `EX-PARK` (parcheggio) 3 × 60 = 180 | **14.040 €** (= `imponibile_listino_eur`) | 0% | 14.040 € |
| `C2025-0105` (firma 30/08/2025) | `P1-A05`, 96 mq, linea | `SPAZIO` (area) 96 mq × 180 = 17.280 · `EX-EL6` (allaccio 6 kW) 1 × 420 = 420 · `EX-ARR` (arredo base) 96 mq × 25 = 2.400 · `EX-PASS` (pass aggiuntivi) 17 × 20 = 340 · `SP-TORNEO` (sponsor torneo) 1 × 15.000 = 15.000 | **35.440 €** (= `imponibile_listino_eur`) | 10% | 35.440 × 0,90 = **31.896 €** |

`C2025-0105` è l'unico dei tre con una **sponsorizzazione** (`SP-TORNEO`, il pacchetto «Sponsor torneo esports»,
15.000 € a pacchetto) e l'unico con uno sconto: l'ho scelto per mostrare l'ordine dei conti. Le sponsorizzazioni sono
rare: 29 contratti su 198 ne hanno almeno una. Una sponsorizzazione non è un extra: è un pacchetto a parte (terzo
gruppo della formula), con disponibilità limitata. Qui lo sconto è del 10% e si applica al totale di 35.440 €: toglie 3.544 €, e 1.500 € di questi sono il 10% della
sponsorizzazione.

### 3.5 Sconti e approvazione

Il docente ha detto che l'approvazione dei preventivi non è il cuore del progetto: si semplifica (analisi §4.1, n. 11).

| Sconto in `Contratti` | Contratti 2024-25 |
|---|---|
| 0% | 106 |
| 5% | 46 |
| 10% | 22 |
| 15% | 11 |
| 20% | 13 |

**Schema proposto (PROPOSTA AL CLIENTE)**

| Sconto richiesto | Chi decide | Contratti 2024-25 |
|---|---|---|
| Fino al 5% | Nessuna approvazione: decide chi vende e il sistema registra chi | 152 su 198 (76,8%) |
| Oltre il 5% e fino al 20% | Un solo approvatore, che approva o rifiuta con un commento | 46 su 198 (23,2%) |
| Oltre il 20% | Non ammesso nel sistema | 0 (il massimo osservato è 20%) |

Chi sia l'approvatore (responsabile commerciale o direzione) è IN ATTESA (C7).

## 4. Corrispondenza fra i codici dei contratti e quelli del listino

Le righe dei contratti scrivono `SPAZIO` e `MAGG` senza dire quale delle tre aree o quale maggiorazione. Il listino ha tre
voci diverse per l'area e tre per la maggiorazione. Servono due regole per passare dagli uni agli altri. Non le scrive il
cliente: le abbiamo **osservate** sui 198 contratti.

- **Regola A, area.** `SPAZIO` + padiglione dello **stand del contratto** (`codice_stand`) dà `SPAZIO-P1`, `SPAZIO-P2` o
  `SPAZIO-P3`. Il codice dello stand comincia sempre con il suo padiglione (130 stand su 130). `SPAZIO-P1` vale per tutti
  i 45 stand del P1, non per uno solo. Nella stessa edizione tutti gli stand venduti dello stesso padiglione hanno lo
  stesso prezzo al m².
- **Regola B, maggiorazione.** `MAGG` + posizione nella descrizione («Maggiorazione angolo», «penisola», «isola») dà
  `MAGG-ANGOLO`, `MAGG-PENISOLA` o `MAGG-ISOLA`. Uno stand in `linea` non ha nessuna riga `MAGG`; gli altri ne hanno
  una sola, con quantità 1. È così in tutti i 198 contratti.
- **Gli altri 12 codici** sono uguali nei contratti e nel listino.
- La chiave è `codice_voce`, non la descrizione: `EX-EL3` ed `EX-EL6` hanno entrambi la descrizione «Allaccio
  elettrico» e i kW stanno solo nel codice.
- Per un preventivo nuovo si fa il percorso inverso: dallo stand si ricavano la riga `SPAZIO-Px` e, se la posizione non è
  `linea`, la riga `MAGG-…`.

| Codice nel contratto | Righe | Come si trova il codice del listino | Codice del listino |
|---|---|---|---|
| `SPAZIO` | 198 | Padiglione dello stand del contratto (regola A) | `SPAZIO-P1`, `SPAZIO-P2` o `SPAZIO-P3` |
| `MAGG` | 74 | Posizione nella descrizione (regola B): angolo 44, penisola 26, isola 4 | `MAGG-ANGOLO`, `MAGG-PENISOLA` o `MAGG-ISOLA` |
| `EX-EL3` | 146 | Uguale | `EX-EL3` |
| `EX-EL6` | 52 | Uguale | `EX-EL6` |
| `EX-FIBRA` | 65 | Uguale | `EX-FIBRA` |
| `EX-ARR` | 123 | Uguale | `EX-ARR` |
| `EX-PASS` | 198 | Uguale | `EX-PASS` |
| `EX-PARK` | 62 | Uguale | `EX-PARK` |
| `SP-STAGE` | 2 | Uguale | `SP-STAGE` |
| `SP-TORNEO` | 6 | Uguale | `SP-TORNEO` |
| `SP-COSPLAY` | 2 | Uguale | `SP-COSPLAY` |
| `SP-BADGE` | 2 | Uguale | `SP-BADGE` |
| `SP-SOCIAL` | 18 | Uguale | `SP-SOCIAL` |
| `SP-INDIE` | 2 | Uguale | `SP-INDIE` |

I 14 codici distinti di `Righe_contratto` (950 righe in tutto) hanno tutti un codice nel listino.

## 5. Pagamenti: acconto, saldo e solleciti

| Cosa | Regola | Da dove viene |
|---|---|---|
| Importo dell'acconto | 30% dell'imponibile dopo lo sconto | La percentuale è del listino (`COND-ACCONTO` = 0,3). La base di calcolo è una ASSUNZIONE |
| Scadenza dell'acconto | `data_firma` + 15 giorni, ma mai dopo la scadenza del saldo | Firma + 15 giorni è osservato in 198 contratti su 198; «mai dopo il saldo» in 197 su 198. Il listino dice «alla firma»: la lettura sotto è una ASSUNZIONE e la regola provvisoria è IN ATTESA (C8) |
| Importo del saldo | Imponibile − acconto versato (il 70% se l'acconto è pagato per intero) | ASSUNZIONE: né il listino né i dati lo scrivono |
| Scadenza del saldo | Primo giorno di fiera − 30 giorni | Listino: «saldo entro 30 giorni prima dell'apertura». Osservato in 198 contratti su 198 |
| Promemoria | 3 giorni prima della scadenza | ASSUNZIONE (analisi §8.2) |
| Sollecito | Il giorno dopo la scadenza, se manca la data di pagamento | ASSUNZIONE (analisi §8.2) |
| Data limite delle vendite | Scadenza del saldo − 15 giorni. Dopo questa data la firma è rifiutata | Parametro dell'edizione (`data_limite_vendite`), vuoto nel 2026 finché il cliente non risponde a C8; la formula darebbe il 03/11/2026. IN ATTESA (C8) |

**Come leggo «alla firma» e «15 giorni».** L'obbligo di pagare l'acconto nasce con la firma e l'espositore ha 15 giorni
per versarlo. Mette d'accordo il listino con i dati (ASSUNZIONE).

**Primo giorno di fiera** è il primo giorno con ingressi ai tornelli. Le scadenze osservate:

| Edizione | Primo giorno di fiera | Scadenza del saldo | Contratti |
|---|---|---|---|
| 2024 | 20/12/2024 | 20/11/2024 | 88 |
| 2025 | 19/12/2025 | 19/11/2025 | 110 |
| 2026 | 18/12/2026 (brief p. 3, da confermare con C3) | 18/11/2026 | |

**Esempio.** `C2025-0089`: imponibile 4.484 €, firma 18/07/2025. Acconto 30% = 1.345,20 € entro il 02/08/2025; saldo
4.484 − 1.345,20 = 3.138,80 € entro il 19/11/2025. Gli importi sono calcolati, non letti: nel file i pagamenti hanno solo
le date.

### Firma vicina alla fiera e data limite delle vendite (2026)

Il saldo del 2026 scade il 18/11/2026. L'acconto scade 15 giorni dopo la firma: per chi firma tardi cade dopo il saldo,
oppure il saldo è già scaduto alla firma.

**Cosa dicono i dati.** L'acconto scade prima del saldo in 197 contratti su 198. Nel 2024 sempre (margine minimo 5
giorni); nel 2025 una volta: `C2025-0120`, firmato il 06/11/2025, con l'acconto in scadenza il 21/11/2025 e il saldo il
19/11/2025, cioè il saldo scade 2 giorni prima dell'acconto. L'acconto è stato pagato il 16/11/2025 e il saldo il
22/11/2025: l'ordine dei pagamenti è regolare, quindi non è l'anomalia «acconto pagato dopo il saldo» (2 casi).
L'ultima firma è del 31/10/2024 nel 2024 (20 giorni prima della scadenza del saldo, 50 prima dell'apertura) e del
06/11/2025 nel 2025 (13 giorni prima del saldo, 43 prima dell'apertura). Nel 2025 sono meno dei 15 giorni che servono
all'acconto: è il caso di `C2025-0120`.

**Esempio svolto, senza la regola.** Firma il 05/11/2026: l'acconto (firma + 15 giorni) scade il 20/11/2026 e il saldo il
18/11/2026, cioè l'acconto scade 2 giorni dopo il saldo. Dal 20/11/2026 all'apertura (18/12/2026) passano 28 giorni, e
non i 30 che servono al saldo.

**Regola provvisoria, IN ATTESA (C8).** Parte dalla decisione di Firas del 31/10/2026
(`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`), corretta poi da lui: al posto della data del 05/11,
che la decisione e la task riportavano, si usa la formula.

1. **Data limite delle vendite = scadenza del saldo − 15 giorni.** Così l'acconto (firma + 15 giorni) non cade mai dopo
   il saldo. Dopo la data limite non si firma più (errore 409 «vendite chiuse»).
2. **Per il 2026 la formula dà il 03/11/2026** (18/11/2026 − 15 giorni). È un esempio e non una data decisa: IN ATTESA (C8).
3. **La data è un parametro dell'edizione** (`data_limite_vendite`) e non sta nel codice. Nel 2026 resta vuoto finché il
   cliente non risponde a C8. Se fosse impostato, il contratto del SAL 2 (13/11/2026) e le prove di dicembre
   riceverebbero l'errore 409 «vendite chiuse».
4. **Regola di sicurezza.** L'acconto non è mai dopo il saldo: se firma + 15 giorni supera la scadenza del saldo, il
   sistema taglia la scadenza dell'acconto al giorno del saldo. Quindi nessun vincolo ordina le due scadenze, che possono
   coincidere: la schermata dei pagamenti lo dice chiaramente (M4 - T4) e il flusso dei solleciti manda un solo
   promemoria che nomina le due scadenze (M5 - T2).

Applicata ai dati, la formula avrebbe dato come data limite il 05/11/2024 e il 04/11/2025.
Con quelle date 197 contratti su 198 hanno firmato in tempo; l'unico fuori è `C2025-0120` (firma 06/11/2025).

Con il parametro vuoto, come nel 2026 finché C8 non ha risposta, la regola di sicurezza dà questo:

| Firma | L'acconto scade (firma + 15) | Il saldo scade | Giorni dalla firma all'apertura | Scadenza dell'acconto con la regola di sicurezza |
|---|---|---|---|---|
| 03/11/2026 (data limite dalla formula) | 18/11/2026 | 18/11/2026: lo stesso giorno | 45 | 18/11/2026 |
| 05/11/2026 (esempio senza la regola) | 20/11/2026: dopo il saldo | 18/11/2026 | 43 | 18/11/2026: tagliata al giorno del saldo |
| 13/11/2026 (SAL 2) | 28/11/2026: dopo il saldo | 18/11/2026 | 35 | 18/11/2026: tagliata al giorno del saldo |
| 20/11/2026 | 05/12/2026 | 18/11/2026: già passato alla firma | 28 | 18/11/2026: già passata alla firma, caso da chiarire con C8 |
| 10/12/2026 | 25/12/2026: dopo la fiera | 18/11/2026: già passato alla firma | 8 | 18/11/2026: già passata alla firma, caso da chiarire con C8 |

### Come sono i dati dei pagamenti (grezzo)

- Il foglio `Contratti` ha solo le date (`acconto_pagato_il`, `saldo_pagato_il`). Gli unici importi sono
  `imponibile_listino_eur` e `imponibile_eur`. Se registrare gli importi lo chiede C8.
- 190 contratti su 198 hanno la data di pagamento dell'acconto e 190 quella del saldo. Le righe anomale, citate per id:

| Anomalia | Contratti | Come la trattiamo |
|---|---|---|
| Acconto senza data, saldo pagato (8) | `C2024-0006`, `C2025-0093`, `C2025-0095`, `C2025-0141`, `C2025-0157`, `C2025-0171`, `C2025-0189`, `C2025-0197` | Date mancanti più che crediti: anomalia, non sollecito (analisi §8.2) |
| Saldo senza data, acconto pagato (8) | `C2024-0019`, `C2024-0027`, `C2024-0085`, `C2025-0099`, `C2025-0102`, `C2025-0108`, `C2025-0144`, `C2025-0169` | Date mancanti, come gli 8 acconti senza data: anomalia e non credito aperto (ASSUNZIONE; 3 nel 2024, 5 nel 2025). L'analisi §8.2 li chiama «veri importi aperti» e C8 lo chiede al cliente |
| Acconto pagato dopo il saldo (2) | `C2024-0078`, `C2025-0116` | Anomalia da gestire con le regole di qualità (M1 - T4) |

- **Perché li tratto come date mancanti.** In quelle righe è vuota solo la data del saldo: l'acconto è pagato in tutte e 8.
  Nel foglio `Contratti` le celle vuote sono solo `id_espositore` e `partita_iva` (88, i contratti 2024) e le date: 8 per
  l'acconto e 8 per il saldo. Lo stesso numero fa pensare allo stesso tipo di dato mancante. È un'osservazione e non una
  prova: se il cliente risponde che sono crediti aperti (C8), passano da anomalia a credito aperto.
- **Ritardi sull'acconto:** 121 acconti su 190 con data sono stati pagati dopo la scadenza (63,7%), con 18,4 giorni di
  ritardo medio sui ritardatari e 45 al massimo. L'analisi scrive 61%: sono gli stessi 121, divisi per 198 contratti
  invece che per 190 (gli 8 senza data). I solleciti servono davvero.

## 6. Prelazione e rinnovo

- **Listino:** `COND-PRELAZ`, «Prelazione espositori edizione precedente», nota «fino al 31 marzo 2026 sullo stesso
  stand». Non ha prezzo. Al 31/10/2026 è già scaduta.
- **Contratti:** la colonna `rinnovo` è vero/falso. Nel 2024 nessun contratto è un rinnovo; nel 2025 lo sono 70 su 110.
  Secondo l'analisi (§8.3) vuol dire «ha già esposto nel 2024»; la conferma è C6. Non si può controllare sui dati
  adesso, perché i contratti 2024 non hanno `id_espositore` (si agganciano in M2 - T8).
- **Regola programmabile (ASSUNZIONE):** ha diritto alla prelazione l'espositore con un contratto firmato nell'edizione
  precedente, sullo stesso stand, fino alla data di scadenza della prelazione. La data è un parametro dell'edizione e non
  va scritta nel codice.
- **IN ATTESA (C6):** se il rinnovo riguarda il 2026 (per gli stand ancora da vendere) o l'edizione del 2027, e se la
  prelazione vale ancora. Il flusso della campagna di rinnovo (M5 - T3) dipende da questa risposta.
- Gli sconti per rinnovo progressivo e per più stand sono la proposta P4 (analisi §4.2): si costruiscono solo se il
  cliente approva (M4 - T7).

## 7. Punti aperti

| Codice | N. mockup | Domanda (testo intero) | Priorità | Cosa blocca | Nel frattempo |
|---|---|---|---|---|---|
| C6 | 6 | «Rinnovo e prelazione. Riguarda il 2026 o il 2027? La prelazione vale ancora? Nei contratti `rinnovo = 1` significa «ha già esposto nel 2024»?» | P1 (alta) | La campagna di rinnovo (M5 - T3) e la regola della prelazione | Regola della parte 6, ASSUNZIONE; la data della prelazione è un parametro |
| C7 | 7 | «Sconti. Qual è la regola? Chi approva sopra il 5%? Lo sconto vale anche su extra e sponsorizzazioni? Confermate la griglia proposta (analisi §4.2, proposta P4)?» | P1 (alta) | Il flusso di approvazione (M5 - T1) | Schema della parte 3.5, PROPOSTA AL CLIENTE; lo sconto si applica al totale intero, come nei dati |
| C8 | 8 | «Pagamenti. Acconto alla firma o 15 giorni dopo? Registrate gli importi o solo le date? Gli 8 saldi senza data (3 nel 2024, 5 nel 2025) sono crediti aperti? C'è una data oltre la quale non si vendono più stand? Se si firma dopo la scadenza del saldo, come si pagano acconto e saldo?» | P1 (alta) | I solleciti (M5 - T2) e il rifiuto della firma dopo la data limite (M3 - T9) | Regola provvisoria della parte 5, IN ATTESA; lettura «obbligo alla firma, 15 giorni per versare», ASSUNZIONE; si registrano solo le date; gli 8 saldi senza data sono date mancanti e non crediti, ASSUNZIONE |

Tutte e tre sono **IN ATTESA** del cliente.

**Le ultime due frasi di C8** (la data limite delle vendite e la firma dopo il saldo) le ha aggiunte Firas il 31/10, dopo
la segnalazione fatta scrivendo questa task: nessuna delle domande dell'elenco le copriva. Il numero delle domande al
cliente non cambia.

**Dipende anche da C3** («Edizione 2026. Confermate il 18–20 dicembre? Orari di apertura e chiusura?»): la scadenza del
saldo del 2026 (18/11/2026) si calcola dal primo giorno di fiera.

## Cosa ho fatto

- Letto per intero, in sola lettura, `Listino_2026` (20 righe), `Planimetria` (130 stand), `Contratti` (198 contratti) e
  `Righe_contratto` (950 righe), più le parti dell'analisi, del brief e della commessa indicate dalla task.
- Scritto le sette parti: schema del processo, stati, calcolo del preventivo con tre esempi e tre contratti veri,
  corrispondenza dei 14 codici, pagamenti, prelazione e rinnovo, punti aperti.
- Provato la formula e le regole di corrispondenza su tutti i 198 contratti, non solo sugli esempi.
- Dopo la prima stesura Firas ha aggiornato la task (31/10): firma tardiva, data limite delle vendite e due frasi in più
  in C8. Ho riscritto la parte 5, aggiornato le parti 1, 2 e 7 e rifatto tutte le prove. Il limite del 05/11 l'ho
  individuato io (l'acconto del 20/11 cade a 28 giorni dall'apertura e non a 30); Firas ha poi corretto la data limite con
  la formula (saldo − 15 giorni), che per il 2026 dà il 03/11, e io l'ho scritta al posto del 05/11.
- Spuntato M1 - T1 in `docs/task/README-STATO.md`.

## Come l'ho provato

Gli script di prova stanno fuori dal repository e leggono l'xlsx in sola lettura. Prima di fidarmi di un controllo ho
guardato quanto leggeva: 130 stand, 20 voci di listino, 198 contratti, 950 righe di contratto e 135 espositori.

**Sui dati**

| Controllo | Esito |
|---|---|
| Area + maggiorazione + extra + sponsorizzazioni = `imponibile_listino_eur`, e listino × (1 − sconto) = `imponibile_eur` | Tornano in 198 contratti su 198 |
| I tre esempi del listino 2026 (`P1-A01`, `P1-A07`, `P2-A03`) | 6.840 €, 30.096 €, 18.768 € |
| `C2025-0089`, `C2025-0094`, `C2025-0105`: somma delle righe contro `imponibile_listino_eur` | 4.484 €, 14.040 €, 35.440 €: coincidono |
| Regola A: il prefisso del codice stand è il suo padiglione | 130 stand su 130 |
| Regola A: lo stand nella descrizione di `SPAZIO` è quello del contratto | 198 righe su 198 |
| Regola A: prezzo al m² per edizione e padiglione | Un solo prezzo per ogni coppia (2024: 165/150/110; 2025: 180/160/120) |
| Regola B: `MAGG` coerente con la posizione dello stand (nessuna per `linea`, una sola con quantità 1 per le altre) | 198 contratti su 198 |
| Codici distinti in `Righe_contratto` | 14, su 950 righe; tutti nella tabella della parte 4 con il numero giusto di righe |
| Quantità di `EX-ARR` uguale ai mq dello stand | 123 righe su 123 |
| Contratti con almeno una sponsorizzazione, e quali dei tre contratti di prova | 29 su 198; fra i tre, solo `C2025-0105` |
| Righe degli extra, come scritte nella legenda della parte 3.2: un solo allaccio elettrico per contratto, quantità 1 per allacci e fibra, pass in ogni contratto, un solo arredo base per contratto che lo ha | Confermato sui 198 contratti |
| Sponsorizzazioni vendute per edizione contro la disponibilità del listino | Mai oltre; nel 2025 tutti i pacchetti sono esauriti |
| `imponibile_eur` arrotondato al centesimo | 92 contratti con sconto su 92 |
| Nessuno stand venduto due volte nella stessa edizione | 0 casi; 88 e 110 stand diversi |
| Acconto: `acconto_scadenza` − `data_firma` | 15 giorni in 198 contratti su 198 |
| Saldo: `saldo_scadenza` contro il primo giorno con ingressi ai tornelli | 30 giorni prima in 88 contratti su 88 (2024) e 110 su 110 (2025) |
| Acconto che scade prima del saldo | 197 contratti su 198; l'eccezione è `C2025-0120`, con i pagamenti in ordine regolare (acconto pagato il 16/11/2025, saldo il 22/11/2025), come scrive Firas |
| Ultima firma di ogni edizione contro la scadenza del saldo e l'apertura | 2024: 20 e 50 giorni prima; 2025: 13 e 43 giorni prima |
| Data limite dalla formula (saldo − 15 giorni) nelle tre edizioni, e contratti firmati in tempo | 05/11/2024, 04/11/2025 e 03/11/2026; 197 contratti su 198 in tempo, l'unico fuori è `C2025-0120` |
| Liste dell'Appendice A dell'analisi, ricalcolate | 8 + 8 + 2 contratti, con gli stessi id |
| Celle vuote nel foglio `Contratti`, e acconto dei saldi senza data | Solo `id_espositore` e `partita_iva` (88), 8 date di acconto e 8 di saldo; i saldi senza data hanno tutti l'acconto pagato |
| Acconti pagati dopo la scadenza | 121 su 190 con data (63,7%); 121 su 198 sono il 61% dell'analisi |
| `rinnovo` per edizione | Nessuno nel 2024; 70 su 110 nel 2025 |

**Sul documento**

| Controllo | Esito |
|---|---|
| Uno script ricalcola dai dati ogni numero, data e id scritti nel documento (importi in formato italiano, scadenze, conteggi, i 14 codici, i 20 codici e i prezzi del listino) e controlla che siano nel testo | 263 controlli, tutti riusciti |
| Il testo di C6, C7 e C8 nella parte 7 contro quello della task aggiornata da Firas | Identico, parola per parola |
| `grep -c '^## '` (almeno 7) | 11 |
| `grep -c -e '6.840' -e '30.096' -e '18.768'` (almeno 3) | 5 |
| `grep -c -E 'SPAZIO-P1\|MAGG-ANGOLO'` (almeno 1) | 10 |
| `grep -c -E '^## [1-7]\. '`: le sette parti numerate, più stretto del controllo della task | 7 |
| Nel testo non c'è nessuna ragione sociale (135 controllate) né partita IVA degli espositori | 0 trovate |
| `git status` | Cambiano solo `README-STATO.md` (una riga) e il nuovo documento; `desktop.ini` non è incluso |
| Righe di coautore o di firma dello strumento, e il suo nome, nei due file | Nessuna riga |
| `sha256sum -c SHA256SUMS.txt` in `dati/originali/` | 7 `OK` su 7 |

**Rimetti il difetto.** Un controllo che passa anche con il difetto dentro non è un controllo. Ho messo difetti, uno alla
volta, in copie del documento (fuori dal repository) e ho guardato chi se ne accorge:

| Difetto messo nella copia | I tre `grep` della task | Lo script sui dati |
|---|---|---|
| Tolta l'intestazione della parte 4 | Non se ne accorgono (restano più di 7 sezioni); il `grep` sulle parti numerate sì | Si ferma con un errore |
| Cambiato in tutto il testo l'importo di un esempio | Non se ne accorgono (restano più di 3 righe) | Se ne accorge |
| Tolta una riga della tabella dei codici | Non se ne accorgono | Se ne accorge |
| Cambiato l'id del contratto con l'acconto oltre il saldo | Non se ne accorgono | Se ne accorge |
| Sostituiti i codici del listino dell'area e della maggiorazione | Se ne accorgono (0 righe) | Se ne accorge |
| Cambiato il prezzo dell'area del P1 | Non se ne accorgono | Se ne accorge |
| Cambiata la data di scadenza del saldo 2026 | Non se ne accorgono | Se ne accorge |
| Aggiunta in fondo una ragione sociale vera | Non se ne accorgono | Se ne accorge |
| Tolte le ultime due frasi di C8, quelle aggiunte da Firas | Non se ne accorgono | Se ne accorge |
| Cambiata la data dell'esempio svolto senza la regola | Non se ne accorgono | Se ne accorge |
| Cambiata la data di pagamento dell'acconto del contratto fuori ordine | Non se ne accorgono | Se ne accorge |
| Rimesso il vecchio blocco delle due domande scritte a parte, ora dentro C8 | Non se ne accorgono | Se ne accorge |
| Lasciato nel testo un segnaposto non riempito | Non se ne accorgono | Se ne accorge |
| Tolta dalla legenda delle righe la riga del parcheggio | Non se ne accorgono | Se ne accorge |
| Cambiato nella legenda il numero di contratti con un solo allaccio elettrico | Non se ne accorgono | Se ne accorge |
| Cambiato il numero di contratti con una sponsorizzazione | Non se ne accorgono | Se ne accorge |
| Cambiata la data limite del 2026 data dalla formula | Non se ne accorgono | Se ne accorge |
| Cambiato il numero di contratti firmati in tempo con la formula | Non se ne accorgono | Se ne accorge |
| Tolta la frase sul parametro vuoto nel 2026 | Non se ne accorgono | Se ne accorge |
| Rimessa nel testo la data del 5/11 come data da proporre | Non se ne accorgono | Se ne accorge |
| Cambiato il trattamento degli 8 saldi senza data, da date mancanti a crediti | Non se ne accorgono | Se ne accorge |
| Cambiato il numero di contratti 2024 con le celle vuote | Non se ne accorgono | Se ne accorge |
| Rimessa la vecchia lettura dei saldi senza data come crediti | Non se ne accorgono | Se ne accorge |
| Cambiata la frase sull'attesa dell'approvazione, con tempi e sostituto presentati come già definiti | Non se ne accorgono | Se ne accorge |

Il primo giro di prove ha trovato due buchi nello script: non controllava gli id dei contratti e non controllava i
codici del listino. Li ho aggiunti. Dopo l'aggiornamento di Firas ho riscritto lo script (la cartella temporanea della
sessione precedente era stata cancellata), ho aggiunto il confronto con il testo della task e ho rifatto tutte le
prove: 24 difetti, tutti trovati dallo script. I tre `grep` della task da soli non bastano: per questo ho usato lo
script e il `grep` più stretto sulle parti.

**Schema Mermaid.** Dopo il push ho aperto il documento su GitHub e lo schema della parte 1 si vede disegnato.

## Cosa ho deciso

- **Stati di stand e contratto:** una proposta nostra, tutta ASSUNZIONE, con un solo preventivo attivo per stand.
- **Acconto e saldo:** obbligo alla firma con 15 giorni per versare; importo 30% dell'imponibile dopo lo sconto; saldo come
  resto. Tutto ASSUNZIONE, C8 resta aperta.
- **Gli 8 saldi senza data:** li tratto come date mancanti (errore di inserimento) e non come crediti aperti, perché nelle
  stesse righe tutto il resto è compilato. È una ASSUNZIONE mia e differisce dall'analisi §8.2, che li chiama «veri
  importi aperti»: lo segnalo a Firas nella pull request.
- **Primo giorno di fiera:** il primo giorno con ingressi ai tornelli, e non l'«apertura» in generale.
- **Data limite delle vendite:** non uso il 05/11 che c'era nella decisione del 31/10 e nella task. Su indicazione di
  Firas scrivo la formula «scadenza del saldo − 15 giorni», che per il 2026 dà il 03/11, come esempio e non come data
  decisa: IN ATTESA (C8). Nel 2026 il parametro resta vuoto finché il cliente non risponde.
- **Regola di sicurezza sull'acconto:** non è mai dopo il saldo e il sistema lo taglia al giorno del saldo. È una regola
  di Firas, non mia: ne mostro le conseguenze nella tabella del 2026.
- **Regole di corrispondenza dei codici:** le scrivo come osservate nei dati e non come regole del cliente.
- **Contratti di prova:** `C2025-0089` (con `MAGG`), `C2025-0094` (senza `MAGG`) e `C2025-0105` (con sconto e
  sponsorizzazione). Nessuno è nelle liste anomale dell'Appendice A dell'analisi.
- **Sconto sul totale intero**, extra e sponsorizzazioni compresi, perché è quello che fanno i dati; se è giusto lo dice
  C7.
- **Ritardi sull'acconto:** riporto 63,7% (su 190) e spiego perché l'analisi scrive 61% (su 198). Non cambio l'analisi.

## Cosa resta aperto

1. **C6, C7, C8** (C8 con le due frasi aggiunte da Firas) aspettano il cliente (SAL 1 del 6/11).
2. **Correzione nei documenti di Firas.** La task M1 - T1 non dice più 05/11 (corretta il
   01/11/2026) e la decisione del 31/10 (`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`) è corretta dalla
   nota `docs/decisioni/2026-11-01-correzione-data-limite-saldi-e-approvazione.md`: in `docs/decisioni/` non si riscrive. Finché C8
   non ha risposta il parametro resta vuoto, altrimenti il contratto del SAL 2 (13/11/2026) e le prove di dicembre
   riceverebbero l'errore 409 «vendite chiuse».
3. **C3**: la data dell'edizione 2026 (18-20 dicembre nel brief, «fine novembre» nella commessa) cambia la scadenza del
   saldo.
4. **Anomalie dei pagamenti** (date mancanti, acconto dopo il saldo): le tratterà M1 - T4 con le regole di qualità, non
   questa task.
5. **Gli 8 saldi senza data.** L'analisi (§8.2) li chiama importi aperti, il documento li tratta come date mancanti
   (ASSUNZIONE). Firas ha deciso il 01/11/2026 di non scegliere finché C8 non risponde: stesso trattamento in tutte le task
   (quarantena, nessun sollecito), che dicono «forse crediti aperti».
6. **Attesa dell'approvazione degli sconti.** Nessun documento definisce tempi di risposta, promemoria o sostituto
   dell'approvatore, e C7 non li chiede. Firas ha deciso il 01/11/2026 di non aggiungere niente a C7: nella prima versione
   non ci sono, ed è scritto come limite noto in M5 - T1 (Babacar).
