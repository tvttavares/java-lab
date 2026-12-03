# Module 7: Inheritance and Polymorphism

This module explores **is-a** relationships, shared behavior, runtime method
dispatch, casts, access control, and abstract classes. Examples use JDK 25 and
the Gradle setup described in [Java Essentials](../README.md#setup).

## Run and navigate

From `java-essentials` in PowerShell:

```powershell
.\gradlew.bat :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.payroll.PayrollExample
.\gradlew.bat :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.shapes.ShapeExample
.\gradlew.bat :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.access.AccessExample
.\gradlew.bat :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.dispatch.DispatchExample
.\gradlew.bat :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.finality.FinalExamples
.\gradlew.bat :module-07-inheritance-polymorphism:test
```

On macOS/Linux replace `.\gradlew.bat` with `sh gradlew`. Source and test
packages mirror each other: `payroll`, `shapes`, `access`, `dispatch`, and
`finality`. The diagrams use Mermaid, supported by GitHub; if a viewer does
not render Mermaid, the class relationships are also described in text.

## OOP pillars

Four commonly cited pillars of object-oriented programming are:

1. **Encapsulation:** protect state and expose operations that preserve
   invariants. `Employee` keeps its fields private and validates inputs.
2. **Abstraction:** expose essential behavior without requiring callers to know
   the implementation. `Shape` exposes `area()` rather than a particular
   formula.
3. **Inheritance:** define a more specialized class based on another class.
   `Circle` extends `Shape`.
4. **Polymorphism:** work through a common type while objects provide different
   implementations. A `List<Shape>` can contain circles and rectangles.

The pillars complement each other; inheritance is not necessary for all
encapsulation or all abstraction. Module 6 covers composition, and Module 10
will explore interfaces.

## Inheritance: an is-a relationship

```mermaid
classDiagram
    Employee <|-- RegularEmployee
    Employee <|-- OutsourcedEmployee
    class Employee {
        <<abstract>>
        -String name
        -int hours
        -BigDecimal hourlyRate
        +name() String
        #hourlyPay() BigDecimal
        +payment() BigDecimal
        +description() String
    }
    class RegularEmployee {
        +payment() BigDecimal
        +description() String
    }
    class OutsourcedEmployee {
        -BigDecimal additionalCharge
        +payment() BigDecimal
        +additionalCharge() BigDecimal
    }
```

The hollow triangle points toward the superclass. UML `+`, `#`, and `-`
represent public, protected, and private members. `RegularEmployee` **is an**
`Employee`: it has the inherited contract and supplies the abstract
`payment()` behavior. Java classes have one direct superclass; a class may
implement multiple interfaces. A class without an explicit superclass extends
`Object` (except `Object` itself).

`Employee` encapsulates common state, validates it in its constructor, and
provides `hourlyPay()`. `RegularEmployee` returns the hourly pay;
`OutsourcedEmployee` adds an explicit additional charge. These are simple
teaching calculations, not a payroll or currency system. Subclasses reuse
behavior, but they must still honor their superclass's contract. Ask whether
every instance of the subtype can safely be used where the base type is
expected; shared code alone does not justify inheritance. Prefer composition
when the relationship is **has-a** rather than **is-a**.

Constructors are not inherited. Each subclass must initialize the superclass:
`super(name, hours, hourlyRate)` calls the `Employee` constructor. If a
constructor does not explicitly invoke `this(...)` or `super(...)`, Java
inserts `super()`; this only compiles when an accessible no-argument
superclass constructor exists. These examples use explicit calls.
In Java 25, a constructor may execute permitted statements before an explicit
`super(...)` or `this(...)` call (for example, validate arguments), subject to
restrictions on using the not-yet-initialized instance. Older Java releases
required the explicit constructor invocation to be first.

## Runtime polymorphism

```java
Employee employee = new OutsourcedEmployee("Sam", 8,
        new BigDecimal("25.00"), new BigDecimal("30.00"));
System.out.println(employee.payment()); // 230.00
```

The variable's **declared type** is `Employee`, so it exposes the accessible
members of that type. The object's **runtime type** is `OutsourcedEmployee`,
so a call to an overridden instance method dispatches to that implementation.
Assigning the reference does not create, slice, or convert the object.
`PayrollExample` loops through `List<Employee>` and calls `payment()` without
knowing which concrete employee it has. `ShapeExample` does the same for
`area()`. The payroll test verifies `200.00 + 230.00 = 430.00`.

Fields are not dynamically dispatched like instance methods: if a subclass
declares a field with the same name, it hides the superclass field. Avoid field
hiding when possible. Static methods also use hiding rather than instance
overriding; select them with the class name.

## Upcasting, downcasting, and `instanceof`

```java
Employee employee = new OutsourcedEmployee("Sam", 8, BigDecimal.TEN, BigDecimal.ONE);
// Implicit upcast: Employee is a supertype of OutsourcedEmployee.
if (employee instanceof OutsourcedEmployee outsourced) {
    System.out.println(outsourced.additionalCharge());
}
```

Upcasting widens a reference from subtype to supertype, usually implicitly.
Downcasting narrows it to a subtype and requires a cast or a successful
`instanceof` pattern. The runtime object must actually be compatible with that
subtype: casting a `RegularEmployee` to `OutsourcedEmployee` throws
`ClassCastException`. An `instanceof` test on `null` is false; casting `null`
to a reference type yields `null`, so dereferencing it still throws
`NullPointerException`. Java's pattern variable is available only in the
appropriate flow scope.

`PayrollExample` shows both a guarded pattern and an explicit cast where the
actual type is known; `PayrollTest` covers a failed cast. Prefer putting shared
behavior in the base contract and calling it polymorphically instead of
scattering subtype checks across application code.

## Overriding, overloading, and `super`

An **override** provides a subtype implementation of an inherited instance
method with an override-compatible signature and return type. `@Override`
lets the compiler catch a misspelled or incompatible declaration. Overrides
cannot reduce inherited accessibility; a covariant (more specific reference)
return type is allowed. An override may not introduce broader checked
exceptions than the overridden method allows. `private` methods are not
inherited and cannot be overridden; static methods are hidden, not overridden.

In `OutsourcedEmployee.description()`, `super.description()` explicitly calls
the superclass implementation and appends the subtype's description. `super`
may also access an accessible superclass field or method; `super(...)` is the
constructor invocation described above. Neither `this` nor `super` is available
as an instance reference in a static context.

An **overload** has the same method name but a different parameter list;
changing only the return type is not enough. The compiler chooses an overload
from the argument's *compile-time* type. The chosen overload can then invoke
an instance method whose override is selected at runtime:

```java
Animal animal = new Dog();
describe(animal); // Animal overload calls Dog.sound(): "Animal overload: woof"
describe(new Dog()); // Dog overload calls Dog.sound(): "Dog overload: woof"
```

`DispatchExample` and its test show both stages, and demonstrate static method
hiding. Overrides require an inheritance relationship; overloads do not.
Calling an overridable method from a superclass constructor is risky: dynamic
dispatch can reach a subclass before its fields have been initialized. Prefer
not to do so.

## Access modifiers across packages

| Member access | Declaring class | Same package | Subclass in another package | Unrelated class in another package |
| --- | --- | --- | --- | --- |
| `public` | Yes | Yes | Yes | Yes |
| `protected` | Yes | Yes | Yes, subject to receiver rules | No |
| package-private (no modifier) | Yes | Yes | No direct access | No |
| `private` | Yes | No | No direct access | No |

These are member rules; the declaring type must also be accessible. Java
module exports can further restrict access. `access.base.Account` declares
private `owner`, protected `points` and `addPoint`, and package-private
`packageCode`. `PackagePeer` is in the same package and can access both
protected and package-private members. `access.child.RewardsAccount` is in a
different package and can use the protected members, but cannot directly use
the private or package-private members. It reads the owner via the public
method. A subclass object still contains its superclass's private state; it
just cannot access those private members by name.

The cross-package `protected` rule is more subtle than “a subclass can access
anything protected”: instance-member access must occur in the subclass (or its
subclass) through `this` or a receiver whose compile-time type is the accessing
subclass (or a subtype). For example, inside `RewardsAccount`:

```java
int own = this.points;                   // allowed
int peer = otherRewardsAccount.points;   // allowed: receiver is RewardsAccount
// int denied = someAccount.points;      // Account receiver: does not compile
// int code = this.packageCode;          // package-private in another package
// String name = this.owner;             // private in Account
```

The examples are illustrative snippets, not source to uncomment. `protected`
can couple subclasses to implementation details; prefer private state and
small public or protected operations when possible.
`CompileRulesTest` also compiles small positive and negative examples with the
JDK compiler to check protected receiver access, final methods, abstract-class
instantiation, and the invalid `final` constructor syntax.

## `final`: different meanings in different places

| Applied to | Meaning |
| --- | --- |
| Class | Cannot be extended (`final class Circle`) |
| Instance method | Cannot be overridden (`Employee.name()`); it can still call other overridable methods |
| Field | Assigned once; a blank final instance field can be assigned in constructors |
| Local variable or parameter | Assigned at most once |
| Reference variable | The reference cannot be reassigned; the referenced object may still be mutable |

There is **no final constructor** in Java: `final ConstructorName(...)` is a
compile-time error. Constructors are not inherited or overridden. A constructor
*parameter* can be `final` (as in `FinalExamples`); that prevents reassignment
of the parameter within the constructor, not changes to a referenced object.
A constructor can initialize a final field once. A `final` class cannot also
be `abstract`, because it could not be subclassed to provide implementations.

`FinalExamples` holds a final `List` reference, but `addNote` still mutates
the list; its public accessor returns an unmodifiable snapshot. `final` alone
does not make objects deeply immutable. `Shape.hasLargerAreaThan` is final but
calls the dynamically dispatched `area()` implementation.

## Abstract classes and abstract methods

```mermaid
classDiagram
    Shape <|-- Circle
    Shape <|-- Rectangle
    class Shape {
        <<abstract>>
        +area() double
        +hasLargerAreaThan(other) boolean
    }
    class Circle {
        -double radius
        +area() double
    }
    class Rectangle {
        -double width
        -double height
        +area() double
    }
```

An abstract class cannot be instantiated directly, but can have fields,
constructors, concrete methods, and abstract methods. An abstract method has no
body; a concrete subclass must provide implementations of all inherited
abstract methods, or itself remain abstract. `Shape.area()` is abstract,
implemented differently by `Circle` and `Rectangle`; the inherited final
comparison method works with both.

For radius 2 and a 3-by-4 rectangle, the total area is `4 * Math.PI + 12`.
Tests use a tolerance for floating-point area calculations. A base type can
define a common contract and shared code, but an interface may be preferable
when only a capability is needed; that comparison belongs to Module 10.
