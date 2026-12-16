
📦 ArrayList:

	✅ What It Is
	
		A resizable array implementation of the List interface.
		Part of java.util package.
		Not thread-safe — multiple threads modifying it simultaneously can cause issues.
		
	🧠 Key Features
	
		Fast read and write operations.
		Automatically grows when capacity is exceeded.
		Allows nulls, duplicates, and maintains insertion order.
		
	🎯 When to Use
	
		Use ArrayList when:

			You're in a single-threaded environment.
			You need fast insertions and deletions.
			
	🚨 Why ArrayList Throws ConcurrentModificationException
	
		When you use an ArrayList and modify it while iterating, Java throws a ConcurrentModificationException. This is because:
		The ArrayList iterator is fail-fast.
		It tracks a modCount (modification count) internally.
		If the list is structurally modified (e.g., add(), remove()) after the iterator is created, the iterator detects the change and throws the exception.
		
🧵 CopyOnWriteArrayList:

	✅ What It Is
	
		A thread-safe variant of ArrayList.
		Part of java.util.concurrent package.
		Uses a copy-on-write strategy: every write (add, remove, etc.) creates a new copy of the underlying array.
		
	🧠 Key Features
	
		Safe for concurrent reads and writes.
		Ideal for read-heavy scenarios with rare modifications.
		Slower writes due to array copying.
		No ConcurrentModificationException during iteration.
	
	Use CopyOnWriteArrayList when:

		You're in a multi-threaded environment.
		Your app does lots of reads, but few writes.
		
	✅ Why CopyOnWriteArrayList Works
	
		CopyOnWriteArrayList avoids this problem by:
		Creating a new copy of the array every time you modify it.
		Its iterator works on a snapshot of the array taken at the time of iteration.
		So even if you modify the list during iteration, the iterator doesn’t care — it’s reading from the old copy.