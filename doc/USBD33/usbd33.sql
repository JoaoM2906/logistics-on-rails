CREATE OR REPLACE TRIGGER trg_check_train_length
BEFORE INSERT OR UPDATE ON Train_Composition_Item
FOR EACH ROW
DECLARE
    v_train_max_len     NUMBER;
    v_current_total_len NUMBER := 0;
    v_new_item_len      NUMBER := 0;
    v_train_id          NUMBER;

    -- Custom exception for business logic
    e_length_exceeded   EXCEPTION;
BEGIN
    -- 1. Get the train and its maximum length
    -- Traverse: "Train_Composition_Item" -> "Train_Composition" -> "Train"
    SELECT t.id, t.maximum_lenght
    INTO v_train_id, v_train_max_len
    FROM Train t
    JOIN Train_Composition tc ON t.id = tc.train_id
    WHERE tc.id = :NEW.train_composition_id;

    -- If the train has no defined limit, skip validation
    IF v_train_max_len IS NULL THEN
        RETURN;
    END IF;

    -- 2. Calculate the length of the NEW ITEM being inserted/updated
    -- Use NVL: If Wagon length is null, use Locomotive length.
    SELECT NVL(wm.length, lm.length)
    INTO v_new_item_len
    FROM Rolling_Stock rs
    LEFT JOIN Wagon w ON rs.id = w.rolling_stock_id
    LEFT JOIN Wagon_Model wm ON w.wagon_model_id = wm.id
    LEFT JOIN Locomotive l ON rs.id = l.rolling_stock_id
    LEFT JOIN Locomotive_Model lm ON l.locomotive_model_id = lm.id
    WHERE rs.id = :NEW.rolling_stock_id;

    -- 3. Calculate CURRENT train length (Sum of existing items in DB)
    SELECT NVL(SUM(NVL(wm.length, lm.length)), 0)
    INTO v_current_total_len
    FROM Train_Composition_Item tci
    JOIN Rolling_Stock rs ON tci.rolling_stock_id = rs.id
    LEFT JOIN Wagon w ON rs.id = w.rolling_stock_id
    LEFT JOIN Wagon_Model wm ON w.wagon_model_id = wm.id
    LEFT JOIN Locomotive l ON rs.id = l.rolling_stock_id
    LEFT JOIN Locomotive_Model lm ON l.locomotive_model_id = lm.id
    WHERE tci.train_composition_id = :NEW.train_composition_id
        -- If updating, exclude the old record to avoid double counting
        AND (:OLD.id IS NULL OR tci.id != :OLD.id);

    -- 4. Final Validation: Existing total + New item > Max Allowed?
    IF (v_current_total_len + v_new_item_len) > v_train_max_len THEN
        RAISE e_length_exceeded;
    END IF;

EXCEPTION
    -- Handle business logic exception
    WHEN e_length_exceeded THEN
        RAISE_APPLICATION_ERROR(-20001,
            'Train length limit exceeded. Limit: ' || v_train_max_len ||
            '. Current: ' || v_current_total_len ||
            '. Adding: ' || v_new_item_len);

    -- If data not found (e.g., invalid IDs), raise error
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-20002, 'Data Integrity Error: Related Train or Rolling Stock not found.');

    -- Any other unexpected error
    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(-20000, 'Unexpected Error: ' || SQLERRM);
END;
/


-----------------ANONYMOUS BLOCKS-------------------------
--HAPPY PATH----------------------------------------------

SET SERVEROUTPUT ON;

DECLARE
    v_comp_id NUMBER;
    v_rs_small_id NUMBER; -- ID of a small wagon
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 1: Valid Insertion (Happy Path) ===');

    -- 1. SETUP: Retrieve an existing composition ID and wagon
    -- (Replace IDs '1' and '985' with existing IDs in your tables)
    v_comp_id := 1;
    v_rs_small_id := 985; -- Assumes it is a small wagon

    -- 2. ATTEMPT: Insert a wagon
    INSERT INTO Train_Composition_Item (train_composition_id, position_index, rolling_stock_id)
    VALUES (v_comp_id, 10, v_rs_small_id);

    DBMS_OUTPUT.PUT_LINE('SUCCESS: Item inserted as it respects the limit.');

    -- 3. CLEANUP
    ROLLBACK;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('FAILURE: An unexpected error occurred: ' || SQLERRM);
    ROLLBACK;
END;
/

--SAD PATH--------------------------------------------------------

SET SERVEROUTPUT ON;

DECLARE
    v_comp_id NUMBER;
    v_train_id NUMBER;
    v_rs_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 2: Exceed Limit (Sad Path) ===');

    -- 1. SETUP
    v_comp_id := 1;       -- ID of an existing composition
    v_train_id := 5421;   -- ID of the train associated with this composition
    v_rs_id := 1325;      -- ID of any wagon

    -- TRICK: Change train limit to ZERO to ensure failure
    UPDATE Train SET maximum_lenght = 0 WHERE id = v_train_id;

    -- 2. ATTEMPT: Try to insert (must fail because limit is 0)
    BEGIN
        INSERT INTO Train_Composition_Item (train_composition_id, position_index, rolling_stock_id)
        VALUES (v_comp_id, 99, v_rs_id);

        -- If it reaches here, the trigger failed
        DBMS_OUTPUT.PUT_LINE('FAILURE: Trigger allowed insertion with 0 limit!');
    EXCEPTION
        WHEN OTHERS THEN
            -- Check if it was our specific error (-20001)
            IF SQLCODE = -20001 THEN
                DBMS_OUTPUT.PUT_LINE('SUCCESS: Trigger blocked correctly.');
                DBMS_OUTPUT.PUT_LINE('Message: ' || SQLERRM);
            ELSE
                DBMS_OUTPUT.PUT_LINE('UNEXPECTED ERROR: ' || SQLERRM);
            END IF;
    END;

    -- 3. CLEANUP (Undo limit UPDATE and INSERT if it had passed)
    ROLLBACK;
END;
/