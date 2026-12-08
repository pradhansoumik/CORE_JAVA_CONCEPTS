# Arrays & Strings — Concepts and Mental Models

## 1. Arrays

### What is an array?

An array is a fixed-length, indexed object that stores elements of one component type. Array indexes begin at zero.

```java
int[] scores = {75, 82, 91};

System.out.println(scores[0]); // 75
System.out.println(scores.length); // 3
```

#### Why do array indexes begin at zero?

Array indexing is **zero-based** because an index represents the **distance or offset** from the start of the array.

```text
scores[0] → 0 positions from the start → 75
scores[1] → 1 position from the start  → 82
scores[2] → 2 positions from the start  → 91
```

For `int[] scores = {75, 82, 91};`, the array's first element is the starting point:

```mermaid
flowchart LR
    A[Start of array] -->|offset 0| B[75: index 0]
    A -->|offset 1| C[82: index 1]
    A -->|offset 2| D[91: index 2]
```

Conceptually, Java can calculate an element's location using:

```text
location of element = base address + index × size of each element
```

Therefore:

- Index `0` means add no offset.
- Index `1` means move past one element.
- The last valid index is always `length - 1`.

```java
System.out.println(scores[0]);           // First element
System.out.println(scores[scores.length - 1]); // Last element
```

> **Memory cue:** An index is an offset, and the beginning is offset `0`.

### Why arrays exist

Arrays provide compact, fast indexed storage when the number of elements and their position matter. They have no automatic resizing, insertion, or removal behavior; those operations belong to collections.

Real-life analogy: a row of numbered lockers is fixed in size. Each locker has an index, but moving every locker would be expensive.

### How arrays work

- The size is fixed after creation.
- Primitive arrays store primitive values.
- Object arrays store references to objects.
- Reading or writing an invalid index throws `ArrayIndexOutOfBoundsException`.
- Arrays implement an object identity and do not override `equals()` with element comparison.

```mermaid
flowchart LR
    A[Array variable] -->|reference| B[Fixed-size array object]
    B --> C[Index 0]
    B --> D[Index 1]
    B --> E[Index 2]
```

Use `Object[]` or typed arrays when references are needed. Remember that an array of objects stores references, not object copies.

## 2. Array Copying and Aliasing

### What is aliasing?

Aliasing occurs when two array variables refer to the same array object.

```java
int[] original = {10, 20};
int[] alias = original;

alias[0] = 99;
System.out.println(original[0]); // 99
```

Both variables point to the same array.

### Why copying matters

A method that receives an array may mutate the caller's data. If the method only needs to read the array or should protect the caller, make an explicit copy.

```java
int[] copy = Arrays.copyOf(original, original.length);
copy[0] = 50;
// original is unchanged
```

Deep copying is required for arrays of mutable objects: copying the outer array does not copy each object.

See [Array Copy and Aliasing Demo](examples/02-array-copy-and-alias/ArrayCopyAliasDemo.java).

## 3. Primitive Arrays and Object Arrays

```java
int[] primitiveValues = new int[3]; // {0, 0, 0}
String[] names = new String[3];     // {null, null, null}
```

`int[]` uses primitive storage. `String[]` stores three references; no `String` objects exist unless they are assigned.

```java
names[0] = "Asha";
```

assigns a reference, not a copy of the array element.

## 4. Multidimensional Arrays

Java implements multidimensional arrays as arrays of arrays.

```java
int[][] matrix = new int[2][3];
matrix[0][1] = 10;
```

A jagged array can have different row lengths:

```java
int[][] jagged = new int[2][];
jagged[0] = new int[3];
jagged[1] = new int[5];
```

## 5. `java.util.Arrays`

### What

`java.util.Arrays` contains utility methods for arrays.

### Why

It avoids repetitive, error-prone loops for common operations.

### How

```java
int[] numbers = {40, 10, 30};

Arrays.sort(numbers);
System.out.println(Arrays.toString(numbers));

int index = Arrays.binarySearch(numbers, 30);
int[] copy = Arrays.copyOf(numbers, numbers.length);
Arrays.fill(copy, -1);
```

`binarySearch()` requires the array to be sorted for the search contract.

See [Arrays Utility Demo](examples/05-arrays-utility/ArraysUtilityDemo.java).

## 6. Strings

### What is a String?

A `String` represents immutable character sequence data. Java 9+ implementations use runtime-compatible optimizations internally, but the language behavior remains: String content cannot be changed through public String operations.

### Why String is immutable

Immutability provides:

- safe sharing between methods and threads
- stable hash codes for keys
- reduced accidental mutation
- predictable behavior for pooling and caching
- safer use in security-sensitive APIs

It does not mean all String operations are fast or that every String is pooled.

### How immutability works conceptually

```java
String name = "Java";
name = name.concat(" 17");
```

The original `"Java"` object is unchanged. `name` is reassigned to a new result.

## 7. String Pool

### What

The String Pool is a runtime-managed set of canonical strings. String literals and compile-time constant expressions may share the same pool entry.

```mermaid
flowchart TD
    A[String literal java] --> P[String Pool entry]
    B[Another equal literal] --> P
    C[Explicitly created String] --> H[Separate String object]
```

### Why

Pooling can reduce duplicate storage for common compile-time string values.

### How

```java
String a = "core";
String b = "core";
String c = new String("core");

System.out.println(a == b);       // true, typically
System.out.println(a == c);       // false
System.out.println(a.equals(c)); // true
System.out.println(a == c.intern()); // true
```

Use `equals()` for content. `==` checks identity. Avoid relying on interned identity unless `intern()` or deliberate pooling is part of the design.

See [String Pool Demo](examples/03-string-pool/StringPoolDemo.java).

## 8. Compile-Time and Runtime Concatenation

Compile-time constants can be folded:

```java
String a = "ja" + "va";
String b = "java";
System.out.println(a == b); // true
```

Runtime concatenation creates a new result:

```java
String first = "ja";
String result = first + "va";
```

The second example uses runtime values and is not guaranteed to refer to the pooled literal.

Modern Java compilers may use `invokedynamic` for concatenation optimization; the interview rule remains: never use `==` to compare String content.

## 9. `String` versus `StringBuilder` versus `StringBuffer`

| Type | Mutability | Thread-safe | Typical use |
|---|---|---|---|
| `String` | Immutable | Inherently shared safely | Small, stable text values and keys |
| `StringBuilder` | Mutable | No | Local, repeated building in one thread |
| `StringBuffer` | Mutable | Yes, synchronized operations | Legacy or genuinely shared String building |

Repeated concatenation in a loop can create many intermediate strings:

```java
String result = "";
for (int i = 0; i < 1000; i++) {
    result = result + i;
}
```

Prefer:

```java
StringBuilder result = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    result.append(i);
}
```

Synchronization is not a complete solution for every concurrent workflow. For a local builder, `StringBuilder` is usually the right choice.

See [Concatenation Demo](examples/04-string-concatenation/ConcatenationDemo.java).

## 10. Common Interview Traps

| Question | Correct answer |
|---|---|
| Are arrays fixed in size? | Yes; replacing the array with a larger one requires a new array |
| Does assigning one array variable to another copy the array? | No; it creates another reference to the same object |
| Does array `equals()` compare elements? | No; array classes inherit reference identity behavior |
| Are equal Strings always the same object? | No; content equality and identity are separate |
| Is `new String(...)` always a new object? | It requests a distinct String object, though JVM optimizations can complicate internal storage details |
| Why is String immutable? | Safe sharing, stable hashing, security, and predictable behavior |
| Is `StringBuffer` automatically fast because it is thread-safe? | No; synchronization adds overhead and may not make the whole workflow atomic |

## 11. Interview-ready Summary

> An array is a fixed-size object with zero-based indexes and reference or primitive elements. Array variables can alias the same object, and copying requires `Arrays.copyOf()` or an explicit copy. A String is immutable; pooling shares suitable canonical text, but pooling is not content equality. Use `equals()` for String content, `StringBuilder` for repeated local building, and `StringBuffer` only when synchronized builder operations are genuinely required.

## Quick Revision

- Array length is fixed.
- Primitive array elements are values; object array elements are references.
- Assignment aliases arrays; `Arrays.copyOf()` copies element entries.
- Deep-copy object arrays manually.
- `==` compares String identity, not content.
- String literals and compile-time concatenation may be pooled.
- Runtime concatenation produces a runtime result.
- Use `StringBuilder` for repeated local concatenation.
