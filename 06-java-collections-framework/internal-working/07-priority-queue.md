# PriorityQueue Internals

## Source Checked

Oracle JDK 17.0.9: `java.base/java/util/PriorityQueue.java`; insertion and removal use sift-up and sift-down operations.

## Binary Heap Picture

A priority queue is backed by an array representing a binary heap. For a min-heap, each parent is less than or equal to its children; the smallest element sits at the root.

```text
          2
        /   \
       5     7
      / \
     9   8

array: [2, 5, 7, 9, 8]
```

The array is not fully sorted. It only guarantees the heap relationship between each parent and its children.

## `offer()` and `poll()` Flow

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

Use it for task scheduling, Dijkstra's algorithm, top-N problems, and dispatching work by urgency.
