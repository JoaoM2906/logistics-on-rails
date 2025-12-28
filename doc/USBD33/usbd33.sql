CREATE OR REPLACE TRIGGER trg_check_train_weight
BEFORE INSERT OR UPDATE ON Freight
                            FOR EACH ROW
DECLARE
-- Variable to store the route's maximum capacity (the bottleneck)
v_max_allowed_weight NUMBER;

    -- Custom exceptions for business rules
    ex_weight_exceeded EXCEPTION;
    ex_no_capacity_defined EXCEPTION;
BEGIN
    -- 1. Search for the minimum 'max_weight' allowed in the segments of the train's route
SELECT MIN(ls.max_weight)
INTO v_max_allowed_weight
FROM Line_Segment ls
         JOIN RailLine rl ON ls.rail_line_id = rl.id
         JOIN Train t ON t.route_id = rl.id
WHERE t.id = :NEW.train_id;

-- 2. Validation Logic
-- Check if a limit was found (data integrity)
IF v_max_allowed_weight IS NULL THEN
        RAISE ex_no_capacity_defined;
END IF;

    -- Check if the weight exceeds the line capacity (business rule)
    IF :NEW.total_weight > v_max_allowed_weight THEN
        RAISE ex_weight_exceeded;
END IF;

EXCEPTION
    -- 3. Exception Handling (As required by course standards)
    WHEN ex_weight_exceeded THEN
        RAISE_APPLICATION_ERROR(-20001, 'Business Rule Violation: Freight weight (' || :NEW.total_weight ||
        ') exceeds the route capacity (' || v_max_allowed_weight || ').');

    WHEN ex_no_capacity_defined THEN
        RAISE_APPLICATION_ERROR(-20002, 'Infrastructure Error: The train route does not have weight limits defined.');

    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20003, 'Data Error: Train ID ' || :NEW.train_id || ' not found.');

    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(-20000, 'Unexpected Error in Trigger: ' || SQLERRM);
END;
/



-----------------ANONYMOUS BLOCKS-------------------------
--HAPPY PATH----------------------------------------------

SET SERVEROUTPUT ON;

DECLARE
    -- Using an existing Train ID from your database setup
    v_train_id Train.id%TYPE := 5421;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- Test 1: Happy Path (Valid Weight) ---');

    -- Inserting a freight with 500kg, which is well below the 8000kg limit of this line
    INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
    VALUES (9001, v_train_id, 2, 50, 12, 500, 'Normal Freight Load', TO_DATE('2025-10-10', 'YYYY-MM-DD'));

    DBMS_OUTPUT.PUT_LINE('SUCCESS: The freight was correctly inserted.');

    -- Important: Rollback to keep the database clean and ready for the next test
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('FAILURE: An unexpected error occurred: ' || SQLERRM);
    ROLLBACK;
END;
/

--SAD PATH(Weight Exceeded)----------------------------------------------

SET SERVEROUTPUT ON;

DECLARE
    -- Using an existing Train ID from your database setup
    v_train_id Train.id%TYPE := 5421;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- Test 2: Sad Path (Weight Exceeded) ---');

    -- Attempting to insert a massive weight (99,999) which is impossible for any line
    INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
    VALUES (9002, v_train_id, 2, 50, 12, 99999, 'Testing Excess Weight', TO_DATE('2025-10-10', 'YYYY-MM-DD'));

    -- If the code reaches this line, it means the trigger FAILED to block the insert
    DBMS_OUTPUT.PUT_LINE('FAILURE: The trigger allowed the overweight freight to be registered!');
    ROLLBACK;

EXCEPTION
    WHEN OTHERS THEN
        -- Check if the error returned is our custom Business Rule error (-20001)
        IF SQLCODE = -20001 THEN
            DBMS_OUTPUT.PUT_LINE('SUCCESS: The trigger correctly blocked the overweight freight.');
            DBMS_OUTPUT.PUT_LINE('Error Message Received: ' || SQLERRM);
    ELSE
            -- In case of any other unexpected error
            DBMS_OUTPUT.PUT_LINE('UNEXPECTED ERROR: ' || SQLERRM);
    END IF;

        -- Always rollback to keep the database clean
    ROLLBACK;
END;
/

--SAD PATH(Data Integrity - Invalid Train ID)----------------------------------------------

DECLARE
    -- Using a non-existent Train ID to force an integrity error
    v_invalid_train_id Train.id%TYPE := 9999;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- Test 3: Sad Path (Invalid Train ID) ---');

    -- Attempting to insert freight for a train that does not exist
    INSERT INTO Freight (id, train_id, operator_company_id, start_facility_id, end_facility_id, total_weight, description, starting_date)
    VALUES (9003, v_invalid_train_id, 2, 50, 12, 100, 'Testing Invalid ID', TO_DATE('2025-10-10', 'YYYY-MM-DD'));

    -- If the code reaches this line, it means the trigger failed to catch the missing data
    DBMS_OUTPUT.PUT_LINE('FAILURE: The trigger allowed an insert for a non-existent train!');
    ROLLBACK;

EXCEPTION
    WHEN OTHERS THEN
        -- Check if the error returned is one of our data integrity errors (-20002 or -20003)
        IF SQLCODE IN (-20002, -20003) THEN
            DBMS_OUTPUT.PUT_LINE('SUCCESS: The trigger correctly identified the missing train/infrastructure data.');
            DBMS_OUTPUT.PUT_LINE('Error Message Received: ' || SQLERRM);
    ELSE
            -- In case of any other unexpected database error
            DBMS_OUTPUT.PUT_LINE('UNEXPECTED ERROR: ' || SQLERRM);
    END IF;

        -- Always rollback to keep the database clean
    ROLLBACK;
END;
/