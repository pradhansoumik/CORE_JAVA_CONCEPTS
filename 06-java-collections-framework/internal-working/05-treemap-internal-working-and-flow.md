# TreeMap Internal Working in Java

`TreeMap` (`java.util.TreeMap`) is a **sorted `Map` implementation** backed by a **Red-Black Tree** (a self-balancing Binary Search Tree). Unlike `HashMap` and `LinkedHashMap`, it does **not** use hashing, buckets, `hashCode()`, or load factors—every key is kept in **sorted order** automatically.

## Visual Flow

```mermaid
flowchart TD
    A[put/get key] --> B[Compare with current node]
    B -->|smaller| C[Move left]
    B -->|larger| D[Move right]
    B -->|comparison is zero| E[Existing key position]
    C --> F[Repeat until found/empty]
    D --> F
    F -->|insert| G[Add node]
    G --> H[Rotate/recolor to preserve Red-Black rules]
```


## 1. Core Data Structure: Red-Black Tree

Inside `java.util.TreeMap`, each key-value pair is stored in a static inner class `Entry<K,V>`:

```java
static final class Entry<K,V> implements Map.Entry<K,V> {
    K key;
    V value;
    Entry<K,V> left;    // Smaller keys (compareTo < 0)
    Entry<K,V> right;   // Larger keys  (compareTo > 0)
    Entry<K,V> parent;  // Reference to parent node (for rotations/rebalancing)
    boolean color = BLACK; // RED or BLACK for self-balancing
}
```

### Key Fields in `TreeMap`:
* **`private final Comparator<? super K> comparator;`** — If `null`, uses the key's **natural ordering** (`Comparable.compareTo()`). Otherwise uses the custom `Comparator`.
* **`private transient Entry<K,V> root;`** — Points to the root of the Red-Black Tree.
* **`private transient int size = 0;`** — Number of entries currently in the map.

### Visual Diagram: How `TreeMap` Stores Entries

```text
TreeMap<Integer, String> map = new TreeMap<>();
map.put(40, "Forty");
map.put(20, "Twenty");
map.put(60, "Sixty");
map.put(10, "Ten");
map.put(30, "Thirty");

                         [ 40 : "Forty" ]  (BLACK, root)
                           /          \
        [ 20 : "Twenty" ] (RED)    [ 60 : "Sixty" ] (BLACK)
          /          \
  [ 10 : "Ten" ]  [ 30 : "Thirty" ]
     (BLACK)          (BLACK)

  In-order traversal (keySet / entrySet): 10 -> 20 -> 30 -> 40 -> 60
```

## 2. How `TreeMap` Orders Keys & Checks Duplicates

* **No `hashCode()` / `equals()`:** Ordering and key equality are decided purely by **`Comparable.compareTo()`** or **`Comparator.compare()`**.
* **Duplicate detection:** If `compare(newKey, existingKey) == 0`, the keys are treated as the **same key**—the value is overwritten, and the old value is returned.
* **`null` keys:** **Not allowed** (throws `NullPointerException` when comparing keys with natural ordering).
* **`null` values:** **Allowed** (multiple entries can have `null` values).
* **Custom objects:** Keys must implement `Comparable` or you must pass a `Comparator` to the `TreeMap` constructor; otherwise `put()` throws `ClassCastException`.

## 3. Red-Black Tree Rules (Why It Stays $O(log n)$)

A plain Binary Search Tree can degrade into a linked list ($O(n)$) if keys are inserted in sorted order (e.g., `1, 2, 3, 4, 5`). `TreeMap` prevents this by enforcing Red-Black Tree invariants:

1. Every node is either **RED** or **BLACK**.
2. The **root** is always **BLACK**.
3. No two **RED** nodes can be adjacent (a RED node cannot have a RED parent or child).
4. Every path from a node to its descendant `null` leaves has the **same number of BLACK nodes**.

Whenever an insert or delete violates these rules, `fixAfterInsertion()` / `fixAfterDeletion()` restores balance using **left/right rotations** and **recoloring**, keeping tree height guaranteed at $O(\log n)$.

## 4. practiceset1.Execution Flow of Core Operations

### `put(key, value)`
```text
map.put(key, value)
  ├── 1. If root == null: create root Entry (BLACK), return null
  ├── 2. Walk down from root using comparator (or Comparable.compareTo):
  │      ├── cmp < 0 -> move to left child
  │      ├── cmp > 0 -> move to right child
  │      └── cmp == 0 -> key exists! Overwrite entry.value and return old value
  ├── 3. Attach new Entry (RED) as left or right child of parent
  └── 4. Call fixAfterInsertion(e) -> recolor & rotate to maintain Red-Black balance
```

### `get(key)`
```text
map.get(key)
  └── Calls getEntry(key)
        ├── Starts at root, compares key at each node
        ├── Moves left (cmp < 0) or right (cmp > 0)
        └── Returns entry.value if cmp == 0, else null  [O(log n)]
```

### `remove(key)`
```text
map.remove(key)
  ├── Finds entry via getEntry(key)
  ├── Calls deleteEntry(p)
  │     ├── Replaces node with in-order successor if it has two children
  │     └── Calls fixAfterDeletion() if removed node was BLACK
  └── Returns removed value (or null if key wasn't found)
```

## 5. Useful `NavigableMap` Methods (Only in `TreeMap`)

* `firstKey()` / `lastKey()` — smallest / largest key
* `firstEntry()` / `lastEntry()` — smallest / largest key-value pair
* `lowerKey(k)` / `higherKey(k)` — strictly less than / strictly greater than `k`
* `floorKey(k)` / `ceilingKey(k)` — less-or-equal / greater-or-equal to `k`
* `subMap(from, to)` / `headMap(to)` / `tailMap(from)` — sorted range views
* `descendingMap()` — reverse-order view of the map

## 6. Real-Life Use Cases (`TreeMap`: Sorted Key-Value Pairs)

* **Price Range / Slab Lookup:** Mapping price thresholds or salary brackets to tax rates/discounts where `floorEntry()` finds the exact slab a value falls into.
* **Time-Series / Log Events:** Storing timestamps mapped to events so you can query all events between two dates/times using `subMap(start, end)`.
* **Dictionary / Phone Directory:** Storing words mapped to definitions (or names mapped to phone numbers) in guaranteed alphabetical order.
* **Scheduling / Calendar Apps:** Mapping sorted time slots to meeting details to quickly find the next upcoming meeting (`ceilingEntry()`).

## 7. Quick Comparison: `HashMap` vs `LinkedHashMap` vs `TreeMap`

| Feature | `HashMap` | `LinkedHashMap` | `TreeMap` |
| :--- | :--- | :--- | :--- |
| **Underlying Structure** | Hash table (array + list/tree) | Hash table + doubly-linked list | **Red-Black Tree** |
| **Ordering** | No guaranteed order | Insertion or access order | **Sorted** (`Comparable` / `Comparator`) |
| **Duplicate Key Check** | `hashCode()` + `equals()` | `hashCode()` + `equals()` | `compareTo()` / `compare()` == `0` |
| **`null` Key Allowed?** | Yes (one) | Yes (one) | **No** (`NullPointerException`) |
| **`null` Values Allowed?** | Yes (multiple) | Yes (multiple) | Yes (multiple) |
| **Time Complexity** (`get`/`put`/`remove`) | $O(1)$ avg | $O(1)$ avg | $O(\log n)$ |
| **Thread Safety** | No | No | No |
| **When to Use** | Fast lookup; order doesn't matter | Lookup + predictable order / LRU | Sorted keys or range queries |