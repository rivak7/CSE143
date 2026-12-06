# Implementing ArrayIntList: Iterators & Resizing (12/4)

Recall our `ArrayIntList` implementation from earlier this quarter. We are still missing useful methods:
- `set(index, value)`
- `isEmpty()`           (check `size == 0`)
- `clear()`             (set `size = 0`)
- `removeAll(value)`
- `iterator()`

Recall the standard traversal for a list:
```java
for (int i = 0; i < list.size(); i++) {
    // do something with list.get(i)
    ...
}
```

Otherwise, we can use an iterator (note that sets force us to use for-each or an iterator since they're unindexed):
```java
Iterator<Integer> itr = list.iterator();
while (itr.hasNext()) {
    int n = itr.next(); // auto-unboxing
    if (n % 3 == 0) {
        // NOT list.remove(): the next itr.next() call throws ConcurrentModificationException
        // (also, list.remove(n) with an int removes the value at index n, not the value n)
        itr.remove();   // removes the value most recently returned by itr.next()
    }
}
```

So how can we implement an iterator for our ArrayIntList?

```java
public class ArrayIntListIterator implements Iterator<Integer> {
    private int position;                   // the iterator is basically just the for loop traversal
                                            // but in an object form
    private ArrayIntList list;
    private boolean removeOK;

    public ArrayIntListIterator(ArrayIntList list) {
        this.list = list;
        // Java auto-initializes these values, but we will write them explicitly
        removeOK = false;
        position = 0;
    }

    public boolean hasNext() {
        return position < list.size();
    }

    public Integer next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        int result = list.get(position++);
        removeOK = true;
        return result;
    }

    public void remove() {                   // each remove() call must have a next() call before it
        if (!removeOK) {
            throw new IllegalStateException();
        }
        list.remove(position - 1);
        position--;
        removeOK = false;
        // or position--; list.remove(position);
    }
}

public class ArrayIntList {
    ...
    // add modCount field so that ArrayIntListIterator knows when to throw ConcurrentModificationException
    public Iterator<Integer> iterator() {   // this CANNOT be static
        return new ArrayIntListIterator(this);
    }

    public void ensureCapacity(int capacity) {
        if (capacity > elementData.length) {
            int newCapacity = elementData.length * 2 + 1;
            if (capacity > newCapacity) {
                newCapacity = capacity;
            }
            elementData = Arrays.copyOf(elementData, newCapacity);
        }
    }

    public void add(int value) {
        ensureCapacity(size + 1);           // O(1) amortized
        ...
    }
    ...
}
```
