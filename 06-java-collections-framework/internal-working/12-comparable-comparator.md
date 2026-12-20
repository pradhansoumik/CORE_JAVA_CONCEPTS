# Java `Comparable` vs `Comparator`

## 1. Simple Understanding (Core Concept)

Both interfaces are used to **define sorting order** for objects in Java (used by `Collections.sort()`, `List.sort()`, `Arrays.sort()`, `TreeSet`, `TreeMap`, and `PriorityQueue`).

* **`Comparable<T>`** — *"I know how to compare **myself** with another object of my own type."*
  * Defines the **natural (default)** sorting order **inside** the class itself.
  * Package: `java.lang`
  * Method: `int compareTo(T o)`

* **`Comparator<T>`** — *"I am an **external judge** who knows how to compare two objects."*
  * Defines **custom / multiple** sorting orders **outside** the class.
  * Package: `java.util`
  * Method: `int compare(T o1, T o2)`

### Return Value Rule (Same for Both)
| Return Value | Meaning |
| :--- | :--- |
| **Negative (`< 0`)** | First object comes **before** second (`a < b`) |
| **Zero (`0`)** | Both objects are **equal** in ordering (`a == b`) |
| **Positive (`> 0`)** | First object comes **after** second (`a > b`) |

---

## 2. Visual Mental Model

```text
Comparable (Internal / Built-in):
┌─────────────────────────────┐
│        class Player         │
│  compareTo(Player other)    │  ──► Default order: by id
└─────────────────────────────┘

Comparator (External / Plug-in):
┌───────────────┐
│  Player p1    │───┐
│  Player p2    │───┼──► Comparator.comparing(Player::getName)  ──► Sort by Name
└───────────────┘   ├──► Comparator.comparing(Player::getRuns)  ──► Sort by Runs
                    └──► ...getRuns().reversed()                ──► Top Scorer First
```

---

## 3. Code Examples

### A. `Comparable` (Natural Ordering Inside the Class)
```java
import java.util.*;

class Player implements Comparable<Player> {
    int id;
    String name;
    int runs;

    Player(int id, String name, int runs) {
        this.id = id;
        this.name = name;
        this.runs = runs;
    }

    // Natural order: sort by id (ascending)
    @Override
    public int compareTo(Player other) {
        // ✅ Use Integer.compare() instead of (this.id - other.id) to avoid integer overflow!
        return Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return id + ":" + name + "(" + runs + ")";
    }
}
```

### B. `Comparator` (Custom & Multiple Orders Outside the Class)
```java
import java.util.*;

public class ComparatorDemo {
    public static void main(String[] args) {
        List<Player> squad = new ArrayList<>(List.of(
            new Player(3, "Virat", 12000),
            new Player(1, "Rohit", 10500),
            new Player(2, "Shubman", 3500)
        ));

        // 1. Uses Comparable (natural order: by id)
        Collections.sort(squad);
        System.out.println("By ID (Comparable):   " + squad);

        // 2. Uses Comparator (custom order: by name A-Z)
        squad.sort(Comparator.comparing(p -> p.name));
        System.out.println("By Name (Comparator): " + squad);

        // 3. Uses Comparator (descending by runs, tie-break by name)
        squad.sort(
            Comparator.comparingInt((Player p) -> p.runs)
                      .reversed()
                      .thenComparing(p -> p.name)
        );
        System.out.println("By Runs Desc:         " + squad);

        // 4. TreeSet with custom Comparator (ignores Comparable!)
        Set<Player> byRunsSet = new TreeSet<>(
            Comparator.comparingInt((Player p) -> p.runs).reversed()
        );
        byRunsSet.addAll(squad);
        System.out.println("TreeSet by Runs:      " + byRunsSet);
    }
}
```

### Expected Output
```text
By ID (Comparable):   [1:Rohit(10500), 2:Shubman(3500), 3:Virat(12000)]
By Name (Comparator): [1:Rohit(10500), 2:Shubman(3500), 3:Virat(12000)]
By Runs Desc:         [3:Virat(12000), 1:Rohit(10500), 2:Shubman(3500)]
TreeSet by Runs:      [3:Virat(12000), 1:Rohit(10500), 2:Shubman(3500)]
```

---

## 4. Real-Life Use Cases

* **E-Commerce Product Listing (Amazon / Flipkart):**
  * **Natural order (`Comparable`):** Default product ranking by Product ID or relevance.
  * **Custom orders (`Comparator`):** User switches the dropdown to *"Price: Low to High"*, *"Price: High to Low"*, *"Customer Rating"*, or *"Newest First"*.
* **Cricket Leaderboard / Tournament Table:**
  * One `Player` or `Team` class, sorted differently depending on the view: by **Points** (descending), tie-broken by **Net Run Rate** (`thenComparing()`).
* **Sorting Third-Party / Legacy Classes:**
  * When you cannot edit a class's source code (e.g., a library DTO or `LocalDate`), `Comparator` lets you define custom sorting externally.
* **Flight / Hotel Search:**
  * Same list of flights sorted by **Cheapest Price**, **Shortest Duration**, or **Earliest Departure**.

---

## 5. Common Interview Traps

1. **Integer Overflow Bug:**
   * ❌ `return this.id - other.id;` (breaks when values approach `Integer.MIN_VALUE` / `Integer.MAX_VALUE`).
   * ✅ `return Integer.compare(this.id, other.id);`
2. **`TreeSet` / `TreeMap` Duplicate Trap:**
   * Sorted collections use `compareTo() == 0` (or `compare() == 0`)—**not** `equals()`—to detect duplicates!
   * If your `Comparator` only compares `runs`, two different players with the exact same `runs` will be treated as duplicates, and the second one will be dropped. Always add a tie-breaker like `.thenComparing(p -> p.id)`.
3. **`null` Safety:**
   * Passing `null` to `compareTo()` throws `NullPointerException`. With `Comparator`, you can safely handle nulls using:
     ```java
     Comparator.nullsLast(Comparator.comparing(p -> p.name))
     ```

---

## 6. Quick Comparison Table

| Feature | `Comparable<T>` | `Comparator<T>` |
| :--- | :--- | :--- |
| **Package** | `java.lang` | `java.util` |
| **Method** | `compareTo(T o)` | `compare(T o1, T o2)` |
| **Sorting Sequences** | **Single** (default / natural) | **Multiple** (custom) |
| **Modifies Original Class?** | **Yes** (must implement inside class) | **No** (defined externally / lambda) |
| **Usage** | `Collections.sort(list)` | `list.sort(comparator)` |
| **Functional Interface?** | No (technically 1 method, not annotated) | **Yes** (`@FunctionalInterface`, lambda-ready) |
| **Default Helpers** | None | `reversed()`, `thenComparing()`, `nullsFirst()`, `nullsLast()` |