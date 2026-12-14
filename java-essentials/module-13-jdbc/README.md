# Module 13: JDBC, MySQL, and the DAO Pattern

This module uses **plain JDBC** to connect Java to MySQL. There is no Spring,
Hibernate, JPA, connection-pooling library, or ORM. The goal is to see the SQL,
parameter binding, row mapping, resource lifetimes, and transaction boundaries
that a persistence framework would otherwise help manage.

The small domain is a **Department with many Sellers**. Runnable examples cover
connections, statements, prepared statements, result sets, cursor movement,
CRUD, generated keys, transactions, and batches. The DAO project separates
contracts from JDBC implementations and wires them with a simple factory.

## Prerequisites

- **JDK 25**, with `JAVA_HOME` configured, and the repository's Gradle wrapper.
- **Docker Engine with Docker Compose v2 or newer**. Docker Desktop is one
  option on Windows; it must be running with Linux containers enabled.
- An available host port, **3307** by default. A local MySQL installation,
  MySQL Workbench, and a separate Gradle installation are not needed.

Gradle resolves MySQL Connector/J `9.5.0`; Compose uses the MySQL `8.4` LTS image.
The image tag follows the 8.4 patch line rather than pinning an image digest.
JDBC itself is part of the JDK's `java.sql` module; Connector/J is the
vendor-provided runtime driver, not another application framework.

## 1. Start the database

### Compose file versus Dockerfile

`compose.yaml` is Docker Compose's current preferred configuration filename.
The older names `docker-compose.yaml` and `docker-compose.yml` are also
supported; renaming is not necessary. Run `docker compose` from this module
directory and it discovers the file automatically.

A **Dockerfile** describes how to build a custom image. A **Compose file**
describes how to run services, including their images, environment, ports,
volumes, and health checks. This lab uses Compose to run one existing official
`mysql:8.4` image, so it does not need a Dockerfile.

From `java-essentials\module-13-jdbc` in PowerShell:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace both password placeholders with your own **different,
local-only passwords**. The file is ignored by Git. Then:

```powershell
docker compose config --quiet
docker compose up -d --wait
docker compose ps
```

These are Docker CLI commands executed **from PowerShell**, not PowerShell
environment-variable assignments:

| Command | Explanation |
| --- | --- |
| `docker compose config --quiet` | Resolves configuration and `.env` substitutions and validates the result. `--quiet` suppresses normal configuration output; errors still appear. It does not create or start containers. |
| `docker compose up -d --wait` | Downloads the image if missing, creates required resources, and starts MySQL. `-d` runs the container in the background. `--wait` waits for the configured health check to succeed and reports startup failures. |
| `docker compose ps` | Shows this Compose project's containers, their running/health status, and published ports. It does not start or stop them. |

Compose starts **one MySQL container**, initializes the schema and sample data,
waits until a query against the department table succeeds, and stores the
database in a named volume. The host binding is limited to `127.0.0.1`; other
computers cannot reach the published port through that binding.

| Compose setting | Default / role |
| --- | --- |
| `MYSQL_DATABASE` | `jdbc_lab` |
| `MYSQL_USER` | `jdbc_student`, a non-root application user |
| `MYSQL_PASSWORD` | Required local application-user password |
| `MYSQL_ROOT_PASSWORD` | Required separate administrator password |
| `MYSQL_PORT` | `3307` on the host; MySQL listens on `3306` inside the container |

These settings are for an isolated learning environment, not production
credential management or hardening. The application user has privileges on
this lab database; a production account should have only required privileges.

## 2. Configure Java and run the examples

### Recommended: load the matching settings from .env

Java and Gradle do not natively load Compose's `.env`. The provided helper asks
Compose to resolve that file, then maps the database name, host port, user, and
application password to Java's `JDBC_*` variables. From the module directory:

```powershell
.\Import-JdbcEnvironment.ps1
Set-Location ..
```

Run the Gradle example commands below in **that same PowerShell session**.
The helper works without starting containers or connecting to MySQL; Docker
Compose must be installed. It resolves paths relative to its own location, so
you can also invoke it from another directory using its full or relative path.
It requires a fixed published port, as configured by default.

The helper uses Compose's parser, so quoted values and interpolation follow
Compose rules rather than a homemade `.env` parser. Exported `MYSQL_*` process
variables take precedence over `.env`, just as they do for `docker compose up`.
Remove stale overrides if you want the file's values to win. The helper
overwrites the three `JDBC_*` variables, does **not** export the root password,
does not print credentials, and does not change Windows user/machine settings.
Rerun it after editing `.env`; an already initialized MySQL volume still keeps
its existing accounts and passwords.

If PowerShell blocks scripts, inspect the file and follow your machine's
execution-policy rules; manual assignments below remain an alternative.
Direct IDE Java runs do not inherit variables set in a separate terminal:
configure their environment in the IDE, or run these examples through Gradle
from the configured terminal.

### Alternative: set the variables manually

In the PowerShell session used to launch Gradle:

```powershell
$env:JDBC_USER = 'jdbc_student'
$env:JDBC_PASSWORD = '<the MYSQL_PASSWORD value you chose in .env>'
$env:JDBC_URL = 'jdbc:mysql://localhost:3307/jdbc_lab?sslMode=DISABLED&allowPublicKeyRetrieval=true'
Set-Location ..
```

`$env:NAME = 'value'` sets an environment variable in the **current PowerShell
process**. Programs launched from that session, including Gradle and its Java
processes, inherit it. It does not permanently set a Windows user or
machine-wide variable, does not update `.env`, and does not change already
running programs or other terminal windows. Closing the terminal discards these
session settings.

| Assignment | What Java uses it for |
| --- | --- |
| `$env:JDBC_USER = 'jdbc_student'` | The MySQL application account, not the root account |
| `$env:JDBC_PASSWORD = '...'` | That account's password; replace the placeholder with your actual local value |
| `$env:JDBC_URL = 'jdbc:mysql://...'` | Driver type, server, published port, database name, and connection options |

You are now in `java-essentials`. With manual assignments, changes to the port,
database name, or user in `.env` must also be reflected here. `JDBC_PASSWORD` is
required; `JDBC_USER` and `JDBC_URL` have the local defaults shown above.
Do not include credentials in a JDBC URL or commit your passwords. Clear the
variables when finished, if keeping the terminal open:

```powershell
Remove-Item Env:JDBC_USER, Env:JDBC_PASSWORD, Env:JDBC_URL -ErrorAction SilentlyContinue
```

### Run the examples

```powershell
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.ConnectionExample"
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.StatementExample"
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.PreparedStatementExample"
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.CursorExample"
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.CrudExample"
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.TransactionExample"
.\gradlew.bat :module-13-jdbc:runExample "-PmainClass=lab.essentials.jdbc.examples.BatchExample"
```

On a POSIX shell, use `export JDBC_PASSWORD='...'`, set the other matching
variables, and replace `.\gradlew.bat` with `sh gradlew`.

The default JDBC URL disables TLS and permits RSA public-key retrieval for
local MySQL authentication. **Use these options only for this loopback lab.**
For remote or production connections, configure trusted certificates and
verified TLS instead of copying this URL.

| Example | What to observe | Persistent changes |
| --- | --- | --- |
| `ConnectionExample` | Driver and database metadata, validity, auto-commit, isolation | None |
| `StatementExample` | Fixed SQL and forward `next()` traversal | None |
| `PreparedStatementExample` | Bound decimal parameter and filtered rows | None |
| `CursorExample` | Scrollable navigation over departments ordered by ID | None |
| `CrudExample` | Generated IDs, reads, updates, deletes, joined sellers | Creates and then deletes its own pair on normal completion |
| `TransactionExample` | Successful commit, then duplicate-email rollback across two DAOs | Keeps the successful pair for inspection |
| `BatchExample` | `addBatch`, `executeBatch`, update counts, transaction wrapper | Keeps two new departments |

The mutating examples use separate new rows, not the seed IDs. Repeated
transaction and batch runs intentionally add rows; UUIDs distinguish runs.
`CrudExample` uses auto-commit to expose individual CRUD operations, so an
interruption or failure can leave its partially completed work behind.

## 3. Inspect and stop MySQL

From `java-essentials\module-13-jdbc`, connect using the client already inside
the container. The password prompt avoids putting the password in arguments:

```powershell
docker compose exec mysql mysql -u jdbc_student -p jdbc_lab
```

Use your configured user/database if you changed the defaults. In the client:

```sql
SELECT * FROM department ORDER BY id;
SELECT * FROM seller ORDER BY id;
SHOW CREATE TABLE seller;
EXIT;
```

```powershell
docker compose logs --tail 50 mysql
docker compose down
```

`down` stops the container but **preserves the named volume**. Initialization
scripts in `docker\init` run only when the data directory is empty. Editing a
script or changing `.env` does not update an existing database or its accounts.
To intentionally erase **this Compose project's lab data** and initialize
again, run the following from the module directory:

```powershell
docker compose down --volumes
docker compose up -d --wait
```

Do not use the volume-reset command on a database containing data you need.

## How JDBC fits together

```text
Java application
    |
    v
JDBC API: DriverManager, Connection, Statement, ResultSet
    |
    v
Vendor driver: MySQL Connector/J
    |
    v
MySQL server (the Compose container)
```

`DriverManager.getConnection(url, user, password)` locates a registered driver
that understands the URL and asks it for a connection. Current JDBC drivers
register through Java's service-provider mechanism when their JAR is present;
manual `Class.forName("com.mysql.cj.jdbc.Driver")` is not needed here.
Different drivers can implement the same JDBC interfaces, but SQL dialects,
data types, capabilities, authentication, and behavior still differ.

`Database.open()` opens a **fresh connection** per call, rather than sharing a
static global connection. A connection represents a database session, owns
transaction state, and is not something to share concurrently between threads.
Applications with many requests generally use a `DataSource` and connection
pool; that is deliberately outside this module.

## Statements, parameters, and results

| API | Use |
| --- | --- |
| `Statement` | Execute fixed SQL without parameter binding |
| `PreparedStatement` | Execute SQL with typed `?` value parameters |
| `executeQuery()` | Return a `ResultSet`, normally for `SELECT` |
| `executeUpdate()` | Return an affected-row count for `INSERT`, `UPDATE`, or `DELETE` |
| `execute()` | Handle SQL whose first result may be a result set or an update count |
| `CallableStatement` | Call stored procedures; not required for this CRUD project |

A `PreparedStatement` inherits from `Statement`, but receives its SQL when it
is prepared. Bind parameters with `setString`, `setInt`, `setBigDecimal`, and
`setObject` before calling its parameterless execution method. Parameter indexes
start at **1**, not 0. Do not quote the `?` placeholder.

Binding values keeps SQL syntax separate from input, including quotes and
SQL-looking text. Never build SQL by concatenating untrusted input.
Placeholders cannot represent table names, column names, or sort direction;
choose such structural options from a fixed allowlist. Preparing a statement
does not guarantee server-side preparation or a particular performance gain:
that depends on the driver and its configuration.

`Statement.RETURN_GENERATED_KEYS` requests the ID assigned by `AUTO_INCREMENT`.
After insertion, `getGeneratedKeys()` returns another result set; call
`next()` before reading its first column. Do not use `SELECT MAX(id)` as a
substitute: another session may have inserted a row. IDs can have gaps after
rollbacks and deletions; they are not row counts.

### Mapping rows to Java

A result set initially points **before the first row**. A successful `next()`
positions it on a row; false means there are no more rows. Read column values
only while positioned on a valid row. Column labels are clearer than numerical
indexes, although both are 1-based when indexes are used.

`JdbcSellerDao` explicitly selects columns and aliases joined department
columns, avoiding ambiguous `id` and `name` labels. Each returned `Seller`
contains a mapped `Department`. This is manual mapping, not ORM identity
management, lazy loading, or change tracking. Updating a Java object alone
does not update the database: call the DAO's update operation.

| SQL type in the schema | Java type / JDBC operation |
| --- | --- |
| `INT` | `Integer` / `getInt`, `setInt` |
| `VARCHAR` | `String` / `getString`, `setString` |
| `DATE` | `LocalDate` / `getObject(..., LocalDate.class)`, `setObject` |
| `DECIMAL(12,2)` | `BigDecimal` / `getBigDecimal`, `setBigDecimal` |

Use `new BigDecimal("1234.56")`, not a binary floating-point constructor for
currency. SQL constraints remain authoritative; the record constructors
perform only basic validation. A transient record has a null ID; `insert`
returns a new record with the generated ID and does not mutate its argument.

The schema's mapped columns are `NOT NULL`. For nullable columns, primitive
getters can be misleading: `getInt` returns zero for SQL `NULL`; immediately
call `wasNull()` to distinguish null from a genuine zero, or use an appropriate
nullable `getObject` conversion. Use `setNull(index, Types.INTEGER)` when
binding a typed SQL null. The integration tests demonstrate `wasNull()`.

## ResultSet navigation

The default result set is typically **forward-only and read-only**. Request
`TYPE_SCROLL_INSENSITIVE` and `CONCUR_READ_ONLY` when creating the statement
to use the navigation in `CursorExample`. The example checks the driver's
capability rather than assuming every JDBC implementation supports it.

| Method | Meaning |
| --- | --- |
| `next()` | Move forward one row; false when no row is available |
| `previous()` | Move backward one row |
| `first()` / `last()` | Move to the first / last row |
| `beforeFirst()` / `afterLast()` | Move outside the row range; these return void |
| `absolute(2)` | Move to row 2 (1-based), not ID 2 |
| `absolute(-1)` | Move to the last row, counting backward from the end |
| `absolute(0)` | Move before the first row and return false |
| `relative(-1)` | Move one row backward relative to the current position |
| `getRow()` | Current row number, or zero when not on a row |
| `isBeforeFirst()` / `isAfterLast()` | Inspect boundary position; both are false for an empty result |

Navigation methods returning boolean must be checked before accessing a row.
The example handles empty and one-row results as well as multiple rows.
`ORDER BY id` provides deterministic row ordering. Row positions are not
primary keys, and scrolling is not the same as SQL pagination.

Insensitive results do not generally reflect later changes to underlying
data. Scrollable results may require substantial client-side buffering; prefer
forward-only traversal for large results. This read-only result set cannot
update the database through `updateRow`; use explicit DAO updates instead.

## The DAO project

```text
examples / SellerRegistrationService
                   |
                   v
                DaoFactory ---- receives caller's Connection
                 /      \
                v        v
       DepartmentDao    SellerDao           contracts
                ^        ^
                |        |
   JdbcDepartmentDao    JdbcSellerDao       SQL and row mapping
                 \      /
                  v    v
            same JDBC Connection

Department (1) <---------------- (*) Seller
  id, name                           id, name, email, birthDate,
                                     baseSalary, department
```

`model` contains entities represented as immutable records. `dao` contains
interfaces and the factory. `dao.impl` contains JDBC implementations.
`db` contains configuration, connection creation, and transaction handling.
`service` coordinates an atomic use case across both DAOs.

Each DAO exposes `insert`, `update`, `deleteById`, `findById`, and `findAll`.
`SellerDao` also supports `findByDepartment`. A missing single result is
`Optional.empty()`; a multi-row query returns an empty list when no rows match.
Update and delete return false when no row matches, not a fabricated success.
MySQL Connector/J's default matched-row update semantics are assumed; changing
`useAffectedRows` can change the result of an update assigning identical values.

The factory is **manual dependency wiring**, not a dependency-injection
framework. It receives a connection and creates implementations of the DAO
interfaces. All DAOs created by that factory use the same connection and can
participate in the same transaction. The factory does not open hidden sessions.

For teaching purposes the contracts propagate checked `SQLException`, making
JDBC failures visible to callers. This means the contracts are not completely
technology-independent. A larger application might translate exceptions at
the persistence boundary while preserving the original cause and SQL details.

The seller email is unique; `department_id` is an indexed foreign key with
`ON DELETE RESTRICT`. MySQL rejects deleting a department that still has
sellers. Decide deliberately between restricting, reassigning, or cascading
in a real domain; do not silently delete related data.

## Resources and exception handling

Resource ownership is explicit:

1. The application opens and closes the `Connection`.
2. A DAO borrows that connection and closes its own statements.
3. Each query closes its result set before closing its statement.

Try-with-resources closes resources in reverse declaration order, even after
exceptions. Closing a connection is **not a substitute for explicitly
committing or rolling back**. DAOs return detached Java data, never a live
`ResultSet` whose statement is already closed.

`SQLException` provides `getMessage()`, `getSQLState()`, `getErrorCode()`, and
possibly chained exceptions via `getNextException()`. Try-with-resources may
also attach close failures as suppressed exceptions. SQLState class `23`
indicates an integrity constraint violation; MySQL's duplicate-email violation
is intentionally triggered and reported by `TransactionExample`. Other
failures propagate rather than being turned into null, an empty list, or
success. Avoid logging credentials or sensitive SQL parameter values.

## Transactions: auto-commit, commit, and rollback

New connections normally have **auto-commit enabled**. Each statement is its
own transaction. That is insufficient when several statements must either all
succeed or all fail.

`SellerRegistrationService.register` creates a department and then a seller:

```text
setAutoCommit(false)
    |
    +-- insert department using DepartmentDao
    +-- insert seller using SellerDao
    |
    +-- success: commit()
    |
    +-- failure: rollback(), then rethrow the original error
    |
restore auto-commit when the transaction was safely completed
```

Both statements must use the **same connection**. Committing within an
individual DAO would prevent the service from rolling back the whole use case.
`Transactions.execute` therefore owns the boundary and the DAOs never commit,
roll back, close, or change auto-commit on their injected connection.

The transaction example first commits a valid pair, then starts another
registration with the same email. Although the second department insert
succeeds initially, the seller insert fails and rollback removes that
department too. The first pair remains committed.

The helper rolls back SQL failures and unchecked failures, preserves rollback
or state-restoration failures as suppressed exceptions, and refuses to start
inside an existing manual transaction. It intentionally does not implement
nested transactions. If rollback fails, it does not switch auto-commit on,
because that switch might commit unresolved work; discard/close that connection.
If commit succeeds but restoring auto-commit fails, it reports an error even
though the data is already committed. A connection loss during commit can
leave the outcome uncertain: do not blindly retry non-idempotent operations.

Additional points to investigate:

- InnoDB provides transactional tables. DDL such as `CREATE TABLE`, `ALTER
  TABLE`, or `TRUNCATE TABLE` can cause implicit commits in MySQL; do not mix
  schema changes into a business transaction and expect rollback to undo them.
- Auto-increment allocations need not be rolled back.
- Keep transactions short to limit locks and contention.
- JDBC exposes isolation through `getTransactionIsolation` and
  `setTransactionIsolation`. MySQL InnoDB commonly defaults to
  `REPEATABLE_READ`; inspect the configured server rather than assuming.
- `Connection.setSavepoint` and `rollback(savepoint)` can undo part of a manual
  transaction. Savepoints are not independent nested transactions.
- A batch is not automatically atomic. `BatchExample` wraps the batch in one
  transaction; a `BatchUpdateException` can expose partial counts.
  Update counts may contain `Statement.SUCCESS_NO_INFO` or, for failed batch
  entries where processing continues, `Statement.EXECUTE_FAILED`.

## Tests

From `java-essentials`:

```powershell
.\gradlew.bat :module-13-jdbc:test
.\gradlew.bat :module-13-jdbc:integrationTest
```

The ordinary `test` task needs **no Docker or database**. It checks environment
configuration and transaction call order/failure handling with a narrow JDBC
test double. The `integrationTest` task requires the initialized Compose MySQL
database and matching `JDBC_*` variables. It fails if MySQL is unavailable
rather than silently skipping; it is not attached to the ordinary `check` or
repository-wide `test` tasks.

The integration tests exercise the **real MySQL driver**, both DAOs' CRUD,
generated keys, SQL-looking input treated as data, date/decimal mapping, foreign
keys, cursor boundaries, SQL nulls, batches, and rollback after SQL or runtime
failures. A separate observer connection verifies committed data is visible.
Tests roll back their changes or explicitly delete their own committed pair;
they never truncate tables or delete seed data. Failed/interrupted cleanup can
still leave test rows, and ID gaps are expected.

## Troubleshooting and study exercises

| Symptom | Check |
| --- | --- |
| Cannot connect / communications failure | Docker is running, container is healthy, and JDBC uses the published host port |
| Access denied | `JDBC_USER` / `JDBC_PASSWORD` match the initialized database, not just a newly edited `.env` |
| No suitable driver | Run through Gradle so Connector/J is on the runtime classpath |
| Missing table after editing scripts | Init scripts run only on a fresh data volume; inspect the schema or intentionally reset lab data |
| Cursor movement unsupported | Request a scrollable result set and check driver capabilities |
| Foreign-key error deleting a department | Delete/reassign dependent sellers first |
| Changes absent after reconnecting | Check auto-commit and whether `commit()` actually succeeded |

Suggested exercises: add a bound salary-range query; add SQL pagination with a
stable `ORDER BY`; map a nullable column; compare two concurrent connections at
different isolation levels; create and roll back to a savepoint; and implement
a seller transfer that validates both departments in a service transaction.

JPA/Hibernate and Spring Boot belong to a **later module**. Keep this one
framework-free so the underlying persistence mechanics remain visible.
