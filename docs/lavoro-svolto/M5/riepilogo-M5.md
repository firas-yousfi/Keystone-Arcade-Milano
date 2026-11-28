# M5 · Flussi Power Automate: riepilogo

Autore: Firas Yousfi (team Keystone) · 28/11/2026 · task M5 - T5

M5 ha costruito e provato quattro flussi automatici nell'ambiente di sviluppo. **Non sono ancora in servizio.** I capitoli seguenti dicono cosa è stato provato.

**Fatto.**

| Flusso | Quando parte | Cosa fa |
|---|---|---|
| Approvazione sconti | dall'app | oltre il 10% e fino al 20% chiede l'approvazione |
| Scadenze e solleciti | ogni mattina, se acceso | promemoria, sollecito, passaggio all'amministrazione |
| Campagna di rinnovo | a mano, con conferma | invita al 2027 chi non ha già rinnovato |
| Allerta padiglione | ogni 5 minuti, in fiera | email sopra il 90% della capienza |

**Numeri.**

- Circa 12 preventivi all'anno chiedono l'approvazione.
- Solleciti: 7 giorni prima della scadenza, il giorno dopo e, dopo altri 15 giorni, l'amministrazione. Prelazione 2027 fino al 31/03/2027.
- Esecuzioni stimate: circa 395 nel mese della fiera e sotto 40 negli altri, con un limite di 750 al mese.
- Il 20/12/2025 le presenze **stimate** nei tre padiglioni arrivano al 95,8%, 92,7% e 84,5%.

**Decisioni** (in `docs/decisioni/`): `2026-11-01-correzione-data-limite-saldi-e-approvazione.md`, `2026-11-05-risposte-del-cliente-al-sal-1.md`, `2026-11-10-preventivo-rifiutato-si-annulla.md` e `2026-11-26-risposte-del-cliente-e-pagina-gestione.md`.

**Limiti noti.**

- Non provati: gli sconti fino al 10% e oltre il 20% sul flusso, il secondo invito di rinnovo, l'allerta in tempo reale e l'invio ai referenti veri.
- Le email partono da caselle personali e le chiamate usano utenti di prova: manca un account di servizio.
- La soglia del 90% sta in due posti, schermo dello staff ed email: vanno cambiati insieme.
- Serve una licenza premium o di prova. Le presenze sono una stima (permanenza di 4 ore).

**Cosa resta.**

- Le prove «prima» e «durante», entro il 2/12.
- Leggere l'approvatore dalla pagina Gestione.
- Decidere l'account di servizio e chi accende e spegne i flussi.
- Portare i flussi nel pacchetto di consegna e rifare le connessioni: l'ambiente di sviluppo è sospeso dal 15/12.
