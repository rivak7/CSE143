# Traversing a Linked List (10/14)
Let's say we have a linked list with elements [3, 5, 2]. `list` is defined as the first ListNode in the LinkedList, [3].
```java
ListNode current = list;
while (current != null) { // without this, we will get a NullPointerException
    System.out.println(current.data);
    current = current.next;
}
```
A NullPointerException occurs when you try to dereference `null`.
Notice the condition is not `current.next != null`; the loop would not print the last element.

The above loop is the analogue of the `for (int i = 0; i < arr.length; i++)` traversal we use for arrays.
| Array | Linked list |
|---|---|
| `int i = 0;` | `ListNode current = list;` |
| `i < a.length` | `current != null` |
| `a[i]` | `current.data` |
| `i++;` | `current = current.next;` |

We want to implement:
```java
public class LinkedIntList {
    // fields
    private ListNode front;
    // "any sane implementation would also store the size and the back,
    // but we won't do so for simplicity"
    // these method implementations will be discussed in section
    add(value)
    add(index, value)
    remove(value)
    toString()
    size()
    get(index)
    indexOf(value)
}
```
Let's go back to the LinkedList with values `[3, 5, 2]`. We want to write stutter() which turns the list into `[3, 3, 5, 5, 2, 2]`.

```java
// inside the LinkedIntList class
public void stutter() {
    ListNode current = front;
    while (current != null) {
        current.next = new ListNode(current.data, current.next); // insert a copy right after current
        current = current.next.next;
    }
}
```
Make sure to think about edge cases and confirm that your implementation works!

Now let's append a new node to the end of the LinkedList:
```java
// inside the LinkedIntList class
public void add(int value) {
    ListNode current = front;
    // get to the back of the list
    while (current.next != null) { // NOT current != null!
        current = current.next;
    }
    current.next = new ListNode(value, null);
}
```
There are two ways to change a list:
- change front
- change one of the .next fields

There is an important concept here, **stopping one early**
We don't want current to end as null at the end of the while loop.
So we write:
```java
while (current.next != null)
```

**Think about edge cases!!**

In the above implementation, if front is null, we get a NullPointerException when we call `current.next` in the while loop condition.

So we need to add the condition:
```java
if (front == null) {
    front = new ListNode(value);
} else {
    // do what we did before
}
```
