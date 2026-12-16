# ConcurrentHashMap Internals

## Source Checked

Oracle JDK 17.0.9: `java.base/java/util/concurrent/ConcurrentHashMap.java`; key methods include `get()`, `putVal()`, `tabAt()`, `casTabAt()`, and transfer helpers.

## Mental Model

ConcurrentHashMap is not one giant synchronized map. JDK 17 combines volatile reads, CAS for uncontended empty bins, and localized synchronization when modifying an occupied bin.

### `get(key)` flow

```mermaid
flowchart LR
    A[Key] --> B[spread hash]
    B --> C[volatile table/bucket read]
    C --> D{First node matches?}
    D -->|yes| E[Return value]
    D -->|tree bin| F[Search tree]
    D -->|chain| G[Follow next nodes]
    G --> H{Hash and equals match?}
    H -->|yes| E
    H -->|no| G
    H -->|no node| I[Return null]
```

The JDK 17 `get()` path does not acquire a map-wide lock. It checks the first node, then searches a chain or special bin as needed.

### `put(key, value)` flow

```mermaid
flowchart TD
    A[Reject null key/value] --> B[Spread hash]
    B --> C{Table initialized?}
    C -->|no| D[Initialize table]
    C -->|yes| E[Read target bin]
    D --> E
    E -->|empty| F[CAS new node into bin]
    E -->|forwarding node| G[Help transfer during resize]
    E -->|occupied| H[Synchronize on bin head]
    H --> I[Recheck bin; traverse chain or tree]
    I -->|equal key| J[Replace value or preserve existing]
    I -->|new key| K[Append/insert new node]
    F --> L[Update count]
    K --> L
    J --> M[Return old value]
    L --> N[Resize may be coordinated]
```

## Why Null Is Prohibited

`ConcurrentHashMap` rejects both null keys and null values. A `get()` returning null can therefore unambiguously mean that no mapping was observed, which is useful when operations race.

## Atomic Per-Key Operations

Prefer one atomic map method over a check-then-act sequence:

```java
counts.merge("requests", 1, Integer::sum);
cache.computeIfAbsent(userId, this::loadUser);
map.putIfAbsent(key, initialValue);
```

These operations make the per-key update atomic. A sequence of multiple separate map calls is not automatically one transaction.

## Compared With Other Maps

| Type | Thread safety | Null keys/values | Typical coordination |
| --- | --- | --- | --- |
| `HashMap` | No | One null key; null values allowed | Caller coordinates shared mutation |
| `Hashtable` | Synchronized legacy type | Neither allowed | Broad synchronization |
| `ConcurrentHashMap` | Concurrent operations | Neither allowed | CAS plus localized bin coordination |

Its iterators are weakly consistent: concurrent changes do not make iteration a fixed snapshot and do not generally cause `ConcurrentModificationException`.
