-- V013__rapporto_qualita_e_rinnovi.sql
-- Aggiunta allo schema v1 (M2 - T16). Dopo il congelamento lo schema cambia solo con una migrazione nuova e il sì di
-- Firas (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V012 non si riscrivono.
--
-- Tre viste, nessuna tabella: non cambiano i dati.
-- 1. `qualita.riepilogo_fonti`: per ogni fonte, righe grezze, pulite, in quarantena, escluse e da gestire, e se
--    grezzo = pulito + quarantena. **Aspetta il sì di Firas** (la chiede la task M2 - T16).
-- 2. `qualita.rapporto`: per ogni fonte e regola, righe viste, corrette e in quarantena (i contatori degli
--    adattatori), le voci di quarantena per stato, e il prima e dopo della fonte. **Aspetta il sì di Firas**.
-- 3. `kpi.rinnovi`: per ogni espositore se è tornato, perso o nuovo fra due edizioni. Il sì di Firas è la decisione
--    del 2/11 (docs/decisioni/2026-11-02-correzioni-dopo-la-seconda-analisi.md, punto 4).
-- I permessi: `ruolo_analisi` e `ruolo_api` leggono `kpi.rinnovi` per i privilegi di default di V007; le due viste di
-- `qualita` le legge `ruolo_api` (qui sotto), come le tabelle di `qualita`.

-- 1. Il riepilogo per fonte. Ogni fonte dice dove sono le sue righe grezze e pulite; la quarantena si legge da
--    `quarantena.riga_quarantena` con la fonte e la tabella del grezzo. Per il commerciale la quarantena tocca una
--    parte del contratto (l'acconto o il saldo), non la riga intera: i contratti restano tutti nel pulito e le parti
--    in quarantena si contano nella riga «pagamenti» (due per contratto: acconto e saldo). Nel pulito del commerciale
--    si contano solo le righe che vengono dal file (la chiave è nel grezzo): i contratti venduti dal sistema non sono
--    righe del file e non entrano nel bilancio.
CREATE VIEW qualita.riepilogo_fonti AS
WITH fonti (ordine, fonte, oggetto, prefisso_regole, principale, tabella_grezza, parti, righe_grezze, righe_pulite) AS (
    VALUES
    (1, 'biglietteria_2024', 'biglietti venduti', 'Q-BIG-', true, 'grezzo.biglietteria', false,
        (SELECT count(*) FROM grezzo.biglietteria WHERE file_origine = 'biglietteria_2024.csv'),
        (SELECT count(*) FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) WHERE o.edizione = 2024)),
    (2, 'biglietteria_2025', 'biglietti venduti', 'Q-BIG-', true, 'grezzo.biglietteria', false,
        (SELECT count(*) FROM grezzo.biglietteria WHERE file_origine = 'biglietteria_2025.csv'),
        (SELECT count(*) FROM pulito.biglietto b JOIN pulito.ordine o USING (id_ordine) WHERE o.edizione = 2025)),
    (3, 'tornelli_2024', 'letture ai varchi', 'Q-TOR-', true, 'grezzo.tornelli_2024', false,
        (SELECT count(*) FROM grezzo.tornelli_2024),
        (SELECT count(*) FROM pulito.ingresso WHERE fonte = 'tornelli_2024')),
    (4, 'tornelli_2025', 'letture ai varchi', 'Q-TOR-', true, 'grezzo.tornelli_2025', false,
        (SELECT count(*) FROM grezzo.tornelli_2025),
        (SELECT count(*) FROM pulito.ingresso WHERE fonte = 'tornelli_2025')),
    (5, 'visite_stand_2025', 'conteggi orari agli stand', 'Q-VIS-', true, 'grezzo.visite_stand_2025', false,
        (SELECT count(*) FROM grezzo.visite_stand_2025),
        (SELECT count(*) FROM pulito.visita_oraria WHERE edizione = 2025 AND origine = 'reale')),
    (6, 'contatti_2025', 'contatti agli stand', 'Q-CON-', true, 'grezzo.contatti_2025', false,
        (SELECT count(*) FROM grezzo.contatti_2025),
        (SELECT count(*) FROM pulito.contatto WHERE edizione = 2025)),
    (7, 'commerciale', 'contratti', 'Q-COM-', true, 'grezzo.contratti', false,
        (SELECT count(*) FROM grezzo.contratti),
        (SELECT count(*) FROM commerciale.contratto WHERE id_contratto IN (SELECT id_contratto FROM grezzo.contratti))),
    (8, 'commerciale', 'pagamenti (acconto e saldo di ogni contratto)', 'Q-COM-', false, 'grezzo.contratti', true,
        (SELECT 2 * count(*) FROM grezzo.contratti),
        (SELECT count(*) FROM commerciale.pagamento WHERE id_contratto IN (SELECT id_contratto FROM grezzo.contratti))),
    (9, 'commerciale', 'righe di contratto', 'Q-COM-', false, 'grezzo.righe_contratto', false,
        (SELECT count(*) FROM grezzo.righe_contratto),
        (SELECT count(*) FROM commerciale.riga_contratto WHERE id_contratto IN (SELECT id_contratto FROM grezzo.contratti))),
    (10, 'commerciale', 'espositori', 'Q-COM-', false, 'grezzo.espositori', false,
        (SELECT count(*) FROM grezzo.espositori),
        (SELECT count(*) FROM commerciale.espositore WHERE id_espositore IN (SELECT id_espositore FROM grezzo.espositori))),
    (11, 'commerciale', 'stand (planimetria)', 'Q-COM-', false, 'grezzo.planimetria', false,
        (SELECT count(*) FROM grezzo.planimetria),
        (SELECT count(*) FROM commerciale.stand WHERE codice_stand IN (SELECT codice_stand FROM grezzo.planimetria))),
    (12, 'commerciale', 'voci del listino 2026', 'Q-COM-', false, 'grezzo.listino_2026', false,
        (SELECT count(*) FROM grezzo.listino_2026),
        (SELECT count(*) FROM commerciale.voce_listino WHERE edizione = 2026 AND codice IN (SELECT codice FROM grezzo.listino_2026)))
), quarantena AS (
    -- Una riga del grezzo (o una parte di contratto) conta una volta, anche se più regole la mandano in quarantena.
    SELECT f.ordine,
           count(DISTINCT (q.riga_grezza, coalesce(q.parte, ''))) FILTER (WHERE q.id IS NOT NULL) AS righe,
           count(q.id) AS voci,
           count(DISTINCT (q.riga_grezza, coalesce(q.parte, ''))) FILTER (WHERE q.stato = 'esclusa') AS escluse,
           count(q.id) FILTER (WHERE q.stato = 'da_gestire') AS da_gestire
      FROM fonti f
      LEFT JOIN quarantena.riga_quarantena q
        ON q.fonte = f.fonte AND q.tabella_grezza = f.tabella_grezza AND (q.parte IS NOT NULL) = f.parti
     GROUP BY f.ordine
)
SELECT f.ordine, f.fonte, f.oggetto, f.prefisso_regole, f.principale, f.tabella_grezza,
       f.righe_grezze::integer AS righe_grezze,
       f.righe_pulite::integer AS righe_pulite,
       q.righe::integer AS righe_in_quarantena,
       q.voci::integer AS voci_in_quarantena,
       q.escluse::integer AS righe_escluse,
       q.da_gestire::integer AS voci_da_gestire,
       f.righe_grezze = f.righe_pulite + q.righe AS torna
  FROM fonti f JOIN quarantena q USING (ordine);
COMMENT ON VIEW qualita.riepilogo_fonti IS 'Per ogni fonte: righe grezze (prima), pulite (dopo), in quarantena (una riga conta una volta anche con più regole), voci di quarantena, escluse e da gestire; `torna` dice se grezzo = pulito + quarantena (nessuna riga si perde). Le escluse sono righe della quarantena con stato `esclusa`. Per il commerciale la quarantena tocca una parte del contratto: la riga «pagamenti». M2 - T16.';

-- 2. Il rapporto per fonte e regola: ogni regola della fonte (dal prefisso del codice), con i contatori che scrive
--    l'adattatore e le voci di quarantena. Una regola senza contatore resta nel rapporto con `contata` = falso: non si
--    nasconde.
CREATE VIEW qualita.rapporto AS
WITH fonti AS (
    SELECT fonte, prefisso_regole, righe_grezze, righe_pulite FROM qualita.riepilogo_fonti WHERE principale
), voci AS (
    SELECT fonte, codice_regola,
           count(*) AS voci,
           count(*) FILTER (WHERE stato = 'da_gestire') AS da_gestire,
           count(*) FILTER (WHERE stato = 'corretta') AS corrette_ufficio,
           count(*) FILTER (WHERE stato = 'esclusa') AS escluse
      FROM quarantena.riga_quarantena GROUP BY fonte, codice_regola
)
SELECT f.fonte,
       r.codice AS codice_regola,
       split_part(r.condizione, ' — ', 1) AS descrizione,
       r.trattamento,
       r.motivo,
       r.attiva,
       c.codice_regola IS NOT NULL AS contata,
       coalesce(c.righe_viste, 0) AS righe_viste,
       coalesce(c.righe_corrette, 0) AS righe_corrette,
       coalesce(c.righe_in_quarantena, 0) AS righe_in_quarantena,
       coalesce(v.da_gestire, 0)::integer AS voci_da_gestire,
       coalesce(v.corrette_ufficio, 0)::integer AS voci_corrette_ufficio,
       coalesce(v.escluse, 0)::integer AS voci_escluse,
       f.righe_grezze AS prima,
       f.righe_pulite AS dopo
  FROM fonti f
  JOIN qualita.regola r ON r.codice LIKE f.prefisso_regole || '%'
  LEFT JOIN qualita.conteggio_regola c ON c.fonte = f.fonte AND c.codice_regola = r.codice
  LEFT JOIN voci v ON v.fonte = f.fonte AND v.codice_regola = r.codice;
COMMENT ON VIEW qualita.rapporto IS 'Il rapporto di qualità per fonte e regola: righe viste, corrette e in quarantena (contatori degli adattatori, qualita.conteggio_regola), voci di quarantena per stato (da gestire, corrette dall''ufficio, escluse), e il prima (righe grezze) e dopo (righe pulite) della fonte. `contata` falso: l''adattatore non scrive il contatore di quella regola. `descrizione` è la condizione della regola senza il trattamento. M2 - T16.';

GRANT SELECT ON qualita.riepilogo_fonti, qualita.rapporto TO ruolo_api;

-- 3. I rinnovi: per ogni coppia di edizioni consecutive già concluse, ogni espositore con un contratto firmato in
--    almeno una delle due. «tornato»: contratto in tutte e due; «perso»: solo nella precedente, con il valore del
--    contratto; «nuovo»: solo nella seconda, con il valore del contratto. L'espositore dei contratti 2024 viene
--    dall'aggancio di M2 - T8 (commerciale.aggancio_contratto_2024) quando il contratto non ce l'ha: un contratto senza
--    espositore resta fra i persi. `rinnovo_coerente` confronta lo stato con il `rinnovo` dichiarato sul contratto della
--    seconda edizione (verificato dal cliente il 5/11: `rinnovo` = «ha già esposto nell'edizione precedente»).
--    Solo edizioni concluse: durante le vendite «perso» vorrebbe dire «non ancora rinnovato».
CREATE VIEW kpi.rinnovi AS
WITH contratti AS (
    SELECT c.edizione, coalesce(c.id_espositore, a.id_espositore) AS id_espositore, c.id_contratto, c.imponibile_eur, c.rinnovo
      FROM commerciale.contratto c
      LEFT JOIN commerciale.aggancio_contratto_2024 a USING (id_contratto)
     WHERE c.stato = 'firmato'
), coppie AS (
    SELECT e.anno AS edizione, p.anno AS edizione_precedente
      FROM pulito.edizione e
      JOIN pulito.edizione p ON p.anno = e.anno - 1
     WHERE e.ultimo_giorno < current_date
), prima AS (
    SELECT k.edizione, x.id_espositore, x.id_contratto, x.imponibile_eur
      FROM coppie k JOIN contratti x ON x.edizione = k.edizione_precedente
), dopo AS (
    SELECT k.edizione, x.id_espositore, x.id_contratto, x.imponibile_eur, x.rinnovo
      FROM coppie k JOIN contratti x ON x.edizione = k.edizione
)
SELECT coalesce(d.edizione, p.edizione) AS edizione,
       coalesce(d.edizione, p.edizione) - 1 AS edizione_precedente,
       coalesce(d.id_espositore, p.id_espositore) AS id_espositore,
       CASE WHEN p.id_contratto IS NOT NULL AND d.id_contratto IS NOT NULL THEN 'tornato'
            WHEN d.id_contratto IS NULL THEN 'perso'
            ELSE 'nuovo' END AS stato,
       p.id_contratto AS contratto_precedente,
       p.imponibile_eur AS valore_precedente_eur,
       d.id_contratto AS contratto,
       d.imponibile_eur AS valore_eur,
       d.rinnovo AS rinnovo_dichiarato,
       d.id_contratto IS NULL OR d.rinnovo = (p.id_contratto IS NOT NULL) AS rinnovo_coerente
  FROM prima p
  FULL JOIN dopo d ON d.edizione = p.edizione AND d.id_espositore = p.id_espositore;
COMMENT ON VIEW kpi.rinnovi IS 'Rinnovi fra due edizioni consecutive già concluse, una riga per espositore: `tornato` (contratto firmato in tutte e due), `perso` (solo nella precedente; il valore è `valore_precedente_eur`), `nuovo` (solo nella seconda; il valore è `valore_eur`). Valori: imponibile del contratto. L''espositore dei contratti 2024 viene dall''aggancio di M2 - T8. `rinnovo_coerente` falso: il `rinnovo` dichiarato sul contratto non corrisponde allo stato. Per il 2025: tornati 70 su 88, persi 18 per 131.210 €, nuovi 40 per 195.684,45 €. M2 - T16, docs/lavoro-svolto/M2/vista-rinnovi.md.';
