# Stacks and Queues (10/7)

**ADT** (abstract data type): a specification of behavior, which Java represents with interfaces. Examples: list, set, map, stack (LIFO), queue (FIFO).

Stacks and queues are very limited data structures.\
*The midterm has a 25-point question (the highest point value) on stacks and queues.*

## Queue
**`Queue` is an interface.** We use the `LinkedList<E>` implementation, and these methods:
```java
public void add(E value);   // inserts given value at end of the queue
public E remove();          // removes and returns the front of the queue
public boolean isEmpty();
public int size();
public E peek();            // not allowed on the midterm
```

## Stack
**`Stack` is a class, not an interface.** We use the `Stack<E>` class, and these methods:
```java
public void push(E value);  // pushes given value onto top of stack
public E pop();             // removes and returns top of stack
public boolean isEmpty();
public int size();
```

## Using them
```java
import java.util.*;

Queue<String> q = new LinkedList<>();
Stack<String> s = new Stack<>();
for (String str : data) {
    q.add(str);
    s.push(str);
}
String str = q.get(0); // compiler error: get() is in LinkedList but not in the Queue interface
```

## Examples
```java
public class QueueStackExample {
    // use the more general return type Queue<Integer> over LinkedList<Integer>
    public static Queue<Integer> makeQueueOfMultiples(int n, int count) {
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 1; i <= count; i++) {
            queue.add(i * n);
        }
        return queue;
    }

    public static Stack<Integer> makeStackOfMultiples(int n, int count) {
        Stack<Integer> stack = new Stack<>();
        for (int i = count; i >= 1; i--) {
            stack.push(i * n);
        }
        return stack;
    }

    public static void queueToStack(Queue<Integer> q, Stack<Integer> s) {
        while (!q.isEmpty()) {
            s.push(q.remove());
        }
    }

    // this reverses the order of the elements
    public static void stackToQueue(Stack<Integer> s, Queue<Integer> q) {
        while (!s.isEmpty()) {
            q.add(s.pop());
        }
    }
```
`queueToStack` can change the queue and stack it's given because of **reference semantics**:
- Primitive types have **value semantics**: Java passes copies of the values, so a method `swap(int a, int b)` couldn't change the caller's variables.
- For objects, Java passes copies of the *references*, so the method and the caller share the same object, and changes made through either one are visible to both.
- `String`s are objects, but they're immutable, so in practice they behave like values.

### Summing a queue
You aren't allowed to use for-each loops or iterators on queues in this class, since that goes against what a queue is supposed to be:
```java
for (Integer i : q) { // not allowed
    sum += i;
}
```
One option is to copy into a temporary queue and restore the original afterward, but that needs an extra structure:
```java
Queue<Integer> temp = new LinkedList<>();
while (!q.isEmpty()) {
    int value = q.remove();
    sum += value;
    temp.add(value);
}
while (!temp.isEmpty()) { // restore the original queue
    q.add(temp.remove());
}
```
A better approach is to cycle each value from the front to the back, `size()` times, which leaves the queue in its original order:
```java
    public static int sum(Queue<Integer> q) {
        int sum = 0;
        for (int i = 0; i < q.size(); i++) {
            int n = q.remove();
            sum += n;
            q.add(n);
        }
        return sum;
    }
```

### Summing a stack
A stack *must* use an auxiliary structure. Popping everything into a queue leaves the values in reverse order, so restoring the original stack takes three transfers:
```java
    public static int sum(Stack<Integer> s) {
        int sum = 0;
        Queue<Integer> temp = new LinkedList<>();
        while (!s.isEmpty()) {
            int n = s.pop();
            sum += n;
            temp.add(n);
        }
        // restore the original stack
        queueToStack(temp, s);  // stack is now reversed
        stackToQueue(s, temp);  // queue is in original bottom-to-top order
        queueToStack(temp, s);  // stack is back to its original order
        return sum;
    }
}
```
