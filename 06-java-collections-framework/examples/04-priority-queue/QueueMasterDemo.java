import java.util.*;
import java.util.concurrent.*;

public class QueueMasterDemo
{
    public static void main(String[] args) throws InterruptedException
    {

        // 1. ArrayDeque as a FIFO Queue (Preferred over LinkedList)
        System.out.println("=== 1. ArrayDeque (FIFO Queue) ===");
        Queue<String> fifoQueue = new ArrayDeque<>();
        fifoQueue.offer("Task-1");
        fifoQueue.offer("Task-2");
        fifoQueue.offer("Task-3");
        System.out.println("peek(): " + fifoQueue.peek()); // Task-1
        System.out.println("poll(): " + fifoQueue.poll()); // Task-1
        System.out.println("Remaining: " + fifoQueue);     // [Task-2, Task-3]

        // 2. ArrayDeque as a LIFO Stack (Preferred over legacy Stack)
        System.out.println("\n=== 2. ArrayDeque (LIFO Stack) ===");
        Deque<String> stack = new ArrayDeque<>();
        stack.push("Page-Home");
        stack.push("Page-Products");
        stack.push("Page-Cart");
        System.out.println("peek(): " + stack.peek()); // Page-Cart
        System.out.println("pop():  " + stack.pop());  // Page-Cart
        System.out.println("Remaining: " + stack);     // [Page-Products, Page-Home]

        // 3. PriorityQueue (Min-Heap & Interview Trap)
        System.out.println("\n=== 3. PriorityQueue (Min-Heap) ===");
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        pq.offer(40);
        pq.offer(10);
        pq.offer(30);
        pq.offer(20);
        System.out.println("Raw print (NOT sorted!): " + pq); // Heap array order
        System.out.print("Polling in priority order: ");
        while (!pq.isEmpty()) {
            System.out.print(pq.poll() + " "); // 10 20 30 40
        }
        System.out.println();

        // 4. BlockingQueue (Producer-Consumer with ArrayBlockingQueue)
        System.out.println("\n=== 4. ArrayBlockingQueue (Producer-Consumer) ===");
        BlockingQueue<String> blockingQueue = new ArrayBlockingQueue<>(2);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 3; i++) {
                    String item = "Order-" + i;
                    blockingQueue.put(item); // Blocks when capacity (2) is full
                    System.out.println("Produced: " + item);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                Thread.sleep(300); // Simulate slower consumer
                for (int i = 1; i <= 3; i++) {
                    String item = blockingQueue.take(); // Blocks if empty
                    System.out.println("Consumed: " + item);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }
}