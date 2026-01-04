-- USBD45 - As a Planner, I want to add a new line.A line must have at least one segment.


CREATE OR REPLACE FUNCTION addRailLine(
    p_origin_facility_id NUMBER,
    p_destination_facility_id NUMBER,
    p_owner_company_id NUMBER,
    p_gauge_id NUMBER,
    p_line_name VARCHAR2,
    p_track_type_id NUMBER,
    p_electrified NUMBER,
    p_max_weight NUMBER,
    p_max_speed NUMBER,
    p_length NUMBER
) RETURN NUMBER AS
    v_rail_line_id NUMBER(10);
    v_line_segment_id NUMBER(10);
    v_facility_count NUMBER;
    v_owner_count NUMBER;
    v_gauge_count NUMBER;
    v_track_type_count NUMBER;
BEGIN
    -- Validation
    IF p_origin_facility_id = p_destination_facility_id THEN
        raise_application_error(-20003, 'Origin and destination facilities must be different!');
    END IF;

    -- Validation
    SELECT COUNT(*) INTO v_facility_count
    FROM Facility
    WHERE id IN (p_origin_facility_id, p_destination_facility_id);

    IF v_facility_count < 2 THEN
        raise_application_error(-20004, 'Origin or destination facility does not exist!');
    END IF;

    -- Validation
    SELECT COUNT(*) INTO v_owner_count
    FROM Owner
    WHERE company_id = p_owner_company_id;

    IF v_owner_count = 0 THEN
        raise_application_error(-20005, 'Owner company does not exist!');
    END IF;

    -- Validation
    SELECT COUNT(*) INTO v_gauge_count
    FROM Gauge
    WHERE id = p_gauge_id;

    IF v_gauge_count = 0 THEN
        raise_application_error(-20006, 'Gauge does not exist!');
    END IF;

    -- Validation
    SELECT COUNT(*) INTO v_track_type_count
    FROM Track_Type
    WHERE id = p_track_type_id;

    IF v_track_type_count = 0 THEN
        raise_application_error(-20007, 'Track type does not exist!');
    END IF;

    -- Validation
    IF p_max_weight <= 0 OR p_max_speed <= 0 OR p_length < 0 THEN
        raise_application_error(-20008, 'Invalid segment parameters!');
    END IF;

    IF p_electrified NOT IN (0, 1) THEN
        raise_application_error(-20009, 'Electrified must be 0 or 1!');
    END IF;

    SELECT NVL(MAX(id), 0) + 1 INTO v_rail_line_id FROM RailLine;
    SELECT NVL(MAX(id), 0) + 1 INTO v_line_segment_id FROM Line_Segment;

    INSERT INTO RailLine (id, origin_facility_id, destination_facility_id,
                          owner_company_id, gauge_id, name)
    VALUES (v_rail_line_id, p_origin_facility_id, p_destination_facility_id,
            p_owner_company_id, p_gauge_id, p_line_name);

    INSERT INTO Line_Segment (id, track_type_id, rail_line_id, electrified,
                              max_weight, max_speed, length, sequence_order)
    VALUES (v_line_segment_id, p_track_type_id, v_rail_line_id, p_electrified,
            p_max_weight, p_max_speed, p_length, 1);

    RETURN v_rail_line_id;

EXCEPTION
    WHEN OTHERS THEN
        RAISE;
END addRailLine;
/

-----------------ANONYMOUS BLOCKS-------------------------


-- TEST 1: Add valid new rail line with segment
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 1: Add valid rail line ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 5,
        p_destination_facility_id => 30,
        p_owner_company_id => 1,
        p_gauge_id => 1,
        p_line_name => 'Ramal Campanhã - Braga',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => 120,
        p_length => 50000
    );
    DBMS_OUTPUT.PUT_LINE('SUCCESS: New rail line created with ID: ' || v_new_line_id);
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('FAILED: ' || SQLERRM);
END;
/

-- TEST 2: Same origin and destination
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 2: Same origin and destination ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 5,
        p_destination_facility_id => 5,
        p_owner_company_id => 1,
        p_gauge_id => 1,
        p_line_name => 'Invalid Line',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => 120,
        p_length => 50000
    );
    DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
END;
/

-- TEST 3: Non-existent origin facility
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 3: Non-existent origin facility ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 9999,
        p_destination_facility_id => 30,
        p_owner_company_id => 1,
        p_gauge_id => 1,
        p_line_name => 'Invalid Line',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => 120,
        p_length => 50000
    );
    DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
END;
/

-- TEST 4: Non-existent owner
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 4: Non-existent owner ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 5,
        p_destination_facility_id => 30,
        p_owner_company_id => 999,
        p_gauge_id => 1,
        p_line_name => 'Invalid Line',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => 120,
        p_length => 50000
    );
    DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
END;
/

-- TEST 5: Valid rail line
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 5: Another valid rail line ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 14,
        p_destination_facility_id => 18,
        p_owner_company_id => 1,
        p_gauge_id => 1,
        p_line_name => 'Ramal Ermesinde - Famalicão',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => 100,
        p_length => 25000
    );
    DBMS_OUTPUT.PUT_LINE('SUCCESS: New rail line created with ID: ' || v_new_line_id);
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('FAILED: ' || SQLERRM);
END;
/

-- TEST 6: Negative length
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 6: Negative length ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 5,
        p_destination_facility_id => 30,
        p_owner_company_id => 1,
        p_gauge_id => 1,
        p_line_name => 'Invalid Line',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => 120,
        p_length => -1000
    );
    DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
END;
/

-- TEST 7: Negative max_speed
DECLARE
    v_new_line_id NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('=== TEST 7: Negative max_speed ===');
    v_new_line_id := addRailLine(
        p_origin_facility_id => 5,
        p_destination_facility_id => 30,
        p_owner_company_id => 1,
        p_gauge_id => 1,
        p_line_name => 'Invalid Line',
        p_track_type_id => 2,
        p_electrified => 1,
        p_max_weight => 8000,
        p_max_speed => -50,
        p_length => 50000
    );
    DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
END;
/