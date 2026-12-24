# ArrayDeque Internal Working in Java

`ArrayDeque` (`java.util.ArrayDeque`) is a **resizable circular array** implementation of the `Deque` (Double-Ended Queue) interface. It is the **preferred implementation** for both **FIFO Queues** (replacing `LinkedList`) and **LIFO Stacks** (replacing the legacy synchronized `Stack`).

## 1. Core Data Structure: Resizable Circular Array

Inside `java.util.ArrayDeque`, elements are stored in a contiguous `Object[]` array with two integer pointers (`head` and `tail`) that wrap around the ends of the array:

```java
public class ArrayDeque<E> extends AbstractCollection<E>
        implements Deque<E>, Cloneable, Serializable {

    transient Object[] elements; // Backing circular array (default length: 16, always power of 2 in older JDKs)
    transient int head;          // Index of the element at the FRONT of the deque
    transient int tail;          // Index of the next EMPTY slot at the BACK of the deque
}
```

### Visual Diagram: Circular Array Wrap-Around

Instead of shifting elements on `poll()` or `addFirst()` (which would be $O(n)$), `ArrayDeque` simply moves `head` and `tail` pointers around the array like a ring:

```text
Initial capacity = 8 (indices 0..7)
addLast("A"), addLast("B"), addLast("C"):
  elements: [ "A" | "B" | "C" | null | null | null | null | null ]
              ^                  ^
             head=0            tail=3

pollFirst() -> returns "A", clears slot 0, advances head:
  elements: [ null | "B" | "C" | null | null | null | null | null ]
                      ^     ^
                    head=1 tail=3

addFirst("Z") -> moves head BACKWARD (wraps around if at 0!):
  head = (1 - 1) & (8 - 1) = 0
  elements: [ "Z" | "B" | "C" | null | null | null | null | null ]
              ^                  ^
             head=0            tail=3

If head == 0 and addFirst("Y") is called:
  head = (0 - 1) & 7 = (-1) & 7 = 7  <-- WRAPS AROUND to the END of the array!
  elements: [ "Z" | "B" | "C" | null | null | null | null | "Y" ]
                            ^                                ^
                          tail=3                           head=7
```

## 2. Behind-the-Scenes practiceset1.Execution Flow & Internal Code

### A. Bitwise Wrap-Around Helper
In JDK 8 (when capacity is strictly a power of 2), wrapping around uses a single CPU bitwise AND instead of expensive modulo (`%`):
* Move forward: `(index + 1) & (length - 1)`
* Move backward: `(index - 1) & (length - 1)`

*(In JDK 11+, `ArrayDeque` uses helper methods `inc(i, length)` and `dec(i, length)` with a simple branch check so it doesn't have to strictly double only at powers of 2, though the circular array principle is identical.)*

### B. `addFirst(e)` / `push(e)` ($O(1)$ amortized)
```java
public void addFirst(E e) {
    if (e == null)
        throw new NullPointerException(); // null is NOT allowed
    elements[head = (head - 1) & (elements.length - 1)] = e;
    if (head == tail)
        doubleCapacity(); // Array is full -> double size & linearize!
}
```

### C. `addLast(e)` / `offer(e)` ($O(1)$ amortized)
```java
public void addLast(E e) {
    if (e == null)
        throw new NullPointerException();
    elements[tail] = e;
    if ((tail = (tail + 1) & (elements.length - 1)) == head)
        doubleCapacity();
}
```

### D. `pollFirst()` / `pop()` ($O(1)$)
```java
public E pollFirst() {
    int h = head;
    E result = (E) elements[h];
    if (result == null)
        return null;          // Empty deque
    elements[h] = null;       // Must null out for Garbage Collection!
    head = (h + 1) & (elements.length - 1);
    return result;
}
```

### E. What Happens When the Array Is Full (`doubleCapacity()`)
When `head == tail`, the array is completely full. `doubleCapacity()` allocates a new array of size `2 * oldLength` and **linearizes** the wrapped elements using two `System.arraycopy()` calls:
1. Copy elements from `head` to the end of the old array → placed at index `0` of the new array.
2. Copy elements from `0` to `head` → placed right after the first chunk.
3. Reset `head = 0` and `tail = oldLength`.

## 3. Why `ArrayDeque` Beats `LinkedList` and `Stack`

| Comparison | Why `ArrayDeque` Wins |
| :--- | :--- |
| **`ArrayDeque` vs `Stack`** | Legacy `Stack` extends `Vector` and synchronizes **every** method (unnecessary locking overhead in single-threaded code). `ArrayDeque` is unsynchronized and much faster. |
| **`ArrayDeque` vs `LinkedList`** | `LinkedList` allocates a separate `Node` wrapper object (with `item`, `prev`, `next` pointers) for every element, causing heavy GC pressure and poor CPU cache locality. `ArrayDeque` stores references contiguously in one flat array. |

## 4. Important Characteristics
* **`null` Elements:** **Not allowed** (`NullPointerException`) — because `null` is used internally to detect empty slots in `elements[]`.
* **Duplicates:** **Allowed**.
* **Thread Safety:** **Not thread-safe**. For concurrent use, consider `ConcurrentLinkedDeque` or `LinkedBlockingDeque`.
* **Time Complexity:** $O(1)$ amortized for `addFirst`, `addLast`, `offer`, `poll`, `push`, `pop`, `peek`.

## 5. Real-Life Use Cases (`ArrayDeque`)
* **Undo / Redo History:** Pushing user edits onto an `ArrayDeque` as a LIFO stack (`push()` / `pop()`) in text editors or design tools.
* **Browser Back / Forward Navigation:** Two `ArrayDeque` stacks—one for Back history and one for Forward history.
* **Task Processing Queue (FIFO):** Processing background jobs or print requests in exact arrival order without `LinkedList` node overhead.
* **Sliding Window / BFS Algorithms:** Classic interview use case where you add/remove from both ends in $O(1)$ (e.g., Sliding Window Maximum, Breadth-First Search).