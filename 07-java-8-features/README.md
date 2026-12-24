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
- [Practice set and interview questions](practice-set-and-interview-questions/) — runnable coding exercises plus company-tagged interview examples.
  - [Practice-set code examples](practice-set-and-interview-questions/practice-set-code-examples/) — grouping, filtering, sorting, matching, aggregation, and array/number problems.
  - [Interview-asked question examples](practice-set-and-interview-questions/interview-asked-questions/) — Cognizant, JPMC, LTI, SailPoint, Wipro, and ZeMoSo Labs etc.
- [Stream processing exercises](scenario-based/01-stream-processing-exercises.md)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)


## Runnable Examples

The examples use Java 8 language and library APIs. With JDK 9 or newer, compile each example using `javac --release 8`; with JDK 8, omit `--release 8`. Run each class from its own directory.

| Example | What it demonstrates |
|---|---|
| [FunctionalInterfacesDemo.java](examples/01-functional-interfaces-lambdas/FunctionalInterfacesDemo.java) | Standard functional interfaces, composition, and lambdas |
| [StaticMethodReference.java](examples/01-method-references/ConceptAndCoding/StaticMethodReference.java) | Reference to a static method |
| [InstanceMethodReference.java](examples/01-method-references/ConceptAndCoding/InstanceMethodReference.java) | Reference to a bound instance method |
| [InstanceMethodOfAnArbitraryObject.java](examples/01-method-references/ConceptAndCoding/InstanceMethodOfAnArbitraryObject.java) | Reference to an unbound instance method on an arbitrary object |
| [ConstructorReference.java](examples/01-method-references/ConceptAndCoding/ConstructorReference.java) | Constructor reference and object creation |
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