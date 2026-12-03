ADT = Abstract Data Type -> interfaces
list, set, map, stack (LIFO), queue (FIFO)

Stacks and queues are very limited data structures
*The midterm has a 25-point question (highest point value) for stacks and queues*


For `Queue<E>` we are using the `LinkedList<E>` implementation and using:
**Queue is an interface**
```java
public void add (E value);          // inserts given value at end of the queue
public E remove();                  // removes and returns the front of the queue
public boolean isEmpty();
public int size();
public E peek(); // not allowed on the midterm
```

For `Stack<E>` we are using the `Stack<E>` implementation
**Stack is a class, not an interface**
```java
public void push(E value); // push given value onto top of stack
public E pop(); // remove and return top of stack
public boolean isEmpty(); //
public int size();
```


### General implementation
Using
```java
import java.util.*;

Queue<String> q = new LinkedList<>();
Stack<String> s = new Stack<>();
for (String str : data) {
    q.add(str);
    s.push(str);
}
String str = q.get(0); // throws error because the get() method is implemented in LinkedList
                       // but not the Queue interface
```

### More implementation
```java
public class QueueStackExample {
    // use the more general return type Queue<Integer> over LinkedList<Integere>
    public static Queue<Integer> makeQueueofMultiples(int n, int count) {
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
        // Primitive types have value semantics. If you wrote
        // public static void swap(int a, int b) then nothing would happen
        // because Java passes copies of the arguments.
        // For objects, we have reference semantics because we are passing references to the objects, not the objects themselves.
        // However, Strings use value semantics even though they are objects.
        while (!q.isEmpty()) {
            s.push(q.remove());
        }
    }

    public static void StackToQueue(Stack<Integer> s, Queue<Integer> q) {
        // this reverses the order of elements
        while (!s.isEmpty()) {
            q.add(s.pop());
        }
    }

    public static int sum(Queue<Integer> q) {
        int sum = 0;
        // you aren't allowed to use foreach loops or iterators on Queues because Stuart says so (it goes against what a Queue is supposed to be)
        // for (Integer i : q) {
        //     sum += i;
        // }
        // return sum;

        // or (create a copy, but we can do something better):
        // Queue<Integer> temp = new LinkedList<>();
        // while (!q.isEmpty()) {
        //     int value = q.remove();
        //     sum += value;
        //     temp.add(value);
        // }
        // // Restore the original queue
        // while (!temp.isEmpty()) {
        //     q.add(temp.remove());
        // }
        // return sum;

        // or:
        for (int i = 0; i < q.size(); i++) {
            int n = q.remove();
            sum += n;
            q.add(n);
        }
        return sum;
    }

    public static int sum(Stack<Integer> s) {
        int sum = 0;
        // must make an auxiliary structure
        Queue<Integer> temp = new LinkedList<>();
        int oldSize = s.size();
        // or you can run the loop backwards, initializing i = s.size() - 1
        // for (int i = 0; i < oldSize; i++) {
        while (!s.isEmpty()) {
            int n = s.pop();
            sum += n;
            temp.add(n);
        }
        // Restore the original stack
        queueToStack(temp, s);
        stackToQueue(s, temp);
        queueToStack(temp, s);

        return sum;
    }
}
```
