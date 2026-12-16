# ArrayList and CopyOnWriteArrayList Internals

## Source Checked

Oracle JDK 17.0.9: `java.base/java/util/ArrayList.java` and `java.base/java/util/concurrent/CopyOnWriteArrayList.java`.

## ArrayList: Resizable Array

`ArrayList` stores items in an array and tracks the number of used positions separately from its capacity.

```text
index:  0   1   2   3   4
array: [A] [B] [C] [ ] [ ]
size: 3                  capacity: 5
```

- `get(index)` directly reads the backing array: $O(1)$.
- `add(value)` writes at the end; if full, `grow()` allocates a larger array and copies elements. Appending is amortized $O(1)$.
- Inserting/removing in the middle shifts later elements: $O(n)$.
- Its iterator uses a modification count as a best-effort fail-fast check; this is not thread safety.

```java
List<String> names = new ArrayList<>();
names.add("Asha");
names.add("Mina");
String second = names.get(1); // direct indexed read
```

## CopyOnWriteArrayList: Copy on Mutation

The list stores a volatile array reference. A writer locks, copies the current array, changes the copy, and publishes the new array. Readers can use the current array without taking that write lock.

```mermaid
flowchart LR
    A[Writer requests add/remove] --> B[Lock]
    B --> C[Copy current array]
    C --> D[Modify copied array]
    D --> E[Publish new array]
    F[Reader/iterator] --> G[Read one stable array snapshot]
```

Its iterator is snapshot-based: later writes do not alter the array being traversed and do not trigger fail-fast exceptions. That iterator will not see those later writes.

Choose it for read-heavy, write-rare workloads. Writes are $O(n)$ and copy the backing array, so it is a poor fit for frequent updates or very large lists with write activity.

---

## Important Notes

## `Arrays.asList()` vs `List.of()`

### `Arrays.asList()`

`Arrays.asList(...)` creates a fixed-size list backed by an array.

```java
List<String> list1 = Arrays.asList("A", "B", "C");
list1.set(1, "X"); // Allowed: [A, X, C]
// list1.add("D"); // UnsupportedOperationException
// list1.remove(0); // UnsupportedOperationException
```

- `set()` is allowed because it updates the backing array.
- `add()` and `remove()` are not supported because the list size is fixed.

### `List.of()`

`List.of(...)` is immutable and was introduced in Java 9.

```java
List<String> list2 = List.of("A", "B", "C");
// list2.set(1, "X"); // UnsupportedOperationException
// list2.add("D");    // UnsupportedOperationException
// list2.remove(0);    // UnsupportedOperationException
```

- No `add`, `remove`, or `set`.
- `null` elements are not allowed.

**Key takeaway:** use `Arrays.asList()` when you need updates but don’t need resizing, and `List.of()` when you want immutability, fixed, null-free and safety.

## Supplied Reference: ArrayList vs CopyOnWriteArrayList

### ArrayList

- Resizable array implementation of `List`.
- Fast reads and writes for normal use.
- Automatically grows when capacity is exceeded.
- Allows `null` values and duplicates.
- Maintains insertion order.
- Not thread-safe; concurrent modifications can cause issues.
- Its iterator is fail-fast and tracks `modCount`.
- Structural modification during iteration can throw `ConcurrentModificationException`.

### CopyOnWriteArrayList

- Thread-safe variant of `ArrayList` in `java.util.concurrent`.
- Every write creates a new copy of the underlying array.
- Safe for concurrent reads and writes.
- Ideal for read-heavy scenarios with rare modifications.
- Writes are slower because the array is copied.
- No `ConcurrentModificationException` during iteration.
- Its iterator uses a snapshot captured when iteration begins.
- Modifying the list during iteration does not affect the existing snapshot.

**Memory rule:**

```text
ArrayList               -> fast single-threaded usage, fail-fast iterator
CopyOnWriteArrayList    -> read-heavy concurrent usage, snapshot iterator
```
