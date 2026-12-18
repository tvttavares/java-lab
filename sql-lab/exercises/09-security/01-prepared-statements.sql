-- A deliberately isolated table makes the injection example harmless and repeatable.
CREATE TEMPORARY TABLE injection_demo (
    username VARCHAR(80) NOT NULL
);
INSERT INTO injection_demo (username) VALUES ('alice'), ('bob'), ('carol');

-- This input is SQL-shaped: concatenating it changes the predicate's meaning.
SET @user_input = "' OR '1'='1";
SET @unsafe_sql = CONCAT(
    "SELECT COUNT(*) AS matched_rows FROM injection_demo WHERE username = '",
    @user_input,
    "'"
);
PREPARE unsafe_lookup FROM @unsafe_sql;
EXECUTE unsafe_lookup;
DEALLOCATE PREPARE unsafe_lookup;

-- Binding the same value treats it as data, not SQL syntax.
SET @safe_sql = 'SELECT COUNT(*) AS matched_rows FROM injection_demo WHERE username = ?';
PREPARE safe_lookup FROM @safe_sql;
EXECUTE safe_lookup USING @user_input;
DEALLOCATE PREPARE safe_lookup;

DROP TEMPORARY TABLE injection_demo;
