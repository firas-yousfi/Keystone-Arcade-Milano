# Hosting dell'API in HTTPS e database di sviluppo condiviso (M3 - T1)

Preparata il 2/11/2026 per Firas Yousfi. Stato: `[DECISO]` il 2/11/2026: Firas ha scelto Azure (sezione «Scelta»). La scelta è **provvisoria** fino alla risposta del docente a D5 (SAL 1, 6/11) e si conferma dopo. Prezzi, limiti e date sono letti dalle pagine ufficiali elencate in fondo, consultate il 2/11/2026; dove una cifra non si è potuta leggere c'è scritto «non letto» e non è stata ricostruita a memoria.

## 1. Cosa deve fare l'hosting

- **Raggiungibile da internet in HTTPS con un certificato valido.** Il custom connector gira nel cloud Microsoft; la pagina di scansione e il portale si usano da telefoni e browser (analisi §5.4).
- **Indirizzo stabile.** Il connector contiene l'indirizzo (host) e, se cambia, la connessione si rifà (M3 - T10).
- **Regge fino al 20/12**, ultimo giorno dell'edizione. Dove vive tutto dopo il 15/12 lo decide M9 - T1.
- **Dati in UE.** Nomi ed email sono inventati ma si trattano come dati personali (`AGENTS.md`).
- **Il database lo raggiungono in tanti:** l'API, gli adattatori che lancia chi carica i dati (M2 - T6, T7, T8, T9, T12) e Power BI (M6 - T1). Power Apps e Power Automate no: passano dall'API (strada A, decisioni del 24/10 §5).
- **Quanto pesa:** i sette file del cliente in `dati/originali/` sono 12 MB. Con grezzo, pulito e quarantena stimo meno di 100 MB (ASSUNZIONE, da riconfermare dopo M2 - T6 e T7). Nessun limite di spazio dei servizi qui sotto è un problema.
- **Installazioni solo dentro il progetto; pagare un servizio lo decide Firas** (`AGENTS.md`).

## 2. L'API: opzioni

Tre famiglie, come chiede la task. Per la prima ho letto due servizi; Google Cloud Run l'ho letto solo in parte (nota sotto la tabella).

| | URL HTTPS stabile? | Regge fino al 20/12? | Costo | Dove stanno i dati | Chi la gestisce | Installa qualcosa sul computer? |
|---|---|---|---|---|---|---|
| **A1 · Azure App Service** (Linux, West Europe) | Sì: `<nome>.azurewebsites.net`. Il livello Free non ha dominio personalizzato, solo questo sottodominio | **Free (F1): no** per le demo (60 min di CPU al giorno, nessun Always On, nessun SLA). **Basic (B1): sì** (Always On, CPU senza tetto) | F1: 0 €. B1 Linux, West Europe: 0,0162 €/h ≈ **11,83 €/mese**; dal 10/11 al 20/12 (40 giorni) ≈ 15,6 € | West Europe (UE) | Noi (BID), dal portale Azure | No, se la distribuzione parte da GitHub. L'Azure CLI sul computer sì: serve il sì di Firas |
| **A2 · Render, servizio web Free** | Sì, con certificato gestito | **No** per le demo: si ferma dopo 15 minuti senza richieste e riparte in circa un minuto; 750 ore al mese | 0 € (i piani a pagamento: prezzi non letti) | Francoforte (UE) | Noi | No, si collega al repository (da provare) |
| **B · Server nostro**: Hetzner Cloud CX23 | Sì, ma serve un nome di dominio nostro (costo non letto) e un certificato da configurare | Sì: è sempre acceso. Attenzione: il 2/11 la pagina segna tutti i server come «currently unavailable» | 5,99 €/mese **IVA esclusa**, IPv4 incluso (2 vCPU, 4 GB di RAM, 40 GB NVMe, 20 TB di traffico) | Germania o Finlandia (NBG1, HEL1) | Noi: aggiornamenti, firewall, copie di sicurezza, certificato | Sul computer no; sul server sì (è un server, non il computer) |
| **C1 · Tunnel: Microsoft dev tunnels** | Sì, se il tunnel è persistente (`devtunnel create`). Si cancella dopo 30 giorni senza attività (finestra mobile) | **Solo con il computer di chi ospita acceso e collegato**; se Firas spegne il computer l'API non c'è per nessuno | 0 € | Sul computer di chi ospita | Chi ospita (Firas) | **Sì**: la CLI `devtunnel`. Serve il sì di Firas |
| **C2 · Tunnel: ngrok, piano gratuito** | Sì (un dominio di sviluppo che non cambia al riavvio) | **No**: 1 GB di traffico in uscita e 20.000 richieste HTTP al mese | 0 € | Sul computer di chi ospita | Chi ospita | Sì: l'agente ngrok |
| **C3 · Tunnel: Cloudflare Quick Tunnel** | **No**: «The hostname changes each time you create a Quick Tunnel» | No: per test e sviluppo, nessuna garanzia di disponibilità | 0 € | Sul computer di chi ospita | Chi ospita | Sì: `cloudflared` |

**Note e limiti letti**

- **A1.** F1: 3 minuti di CPU ogni 5, 60 al giorno, 1.024 MB di memoria per piano, 1 GB di spazio. B1: 1 core, 1,75 GB di RAM, 10 GB. La pagina dei piani dice che il livello si cambia in qualsiasi momento, basta cambiare il livello del piano. Che l'indirizzo resti lo stesso dopo il cambio è un'ASSUNZIONE: si prova in M3 - T6. L'HTTPS dell'indirizzo `azurewebsites.net` va provato con `curl -I` in M3 - T6. Il prezzo di B1 viene dalle API pubbliche dei prezzi di Azure: la pagina dei prezzi, letta il 2/11, al posto delle cifre mostrava «$-». **Azure for Students:** 100 $ per 12 mesi, senza carta di credito, ma «solo studenti universitari a tempo pieno» e un account a persona: va verificato per ognuno del team.
- **A2.** Tenere sveglio il servizio con un flusso Power Automate che lo chiama ogni 10 minuti fa circa 4.320 esecuzioni al mese (6 all'ora × 720 ore): il limite è 750 (R2 dell'analisi). RAM e CPU del livello Free non sono scritte nella pagina letta.
- **A3 · Google Cloud Run, letto solo in parte.** Quota gratuita al mese: 2 milioni di richieste, 180.000 vCPU-secondi, 360.000 GB-secondi, 1 GB di traffico in uscita dal Nord America. Serve un account di fatturazione Google Cloud attivo (prova con 300 $ di credito o account a pagamento; l'eccedenza si addebita). Non letti: regioni della quota, prezzi oltre la quota, avvio a freddo. Non lo propongo perché non so rispondere alle domande della task.
- **B.** Il prezzo è quello della pagina ufficiale del 2/11; altre fonti non ufficiali riportano cifre diverse in mesi diversi, quindi va ricontrollato all'ordine.
- **C1.** La guida Microsoft per i custom connector usa i dev tunnels per fare **debug e test**, con autenticazione del tunnel «Public» (anonimo). Limiti mensili: 5 GB di banda per utente, 10 tunnel, 10 porte per tunnel, 1.500 richieste al minuto per porta, 1.000 connessioni attive per porta, 16 MB per richiesta. Crearlo richiede un account Microsoft, Entra ID o GitHub.
- **C2.** La pagina intermedia di avviso compare per i browser, non per le chiamate da programma. Un solo cruscotto che interroga ogni 10 secondi per otto ore fa 2.880 richieste al giorno (ASSUNZIONE: la frequenza non è ancora decisa): il tetto mensile finirebbe in una settimana.

**Escluse:** C3 (l'indirizzo cambia) e C2 (i limiti mensili). **C1** va bene per provare da soli, non come indirizzo del team: un solo computer acceso, e un'installazione.

## 3. Il database di sviluppo condiviso

**Cosa dice Microsoft su Power BI** (pagina aggiornata il 9/10/2026): il connettore PostgreSQL è supportato «per connessione cloud» e tramite gateway; Power BI Desktop ha già il provider Npgsql dentro, senza installazioni. Per una connessione cifrata il server deve accettare SSL e, a volte, il certificato del server va installato fra quelli attendibili del computer. Quindi un database raggiungibile da internet con SSL non ha bisogno del gateway; uno sul computer di qualcuno sì.

**Una tensione da dichiarare.** Il 24/10 la strada A si motivava anche con «il database non è esposto». Per Power Apps e Power Automate resta vero (passano dall'API). Per Power BI no: legge il database direttamente, quindi un punto di accesso pubblico c'è. Come lo si limita: utente di sola lettura sullo schema `kpi` (già in M2 - T3 e T11), SSL obbligatorio, password fuori dal repository, un utente diverso per l'API, elenco di indirizzi consentiti dove il servizio lo permette (da verificare).

| | Cosa offre (letto il 2/11) | Dove | Limite che pesa | Regge fino al 20/12? |
|---|---|---|---|---|
| **D1 · Azure Database for PostgreSQL, Flexible Server B1ms** | Per i nuovi clienti con Azure for Students, 12 mesi gratuiti: 750 ore al mese di B1MS, 32 GB di spazio e 32 GB di copie di sicurezza. Prezzo dopo i 12 mesi: non letto | Regione UE da scegliere (la stessa dell'API) | Serve un nuovo cliente Azure; accesso pubblico con regole di firewall: da verificare alla creazione | Sì |
| **D2 · Neon, piano Free** | 1 GB per progetto, 100 CU-ore per progetto, 5 GB di traffico pubblico al mese, ripristino a 6 ore. A pagamento (Launch): 0,35 $/GB-mese e 0,106 $/CU-ora | Francoforte (`aws-eu-central-1`) | **Si spegne dopo 5 minuti senza uso, non disattivabile nel Free**: la prima chiamata dopo una pausa è lenta. Niente copie pianificate | Sì, con la partenza a freddo |
| **D3 · Supabase, piano Free** | 500 MB, 2 progetti attivi. Pro: da 25 $/mese, 8 GB, copie giornaliere per 7 giorni | Francoforte (`eu-central-1`) e altre regioni UE | **In pausa dopo una settimana di inattività**; niente copie | Sì, se qualcuno lo usa ogni settimana |
| **D4 · Render Postgres, Free** | 1 GB, un solo database Free per workspace | Francoforte | **Scade 30 giorni dopo la creazione** (+14 di tolleranza, poi lo cancellano con i dati): creato il 5/11, scade il 5/12 e sparisce il 19/12, prima dell'edizione | **No** |
| **D5 · PostgreSQL sul server Hetzner** (container) | Nessun costo in più oltre al server | Germania o Finlandia | Aggiornamenti e copie di sicurezza sono nostri; la porta si apre a Power BI | Sì |
| **D6 · PostgreSQL in Docker sul proprio computer** | Docker 29.9.2 è già sul computer di Firas | Il computer di ognuno | **Come base condivisa non va**: né l'API in cloud né Power BI la raggiungono | Per lavorare da soli, sì |

**Escluso:** D4. **D6** resta utile come banco di prova di ognuno (stesse migrazioni di M2 - T3), non come database condiviso.

## 4. Raccomandazione

**Azure, nella stessa regione UE: API su App Service (Linux) e database su Azure Database for PostgreSQL Flexible Server B1ms.**

- **Perché.** Indirizzo stabile `azurewebsites.net` senza comprare un dominio; Always On e CPU senza tetto con B1; database gestito con copie di sicurezza e senza gateway per Power BI; niente da amministrare a mano (Firas ha 48 ore sulle sue task e il piano è già stretto: un server nostro porterebbe ore di manutenzione che nessuna task prevede); dati in UE; costo basso: 15,6 € fino al 20/12, coperti dal credito di 100 $ se il team è idoneo.
- **Come, in due passi.** M3 - T6 (API finta, 6/11) sul livello **gratuito F1**: una API finta con Prism sta nei limiti e non costa. Dal 10/11 (M3 - T8, API vera) si passa a **B1**.
- **Indirizzi.** Due app distinte, così il piano B del SAL 2 («se l'API vera non è pronta, il contratto si vende sull'API finta», M3 - T9) resta possibile:
  - API finta (M3 - T6): `https://<nome>-finta.azurewebsites.net`
  - API vera (M3 - T8, T9): `https://<nome>-api.azurewebsites.net`
  - `<nome>` si sceglie alla creazione (deve essere unico in Azure) e si scrive in `api/finta/LEGGIMI.md` e `api/arcade/LEGGIMI.md`.
- **Condizione.** Una persona del team deve poter aprire l'abbonamento Azure: Azure for Students oppure un account gratuito con carta. **Se nessuno può**, il piano B a costo zero è **Render (API) + Neon (database)**, entrambi a Francoforte, con la partenza a freddo da dichiarare: prima di ogni demo si apre l'indirizzo due minuti prima. Per il 18–20/12 non basta e si rivede in M9 - T1.
- **Il costo lo decide Firas.** Se il credito non copre B1, sono circa 11,83 € al mese. Se Firas non vuole spendere, resta F1 con i suoi limiti (60 minuti di CPU al giorno, nessun Always On) e la demo del 13/11 parte con un'API addormentata.

## 5. Dopo la risposta del docente (D5)

- **Se il docente mette a disposizione hosting o strumenti,** li si valuta con la stessa griglia (indirizzo stabile, UE, regge fino al 20/12, chi gestisce, cosa va installato) e si cambia solo se sono meglio.
- **Cosa costa cambiare.** API: nuova distribuzione e cambio del campo «host» del connector (M3 - T7 o T10), circa mezz'ora (stima). Database: si rifanno le migrazioni di M2 - T3 e si rilanciano gli adattatori, che sono rilanciabili per regola; circa un'ora (stima), più la stringa di connessione dell'API e di Power BI.
- **Se il docente non risponde,** la scelta resta valida e la conferma si scrive in M1 - T10 (esito del SAL 1).
- **Dopo il 15/12** lo decide M9 - T1. Gli ambienti Power Platform Developer si sospendono il 15/12; le risorse Azure sono un'altra cosa, ma il credito di Azure for Students dura 12 mesi dalla sua apertura.

## 6. Cosa non so

- Prezzi di Cloud Run oltre la quota gratuita, dei piani a pagamento di Render e del database di Azure dopo i 12 mesi: non letti.
- Se Azure for Students vale per tutti i sette: la pagina dice studenti universitari a tempo pieno, e la verifica è di ognuno.
- Se l'indirizzo `azurewebsites.net` resta lo stesso passando da F1 a B1, e se il database di Azure accetta le regole di firewall che servono a Power BI: si provano in M3 - T6 e M3 - T8.
- Il prezzo di Hetzner del 2/11 e la sua disponibilità: la pagina li segna «currently unavailable».

## Scelta

Scelta: Azure, con App Service (Linux) per l'API e Azure Database for PostgreSQL per il database, nella stessa regione UE (Firas, 2/11/2026). Provvisoria fino alla risposta del docente a D5.

**Da fare dopo la scelta**

- **L'abbonamento Azure lo apre il team BAD** (Firas, 2/11/2026): Azure for Students oppure un account gratuito, a seconda di chi è idoneo. Chi del BAD lo apre lo sceglie Andrea Asselle, vice team lead (Firas, 2/11/2026). Serve prima di M3 - T6, che pubblica l'API finta entro il 6/11; la nota è scritta nel «Contesto» di M3 - T6 (per Vincenzo) e di M2 - T2 (per Andrea Asselle, la sua prima task). Finché non c'è, la scelta non è eseguibile e il piano B è Render + Neon.
- **Il passaggio a B1** dal 10/11 costa circa 11,83 € al mese (15,6 € fino al 20/12): Firas lo conferma quando serve. Senza conferma l'API vera resta sul livello gratuito F1, con i suoi limiti.
- **Da provare in M3 - T6 e M3 - T8:** HTTPS dell'indirizzo `azurewebsites.net`, indirizzo invariato passando da F1 a B1, regole di firewall del database per Power BI.

## Fonti (consultate il 2/11/2026)

- Azure App Service, piani: <https://learn.microsoft.com/en-us/azure/app-service/overview-hosting-plans> (aggiornata il 24/8/2026)
- Azure, limiti per livello (App Service e dev tunnels): <https://learn.microsoft.com/en-us/azure/azure-resource-manager/management/azure-subscription-service-limits>
- Prezzo di B1 Linux, West Europe, in euro: <https://prices.azure.com/api/retail/prices> (filtro su servizio, regione e SKU)
- Azure for Students: <https://azure.microsoft.com/en-us/free/students/>
- Dev tunnels, domande frequenti: <https://learn.microsoft.com/en-us/azure/developer/dev-tunnels/faq>
- Dev tunnels con i custom connector: <https://learn.microsoft.com/en-us/connectors/custom-connectors/port-tunneling>
- Render, servizi e database Free: <https://render.com/docs/free>; regioni: <https://render.com/docs/regions>
- Neon, piani: <https://neon.com/docs/introduction/plans>; regioni: <https://neon.com/docs/introduction/regions>
- Supabase, prezzi: <https://supabase.com/pricing>; regioni: <https://supabase.com/docs/guides/platform/regions>
- Google Cloud, quota gratuita: <https://docs.cloud.google.com/free/docs/free-cloud-features>
- Hetzner Cloud: <https://www.hetzner.com/cloud/cost-optimized>
- ngrok, limiti del piano gratuito: <https://ngrok.com/docs/pricing-limits/free-plan-limits/>
- Cloudflare, Quick Tunnels: <https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/do-more-with-tunnels/trycloudflare/>
- Power BI e PostgreSQL: <https://learn.microsoft.com/en-us/power-query/connectors/postgresql> (aggiornata il 9/10/2026)
