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
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made BlockingDeque from Java so we can use it here.
import java.util.concurrent.BlockingDeque;
// Borrow the ready-made TimeUnit from Java so we can use it here.
import java.util.concurrent.TimeUnit;
// Borrow the ready-made Condition from Java so we can use it here.
import java.util.concurrent.locks.Condition;
// Borrow the ready-made ReentrantLock from Java so we can use it here.
import java.util.concurrent.locks.ReentrantLock;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// A class (blueprint): a two-ended line (deque) that many threads (workers running at once) can safely share; <E> means any item type.
public class LinkedBlockingDeque<E> extends AbstractQueue<E> implements BlockingDeque<E>, Serializable {
    // A version number used when saving the object as bytes.
    private static final long serialVersionUID = 1L;

    // The most items it may hold; "final" means it never changes.
    private final int capacity;
    // The items themselves, kept in a chain of linked boxes (not saved directly).
    private final transient NodeDeque<E> items = new NodeDeque<>();
    // A lock: only one thread at a time can hold it, so changes do not get mixed up.
    private final transient ReentrantLock lock = new ReentrantLock();
    // A waiting room for threads that need an item to appear.
    private final transient Condition notEmpty = lock.newCondition();
    // A waiting room for threads that need free space.
    private final transient Condition notFull = lock.newCondition();

    // Constructor (builds the object) with no size given.
    public LinkedBlockingDeque() {
        // Use the biggest number possible as the limit.
        this(Integer.MAX_VALUE);
    // End of the method LinkedBlockingDeque.
    }

    // Constructor with a chosen limit.
    public LinkedBlockingDeque(int capacity) {
        // A limit of zero or less makes no sense.
        if (capacity <= 0) {
            // Stop with an error.
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        // End of the if block.
        }
        // Remember the limit.
        this.capacity = capacity;
    // End of the method LinkedBlockingDeque.
    }

    // Constructor that starts with items from another collection.
    public LinkedBlockingDeque(Collection<? extends E> collection) {
        // First make an unlimited deque.
        this(Integer.MAX_VALUE);
        // Go through each item (a loop repeats steps).
        for (E element : collection) {
            // Add it at the back.
            addLast(element);
        // End of the loop.
        }
    // End of the method LinkedBlockingDeque.
    }

    // Helper: try to add at the front or back without waiting.
    private boolean insert(E element, boolean front) {
        // Refuse null (an empty "nothing" value).
        Objects.requireNonNull(element);
        // Take the lock.
        lock.lock();
        // Try the steps, and always clean up afterwards.
        try {
            // Is there no room left?
            if (items.size() >= capacity) {
                // Say it failed.
                return false;
            // End of the if block.
            }
            // Put the item in.
            link(element, front);
            // Say it worked.
            return true;
        // This part always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method insert.
    }

    // Helper: add, waiting as long as needed for room.
    private void insertBlocking(E element, boolean front) throws InterruptedException {
        // Refuse null.
        Objects.requireNonNull(element);
        // Take the lock, but allow the wait to be interrupted (stopped from outside).
        lock.lockInterruptibly();
        // Try the steps.
        try {
            // While the deque is full...
            while (items.size() >= capacity) {
                // ...sleep until someone frees space (the lock is released while sleeping).
                notFull.await();
            // End of the loop.
            }
            // Put the item in.
            link(element, front);
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method insertBlocking.
    }

    // Helper: add, but wait only for a limited time.
    private boolean insertTimed(E element, boolean front, long timeout, TimeUnit unit) throws InterruptedException {
        // Refuse null.
        Objects.requireNonNull(element);
        // Turn the waiting time into nanoseconds (billionths of a second).
        long nanos = unit.toNanos(timeout);
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Try the steps.
        try {
            // While there is no room...
            while (items.size() >= capacity) {
                // Has the time run out?
                if (nanos <= 0) {
                    // Give up and say it failed.
                    return false;
                // End of the if block.
                }
                // Wait for space; this returns how much time is left.
                nanos = notFull.awaitNanos(nanos);
            // End of the loop.
            }
            // Put the item in.
            link(element, front);
            // Say it worked.
            return true;
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method insertTimed.
    }

    // Helper: really place the item (the caller already holds the lock).
    private void link(E element, boolean front) {
        // Should it go at the front?
        if (front) {
            // Add to the front.
            items.addFirst(element);
        // Otherwise...
        } else {
            // ...add to the back.
            items.addLast(element);
        // End of the else block.
        }
        // Wake one thread that was waiting for an item.
        notEmpty.signal();
    // End of the method link.
    }

    // Helper: remove and return an end item, without waiting.
    private E extract(boolean front) {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Pick the first or last box.
            NodeDeque.Node<E> node = front ? items.first() : items.last();
            // If empty give null, else take the item out.
            return node == null ? null : unlink(node);
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method extract.
    }

    // Helper: remove an end item, waiting until one exists.
    private E extractBlocking(boolean front) throws InterruptedException {
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Try the steps.
        try {
            // While there are no items...
            while (items.size() == 0) {
                // ...sleep until one is added.
                notEmpty.await();
            // End of the loop.
            }
            // Take out the first or last item and return it.
            return unlink(front ? items.first() : items.last());
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method extractBlocking.
    }

    // Helper: remove an end item, waiting only a limited time.
    private E extractTimed(boolean front, long timeout, TimeUnit unit) throws InterruptedException {
        // Turn the time into nanoseconds.
        long nanos = unit.toNanos(timeout);
        // Take the lock, allowing interruption.
        lock.lockInterruptibly();
        // Try the steps.
        try {
            // While empty...
            while (items.size() == 0) {
                // Has the time run out?
                if (nanos <= 0) {
                    // Give up and return null.
                    return null;
                // End of the if block.
                }
                // Wait for an item; this returns the time left.
                nanos = notEmpty.awaitNanos(nanos);
            // End of the loop.
            }
            // Take out the first or last item and return it.
            return unlink(front ? items.first() : items.last());
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method extractTimed.
    }

    // Helper: cut one box out of the chain.
    private E unlink(NodeDeque.Node<E> node) {
        // Remove it and remember its item.
        E element = items.remove(node);
        // Wake one thread waiting for free space.
        notFull.signal();
        // Return the removed item.
        return element;
    // End of the method unlink.
    }

    // Helper: look at an end item without removing it.
    private E inspect(boolean front) {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Pick the first or last box.
            NodeDeque.Node<E> node = front ? items.first() : items.last();
            // Give its item, or null if empty.
            return node == null ? null : node.item;
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method inspect.
    }

    // Helper: remove the first matching value, searching from the front or the back.
    private boolean removeOccurrence(Object value, boolean descending) {
        // Is the value null?
        if (value == null) {
            // Nulls are never stored, so nothing to remove.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Search for a box holding this value.
            NodeDeque.Node<E> node = items.find(value, Function.identity(), descending);
            // Not found?
            if (node == null) {
                // Say nothing was removed.
                return false;
            // End of the if block.
            }
            // Cut the box out.
            unlink(node);
            // Say it worked.
            return true;
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method removeOccurrence.
    }

    // Helper: make sure we actually got an item.
    private static <T> T required(T element) {
        // Did we get nothing?
        if (element == null) {
            // Stop with a "no such element" error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Return the item.
        return element;
    // End of the method required.
    }

    // Helper: add, but complain if full.
    private void addOrThrow(E element, boolean front) {
        // Did adding fail?
        if (!insert(element, front)) {
            // Stop with a "Deque full" error.
            throw new IllegalStateException("Deque full");
        // End of the if block.
        }
    // End of the method addOrThrow.
    }

    // Add at the front, error if full (@Override means it replaces a promised method).
    @Override public void addFirst(E element) { addOrThrow(element, true); }
    // Add at the back, error if full.
    @Override public void addLast(E element) { addOrThrow(element, false); }
    // Try to add at the front; answer true or false.
    @Override public boolean offerFirst(E element) { return insert(element, true); }
    // Try to add at the back; answer true or false.
    @Override public boolean offerLast(E element) { return insert(element, false); }
    // Add at the front, waiting for room.
    @Override public void putFirst(E element) throws InterruptedException { insertBlocking(element, true); }
    // Add at the back, waiting for room.
    @Override public void putLast(E element) throws InterruptedException { insertBlocking(element, false); }

    // This replaces a promised method.
    @Override
    // Try adding at the front, waiting up to a time limit.
    public boolean offerFirst(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Use the timed helper.
        return insertTimed(element, true, timeout, unit);
    // End of the method offerFirst.
    }

    // This replaces a promised method.
    @Override
    // Try adding at the back, waiting up to a time limit.
    public boolean offerLast(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Use the timed helper.
        return insertTimed(element, false, timeout, unit);
    // End of the method offerLast.
    }

    // Remove the front item, or give null if empty.
    @Override public E pollFirst() { return extract(true); }
    // Remove the back item, or give null if empty.
    @Override public E pollLast() { return extract(false); }
    // Remove the front item, error if empty.
    @Override public E removeFirst() { return required(extract(true)); }
    // Remove the back item, error if empty.
    @Override public E removeLast() { return required(extract(false)); }
    // Remove the front item, waiting for one.
    @Override public E takeFirst() throws InterruptedException { return extractBlocking(true); }
    // Remove the back item, waiting for one.
    @Override public E takeLast() throws InterruptedException { return extractBlocking(false); }

    // This replaces a promised method.
    @Override
    // Remove the front item, waiting up to a time limit.
    public E pollFirst(long timeout, TimeUnit unit) throws InterruptedException {
        // Use the timed helper.
        return extractTimed(true, timeout, unit);
    // End of the method pollFirst.
    }

    // This replaces a promised method.
    @Override
    // Remove the back item, waiting up to a time limit.
    public E pollLast(long timeout, TimeUnit unit) throws InterruptedException {
        // Use the timed helper.
        return extractTimed(false, timeout, unit);
    // End of the method pollLast.
    }

    // Look at the front item, or null.
    @Override public E peekFirst() { return inspect(true); }
    // Look at the back item, or null.
    @Override public E peekLast() { return inspect(false); }
    // Look at the front item, error if empty.
    @Override public E getFirst() { return required(inspect(true)); }
    // Look at the back item, error if empty.
    @Override public E getLast() { return required(inspect(false)); }
    // Remove the first copy of a value, searching from the front.
    @Override public boolean removeFirstOccurrence(Object value) { return removeOccurrence(value, false); }
    // Remove the last copy of a value, searching from the back.
    @Override public boolean removeLastOccurrence(Object value) { return removeOccurrence(value, true); }

    // Queue-style add: put at the back.
    @Override public boolean add(E element) { addLast(element); return true; }
    // Queue-style offer: try to add at the back.
    @Override public boolean offer(E element) { return offerLast(element); }
    // Queue-style put: add at the back, waiting for room.
    @Override public void put(E element) throws InterruptedException { putLast(element); }

    // This replaces a promised method.
    @Override
    // Timed offer at the back.
    public boolean offer(E element, long timeout, TimeUnit unit) throws InterruptedException {
        // Use offerLast.
        return offerLast(element, timeout, unit);
    // End of the method offer.
    }

    // Queue-style poll: take from the front.
    @Override public E poll() { return pollFirst(); }
    // Queue-style take: wait and take from the front.
    @Override public E take() throws InterruptedException { return takeFirst(); }

    // This replaces a promised method.
    @Override
    // Timed take from the front.
    public E poll(long timeout, TimeUnit unit) throws InterruptedException {
        // Use pollFirst.
        return pollFirst(timeout, unit);
    // End of the method poll.
    }

    // Look at the front item.
    @Override public E peek() { return peekFirst(); }
    // Stack-style push: add to the front.
    @Override public void push(E element) { addFirst(element); }
    // Stack-style pop: remove from the front.
    @Override public E pop() { return removeFirst(); }
    // Remove the first copy of a value.
    @Override public boolean remove(Object value) { return removeFirstOccurrence(value); }

    // This replaces a promised method.
    @Override
    // How many items are there?
    public int size() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Return the count.
            return items.size();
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
    // How much free space is left?
    public int remainingCapacity() {
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Limit minus current items.
            return capacity - items.size();
        // Always runs.
        } finally {
            // Give the lock back.
            lock.unlock();
        // End of the part that always runs.
        }
    // End of the method remainingCapacity.
    }

    // This replaces a promised method.
    @Override
    // Is the value inside?
    public boolean contains(Object value) {
        // Is it null?
        if (value == null) {
            // Nulls are never stored.
            return false;
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // True if a matching box is found.
            return items.find(value, Function.identity(), false) != null;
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
            // While items remain...
            while (items.size() > 0) {
                // ...remove the first one.
                items.remove(items.first());
            // End of the loop.
            }
            // Wake all threads waiting for space.
            notFull.signalAll();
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
    // Move up to a given number of items into another collection.
    public int drainTo(Collection<? super E> destination, int maxElements) {
        // The destination must not be null.
        Objects.requireNonNull(destination);
        // Is the destination this same deque?
        if (destination == this) {
            // That would loop forever, so stop with an error.
            throw new IllegalArgumentException("Cannot drain to itself");
        // End of the if block.
        }
        // Take the lock.
        lock.lock();
        // Try the steps.
        try {
            // Count how many we moved.
            int count = 0;
            // While under the limit and items remain...
            while (count < maxElements && items.size() > 0) {
                // Copy the front item into the destination.
                destination.add(items.first().item);
                // Then remove it from here.
                unlink(items.first());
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
            // Make the array copy.
            return items.toArray(Function.identity());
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
    // Copy the items into an array of a chosen type.
    public <T> T[] toArray(T[] destination) {
        // Take a copy and fit it into the given array.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator (a walker over items).
    public Iterator<E> iterator() {
        // Walk front to back, using the lock, and remove with unlink if asked.
        return items.iterator(lock, false, Function.identity(), this::unlink);
    // End of the method iterator.
    }

    // This replaces a promised method.
    @Override
    // Give a walker going the other way.
    public Iterator<E> descendingIterator() {
        // Walk back to front.
        return items.iterator(lock, true, Function.identity(), this::unlink);
    // End of the method descendingIterator.
    }

    // Special method Java calls when saving: save a stand-in instead.
    private Object writeReplace() {
        // The stand-in holds the limit and a copy of the items.
        return new Proxy(capacity, toArray());
    // End of the method writeReplace.
    }

    // The small stand-in class used for saving.
    private static final class Proxy implements Serializable {
        // Its version number.
        private static final long serialVersionUID = 1L;
        // The saved limit.
        private final int capacity;
        // The saved items.
        private final Object[] items;

        // Constructor of the stand-in.
        private Proxy(int capacity, Object[] items) {
            // Keep the limit.
            this.capacity = capacity;
            // Keep the items.
            this.items = items;
        // End of the method Proxy.
        }

        // Java calls this after loading to rebuild the real object.
        private Object readResolve() {
            // Make a new deque with the same limit.
            LinkedBlockingDeque<Object> deque = new LinkedBlockingDeque<>(capacity);
            // For each saved item...
            for (Object item : items) {
                // ...add it at the back.
                deque.addLast(item);
            // End of the loop.
            }
            // Hand back the rebuilt deque.
            return deque;
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class LinkedBlockingDeque.
}
