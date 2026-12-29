// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// A set (no repeats) built on a list that copies its array on every change, which suits many threads (workers) that mostly read.
public class CopyOnWriteArraySet<E> extends AbstractSet<E> implements Serializable {
    // A version number Java checks when loading a saved set.
    private static final long serialVersionUID = 1L;
    // The list that really stores the items; E is a generic, a stand-in for the item type.
    private final CopyOnWriteArrayList<E> elements;

    // Constructor (setup code) for an empty set.
    public CopyOnWriteArraySet() {
        // Make an empty list.
        elements = new CopyOnWriteArrayList<>();
    // End of the method CopyOnWriteArraySet.
    }

    // Make a set from a group of items.
    public CopyOnWriteArraySet(Collection<? extends E> collection) {
        // Make an empty list.
        elements = new CopyOnWriteArrayList<>();
        // Add each item only if it is not already there.
        elements.addAllAbsent(collection);
    // End of the method CopyOnWriteArraySet.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // How many items?
    public int size() {
        // Ask the list.
        return elements.size();
    // End of the method size.
    }

    // Replaces an inherited method.
    @Override
    // Is the value in the set?
    public boolean contains(Object value) {
        // Ask the list.
        return elements.contains(value);
    // End of the method contains.
    }

    // Replaces an inherited method.
    @Override
    // Add a value; true if it was new.
    public boolean add(E value) {
        // The list adds it only if absent, so there are no repeats.
        return elements.addIfAbsent(value);
    // End of the method add.
    }

    // Replaces an inherited method.
    @Override
    // Add many values.
    public boolean addAll(Collection<? extends E> collection) {
        // The group must exist.
        Objects.requireNonNull(collection);
        // True if at least one new item was added.
        return elements.addAllAbsent(collection) > 0;
    // End of the method addAll.
    }

    // Replaces an inherited method.
    @Override
    // Remove a value.
    public boolean remove(Object value) {
        // Let the list do it.
        return elements.remove(value);
    // End of the method remove.
    }

    // Replaces an inherited method.
    @Override
    // Empty the set.
    public void clear() {
        // Clear the list.
        elements.clear();
    // End of the method clear.
    }

    // Replaces an inherited method.
    @Override
    // Give an iterator: a helper that hands out items one at a time.
    public Iterator<E> iterator() {
        // The list provides it.
        return elements.iterator();
    // End of the method iterator.
    }
// End of the class CopyOnWriteArraySet.
}
