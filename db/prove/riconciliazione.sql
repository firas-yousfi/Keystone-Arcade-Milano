-- Riconciliazione KPI ARCADE Milano
-- Sola lettura: confronta i valori delle viste KPI aggiornate.
-- Da eseguire solo dopo il via libera del team alle prove.

WITH valori AS (
    SELECT
        'Visitatori unici'::text AS kpi,
        edizione,
        visitatori_unici::numeric AS valore,
        'persone'::text AS unita,
        NULL::text AS dettaglio
    FROM kpi.visitatori_unici

    UNION ALL

    SELECT
        'Presenze'::text,
        edizione,
        sum(presenze)::numeric,
        'passaggi validi'::text,
        NULL::text
    FROM kpi.presenze_giornaliere
    GROUP BY edizione

    UNION ALL

    SELECT
        'Saturazione'::text,
        edizione,
        saturazione::numeric,
        'frazione (0-1)'::text,
        'Solo contratti firmati'::text
    FROM kpi.saturazione
    WHERE codice_padiglione = 'TUTTI'

    UNION ALL

    SELECT
        'Ricavo per m²'::text,
        edizione,
        ricavo_per_mq::numeric,
        'euro/m²'::text,
        'Area e maggiorazioni, dopo sconto'::text
    FROM kpi.ricavo_per_mq
    WHERE codice_padiglione = 'TUTTI'

    UNION ALL

    SELECT
        'Picco presenze stimate'::text,
        edizione,
        valore::numeric,
        'persone'::text,
        concat('Giorno: ', giorno, '; istante: ', istante)::text
    FROM kpi.picco_presenza
    WHERE origine = 'reale'
      AND ambito = 'edizione'
      AND codice_padiglione = 'TUTTI'
      AND misura = 'presenze_stimate'

    UNION ALL

    SELECT
        'Visite agli stand'::text,
        edizione,
        visite::numeric,
        'scansioni'::text,
        NULL::text
    FROM kpi.costo_per_contatto
    WHERE codice_stand = 'TUTTI'

    UNION ALL

    SELECT
        'Contatti'::text,
        edizione,
        contatti::numeric,
        'contatti'::text,
        'Uno per indirizzo e per espositore'::text
    FROM kpi.costo_per_contatto
    WHERE codice_stand = 'TUTTI'

    UNION ALL

    SELECT
        'Costo per visita'::text,
        edizione,
        costo_per_visita::numeric,
        'euro'::text,
        NULL::text
    FROM kpi.costo_per_contatto
    WHERE codice_stand = 'TUTTI'

    UNION ALL

    SELECT
        'Costo per contatto'::text,
        edizione,
        costo_per_contatto::numeric,
        'euro'::text,
        NULL::text
    FROM kpi.costo_per_contatto
    WHERE codice_stand = 'TUTTI'
)
SELECT kpi, edizione, valore, unita, dettaglio
FROM valori
ORDER BY edizione, kpi;
