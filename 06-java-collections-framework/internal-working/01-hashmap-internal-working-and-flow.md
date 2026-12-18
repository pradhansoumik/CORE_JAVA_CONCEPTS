# HashMap Internal Working in Java (JDK 8+)

Here is how `HashMap` works under the hood in Java (JDK 8+), broken down by its data structure, `putVal()`, `getNode()`, collision handling, resizing/rehashing, and a quick comparison with `ConcurrentHashMap`.

## 1. The Core Data Structure: `Node<K,V>[] table`

Internally, `HashMap` stores data in an array of buckets called `table`. Each element in this array is a `Node<K,V>`—a static inner class implementing `Map.Entry<K,V>`—which acts as a **singly linked list node**.

```java
static class Node<K,V> implements Map.Entry<K,V> {
    final int hash;    // Cached hash value of the key (avoids recomputing)
    final K key;       // The actual key
    V value;           // The mapped value (mutable when overwritten)
    Node<K,V> next;    // Pointer to the next node in case of a hash collision

    // constructor, getKey(), getValue(), setValue(), hashCode(), equals()...
}
```

### Key points to know about `Node` and `table`:

* **Why `static`?** A `static` inner class does not hold an implicit reference (`this$0`) to the enclosing `HashMap` instance, saving memory per node.

* **Initial Capacity & Load Factor:** By default, `table` is lazily initialized on the first `put()` with a capacity of **16** ($2^4$, or `1 << 4`) and a default load factor of **0.75** (so it resizes when size exceeds $16 \times 0.75 = 12$).

* **Power-of-2 Sizing:** The array length `n` is always a power of 2. This allows `HashMap` to calculate the bucket index using a fast bitwise AND instead of a slower modulo (`%`) operation:

    $$\text{index} = (n - 1) \operatorname{AND} \text{hash}$$

* **Hash Spreading (`hash(Object key)`):** Before indexing, `HashMap` XORs the upper 16 bits of `key.hashCode()` with the lower 16 bits so high bits also participate in small-table index calculations:

  ```java
  static final int hash(Object key) {
      int h;
      return (key == null) ? 0 : (h = key.hashCode()) ^ (h >>> 16);
  }
  ```

* **Treeification (JDK 8+):** If too many keys collide into the same bucket (linked list length reaches `TREEIFY_THRESHOLD = 8` and table capacity is at least `MIN_TREEIFY_CAPACITY = 64`), the bucket converts from a singly linked list of `Node` objects to a Red-Black Tree of `TreeNode` objects ($O(n)$ worst-case lookup improves to $O(\log n)$).

## 2. How `put()` Works (`putVal()` Logic)

Calling `map.put(key, value)` simply delegates to:

```mermaid
flowchart TD
    A[map.put key/value] --> B[hash key]
    B --> C[putVal]
    C --> D[Step 1: initialize table if needed]
    D --> E[Step 2: calculate bucket index]
    E --> F{Step 3: bucket empty?}
    F -->|yes| J[create new Node]
    F -->|no| G[check bucket head, then tree/list]
    G --> H{Step 4: key already exists?}
    H -->|yes| I[replace value; return old value]
    H -->|no| J
    J --> K[Step 5: update size; resize if threshold crossed]
    K --> L[return null for new key]
```

The numbered boxes match the comments in the `putVal()` code below. When a matching key is found, the method returns early with the old value; only a new mapping reaches the size/resize step.

```java
public V put(K key, V value) {
    return putVal(hash(key), key, value, false, true);
}
```

Here is the actual step-by-step flow inside `putVal()`:

```java
final V putVal(int hash, K key, V value, boolean onlyIfAbsent, boolean evict) {
    Node<K,V>[] tab; Node<K,V> p; int n, i;

    // Step 1: Lazy initialization — if table is empty, resize() allocates 16 buckets
    if ((tab = table) == null || (n = tab.length) == 0)
        n = (tab = resize()).length;

    // Step 2: Calculate bucket index i = (n - 1) & hash.
    // If bucket is empty, create a new Node directly and place it there.
    if ((p = tab[i = (n - 1) & hash]) == null)
        tab[i] = newNode(hash, key, value, null);
    else {
        // Step 3: Hash collision! Bucket is already occupied by node p.
        Node<K,V> e; K k;

        // Case 3a: First node in bucket matches our key
        if (p.hash == hash && ((k = p.key) == key || (key != null && key.equals(k))))
            e = p;
        // Case 3b: Bucket is already converted to a Red-Black Tree
        else if (p instanceof TreeNode)
            e = ((TreeNode<K,V>)p).putTreeVal(this, tab, hash, key, value);
        // Case 3c: Walk the singly linked list
        else {
            for (int binCount = 0; ; ++binCount) {
                if ((e = p.next) == null) {
                    // Reached the end without finding the key: append new Node
                    p.next = newNode(hash, key, value, null);
                    // Convert to Red-Black Tree if threshold (8) is reached
                    if (binCount >= TREEIFY_THRESHOLD - 1)
                        treeifyBin(tab, hash);
                    break;
                }
                // Found existing key in the list
                if (e.hash == hash && ((k = e.key) == key || (key != null && key.equals(k))))
                    break;
                p = e;
            }
        }

        // Step 4: Key already existed (e != null) — replace value & return OLD value
        if (e != null) {
            V oldValue = e.value;
            if (!onlyIfAbsent || oldValue == null)
                e.value = value;
            afterNodeAccess(e); // Hook used by LinkedHashMap
            return oldValue;
        }
    }

    // Step 5: New entry added — increment modCount (for fail-fast iterators) & size
    ++modCount;
    if (++size > threshold)
        resize(); // Doubles capacity & rehashes entries
    afterNodeInsertion(evict); // Hook used by LinkedHashMap (e.g., LRU eviction)
    return null; // No previous value existed
}
```

### Notice how `put()` returns the old value:

* When a new key is inserted, `putVal()` skips Step 4 and returns `null`.
* When an existing key is found, `e` points to that node; Step 4 saves `oldValue = e.value`, overwrites `e.value = value`, and returns `oldValue`.

### Follow the diagram with one key

```java
Map<String, Integer> stock = new HashMap<>();
stock.put("tea", 4);                  // Steps 1-3: create a new mapping; returns null
Integer previous = stock.put("tea", 7); // Step 4: replace value; returns 4
Integer current = stock.get("tea");   // get flow: find node, then read value 7
```

The same key selects the same bucket. `putVal()` finds the existing mapping, updates its `value`, and returns the previous value. `get()` later follows its lookup flow and returns the updated value.

## 3. How `get()` Works (`getNode()` Logic)

Calling `map.get(key)` delegates to `getNode()`:

```mermaid
flowchart TD
    A[map.get key] --> B[getNode]
    B --> C[Step 1: check table and select bucket]
    C --> D{bucket has first node?}
    D -->|no| H[return null]
    D -->|yes| E[Step 2: compare first node hash and key]
    E --> F{match?}
    F -->|yes| I[return node.value]
    F -->|no| G[Step 3: search tree or follow next links]
    G --> J{matching node found?}
    J -->|yes| I
    J -->|no| H
```

The steps match the comments in the `getNode()` implementation below: check the table/bucket, test the first node, then search collisions only when they exist.

```java
public V get(Object key) {
    Node<K,V> e;
    return (e = getNode(key)) == null ? null : e.value;
}
```

Inside `getNode()`, the lookup mirrors `putVal()` without any mutation:

```java
final Node<K,V> getNode(Object key) {
    Node<K,V>[] tab; Node<K,V> first, e; int n, hash; K k;

    // Step 1: Check table is not null/empty AND bucket at (n - 1) & hash is not null
    if ((tab = table) != null && (n = tab.length) > 0 &&
        (first = tab[(n - 1) & (hash = hash(key))]) != null) {

        // Step 2: Always check the FIRST node in the bucket first (fast path)
        if (first.hash == hash &&
            ((k = first.key) == key || (key != null && key.equals(k))))
            return first;

        // Step 3: If there are more nodes (collision), traverse them
        if ((e = first.next) != null) {
            // Case 3a: Bucket is a Red-Black Tree
            if (first instanceof TreeNode)
                return ((TreeNode<K,V>)first).getTreeNode(hash, key);

            // Case 3b: Bucket is a linked list — walk until match or null
            do {
                if (e.hash == hash &&
                    ((k = e.key) == key || (key != null && key.equals(k))))
                    return e;
            } while ((e = e.next) != null);
        }
    }
    return null; // Not found
}
```

### Simple flow of `get(key)`:

1. Compute `hash(key)`.
2. Check if `table` exists and locate the bucket at index `(table.length - 1) & hash`.
3. If the bucket is empty, return `null`.
4. Compare the **first node** using a 3-part check:
   * `node.hash == hash` (fast `int` check—avoids expensive `equals()` on mismatches)
   * `node.key == key` (reference equality—handles `null` keys too)
   * `key != null && key.equals(node.key)` (logical equality)
5. If it doesn't match and there's a `next` node:
   * If it's a `TreeNode`, search the Red-Black Tree ($O(\log n)$).
   * Otherwise, loop through the linked list until found or `next == null`.
6. Return `e.value` if found, otherwise `null`.

Because `putVal()` updates `e.value` in place when a key is overwritten, `get()` immediately returns the newly replaced value.

---

## 4. Hash Collisions & Handling

A **hash collision** occurs when two *different* keys produce the same bucket index:

$$(n - 1) \operatorname{AND} \text{hash}(k_1) = (n - 1) \operatorname{AND} \text{hash}(k_2)$$

This can happen either because `k1.hashCode() == k2.hashCode()` or because their lower bits match after masking with $(n - 1)$.

### How `HashMap` resolves collisions (Separate Chaining):

1. **Linked List (Default):** Each bucket starts as a singly linked list of `Node<K,V>` objects. In JDK 8+, new colliding nodes are **appended to the tail** (JDK 7 inserted at the head, which could cause infinite loops during concurrent resizing).
2. **Treeification (`TREEIFY_THRESHOLD = 8`):** When a single bucket's linked list grows to 8 nodes:
   * If `table.length < 64` (`MIN_TREEIFY_CAPACITY`), `HashMap` calls `resize()` **instead** of treeifying—doubling the array usually spreads the keys out and resolves the collision cheaply.
   * If `table.length >= 64`, the bucket converts to a **Red-Black Tree** (`TreeNode`), reducing worst-case lookup from $O(n)$ to $O(\log n)$.
3. **Untreeification (`UNTREEIFY_THRESHOLD = 6`):** During a `resize()` or `remove()`, if a tree bin shrinks to 6 or fewer nodes, it converts back to a simple linked list to save memory and tree-balancing overhead.

> **Why `equals()` & `hashCode()` contract matters:**
> * Equal keys (`k1.equals(k2) == true`) **must** have the same `hashCode()`, otherwise `get()` may look in the wrong bucket and return `null`.
> * Poor `hashCode()` (e.g., always returning a constant like `1`) forces every entry into the same bucket, degrading performance to $O(\log n)$ (or $O(n)$ if capacity $< 64$).

---

## 5. Resizing & Rehashing (`resize()`)

When `size > threshold` (where $\text{threshold} = \text{capacity} \times \text{loadFactor}$), `HashMap` doubles its bucket array capacity (`newCap = oldCap << 1`) and redistributes existing entries into the new array.

### Why rehashing is required
Because the bucket index depends on `n` ($(n - 1) \operatorname{AND} \text{hash}$), doubling `n` adds one more bit to the mask. Every node must be placed into its correct bucket in the new array so `get()` can still find it.

### The JDK 8 Bitmask Optimization (No Full Re-hashing!)
Instead of recomputing `hash(key)` and `(newCap - 1) & hash` for every node, JDK 8 checks only **one single bit**—the bit at position `oldCap` (`e.hash & oldCap`):

* **If `(e.hash & oldCap) == 0`:** The node stays at the **exact same index** `j`.
* **If `(e.hash & oldCap) != 0`:** The node moves to index **`j + oldCap`**.

#### Quick Example ($16 \rightarrow 32$):
* `oldCap = 16` (`10000` in binary), `oldMask = 15` (`01111`)
* `newCap = 32` (`100000` in binary), `newMask = 31` (`11111`)
* The only new bit participating in the index is the 5th bit (`10000`, which equals `oldCap`):
  * If that bit is `0`, index stays `j` (e.g., bucket `3` stays `3`).
  * If that bit is `1`, index becomes `j + 16` (e.g., bucket `3` moves to `19`).

### High/Low List Split (Order Preserved)
During `resize()`, each bucket's linked list is split into two sub-lists while preserving node order:
* **`loHead` / `loTail`:** Placed into `newTab[j]`
* **`hiHead` / `hiTail`:** Placed into `newTab[j + oldCap]`

> **Cost of `resize()`:** Rehashing is an $O(n)$ operation. If you know the approximate number of entries in advance, initialize `HashMap` with the right capacity (e.g., `expectedSize / 0.75 + 1`, or use `HashMap.newHashMap(expectedSize)` in JDK 19+) to avoid repeated resizing.

---

## 6. `HashMap` vs `ConcurrentHashMap` (Quick Comparison)

| Feature | `HashMap` | `ConcurrentHashMap` (JDK 8+) |
| :--- | :--- | :--- |
| **Thread Safety** | **No** (not synchronized) | **Yes** (thread-safe for concurrent read/write) |
| **Locking Mechanism** | None | **Lock-free reads** (`volatile`); fine-grained **CAS + `synchronized` per bucket head** on writes |
| **`null` Keys / Values** | Allows **1 `null` key** and **multiple `null` values** | **Neither `null` keys nor `null` values** (throws `NullPointerException` to avoid ambiguity in concurrent lookups) |
| **Iterators** | **Fail-fast** (throws `ConcurrentModificationException` on structural modification) | **Weakly consistent** (never throws `ConcurrentModificationException`; reflects updates made at or after creation) |
| **Performance** | Slightly faster in single-threaded code (no synchronization/volatile overhead) | High concurrency throughput; scales well across multiple threads |
| **Best Use Case** | Single-threaded code or local variables confined to one thread | Shared caches, counters, and state accessed by multiple threads |