# Introduction to Linked Lists (10/12)
There will be a 20-point question on the final on linked lists and it's always the lowest scoring. Prepare well!

> **Tip:** Always draw pictures of your linked lists (boxes for nodes, arrows for references).

## The `ListNode` class
```java
public class ListNode {
    public int data;       // holds the actual int
    public ListNode next;  // holds a reference to another node

    public ListNode() {
        this(0, null);
    }

    public ListNode(int data) {
        this(data, null);
    }

    public ListNode(int data, ListNode next) {
        this.data = data;
        this.next = next;
    }
}
```

## Data vs. references
A primitive variable (`int`, `double`, `boolean`, ...) stores its value directly. An object variable stores a **reference** (an arrow) to an object that lives elsewhere in memory.

```java
ListNode list;          // a reference variable, not pointing anywhere yet
list = new ListNode();  // list now refers to a node with data and next fields
list.data = 3;          // the dot operator dereferences list to reach the node's data
```

- The **dot operator** **dereferences** a reference: it follows the arrow to access the fields or methods of the object it points to.
- Assigning one object variable to another copies the arrow, not the object. After `ListNode p = list;`, both `p` and `list` point to the *same* node:
  - `p.data = 5` changes what `list` sees.
  - `p = p.next` only moves `p`'s arrow and leaves the list unchanged.
- **A `ListNode` variable is not a list.** Variables like `list`, `p`, and `q` are references to a *single* node, the front one. There is no list object; the "list" is just the chain of nodes you can reach by following `next` arrows from that front node. Saying "`p` is `[2, 4]`" is shorthand for "`p` refers to the front of a chain holding 2, then 4." Moving `p` (`p = p.next`) changes which node it refers to, not the nodes themselves.

## Building a list by chaining `.next`
To build the list `[3, 7, 12]` by hand, chain dot operators to reach further down the list:

```java
ListNode list = new ListNode();
list.data = 3;
list.next = new ListNode();       // must create the node before using list.next.data
list.next.data = 7;
list.next.next = new ListNode();
list.next.next.data = 12;
list.next.next.next = null;       // optional: Java sets object fields to null by default
```

```
list
 |
 v
+---+---+    +---+---+    +----+---+
| 3 | --+--> | 7 | --+--> | 12 | / |
+---+---+    +---+---+    +----+---+
data next
```

- A `null` `next` marks the end of the list. We draw it as a slash through the `next` box.
- The constructors let you build the same list in one line: `ListNode list = new ListNode(3, new ListNode(7, new ListNode(12)));`
- In practice you use loops instead of long `.next.next.next` chains.

## Cutting off part of a list
Starting from `[3, 7, 12]`, setting `list.next = null;` leaves the list as just `[3]`:

```
list
 |
 v
+---+---+    +---+---+    +----+---+
| 3 | / |    | 7 | --+--> | 12 | / |     <- nothing refers to these anymore
+---+---+    +---+---+    +----+---+
```

The nodes holding 7 and 12 still exist in memory, but no variable refers to them, so the program can never reach them again.

- **In C/C++:** there is no garbage collector. You free memory yourself (`free` in C, `delete` in C++). If you lose the last reference to memory without freeing it first, that memory stays allocated but can never be used or freed. This is a **memory leak**. Leaks build up while the program runs and can eventually exhaust memory.
- **In Java:** the **garbage collector** finds objects that nothing refers to and frees their memory automatically, so this doesn't cause a leak. Java has no `free` or `delete`, so you can't free an object yourself. `System.gc()` only *suggests* that the JVM run the garbage collector; the JVM decides when (or whether) it actually runs.

### Saving the rest of the list first
If you still need the cut-off nodes, save a reference to them before cutting:

```java
ListNode temp = list.next;  // temp -> [7, 12]
list.next = null;           // list -> [3]
```

Because `temp` still refers to the node holding 7 (which refers to 12), those nodes stay reachable. You can then use them, e.g. reattach them with `list.next = temp;` or move them to another list. In C/C++, this is also how you'd keep a pointer so you can `free`/`delete` the nodes instead of leaking them.

## Removing the front: `list = list.next;`
Starting from `[3, 7, 12]`, `list = list.next;` moves `list`'s arrow to the second node, so the list is now `[7, 12]`. This is how a linked-list queue's `remove()` takes the front element.

```
            list
             |
             v
+---+---+    +---+---+    +----+---+
| 3 | --+--> | 7 | --+--> | 12 | / |
+---+---+    +---+---+    +----+---+
  ^ nothing refers to this node anymore
```

- **What happens to the 3 node:** no variable refers to it, so the garbage collector will eventually free it. Its `next` still points to 7, but that doesn't matter, because nothing can reach the 3 node to follow that arrow. (If another variable, like `ListNode p = list;` from before, still refers to it, it stays alive.)
- **Returning the removed value:** `Queue.remove()` returns the element it removes, so save the data before moving `list`:
  ```java
  int front = list.data;
  list = list.next;
  return front;
  ```
- **Edge cases:**
  - One-element list: `list.next` is `null`, so `list` becomes `null`, i.e. the list is empty.
  - Empty list: `list` is already `null`, so `list.next` throws a `NullPointerException`. Check `list != null` first (`Queue.remove()` throws `NoSuchElementException` in this case).

## Inserting a node in the middle
Starting from `[3, 7, 12]`, insert 4 after the 3 to get `[3, 4, 7, 12]`.

**Step 1:** `ListNode temp = new ListNode(4, list.next);` creates the new node and points it at the 7 node. The list itself hasn't changed yet.

```
list
 |
 v
+---+---+    +---+---+    +----+---+
| 3 | --+--> | 7 | --+--> | 12 | / |
+---+---+    +---+---+    +----+---+
               ^
+---+---+      |
| 4 | --+------+
+---+---+
  ^
  |
 temp
```

**Step 2:** `list.next = temp;` points the 3 node at the new node, linking it into the list.

```
list
 |
 v
+---+---+    +---+---+    +---+---+    +----+---+
| 3 | --+--> | 4 | --+--> | 7 | --+--> | 12 | / |
+---+---+    +---+---+    +---+---+    +----+---+
               ^
               |
              temp
```

**In one line:**
```java
list.next = new ListNode(4, list.next);
```
This works because Java evaluates the right side first: `list.next` is read (still the 7 node) and passed to the constructor before `list.next` is reassigned.

- **Order matters:** connect the new node to the rest of the list *before* changing `list.next`. If you write `list.next = new ListNode(4);` first, the 7 and 12 nodes are cut off and lost (see "Cutting off part of a list").

## Moving a node between lists
**Goal:** move the front of `q` to the end of `p`.

| | `p` | `q` |
|---|---|---|
| Before | `[2, 4]` | `[3, 9]` |
| After | `[2, 4, 3]` | `[9]` |

**Number the places that store a reference.** There are 6: three in each list (the variable itself plus each node's `next`).

```
 (1)          (2)          (3)
  p          +---+---+    +---+---+
  +--------> | 2 | --+--> | 4 | / |
             +---+---+    +---+---+

 (4)          (5)          (6)
  q          +---+---+    +---+---+
  +--------> | 3 | --+--> | 9 | / |
             +---+---+    +---+---+
```

Only references **3**, **4**, and **5** need to change:
- (3) the 4 node's `next`: `null` -> the 3 node
- (4) `q`: the 3 node -> the 9 node
- (5) the 3 node's `next`: the 9 node -> `null`

That means at least 3 lines of code, one per reference.

**Order matters.** Changing (4) or (5) first breaks the only arrow to a node: changing `q` first loses the 3 node, and changing the 3 node's `next` first loses the 9 node. Starting there would need a `temp` variable to hold on to that node. Changing (3) first is safe, because it *adds* a second arrow to the 3 node without removing any:

```java
p.next.next = q;          // (3): 4 -> 3. Now p is [2, 4, 3, 9] and q is still [3, 9]
q = q.next;               // (4): q -> 9
p.next.next.next = null;  // (5): 3 -> null, cutting the 9 off p's list
```

After:

```
  p          +---+---+    +---+---+    +---+---+
  +--------> | 2 | --+--> | 4 | --+--> | 3 | / |
             +---+---+    +---+---+    +---+---+

  q          +---+---+
  +--------> | 9 | / |
             +---+---+
```

No temp variables needed.

> **General strategy:** number the references, figure out which ones change, then pick an order where each change never removes the last arrow to a node you still need.

## Random vs. sequential access
| | Array | Linked list |
|---|---|---|
| Access style | **Random access**: jump directly to any index | **Sequential access**: traverse from the front |
| Access by index | O(1) | O(i), so O(n) worst case |
| Search for a value (unsorted) | O(n) | O(n) |
| Memory layout | **Contiguous**, so resizing is hard | **Non-contiguous**, so resizing is easy |

## Why queues use LinkedList instead of ArrayList
`Queue` is an interface, and `LinkedList` implements it, while `ArrayList` does not:

```java
Queue<Integer> q = new LinkedList<>();
```

A queue adds at the back and removes from the front. A linked list does both in O(1) by updating references, but removing from the front of an ArrayList is O(n) because every remaining element must shift left by one.
