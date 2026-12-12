# 03 — OOP Concepts

Learn how Java models real things, protects state, and lets different implementations share a common contract. The examples use familiar ideas: bank accounts, employees, devices, notifications, and discounts.

## Learning Path

1. Classes, objects, and encapsulation.
2. Abstraction: expose what a caller needs and hide internal steps.
3. Inheritance versus composition; constructors and `super`.
4. Java's single class inheritance and the interface diamond problem.
5. Overloading, overriding, and runtime polymorphism.
6. Interfaces, abstract classes, functional interfaces, and default/static methods.
7. Open/Closed Principle with a small extension scenario.

## Study Files

- [Concept guide](concepts.md)
- [Interview questions](interview-questions.md)
- [Scenario-based questions](scenario-based/)
- [Scenario template](../templates/SCENARIO_TEMPLATE.md)

## Runnable Examples

Compile and run each example from its folder with JDK 17:

```text
javac BankAccountDemo.java
java BankAccountDemo
```

- [Encapsulation: bank account](examples/01-encapsulation/BankAccountDemo.java)
- [Inheritance example: employee and parent constructor](examples/03-inheritance/InheritanceExample.java)
- [Diamond problem: conflicting interface default methods](examples/03-inheritance/DiamondProblem.java)
- [Compile-time polymorphism: overloading](examples/04-polymorphism/CompileTimePolymorphism.java)
- [Overloading scenario: return type alone is insufficient](../03-oop-concepts/scenario-based/example/ReturnTypeOverloadingScenario.java)
- [Runtime polymorphism: overriding](examples/04-polymorphism/RuntimePolymorphism.java)
- [Static method and `main()` hiding](examples/04-polymorphism/StaticMethodHiding.java)
- [Interfaces, lambdas, and Open/Closed Principle](examples/06-open-closed/DiscountDemo.java)
- [Abstraction example: shared employee base](examples/02-abstract-interface/AbstractionExample.java)
- [Interface example: card and UPI payments](examples/02-abstract-interface/InterfaceExample.java)

## Interview Focus

Prioritize the diamond problem, multiple inheritance, parent constructor calls, abstract class versus interface, interface default/static methods, functional interfaces, polymorphism, `main()` and static method hiding, and the Open/Closed Principle.
