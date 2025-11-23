CREATE OR REPLACE FUNCTION fn_multi_gauge_locomotives (p_operator_short_name IN Company.short_name%TYPE)
       RETURN SYS_REFCURSOR AS
  l_rc SYS_REFCURSOR;

BEGIN
    OPEN l_rc FOR
    SELECT
        l.id                    AS locomotive_id,
        l.name                  AS locomotive_name,
        l.locomotive_model_id   AS model_id,
        c.short_name            AS operator_short_name,
        COUNT(DISTINCT glm.gauge_id) AS num_gauges
    FROM Locomotive l
         INNER JOIN Operator o ON o.company_id = l.operator_company_id
         INNER JOIN Company c ON c.id = o.company_id
         INNER JOIN Gauge_Locomotive_Model glm ON glm.locomotive_model_id = l.locomotive_model_id
    WHERE c.short_name = p_operator_short_name
    GROUP BY l.id, l.name, l.locomotive_model_id, c.short_name
    HAVING COUNT(DISTINCT glm.gauge_id) > 1;

    RETURN l_rc;
END;