# LinkedHashSet Internal Working in Java

`LinkedHashSet` (`java.util.LinkedHashSet`) extends `HashSet` and maintains a **predictable insertion order** across all elements. Under the hood, it does not implement its own hash table or linked list—instead, it delegates everything to **`LinkedHashMap`**.

---

## 1. How `LinkedHashSet` Connects to `HashSet` & `LinkedHashMap`

If you open `java.util.LinkedHashSet`, the class is surprisingly small. All of its constructors simply call a **package-private constructor** in its parent class `HashSet`:

```java
// Inside java.util.LinkedHashSet
public class LinkedHashSet<E> extends HashSet<E>
        implements Set<E>, Cloneable, java.io.Serializable {

    public LinkedHashSet(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor, true); // 'true' is just a dummy flag
    }

    public LinkedHashSet(int initialCapacity) {
        super(initialCapacity, .75f, true);
    }

    public LinkedHashSet() {
        super(16, .75f, true);
    }

    public LinkedHashSet(Collection<? extends E> c) {
        super(Math.max(2 * c.size(), 11), .75f, true);
        addAll(c);
    }
}
```

And inside `java.util.HashSet`, that package-private constructor initializes the backing `map` field as a **`LinkedHashMap`** instead of a `HashMap`:

```java
// Inside java.util.HashSet (package-private constructor)
HashSet(int initialCapacity, float loadFactor, boolean dummy) {
    map = new LinkedHashMap<>(initialCapacity, loadFactor);
}
```

### Key Points:
* **No extra `add()` / `remove()` / `contains()` code:** `LinkedHashSet` inherits all core operations directly from `HashSet`, which delegates them to `map` (`LinkedHashMap`).
* **Why `dummy` boolean?** Java needs a way to distinguish this constructor's signature from the public `HashSet(int initialCapacity, float loadFactor)` constructor.
* **Insertion order only:** Notice it calls `new LinkedHashMap<>(initialCapacity, loadFactor)`—which sets **`accessOrder = false`**. So `LinkedHashSet` always preserves **insertion order** (it does *not* support access-order / LRU mode out of the box).
* **Shared `PRESENT` object:** Just like `HashSet`, every element is stored as a **key** in the backing `LinkedHashMap`, paired with the single shared `private static final Object PRESENT = new Object();` dummy value.

---

## 2. Visual Diagram: Internal Architecture

Every node in the backing `LinkedHashMap` participates in **two linked lists at the same time**:
1. **`next`** pointer → Singly linked list inside a hash bucket (for hash collisions).
2. **`before` / `after`** pointers → Doubly linked list across the **entire set** (for insertion order).

```text
LinkedHashSet<String> set = new LinkedHashSet<>();
set.add("Java");
set.add("Spring");
set.add("Docker");
set.add("Java"); // duplicate -> ignored, original position preserved!

   HashSet.map (actual runtime type: LinkedHashMap<E, Object>)
  ┌─────────────────────────────────────────────────────────────────────┐
  │  head ──► [ "Java" | PRESENT ] ⇄ [ "Spring" | PRESENT ] ⇄ [ "Docker" | PRESENT ] ◄── tail │
  │              ▲                        ▲                       ▲     │
  │              │  (Doubly-linked list: before / after pointers) │     │
  │                                                                     │
  │  table[] (Hash buckets for O(1) lookup via hashCode() + equals())   │
  └─────────────────────────────────────────────────────────────────────┘

  Iteration order: "Java" -> "Spring" -> "Docker"
```

---

## 3. practiceset1.Execution Flow of Core Operations

### `set.add("Spring")` (New Element)
```text
set.add("Spring")
  └── HashSet.add("Spring")                  [inherited]
        └── map.put("Spring", PRESENT)       [HashMap.putVal() runs on LinkedHashMap]
              ├── Creates LinkedHashMap.Entry via overridden newNode()
              ├── linkNodeLast(p) appends node to tail of doubly-linked list
              └── Returns null
  └── (null == null) ──► returns true (element added at the tail)
```

### `set.add("Java")` (Duplicate Element)
```text
set.add("Java")
  └── HashSet.add("Java")
        └── map.put("Java", PRESENT)
              ├── Finds existing key "Java" in hash bucket
              ├── Overwrites value with PRESENT (same dummy object)
              ├── Calls afterNodeAccess(e) -> does nothing (accessOrder is false)
              └── Returns old value (PRESENT)
  └── (PRESENT == null) ──► returns false (duplicate ignored; original order kept!)
```

### `set.remove("Spring")`
```text
set.remove("Spring")
  └── HashSet.remove("Spring")
        └── map.remove("Spring")             [HashMap.removeNode()]
              ├── Removes node from hash bucket
              ├── Calls LinkedHashMap.afterNodeRemoval(e)
              │     └── Re-links: "Java".after = "Docker", "Docker".before = "Java"
              └── Returns PRESENT
  └── (PRESENT == PRESENT) ──► returns true
```

### Re-inserting a Removed Element
If you remove `"Java"` and then call `set.add("Java")` again, it is treated as a **brand-new element** and placed at the **`tail`** (the end of the set), not at its old position.

---

## 4. `LinkedHashSet` Key Characteristics

| Feature | `LinkedHashSet` |
| :--- | :--- |
| **Backing Map** | `LinkedHashMap` (`accessOrder = false`) |
| **Ordering** | **Insertion order** |
| **Duplicate Check** | `hashCode()` + `equals()` |
| **`null` Elements** | Allows **one `null`** element |
| **Time Complexity** (`add` / `remove` / `contains`) | $O(1)$ average ($O(\log n)$ worst case with treeification) |
| **Memory Overhead** | Slightly higher than `HashSet` (extra `before` & `after` pointers per node) |
| **Thread Safety** | Not thread-safe (use `Collections.synchronizedSet(...)` if needed) |
| **Iterator** | Fail-fast (`ConcurrentModificationException` on concurrent structural modification) |

## Real-Life Use Cases

### `LinkedHashSet` (Unique + Exact Insertion Order Matters)
* **Recently Viewed Products / Recent Searches:** On an e-commerce app, showing items in the order you viewed them without listing the same item twice.
* **Browser History / Breadcrumbs:** Tracking the unique pages you visited in sequence so you can see the exact path you took without repeated hops.
* **Playlist Queue ("Play Next"):** Adding songs to a queue where you want them to play in the exact order you picked them, without accidentally adding the same song twice.
* **Form Tags / Selected Filters:** Keeping hashtags, blog tags, or product filters in the exact order the user selected them, while preventing duplicates.