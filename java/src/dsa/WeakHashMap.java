// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made ReferenceQueue from Java so we can use it here.
import java.lang.ref.ReferenceQueue;
// Borrow the ready-made WeakReference from Java so we can use it here.
import java.lang.ref.WeakReference;
// Borrow the ready-made AbstractMap from Java so we can use it here.
import java.util.AbstractMap;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made Set from Java so we can use it here.
import java.util.Set;

// A map (key to value pairs) that forgets a pair once nothing else is using its key; <K, V> mean any key and value types.
public class WeakHashMap<K, V> extends AbstractMap<K, V> {
    // A stand-in object used to represent a null (missing) key.
    private static final Object NULL_KEY = new Object();

    // A box for one pair; a WeakReference holds the key so loosely that Java may still throw the key away.
    private static final class Node<V> extends WeakReference<Object> {
        // The key's hash (a number used to pick a spot quickly); "final" means it never changes.
        private final int hash;
        // The value stored with the key.
        private V value;
        // The next box in the same bucket (a small chain).
        private Node<V> next;

        // Constructor (builds a box).
        private Node(Object key, ReferenceQueue<Object> queue, int hash, V value, Node<V> next) {
            // Hold the key weakly, and report to the queue when the key is thrown away.
            super(key, queue);
            // Remember the hash.
            this.hash = hash;
            // Remember the value.
            this.value = value;
            // Link to the next box.
            this.next = next;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // A queue (line) where Java puts boxes whose keys have been thrown away.
    private final ReferenceQueue<Object> queue = new ReferenceQueue<>();
    // How full the table may get before it grows.
    private final float loadFactor;
    // The table: an array (row of numbered slots) of chains.
    private Node<V>[] table;
    // How many pairs are stored.
    private int size;
    // Counts changes, so walkers can notice the map changed under them.
    private int modCount;

    // Constructor with default settings.
    public WeakHashMap() {
        // Start with 16 slots and grow at 75% full.
        this(16, 0.75f);
    // End of the method WeakHashMap.
    }

    // Constructor with a chosen starting size.
    public WeakHashMap(int initialCapacity) {
        // Use the usual 75% limit.
        this(initialCapacity, 0.75f);
    // End of the method WeakHashMap.
    }

    // Constructor with size and fill limit.
    public WeakHashMap(int initialCapacity, float loadFactor) {
        // A negative size is wrong.
        if (initialCapacity < 0) {
            // Stop with an error.
            throw new IllegalArgumentException("Negative capacity: " + initialCapacity);
        // End of the if block.
        }
        // The fill limit must be above zero (this also catches "not a number").
        if (!(loadFactor > 0)) {
            // Stop with an error.
            throw new IllegalArgumentException("Invalid load factor: " + loadFactor);
        // End of the if block.
        }
        // Remember the fill limit.
        this.loadFactor = loadFactor;
        // Start from 1 slot...
        int capacity = 1;
        // ...and keep growing until big enough (at most about a billion)...
        while (capacity < initialCapacity && capacity < (1 << 30)) {
            // ...by doubling (<<= 1 means multiply by 2).
            capacity <<= 1;
        // End of the loop.
        }
        // Create the empty table.
        table = newTable(capacity);
    // End of the method WeakHashMap.
    }

    // Constructor that copies another map.
    public WeakHashMap(Map<? extends K, ? extends V> map) {
        // Pick a size big enough to hold it all.
        this((int) (map.size() / 0.75f) + 1, 0.75f);
        // Copy every pair in.
        putAll(map);
    // End of the method WeakHashMap.
    }

    // Tell Java not to warn about the type tricks below.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Helper that makes an empty table.
    private Node<V>[] newTable(int capacity) {
        // Create the array of slots.
        return (Node<V>[]) new Node[capacity];
    // End of the method newTable.
    }

    // Helper: swap a null key for the stand-in.
    private static Object mask(Object key) {
        // If the key is null use NULL_KEY, else the key itself.
        return key == null ? NULL_KEY : key;
    // End of the method mask.
    }

    // Tell Java not to warn about the type change.
    @SuppressWarnings("unchecked")
    // Helper: turn the stand-in back into null.
    private K unmask(Object key) {
        // If it is the stand-in give null, else the key.
        return key == NULL_KEY ? null : (K) key;
    // End of the method unmask.
    }

    // Helper: work out a key's hash number.
    private static int hash(Object key) {
        // Ask the key for its number.
        int hash = key.hashCode();
        // Mix the high bits into the low bits so keys spread out better.
        return hash ^ (hash >>> 16);
    // End of the method hash.
    }

    // Helper: clean out pairs whose keys Java threw away.
    private void expunge() {
        // Take each dead box from the queue until none are left.
        for (Object stale = queue.poll(); stale != null; stale = queue.poll()) {
            // Remove it from its chain.
            unlink((Node<?>) stale);
        // End of the loop.
        }
    // End of the method expunge.
    }

    // Helper: cut one box out of its chain.
    private void unlink(Node<?> target) {
        // Find its slot; & (size-1) turns the hash into a slot number.
        int index = target.hash & (table.length - 1);
        // The box before the current one (none yet).
        Node<V> previous = null;
        // Walk along the chain.
        for (Node<V> node = table[index]; node != null; node = node.next) {
            // Is this the box to remove?
            if (node == target) {
                // Was it first in the chain?
                if (previous == null) {
                    // Then the slot now starts with the next box.
                    table[index] = node.next;
                // Otherwise...
                } else {
                    // ...the box before skips over it.
                    previous.next = node.next;
                // End of the else block.
                }
                // One pair fewer.
                size--;
                // Done.
                return;
            // End of the if block.
            }
            // Remember this box as the previous one.
            previous = node;
        // End of the loop.
        }
    // End of the method unlink.
    }

    // Helper: find the box for a key.
    private Node<V> find(Object key) {
        // First clean out dead pairs.
        expunge();
        // Handle null keys.
        Object masked = mask(key);
        // Get the hash.
        int hash = hash(masked);
        // Walk the chain in the right slot.
        for (Node<V> node = table[hash & (table.length - 1)]; node != null; node = node.next) {
            // Get the key from the box (it may be gone, giving null).
            Object stored = node.get();
            // Same hash, key still alive, and equal to what we look for?
            if (node.hash == hash && stored != null && (stored == masked || stored.equals(masked))) {
                // Found it.
                return node;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return null;
    // End of the method find.
    }

    // This replaces an inherited method.
    @Override
    // How many pairs are there?
    public int size() {
        // Clean out dead pairs first.
        expunge();
        // Return the count.
        return size;
    // End of the method size.
    }

    // This replaces an inherited method.
    @Override
    // Is the key present?
    public boolean containsKey(Object key) {
        // True if a box was found.
        return find(key) != null;
    // End of the method containsKey.
    }

    // This replaces an inherited method.
    @Override
    // Get the value for a key.
    public V get(Object key) {
        // Find its box.
        Node<V> node = find(key);
        // Give the value, or null if there is no box.
        return node == null ? null : node.value;
    // End of the method get.
    }

    // This replaces an inherited method.
    @Override
    // Store a value under a key.
    public V put(K key, V value) {
        // Look for the key already.
        Node<V> existing = find(key);
        // Is it there?
        if (existing != null) {
            // Remember the old value.
            V previous = existing.value;
            // Put in the new one.
            existing.value = value;
            // Return the old value.
            return previous;
        // End of the if block.
        }
        // Handle a null key.
        Object masked = mask(key);
        // Get the hash.
        int hash = hash(masked);
        // Choose the slot.
        int index = hash & (table.length - 1);
        // Add a new box at the front of that slot's chain.
        table[index] = new Node<>(masked, queue, hash, value, table[index]);
        // One pair more.
        size++;
        // Note that the map changed.
        modCount++;
        // Is the table too full, and can it still grow?
        if (size > table.length * loadFactor && table.length < (1 << 30)) {
            // Make it bigger.
            resize();
        // End of the if block.
        }
        // There was no old value.
        return null;
    // End of the method put.
    }

    // Helper: double the table size.
    private void resize() {
        // Make a table twice as big.
        Node<V>[] expanded = newTable(table.length << 1);
        // Go through every old slot.
        for (Node<V> bucket : table) {
            // Start at the first box of the chain.
            Node<V> node = bucket;
            // While there are boxes...
            while (node != null) {
                // Remember the next one before we change links.
                Node<V> following = node.next;
                // Find its slot in the new table.
                int index = node.hash & (expanded.length - 1);
                // Point it at whatever is already there.
                node.next = expanded[index];
                // Put it first in that slot.
                expanded[index] = node;
                // Move on to the next box.
                node = following;
            // End of the loop.
            }
        // End of the loop.
        }
        // Use the new table from now on.
        table = expanded;
    // End of the method resize.
    }

    // This replaces an inherited method.
    @Override
    // Remove a key.
    public V remove(Object key) {
        // Find its box.
        Node<V> node = find(key);
        // Not found?
        if (node == null) {
            // Return null.
            return null;
        // End of the if block.
        }
        // Cut the box out.
        unlink(node);
        // Note that the map changed.
        modCount++;
        // Return the removed value.
        return node.value;
    // End of the method remove.
    }

    // This replaces an inherited method.
    @Override
    // Remove everything.
    public void clear() {
        // Empty the queue of dead boxes.
        while (queue.poll() != null) {
            // Hint to the computer that we are spinning in a short loop.
            Thread.onSpinWait();
        // End of the loop.
        }
        // Set every slot to empty.
        java.util.Arrays.fill(table, null);
        // No pairs left.
        size = 0;
        // Note that the map changed.
        modCount++;
    // End of the method clear.
    }

    // This replaces an inherited method.
    @Override
    // Give a view of all the pairs as a set.
    public Set<Map.Entry<K, V>> entrySet() {
        // Build the set right here.
        return new AbstractSet<>() {
            // This replaces a method.
            @Override
            // How many pairs?
            public int size() {
                // Ask the map.
                return WeakHashMap.this.size();
            // End of the method size.
            }

            // This replaces a method.
            @Override
            // Empty the set.
            public void clear() {
                // Empty the map.
                WeakHashMap.this.clear();
            // End of the method clear.
            }

            // This replaces a method.
            @Override
            // Give a walker (iterator) over the pairs.
            public Iterator<Map.Entry<K, V>> iterator() {
                // Make a new one.
                return new EntryIterator();
            // End of the method iterator.
            }
        // End of this small class that was written in place.
        };
    // End of the method entrySet.
    }

    // The walker class that visits each pair one by one.
    private final class EntryIterator implements Iterator<Map.Entry<K, V>> {
        // The next slot to look at.
        private int bucket;
        // The next box to check in the chain.
        private Node<V> cursor;
        // A strong hold on the next key, so it cannot vanish before we return it.
        private Object nextKey;
        // The box for that key.
        private Node<V> nextNode;
        // The key given out last (used by remove).
        private Object lastKey;
        // The change count we expect.
        private int expected = modCount;

        // Constructor of the walker.
        private EntryIterator() {
            // Clean out dead pairs first.
            expunge();
            // Find the first pair.
            advance();
        // End of the method EntryIterator.
        }

        // Helper: look ahead to the next living pair.
        private void advance() {
            // Forget the old next key.
            nextKey = null;
            // And its box.
            nextNode = null;
            // Keep looking until we find a living key.
            while (nextKey == null) {
                // Is the current chain finished?
                if (cursor == null) {
                    // Have we checked every slot?
                    if (bucket >= table.length) {
                        // Then stop: nothing left.
                        return;
                    // End of the if block.
                    }
                    // Go to the next slot's chain.
                    cursor = table[bucket++];
                // Otherwise...
                } else {
                    // ...read this box's key (null if it was thrown away).
                    nextKey = cursor.get();
                    // Remember the box.
                    nextNode = cursor;
                    // Move along the chain.
                    cursor = cursor.next;
                // End of the else block.
                }
            // End of the loop.
            }
        // End of the method advance.
        }

        // This replaces a promised method.
        @Override
        // Is there another pair?
        public boolean hasNext() {
            // Yes if a next key is waiting.
            return nextKey != null;
        // End of the method hasNext.
        }

        // This replaces a promised method.
        @Override
        // Give the next pair.
        public Map.Entry<K, V> next() {
            // Did the map change while we were walking?
            if (expected != modCount) {
                // Stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Is nothing left?
            if (nextKey == null) {
                // Stop with an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Remember which key we are giving out.
            lastKey = nextKey;
            // Turn a stand-in back into null.
            K key = unmask(nextKey);
            // Keep its box.
            Node<V> node = nextNode;
            // Look ahead for the following pair.
            advance();
            // Build the pair object to return.
            return new Map.Entry<>() {
                // This replaces a promised method.
                @Override
                // Read the key.
                public K getKey() {
                    // Give it.
                    return key;
                // End of the method getKey.
                }

                // This replaces a promised method.
                @Override
                // Read the value.
                public V getValue() {
                    // Take it from the box.
                    return node.value;
                // End of the method getValue.
                }

                // This replaces a promised method.
                @Override
                // Change the value.
                public V setValue(V value) {
                    // Remember the old one.
                    V previous = node.value;
                    // Store the new one in the box.
                    node.value = value;
                    // Return the old one.
                    return previous;
                // End of the method setValue.
                }

                // This replaces an inherited method.
                @Override
                // Is this pair equal to another object?
                public boolean equals(Object other) {
                    // It must also be a pair...
                    return other instanceof Map.Entry<?, ?> entry
                            // ...with an equal key and an equal value.
                            && Objects.equals(key, entry.getKey()) && Objects.equals(node.value, entry.getValue());
                // End of the method equals.
                }

                // This replaces an inherited method.
                @Override
                // A number summing up the pair.
                public int hashCode() {
                    // Mix the key's number and the value's number.
                    return Objects.hashCode(key) ^ Objects.hashCode(node.value);
                // End of the method hashCode.
                }
            // End of this small class that was written in place.
            };
        // End of the method next.
        }

        // This replaces a promised method.
        @Override
        // Remove the pair that was just given out.
        public void remove() {
            // Was nothing given out yet (or already removed)?
            if (lastKey == null) {
                // Stop with an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Did the map change by other means?
            if (expected != modCount) {
                // Stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Remove it from the map.
            WeakHashMap.this.remove(unmask(lastKey));
            // Do not allow removing it twice.
            lastKey = null;
            // Accept the new change count.
            expected = modCount;
        // End of the method remove.
        }
    // End of the class EntryIterator.
    }
// End of the class WeakHashMap.
}
