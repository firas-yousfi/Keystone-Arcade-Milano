# Schermate dell'app «ARCADE Back-office» prima della sospensione di `ARCADE-dev` (14/12/2026)

**Chi:** Andrea Asselle (BAD), con l'assistente AI.
**Perché:** il 15/12 l'ambiente Developer `ARCADE-dev` viene sospeso (`docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md`). L'esportazione della soluzione è nel repository (`docs/lavoro-svolto/M9/trasloco.md`, sezione 8). Queste immagini dicono com'era l'app il giorno prima, schermata per schermata, nel caso la soluzione non si importi o non si apra più.
**Pubblicazione nel repository:** con il via libera di Firas, riferito da Andrea Asselle il 14/12.

## Come sono state fatte

- App originale (`key_arcadebackoffice_310e8`, nell'ambiente `ARCADE-dev`) aperta **in sola esecuzione** dal browser, senza Studio. Dati letti dal database Azure in quel momento.
- Si è usato solo il menu e il «Ruolo di prova» in alto a destra (`commerciale`, `amministratore`, `staff`). **Nessun salvataggio, nessuna firma, nessun pagamento, nessuna approvazione.**
- La finestra di firma è stata aperta con «Firma» e chiusa con «Annulla»: «Conferma firma» era disattivata e non è stata toccata. Dopo, il contratto `C2027-0002` risultava ancora «da firmare» e «Non firmato».
- Nel modulo del preventivo (immagine 19) sono stati scelti uno stand, un espositore e lo sconto 15%; **«Salva» non è stato premuto.**
- Le schermate sono quelle del sorgente: `HomeScreen`, `ListinoScreen`, `PlanimetriaScreen`, `PreventiviScreen`, `ContrattiScreen`, `PagamentiScreen`, `RinnoviScreen`, `AnomalieScreen`, `ApprovazioneScreen`, `AffollamentoScreen` (`power-platform/ARCADE/CanvasApps-sorgenti/Src/`).

## Dati nascosti

I dati dell'app (espositori, contratti, utenti di prova) sono inventati ma, per AGENTS.md, si trattano come dati personali: per questo le immagini non vanno nei documenti per il cliente. In più, in sei immagini compaiono dati **veri** e sono coperti da una banda nera:

- l'email di chi ha approvato gli sconti di prova, nel dettaglio dei contratti (20, 21, 22) e in «Deciso da» (30, 31);
- i nomi dei proprietari dei flussi e dell'app, nella colonna «Proprietario» dell'elenco della soluzione (ambiente 02).

Le immagini senza banda non hanno nomi né email veri. In alto a destra resta l'avatar con le iniziali dell'account che ha aperto l'app.

## Elenco delle immagini

Cartella: `docs/lavoro-svolto/M9/immagini/`. Il nome comincia con `app-backoffice-14-12-` (qui sotto il resto del nome).

| N. | Schermata e stato | Ruolo | File |
|---|---|---|---|
| 01 | Home | commerciale | [01-home-ruolo-commerciale](immagini/app-backoffice-14-12-01-home-ruolo-commerciale.jpg) |
| 02 | Home, con i pulsanti Affollamento, Gestione, Cruscotto, Power BI | amministratore | [02-home-ruolo-amministratore](immagini/app-backoffice-14-12-02-home-ruolo-amministratore.jpg) |
| 03 | Home, solo Affollamento | staff | [03-home-ruolo-staff](immagini/app-backoffice-14-12-03-home-ruolo-staff.jpg) |
| 04 | Listino, scheda «Tutte» (prime righe) | commerciale | [04-listino-tutte](immagini/app-backoffice-14-12-04-listino-tutte.jpg) |
| 05 | Listino, «Aree» | amministratore | [05-listino-aree](immagini/app-backoffice-14-12-05-listino-aree.jpg) |
| 06 | Listino, «Maggiorazioni» | amministratore | [06-listino-maggiorazioni](immagini/app-backoffice-14-12-06-listino-maggiorazioni.jpg) |
| 07 | Listino, «Sponsorizzazioni» | amministratore | [07-listino-sponsorizzazioni](immagini/app-backoffice-14-12-07-listino-sponsorizzazioni.jpg) |
| 08 | Listino, «Extra» | amministratore | [08-listino-extra](immagini/app-backoffice-14-12-08-listino-extra.jpg) |
| 09 | Planimetria 2D | commerciale | [09-planimetria-2d](immagini/app-backoffice-14-12-09-planimetria-2d.jpg) |
| 10 | Planimetria 2D, stand libero scelto (P1-A01) | commerciale | [10-planimetria-2d-stand-libero-scelto](immagini/app-backoffice-14-12-10-planimetria-2d-stand-libero-scelto.jpg) |
| 11 | Planimetria 2D, stand venduto scelto (P1-Z91) | amministratore | [11-planimetria-2d-stand-venduto-scelto](immagini/app-backoffice-14-12-11-planimetria-2d-stand-venduto-scelto.jpg) |
| 12 | Planimetria 2D, filtro P1 | amministratore | [12-planimetria-2d-filtro-p1](immagini/app-backoffice-14-12-12-planimetria-2d-filtro-p1.jpg) |
| 13 | Planimetria 3D, tutti i padiglioni | commerciale | [13-planimetria-3d-tutti-i-padiglioni](immagini/app-backoffice-14-12-13-planimetria-3d-tutti-i-padiglioni.jpg) |
| 14 | Planimetria 3D, zoom su P1 | amministratore | [14-planimetria-3d-zoom-p1](immagini/app-backoffice-14-12-14-planimetria-3d-zoom-p1.jpg) |
| 15 | Planimetria 3D, zoom su P2 | amministratore | [15-planimetria-3d-zoom-p2](immagini/app-backoffice-14-12-15-planimetria-3d-zoom-p2.jpg) |
| 16 | Planimetria 3D, zoom su P3 | amministratore | [16-planimetria-3d-zoom-p3](immagini/app-backoffice-14-12-16-planimetria-3d-zoom-p3.jpg) |
| 17 | Preventivi, nessuno stand scelto | commerciale | [17-preventivi-nessuno-stand](immagini/app-backoffice-14-12-17-preventivi-nessuno-stand.jpg) |
| 18 | Nuovo preventivo con stand, senza espositore | commerciale | [18-preventivi-nuovo-preventivo-vuoto](immagini/app-backoffice-14-12-18-preventivi-nuovo-preventivo-vuoto.jpg) |
| 19 | Nuovo preventivo con espositore e sconto 15% («In approvazione», non salvato) | amministratore | [19-preventivi-nuovo-preventivo-sconto-15](immagini/app-backoffice-14-12-19-preventivi-nuovo-preventivo-sconto-15.jpg) |
| 20 | Contratti, elenco e dettaglio di `C2027-0003` (banda nera) | commerciale | [20-contratti-elenco-e-dettaglio](immagini/app-backoffice-14-12-20-contratti-elenco-e-dettaglio.jpg) |
| 21 | Contratti, `C2027-0002` «da firmare» con il pulsante «Firma» (banda nera) | commerciale | [21-contratti-da-firmare](immagini/app-backoffice-14-12-21-contratti-da-firmare.jpg) |
| 22 | Contratti, finestra «Firma di C2027-0002», aperta e non confermata (banda nera) | amministratore | [22-contratti-finestra-di-firma](immagini/app-backoffice-14-12-22-contratti-finestra-di-firma.jpg) |
| 23 | Pagamenti, edizione 2026 (righe «Non presente: riga in quarantena») | commerciale | [23-pagamenti-edizione-2026](immagini/app-backoffice-14-12-23-pagamenti-edizione-2026.jpg) |
| 24 | Pagamenti, edizione 2027 (acconto pagato, saldo da pagare, «Registra pagamento») | commerciale | [24-pagamenti-edizione-2027](immagini/app-backoffice-14-12-24-pagamenti-edizione-2027.jpg) |
| 25 | Rinnovi | commerciale | [25-rinnovi](immagini/app-backoffice-14-12-25-rinnovi.jpg) |
| 26 | Rinnovi, dopo un clic sulla prima riga (il pannello a destra non cambia) | amministratore | [26-rinnovi-riga-selezionata](immagini/app-backoffice-14-12-26-rinnovi-riga-selezionata.jpg) |
| 27 | Anomalie, elenco (117 da gestire) | commerciale | [27-anomalie-elenco](immagini/app-backoffice-14-12-27-anomalie-elenco.jpg) |
| 28 | Anomalie, dettaglio della prima riga, con «Correggi» ed «Escludi» | commerciale | [28-anomalie-dettaglio](immagini/app-backoffice-14-12-28-anomalie-dettaglio.jpg) |
| 29 | Approvazione sconti, «In attesa (0)» | amministratore | [29-approvazione-sconti-in-attesa](immagini/app-backoffice-14-12-29-approvazione-sconti-in-attesa.jpg) |
| 30 | Approvazione sconti, «Decise», `C2027-0003` (banda nera) | amministratore | [30-approvazione-sconti-decise-c2027-0003](immagini/app-backoffice-14-12-30-approvazione-sconti-decise-c2027-0003.jpg) |
| 31 | Approvazione sconti, «Decise», `C2027-0002` (banda nera) | amministratore | [31-approvazione-sconti-decise-c2027-0002](immagini/app-backoffice-14-12-31-approvazione-sconti-decise-c2027-0002.jpg) |
| 32 | Affollamento, «Reali di oggi» (nessun dato per il 14/12) | staff | [32-affollamento-dati-reali](immagini/app-backoffice-14-12-32-affollamento-dati-reali.jpg) |
| 33 | Affollamento, simulatore del 20/12/2025 | staff | [33-affollamento-simulatore](immagini/app-backoffice-14-12-33-affollamento-simulatore.jpg) |

Due immagini dell'ambiente (portale Power Apps):

| Cosa | File |
|---|---|
| Elenco delle soluzioni di `ARCADE-dev` | [ambiente-arcade-dev-14-12-01-elenco-soluzioni](immagini/ambiente-arcade-dev-14-12-01-elenco-soluzioni.jpg) |
| Oggetti della soluzione `ARCADE`: 15 componenti, i quattro flussi acceso/spento («Approvazione sconti» e «Campagna di rinnovo» attivati; «Allerta soglia padiglione» e «Scadenze e solleciti» disattivati), colonna «Proprietario» coperta (banda nera) | [ambiente-arcade-dev-14-12-02-soluzione-arcade-oggetti](immagini/ambiente-arcade-dev-14-12-02-soluzione-arcade-oggetti.jpg) |

## Cosa non c'è

- **Il riquadro verde dopo il salvataggio di un preventivo** (`ID creato · stato`): per averlo bisogna salvare, e salvare scrive sul database.
- **Una firma confermata**: confermare scrive sul database e non si annulla.
- **Anomalie «Corrette» ed «Escluse»**: sono a 0, quindi vuote. **Approvazione sconti, «In attesa»**: a 0, nessuna richiesta aperta.
- **Rinnovi con «Rinnova»**: il pulsante c'è solo con la prelazione valida e non ce ne sono (0 valide, 2 esercitate).
- **Listino «Tutte», righe sotto le prime 11**: si vedono per intero nelle schede 05–08 (le 18 voci sono 3 aree, 3 maggiorazioni, 6 sponsorizzazioni, 6 extra).
- **Gestione, Cruscotto e Power BI** (pulsanti della Home): non sono nell'app, si aprono su Azure.
- **Altre dimensioni dello schermo**: tutte le immagini sono in una sola finestra, con l'app scalata (vista da computer).

## Resta aperto

- Le immagini non provano che la soluzione si importi: l'importazione in un ambiente pulito non è mai stata provata (scelta del 2/12).
- Nelle immagini 20, 21 e 22 la banda nera copre tutta la riga «Approvato da …», quindi anche il commento scritto dopo l'email. Nelle immagini 30 e 31 copre solo l'email e il commento resta visibile.
- Le immagini senza banda sono state guardate una per una al momento dello scatto. Se in una si trova un dato vero non coperto, va coperto subito e il file va sostituito.
- Le immagini originali, senza bande, restano solo sul PC di Andrea Asselle, insieme allo ZIP della soluzione.
