# JVM, Memory Management, and Garbage Collection — Interview Questions

## Source Questions

- Explain the Java class-loading mechanism: bootstrap, platform, application, and custom loaders.
- Explain the Java memory model and runtime memory areas.
- Explain heap, stack, and metaspace.
- How does garbage collection work?
- Explain the differences among CMS, G1 GC, and ZGC.
- How do G1 GC and ZGC differ in pause behavior and design?
- What is a memory leak in a garbage-collected application? How are leaks detected and prevented?
- Compare `StackOverflowError` and `OutOfMemoryError`.
- What is JVM tuning, and which flags or areas are commonly considered?
- Explain JIT compilation and the roles of the interpreter and compiled code cache.

## Class Loading

- What is delegation-based class loading?
- Why can `String.class.getClassLoader()` return `null`?
- What happened to the Java 8 extension-class-loader role in modern Java releases?
- What is the difference between loading, linking, initialization, and use?
- When might a custom class loader be useful?
- Can two class loaders load two different versions of the same class name?

## JVM Memory Areas

- Which data are typically stored on the heap?
- What is stored in a thread stack frame?
- Where is object metadata stored in modern Java?
- What is the code cache?
- How do NIO/direct buffers interact with heap and native memory?
- Which areas does `-Xms`, `-Xmx`, `-Xss`, and metaspace-related configuration affect?

## Garbage Collection

- What is a GC root?
- When is an object eligible for garbage collection?
- What is marking, sweeping, copying, moving, and compacting?
- Why can garbage collection run in a still-reachable object graph?
- Compare generational and region-based collection at a high level.
- What is the difference between GC throughput and pause latency?
- Why is a garbage collector's pause-time target not a guarantee?

## G1 GC

- Why is G1 called Garbage-First?
- Why does G1 use regions?
- What is a pause-time goal, and how can it interact with throughput?
- When is G1 a common choice for server applications?
- What measurements should precede G1 tuning?

## ZGC

- What problem is ZGC intended to solve?
- What are load barriers and pointer metadata used for?
- Are ZGC pauses literally zero?
- How does ZGC support large heaps or low-latency applications?
- What CPU, OS, and hardware concerns should be considered?

## CMS and Migration

- Why was CMS used historically?
- What were fragmentation and deprecation concerns?
- Why is CMS usually not the correct recommendation for new modern-JDK deployments?

## Failure and Diagnosis

- What does a `StackOverflowError` most commonly indicate?
- What should you inspect when seeing `OutOfMemoryError: Java heap space`?
- Why can metaspace or native/direct memory trigger different diagnostics?
- How does a heap dump help identify a leak?
- What is a dominator or retained set at a conceptual level?
- How would you investigate frequent GC pauses?

## JVM Tuning

- What does `-Xms` configure?
- What does `-Xmx` configure, and why should it be based on container limits and workload?
- What does `-Xss` control, and how can excessive thread count affect memory?
- Why should tuning begin with measurements instead of arbitrary flags?
- What trade-offs exist when increasing heap size?

## Reference Sources

- `JAVA_INTERVIEW_PREP_HUB/interview-questions/2025/Interview_Questions_Topic_Wise.txt`
- `JAVA_NOTES/Core Java Interview Questions.java`
- `JAVA_NOTES/Memory Management/`
