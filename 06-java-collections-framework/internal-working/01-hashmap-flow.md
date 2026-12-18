# HashMap Internals: Follow the Key

### Source Checked

Oracle JDK 17.0.9 source: `java.base/java/util/HashMap.java`. The key methods are `hash()`, `put()`, `putVal()`, `get()`, `getNode()`, and `resize()`.

## The Bucket Array and `Node`

The table is an array whose slots point to the first node in a bucket:

```java
transient Node<K, V>[] table;
```

In JDK 17, `Node` is a **static nested class**, not an object created for every empty bucket. It represents one stored key-value mapping and implements `Map.Entry<K, V>`:

```java
static class Node<K, V> implements Map.Entry<K, V> {
    final int hash;       // hash spread computed for this key
    final K key;          // key used to find the mapping
    V value;              // value returned by get(); may change on replacement
    Node<K, V> next;      // next mapping in this bucket's linked chain
}
```

The array gives direct access to a bucket index. `next` connects entries that land in the same bucket. In a treeified bucket, `HashMap` uses `TreeNode` entries instead of walking only a linked chain.

```text
table (array of bucket heads)
index 0  -> null
index 1  -> Node(key=A, value=1, next=null)
index 2  -> Node(key=B, value=2, next=Node(key=C, value=3, next=null))
            ^ bucket head                       ^ collision entry
```

`size` counts mappings in the whole map; `threshold` determines when the table should resize. Empty array slots do not have `Node` objects.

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

The public method is intentionally short in JDK 17:

```java
public V put(K key, V value) {
    return putVal(hash(key), key, value, false, true);
}
```

So the work flows through two methods: `hash()` prepares the hash, and `putVal()` finds or changes the mapping.

1. **Hash:** `hash()` returns `0` for a null key; otherwise it applies `h ^ (h >>> 16)` to the key's `hashCode()`.
2. **Choose bucket:** `putVal()` uses `(capacity - 1) & hash`. The table is lazily allocated; the default first capacity is 16.
3. **Empty bucket:** create the first node in that slot.
4. **Occupied bucket:** compare stored hash, then identity or `equals()`.
5. **Same key:** replace its value and return the old value.
6. **Collision:** walk the linked nodes, or search a tree bin. Add a new node if the key is not already present.
7. **Resize check:** after adding, if `size > threshold`, resize. Default load factor is `0.75`, so a capacity-16 table has threshold 12.

### `putVal()` branch-by-branch

This simplified shape follows the JDK method while leaving out bookkeeping and subclass hooks:

```java
Node<K, V>[] tab = table;
if (tab == null || tab.length == 0) {
    tab = resize();                         // allocate the table lazily
}

int index = (tab.length - 1) & hash;
Node<K, V> first = tab[index];

if (first == null) {
    tab[index] = newNode(hash, key, value, null);
} else if (sameKey(first, hash, key)) {
    first.value = value;                    // replace existing value
} else {
    // Search a tree bin or walk the linked nodes.
    // Replace an equal key, otherwise append a new node.
}

if (newMappingWasAdded && ++size > threshold) {
    resize();
}
```

`sameKey` above is explanatory pseudocode, not a JDK method. In `putVal()`, the actual comparison checks the stored hash and then object identity or `key.equals(existingKey)`.

```mermaid
flowchart TD
    A[HashMap.put key value] --> B[hash key]
    B --> C[putVal receives hash key value]
    C --> D{table missing or empty?}
    D -->|yes| E[resize initializes table]
    D -->|no| F[calculate bucket index]
    E --> F
    F --> G{bucket empty?}
    G -->|yes| H[create first Node]
    G -->|no| I[compare hash and key]
    I -->|same mapping| J[replace value and return old value]
    I -->|different mapping| K[search chain or tree]
    K -->|equal key found| J
    K -->|key absent| L[add Node]
    H --> M[increment size]
    L --> M
    M --> N{size exceeds threshold?}
    N -->|yes| O[resize table]
    N -->|no| P[return null]
```

The return value is important: replacing an existing key returns its old value; inserting a new key returns `null`. The new value remains stored in the map.

```java
Map<String, Integer> stock = new HashMap<>();
Integer first = stock.put("tea", 4); // null: no previous value
Integer old = stock.put("tea", 7);   // 4: previous value is replaced
int current = stock.get("tea");      // 7: current stored value

System.out.println(first);   // null
System.out.println(old);     // 4
System.out.println(current); // 7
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

The public JDK 17 method delegates the search to `getNode()` and then extracts the value:

```java
public V get(Object key) {
    Node<K, V> node;
    return (node = getNode(key)) == null ? null : node.value;
}
```

This means `getNode()` finds the mapping; `get()` returns its `value` field. A `null` result means either no matching node was found or the stored value is `null`.

### `getNode()` branch-by-branch

1. If the table has not been initialized, there is no mapping to find.
2. Hash the lookup key and calculate the same bucket index used by `putVal()`.
3. If the bucket is empty, return `null`.
4. Compare the first node's hash, then identity or `equals()`; return it if it matches.
5. If that first node has a `next` entry, search the tree if the bin is treeified; otherwise follow `next` through the linked chain.
6. If no node matches, return `null`; public `get()` converts that to a null result.

This source-shaped excerpt leaves out declarations and comments but follows the JDK 17 `getNode()` branches:

```java
if (table exists and has entries) {
    hash = hash(key);
    first = table[(table.length - 1) & hash];

    if (first is not null) {
        if (first.hash == hash && (first.key == key || key.equals(first.key)))
            return first;

        if (first.next is not null) {
            if (first is a TreeNode)
                search the tree;
            else
                walk the linked nodes and compare hash plus key equality;
        }
    }
}
return null;
```

The table check comes first in the actual method. The hash and bucket lookup are evaluated only when the table exists and is non-empty.

```mermaid
flowchart TD
    A[HashMap.get lookupKey] --> B[getNode lookupKey]
    B --> C{table initialized and non-empty?}
    C -->|no| F[return null]
    C -->|yes| D[hash key and calculate bucket]
    D --> E{bucket has first node?}
    E -->|no| F
    E -->|yes| G[compare first node hash and key]
    G --> H{same object or equals?}
    H -->|yes| I[return matching Node]
    H -->|no| J{first node has next?}
    J -->|no| F
    J -->|yes| K{tree bin?}
    K -->|yes| L[search tree]
    K -->|no| M[walk linked nodes]
    L --> N{match found?}
    M --> N
    N -->|yes| I
    N -->|no| F
    I --> O[get returns node.value]
```

### Map the flow to a tiny example

```java
Map<String, Integer> stock = new HashMap<>();
stock.put("tea", 4);             // putVal creates a Node in its bucket
Integer count = stock.get("tea"); // getNode finds Node; get returns value 4
```

If the lookup key is a different `String` object with the same contents, `equals()` succeeds and the same mapping is found.

The JDK search shape is:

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


## Quick Interview Summary

* `HashMap` stores key-value pairs in a hash table.
* It uses `hashCode()` to locate a bucket and `equals()` to distinguish keys inside that bucket to handle collision.
* In case multiple keys hash to the same bucket (collision), it uses a linked list or a red-black tree (from Java 8 onwards) for efficient lookup.
* Putting an equal key replaces the existing value instead of storing a duplicate key.

### Storage Structure

In JDK 17, the source declares a table of buckets such as:

```java
transient Node<K, V>[] table;
```

A bucket is a slot in this array. A bin starts with a `Node` (Entry<K,V> in earlier versions).

A `Node` contains:

- `key`
- `value`
-  the stored hash
- `next`, linking to another node in a collision chain

```text
bucket array
  [0] -> null
  [10] -> Node(key=1, value="green", hash=42, next=Node(key=2, ...))
```

### `hashCode()` and `equals()`

When you put a key:

* hashCode() is called → gives a bucket index.
* It checks if a key already exists in that bucket using equals().
* If the key exists, the value is updated.
* If not, a new node is added.

### Java 7 vs Java 8+ Collision Handling

- **Java 7 and earlier:** collided entries are generally handled by linked lists.
- **Java 8 and later:** a bucket starts as a linked list and may be converted to a red-black tree after enough collisions and when the table is large enough.
- Treeification improves worst-case lookup from $O(n)$ toward $O(\log n)$ for large collision bins.
- Untreeification can occur after a bin shrinks or a resize.

These thresholds are JDK implementation details and are not part of the public `Map` contract.

### Load Factor and Rehashing
	
* Default load factor = 0.75
* when size exceeds `capacity` × `loadFactor`, the map resizes (doubles capacity).
* existing entries are rehashed and redistributed, which is expensive.


### Remember It

```text
PUT: hash -> bucket -> empty / equal / collision -> add or replace -> resize check
GET: hash -> same bucket -> first / chain / tree -> equals -> value
```

If `a.equals(b)` is true, `a.hashCode()` must equal `b.hashCode()`. Unequal keys may share a hash; `equals()` separates them. Never mutate fields used by a key's equality/hash after inserting it.

### Duplicate-Key Replacement Example

```java
HashMap<String, Integer> map = new HashMap<>();

Integer first = map.put("apple", 1); // null
Integer second = map.put("banana", 2); // null
Integer replaced = map.put("apple", 3); // 1

System.out.println(replaced);       // 1: previous value
System.out.println(map.get("apple")); // 3: current value
System.out.println(map.size());     // 2: same key, no duplicate entry
```

The second `put("apple", 3)` does not create a second key. JDK `putVal()` finds the equal existing key and replaces its value.

### Null Keys

`HashMap` allows one null key. JDK `hash()` returns `0` for a null key, so it is placed in bucket `0`:

```java
map.put(null, 100);
System.out.println(map.get(null)); // 100
```

A second null-key value replaces the first value instead of creating another null key.


## Rapid Follow-Up Revision

### Time complexity

- **Average `get()` and `put()`:** $O(1)$ for a well-distributed hash function.
- **Worst case before treeification:** one poorly distributed or deliberately colliding bucket could require $O(n)$ traversal.
- **Treeified bin:** lookup can be $O(\log n)$.
- **Resize/rehash:** $O(n)$ for all entries being redistributed.

These are implementation examples, not a guarantee that every key has a mathematically equal distribution.

### What happens during rehashing?

When `size` exceeds `capacity * loadFactor`, the table grows and entries are redistributed to new buckets. JDK 17 commonly doubles capacity and splits bins using the old capacity bit. Rehashing is expensive because existing entries must be visited and linked or placed again.

### Why override `hashCode()` and `equals()`?

Equal keys must use the same hash code so `HashMap` can find the same lookup bucket. `equals()` decides whether two keys with the same hash are logically identical. If equal objects have different hash codes, a lookup may search the wrong bucket and return `null`.

### 🎯 Bonus Points (for senior interviews):

* HashMap is not thread-safe — use ConcurrentHashMap in multithreaded environments.
* Java 8, performance improved significantly with treeification.
		
* > hash() is not the same as key.hashCode() — it applies extra bit mixing.
