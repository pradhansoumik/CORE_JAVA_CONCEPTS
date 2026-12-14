# Generics — Concept Guide

## 1. Why Generics Exist

### What
Generics let a class, interface, or method work with a type parameter while preserving compile-time type checking.

```java
List<String> names = new ArrayList<>();
names.add("Mina");
String name = names.get(0);
```

### Why
Without generics, collections commonly returned `Object`, forcing casts and allowing incompatible values to reach runtime. Generics move many errors to compilation and document the API's intended type.

### How
Use type parameters on classes, interfaces, methods, and constructors. The diamond operator allows the compiler to infer type arguments:

```java
Box<Integer> box = new Box<>(42);
```

## 2. Generic Methods and Bounds

A generic method declares its type parameter before its return type:

```java
static <T> T first(List<T> values) {
    return values.get(0);
}
```

A bound restricts the allowed types and exposes the bound's operations:

```java
static <T extends Number> double twice(T value) {
    return value.doubleValue() * 2;
}
```

Multiple bounds use `&`. A type variable may extend one class and implement interfaces:

```java
<T extends Number & Comparable<T>>
```

The class must appear first. Type inference chooses type arguments when the method call gives the compiler enough information.

## 3. Invariance

`List<Integer>` is not a subtype of `List<Number>`, even though `Integer` is a subtype of `Number`. If it were allowed, code holding a `List<Number>` could add a `Double` to a list intended to contain only integers.

This restriction protects writes. Use a wildcard when the API should accept a family of related parameterizations.

## 4. Wildcards and PECS

**PECS** means **Producer Extends, Consumer Super**.

### Producer: `? extends T`

Use `extends` when a collection **produces values** for your method to read.

```java
static double total(List<? extends Number> values) {
    double result = 0;

    for (Number value : values) {
        result += value.doubleValue();
    }

    return result;
}
```

This method can read from `List<Integer>`, `List<Double>`, or `List<Number>`. It treats every value as a `Number`. However, it cannot safely add a `Number`, because the actual list might be a `List<Integer>`.

### Consumer: `? super T`

Use `super` when a collection **consumes values** that your method wants to add.

```java
static void addDefaultScore(List<? super Integer> scores) {
    scores.add(0);
}
```

This method can add an `Integer` to `List<Integer>`, `List<Number>`, or `List<Object>`. When reading from the list, Java can guarantee only an `Object`, because the exact list type is unknown.

| Wildcard | Role | Safe operation |
| --- | --- | --- |
| `? extends T` | Producer | Read `T` values |
| `? super T` | Consumer | Add `T` values |

**Memory rule:** reading from a generic structure uses `extends`; adding to one uses `super`.

An unbounded `?` means the exact type is unknown. It is useful when only operations valid for every type are needed, such as `size()` or `clear()`.

## 5. Type Erasure and Raw Types

Java implements most generics through **type erasure**: type arguments are primarily checked by the compiler and are not retained as ordinary runtime type arguments. This preserves compatibility with older Java bytecode.

Consequences include:

- `new T()` is not allowed because `T` has no known runtime constructor.
- `T.class` is not allowed for an unconstrained type variable.
- `List<String>` and `List<Integer>` cannot be distinguished with `instanceof`.
- Generic methods may generate compiler casts at call sites.

A raw type such as `List values` disables generic checks and can introduce heap pollution. Avoid raw types except for legacy interoperation, and isolate any unavoidable unchecked conversion.

## 6. Restrictions and Generic Arrays

Java does not allow `new T[]` or `new List<String>[]` directly because arrays know and enforce their component type at runtime while generic type arguments are erased. This mismatch could make an array appear type-safe while storing an incompatible parameterization.

Prefer a collection such as `List<T>`, or create a carefully bounded array only when an API genuinely requires one and the unchecked operation can be safely contained.

Other restrictions include no generic exception classes, no static fields whose type depends on a class type parameter, and no overloads that differ only by erased generic signatures.

## 7. API Design Guidance

- Put the type parameter where the relationship exists: class-level for object state, method-level for one operation.
- Prefer parameterized types over raw types.
- Use bounds to express capabilities, not to make signatures look sophisticated.
- Apply PECS at collection boundaries.
- Keep unchecked warnings visible and justified.
- Make invalid states difficult to represent through type-safe method signatures.
