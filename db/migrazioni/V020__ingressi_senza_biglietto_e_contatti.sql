-- V020__ingressi_senza_biglietto_e_contatti.sql
-- Risposte del cliente del 26/11 (docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md), approvate da
-- Firas Yousfi anche se schema e KPI sono congelati. V001–V019 non si riscrivono.
--
-- 1. Contatti (domanda 3): ogni indirizzo si conta una volta per espositore, non una volta in tutta la fiera.
-- 2. Ingressi (domanda 7): un passaggio valido al varco conta subito, anche se il biglietto non è ancora in elenco.
-- 3. Capienze (domanda 1): sono quelle ufficiali.
-- Va applicata anche sul database di Azure.

-- ------------------------------------------------------------------ 1. Contatti

INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
('Q-CON-05', '`email`, `id_espositore`', 'stessa `email` (senza differenze di maiuscole) in più righe utilizzabili dello stesso `id_espositore` — Trattamento: il primo contatto in ordine di tempo vale, gli altri vanno in quarantena. Presso espositori diversi valgono tutti (risposta del cliente del 26/11)', 'quarantena', 'Stesso indirizzo già contato per questo espositore', 'ASSUNZIONE', NULL);

UPDATE qualita.regola SET
    condizione = 'stessa `email` (senza differenze di maiuscole) in più righe — Trattamento: è la stessa persona con più contatti. Presso espositori diversi ogni riga resta un contatto (presso lo stesso espositore: Q-CON-05); il primo in ordine di tempo ha `primo_contatto_in_fiera` = sì, gli altri no — Non va in quarantena'
 WHERE codice = 'Q-CON-04';

COMMENT ON TABLE pulito.contatto IS 'I contatti utilizzabili raccolti agli stand: consenso `SI`, fascia diversa da 14–17 e un solo contatto per indirizzo e per espositore (Q-CON-02, Q-CON-03, Q-CON-05; le altre righe sono in quarantena). Senza e-mail e senza impronta dell''e-mail. Il costo per contatto, per stand e per la fiera, conta le righe; `primo_contatto_in_fiera` dice le persone diverse, solo come informazione.';

-- Cambia solo la riga TUTTI: `contatti` conta i contatti (uno per indirizzo e per espositore) e non più le persone
-- diverse. Colonne, nomi e ordine sono quelli di V015.
CREATE OR REPLACE VIEW kpi.costo_per_contatto AS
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
), della_fiera AS (
    SELECT edizione, count(*) AS contatti FROM pulito.contatto GROUP BY edizione
), totale AS (
    SELECT p.edizione, 'TUTTI'::text AS codice_stand, 'TUTTI'::text AS codice_padiglione,
           NULL::text AS id_contratto, NULL::text AS id_espositore,
           sum(p.importo_eur) FILTER (WHERE p.visite IS NOT NULL) AS importo_eur,
           sum(p.visite)::integer AS visite,
           coalesce(max(f.contatti), 0)::integer AS contatti
    FROM per_stand AS p
    LEFT JOIN della_fiera AS f ON f.edizione = p.edizione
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
COMMENT ON VIEW kpi.costo_per_contatto IS 'Costo per contatto e costo per visita, per stand e per fiera (scheda 3 di docs/lavoro-svolto/M1/schede-kpi.md, con le decisioni del 5/11 e del 16/11 e la risposta del cliente del 26/11): il costo è l''imponibile del contratto firmato (`importo_eur`); un contatto è una riga di `pulito.contatto` (lead con consenso, non minorenne, uno per indirizzo e per espositore); una visita è una scansione di `pulito.visita_oraria`, senza la riga in quarantena. Gli stand venduti senza visite hanno `dati` = «nessun dato» e valori vuoti, mai zero; `dati` = «nessun contatto» se ci sono visite ma nessun contatto. `codice_stand` = TUTTI è la fiera: l''imponibile dei soli stand con dati diviso le visite e diviso i contatti: chi ha lasciato l''indirizzo a due espositori vale due. Solo le edizioni con visite reali o contatti. Legge il pulito (M2 - T13, V020).';

-- ------------------------------------------------------------------ 2. Ingressi

-- Il codice letto resta; non deve più per forza essere un biglietto già in elenco.
ALTER TABLE pulito.ingresso DROP CONSTRAINT fk_ingresso_biglietto;
COMMENT ON TABLE pulito.ingresso IS 'Una riga per ogni lettura ai varchi, nel formato unico, sia dai due file sia dall''API. Le letture rifiutate restano qui con `accettato` falso: sono tentativi respinti, non ingressi (Q-TOR-05). Un codice che non è in biglietteria va in quarantena (Q-TOR-06), tranne se arriva dall''API ed è accettato dal varco: allora conta subito e il biglietto si completa con il file di fine giornata; se nel file non c''è, la lettura si segnala (Q-ING-01) e continua a contare (risposta del cliente del 26/11).';
COMMENT ON COLUMN pulito.ingresso.codice_biglietto IS 'Codice letto al varco. Il biglietto è quello con questo codice nell''edizione dell''anno di `giorno`, se è già in elenco';

INSERT INTO qualita.regola (codice, fonte, condizione, trattamento, motivo, stato, domanda) VALUES
('Q-ING-01', 'letture dei varchi (`POST /api/ingressi`) e file della biglietteria', 'lettura accettata e reale il cui `codice_biglietto` non è nel file della biglietteria dell''edizione, controllata dopo aver caricato il file — Trattamento: si segnala nella coda delle anomalie; la lettura continua a contare (risposta del cliente del 26/11)', 'regola_segnala', NULL, 'ASSUNZIONE', NULL);

-- Le quattro viste delle presenze non passano più dal biglietto: l'edizione è l'anno del giorno della lettura, che è
-- la regola già usata per cercare il biglietto. Colonne, nomi e ordine sono quelli di V015 e V019.
CREATE OR REPLACE VIEW kpi.presenze_giornaliere AS
SELECT extract(year FROM i.giorno)::smallint AS edizione,
       i.giorno,
       i.codice_padiglione,
       sum(i.persone_contate)::integer AS presenze
FROM pulito.ingresso AS i
WHERE i.origine = 'reale'
GROUP BY 1, i.giorno, i.codice_padiglione;

CREATE OR REPLACE VIEW kpi.visitatori_unici AS
WITH biglietti AS (
    SELECT o.edizione, b.id_biglietto, b.persone
    FROM pulito.biglietto AS b
    JOIN pulito.ordine AS o ON o.id_ordine = b.id_ordine
), entrati AS (
    SELECT DISTINCT extract(year FROM giorno)::smallint AS edizione, codice_biglietto
    FROM pulito.ingresso
    WHERE accettato AND origine = 'reale'
)
SELECT g.edizione,
       count(*)::integer AS biglietti_venduti,
       sum(g.persone)::integer AS persone_con_biglietto,
       count(e.codice_biglietto)::integer AS biglietti_entrati,
       coalesce(sum(g.persone) FILTER (WHERE e.codice_biglietto IS NOT NULL), 0)::integer AS visitatori_unici
FROM biglietti AS g
LEFT JOIN entrati AS e ON e.codice_biglietto = g.id_biglietto AND e.edizione = g.edizione
GROUP BY g.edizione;

CREATE OR REPLACE VIEW kpi.presenze_stimate AS
WITH par AS (
    SELECT permanenza_minuti * interval '1 minute' AS permanenza, chiusura FROM kpi.parametro
), arrivi AS (
    SELECT extract(year FROM i.giorno)::smallint AS edizione, i.origine, i.giorno, i.codice_padiglione,
           timestamp 'epoch' + ceil(extract(epoch FROM i.istante AT TIME ZONE 'Europe/Rome') / 300) * 300 * interval '1 second' AS passo,
           sum(i.persone_contate) AS persone
    FROM pulito.ingresso AS i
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

CREATE OR REPLACE VIEW kpi.picco_presenza AS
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
    SELECT extract(year FROM i.giorno)::smallint AS edizione, i.origine, i.giorno, i.codice_padiglione,
           date_trunc('hour', i.istante AT TIME ZONE 'Europe/Rome') AS ora_locale,
           sum(i.persone_contate)::integer AS entrati
    FROM pulito.ingresso AS i
    GROUP BY 1, 2, 3, 4, 5
    UNION ALL
    SELECT extract(year FROM i.giorno)::smallint, i.origine, i.giorno, 'TUTTI',
           date_trunc('hour', i.istante AT TIME ZONE 'Europe/Rome'),
           sum(i.persone_contate)::integer
    FROM pulito.ingresso AS i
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

-- ------------------------------------------------------------------ 3. Capienze

COMMENT ON COLUMN pulito.padiglione.capienza IS 'Persone ammesse insieme nel padiglione. Valori ufficiali confermati dal cliente il 26/11/2026 (P1 14.000, P2 4.200, P3 2.300); si cambiano con un aggiornamento dei dati, senza toccare lo schema';
