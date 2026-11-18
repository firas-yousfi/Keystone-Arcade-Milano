-- 01-prepara.sql
-- Legge le righe del grezzo di un file e le mette in una tabella di lavoro (che sparisce alla fine della
-- transazione) con i valori convertiti: giorno, ora, scansioni come numero, e accanto lo stand del commerciale.
-- Qui non si decide niente: sono le regole (02-regole.sql) a dire cosa fare della riga.
-- Il file, l'anno e la fonte arrivano da `set_config` (arcade.file, arcade.anno, arcade.fonte).

-- `aaaa-mm-gg`, `hh:00`, un intero ≥ 0: NULL se il valore non si legge.
CREATE OR REPLACE FUNCTION pg_temp.leggi_giorno(t text) RETURNS date LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2}$' THEN RETURN NULL; END IF;
    RETURN t::date;
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

CREATE OR REPLACE FUNCTION pg_temp.leggi_ora(t text) RETURNS time LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{2}:00$' THEN RETURN NULL; END IF;
    RETURN t::time;
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

CREATE OR REPLACE FUNCTION pg_temp.leggi_intero(t text) RETURNS integer LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{1,9}$' THEN RETURN NULL; END IF;
    RETURN t::integer;
END $f$;

CREATE TEMP TABLE t_riga ON COMMIT DROP AS
WITH lette AS (
    SELECT g.numero_riga, g.codice_stand, pg_temp.leggi_giorno(g.data) AS data, pg_temp.leggi_ora(g.ora) AS ora,
           pg_temp.leggi_intero(g.scansioni) AS scansioni,
           concat_ws(',', g.codice_stand, g.data, g.ora, g.scansioni) AS contenuto
      FROM grezzo.visite_stand_2025 g
     WHERE g.file_origine = current_setting('arcade.file')
)
SELECT l.*,
       (l.codice_stand <> '' AND l.data IS NOT NULL AND l.ora IS NOT NULL AND l.scansioni IS NOT NULL) AS leggibile,
       coalesce(l.data BETWEEN e.primo_giorno AND e.ultimo_giorno, false) AS nell_edizione,
       count(*) OVER (PARTITION BY l.codice_stand, l.data, l.ora) > 1 AS doppia,
       -- Q-VIS-07: lo stand c'è nella planimetria ed è venduto nell'edizione (contratto firmato).
       EXISTS (SELECT 1 FROM commerciale.stand s WHERE s.codice_stand = l.codice_stand) AS stand_noto,
       EXISTS (SELECT 1 FROM commerciale.contratto c
                WHERE c.codice_stand = l.codice_stand AND c.edizione = e.anno AND c.stato = 'firmato') AS stand_venduto,
       -- Q-VIS-02: la media delle altre righe dello stesso stand nel file (NULL se lo stand ha una riga sola).
       (sum(l.scansioni) OVER (PARTITION BY l.codice_stand) - l.scansioni)::numeric
           / nullif(count(*) OVER (PARTITION BY l.codice_stand) - 1, 0) AS media_altre
  FROM lette l
  JOIN pulito.edizione e ON e.anno = current_setting('arcade.anno')::smallint;

CREATE UNIQUE INDEX ON t_riga (numero_riga);

-- Le regole scrivono qui: una riga per ogni riga del file a cui la regola si applica.
CREATE TEMP TABLE t_esito (
    numero_riga integer NOT NULL,
    codice_regola text NOT NULL,
    corretta boolean NOT NULL,
    in_quarantena boolean NOT NULL,
    motivo text,
    PRIMARY KEY (numero_riga, codice_regola)
) ON COMMIT DROP;
