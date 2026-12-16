# Module 15: Spring Boot, REST, and JPA

A small, independently runnable order API built with **Spring Boot**, Spring
MVC, Spring Data JPA, Hibernate, Bean Validation, and an in-memory H2 database.
It builds on [plain JDBC](../module-13-jdbc/README.md) and
[standalone JPA](../module-14-jpa-hibernate/README.md), but Spring now manages
application configuration, dependency injection, repository implementations,
transactions, and HTTP request handling.

This is a **learning example, not a production shop**. The API has no
authentication, authorization, real payment processing, or persistent
database. It binds to `127.0.0.1` by default; anyone who can reach the process
can read and change the demo data. Do not expose it to untrusted networks.

## Setup and run

- Install **JDK 25** and set `JAVA_HOME`; the shared Gradle wrapper is included
  in `java-essentials`.
- No Docker, MySQL installation, or database credentials are required.
- Spring Initializr's default stable version and Gradle starters were checked
  when the module was created: **Spring Boot 4.2.0**, Java 25, Spring Web MVC,
  Spring Data JPA, Validation, and H2. Versions are pinned in `build.gradle`;
  they do not automatically track future releases. The shared Gradle build
  supplies JUnit and test configuration. The module uses the same Gradle
  wrapper and shared conventions as the other modules. `springdoc-openapi`
  3.2.1 adds OpenAPI generation and Swagger UI for Spring MVC.

From `java-essentials` in PowerShell:

```powershell
.\gradlew.bat :module-15-spring-orders:test
.\gradlew.bat :module-15-spring-orders:bootRun
```

In another terminal:

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/categories
Invoke-RestMethod http://127.0.0.1:8080/api/products
Invoke-RestMethod http://127.0.0.1:8080/api/orders
```

### Swagger UI and OpenAPI

Open [Swagger UI](http://127.0.0.1:8080/swagger-ui.html) in a browser while
the application is running. It redirects to the UI and groups the existing
customer, category, product, and order controllers by resource. Expand an
operation to see its parameters, request and response schemas, and status
codes. Select **Try it out**, fill in any path IDs and JSON body, then select
**Execute** to send the request to the running application.

For example, expand `POST /api/customers`, use
`{"name":"Sam Taylor","email":"sam@example.test","phone":"555-0103"}`, and
execute it. Use the returned ID with `GET /api/customers/{id}`. IDs in the
generated example bodies are placeholders: use IDs returned by this running
instance, and remember order creation requires an existing customer and
product.

The generated OpenAPI document is available as JSON at
[`/v3/api-docs`](http://127.0.0.1:8080/v3/api-docs) and YAML at
[`/v3/api-docs.yaml`](http://127.0.0.1:8080/v3/api-docs.yaml). Springdoc
discovers controller mappings and DTO/validation metadata; `@Tag`,
`@Operation`, and `@ApiResponse` supply readable descriptions and success
statuses. It is documentation of this running application, not an
authentication layer. **Try it out performs real writes and deletes** against
the in-memory database; restarting the app resets the data. Keep the
application and UI on loopback for this unauthenticated lab.

Stop the server with `Ctrl+C` in its terminal. On POSIX shells use
`sh gradlew` and `curl` instead. To change the port, for example:

```powershell
$env:SERVER_PORT = '8081'
.\gradlew.bat :module-15-spring-orders:bootRun
```

This sets an environment variable for the current PowerShell process and its
children, not a permanent Windows setting. `bootRun` starts the web application;
the generic `runExample` task used in earlier modules is not the normal entry
point here. The regular Gradle `test` task runs this module's H2-backed tests
without requiring a separately running server.

## Domain UML

```mermaid
classDiagram
    class Customer {
        Long id
        String name
        String email
        String phone
    }
    class Product {
        Long id
        String name
        String description
        BigDecimal price
        String imageUrl
    }
    class Category {
        Long id
        String name
    }
    class PurchaseOrder {
        Long id
        Instant moment
        OrderStatus status
        BigDecimal total()
    }
    class OrderItem {
        Long id
        int quantity
        BigDecimal price
        BigDecimal subtotal()
    }
    class Payment {
        Long id
        Instant moment
    }
    class OrderStatus {
        <<enumeration>>
        WAITING_PAYMENT
        PAID
        SHIPPED
        DELIVERED
        CANCELED
    }
    Customer "1" <-- "*" PurchaseOrder : customer
    PurchaseOrder "1" *-- "1..*" OrderItem : items
    Product "1" <-- "*" OrderItem : product
    Product "*" --> "1..*" Category : categories
    PurchaseOrder "1" *-- "0..1" Payment : payment
    PurchaseOrder --> OrderStatus
```

The diagram is inspired by the course model, with deliberate differences:

- The course's `User` is called **Customer**. No password is stored or returned:
  authentication and password handling are outside this module. Never store
  plaintext passwords like the illustrative course data.
- `PurchaseOrder` avoids the SQL reserved word `ORDER`; its table is
  `purchase_orders`.
- Money uses `BigDecimal` / `DECIMAL(12,2)`, not binary `double`. An order item
  snapshots the product's price at order creation; later product price changes
  do not rewrite previous order totals.
- `OrderItem` is an explicit entity for the many-to-many association because it
  has **quantity and price**. It has a generated ID and a unique
  `(order_id, product_id)` constraint rather than an embedded composite key.
- Payment is an optional one-to-one **owned child** with a unique `order_id`.
  This example uses a separate generated payment ID, not a shared primary key.
- Product owns its many-to-many join table. The mappings are intentionally
  unidirectional where a reverse collection is not needed, avoiding unnecessary
  object-graph synchronization and recursive JSON.
- Order status is persisted as an enum **name**, not an ordinal. Renaming enum
  constants later still requires a data migration.

The API enforces at least one category per product and at least one item per
new order. JPA annotations and foreign keys enforce relationships, but H2's
schema does not enforce those collection cardinalities for SQL written outside
the application. A `@Version` column on orders detects concurrent writes to the
same order; it is not a complete concurrency strategy for every entity.

## Logical layers UML

```mermaid
flowchart TD
    Client["HTTP client"] --> Controller["Controller layer<br/>@RestController"]
    Controller --> Service["Service layer<br/>@Service + @Transactional"]
    Service --> Repository["Repository layer<br/>Spring Data JpaRepository"]
    Repository --> Hibernate["Hibernate / JDBC"]
    Hibernate --> H2[("H2 in-memory database")]
    Service --> Domain["JPA domain entities"]
    Controller --> DTO["Request and response DTOs"]
    Service --> DTO
    Controller --> Advice["@RestControllerAdvice"]
```

1. **Controller** maps HTTP methods, paths, request bodies, status
   codes, and `Location` headers. `@Valid` triggers Bean Validation before the
   service runs.
2. **Service** resolves references, applies order rules, maps to response DTOs,
   and defines `@Transactional` boundaries. Read methods are read-only.
   Constructor injection makes dependencies explicit; Spring creates the
   service beans.
3. **Repository** extends Spring Data `JpaRepository`. Spring supplies standard
   `save`, `findById`, `findAll`, `delete`, and `flush` implementations at
   runtime; the application does not implement these interfaces manually.
4. **Entities** map tables and relationships. Hibernate uses the JDBC driver
   to send SQL to H2. Spring Data does not replace JPA or Hibernate.

Controllers live in the `controller` package; `ApiExceptionHandler` and its
`@RestControllerAdvice` live separately in the `exception` package. Both are
discovered by component scanning beneath the application package.

DTO records keep HTTP input/output separate from persistent entities. This
avoids exposing internal fields, accidental mass assignment, and circular
serialization. Services construct response DTOs **inside transactions** so
lazy relationships are available with `spring.jpa.open-in-view=false`.
The simple list endpoints can issue additional queries (an N+1 problem);
pagination, projections, and explicit fetch plans are exercises for a larger
application rather than hidden claims of production efficiency.

Spring's transaction interceptor acts at the public service boundary. A
successful method commits; an unchecked exception causes rollback. Explicit
`flush()` on writes causes database constraints to surface within that
boundary; flush is **not** a commit. External calls or self-invocation bypassing
the Spring proxy have different transaction behavior.

## H2 and seed data

`src/main/resources/application.yaml` configures `jdbc:h2:mem:orders`, `create-drop`, and
local loopback binding. Hibernate creates the schema at startup and drops it
at shutdown. Data is **memory-only** and disappears when the process exits.
This is convenient for practice and tests, not durable storage or a migration
strategy. `DB_CLOSE_DELAY=-1` keeps the database alive while that JVM runs,
even if connections close.

`DemoData` is a `CommandLineRunner` enabled by `lab.seed.enabled=true`. After
Hibernate creates the tables, it runs these classpath SQL scripts in order:

1. `src/main/resources/db/seed/01-catalog.sql` inserts categories, customers,
   products, and product-category links.
2. `src/main/resources/db/seed/02-orders.sql` inserts an order, its item-price
   snapshots, and its payment using those existing rows.

They populate:

- Categories: Electronics, Books, Computers.
- Customers: Ada Green and Alex Brown (fictional `.example.test` emails).
- Three products, including a laptop in two categories.
- One paid order with two books at 90.50 and one laptop at 1250.00; total
  **1431.00**, with a payment.

The scripts are designed for this lab's freshly created H2 schema, not for
repeated execution against existing data or other databases. SQL bypasses
service validation and transaction rules; update the scripts when mappings
change. Startup fails if a script fails rather than silently ignoring errors.
The database starts fresh on each application run; IDs are generated, so fetch
them from responses instead of assuming seed IDs in automation. To start
without seed data, set `LAB_SEED_ENABLED=false` in the process environment
before running. The H2 web console is not enabled. H2 is useful for quick
integration tests but is not a substitute for testing the SQL dialect and
locking behavior of the database used in production.

## API endpoints

All paths start with `/api`. Bodies and responses use JSON. `POST` returns
`201 Created`, the new representation, and a `Location` header. `PUT` replaces
the documented editable fields; `DELETE` returns `204 No Content` on success.

| Resource | Create / read | Update | Delete |
| --- | --- | --- | --- |
| Customers | `POST /customers`, `GET /customers`, `GET /customers/{id}` | `PUT /customers/{id}` | `DELETE /customers/{id}` |
| Categories | `POST /categories`, `GET /categories`, `GET /categories/{id}` | `PUT /categories/{id}` | `DELETE /categories/{id}` |
| Products | `POST /products`, `GET /products`, `GET /products/{id}` | `PUT /products/{id}` | `DELETE /products/{id}` |
| Orders | `POST /orders`, `GET /orders`, `GET /orders/{id}` | `PATCH /orders/{id}/status`; `POST /orders/{id}/payment` | `DELETE /orders/{id}` |

Order items and payments are created/deleted **through their order**, not as
independently editable REST resources. The example intentionally does not
offer a general order-item or payment update endpoint. Delete removes an order
and its private items/payment; it does not delete the customer, products, or
categories. Deleting a referenced customer, product, or category is rejected
with `409 Conflict` by database foreign-key constraints.

`GET` list results are unpaged and no ordering is promised. Use a pagination
contract and explicit sorting before applying this approach to large datasets.

### Example requests

With the application running, create a new customer:

```powershell
$customer = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/customers `
  -ContentType 'application/json' `
  -Body '{"name":"Sam Taylor","email":"sam@example.test","phone":"555-0103"}'
```

Create a category and product; the product must reference an existing category:

```powershell
$category = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/categories `
  -ContentType 'application/json' -Body '{"name":"Accessories"}'
$productBody = @{
  name = 'Keyboard'
  description = 'A compact keyboard'
  price = 45.50
  imageUrl = ''
  categoryIds = @($category.id)
} | ConvertTo-Json
$product = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/products `
  -ContentType 'application/json' -Body $productBody
```

Place an order and inspect its generated total:

```powershell
$orderBody = @{
  customerId = $customer.id
  items = @(@{ productId = $product.id; quantity = 2 })
} | ConvertTo-Json -Depth 4
$order = Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/orders `
  -ContentType 'application/json' -Body $orderBody
$order | ConvertTo-Json -Depth 6
```

The response contains the customer, line items with unit price and subtotal,
`payment: null`, and a total of 91.00. The server takes the product's current
price: a caller cannot choose or override the price in the order request.
Quantities must be positive, and each product can appear only once per order.

```powershell
$orderUri = "http://127.0.0.1:8080/api/orders/$($order.id)"
Invoke-RestMethod -Method Post -Uri "$orderUri/payment" -ContentType 'application/json' `
  -Body '{"moment":"2025-01-02T03:04:05Z"}'
Invoke-RestMethod -Method Patch -Uri "$orderUri/status" -ContentType 'application/json' `
  -Body '{"status":"SHIPPED"}'
Invoke-RestMethod -Method Patch -Uri "$orderUri/status" -ContentType 'application/json' `
  -Body '{"status":"DELIVERED"}'
```

This records a timestamp, not a real financial transaction. The caller-supplied
payment time is not constrained relative to the order time in this lab.

### Order status rules

```text
WAITING_PAYMENT -- POST payment --> PAID -- PATCH --> SHIPPED -- PATCH --> DELIVERED
       |
       +-- PATCH --> CANCELED
```

A payment is allowed only once and only while waiting. The status endpoint
cannot directly set `PAID`; recording a payment does that. Repeated or invalid
transitions return `409`. Deleting an order is allowed in any status for this
CRUD lab; real applications would normally retain financial history and
implement stricter cancellation and authorization policies.

## Validation and errors

Requests validate required values, lengths, email format, positive IDs and
quantities, nonnegative prices with at most ten integer and two fractional
digits, and nonempty categories/items. Nested order items are also validated.
Email and category names have unique database constraints. Category and product
references must exist. Blank `imageUrl` is allowed.

`@RestControllerAdvice` maps expected failures to an error JSON object:

```json
{
  "timestamp": "2025-01-01T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Customer 999 was not found",
  "path": "/api/customers/999",
  "details": []
}
```

| Situation | Status | Example |
| --- | --- | --- |
| Missing entity/reference | `404` | Unknown customer ID |
| Invalid field, malformed JSON, unknown enum, or invalid path ID | `400` | Negative quantity |
| Duplicate data, referenced-row deletion, concurrent update, or invalid transition | `409` | Reusing an email or paying twice |

For validation failures, `details` contains field paths and messages. Database
constraint errors are deliberately generic so SQL and internals do not leak
to clients. Unexpected errors are not disguised as successful responses.

## Tests and study

The module tests start real Spring application contexts with isolated H2
databases. `MockMvc` executes requests through Spring MVC without opening a
network port; it exercises controllers, validation, exception advice,
transactional services, Spring Data repositories, Hibernate mappings, and
database constraints together. Separate tests check:

- Seeded graph and totals; customer/category/product CRUD and HTTP statuses.
- Order creation, price snapshots, one-to-one payment, status changes, and
  deletion of owned rows while shared entities remain.
- Missing references, nested validation, duplicate products and emails,
  invalid JSON, foreign-key conflicts, and non-leaking error bodies.
- Rollback **after a flush** and optimistic-lock detection using independent
  EntityManagers.
- A focused service unit test uses a mock repository to illustrate dependency
  injection and behavior without starting Spring or a database.
- OpenAPI tests verify the controller routes and schemas are present, the
  Swagger UI page is served, and its configuration points to the API document.

Tests use their own H2 database names and do not touch the running application's
memory database or modules 13/14. For further study, add pageable endpoints,
fetch plans, additional service-level unit tests, a versioned
product update, and integration tests against a production-like database.
Consider an association entity for product-category membership with extra
attributes, and design actual payment/authentication rules before implementing
anything beyond the lab.
