# OOP Concepts — Short Guide

## 1. Classes, Objects, and Encapsulation

**What:** A class defines state and behavior; an object is one instance of that class. Encapsulation keeps state private and exposes controlled operations.

**Why:** A bank balance should not be changed directly by every part of an application. The account should control deposits and withdrawals.

**How:** Make fields `private`; expose methods that validate and update the state.

```java
account.deposit(100);
account.withdraw(25);
```

**Real-life example:** A bank customer uses deposit and withdrawal operations without directly editing the bank's ledger. See [BankAccountDemo.java](examples/01-encapsulation/BankAccountDemo.java).

## 2. Abstraction: Interface or Abstract Class?

### 2.1 Abstraction

#### What is abstraction?

**What:** 
* Abstract class defines what an object fundamentally `IS`.
* Abstraction hides implementation details and exposes only the operation or contract needed by the caller.

Real-life example: Pressing a car's brake pedal is abstraction. The driver uses one action without managing brake fluid, sensors, or brake pads.

```java
AtmMachine atm = new AtmMachine();
atm.withdraw(5000);
```

The caller uses `withdraw()`. Internally, the ATM validates the PIN, checks the balance, updates the ledger, dispenses cash, and prints a receipt.

#### Why abstraction is needed

Abstraction:

- Reduces complexity by hiding implementation details.
- Reduces coupling by allowing callers to depend on a contract.
- Makes it easier to change or add implementations.

```java
checkout.pay(new CardPayment(), 5000);
checkout.pay(new UpiPayment(), 5000);
```

Adding a wallet payment should not require rewriting the checkout caller.

#### How abstraction is implemented

Java provides abstraction through:

- **Interfaces** — define capabilities or contracts.
- **Abstract classes** — provide a shared base for related classes.

```java
interface PaymentMethod {
    void pay(double amount);
}

abstract class Account {
    protected double balance;

    abstract void calculateInterest();

    void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
}
```

#### Abstract class: when to use it

Use an abstract class when closely related classes share:

- Common fields or constructor setup.
- Reusable implemented methods.
- An `is-a` relationship.

```java
abstract class Employee {
    protected final String name;

    protected Employee(String name) {
        this.name = name;
    }

    abstract double calculateSalary();

    protected String identity() {
        return name;
    }
}

class PermanentEmployee extends Employee {
    PermanentEmployee(String name) {
        super(name);
    }

    @Override
    double calculateSalary() {
        return 80000;
    }
}
```

An employee and a permanent employee share the `Employee` base. Salary calculation differs by employee type.

See [AbstractionExample.java](examples/02-abstract-interface/AbstractionExample.java).

#### Abstraction versus encapsulation

| Abstraction | Encapsulation |
|---|---|
| Hides implementation complexity | Hides or protects internal state |
| Answers “what should the caller use?” | Answers “who may change the data?” |
| Uses interfaces and abstract classes | Uses private fields and controlled methods |

**Real-life example:** An ATM uses abstraction to hide the withdrawal process and encapsulation to protect the account balance.

#### Sealed types

A sealed class or interface can restrict which classes may extend or implement it. This is useful when the complete set of types is known.

```java
sealed interface Payment permits CardPayment, UpiPayment, WalletPayment {
}
```

Sealed types control inheritance; abstraction provides the public contract.

### 2.2 Interface

#### What is an interface?

**What:** 
* Interface defines what an object `CAN DO`. It is a contract that classes can implement.
* An interface is a contract that describes a capability. It usually contains abstract method declarations.

```java
interface Reportable {
    void generateReport();
}
```

#### Why use an interface?

Use an interface when unrelated classes share a capability:

- `Invoice` and `Attendance` can generate reports.
- `CardPayment` and `UpiPayment` can process payments.
- `EmailNotifier` and `SmsNotifier` can send notifications.

Interfaces also allow a class to implement multiple capabilities.

```java
class Invoice implements Reportable {
    @Override
    public void generateReport() {
        System.out.println("Invoice report");
    }
}

class Attendance implements Reportable {
    @Override
    public void generateReport() {
        System.out.println("Attendance report");
    }
}
```

An invoice and attendance record are unrelated, but both satisfy the `Reportable` capability.

See [InterfaceExample.java](examples/02-abstract-interface/InterfaceExample.java).

#### How interfaces work

An interface can contain:

- Abstract methods
- Default methods
- Static methods
- Private methods for Java 9+ internal reusable code
- Constants

```java
interface PaymentMethod {
    void pay(double amount);

    default void logPayment(double amount) {
        System.out.println("Payment: " + amount);
    }

    static boolean isValidAmount(double amount) {
        return amount > 0;
    }

    private void audit(double amount) {
        // reusable internal interface logic
    }
}
```

#### Default methods

A default method provides implementation without requiring every existing implementer to change.

**Why:** It supports interface evolution and backward-compatible additions.

```java
interface Logger {
    default void log(String message) {
        System.out.println(message);
    }
}
```

#### Static methods

A static interface method belongs to the interface and is called using the interface name.

```java
PaymentMethod.isValidAmount(500);
```

It is useful for utility behavior related to the interface.

#### Functional interface

**What:** A functional interface has exactly one abstract method and can be implemented with a lambda.

```java
@FunctionalInterface
interface DiscountPolicy {
    double discountFor(double amount);
}

DiscountPolicy tenPercent = amount -> amount * 0.10;
```

The interface may also contain default and static methods.

#### Sealed interface

A sealed interface restricts its direct implementing types.

```java
sealed interface Payment permits CardPayment, UpiPayment, WalletPayment {
}
```

Every permitted subtype must be final, sealed, or non-sealed.

### 2.3 Interface versus Abstract Class

| Difference | Interface | Abstract class |
|---|---|---|
| Relationship | Can-do/capability | Is-a/shared base |
| Inheritance | A class can implement multiple interfaces | A class can extend only one class |
| Constructors | Cannot declare constructors | Can declare constructors |
| Instance fields | No instance fields | Can have instance fields |
| Method implementation | Abstract, default, static, and private methods | Abstract and concrete methods |
| State | Cannot maintain instance state | Can maintain and initialize shared state |
| Access modifiers | Public API; fields are public static final constants | Supports public, protected, package-private, and private members |
| Use case | Different, unrelated implementations of a capability | Closely related types sharing setup or behavior |
| Diamond conflict | Multiple interfaces may conflict on default methods; implementer resolves it | Single class inheritance avoids a class diamond for parent implementation |
| Java enhancement | Default and static methods in Java 8; private interface methods in Java 9 | Sealed inheritance in Java 17 |

**Important behavior:** An interface and an abstract class are not simply interchangeable.

- Use an interface to define a capability and enable multiple implementation.
- Use an abstract class to reuse shared state or implementation in a related inheritance hierarchy.
- A class may extend one abstract class and implement several interfaces.

```java
abstract class Document {
    protected final String title;

    protected Document(String title) {
        this.title = title;
    }
}

interface Printable {
    void print();
}

class Invoice extends Document implements Printable {
    Invoice(String title) {
        super(title);
    }

    @Override
    public void print() {
        System.out.println(title);
    }
}
```

### 2.4 Interview Checklist

- [ ] Can I explain abstraction with the ATM or car brake example?
- [ ] Can I explain why abstraction reduces complexity and coupling?
- [ ] Can I explain an interface as a capability contract?
- [ ] Can I explain abstract, default, static, and private interface methods?
- [ ] Can I explain a functional interface and give a lambda example?
- [ ] Can I compare interface and abstract class inheritance support?
- [ ] Can I explain constructors and instance fields in each?
- [ ] Can I explain Java 8 interface evolution and Java 9 private methods?
- [ ] Can I explain default-method conflict resolution and the diamond problem?
- [ ] Can I explain when Java 17 sealed types are useful?
- [ ] Can I give a real-life example for each choice?

**Interview-ready answer:**

> Abstraction hides implementation details behind a contract. An interface represents a capability and can be implemented by unrelated types, while an abstract class represents a shared base for closely related types with reusable state or implementation. A class can implement multiple interfaces but extend only one class. Interfaces evolved through default, static, and private methods; sealed classes and interfaces further restrict inheritance when the complete subtype set is known.

## 3. Inheritance, Composition, Constructors, and the Diamond Problem

**What:** Inheritance models an “is-a” relationship; composition models a “has-a” relationship.

**Why:** Reuse behavior only when the relationship is real. An employee is a person; a car has an engine.

**How:** `Employee extends Person` calls `super(name)` to initialize the parent portion. Prefer composition when an object uses another object without being a subtype.

If a class declares no constructor, Java provides a no-argument default constructor. Once you declare a constructor yourself, Java does not add that default constructor. A child constructor calls the parent's no-argument constructor implicitly, or calls a specific parent constructor explicitly with `super(...)` as its first statement.

Java classes have **single inheritance**: a class cannot extend two classes. This avoids ambiguity when both parents provide the same method.

#### Types of inheritance in Java

| Type | Meaning | Short example |
|---|---|---|
| Single | One child extends one parent | `Employee extends Person` |
| Multilevel | A child is derived from another derived class | `Employee extends Staff`, and `Staff extends Person` |
| Hierarchical | Multiple children extend the same parent | `PermanentEmployee extends Employee` and `ContractEmployee extends Employee` |
| Multiple | One type inherits capabilities from multiple types | Java classes cannot do this; interfaces can use `implements A, B` |
| Hybrid | A combination of inheritance types | Java mainly uses interface combinations and one class-inheritance chain |

**1. Single inheritance**

```java
class Person {
    protected String name;
}

class Employee extends Person {
    private int employeeId;
}
```

**2. Multilevel inheritance**

```java
class Person {
    protected String name;
}

class Staff extends Person {
    protected String department;
}

class Employee extends Staff {
    private int employeeId;
}
```

**3. Hierarchical inheritance**

```java
class Employee {
    protected int employeeId;
}

class PermanentEmployee extends Employee {
}

class ContractEmployee extends Employee {
}
```

**4. Multiple inheritance through interfaces**

Java does not allow a class to extend multiple classes, but a class may implement multiple interfaces:

```java
interface Printer {
    void print();
}

interface Scanner {
    void scan();
}

class OfficeDevice implements Printer, Scanner {
    public void print() { }
    public void scan() { }
}
```

**5. Hybrid inheritance**

> Important: Java does not support hybrid inheritance using classes alone because it does not allow multiple inheritance of classes.
  However, we can achieve hybrid inheritance using a combination of classes and interfaces.

```java
class Document {
}

interface Printable {
    void print();
}

interface Scannable {
    void scan();
}

class OfficeDocument extends Document implements Printable, Scannable {
    public void print() { }
    public void scan() { }
}
```

#### Constructor chaining

A child constructor should initialize the parent portion first. `super(...)` must be the first statement in the child constructor.

```java
class Person {
    Person(String name) {
        // initialize person
    }
}

class Employee extends Person {
    Employee(String name, int employeeId) {
        super(name);
        // initialize employee
    }
}
```

If a class declares no constructor, Java provides a no-argument default constructor. Once a constructor is declared explicitly, Java does not add a default constructor. A child constructor can call a specific parent constructor with `super(...)` or rely on an implicit `super()` call when the parent has a no-argument constructor.

#### Diamond Problem in Java

**What:** The diamond problem occurs when a type can receive the same default method from multiple interfaces and Java cannot automatically decide which implementation to use.

```text
      Printer/Scanner
        /       \
 start()     start()
        \       /
   MultiFunctionDevice
```

**Real-life example:** A printer and a scanner both provide a `start()` action. A multi-function device implements both interfaces. Which `start()` should it use?

```java
interface Printer {
    default String start() {
        return "Printer ready";
    }
}

interface Scanner {
    default String start() {
        return "Scanner ready";
    }
}

class MultiFunctionDevice implements Printer, Scanner {
    @Override
    public String start() {
        return Printer.super.start() + "; " + Scanner.super.start();
    }
}
```

**How Java solves it:** Java allows multiple interface inheritance, but a conflicting default method must be resolved explicitly in the implementing class. The class can choose one implementation or provide a new combined implementation.

See [InheritanceExample.java](examples/03-inheritance/InheritanceExample.java) for constructor and class inheritance. See [DiamondProblem.java](examples/03-inheritance/DiamondProblem.java) for the interface diamond example.

## 4. Overloading, Overriding, and Polymorphism

**What:** Polymorphism means one common operation can behave differently depending on the arguments or the actual object. Java commonly demonstrates it in two ways:

- **Compile-time (static) polymorphism:** method overloading. The compiler selects a method using the declared argument types and parameter list.
- **Runtime (dynamic) polymorphism:** method overriding. At runtime, Java selects the implementation using the actual object's class.

**Why:** A notification service can expose one `send` operation while supporting different message forms and delivery methods.

```java
sender.send("System alert");
sender.send("Invoice", "Your invoice is ready"); // Compiler selects by argument list

Notifier notifier = new EmailNotifier();
notifier.send("Your report is ready"); // Runtime selects EmailNotifier.send()
```

| Overloading | Overriding |
|---|---|
| Same method name, different parameter list | Child class provides a new implementation of an inherited instance method |
| Resolved at compile time | Resolved at runtime using the actual object's class |
| Return type alone cannot distinguish overloads | Return type must be the same or covariant |
| Static methods can be overloaded | Static methods are hidden, not overridden |

**Interview follow-up:** `main()` cannot be overridden because it is static. A subclass may declare another `main()` method; that is method hiding, and the invoked static method is selected using the class name or reference type at compile time.

### Static methods are hidden, not overridden

**Why:** An instance method belongs to an object, so Java can choose its implementation from the object's runtime class. A static method belongs to a class, so Java chooses it at compile time using the declared class or reference type.

In [StaticMethodHiding.java](examples/04-polymorphism/StaticMethodHiding.java), `parentReference` is declared as `Parent` but refers to a `Child` object:

- `parentReference.identify()` calls `Parent.identify()` because the reference type is `Parent`. Calling static methods this way is legal but not recommended; prefer `Parent.identify()`.
- `parentReference.describe()` calls `Child.describe()` because `describe()` is an overridden instance method and dispatches using the runtime object.

When a child declares a static method with the same signature as its parent, it **hides** the parent method. It does not replace behavior through runtime dispatch. `main()` is static too, so a child `main()` hides rather than overrides the parent's `main()`.

See [CompileTimePolymorphism.java](examples/04-polymorphism/CompileTimePolymorphism.java) for overloading, [ReturnTypeOverloadingScenario.java](../03-oop-concepts/scenario-based/example/ReturnTypeOverloadingScenario.java) for why return type alone cannot overload, [RuntimePolymorphism.java](examples/04-polymorphism/RuntimePolymorphism.java) for overriding, and [StaticMethodHiding.java](examples/04-polymorphism/StaticMethodHiding.java) for static method and `main()` hiding.

> Yes! You can have multiple main() methods with different parameters, but the JVM entry point is the standard public static void main(String[] args) method (or its equivalent String... args signature).

> "No, the static main() method cannot be overridden in Java. However, a subclass can define a static main() method with the same signature. This is called method hiding, not method overriding."

## 5. Functional Interfaces and Interface Methods

A functional interface has exactly one abstract method, so it can be implemented with a lambda. It may also have `default` and `static` methods.

```java
@FunctionalInterface
interface DiscountPolicy {
    double discountFor(double amount);

    default String name() { return "custom discount"; }
    static DiscountPolicy none() { return amount -> 0; }
}
```

**Real-life example:** Checkout accepts a discount rule; a new promotion can be supplied without rewriting checkout logic. See [DiscountDemo.java](examples/06-open-closed/DiscountDemo.java).

## 6. Open/Closed Principle

**What:** Software should be open for extension but closed for modification.

**Why:** Adding a new discount should not require editing and retesting a long `if/else` block in checkout.

**How:** Depend on a `DiscountPolicy` contract and add another policy implementation or lambda.

**Real-life example:** Add a seasonal discount by supplying a new policy; the checkout calculation remains unchanged.

## Interview Memory Cues

- Encapsulation: **protect state; provide safe operations**.
- Abstraction: **say what; hide how**.
- Inheritance: **is-a**; composition: **has-a**.
- Overload: **compile-time choice**; override: **runtime choice**.
- Diamond: **two interface defaults conflict; override and choose**.
- Open/Closed: **add a behavior without rewriting the stable caller**.
