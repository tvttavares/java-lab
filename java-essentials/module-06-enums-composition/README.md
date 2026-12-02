# Module 6: Enums and Composition

This module models two small domains: a worker with hourly contracts, and a
customer order. It demonstrates enums, objects that hold references to other
objects, and composition: a whole manages its own parts. There is no database,
framework, interactive input, or inheritance-based domain hierarchy.

## Run the examples

Install JDK 25 as described in the [Java Essentials setup](../README.md#setup).
From `java-essentials`, run:

```powershell
.\gradlew.bat :module-06-enums-composition:runExample -PmainClass=lab.essentials.composition.worker.WorkerExample
.\gradlew.bat :module-06-enums-composition:runExample -PmainClass=lab.essentials.composition.order.OrderExample
.\gradlew.bat :module-06-enums-composition:test
```

On macOS/Linux use `sh gradlew` instead of `.\gradlew.bat`. Source and tests are
grouped into `worker` and `order` packages.

## Enums

An `enum` defines a fixed set of named constants. `WorkerLevel` has `JUNIOR`,
`MID_LEVEL`, and `SENIOR`; `OrderStatus` has `DRAFT`, `SUBMITTED`, and
`SHIPPED`. The compiler prevents assigning an unrelated value to a variable of
either enum type.

Enums are types with behavior: both examples store a human-readable `label`
and expose it through `label()`. Enum constructors initialize the constants;
callers cannot create new constants with `new`. Use `==` to compare enum
constants. Java also supplies `values()`, `name()`, and `valueOf(...)`:

```java
WorkerLevel level = WorkerLevel.valueOf("SENIOR");
boolean senior = level == WorkerLevel.SENIOR;
```

`valueOf` requires the exact, case-sensitive constant name and throws
`IllegalArgumentException` for an unknown name. Validate external input and
handle that error at an input boundary. `name()` is the identifier, while
`label()` is presentation text. Avoid storing `ordinal()` as an identifier:
reordering constants changes its value.

## Composition and associations

A **has-a** relationship means an object holds or uses another object.
Composition is the stronger design relationship where a whole owns and manages
its parts. A UML filled diamond marks composition; a plain line marks an
association. Numbers beside the line express multiplicity, such as one worker
and zero or more contracts (`0..*`).

Composition is a model of ownership, not a Java keyword or a promise of
immediate garbage collection. Here a worker creates its own `HourContract`
instances, and an order creates its own `OrderItem` instances. The nested part
constructors are private, so callers cannot insert an existing part into
another owner. Returned parts are immutable; a caller holding a reference can
still inspect a removed part until it becomes unreachable. `Department`,
`Client`, and `Product` are independent objects and may be shared.

“Composition over inheritance” means choosing a contained collaborator when
you want to reuse or combine behavior, rather than automatically extending a
class. It is not a rule that inheritance is always wrong; inheritance is
covered in Module 7.

## Worker and contracts

```mermaid
classDiagram
    class Worker {
        -String name
        -BigDecimal baseSalary
        +addContract(date, hourlyRate, hours)
        +removeContract(contract) boolean
        +income(month) BigDecimal
    }
    class HourContract {
        -LocalDate date
        -BigDecimal hourlyRate
        -int hours
        +totalValue() BigDecimal
    }
    class Department {
        +String name
    }
    class WorkerLevel {
        <<enumeration>>
        JUNIOR
        MID_LEVEL
        SENIOR
        +label() String
    }
    Worker "1" *-- "0..*" HourContract : owns
    Worker "0..*" --> "1" Department : belongs to
    Worker --> WorkerLevel : level
```

`Department` holds a validated name and can be shared by workers. `Worker`
holds a name, level, monthly base salary, department, and a list of contracts.
`Worker.HourContract` stores a date, an hourly rate, and positive hours.
`totalValue()` multiplies rate by hours; `Worker.income(YearMonth)` adds the
base salary and only contracts in the requested **month and year**.
`addContract` creates a part; `removeContract` removes that exact instance.
`contracts()` returns an unmodifiable snapshot, so callers cannot modify the
worker's list and an earlier snapshot does not change after a later update.

`WorkerExample` uses deterministic sample values instead of interactive input.
Amounts use `BigDecimal` constructed from decimal strings, avoiding binary
floating-point representation issues. This example does not model currency,
taxes, rounding, persistence, or concurrency.

## Order, client, and items

```mermaid
classDiagram
    class Order {
        -OrderStatus status
        +addItem(product, quantity)
        +total() BigDecimal
        +submit()
        +ship()
    }
    class OrderItem {
        -int quantity
        +subtotal() BigDecimal
    }
    class Product {
        +String name
        +BigDecimal price
    }
    class Client {
        +String name
    }
    class OrderStatus {
        <<enumeration>>
        DRAFT
        SUBMITTED
        SHIPPED
        +label() String
    }
    Order "1" *-- "0..*" OrderItem : owns
    Order "0..*" --> "1" Client : placed by
    OrderItem "0..*" --> "1" Product : refers to
    Order --> OrderStatus : status
```

`Order` owns its `OrderItem` parts, which each reference a `Product` and store a
positive quantity. A `Product` and a `Client` can be used by multiple orders.
The product record is immutable, so an item's product price cannot change
after it is added in this example. The order total is the sum of item
subtotals; `items()` returns an unmodifiable snapshot.

The allowed status transitions are:

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SUBMITTED : submit non-empty order
    SUBMITTED --> SHIPPED : ship
```

Only a draft accepts items, an empty order cannot be submitted, and only a
submitted order can be shipped. Invalid transitions throw
`IllegalStateException` without changing the order's status.

## Tests as examples

`WorkerTest` creates contracts for March and April 2025 and March 2024. With a
base salary of `1000.00`, two March 2025 contracts worth `500.00` and `150.00`
produce `1650.00` for March 2025; contracts from a different month or year are
excluded. It also checks removal, invalid inputs, `valueOf`, and snapshots.

`OrderTest` adds two notebooks at `12.50` and four pens at `1.25`. Their
subtotals are `25.00` and `5.00`, yielding a total of `30.00`. It checks the
status transitions, failed transitions, input validation, and snapshot
protection. Run the tests and compare them with the diagrams above.

