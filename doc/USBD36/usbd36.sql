CREATE OR REPLACE FUNCTION fn_usbd36_add_building (
    p_facility_id      IN Building.facility_id%TYPE,
    p_building_type_id IN Building.building_type_id%TYPE
) RETURN Building.id%TYPE
    IS
    v_count  NUMBER;                 -- Auxiliary variable used for existence checks
    v_new_id Building.id%TYPE;       -- New primary key value for Building (generated with MAX+1)
BEGIN
    -------------------------------------------------------------------------
    -- 1) Input validation
    --    Validate mandatory parameters to avoid NULL values and provide
    --    controlled error messages instead of generic database errors.
    -------------------------------------------------------------------------
    IF p_facility_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'USBD36: facility_id cannot be NULL');
    END IF;

    IF p_building_type_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'USBD36: building_type_id cannot be NULL');
    END IF;

    -------------------------------------------------------------------------
    -- 2) Check if the referenced Facility exists
    --    This prevents foreign key violations and allows a clear error message.
    -------------------------------------------------------------------------
    SELECT COUNT(*) INTO v_count
    FROM Facility
    WHERE id = p_facility_id;

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(
                -20003,
                'USBD36: facility does not exist (id=' || p_facility_id || ')'
        );
    END IF;

    -------------------------------------------------------------------------
    -- 3) Check if the referenced Building_Type exists
    -------------------------------------------------------------------------
    SELECT COUNT(*) INTO v_count
    FROM Building_Type
    WHERE id = p_building_type_id;

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(
                -20004,
                'USBD36: building_type does not exist (id=' || p_building_type_id || ')'
        );
    END IF;

    -------------------------------------------------------------------------
    -- 4) Generate a new Building identifier
    --    Sequences were not covered in the course, so MAX(id)+1 is used.
    -------------------------------------------------------------------------
    SELECT NVL(MAX(id), 0) + 1
    INTO v_new_id
    FROM Building;

    -------------------------------------------------------------------------
    -- 5) Insert the new Building
    -------------------------------------------------------------------------
    INSERT INTO Building (id, facility_id, building_type_id)
    VALUES (v_new_id, p_facility_id, p_building_type_id);

    -------------------------------------------------------------------------
    -- 6) Commit the transaction and return the new identifier
    --    The function represents an atomic operation ("add building"),
    --    so the transaction is completed here.
    -------------------------------------------------------------------------
    COMMIT;
    RETURN v_new_id;

EXCEPTION
    -------------------------------------------------------------------------
    -- Handle rare primary key collisions caused by concurrent inserts
    -------------------------------------------------------------------------
    WHEN DUP_VAL_ON_INDEX THEN
        ROLLBACK;
        RAISE_APPLICATION_ERROR(
                -20005,
                'USBD36: duplicated ID while creating building'
        );

    -------------------------------------------------------------------------
    -- Any other error: rollback all changes made by this function and re-raise
    -------------------------------------------------------------------------
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/

------------------------------------------------------------
-- TEST 1 : HAPPY PATH
-- Existing Facility + Existing Building_Type
------------------------------------------------------------
DECLARE
    v_facility_id      Facility.id%TYPE;
    v_building_type_id Building_Type.id%TYPE;
    v_expected_id      Building.id%TYPE;
    v_returned_id      Building.id%TYPE;
    v_count            NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1 - HAPPY PATH');

    -- Get existing data (NO setup inserts allowed)
    SELECT MIN(id) INTO v_facility_id FROM Facility;
    SELECT MIN(id) INTO v_building_type_id FROM Building_Type;

    -- Calculate expected ID BEFORE function execution
    SELECT NVL(MAX(id),0) + 1 INTO v_expected_id FROM Building;

    -- Execute function
    v_returned_id := fn_usbd36_add_building(v_facility_id, v_building_type_id);

    -- Validate returned ID
    IF v_returned_id <> v_expected_id THEN
        RAISE_APPLICATION_ERROR(-21001,
                                'TEST 1 FAILED: returned ID ('||v_returned_id||
                                ') is different from expected ('||v_expected_id||')');
    END IF;

    -- Validate actual insertion
    SELECT COUNT(*) INTO v_count
    FROM Building
    WHERE id = v_returned_id
      AND facility_id = v_facility_id
      AND building_type_id = v_building_type_id;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-21002,
                                'TEST 1 FAILED: building was not correctly inserted');
    END IF;

    DBMS_OUTPUT.PUT_LINE('TEST 1 OK');

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-21003,
                                'TEST 1 NOT EXECUTED: database has no Facility or Building_Type');
END;
/
------------------------------------------------------------

------------------------------------------------------------
-- TEST 2 : NON-EXISTING FACILITY (-20003)
------------------------------------------------------------
DECLARE
    v_invalid_facility  Facility.id%TYPE;
    v_building_type_id Building_Type.id%TYPE;
    v_dummy             Building.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 2 - NON-EXISTING FACILITY');

    -- Generate an invalid facility id
    SELECT NVL(MAX(id),0) + 1 INTO v_invalid_facility FROM Facility;
    SELECT MIN(id) INTO v_building_type_id FROM Building_Type;

    BEGIN
        v_dummy := fn_usbd36_add_building(v_invalid_facility, v_building_type_id);
        RAISE_APPLICATION_ERROR(-21101,
                                'TEST 2 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20003 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 2 OK');
            ELSE
                RAISE_APPLICATION_ERROR(-21102,
                                        'TEST 2 FAILED: unexpected error: '||SQLERRM);
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-21103,
                                'TEST 2 NOT EXECUTED: database has no Building_Type');
END;
/
------------------------------------------------------------

------------------------------------------------------------
-- TEST 3 : NON-EXISTING BUILDING_TYPE (-20004)
------------------------------------------------------------
DECLARE
    v_facility_id      Facility.id%TYPE;
    v_invalid_type     Building_Type.id%TYPE;
    v_dummy            Building.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 3 - NON-EXISTING BUILDING_TYPE');

    SELECT MIN(id) INTO v_facility_id FROM Facility;
    SELECT NVL(MAX(id),0) + 1 INTO v_invalid_type FROM Building_Type;

    BEGIN
        v_dummy := fn_usbd36_add_building(v_facility_id, v_invalid_type);
        RAISE_APPLICATION_ERROR(-21201,
                                'TEST 3 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20004 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 3 OK');
            ELSE
                RAISE_APPLICATION_ERROR(-21202,
                                        'TEST 3 FAILED: unexpected error: '||SQLERRM);
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-21203,
                                'TEST 3 NOT EXECUTED: database has no Facility');
END;
/
------------------------------------------------------------

------------------------------------------------------------
-- TEST 4 : NULL FACILITY_ID (-20001)
------------------------------------------------------------
DECLARE
    v_building_type_id Building_Type.id%TYPE;
    v_dummy            Building.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 4 - NULL FACILITY_ID');

    SELECT MIN(id) INTO v_building_type_id FROM Building_Type;

    BEGIN
        v_dummy := fn_usbd36_add_building(NULL, v_building_type_id);
        RAISE_APPLICATION_ERROR(-21301,
                                'TEST 4 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20001 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 4 OK');
            ELSE
                RAISE_APPLICATION_ERROR(-21302,
                                        'TEST 4 FAILED: unexpected error: '||SQLERRM);
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-21303,
                                'TEST 4 NOT EXECUTED: database has no Building_Type');
END;
/
------------------------------------------------------------

------------------------------------------------------------
-- TEST 5 : NULL BUILDING_TYPE_ID (-20002)
------------------------------------------------------------
DECLARE
    v_facility_id Facility.id%TYPE;
    v_dummy       Building.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 5 - NULL BUILDING_TYPE_ID');

    SELECT MIN(id) INTO v_facility_id FROM Facility;

    BEGIN
        v_dummy := fn_usbd36_add_building(v_facility_id, NULL);
        RAISE_APPLICATION_ERROR(-21401,
                                'TEST 5 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20002 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 5 OK');
            ELSE
                RAISE_APPLICATION_ERROR(-21402,
                                        'TEST 5 FAILED: unexpected error: '||SQLERRM);
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-21403,
                                'TEST 5 NOT EXECUTED: database has no Facility');
END;
/
------------------------------------------------------------

------------------------------------------------------------
-- TEST 6 : DUPLICATE ID (logical concurrency simulation)
------------------------------------------------------------
DECLARE
    v_facility_id      Facility.id%TYPE;
    v_building_type_id Building_Type.id%TYPE;
    v_first_id         Building.id%TYPE;
    v_second_id        Building.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 6 - DUPLICATE ID HANDLING');

    SELECT MIN(id) INTO v_facility_id FROM Facility;
    SELECT MIN(id) INTO v_building_type_id FROM Building_Type;

    -- First insertion (should succeed)
    v_first_id := fn_usbd36_add_building(v_facility_id, v_building_type_id);

    -- Immediate second insertion (may or may not collide, depending on concurrency)
    BEGIN
        v_second_id := fn_usbd36_add_building(v_facility_id, v_building_type_id);
        DBMS_OUTPUT.PUT_LINE(
                'TEST 6 INFO: second insertion also succeeded (no collision occurred)');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20005 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 6 OK: duplicate ID correctly handled');
            ELSE
                RAISE_APPLICATION_ERROR(-21501,
                                        'TEST 6 FAILED: unexpected error: '||SQLERRM);
            END IF;
    END;
END;
/
------------------------------------------------------------

BEGIN
    DBMS_OUTPUT.PUT_LINE('ALL USBD36 TESTS FINISHED');
END;
/
