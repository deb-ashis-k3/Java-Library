// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractQueue from Java so we can use it here.
import java.util.AbstractQueue;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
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

// A class (blueprint): a waiting line shared by many threads (workers running at once) where the smallest item comes out first; <E> means any item type.
public class PriorityBlockingQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    // A version number used when saving the object as bytes.
    private static final long serialVersionUID = 1L;

    // A heap (a tree-like structure that keeps the smallest item on top) holding the items.
    private final transient PriorityQueue<E> heap;
    // A lock: only one thread at a time may hold it.
    private final transient ReentrantLock lock = new ReentrantLock();
    // A waiting room for threads that need an item to arrive.
    private final transient Condition notEmpty = lock.newCondition();

    // Constructor (builds the object) with default settings.
    public PriorityBlockingQueue() {
        // Make an empty heap.
        heap = new PriorityQueue<>();
    // End of the method PriorityBlockingQueue.
    }

    // Constructor with a starting size.
    public PriorityBlockingQueue(int initialCapacity) {
        // Make a heap with that size.
        heap = new PriorityQueue<>(initialCapacity);
    // End of the method PriorityBlockingQueue.
    }

    // Constructor with a size and a comparator (a rule saying which item comes first).
    public PriorityBlockingQueue(int initialCapacity, Comparator<? super E> comparator) {
        // Make a heap using them.
        heap = new PriorityQueue<>(initialCapacity, comparator);
    // End of the method PriorityBlockingQueue.
    }

    // Constructor that starts with items from another collection.
    public PriorityBlockingQueue(Collection<? extends E> collection) {
        // Is that collection also one of these queues?
        if (collection instanceof PriorityBlockingQueue<?> source) {
            // Tell Java not to warn about the type change below.
            @SuppressWarnings("unchecked")
            // Read the other queue's ordering rule.
            Comparator<? super E> ordering = (Comparator<? super E>) source.comparator();
            // Make an empty heap with the same rule.
            heap = new PriorityQueue<>(ordering);
            // Copy all the items in.
            heap.addAll(collection);
        // Otherwise...
        } else {
            // ...let the heap build itself from the collection.
            heap = new PriorityQueue<>(collection);
        // End of the else block.
        }
    // End of the method PriorityBlockingQueue.
    }

    // Give the ordering rule being used.
    public Comparator<? super E> comparator() {
        // Ask the heap.
        return heap.comparator();
    // End of the method comparator.
    }

    // This replaces a promised method.
    @Override
    // Add an item.
    public boolean offer(E element) {
        // Refuse null (an empty "nothing" value).
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // Try the steps, and always clean up after.
        try {
            // Put the item into the heap.
            heap.offer(element);
            // Wake one thread waiting for an item.
            notEmpty.signal();
            // Adding always works, because there is no size limit.
            return true;
        // This part always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Add an item; it never needs to wait.
    public void put(E element) {
        // Use offer.
        offer(element);
    // End of the method put.
    }

    // This replaces a promised method.
    @Override
    // Add with a time limit (not needed, since there is always room).
    public boolean offer(E element, long timeout, TimeUnit unit) {
        // Just add it.
        return offer(element);
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Take out the smallest item without waiting.
    public E poll() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Remove it, or give null if empty.
            return heap.poll();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Take out the smallest item, waiting until there is one.
    public E take() throws InterruptedException {
        // Take the lock, but allow the wait to be interrupted (stopped from outside).
        lock.lockInterruptibly();
        // Try the steps.
        try {
            // While the queue is empty...
            while (heap.isEmpty()) {
                // ...sleep until something is added (the lock is released meanwhile).
                notEmpty.await();
            // End of the loop.
            }
            // Remove and return the smallest item.
            return heap.poll();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method take.
    }

    // This replaces a promised method.
    @Override
    // Take out an item, waiting only up to a time limit.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // Turn the time into nanoseconds (billionths of a second).
        long nanos = unit.toNanos(timeout);
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Try the steps.
        try {
            // While empty...
            while (heap.isEmpty()) {
                // Has the time run out?
                if (nanos <= 0) {
                    // Give up and return null.
                    return null;
                // End of the if block.
                }
                // Wait; this returns how much time is left.
                nanos = notEmpty.awaitNanos(nanos);
            // End of the loop.
            }
            // Remove and return the smallest item.
            return heap.poll();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Look at the smallest item without removing it.
    public E peek() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Give it, or null if empty.
            return heap.peek();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method peek.
    }

    // This replaces a promised method.
    @Override
    // How many items are there?
    public int size() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Return the count.
            return heap.size();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // How much room is left?
    public int remainingCapacity() {
        // Answer with the biggest number, meaning "no limit".
        return Integer.MAX_VALUE;
    // End of the method remainingCapacity.
    }

    // This replaces a promised method.
    @Override
    // Remove one matching item.
    public boolean remove(Object value) {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Let the heap remove it.
            return heap.remove(value);
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Is this value inside?
    public boolean contains(Object value) {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Ask the heap.
            return heap.contains(value);
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method contains.
    }

    // This replaces a promised method.
    @Override
    // Remove everything.
    public void clear() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Empty the heap.
            heap.clear();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Move all items into another collection.
    public int drainTo(Collection<? super E> destination) {
        // Use the other version with no real limit.
        return drainTo(destination, Integer.MAX_VALUE);
    // End of the method drainTo.
    }

    // This replaces a promised method.
    @Override
    // Move up to a given number of items, smallest first.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must not be null.
        Objects.requireNonNull(destination);
        // Is the destination this same queue?
        if (destination == this) {
            // That would loop, so stop with an error.
            throw new IllegalArgumentException("Cannot drain to itself");
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Count the moved items.
            int count = 0;
            // While under the limit and not empty...
            while (count < maxElements && !heap.isEmpty()) {
                // ...copy the smallest item over...
                destination.add(heap.peek());
                // ...then remove it from here.
                heap.poll();
                // Add one to the count.
                count++;
            // End of the loop.
            }
            // Return how many moved.
            return count;
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method drainTo.
    }

    // This replaces a promised method.
    @Override
    // Copy the items into an array (a row of numbered boxes).
    public Object[] toArray() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Make the copy (not fully sorted).
            return heap.toArray();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Copy into an array of a chosen type.
    public <T> T[] toArray(T[] destination) {
        // Fit a copy into the given array.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator (a walker over items).
    public Iterator<E> iterator() {
        // It walks a frozen copy, and can remove from the real queue.
        return new SnapshotSupport<>(toArray(), this::removeExact);
    // End of the method iterator.
    }

    // Helper: remove one exact object.
    private void removeExact(Object target) {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Find that very object and remove it.
            SnapshotSupport.removeIdentical(heap.iterator(), target);
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method removeExact.
    }

    // Special method Java calls when saving: save a stand-in instead.
    private Object writeReplace() {
        // The stand-in holds the items and the ordering rule.
        return new Proxy(toArray(), heap.comparator());
    // End of the method writeReplace.
    }

    // The small stand-in class used for saving.
    private static final class Proxy implements Serializable {
        // Its version number.
        private static final long serialVersionUID = 1L;
        // The saved items.
        private final Object[] items;
        // The saved ordering rule.
        private final Object ordering;

        // Constructor of the stand-in.
        private Proxy(Object[] items, Object ordering) {
            // Keep the items.
            this.items = items;
            // Keep the rule.
            this.ordering = ordering;
        // End of the method Proxy.
        }

        // Tell Java not to warn about the type change.
        @SuppressWarnings("unchecked")
        // Java calls this after loading to rebuild the real queue.
        private Object readResolve() {
            // Make a new queue (starting size 11) with the saved rule.
            PriorityBlockingQueue<Object> queue = new PriorityBlockingQueue<>(11, (Comparator<Object>) ordering);
            // For each saved item...
            for (Object item : items) {
                // ...add it.
                queue.offer(item);
            // End of the loop.
            }
            // Hand back the rebuilt queue.
            return queue;
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class PriorityBlockingQueue.
}
