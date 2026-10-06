public class ArrayIntList   {
    // an object encapsulates state and exposes behavior
    // data--fields (state)
    // EVERY field declared should be private UNLESS it is a constant (final)
    private int[] elementData;
    private int size;
    // constructor
    // when using multiple constructors, uses this(params) to reduce redundant code
    public ArrayIntList()   {
        this(100); // call the other constructor
    }

    // precondition: capacity >= 0
    public ArrayIntList(int capacity) {
        elementData = new int[capacity];
        size = 0;
    }

    // methods

    // every significant behavior of a method needs to be documented.
    // mention in post: returns -1 if target not found
    public int indexOf(int target)  {
    for (int i = 0; i < size; i++)  {
        if (elementData[i] == target)  {
            return i;
        }
    }
    return -1;
}
    public boolean contains(int value)  {
        return (indexOf(value) >= 0);
    }


    public void add(int value)  {
        elementData[size] = value;
        size++;
    }

    public void addAll(ArrayIntList other)  {
        for (int i = 0; i < other.size(); i++)  {
            add(other.elementData[i]); // private means private *to the class*
            // since an ArrayIntList is accessing fields from another ArrayIntList, this
            // doesn't throw an error
        }
    }

    public void add(int idx, int value) {
        for (int i = size; i > idx; i--)    {
            elementData[i] = elementData[i-1];
        }
        elementData[idx] = value;
        size++;
    }

    public String toString()    {
        if (size == 0)  {
            return "[]";
        }
        String result = "[" + Integer.toString(elementData[0]);
        for (int i = 1; i < size; i++)    {
            result += (", " + Integer.toString(elementData[i]));
        }
        result += "]";
        return result;
    }

    public int size()   {
       return size;
    }

    // contract (pre and post conditions)
    // pre (what should be true before a method is executed): idx >= 0 and idx < size (throws an IndexOutOfBoundsException otherwise)
    // Each exception must be commented INCLUDING its name
    // post (what should be true after a method is executed): returns the value at the given index
    // EVERY precondition of a method needs to be commented
    public int get(int idx)   {
        if (idx < 0 || idx >= size)   {
            throw new IndexOutOfBoundsException("Illegal index: " + idx); // exception object accepts String parameter
        }
        // try-catch also exists, but Java uses LBYL instead of EAFP (Python uses this)
        return elementData[idx];
    }
}
