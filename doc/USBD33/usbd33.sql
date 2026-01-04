CREATE OR REPLACE TRIGGER trg_check_train_length
    BEFORE INSERT OR UPDATE ON Train_Composition_Item
    FOR EACH ROW
DECLARE
    -- Use %TYPE to keep strong coupling to the schema datatypes (slide-friendly practice)
    v_train_max_len     Train.maximum_length%TYPE;
    v_new_item_len      NUMBER;
    v_current_total_len NUMBER;
BEGIN
    -------------------------------------------------------------------------
    -- 1) Get the maximum allowed length for the train associated with
    --    the composition referenced by :NEW.train_composition_id.
    -------------------------------------------------------------------------
    SELECT t.maximum_length
    INTO v_train_max_len
    FROM Train t
         INNER JOIN Train_Composition tc ON tc.train_id = t.id
    WHERE tc.id = :NEW.train_composition_id;

    -- Defensive rule: if maximum_length is NULL, do not enforce the constraint
    IF v_train_max_len IS NULL THEN
        RETURN;
    END IF;

    -------------------------------------------------------------------------
    -- 2) Compute the length of the rolling stock referenced by :NEW.rolling_stock_id
    --    Rolling_Stock can be either a Wagon or a Locomotive.
    --    We take the wagon model length if it exists; otherwise locomotive model length.
    -------------------------------------------------------------------------
    SELECT NVL(wm.length, lm.length)
    INTO v_new_item_len
    FROM Rolling_Stock rs
         LEFT JOIN Wagon w ON w.rolling_stock_id = rs.id
         LEFT JOIN Wagon_Model wm ON wm.id = w.wagon_model_id
         LEFT JOIN Locomotive l ON l.rolling_stock_id = rs.id
         LEFT JOIN Locomotive_Model lm ON lm.id = l.locomotive_model_id
    WHERE rs.id = :NEW.rolling_stock_id;

    -- If we cannot determine the rolling stock length, block with a controlled error
    IF v_new_item_len IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002,'Train length validation failed: rolling_stock has no associated model length.');
    END IF;

    -------------------------------------------------------------------------
    -- 3) Compute current total length for the target (NEW) composition.
    --    On UPDATE inside the same composition, exclude the OLD row (same PK)
    --    to avoid counting it twice.
    --
    -- PK is (train_composition_id, position_index) as per schema.
    -------------------------------------------------------------------------
    IF UPDATING AND (:OLD.train_composition_id = :NEW.train_composition_id) THEN
        SELECT NVL(SUM(NVL(wm.length, lm.length)), 0)
        INTO v_current_total_len
        FROM Train_Composition_Item tci
            INNER JOIN Rolling_Stock rs ON rs.id = tci.rolling_stock_id
            LEFT JOIN Wagon w ON w.rolling_stock_id = rs.id
            LEFT JOIN Wagon_Model wm ON wm.id = w.wagon_model_id
            LEFT JOIN Locomotive l ON l.rolling_stock_id = rs.id
            LEFT JOIN Locomotive_Model lm ON lm.id = l.locomotive_model_id
    WHERE tci.train_composition_id = :NEW.train_composition_id
        AND NOT (
            tci.train_composition_id = :OLD.train_composition_id
                AND tci.position_index   = :OLD.position_index
        );
    ELSE
        -- INSERT, or UPDATE moving the row to another composition:
        -- we simply sum the target composition as it currently exists in DB
        SELECT NVL(SUM(NVL(wm.length, lm.length)), 0)
        INTO v_current_total_len
        FROM Train_Composition_Item tci
            INNER JOIN Rolling_Stock rs ON rs.id = tci.rolling_stock_id
            LEFT JOIN Wagon w ON w.rolling_stock_id = rs.id
            LEFT JOIN Wagon_Model wm ON wm.id = w.wagon_model_id
            LEFT JOIN Locomotive l ON l.rolling_stock_id = rs.id
            LEFT JOIN Locomotive_Model lm ON lm.id = l.locomotive_model_id
        WHERE tci.train_composition_id = :NEW.train_composition_id;
    END IF;

    -------------------------------------------------------------------------
    -- 4) Final check: current total + new item must not exceed the limit.
    -------------------------------------------------------------------------
    IF (v_current_total_len + v_new_item_len) > v_train_max_len THEN
        RAISE_APPLICATION_ERROR(-20001, 'Train length limit exceeded. Limit=' || v_train_max_len ||', Current=' || v_current_total_len ||', Adding=' || v_new_item_len);
    END IF;

EXCEPTION
     -------------------------------------------------------------------------
    -- Data integrity issues (controlled errors, slide style)
    -------------------------------------------------------------------------
    WHEN NO_DATA_FOUND THEN
        -- Either:
        --  - train_composition_id does not exist, or
        --  - rolling_stock_id does not exist, or
        --  - the joins cannot find the related rows as expected
        RAISE_APPLICATION_ERROR(-20003,'Train length validation failed: referenced Train_Composition/Train or Rolling_Stock not found.');

    WHEN TOO_MANY_ROWS THEN
        -- Defensive: should not happen due to PK/FK model, but handled explicitly
        RAISE_APPLICATION_ERROR(-20004,'Train length validation failed: data inconsistency (unexpected multiple rows).'
        );

    WHEN OTHERS THEN
        -- Keep it simple and consistent with slide patterns: controlled generic error
        RAISE_APPLICATION_ERROR(-20000, 'Unexpected error in trg_check_train_length: ' || SQLERRM);
END;
/