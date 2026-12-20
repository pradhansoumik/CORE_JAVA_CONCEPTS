# Java Collections Framework — Concepts

Use this guide to understand **what** each structure is, **why** you might choose it, and **how** it fits a real requirement. Detailed implementation flows are split into individual notes in [Internal Working](internal-working/README.md).

## 1. List

### What
A `List` is an ordered collection that allows duplicates and gives elements an index.

### Why
Choose it when position matters, values may repeat, or you need to access an element by index.

### How to choose

- **`ArrayList`**: default choice for most lists; fast indexed reads and iteration, slower insertion/removal in the middle.
- **`LinkedList`**: supports efficient changes at a known node, but finding that node still requires traversal. It is rarely a better general-purpose list.
- **`CopyOnWriteArrayList`**: thread-safe and suited to many readers with rare writes; writes copy the array and are expensive.

### Real-life example
A playlist preserves song order and may contain the same song more than once. Use an `ArrayList` for ordinary playlist operations; consider `CopyOnWriteArrayList` for a shared list read frequently and changed rarely.

```java
List<String> playlist = new ArrayList<>();
playlist.add("Opening track");
playlist.add("Favorite track");
playlist.add("Favorite track"); // duplicates are allowed
System.out.println(playlist.get(1));
```

**Related interview point:** `Arrays.asList()` creates a fixed-size, array-backed list: `set()` works, but adding/removing does not. `List.of()` creates an unmodifiable list and rejects `null`.

**Internal-working redirect:** Full `ArrayList`, `CopyOnWriteArrayList`, `Arrays.asList()`, `List.of()`, fail-fast iterator, and snapshot details are in [List implementations](internal-working/00-list-implementations.md).

## 2. Map

### What
A `Map<K, V>` stores key-value pairs. Keys are unique; values can repeat.

### Why
Choose it when you need to find a value by a meaningful key rather than scan every element.

### How to choose

- **`HashMap`**: general-purpose key lookup; no iteration-order guarantee.
- **`LinkedHashMap`**: preserves insertion or access order.
- **`TreeMap`**: keeps keys sorted; useful for range and ordered-key operations.
- **`ConcurrentHashMap`**: supports concurrent access and atomic map operations.
- **`Hashtable`**: legacy thread-safe map with coarse-grained synchronization; generally prefer `ConcurrentHashMap` for new concurrent code.

### Real-life example
A student directory maps student IDs to student records. Looking up one ID is direct, while searching an `ArrayList` may require checking every student.

```java
Map<Integer, String> studentsById = new HashMap<>();
studentsById.put(1042, "Samira");
System.out.println(studentsById.get(1042));
```

**Interview focus:** `HashMap` internals, `Hashtable` vs modern map implementations, `ConcurrentHashMap` concurrency, and `LinkedHashMap` insertion/access ordering and LRU cache behavior are major topics. Start with [HashMap internal working and flow](internal-working/01-hashmap-internal-working-and-flow.md), [Hashtable internal working and flow](internal-working/03-hashtable-internal-working-and-flow.md), [ConcurrentHashMap internal working and flow](internal-working/02-concurrent-hashmap-internal-working-and-flow.md), and [LinkedHashMap and LRU cache](internal-working/04-linkedhashmap-lru-cache.md). Run [LinkedHashMapOrderDemo.java](examples/02-linkedhashmap-lru/LinkedHashMapOrderDemo.java) to compare insertion order with access order.

## 3. Set

### What
A `Set` stores unique elements; adding an element considered equal to one already present does not create a duplicate.

### Why
Choose it to enforce uniqueness or quickly test membership.

### How to choose

- **`HashSet`**: uniqueness and membership checks; no order guarantee.
- **`LinkedHashSet`**: uniqueness while preserving insertion order.
- **`TreeSet`**: uniqueness with sorted iteration.

### Real-life example
A registration system can keep a set of email addresses to prevent duplicate sign-ups. If the email value is represented by a custom object, define consistent `equals()` and `hashCode()` behavior.

```java
Set<String> registeredEmails = new HashSet<>();
registeredEmails.add("samira@example.com");
registeredEmails.add("samira@example.com");
System.out.println(registeredEmails.size()); // 1
```

**Internal-working redirect:** See [HashSet](internal-working/06-hashset-internal-working-and-flow.md), [LinkedHashSet](internal-working/07-linkedhashset-internal-working-and-flow.md), or [TreeSet](internal-working/08-treeset-internal-working-and-flow.md) for Set implementations. Review [TreeMap internals](internal-working/05-treemap-internal-working-and-flow.md) for sorted-key behavior and the [HashMap internal working note](internal-working/01-hashmap-internal-working-and-flow.md) for the `equals()`/`hashCode()` contract.

Run [SetMasterDemo.java](examples/03-hashset/SetMasterDemo.java) to compare `HashSet`, `LinkedHashSet`, and `TreeSet` ordering, duplicates, null handling, custom objects, and `NavigableSet` operations.

## 4. Queue

### What
A `Queue` holds elements waiting to be processed. A typical queue processes in FIFO order, while a `PriorityQueue` processes by priority.

### Why
Use a queue to separate submitting work from processing it, or to always select the next item by priority.

### How to choose

- **`ArrayDeque`**: efficient FIFO queue or stack for single-threaded use.
- **`PriorityQueue`**: retrieves the least or highest-priority element according to its ordering; iteration itself is not sorted.
- **`BlockingQueue`**: coordinates producers and consumers across threads.

### Real-life example
A customer-support line can use FIFO ordering. An incident-response system can instead use a `PriorityQueue` so urgent incidents are handled first.

```java
Queue<Integer> urgentFirst = new PriorityQueue<>(Comparator.reverseOrder());
urgentFirst.add(2);
urgentFirst.add(5);
System.out.println(urgentFirst.poll()); // 5
```

See [PriorityQueueDemo.java](examples/04-priority-queue/PriorityQueueDemo.java) and [QueueMasterDemo.java](examples/04-priority-queue/QueueMasterDemo.java). For internals, read [ArrayDeque internals](internal-working/10-arraydeque-internal-working-and-flow.md), [PriorityQueue internals](internal-working/09-priorityqueue-internal-working-and-flow.md), and [BlockingQueue internals](internal-working/11-blockingqueue-internal-working-and-flow.md).

## 5. Comparator

### What
A `Comparator<T>` defines an ordering outside the class being compared.

### Why
Use it when a type needs multiple sort orders, or when you cannot or should not change the type itself.

### How
Provide a comparison rule to `sort()`, `PriorityQueue`, `TreeSet`, or `TreeMap`.

### Real-life example
An employee report may sort the same employees by salary for compensation review and by name for a directory.

```java
employees.sort(Comparator.comparingInt(Employee::salary).reversed());
```

**Interview check:** In a `TreeMap` or `TreeSet`, a comparator result of `0` means the values occupy the same ordering position and are treated as the same key/element. See [Comparator and Comparable](internal-working/12-comparable-comparator.md).

## 6. Comparable

### What
`Comparable<T>` defines a type's natural/default ordering with `compareTo()`.

### Why
Use it when the class has one clear, broadly accepted default order.

### How
Implement `compareTo()` in the class, such as ordering invoices by invoice number. Use a `Comparator` for alternate sort orders.

### Real-life example
A leaderboard may define a player's natural order by score, while separate views can use name or join date.

```java
final class Version implements Comparable<Version> {
    private final int major;

    Version(int major) { this.major = major; }

    @Override
    public int compareTo(Version other) {
        return Integer.compare(major, other.major);
    }
}
```

See [Comparator and Comparable](internal-working/12-comparable-comparator.md) for collection behavior and common ordering pitfalls.

## 7. Other Interview Hotspots

### Hashing contract: `equals()` and `hashCode()`
**What:** `equals()` defines logical equality; `hashCode()` helps hash-based collections locate a bucket.

**Why:** If equal objects have different hash codes, `HashMap` and `HashSet` can fail to find or deduplicate them correctly.

**How:** If `a.equals(b)` is true, `a.hashCode()` must equal `b.hashCode()`. Collisions are allowed for unequal objects.

**Real-life example:** Two separately loaded customer records with the same stable customer ID should compare as the same logical customer when that is the domain's equality rule.

See [the full hashing contract](internal-working/01-hashmap-internal-working-and-flow.md).

### LRU cache with `LinkedHashMap`
**What:** An LRU cache evicts the least recently used entry when it reaches capacity.

**Why:** It keeps recently requested data available while bounding memory.

**How:** Use access-order `LinkedHashMap` and remove the eldest entry when the maximum size is exceeded. Run [LinkedHashMapOrderDemo.java](examples/02-linkedhashmap-lru/LinkedHashMapOrderDemo.java) to see access-order behavior; this class is not thread-safe by itself.

**Real-life example:** A service caches recently used product details to avoid repeating expensive reads.

See [LinkedHashMap and LRU cache](internal-working/04-linkedhashmap-lru-cache.md), run [LinkedHashMapOrderDemo.java](examples/02-linkedhashmap-lru/LinkedHashMapOrderDemo.java), or run [LinkedHashMapLruCacheDemo.java](examples/02-linkedhashmap-lru/LinkedHashMapLruCacheDemo.java).

### Concurrent collections
**What:** Concurrent collections are designed for safe access by multiple threads, with different consistency and performance trade-offs.

**Why:** A regular `HashMap` or `ArrayList` does not become thread-safe merely because several threads share it.

**How:** Choose `ConcurrentHashMap` for concurrent key-value access, `CopyOnWriteArrayList` for read-heavy/rare-write lists, or a suitable [`BlockingQueue`](internal-working/11-blockingqueue-internal-working-and-flow.md) for producer-consumer handoff. Use atomic operations such as `merge()` instead of check-then-act sequences.

**Real-life example:** Multiple request threads can increment shared event counts using `ConcurrentHashMap.merge()`.

See [ConcurrentHashMap internals](internal-working/02-concurrent-hashmap-internal-working-and-flow.md) and run [ConcurrentCollectionsDemo.java](examples/01-hashmap-internals/ConcurrentCollectionsDemo.java).

## Quick Choice Reminder

```text
Need position or duplicates?       -> List
Need lookup by key?                 -> Map
Need uniqueness?                    -> Set
Need work in a processing line?     -> Queue
Need sorted keys/elements?          -> TreeMap / TreeSet
Need a custom ordering?              -> Comparator
Need one natural ordering?           -> Comparable
Need concurrent access?              -> concurrent collection, chosen by workload
```

For a compact comparison of backing structures, ordering, null rules, thread safety, iterators, and complexity, use the [Java Collections one-page interview cheat sheet](internal-working/java_collections_interview_cheat_sheet.md).
