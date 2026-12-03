# Implementing ArrayIntList (9/30, 10/2)

## Fields and constructors
An object encapsulates **state** (its data, stored in fields) and exposes **behavior** (its methods).
- **Every** field should be `private` unless it is a constant (`final`).
- When a class has multiple constructors, use `this(params)` to call another constructor and avoid redundant code.

```java
public class ArrayIntList {
    private int[] elementData;
    private int size;

    public ArrayIntList() {
        this(100); // call the other constructor
    }

    // pre: capacity >= 0
    public ArrayIntList(int capacity) {
        elementData = new int[capacity];
        size = 0;
    }
```

## Methods
Every significant behavior of a method needs to be documented. For example, the comment for `indexOf` should mention that it returns -1 if the target isn't found.

```java
    // post: returns the index of the first occurrence of target, or -1 if not found
    public int indexOf(int target) {
        for (int i = 0; i < size; i++) {
            if (elementData[i] == target) {
                return i;
            }
        }
        return -1;
    }

    public boolean contains(int value) {
        return indexOf(value) >= 0;
    }

    public void add(int value) {
        elementData[size] = value;
        size++;
    }

    public void add(int idx, int value) {
        for (int i = size; i > idx; i--) {
            elementData[i] = elementData[i - 1];
        }
        elementData[idx] = value;
        size++;
    }

    public void addAll(ArrayIntList other) {
        for (int i = 0; i < other.size(); i++) {
            add(other.elementData[i]);
        }
    }
```
`addAll` reads `other.elementData` directly. This compiles because `private` means private *to the class*, not to the object: one `ArrayIntList` can access the private fields of another `ArrayIntList`.

```java
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        String result = "[" + elementData[0];
        for (int i = 1; i < size; i++) {
            result += ", " + elementData[i];
        }
        result += "]";
        return result;
    }

    public int size() {
        return size;
    }
```

## Contracts: preconditions and postconditions
A method's **contract** is its pre- and postconditions:
- **precondition**: what should be true *before* the method is executed. **Every** precondition of a method needs to be commented.
- **postcondition**: what should be true *after* the method is executed.
- Every exception a method throws must be commented, **including its name**.

```java
    // pre: 0 <= idx < size (throws IndexOutOfBoundsException otherwise)
    // post: returns the value at the given index
    public int get(int idx) {
        if (idx < 0 || idx >= size) {
            throw new IndexOutOfBoundsException("Illegal index: " + idx); // the exception takes a String message
        }
        return elementData[idx];
    }
}
```
Java also has try-catch, but Java style is **LBYL** ("look before you leap": check first, as above) rather than **EAFP** ("easier to ask forgiveness than permission": try it and catch the error), which is the Python style.

## Client code
A **client** is code that uses the class through its public methods:
```java
public class ArrayIntListClient {
    public static void main(String[] args) {
        ArrayIntList list1 = new ArrayIntList();
        list1.add(1);
        list1.add(82);
        list1.add(97);

        System.out.println(list1);          // [1, 82, 97] (println calls toString)
        System.out.println(list1.size());   // 3
    }
}
```
