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
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// A queue (a waiting line: first in, first out) that many threads (workers running at the same time) can share; E is a generic, a stand-in for the item type.
public class LinkedBlockingQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    // A version number used when saving and loading objects.
    private static final long serialVersionUID = 1L;

    // The most items the line may hold.
    private final int capacity;
    // The items themselves, kept as a chain of linked boxes; "transient" means it is not saved automatically.
    private final transient NodeDeque<E> items = new NodeDeque<>();
    // A lock is like a single key: only the thread holding it may touch the queue.
    private final transient ReentrantLock lock = new ReentrantLock();
    // A waiting room for threads that want an item while the queue is empty.
    private final transient Condition notEmpty = lock.newCondition();
    // A waiting room for threads that want to add while the queue is full.
    private final transient Condition notFull = lock.newCondition();

    // Make a queue with practically no size limit.
    public LinkedBlockingQueue() {
        // Use the biggest whole number as the capacity.
        this(Integer.MAX_VALUE);
    // End of the method LinkedBlockingQueue.
    }

    // Make a queue with the given size limit.
    public LinkedBlockingQueue(int capacity) {
        // A limit of zero or less makes no sense.
        if (capacity <= 0) {
            // So report an error.
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        // End of the if block.
        }
        // Remember the limit.
        this.capacity = capacity;
    // End of the method LinkedBlockingQueue.
    }

    // Make a queue already filled from another collection (a group of items).
    public LinkedBlockingQueue(Collection<? extends E> collection) {
        // First set it up with no real limit.
        this(Integer.MAX_VALUE);
        // Go through the items one by one (a loop).
        for (E element : collection) {
            // Try to add the item; if it does not fit...
            if (!offer(element)) {
                // ...report that the queue is full.
                throw new IllegalStateException("Queue full");
            // End of the if block.
            }
        // End of the loop.
        }
    // End of the method LinkedBlockingQueue.
    }

    // This label says we are replacing a method from a parent type.
    @Override
    // Add an item if there is room; answer true or false without waiting.
    public boolean offer(E element) {
        // Empty values (null) are not allowed.
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // "try" lets us make sure the lock is given back afterwards.
        try {
            // Is the queue already full?
            if (items.size() >= capacity) {
                // Then say no.
                return false;
            // End of the if block.
            }
            // Add the item to the back of the line.
            link(element);
            // Say it worked.
            return true;
        // This part always runs, even after return or an error.
        } finally {
            // Give the lock back so others can use the queue.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // Replacing a parent method.
    @Override
    // Add an item, waiting as long as needed for room; interrupted means someone asked the thread to stop waiting.
    public void put(E element) throws InterruptedException {
        // Null is not allowed.
        Objects.requireNonNull(element);
        // Take the lock, but give up if the thread is interrupted while waiting for it.
        lock.lockInterruptibly();
        // Start the protected work.
        try {
            // While the queue is full...
            while (items.size() >= capacity) {
                // ...sleep until someone makes room (the lock is released while sleeping).
                notFull.await();
            // End of the loop.
            }
            // Add the item.
            link(element);
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method put.
    }

    // Replacing a parent method.
    @Override
    // Add an item, but wait only for a limited time.
    public boolean offer(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Null is not allowed.
        Objects.requireNonNull(element);
        // Turn the waiting time into nanoseconds (billionths of a second).
        long nanos = unit.toNanos(timeout);
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Start the protected work.
        try {
            // While the queue is full...
            while (items.size() >= capacity) {
                // If our waiting time is used up...
                if (nanos <= 0) {
                    // ...give up and answer false.
                    return false;
                // End of the if block.
                }
                // Sleep for up to the remaining time; it returns how much time is left.
                nanos = notFull.awaitNanos(nanos);
            // End of the loop.
            }
            // There is room, so add the item.
            link(element);
            // Say it worked.
            return true;
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // Replacing a parent method.
    @Override
    // Take the front item now, or get null if the queue is empty.
    public E poll() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // If empty give null, otherwise remove and return the front item (? : is a short if/else).
            return items.size() == 0 ? null : unlink(items.first());
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // Replacing a parent method.
    @Override
    // Take the front item, waiting until there is one.
    public E take() throws InterruptedException {
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Start the protected work.
        try {
            // While there is nothing to take...
            while (items.size() == 0) {
                // ...sleep until someone adds an item.
                notEmpty.await();
            // End of the loop.
            }
            // Remove and return the front item.
            return unlink(items.first());
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method take.
    }

    // Replacing a parent method.
    @Override
    // Take the front item, waiting only a limited time.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // Turn the waiting time into nanoseconds.
        long nanos = unit.toNanos(timeout);
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Start the protected work.
        try {
            // While the queue is empty...
            while (items.size() == 0) {
                // If time has run out...
                if (nanos <= 0) {
                    // ...give back null.
                    return null;
                // End of the if block.
                }
                // Sleep for up to the remaining time and keep what is left.
                nanos = notEmpty.awaitNanos(nanos);
            // End of the loop.
            }
            // Remove and return the front item.
            return unlink(items.first());
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // Replacing a parent method.
    @Override
    // Look at the front item without removing it.
    public E peek() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Give null if empty, otherwise the front item.
            return items.size() == 0 ? null : items.first().item;
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method peek.
    }

    // Replacing a parent method.
    @Override
    // Remove the first item that equals the given value.
    public boolean remove(Object value) {
        // Null is never stored...
        if (value == null) {
            // ...so there is nothing to remove.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Search from the front; Function.identity() means "compare the item itself", false means front to back.
            NodeDeque.Node<E> node = items.find(value, Function.identity(), false);
            // If it was not found...
            if (node == null) {
                // ...answer false.
                return false;
            // End of the if block.
            }
            // Cut that box out of the chain.
            unlink(node);
            // Say we removed it.
            return true;
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remove.
    }

    // Replacing a parent method.
    @Override
    // How many items are in the queue.
    public int size() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Give back the count.
            return items.size();
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method size.
    }

    // Replacing a parent method.
    @Override
    // How many more items fit.
    public int remainingCapacity() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Limit minus current count.
            return capacity - items.size();
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remainingCapacity.
    }

    // Replacing a parent method.
    @Override
    // Is this value in the queue?
    public boolean contains(Object value) {
        // Null is never stored...
        if (value == null) {
            // ...so answer false.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Search for it; finding any box means yes.
            return items.find(value, Function.identity(), false) != null;
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method contains.
    }

    // Replacing a parent method.
    @Override
    // Empty the whole queue.
    public void clear() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // While items remain...
            while (items.size() > 0) {
                // ...remove the front one.
                items.remove(items.first());
            // End of the loop.
            }
            // Wake every thread waiting for room, since there is lots now.
            notFull.signalAll();
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method clear.
    }

    // Replacing a parent method.
    @Override
    // Move all items into another collection.
    public int drainTo(Collection<? super E> destination) {
        // Call the version below with a practically unlimited maximum.
        return drainTo(destination, Integer.MAX_VALUE);
    // End of the method drainTo.
    }

    // Replacing a parent method.
    @Override
    // Move at most maxElements items into another collection.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must exist.
        Objects.requireNonNull(destination);
        // Moving items into ourselves...
        if (destination == this) {
            // ...is not allowed, so report an error.
            throw new IllegalArgumentException("Cannot drain to itself");
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Count how many we have moved.
            int count = 0;
            // While we may move more and items remain...
            while (count < maxElements && items.size() > 0) {
                // Copy the front item to the destination.
                destination.add(items.first().item);
                // Then remove it from this queue.
                unlink(items.first());
                // Add one to the count.
                count++;
            // End of the loop.
            }
            // Say how many were moved.
            return count;
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method drainTo.
    }

    // Replacing a parent method.
    @Override
    // Copy the items into a new array (a row of boxes).
    public Object[] toArray() {
        // Take the lock.
        lock.lock();
        // Start the protected work.
        try {
            // Copy them in front-to-back order.
            return items.toArray(Function.identity());
        // Always run the clean-up.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method toArray.
    }

    // Replacing a parent method.
    @Override
    // Copy the items into an array of a chosen type; T is that type.
    public <T> T[] toArray(T[] destination) {
        // Take a snapshot and fit it into the given array (or a bigger new one).
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // Replacing a parent method.
    @Override
    // An iterator lets you walk through the items one at a time.
    public Iterator<E> iterator() {
        // Walk front to back (false), and use unlink when the walker removes an item.
        return items.iterator(lock, false, Function.identity(), this::unlink);
    // End of the method iterator.
    }

    // Helper: add to the back; the caller must already hold the lock.
    private void link(E element) {
        // Attach the item at the end of the chain.
        items.addLast(element);
        // Wake one thread that was waiting for an item.
        notEmpty.signal();
    // End of the method link.
    }

    // Helper: remove one box; the caller must hold the lock.
    private E unlink(NodeDeque.Node<E> node) {
        // Cut it out of the chain and keep its item.
        E element = items.remove(node);
        // Wake one thread that was waiting for room.
        notFull.signal();
        // Give back the removed item.
        return element;
    // End of the method unlink.
    }

    // Java calls this when saving the queue, to save a simpler stand-in instead.
    private Object writeReplace() {
        // Save just the limit and a copy of the items.
        return new Proxy(capacity, toArray());
    // End of the method writeReplace.
    }

    // The stand-in object: a small package that can be saved.
    private static final class Proxy implements Serializable {
        // A version number for saving.
        private static final long serialVersionUID = 1L;
        // The saved size limit.
        private final int capacity;
        // The saved items.
        private final Object[] items;

        // Make the package.
        private Proxy(int capacity, Object[] items) {
            // Store the limit.
            this.capacity = capacity;
            // Store the items.
            this.items = items;
        // End of the method Proxy.
        }

        // Java calls this when loading, to turn the package back into a real queue.
        private Object readResolve() {
            // Make a new queue with the same limit.
            LinkedBlockingQueue<Object> queue = new LinkedBlockingQueue<>(capacity);
            // Go through the saved items.
            for (Object item : items) {
                // Put each one back in order.
                queue.add(item);
            // End of the loop.
            }
            // Hand back the rebuilt queue.
            return queue;
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class LinkedBlockingQueue.
}
