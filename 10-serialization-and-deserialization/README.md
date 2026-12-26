# 10 — Serialization and Deserialization

Learn Java object serialization concepts, compatibility rules, custom hooks, and the security and format trade-offs that matter in production systems.

## Learning Path

1. Serialization versus deserialization and object graphs.
2. `Serializable`, `serialVersionUID`, `transient`, and field evolution.
3. `writeObject()`, `readObject()`, `readResolve()`, and `writeReplace()`.
4. `Externalizable` and custom serialization boundaries.
5. Inheritance, singleton, enum, and immutable-object behavior.
6. Native Java deserialization risks and trust boundaries.
7. JSON/XML/Protobuf/Avro alternatives and schema compatibility.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Runnable Examples

Examples target JDK 17 and use only the standard library unless stated otherwise.

- [Basic serialization and transient fields](examples/01-basic-serialization/BasicSerializationDemo.java)

Compile and run:

```text
javac BasicSerializationDemo.java
java BasicSerializationDemo
```

## Interview Focus

Prioritize `Serializable`, `serialVersionUID`, transient fields, object graph behavior, compatibility, custom hooks, untrusted deserialization, and choosing JSON or a binary format over native Java serialization.

## Completion Check

Complete this topic when you can explain when native serialization is appropriate, control a small object's compatibility, demonstrate transient behavior, describe a safe deserialization boundary, and compare Java serialization with application-level formats.
