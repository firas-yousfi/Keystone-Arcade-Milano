-- 01-prepara.sql
-- Legge le righe del grezzo (già senza e-mail) e le mette in una tabella di lavoro, che sparisce alla fine della
-- transazione, con l'istante convertito e accanto i tre sì/no che carica.mjs ha ricavato dall'e-mail in memoria
-- (`t_persona`). Qui non si decide niente: sono le regole (02-regole.sql) a dire cosa fare della riga.
-- Il file, l'anno e la fonte arrivano da `set_config` (arcade.file, arcade.anno, arcade.fonte).

-- `aaaa-mm-gg hh:mm` in ora italiana → istante, dal fuso Europe/Rome (senza un «+1» fisso). NULL se non si legge.
CREATE OR REPLACE FUNCTION pg_temp.leggi_ora_italiana(t text) RETURNS timestamptz LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}$' THEN RETURN NULL; END IF;
    RETURN t::timestamp AT TIME ZONE 'Europe/Rome';
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

CREATE TEMP TABLE t_riga ON COMMIT DROP AS
WITH lette AS (
    SELECT g.numero_riga, g.id_contatto, g.codice_stand, g.id_espositore, pg_temp.leggi_ora_italiana(g.istante) AS istante,
           g.fascia_eta, g.provincia, g.consenso_marketing, g.interesse, p.email_ripetuta, p.primo, p.doppione,
           -- La riga com'era nel file, senza l'e-mail: è quello che resta in quarantena.
           concat_ws(',', g.id_contatto, g.codice_stand, g.id_espositore, g.istante, g.fascia_eta, g.provincia,
                     g.consenso_marketing, g.interesse) AS contenuto
      FROM grezzo.contatti_2025 g
      JOIN t_persona p USING (numero_riga)
     WHERE g.file_origine = current_setting('arcade.file')
)
SELECT l.*,
       (l.id_contatto <> '' AND l.istante IS NOT NULL AND l.fascia_eta <> '') AS leggibile,
       coalesce((l.istante AT TIME ZONE 'Europe/Rome')::date BETWEEN e.primo_giorno AND e.ultimo_giorno, false) AS nell_edizione,
       count(*) OVER (PARTITION BY l.id_contatto) > 1 AS doppio,
       EXISTS (SELECT 1 FROM commerciale.stand s WHERE s.codice_stand = l.codice_stand) AS stand_noto,
       EXISTS (SELECT 1 FROM commerciale.espositore x WHERE x.id_espositore = l.id_espositore) AS espositore_noto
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
