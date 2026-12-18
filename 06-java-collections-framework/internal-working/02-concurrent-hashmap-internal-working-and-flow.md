# ConcurrentHashMap Internal Working in Java (JDK 8+)

In JDK 8+, `ConcurrentHashMap` dropped the older JDK 7 **Segment-based locking** architecture in favor of a design very similar to `HashMap`, combining **lock-free reads**, **Compare-And-Swap (CAS)** for empty buckets, and **fine-grained `synchronized` locking on individual bucket heads**.

## 1. The Core Data Structure: `volatile Node<K,V>[] table`

Like `HashMap`, `ConcurrentHashMap` uses an array of buckets (`table`), where each bucket holds a singly linked list of `Node<K,V>` objects (or a Red-Black Tree when collisions grow large).

The critical difference is **visibility across threads**:

```java
static class Node<K,V> implements Map.Entry<K,V> {
    final int hash;
    final K key;
    volatile V val;           // volatile: writes are immediately visible to readers
    volatile Node<K,V> next;  // volatile: safe traversal without locking
    // ...
}
```

### Key structural fields:
* **`transient volatile Node<K,V>[] table;`** — Always a power of 2, lazily initialized on first `put()`.
* **`private transient volatile Node<K,V>[] nextTable;`** — Non-null only during resizing; holds the new doubled array.
* **`private transient volatile int sizeCtl;`** — Control flag for initialization and resizing:
  * `0`: Default (uninitialized).
  * `-1`: Table is currently being initialized by a thread.
  * `< -1`: Resizing is in progress (`-(1 + number of active resizing threads)`).
  * `> 0`: Either the initial capacity to use (before init) or the next resize threshold (after init).

### Special Marker Nodes
To coordinate concurrent threads without global locks, `ConcurrentHashMap` uses special subclasses of `Node<K,V>` with negative hashes:
* **`ForwardingNode` (`hash = MOVED = -1`):** Placed in a bucket whose entries have already been moved to `nextTable` during resizing. Directs readers to `nextTable` and invites writers to help finish resizing.
* **`TreeBin` (`hash = TREEBIN = -2`):** Wraps the root of a Red-Black Tree bucket (contains a lightweight read/write lock state for tree rotations).
* **`ReservationNode` (`hash = RESERVED = -3`):** Used temporarily during `computeIfAbsent()` / `compute()`.

---

## 2. How `put()` Works (`putVal()` Logic)

Calling `map.put(key, value)` delegates to `putVal(key, value, false)`:

```java
public V put(K key, V value) {
    return putVal(key, value, false);
}
```

### Step-by-step flow inside `putVal()`:
1. **Null Check:** If `key == null || value == null`, immediately throws `NullPointerException`.
2. **Spread Hash:** Computes `int hash = spread(key.hashCode())`:
   ```java
   static final int spread(int h) {
       // XOR upper 16 bits and clear sign bit (HASH_BITS = 0x7fffffff)
       // Normal node hashes are always >= 0 so negative hashes are reserved for special nodes
       return (h ^ (h >>> 16)) & HASH_BITS;
   }
   ```
3. **Infinite Retry Loop (`for (Node<K,V>[] tab = table;;)`)**:
   * **Case A: Table is uninitialized** (`tab == null || tab.length == 0`)  
     Calls `initTable()`, which uses CAS on `sizeCtl` (setting it to `-1`) so only **one** thread allocates the initial array while others call `Thread.yield()`.
   * **Case B: Target bucket is empty** (`(f = tabAt(tab, i)) == null`)  
     Uses **lock-free CAS** (`casTabAt(tab, i, null, new Node<>(hash, key, value))`) to insert the node. If successful, breaks out of the loop—**no lock acquired!** If another thread beat it, the loop retries.
   * **Case C: Bucket is currently being resized** (`f.hash == MOVED`)  
     This thread doesn't wait idly—it calls **`helpTransfer(tab, f)`** to cooperatively help migrate remaining buckets to `nextTable`, then retries.
   * **Case D: Hash collision (bucket already occupied)**  
     Acquires a monitor lock **only on the bucket head node** (`synchronized (f)`):
     * Double-checks `tabAt(tab, i) == f` (in case another thread changed the head before the lock was acquired).
     * **If `f.hash >= 0` (Linked List):** Walks the list. If the key exists, updates `e.val = value` (saving `oldVal`); otherwise appends a new `Node` at the tail and counts `binCount`.
     * **If `f instanceof TreeBin` (Red-Black Tree):** Calls `putTreeVal(hash, key, value)`.
     * **Treeification check:** After releasing the lock, if `binCount >= TREEIFY_THRESHOLD` (8), calls `treeifyBin(tab, i)`.
4. **Update Count & Check Resize:** Calls `addCount(1L, binCount)` to increment the size using a striped counter (`CounterCell[]` to reduce contention) and trigger `transfer()` if `size >= sizeCtl`.
5. **Return:** Returns `oldVal` (or `null` if newly inserted).

---

## 3. How `get()` Works (Lock-Free Reads)

`get(Object key)` acquires **zero locks**—not even `synchronized`. It relies entirely on `volatile` reads (`tabAt()` uses `Unsafe`/`VarHandle` acquire semantics).

```java
public V get(Object key) {
    Node<K,V>[] tab; Node<K,V> e, p; int n, eh; K ek;
    int h = spread(key.hashCode()); // Throws NPE if key is null

    if ((tab = table) != null && (n = tab.length) > 0 &&
        (e = tabAt(tab, (n - 1) & h)) != null) {

        // 1. Fast path: check first node in the bucket
        if ((eh = e.hash) == h) {
            if ((ek = e.key) == key || (ek != null && key.equals(ek)))
                return e.val;
        }
        // 2. Special node (eh < 0): either ForwardingNode (redirect to nextTable)
        //    or TreeBin (search the Red-Black Tree)
        else if (eh < 0)
            return (p = e.find(h, key)) != null ? p.val : null;

        // 3. Linked list traversal
        while ((e = e.next) != null) {
            if (e.hash == h &&
                ((ek = e.key) == key || (ek != null && key.equals(ek))))
                return e.val;
        }
    }
    return null;
}
```

Because `Node.val` and `Node.next` are `volatile`, reads always observe the latest committed value without blocking concurrent writers.

---

## 4. Cooperative Resizing (`transfer()` & `helpTransfer()`)

Resizing in `ConcurrentHashMap` is **multi-threaded and cooperative**:
1. When a thread triggers a resize, it allocates `nextTable` (size `n << 1`).
2. The bucket range `[0, n)` is divided into **strides** (minimum `MIN_TRANSFER_STRIDE = 16` buckets per chunk).
3. Each thread claims a stride (working backwards from the end of `table`) and migrates its buckets to `nextTable` using the same JDK 8 bitmask split (`(e.hash & n) == 0` stays at `i`, otherwise moves to `i + n`).
4. Once a bucket is migrated, the old slot in `table` is replaced with a **`ForwardingNode`** pointing to `nextTable`.
5. Any **reader** hitting a `ForwardingNode` is transparently forwarded to `nextTable`.
6. Any **writer** hitting a `ForwardingNode` calls `helpTransfer()` to grab the next available stride and help finish the resize faster.

---

## 5. `HashMap` vs `ConcurrentHashMap` Summary

| Feature | `HashMap` | `ConcurrentHashMap` (JDK 8+) |
| :--- | :--- | :--- |
| **Thread Safety** | Not thread-safe | Thread-safe |
| **Read Locking** | None | **Lock-free** (`volatile` reads) |
| **Write Locking** | None | **CAS** (empty bucket) + **`synchronized` on bucket head** (collision) |
| **Resizing** | Single-threaded (`resize()`) | **Cooperative multi-threaded** (`transfer()` / `helpTransfer()`) |
| **`null` Keys / Values** | 1 `null` key, multiple `null` values | **Disallowed** (`NullPointerException`) |
| **Size Counting** | Simple `int size` | Striped counter (`baseCount` + `CounterCell[]`) |
| **Iterators** | Fail-fast (`ConcurrentModificationException`) | Weakly consistent |