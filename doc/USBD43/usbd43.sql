CREATE OR REPLACE FUNCTION fncRegisterElectricLocoModel (
    p_maker_name        IN Maker.name%TYPE,
    p_model_name        IN Locomotive_Model.model_name%TYPE,
    p_num_bogies        IN Locomotive_Model.num_bogies%TYPE,
    p_bogie_config      IN Locomotive_Model.bogie_config%TYPE,
    p_power             IN Locomotive_Model.power%TYPE,
    p_length            IN Locomotive_Model.length%TYPE,
    p_width             IN Locomotive_Model.width%TYPE,
    p_height            IN Locomotive_Model.height%TYPE,
    p_weight            IN Locomotive_Model.weight%TYPE,
    p_max_speed         IN Locomotive_Model.max_speed%TYPE,
    p_operational_speed IN Locomotive_Model.operational_speed%TYPE,
    p_traction          IN Locomotive_Model.traction%TYPE,
    p_voltage           IN Electric_Locomotive_Model.voltage%TYPE,
    p_frequency         IN Electric_Locomotive_Model.frequency%TYPE
) RETURN Locomotive_Model.id%TYPE
IS
    v_count        NUMBER;                     -- Auxiliary counter for validations
    v_new_id       Locomotive_Model.id%TYPE;   -- New PK generated with MAX+1
    v_maker_id     Maker.id%TYPE;              -- FK to Maker (resolved by name)
    v_type_id      Locomotive_Type.id%TYPE;    -- FK to Locomotive_Type (ELECTRIC)
    v_clean_maker  Maker.name%TYPE;            -- Normalized maker name
    v_clean_model  Locomotive_Model.model_name%TYPE; -- Normalized model name
BEGIN

     -- 1) Basic input validation
     -- Controlled errors instead of generic ORA- errors.

    IF p_maker_name IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'USBD43: maker_name cannot be NULL');
    END IF;

    IF p_model_name IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'USBD43: model_name cannot be NULL');
    END IF;

    IF p_num_bogies IS NULL OR p_num_bogies <= 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'USBD43: num_bogies must be > 0');
    END IF;

    IF p_bogie_config IS NULL THEN
        RAISE_APPLICATION_ERROR(-20004, 'USBD43: bogie_config cannot be NULL');
    END IF;

    IF p_power IS NULL OR p_power <= 0 THEN
        RAISE_APPLICATION_ERROR(-20005, 'USBD43: power must be > 0');
    END IF;

    IF p_length IS NULL OR p_length <= 0 THEN
        RAISE_APPLICATION_ERROR(-20006, 'USBD43: length must be > 0');
    END IF;

    IF p_width IS NULL OR p_width <= 0 THEN
        RAISE_APPLICATION_ERROR(-20007, 'USBD43: width must be > 0');
    END IF;

    IF p_height IS NULL OR p_height <= 0 THEN
        RAISE_APPLICATION_ERROR(-20008, 'USBD43: height must be > 0');
    END IF;

    IF p_weight IS NULL OR p_weight <= 0 THEN
        RAISE_APPLICATION_ERROR(-20009, 'USBD43: weight must be > 0');
    END IF;

    IF p_max_speed IS NULL OR p_max_speed <= 0 THEN
        RAISE_APPLICATION_ERROR(-20010, 'USBD43: max_speed must be > 0');
    END IF;

    IF p_operational_speed IS NULL OR p_operational_speed <= 0 THEN
        RAISE_APPLICATION_ERROR(-20011, 'USBD43: operational_speed must be > 0');
    END IF;

    -- Business rule: operational speed cannot exceed maximum speed
    IF p_operational_speed > p_max_speed THEN
        RAISE_APPLICATION_ERROR(-20012, 'USBD43: operational_speed cannot be greater than max_speed');
    END IF;

    IF p_traction IS NULL OR p_traction <= 0 THEN
        RAISE_APPLICATION_ERROR(-20013, 'USBD43: traction must be > 0');
    END IF;

    IF p_voltage IS NULL OR p_voltage <= 0 THEN
        RAISE_APPLICATION_ERROR(-20014, 'USBD43: voltage must be > 0');
    END IF;

    IF p_frequency IS NULL OR p_frequency <= 0 THEN
        RAISE_APPLICATION_ERROR(-20015, 'USBD43: frequency must be > 0');
    END IF;


    -- 2) Normalize maker and model names (case + space insensitive)

    v_clean_maker := TRIM(REGEXP_REPLACE(p_maker_name, '\s+', ' '));
    v_clean_model := TRIM(REGEXP_REPLACE(p_model_name, '\s+', ' '));

    IF v_clean_maker IS NULL THEN
        RAISE_APPLICATION_ERROR(-20016, 'USBD43: maker_name cannot be empty');
    END IF;

    IF v_clean_model IS NULL THEN
        RAISE_APPLICATION_ERROR(-20017, 'USBD43: model_name cannot be empty');
    END IF;


    -- 3) Resolve Maker (Information Expert: we validate, we do NOT create it)

    SELECT COUNT(*) INTO v_count
    FROM Maker
    WHERE UPPER(TRIM(REGEXP_REPLACE(name, '\s+', ' ')))
          = UPPER(v_clean_maker);

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20018, 'USBD43: maker not found: ' || v_clean_maker);
    END IF;

    SELECT id INTO v_maker_id
    FROM Maker
    WHERE UPPER(TRIM(REGEXP_REPLACE(name, '\s+', ' ')))
          = UPPER(v_clean_maker);


    -- 4) Resolve Locomotive_Type = 'ELECTRIC' (strict label)
    -- The function assumes the type already exists (Information Expert).

    SELECT COUNT(*) INTO v_count
    FROM Locomotive_Type
    WHERE UPPER(name) = 'ELECTRIC';

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20019,'USBD43: locomotive type "ELECTRIC" not found');
    END IF;

    SELECT id INTO v_type_id
    FROM Locomotive_Type
    WHERE UPPER(name) = 'ELECTRIC';


    -- 5) Duplicate validation (same maker + same model, case/space insensitive)

    SELECT COUNT(*) INTO v_count
    FROM Locomotive_Model
    WHERE maker_id = v_maker_id
        AND UPPER(TRIM(REGEXP_REPLACE(model_name, '\s+', ' '))) = UPPER(v_clean_model);

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20020, 'USBD43: locomotive model already exists: ' || v_clean_model);
    END IF;


    -- 6) Generate new identifier (no sequences allowed)

    SELECT NVL(MAX(id), 0) + 1
    INTO v_new_id
    FROM Locomotive_Model;


    -- 7) Insert parent row (Locomotive_Model)

    INSERT INTO Locomotive_Model (id, maker_id, locomotive_type_id, model_name,num_bogies, bogie_config, power, length, width, height,weight, max_speed, operational_speed, traction)
    VALUES ( v_new_id, v_maker_id, v_type_id, v_clean_model, p_num_bogies, p_bogie_config, p_power, p_length, p_width, p_height, p_weight, p_max_speed, p_operational_speed, p_traction);


    -- 8) Insert child row (Electric_Locomotive_Model)

    INSERT INTO Electric_Locomotive_Model (locomotive_model_id, voltage, frequency)
    VALUES (v_new_id, p_voltage, p_frequency);

    COMMIT;
    RETURN v_new_id;


EXCEPTION
    -- Rare concurrency case (MAX+1 collision)
   WHEN DUP_VAL_ON_INDEX THEN
        ROLLBACK;
        RAISE_APPLICATION_ERROR(-20021,'USBD43: duplicated ID while creating electric locomotive model');

     -- Any other error: rollback everything done by this function
WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/


-----------------ANONYMOUS BLOCKS-------------------------

SET SERVEROUTPUT ON;

DECLARE
    v_maker_name    Maker.name%TYPE;
    v_maker_id      Maker.id%TYPE;

    v_expected_id   Locomotive_Model.id%TYPE;
    v_new_id        Locomotive_Model.id%TYPE;

    v_model_clean   Locomotive_Model.model_name%TYPE;
    v_model_dirty   Locomotive_Model.model_name%TYPE;

    v_count         NUMBER;
BEGIN
    ------------------------------------------------------------
    -- Fetch an existing Maker (no hardcoded names)
    ------------------------------------------------------------
    SELECT name, id
    INTO v_maker_name, v_maker_id
    FROM Maker
    WHERE id = (SELECT MIN(id) FROM Maker);

    ------------------------------------------------------------
    -- Prepare deterministic unique model name (no SYSDATE)
    ------------------------------------------------------------
    SELECT NVL(MAX(id), 0) + 1 INTO v_expected_id FROM Locomotive_Model;

    v_model_clean := 'USBD43 Electric Model ' || v_expected_id;
    v_model_dirty := '   usbd43   electric   model   ' || v_expected_id || '   ';


    -- ======================================================
    -- TEST 1: HAPPY PATH
    -- ======================================================
     DBMS_OUTPUT.PUT_LINE('TEST 1 - HAPPY PATH');

        v_new_id := fncRegisterElectricLocoModel(
        p_maker_name        => v_maker_name,
        p_model_name        => v_model_clean,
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

    IF v_new_id <> v_expected_id THEN
        RAISE_APPLICATION_ERROR(-29001, 'TEST 1 FAILED: returned ID does not match expected value');
    END IF;

    -- Validate parent row
    SELECT COUNT(*) INTO v_count
    FROM Locomotive_Model
    WHERE id = v_new_id
    AND maker_id = v_maker_id;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-29002, 'TEST 1 FAILED: parent row not found');
    END IF;

    -- Validate child row
    SELECT COUNT(*) INTO v_count
    FROM Electric_Locomotive_Model
    WHERE locomotive_model_id = v_new_id;

    IF v_count <> 1 THEN
        RAISE_APPLICATION_ERROR(-29003, 'TEST 1 FAILED: child row not found');
    END IF;

    DBMS_OUTPUT.PUT_LINE('   OK: Electric locomotive model created (ID=' || v_new_id || ')');
    DBMS_OUTPUT.PUT_LINE('----------------------------------------');



    -- ======================================================
     -- TEST 2: DUPLICATE (case + space insensitive)
    -- ======================================================
     DBMS_OUTPUT.PUT_LINE('TEST 2 - DUPLICATE MODEL');

    BEGIN
        DECLARE
        v_dummy Locomotive_Model.id%TYPE;
            BEGIN
            v_dummy := fncRegisterElectricLocoModel(
                p_maker_name        => v_maker_name,
                p_model_name        => v_model_dirty,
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

            RAISE_APPLICATION_ERROR(-29004, 'TEST 2 FAILED: duplicate was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20020 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: Duplicate rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-29005, 'TEST 2 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;



    -- ======================================================
    -- TEST 3: INVALID MAKER
    -- ======================================================
    DBMS_OUTPUT.PUT_LINE('TEST 3 - INVALID MAKER');

    BEGIN
        DECLARE
        v_dummy Locomotive_Model.id%TYPE;
            BEGIN
            v_dummy := fncRegisterElectricLocoModel(
                p_maker_name        => 'Maker That Does Not Exist',
                p_model_name        => 'Ghost Model',
                p_num_bogies        => 4,
                p_bogie_config      => 'Bo-Bo',
                p_power             => 1000,
                p_length            => 10000,
                p_width             => 3000,
                p_height            => 4000,
                p_weight            => 80,
                p_max_speed         => 200,
                p_operational_speed => 150,
                p_traction          => 200,
                p_voltage           => 25000,
                p_frequency         => 50
            );

            RAISE_APPLICATION_ERROR(-29006, 'TEST 3 FAILED: invalid maker was accepted');
            END;
    EXCEPTION
        WHEN OTHERS THEN
            IF SQLCODE = -20018 THEN
                DBMS_OUTPUT.PUT_LINE('   OK: Invalid maker rejected correctly.');
            ELSE
                RAISE_APPLICATION_ERROR(-29007,'TEST 3 FAILED: unexpected error: ' || SQLCODE || ':' || SQLERRM);
            END IF;
    END;


    -- ======================================================
    -- FINAL CLEANUP
    -- ======================================================
    DELETE FROM Electric_Locomotive_Model WHERE locomotive_model_id = v_new_id;
    DELETE FROM Locomotive_Model WHERE id = v_new_id;
    COMMIT;

    DBMS_OUTPUT.PUT_LINE('=== END OF TESTS (CLEANUP DONE) ===');

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RAISE_APPLICATION_ERROR(-29008, 'TESTS NOT EXECUTED: Maker or Locomotive_Type(ELECTRIC) missing');
END;
/