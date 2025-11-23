-------------------------------------------------------------------------------
-- FUNCTION FOR USER STORY 26
-- "Wagons NOT used in any train during the given period"
-------------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_usbd26_unused_wagons(
    p_start_date IN DATE,
    p_end_date   IN DATE
) RETURN SYS_REFCURSOR
AS
    l_cursor SYS_REFCURSOR;
BEGIN
    OPEN l_cursor FOR
        ----------------------------------------------------------------------
        -- Function result:
        -- All wagons that do NOT appear in any freight during the period
        ----------------------------------------------------------------------
        SELECT w.*
        FROM   wagon w
        WHERE  NOT EXISTS (
                   SELECT *
                   FROM   wagon_freight wf
                          INNER JOIN freight f
                                  ON f.id = wf.freight_id
                   WHERE  wf.wagon_id = w.id
                   AND    f.starting_date BETWEEN p_start_date AND p_end_date
               )
        ORDER BY w.id;

    RETURN l_cursor;
END;
/
-------------------------------------------------------------------------------
-- TESTS FOR USER STORY 26
-- "Wagons NOT used in any train during the given period"
-- Permanent test data + anonymous blocks for verification
-------------------------------------------------------------------------------


-------------------------------------------------------------------------------
-- SCENARIO 1
-- Normal case:
--  - Wagon 101 used → must NOT appear
--  - Wagon 102 used → must NOT appear
--  - Wagon 103 NOT used → MUST appear
-------------------------------------------------------------------------------

-- Freight in 2025-05-10 (wagon 101)
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (9001, 5001, 1, 200, 'US26 S1 freight A', DATE '2025-05-10');

INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (101, 9001);

-- Freight in 2025-05-12 (wagon 102)
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (9002, 5002, 1, 220, 'US26 S1 freight B', DATE '2025-05-12');

INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (102, 9002);
-- Wagon 103 intentionally NOT used

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 1
-------------------------------------------------------------------------------

DECLARE
    c SYS_REFCURSOR;

    v_id     NUMBER;
    v_op     NUMBER;
    v_mod    NUMBER;
    v_num    NUMBER;
    v_year   NUMBER;
    v_desc   VARCHAR2(255);
    v_weight NUMBER;

    f101 BOOLEAN := FALSE;
    f102 BOOLEAN := FALSE;
    f103 BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 1: 103 SHOULD appear, 101/102 SHOULD NOT ---');

    c := fn_usbd26_unused_wagons(DATE '2025-05-01', DATE '2025-05-31');

    LOOP
        FETCH c INTO v_id, v_op, v_mod, v_num, v_year, v_desc, v_weight;
        EXIT WHEN c%NOTFOUND;

        IF v_id IN (101, 102, 103) THEN
            DBMS_OUTPUT.PUT_LINE('>> WAGON='||v_id||' NUMBER='||v_num);
        END IF;

        IF v_id = 101 THEN f101 := TRUE; END IF;
        IF v_id = 102 THEN f102 := TRUE; END IF;
        IF v_id = 103 THEN f103 := TRUE; END IF;
    END LOOP;

    CLOSE c;

    DBMS_OUTPUT.PUT_LINE('EXPECTED: 101=NO | 102=NO | 103=YES');
    DBMS_OUTPUT.PUT_LINE('FOUND 101? '||CASE WHEN f101 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 102? '||CASE WHEN f102 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 103? '||CASE WHEN f103 THEN 'YES' ELSE 'NO' END);
END;
/
-------------------------------------------------------------------------------



-------------------------------------------------------------------------------
-- SCENARIO 2
-- All wagons are used during the period → none should appear
-------------------------------------------------------------------------------

-- Freight in 2025-05-20 using 101, 102, 103
INSERT INTO Freight VALUES (9003, 5003, 1, 150, 'US26 S2 freight', DATE '2025-05-20');

INSERT INTO Wagon_Freight VALUES (101, 9003);
INSERT INTO Wagon_Freight VALUES (102, 9003);
INSERT INTO Wagon_Freight VALUES (103, 9003);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 2
-------------------------------------------------------------------------------

DECLARE
    c SYS_REFCURSOR;

    v_id     NUMBER;
    v_op     NUMBER;
    v_mod    NUMBER;
    v_num    NUMBER;
    v_year   NUMBER;
    v_desc   VARCHAR2(255);
    v_weight NUMBER;

    f101 BOOLEAN := FALSE;
    f102 BOOLEAN := FALSE;
    f103 BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 2: none of 101/102/103 SHOULD appear ---');

    c := fn_usbd26_unused_wagons(DATE '2025-05-10', DATE '2025-05-31');

    LOOP
        FETCH c INTO v_id, v_op, v_mod, v_num, v_year, v_desc, v_weight;
        EXIT WHEN c%NOTFOUND;

        IF v_id IN (101, 102, 103) THEN
            DBMS_OUTPUT.PUT_LINE('>> FOUND='||v_id);
        END IF;

        IF v_id = 101 THEN f101 := TRUE; END IF;
        IF v_id = 102 THEN f102 := TRUE; END IF;
        IF v_id = 103 THEN f103 := TRUE; END IF;
    END LOOP;

    CLOSE c;

    DBMS_OUTPUT.PUT_LINE('EXPECTED: all NO');
    DBMS_OUTPUT.PUT_LINE('FOUND 101? '||CASE WHEN f101 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 102? '||CASE WHEN f102 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 103? '||CASE WHEN f103 THEN 'YES' ELSE 'NO' END);
END;
/
-------------------------------------------------------------------------------



-------------------------------------------------------------------------------
-- SCENARIO 3
-- Period with ZERO freights → all wagons should appear
-------------------------------------------------------------------------------

-- No inserts needed

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 3
-------------------------------------------------------------------------------

DECLARE
    c SYS_REFCURSOR;

    v_id     NUMBER;
    v_op     NUMBER;
    v_mod    NUMBER;
    v_num    NUMBER;
    v_year   NUMBER;
    v_desc   VARCHAR2(255);
    v_weight NUMBER;

    f101 BOOLEAN := FALSE;
    f102 BOOLEAN := FALSE;
    f103 BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 3: all 101/102/103 SHOULD appear ---');

    c := fn_usbd26_unused_wagons(DATE '2025-04-01', DATE '2025-04-30');

    LOOP
        FETCH c INTO v_id, v_op, v_mod, v_num, v_year, v_desc, v_weight;
        EXIT WHEN c%NOTFOUND;

        IF v_id IN (101,102,103) THEN
            DBMS_OUTPUT.PUT_LINE('>> WAGON='||v_id);
        END IF;

        IF v_id = 101 THEN f101 := TRUE; END IF;
        IF v_id = 102 THEN f102 := TRUE; END IF;
        IF v_id = 103 THEN f103 := TRUE; END IF;
    END LOOP;

    CLOSE c;

    DBMS_OUTPUT.PUT_LINE('EXPECTED: all YES');
    DBMS_OUTPUT.PUT_LINE('FOUND 101? '||CASE WHEN f101 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 102? '||CASE WHEN f102 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 103? '||CASE WHEN f103 THEN 'YES' ELSE 'NO' END);
END;
/
-------------------------------------------------------------------------------



-------------------------------------------------------------------------------
-- SCENARIO 4
-- Wagon used BEFORE the tested period → must appear
-------------------------------------------------------------------------------

-- Wagon 201 used on March (outside period)
INSERT INTO Freight VALUES (9101, 5001, 1, 200, 'US26 S4 past', DATE '2025-03-15');
INSERT INTO Wagon_Freight VALUES (201, 9101);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 4
-------------------------------------------------------------------------------

DECLARE
    c SYS_REFCURSOR;

    v_id     NUMBER;
    v_op     NUMBER;
    v_mod    NUMBER;
    v_num    NUMBER;
    v_year   NUMBER;
    v_desc   VARCHAR2(255);
    v_weight NUMBER;

    found201 BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 4: wagon 201 SHOULD appear ---');

    c := fn_usbd26_unused_wagons(DATE '2025-05-01', DATE '2025-05-31');

    LOOP
        FETCH c INTO v_id, v_op, v_mod, v_num, v_year, v_desc, v_weight;
        EXIT WHEN c%NOTFOUND;

        IF v_id = 201 THEN 
            found201 := TRUE;
            DBMS_OUTPUT.PUT_LINE('>> FOUND 201');
        END IF;
    END LOOP;

    CLOSE c;

    DBMS_OUTPUT.PUT_LINE('FOUND 201? '||CASE WHEN found201 THEN 'YES' ELSE 'NO' END);
END;
/
-------------------------------------------------------------------------------



-------------------------------------------------------------------------------
-- SCENARIO 5
-- Wagon used twice in the SAME day → still considered "used"
-------------------------------------------------------------------------------

INSERT INTO Freight VALUES (9201, 5004, 1, 150, 'US26 S5 A', DATE '2025-05-18');
INSERT INTO Freight VALUES (9202, 5004, 1, 180, 'US26 S5 B', DATE '2025-05-18');

INSERT INTO Wagon_Freight VALUES (202, 9201);
INSERT INTO Wagon_Freight VALUES (202, 9202);
-- Wagon 203 unused

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 5
-------------------------------------------------------------------------------

DECLARE
    c SYS_REFCURSOR;

    v_id     NUMBER;
    v_op     NUMBER;
    v_mod    NUMBER;
    v_num    NUMBER;
    v_year   NUMBER;
    v_desc   VARCHAR2(255);
    v_weight NUMBER;

    found202 BOOLEAN := FALSE;
    found203 BOOLEAN := FALSE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 5: 202=NO, 203=YES ---');

    c := fn_usbd26_unused_wagons(DATE '2025-05-10', DATE '2025-05-31');

    LOOP
        FETCH c INTO v_id, v_op, v_mod, v_num, v_year, v_desc, v_weight;
        EXIT WHEN c%NOTFOUND;

        IF v_id = 202 THEN found202 := TRUE; END IF;
        IF v_id = 203 THEN found203 := TRUE; END IF;
    END LOOP;

    CLOSE c;

    DBMS_OUTPUT.PUT_LINE('FOUND 202? '||CASE WHEN found202 THEN 'YES' ELSE 'NO' END);
    DBMS_OUTPUT.PUT_LINE('FOUND 203? '||CASE WHEN found203 THEN 'YES' ELSE 'NO' END);
END;
/
-------------------------------------------------------------------------------


