CREATE OR REPLACE FUNCTION fncRegisterElectricLocoModel(
    p_maker_name        IN VARCHAR2,
    p_model_name        IN VARCHAR2,
    p_num_bogies        IN NUMBER,
    p_bogie_config      IN VARCHAR2,
    p_power             IN NUMBER,
    p_length            IN NUMBER,
    p_width             IN NUMBER,
    p_height            IN NUMBER,
    p_weight            IN NUMBER,
    p_max_speed         IN NUMBER,
    p_operational_speed IN NUMBER,
    p_traction          IN NUMBER,
    p_voltage           IN NUMBER,
    p_frequency         IN NUMBER
) RETURN NUMBER IS

    -- Local variables
    v_new_id         Locomotive_Model.id%TYPE;
    v_maker_id       Maker.id%TYPE;
    v_type_id        Locomotive_Type.id%TYPE;
    v_clean_maker    VARCHAR2(100);
    v_clean_model    VARCHAR2(100);
    v_check_exists   NUMBER;

    -- Custom User-Defined Exceptions
    e_duplicate      EXCEPTION;
    e_maker_not_found EXCEPTION;
    e_type_not_found  EXCEPTION;
    e_null_input     EXCEPTION;

BEGIN
    -- 1. DATA CLEANING (Sanitization)
    -- Trim spaces and replace multiple internal spaces with a single one.
    v_clean_maker := TRIM(REGEXP_REPLACE(p_maker_name, '\s+', ' '));
    v_clean_model := TRIM(REGEXP_REPLACE(p_model_name, '\s+', ' '));

    -- 2. BASIC VALIDATION
    -- Ensure mandatory string fields are not empty.
    IF v_clean_maker IS NULL OR v_clean_model IS NULL THEN
        RAISE e_null_input;
    END IF;

    -- 3. GET MAKER ID (Foreign Key Check)
    -- Look up the Maker ID by name (Case Insensitive).
    BEGIN
        SELECT id
        INTO v_maker_id
        FROM Maker
        WHERE UPPER(name) = UPPER(v_clean_maker);
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE e_maker_not_found;
    END;

    -- 4. GET LOCOMOTIVE TYPE ID (Strict Check)
    -- Strictly look for 'ELECTRIC'. If it is written as 'eletric' in DB, this will fail (as requested).
    BEGIN
        SELECT id
        INTO v_type_id
        FROM Locomotive_Type
        WHERE UPPER(name) = 'ELECTRIC';
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE e_type_not_found;
    END;

    -- 5. CHECK FOR DUPLICATES
    -- Check if a model with this name already exists (Case Insensitive).
    SELECT COUNT(*)
    INTO v_check_exists
    FROM Locomotive_Model
    WHERE UPPER(model_name) = UPPER(v_clean_model);

    IF v_check_exists > 0 THEN
        RAISE e_duplicate;
    END IF;

    -- 6. GENERATE NEW ID (Without Sequences)
    -- "Get the maximum existing ID. If none exists (NULL), assume 0. Add 1."
    SELECT NVL(MAX(id), 0) + 1
    INTO v_new_id
    FROM Locomotive_Model;

    -- 7. INSERT INTO PARENT TABLE (Locomotive_Model)
    INSERT INTO Locomotive_Model (
        id, maker_id, locomotive_type_id, model_name,
        num_bogies, bogie_config, power, length, width, height,
        weight, max_speed, operational_speed, traction
    ) VALUES (
        v_new_id, v_maker_id, v_type_id, v_clean_model,
        p_num_bogies, p_bogie_config, p_power, p_length, p_width, p_height,
        p_weight, p_max_speed, p_operational_speed, p_traction
         );

    -- 8. INSERT INTO CHILD TABLE (Eletric_Locomotive_Model)
    -- Uses the same ID (v_new_id) to link specific electrical data.
    -- Note: Table name matches provided script ('Eletric' instead of 'Electric').
    INSERT INTO Eletric_Locomotive_Model (locomotive_model_id, voltage, frequency)
    VALUES (v_new_id, p_voltage, p_frequency);

    -- Return the generated ID.
    RETURN v_new_id;

EXCEPTION
    -- Handle Business Logic Errors
    WHEN e_duplicate THEN
        RAISE_APPLICATION_ERROR(-20001, 'Locomotive Model already exists: ' || v_clean_model);

    WHEN e_maker_not_found THEN
        RAISE_APPLICATION_ERROR(-20002, 'Maker not found: ' || v_clean_maker);

    WHEN e_type_not_found THEN
        RAISE_APPLICATION_ERROR(-20003, 'Type "ELECTRIC" not found in Locomotive_Type table.');

    WHEN e_null_input THEN
        RAISE_APPLICATION_ERROR(-20004, 'Maker and Model Name cannot be null.');

    -- Handle Unexpected Errors (Format: SQLCODE:SQLERRM)
    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(-20000, SQLCODE || ':' || SQLERRM);
END;
/


-----------------ANONYMOUS BLOCKS-------------------------

SET SERVEROUTPUT ON;

DECLARE
    v_new_id NUMBER;
    -- Test Data Constants
    v_maker_valid  CONSTANT VARCHAR2(50) := 'Siemens';
    v_model_valid  CONSTANT VARCHAR2(50) := 'EuroSprinter ES64';
    v_model_dirty  CONSTANT VARCHAR2(50) := '  euroSPRINTER   es64  ';
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== STARTING USBD43 TESTS (STRICT) ===');

    -- ======================================================
    -- TEST 1: HAPPY PATH (Valid Insertion)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('1. Valid Insertion Test...');

    -- Attempt registration. If this fails with -20003, check spelling in Locomotive_Type table.
    v_new_id := fncRegisterElectricLocoModel(
        p_maker_name        => v_maker_valid,
        p_model_name        => v_model_valid,
        p_num_bogies        => 4,
        p_bogie_config      => 'Bo-Bo',
        p_power             => 6400,
        p_length            => 19500,
        p_width             => 3000,
        p_height            => 4200,
        p_weight            => 87,
        p_max_speed         => 230,
        p_operational_speed => 200,
        p_traction          => 300,
        p_voltage           => 25000,
        p_frequency         => 50
    );

    IF v_new_id > 0 THEN
        DBMS_OUTPUT.PUT_LINE('   SUCCESS! Model created with ID: ' || v_new_id);
    ELSE
        DBMS_OUTPUT.PUT_LINE('   FAILURE: Invalid ID returned.');
    END IF;
    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

    -- ======================================================
    -- TEST 2: DUPLICATES (Case/Space Insensitive)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('2. Duplicate Test (Attempting "' || v_model_dirty || '")...');

    BEGIN
        v_new_id := fncRegisterElectricLocoModel(
            v_maker_valid, v_model_dirty, 4, 'Bo-Bo', 6400, 19500, 3000, 4200, 87, 230, 200, 300, 25000, 50
        );
        DBMS_OUTPUT.PUT_LINE('   FAILURE: The function allowed a duplicate!');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20001 THEN
                DBMS_OUTPUT.PUT_LINE('   SUCCESS! Duplicate detected.');
                DBMS_OUTPUT.PUT_LINE('   Error: ' || SQLCODE || ':' || SQLERRM);
            ELSE
                DBMS_OUTPUT.PUT_LINE('   UNEXPECTED ERROR: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;
    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

    -- ======================================================
    -- TEST 3: INVALID MAKER (Referential Integrity)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('3. Non-existent Maker Test...');

    BEGIN
        v_new_id := fncRegisterElectricLocoModel(
            'Tesla', 'CyberTrain', 4, 'Co-Co', 9000, 20000, 3000, 4000, 100, 300, 250, 400, 15000, 16
        );
        DBMS_OUTPUT.PUT_LINE('   FAILURE: The function accepted an invalid Maker!');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('   SUCCESS! Invalid maker rejected.');
                DBMS_OUTPUT.PUT_LINE('   Error: ' || SQLCODE || ':' || SQLERRM);
            ELSE
                DBMS_OUTPUT.PUT_LINE('   UNEXPECTED ERROR: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    -- ======================================================
    -- FINAL CLEANUP
    -- ======================================================
    ROLLBACK;
    DBMS_OUTPUT.PUT_LINE('=== END OF TESTS (ROLLBACK EXECUTED) ===');
END;
/