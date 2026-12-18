import java.util.HashMap;
import java.util.Map;

public class HashMapInternalsDemo {

    public static void main(String[] args)
    {
        Map<Key, String> users = new HashMap<>();
        users.put(new Key(1, "Asha"), "Admin");
        users.put(new Key(17, "Ben"), "Viewer");

        System.out.println(users.get(new Key(1, "Asha")));
        System.out.println("Keys stored: " + users.size());
    }

    private static final class Key {
        private final int id;
        private final String name;

        private Key(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key key)) {
                return false;
            }
            return id == key.id && name.equals(key.name);
        }
    }
}
