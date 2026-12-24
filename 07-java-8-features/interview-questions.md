# Java 8 Features — Interview Questions

## Source Questions

- Explain Java 8 features, especially lambdas, Streams, and `Optional`.
- Explain functional interfaces and how a lambda is related to a single abstract method.
- Compare Stream `map()` and `flatMap()`; explain `skip()` and `limit()`.
- What is the difference between `Optional.orElse()` and `Optional.orElseGet()`?
- Can a Stream be reversed? What does `peek()` do, and when does it run?
- Find duplicate characters, the longest word, or the most frequent word using Streams.
- Sort Employee objects by salary using a `Comparator`.
- Use a `Predicate` and Streams to return salaries for employees in the IT department.
- Explain the Java 8 Date/Time API and why its types are immutable.
- What happens when a Stream pipeline has intermediate operations but no terminal operation?

## Functional Interfaces and Lambdas

- What makes an interface a functional interface? Can it have default or static methods?
- What does `@FunctionalInterface` check?
- Compare `Predicate`, `Function`, `Consumer`, and `Supplier` by input and output shape.
- What are `UnaryOperator` and `BinaryOperator`?
- Explain target typing: how does Java know the type of lambda parameters?
- What does “effectively final” mean for a captured local variable? Does it make a captured object immutable?
- Compare a lambda with a method reference. When is a lambda clearer?
- How do `Predicate.and()`, `or()`, and `negate()` compose conditions?

## Optional

- What problem does `Optional` solve, and where is it an appropriate return type?
- Compare `Optional.of()`, `ofNullable()`, and `empty()`.
- Compare `map()` and `flatMap()` on an Optional.
- Compare `orElse()` and `orElseGet()`. Which evaluates its fallback eagerly?
- Why can an unguarded `get()` be a code smell?
- How would you transform an optional user lookup into a display name with a default?

## Streams

- What is a Stream, and how does it differ from a Collection?
- Distinguish intermediate and terminal operations. Why does this pipeline produce no output by itself?
- Why can a Stream not be reused after a terminal operation?
- Compare `map()` and `flatMap()` with a one-to-one and one-to-many example.
- How do `skip()` and `limit()` behave, and why does their order in the pipeline matter?
- Can Streams be reversed directly? How would you preserve or define order?
- When does `peek()` execute? Why should it not implement required business behavior?
- How do you group values or calculate frequency counts with `Collectors`?
- What should you decide when multiple values tie for the highest frequency?
- When can a parallel Stream be slower or incorrect?

## Date/Time API

- Compare `LocalDate`, `LocalDateTime`, `Instant`, and `ZonedDateTime`.
- Why is `LocalDateTime` not a globally unique timestamp?
- Compare `Period` and `Duration`.
- Why are `java.time` objects safer to share than legacy mutable date formatters?

## Coding and Output Practice

Use the [practice-set code examples](practice-set-and-interview-questions/practice-set-code-examples/) for additional Java 8 and Stream exercises. The [interview-asked question examples](practice-set-and-interview-questions/interview-asked-questions/) cover company-specific prompts and implementations.

1. Trace the output and explain the missing terminal operation:

   ```java
   List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
   numbers.stream().filter(n -> n % 2 == 0).map(n -> n * 2);
   ```

2. From `Java`, `Stream`, `API`, and `Development`, find the longest word. Define what should happen for an empty list and tied lengths.
3. Given repeated words, return the most frequent word and its count. Define a deterministic tie-breaker.
4. Find duplicate characters in a string. State whether matching is case-sensitive and whether whitespace is included.
5. Sort employees by salary and explain how you would break salary ties.
6. Use a `Predicate<Employee>` to filter employees in IT, then map the result to salaries.
7. Explain why a `peek(System.out::println)` message may never appear if the pipeline has no terminal operation.

## Answer Checks

- An intermediate-only Stream pipeline is lazy and does not traverse its source; the snippet has no output.
- `map` emits one mapped result per input; `flatMap` flattens mapped streams into a single stream.
- `orElse` evaluates its argument eagerly; `orElseGet` invokes its supplier only when empty.
- `peek` is not guaranteed to run until a terminal operation consumes the relevant elements.
- A solution should define behavior for empty input, duplicates, encounter order, and ties rather than leaving those decisions implicit.