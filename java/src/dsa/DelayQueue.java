// This file lives in the folder (package) called dsa.
package dsa;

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
// Borrow the ready-made Delayed from Java so we can use it here.
import java.util.concurrent.Delayed;
// Borrow the ready-made TimeUnit from Java so we can use it here.
import java.util.concurrent.TimeUnit;
// Borrow the ready-made Condition from Java so we can use it here.
import java.util.concurrent.locks.Condition;
// Borrow the ready-made ReentrantLock from Java so we can use it here.
import java.util.concurrent.locks.ReentrantLock;

// A queue whose items can be taken only after their waiting time ends; "E extends Delayed" means each item knows its remaining delay.
public class DelayQueue<E extends Delayed> extends AbstractQueue<E> implements BlockingQueue<E> {
    // A priority queue (heap) keeping the soonest-ready item at the front.
    private final PriorityQueue<E> heap = new PriorityQueue<>();
    // A lock: only one thread (worker) at a time may use the data.
    private final ReentrantLock lock = new ReentrantLock();
    // A waiting room where threads sleep until an item may be ready.
    private final Condition available = lock.newCondition();
    // The one thread currently timing the wait for the front item.
    private Thread leader;

    // Constructor (setup code) for an empty queue.
    public DelayQueue() {
    // End of the method DelayQueue.
    }

    // Set up and fill from a group of items.
    public DelayQueue(Collection<? extends E> collection) {
        // Loop (repeat) over each item.
        for (E element : collection) {
            // Add it.
            offer(element);
        // End of the loop.
        }
    // End of the method DelayQueue.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // Add an item; it never needs to wait, as there is no size limit.
    public boolean offer(E element) {
        // Empty (null) items are not allowed.
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // "try" lets us be sure the lock is given back.
        try {
            // Put it into the priority queue.
            heap.offer(element);
            // If it is now the soonest one...
            if (heap.peek() == element) {
                // ...the old timing thread is waiting for the wrong item, so forget it.
                leader = null;
                // Wake one waiting thread.
                available.signal();
            // End of the if block.
            }
            // Report success.
            return true;
        // "finally" always runs...
        } finally {
            // ...releasing the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // Replaces an inherited method.
    @Override
    // Add an item.
    public void put(E element) {
        // Same as offer, since the queue never fills.
        offer(element);
    // End of the method put.
    }

    // Replaces an inherited method.
    @Override
    // Add with a time limit.
    public boolean offer(E element, long timeout, TimeUnit unit) {
        // The limit is not needed, so just add.
        return offer(element);
    // End of the method offer.
    }

    // Replaces an inherited method.
    @Override
    // Take a ready item without waiting.
    public E poll() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Look at the soonest item.
            E first = heap.peek();
            // Nothing if empty or not ready yet, else remove it; "? :" picks one of two choices.
            return first == null || first.getDelay(TimeUnit.NANOSECONDS) > 0 ? null : heap.poll();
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
    // Take an item, waiting until one is ready; waiting can be interrupted.
    public E take() throws InterruptedException {
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Protect the lock release.
        try {
            // Loop forever until we return.
            while (true) {
                // Look at the soonest item.
                E first = heap.peek();
                // If the queue is empty...
                if (first == null) {
                    // ...sleep until something is added.
                    available.await();
                    // Then start the loop again.
                    continue;
                // End of the if block.
                }
                // How long until it is ready, in nanoseconds (billionths of a second).
                long delay = first.getDelay(TimeUnit.NANOSECONDS);
                // If the time is up...
                if (delay <= 0) {
                    // ...take it and return it.
                    return heap.poll();
                // End of the if block.
                }
                // Do not hold on to the item while sleeping.
                first = null;
                // If another thread is already timing...
                if (leader != null) {
                    // ...just sleep until signalled.
                    available.await();
                // Otherwise we become the timer.
                } else {
                    // Find out which thread we are.
                    Thread current = Thread.currentThread();
                    // Mark ourselves as the leader.
                    leader = current;
                    // Make sure we step down afterwards.
                    try {
                        // Sleep until the item should be ready, or we are woken.
                        available.awaitNanos(delay);
                    // Always...
                    } finally {
                        // ...if we are still the leader...
                        if (leader == current) {
                            // ...step down.
                            leader = null;
                        // End of the if block.
                        }
                    // End of the part that always runs.
                    }
                // End of the else block.
                }
            // End of the loop.
            }
        // When leaving the method...
        } finally {
            // ...wake another thread if needed,
            signalNext();
            // and release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method take.
    }

    // Replaces an inherited method.
    @Override
    // Take an item, waiting only up to a time limit.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // The limit in nanoseconds.
        long nanos = unit.toNanos(timeout);
        // Take the lock.
        lock.lockInterruptibly();
        // Protect the lock release.
        try {
            // Loop until we return.
            while (true) {
                // Look at the soonest item.
                E first = heap.peek();
                // Is the queue empty?
                boolean empty = first == null;
                // Time until ready; a huge number if empty.
                long delay = empty ? Long.MAX_VALUE : first.getDelay(TimeUnit.NANOSECONDS);
                // If there is a ready item...
                if (!empty && delay <= 0) {
                    // ...take and return it.
                    return heap.poll();
                // End of the if block.
                }
                // If our time limit is used up...
                if (nanos <= 0) {
                    // ...return nothing.
                    return null;
                // End of the if block.
                }
                // Do not hold on to the item while sleeping.
                first = null;
                // If empty, our limit ends first, or someone else is timing...
                if (empty || nanos < delay || leader != null) {
                    // ...sleep for our remaining limit.
                    nanos = available.awaitNanos(nanos);
                // Otherwise we become the timer.
                } else {
                    // Which thread are we?
                    Thread current = Thread.currentThread();
                    // Become the leader.
                    leader = current;
                    // Make sure we step down.
                    try {
                        // Sleep until the item is ready; this returns the unused time.
                        long remaining = available.awaitNanos(delay);
                        // Subtract the time actually slept from our limit.
                        nanos -= delay - remaining;
                    // Always...
                    } finally {
                        // ...if still leader...
                        if (leader == current) {
                            // ...step down.
                            leader = null;
                        // End of the if block.
                        }
                    // End of the part that always runs.
                    }
                // End of the else block.
                }
            // End of the loop.
            }
        // When leaving...
        } finally {
            // ...wake another thread if needed,
            signalNext();
            // and release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // Helper: hand the waiting job to another thread.
    private void signalNext() {
        // If nobody is timing and items exist...
        if (leader == null && !heap.isEmpty()) {
            // ...wake one thread.
            available.signal();
        // End of the if block.
        }
    // End of the method signalNext.
    }

    // Replaces an inherited method.
    @Override
    // Look at the soonest item, ready or not.
    public E peek() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Return it.
            return heap.peek();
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
    // How many items, ready or not.
    public int size() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Return the count.
            return heap.size();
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
    // Free space left.
    public int remainingCapacity() {
        // No limit, so report the largest number possible.
        return Integer.MAX_VALUE;
    // End of the method remainingCapacity.
    }

    // Replaces an inherited method.
    @Override
    // Remove an item equal to the value, ready or not.
    public boolean remove(Object value) {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Ask the priority queue to remove it.
            return heap.remove(value);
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
            // Ask the priority queue.
            return heap.contains(value);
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
            heap.clear();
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
    // Move all ready items into another collection.
    public int drainTo(Collection<? super E> destination) {
        // Use the version below with a huge limit.
        return drainTo(destination, Integer.MAX_VALUE);
    // End of the method drainTo.
    }

    // Replaces an inherited method.
    @Override
    // Move at most maxElements ready items.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must exist.
        Objects.requireNonNull(destination);
        // Moving into itself is not allowed...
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
            // While under the limit...
            while (count < maxElements) {
                // ...look at the soonest item.
                E first = heap.peek();
                // If none, or not ready yet...
                if (first == null || first.getDelay(TimeUnit.NANOSECONDS) > 0) {
                    // ...stop looping.
                    break;
                // End of the if block.
                }
                // Copy it to the destination.
                destination.add(first);
                // Remove it from here.
                heap.poll();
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
    // Copy all items into an array (a row of slots).
    public Object[] toArray() {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Make the copy; it is not guaranteed to be in sorted order.
            return heap.toArray();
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
    // Copy into an array of a chosen type T.
    public <T> T[] toArray(T[] destination) {
        // A helper fits the items into the given array.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // Replaces an inherited method.
    @Override
    // Give an iterator: a helper that hands out items one at a time.
    public Iterator<E> iterator() {
        // It walks over a copy; remove() calls removeExact ("this::removeExact").
        return new SnapshotSupport<>(toArray(), this::removeExact);
    // End of the method iterator.
    }

    // Remove one exact object from the queue.
    private void removeExact(Object target) {
        // Take the lock.
        lock.lock();
        // Protect the lock release.
        try {
            // Find that very object (not merely an equal one) and remove it.
            SnapshotSupport.removeIdentical(heap.iterator(), target);
        // Always...
        } finally {
            // ...release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method removeExact.
    }
// End of the class DelayQueue.
}
