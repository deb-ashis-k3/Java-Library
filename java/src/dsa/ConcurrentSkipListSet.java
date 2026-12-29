// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NavigableSet from Java so we can use it here.
import java.util.NavigableSet;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made SortedSet from Java so we can use it here.
import java.util.SortedSet;

// A class (blueprint) for a sorted set with no repeats; "E" is a generic, a stand-in for whatever type you store.
public class ConcurrentSkipListSet<E> extends AbstractSet<E>
        // It promises to support nearest-value searches, copying, and saving to a file.
        implements NavigableSet<E>, Cloneable, Serializable {
    // A version number Java checks when loading a saved set.
    private static final long serialVersionUID = 1L;
    // A skip list has several "floors" of shortcuts; 32 is the most floors allowed.
    private static final int MAX_LEVEL = 32;

    // A Node is one box in the list: it holds a value and arrows to later boxes.
    private static final class Node<E> {
        // The value kept in this box; "final" means it never changes.
        private final E value;
        // An array (row of slots) of arrows: slot 0 is the next box, higher slots jump further.
        private final Node<E>[] next;

        // Tells Java not to warn us about the unusual type conversion below.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // The constructor (setup code) that builds a box with a value and a number of floors.
        private Node(E value, int level) {
            // Remember the value.
            this.value = value;
            // Make one empty arrow slot for each floor of this box.
            this.next = (Node<E>[]) new Node[level];
        // End of the method Node.
        }
    // End of the class Node.
    }

    // Store holds the actual list data, so different views of the set can share it.
    private static final class Store<E> {
        // A starting box with no value, standing before the first item on every floor.
        private final Node<E> head = new Node<>(null, MAX_LEVEL);
        // A random number maker, used like a coin flip to pick box heights.
        private final java.util.Random random = new java.util.Random();
        // How many floors are in use right now.
        private int currentLevel = 1;
        // How many items are stored; starts at 0.
        private int size;
    // End of the class Store.
    }

    // The shared list data; "transient" means Java's automatic saving skips it.
    private transient Store<E> store;
    // The rule for comparing two values; empty (null) means use their natural order.
    private transient Comparator<? super E> ordering;
    // Does this view have a smallest allowed value?
    private boolean hasLowerBound;
    // That smallest allowed value.
    private transient E lowerBound;
    // May the smallest allowed value itself be included?
    private boolean lowerInclusive;
    // Does this view have a largest allowed value?
    private boolean hasUpperBound;
    // That largest allowed value.
    private transient E upperBound;
    // May the largest allowed value itself be included?
    private boolean upperInclusive;
    // Is this view showing items from largest to smallest?
    private boolean descending;

    // Create an empty set that uses the values' natural order.
    public ConcurrentSkipListSet() {
        // Reuse the other constructor, passing no comparison rule.
        this((Comparator<? super E>) null);
    // End of the method ConcurrentSkipListSet.
    }

    // Create an empty set that sorts with your own comparison rule.
    public ConcurrentSkipListSet(Comparator<? super E> comparator) {
        // Make fresh, empty list data.
        store = new Store<>();
        // Remember the comparison rule.
        ordering = comparator;
    // End of the method ConcurrentSkipListSet.
    }

    // Create a set filled from any group of items.
    public ConcurrentSkipListSet(Collection<? extends E> collection) {
        // First make an empty set.
        this();
        // Loop (repeat) over every item in the group.
        for (E value : collection) {
            // Add it; repeats are ignored.
            addInternal(value);
        // End of the loop.
        }
    // End of the method ConcurrentSkipListSet.
    }

    // Create a set copied from another sorted set.
    public ConcurrentSkipListSet(SortedSet<E> sortedSet) {
        // Start empty, using the same ordering rule as the other set.
        this(sortedSet.comparator());
        // Go through its items one by one.
        for (E value : sortedSet) {
            // Add each item.
            addInternal(value);
        // End of the loop.
        }
    // End of the method ConcurrentSkipListSet.
    }

    // A private constructor used to make a "view": another window onto the same data.
    private ConcurrentSkipListSet(Store<E> store, Comparator<? super E> ordering,
            // It takes the shared data, the rule and the lower limit,
            boolean hasLowerBound, E lowerBound, boolean lowerInclusive,
            // plus the upper limit and the direction.
            boolean hasUpperBound, E upperBound, boolean upperInclusive, boolean descending) {
        // Point at the same data, so changes show up in both.
        this.store = store;
        // Copy the comparison rule.
        this.ordering = ordering;
        // Record whether there is a lower limit.
        this.hasLowerBound = hasLowerBound;
        // Record the lower limit.
        this.lowerBound = lowerBound;
        // Record whether the lower limit is included.
        this.lowerInclusive = lowerInclusive;
        // Record whether there is an upper limit.
        this.hasUpperBound = hasUpperBound;
        // Record the upper limit.
        this.upperBound = upperBound;
        // Record whether the upper limit is included.
        this.upperInclusive = upperInclusive;
        // Record the direction.
        this.descending = descending;
    // End of the method ConcurrentSkipListSet.
    }

    // "@Override" means this replaces a method we inherited.
    @Override
    // Return the ordering rule; "synchronized" lets only one thread (worker) use this set object at a time.
    public synchronized Comparator<? super E> comparator() {
        // If the view goes in normal order...
        if (!descending) {
            // ...give back the original rule.
            return ordering;
        // End of the if; we reach the next line only for reversed views.
        }
        // Otherwise give a rule that swaps the two values, which reverses the order.
        return (first, second) -> compareBase(second, first);
    // End of the method comparator.
    }

    // Replaces the inherited method.
    @Override
    // Count the items in this view.
    public synchronized int size() {
        // Careful: it copies every item into a list just to count, so big sets are slow.
        return snapshotValues(false).size();
    // End of the method size.
    }

    // Replaces the inherited method.
    @Override
    // Check whether a value is in the set.
    public synchronized boolean contains(Object value) {
        // "null" means nothing at all.
        if (value == null) {
            // The set never holds nothing, so answer no.
            return false;
        // End of the if block.
        }
        // "try" runs code that might fail, so we can handle the error.
        try {
            // Hide the warning about the type conversion.
            @SuppressWarnings("unchecked")
            // Treat the value as this set's type.
            E element = (E) value;
            // If it falls outside this view's limits...
            if (!inRange(element)) {
                // ...it is not here.
                return false;
            // End of the if block.
            }
            // Search the list; a non-empty result means it was found.
            return find(element, null) != null;
        // If the value was the wrong type to compare...
        } catch (ClassCastException | NullPointerException exception) {
            // ...simply answer no.
            return false;
        // End of the part that handles an error.
        }
    // End of the method contains.
    }

    // Replaces the inherited method.
    @Override
    // Add a value; returns true if it was new.
    public synchronized boolean add(E value) {
        // Hand the work to the helper below.
        return addInternal(value);
    // End of the method add.
    }

    // The helper that really inserts a value.
    private boolean addInternal(E value) {
        // Refuse "null" by throwing an error.
        Objects.requireNonNull(value, "Null elements are not supported");
        // Compare the value with itself, to fail early if it cannot be compared.
        compareBase(value, value);
        // Make sure it fits within this view's limits.
        ensureInRange(value);
        // Hide the type conversion warning.
        @SuppressWarnings({"unchecked", "rawtypes"})
        // An array to remember, on each floor, the box just before the new spot.
        Node<E>[] update = (Node<E>[]) new Node[MAX_LEVEL];
        // Search for the spot, filling that array on the way.
        Node<E> candidate = find(value, update);
        // If the box found already holds an equal value...
        if (candidate != null && compareBase(candidate.value, value) == 0) {
            // ...add nothing and answer false, because sets have no repeats.
            return false;
        // End of the if block.
        }
        // Flip coins to decide how tall the new box is.
        int level = randomLevel();
        // If it is taller than every floor in use...
        if (level > store.currentLevel) {
            // ...then for each brand new floor...
            for (int i = store.currentLevel; i < level; i++) {
                // ...the box before it is the starting box.
                update[i] = store.head;
            // End of the loop.
            }
            // Remember the new tallest floor.
            store.currentLevel = level;
        // End of the if block.
        }
        // Build the new box.
        Node<E> added = new Node<>(value, level);
        // For each floor of the new box...
        for (int i = 0; i < level; i++) {
            // ...point the new box at whatever came next,
            added.next[i] = update[i].next[i];
            // ...and point the previous box at the new box.
            update[i].next[i] = added;
        // End of the loop.
        }
        // Count one more item.
        store.size++;
        // Report success.
        return true;
    // End of the method addInternal.
    }

    // Replaces the inherited method.
    @Override
    // Remove a value; returns true if something was removed.
    public synchronized boolean remove(Object value) {
        // If asked to remove nothing...
        if (value == null) {
            // ...there is nothing to do.
            return false;
        // End of the if block.
        }
        // Try it, ready to catch type errors.
        try {
            // Hide the type conversion warning.
            @SuppressWarnings("unchecked")
            // Treat the value as this set's type.
            E element = (E) value;
            // If it is outside this view's limits...
            if (!inRange(element)) {
                // ...leave the data alone.
                return false;
            // End of the if block.
            }
            // Hide the type conversion warning.
            @SuppressWarnings({"unchecked", "rawtypes"})
            // Room to remember the box before the target on each floor.
            Node<E>[] update = (Node<E>[]) new Node[MAX_LEVEL];
            // Search for the value.
            Node<E> candidate = find(element, update);
            // If nothing equal was found...
            if (candidate == null || compareBase(candidate.value, element) != 0) {
                // ...answer false.
                return false;
            // End of the if block.
            }
            // Go through every floor in use.
            for (int i = 0; i < store.currentLevel; i++) {
                // If the previous box points to the target on this floor...
                if (update[i].next[i] == candidate) {
                    // ...skip over it, which unhooks it.
                    update[i].next[i] = candidate.next[i];
                // End of the if block.
                }
            // End of the loop.
            }
            // While the top floor is now empty (but keep at least one floor)...
            while (store.currentLevel > 1 && store.head.next[store.currentLevel - 1] == null) {
                // ...drop that floor.
                store.currentLevel--;
            // End of the loop.
            }
            // Count one item fewer.
            store.size--;
            // Report success.
            return true;
        // If the value could not be compared...
        } catch (ClassCastException | NullPointerException exception) {
            // ...answer false.
            return false;
        // End of the part that handles an error.
        }
    // End of the method remove.
    }

    // Replaces the inherited method.
    @Override
    // Remove everything visible in this view.
    public synchronized void clear() {
        // If the data is already empty...
        if (store.size == 0) {
            // ...stop early.
            return;
        // End of the if block.
        }
        // If this view has no limits (it shows everything)...
        if (!hasLowerBound && !hasUpperBound) {
            // ...go through every floor...
            for (int i = 0; i < MAX_LEVEL; i++) {
                // ...and cut the starting box's arrow, dropping all boxes at once.
                store.head.next[i] = null;
            // End of the loop.
            }
            // Back to one floor.
            store.currentLevel = 1;
            // Zero items now.
            store.size = 0;
            // Finished.
            return;
        // End of the if block.
        }
        // Otherwise go through a copy of just the items in range...
        for (E value : snapshotValues(false)) {
            // ...and remove them one at a time.
            remove(value);
        // End of the loop.
        }
    // End of the method clear.
    }

    // Replaces the inherited method.
    @Override
    // Give an iterator: a helper that hands out items one at a time.
    public synchronized Iterator<E> iterator() {
        // It walks over a copy taken now, so later additions are not seen.
        return new SkipIterator(snapshotValues(descending));
    // End of the method iterator.
    }

    // Replaces the inherited method.
    @Override
    // Give an iterator that goes the opposite way.
    public synchronized Iterator<E> descendingIterator() {
        // Copy the items in the flipped direction.
        return new SkipIterator(snapshotValues(!descending));
    // End of the method descendingIterator.
    }

    // Replaces the inherited method.
    @Override
    // Give a view of the same set in reverse order.
    public synchronized NavigableSet<E> descendingSet() {
        // Same data and limits...
        return new ConcurrentSkipListSet<>(store, ordering, hasLowerBound, lowerBound, lowerInclusive,
                // ...with the direction flipped.
                hasUpperBound, upperBound, upperInclusive, !descending);
    // End of the method descendingSet.
    }

    // Replaces the inherited method.
    @Override
    // Another name for the reverse view.
    public synchronized NavigableSet<E> reversed() {
        // Reuse the method above.
        return descendingSet();
    // End of the method reversed.
    }

    // Replaces the inherited method.
    @Override
    // Get the first item in this view's order.
    public synchronized E first() {
        // Make an iterator.
        Iterator<E> iterator = iterator();
        // If there are no items...
        if (!iterator.hasNext()) {
            // ...throw an error saying there is no such item.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Return the first one.
        return iterator.next();
    // End of the method first.
    }

    // Replaces the inherited method.
    @Override
    // Get the last item in this view's order.
    public synchronized E last() {
        // Iterate from the other end.
        Iterator<E> iterator = descendingIterator();
        // If there are no items...
        if (!iterator.hasNext()) {
            // ...throw an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Return the first one seen from the end.
        return iterator.next();
    // End of the method last.
    }

    // Replaces the inherited method.
    @Override
    // Find the nearest item strictly before the value.
    public synchronized E lower(E value) {
        // -1 is the helper's code for "lower".
        return relative(value, -1);
    // End of the method lower.
    }

    // Replaces the inherited method.
    @Override
    // Find the item equal to the value, or the nearest before it.
    public synchronized E floor(E value) {
        // 0 is the code for "floor".
        return relative(value, 0);
    // End of the method floor.
    }

    // Replaces the inherited method.
    @Override
    // Find the item equal to the value, or the nearest after it.
    public synchronized E ceiling(E value) {
        // 1 is the code for "ceiling".
        return relative(value, 1);
    // End of the method ceiling.
    }

    // Replaces the inherited method.
    @Override
    // Find the nearest item strictly after the value.
    public synchronized E higher(E value) {
        // 2 is the code for "higher".
        return relative(value, 2);
    // End of the method higher.
    }

    // Replaces the inherited method.
    @Override
    // Take out and return the first item.
    public synchronized E pollFirst() {
        // Make an iterator.
        Iterator<E> iterator = iterator();
        // If the set is empty...
        if (!iterator.hasNext()) {
            // ...return nothing (null).
            return null;
        // End of the if block.
        }
        // Grab the first item.
        E value = iterator.next();
        // Remove it from the set.
        remove(value);
        // Hand it back.
        return value;
    // End of the method pollFirst.
    }

    // Replaces the inherited method.
    @Override
    // Take out and return the last item.
    public synchronized E pollLast() {
        // Iterate from the end.
        Iterator<E> iterator = descendingIterator();
        // If empty...
        if (!iterator.hasNext()) {
            // ...return nothing.
            return null;
        // End of the if block.
        }
        // Grab the last item.
        E value = iterator.next();
        // Remove it.
        remove(value);
        // Hand it back.
        return value;
    // End of the method pollLast.
    }

    // Replaces the inherited method.
    @Override
    // Give a view of only the items between "from" and "to".
    public synchronized NavigableSet<E> subSet(E from, boolean fromInclusive, E to, boolean toInclusive) {
        // If "from" comes after "to" in this view's order...
        if (compareView(from, to) > 0) {
            // ...that makes no sense, so throw an error.
            throw new IllegalArgumentException("fromElement is greater than toElement");
        // End of the if block.
        }
        // The smaller end: in a reversed view it is "to".
        E low = descending ? to : from;
        // The larger end.
        E high = descending ? from : to;
        // Is the smaller end included? The "? :" picks one of two choices.
        boolean lowInclusive = descending ? toInclusive : fromInclusive;
        // Is the larger end included?
        boolean highInclusive = descending ? fromInclusive : toInclusive;
        // Check the smaller end fits inside the current limits.
        ensureEndpointAllowed(low, lowInclusive);
        // Check the larger end too.
        ensureEndpointAllowed(high, highInclusive);
        // Return a new view on the same data...
        return new ConcurrentSkipListSet<>(store, ordering, true, low, lowInclusive,
                // ...with both limits set.
                true, high, highInclusive, descending);
    // End of the method subSet.
    }

    // Replaces the inherited method.
    @Override
    // Give a view of the items that come before "to".
    public synchronized NavigableSet<E> headSet(E to, boolean inclusive) {
        // Check "to" is allowed.
        ensureEndpointAllowed(to, inclusive);
        // If this view is reversed...
        if (descending) {
            // ..."before" means bigger values, so "to" becomes the lower limit,
            return new ConcurrentSkipListSet<>(store, ordering, true, to, inclusive,
                    // keeping the old upper limit.
                    hasUpperBound, upperBound, upperInclusive, true);
        // End of the if block.
        }
        // Otherwise keep the old lower limit...
        return new ConcurrentSkipListSet<>(store, ordering, hasLowerBound, lowerBound, lowerInclusive,
                // ...and make "to" the upper limit.
                true, to, inclusive, false);
    // End of the method headSet.
    }

    // Replaces the inherited method.
    @Override
    // Give a view of the items from "from" onwards.
    public synchronized NavigableSet<E> tailSet(E from, boolean inclusive) {
        // Check "from" is allowed.
        ensureEndpointAllowed(from, inclusive);
        // If this view is reversed...
        if (descending) {
            // ...keep the old lower limit,
            return new ConcurrentSkipListSet<>(store, ordering, hasLowerBound, lowerBound, lowerInclusive,
                    // and make "from" the upper limit.
                    true, from, inclusive, true);
        // End of the if block.
        }
        // Otherwise "from" is the lower limit...
        return new ConcurrentSkipListSet<>(store, ordering, true, from, inclusive,
                // ...and keep the old upper limit.
                hasUpperBound, upperBound, upperInclusive, false);
    // End of the method tailSet.
    }

    // Replaces the inherited method.
    @Override
    // Short form of subSet.
    public synchronized SortedSet<E> subSet(E from, E to) {
        // Include the start but not the end.
        return subSet(from, true, to, false);
    // End of the method subSet.
    }

    // Replaces the inherited method.
    @Override
    // Short form of headSet.
    public synchronized SortedSet<E> headSet(E to) {
        // The end item is not included.
        return headSet(to, false);
    // End of the method headSet.
    }

    // Replaces the inherited method.
    @Override
    // Short form of tailSet.
    public synchronized SortedSet<E> tailSet(E from) {
        // The start item is included.
        return tailSet(from, true);
    // End of the method tailSet.
    }

    // Replaces the inherited method.
    @Override
    // Make a separate copy of this set.
    public synchronized Object clone() {
        // Careful: the copy gets the original ordering only, so copying a reversed view gives a normal-order set.
        ConcurrentSkipListSet<E> copy = new ConcurrentSkipListSet<>(ordering);
        // Go through the items...
        for (E value : this) {
            // ...adding each to the copy.
            copy.add(value);
        // End of the loop.
        }
        // Return the copy.
        return copy;
    // End of the method clone.
    }

    // Search helper: finds the first box whose value is not smaller than the one wanted.
    private Node<E> find(E value, Node<E>[] update) {
        // Start at the starting box.
        Node<E> current = store.head;
        // Work from the top floor down to the bottom.
        for (int level = store.currentLevel - 1; level >= 0; level--) {
            // Move right while the next box holds a smaller value.
            while (current.next[level] != null && compareBase(current.next[level].value, value) < 0) {
                // Step forward.
                current = current.next[level];
            // End of the loop.
            }
            // If the caller wants to know the path...
            if (update != null) {
                // ...remember where we stopped on this floor.
                update[level] = current;
            // End of the if block.
            }
        // End of the loop.
        }
        // The next box on the bottom floor is the match or the next bigger value (or nothing).
        return current.next[0];
    // End of the method find.
    }

    // Pick a random height for a new box.
    private int randomLevel() {
        // Every box has at least one floor.
        int level = 1;
        // Keep flipping a coin while it says yes, up to the limit.
        while (level < MAX_LEVEL && store.random.nextBoolean()) {
            // Add a floor.
            level++;
        // End of the loop.
        }
        // Return the height.
        return level;
    // End of the method randomLevel.
    }

    // Shared helper for lower, floor, ceiling and higher.
    private E relative(E value, int relation) {
        // Best answer found so far.
        E candidate = null;
        // Have we found one yet?
        boolean found = false;
        // Walk through a copy of the items in this view's order.
        for (E current : snapshotValues(descending)) {
            // Negative means before the value, 0 equal, positive after.
            int comparison = compareView(current, value);
            // For "lower"...
            if (relation == -1) {
                // ...if this item comes before the value,
                if (comparison < 0) {
                    // remember it,
                    candidate = current;
                    // and note that we found one.
                    found = true;
                // Otherwise...
                } else {
                    // Otherwise we have gone too far, so stop looping.
                    break;
                // End of the else block.
                }
            // For "floor"...
            } else if (relation == 0) {
                // ...items before or equal to the value count,
                if (comparison <= 0) {
                    // so remember this one,
                    candidate = current;
                    // and note that we found one.
                    found = true;
                // Otherwise...
                } else {
                    // Stop once we pass the value.
                    break;
                // End of the else block.
                }
            // For "ceiling"...
            } else if (relation == 1) {
                // ...the first item equal or after the value...
                if (comparison >= 0) {
                    // ...is the answer.
                    return current;
                // End of the if block.
                }
            // Otherwise ("higher"), the first item strictly after the value...
            } else if (comparison > 0) {
                // ...is the answer.
                return current;
            // End of the else-if block.
            }
        // End of the loop.
        }
        // Give the remembered item, or nothing if none matched.
        return found ? candidate : null;
    // End of the method relative.
    }

    // Make an ArrayList (a growable list) copy of the items in range.
    private java.util.ArrayList<E> snapshotValues(boolean reverse) {
        // Start with an empty list.
        java.util.ArrayList<E> values = new java.util.ArrayList<>();
        // Walk the bottom floor, which links every item in sorted order.
        for (Node<E> node = store.head.next[0]; node != null; node = node.next[0]) {
            // If the item is inside the limits...
            if (inRange(node.value)) {
                // ...add it to the list.
                values.add(node.value);
            // End of the if block.
            }
        // End of the loop.
        }
        // If the reverse order was asked for...
        if (reverse) {
            // ...flip the list.
            java.util.Collections.reverse(values);
        // End of the if block.
        }
        // Return the copy.
        return values;
    // End of the method snapshotValues.
    }

    // Compare two values in the normal (not reversed) order.
    private int compareBase(E first, E second) {
        // If a custom rule was given...
        if (ordering != null) {
            // ...use it.
            return ordering.compare(first, second);
        // End of the if block.
        }
        // Hide the type conversion warning.
        @SuppressWarnings("unchecked")
        // Otherwise treat the first value as one that can compare itself.
        Comparable<? super E> comparable = (Comparable<? super E>) first;
        // Ask it to compare with the second.
        return comparable.compareTo(second);
    // End of the method compareBase.
    }

    // Compare in the order this view shows.
    private int compareView(E first, E second) {
        // For a reversed view, swap the two values.
        return descending ? compareBase(second, first) : compareBase(first, second);
    // End of the method compareView.
    }

    // Is the value inside this view's limits?
    private boolean inRange(E value) {
        // If there is a lower limit...
        if (hasLowerBound) {
            // ...compare with it.
            int comparison = compareBase(value, lowerBound);
            // Too small, or equal when the limit is excluded...
            if (comparison < 0 || (comparison == 0 && !lowerInclusive)) {
                // ...means outside.
                return false;
            // End of the if block.
            }
        // End of the if block.
        }
        // If there is an upper limit...
        if (hasUpperBound) {
            // ...compare with it.
            int comparison = compareBase(value, upperBound);
            // Too big, or equal when excluded...
            if (comparison > 0 || (comparison == 0 && !upperInclusive)) {
                // ...means outside.
                return false;
            // End of the if block.
            }
        // End of the if block.
        }
        // It passed both checks.
        return true;
    // End of the method inRange.
    }

    // Guard used before adding.
    private void ensureInRange(E value) {
        // If the value is outside the limits...
        if (!inRange(value)) {
            // ...throw an error.
            throw new IllegalArgumentException("Element is outside this set's range");
        // End of the if block.
        }
    // End of the method ensureInRange.
    }

    // Check that a new view's edge does not stretch past the current limits.
    private void ensureEndpointAllowed(E value, boolean inclusive) {
        // If there is a lower limit...
        if (hasLowerBound) {
            // ...compare with it.
            int comparison = compareBase(value, lowerBound);
            // Below it, or including an excluded edge...
            if (comparison < 0 || (comparison == 0 && inclusive && !lowerInclusive)) {
                // ...is an error.
                throw new IllegalArgumentException("Endpoint is below this set's range");
            // End of the if block.
            }
        // End of the if block.
        }
        // If there is an upper limit...
        if (hasUpperBound) {
            // ...compare with it.
            int comparison = compareBase(value, upperBound);
            // Above it, or including an excluded edge...
            if (comparison > 0 || (comparison == 0 && inclusive && !upperInclusive)) {
                // ...is an error.
                throw new IllegalArgumentException("Endpoint is above this set's range");
            // End of the if block.
            }
        // End of the if block.
        }
    // End of the method ensureEndpointAllowed.
    }

    // Our own iterator class for this set.
    private final class SkipIterator implements Iterator<E> {
        // The copied list it walks over.
        private final java.util.ArrayList<E> snapshot;
        // The position of the next item.
        private int cursor;
        // The item given out most recently.
        private E lastReturned;
        // Is it okay to call remove now?
        private boolean removable;

        // Set up the iterator with a copy.
        private SkipIterator(java.util.ArrayList<E> snapshot) {
            // Keep that copy.
            this.snapshot = snapshot;
        // End of the method SkipIterator.
        }

        // Replaces the inherited method.
        @Override
        // Are there more items?
        public boolean hasNext() {
            // Yes, if the position is still inside the list.
            return cursor < snapshot.size();
        // End of the method hasNext.
        }

        // Replaces the inherited method.
        @Override
        // Give the next item.
        public E next() {
            // If none are left...
            if (!hasNext()) {
                // ...throw an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Removing is now allowed.
            removable = true;
            // Take the item, then move the position forward by one.
            lastReturned = snapshot.get(cursor++);
            // Return it.
            return lastReturned;
        // End of the method next.
        }

        // Replaces the inherited method.
        @Override
        // Remove the item just given out.
        public void remove() {
            // If there is nothing to remove...
            if (!removable) {
                // ...throw an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Remove it from the real set.
            ConcurrentSkipListSet.this.remove(lastReturned);
            // Block removing the same item twice.
            removable = false;
        // End of the method remove.
        }
    // End of the class SkipIterator.
    }

    // Special method Java calls when saving (serializing) the set; "throws" lists errors it may raise.
    private void writeObject(java.io.ObjectOutputStream output) throws java.io.IOException {
        // Save the ordinary fields.
        output.defaultWriteObject();
        // Save the comparison rule.
        output.writeObject(ordering);
        // If there is a lower limit...
        if (hasLowerBound) {
            // ...save it.
            output.writeObject(lowerBound);
        // End of the if block.
        }
        // If there is an upper limit...
        if (hasUpperBound) {
            // ...save it.
            output.writeObject(upperBound);
        // End of the if block.
        }
        // Copy the visible items.
        java.util.ArrayList<E> values = snapshotValues(false);
        // Save how many there are.
        output.writeInt(values.size());
        // Then for each one...
        for (E value : values) {
            // ...save it.
            output.writeObject(value);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Special method Java calls when loading a saved set.
    private void readObject(java.io.ObjectInputStream input)
            // It may fail with a reading error or a missing class.
            throws java.io.IOException, ClassNotFoundException {
        // Load the ordinary fields.
        input.defaultReadObject();
        // Hide the type conversion warning.
        @SuppressWarnings("unchecked")
        // Read back the comparison rule.
        Comparator<? super E> restoredOrdering = (Comparator<? super E>) input.readObject();
        // Put it in place.
        ordering = restoredOrdering;
        // If there was a lower limit...
        if (hasLowerBound) {
            // Hide the warning.
            @SuppressWarnings("unchecked")
            // ...read it,
            E restoredLowerBound = (E) input.readObject();
            // and restore it.
            lowerBound = restoredLowerBound;
        // End of the if block.
        }
        // If there was an upper limit...
        if (hasUpperBound) {
            // Hide the warning.
            @SuppressWarnings("unchecked")
            // ...read it,
            E restoredUpperBound = (E) input.readObject();
            // and restore it.
            upperBound = restoredUpperBound;
        // End of the if block.
        }
        // Make fresh, empty list data.
        store = new Store<>();
        // Read how many items were saved.
        int count = input.readInt();
        // A negative count means the saved data is broken...
        if (count < 0) {
            // ...so throw an error.
            throw new java.io.InvalidObjectException("Negative size: " + count);
        // End of the if block.
        }
        // For each saved item...
        for (int i = 0; i < count; i++) {
            // Hide the warning.
            @SuppressWarnings("unchecked")
            // ...read it,
            E value = (E) input.readObject();
            // and add it back.
            addInternal(value);
        // End of the loop.
        }
    // End of the method readObject.
    }
// End of the class ConcurrentSkipListSet.
}
