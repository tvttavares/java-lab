-- Uses a connection-local fixture so plan experiments never change shared lab data.
-- The row count is large enough to make selective index access worth considering.
SET SESSION cte_max_recursion_depth = 12000;

CREATE TEMPORARY TABLE plan_events (
    event_id INT NOT NULL,
    tenant_id INT NOT NULL,
    event_day DATE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payload VARCHAR(80) NOT NULL,
    PRIMARY KEY (event_id),
    INDEX ix_plan_tenant_day_amount (tenant_id, event_day, amount)
) ENGINE=InnoDB;

INSERT INTO plan_events (event_id, tenant_id, event_day, amount, payload)
WITH RECURSIVE sequence_numbers AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM sequence_numbers WHERE n < 10000
)
SELECT n, MOD(n, 100), DATE_ADD('2024-01-01', INTERVAL MOD(n, 365) DAY),
       MOD(n, 5000) / 100, CONCAT('event-', n)
FROM sequence_numbers;

-- Estimated plan: inspect the chosen access type, key, key parts, rows, and Extra.
EXPLAIN
SELECT SUM(amount)
FROM plan_events
WHERE tenant_id = 42
  AND event_day >= '2024-04-01'
  AND event_day < '2024-05-01';

-- Actual plan: executes the query and reports actual timing and row counts.
EXPLAIN ANALYZE
SELECT SUM(amount)
FROM plan_events
WHERE tenant_id = 42
  AND event_day >= '2024-04-01'
  AND event_day < '2024-05-01';

-- The same selective predicate without the supporting index is a comparison baseline.
EXPLAIN ANALYZE
SELECT SUM(amount)
FROM plan_events IGNORE INDEX (ix_plan_tenant_day_amount)
WHERE tenant_id = 42
  AND event_day >= '2024-04-01'
  AND event_day < '2024-05-01';

-- A covering access can compute this aggregate from index entries without reading full rows.
EXPLAIN ANALYZE
SELECT SUM(amount)
FROM plan_events
WHERE tenant_id = 42
  AND event_day >= '2024-04-01'
  AND event_day < '2024-05-01';

-- Applying a function to an indexed column often prevents a range lookup on that column.
EXPLAIN
SELECT event_id
FROM plan_events
WHERE DATE_FORMAT(event_day, '%Y-%m') = '2024-04';

-- Prefer a half-open date range, which is sargable against the indexed event_day.
EXPLAIN
SELECT event_id
FROM plan_events
WHERE event_day >= '2024-04-01'
  AND event_day < '2024-05-01';

-- The leading wildcard prevents a conventional B-tree prefix lookup on payload.
EXPLAIN
SELECT event_id FROM plan_events WHERE payload LIKE '%42';

-- Composite indexes are ordered left-to-right; test a predicate on the leading column.
EXPLAIN
SELECT event_day FROM plan_events WHERE tenant_id = 42;

-- Clean up the temporary object; its rows and index never persist in the lab database.
DROP TEMPORARY TABLE plan_events;
