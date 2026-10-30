# Protezione di `main`

Deciso il 30/10/2026 da Firas Yousfi, durante M0 - T1. Stato: `[DECISO]`.

## La scelta

`main` si protegge con un ruleset di GitHub, impostato da Firas nelle impostazioni del repository (Settings →
Rules → Rulesets) il 30/10/2026. Le regole di lavoro in `AGENTS.md` non cambiano. Il ruleset, chiamato «Protezione
di main», è attivo, vale sul ramo predefinito, non ha eccezioni (lista di bypass vuota) e ha queste regole:

1. **Pull request obbligatoria**: niente si carica direttamente su `main`.
2. **Approvazioni richieste: 0**. Per ora anche l'autore può confermare la propria pull request. Quando serviranno
   più conferme, sarà Firas ad aumentare il numero.
3. **Cancellazione bloccata**: `main` non si elimina.
4. **Force push bloccato**: la cronologia di `main` non si riscrive. GitHub la propone già spuntata e va d'accordo
   con la regola «non si forza mai un push» della pagina di Git.

Non si aggiunge «Restrict updates»: la pull request obbligatoria già impedisce i push diretti.

## Il limite di oggi: il ruleset non è applicato

L'account è su GitHub Free e il repository è privato. La pagina dei ruleset avvisa che non saranno applicati
finché non si passa a GitHub Team. Si può salvare, ma oggi non impedisce niente. Fino ad allora vale quello che
c'è già in `AGENTS.md`: non si lavora mai direttamente su `main` (regola 2) e l'unione la fa Firas (regola 6).

## Perché così

- Il ruleset è già pronto: se l'account passa a un piano che lo applica (GitHub Pro, secondo la documentazione di
  GitHub, per esempio con il Student Developer Pack, oppure un'organizzazione Team), comincia a valere senza
  doverlo rifare.
- Rendere pubblico il repository per ottenere la protezione non è possibile: i dati del cliente contengono nomi
  ed email da trattare come dati personali.
