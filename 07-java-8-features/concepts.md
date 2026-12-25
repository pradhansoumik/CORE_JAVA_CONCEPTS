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

| Form | Method reference example | Rough lambda equivalent | Runnable code |
|---|---|---|---|
| Static method | `Integer::parseInt` | `text -> Integer.parseInt(text)` | [StaticMethodReference.java](examples/01-method-references/ConceptAndCoding/StaticMethodReference.java) |
| Bound instance method | `logger::info` | `text -> logger.info(text)` | [InstanceMethodReference.java](examples/01-method-references/ConceptAndCoding/InstanceMethodReference.java) |
| Unbound instance method / arbitrary object | `String::trim` | `text -> text.trim()` | [InstanceMethodOfAnArbitraryObject.java](examples/01-method-references/ConceptAndCoding/InstanceMethodOfAnArbitraryObject.java) |
| Constructor | `ArrayList::new` | `() -> new ArrayList<>()` | [ConstructorReference.java](examples/01-method-references/ConceptAndCoding/ConstructorReference.java) |

Use the lambda instead when it makes argument flow or behavior easier to understand.

### Captured local variables

A lambda may capture a local variable only when it is final or effectively final (assigned once). This restriction prevents the lambda from observing a local variable that is repeatedly reassigned. It does **not** make a captured object immutable or thread-safe; a reference may be final while the referenced object remains mutable.

## 2. `Optional`

### Core Concept
`Optional<T>` is a container object representing a value that **may or may not be present**. It replaces defensive `if (x != null)` checks and makes absence **explicit in the API contract**—best used as a **method return type**, not for fields, parameters, or collections.

### Creating an `Optional`
```java
Optional<String> present = Optional.of("Java");                 // Throws NPE if null
Optional<String> maybe   = Optional.ofNullable(readConfig());   // Safe: null -> Optional.empty()
Optional<String> absent  = Optional.empty();                    // Explicitly empty
```
### Mental Model (Pipeline Flow)
```text
findUser(id)
   ├── Present("Asha") ──► map(getName) ──► filter(!isEmpty) ──► "Asha"
   └── Empty           ──► (skips map)  ──► (skips filter)   ──► orElseGet("Guest")
```

### Essential Methods Cheat Sheet

| Method | Behavior |
| :--- | :--- |
| **`of(val)`** | Wraps non-null value; throws `NullPointerException` if `null` |
| **`ofNullable(val)`** | Returns `Optional.of(val)` if non-null, else `Optional.empty()` |
| **`map(fn)`** | Transforms present value and wraps it; `null` result becomes `Optional.empty()` |
| **`flatMap(fn)`** | Used when `fn` already returns `Optional<U>` (prevents `Optional<Optional<U>>`) |
| **`filter(pred)`** | Keeps value if predicate is `true`, otherwise returns `Optional.empty()` |
| **`ifPresent(consumer)`** | Runs action only if present (clean replacement for `if (opt.isPresent())`) |
| **`orElse(val)`** | **Eager** — evaluates `val` *even when present* |
| **`orElseGet(supplier)`** | **Lazy** — runs supplier *only when empty* |
| **`orElseThrow(supplier)`** | Throws a custom exception when absence is an error |

### Code Examples

#### 1. Chaining Safely (Real-Life Usage)

```java
String displayName = findUser(id)
        .map(User::getName)
        .filter(name -> !name.isEmpty())
        .orElseGet(() -> "Guest");
```

#### 2. `map()` vs `flatMap()`

```java
// Assuming user.getEmail() returns Optional<String>
Optional<Optional<String>> nested = findUser(id).map(User::getEmail);     // ❌ double wrapped
Optional<String> flat             = findUser(id).flatMap(User::getEmail); // ✅ unwrapped
```

### 3. Classic Interview Trap: `orElse()` vs `orElseGet()`

```java
// Suppose loadDefault() hits a DB or makes an HTTP call:
String a = Optional.of("Java").orElse(loadDefault());        // ❌ STILL calls loadDefault()!
String b = Optional.of("Java").orElseGet(this::loadDefault); // ✅ Does NOT call loadDefault()!
```

### Common Anti-Patterns (Interview Traps)

- ❌ **Calling `.get()` blindly** — throws `NoSuchElementException` if empty. Prefer `orElse`, `orElseGet`, or `orElseThrow`.
- ❌ **Using `Optional` as a class field** — `Optional` is **not `Serializable`**.
- ❌ **Using `Optional` as a method parameter** — forces callers to wrap values unnecessarily.
- ❌ **Wrapping collections** — return `Collections.emptyList()` instead of `Optional<List<T>>`.

> **Interview shortcut:** Use `orElse(val)` only for cheap constants already in memory; use `orElseGet(supplier)` whenever computing the fallback does work or has side effects.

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

### 1. Core Concept

Introduced in Java 8 (`JSR-310`), the `java.time` API replaced the legacy `java.util.Date`, `java.util.Calendar`, and `java.text.SimpleDateFormat` classes.
Every core type in `java.time` is **immutable** and **thread-safe**—operations like `.plusDays(1)` return a **new** instance rather than mutating the original object.

| Type | Represents | Real-Life Example |
| :--- | :--- | :--- |
| **`LocalDate`** | Calendar date without a time or zone | Birthday, invoice due date |
| **`LocalTime`** | Time of day without a date or zone | Daily alarm (`07:30:00`), store opening time |
| **`LocalDateTime`** | Date and time without a zone; **not** an instant | Local wall-clock event display |
| **`Instant`** | A machine timestamp on the UTC timeline (epoch) | DB `created_at` / `updated_at`, log timestamps |
| **`ZonedDateTime`** | Date and time with a time zone and its DST rules | International flight departure, scheduled meeting across countries |
| **`Duration`** | Time-based amount (seconds, nanoseconds, hours) | API latency, session timeout (`30 mins`) |
| **`Period`** | Date-based amount (years, months, days) | User age, subscription renewal (`1 month`) |


### 2. Visual Mental Model (Choosing the Right Type)

```text
What do you need to store?
│
├── Date only (no time, no zone)        ──► LocalDate       (e.g., 2026-12-25)
├── Time only (no date, no zone)        ──► LocalTime       (e.g., 14:30:00)
├── Date + Time (no zone / ambiguous)   ──► LocalDateTime   (e.g., 2026-12-25T14:30)
├── Exact UTC moment (machines / DBs)   ──► Instant         (e.g., 2026-12-25T09:00:00Z)
└── Date + Time + Zone/DST rules        ──► ZonedDateTime   (e.g., 2026-12-25T14:30+05:30[Asia/Kolkata])

Measuring a gap between two points?
├── Years / Months / Days (calendar)    ──► Period          (between LocalDates)
└── Hours / Mins / Secs / Nanos (exact) ──► Duration        (between Instants / LocalTimes)
```

### 3. Code Examples

#### A. Creating & Converting Types

```java
import java.time.*;
import java.time.format.DateTimeFormatter;

public class DateTimeDemo
{
    public static void main(String[] args)
    {
        // 1. Creation
        LocalDate birthday    = LocalDate.of(1995, Month.AUGUST, 18);
        LocalTime alarm       = LocalTime.of(7, 30);
        LocalDateTime localDt = LocalDateTime.of(birthday, alarm);
        Instant utcNow        = Instant.now(); // Always UTC

        // 2. Time-zone aware (handles DST rules automatically)
        ZonedDateTime istTime = utcNow.atZone(ZoneId.of("Asia/Kolkata"));
        ZonedDateTime nyTime  = istTime.withZoneSameInstant(ZoneId.of("America/New_York"));

        // 3. Immutability check
        LocalDate nextWeek = birthday.plusDays(7); // Returns a NEW object; 'birthday' is unchanged

        // 4. Parsing & Formatting (Thread-safe!)
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm z");
        System.out.println("IST: " + istTime.format(fmt));
        System.out.println("NY:  " + nyTime.format(fmt));

        LocalDate parsed = LocalDate.parse("25-12-2026", DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        System.out.println("Parsed: " + parsed);
    }
}
```

### B. `Period` vs `Duration`

```java
// Period: Date-based (years, months, days)
LocalDate start = LocalDate.of(2024, 1, 1);
LocalDate end   = LocalDate.of(2026, 3, 15);
Period age = Period.between(start, end); // P2Y2M14D (2 years, 2 months, 14 days)

// Duration: Time-based (hours, minutes, seconds, nanos)
Instant t1 = Instant.now();
Instant t2 = t1.plusSeconds(125);
Duration elapsed = Duration.between(t1, t2); // PT2M5S (2 minutes, 5 seconds)
```

### 4. Legacy API (`Date` / `SimpleDateFormat`) vs `java.time`

| Feature | Legacy (`java.util.Date` / `SimpleDateFormat`) | Modern (`java.time` / `DateTimeFormatter`) |
| :--- | :--- | :--- |
| **Mutability** | Mutable (can be changed after creation) | **Immutable** (operations return new objects) |
| **Thread Safety** | **Not thread-safe** (`SimpleDateFormat` corrupts under concurrency) | **Thread-safe** by design |
| **Month Indexing** | 0-based (`0` = Jan, `11` = Dec) — common bug source | **1-based** (`1` = Jan, `12` = Dec) |
| **API Clarity** | Poor (`Date` represents both date & time + hidden timezone) | Clear separation (`LocalDate`, `LocalTime`, `Instant`, `ZonedDateTime`) |


### 5. Common Interview Traps

1. **`LocalDateTime` is NOT globally unambiguous:** It has no zone or UTC offset. Two servers in different regions calling `LocalDateTime.now()` will produce different values representing different moments in time. Always store **`Instant`** (UTC) in databases and APIs.
2. **Forgetting Immutability:** Writing `date.plusDays(5);` without assigning the result (`date = date.plusDays(5);`) is a silent no-op bug.
3. **`SimpleDateFormat` in a `static` field:** Classic production concurrency bug—sharing one `SimpleDateFormat` across HTTP threads causes garbled dates or `NumberFormatException`. Always replace it with `DateTimeFormatter`.
4. **`Duration.between()` on `LocalDate`:** Throws `UnsupportedTemporalTypeException` because `LocalDate` has no seconds/time component. Use `Period.between()` for `LocalDate`.

> **Interview shortcut:** Use **`Instant`** for timestamps shared across systems/DBs, **`ZonedDateTime`** when local time-zone/DST rules matter, **`LocalDate`** for pure calendar dates, and **`DateTimeFormatter`** for thread-safe formatting.

> Use `LocalDate` for a birthday, `Instant` for a timestamp shared across systems, and `ZonedDateTime` when local time-zone rules matter. Avoid treating `LocalDateTime` as globally unambiguous: it has no zone or UTC offset.

> Use `DateTimeFormatter` to parse and format values. Prefer immutable formatters from `DateTimeFormatter`; unlike the older `SimpleDateFormat`, they are thread-safe.

## Interview Answer Pattern

For an API question, explain its contract, show a small example, mention the main pitfall, then choose it for a concrete use case. For a Stream coding question, state whether order and duplicates matter, choose a collector, define tie/empty-input behavior, and explain the time and space costs at a high level.