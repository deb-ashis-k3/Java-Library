// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made ArrayList from Java so we can use it here.
import java.util.ArrayList;
// Borrow the ready-made Collections from Java so we can use it here.
import java.util.Collections;
// Borrow the ready-made List from Java so we can use it here.
import java.util.List;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// Our own simple map: it stores key-value pairs, like name and phone number. K and V are generics: any key type and value type.
public class DsaHashMap<K, V> {
    // The number of buckets to start with (a bucket is a slot holding a small chain).
    private static final int DEFAULT_CAPACITY = 16;
    // Grow when more than 75% full, so chains stay short.
    private static final float LOAD_FACTOR = 0.75f;

    // A Node is one key-value pair in a chain.
    private static final class Node<K, V> {
        // The key; "final" means it never changes.
        private final K key;
        // The value, which can change.
        private V value;
        // The next pair in the same bucket.
        private Node<K, V> next;

        // A constructor builds a new pair.
        private Node(K key, V value, Node<K, V> next) {
            // Remember the key.
            this.key = key;
            // Remember the value.
            this.value = value;
            // Remember the next pair.
            this.next = next;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The array (numbered row) of buckets.
    private Node<K, V>[] buckets;
    // How many pairs we hold.
    private int size;

    // Build an empty map with the normal size.
    public DsaHashMap() {
        // Call the constructor below.
        this(DEFAULT_CAPACITY);
    // End of the method DsaHashMap.
    }

    // Hide Java warnings about generic types.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Build an empty map with a chosen size.
    public DsaHashMap(int initialCapacity) {
        // The size must be above zero.
        if (initialCapacity <= 0) {
            // Throw an error (stop and complain).
            throw new IllegalArgumentException("Initial capacity must be positive");
        // End of the if block.
        }
        // Start at 1.
        int capacity = 1;
        // A loop repeats code: grow until big enough.
        while (capacity < initialCapacity) {
            // Would doubling get too big?
            if (capacity > (1 << 29)) {
                // Throw an error.
                throw new IllegalArgumentException("Initial capacity is too large");
            // End of the if block.
            }
            // Double it (<<= 1 shifts bits, which multiplies by 2).
            capacity <<= 1;
        // End of the loop.
        }
        // Create the buckets.
        buckets = (Node<K, V>[]) new Node[capacity];
    // End of the method DsaHashMap.
    }

    // Tell how many pairs there are.
    public int size() {
        // Give the count.
        return size;
    // End of the method size.
    }

    // Is the map empty?
    public boolean isEmpty() {
        // Yes if the count is zero.
        return size == 0;
    // End of the method isEmpty.
    }

    // Get the value for a key.
    public V get(K key) {
        // Find the pair.
        Node<K, V> node = findNode(key);
        // If not found give null, else its value ("a ? b : c" means: if a then b, otherwise c).
        return node == null ? null : node.value;
    // End of the method get.
    }

    // Get a value, or a backup answer.
    public V getOrDefault(K key, V defaultValue) {
        // Find the pair.
        Node<K, V> node = findNode(key);
        // Give the backup if the key is missing, else the value.
        return node == null ? defaultValue : node.value;
    // End of the method getOrDefault.
    }

    // Store a value under a key.
    public V put(K key, V value) {
        // Pick the bucket for this key.
        int index = bucketIndex(key, buckets.length);
        // Walk that bucket's chain.
        for (Node<K, V> current = buckets[index]; current != null; current = current.next) {
            // Same key already here? (Objects.equals also handles null.)
            if (Objects.equals(current.key, key)) {
                // Remember the old value.
                V previous = current.value;
                // Put in the new one.
                current.value = value;
                // Give back the old value.
                return previous;
            // End of the if block.
            }
        // End of the loop.
        }
        // New key: put a new pair at the front of the chain.
        buckets[index] = new Node<>(key, value, buckets[index]);
        // One more pair.
        size++;
        // Too full?
        if (size > buckets.length * LOAD_FACTOR) {
            // Make more buckets.
            resize();
        // End of the if block.
        }
        // null means there was no old value.
        return null;
    // End of the method put.
    }

    // Remove a key.
    public V remove(K key) {
        // Pick its bucket.
        int index = bucketIndex(key, buckets.length);
        // The pair before the one we check.
        Node<K, V> previous = null;
        // Start at the head of the chain.
        Node<K, V> current = buckets[index];
        // Keep looking while there are pairs.
        while (current != null) {
            // Is this the key?
            if (Objects.equals(current.key, key)) {
                // Is it first in the chain?
                if (previous == null) {
                    // Then the bucket starts at the next pair.
                    buckets[index] = current.next;
                // Otherwise it is further along.
                } else {
                    // Skip over it.
                    previous.next = current.next;
                // End of the else block.
                }
                // One pair fewer.
                size--;
                // Give back its value.
                return current.value;
            // End of the if block.
            }
            // Remember this pair.
            previous = current;
            // Move on.
            current = current.next;
        // End of the loop.
        }
        // The key was not there.
        return null;
    // End of the method remove.
    }

    // Is this key stored?
    public boolean containsKey(K key) {
        // Yes if we can find it.
        return findNode(key) != null;
    // End of the method containsKey.
    }

    // Is this value stored anywhere?
    public boolean containsValue(V value) {
        // Visit each bucket.
        for (Node<K, V> bucket : buckets) {
            // Walk its chain.
            for (Node<K, V> current = bucket; current != null; current = current.next) {
                // Same value?
                if (Objects.equals(current.value, value)) {
                    // Found it.
                    return true;
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the loop.
        }
        // Not found.
        return false;
    // End of the method containsValue.
    }

    // Give a list of all keys.
    public List<K> keys() {
        // Make a list with room for them all.
        List<K> keys = new ArrayList<>(size);
        // Visit each bucket.
        for (Node<K, V> bucket : buckets) {
            // Walk its chain.
            for (Node<K, V> current = bucket; current != null; current = current.next) {
                // Add each key.
                keys.add(current.key);
            // End of the loop.
            }
        // End of the loop.
        }
        // Give a read-only version, so it cannot be edited.
        return Collections.unmodifiableList(keys);
    // End of the method keys.
    }

    // Give a list of all values.
    public List<V> values() {
        // Make a list with room for them all.
        List<V> values = new ArrayList<>(size);
        // Visit each bucket.
        for (Node<K, V> bucket : buckets) {
            // Walk its chain.
            for (Node<K, V> current = bucket; current != null; current = current.next) {
                // Add each value.
                values.add(current.value);
            // End of the loop.
            }
        // End of the loop.
        }
        // Give a read-only version.
        return Collections.unmodifiableList(values);
    // End of the method values.
    }

    // Hide type warnings.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Empty the map.
    public void clear() {
        // Start again with fresh buckets of the normal size.
        buckets = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
        // No pairs now.
        size = 0;
    // End of the method clear.
    }

    // Helper: find the pair for a key.
    private Node<K, V> findNode(K key) {
        // Pick its bucket.
        int index = bucketIndex(key, buckets.length);
        // Walk the chain.
        for (Node<K, V> current = buckets[index]; current != null; current = current.next) {
            // Same key?
            if (Objects.equals(current.key, key)) {
                // Give that pair.
                return current;
            // End of the if block.
            }
        // End of the loop.
        }
        // null means not found.
        return null;
    // End of the method findNode.
    }

    // Helper: turn a key into a bucket number.
    private int bucketIndex(K key, int capacity) {
        // A null key gets 0, otherwise ask the key for its hash code (a number made from it).
        int hash = key == null ? 0 : key.hashCode();
        // Mix the high bits into the low ones (^ mixes, >>> slides right).
        hash ^= hash >>> 16;
        // Keep only the low bits, giving a number from 0 to capacity - 1.
        return hash & (capacity - 1);
    // End of the method bucketIndex.
    }

    // Hide type warnings.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Helper: double the number of buckets.
    private void resize() {
        // Keep the old buckets.
        Node<K, V>[] oldBuckets = buckets;
        // Make a new array twice as long.
        buckets = (Node<K, V>[]) new Node[oldBuckets.length * 2];
        // Visit each old bucket.
        for (Node<K, V> bucket : oldBuckets) {
            // Start at its first pair.
            Node<K, V> current = bucket;
            // Walk the chain.
            while (current != null) {
                // Save the next pair before we change the link.
                Node<K, V> next = current.next;
                // Find the pair's new bucket.
                int index = bucketIndex(current.key, buckets.length);
                // Link it in front of what is there.
                current.next = buckets[index];
                // Put it at the head.
                buckets[index] = current;
                // Continue with the saved pair.
                current = next;
            // End of the loop.
            }
        // End of the loop.
        }
    // End of the method resize.
    }
// End of the class DsaHashMap.
}
