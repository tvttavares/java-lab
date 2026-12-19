# SQL Lab: Learning MySQL

SQL Lab is an independent, hands-on lab for learning relational databases and
MySQL. Its current exercises cover query fundamentals, aggregation, joins,
window functions, chained and recursive CTEs, transactions, indexes and query
plans, normalization, views, prepared statements, and database privileges.
Each numbered script is a focused lesson to read, execute, and modify.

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
SOURCE /exercises/07-performance/01-indexes-and-plans.sql;
SOURCE /exercises/08-schema-design/01-normalization.sql;
SOURCE /exercises/08-schema-design/02-views-and-migrations.sql;
SOURCE /exercises/09-security/01-prepared-statements.sql;
EXIT;
```

Forward slashes above are paths **inside the Linux container**, not Windows
filesystem paths. The `exercises` directory is mounted there read-only;
`SOURCE` is a MySQL client command, not SQL understood by JDBC or every other
database client. Read a script before running it, compare results with the
explanations below, then try changing a predicate or ordering in your own query.

Folders `01`–`05` contain read-only `SELECT` examples. The `06-mutations`
exercises change data inside transactions or use connection-local temporary
tables. The performance and prepared-statement exercises also use temporary
tables; `EXPLAIN ANALYZE` executes the `SELECT` it describes. The views exercise
creates or replaces persistent views in the lab database, and the admin-only
roles exercise creates a persistent role and user. Run it only if you intend
to practice account privileges; the reset instructions remove those changes
by recreating the disposable volume.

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
| `exercises/07-performance` | Indexes, EXPLAIN, EXPLAIN ANALYZE, sargability |
| `exercises/08-schema-design` | Normalization, views, and temporary migration examples |
| `exercises/09-security` | Prepared statements, roles, GRANT/REVOKE |

These are runnable learning examples, not production migrations or a
benchmark suite. The [roadmap](#next-phases) lists additional SQL and database
operations topics that have not yet been implemented.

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

## Schema design, normalization, and views

`exercises/08-schema-design/01-normalization.sql` creates only a temporary,
deliberately denormalized order export. Customer facts repeat on each line;
product facts are mixed with order-line facts. The script contrasts that
shape with the lab's normalized customer, product, order, and order-item
tables. Consider the functional dependencies:

```text
customer_id -> customer_name, customer_email
product_id  -> product_name, current_product_price
(order_id, product_id) -> quantity, sale_unit_price
order_id -> customer_id
```

In 1NF, represent each attribute as one value per row/column and avoid
repeating groups. In 2NF, non-key attributes in a table with a composite key
must depend on the whole key, not only part of it. In 3NF, non-key attributes
should depend on the key, the whole key, and nothing but the key; avoid
transitive facts such as storing customer email redundantly on every order
line. These are practical design guides, not a substitute for understanding
real business dependencies. The order-item sale price is deliberately a
snapshot; it is not the product's current price and should not be normalized
away.

`exercises/08-schema-design/02-views-and-migrations.sql` creates repeatable
views using `CREATE OR REPLACE VIEW`. A normal view stores a query definition;
it does not store a precomputed result. The aggregate view summarizes customers
and order totals, while the active-products view demonstrates a simple view.
Aggregate and multi-table views are generally not directly updatable. MySQL has
**no native materialized views**: a summary table maintained by a job or
trigger is a different design that introduces refresh, staleness, and
consistency questions.

The same file adds a column and unique constraint to a temporary copy of
`products`, illustrating DDL without altering the lab's shared schema. In a
real project, use reviewed, versioned migrations and test them against a
backup/staging copy. MySQL DDL may implicitly commit, so do not treat an
`ALTER TABLE` migration as an ordinary rollback-safe transaction.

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

## Performance and query-plan diagnosis

The original query exercises covered filtering and date ranges but did **not**
include `EXPLAIN`, `EXPLAIN ANALYZE`, profiling, or a systematic index
comparison. `exercises/07-performance/01-indexes-and-plans.sql` fills that gap
with a deterministic, connection-local fixture of 10,000 rows. It never
modifies the shared seed tables or leaves a persistent index behind.

Run it in one MySQL client session:

```sql
SOURCE /exercises/07-performance/01-indexes-and-plans.sql;
```

The script compares the same selective aggregate with and without a composite
index and uses `EXPLAIN ANALYZE` to execute each query and report actual
iterator timing/row counts. It also contrasts a date function on the indexed
column with a half-open range, a leading-wildcard search, a leftmost-prefix
lookup, and a covering-index aggregate. `EXPLAIN` displays an estimated plan
without running the statement; `EXPLAIN ANALYZE` **does run it**, so only use
the latter on reviewed, safe `SELECT` queries in this lab.

Read the plan rather than expecting a particular index name or row count:

- `key` / used key parts show the chosen index; `type` and `rows` in traditional
  `EXPLAIN` are estimates, not actual work.
- In `EXPLAIN ANALYZE`, compare estimated rows with actual rows and loops, and
  inspect time spent in each iterator.
- Composite B-tree indexes are ordered left-to-right. `(tenant_id, event_day,
  amount)` can support predicates beginning with `tenant_id`; a predicate only
  on `event_day` cannot generally use that index as a direct leftmost-prefix
  lookup.
- A covering index contains the values a query needs, which can avoid reading
  base-table rows. More indexes consume space and make inserts/updates costlier.
- Applying a function to an indexed column and using a leading wildcard often
  prevents an ordinary B-tree range lookup. Prefer a sargable half-open date
  range when its semantics match.
- Even when an index is available, the optimizer may correctly choose a table
  scan for small tables or low-selectivity predicates. `IGNORE INDEX` here is a
  controlled comparison, not a production hint recommendation.

The fixture intentionally makes plans easier to inspect; it does not model
production-scale latency, cache state, contention, or data distribution.
Repeat with changed selectivity and compare. A plan is evidence for one query,
data shape, statistics state, and MySQL version—not a universal promise.
MySQL's `EXPLAIN ANALYZE` uses tree output and is available in supported MySQL
8.0 releases, including 8.4.

An application that loads a parent and then issues a separate child query for
each parent demonstrates the **N+1 pattern**: one query plus N additional
queries. The joins and aggregate examples show how set-based SQL can fetch
related data together, but this lab does not yet include a measured Java/JPA
N+1 trace. Compare application query logs and row counts before changing a
fetch strategy; a join can also multiply rows or transfer unnecessary data.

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

## Prepared statements, permissions, and backups

`exercises/09-security/01-prepared-statements.sql` creates a temporary user
table and runs a SQL-shaped input against it twice. The deliberately unsafe
query concatenates input into SQL, changing the predicate and matching all
three demo rows. The prepared query binds the same text as a value and matches
none. The table disappears when the session closes. This is a safe illustration
only: application code should bind user values with prepared statements
(JDBC `PreparedStatement`, for example), never try to sanitize SQL by hand.
Placeholders represent values, not table names or SQL keywords; allowlist any
dynamic SQL structure separately.

`exercises/09-security/02-roles-and-grants.sql` is **admin-only** and assumes
the default database name `sql_lab` and that the summary view has already been
created. It creates a narrowly scoped reader role/account, grants `SELECT` on
the summary view only, displays privileges, and demonstrates revoke/restore.
Run it from a MySQL session connected as root, not as `sql_student`:

```powershell
docker compose exec mysql mysql -u root -p sql_lab
```

Then at the `mysql>` prompt:

```sql
SOURCE /exercises/08-schema-design/02-views-and-migrations.sql;
SOURCE /exercises/09-security/02-roles-and-grants.sql;
EXIT;
```

MySQL generates and prints an initial password when creating the reader; save
it privately if needed, and do not paste it into source control, chat, shell
history, or logs. `CREATE USER IF NOT EXISTS` does not reset an existing
account's password. To test its limited access in a separate session:

```powershell
docker compose exec mysql mysql -u sql_lab_reader -p sql_lab
```

`SELECT * FROM v_customer_order_totals;` should work; querying `customers`
directly should be denied. If you changed the configured database name, change
the `sql_lab` qualifier in the grants script. This account exercise changes
the MySQL accounts/permissions in the persistent container, so resetting only
the Compose volume removes it.

For a basic local backup and isolated restore, run from `sql-lab` in
**PowerShell 7** (native-command redirection preserves the SQL dump bytes).
Keep the dump outside source control; the restore target below is a separate
empty database so it cannot overwrite the running lab:

```powershell
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqldump --single-transaction --routines --triggers -u root "$MYSQL_DATABASE"' > $env:TEMP\sql-lab-backup.sql
docker compose exec mysql mysql -u root -p -e "CREATE DATABASE sql_lab_restore;"
Get-Content "$env:TEMP\sql-lab-backup.sql" -Raw | docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -u root sql_lab_restore'
```

The dump file may contain sensitive data; it is local and is not automatically
encrypted. Back up into an appropriately protected location and test restores
on an empty disposable database before relying on them. Delete the temporary
database manually after verifying the restore. This is an introductory
single-database logical dump, not a production backup strategy: it omits
server accounts/grants, binary logs, point-in-time recovery, and operational
checks. Restore can overwrite or conflict with existing objects; understand the
target before piping SQL into it.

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

Performance diagnostics, basic normalization/views, and introductory SQL
security/backup examples are now implemented. A useful next progression is:

1. **Deeper schema lifecycle:** normalization practice, reversible/forward-only
   migration planning, foreign-key action comparisons, and summary-table
   freshness strategies.
2. **Deeper performance:** larger representative fixtures, join-plan
   comparisons, statistics/cardinality, index write/storage costs, pagination,
   and safe slow-query logging. N+1 diagnosis in a Java/JPA caller can be a
   companion exercise.
3. **Concurrency:** reproducible two-session experiments for isolation,
   snapshots, phantom reads, lost updates, locks, deadlocks, optimistic and
   pessimistic locking. Include explicit cleanup and timeouts.
4. **Programmability:** stored procedures/functions, triggers, cursors versus
   set-based alternatives, and MySQL `INSERT ... ON DUPLICATE KEY UPDATE`.
5. **Operations and security:** backup/restore validation, recovery, privilege
   design for more than one role, and injection exercises across API/JDBC
   boundaries in explicitly disposable environments.

Additional high-value topics: collations and case sensitivity; timezone and
`TIMESTAMP`/`DATETIME` semantics; SQL migration/versioning; keyset pagination;
bulk import/export; and measuring query behavior with representative data.
For outside practice, try SQLZoo, HackerRank, LeetCode SQL, or StrataScratch;
adapt exercises to MySQL rather than assuming PostgreSQL-specific syntax.
