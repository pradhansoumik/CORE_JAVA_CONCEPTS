# Java 8: Functional Interface & Lambda Expression Basics

## 1. Topics Covered
- What is a Functional Interface?
- What is a Lambda Expression?
- 3 ways to implement a Functional Interface (class `implements`, anonymous class, lambda)
- Core built-in Functional Interfaces (`Consumer`, `Supplier`, `Function`, `Predicate`)
- Inheritance rules when a Functional Interface extends another interface (3 use cases)

---

## 2. What is a Functional Interface?
- An interface that contains **exactly 1 abstract method**.
- Also known as a **SAM Interface** (Single Abstract Method).
- The `@FunctionalInterface` annotation can be added at the top—it is **optional**, but strongly recommended because it tells the compiler to throw a compilation error if someone tries to add a second abstract method.

```java
@FunctionalInterface
public interface Bird {
    void canFly(String val);
}
```

### Valid Methods Inside a Functional Interface
Even though **only 1 abstract method** is allowed, a Functional Interface **can** also contain:
1. **`default` methods** (with implementation)
2. **`static` methods** (with implementation)
3. **Methods inherited from `java.lang.Object`** (e.g., `toString()`, `equals()`, `hashCode()`) — these do **not** count toward the 1-abstract-method limit because every class implementing the interface automatically inherits them from `Object`.

```java
@FunctionalInterface
public interface Bird {
    void canFly(String val); // ✅ The ONLY abstract method

    default void getHeight() {
        // default method implementation
    }

    static void canEat() {
        // static method implementation
    }

    String toString(); // Object class method — does NOT break @FunctionalInterface
}
```

```java
// Compilation ERROR if uncommented:
@FunctionalInterface
public interface InvalidBird {
    void canFly(String val);
    void getHeight(); // ❌ Error: Multiple non-overriding abstract methods found
}
```

---

## 3. What is a Lambda Expression & 3 Ways to Implement a Functional Interface
A **Lambda Expression** is a concise way to provide the implementation of a Functional Interface using the arrow operator `->`: `(parameters) -> { body }`.

* Lambda expression is a new and important feature of Java which was included in Java SE 8.
* Java lambda expression is treated as a function, so compiler does not create .class file.
* It helps to iterate, filter and extract data from collection.
* Lambda expression provides implementation of functional interface.

### Comparison of the 3 Approaches

```text
Functional Interface: Bird { void canFly(String val); }
        │
        ├──► 1. Using "implements"      (separate concrete class)
        ├──► 2. Using Anonymous Class   (inline new Bird() { ... })
        └──► 3. Using Lambda Expression (String value) -> { ... }
```

#### Approach 1: Using `implements`
```java
public class Eagle implements Bird {
    @Override
    public void canFly(String val) {
        System.out.println("Eagle Bird Implementation");
    }
}

// Usage:
Bird eagleObject = new Eagle();
eagleObject.canFly("vertical");
```

#### Approach 2: Using Anonymous Class
```java
public class Main {
    public static void main(String[] args) {
        Bird eagleObject = new Bird() {
            @Override
            public void canFly(String val) {
                System.out.println("Eagle Bird Implementation");
            }
        };
        eagleObject.canFly("vertical");
    }
}
```

#### Approach 3: Using Lambda Expression
```java
public class Main {
    public static void main(String[] args) {
        Bird eagleObject = (String value) -> {
            System.out.println("Eagle Bird Implementation");
        };
        eagleObject.canFly("vertical");
    }
}
```

---

## 4. The 4 Core Built-In Functional Interfaces (`java.util.function`)

| Interface | Abstract Method | Input | Return | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| **`Consumer<T>`** | `void accept(T t)` | 1 argument (`T`) | `void` | Performs an action/side-effect with no return value |
| **`Supplier<T>`** | `T get()` | None (`()`) | `T` | Supplies/produces a result |
| **`Function<T, R>`** | `R apply(T t)` | 1 argument (`T`) | `R` | Accepts input, processes it, returns a result |
| **`Predicate<T>`** | `boolean test(T t)` | 1 argument (`T`) | `boolean` | Evaluates a condition and returns `true`/`false` |

### Code Examples

#### 1. `Consumer<T>`
```java
Consumer<Integer> loggingObject = (Integer val) -> {
    if (val > 10) {
        System.out.println("Logging");
    }
};
loggingObject.accept(11); // Output: Logging
```

#### 2. `Supplier<T>`
```java
// Single-expression form:
Supplier<String> isEvenNumber = () -> "this is the data i am returning";
System.out.println(isEvenNumber.get());

// Block form:
Supplier<String> isEvenNumberBlock = () -> {
    return "this is the data i am returning";
};
System.out.println(isEvenNumberBlock.get());
```

#### 3. `Function<T, R>`
```java
Function<Integer, String> integerToString = (Integer num) -> {
    String output = num.toString();
    return output;
};
System.out.println(integerToString.apply(64)); // Output: "64"
```

#### 4. `Predicate<T>`
```java
Predicate<Integer> isEven = (Integer val) -> {
    if (val % 2 == 0) {
        return true;
    } else {
        return false;
    }
};
System.out.println(isEven.test(19)); // Output: false
```

---

## 5. Inheritance Rules: Functional Interface Extending Another Interface

### Use Case 1: Functional Interface extending a Non-Functional Interface
- ❌ **Invalid:** If the parent interface has an **abstract** method and the child `@FunctionalInterface` adds its own abstract method → **Compilation Error** (2 abstract methods total).
```java
public interface LivingThing {
    public void canBreathe(); // abstract
}

@FunctionalInterface
public interface Bird extends LivingThing { // ❌ Compilation Error
    void canFly(String val);
}
```
- ✅ **Valid:** If the parent interface provides a **`default`** implementation instead of an abstract method → child still has only 1 abstract method.
```java
public interface LivingThing {
    default public boolean canBreathe() {
        return true;
    }
}

@FunctionalInterface
public interface Bird extends LivingThing { // ✅ Valid
    void canFly(String val);
}
```

### Use Case 2: Normal Interface extending a Functional Interface
- ✅ **Valid:** A regular interface (without `@FunctionalInterface`) can extend a Functional Interface and add more abstract methods freely.
```java
@FunctionalInterface
public interface LivingThing {
    public boolean canBreathe();
}

public interface Bird extends LivingThing { // ✅ Valid (Bird is just a normal interface)
    void canFly(String val);
}
```

### Use Case 3: Functional Interface extending another Functional Interface
- ❌ **Invalid:** Adding a **new, different** abstract method breaks `@FunctionalInterface` (2 abstract methods).
```java
@FunctionalInterface
public interface LivingThing {
    public boolean canBreathe();
}

@FunctionalInterface
public interface Bird extends LivingThing { // ❌ Compilation Error
    void canFly(String val);
}
```
- ✅ **Valid:** Re-declaring the **exact same abstract method** signature overrides the parent method, so there is still only 1 abstract method.
```java
@FunctionalInterface
public interface LivingThing {
    public boolean canBreathe();
}

@FunctionalInterface
public interface Bird extends LivingThing { // ✅ Valid
    boolean canBreathe();
}

// Usage:
public class Main {
    public static void main(String[] args) {
        Bird eagle = () -> true;
        System.out.println(eagle.canBreathe()); // Output: true
    }
}
```

---

## 6. Quick Interview Traps to Remember
1. **`@FunctionalInterface` is optional**, just like `@Override`—any interface with 1 abstract method works with lambdas, but the annotation protects against accidental edits.
2. **`Object` class methods** (`toString`, `equals`, `hashCode`) declared in an interface do **not** count as additional abstract methods.
3. **Under the hood**, lambdas are **not** syntactic sugar for anonymous inner classes—they use `invokedynamic` + `LambdaMetafactory`, avoiding extra `.class` files on disk and reducing memory overhead.