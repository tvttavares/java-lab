-- DATETIME stores a wall-clock value without timezone conversion; these examples use fixed inputs.
SELECT id, ordered_at, DATE(ordered_at) AS order_date,
       YEAR(ordered_at) AS order_year, MONTH(ordered_at) AS order_month
FROM orders ORDER BY id;

-- Half-open ranges avoid missing rows later on the last day and can use a date index.
SELECT id, ordered_at FROM orders
WHERE ordered_at >= '2024-02-01' AND ordered_at < '2024-03-01'
ORDER BY ordered_at, id;

SELECT DATEDIFF('2024-03-01', '2024-02-10') AS days_between,
       DATE_ADD('2024-01-31', INTERVAL 1 MONTH) AS one_month_later,
       DATE_FORMAT('2024-03-01', '%Y-%m-%d') AS iso_date;
