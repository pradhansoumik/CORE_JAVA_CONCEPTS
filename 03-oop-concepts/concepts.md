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

**What:** Abstraction exposes the operation a caller needs while hiding implementation details.

**Why:** A checkout caller should ask a payment method to pay, not know how each provider contacts its bank.

**How:** Use an interface for a contract that different, possibly unrelated types can implement. Use an abstract class when related classes need shared state or common implementation.

| Interface | Abstract class |
|---|---|
| A type can implement multiple interfaces | A class can extend only one class |
| Defines a contract; may include `default` and `static` methods | Can hold instance state, constructors, and implemented methods |
| Good for capabilities or roles | Good for a shared base among closely related classes |

**Real-life example:** Card and wallet payments both implement `PaymentMethod`, but each performs the payment differently.

**Sealed-class interview note:** A sealed class or interface restricts which types may extend or implement it. It is useful when a model has a deliberately limited set of variants; see the modern Java topic for release details.

## 3. Inheritance, Composition, Constructors, and the Diamond Problem

**What:** Inheritance models an “is-a” relationship; composition models a “has-a” relationship.

**Why:** Reuse behavior only when the relationship is real. An employee is a person; a car has an engine.

**How:** `Employee extends Person` calls `super(name)` to initialize the parent portion. Prefer composition when an object uses another object without being a subtype.

If a class declares no constructor, Java provides a no-argument default constructor. Once you declare a constructor yourself, Java does not add that default constructor. A child constructor calls the parent's no-argument constructor implicitly, or calls a specific parent constructor explicitly with `super(...)` as its first statement.

Java classes have **single inheritance**: a class cannot extend two classes. This avoids ambiguity when both parents provide the same method. Java does allow a class to implement multiple interfaces. If two interfaces provide conflicting `default` methods, the class must override the method and choose explicitly, for example `Printer.super.start()`.

**Interview diamond example:** `Printer` and `Scanner` both define `default start()`. `MultiFunctionDevice implements Printer, Scanner` must override `start()` and resolve the conflict. See [InheritanceDiamondDemo.java](examples/02-inheritance-diamond/InheritanceDiamondDemo.java).

## 4. Overloading, Overriding, and Polymorphism

**What:** Overloading uses the same method name with different parameter lists. Overriding replaces an inherited instance method implementation. Polymorphism lets a parent type refer to different child implementations.

**Why:** A notification service can use one `Notification` contract while email and SMS each send in their own way.

**How:** The compiler chooses an overload using declared types; at runtime Java dispatches an overridden instance method using the actual object's class.

```java
Notification message = new EmailNotification();
message.send(); // Email implementation runs
```

Static methods are **hidden**, not overridden. `main()` is static, so a subclass can declare its own `main()` but does not override the parent's `main()`.

See [PolymorphismDemo.java](examples/03-polymorphism/PolymorphismDemo.java).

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

**Real-life example:** Checkout accepts a discount rule; a new promotion can be supplied without rewriting checkout logic. See [DiscountDemo.java](examples/04-open-closed/DiscountDemo.java).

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
