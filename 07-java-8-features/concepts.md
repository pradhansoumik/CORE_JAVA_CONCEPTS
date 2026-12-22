# Java 8 Features — Concepts

Java 8 introduced lambdas, functional interfaces, Streams, `Optional`, and a modern Date/Time API. These features make data transformations more expressive, but they do not make every problem a Stream problem. Choose the simplest code that communicates the operation and its side effects clearly.

## 1. Functional Interfaces and Lambdas

> For a dedicated visual and example-driven guide, see [Functional Interface & Lambda Expression Basics](functional_interface_lambda_expression_basics.md).

### The target-type idea

A lambda has no standalone method signature until Java knows the functional-interface type expected at that location. A functional interface has exactly one abstract method (SAM: single abstract method). It may contain default and static methods, plus private instance and private static helper methods starting with Java 9. Methods declared in `Object`, such as `equals()`, `hashCode()`, and `toString()`, do not count against the single abstract-method requirement. Java 8 supports default and static interface methods, but not private interface methods.

```java
Predicate<String> isJava = text -> "Java".equals(text);
```

The target type tells the compiler that the lambda implements `Predicate<String>.test(String)` and returns a `boolean`. `@FunctionalInterface` is optional but asks the compiler to check that the interface continues to have one abstract method.

### Standard `java.util.function` interfaces

The JDK's `java.util.function` package contains 43 standard interfaces. The first six are the general-purpose generic forms; the other families add two inputs or specialize primitive values to avoid boxing and unboxing.

#### Generic forms

| Interface | Abstract method | Abstract method shape | Typical purpose |
|---|---|---|---|
| `Predicate<T>` | `boolean test(T value)` | `T -> boolean` | Test a condition; use with `filter` |
| `Function<T, R>` | `R apply(T value)` | `T -> R` | Transform a value; use with `map` |
| `Consumer<T>` | `void accept(T value)` | `T -> void` | Perform an action; use with `forEach` |
| `Supplier<T>` | `T get()` | `() -> T` | Provide a value |
| `UnaryOperator<T>` | `T apply(T value)` | `T -> T` | Transform a value without changing its type |
| `BinaryOperator<T>` | `T apply(T left, T right)` | `(T, T) -> T` | Combine two values of the same type |

#### Two-input forms

| Interface | Abstract method | Abstract method shape | Typical purpose |
|---|---|---|---|
| `BiPredicate<T, U>` | `boolean test(T first, U second)` | `(T, U) -> boolean` | Test a relationship between two values |
| `BiFunction<T, U, R>` | `R apply(T first, U second)` | `(T, U) -> R` | Transform two inputs into a result |
| `BiConsumer<T, U>` | `void accept(T first, U second)` | `(T, U) -> void` | Perform an action using two inputs |

#### Primitive-specialized forms

Primitive specializations use `int`, `long`, or `double` directly. This avoids wrapper allocation and unboxing in APIs such as numeric Stream pipelines. `BooleanSupplier` is the boolean-returning supplier; Java does not provide boolean versions of every numeric specialization.

| Family | Interfaces | Abstract method name and signature | Abstract method shape |
|---|---|---|---|
| Boolean supplier | `BooleanSupplier` | `boolean getAsBoolean()` | `() -> boolean` |
| Primitive predicates | `IntPredicate`, `LongPredicate`, `DoublePredicate` | `boolean test(int value)` / `boolean test(long value)` / `boolean test(double value)` | primitive -> `boolean` |
| Primitive consumers | `IntConsumer`, `LongConsumer`, `DoubleConsumer` | `void accept(int value)` / `void accept(long value)` / `void accept(double value)` | primitive -> `void` |
| Object and primitive consumers | `ObjIntConsumer<T>`, `ObjLongConsumer<T>`, `ObjDoubleConsumer<T>` | `void accept(T object, int/long/double value)` | `(T, primitive) -> void` |
| Primitive suppliers | `IntSupplier`, `LongSupplier`, `DoubleSupplier` | `int getAsInt()` / `long getAsLong()` / `double getAsDouble()` | `() -> primitive` |
| Primitive-to-object functions | `IntFunction<R>`, `LongFunction<R>`, `DoubleFunction<R>` | `R apply(int/long/double value)` | primitive -> `R` |
| Object-to-primitive functions | `ToIntFunction<T>`, `ToLongFunction<T>`, `ToDoubleFunction<T>` | `int applyAsInt(T value)` / `long applyAsLong(T value)` / `double applyAsDouble(T value)` | `T -> primitive` |
| Two-object-to-primitive functions | `ToIntBiFunction<T, U>`, `ToLongBiFunction<T, U>`, `ToDoubleBiFunction<T, U>` | `int applyAsInt(T, U)` / `long applyAsLong(T, U)` / `double applyAsDouble(T, U)` | `(T, U) -> primitive` |
| Primitive conversions | `IntToLongFunction`, `IntToDoubleFunction`, `LongToIntFunction`, `LongToDoubleFunction`, `DoubleToIntFunction`, `DoubleToLongFunction` | `long applyAsLong(int value)` / `double applyAsDouble(int value)` / `int applyAsInt(long/double value)` / `double applyAsDouble(long value)` / `long applyAsLong(double value)` | primitive -> primitive |
| Primitive unary operators | `IntUnaryOperator`, `LongUnaryOperator`, `DoubleUnaryOperator` | `int applyAsInt(int value)` / `long applyAsLong(long value)` / `double applyAsDouble(double value)` | primitive -> same primitive |
| Primitive binary operators | `IntBinaryOperator`, `LongBinaryOperator`, `DoubleBinaryOperator` | `int applyAsInt(int left, int right)` / `long applyAsLong(long left, long right)` / `double applyAsDouble(double left, double right)` | `(primitive, primitive) -> primitive` |

Prefer the general generic interface unless primitive specialization improves clarity or avoids boxing in a performance-sensitive path. Other JDK APIs also define functional interfaces, such as `Runnable`, `Callable`, and `Comparator`; they are not members of the `java.util.function` catalog.

Prefer these interfaces when they describe the operation. For example, a `Predicate<Employee>` can represent the rule "employee belongs to IT," and then be passed to `filter`.

### Composition

Predicates can be combined with `and`, `or`, and `negate`; functions can be chained with `andThen` or `compose`.

```java
Predicate<Employee> inIt = employee -> "IT".equals(employee.getDepartment());
Predicate<Employee> earnsOverThreshold = employee -> employee.getSalary() > 100_000;

List<String> names = employees.stream()
        .filter(inIt.and(earnsOverThreshold))
        .map(Employee::getName)
        .collect(Collectors.toList());
```

`and` and `or` short-circuit like `&&` and `||`. Keep predicates pure where possible: a condition that changes state is harder to reason about and unsafe to reuse.

### Method references

Method references are shorthand for lambdas when an existing method has the required shape:

| Form | Example | Rough lambda equivalent |
|---|---|---|
| Static method | `Integer::parseInt` | `text -> Integer.parseInt(text)` |
| Bound instance method | `logger::info` | `text -> logger.info(text)` |
| Unbound instance method | `String::trim` | `text -> text.trim()` |
| Constructor | `ArrayList::new` | `() -> new ArrayList<>()` |

Use the lambda instead when it makes argument flow or behavior easier to understand.

### Captured local variables

A lambda may capture a local variable only when it is final or effectively final (assigned once). This restriction prevents the lambda from observing a local variable that is repeatedly reassigned. It does **not** make a captured object immutable or thread-safe; a reference may be final while the referenced object remains mutable.

## 2. `Optional`

`Optional<T>` represents a value that may be absent. It is most useful as a method return type when absence is an expected result, rather than as a replacement for every nullable field, parameter, or collection.

```java
Optional<String> present = Optional.of("Java");
Optional<String> maybe = Optional.ofNullable(readConfiguration());
Optional<String> absent = Optional.empty();
```

- `of(value)` rejects `null`.
- `ofNullable(value)` converts a possibly-null value to empty or present.
- `map` transforms a present value and wraps the result; a `null` mapped result becomes empty.
- `flatMap` is for a mapping function that already returns an `Optional`, avoiding `Optional<Optional<T>>`.
- `filter` keeps the value only when the predicate passes.
- `orElseGet(supplier)` computes a fallback only when empty.
- `orElse(value)` evaluates its argument before the method call, even when the Optional is present.
- `orElseThrow(...)` communicates that absence is exceptional at that point.

Avoid calling `get()` without first proving presence; it throws `NoSuchElementException` when empty and hides the absence policy from the caller.

```java
String displayName = findUser(id)
        .map(User::getName)
        .filter(name -> !name.isEmpty())
        .orElseGet(() -> "Guest");
```

Interview shortcut: if the fallback is cheap and already available, `orElse` is fine. If producing it is expensive or has observable work, use `orElseGet`.

## 3. Streams

> For a dedicated visual and example-driven guide, see [Streams API in Java 8](streams_in_java_8.md).

A Stream is a one-use description of a computation over elements. It does not store data and is not a collection. The source might be a collection, array, generated sequence, or I/O resource.

```text
source -> intermediate operations (lazy) -> terminal operation (executes pipeline)
```

### Intermediate and terminal operations

| Kind | Examples | Behavior |
|---|---|---|
| Intermediate | `filter`, `map`, `flatMap`, `sorted`, `distinct`, `skip`, `limit` | Return another Stream; normally lazy |
| Terminal | `collect`, `count`, `forEach`, `reduce`, `findFirst`, `anyMatch` | Consume the Stream and produce a result or side effect |

Without a terminal operation, the pipeline is not evaluated. A Stream cannot be reused after a terminal operation; create a new Stream from the source for another traversal.

### `map` versus `flatMap`

- `map` transforms each element into one result. `Stream<String>` mapped to string lengths remains one output per input.
- `flatMap` transforms each element into a Stream and flattens those nested Streams into one sequence. Use it when each input may produce zero or many outputs.

```java
List<String> words = Arrays.asList("core java", "stream api");
List<String> tokens = words.stream()
        .flatMap(line -> Arrays.stream(line.split(" ")))
        .collect(Collectors.toList());
// [core, java, stream, api]
```

### Ordering and `skip`/`limit`

`skip(n)` drops the first `n` elements of the encounter order; `limit(n)` keeps at most the first `n`. Their placement matters because operations are applied in pipeline order.

```java
numbers.stream().filter(n -> n % 2 == 0).skip(1).limit(2)
```

This filters first, then skips one matching value, then keeps at most two. If the source has no defined encounter order, the selected elements may not be predictable. For ordered streams, `sorted()` before `limit()` selects the first elements according to the sort; after `limit()` sorts only the already-limited elements.

### Collectors and aggregation

Use `Collectors.toList()` for a result list, `groupingBy` for groups, `counting()` for frequencies, and `joining()` for strings. Be explicit about tie-breaking and result ordering when the interviewer expects a unique answer; a general-purpose `Map` does not promise iteration order.

```java
Map<String, Long> frequency = words.stream()
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
```

Use `reduce` for a general associative combination (such as summing values); prefer the specific `count`, `sum`, or collector API when one directly represents the operation.

### Side effects, `peek`, and parallel streams

`peek` is an intermediate operation mainly useful for observing elements while debugging. It runs only if a terminal operation drives the relevant part of the pipeline. Do not rely on it for required business side effects; use an explicit terminal action or a clearer loop.

Parallel streams are not automatically faster. They add coordination costs, may use shared common-pool resources, and can produce race conditions if lambdas mutate shared state. Consider data size, operation cost, ordering, blocking, and thread-safety before using them.

There is no general in-place “reverse a Stream” operation. If reverse order is required, use an appropriate ordered collection or an explicit transformation whose memory and ordering costs are clear.

## 4. Java Date/Time API

The `java.time` API provides immutable, thread-safe types with distinct meanings:

| Type | Represents |
|---|---|
| `LocalDate` | Calendar date without a time or zone |
| `LocalTime` | Time of day without a date or zone |
| `LocalDateTime` | Date and time without a zone; not an instant |
| `Instant` | A point on the UTC timeline |
| `ZonedDateTime` | Date and time with a time zone and its rules |
| `Duration` | Time-based amount, such as seconds or nanoseconds |
| `Period` | Date-based amount, such as years, months, or days |

Use `LocalDate` for a birthday, `Instant` for a timestamp shared across systems, and `ZonedDateTime` when local time-zone rules matter. Avoid treating `LocalDateTime` as globally unambiguous: it has no zone or UTC offset.

Use `DateTimeFormatter` to parse and format values. Prefer immutable formatters from `DateTimeFormatter`; unlike the older `SimpleDateFormat`, they are thread-safe.

## Interview Answer Pattern

For an API question, explain its contract, show a small example, mention the main pitfall, then choose it for a concrete use case. For a Stream coding question, state whether order and duplicates matter, choose a collector, define tie/empty-input behavior, and explain the time and space costs at a high level.