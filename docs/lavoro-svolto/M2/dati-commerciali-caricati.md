# M2 - T9 · Dati commerciali caricati nel database (completamento)

Autore: Alessio Bonina (BID). Data: 18/11/2026.

Questo documento completa M2 - T9. Andrea Comin aveva preparato i file puliti (`caricamento/commerciale/output/`) ma i dati non erano nel database (vedi `docs/lavoro-svolto/M2/aggancio-contratti-2024.md` e lo script `trasforma-commerciale.mjs`). Qui c'è il caricamento, che serve a M2 - T11 (viste KPI). **La casella di M2 - T9 in `docs/task/README-STATO.md` non è spuntata da questa modifica**: decide Firas.

## Cosa è stato fatto

1. `caricamento/commerciale/xlsx.mjs`: lettura dell'xlsx senza librerie. Le funzioni di lettura dello zip e dell'XML sono quelle di `trasforma-commerciale.mjs`; in più ogni riga porta il suo numero nel foglio.
2. `caricamento/commerciale/carica.mjs`: scrive, in una sola transazione, il grezzo (i cinque fogli, copia fedele), il pulito (`commerciale.*` dai file di `output/`), la quarantena e i contatori. Si può rilanciare: i dati si riscrivono senza duplicati.
3. `npm run commerciale` (cartella `caricamento`): lancia in fila l'aggancio, la trasformazione e il caricamento.
4. `db/prova/controlli-commerciale.sql`: dieci controlli di sola lettura.

Il caricamento **si ferma e annulla tutto** se i numeri non sono quelli attesi (135 espositori, 130 stand, 20 voci di listino, 198 contratti di cui 88 del 2024, 950 righe, 88 agganci tutti con espositore, 10 pagamenti in quarantena, nessun aggancio in quarantena).

## Cosa contiene il database dopo il caricamento

| Tabella | Righe |
|---|---|
| `commerciale.espositore` | 135 |
| `commerciale.stand` | 130 |
| `commerciale.voce_listino` | 20 (listino 2026) |
| `commerciale.contratto` | 198 (88 del 2024, 110 del 2025, tutti firmati) |
| `commerciale.riga_contratto` | 950 |
| `commerciale.pagamento` | 386 (188 acconti, 198 saldi) |
| `commerciale.aggancio_contratto_2024` | 88 |

Imponibile: 706.310,35 € nel 2024 e 821.730,60 € nel 2025. Per ogni contratto l'imponibile di listino è uguale alla somma delle sue righe (controllo 4).

Scritto anche, perché le tabelle ne hanno bisogno:

- **`pulito.edizione` 2026**: 18–20 dicembre 2026, date confermate, `data_limite_vendite` 3/12/2026 (risposte del cliente del 5/11). Si scrive solo se manca.
- **`pulito.padiglione.capienza`**: P1 14.000, P2 4.200, P3 2.300. Sono i valori **provvisori nostri** del mockup (M2 - T5), non del cliente; si scrivono solo dove la capienza è vuota.

## Quarantena commerciale (10 righe, tutte `da_gestire`)

| Regola | Parte | Righe | Cosa è |
|---|---|---|---|
| `Q-COM-10` | acconto | 8 | Acconto senza data di pagamento mentre il saldo risulta pagato |
| `Q-COM-12` | acconto | 2 | Acconto pagato dopo il saldo |

L'aggancio dei contratti 2024 è **88 su 88**, nessuno in quarantena: i tre contratti confermati dal cliente (`C2024-0028`, `-0037`, `-0056`) sono collegati con il metodo `conferma_cliente`, che V008 ha già aggiunto al vincolo `ck_aggancio_metodo`. I 10 acconti in quarantena non sono in `commerciale.pagamento`: restano solo in quarantena, con il saldo regolarmente scritto. `riga_grezza` è il `numero_riga` del foglio `Contratti` (1 = prima riga di dati). Contatori in `qualita.conteggio_regola` per `Q-COM-04`, `-05`, `-06`, `-10`, `-12`; le altre regole `Q-COM` non hanno ancora un controllo.

## Come l'ho provato

Su un database PostgreSQL 16 con lo schema V001–V010 e le tabelle di biglietteria e tornelli già caricate, con il file originale `ARCADE_Commerciale.xlsx` del repository:

- Il caricamento chiude con «Tutto torna» e i numeri della tabella sopra.
- Rilanciato una seconda volta: stessi numeri, 10 righe di quarantena, nessun doppione.
- I dieci controlli di `controlli-commerciale.sql` danno i valori scritti sopra a ogni controllo (stand usati due volte: 0; imponibili diversi dalle righe: 0; contratti senza espositore: 0; motivi vuoti: 0).

**Non provato**: il caricamento sul database di sviluppo di Firas e di Andrea (non condiviso); i numeri vanno confermati lì con `npm run commerciale` e `controlli-commerciale.sql`.

## Cosa resta aperto (decide Firas)

1. **`Q-COM-06` come codice dell'aggancio** dei nove contratti senza regola nel file di Andrea (sei collegati per lo stesso stand del 2025, tre confermati dal cliente): la colonna `codice_regola` è obbligatoria. È la proposta già scritta in `aggancio-contratti-2024.md`; da confermare.
2. **Capienze provvisorie**: 14.000 / 4.200 / 2.300 (M2 - T5). La decisione del 5/11 cita 15.000 per P1 come capienza provvisoria del calcolo: i due valori non coincidono, da allineare.
3. **Casella e proprietà di M2 - T9** in `docs/task/README-STATO.md`.
4. **Cartella `output/`**: non è nel repository, si rigenera con `npm run commerciale`.

## Correzione del 18/11/2026

La prima versione di questo documento e del caricatore diceva che lo schema accettava solo quattro metodi di aggancio e lasciava i tre contratti confermati dal cliente senza espositore, in quarantena con `Q-COM-06` (13 righe di quarantena in tutto). Era sbagliato: `V008__correzioni_v1.sql` aveva già aggiunto `conferma_cliente`, come dicono la task e la decisione del 5/11 («aggancio 88 su 88, nessuna quarantena del collegamento»). Non avevo letto V008 e avevo preso il vincolo da V005. Corretti il caricatore, `ATTESI` e questo documento; tolto il punto aperto sulla migrazione.

## Aggiornamento del 21/11/2026

- **Ricontrollo.** Su un database nuovo (V001–V017), dopo biglietteria e tornelli, il caricamento dà gli stessi numeri della tabella sopra (135 espositori, 130 stand di cui 115 attivi dal 2024 e 15 dal 2025, 20 voci di listino, 198 contratti, 950 righe, 386 pagamenti, imponibili 706.310,35 € e 821.730,60 €, 10 righe in quarantena: 8 `Q-COM-10` e 2 `Q-COM-12`), rilanciato di nuovo dà gli stessi numeri e i dieci controlli di `controlli-commerciale.sql` danno i valori scritti. Gli 8 saldi senza data sono nel pulito e l'API li mostra tutti `in_ritardo`.
- **La casella** di M2 - T9 in `docs/task/README-STATO.md` è spuntata, «fatto il 18/11» (quando sono state unite le pull request #168 e #170).
- **Punti aperti, chiusi.** (1) `Q-COM-06` come codice dell'aggancio dei nove contratti senza regola: confermato da Firas. (2) Le capienze provvisorie sono P1 14.000, P2 4.200 e P3 2.300, come decise il 6/11 (`docs/decisioni/2026-11-06-contatti-2025-e-capienze-provvisorie.md`): il «15.000» di P1 della decisione del 5/11 è superato.
- **L'ordine dei caricamenti.** Questo adattatore non scrive i padiglioni: li scrive quello dei tornelli, quindi l'ordine è biglietteria, tornelli, commerciale. Su un database con le sole migrazioni ora si ferma subito con il rimedio scritto («Mancano i padiglioni P1, P2, P3…») invece di fermarsi sul vincolo `fk_stand_padiglione`. Il `LEGGIMI.md` che la task chiedeva è in `caricamento/commerciale/`.
