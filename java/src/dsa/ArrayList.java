// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made IOException from Java so we can use it here.
import java.io.IOException;
// Borrow the ready-made InvalidObjectException from Java so we can use it here.
import java.io.InvalidObjectException;
// Borrow the ready-made ObjectInputStream from Java so we can use it here.
import java.io.ObjectInputStream;
// Borrow the ready-made ObjectOutputStream from Java so we can use it here.
import java.io.ObjectOutputStream;
// Borrow the ready-made AbstractList from Java so we can use it here.
import java.util.AbstractList;
// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made RandomAccess from Java so we can use it here.
import java.util.RandomAccess;

// ArrayList is a list that grows by itself, built on an array (a row of numbered boxes); E is a generic, a stand-in for the item type.
public class ArrayList<E> extends AbstractList<E> implements RandomAccess, Cloneable, Serializable {
    // A version number used when saving and loading the list.
    private static final long serialVersionUID = 1L;
    // The room we make the first time an empty list grows.
    private static final int DEFAULT_CAPACITY = 10;

    // The row of boxes holding the items; "transient" means we save it in our own way.
    private transient Object[] elements;
    // How many boxes are actually in use.
    private int size;

    // Make an empty list.
    public ArrayList() {
        // Start with no boxes at all; room is made when needed.
        elements = new Object[0];
    // End of the method ArrayList.
    }

    // Make an empty list with room already set aside.
    public ArrayList(int initialCapacity) {
        // A negative amount of room is impossible.
        if (initialCapacity < 0) {
            // So report an error.
            throw new IllegalArgumentException("Illegal capacity: " + initialCapacity);
        // End of the if block.
        }
        // Create that many boxes.
        elements = new Object[initialCapacity];
    // End of the method ArrayList.
    }

    // Make a list holding the items of another collection (group of items).
    public ArrayList(Collection<? extends E> collection) {
        // Careful: this uses the array the collection hands back without copying it, assuming it is a private, plain Object array.
        elements = collection.toArray();
        // Every box in it is in use.
        size = elements.length;
    // End of the method ArrayList.
    }

    // This label says we are replacing a method from a parent type.
    @Override
    // How many items are in the list.
    public int size() {
        // Give back the count.
        return size;
    // End of the method size.
    }

    // How many items fit before we need a bigger array.
    public int capacity() {
        // That is the array length.
        return elements.length;
    // End of the method capacity.
    }

    // Make sure there is room for at least this many items.
    public void ensureCapacity(int minimumCapacity) {
        // If we do not have enough boxes...
        if (minimumCapacity > elements.length) {
            // ...make the array bigger.
            grow(minimumCapacity);
        // End of the if block.
        }
    // End of the method ensureCapacity.
    }

    // Throw away the unused boxes to save memory.
    public void trimToSize() {
        // Are there spare boxes?
        if (elements.length != size) {
            // Copy into an array that is exactly the right size.
            elements = Arrays.copyOf(elements, size);
        // End of the if block.
        }
    // End of the method trimToSize.
    }

    // Replacing a parent method.
    @Override
    // Get the item at a position (positions start at 0).
    public E get(int index) {
        // Make sure the position holds an item.
        checkElementIndex(index);
        // Give back that item.
        return elementAt(index);
    // End of the method get.
    }

    // Replacing a parent method.
    @Override
    // Replace the item at a position.
    public E set(int index, E element) {
        // Make sure the position holds an item.
        checkElementIndex(index);
        // Remember the old item.
        E previous = elementAt(index);
        // Put the new one in.
        elements[index] = element;
        // Give back the old one.
        return previous;
    // End of the method set.
    }

    // Replacing a parent method.
    @Override
    // Add an item at the end.
    public boolean add(E element) {
        // Make sure there is room for one more.
        ensureCapacity(size + 1);
        // Put it in the next free box, then raise the count.
        elements[size++] = element;
        // Note that the list changed shape, so walkers (iterators) can notice.
        modCount++;
        // Say it worked.
        return true;
    // End of the method add.
    }

    // Replacing a parent method.
    @Override
    // Insert an item at a chosen position.
    public void add(int index, E element) {
        // The position may be anywhere from 0 to the end.
        checkPositionIndex(index);
        // Make room for one more.
        ensureCapacity(size + 1);
        // Slide the items from this position one box to the right.
        System.arraycopy(elements, index, elements, index + 1, size - index);
        // Put the new item in the gap.
        elements[index] = element;
        // Raise the count.
        size++;
        // Record the change.
        modCount++;
    // End of the method add.
    }

    // Replacing a parent method.
    @Override
    // Add all items of another collection to the end.
    public boolean addAll(Collection<? extends E> collection) {
        // Take them as an array.
        Object[] incoming = collection.toArray();
        // If there is nothing to add...
        if (incoming.length == 0) {
            // ...say the list did not change.
            return false;
        // End of the if block.
        }
        // Make room for all of them.
        ensureCapacity(size + incoming.length);
        // Copy them after our last item.
        System.arraycopy(incoming, 0, elements, size, incoming.length);
        // Raise the count.
        size += incoming.length;
        // Record the change.
        modCount++;
        // Say the list changed.
        return true;
    // End of the method addAll.
    }

    // Replacing a parent method.
    @Override
    // Insert all items of another collection at a chosen position.
    public boolean addAll(int index, Collection<? extends E> collection) {
        // Check the position is allowed.
        checkPositionIndex(index);
        // Take the new items as an array.
        Object[] incoming = collection.toArray();
        // If there is nothing to add...
        if (incoming.length == 0) {
            // ...say nothing changed.
            return false;
        // End of the if block.
        }
        // Make room.
        ensureCapacity(size + incoming.length);
        // Slide the later items right to open a gap big enough.
        System.arraycopy(elements, index, elements, index + incoming.length, size - index);
        // Copy the new items into the gap.
        System.arraycopy(incoming, 0, elements, index, incoming.length);
        // Raise the count.
        size += incoming.length;
        // Record the change.
        modCount++;
        // Say the list changed.
        return true;
    // End of the method addAll.
    }

    // Replacing a parent method.
    @Override
    // Remove the item at a position and give it back.
    public E remove(int index) {
        // Make sure the position holds an item.
        checkElementIndex(index);
        // Remember the item.
        E removed = elementAt(index);
        // Count the items that come after it.
        int moved = size - index - 1;
        // If there are any...
        if (moved > 0) {
            // ...slide them one box to the left.
            System.arraycopy(elements, index + 1, elements, index, moved);
        // End of the if block.
        }
        // Lower the count and empty the last box so Java can free the old object.
        elements[--size] = null;
        // Record the change.
        modCount++;
        // Give back the removed item.
        return removed;
    // End of the method remove.
    }

    // Replacing a parent method.
    @Override
    // Remove everything.
    public void clear() {
        // Empty all used boxes (null means nothing).
        Arrays.fill(elements, 0, size, null);
        // If the list was not already empty...
        if (size != 0) {
            // ...set the count to zero...
            size = 0;
            // ...and record the change.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // Replacing a parent method.
    @Override
    // Remove the items from fromIndex up to, not including, toIndex.
    protected void removeRange(int fromIndex, int toIndex) {
        // Check the range makes sense.
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex) {
            // If not, report an error.
            throw new IndexOutOfBoundsException();
        // End of the if block.
        }
        // Count the items after the range.
        int moved = size - toIndex;
        // Slide them left over the removed ones.
        System.arraycopy(elements, toIndex, elements, fromIndex, moved);
        // Work out the new item count.
        int newSize = size - (toIndex - fromIndex);
        // Empty the leftover boxes at the end.
        Arrays.fill(elements, newSize, size, null);
        // If something was actually removed...
        if (fromIndex != toIndex) {
            // ...update the count...
            size = newSize;
            // ...and record the change.
            modCount++;
        // End of the if block.
        }
    // End of the method removeRange.
    }

    // Replacing a parent method.
    @Override
    // Make an array copy of the list.
    public Object[] toArray() {
        // Copy only the used boxes.
        return Arrays.copyOf(elements, size);
    // End of the method toArray.
    }

    // Replacing a parent method.
    @Override
    // Hide Java's warning about a type conversion it cannot check.
    @SuppressWarnings("unchecked")
    // Copy the items into an array of a chosen type; T is that type.
    public <T> T[] toArray(T[] destination) {
        // If the given array is too small...
        if (destination.length < size) {
            // ...make a new one of the same kind that fits.
            return (T[]) Arrays.copyOf(elements, size, destination.getClass());
        // End of the if block.
        }
        // Otherwise copy the items into the given array.
        System.arraycopy(elements, 0, destination, 0, size);
        // If it has spare room...
        if (destination.length > size) {
            // ...put null just after the last item to mark the end.
            destination[size] = null;
        // End of the if block.
        }
        // Give back the array.
        return destination;
    // End of the method toArray.
    }

    // Replacing a parent method.
    @Override
    // Make a copy of the list (the items themselves are shared, not copied).
    public Object clone() {
        // "try" runs code that might report a problem.
        try {
            // Hide the type conversion warning.
            @SuppressWarnings("unchecked")
            // Ask Java for a basic copy of this list object.
            ArrayList<E> copy = (ArrayList<E>) super.clone();
            // Give the copy its own array, so changes to one list do not move the other's boxes.
            copy.elements = Arrays.copyOf(elements, size);
            // The copy starts with a fresh change counter.
            copy.modCount = 0;
            // Give back the copy.
            return copy;
        // This runs only if Java says cloning is not supported.
        } catch (CloneNotSupportedException exception) {
            // That should be impossible here, so report a serious error.
            throw new AssertionError(exception);
        // End of the part that handles an error.
        }
    // End of the method clone.
    }

    // Java calls this to save the list.
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields, such as size.
        output.defaultWriteObject();
        // Go through the used boxes (a loop).
        for (int i = 0; i < size; i++) {
            // Save each item.
            output.writeObject(elements[i]);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Java calls this to load a saved list.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Read back the normal fields.
        input.defaultReadObject();
        // A negative size means the saved data is broken.
        if (size < 0) {
            // So report an error.
            throw new InvalidObjectException("Negative size: " + size);
        // End of the if block.
        }
        // Make a new array with room for the items (at least 10).
        elements = new Object[Math.max(size, DEFAULT_CAPACITY)];
        // For each saved item...
        for (int i = 0; i < size; i++) {
            // ...read it back into its box.
            elements[i] = input.readObject();
        // End of the loop.
        }
        // Start with a fresh change counter.
        modCount = 0;
    // End of the method readObject.
    }

    // Helper: move the items into a bigger array.
    private void grow(int minimumCapacity) {
        // How many boxes we have now.
        int oldCapacity = elements.length;
        // Start with 10 if we had none, otherwise grow by half (>> 1 means divide by 2).
        int newCapacity = oldCapacity == 0 ? DEFAULT_CAPACITY : oldCapacity + (oldCapacity >> 1);
        // If that is still not enough...
        if (newCapacity < minimumCapacity) {
            // ...use exactly what was asked for.
            newCapacity = minimumCapacity;
        // End of the if block.
        }
        // A negative number here means it got too big and wrapped around (overflow).
        if (newCapacity < 0) {
            // If even the requested size wrapped around...
            if (minimumCapacity < 0) {
                // ...we cannot make such a big array, so report out of memory.
                throw new OutOfMemoryError("Required array size too large");
            // End of the if block.
            }
            // Otherwise use the largest whole number.
            newCapacity = Integer.MAX_VALUE;
        // End of the if block.
        }
        // Copy everything into the bigger array.
        elements = Arrays.copyOf(elements, newCapacity);
    // End of the method grow.
    }

    // Helper: check that a position holds an item.
    private void checkElementIndex(int index) {
        // Positions must be 0 up to size - 1.
        if (index < 0 || index >= size) {
            // Report a bad position.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkElementIndex.
    }

    // Helper: check a position for inserting.
    private void checkPositionIndex(int index) {
        // Inserting at position size (the very end) is also allowed.
        if (index < 0 || index > size) {
            // Report a bad position.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkPositionIndex.
    }

    // Hide the type conversion warning.
    @SuppressWarnings("unchecked")
    // Helper: read a box as type E.
    private E elementAt(int index) {
        // Give back the item.
        return (E) elements[index];
    // End of the method elementAt.
    }
// End of the class ArrayList.
}
