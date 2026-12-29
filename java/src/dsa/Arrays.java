// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractList from Java so we can use it here.
import java.util.AbstractList;
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made List from Java so we can use it here.
import java.util.List;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made RandomAccess from Java so we can use it here.
import java.util.RandomAccess;
// Borrow the ready-made DoubleStream from Java so we can use it here.
import java.util.stream.DoubleStream;
// Borrow the ready-made IntStream from Java so we can use it here.
import java.util.stream.IntStream;
// Borrow the ready-made LongStream from Java so we can use it here.
import java.util.stream.LongStream;
// Borrow the ready-made Stream from Java so we can use it here.
import java.util.stream.Stream;

// Arrays is a toolbox for arrays (an array is a row of boxes holding values of one kind). "final" means no other class can extend it.
public final class Arrays {
    // Pieces smaller than about this size (16) are sorted with the simple insertion sort, which is quick for tiny lists.
    private static final int INSERTION_THRESHOLD = 16;

    // A private constructor (the object maker) stops anyone creating an Arrays object; we only use its tools directly.
    private Arrays() {
    // End of the method Arrays.
    }

    // Sort the whole int array from smallest to biggest.
    public static void sort(int[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(int[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(int[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (array[middle] < array[low]) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (array[high] < array[low]) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (array[high] < array[middle]) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            int pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (array[left] < pivot) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (pivot < array[right]) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            int current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && current < array[position]) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(int[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(int[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && array[offset + child] < array[offset + child + 1]) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(array[offset + root] < array[offset + child])) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(int[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        int temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(int[] array, int key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(int[] array, int fromIndex, int toIndex, int key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (array[middle] < key) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (key < array[middle]) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Sort the whole long array from smallest to biggest.
    public static void sort(long[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(long[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(long[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (array[middle] < array[low]) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (array[high] < array[low]) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (array[high] < array[middle]) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            long pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (array[left] < pivot) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (pivot < array[right]) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            long current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && current < array[position]) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(long[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(long[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && array[offset + child] < array[offset + child + 1]) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(array[offset + root] < array[offset + child])) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(long[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        long temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(long[] array, long key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(long[] array, int fromIndex, int toIndex, long key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (array[middle] < key) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (key < array[middle]) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Sort the whole short array from smallest to biggest.
    public static void sort(short[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(short[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(short[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (array[middle] < array[low]) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (array[high] < array[low]) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (array[high] < array[middle]) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            short pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (array[left] < pivot) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (pivot < array[right]) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            short current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && current < array[position]) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(short[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(short[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && array[offset + child] < array[offset + child + 1]) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(array[offset + root] < array[offset + child])) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(short[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        short temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(short[] array, short key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(short[] array, int fromIndex, int toIndex, short key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (array[middle] < key) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (key < array[middle]) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Sort the whole char array from smallest to biggest.
    public static void sort(char[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(char[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(char[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (array[middle] < array[low]) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (array[high] < array[low]) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (array[high] < array[middle]) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            char pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (array[left] < pivot) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (pivot < array[right]) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            char current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && current < array[position]) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(char[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(char[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && array[offset + child] < array[offset + child + 1]) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(array[offset + root] < array[offset + child])) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(char[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        char temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(char[] array, char key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(char[] array, int fromIndex, int toIndex, char key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (array[middle] < key) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (key < array[middle]) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Sort the whole byte array from smallest to biggest.
    public static void sort(byte[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(byte[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(byte[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (array[middle] < array[low]) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (array[high] < array[low]) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (array[high] < array[middle]) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            byte pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (array[left] < pivot) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (pivot < array[right]) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            byte current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && current < array[position]) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(byte[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(byte[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && array[offset + child] < array[offset + child + 1]) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(array[offset + root] < array[offset + child])) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(byte[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        byte temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(byte[] array, byte key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(byte[] array, int fromIndex, int toIndex, byte key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (array[middle] < key) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (key < array[middle]) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Sort the whole float array from smallest to biggest.
    public static void sort(float[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(float[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(float[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (Float.compare(array[middle], array[low]) < 0) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (Float.compare(array[high], array[low]) < 0) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (Float.compare(array[high], array[middle]) < 0) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            float pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (Float.compare(array[left], pivot) < 0) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (Float.compare(pivot, array[right]) < 0) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            float current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && Float.compare(current, array[position]) < 0) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(float[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(float[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && Float.compare(array[offset + child], array[offset + child + 1]) < 0) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(Float.compare(array[offset + root], array[offset + child]) < 0)) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(float[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        float temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(float[] array, float key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(float[] array, int fromIndex, int toIndex, float key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (Float.compare(array[middle], key) < 0) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (Float.compare(key, array[middle]) < 0) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Sort the whole double array from smallest to biggest.
    public static void sort(double[] array) {
        // Ask the range version to sort from box 0 up to the end.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only the boxes from fromIndex up to, but not including, toIndex.
    public static void sort(double[] array, int fromIndex, int toIndex) {
        // First make sure the chosen range really fits inside the array.
        checkRange(fromIndex, toIndex, array.length);
        // Start introsort (quick sort with a backup plan); the last number limits how deep it may split, about 2 times log2 of the size.
        introSort(array, fromIndex, toIndex - 1, 2 * (32 - Integer.numberOfLeadingZeros(toIndex - fromIndex)));
    // End of the method sort.
    }

    // The main sorting method: sorts boxes low to high, and depth says how many more splits are allowed.
    private static void introSort(double[] array, int low, int high, int depth) {
        // Keep going (a loop repeats) while this piece is still big.
        while (high - low >= INSERTION_THRESHOLD) {
            // If we have used up all allowed splits (then subtract 1 from depth), quick sort is doing badly.
            if (depth-- == 0) {
                // So switch to heap sort, which is never badly slow.
                heapSort(array, low, high);
                // This piece is now sorted, so stop here.
                return;
            // End of the if block.
            }
            // Find the middle position; >>> 1 halves the sum and stays correct even if the sum overflows.
            int middle = (low + high) >>> 1;
            // Is the middle value smaller than the first one?
            if (Double.compare(array[middle], array[low]) < 0) {
                // Then swap them so they are in order.
                swap(array, middle, low);
            // End of the if block.
            }
            // Is the last value smaller than the first one?
            if (Double.compare(array[high], array[low]) < 0) {
                // Then swap them.
                swap(array, high, low);
            // End of the if block.
            }
            // Is the last value smaller than the middle one?
            if (Double.compare(array[high], array[middle]) < 0) {
                // Then swap them, so first, middle and last are now in order.
                swap(array, high, middle);
            // End of the if block.
            }
            // Pick the middle value as the pivot: the value we compare everything against.
            double pivot = array[middle];
            // "left" is a finger that starts at the beginning of the piece.
            int left = low;
            // "right" is a finger that starts at the end of the piece.
            int right = high;
            // Keep going until the two fingers cross each other.
            while (left <= right) {
                // While the left value is smaller than the pivot, it is already on the correct side.
                while (Double.compare(array[left], pivot) < 0) {
                    // So move the left finger one step right.
                    left++;
                // End of the loop.
                }
                // While the right value is bigger than the pivot, it is already on the correct side.
                while (Double.compare(pivot, array[right]) < 0) {
                    // So move the right finger one step left.
                    right--;
                // End of the loop.
                }
                // If the fingers have not crossed, we found two values on wrong sides.
                if (left <= right) {
                    // Swap them, then move both fingers one step inward.
                    swap(array, left++, right--);
                // End of the if block.
                }
            // End of the loop.
            }
            // Check which of the two parts is smaller.
            if (right - low < high - left) {
                // Sort the smaller left part by calling this same method again (recursion).
                introSort(array, low, right, depth);
                // Then let the loop carry on with the bigger right part.
                low = left;
            // Otherwise the right part is the smaller one.
            } else {
                // Sort the smaller right part by recursion.
                introSort(array, left, high, depth);
                // Then let the loop carry on with the left part; this keeps the chain of calls short.
                high = right;
            // End of the else block.
            }
        // End of the loop.
        }
        // Now finish the small piece with insertion sort, taking one value at a time.
        for (int i = low + 1; i <= high; i++) {
            // Remember the value we want to put in its right place.
            double current = array[i];
            // Look at the box just before it.
            int position = i - 1;
            // While that box holds a bigger value (and we are still inside the piece)...
            while (position >= low && Double.compare(current, array[position]) < 0) {
                // ...slide the bigger value one box to the right.
                array[position + 1] = array[position];
                // Move one more step left.
                position--;
            // End of the loop.
            }
            // Drop the remembered value into the gap.
            array[position + 1] = current;
        // End of the loop.
        }
    // End of the method introSort.
    }

    // Heap sort: a slower but very dependable way to sort the piece from low to high.
    private static void heapSort(double[] array, int low, int high) {
        // Count how many boxes are in this piece.
        int length = high - low + 1;
        // Build a heap (a family tree where each parent is at least as big as its children), starting from the last parent.
        for (int root = length / 2 - 1; root >= 0; root--) {
            // Push this parent down until the tree below it is in order.
            siftDown(array, low, root, length);
        // End of the loop.
        }
        // Now take the biggest values out one by one; "end" is the last unsorted spot.
        for (int end = length - 1; end > 0; end--) {
            // The top of the heap is the biggest, so swap it to the end.
            swap(array, low, low + end);
            // Repair the heap in the part that is still unsorted.
            siftDown(array, low, 0, end);
        // End of the loop.
        }
    // End of the method heapSort.
    }

    // Move a value down the heap until both its children are not bigger than it; offset is where the heap starts.
    private static void siftDown(double[] array, int offset, int root, int length) {
        // Repeat while this spot has at least one child (child numbers are 2*root+1 and 2*root+2).
        while (2 * root + 1 < length) {
            // Start with the left child.
            int child = 2 * root + 1;
            // If there is a right child and it is bigger than the left one...
            if (child + 1 < length && Double.compare(array[offset + child], array[offset + child + 1]) < 0) {
                // ...pick the right child instead.
                child++;
            // End of the if block.
            }
            // If the parent is not smaller than the biggest child, everything is in order.
            if (!(Double.compare(array[offset + root], array[offset + child]) < 0)) {
                // So we are done.
                return;
            // End of the if block.
            }
            // Otherwise swap the parent with the bigger child.
            swap(array, offset + root, offset + child);
            // Follow the value down and check again from its new spot.
            root = child;
        // End of the loop.
        }
    // End of the method siftDown.
    }

    // Swap (exchange) the values in two boxes.
    private static void swap(double[] array, int first, int second) {
        // Keep a copy of the first value so it is not lost.
        double temporary = array[first];
        // Copy the second value into the first box.
        array[first] = array[second];
        // Put the saved first value into the second box.
        array[second] = temporary;
    // End of the method swap.
    }

    // Binary search: find "key" in an array that is already sorted.
    public static int binarySearch(double[] array, double key) {
        // Search the whole array using the range version.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Binary search only between fromIndex and toIndex.
    public static int binarySearch(double[] array, int fromIndex, int toIndex, double key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is still somewhere to look.
        while (low <= high) {
            // Look at the box in the middle.
            int middle = (low + high) >>> 1;
            // If the middle value is smaller than the key...
            if (Double.compare(array[middle], key) < 0) {
                // ...the key can only be to the right.
                low = middle + 1;
            // Else, if the key is smaller than the middle value...
            } else if (Double.compare(key, array[middle]) < 0) {
                // ...the key can only be to the left.
                high = middle - 1;
            // Otherwise they are equal.
            } else {
                // Found it, so give back its position.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back a negative number that tells where the key would fit, as -(spot + 1).
        return -(low + 1);
    // End of the method binarySearch.
    }

    // Put the same value into every box of a int array.
    public static void fill(int[] array, int value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(int[] array, int fromIndex, int toIndex, int value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two int arrays hold the same values in the same order.
    public static boolean equals(int[] first, int[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (first[i] != second[i]) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(int[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (int element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Integer.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(int[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (int element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a long array.
    public static void fill(long[] array, long value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(long[] array, int fromIndex, int toIndex, long value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two long arrays hold the same values in the same order.
    public static boolean equals(long[] first, long[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (first[i] != second[i]) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(long[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (long element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Long.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(long[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (long element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a short array.
    public static void fill(short[] array, short value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(short[] array, int fromIndex, int toIndex, short value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two short arrays hold the same values in the same order.
    public static boolean equals(short[] first, short[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (first[i] != second[i]) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(short[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (short element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Short.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(short[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (short element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a char array.
    public static void fill(char[] array, char value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(char[] array, int fromIndex, int toIndex, char value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two char arrays hold the same values in the same order.
    public static boolean equals(char[] first, char[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (first[i] != second[i]) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(char[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (char element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Character.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(char[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (char element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a byte array.
    public static void fill(byte[] array, byte value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(byte[] array, int fromIndex, int toIndex, byte value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two byte arrays hold the same values in the same order.
    public static boolean equals(byte[] first, byte[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (first[i] != second[i]) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(byte[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (byte element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Byte.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(byte[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (byte element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a float array.
    public static void fill(float[] array, float value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(float[] array, int fromIndex, int toIndex, float value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two float arrays hold the same values in the same order.
    public static boolean equals(float[] first, float[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (Float.floatToIntBits(first[i]) != Float.floatToIntBits(second[i])) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(float[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (float element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Float.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(float[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (float element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a double array.
    public static void fill(double[] array, double value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(double[] array, int fromIndex, int toIndex, double value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two double arrays hold the same values in the same order.
    public static boolean equals(double[] first, double[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (Double.doubleToLongBits(first[i]) != Double.doubleToLongBits(second[i])) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(double[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (double element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Double.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(double[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (double element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a boolean array.
    public static void fill(boolean[] array, boolean value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(boolean[] array, int fromIndex, int toIndex, boolean value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two boolean arrays hold the same values in the same order.
    public static boolean equals(boolean[] first, boolean[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (first[i] != second[i]) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(boolean[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (boolean element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Boolean.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(boolean[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (boolean element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Put the same value into every box of a Object array.
    public static void fill(Object[] array, Object value) {
        // Use the range version for the whole array.
        fill(array, 0, array.length, value);
    // End of the method fill.
    }

    // Put the value into boxes fromIndex up to, not including, toIndex.
    public static void fill(Object[] array, int fromIndex, int toIndex, Object value) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Visit each box in the range.
        for (int i = fromIndex; i < toIndex; i++) {
            // Store the value in this box.
            array[i] = value;
        // End of the loop.
        }
    // End of the method fill.
    }

    // Check whether two Object arrays hold the same values in the same order.
    public static boolean equals(Object[] first, Object[] second) {
        // If both names point to the very same array...
        if (first == second) {
            // ...they are obviously equal.
            return true;
        // End of the if block.
        }
        // If one is missing (null means nothing) or their sizes differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they cannot be equal.
            return false;
        // End of the if block.
        }
        // Compare the boxes one by one.
        for (int i = 0; i < first.length; i++) {
            // If any pair is different...
            if (!Objects.equals(first[i], second[i])) {
                // ...the arrays are not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched, so they are equal.
        return true;
    // End of the method equals.
    }

    // Make a hash code: one number that sums up the array's contents, used by hash tables.
    public static int hashCode(Object[] array) {
        // A missing array...
        if (array == null) {
            // ...gets the hash 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every value in the array.
        for (Object element : array) {
            // Mix this value's hash into the total; multiplying by 31 makes the order matter.
            hash = 31 * hash + Objects.hashCode(element);
        // End of the loop.
        }
        // Give back the final number.
        return hash;
    // End of the method hashCode.
    }

    // Turn the array into readable text like [1, 2, 3].
    public static String toString(Object[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back the word "null".
            return "null";
        // End of the if block.
        }
        // A StringJoiner glues pieces together with ", " between and [ ] around them.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "[", "]");
        // Visit every value.
        for (Object element : array) {
            // Add this value as text.
            joiner.add(String.valueOf(element));
        // End of the loop.
        }
        // Give back the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Make a new int array of newLength boxes holding a copy of the original.
    public static int[] copyOf(int[] original, int newLength) {
        // Create the new empty array.
        int[] copy = new int[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static int[] copyOfRange(int[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        int[] copy = new int[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new long array of newLength boxes holding a copy of the original.
    public static long[] copyOf(long[] original, int newLength) {
        // Create the new empty array.
        long[] copy = new long[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static long[] copyOfRange(long[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        long[] copy = new long[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new short array of newLength boxes holding a copy of the original.
    public static short[] copyOf(short[] original, int newLength) {
        // Create the new empty array.
        short[] copy = new short[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static short[] copyOfRange(short[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        short[] copy = new short[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new char array of newLength boxes holding a copy of the original.
    public static char[] copyOf(char[] original, int newLength) {
        // Create the new empty array.
        char[] copy = new char[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static char[] copyOfRange(char[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        char[] copy = new char[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new byte array of newLength boxes holding a copy of the original.
    public static byte[] copyOf(byte[] original, int newLength) {
        // Create the new empty array.
        byte[] copy = new byte[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static byte[] copyOfRange(byte[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        byte[] copy = new byte[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new float array of newLength boxes holding a copy of the original.
    public static float[] copyOf(float[] original, int newLength) {
        // Create the new empty array.
        float[] copy = new float[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static float[] copyOfRange(float[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        float[] copy = new float[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new double array of newLength boxes holding a copy of the original.
    public static double[] copyOf(double[] original, int newLength) {
        // Create the new empty array.
        double[] copy = new double[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static double[] copyOfRange(double[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        double[] copy = new double[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Make a new boolean array of newLength boxes holding a copy of the original.
    public static boolean[] copyOf(boolean[] original, int newLength) {
        // Create the new empty array.
        boolean[] copy = new boolean[newLength];
        // Copy as many values as fit; any extra new boxes keep their default value.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the copy.
        return copy;
    // End of the method copyOf.
    }

    // Copy just the part from "from" up to, not including, "to".
    public static boolean[] copyOfRange(boolean[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Create an array the size of that part (it may go past the original's end).
        boolean[] copy = new boolean[to - from];
        // Copy the values that really exist; boxes past the end keep their default value.
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // This label tells Java to stay quiet about a type conversion it cannot check.
    @SuppressWarnings("unchecked")
    // Copy an array of any object type; T is a generic (a stand-in for the real type).
    public static <T> T[] copyOf(T[] original, int newLength) {
        // Use the helper below, keeping the same kind of array as the original.
        return (T[]) copyOf(original, newLength, original.getClass());
    // End of the method copyOf.
    }

    // Again, hide the warning about an unchecked type conversion.
    @SuppressWarnings("unchecked")
    // Copy into a new array of a chosen type, with newLength boxes.
    public static <T, U> T[] copyOf(U[] original, int newLength, Class<? extends T[]> newType) {
        // Ask Java to build an empty array of the wanted element type while the program runs.
        T[] copy = (T[]) java.lang.reflect.Array.newInstance(newType.getComponentType(), newLength);
        // Copy as many values as fit.
        System.arraycopy(original, 0, copy, 0, Math.min(original.length, newLength));
        // Give back the new array.
        return copy;
    // End of the method copyOf.
    }

    // Hide the unchecked conversion warning.
    @SuppressWarnings("unchecked")
    // Copy part of an array of objects, from "from" up to, not including, "to".
    public static <T> T[] copyOfRange(T[] original, int from, int to) {
        // Make sure from and to make sense.
        checkCopyRange(from, to, original.length);
        // Build a new array of the same element type, the size of the part.
        T[] copy = (T[]) java.lang.reflect.Array.newInstance(original.getClass().getComponentType(), to - from);
        // Copy the values that exist; boxes past the original's end stay empty (null).
        System.arraycopy(original, from, copy, 0, Math.min(original.length - from, to - from));
        // Give back the copy.
        return copy;
    // End of the method copyOfRange.
    }

    // Sort objects in their natural order (for example numbers by size, words by the alphabet).
    public static void sort(Object[] array) {
        // Sort the whole array.
        sort(array, 0, array.length);
    // End of the method sort.
    }

    // Sort only boxes fromIndex up to, not including, toIndex.
    public static void sort(Object[] array, int fromIndex, int toIndex) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Merge sort, using a clone (a copy) as helper space and each item's own compareTo.
        mergeSort(array.clone(), array, fromIndex, toIndex, Arrays::compareNatural);
    // End of the method sort.
    }

    // Sort using your own rule, given by a comparator (a judge that says which item comes first).
    public static <T> void sort(T[] array, Comparator<? super T> comparator) {
        // Sort the whole array with that rule.
        sort(array, 0, array.length, comparator);
    // End of the method sort.
    }

    // Sort a range using your own rule.
    public static <T> void sort(T[] array, int fromIndex, int toIndex, Comparator<? super T> comparator) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // If no rule was given (null)...
        if (comparator == null) {
            // ...sort in the natural order instead.
            sort((Object[]) array, fromIndex, toIndex);
            // We are done.
            return;
        // End of the if block.
        }
        // Otherwise merge sort with your rule, using a copy as helper space.
        mergeSort(array.clone(), array, fromIndex, toIndex, comparator);
    // End of the method sort.
    }

    // Merge sort: sort two halves, then merge them; the result goes into destination.
    private static <T> void mergeSort(T[] source, T[] destination, int from, int to, Comparator<? super T> comparator) {
        // If the piece is small...
        if (to - from < INSERTION_THRESHOLD) {
            // ...use insertion sort: take items one by one.
            for (int i = from + 1; i < to; i++) {
                // Remember the item we are placing.
                T current = destination[i];
                // Start with its left neighbour.
                int position = i - 1;
                // While the neighbour should come after our item...
                while (position >= from && comparator.compare(destination[position], current) > 0) {
                    // ...shift the neighbour one box right.
                    destination[position + 1] = destination[position];
                    // Move one step left.
                    position--;
                // End of the loop.
                }
                // Put our item into the gap.
                destination[position + 1] = current;
            // End of the loop.
            }
            // The small piece is sorted.
            return;
        // End of the if block.
        }
        // Find the middle of the piece.
        int middle = (from + to) >>> 1;
        // Sort the left half into source (the two arrays swap jobs to avoid extra copying).
        mergeSort(destination, source, from, middle, comparator);
        // Sort the right half into source too.
        mergeSort(destination, source, middle, to, comparator);
        // "left" points at the next item of the left half.
        int left = from;
        // "right" points at the next item of the right half.
        int right = middle;
        // Fill destination one box at a time.
        for (int i = from; i < to; i++) {
            // Take from the left if the right half is used up, or the left item is smaller or equal (so equal items keep their order).
            if (right >= to || left < middle && comparator.compare(source[left], source[right]) <= 0) {
                // Copy the left item and move that pointer on.
                destination[i] = source[left++];
            // Otherwise the right item goes first.
            } else {
                // Copy the right item and move that pointer on.
                destination[i] = source[right++];
            // End of the else block.
            }
        // End of the loop.
        }
    // End of the method mergeSort.
    }

    // Find key in a sorted array of objects.
    public static int binarySearch(Object[] array, Object key) {
        // Search the whole array.
        return binarySearch(array, 0, array.length, key);
    // End of the method binarySearch.
    }

    // Search only a range of the array.
    public static int binarySearch(Object[] array, int fromIndex, int toIndex, Object key) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // Run the search using the items' natural order.
        return search(array, fromIndex, toIndex, key, Arrays::compareNatural);
    // End of the method binarySearch.
    }

    // Find key in an array sorted by your own rule.
    public static <T> int binarySearch(T[] array, T key, Comparator<? super T> comparator) {
        // Search the whole array.
        return binarySearch(array, 0, array.length, key, comparator);
    // End of the method binarySearch.
    }

    // Search a range using your own rule.
    public static <T> int binarySearch(T[] array, int fromIndex, int toIndex, T key, Comparator<? super T> comparator) {
        // Make sure the range is allowed.
        checkRange(fromIndex, toIndex, array.length);
        // If no rule was given...
        if (comparator == null) {
            // ...use the natural-order search.
            return binarySearch((Object[]) array, fromIndex, toIndex, key);
        // End of the if block.
        }
        // Otherwise search with your rule.
        return search(array, fromIndex, toIndex, key, comparator);
    // End of the method binarySearch.
    }

    // The shared binary search: keep cutting the search area in half.
    private static <T> int search(T[] array, int fromIndex, int toIndex, T key, Comparator<? super T> comparator) {
        // "low" is the first place the key could be.
        int low = fromIndex;
        // "high" is the last place the key could be.
        int high = toIndex - 1;
        // Keep looking while there is somewhere left to look.
        while (low <= high) {
            // Pick the middle position.
            int middle = (low + high) >>> 1;
            // Ask the rule: is the middle item before (negative), after (positive) or equal (0) to the key?
            int comparison = comparator.compare(array[middle], key);
            // If the middle item is before the key...
            if (comparison < 0) {
                // ...search the right half.
                low = middle + 1;
            // If the middle item is after the key...
            } else if (comparison > 0) {
                // ...search the left half.
                high = middle - 1;
            // Otherwise it is a match.
            } else {
                // Give back where we found it.
                return middle;
            // End of the else block.
            }
        // End of the loop.
        }
        // Not found: give back -(spot where it would go + 1).
        return -(low + 1);
    // End of the method search.
    }

    // Hide the warning about converting to Comparable.
    @SuppressWarnings("unchecked")
    // Compare two objects using their own natural order.
    private static int compareNatural(Object first, Object second) {
        // Treat the first as Comparable (able to compare itself) and ask how it ranks against the second.
        return ((Comparable<Object>) first).compareTo(second);
    // End of the method compareNatural.
    }

    // This label promises Java that taking a flexible number of generic values here is safe.
    @SafeVarargs
    // View the given array as a List; T... means you can pass any number of values.
    public static <T> List<T> asList(T... array) {
        // Wrap the array, without copying it, so changes show in both.
        return new ArrayView<>(array);
    // End of the method asList.
    }

    // Check if two arrays are equal, also looking inside arrays stored within them.
    public static boolean deepEquals(Object[] first, Object[] second) {
        // If both are the same array...
        if (first == second) {
            // ...they are equal.
            return true;
        // End of the if block.
        }
        // If one is missing or the lengths differ...
        if (first == null || second == null || first.length != second.length) {
            // ...they are not equal.
            return false;
        // End of the if block.
        }
        // Compare item by item.
        for (int i = 0; i < first.length; i++) {
            // deepEquals also looks inside nested arrays (arrays inside arrays).
            if (!Objects.deepEquals(first[i], second[i])) {
                // One difference is enough to say no.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Everything matched.
        return true;
    // End of the method deepEquals.
    }

    // Make a hash code that also includes what is inside nested arrays.
    public static int deepHashCode(Object[] array) {
        // A missing array...
        if (array == null) {
            // ...gets 0.
            return 0;
        // End of the if block.
        }
        // Start the running number at 1.
        int hash = 1;
        // Visit every item.
        for (Object element : array) {
            // This will hold the hash of the current item.
            int elementHash;
            // If the item is itself an array of objects...
            if (element instanceof Object[] nested) {
                // ...work out its hash the same deep way (recursion: a method calling itself).
                elementHash = deepHashCode(nested);
            // If it is an int array...
            } else if (element instanceof int[] nested) {
                // ...hash its numbers.
                elementHash = hashCode(nested);
            // If it is a long array...
            } else if (element instanceof long[] nested) {
                // ...hash its numbers.
                elementHash = hashCode(nested);
            // If it is a short array...
            } else if (element instanceof short[] nested) {
                // ...hash its numbers.
                elementHash = hashCode(nested);
            // If it is a char (letter) array...
            } else if (element instanceof char[] nested) {
                // ...hash its letters.
                elementHash = hashCode(nested);
            // If it is a byte array...
            } else if (element instanceof byte[] nested) {
                // ...hash its numbers.
                elementHash = hashCode(nested);
            // If it is a float (decimal number) array...
            } else if (element instanceof float[] nested) {
                // ...hash its numbers.
                elementHash = hashCode(nested);
            // If it is a double (more precise decimal) array...
            } else if (element instanceof double[] nested) {
                // ...hash its numbers.
                elementHash = hashCode(nested);
            // If it is a boolean (true/false) array...
            } else if (element instanceof boolean[] nested) {
                // ...hash its values.
                elementHash = hashCode(nested);
            // Otherwise it is an ordinary object.
            } else {
                // Use the object's own hash (0 if it is null).
                elementHash = Objects.hashCode(element);
            // End of the else block.
            }
            // Mix it into the total; times 31 makes order matter.
            hash = 31 * hash + elementHash;
        // End of the loop.
        }
        // Give back the final hash.
        return hash;
    // End of the method deepHashCode.
    }

    // Turn an array, including arrays inside it, into readable text.
    public static String deepToString(Object[] array) {
        // If there is no array...
        if (array == null) {
            // ...give back "null".
            return "null";
        // End of the if block.
        }
        // A StringBuilder is a text notepad we can keep adding to.
        java.lang.StringBuilder result = new java.lang.StringBuilder();
        // Write the text, remembering which arrays we are inside (compared by identity, the exact same object).
        appendDeep(array, result, java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()));
        // Give back the finished text.
        return result.toString();
    // End of the method deepToString.
    }

    // Helper that writes one array into the notepad.
    private static void appendDeep(Object[] array, java.lang.StringBuilder result, java.util.Set<Object[]> visiting) {
        // Note that we are now inside this array.
        visiting.add(array);
        // Write the opening bracket.
        result.append('[');
        // Go through every item.
        for (int i = 0; i < array.length; i++) {
            // Before every item except the first...
            if (i > 0) {
                // ...write a comma and a space.
                result.append(", ");
            // End of the if block.
            }
            // Take the current item.
            Object element = array[i];
            // If it is another array of objects...
            if (element instanceof Object[] nested) {
                // ...and we are already inside it (the array contains itself)...
                if (visiting.contains(nested)) {
                    // ...write [...] so we do not go round forever.
                    result.append("[...]");
                // Otherwise it is safe to go in.
                } else {
                    // Write that inner array the same way.
                    appendDeep(nested, result, visiting);
                // End of the else block.
                }
            // If it is an int array...
            } else if (element instanceof int[] nested) {
                // ...write its numbers.
                result.append(toString(nested));
            // If it is a long array...
            } else if (element instanceof long[] nested) {
                // ...write its numbers.
                result.append(toString(nested));
            // If it is a short array...
            } else if (element instanceof short[] nested) {
                // ...write its numbers.
                result.append(toString(nested));
            // If it is a char array...
            } else if (element instanceof char[] nested) {
                // ...write its letters.
                result.append(toString(nested));
            // If it is a byte array...
            } else if (element instanceof byte[] nested) {
                // ...write its numbers.
                result.append(toString(nested));
            // If it is a float array...
            } else if (element instanceof float[] nested) {
                // ...write its numbers.
                result.append(toString(nested));
            // If it is a double array...
            } else if (element instanceof double[] nested) {
                // ...write its numbers.
                result.append(toString(nested));
            // If it is a boolean array...
            } else if (element instanceof boolean[] nested) {
                // ...write its true/false values.
                result.append(toString(nested));
            // Otherwise it is an ordinary item.
            } else {
                // Write it as text.
                result.append(element);
            // End of the else block.
            }
        // End of the loop.
        }
        // Write the closing bracket.
        result.append(']');
        // We have left this array, so forget it.
        visiting.remove(array);
    // End of the method appendDeep.
    }

    // Make a stream (a conveyor belt of values you can process one by one) from an int array.
    public static IntStream stream(int[] array) {
        // Count through the positions and turn each into the value stored there.
        return IntStream.range(0, array.length).map(i -> array[i]);
    // End of the method stream.
    }

    // Make a stream from a long array.
    public static LongStream stream(long[] array) {
        // Count through the positions and pick each long value.
        return IntStream.range(0, array.length).mapToLong(i -> array[i]);
    // End of the method stream.
    }

    // Make a stream from a double array.
    public static DoubleStream stream(double[] array) {
        // Count through the positions and pick each double value.
        return IntStream.range(0, array.length).mapToDouble(i -> array[i]);
    // End of the method stream.
    }

    // Make a stream from an array of objects.
    public static <T> Stream<T> stream(T[] array) {
        // Count through the positions and pick each object.
        return IntStream.range(0, array.length).mapToObj(i -> array[i]);
    // End of the method stream.
    }

    // Helper that checks a from/to range is allowed.
    private static void checkRange(int from, int to, int length) {
        // If the start is after the end...
        if (from > to) {
            // ...stop with an error (throw means report a problem loudly).
            throw new IllegalArgumentException(from + " > " + to);
        // End of the if block.
        }
        // If the range goes outside the array...
        if (from < 0 || to > length) {
            // ...stop with an "out of bounds" error.
            throw new ArrayIndexOutOfBoundsException("Range: " + from + ", " + to + ", length: " + length);
        // End of the if block.
        }
    // End of the method checkRange.
    }

    // Range check for copyOfRange, where "to" is allowed to go past the end.
    private static void checkCopyRange(int from, int to, int length) {
        // The start must be inside the array, or exactly at its end.
        if (from < 0 || from > length) {
            // If not, stop with an error.
            throw new ArrayIndexOutOfBoundsException("from: " + from + ", length: " + length);
        // End of the if block.
        }
        // If the start is after the end...
        if (from > to) {
            // ...stop with an error.
            throw new IllegalArgumentException(from + " > " + to);
        // End of the if block.
        }
    // End of the method checkCopyRange.
    }

    // A small class that makes an array look like a List; Serializable means it can be saved as bytes.
    private static final class ArrayView<E> extends AbstractList<E> implements RandomAccess, Serializable {
        // A version number used when saving and loading this object.
        private static final long serialVersionUID = 1L;
        // The real array being shown as a list.
        private final E[] array;

        // Constructor: remember which array to show.
        private ArrayView(E[] array) {
            // Refuse a missing (null) array, otherwise keep it.
            this.array = Objects.requireNonNull(array);
        // End of the method ArrayView.
        }

        // This label says we are replacing a method that the parent class defines.
        @Override
        // How many items are in the list.
        public int size() {
            // It is just the array length.
            return array.length;
        // End of the method size.
        }

        // Replacing a parent method.
        @Override
        // Get the item at a position.
        public E get(int index) {
            // Read it straight from the array.
            return array[index];
        // End of the method get.
        }

        // Replacing a parent method.
        @Override
        // Change the item at a position.
        public E set(int index, E element) {
            // Remember the old item.
            E previous = array[index];
            // Write the new item into the array.
            array[index] = element;
            // Give back the old item.
            return previous;
        // End of the method set.
        }

        // Replacing a parent method.
        @Override
        // Make a plain Object array copy of the list.
        public Object[] toArray() {
            // Use Java's own copy tool so the result is a true Object[] that can hold anything.
            return java.util.Arrays.copyOf(array, array.length, Object[].class);
        // End of the method toArray.
        }
    // End of the class ArrayView.
    }
// End of the class Arrays.
}
