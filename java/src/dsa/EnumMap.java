// This file lives in the folder (package) called dsa.
package dsa;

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

// A map (key -> value) whose keys come from an enum (a fixed list of names, like days); K and V are generics, stand-ins for types.
public class EnumMap<K extends Enum<K>, V> extends AbstractMap<K, V> implements Cloneable, Serializable {
    // A version number Java checks when loading a saved map.
    private static final long serialVersionUID = 1L;

    // A private enum used as a stand-in for a stored "null" (nothing).
    private enum Null {
        // Its only member.
        VALUE
    // End of the enum Null.
    }

    // Which enum the keys come from.
    private final Class<K> keyType;
    // All the enum's names in order; "transient" means it is not saved.
    private transient K[] universe;
    // An array (row of slots), one per enum name, holding the values.
    private Object[] values;
    // How many keys have a value.
    private int size;

    // Constructor (setup code): make an empty map for one enum type.
    public EnumMap(Class<K> keyType) {
        // Remember the type.
        this.keyType = keyType;
        // Make one empty slot for every name in the enum.
        values = new Object[universe().length];
    // End of the method EnumMap.
    }

    // Make a copy of another EnumMap.
    public EnumMap(EnumMap<K, ? extends V> map) {
        // Same key type.
        keyType = map.keyType;
        // Copy its slots.
        values = map.values.clone();
        // Copy its count.
        size = map.size;
    // End of the method EnumMap.
    }

    // Make an EnumMap from any map.
    public EnumMap(Map<K, ? extends V> map) {
        // If it is already an EnumMap (call it "other")...
        if (map instanceof EnumMap<?, ?> other) {
            // Hide a warning about type conversion.
            @SuppressWarnings("unchecked")
            // Treat it as an EnumMap with our types.
            EnumMap<K, V> source = (EnumMap<K, V>) other;
            // Use its key type.
            keyType = source.keyType;
            // Copy its slots.
            values = source.values.clone();
            // Copy its count.
            size = source.size;
        // Otherwise...
        } else {
            // ...an empty map gives no clue about the enum type...
            if (map.isEmpty()) {
                // ...so throw an error.
                throw new IllegalArgumentException("Specified map is empty");
            // End of the if block.
            }
            // Find the enum type from the first key.
            keyType = map.keySet().iterator().next().getDeclaringClass();
            // Make the slots.
            values = new Object[universe().length];
            // Copy all the pairs in.
            putAll(map);
        // End of the else block.
        }
    // End of the method EnumMap.
    }

    // Get the list of enum names.
    private K[] universe() {
        // The first time...
        if (universe == null) {
            // ...ask the enum for all its names.
            universe = keyType.getEnumConstants();
        // End of the if block.
        }
        // Return the list.
        return universe;
    // End of the method universe.
    }

    // Find the slot number for a key.
    private int ordinalOf(Object key) {
        // If it is a name from our enum (call it "constant")...
        if (key instanceof Enum<?> constant && constant.getDeclaringClass() == keyType) {
            // ...its position in the enum is the slot number.
            return constant.ordinal();
        // End of the if block.
        }
        // Otherwise -1 means "not valid".
        return -1;
    // End of the method ordinalOf.
    }

    // Before storing: swap real null for our stand-in.
    private static Object mask(Object value) {
        // An empty slot must mean "no key", so a stored null needs a marker; "? :" picks one of two choices.
        return value == null ? Null.VALUE : value;
    // End of the method mask.
    }

    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // When reading: swap the stand-in back.
    private V unmask(Object value) {
        // Marker becomes null; anything else is the value.
        return value == Null.VALUE ? null : (V) value;
    // End of the method unmask.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // How many pairs.
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // Replaces an inherited method.
    @Override
    // Is this key in the map?
    public boolean containsKey(Object key) {
        // Find its slot.
        int index = ordinalOf(key);
        // The slot must be valid and filled.
        return index >= 0 && values[index] != null;
    // End of the method containsKey.
    }

    // Replaces an inherited method.
    @Override
    // Is this value stored?
    public boolean containsValue(Object value) {
        // Loop (repeat) over every slot.
        for (Object stored : values) {
            // If the slot is filled and its value matches...
            if (stored != null && Objects.equals(unmask(stored), value)) {
                // ...yes.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return false;
    // End of the method containsValue.
    }

    // Replaces an inherited method.
    @Override
    // Get the value for a key.
    public V get(Object key) {
        // Find the slot.
        int index = ordinalOf(key);
        // Null for a bad key, otherwise the value in the slot.
        return index < 0 ? null : unmask(values[index]);
    // End of the method get.
    }

    // Replaces an inherited method.
    @Override
    // Store a value for a key.
    public V put(K key, V value) {
        // Refuse a null key and find its slot.
        int index = ordinalOf(Objects.requireNonNull(key));
        // If the key is from the wrong type...
        if (index < 0) {
            // ...throw an error.
            throw new ClassCastException(key.getClass() + " != " + keyType);
        // End of the if block.
        }
        // What was there before.
        Object previous = values[index];
        // Store the new value.
        values[index] = mask(value);
        // If the slot was empty...
        if (previous == null) {
            // ...there is one more pair.
            size++;
        // End of the if block.
        }
        // Return the old value.
        return unmask(previous);
    // End of the method put.
    }

    // Replaces an inherited method.
    @Override
    // Remove a key.
    public V remove(Object key) {
        // Find its slot.
        int index = ordinalOf(key);
        // If bad or already empty...
        if (index < 0 || values[index] == null) {
            // ...nothing to return.
            return null;
        // End of the if block.
        }
        // Remember the value.
        Object previous = values[index];
        // Empty the slot.
        values[index] = null;
        // One fewer pair.
        size--;
        // Return the removed value.
        return unmask(previous);
    // End of the method remove.
    }

    // Replaces an inherited method.
    @Override
    // Empty the map.
    public void clear() {
        // Set every slot to empty.
        java.util.Arrays.fill(values, null);
        // Count is zero.
        size = 0;
    // End of the method clear.
    }

    // Replaces an inherited method.
    @Override
    // Give a set of all the pairs, working directly on the map.
    public Set<Map.Entry<K, V>> entrySet() {
        // Create the set right here without naming a class.
        return new AbstractSet<>() {
            // Replaces an inherited method.
            @Override
            // Its size.
            public int size() {
                // Same as the map.
                return size;
            // End of the method size.
            }

            // Replaces an inherited method.
            @Override
            // Emptying the set...
            public void clear() {
                // ...empties the map.
                EnumMap.this.clear();
            // End of the method clear.
            }

            // Replaces an inherited method.
            @Override
            // Give an iterator: a helper that hands out pairs one by one.
            public Iterator<Map.Entry<K, V>> iterator() {
                // Create it right here.
                return new Iterator<>() {
                    // Start at the first filled slot.
                    private int next = advance(0);
                    // No pair given yet (-1).
                    private int last = -1;

                    // Replaces an inherited method.
                    @Override
                    // Any pairs left?
                    public boolean hasNext() {
                        // Yes if the next position is inside the array.
                        return next < values.length;
                    // End of the method hasNext.
                    }

                    // Replaces an inherited method.
                    @Override
                    // Give the next pair.
                    public Map.Entry<K, V> next() {
                        // If none are left...
                        if (!hasNext()) {
                            // ...throw an error.
                            throw new NoSuchElementException();
                        // End of the if block.
                        }
                        // Remember this position.
                        last = next;
                        // Move to the next filled slot.
                        next = advance(next + 1);
                        // Return a pair linked to this slot.
                        return new SlotEntry(last);
                    // End of the method next.
                    }

                    // Replaces an inherited method.
                    @Override
                    // Remove the pair just given.
                    public void remove() {
                        // If there is none...
                        if (last < 0) {
                            // ...throw an error.
                            throw new IllegalStateException();
                        // End of the if block.
                        }
                        // Remove its key from the map.
                        EnumMap.this.remove(universe()[last]);
                        // Block removing it twice.
                        last = -1;
                    // End of the method remove.
                    }
                // End of this small class that was written in place.
                };
            // End of the method iterator.
            }
        // End of this small class that was written in place.
        };
    // End of the method entrySet.
    }

    // Find the next filled slot, starting at "index".
    private int advance(int index) {
        // Skip empty slots...
        while (index < values.length && values[index] == null) {
            // ...one at a time.
            index++;
        // End of the loop.
        }
        // Return the position (the array's length if none).
        return index;
    // End of the method advance.
    }

    // Replaces an inherited method.
    @Override
    // Hide a type warning.
    @SuppressWarnings("unchecked")
    // Make a separate copy of the map.
    public EnumMap<K, V> clone() {
        // Try, ready to catch an error.
        try {
            // Java's built-in copy of the fields.
            EnumMap<K, V> copy = (EnumMap<K, V>) super.clone();
            // Give the copy its own slots.
            copy.values = values.clone();
            // Return it.
            return copy;
        // If cloning is not allowed...
        } catch (CloneNotSupportedException exception) {
            // ...that should never happen.
            throw new AssertionError(exception);
        // End of the part that handles an error.
        }
    // End of the method clone.
    }

    // A pair that reads and writes one slot of the map.
    private final class SlotEntry implements Map.Entry<K, V> {
        // Which slot.
        private final int index;

        // Make the pair.
        private SlotEntry(int index) {
            // Remember the slot.
            this.index = index;
        // End of the method SlotEntry.
        }

        // Replaces an inherited method.
        @Override
        // Get the key.
        public K getKey() {
            // The enum name at this position.
            return universe()[index];
        // End of the method getKey.
        }

        // Replaces an inherited method.
        @Override
        // Get the value.
        public V getValue() {
            // Read it from the slot.
            return unmask(values[index]);
        // End of the method getValue.
        }

        // Replaces an inherited method.
        @Override
        // Change the value.
        public V setValue(V value) {
            // Remember the old one.
            V previous = getValue();
            // Careful: if this key was already removed, this puts it back without raising the size count.
            values[index] = mask(value);
            // Return the old value.
            return previous;
        // End of the method setValue.
        }

        // Replaces an inherited method.
        @Override
        // Is another pair equal to this one?
        public boolean equals(Object other) {
            // It must be a pair (call it "entry")...
            return other instanceof Map.Entry<?, ?> entry
                    // ...with the same enum key and an equal value.
                    && getKey() == entry.getKey() && Objects.equals(getValue(), entry.getValue());
        // End of the method equals.
        }

        // Replaces an inherited method.
        @Override
        // A number standing for this pair.
        public int hashCode() {
            // Mix the key's number and the value's number with XOR (^).
            return getKey().hashCode() ^ Objects.hashCode(getValue());
        // End of the method hashCode.
        }

        // Replaces an inherited method.
        @Override
        // Turn the pair into text.
        public String toString() {
            // Like "key=value".
            return getKey() + "=" + getValue();
        // End of the method toString.
        }
    // End of the class SlotEntry.
    }
// End of the class EnumMap.
}
