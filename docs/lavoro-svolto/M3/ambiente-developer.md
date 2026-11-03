# Ambiente Developer comune

**Data verifica:** 3 novembre 2026  
**Progetto:** ARCADE Milano  
**Task:** M3-T3 – Ambiente Developer

## 1. Ambiente

È stato verificato l'ambiente Developer comune della Power Platform.

- **Nome:** ARCADE-dev
- **URL:** https://orgaf0347f8.crm4.dynamics.com
- **Utilizzo:** sviluppo e test della soluzione ARCADE.

## 2. Utenti e ruoli

I sette membri del team sono stati aggiunti all'ambiente il 3 novembre 2026.

| Membro | Ruolo assegnato | Aggiunto il | Conferma di accesso (data) |
|---|---|---|---|
| Firas | Amministratore di sistema | 3/11/2026 | Da confermare entro il 13/11 |
| Andrea Asselle | Amministratore di sistema | 3/11/2026 | Da confermare entro il 13/11 |
| Vincenzo | Environment Maker | 3/11/2026 | Da confermare entro il 13/11 |
| Alessio | Environment Maker | 3/11/2026 | Da confermare entro il 13/11 |
| Albert | Environment Maker | 3/11/2026 | Da confermare entro il 13/11 |
| Andrea Comin | Environment Maker | 3/11/2026 | Da confermare entro il 13/11 |
| Babacar | Environment Maker | 3/11/2026 | Da confermare entro il 13/11 |

Essere aggiunti non basta: la conferma di accesso c'è quando la persona apre ARCADE-dev da make.powerapps.com e dice che la vede. Le conferme le controlla Andrea Asselle (amministratore dell'ambiente, task M4 - T1): verifica che ognuno veda ARCADE-dev e scrive qui la data nella riga di ognuno, con una pull request, entro il 13/11. Gli utenti non vengono aggiunti in automatico: l'aggiunta si fa a mano.

Non vengono riportati gli indirizzi e-mail degli utenti.

## 3. Come accedere

1. Aprire https://make.powerapps.com.
2. Accedere con il proprio account aziendale o scolastico.
3. Aprire il selettore degli ambienti in alto a destra.
4. Selezionare **ARCADE-dev**.

Serve un account di lavoro o di scuola, cioè con Microsoft Entra ID: con un account personale non si entra (documentazione Microsoft, vedi «Fonti»).

## 4. Scadenze e limitazioni

L'ambiente Developer è destinato esclusivamente allo sviluppo e ai test, non all'utilizzo in produzione.

Le scadenze indicate nella documentazione del progetto sono:

- **15/11/2026:** termine previsto per la creazione di nuovi ambienti Developer non gestiti.
- **15/12/2026:** sospensione degli ambienti Developer esistenti.
- **15/01/2027:** eliminazione degli ambienti Developer esistenti.

**Inattività.** Un ambiente fermo da 30 giorni si disabilita da solo. Fino al 4 dicembre il team ci lavora ogni giorno, quindi non è un rischio; lo diventa se dopo la consegna nessuno lo apre: chi lavora nell'ambiente lo tiene attivo.

**Limiti.** 750 esecuzioni di flussi al mese e 2 GB di database Dataverse. Non si possono aumentare con componenti aggiuntivi.

**Cosa succede dopo il 15/12.** Dal 15/11 non si creano più ambienti Developer non gestiti e l'iscrizione al Developer Plan non ne crea più uno. Gli ambienti non gestiti sono sospesi dal 15/12/2026 e cancellati dal 15/01/2027, anche se sono usati. Per tenere il lavoro ci sono due strade: esportare le soluzioni e importarle in un altro ambiente, oppure convertire l'ambiente in «managed», che richiede una licenza e, per chi usa le app, una licenza premium. Dove vive la soluzione dopo il 15/12 lo decide M9 - T1.

Il progetto ARCADE termina il **4 dicembre 2026**. La gestione dell'ambiente dopo tale data dovrà quindi essere considerata nell'ambito delle attività successive.

## 5. Note operative

- Non utilizzare l'ambiente per attività di produzione.
- Salvare e pubblicare le modifiche prima di esportare la soluzione.
- Non inserire password o credenziali nella documentazione.
- Utilizzare l'ambiente comune per il lavoro del team.

## 6. Fonti

Consultate il 3 novembre 2026.

- Microsoft Learn, «Power Apps Developer Plan», https://learn.microsoft.com/en-us/power-platform/developer/plan (pagina aggiornata il 26/10/2026): account di lavoro o di scuola, ambienti inattivi da 30 giorni disabilitati, sospensione dal 15/12/2026 e cancellazione dal 15/01/2027, limiti di capacità, utenti non aggiunti in automatico.
- Microsoft Learn, «Create and manage environments in the Power Platform admin center», https://learn.microsoft.com/en-us/power-platform/admin/create-environment (pagina dell'8/10/2026): dal 15/11/2026 non si possono creare nuovi ambienti Developer non gestiti.

## Correzioni del 3/11/2026

**Cosa ho fatto.** Firas Yousfi ha completato il documento dopo il controllo della consegna di Andrea Comin del 3/11. Ha aggiunto: la conferma di accesso di ognuno dei sette, il tipo di account richiesto, la regola dei 30 giorni, i limiti, cosa succede dopo il 15/12 e le fonti.

**Come l'ho provato.** Ho letto le due pagine Microsoft della sezione 6 e ne ho riportato le frasi su account, inattività, scadenze e capacità. **Non ho verificato l'ambiente**: nome, indirizzo e ruoli sono quelli scritti da Andrea Comin. Il comando della task (`grep -c -E '15/11|15/12|15/01'`) conta almeno 3 righe.

**Cosa ho deciso.** Non ho scritto nessuna data di conferma, perché nessuno l'ha data. Il 3/11 Firas ha deciso che gli amministratori sono due, Firas Yousfi e Andrea Asselle (Andrea Comin resta Environment Maker), e che le conferme le controlla Andrea Asselle (`docs/decisioni/2026-11-03-pendenze-affidate-ad-andrea-asselle.md`).

**Cosa resta aperto.**

- Le sette conferme di accesso, ognuna con la sua data, entro il 13/11. Le controlla Andrea Asselle (M4 - T1).
- Dove vive la soluzione dopo il 15/12: lo decide M9 - T1.
