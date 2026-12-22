# Java 8: Streams API

## 1. What is a Stream?

* A **Stream** is a **pipeline** through which elements from a data source (like a `Collection`, array, or I/O channel) pass.

* While elements flow through the pipeline, you can perform operations like **filtering, mapping, sorting, and reducing**.

* Useful for **bulk processing** and can easily leverage **parallel processing** on multi-core CPUs.

### The 3-Step Stream Pipeline

```
  [ Collection / Array / Source ]
                 │
         Step 1: Create Stream
                 ▼
  ┌─────────────────────────────┐
  │       Stream Pipeline       │
  └──────────────┬──────────────┘
                 │
         Step 2: Intermediate Operations (LAZY)
         (filter, map, flatMap, distinct, sorted, peek, limit, skip)
                 ▼
  ┌─────────────────────────────┐
  │    Transformed Stream(s)    │  <-- Executed ONLY when terminal op is called
  └──────────────┬──────────────┘
                 │
         Step 3: Terminal Operation (EAGER)
         (collect, reduce, count, forEach, min, max, findFirst, anyMatch)
                 ▼
  ┌─────────────────────────────┐
  │        Final Output         │  <-- Stream is now CLOSED / CONSUMED
  └─────────────────────────────┘

```

### Traditional Loop vs. Stream Example

```
List<Integer> salaryList = Arrays.asList(3000, 4100, 9000, 1000, 3500);

// Traditional approach
int count = 0;
for (Integer salary : salaryList) {
    if (salary > 3000) {
        count++;
    }
}
System.out.println("Total Employee with salary > 3000: " + count); // 3

// Using Stream API
long output = salaryList.stream()
                        .filter((Integer sal) -> sal > 3000)
                        .count();
System.out.println("Total Employee with salary > 3000: " + output); // 3

```

## 2. Different Ways to Create a Stream

```
// 1. From a Collection
List<Integer> salaryList = Arrays.asList(3000, 4100, 9000, 1000, 3500);
Stream<Integer> streamFromList = salaryList.stream();

// 2. From an Array
Integer[] salaryArray = {3000, 4100, 9000, 1000, 3500};
Stream<Integer> streamFromArray = Arrays.stream(salaryArray);

// 3. From Static Method Stream.of()
Stream<Integer> streamFromOf = Stream.of(1000, 3500, 4000, 9000);

// 4. From Stream.Builder
Stream.Builder<Integer> streamBuilder = Stream.builder();
streamBuilder.add(1000).add(9000).add(3500);
Stream<Integer> streamFromBuilder = streamBuilder.build();

// 5. From Stream.iterate() (Infinite stream — always pair with limit!)
Stream<Integer> streamFromIterate = Stream.iterate(1000, (Integer n) -> n + 5000).limit(5);
// Produces: 1000, 6000, 11000, 16000, 21000

```

## 3. Intermediate Operations (Lazy)

Intermediate operations transform a stream into another stream so multiple operations can be chained together. **They are lazy**—nothing executes until a terminal operation is invoked.

| \# | Operation | Description | 
| ----- | ----- | ----- | 
| 1 | `filter(Predicate<T>)` | Filters elements matching a condition | 
| 2 | `map(Function<T, R>)` | Transforms each element into another value/type | 
| 3 | `flatMap(Function<T, Stream<R>>)` | Iterates over nested collections and flattens them into a single stream | 
| 4 | `distinct()` | Removes duplicate elements (uses `equals()` / `hashCode()`) | 
| 5 | `sorted()` / `sorted(Comparator)` | Sorts elements (natural order or custom comparator) | 
| 6 | `peek(Consumer<T>)` | Lets you inspect/debug elements as they flow through the pipeline | 
| 7 | `limit(long maxSize)` | Truncates the stream to at most `maxSize` elements | 
| 8 | `skip(long n)` | Skips the first `n` elements of the stream | 
| 9 | `mapToInt(ToIntFunction<T>)` | Returns a primitive `IntStream` (avoids boxing overhead) | 
| 10 | `mapToLong(ToLongFunction<T>)` | Returns a primitive `LongStream` | 
| 11 | `mapToDouble(ToDoubleFunction<T>)` | Returns a primitive `DoubleStream` | 

### Code Examples

```
// 1. filter()
Stream<String> nameStream = Stream.of("HELLO", "EVERYBODY", "HOW", "ARE", "YOU", "DOING");
List<String> filteredNames = nameStream
        .filter((String name) -> name.length() <= 3)
        .collect(Collectors.toList());
// Output: [HOW, ARE, YOU]

// 2. map()
List<String> lowerNames = Stream.of("HELLO", "EVERYBODY", "HOW", "ARE", "YOU", "DOING")
        .map((String name) -> name.toLowerCase())
        .collect(Collectors.toList());
// Output: [hello, everybody, how, are, you, doing]

// 3. flatMap()
List<List<String>> sentenceList = Arrays.asList(
        Arrays.asList("I", "LOVE", "JAVA"),
        Arrays.asList("CONCEPTS", "ARE", "CLEAR"),
        Arrays.asList("ITS", "VERY", "EASY")
);
List<String> words = sentenceList.stream()
        .flatMap((List<String> sentence) -> sentence.stream().map(String::toLowerCase))
        .collect(Collectors.toList());
// Output: [i, love, java, concepts, are, clear, its, very, easy]

// 4. distinct()
Integer[] arr = {1, 5, 2, 7, 4, 4, 2, 0, 9};
Stream<Integer> distinctStream = Arrays.stream(arr).distinct();
// Output: 1, 5, 2, 7, 4, 0, 9

// 5. sorted()
Stream<Integer> ascStream = Arrays.stream(arr).sorted();
// Output: 0, 1, 2, 2, 4, 4, 5, 7, 9
Stream<Integer> descStream = Arrays.stream(arr).sorted((val1, val2) -> val2 - val1);
// Output: 9, 7, 5, 4, 4, 2, 2, 1, 0

// 6. peek()
List<Integer> numbers = Arrays.asList(2, 1, 3, 4, 6);
List<Integer> result = numbers.stream()
        .filter(val -> val > 2)
        .peek(val -> System.out.println(val)) // Prints: 3, 4, 6
        .map(val -> -1 * val)
        .collect(Collectors.toList());

// 7. limit() & 8. skip()
List<Integer> limited = numbers.stream().limit(3).collect(Collectors.toList()); // [2, 1, 3]
List<Integer> skipped = numbers.stream().skip(3).collect(Collectors.toList());  // [4, 6]

// 9. mapToInt()
List<String> strNums = Arrays.asList("2", "1", "4", "7");
int[] numberArray = strNums.stream()
        .mapToInt(val -> Integer.parseInt(val))
        .toArray();
// Output: [2, 1, 4, 7]

```

## 4. Why Intermediate Operations Are Called "Lazy" & Execution Sequence

### Lazy Evaluation Proof

```
List<Integer> numbers = Arrays.asList(2, 1, 4, 7, 10);

// NO terminal operation -> NOTHING executes or prints!
Stream<Integer> stream = numbers.stream()
        .filter(val -> val >= 3)
        .peek(System.out::println);

// Adding a terminal operation triggers execution:
stream.count();
// Output:
// 4
// 7
// 10

```

### Vertical (Element-by-Element) Execution Sequence

Streams do **not** complete one entire stage across all elements before starting the next. Instead, each element travels vertically through stateless stages (`filter` → `peek` → `map` → `peek`). Stateful operations like `sorted()` act as a barrier because all elements must arrive before sorting can begin.

```
List<Integer> numbers = Arrays.asList(2, 1, 4, 7, 10);
List<Integer> result = numbers.stream()
        .filter(val -> val >= 3)
        .peek(val -> System.out.println("after filter:" + val))
        .map(val -> val * -1)
        .peek(val -> System.out.println("after negating:" + val))
        .sorted()
        .peek(val -> System.out.println("after Sorted:" + val))
        .collect(Collectors.toList());

```

```
Expected (Horizontal - WRONG):        Actual (Vertical - CORRECT):
after filter: 4                       after filter:4
after filter: 7                       after negating:-4
after filter: 10                      after filter:7
after negating: -4                    after negating:-7
after negating: -7                    after filter:10
after negating: -10                   after negating:-10
after Sorted: -10                     after Sorted:-10   <-- Barrier!
after Sorted: -7                      after Sorted:-7
after Sorted: -4                      after Sorted:-4

```

```
Source [2, 1, 4, 7, 10]
      │
      ▼
  [ FILTER ]  ──┐
  [  PEEK  ]    │  Element-by-element vertical processing
  [  MAP   ]    │  (enables short-circuiting like findFirst/limit)
  [  PEEK  ]  ──┘
      │
      ▼
  [ SORTED ]  <── Stateful barrier: waits for ALL elements first
      │
      ▼
  [  PEEK  ]

```

## 5. Terminal Operations (Eager)

Terminal operations trigger the processing of the stream and produce a final result. Once invoked, the stream is **closed/consumed**.

| \# | Operation | Description | 
| ----- | ----- | ----- | 
| 1 | `forEach(Consumer<T>)` | Performs an action on each element. Returns `void` | 
| 2 | `toArray()` / `toArray(IntFunction)` | Collects elements into an `Object[]` or typed array (e.g., `Integer[]`) | 
| 3 | `reduce(BinaryOperator<T>)` | Performs associative aggregation (returns `Optional<T>`) | 
| 4 | `collect(Collector<T, A, R>)` | Collects elements into a `List`, `Set`, `Map`, etc. | 
| 5 | `min(Comparator<T>)` / `max(Comparator<T>)` | Finds min or max element based on comparator | 
| 6 | `count()` | Returns the total count (`long`) of elements | 
| 7 | `anyMatch(Predicate<T>)` | Returns `true` if **any** element matches (short-circuiting) | 
| 8 | `allMatch(Predicate<T>)` | Returns `true` if **all** elements match | 
| 9 | `noneMatch(Predicate<T>)` | Returns `true` if **no** element matches | 
| 10 | `findFirst()` | Returns `Optional<T>` with the first element | 
| 11 | `findAny()` | Returns `Optional<T>` with any element (useful in parallel streams) | 

### Code Examples

```
List<Integer> numbers = Arrays.asList(2, 1, 4, 7, 10);

// 1. forEach
numbers.stream().filter(v -> v >= 3).forEach(System.out::println); // 4, 7, 10

// 2. toArray
Object[] arr1 = numbers.stream().filter(v -> v >= 3).toArray();
Integer[] arr2 = numbers.stream().filter(v -> v >= 3).toArray(Integer[]::new);

// 3. reduce
Optional<Integer> sum = numbers.stream().reduce((v1, v2) -> v1 + v2);
System.out.println(sum.get()); // 24

// 4. collect
List<Integer> filtered = numbers.stream().filter(v -> v >= 3).collect(Collectors.toList());

// 5. min / max
Optional<Integer> minAsc = numbers.stream().filter(v -> v >= 3).min((v1, v2) -> v1 - v2); // 4
Optional<Integer> minDesc = numbers.stream().filter(v -> v >= 3).min((v1, v2) -> v2 - v1); // 10

// 6. count
long count = numbers.stream().filter(v -> v >= 3).count(); // 3

// 7. anyMatch
boolean hasGt3 = numbers.stream().anyMatch(v -> v > 3); // true

// 10. findFirst
Optional<Integer> first = numbers.stream().filter(v -> v >= 3).findFirst(); // Optional[4]

```

## 6. Classic Interview Trap: Reusing a Stream

A `Stream` can only be consumed **once**. Calling a second terminal operation on the same stream throws **`IllegalStateException: stream has already been operated upon or closed`**.

```
List<Integer> numbers = Arrays.asList(2, 1, 4, 7, 10);
Stream<Integer> filteredNumbers = numbers.stream().filter(val -> val >= 3);

filteredNumbers.forEach(System.out::println); // Consumes & closes the stream

// ❌ Throws IllegalStateException at runtime!
List<Integer> listFromStream = filteredNumbers.collect(Collectors.toList());

```

## 7. Parallel Streams & Fork-Join Pool

`parallelStream()` executes stream operations concurrently across multiple CPU cores using the **`ForkJoinPool.commonPool()`** under the hood.

### ⚙️ Internal Working of Parallel Streams

* **🔀 Splitting:** The stream source (e.g., a list) is split into chunks using a **`Spliterator`**.
* **🧵 Forking:** Each chunk is processed by a separate thread from the common pool.
* **🔁 Joining:** Results from all threads are combined to produce the final output.

This is based on the **Fork/Join framework**, which recursively breaks tasks into subtasks and merges results efficiently.

> **Key Distinction:** Parallel streams are **data-parallel**, not **task-parallel**. They divide the **data**, not the **logic**.

```
                    [ Main Task ]
                      /       \
                fork()         fork()
                    /           \
            [ Sub-task ]     [ Sub-task ]
              /      \         /      \
        [Sub]         [Sub] [Sub]      [Sub]
          \           /       \         /
         [ Join Result ]     [ Join Result ]
                   \           /
                    [  Output ]

```

```
List<Integer> numbers = Arrays.asList(11, 22, 33, 44, 55, 66, 77, 88, 99, 110);

// Sequential processing (ordered output)
numbers.stream()
       .map(val -> val * val)
       .forEach(System.out::println);

// Parallel processing (unordered output unless forEachOrdered is used)
numbers.parallelStream()
       .map(val -> val * val)
       .forEach(System.out::println);

```

### ✅ When to Use Parallel Streams

| Scenario | Why It’s a Good Fit |
| :--- | :--- |
| **Large datasets** | Thread overhead is amortized over many elements |
| **CPU-bound tasks** | Heavy computation benefits from multi-core execution |
| **Stateless operations** | No shared mutable state = safe parallelism |
| **No strict ordering needed** | Parallel streams don’t guarantee order |

### ⚠️ When to Avoid Parallel Streams

| Scenario | Why It’s Risky |
| :--- | :--- |
| **Small datasets** | Thread overhead outweighs gains |
| **IO-bound tasks** | Threads spend time waiting, not computing |
| **Stateful operations** | Can lead to race conditions or bugs |
| **Synchronized blocks** | Causes contention and poor performance |
| **Web or UI threads** | Not safe unless explicitly managed |

### When to Be Careful With Parallel Streams

- Avoid for **small datasets** (thread-splitting overhead can exceed the work saved).
- Never mutate **shared non-thread-safe state** inside parallel lambdas.
- Avoid blocking **I/O operations** inside parallel streams because they share the global `ForkJoinPool.commonPool()`.

### 🧠 Interview Insight

Parallel streams are **not a silver bullet**. Use them judiciously—only when the workload is **large, stateless, and CPU-intensive**.