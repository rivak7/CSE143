# Binary Search Trees (11/18)

## Definition
A binary tree where, for **every** node, all values in its **left subtree** are less than the node's value and all values in its **right subtree** are greater. (If duplicates are allowed, equal values consistently go to one side.) Often used to implement ordered sets/maps, like `TreeSet` and `TreeMap`.

## Implementation
This does NOT work: Java passes a copy of the reference, so assigning to `root` only changes the local parameter, not `overallRoot` or the parent's `left`/`right` field. The tree stays empty.
```java
public void add(int value) {
    add(overallRoot, value);
}

private void add(IntTreeNode root, int value) {
    if (root == null) {
        root = new IntTreeNode(value);
    } else if (value <= root.data) {
        add(root.left, value);
    } else {
        add(root.right, value);
    }
}
```
If this were C++, we could pass a reference to the pointer (`IntTreeNode*& root`) so the function could change which node the caller's variable points to. Since Java passes parameters by a copy of the reference, we simulate this with the `x = change(x)` pattern: the method returns the (possibly new) reference, and the caller stores it back.
```java
private IntTreeNode change(IntTreeNode node, int value) {
    return new IntTreeNode(value); // `node` is ignored here, just to show the idea
}
// usage
IntTreeNode x = new IntTreeNode(7);
x = change(x, 8);
```
so we rewrite:
```java
public void add(int value) {
    overallRoot = add(overallRoot, value);
}

private IntTreeNode add(IntTreeNode root, int value) {
    if (root == null) {
        root = new IntTreeNode(value);
    } else if (value <= root.data) {
        root.left = add(root.left, value);
    } else {
        root.right = add(root.right, value);
    }
    return root;
}
```
