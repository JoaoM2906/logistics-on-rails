CREATE OR REPLACE FUNCTION fncRegisterFacility (
    p_facility_type_id IN Facility.facility_type_id%TYPE,
    p_name             IN Facility.name%TYPE,
    p_address          IN Facility.address%TYPE,
    p_latitude         IN Facility.latitude%TYPE,
    p_longitude        IN Facility.longitude%TYPE
) RETURN Facility.id%TYPE
IS
    v_count      NUMBER;              -- Auxiliary counter for existence/duplicate checks
    v_new_id     Facility.id%TYPE;    -- New Facility PK (generated with MAX+1)
    v_clean_name Facility.name%TYPE;  -- Normalized name (trim + collapse spaces)
BEGIN

      -- 1) Input validation (controlled errors)

     IF p_facility_type_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'USBD35: facility_type_id cannot be NULL');
    END IF;

    IF p_name IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'USBD35: name cannot be NULL');
    END IF;

    IF p_address IS NULL THEN
        RAISE_APPLICATION_ERROR(-20003, 'USBD35: address cannot be NULL');
    END IF;

    IF p_latitude IS NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'USBD35: latitude cannot be NULL');
    END IF;

    IF p_longitude IS NULL THEN
        RAISE_APPLICATION_ERROR(-20005, 'USBD35: longitude cannot be NULL');
    END IF;


       -- 2) Normalize name (case + space insensitive requirement)
       -- Example: "  Viana  Do   Castelo " -> "Viana Do Castelo"

        v_clean_name := TRIM(REGEXP_REPLACE(p_name, '\s+', ' '));

    IF v_clean_name IS NULL THEN
        RAISE_APPLICATION_ERROR(-20006, 'USBD35: name cannot be empty');
    END IF;


    -- 3) Validate foreign key: Facility_Type must exist

    SELECT COUNT(*) INTO v_count
    FROM Facility_Type
    WHERE id = p_facility_type_id;

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20007, 'USBD35: facility type does not exist (id=' || p_facility_type_id || ')');
    END IF;


     -- 4) Duplicate validation: case + space insensitive
     -- Compare normalized DB value vs normalized input

    SELECT COUNT(*) INTO v_count
    FROM Facility
    WHERE UPPER(TRIM(REGEXP_REPLACE(name, '\s+', ' ')))
          = UPPER(TRIM(REGEXP_REPLACE(p_name, '\s+', ' ')));

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20008, 'USBD35: facility name already exists: ' || v_clean_name);
    END IF;


    -- 5) Generate ID without sequences (MAX+1)

    SELECT NVL(MAX(id), 0) + 1
    INTO v_new_id
    FROM Facility;



    -- 6) Insert and commit (atomic operation)

    INSERT INTO Facility (id, facility_type_id, name, address, latitude, longitude)
    VALUES (v_new_id, p_facility_type_id, v_clean_name, p_address, p_latitude, p_longitude);

    COMMIT;
    RETURN v_new_id;


EXCEPTION
    -- Rare concurrency case: MAX+1 collision on PK
       WHEN DUP_VAL_ON_INDEX THEN
        ROLLBACK;
        RAISE_APPLICATION_ERROR(-20009, 'USBD35: duplicated ID while creating facility');


    -- Any other error: rollback and re-raise

        WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/


-----------------ANONYMOUS BLOCKS-------------------------

SET SERVEROUTPUT ON;

DECLARE
    v_type_id            Facility_Type.id%TYPE;
    v_expected_new_id    Facility.id%TYPE;

    v_name_clean         Facility.name%TYPE;
    v_name_dirty         Facility.name%TYPE;

    v_created_id         Facility.id%TYPE;
    v_count              NUMBER;

    v_db_name            Facility.name%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== STARTING USBD35 TESTS ===');

    ------------------------------------------------------------
    -- Fetch existing Facility_Type ID (no assumptions like "type id = 1")
    ------------------------------------------------------------
    SELECT MIN(id) INTO v_type_id FROM Facility_Type;

    ------------------------------------------------------------
    -- Prepare a deterministic, unique name without SYSDATE or setup inserts:
    -- use next Facility id (MAX+1) as part of the name.
    ------------------------------------------------------------
    SELECT NVL(MAX(id), 0) + 1 INTO v_expected_new_id FROM Facility;

    v_name_clean := 'USBD35 Test Facility ' || v_expected_new_id;
    v_name_dirty := '   usbd35   TEST    facility   ' || v_expected_new_id || '   '; -- same logical name, dirty spaces/case


    -- ======================================================
    -- TEST 1: HAPPY PATH (Valid Insertion)
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('TEST 1 - HAPPY PATH');

    v_created_id := fncRegisterFacility(
        p_facility_type_id => v_type_id,
        p_name             => v_name_clean,
        p_address          => 'Street X',
        p_latitude         => 41.0,
        p_longitude        => -8.0
    );

    -- Validate returned ID equals expected MAX+1 computed before call
    IF v_created_id <> v_expected_new_id THEN
        RAISE_APPLICATION_ERROR(-26001,'TEST 1 FAILED: returned id ('||v_created_id||') differs from expected ('||v_expected_new_id||')');
    END IF;

    -- Validate row exists
    SELECT COUNT(*) INTO v_count
    FROM Facility
    WHERE id = v_created_id;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-26002, 'TEST 1 FAILED: facility row not found after insertion');
    END IF;

    -- Validate name was normalized in DB (trim + collapse spaces)
    SELECT name INTO v_db_name
    FROM Facility
    WHERE id = v_created_id;

    IF v_db_name <> TRIM(REGEXP_REPLACE(v_name_clean, '\s+', ' ')) THEN
        RAISE_APPLICATION_ERROR(-26003, 'TEST 1 FAILED: stored name is not normalized as expected');
    END IF;

    DBMS_OUTPUT.PUT_LINE('   OK: Facility created with ID: ' || v_created_id);

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');


    -- ======================================================
    -- TEST 2: DUPLICATE (case + space insensitive)
    -- Uses dirty name that should match the already inserted one.
    -- ======================================================
     DBMS_OUTPUT.PUT_LINE('TEST 2 - DUPLICATE (CASE + SPACE INSENSITIVE)');

    BEGIN
        -- Attempt to insert the same logical name with different casing/spaces
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => v_type_id,
                p_name             => v_name_dirty,
                p_address          => 'Street Y',
                p_latitude         => 42.0,
                p_longitude        => -9.0
            );

            RAISE_APPLICATION_ERROR(-26004, 'TEST 2 FAILED: duplicate was allowed');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20008 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: Duplicate rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26005, 'TEST 2 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');



    -- ======================================================
     -- TEST 3: INVALID TYPE (non-existing Facility_Type) -> -20007
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('TEST 3 - INVALID FACILITY TYPE');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => 999999,
                p_name             => 'Ghost Facility ' || v_expected_new_id,
                p_address          => 'Street Z',
                p_latitude         => 0.0,
                p_longitude        => 0.0
            );

            RAISE_APPLICATION_ERROR(-26006, 'TEST 3 FAILED: invalid type was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20007 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: Invalid type rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26007, 'TEST 3 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

     -- ======================================================
      -- TEST 4: NULL facility_type_id -> -20001
    -- ======================================================

        DBMS_OUTPUT.PUT_LINE('TEST 4 - NULL facility_type_id');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => NULL,
                p_name             => 'X',
                p_address          => 'Y',
                p_latitude         => 1.0,
                p_longitude        => 1.0
            );

            RAISE_APPLICATION_ERROR(-26008, 'TEST 4 FAILED: NULL facility_type_id was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20001 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: NULL facility_type_id rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26009, 'TEST 4 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

    -- ======================================================
      -- TEST 5: NULL name -> -20002
    -- ======================================================

    DBMS_OUTPUT.PUT_LINE('TEST 5 - NULL name');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => v_type_id,
                p_name             => NULL,
                p_address          => 'Y',
                p_latitude         => 1.0,
                p_longitude        => 1.0
            );

            RAISE_APPLICATION_ERROR(-26010, 'TEST 5 FAILED: NULL name was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: NULL name rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26011, 'TEST 5 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');


    -- ======================================================
      -- TEST 6: Name becomes empty after trimming -> -20006
    -- ======================================================

    DBMS_OUTPUT.PUT_LINE('TEST 6 - EMPTY name after normalization');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => v_type_id,
                p_name             => '     ',
                p_address          => 'Y',
                p_latitude         => 1.0,
                p_longitude        => 1.0
            );

            RAISE_APPLICATION_ERROR(-26012, 'TEST 6 FAILED: empty name was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20006 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: Empty name rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26013, 'TEST 6 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');


    -- ======================================================
       -- TEST 7: NULL address -> -20003
    -- ======================================================


    DBMS_OUTPUT.PUT_LINE('TEST 7 - NULL address');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => v_type_id,
                p_name             => 'Addr Null ' || v_expected_new_id,
                p_address          => NULL,
                p_latitude         => 1.0,
                p_longitude        => 1.0
            );

            RAISE_APPLICATION_ERROR(-26014, 'TEST 7 FAILED: NULL address was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20003 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: NULL address rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26015, 'TEST 7 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');

    -- ======================================================
         -- TEST 8: NULL latitude -> -20004
    -- ======================================================

    DBMS_OUTPUT.PUT_LINE('TEST 8 - NULL latitude');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => v_type_id,
                p_name             => 'Lat Null ' || v_expected_new_id,
                p_address          => 'X',
                p_latitude         => NULL,
                p_longitude        => 1.0
            );

            RAISE_APPLICATION_ERROR(-26016, 'TEST 8 FAILED: NULL latitude was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20004 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: NULL latitude rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26017, 'TEST 8 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');


    -- ======================================================
    -- TEST 9: NULL longitude -> -20005
    -- ======================================================

    DBMS_OUTPUT.PUT_LINE('TEST 9 - NULL longitude');

    BEGIN
        DECLARE
        v_dummy Facility.id%TYPE;
            BEGIN
            v_dummy := fncRegisterFacility(
                p_facility_type_id => v_type_id,
                p_name             => 'Lon Null ' || v_expected_new_id,
                p_address          => 'X',
                p_latitude         => 1.0,
                p_longitude        => NULL
            );

            RAISE_APPLICATION_ERROR(-26018, 'TEST 9 FAILED: NULL longitude was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20005 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: NULL longitude rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-26019, 'TEST 9 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;

    DBMS_OUTPUT.PUT_LINE('----------------------------------------');


    -- ======================================================
    -- FINAL CLEANUP
    -- Function committed, so we must delete the inserted row explicitly.
    -- ======================================================

DELETE FROM Facility WHERE id = v_created_id;
COMMIT;

DBMS_OUTPUT.PUT_LINE('=== END OF TESTS (CLEANUP DONE) ===');

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        -- Happens if Facility_Type has no rows (tests cannot run)
        RAISE_APPLICATION_ERROR(-26020, 'TESTS NOT EXECUTED: Facility_Type table has no rows');
END;
/