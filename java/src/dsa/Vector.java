// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Enumeration from Java so we can use it here.
import java.util.Enumeration;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// A Vector is a growable list whose methods take turns (are synchronized), so several threads (helpers running code at once) can share it. <E> is a generic: any item type.
public class Vector<E> extends ArrayList<E> implements Cloneable, Serializable {
    // A version number used when saving the object to a file.
    private static final long serialVersionUID = 1L;

    // Make an empty vector.
    public Vector() {
        // Reserve room for 10 items in the parent ArrayList.
        super(10);
    // End of the method Vector.
    }

    // Make an empty vector with a chosen amount of room (capacity).
    public Vector(int initialCapacity) {
        // Pass that size to the parent.
        super(initialCapacity);
    // End of the method Vector.
    }

    // Also choose how many extra spaces to add each time it fills up.
    public Vector(int initialCapacity, int capacityIncrement) {
        // Reserve the starting room.
        super(initialCapacity);
        // A negative growth step makes no sense.
        if (capacityIncrement < 0) {
            // So raise an error.
            throw new IllegalArgumentException("Capacity increment cannot be negative");
        // End of the if block.
        }
        // Remember the growth step.
        this.capacityIncrement = capacityIncrement;
    // End of the method Vector.
    }

    // Make a vector filled with another collection's items.
    public Vector(Collection<? extends E> collection) {
        // Let the parent copy them.
        super(collection);
    // End of the method Vector.
    }

    // The growth step; 0 means "double the room".
    private int capacityIncrement;

    // @Override means this replaces a parent's method.
    @Override
    // size tells how many items there are. synchronized: only one thread may use this vector's locked methods at a time.
    public synchronized int size() {
        // Ask the parent.
        return super.size();
    // End of the method size.
    }

    // capacity tells how many items fit before it must grow.
    public synchronized int capacity() {
        // Ask the parent.
        return super.capacity();
    // End of the method capacity.
    }

    // Replaces the parent's version.
    @Override
    // isEmpty asks: are there no items?
    public synchronized boolean isEmpty() {
        // Ask the parent, while holding the lock.
        return super.isEmpty();
    // End of the method isEmpty.
    }

    // Replaces the parent's version.
    @Override
    // contains asks: is this item inside?
    public synchronized boolean contains(Object value) {
        // Ask the parent.
        return super.contains(value);
    // End of the method contains.
    }

    // Replaces the parent's version.
    @Override
    // indexOf finds the first position of an item.
    public synchronized int indexOf(Object value) {
        // Ask the parent.
        return super.indexOf(value);
    // End of the method indexOf.
    }

    // Replaces the parent's version.
    @Override
    // lastIndexOf finds the last position of an item.
    public synchronized int lastIndexOf(Object value) {
        // Ask the parent.
        return super.lastIndexOf(value);
    // End of the method lastIndexOf.
    }

    // Find an item, starting from a chosen position (positions start at 0).
    public synchronized int indexOf(Object value, int startIndex) {
        // A negative start is not allowed.
        if (startIndex < 0) {
            // Raise an error.
            throw new IndexOutOfBoundsException("Index: " + startIndex);
        // End of the if block.
        }
        // A loop: walk forward from the start position.
        for (int i = startIndex; i < size(); i++) {
            // Is this the item? Objects.equals also copes with null (nothing).
            if (Objects.equals(value, get(i))) {
                // Give its position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // -1 means not found.
        return -1;
    // End of the method indexOf.
    }

    // Find an item searching backwards from a chosen position.
    public synchronized int lastIndexOf(Object value, int startIndex) {
        // Is the start outside the list?
        if (startIndex >= size() || startIndex < 0) {
            // Raise an error.
            throw new IndexOutOfBoundsException("Index: " + startIndex + ", size: " + size());
        // End of the if block.
        }
        // Walk backwards towards position 0.
        for (int i = startIndex; i >= 0; i--) {
            // Is this the item?
            if (Objects.equals(value, get(i))) {
                // Give its position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // -1 means not found.
        return -1;
    // End of the method lastIndexOf.
    }

    // Replaces the parent's version.
    @Override
    // get reads the item at a position.
    public synchronized E get(int index) {
        // Ask the parent.
        return super.get(index);
    // End of the method get.
    }

    // Replaces the parent's version.
    @Override
    // set replaces the item at a position.
    public synchronized E set(int index, E element) {
        // The parent does it and returns the old item.
        return super.set(index, element);
    // End of the method set.
    }

    // Replaces the parent's version.
    @Override
    // add puts an item at the end.
    public synchronized boolean add(E element) {
        // First make room using our growth rule.
        growForAdd();
        // Then let the parent add it.
        return super.add(element);
    // End of the method add.
    }

    // Replaces the parent's version.
    @Override
    // add at a chosen position; later items shift along.
    public synchronized void add(int index, E element) {
        // Make room first.
        growForAdd();
        // Let the parent insert it.
        super.add(index, element);
    // End of the method add.
    }

    // Replaces the parent's version.
    @Override
    // addAll adds many items at the end.
    public synchronized boolean addAll(Collection<? extends E> collection) {
        // Make room for all of them.
        ensureCapacityFor(collection.size());
        // Let the parent add them.
        return super.addAll(collection);
    // End of the method addAll.
    }

    // Replaces the parent's version.
    @Override
    // addAll at a chosen position.
    public synchronized boolean addAll(int index, Collection<? extends E> collection) {
        // Make room.
        ensureCapacityFor(collection.size());
        // Let the parent insert them.
        return super.addAll(index, collection);
    // End of the method addAll.
    }

    // Replaces the parent's version.
    @Override
    // Remove the item at a position.
    public synchronized E remove(int index) {
        // The parent removes it and returns it.
        return super.remove(index);
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // Remove the first matching item.
    public synchronized boolean remove(Object value) {
        // Ask the parent.
        return super.remove(value);
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // containsAll: are all those items inside?
    public synchronized boolean containsAll(Collection<?> collection) {
        // Ask the parent.
        return super.containsAll(collection);
    // End of the method containsAll.
    }

    // Replaces the parent's version.
    @Override
    // removeAll removes every item found in the other collection.
    public synchronized boolean removeAll(Collection<?> collection) {
        // Ask the parent.
        return super.removeAll(collection);
    // End of the method removeAll.
    }

    // Replaces the parent's version.
    @Override
    // retainAll keeps only items found in the other collection.
    public synchronized boolean retainAll(Collection<?> collection) {
        // Ask the parent.
        return super.retainAll(collection);
    // End of the method retainAll.
    }

    // Replaces the parent's version.
    @Override
    // clear removes everything.
    public synchronized void clear() {
        // Ask the parent.
        super.clear();
    // End of the method clear.
    }

    // Replaces the parent's version.
    @Override
    // Make sure there is at least this much room.
    public synchronized void ensureCapacity(int minimumCapacity) {
        // Ask the parent.
        super.ensureCapacity(minimumCapacity);
    // End of the method ensureCapacity.
    }

    // Replaces the parent's version.
    @Override
    // trimToSize throws away unused room.
    public synchronized void trimToSize() {
        // Ask the parent.
        super.trimToSize();
    // End of the method trimToSize.
    }

    // Replaces the parent's version.
    @Override
    // toArray copies the items into an array (a numbered row of boxes).
    public synchronized Object[] toArray() {
        // Ask the parent.
        return super.toArray();
    // End of the method toArray.
    }

    // Replaces the parent's version.
    @Override
    // Copy into an array of a chosen type.
    public synchronized <T> T[] toArray(T[] destination) {
        // Ask the parent.
        return super.toArray(destination);
    // End of the method toArray.
    }

    // Replaces the parent's version.
    @Override
    // removeIf removes items that pass a yes/no test.
    public synchronized boolean removeIf(java.util.function.Predicate<? super E> filter) {
        // Ask the parent.
        return super.removeIf(filter);
    // End of the method removeIf.
    }

    // Replaces the parent's version.
    @Override
    // replaceAll changes every item using a rule.
    public synchronized void replaceAll(java.util.function.UnaryOperator<E> operator) {
        // Ask the parent.
        super.replaceAll(operator);
    // End of the method replaceAll.
    }

    // Replaces the parent's version.
    @Override
    // sort puts the items in order using a comparing rule.
    public synchronized void sort(java.util.Comparator<? super E> comparator) {
        // Ask the parent.
        super.sort(comparator);
    // End of the method sort.
    }

    // Old-style name for adding at the end.
    public synchronized void addElement(E element) {
        // Use add.
        add(element);
    // End of the method addElement.
    }

    // Old-style name for inserting at a position.
    public synchronized void insertElementAt(E element, int index) {
        // Use add; note the two inputs are swapped around.
        add(index, element);
    // End of the method insertElementAt.
    }

    // Old-style name for replacing an item.
    public synchronized void setElementAt(E element, int index) {
        // Use set.
        set(index, element);
    // End of the method setElementAt.
    }

    // Old-style name for removing by position.
    public synchronized void removeElementAt(int index) {
        // Use remove.
        remove(index);
    // End of the method removeElementAt.
    }

    // Old-style name for removing an item.
    public synchronized boolean removeElement(Object value) {
        // Use remove and report whether it worked.
        return remove(value);
    // End of the method removeElement.
    }

    // Old-style name for clearing.
    public synchronized void removeAllElements() {
        // Use clear.
        clear();
    // End of the method removeAllElements.
    }

    // Old-style name for get.
    public synchronized E elementAt(int index) {
        // Use get.
        return get(index);
    // End of the method elementAt.
    }

    // getFirst reads the first item.
    public synchronized E getFirst() {
        // Use firstElement.
        return firstElement();
    // End of the method getFirst.
    }

    // getLast reads the last item.
    public synchronized E getLast() {
        // Use lastElement.
        return lastElement();
    // End of the method getLast.
    }

    // Add at the very front.
    public synchronized void addFirst(E element) {
        // Position 0 is the front.
        add(0, element);
    // End of the method addFirst.
    }

    // Add at the very end.
    public synchronized void addLast(E element) {
        // Use add.
        add(element);
    // End of the method addLast.
    }

    // Remove the front item.
    public synchronized E removeFirst() {
        // Remove position 0.
        return remove(0);
    // End of the method removeFirst.
    }

    // Remove the last item.
    public synchronized E removeLast() {
        // The last position is size minus 1.
        return remove(size() - 1);
    // End of the method removeLast.
    }

    // Read the first item.
    public synchronized E firstElement() {
        // If there are no items...
        if (isEmpty()) {
            // ...raise an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Give position 0.
        return get(0);
    // End of the method firstElement.
    }

    // Read the last item.
    public synchronized E lastElement() {
        // If there are no items...
        if (isEmpty()) {
            // ...raise an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Give the final position.
        return get(size() - 1);
    // End of the method lastElement.
    }

    // setSize forces the list to a chosen length.
    public synchronized void setSize(int newSize) {
        // A negative length is impossible.
        if (newSize < 0) {
            // Raise an error.
            throw new ArrayIndexOutOfBoundsException(newSize);
        // End of the if block.
        }
        // Shorter than now?
        if (newSize < size()) {
            // Cut off the extra items.
            removeRange(newSize, size());
        // Longer than now?
        } else if (newSize > size()) {
            // Make room.
            ensureCapacity(newSize);
            // Keep going until long enough.
            while (size() < newSize) {
                // Add empty (null) places.
                super.add(null);
            // End of the loop.
            }
        // End of the else-if block.
        }
    // End of the method setSize.
    }

    // Replaces the parent's version.
    @Override
    // Remove a whole stretch: fromIndex is included, toIndex is not. protected means only related classes may call it.
    protected synchronized void removeRange(int fromIndex, int toIndex) {
        // Ask the parent.
        super.removeRange(fromIndex, toIndex);
    // End of the method removeRange.
    }

    // copyInto copies all items into an array you provide.
    public synchronized void copyInto(Object[] destination) {
        // Is your array too small?
        if (destination.length < size()) {
            // Raise an error.
            throw new IndexOutOfBoundsException("Destination array is too small");
        // End of the if block.
        }
        // Copy the items across quickly.
        System.arraycopy(toArray(), 0, destination, 0, size());
    // End of the method copyInto.
    }

    // elements gives an Enumeration, an old-style one-at-a-time reader.
    public synchronized Enumeration<E> elements() {
        // Make that reader, written right here.
        return new Enumeration<E>() {
            // The position to read next.
            private int cursor;

            // Replaces the reader's version.
            @Override
            // Are there more items?
            public boolean hasMoreElements() {
                // Yes while the position is inside the list.
                return cursor < size();
            // End of the method hasMoreElements.
            }

            // Replaces the reader's version.
            @Override
            // Give the next item.
            public E nextElement() {
                // If there is none...
                if (!hasMoreElements()) {
                    // ...raise an error.
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Give the item, then move forward one (cursor++).
                return get(cursor++);
            // End of the method nextElement.
            }
        // End of this small class that was written in place.
        };
    // End of the method elements.
    }

    // Replaces the parent's version.
    @Override
    // clone makes a copy of the vector (the items themselves are shared).
    public synchronized Object clone() {
        // Let the parent copy it.
        return super.clone();
    // End of the method clone.
    }

    // Helper: make room for one more item.
    private void growForAdd() {
        // Ask for room for 1.
        ensureCapacityFor(1);
    // End of the method growForAdd.
    }

    // Helper: grow if the new items will not fit.
    private void ensureCapacityFor(int additional) {
        // Only needed if something is being added.
        if (additional > 0) {
            // How many places are needed; long is a bigger number type, so the sum cannot overflow.
            long required = (long) size() + additional;
            // Not enough room?
            if (required > capacity()) {
                // Choose the growth step: your chosen step if you gave one...
                int increment = capacityIncrement > 0
                        // ...use that...
                        ? capacityIncrement
                        // ...otherwise the current capacity (which doubles it), at least 1.
                        : Math.max(1, capacity());
                // Take whichever is bigger: what is needed, or old room plus the step.
                long requested = Math.max(required, (long) capacity() + increment);
                // Bigger than the largest possible array?
                if (requested > Integer.MAX_VALUE) {
                    // Raise an out-of-memory error.
                    throw new OutOfMemoryError("Required array size too large");
                // End of the if block.
                }
                // Grow to that size; (int) turns the long back into an ordinary number.
                ensureCapacity((int) requested);
            // End of the if block.
            }
        // End of the if block.
        }
    // End of the method ensureCapacityFor.
    }
// End of the class Vector.
}
