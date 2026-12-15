import java.util.Comparator;
import java.util.PriorityQueue;

public class PriorityQueueDemo
{
    public static void main(String[] args)
    {
        PriorityQueue<Integer> urgentFirst = new PriorityQueue<>(Comparator.reverseOrder());
        urgentFirst.add(10);
        urgentFirst.add(100);
        urgentFirst.add(50);

        while (!urgentFirst.isEmpty()) {
            System.out.println("Priority: " + urgentFirst.poll());
        }
    }
}
