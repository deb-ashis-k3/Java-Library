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
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made SortedSet from Java so we can use it here.
import java.util.SortedSet;
// Borrow the ready-made Predicate from Java so we can use it here.
import java.util.function.Predicate;

// A queue where the smallest item comes out first, not the oldest. E is a generic: any item type you choose.
public class PriorityQueue<E> extends AbstractQueue<E> implements Serializable {
    // A version number Java checks when loading a saved queue.
    private static final long serialVersionUID = 1L;
    // The starting room if you do not choose one.
    private static final int DEFAULT_CAPACITY = 11;

    // A heap: an array (numbered row) arranged like a family tree where each parent is no bigger than its children. "transient" means not saved automatically.
    private transient Object[] heap;
    // How many items are inside.
    private transient int size;
    // Counts changes, so iterators can notice them.
    private transient int modCount;
    // A comparator is a rule that says which of two items comes first; null means use their natural order.
    private final transient Comparator<? super E> ordering;

    // Build an empty queue with normal size and natural order.
    public PriorityQueue() {
        // Call the main constructor.
        this(DEFAULT_CAPACITY, null);
    // End of the method PriorityQueue.
    }

    // Build an empty queue with a chosen starting room.
    public PriorityQueue(int initialCapacity) {
        // Call the main constructor.
        this(initialCapacity, null);
    // End of the method PriorityQueue.
    }

    // Build an empty queue with your own ordering rule.
    public PriorityQueue(Comparator<? super E> comparator) {
        // Call the main constructor.
        this(DEFAULT_CAPACITY, comparator);
    // End of the method PriorityQueue.
    }

    // The main constructor: room and rule.
    public PriorityQueue(int initialCapacity, Comparator<? super E> comparator) {
        // Room must be at least 1.
        if (initialCapacity < 1) {
            // Throw an error (stop and complain).
            throw new IllegalArgumentException("Capacity must be positive: " + initialCapacity);
        // End of the if block.
        }
        // Make the empty array.
        heap = new Object[initialCapacity];
        // Remember the rule.
        ordering = comparator;
    // End of the method PriorityQueue.
    }

    // Build a queue from another collection of items.
    public PriorityQueue(Collection<? extends E> collection) {
        // Copy the other collection's ordering rule if it has one.
        this(collection, inheritedOrdering(collection));
    // End of the method PriorityQueue.
    }

    // Build a copy of another priority queue.
    public PriorityQueue(PriorityQueue<? extends E> queue) {
        // Treat it as a collection so the constructor above does the work.
        this((Collection<? extends E>) queue);
    // End of the method PriorityQueue.
    }

    // Build a queue from a sorted set.
    public PriorityQueue(SortedSet<? extends E> set) {
        // Treat it as a collection too.
        this((Collection<? extends E>) set);
    // End of the method PriorityQueue.
    }

    // Helper constructor: items plus a rule.
    private PriorityQueue(Collection<? extends E> collection, Comparator<? super E> comparator) {
        // Remember the rule.
        ordering = comparator;
        // Copy the items into an array.
        Object[] items = collection.toArray();
        // A loop repeats code: check every item.
        for (Object item : items) {
            // null (nothing) is not allowed.
            Objects.requireNonNull(item);
        // End of the loop.
        }
        // Make our heap array, with at least one slot.
        heap = java.util.Arrays.copyOf(items, Math.max(1, items.length), Object[].class);
        // Count the items.
        size = items.length;
        // Only one item?
        if (size == 1) {
            // Compare it with itself, so an item that cannot be compared fails now.
            compare(heap[0], heap[0]);
        // End of the if block.
        }
        // Rearrange everything into heap order.
        heapify();
    // End of the method PriorityQueue.
    }

    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Helper: find the ordering rule that the collection already uses.
    private static <T> Comparator<? super T> inheritedOrdering(Collection<? extends T> collection) {
        // Is it a sorted set?
        if (collection instanceof SortedSet<?> set) {
            // Use its rule.
            return (Comparator<? super T>) set.comparator();
        // End of the if block.
        }
        // Is it one of our priority queues?
        if (collection instanceof PriorityQueue<?> queue) {
            // Use its rule.
            return (Comparator<? super T>) queue.comparator();
        // End of the if block.
        }
        // Is it Java's own priority queue?
        if (collection instanceof java.util.PriorityQueue<?> queue) {
            // Use its rule.
            return (Comparator<? super T>) queue.comparator();
        // End of the if block.
        }
        // No rule found: natural order.
        return null;
    // End of the method inheritedOrdering.
    }

    // Let others see the ordering rule.
    public Comparator<? super E> comparator() {
        // Give it back.
        return ordering;
    // End of the method comparator.
    }

    // @Override means we are replacing a method promised by a parent type.
    @Override
    // Tell how many items there are.
    public int size() {
        // Give the count.
        return size;
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // Add an item.
    public boolean offer(E element) {
        // null is not allowed.
        Objects.requireNonNull(element);
        // Is this the first item?
        if (size == 0) {
            // Check that it can be compared.
            compare(element, element);
        // End of the if block.
        }
        // Is the array full?
        if (size == heap.length) {
            // Make it bigger.
            grow();
        // End of the if block.
        }
        // Put the item at the end and let it climb to its right place.
        siftUp(size, element);
        // One more item.
        size++;
        // Record the change.
        modCount++;
        // true: it was added.
        return true;
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Look at the smallest item without removing it.
    public E peek() {
        // If empty give null, else the top of the heap ("a ? b : c" means: if a then b, otherwise c).
        return size == 0 ? null : (E) heap[0];
    // End of the method peek.
    }

    // This replaces a promised method.
    @Override
    // Take out the smallest item.
    public E poll() {
        // Look at it first.
        E head = peek();
        // Is there one?
        if (head != null) {
            // Remove the top of the heap.
            removeAt(0);
        // End of the if block.
        }
        // Give it back (or null if empty).
        return head;
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Is this value inside?
    public boolean contains(Object value) {
        // Yes if we find its position.
        return indexOf(value) >= 0;
    // End of the method contains.
    }

    // This replaces a promised method.
    @Override
    // Remove one copy of a value.
    public boolean remove(Object value) {
        // Find where it is.
        int index = indexOf(value);
        // Not found?
        if (index < 0) {
            // Nothing removed.
            return false;
        // End of the if block.
        }
        // Remove the item at that spot.
        removeAt(index);
        // Removed.
        return true;
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Remove every item that passes a test (Predicate = a yes/no question).
    public boolean removeIf(Predicate<? super E> filter) {
        // The test must exist.
        Objects.requireNonNull(filter);
        // Remember the change count.
        int expected = modCount;
        // A new array for the items we keep.
        Object[] kept = new Object[heap.length];
        // How many we keep.
        int count = 0;
        // Check each item.
        for (int i = 0; i < size; i++) {
            // Does it fail the "remove" test?
            if (!filter.test((E) heap[i])) {
                // Keep it.
                kept[count++] = heap[i];
            // End of the if block.
            }
        // End of the loop.
        }
        // Did the test itself change the queue?
        if (expected != modCount) {
            // Stop with an error.
            throw new ConcurrentModificationException();
        // End of the if block.
        }
        // Nothing to remove?
        if (count == size) {
            // false: no change.
            return false;
        // End of the if block.
        }
        // Use the kept items.
        heap = kept;
        // Update the count.
        size = count;
        // Record the change.
        modCount++;
        // Restore heap order.
        heapify();
        // true: something was removed.
        return true;
    // End of the method removeIf.
    }

    // This replaces a promised method.
    @Override
    // Remove everything that also appears in another collection.
    public boolean removeAll(Collection<?> collection) {
        // It must exist.
        Objects.requireNonNull(collection);
        // Use removeIf with "is it in there?" as the test.
        return removeIf(collection::contains);
    // End of the method removeAll.
    }

    // This replaces a promised method.
    @Override
    // Keep only the items that appear in another collection.
    public boolean retainAll(Collection<?> collection) {
        // It must exist.
        Objects.requireNonNull(collection);
        // Remove the ones not in it ("->" writes a small function).
        return removeIf(element -> !collection.contains(element));
    // End of the method retainAll.
    }

    // This replaces a promised method.
    @Override
    // Empty the queue.
    public void clear() {
        // Blank out the used slots.
        java.util.Arrays.fill(heap, 0, size, null);
        // No items now.
        size = 0;
        // Record the change.
        modCount++;
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Copy the items into a new array.
    public Object[] toArray() {
        // The order follows the heap, not sorted order.
        return java.util.Arrays.copyOf(heap, size);
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Copy the items into an array you supply.
    public <T> T[] toArray(T[] destination) {
        // A helper fits them into your array or a bigger one.
        return SnapshotSupport.fit(toArray(), destination);
    // End of the method toArray.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator: a finger that visits items one at a time.
    public Iterator<E> iterator() {
        // Make our own iterator (not in sorted order).
        return new HeapIterator();
    // End of the method iterator.
    }

    // Java calls this when saving: save a simple stand-in instead.
    private Object writeReplace() {
        // The stand-in holds the items and the rule.
        return new Proxy(toArray(), ordering);
    // End of the method writeReplace.
    }

    // The stand-in class used only for saving.
    private static final class Proxy implements Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The saved items.
        private final Object[] items;
        // The saved ordering rule (it must itself be saveable).
        private final Object ordering;

        // Build the stand-in.
        private Proxy(Object[] items, Object ordering) {
            // Keep the items.
            this.items = items;
            // Keep the rule.
            this.ordering = ordering;
        // End of the method Proxy.
        }

        // Hide a type warning.
        @SuppressWarnings("unchecked")
        // Java calls this after loading, to rebuild the real queue.
        private Object readResolve() {
            // Make an empty queue with the saved rule.
            PriorityQueue<Object> queue = new PriorityQueue<>((Comparator<Object>) ordering);
            // Visit each saved item.
            for (Object item : items) {
                // Add it back.
                queue.offer(item);
            // End of the loop.
            }
            // Hand back the rebuilt queue.
            return queue;
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }

    // Helper: find the position of a value.
    private int indexOf(Object value) {
        // null is never stored.
        if (value != null) {
            // Check each used slot.
            for (int i = 0; i < size; i++) {
                // Equal?
                if (value.equals(heap[i])) {
                    // Give its position.
                    return i;
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the if block.
        }
        // -1 means not found.
        return -1;
    // End of the method indexOf.
    }

    // Helper: make the array bigger.
    private void grow() {
        // The current size of the array.
        int old = heap.length;
        // Small arrays roughly double; big ones grow by half (old >> 1).
        int capacity = old + (old < 64 ? old + 2 : old >> 1);
        // A negative number means it got too big for an int and wrapped around.
        if (capacity < 0) {
            // Use almost the biggest possible array.
            capacity = Integer.MAX_VALUE - 8;
            // Still no bigger than before?
            if (capacity <= old) {
                // Throw an error: the queue is full.
                throw new IllegalStateException("Queue too large");
            // End of the if block.
            }
        // End of the if block.
        }
        // Copy the items into the bigger array.
        heap = java.util.Arrays.copyOf(heap, capacity);
    // End of the method grow.
    }

    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Helper: remove the item at a position and repair the heap.
    private Object removeAt(int index) {
        // Record the change.
        modCount++;
        // The last used position; the count drops by one.
        int end = --size;
        // Take the last item to fill the hole.
        Object moved = heap[end];
        // Clear its old slot.
        heap[end] = null;
        // Was the hole at the end?
        if (index == end) {
            // Then we are done.
            return null;
        // End of the if block.
        }
        // Let the moved item sink down to its place.
        siftDown(index, moved);
        // Did it not sink at all?
        if (heap[index] == moved) {
            // Then maybe it must climb up.
            siftUp(index, moved);
            // Did it climb?
            if (heap[index] != moved) {
                // Tell the iterator which item moved to an earlier spot.
                return moved;
            // End of the if block.
            }
        // End of the if block.
        }
        // null: nothing moved where an iterator could miss it.
        return null;
    // End of the method removeAt.
    }

    // Helper: turn a jumbled array into a heap.
    private void heapify() {
        // Start at the last parent and go back to the top (>>> 1 halves).
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            // Sink each parent into place.
            siftDown(i, heap[i]);
        // End of the loop.
        }
    // End of the method heapify.
    }

    // Helper: let an item climb up while it is smaller than its parent.
    private void siftUp(int index, Object element) {
        // Stop at the top.
        while (index > 0) {
            // Find the parent's position.
            int parent = (index - 1) >>> 1;
            // Is the item not smaller than its parent?
            if (compare(element, heap[parent]) >= 0) {
                // Stop climbing (break leaves the loop).
                break;
            // End of the if block.
            }
            // Move the parent down.
            heap[index] = heap[parent];
            // Move up to the parent's spot.
            index = parent;
        // End of the loop.
        }
        // Put the item in its final place.
        heap[index] = element;
    // End of the method siftUp.
    }

    // Helper: let an item sink down while a child is smaller.
    private void siftDown(int index, Object element) {
        // Positions from here on have no children.
        int half = size >>> 1;
        // While this spot has a child...
        while (index < half) {
            // Find the left child.
            int child = 2 * index + 1;
            // Is there a right child that is smaller?
            if (child + 1 < size && compare(heap[child], heap[child + 1]) > 0) {
                // Pick the right child instead.
                child++;
            // End of the if block.
            }
            // Is the item no bigger than the smaller child?
            if (compare(element, heap[child]) <= 0) {
                // Stop sinking.
                break;
            // End of the if block.
            }
            // Move the child up.
            heap[index] = heap[child];
            // Move down to the child's spot.
            index = child;
        // End of the loop.
        }
        // Put the item in its final place.
        heap[index] = element;
    // End of the method siftDown.
    }

    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Helper: decide which item comes first (negative means the first one).
    private int compare(Object first, Object second) {
        // Do we have our own rule?
        if (ordering != null) {
            // Use it.
            return ordering.compare((E) first, (E) second);
        // End of the if block.
        }
        // Otherwise use the item's natural order.
        return ((Comparable<Object>) first).compareTo(second);
    // End of the method compare.
    }

    // The iterator that walks the heap array.
    private final class HeapIterator implements Iterator<E> {
        // A waiting line for items that moved behind our finger during a remove.
        private final ArrayDeque<Object> displaced = new ArrayDeque<>();
        // The next position to visit.
        private int cursor;
        // The position given out last; -1 means none.
        private int lastIndex = -1;
        // The item given out last, if it came from the waiting line.
        private Object lastDisplaced;
        // The change count we expect.
        private int expectedModCount = modCount;

        // This replaces a promised method.
        @Override
        // Is there another item?
        public boolean hasNext() {
            // Yes if there are slots left or items waiting.
            return cursor < size || !displaced.isEmpty();
        // End of the method hasNext.
        }

        // This replaces a promised method.
        @Override
        // Hide a type warning.
        @SuppressWarnings("unchecked")
        // Give the next item.
        public E next() {
            // Did someone else change the queue?
            if (expectedModCount != modCount) {
                // Stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Are there array slots left?
            if (cursor < size) {
                // Note the position and move forward.
                lastIndex = cursor++;
                // It did not come from the waiting line.
                lastDisplaced = null;
                // Give the item.
                return (E) heap[lastIndex];
            // End of the if block.
            }
            // Otherwise it comes from the waiting line.
            lastIndex = -1;
            // Take the first waiting item.
            lastDisplaced = displaced.pollFirst();
            // Nothing left?
            if (lastDisplaced == null) {
                // Throw an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Give the item.
            return (E) lastDisplaced;
        // End of the method next.
        }

        // This replaces a promised method.
        @Override
        // Remove the item given out last.
        public void remove() {
            // Was there none?
            if (lastIndex < 0 && lastDisplaced == null) {
                // Throw an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Did someone else change the queue?
            if (expectedModCount != modCount) {
                // Stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Did the item come from the array?
            if (lastIndex >= 0) {
                // Remove it, and learn if an item moved earlier.
                Object moved = removeAt(lastIndex);
                // Nothing jumped behind us?
                if (moved == null) {
                    // Step back to check this position again.
                    cursor--;
                // Otherwise an item jumped behind our finger.
                } else {
                    // Save it in the waiting line so we do not miss it.
                    displaced.addLast(moved);
                // End of the else block.
                }
                // This position cannot be removed again.
                lastIndex = -1;
            // Otherwise it came from the waiting line.
            } else {
                // Search the array for it.
                for (int i = 0; i < size; i++) {
                    // Is it this exact object?
                    if (heap[i] == lastDisplaced) {
                        // Remove it.
                        removeAt(i);
                        // Stop searching.
                        break;
                    // End of the if block.
                    }
                // End of the loop.
                }
                // It cannot be removed again.
                lastDisplaced = null;
            // End of the else block.
            }
            // Accept the change we made ourselves.
            expectedModCount = modCount;
        // End of the method remove.
        }
    // End of the class HeapIterator.
    }
// End of the class PriorityQueue.
}
