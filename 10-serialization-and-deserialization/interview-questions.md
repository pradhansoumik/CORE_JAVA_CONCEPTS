# Serialization and Deserialization — Interview Questions

## Source Questions

- Explain serialization versus deserialization.
- What is `Serializable`?
- How does `serialVersionUID` support compatibility?
- Which fields are serialized by default?
- What does `transient` do?
- How are object graphs, cycles, and repeated references handled?
- Explain custom serialization hooks.
- What are the risks of native Java deserialization?
- Compare Java serialization with JSON or another data-exchange format.

## Core Questions

- What is the purpose of `ObjectOutputStream` and `ObjectInputStream`?
- What happens when a serialized object is read by a class with a different field set?
- Why should a serializable class usually declare `serialVersionUID` explicitly?
- How does `serialVersionUID` differ from a data schema or format version?
- Why can changing field types make deserialization unsafe or incompatible?
- What happens to static fields during serialization?
- What is the default value of a transient field after deserialization?
- Can a field be `final` and initialized during custom deserialization?
- How do serialization and cloning differ?

## Object Graphs and Compatibility

- How are cycles detected and preserved?
- What happens when the same object is referenced twice in one graph?
- What happens if a reachable field is not serializable?
- How would you mark derived or reconstructed state transient?
- How would you evolve a payload while maintaining backward compatibility?
- How would you reject a malformed or unknown serialized class version?
- What information should be externalized instead of hidden inside native Java bytes?

## Custom Hooks

- How is `readObject()` different from a constructor?
- Why is constructor validation important even when data can be reconstructed by `readObject()`?
- What is `readObjectNoData()` used for?
- How does `writeReplace()` change the serialized graph?
- How does `readResolve()` enforce object identity or canonicalization?
- How can custom serialization preserve an invariant that a constructor also enforces?
- Why can custom hooks increase deserialization risk?

## `Externalizable`

- What does `Externalizable` add compared with `Serializable`?
- Why does `Externalizable` require careful reconstruction and no-argument construction?
- When might `Externalizable` be preferable?
- Why is `Externalizable` usually harder to evolve than a schema format?

## Security

- Why is native Java deserialization dangerous with untrusted input?
- What is gadget-chain risk at a conceptual level?
- Which controls should exist around deserialization at a trust boundary?
- Why is `transient` not a deserialization-security solution?
- How can class allowlisting and size/graph limits reduce risk?
- Is JSON automatically safe? What validation is still required?

## Format Choices

- When would native Java serialization be an appropriate implementation detail?
- Which format would you choose for a REST or event payload crossing language/platform boundaries?
- How do JSON, Protobuf, and Avro differ for schema evolution?
- When would XML be preferred or rejected?
- How does schema validation differ from object-graph validation?

## Reference Sources

- Repository roadmap: `CORE_JAVA_CONCEPTS/README.md`
- `JAVA_NOTES/Core Java Interview Questions.java`
- `JAVA_INTERVIEW_PREP_HUB/interview-questions/2025/Interview_Questions_Topic_Wise.txt`
