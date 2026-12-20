# Java Collections Framework — Interview Questions

## Source Questions

- LinkedList vs LinkedHashSet (Deloitte).
- Which data structure should return unique values from a large dataset? (Set, ZeMoSo Labs).
- Hashtable vs ConcurrentHashMap (Infosys).
- Explain HashMap and ConcurrentHashMap internal working (Principal Global Services).
- Choose ArrayList or HashMap for filtering 1,000 students below 35% marks (SailPoint).
- Sort Employee objects by salary using Comparator (JPMC).
- Compare HashMap, ConcurrentHashMap, and Hashtable.
- Explain `equals()` versus `==` and why `hashCode()` must agree with `equals()`.
- Explain ConcurrentHashMap internals and collection thread safety.
- Compare Comparable and Comparator.
- Explain HashMap performance versus ArrayList and CopyOnWriteArrayList.
- How do you sort a map?

## Collection Contracts and Choice

- What is the difference between `Collection` and `Map`?
- Compare `List`, `Set`, `Queue`, and `Map`.
- When would you choose `ArrayList` over `LinkedList`?
- When would you choose `HashSet`, `LinkedHashSet`, or `TreeSet`? See [HashSet internals](internal-working/06-hashset-internal-working-and-flow.md), [LinkedHashSet internals](internal-working/07-linkedhashset-internal-working-and-flow.md), and [TreeSet internals](internal-working/08-treeset-internal-working-and-flow.md).
- What factors besides Big-O complexity affect collection choice?

## HashMap and HashSet Internals

- How does `HashMap` find a value from a key?
- What is a bucket and how do collisions occur?
- How are collisions handled in modern Java implementations?
- What causes resizing, and what is the load factor?
- Why should equal keys have equal hash codes?
- What happens when a mutable key is changed after insertion?
- How does `HashSet` guarantee uniqueness?
- Why does overriding `equals()` without `hashCode()` break hash-based collections?

## LinkedHashMap and Ordering

- How does `LinkedHashMap` preserve order?
- How would you implement an LRU cache with `LinkedHashMap`?
- What is the difference between insertion-order and access-order mode?
- Is `LinkedHashMap` thread-safe?
- Compare `HashMap`, `LinkedHashMap`, and `TreeMap`.

## Concurrency and Safety

- Why is `HashMap` unsafe for concurrent updates?
- How does `ConcurrentHashMap` provide concurrency without one global lock?
- Why does `ConcurrentHashMap` reject null keys and values?
- What does a weakly consistent iterator mean?
- When should you use `putIfAbsent`, `computeIfAbsent`, or `merge`?
- Compare `Hashtable`, `Collections.synchronizedMap`, and `ConcurrentHashMap`.
- When is `CopyOnWriteArrayList` appropriate?
- What is fail-fast behavior, and how can an element be safely removed while iterating?

## Ordering

- Compare `Comparable` and `Comparator`.
- What happens if a comparator returns `0` for two different objects in a `TreeMap`?
- How can you sort a map by key or by value?

## Code and Scenario Tracing

- Predict the result of adding two logically equal custom objects to a `HashSet`.
- Trace a `HashMap` lookup when two keys land in the same bucket.
- Explain why a student lookup is different from filtering every student in an `ArrayList`.
- Trace which entry an access-order LRU cache evicts.

## HashMap Details

- Why does `HashMap` allow one null key but `Hashtable` and `ConcurrentHashMap` do not allow null keys or values?
- Why does `put()` replace the value when the new key is equal to an existing key?
- What is the difference between `key.hashCode()` and `HashMap`'s internal mixed hash?
- How does rehashing redistribute entries, and why can resizing be expensive?
- What are treeification and untreeification thresholds, and can they vary by JDK implementation?

## List and Queue Choices

- Compare `Arrays.asList()` and `List.of()`.
- Why is `ArrayList` fail-fast while `CopyOnWriteArrayList` uses snapshots?
- Why is `CopyOnWriteArrayList` suitable for read-heavy, write-rare workloads?
- What is the difference between `ArrayDeque`, `PriorityQueue`, and `BlockingQueue`? See [ArrayDeque internals](internal-working/10-arraydeque-internal-working-and-flow.md), [PriorityQueue internals](internal-working/09-priorityqueue-internal-working-and-flow.md), and [BlockingQueue internals](internal-working/11-blockingqueue-internal-working-and-flow.md).
- Give real-world uses for a `PriorityQueue` and a `BlockingQueue`.

## TreeMap and Sorting

- Why is `TreeMap` implemented with a Red-Black Tree?
- Explain natural ordering with `Comparable` and custom ordering with `Comparator`.
- How does a `Comparator` differ from `Comparable` for multiple sorting requirements?
- Why can a comparator returning `0` make two objects have the same map key?

## Interview Revision

Use the [Java Collections one-page interview cheat sheet](internal-working/java_collections_interview_cheat_sheet.md) for a compact review of Map, Set, Queue, List, iterator, null, thread-safety, and complexity comparisons.
