# M2 · Modello dati e caricamento: riepilogo

Autore: Firas Yousfi (team Keystone) · 21/11/2026 · task M2 - T17

M2 ha costruito il database di ARCADE Milano e ci ha caricato i dati del 2024 e del 2025. Le task da M2 - T1 a M2 - T16 sono tutte spuntate in `docs/task/README-STATO.md`. Il 21/11 le cifre qui sotto sono state ricontrollate su un database nuovo e le prove dei caricamenti e delle viste passano. I capitoli seguenti hanno la data della loro task: dove dicono «da fare» e questa pagina dice il contrario, vale questa pagina.

**Fatto.**

- Modello dati: 39 tabelle e 14 viste in otto schemi, 18 migrazioni (V001–V018). Lo schema v1 è congelato dal 6/11; le migrazioni dopo V008 sono aggiunte approvate (`dizionario-dati.md`, `congelamento-schema-v1.md`).
- Dati caricati, con script che si rilanciano e danno gli stessi numeri: biglietteria 35.719 (2024) e 42.556 (2025) biglietti; varchi 46.824 e 55.992 letture; visite agli stand 2025 2.451 righe; contatti 2025 1.707 righe, senza e-mail; commerciale 135 espositori, 130 stand, 198 contratti (88 e 110, agganciati agli espositori 88 su 88), 950 righe e 386 pagamenti.
- Qualità: 67 regole e 105 voci in quarantena da gestire (70 letture ai varchi, 23 contatti, 10 pagamenti, 2 per la scansione anomala da 912). Per ogni fonte le righe del file sono pulite più quarantena: nessuna si perde (`regole-e-quarantena.md`, `rapporto-qualita.md`).
- Indicatori in viste SQL (2024 e 2025): visitatori unici 41.434 e 49.441; presenze, una stima, 45.670 e 54.619; saturazione 66,1% e 70,8%; ricavo per m² 159,15 € e 170,79 €. Nel 2025 costo per contatto 400,56 €, per visita 18,90 €, e rinnovi 70 su 88 (79,5%): 18 persi per 131.210 €, 40 nuovi per 195.684 € (`viste-kpi.md`, `vista-rinnovi.md`).
- Accessi: ogni espositore vede solo le visite del suo stand e nessun dato dei minori esce dal database (`accesso-espositore-e-minori.md`). Il database condiviso è su Azure (`caricamento-su-azure.md`).

**Decisioni** (in `docs/decisioni/`): `2026-11-06-congelamento-schema-v1.md`, `2026-11-08-presenze-permanenza-capienze.md`, `2026-11-16-contatti-2025.md`, `2026-11-18-database-azure-e-v007.md` e `2026-11-21-controllo-delle-task-aperte.md` («venduto» vuol dire contratto firmato, V018).

**Limiti noti.**

- Provvisori: l'aliquota IVA (22%), le capienze dei padiglioni (14.000, 4.200, 2.300: le ufficiali le comunica il cliente entro il 26/11) e la permanenza media di 4 ore.
- V018 va ancora applicata sul database di Azure, dove non sono state eseguite le prove delle viste della seconda parte e dell'isolamento. I dati sono inventati e il database condiviso è di sviluppo.

**Cosa resta.** M2 è chiusa. Su questi dati lavorano le vendite 2026 (M4), gli ingressi e le presenze in tempo reale (M7), i report (M6) e il rinnovo 2027 (M8). Congelamento delle funzioni il 27/11, presentazione finale il 4/12.
