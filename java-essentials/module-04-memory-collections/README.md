# Module 4: Memory, Arrays, and Collections

This module explores primitive values, object references, arrays, local scope,
garbage collection, and the basic `List` implementations. Java is **pass-by-value**:
primitive arguments are copied, and object-reference arguments are also copied.
Calling a method on a referenced object can change that shared object, but
reassigning the method's local reference does not change the caller's variable.

The diagrams below are conceptual teaching models, not exact JVM memory maps.
The Java language specification does not guarantee that each source variable
occupies a particular stack slot or that each object remains a physical heap
allocation after runtime optimizations.

## Run examples and tests

From `java-essentials`, run examples in PowerShell:

```powershell
.\gradlew.bat :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.references.DefaultValues
.\gradlew.bat :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.references.ReferenceExamples
.\gradlew.bat :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.references.ScopeExamples
.\gradlew.bat :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.arrays.ArrayExamples
.\gradlew.bat :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.collections.CollectionExamples
.\gradlew.bat :module-04-memory-collections:test
```

Tests are grouped into `references`, `arrays`, and `collections` subpackages,
matching the corresponding source examples.

## Primitive values and references

A primitive variable stores a primitive value: for example, `int count = 3`.
An object variable stores either `null` or a reference to an object: for
example, `Counter counter = new Counter()`. The reference is not the object
itself.

```java
Counter firstName = new Counter();
Counter alias = firstName;
alias.increment();
```

After the assignment, `firstName` and `alias` refer to the same object. Updating
that object's state through either reference is visible through the other.
Java does not have user-visible pointer arithmetic, and these references are
not C/C++ pointers.

![Conceptual stack frames and heap objects](docs/images/stack-and-heap.svg)

The diagram traces a caller and callee during a method call. The callee receives
a copy of the object reference; both references temporarily lead to the same
heap object. Reassigning the callee's parameter changes only its own local
reference, while mutating the referenced object's field is visible to the
caller.

![Conceptual object fields and garbage-collection reachability](docs/images/object-fields-and-reachability.svg)

An object's instance fields belong to that object. If a field holds another
object reference, that reference points to another object. Once an object is
no longer reachable from any live references, it may be reclaimed by garbage
collection.

### Java passes values, including reference values

`ReferenceExamples` shows all three cases:

1. Incrementing a primitive method parameter changes its local copy, not the
   caller's variable.
2. Passing a copied reference allows the method to mutate the shared object.
3. Assigning a new object to the method's reference parameter changes only that
   parameter; it does not replace the caller's reference.

This is why “Java passes objects by reference” is misleading. Java passes the
reference **value** by value. Assigning the same reference to an alias does not
clone the object.

## Default values and scope

Fields and array elements receive default values; local variables do not. A
local variable must be definitely assigned before it is read.

| Type | Default field / array-element value |
| --- | --- |
| Numeric primitives (`byte`, `short`, `int`, `long`, `float`, `double`) | zero, in that primitive type |
| `char` | `'\u0000'` |
| `boolean` | `false` |
| Object reference (including wrapper classes) | `null` |

For the numeric ranges and specified sizes of each primitive type, see
[Module 2's primitive types table](../module-02-syntax/README.md#primitive-types).

`DefaultValues` prints sample default field and array values. A `null` reference
does not point to an object; dereferencing it throws `NullPointerException`.
An uninitialized local variable is different from a local variable holding
`null`: the former cannot be read until it is assigned.

Scope determines where a variable name can be used. When a method returns or a
block ends, its local variable names leave scope. The object they referred to
does **not** necessarily disappear: a returned reference or another reachable
object may still refer to it.

## Garbage collection and object lifetime

Objects are eligible for garbage collection when they are no longer reachable
from live program references (including references held by active threads and
other reachable objects). Eligibility does not promise immediate collection:
the JVM decides whether and when to reclaim memory. Java code should not rely
on `System.gc()`, a finalizer, or a method returning to force immediate
deallocation. Java has no general `free(object)` operation.

`ScopeExamples` demonstrates an object returned from a method remaining usable,
and a short-lived object whose reference does not escape. The second object's
eligibility cannot be observed by asking the GC to run at a particular time.
Try stepping through both examples and distinguish **name scope** from **object
reachability**.

## One-dimensional arrays and matrices

Arrays have a fixed length, use zero-based indexes, and can hold primitive
values or references. An array's elements are initialized to their type's
default value. Access outside `0` through `length - 1` throws
`ArrayIndexOutOfBoundsException`.

Java's “2D” arrays are arrays whose elements are references to other arrays.
Rows can have different lengths (a **jagged array**), or can be the same length
to form a rectangular matrix. `ArrayExamples` demonstrates iteration,
`Arrays.toString`, `Arrays.deepToString`, copying, sorting, vectors, rectangular
matrices, and jagged matrices. Copying an array of object references copies the
references, not the referenced objects (a shallow copy).

## Lists: `ArrayList` and `LinkedList`

`List` is an interface; `ArrayList` and `LinkedList` are implementations. Both
preserve order, allow duplicates and indexed access by the `List` API. The
implementation affects the cost and memory behavior of common operations.

| Operation / property | `ArrayList` | `LinkedList` |
| --- | --- | --- |
| Internal structure | Resizable array | Doubly linked nodes |
| Indexed `get(i)` / `set(i, value)` | O(1) | O(n), traversal from an end |
| Append at end | Amortized O(1) | O(1) |
| Insert/remove at an arbitrary index | O(n), shifting elements | O(n) to find the position, then O(1) to relink nodes |
| Extra memory | Array capacity, relatively compact | Per-element node and link overhead |
| Typical choice | Default for most general-purpose lists | Use when its node/deque behavior fits the workload |

Big-O describes how work scales with the number of elements, not a guarantee of
wall-clock speed for a particular workload. `LinkedList` can add/remove at its
ends efficiently and implements `Deque`, but its node overhead and slow indexed
access make it a poor automatic choice for “more insertions.” If you need a
queue or stack, compare `ArrayDeque` too.

The examples demonstrate adding and removing elements, `removeIf`, lookup,
`contains`, and `indexOf`. `List.of(...)` returns an unmodifiable list; wrap it
in `new ArrayList<>(...)` or `new LinkedList<>(...)` when you need to modify it.
Removing by object value (`remove("Grace")`) differs from removing by index
(`remove(0)`); with an `ArrayList<Integer>`, Java chooses the index overload for
an `int` argument, so use `remove(Integer.valueOf(value))` to remove that value.
