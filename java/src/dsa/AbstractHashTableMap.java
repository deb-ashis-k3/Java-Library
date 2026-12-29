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

// A shared base class for hash-table maps (key -> value). "abstract" means others build on it; K and V are generics, stand-ins for types.
abstract class AbstractHashTableMap<K, V> extends AbstractMap<K, V> implements Serializable {
    // A version number Java checks when loading a saved map.
    private static final long serialVersionUID = 1L;
    // The biggest number of slots allowed: 2 to the power 30 (about a billion).
    static final int MAXIMUM_CAPACITY = 1 << 30;

    // A Node is one stored key-value pair.
    static class Node<K, V> implements Map.Entry<K, V> {
        // The key's "hash": a number made from the key, used to pick its slot.
        final int hash;
        // The key; "final" means it never changes.
        final K key;
        // The value.
        V value;
        // The next pair sharing the same slot, forming a chain.
        Node<K, V> next;

        // The constructor (setup code) of a pair.
        Node(int hash, K key, V value) {
            // Remember the hash.
            this.hash = hash;
            // Remember the key.
            this.key = key;
            // Remember the value.
            this.value = value;
        // End of the method Node.
        }

        // "@Override" means this replaces an inherited method.
        @Override
        // Give the key.
        public K getKey() {
            // Return it.
            return key;
        // End of the method getKey.
        }

        // Replaces an inherited method.
        @Override
        // Give the value.
        public V getValue() {
            // Return it.
            return value;
        // End of the method getValue.
        }

        // Replaces an inherited method.
        @Override
        // Change the value.
        public V setValue(V newValue) {
            // Keep the old one.
            V previous = value;
            // Store the new one.
            value = newValue;
            // Give back the old one.
            return previous;
        // End of the method setValue.
        }

        // Replaces an inherited method.
        @Override
        // Is another pair the same as this one?
        public boolean equals(Object other) {
            // It must be a key-value pair (call it "entry")...
            return other instanceof Map.Entry<?, ?> entry
                    // ...with an equal key and an equal value.
                    && Objects.equals(key, entry.getKey()) && Objects.equals(value, entry.getValue());
        // End of the method equals.
        }

        // Replaces an inherited method.
        @Override
        // Make a number that stands for this pair.
        public int hashCode() {
            // Mix the key's number and the value's number with XOR (^), a bit-mixing trick.
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        // End of the method hashCode.
        }

        // Replaces an inherited method.
        @Override
        // Turn the pair into text.
        public String toString() {
            // Like "key=value".
            return key + "=" + value;
        // End of the method toString.
        }
    // End of the class Node.
    }

    // The array (row of slots) of chains; "transient" means automatic saving skips it.
    transient Node<K, V>[] table;
    // How many pairs are stored.
    transient int size;
    // Counts additions and removals, so loops can notice the map changed.
    transient int modCount;
    // How full the table may get before growing, e.g. 0.75 is three quarters.
    final float loadFactor;
    // A saved "view" of all the pairs, made only when needed.
    private transient Set<Map.Entry<K, V>> entries;

    // Set up the map with a starting size and fullness limit.
    AbstractHashTableMap(int initialCapacity, float loadFactor) {
        // A negative size is silly...
        if (initialCapacity < 0) {
            // ...so throw an error.
            throw new IllegalArgumentException("Negative capacity: " + initialCapacity);
        // End of the if block.
        }
        // The limit must be a positive number (this also rejects "not a number")...
        if (!(loadFactor > 0)) {
            // ...otherwise throw an error.
            throw new IllegalArgumentException("Invalid load factor: " + loadFactor);
        // End of the if block.
        }
        // Remember the limit.
        this.loadFactor = loadFactor;
        // Start with one slot.
        int capacity = 1;
        // Loop (repeat) until there are enough slots, up to the maximum.
        while (capacity < initialCapacity && capacity < MAXIMUM_CAPACITY) {
            // Double the number; "<<=" shifts bits left, which doubles. Sizes stay powers of 2.
            capacity <<= 1;
        // End of the loop.
        }
        // Make the slots.
        table = newTable(capacity);
    // End of the method AbstractHashTableMap.
    }

    // Hide warnings about the unusual array type.
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Make an empty row of slots.
    final Node<K, V>[] newTable(int capacity) {
        // Create it and label it as holding pairs.
        return (Node<K, V>[]) new Node[capacity];
    // End of the method newTable.
    }

    // Turn a key into its hash number.
    int keyHash(Object key) {
        // Ask the key for its number; a missing (null) key uses 0.
        int hash = key == null ? 0 : key.hashCode();
        // Mix the high bits into the low bits so keys spread out better.
        return hash ^ (hash >>> 16);
    // End of the method keyHash.
    }

    // Are two keys the same? Child classes may change this rule.
    boolean sameKey(Object first, Object second) {
        // Use "equals", which is safe with null.
        return Objects.equals(first, second);
    // End of the method sameKey.
    }

    // Are two values the same?
    boolean sameValue(Object first, Object second) {
        // Use "equals" safely.
        return Objects.equals(first, second);
    // End of the method sameValue.
    }

    // Make a new pair box; child classes may make fancier ones.
    Node<K, V> createNode(int hash, K key, V value) {
        // Return a plain Node.
        return new Node<>(hash, key, value);
    // End of the method createNode.
    }

    // A "hook": does nothing here, child classes can react when a pair is used.
    void afterAccess(Node<K, V> node) {
    // End of the method afterAccess.
    }

    // Hook run after a pair is added.
    void afterInsert(Node<K, V> node) {
    // End of the method afterInsert.
    }

    // Hook run after a pair is removed.
    void afterRemove(Node<K, V> node) {
    // End of the method afterRemove.
    }

    // Find the pair for a key.
    final Node<K, V> findNode(Object key) {
        // Work out its hash.
        int hash = keyHash(key);
        // Jump to its slot ("&" picks the slot) and walk the chain.
        for (Node<K, V> node = table[hash & (table.length - 1)]; node != null; node = node.next) {
            // Check the number first (quick), then the key.
            if (node.hash == hash && sameKey(node.key, key)) {
                // Found it.
                return node;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return null;
    // End of the method findNode.
    }

    // Replaces an inherited method.
    @Override
    // How many pairs.
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // Replaces an inherited method.
    @Override
    // Is this key present?
    public boolean containsKey(Object key) {
        // Yes if a pair is found.
        return findNode(key) != null;
    // End of the method containsKey.
    }

    // Replaces an inherited method.
    @Override
    // Is this value stored anywhere?
    public boolean containsValue(Object value) {
        // Visit every pair one by one.
        for (Node<K, V> node = firstNode(); node != null; node = nextNode(node)) {
            // If the value matches...
            if (sameValue(node.value, value)) {
                // ...yes.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // Looked at all: no.
        return false;
    // End of the method containsValue.
    }

    // Replaces an inherited method.
    @Override
    // Get the value for a key.
    public V get(Object key) {
        // Find the pair.
        Node<K, V> node = findNode(key);
        // If none...
        if (node == null) {
            // ...give nothing (null).
            return null;
        // End of the if block.
        }
        // Tell child classes it was used.
        afterAccess(node);
        // Return the value.
        return node.value;
    // End of the method get.
    }

    // Replaces an inherited method.
    @Override
    // Get the value, or a fallback if the key is missing.
    public V getOrDefault(Object key, V defaultValue) {
        // Find the pair.
        Node<K, V> node = findNode(key);
        // If none...
        if (node == null) {
            // ...give the fallback.
            return defaultValue;
        // End of the if block.
        }
        // Mark as used.
        afterAccess(node);
        // Return the value.
        return node.value;
    // End of the method getOrDefault.
    }

    // Replaces an inherited method.
    @Override
    // Add a pair or update one.
    public V put(K key, V value) {
        // See if the key exists.
        Node<K, V> existing = findNode(key);
        // If it does...
        if (existing != null) {
            // ...remember the old value,
            V previous = existing.value;
            // store the new one,
            existing.value = value;
            // mark it as used,
            afterAccess(existing);
            // and return the old value.
            return previous;
        // End of the if block.
        }
        // Otherwise add a new pair and run the "added" hook.
        afterInsert(insert(key, value));
        // There was no old value.
        return null;
    // End of the method put.
    }

    // Helper that adds a brand new pair.
    private Node<K, V> insert(K key, V value) {
        // Work out the hash.
        int hash = keyHash(key);
        // Make the pair box.
        Node<K, V> node = createNode(hash, key, value);
        // Find its slot.
        int index = hash & (table.length - 1);
        // Put it at the front of the chain: it points to the old first one.
        node.next = table[index];
        // The slot now starts with it.
        table[index] = node;
        // One more pair.
        size++;
        // Note that the map changed.
        modCount++;
        // If too full (and it can still grow)...
        if (size > table.length * loadFactor && table.length < MAXIMUM_CAPACITY) {
            // ...make the table bigger.
            resize();
        // End of the if block.
        }
        // Return the new pair.
        return node;
    // End of the method insert.
    }

    // Double the table and move every pair.
    private void resize() {
        // A new row twice as long ("<< 1" doubles).
        Node<K, V>[] expanded = newTable(table.length << 1);
        // For each old slot...
        for (Node<K, V> bucket : table) {
            // ...start at its first pair.
            Node<K, V> current = bucket;
            // While there are pairs...
            while (current != null) {
                // ...remember the next one before we rewire,
                Node<K, V> following = current.next;
                // work out the new slot,
                int index = current.hash & (expanded.length - 1);
                // link this pair in front of that slot's chain,
                current.next = expanded[index];
                // make it the first there,
                expanded[index] = current;
                // and move on.
                current = following;
            // End of the loop.
            }
        // End of the loop.
        }
        // Use the new table.
        table = expanded;
    // End of the method resize.
    }

    // Replaces an inherited method.
    @Override
    // Remove a key.
    public V remove(Object key) {
        // Do the removal.
        Node<K, V> node = removeNode(key);
        // Return its value, or null if absent; "? :" picks one of two choices.
        return node == null ? null : node.value;
    // End of the method remove.
    }

    // Remove and return the pair itself.
    final Node<K, V> removeNode(Object key) {
        // Work out the hash.
        int hash = keyHash(key);
        // Find the slot.
        int index = hash & (table.length - 1);
        // Remember the pair before the current one.
        Node<K, V> previous = null;
        // Walk the chain.
        for (Node<K, V> node = table[index]; node != null; node = node.next) {
            // If this is the key...
            if (node.hash == hash && sameKey(node.key, key)) {
                // If it is the first in the chain...
                if (previous == null) {
                    // ...the slot now starts at the next one.
                    table[index] = node.next;
                // Otherwise...
                } else {
                    // ...the earlier pair skips over it.
                    previous.next = node.next;
                // End of the else block.
                }
                // One fewer pair.
                size--;
                // Note the change.
                modCount++;
                // Run the "removed" hook.
                afterRemove(node);
                // Return the removed pair.
                return node;
            // End of the if block.
            }
            // Remember this one and keep walking.
            previous = node;
        // End of the loop.
        }
        // Not found.
        return null;
    // End of the method removeNode.
    }

    // Replaces an inherited method.
    @Override
    // Empty the map.
    public void clear() {
        // Only if there is something.
        if (size != 0) {
            // Set every slot to empty.
            java.util.Arrays.fill(table, null);
            // Zero pairs.
            size = 0;
            // Note the change.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // The first pair when walking the whole map.
    Node<K, V> firstNode() {
        // Search from slot 0.
        return firstFrom(0);
    // End of the method firstNode.
    }

    // The pair after a given one.
    Node<K, V> nextNode(Node<K, V> node) {
        // Next in the same chain, otherwise the first pair in a later slot.
        return node.next != null ? node.next : firstFrom((node.hash & (table.length - 1)) + 1);
    // End of the method nextNode.
    }

    // Find the first pair at or after a slot.
    private Node<K, V> firstFrom(int index) {
        // Check slots one by one.
        for (int i = index; i < table.length; i++) {
            // If the slot is not empty...
            if (table[i] != null) {
                // ...return its first pair.
                return table[i];
            // End of the if block.
            }
        // End of the loop.
        }
        // Nothing left.
        return null;
    // End of the method firstFrom.
    }

    // Replaces an inherited method.
    @Override
    // All pairs as a set.
    public Set<Map.Entry<K, V>> entrySet() {
        // If not made yet...
        if (entries == null) {
            // ...make it.
            entries = new EntrySet();
        // End of the if block.
        }
        // Return it.
        return entries;
    // End of the method entrySet.
    }

    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Make a copy of the map; keys and values themselves are shared ("shallow").
    AbstractHashTableMap<K, V> shallowCopy() {
        // Try, ready to catch an error.
        try {
            // Java's built-in clone copies the fields.
            AbstractHashTableMap<K, V> copy = (AbstractHashTableMap<K, V>) super.clone();
            // Give the copy its own empty table.
            copy.table = copy.newTable(table.length);
            // Start with zero pairs,
            copy.size = 0;
            // no changes counted,
            copy.modCount = 0;
            // and no saved view.
            copy.entries = null;
            // Let child classes clear their ordering info.
            copy.resetOrder();
            // Walk every pair of the original...
            for (Node<K, V> node = firstNode(); node != null; node = nextNode(node)) {
                // ...and put it into the copy.
                copy.put(node.key, node.value);
            // End of the loop.
            }
            // Return the copy.
            return copy;
        // If cloning is not allowed...
        } catch (CloneNotSupportedException exception) {
            // ...that should never happen, so raise a serious error.
            throw new AssertionError(exception);
        // End of the part that handles an error.
        }
    // End of the method shallowCopy.
    }

    // Hook: child classes reset their order here; nothing to do in this one.
    void resetOrder() {
    // End of the method resetOrder.
    }

    // Called by Java when saving (serializing) the map.
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields.
        output.defaultWriteObject();
        // Save all the pairs.
        MapIO.write(output, this);
    // End of the method writeObject.
    }

    // Hide type warnings.
    @SuppressWarnings("unchecked")
    // Called when loading a saved map.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the normal fields.
        input.defaultReadObject();
        // Start with 16 slots.
        table = newTable(16);
        // Read how many pairs were saved.
        int count = input.readInt();
        // For each one...
        for (int i = 0; i < count; i++) {
            // ...read the key,
            K key = (K) input.readObject();
            // read the value,
            V value = (V) input.readObject();
            // and add it.
            insert(key, value);
        // End of the loop.
        }
        // Loading does not count as a change.
        modCount = 0;
    // End of the method readObject.
    }

    // The set view of all pairs; it works directly on the map.
    private final class EntrySet extends AbstractSet<Map.Entry<K, V>> {
        // Replaces an inherited method.
        @Override
        // Its size.
        public int size() {
            // Same as the map's.
            return size;
        // End of the method size.
        }

        // Replaces an inherited method.
        @Override
        // Emptying the set...
        public void clear() {
            // ...empties the map.
            AbstractHashTableMap.this.clear();
        // End of the method clear.
        }

        // Replaces an inherited method.
        @Override
        // Is this pair in the map?
        public boolean contains(Object value) {
            // If it is not a pair (else name it "entry")...
            if (!(value instanceof Map.Entry<?, ?> entry)) {
                // ...no.
                return false;
            // End of the if block.
            }
            // Look up its key.
            Node<K, V> node = findNode(entry.getKey());
            // Yes if found and the value matches.
            return node != null && sameValue(node.value, entry.getValue());
        // End of the method contains.
        }

        // Replaces an inherited method.
        @Override
        // Remove a pair.
        public boolean remove(Object value) {
            // If not there...
            if (!contains(value)) {
                // ...say false.
                return false;
            // End of the if block.
            }
            // Remove by its key.
            removeNode(((Map.Entry<?, ?>) value).getKey());
            // Report success.
            return true;
        // End of the method remove.
        }

        // Replaces an inherited method.
        @Override
        // Give an iterator: a helper that hands out pairs one at a time.
        public Iterator<Map.Entry<K, V>> iterator() {
            // Create it right here without naming a class.
            return new Iterator<>() {
                // The next pair to give.
                private Node<K, V> next = firstNode();
                // The pair given most recently.
                private Node<K, V> last;
                // Remember the change count at the start.
                private int expected = modCount;

                // Replaces an inherited method.
                @Override
                // Are there more?
                public boolean hasNext() {
                    // Yes if "next" is not empty.
                    return next != null;
                // End of the method hasNext.
                }

                // Replaces an inherited method.
                @Override
                // Give the next pair.
                public Map.Entry<K, V> next() {
                    // If someone else changed the map...
                    if (expected != modCount) {
                        // ...stop with an error.
                        throw new ConcurrentModificationException();
                    // End of the if block.
                    }
                    // If nothing is left...
                    if (next == null) {
                        // ...throw an error.
                        throw new NoSuchElementException();
                    // End of the if block.
                    }
                    // This is now the last given.
                    last = next;
                    // Step ahead.
                    next = nextNode(next);
                    // Return it.
                    return last;
                // End of the method next.
                }

                // Replaces an inherited method.
                @Override
                // Remove the pair just given.
                public void remove() {
                    // If there is none...
                    if (last == null) {
                        // ...throw an error.
                        throw new IllegalStateException();
                    // End of the if block.
                    }
                    // If the map was changed elsewhere...
                    if (expected != modCount) {
                        // ...throw an error.
                        throw new ConcurrentModificationException();
                    // End of the if block.
                    }
                    // Remove it.
                    removeNode(last.key);
                    // Do not allow removing it twice.
                    last = null;
                    // Accept our own change.
                    expected = modCount;
                // End of the method remove.
                }
            // End of this small class that was written in place.
            };
        // End of the method iterator.
        }
    // End of the class EntrySet.
    }
// End of the class AbstractHashTableMap.
}
