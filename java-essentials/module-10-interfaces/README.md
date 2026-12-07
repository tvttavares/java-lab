# Module 10: Interfaces and Design

Interfaces describe capabilities and contracts that different types can
implement. This module connects those contracts to polymorphism, constructor
injection, default methods, composition, inheritance, and sorting.

## Prerequisites and commands

Use **JDK 25** and the Gradle wrapper described in the
[Java Essentials setup](../README.md#setup). From `java-essentials`:

```shell
sh gradlew :module-10-interfaces:test
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.notification.NotificationExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.defaults.DefaultMethodsExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.devices.DeviceExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.ordering.OrderingExample
```

In Windows PowerShell, replace `sh gradlew` with `.\gradlew.bat` and quote the
property argument, for example:

```powershell
.\gradlew.bat :module-10-interfaces:runExample "-PmainClass=lab.essentials.interfaces.notification.NotificationExample"
.\gradlew.bat :module-10-interfaces:test
```

All examples are local simulations: the notification senders return strings;
they do not send real email or SMS.

## Interfaces and implementation

An interface defines a type and the operations available through that type.
For example:

```java
public interface NotificationSender {
    String send(String recipient, String message);
}

public class EmailSender implements NotificationSender {
    @Override
    public String send(String recipient, String message) {
        return "Email to " + recipient + ": " + message;
    }
}
```

An ordinary interface method without a body is implicitly `public abstract`.
A concrete implementing class must provide a compatible **public**
implementation of each abstract method not already implemented or inherited;
an abstract implementing class may defer it. The implementation must obey
override rules, including compatible return and checked exception types. Use
`@Override` so the compiler checks the intended override. A method inherited
from a superclass can satisfy an interface too: `Printer` inherits the public
`isOn()` method from `Device`.

Interfaces cannot be instantiated directly. A variable of an interface type
can refer to any compatible implementation, and calls dispatch to the object's
implementation at runtime:

```java
NotificationSender sender = new EmailSender();
System.out.println(sender.send("Alex", "Ready"));
sender = new SmsSender();
System.out.println(sender.send("Alex", "Ready"));
```

The static type limits which operations are available through the reference;
the actual object determines the implementation. A class can `implements`
multiple interfaces; an interface can `extends` multiple interfaces. A class
can extend only one direct superclass. Interface fields are implicitly
`public static final` constants, not per-instance fields. Interfaces have no
constructors or instance state; implementations can have both.

## Inheritance, interface contracts, and composition

These are related but different tools:

| Mechanism | Relationship | Example |
| --- | --- | --- |
| Class inheritance | A subtype extends one superclass and may reuse its state and behavior | `Printer extends Device` |
| Interface implementation | A type promises a capability and can be used through that interface | `Printer implements Switchable` |
| Composition / delegation | An object holds another object and delegates work to it | `NotificationService` holds a `NotificationSender` |

Interfaces also participate in **type inheritance**: an implementing class is
a subtype of the interface. They do not inherit an interface's instance state,
because an interface has none. Composition is a has-a relationship rather than
an automatic subtype relationship; an interface and composition often work
together, as in the notification service. Inheritance is useful for a genuine
is-a relationship, but avoid using it merely to reuse code when delegation
would express the design more clearly.

```mermaid
classDiagram
    class Device {
        <<abstract>>
        -String name
        -boolean on
        +purpose() String
        +isOn() boolean
    }
    class Switchable {
        <<interface>>
        +switchOn() void
        +isOn() boolean
    }
    class Printer
    Device <|-- Printer
    Switchable <|.. Printer
```

`DeviceExample` uses both a `Device` and a `Switchable` reference to the same
`Printer`. Its constructor and state come from the abstract class, while the
interface describes a capability that other unrelated classes could implement.

## Interfaces versus abstract classes

| Feature | Interface | Abstract class |
| --- | --- | --- |
| Purpose | Contract/capability across types | Shared base for related types |
| Direct inheritance | A class may implement many interfaces | A class may extend only one class |
| Instance state and constructors | Neither | Both supported |
| Methods | Abstract, default, static, and private helper methods | Abstract and concrete methods; can have different access levels |
| Fields | Public static final constants | Instance fields and other field modifiers |

Use an interface when clients need a capability or interchangeable
implementations, including implementations from unrelated hierarchies. Use an
abstract class when related subclasses genuinely share state, initialization,
and protected or concrete behavior. A type can use both, as `Printer` does.
Neither is automatically better, and a concrete class is often enough when no
abstraction is needed. An abstract class cannot be instantiated directly;
its constructor runs as part of constructing a concrete subclass.

## Loose coupling, inversion of control, and constructor injection

`TightlyCoupledService` constructs an `EmailSender` itself. Its choice of
collaborator is fixed inside the service; switching to SMS or a test double
requires changing its code or design.

`NotificationService` depends on the `NotificationSender` contract instead
and receives an implementation in its constructor:

```java
NotificationService service = new NotificationService(new SmsSender());
System.out.println(service.notifyCustomer("Alex", "Ready"));
```

The caller selects and constructs the collaborator. The service holds it in a
`final` field, rejects `null` at construction, and delegates to it. This is
**constructor dependency injection**: injection is a technique, not a feature
that requires Spring. A framework or container can assemble objects too, but
the examples use plain Java. A different implementation can be passed when
constructing another service; this example does not switch a service's
dependency after construction.

**Inversion of control (IoC)** is the broader idea of moving control of a
decision or lifecycle away from the component that would otherwise manage it.
Here, the service no longer chooses how to create its sender; the caller acts
as the composition root. Dependency injection is one way to achieve IoC.
The **dependency inversion principle** is a design principle encouraging
high-level policy and low-level details to depend on suitable abstractions;
it is related to, but not synonymous with, IoC or DI.

```mermaid
classDiagram
    class NotificationSender {
        <<interface>>
        +send(recipient, message) String
    }
    class NotificationService {
        -NotificationSender sender
        +notifyCustomer(recipient, message) String
    }
    NotificationService --> NotificationSender : delegates to
    NotificationSender <|.. EmailSender
    NotificationSender <|.. SmsSender
```

Loose coupling does not mean no dependency: the service still relies on the
contract and the behavior it promises. Consistent semantics matter, not just
matching signatures. In `NotificationServiceTest`, a small test double records
the exact arguments, demonstrating how a client can be tested independently
of a real delivery mechanism.

## Default methods and multiple inheritance

Since **Java 8**, an interface can provide a `default` instance method, also
known as a *defender method*. A default can help evolve an interface while
giving existing implementations a fallback, although adding methods still
requires compatibility and behavioral review. An implementation can override
the default. Java 8 also added static interface methods; call them through the
interface name, such as `Printable.category()`.

Since **Java 9**, an interface can also declare private methods to share
implementation details within that interface. `Printable` uses a private
helper from its default method. Private helpers are not inherited API methods
and cannot be called by implementing classes. Default methods do not add
instance fields to interfaces.

Java permits multiple inheritance of interface types and default behavior, but
not multiple class inheritance. This can create a **diamond/conflict** when
two unrelated interfaces provide the same default signature:

```java
class Document implements Printable, Shareable {
    public String content() { return "report"; }

    @Override
    public String describe() {
        return Printable.super.describe() + " / " + Shareable.super.describe();
    }
}
```

The class must resolve this conflict explicitly. The `InterfaceName.super`
syntax selects an eligible direct superinterface's default from the
implementing class; it is not a general way to call arbitrary ancestor methods.
`Document` combines both defaults. Both interface references dispatch to its
single override.

For common resolution cases:

1. A concrete inherited class method takes precedence over an interface
   default (`NamedDocument` inherits `NamedItem.describe()`).
2. A more specific subinterface default overrides an ancestor's default
   (`DetailedPrintable` overrides `Printable.describe()`).
3. Unrelated conflicting defaults require an explicit override.

Other combinations, including abstract redeclarations, must still satisfy
Java's inheritance and implementation rules; an inherited abstract class
method is not made concrete merely by an interface default. Interfaces cannot
declare defaults overriding public `Object` methods such as `toString()` or
`equals()`: implement those in a class instead. Compile-rule tests demonstrate
both conflicting and resolved declarations.

## Comparable and Comparator

`Comparable<T>` defines a type's **natural ordering** through
`compareTo(T)`. `Book` orders by numeric ID, then title. `Comparator<T>`
describes an external, replaceable ordering through `compare(a, b)`.
`BookOrderings.BY_TITLE_THEN_ID` sorts by title, then ID; `.reversed()` reverses
the entire comparator. `List.sort(null)` uses natural ordering, while passing a
comparator uses that ordering instead.

Only the **sign** matters: negative means before, zero means equivalent in the
ordering, and positive means after. Use `Integer.compare`, not subtraction,
which can overflow. Comparisons must be consistent, including symmetry of
sign and transitivity. For a natural ordering, consistency with `equals` is
strongly recommended: `Book` compares both record components, matching its
generated equality. A comparator can intentionally consider unequal objects
equivalent, but `TreeSet` and `TreeMap` use comparison equality to determine
key uniqueness, so such objects may collapse into one entry. Tie-breakers help
when distinct entries must remain distinct.

The example's titles are non-null and use `String`'s lexicographic ordering,
not locale-aware collation. If null values or language-specific ordering are
required, choose and document a policy explicitly, for example
`Comparator.nullsFirst(...)` or `Collator`.
