# Intro to Binary Trees (11/16)
## Definition
A **binary tree** is either:
- an empty tree
- a root node with left and right subtrees

A binary tree node (we will call it `IntTreeNode`, to build a mock-up of `TreeSet<Integer>`) implementation will contain the fields:
- `int data`
- `IntTreeNode left`
- `IntTreeNode right`

Naturally, the class `IntTree` (which uses `IntTreeNode` in its implementation) will contain the fields:
- `IntTreeNode overallRoot`
- (a good implementation will also store) `int size`, but we will ignore this for now

A binary tree combines the concepts of linked references and recursive backtracking.

## Traversals
You can traverse a binary tree in three ways depending on when you traverse the root.
The final will have a 6-point question asking for the three different traversals of a binary tree.

Consider the tree:
```
         2
       /   \
      0     3
     /     / \
    7     1   9
   / \   /     \
  6   5 8       4
```

- **Preorder** (root first): 2, 0, 7, 6, 5, 3, 1, 8, 9, 4
- **Inorder** (root in the middle of left and right): 6, 7, 5, 0, 2, 8, 1, 3, 9, 4
- **Postorder** (root last): 6, 5, 7, 0, 8, 1, 4, 9, 3, 2

You can double-check the traversal using a technique called the *sailboat approach* (formally called an *Euler tour*). Think of each edge as a "wall" and sail a boat around the outside of the tree, starting to the left of the root and going counterclockwise (down the left side first). The boat passes each node three times: on its left, underneath it, and on its right. Printing a node on the left pass gives a preorder traversal, underneath gives inorder, and on the right gives postorder.

### Implementing a binary tree traversal
Note: *every* binary tree method written on section, homework, or a test will be implemented using a public-private pair.
There will be two binary tree programming questions on the final:
- a 10-point question on binary tree traversal
- a 20-point question on binary tree rearrangement
```java
public void printPreorder() {
    System.out.print("preorder:"); // no trailing space: each value prints its own leading space
    printPreorder(overallRoot);
    System.out.println();
}

private void printPreorder(IntTreeNode root) {
    if (root != null) {
        System.out.print(" " + root.data);
        printPreorder(root.left);
        printPreorder(root.right);
        // for inorder traversal, put the root printing line in between the two recursive calls,
        // and for postorder traversal, put the root printing line after the two recursive calls.
    }
}
```

### Arithmetic using binary trees
Consider the traversals of (2 + 5) * 8, represented by the tree:
```
      *
     / \
    +   8
   / \
  2   5
```

- preorder: \* + 2 5 8 -- **prefix notation** (Polish notation)
- postorder: 2 5 + 8 \* -- **postfix notation** or **RPN**
- inorder: 2 + 5 \* 8 -- **infix notation**, which is ambiguous without parentheses (reads as 42, not 56)
