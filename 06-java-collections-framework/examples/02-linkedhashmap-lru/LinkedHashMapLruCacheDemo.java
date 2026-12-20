import java.util.LinkedHashMap;
import java.util.Map;

public class LinkedHashMapLruCacheDemo {
    public static void main(String[] args) {
        LruCache<Integer, String> cache = new LruCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.get(1);
        cache.put(3, "three");

        System.out.println(cache);
    }

    private static final class LruCache<K, V> extends LinkedHashMap<K, V> {
        private final int maximumSize;

        private LruCache(int maximumSize) {
            super(maximumSize, 0.75f, true);
            this.maximumSize = maximumSize;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > maximumSize;
        }
    }
}
