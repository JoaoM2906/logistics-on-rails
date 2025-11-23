-------------------------------------------------------------------------------
-- FUNCTION FOR USER STORY 1
-- "Grain wagons used in all trains with grain wagons in the period"
-------------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION fn_grain_wagons_all_trains (
    p_start_date IN TIMESTAMP,
    p_end_date   IN TIMESTAMP
) RETURN SYS_REFCURSOR
AS
    l_cursor SYS_REFCURSOR;
BEGIN
    OPEN l_cursor FOR
        WITH period_freights AS (
            --------------------------------------------------------------------------------
            -- 1. Every freight operated in the given period
            --------------------------------------------------------------------------------
            SELECT f.id          AS freight_id,
                   f.train_id,
                   f.starting_date
            FROM Freight f
            WHERE f.starting_date BETWEEN p_start_date AND p_end_date
        ),
             trains_with_cereal AS (
                 ------------------------------------------------------------------
                 -- 2. Which trains carry at least one "Cereal wagon"
                 ------------------------------------------------------------------
                 SELECT DISTINCT p.train_id
                 FROM period_freights p
                          INNER JOIN Wagon_Freight wf ON wf.freight_id = p.freight_id
                          INNER JOIN Wagon w          ON w.id = wf.wagon_id
                          INNER JOIN Wagon_Model wm   ON wm.id = w.wagon_model_id
                          INNER JOIN Wagon_Type wt    ON wt.id = wm.wagon_type_id
                 WHERE wt.name = 'Cereal wagon'
             ),
             total_trains_with_cereal AS (
                 ------------------------------------------------------------------
                 -- 3. How many trains with cereal were found in the given period
                 ------------------------------------------------------------------
                 SELECT COUNT(*) AS total
                 FROM trains_with_cereal
             ),
             wagon_usage AS (
                 ------------------------------------------------------------------
                 -- 4. For each cereal wagon: how many distinct trains did it join?
                 ------------------------------------------------------------------
                 SELECT
                     w.id                       AS wagon_id,
                     w.wagon_number             AS wagon_number,
                     wt.name                    AS wagon_type,
                     COUNT(DISTINCT p.train_id) AS trains_participated
                 FROM period_freights p
                          INNER JOIN Wagon_Freight wf ON wf.freight_id = p.freight_id
                          INNER JOIN Wagon w          ON w.id = wf.wagon_id
                          INNER JOIN Wagon_Model wm   ON wm.id = w.wagon_model_id
                          INNER JOIN Wagon_Type wt    ON wt.id = wm.wagon_type_id
                 WHERE wt.name = 'Cereal wagon'
                 GROUP BY w.id, w.wagon_number, wt.name
             )
        ------------------------------------------------------------------
        -- FINAL RESULT
        -- Only wagons that were present in 100 % of the trains that used cereal
        ------------------------------------------------------------------
        SELECT
            u.wagon_id,
            u.wagon_number,
            u.wagon_type,
            u.trains_participated      AS num_trains_using_wagon,
            t.total                    AS total_trains_with_grain
        FROM wagon_usage u
                 CROSS JOIN total_trains_with_cereal t
        WHERE u.trains_participated = t.total;

    RETURN l_cursor;
END;
/
-------------------------------------------------------------------------------
-- TESTS FOR USER STORY 1
-- "Grain wagons used in all trains with grain wagons in the period"
-- Permanent test data + anonymous blocks for verification
-------------------------------------------------------------------------------

-------------------------------------------------------------------------------
-- SCENARIO 1
-- Normal: wagon (17) is present in ALL trains with cereal
-------------------------------------------------------------------------------

-- Freight in train 5421
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3001, 5421, 2, 300, 'cereal freight 5421', TO_DATE('05-10-2025','DD-MM-YYYY'));

-- Freight in train 5435
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3002, 5435, 2, 350, 'cereal freight 5435', TO_DATE('06-10-2025','DD-MM-YYYY'));

-- Wagon 17 appears in both trains → MUST appear in the function result
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3001);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3002);

-- Extra wagons (do not appear in all trains) → should NOT appear
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (18, 3001);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (21, 3002);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 1
-------------------------------------------------------------------------------

DECLARE
    c       SYS_REFCURSOR;
    v_id    NUMBER;
    v_num   NUMBER;
    v_type  VARCHAR2(50);
    v_used  NUMBER;
    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 1: Wagon 17 should appear ---');

    c := fn_grain_wagons_all_trains(
            TIMESTAMP '2025-10-01 00:00:00',
            TIMESTAMP '2025-10-31 23:59:59'
         );

    LOOP
        FETCH c INTO v_id, v_num, v_type, v_used, v_total;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE('WAGON='||v_id||'  USED='||v_used||'  TOTAL='||v_total);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------


-------------------------------------------------------------------------------
-- SCENARIO 2
-- There are trains with cereal, but NO wagon is present in all of them
-------------------------------------------------------------------------------

-- Freight in train 5421
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3003, 5421, 2, 200, 'cereal partial', TO_DATE('07-10-2025','DD-MM-YYYY'));

-- Freight in train 5435
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3004, 5435, 2, 220, 'cereal partial', TO_DATE('07-10-2025','DD-MM-YYYY'));

-- Different wagons (no wagon appears in both trains)
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (18, 3003);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (21, 3004);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 2
-------------------------------------------------------------------------------
DECLARE
    c       SYS_REFCURSOR;
    v_id    NUMBER;
    v_num   NUMBER;
    v_type  VARCHAR2(50);
    v_used  NUMBER;
    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 2: NO wagon should appear ---');

    c := fn_grain_wagons_all_trains(
            TIMESTAMP '2025-10-07 00:00:00',
            TIMESTAMP '2025-10-07 23:59:59'
         );

    LOOP
        FETCH c INTO v_id, v_num, v_type, v_used, v_total;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE('WAGON='||v_id);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------


-------------------------------------------------------------------------------
-- SCENARIO 3
-- Only ONE train with cereal → ALL wagons in that train should appear
-------------------------------------------------------------------------------

-- Only train 5421 has cereal on this day
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3005, 5421, 2, 400, 'unique train cereal', TO_DATE('10-10-2025','DD-MM-YYYY'));

INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3005);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (18, 3005);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (21, 3005);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 3
-------------------------------------------------------------------------------
DECLARE
    c       SYS_REFCURSOR;
    v_id    NUMBER;
    v_num   NUMBER;
    v_type  VARCHAR2(50);
    v_used  NUMBER;
    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 3: All wagons of that train should appear ---');

    c := fn_grain_wagons_all_trains(
            TIMESTAMP '2025-10-10 00:00:00',
            TIMESTAMP '2025-10-10 23:59:59'
         );

    LOOP
        FETCH c INTO v_id, v_num, v_type, v_used, v_total;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE('WAGON='||v_id||'  USED='||v_used||' TOTAL='||v_total);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------


-------------------------------------------------------------------------------
-- SCENARIO 4
-- No train with cereal in this period
-------------------------------------------------------------------------------

-- NO INSERTS HERE → natural empty case

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 4
-------------------------------------------------------------------------------
DECLARE
    c       SYS_REFCURSOR;
    v_id    NUMBER;
    v_num   NUMBER;
    v_type  VARCHAR2(50);
    v_used  NUMBER;
    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 4: period without cereal (0 results) ---');

    c := fn_grain_wagons_all_trains(
            TIMESTAMP '2025-01-01 00:00:00',
            TIMESTAMP '2025-01-31 23:59:59'
         );

    LOOP
        FETCH c INTO v_id, v_num, v_type, v_used, v_total;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE('WAGON='||v_id||'  USED='||v_used||' TOTAL='||v_total);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------


-------------------------------------------------------------------------------
-- SCENARIO 5
-- Several wagons appear in ALL trains with cereal
-------------------------------------------------------------------------------

-- Freights
INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3006, 5421, 2, 300, 'multi-test', TO_DATE('12-10-2025','DD-MM-YYYY'));

INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3007, 5435, 2, 300, 'multi-test', TO_DATE('12-10-2025','DD-MM-YYYY'));

-- Wagons 17 and 18 appear in BOTH trains → SHOULD appear
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3006);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (18, 3006);

INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3007);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (18, 3007);

-- Extra wagon (does not appear in all trains)
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (21, 3007);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 5
-------------------------------------------------------------------------------
DECLARE
    c       SYS_REFCURSOR;
    v_id    NUMBER;
    v_num   NUMBER;
    v_type  VARCHAR2(50);
    v_used  NUMBER;
    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 5: wagons 17 and 18 should appear ---');

    c := fn_grain_wagons_all_trains(
            TIMESTAMP '2025-10-12 00:00:00',
            TIMESTAMP '2025-10-12 23:59:59'
         );

    LOOP
        FETCH c INTO v_id, v_num, v_type, v_used, v_total;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE('WAGON='||v_id||'  USED='||v_used||' TOTAL='||v_total);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------


-------------------------------------------------------------------------------
-- SCENARIO 6
-- Same train has multiple freights with cereal
-- to test duplicates
-------------------------------------------------------------------------------

INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3008, 5421, 2, 200, 'dup1', TO_DATE('14-10-2025','DD-MM-YYYY'));

INSERT INTO Freight (id, train_id, operator_company_id, total_weight, description, starting_date)
VALUES (3009, 5421, 2, 200, 'dup2', TO_DATE('14-10-2025','DD-MM-YYYY'));

-- Wagon 17 in two freights of the SAME train → should count as 1 train
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3008);
INSERT INTO Wagon_Freight (wagon_id, freight_id) VALUES (17, 3009);

-------------------------------------------------------------------------------
-- TEST FOR SCENARIO 6
-------------------------------------------------------------------------------
DECLARE
    c       SYS_REFCURSOR;
    v_id    NUMBER;
    v_num   NUMBER;
    v_type  VARCHAR2(50);
    v_used  NUMBER;
    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- SCENARIO 6: duplicates in the same train ---');

    c := fn_grain_wagons_all_trains(
            TIMESTAMP '2025-10-14 00:00:00',
            TIMESTAMP '2025-10-14 23:59:59'
         );

    LOOP
        FETCH c INTO v_id, v_num, v_type, v_used, v_total;
        EXIT WHEN c%NOTFOUND;
        DBMS_OUTPUT.PUT_LINE('WAGON='||v_id||'  USED='||v_used||' TOTAL='||v_total);
    END LOOP;

    CLOSE c;
END;
/
-------------------------------------------------------------------------------
