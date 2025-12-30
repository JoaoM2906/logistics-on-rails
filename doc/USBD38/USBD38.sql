-- USBD38 - As a Planner, I want to add a new gauge

CREATE OR REPLACE FUNCTION addGauge(
    p_gauge_type_id Gauge.gauge_type_id%TYPE,
    p_code Gauge.code%TYPE,
    p_width Gauge.width%TYPE
) RETURN NUMBER AS
    v_gauge_id NUMBER(10);
    v_gauge_type_count NUMBER;
    v_duplicate_code_count NUMBER;
    v_duplicate_width_count NUMBER;
BEGIN
    -- Validation
    SELECT COUNT(*) INTO v_gauge_type_count
    FROM Gauge_Type
    WHERE id = p_gauge_type_id;

    IF v_gauge_type_count = 0 THEN
        raise_application_error(-20001, 'Gauge type does not exist!');
    END IF;

    -- Validation
    IF p_width IS NULL OR p_width <= 0 THEN
        raise_application_error(-20002, 'Width must be a positive value!');
    END IF;

    -- Validation
    IF p_code IS NULL THEN
        raise_application_error(-20003, 'Code cannot be null!');
    END IF;

    -- Validation
    SELECT COUNT(*) INTO v_duplicate_code_count
    FROM Gauge
    WHERE gauge_type_id = p_gauge_type_id
    AND code = p_code;

    IF v_duplicate_code_count > 0 THEN
        raise_application_error(-20004, 'A gauge with this code already exists for this gauge type!');
    END IF;

    --Validation
    SELECT COUNT(*) INTO v_duplicate_width_count
    FROM Gauge
    WHERE gauge_type_id = p_gauge_type_id
    AND width = p_width;

    IF v_duplicate_width_count > 0 THEN
        raise_application_error(-20005, 'A gauge with this width already exists for this gauge type!');
    END IF;

    -- New ID
    SELECT NVL(MAX(id), 0) + 1 INTO v_gauge_id FROM Gauge;

    --  New gauge
    INSERT INTO Gauge (id, gauge_type_id, code, width)
    VALUES (v_gauge_id, p_gauge_type_id, p_code, p_width);



    RETURN v_gauge_id;

EXCEPTION
    WHEN OTHERS THEN
        RAISE;
END addGauge;
/