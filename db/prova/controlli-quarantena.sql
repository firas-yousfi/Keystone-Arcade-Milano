-- controlli-quarantena.sql
-- I controlli di M2 - T10 sulle regole di qualità e sulla quarantena. Solo letture: non cambiano niente.
-- Si lanciano sul database di sviluppo dopo i caricamenti:
--   psql "$DATABASE_URL" -f db/prova/controlli-quarantena.sql
-- Cosa deve uscire è scritto sopra ogni controllo. La spiegazione è in docs/lavoro-svolto/M2/regole-e-quarantena.md.

\echo '1. Quarantena per fonte e stato (nessuna riga senza stato: la colonna è obbligatoria)'
SELECT fonte, stato, count(*) AS righe
FROM quarantena.riga_quarantena
GROUP BY 1, 2
ORDER BY 1, 2;

\echo '2. Righe in quarantena senza motivo: deve dire 0'
SELECT count(*) AS senza_motivo
FROM quarantena.riga_quarantena
WHERE motivo IS NULL OR btrim(motivo) = '';

\echo '3. Righe in quarantena senza proposta: sono da guardare, la proposta aiuta chi gestisce'
SELECT fonte, codice_regola, count(*) AS senza_proposta
FROM quarantena.riga_quarantena
WHERE proposta IS NULL OR btrim(proposta) = ''
GROUP BY 1, 2
ORDER BY 1, 2;

\echo '4. Regole nella tabella per gruppo: BIG, TOR, VIS, CON, COM (M1 - T4 ne ha 62; BIG ne ha 3 in più)'
SELECT substring(codice FROM 3 FOR 3) AS gruppo, count(*) AS regole
FROM qualita.regola
GROUP BY 1
ORDER BY 1;

\echo '5. Regole di quarantena o di esclusione senza motivo: deve dire 0 (lo vieta già un vincolo)'
SELECT count(*) AS senza_motivo
FROM qualita.regola
WHERE trattamento IN ('quarantena', 'esclusione') AND (motivo IS NULL OR btrim(motivo) = '');

\echo '6. Contatori e quarantena: per ogni fonte e regola, quante righe ha contato l''adattatore e quante ce ne sono. Le differenze vanno spiegate (una riga già gestita resta anche se il file non la fa più scattare)'
SELECT c.fonte, c.codice_regola, c.righe_in_quarantena AS contate,
       count(q.id) AS in_tabella
FROM qualita.conteggio_regola AS c
LEFT JOIN quarantena.riga_quarantena AS q ON q.fonte = c.fonte AND q.codice_regola = c.codice_regola
GROUP BY c.fonte, c.codice_regola, c.righe_in_quarantena
HAVING c.righe_in_quarantena <> count(q.id)
ORDER BY 1, 2;

\echo '7. Nessuna riga si perde: ogni riga del grezzo è nel pulito, in quarantena, o in tutti e due (le «segnalate»). `perse` deve dire 0 per ogni fonte'
-- Biglietteria: il collegamento col pulito è `id_biglietto`. Se lo stesso id compare in due edizioni il confronto
-- è più largo di una riga per riga: in quel caso `perse` può nascondere una riga, e va guardato a mano.
SELECT regexp_replace(g.file_origine, '\.csv$', '') AS fonte,
       count(*) AS righe_grezze,
       count(*) FILTER (WHERE p.si) AS nel_pulito,
       count(*) FILTER (WHERE q.si) AS in_quarantena,
       count(*) FILTER (WHERE NOT p.si AND NOT q.si) AS perse
FROM grezzo.biglietteria AS g
CROSS JOIN LATERAL (SELECT EXISTS (SELECT 1 FROM pulito.biglietto AS b WHERE b.id_biglietto = g.id_biglietto) AS si) AS p
CROSS JOIN LATERAL (SELECT EXISTS (
        SELECT 1 FROM quarantena.riga_quarantena AS x
        WHERE x.tabella_grezza = 'grezzo.biglietteria'
          AND x.fonte = regexp_replace(g.file_origine, '\.csv$', '')
          AND x.riga_grezza = g.numero_riga) AS si) AS q
GROUP BY 1
ORDER BY 1;

-- Tornelli: il collegamento è (`fonte`, `riga_grezza`) di `pulito.ingresso`.
SELECT t.fonte,
       count(*) AS righe_grezze,
       count(*) FILTER (WHERE p.si) AS nel_pulito,
       count(*) FILTER (WHERE q.si) AS in_quarantena,
       count(*) FILTER (WHERE NOT p.si AND NOT q.si) AS perse
FROM (SELECT 'tornelli_2024' AS fonte, numero_riga FROM grezzo.tornelli_2024
      UNION ALL
      SELECT 'tornelli_2025', numero_riga FROM grezzo.tornelli_2025) AS t
CROSS JOIN LATERAL (SELECT EXISTS (
        SELECT 1 FROM pulito.ingresso AS i WHERE i.fonte = t.fonte AND i.riga_grezza = t.numero_riga) AS si) AS p
CROSS JOIN LATERAL (SELECT EXISTS (
        SELECT 1 FROM quarantena.riga_quarantena AS x
        WHERE x.fonte = t.fonte AND x.riga_grezza = t.numero_riga) AS si) AS q
GROUP BY 1
ORDER BY 1;

-- Visite agli stand 2025: il collegamento è `numero_riga` di `pulito.visita_oraria`.
SELECT 'visite_stand_2025' AS fonte,
       count(*) AS righe_grezze,
       count(*) FILTER (WHERE p.si) AS nel_pulito,
       count(*) FILTER (WHERE q.si) AS in_quarantena,
       count(*) FILTER (WHERE NOT p.si AND NOT q.si) AS perse
FROM grezzo.visite_stand_2025 AS v
CROSS JOIN LATERAL (SELECT EXISTS (SELECT 1 FROM pulito.visita_oraria AS o WHERE o.numero_riga = v.numero_riga) AS si) AS p
CROSS JOIN LATERAL (SELECT EXISTS (
        SELECT 1 FROM quarantena.riga_quarantena AS x
        WHERE x.fonte = 'visite_stand_2025' AND x.riga_grezza = v.numero_riga) AS si) AS q;

\echo '8. La vista dell''ufficio: le righe da gestire'
SELECT fonte, codice_regola, count(*) AS righe
FROM quarantena.righe_da_gestire
GROUP BY 1, 2
ORDER BY 1, 2;
