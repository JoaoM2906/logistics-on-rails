-------------------------------------------------------------------------------
-- FUNCTION
------------------------------------------------------------------------------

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
/
-------------------------------------------------------------------------------
-- TEST DATA
------------------------------------------------------------------------------

-- New models for testing
INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, num_bogies, bogie_config, power, length, width, height, weight, max_speed, operational_speed, traction)
VALUES (900, 1, 1, 2, 'Bo-Bo', 4000, 18, 3, 4.3, 80, 160, 70, 250);

INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, num_bogies, bogie_config, power, length, width, height,weight, max_speed, operational_speed, traction)
VALUES (901, 1, 1, 2, 'Bo-Bo', 4000, 18, 3, 4.3, 80, 160, 70, 250);

-- Multi gauge (gauge 1 and gauge 2)
INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (1, 900);

INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (2, 900);

-- Single gauge (only gauge 1)
INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (1, 901);

-- Locomotives for operator "Medway" (short_name = 'Medway')
-- 8001: multi-gauge (should be returned)
-- 8002: single-gauge (should NOT be returned)
INSERT INTO Locomotive (id, operator_company_id, locomotive_model_id, name, service_year)
VALUES (8001, 2, 900, 'MultiGauge_01', 2020);

INSERT INTO Locomotive (id, operator_company_id, locomotive_model_id, name, service_year)
VALUES (8002, 2, 901, 'SingleGauge_01', 2020);

-- Locomotive for another operator ("Captrain" = short_name 'Captrain')
-- 8003: single-gauge only (so "Captrain" has locomotives, but none multi-gauge)
INSERT INTO Locomotive (id, operator_company_id, locomotive_model_id, name, service_year)
VALUES (8003, 9, 901, 'Captrain_SingleGauge', 2020);

-------------------------------------------------------------------------------
-- SCENARIO 1
-- Operator "Medway" has exactly ONE multi-gauge locomotive (8001)
------------------------------------------------------------------------------
DECLARE
    c        SYS_REFCURSOR;
    v_id     NUMBER;
    v_name   VARCHAR2(100);
    v_model  NUMBER;
    v_op     VARCHAR2(50);
    v_gauges NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 1: One multi-gauge locomotive should appear (8001) ---');

    c := fn_multi_gauge_locomotives('Medway');

    LOOP
        FETCH c INTO v_id, v_name, v_model, v_op, v_gauges;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('LOCO_ID=' || v_id ||'  NAME='  || NVL(v_name, '(no name)') ||'  MODEL=' || v_model ||'  GAUGES='|| v_gauges);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------
-- SCENARIO 2
-- Operator "Captrain" has locomotives but none with more than one gauge
-- → function should return 0 rows
------------------------------------------------------------------------------
DECLARE
    c        SYS_REFCURSOR;
    v_id     NUMBER;
    v_name   VARCHAR2(100);
    v_model  NUMBER;
    v_op     VARCHAR2(50);
    v_gauges NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 2: No locomotives should appear for Captrain ---');

    c := fn_multi_gauge_locomotives('Captrain');

    LOOP
        FETCH c INTO v_id, v_name, v_model, v_op, v_gauges;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('LOCO_ID=' || v_id ||'  NAME='  || NVL(v_name, '(no name)'));
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------
-- SCENARIO 3
-- Add a second multi-gauge locomotive for "Medway".
-- Now "Medway" should have TWO locomotives in the result (8001, 8004).
------------------------------------------------------------------------------

-- Extra multi-gauge model
INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, num_bogies, bogie_config, power, length, width, height,weight, max_speed, operational_speed, traction)
VALUES (902, 1, 1, 2, 'Co-Co', 4500, 19, 3, 4.4, 90, 160, 80, 300);

INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (1, 902);

INSERT INTO Gauge_Locomotive_Model (gauge_id, locomotive_model_id)
VALUES (2, 902);

INSERT INTO Locomotive (id, operator_company_id, locomotive_model_id, name, service_year)
VALUES (8004, 2, 902, 'MultiGauge_02', 2021);

DECLARE
    c        SYS_REFCURSOR;
    v_id     NUMBER;
    v_name   VARCHAR2(100);
    v_model  NUMBER;
    v_op     VARCHAR2(50);
    v_gauges NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 3: Two locomotives should appear for Medway (8001, 8004) ---');

    c := fn_multi_gauge_locomotives('Medway');

    LOOP
        FETCH c INTO v_id, v_name, v_model, v_op, v_gauges;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('LOCO_ID=' || v_id ||'  NAME='  || NVL(v_name, '(no name)') ||'  MODEL=' || v_model ||'  GAUGES='|| v_gauges);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------
-- SCENARIO 4
-- Operator does not exist → function should return 0 rows, no error
------------------------------------------------------------------------------

DECLARE
    c        SYS_REFCURSOR;
    v_id     NUMBER;
    v_name   VARCHAR2(100);
    v_model  NUMBER;
    v_op     VARCHAR2(50);
    v_gauges NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 4: Unknown operator → 0 results ---');

    c := fn_multi_gauge_locomotives('NO_SUCH_OPERATOR');

    LOOP
        FETCH c INTO v_id, v_name, v_model, v_op, v_gauges;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('LOCO_ID=' || v_id ||'  NAME='  || NVL(v_name, '(no name)'));
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------
-- SCENARIO 5 PREPARATION
-- Captrain also has a multi-gauge locomotive with the same model (900)
-------------------------------------------------------------------------------

INSERT INTO Locomotive (id, operator_company_id, locomotive_model_id, name, service_year)
VALUES (8006, 9, 900, 'Captrain_MultiGauge', 2022);

-------------------------------------------------------------------------------
-- SCENARIO 5A
-- Medway should NOT see the Captrain locomotive (8006)
-------------------------------------------------------------------------------

DECLARE
    c        SYS_REFCURSOR;
    v_id     NUMBER;
    v_name   VARCHAR2(100);
    v_model  NUMBER;
    v_op     VARCHAR2(50);
    v_gauges NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 5A: Medway should NOT see loco 8006 ---');

    c := fn_multi_gauge_locomotives('Medway');

    LOOP
        FETCH c INTO v_id, v_name, v_model, v_op, v_gauges;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('LOCO_ID=' || v_id ||' OP='     || v_op ||' GAUGES=' || v_gauges);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------
-- SCENARIO 5B
-- Captrain should now see ONLY its own multi-gauge locomotive (8006)
-------------------------------------------------------------------------------

DECLARE
    c        SYS_REFCURSOR;
    v_id     NUMBER;
    v_name   VARCHAR2(100);
    v_model  NUMBER;
    v_op     VARCHAR2(50);
    v_gauges NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 5B: Captrain should see loco 8006 ---');

    c := fn_multi_gauge_locomotives('Captrain');

    LOOP
        FETCH c INTO v_id, v_name, v_model, v_op, v_gauges;
        EXIT WHEN c%NOTFOUND;

        DBMS_OUTPUT.PUT_LINE('LOCO_ID=' || v_id ||' OP='     || v_op ||' GAUGES=' || v_gauges);
    END LOOP;

    CLOSE c;
END;
/