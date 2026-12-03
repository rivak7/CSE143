# Comparable Interface & Generic Binary Search Tree (11/20)

The final exam will have a 20-point question which asks us to write a complete class.

Any object `E` where you want to compare two instances must implement `Comparable<E>` such that the class looks like this:
```java
public class E implements Comparable<E> {
    // fields
    // constructor
    // methods
    public int compareTo(E other) {
        if (lessThanCondition) {
            return negativeInt;
        }
        if (equalsToCondition) {
            return 0;
        }
        return positiveInt;
    }
}
```

Example:
```java
public class Angle implements Comparable<Angle> {
    private int degrees;
    private int minutes;

    // constructor, methods

    // version 1 (a class can only have one compareTo; version 2 below is an alternative, not an addition)
    public int compareTo(Angle other) {
        if (degrees == other.degrees) {
            return minutes - other.minutes;
        }
        return degrees - other.degrees;
    }

    // version 2: generally less readable, less extensible, and more prone to integer overflow,
    // so we don't use it:
    public int compareTo(Angle other) {
        return 60 * (degrees - other.degrees) + (minutes - other.minutes);
    }
}
```

Note: subtracting fields (as in the first version) can also overflow for very large or very small values; it's fine for small ranges like degrees and minutes.

Example with generics:
```java
// write extends even though Comparable is an implemented interface;
// Java doesn't distinguish them in generic bounds
public class SearchTree<E extends Comparable<E>> {
    private SearchTreeNode<E> overallRoot;

    public SearchTree() { // do not add <E> in the constructor header, it's implied
        overallRoot = null;
    }

    public void add(E value) {
        overallRoot = add(overallRoot, value);
    }

    private SearchTreeNode<E> add(SearchTreeNode<E> root, E value) {
        if (root == null) {
            root = new SearchTreeNode<E>(value);
        // Because of the E extends Comparable<E> bound, we can call compareTo directly.
        // Without the bound we'd need ((Comparable<E>) value).compareTo(root.data),
        // which is an unchecked, unsafe cast.
        } else if (value.compareTo(root.data) <= 0) {
            root.left = add(root.left, value);
        } else {
            root.right = add(root.right, value);
        }
        return root;
    }

    private static class SearchTreeNode<E> {
        public E data;
        public SearchTreeNode<E> left;
        public SearchTreeNode<E> right;

        public SearchTreeNode(E data) {
            this.data = data;
        }
    }
}
```
