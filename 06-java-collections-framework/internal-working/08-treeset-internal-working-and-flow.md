# TreeSet Internal Working in Java

Unlike `HashSet` and `LinkedHashSet`, **`TreeSet` does not use hashing**. It stores elements in a **sorted, self-balancing binary search tree (Red-Black Tree)** by delegating everything to an internal **`NavigableMap`** (which defaults to `TreeMap`).

## 1. Core Data Structure

```java
public class TreeSet<E> extends AbstractSet<E>
    implements NavigableSet<E>, Cloneable, java.io.Serializable {

    // 1. Backing NavigableMap (default: TreeMap)
    private transient NavigableMap<E, Object> m;

    // 2. Same shared dummy value used by HashSet
    private static final Object PRESENT = new Object();

    // Default constructor: uses natural ordering (Comparable)
    public TreeSet() {
        this(new TreeMap<E, Object>());
    }

    // Custom ordering constructor
    public TreeSet(Comparator<? super E> comparator) {
        this(new TreeMap<>(comparator));
    }

    public boolean add(E e) {
        return m.put(e, PRESENT) == null;
    }

    public boolean remove(Object o) {
        return m.remove(o) == PRESENT;
    }

    public boolean contains(Object o) {
        return m.containsKey(o);
    }
}
```

## 2. How Elements Are Stored (Visual Diagram)

```text
TreeSet<Integer> scores = new TreeSet<>();
scores.add(40);
scores.add(20);
scores.add(60);
scores.add(10);
scores.add(30);

       TreeSet Internal View                   Backing TreeMap (Red-Black Tree)
  ┌──────────────────────────────┐                     [ 40 | PRESENT ]
  │ private NavigableMap m  ─────┼───────────────────►   /          \
  │ private Object PRESENT       │            [ 20 | PRESENT ]  [ 60 | PRESENT ]
  │   (single dummy object)      │              /          \
  └──────────────────────────────┘     [ 10 | PRESENT ]  [ 30 | PRESENT ]

  Iteration order (in-order traversal): 10 -> 20 -> 30 -> 40 -> 60 (always sorted!)
```

## 3. How `TreeSet` Decides Uniqueness & Order

* **No `hashCode()` or `equals()`:** `TreeSet` relies entirely on **`Comparable.compareTo()`** (natural order) or a **`Comparator.compare()`** passed to the constructor.
* **Duplicate detection:** Two elements are considered duplicates if `compareTo()` / `compare()` returns **`0`**.
* **`null` handling:** Does **not** allow `null` (throws `NullPointerException` when comparing).
* **Custom objects:** If you add a custom class (e.g., `Employee`) without implementing `Comparable` and without passing a `Comparator`, `TreeSet` throws a `ClassCastException` on insert.

## 4. Behind-the-Scenes Flow

* **`add(e)`:** Calls `m.put(e, PRESENT)`. `TreeMap` traverses the Red-Black Tree comparing keys via `compareTo()` / `compare()`:
  * If comparison returns `0` → key already exists → returns `PRESENT` → `add()` returns `false`.
  * Otherwise → inserts a new `Entry` node, rebalances the tree (rotations + recoloring), and returns `null` → `add()` returns `true`.
* **`contains(o)`:** Walks the Red-Black Tree from root to leaf in $O(\log n)$ time.
* **`remove(o)`:** Deletes the matching node, rebalances the tree, and returns `true` if `m.remove(o) == PRESENT`.

## 5. Useful `NavigableSet` Methods (Only in `TreeSet`)

* `first()` / `last()` → smallest / largest element
* `lower(e)` / `higher(e)` → strictly less than / strictly greater than `e`
* `floor(e)` / `ceiling(e)` → less-or-equal / greater-or-equal to `e`
* `subSet(from, to)` / `headSet(to)` / `tailSet(from)` → range views

## 6. Real-Life Use Cases (`TreeSet`: Unique + Always Sorted)

* **Alphabetical Contact List / Directory:** Keeping unique names or tags automatically sorted A–Z whenever someone is added or removed.
* **Live Leaderboard / High Scores:** Storing unique player scores or rankings where you instantly need the top score (`last()`), lowest score (`first()`), or next rank up (`higher()`).
* **Flight / Hotel Price Filters:** Keeping unique available ticket prices sorted low-to-high so you can quickly show "cheapest price" or "prices between ₹3,000 and ₹6,000" (`subSet()`).
* **Calendar / Meeting Slot Scheduler:** Storing sorted unique time slots so you can quickly find the next available slot after a given time (`ceiling()`).

## 7. Quick Comparison: `HashSet` vs `LinkedHashSet` vs `TreeSet`

| Feature | `HashSet` | `LinkedHashSet` | `TreeSet` |
| :--- | :--- | :--- | :--- |
| **Backing Map** | `HashMap` | `LinkedHashMap` | `TreeMap` (Red-Black Tree) |
| **Order** | Unordered | Insertion order | Sorted (natural or `Comparator`) |
| **Duplicate Check** | `hashCode()` + `equals()` | `hashCode()` + `equals()` | `compareTo()` / `compare()` == `0` |
| **`null` Allowed?** | Yes (one) | Yes (one) | No (`NullPointerException`) |
| **Time Complexity** | $O(1)$ avg | $O(1)$ avg | $O(\log n)$ |
| **Best For** | Fast duplicate check | Unique + arrival order | Unique + sorted / range queries |