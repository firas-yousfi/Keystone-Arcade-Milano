-- 02-prepara.sql
-- Legge le righe del grezzo di un file e le mette in una tabella di lavoro (che sparisce alla fine della
-- transazione) in un solo formato (Q-TOR-01): istante, giorno e ora in ora italiana, varco con il trattino,
-- esito accettato sì/no, e accanto il biglietto della biglietteria dello stesso anno, se c'è.
-- Qui non si decide niente: sono le regole (03-regole.sql) a dire cosa fare della riga.
-- Il file, l'anno e la fonte arrivano da `set_config` (arcade.file, arcade.anno, arcade.fonte).

-- 2024: `gg/mm/aaaa` e `hh:mm:ss` sono ora italiana. `AT TIME ZONE 'Europe/Rome'` li trasforma in un istante con il
-- fuso del database, senza un «+1» fisso. NULL se il valore non si legge.
CREATE OR REPLACE FUNCTION pg_temp.leggi_ora_italiana(d text, o text) RETURNS timestamptz LANGUAGE plpgsql AS $f$
BEGIN
    IF d !~ '^[0-9]{2}/[0-9]{2}/[0-9]{4}$' OR o !~ '^[0-9]{2}:[0-9]{2}:[0-9]{2}$' THEN RETURN NULL; END IF;
    RETURN make_timestamp(substr(d, 7, 4)::int, substr(d, 4, 2)::int, substr(d, 1, 2)::int,
                          substr(o, 1, 2)::int, substr(o, 4, 2)::int, substr(o, 7, 2)::int) AT TIME ZONE 'Europe/Rome';
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

-- 2025: `aaaa-mm-ggThh:mm:ssZ` è UTC (Q-TOR-04). Con la `Z` l'istante non dipende dal fuso della sessione.
CREATE OR REPLACE FUNCTION pg_temp.leggi_utc(t text) RETURNS timestamptz LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$' THEN RETURN NULL; END IF;
    RETURN t::timestamptz;
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

-- Le righe del file, nel formato del loro anno.
CREATE TEMP TABLE t_file ON COMMIT DROP AS
SELECT g.numero_riga, g.codice, g.varco AS varco_file, (g.esito = '1') AS accettato, g.esito IN ('1', '0') AS esito_letto,
       pg_temp.leggi_ora_italiana(g.data, g.ora) AS istante,
       concat_ws(';', g.data, g.ora, g.varco, g.codice, g.esito) AS contenuto
  FROM grezzo.tornelli_2024 g
 WHERE current_setting('arcade.fonte') = 'tornelli_2024' AND g.file_origine = current_setting('arcade.file')
UNION ALL
SELECT g.numero_riga, g.codice_biglietto, g.codice_varco, (g.esito = 'OK'), g.esito IN ('OK', 'KO'),
       pg_temp.leggi_utc(g.istante_utc),
       concat_ws(',', g.istante_utc, g.codice_biglietto, g.codice_varco, g.esito)
  FROM grezzo.tornelli_2025 g
 WHERE current_setting('arcade.fonte') = 'tornelli_2025' AND g.file_origine = current_setting('arcade.file');

-- Il formato unico, con il varco (Q-TOR-02: il nome del 2024 diventa il codice con il trattino) e il biglietto.
CREATE TEMP TABLE t_lettura ON COMMIT DROP AS
SELECT f.numero_riga, f.codice, f.varco_file, f.accettato, f.esito_letto, f.istante, f.contenuto,
       v.codice AS codice_varco, v.codice_padiglione,
       (f.istante AT TIME ZONE 'Europe/Rome')::date AS giorno,
       (f.istante AT TIME ZONE 'Europe/Rome')::time AS ora,
       b.id_biglietto IS NOT NULL AS biglietto_trovato,
       b.codice_tipo, b.giorno_valido, b.persone, o.data_acquisto
  FROM t_file f
  LEFT JOIN pulito.varco v
         ON (current_setting('arcade.fonte') = 'tornelli_2024' AND v.nome_2024 = f.varco_file)
         OR (current_setting('arcade.fonte') = 'tornelli_2025' AND v.codice = f.varco_file)
  LEFT JOIN pulito.biglietto b ON b.id_biglietto = f.codice
  LEFT JOIN pulito.ordine o ON o.id_ordine = b.id_ordine AND o.edizione = current_setting('arcade.anno')::smallint;

-- Un biglietto di un'altra edizione non vale: per questa edizione il codice è assente (Q-TOR-06).
UPDATE t_lettura SET biglietto_trovato = false, codice_tipo = NULL, giorno_valido = NULL, persone = NULL
 WHERE biglietto_trovato AND data_acquisto IS NULL;

ALTER TABLE t_lettura ADD PRIMARY KEY (numero_riga);
ANALYZE t_lettura;

-- Una riga che non si legge (data, ora, varco o esito fuori formato) non ha una regola di M1 che la tratti: il
-- caricamento si ferma e dice quale riga, invece di indovinare. Nei due file del cliente non ce n'è nessuna.
DO $$
DECLARE
    prima text;
    quante integer;
BEGIN
    SELECT count(*), (array_agg(numero_riga || ': ' || contenuto ORDER BY numero_riga))[1] INTO quante, prima
      FROM t_lettura WHERE istante IS NULL OR codice_varco IS NULL OR NOT esito_letto OR btrim(codice) = '';
    IF quante > 0 THEN
        RAISE EXCEPTION '% righe non si leggono (istante, varco, esito o codice fuori formato). Per esempio la riga %', quante, prima;
    END IF;
END $$;

-- Una riga per ogni regola che riguarda una lettura. Lo riempie 03-regole.sql.
CREATE TEMP TABLE t_esito (
    numero_riga integer NOT NULL,
    codice_regola text NOT NULL,
    corretta boolean NOT NULL,
    in_quarantena boolean NOT NULL,
    motivo text,
    PRIMARY KEY (numero_riga, codice_regola)
) ON COMMIT DROP;
