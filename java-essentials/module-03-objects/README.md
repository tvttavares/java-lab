# Module 3: Classes and Objects

This module focuses on defining classes, creating objects, encapsulating state,
and giving each class a clear responsibility. It compares a procedural
calculation with objects and a record, and demonstrates constructors, `this`,
static members, method overloading, access modifiers, and a simple `toString`
override.

Inheritance and polymorphism belong to Module 7. Interfaces and dependency
injection belong to Module 10. They are intentionally not introduced here.

## Example packages

Examples are grouped by topic so the directory layout makes their relationships
clear:

| Package | Focus |
| --- | --- |
| `objects.geometry` | Procedural, class-based, and record-based triangle examples |
| `objects.constructors` | Constructor chaining, copying, `this`, and object arguments |
| `objects.methods` | Overloading and the `toString` override |
| `objects.encapsulation` | The account's encapsulated state and operations |
| `objects.members` | Access modifiers and static versus instance members |

Tests use the same topic packages under `src/test/java`.

## Run the examples

From `java-essentials`, run examples in PowerShell:

```powershell
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.geometry.TriangleExamples
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.constructors.ConstructorExamples
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.methods.MethodOverloadingExamples
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.constructors.ObjectArguments
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.members.StaticMembersExamples
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.members.AccessModifierExamples
.\gradlew.bat :module-03-objects:runExample -PmainClass=lab.essentials.objects.methods.ToStringOverrideExample
.\gradlew.bat :module-03-objects:test
```

## From procedural code to an object

The first calculation in `TriangleExamples` uses separate local variables and
a formula:

```java
double base = 4;
double height = 3;
double area = base * height / 2;
```

This works for one calculation. As the program grows, related data and behavior
can be kept together in a `Triangle` object. The object validates its dimensions
when constructed and provides an `area()` method. Its private fields cannot be
changed directly by callers.

`TriangleRecord` performs the same calculation with a record. Records provide
a concise form for data-focused classes and automatically provide accessors,
value-based `equals`/`hashCode`, and a readable `toString`. A record is
implicitly final, and its component fields are final; it is not a general
replacement for a mutable, behavior-rich class.

## Constructors, `this`, and object arguments

A constructor initializes a new object. Its name matches the class and it has
no return type. `Book` demonstrates:

- An explicit no-argument constructor.
- Constructors with one and two arguments.
- Constructor chaining: `this(...)` calls another constructor in the same
  class. Since Java 25, permitted statements may precede the invocation,
  subject to restrictions on using the not-yet-initialized instance; older
  releases require the invocation to be first.
- A copy constructor that accepts an existing `Book`.

Java supplies a default no-argument constructor only when a class declares no
constructors. Once any constructor is declared, add a no-argument constructor
explicitly if the class needs one. A copy constructor is a useful convention,
not a special language feature; copying nested mutable objects requires care.

The keyword `this` refers to the current object. It commonly distinguishes a
field from a parameter with the same name (`this.title = title`) and calls a
different constructor (`this("Untitled")`). Static methods do not have a
current object and cannot use `this`.

Objects can be passed as arguments like other values. `ObjectArguments`
accepts a `Person` in its constructor and in a method. Java passes the object
reference by value: a method may call methods on the referenced object, but
reassigning its parameter does not replace the caller's variable. Module 4
explores reference and pass-by-value behavior in more depth.

## Overloading versus overriding

**Overloading** means declaring multiple methods with the same name but
different parameter lists. `MethodOverloadingExamples` overloads `area` by
parameter count and `describe` by parameter count. The compiler chooses an
overload using the call's argument types. Return type alone does **not** make a
different overload.

**Overriding** means a subclass supplies a compatible implementation of an
inherited instance method. `@Override` asks the compiler to check that the
method really overrides an inherited method. It is not possible to demonstrate
ordinary subclass overriding without introducing inheritance, so that topic is
reserved for Module 7. `ToStringOverrideExample` is the small exception: every
Java class already inherits `Object.toString()`, and the example overrides it
to provide useful text when printed.

In short, overloading varies the input parameter list; overriding replaces
inherited behavior. They are different concepts even though the names sound
similar. “Overwriting a method” is usually called **overriding** in Java; do not
confuse it with **overwriting a variable's value** by assigning to it.

## Encapsulation and access modifiers

Encapsulation keeps an object's state private and exposes only operations that
preserve its rules. `Account` has private fields, rejects a negative balance
and exposes a `deposit` operation instead of an unrestricted balance setter.
This keeps invalid state from being introduced through the public API.

Java has four member access levels:

| Modifier | Accessible from |
| --- | --- |
| `public` | Any code that can access the declaring type |
| `protected` | The same package, and subclasses under Java's protected-access rules |
| No modifier (package-private) | Code in the same package |
| `private` | The declaring class |

`AccessLevels` and `AccessModifierExamples` show members visible to another
class in the same package. The private field is available only through the
class's public accessor or operation. Protected access from subclasses is
covered with inheritance in Module 7. A top-level class can be `public` or
package-private, not `private` or `protected`.

Prefer the narrowest access that serves the design. Getters and setters are
not automatically required for every field: expose useful operations, and keep
invariants inside the class.

## Instance members and static members

An instance field or method belongs to an individual object. A `static` field
belongs to the class and is shared by its instances; a `static` method can be
called with the class name and has no `this`. `StaticMembersExamples` contrasts
a per-object instance number with a shared count and a `public static final`
constant.

Use static members for genuinely class-wide behavior or constants, not as a
default place to store state. Mutable global state can make programs harder to
reason about and test. `Account.getCurrency()` is another example of a static
method returning class-wide information.
