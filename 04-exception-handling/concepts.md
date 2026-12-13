# Exception Handling — Concept Guide

## 1. The Exception Model

### What
`Throwable` is the root type for conditions that can be thrown and caught. Its two important branches are:

```text
Throwable
├── Error       serious JVM or environment problems
└── Exception   conditions an application may handle
    └── RuntimeException   unchecked programming or input failures
```

Examples include `OutOfMemoryError`, `IOException`, `SQLException`, `NullPointerException`, and `IllegalArgumentException`.

### Why
The hierarchy lets code choose an appropriate handling boundary. A low-level method can report a failure, while a higher-level boundary can log it, translate it, retry it, or return an appropriate response.

### How
Use specific exception types and preserve the original cause. Do not generally catch `Error`; application code should not try to recover from serious JVM failures.

### Checked and unchecked exceptions

- **Checked exception:** an `Exception` that is not a `RuntimeException`. The compiler requires it to be caught or declared with `throws`, for example `IOException`.
- **Unchecked exception:** `RuntimeException` and its subclasses. The compiler does not require declaration, for example `NullPointerException` or `IllegalArgumentException`.

Checked does not mean automatically recoverable, and unchecked does not mean unimportant. The choice should reflect the API contract and whether callers can reasonably be expected to recover.

## 2. `try`, `catch`, `finally`, `throw`, and `throws`

### What
- `try` contains code that may fail.
- `catch` handles a matching exception.
- `finally` runs during normal completion and most exception paths, usually for cleanup.
- `throw` raises one exception object now.
- `throws` declares exceptions that a method may pass to its caller.

### Why
These constructs separate the operation from failure handling and make the failure contract visible at the appropriate boundary.

### How
Catch the narrowest useful type and order catches from specific to general:

```java
try {
    service.load();
} catch (FileNotFoundException exception) {
    // Handle the specific case first.
} catch (IOException exception) {
    // Handle other I/O failures.
}
```

A `finally` block should not normally return a value or throw a replacement exception because that can hide the original result or failure.

### Multi-catch

When different exception types need the same handling, one `catch` block can list them with `|`:

```java
try {
    processInput(input);
} catch (IOException | IllegalArgumentException exception) {
    System.out.println("Input could not be processed: " + exception.getMessage());
}
```

The alternatives must not have a parent-child relationship, because catching the parent would already include the child. The multi-catch parameter is implicitly final, so it cannot be reassigned. Use multi-catch when the recovery action is genuinely the same; use separate catches when the response, logging, or remediation differs.

## 3. Propagation and Exception Translation

An exception moves up the call stack until a matching `catch` handles it. If no handler is found, the thread terminates and the stack trace is reported.

A layer should translate an exception when the lower-level type would leak an implementation detail. Preserve the cause:

```java
try {
    repository.save(order);
} catch (SQLException exception) {
    throw new OrderStorageException("Could not save order " + order.id(), exception);
}
```

The cause supports debugging through `getCause()` and the stack trace's `Caused by` section.

## 4. Custom Exceptions

### What
A custom exception gives a domain failure a meaningful name, such as `InsufficientFundsException` or `OrderNotFoundException`.

### Why
Callers can distinguish a domain condition from an infrastructure failure and choose a precise response.

### How
Use a checked exception when callers are expected to make a recovery decision and the failure is part of the method's contract. Use an unchecked exception for invalid arguments, broken preconditions, or failures that callers cannot reasonably recover from at that point.

Keep custom exceptions small. Provide constructors that accept a message and, when wrapping another failure, a cause.

## 5. Try-with-Resources

### What
Try-with-resources closes every `AutoCloseable` resource declared in its resource header.

### Why
It makes cleanup deterministic and handles early returns and exceptions more safely than hand-written `finally` blocks.

### How

```java
try (BufferedReader reader = Files.newBufferedReader(path)) {
    return reader.readLine();
}
```

Resources close in reverse declaration order. If the body throws and closing also throws, the close failure is attached as a **suppressed exception** and can be inspected with `getSuppressed()`.

## 6. Common Mistakes

- Catching `Exception` everywhere and losing the intended recovery behavior.
- Catching and ignoring an exception without logging, returning, or rethrowing meaningfully.
- Catching `Throwable` or `Error` as if every failure were recoverable.
- Placing a broad catch before a specific catch, which causes a compile-time error.
- Using exceptions for ordinary control flow.
- Throwing a new exception without passing the original cause.
- Returning from `finally`, which can override a return or hide a thrown exception.
- Closing resources manually when try-with-resources expresses the ownership clearly.
