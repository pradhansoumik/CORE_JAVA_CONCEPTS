# HashSet and LinkedHashSet Internals

## Source Checked

Oracle JDK 17.0.9: `java.base/java/util/HashSet.java` and `LinkedHashSet.java`.

## HashSet: A HashMap Behind a Set

JDK 17 `HashSet` owns a `HashMap<E, Object>`. Its `add(element)` calls `map.put(element, PRESENT)` and returns true only when the map had no prior mapping.

```mermaid
flowchart LR
    A[add element] --> B[HashMap hash]
    B --> C[Select bucket]
    C --> D[Compare hash and equals]
    D -->|equal key exists| E[Keep one element; add returns false]
    D -->|no equal key| F[Store key plus shared PRESENT marker]
```

```java
Set<String> tags = new HashSet<>();
boolean first = tags.add("java");   // true
boolean again = tags.add("java");   // false
```

The equality and hashing behavior is exactly why a custom set element needs a consistent `equals()`/`hashCode()` contract. Hash collisions do not imply duplicates; equality decides that.

## LinkedHashSet

`LinkedHashSet` preserves insertion order while enforcing uniqueness. In JDK 17 it reuses `HashSet` operations with a `LinkedHashMap` backing implementation, so entries participate in both hash lookup and a linked iteration order.

```text
HashSet       -> unique, unspecified iteration order
LinkedHashSet -> unique, insertion-order iteration
TreeSet       -> unique, sorted iteration
```

## Performance Notes

`HashSet.add`, `contains`, and `remove` are average $O(1)$ with well-distributed hashes, with memory used for the backing hash table and entries. Choose `LinkedHashSet` only when retaining insertion order is useful; that order requires additional links.
