# HashSet Internal Working in Java

`HashSet` (`java.util.HashSet`) does **not** have its own hash table implementation. Under the hood, it is simply a **thin wrapper around a `HashMap`**, where every element you add to the set is stored as a **key** in the backing `HashMap`, paired with a single shared dummy object as the value.

## HashSet: A HashMap Behind a Set

`HashSet` delegates its uniqueness behavior to the backing `HashMap`. Each set element becomes a map key, while the shared `PRESENT` object is used as the dummy value.

```mermaid
flowchart LR
    A[add element] --> B[HashMap hash]
    B --> C[Select bucket]
    C --> D[Compare hash and equals]
    D -->|equal key exists| E[Keep one element; add returns false]
    D -->|no equal key| F[Store key plus shared PRESENT marker]
```

The equality and hashing behavior is exactly why custom set elements need a consistent `equals()` and `hashCode()` contract. A hash collision does not mean duplicate elements; equality decides whether the existing key and new element are the same.

## 1. The Core Data Structure

Inside `java.util.HashSet`, you will find these two key fields:

```java
private transient HashMap<E, Object> map;

// Dummy value to associate with an Object in the backing Map
private static final Object PRESENT = new Object();
```

### Visual Diagram: How `HashSet` Maps to `HashMap`

```text
HashSet<String> set = new HashSet<>();
set.add("Java");
set.add("Spring");
set.add("Java"); // duplicate!

             HashSet Internal View                         Backing HashMap<E, Object>
  ┌─────────────────────────────────────────┐       ┌──────────────────────────────────────┐
  │                                         │       │  table[] (HashMap buckets)           │
  │  private transient HashMap<E,Object> map├──────►│  ┌────────┬───────────────────────┐  │
  │                                         │       │  │ Key    │ Value (always same!)  │  │
  │  private static final Object PRESENT    │       │  ├────────┼───────────────────────┤  │
  │      = new Object();  ◄─────────────────┼───┬───┼─►│ "Java" │ PRESENT (dummy obj)   │  │
  │                                         │   │   │  ├────────┼───────────────────────┤  │
  └─────────────────────────────────────────┘   └───┼─►│"Spring"│ PRESENT (dummy obj)   │  │
                                                    │  └────────┴───────────────────────┘  │
                                                    └──────────────────────────────────────┘

  Memory Note: Every key points to the EXACT SAME single `PRESENT` object in heap memory.
```

### Key points to know:

* **Why a `static final` `PRESENT` object?** Every entry in the backing `HashMap` shares the exact same reference to `PRESENT`. No extra value objects are allocated in memory per element.
* **Why `HashSet` enforces uniqueness:** Because `HashMap` keys must be unique, storing set elements as map keys automatically guarantees no duplicates.
* **`null` handling:** Since `HashMap` allows one `null` key, `HashSet` allows **one `null` element**.
* **Constructors:**
  * `new HashSet<>()` creates `new HashMap<>()` (default capacity **16**, load factor **0.75**).
  * `new HashSet<>(initialCapacity, loadFactor)` delegates directly to `new HashMap<>(initialCapacity, loadFactor)`.
  * There is also a package-private constructor used by `LinkedHashSet`:
    ```java
    HashSet(int initialCapacity, float loadFactor, boolean dummy) {
        map = new LinkedHashMap<>(initialCapacity, loadFactor);
    }
    ```

## 2. How `add()`, `contains()`, and `remove()` Work

All three core operations are one-line delegations to the backing `HashMap`:

```java
public class HashSet<E> extends AbstractSet<E> {
    private transient HashMap<E, Object> map;
    private static final Object PRESENT = new Object();

    public HashSet() {
        map = new HashMap<>();
    }

    public boolean add(E e) {
        return map.put(e, PRESENT) == null;
    }

    public boolean contains(Object o) {
        return map.containsKey(o); // Calls HashMap.getNode(o) != null
    }

    public boolean remove(Object o) {
        return map.remove(o) == PRESENT; // Returns true if o was present and removed
    }

    public int size() {
        return map.size();
    }

    public Iterator<E> iterator() {
        return map.keySet().iterator(); // Fail-fast iterator over the map's keys
    }
}
```

### Step-by-Step practiceset1.Execution Flow

**1. `set.add("Java")` — First time (New Element)**
```text
set.add("Java")
  └── map.put("Java", PRESENT)
        ├── Key "Java" not found in HashMap bucket
        ├── Inserts ("Java" -> PRESENT)
        └── Returns null
  └── (null == null)  ──► returns true  (element added!)
```

**2. `set.add("Java")` — Second time (Duplicate Element)**
```text
set.add("Java")
  └── map.put("Java", PRESENT)
        ├── Key "Java" ALREADY exists in HashMap bucket
        ├── Overwrites value with PRESENT (same object)
        └── Returns OLD value (PRESENT)
  └── (PRESENT == null) ──► returns false (duplicate ignored!)
```
> **Note:** Even though `PRESENT` is replaced with `PRESENT`, the **existing key object is kept** (not replaced by the new duplicate object).

**3. `set.remove("Java")`**
```text
set.remove("Java")
  └── map.remove("Java")
        ├── If found: deletes entry and returns PRESENT
        └── If absent: returns null
  └── (result == PRESENT) ──► true if removed, false if not found
```

* Because `HashMap` handles hashing, bucket lookup, collision chaining, treeification (JDK 8+), and resizing, `HashSet` inherits the exact same time complexities:
  * `add()`, `remove()`, `contains()`: $O(1)$ **average**, $O(\log n)$ **worst case** (with treeification when capacity $\ge 64$).

## 3. Why `equals()` and `hashCode()` Are Critical

Since `HashSet` relies on `HashMap` keys, storing **custom objects** (like `Employee` or `practiceset1.Student`) in a `HashSet` requires properly overriding both `hashCode()` and `equals()`:

* If you **don't** override them, `Object`'s default implementation uses memory address (`==`), so two logically identical objects (e.g., `new Employee(1, "Alice")` and `new Employee(1, "Alice")`) will **both** be added as separate entries.
* If you override `equals()` **without** overriding `hashCode()`, equal objects may land in different buckets, allowing duplicates in the set.
* **Never mutate** fields used in `hashCode()` / `equals()` while the object is inside a `HashSet`—its bucket index won't update, making `contains()` and `remove()` fail to find it.

## 4. `HashSet` vs `LinkedHashSet` vs `TreeSet`

| Feature | `HashSet` | `LinkedHashSet` | `TreeSet` | 
| ----- | ----- | ----- | ----- | 
| **Backing Structure** | `HashMap` | `LinkedHashMap` | `TreeMap` (Red-Black Tree) | 
| **Ordering** | No guaranteed order | **Insertion order** | **Sorted order** (`Comparable` / `Comparator`) | 
| **`null` Elements** | Allows **1 `null`** | Allows **1 `null`** | **No `null`** (throws `NullPointerException` when comparing) | 
| **Time Complexity** (`add`/`contains`/`remove`) | $O(1)$ avg | $O(1)$ avg | $O(\log n)$ | 
| **Thread Safety** | No | No | No | 
| **When to Use** | Fast uniqueness check; order doesn't matter | Unique elements preserving insertion order | Unique elements kept continuously sorted |

## Real-Life Use Cases

### `HashSet` (Unique, Order Doesn't Matter)
* **Guest Check-In / Attendance List:** At an event entrance, you only care whether a ticket ID has already been scanned—you don't care what order people arrived in, just fast duplicate detection.
* **Blocked Users / Spam Filter:** Storing blocked email addresses or phone numbers where the only question is "Is this sender blocked?"
* **Unique Words in a Document (Spell Checker):** Checking if a word exists in a dictionary—millions of words where instant lookup matters and alphabetical or insertion order isn't needed.
* **Cricket Squad Selection Pool:** Tracking unique registered player IDs for a local tournament so nobody gets registered twice before teams are formed.