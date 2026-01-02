/* ============================================================
   USBD34 - Associate a freight with a planned train.
   Requirement: all wagons in the freight become associated with the train.
   Implementation: insert wagons into latest Train_Composition as items,
                   and set Freight.train_id = p_train_id.
   ============================================================ */

SET SERVEROUTPUT ON;

---------------------------------------------------------------
-- (Optional) drop function if exists
---------------------------------------------------------------
BEGIN
  EXECUTE IMMEDIATE 'DROP FUNCTION fn_usbd34_associate_freight_to_train';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -4043 THEN NULL; END IF; -- ORA-04043: object does not exist
END;
/

---------------------------------------------------------------
-- USBD34 function
---------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_usbd34_associate_freight_to_train (
    p_freight_id IN NUMBER,
    p_train_id   IN NUMBER
) RETURN NUMBER
IS
    v_comp_id      Train_Composition.id%TYPE;
    v_next_pos     NUMBER;
    v_existing_tid NUMBER;
    v_count_wf     NUMBER;
BEGIN
    ------------------------------------------------------------------
    -- 1) Validate Train exists
    ------------------------------------------------------------------
    DECLARE v_dummy NUMBER;
    BEGIN
        SELECT 1 INTO v_dummy FROM Train WHERE id = p_train_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20034, 'USBD34: Train not found: '||p_train_id);
    END;

    ------------------------------------------------------------------
    -- 2) Validate Freight exists + business rule:
    --    Do not allow changing freight to another train here
    ------------------------------------------------------------------
    BEGIN
        SELECT train_id
          INTO v_existing_tid
          FROM Freight
         WHERE id = p_freight_id;

        IF v_existing_tid IS NOT NULL AND v_existing_tid != p_train_id THEN
            RAISE_APPLICATION_ERROR(
                -20034,
                'USBD34: Freight '||p_freight_id||' already associated to train '||v_existing_tid
            );
        END IF;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20034, 'USBD34: Freight not found: '||p_freight_id);
    END;

    ------------------------------------------------------------------
    -- 3) Freight must have wagons
    ------------------------------------------------------------------
    SELECT COUNT(*)
      INTO v_count_wf
      FROM Wagon_Freight
     WHERE freight_id = p_freight_id;

    IF v_count_wf = 0 THEN
        RAISE_APPLICATION_ERROR(-20034, 'USBD34: Freight '||p_freight_id||' has no wagons.');
    END IF;

    ------------------------------------------------------------------
    -- 4) Get latest composition for train (or create)
    --    Deterministic creation: valid_from=0 valid_to=9999999999
    ------------------------------------------------------------------
    BEGIN
        SELECT id
          INTO v_comp_id
          FROM Train_Composition
         WHERE train_id = p_train_id
           AND id = (SELECT MAX(id) FROM Train_Composition WHERE train_id = p_train_id);
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            SELECT NVL(MAX(id),0)+1 INTO v_comp_id FROM Train_Composition;

            INSERT INTO Train_Composition (id, train_id, valid_from, valid_to)
            VALUES (v_comp_id, p_train_id, 0, 9999999999);
    END;

    ------------------------------------------------------------------
    -- 5) Next position
    ------------------------------------------------------------------
    SELECT NVL(MAX(position_index),0)
      INTO v_next_pos
      FROM Train_Composition_Item
     WHERE train_composition_id = v_comp_id;

    ------------------------------------------------------------------
    -- 6) Insert all wagons of the freight as composition items
    --    (If USBD33 trigger exists, it will enforce max length)
    --    Avoid duplicates in the same composition.
    ------------------------------------------------------------------
    FOR r IN (
        SELECT wf.wagon_rolling_stock_id AS rsid
          FROM Wagon_Freight wf
         WHERE wf.freight_id = p_freight_id
    )
    LOOP
        DECLARE v_exists NUMBER;
        BEGIN
            SELECT COUNT(*)
              INTO v_exists
              FROM Train_Composition_Item
             WHERE train_composition_id = v_comp_id
               AND rolling_stock_id = r.rsid;

            IF v_exists = 0 THEN
                v_next_pos := v_next_pos + 1;

                INSERT INTO Train_Composition_Item (train_composition_id, position_index, rolling_stock_id)
                VALUES (v_comp_id, v_next_pos, r.rsid);
            END IF;
        END;
    END LOOP;

    ------------------------------------------------------------------
    -- 7) Associate freight to train (your model has train_id)
    ------------------------------------------------------------------
    UPDATE Freight
       SET train_id = p_train_id
     WHERE id = p_freight_id;

    RETURN 1;
END;
/
SHOW ERRORS FUNCTION fn_usbd34_associate_freight_to_train;

---------------------------------------------------------------
-- ANONYMOUS BLOCKS (tests)
-- Using your dataset:
--   Train OK: 5421
--   Freight OK: 2001
--   Train Other: 5435
---------------------------------------------------------------

-- TEST 1: HAPPY PATH (should PASS)
DECLARE
  v_res NUMBER;
BEGIN
  DBMS_OUTPUT.PUT_LINE('=== USBD34 TEST 1: HAPPY PATH (should PASS) ===');

  -- Make limit huge to avoid USBD33 trigger blocking (if trigger exists)
  UPDATE Train SET maximum_length = 999999999 WHERE id = 5421;

  v_res := fn_usbd34_associate_freight_to_train(2001, 5421);
  DBMS_OUTPUT.PUT_LINE('PASS: result='||v_res);

  ROLLBACK;
EXCEPTION
  WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE('FAIL (unexpected): '||SQLCODE||' - '||SQLERRM);
    ROLLBACK;
END;
/
-- TEST 2: SAD PATH (should FAIL) - changing freight to another train
DECLARE
  v_res NUMBER;
BEGIN
  DBMS_OUTPUT.PUT_LINE(CHR(10)||'=== USBD34 TEST 2: SAD PATH (already linked to other train, should FAIL) ===');

  -- Force freight to be linked to another train
  UPDATE Freight SET train_id = 5435 WHERE id = 2001;

  v_res := fn_usbd34_associate_freight_to_train(2001, 5421);
  DBMS_OUTPUT.PUT_LINE('FAIL: should have errored but returned '||v_res);

  ROLLBACK;
EXCEPTION
  WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE('PASS: errored as expected -> '||SQLCODE||' - '||SQLERRM);
    ROLLBACK;
END;
/
-- TEST 3: SAD PATH (should FAIL) - freight not found
DECLARE
  v_res NUMBER;
BEGIN
  DBMS_OUTPUT.PUT_LINE(CHR(10)||'=== USBD34 TEST 3: SAD PATH (freight not found, should FAIL) ===');

  v_res := fn_usbd34_associate_freight_to_train(9999999, 5421);
  DBMS_OUTPUT.PUT_LINE('FAIL: should have errored but returned '||v_res);

  ROLLBACK;
EXCEPTION
  WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE('PASS: errored as expected -> '||SQLCODE||' - '||SQLERRM);
    ROLLBACK;
END;
/
