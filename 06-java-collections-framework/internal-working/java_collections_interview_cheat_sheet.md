# Java Collections — One-Page Interview Cheat Sheet

Quick-revision reference covering internal data structures, ordering, `null` rules, thread safety, iterator semantics, time complexity, and classic interview traps across `Map`, `Set`, `Queue`, and `List`.

---

## 1. Master Comparison Table

### Maps (`java.util` / `java.util.concurrent`)

| Class | Internal Data Structure | Ordering | `null` Key / Value | Thread-Safe | Iterator | Avg / Worst (`get` / `put`) | Classic Interview Trap |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`HashMap`** | Hash table (`Node[]` + linked list / Red-Black Tree when bin $\ge 8$ & capacity $\ge 64$) | Unordered | **1 `null` key**, multiple `null` values | No | Fail-fast | $O(1)$ / $O(\log n)$ | Treeifies at bucket threshold 8; forgets `hashCode()` → duplicate keys in wrong buckets |
| **`LinkedHashMap`** | `HashMap` + **doubly-linked list** (`before`/`after` pointers) | Insertion order (or **access order** if `accessOrder = true`) | **1 `null` key**, multiple `null` values | No | Fail-fast | $O(1)$ / $O(\log n)$ | Override `removeEldestEntry()` for a quick **LRU cache** |
| **`TreeMap`** | **Red-Black Tree** (self-balancing BST) | Sorted (`Comparable` / `Comparator`) | **No `null` keys** (`NPE`), multiple `null` values | No | Fail-fast | $O(\log n)$ / $O(\log n)$ | Uniqueness uses `compareTo() == 0`, **not** `equals()` |
| **`ConcurrentHashMap`** | Hash table + **CAS** (empty bin) + `synchronized` on bucket head node (Java 8+) | Unordered | **No `null` keys or values** (`NPE`) | **Yes** | Weakly consistent | $O(1)$ / $O(\log n)$ | No segment locking in Java 8+; `null` disallowed to avoid ambiguity between "missing" and "mapped to null" |
| **`Hashtable`** | Legacy hash table (`synchronized` on every method) | Unordered | **No `null` keys or values** | Yes (coarse lock) | Fail-fast (`Enumeration` is not) | $O(1)$ / $O(n)$ | Legacy—prefer `ConcurrentHashMap` |

---

### Sets (`java.util`)

| Class | Backing Structure | Ordering | `null` Allowed | Thread-Safe | Iterator | Avg / Worst (`add` / `contains`) | Classic Interview Trap |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`HashSet`** | Backed by `HashMap` (shared dummy `PRESENT` value) | Unordered | **Yes (1 `null`)** | No | Fail-fast | $O(1)$ / $O(\log n)$ | Elements are stored as **keys** in the backing `HashMap` |
| **`LinkedHashSet`** | Extends `HashSet`; package-private constructor creates `LinkedHashMap` (`accessOrder = false`) | Insertion order | **Yes (1 `null`)** | No | Fail-fast | $O(1)$ / $O(\log n)$ | Re-adding an existing duplicate does **not** change its position; remove + re-add moves it to the tail |
| **`TreeSet`** | Backed by `NavigableMap` (`TreeMap`, Red-Black Tree) | Sorted (`Comparable` / `Comparator`) | **No** (`NPE`) | No | Fail-fast | $O(\log n)$ / $O(\log n)$ | Custom objects require `Comparable` or `Comparator`, else `ClassCastException` |

---

### Queues & Deques (`java.util` / `java.util.concurrent`)

| Class | Internal Data Structure | Ordering | `null` Allowed | Thread-Safe | Key Complexity | Classic Interview Trap |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`ArrayDeque`** | Resizable **circular array** (`Object[]`, `head`, `tail`) | FIFO / LIFO | **No** (`NPE`) | No | `offer`/`poll`/`push`/`pop`/`peek`: $O(1)$ amortized | Preferred over legacy `Stack` and `LinkedList` (no node overhead, better cache locality) |
| **`PriorityQueue`** | Flat array **`Object[]`** as **Binary Min-Heap** | Priority (`Comparable` / `Comparator`) | **No** (`NPE`) | No | `offer`/`poll`: $O(\log n)$, `peek`: $O(1)$ | **`for-each` / `toString()` is NOT sorted**—only repeated `poll()` gives priority order |
| **`ArrayBlockingQueue`** | Bounded circular array + **1 `ReentrantLock`** (`notEmpty`, `notFull`) | FIFO (optional fairness) | **No** | **Yes** | `put`/`take`: $O(1)$ (blocks when full/empty) | Single lock means producer and consumer contend with each other |
| **`LinkedBlockingQueue`** | Linked list (optionally bounded) + **2 locks** (`putLock`, `takeLock`) | FIFO | **No** | **Yes** | `put`/`take`: $O(1)$ | Default capacity is `Integer.MAX_VALUE` (risk of `OOM` if unbounded) |
| **`PriorityBlockingQueue`** | Unbounded Binary Min-Heap + 1 `ReentrantLock` | Priority | **No** | **Yes** | `put`: $O(\log n)$ (never blocks) | `put()` never blocks because it grows dynamically |
| **`SynchronousQueue`** | **Zero capacity** (direct thread handoff) | N/A | **No** | **Yes** | Direct handoff | Used internally by `Executors.newCachedThreadPool()` |

---

### Lists (`java.util` / `java.util.concurrent`)

| Class | Internal Data Structure | `null` Allowed | Thread-Safe | Iterator | `get(i)` | `add(e)` (end) | `add(i, e)` (middle) | Classic Interview Trap |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`ArrayList`** | Resizable `Object[]` (lazy init `10`, grows **1.5×**) | Yes | No | Fail-fast | $O(1)$ | $O(1)$ amortized | $O(n)$ (shift) | `list.set()` does **not** increment `modCount` (won't throw `CME`) |
| **`LinkedList`** | Doubly-linked `Node<E>` (`item`, `prev`, `next`) | Yes | No | Fail-fast | $O(n)$ | $O(1)$ | $O(n)$ (lookup) | Implements **both** `List` and `Deque`; high memory overhead & poor cache locality |
| **`CopyOnWriteArrayList`** | `volatile Object[]` copied on every write | Yes | **Yes** | **Snapshot** (no `CME`) | $O(1)$ | $O(n)$ (copies array) | $O(n)$ | Best only for **read-heavy, write-rare** lists; `iterator.remove()` throws `UnsupportedOperationException` |

---

## 2. Queue Method Families

| Operation | Throws Exception | Returns Special Value | Blocks (`BlockingQueue`) | Times Out (`BlockingQueue`) |
| :--- | :--- | :--- | :--- | :--- |
| **Insert** | `add(e)` | `offer(e)` → `false` | `put(e)` | `offer(e, time, unit)` |
| **Remove** | `remove()` | `poll()` → `null` | `take()` | `poll(time, unit)` |
| **Examine** | `element()` | `peek()` → `null` | — | — |

---

## 3. Iterators & Concurrency Semantics

| Type | Examples | Throws `CME`? | Sees Later Writes? | `iterator.remove()`? |
| :--- | :--- | :--- | :--- | :--- |
| **Fail-Fast** | `ArrayList`, `HashMap`, `HashSet`, `TreeSet` | Yes (`modCount != expectedModCount`, best-effort) | No | Yes |
| **Snapshot (Fail-Safe)** | `CopyOnWriteArrayList`, `CopyOnWriteArraySet` | No | No (fixed snapshot) | No (`UnsupportedOperationException`) |
| **Weakly Consistent** | `ConcurrentHashMap`, `ConcurrentLinkedQueue` | No | Maybe | Where supported |

---

## 4. `List.of()` vs `Arrays.asList()` vs `Collections.unmodifiableList()`

| Factory | `add()` / `remove()` | `set()` | `null` Allowed | Backed By Original? |
| :--- | :--- | :--- | :--- | :--- |
| **`Arrays.asList()`** | Throws `UOE` | **Allowed** | Yes | Yes (fixed-size view over array) |
| **`List.of()`** (Java 9+) | Throws `UOE` | Throws `UOE` | **No** (`NPE`) | No (truly immutable) |
| **`Collections.unmodifiableList()`** | Throws `UOE` | Throws `UOE` | Depends on backing list | Yes (read-only view; mutating source mutates view) |

---

## 5. `Comparable` vs `Comparator`

| Feature | `Comparable<T>` (`java.lang`) | `Comparator<T>` (`java.util`) |
| :--- | :--- | :--- |
| **Method** | `compareTo(T o)` | `compare(T o1, T o2)` |
| **Purpose** | Single **natural (default)** order inside class | Multiple **custom** orders outside class |
| **Lambda-Ready?** | No | Yes (`@FunctionalInterface`) |
| **Best Practice** | Use `Integer.compare(a, b)` (avoid `a - b` overflow) | Chain with `.reversed()`, `.thenComparing()`, `.nullsLast()` |

---

## 6. 30-Second "Which One Should I Pick?" Decision Guide

* **Key-value lookup, order doesn't matter** → `HashMap` (single-threaded) / `ConcurrentHashMap` (multi-threaded).
* **Key-value lookup + insertion order / LRU cache** → `LinkedHashMap`.
* **Sorted keys or range queries (`floor`/`ceiling`/`subMap`)** → `TreeMap`.
* **Unique items only** → `HashSet` (fast) / `LinkedHashSet` (arrival order) / `TreeSet` (sorted).
* **FIFO Queue or LIFO Stack** → `ArrayDeque` (single-threaded) / `ArrayBlockingQueue` or `LinkedBlockingQueue` (producer-consumer).
* **Always process highest/lowest priority item first** → `PriorityQueue` (`PriorityBlockingQueue` if thread-safe).
* **Dynamic list with fast random access** → `ArrayList` (`CopyOnWriteArrayList` if multi-threaded & read-heavy).