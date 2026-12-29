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
// Borrow the ready-made TimeUnit from Java so we can use it here.
import java.util.concurrent.TimeUnit;
// Borrow the ready-made TransferQueue from Java so we can use it here.
import java.util.concurrent.TransferQueue;
// Borrow the ready-made ReentrantLock from Java so we can use it here.
import java.util.concurrent.locks.ReentrantLock;

// A queue (waiting line) where a sender can hand an item straight to a receiver. E is a generic: any item type. Safe for many threads (workers running at once).
public class LinkedTransferQueue<E> extends AbstractQueue<E> implements TransferQueue<E>, Serializable {
    // A version number Java checks when loading saved data.
    private static final long serialVersionUID = 1L;

    // A lock: only one thread at a time may hold it, so they do not trip over each other. "transient" means not saved.
    private final transient ReentrantLock lock = new ReentrantLock();
    // The line of items waiting to be taken. A Handoff is a little parcel holding one item.
    private final transient NodeDeque<Handoff<E>> data = new NodeDeque<>();
    // The line of receivers waiting for an item.
    private final transient NodeDeque<Handoff<E>> consumers = new NodeDeque<>();

    // Build an empty queue.
    public LinkedTransferQueue() {
    // End of the method LinkedTransferQueue.
    }

    // Build a queue filled from a collection.
    public LinkedTransferQueue(Collection<? extends E> collection) {
        // A loop repeats code: visit each item.
        for (E element : collection) {
            // Add it to the queue.
            offer(element);
        // End of the loop.
        }
    // End of the method LinkedTransferQueue.
    }

    // Helper: hand an item straight to a waiting receiver.
    private boolean give(E element) {
        // Is nobody waiting?
        if (consumers.size() == 0) {
            // Then we could not hand it over.
            return false;
        // End of the if block.
        }
        // Take the receiver who has waited longest out of the line.
        Handoff<E> consumer = consumers.remove(consumers.first());
        // Put the item in their parcel.
        consumer.item = element;
        // Mark it done and wake them up.
        consumer.complete();
        // true: handed over.
        return true;
    // End of the method give.
    }

    // Helper: take a waiting item out of the line.
    private E unlink(NodeDeque.Node<Handoff<E>> node) {
        // Remove its parcel.
        Handoff<E> entry = data.remove(node);
        // Mark it done, waking a sender who was waiting.
        entry.complete();
        // Give back the item.
        return entry.item;
    // End of the method unlink.
    }

    // Helper: look inside a parcel to see its item.
    private static <E> E view(Handoff<E> entry) {
        // Return the item.
        return entry.item;
    // End of the method view.
    }

    // @Override means we are replacing a method promised by a parent type.
    @Override
    // Add an item without waiting.
    public boolean offer(E element) {
        // null (nothing) is not allowed.
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // try: run this, and always do the "finally" part afterwards.
        try {
            // Could we not hand it to a waiting receiver?
            if (!give(element)) {
                // Then line it up; nobody waits for it (no signal).
                data.addLast(new Handoff<>(element, null));
            // End of the if block.
            }
            // true: always accepted, as there is no size limit.
            return true;
        // This part always runs.
        } finally {
            // Release the lock so others can work.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Put an item in the queue.
    public void put(E element) {
        // Never needs to wait, so just offer it.
        offer(element);
    // End of the method put.
    }

    // This replaces a promised method.
    @Override
    // Offer with a time limit.
    public boolean offer(E element, long timeout, TimeUnit unit) {
        // There is always room, so the limit is not needed.
        return offer(element);
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Hand over only if a receiver is already waiting.
    public boolean tryTransfer(E element) {
        // null is not allowed.
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Say whether the handover worked.
            return give(element);
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method tryTransfer.
    }

    // This replaces a promised method.
    @Override
    // Hand over and wait until someone takes it; "throws InterruptedException" means the wait can be cancelled.
    public void transfer(E element) throws InterruptedException {
        // Use the helper with no time limit.
        hand(element, false, 0);
    // End of the method transfer.
    }

    // This replaces a promised method.
    @Override
    // Hand over, but wait only so long.
    public boolean tryTransfer(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Turn the time into nanoseconds (billionths of a second) and use the helper.
        return hand(element, true, unit.toNanos(timeout));
    // End of the method tryTransfer.
    }

    // Helper for transfers.
    private boolean hand(E element, boolean timed, long nanos) throws InterruptedException {
        // null is not allowed.
        Objects.requireNonNull(element);
        // Take the lock, but allow being cancelled while waiting for it.
        lock.lockInterruptibly();
        // try so we always unlock.
        try {
            // Was a receiver already waiting?
            if (give(element)) {
                // Then we are done.
                return true;
            // End of the if block.
            }
            // Time limit already used up?
            if (timed && nanos <= 0) {
                // Give up.
                return false;
            // End of the if block.
            }
            // Join the item line, with a signal (a wake-up bell) for this sender.
            NodeDeque.Node<Handoff<E>> node = data.addLast(new Handoff<>(element, lock.newCondition()));
            // Sleep until a receiver takes it or time runs out.
            return Handoff.await(data, node, timed, nanos);
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method hand.
    }

    // This replaces a promised method.
    @Override
    // Take an item, waiting as long as needed.
    public E take() throws InterruptedException {
        // Use the helper with no time limit.
        return receive(false, 0);
    // End of the method take.
    }

    // This replaces a promised method.
    @Override
    // Take an item, waiting only so long.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // Use the helper with a time limit in nanoseconds.
        return receive(true, unit.toNanos(timeout));
    // End of the method poll.
    }

    // Helper for receiving.
    private E receive(boolean timed, long nanos) throws InterruptedException {
        // Take the lock, allowing cancellation.
        lock.lockInterruptibly();
        // try so we always unlock.
        try {
            // Is an item already waiting?
            if (data.size() > 0) {
                // Take the oldest one.
                return unlink(data.first());
            // End of the if block.
            }
            // No time left?
            if (timed && nanos <= 0) {
                // Give null.
                return null;
            // End of the if block.
            }
            // Join the receiver line with our own wake-up bell.
            NodeDeque.Node<Handoff<E>> node = consumers.addLast(new Handoff<>(null, lock.newCondition()));
            // Sleep until an item arrives; give it, or null if time ran out.
            return Handoff.await(consumers, node, timed, nanos) ? node.item.item : null;
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method receive.
    }

    // This replaces a promised method.
    @Override
    // Take an item right now, or nothing.
    public E poll() {
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // If empty give null, else remove the oldest ("a ? b : c" means: if a then b, otherwise c).
            return data.size() == 0 ? null : unlink(data.first());
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Look at the oldest item without removing it.
    public E peek() {
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // null if empty, else the first parcel's item.
            return data.size() == 0 ? null : data.first().item.item;
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method peek.
    }

    // This replaces a promised method.
    @Override
    // Count the waiting items.
    public int size() {
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Give the count.
            return data.size();
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // How much more room is there?
    public int remainingCapacity() {
        // No limit, so answer with the biggest int.
        return Integer.MAX_VALUE;
    // End of the method remainingCapacity.
    }

    // This replaces a promised method.
    @Override
    // Is any receiver waiting?
    public boolean hasWaitingConsumer() {
        // Yes if the count is above zero.
        return getWaitingConsumerCount() > 0;
    // End of the method hasWaitingConsumer.
    }

    // This replaces a promised method.
    @Override
    // Count the waiting receivers.
    public int getWaitingConsumerCount() {
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Give the count.
            return consumers.size();
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method getWaitingConsumerCount.
    }

    // This replaces a promised method.
    @Override
    // Is this value waiting in the queue?
    public boolean contains(Object value) {
        // null is never stored.
        if (value == null) {
            // So the answer is no.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Search the line ("::view" points at the helper method to use).
            return data.find(value, LinkedTransferQueue::view, false) != null;
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method contains.
    }

    // This replaces a promised method.
    @Override
    // Remove one matching item.
    public boolean remove(Object value) {
        // null is never stored.
        if (value == null) {
            // Nothing removed.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Find the matching parcel.
            NodeDeque.Node<Handoff<E>> node = data.find(value, LinkedTransferQueue::view, false);
            // Not found?
            if (node == null) {
                // Nothing removed.
                return false;
            // End of the if block.
            }
            // Take it out and wake its sender.
            unlink(node);
            // Removed.
            return true;
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Empty the queue.
    public void clear() {
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // While items remain...
            while (data.size() > 0) {
                // ...remove the oldest.
                unlink(data.first());
            // End of the loop.
            }
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Move all items into another collection.
    public int drainTo(Collection<? super E> destination) {
        // Use the version below with no limit.
        return drainTo(destination, Integer.MAX_VALUE);
    // End of the method drainTo.
    }

    // This replaces a promised method.
    @Override
    // Move up to a number of items into another collection.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must exist.
        Objects.requireNonNull(destination);
        // Is it this same queue?
        if (destination == this) {
            // Throw an error (stop and complain).
            throw new IllegalArgumentException("Cannot drain to itself");
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Count what we move.
            int count = 0;
            // While under the limit and items remain...
            while (count < maxElements && data.size() > 0) {
                // Add the oldest item to the destination.
                destination.add(data.first().item.item);
                // Then remove it from here.
                unlink(data.first());
                // Count it.
                count++;
            // End of the loop.
            }
            // Tell how many moved.
            return count;
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method drainTo.
    }

    // This replaces a promised method.
    @Override
    // Copy the items into an array (a numbered row).
    public Object[] toArray() {
        // Take the lock.
        lock.lock();
        // try so we always unlock.
        try {
            // Build the array from the line.
            return data.toArray(LinkedTransferQueue::view);
        // This part always runs.
        } finally {
            // Release the lock.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Copy into an array you supply.
    public <T> T[] toArray(T[] destination) {
        // A helper fits the items into it or a bigger one.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator: a finger that visits items one at a time.
    public Iterator<E> iterator() {
        // Ask the line for one; it can also remove through unlink.
        return data.iterator(lock, false, LinkedTransferQueue::view, this::unlink);
    // End of the method iterator.
    }

    // Java calls this when saving: save a simple stand-in instead.
    private Object writeReplace() {
        // The stand-in holds the items.
        return new Proxy(toArray());
    // End of the method writeReplace.
    }

    // The stand-in class used only for saving.
    private static final class Proxy implements Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The saved items.
        private final Object[] items;

        // Build the stand-in.
        private Proxy(Object[] items) {
            // Keep the items.
            this.items = items;
        // End of the method Proxy.
        }

        // Java calls this after loading, to rebuild the queue.
        private Object readResolve() {
            // Make a new queue from the saved items.
            return new LinkedTransferQueue<Object>(java.util.Arrays.asList(items));
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class LinkedTransferQueue.
}
