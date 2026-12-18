# Hashtable Internal Working in Java

`Hashtable` (`java.util.Hashtable`) is a legacy, thread-safe hash table implementation introduced in **JDK 1.0** (before the Java Collections Framework). While it is still part of the JDK, it has been largely superseded by `HashMap` (for single-threaded use) and `ConcurrentHashMap` (for concurrent use).

---

## 1. The Core Data Structure: `Entry<?,?>[] table`

Internally, `Hashtable` stores entries in an array of `Entry` objects, where each entry is a node in a **singly linked list** (separate chaining).

```java
private static class Entry<K,V> implements Map.Entry<K,V> {
    final int hash;      // Key's hashCode()
    final K key;         // The actual key
    V value;             // The mapped value
    Entry<K,V> next;     // Pointer to the next entry in the bucket
    // ...
}
```

### Key differences from `HashMap`:
* **Default Initial Capacity:** **11** (not 16) with a default load factor of **0.75** (threshold = $\lfloor 11 \times 0.75 \rfloor = 8$).
* **Growth Formula:** When resizing, capacity becomes:
  $$\text{newCapacity} = (\text{oldCapacity} \times 2) + 1$$
  *(This avoids powers of 2, aiming to reduce clustering with the modulo operator.)*
* **Index Calculation:** Uses the **modulo (`%`)** operator after clearing the sign bit (`0x7FFFFFFF`) to ensure a non-negative index:
  $$\text{index} = (\text{hash} \ \& \ \text{0x7FFFFFFF}) \ \% \ \text{table.length}$$
* **No Treeification:** Unlike `HashMap` and `ConcurrentHashMap` (JDK 8+), colliding buckets **always remain singly linked lists** ($O(n)$ worst-case lookup).
* **No `null` Keys or Values:** Calling `put(null, v)` or `put(k, null)` throws a `NullPointerException`.

---

## 2. How `put()` Works (Synchronized at Method Level)

In `Hashtable`, the **entire `put()` method is `synchronized`**, meaning only **one thread** can execute `put()`, `get()`, or any other synchronized method on the `Hashtable` instance at a time.

```java
public synchronized V put(K key, V value) {
    // 1. Reject null values immediately
    if (value == null) {
        throw new NullPointerException();
    }

    // 2. Compute hash & bucket index (throws NPE if key is null)
    Entry<?,?> tab[] = table;
    int hash = key.hashCode();
    int index = (hash & 0x7FFFFFFF) % tab.length;

    @SuppressWarnings("unchecked")
    Entry<K,V> entry = (Entry<K,V>)tab[index];

    // 3. Walk the linked list to check if key already exists
    for(; entry != null ; entry = entry.next) {
        if ((entry.hash == hash) && entry.key.equals(key)) {
            V old = entry.value;
            entry.value = value; // Replace value in place
            return old;          // Return previous value
        }
    }

    // 4. Key not found: add new Entry (inserts at the HEAD of the list)
    addEntry(hash, key, value, index);
    return null;
}
```

*Note: Inside `addEntry()`, if `count >= threshold`, it triggers `rehash()` before inserting the new entry at the **head** of the bucket list.*

---

## 3. How `get()` Works

Like `put()`, `get()` is also **`synchronized` on the entire `Hashtable` instance**—blocking both concurrent readers and writers.

```java
@SuppressWarnings("unchecked")
public synchronized V get(Object key) {
    Entry<?,?> tab[] = table;
    int hash = key.hashCode(); // Throws NPE if key is null
    int index = (hash & 0x7FFFFFFF) % tab.length;

    // Walk the linked list in the bucket
    for (Entry<?,?> e = tab[index] ; e != null ; e = e.next) {
        if ((e.hash == hash) && e.key.equals(key)) {
            return (V)e.value;
        }
    }
    return null; // Not found
}
```

---

## 4. Resizing & Rehashing (`rehash()`)

When `count >= threshold`, `rehash()` runs:

1. Calculates `newCapacity = (oldCapacity << 1) + 1`.
2. Allocates a new `Entry[newCapacity]` array.
3. Loops through every bucket and every `Entry` in the old table.
4. Recomputes the new index using modulo: `int index = (e.hash & 0x7FFFFFFF) % newCapacity`.
5. Inserts each entry at the **head** of its new bucket list (which reverses the relative order of colliding entries).

Because `rehash()` runs inside a `synchronized` method, **all other reads and writes are completely blocked** until rehashing finishes.

---

## 5. Why `Hashtable` is Considered Legacy

1. **Coarse-grained Locking (Performance Bottleneck):** Every method (`get`, `put`, `remove`, `size`) locks the entire `this` object. Under high concurrency, threads spend most of their time waiting for the lock.
2. **No Treeification:** Heavy hash collisions degrade lookups to $O(n)$ instead of $O(\log n)$.
3. **Slower Modulo Indexing:** `%` is slower than the bitwise `&` used in power-of-2 tables (`HashMap` / `ConcurrentHashMap`).
4. **Inconsistent Enumeration:** Its legacy `Enumeration` (`keys()` / `elements()`) is not fail-fast, whereas its `entrySet()` / `keySet()` iterators are fail-fast.

---

## 6. Side-by-Side: `Hashtable` vs `HashMap` vs `ConcurrentHashMap`

| Feature | `Hashtable` (Legacy) | `HashMap` | `ConcurrentHashMap` (JDK 8+) |
| :--- | :--- | :--- | :--- |
| **Introduced** | JDK 1.0 | JDK 1.2 | JDK 1.5 (redesigned in JDK 8) |
| **Thread Safety** | **Yes** (method-level `synchronized`) | **No** | **Yes** (lock-free reads + CAS / per-bucket `synchronized`) |
| **Locking Granularity** | **Entire map** (blocks all reads & writes) | None | **Single bucket head** on writes; **lock-free** reads |
| **Default Capacity** | `11` (grows as $2n + 1$) | `16` (always power of 2, grows as $2n$) | `16` (always power of 2, grows as $2n$) |
| **Index Calculation** | `(hash & 0x7FFFFFFF) % n` | `(n - 1) & hash` | `(n - 1) & hash` |
| **Collision Structure** | Linked List only ($O(n)$ worst case) | Linked List → Red-Black Tree ($O(\log n)$) | Linked List → Red-Black Tree ($O(\log n)$) |
| **`null` Keys / Values** | **Disallowed** (`NullPointerException`) | 1 `null` key, multiple `null` values | **Disallowed** (`NullPointerException`) |
| **Iterator Type** | Fail-fast (`Iterator`); non-fail-fast (`Enumeration`) | Fail-fast | Weakly consistent |
| **When to Use** | Avoid in new code | Single-threaded code | Multi-threaded / high-concurrency code |