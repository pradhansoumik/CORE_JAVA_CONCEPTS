# 05 — Generics

Learn how Java expresses reusable, type-safe APIs and how compile-time type information interacts with runtime erasure.

## Learning Path

1. Generic classes, interfaces, methods, constructors, and type inference.
2. Bounded type parameters and multiple bounds.
3. Invariance and why `List<Integer>` is not a `List<Number>`.
4. Wildcards, upper and lower bounds, and PECS: Producer Extends, Consumer Super.
5. Type erasure, raw types, heap pollution, and runtime limitations.
6. Generic arrays and other restrictions.
7. Designing type-safe reusable APIs.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Scenario-based questions](scenario-based/)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Reference Sources

This topic is prepared by cross-checking all three Core Java references:

1. The roadmap in `CORE_JAVA_CONCEPTS/README.md` defines the technical scope and interview checks.
2. `JAVA_INTERVIEW_PREP_HUB/interview-questions/2025/Interview_Questions_Topic_Wise.txt` contributes: Generics — advantages and enhancements in newer Java versions (Mastercard).
3. `JAVA_NOTES/Core Java Interview Questions.java` contains no separate Generics entry; that absence is recorded rather than treated as an invented source question.

## Runnable Examples

The examples target JDK 17 and use only the standard library. From an example's folder, compile and run its class:

```text
javac GenericMethodDemo.java
java GenericMethodDemo
```

- [Generic classes, methods, and bounds](examples/01-generic-methods/GenericMethodDemo.java)
- [Wildcards and PECS](examples/02-wildcards-and-pecs/WildcardsPecsDemo.java)
- [Type erasure and raw types](examples/03-erasure/TypeErasureDemo.java)
- [Generic restrictions and arrays](examples/04-restrictions/GenericRestrictionsDemo.java)

## Interview Focus

Prioritize invariance, `? extends` versus `? super`, PECS, bounds, type erasure, raw types, heap pollution, generic arrays, and how generics improve reusable API design.

## Completion Check

Keep this topic marked incomplete in the roadmap until you can explain each learning-path item, run the examples, answer the interview questions, and discuss the scenario in your own words.
