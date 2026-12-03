# Intro to Recursion (10/26)

Every recursive problem will involve *at least one* recursive case and *at least one* base case.\
(There can be multiple of each!)

## Rewrite an iterative approach into a recursive approach
```java
// iterative approach
public static void writeStars(int n) {
    for (int i = 0; i < n; i++) {
        System.out.print("*");
    }
    System.out.println();
}

// recursive approach
public static void writeStars(int n) {
    // base case: n == 0
    if (n == 0) {
        System.out.println();
    } else {
        System.out.print("*");
        writeStars(n - 1);
    }
}
```
(Note that for simplicity, we don't handle the case `n < 0` in the recursive approach.)\
**Tail recursion** is when the last statement in the recursive solution is recursive. This kind of recursion is easily converted into an iterative approach, which is more efficient.\
There will be a question on the midterm about *recursive tracing* as well as one about *recursive programming*, with the latter being the harder of the two.

## More examples of recursive programming
```java
import java.util.Scanner;

public static void reverse(Scanner input) {
    // recursive case
    if (input.hasNextLine()) {
        String line = input.nextLine();
        reverse(input); // reverse() is invoked independently!
        System.out.println(line);
    }
    // base case: input is empty, do nothing
}
```
A **call stack** is an artifact of control flow: `main` might call `reverse` which might call `reverse` again and so on. When the topmost `reverse` finishes executing, it is popped from the call stack, and so on until the call stack is empty.
```java
// post: e.g., n = -348 -> -334488
public static int stutter(int n) {
    if (n < 0) {
        return -stutter(-n);
    } else if (n < 10) {
        // base case: one-digit numbers:
        return n * 11;
        // this base case is required: with only if (n == 0) {return 0;}, stutter(5) would call
        // stutter(5 % 10) = stutter(5) again and recurse forever
    }
    // recursive case
    return 100 * stutter(n / 10) + stutter(n % 10);
}
```
