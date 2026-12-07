# L'ordine delle task di M9 dall'8 al 10/12 e cosa è stato corretto

Preparata da Firas Yousfi con l'assistente AI il 7/12/2026 (sera), dopo `git fetch origin --prune` (`origin/main` = `dc7d794`). Stato: proposta dell'assistente AI, accettata da Firas con «correggiamo gli errori»; la data di M9 - T2 (mercoledì sera) e il passaggio di M9 - T27 a Vincenzo li conferma Firas rileggendo la pull request. Aggiorna l'ordine della sezione 3 di `2026-12-03-presentazione-finale-e-ordine-di-m9.md`, che resta com'è.

## 1. Cosa non tornava

| # | Errore | Dove |
|---|---|---|
| 1 | M9 - T29 chiudeva mercoledì alle 12:00, ma M9 - T25 dipende da lei e deve essere online entro le 11:00 | M9 - T25, M9 - T29 |
| 2 | M9 - T24 è stata fatta il 7/12 senza M9 - T27: la rifinitura del mockup non arriverebbe nella pagina che si pubblica, e M9 - T27 diceva «non toccare la pagina vera» e «sblocca T24» | M9 - T24, M9 - T27 |
| 3 | La scaletta di M9 - T16 è sul ramo di Alessio dal 5/12, senza pull request, e non sa delle decisioni del 7/12 (pagina pubblica, Home dell'app, uscite, tema F, durata da confermare): M9 - T17 e M9 - T18 partono da lì | M9 - T16 |
| 4 | La riga di M9 - T29 in `README-STATO.md` («entro 9/12 ore 12») non è letta da `aggiorna-su-github.mjs`, che salta la task in silenzio | `README-STATO.md` |
| 5 | M9 - T2 era al 6/12 ma restano la rotazione, l'ultima esportazione dopo M9 - T26 e il jar nuovo di M9 - T25; M9 - T13 dipendeva da M9 - T2 per cose già fatte | M9 - T2, M9 - T13 |
| 6 | M9 - T13 chiedeva di togliere la sandbox ITS e di mettere il rimando a `trasloco.md`: nel README sono già fatti | M9 - T13 |
| 7 | M9 - T26 era a mercoledì, ma mercoledì mattina Andrea Asselle pubblica (M9 - T25) e Andrea Comin esporta (M9 - T2) | M9 - T26 |
| 8 | M9 - T4 non aveva T28 e T29 fra le dipendenze, non nominava i file nuovi di M9 e il suo controllo sulle email avrebbe trovato due indirizzi finti (`pagina-pubblica.md`, `tema-f-pagine-interne.md`) | M9 - T4 |
| 9 | M9 - T16, T17 e T18 si scrivono martedì ma non sanno se M9 - T25 sarà online il 9/12 | M9 - T16, T17, T18 |

## 2. Cosa cambia

| Task | Prima | Dopo |
|---|---|---|
| M9 - T16 (Alessio) | entro 7/12 | entro martedì 8/12 ore 10:00, con la scaletta aggiornata (nota nella task) |
| M9 - T27 | Alessio, sul mockup `mockup/sito/`, sblocca T24 | **Vincenzo**, sulla home vera (`css/affollamento.css`), sblocca T25; entro martedì 8/12 sera |
| M9 - T29 (Alessio) | entro mercoledì 9/12 ore 12 | entro martedì 8/12 ore 20:00, margine fino a mercoledì ore 9:00 |
| M9 - T26 (Andrea Asselle) | entro mercoledì 9/12 | entro martedì 8/12 ore 20:00 |
| M9 - T25 (Vincenzo) | dipende da T22, T24, T28, T29 | dipende anche da T27; online mercoledì entro le 11:00 |
| M9 - T2 (Andrea Comin) | entro 6/12 | rotazione (passo 5) entro martedì 8/12 ore 12:00; il resto mercoledì 9/12 sera, dopo M9 - T25 e M9 - T26 |
| M9 - T13 (Andrea Comin) | dipende da T2 e T10 | resta martedì 8/12; dipende solo da `trasloco.md` (già unito); restano date 2027 provvisorie, uscite e lettura esterna |
| M9 - T20 (Firas) | entro mercoledì 9/12 | invariata; la catena T25 → T19 → T20 e il ripiego a giovedì mattina sono scritti |
| M9 - T4 (Firas) | giovedì 10/12 | invariata; dipende anche da T28 e T29, elenca i file nuovi, controlla le email con un'espressione e non con `@` |

Persone e ore non cambiano, tranne M9 - T27 (da Alessio a Vincenzo, 3 ore): Vincenzo ha la home e ha spazio martedì (M9 - T18, 3 ore, e M9 - T27, 3 ore), e Alessio recupera lo spazio per M9 - T29.

## 3. L'ordine

**Lunedì 7/12, stasera**
- Firas: unisce questa pull request; conferma durata e relatori (sbloccano M9 - T16 e M9 - T18); dà o no il sì alla pulizia dei contratti di prova su Azure; comincia M9 - T17 dalla grafica.
- Andrea Asselle: comincia M9 - T26. Alessio: comincia a aggiornare M9 - T16. Vincenzo: comincia M9 - T27.

**Martedì 8/12**
1. Entro le 10:00: M9 - T16 (Alessio) in pull request e unita.
2. Entro le 12:00: M9 - T2, passo 5, la rotazione di password e chiavi (Andrea Comin, col sì di Firas per Azure), con gli avvisi.
3. Durante la giornata: M9 - T17 (Firas), M9 - T13 (Andrea Comin), M9 - T27 e poi M9 - T18 (Vincenzo), M9 - T6 e M9 - T29 (Alessio; M9 - T6 solo dopo la rotazione, altrimenti giovedì mattina).
4. Entro le 20:00: M9 - T26, M9 - T27 e M9 - T29 pronte e unite una alla volta.

**Mercoledì 9/12**
1. Ore 9:00: M9 - T27 e M9 - T29 unite; altrimenti Firas decide cosa tenere.
2. Entro le 11:00: M9 - T25 (Vincenzo costruisce il pacchetto da `main`, Andrea Asselle lo pubblica col sì di Firas). Dopo le 12:00 Azure non si cambia più fino all'11/12.
3. Dalle 11:00 alle 14:00 circa: M9 - T19 (Alessio, con una persona che segue le istruzioni).
4. Dalle 15:00: M9 - T20 (Firas, con i relatori).
5. Sera: M9 - T2, il resto (Andrea Comin): ultima esportazione, jar nuovo, valori di controllo, e il preventivo di controllo di `P1-A07` dopo la pulizia dei contratti di prova.

**Giovedì 10/12**
- Mattina: correzioni dopo la prova generale; M9 - T6 se la rotazione non era fatta entro martedì ore 12; M9 - T20 se mercoledì uno dei passi è slittato.
- Pomeriggio: M9 - T4 (Firas).

**Venerdì 11/12:** consegna e presentazione finale.

Le pull request si uniscono una alla volta: quasi tutte toccano `docs/task/README-STATO.md`, quindi chi apre dopo aggiorna il ramo da `origin/main` prima di unire.

## 4. Carico per persona

| Persona | Martedì 8/12 | Mercoledì 9/12 | Giovedì 10/12 |
|---|---|---|---|
| Firas | T17 (6 ore) | T20 (3 ore) | T4 (1 ora) |
| Vincenzo | T27 (3) e T18 (3) | T25 (1) | |
| Alessio | T16 (aggiornamento), T6 (2), T29 (3) | T19 (3) | |
| Andrea Asselle | T26 (4) | pubblica T25, pulizia dei contratti col sì di Firas | |
| Andrea Comin | T13 (2), T2 passo 5 | T2 il resto (sera) | |

## 5. Cosa non cambia e cosa resta aperto

- Il database di Azure non è pulito (tre contratti di prova oltre ai due dimostrativi, `trasloco.md`, sezione 8): la pulizia è di Andrea Asselle col sì di Firas, e finché c'è `P1-A07` è occupata. `npm run demo -- --togli` non si lancia.
- Il limite delle vendite 2026 è il 3/12/2026: in demo si firma solo un rinnovo 2027.
- Il firewall di Azure resta com'è fino al dopo 11/12 e si cambia solo col sì di Firas.
- M9 - T3 e M9 - T10 restano scartate.
