# SQL Lab: Learning MySQL

SQL Lab is an independent, hands-on lab for learning relational databases and
MySQL. This first phase prioritizes query fundamentals, aggregation, joins,
window functions, recursive CTEs, and an introduction to transactions. Each
numbered script is a small lesson to read, execute, and modify.

The lab uses **one MySQL 8.4 container** with a separate database, named volume,
and host port. It does not share the databases in
[JDBC](../java-essentials/module-13-jdbc/README.md) or
[JPA/Hibernate](../java-essentials/module-14-jpa-hibernate/README.md). MySQL is
the chosen dialect; SQL behavior and syntax are not identical across engines.

## Setup

Prerequisites: Docker Engine with Docker Compose v2 or newer, Linux containers,
and an available host port **3309**. Docker Desktop is one Windows option. No
local MySQL installation, Workbench, Java, or Gradle installation is needed for
this SQL-only lab. Compose uses the existing official `mysql:8.4` image; a
Dockerfile is unnecessary because no custom image is built.

In PowerShell from the repository root:

```powershell
Set-Location sql-lab
Copy-Item .env.example .env
```

Edit `.env` and replace both placeholders with **different local-only
passwords**. `.env` is ignored by Git. Then:

```powershell
docker compose config --quiet
docker compose up -d --wait
docker compose ps
```

`config --quiet` validates the resolved configuration without printing
credentials. `up -d --wait` starts MySQL in the background and waits for its
schema health check; `ps` shows status and ports. Defaults are database
`sql_lab`, application user `sql_student`, and host port `3309`, bound only
to `127.0.0.1`. Existing `MYSQL_*` process environment variables override
`.env` substitutions. These credentials and privileges are for a disposable
local lab, not production.

The initialization files `docker\init\01-schema.sql` and `02-seed.sql` run
automatically **only when the named volume is first initialized**. Editing
them later does not update an existing database; neither does editing `.env`
change accounts or passwords already stored in that volume.

## Run the exercises

The MySQL client is already installed **inside the container**. From `sql-lab`,
open an interactive session, then enter your application password at the
prompt:

```powershell
docker compose exec mysql mysql -u sql_student -p sql_lab
```

If you changed the user or database in `.env`, use those values in the command.
These are **MySQL client commands**, typed at the `mysql>` prompt:

```sql
SOURCE /exercises/01-querying/01-select-filter-sort.sql;
SOURCE /exercises/02-aggregates/01-group-having.sql;
SOURCE /exercises/04-window-functions/02-running-totals.sql;
SOURCE /exercises/05-ctes/02-recursive-hierarchy.sql;
EXIT;
```

Forward slashes above are paths **inside the Linux container**, not Windows
filesystem paths. The `exercises` directory is mounted there read-only;
`SOURCE` is a MySQL client command, not SQL understood by JDBC or every other
database client. Read a script before running it, compare results with the
explanations below, then try changing a predicate or ordering in your own query.

The first five folders contain read-only `SELECT` examples. The `06-mutations`
folder deliberately changes data: the CRUD script uses a transaction and
rolls it back; the DDL and commit/rollback scripts use connection-local
temporary tables.
Run each script to completion in a fresh session. If interrupted during the
transaction exercise, issue `ROLLBACK;` before doing anything else or disconnect;
do not run DDL inside that unfinished transaction.

## Organization and study path

| Folder | Topics |
| --- | --- |
| `docker/init` | Schema and deterministic seed data, run once for a fresh volume |
| `exercises/01-querying` | SELECT, WHERE, DISTINCT, sorting, limits, operators, NULL, CASE, dates |
| `exercises/02-aggregates` | SUM, AVG, COUNT, MIN, MAX, GROUP BY, HAVING |
| `exercises/03-joins` | Inner, outer, cross, self joins, sets, subqueries, EXISTS |
| `exercises/04-window-functions` | Ranking, offsets, running totals, window frames |
| `exercises/05-ctes` | Chained and recursive CTEs |
| `exercises/06-mutations` | CRUD, savepoints, commit, rollback, temporary-table DDL |

These are runnable learning examples, not migrations or a benchmark suite.
The [roadmap](#next-phases) identifies material intentionally deferred from
this first phase.

## Relational terminology and dataset

A **database/schema** is a namespace for tables in MySQL. A **table** consists
of rows and columns. A **primary key** identifies a row; a **foreign key**
references a key in another table. A **constraint** keeps invalid states out
of the database. A **query** describes a result; the optimizer chooses a plan
to obtain it. A **transaction** groups operations into a unit of work.

```text
departments 1 ---- * employees 1 ---- * orders * ---- 1 customers
                         |                 |
                         | manager         1
                         v                 |
                     employees             * order_items * ---- 1 products
                                                                    |
categories 1 ---- * categories (parent)                             *
categories 1 -------------------------------------------------------+
```

The schema has departments, employees with optional managers, customers,
hierarchical categories, products, orders, and order items. IDs are primary
keys; order items use a composite `(order_id, product_id)` key. Their
`unit_price` captures a sale price, so historical order totals do not change
when the product's current price changes.

Seed data deliberately includes a department without employees, an employee
without a department, a customer without orders, a customer with a NULL city,
salary ties, repeated orders for one customer, and a category hierarchy.
These cases make outer joins, NULL handling, ranking, and recursion observable.
For example order 1 totals **1050.00**, and Alice's two paid orders total
**1150.00**.

## Querying fundamentals

```sql
SELECT department_id, COUNT(*) AS employees
FROM employees
WHERE salary >= 6000
GROUP BY department_id
HAVING COUNT(*) >= 2
ORDER BY employees DESC, department_id;
```

Conceptually, `FROM`/`JOIN` forms rows, `WHERE` filters them, `GROUP BY`
forms groups, `HAVING` filters groups, and `SELECT`, `ORDER BY`, and `LIMIT`
shape the result. SQL optimizers may execute operations differently while
preserving their semantics. `DISTINCT` removes duplicate **selected rows**.
`ORDER BY` is required for a guaranteed ordering; include a unique tie breaker
when paging with `LIMIT`/`OFFSET`.

`LIKE` uses `%` for any sequence and `_` for one character; comparison behavior
also depends on collation. `IN` tests membership, `BETWEEN` includes both
endpoints, and `EXISTS` tests whether a subquery produces a row. SQL uses
three-valued logic: `NULL = NULL` evaluates to `UNKNOWN`, not true. Use
`IS NULL` / `IS NOT NULL`; MySQL's `<=>` is a dialect-specific null-safe
equality. `COALESCE` selects the first non-null value, `NULLIF(a,b)` returns
null if its arguments compare equal, and `CASE` computes conditional values.

`COUNT(*)` counts rows; `COUNT(column)` ignores null values. After a LEFT JOIN,
count a non-nullable child column to get zero for a parent without children.
`SUM`, `AVG`, `MIN`, and `MAX` generally ignore NULL inputs. `WHERE` filters
rows **before** grouping; `HAVING` filters the resulting groups.

The date script demonstrates `DATE`, `DATETIME`, `DATEDIFF`, `DATE_ADD`, and
`DATE_FORMAT`. `DATETIME` has no stored timezone; `TIMESTAMP` and session
timezone conversion have different semantics. For timestamp filtering prefer
half-open ranges (`>= start AND < next_start`) to avoid excluding time-of-day
values. Do not assume the JVM's timezone and the database session's timezone
are the same.

## Joins, sets, and subqueries

`INNER JOIN` returns matching rows. `LEFT JOIN` retains left-side rows with no
match and fills right-side columns with NULL. A filter on the right-side table
in `WHERE` can eliminate those unmatched rows; placing it in `ON` can preserve
them. A **self join** joins a table to itself, as with employee managers.
`CROSS JOIN` produces a Cartesian product; output can grow rapidly.

MySQL has no `FULL OUTER JOIN`. The example combines a left join with unmatched
rows from the other side using `UNION ALL`, preserving duplicates rather than
incorrectly removing them. `UNION` removes duplicates; `UNION ALL` preserves
them. MySQL 8.4 also supports `INTERSECT` and `EXCEPT` (introduced in MySQL
8.0.31). Add an outer `ORDER BY` when a set operation needs deterministic
output.

A **scalar subquery** returns one value; a **derived table** is a subquery in
`FROM`; a **correlated** subquery refers to an outer row. `EXISTS` expresses
existence without duplicating an outer row for every match. `IN` can be equally
clear, and optimizers may transform either into similar plans: measure rather
than assume one is always faster. Beware `NOT IN` when its subquery can return
NULL; `NOT EXISTS` is usually easier to reason about for anti-joins.

## Window functions

Unlike `GROUP BY`, a window calculation generally retains each input row.
`PARTITION BY` creates independent groups and `ORDER BY` orders each group:

```sql
SUM(total) OVER (
    PARTITION BY customer_id ORDER BY ordered_at, id
    ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
)
```

`ROW_NUMBER` numbers rows; `RANK` leaves gaps after ties; `DENSE_RANK` does
not. Ties depend on **all** expressions in the window ordering, so the ranking
example uses salary alone for ranks but includes ID for deterministic row
numbers. `NTILE(2)` divides ordered rows into approximately equal buckets.
`LAG` and `LEAD` examine adjacent rows. `FIRST_VALUE` and `LAST_VALUE` depend
on the window **frame**; an explicit frame ending at `UNBOUNDED FOLLOWING` is
important when `LAST_VALUE` should see the last row in the partition rather
than merely the current frame. The running-total example uses `ROWS` and a
unique ordering to make each step deterministic.

## Common table expressions

`WITH` names a query for use by a later query; chained CTEs can make a
multi-stage calculation easier to read. A CTE is not a promise that data is
materialized or cached: the optimizer chooses its strategy.

`WITH RECURSIVE` combines an **anchor** query with a recursive member. The
hierarchy examples start at roots and follow parent/manager links. A visited
path and depth limit guard traversal from runaway loops. A disconnected cycle
with no reachable root will not appear in a root-based traversal; cycle
prevention also belongs in data validation, not only the query.

## DDL, CRUD, constraints, and transactions

**DDL** defines structures (`CREATE`, `ALTER`, `DROP`, `TRUNCATE`); **DML**
changes rows (`INSERT`, `UPDATE`, `DELETE`); `SELECT` reads them. The
initialization schema demonstrates `PRIMARY KEY`, `UNIQUE`, `NOT NULL`,
`CHECK`, `DEFAULT`, and foreign keys:

| Relationship | Deletion rule | Effect |
| --- | --- | --- |
| Order -> order items | `ON DELETE CASCADE` | Deleting an order removes its items |
| Department -> employees | `ON DELETE SET NULL` | Employees remain without a department |
| Customer -> orders | `ON DELETE RESTRICT` | A customer with orders cannot be deleted |

The CRUD lesson starts a transaction, inserts and updates a practice customer,
uses a savepoint, rolls back to it, deletes the row, and finally rolls back the
whole transaction. `COMMIT` instead makes successful transactional changes
durable; it is not used in that script so the shared fixture remains unchanged.
`SAVEPOINT` provides partial rollback within the current transaction. A
separate temporary-table example commits a balance of 100.00, changes it to
60.00 in a new transaction, and rolls that change back to 100.00. The temporary
table disappears on disconnect even though its insert was committed; ordinary
InnoDB table rows would persist after commit.

MySQL DDL such as `ALTER TABLE` and `TRUNCATE` can cause **implicit commits**;
do not assume rollback undoes schema changes or `TRUNCATE`. `DELETE` removes
rows and can be rolled back in an InnoDB transaction; `TRUNCATE` is DDL, resets
table state such as auto-increment, and has foreign-key restrictions. The DDL
example uses a temporary table and deliberately does not run inside the CRUD
transaction. Never run destructive statements on an unfamiliar database.

InnoDB transactions support the ACID goals: atomicity, consistency, isolation,
and durability. Isolation defines which concurrent changes are visible; it
does not magically prevent every business-level race. The details of isolation,
locks, lost updates, deadlocks, and concurrent sessions are deferred to a
dedicated phase rather than simulated by a single-session script.

## Stop and reset

From `sql-lab`:

```powershell
docker compose logs --tail 50 mysql
docker compose down
```

`down` stops the container but keeps its named volume. To **permanently erase
this SQL Lab's data** and recreate the initial schema and fixtures:

```powershell
docker compose down --volumes
docker compose up -d --wait
```

Run that only from the SQL Lab Compose project after confirming its data is
disposable; do not use it to reset the JDBC or JPA labs. Changes to credentials
or init scripts take effect on a newly initialized volume. If connection fails,
check Docker, `docker compose ps`, host port conflicts, and the credentials
actually used when the volume was initialized.

## Next phases

The selected first phase is intentionally not an exhaustive SQL course. A
useful progression after these examples is:

1. **Schema design:** 1NF/2NF/3NF, carefully justified denormalization,
   additional foreign-key exercises, views, and safe schema migrations.
   MySQL has ordinary views but no native materialized views; a maintained
   summary table has different freshness and consistency tradeoffs.
2. **Performance:** indexes (B-tree, composite and covering), `EXPLAIN` and
   `EXPLAIN ANALYZE`, reading access paths and join plans, sargability,
   cardinality, leading wildcards, N+1, and controlled slow-query logging.
   Execution plans depend on data size, statistics, and MySQL version.
3. **Concurrency:** reproducible two-session experiments for isolation,
   snapshots, phantom reads, lost updates, locks, deadlocks, optimistic and
   pessimistic locking. Include explicit cleanup and timeouts.
4. **Programmability:** stored procedures/functions, triggers, cursors versus
   set-based alternatives, and MySQL `INSERT ... ON DUPLICATE KEY UPDATE`.
5. **Administration and safety:** least-privilege users/roles, GRANT/REVOKE,
   prepared statements and SQL injection, backup/restore, and recovery
   exercises in an explicitly disposable environment.

Additional high-value topics: collations and case sensitivity; timezone and
`TIMESTAMP`/`DATETIME` semantics; SQL migration/versioning; keyset pagination;
bulk import/export; and measuring query behavior with representative data.
For outside practice, try SQLZoo, HackerRank, LeetCode SQL, or StrataScratch;
adapt exercises to MySQL rather than assuming PostgreSQL-specific syntax.
