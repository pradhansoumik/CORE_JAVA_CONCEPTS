# Increment a Shared Counter from 100 Threads

## Interview Prompt

A shared integer is incremented by 100 threads. How would you make the final result correct, and what guarantees does each solution provide?

## Source

- `Interview_Questions_Topic_Wise.txt`: Algosec — variable `i` incremented across 100 threads.
- `Core Java Interview Questions.java`: thread safety, `volatile`, synchronization, and atomics.

## Clarify the Requirements

- Does each thread increment once or many times?
- Must the solution maximize throughput or simply guarantee correctness?
- Is the counter the only shared state?

## My Approach

_Compare a synchronized solution with an atomic counter. Explain why `volatile` alone is insufficient for `count++`._

## Code and Expected Result

_Add a runnable example and explain how task completion is coordinated before reading the result._

## Trade-offs and Edge Cases

_Add contention, overflow, executor lifecycle, and alternatives here._

## Follow-up Questions

_Add interviewer follow-ups here._

## My Interview Notes

_Add what you want to review after the interview._
