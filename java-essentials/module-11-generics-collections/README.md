# Module 11: Generics, Sets, and Maps

This module explores type-safe generic APIs, wildcards, equality and hashing,
sets, and maps. It builds on [Module 4's lists](../module-04-memory-collections/README.md)
and [Module 10's ordering contracts](../module-10-interfaces/README.md).

## Setup and examples

Install **JDK 25** and use the Gradle wrapper as described in the
[Java Essentials setup](../README.md#setup). From `java-essentials`:

```shell
sh gradlew :module-11-generics-collections:test
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.generics.GenericExamples
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.equality.EqualityExample
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.sets.SetExamples
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.maps.MapExamples
```

On Windows PowerShell, replace `sh gradlew` with `.\gradlew.bat` and quote the
property, for example:

```powershell
.\gradlew.bat :module-11-generics-collections:runExample "-PmainClass=lab.essentials.collections.generics.GenericExamples"
.\gradlew.bat :module-11-generics-collections:test
```

Tests are grouped by topic. The generics tests also compile small valid and
invalid snippets with the JDK compiler to demonstrate type-checking rules.

## Why generics?

Generics let a class, interface, or method express the types it works with.
They move many errors to compilation, reduce casts at call sites, and allow one
implementation to be reused with different types.

```java
List<String> names = new ArrayList<>();
names.add("Ada");
String name = names.get(0);   // no cast at the call site
// names.add(42);             // does not compile
```

`Pair<A, B>` is a generic record. `Pair<String, Integer>` relates a string to
an integer, while `Pair<String, LocalDate>` uses the same implementation with
another type. `swap()` returns a `Pair<B, A>`. The diamond operator can infer
type arguments: `new Pair<>("apples", 3)`. Generic types use reference types,
not primitives: use `Integer` rather than `int`; boxing and unboxing bridge
the two, with possible cost and a `NullPointerException` when unboxing null.

Type parameters describe relationships between types. A generic method
declares its own parameters before its return type:

```java
static <T> void copy(List<? extends T> source, List<? super T> destination) { ... }
```

Here the same `T` connects the values read from the source with those written
to the destination. Avoid raw types such as `List` in new code: they bypass
generic checks, generate warnings, and can let incorrect values cause a later
`ClassCastException`.

### Bounds and invariance

An unbounded type parameter such as `<T>` is effectively bounded by `Object`.
An upper bound such as `<T extends Number>` restricts `T` to `Number` and its
subtypes and permits use of `Number` operations. `extends` is also used for
interface bounds: `<T extends Comparable<T>>`. Multiple upper bounds are
possible, for example `<T extends Number & Comparable<T>>`; if a class is
present, it must come first. `GenericExamples.max` uses
`<T extends Comparable<? super T>>`, which also accepts a type whose
comparison is defined by a supertype. It rejects null arguments explicitly.

Generic parameterizations are **invariant**: although `Integer` extends
`Number`, `List<Integer>` is not a subtype of `List<Number>`. Otherwise code
could insert a `Double` into a list that promises only integers. Arrays behave
differently: they are covariant and check incompatible writes at runtime.

### Wildcards and PECS

A wildcard represents an unknown type argument, not an unrestricted promise
that arbitrary elements may be written:

| Parameter | Meaning | Safe use |
| --- | --- | --- |
| `List<?>` | A list of some unknown type | Read elements as `Object`; inspect size |
| `List<? extends Number>` | A list of some subtype of `Number` (possibly `Number`) | Read elements as `Number` |
| `List<? super Integer>` | A list of `Integer` or one of its supertypes | Add `Integer`; read as `Object` |

**PECS** means *Producer Extends, Consumer Super*: use `extends` when a
parameter produces values for you to read and `super` when it consumes values
you write. `sum` accepts integer or double lists via `extends`; `addDefaults`
accepts `List<Integer>`, `List<Number>`, or `List<Object>` via `super`. `copy`
combines both, and `countElements` uses `List<?>` because it does not depend
on the element type.

You generally cannot add a non-null value to `List<?>` or
`List<? extends Number>`: the actual element type is unknown. Adding `null`
is type-correct but the collection may reject null. A wildcard view is **not**
immutable: operations such as `clear()` or `remove()` may still be permitted
by the underlying implementation. `List<?>` is not the same as
`List<Object>`; the latter specifically permits adding any object.

### Type erasure and limitations

Java generally implements generics using *type erasure*: the compiler checks
type arguments and emits casts as needed, but ordinary `List<String>` and
`List<Integer>` instances do not retain distinct runtime element type
information. Consequently, `instanceof List<String>` and `new T()` are not
generally permitted, and generic arrays such as `new List<String>[10]` cannot
be created directly. A reifiable check such as `instanceof List<?>` is
permitted. Reflection may expose declared generic signatures, but that is not
the same as validating every element of an arbitrary runtime list. Erasure,
raw types, unchecked casts, and mixed legacy code can produce heap pollution;
avoid suppressing warnings without understanding them.

## Collection overview: list, set, and map

```text
Iterable
  +-- Collection
        +-- List   (ordered sequence, indexed access)
        +-- Set    (unique elements)
        +-- Queue / Deque

Map                 (key -> value; not a subtype of Collection)
```

| Type | Purpose | Duplicates | Access and order |
| --- | --- | --- | --- |
| `List<E>` | Sequence of elements | Allows duplicates | Index-based; encounter order is significant |
| `Set<E>` | Membership of unique elements | No duplicate elements by its equality policy | No index; iteration order depends on implementation |
| `Map<K,V>` | Associate each unique key with one value | Keys unique; values can repeat | Look up by key; iteration order depends on implementation |

Choose by the semantics you need, not only speed. Program against interfaces
where useful, and choose an implementation with the required order, null
policy, performance, and concurrency guarantees. A `Map` exposes collection
views, but it does not implement `Collection` itself.

## Equality, identity, and hash codes

For reference types, `==` compares whether two references point to the same
object. `equals` expresses logical equality according to the type; `Object`'s
default implementation uses identity. `IdentityCustomer` does not override
either method: two separate objects with the same ID remain distinct in a
`HashSet`. `CustomerKey` is a record whose generated `equals` and `hashCode`
use its component, so equal IDs form one set entry and can retrieve the same
map value. Record equality is not a universal domain model: choose components
that match your intended identity. `ProductCode` shows the alternative manual
implementation: it compares its immutable `code` field in `equals` and uses
the same field in `hashCode`. It is `final`, avoiding subclass equality
complications. Compare its code and tests with the record-generated behavior.

The `equals` contract requires **reflexivity** (`x.equals(x)`), **symmetry**,
**transitivity**, consistency while relevant state is unchanged, and
`x.equals(null) == false`. An implementation should also handle unrelated
types correctly. When overriding `equals`, override `hashCode` consistently:

1. If `a.equals(b)` is true, `a.hashCode() == b.hashCode()` must be true.
2. Unequal objects may have the same hash code: this is a **collision**.
3. Repeated calls on an object must give the same hash while information used
   by equality is unchanged. Hash codes need not remain the same across runs.

Changing fields used by equality or hashing while a key is in a hash-based
collection can make lookup and removal fail. Prefer immutable keys, or remove
an entry before changing relevant state and reinsert it afterwards. The
`EqualityTest` includes a controlled mutable-key failure.

### Hash buckets: a mental model

In a hash-based structure, a key's hash is used to locate a bucket; candidate
keys in that bucket are compared for equality. In a simplified view:

```text
hash(key) -> bucket selection -> compare candidate keys with equals
                                -> find existing entry or add a new one
```

For example, `CollisionKey("C1")` and `CollisionKey("C2")` deliberately return
the same hash. They are unequal, so both can coexist and remain retrievable.
The constant hash is correct but poor for distribution; it is for teaching, not
a recommended implementation. Equal objects with **different** hash codes
violate the contract and may be placed in different buckets, making lookups
and duplicate detection unreliable. Bucket layouts, hash spreading, resizing,
and collision handling are implementation details, not a stable API; Java's
`HashMap` may use tree structures for sufficiently populated bins under
appropriate conditions. Do not rely on a bucket count or iteration order.

With well-distributed hashes and suitable capacity, hash operations are
typically expected constant time; collisions, resizing, expensive equality
operations, and memory use affect actual performance. A hash code is neither a
unique ID nor a cryptographic digest. Use immutable, correctly implemented key
types and measure performance when it matters.

## Sets in practice

| Implementation | Iteration order | Typical basic operations | Null |
| --- | --- | --- | --- |
| `HashSet` | Unspecified | Expected O(1), with good hashes | One null |
| `LinkedHashSet` | Insertion encounter order | Expected O(1), with linked-order overhead | One null |
| `TreeSet` | Sorted by natural order or comparator | O(log n) | Natural ordering generally rejects null; comparator must support it |

Adding an existing element returns `false`; `contains` tests membership and
`remove` removes a matching element. Reinserting an existing element in an
ordinary insertion-ordered `LinkedHashSet` does not move it. `TreeSet` uses
comparison result zero for uniqueness: a comparator comparing only string
length treats `"cat"` and `"dog"` as equivalent even though `equals` does
not. For normal set semantics, keep ordering consistent with `equals`; see
Module 10 for ordering rules.

`SetExamples` returns new sets, leaving inputs unchanged:

```java
union.addAll(right);          // elements in either set
intersection.retainAll(right); // elements in both
difference.removeAll(right);   // elements in left but not right
```

In actual code each operation starts from its own copy of the left input.
These operations mutate the receiver, so copying matters. The returned
`LinkedHashSet` preserves the iteration order of the left input, followed by
new right-side elements for the union; if an input has unspecified iteration
order, its contribution is not predictably ordered.

## Maps in practice

| Implementation | Key iteration order | Typical lookup/insert/remove | Null |
| --- | --- | --- | --- |
| `HashMap` | Unspecified | Expected O(1), with good hashes | One null key; null values |
| `LinkedHashMap` | Insertion order by default | Expected O(1), with linked-order overhead | One null key; null values |
| `TreeMap` | Sorted by key | O(log n) | Null key generally rejected by natural order; comparator must support it; null values allowed |

`put(key, value)` inserts or replaces the value for a key and returns the
previous value, or null if there was no previous non-null value. `get` returns
null for both a missing key and a present key mapped to null. Use
`containsKey` to distinguish them; similarly, `getOrDefault` returns the
mapped null for a present-null key rather than the fallback.

`MapExamples.countWords` uses `merge(word, 1, Integer::sum)` to initialize or
increment counts, and a `LinkedHashMap` to preserve first encounter order.
`TreeMap` can present those counts in key order. `merge` has specific
null-related behavior: its supplied value must be non-null; a missing or
null-mapped key receives that value, and a remapping function returning null
removes the mapping. `computeIfAbsent` is another useful operation; consult
its contract before relying on behavior with nulls or modifying the same map
from a callback.

`keySet()`, `values()`, and `entrySet()` are **backed views** for the usual
mutable maps: changes through supported view operations affect the map and
vice versa. Iterating entries is often preferable when both keys and values
are needed. Structural modifications while iterating can invalidate iterators;
use an iterator's `remove()` where supported. Fail-fast exceptions are
best-effort bug detection, not a concurrency guarantee.

## Mutability, nulls, and concurrency

`List.of`, `Set.of`, and `Map.of` create unmodifiable collections and reject
null elements, keys, or values. `Set.of` and `Map.of` also reject duplicate
elements or keys; unlike copying into a mutable set, they do not silently
deduplicate. Unmodifiable does not mean deeply immutable: mutable contained
objects can still change. `copyOf` similarly creates an unmodifiable snapshot
of elements or mappings, not deep copies of objects.

Ordinary `ArrayList`, `HashSet`, and `HashMap` are not thread-safe for
concurrent mutation. Use appropriate synchronization or a concurrent
collection when needed; `ConcurrentHashMap`, for example, has different null
and iteration rules. No universal collection choice fits every workload.
