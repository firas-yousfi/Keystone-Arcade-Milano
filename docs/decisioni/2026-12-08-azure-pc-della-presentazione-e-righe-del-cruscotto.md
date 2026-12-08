# Chi paga Azure dopo la consegna, il PC della presentazione e le righe del cruscotto

Stato: `[DECISO]`, scelta di Firas Yousfi dell'8/12/2026 (M9 - T2). Scritta dalla sessione di lavoro su sua indicazione.

Chiude tre punti rimasti aperti in `docs/lavoro-svolto/M9/trasloco.md` e in `docs/lavoro-svolto/M9/confronto-dei-numeri.md`. Non cambia le decisioni del 2/12 (niente installazione in un altro ambiente) né quella del 3/12 (la demo dell'11/12).

## La scelta

- **Chi paga e gestisce Azure dopo la consegna: il cliente.** Database e API stanno oggi nell'abbonamento Azure for Students di Albert Buche Spinu (credito residuo di circa 70 € al 7/12). Dopo la consegna dell'11/12 li paga e li gestisce il cliente (Factory Studios). Come avviene il passaggio (chi apre l'abbonamento nuovo e quando si sposta il database) non è deciso: lo si concorda con il cliente.
- **Il PC della presentazione.** Chi porta il PC riceve la guida per far partire tutto (M9 - T19, `docs/lavoro-svolto/M9/istruzioni-demo-finale.md`), compresa la rete e l'indirizzo da aprire nel firewall di Azure. Power BI dal PC di Andrea Comin non si collega perché il suo indirizzo non è tra le regole del firewall: non si apre niente per quel PC, e il collegamento si prova sul PC della presentazione.
- **Le righe del cruscotto.** Le righe «Visite agli stand», «Contatti», «Costo per visita» e «Costo per contatto» (2025) di `confronto-dei-numeri.md` restano come le ha scritte Andrea Comin, con «Cruscotto: Verificato: coincide». L'8/12 il cruscotto non è stato riletto su quelle righe e Comin non ha detto dove le ha lette il 4/12: la questione è chiusa lo stesso.

## Perché

- **Azure.** Dopo l'11/12 il progetto passa al cliente (decisione del 23/11), e l'abbonamento Azure for Students è di Albert, non del cliente. Firas non ha scritto altre ragioni.
- **PC della presentazione.** Il collegamento dipende dalla rete del luogo, che non è nota; la guida di M9 - T19 la tratta già (rete della sede, hotspot, piano B).
- **Righe del cruscotto.** Sono righe secondarie rispetto ai numeri riconciliati con SQL e Power BI, che l'8/12 sono stati riletti (vedi `trasloco.md`, sezione 8).

## Cosa cambia nei file

- `docs/lavoro-svolto/M9/trasloco.md`: il passo 11 dei «passi da zero» e il riquadro sulla responsabilità di Azure dicono che ci pensa il cliente; i limiti e lo «Stato della consegna» rimandano alla guida di M9 - T19 per il PC.
- `docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md`: il punto aperto su Power BI rimanda alla guida.
- `docs/lavoro-svolto/M9/confronto-dei-numeri.md`: le righe restano com'erano; la nota dice che la questione è chiusa per scelta di Firas.

## Cosa non cambia

- Le regole del firewall di Azure si aprono e si tolgono solo col sì di Firas, e non si tolgono prima dell'11/12.
- Il fatto che le quattro righe del cruscotto non siano state riprovate l'8/12 resta scritto in `confronto-dei-numeri.md`: la decisione le chiude, non le dichiara verificate.
