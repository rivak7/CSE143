# More Linked Lists (10/16)
> NOTE: see handout 4 for complete LinkedIntList code

Our LinkedLists have been null-terminated so far (last node.next = null). Many LinkedLists are circular, so the last node points back to another node.

**Question:** how do you figure out if a LinkedList is circular, efficiently?

## Constructors for LinkedIntList
In the simple implementation, we didn't need a constructor since we want ListNode front = null, which the default constructor provided by Java does anyway.

## Problems

**Problem**.

Make a constructor which makes a counting-down LinkedList. For example, `LinkedIntList(10)` would create: `[10, 9, 8, 7, 6, 5, 4, 3, 2, 1]`.

**Solution**.

```java
// the front field starts out as null
public LinkedIntList(int n) {
    for (int i = 1; i <= n; i++) {
        front = new ListNode(i, front);
    }
}
```
Note that it's much easier to insert a node at the front than at the back.

**Problem**.

Insert a new element into a pre-sorted list, maintaining sorted order.

**Solution**.

```java
// pre: list is sorted
// post: adds values so as to preserve sorted order
public void addSorted(int value) {
    ListNode current = front;
    // put your robust test in front of your sensitive test to avoid throwing exceptions
    // edge cases: front is null (robust) OR value must belong at the front of list (sensitive)
    if (front == null || value <= front.data) {     // short-circuit evaluation
        front = new ListNode(value, front);
    } else {
        // edge case: value is greater than all values in the list (avoid NullPointerException)
        while (current.next != null && current.next.data < value) {
            current = current.next;
        }
        current.next = new ListNode(value, current.next);
    }
}
```
*Note: Python has short-circuit evaluation, too.*

Reminder: **consider edge cases!!**

## Inchworm approach to LinkedList traversal
Instead of looking ahead with `current.next`, keep two pointers that move together: `prev` trails one node behind `current`.
```java
// addSorted's else branch, rewritten with the inchworm approach
ListNode prev = front;
ListNode current = front.next;
while (current != null && current.data < value) {
    prev = current;             // back of the inchworm catches up
    current = current.next;     // front of the inchworm moves ahead
}
prev.next = new ListNode(value, current);   // insert between prev and current
```
When the loop ends, the new node belongs between `prev` and `current`. That's true even if `current` is `null` (the value goes at the end).

## Circular LinkedList detection
Set up `curr1` and `curr2` ListNodes to detect a loop. `curr1` moves one node at a time and `curr2` moves two. If the list is null-terminated, `curr2` reaches the end. If it's circular, `curr2` eventually laps `curr1` and they land on the same node.

For example, take a list where the last node points back to the node holding 3:
```
front
  |
  v
+---+    +---+    +---+    +---+    +---+
| 1 |--->| 2 |--->| 3 |--->| 4 |--->| 5 |
+---+    +---+    +---+    +---+    +---+
                    ^                 |
                    |                 |
                    +-----------------+
```

| Step | `curr1` (1 step) | `curr2` (2 steps) |
|---|---|---|
| start | 1 | 1 |
| 1 | 2 | 3 |
| 2 | 3 | 5 |
| 3 | 4 | 4 (5 → 3 → 4) |

After step 3 both pointers are on the node holding 4, so `isCircular()` returns `true`.
```java
public boolean isCircular() {
    ListNode curr1 = front;     // slow: 1 step
    ListNode curr2 = front;     // fast: 2 steps
    while (curr2 != null && curr2.next != null) {
        curr1 = curr1.next;
        curr2 = curr2.next.next;
        if (curr1 == curr2) {   // same node (==), not same data
            return true;
        }
    }
    return false;
}
```
This takes O(n) time and O(1) extra space.
