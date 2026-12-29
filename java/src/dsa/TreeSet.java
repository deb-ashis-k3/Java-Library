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
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NavigableSet from Java so we can use it here.
import java.util.NavigableSet;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made SortedSet from Java so we can use it here.
import java.util.SortedSet;

// Make our own TreeSet: a set (no repeats) that keeps items sorted. E is a generic, a stand-in for any item type.
public class TreeSet<E> extends AbstractSet<E>
        // It promises to act like a navigable (searchable by order) set that can be copied and saved.
        implements NavigableSet<E>, Cloneable, Serializable {
    // A version number Java checks when loading a saved set.
    private static final long serialVersionUID = 1L;

    // A Node is one box in a tree (items linked like branches of a family tree).
    private static final class Node<E> {
        // The item kept in this box.
        private E value;
        // Link to the child box holding smaller items.
        private Node<E> left;
        // Link to the child box holding bigger items.
        private Node<E> right;
        // How tall the branch starting here is; a new box has height 1.
        private int height = 1;

        // Builds a new box around the given item.
        private Node(E value) {
            // Put the item into the box.
            this.value = value;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // Store holds the real data, so several views of the set can share it.
    private static final class Store<E> {
        // The top box of the tree (empty tree means no box).
        private Node<E> root;
        // A running count of items added minus removed.
        private int size;
        // Counts changes, so a loop can notice the set changed under it.
        private int modCount;
    // End of the class Store.
    }

    // The shared data; transient means Java does not save it automatically.
    private transient Store<E> store;
    // The rule that decides which item comes first (null means the items' natural order).
    private transient Comparator<? super E> ordering;
    // Does this view have a smallest allowed value?
    private final boolean hasLowerBound;
    // That smallest allowed value.
    private transient E lowerBound;
    // Is the smallest value itself allowed?
    private final boolean lowerInclusive;
    // Does this view have a biggest allowed value?
    private final boolean hasUpperBound;
    // That biggest allowed value.
    private transient E upperBound;
    // Is the biggest value itself allowed?
    private final boolean upperInclusive;
    // Does this view show items from big to small?
    private final boolean descending;

    // Makes an empty set that uses natural order.
    public TreeSet() {
        // Call the next constructor (builder) with no special ordering rule.
        this((Comparator<? super E>) null);
    // End of the method TreeSet.
    }

    // Makes an empty set with your own ordering rule.
    public TreeSet(Comparator<? super E> comparator) {
        // Start with a fresh store, no limits, and normal (not reversed) direction.
        this(new Store<>(), comparator, false, null, false, false, null, false, false);
    // End of the method TreeSet.
    }

    // Makes a set filled from any group of items.
    public TreeSet(Collection<? extends E> collection) {
        // First build an empty set.
        this();
        // Loop (repeat) over every given item.
        for (E value : collection) {
            // Add it; repeats are ignored.
            addInternal(value);
        // End of the loop.
        }
    // End of the method TreeSet.
    }

    // Makes a set from an already sorted set.
    public TreeSet(SortedSet<E> sortedSet) {
        // Start empty using the same ordering rule as that set.
        this(sortedSet.comparator());
        // Go through each item of the sorted set.
        for (E value : sortedSet) {
            // Add it to our tree.
            addInternal(value);
        // End of the loop.
        }
    // End of the method TreeSet.
    }

    // Private builder used to make views (windows) onto the same data.
    private TreeSet(Store<E> store, Comparator<? super E> ordering,
            // The lower limit settings,
            boolean hasLowerBound, E lowerBound, boolean lowerInclusive,
            // the upper limit settings and the direction.
            boolean hasUpperBound, E upperBound, boolean upperInclusive, boolean descending) {
        // Remember the shared data.
        this.store = store;
        // Remember the ordering rule.
        this.ordering = ordering;
        // Remember if there is a lower limit.
        this.hasLowerBound = hasLowerBound;
        // Remember the lower limit value.
        this.lowerBound = lowerBound;
        // Remember if the lower limit is included.
        this.lowerInclusive = lowerInclusive;
        // Remember if there is an upper limit.
        this.hasUpperBound = hasUpperBound;
        // Remember the upper limit value.
        this.upperBound = upperBound;
        // Remember if the upper limit is included.
        this.upperInclusive = upperInclusive;
        // Remember the direction.
        this.descending = descending;
    // End of the method TreeSet.
    }

    // This replaces a method promised by the interfaces above.
    @Override
    // Tells which ordering rule this view uses.
    public Comparator<? super E> comparator() {
        // If the view is not reversed...
        if (!descending) {
            // give back the normal rule.
            return ordering;
        // End of the if block.
        }
        // Otherwise give a rule that swaps the two items, which reverses the order.
        return (first, second) -> compareBase(second, first);
    // End of the method comparator.
    }

    // This replaces a method promised above.
    @Override
    // Returns how many items this view holds.
    public int size() {
        // Start counting at zero.
        int count = 0;
        // Walk through every visible item (this gets slower as the set grows).
        for (Iterator<E> iterator = iterator(); iterator.hasNext();) {
            // Move past one item.
            iterator.next();
            // Count it.
            count++;
        // End of the loop.
        }
        // Give back the count.
        return count;
    // End of the method size.
    }

    // This replaces a method promised above.
    @Override
    // Checks whether an item is in the set.
    public boolean contains(Object value) {
        // A null (nothing) with natural order cannot be compared...
        if (value == null && ordering == null) {
            // so answer no.
            return false;
        // End of the if block.
        }
        // Try, because the item might be the wrong type.
        try {
            // Tell Java not to warn about the type change on the next line.
            @SuppressWarnings("unchecked")
            // Treat the given object as our item type.
            E element = (E) value;
            // If it falls outside this view's limits...
            if (!inRange(element)) {
                // it is not in this view.
                return false;
            // End of the if block.
            }
            // Search the tree; finding a box means yes.
            return findNode(element) != null;
        // If the item cannot be compared with ours...
        } catch (ClassCastException | NullPointerException exception) {
            // it is not in the set.
            return false;
        // End of the part that handles an error.
        }
    // End of the method contains.
    }

    // This replaces a method promised above.
    @Override
    // Adds an item to the set.
    public boolean add(E value) {
        // Let the helper do the work and report if it was new.
        return addInternal(value);
    // End of the method add.
    }

    // Helper that really adds an item.
    private boolean addInternal(E value) {
        // Stop with an error if the item is outside this view's limits.
        ensureInRange(value);
        // A one-slot array (row of boxes) so the helper can tell us if it added.
        boolean[] added = { false };
        // Put the item into the tree and keep the possibly new top box.
        store.root = insert(store.root, value, added);
        // If something new was added...
        if (added[0]) {
            // count one more item,
            store.size++;
            // and note that the set changed.
            store.modCount++;
        // End of the if block.
        }
        // Return true only if the item was new.
        return added[0];
    // End of the method addInternal.
    }

    // This replaces a method promised above.
    @Override
    // Removes an item from the set.
    public boolean remove(Object value) {
        // A null with natural order cannot be in the set...
        if (value == null && ordering == null) {
            // so nothing to remove.
            return false;
        // End of the if block.
        }
        // Try, because the item might be the wrong type.
        try {
            // Silence the type warning on the next line.
            @SuppressWarnings("unchecked")
            // Treat the object as our item type.
            E element = (E) value;
            // If it is outside this view...
            if (!inRange(element)) {
                // this view cannot remove it.
                return false;
            // End of the if block.
            }
            // A one-slot array to hear back if something was removed.
            boolean[] removed = { false };
            // Delete it from the tree and keep the possibly new top box.
            store.root = delete(store.root, element, removed);
            // If something was removed...
            if (removed[0]) {
                // count one item less,
                store.size--;
                // and note that the set changed.
                store.modCount++;
            // End of the if block.
            }
            // Tell the caller whether anything was removed.
            return removed[0];
        // If the item cannot be compared...
        } catch (ClassCastException | NullPointerException exception) {
            // nothing was removed.
            return false;
        // End of the part that handles an error.
        }
    // End of the method remove.
    }

    // This replaces a method promised above.
    @Override
    // Removes every item this view can see.
    public void clear() {
        // If there is nothing to remove...
        if (isEmpty()) {
            // stop early.
            return;
        // End of the if block.
        }
        // If this view has no limits (it is the whole set)...
        if (!hasLowerBound && !hasUpperBound) {
            // just drop the top box, which throws away the whole tree,
            store.root = null;
            // set the count to zero,
            store.size = 0;
            // note the change,
            store.modCount++;
            // and finish.
            return;
        // End of the if block.
        }
        // Otherwise walk through only the items inside the limits.
        Iterator<E> iterator = iterator();
        // While there is another item...
        while (iterator.hasNext()) {
            // move to it,
            iterator.next();
            // and remove it.
            iterator.remove();
        // End of the loop.
        }
    // End of the method clear.
    }

    // This replaces a method promised above.
    @Override
    // Gives an iterator, a helper that hands out items one by one.
    public Iterator<E> iterator() {
        // Items come in this view's order.
        return new TreeIterator(false);
    // End of the method iterator.
    }

    // This replaces a method promised above.
    @Override
    // Gives an iterator that goes the opposite way.
    public Iterator<E> descendingIterator() {
        // true means reverse the view's order.
        return new TreeIterator(true);
    // End of the method descendingIterator.
    }

    // This replaces a method promised above.
    @Override
    // Gives a reversed view of the same data.
    public NavigableSet<E> descendingSet() {
        // Build a view sharing the store and the same limits,
        return new TreeSet<>(store, ordering, hasLowerBound, lowerBound, lowerInclusive,
                // with the direction flipped.
                hasUpperBound, upperBound, upperInclusive, !descending);
    // End of the method descendingSet.
    }

    // This replaces a method promised above.
    @Override
    // Another name for the reversed view.
    public NavigableSet<E> reversed() {
        // Reuse descendingSet.
        return descendingSet();
    // End of the method reversed.
    }

    // This replaces a method promised above.
    @Override
    // Returns the first item of this view.
    public E first() {
        // Get an iterator from the start.
        Iterator<E> iterator = iterator();
        // If there are no items...
        if (!iterator.hasNext()) {
            // report an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Hand back the first one.
        return iterator.next();
    // End of the method first.
    }

    // This replaces a method promised above.
    @Override
    // Returns the last item of this view.
    public E last() {
        // Get an iterator that starts from the end.
        Iterator<E> iterator = descendingIterator();
        // If there are no items...
        if (!iterator.hasNext()) {
            // report an error.
            throw new NoSuchElementException();
        // End of the if block.
        }
        // Hand back the last one.
        return iterator.next();
    // End of the method last.
    }

    // This replaces a method promised above.
    @Override
    // Finds the closest item strictly before the given one (in view order).
    public E lower(E value) {
        // -1 is our code for "lower".
        return relative(value, -1);
    // End of the method lower.
    }

    // This replaces a method promised above.
    @Override
    // Finds the closest item before or equal to the given one.
    public E floor(E value) {
        // 0 is our code for "floor".
        return relative(value, 0);
    // End of the method floor.
    }

    // This replaces a method promised above.
    @Override
    // Finds the closest item after or equal to the given one.
    public E ceiling(E value) {
        // 1 is our code for "ceiling".
        return relative(value, 1);
    // End of the method ceiling.
    }

    // This replaces a method promised above.
    @Override
    // Finds the closest item strictly after the given one.
    public E higher(E value) {
        // 2 is our code for "higher".
        return relative(value, 2);
    // End of the method higher.
    }

    // This replaces a method promised above.
    @Override
    // Takes out and returns the first item.
    public E pollFirst() {
        // Get an iterator from the start.
        Iterator<E> iterator = iterator();
        // If the view is empty...
        if (!iterator.hasNext()) {
            // return null (nothing).
            return null;
        // End of the if block.
        }
        // Read the first item.
        E value = iterator.next();
        // Remove it from the set.
        iterator.remove();
        // Give it to the caller.
        return value;
    // End of the method pollFirst.
    }

    // This replaces a method promised above.
    @Override
    // Takes out and returns the last item.
    public E pollLast() {
        // Get an iterator from the end.
        Iterator<E> iterator = descendingIterator();
        // If the view is empty...
        if (!iterator.hasNext()) {
            // return null.
            return null;
        // End of the if block.
        }
        // Read the last item.
        E value = iterator.next();
        // Remove it from the set.
        iterator.remove();
        // Give it to the caller.
        return value;
    // End of the method pollLast.
    }

    // This replaces a method promised above.
    @Override
    // Gives a view of the items between from and to.
    public NavigableSet<E> subSet(E from, boolean fromInclusive, E to, boolean toInclusive) {
        // If from comes after to in this view's order...
        if (compareView(from, to) > 0) {
            // report an error because the range is backwards.
            throw new IllegalArgumentException("fromElement is greater than toElement");
        // End of the if block.
        }
        // Work out the smaller end (swapped when the view is reversed).
        E low = descending ? to : from;
        // Work out the bigger end.
        E high = descending ? from : to;
        // Pick whether the smaller end is included.
        boolean lowInclusive = descending ? toInclusive : fromInclusive;
        // Pick whether the bigger end is included.
        boolean highInclusive = descending ? fromInclusive : toInclusive;
        // Check the smaller end fits inside our current limits.
        ensureEndpointAllowed(low, lowInclusive);
        // Check the bigger end fits too.
        ensureEndpointAllowed(high, highInclusive);
        // Return a view on the same data with these new limits.
        return new TreeSet<>(store, ordering, true, low, lowInclusive, true, high, highInclusive, descending);
    // End of the method subSet.
    }

    // This replaces a method promised above.
    @Override
    // Gives a view of the items that come before "to".
    public NavigableSet<E> headSet(E to, boolean inclusive) {
        // In a reversed view, "before" means bigger values...
        if (descending) {
            // so check "to" is allowed,
            ensureEndpointAllowed(to, inclusive);
            // then use it as the new lower limit,
            return new TreeSet<>(store, ordering, true, to, inclusive,
                    // and keep the old upper limit.
                    hasUpperBound, upperBound, upperInclusive, true);
        // End of the if block.
        }
        // Normal direction: check "to" is allowed.
        ensureEndpointAllowed(to, inclusive);
        // Keep the old lower limit,
        return new TreeSet<>(store, ordering, hasLowerBound, lowerBound, lowerInclusive,
                // and use "to" as the new upper limit.
                true, to, inclusive, false);
    // End of the method headSet.
    }

    // This replaces a method promised above.
    @Override
    // Gives a view of the items from "from" onwards.
    public NavigableSet<E> tailSet(E from, boolean inclusive) {
        // In a reversed view, "onwards" means smaller values...
        if (descending) {
            // so check "from" is allowed,
            ensureEndpointAllowed(from, inclusive);
            // keep the old lower limit,
            return new TreeSet<>(store, ordering, hasLowerBound, lowerBound, lowerInclusive,
                    // and use "from" as the new upper limit.
                    true, from, inclusive, true);
        // End of the if block.
        }
        // Normal direction: check "from" is allowed.
        ensureEndpointAllowed(from, inclusive);
        // Use "from" as the new lower limit,
        return new TreeSet<>(store, ordering, true, from, inclusive,
                // and keep the old upper limit.
                hasUpperBound, upperBound, upperInclusive, false);
    // End of the method tailSet.
    }

    // This replaces a method promised above.
    @Override
    // Short form of subSet.
    public SortedSet<E> subSet(E from, E to) {
        // Include "from" but leave out "to".
        return subSet(from, true, to, false);
    // End of the method subSet.
    }

    // This replaces a method promised above.
    @Override
    // Short form of headSet.
    public SortedSet<E> headSet(E to) {
        // Leave out "to" itself.
        return headSet(to, false);
    // End of the method headSet.
    }

    // This replaces a method promised above.
    @Override
    // Short form of tailSet.
    public SortedSet<E> tailSet(E from) {
        // Include "from" itself.
        return tailSet(from, true);
    // End of the method tailSet.
    }

    // This replaces a method promised above.
    @Override
    // Makes a copy of the set.
    public Object clone() {
        // Create an empty set with the same basic rule. Careful: copying a reversed view gives a normal-order set.
        TreeSet<E> copy = new TreeSet<>(ordering);
        // Pour all visible items into the copy.
        copy.addAll(this);
        // Hand back the copy.
        return copy;
    // End of the method clone.
    }

    // Java calls this to save (serialize) the set to a file or stream.
    private void writeObject(java.io.ObjectOutputStream output) throws java.io.IOException {
        // Save the ordinary fields first.
        output.defaultWriteObject();
        // Save the ordering rule.
        output.writeObject(ordering);
        // If there is a lower limit...
        if (hasLowerBound) {
            // save it.
            output.writeObject(lowerBound);
        // End of the if block.
        }
        // If there is an upper limit...
        if (hasUpperBound) {
            // save it.
            output.writeObject(upperBound);
        // End of the if block.
        }
        // Collect the visible items in order.
        java.util.ArrayList<E> values = valuesInOrder(false);
        // Save how many there are.
        output.writeInt(values.size());
        // For each item...
        for (E value : values) {
            // save it.
            output.writeObject(value);
        // End of the loop.
        }
    // End of the method writeObject.
    }

    // Java calls this to load a saved set.
    private void readObject(java.io.ObjectInputStream input)
            // Loading can fail with these errors.
            throws java.io.IOException, ClassNotFoundException {
        // Load the ordinary fields.
        input.defaultReadObject();
        // Silence the type warning.
        @SuppressWarnings("unchecked")
        // Read the ordering rule back.
        Comparator<? super E> restoredOrdering = (Comparator<? super E>) input.readObject();
        // Remember it.
        ordering = restoredOrdering;
        // If there was a lower limit...
        if (hasLowerBound) {
            // silence the type warning,
            @SuppressWarnings("unchecked")
            // read it,
            E restoredLowerBound = (E) input.readObject();
            // and remember it.
            lowerBound = restoredLowerBound;
        // End of the if block.
        }
        // If there was an upper limit...
        if (hasUpperBound) {
            // silence the type warning,
            @SuppressWarnings("unchecked")
            // read it,
            E restoredUpperBound = (E) input.readObject();
            // and remember it.
            upperBound = restoredUpperBound;
        // End of the if block.
        }
        // Create a fresh empty store.
        store = new Store<>();
        // Read how many items were saved.
        int count = input.readInt();
        // A count below zero makes no sense...
        if (count < 0) {
            // so report broken data.
            throw new java.io.InvalidObjectException("Negative size: " + count);
        // End of the if block.
        }
        // Repeat once per saved item.
        for (int i = 0; i < count; i++) {
            // Silence the type warning.
            @SuppressWarnings("unchecked")
            // Read one item.
            E value = (E) input.readObject();
            // Add it to the tree.
            add(value);
        // End of the loop.
        }
    // End of the method readObject.
    }

    // Helper that finds the neighbour of a value; "relation" says which kind.
    private E relative(E value, int relation) {
        // The best answer seen so far (none yet).
        E candidate = null;
        // Have we found any answer?
        boolean found = false;
        // Walk the items in view order.
        Iterator<E> iterator = iterator();
        // While there are more...
        while (iterator.hasNext()) {
            // take the next one.
            E current = iterator.next();
            // Below 0: it is before the value; 0: equal; above 0: after.
            int comparison = compareView(current, value);
            // Looking for "lower"?
            if (relation == -1) {
                // If this item is before the value...
                if (comparison < 0) {
                    // it is the best so far,
                    candidate = current;
                    // and we have an answer.
                    found = true;
                // Otherwise we have gone too far...
                } else {
                    // so stop looping.
                    break;
                // End of the else block.
                }
            // Looking for "floor"?
            } else if (relation == 0) {
                // If this item is before or equal...
                if (comparison <= 0) {
                    // keep it as the best,
                    candidate = current;
                    // and we have an answer.
                    found = true;
                // Otherwise...
                } else {
                    // stop looping.
                    break;
                // End of the else block.
                }
            // Looking for "ceiling"?
            } else if (relation == 1) {
                // If this item is equal or after...
                if (comparison >= 0) {
                    // the first such item is the answer.
                    return current;
                // End of the if block.
                }
            // Looking for "higher": the first item after the value...
            } else if (comparison > 0) {
                // is the answer.
                return current;
            // End of the else-if block.
            }
        // End of the loop.
        }
        // Give the best one found, or null if none.
        return found ? candidate : null;
    // End of the method relative.
    }

    // Helper that searches the tree for an item.
    private Node<E> findNode(E value) {
        // Start at the top box.
        Node<E> current = store.root;
        // While there is still a box to look at...
        while (current != null) {
            // compare our item with the box's item.
            int comparison = compareBase(value, current.value);
            // If they are equal...
            if (comparison == 0) {
                // we found it.
                return current;
            // End of the if block.
            }
            // Go left for smaller, right for bigger.
            current = comparison < 0 ? current.left : current.right;
        // End of the loop.
        }
        // Ran off the tree, so it is not there.
        return null;
    // End of the method findNode.
    }

    // Recursive helper (a method that calls itself) to add a value below a box.
    private Node<E> insert(Node<E> node, E value, boolean[] added) {
        // If we reached an empty spot...
        if (node == null) {
            // and we use natural order...
            if (ordering == null) {
                // compare the item with itself so a wrong or null item fails now.
                compareBase(value, value);
            // End of the if block.
            }
            // Report that something was added.
            added[0] = true;
            // Make and return the new box.
            return new Node<>(value);
        // End of the if block.
        }
        // Compare the new item with this box's item.
        int comparison = compareBase(value, node.value);
        // Smaller?
        if (comparison < 0) {
            // Add it on the left side.
            node.left = insert(node.left, value, added);
        // Bigger?
        } else if (comparison > 0) {
            // Add it on the right side.
            node.right = insert(node.right, value, added);
        // Equal means it is already here...
        } else {
            // so leave the box unchanged.
            return node;
        // End of the else block.
        }
        // If we added something, tidy the tree's balance on the way back up.
        return added[0] ? rebalance(node) : node;
    // End of the method insert.
    }

    // Recursive helper to delete a value from the branch under a box.
    private Node<E> delete(Node<E> node, E value, boolean[] removed) {
        // Empty spot means the value is not here.
        if (node == null) {
            // Return nothing.
            return null;
        // End of the if block.
        }
        // Compare the value with this box.
        int comparison = compareBase(value, node.value);
        // Smaller?
        if (comparison < 0) {
            // Delete from the left side.
            node.left = delete(node.left, value, removed);
        // Bigger?
        } else if (comparison > 0) {
            // Delete from the right side.
            node.right = delete(node.right, value, removed);
        // Otherwise this is the box to delete.
        } else {
            // Report that we removed it.
            removed[0] = true;
            // If there is no left child...
            if (node.left == null) {
                // the right child takes its place.
                return node.right;
            // End of the if block.
            }
            // If there is no right child...
            if (node.right == null) {
                // the left child takes its place.
                return node.left;
            // End of the if block.
            }
            // Two children: find the smallest item on the right side (the next in order).
            Node<E> successor = minimum(node.right);
            // Move that item into this box.
            node.value = successor.value;
            // Then delete the old copy from the right side.
            node.right = deleteSuccessor(node.right, successor.value);
        // End of the else block.
        }
        // Rebalance if something was removed.
        return removed[0] ? rebalance(node) : node;
    // End of the method delete.
    }

    // Helper that removes the box we just copied from.
    private Node<E> deleteSuccessor(Node<E> node, E value) {
        // Compare to find the way.
        int comparison = compareBase(value, node.value);
        // Smaller?
        if (comparison < 0) {
            // Keep looking on the left.
            node.left = deleteSuccessor(node.left, value);
        // Bigger?
        } else if (comparison > 0) {
            // Keep looking on the right.
            node.right = deleteSuccessor(node.right, value);
        // Found it...
        } else {
            // replace it with its right child.
            return node.right;
        // End of the else block.
        }
        // Tidy the balance on the way back.
        return rebalance(node);
    // End of the method deleteSuccessor.
    }

    // Finds the box with the smallest item in a branch.
    private Node<E> minimum(Node<E> node) {
        // While there is something further left...
        while (node.left != null) {
            // step left.
            node = node.left;
        // End of the loop.
        }
        // This is the smallest.
        return node;
    // End of the method minimum.
    }

    // Keeps the tree balanced (an AVL tree) so searching stays fast.
    private Node<E> rebalance(Node<E> node) {
        // Recalculate this box's height.
        updateHeight(node);
        // Balance is left height minus right height.
        int balance = height(node.left) - height(node.right);
        // If the left side is too tall...
        if (balance > 1) {
            // and the left child leans right...
            if (height(node.left.left) < height(node.left.right)) {
                // first turn the left child leftward.
                node.left = rotateLeft(node.left);
            // End of the if block.
            }
            // Then turn this box rightward.
            return rotateRight(node);
        // End of the if block.
        }
        // If the right side is too tall...
        if (balance < -1) {
            // and the right child leans left...
            if (height(node.right.right) < height(node.right.left)) {
                // first turn the right child rightward.
                node.right = rotateRight(node.right);
            // End of the if block.
            }
            // Then turn this box leftward.
            return rotateLeft(node);
        // End of the if block.
        }
        // Already balanced, so nothing changes.
        return node;
    // End of the method rebalance.
    }

    // Rotation: the right child moves up and this box moves down to the left.
    private Node<E> rotateLeft(Node<E> node) {
        // The right child will be the new top.
        Node<E> newRoot = node.right;
        // Its left branch becomes our right branch.
        node.right = newRoot.left;
        // We become its left child.
        newRoot.left = node;
        // Fix our height first,
        updateHeight(node);
        // then the new top's height.
        updateHeight(newRoot);
        // Return the new top.
        return newRoot;
    // End of the method rotateLeft.
    }

    // Rotation: the left child moves up and this box moves down to the right.
    private Node<E> rotateRight(Node<E> node) {
        // The left child will be the new top.
        Node<E> newRoot = node.left;
        // Its right branch becomes our left branch.
        node.left = newRoot.right;
        // We become its right child.
        newRoot.right = node;
        // Fix our height first,
        updateHeight(node);
        // then the new top's height.
        updateHeight(newRoot);
        // Return the new top.
        return newRoot;
    // End of the method rotateRight.
    }

    // Gives the height of a box.
    private int height(Node<E> node) {
        // An empty spot has height 0.
        return node == null ? 0 : node.height;
    // End of the method height.
    }

    // Recalculates one box's height.
    private void updateHeight(Node<E> node) {
        // One for this box plus the taller child.
        node.height = 1 + Math.max(height(node.left), height(node.right));
    // End of the method updateHeight.
    }

    // Compares two items in normal order (negative, zero or positive).
    private int compareBase(E first, E second) {
        // If we were given an ordering rule...
        if (ordering != null) {
            // use it.
            return ordering.compare(first, second);
        // End of the if block.
        }
        // Silence the type warning.
        @SuppressWarnings("unchecked")
        // Otherwise treat the first item as able to compare itself.
        Comparable<? super E> comparable = (Comparable<? super E>) first;
        // Ask it to compare with the second.
        return comparable.compareTo(second);
    // End of the method compareBase.
    }

    // Compares two items in this view's order.
    private int compareView(E first, E second) {
        // Swap them when the view is reversed.
        return descending ? compareBase(second, first) : compareBase(first, second);
    // End of the method compareView.
    }

    // Checks whether a value is inside this view's limits.
    private boolean inRange(E value) {
        // If there is a lower limit...
        if (hasLowerBound) {
            // compare with it.
            int comparison = compareBase(value, lowerBound);
            // Below it, or equal when the limit is not included...
            if (comparison < 0 || (comparison == 0 && !lowerInclusive)) {
                // means outside.
                return false;
            // End of the if block.
            }
        // End of the if block.
        }
        // If there is an upper limit...
        if (hasUpperBound) {
            // compare with it.
            int comparison = compareBase(value, upperBound);
            // Above it, or equal when the limit is not included...
            if (comparison > 0 || (comparison == 0 && !upperInclusive)) {
                // means outside.
                return false;
            // End of the if block.
            }
        // End of the if block.
        }
        // Passed both checks, so it is inside.
        return true;
    // End of the method inRange.
    }

    // Guard used before adding.
    private void ensureInRange(E value) {
        // If the value is outside the limits...
        if (!inRange(value)) {
            // stop with an error.
            throw new IllegalArgumentException("Element is outside this set's range");
        // End of the if block.
        }
    // End of the method ensureInRange.
    }

    // Checks that the edge of a new sub-view is allowed.
    private void ensureEndpointAllowed(E value, boolean inclusive) {
        // If there is a lower limit...
        if (hasLowerBound) {
            // compare with it.
            int comparison = compareBase(value, lowerBound);
            // Below it, or asking to include an edge we exclude...
            if (comparison < 0 || (comparison == 0 && inclusive && !lowerInclusive)) {
                // is an error.
                throw new IllegalArgumentException("Endpoint is below this set's range");
            // End of the if block.
            }
        // End of the if block.
        }
        // If there is an upper limit...
        if (hasUpperBound) {
            // compare with it.
            int comparison = compareBase(value, upperBound);
            // Above it, or asking to include an edge we exclude...
            if (comparison > 0 || (comparison == 0 && inclusive && !upperInclusive)) {
                // is an error.
                throw new IllegalArgumentException("Endpoint is above this set's range");
            // End of the if block.
            }
        // End of the if block.
        }
    // End of the method ensureEndpointAllowed.
    }

    // Makes a list of the visible items.
    private java.util.ArrayList<E> valuesInOrder(boolean reverse) {
        // An empty list for all items.
        java.util.ArrayList<E> values = new java.util.ArrayList<>();
        // Fill it from the tree in sorted order.
        collect(store.root, values);
        // Another list for items inside the limits.
        java.util.ArrayList<E> filtered = new java.util.ArrayList<>();
        // Check each item.
        for (E value : values) {
            // If it is inside the limits...
            if (inRange(value)) {
                // keep it.
                filtered.add(value);
            // End of the if block.
            }
        // End of the loop.
        }
        // If the caller wants big to small...
        if (reverse) {
            // flip the list.
            java.util.Collections.reverse(filtered);
        // End of the if block.
        }
        // Return the list.
        return filtered;
    // End of the method valuesInOrder.
    }

    // Walks the tree and writes items into a list, smallest first.
    private void collect(Node<E> node, java.util.List<E> values) {
        // If there is a box here...
        if (node != null) {
            // first visit the smaller items,
            collect(node.left, values);
            // then add this item,
            values.add(node.value);
            // then visit the bigger items.
            collect(node.right, values);
        // End of the if block.
        }
    // End of the method collect.
    }

    // The iterator class: hands out items one at a time.
    private final class TreeIterator implements Iterator<E> {
        // A copy of the items taken when the iterator was made.
        private final java.util.ArrayList<E> snapshot;
        // Position of the next item to give.
        private int cursor;
        // The item we gave most recently.
        private E lastReturned;
        // May remove() be called right now?
        private boolean removable;
        // Remember the change count, to notice outside changes.
        private int expectedModCount = store.modCount;
        // The direction that was asked for.
        private final boolean reverse;

        // Builds the iterator.
        private TreeIterator(boolean reverse) {
            // Save the direction.
            this.reverse = reverse;
            // Copy the items; ^ means reverse if exactly one of the two is reversed.
            snapshot = valuesInOrder(descending ^ reverse);
        // End of the method TreeIterator.
        }

        // This replaces a method promised above.
        @Override
        // Is there another item?
        public boolean hasNext() {
            // Yes if we have not reached the end of the copy.
            return cursor < snapshot.size();
        // End of the method hasNext.
        }

        // This replaces a method promised above.
        @Override
        // Gives the next item.
        public E next() {
            // Fail if the set was changed by someone else.
            checkForModification();
            // If no items are left...
            if (!hasNext()) {
                // report an error.
                throw new NoSuchElementException();
            // End of the if block.
            }
            // Take the item and move forward.
            lastReturned = snapshot.get(cursor++);
            // It may now be removed.
            removable = true;
            // Return it.
            return lastReturned;
        // End of the method next.
        }

        // This replaces a method promised above.
        @Override
        // Removes the item just given.
        public void remove() {
            // Fail if the set was changed by someone else.
            checkForModification();
            // If there is nothing to remove...
            if (!removable) {
                // report an error.
                throw new IllegalStateException();
            // End of the if block.
            }
            // Remove it from the real set (not just the copy).
            TreeSet.this.remove(lastReturned);
            // Accept this change as our own.
            expectedModCount = store.modCount;
            // Forget the item,
            lastReturned = null;
            // and block removing it twice.
            removable = false;
        // End of the method remove.
        }

        // Safety check for surprise changes.
        private void checkForModification() {
            // If the change count differs...
            if (expectedModCount != store.modCount) {
                // stop with an error.
                throw new ConcurrentModificationException();
            // End of the if block.
            }
        // End of the method checkForModification.
        }
    // End of the class TreeIterator.
    }
// End of the class TreeSet.
}
