# HashMap Internals: Follow the Key

## Source Checked

Oracle JDK 17.0.9 source: `java.base/java/util/HashMap.java`. The key methods are `hash()`, `put()`, `putVal()`, `get()`, `getNode()`, and `resize()`.

## Picture First

```mermaid
flowchart LR
    A[Key] --> B[hashCode]
    B --> C[HashMap hash spread]
    C --> D[Bucket index: hash AND capacity minus 1]
    D --> E{Bucket state}
    E -->|empty| F[Create node]
    E -->|occupied| G[Compare hash and key equality]
    G -->|equal key| H[Replace value]
    G -->|different key| I[Walk chain or search tree]
    I -->|not found| J[Add node]
    F --> K[Check resize threshold]
    H --> L[Return old value]
    J --> K
    K -->|over threshold| M[Resize and split bins]
```

## `put(key, value)`: How the Key Travels

In the JDK 17 source, public `put()` calls `hash(key)` and then `putVal(...)`.

1. **Hash:** `hash()` returns `0` for a null key; otherwise it applies `h ^ (h >>> 16)` to the key's `hashCode()`.
2. **Choose bucket:** `putVal()` uses `(capacity - 1) & hash`. The table is lazily allocated; the default first capacity is 16.
3. **Empty bucket:** create the first node in that slot.
4. **Occupied bucket:** compare stored hash, then identity or `equals()`.
5. **Same key:** replace its value and return the old value.
6. **Collision:** walk the linked nodes, or search a tree bin. Add a new node if the key is not already present.
7. **Resize check:** after adding, if `size > threshold`, resize. Default load factor is `0.75`, so a capacity-16 table has threshold 12.

```java
Map<String, Integer> stock = new HashMap<>();
stock.put("tea", 4);  // hash -> bucket -> create node
stock.put("tea", 7);  // same key -> replace value; put returns old value 4
int count = stock.get("tea");
```

## Collision Example: Put, Then Get

The following keys deliberately return the same hash. They collide but are not equal:

```java
record ProductKey(int id, String label) {
    @Override
    public int hashCode() {
        return 42;
    }
}

Map<ProductKey, String> products = new HashMap<>();
products.put(new ProductKey(1, "tea"), "green");
products.put(new ProductKey(2, "coffee"), "dark");
String result = products.get(new ProductKey(2, "coffee"));
```

Assuming the default 16-slot table, hash `42` selects bucket `10` (`42 & 15`). The second `put` reaches bucket 10, sees a different key by `equals()`, and appends a node. `get` for id 2 returns to bucket 10, checks the first node, follows the chain, and finds the equal second key.

```text
put ProductKey(1) -> bucket 10: [id=1]
put ProductKey(2) -> bucket 10: [id=1] -> [id=2]
get ProductKey(2) -> bucket 10 -> compare id=1 -> compare id=2 -> "dark"
```

## `get(key)`: How the Lookup Travels

Public `get()` calls `getNode()`:

```mermaid
flowchart LR
    A[Lookup key] --> B[hash and spread]
    B --> C[Compute bucket]
    C --> D{First node matches?}
    D -->|yes| E[Return value]
    D -->|no, tree bin| F[Search tree]
    D -->|no, chain| G[Follow next pointers]
    G --> H{Hash and equals match?}
    H -->|yes| E
    H -->|no, next node| G
    H -->|end| I[Return null]
```

Hash is checked before `equals()` to avoid unnecessary equality checks. Object identity is also checked as a fast path.

## Resize: What Happens to a Collision Chain?

When capacity doubles from `n` to `2n`, each old bucket's entries stay at index `j` or move to `j + n`. JDK 17 decides using `(entry.hash & oldCapacity)`:

```text
old bucket j
   ├── (hash & oldCapacity) == 0 -> new bucket j
   └── (hash & oldCapacity) != 0 -> new bucket j + oldCapacity
```

This split avoids recomputing each key's `hashCode()`. Resizing costs time and memory, which is why a good initial capacity can help when expected size is known.

## Collision Treeification

In JDK 17, heavily populated bins may become red-black trees when the table is large enough. The source constants are commonly summarized as treeify threshold 8, untreeify threshold 6, and minimum table capacity 64. These are implementation details, not a `Map` guarantee.

## Remember It

```text
PUT: hash -> bucket -> empty / equal / collision -> add or replace -> resize check
GET: hash -> same bucket -> first / chain / tree -> equals -> value
```

If `a.equals(b)` is true, `a.hashCode()` must equal `b.hashCode()`. Unequal keys may share a hash; `equals()` separates them. Never mutate fields used by a key's equality/hash after inserting it.
