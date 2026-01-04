-- USBD38 - As a Planner, I want to add a new gauge

 CREATE OR REPLACE FUNCTION addGauge(
     p_gauge_type_id Gauge.gauge_type_id%TYPE,
     p_code Gauge.code%TYPE,
     p_width Gauge.width%TYPE
 ) RETURN NUMBER AS
     v_gauge_id NUMBER(10);
     v_gauge_type_count NUMBER;
     v_duplicate_code_count NUMBER;
     v_duplicate_width_count NUMBER;
 BEGIN
     -- Validation
     SELECT COUNT(*) INTO v_gauge_type_count
     FROM Gauge_Type
     WHERE id = p_gauge_type_id;

     IF v_gauge_type_count = 0 THEN
         raise_application_error(-20001, 'Gauge type does not exist!');
     END IF;

     -- Validation
     IF p_width IS NULL OR p_width <= 0 THEN
         raise_application_error(-20002, 'Width must be a positive value!');
     END IF;

     -- Validation
     IF p_code IS NULL THEN
         raise_application_error(-20003, 'Code cannot be null!');
     END IF;

     -- Validation
     SELECT COUNT(*) INTO v_duplicate_code_count
     FROM Gauge
     WHERE gauge_type_id = p_gauge_type_id
     AND code = p_code;

     IF v_duplicate_code_count > 0 THEN
         raise_application_error(-20004, 'A gauge with this code already exists for this gauge type!');
     END IF;

     --Validation
     SELECT COUNT(*) INTO v_duplicate_width_count
     FROM Gauge
     WHERE gauge_type_id = p_gauge_type_id
     AND width = p_width;

     IF v_duplicate_width_count > 0 THEN
         raise_application_error(-20005, 'A gauge with this width already exists for this gauge type!');
     END IF;

     -- New ID
     SELECT NVL(MAX(id), 0) + 1 INTO v_gauge_id FROM Gauge;

     --  New gauge
     INSERT INTO Gauge (id, gauge_type_id, code, width)
     VALUES (v_gauge_id, p_gauge_type_id, p_code, p_width);



     RETURN v_gauge_id;

 EXCEPTION
     WHEN OTHERS THEN
         RAISE;
 END addGauge;
 /

 -----------------ANONYMOUS BLOCKS-------------------------

 -- TEST 1: Add a new gauge valid
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 1: Add valid gauge ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => 15,
         p_width => 1500
     );
     DBMS_OUTPUT.PUT_LINE('SUCCESS: New gauge created with ID: ' || v_new_gauge_id);
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('FAILED: ' || SQLERRM);
 END;
 /

 -- TEST 2: Try add gauge with non-existent gauge type
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 2: Non-existent gauge type ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 999,
         p_code => 20,
         p_width => 1600
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

 -- TEST 3: Try add gauge with negative widt
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 3: Negative width ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => 25,
         p_width => -100
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

 -- TEST 4: Try add gauge with zero width
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 4: Zero width ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => 30,
         p_width => 0
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

 -- TEST 5: Try add gauge with NULL width
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 5: NULL width ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => 35,
         p_width => NULL
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

 -- TEST 6: Try add gauge with NULL code
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 6: NULL code ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => NULL,
         p_width => 1700
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

 -- TEST 7: Try add duplicate code in same gauge type
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 7: Duplicate code in same gauge type ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => 10,
         p_width => 1800
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

 -- TEST 8: Try add duplicate width in same gauge type
 DECLARE
     v_new_gauge_id NUMBER;
 BEGIN
     DBMS_OUTPUT.PUT_LINE('=== TEST 8: Duplicate width in same gauge type ===');
     v_new_gauge_id := addGauge(
         p_gauge_type_id => 1,
         p_code => 50,
         p_width => 1668
     );
     DBMS_OUTPUT.PUT_LINE('FAILED: Should have thrown an error!');
 EXCEPTION
     WHEN OTHERS THEN
         DBMS_OUTPUT.PUT_LINE('SUCCESS (expected error): ' || SQLERRM);
 END;
 /

