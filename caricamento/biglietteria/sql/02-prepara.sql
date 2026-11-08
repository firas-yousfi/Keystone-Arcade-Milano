-- 02-prepara.sql
-- Legge le righe del grezzo di un file e le mette in una tabella di lavoro (che sparisce alla fine della
-- transazione) con i valori già convertiti. Qui non si decide niente: ogni conversione dà NULL se il valore
-- non si legge, e sono le regole (03-regole.sql) a dire cosa fare della riga.
-- Il file e l'anno arrivano da `set_config` (arcade.file, arcade.anno): niente testo incollato nelle query.

-- Le funzioni di lettura non lanciano errori: un valore illeggibile diventa NULL.
CREATE OR REPLACE FUNCTION pg_temp.leggi_data(t text) RETURNS date LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{2}/[0-9]{2}/[0-9]{4}$' THEN RETURN NULL; END IF;
    RETURN make_date(substr(t, 7, 4)::int, substr(t, 4, 2)::int, substr(t, 1, 2)::int);
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

-- `gg/mm/aaaa hh:mm` in ora italiana (Europe/Rome) diventa un istante. A dicembre l'ora è sempre quella
-- solare; la prova controlla che nessun acquisto cada nell'ora ambigua del cambio d'ora.
CREATE OR REPLACE FUNCTION pg_temp.leggi_istante(t text) RETURNS timestamptz LANGUAGE plpgsql AS $f$
BEGIN
    IF t !~ '^[0-9]{2}/[0-9]{2}/[0-9]{4} [0-9]{2}:[0-9]{2}$' THEN RETURN NULL; END IF;
    RETURN make_timestamp(substr(t, 7, 4)::int, substr(t, 4, 2)::int, substr(t, 1, 2)::int,
                          substr(t, 12, 2)::int, substr(t, 15, 2)::int, 0) AT TIME ZONE 'Europe/Rome';
EXCEPTION WHEN OTHERS THEN
    RETURN NULL;
END $f$;

-- `20,00` diventa 20.00. Al massimo due decimali: con tre il numero perderebbe un pezzo.
CREATE OR REPLACE FUNCTION pg_temp.leggi_prezzo(t text) RETURNS numeric LANGUAGE sql AS $f$
    SELECT CASE WHEN t ~ '^[0-9]{1,10}(,[0-9]{1,2})?$' THEN replace(t, ',', '.')::numeric(12,2) END
$f$;

CREATE TEMP TABLE t_riga ON COMMIT DROP AS
SELECT
    g.numero_riga, g.id_ordine, g.id_biglietto, g.data_acquisto, g.canale, g.tipo_biglietto,
    g.giorno_valido, g.prezzo, g.persone, g.fascia_eta_titolare AS fascia, g.provincia, g.codice_sconto,
    -- il tipo: il nome 2025 o il nome 2024 (Q-BIG-01)
    t.codice AS codice_tipo, t.persone AS persone_tipo, t.validita, t.titolare_adulto,
    (g.tipo_biglietto = t.nome_2024) AS tipo_con_nome_2024,
    -- le conversioni (Q-BIG-11, Q-BIG-12, Q-BIG-13)
    pg_temp.leggi_istante(g.data_acquisto) AS istante,
    pg_temp.leggi_data(g.giorno_valido) AS giorno,
    pg_temp.leggi_prezzo(g.prezzo) AS prezzo_eur,
    CASE WHEN g.persone ~ '^[1-9][0-9]{0,3}$' THEN g.persone::smallint END AS persone_n,
    -- la provincia: vuota resta vuota, una sigla conosciuta resta com'è, un nome diventa la sigla (Q-BIG-07)
    CASE WHEN g.provincia = '' THEN NULL
         WHEN g.provincia ~ '^[A-Z]{2}$' AND EXISTS (SELECT 1 FROM t_province p WHERE p.sigla = g.provincia) THEN g.provincia
         ELSE (SELECT p.sigla FROM t_province p WHERE p.nome = upper(g.provincia))
    END AS sigla,
    -- la riga com'era nel file, per la quarantena
    concat_ws(';', g.id_ordine, g.id_biglietto, g.data_acquisto, g.canale, g.tipo_biglietto, g.giorno_valido,
              g.prezzo, g.persone, g.fascia_eta_titolare, g.provincia, g.codice_sconto) AS contenuto,
    -- Q-BIG-18: la riga ha almeno un carattere che non è ASCII (letto bene come UTF-8)
    (concat_ws(';', g.id_ordine, g.id_biglietto, g.data_acquisto, g.canale, g.tipo_biglietto, g.giorno_valido,
               g.prezzo, g.persone, g.fascia_eta_titolare, g.provincia, g.codice_sconto) ~ '[^\x01-\x7F]') AS con_non_ascii
FROM grezzo.biglietteria g
LEFT JOIN pulito.tipo_biglietto t ON g.tipo_biglietto IN (t.nome_2024, t.nome)
WHERE g.file_origine = current_setting('arcade.file');

ALTER TABLE t_riga ADD PRIMARY KEY (numero_riga);
ANALYZE t_riga;

-- Una riga per ogni regola che la riguarda: quale regola, se ha corretto qualcosa, se l'ha mandata in
-- quarantena e con quale motivo. Lo riempie 03-regole.sql.
CREATE TEMP TABLE t_esito (
    numero_riga integer NOT NULL,
    codice_regola text NOT NULL,
    corretta boolean NOT NULL,
    in_quarantena boolean NOT NULL,
    motivo text,
    PRIMARY KEY (numero_riga, codice_regola)
) ON COMMIT DROP;
