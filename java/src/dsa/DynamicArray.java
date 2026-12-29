// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// A list that grows by itself, built on an array (a row of slots); E is a generic, a stand-in for the item type. "Iterable" lets you loop over it.
public class DynamicArray<E> implements Iterable<E> {
    // Start with room for 10 items.
    private static final int DEFAULT_CAPACITY = 10;

    // The array holding the items.
    private Object[] elements;
    // How many slots are used.
    private int size;

    // Constructor (setup code) with the default size.
    public DynamicArray() {
        // Make 10 slots.
        elements = new Object[DEFAULT_CAPACITY];
    // End of the method DynamicArray.
    }

    // Constructor with a size you choose.
    public DynamicArray(int initialCapacity) {
        // A negative size is impossible...
        if (initialCapacity < 0) {
            // ...so throw an error.
            throw new IllegalArgumentException("Initial capacity cannot be negative");
        // End of the if block.
        }
        // Make that many slots.
        elements = new Object[initialCapacity];
    // End of the method DynamicArray.
    }

    // How many items?
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // Is it empty?
    public boolean isEmpty() {
        // True when the count is 0.
        return size == 0;
    // End of the method isEmpty.
    }

    // Add an item at the end.
    public void add(E element) {
        // Make sure there is room for one more.
        ensureCapacity(size + 1);
        // Put it in the next free slot, then count it (size++).
        elements[size++] = element;
    // End of the method add.
    }

    // Add an item at a position (index 0 is first).
    public void add(int index, E element) {
        // The position must be between 0 and the size.
        checkPositionIndex(index);
        // Make room.
        ensureCapacity(size + 1);
        // Shift the items from that position one slot to the right.
        System.arraycopy(elements, index, elements, index + 1, size - index);
        // Put the new item in the gap.
        elements[index] = element;
        // Count it.
        size++;
    // End of the method add.
    }

    // Get the item at a position.
    public E get(int index) {
        // Check the position.
        checkElementIndex(index);
        // Return the item.
        return elementAt(index);
    // End of the method get.
    }

    // Replace the item at a position.
    public E set(int index, E element) {
        // Check the position.
        checkElementIndex(index);
        // Keep the old item.
        E previous = elementAt(index);
        // Put in the new one.
        elements[index] = element;
        // Return the old one.
        return previous;
    // End of the method set.
    }

    // Remove the item at a position.
    public E remove(int index) {
        // Check the position.
        checkElementIndex(index);
        // Keep the item.
        E removed = elementAt(index);
        // How many items come after it.
        int elementsToMove = size - index - 1;
        // If there are any...
        if (elementsToMove > 0) {
            // ...shift them left to close the gap.
            System.arraycopy(elements, index + 1, elements, index, elementsToMove);
        // End of the if block.
        }
        // Count one fewer and empty the last slot so Java can free the object.
        elements[--size] = null;
        // Return the removed item.
        return removed;
    // End of the method remove.
    }

    // Remove the first matching item. Careful: in a list of Integers, remove(2) means position 2, not the number 2.
    public boolean remove(E element) {
        // Find it.
        int index = indexOf(element);
        // If missing...
        if (index < 0) {
            // ...say false.
            return false;
        // End of the if block.
        }
        // Remove it by position.
        remove(index);
        // Report success.
        return true;
    // End of the method remove.
    }

    // Is the item here?
    public boolean contains(E element) {
        // Yes if a position is found.
        return indexOf(element) >= 0;
    // End of the method contains.
    }

    // Find the first position of an item.
    public int indexOf(E element) {
        // Loop (repeat) over the used slots.
        for (int i = 0; i < size; i++) {
            // "equals" compares safely, even with null.
            if (Objects.equals(elements[i], element)) {
                // Found it.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // -1 means not found.
        return -1;
    // End of the method indexOf.
    }

    // Empty the list.
    public void clear() {
        // Clear the used slots.
        Arrays.fill(elements, 0, size, null);
        // Count zero.
        size = 0;
    // End of the method clear.
    }

    // Copy the items into a new array.
    public Object[] toArray() {
        // The copy is exactly as long as the item count.
        return Arrays.copyOf(elements, size);
    // End of the method toArray.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // Give an iterator: a helper that hands out items one at a time.
    public Iterator<E> iterator() {
        // Create it right here.
        return new Iterator<E>() {
            // The next position to read, starting at 0.
            private int cursor;

            // Replaces an inherited method.
            @Override
            // Any items left?
            public boolean hasNext() {
                // Yes while the position is below the size.
                return cursor < size;
            // End of the method hasNext.
            }

            // Replaces an inherited method.
            @Override
            // Give the next item.
            public E next() {
                // If none are left...
                if (!hasNext()) {
                    // ...throw an error.
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Return the item, then move forward.
                return elementAt(cursor++);
            // End of the method next.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Helper: grow the array if needed.
    private void ensureCapacity(int minimumCapacity) {
        // If more room is needed than we have...
        if (minimumCapacity > elements.length) {
            // ...choose double the size (or the needed size if larger),
            int newCapacity = Math.max(minimumCapacity, Math.max(1, elements.length * 2));
            // and copy into the bigger array.
            elements = Arrays.copyOf(elements, newCapacity);
        // End of the if block.
        }
    // End of the method ensureCapacity.
    }

    // Helper: check a position holds an item.
    private void checkElementIndex(int index) {
        // Below 0 or too big...
        if (index < 0 || index >= size) {
            // ...throw an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkElementIndex.
    }

    // Helper: check a position where an item may be inserted.
    private void checkPositionIndex(int index) {
        // Here the very end (equal to size) is allowed.
        if (index < 0 || index > size) {
            // Otherwise throw an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkPositionIndex.
    }

    // Hide a warning about type conversion.
    @SuppressWarnings("unchecked")
    // Helper: read a slot as type E.
    private E elementAt(int index) {
        // Convert and return it.
        return (E) elements[index];
    // End of the method elementAt.
    }
// End of the class DynamicArray.
}
