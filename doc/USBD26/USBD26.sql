CREATE OR REPLACE FUNCTION fn_usbd26_unused_wagons(
    p_start_date IN DATE,
    p_end_date   IN DATE
) RETURN SYS_REFCURSOR
IS
    v_result SYS_REFCURSOR;
BEGIN
    OPEN v_result FOR
        SELECT w.*
          FROM wagon w
         WHERE NOT EXISTS (
                   SELECT *
                     FROM wagon_freight wf
                     JOIN freight f
                       ON f.id = wf.freight_id
                    WHERE wf.wagon_id = w.id
                      AND f.starting_date BETWEEN p_start_date AND p_end_date
               )
         ORDER BY w.id;

    RETURN v_result;
END fn_usbd26_unused_wagons;
/
