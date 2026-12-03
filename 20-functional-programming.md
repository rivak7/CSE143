# Functional Programming (11/23)

See CSE 341

## Concept
- **procedural**: action-oriented; **OOP**: objects with state and behavior; **functional**: describe *what* you want, not *how* (e.g., no loop counter, condition, update)
- **first-class citizen**: can be stored in a variable, passed as a parameter, and returned. Includes primitive & objects. Functions weren't, until Java 8
- **higher-order function**: takes a function as a parameter. We focus on **map**, **filter**, **reduce**
- functional languages: Lisp, Scheme, Haskell, ML/OCaml. Python, Java, etc. have since adopted these ideas

## Streams
- data: **source** then **modifiers** (any number, chained) then **terminator**
  - sources: `list.stream()`, `Arrays.stream(arr)`, `IntStream.range(a, b)` (`a` inclusive, `b` exclusive)
  - modifiers: `map`, `filter`, `distinct`, `parallel`
  - terminators: `forEach`, `sum`, `count`, `min`, `max`, `average`, `summaryStatistics`, `reduce`
- style: one call per line after the source

## Lambdas and `::`
- **lambda**: anonymous function, `parameter -> body`. Parameter type is inferred; multiple parameters need parentheses, e.g., `(a, b) -> a * b`
- a lambda parameter can't reuse a local variable's name (e.g., if `n` is taken, use `x`)
- **method reference** (`::`): refer to an existing method instead of wrapping it in a lambda
```java
words.stream()
    .map(n -> n + " ")              // lambda
    .forEach(System.out::print);    // same as n -> System.out.print(n)
```

## map, filter, distinct
- **map**: transforms each value; **filter**: keeps values that pass a `boolean` test; **distinct**: drops duplicates
```java
int[] numbers = {4, 3, -4, 8, 73, 2, 507, -2, 8, -4, 14, 8, 9, -2, 3, 15, -7, 9, 3, -7, 15};
int sum = Arrays.stream(numbers)    // sum of distinct |evens|: 28
    .map(Math::abs)
    .filter(i -> i % 2 == 0)
    .distinct()
    .sum();
```
- order matters: filter before map avoids wasted work, but `map(Math::abs)` must come before `distinct()` so `-4` and `4` count as duplicates
- note that you should use `i % 2 != 0` to test odd numbers, since `i % 2` for a negative odd number is `-1`, not `1`
- `summaryStatistics()` gives count, sum, min, average, and max at once

## reduce
- collapses a stream into one value by combining two at a time (`+`, `*`, min, max, concatenation, ...)
- first arg is the **identity**, returned for an empty stream (`0` for sum, `1` for product). Without it, `reduce` returns an `OptionalInt`, which won't convert to `int`
```java
public static int factorial(int n) {
    return IntStream.range(2, n + 1)
        .reduce(1, (a, b) -> a * b);
}

public static boolean isPrime(int n) {  // look for exactly 2 factors: 1 and n
    return IntStream.range(1, n + 1)
        .filter(x -> n % x == 0)    // divisible?
        .count() == 2;
}
```

## Parallelism
- `.parallel()` means "any order is fine," so work is split across cores (summing primes up to 20,000: ~2x faster on 2 cores, ~16x on 16)
- don't use it when order matters: `forEach` prints in a scrambled order
```java
int sum = IntStream.range(1, 20001)    // sum of primes up to 20,000: 21171191
    .parallel()                        // same answer as without it, just faster
    .filter(Java8Demo::isPrime)        // isPrime from above
    .sum();

IntStream.range(1, 11)
    .parallel()
    .forEach(i -> System.out.print(" " + i));  // e.g. 7 3 8 9 6 2 5 1 10 4 (varies per run)
```
- map/filter/reduce parallelize well; Google's **MapReduce** and **Hadoop** apply this across many machines
