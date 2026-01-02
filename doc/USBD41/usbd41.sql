/* ============================================================
   USBD41 - Remove a freight from a planned train.
   Implementation (your model):
     - remove all wagons of that freight from latest Train_Composition_Item
     - set Freight.train_id = NULL  (requires train_id nullable)
   ============================================================ */

SET SERVEROUTPUT ON;

---------------------------------------------------------------
-- Required model tweak for this US:
-- allow Freight.train_id to be NULL so we can remove association
---------------------------------------------------------------
BEGIN
  EXECUTE IMMEDIATE 'ALTER TABLE Freight MODIFY (train_id NULL)';
EXCEPTION
  WHEN OTHERS THEN NULL;
END;
/

---------------------------------------------------------------
-- (Optional) drop function if exists
---------------------------------------------------------------
BEGIN
  EXECUTE IMMEDIATE 'DROP FUNCTION fn_usbd41_remove_freight_from_train';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -4043 THEN NULL; END IF;
END;
/

---------------------------------------------------------------
-- USBD41 function
---------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_usbd41_remove_freight_from_train (
    p_freight_id IN NUMBER,
    p_train_id   IN NUMBER
) RETURN NUMBER
IS
    v_comp_id         Train_Composition.id%TYPE;
    v_freight_train   NUMBER;
    v_wagon_count     NUMBER;
    v_deleted_items   NUMBER := 0;
BEGIN
    ------------------------------------------------------------------
    -- 1) Validate Train exists
    ------------------------------------------------------------------
    DECLARE v_dummy NUMBER;
    BEGIN
        SELECT 1 INTO v_dummy FROM Train WHERE id = p_train_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20041, 'USBD41: Train not found: '||p_train_id);
    END;

    ------------------------------------------------------------------
    -- 2) Validate Freight exists + must be associated to this train
    ------------------------------------------------------------------
    BEGIN
        SELECT train_id
          INTO v_freight_train
          FROM Freight
         WHERE id = p_freight_id;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20041, 'USBD41: Freight not found: '||p_freight_id);
    END;

    IF v_freight_train IS NULL THEN
        RAISE_APPLICATION_ERROR(-20041, 'USBD41: Freight '||p_freight_id||' is not associated to any train.');
    END IF;

    IF v_freight_train != p_train_id THEN
        RAISE_APPLICATION_ERROR(
            -20041,
            'USBD41: Freight '||p_freight_id||' is associated to train '||v_freight_train||', not to train '||p_train_id
        );
    END IF;

    ------------------------------------------------------------------
    -- 3) Freight must have wagons
    ------------------------------------------------------------------
    SELECT COUNT(*)
      INTO v_wagon_count
      FROM Wagon_Freight
     WHERE freight_id = p_freight_id;

    IF v_wagon_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20041, 'USBD41: Freight '||p_freight_id||' has no wagons in WAGON_FREIGHT.');
    END IF;

    ------------------------------------------------------------------
    -- 4) Latest composition for train must exist
    ------------------------------------------------------------------
    BEGIN
        SELECT id
          INTO v_comp_id
          FROM Train_Composition
         WHERE train_id = p_train_id
           AND id = (SELECT MAX(id) FROM Train_Composition WHERE train_id = p_train_id);
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RAISE_APPLICATION_ERROR(-20041, 'USBD41: Train '||p_train_id||' has no composition.');
    END;

    ------------------------------------------------------------------
    -- 5) Remove wagons of freight from that composition
    ------------------------------------------------------------------
    DELETE FROM Train_Composition_Item tci
     WHERE tci.train_composition_id = v_comp_id
       AND tci.rolling_stock_id IN (
            SELECT wf.wagon_rolling_stock_id
              FROM Wagon_Freight wf
             WHERE wf.freight_id = p_freight_id
       );

    v_deleted_items := SQL%ROWCOUNT;

    IF v_deleted_items = 0 THEN
        RAISE_APPLICATION_ERROR(
            -20041,
            'USBD41: No items removed. Wagons of freight '||p_freight_id||' were not found in composition '||v_comp_id
        );
    END IF;

    ------------------------------------------------------------------
    -- 6) Disassociate freight from train
    ------------------------------------------------------------------
    UPDATE Freight
       SET train_id = NULL
     WHERE id = p_freight_id;

    RETURN 1;
END;
/
SHOW ERRORS FUNCTION fn_usbd41_remove_freight_from_train;

---------------------------------------------------------------
-- ANONYMOUS BLOCKS (tests)
-- Using your dataset:
--   Train OK: 5421
--   Freight OK: 2001
--   Train Other: 5435
---------------------------------------------------------------

-- TEST 1: HAPPY PATH (should PASS)
-- Setup: ensure wagons of freight are in the train composition, then remove.
DECLARE
  v_train_ok    NUMBER := 5421;
  v_freight_ok  NUMBER := 2001;

  v_comp_id     NUMBER;
  v_next_pos    NUMBER;
  v_res         NUMBER;
BEGIN
  DBMS_OUTPUT.PUT_LINE('=== USBD41 TEST 1: HAPPY PATH (should PASS) ===');

  -- Ensure train has a composition (create if missing)
  BEGIN
    SELECT id
      INTO v_comp_id
      FROM Train_Composition
     WHERE train_id = v_train_ok
       AND id = (SELECT MAX(id) FROM Train_Composition WHERE train_id = v_train_ok);
  EXCEPTION
    WHEN NO_DATA_FOUND THEN
      SELECT NVL(MAX(id),0)+1 INTO v_comp_id FROM Train_Composition;
      INSERT INTO Train_Composition(id, train_id, valid_from, valid_to)
      VALUES (v_comp_id, v_train_ok, 0, 9999999999);
  END;

  -- Make max length huge so USBD33 trigger (if exists) won't block setup
  UPDATE Train SET maximum_length = 999999999 WHERE id = v_train_ok;

  -- Force freight linked to train_ok (because your model originally had NOT NULL)
  UPDATE Freight SET train_id = v_train_ok WHERE id = v_freight_ok;

  -- Insert wagons into composition so there is something to remove
  SELECT NVL(MAX(position_index),0)
    INTO v_next_pos
    FROM Train_Composition_Item
   WHERE train_composition_id = v_comp_id;

  FOR r IN (
    SELECT wf.wagon_rolling_stock_id AS rsid
    FROM Wagon_Freight wf
    WHERE wf.freight_id = v_freight_ok
  ) LOOP
    v_next_pos := v_next_pos + 1;
    INSERT INTO Train_Composition_Item(train_composition_id, position_index, rolling_stock_id)
    VALUES (v_comp_id, v_next_pos, r.rsid);
  END LOOP;

  -- Now remove using USBD41
  v_res := fn_usbd41_remove_freight_from_train(v_freight_ok, v_train_ok);
  DBMS_OUTPUT.PUT_LINE('PASS: result='||v_res);

  ROLLBACK;
EXCEPTION
  WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE('FAIL (unexpected): '||SQLCODE||' - '||SQLERRM);
    ROLLBACK;
END;
/
-- TEST 2: SAD PATH (should FAIL) - wrong train
DECLARE
  v_res NUMBER;
BEGIN
  DBMS_OUTPUT.PUT_LINE(CHR(10)||'=== USBD41 TEST 2: SAD PATH (wrong train, should FAIL) ===');

  v_res := fn_usbd41_remove_freight_from_train(2001, 5435);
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
  DBMS_OUTPUT.PUT_LINE(CHR(10)||'=== USBD41 TEST 3: SAD PATH (freight not found, should FAIL) ===');

  v_res := fn_usbd41_remove_freight_from_train(9999999, 5421);
  DBMS_OUTPUT.PUT_LINE('FAIL: should have errored but returned '||v_res);

  ROLLBACK;
EXCEPTION
  WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE('PASS: errored as expected -> '||SQLCODE||' - '||SQLERRM);
    ROLLBACK;
END;
/
