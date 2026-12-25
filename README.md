# CORE_JAVA_CONCEPTS

A structured, interview-focused Core Java roadmap for an experienced Java developer. Work through the topics in order, building understanding from language fundamentals to runtime behavior, concurrency, and modern Java.

## How to use this roadmap

Complete one topic at a time. For each topic:

1. Read or prepare the concept notes for each subtopic.
2. Write small examples for behavior that is easy to misunderstand.
3. Practice explaining the concept, its trade-offs, and a real use case aloud.
4. Answer the interview checks without looking at the notes.
5. Mark the topic complete only when you can explain both the API and the reasoning behind its behavior.

Use **JDK 17** for baseline examples unless a topic explicitly covers a newer release. Keep version-specific examples labeled with their minimum Java version. Java 25 is an LTS release; verify feature availability against the release being discussed when writing version notes.

## Roadmap

| Step | Topic | Priority | Status |
|---|---|---|---|
| 01 | Java Basics | Core | ✅ Done |
| 02 | Arrays & Strings | Core | ✅ Done |
| 03 | OOP Concepts | Core | ✅ Done |
| 04 | Exception Handling | Core | ✅ Done |
| 05 | Generics | Core | ✅ Done |
| 06 | Java Collections Framework | Core | ✅ Done |
| 07 | Java 8 Features: Lambdas, Functional Interfaces, Optional, and Streams | Core | ✅ Done |
| 08 | JVM, Memory Management, and Garbage Collection | Core | [ ] Not started |
| 09 | Multithreading and Concurrency | Senior focus | [ ] Not started |
| 10 | Serialization and Deserialization | Further study | [ ] Not started |
| 11 | Java Reflection API | Further study | [ ] Not started |
| 12 | Java Annotations | Further study | [ ] Not started |
| 13 | Java 11, 17, 21, and 25 Features | Core | [ ] Not started |

## Topic Details

### 01. Java Basics

- Java platform overview: JDK, JRE, JVM, source code, bytecode, and execution flow.
- Primitive types, reference types, variables, scope, initialization, and default values.
- Operators, control flow, basic array syntax, varargs, and wrapper classes; array behavior and interview scenarios are covered in **02. Arrays & Strings**.
- Pass-by-value, including what happens when object references are passed to methods.
- Basic reference identity, `equals`, and `hashCode`; detailed String equality and behavior are covered in **02. Arrays & Strings**.
- Access modifiers, `static`, `final`, `this`, `super`, and initialization order.
- Reading code snippets: overload resolution, conversions, evaluation order, and output prediction.

**Interview checks:** Predict a short code snippet's output; explain pass-by-value; explain why equal objects must have equal hash codes.

### 02. Arrays & Strings

- Array declaration, creation, initialization, defaults, indexing, fixed length, and bounds errors.
- Primitive arrays versus arrays of references; copying arrays and aliasing.
- Multidimensional arrays, jagged arrays, and common array traversal patterns.
- Useful `Arrays` operations: sorting, searching, comparison, copying, and string formatting.
- Array covariance, runtime store checks, and why generic arrays have restrictions.
- Why `String` is immutable and what that means for references and string operations.
- The String Pool: literals, compile-time constant expressions, `new String(...)`, runtime concatenation, and `intern()`.
- `==` versus `equals()` for strings; object identity versus content equality.
- Concatenation with `+`: readability, repeated concatenation in loops, and when to use `StringBuilder`.
- `String` versus `StringBuilder` versus `StringBuffer`; mutability, synchronization, and use cases.
- How immutability helps with safe sharing, stable hash codes, pooling, and security-sensitive values.
- Code-output scenarios involving array references, String literals, concatenation, pooling, and equality.

**Interview checks:** Explain array copying and aliasing; compare array limitations with collection behavior; explain the String Pool; predict identity and equality results; explain why String is immutable; choose between `String`, `StringBuilder`, and `StringBuffer` for a scenario.

### 03. OOP Concepts

- Classes, objects, state, behavior, and encapsulation.
- Abstraction with abstract classes and interfaces; choosing between them.
- Inheritance versus composition; constructors and parent-constructor invocation.
- Overloading versus overriding; compile-time selection versus runtime polymorphism.
- Static method hiding versus instance method overriding; why `main` is not overridden.
- Multiple inheritance limits in Java and resolving conflicting interface default methods (diamond problem).
- Interface default and static methods; functional-interface constraints.
- SOLID principles, especially Open/Closed, applied to small Java examples.

**Interview checks:** Compare an interface and abstract class; explain the diamond problem; trace constructor execution; distinguish overload, override, and hide.

### 04. Exception Handling

- `Throwable`, `Error`, and `Exception`; checked versus unchecked exceptions.
- `try`, `catch`, `finally`, `throw`, and `throws`; catch ordering and propagation.
- Designing custom exceptions and choosing where to handle versus propagate failures.
- Try-with-resources, `AutoCloseable`, and suppressed exceptions.
- Exception wrapping, preserving causes, and avoiding swallowed or overly broad catches.

**Interview checks:** Compare checked and unchecked exceptions; explain try-with-resources cleanup; describe when an exception should be handled or propagated.

### 05. Generics

- Generic classes, interfaces, methods, constructors, and type inference.
- Bounded type parameters and multiple bounds.
- Invariance, wildcards, upper and lower bounds, and PECS (`Producer Extends, Consumer Super`).
- Type erasure, raw types, heap pollution, and limitations of generics at runtime.
- Designing type-safe reusable APIs and understanding generic restrictions.

**Interview checks:** Explain why `List<Integer>` is not a subtype of `List<Number>`; choose between `? extends T` and `? super T`; explain type erasure.

### 06. Java Collections Framework

- Collection hierarchy and core contracts: `Iterable`, `Collection`, `List`, `Set`, `Queue`, and `Map`.
- Choosing arrays, `ArrayList`, `LinkedList`, `HashSet`, `LinkedHashSet`, `TreeSet`, and queues/deques.
- `HashMap` internals: hashing, buckets, collisions, resizing, and key equality requirements.
- `LinkedHashMap`, `TreeMap`, ordering, comparators, and sorted versus insertion order.
- `Hashtable` versus `HashMap` versus `ConcurrentHashMap`; thread-safety guarantees and use cases.
- Iterators, fail-fast behavior, safe removal, and common modification mistakes.
- Complexity and memory trade-offs; choosing a structure for filtering, lookup, ordering, or uniqueness.

**Interview checks:** Explain `HashMap` lookup and collision handling; compare `Hashtable` and `ConcurrentHashMap`; choose a collection for unique values; solve a student-filtering scenario.

### 07. Java 8 Features: Lambdas, Functional Interfaces, Optional, and Streams

#### Lambdas and functional interfaces

- Functional-interface definition and `@FunctionalInterface`.
- Standard interfaces: `Predicate`, `Function`, `Consumer`, `Supplier`, and the `UnaryOperator`/`BinaryOperator` families.
- Lambda syntax, method references, target typing, and effectively-final variable capture.
- Default and static interface methods introduced in Java 8.

#### Optional

- Creating and transforming an `Optional`; `map`, `flatMap`, `filter`, and terminal operations.
- `orElse` versus `orElseGet`; avoiding eager fallback work and unsafe `get()` calls.
- Appropriate use as a return type and cases where it should not be used.

#### Streams

- Sources, intermediate operations, terminal operations, laziness, and single-use streams.
- `map`, `filter`, `flatMap`, `distinct`, `sorted`, `reduce`, and common collectors.
- Grouping and frequency counting; encounter order; stateful versus stateless operations.
- Why a pipeline needs a terminal operation; when `peek` is useful and why it is not a general side-effect hook.
- Reversing data with streams: no general in-place reverse operation; choose an appropriate ordered collection or explicit transformation.
- Parallel streams: when they may help, when they hurt, and shared-state hazards.

**Practice problems:** Find duplicate characters, find the longest word, count word frequency, sort employees by salary, and trace a pipeline that has no terminal operation.

**Interview checks:** Explain stream laziness; distinguish `map` and `flatMap`; explain `orElse` versus `orElseGet`; identify when `peek` runs.

### 08. JVM, Memory Management, and Garbage Collection

- From `.java` source to bytecode, class loading, linking, initialization, and execution.
- Class loaders and delegation model; class initialization triggers.
- Runtime memory areas: heap, Java stacks, program counter, native method stacks, and metaspace.
- Stack frames, local variables, object references, and object allocation at a conceptual level.
- JIT compilation and the interpreter/compiler roles.
- Reachability, garbage collection, generations/regions at a high level, and collector trade-offs.
- Memory leaks in garbage-collected applications, heap-dump concepts, and common symptoms.
- `StackOverflowError` versus `OutOfMemoryError`; likely causes and diagnostic direction.

**Interview checks:** Compare stack overflow and out-of-memory errors; describe where objects and references are typically held; explain why garbage collection does not prevent memory leaks.

### 09. Multithreading and Concurrency

- Process versus thread; creating tasks with `Runnable` and `Callable`.
- Thread lifecycle, interruption, daemon threads, and coordination basics.
- Race conditions, critical sections, atomicity, visibility, and ordering.
- Java Memory Model and happens-before relationships.
- `synchronized`, intrinsic locks, `volatile`, and their guarantees and limitations.
- Why `volatile` does not make compound operations such as `count++` atomic.
- Atomic variables and compare-and-set; choosing atomic operations versus locks.
- Executor framework, fixed thread pools, task queues, shutdown, rejection, and pool sizing considerations.
- `Future` versus `CompletableFuture`; composition, combining tasks, exceptions, cancellation, and timeouts.
- Concurrent collections, safe publication, immutable shared state, and deadlock prevention.
- Java 21 virtual threads: intended workloads, scalability characteristics, and limits.

**Practice problems:** Make a shared counter correct across 100 threads; explain what could go wrong with a fixed thread pool; compose asynchronous tasks and handle failure.

**Interview checks:** Explain the JMM; compare `volatile`, synchronization, and atomics; compare `Future` and `CompletableFuture`; describe `ConcurrentHashMap` use in concurrent code.

### 10. Serialization and Deserialization

- Object serialization concepts and `Serializable`.
- `serialVersionUID`, compatibility, transient fields, and object graph behavior.
- Custom serialization hooks at a conceptual level.
- Risks of native Java deserialization, trust boundaries, and safer data-exchange alternatives.
- Serialization versus JSON or other application-level formats.

**Interview checks:** Explain `serialVersionUID`; discuss compatibility and why untrusted serialized input is dangerous.

### 11. Java Reflection API

- `Class` objects and inspecting classes, methods, fields, constructors, and modifiers.
- Reading and invoking members reflectively; accessibility and module boundaries.
- Runtime annotations with reflection.
- Legitimate uses, performance/maintainability trade-offs, and risks of bypassing encapsulation.

**Interview checks:** Explain what reflection enables; give a framework-style use case; describe its costs and limitations.

### 12. Java Annotations

- Built-in annotations and compile-time versus runtime metadata.
- Defining custom annotations; `@Target`, `@Retention`, and `@Documented`/`@Inherited` where relevant.
- Reading runtime annotations with reflection.
- Annotation processing at compile time versus runtime inspection.
- How frameworks use annotations, while keeping framework-specific behavior in the relevant framework notes.

**Interview checks:** Compare `SOURCE`, `CLASS`, and `RUNTIME` retention; explain how a custom annotation is declared and discovered.

### 13. New Features in Java 11, 17, 21, and 25

Study this after the Java 8 foundations. For each feature, capture: release, problem solved, a short example, compatibility considerations, and whether it is relevant to the target role.

- **Java 11:** local-variable syntax for lambda parameters, standard `HttpClient`, useful `String` and `Files` APIs, and runtime/build changes relevant to migration.
- **Java 17:** records, sealed classes, pattern matching for `instanceof`, switch expressions, text blocks, and strong encapsulation/migration considerations.
- **Java 21:** virtual threads, record patterns, pattern matching for `switch`, sequenced collections, and relevant finalized language/runtime features.
- **Java 25:** review the current LTS release's finalized language, library, and JVM changes; distinguish finalized features from preview/incubator features and verify details against official release notes.
- **`var`:** local-variable type inference, legal contexts, readability, and why it is not dynamic typing.
- **Migration:** Java 8-to-17 (and later) compatibility checks, build-tool and dependency support, removed/encapsulated APIs, test coverage, staged rollout, and runtime validation.

**Interview checks:** Explain a Java 8-to-17 migration approach; compare records and ordinary classes; explain `var`; identify which release introduced a feature and whether it is finalized.

## Study Order and Checkpoints

1. **Language foundation:** Java Basics, Arrays & Strings, OOP, Exception Handling, and Generics.
2. **Everyday APIs:** Collections, then Java 8 functional features and Streams.
3. **Runtime depth:** JVM/memory/GC, followed by Multithreading and Concurrency.
4. **Advanced runtime features:** Serialization, Reflection, and Annotations.
5. **Current Java:** Java 11/17/21/25 features and migration discussion.
6. **Revision:** Revisit interview checks, practice code-output questions, and explain one production trade-off per topic.

## Topic Completion Checklist

- [ ] I can explain the core concepts without reading the notes.
- [ ] I can trace or write a small example and explain its output.
- [ ] I can answer the interview checks and likely follow-up questions.
- [ ] I can describe a practical use case, limitation, or trade-off.
- [ ] I have noted version-specific behavior where applicable.

## Common Topic Structure

Use the same structure for every topic. Keep the topic overview and navigation in `README.md`, the visual explanations and concept notes in `concepts.md`, direct interview questions in `interview-questions.md`, and runnable Java programs in `examples/`. Keep interview scenarios in their own `scenario-based/` directory so you can add a separate record after each interview.

```text
02-arrays-and-strings/
	README.md
	concepts.md
	examples/
		01-array-basics/
			ArrayBasicsDemo.java
		02-string-pool/
			StringPoolDemo.java
	interview-questions.md
	scenario-based/
		01-string-concatenation-scenario.md
```

Copy the repository-level `templates/SCENARIO_TEMPLATE.md` when adding a scenario. Name each file descriptively and include the interview date/company only when you want to record it. Keep unanswered scenarios as prompts with blank analysis sections; add your approach, trade-offs, follow-up questions, and final outcome after the interview.

Do not create all topic files in advance. Complete one topic at a time using the shared structure. Prepare the topic README and concept guide, add focused interview questions and runnable examples, then add scenario records only for real or concrete source scenarios.

The current next topic is **08. JVM, Memory Management, and Garbage Collection**.
