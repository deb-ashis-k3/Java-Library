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
// Borrow the ready-made ReentrantLock from Java so we can use it here.
import java.util.concurrent.locks.ReentrantLock;

// A queue with no storage: a giver and a taker must meet, like passing a ball hand to hand. E is a generic, a stand-in for any item type.
public class SynchronousQueue<E> extends AbstractQueue<E> implements BlockingQueue<E>, Serializable {
    // A version number Java checks when loading a saved copy.
    private static final long serialVersionUID = 1L;

    // fair means whoever waited longest is served first.
    private final boolean fair;
    // A lock lets only one thread (parallel worker) at a time change the queue.
    private final transient ReentrantLock lock;
    // Line of waiting givers (producers).
    private final transient NodeDeque<Handoff<E>> producers = new NodeDeque<>();
    // Line of waiting takers (consumers).
    private final transient NodeDeque<Handoff<E>> consumers = new NodeDeque<>();

    // Makes a queue that is not fair.
    public SynchronousQueue() {
        // Reuse the constructor below.
        this(false);
    // End of the method SynchronousQueue.
    }

    // Makes a queue, fair or not.
    public SynchronousQueue(boolean fair) {
        // Remember the choice.
        this.fair = fair;
        // Create the lock, fair or not.
        lock = new ReentrantLock(fair);
    // End of the method SynchronousQueue.
    }

    // Helper: hand an item to a waiting taker (called while holding the lock).
    private boolean give(E element) {
        // If nobody is waiting to take...
        if (consumers.size() == 0) {
            // report failure.
            return false;
        // End of the if block.
        }
        // Pick a taker: the oldest if fair, else the newest, and take them out of line.
        Handoff<E> consumer = consumers.remove(fair ? consumers.first() : consumers.last());
        // Give them the item.
        consumer.item = element;
        // Mark them done and wake them.
        consumer.complete();
        // Success.
        return true;
    // End of the method give.
    }

    // Helper: take an item from a waiting giver.
    private E grab() {
        // If nobody is waiting to give...
        if (producers.size() == 0) {
            // return null (nothing).
            return null;
        // End of the if block.
        }
        // Pick the oldest or newest giver and take them out of line.
        Handoff<E> producer = producers.remove(fair ? producers.first() : producers.last());
        // Tell them their item was taken and wake them.
        producer.complete();
        // Return their item.
        return producer.item;
    // End of the method grab.
    }

    // Helper that sends an item, waiting if needed; InterruptedException means someone asked the thread to stop waiting.
    private boolean send(E element, boolean timed, long nanos) throws InterruptedException {
        // null items are not allowed.
        Objects.requireNonNull(element);
        // Get the lock, but allow being interrupted while waiting.
        lock.lockInterruptibly();
        // try makes sure we unlock at the end.
        try {
            // If a taker is already waiting...
            if (give(element)) {
                // we are finished.
                return true;
            // End of the if block.
            }
            // If there is a time limit and no time left...
            if (timed && nanos <= 0) {
                // give up.
                return false;
            // End of the if block.
            }
            // Otherwise join the givers' line with our own wake-up signal.
            NodeDeque.Node<Handoff<E>> node = producers.addLast(new Handoff<>(element, lock.newCondition()));
            // Sleep until someone takes it or time runs out.
            return Handoff.await(producers, node, timed, nanos);
        // finally always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method send.
    }

    // Helper that receives an item, waiting if needed.
    private E receive(boolean timed, long nanos) throws InterruptedException {
        // Get the lock, allowing interruption.
        lock.lockInterruptibly();
        // try so we always unlock.
        try {
            // Try to take from a waiting giver.
            E element = grab();
            // If we got one, or must not wait...
            if (element != null || timed && nanos <= 0) {
                // return it (maybe null).
                return element;
            // End of the if block.
            }
            // Otherwise join the takers' line with an empty hand.
            NodeDeque.Node<Handoff<E>> node = consumers.addLast(new Handoff<>(null, lock.newCondition()));
            // Wait; if someone gave us an item return it, else null.
            return Handoff.await(consumers, node, timed, nanos) ? node.item.item : null;
        // Always...
        } finally {
            // release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method receive.
    }

    // This replaces a method promised by BlockingQueue.
    @Override
    // Gives an item, waiting as long as needed.
    public void put(E element) throws InterruptedException {
        // No time limit.
        send(element, false, 0);
    // End of the method put.
    }

    // This replaces a promised method.
    @Override
    // Gives an item, waiting only up to a time limit.
    public boolean offer(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Turn the time into nanoseconds (billionths of a second) and send.
        return send(element, true, unit.toNanos(timeout));
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Gives an item only if a taker is already waiting.
    public boolean offer(E element) {
        // null is not allowed.
        Objects.requireNonNull(element);
        // Get the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Hand it over, or say false.
            return give(element);
        // Always...
        } finally {
            // unlock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Takes an item, waiting as long as needed.
    public E take() throws InterruptedException {
        // No time limit.
        return receive(false, 0);
    // End of the method take.
    }

    // This replaces a promised method.
    @Override
    // Takes an item, waiting up to a time limit.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // Receive with that limit.
        return receive(true, unit.toNanos(timeout));
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Takes an item only if a giver is already waiting.
    public E poll() {
        // Get the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Take it, or null.
            return grab();
        // Always...
        } finally {
            // unlock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // There is never a stored item to look at, so null.
    @Override public E peek() { return null; }
    // It stores nothing, so the size is always 0.
    @Override public int size() { return 0; }
    // No room to store anything.
    @Override public int remainingCapacity() { return 0; }
    // It never contains anything.
    @Override public boolean contains(Object value) { return false; }
    // There is nothing to remove.
    @Override public boolean remove(Object value) { return false; }
    // Nothing to remove, but the collection must not be null.
    @Override public boolean removeAll(Collection<?> collection) { Objects.requireNonNull(collection); return false; }
    // Nothing to keep or drop, but the collection must not be null.
    @Override public boolean retainAll(Collection<?> collection) { Objects.requireNonNull(collection); return false; }
    // Nothing to clear.
    @Override public void clear() { }
    // The iterator is always empty.
    @Override public Iterator<E> iterator() { return java.util.Collections.emptyIterator(); }

    // This replaces a promised method.
    @Override
    // Moves items from waiting givers into another collection.
    public int drainTo(Collection<? super E> destination) {
        // No practical limit.
        return drainTo(destination, Integer.MAX_VALUE);
    // End of the method drainTo.
    }

    // This replaces a promised method.
    @Override
    // Same, but with a maximum number.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must exist.
        Objects.requireNonNull(destination);
        // Moving into itself...
        if (destination == this) {
            // is not allowed.
            throw new IllegalArgumentException("Cannot drain to itself");
        // End of the if block.
        }
        // Count of moved items.
        int count = 0;
        // Loop (repeat) until the maximum.
        while (count < maxElements) {
            // Take from a waiting giver.
            E element = poll();
            // If there is none...
            if (element == null) {
                // stop.
                break;
            // End of the if block.
            }
            // Add it to the destination.
            destination.add(element);
            // Count it.
            count++;
        // End of the loop.
        }
        // Return how many moved.
        return count;
    // End of the method drainTo.
    }

    // When saving, Java saves this stand-in instead.
    private Object writeReplace() {
        // It only needs the fair setting.
        return new Proxy(fair);
    // End of the method writeReplace.
    }

    // Proxy is the small stand-in used for saving and loading.
    private static final class Proxy implements Serializable {
        // Its version number.
        private static final long serialVersionUID = 1L;
        // The fair setting.
        private final boolean fair;

        // Builds the stand-in.
        private Proxy(boolean fair) {
            // Store the setting.
            this.fair = fair;
        // End of the method Proxy.
        }

        // Java calls this after loading.
        private Object readResolve() {
            // Make a fresh queue with the same setting.
            return new SynchronousQueue<Object>(fair);
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class SynchronousQueue.
}
