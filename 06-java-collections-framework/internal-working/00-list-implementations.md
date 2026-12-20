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

See [ListFactoriesDemo.java](../examples/00-list-factories/ListFactoriesDemo.java).

---

## 🔍 `ArrayList` Internal Resizing (`grow()`)

* **Lazy allocation:** `new ArrayList<>()` starts with an empty array (`DEFAULTCAPACITY_EMPTY_ELEMENTDATA`, length `0`). It allocates the **default capacity of `10`** only when the **first element** is added.
* **Growth factor (1.5x):** Whenever `size == elementData.length`, `grow()` increases capacity by **50%**:
  ```java
  int newCapacity = oldCapacity + (oldCapacity >> 1); // 10 -> 15 -> 22 -> 33 -> ...
  ```
* **Performance tip:** If you know the approximate size ahead of time (e.g., 10,000 items), pass it to the constructor `new ArrayList<>(10_000)` to avoid repeated `Arrays.copyOf()` reallocations.

---

## 🔗 `LinkedList` Internals

### Source Checked
Oracle JDK 17.0.9: `java.base/java/util/LinkedList.java`.

### ✅ What It Is
- A **doubly-linked list** implementation that implements **both `List<E>` and `Deque<E>`**.
- Stores elements in separate `Node<E>` objects scattered across heap memory—**no contiguous backing array**.
- Not thread-safe and **allows `null` values and duplicates**.
- Maintains insertion order.

### 🧱 Internal Structure (ASCII Diagram)

```text
  first                                                        last
    │                                                            │
    ▼                                                            ▼
┌───────────────────┐     ┌───────────────────┐     ┌───────────────────┐
│ prev: null        │◄────┤ prev              │◄────┤ prev              │
│ item: "A"         │     │ item: "B"         │     │ item: "C"         │
│ next              ├────►│ next              ├────►│ next: null        │
└───────────────────┘     └───────────────────┘     └───────────────────┘
```

### 💻 Core Internal Code (`LinkedList.java`)

#### 1. Fields & `Node<E>` Inner Class
```java
transient int size = 0;
transient Node<E> first; // Head pointer
transient Node<E> last;  // Tail pointer

private static class Node<E> {
    E item;
    Node<E> next;
    Node<E> prev;

    Node(Node<E> prev, E element, Node<E> next) {
        this.item = element;
        this.next = next;
        this.prev = prev;
    }
}
```

#### 2. Appending at the End: `add(E e)` → `linkLast(E e)` — $O(1)$
```java
public boolean add(E e) {
    linkLast(e);
    return true;
}

void linkLast(E e) {
    final Node<E> l = last;
    final Node<E> newNode = new Node<>(l, e, null);
    last = newNode;
    if (l == null)
        first = newNode; // List was empty
    else
        l.next = newNode;
    size++;
    modCount++;
}
```

#### 3. Indexed Lookup: `get(int index)` → `node(int index)` — $O(n)$
`LinkedList` optimizes traversal by checking whether `index` is in the **first half** or **second half** of the list:
```java
public E get(int index) {
    checkElementIndex(index);
    return node(index).item;
}

Node<E> node(int index) {
    // Compare index with size / 2 (size >> 1)
    if (index < (size >> 1)) {
        Node<E> x = first;
        for (int i = 0; i < index; i++)
            x = x.next;      // Walk forward from head
        return x;
    } else {
        Node<E> x = last;
        for (int i = size - 1; i > index; i--)
            x = x.prev;      // Walk backward from tail
        return x;
    }
}
```
> **Note:** Even with bidirectional traversal, worst-case lookup is still $O(n/2) = O(n)$—which is why `LinkedList` does **not** implement the `RandomAccess` marker interface.

#### 4. Removal: `unlink(Node<E> x)` — $O(1)$ (once node reference is known)
```java
E unlink(Node<E> x) {
    final E element = x.item;
    final Node<E> next = x.next;
    final Node<E> prev = x.prev;

    if (prev == null) {
        first = next;        // Removing head
    } else {
        prev.next = next;
        x.prev = null;
    }

    if (next == null) {
        last = prev;         // Removing tail
    } else {
        next.prev = prev;
        x.next = null;
    }

    x.item = null;           // Help GC
    size--;
    modCount++;
    return element;
}
```

### 🧠 Key Features & Performance Trap
- **Memory Overhead:** Every single element allocates a `Node` object (object header + 3 references: `item`, `prev`, `next`), using roughly **4–6× more memory** than `ArrayList`.
- **Poor CPU Cache Locality:** Nodes live at random heap addresses, causing frequent CPU cache misses during iteration.
- **Hidden Cost of `add(index, e)` / `remove(index)`:** Relinking pointers is $O(1)$, **but finding the index first via `node(index)` is $O(n)$**.

### 🎯 Real-Life Use Cases
- **`ArrayList`:** API response DTOs, paginated database query results, caching lookup lists where indexed reads dominate.
- **`CopyOnWriteArrayList`:** Event listeners / observer lists, application feature flags, routing/config registries read by every HTTP thread and updated rarely.
- **`LinkedList`:** Music playlist / browser back-forward navigation, undo/redo history, or pure `Queue`/`Deque` usage that explicitly requires `null` elements (otherwise prefer **`ArrayDeque`**, which is faster and more memory-efficient).

### ⚖️ `ArrayList` vs `LinkedList`

| Feature | `ArrayList` | `LinkedList` |
| :--- | :--- | :--- |
| **Internal Structure** | Resizable `Object[]` | Doubly-linked `Node<E>` |
| **`get(index)`** | $O(1)$ | $O(n)$ |
| **`add(e)` (at end)** | Amortized $O(1)$ | $O(1)$ |
| **`addFirst()` / `removeFirst()`** | $O(n)$ (shifts array) | $O(1)$ (relinks pointers) |
| **`RandomAccess` Marker** | Yes | No |
| **Memory per Element** | Low (1 reference slot) | High (`Node` + `prev` + `next` + `item`) |
| **Cache Locality** | High (contiguous memory) | Low (scattered heap nodes) |
| **Interfaces** | `List` | `List` + `Deque` |