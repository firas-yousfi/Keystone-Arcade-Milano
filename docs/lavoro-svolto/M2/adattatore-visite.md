# M2 - T12 · Adattatore visite agli stand 2025

Autore: Vincenzo Angellotti (BID) · fatto il 18/11/2026 (entro 18/11) · ramo `m2-t12-adattatore-visite-agli-stand-2025`

Due adattatori in Node.js (decisione del 2/11/2026), sul modello di quello dei tornelli. Il primo porta le visite agli
stand del 2025 nel database: copia fedele nel grezzo, regole `Q-VIS-…`, conteggi orari in `pulito.visita_oraria`,
quarantena. Gli stand venduti senza dati sono «nessun dato» in una vista, mai zero. Il secondo porta i contatti 2025
**senza l'e-mail**, come ha scelto il team con Firas il 16/11 (scelta B). Come si usano: `caricamento/visite/LEGGIMI.md`
e `caricamento/contatti/LEGGIMI.md`.

## 1. Cosa ho fatto

- **Dipendenze.** M1 - T4, M2 - T4, M2 - T10, M2 - T15 e M3 - T1 sono spuntate. **M2 - T9 no**: il caricamento del
  commerciale è unito (#168, #170) e il documento di Alessio dice che la spunta la decide Firas. Con il sì di Firas
  sono andato avanti e ho lanciato `npm run commerciale` solo sul Docker locale.
- **Letture.** La task per intero con le Novità del 5/11, 6/11 e 16/11 (vale l'ultima), la decisione
  `docs/decisioni/2026-11-16-contatti-2025.md`, la nota del 16/11 in `docs/lavoro-svolto/M1/regole-di-qualita.md`,
  le regole Q-VIS e Q-CON in V010, lo schema delle visite (V003, V005) e il dizionario dati.
- **La migrazione è `V012`, non `V011`.** Le Novità del 16/11 e la decisione dicono `V011`, ma `V011` esiste già: sono
  le viste KPI di Alessio (M2 - T11), unite il 18/11. Il contenuto approvato da Firas è lo stesso, con il numero dopo.
  `db/migrazioni/V012__contatti_2025_e_stand_senza_dati.sql` crea:
  - `grezzo.contatti_2025`: il file dei contatti senza la colonna `email`;
  - `pulito.contatto`: i contatti utilizzabili, con `primo_contatto_in_fiera`, senza e-mail né impronta;
  - il testo nuovo di Q-CON-01…04 in `qualita.regola` (Q-CON-01 non più attiva, Q-CON-02 e Q-CON-03 in quarantena);
  - la vista `kpi.stand_senza_dati`. **Per questa parte serve il sì di Firas**: il 16/11 ha approvato solo le due
    tabelle e il testo delle regole; la vista la chiede la task.
  - la lettura delle due tabelle nuove a `ruolo_api`, come V009.
- **Visite** (`caricamento/visite/`): `carica.mjs`, tre file SQL (prepara, regole, scrivi), `prova.mjs` e `LEGGIMI.md`.
- **Contatti** (`caricamento/contatti/`): gli stessi file. L'e-mail si legge solo in memoria in `carica.mjs`, per
  riconoscere la stessa persona; al database arrivano solo due sì/no per riga.
- `caricamento/package.json`: `npm run visite`, `visite:prova`, `contatti`, `contatti:prova`.
- Il dizionario dati ha una sezione «M2 - T12 · V012»; `db/LEGGIMI.md` ha la riga di V012.
- Non ho toccato `dati/originali/`. Nessuna e-mail, nessun nome e nessuna riga dei contatti in questo documento o nei
  LEGGIMI: solo conteggi, codici di regola e nomi di colonne.

## 2. Come si rilancia

Dalla cartella `caricamento/`, con il database acceso e le migrazioni fino a V012, dopo biglietteria e commerciale:

```
npm run visite
npm run contatti
npm run visite:prova -- --tutto      # solo sul Docker locale
npm run contatti:prova -- --tutto    # solo sul Docker locale
```

Ogni lancio è una transazione sola e si può ripetere: due lanci danno lo stesso database (provato con un'impronta).

## 3. Le regole applicate, con i conteggi

### Visite (`visite_stand_2025`)

| Regola | Cosa fa | Viste | Corrette | In quarantena |
|---|---|---|---|---|
| Q-VIS-01 | Fuori orario (prima delle 09:00 o dopo la fascia delle 18:00): quarantena | 1 | 0 | 1 |
| Q-VIS-02 | Più di 10 volte la media delle altre righe dello stand: quarantena | 1 | 0 | 1 |
| Q-VIS-03 | Stand venduto senza nessuna riga: «nessun dato» (conta stand, non righe) | 26 | 0 | 0 |
| Q-VIS-04 | Fascia senza riga di uno stand con dati: «nessun dato» (conta fasce, non righe) | 70 | 0 | 0 |
| Q-VIS-05 | Zero scansioni: valore vero, diverso da «nessun dato» | 159 | 0 | 0 |
| Q-VIS-06 | Ogni riga è un conteggio orario | 2.451 | 0 | 0 |
| Q-VIS-07 | Stand sconosciuto o non venduto nel 2025: quarantena | 0 | 0 | 0 |

La riga in quarantena è una sola, la 2.451 (`P1-A02`, 19/12/2025, 08:00, 912 scansioni), con due voci: Q-VIS-01 e
Q-VIS-02 (62,5 volte la media delle altre 29 righe dello stand, 14,6). Nel bilancio conta una volta:
2.451 = 2.450 + 1. La proposta per l'ufficio riporta la risposta del cliente del 5/11: è il test del dispositivo.

### Contatti (`contatti_2025`)

| Regola | Cosa fa | Viste | Corrette | In quarantena |
|---|---|---|---|---|
| Q-CON-01 | «File storico»: non vale più (`attiva` = falso) | 0 | 0 | 0 |
| Q-CON-02 | Nessun consenso: quarantena, senza e-mail | 9 | 0 | 9 |
| Q-CON-03 | Fascia 14–17: quarantena, senza e-mail | 14 | 0 | 14 |
| Q-CON-04 | Stessa e-mail in più righe: resta nel pulito, il primo contatto ha `primo_contatto_in_fiera` = sì | 38 | 18 | 0 |

Le 38 righe di Q-CON-04 sono 19 indirizzi: 37 righe nel pulito e 1 in quarantena. «Corrette» sono le 18 righe che
restano nel pulito con `primo_contatto_in_fiera` = no.

### I numeri del «Fatto quando»

| Controllo | Atteso | Ottenuto |
|---|---|---|
| Visite: righe, stand e scansioni nel grezzo | 2.451, 84, 36.213 | 2.451, 84, 36.213 |
| Visite: la riga da 912 in quarantena con il motivo; scansioni nel pulito | sì; 35.301 | sì (Q-VIS-01 e Q-VIS-02); 35.301 |
| Stand venduti senza dati | 26: P1 10, P2 5, P3 11 | 26: P1 10, P2 5, P3 11 |
| Uno zero al posto di «nessun dato» | nessuno | nessuno: 159 zeri nel pulito, quelli del file; nessuna riga per gli stand senza dati |
| Fasce mancanti | 70 = 84 × 30 − 2.450 | 70 |
| Contatti: righe nel grezzo | 1.707 | 1.707 |
| Contatti: nel pulito, persone diverse | 1.684, 1.666 (Novità del 16/11) | 1.684, 1.666 |
| Contatti: in quarantena | 23 = 9 Q-CON-02 + 14 Q-CON-03 | 23 = 9 + 14 |
| Due lanci danno gli stessi numeri | sì | sì, stessa impronta del database |

Il «Fatto quando» della task dice ancora «1.666 nel pulito, 41 in quarantena»: vale la Novità del 16/11 (1.684 nel
pulito, 1.666 con `primo_contatto_in_fiera`, 23 in quarantena).

## 4. Come l'ho provato

Tutto sul Docker locale (`db/.env` senza `DB_HOST`), mai su Azure.

| Prova | Esito |
|---|---|
| Conteggi dal CSV con uno script a parte, prima di scrivere codice (solo numeri stampati) | tutti come nella task e nella decisione del 16/11 |
| `bash da-zero.sh`: database ricreato con V001…V012, poi biglietteria, tornelli, commerciale, visite, contatti | tutto carica, i numeri tornano |
| `npm run visite` e `npm run contatti` lanciati due volte di fila | uscite identiche |
| `npm run visite:prova -- --tutto` | uscita 0: 18 controlli, 9 difetti rimessi e visti, due lanci con la stessa impronta, copia con tre righe sbagliate, database tornato com'era |
| `npm run contatti:prova -- --tutto` | uscita 0: 12 controlli, 8 difetti rimessi e visti, due lanci con la stessa impronta, copia con due righe inventate, database tornato com'era |
| Nessuna e-mail del file nel database | le e-mail del file, tenute in memoria e mai stampate, non ci sono in nessuna delle 202 colonne di testo del database |
| `npm run biglietteria:prova`, `npm run tornelli:prova`, `db/prove/kpi_parte1.sql`, `db/prova/controlli-*.sql` | riusciti: V012 e i caricamenti nuovi non cambiano niente |

**I difetti rimessi** (in una transazione annullata): per le visite una riga persa, uno zero inventato al posto di
«nessun dato» (in uno stand senza dati e in un'ora mancante), la riga da 912 nel pulito, il grezzo cambiato, una riga
diventata del simulatore, una voce di quarantena tolta, un contatore e una regola sbagliati. Per i contatti un contatto
perso, un secondo contatto segnato come primo, il grezzo cambiato, un «@» nel pulito, un'e-mail (inventata) in una
tabella del commerciale, una voce di quarantena tolta, un contatore sbagliato, Q-CON-01 di nuovo attiva. La prova si
accorge di tutti.

**Le righe sbagliate su una copia** (fuori da `dati/originali/`). Visite: un'ora alle 07:00, uno stand inventato e la
prima riga con 500 scansioni vanno in quarantena (Q-VIS-01, Q-VIS-07, Q-VIS-02) e la fascia della riga anomala
diventa «nessun dato» (fasce mancanti 71). Contatti: due righe della stessa persona inventata (`@esempio.invalid`),
una senza consenso (in quarantena) e una con il consenso, che diventa il suo primo contatto in fiera; l'e-mail della
copia non entra nel database.

**Una prova che non riesce, ma non per questa task.** `db/prove/vincoli.sql` si ferma con «duplicate key … pk_regola»:
inserisce la regola `Q-VIS-01`, che dal 16/11 scrive già V010 (M2 - T10). L'ho verificato su due database ricreati da
zero: con V001–V011, cioè `main` senza V012, si ferma alla stessa riga (518); con V001–V009 dà «TUTTE LE PROVE SONO
RIUSCITE». Non l'ho toccata: è nei punti aperti.

## 5. Le scelte che ho fatto

- **Soglia del valore anomalo: 10 volte la media delle altre righe dello stand**, la regola di M1. Sul file separa
  bene: la riga da 912 è 62,5 volte, la seconda più alta 4,05 volte (`P2-C14`); con una soglia fra 4,1 e 62 il
  risultato non cambia. È la costante `SOGLIA_ANOMALO` in `caricamento/visite/carica.mjs`.
- **Una voce di quarantena per regola**, come i tornelli: la riga da 912 ne ha due. Il bilancio conta le righe, non le
  voci.
- **Le 70 fasce mancanti restano senza riga** (ASSUNZIONE della task, confermata dal cliente il 5/11: un'ora senza riga
  è dato mancante, di solito scanner spento o senza rete). Il contatore di Q-VIS-04 conta le fasce, quello di Q-VIS-03
  gli stand: non sono righe del file.
- **La granularità è la tabella.** La task chiede una «colonna di granularità»; lo schema v1, congelato, tiene i
  conteggi orari in `pulito.visita_oraria` e le scansioni singole in `pulito.visita`, e la vista
  `pulito.visite_per_ora` le unisce con la colonna `granularita` (`ora` o `scansione`). Le righe del 2025 hanno
  `origine = 'reale'`. Non ho aggiunto colonne.
- **`kpi.stand_senza_dati` guarda solo le edizioni con almeno una visita reale.** Senza questo filtro la vista
  elencava anche tutti gli stand del 2024 (quando gli scanner non c'erano) e del 2026 (fiera non ancora fatta), e il
  comando di prova della task, che non filtra l'edizione, dava 52, 21, 41. Uno stand è «venduto» se ha un contratto
  `firmato`; le visite del simulatore non contano.
- **Il pulito si cancella e si riscrive** (solo le righe reali dell'edizione): né `pulito.visita_oraria` né
  `pulito.contatto` hanno numeri progressivi o tabelle che puntano a loro. La quarantena invece si aggiorna, per non
  perdere lo stato delle anomalie gestite.
- **L'e-mail solo in memoria.** Al database arrivano due sì/no per riga (e-mail ripetuta, primo contatto), in una
  tabella di lavoro che sparisce alla fine della transazione. Il primo contatto di una persona è il primo
  **utilizzabile** in ordine di tempo; a parità di minuto, la riga prima nel file (nel file non succede). Prima di
  confermare, il caricamento annulla tutto se una riga scritta contiene «@».
- **Q-CON-01 resta in `qualita.regola` con `attiva` = falso**, invece di essere cancellata: i contatori la mostrano a
  zero e la storia resta.
- **Righe illeggibili: il caricamento si ferma**, come per i tornelli: stand vuoto, data o ora fuori formato, giorno
  fuori dall'edizione, righe doppie, stand o espositore sconosciuti nei contatti, e-mail vuota. Nessuna regola di M1 dice
  come trattarle e nei file del cliente non ce ne sono.

## 6. Le ore

Il piano dà 3 ore. Ore effettive di questa task: **1**, il 18/11. A questa si aggiunge il tempo del 16/11 sui contatti
e sulle correzioni (la forma dei contatti, i conteggi, la nota delle regole), che è già scritto nel lavoro svolto di
M2 - T15 (`docs/lavoro-svolto/M2/decisione-contatti-2025.md`).

## 7. Cosa resta aperto

1. **La spunta di M2 - T9** è di Firas: il caricamento commerciale è unito, la casella no.
2. **Il sì di Firas per `kpi.stand_senza_dati`** in V012 (le due tabelle dei contatti e il testo delle regole li ha già
   approvati il 16/11). Se Firas non la vuole, si toglie da V012 prima di unire.
3. **Il caricamento su Azure** si fa dopo l'unione, in quest'ordine: V012, commerciale (se non c'è già), visite,
   contatti; prima `--senza-salvare`, mai `--tutto`.
4. **`db/prove/vincoli.sql` non riesce dalla V010**: è un guasto di V010 (M2 - T10), non di questa task. La prova
   inserisce `Q-VIS-01`, che V010 scrive già, e si ferma con «duplicate key … pk_regola» anche su `main` senza V012.
   Da segnalare ad Alessio.
5. **`db/LEGGIMI.md` non elenca V010 e V011** nella tabella delle migrazioni: ho aggiunto solo V012.
6. **I testi da allineare**, già segnalati nella decisione del 16/11: il «Fatto quando» di questa task (1.666 / 41),
   M2 - T13 e M6 - T3 («non usare i contatti»), e il numero `V011` nella decisione, che è diventato `V012`.
7. **«Utilizzabile»** è una nostra definizione che il cliente deve ancora confermare.
8. **Le scansioni del 2026** (`pulito.visita`) e il confronto con i conteggi orari del 2025 non sono di questa task:
   servono una regola scritta (analisi §9.5).
