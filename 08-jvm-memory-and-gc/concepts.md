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

For the detailed heap walkthrough, reference types, generations, GC aging, mark-and-sweep, compaction, collector types, G1, and ZGC internals, use:

> **Detailed guide:** [Java Memory Management & Garbage Collection](java_memory_management_garbage_collection.md) includes Stack versus Heap diagrams, strong/weak/soft references, Eden and Survivor behavior, object promotion, GC algorithms, and collector comparisons.

At interview level, remember:

- GC reclaims unreachable objects and removes them from heap residency; reachability from GC roots is the key concept.
- Minor GC primarily processes young-generation objects, while Major/Full GC deals more broadly with older or entire heap populations.
- Mark identifies live or dead reachability; sweep reclaims dead memory; compaction moves survivors into contiguous regions.
- A live cache or static collection may keep objects strongly reachable, so GC cannot reclaim them.
- `System.gc()` is only a request and does not guarantee a collection.

## 5. Collector Summary

Use the detailed GC note for the full diagrams and examples. Keep this concise interview comparison:

| Collector | Threading and pause model | Compaction and fit |
|---|---|---|
| Serial | One GC thread; all application threads typically stop | Simple, small-footprint workloads |
| Parallel | Multiple GC threads; throughput-focused; application work is usually stopped during major phases | Java 8-era default where throughput was prioritized |
| CMS | Mostly concurrent marking; application and GC work overlap | Historical; no old-generation compaction |
| G1 | Region-based, pause-target collection | Balanced throughput and latency; compacts regions; common modern server default |
| ZGC | Mostly concurrent collection with load barriers and pointer metadata | Low-pause, large-heap workloads on supported JDK/platform combinations |

> **Detailed comparison:** [G1, ZGC, and collector internals](java_memory_management_garbage_collection.md) contains the collector workflows and visual explanations.

## 6. `StackOverflowError` versus `OutOfMemoryError`

Use the detailed memory guide for the Stack/Heap walkthrough. Interview distinctions:

- `StackOverflowError`: usually caused by deep or unbounded method-call recursion; a thread's Java or native call stack exceeds its available capacity.
- `OutOfMemoryError`: may be heap, metaspace, native/direct memory, or thread-stack/resource related; inspect the complete error reason and diagnostic data.

> **Detailed guide:** [Stack and heap failure examples](java_memory_management_garbage_collection.md) shows reference, allocation, scope, and heap-generation behavior.

## 7. Reference Types and Eligibility

The detailed note covers strong, weak, and soft references. The interview-level distinctions are:

- **Strong:** normal references keep objects reachable and protected from GC.
- **Weak:** weakly reachable objects are eligible for reclamation during GC cycles, subject to current runtime behavior.
- **Soft:** objects may remain in memory longer as soft references, but the JVM may clear them under memory pressure.
- Reference reassignment or loss of all strong paths makes an object eligible; eligibility does not guarantee exact collection timing.

> **Detailed guide:** [Reference types and heap walkthrough](java_memory_management_garbage_collection.md)

## 8. Memory Diagnostics and Leaks

A garbage-collected application can leak by keeping logically unused objects reachable. The concept guide keeps the diagnostic process concise:

1. Collect heap usage, GC frequency/duration, allocation rate, live-set trend, latency, and container limits.
2. Correlate growth with workload and deployments.
3. Capture a heap or GC diagnostic appropriate to the environment.
4. Find dominators, unexpectedly large retained objects, and retaining references.
5. Fix cache eviction, listener, thread, resource, or lifecycle behavior.
6. Reproduce and verify live-set and GC metrics after the fix.

> **Detailed guide:** [Heap generations and memory-failure concepts](java_memory_management_garbage_collection.md)

## 9. JVM Tuning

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
