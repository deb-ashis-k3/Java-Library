// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractQueue from Java so we can use it here.
import java.util.AbstractQueue;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made BlockingQueue from Java so we can use it here.
import java.util.concurrent.BlockingQueue;
// Borrow the ready-made TimeUnit from Java so we can use it here.
import java.util.concurrent.TimeUnit;
// Borrow the ready-made Condition from Java so we can use it here.
import java.util.concurrent.locks.Condition;
// Borrow the ready-made ReentrantLock from Java so we can use it here.
import java.util.concurrent.locks.ReentrantLock;

// A fixed-size waiting line (queue) shared by threads (workers); E is a generic, a stand-in for the item type.
public class ArrayBlockingQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    // A version number Java checks when loading a saved queue.
    private static final long serialVersionUID = 1L;

    // The most items the queue can hold.
    private final int capacity;
    // Should waiting threads be served in arrival order?
    private final boolean fair;
    // The items, kept in a double-ended queue; "transient" means automatic saving skips it.
    private final transient ArrayDeque<Cell<E>> items;
    // A lock: only one thread at a time may hold it, so the data stays correct.
    private final transient ReentrantLock lock;
    // A "waiting room" for threads that want an item while the queue is empty.
    private final transient Condition notEmpty;
    // A waiting room for threads that want space while the queue is full.
    private final transient Condition notFull;

    // Constructor (setup code) that takes only the size.
    public ArrayBlockingQueue(int capacity) {
        // Use the other constructor with fairness switched off.
        this(capacity, false);
    // End of the method ArrayBlockingQueue.
    }

    // Set up with a size and a fairness choice.
    public ArrayBlockingQueue(int capacity, boolean fair) {
        // A size of zero or less makes no sense...
        if (capacity <= 0) {
            // ...so throw an error.
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        // End of the if block.
        }
        // Remember the size.
        this.capacity = capacity;
        // Remember the fairness choice.
        this.fair = fair;
        // Make the storage.
        items = new ArrayDeque<>(capacity);
        // Make the lock.
        lock = new ReentrantLock(fair);
        // Make the "not empty" waiting room.
        notEmpty = lock.newCondition();
        // Make the "not full" waiting room.
        notFull = lock.newCondition();
    // End of the method ArrayBlockingQueue.
    }

    // Set up and also fill from a group of items.
    public ArrayBlockingQueue(int capacity, boolean fair, Collection<? extends E> collection) {
        // First do the normal setup.
        this(capacity, fair);
        // Loop (repeat) over each item.
        for (E element : collection) {
            // Empty (null) items are not allowed.
            Objects.requireNonNull(element);
            // If there is no room left...
            if (items.size() == capacity) {
                // ...throw an error.
                throw new IllegalArgumentException("Collection exceeds capacity");
            // End of the if block.
            }
            // Wrap the item in a Cell and add it at the back.
            items.addLast(new Cell<>(element));
        // End of the loop.
        }
    // End of the method ArrayBlockingQueue.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // Try to add an item without waiting.
    public boolean offer(E element) {
        // Null is not allowed.
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // "try" lets us be sure the lock is given back.
        try {
            // If full...
            if (items.size() == capacity) {
                // ...say no.
                return false;
            // End of the if block.
            }
            // Add it.
            enqueue(element);
            // Say yes.
            return true;
        // "finally" always runs...
        } finally {
            // ...so the lock is always released.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // Replaces an inherited method.
    @Override
    // Add an item, waiting as long as needed; waiting can be interrupted.
    public void put(E element) throws InterruptedException {
        // Null is not allowed.
        Objects.requireNonNull(element);
        // Take the lock, but allow being interrupted while waiting.
        lock.lockInterruptibly();
        // Protect the lock release.
        try {
            // While the queue is full...
            while (items.size() == capacity) {
                // ...sleep until space appears; the lock is let go while sleeping.
                notFull.await();
            // End of the loop.
            }
            // Add the item.
            enqueue(element);
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method put.
    }

    // Replaces an inherited method.
    @Override
    // Add an item, waiting only up to a time limit.
    public boolean offer(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Null is not allowed.
        Objects.requireNonNull(element);
        // Turn the time limit into nanoseconds (billionths of a second).
        long nanos = unit.toNanos(timeout);
        // Take the lock.
        lock.lockInterruptibly();
        // Protect the lock release.
        try {
            // While full...
            while (items.size() == capacity) {
                // ...if time has run out...
                if (nanos <= 0) {
                    // ...give up.
                    return false;
                // End of the if block.
                }
                // Sleep, and get back how much time is left.
                nanos = notFull.awaitNanos(nanos);
            // End of the loop.
            }
            // Add the item.
            enqueue(element);
            // Report success.
            return true;
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // Replaces an inherited method.
    @Override
    // Take the front item without waiting.
    public E poll() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Nothing if empty, else remove the front item; "? :" picks one of two choices.
            return items.isEmpty() ? null : dequeue();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // Replaces an inherited method.
    @Override
    // Take the front item, waiting until there is one.
    public E take() throws InterruptedException {
        // Take the lock, interruptible.
        lock.lockInterruptibly();
        // Protect the lock release.
        try {
            // While empty...
            while (items.isEmpty()) {
                // ...sleep until something arrives.
                notEmpty.await();
            // End of the loop.
            }
            // Remove and return the front item.
            return dequeue();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method take.
    }

    // Replaces an inherited method.
    @Override
    // Take an item, waiting up to a time limit.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // Time limit in nanoseconds.
        long nanos = unit.toNanos(timeout);
        // Take the lock.
        lock.lockInterruptibly();
        // Protect the lock release.
        try {
            // While empty...
            while (items.isEmpty()) {
                // ...if time is up...
                if (nanos <= 0) {
                    // ...return nothing.
                    return null;
                // End of the if block.
                }
                // Sleep and note the time left.
                nanos = notEmpty.awaitNanos(nanos);
            // End of the loop.
            }
            // Remove and return the front item.
            return dequeue();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // Replaces an inherited method.
    @Override
    // Look at the front item without removing it.
    public E peek() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Nothing if empty, else the front item.
            return items.isEmpty() ? null : items.peekFirst().item;
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method peek.
    }

    // Replaces an inherited method.
    @Override
    // How many items are waiting.
    public int size() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Return the count.
            return items.size();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method size.
    }

    // Replaces an inherited method.
    @Override
    // How much free space is left.
    public int remainingCapacity() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Size limit minus items held.
            return capacity - items.size();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remainingCapacity.
    }

    // Replaces an inherited method.
    @Override
    // Remove the first item equal to a value.
    public boolean remove(Object value) {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Find its Cell and remove it.
            boolean removed = items.removeFirstOccurrence(find(value));
            // If something was removed...
            if (removed) {
                // ...wake one thread waiting for space.
                notFull.signal();
            // End of the if block.
            }
            // Tell whether it worked.
            return removed;
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remove.
    }

    // Replaces an inherited method.
    @Override
    // Is this value in the queue?
    public boolean contains(Object value) {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Yes if we can find it.
            return find(value) != null;
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method contains.
    }

    // Replaces an inherited method.
    @Override
    // Empty the queue.
    public void clear() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Delete everything.
            items.clear();
            // Wake all threads waiting for space.
            notFull.signalAll();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method clear.
    }

    // Replaces an inherited method.
    @Override
    // Move all items into another collection.
    public int drainTo(Collection<? super E> destination) {
        // Call the version below with a huge limit.
        return drainTo(destination, Integer.MAX_VALUE);
    // End of the method drainTo.
    }

    // Replaces an inherited method.
    @Override
    // Move at most maxElements items into another collection.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must exist.
        Objects.requireNonNull(destination);
        // Moving into ourselves would never end...
        if (destination == this) {
            // ...so throw an error.
            throw new IllegalArgumentException("Cannot drain to itself");
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Count of items moved.
            int count = 0;
            // While under the limit and items remain...
            while (count < maxElements && !items.isEmpty()) {
                // ...copy the front item to the destination,
                destination.add(items.peekFirst().item);
                // then remove it from here.
                dequeue();
                // Count it.
                count++;
            // End of the loop.
            }
            // Return how many moved.
            return count;
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method drainTo.
    }

    // Replaces an inherited method.
    @Override
    // Copy the items into an array (a row of slots).
    public Object[] toArray() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Unwrap each Cell into its item and collect them.
            return items.stream().map(cell -> cell.item).toArray();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method toArray.
    }

    // Replaces an inherited method.
    @Override
    // Copy into an array of a chosen type; T is that type.
    public <T> T[] toArray(T[] destination) {
        // Let a helper fit the items into the given array.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // Replaces an inherited method.
    @Override
    // Give an iterator: a helper that hands out items one at a time.
    public Iterator<E> iterator() {
        // Will hold a copy of the Cells.
        Object[] cells;
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Copy the Cells.
            cells = items.toArray();
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
        // An iterator over that copy; remove() calls removeCell ("this::removeCell").
        Iterator<Cell<E>> snapshot = new SnapshotSupport<>(cells, this::removeCell);
        // A new iterator that unwraps each Cell.
        return new Iterator<E>() {
            // Replaces an inherited method.
            @Override
            // Are there more items?
            public boolean hasNext() {
                // Ask the copy.
                return snapshot.hasNext();
            // End of the method hasNext.
            }

            // Replaces an inherited method.
            @Override
            // Give the next item.
            public E next() {
                // Unwrap the next Cell.
                return snapshot.next().item;
            // End of the method next.
            }

            // Replaces an inherited method.
            @Override
            // Remove the last item given.
            public void remove() {
                // Let the copy's iterator handle it.
                snapshot.remove();
            // End of the method remove.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Remove one exact Cell from the real queue.
    private void removeCell(Object cell) {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // If that Cell is still there, remove it...
            if (items.removeFirstOccurrence(cell)) {
                // ...and wake a thread waiting for space.
                notFull.signal();
            // End of the if block.
            }
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method removeCell.
    }

    // Find the Cell holding a value.
    private Cell<E> find(Object value) {
        // Null is never stored, so only search for real values.
        if (value != null) {
            // Check each Cell.
            for (Cell<E> cell : items) {
                // If its item matches...
                if (value.equals(cell.item)) {
                    // ...return that Cell.
                    return cell;
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the if block.
        }
        // Not found.
        return null;
    // End of the method find.
    }

    // A tiny wrapper around one item, so each entry can be told apart even if values are equal.
    private static final class Cell<E> {
        // The item held.
        private final E item;

        // Make a Cell.
        private Cell(E item) {
            // Store the item.
            this.item = item;
        // End of the method Cell.
        }
    // End of the class Cell.
    }

    // Helper: add at the back (the lock must already be held).
    private void enqueue(E element) {
        // Append a new Cell.
        items.addLast(new Cell<>(element));
        // Wake one thread waiting for an item.
        notEmpty.signal();
    // End of the method enqueue.
    }

    // Helper: remove from the front (lock held, queue not empty).
    private E dequeue() {
        // Take the front Cell and get its item.
        E element = items.pollFirst().item;
        // Wake one thread waiting for space.
        notFull.signal();
        // Return the item.
        return element;
    // End of the method dequeue.
    }

    // Java calls this when saving: save something simpler instead.
    private Object writeReplace() {
        // A helper holding size, fairness and items.
        return new Proxy(capacity, fair, toArray());
    // End of the method writeReplace.
    }

    // The saved form of the queue.
    private static final class Proxy implements Serializable {
        // Version number of the saved form.
        private static final long serialVersionUID = 1L;
        // Saved size limit.
        private final int capacity;
        // Saved fairness choice.
        private final boolean fair;
        // Saved items.
        private final Object[] items;

        // Build the saved form.
        private Proxy(int capacity, boolean fair, Object[] items) {
            // Store the size.
            this.capacity = capacity;
            // Store the fairness.
            this.fair = fair;
            // Store the items.
            this.items = items;
        // End of the method Proxy.
        }

        // Called after loading to rebuild the real object.
        private Object readResolve() {
            // Make a new queue with the same settings and items.
            return new ArrayBlockingQueue<Object>(capacity, fair, java.util.Arrays.asList(items));
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class ArrayBlockingQueue.
}
