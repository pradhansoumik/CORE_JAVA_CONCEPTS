# Core Java: Memory Management & Garbage Collection

---

## 1. Memory Management Overview

Memory in Java is broadly divided into **2 types**, both created by the **JVM** and stored in **RAM**:

1. **(a) Stack**
2. **(b) Heap**

---

### 1. (a) Stack Memory

* Stores **temporary variables**, **primitive data types** (e.g., `int`, `boolean`), and a **separate memory block (Stack Frame)** for each method.
* Once a method's scope ends, its stack frame is deleted in **LIFO (Last-In, First-Out)** order.
* A stack frame / block stores **data members, local variables, and references to Heap objects**.
* **Each Thread has its own Stack memory** (thread-safe).
* Stores references to Heap objects and String Constant Pool references inside Heap:
  * **Strong reference**
  * **Weak reference**
  * **Soft reference**
* If stack memory becomes full → throws **`java.lang.StackOverflowError`**.

#### Stack-to-Heap Reference Diagram

```text
┌───────────────────┐          Strong Ref.          ┌───────────────────┐
│      Stack        │ ────────────────────────────► │       Heap        │
│     Person p      │                               │   new Person()    │
└───────────────────┘                               └───────────────────┘
```

#### Method Scope & LIFO Deletion

```java
someMethod() {  // ◄── Stack frame / block created
    // Object refs, local variables, primitives live here
}               // ◄── Scope ends here:
                //     Stack frame/block is deleted; all object refs &
                //     local variables are deleted in LIFO manner.
```

---

### 1. (b) Heap Memory

* **Heap stores objects**, and there is **no fixed order** of allocating memory (unlike Stack's LIFO order).
* References to those objects are stored in the **Stack**.
* It also contains the **SCP (String Constant Pool)**.
* Garbage Collector is used to delete unreferenced objects from the heap
  * Mark & Sweep Algorithm
  * Types of Garbage Collector i.e. Single GC, Parallel GC, G1 and CMS ( concurrent mark & sweep )
* It is **shared across all threads**.
* If heap memory becomes full → throws **`java.lang.OutOfMemoryError`**.

---

### (c) Stack vs. Heap: Step-by-Step Code Walkthrough

```java
public class MemoryManagement
{
    public static void main(String[] args)
    {
        int primitiveVariable1 = 10;                  // Primitive -> Stack
        Person personObj = new Person();              // Object -> Heap; ref -> Stack
        String stringLiteral = "24";                  // Literal -> String Pool (in Heap)
        MemoryManagement memObj = new MemoryManagement();
        memObj.memoryManagementTest(personObj);
    }

    private void memoryManagementTest(Person personObj)
    {
        Person personObj2 = personObj;                // Points to SAME Person object
        String stringLiteral2 = "24";                 // Reuses "24" in String Pool
        String stringLiteral3 = new String("24");     // Creates NEW String object in Heap
    }
}
```

#### Step 1: Inside `memoryManagementTest()` (Both Frames Active)

```text
          STACK (LIFO)                             HEAP
┌──────────────────────────────┐     ┌─────────────────────────────────────┐
│ Frame: memoryManagementTest()│     │   ┌─────────────────────────────┐   │
│  • stringLiteral3 ───────────┼─────┼──►│  "24" (new String object)   │   │
│  • stringLiteral2 ───────────┼─────┼──┐└─────────────────────────────┘   │
│  • personObj2 ───────────────┼───┐ │  │                                  │
│  • personObj ────────────────┼───┤ │  │  ┌─────── String Pool ───────┐   │
├──────────────────────────────┤   │ │  └─►│           "24"            │◄┐ │
│ Frame: main()                │   │ │     └───────────────────────────┘ │ │
│  • memObj ───────────────────┼───┼─┼────► [ MemoryManagement Object ]  │ │
│  • stringLiteral ────────────┼───┼─┼───────────────────────────────────┘ │
│  • personObj ────────────────┼───┼─┼────► [ Person Object ] ◄────────────┘
│  • primitiveVariable1 = 10   │   └─┘             ▲
└──────────────────────────────┘                   │ (personObj2 & personObj)
```

#### Step 2: `memoryManagementTest()` Ends (`}`) → LIFO Cleanup
* The `memoryManagementTest()` stack frame is popped in **LIFO order** (`stringLiteral3`, `stringLiteral2`, `personObj2`, `personObj` are removed from Stack).
* The `new String("24")` object in the Heap now has **no references** and becomes eligible for GC.

#### Step 3: `main()` Ends (`}`) → Stack Cleared
* The `main()` stack frame is popped in **LIFO order** (`memObj`, `stringLiteral`, `personObj`, `primitiveVariable1` are removed).
* The **Stack is now empty**, and all remaining Heap objects (`MemoryManagement`, `Person`, `"24"`) have **no references**—so the **Garbage Collector** deletes them from the Heap.

> once the stack is cleared & all the references are deleted but the objects are in the heap. So that's where garbage collector's work comes.
  Garbage Collector will delete all the unreferenced Objects from the Heap.

> Garbage Collector runs periodically & JVM controls when to run the garbage collect. Or We can also tell the JVM to run the garbage collector using System.gc() but this doesn't guarantee
  that GC will run that is why all of this is Kla automatic memory management. The frequency of GC running is directly proportional to how much of the heap memory is currently full.
---

### (d) Types of References in Java

| Reference Type | Behavior During GC | Example |
| :--- | :--- | :--- |
| **Strong Reference** | Default reference. As long as a strong reference exists in the Stack, **GC cannot delete** the object from the Heap. | `Person pObj = new Person();` |
| **Weak Reference** | As soon as **GC runs**, the object is **deleted immediately** even if a weak reference still points to it. Accessing it post-GC returns `null`. | `WeakReference<Person> weakObj = new WeakReference<>(new Person());` |
| **Soft Reference** | A gentler form of weak reference: GC deletes the object **only when there is a shortage of Heap memory**. If sufficient space exists, GC keeps it. | `SoftReference<Person> softObj = new SoftReference<>(new Person());` |

#### Reference Reassignment (Making Objects Eligible for GC)
```java
Person obj1 = new Person(); // Object A created in Heap
Person obj2 = new Person(); // Object B created in Heap
obj1 = obj2;                // obj1 now points to Object B -> Object A is unreferenced & eligible for GC
```

---

### (e) Heap Generations & Non-Heap Architecture

```text
       Heap                                       Non-Heap
┌─────────────────────┬─────────────────────┐   ┌────────────────────┐
│  Young Generation   │   Old Generation    │   │ PermGen /          │
│                     │  (Tenured Gen)      │   │ Metaspace          │
└─────────────────────┴─────────────────────┘   └────────────────────┘
```

#### Inside Young Generation

```text
                        ┌─────── Survivors ───────┐
┌───────────────────────┬───────────┬─────────────┐
│         Eden          │    S0     │     S1      │
└───────────────────────┴───────────┴─────────────┘
```

> **Note:** Every time new objects are created, they are created in **Eden** only.

#### Evolution: PermGen vs. Metaspace (Java 8)

* **PermGen (Permanent Generation):** Was **part of Heap memory** before Java 8. It was **not expandable** (fixed size), so once full it threw `OutOfMemoryError`.
* **Metaspace (since Java 8):** Moved to **Non-Heap** (native memory). It is **expandable** dynamically.
* **What Metaspace Stores:**
  * **Class metadata** (blueprint information about classes from which objects are created)
  * **Constants**
  * **Class variables** *(Interview footnote: in Java 8+, static class variables actually live on the Heap inside the `java.lang.Class` object, while class metadata lives in Metaspace).*

```text
Before Java 8:
Heap ──► ┌──────────────┬──────────────┬─────────────────────────┐
         │  Young Gen   │   Old Gen    │         PermGen         │
         └──────────────┴──────────────┴─────────────────────────┘
                                         ▲ Not expandable (fixed)

Java 8 and Later:
Heap ──► ┌──────────────┬──────────────┐   ┌─────────────────────┐ ◄── Non-Heap
         │  Young Gen   │   Old Gen    │   │      Metaspace      │
         └──────────────┴──────────────┘   └─────────────────────┘
                                               ▲ Expandable
```

| Heap Region | GC Type | Sub-areas / Notes |
| :--- | :--- | :--- |
| **Young Generation** | **Minor GC** | `Eden`, `Survivors` (`S0`, `S1`) |
| **Old / Tenured Generation** | **Major GC** | Long-lived objects |
| **PermGen → Metaspace** | *(Class metadata)* | Part of Heap before Java 8; Non-Heap & expandable in Java 8+ |

---

## 2. Garbage Collectors (GC) & How It Works

### Automatic Memory Management & `System.gc()`

* Garbage Collector runs **periodically**, and the **JVM controls** when to run it.
* You can *request* the JVM to run GC using **`System.gc()`**, but **this does not guarantee that GC will run**—which is why Java is known for **Automatic Memory Management**.
* The frequency of GC running is **directly proportional to how full the Heap memory currently is**.

---

### Mark & Sweep Algorithm

```text
Mark & Sweep
  ├──► Mark:  Marks the objects which no longer have references (allowed to be deleted).
  └──► Sweep: Removes the marked objects from memory & moves surviving
              objects into one of the Survivor spaces (S0 or S1) with an age counter.
```

* An **age** counter is added to surviving objects, and this age **increases subsequently** with each GC cycle they survive.

---

### Minor GC (Young Generation) — Concrete Object-Aging Trace (`O1`–`O9`)

* This entire process in the Young Generation is called **Minor GC**.
* It is **very fast** and happens **periodically**.
* **End-of-cycle guarantee:** After every Minor GC run, **Eden is completely free**, and **one of the Survivor spaces (`S0` or `S1`) is also completely free**.

#### Cycle 1: Objects Created in Eden → First Minor GC
1. 5 new objects (`O1, O2, O3, O4, O5`) are created in **Eden**.
2. `O2` and `O5` lose their references.
3. **Minor GC runs:** Marks & deletes `O2, O5`; moves survivors (`O1, O3, O4`) to **`S0`** with **`age = 1`**.

```text
Before GC 1:  Eden [ O1, O2(X), O3, O4, O5(X) ] | S0 [ ]                   | S1 [ ]
After  GC 1:  Eden [ ]                          | S0 [ O1(1), O3(1), O4(1) ] | S1 [ ]
```

#### Cycle 2: More Objects Created → Second Minor GC
1. 2 new objects (`O6, O7`) are created in **Eden**.
2. `O4` (in `S0`) and `O7` (in `Eden`) lose their references.
3. **Minor GC runs:** Deletes `O4, O7`; moves survivors from both `Eden` (`O6`) and `S0` (`O1, O3`) into **`S1`** and increments their ages.

```text
Before GC 2:  Eden [ O6, O7(X) ] | S0 [ O1(1), O3(1), O4(1)(X) ] | S1 [ ]
After  GC 2:  Eden [ ]           | S0 [ ]                        | S1 [ O6(1), O1(2), O3(2) ]
```

#### Cycle 3: Threshold Reached (`age = 3`) → Promotion to Old Generation
* **Threshold:** The maximum **age** value of surviving objects (configurable) before promotion.
* **Promotion:** Surviving objects that reach the threshold age are moved from the **Young Generation** to the **Old Generation**.

Suppose the **threshold age is set to `3`**:
1. 2 new objects (`O8, O9`) are created in **Eden**.
2. `O3` (in `S1`) and `O8` (in `Eden`) lose their references.
3. **Minor GC runs:**
   * Deletes `O3, O8`.
   * Moves `O9` (`age = 1`) and `O6` (`age = 2`) into **`S0`**.
   * `O1` reaches **`age = 3`** (threshold) → **Promoted to Old Generation**.

```text
Before GC 3:  Eden [ O8(X), O9 ] | S0 [ ]              | S1 [ O6(1), O1(2), O3(2)(X) ] | Old [ ]
After  GC 3:  Eden [ ]           | S0 [ O9(1), O6(2) ] | S1 [ ]                        | Old [ O1(3) ]
```

---

### Major GC (Old Generation)

* The **Old Generation** contains objects that have been **alive for a long time** (often large objects with many references still used by the application).
* GC in the Old Generation is **more time-consuming** than in the Young Generation because GC does not run here as frequently.
* In the Old Generation, GC marks objects that have **no references** and deletes them from memory.
* This process is called **Major GC**.

---

## 3. Mark & Sweep vs. Mark & Sweep with Compaction

```text
Initial State (X = marked for GC):
┌─────┬─────┬─────┬─────┬─────┬─────┐
│ objX│ obj │ obj │ objX│ obj │ objX│
└─────┴─────┴─────┴─────┴─────┴─────┘
   ▲                 ▲           ▲
  GC                GC          GC

After Mark & Sweep (Fragmented Memory):
┌─────┬─────┬─────┬─────┬─────┬─────┐
│Free │ obj │ obj │Free │ obj │Free │
└─────┴─────┴─────┴─────┴─────┴─────┘

After Mark & Sweep with Compaction (Sequential Memory):
┌─────┬─────┬─────┬─────┬─────┬─────┐
│ obj │ obj │ obj │Free │Free │Free │
└─────┴─────┴─────┴─────┴─────┴─────┘
```

### Why Compaction Matters

* **Memory becomes sequential** (eliminates fragmentation).
* It **compacts the remaining surviving objects** together.
* It **frees a contiguous block of space at the end**, making it easy and fast to store new objects.

---

## 4. Summary of Garbage Collection

* **Purpose:** GC is used to delete **unreferenced objects** from the **Heap**.
* **Core Algorithm:** Mark & Sweep (with or without Compaction).
* **Types of GC:**
  1. **Serial (Single) GC**
  2. **Parallel GC** *(Default in Java 8)*
  3. **CMS (Concurrent Mark & Sweep)**
  4. **G1 GC (Garbage-First)** *(Default in Java 9+)*
  5. **ZGC (Z Garbage Collector)**

---

## 5. Types of Garbage Collectors

### 1. Serial GC

```text
┌─────────────────────────┬─────────────────────────┐
│    Young Generation     │     Old Generation      │
│       (Minor GC)        │       (Major GC)        │
└────────────▲────────────┴────────────▲────────────┘
             │                         │
         1 Thread                  1 Thread
```

* **Only 1 thread** works for cleanup in both Young and Old generations.
* GC is a very expensive task: whenever a GC process starts, **all application threads are paused** (*Stop-The-World*).
* Therefore, Serial GC is **very slow**, leading to **longer pause times** for an application.

---

### 2. Parallel GC *(Default in Java 8)*

* **Multiple threads** work together for garbage collection (thread count scales based on **CPU configuration**).
* Comparatively **less pause time** than Serial GC.
* Hence, it is **much faster than Serial GC**.

---

### 3. Concurrent Mark & Sweep (CMS)

* **Application threads and GC threads run concurrently.**
* Because of this, application threads are generally **not paused** while GC threads work (*though zero pause is not 100% guaranteed*).
* **Drawback:** **No memory compaction** happens in CMS.

> CMS skips memory compaction by design because relocating objects safely requires stopping application threads, which directly contradicts CMS's core goal of keeping Stop-The-World (STW) pauses short.
---

### 4. G1 GC (Garbage-First)

* An **improved version of CMS**.
* Tries to minimize application thread pauses and **supports memory compaction**.
* **Result:**
  * **Throughput ↑** (increased)
  * **Latency ↓** (decreased)

---

## 6. Deep Dive: G1 GC & ZGC

### Design Philosophy

| Collector | Core Philosophy | Best Suited For |
| :--- | :--- | :--- |
| **G1 GC** | Targets regions with the most garbage first—hence *"Garbage-First."* | Predictable performance and high throughput |
| **ZGC** | Uses **load barriers** and **colored pointers** to track memory without stopping the world. | Ultra-low latency at scale, even with massive heaps |

### Real-World Scenarios

* **G1 GC:** Ideal for **Spring Boot microservices**, enterprise apps, and systems where latency matters but isn’t ultra-critical.
* **ZGC:** Perfect for **trading platforms**, **real-time analytics**, or **AI workloads** where even 50ms pauses are unacceptable.

### How ZGC Works Without Long Pauses

> **Imagine This Scenario:** You’re running a massive Java app. The garbage collector wants to clean up and move objects around (like tidying up a messy room), but it doesn’t want to pause your app while doing it. How does it pull that off?

#### 🎨 Colored Pointers — Like Sticky Notes on Objects

Every object in memory has a pointer. ZGC adds a few extra bits to that pointer—like putting a colored sticky note on each object:

* **Green:** *"This object is fine."*
* **Yellow:** *"This object is being moved."*
* **Red:** *"This object is old and needs checking."*

These colors help ZGC know what’s happening with each object **without stopping the app**.

#### 🚪 Load Barriers — The Bouncer at the Door

Whenever your app tries to access an object, it goes through a **load barrier**—like a bouncer checking the sticky note:

* If the object is being moved, the barrier says: *"Hold on, let me redirect you to the new location."*
* If it’s fine, the barrier lets it through instantly.

This way, ZGC can move objects around in the background, and your app keeps running smoothly, never noticing the shuffle.

#### 🧩 Why It Works So Well

* **No long pauses.**
* **No broken references.**
* **Works even with huge heaps** (think terabytes).