# 07 — Java 8 Features: Lambdas, Optional, and Streams

Java 8 added a functional style to Java without removing its object-oriented foundations. This topic focuses on the APIs most likely to appear in experienced Java interviews: functional interfaces, lambdas, `Optional`, Streams, and the Date/Time API.

## Learning Path

1. Understand functional interfaces and how lambdas are assigned a target type.
2. Use method references, standard functional interfaces, and composition.
3. Model optional return values with `Optional`; choose transformations and fallbacks deliberately.
4. Trace Stream pipelines from source through lazy intermediate operations to a terminal operation.
5. Use collectors for grouping, counting, sorting, and mapping; know when a loop is clearer.
6. Use immutable Java Date/Time types for dates, times, instants, and time zones.
7. Solve the source interview exercises and explain their edge cases aloud.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Stream processing exercises](scenario-based/01-stream-processing-exercises.md)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Reference Sources

1. The repository roadmap in `CORE_JAVA_CONCEPTS/README.md` defines the topic scope.
2. `JAVA_INTERVIEW_PREP_HUB/interview-questions/2025/Interview_Questions_Topic_Wise.txt` contributes company-tagged questions on `Optional`, Streams, `map`/`filter`, reversing a stream, `peek`, duplicate characters, longest word, word frequency, and employee sorting.
3. `JAVA_NOTES/Core Java Interview Questions.java` contributes functional interfaces, `map` versus `flatMap`, `skip`/`limit`, `orElse` versus `orElseGet`, the Java 8 Date/Time API, and filtering employee salaries with a `Predicate`.

## Runnable Examples

The examples use Java 8 language and library APIs. With JDK 9 or newer, compile each example using `javac --release 8`; with JDK 8, omit `--release 8`. Run each class from its own directory.

| Example | What it demonstrates |
|---|---|
| [FunctionalInterfacesDemo.java](examples/01-functional-interfaces/FunctionalInterfacesDemo.java) | Standard functional interfaces, composition, and method references |
| [OptionalDemo.java](examples/02-optional/OptionalDemo.java) | `map`, `flatMap`, `filter`, and eager versus lazy fallback |
| [StreamPipelineDemo.java](examples/03-streams/StreamPipelineDemo.java) | Laziness, intermediate and terminal operations, `map`, `flatMap`, `skip`, and `limit` |
| [StreamCodingExercises.java](examples/03-streams/StreamCodingExercises.java) | Interview exercises for duplicate characters, longest word, frequency, and employee filtering/sorting |
| [DateTimeApiDemo.java](examples/04-date-time/DateTimeApiDemo.java) | `LocalDate`, `Instant`, `ZonedDateTime`, `Period`, and formatting |

For example, from `examples/02-optional/`:

```text
javac --release 8 OptionalDemo.java
java OptionalDemo
```

## Interview Focus

Be able to explain why an intermediate Stream pipeline does not run by itself, distinguish `map` from `flatMap`, compare `orElse` with `orElseGet`, describe when `peek` runs, and solve a small grouping or sorting problem. Explain trade-offs and edge cases, not just the method names.

## Completion Check

Complete this topic when you can explain each learning-path item without notes, run the examples, solve the interview questions, and state when a regular loop or a non-`Optional` return type is the clearer choice.