# L'abbonamento Azure è quello di Albert, con un gruppo di risorse per ARCADE

Deciso il 5/11/2026 da Firas Yousfi, sulla proposta di Andrea Asselle (nota del 5/11 in `docs/lavoro-svolto/M4/app-backoffice.md`). Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Completa `docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md` (sezione «Scelta», punto «L'abbonamento Azure lo apre il team BAD») e `docs/decisioni/2026-11-03-pendenze-affidate-ad-andrea-asselle.md` (punto sull'abbonamento), che non si riscrivono: dove i testi dicono cose diverse vale questo. Azure resta la scelta; cambia chi apre l'abbonamento e come ci si lavora.

## 1. Cosa si decide

- **Albert Buche Spinu** usa il suo abbonamento **Azure for Students**, che ha già e con il credito (100 $ da usare entro 12 mesi). Nessuno deve più aprirne uno: la ricerca di Andrea Asselle del 2/11 e del 3/11 è chiusa.
- Albert crea un **gruppo di risorse per ARCADE**, nella stessa regione dell'Unione Europea per tutto: il piano App Service (Linux) con le due app (`<nome>-finta` e `<nome>-api`, come in M3 - T1) e il server Azure Database for PostgreSQL Flexible Server B1ms.
- **Vincenzo Angellotti** ha il ruolo **Collaboratore** su quel gruppo, assegnato da «Controllo di accesso (IAM)». Può creare e pubblicare le risorse del gruppo, non vede il resto dell'abbonamento e, con quel ruolo, non può assegnare ruoli ad altri.
- **Albert crea per primo** il piano App Service e il server PostgreSQL. Così i servizi si registrano sull'abbonamento con il suo ruolo, e Vincenzo pubblica sopra.
- Il **database** sta nell'offerta gratuita per 12 mesi. L'**API finta** (M3 - T6) sta sul livello gratuito. Il passaggio dell'API vera a B1 dal 10/11, circa 11,83 € al mese pagati dal credito, resta una conferma di Firas, come nella decisione del 2/11.
- Il **piano B** della decisione del 2/11 (Render per l'API e Neon per il database) resta, per il caso in cui l'abbonamento di Albert non si possa usare.

## 2. Perché

- Albert l'abbonamento lo ha già: per lui il dubbio del 2/11 («solo studenti universitari a tempo pieno», verifica di ognuno) non c'è più, e M3 - T6 (6/11) può partire.
- Il ruolo Collaboratore su un gruppo solo è il minimo che serve a Vincenzo per pubblicare.
- Con un abbonamento solo, l'API e il database stanno nello stesso posto, senza un secondo servizio da gestire.

## 3. Cosa è stato letto sulle pagine ufficiali (5/11/2026)

| Punto | Cosa dice la pagina | Pagina e data |
|---|---|---|
| Offerta Azure for Students | 100 $ di credito da usare entro 12 mesi, senza carta, un account per persona. «Available only to full-time university students». Per 12 mesi: Azure Database for PostgreSQL Flexible Server, B1MS, 750 ore, 32 GB di spazio e 32 GB di copie | <https://azure.microsoft.com/en-us/free/students/> (la pagina non ha una data) |
| App Service nell'offerta | Non è fra i servizi dei 12 mesi: c'è solo il livello gratuito (fino a 10 app, 1 ora al giorno). L'API vera su B1 si paga dal credito | stessa pagina |
| Limiti del livello gratuito e di B1 | Gratuito: 60 minuti di CPU al giorno, nessun «Always On», solo il sottodominio `azurewebsites.net`. Basic: «Always On» sì, CPU senza tetto | <https://learn.microsoft.com/en-us/azure/azure-resource-manager/management/azure-subscription-service-limits> (aggiornata il 29/9/2026) |
| Ruolo Collaboratore | «Grants full access to manage all resources, but does not allow you to assign roles in Azure RBAC» | <https://learn.microsoft.com/en-us/azure/role-based-access-control/built-in-roles> (aggiornata l'11/9/2026) |
| Chi assegna i ruoli | Servono i permessi `Microsoft.Authorization/roleAssignments/write`, per esempio Owner o User Access Administrator. Da «Gruppi di risorse», il gruppo, «Controllo di accesso (IAM)», «Aggiungi», «Aggiungi assegnazione di ruolo» | <https://learn.microsoft.com/en-us/azure/role-based-access-control/role-assignments-portal> (17/3/2026) |
| Persona con un altro account | Si invita come ospite, anche dalla scheda «Membri» scrivendo l'e-mail. L'invito va accettato e si sceglie la directory giusta. L'ospite ha permessi ridotti sulla directory (non può sfogliarla) | <https://learn.microsoft.com/en-us/azure/role-based-access-control/role-assignments-external-users> (aggiornata il 7/5/2026) |
| Registrazione dei servizi | Il permesso è incluso in Collaboratore e Owner, e «When you create a resource in the Azure portal, the portal typically registers the resource provider for you» | <https://learn.microsoft.com/en-us/azure/azure-resource-manager/management/resource-providers-and-types> (27/2/2026) |

## 4. Cosa non è verificato

- **L'invito a Vincenzo può essere bloccato.** La pagina dice che le impostazioni di collaborazione esterna della directory devono permettere di invitare utenti esterni. Se l'abbonamento di Albert è nella directory dell'istituto, potrebbero non permetterlo. Si prova subito: se non funziona, Albert pubblica lui oppure vale il piano B.
- **A quale livello vale la registrazione dei servizi** per chi è Collaboratore solo su un gruppo, la pagina non lo scrive: per questo Albert crea per primo le due risorse.
- **Le regioni.** Per App Service e PostgreSQL non c'è una restrizione documentata nelle pagine lette (l'unica lista di regioni riguarda gli account Automation). Si vede alla creazione; si sceglie una regione dell'Unione Europea.
- **Gli altri.** Babacar Sy e Andrea Comin forse hanno lo stesso abbonamento: non è verificato e non serve per questa scelta.
- **Un solo titolare.** Credito e stato di studente sono di Albert, e l'edizione è il 18–20/12: se il credito finisse o l'abbonamento si sospendesse, si passa al piano B. Dove vive tutto dopo il 15/12 lo decide M9 - T1.

## 5. Chi fa cosa adesso

| Chi | Cosa |
|---|---|
| Albert | Crea il gruppo di risorse, invita Vincenzo e gli assegna Collaboratore, crea il piano App Service e il server PostgreSQL in una regione UE |
| Vincenzo | Accetta l'invito, sceglie la directory giusta, prova a pubblicare l'API finta (M3 - T6) |
| Firas | Conferma il passaggio a B1 dal 10/11 |

## Task toccate

M3 - T6 (la riga dell'abbonamento nel «Contesto» e la tabella «Input»). M2 - T2 e M4 - T1 dicevano che Andrea Asselle sceglieva chi apre l'abbonamento: è fatto e le due task sono già spuntate, quindi non si riscrivono.
