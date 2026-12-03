# Complexity Classes (10/19)
- O(1) - removing from a queue/popping from a stack, etc.
- O(log n) - binary search
- O(n) - linear search
- O(n log n) - good sorting algorithms
- O(n^2) - many intuitive sorting algorithms
- O(n^3)
- O(2^n) and worse - operations research tries to deal with these kinds of problems without taking this amount of time (see the traveling salesman problem)

## Max Sum Problem
Find the contiguous part of an array with the largest sum. For example, in `[2, -5, 4, -1, 3, -6, 1]` the answer is `[4, -1, 3]`, with sum 6.

All three versions below assume the array has at least one element, and the part has to contain at least one number (so for an all-negative array, the answer is the largest single element).

### Approach 1: Brute force, O(n^3)
Try every start `i` and every end `j`, and add up `list[i..j]` from scratch each time.
```java
public static int maxSum1(int[] list) {
    int max = list[0];
    for (int i = 0; i < list.length; i++) {
        for (int j = i; j < list.length; j++) {
            // recompute the sum of list[i..j]
            int sum = 0;
            for (int k = i; k <= j; k++) {
                sum += list[k];
            }
            if (sum > max) {
                max = sum;
            }
        }
    }
    return max;
}
```
Three nested loops give O(n^3).

### Approach 2: Cumulative sums, O(n^2)
The sum of `list[i..j]` is just the sum of `list[i..j-1]` plus `list[j]`. So for each start `i`, keep a running total as `j` moves right instead of starting over.
```java
public static int maxSum2(int[] list) {
    int max = list[0];
    for (int i = 0; i < list.length; i++) {
        int sum = 0;
        for (int j = i; j < list.length; j++) {
            sum += list[j];     // sum of list[i..j], reusing the previous total
            if (sum > max) {
                max = sum;
            }
        }
    }
    return max;
}
```
Two nested loops give O(n^2).

### Approach 3: Kadane's Algorithm, O(n)
Go through the array once. At each index, keep the best sum of a part that ends right there. If the sum so far is negative, it can only hurt what comes next, so throw it away and start fresh at the current element.
```java
public static int maxSum3(int[] list) {
    int max = list[0];
    int sum = list[0];      // best sum of a part ending at the current index
    for (int i = 1; i < list.length; i++) {
        if (sum < 0) {
            sum = list[i];  // start a new part here
        } else {
            sum += list[i]; // extend the current part
        }
        if (sum > max) {
            max = sum;
        }
    }
    return max;
}
```
Trace on `[2, -5, 4, -1, 3, -6, 1]`:

| `i` | `list[i]` | `sum` | `max` |
|---|---|---|---|
| 0 | 2 | 2 | 2 |
| 1 | -5 | -3 | 2 |
| 2 | 4 | 4 (reset, since -3 < 0) | 4 |
| 3 | -1 | 3 | 4 |
| 4 | 3 | 6 | 6 |
| 5 | -6 | 0 | 6 |
| 6 | 1 | 1 | 6 |

One loop gives O(n).
