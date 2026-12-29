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
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made ListIterator from Java so we can use it here.
import java.util.ListIterator;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made RandomAccess from Java so we can use it here.
import java.util.RandomAccess;
// Borrow the ready-made Predicate from Java so we can use it here.
import java.util.function.Predicate;
// Borrow the ready-made UnaryOperator from Java so we can use it here.
import java.util.function.UnaryOperator;

// A list that copies its whole array (numbered row of boxes) on every change, so readers never see a half-done change. <E> is a generic: any item type.
public class CopyOnWriteArrayList<E> extends AbstractList<E>
        // It gives fast access by position, can be cloned (copied) and saved to a file.
        implements RandomAccess, Cloneable, Serializable {
    // A version number used when saving.
    private static final long serialVersionUID = 1L;
    // The current array of items. volatile means every thread (helper running code) sees the newest one; transient means it is saved by our own code.
    private transient volatile Object[] elements;

    // Make an empty list.
    public CopyOnWriteArrayList() {
        // Start with an array of size 0.
        elements = new Object[0];
    // End of the method CopyOnWriteArrayList.
    }

    // Make a list from another collection's items.
    public CopyOnWriteArrayList(Collection<? extends E> collection) {
        // Copy them into an array.
        elements = collection.toArray();
    // End of the method CopyOnWriteArrayList.
    }

    // Make a list from an array.
    public CopyOnWriteArrayList(E[] source) {
        // Copy it, so later changes to your array do not affect the list.
        elements = Arrays.copyOf(source, source.length, Object[].class);
    // End of the method CopyOnWriteArrayList.
    }

    // @Override means this replaces a parent's method.
    @Override
    // size tells how many items there are.
    public int size() {
        // It is the length of the array.
        return elements.length;
    // End of the method size.
    }

    // Replaces the parent's version.
    @Override
    // get reads the item at a position (positions start at 0).
    public E get(int index) {
        // Keep hold of the current array; this "snapshot" will not change under us.
        Object[] snapshot = elements;
        // Is the position valid?
        checkElementIndex(index, snapshot.length);
        // Give the item.
        return elementAt(snapshot, index);
    // End of the method get.
    }

    // Replaces the parent's version.
    @Override
    // set replaces an item. synchronized: only one thread may change the list at a time.
    public synchronized E set(int index, E element) {
        // The current array.
        Object[] current = elements;
        // Check the position.
        checkElementIndex(index, current.length);
        // Remember the old item.
        E previous = elementAt(current, index);
        // Make a copy of the array.
        Object[] updated = current.clone();
        // Change the copy.
        updated[index] = element;
        // Swap in the new array.
        elements = updated;
        // Give back the old item.
        return previous;
    // End of the method set.
    }

    // Replaces the parent's version.
    @Override
    // add puts an item at the end, one change at a time.
    public synchronized boolean add(E element) {
        // The current array.
        Object[] current = elements;
        // Make a copy with one extra box.
        Object[] updated = Arrays.copyOf(current, current.length + 1);
        // Put the item in the new box.
        updated[current.length] = element;
        // Swap in the copy.
        elements = updated;
        // Report success.
        return true;
    // End of the method add.
    }

    // Replaces the parent's version.
    @Override
    // add at a chosen position.
    public synchronized void add(int index, E element) {
        // The current array.
        Object[] current = elements;
        // The position may be anywhere from 0 to the size.
        checkPositionIndex(index, current.length);
        // Make an array one bigger.
        Object[] updated = new Object[current.length + 1];
        // Copy the items before the position.
        System.arraycopy(current, 0, updated, 0, index);
        // Place the new item.
        updated[index] = element;
        // Copy the remaining items after it.
        System.arraycopy(current, index, updated, index + 1, current.length - index);
        // Swap in the new array.
        elements = updated;
    // End of the method add.
    }

    // Replaces the parent's version.
    @Override
    // addAll adds many items at the end.
    public synchronized boolean addAll(Collection<? extends E> collection) {
        // Get them as an array.
        Object[] incoming = collection.toArray();
        // Nothing to add?
        if (incoming.length == 0) {
            // Then nothing changed.
            return false;
        // End of the if block.
        }
        // The current array.
        Object[] current = elements;
        // Copy it with room for the new items.
        Object[] updated = Arrays.copyOf(current, current.length + incoming.length);
        // Copy the new items to the end.
        System.arraycopy(incoming, 0, updated, current.length, incoming.length);
        // Swap in the new array.
        elements = updated;
        // Report a change.
        return true;
    // End of the method addAll.
    }

    // Replaces the parent's version.
    @Override
    // addAll at a chosen position.
    public synchronized boolean addAll(int index, Collection<? extends E> collection) {
        // The current array.
        Object[] current = elements;
        // Check the position.
        checkPositionIndex(index, current.length);
        // Get the new items as an array.
        Object[] incoming = collection.toArray();
        // Nothing to add?
        if (incoming.length == 0) {
            // Then nothing changed.
            return false;
        // End of the if block.
        }
        // Make an array big enough for both.
        Object[] updated = new Object[current.length + incoming.length];
        // Copy the items before the position.
        System.arraycopy(current, 0, updated, 0, index);
        // Then the new items.
        System.arraycopy(incoming, 0, updated, index, incoming.length);
        // Then the rest of the old items.
        System.arraycopy(current, index, updated, index + incoming.length, current.length - index);
        // Swap in the new array.
        elements = updated;
        // Report a change.
        return true;
    // End of the method addAll.
    }

    // Replaces the parent's version.
    @Override
    // remove deletes the item at a position.
    public synchronized E remove(int index) {
        // The current array.
        Object[] current = elements;
        // Check the position.
        checkElementIndex(index, current.length);
        // Remember the item being removed.
        E removed = elementAt(current, index);
        // Make an array one smaller.
        Object[] updated = new Object[current.length - 1];
        // Copy the items before it.
        System.arraycopy(current, 0, updated, 0, index);
        // Copy the items after it, closing the gap.
        System.arraycopy(current, index + 1, updated, index, current.length - index - 1);
        // Swap in the new array.
        elements = updated;
        // Give back the removed item.
        return removed;
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // remove deletes the first matching item.
    public synchronized boolean remove(Object value) {
        // The current array.
        Object[] current = elements;
        // Find it.
        int index = indexOf(current, value, 0);
        // Not there?
        if (index < 0) {
            // Answer false.
            return false;
        // End of the if block.
        }
        // Remove it by position.
        remove(index);
        // Answer true.
        return true;
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // clear empties the list.
    public synchronized void clear() {
        // Swap in an empty array.
        elements = new Object[0];
    // End of the method clear.
    }

    // Replaces the parent's version.
    @Override
    // Removes a stretch: fromIndex is included, toIndex is not.
    protected synchronized void removeRange(int fromIndex, int toIndex) {
        // The current array.
        Object[] current = elements;
        // Check the start.
        checkPositionIndex(fromIndex, current.length);
        // Check the end.
        checkPositionIndex(toIndex, current.length);
        // Is the start after the end?
        if (fromIndex > toIndex) {
            // Raise an error.
            throw new IndexOutOfBoundsException("fromIndex > toIndex");
        // End of the if block.
        }
        // Empty stretch?
        if (fromIndex == toIndex) {
            // return leaves the method: nothing to do.
            return;
        // End of the if block.
        }
        // Make an array without the stretch.
        Object[] updated = new Object[current.length - (toIndex - fromIndex)];
        // Copy the part before.
        System.arraycopy(current, 0, updated, 0, fromIndex);
        // Copy the part after.
        System.arraycopy(current, toIndex, updated, fromIndex, current.length - toIndex);
        // Swap in the new array.
        elements = updated;
    // End of the method removeRange.
    }

    // Replaces the parent's version.
    @Override
    // contains asks: is this item inside?
    public boolean contains(Object value) {
        // Yes if a position is found (-1 means not found).
        return indexOf(value) >= 0;
    // End of the method contains.
    }

    // Replaces the parent's version.
    @Override
    // indexOf finds the first position of an item.
    public int indexOf(Object value) {
        // Search the current array from the start.
        return indexOf(elements, value, 0);
    // End of the method indexOf.
    }

    // Replaces the parent's version.
    @Override
    // lastIndexOf finds the last position of an item.
    public int lastIndexOf(Object value) {
        // Take a snapshot to search.
        Object[] snapshot = elements;
        // A loop: walk backwards.
        for (int i = snapshot.length - 1; i >= 0; i--) {
            // Is this the item? Objects.equals also copes with null (nothing).
            if (Objects.equals(value, snapshot[i])) {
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

    // Add every item that is not already in the list; give back how many were added.
    public synchronized int addAllAbsent(Collection<? extends E> collection) {
        // Start counting at 0.
        int added = 0;
        // Go through the new items.
        for (E value : collection) {
            // Was it new, and so added?
            if (addIfAbsent(value)) {
                // Count it.
                added++;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give the count.
        return added;
    // End of the method addAllAbsent.
    }

    // Add an item only if the list does not already have it.
    public synchronized boolean addIfAbsent(E value) {
        // The current array.
        Object[] current = elements;
        // Already there?
        if (indexOf(current, value, 0) >= 0) {
            // Do nothing and answer false.
            return false;
        // End of the if block.
        }
        // Copy with one extra box.
        Object[] updated = Arrays.copyOf(current, current.length + 1);
        // Put the item in it.
        updated[current.length] = value;
        // Swap in the copy.
        elements = updated;
        // Answer true.
        return true;
    // End of the method addIfAbsent.
    }

    // Replaces the parent's version.
    @Override
    // removeAll removes every item found in the other collection.
    public synchronized boolean removeAll(Collection<?> collection) {
        // Refuse null.
        Objects.requireNonNull(collection);
        // Filter out items the collection contains; :: passes that method along as a yes/no test.
        return filter(collection::contains);
    // End of the method removeAll.
    }

    // Replaces the parent's version.
    @Override
    // retainAll keeps only items found in the other collection.
    public synchronized boolean retainAll(Collection<?> collection) {
        // Refuse null.
        Objects.requireNonNull(collection);
        // The current array.
        Object[] current = elements;
        // A temporary array for the items we keep.
        Object[] kept = new Object[current.length];
        // How many are kept.
        int count = 0;
        // Go through every item.
        for (Object value : current) {
            // Is it one to keep?
            if (collection.contains(value)) {
                // Store it and move the counter on (count++).
                kept[count++] = value;
            // End of the if block.
            }
        // End of the loop.
        }
        // Kept everything?
        if (count == current.length) {
            // Nothing changed.
            return false;
        // End of the if block.
        }
        // Swap in an array trimmed to the kept items.
        elements = Arrays.copyOf(kept, count);
        // Report a change.
        return true;
    // End of the method retainAll.
    }

    // Replaces the parent's version.
    @Override
    // removeIf removes items that pass a yes/no test.
    public synchronized boolean removeIf(Predicate<? super E> filter) {
        // Refuse null.
        Objects.requireNonNull(filter);
        // The current array.
        Object[] current = elements;
        // A temporary array for survivors.
        Object[] kept = new Object[current.length];
        // Count of survivors.
        int count = 0;
        // Go through every item.
        for (Object value : current) {
            // Silence a warning about the type change below.
            @SuppressWarnings("unchecked")
            // Treat the item as type E.
            E element = (E) value;
            // Did it fail the test? Then we keep it.
            if (!filter.test(element)) {
                // Store it.
                kept[count++] = value;
            // End of the if block.
            }
        // End of the loop.
        }
        // Nothing removed?
        if (count == current.length) {
            // Report no change.
            return false;
        // End of the if block.
        }
        // Swap in the survivors.
        elements = Arrays.copyOf(kept, count);
        // Report a change.
        return true;
    // End of the method removeIf.
    }

    // Replaces the parent's version.
    @Override
    // replaceAll changes every item using a rule.
    public synchronized void replaceAll(UnaryOperator<E> operator) {
        // Refuse null.
        Objects.requireNonNull(operator);
        // The current array.
        Object[] current = elements;
        // Work on a copy.
        Object[] updated = current.clone();
        // Visit every position.
        for (int i = 0; i < updated.length; i++) {
            // Put the changed item into the copy.
            updated[i] = operator.apply(elementAt(current, i));
        // End of the loop.
        }
        // Swap in the copy.
        elements = updated;
    // End of the method replaceAll.
    }

    // Replaces the parent's version.
    @Override
    // sort puts the items in order.
    public synchronized void sort(Comparator<? super E> comparator) {
        // The current array.
        Object[] current = elements;
        // Work on a copy.
        Object[] updated = current.clone();
        // Sort the copy; (left, right) -> ... is a short inline rule for comparing two items.
        Arrays.sort(updated, (left, right) -> compareElements(left, right, comparator));
        // Swap in the sorted copy.
        elements = updated;
    // End of the method sort.
    }

    // Replaces the parent's version.
    @Override
    // An iterator hands out items one at a time.
    public Iterator<E> iterator() {
        // Use the list iterator.
        return listIterator();
    // End of the method iterator.
    }

    // Replaces the parent's version.
    @Override
    // A list iterator can go both ways.
    public ListIterator<E> listIterator() {
        // Start at position 0.
        return listIterator(0);
    // End of the method listIterator.
    }

    // Replaces the parent's version.
    @Override
    // A list iterator starting at a chosen position.
    public ListIterator<E> listIterator(int index) {
        // Take a snapshot of the array.
        Object[] snapshot = elements;
        // Check the position.
        checkPositionIndex(index, snapshot.length);
        // The iterator reads that frozen snapshot, so later changes do not affect it.
        return new SnapshotIterator(snapshot, index);
    // End of the method listIterator.
    }

    // Replaces the parent's version.
    @Override
    // toArray copies the items into a new array.
    public Object[] toArray() {
        // Give a copy of the current array.
        return elements.clone();
    // End of the method toArray.
    }

    // Replaces the parent's version.
    @Override
    // Silence a warning about the type change.
    @SuppressWarnings("unchecked")
    // Copy into an array of a chosen type.
    public <T> T[] toArray(T[] destination) {
        // Take a snapshot.
        Object[] snapshot = elements;
        // Is your array too small?
        if (destination.length < snapshot.length) {
            // Make a new, big enough array of your type.
            return (T[]) Arrays.copyOf(snapshot, snapshot.length, destination.getClass());
        // End of the if block.
        }
        // Otherwise copy into yours.
        System.arraycopy(snapshot, 0, destination, 0, snapshot.length);
        // Spare room left?
        if (destination.length > snapshot.length) {
            // Put null just after the last item to mark the end.
            destination[snapshot.length] = null;
        // End of the if block.
        }
        // Give back the array.
        return destination;
    // End of the method toArray.
    }

    // Replaces the parent's version.
    @Override
    // clone makes a copy of the list.
    public Object clone() {
        // Build a new list from this one.
        return new CopyOnWriteArrayList<>(this);
    // End of the method clone.
    }

    // Java calls this when saving the list to a file (throws means it may raise an error).
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields.
        output.defaultWriteObject();
        // Take a snapshot.
        Object[] snapshot = elements;
        // Write how many items there are.
        output.writeInt(snapshot.length);
        // Go through them.
        for (Object value : snapshot) {
            // Write each one.
            output.writeObject(value);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Java calls this when loading the list back.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the normal fields.
        input.defaultReadObject();
        // Read the item count.
        int length = input.readInt();
        // A negative count means the data is broken.
        if (length < 0) {
            // Raise an error.
            throw new InvalidObjectException("Negative size: " + length);
        // End of the if block.
        }
        // Make an array of that size.
        Object[] restored = new Object[length];
        // Fill every box.
        for (int i = 0; i < length; i++) {
            // Read one item.
            restored[i] = input.readObject();
        // End of the loop.
        }
        // Use it as the list's array.
        elements = restored;
    // End of the method readObject.
    }

    // Helper: remove all items that pass a test.
    private synchronized boolean filter(Predicate<Object> removePredicate) {
        // The current array.
        Object[] current = elements;
        // A temporary array for survivors.
        Object[] kept = new Object[current.length];
        // Count of survivors.
        int count = 0;
        // Go through every item.
        for (Object value : current) {
            // Keep it if the test says no.
            if (!removePredicate.test(value)) {
                // Store it.
                kept[count++] = value;
            // End of the if block.
            }
        // End of the loop.
        }
        // Nothing removed?
        if (count == current.length) {
            // Report no change.
            return false;
        // End of the if block.
        }
        // Swap in the survivors.
        elements = Arrays.copyOf(kept, count);
        // Report a change.
        return true;
    // End of the method filter.
    }

    // Helper: find an item in an array, starting at a position. static means it belongs to the class, not one list.
    private static int indexOf(Object[] source, Object value, int start) {
        // Walk forward.
        for (int i = start; i < source.length; i++) {
            // Is this the item?
            if (Objects.equals(value, source[i])) {
                // Give its position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return -1;
    // End of the method indexOf.
    }

    // Helper: check a position that must hold an item.
    private static void checkElementIndex(int index, int length) {
        // Too small or too big?
        if (index < 0 || index >= length) {
            // Raise an error with a helpful message.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + length);
        // End of the if block.
        }
    // End of the method checkElementIndex.
    }

    // Helper: check a position for inserting, where the very end is also allowed.
    private static void checkPositionIndex(int index, int length) {
        // Outside 0 to size?
        if (index < 0 || index > length) {
            // Raise an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + length);
        // End of the if block.
        }
    // End of the method checkPositionIndex.
    }

    // Silence warnings about type changes.
    @SuppressWarnings("unchecked")
    // Helper: compare two items; a negative answer means left comes first.
    private int compareElements(Object left, Object right, Comparator<? super E> comparator) {
        // Treat left as type E.
        E leftElement = (E) left;
        // Treat right as type E.
        E rightElement = (E) right;
        // Was a comparator (comparing rule) given?
        if (comparator != null) {
            // Use it.
            return comparator.compare(leftElement, rightElement);
        // End of the if block.
        }
        // Otherwise the items compare themselves (natural order).
        return ((Comparable<? super E>) leftElement).compareTo(rightElement);
    // End of the method compareElements.
    }

    // Silence a warning about the type change.
    @SuppressWarnings("unchecked")
    // Helper: read an item from an array.
    private E elementAt(Object[] source, int index) {
        // Give it as type E.
        return (E) source[index];
    // End of the method elementAt.
    }

    // A small private class: the iterator that walks a snapshot.
    private final class SnapshotIterator implements ListIterator<E> {
        // The frozen array it reads.
        private final Object[] snapshot;
        // The next position.
        private int cursor;

        // Build it from a snapshot and a start position.
        private SnapshotIterator(Object[] snapshot, int cursor) {
            // Store the snapshot.
            this.snapshot = snapshot;
            // Store the position.
            this.cursor = cursor;
        // End of the method SnapshotIterator.
        }

        // Replaces the iterator's version.
        @Override
        // Is there a next item?
        public boolean hasNext() {
            // Yes while before the end.
            return cursor < snapshot.length;
        // End of the method hasNext.
        }

        // Replaces the iterator's version.
        @Override
        // next gives the following item.
        public E next() {
            // None left?
            if (!hasNext()) {
                // Raise an error.
                throw new java.util.NoSuchElementException();
            // End of the if block.
            }
            // Give the item, then step forward.
            return elementAt(snapshot, cursor++);
        // End of the method next.
        }

        // Replaces the iterator's version.
        @Override
        // Is there an earlier item?
        public boolean hasPrevious() {
            // Yes if we are past the start.
            return cursor > 0;
        // End of the method hasPrevious.
        }

        // Replaces the iterator's version.
        @Override
        // previous steps backwards and gives that item.
        public E previous() {
            // At the start already?
            if (!hasPrevious()) {
                // Raise an error.
                throw new java.util.NoSuchElementException();
            // End of the if block.
            }
            // Step back first, then give the item.
            return elementAt(snapshot, --cursor);
        // End of the method previous.
        }

        // Replaces the iterator's version.
        @Override
        // The position of the next item.
        public int nextIndex() {
            // Give the cursor.
            return cursor;
        // End of the method nextIndex.
        }

        // Replaces the iterator's version.
        @Override
        // The position of the previous item.
        public int previousIndex() {
            // One before the cursor.
            return cursor - 1;
        // End of the method previousIndex.
        }

        // Replaces the iterator's version.
        @Override
        // Removing through this iterator is not allowed.
        public void remove() {
            // A snapshot cannot change, so raise an error.
            throw new UnsupportedOperationException();
        // End of the method remove.
        }

        // Replaces the iterator's version.
        @Override
        // Replacing through this iterator is not allowed.
        public void set(E element) {
            // Raise an error.
            throw new UnsupportedOperationException();
        // End of the method set.
        }

        // Replaces the iterator's version.
        @Override
        // Adding through this iterator is not allowed.
        public void add(E element) {
            // Raise an error.
            throw new UnsupportedOperationException();
        // End of the method add.
        }
    // End of the class SnapshotIterator.
    }
// End of the class CopyOnWriteArrayList.
}
