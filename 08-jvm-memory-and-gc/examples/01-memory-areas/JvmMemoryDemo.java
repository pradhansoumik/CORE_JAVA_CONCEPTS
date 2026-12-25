import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.RuntimeMXBean;

public class JvmMemoryDemo
{
    public static void main(String[] args)
    {
        Runtime runtime = Runtime.getRuntime();
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

        System.out.println("JVM name: " + runtimeBean.getVmName());
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("String class loader: " + String.class.getClassLoader());
        System.out.println("Application class loader: " + JvmMemoryDemo.class.getClassLoader());

        Object root = new byte[1024 * 1024];

        System.out.println("Heap init bytes: " + memoryBean.getHeapMemoryUsage().getInit());
        System.out.println("Heap used bytes: " + memoryBean.getHeapMemoryUsage().getUsed());
        System.out.println("Heap committed bytes: " + memoryBean.getHeapMemoryUsage().getCommitted());
        System.out.println("Heap max bytes: " + memoryBean.getHeapMemoryUsage().getMax());

        System.out.println("Runtime free bytes: " + runtime.freeMemory());
        System.out.println("Runtime max bytes: " + runtime.maxMemory());

        System.out.println("Reachable temporary object bytes: " + 1024 * 1024);
        System.out.println("root class: " + root.getClass().getName());
    }
}
