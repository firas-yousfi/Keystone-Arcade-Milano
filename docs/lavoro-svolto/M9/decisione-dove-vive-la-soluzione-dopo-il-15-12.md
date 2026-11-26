# M9 - T1 · Decisione: dove vive la soluzione dopo il 15/12

**Data:** 23/11/2026  
**Progetto:** ARCADE Milano  
**Responsabile:** Andrea Comin  
**Stato:** analisi delle opzioni preparata; decisione finale in attesa del team BAD.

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

## 5. Cosa resta da fare

- Il team BAD deve scegliere e datare l'opzione definitiva.
- L'amministratore deve verificare la disponibilità di un ambiente di destinazione.
- Devono essere controllate le licenze degli utenti.
- Dopo la scelta, bisogna completare l'eventuale importazione e verificare app, flussi e connessioni.
- Deve essere confermata la continuità delle risorse Azure.

**Esito:** analisi e raccomandazione preparate. Decisione finale ancora aperta, da concordare con il team BAD.

## 6. Fonti

Le fonti Microsoft consultate sono riportate nel documento decisionale:

`docs/decisioni/2026-11-23-dove-vive-la-soluzione-dopo-il-15-12.md`