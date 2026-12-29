// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractCollection from Java so we can use it here.
import java.util.AbstractCollection;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Deque from Java so we can use it here.
import java.util.Deque;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made Predicate from Java so we can use it here.
import java.util.function.Predicate;

// Our own ArrayDeque: a line where you can add or remove at both ends. E is a generic, a stand-in for any item type.
public class ArrayDeque<E> extends AbstractCollection<E> implements Deque<E>, Cloneable, Serializable {
    // A version number Java checks when loading a saved copy.
    private static final long serialVersionUID = 1L;

    // An array (a row of numbered boxes) holding the items; transient means Java does not save it automatically.
    private transient Object[] elements;
    // The box number where the front item sits.
    private transient int head;
    // How many items are inside.
    private transient int size;
    // Counts changes, so a loop can notice the line changed under it.
    private transient int modCount;

    // Makes an empty deque.
    public ArrayDeque() {
        // Start with room for 16 items.
        this(16);
    // End of the method ArrayDeque.
    }

    // Makes an empty deque with room you choose.
    public ArrayDeque(int initialCapacity) {
        // Create the array with at least 1 box.
        elements = new Object[Math.max(1, initialCapacity)];
    // End of the method ArrayDeque.
    }

    // Makes a deque filled from another group of items.
    public ArrayDeque(Collection<? extends E> collection) {
        // Make room for exactly that many.
        this(collection.size());
        // Loop (repeat) over every item.
        for (E element : collection) {
            // Add each one to the back.
            addLast(element);
        // End of the loop.
        }
    // End of the method ArrayDeque.
    }

    // This replaces a method promised by the parent types.
    @Override
    // Tells how many items are inside.
    public int size() {
        // Give back the count.
        return size;
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // Adds an item at the front.
    public void addFirst(E element) {
        // Null (nothing) is not allowed; fail if given.
        Objects.requireNonNull(element);
        // Grow the array if it is full.
        ensureRoom();
        // Move the front back one box, wrapping around to the end like a circle.
        head = head == 0 ? elements.length - 1 : head - 1;
        // Put the item there.
        elements[head] = element;
        // One more item.
        size++;
        // Note the change.
        modCount++;
    // End of the method addFirst.
    }

    // This replaces a promised method.
    @Override
    // Adds an item at the back.
    public void addLast(E element) {
        // Null is not allowed.
        Objects.requireNonNull(element);
        // Grow if full.
        ensureRoom();
        // Put it in the first free box after the last item.
        elements[slot(size)] = element;
        // One more item.
        size++;
        // Note the change.
        modCount++;
    // End of the method addLast.
    }

    // This replaces a promised method.
    @Override
    // Adds at the front and says if it worked.
    public boolean offerFirst(E element) {
        // Do the adding.
        addFirst(element);
        // It always works.
        return true;
    // End of the method offerFirst.
    }

    // This replaces a promised method.
    @Override
    // Adds at the back and says if it worked.
    public boolean offerLast(E element) {
        // Do the adding.
        addLast(element);
        // It always works.
        return true;
    // End of the method offerLast.
    }

    // This replaces a promised method.
    @Override
    // The usual add: puts the item at the back.
    public boolean add(E element) {
        // Add it.
        addLast(element);
        // Report success.
        return true;
    // End of the method add.
    }

    // This replaces a promised method.
    @Override
    // Queue-style add at the back.
    public boolean offer(E element) {
        // Reuse offerLast.
        return offerLast(element);
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Stack-style add (like putting a plate on top of a pile).
    public void push(E element) {
        // The top is the front.
        addFirst(element);
    // End of the method push.
    }

    // This replaces a promised method.
    @Override
    // Looks at the front item without removing it.
    public E peekFirst() {
        // Empty gives null; otherwise the first item.
        return size == 0 ? null : at(0);
    // End of the method peekFirst.
    }

    // This replaces a promised method.
    @Override
    // Looks at the back item without removing it.
    public E peekLast() {
        // Empty gives null; otherwise the last item.
        return size == 0 ? null : at(size - 1);
    // End of the method peekLast.
    }

    // This replaces a promised method.
    @Override
    // Takes out the front item.
    public E pollFirst() {
        // If empty...
        if (size == 0) {
            // return null.
            return null;
        // End of the if block.
        }
        // Remember the front item.
        E element = at(0);
        // Empty its box.
        elements[head] = null;
        // The next box becomes the front.
        head = slot(1);
        // One item less.
        size--;
        // Note the change.
        modCount++;
        // Hand back the item.
        return element;
    // End of the method pollFirst.
    }

    // This replaces a promised method.
    @Override
    // Takes out the back item.
    public E pollLast() {
        // If empty...
        if (size == 0) {
            // return null.
            return null;
        // End of the if block.
        }
        // Remember the last item.
        E element = at(size - 1);
        // Empty its box.
        elements[slot(size - 1)] = null;
        // One item less.
        size--;
        // Note the change.
        modCount++;
        // Hand it back.
        return element;
    // End of the method pollLast.
    }

    // This replaces a promised method.
    @Override
    // Takes out the front item, but complains if empty.
    public E removeFirst() {
        // required turns a null answer into an error.
        return required(pollFirst());
    // End of the method removeFirst.
    }

    // This replaces a promised method.
    @Override
    // Takes out the back item, complaining if empty.
    public E removeLast() {
        // Same check.
        return required(pollLast());
    // End of the method removeLast.
    }

    // This replaces a promised method.
    @Override
    // Looks at the front, complaining if empty.
    public E getFirst() {
        // Same check.
        return required(peekFirst());
    // End of the method getFirst.
    }

    // This replaces a promised method.
    @Override
    // Looks at the back, complaining if empty.
    public E getLast() {
        // Same check.
        return required(peekLast());
    // End of the method getLast.
    }

    // This replaces a promised method.
    @Override
    // Queue-style removal from the front.
    public E poll() {
        // Null if empty.
        return pollFirst();
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Removes the front item.
    public E remove() {
        // Error if empty.
        return removeFirst();
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Stack-style removal from the top (front).
    public E pop() {
        // Error if empty.
        return removeFirst();
    // End of the method pop.
    }

    // This replaces a promised method.
    @Override
    // Looks at the front.
    public E peek() {
        // Null if empty.
        return peekFirst();
    // End of the method peek.
    }

    // This replaces a promised method.
    @Override
    // Looks at the front, strictly.
    public E element() {
        // Error if empty.
        return getFirst();
    // End of the method element.
    }

    // This replaces a promised method.
    @Override
    // Removes the first matching item.
    public boolean remove(Object value) {
        // Reuse the method below.
        return removeFirstOccurrence(value);
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Searches from the front and removes the first match.
    public boolean removeFirstOccurrence(Object value) {
        // Null is never stored, so only search for real values.
        if (value != null) {
            // Check each position from front to back.
            for (int i = 0; i < size; i++) {
                // If this item equals the one we want...
                if (value.equals(at(i))) {
                    // remove it,
                    removeAt(i);
                    // and report success.
                    return true;
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the if block.
        }
        // Nothing matched.
        return false;
    // End of the method removeFirstOccurrence.
    }

    // This replaces a promised method.
    @Override
    // Searches from the back and removes the last match.
    public boolean removeLastOccurrence(Object value) {
        // Only search for real values.
        if (value != null) {
            // Check positions from back to front.
            for (int i = size - 1; i >= 0; i--) {
                // If it matches...
                if (value.equals(at(i))) {
                    // remove it,
                    removeAt(i);
                    // and report success.
                    return true;
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the if block.
        }
        // Nothing matched.
        return false;
    // End of the method removeLastOccurrence.
    }

    // This replaces a promised method.
    @Override
    // Removes every item that passes a test (filter).
    public boolean removeIf(Predicate<? super E> filter) {
        // The test must be given.
        Objects.requireNonNull(filter);
        // Remember the change count.
        int expected = modCount;
        // A row of true/false marks: which items to throw away.
        boolean[] doomed = new boolean[size];
        // Look at each item.
        for (int i = 0; i < doomed.length; i++) {
            // Run the test and record the answer.
            doomed[i] = filter.test(at(i));
        // End of the loop.
        }
        // If the test itself changed the deque...
        if (expected != modCount) {
            // stop with an error.
            throw new ConcurrentModificationException();
        // End of the if block.
        }
        // Count of items we are keeping.
        int kept = 0;
        // Go through again.
        for (int i = 0; i < doomed.length; i++) {
            // If this item is kept...
            if (!doomed[i]) {
                // slide it forward to close any gaps.
                elements[slot(kept++)] = elements[slot(i)];
            // End of the if block.
            }
        // End of the loop.
        }
        // The boxes after the kept items are leftovers.
        for (int i = kept; i < size; i++) {
            // Empty them.
            elements[slot(i)] = null;
        // End of the loop.
        }
        // Did we remove anything?
        boolean changed = kept != size;
        // If so...
        if (changed) {
            // update the count,
            size = kept;
            // and note the change.
            modCount++;
        // End of the if block.
        }
        // Tell the caller.
        return changed;
    // End of the method removeIf.
    }

    // This replaces a promised method.
    @Override
    // Removes all items that appear in another group.
    public boolean removeAll(Collection<?> collection) {
        // That group must exist.
        Objects.requireNonNull(collection);
        // Test each item with "is it in there?".
        return removeIf(collection::contains);
    // End of the method removeAll.
    }

    // This replaces a promised method.
    @Override
    // Keeps only items that appear in another group.
    public boolean retainAll(Collection<?> collection) {
        // That group must exist.
        Objects.requireNonNull(collection);
        // Remove items NOT found there.
        return removeIf(element -> !collection.contains(element));
    // End of the method retainAll.
    }

    // This replaces a promised method.
    @Override
    // Empties the deque.
    public void clear() {
        // Only if it has something.
        if (size != 0) {
            // Wipe every box.
            java.util.Arrays.fill(elements, null);
            // Reset the front to the start.
            head = 0;
            // No items left.
            size = 0;
            // Note the change.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Gives an iterator, a helper that hands out items one by one.
    public Iterator<E> iterator() {
        // false means front to back.
        return new Cursor(false);
    // End of the method iterator.
    }

    // This replaces a promised method.
    @Override
    // An iterator that goes backwards.
    public Iterator<E> descendingIterator() {
        // true means back to front.
        return new Cursor(true);
    // End of the method descendingIterator.
    }

    // This replaces a promised method.
    @Override
    // Silence a type warning.
    @SuppressWarnings("unchecked")
    // Makes a copy of the deque.
    public ArrayDeque<E> clone() {
        // Try to copy.
        try {
            // Ask Java for a basic copy of this object.
            ArrayDeque<E> copy = (ArrayDeque<E>) super.clone();
            // Give the copy its own array so changes don't affect the original.
            copy.elements = elements.clone();
            // Return the copy.
            return copy;
        // This error should never happen because we allow cloning.
        } catch (CloneNotSupportedException exception) {
            // If it somehow does, crash loudly.
            throw new AssertionError(exception);
        // End of the part that handles an error.
        }
    // End of the method clone.
    }

    // When saving, Java saves this stand-in object instead.
    private Object writeReplace() {
        // The stand-in holds a plain list of the items.
        return new Proxy(toArray());
    // End of the method writeReplace.
    }

    // Proxy is the small stand-in used for saving and loading.
    private static final class Proxy implements Serializable {
        // Its version number.
        private static final long serialVersionUID = 1L;
        // The saved items.
        private final Object[] items;

        // Builds the stand-in.
        private Proxy(Object[] items) {
            // Keep the items.
            this.items = items;
        // End of the method Proxy.
        }

        // Java calls this after loading, to turn the stand-in back into a deque.
        private Object readResolve() {
            // Make a new deque with enough room.
            ArrayDeque<Object> deque = new ArrayDeque<>(items.length);
            // For each saved item...
            for (Object item : items) {
                // add it to the back.
                deque.addLast(item);
            // End of the loop.
            }
            // Return the rebuilt deque.
            return deque;
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }

    // Turns "position in line" into the real box number.
    private int slot(int index) {
        // Count forward from the front.
        int position = head + index;
        // If that runs past the end, wrap around to the beginning.
        return position >= elements.length || position < 0 ? position - elements.length : position;
    // End of the method slot.
    }

    // Silence a type warning.
    @SuppressWarnings("unchecked")
    // Returns the item at a position in line.
    private E at(int index) {
        // Read its box and treat it as our item type.
        return (E) elements[slot(index)];
    // End of the method at.
    }

    // Makes the array bigger when it is full.
    private void ensureRoom() {
        // If there is still space...
        if (size < elements.length) {
            // do nothing.
            return;
        // End of the if block.
        }
        // Plan a bigger size: at least double, and at least 8 more.
        int capacity = elements.length + Math.max(elements.length, 8);
        // A negative number means it got too big for Java's whole numbers.
        if (capacity < 0) {
            // Use nearly the biggest size possible.
            capacity = Integer.MAX_VALUE - 8;
            // If even that is not enough...
            if (capacity <= size) {
                // report that the deque is too large.
                throw new IllegalStateException("Deque too large");
            // End of the if block.
            }
        // End of the if block.
        }
        // Make the new, bigger array.
        Object[] expanded = new Object[capacity];
        // Count of items from the front up to the end of the old array.
        int front = elements.length - head;
        // Copy that front part to the start of the new array.
        System.arraycopy(elements, head, expanded, 0, front);
        // Copy the wrapped-around part right after it.
        System.arraycopy(elements, 0, expanded, front, head);
        // Use the new array.
        elements = expanded;
        // The front is now box 0.
        head = 0;
    // End of the method ensureRoom.
    }

    // Removes the item at a position and closes the gap.
    private void removeAt(int index) {
        // If it is in the front half, shifting the front items is less work.
        if (index < size / 2) {
            // From that spot back toward the front...
            for (int i = index; i > 0; i--) {
                // move each earlier item up one.
                elements[slot(i)] = elements[slot(i - 1)];
            // End of the loop.
            }
            // Empty the old front box.
            elements[head] = null;
            // The front moves one step.
            head = slot(1);
        // Otherwise shift the back items.
        } else {
            // From that spot toward the back...
            for (int i = index; i < size - 1; i++) {
                // move each later item down one.
                elements[slot(i)] = elements[slot(i + 1)];
            // End of the loop.
            }
            // Empty the old last box.
            elements[slot(size - 1)] = null;
        // End of the else block.
        }
        // One item less.
        size--;
        // Note the change.
        modCount++;
    // End of the method removeAt.
    }

    // Helper that rejects a missing item. T is another stand-in type.
    private static <T> T required(T element) {
        // If there is nothing...
        if (element == null) {
            // report an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Otherwise give it back.
        return element;
    // End of the method required.
    }

    // The iterator class.
    private final class Cursor implements Iterator<E> {
        // Is it going backwards?
        private final boolean descending;
        // Position of the next item.
        private int cursor;
        // Position last given; -1 means none.
        private int lastReturned = -1;
        // Remember the change count.
        private int expectedModCount = modCount;

        // Builds the iterator.
        private Cursor(boolean descending) {
            // Save the direction.
            this.descending = descending;
            // Start at the back or the front.
            cursor = descending ? size - 1 : 0;
        // End of the method Cursor.
        }

        // This replaces a promised method.
        @Override
        // Is there another item?
        public boolean hasNext() {
            // Check we have not passed the end in our direction.
            return descending ? cursor >= 0 : cursor < size;
        // End of the method hasNext.
        }

        // This replaces a promised method.
        @Override
        // Gives the next item.
        public E next() {
            // If the deque changed unexpectedly...
            if (expectedModCount != modCount) {
                // stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // If nothing is left...
            if (!hasNext()) {
                // report an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Remember which position we are giving.
            lastReturned = cursor;
            // Step to the following position.
            cursor += descending ? -1 : 1;
            // Return the item.
            return at(lastReturned);
        // End of the method next.
        }

        // This replaces a promised method.
        @Override
        // Removes the item just given.
        public void remove() {
            // If there is none...
            if (lastReturned < 0) {
                // report an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // If the deque changed unexpectedly...
            if (expectedModCount != modCount) {
                // stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Remove it.
            removeAt(lastReturned);
            // Going forward, later items slid down...
            if (!descending) {
                // so step the position back.
                cursor = lastReturned;
            // End of the if block.
            }
            // Block removing twice.
            lastReturned = -1;
            // Accept our own change.
            expectedModCount = modCount;
        // End of the method remove.
        }
    // End of the class Cursor.
    }
// End of the class ArrayDeque.
}
