# LinkedHashMap Internal Working & LRU Cache in Java

`LinkedHashMap` extends `HashMap` and adds a **doubly linked list** running through all of its entries. This gives it $O(1)$ **lookup/insertion** (from `HashMap`) while also maintaining a **predictable iteration order**.

## 1. The Core Data Structure: `LinkedHashMap.Entry<K,V>`

`LinkedHashMap` inherits `Node<K,V>[] table` from `HashMap`, but replaces the node type with its own static inner class `Entry<K,V>`, which adds two extra pointers: **`before`** and **`after`**.

```java
static class Entry<K,V> extends HashMap.Node<K,V> {
    Entry<K,V> before, after; // Doubly linked list pointers for ordering
    Entry(int hash, K key, V value, Node<K,V> next) {
        super(hash, key, value, next);
    }
}
```

### Additional Fields in `LinkedHashMap`:

* **`transient LinkedHashMap.Entry<K,V> head;`** — Points to the **eldest** (least recently inserted/accessed) entry.
* **`transient LinkedHashMap.Entry<K,V> tail;`** — Points to the **youngest** (most recently inserted/accessed) entry.
* **`final boolean accessOrder;`** — Controls the ordering mode:
  * `false` (**default**): **Insertion order** (entries stay in the order they were added).
  * `true`: **Access order** (every `get()` or `put()` on an existing key moves that entry to the `tail`).

> **Two independent linked structures coexist on every node:**
>
> 1. **`next`** (from `HashMap.Node`): Singly linked list inside a hash bucket (for hash collisions).
> 2. **`before` / `after`** (from `LinkedHashMap.Entry`): Doubly linked list across the **entire map** (for iteration order).

## 2. How `HashMap` Calls Back into `LinkedHashMap` (Template Method Pattern)

`LinkedHashMap` does **not** override `put()` or `putVal()`. Instead, it relies on **runtime polymorphism (dynamic method dispatch)** and the **Template Method design pattern**.

In `HashMap.java`, `newNode()` acts as a factory method and three callback hooks are declared as empty no-ops:

```java
// Inside HashMap.java
Node<K,V> newNode(int hash, K key, V value, Node<K,V> next) {
    return new Node<>(hash, key, value, next);
}

// Empty callbacks meant for subclasses like LinkedHashMap
void afterNodeAccess(Node<K,V> p) { }
void afterNodeInsertion(boolean evict) { }
void afterNodeRemoval(Node<K,V> p) { }
```

Because the actual runtime object (`this`) is a `LinkedHashMap`, whenever `HashMap.putVal()` invokes any of those methods, the JVM dispatches the call straight to `LinkedHashMap`'s overridden versions:

```java
// Called when a new node is created in putVal()
Node<K,V> newNode(int hash, K key, V value, Node<K,V> e) {
    LinkedHashMap.Entry<K,V> p = new LinkedHashMap.Entry<>(hash, key, value, e);
    linkNodeLast(p); // Appends p to the tail of the doubly linked list
    return p;
}

// Hook 1: Called when an existing entry is accessed (get/put)
void afterNodeAccess(Node<K,V> e) {
    // If accessOrder == true and e is not already tail:
    // Unlink e from its current position and move it to the tail
}

// Hook 2: Called after a new entry is inserted
void afterNodeInsertion(boolean evict) {
    LinkedHashMap.Entry<K,V> first;
    // If removeEldestEntry(head) returns true, remove the head node!
    if (evict && (first = head) != null && removeEldestEntry(first)) {
        K key = first.key;
        removeNode(hash(key), key, null, false, true);
    }
}

// Hook 3: Called when a node is removed
void afterNodeRemoval(Node<K,V> e) {
    // Unlink e from the doubly linked list (updates e.before.after and e.after.before)
}
```

### Behind the Scenes Flow: `put(key, value)`

```text
map.put(key, value)
  └── HashMap.put()           (inherited by LinkedHashMap)
        └── HashMap.putVal()  (runs core hashing, bucket indexing & collision logic)
              │
              ├── 1. New key? Calls newNode(...)
              │      └── LinkedHashMap.newNode()
              │            └── Creates LinkedHashMap.Entry (with before/after)
              │            └── linkNodeLast(p) -> appends node to tail of doubly-linked list
              │
              ├── 2. Existing key? Updates value, then calls afterNodeAccess(e)
              │      └── LinkedHashMap.afterNodeAccess(e)
              │            └── If accessOrder == true and e != tail:
              │                unlinks e and moves it to the tail (most recently used)
              │
              └── 3. After inserting new key: calls afterNodeInsertion(evict)
                     └── LinkedHashMap.afterNodeInsertion(evict)
                           └── Calls removeEldestEntry(head)
                           └── If true -> HashMap.removeNode(head.key)
                                 └── Calls afterNodeRemoval(head)
                                       └── LinkedHashMap unlinks head from doubly-linked list
```

### Behind the Scenes Flow: `get(key)`

Unlike `put()`, `LinkedHashMap` **does** override `get()` so it can trigger `afterNodeAccess(e)` when `accessOrder == true`:

```java
public V get(Object key) {
    Node<K,V> e;
    if ((e = getNode(key)) == null)
        return null;
    if (accessOrder)
        afterNodeAccess(e); // Moves accessed node to the tail!
    return e.value;
}
```

```text
map.get(key)
  └── LinkedHashMap.get(key)
        ├── 1. Calls inherited HashMap.getNode(key)
        │      └── Computes hash(key) -> locates bucket -> checks node/list/tree
        │      └── If not found, returns null
        │
        ├── 2. If found AND accessOrder == true:
        │      └── Calls LinkedHashMap.afterNodeAccess(e)
        │            └── Unlinks e from current position and moves it to the tail
        │
        └── 3. Returns e.value
```

> **Why this design is so clean:** `HashMap` keeps 100% of the heavy lifting—hashing, bucket indexing, collision handling, treeification, and resizing—in one place without duplicating code, while `LinkedHashMap` only plugs in doubly-linked list maintenance at the exact moments a node is created, accessed, inserted, or removed.

## 3. LRU Cache Implementation Using `LinkedHashMap`

An **LRU (Least Recently Used) Cache** evicts the item that hasn't been used for the longest time when the cache reaches capacity.

With `LinkedHashMap`, you only need **two things**:

1. Pass `accessOrder = true` to the constructor: `super(capacity, 0.75f, true)`.
2. Override `removeEldestEntry(Map.Entry<K,V> eldest)` to return `size() > capacity`.

```java
import java.util.LinkedHashMap;
import java.util.Map;

public class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;

    public LRUCache(int capacity) {
        // initialCapacity, loadFactor, accessOrder = true
        super(capacity, 0.75f, true);
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }

    public static void main(String[] args) {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "A"); // Order: [1]
        cache.put(2, "B"); // Order: [1, 2]
        cache.put(3, "C"); // Order: [1, 2, 3]

        cache.get(1);      // Access 1 -> moves to tail! Order: [2, 3, 1]
        cache.put(4, "D"); // Exceeds capacity 3 -> evicts head (2)! Order: [3, 1, 4]

        System.out.println(cache.keySet()); // Output: [3, 1, 4]
    }
}
```

### Common Follow-Up Interview Questions on `LinkedHashMap` LRU:

1. **Is this thread-safe?**
   * **No.** Like `HashMap`, `LinkedHashMap` is not synchronized. In fact, even a `get()` with `accessOrder = true` is a **structural modification** (it re-links the doubly linked list), so concurrent reads can corrupt the list.
   * For simple thread safety, wrap it with `Collections.synchronizedMap(new LRUCache<>(capacity))`.

2. **Time & Space Complexity:**
   * `get(key)`: $O(1)$ (hash lookup + pointer relink).
   * `put(key, value)`: $O(1)$ (hash insert/update + pointer relink + optional head removal).
   * Space: $O(\text{capacity})$.

3. **What if the interviewer says "don't use `LinkedHashMap`"?**
   * Build it from scratch using:
     * A **`HashMap<K, Node>`** for $O(1)$ key lookup.
     * A custom **Doubly Linked List** (with dummy `head` and `tail` sentinel nodes) to maintain recency in $O(1)$ without null-pointer edge cases.

## `get()` Flow in Access-Order Mode

```mermaid
flowchart LR
    A[get key] --> B[HashMap bucket lookup]
    B --> C[Find matching entry]
    C --> D[afterNodeAccess]
    D --> E[Unlink entry from current position]
    E --> F[Append entry at tail: most recently used]
    F --> G[Return value]
```

## `put()` and Eviction Flow

```mermaid
flowchart LR
    A[put key/value] --> B[HashMap insert or replace]
    B --> C[afterNodeInsertion]
    C --> D{removeEldestEntry says evict?}
    D -->|yes| E[Remove head / eldest entry]
    D -->|no| F[Keep entries]
```