import java.io.*;

public class BasicSerializationDemo
{
    public static void main(String[] args) throws Exception
    {
        User original = new User("alice", "sensitive-value");

        byte[] bytes;
        try (ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
             ObjectOutputStream output = new ObjectOutputStream(outputBytes))
        {
            output.writeObject(original);
            output.flush();
            bytes = outputBytes.toByteArray();
        }

        User restored;
        try (ObjectInputStream input = new ObjectInputStream(
                new ByteArrayInputStream(bytes)))
        {
            restored = (User) input.readObject();
        }

        System.out.println("original: " + original);
        System.out.println("restored: " + restored);
        System.out.println("serialized bytes: " + bytes.length);
    }

    private static final class User implements Serializable
    {
        @Serial
        private static final long serialVersionUID = 1L;

        private final String username;
        private final transient String sensitiveCacheValue;

        private User(String username, String sensitiveCacheValue) {
            this.username = username;
            this.sensitiveCacheValue = sensitiveCacheValue;
        }

        @Override
        public String toString() {
            return "User[username=" + username
                    + ", transientValue=" + sensitiveCacheValue + "]";
        }
    }
}
