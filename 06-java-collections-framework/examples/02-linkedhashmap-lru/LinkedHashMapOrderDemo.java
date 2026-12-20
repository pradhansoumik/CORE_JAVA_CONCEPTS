import java.util.LinkedHashMap;
import java.util.Map;

public class LinkedHashMapOrderDemo
{
    public static void main(String[] args)
    {

        // 1. Default: Insertion Order (accessOrder = false)
        Map<String, Integer> insertionOrderMap = new LinkedHashMap<>();
        insertionOrderMap.put("A", 1);
        insertionOrderMap.put("B", 2);
        insertionOrderMap.put("C", 3);

        insertionOrderMap.get("A");      // Access "A"
        insertionOrderMap.put("B", 20);  // Update existing key "B"

        System.out.println("Insertion Order (default): " + insertionOrderMap);
        // Output: {A=1, B=20, C=3}  --> Order DID NOT change!

        // -------------------------------------------------------------

        // 2. Access Order (accessOrder = true) - LRU order
        Map<String, Integer> accessOrderMap = new LinkedHashMap<>(16, 0.75f, true);
        accessOrderMap.put("A", 1);
        accessOrderMap.put("B", 2);
        accessOrderMap.put("C", 3);

        accessOrderMap.get("A");         // Access "A" -> moves to tail
        accessOrderMap.put("B", 20);     // Update "B" -> moves to tail

        System.out.println("Access Order (LRU):        " + accessOrderMap);
        // Output: {C=3, A=1, B=20}  --> C is now oldest (head), B is newest (tail)!
    }
}