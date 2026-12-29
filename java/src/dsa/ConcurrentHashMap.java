// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made IOException from Java so we can use it here.
import java.io.IOException;
// Borrow the ready-made ObjectInputStream from Java so we can use it here.
import java.io.ObjectInputStream;
// Borrow the ready-made ObjectOutputStream from Java so we can use it here.
import java.io.ObjectOutputStream;
// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractMap from Java so we can use it here.
import java.util.AbstractMap;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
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
// Borrow the ready-made ConcurrentMap from Java so we can use it here.
import java.util.concurrent.ConcurrentMap;
// Borrow the ready-made AtomicReferenceArray from Java so we can use it here.
import java.util.concurrent.atomic.AtomicReferenceArray;
// Borrow the ready-made BiFunction from Java so we can use it here.
import java.util.function.BiFunction;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// A map stores pairs: a key (like a name) and a value (like a phone number). This one is safe for many threads (workers running at once). K and V are generics: any key type and value type.
public class ConcurrentHashMap<K, V> extends AbstractMap<K, V> implements ConcurrentMap<K, V>, Serializable {
    // A version number Java checks when loading a saved map.
    private static final long serialVersionUID = 1L;
    // The map is split into 16 parts, so different threads can change different parts at once.
    private static final int SEGMENTS = 16;

    // A Node is one key-value pair in a small chain.
    private static final class Node<K, V> {
        // The key's hash: a number made from the key that decides where it goes.
        private final int hash;
        // The key; "final" means it never changes.
        private final K key;
        // The value; "volatile" means other threads see changes right away.
        private volatile V value;
        // The next pair in the same chain, also visible to all threads.
        private volatile Node<K, V> next;

        // A constructor builds a new pair.
        private Node(int hash, K key, V value, Node<K, V> next) {
            // Remember the hash.
            this.hash = hash;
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

    // A Segment is one of the 16 parts of the map.
    private static final class Segment<K, V> {
        // Its table of buckets (slots that each hold a chain), in an array that threads can safely share.
        private volatile AtomicReferenceArray<Node<K, V>> table;
        // How many pairs this part holds.
        private volatile int count;

        // Build a part with a given number of buckets.
        private Segment(int capacity) {
            // Create the empty buckets.
            table = new AtomicReferenceArray<>(capacity);
        // End of the method Segment.
        }
    // End of the class Segment.
    }

    // The array (numbered row) of all the parts; "transient" means it is not saved automatically.
    private transient Segment<K, V>[] segments;

    // Build a map with the normal starting size.
    public ConcurrentHashMap() {
        // Call the other constructor with 16.
        this(16);
    // End of the method ConcurrentHashMap.
    }

    // Build a map with a chosen starting size.
    public ConcurrentHashMap(int initialCapacity) {
        // A negative size makes no sense.
        if (initialCapacity < 0) {
            // Throw an error (stop and complain).
            throw new IllegalArgumentException("Negative capacity: " + initialCapacity);
        // End of the if block.
        }
        // Set up the parts.
        allocate(initialCapacity);
    // End of the method ConcurrentHashMap.
    }

    // Build a map that starts as a copy of another map.
    public ConcurrentHashMap(Map<? extends K, ? extends V> map) {
        // Make room for that many pairs.
        this(map.size());
        // Copy every pair in.
        putAll(map);
    // End of the method ConcurrentHashMap.
    }

    // Hide Java warnings about generic types.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Helper: create the 16 parts.
    private void allocate(int initialCapacity) {
        // Each part starts with at least 2 buckets.
        int capacity = 2;
        // A loop repeats: grow while too small, but never past about 67 million (1 << 26).
        while (capacity < initialCapacity / SEGMENTS && capacity < (1 << 26)) {
            // Double the number (<<= 1 shifts bits, which multiplies by 2).
            capacity <<= 1;
        // End of the loop.
        }
        // Make the array of parts.
        segments = (Segment<K, V>[]) new Segment[SEGMENTS];
        // Go through all 16 places.
        for (int i = 0; i < SEGMENTS; i++) {
            // Put a new part in each.
            segments[i] = new Segment<>(capacity);
        // End of the loop.
        }
    // End of the method allocate.
    }

    // Helper: turn a key into a well-mixed number.
    private static int hash(Object key) {
        // Ask the key for its hash code.
        int hash = key.hashCode();
        // Stir the bits together (^ is a bit mix, >>> slides bits right).
        hash ^= (hash >>> 20) ^ (hash >>> 12);
        // Stir once more and give the result.
        return hash ^ (hash >>> 7) ^ (hash >>> 4);
    // End of the method hash.
    }

    // Helper: pick which part a hash belongs to.
    private Segment<K, V> segment(int hash) {
        // Use the top 4 bits. Careful: the mixing never moves low bits up, so small number keys all land in part 0.
        return segments[hash >>> 28];
    // End of the method segment.
    }

    // Helper: look for the pair with a given key, without locking.
    private Node<K, V> find(Object key) {
        // Compute the key's hash.
        int hash = hash(key);
        // Get the bucket table of the right part.
        AtomicReferenceArray<Node<K, V>> table = segment(hash).table;
        // Walk the chain in the key's bucket (& picks a bucket number).
        for (Node<K, V> node = table.get(hash & (table.length() - 1)); node != null; node = node.next) {
            // Same hash and equal key?
            if (node.hash == hash && key.equals(node.key)) {
                // Found it.
                return node;
            // End of the if block.
            }
        // End of the loop.
        }
        // null means the key is not there.
        return null;
    // End of the method find.
    }

    // Helper for all changes: the function (a small recipe) is given the key and old value and returns the new value.
    private V update(K key, BiFunction<? super K, ? super V, ? extends V> function, boolean returnPrevious) {
        // Compute the key's hash.
        int hash = hash(key);
        // Pick the part.
        Segment<K, V> segment = segment(hash);
        // Lock this part: only one thread at a time may change it.
        synchronized (segment) {
            // Get its buckets.
            AtomicReferenceArray<Node<K, V>> table = segment.table;
            // Work out which bucket.
            int index = hash & (table.length() - 1);
            // The pair before the one we are checking.
            Node<K, V> previous = null;
            // Start at the head of the chain.
            Node<K, V> node = table.get(index);
            // Keep walking until we find the key or run out.
            while (node != null && !(node.hash == hash && key.equals(node.key))) {
                // Remember the current pair.
                previous = node;
                // Move to the next one.
                node = node.next;
            // End of the loop.
            }
            // The old value, or null if the key was absent.
            V old = node == null ? null : node.value;
            // Ask the recipe for the new value.
            V result = function.apply(key, old);
            // Did the key already exist?
            if (node != null) {
                // Is there a new value?
                if (result != null) {
                    // Replace the value.
                    node.value = result;
                // A null result means remove the pair.
                } else {
                    // Is it first in the chain?
                    if (previous == null) {
                        // Make the bucket start at the next pair.
                        table.set(index, node.next);
                    // Otherwise it is further along.
                    } else {
                        // Skip over it.
                        previous.next = node.next;
                    // End of the else block.
                    }
                    // One pair fewer.
                    segment.count--;
                // End of the else block.
                }
            // The key was absent; should we add it?
            } else if (result != null) {
                // Put a new pair at the front of the chain.
                table.set(index, new Node<>(hash, key, result, table.get(index)));
                // One pair more.
                segment.count++;
                // More than three quarters full, and still allowed to grow?
                if (segment.count > table.length() * 3 / 4 && table.length() < (1 << 26)) {
                    // Make the table bigger.
                    resize(segment);
                // End of the if block.
                }
            // End of the else-if block.
            }
            // Give back either the old or the new value, as the caller asked.
            return returnPrevious ? old : result;
        // End of the part only one thread can run at a time.
        }
    // End of the method update.
    }

    // Helper: double one part's bucket table so chains stay short.
    private void resize(Segment<K, V> segment) {
        // The current table.
        AtomicReferenceArray<Node<K, V>> old = segment.table;
        // A new table twice as big.
        AtomicReferenceArray<Node<K, V>> expanded = new AtomicReferenceArray<>(old.length() * 2);
        // Visit every old bucket.
        for (int i = 0; i < old.length(); i++) {
            // Walk its chain.
            for (Node<K, V> node = old.get(i); node != null; node = node.next) {
                // Find the pair's bucket in the new table.
                int index = node.hash & (expanded.length() - 1);
                // Add a copy of the pair there; copies keep readers of the old table safe.
                expanded.set(index, new Node<>(node.hash, node.key, node.value, expanded.get(index)));
            // End of the loop.
            }
        // End of the loop.
        }
        // Switch to the new table.
        segment.table = expanded;
    // End of the method resize.
    }

    // @Override means we are replacing a method promised by a parent type.
    @Override
    // Tell how many pairs there are.
    public int size() {
        // Get the big count.
        long total = mappingCount();
        // Cap it at the largest int.
        return (int) Math.min(total, Integer.MAX_VALUE);
    // End of the method size.
    }

    // Count pairs as a long (a very large whole number).
    public long mappingCount() {
        // Start at zero.
        long total = 0;
        // Visit each part.
        for (Segment<K, V> segment : segments) {
            // Add its count.
            total += segment.count;
        // End of the loop.
        }
        // Give the total (it may be slightly old if threads are busy).
        return total;
    // End of the method mappingCount.
    }

    // This replaces a promised method.
    @Override
    // Is this key in the map?
    public boolean containsKey(Object key) {
        // Yes if we can find its pair.
        return find(key) != null;
    // End of the method containsKey.
    }

    // This replaces a promised method.
    @Override
    // Get the value for a key.
    public V get(Object key) {
        // Find the pair.
        Node<K, V> node = find(key);
        // If not found give null, else its value ("a ? b : c" means: if a then b, otherwise c).
        return node == null ? null : node.value;
    // End of the method get.
    }

    // This replaces a promised method.
    @Override
    // Get the value, or a backup answer.
    public V getOrDefault(Object key, V defaultValue) {
        // Look up the value.
        V value = get(key);
        // Use the backup if there is none.
        return value == null ? defaultValue : value;
    // End of the method getOrDefault.
    }

    // This replaces a promised method.
    @Override
    // Is this value stored anywhere?
    public boolean containsValue(Object value) {
        // null values are not allowed.
        Objects.requireNonNull(value);
        // Check every value.
        for (V stored : values()) {
            // Same value?
            if (value.equals(stored)) {
                // Found it.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return false;
    // End of the method containsValue.
    }

    // This replaces a promised method.
    @Override
    // Store a value under a key.
    public V put(K key, V value) {
        // null values are not allowed.
        Objects.requireNonNull(value);
        // Set the new value and give back the old one ("->" writes a small function).
        return update(key, (k, old) -> value, true);
    // End of the method put.
    }

    // This replaces a promised method.
    @Override
    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Remove a key.
    public V remove(Object key) {
        // Is the key missing?
        if (find(key) == null) {
            // Nothing to give back.
            return null;
        // End of the if block.
        }
        // A new value of null removes the pair; give back the old value.
        return update((K) key, (k, old) -> null, true);
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Remove everything.
    public void clear() {
        // Visit each part.
        for (Segment<K, V> segment : segments) {
            // Lock it.
            synchronized (segment) {
                // Give it a fresh empty table.
                segment.table = new AtomicReferenceArray<>(segment.table.length());
                // Reset its count.
                segment.count = 0;
            // End of the part only one thread can run at a time.
            }
        // End of the loop.
        }
    // End of the method clear.
    }

    // This replaces a promised method.
    @Override
    // Store only if the key has no value yet.
    public V putIfAbsent(K key, V value) {
        // null values are not allowed.
        Objects.requireNonNull(value);
        // Keep the old value if there is one; return what was there before.
        return update(key, (k, old) -> old == null ? value : old, true);
    // End of the method putIfAbsent.
    }

    // This replaces a promised method.
    @Override
    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Remove the key only if it currently has this exact value.
    public boolean remove(Object key, Object value) {
        // A one-slot box so the small function can report back.
        boolean[] removed = {false};
        // Run the check and change while locked.
        update((K) key, (k, old) -> {
            // Do they match?
            removed[0] = old != null && old.equals(value);
            // If so remove (null), else keep the old value.
            return removed[0] ? null : old;
        // No need to return the previous value.
        }, false);
        // Tell whether we removed it.
        return removed[0];
    // End of the method remove.
    }

    // This replaces a promised method.
    @Override
    // Change a value only if it equals the expected one.
    public boolean replace(K key, V oldValue, V newValue) {
        // The old value must not be null.
        Objects.requireNonNull(oldValue);
        // The new value must not be null.
        Objects.requireNonNull(newValue);
        // A one-slot box for the answer.
        boolean[] replaced = {false};
        // Check and change while locked.
        update(key, (k, old) -> {
            // Does the current value match?
            replaced[0] = old != null && old.equals(oldValue);
            // If so use the new value, else keep the old.
            return replaced[0] ? newValue : old;
        // No need to return the previous value.
        }, false);
        // Tell whether we replaced it.
        return replaced[0];
    // End of the method replace.
    }

    // This replaces a promised method.
    @Override
    // Change the value only if the key exists.
    public V replace(K key, V value) {
        // null is not allowed.
        Objects.requireNonNull(value);
        // Missing keys stay missing; give back the old value.
        return update(key, (k, old) -> old == null ? null : value, true);
    // End of the method replace.
    }

    // This replaces a promised method.
    @Override
    // If the key is missing, work out a value and store it.
    public V computeIfAbsent(K key, Function<? super K, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Quick look first, without locking.
        V existing = get(key);
        // Already there?
        if (existing != null) {
            // Just return it.
            return existing;
        // End of the if block.
        }
        // Lock, check again, and compute only if still missing.
        return update(key, (k, old) -> old != null ? old : function.apply(k), false);
    // End of the method computeIfAbsent.
    }

    // This replaces a promised method.
    @Override
    // If the key exists, work out a new value from the old one.
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Missing stays missing; a null result removes the pair.
        return update(key, (k, old) -> old == null ? null : function.apply(k, old), false);
    // End of the method computeIfPresent.
    }

    // This replaces a promised method.
    @Override
    // Work out a new value whether or not the key exists.
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Run it while locked.
        return update(key, function, false);
    // End of the method compute.
    }

    // This replaces a promised method.
    @Override
    // Combine a new value with any existing value.
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> function) {
        // The value must not be null.
        Objects.requireNonNull(value);
        // The function must exist.
        Objects.requireNonNull(function);
        // No old value: store the new one; otherwise combine them.
        return update(key, (k, old) -> old == null ? value : function.apply(old, value), false);
    // End of the method merge.
    }

    // This replaces a promised method.
    @Override
    // Give a set view of all the pairs.
    public Set<Map.Entry<K, V>> entrySet() {
        // A view: it shows the map's pairs without copying them.
        return new AbstractSet<>() {
            // This replaces a promised method.
            @Override
            // Size of the view.
            public int size() {
                // Same as the map's size.
                return ConcurrentHashMap.this.size();
            // End of the method size.
            }

            // This replaces a promised method.
            @Override
            // Clearing the view...
            public void clear() {
                // ...clears the map.
                ConcurrentHashMap.this.clear();
            // End of the method clear.
            }

            // This replaces a promised method.
            @Override
            // Is this pair in the map?
            public boolean contains(Object value) {
                // It must be a key-value pair with a real key.
                if (!(value instanceof Map.Entry<?, ?> entry) || entry.getKey() == null) {
                    // Otherwise say no.
                    return false;
                // End of the if block.
                }
                // Look up the current value for that key.
                V current = get(entry.getKey());
                // It must exist and match.
                return current != null && current.equals(entry.getValue());
            // End of the method contains.
            }

            // This replaces a promised method.
            @Override
            // Remove a pair from the view.
            public boolean remove(Object value) {
                // It must be a pair with a real key,
                return value instanceof Map.Entry<?, ?> entry && entry.getKey() != null
                        // and the map removes it only if the value matches too.
                        && ConcurrentHashMap.this.remove(entry.getKey(), entry.getValue());
            // End of the method remove.
            }

            // This replaces a promised method.
            @Override
            // Give an iterator: a finger that visits pairs one at a time.
            public Iterator<Map.Entry<K, V>> iterator() {
                // Make our own iterator.
                return new EntryIterator();
            // End of the method iterator.
            }
        // End of this small class that was written in place.
        };
    // End of the method entrySet.
    }

    // The iterator walks through every part, bucket and chain.
    private final class EntryIterator implements Iterator<Map.Entry<K, V>> {
        // Which part to open next.
        private int segmentIndex;
        // Which bucket to open next.
        private int bucket;
        // The table being walked.
        private AtomicReferenceArray<Node<K, V>> table;
        // The pair to give out next.
        private Node<K, V> next;
        // The key given out last, for remove().
        private K last;

        // Build the iterator.
        private EntryIterator() {
            // Find the first pair.
            advance();
        // End of the method EntryIterator.
        }

        // Helper: move to the next pair.
        private void advance() {
            // Are we inside a chain?
            if (next != null) {
                // Step along it.
                next = next.next;
            // End of the if block.
            }
            // While we have no pair, keep searching.
            while (next == null) {
                // Are there buckets left in this table?
                if (table != null && bucket < table.length()) {
                    // Open the next bucket.
                    next = table.get(bucket++);
                // Otherwise, is there another part?
                } else if (segmentIndex < segments.length) {
                    // Open its table.
                    table = segments[segmentIndex++].table;
                    // Start at its first bucket.
                    bucket = 0;
                // Nothing left anywhere.
                } else {
                    // Stop.
                    return;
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
            // Yes if one is waiting.
            return next != null;
        // End of the method hasNext.
        }

        // This replaces a promised method.
        @Override
        // Give the next pair.
        public Map.Entry<K, V> next() {
            // Nothing left?
            if (next == null) {
                // Throw an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Read its key.
            K key = next.key;
            // Read its value.
            V value = next.value;
            // Remember the key in case we remove it.
            last = key;
            // Move ahead for next time.
            advance();
            // Hand back a small copy of the pair.
            return new AbstractMap.SimpleEntry<>(key, value) {
                // Version number for saving.
                private static final long serialVersionUID = 1L;

                // This replaces a promised method.
                @Override
                // Changing the pair's value...
                public V setValue(V newValue) {
                    // ...null is not allowed...
                    Objects.requireNonNull(newValue);
                    // ...also updates the map...
                    ConcurrentHashMap.this.put(getKey(), newValue);
                    // ...and updates the copy, returning its old value.
                    return super.setValue(newValue);
                // End of the method setValue.
                }
            // End of this small class that was written in place.
            };
        // End of the method next.
        }

        // This replaces a promised method.
        @Override
        // Remove the pair given out last.
        public void remove() {
            // Was there none?
            if (last == null) {
                // Throw an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Remove that key from the map.
            ConcurrentHashMap.this.remove(last);
            // It cannot be removed twice.
            last = null;
        // End of the method remove.
        }
    // End of the class EntryIterator.
    }

    // Custom saving: Java calls this when writing the map to a file.
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields.
        output.defaultWriteObject();
        // Use the MapIO helper to save the pairs.
        MapIO.write(output, this);
    // End of the method writeObject.
    }

    // Custom loading: Java calls this when reading a saved map.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the normal fields.
        input.defaultReadObject();
        // Set up empty parts again.
        allocate(16);
        // Use the MapIO helper to read the pairs back.
        MapIO.read(input, this);
    // End of the method readObject.
    }
// End of the class ConcurrentHashMap.
}
