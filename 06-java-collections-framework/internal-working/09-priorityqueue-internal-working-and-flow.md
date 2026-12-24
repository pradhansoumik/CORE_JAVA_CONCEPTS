# PriorityQueue Internal Working in Java

`PriorityQueue` (`java.util.PriorityQueue`) is a queue implementation where elements are ordered according to their **priority** rather than strict FIFO (First-In, First-Out) insertion order. By default, the **smallest element** (natural order) has the highest priority and sits at the head of the queue.

Under the hood, `PriorityQueue` is backed by a **resizable flat array** (`Object[] queue`) organized as a **Binary Min-Heap**.

## 1. Core Data Structure: Array-Backed Binary Min-Heap

Inside `java.util.PriorityQueue`, there are no `Node` objects or `left`/`right` pointers. Instead, it stores a complete binary tree inside a plain array:

```java
public class PriorityQueue<E> extends AbstractQueue<E>
    implements java.io.Serializable {

    private static final int DEFAULT_INITIAL_CAPACITY = 11;

    // Flat array representing a balanced binary heap
    transient Object[] queue;

    // Number of elements currently in the queue
    int size;

    // Optional Comparator (null = use Comparable natural ordering)
    private final Comparator<? super E> comparator;
}
```

### The Heap Index Math (Why No Pointers Are Needed)

For any element at array index $i$:

* **Parent index:** $\lfloor (i - 1) / 2 \rfloor$ (`(i - 1) >>> 1`)
* **Left child index:** $2i + 1$ (`(i << 1) + 1`)
* **Right child index:** $2i + 2$ (`left + 1`)

**Min-Heap Property:** Every parent node is **less than or equal to** ($\le$) both of its children. As a result, **`queue[0]` is always the smallest (highest-priority) element**.

### Visual Diagram: Heap Tree vs. Internal Array

```text
PriorityQueue<Integer> pq = new PriorityQueue<>();
pq.offer(30); pq.offer(10); pq.offer(20); pq.offer(50); pq.offer(40);

         Logical Binary Min-Heap                 Actual Array (queue[])
                 [ 10 ]                    ┌────┬────┬────┬────┬────┐
                /      \                   │ 10 │ 30 │ 20 │ 50 │ 40 │
            [ 30 ]    [ 20 ]               └────┴────┴────┴────┴────┘
            /    \                           0    1    2    3    4
        [ 50 ]  [ 40 ]

  Index checks:
  - Parent of index 1 (30) is (1-1)/2 = 0 (10)  -> 10 <= 30 ✓
  - Left child of index 1 (30) is 2*1+1 = 3 (50) -> 30 <= 50 ✓
  - Right child of index 1 (30) is 2*1+2 = 4 (40) -> 30 <= 40 ✓
```

> **Note:** Siblings (`30` and `20`) are **not** guaranteed to be sorted relative to each other—only the parent $\le$ child rule is enforced.

## 2. Behind-the-Scenes practiceset1.Execution Flow & Internal Code

### `offer()` and `poll()` Flow

```mermaid
flowchart TD
    A[offer value] --> B[Append at array end]
    B --> C[Sift up: compare with parent]
    C -->|higher priority| D[Move parent down]
    C -->|correct position| E[Stop]
    F[poll root] --> G[Save root result]
    G --> H[Move last element to root]
    H --> I[Sift down: compare children]
    I -->|child has higher priority| J[Move child up]
    I -->|heap restored| K[Stop]
```

- `peek()` reads the root in $O(1)$.
- `offer()` and `poll()` take $O(\log n)$.
- Iteration does not promise sorted order; repeatedly polling yields priority order.
- A `Comparator` controls what “higher priority” means.

> Use it for task scheduling, Dijkstra's algorithm, top-N problems, and dispatching work by urgency.


### A. `offer(e)` / `add(e)` — Insertion via `siftUp()` ($O(\log n)$)

1. If `e == null`, throws **`NullPointerException`** (no `null` elements allowed).
2. If `size >= queue.length`, calls `grow()` to resize the backing array:
   * If old capacity $< 64$: doubles size + 2 (`oldCap + (oldCap + 2)`).
   * If old capacity $\ge 64$: grows by **50%** (`oldCap + (oldCap >> 1)`).
3. Calls **`siftUp(size, e)`**:
   * Places `e` at the end of the array (index `size`).
   * Compares `e` with its parent at `(k - 1) >>> 1`.
   * While `e < parent`, swaps the parent down and moves `e` up until the Min-Heap property is restored.

```java
public boolean offer(E e) {
    if (e == null)
        throw new NullPointerException(); // null is NOT allowed

    modCount++;
    int i = size;
    if (i >= queue.length)
        grow(i + 1);       // Resizes array (+100% if <64, else +50%)

    siftUp(i, e);          // Place at index 'i' and bubble UP
    size = i + 1;
    return true;
}

private void siftUp(int k, E x) {
    if (comparator != null)
        siftUpUsingComparator(k, x, queue, comparator);
    else
        siftUpComparable(k, x, queue);
}

private static <T> void siftUpComparable(int k, T x, Object[] es) {
    Comparable<? super T> key = (Comparable<? super T>) x;
    while (k > 0) {
        int parent = (k - 1) >>> 1;     // (k - 1) / 2
        Object e = es[parent];
        if (key.compareTo((T) e) >= 0)  // Heap property satisfied!
            break;
        es[k] = e;                      // Pull parent down
        k = parent;                     // Move index up to parent
    }
    es[k] = key;                        // Place new element in its final slot
}
```

```text
Insert 5 into [10, 30, 20, 50, 40]:
  1. Place 5 at index 5 (child of index 2 -> value 20)
  2. 5 < 20 -> move 20 down, 5 moves to index 2 (parent is index 0 -> value 10)
  3. 5 < 10 -> move 10 down, 5 moves to index 0 (root)
  Result array: [5, 30, 10, 50, 40, 20]
```

### B. `poll()` — Removal via `siftDown()` ($O(\log n)$)

1. Saves the root element **`result = queue[0]`** (the highest-priority item).
2. Decrements `size` and takes the **last element** `x = queue[size]`, setting `queue[size] = null`.
3. Calls **`siftDown(0, x)`**:
   * Places `x` at the root (`0`) conceptually.
   * Compares `x` with the **smaller** of its two children.
   * While `x > smallerChild`, promotes the smaller child up and pushes `x` down until the heap property holds.
4. Returns `result`.

```java
public E poll() {
    final Object[] es;
    final E result;

    if ((result = (E) ((es = queue)[0])) != null) { // Root (min element)
        modCount++;
        final int n;
        final E x = (E) es[(n = --size)]; // Grab LAST element
        es[n] = null;                     // Clear last slot for GC
        if (n > 0) {
            final Comparator<? super E> cmp;
            if ((cmp = comparator) == null)
                siftDownComparable(0, x, es, n);
            else
                siftDownUsingComparator(0, x, es, n, cmp);
        }
    }
    return result;
}

private static <T> void siftDownComparable(int k, T x, Object[] es, int n) {
    Comparable<? super T> key = (Comparable<? super T>) x;
    int half = n >>> 1; // Loop only while k has at least one child (non-leaf)
    while (k < half) {
        int child = (k << 1) + 1;   // Left child: 2*k + 1
        Object c = es[child];
        int right = child + 1;      // Right child: 2*k + 2

        // Pick the SMALLER of left & right child
        if (right < n && ((Comparable<? super T>) c).compareTo((T) es[right]) > 0)
            c = es[child = right];

        if (key.compareTo((T) c) <= 0) // Heap property satisfied!
            break;
        es[k] = c;                     // Pull smaller child up
        k = child;                     // Move index down to child
    }
    es[k] = key;                       // Place moved element in its final slot
}
```

### C. `peek()` — Inspect Head ($O(1)$)

* Simply returns `queue[0]` without modifying the heap (returns `null` if empty).

```java
public E peek() {
    return (E) queue[0];
}
```

## 3. Important Characteristics & Interview Traps

* **Max-Heap (Highest Value First):** Java's `PriorityQueue` is a Min-Heap by default. For a Max-Heap, pass `Collections.reverseOrder()` (or a custom `Comparator`):
  ```java
  PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
  ```
* **Iteration Is NOT Sorted (Classic Trap):** Using a `for-each` loop, `iterator()`, or printing `System.out.println(pq)` traverses the **raw `queue[]` array**, so elements do **not** appear in sorted order. The **only** way to get elements in priority order is by calling `poll()` repeatedly until empty.
* **`Comparable` / `Comparator` Required:** Like `TreeSet`/`TreeMap`, custom objects must implement `Comparable` or you must supply a `Comparator`, otherwise insertion throws `ClassCastException`.
* **`null` Elements:** **Not allowed** (`NullPointerException`).
* **Duplicates:** **Allowed** (unlike `TreeSet`, which rejects duplicates when `compareTo() == 0`).
* **Thread Safety:** **Not thread-safe**. Use **`PriorityBlockingQueue`** for concurrent producer-consumer scenarios.

## 4. Real-Life Use Cases (`PriorityQueue`)

* **Hospital Emergency Room (Triage):** Patients are treated based on the **severity** of their condition (critical heart attack before a minor sprain), not simply who walked through the door first.
* **Operating System CPU Task Scheduling:** High-priority system processes run before background tasks, even if the background task arrived earlier.
* **Airport Boarding / Baggage Handling:** First-class, elderly, or urgent connecting-flight passengers are processed ahead of regular economy boarding lines.
* **Customer Support Ticket Queues:** Escalated "P1 / Production Down" tickets jump to the front of the queue ahead of low-priority "Feature Request" tickets.
* **Top-K Problems (e.g., Top 10 Trending Songs / Highest Scores):** Using a fixed-size Min-Heap of size $K$ efficiently tracks the top $K$ items from a huge stream of data in $O(n \log K)$ time.

## 5. Quick Comparison: `PriorityQueue` vs `ArrayDeque` vs `TreeSet`

| Feature | `PriorityQueue` | `ArrayDeque` | `TreeSet` |
| :--- | :--- | :--- | :--- |
| **Underlying Structure** | Array-backed **Binary Min-Heap** | Resizable **Circular Array** | **Red-Black Tree** (`TreeMap`) |
| **Ordering** | Priority (`Comparable` / `Comparator`) | FIFO / LIFO (insertion order) | Always fully sorted |
| **Duplicates Allowed?** | **Yes** | **Yes** | **No** |
| **`null` Allowed?** | **No** | **No** | **No** |
| **Peek / Get Head** | $O(1)$ (`queue[0]`) | $O(1)$ (`head`) | $O(\log n)$ (`first()`) |
| **Insert / Poll** | $O(\log n)$ | $O(1)$ amortized | $O(\log n)$ |
| **Sorted Iteration?** | **No** (only via `poll()`) | N/A (insertion order) | **Yes** |