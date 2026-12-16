# Comparable and Comparator in Sorted Collections

## Source Checked

Oracle JDK 17.0.9: sorting APIs and their use by `TreeMap`, `TreeSet`, and `PriorityQueue`.

## Two Ways to Define Order

- `Comparable<T>` defines a natural ordering inside a type using `compareTo(other)`.
- `Comparator<T>` defines an external ordering using `compare(left, right)`.

```text
Comparable: object knows its default order
Comparator: caller supplies the order for this operation
```

```java
record Employee(String name, int salary) {}

Comparator<Employee> bySalary = Comparator.comparingInt(Employee::salary);
Comparator<Employee> byName = Comparator.comparing(Employee::name);
employees.sort(bySalary);
employees.sort(byName);
```

## How Sorted Collections Use the Result

A sorting algorithm uses negative/zero/positive results to order two values. `TreeMap` and `TreeSet` also use zero as the same ordering position:

```text
compare(a, b) < 0 -> a before b
compare(a, b) = 0 -> same sorted key/element position
compare(a, b) > 0 -> a after b
```

If a comparator returns zero for two objects that are not equal according to `equals()`, a `TreeMap` treats them as one key and a `TreeSet` retains only one. Make the order consistent with equality when the domain requires both values to remain distinct.

Use `Integer.compare(a, b)` rather than `a - b`; subtraction can overflow and produce an incorrect comparison.
