SELECT name, city, COALESCE(city, 'Unknown') AS display_city FROM customers ORDER BY id;

-- Ordinary equality with NULL yields UNKNOWN, even when both sides are NULL.
SELECT NULL = NULL AS ordinary_comparison, NULL <=> NULL AS mysql_null_safe_comparison;
SELECT NULLIF(10, 10) AS equal_becomes_null, NULLIF(10, 0) AS unequal_keeps_value;
SELECT 100 / NULLIF(0, 0) AS safe_division;

SELECT name, salary,
       CASE WHEN salary >= 8000 THEN 'senior'
            WHEN salary >= 6000 THEN 'mid'
            ELSE 'entry' END AS salary_band
FROM employees ORDER BY id;
