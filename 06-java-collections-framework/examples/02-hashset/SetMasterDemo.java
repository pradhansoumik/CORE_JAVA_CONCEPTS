import java.util.*;

class Player implements Comparable<Player>
{
    int id;
    String name;

    Player(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Used by HashSet & LinkedHashSet
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player p)) return false;
        return id == p.id && Objects.equals(name, p.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    // Used by TreeSet (natural order: by id)
    @Override
    public int compareTo(Player other) {
        return Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return id + ":" + name;
    }
}

public class SetMasterDemo
{
    public static void main(String[] args)
    {

        List<String> input = List.of("Java", "Spring", "AWS", "Java", "Docker");

        // 1. ORDERING & DUPLICATES
        Set<String> hashSet       = new HashSet<>(input);
        Set<String> linkedHashSet = new LinkedHashSet<>(input);
        Set<String> treeSet       = new TreeSet<>(input);

        System.out.println("=== 1. Ordering & Duplicates ===");
        System.out.println("Input:         " + input);
        System.out.println("HashSet:       " + hashSet       + "  (unordered)");
        System.out.println("LinkedHashSet: " + linkedHashSet + "  (insertion order)");
        System.out.println("TreeSet:       " + treeSet       + "  (sorted A-Z)");

        // 2. NULL HANDLING
        System.out.println("\n=== 2. Null Handling ===");
        System.out.println("HashSet add(null):       " + hashSet.add(null));       // true
        System.out.println("LinkedHashSet add(null): " + linkedHashSet.add(null)); // true
        try {
            treeSet.add(null);
        } catch (NullPointerException e) {
            System.out.println("TreeSet add(null):       NullPointerException (not allowed)");
        }

        // 3. CUSTOM OBJECTS (equals/hashCode vs Comparable)
        System.out.println("\n=== 3. Custom Objects ===");
        Player p1 = new Player(10, "Aarav");
        Player p2 = new Player(5,  "Rohan");
        Player p3 = new Player(10, "Aarav"); // duplicate of p1

        Set<Player> hashPlayers   = new HashSet<>(List.of(p1, p2, p3));
        Set<Player> linkedPlayers = new LinkedHashSet<>(List.of(p1, p2, p3));
        Set<Player> treePlayers   = new TreeSet<>(List.of(p1, p2, p3));

        System.out.println("HashSet:       " + hashPlayers);
        System.out.println("LinkedHashSet: " + linkedPlayers);
        System.out.println("TreeSet:       " + treePlayers + "  (sorted by id via compareTo)");

        // 4. TREESET EXCLUSIVE: NavigableSet Methods
        System.out.println("\n=== 4. TreeSet NavigableSet Methods ===");
        TreeSet<Integer> scores = new TreeSet<>(List.of(40, 20, 60, 10, 30));
        System.out.println("Scores:      " + scores);
        System.out.println("first():     " + scores.first());          // 10
        System.out.println("last():      " + scores.last());           // 60
        System.out.println("lower(30):   " + scores.lower(30));        // 20 (< 30)
        System.out.println("higher(30):  " + scores.higher(30));       // 40 (> 30)
        System.out.println("subSet(20,50): " + scores.subSet(20, 50)); // [20, 30, 40]
    }
}