# Java Collections Framework — Concept Guide

## 1. Start With the Requirement

Choose a collection from the operation the application needs, not from habit.

| Need | Common choice | Main reason |
| --- | --- | --- |
| Indexed access and iteration | `ArrayList` | Fast `get(index)` and good locality |
| Frequent middle insertion with a known node | `LinkedList` | Links can be changed directly, but traversal is costly |
| Unique values | `HashSet` | Hash-based membership and no duplicates |
| Unique values with insertion order | `LinkedHashSet` | Hash lookup plus linked order |
| Sorted unique values | `TreeSet` | Tree-based ordering |
| Key-value lookup | `HashMap` | Fast average lookup |
| Key-value lookup with order | `LinkedHashMap` | Hash lookup plus insertion/access order |
| Sorted key-value lookup | `TreeMap` | Keys maintained by natural order or comparator |
| FIFO/LIFO work | `ArrayDeque` | Efficient queue and stack operations |

## 2. Collection Hierarchy

`Iterable` supports iteration. `Collection` adds common element operations and has the main `List`, `Set`, and `Queue` families below it. `Map` is separate because it stores key-value associations rather than individual elements.

```text
Iterable
└── Collection
    ├── List   -> ordered, duplicates allowed
    ├── Set    -> no duplicate elements
    └── Queue  -> head-first processing

Map           -> key-value associations; keys are unique
```

The contracts matter more than the implementation names. For example, a `Set` decides uniqueness using equality semantics, while a `List` preserves position and may contain duplicates.

### `List.of()` vs `Arrays.asList()`

These factories look similar, but they have different mutation rules:

```java
List<String> fixed = Arrays.asList("A", "B", "C");
fixed.set(1, "X");       // Allowed: updates the backing array.
// fixed.add("D");       // UnsupportedOperationException: fixed size.

List<String> immutable = List.of("A", "B", "C");
// immutable.set(1, "X"); // UnsupportedOperationException.
// immutable.add("D");   // UnsupportedOperationException.
```

Use `Arrays.asList()` when values need updates but resizing is unnecessary. Use `List.of()` for immutable, fixed data, with `null` values also prohibited.

### PriorityQueue

A `PriorityQueue` is not FIFO. It orders elements by natural order or a `Comparator`, and `poll()` returns the highest-priority element according to that ordering.

```text
insert order: high-level tasks may leave by priority, not arrival order
poll(): next highest-priority element
```

Typical uses include task scheduling, Dijkstra/A* pathfinding, urgent order fulfillment, fraud alerts, stock orders, and game event scheduling.

## 3. HashMap: The Mental Model

### What
A `HashMap<K, V>` stores entries in an array of buckets. A key's hash helps choose a bucket; equality identifies the exact key inside that bucket.

```text
key -> hash -> bucket index -> compare keys -> value
```

### How lookup works

1. The hash code is computed and additional bit mixing spreads hash values.
2. The bucket index is calculated from the mixed hash.
3. The first entry in that bucket is checked.
4. The stored hash and `equals()` determine whether the key is the same.
5. The value is returned, or the key is reported as absent.

```text
put(key, value)
key.hashCode() -> hash mixing -> bucket -> equals() -> replace or add
```

Putting a duplicate key replaces the existing value instead of storing a second entry. `HashMap` allows one null key; it is placed in bucket `0`. `HashMap` also allows multiple null values.

Average `get` and `put` are $O(1)$ when hashes are distributed well. They are not guaranteed constant time in every situation.

### Collisions
Different keys can map to the same bucket. In modern OpenJDK implementations, a bucket starts as a linked chain and can be transformed into a balanced tree when collisions become large enough and the table is sufficiently large.

Important JDK 8+ implementation thresholds often discussed in interviews are:

- Load factor: `0.75` by default.
- Treeification threshold: `8` entries in one bin.
- Untreeification threshold: `6` entries.
- Minimum table capacity for treeification: `64`; otherwise resizing is preferred.

These are implementation details, not the general `Map` contract. The exact implementation can vary by Java release.

### Resizing
When the number of entries crosses `capacity * loadFactor`, the table grows, usually doubling. Entries are redistributed into the new table. Resizing costs work and temporarily uses more memory, so a sensible initial capacity can reduce repeated growth when the data size is known.

### Key equality contract
If two keys are logically equal, they must return the same `hashCode()`:

```text
key equality -> same hash code -> same lookup path
```

Overriding `equals()` without `hashCode()` can make a logically equal key fail to find an existing map entry. Mutable keys are dangerous: changing fields used by `equals()` or `hashCode()` after insertion can make the entry difficult to find.

## 4. HashSet: Uniqueness Through HashMap

`HashSet` is backed by a hash table conceptually similar to a `HashMap`. Each set element is stored as a key, with an internal dummy value.

When adding an element:

1. The hash chooses a bucket.
2. Existing elements in that bucket are compared.
3. An equal element is rejected as a duplicate.
4. Otherwise, the new element is stored.

Therefore, custom objects in a `HashSet` need a correct and stable `equals()`/`hashCode()` contract. `HashSet` does not promise insertion order; use `LinkedHashSet` when order matters.

## 5. LinkedHashMap and LRU Cache

`LinkedHashMap` combines hash-table lookup with a doubly linked list connecting entries.

- Insertion-order mode remembers insertion order.
- Access-order mode moves an accessed entry to the end.

An LRU cache treats the front as least recently used and the end as most recently used:

```text
least recently used <-> ... <-> most recently used
```

A small cache can use `removeEldestEntry`:

```java
new LinkedHashMap<K, V>(16, 0.75f, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maximumSize;
    }
};
```

This gives average $O(1)$ lookup and update, but the cache is not automatically thread-safe. Concurrent access requires external coordination or a design with suitable concurrency guarantees.

## 6. TreeMap and Comparators

`TreeMap` keeps keys sorted using natural ordering or a supplied `Comparator`. Internally, it is a Red-Black Tree: a balanced binary search tree whose nodes contain keys, values, left/right/parent references, and a red or black color.

```text
sorted key set
       -> Red-Black Tree
       -> get/put/remove in O(log n)
       -> in-order traversal produces sorted iteration
```

A `PriorityQueue` uses heap-based priority ordering rather than maintaining a sorted iteration order. A `TreeMap` is suitable when sorted lookup, range views, floor/ceiling operations, or sorted key iteration are needed.

The comparator must be consistent with the intended key identity. If it returns `0` for two keys, the map treats them as the same key even if `equals()` says otherwise.

`Comparable` puts natural ordering inside a class through `compareTo()`. `Comparator` supplies custom ordering externally through `compare()`, so one class can be sorted by name, age, salary, or another field in different situations.

## 7. Concurrent Collections

### ArrayList versus CopyOnWriteArrayList

`ArrayList` uses a resizable backing array. It is fast for indexed access and ordinary single-threaded work, but not thread-safe for concurrent structural changes. Its fail-fast iterator tracks structural modifications and throws `ConcurrentModificationException` when the collection changes outside the iterator's safe remove operation.

`CopyOnWriteArrayList` is a thread-safe list for read-heavy, write-rare workloads:

- Every add, set, or remove copies the backing array.
- The write is therefore expensive; it is not ideal for frequent updates.
- Iterators read a snapshot and continue without `ConcurrentModificationException`.

The snapshot is not a guarantee that an iteration sees every later update. It guarantees that one iteration uses a stable view of the array captured when the iterator was created.

### `HashMap`
Not thread-safe. Concurrent structural updates require external coordination.

### `Hashtable`
A legacy synchronized map. Its broad synchronization can reduce concurrency, it does not allow null keys or values, and new code usually prefers modern alternatives.

### `ConcurrentHashMap`
Designed for concurrent access. Modern implementations use a combination of volatile state, CAS operations, and localized synchronization around contended bins rather than one lock for the entire map. It does not allow null keys or values.

Its iterators are weakly consistent: they do not throw `ConcurrentModificationException` merely because another thread updates the map, but they are not a frozen snapshot. Compound actions should use atomic methods such as `putIfAbsent`, `computeIfAbsent`, or `merge` rather than separate check-then-act steps.

### Other useful choices

- `Collections.synchronizedMap(...)` wraps a map with synchronization but still requires care during iteration.
- `CopyOnWriteArrayList` is useful when reads greatly outnumber writes; each write copies the backing array.
- `BlockingQueue` implementations coordinate producers and consumers.

## 8. Iterators and Performance

Fail-fast iterators usually detect structural modification and throw `ConcurrentModificationException`, but this is a best-effort bug detector, not a concurrency guarantee. Use `Iterator.remove()` for safe removal during iteration, or use collection methods such as `removeIf`.

Typical complexity:

| Structure | Lookup | Add | Remove | Ordering |
| --- | --- | --- | --- | --- |
| `ArrayList` | index $O(1)$, search $O(n)$ | end amortized $O(1)$ | middle $O(n)$ | insertion |
| `HashMap` | average $O(1)$ | average $O(1)$ | average $O(1)$ | none |
| `TreeMap` | $O(\log n)$ | $O(\log n)$ | $O(\log n)$ | sorted keys |
| `LinkedHashMap` | average $O(1)$ | average $O(1)$ | average $O(1)$ | insertion/access |

Always include memory overhead, ordering, mutation patterns, and thread-safety requirements in an interview comparison.

---

_This concept guide is based on original content by Ben Evans, Martijn Verburg, and other authors of "The Well-Grounded Java Developer" (Manning Publications)._
