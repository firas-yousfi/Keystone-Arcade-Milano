# M0 - T1 · Repository, README e README-STATO

Autore: Firas Yousfi (BID) · fatto il 30/10/2026 · ramo `m0-t1-repository-readme-e-stato`

## Cosa ho fatto

- Il repository privato `Keystone-Arcade-Milano` è su GitHub, sull'account di Firas, con `main` e il primo
  commit («Il progetto parte con struttura, regole di lavoro e stato delle task»), autore Firas Yousfi.
- I sei colleghi sono stati invitati come collaboratori.
- Il project «Keystone-Arcade-Milano · Task» ha 92 task, una per riga di `docs/task/README-STATO.md`. Ogni task
  ha il titolo (`M1 - T2 · Schede dei sei KPI`), il link al suo file in `docs/task/Mn/`, le etichette di squadra
  e di macrotask (le decisioni e le proposte ne hanno una in più), la milestone, la colonna «Scadenza» e, dove
  l'invito è stato accettato, l'assegnatario. Le altre si assegnano con lo script che sta fuori da Git
  (`_fuori-repository/`) quando i colleghi accettano.
- Questa task è chiusa con ramo e pull request, non con il secondo commit su `main` scritto nella task: lo ha
  chiesto Firas il 30/10, come per tutte le altre task.
- Ho deciso come proteggere `main` (vedi sotto) e l'ho scritto in `docs/decisioni/`.

## Come l'ho provato

Dal repository locale, con il comando di prova della task, e poi su GitHub.

| Controllo | Esito |
|---|---|
| `git log --oneline` | un solo commit |
| `git log -1 --format='%an'` | `Firas Yousfi` |
| `git check-attr text dati/originali/tornelli_2024.csv` | `text: unset`: Git non cambia i fine riga dei file del cliente |
| File `~$…`, `.DS_Store`, `_fuori-repository` tra i file tracciati | nessuno |
| File tracciati in locale e su `origin/main` | 122 e 122, stesso commit |
| `mockup/` su `origin/main` | solo `keystone-arcade-milano.html` e `keystone-arcade-milano.pptx`; niente `TEAM/`, `LOGO/` |
| Visibilità su GitHub | «Private» |
| Collaboratori | 4 hanno accettato (Vincenzo, Alessio, Albert, Andrea Comin); 2 inviti in attesa (Andrea Asselle, Babacar), al momento del controllo |
| Project: righe | 92, dal 1 al 92 senza buchi |
| Project: codici, assegnatari e scadenze contro la lista | confronto riga per riga con `README-STATO.md`: 92 righe, 0 differenze |
| Il confronto si accorge di un errore? | sì: cambiando a mano una scadenza e un assegnatario ne segnala due |
| Task senza assegnatario | 21 = 14 di Andrea Asselle + 7 di Babacar, che non hanno ancora accettato |
| Protezione di `main` su GitHub | non applicabile: l'account è su GitHub Free e la pagina dei ruleset avvisa che su un repository privato non sono applicati |

## Cosa ho deciso

**`main` si protegge con un ruleset di GitHub, impostato da Firas nelle impostazioni** (30/10, scelta di Firas):
pull request obbligatoria (niente push diretti), 0 approvazioni richieste per ora (anche l'autore può confermare;
sarà Firas ad aumentare il numero), `main` non si elimina. Le regole di `AGENTS.md` restano com'erano. Il
perché, il limite e le alternative sono in `docs/decisioni/2026-10-30-protezione-del-main.md`. **Oggi il
ruleset non viene applicato** (piano Free, repository privato): si imposta ora perché valga da solo quando il
piano cambia.

## Cosa resta aperto

1. **Il ruleset «Protezione di main» è impostato** (30/10, da Firas): attivo, sul ramo predefinito, con 3 regole.
   Se il piano cambia, resta da controllare che GitHub lo applichi.
2. **Assegnare le task di Babacar** (7) quando accetta l'invito: si rilancia lo script, le task già assegnate non
   cambiano. Andrea Asselle ha accettato dopo il controllo e le sue 14 task sono già assegnate.
3. **Eliminare lo script, il suo `LEGGIMI` e il token** usato per le assegnazioni, quando tutti hanno accettato.
4. **Un project doppio.** Sull'account c'è anche «ARCADE Milano · Task» con le stesse 92 task ma senza
   «Scadenza», etichette e milestone nella vista. Quello giusto è «Keystone-Arcade-Milano · Task»; l'altro lo
   cancella Firas, a mano, se non serve.
5. **Il testo delle task su GitHub non riporta la descrizione «Cosa fare»**: ha squadra, ore, scadenza e il link
   al file della task, dove la descrizione completa c'è. Se serve anche lì, si aggiunge.
