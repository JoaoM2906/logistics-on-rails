WITH params AS (
  SELECT
    'Container wagon (max 40'' HC)' AS p_type,
    1668                             AS p_gauge_width,
    'Medway - Operador Ferroviário de Mercadorias, S.A' AS p_operator
  FROM dual
)
SELECT
  w.id                 AS wagon_id,
  w.wagon_number,
  wt.name              AS wagon_type,
  g.width              AS gauge_mm,
  wm.model_name,
  c.name               AS operator_name
FROM wagon w
JOIN wagon_model wm ON wm.id = w.wagon_model_id
JOIN wagon_type  wt ON wt.id = wm.wagon_type_id
JOIN gauge       g  ON g.id  = wm.gauge_id
JOIN company     c  ON c.id  = w.operator_id
WHERE g.width       = (SELECT p_gauge_width FROM params)
  AND UPPER(c.name) = UPPER((SELECT p_operator FROM params))
  AND UPPER(wt.name) = UPPER((SELECT p_type FROM params))
ORDER BY w.id;
