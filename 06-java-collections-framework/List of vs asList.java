Java Tricky Question: List.of() vs Arrays.asList()

	At first glance, both seem to create lists easily. But the behavior is very different — and this often trips up even experienced developers.

Let’s see:

// Example 1: Arrays.asList()

	List<String> list1 = Arrays.asList("A", "B", "C");

	list1.set(1, "X"); // ✅ Allowed

	System.out.println(list1); // [A, X, C]

	list1.add("D"); // ❌ Throws UnsupportedOperationException



// Example 2: List.of()

	List<String> list2 = List.of("A", "B", "C");

	list2.set(1, "X"); // ❌ Throws UnsupportedOperationException

🔎 Explanation

	Arrays.asList() → fixed-size list backed by an array.

		> You can update elements with set().
		> But you cannot add/remove.


	List.of() (Java 9+) → truly immutable list.

		> No add, no remove, not even update.


✅ Key Takeaway:

	Use Arrays.asList() when you need updates but don’t need resizing.

	Use List.of() when you want immutability and safety