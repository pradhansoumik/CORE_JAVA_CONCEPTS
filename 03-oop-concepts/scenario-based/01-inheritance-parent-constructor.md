# Employee Inheritance and Parent Constructor

## Interview Prompt

A system has a `Person` base class and an `Employee` subtype. How should the employee initialize the person's name, and in what order do the constructors run?

## Source

- `Interview_Questions_Topic_Wise.txt`: inheritance scenario — how to call the parent constructor (Deloitte).

## Real-Life Context

An employee is a person, so the `Person` portion should be initialized before employee-specific fields.

## My Approach

_Add the class relationship and explain why `super(name)` must be the first constructor statement._

## Code and Expected Output

_Add a small runnable example and trace the constructor order._

## Follow-up Questions

- What happens if the parent has no no-argument constructor?
- Can a constructor be overridden?
- When would composition be a better model?

## My Interview Notes

_Add what you want to review after the interview._
