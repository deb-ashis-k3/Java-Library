// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Dictionary from Java so we can use it here.
import java.util.Dictionary;
// Borrow the ready-made Enumeration from Java so we can use it here.
import java.util.Enumeration;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made Set from Java so we can use it here.
import java.util.Set;
// Borrow the ready-made BiConsumer from Java so we can use it here.
import java.util.function.BiConsumer;
// Borrow the ready-made BiFunction from Java so we can use it here.
import java.util.function.BiFunction;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// Hashtable is a map (it stores key and value pairs, like a word and its meaning) safe for many threads (workers running at once); K is the key type, V the value type.
public class Hashtable<K, V> extends Dictionary<K, V> implements Map<K, V>, Cloneable, Serializable {
    // A version number used when saving and loading.
    private static final long serialVersionUID = 1L;

    // The HashMap that really stores the pairs.
    private HashMap<K, V> store;
    // A locked wrapper around the store, made when first needed; "transient" means it is not saved.
    private transient Map<K, V> view;

    // Make an empty table.
    public Hashtable() {
        // Use starting size 11, and grow when about 75% full.
        this(11, 0.75f);
    // End of the method Hashtable.
    }

    // Make a table with a chosen starting size.
    public Hashtable(int initialCapacity) {
        // Use the usual 75% fill limit.
        this(initialCapacity, 0.75f);
    // End of the method Hashtable.
    }

    // Make a table with a chosen starting size and fill limit (load factor).
    public Hashtable(int initialCapacity, float loadFactor) {
        // Create the real storage.
        store = new HashMap<>(initialCapacity, loadFactor);
    // End of the method Hashtable.
    }

    // Make a table copying the pairs from another map.
    public Hashtable(Map<? extends K, ? extends V> map) {
        // First set up an empty table.
        this();
        // Then add all the pairs.
        putAll(map);
    // End of the method Hashtable.
    }

    // Get the locked wrapper; "synchronized" lets only one thread run this at a time.
    private synchronized Map<K, V> view() {
        // If it does not exist yet...
        if (view == null) {
            // ...wrap the store so that each call takes a lock (a one-at-a-time key).
            view = java.util.Collections.synchronizedMap(store);
        // End of the if block.
        }
        // Give back the wrapper.
        return view;
    // End of the method view.
    }

    // This label says we are replacing a method from a parent type.
    @Override
    // How many pairs there are.
    public int size() {
        // Ask the locked wrapper.
        return view().size();
    // End of the method size.
    }

    // Replacing a parent method.
    @Override
    // Is the table empty?
    public boolean isEmpty() {
        // Ask the wrapper.
        return view().isEmpty();
    // End of the method isEmpty.
    }

    // Replacing a parent method.
    @Override
    // An old-style walker (Enumeration) over all the keys.
    public Enumeration<K> keys() {
        // Build it from the set of keys.
        return java.util.Collections.enumeration(keySet());
    // End of the method keys.
    }

    // Replacing a parent method.
    @Override
    // An old-style walker over all the values.
    public Enumeration<V> elements() {
        // Build it from the collection of values.
        return java.util.Collections.enumeration(values());
    // End of the method elements.
    }

    // Old name for "is this value stored?".
    public boolean contains(Object value) {
        // Use containsValue.
        return containsValue(value);
    // End of the method contains.
    }

    // Replacing a parent method.
    @Override
    // Is this value stored under any key?
    public boolean containsValue(Object value) {
        // Null (nothing) is not allowed.
        Objects.requireNonNull(value);
        // Ask the wrapper.
        return view().containsValue(value);
    // End of the method containsValue.
    }

    // Replacing a parent method.
    @Override
    // Is this key in the table?
    public boolean containsKey(Object key) {
        // Null keys are not allowed.
        Objects.requireNonNull(key);
        // Ask the wrapper.
        return view().containsKey(key);
    // End of the method containsKey.
    }

    // Replacing a parent method.
    @Override
    // Look up the value for a key.
    public V get(Object key) {
        // Null keys are not allowed.
        Objects.requireNonNull(key);
        // Give back the value, or null if the key is missing.
        return view().get(key);
    // End of the method get.
    }

    // Replacing a parent method.
    @Override
    // Store a value under a key.
    public V put(K key, V value) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // The value must not be null.
        Objects.requireNonNull(value);
        // Store it and give back the old value, if any.
        return view().put(key, value);
    // End of the method put.
    }

    // Replacing a parent method.
    @Override
    // Remove a key and its value.
    public V remove(Object key) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // Remove it and give back the old value.
        return view().remove(key);
    // End of the method remove.
    }

    // Replacing a parent method.
    @Override
    // Copy every pair from another map.
    public void putAll(Map<? extends K, ? extends V> map) {
        // Go through the pairs one by one (a loop).
        for (Map.Entry<? extends K, ? extends V> entry : map.entrySet()) {
            // Add each pair; put() refuses nulls.
            put(entry.getKey(), entry.getValue());
        // End of the loop.
        }
    // End of the method putAll.
    }

    // Replacing a parent method.
    @Override
    // Remove everything.
    public void clear() {
        // Ask the wrapper to clear.
        view().clear();
    // End of the method clear.
    }

    // Replacing a parent method.
    @Override
    // The set of all keys (changes to it affect the table).
    public Set<K> keySet() {
        // Give back the wrapper's key set.
        return view().keySet();
    // End of the method keySet.
    }

    // Replacing a parent method.
    @Override
    // All the values (changes affect the table).
    public Collection<V> values() {
        // Give back the wrapper's values.
        return view().values();
    // End of the method values.
    }

    // Replacing a parent method.
    @Override
    // All the pairs; Careful: setValue on a pair can store null, which this table otherwise forbids.
    public Set<Map.Entry<K, V>> entrySet() {
        // Give back the wrapper's set of pairs.
        return view().entrySet();
    // End of the method entrySet.
    }

    // Replacing a parent method.
    @Override
    // Look up a key, with a backup answer.
    public V getOrDefault(Object key, V defaultValue) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // Give the value, or defaultValue if the key is missing.
        return view().getOrDefault(key, defaultValue);
    // End of the method getOrDefault.
    }

    // Replacing a parent method.
    @Override
    // Do something with every pair.
    public void forEach(BiConsumer<? super K, ? super V> action) {
        // The wrapper runs the action on each one.
        view().forEach(action);
    // End of the method forEach.
    }

    // Replacing a parent method.
    @Override
    // Change every value using a function (a small recipe).
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Replace each value with the function's answer, refusing null answers (-> writes a tiny function).
        view().replaceAll((key, value) -> Objects.requireNonNull(function.apply(key, value)));
    // End of the method replaceAll.
    }

    // Replacing a parent method.
    @Override
    // Store a value only if the key has none yet.
    public V putIfAbsent(K key, V value) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // The value must not be null.
        Objects.requireNonNull(value);
        // Let the wrapper do it.
        return view().putIfAbsent(key, value);
    // End of the method putIfAbsent.
    }

    // Replacing a parent method.
    @Override
    // Remove the pair only if the key currently has exactly this value.
    public boolean remove(Object key, Object value) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // The value must not be null.
        Objects.requireNonNull(value);
        // Say whether it was removed.
        return view().remove(key, value);
    // End of the method remove.
    }

    // Replacing a parent method.
    @Override
    // Change the value only if it currently equals oldValue.
    public boolean replace(K key, V oldValue, V newValue) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // The old value must not be null.
        Objects.requireNonNull(oldValue);
        // The new value must not be null.
        Objects.requireNonNull(newValue);
        // Say whether it was changed.
        return view().replace(key, oldValue, newValue);
    // End of the method replace.
    }

    // Replacing a parent method.
    @Override
    // Change the value only if the key already exists.
    public V replace(K key, V value) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // The value must not be null.
        Objects.requireNonNull(value);
        // Give back the old value.
        return view().replace(key, value);
    // End of the method replace.
    }

    // Replacing a parent method.
    @Override
    // If the key is missing, make a value with the function and store it.
    public V computeIfAbsent(K key, Function<? super K, ? extends V> function) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // Let the wrapper do it.
        return view().computeIfAbsent(key, function);
    // End of the method computeIfAbsent.
    }

    // Replacing a parent method.
    @Override
    // If the key exists, work out a new value from the old one.
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> function) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // Let the wrapper do it.
        return view().computeIfPresent(key, function);
    // End of the method computeIfPresent.
    }

    // Replacing a parent method.
    @Override
    // Work out a new value for the key, whether or not it exists.
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> function) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // Let the wrapper do it.
        return view().compute(key, function);
    // End of the method compute.
    }

    // Replacing a parent method.
    @Override
    // Store the value, or combine it with the existing one using the function.
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> function) {
        // The key must not be null.
        Objects.requireNonNull(key);
        // Let the wrapper do it.
        return view().merge(key, value, function);
    // End of the method merge.
    }

    // Replacing a parent method.
    @Override
    // Are two maps equal?
    public boolean equals(Object other) {
        // Yes if it is this very table, or both hold the same pairs.
        return other == this || view().equals(other);
    // End of the method equals.
    }

    // Replacing a parent method.
    @Override
    // A number that sums up the contents, used by hash tables.
    public int hashCode() {
        // Ask the wrapper for it.
        return view().hashCode();
    // End of the method hashCode.
    }

    // Replacing a parent method.
    @Override
    // Turn the table into readable text.
    public String toString() {
        // Ask the wrapper for it.
        return view().toString();
    // End of the method toString.
    }

    // Replacing a parent method.
    @Override
    // Hide Java's warning about an unchecked type conversion.
    @SuppressWarnings("unchecked")
    // Make a copy of the table (keys and values themselves are shared).
    public synchronized Object clone() {
        // "try" runs code that might report a problem.
        try {
            // Ask Java for a basic copy of this object.
            Hashtable<K, V> copy = (Hashtable<K, V>) super.clone();
            // Give the copy its own separate store.
            copy.store = (HashMap<K, V>) store.clone();
            // Clear the copy's wrapper so it makes a new one for its own store.
            copy.view = null;
            // Give back the copy.
            return copy;
        // Runs only if Java says copying is not supported.
        } catch (CloneNotSupportedException exception) {
            // That should be impossible, so report a serious error.
            throw new AssertionError(exception);
        // End of the part that handles an error.
        }
    // End of the method clone.
    }
// End of the class Hashtable.
}
