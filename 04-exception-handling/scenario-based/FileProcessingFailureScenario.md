# File Processing Failure and Cleanup

## Interview Prompt

> A service reads a file, parses each line, and must close the file even when parsing fails. How would you design the exception handling?

## Source

- Interview / notes: Practice scenario
- Topic: Exception Handling

## Clarify the Requirements

- The file must be closed on success and failure.
- A malformed line should carry enough context to diagnose the record.
- The caller should receive a meaningful application-level failure rather than a raw low-level detail.

## Approach

Use try-with-resources for the reader. Catch the low-level I/O failure at the boundary where it can be translated, and preserve its cause. For a malformed line, throw a domain-specific exception containing the line number. Decide explicitly whether one malformed record stops the whole batch or is recorded and skipped.

## Example or Code

```java
try (BufferedReader reader = Files.newBufferedReader(path)) {
    String line;
    int lineNumber = 0;
    while ((line = reader.readLine()) != null) {
        lineNumber++;
        parse(line, lineNumber);
    }
} catch (IOException exception) {
    throw new ImportException("Could not read input file", exception);
}
```

## Trade-offs and Edge Cases

- Stopping at the first invalid line gives fail-fast behavior and a clear transaction boundary.
- Continuing allows partial progress but requires an error report and an explicit retry strategy.
- If parsing and closing both fail, try-with-resources keeps the body failure primary and records close failures as suppressed exceptions.

## Follow-up Questions

- Why not close the reader in `finally`? Try-with-resources handles closure on every exit path and preserves suppressed exceptions.
- Where should the exception become an HTTP response? At the application or controller boundary, not inside the file reader.

## My Interview Notes

- What went well:
- What I would improve:
- What I want to review:
