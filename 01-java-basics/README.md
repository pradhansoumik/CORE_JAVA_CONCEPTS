# 01 — Java Basics

Build a reliable mental model of how Java source becomes executable code and how values and references behave. Arrays and String behavior get their own focused treatment in roadmap topic **02 — Arrays & Strings**.

## Learning Path

1. Java platform: JDK, JVM, bytecode, and execution flow.
2. Primitive/reference types, variables, expressions, conversions, wrappers, and varargs, with only a syntax-level array introduction.
3. Pass-by-value, including object references.
4. Basic object identity and content comparison; continue with arrays and String details in topic 02.
5. `==`, `equals()`, and the `hashCode()` contract.
6. Code tracing: types, conversions, evaluation order, and common surprises.
7. Language modifiers preview: `static`, `final`, access levels, `this`, and `super`.

## Study Files

- [Concept guide](concepts.md): diagrams, explanations, examples, and review points.
- [Interview questions](interview-questions.md): direct questions and code-tracing prompts.
- [Scenario-based questions](scenario-based/): open-ended interview prompts and notes.
- [Scenario template](../templates/SCENARIO_TEMPLATE.md): use when adding a scenario from an interview.

## Runnable Examples

The examples target JDK 17 and use only the standard library. From an example's folder, compile and run its class:

```text
javac PrimitiveAndReferenceDemo.java
java PrimitiveAndReferenceDemo
```

- [Primitive and reference values](examples/01-primitives-and-references/PrimitiveAndReferenceDemo.java)
- [Pass-by-value](examples/02-pass-by-value/PassByValueDemo.java)
- [String Pool](examples/03-string-pool/StringPoolDemo.java)
- [Equality and hash code](examples/04-equality-and-hashcode/EqualityAndHashCodeDemo.java)
- [Expressions, arrays, and varargs](examples/05-expressions-arrays-varargs/ExpressionsArraysVarargsDemo.java)

## Suggested Study Session

Read one concept section, run the matching example, then explain the behavior without looking at the explanation. Finish by answering a few questions from `interview-questions.md` and writing down any confusing point before moving on.
