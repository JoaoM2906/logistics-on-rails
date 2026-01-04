CREATE OR REPLACE FUNCTION fn_usbd44_add_segment_to_line (
    p_rail_line_id     IN Line_Segment.rail_line_id%TYPE,
    p_track_type_id    IN Line_Segment.track_type_id%TYPE,
    p_electrified      IN Line_Segment.electrified%TYPE, -- expected values: 0 (no) or 1 (yes)
    p_max_weight       IN Line_Segment.max_weight%TYPE,
    p_max_speed        IN Line_Segment.max_speed%TYPE,
    p_length           IN Line_Segment.length%TYPE,
    p_sequence_order   IN Line_Segment.sequence_order%TYPE,
    p_has_siding       IN NUMBER, -- expected values: 0 (no) or 1 (yes)
    p_siding_position  IN Siding.siding_position%TYPE DEFAULT NULL,
    p_siding_length    IN Siding.siding_length%TYPE   DEFAULT NULL
) RETURN Line_Segment.id%TYPE
    IS
    v_count  NUMBER;                 -- Auxiliary counter for existence checks
    v_new_id Line_Segment.id%TYPE;   -- New primary key value for Line_Segment (generated with MAX+1)
BEGIN
    -------------------------------------------------------------------------
    -- 1) Validate mandatory inputs (defensive programming)
    --    Even if the schema has NOT NULL constraints, validating here allows
    --    us to raise controlled, meaningful error messages for the user story.
    -------------------------------------------------------------------------
    IF p_rail_line_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20011, 'USBD44: rail_line_id cannot be NULL');
    END IF;

    IF p_track_type_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20012, 'USBD44: track_type_id cannot be NULL');
    END IF;

    -- electrified is modeled as NUMBER(1); we enforce the allowed domain (0/1)
    IF p_electrified IS NULL OR p_electrified NOT IN (0,1) THEN
        RAISE_APPLICATION_ERROR(-20013, 'USBD44: electrified must be 0 or 1');
    END IF;

    -- Basic numeric domain validations (business-safe, input-dependent)
    IF p_max_weight IS NULL OR p_max_weight <= 0 THEN
        RAISE_APPLICATION_ERROR(-20014, 'USBD44: max_weight must be > 0');
    END IF;

    IF p_max_speed IS NULL OR p_max_speed <= 0 THEN
        RAISE_APPLICATION_ERROR(-20015, 'USBD44: max_speed must be > 0');
    END IF;

    IF p_length IS NULL OR p_length <= 0 THEN
        RAISE_APPLICATION_ERROR(-20016, 'USBD44: length must be > 0');
    END IF;

    IF p_sequence_order IS NULL OR p_sequence_order <= 0 THEN
        RAISE_APPLICATION_ERROR(-20017, 'USBD44: sequence_order must be > 0');
    END IF;

    -- has_siding is a flag, so we restrict it to 0/1
    IF p_has_siding IS NULL OR p_has_siding NOT IN (0,1) THEN
        RAISE_APPLICATION_ERROR(-20018, 'USBD44: has_siding must be 0 or 1');
    END IF;

    -------------------------------------------------------------------------
    -- 2) Check that referenced entities exist
    --    This avoids generic FK errors (ORA-02291) and produces clearer output.
    -------------------------------------------------------------------------
    SELECT COUNT(*) INTO v_count
    FROM RailLine
    WHERE id = p_rail_line_id;

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20019, 'USBD44: rail line not found (id=' || p_rail_line_id || ')');
    END IF;

    SELECT COUNT(*) INTO v_count
    FROM Track_Type
    WHERE id = p_track_type_id;

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20020, 'USBD44: track type not found (id=' || p_track_type_id || ')');
    END IF;

    -------------------------------------------------------------------------
    -- 3) If a siding is requested, validate siding parameters
    --    The user story requires that if the segment has a siding, it must also
    --    be added. Therefore, we ensure all siding details are present and valid.
    -------------------------------------------------------------------------
    IF p_has_siding = 1 THEN
        IF p_siding_position IS NULL OR p_siding_position <= 0 THEN
            RAISE_APPLICATION_ERROR(-20022, 'USBD44: siding_position is required and must be > 0');
        END IF;

        IF p_siding_length IS NULL OR p_siding_length <= 0 THEN
            RAISE_APPLICATION_ERROR(-20023, 'USBD44: siding_length is required and must be > 0');
        END IF;

        -- Coherence checks: siding must be placed within the segment length
        IF p_siding_position > p_length THEN
            RAISE_APPLICATION_ERROR(-20024, 'USBD44: siding_position cannot be greater than segment length');
        END IF;

        IF p_siding_length > p_length THEN
            RAISE_APPLICATION_ERROR(-20025, 'USBD44: siding_length cannot be greater than segment length');
        END IF;
    END IF;

    -------------------------------------------------------------------------
    -- 4) Generate a new Line_Segment id without sequences (MAX+1)
    --    This follows the course constraints (sequences were not covered).
    -------------------------------------------------------------------------
    SELECT NVL(MAX(id), 0) + 1
    INTO v_new_id
    FROM Line_Segment;

    -------------------------------------------------------------------------
    -- 5) Insert the segment (and the siding if requested)
    --    Both inserts are executed in the same transaction. If anything fails,
    --    the exception handler performs a ROLLBACK and re-raises the error.
    -------------------------------------------------------------------------
    INSERT INTO Line_Segment (
        id, track_type_id, rail_line_id, electrified,
        max_weight, max_speed, length, sequence_order
    ) VALUES (
                 v_new_id, p_track_type_id, p_rail_line_id, p_electrified,
                 p_max_weight, p_max_speed, p_length, p_sequence_order
             );

    -- If the segment has a siding, the siding must also be inserted
    IF p_has_siding = 1 THEN
        INSERT INTO Siding (line_segment_id, siding_position, siding_length)
        VALUES (v_new_id, p_siding_position, p_siding_length);
    END IF;

    -------------------------------------------------------------------------
    -- 6) Commit and return the newly created segment id
    -------------------------------------------------------------------------
    COMMIT;
    RETURN v_new_id;

EXCEPTION
    -------------------------------------------------------------------------
    -- If MAX+1 collided (rare concurrency case), map it to a controlled error.
    -------------------------------------------------------------------------
    WHEN DUP_VAL_ON_INDEX THEN
        ROLLBACK;
        RAISE_APPLICATION_ERROR(-20021, 'USBD44: ID duplicated while creating line segment');

    -------------------------------------------------------------------------
    -- Any other error: rollback what this function attempted and re-raise.
    -------------------------------------------------------------------------
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/
SET SERVEROUTPUT ON;

------------------------------------------------------------
-- NOTE:
-- The function fn_usbd44_add_segment_to_line commits internally.
-- Therefore:
--  - Happy path tests must clean up inserted data manually.
--  - Error tests only validate the raised error codes.
------------------------------------------------------------


------------------------------------------------------------
-- TEST 1 : HAPPY PATH (NO SIDING)
------------------------------------------------------------
DECLARE
    v_rail_line_id    RailLine.id%TYPE;
    v_track_type_id   Track_Type.id%TYPE;
    v_expected_id     Line_Segment.id%TYPE;
    v_new_id          Line_Segment.id%TYPE;
    v_sequence_order  Line_Segment.sequence_order%TYPE;
    v_count           NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 1 - HAPPY PATH (NO SIDING)');

    -- Get existing data (NO setup inserts allowed)
    SELECT MIN(id) INTO v_rail_line_id FROM RailLine;
    SELECT MIN(id) INTO v_track_type_id FROM Track_Type;

    -- Choose a sequence_order that is likely free for this rail line
    SELECT NVL(MAX(sequence_order), 0) + 1
    INTO v_sequence_order
    FROM Line_Segment
    WHERE rail_line_id = v_rail_line_id;

    -- Expected ID before function execution
    SELECT NVL(MAX(id), 0) + 1 INTO v_expected_id FROM Line_Segment;

    v_new_id := fn_usbd44_add_segment_to_line(
            p_rail_line_id    => v_rail_line_id,
            p_track_type_id   => v_track_type_id,
            p_electrified     => 1,
            p_max_weight      => 1000,
            p_max_speed       => 120,
            p_length          => 5000,
            p_sequence_order  => v_sequence_order,
            p_has_siding      => 0
                );

    -- Validate returned ID
    IF v_new_id <> v_expected_id THEN
        RAISE_APPLICATION_ERROR(
                -24001,
                'TEST 1 FAILED: returned id ('||v_new_id||') differs from expected ('||v_expected_id||')'
        );
    END IF;

    -- Validate Line_Segment insertion
    SELECT COUNT(*) INTO v_count
    FROM Line_Segment
    WHERE id = v_new_id
      AND rail_line_id = v_rail_line_id
      AND track_type_id = v_track_type_id
      AND electrified = 1
      AND max_weight = 1000
      AND max_speed = 120
      AND length = 5000
      AND sequence_order = v_sequence_order;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-24002, 'TEST 1 FAILED: Line_Segment not inserted correctly');
    END IF;

    -- Ensure no siding was created
    SELECT COUNT(*) INTO v_count
    FROM Siding
    WHERE line_segment_id = v_new_id;

    IF v_count <> 0 THEN
        RAISE_APPLICATION_ERROR(-24003, 'TEST 1 FAILED: Siding should not exist');
    END IF;

    -- Cleanup (function committed)
    DELETE FROM Line_Segment WHERE id = v_new_id;
    COMMIT;

    DBMS_OUTPUT.PUT_LINE('TEST 1 OK');

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(
                -24004,
                'TEST 1 NOT EXECUTED: missing RailLine or Track_Type data'
        );
END;
/
------------------------------------------------------------


------------------------------------------------------------
-- TEST 2 : HAPPY PATH (WITH SIDING)
------------------------------------------------------------
DECLARE
    v_rail_line_id    RailLine.id%TYPE;
    v_track_type_id   Track_Type.id%TYPE;
    v_expected_id     Line_Segment.id%TYPE;
    v_new_id          Line_Segment.id%TYPE;
    v_sequence_order  Line_Segment.sequence_order%TYPE;
    v_count           NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 2 - HAPPY PATH (WITH SIDING)');

    SELECT MIN(id) INTO v_rail_line_id FROM RailLine;
    SELECT MIN(id) INTO v_track_type_id FROM Track_Type;

    SELECT NVL(MAX(sequence_order), 0) + 1
    INTO v_sequence_order
    FROM Line_Segment
    WHERE rail_line_id = v_rail_line_id;

    SELECT NVL(MAX(id), 0) + 1 INTO v_expected_id FROM Line_Segment;

    v_new_id := fn_usbd44_add_segment_to_line(
            p_rail_line_id    => v_rail_line_id,
            p_track_type_id   => v_track_type_id,
            p_electrified     => 0,
            p_max_weight      => 2000,
            p_max_speed       => 90,
            p_length          => 8000,
            p_sequence_order  => v_sequence_order,
            p_has_siding      => 1,
            p_siding_position => 3000,
            p_siding_length   => 600
                );

    IF v_new_id <> v_expected_id THEN
        RAISE_APPLICATION_ERROR(
                -24101,
                'TEST 2 FAILED: returned id ('||v_new_id||') differs from expected ('||v_expected_id||')'
        );
    END IF;

    -- Validate segment insertion
    SELECT COUNT(*) INTO v_count
    FROM Line_Segment
    WHERE id = v_new_id;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-24102, 'TEST 2 FAILED: Line_Segment not inserted');
    END IF;

    -- Validate siding insertion
    SELECT COUNT(*) INTO v_count
    FROM Siding
    WHERE line_segment_id = v_new_id
      AND siding_position = 3000
      AND siding_length = 600;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-24103, 'TEST 2 FAILED: Siding not inserted correctly');
    END IF;

    -- Cleanup (delete child first, then parent)
    DELETE FROM Siding WHERE line_segment_id = v_new_id;
    DELETE FROM Line_Segment WHERE id = v_new_id;
    COMMIT;

    DBMS_OUTPUT.PUT_LINE('TEST 2 OK');

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(
                -24104,
                'TEST 2 NOT EXECUTED: missing RailLine or Track_Type data'
        );
END;
/
------------------------------------------------------------


------------------------------------------------------------
-- TEST 3 : NON-EXISTING RAIL LINE (-20019)
------------------------------------------------------------
DECLARE
    v_invalid_rail_line RailLine.id%TYPE;
    v_track_type_id     Track_Type.id%TYPE;
    v_dummy             Line_Segment.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 3 - NON-EXISTING RAIL LINE');

    SELECT NVL(MAX(id), 0) + 1 INTO v_invalid_rail_line FROM RailLine;
    SELECT MIN(id) INTO v_track_type_id FROM Track_Type;

    BEGIN
        v_dummy := fn_usbd44_add_segment_to_line(
                p_rail_line_id    => v_invalid_rail_line,
                p_track_type_id   => v_track_type_id,
                p_electrified     => 1,
                p_max_weight      => 1000,
                p_max_speed       => 100,
                p_length          => 1000,
                p_sequence_order  => 1,
                p_has_siding      => 0
                   );
        RAISE_APPLICATION_ERROR(-24201, 'TEST 3 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20019 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 3 OK');
            ELSE
                RAISE_APPLICATION_ERROR(
                        -24202,
                        'TEST 3 FAILED: unexpected error: '||SQLERRM
                );
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(
                -24203,
                'TEST 3 NOT EXECUTED: missing Track_Type data'
        );
END;
/
------------------------------------------------------------


------------------------------------------------------------
-- TEST 4 : NON-EXISTING TRACK TYPE (-20020)
------------------------------------------------------------
DECLARE
    v_rail_line_id        RailLine.id%TYPE;
    v_invalid_track_type  Track_Type.id%TYPE;
    v_dummy               Line_Segment.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 4 - NON-EXISTING TRACK TYPE');

    SELECT MIN(id) INTO v_rail_line_id FROM RailLine;
    SELECT NVL(MAX(id), 0) + 1 INTO v_invalid_track_type FROM Track_Type;

    BEGIN
        v_dummy := fn_usbd44_add_segment_to_line(
                p_rail_line_id    => v_rail_line_id,
                p_track_type_id   => v_invalid_track_type,
                p_electrified     => 1,
                p_max_weight      => 1000,
                p_max_speed       => 100,
                p_length          => 1000,
                p_sequence_order  => 1,
                p_has_siding      => 0
                   );
        RAISE_APPLICATION_ERROR(-24301, 'TEST 4 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20020 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 4 OK');
            ELSE
                RAISE_APPLICATION_ERROR(
                        -24302,
                        'TEST 4 FAILED: unexpected error: '||SQLERRM
                );
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(
                -24303,
                'TEST 4 NOT EXECUTED: missing RailLine data'
        );
END;
/
------------------------------------------------------------


------------------------------------------------------------
-- TEST 5 : HAS_SIDING = 1 BUT MISSING SIDING_POSITION (-20022)
------------------------------------------------------------
DECLARE
    v_rail_line_id   RailLine.id%TYPE;
    v_track_type_id  Track_Type.id%TYPE;
    v_dummy          Line_Segment.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 5 - MISSING SIDING_POSITION');

    SELECT MIN(id) INTO v_rail_line_id FROM RailLine;
    SELECT MIN(id) INTO v_track_type_id FROM Track_Type;

    BEGIN
        v_dummy := fn_usbd44_add_segment_to_line(
                p_rail_line_id    => v_rail_line_id,
                p_track_type_id   => v_track_type_id,
                p_electrified     => 1,
                p_max_weight      => 1000,
                p_max_speed       => 100,
                p_length          => 1000,
                p_sequence_order  => 1,
                p_has_siding      => 1,
                p_siding_position => NULL,
                p_siding_length   => 10
                   );
        RAISE_APPLICATION_ERROR(-24401, 'TEST 5 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20022 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 5 OK');
            ELSE
                RAISE_APPLICATION_ERROR(
                        -24402,
                        'TEST 5 FAILED: unexpected error: '||SQLERRM
                );
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(
                -24403,
                'TEST 5 NOT EXECUTED: missing RailLine/Track_Type data'
        );
END;
/
------------------------------------------------------------


------------------------------------------------------------
-- TEST 6 : HAS_SIDING = 1 BUT POSITION > LENGTH (-20024)
------------------------------------------------------------
DECLARE
    v_rail_line_id   RailLine.id%TYPE;
    v_track_type_id  Track_Type.id%TYPE;
    v_dummy          Line_Segment.id%TYPE;
BEGIN
    DBMS_OUTPUT.PUT_LINE('TEST 6 - SIDING_POSITION GREATER THAN LENGTH');

    SELECT MIN(id) INTO v_rail_line_id FROM RailLine;
    SELECT MIN(id) INTO v_track_type_id FROM Track_Type;

    BEGIN
        v_dummy := fn_usbd44_add_segment_to_line(
                p_rail_line_id    => v_rail_line_id,
                p_track_type_id   => v_track_type_id,
                p_electrified     => 1,
                p_max_weight      => 1000,
                p_max_speed       => 100,
                p_length          => 1000,
                p_sequence_order  => 1,
                p_has_siding      => 1,
                p_siding_position => 1500,
                p_siding_length   => 10
                   );
        RAISE_APPLICATION_ERROR(-24501, 'TEST 6 FAILED: expected error was not raised');
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20024 THEN
                DBMS_OUTPUT.PUT_LINE('TEST 6 OK');
            ELSE
                RAISE_APPLICATION_ERROR(
                        -24502,
                        'TEST 6 FAILED: unexpected error: '||SQLERRM
                );
            END IF;
    END;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(
                -24503,
                'TEST 6 NOT EXECUTED: missing RailLine/Track_Type data'
        );
END;
/
------------------------------------------------------------

BEGIN
    DBMS_OUTPUT.PUT_LINE('ALL USBD44 TESTS FINISHED');
END;
/
------------------------------------------------------------