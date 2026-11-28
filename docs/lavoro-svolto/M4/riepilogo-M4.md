# M4 · App di vendita: riepilogo

Autore: Firas Yousfi (team Keystone) · 28/11/2026 · task M4 - T8

M4 ha costruito l'app Power Apps «ARCADE Back-office», con cui l'ufficio vende gli stand. I capitoli seguenti hanno la data della loro task: dove dicono altro, vale questa pagina.

**Fatto.**

| Schermata | Cosa fa |
|---|---|
| Home, Listino, Planimetria | pulsanti per ruolo, prezzi, stato di ogni stand |
| Preventivo e Contratti | anteprima, salvataggio, richiesta di approvazione, firma |
| Pagamenti | scadenze, ritardi, registrazione di acconto e saldo |
| Rinnovi | prelazione 2027 e preventivo sullo stesso stand |
| Anomalie | le righe che i dati non puliscono, da correggere o escludere |

**Numeri.**

- Caso di controllo (stand P1-A07, sconto 10%): 34.116,00 € a listino, 30.704,40 € di imponibile; acconto 9.211,32 € e saldo 21.493,08 €.
- Il 24/11 la coda delle anomalie aveva 105 righe.
- 8 saldi di edizioni passate senza data risultano crediti aperti.

**Non fatta.** M4 - T7 (sconti per rinnovo e per più stand): proposta non approvata dal cliente.

**Decisioni** (in `docs/decisioni/`): `2026-11-04-nomi-della-specifica-in-m4-t1.md`, `2026-11-05-risposte-del-cliente-al-sal-1.md`, `2026-11-10-preventivo-rifiutato-si-annulla.md` e `2026-11-26-risposte-del-cliente-e-pagina-gestione.md` (IVA al 22% e prelazione al 31/3/2027 confermate).

**Limiti noti.**

- L'app non mostra ancora lo stato «disdetto» e l'IVA del singolo contratto.
- Il ruolo si sceglie con un selettore di prova: l'app non riconosce da sola chi la usa.
- Due persone possono preparare lo stesso stand; la seconda che salva riceve un errore, quindi non si vende due volte.
- La firma disegnata non viene salvata. «Corretta», nelle anomalie, non cambia i dati puliti.
- Non provata su un tablet vero, né in tutti i ruoli ed errori; un lettore di schermo non la rende usabile.

**Cosa resta.**

- La prova «prima» con più persone, entro il 2/12, con le ultime correzioni dell'app.
- Portare nel repository e nel pacchetto di consegna l'ultima versione dell'app.
- Rifare le connessioni nell'ambiente di consegna: quello di sviluppo è sospeso dal 15/12.
