// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made AbstractMap from Java so we can use it here.
import java.util.AbstractMap;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made NavigableMap from Java so we can use it here.
import java.util.NavigableMap;
// Borrow the ready-made NavigableSet from Java so we can use it here.
import java.util.NavigableSet;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made Set from Java so we can use it here.
import java.util.Set;
// Borrow the ready-made SortedMap from Java so we can use it here.
import java.util.SortedMap;

// Shared code for sorted maps (key-value pairs kept in key order). abstract means it is only a base for other classes. K and V are generics: any key and value types.
abstract class NavigableMapView<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V> {
    // A Node is one key-value pair.
    static class Node<K, V> implements Map.Entry<K, V> {
        // The key.
        K key;
        // The value; volatile means other threads (helpers running code) see changes to it.
        volatile V value;

        // Build a pair.
        Node(K key, V value) {
            // Store the key.
            this.key = key;
            // Store the value.
            this.value = value;
        // End of the method Node.
        }

        // @Override means this replaces a method promised by a parent type.
        @Override
        // Read the key.
        public K getKey() {
            // Give it.
            return key;
        // End of the method getKey.
        }

        // Replaces the parent's version.
        @Override
        // Read the value.
        public V getValue() {
            // Give it.
            return value;
        // End of the method getValue.
        }

        // Replaces the parent's version.
        @Override
        // Change the value.
        public V setValue(V newValue) {
            // Remember the old one.
            V previous = value;
            // Store the new one.
            value = newValue;
            // Give back the old one.
            return previous;
        // End of the method setValue.
        }

        // Replaces the parent's version.
        @Override
        // equals asks: are two pairs the same?
        public boolean equals(Object other) {
            // The other thing must be a pair (called entry)...
            return other instanceof Map.Entry<?, ?> entry
                    // ...with an equal key and an equal value.
                    && Objects.equals(key, entry.getKey()) && Objects.equals(value, entry.getValue());
        // End of the method equals.
        }

        // Replaces the parent's version.
        @Override
        // hashCode is a number made from the contents, used by hash-based collections.
        public int hashCode() {
            // Mix the key's and value's numbers with ^ (a bit operation).
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        // End of the method hashCode.
        }

        // Replaces the parent's version.
        @Override
        // Text form of the pair.
        public String toString() {
            // Like key=value.
            return key + "=" + value;
        // End of the method toString.
        }
    // End of the class Node.
    }

    // A Store is the thing that really holds the pairs (for example a tree).
    abstract static class Store<K, V> {
        // The comparator (rule for which key comes first); null means natural order.
        final Comparator<? super K> ordering;

        // Build a store.
        Store(Comparator<? super K> ordering) {
            // Keep the rule.
            this.ordering = ordering;
        // End of the method Store.
        }

        // Silence a warning about type changes.
        @SuppressWarnings("unchecked")
        // Compare two keys: negative means the first comes first, 0 means equal.
        final int compare(Object first, Object second) {
            // Is there a special rule?
            if (ordering != null) {
                // Use it.
                return ordering.compare((K) first, (K) second);
            // End of the if block.
            }
            // Otherwise the keys compare themselves.
            return ((Comparable<Object>) first).compareTo(second);
        // End of the method compare.
        }

        // Every store must offer find: get the pair with this key.
        abstract Node<K, V> find(Object key);

        // The nearest pair at or above a key.
        abstract Node<K, V> ceiling(Object key, boolean inclusive);

        // The nearest pair at or below a key.
        abstract Node<K, V> floor(Object key, boolean inclusive);

        // The smallest pair.
        abstract Node<K, V> first();

        // The biggest pair.
        abstract Node<K, V> last();

        // The pair after a given one.
        abstract Node<K, V> after(Node<K, V> node);

        // The pair before a given one.
        abstract Node<K, V> before(Node<K, V> node);

        // Add or update a pair.
        abstract V put(K key, V value);

        // Remove a pair.
        abstract Node<K, V> delete(Object key);

        // How many pairs.
        abstract int size();

        // A counter of changes.
        abstract int modCount();

        // Remove everything.
        abstract void clear();
    // End of the class Store.
    }

    // A Range describes which keys a view shows.
    static final class Range<K> {
        // Is there a lower limit?
        final boolean hasLow;
        // The lower limit.
        final K low;
        // Is the lower limit itself included?
        final boolean lowInclusive;
        // Is there an upper limit?
        final boolean hasHigh;
        // The upper limit.
        final K high;
        // Is the upper limit included?
        final boolean highInclusive;
        // Should the view read from big to small?
        final boolean descending;

        // Build a range from all those settings.
        Range(boolean hasLow, K low, boolean lowInclusive,
                // The rest of the settings.
                boolean hasHigh, K high, boolean highInclusive, boolean descending) {
            // Store whether there is a low limit.
            this.hasLow = hasLow;
            // Store it.
            this.low = low;
            // Store whether it is included.
            this.lowInclusive = lowInclusive;
            // Store whether there is a high limit.
            this.hasHigh = hasHigh;
            // Store it.
            this.high = high;
            // Store whether it is included.
            this.highInclusive = highInclusive;
            // Store the direction.
            this.descending = descending;
        // End of the method Range.
        }

        // A range with no limits.
        static <K> Range<K> all() {
            // No low, no high, normal direction.
            return new Range<>(false, null, false, false, null, false, false);
        // End of the method all.
        }
    // End of the class Range.
    }

    // Each map says where its data is stored.
    abstract Store<K, V> store();

    // And which key range it shows.
    abstract Range<K> range();

    // And how to make a new view with another range.
    abstract NavigableMapView<K, V> view(Range<K> range);

    // Chooses what a loop hands out for a node; other classes may change it.
    Map.Entry<K, V> expose(Node<K, V> node) {
        // Here: the node itself.
        return node;
    // End of the method expose.
    }

    // Is a key below the view's lower limit?
    private boolean tooLow(Object key) {
        // Get the range.
        Range<K> r = range();
        // No lower limit?
        if (!r.hasLow) {
            // Then nothing is too low.
            return false;
        // End of the if block.
        }
        // Compare with the limit.
        int comparison = store().compare(key, r.low);
        // Too low if smaller, or equal when the limit is excluded.
        return comparison < 0 || (comparison == 0 && !r.lowInclusive);
    // End of the method tooLow.
    }

    // Is a key above the upper limit?
    private boolean tooHigh(Object key) {
        // Get the range.
        Range<K> r = range();
        // No upper limit?
        if (!r.hasHigh) {
            // Then nothing is too high.
            return false;
        // End of the if block.
        }
        // Compare.
        int comparison = store().compare(key, r.high);
        // Too high if bigger, or equal when excluded.
        return comparison > 0 || (comparison == 0 && !r.highInclusive);
    // End of the method tooHigh.
    }

    // Is a key inside the view?
    private boolean inRange(Object key) {
        // Yes if neither too low nor too high (! means not).
        return !tooLow(key) && !tooHigh(key);
    // End of the method inRange.
    }

    // The smallest pair inside the view.
    private Node<K, V> lowest() {
        // Get the range.
        Range<K> r = range();
        // Start at the lower limit if there is one, else at the very first.
        Node<K, V> node = r.hasLow ? store().ceiling(r.low, r.lowInclusive) : store().first();
        // Give null (nothing) if none, or if it is past the upper limit.
        return node == null || tooHigh(node.key) ? null : node;
    // End of the method lowest.
    }

    // The biggest pair inside the view.
    private Node<K, V> highest() {
        // Get the range.
        Range<K> r = range();
        // Start at the upper limit if there is one, else at the very last.
        Node<K, V> node = r.hasHigh ? store().floor(r.high, r.highInclusive) : store().last();
        // Give null if none, or below the lower limit.
        return node == null || tooLow(node.key) ? null : node;
    // End of the method highest.
    }

    // The nearest pair at or above a key, inside the view.
    private Node<K, V> atLeast(Object key, boolean inclusive) {
        // Key below the view?
        if (tooLow(key)) {
            // Then the lowest pair is the answer.
            return lowest();
        // End of the if block.
        }
        // Ask the store.
        Node<K, V> node = store().ceiling(key, inclusive);
        // Ignore it if it is past the upper limit.
        return node == null || tooHigh(node.key) ? null : node;
    // End of the method atLeast.
    }

    // The nearest pair at or below a key, inside the view.
    private Node<K, V> atMost(Object key, boolean inclusive) {
        // Key above the view?
        if (tooHigh(key)) {
            // Then the highest is the answer.
            return highest();
        // End of the if block.
        }
        // Ask the store.
        Node<K, V> node = store().floor(key, inclusive);
        // Ignore it if it is below the limit.
        return node == null || tooLow(node.key) ? null : node;
    // End of the method atMost.
    }

    // The first pair in the view's reading direction.
    private Node<K, V> head() {
        // Backwards views start at the highest.
        return range().descending ? highest() : lowest();
    // End of the method head.
    }

    // The last pair in the reading direction.
    private Node<K, V> tail() {
        // Backwards views end at the lowest.
        return range().descending ? lowest() : highest();
    // End of the method tail.
    }

    // The next pair in the reading direction.
    private Node<K, V> following(Node<K, V> node) {
        // Reading backwards?
        if (range().descending) {
            // The next one is the smaller neighbour.
            Node<K, V> next = store().before(node);
            // Stop at the lower limit.
            return next == null || tooLow(next.key) ? null : next;
        // End of the if block.
        }
        // Otherwise the bigger neighbour.
        Node<K, V> next = store().after(node);
        // Stop at the upper limit.
        return next == null || tooHigh(next.key) ? null : next;
    // End of the method following.
    }

    // Find a neighbour of a key; "greater" means later in this view's order.
    private Node<K, V> search(K key, boolean greater, boolean inclusive) {
        // A backwards view flips which way to look.
        return greater != range().descending ? atLeast(key, inclusive) : atMost(key, inclusive);
    // End of the method search.
    }

    // Make a frozen copy of a pair.
    private Map.Entry<K, V> snapshot(Node<K, V> node) {
        // Null stays null; otherwise a pair that cannot be changed.
        return node == null ? null : new AbstractMap.SimpleImmutableEntry<>(node.key, node.value);
    // End of the method snapshot.
    }

    // Helper: get a node's key safely.
    private static <K, V> K keyOf(Node<K, V> node) {
        // Null if there is no node.
        return node == null ? null : node.key;
    // End of the method keyOf.
    }

    // Find a key, but only inside the view.
    private Node<K, V> lookup(Object key) {
        // Outside the range counts as not found.
        return inRange(key) ? store().find(key) : null;
    // End of the method lookup.
    }

    // Replaces the parent's version.
    @Override
    // size tells how many pairs the view shows.
    public int size() {
        // Get the range.
        Range<K> r = range();
        // No limits?
        if (!r.hasLow && !r.hasHigh) {
            // The store already knows the count.
            return store().size();
        // End of the if block.
        }
        // Otherwise count one by one.
        int count = 0;
        // A loop: walk through the view.
        for (Node<K, V> node = head(); node != null; node = following(node)) {
            // Add one.
            count++;
        // End of the loop.
        }
        // Give the count.
        return count;
    // End of the method size.
    }

    // Replaces the parent's version.
    @Override
    // Is the view empty?
    public boolean isEmpty() {
        // Yes if there is no first pair.
        return head() == null;
    // End of the method isEmpty.
    }

    // Replaces the parent's version.
    @Override
    // Does the view have this key?
    public boolean containsKey(Object key) {
        // Yes if the lookup finds it.
        return lookup(key) != null;
    // End of the method containsKey.
    }

    // Replaces the parent's version.
    @Override
    // get reads the value for a key.
    public V get(Object key) {
        // Find the pair.
        Node<K, V> node = lookup(key);
        // Give its value, or null.
        return node == null ? null : node.value;
    // End of the method get.
    }

    // Replaces the parent's version.
    @Override
    // Get a value, with a fallback.
    public V getOrDefault(Object key, V defaultValue) {
        // Find the pair.
        Node<K, V> node = lookup(key);
        // Give the fallback if the key is missing.
        return node == null ? defaultValue : node.value;
    // End of the method getOrDefault.
    }

    // Replaces the parent's version.
    @Override
    // put adds or updates a pair.
    public V put(K key, V value) {
        // A key outside the view...
        if (!inRange(key)) {
            // ...raises an error.
            throw new IllegalArgumentException("Key outside range");
        // End of the if block.
        }
        // Let the store do it.
        return store().put(key, value);
    // End of the method put.
    }

    // Replaces the parent's version.
    @Override
    // remove deletes a key.
    public V remove(Object key) {
        // Outside the view?
        if (!inRange(key)) {
            // Nothing to do.
            return null;
        // End of the if block.
        }
        // Delete from the store.
        Node<K, V> node = store().delete(key);
        // Give the removed value, or null.
        return node == null ? null : node.value;
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // clear removes every pair in the view.
    public void clear() {
        // Get the range.
        Range<K> r = range();
        // No limits?
        if (!r.hasLow && !r.hasHigh) {
            // Empty the whole store.
            store().clear();
            // Done.
            return;
        // End of the if block.
        }
        // Start at the first pair.
        Node<K, V> node = head();
        // Go through the view.
        while (node != null) {
            // Remember this key.
            K key = node.key;
            // Find the next pair before deleting.
            Node<K, V> next = following(node);
            // Delete this one.
            store().delete(key);
            // Move on.
            node = next;
        // End of the loop.
        }
    // End of the method clear.
    }

    // Replaces the parent's version.
    @Override
    // The ordering rule of this view.
    public Comparator<? super K> comparator() {
        // Is it backwards?
        return range().descending
                // Then give the reversed rule, else the normal one.
                ? java.util.Collections.reverseOrder(store().ordering) : store().ordering;
    // End of the method comparator.
    }

    // Replaces the parent's version.
    @Override
    // The first key.
    public K firstKey() {
        // Find the first pair.
        Node<K, V> node = head();
        // Empty?
        if (node == null) {
            // Raise an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Give its key.
        return node.key;
    // End of the method firstKey.
    }

    // Replaces the parent's version.
    @Override
    // The last key.
    public K lastKey() {
        // Find the last pair.
        Node<K, V> node = tail();
        // Empty?
        if (node == null) {
            // Raise an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Give its key.
        return node.key;
    // End of the method lastKey.
    }

    // Replaces the parent's version.
    @Override
    // The first pair.
    public Map.Entry<K, V> firstEntry() {
        // A frozen copy, or null.
        return snapshot(head());
    // End of the method firstEntry.
    }

    // Replaces the parent's version.
    @Override
    // The last pair.
    public Map.Entry<K, V> lastEntry() {
        // A frozen copy, or null.
        return snapshot(tail());
    // End of the method lastEntry.
    }

    // Replaces the parent's version.
    @Override
    // Take out the first pair.
    public Map.Entry<K, V> pollFirstEntry() {
        // Use the helper.
        return poll(head());
    // End of the method pollFirstEntry.
    }

    // Replaces the parent's version.
    @Override
    // Take out the last pair.
    public Map.Entry<K, V> pollLastEntry() {
        // Use the helper.
        return poll(tail());
    // End of the method pollLastEntry.
    }

    // Helper: remove a node and give back a copy.
    private Map.Entry<K, V> poll(Node<K, V> node) {
        // Copy it first.
        Map.Entry<K, V> result = snapshot(node);
        // If there is a node...
        if (node != null) {
            // ...delete it.
            store().delete(node.key);
        // End of the if block.
        }
        // Give the copy.
        return result;
    // End of the method poll.
    }

    // Replaces the parent's version.
    @Override
    // The pair strictly before a key.
    public Map.Entry<K, V> lowerEntry(K key) {
        // Search backwards, not allowing equal.
        return snapshot(search(key, false, false));
    // End of the method lowerEntry.
    }

    // Replaces the parent's version.
    @Override
    // The key strictly before.
    public K lowerKey(K key) {
        // Same search, key only.
        return keyOf(search(key, false, false));
    // End of the method lowerKey.
    }

    // Replaces the parent's version.
    @Override
    // The pair before or equal.
    public Map.Entry<K, V> floorEntry(K key) {
        // Search backwards, equal allowed.
        return snapshot(search(key, false, true));
    // End of the method floorEntry.
    }

    // Replaces the parent's version.
    @Override
    // The key before or equal.
    public K floorKey(K key) {
        // Same search, key only.
        return keyOf(search(key, false, true));
    // End of the method floorKey.
    }

    // Replaces the parent's version.
    @Override
    // The pair after or equal.
    public Map.Entry<K, V> ceilingEntry(K key) {
        // Search forwards, equal allowed.
        return snapshot(search(key, true, true));
    // End of the method ceilingEntry.
    }

    // Replaces the parent's version.
    @Override
    // The key after or equal.
    public K ceilingKey(K key) {
        // Same search, key only.
        return keyOf(search(key, true, true));
    // End of the method ceilingKey.
    }

    // Replaces the parent's version.
    @Override
    // The pair strictly after.
    public Map.Entry<K, V> higherEntry(K key) {
        // Search forwards, not allowing equal.
        return snapshot(search(key, true, false));
    // End of the method higherEntry.
    }

    // Replaces the parent's version.
    @Override
    // The key strictly after.
    public K higherKey(K key) {
        // Same search, key only.
        return keyOf(search(key, true, false));
    // End of the method higherKey.
    }

    // Replaces the parent's version.
    @Override
    // The same map read backwards.
    public NavigableMapView<K, V> descendingMap() {
        // Get the range.
        Range<K> r = range();
        // Make a view with the same limits...
        return view(new Range<>(r.hasLow, r.low, r.lowInclusive,
                // ...but the direction flipped.
                r.hasHigh, r.high, r.highInclusive, !r.descending));
    // End of the method descendingMap.
    }

    // Replaces the parent's version.
    @Override
    // The set of keys.
    public Set<K> keySet() {
        // Use the navigable version.
        return navigableKeySet();
    // End of the method keySet.
    }

    // Replaces the parent's version.
    @Override
    // A key set that can also find neighbours.
    public NavigableSet<K> navigableKeySet() {
        // Wrap this map.
        return new NavigableKeySet<>(this);
    // End of the method navigableKeySet.
    }

    // Replaces the parent's version.
    @Override
    // The keys in reverse.
    public NavigableSet<K> descendingKeySet() {
        // Wrap the backwards map.
        return new NavigableKeySet<>(descendingMap());
    // End of the method descendingKeySet.
    }

    // Helper: check a new limit fits inside the current range.
    private void checkEndpoint(K key, boolean inclusive) {
        // Get the range.
        Range<K> r = range();
        // Will hold true or false.
        boolean valid;
        // Is the new end included?
        if (inclusive) {
            // Then the key must be inside.
            valid = inRange(key);
        // Otherwise it may also sit exactly on a limit:
        } else {
            // not below the low limit...
            valid = (!r.hasLow || store().compare(key, r.low) >= 0)
                    // ...and not above the high limit.
                    && (!r.hasHigh || store().compare(key, r.high) <= 0);
        // End of the else block.
        }
        // Invalid?
        if (!valid) {
            // Raise an error.
            throw new IllegalArgumentException("Key outside range");
        // End of the if block.
        }
    // End of the method checkEndpoint.
    }

    // Replaces the parent's version.
    @Override
    // A view of the keys between from and to.
    public NavigableMapView<K, V> subMap(K from, boolean fromInclusive, K to, boolean toInclusive) {
        // Get the range.
        Range<K> r = range();
        // Compare the two ends.
        int comparison = store().compare(from, to);
        // Are they the wrong way round for this direction?
        if (r.descending ? comparison < 0 : comparison > 0) {
            // Raise an error.
            throw new IllegalArgumentException("fromKey is after toKey");
        // End of the if block.
        }
        // Check the start.
        checkEndpoint(from, fromInclusive);
        // Check the end.
        checkEndpoint(to, toInclusive);
        // Make the view; a backwards one...
        return view(r.descending
                // ...uses to as the low limit and from as the high.
                ? new Range<>(true, to, toInclusive, true, from, fromInclusive, true)
                // A normal one uses from as low and to as high.
                : new Range<>(true, from, fromInclusive, true, to, toInclusive, false));
    // End of the method subMap.
    }

    // Replaces the parent's version.
    @Override
    // A view from the beginning up to a key.
    public NavigableMapView<K, V> headMap(K to, boolean inclusive) {
        // Get the range.
        Range<K> r = range();
        // Check the key can be compared.
        store().compare(to, to);
        // Check it is in range.
        checkEndpoint(to, inclusive);
        // Make the view; backwards...
        return view(r.descending
                // ...the key becomes the low limit.
                ? new Range<>(true, to, inclusive, r.hasHigh, r.high, r.highInclusive, true)
                // Normal: the key becomes the high limit.
                : new Range<>(r.hasLow, r.low, r.lowInclusive, true, to, inclusive, false));
    // End of the method headMap.
    }

    // Replaces the parent's version.
    @Override
    // A view from a key to the end.
    public NavigableMapView<K, V> tailMap(K from, boolean inclusive) {
        // Get the range.
        Range<K> r = range();
        // Check the key can be compared.
        store().compare(from, from);
        // Check it is in range.
        checkEndpoint(from, inclusive);
        // Make the view; backwards...
        return view(r.descending
                // ...the key becomes the high limit.
                ? new Range<>(r.hasLow, r.low, r.lowInclusive, true, from, inclusive, true)
                // Normal: the key becomes the low limit.
                : new Range<>(true, from, inclusive, r.hasHigh, r.high, r.highInclusive, false));
    // End of the method tailMap.
    }

    // Replaces the parent's version.
    @Override
    // The short form of subMap.
    public SortedMap<K, V> subMap(K from, K to) {
        // Include from, leave out to.
        return subMap(from, true, to, false);
    // End of the method subMap.
    }

    // Replaces the parent's version.
    @Override
    // The short form of headMap.
    public SortedMap<K, V> headMap(K to) {
        // Leave out the end key.
        return headMap(to, false);
    // End of the method headMap.
    }

    // Replaces the parent's version.
    @Override
    // The short form of tailMap.
    public SortedMap<K, V> tailMap(K from) {
        // Include the start key.
        return tailMap(from, true);
    // End of the method tailMap.
    }

    // Replaces the parent's version.
    @Override
    // The set of all pairs.
    public Set<Map.Entry<K, V>> entrySet() {
        // Make a set, written right here, that reads through to the map.
        return new AbstractSet<>() {
            // Replaces the set's version.
            @Override
            // How many pairs.
            public int size() {
                // Ask the map.
                return NavigableMapView.this.size();
            // End of the method size.
            }

            // Replaces the set's version.
            @Override
            // Is it empty?
            public boolean isEmpty() {
                // Ask the map.
                return NavigableMapView.this.isEmpty();
            // End of the method isEmpty.
            }

            // Replaces the set's version.
            @Override
            // Remove all.
            public void clear() {
                // Clear the map.
                NavigableMapView.this.clear();
            // End of the method clear.
            }

            // Replaces the set's version.
            @Override
            // Is this pair in the map?
            public boolean contains(Object value) {
                // It must be a pair with a key that is not null.
                if (!(value instanceof Map.Entry<?, ?> entry) || entry.getKey() == null) {
                    // Otherwise answer no.
                    return false;
                // End of the if block.
                }
                // Look up the key.
                Node<K, V> node = lookup(entry.getKey());
                // Yes if found and the values are equal.
                return node != null && Objects.equals(node.value, entry.getValue());
            // End of the method contains.
            }

            // Replaces the set's version.
            @Override
            // Remove a pair.
            public boolean remove(Object value) {
                // Not there?
                if (!contains(value)) {
                    // Answer false.
                    return false;
                // End of the if block.
                }
                // Delete by its key.
                store().delete(((Map.Entry<?, ?>) value).getKey());
                // Answer true.
                return true;
            // End of the method remove.
            }

            // Replaces the set's version.
            @Override
            // An iterator hands out pairs one at a time.
            public Iterator<Map.Entry<K, V>> iterator() {
                // Make one.
                return new EntryIterator();
            // End of the method iterator.
            }
        // End of this small class that was written in place.
        };
    // End of the method entrySet.
    }

    // The iterator that walks the view in order.
    private final class EntryIterator implements Iterator<Map.Entry<K, V>> {
        // The next pair to give.
        private Node<K, V> next = head();
        // The pair just given.
        private Node<K, V> last;
        // The change count when we started.
        private int expected = store().modCount();

        // Replaces the iterator's version.
        @Override
        // Is there another pair?
        public boolean hasNext() {
            // Yes if next is not null.
            return next != null;
        // End of the method hasNext.
        }

        // Replaces the iterator's version.
        @Override
        // Give the following pair.
        public Map.Entry<K, V> next() {
            // Did the map change behind our back?
            if (expected != store().modCount()) {
                // Raise an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Nothing left?
            if (next == null) {
                // Raise an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Remember this pair.
            last = next;
            // Move ahead.
            next = following(next);
            // Hand out the pair.
            return expose(last);
        // End of the method next.
        }

        // Replaces the iterator's version.
        @Override
        // Delete the pair just given.
        public void remove() {
            // Nothing to delete?
            if (last == null) {
                // Raise an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Changed elsewhere?
            if (expected != store().modCount()) {
                // Raise an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
            // Delete it.
            store().delete(last.key);
            // Forget it, so it cannot be deleted twice.
            last = null;
            // Accept our own change.
            expected = store().modCount();
        // End of the method remove.
        }
    // End of the class EntryIterator.
    }
// End of the class NavigableMapView.
}
