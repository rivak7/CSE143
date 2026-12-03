# Merge Sort (11/4)
Types of sorting algorithms we discussed:
- Bubble Sort (compare adjacent elements repeatedly): O(n^2)
- Insertion Sort (take the next element and slide it left into its place in the already-sorted part of the list): O(n^2), but O(n) on a list that's already (nearly) sorted
- Selection Sort (find the min repeatedly and assemble the sorted list): O(n^2)
- Quicksort (choose a pivot and partition the rest of the elements repeatedly): O(n log n) on average. Falls to O(n^2) when you choose a bad pivot.
- Merge Sort (split the list in half, recursively sort each half, then merge the two sorted halves): O(n log n) always

## Implementing Merge Sort
```java
// TODO: implement this myself
// recursively split the list in half until each list is a singleton
// repeatedly merge the lists until there is only one list left
```
