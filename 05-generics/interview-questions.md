# Generics — Interview Questions

## Source Question

- What are the advantages of Generics, and what enhancements have newer Java versions brought to their use? (Mastercard)

## Fundamentals

- Why were generics introduced in Java?
- What is the difference between a generic class, generic method, and bounded type parameter?
- How does the diamond operator work?
- Why is `List<Integer>` not a subtype of `List<Number>`?
- What is type inference?

## Bounds and Wildcards

- What is the difference between `T extends Number` and `? extends Number`?
- Explain `? extends T` and `? super T` using PECS.
- What can you read from and write to `List<? extends Number>`?
- What can you read from and write to `List<? super Integer>`?
- When is an unbounded wildcard appropriate?
- How do multiple bounds work, and where must the class bound appear?

## Erasure and Restrictions

- What is type erasure, and why does Java use it?
- Why are `new T()`, `T.class`, and generic arrays restricted?
- What is a raw type?
- What is heap pollution, and how can it occur?
- Why can’t a class overload methods that differ only by generic type arguments?
- Why should unchecked warnings not simply be suppressed globally?

## Design Scenarios

- Design a method that reads numbers from any numeric list without allowing callers to add values.
- Design a method that adds default integers to a caller-provided list of integers or supertypes.
- Design a reusable repository interface with a type-safe identifier and entity type.
- A legacy API returns a raw `List`. How would you isolate and validate the unchecked conversion?
- When would a collection be safer than an array for a generic API?
