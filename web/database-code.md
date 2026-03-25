
USE eventdb;


-- STEP 1: DROP EXISTING OBJECTS (Clean slate)

DROP FUNCTION IF EXISTS get_available_seats;
DROP PROCEDURE IF EXISTS register_event;
DROP PROCEDURE IF EXISTS cancel_registration;
DROP PROCEDURE IF EXISTS get_participants;
DROP TRIGGER IF EXISTS before_event_insert;


-- STEP 2: CREATE TRIGGER

DELIMITER $$

CREATE TRIGGER before_event_insert
BEFORE INSERT ON event
FOR EACH ROW
BEGIN
    IF NEW.available_seats IS NULL OR NEW.available_seats = 0 THEN
        SET NEW.available_seats = NEW.total_seats;
    END IF;
END$$

DELIMITER ;

-- STEP 3: CREATE FUNCTION (CRITICAL FOR STUDENT LOGIN)
DELIMITER $$

CREATE FUNCTION get_available_seats(p_event_id INT)
RETURNS INT
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE seats INT;
    SELECT available_seats INTO seats 
    FROM event 
    WHERE event_id = p_event_id;
    RETURN IFNULL(seats, -1);
END$$

DELIMITER ;

-- STEP 4: CREATE REGISTER EVENT PROCEDURE
DELIMITER $$

CREATE PROCEDURE register_event(
    IN p_student_id INT,
    IN p_event_id INT,
    OUT p_status VARCHAR(50)
)
BEGIN
    DECLARE v_seats INT;
    DECLARE v_exists INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_status = 'ERROR';
    END;

    START TRANSACTION;

    SET v_seats = get_available_seats(p_event_id);

    IF v_seats <= 0 THEN
        SET p_status = 'NO_SEATS';
        ROLLBACK;
    ELSE
        SELECT COUNT(*) INTO v_exists
        FROM registration
        WHERE student_id = p_student_id AND event_id = p_event_id;

        IF v_exists > 0 THEN
            SET p_status = 'ALREADY_REGISTERED';
            ROLLBACK;
        ELSE
            INSERT INTO registration(student_id, event_id)
            VALUES (p_student_id, p_event_id);

            UPDATE event
            SET available_seats = available_seats - 1
            WHERE event_id = p_event_id;

            SET p_status = 'SUCCESS';
            COMMIT;
        END IF;
    END IF;
END$$

DELIMITER ;

-- STEP 5: CREATE CANCEL REGISTRATION PROCEDURE
DELIMITER $$

CREATE PROCEDURE cancel_registration(
    IN p_reg_id INT,
    OUT p_status VARCHAR(50)
)
BEGIN
    DECLARE v_event_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_status = 'ERROR';
    END;

    START TRANSACTION;

    SELECT event_id INTO v_event_id
    FROM registration
    WHERE reg_id = p_reg_id;

    IF v_event_id IS NULL THEN
        SET p_status = 'NOT_FOUND';
        ROLLBACK;
    ELSE
        DELETE FROM registration WHERE reg_id = p_reg_id;

        UPDATE event
        SET available_seats = available_seats + 1
        WHERE event_id = v_event_id;

        SET p_status = 'SUCCESS';
        COMMIT;
    END IF;
END$$

DELIMITER ;

-- STEP 6: CREATE GET PARTICIPANTS PROCEDURE

DELIMITER $$

CREATE PROCEDURE get_participants(IN p_event_id INT)
BEGIN
    SELECT 
        s.name,
        s.email,
        r.reg_date
    FROM registration r
    INNER JOIN student s ON r.student_id = s.student_id
    WHERE r.event_id = p_event_id
    ORDER BY r.reg_date DESC;
END$$

DELIMITER ;


-- STEP 7: VERIFY EVERYTHING IS CREATED

SELECT '=== VERIFICATION RESULTS ===' AS Status;

-- Check trigger
SELECT 'Trigger:' AS Object_Type, 
       CASE WHEN COUNT(*) > 0 THEN '✅ EXISTS' ELSE '❌ MISSING' END AS Status
FROM information_schema.triggers 
WHERE trigger_schema = 'eventdb' AND trigger_name = 'before_event_insert';

-- Check function
SELECT 'Function (get_available_seats):' AS Object_Type,
       CASE WHEN COUNT(*) > 0 THEN '✅ EXISTS' ELSE '❌ MISSING' END AS Status
FROM information_schema.routines 
WHERE routine_schema = 'eventdb' 
  AND routine_name = 'get_available_seats'
  AND routine_type = 'FUNCTION';

-- Check procedures
SELECT 'Procedure (register_event):' AS Object_Type,
       CASE WHEN COUNT(*) > 0 THEN '✅ EXISTS' ELSE '❌ MISSING' END AS Status
FROM information_schema.routines 
WHERE routine_schema = 'eventdb' 
  AND routine_name = 'register_event'
  AND routine_type = 'PROCEDURE';

SELECT 'Procedure (cancel_registration):' AS Object_Type,
       CASE WHEN COUNT(*) > 0 THEN '✅ EXISTS' ELSE '❌ MISSING' END AS Status
FROM information_schema.routines 
WHERE routine_schema = 'eventdb' 
  AND routine_name = 'cancel_registration'
  AND routine_type = 'PROCEDURE';

SELECT 'Procedure (get_participants):' AS Object_Type,
       CASE WHEN COUNT(*) > 0 THEN '✅ EXISTS' ELSE '❌ MISSING' END AS Status
FROM information_schema.routines 
WHERE routine_schema = 'eventdb' 
  AND routine_name = 'get_participants'
  AND routine_type = 'PROCEDURE';

-- STEP 8: TEST THE FUNCTION

SELECT '=== TESTING FUNCTION ===' AS Status;

-- Test if function works
SELECT event_id, 
       event_name, 
       total_seats,
       available_seats,
       get_available_seats(event_id) AS function_result
FROM event
LIMIT 3;


-- STEP 9: CHECK EVENTS EXIST

SELECT '=== EVENTS IN DATABASE ===' AS Status;
SELECT COUNT(*) AS total_events FROM event;

-- If no events, insert sample data
-- INSERT INTO event (event_name, event_date, venue, total_seats, available_seats)
-- VALUES 
--     ('Tech Workshop', '2026-03-20', 'Lab A', 30, 30),
--     ('Sports Day', '2026-04-15', 'Stadium', 100, 100);

SELECT '✅ FIX COMPLETE! Try your application now.' AS Final_Status;