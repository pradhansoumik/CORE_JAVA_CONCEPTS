# LinkedHashMap and LRU Cache Internals

## Source Checked

Oracle JDK 17.0.9: `java.base/java/util/LinkedHashMap.java`; key hooks include `newNode()`, `afterNodeAccess()`, and `afterNodeInsertion()`.

## Two Structures, One Map

`LinkedHashMap` keeps the hash table behavior inherited from `HashMap` and adds `before`/`after` links between entries.

```text
Hash table: key -> bucket -> entry
Linked order: head <-> entry <-> entry <-> tail
```

- In insertion-order mode, entries join the linked order when inserted.
- In access-order mode, a successful access moves the entry to the tail (most recently used).
- A cache can evict the head (least recently used) once its size exceeds a limit.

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

This is the actual JDK design point: the normal map lookup finds the node, then `afterNodeAccess()` repairs the linked order if access-order mode is enabled.

## `put()` and Eviction Flow

```mermaid
flowchart LR
    A[put key/value] --> B[HashMap insert or replace]
    B --> C[afterNodeInsertion]
    C --> D{removeEldestEntry says evict?}
    D -->|yes| E[Remove head / eldest entry]
    D -->|no| F[Keep entries]
```

A bounded LRU cache can override `removeEldestEntry()`:

```java
class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int limit;

    LruCache(int limit) {
        super(16, 0.75f, true); // true means access order
        this.limit = limit;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > limit;
    }
}
```

Example trace with a capacity of two:

```text
put A, put B       -> [A, B]       (A is eldest)
get A              -> [B, A]       (A becomes most recently used)
put C              -> [B, A, C]    -> evict B
```

Lookup/update is average $O(1)$; linked-list operations maintain order in $O(1)$. `LinkedHashMap` is not thread-safe by itself. Synchronize or use a cache implementation designed for concurrent use if multiple threads access it.
