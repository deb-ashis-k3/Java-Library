// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;

// A map (key-value pairs) that treats keys as the same only if they are the very same object, not just equal-looking. K and V are generics: any types.
public class IdentityHashMap<K, V> extends AbstractHashTableMap<K, V> implements Cloneable, Serializable {
    // A version number Java checks when loading saved data.
    private static final long serialVersionUID = 1L;

    // Build an empty map.
    public IdentityHashMap() {
        // Ask the parent class for 32 buckets (slots), growing when 75% full.
        super(32, 0.75f);
    // End of the method IdentityHashMap.
    }

    // Build a map expecting a certain number of pairs.
    public IdentityHashMap(int expectedMaxSize) {
        // Ask for twice that many buckets (2L avoids number overflow), up to the maximum.
        super((int) Math.min(MAXIMUM_CAPACITY, expectedMaxSize * 2L), 0.75f);
    // End of the method IdentityHashMap.
    }

    // Build a map copied from another map.
    public IdentityHashMap(Map<? extends K, ? extends V> map) {
        // Make room for its pairs.
        this(map.size());
        // Copy them all in.
        putAll(map);
    // End of the method IdentityHashMap.
    }

    // @Override means we are replacing a method from the parent class.
    @Override
    // Make a hash: a number that picks the bucket.
    int keyHash(Object key) {
        // Use the object's identity number, not what it contains.
        int hash = System.identityHashCode(key);
        // Mix the high bits into the low ones (^ mixes, >>> slides right).
        return hash ^ (hash >>> 16);
    // End of the method keyHash.
    }

    // This replaces the parent's method.
    @Override
    // Decide whether two keys are the same.
    boolean sameKey(Object first, Object second) {
        // == asks: are these the very same object?
        return first == second;
    // End of the method sameKey.
    }

    // This replaces the parent's method.
    @Override
    // Decide whether two values are the same.
    boolean sameValue(Object first, Object second) {
        // Again, only the very same object counts.
        return first == second;
    // End of the method sameValue.
    }

    // This replaces the parent's method.
    @Override
    // Build one key-value pair (a Node).
    Node<K, V> createNode(int hash, K key, V value) {
        // Make a Node with a few rules changed, written right here.
        return new Node<>(hash, key, value) {
            // This replaces a method.
            @Override
            // Is another pair equal to this one?
            public boolean equals(Object other) {
                // It must be a key-value pair,
                return other instanceof Map.Entry<?, ?> entry
                        // with the very same key and value objects.
                        && getKey() == entry.getKey() && getValue() == entry.getValue();
            // End of the method equals.
            }

            // This replaces a method.
            @Override
            // A number for this pair, matching the equals rule.
            public int hashCode() {
                // Mix the identity numbers of key and value.
                return System.identityHashCode(getKey()) ^ System.identityHashCode(getValue());
            // End of the method hashCode.
            }
        // End of this small class that was written in place.
        };
    // End of the method createNode.
    }

    // This replaces a method.
    @Override
    // Is another map equal to this one?
    public boolean equals(Object other) {
        // Is it this very map?
        if (other == this) {
            // Then yes.
            return true;
        // End of the if block.
        }
        // Not a map, or a different size?
        if (!(other instanceof Map<?, ?> map) || map.size() != size()) {
            // Then no.
            return false;
        // End of the if block.
        }
        // A loop repeats code: check each of its pairs.
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            // Is that pair missing from ours?
            if (!entrySet().contains(entry)) {
                // Then not equal.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // Every pair matched.
        return true;
    // End of the method equals.
    }

    // This replaces a method.
    @Override
    // A number summing up the whole map.
    public int hashCode() {
        // Start at zero.
        int total = 0;
        // For every pair...
        for (Map.Entry<K, V> entry : entrySet()) {
            // ...add its number.
            total += entry.hashCode();
        // End of the loop.
        }
        // Give the total.
        return total;
    // End of the method hashCode.
    }

    // This replaces a method.
    @Override
    // Make a copy of this map.
    public Object clone() {
        // The copy shares the same key and value objects.
        return shallowCopy();
    // End of the method clone.
    }
// End of the class IdentityHashMap.
}
