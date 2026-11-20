-- V015__viste_kpi_2.sql
-- Aggiunta allo schema v1 (M2 - T13). Richiede il sì di Firas: dopo il congelamento lo schema cambia solo con una
-- migrazione nuova (docs/decisioni/2026-11-06-congelamento-schema-v1.md). V001–V014 non si riscrivono.
--
-- Il numero: V012 e V013 ci sono già (contatti 2025 di M2 - T12, rapporto di qualità di M2 - T16) e V014 è il ricavo in
-- euro di M2 - T11 (PR #181).
--
-- La seconda parte delle viste dello schema `kpi`: la permanenza e la chiusura come parametri, le presenze stimate,
-- il picco e il costo per contatto. Le definizioni sono quelle di docs/decisioni/2026-11-04-definizioni-dei-kpi.md,
-- di docs/decisioni/2026-11-08-presenze-permanenza-capienze.md (permanenza 4 ore regolabile, chiusura alle 19:00) e di
-- docs/decisioni/2026-11-16-contatti-2025.md (contatto = una riga di `pulito.contatto`). Le viste leggono solo il
-- pulito. I permessi: `ruolo_analisi` e `ruolo_api` leggono lo schema `kpi` per i privilegi di default di V007.

-- 1. I parametri: una sola riga, cambia con un aggiornamento dei dati e mai con il codice.
CREATE TABLE kpi.parametro (
    id boolean NOT NULL DEFAULT true,
    permanenza_minuti integer NOT NULL DEFAULT 240,
    chiusura time NOT NULL DEFAULT '19:00',
    CONSTRAINT pk_parametro PRIMARY KEY (id),
    CONSTRAINT ck_parametro_una_riga CHECK (id),
    CONSTRAINT ck_parametro_permanenza CHECK (permanenza_minuti BETWEEN 120 AND 300 AND permanenza_minuti % 5 = 0)
);
COMMENT ON TABLE kpi.parametro IS 'I parametri delle presenze stimate, una riga sola (M2 - T13, decisione di M2 - T5 dell''8/11). Si cambiano con un UPDATE: le viste ne tengono conto da subito.';
COMMENT ON COLUMN kpi.parametro.id IS 'Sempre vero: tiene la tabella a una riga sola';
COMMENT ON COLUMN kpi.parametro.permanenza_minuti IS 'Quanto resta dentro una persona dopo l''ingresso, in minuti. ASSUNZIONE: 240 (4 ore), regolabile da 120 a 300 a passi di 5 (i varchi registrano solo ingressi, nessun dato sulla permanenza vera)';
COMMENT ON COLUMN kpi.parametro.chiusura IS 'Ora locale di chiusura, la stessa per tutti i giorni: dalla chiusura in poi le presenze stimate di quel giorno sono zero. ASSUNZIONE: 19:00, l''orario degli stand (risposta C3 del cliente)';
INSERT INTO kpi.parametro DEFAULT VALUES;

-- 2. Le presenze stimate: ogni lettura valida è una persona, presente da quando entra per la durata della permanenza,
--    nel padiglione del varco d'ingresso. Un istante ogni 5 minuti, ora locale, dall'ora piena prima della prima
--    lettura del giorno fino alla chiusura. La finestra è (istante − permanenza, istante]: una lettura conta
--    dall'istante in cui avviene e smette di contare quando passa la permanenza (alla fine della finestra non conta).
--    Per essere esatta a passi di 5 minuti, ogni lettura è portata al primo multiplo di 5 minuti non prima di lei.
CREATE VIEW kpi.presenze_stimate AS
WITH par AS (
    SELECT permanenza_minuti * interval '1 minute' AS permanenza, chiusura FROM kpi.parametro
), arrivi AS (
    SELECT o.edizione, i.origine, i.giorno, i.codice_padiglione,
           timestamp 'epoch' + ceil(extract(epoch FROM i.istante AT TIME ZONE 'Europe/Rome') / 300) * 300 * interval '1 second' AS passo,
           sum(i.persone_contate) AS persone
    FROM pulito.ingresso AS i
    JOIN pulito.biglietto AS b ON b.id_biglietto = i.codice_biglietto
    JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
    WHERE i.persone_contate > 0
    GROUP BY 1, 2, 3, 4, 5
), padiglioni AS (
    SELECT DISTINCT edizione, origine, codice_padiglione FROM arrivi
), giorni AS (
    SELECT edizione, origine, giorno, min(passo) AS primo FROM arrivi GROUP BY 1, 2, 3
), griglia AS (
    SELECT g.edizione, g.origine, g.giorno, p.codice_padiglione, t.istante_locale, par.permanenza, par.chiusura
    FROM giorni AS g
    CROSS JOIN par
    JOIN padiglioni AS p ON p.edizione = g.edizione AND p.origine = g.origine
    CROSS JOIN LATERAL generate_series(date_trunc('hour', g.primo), g.giorno + par.chiusura, interval '5 minutes') AS t(istante_locale)
)
SELECT g.edizione,
       g.origine,
       g.giorno,
       g.istante_locale::time AS ora,
       (g.istante_locale AT TIME ZONE 'Europe/Rome') AS istante,
       g.codice_padiglione,
       CASE WHEN g.istante_locale >= g.giorno + g.chiusura THEN 0
            ELSE coalesce(a.persone, 0)::integer END AS presenze
FROM griglia AS g
LEFT JOIN LATERAL (
    SELECT sum(r.persone) AS persone
    FROM arrivi AS r
    WHERE r.edizione = g.edizione AND r.origine = g.origine AND r.giorno = g.giorno
      AND r.codice_padiglione = g.codice_padiglione
      AND r.passo > g.istante_locale - g.permanenza AND r.passo <= g.istante_locale
) AS a ON true;
COMMENT ON VIEW kpi.presenze_stimate IS 'Presenze stimate per edizione, giorno, istante di 5 minuti e padiglione del varco d''ingresso (scheda 2 di docs/lavoro-svolto/M1/schede-kpi.md, decisione di M2 - T5 dell''8/11): ogni lettura valida è una persona, presente da quando entra per `kpi.parametro.permanenza_minuti`. Finestra (istante − permanenza, istante]; `ora` e `istante` sono lo stesso momento, in ora locale (`ora`) e con fuso (`istante`). Dalla chiusura (`kpi.parametro.chiusura`) in poi sono zero e una lettura conta solo nel giorno in cui avviene. `origine` tiene separati i dati reali e quelli del simulatore. Per ogni padiglione con almeno una lettura nell''edizione. È una stima: i varchi registrano solo ingressi. Legge il pulito (M2 - T13).';

-- 3. Il picco: il massimo delle presenze stimate e il massimo di persone entrate in un'ora.
--    ambito 'giorno': il picco di ogni giorno; 'edizione': il giorno migliore dell'edizione (a parità, il primo).
--    codice_padiglione = 'TUTTI': il picco del totale dei padiglioni nello stesso istante, non la somma dei picchi.
--    Persone entrate in un'ora: l'ora piena dell'orologio (10:00 = dalle 10:00 alle 10:59), ora locale.
CREATE VIEW kpi.picco_presenza AS
WITH tutti AS (
    SELECT edizione, origine, giorno, istante, codice_padiglione, presenze FROM kpi.presenze_stimate
    UNION ALL
    SELECT edizione, origine, giorno, istante, 'TUTTI', sum(presenze)::integer
    FROM kpi.presenze_stimate GROUP BY edizione, origine, giorno, istante
), picco_stimate AS (
    SELECT DISTINCT ON (edizione, origine, giorno, codice_padiglione)
           edizione, origine, giorno, codice_padiglione, presenze AS valore, istante
    FROM tutti
    ORDER BY edizione, origine, giorno, codice_padiglione, presenze DESC, istante
), ore AS (
    SELECT o.edizione, i.origine, i.giorno, i.codice_padiglione,
           date_trunc('hour', i.istante AT TIME ZONE 'Europe/Rome') AS ora_locale,
           sum(i.persone_contate)::integer AS entrati
    FROM pulito.ingresso AS i
    JOIN pulito.biglietto AS b ON b.id_biglietto = i.codice_biglietto
    JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
    GROUP BY 1, 2, 3, 4, 5
    UNION ALL
    SELECT o.edizione, i.origine, i.giorno, 'TUTTI',
           date_trunc('hour', i.istante AT TIME ZONE 'Europe/Rome'),
           sum(i.persone_contate)::integer
    FROM pulito.ingresso AS i
    JOIN pulito.biglietto AS b ON b.id_biglietto = i.codice_biglietto
    JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
    GROUP BY 1, 2, 3, 5
), picco_ore AS (
    SELECT DISTINCT ON (edizione, origine, giorno, codice_padiglione)
           edizione, origine, giorno, codice_padiglione, entrati AS valore, ora_locale AT TIME ZONE 'Europe/Rome' AS istante
    FROM ore
    ORDER BY edizione, origine, giorno, codice_padiglione, entrati DESC, ora_locale
), per_giorno AS (
    SELECT edizione, origine, giorno, codice_padiglione, 'presenze_stimate' AS misura, valore, istante FROM picco_stimate
    UNION ALL
    SELECT edizione, origine, giorno, codice_padiglione, 'entrati_in_un_ora', valore, istante FROM picco_ore
), per_edizione AS (
    SELECT DISTINCT ON (edizione, origine, codice_padiglione, misura)
           edizione, origine, giorno, codice_padiglione, misura, valore, istante
    FROM per_giorno
    ORDER BY edizione, origine, codice_padiglione, misura, valore DESC, giorno
)
SELECT edizione, origine, 'giorno'::text AS ambito, giorno, codice_padiglione, misura, valore, istante FROM per_giorno
UNION ALL
SELECT edizione, origine, 'edizione', giorno, codice_padiglione, misura, valore, istante FROM per_edizione;
COMMENT ON VIEW kpi.picco_presenza IS 'Il picco di presenze stimate (`misura` = presenze_stimate, con la permanenza di `kpi.parametro`, istante di 5 minuti) e il massimo di persone entrate in un''ora (`misura` = entrati_in_un_ora: ogni lettura valida è una persona, ora piena dell''orologio, `istante` = inizio dell''ora). `ambito` = giorno: il picco di ogni giorno; `ambito` = edizione: il giorno migliore dell''edizione, con `giorno` e `istante`. `codice_padiglione` = TUTTI è il picco del totale dei padiglioni nello stesso istante. A parità di valore vale il primo istante. Legge il pulito (M2 - T13).';

-- 4. Il costo per contatto, per stand, e il totale della fiera.
--    Solo le edizioni che hanno visite reali o contatti: nel 2024 gli scanner non c'erano, e un'edizione non ancora
--    cominciata non ha dati per nessuno (come `kpi.stand_senza_dati`). Gli stand venduti senza visite hanno «nessun dato»
--    e valori vuoti, mai zero. Il costo è l'imponibile del contratto firmato.
--    Riga TUTTI: l'imponibile dei soli stand con dati diviso le visite e diviso le persone diverse (primo contatto in
--    fiera), come nella decisione del 16/11; in `contatti` ci sono le persone diverse, non le righe.
CREATE VIEW kpi.costo_per_contatto AS
WITH edizioni AS (
    SELECT DISTINCT edizione FROM pulito.visita_oraria WHERE origine = 'reale'
    UNION
    SELECT DISTINCT edizione FROM pulito.contatto
), stand AS (
    SELECT c.edizione, c.codice_stand, s.codice_padiglione, c.id_contratto, c.id_espositore, c.imponibile_eur
    FROM commerciale.contratto AS c
    JOIN commerciale.stand AS s ON s.codice_stand = c.codice_stand
    WHERE c.stato = 'firmato' AND c.edizione IN (SELECT edizione FROM edizioni)
), visite AS (
    SELECT edizione, codice_stand, sum(scansioni) AS visite
    FROM pulito.visita_oraria WHERE origine = 'reale' GROUP BY edizione, codice_stand
), contatti AS (
    SELECT edizione, codice_stand, count(*) AS contatti
    FROM pulito.contatto GROUP BY edizione, codice_stand
), per_stand AS (
    SELECT s.edizione, s.codice_stand, s.codice_padiglione, s.id_contratto, s.id_espositore,
           s.imponibile_eur AS importo_eur,
           v.visite,
           CASE WHEN v.visite IS NULL THEN NULL ELSE coalesce(k.contatti, 0) END AS contatti
    FROM stand AS s
    LEFT JOIN visite AS v ON v.edizione = s.edizione AND v.codice_stand = s.codice_stand
    LEFT JOIN contatti AS k ON k.edizione = s.edizione AND k.codice_stand = s.codice_stand
), persone AS (
    SELECT edizione, count(*) FILTER (WHERE primo_contatto_in_fiera) AS persone FROM pulito.contatto GROUP BY edizione
), totale AS (
    SELECT p.edizione, 'TUTTI'::text AS codice_stand, 'TUTTI'::text AS codice_padiglione,
           NULL::text AS id_contratto, NULL::text AS id_espositore,
           sum(p.importo_eur) FILTER (WHERE p.visite IS NOT NULL) AS importo_eur,
           sum(p.visite)::integer AS visite,
           coalesce(max(q.persone), 0)::integer AS contatti
    FROM per_stand AS p
    LEFT JOIN persone AS q ON q.edizione = p.edizione
    GROUP BY p.edizione
), tutto AS (
    SELECT edizione, codice_stand, codice_padiglione, id_contratto, id_espositore, importo_eur, visite::integer AS visite, contatti::integer AS contatti
    FROM per_stand
    UNION ALL
    SELECT * FROM totale
)
SELECT edizione, codice_stand, codice_padiglione, id_contratto, id_espositore,
       importo_eur,
       visite,
       contatti,
       CASE WHEN visite IS NULL THEN NULL ELSE round(importo_eur / visite, 2) END AS costo_per_visita,
       CASE WHEN contatti IS NULL OR contatti = 0 THEN NULL ELSE round(importo_eur / contatti, 2) END AS costo_per_contatto,
       CASE WHEN visite IS NULL THEN 'nessun dato'
            WHEN contatti = 0 THEN 'nessun contatto'
            ELSE 'ok' END AS dati
FROM tutto;
COMMENT ON VIEW kpi.costo_per_contatto IS 'Costo per contatto e costo per visita, per stand e per fiera (scheda 3 di docs/lavoro-svolto/M1/schede-kpi.md, con le decisioni del 5/11 e del 16/11): il costo è l''imponibile del contratto firmato (`importo_eur`); un contatto è una riga di `pulito.contatto` (lead con consenso e non minorenne); una visita è una scansione di `pulito.visita_oraria`, senza la riga in quarantena (la riga da 912 scansioni, il test del dispositivo). Gli stand venduti senza visite hanno `dati` = «nessun dato» e valori vuoti, mai zero; `dati` = «nessun contatto» se ci sono visite ma nessun contatto. `codice_stand` = TUTTI è la fiera: l''imponibile dei soli stand con dati diviso le visite e diviso le persone diverse (`contatti` conta le persone diverse, `primo_contatto_in_fiera`). Solo le edizioni con visite reali o contatti. Legge il pulito (M2 - T13).';
