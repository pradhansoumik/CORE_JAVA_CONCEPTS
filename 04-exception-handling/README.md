# 04 — Exception Handling

Learn how Java represents failures, transfers control, cleans up resources, and preserves useful diagnostic context.

### Reference:

You can also read this topic in LLD section → https://github.com/pradhansoumik/LOW-LEVEL-DESIGN/tree/main/Exceptions-And-Error-Handling

## Learning Path

1. `Throwable`, `Error`, and `Exception`.
2. Checked versus unchecked exceptions.
3. `try`, `catch`, `finally`, `throw`, and `throws`.
4. Multi-catch, catch ordering, and exception propagation.
5. Designing custom exceptions.
6. Try-with-resources, `AutoCloseable`, and suppressed exceptions.
7. Exception wrapping, preserving causes, and avoiding swallowed or overly broad catches.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Scenario-based questions](scenario-based/)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Runnable Examples

The examples target JDK 17 and use only the standard library. From an example's folder, compile and run its class:

```text
javac ExceptionHierarchyDemo.java
java ExceptionHierarchyDemo
```

- [Exception hierarchy and handling](examples/01-hierarchy/ExceptionHierarchyDemo.java)
- [Propagation, `throw`, and `throws`](examples/02-propagation/PropagationDemo.java)
- [Custom checked exception](examples/03-custom-exception/CustomExceptionDemo.java)
- [Multi-catch statement](examples/04-multi-catch/MultiCatchDemo.java)
- [Try-with-resources and suppressed exceptions](examples/04-try-with-resources/TryWithResourcesDemo.java)

## Interview Focus

Prioritize checked versus unchecked exceptions, multi-catch, catch ordering, propagation, `finally`, try-with-resources, suppressed exceptions, custom exception design, and exception wrapping with causes.

## Completion Check

Keep this topic marked incomplete in the roadmap until you can explain each learning-path item, run the examples, answer the interview questions, and discuss the scenario in your own words.
