# JVM, Memory Management, and Garbage Collection — Concepts

Java manages memory through the JVM, but application code can still create leaks, use excessive heap, or trigger collection pauses. Interview success requires tracing a request from bytecode and class loading through object allocation and collection.

## 1. From Source Code to Execution

1. `javac` compiles `.java` source to platform-independent bytecode in `.class` files.
2. The JVM loads classes on demand.
3. The class loader validates and loads bytecode, prepares and resolves types, and initializes static state.
4. The interpreter executes bytecode initially or the JIT compiler converts frequently executed paths to native code.

JDK, JRE, and JVM have distinct roles:

- JDK: development tools and compiler plus a runtime environment.
- JRE: runtime libraries and JVM, though modern JDK distributions are commonly distributed and invoked directly.
- JVM: class loading, bytecode execution, memory management, and JIT support.

## 2. Class Loading

Java uses a delegation model. A loader normally asks its parent first, reducing duplicate or conflicting core classes.

- **Bootstrap class loader:** loads core Java runtime classes and modules; represented by `null` in some Java APIs.
- **Platform class loader:** loads platform modules such as `java.sql`; it replaces the older extension-loader role in modern Java.
- **Application/System class loader:** loads application classes from the classpath or module path.
- **Custom class loader:** loads plugin or framework classes from a custom source and may isolate class identities.

Class loading includes loading, linking (verification, preparation, resolution), and initialization. A class can be initialized only once in a particular class-loader identity context.

## 3. Runtime Memory Areas

The exact JVM implementation may vary, but these conceptual areas are important.

- **Heap:** shared object storage and array storage; controlled primarily through `-Xms`, `-Xmx`, and collector settings.
- **Thread stacks:** thread-local call frames, local variables, operand stacks, and return information; controlled partly by `-Xss`.
- **Metaspace:** class metadata in native memory from Java 8 onward.
- **Code cache:** JIT-generated native code and runtime-generated code metadata.
- **Direct memory:** off-heap memory used by APIs such as NIO buffers; not unlimited merely because it is outside the heap.
- **Native memory:** OS-level allocations used by the JVM and native libraries.

A reference and the object it identifies are not always held in the same conceptual area. A thread stack can hold a reference to an object that is stored in the heap.

## 4. Garbage Collection

A garbage collector reclaims objects that are unreachable from GC roots. Typical roots include active thread stacks, static fields, JNI references, and active managed runtime structures.

GC is not an application memory-limit answer:

- It does not make every reference eligible merely because the reference is no longer used in a large local scope.
- A live cache or static collection can hold objects reachable indefinitely.
- Memory pressure can increase pause frequency or force repeated collections.

Modern collectors use different designs:

- Heap is conceptually divided into generations in many collectors, though regional collectors add region-based organization.
- Collection can include marking reachable objects, reclaiming unreachable memory, and occasionally compacting or moving live objects.
- Weak references, soft references, and finalization are not substitutes for explicit lifecycle design.

## 5. G1 GC

G1 is a region-based, predominantly generational collector that prioritizes regions with high reclaimable garbage and respects a pause-time target when possible.

**Strong fit:** balanced throughput and latency for typical server applications, including Spring Boot services.

**Trade-offs:** pause prediction is probabilistic, region remapping and mixed collection have costs, and tuning beyond basic heap and pause settings should be data-driven.

**Key idea:** pause targets are goals, not guarantees.

## 6. ZGC

ZGC is a low-pause collector that uses load barriers and pointer metadata/colored-pointer techniques to perform most relocation work concurrently. It is designed for large heaps and low pause targets.

**Strong fit:** applications where short pauses matter and heap sizes are large, subject to JDK/platform support and workload behavior.

**Trade-offs:** hardware and runtime constraints, throughput cost, CPU pressure, and platform-specific support may matter.

ZGC pauses are not literally zero. The application normally continues while concurrent work proceeds, but GC safepoints and phases still create measurable pauses.

## 7. Collector Comparison

| Concern | G1 | ZGC | CMS (historical) |
|---|---|---|---|
| Main design | Region-based, pause-target collection | Mostly concurrent region collection with low pauses | Mostly concurrent old-generation collection |
| Typical strength | Balanced throughput and latency | Very low pauses on supported workloads/large heaps | Historical throughput and short pauses in suitable workloads |
| Main risk | Throughput or pauses if sizing is wrong | CPU/OS constraints and tuning interactions | Fragmentation and deprecation/removal in modern releases |
| Interview framing | General-purpose server collector | Low-latency, large-heap collector | Legacy collector used for comparison only |

CMS is useful for historical migration discussions, but it is not an appropriate default choice for new modern-JDK work.

## 8. `StackOverflowError` versus `OutOfMemoryError`

`StackOverflowError` usually means thread call depth or native stack demand exceeds its limit. Common causes include endless recursion or unexpectedly deep call chains.

`OutOfMemoryError` is broader and may indicate:

- Java heap exhausted.
- Metaspace exhausted.
- Native or direct memory exhausted.
- Stack or thread creation failure depending on the JVM/JDK report.

Read the exact `OutOfMemoryError` message and GC/heap data. The generic type alone does not identify the memory area.

## 9. Memory Leaks and Diagnosis

A leak in a garbage-collected app is typically a reachable object graph that is no longer logically useful. Common sources include static collections, caches with missing eviction, listeners never removed, thread pools/threads never stopped, and connection pools leaked by application code.

Diagnosis process:

1. Capture metrics: heap usage, GC frequency/duration, allocation rate, live set, and latency.
2. Correlate with workload and deployments.
3. Collect heap/thread/GC diagnostics appropriate to the failure.
4. Find dominators and object-growth patterns in a heap dump.
5. Fix the retaining reference or lifecycle issue.
6. Retest with the original workload and observe GC and memory behavior.

## 10. JVM Tuning

Tuning begins with evidence and a clear objective:

- `-Xms`: initial heap size.
- `-Xmx`: maximum heap size.
- `-Xss`: thread stack size.
- `-XX:+UseG1GC` or `-XX:+UseZGC`: collector selection.
- Collector pause target and region settings should be changed only with workload evidence.

Tuning is trade-off work. A larger heap may reduce collection frequency but may increase collection cost or hide leaks. More threads require more stack and native memory. A pause target may increase CPU or reduce throughput.

## Interview Answer Pattern

Use this structure:

1. Define the JVM area or mechanism.
2. Explain ownership and reachability.
3. Show the allocation or failure flow.
4. Mention the likely symptom or diagnostic.
5. Compare alternatives or trade-offs.
