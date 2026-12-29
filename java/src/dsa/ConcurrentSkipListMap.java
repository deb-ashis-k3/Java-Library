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
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made NavigableSet from Java so we can use it here.
import java.util.NavigableSet;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made SortedMap from Java so we can use it here.
import java.util.SortedMap;
// Borrow the ready-made ConcurrentMap from Java so we can use it here.
import java.util.concurrent.ConcurrentMap;
// Borrow the ready-made ConcurrentNavigableMap from Java so we can use it here.
import java.util.concurrent.ConcurrentNavigableMap;
// Borrow the ready-made ThreadLocalRandom from Java so we can use it here.
import java.util.concurrent.ThreadLocalRandom;
// Borrow the ready-made AtomicReferenceArray from Java so we can use it here.
import java.util.concurrent.atomic.AtomicReferenceArray;
// Borrow the ready-made BiFunction from Java so we can use it here.
import java.util.function.BiFunction;
// Borrow the ready-made Function from Java so we can use it here.
import java.util.function.Function;

// A sorted map (key -> value pairs) safe for many threads (workers); K and V are generics, stand-ins for the key and value types.
public class ConcurrentSkipListMap<K, V> extends NavigableMapView<K, V>
        // It can search for nearby keys, be copied and be saved to a file.
        implements ConcurrentNavigableMap<K, V>, Cloneable, Serializable {
    // A version number Java checks when loading a saved map.
    private static final long serialVersionUID = 1L;

    // The skip list (a sorted list with shortcut floors) holding the data; "transient" means automatic saving skips it.
    private transient SkipList<K, V> list;
    // The key limits and direction of this view.
    private final transient Range<K> range;

    // Create an empty map sorted in the keys' natural order.
    public ConcurrentSkipListMap() {
        // Reuse the next constructor (setup code) with no comparison rule.
        this((Comparator<? super K>) null);
    // End of the method ConcurrentSkipListMap.
    }

    // Create an empty map with your own rule for ordering keys.
    public ConcurrentSkipListMap(Comparator<? super K> comparator) {
        // Make a new skip list and allow all keys.
        this(new SkipList<>(comparator), Range.all());
    // End of the method ConcurrentSkipListMap.
    }

    // Create a map filled from another map.
    public ConcurrentSkipListMap(Map<? extends K, ? extends V> map) {
        // Start empty with natural order.
        this((Comparator<? super K>) null);
        // Copy every pair in.
        putAll(map);
    // End of the method ConcurrentSkipListMap.
    }

    // Create a map from a sorted map.
    public ConcurrentSkipListMap(SortedMap<K, ? extends V> map) {
        // Use the same ordering rule as that map.
        this(map.comparator());
        // Copy every pair in.
        putAll(map);
    // End of the method ConcurrentSkipListMap.
    }

    // A private constructor used to make views: windows onto the same data.
    private ConcurrentSkipListMap(SkipList<K, V> list, Range<K> range) {
        // Share the list.
        this.list = list;
        // Remember this view's limits.
        this.range = range;
    // End of the method ConcurrentSkipListMap.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // Tell the parent class where the data is stored.
    Store<K, V> store() {
        // Hand over the skip list.
        return list;
    // End of the method store.
    }

    // Replaces an inherited method.
    @Override
    // Tell the parent class this view's limits.
    Range<K> range() {
        // If none were set, allow everything; "? :" picks one of two choices.
        return range == null ? Range.all() : range;
    // End of the method range.
    }

    // Replaces an inherited method.
    @Override
    // Make another view with new limits.
    ConcurrentSkipListMap<K, V> view(Range<K> newRange) {
        // Same data, different window.
        return new ConcurrentSkipListMap<>(list, newRange);
    // End of the method view.
    }

    // Replaces an inherited method.
    @Override
    // Turn an internal box into the key-value pair given to the user.
    Map.Entry<K, V> expose(Node<K, V> node) {
        // Give a read-only copy so outsiders cannot change the data through it.
        return new AbstractMap.SimpleImmutableEntry<>(node.key, node.value);
    // End of the method expose.
    }

    // Replaces an inherited method.
    @Override
    // A view of keys between "from" and "to".
    public ConcurrentSkipListMap<K, V> subMap(K from, boolean fromInclusive, K to, boolean toInclusive) {
        // Let the parent do it, then label the result as this map type (a cast).
        return (ConcurrentSkipListMap<K, V>) super.subMap(from, fromInclusive, to, toInclusive);
    // End of the method subMap.
    }

    // Replaces an inherited method.
    @Override
    // A view of keys before "to".
    public ConcurrentSkipListMap<K, V> headMap(K to, boolean inclusive) {
        // Parent does the work; we cast the answer.
        return (ConcurrentSkipListMap<K, V>) super.headMap(to, inclusive);
    // End of the method headMap.
    }

    // Replaces an inherited method.
    @Override
    // A view of keys from "from" onwards.
    public ConcurrentSkipListMap<K, V> tailMap(K from, boolean inclusive) {
        // Parent does the work; we cast the answer.
        return (ConcurrentSkipListMap<K, V>) super.tailMap(from, inclusive);
    // End of the method tailMap.
    }

    // Replaces an inherited method.
    @Override
    // Short form of subMap.
    public ConcurrentSkipListMap<K, V> subMap(K from, K to) {
        // Start included, end left out.
        return subMap(from, true, to, false);
    // End of the method subMap.
    }

    // Replaces an inherited method.
    @Override
    // Short form of headMap.
    public ConcurrentSkipListMap<K, V> headMap(K to) {
        // The end key is left out.
        return headMap(to, false);
    // End of the method headMap.
    }

    // Replaces an inherited method.
    @Override
    // Short form of tailMap.
    public ConcurrentSkipListMap<K, V> tailMap(K from) {
        // The start key is included.
        return tailMap(from, true);
    // End of the method tailMap.
    }

    // Replaces an inherited method.
    @Override
    // The same map seen from largest key to smallest.
    public ConcurrentSkipListMap<K, V> descendingMap() {
        // Parent builds the reversed view; we cast it.
        return (ConcurrentSkipListMap<K, V>) super.descendingMap();
    // End of the method descendingMap.
    }

    // Replaces an inherited method.
    @Override
    // All the keys as a set.
    public NavigableSet<K> keySet() {
        // The set stays sorted and can search nearby keys.
        return navigableKeySet();
    // End of the method keySet.
    }

    // Replaces an inherited method.
    @Override
    // Remove and return the first pair.
    public Map.Entry<K, V> pollFirstEntry() {
        // A lock: only one thread at a time may run this block for this data.
        synchronized (list) {
            // Let the parent do it safely.
            return super.pollFirstEntry();
        // End of the part only one thread can run at a time.
        }
    // End of the method pollFirstEntry.
    }

    // Replaces an inherited method.
    @Override
    // Remove and return the last pair.
    public Map.Entry<K, V> pollLastEntry() {
        // Lock the data.
        synchronized (list) {
            // Let the parent do it.
            return super.pollLastEntry();
        // End of the part only one thread can run at a time.
        }
    // End of the method pollLastEntry.
    }

    // Replaces an inherited method.
    @Override
    // Add the pair only if the key has no value yet.
    public V putIfAbsent(K key, V value) {
        // Refuse an empty (null) value.
        Objects.requireNonNull(value);
        // Lock so the check and the add happen together.
        synchronized (list) {
            // Look for an existing value.
            V current = get(key);
            // If none, add ours; otherwise return what is there.
            return current == null ? put(key, value) : current;
        // End of the part only one thread can run at a time.
        }
    // End of the method putIfAbsent.
    }

    // Replaces an inherited method.
    @Override
    // Remove the key only if it has this exact value.
    public boolean remove(Object key, Object value) {
        // Refuse a null key.
        Objects.requireNonNull(key);
        // Lock the data.
        synchronized (list) {
            // Look up the current value.
            V current = get(key);
            // If missing or different...
            if (current == null || !current.equals(value)) {
                // ...do nothing and say false.
                return false;
            // End of the if block.
            }
            // Otherwise remove it.
            remove(key);
            // Report success.
            return true;
        // End of the part only one thread can run at a time.
        }
    // End of the method remove.
    }

    // Replaces an inherited method.
    @Override
    // Swap the value only if the current one equals the old one.
    public boolean replace(K key, V oldValue, V newValue) {
        // The old value cannot be null.
        Objects.requireNonNull(oldValue);
        // The new value cannot be null.
        Objects.requireNonNull(newValue);
        // Lock the data.
        synchronized (list) {
            // Read the current value.
            V current = get(key);
            // If it is not what we expected...
            if (current == null || !current.equals(oldValue)) {
                // ...say false.
                return false;
            // End of the if block.
            }
            // Store the new value.
            put(key, newValue);
            // Report success.
            return true;
        // End of the part only one thread can run at a time.
        }
    // End of the method replace.
    }

    // Replaces an inherited method.
    @Override
    // Change the value only if the key already exists.
    public V replace(K key, V value) {
        // The new value cannot be null.
        Objects.requireNonNull(value);
        // Lock the data.
        synchronized (list) {
            // Missing key gives null; otherwise store the value and return the old one.
            return get(key) == null ? null : put(key, value);
        // End of the part only one thread can run at a time.
        }
    // End of the method replace.
    }

    // Replaces an inherited method.
    @Override
    // If the key has no value, make one with the given function (a small recipe).
    public V computeIfAbsent(K key, Function<? super K, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Lock the data.
        synchronized (list) {
            // Look up the key.
            V current = get(key);
            // If it already has a value...
            if (current != null) {
                // ...just return it.
                return current;
            // End of the if block.
            }
            // Otherwise run the recipe to make a value.
            V created = function.apply(key);
            // If the recipe produced something...
            if (created != null) {
                // ...store it.
                put(key, created);
            // End of the if block.
            }
            // Return the new value.
            return created;
        // End of the part only one thread can run at a time.
        }
    // End of the method computeIfAbsent.
    }

    // Replaces an inherited method.
    @Override
    // Recalculate the value only if the key exists.
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Lock the data.
        synchronized (list) {
            // Missing key gives null; otherwise recalculate.
            return get(key) == null ? null : compute(key, function);
        // End of the part only one thread can run at a time.
        }
    // End of the method computeIfPresent.
    }

    // Replaces an inherited method.
    @Override
    // Recalculate the value for a key, whether or not it exists.
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> function) {
        // The function must exist.
        Objects.requireNonNull(function);
        // Lock the data.
        synchronized (list) {
            // Current value, or null.
            V current = get(key);
            // Ask the recipe for the new value.
            V result = function.apply(key, current);
            // If there is a new value...
            if (result != null) {
                // ...store it.
                put(key, result);
            // Otherwise, if there was an old value...
            } else if (current != null) {
                // ...remove the key.
                remove(key);
            // End of the else-if block.
            }
            // Return the result.
            return result;
        // End of the part only one thread can run at a time.
        }
    // End of the method compute.
    }

    // Replaces an inherited method.
    @Override
    // Combine a given value with the one already stored.
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> function) {
        // The given value cannot be null.
        Objects.requireNonNull(value);
        // The function must exist.
        Objects.requireNonNull(function);
        // Lock the data.
        synchronized (list) {
            // Current value, or null.
            V current = get(key);
            // Use ours if empty; else blend old and new with the function.
            V result = current == null ? value : function.apply(current, value);
            // If the result is not null...
            if (result != null) {
                // ...store it.
                put(key, result);
            // Otherwise...
            } else {
                // ...remove the key.
                remove(key);
            // End of the else block.
            }
            // Return the result.
            return result;
        // End of the part only one thread can run at a time.
        }
    // End of the method merge.
    }

    // Replaces an inherited method.
    @Override
    // Change every value using the function.
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        // Use the ready-made version from the ConcurrentNavigableMap interface.
        ConcurrentNavigableMap.super.replaceAll(function);
    // End of the method replaceAll.
    }

    // Replaces an inherited method.
    @Override
    // Make a separate copy of this map.
    public Object clone() {
        // Careful: it uses the original key ordering, so copying a reversed view gives a normal-order map.
        ConcurrentSkipListMap<K, V> copy = new ConcurrentSkipListMap<>(list.ordering);
        // Copy the visible pairs in.
        copy.putAll(this);
        // Return the copy.
        return copy;
    // End of the method clone.
    }

    // Java calls this when saving: it chooses what gets saved instead.
    private Object writeReplace() {
        // Save a small helper object rather than the whole structure.
        return new SerializedForm<>(this);
    // End of the method writeReplace.
    }

    // The helper that is written to the file.
    private static final class SerializedForm<K, V> implements Serializable {
        // Version number for the saved form.
        private static final long serialVersionUID = 1L;
        // The map being saved or rebuilt.
        private transient ConcurrentSkipListMap<K, V> map;

        // Build the helper around a map.
        private SerializedForm(ConcurrentSkipListMap<K, V> map) {
            // Remember the map.
            this.map = map;
        // End of the method SerializedForm.
        }

        // Called to write the data out.
        private void writeObject(ObjectOutputStream output) throws IOException {
            // First save the ordering rule.
            output.writeObject(map.list.ordering);
            // Then save all the pairs.
            MapIO.write(output, map);
        // End of the method writeObject.
        }

        // Hide a warning about type conversion.
        @SuppressWarnings("unchecked")
        // Called to read the data back.
        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            // Read the ordering rule and make an empty map with it.
            map = new ConcurrentSkipListMap<>((Comparator<? super K>) input.readObject());
            // Read all the pairs into it.
            MapIO.read(input, map);
        // End of the method readObject.
        }

        // Called after loading to choose the object to hand back.
        private Object readResolve() {
            // Give back the rebuilt map, not the helper.
            return map;
        // End of the method readResolve.
        }
    // End of the class SerializedForm.
    }

    // A Tower is a box that stands on several floors of the skip list.
    private static final class Tower<K, V> extends Node<K, V> {
        // Arrows to the next tower on each floor; "atomic" means each arrow is safely updated between threads.
        private final AtomicReferenceArray<Tower<K, V>> next;
        // Set when removed; "volatile" means other threads see the change at once.
        private volatile boolean deleted;

        // Build a tower with a key, value and height.
        private Tower(K key, V value, int levels) {
            // Let the parent store the key and value.
            super(key, value);
            // Make one empty arrow per floor.
            next = new AtomicReferenceArray<>(levels);
        // End of the method Tower.
        }

        // Replaces an inherited method.
        @Override
        // Changing a value through the box is not allowed.
        public V setValue(V newValue) {
            // Throw an error saying so.
            throw new UnsupportedOperationException();
        // End of the method setValue.
        }
    // End of the class Tower.
    }

    // The skip list itself: a sorted list with express lanes for fast searching.
    private static final class SkipList<K, V> extends Store<K, V> {
        // At most 32 floors.
        private static final int MAX_LEVEL = 32;

        // A starting tower with no key, before everything on every floor.
        private final Tower<K, V> head = new Tower<>(null, null, MAX_LEVEL);
        // How many pairs are stored.
        private volatile int count;

        // Set up an empty list.
        private SkipList(Comparator<? super K> ordering) {
            // Give the ordering rule to the parent.
            super(ordering);
        // End of the method SkipList.
        }

        // Find the last tower before a key (or at it, if passEqual), optionally noting the path.
        private Tower<K, V> predecessor(Object key, boolean passEqual, Tower<K, V>[] path) {
            // Start at the head.
            Tower<K, V> node = head;
            // Loop (repeat) from the top floor down to the bottom.
            for (int level = MAX_LEVEL - 1; level >= 0; level--) {
                // The next tower on this floor.
                Tower<K, V> next = node.next.get(level);
                // While there is a tower ahead...
                while (next != null) {
                    // ...compare its key with the wanted key.
                    int comparison = compare(next.key, key);
                    // If it is past the key, or equal and we must stop before...
                    if (comparison > 0 || (comparison == 0 && !passEqual)) {
                        // ...stop moving on this floor.
                        break;
                    // End of the if block.
                    }
                    // Otherwise step forward.
                    node = next;
                    // Look at the next one.
                    next = node.next.get(level);
                // End of the loop.
                }
                // If the caller wants the path...
                if (path != null) {
                    // ...record where we were on this floor (an array, a row of slots).
                    path[level] = node;
                // End of the if block.
                }
            // End of the loop.
            }
            // Return the tower we ended on.
            return node;
        // End of the method predecessor.
        }

        // Replaces an inherited method.
        @Override
        // Find the box with exactly this key.
        Node<K, V> find(Object key) {
            // Null keys are refused.
            Objects.requireNonNull(key);
            // Get the first box at or after the key.
            Node<K, V> node = ceiling(key, true);
            // Keep it only if the key really matches, else nothing.
            return node != null && compare(key, node.key) == 0 ? node : null;
        // End of the method find.
        }

        // Replaces an inherited method.
        @Override
        // Find the first box after the key (or equal, if inclusive).
        Node<K, V> ceiling(Object key, boolean inclusive) {
            // Null keys are refused.
            Objects.requireNonNull(key);
            // Jump close using the shortcuts, then take the next box on the bottom floor.
            Tower<K, V> node = predecessor(key, !inclusive, null).next.get(0);
            // Walk forward while there are boxes.
            while (node != null) {
                // Compare with the key.
                int comparison = compare(node.key, key);
                // If it is not removed and fits...
                if (!node.deleted && (comparison > 0 || (inclusive && comparison == 0))) {
                    // ...we found it.
                    break;
                // End of the if block.
                }
                // Otherwise keep going.
                node = node.next.get(0);
            // End of the loop.
            }
            // Return it, or nothing.
            return node;
        // End of the method ceiling.
        }

        // Replaces an inherited method.
        @Override
        // Find the last box before the key (or equal, if inclusive).
        Node<K, V> floor(Object key, boolean inclusive) {
            // Null keys are refused.
            Objects.requireNonNull(key);
            // Get the closest box not past the key.
            Tower<K, V> node = predecessor(key, inclusive, null);
            // While that box was removed (and is not the head)...
            while (node != head && node.deleted) {
                // ...step back to the one before it.
                node = predecessor(node.key, false, null);
            // End of the loop.
            }
            // The head means there is nothing suitable; otherwise return the box.
            return node == head ? null : node;
        // End of the method floor.
        }

        // Replaces an inherited method.
        @Override
        // The smallest key's box.
        Node<K, V> first() {
            // Start just after the head.
            Tower<K, V> node = head.next.get(0);
            // Skip removed boxes...
            while (node != null && node.deleted) {
                // ...moving forward.
                node = node.next.get(0);
            // End of the loop.
            }
            // Return it, or nothing.
            return node;
        // End of the method first.
        }

        // Replaces an inherited method.
        @Override
        // The largest key's box.
        Node<K, V> last() {
            // Start at the head.
            Tower<K, V> node = head;
            // Go down floor by floor.
            for (int level = MAX_LEVEL - 1; level >= 0; level--) {
                // Run as far right as possible...
                while (node.next.get(level) != null) {
                    // ...one step at a time.
                    node = node.next.get(level);
                // End of the loop.
                }
            // End of the loop.
            }
            // If the end box was removed...
            while (node != head && node.deleted) {
                // ...step back.
                node = predecessor(node.key, false, null);
            // End of the loop.
            }
            // Head alone means the list is empty; otherwise return the box.
            return node == head ? null : node;
        // End of the method last.
        }

        // Replaces an inherited method.
        @Override
        // The box following this one.
        Node<K, V> after(Node<K, V> current) {
            // First key strictly greater.
            return ceiling(current.key, false);
        // End of the method after.
        }

        // Replaces an inherited method.
        @Override
        // The box before this one.
        Node<K, V> before(Node<K, V> current) {
            // Last key strictly smaller.
            return floor(current.key, false);
        // End of the method before.
        }

        // Replaces an inherited method.
        @Override
        // Hide type warnings.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // Add or update a pair; "synchronized" lets one writer at a time.
        synchronized V put(K key, V value) {
            // Refuse a null key.
            Objects.requireNonNull(key);
            // Refuse a null value.
            Objects.requireNonNull(value);
            // Compare the key with itself, to fail early if it cannot be ordered.
            compare(key, key);
            // Room to remember the tower before the spot on each floor (an array, a row of slots).
            Tower<K, V>[] path = (Tower<K, V>[]) new Tower[MAX_LEVEL];
            // Search and take the next tower on the bottom floor.
            Tower<K, V> existing = predecessor(key, false, path).next.get(0);
            // If that tower has the same key...
            if (existing != null && compare(existing.key, key) == 0) {
                // ...remember its old value,
                V previous = existing.value;
                // put in the new value,
                existing.value = value;
                // and return the old one.
                return previous;
            // End of the if block.
            }
            // Start with a height of one floor.
            int levels = 1;
            // Flip coins to decide how much taller to make it.
            while (levels < MAX_LEVEL && ThreadLocalRandom.current().nextBoolean()) {
                // Add a floor.
                levels++;
            // End of the loop.
            }
            // Make the new tower.
            Tower<K, V> added = new Tower<>(key, value, levels);
            // For each of its floors...
            for (int level = 0; level < levels; level++) {
                // ...point it at the next tower,
                added.next.set(level, path[level].next.get(level));
                // then point the previous tower at it.
                path[level].next.set(level, added);
            // End of the loop.
            }
            // Count one more pair.
            count++;
            // Null means there was no old value.
            return null;
        // End of the method put.
        }

        // Replaces an inherited method.
        @Override
        // Hide type warnings.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // Remove a key; one writer at a time.
        synchronized Node<K, V> delete(Object key) {
            // Refuse a null key.
            Objects.requireNonNull(key);
            // Room for the previous tower on each floor.
            Tower<K, V>[] path = (Tower<K, V>[]) new Tower[MAX_LEVEL];
            // Search for the key.
            Tower<K, V> target = predecessor(key, false, path).next.get(0);
            // If it is not there...
            if (target == null || compare(target.key, key) != 0) {
                // ...return nothing.
                return null;
            // End of the if block.
            }
            // Mark it removed so readers skip it.
            target.deleted = true;
            // For each of its floors, top first...
            for (int level = target.next.length() - 1; level >= 0; level--) {
                // ...make the previous tower skip over it.
                path[level].next.set(level, target.next.get(level));
            // End of the loop.
            }
            // Count one fewer.
            count--;
            // Return the removed box.
            return target;
        // End of the method delete.
        }

        // Replaces an inherited method.
        @Override
        // How many pairs.
        int size() {
            // Just return the counter.
            return count;
        // End of the method size.
        }

        // Replaces an inherited method.
        @Override
        // The parent asks for a change counter.
        int modCount() {
            // Always 0: this list does not track changes that way.
            return 0;
        // End of the method modCount.
        }

        // Replaces an inherited method.
        @Override
        // Empty the list.
        synchronized void clear() {
            // For each tower on the bottom floor...
            for (Tower<K, V> node = head.next.get(0); node != null; node = node.next.get(0)) {
                // ...mark it removed.
                node.deleted = true;
            // End of the loop.
            }
            // Then for every floor...
            for (int level = 0; level < MAX_LEVEL; level++) {
                // ...cut the head's arrow.
                head.next.set(level, null);
            // End of the loop.
            }
            // Zero pairs now.
            count = 0;
        // End of the method clear.
        }
    // End of the class SkipList.
    }
// End of the class ConcurrentSkipListMap.
}
