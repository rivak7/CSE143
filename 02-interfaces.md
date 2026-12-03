```java
// abstraction: separating essential properties from unimportant details
// interfaces: a list of behaviors (methods)

// define interface as `public interface InterfaceName` with just the public method headers,
// ALL of which must be implemented by subclasses using the implements keyword

// Style issues for interface use:
// Use interfaces whenever possible -- when declaring type of variables, e.g.,
// IntList list = new ArrayIntList();
// List<Integer> list = new ArrayList<>();

// use these for return types, variable declarations, field declarations, and parameters
// the only type where you need to refer to the specific class type is when you create an
// instance of it using a constructor (interfaces don't have constructors!)

// Standard traversals:
// Array, String - chapter 7
// List - chapter 10

// traversals for lists
// index-based for loop traversal
// foreach loop `for (String s : list)`
// iterator (object-based traversal)
//      method hasNext -> boolean: is there more data?
//      method next: returns next value, moves forward
//      method remove: removes the most recent value returned by next
//          (doesn't work when next hasn't been called,
//          cannot be called twice in a row if next isn't called first)


Iterator<String> itr = list.iterator();
while (itr.hasNext())   {
    String next = itr.next(); // not a bad idea to do this
    System.out.println(next);
}
System.out.println();


// more stuff from lecture
int[] data = {18, 4, 97, 3, 4, 18, 72, 4, 42, 42, -3};
// java has auto-boxing and auto-unboxing for wrapper classes <-> primitives
List<Integer> numbers1 = new ArrayList<>(); // STYLE: use the interface whenever possible
Set<Integer> numbers2 = new TreeSet<>(); // TreeSets are sorted and unordered
for (int n : data)  {
    numbers1.add(n);
    numbers2.add(n);
}

numbers2.remove(42); // remove using a specific value, not an index, since sets are unordered
// other types of sets: HashSet, LinkedHashSet

// remove multiples of 3 from set
// must use iterator (cannot use index traversal and foreach loops are read-only)
Iterator<Integer> itr2 = numbers.iterator();
while (itr2.hasNext()) {
    int n = itr2.next();
    if (n % 3 == 0) {
        // BAD: numbers2.remove(n);
        // causes a ConcurrentModificationException
        // you cannot change the structure while the iterator is iterating over it
        // GOOD:
        itr2.remove(); // removes the most recent value returned by next()
    }
}
```
