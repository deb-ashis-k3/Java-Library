// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made IOException from Java so we can use it here.
import java.io.IOException;
// Borrow the ready-made InvalidObjectException from Java so we can use it here.
import java.io.InvalidObjectException;
// Borrow the ready-made ObjectInputStream from Java so we can use it here.
import java.io.ObjectInputStream;
// Borrow the ready-made ObjectOutputStream from Java so we can use it here.
import java.io.ObjectOutputStream;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// A set keeps no duplicates. This one also remembers the order items were added. E is a generic: any item type.
public class LinkedHashSet<E> extends AbstractSet<E> implements Cloneable, Serializable {
    // A version number Java checks when loading a saved set.
    private static final long serialVersionUID = 1L;
    // The starting number of buckets.
    private static final int DEFAULT_CAPACITY = 16;

    // A Node is one box holding one item.
    private static final class Node<E> {
        // The item; "final" means it never changes.
        private final E value;
        // Its hash: a number made from the item that decides its bucket.
        private final int hash;
        // The next box in the same bucket (a bucket is a slot holding a small chain).
        private Node<E> bucketNext;
        // The box added just before this one.
        private Node<E> before;
        // The box added just after this one.
        private Node<E> after;

        // A constructor builds a new box.
        private Node(E value, int hash, Node<E> bucketNext) {
            // Remember the item.
            this.value = value;
            // Remember the hash.
            this.hash = hash;
            // Link to the rest of the bucket's chain.
            this.bucketNext = bucketNext;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The array (numbered row) of buckets; "transient" means not saved automatically.
    private transient Node<E>[] buckets;
    // The oldest box.
    private transient Node<E> first;
    // The newest box.
    private transient Node<E> last;
    // How many items there are.
    private int size;
    // Counts changes, so iterators can notice them.
    private transient int modCount;

    // Build an empty set with the normal size.
    public LinkedHashSet() {
        // Call the constructor below.
        this(DEFAULT_CAPACITY);
    // End of the method LinkedHashSet.
    }

    // Hide Java warnings about generic types.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Build an empty set with a chosen number of buckets.
    public LinkedHashSet(int initialCapacity) {
        // A negative size makes no sense.
        if (initialCapacity < 0) {
            // Throw an error (stop and complain).
            throw new IllegalArgumentException("Negative capacity: " + initialCapacity);
        // End of the if block.
        }
        // Start at 1.
        int capacity = 1;
        // A loop repeats code: grow until big enough, up to about a billion.
        while (capacity < Math.max(1, initialCapacity) && capacity < (1 << 30)) {
            // Double it (<<= 1 shifts bits, which multiplies by 2).
            capacity <<= 1;
        // End of the loop.
        }
        // Create the buckets; a power of two makes picking a bucket quick.
        buckets = (Node<E>[]) new Node[capacity];
    // End of the method LinkedHashSet.
    }

    // Build a set from another collection.
    public LinkedHashSet(Collection<? extends E> collection) {
        // Start with plenty of room.
        this(Math.max(DEFAULT_CAPACITY, collection.size() * 2));
        // Visit each item.
        for (E value : collection) {
            // Add it (duplicates are skipped).
            addInternal(value);
        // End of the loop.
        }
    // End of the method LinkedHashSet.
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
    // Is this item in the set?
    public boolean contains(Object value) {
        // Compute its hash.
        int hash = spread(value);
        // Walk the chain in its bucket (& picks the bucket number).
        for (Node<E> node = buckets[hash & (buckets.length - 1)]; node != null; node = node.bucketNext) {
            // Same hash and equal value?
            if (node.hash == hash && Objects.equals(node.value, value)) {
                // Found it.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return false;
    // End of the method contains.
    }

    // This replaces a promised method.
    @Override
    // Add an item.
    public boolean add(E value) {
        // Use the helper.
        return addInternal(value);
    // End of the method add.
    }

    // Helper that does the adding.
    private boolean addInternal(E value) {
        // Compute the hash.
        int hash = spread(value);
        // Pick the bucket.
        int index = hash & (buckets.length - 1);
        // Look through that bucket.
        for (Node<E> node = buckets[index]; node != null; node = node.bucketNext) {
            // Already there?
            if (node.hash == hash && Objects.equals(node.value, value)) {
                // false: sets never keep duplicates.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Make a new box at the front of the bucket's chain.
        Node<E> added = new Node<>(value, hash, buckets[index]);
        // Put it in the bucket.
        buckets[index] = added;
        // In the order list, it comes after the newest box.
        added.before = last;
        // Was the set empty?
        if (last == null) {
            // Then it is also the oldest.
            first = added;
        // Otherwise there was a newest box.
        } else {
            // Point it forward to the new one.
            last.after = added;
        // End of the else block.
        }
        // The new box is now the newest.
        last = added;
        // One more item.
        size++;
        // Record the change.
        modCount++;
        // More than three quarters full?
        if (size > buckets.length * 0.75f) {
            // Make more buckets.
            resize();
        // End of the if block.
        }
        // true: it was added.
        return true;
    // End of the method addInternal.
    }

    // This replaces a promised method.
    @Override
    // Remove an item.
    public boolean remove(Object value) {
        // Compute its hash.
        int hash = spread(value);
        // Pick the bucket.
        int index = hash & (buckets.length - 1);
        // The box before the one we check.
        Node<E> previous = null;
        // Start at the head of the chain.
        Node<E> current = buckets[index];
        // Keep looking while there are boxes.
        while (current != null) {
            // Is this the one?
            if (current.hash == hash && Objects.equals(current.value, value)) {
                // Is it first in the chain?
                if (previous == null) {
                    // Then the bucket starts at the next box.
                    buckets[index] = current.bucketNext;
                // Otherwise it is further along.
                } else {
                    // Skip over it.
                    previous.bucketNext = current.bucketNext;
                // End of the else block.
                }
                // Also take it out of the order list.
                unlinkOrder(current);
                // One item fewer.
                size--;
                // Record the change.
                modCount++;
                // true: removed.
                return true;
            // End of the if block.
            }
            // Remember this box.
            previous = current;
            // Move to the next.
            current = current.bucketNext;
        // End of the loop.
        }
        // false: it was not there.
        return false;
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Empty the set.
    public void clear() {
        // Is there anything to remove?
        if (size != 0) {
            // Blank out every bucket.
            java.util.Arrays.fill(buckets, null);
            // No oldest or newest box now.
            first = last = null;
            // Zero items.
            size = 0;
            // Record the change.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator: a finger that visits items in the order added.
    public Iterator<E> iterator() {
        // Create it right here.
        return new Iterator<E>() {
            // Start at the oldest box.
            private Node<E> next = first;
            // The box given out last.
            private Node<E> lastReturned;
            // The change count we expect.
            private int expectedModCount = modCount;

            // This replaces a promised method.
            @Override
            // Is there another item?
            public boolean hasNext() {
                // Yes if a box is waiting.
                return next != null;
            // End of the method hasNext.
            }

            // This replaces a promised method.
            @Override
            // Give the next item.
            public E next() {
                // Make sure nobody else changed the set.
                checkForModification();
                // Nothing left?
                if (next == null) {
                    // Throw an error.
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Remember this box.
                lastReturned = next;
                // Move to the one added after it.
                next = next.after;
                // Give its item.
                return lastReturned.value;
            // End of the method next.
            }

            // This replaces a promised method.
            @Override
            // Remove the item given out last.
            public void remove() {
                // Make sure nobody else changed the set.
                checkForModification();
                // Was there none?
                if (lastReturned == null) {
                    // Throw an error.
                    throw new IllegalStateException();
                // End of the if block.
                }
                // Remove it from the set ("LinkedHashSet.this" is the outer set).
                LinkedHashSet.this.remove(lastReturned.value);
                // It cannot be removed twice.
                lastReturned = null;
                // Accept the change we made ourselves.
                expectedModCount++;
            // End of the method remove.
            }

            // Helper: notice outside changes.
            private void checkForModification() {
                // Do the change counts differ?
                if (expectedModCount != modCount) {
                    // Stop with an error.
                    throw new ConcurrentModificationException();
                // End of the if block.
                }
            // End of the method checkForModification.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // This replaces a promised method.
    @Override
    // Make a copy of this set.
    public Object clone() {
        // A new empty set with the same number of buckets.
        LinkedHashSet<E> copy = new LinkedHashSet<>(buckets.length);
        // Add all our items in order.
        copy.addAll(this);
        // Give back the copy.
        return copy;
    // End of the method clone.
    }

    // Java calls this when saving the set to a file.
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields, such as size.
        output.defaultWriteObject();
        // Walk the boxes oldest first.
        for (Node<E> node = first; node != null; node = node.after) {
            // Save each item.
            output.writeObject(node.value);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Java calls this when reading a saved set.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the normal fields.
        input.defaultReadObject();
        // A negative size means broken data.
        if (size < 0) {
            // Throw an error.
            throw new InvalidObjectException("Negative size: " + size);
        // End of the if block.
        }
        // Remember how many items to read.
        int expectedSize = size;
        // Reset the count, since adding counts again.
        size = 0;
        // Start with one bucket.
        int capacity = 1;
        // Grow until the items fit comfortably.
        while (capacity < (1 << 30) && expectedSize > capacity * 0.75f) {
            // Double it.
            capacity <<= 1;
        // End of the loop.
        }
        // Create the buckets.
        allocateBuckets(capacity);
        // Once for each saved item...
        for (int i = 0; i < expectedSize; i++) {
            // Hide a type warning.
            @SuppressWarnings("unchecked")
            // Read one item.
            E value = (E) input.readObject();
            // Add it.
            addInternal(value);
        // End of the loop.
        }
        // A freshly loaded set has no recorded changes.
        modCount = 0;
    // End of the method readObject.
    }

    // Helper: take a box out of the order list.
    private void unlinkOrder(Node<E> node) {
        // Is it the oldest?
        if (node.before == null) {
            // Then the next one is now the oldest.
            first = node.after;
        // Otherwise there is an older box.
        } else {
            // Point it past this box.
            node.before.after = node.after;
        // End of the else block.
        }
        // Is it the newest?
        if (node.after == null) {
            // Then the previous one is now the newest.
            last = node.before;
        // Otherwise there is a newer box.
        } else {
            // Point it back past this box.
            node.after.before = node.before;
        // End of the else block.
        }
    // End of the method unlinkOrder.
    }

    // Helper: double the number of buckets.
    private void resize() {
        // Already as big as allowed?
        if (buckets.length == (1 << 30)) {
            // Then stop (return leaves the method).
            return;
        // End of the if block.
        }
        // Hide type warnings.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // A new array twice as long (<< 1 doubles).
        Node<E>[] expanded = (Node<E>[]) new Node[buckets.length << 1];
        // Visit every box in order.
        for (Node<E> node = first; node != null; node = node.after) {
            // Find its new bucket.
            int index = node.hash & (expanded.length - 1);
            // Link it to what is already there.
            node.bucketNext = expanded[index];
            // Put it at the front.
            expanded[index] = node;
        // End of the loop.
        }
        // Use the new buckets.
        buckets = expanded;
    // End of the method resize.
    }

    // Helper: create an empty bucket array.
    private void allocateBuckets(int capacity) {
        // Hide type warnings.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // Make the array.
        Node<E>[] newBuckets = (Node<E>[]) new Node[capacity];
        // Use it.
        buckets = newBuckets;
    // End of the method allocateBuckets.
    }

    // Helper: turn a value into a mixed-up hash number.
    private static int spread(Object value) {
        // null gets 0, otherwise ask the value for its hash code.
        int hash = value == null ? 0 : value.hashCode();
        // Mix the high bits into the low ones (^ mixes, >>> slides right) so buckets fill more evenly.
        return hash ^ (hash >>> 16);
    // End of the method spread.
    }
// End of the class LinkedHashSet.
}
