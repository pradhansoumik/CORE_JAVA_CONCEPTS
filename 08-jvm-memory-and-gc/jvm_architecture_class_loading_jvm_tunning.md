# Core Java: JVM Architecture

## Overview: From Source Code to Execution

```text
   MyApp.java
       │
  javac MyApp.java
       ▼
  MyApp.class (byte code)
       │
   java MyApp  ◄──── [ JVM instance will get created ]
       │
```

### To Load & Execute

```text
┌───────────────────────────┐              ┌───────────────────────────┐
│  Your application's       │              │  .class file of           │
│  .class files             │              │  Java API                 │
└─────────────┬─────────────┘              └─────────────┬─────────────┘
              │                                          │
              └───────────────► ┌──────────────┐ ◄───────┘
                                │ Class Loader │
                                └──────┬───────┘
                                       │ (byte code)
                                       ▼
                              ┌──────────────────┐
                              │ Execution Engine │
                              └────────┬─────────┘
 ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┼ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─
                                       │ (Native method calls)
                                       ▼
                                 ┌───────────┐
                                 │  Host OS  │
                                 └───────────┘
```

## High-Level JVM Architecture

```text
                       ┌─────────────────────────┐
                       │ ① Class Loader Subsystem│
                       └────────────┬────────────┘
                                    ▲
                                    ▼
┌────────────────────────────────────────────────────────────────────┐
│ ② Runtime Data Areas (Memory)                                      │
│  ┌─────────────┐ ┌──────┐ ┌───────┐ ┌────────────┐ ┌────────────┐  │
│  │ Method Area │ │ Heap │ │ Stack │ │PC Register │ │Native      │  │
│  │             │ │      │ │       │ │            │ │Method Stack│  │
│  └─────────────┘ └──────┘ └───────┘ └────────────┘ └────────────┘  │
└───────────┬──────────────────────────┬─────────────────────────────┘
            ▲                          ▲
            ▼                          ▼
   ┌──────────────────┐      ┌───────────────────┐      ┌──────────────────┐
   │ Execution Engine │ ◄──► │   Native Method   │ ◄─── │  Native Method   │
   │                  │      │  Interface (JNI)  │      │ Libraries (.dll) │
   └──────────────────┘      └───────────────────┘      └──────────────────┘
```

## ① Class Loading Subsystem

Loads classes from different sources like **`.jar`**, **`.class` file**, and **network socket** dynamically at runtime (essential for modularity, extensibility, and frameworks like **Spring** and **Hibernate**) through three phases:

```text
  [ (a) Load ]  ───►  [ (b) Link ]  ───►  [ (c) Initialize ]
```

### (a) Load — Loading Bytecode into Memory

| Class Loader | What It Loads | Source / Location | Special Notes |
| :--- | :--- | :--- | :--- |
| **1. Bootstrap ClassLoader** *(Primordial)* | Core / internal Java classes (e.g., `java.lang`, `java.util`) | **Java 9+:** Java Runtime Image (`JRT`)<br>**Java 8 & earlier:** `rt.jar` (`jre/lib`) | Written in **native code**; represented as `null` in Java (e.g., `String.class.getClassLoader()` returns `null`) |
| **2. Platform ClassLoader** *(formerly Extension ClassLoader)* | Platform-specific classes, modules, and additional JARs | **Java 9+:** Module path (e.g., `java.sql`)<br>**Java 8 & earlier:** `jre/lib/ext` (`java.ext.dirs`) | Replaced the older Extension ClassLoader in Java 9+ |
| **3. System ClassLoader** *(Application ClassLoader)* | `.class` files from your application's classpath (e.g., `Main.class`, Spring Boot classes) | Default: current directory (`CLASSPATH`, `-cp`, or `-classpath` to change) | Child of Platform / Extension ClassLoader |
| **4. Custom ClassLoader** | Dynamically loaded, encrypted, or isolated module classes | Custom logic (network, encrypted files, plugins) | Extend `java.lang.ClassLoader` and override `findClass(String name)` |

#### Custom ClassLoader Example
```java
public class MyClassLoader extends ClassLoader {
    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        // Custom logic to load class bytes (e.g., from encrypted files or plugins)
        throw new ClassNotFoundException(name);
    }
}
```

#### Useful For:
* Loading classes from encrypted files
* Dynamic plugin systems
* Isolating modules in large applications

> **Doubt Clarified: What does "written in native code" mean?**
> * It means developed in a low-level language like **C or C++**, interacting directly with the OS and hardware—outside the JVM.
> * The **Bootstrap ClassLoader** is implemented in native code because:
>   1. It needs to start up **before** the JVM loads any Java classes.
>   2. It interacts with the core runtime and memory management.
>   3. It is optimized for performance and low-level access.

### (b) Link

| Phase | Responsibility |
| :--- | :--- |
| **Verify** | Verifies the byte code and checks compatibility. |
| **Prepare** | Allocates memory for **static variables** (class-level variables). Some static variables are set to their **default value**, which will get initialized to the actual value during the *Initialize* phase. |
| **Resolve** | **Symbolic references** get resolved here. |

> **What are Symbolic References?**
> * Reference to another class
> * Reference to constant pool

### (c) Initialize

* Actual values of **static members** are initialized.
* In the *Prepare* phase, when memory was allocated, some variables held default values; in the *Initialize* phase, they are set to their **actual values**.

### Key Points (Exceptions & Errors)

> **`ClassNotFoundException`**
> Happens when the Class Loader fails to load the byte code of the corresponding class we mentioned.

> **`NoClassDefFoundError` (`ClassDefNotFoundException`)** *(Resolve Phase)*
> If class `X` has a reference to class `Y`, and class `Y` cannot be found, then this error will be thrown. It happens in the **Resolve** phase.

## ② Runtime Data Areas (Memory)

The Runtime Data Areas consist of five components:
1. **(a) Method Area**
2. **(b) Heap Space**
3. **(c) PC Register**
4. **(d) Java Stacks**
5. **(e) Native Method Stacks**

### (a) Method Area

* **Class metadata** is stored inside this area.
* **Class metadata includes:** class names, method signatures, and constants pool.
* Evolution: **PermGen** *(before Java 8)* → **Metaspace** *(since / after Java 8)*.
* `OutOfMemoryError` can occur from this phase.

| Area | JVM Flag | Sizing Behavior |
| :--- | :--- | :--- |
| **PermGen** *(before Java 8)* | `-XX:MaxPermSize` | **Fixed** in size |
| **Metaspace** *(Java 8+)* | *(Dynamic)* | Grows **dynamically** with main memory (grows automatically by default) |

### (b) Heap

* **Object data** is stored here (e.g., `new Student()`).
* Class fields are also stored in the heap.
* **Can be tuned using:** `-Xms`, `-Xmx`

### (c) PC Register (Program Counter Register)

* **Program Counter** → pointer to the **next instruction** to be executed.

```text
  PC ──► Thread 1 ──► Thread 2 ──► Thread 3
```

### (d) Stack & (e) Native Method Stack

* Maintains **Method Call Stacks** — e.g., method `A` calls method `B`, which further calls `C`...

```text
┌──────────────────────┐
│     Stack frame      │ ──────► ( (e) Native method stack )
├──────────────────────┤
│     Stack frame      │
├──────────────────────┤
│     Stack frame      │
└──────────────────────┘
```

* **To tune Java stack:** `-Xss`
* **`StackOverflowError`:** Occurs due to not giving any exit criteria for a recursive call.
* **Thread Safety:**
  * **Stack memory is Thread Safe.**
  * For different threads, there are different stack frames defined.
  * Stacks keep track of the **currently executing method** for a thread.

## ③ Execution Engine

The Execution Engine consists of four components:
1. **(a) Interpreter**
2. **(b) JIT Compiler**
3. **(c) HotSpot Profiler**
4. **(d) GC (Garbage Collector)**

### (a) Interpreter
* Reads byte code **line by line** and interprets it into **native machine code**.

### (b) JIT (Just-In-Time) Compiler
* For repetitive code, the JVM observes the **hot code** with the help of HotSpot profiling, and **JIT compiles the hot code** for better performance (instead of the interpreter).
* Only the **hot code** (code that runs many times) gets compiled by JIT.
* The interpreter will **not** repeatedly interpret repetitive code or multiple iterations after a certain threshold, because doing so slows down performance. Instead, the **JIT compiler runs in parallel** to optimize performance by compiling the hot spot code so that further execution is much faster.

### (c) HotSpot Profiler
* Keeps an eye on the byte codes that are running and gathers a lot of different statistics.
* **Key Role:** It helps the JIT compiler compile frequently used instructions.

### (d) GC (Garbage Collector)
* Responsible for cleaning **unused classes, objects, and memory areas**.

## ④ JVM Tuning & Optimization

**JVM tuning** is the process of optimizing the configuration and behavior of the JVM to improve the **performance, scalability, and reliability** of Java applications.

### Why Tune the JVM?
* **Performance Issues:** Fix slow response times, lag, or crashes.
* **Resource Management:** Prevent memory hogging and CPU overuse.
* **Scalability:** Ensure the app can handle more users or data.
* **Stability:** Avoid dreaded errors like `OutOfMemoryError` or `StackOverflowError`.

### Key Areas of JVM Tuning

#### 1. Memory Management
| Flag | Purpose | Example |
| :--- | :--- | :--- |
| **`-Xmx`** | Maximum heap memory | `-Xmx2G` (2 GB) |
| **`-Xms`** | Initial heap memory | `-Xms512M` (512 MB) |
| **`-Xss`** | Thread stack size (memory per thread) | `-Xss1M` (1 MB) |

#### 2. Garbage Collection (GC)
* GC automatically removes unused objects to free memory.
* Tuning GC involves choosing the right collector (e.g., **G1**, **ZGC**) and adjusting GC-related flags to **reduce pause times** and **improve throughput**.

#### 3. JVM Memory Regions
```text
JVM Memory
├── Heap Memory
│   ├── Young Generation (Eden + Survivor spaces)
│   └── Old Generation (Tenured space)
└── Non-Heap Memory
    ├── Metaspace (post-Java 8)
    ├── Code Cache
    ├── Stack Memory (method calls & local variables)
    └── Direct Memory (NIO operations)
```

### When to Tune
* App feels sluggish or unresponsive
* High latency or CPU usage
* Frequent GC pauses
* Memory errors (`OutOfMemoryError`, `StackOverflowError`) or crashes

## Quick JVM Tuning Flags Summary

| Flag | Area Tuned |
| :--- | :--- |
| `-cp` / `-classpath` | Application / System Class Loader classpath |
| `-XX:MaxPermSize` | PermGen *(before Java 8)* |
| `-Xms`, `-Xmx` | Heap memory (initial / max) |
| `-Xss` | Java Stack size (memory per thread) |