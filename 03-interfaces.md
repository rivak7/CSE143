# Interfaces, Lists, and Sets (10/5)

## Interfaces
- **abstraction**: separating essential properties from unimportant details
- **interface**: a list of behaviors (methods). It's defined as `public interface InterfaceName` with just the public method headers, *all* of which must be implemented by any class that uses the `implements` keyword.

### Style: use the interface type whenever possible
Use the interface for return types, variable declarations, field declarations, and parameters:
```java
IntList list = new ArrayIntList();
List<Integer> list = new ArrayList<>();
```
The only place you need to name the specific class is when you construct an instance of it (interfaces don't have constructors!).

## Traversing a list
Standard traversals are covered in the textbook: arrays and Strings in chapter 7, lists in chapter 10. There are three ways to traverse a list:
- an index-based `for` loop
- a for-each loop: `for (String s : list)`
- an **iterator** (object-based traversal), which has three methods:
  - `hasNext()`: returns a `boolean`, whether there is more data
  - `next()`: returns the next value and moves forward
  - `remove()`: removes the most recent value returned by `next()`. It doesn't work if `next()` hasn't been called yet, and it can't be called twice in a row without a call to `next()` in between.

```java
Iterator<String> itr = list.iterator();
while (itr.hasNext()) {
    String next = itr.next(); // storing the value in a variable is a good idea
    System.out.println(next);
}
```

## Lists and sets
Java has **auto-boxing** and **auto-unboxing**, which convert between primitives and their wrapper classes (`int` <-> `Integer`), so we can add `int`s straight into a `List<Integer>`.
```java
int[] data = {18, 4, 97, 3, 4, 18, 72, 4, 42, 42, -3};
List<Integer> numbers1 = new ArrayList<>();
Set<Integer> numbers2 = new TreeSet<>();
for (int n : data) {
    numbers1.add(n);
    numbers2.add(n);
}

numbers2.remove(42);
```
- A `TreeSet` keeps its values in sorted order, has no duplicates, and has no indexes.
- So `remove` on a set takes a *value*, not an index.
- Other kinds of sets: `HashSet`, `LinkedHashSet`.

### Removing while traversing
To remove the multiples of 3 from the set, we **must** use an iterator: a set has no indexes, and a for-each loop is read-only.
```java
Iterator<Integer> itr2 = numbers2.iterator();
while (itr2.hasNext()) {
    int n = itr2.next();
    if (n % 3 == 0) {
        itr2.remove(); // removes the most recent value returned by next()
    }
}
```
Calling `numbers2.remove(n)` inside the loop instead causes a `ConcurrentModificationException`: you can't change the structure of a collection while an iterator is iterating over it, except through the iterator itself.
