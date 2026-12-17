# ArrayList and CopyOnWriteArrayList Internals

### Source Checked

Oracle JDK 17.0.9: `java.base/java/util/ArrayList.java` and `java.base/java/util/concurrent/CopyOnWriteArrayList.java`.

## 📦 ArrayList

### ✅ What It Is

- A resizable array implementation of the `List` interface.
- Part of `java.util`.
- Not thread-safe: concurrent modification by multiple threads can cause issues.

### 🧠 Key Features

- Fast read and write operations.
- Automatically grows when the backing capacity is exceeded.
- Allows `null` values and duplicates.
- Maintains insertion order.
- Indexed reads are $O(1)$.
- Appending is amortized $O(1)$.
- Insertion/removal in the middle shifts later elements and is $O(n)$.

```text
index:  0   1   2   3   4
array: [A] [B] [C] [ ] [ ]
size: 3                  capacity: 5
```

```java
List<String> names = new ArrayList<>();
names.add("Asha");
names.add("Mina");
String second = names.get(1); // direct indexed read
```

### 🎯 When to Use

Use `ArrayList` when:

- The application is single-threaded or external synchronization is used.
- Fast indexed reads and iteration are important.
- Duplicate values are allowed.
- The list usually changes at the end rather than in the middle.

### 🚨 Why ArrayList Throws ConcurrentModificationException

An `ArrayList` iterator is fail-fast.

The iterator tracks `modCount`, the structural modification count maintained by the list. If the list is modified through `add()` or `remove()` after the iterator is created, the iterator detects that the modification count has changed and throws `ConcurrentModificationException`.

```java
List<String> names = new ArrayList<>(List.of("Asha", "Mina"));

for (String name : names) {
    names.remove(name); // Unsafe: may throw ConcurrentModificationException.
}
```

This does not make `ArrayList` thread-safe. It is only a best-effort check that can help detect unsafe iteration/modification patterns.

Use `Iterator.remove()` or `removeIf()` for safe element removal during iteration:

```java
names.removeIf(name -> name.startsWith("A"));
```

## 🧵 CopyOnWriteArrayList

### ✅ What It Is

- A thread-safe variant of `ArrayList`.
- Part of `java.util.concurrent`.
- Uses a copy-on-write strategy.
- Every write such as `add()` or `remove()` creates a new copy of the underlying array.

### 🧠 Key Features

- Safe for concurrent reads and writes.
- Ideal for read-heavy scenarios with rare modifications.
- Slower writes because the array is copied.
- Iteration does not throw `ConcurrentModificationException` due to snapshot behavior.

```mermaid
flowchart LR
    A[Writer requests add/remove] --> B[Lock]
    B --> C[Copy current array]
    C --> D[Modify copied array]
    D --> E[Publish new array]
    F[Reader/iterator] --> G[Read one stable array snapshot]
```

### ✅ Why CopyOnWriteArrayList Works

Every write:

1. Copies the current backing array.
2. Applies the change to the copy.
3. Publishes the changed copy as the active array.

An iterator works from a snapshot of the array captured when iteration begins. If another thread modifies the list, existing iterators keep reading the old snapshot and do not trigger `ConcurrentModificationException`. The iterator does not see writes that happen after its snapshot was created.

### 🎯 When to Use

Use `CopyOnWriteArrayList` when:

- The application is multi-threaded.
- Reads and iterations greatly outnumber writes.
- A stable snapshot is useful during iteration.
- Write operations are rare and acceptable to be slower.

Avoid it when:

- Writes are frequent.
- The list is large and must be updated repeatedly.
- Iteration must observe every update made after it starts.

```text
ArrayList               -> fast single-threaded usage, fail-fast iterator
CopyOnWriteArrayList    -> read-heavy concurrent usage, snapshot iterator
```


## Java Tricky Question: `List.of()` vs `Arrays.asList()`

At first glance, both seem to create lists easily. However, their behavior is very different and commonly appears in interviews.

### Example 1: `Arrays.asList()`

```java
List<String> list1 = Arrays.asList("A", "B", "C");

list1.set(1, "X"); // Allowed
System.out.println(list1); // [A, X, C]

list1.add("D"); // Throws UnsupportedOperationException
```

**Explanation:**

- `Arrays.asList()` creates a fixed-size list backed by an array.
-  Updating existing elements with `set()` is allowed.
- `add()` and `remove()` are not supported because the list size is fixed.

### Example 2: `List.of()`

```java
List<String> list2 = List.of("A", "B", "C");

list2.set(1, "X"); // Throws UnsupportedOperationException
```

**Explanation:**

- `List.of()` is a truly immutable list introduced in Java 9.
- `add()`, `remove()`, and `set()` are all unsupported.
- `null` elements are not allowed.

### Key Takeaway

- Use `Arrays.asList()` when existing values must be updated and resizing is unnecessary.
- Use `List.of()` when immutable, fixed, and null-free data is required.

See [ListFactoriesDemo.java](../examples/06-list-factories/ListFactoriesDemo.java).
