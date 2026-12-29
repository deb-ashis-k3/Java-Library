// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractCollection from Java so we can use it here.
import java.util.AbstractCollection;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Deque from Java so we can use it here.
import java.util.Deque;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made ReentrantLock from Java so we can use it here.
import java.util.concurrent.locks.ReentrantLock;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// A deque (say "deck") is a line where you can add or take items at both ends. Many threads (helpers running code at once) may share it. <E> is a generic: any item type.
public class ConcurrentLinkedDeque<E> extends AbstractCollection<E> implements Deque<E>, Serializable {
    // A version number used when saving the object to a file.
    private static final long serialVersionUID = 1L;

    // The items are kept in a linked chain; transient means this field is not saved directly.
    private final transient NodeDeque<E> items = new NodeDeque<>();
    // A lock is like a single key: only the thread holding it may touch the items. So this version takes turns instead of being lock-free.
    private final transient ReentrantLock lock = new ReentrantLock();

    // Make an empty deque.
    public ConcurrentLinkedDeque() {
    // End of the method ConcurrentLinkedDeque.
    }

    // Make a deque that starts with the items of another collection.
    public ConcurrentLinkedDeque(Collection<? extends E> collection) {
        // A loop: go through each item.
        for (E element : collection) {
            // Add it at the back, keeping the order.
            addLast(element);
        // End of the loop.
        }
    // End of the method ConcurrentLinkedDeque.
    }

    // Shared helper that adds an item at the front or the back.
    private boolean insert(E element, boolean front) {
        // Refuse null (an empty "nothing" item).
        Objects.requireNonNull(element);
        // Take the lock before changing anything.
        lock.lock();
        // try: run this, and always reach the finally part afterwards.
        try {
            // Should it go at the front?
            if (front) {
                // Add at the front.
                items.addFirst(element);
            // Otherwise it goes at the back.
            } else {
                // Add at the back.
                items.addLast(element);
            // End of the else block.
            }
            // Report success.
            return true;
        // finally runs whatever happens.
        } finally {
            // Give the lock back so other threads can work.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method insert.
    }

    // Shared helper that takes an item out of one end.
    private E extract(boolean front) {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Pick the first or last node (a link in the chain that holds one item).
            NodeDeque.Node<E> node = front ? items.first() : items.last();
            // If the deque is empty give null; otherwise unhook the node and give its item.
            return node == null ? null : items.remove(node);
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method extract.
    }

    // Shared helper that looks at one end without removing.
    private E inspect(boolean front) {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Pick the first or last node.
            NodeDeque.Node<E> node = front ? items.first() : items.last();
            // Give its item, or null if there is none.
            return node == null ? null : node.item;
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method inspect.
    }

    // Shared helper that removes one matching item, searching from the front or the back.
    private boolean removeOccurrence(Object value, boolean descending) {
        // Was nothing (null) asked for?
        if (value == null) {
            // The deque never holds null, so nothing to remove.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Search for a node with an equal item; Function.identity() means compare the item just as it is.
            NodeDeque.Node<E> node = items.find(value, Function.identity(), descending);
            // Not found?
            if (node == null) {
                // Answer false.
                return false;
            // End of the if block.
            }
            // Unhook the found node.
            items.remove(node);
            // Answer true: something was removed.
            return true;
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method removeOccurrence.
    }

    // Helper that insists there really is an item.
    private static <T> T required(T element) {
        // If there is none...
        if (element == null) {
            // ...throw an error saying so.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Otherwise give it back.
        return element;
    // End of the method required.
    }

    // addFirst: put an item at the front.
    @Override public void addFirst(E element) { insert(element, true); }
    // addLast: put an item at the back.
    @Override public void addLast(E element) { insert(element, false); }
    // offerFirst: add at the front and answer true.
    @Override public boolean offerFirst(E element) { return insert(element, true); }
    // offerLast: add at the back and answer true.
    @Override public boolean offerLast(E element) { return insert(element, false); }
    // pollFirst: take the front item, or null if empty.
    @Override public E pollFirst() { return extract(true); }
    // pollLast: take the back item, or null if empty.
    @Override public E pollLast() { return extract(false); }
    // removeFirst: take the front item, or raise an error if empty.
    @Override public E removeFirst() { return required(extract(true)); }
    // removeLast: take the back item, or raise an error if empty.
    @Override public E removeLast() { return required(extract(false)); }
    // peekFirst: look at the front item, or null.
    @Override public E peekFirst() { return inspect(true); }
    // peekLast: look at the back item, or null.
    @Override public E peekLast() { return inspect(false); }
    // getFirst: look at the front item, or raise an error.
    @Override public E getFirst() { return required(inspect(true)); }
    // getLast: look at the back item, or raise an error.
    @Override public E getLast() { return required(inspect(false)); }
    // Remove the first match, searching from the front.
    @Override public boolean removeFirstOccurrence(Object value) { return removeOccurrence(value, false); }
    // Remove the last match, searching from the back.
    @Override public boolean removeLastOccurrence(Object value) { return removeOccurrence(value, true); }
    // add puts the item at the back.
    @Override public boolean add(E element) { return offerLast(element); }
    // offer also puts the item at the back.
    @Override public boolean offer(E element) { return offerLast(element); }
    // poll takes from the front, like a queue (a waiting line).
    @Override public E poll() { return pollFirst(); }
    // remove takes from the front, with an error if empty.
    @Override public E remove() { return removeFirst(); }
    // peek looks at the front.
    @Override public E peek() { return peekFirst(); }
    // element looks at the front, with an error if empty.
    @Override public E element() { return getFirst(); }
    // push adds to the front, like a stack (a pile).
    @Override public void push(E element) { addFirst(element); }
    // pop takes from the front.
    @Override public E pop() { return removeFirst(); }
    // remove(value) removes the first matching item.
    @Override public boolean remove(Object value) { return removeFirstOccurrence(value); }

    // @Override means this replaces a parent's method.
    @Override
    // size tells how many items there are.
    public int size() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Give the count.
            return items.size();
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method size.
    }

    // Replaces the parent's version.
    @Override
    // contains asks: is this item inside?
    public boolean contains(Object value) {
        // Asked about null?
        if (value == null) {
            // It can never be inside.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // True if the search finds a matching node.
            return items.find(value, Function.identity(), false) != null;
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method contains.
    }

    // Replaces the parent's version.
    @Override
    // clear throws away every item.
    public void clear() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Keep going while anything is left.
            while (items.size() > 0) {
                // Remove the front item.
                items.remove(items.first());
            // End of the loop.
            }
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method clear.
    }

    // Replaces the parent's version.
    @Override
    // addAll adds every item of another collection.
    public boolean addAll(Collection<? extends E> collection) {
        // Is someone adding the deque to itself?
        if (collection == this) {
            // That makes no sense and could go on forever, so raise an error.
            throw new IllegalArgumentException("Cannot add a deque to itself");
        // End of the if block.
        }
        // Let the parent add the items one by one.
        return super.addAll(collection);
    // End of the method addAll.
    }

    // Replaces the parent's version.
    @Override
    // toArray copies the items into an array (a numbered row of boxes).
    public Object[] toArray() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Copy all items in order.
            return items.toArray(Function.identity());
        // Always do this at the end.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method toArray.
    }

    // Replaces the parent's version.
    @Override
    // Copy the items into an array of a chosen type.
    public <T> T[] toArray(T[] destination) {
        // A helper fills your array, or makes a bigger one if it is too small.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // Replaces the parent's version.
    @Override
    // An iterator hands out items one at a time.
    public Iterator<E> iterator() {
        // Walk front to back; items::remove is how the iterator deletes an item.
        return items.iterator(lock, false, Function.identity(), items::remove);
    // End of the method iterator.
    }

    // Replaces the parent's version.
    @Override
    // An iterator that walks backwards.
    public Iterator<E> descendingIterator() {
        // The true means: go from back to front.
        return items.iterator(lock, true, Function.identity(), items::remove);
    // End of the method descendingIterator.
    }

    // When saving to a file, Java calls this to choose what to save.
    private Object writeReplace() {
        // Save a simple stand-in (Proxy) holding a copy of the items.
        return new Proxy(toArray());
    // End of the method writeReplace.
    }

    // The stand-in object that actually gets saved.
    private static final class Proxy implements Serializable {
        // Its version number.
        private static final long serialVersionUID = 1L;
        // The saved items.
        private final Object[] items;

        // Build the stand-in from the items.
        private Proxy(Object[] items) {
            // Store them.
            this.items = items;
        // End of the method Proxy.
        }

        // After loading, Java calls this to swap the stand-in for the real thing.
        private Object readResolve() {
            // Build a new deque from the saved items.
            return new ConcurrentLinkedDeque<Object>(java.util.Arrays.asList(items));
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class ConcurrentLinkedDeque.
}
