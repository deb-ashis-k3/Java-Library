// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made NavigableMap from Java so we can use it here.
import java.util.NavigableMap;
// Borrow the ready-made NavigableSet from Java so we can use it here.
import java.util.NavigableSet;
// Borrow the ready-made SortedSet from Java so we can use it here.
import java.util.SortedSet;

// A set (no repeats) showing just the keys of a sorted map. A map pairs each key with a value; <K> is a generic, a stand-in for the key type.
final class NavigableKeySet<K> extends AbstractSet<K> implements NavigableSet<K> {
    // The map behind this set; the set keeps no copy of its own, so changes show up in both.
    private final NavigableMap<K, ?> map;

    // Build the key set on top of the given map.
    NavigableKeySet(NavigableMap<K, ?> map) {
        // Remember that map.
        this.map = map;
    // End of the method NavigableKeySet.
    }

    // @Override means this replaces a method promised by a parent type.
    @Override
    // size tells how many keys there are.
    public int size() {
        // Same as the number of pairs in the map.
        return map.size();
    // End of the method size.
    }

    // Replaces the parent's version.
    @Override
    // isEmpty asks: are there no keys?
    public boolean isEmpty() {
        // Ask the map.
        return map.isEmpty();
    // End of the method isEmpty.
    }

    // Replaces the parent's version.
    @Override
    // contains asks: is this key here?
    public boolean contains(Object key) {
        // Ask the map.
        return map.containsKey(key);
    // End of the method contains.
    }

    // Replaces the parent's version.
    @Override
    // remove deletes a key.
    public boolean remove(Object key) {
        // First note whether the key is there.
        boolean present = map.containsKey(key);
        // If it is...
        if (present) {
            // ...remove it, and its value, from the map.
            map.remove(key);
        // End of the if block.
        }
        // Answer whether something was removed.
        return present;
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // clear removes every key.
    public void clear() {
        // Emptying the map empties this set.
        map.clear();
    // End of the method clear.
    }

    // Replaces the parent's version.
    @Override
    // An iterator hands out the keys one at a time.
    public Iterator<K> iterator() {
        // Get an iterator over the map's key-value pairs.
        Iterator<? extends Map.Entry<K, ?>> entries = map.entrySet().iterator();
        // Make a new iterator, written right here, that passes on only the keys.
        return new Iterator<>() {
            // Replaces the iterator's version.
            @Override
            // hasNext asks: is there another key?
            public boolean hasNext() {
                // Yes if there is another pair.
                return entries.hasNext();
            // End of the method hasNext.
            }

            // Replaces the iterator's version.
            @Override
            // next gives the following key.
            public K next() {
                // Take the next pair and return only its key.
                return entries.next().getKey();
            // End of the method next.
            }

            // Replaces the iterator's version.
            @Override
            // remove deletes the key that next just gave.
            public void remove() {
                // Delete that pair from the map.
                entries.remove();
            // End of the method remove.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Replaces the parent's version.
    @Override
    // A comparator is the rule that decides which of two keys comes first.
    public Comparator<? super K> comparator() {
        // Use the map's rule.
        return map.comparator();
    // End of the method comparator.
    }

    // Replaces the parent's version.
    @Override
    // first gives the first key in order.
    public K first() {
        // Ask the map.
        return map.firstKey();
    // End of the method first.
    }

    // Replaces the parent's version.
    @Override
    // last gives the final key in order.
    public K last() {
        // Ask the map.
        return map.lastKey();
    // End of the method last.
    }

    // Replaces the parent's version.
    @Override
    // lower: the nearest key strictly before this one.
    public K lower(K key) {
        // Ask the map.
        return map.lowerKey(key);
    // End of the method lower.
    }

    // Replaces the parent's version.
    @Override
    // floor: the nearest key before this one, or equal to it.
    public K floor(K key) {
        // Ask the map.
        return map.floorKey(key);
    // End of the method floor.
    }

    // Replaces the parent's version.
    @Override
    // ceiling: the nearest key after this one, or equal to it.
    public K ceiling(K key) {
        // Ask the map.
        return map.ceilingKey(key);
    // End of the method ceiling.
    }

    // Replaces the parent's version.
    @Override
    // higher: the nearest key strictly after this one.
    public K higher(K key) {
        // Ask the map.
        return map.higherKey(key);
    // End of the method higher.
    }

    // Replaces the parent's version.
    @Override
    // pollFirst takes out the first key and gives it back.
    public K pollFirst() {
        // Remove the first pair from the map.
        Map.Entry<K, ?> entry = map.pollFirstEntry();
        // If there was none, give null (nothing); otherwise give its key. The ? : is a short if-else.
        return entry == null ? null : entry.getKey();
    // End of the method pollFirst.
    }

    // Replaces the parent's version.
    @Override
    // pollLast takes out the last key and gives it back.
    public K pollLast() {
        // Remove the last pair from the map.
        Map.Entry<K, ?> entry = map.pollLastEntry();
        // Give its key, or null if the map was empty.
        return entry == null ? null : entry.getKey();
    // End of the method pollLast.
    }

    // Replaces the parent's version.
    @Override
    // descendingSet shows the same keys in reverse order.
    public NavigableSet<K> descendingSet() {
        // Wrap a reversed view of the map in a new key set.
        return new NavigableKeySet<>(map.descendingMap());
    // End of the method descendingSet.
    }

    // Replaces the parent's version.
    @Override
    // reversed is another name for the reverse-order view.
    public NavigableSet<K> reversed() {
        // Reuse descendingSet.
        return descendingSet();
    // End of the method reversed.
    }

    // Replaces the parent's version.
    @Override
    // An iterator that walks the keys backwards.
    public Iterator<K> descendingIterator() {
        // Walk the reversed set.
        return descendingSet().iterator();
    // End of the method descendingIterator.
    }

    // Replaces the parent's version.
    @Override
    // subSet shows only the keys between from and to; the true/false values say whether each end counts.
    public NavigableSet<K> subSet(K from, boolean fromInclusive, K to, boolean toInclusive) {
        // Wrap that slice of the map in a key set.
        return new NavigableKeySet<>(map.subMap(from, fromInclusive, to, toInclusive));
    // End of the method subSet.
    }

    // Replaces the parent's version.
    @Override
    // headSet shows the keys from the start up to a point.
    public NavigableSet<K> headSet(K to, boolean inclusive) {
        // Wrap that part of the map.
        return new NavigableKeySet<>(map.headMap(to, inclusive));
    // End of the method headSet.
    }

    // Replaces the parent's version.
    @Override
    // tailSet shows the keys from a point to the end.
    public NavigableSet<K> tailSet(K from, boolean inclusive) {
        // Wrap that part of the map.
        return new NavigableKeySet<>(map.tailMap(from, inclusive));
    // End of the method tailSet.
    }

    // Replaces the parent's version.
    @Override
    // The short form of subSet.
    public SortedSet<K> subSet(K from, K to) {
        // Include from, leave out to.
        return subSet(from, true, to, false);
    // End of the method subSet.
    }

    // Replaces the parent's version.
    @Override
    // The short form of headSet.
    public SortedSet<K> headSet(K to) {
        // Leave out the end key.
        return headSet(to, false);
    // End of the method headSet.
    }

    // Replaces the parent's version.
    @Override
    // The short form of tailSet.
    public SortedSet<K> tailSet(K from) {
        // Include the starting key.
        return tailSet(from, true);
    // End of the method tailSet.
    }
// End of the class NavigableKeySet.
}
