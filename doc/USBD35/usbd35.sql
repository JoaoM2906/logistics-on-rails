CREATE OR REPLACE FUNCTION fncRegisterFacility(
    p_facility_type_id IN NUMBER,
    p_name             IN VARCHAR2,
    p_address          IN VARCHAR2,
    p_latitude         IN VARCHAR2,
    p_longitude        IN VARCHAR2
) RETURN NUMBER IS

    -- Local variables
    v_clean_name     Facility.name%TYPE;
    v_new_id         Facility.id%TYPE;
    v_check_exists   NUMBER;
    v_type_exists    NUMBER;

    -- Custom Exception Definitions
    e_duplicate      EXCEPTION;
    e_invalid_type   EXCEPTION;
    e_null_input     EXCEPTION;

BEGIN
    -- 1. DATA CLEANING (Sanitization)
    -- Remove leading/trailing spaces and replace multiple internal spaces with a single one.
    -- Ex: "  Porto    Campanha  " -> "Porto Campanha"
    v_clean_name := TRIM(REGEXP_REPLACE(p_name, '\s+', ' '));

    -- 2. BASIC VALIDATION
    -- If the name becomes empty or the type ID is null, we cannot proceed.
    IF v_clean_name IS NULL OR p_facility_type_id IS NULL THEN
        RAISE e_null_input;
    END IF;

    -- 3. VALIDATE FOREIGN KEY (Does the Facility Type exist?)
    -- Count how many types exist with this ID.
    SELECT COUNT(*)
    INTO v_type_exists
    FROM Facility_Type
    WHERE id = p_facility_type_id;

    IF v_type_exists = 0 THEN
        RAISE e_invalid_type;
    END IF;

    -- 4. VALIDATE DUPLICATES (Business Rule: Case Insensitive)
    -- Check if a facility with this name already exists (ignoring case).
    SELECT COUNT(*)
    INTO v_check_exists
    FROM Facility
    WHERE UPPER(name) = UPPER(v_clean_name);

    IF v_check_exists > 0 THEN
        RAISE e_duplicate;
    END IF;

    -- 5. GENERATE NEW ID (Without Sequences)
    -- "Get the maximum existing ID. If none exists (NULL), assume 0. Add 1."
    -- Matches Slide 22 logic (NVL)
    SELECT NVL(MAX(id), 0) + 1
    INTO v_new_id
    FROM Facility;

    -- 6. INSERT
    INSERT INTO Facility (id, facility_type_id, name, address, latitude, longitude)
    VALUES (v_new_id, p_facility_type_id, v_clean_name, p_address, p_latitude, p_longitude);

    -- Return the generated ID so the caller knows what it was.
    RETURN v_new_id;

EXCEPTION
    -- Custom Error Handling (-20000 to -20999 range as per Slide 10)
    WHEN e_duplicate THEN
        RAISE_APPLICATION_ERROR(-20001, 'Facility already exists: ' || v_clean_name);

    WHEN e_invalid_type THEN
        RAISE_APPLICATION_ERROR(-20002, 'Invalid Facility Type ID: ' || p_facility_type_id);

    WHEN e_null_input THEN
        RAISE_APPLICATION_ERROR(-20003, 'Facility Name and Type cannot be null.');

    -- Generic Handling (Safety Net)
    -- Updated to match Slide 17 format strictly
    WHEN OTHERS THEN
        RAISE_APPLICATION_ERROR(-20000, SQLCODE || ':' || SQLERRM);
END;
/


-----------------ANONYMOUS BLOCKS-------------------------

SET SERVEROUTPUT ON;

DECLARE
    v_generated_id NUMBER;
    v_test_name    CONSTANT VARCHAR2(50) := 'Test Station';
    v_dirty_name   CONSTANT VARCHAR2(50) := '   TEST   Station   '; -- Same as above, but "dirty"
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== STARTING USBD35 TESTS ===');

    -- ======================================================
    -- TEST 1: HAPPY PATH (Valid Insertion)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('1. Valid Insertion Test...');

    -- Assuming Facility Type ID 1 exists (Station).
    v_generated_id := fncRegisterFacility(1, v_test_name, 'Street X', '41.0', '-8.0');

    DBMS_OUTPUT.PUT_LINE('   SUCCESS! Facility created with ID: ' || v_generated_id);
    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

    -- ======================================================
    -- TEST 2: DUPLICATES (Insertion of same "dirty" name)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('2. Duplicate Test (Case/Space Insensitive)...');
    DBMS_OUTPUT.PUT_LINE('   Attempting to insert: "' || v_dirty_name || '"');

    BEGIN
        v_generated_id := fncRegisterFacility(1, v_dirty_name, 'Street Y', '42.0', '-9.0');
        DBMS_OUTPUT.PUT_LINE('   FAILURE: The function allowed inserting a duplicate!');
    EXCEPTION
        WHEN OTHERS THEN
            -- Check if it caught our -20001 error
            IF SQLCODE = -20001 THEN
                DBMS_OUTPUT.PUT_LINE('   SUCCESS! Error detected correctly.');
                -- Matching Slide 17 format for output log as well
                DBMS_OUTPUT.PUT_LINE('   Error: ' || SQLCODE || ':' || SQLERRM);
            ELSE
                DBMS_OUTPUT.PUT_LINE('   UNEXPECTED ERROR: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;
    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

    -- ======================================================
    -- TEST 3: INVALID TYPE (Referential Integrity)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('3. Non-existent Facility Type Test...');

    BEGIN
        -- Attempt to insert with Type 99999 (which should not exist)
        v_generated_id := fncRegisterFacility(99999, 'Ghost Station', 'Street Z', '0', '0');
        DBMS_OUTPUT.PUT_LINE('   FAILURE: The function accepted an invalid Type ID!');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('   SUCCESS! Invalid type rejected.');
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