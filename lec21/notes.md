# Quicksort (11/25)

## Implementation
```java
private static void swap(int[] list, int index1, int index2) {
    int temp = list[index1];
    list[index1] = list[index2];
    list[index2] = temp;
}

public static int partition(int[] list, int low, int high) {
    int spot = low + (int) (Math.random() * (high - low + 1));
    swap(list, low, spot); // move the pivot to the front so the loop can skip it
    int pivot = list[low];

    // use a loop invariant
    // <= pivot | ?? | > pivot
    //          i1  i2
    int index1 = low + 1; // pivot is already in the correct partition (<= pivot)
    int index2 = high;

    while (index1 <= index2) {
        if (list[index1] <= pivot) {
            index1++;
        } else if (list[index2] > pivot) {
            index2--;
        } else {
            swap(list, index1++, index2--); // increment/decrement after swap
        }
    }

    swap(list, low, index2); // put the pivot where it belongs
    return index2;           // index of pivot
}

public static void sort(int[] list, int low, int high) {
    if (low < high) {
        int pivotIndex = partition(list, low, high);
        sort(list, low, pivotIndex - 1); // pivot is already sorted
                                         // using pivotIndex can cause a StackOverflowError
                                         // (e.g., if all values are equal, the range never shrinks)
        sort(list, pivotIndex + 1, high);
    }
}

public static void sort(int[] list) {
    sort(list, 0, list.length - 1);
}
```
