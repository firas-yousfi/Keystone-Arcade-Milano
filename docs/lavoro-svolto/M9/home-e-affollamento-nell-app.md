# M9 - T26 · Home e affollamento nell'app

Autore: Andrea Asselle (BAD) · lavoro dell'8/12/2026 · ramo `m9-t26-home-e-affollamento-nell-app` · issue #313

Stato: app **salvata e pubblicata due volte l'8/12/2026** (la seconda con la correzione dell'ora e la Planimetria 3D
nuova); Andrea Comin **avvisato l'8/12/2026**. Il confronto con la pagina pubblica si fa dopo M9 - T25.

## Cosa ho fatto

L'app online (ARCADE back-office) è già quella ridisegnata del 1/12: ogni schermata ha la sua barra laterale scura.
I sorgenti in `power-platform/ARCADE/CanvasApps-sorgenti/` sono più vecchi (per esempio non hanno `ApprovazioneScreen`):
ho lavorato sull'app online e l'esportazione in Git la fa Andrea Comin.

**Formule dell'app** (`App.Formulas`):

| Formula | A cosa serve |
|---|---|
| `HaRuolo` | vero per amministratore, commerciale e staff: chi lo ha vede la Home (prima la vedevano solo amministratore e commerciale, e lo staff leggeva «Questo utente non può usare il back-office») |
| `VedeAffollamento` | vero per amministratore e staff: sono i ruoli che possono chiamare `leggiPresenze` (con il commerciale l'API risponde `403`) |
| `SogliaAffollato = 0.7` | **il 70% sta qui e in nessun altro punto dell'app**, con il commento che rimanda a `docs/decisioni/2026-12-07-livelli-di-affollamento.md` |
| `IndirizzoApi` | indirizzo di base dell'API, per aprire Gestione e Cruscotto |
| `IndirizzoPowerBI` | indirizzo del report Power BI nel servizio (sta nello spazio personale di Albert: vedi «Cosa resta aperto») |

**`HomeScreen`**: la barra laterale non è cambiata. Nella fascia del titolo, a destra, ci sono le schede dei ruoli:

| Ruolo | Schede nella fascia del titolo | Resto della Home |
|---|---|---|
| amministratore | Affollamento, Gestione ↗, Cruscotto ↗, Power BI ↗ | barra e riepilogo stand come prima |
| commerciale | nessuna | barra e riepilogo stand come prima |
| staff | Affollamento | barra con solo «Home», nome in basso, riquadro «Benvenuto nel back-office» |

Gestione e Cruscotto si aprono con `Launch(IndirizzoApi & "/gestione.html")` e `Launch(IndirizzoApi & "/cruscotto.html")`: le
pagine web chiedono il loro accesso. Per rendere la Home visibile allo staff, titolo, sottotitolo, riquadro con il nome
in basso e blocco «non può usare» passano da `HaAccesso` a `HaRuolo` (18 proprietà); il sottotitolo dice «Staff» per
lo staff. Non ho toccato la galleria del riepilogo né le altre schermate.

**`AffollamentoScreen`** (schermata nuova): barra corta (Home, Affollamento, utente), selettore «Reali di oggi» /
«Simulatore 20/12/2025», riga «Letti alle HH:mm · si aggiorna ogni minuto» (con il simulatore davanti «Giornata simulata
del 20/12/2025 · »), banner ambra «Anteprima con
dati simulati, non è la situazione reale» quando la risposta ha `origine` uguale a `simulatore`, una scheda per
padiglione (nome, punto colorato, etichetta con testo e segno, riga che spiega il livello), legenda con il 70%, e un
riquadro con il messaggio quando non ci sono dati.

**La formula del livello** (nella colonna `livello`, calcolata una sola volta quando si leggono le presenze), nell'ordine
della decisione:

1. senza capienza (`capienza` mancante **o zero**) → «livello non disponibile»;
2. `soglia_superata` vero → `! soglia superata`;
3. `percentuale >= SogliaAffollato` → `▲ affollato`;
4. altrimenti `● regolare`.

La capienza zero è trattata come mancante perché lo fa anche `GET /api/affollamento` (M9 - T22): `GET /api/presenze`
non dà la percentuale a un padiglione con capienza zero. Il livello è sempre scritto a parole con il segno, mai solo
con il colore. Le schede non mostrano numeri di persone, come la pagina pubblica.

**Il Timer** (`tmrAffAggiorna`): `Duration` 60000 ms (un minuto, valore predefinito del controllo: Studio non lo riscrive
nel file), `Repeat` vero, `Start` legato a una variabile della schermata che vale vero da quando la schermata si apre
(`OnVisible`) a quando si chiude (`OnHidden`); inoltre il controllo si sospende da solo quando si esce dalla
schermata (`AutoPause`). Alla scadenza fa `Select` su un pulsante nascosto (`btnAffLeggi`) che contiene l'**unica**
chiamata a `leggiPresenze`: la usano anche l'apertura della schermata e il selettore Reali/Simulatore, così la
formula non è ripetuta tre volte. Il selettore, essendo un'azione dell'utente, legge subito.

**Cosa chiamo.** `leggiPresenze` con il giorno di oggi e `origine` `reale`, oppure con il giorno `2025-12-20` e
`origine` `simulatore`.

**L'ora che si vede non è l'ora dei dati (correzione dell'8/12, scelta A).** La prima versione scriveva «Dati delle»
con `picco.istante` di `leggiPresenze`, pensando che fosse lo stesso istante di `ora_dati` della pagina pubblica
(M9 - T22). **Non lo è**: `picco.istante` è il momento con più persone di tutta la giornata, mentre i livelli dei
padiglioni l'API li calcola all'**ultimo istante letto** (`daMostrare` in `ServizioPresenze.java`). Per un giorno
passato coincidono (per questo la prova sul 20/12/2025 reale tornava: 13:30), ma con il simulatore in corso e nel
giorno vero della fiera, dopo il picco, l'orario sarebbe rimasto fermo sul picco mentre i livelli sono di adesso.
`ora_dati` esiste solo nell'andamento e in `GET /api/affollamento`, e il connector ha solo `leggiPresenze`. Senza
cambiare il contratto, la riga dice quindi **«Letti alle HH:mm»** (l'ora della lettura, che è vera; per i dati reali
di oggi coincide, entro 5 minuti, con quella dei dati) e, per il simulatore, «Giornata simulata del 20/12/2025».
**La task chiede «l'ora dei dati», e il contratto attuale non la dà**: l'unica strada per mostrarla davvero è
aggiungere `ora_dati` a `leggiPresenze`, cioè cambiare il contratto dopo il congelamento. **Decide il team** (Firas).

**Power BI: `Launch()` e non il riquadro nella schermata.** Il riquadro dentro l'app chiede che il report sia in
un'area di lavoro raggiungibile e che chi usa l'app abbia la licenza Power BI. Con `Launch()` si apre il report nel
servizio, con l'accesso di chi lo apre. L'indirizzo (quello del report nel servizio, copiato dalla barra del browser)
me l'ha dato Albert l'8/12 e sta in `IndirizzoPowerBI`; se un giorno torna vuoto, la scheda avvisa e non apre nulla.
Non lo riporto in questo documento.

**Non toccati:** connector, specifica, API, le otto schermate esistenti (riconfrontate dopo ogni modifica con una copia
presa all'inizio: identiche), la demo.

## Come l'ho provato

Con la sessione di coauthoring di Studio e l'app in esecuzione con F5. Nessun dato personale: gli screenshot hanno solo
i nomi di prova.

| Prova | Esito |
|---|---|
| `compile_canvas` sull'intera cartella | passa; applicato due volte, poi riletta la sessione: l'ordine dei controlli coincide con quello scritto (alla prima applicazione l'ordine di alcuni controlli nuovi della Home era stato rimescolato, alla seconda è tornato a posto) |
| `get_appchecker_errors` | 6 avvisi `CollectingReadOnlyTable`, tutti in `App.OnStart` e in `RinnoviScreen`: nessuno nelle schermate nuove, nessun avviso di dipendenze fra schermate |
| `get_accessibility_errors` | solo la penna della firma (`penContrFirma`), già nota; controlli nuovi senza errori |
| Home con «Ruolo di prova» | amministratore: 4 schede e barra completa; commerciale: nessuna scheda; staff: solo Affollamento e riquadro di benvenuto |
| Affollamento, ruolo amministratore, «Simulatore 20/12/2025» | `404`: messaggio «Nessun dato per questo giorno», nessuno zero (il simulatore oggi non ha scritto letture) |
| Affollamento, ruoli amministratore e staff, «Reali di oggi» | `404` per tutti e due: stesso messaggio. Per lo staff il `404` e non un `403` indica che l'API lo ha riconosciuto |
| Affollamento con **prova temporanea** che legge il 20/12/2025 reale | alle 13:30: P1 `! soglia superata`, P2 `! soglia superata`, P3 `▲ affollato`; riga «Dati delle 13:30» (la riga, poi cambiata: vedi «Cosa ho fatto») |
| Confronto con il cruscotto dello staff, 20/12/2025, «Dati reali», 13:30 | P1 95,8% `! soglia superata`, P2 92,7% `! soglia superata`, P3 84,5% `▲ affollato`: **gli stessi tre livelli** |
| Timer, con la stessa prova temporanea | «letti alle» passato da 13:46 a 13:49 senza toccare niente |
| **Simulatore su Azure** (acceso da Vincenzo l'8/12 alle 18:2x, giornata del 20/12/2025 da 13:00) | prima delle 18:22 zero ingressi simulati su Azure; alle 18:25 143, alle 18:26 224 (fino alle 13:17). Controllo di sicurezza di `simulatore.md` (contratti 2026 che riceverebbero visite): zero |
| Affollamento «Simulatore 20/12/2025» (anteprima in Studio) alle 18:25 | «Giornata simulata del 20/12/2025 · Letti alle 18:25», banner ambra, P1, P2 e P3 `● regolare` con «Ingressi nella norma» |
| Livelli attesi dal database (stessa regola: capienza 14.000 / 4.200 / 2.300, soglia 90%, 70%), istante mostrato 13:20 | P1 160 presenti (1,1%), P2 45 (1,1%), P3 12 (0,5%): tutti `regolare`, **uguali all'app** |
| Cruscotto dello staff, `origine=simulatore`, 20/12/2025, «Dati delle 13:25», alle 18:27 | P1 181 (1,3%), P2 48 (1,1%), P3 15 (0,7%): tutti «regolare», **uguali all'app**. È lo stesso ordine di grandezza del database un istante prima |
| Prova temporanea tolta | riletta la sessione: la formula definitiva è tornata, la sessione è identica alla copia salvata prima della prova |
| Scheda Power BI in anteprima (F5), amministratore | si apre il report (con il link messo in `IndirizzoPowerBI`) |
| Salvataggio e riapertura di Studio | riletta la sessione dopo aver chiuso e riaperto Studio: la versione salvata è quella definitiva, le otto schermate vecchie sono identiche alla copia di partenza |
| **App pubblicata, su tablet** (app Power Apps, schermo 16:10, orizzontale), amministratore | la Home mostra le quattro schede senza sovrapposizioni, testi leggibili, numeri uguali al database (132 stand, 130 liberi, 2 venduti) |
| Pubblicata, scheda Affollamento, su tablet | messaggio «Nessun dato per questo giorno», nessuno zero |
| Pubblicata, scheda Power BI, su tablet | si apre il report: **il link è nella versione pubblicata** |
| Planimetria 3D, prima della seconda pubblicazione | nella sessione di Studio il controllo 3D (`cmpPlanV1`) compariva in alto a sinistra invece che dentro il riquadro della mappa, anche se le sue formule erano giuste (`X` e `Y` legate a `schPlanMappa`, che sta a 244 e 208). L'ho tolto e rimesso dal codice (due compilazioni, riletta la sessione: stesso componente `PlanimetriaV5`, stesse formule, in fondo alla schermata); poi in Studio il 3D è risultato a posto. **La causa non l'ho accertata** |
| Riletta la sessione dopo la seconda pubblicazione | `lblAffInfo` con «Letti alle», `IndirizzoPowerBI` con il link, `SogliaAffollato` solo in `App.Formulas`, `cmpPlanV1` con `PlanimetriaV5`: tutto come previsto |

La prova temporanea (un giorno fisso per «Reali di oggi») è servita solo per avere dati su cui provare formula e timer
e **non è nell'app**. La sessione è stata riletta dopo ogni modifica e dopo ogni salvataggio.

## Cosa ho deciso

- **Schede nella fascia del titolo della Home, barra laterale invariata** (opzione A di tre, scelta di Andrea il
  8/12). La barra della Home è piena e ogni schermata ne ha una copia: aggiungere voci avrebbe voluto dire toccare
  nove schermate già provate. Le altre schermate non hanno la voce Affollamento: ci si arriva dalla Home.
- Lo staff vede una Home ridotta, con un riquadro di benvenuto; il commerciale non vede l'affollamento.
- «Reali di oggi» non permette di scegliere un altro giorno: il giorno si sceglie solo nel cruscotto. Il simulatore è
  fisso sul 20/12/2025, come nella demo.
- Il timer non è fermato dal selettore: una scelta dell'utente legge subito, quindi in un minuto possono esserci due
  letture (una del timer e una del selettore). Il limite di «una al minuto» riguarda il timer.
- Un padiglione con capienza zero è «livello non disponibile», come la chiamata pubblica.
- **Le schede Gestione e Cruscotto aprono la pagina senza un giorno.** Il cruscotto parte allora dalla giornata di oggi
  con i dati reali (come dice la documentazione del cruscotto): oggi, senza letture, è vuoto. Non ho messo un giorno
  fisso nella scheda: il giorno dell'evento deve mostrare quello che succede davvero. Per la demo si usa l'indirizzo con
  il giorno (`?giorno=2025-12-20&origine=reale`), come nelle istruzioni della demo. Le due pagine chiedono il loro
  accesso: l'app non passa l'identità.

## Cosa resta aperto

- **Confronto con la pagina pubblica: non fatto.** `GET /api/affollamento` e la pagina pubblica nuova non sono ancora
  online (M9 - T25, mercoledì mattina). Fatti, con il **cruscotto dello staff** (che usa gli stessi dati di
  `GET /api/presenze`) e con il calcolo dal database: i dati **reali** del 20/12/2025 alle 13:30 (P1 e P2 `soglia
  superata`, P3 `affollato`) e il **simulatore** alle 13:20-13:25 (tutti `regolare`). Con il simulatore ho visto solo
  il livello `regolare`: era partito da 13:00 e a quell'ora i padiglioni sono all'1% della capienza; `affollato` e
  `soglia superata` sono confrontati solo sui dati reali. Da rifare con la pagina pubblica dopo M9 - T25, e con il
  simulatore lanciato dall'inizio della giornata se si vogliono vedere gli altri due livelli.
- **Il simulatore gira sul database di Azure** (le sue letture e le visite simulate): a prove finite lo azzera chi
  l'ha lanciato, con `--azzera --non-locale` (Vincenzo). «Reali di oggi» non ne è toccato.
- **Timer.** La prova mostra che aggiorna da solo (13:46 → 13:49), non che non vada più spesso di una volta al minuto:
  quel limite lo dà la durata di 60000 ms, che non ho cambiato. Il fatto che si fermi quando la schermata è chiusa è
  garantito da `OnHidden` e da `AutoPause`, ma non l'ho osservato dall'esterno.
- **Telefono: limite noto.** L'app non è progettata per il telefono: è disegnata per uno schermo largo, 1366 × 768
  (M4 - T1), e il dispositivo principale è il **tablet**, in orizzontale. Su un telefono si vedrebbe in orizzontale e
  rimpicciolita (non verificato). Renderla adattabile si potrebbe, ma cambierebbe il layout di tutte le schermate a
  pochi giorni dalla consegna: **rischioso, e la task lo vieta** («senza rifare l'app»). Scelta di Andrea Asselle l'8/12.
  Provata sul **tablet** (app Power Apps, versione pubblicata, 8/12): la Home, la scheda Affollamento (messaggio
  «Nessun dato per questo giorno») e la scheda Power BI si leggono bene. **Non aperta su un telefono.** Le schede dei
  padiglioni (con i dati) non sono ancora state viste sul tablet, perché oggi non ci sono letture.
- **Power BI: il report sta nello spazio personale di Albert**, e si apre solo con un account a cui lui l'ha condiviso
  (per Andrea Asselle funziona). La documentazione Microsoft dice che per condividere servono una licenza Pro o
  Premium per utente, e che chi riceve ne deve avere una analoga, salvo contenuto in una capacità Premium o Fabric. Albert ha usato una prova gratuita di
  60 giorni: la demo dell'11/12 è coperta, dopo il pulsante non aprirebbe più il report. **Da decidere al team** (uso di
  una licenza): chi altro ha l'accesso per la demo e cosa succede dopo i 60 giorni.
- **Percorso `403` non visto a schermo.** Il commerciale non arriva alla schermata (non ha la scheda), quindi il
  messaggio «Questo utente non può leggere le presenze» non è stato provato.
- **I sorgenti in Git sono indietro** rispetto all'app online (manca `ApprovazioneScreen`, e la Home è quella vecchia):
  l'esportazione di Andrea Comin li allinea.
- **Pubblicazione:** prima pubblicazione l'8/12/2026, dopo che chi controllava i flussi aveva finito, con il link di
  Power BI dentro. **Seconda pubblicazione, sempre l'8/12**: la correzione dell'ora (scelta A) e, insieme, la
  Planimetria 3D con il componente `PlanimetriaV5` (cambiato da me in un'altra sessione e già importato nella
  soluzione): la pubblicazione porta con sé tutta la sessione.
- **Avviso ad Andrea Comin: fatto l'8/12/2026** da Andrea Asselle, dopo la seconda pubblicazione: l'app è nella versione
  finale, l'esportazione in Git è sua e nessuno tocca l'app senza dirlo. **Da verificare dopo l'esportazione** (lo
  controlla lui): `git grep -n -i "AffollamentoScreen" -- power-platform/ARCADE` deve trovare la schermata nuova.
