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

// Our own HashSet: a collection with no repeats that finds items very quickly. E is a generic, a stand-in for any item type.
public class HashSet<E> extends AbstractSet<E> implements Cloneable, Serializable {
    // A version number Java checks when loading a saved copy.
    private static final long serialVersionUID = 1L;
    // The usual starting number of buckets.
    private static final int DEFAULT_CAPACITY = 16;
    // Grow when the set is 75 percent as full as the bucket count.
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    // A Node is one link in a chain of items that share a bucket.
    private static final class Node<E> {
        // The stored item.
        private final E value;
        // Its hash, a number computed from the item to pick a bucket.
        private final int hash;
        // The next link in the same bucket.
        private Node<E> next;

        // Builds a link.
        private Node(E value, int hash, Node<E> next) {
            // Store the item.
            this.value = value;
            // Store its hash.
            this.hash = hash;
            // Store what comes next.
            this.next = next;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // An array (row of boxes) of buckets; transient means Java does not save it automatically.
    private transient Node<E>[] buckets;
    // How full it may get before growing.
    private final float loadFactor;
    // How many items are stored.
    private int size;
    // Counts changes, so a loop can notice surprise changes.
    private transient int modCount;

    // Makes an empty set.
    public HashSet() {
        // Use the default settings.
        this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
    // End of the method HashSet.
    }

    // Makes a set with a chosen starting size.
    public HashSet(int initialCapacity) {
        // Use the default load factor.
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    // End of the method HashSet.
    }

    // Silence some type warnings.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Makes a set with chosen size and load factor.
    public HashSet(int initialCapacity, float loadFactor) {
        // A negative size is wrong...
        if (initialCapacity < 0) {
            // so report an error.
            throw new IllegalArgumentException("Negative capacity: " + initialCapacity);
        // End of the if block.
        }
        // The load factor must be a positive real number (NaN means "not a number")...
        if (!(loadFactor > 0) || Float.isNaN(loadFactor)) {
            // otherwise report an error.
            throw new IllegalArgumentException("Invalid load factor: " + loadFactor);
        // End of the if block.
        }
        // Remember the load factor.
        this.loadFactor = loadFactor;
        // Start the bucket count at 1.
        int capacity = 1;
        // Loop (repeat) until it is big enough, up to about a billion.
        while (capacity < Math.max(1, initialCapacity) && capacity < (1 << 30)) {
            // <<= 1 doubles it, so it is always a power of two.
            capacity <<= 1;
        // End of the loop.
        }
        // Create the bucket array.
        buckets = (Node<E>[]) new Node[capacity];
    // End of the method HashSet.
    }

    // Makes a set filled from another group.
    public HashSet(Collection<? extends E> collection) {
        // Choose a size big enough
        this(Math.max(DEFAULT_CAPACITY,
                // to hold them all without growing right away.
                (int) (collection.size() / DEFAULT_LOAD_FACTOR) + 1), DEFAULT_LOAD_FACTOR);
        // For each item...
        for (E value : collection) {
            // add it (repeats are skipped).
            addInternal(value);
        // End of the loop.
        }
    // End of the method HashSet.
    }

    // This replaces a method promised by the parent type.
    @Override
    // Tells how many items there are.
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // Checks whether an item is present.
    public boolean contains(Object value) {
        // Compute its hash.
        int hash = spread(value);
        // Walk the chain in its bucket.
        for (Node<E> node = buckets[index(hash, buckets.length)]; node != null; node = node.next) {
            // Same hash and equal value?
            if (node.hash == hash && Objects.equals(node.value, value)) {
                // Then it is here.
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
    // Adds an item.
    public boolean add(E value) {
        // Let the helper do it.
        return addInternal(value);
    // End of the method add.
    }

    // Helper that adds if not already present.
    private boolean addInternal(E value) {
        // Compute the hash.
        int hash = spread(value);
        // Pick the bucket.
        int index = index(hash, buckets.length);
        // Look through that bucket's chain.
        for (Node<E> node = buckets[index]; node != null; node = node.next) {
            // If an equal item is there...
            if (node.hash == hash && Objects.equals(node.value, value)) {
                // do not add it again.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Put a new link at the front of the chain.
        buckets[index] = new Node<>(value, hash, buckets[index]);
        // One more item.
        size++;
        // Note the change.
        modCount++;
        // If it is getting too full...
        if (size > buckets.length * loadFactor) {
            // make more buckets.
            resize();
        // End of the if block.
        }
        // It was added.
        return true;
    // End of the method addInternal.
    }

    // This replaces a promised method.
    @Override
    // Removes an item.
    public boolean remove(Object value) {
        // Compute its hash.
        int hash = spread(value);
        // Find its bucket.
        int index = index(hash, buckets.length);
        // The link before the current one (none yet).
        Node<E> previous = null;
        // Start at the front of the chain.
        Node<E> current = buckets[index];
        // While there are links to check...
        while (current != null) {
            // Is this the item?
            if (current.hash == hash && Objects.equals(current.value, value)) {
                // If it is the first link...
                if (previous == null) {
                    // the bucket now starts at the next one.
                    buckets[index] = current.next;
                // Otherwise...
                } else {
                    // the previous link skips over it.
                    previous.next = current.next;
                // End of the else block.
                }
                // One item less.
                size--;
                // Note the change.
                modCount++;
                // Report success.
                return true;
            // End of the if block.
            }
            // Move along: this becomes the previous,
            previous = current;
            // and go to the next.
            current = current.next;
        // End of the loop.
        }
        // The item was not there.
        return false;
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Empties the set.
    public void clear() {
        // Only if it has items.
        if (size != 0) {
            // Empty every bucket.
            java.util.Arrays.fill(buckets, null);
            // No items left.
            size = 0;
            // Note the change.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Gives an iterator, a helper that hands out items one by one.
    public Iterator<E> iterator() {
        // Create one.
        return new HashIterator();
    // End of the method iterator.
    }

    // This replaces a standard method.
    @Override
    // Makes a copy of the set.
    public Object clone() {
        // Make an empty set with the same settings.
        HashSet<E> copy = new HashSet<>(buckets.length, loadFactor);
        // Add all items to it.
        copy.addAll(this);
        // Return the copy.
        return copy;
    // End of the method clone.
    }

    // Java calls this to save the set.
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the ordinary fields (load factor and size).
        output.defaultWriteObject();
        // For each item...
        for (E value : this) {
            // save it.
            output.writeObject(value);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Java calls this to load a saved set.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the ordinary fields.
        input.defaultReadObject();
        // A negative size means broken data...
        if (size < 0) {
            // so report it.
            throw new InvalidObjectException("Negative size: " + size);
        // End of the if block.
        }
        // Remember how many items to read.
        int expectedSize = size;
        // Reset the count; adding will count again.
        size = 0;
        // Start with 1 bucket.
        int capacity = 1;
        // Double until the items fit comfortably.
        while (capacity < (1 << 30) && expectedSize > capacity * loadFactor) {
            // Double.
            capacity <<= 1;
        // End of the loop.
        }
        // Create the buckets.
        allocateBuckets(capacity);
        // Repeat once per saved item.
        for (int i = 0; i < expectedSize; i++) {
            // Silence a type warning.
            @SuppressWarnings("unchecked")
            // Read the item.
            E value = (E) input.readObject();
            // Add it.
            addInternal(value);
        // End of the loop.
        }
        // A freshly loaded set has no changes yet.
        modCount = 0;
    // End of the method readObject.
    }

    // Helper that creates a new bucket array.
    private void allocateBuckets(int capacity) {
        // Silence type warnings.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // Make the array.
        Node<E>[] newBuckets = (Node<E>[]) new Node[capacity];
        // Use it.
        buckets = newBuckets;
    // End of the method allocateBuckets.
    }

    // Makes the table bigger.
    private void resize() {
        // If already at the biggest size...
        if (buckets.length == (1 << 30)) {
            // do nothing.
            return;
        // End of the if block.
        }
        // Silence type warnings.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // A new array twice as long.
        Node<E>[] expanded = (Node<E>[]) new Node[buckets.length << 1];
        // For each old bucket...
        for (Node<E> bucket : buckets) {
            // start at its first link.
            Node<E> current = bucket;
            // While there are links...
            while (current != null) {
                // remember the next one before changing anything.
                Node<E> next = current.next;
                // Work out the new bucket.
                int index = index(current.hash, expanded.length);
                // Point this link at what is already there,
                current.next = expanded[index];
                // and put it at the front of that bucket.
                expanded[index] = current;
                // Go to the remembered next link.
                current = next;
            // End of the loop.
            }
        // End of the loop.
        }
        // Use the new buckets.
        buckets = expanded;
    // End of the method resize.
    }

    // Turns an item into a well-mixed hash number.
    private static int spread(Object value) {
        // null gets 0; otherwise ask the item for its hash code.
        int hash = value == null ? 0 : value.hashCode();
        // Mix the high bits into the low bits so items spread out better.
        return hash ^ (hash >>> 16);
    // End of the method spread.
    }

    // Turns a hash into a bucket number.
    private static int index(int hash, int capacity) {
        // & (capacity - 1) keeps the low bits, giving 0 to capacity-1.
        return hash & (capacity - 1);
    // End of the method index.
    }

    // The iterator class.
    private final class HashIterator implements Iterator<E> {
        // Remember the change count.
        private int expectedModCount = modCount;
        // The next bucket to look in.
        private int bucketIndex;
        // The next link to hand out.
        private Node<E> next;
        // The link given most recently.
        private Node<E> lastReturned;

        // Builds the iterator.
        private HashIterator() {
            // Find the first item.
            advanceBucket();
        // End of the method HashIterator.
        }

        // This replaces a promised method.
        @Override
        // Is there another item?
        public boolean hasNext() {
            // Yes if a next link is waiting.
            return next != null;
        // End of the method hasNext.
        }

        // This replaces a promised method.
        @Override
        // Gives the next item.
        public E next() {
            // Fail if the set changed unexpectedly.
            checkForModification();
            // If nothing is left...
            if (next == null) {
                // report an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // This is the one we give now.
            lastReturned = next;
            // Step along the chain.
            next = next.next;
            // If the chain ended...
            if (next == null) {
                // move to the next non-empty bucket.
                advanceBucket();
            // End of the if block.
            }
            // Return the item.
            return lastReturned.value;
        // End of the method next.
        }

        // This replaces a promised method.
        @Override
        // Removes the item just given.
        public void remove() {
            // Fail if the set changed unexpectedly.
            checkForModification();
            // If there is none...
            if (lastReturned == null) {
                // report an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Remove it from the set.
            HashSet.this.remove(lastReturned.value);
            // Block removing twice.
            lastReturned = null;
            // Our own removal added one change, so expect it.
            expectedModCount++;
        // End of the method remove.
        }

        // Moves to the next bucket that has something.
        private void advanceBucket() {
            // While nothing is found and buckets remain...
            while (next == null && bucketIndex < buckets.length) {
                // look in the next bucket.
                next = buckets[bucketIndex++];
            // End of the loop.
            }
        // End of the method advanceBucket.
        }

        // Safety check.
        private void checkForModification() {
            // If the change counts differ...
            if (expectedModCount != modCount) {
                // stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
        // End of the method checkForModification.
        }
    // End of the class HashIterator.
    }
// End of the class HashSet.
}
