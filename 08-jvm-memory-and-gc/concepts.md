# JVM, Memory Management, and Garbage Collection — Concepts

Java manages memory through the JVM, but application code can still create leaks, use excessive heap, or trigger collection pauses. Interview success requires tracing a request from bytecode and class loading through object allocation and collection.

## 1. From Source Code to Execution

This is the JVM execution overview: `javac` → bytecode → class loading → runtime data areas → interpreter/JIT execution.

> **Detailed guide:** [JVM Architecture, Class Loading, and JVM Tuning](jvm_architecture_class_loading_jvm_tunning.md) includes source-to-bytecode diagrams, class-loader hierarchy, linking phases, runtime memory areas, execution engine, and tuning flags.

## 2. Class Loading

Keep the following interview distinctions before opening the detailed guide:

- Java uses delegation-based loading; loaders normally ask a parent before loading themselves.
- Bootstrap loads core runtime classes, platform loads platform modules, application loads classpath/module-path application classes, and custom loaders add plugin or isolated loading behavior.
- Loading, linking, and initialization are separate phases.

> **Detailed guide:** [Class-loading subsystem](jvm_architecture_class_loading_jvm_tunning.md) covers loader sources, delegation, `Load/Link/Initialize`, symbolic references, `ClassNotFoundException`, and `NoClassDefFoundError`.

## 3. Runtime Memory Areas

Use this short map and refer to the detailed note for diagrams and JVM-flag-level study:

- **Heap:** objects and arrays.
- **Java stacks:** thread call frames and local references.
- **PC register:** each thread's next instruction location.
- **Metaspace:** class metadata in modern Java.
- **Native method stack:** native method execution context.
- **Code cache/direct memory:** JIT/native and NIO-related memory areas.

> **Detailed guide:** [Runtime data areas](jvm_architecture_class_loading_jvm_tunning.md) explains heap, method area/metaspace, PC register, Java stack, native stack, and the PermGen-to-Metaspace evolution.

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

Use tuning only after identifying the relevant bottleneck or failure mode. The detailed architecture note lists the heap, stack, classpath, PermGen, collector, and memory-region flags in one place.

> **Detailed guide:** [JVM tuning and optimization](jvm_architecture_class_loading_jvm_tunning.md) covers tuning goals, key JVM flags, memory regions, GC flag selection, and when tuning should begin.

Core principles remain:

- `-Xms` and `-Xmx` set initial and maximum heap size.
- `-Xss` sets Java thread stack size.
- Collector selection changes throughput, pause, CPU, and heap-behavior trade-offs.
- More heap or threads can solve one constraint while increasing collection cost or native memory pressure.

## Interview Answer Pattern

Use this structure:

1. Define the JVM area or mechanism.
2. Explain ownership and reachability.
3. Show the allocation or failure flow.
4. Mention the likely symptom or diagnostic.
5. Compare alternatives or trade-offs.
