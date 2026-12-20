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

---

## Internal Mechanics: `modCount` vs `expectedModCount`

Inside `ArrayList.Itr` (the private inner class implementing `Iterator<E>`), fail-fast detection relies on just two integers:

```java
private class Itr implements Iterator<E> {
    int cursor;                  // index of next element to return
    int lastRet = -1;            // index of last element returned; -1 if none
    int expectedModCount = modCount; // captured when iterator is created

    final void checkForComodification() {
        if (modCount != expectedModCount)
            throw new ConcurrentModificationException();
    }

    public void remove() {
        if (lastRet < 0)
            throw new IllegalStateException();
        checkForComodification();

        ArrayList.this.remove(lastRet);
        cursor = lastRet;
        lastRet = -1;
        expectedModCount = modCount; // Resyncs so iteration can continue safely!
    }
}
```

### Classic Interview Edge Cases
* **Does `list.set(i, val)` trigger `ConcurrentModificationException`?**
  * **No.** `set()` replaces an element in place—it does **not** change the list's size or structure, so `modCount` is **not** incremented.
* **Why does removing the *second-to-last* element in an `ArrayList` sometimes NOT throw `CME`?**
  * When `cursor` equals the new `size` after removal, `hasNext()` returns `false` immediately and `next()` (which calls `checkForComodification()`) is never invoked. That is why fail-fast is strictly **best-effort**.
* **Do `for-each` loops support `remove()`?**
  * No—the enhanced `for (T x : list)` loop hides the `Iterator` object, so you cannot call `iterator.remove()`.

---

## `Iterator` vs `ListIterator`

| Feature | `Iterator` | `ListIterator` |
| :--- | :--- | :--- |
| **Applies To** | All `Collection` types (`List`, `Set`, `Queue`) | **`List` only** |
| **Direction** | Forward only (`next()`) | **Bidirectional** (`next()` & `previous()`) |
| **Mutations Allowed** | `remove()` only | `remove()`, `add()`, and `set()` |
| **Index Access** | No | `nextIndex()` & `previousIndex()` |

---

## Comparison: Fail-Fast vs Fail-Safe (Snapshot) vs Weakly Consistent

| Iterator Type | Example Collections | Throws `CME`? | Sees Concurrent Updates? | Supports `iterator.remove()`? |
| :--- | :--- | :--- | :--- | :--- |
| **Fail-Fast** | `ArrayList`, `HashMap`, `HashSet` | **Yes** (best-effort) | No | Yes |
| **Snapshot (Fail-Safe)** | `CopyOnWriteArrayList`, `CopyOnWriteArraySet` | **No** | **No** (reads old snapshot) | **No** (`UnsupportedOperationException`) |
| **Weakly Consistent** | `ConcurrentHashMap`, `ConcurrentLinkedQueue` | **No** | **Maybe** (some/all updates) | Yes (where supported) |