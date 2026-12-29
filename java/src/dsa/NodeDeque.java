// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Lock from Java so we can use it here.
import java.util.concurrent.locks.Lock;
// Borrow the ready-made Consumer from Java so we can use it here.
import java.util.function.Consumer;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// A two-ended chain of boxes (a deque); each box knows its neighbours; E is a generic, a stand-in for the item type.
final class NodeDeque<E> {
    // A Node is one box in the chain.
    static final class Node<E> {
        // The value held in this box; "final" means it never changes.
        final E item;
        // Link to the box before this one.
        private Node<E> previous;
        // Link to the box after this one.
        private Node<E> next;
        // Becomes true once this box has been taken out of the chain.
        private boolean removed;

        // Constructor (the box maker).
        private Node(E item) {
            // Put the value in the box.
            this.item = item;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The front box of the chain (null means the chain is empty).
    private Node<E> first;
    // The back box of the chain.
    private Node<E> last;
    // How many boxes are in the chain.
    private int size;

    // Tell how many boxes there are.
    int size() {
        // Give back the count.
        return size;
    // End of the method size.
    }

    // Get the front box.
    Node<E> first() {
        // Give it back.
        return first;
    // End of the method first.
    }

    // Get the back box.
    Node<E> last() {
        // Give it back.
        return last;
    // End of the method last.
    }

    // Add a value at the front.
    Node<E> addFirst(E item) {
        // Make a new box for it.
        Node<E> node = new Node<>(item);
        // The old front now comes after the new box.
        node.next = first;
        // If the chain was empty...
        if (first == null) {
            // ...the new box is also the back.
            last = node;
        // Otherwise...
        } else {
            // ...tell the old front that the new box is before it.
            first.previous = node;
        // End of the else block.
        }
        // The new box is now the front.
        first = node;
        // Count one more.
        size++;
        // Give back the box so it can be removed later.
        return node;
    // End of the method addFirst.
    }

    // Add a value at the back.
    Node<E> addLast(E item) {
        // Make a new box for it.
        Node<E> node = new Node<>(item);
        // The old back now comes before the new box.
        node.previous = last;
        // If the chain was empty...
        if (last == null) {
            // ...the new box is also the front.
            first = node;
        // Otherwise...
        } else {
            // ...link the old back to the new box.
            last.next = node;
        // End of the else block.
        }
        // The new box is now the back.
        last = node;
        // Count one more.
        size++;
        // Give back the box.
        return node;
    // End of the method addLast.
    }

    // Take a box out of the chain and return its value.
    E remove(Node<E> node) {
        // If it was already taken out...
        if (node.removed) {
            // ...do nothing more, just give its value.
            return node.item;
        // End of the if block.
        }
        // If there is no box before it, it was the front...
        if (node.previous == null) {
            // ...so the next box becomes the front.
            first = node.next;
        // Otherwise...
        } else {
            // ...make the box before skip over it.
            node.previous.next = node.next;
        // End of the else block.
        }
        // If there is no box after it, it was the back...
        if (node.next == null) {
            // ...so the previous box becomes the back.
            last = node.previous;
        // Otherwise...
        } else {
            // ...make the box after point back past it.
            node.next.previous = node.previous;
        // End of the else block.
        }
        // Mark it as removed; its own links are kept so a walker standing on it can move on.
        node.removed = true;
        // Count one fewer.
        size--;
        // Give back its value.
        return node.item;
    // End of the method remove.
    }

    // Search for a box whose value (seen through "view", a small converting function) equals target.
    Node<E> find(Object target, Function<E, ?> view, boolean descending) {
        // Walk the chain (a loop), starting at the back if descending, else at the front; stop when we fall off the end.
        for (Node<E> node = descending ? last : first; node != null; node = descending ? node.previous : node.next) {
            // Does this box's value match?
            if (target.equals(view.apply(node.item))) {
                // Then give back this box.
                return node;
            // End of the if block.
            }
        // End of the loop.
        }
        // Nothing matched.
        return null;
    // End of the method find.
    }

    // Copy all values into an array (a row of boxes), front to back.
    Object[] toArray(Function<E, ?> view) {
        // Make an array with one slot per box.
        Object[] result = new Object[size];
        // The next slot to fill.
        int index = 0;
        // Walk the chain from front to back.
        for (Node<E> node = first; node != null; node = node.next) {
            // Copy the converted value and move to the next slot.
            result[index++] = view.apply(node.item);
        // End of the loop.
        }
        // Give back the array.
        return result;
    // End of the method toArray.
    }

    // Make an iterator (a walker that visits one item at a time); it uses the lock (only one thread, or worker, may hold it) for safety.
    <T> Iterator<T> iterator(Lock lock, boolean descending, Function<E, T> view, Consumer<Node<E>> remover) {
        // Create the walker object right here.
        return new Iterator<T>() {
            // The box the walker will visit next.
            private Node<E> next;
            // The box it visited last, needed for remove().
            private Node<E> lastReturned;

            // This block runs once, when the walker is created.
            {
                // Take the lock.
                lock.lock();
                // "try" makes sure we give the lock back.
                try {
                    // Start at the back if walking backwards, otherwise at the front.
                    next = descending ? last : first;
                // This part always runs.
                } finally {
                    // Give the lock back.
                    lock.unlock();
                // End of the part that always runs.
                }
            // End of this block.
            }

            // This label says we are replacing a method the Iterator type requires.
            @Override
            // Is there another item?
            public boolean hasNext() {
                // Yes if we still have a box to visit.
                return next != null;
            // End of the method hasNext.
            }

            // Replacing a required method.
            @Override
            // Return the next item and step forward.
            public T next() {
                // Take the lock.
                lock.lock();
                // Start the protected work.
                try {
                    // If nothing is left...
                    if (next == null) {
                        // ...report an error.
                        throw new NoSuchElementException();
                    // End of the if block.
                    }
                    // Remember the box we are about to return.
                    lastReturned = next;
                    // Start stepping (this loop always runs at least once).
                    do {
                        // Move to the neighbour in our walking direction.
                        next = descending ? next.previous : next.next;
                    // Keep stepping past boxes that have been removed.
                    } while (next != null && next.removed);
                    // Give back the converted value of the remembered box.
                    return view.apply(lastReturned.item);
                // Always run the clean-up.
                } finally {
                    // Give the lock back.
                    lock.unlock();
                // End of the part that always runs.
                }
            // End of the method next.
            }

            // Replacing a required method.
            @Override
            // Remove the item most recently returned.
            public void remove() {
                // If next() has not been called, or we already removed it...
                if (lastReturned == null) {
                    // ...that is an error.
                    throw new IllegalStateException();
                // End of the if block.
                }
                // Take the lock.
                lock.lock();
                // Start the protected work.
                try {
                    // Only if nobody removed it already...
                    if (!lastReturned.removed) {
                        // ...ask the owner's remover to take it out.
                        remover.accept(lastReturned);
                    // End of the if block.
                    }
                    // Forget it, so it cannot be removed twice.
                    lastReturned = null;
                // Always run the clean-up.
                } finally {
                    // Give the lock back.
                    lock.unlock();
                // End of the part that always runs.
                }
            // End of the method remove.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }
// End of the class NodeDeque.
}
