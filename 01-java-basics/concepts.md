# Java Basics — Concepts and Mental Models

This guide starts with the path from source code to execution, then builds a mental model for values, references, strings, and object equality. Run the linked examples as you study; the output is part of the explanation.

## 1. From Java Source to Execution

Think of Java as a two-stage path: the compiler translates source into a platform-independent class-file format, and a JVM for the target platform executes that bytecode.

```mermaid
flowchart LR
    A[Java source .java] -->|javac| B[Bytecode .class]
    B --> C[JVM for the operating system]
    C --> D[Class loading and verification]
    D --> E[Interpreter and JIT compiler]
    E --> F[Machine instructions]
```

- **JDK:** the development kit. It includes tools such as `javac` and a runtime image for running Java applications.
- **JVM:** the virtual machine that loads and executes Java bytecode. JVM implementations are platform-specific.
- **Bytecode:** instructions stored in `.class` files. The same bytecode can run on a compatible JVM on another operating system.
- **Interpreter and JIT:** the JVM can interpret bytecode and compile frequently executed code into native machine code at runtime.
- **JRE:** historically, the runtime package containing a JVM and libraries. Since Java 9, distributions are modular and a separate JRE installation is not consistently provided; for development, install a JDK.

**Mental model:** `javac` translates; the JVM loads, checks, and executes. “Write once, run anywhere” depends on compatible Java runtimes, APIs, and configuration.

## 2. Primitive Values and References

Java has eight primitive types:

| Category | Types | Typical use |
|---|---|---|
| Whole numbers | `byte`, `short`, `int`, `long` | Counts, indexes, IDs when numeric semantics are appropriate |
| Decimal numbers | `float`, `double` | Approximate fractional values; use `BigDecimal` for decimal arithmetic requiring exact decimal behavior |
| Character | `char` | A UTF-16 code unit, not necessarily a complete Unicode character by itself |
| Boolean | `boolean` | `true` or `false` |

A primitive variable contains a primitive value. A reference variable contains a reference to an object, or `null`.

```mermaid
flowchart LR
    A[primitive variable: count] -->|contains 7| B[primitive value]
    C[reference variable: first] -->|refers to| D[object: Box value 10]
    E[reference variable: alias] -->|same object| D
```

The diagram is a behavior model, not a promise about exact physical memory layout. JVM optimizations can change where or how data is represented internally.

```java
int count = 7;
int anotherCount = count;
anotherCount = 9;
// count is still 7

Box first = new Box(10);
Box alias = first;
alias.value = 20;
// first.value is now 20 because both references reach the same object
```

See [PrimitiveAndReferenceDemo.java](examples/01-primitives-and-references/PrimitiveAndReferenceDemo.java).

Expected output:

```text
originalCount = 7
copiedCount = 9
first.value = 20
alias.value = 20
```

The primitive copy changes independently. The two references point to the same `Box`, so changing through either reference is visible through the other.

### Important initialization distinction

- Fields receive default values: numeric primitives become zero, `boolean` becomes `false`, `char` becomes `\u0000`, and references become `null`.
- Local variables do **not** receive a usable default value. The compiler requires definite assignment before a local variable is read.
- Wrapper types such as `Integer` and `Boolean` are reference types. Autoboxing/unboxing converts between wrapper objects and primitives; unboxing `null` throws `NullPointerException`.

### Expressions, arrays, wrappers, and varargs

- Java evaluates expressions according to precedence and associativity; use parentheses when they make intent clearer.
- Integer arithmetic uses integer rules: `5 / 2` is `2`. If either operand is floating-point, the result can be fractional: `5 / 2.0` is `2.5`.
- `byte`, `short`, and `char` operands are promoted to `int` in most arithmetic expressions. Narrowing a larger value requires an explicit cast and may lose information.
- Integer overflow does not automatically throw an exception. Choose types and validation based on the domain.
- `&&` and `||` short-circuit: the right side is evaluated only when needed. `&` and `|` can also operate on booleans but evaluate both operands.
- Arrays have a fixed length, use zero-based indexes, and are objects. Reading or writing an invalid index throws `ArrayIndexOutOfBoundsException`.
- Wrapper classes (`Integer`, `Long`, `Double`, `Boolean`, and others) let primitive values participate where objects are required. Prefer primitives when `null` is not meaningful; remember unboxing `null` throws.
- A varargs parameter (`int... values`) is treated as an array inside the method. It must be the final parameter, and a call can pass zero or more arguments.

See [ExpressionsArraysVarargsDemo.java](examples/05-expressions-arrays-varargs/ExpressionsArraysVarargsDemo.java).

Expected output:

```text
5 / 2 = 2
5 / 2.0 = 2.5
array length = 3
values[1] = 4
sum = 6
false && checkRightSide() = false
```

There is no `right side evaluated` line: `false && ...` short-circuits.

## 3. Java Passes Arguments by Value

Java always passes arguments by value. For a primitive, the copied value is the primitive itself. For an object, the copied value is the reference. Both the caller and the method can then refer to the same object, but reassigning the method's local reference does not reassign the caller's variable.

```mermaid
sequenceDiagram
    participant Caller
    participant Method
    participant Object
    Caller->>Method: copy primitive value or object reference
    Method->>Object: mutate shared object (visible to caller)
    Method->>Method: reassign local parameter
    Note over Caller: caller's variable still holds its original value/reference
```

In the example, changing a shared object's field is visible to the caller; assigning a new object to the method parameter is not.

See [PassByValueDemo.java](examples/02-pass-by-value/PassByValueDemo.java).

Expected output:

```text
count after increment = 10
box.value after changeValue = 20
box.value after reassign = 20
```

**Interview-ready phrasing:** “Java is always pass-by-value. With an object argument, the value being copied is the reference, so the method can mutate the referenced object but cannot replace the caller's reference.”

## 4. Strings and the String Pool

`String` is immutable: after construction, its character sequence cannot be changed. Operations that appear to modify a string produce another `String` value instead.

The String Pool is a runtime-managed set of canonical strings. String literals and compile-time constant string expressions are interned. Equal literal expressions can therefore refer to the same pooled object. Explicit construction with `new String(...)` creates a distinct object, even if its contents match a literal.

```mermaid
flowchart TD
    A[String literal java] --> P[String Pool entry]
    B[Another equal literal] --> P
    C[Explicitly constructed String] --> H[Separate String object]
```

- Compare contents with `equals()`, not `==`.
- `==` on references tests whether both references identify the same object.
- `intern()` returns the canonical pooled string for that content.
- `StringBuilder` is mutable and generally preferred for repeated concatenation in one thread.
- `StringBuffer` is mutable and synchronizes its operations; synchronization does not automatically make a larger multi-step workflow atomic.
- Immutability helps strings be safely shared, supports pooling, and allows stable hashing. It is not a guarantee that every string operation is cheap.

See [StringPoolDemo.java](examples/03-string-pool/StringPoolDemo.java).

Expected output:

```text
literal == sameLiteral: true
literal == compileTimeConcat: true
literal == createdObject: false
literal.equals(createdObject): true
literal == runtimeConcat: false
literal == createdObject.intern(): true
```

## 5. Equality, Identity, and Hash Codes

There are two different questions:

- **Identity:** are these references to the very same object? Use `==` for references.
- **Logical equality:** do these objects represent equivalent values? Use `equals()` when the class defines that meaning.

The `Object.equals()` implementation uses identity by default. Value classes commonly override it. When overriding `equals()`, also implement `hashCode()` so equal objects return the same hash code.

### The contract to remember

1. If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` must be `true`.
2. Different objects may have the same hash code; collisions are allowed.
3. Repeated `hashCode()` calls should be consistent while equality-relevant state is unchanged.
4. `equals()` should be reflexive, symmetric, transitive, and consistent, and return `false` for `null`.

Hash-based collections use a hash to find a candidate bucket and equality to distinguish keys within it. A mutable key is dangerous if fields used by `equals()`/`hashCode()` change while it is in a hash-based collection: later lookups may search a different bucket.

See [EqualityAndHashCodeDemo.java](examples/04-equality-and-hashcode/EqualityAndHashCodeDemo.java).

Expected output:

```text
same reference: false
logically equal: true
same hash code: true
unique keys in set: 1
```

## 6. Language Behavior to Preview

These modifiers and rules appear throughout Java; OOP will explore their design implications in more depth.

- `static` belongs to the class rather than a particular instance. Static methods are hidden, not overridden.
- `final` prevents reassignment of a variable, overriding of a method, or extension of a class, depending on where it is used. A `final` reference can still point to a mutable object.
- Access levels are `public`, `protected`, package-private (no modifier), and `private`.
- `this` refers to the current object; `super` accesses superclass members and constructors.
- A constructor initializes an instance; constructors are not inherited. If a class declares no constructor, the compiler may provide a no-argument default constructor.
- Java selects overloaded methods at compile time based on declared types and argument compatibility. Overridden instance method dispatch depends on the runtime object's class.
- The conventional `public static void main(String[] args)` is an entry-point method, not an instance method. A subclass cannot override a static method, though a same-signature static method can hide it.

## Quick Revision

- `javac` compiles source to bytecode; a JVM executes bytecode for its platform.
- Primitive assignment copies a value; reference assignment copies a reference.
- Java is pass-by-value even when an object is passed.
- `==` checks reference identity; `equals()` checks the class's logical equality definition.
- Equal objects must have equal hash codes; equal hash codes do not prove equality.
- String literals and compile-time constant strings are pooled; `new String(...)` creates a distinct object.
- Fields get default values; local variables must be definitely assigned before use.

## Check Your Understanding

1. Why does changing a method parameter's object's field affect the caller, while reassigning that parameter does not?
2. When might two equal strings have `==` return `true`, and why should application logic still use `equals()`?
3. What behavior can break if a key's `hashCode()` changes after insertion into a `HashMap`?
4. Does `final Box box` make the `Box` object immutable? Why or why not?
