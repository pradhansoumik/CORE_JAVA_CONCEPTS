# Designing a Type-Safe Repository API

## Interview Prompt

> Design a reusable repository API that supports different entity types and identifier types without relying on raw collections.

## Source

- Interview / notes: Derived practice scenario
- Topic: Generics
- Direct reference question: Generics — advantages and enhancements in newer Java versions (Mastercard)
- Roadmap support: invariance, bounds, wildcards, PECS, and type-safe reusable APIs
- Additional reference: No separate Generics question in `Core Java Interview Questions.java`

## Clarify the Requirements

- The entity and identifier types should be explicit at compile time.
- The API should not expose raw types or require callers to cast values.
- Read and write operations should communicate their type relationships.

## Approach

Use type parameters on the repository interface:

```java
interface Repository<ID, ENTITY> {
    ENTITY findById(ID id);
    void save(ENTITY entity);
}
```

A concrete repository can use `Repository<Long, Employee>`. If a method only reads entities, accept a producer such as `List<? extends ENTITY>`; if it adds entities to a caller-provided collection, accept `List<? super ENTITY>` where that relationship is useful.

## Trade-offs and Edge Cases

- Generic APIs improve compile-time safety but do not retain ordinary type arguments at runtime because of erasure.
- Wildcards make APIs flexible, but excessive wildcarding can make method signatures harder to understand.
- A legacy raw repository may require one isolated, validated unchecked conversion at the boundary.

## Follow-up Questions

- Why is `List<Integer>` not a `List<Number>`? Allowing that assignment would make it possible to insert a `Double` into an integer list.
- When would you use `? extends`? When the parameter is a producer and the method only needs to read values.
- What does a newer Java version change about generics? Modern Java improves inference and surrounding language ergonomics, but the core generic type system and erasure model remain important.

## My Interview Notes

- What went well:
- What I would improve:
- What I want to review:
