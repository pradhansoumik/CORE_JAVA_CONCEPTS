# TreeMap and TreeSet Internals

## Source Checked

Oracle JDK 17.0.9: `java.base/java/util/TreeMap.java` and `TreeSet.java`.

## TreeMap: Sorted Search Tree

JDK 17 `TreeMap` is a Red-Black Tree, a self-balancing binary search tree. A node stores a key/value, links to its parent and children, and a color used to maintain balance.

```mermaid
flowchart TD
    A[put/get key] --> B[Compare with current node]
    B -->|smaller| C[Move left]
    B -->|larger| D[Move right]
    B -->|comparison is zero| E[Existing key position]
    C --> F[Repeat until found/empty]
    D --> F
    F -->|insert| G[Add node]
    G --> H[Rotate/recolor to preserve Red-Black rules]
```

Lookup, insertion, and removal are $O(\log n)$. In-order traversal gives keys in sorted order. Unlike a hash map, tree navigation compares keys at each step.

```java
NavigableMap<Integer, String> ranks = new TreeMap<>();
ranks.put(20, "silver");
ranks.put(10, "bronze");
ranks.put(30, "gold");
System.out.println(ranks.firstKey()); // 10
```

## TreeSet

`TreeSet` uses a `TreeMap`-style ordering structure to hold unique elements. Uniqueness is based on comparison: if `compare(a, b)` returns zero, the set considers them the same ordering element.

Use these when sorted iteration, range queries, `floor`, `ceiling`, `first`, or `last` are valuable. For pure membership checks without ordering, a hash set is usually simpler and faster on average.
