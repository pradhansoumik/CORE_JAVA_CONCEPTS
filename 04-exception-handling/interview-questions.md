# Exception Handling — Interview Questions

## Fundamentals

- What is the relationship between `Throwable`, `Error`, and `Exception`?
- Compare checked and unchecked exceptions.
- Is every checked exception recoverable? Is every unchecked exception a bug?
- Why should application code usually not catch `Error`?

## Handling and Propagation

- Explain the roles of `try`, `catch`, `finally`, `throw`, and `throws`.
- What happens when no matching `catch` block is found?
- What is a multi-catch statement, and when is it preferable to separate catch blocks?
- Why must specific catches appear before general catches?
- What happens if both the `try` block and `finally` block return values?
- Where should an exception be handled: at the point of failure or at a higher boundary?

## Custom Exceptions and Wrapping

- When would you create a custom exception?
- When would you choose a checked custom exception versus an unchecked one?
- How do you preserve the original cause while translating an exception?
- Why is an empty catch block dangerous?
- What is the difference between `throw` and `throws`?

## Try-with-Resources

- What problem does try-with-resources solve?
- What interface must a resource implement?
- In what order are multiple resources closed?
- What is a suppressed exception, and how can you inspect it?
- How does try-with-resources compare with cleanup in `finally`?

## Code Tracing

- Predict which catch block runs when an exception has several possible supertypes.
- Trace the output when a `finally` block executes after a `return` in `try`.
- Identify whether a method compiles when it calls another method that declares a checked exception.
- Explain which exception becomes primary when both the body and resource closing fail.

## Production Scenarios

- A REST endpoint receives invalid input. Which exception should be thrown, and where should it be converted into a response?
- A repository throws `SQLException`, but the service should not expose JDBC details. How would you translate it?
- A file-processing job must close a reader even when parsing fails. Which construct should you use?
- A batch operation has several independent records. Should one bad record stop the entire batch? Explain the boundary and logging strategy.
