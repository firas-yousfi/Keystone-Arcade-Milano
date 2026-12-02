# M9 - T1 · Decisione: dove vive la soluzione dopo il 15/12

**Data:** 23/11/2026  
**Progetto:** ARCADE Milano  
**Responsabile:** Andrea Comin  
**Stato:** analisi preparata il 23/11; **scelta fatta il 26/11: opzione B** (sezione 8). Le sezioni da 1 a 6 sono quelle del 23/11.

## 1. Lavoro svolto

Ho analizzato la situazione dell'ambiente Developer condiviso `ARCADE-dev` e le conseguenze delle scadenze Microsoft:

- 15/11/2026: termine per la creazione di nuovi ambienti Developer non gestiti.
- 15/12/2026: sospensione degli ambienti Developer non gestiti esistenti.
- 15/01/2027: eliminazione degli ambienti sospesi.

Ho verificato le decisioni precedenti del progetto e le indicazioni del docente. La scelta dell'ambiente futuro spetta al team.

## 2. Opzioni confrontate

Sono state preparate quattro possibilità:

1. Convertire `ARCADE-dev` in Managed Environment.
2. Esportare la soluzione e importarla in una sandbox ITS già esistente.
3. Importare la soluzione in un ambiente messo a disposizione da Factory Studios.
4. Conservare soltanto export e documentazione, senza un ambiente operativo.

Per ogni opzione sono stati descritti vantaggi, svantaggi e aspetti relativi alle licenze.

## 3. Raccomandazione preparata

È stata proposta l'opzione 2, subordinata alla verifica della disponibilità di una sandbox ITS, della capacità e delle licenze necessarie.

Per un utilizzo continuativo da parte di Factory Studios è stato indicato come possibile percorso il trasferimento nel tenant del cliente.

Non è stata presa una decisione al posto del team.

## 4. API e database

È stata richiamata la decisione precedente sull'hosting Azure:

- API su Azure App Service Linux;
- database su Azure Database for PostgreSQL Flexible Server.

La sospensione dell'ambiente Developer Power Platform non comporta automaticamente la sospensione delle risorse Azure. Rimane da verificare la continuità dell'abbonamento, del credito e delle risorse per l'edizione del 18–20 dicembre e per il periodo successivo.

## 5. Cosa resta da fare (situazione del 23/11)

- Il team BAD deve scegliere e datare l'opzione definitiva.
- L'amministratore deve verificare la disponibilità di un ambiente di destinazione.
- Devono essere controllate le licenze degli utenti.
- Dopo la scelta, bisogna completare l'eventuale importazione e verificare app, flussi e connessioni.
- Deve essere confermata la continuità delle risorse Azure.

**Esito del 23/11:** analisi e raccomandazione preparate. La decisione è stata presa il 26/11 (sezione 8).

## 6. Fonti

Le fonti Microsoft consultate sono riportate nel documento decisionale:

`docs/decisioni/2026-11-23-dove-vive-la-soluzione-dopo-il-15-12.md`

## 7. Correzioni del 26/11

Fatte da Firas Yousfi con l'assistente AI, dopo il controllo delle task (`docs/decisioni/2026-11-26-controllo-delle-task.md`).

**Cosa è cambiato.** La domanda è quella del 23/11 sera: cosa si consegna l'11/12 e in quale ambiente pulito si prova il pacchetto. Nel documento di decisione ci sono ora i candidati (compreso l'ambiente di prova standard), il costo delle licenze della sandbox, il credito Azure e l'aumento del listino di Power Apps Premium dal 2027.

**Come è stato controllato.** Il 26/11 sono state rilette la pagina Microsoft sulle modifiche in arrivo (date di blocco, sospensione e cancellazione confermate; i Developer gestiti, le sandbox, le produzioni e i trial non sono toccati), le due pagine dei prezzi (17,30 € e 13,00 €, IVA esclusa), l'annuncio del nuovo prezzo e la pagina degli ambienti di prova. Nessun ambiente è stato creato o provato.

**Cosa resta aperto.** La riga «Scelta:», che compila il team entro il 3/12; chi amministra la sandbox ITS; la prova che nell'ambiente scelto la soluzione si importi con i connettori premium. La casella di M9 - T1 resta vuota finché la scelta non c'è.

## 8. La scelta del 26/11

**Cosa è stato deciso.** Il team BAD ha scelto l'opzione B: esportare la soluzione e importarla in una sandbox ITS già esistente, per l'edizione del 18–20 dicembre, a condizione che ce ne sia una con capacità e licenze adeguate. La riga «Scelta:» è compilata nel documento di decisione. Chiude la prima delle cose aperte nella sezione 7.

**Come è stato controllato.** La scelta è stata comunicata da Andrea Comin e riportata da Firas Yousfi; nessun ambiente è stato verificato o provato.

**Cosa resta aperto.** Verificare prima del 7/12 che la sandbox ci sia, chi la amministra, che abbia capacità e licenze, e che la soluzione si importi con i connettori premium (M9 - T2). Se Factory Studios vorrà continuare a usare il sistema, si valuterà il trasferimento nel suo tenant.
**Aggiornamento del 2/12.** Il pacchetto non si prova in un altro ambiente e la sandbox ITS non la verifichiamo noi: consegniamo il sistema funzionante l'11/12 e dopo verifica e decide Factory Studios (M9 - T2 ridotta, M9 - T3 scartata; `docs/decisioni/2026-12-02-raccolta-m8.md`, sezione 6).
