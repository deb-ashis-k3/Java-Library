// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Consumer from Java so we can use it here.
import java.util.function.Consumer;

// A walker (iterator) that goes over a frozen copy of the items; <E> means any type.
final class SnapshotSupport<E> implements Iterator<E> {
    // The copied items, in an array (a row of numbered boxes).
    private final Object[] items;
    // A function that removes an item from the real collection.
    private final Consumer<Object> remover;
    // The position of the next item.
    private int cursor;
    // The position given out last; -1 means none.
    private int lastReturned = -1;

    // Constructor (builds the walker).
    SnapshotSupport(Object[] items, Consumer<Object> remover) {
        // Keep the copy.
        this.items = items;
        // Keep the remove function.
        this.remover = remover;
    // End of the method SnapshotSupport.
    }

    // This replaces a promised method.
    @Override
    // Is there another item?
    public boolean hasNext() {
        // Yes while the position is inside the array.
        return cursor < items.length;
    // End of the method hasNext.
    }

    // This replaces a promised method.
    @Override
    // Tell Java not to warn about the type change.
    @SuppressWarnings("unchecked")
    // Give the next item.
    public E next() {
        // Is nothing left?
        if (!hasNext()) {
            // Stop with an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Remember this position, then move on by one.
        lastReturned = cursor++;
        // Return the item there.
        return (E) items[lastReturned];
    // End of the method next.
    }

    // This replaces a promised method.
    @Override
    // Remove the item just given out.
    public void remove() {
        // Was nothing given out (or already removed)?
        if (lastReturned < 0) {
            // Stop with an error.
            throw new IllegalStateException();
        // End of the if block.
        }
        // Remove it from the real collection.
        remover.accept(items[lastReturned]);
        // Do not allow removing it twice.
        lastReturned = -1;
    // End of the method remove.
    }

    // Tell Java not to warn about the type change.
    @SuppressWarnings("unchecked")
    // Helper: put the items into the caller's array, or a bigger one.
    static <T> T[] fit(Object[] items, T[] destination) {
        // Is the given array too small?
        if (destination.length < items.length) {
            // Make a new, big enough array of the same type and return it.
            return (T[]) java.util.Arrays.copyOf(items, items.length, destination.getClass());
        // End of the if block.
        }
        // Otherwise copy the items into the given array.
        System.arraycopy(items, 0, destination, 0, items.length);
        // Is there spare room?
        if (destination.length > items.length) {
            // Put null (empty) right after the last item to mark the end.
            destination[items.length] = null;
        // End of the if block.
        }
        // Return the array.
        return destination;
    // End of the method fit.
    }

    // Helper: remove one exact object using a walker.
    static void removeIdentical(Iterator<?> iterator, Object target) {
        // While there are items...
        while (iterator.hasNext()) {
            // Is it the very same object (not just an equal one)?
            if (iterator.next() == target) {
                // Remove it.
                iterator.remove();
                // Stop after one.
                return;
            // End of the if block.
            }
        // End of the loop.
        }
    // End of the method removeIdentical.
    }
// End of the class SnapshotSupport.
}
