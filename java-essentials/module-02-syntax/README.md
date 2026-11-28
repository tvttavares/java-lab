# Module 2: Syntax and Control Flow

This module introduces variables, primitive types, expressions, operators,
conditions, loops, and strings. Run the small examples, change their inputs, and
use a debugger to inspect values as execution progresses.

From the `java-essentials` directory, run an example in PowerShell with:

```powershell
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.ArithmeticOperators
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.VariablesAndMath
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.CastingExamples
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.ConditionalsAndOperators
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.BitwiseOperators
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.Loops
.\gradlew.bat :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.Strings
```

Run the exercises as tests with `.\gradlew.bat :module-02-syntax:test`.

## Declaring and initializing variables

A declaration gives a variable a type and a name; an initialization gives it
its first value:

```java
int attempts;             // declaration only; a local variable has no default
attempts = 0;             // assignment
int score = 95;           // declaration and initialization
final double taxRate = 0.1; // cannot be reassigned
var message = "Hello";    // local type inferred as String at compile time
```

Use a local variable only after it has definitely been assigned. Unlike fields,
local variables do **not** receive default values. A `final` variable can be
assigned once; `var` is still statically typed Java, not dynamic typing, and is
for local variables rather than fields or method parameters.

### Primitive types

The JLS defines the value sets and precision of primitive types. Sizes below
refer to their specified numeric representation; they do not promise how a JVM
stores every variable in physical RAM. Floating-point limits are approximate
decimal representations of IEEE 754 binary floating-point values.

| Type | Specified size | Value range | Default for a field or array element |
| --- | ---: | --- | --- |
| `byte` | 8 bits | -128 to 127 | `(byte) 0` |
| `short` | 16 bits | -32,768 to 32,767 | `(short) 0` |
| `int` | 32 bits | -2^31 to 2^31 - 1 | `0` |
| `long` | 64 bits | -2^63 to 2^63 - 1 | `0L` |
| `float` | 32-bit IEEE 754 | approximately +/-1.4 x 10^-45 to +/-3.4028235 x 10^38 for finite values | `0.0f` |
| `double` | 64-bit IEEE 754 | approximately +/-4.9 x 10^-324 to +/-1.7976931348623157 x 10^308 for finite values | `0.0d` |
| `char` | 16-bit UTF-16 code unit | `'\u0000'` (0) to `'\uffff'` (65,535) | `'\u0000'` |
| `boolean` | Not specified as a bit width by the JLS | `false` or `true` | `false` |

`float` and `double` also support positive and negative infinity, NaN, and
positive and negative zero. They are approximate: for example, `0.1 + 0.2`
need not equal exactly `0.3`. Use `BigDecimal` for decimal arithmetic that
requires exact decimal results, such as many monetary calculations.

Wrapper classes (`Byte`, `Short`, `Integer`, `Long`, `Float`, `Double`,
`Character`, and `Boolean`) represent the corresponding primitive values as
objects. A wrapper reference's default field value is `null`, not the wrapped
primitive's default. Generics and collections use reference types, so primitive
values are automatically boxed when needed and unboxed when read. Unboxing a
`null` wrapper throws `NullPointerException`.

## Where are variables stored?

The Java language specification describes observable behavior, not a rule that
says every local variable occupies a particular physical stack or heap address.
The JVM may optimize storage, keep a value in a processor register, or eliminate
an allocation while preserving Java's required behavior.

A useful **mental model**, not an exact RAM map, is:

- Each thread has a JVM stack of method frames. A frame holds method-call
  bookkeeping, local-variable slots, and an operand stack used while executing
  bytecode. Primitive local variables and object references are commonly
  described as living in these frame slots.
- Objects and arrays are normally allocated on the garbage-collected heap. A
  local variable that refers to an object holds a reference; the referenced
  object is a separate value from that reference.
- An instance field belongs to its object. A `static` field belongs to its
  class. Where their storage physically resides is an implementation detail.
- Strings are objects. Interned strings may be shared by the runtime; do not
  rely on object identity to compare their text.

For example:

```java
int count = 3;
String name = new String("Ada");
```

`count` is a primitive local. `name` is a local reference; `"Ada"` and the
object created by `new String(...)` are string objects. The exact physical
placement and whether a particular allocation survives JIT optimization are
not guaranteed by the source code.

Module 4 revisits references, object mutation, pass-by-value, and garbage
collection in more detail.

## Naming variables and identifiers

Java identifiers are case-sensitive. An identifier can begin with a letter,
underscore (`_`), or dollar sign (`$`); subsequent characters may also include
digits. It cannot begin with a digit, contain spaces, or be a Java keyword or
the literals `true`, `false`, or `null`. Unicode letters are permitted, though
this lab uses readable English names.

| Identifier | Valid? | Reason |
| --- | --- | --- |
| `score` | Yes | Simple identifier |
| `studentCount` | Yes | Descriptive camelCase |
| `_count2` | Yes | Underscore and digits are allowed in these positions |
| `$total` | Yes, but avoid by convention | `$` is allowed; usually reserved for generated code |
| `2ndPlace` | No | An identifier cannot start with a digit |
| `student name` | No | Identifiers cannot contain spaces |
| `class` | No | `class` is a keyword |
| `total-value` | No | `-` is an operator, not an identifier character |
| `value` and `Value` | Both valid, but different | Java identifiers are case-sensitive |

Use lower camelCase for variables and methods (`studentCount`), UpperCamelCase
for class names (`StudentRecord`), and uppercase words separated by underscores
for constants (`MAX_ATTEMPTS`). Prefer clear names and avoid `$` in application
code. Although a name such as `_count2` is legal, underscore-prefixed names are
generally best avoided for ordinary variables; a single underscore by itself
is a keyword in modern Java.

## Operators and expressions

`ArithmeticOperators` demonstrates `+`, `-`, `*`, `/`, and `%`. Integer division
truncates toward zero: `7 / 2` is `3`, while `7.0 / 2` is `3.5`. The remainder
operator gives the remainder after integer division: `7 % 2` is `1`. Division
or remainder by zero with integer operands throws `ArithmeticException`.
Arithmetic can overflow its type without an exception; choose an appropriate
type and validate values when overflow would be a problem.

`CastingExamples` demonstrates widening and narrowing primitive casts, parsing
text, boxing, and unboxing. Widening is usually implicit; narrowing is explicit
and may discard information. Casting is not the same as parsing: use
`Integer.parseInt("42")` to convert text into a number.

`ConditionalsAndOperators` demonstrates comparisons (`>`, `<`, `>=`, `<=`,
`==`, `!=`), short-circuit boolean operators (`&&`, `||`), negation (`!`), and
`if` / `else if` / `else`. For objects such as `String`, use `.equals` to
compare content; `==` checks whether two references identify the same object.
`&&` stops when its left operand is false; `||` stops when its left operand is
true.

`BitwiseOperators` demonstrates integer bit masks and `&`, `|`, `^`, `~`,
`<<`, `>>`, and `>>>`. Bitwise operators work on the bits of integer types;
they are distinct from `&&` and `||`, which operate on boolean conditions.

## Loops

`Loops` shows all four requested forms:

- `for` repeats with an initializer, a condition, and an update.
- `while` checks its condition before each iteration and may run zero times.
- `do-while` checks after the body and runs at least once.
- Enhanced `for` (`for-each`) visits each element of an array or iterable.

The tests exercise the sum examples for all four loop forms, including empty
arrays. Trace the index and running total in a debugger or on paper.

## Strings

`String` values are immutable: methods such as `trim`, `replace`, and
`toLowerCase` return strings; they do not modify the original. `Strings`
demonstrates `toLowerCase`, `trim`, `substring`, `replace`, `indexOf`, `split`,
`String.format`, and formatted output. It also compares `trim()` (older,
ASCII/control-character-oriented behavior) with `strip()` (Unicode-aware
whitespace handling).

String indexes and `substring` boundaries are based on UTF-16 code units.
`substring(begin, end)` includes `begin` and excludes `end`; invalid bounds
throw `IndexOutOfBoundsException`. `indexOf` returns `-1` when there is no
match. Use `split` with a regular expression; characters such as `.` and `|`
have special meaning in that expression.
