# 02 — Arrays & Strings

Arrays and Strings are two of Java's most common interview topics because they mix performance, object/reference behavior, identity, immutability, and code-output traps.

## Learning Path

1. Arrays: declaration, creation, defaults, indexing, fixed length, and bounds.
2. Primitive arrays versus object arrays, copying, aliasing, and multidimensional arrays.
3. `java.util.Arrays`: sorting, searching, copying, comparison, and filling.
4. String identity and memory behavior.
5. The String Pool and `intern()`.
6. String immutability and why it is useful.
7. Compile-time and runtime concatenation.
8. `String`, `StringBuilder`, and `StringBuffer` trade-offs.
9. Equality and hash-code follow-up questions for Strings and custom keys.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Scenario-based questions](scenario-based/)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Runnable Examples

All examples use JDK 17-compatible standard APIs.

- [Array basics and bounds](examples/01-array-basics/ArrayBasicsDemo.java)
- [Array copying and aliasing](examples/02-array-copy-and-alias/ArrayCopyAliasDemo.java)
- [String Pool](examples/03-string-pool/StringPoolDemo.java)
- [Concatenation and StringBuilder](examples/04-string-concatenation/ConcatenationDemo.java)
- [Arrays utility operations](examples/05-arrays-utility/ArraysUtilityDemo.java)

## Interview Priority

Spend the most revision time on:

- `"java" == "java"` and `new String("java") == "java"`
- compile-time versus runtime concatenation
- why String is immutable
- when to use `StringBuilder` instead of `String` concatenation
- `String`, `StringBuilder`, and `StringBuffer`
- why arrays have fixed length
- array copy versus array alias
- passing an array into a method

## Topic Completion Checklist

- [ ] I can explain array and reference behavior without notes.
- [ ] I can predict String Pool output for literals and runtime strings.
- [ ] I can explain String immutability and its benefits.
- [ ] I can choose String, StringBuilder, or StringBuffer for a scenario.
- [ ] I can trace array copy, alias, bounds, and sorting examples.
