# Collection Internals — Study Index

These notes explain one implementation at a time. Start with the concepts overview, then use the relevant deep dive when preparing internals interview questions.

1. [HashMap: internal working and put/get flow](01-hashmap-internal-working-and-flow.md)
2. [HashSet and LinkedHashSet](06-hashset-internal.md)
3. [LinkedHashMap and LRU cache](04-linkedhashmap-lru-cache.md)
4. [ConcurrentHashMap: internal working and flow](02-concurrent-hashmap-internal-working-and-flow.md)
5. [Hashtable: internal working and legacy comparison](03-hashtable-internal-working-and-flow.md)
6. [ArrayList and CopyOnWriteArrayList](05-list-implementations.md)
7. [TreeMap and TreeSet](06-trees-and-sorted-collections.md)
8. [PriorityQueue](07-priority-queue.md)
9. [Iterators and fail-fast behavior](08-iterators-and-fail-fast.md)
10. [Comparable and Comparator](09-comparable-comparator.md)

## Source Version

The implementation walkthroughs were checked against the installed Oracle JDK **17.0.9 LTS** source archive:

```text
C:\Program Files\Java\jdk-17\lib\src.zip
```

Relevant source entries include `java.base/java/util/HashMap.java`, `Hashtable.java`, `HashSet.java`, `LinkedHashMap.java`, `TreeMap.java`, `PriorityQueue.java`, `ArrayList.java`, and `java.base/java/util/concurrent/ConcurrentHashMap.java` / `CopyOnWriteArrayList.java`.

The diagrams describe the inspected JDK implementation. Public API contracts are more stable than implementation details; verify internals against the target Java release when versions differ.
