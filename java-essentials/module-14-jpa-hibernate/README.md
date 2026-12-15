# Module 14: JPA, Hibernate, and Entity Relationships

This module revisits the Seller/Department domain from
[Module 13](../module-13-jdbc/README.md), this time with **Jakarta Persistence
(JPA) and Hibernate ORM**. There is no Spring, Spring Boot, Spring Data, web
server, or application server. The examples bootstrap JPA directly in Java SE.

The database setup follows the JDBC lab, but uses an **independent schema,
Compose project, volume, and default host port**. Do not point this module at
the JDBC lab: the JPA schema adds relationships and a version column, and uses
`BIGINT` IDs. The modules do not depend on each other.

## What are JPA and Hibernate?

**Jakarta Persistence** defines standard annotations and APIs for mapping Java
objects to relational tables and managing their persistence. JPA is the familiar
name; current code imports `jakarta.persistence`, not older
`javax.persistence` packages.

**Hibernate ORM** implements that specification. It tracks managed entities,
generates SQL, maps rows to objects, and coordinates database access through
JDBC. JPA does not replace the database, JDBC driver, SQL knowledge, or
transaction design.

```text
Java application / SellerRepository
                |
                v
JPA API: EntityManagerFactory -> EntityManager -> EntityTransaction
                |
                v
Hibernate ORM -> MySQL Connector/J -> MySQL
```

The lab pins Jakarta Persistence **3.2.0**, Hibernate ORM **7.2.0.Final**, and
Connector/J **9.5.0** through Gradle. These are explicit reproducible dependency
choices, not a claim that they are the latest releases.

## Setup

Install **JDK 25** and configure `JAVA_HOME` as described in the
[Java Essentials setup](../README.md#setup). Install Docker with Compose v2 or
newer and start the Docker engine (Linux containers on Docker Desktop).
No local MySQL server or Workbench is needed.

From `java-essentials\module-14-jpa-hibernate` in PowerShell:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace both password placeholders with different local-only
passwords. The file is ignored by Git. Then:

```powershell
docker compose config --quiet
docker compose up -d --wait
docker compose ps
.\Import-JpaEnvironment.ps1
Set-Location ..
```

| Instruction | What it does |
| --- | --- |
| `Copy-Item .env.example .env` | Creates your local configuration template; do not overwrite an existing configured file unnecessarily |
| `docker compose config --quiet` | Resolves `.env` substitutions and validates configuration without printing it or starting containers |
| `docker compose up -d --wait` | Downloads the image if necessary, starts MySQL in the background, and waits for the schema health check |
| `docker compose ps` | Displays this project's container status, health, and published ports |
| `.\Import-JpaEnvironment.ps1` | Reads Compose's resolved configuration and sets `JPA_URL`, `JPA_USER`, and `JPA_PASSWORD` in this PowerShell process |
| `Set-Location ..` | Moves to `java-essentials`, where the Gradle wrapper lives |

`compose.yaml` is Compose's preferred filename. It runs one official
`mysql:8.4` image; a custom Dockerfile is unnecessary because we are not building
a custom image. SQL initialization scripts are mounted into the container.

The defaults are database `jpa_lab`, user `jpa_student`, and host port **3308**
(container port 3306). Module 13 defaults to 3307, so both can run together.
MySQL is published only on `127.0.0.1`. Named-volume contents survive normal
container restarts and `docker compose down`.

The import helper follows Compose's quoting/interpolation rules, keeps literal
dollar signs in resolved values, and does not print credentials or export the
root password. Existing `MYSQL_*` process variables override `.env`, just as
they do when starting Compose. It requires a fixed published port, not port 0.
Rerun the helper after configuration changes. If scripts are blocked, follow
your machine's execution-policy rules or set the variables manually.

Java does not read Compose's `.env` automatically. As an alternative:

```powershell
$env:JPA_USER = 'jpa_student'
$env:JPA_PASSWORD = '<your local MYSQL_PASSWORD from .env>'
$env:JPA_URL = 'jdbc:mysql://localhost:3308/jpa_lab?sslMode=DISABLED&allowPublicKeyRetrieval=true'
```

These assignments affect **only the current PowerShell process and programs
launched from it**, not permanent Windows user/machine settings or other
terminals. Run Gradle in that same terminal. Direct IDE Java runs need their
own matching run-configuration environment. On POSIX shells use `export
JPA_PASSWORD='...'` and the matching user/URL; use `sh gradlew` below.

The local URL disables TLS and permits authentication public-key retrieval.
**Do not copy those options into remote/production connections**; configure
verified TLS there. Do not put credentials in the URL or commit `.env`.

## Run the examples

From `java-essentials`, after loading the environment:

```powershell
.\gradlew.bat :module-14-jpa-hibernate:runExample "-PmainClass=lab.essentials.jpa.examples.CrudExample"
.\gradlew.bat :module-14-jpa-hibernate:runExample "-PmainClass=lab.essentials.jpa.examples.EntityStateExample"
```

`CrudExample` creates a department, skill, seller, and private profile, commits
them, reads the relationships in a new transaction, updates the managed seller,
and reads the updated values in another transaction. It then removes its own
practice data. Seed rows remain intact. Watch Hibernate's SQL alongside the
printed values: the update does not require handwritten SQL or a merge call.

`EntityStateExample` demonstrates transient -> managed -> detached -> merged
copy -> removed. It flushes SQL but **rolls back** its entire transaction, so
none of its practice data is committed. Auto-increment gaps are still normal.

Interrupted runs or cleanup failures can leave practice rows behind. This is a
local lab, not a data migration or production cleanup utility.

## Schema and relationship ownership

```text
Department 1 <---------- * Seller 1 <---------- 0..1 SellerProfile
                           *
                           |
                       seller_skill
                           |
                           *
                         Skill
```

| Relationship | Mapping / owner | SQL representation |
| --- | --- | --- |
| Department -> sellers | Inverse `@OneToMany(mappedBy = "department")` | Uses the seller foreign key; no extra join table |
| Seller -> department | Owning `@ManyToOne` | Non-null `seller.department_id` |
| Seller -> profile | Inverse `@OneToOne(mappedBy = "seller")` | A seller may have no profile |
| Profile -> seller | Owning `@OneToOne` | Non-null, unique `seller_profile.seller_id` |
| Seller <-> skills | Seller owns `@ManyToMany` / `@JoinTable`; Skill uses `mappedBy` | `seller_skill` with a composite primary key |

**Owning** does not mean business ownership: it identifies which mapped side
writes the foreign key or join table. `mappedBy` names a **Java field**, not an
SQL column. Changing only the inverse collection is insufficient to update
the database.

`Seller.moveTo`, `setProfile`, `addSkill`, and `removeSkill` keep both sides of
the in-memory graph consistent. Collection getters return unmodifiable views
so callers use these helpers instead of accidentally updating one side only:

```java
seller.moveTo(otherDepartment);
seller.setProfile(new SellerProfile("Enjoys teaching."));
seller.addSkill(javaSkill);
seller.removeSkill(sqlSkill);
```

Persist shared departments and skills explicitly before referring to them
from a new seller. The helper methods accept entity instances from the current
unit of work; look up an existing row in that persistence context rather than
constructing a second Java instance to impersonate it.

This module intentionally covers a **plain many-to-many join table**. When the
association needs fields such as proficiency or acquisition date, model
`SellerSkill` as an entity with two many-to-one relationships instead.

## Entity mapping essentials

The entities are non-final classes with protected no-argument constructors.
JPA instantiates them reflectively; Hibernate may use subclasses as proxies.
Unlike Module 13's detached records, these are mutable persistence entities.
Annotations on fields select **field access**: Hibernate reads and writes
fields directly, not through the public mutation methods.

| Annotation / type | Purpose here |
| --- | --- |
| `@Entity`, `@Table` | Register a persistent class and its SQL table |
| `@Id`, `@GeneratedValue(IDENTITY)` | Map MySQL auto-increment `BIGINT` to nullable `Long` |
| `@Column` | Map names, nullability, lengths, and decimal precision/scale |
| `LocalDate` | Map an SQL `DATE` without a legacy `@Temporal` annotation |
| `BigDecimal` | Represent SQL `DECIMAL(12,2)` salary values |
| `@Version` | Include a version check in seller updates/deletes |

A new entity has a null ID; `persist` assigns a generated ID to the same
instance. Identity generation may execute the insert immediately to obtain
that ID, even before an explicit flush. An ID is not proof of commit.

The models do not override `equals`, `hashCode`, or recursive `toString`.
Their sets therefore use Java reference identity. One persistence context
gives one managed instance per entity identity; equality across detached
instances from different contexts is a separate design problem. Do not add a
generated, mutable ID to a naive hash-code implementation, and do not include
bidirectional associations in generated equality or `toString` methods.

Basic constructor checks do not replace database constraints or Bean Validation
(which is not added here). SQL still enforces unique email and skill names,
non-null columns, salary checks, and foreign keys.

## Bootstrapping and schema management

`META-INF\persistence.xml` declares the `seller-lab` persistence unit, lists
its entity classes, selects Hibernate as provider, and chooses
`RESOURCE_LOCAL` transactions. `Jpa.openFactory()` supplies the JDBC
connection properties from `JPA_*` environment variables.

`hibernate.hbm2ddl.auto=validate` tells Hibernate to check mapped schema
compatibility at startup, **not create, update, or drop it**. Compose's SQL
scripts create the schema and seed rows. Validation is not a migration tool
and does not verify every possible constraint or business rule.

This avoids destructive schema recreation on every Java run. A real application
would normally version schema migrations explicitly. SQL logging is enabled
for study; it is not a production logging strategy or a guarantee that
parameter values are safe to log.

Hibernate's built-in connection pool is used only to keep this standalone
example small. Its startup warning that the pool is not intended for production
is expected; production applications need a suitable managed `DataSource` or
connection pool.

## EntityManager, CRUD, and entity state

Create one **EntityManagerFactory** for the application's persistence unit and
close it at shutdown. It is expensive to create and can be shared.
Create a short-lived **EntityManager** per unit of work; it is not thread-safe.
The persistence context tracks managed entities and serves as a first-level
identity cache, not a shared cross-request cache.

| Operation | JPA behavior |
| --- | --- |
| Create: `persist(newEntity)` | Make the instance managed and schedule/execute its insert |
| Read: `find(Seller.class, id)` | Return the managed entity or null; the repository wraps null in `Optional` |
| Update: call a method on a managed entity | Dirty checking generates SQL at flush/commit |
| Update detached data: `merge(detached)` | Copy state to a managed instance and return that instance |
| Delete: `remove(managedEntity)` | Mark a managed entity for deletion |
| `detach(entity)` / `clear()` | Detach one entity / the entire persistence context |
| `flush()` | Synchronize changes to SQL without committing the transaction |

`SellerRepository` is a small handwritten **plain JPA repository**, not Spring
Data. It exposes CRUD and a relationship-fetching query. It borrows an
EntityManager and never owns the transaction boundary.

```java
Jpa.inTransaction(factory, entityManager -> {
    Seller seller = new SellerRepository(entityManager).findById(id).orElseThrow();
    seller.rename("Updated name");
    return null; // dirty checking writes the change at flush/commit
});
```

`Jpa.inTransaction` creates and closes an EntityManager, begins the transaction,
commits on success, and rolls back active transactions on unchecked failure.
Rollback failures are attached to the original error. Returned entities are
**detached**, because the EntityManager has closed. A merge returns a managed
copy; it does not reattach the argument or automatically validate stale data.

Unlike the JDBC module, the application calls `EntityTransaction.begin`,
`commit`, and `rollback`; it does not change JDBC auto-commit behind Hibernate's
back. SQL may execute on `persist`, explicit flush, a query's automatic flush,
or commit. After a persistence failure, roll back and discard that unit of
work instead of continuing with potentially inconsistent managed state.

Rollback changes the database, not your Java object graph: do not treat
previously assigned IDs or changed fields as committed values. A connection
failure during commit can leave an uncertain outcome; do not blindly retry a
non-idempotent operation.

## Cascades, orphan removal, and deletion

The seller's profile is **privately owned**. `cascade = ALL` propagates
persistence operations, including persist and remove, from seller to profile.
`orphanRemoval = true` deletes the profile row when it is removed from the
seller relationship. Thus:

```java
seller.setProfile(null); // Hibernate deletes that private profile at flush
```

To replace a persisted profile, remove the old profile and flush before
assigning a new one; otherwise inserting first can conflict with the unique
`seller_id` constraint. Do not move an orphaned private profile to another seller.

Departments and skills are **shared**, so their relationships do not cascade
remove. Deleting a seller removes its skill join rows, not skill entities or
its department. Deleting a department with sellers is restricted by MySQL.
Removing a skill association deletes a join row only.

JPA cascading is not the same as SQL `ON DELETE CASCADE`. This schema uses
restrictive foreign keys to make deletion ordering visible. The CRUD example
flushes seller/profile/join-row deletion before explicitly deleting the
practice department and skill. Bulk JPQL deletes bypass normal entity
lifecycle callbacks and cascades; they are not used here.

## Loading relationships and JPQL

To-many relationships default to lazy loading. The to-one mappings explicitly
request `LAZY`, but JPA treats it as a hint; inverse optional one-to-one
loading may require additional SQL without bytecode enhancement. Do not assume
a precise query count simply because an annotation says lazy.

Accessing an unfetched lazy relationship after closing the EntityManager can
cause Hibernate's `LazyInitializationException`. Read needed relationships
inside the transaction or fetch them deliberately:

```java
select distinct s from Seller s
join fetch s.department
left join fetch s.profile
left join fetch s.skills
where s.id = :id
```

This is **JPQL**: names refer to entities and their Java fields, not tables
and SQL column names. A typed query plus a named parameter keeps input values
separate from query syntax. Left fetch joins preserve sellers with no profile
or skills. The repository's `findWithRelationships` fetches what the example
prints before detaching; it does not eagerly load the whole graph.

Fetching a list of sellers and then lazily reading a relationship for each can
produce the **N+1 query problem**. Choose fetch joins, entity graphs, or DTO
projections to match the use case rather than making everything eager.
Fetching multiple collections can multiply rows, and paginating a
collection-fetch query requires special care. Those tradeoffs still matter
when SQL is generated for you.

## Optimistic locking

`Seller.version` is mapped with `@Version`. Hibernate includes the previously
read version when updating the row and increments it after a successful
update. If another transaction has already changed that version, the stale
update fails with an optimistic-lock error rather than silently overwriting
the first writer.

The integration test uses two EntityManagers to demonstrate this conflict.
Only Seller is versioned here; this is not a claim that every department,
profile, or catalog edit is covered by the seller's version. Recovery requires
a new unit of work and an explicit conflict-resolution policy.

## Tests

From `java-essentials`:

```powershell
.\gradlew.bat :module-14-jpa-hibernate:test
.\gradlew.bat :module-14-jpa-hibernate:integrationTest
```

Ordinary unit tests check relationship-helper invariants and configuration
without requiring Docker. The opt-in `integrationTest` task requires this
module's healthy MySQL container and matching `JPA_*` variables. It fails
instead of skipping when the database is unavailable.

The integration tests commit isolated UUID-labelled fixtures, use new
persistence contexts to verify actual stored relationships, and remove their
own rows afterwards. They cover CRUD, generated IDs, date/decimal mapping,
bidirectional relationships, dirty checking, merge, orphan removal, shared
association survival, rollback, and optimistic locking. They never truncate
tables or intentionally modify/delete seed rows. Failed cleanup can still
leave test rows behind.

## Inspect, stop, and reset the database

From `java-essentials\module-14-jpa-hibernate`:

```powershell
docker compose exec mysql mysql -u jpa_student -p jpa_lab
```

Enter your local application password when prompted. Inspect the stored graph:

```sql
SELECT s.id, s.name, d.name AS department, p.biography
FROM seller s
JOIN department d ON d.id = s.department_id
LEFT JOIN seller_profile p ON p.seller_id = s.id
ORDER BY s.id;

SELECT s.name AS seller, k.name AS skill
FROM seller_skill sk
JOIN seller s ON s.id = sk.seller_id
JOIN skill k ON k.id = sk.skill_id
ORDER BY s.id, k.id;
EXIT;
```

```powershell
docker compose logs --tail 50 mysql
docker compose down
```

Initialization scripts run only on an **empty data volume**. Editing `.env`
does not change passwords in an existing initialized database. To intentionally
erase **only this Compose project's disposable lab data** and recreate it:

```powershell
docker compose down --volumes
docker compose up -d --wait
```

Do not reset a volume containing data you need. If Hibernate reports a schema
validation error, verify the port/database first: Module 13's schema is not
compatible. For authentication errors, check the initialized credentials, not
just the latest `.env` contents.

## Practice

1. Move a seller to another department and reload both sides in a new context.
2. Remove a profile and compare `seller_profile` before and after commit.
3. Give two sellers the same skill, delete one seller, and verify the shared
   skill and the other association survive.
4. Compare a lazy traversal against the fetch-join query by reading logged SQL.
5. Add an association entity with proficiency and replace the plain many-to-many
   mapping. Plan both Java mapping and SQL migration.

Spring Boot and Spring Data belong to a later module; this one deliberately
keeps JPA bootstrap and transaction management explicit.
