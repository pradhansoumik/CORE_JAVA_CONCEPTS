# Iterators and Fail-Fast Behavior

## Source Checked

Oracle JDK 17.0.9: iterator implementations in `ArrayList`, `HashMap`, and snapshot iterator implementation in `CopyOnWriteArrayList`.

## Fail-Fast Iterators

`ArrayList` and many standard collection iterators capture a structural modification count when created. If they later detect an unexpected structural change, they may throw `ConcurrentModificationException`.

```mermaid
sequenceDiagram
    participant I as Iterator
    participant L as List
    I->>L: capture modification count
    L->>L: external add/remove changes structure
    I->>L: next()
    L-->>I: count differs
    I-->>I: fail-fast exception (best effort)
```

Fail-fast is a bug-detection aid, not a synchronization guarantee. Do not rely on it for thread safety.

### Safe removal during iteration

Use the iterator's own `remove()` after `next()`, or use `removeIf()` when it expresses the intent clearly:

```java
Iterator<Integer> iterator = values.iterator();
while (iterator.hasNext()) {
    if (iterator.next() < 0) {
        iterator.remove();
    }
}
```

### Snapshot and weakly consistent iterators

- `CopyOnWriteArrayList` iterators capture an array snapshot. They do not see later changes and do not fail fast because of them.
- `ConcurrentHashMap` iterators are weakly consistent. They can reflect concurrent changes but do not represent a fixed snapshot.

Choose iteration semantics based on whether the operation needs a stable snapshot, a live concurrent traversal, or exclusive mutation.
