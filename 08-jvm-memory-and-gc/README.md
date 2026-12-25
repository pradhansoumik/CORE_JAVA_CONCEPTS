# 08 — JVM, Memory Management, and Garbage Collection

Understand how Java source becomes bytecode and running code, how class loading and runtime memory areas fit together, and how garbage collection and tuning affect application behavior.

## Learning Path

1. Java source, bytecode, JVM, JIT compilation, and class loading.
2. Bootstrap, platform, application, and custom class loaders.
3. Heap, thread stacks, metaspace, code cache, and direct memory.
4. Object reachability, generational or regional collection, and allocation pressure.
5. G1 GC, ZGC, CMS history, and collector trade-offs.
6. `StackOverflowError` versus `OutOfMemoryError`.
7. Memory-leak diagnosis, heap dumps, GC logs, and measurement-led tuning.

## Study Files

- [Concept guide](concepts.md)
  - [JVM architecture, class loading, and tuning](jvm_architecture_class_loading_jvm_tunning.md)
  - [Java memory management and garbage collection](java_memory_management_garbage_collection.md)
- [Interview questions](interview-questions.md)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Reference Sources

1. `CORE_JAVA_CONCEPTS/README.md` defines the JVM, memory, and GC interview scope.
2. `JAVA_INTERVIEW_PREP_HUB/interview-questions/2025/Interview_Questions_Topic_Wise.txt` contributes stack overflow versus out-of-memory, Java Memory Model, GC, memory leaks, and JVM tuning questions.
3. `JAVA_NOTES/Core Java Interview Questions.java` contributes class loading, heap/stack/metaspace, CMS versus G1, G1 versus ZGC, memory leaks, and JVM tuning.
4. `JAVA_NOTES/Memory Management/` contributes class-loader roles, G1/ZGC concepts, and tuning areas.

## Runnable Example

The example targets JDK 17 and uses standard library APIs.

- [JvmMemoryDemo.java](examples/01-memory-areas/JvmMemoryDemo.java)

Compile and run:

```text
javac JvmMemoryDemo.java
java JvmMemoryDemo
```

## Interview Focus

Prioritize the execution path from source to bytecode, class-loader delegation, heap versus stack ownership, reachability and GC cycles, collector choice, and the diagnostic difference between an out-of-memory failure and a stack overflow.

## Completion Check

Complete this topic when you can explain JVM memory areas, draw the class-loading and object-allocation flow, compare at least two collectors, identify likely memory-failure symptoms, and describe a measurement-led tuning process.
