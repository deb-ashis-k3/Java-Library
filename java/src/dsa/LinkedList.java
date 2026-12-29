// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made IOException from Java so we can use it here.
import java.io.IOException;
// Borrow the ready-made ObjectInputStream from Java so we can use it here.
import java.io.ObjectInputStream;
// Borrow the ready-made ObjectOutputStream from Java so we can use it here.
import java.io.ObjectOutputStream;
// Borrow the ready-made AbstractSequentialList from Java so we can use it here.
import java.util.AbstractSequentialList;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Deque from Java so we can use it here.
import java.util.Deque;
// Borrow the ready-made ListIterator from Java so we can use it here.
import java.util.ListIterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;

// Make our own list class. E is a generic: a stand-in for whatever type of item you choose. It builds on Java's half-made "walk one by one" list.
public class LinkedList<E> extends AbstractSequentialList<E>
        // It also works as a deque (a line you can use from both ends), can be copied, and can be saved to a file.
        implements Deque<E>, Cloneable, Serializable {
    // A version number Java checks when it loads a saved list.
    private static final long serialVersionUID = 1L;

    // A Node is one box in a chain: it holds an item and links to its neighbours.
    private static final class Node<E> {
        // The thing stored in this box.
        private E item;
        // A link to the box after this one (null means there is none).
        private Node<E> next;
        // A link to the box before this one (null means there is none).
        private Node<E> previous;

        // A constructor builds a new box from the box before it, its item and the box after it.
        private Node(Node<E> previous, E item, Node<E> next) {
            // Remember the box before.
            this.previous = previous;
            // Remember the item.
            this.item = item;
            // Remember the box after.
            this.next = next;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The front box of the chain; "transient" means Java does not save this field automatically.
    private transient Node<E> first;
    // The back box of the chain, so we can reach the end quickly.
    private transient Node<E> last;
    // How many items are in the list.
    private int size;

    // Build an empty list.
    public LinkedList() {
    // End of the method LinkedList.
    }

    // Build a list that starts with all the items of another collection.
    public LinkedList(Collection<? extends E> collection) {
        // A loop repeats code; this one visits each item of the collection.
        for (E element : collection) {
            // Add the item at the back.
            linkLast(element);
        // End of the loop.
        }
    // End of the method LinkedList.
    }

    // @Override means we are replacing a method that was promised by a parent type.
    @Override
    // Tell how many items there are.
    public int size() {
        // Give back the count.
        return size;
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // Add an item to the front.
    public void addFirst(E element) {
        // Join a new box in at the front.
        linkFirst(element);
    // End of the method addFirst.
    }

    // This replaces a promised method.
    @Override
    // Add an item to the back.
    public void addLast(E element) {
        // Join a new box in at the back.
        linkLast(element);
    // End of the method addLast.
    }

    // This replaces a promised method.
    @Override
    // Offer an item to the front and answer whether it was accepted.
    public boolean offerFirst(E element) {
        // Join a new box in at the front.
        linkFirst(element);
        // true means it worked; this list never says no.
        return true;
    // End of the method offerFirst.
    }

    // This replaces a promised method.
    @Override
    // Offer an item to the back and answer whether it was accepted.
    public boolean offerLast(E element) {
        // Join a new box in at the back.
        linkLast(element);
        // true means it worked.
        return true;
    // End of the method offerLast.
    }

    // This replaces a promised method.
    @Override
    // Look at the first item without removing it.
    public E getFirst() {
        // No front box means the list is empty.
        if (first == null) {
            // Throw an error (stop and complain) because there is nothing to give.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Give back the front item.
        return first.item;
    // End of the method getFirst.
    }

    // This replaces a promised method.
    @Override
    // Look at the last item without removing it.
    public E getLast() {
        // No back box means the list is empty.
        if (last == null) {
            // Throw an error because there is nothing to give.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Give back the back item.
        return last.item;
    // End of the method getLast.
    }

    // This replaces a promised method.
    @Override
    // Peek at the front item, gently.
    public E peekFirst() {
        // If empty give null, else the front item ("a ? b : c" means: if a then b, otherwise c).
        return first == null ? null : first.item;
    // End of the method peekFirst.
    }

    // This replaces a promised method.
    @Override
    // Peek at the last item, gently.
    public E peekLast() {
        // If empty give null, else the back item.
        return last == null ? null : last.item;
    // End of the method peekLast.
    }

    // This replaces a promised method.
    @Override
    // Take the first item out.
    public E removeFirst() {
        // Is the list empty?
        if (first == null) {
            // Throw an error because there is nothing to remove.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Unhook the front box and give back its item.
        return unlink(first);
    // End of the method removeFirst.
    }

    // This replaces a promised method.
    @Override
    // Take the last item out.
    public E removeLast() {
        // Is the list empty?
        if (last == null) {
            // Throw an error because there is nothing to remove.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Unhook the back box and give back its item.
        return unlink(last);
    // End of the method removeLast.
    }

    // This replaces a promised method.
    @Override
    // Take the first item out, without errors.
    public E pollFirst() {
        // If empty give null, else unhook the front box.
        return first == null ? null : unlink(first);
    // End of the method pollFirst.
    }

    // This replaces a promised method.
    @Override
    // Take the last item out, without errors.
    public E pollLast() {
        // If empty give null, else unhook the back box.
        return last == null ? null : unlink(last);
    // End of the method pollLast.
    }

    // This replaces a promised method.
    @Override
    // Remove the first copy of a value, searching from the front.
    public boolean removeFirstOccurrence(Object value) {
        // Walk box by box from front to back.
        for (Node<E> node = first; node != null; node = node.next) {
            // Is this box holding the value we want?
            if (equalsValue(value, node.item)) {
                // Yes, so unhook it.
                unlink(node);
                // true: we removed something.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // false: the value was not found.
        return false;
    // End of the method removeFirstOccurrence.
    }

    // This replaces a promised method.
    @Override
    // Remove the last copy of a value, searching from the back.
    public boolean removeLastOccurrence(Object value) {
        // Walk box by box from back to front.
        for (Node<E> node = last; node != null; node = node.previous) {
            // Is this box holding the value we want?
            if (equalsValue(value, node.item)) {
                // Yes, so unhook it.
                unlink(node);
                // true: we removed something.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // false: the value was not found.
        return false;
    // End of the method removeLastOccurrence.
    }

    // This replaces a promised method.
    @Override
    // Offer an item, queue style: join at the back of the line.
    public boolean offer(E element) {
        // Use the add-to-back method.
        return offerLast(element);
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Remove the item at the head of the line.
    public E remove() {
        // Same as removing the first item.
        return removeFirst();
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Take the head of the line, or null if empty.
    public E poll() {
        // Same as polling the first item.
        return pollFirst();
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Look at the head of the line; error if empty.
    public E element() {
        // Same as getting the first item.
        return getFirst();
    // End of the method element.
    }

    // This replaces a promised method.
    @Override
    // Look at the head of the line; null if empty.
    public E peek() {
        // Same as peeking at the first item.
        return peekFirst();
    // End of the method peek.
    }

    // This replaces a promised method.
    @Override
    // Push onto the top, using the list like a stack (a pile of plates).
    public void push(E element) {
        // The top of the pile is the front of the list.
        addFirst(element);
    // End of the method push.
    }

    // This replaces a promised method.
    @Override
    // Take the top item off the pile.
    public E pop() {
        // Same as removing the first item.
        return removeFirst();
    // End of the method pop.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator (a finger that points at items one at a time) that goes from back to front.
    public java.util.Iterator<E> descendingIterator() {
        // Create that iterator right here.
        return new java.util.Iterator<E>() {
            // Start a normal list iterator just past the last item.
            private final ListIterator<E> iterator = listIterator(size);

            // This replaces a promised method.
            @Override
            // Is there another item going backwards?
            public boolean hasNext() {
                // Yes, if the inner iterator has something before it.
                return iterator.hasPrevious();
            // End of the method hasNext.
            }

            // This replaces a promised method.
            @Override
            // Give the next item going backwards.
            public E next() {
                // Step the inner iterator one place back.
                return iterator.previous();
            // End of the method next.
            }

            // This replaces a promised method.
            @Override
            // Remove the item just given out.
            public void remove() {
                // Let the inner iterator do the removing.
                iterator.remove();
            // End of the method remove.
            }
        // End of this small class that was written in place.
        };
    // End of the method descendingIterator.
    }

    // This replaces a promised method.
    @Override
    // Insert an item at a chosen position (index 0 is the front).
    public void add(int index, E element) {
        // Stop with an error if the position is impossible.
        checkPositionIndex(index);
        // Is the position right at the end?
        if (index == size) {
            // Then just add it at the back.
            linkLast(element);
        // Otherwise it goes somewhere earlier.
        } else {
            // Find the box now at that position and slip the new one in before it.
            linkBefore(element, node(index));
        // End of the else block.
        }
    // End of the method add.
    }

    // This replaces a promised method.
    @Override
    // Insert many items starting at a position. "? extends E" means E or a more special kind of E.
    public boolean addAll(int index, Collection<? extends E> collection) {
        // Stop with an error if the position is impossible.
        checkPositionIndex(index);
        // Copy the incoming items into an array (a numbered row of slots).
        Object[] incoming = collection.toArray();
        // Nothing to add?
        if (incoming.length == 0) {
            // false: the list did not change.
            return false;
        // End of the if block.
        }
        // The box that will come after the new items (none if adding at the end).
        Node<E> successor = index == size ? null : node(index);
        // The box that will come before the new items.
        Node<E> predecessor = successor == null ? last : successor.previous;
        // Go through the new items one by one.
        for (Object value : incoming) {
            // Tell Java not to warn us about the type change on the next line.
            @SuppressWarnings("unchecked")
            // Treat the plain object as type E.
            E element = (E) value;
            // Make a new box that points back to the previous box.
            Node<E> added = new Node<>(predecessor, element, null);
            // Is there no box before it?
            if (predecessor == null) {
                // Then the new box is the new front.
                first = added;
            // Otherwise there is a box before it.
            } else {
                // Make that box point forward to the new one.
                predecessor.next = added;
            // End of the else block.
            }
            // The new box is now the "previous" one for the next item.
            predecessor = added;
        // End of the loop.
        }
        // Did we add at the very end?
        if (successor == null) {
            // Then the last new box is the new back.
            last = predecessor;
        // Otherwise we added in the middle or front.
        } else {
            // Link the last new box forward to the old box.
            predecessor.next = successor;
            // Link the old box back to the last new box.
            successor.previous = predecessor;
        // End of the else block.
        }
        // Count the new items.
        size += incoming.length;
        // modCount counts changes, so iterators can notice the list changed.
        modCount++;
        // true: the list changed.
        return true;
    // End of the method addAll.
    }

    // This replaces a promised method.
    @Override
    // Empty the whole list.
    public void clear() {
        // Walk through every box.
        for (Node<E> node = first; node != null;) {
            // Save the next box before we cut the links.
            Node<E> next = node.next;
            // Forget the item.
            node.item = null;
            // Cut the forward link.
            node.next = null;
            // Cut the backward link.
            node.previous = null;
            // Move on to the saved box.
            node = next;
        // End of the loop.
        }
        // The list now has no front and no back.
        first = last = null;
        // Was there anything to remove?
        if (size != 0) {
            // Set the count to zero.
            size = 0;
            // Record that the list changed.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator that starts at a chosen position and can walk both ways.
    public ListIterator<E> listIterator(int index) {
        // Stop with an error if the position is impossible.
        checkPositionIndex(index);
        // Create our own iterator.
        return new LinkedListIterator(index);
    // End of the method listIterator.
    }

    // This replaces a promised method.
    @Override
    // Give a view that shows this same list back to front.
    public LinkedList<E> reversed() {
        // Careful: toArray() on this view returns an empty array, and addAll at a position above 0 throws an error.
        return new ReverseView(this);
    // End of the method reversed.
    }

    // This replaces a promised method.
    @Override
    // Copy the items into a new array. Careful: the backwards view inherits this and gets an empty array.
    public Object[] toArray() {
        // Make an array with one slot per item.
        Object[] result = new Object[size];
        // The next free slot number.
        int index = 0;
        // Walk the boxes from front to back.
        for (Node<E> node = first; node != null; node = node.next) {
            // Put the item in the slot, then move to the next slot (index++).
            result[index++] = node.item;
        // End of the loop.
        }
        // Give back the filled array.
        return result;
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Hide a Java warning about changing types.
    @SuppressWarnings("unchecked")
    // Copy the items into an array you supply; <T> is the array's item type.
    public <T> T[] toArray(T[] destination) {
        // Is your array too small?
        if (destination.length < size) {
            // Then build a bigger one of the same kind, using Java's reflection (making things while running).
            destination = (T[]) java.lang.reflect.Array.newInstance(
                    // Give it exactly enough slots.
                    destination.getClass().getComponentType(), size);
        // End of the if block.
        }
        // The next free slot number.
        int index = 0;
        // Look at the same array as a plain Object array so any item fits.
        Object[] result = destination;
        // Walk the boxes from front to back.
        for (Node<E> node = first; node != null; node = node.next) {
            // Put the item in the next slot.
            result[index++] = node.item;
        // End of the loop.
        }
        // Is there space left over?
        if (destination.length > size) {
            // Put null after the last item to mark where the list ends.
            destination[size] = null;
        // End of the if block.
        }
        // Give back the array.
        return destination;
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Make a copy of this list.
    public Object clone() {
        // A new list with the same items (the items themselves are not copied).
        return new LinkedList<>(this);
    // End of the method clone.
    }

    // Custom saving: Java calls this when writing the list to a file; it may fail with an input/output error.
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields, such as size.
        output.defaultWriteObject();
        // Walk through every box.
        for (Node<E> node = first; node != null; node = node.next) {
            // Save each item in order.
            output.writeObject(node.item);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Custom loading: Java calls this when reading a saved list back.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the normal fields, such as size.
        input.defaultReadObject();
        // A negative size means the saved data is broken.
        if (size < 0) {
            // Stop with an error.
            throw new java.io.InvalidObjectException("Negative size: " + size);
        // End of the if block.
        }
        // Remember how many items to read.
        int elementCount = size;
        // Reset the count, because adding items will count them again.
        size = 0;
        // Repeat once for each saved item.
        for (int i = 0; i < elementCount; i++) {
            // Hide a type warning.
            @SuppressWarnings("unchecked")
            // Read one item back.
            E element = (E) input.readObject();
            // Add it at the back.
            linkLast(element);
        // End of the loop.
        }
        // A freshly loaded list starts with no recorded changes.
        modCount = 0;
    // End of the method readObject.
    }

    // Helper: put a new box at the front.
    private void linkFirst(E element) {
        // Remember the current front.
        Node<E> oldFirst = first;
        // Make a box with nothing before it and the old front after it.
        Node<E> added = new Node<>(null, element, oldFirst);
        // The new box is now the front.
        first = added;
        // Was the list empty?
        if (oldFirst == null) {
            // Then it is also the back.
            last = added;
        // Otherwise there was an old front.
        } else {
            // Make the old front point back to the new box.
            oldFirst.previous = added;
        // End of the else block.
        }
        // One more item.
        size++;
        // Record the change.
        modCount++;
    // End of the method linkFirst.
    }

    // Helper: put a new box at the back.
    private void linkLast(E element) {
        // Remember the current back.
        Node<E> oldLast = last;
        // Make a box with the old back before it and nothing after it.
        Node<E> added = new Node<>(oldLast, element, null);
        // The new box is now the back.
        last = added;
        // Was the list empty?
        if (oldLast == null) {
            // Then it is also the front.
            first = added;
        // Otherwise there was an old back.
        } else {
            // Make the old back point forward to the new box.
            oldLast.next = added;
        // End of the else block.
        }
        // One more item.
        size++;
        // Record the change.
        modCount++;
    // End of the method linkLast.
    }

    // Helper: put a new box just before a given box.
    private void linkBefore(E element, Node<E> successor) {
        // Find the box that is currently in front of it.
        Node<E> predecessor = successor.previous;
        // Make a box that sits between those two.
        Node<E> added = new Node<>(predecessor, element, successor);
        // The given box now points back to the new box.
        successor.previous = added;
        // Was there nothing before it?
        if (predecessor == null) {
            // Then the new box is the front.
            first = added;
        // Otherwise there was a box before.
        } else {
            // Make that box point forward to the new box.
            predecessor.next = added;
        // End of the else block.
        }
        // One more item.
        size++;
        // Record the change.
        modCount++;
    // End of the method linkBefore.
    }

    // Helper: unhook a box from the chain and give back its item.
    private E unlink(Node<E> node) {
        // Keep the item so we can return it.
        E element = node.item;
        // Note the box after.
        Node<E> next = node.next;
        // Note the box before.
        Node<E> previous = node.previous;
        // Is this the front box?
        if (previous == null) {
            // Then the next box becomes the front.
            first = next;
        // Otherwise there is a box before.
        } else {
            // Let it skip over this box.
            previous.next = next;
            // Cut this box's backward link.
            node.previous = null;
        // End of the else block.
        }
        // Is this the back box?
        if (next == null) {
            // Then the previous box becomes the back.
            last = previous;
        // Otherwise there is a box after.
        } else {
            // Let it point back past this box.
            next.previous = previous;
            // Cut this box's forward link.
            node.next = null;
        // End of the else block.
        }
        // Forget the item.
        node.item = null;
        // One item fewer.
        size--;
        // Record the change.
        modCount++;
        // Give back the removed item.
        return element;
    // End of the method unlink.
    }

    // Helper: find the box at a position.
    private Node<E> node(int index) {
        // Is it in the first half? (size >> 1 means size divided by 2.)
        if (index < (size >> 1)) {
            // Start at the front.
            Node<E> current = first;
            // Step forward index times.
            for (int i = 0; i < index; i++) {
                // Move to the next box.
                current = current.next;
            // End of the loop.
            }
            // We arrived.
            return current;
        // End of the if block.
        }
        // Otherwise start at the back, which is closer.
        Node<E> current = last;
        // Step backward until we reach the position.
        for (int i = size - 1; i > index; i--) {
            // Move to the previous box.
            current = current.previous;
        // End of the loop.
        }
        // We arrived.
        return current;
    // End of the method node.
    }

    // Helper: check a position used for inserting (size itself is allowed).
    private void checkPositionIndex(int index) {
        // Below zero or past the end is not allowed.
        if (index < 0 || index > size) {
            // Throw an error that explains the bad number.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkPositionIndex.
    }

    // Helper: compare two values safely, even if they are null (nothing).
    private static boolean equalsValue(Object left, Object right) {
        // If one is null both must be; otherwise ask equals() if they match.
        return left == null ? right == null : left.equals(right);
    // End of the method equalsValue.
    }

    // Our iterator: it remembers where it is in the list.
    private final class LinkedListIterator implements ListIterator<E> {
        // The box that next() will give.
        private Node<E> next;
        // The box given out most recently.
        private Node<E> lastReturned;
        // The position number of "next".
        private int nextIndex;
        // The change count we expect; a surprise means someone else changed the list.
        private int expectedModCount = modCount;

        // Build an iterator starting at a position.
        private LinkedListIterator(int index) {
            // Find the starting box (none if starting at the end).
            next = index == size ? null : node(index);
            // Remember the starting position.
            nextIndex = index;
        // End of the method LinkedListIterator.
        }

        // This replaces a promised method.
        @Override
        // Is there an item ahead?
        public boolean hasNext() {
            // Yes if we have not reached the end.
            return nextIndex < size;
        // End of the method hasNext.
        }

        // This replaces a promised method.
        @Override
        // Give the item ahead and step forward.
        public E next() {
            // Make sure nobody else changed the list.
            checkForComodification();
            // Nothing ahead?
            if (!hasNext()) {
                // Throw an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Remember the box we are giving out.
            lastReturned = next;
            // Move the finger forward.
            next = next.next;
            // Position goes up by one.
            nextIndex++;
            // Give back the item.
            return lastReturned.item;
        // End of the method next.
        }

        // This replaces a promised method.
        @Override
        // Is there an item behind?
        public boolean hasPrevious() {
            // Yes if we are not at the very start.
            return nextIndex > 0;
        // End of the method hasPrevious.
        }

        // This replaces a promised method.
        @Override
        // Step backward and give that item.
        public E previous() {
            // Make sure nobody else changed the list.
            checkForComodification();
            // Nothing behind?
            if (!hasPrevious()) {
                // Throw an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Move back one box; from the end, that is the last box.
            next = next == null ? last : next.previous;
            // Remember the box we are giving out.
            lastReturned = next;
            // Position goes down by one.
            nextIndex--;
            // Give back the item.
            return lastReturned.item;
        // End of the method previous.
        }

        // This replaces a promised method.
        @Override
        // Tell the position of the item ahead.
        public int nextIndex() {
            // Give the number.
            return nextIndex;
        // End of the method nextIndex.
        }

        // This replaces a promised method.
        @Override
        // Tell the position of the item behind.
        public int previousIndex() {
            // One less than the next position.
            return nextIndex - 1;
        // End of the method previousIndex.
        }

        // This replaces a promised method.
        @Override
        // Remove the item most recently given out.
        public void remove() {
            // Make sure nobody else changed the list.
            checkForComodification();
            // Was no item given out yet, or was it already removed?
            if (lastReturned == null) {
                // Throw an error: the request makes no sense now.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Note the box after the one we will remove.
            Node<E> lastNext = lastReturned.next;
            // Unhook that box.
            unlink(lastReturned);
            // Were we walking backward, so "next" is the removed box?
            if (next == lastReturned) {
                // Point "next" at the following box instead.
                next = lastNext;
            // Otherwise we were walking forward.
            } else {
                // Items shifted, so the position goes down by one.
                nextIndex--;
            // End of the else block.
            }
            // Nothing is left to remove until another step.
            lastReturned = null;
            // Expect the one change we just made.
            expectedModCount++;
        // End of the method remove.
        }

        // This replaces a promised method.
        @Override
        // Replace the item most recently given out.
        public void set(E element) {
            // Make sure nobody else changed the list.
            checkForComodification();
            // Is there no such item?
            if (lastReturned == null) {
                // Throw an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Put the new item in that box.
            lastReturned.item = element;
        // End of the method set.
        }

        // This replaces a promised method.
        @Override
        // Insert an item where the iterator is.
        public void add(E element) {
            // Make sure nobody else changed the list.
            checkForComodification();
            // After adding, there is nothing to remove or set.
            lastReturned = null;
            // Are we at the end?
            if (next == null) {
                // Add at the back.
                linkLast(element);
            // Otherwise we are before some box.
            } else {
                // Slip the new item in before it.
                linkBefore(element, next);
            // End of the else block.
            }
            // The position moves past the new item.
            nextIndex++;
            // Expect the one change we just made.
            expectedModCount++;
        // End of the method add.
        }

        // Helper: notice if the list was changed behind our back.
        private void checkForComodification() {
            // Do the change counts differ?
            if (expectedModCount != modCount) {
                // Stop with an error instead of giving wrong answers.
                throw new java.util.ConcurrentModificationException();
            // End of the if block.
            }
        // End of the method checkForComodification.
        }

    // End of the class LinkedListIterator.
    }

    // The backwards view. It is meant to use the original list's items, but is also a LinkedList with its own empty fields.
    private final class ReverseView extends LinkedList<E> {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The real list we are looking at.
        private final LinkedList<E> backing;

        // Build a view of a given list.
        private ReverseView(LinkedList<E> backing) {
            // Remember that list.
            this.backing = backing;
        // End of the method ReverseView.
        }

        // This replaces a promised method.
        @Override
        // Tell how many items there are.
        public int size() {
            // Ask the real list.
            return backing.size();
        // End of the method size.
        }

        // This replaces a promised method.
        @Override
        // Get the item at a position, counting from the back.
        public E get(int index) {
            // Make sure the position exists (this check belongs to, and measures, the real list).
            checkElementIndex(index);
            // Turn the position around and ask the real list.
            return backing.get(size() - 1 - index);
        // End of the method get.
        }

        // This replaces a promised method.
        @Override
        // Replace the item at a mirrored position.
        public E set(int index, E element) {
            // Make sure the position exists in the real list.
            checkElementIndex(index);
            // Change the matching item in the real list.
            return backing.set(size() - 1 - index, element);
        // End of the method set.
        }

        // This replaces a promised method.
        @Override
        // Insert at a mirrored position.
        public void add(int index, E element) {
            // Make sure the position is allowed for inserting.
            checkPositionIndex(index);
            // Insert into the real list at the mirrored spot.
            backing.add(size() - index, element);
        // End of the method add.
        }

        // This replaces a promised method.
        @Override
        // Remove at a mirrored position.
        public E remove(int index) {
            // Make sure the position exists.
            checkElementIndex(index);
            // Remove the matching item from the real list.
            return backing.remove(size() - 1 - index);
        // End of the method remove.
        }

        // This replaces a promised method.
        @Override
        // Empty the list.
        public void clear() {
            // Clear the real list.
            backing.clear();
        // End of the method clear.
        }

        // This replaces a promised method.
        @Override
        // Give an iterator for the backwards view.
        public ListIterator<E> listIterator(int index) {
            // Make sure the starting position is allowed.
            checkPositionIndex(index);
            // Create the iterator right here.
            return new ListIterator<E>() {
                // The current position.
                private int cursor = index;
                // The position given out last; -1 means none.
                private int lastReturned = -1;

                // This replaces a promised method.
                @Override
                // Is there an item ahead?
                public boolean hasNext() {
                    // Yes if we are before the end.
                    return cursor < size();
                // End of the method hasNext.
                }

                // This replaces a promised method.
                @Override
                // Give the item ahead.
                public E next() {
                    // Nothing ahead?
                    if (!hasNext()) {
                        // Throw an error.
                        throw new NoSuchElementException();
                    // End of the if block.
                    }
                    // Remember which position we give out.
                    lastReturned = cursor;
                    // Get that item, then move forward (cursor++ adds 1 after using it).
                    return get(cursor++);
                // End of the method next.
                }

                // This replaces a promised method.
                @Override
                // Is there an item behind?
                public boolean hasPrevious() {
                    // Yes if we are past the start.
                    return cursor > 0;
                // End of the method hasPrevious.
                }

                // This replaces a promised method.
                @Override
                // Step back and give that item.
                public E previous() {
                    // Nothing behind?
                    if (!hasPrevious()) {
                        // Throw an error.
                        throw new NoSuchElementException();
                    // End of the if block.
                    }
                    // Move back one (--cursor subtracts first) and remember it.
                    lastReturned = --cursor;
                    // Get that item.
                    return get(cursor);
                // End of the method previous.
                }

                // This replaces a promised method.
                @Override
                // Tell the position ahead.
                public int nextIndex() {
                    // Give the number.
                    return cursor;
                // End of the method nextIndex.
                }

                // This replaces a promised method.
                @Override
                // Tell the position behind.
                public int previousIndex() {
                    // One less than the current position.
                    return cursor - 1;
                // End of the method previousIndex.
                }

                // This replaces a promised method.
                @Override
                // Remove the item given out last.
                public void remove() {
                    // Was there none?
                    if (lastReturned < 0) {
                        // Throw an error.
                        throw new IllegalStateException();
                    // End of the if block.
                    }
                    // Ask the view to remove it ("ReverseView.this" means the outer view, not this iterator).
                    ReverseView.this.remove(lastReturned);
                    // Was the removed item behind us?
                    if (lastReturned < cursor) {
                        // Then our position slides back by one.
                        cursor--;
                    // End of the if block.
                    }
                    // Nothing to remove until the next step.
                    lastReturned = -1;
                // End of the method remove.
                }

                // This replaces a promised method.
                @Override
                // Replace the item given out last.
                public void set(E element) {
                    // Was there none?
                    if (lastReturned < 0) {
                        // Throw an error.
                        throw new IllegalStateException();
                    // End of the if block.
                    }
                    // Change it through the view.
                    ReverseView.this.set(lastReturned, element);
                // End of the method set.
                }

                // This replaces a promised method.
                @Override
                // Insert at the current position.
                public void add(E element) {
                    // Add through the view, then move past the new item.
                    ReverseView.this.add(cursor++, element);
                    // After adding there is nothing to remove or set.
                    lastReturned = -1;
                // End of the method add.
                }
            // End of this small class that was written in place.
            };
        // End of the method listIterator.
        }

        // This replaces a promised method.
        @Override
        // The front of the view...
        public void addFirst(E element) {
            // ...is the back of the real list.
            backing.addLast(element);
        // End of the method addFirst.
        }

        // This replaces a promised method.
        @Override
        // The back of the view...
        public void addLast(E element) {
            // ...is the front of the real list.
            backing.addFirst(element);
        // End of the method addLast.
        }

        // This replaces a promised method.
        @Override
        // Offer to the view's front.
        public boolean offerFirst(E element) {
            // That means offering to the real back.
            return backing.offerLast(element);
        // End of the method offerFirst.
        }

        // This replaces a promised method.
        @Override
        // Offer to the view's back.
        public boolean offerLast(E element) {
            // That means offering to the real front.
            return backing.offerFirst(element);
        // End of the method offerLast.
        }

        // This replaces a promised method.
        @Override
        // The view's first item...
        public E getFirst() {
            // ...is the real list's last item.
            return backing.getLast();
        // End of the method getFirst.
        }

        // This replaces a promised method.
        @Override
        // The view's last item...
        public E getLast() {
            // ...is the real list's first item.
            return backing.getFirst();
        // End of the method getLast.
        }

        // This replaces a promised method.
        @Override
        // Peek at the view's front.
        public E peekFirst() {
            // Peek at the real back.
            return backing.peekLast();
        // End of the method peekFirst.
        }

        // This replaces a promised method.
        @Override
        // Peek at the view's back.
        public E peekLast() {
            // Peek at the real front.
            return backing.peekFirst();
        // End of the method peekLast.
        }

        // This replaces a promised method.
        @Override
        // Remove the view's first item.
        public E removeFirst() {
            // Remove the real last item.
            return backing.removeLast();
        // End of the method removeFirst.
        }

        // This replaces a promised method.
        @Override
        // Remove the view's last item.
        public E removeLast() {
            // Remove the real first item.
            return backing.removeFirst();
        // End of the method removeLast.
        }

        // This replaces a promised method.
        @Override
        // Take the view's first item, or null.
        public E pollFirst() {
            // Take the real last item.
            return backing.pollLast();
        // End of the method pollFirst.
        }

        // This replaces a promised method.
        @Override
        // Take the view's last item, or null.
        public E pollLast() {
            // Take the real first item.
            return backing.pollFirst();
        // End of the method pollLast.
        }

        // This replaces a promised method.
        @Override
        // Remove the first match as seen in the view.
        public boolean removeFirstOccurrence(Object value) {
            // That is the last match in the real list.
            return backing.removeLastOccurrence(value);
        // End of the method removeFirstOccurrence.
        }

        // This replaces a promised method.
        @Override
        // Remove the last match as seen in the view.
        public boolean removeLastOccurrence(Object value) {
            // That is the first match in the real list.
            return backing.removeFirstOccurrence(value);
        // End of the method removeLastOccurrence.
        }

        // This replaces a promised method.
        @Override
        // Walk the view backwards.
        public java.util.Iterator<E> descendingIterator() {
            // Backwards of backwards is the normal direction.
            return backing.iterator();
        // End of the method descendingIterator.
        }

        // This replaces a promised method.
        @Override
        // Reverse the reversed view.
        public LinkedList<E> reversed() {
            // That is simply the original list.
            return backing;
        // End of the method reversed.
        }
    // End of the class ReverseView.
    }

    // Helper: check a position that must point at a real item.
    private void checkElementIndex(int index) {
        // It must be 0 or more and less than size.
        if (index < 0 || index >= size) {
            // Throw an error that explains the bad number.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkElementIndex.
    }
// End of the class LinkedList.
}
