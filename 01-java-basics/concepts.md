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

### The simplest mental model

> **Identity answers:** “Are these references pointing to the same object?”  
> **Equality answers:** “Do these two objects represent the same value?”  
> **Hash code answers:** “Which hash bucket should this object be considered in?”

These are three related but different concepts. Senior Java developers must explain all three, and especially how `equals()` and `hashCode()` work together.

### 5.1 Identity: `==` for object references

#### What is identity?

Reference identity means that two variables refer to the exact same object instance.

```java
User first = new User("E-104", "Asha");
User second = first;

System.out.println(first == second); // true: same object
```

For reference types:

```java
first == second
```

asks whether both references contain the same reference to the same object.

For primitive values:

```java
int a = 10;
int b = 10;
System.out.println(a == b); // true
```

`==` compares actual primitive values.

> **Memory cue:** `==` = “same object or same primitive value,” not “same-looking value.”

#### Why identity matters

Java often creates multiple objects that hold the same information. Identity tells us whether an application is dealing with the original object or another object with equivalent data.

Real-life analogy:

- Two employees may have the same employee ID.
- Are they the same person, or two separate employee records for the same ID?

Identity says whether both references represent the same record instance. Equality can say whether the two record instances represent the same employee by business rule.

#### How Java defines it

At a conceptual level, `Object` provides identity-based behavior:

```java
public boolean equals(Object obj) {
    // Object implementation compares references
    return this == obj;
}

public native int hashCode();
```

The exact JVM implementation of `hashCode()` is platform/runtime dependent, but the practical rule is that objects that are not equal may still receive the same or a different hash code.

### 5.2 Logical equality: `equals()`

#### What is logical equality?

Logical equality means that two objects represent the same value according to the rules defined by the class.

For example, two `EmployeeKey` objects may be equal when their `employeeId` values are equal, even if they are different Java objects.

```java
EmployeeKey key1 = new EmployeeKey("E-104");
EmployeeKey key2 = new EmployeeKey("E-104");

System.out.println(key1 == key2);       // false: different objects
System.out.println(key1.equals(key2)); // true: same employee ID
```

#### Why logical equality is needed

Without logical equality:

- `ArrayList.contains()` may not find a logically equal employee.
- `HashSet` may store duplicate employee IDs.
- `HashMap` may create duplicate entries for keys that represent the same identity.
- Applications may compare the wrong two objects for login, order, invoice, or account operations.

#### How to implement `equals()` correctly

A practical implementation should:

1. Return `true` when comparing the object with itself.
2. Return `false` for `null`.
3. Verify the correct type.
4. Compare equality-relevant fields.
5. Honor symmetry, transitivity, reflexivity, and consistency.

```java
public final class EmployeeKey {
    private final String employeeId;

    public EmployeeKey(String employeeId) {
        this.employeeId = employeeId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true; // Fast identity check
        }

        if (!(other instanceof EmployeeKey)) {
            return false;
        }

        EmployeeKey that = (EmployeeKey) other;
        return employeeId.equals(that.employeeId);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(employeeId);
    }
}
```

For JDK 16+, pattern matching makes the type check shorter:

```java
@Override
public boolean equals(Object other) {
    if (this == other) {
        return true;
    }

    if (!(other instanceof EmployeeKey that)) {
        return false;
    }

    return employeeId.equals(that.employeeId);
}
```

Use `Objects.equals(a, b)` instead of `a.equals(b)` when either value may be `null`.

### 5.3 Hash codes

#### What is `hashCode()`?

A hash code is an integer used to help hash-based collections find an object's likely storage location.

A hash code is **not** an identifier and is **not** guaranteed to be unique.

```java
EmployeeKey first = new EmployeeKey("E-104");
EmployeeKey second = new EmployeeKey("E-104");

System.out.println(first.hashCode());
System.out.println(second.hashCode());
```

Equal objects must receive the same hash code. The reverse is not necessarily true: two unequal objects may receive the same hash code; this is called a **hash collision**.

#### Why hash codes are needed

A `HashSet` or `HashMap` could compare every key linearly, but that would not scale. Hashing narrows the search:

```mermaid
flowchart LR
    A[Call hashCode] --> B[Choose candidate bucket]
    B --> C[Compare keys using equals]
    C -->|equal| D[Existing key found or duplicate rejected]
    C -->|not equal| E[Collision: check next or compare candidates]
```

Real-life analogy:

- The hash code is like an employee's department directory number.
- `equals()` is like checking the exact employee ID and name inside that directory.

The directory number narrows the search; it does not prove that two people are identical.

> **Memory cue:** `hashCode()` finds the neighborhood, while `equals()` identifies the exact match.

### 5.4 The equality and hash-code contract

#### What

If two objects compare equal, they must produce the same hash code:

```text
if a.equals(b) == true
then a.hashCode() == b.hashCode()
```

This is a one-way reminder of the core contract:

- Equal objects → equal hash codes: required.
- Equal hash codes → equal objects: not required.

#### Why

Suppose `equals()` says these keys are equal, but they produce different hash codes:

```java
key1.equals(key2) == true
key1.hashCode() != key2.hashCode()
```

A `HashMap` can place them in different buckets. Its lookup may never compare the second key, so the existing value can appear missing.

#### How to satisfy the contract

- Include every field used by `equals()` in `hashCode()`.
- Do not include fields that are not used by `equals()` unless they are also immutable/equality-derived.
- Return a stable hash while equality-relevant state remains unchanged.
- Use `Objects.hash(...)` for normal implementations, or a more efficient hand-written combination for hot code.

```java
@Override
public int hashCode() {
    return Objects.hash(employeeId, departmentCode);
}
```

The example is clear but allocates a small array for the object arguments. For highly frequent hashing of a small fixed set of fields, a hand-written formula may be more suitable:

```java
int result = employeeId != null ? employeeId.hashCode() : 0;
result = 31 * result + (departmentCode != null ? departmentCode.hashCode() : 0);
return result;
```

The exact number is not important; the combination of equality fields is.

#### Important `equals()` properties

An implementation must be:

| Property | Meaning | Practical rule |
|---|---|---|
| Reflexive | `x.equals(x)` is `true` | Always check identity first |
| Symmetric | `x.equals(y)` implies `y.equals(x)` | Do not allow one class to return different results |
| Transitive | If `x=y` and `y=z`, then `x=z` | Keep equality rules consistent |
| Consistent | Repeated calls give the same result while state is unchanged | Do not use random values or changing external state |
| Null-safe | `x.equals(null)` is `false` | Explicitly handle `null` |

Avoid comparing incompatible classes. A class that overrides `equals()` should not violate symmetry through inheritance. For value classes, consider `final` types or a well-defined `instanceof` implementation.

### 5.5 HashMap/HashSet behavior end to end

#### How Java searches

When a key is inserted or looked up:

```mermaid
flowchart TD
    A[Compute key.hashCode] --> B[Select bucket]
    B --> C[Examine candidate keys in bucket]
    C --> D{candidate == key or candidate.equals(key)?}
    D -->|Yes| E[Return existing entry or replace duplicate]
    D -->|No| F[Continue collision comparison]
```

A simplified `HashMap` lookup is:

```text
bucket = hash(key.hashCode())
search all reasonable candidates in bucket
if key == candidate or key.equals(candidate)
    return existing entry
otherwise
    continue or return missing
```

#### How `HashSet` uses both methods

```java
Set<EmployeeKey> employees = new HashSet<>();

employees.add(new EmployeeKey("E-104"));
employees.add(new EmployeeKey("E-104"));

System.out.println(employees.size()); // 1 with correct equals/hashCode
```

The second key is considered a duplicate because:

1. It has the same hash code.
2. `equals()` returns `true`.

Using only `equals()` and forgetting `hashCode()` can make `HashSet` treat logically equal keys as distinct.

See [EqualityAndHashCodeDemo.java](examples/04-equality-and-hashcode/EqualityAndHashCodeDemo.java).

Expected output:

```text
same reference: false
logically equal: true
same hash code: true
unique keys in set: 1
```


### 5.6 Real-life scenario: mutable keys

#### What happens

A key is inserted into a `HashMap` while its employee ID is `E-104`. Later the key is changed to `E-105`.

```java
EmployeeKey mutableKey = new EmployeeKey("E-104");
Map<EmployeeKey, String> map = new HashMap<>();
map.put(mutableKey, "Asha");

mutableKey.employeeId = "E-105"; // Never do this if the field defines equality

System.out.println(map.get(mutableKey)); // May return null
```

#### Why it fails

The entry remains in the bucket selected by the old `E-104` hash code. The lookup now calculates the new `E-105` hash code and searches another bucket.

#### How to prevent it

- Make equality/hash fields immutable and `final`.
- If a field must change, remove the key before mutation and insert it again afterward.
- Prefer immutable value objects such as records or final classes for map keys.

```java
public record EmployeeKey(String employeeId) {
}
```

A record provides `equals()`, `hashCode()`, and `toString()` behavior based on its components. It is suitable when employee ID is the complete, immutable identity of the key.

### 5.7 Common interview traps

| Trap | Correct understanding |
|---|---|
| “Equal hash codes mean objects are equal” | False; equal hash codes only allow possible equality |
| “Unequal objects must have unequal hash codes” | False; collisions are normal |
| “Overriding `equals()` is enough” | No; hash-based collections also require a matching `hashCode()` |
| “Objects with the same `toString()` are equal” | Only if `equals()` defines that rule |
| “A `HashMap` finds entries using only `hashCode()`” | Hash selects the bucket; `equals()` identifies the key |
| “A mutable key is safe if I mutate it later” | No; mutating equality fields can make the key unreachable |
| “String equality uses `==`” | No; use `equals()` for String content |
| “`hashCode()` must uniquely identify an object” | No; uniqueness is impossible and not required |


### 5.8 Interview-ready answer

A strong one-minute answer is:

> `==` compares primitive values or object identity. `equals()` defines logical equality for a class. `hashCode()` supplies a bucket hint for hash-based collections. Equal objects must have equal hash codes because collections first use the hash code to locate the bucket and then `equals()` to find the exact key. Equal hash codes do not prove equality, and unequal objects may collide. Mutable equality fields can make an inserted key impossible to retrieve, so keys should normally be immutable.

### Memory cue

```text
Identity  -> same object
Equality  -> same value by class rules
Hash code -> same neighborhood for equal values
Hash bucket -> hashCode narrows
Exact match -> equals confirms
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
