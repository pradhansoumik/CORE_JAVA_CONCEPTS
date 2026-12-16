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
