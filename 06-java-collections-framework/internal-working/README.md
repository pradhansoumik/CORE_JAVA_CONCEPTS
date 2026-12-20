# Collection Internals — Study Index

These notes explain one implementation at a time. Start with the concepts overview, then use the relevant deep dive when preparing internals interview questions.

1. [HashMap: internal working and put/get flow](01-hashmap-internal-working-and-flow.md)
2. [HashSet internal working and flow](06-hashset-internal-working-and-flow.md)
3. [LinkedHashSet internal working and flow](07-linkedhashset-internal-working-and-flow.md)
4. [TreeSet internal working and flow](08-treeset-internal-working-and-flow.md)
5. [LinkedHashMap and LRU cache](04-linkedhashmap-lru-cache.md)
6. [ConcurrentHashMap: internal working and flow](02-concurrent-hashmap-internal-working-and-flow.md)
7. [Hashtable: internal working and legacy comparison](03-hashtable-internal-working-and-flow.md)
8. [ArrayList and CopyOnWriteArrayList](00-list-implementations.md)
9. [TreeMap internal working and flow](05-treemap-internal-working-and-flow.md)
10. [PriorityQueue internal working and flow](09-priorityqueue-internal-working-and-flow.md)
11. [ArrayDeque internal working and flow](10-arraydeque-internal-working-and-flow.md)
12. [BlockingQueue internal working and flow](11-blockingqueue-internal-working-and-flow.md)
13. [Iterators and fail-fast behavior](00-iterators-and-fail-fast.md)
14. [Comparable and Comparator](12-comparable-comparator.md)
15. [Java Collections one-page interview cheat sheet](java_collections_interview_cheat_sheet.md)

## Source Version

The implementation walkthroughs were checked against the installed Oracle JDK **17.0.9 LTS** source archive:

```text
C:\Program Files\Java\jdk-17\lib\src.zip
```

Relevant source entries include `java.base/java/util/HashMap.java`, `Hashtable.java`, `HashSet.java`, `LinkedHashMap.java`, `TreeMap.java`, `PriorityQueue.java`, `ArrayList.java`, and `java.base/java/util/concurrent/ConcurrentHashMap.java` / `CopyOnWriteArrayList.java`.

The diagrams describe the inspected JDK implementation. Public API contracts are more stable than implementation details; verify internals against the target Java release when versions differ.
