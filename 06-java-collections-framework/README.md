# 06 — Java Collections Framework

Java Collections is a major interview topic. Focus on choosing the right structure, explaining `HashMap` and `HashSet` internals, comparing concurrent collections, and reasoning about performance and memory.

## Learning Path

1. Collection hierarchy and core contracts: `Iterable`, `Collection`, `List`, `Set`, `Queue`, and `Map`.
2. Choosing `ArrayList`, `LinkedList`, sets, queues, and maps.
3. `HashMap` internals: hashing, buckets, collisions, resizing, and key equality.
4. `HashSet` internals and uniqueness through `equals()` and `hashCode()`.
5. `LinkedHashMap`, ordering, and LRU cache design.
6. `TreeMap`, comparators, and sorted ordering.
7. `Hashtable`, `HashMap`, `ConcurrentHashMap`, and other thread-safe collections.
8. Iterators, fail-fast behavior, safe removal, complexity, and memory trade-offs.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Scenario-based questions](scenario-based/)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Reference Sources

This topic is prepared by cross-checking the roadmap and interview sources, plus the local Collection Framework study folder:

1. The roadmap in `CORE_JAVA_CONCEPTS/README.md` defines the collection scope and interview checks.
2. `JAVA_INTERVIEW_PREP_HUB/interview-questions/2025/Interview_Questions_Topic_Wise.txt` contributes company-tagged questions on `Hashtable` vs `ConcurrentHashMap` (Infosys), `HashMap` and `ConcurrentHashMap` internals (Principal Global Services), unique values using a `Set` (ZeMoSo Labs), student filtering (SailPoint), and sorting with `Comparator` (JPMC).
3. `JAVA_NOTES/Core Java Interview Questions.java` contributes comparisons involving `HashMap`, `ConcurrentHashMap`, and `Hashtable`, equality and hashing, concurrent collection internals, `Comparable` vs `Comparator`, `HashMap` performance, map sorting, and collection thread safety.
4. `JAVA_NOTES/Collection Framework/` contributes detailed local notes on HashMap internals, the equals/hashCode contract, LinkedHashMap access order, ArrayList vs CopyOnWriteArrayList, List factories, TreeMap internals, PriorityQueue use cases, and Comparable/Comparator behavior.

## Runnable Examples

The examples target JDK 17 and use only the standard library. From an example's folder, compile and run its class:

```text
javac HashMapInternalsDemo.java
java HashMapInternalsDemo
```

- [HashMap buckets, collisions, and equality](examples/01-hashmap-internals/HashMapInternalsDemo.java)
- [HashSet uniqueness and hashing](examples/02-hashset/HashSetEqualityDemo.java)
- [LinkedHashMap LRU cache](examples/03-linkedhashmap-lru/LinkedHashMapLruCacheDemo.java)
- [Concurrent collections](examples/04-concurrent-collections/ConcurrentCollectionsDemo.java)
- [Collection choice and ordering](examples/05-choice-and-ordering/CollectionChoiceDemo.java)
- [List.of vs Arrays.asList](examples/06-list-factories/ListFactoriesDemo.java)
- [PriorityQueue ordering](examples/07-priority-queue/PriorityQueueDemo.java)

## Interview Focus

Be ready to draw the `HashMap` bucket flow, explain collision handling and resizing, connect `HashSet` uniqueness to `equals()`/`hashCode()`, design an LRU cache with access-order `LinkedHashMap`, compare `HashMap`, `Hashtable`, and `ConcurrentHashMap`, and justify a collection choice using complexity, memory, ordering, and concurrency requirements.

## Completion Check

Keep this topic marked incomplete in the roadmap until you can explain the internals, run the examples, answer the interview questions, and solve the scenario-based questions without relying on the notes.
