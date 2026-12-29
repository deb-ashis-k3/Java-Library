// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;

// A class (blueprint): a map of key to value pairs, borrowing its main work from a parent class; <K, V> mean any key and value types.
public class HashMap<K, V> extends AbstractHashTableMap<K, V> implements Cloneable, Serializable {
    // A version number used when saving the object as bytes.
    private static final long serialVersionUID = 1L;

    // Constructor (builds the map) with default settings.
    public HashMap() {
        // Start with 16 slots and grow when 75% full.
        super(16, 0.75f);
    // End of the method HashMap.
    }

    // Constructor with a chosen starting size.
    public HashMap(int initialCapacity) {
        // Use the usual 75% limit.
        super(initialCapacity, 0.75f);
    // End of the method HashMap.
    }

    // Constructor with size and fill limit.
    public HashMap(int initialCapacity, float loadFactor) {
        // Pass both to the parent class.
        super(initialCapacity, loadFactor);
    // End of the method HashMap.
    }

    // Constructor that copies another map.
    public HashMap(Map<? extends K, ? extends V> map) {
        // Pick a size big enough for all pairs, but not above the maximum.
        super((int) Math.min(MAXIMUM_CAPACITY, map.size() / 0.75f + 1), 0.75f);
        // Copy every pair in.
        putAll(map);
    // End of the method HashMap.
    }

    // This replaces an inherited method.
    @Override
    // Make a copy of this map.
    public Object clone() {
        // A shallow copy: a new map that shares the same key and value objects.
        return shallowCopy();
    // End of the method clone.
    }
// End of the class HashMap.
}
