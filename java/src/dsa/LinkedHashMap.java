// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;

// A HashMap (stores key to value pairs) that also remembers their order. K is the key type and V the value type (generics, stand-ins for real types).
public class LinkedHashMap<K, V> extends HashMap<K, V> {
    // A version number Java checks when loading a saved copy.
    private static final long serialVersionUID = 1L;

    // A map entry with two extra links for ordering.
    private static final class Linked<K, V> extends Node<K, V> {
        // The entry before this one in order.
        private Linked<K, V> before;
        // The entry after this one in order.
        private Linked<K, V> after;

        // Builds a linked entry.
        private Linked(int hash, K key, V value) {
            // Let the parent store the hash, key and value.
            super(hash, key, value);
        // End of the method Linked.
        }
    // End of the class Linked.
    }

    // true: order by most recent use; false: order of adding.
    final boolean accessOrder;
    // The oldest entry; transient means Java does not save it automatically.
    private transient Linked<K, V> head;
    // The newest entry.
    private transient Linked<K, V> tail;

    // Makes an empty map.
    public LinkedHashMap() {
        // Set up the parent HashMap.
        super();
        // Keep the order of adding.
        accessOrder = false;
    // End of the method LinkedHashMap.
    }

    // Makes a map with a chosen starting size.
    public LinkedHashMap(int initialCapacity) {
        // Set up the parent with that size.
        super(initialCapacity);
        // Keep the order of adding.
        accessOrder = false;
    // End of the method LinkedHashMap.
    }

    // Size and load factor (how full before growing).
    public LinkedHashMap(int initialCapacity, float loadFactor) {
        // Reuse the next constructor, keeping order of adding.
        this(initialCapacity, loadFactor, false);
    // End of the method LinkedHashMap.
    }

    // Lets you pick the ordering style too.
    public LinkedHashMap(int initialCapacity, float loadFactor, boolean accessOrder) {
        // Set up the parent.
        super(initialCapacity, loadFactor);
        // Remember the style.
        this.accessOrder = accessOrder;
    // End of the method LinkedHashMap.
    }

    // Makes a map copied from another map.
    public LinkedHashMap(Map<? extends K, ? extends V> map) {
        // Start empty.
        super();
        // Keep the order of adding.
        accessOrder = false;
        // Copy all pairs in.
        putAll(map);
    // End of the method LinkedHashMap.
    }

    // You may override (replace) this in a child class to drop the oldest entry, for example in a cache.
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        // By default, never drop anything.
        return false;
    // End of the method removeEldestEntry.
    }

    // This replaces a parent method.
    @Override
    // Called when the map needs a new entry.
    Node<K, V> createNode(int hash, K key, V value) {
        // Make a linked entry.
        Linked<K, V> node = new Linked<>(hash, key, value);
        // Put it at the end of the order list.
        append(node);
        // Give it back to the parent.
        return node;
    // End of the method createNode.
    }

    // This replaces a parent method.
    @Override
    // Called after an entry is read or changed.
    void afterAccess(Node<K, V> node) {
        // In use-order mode, if it is not already newest...
        if (accessOrder && node != tail) {
            // take it out of its place...
            unlink((Linked<K, V>) node);
            // and put it at the end.
            append((Linked<K, V>) node);
            // Note the change.
            modCount++;
        // End of the if block.
        }
    // End of the method afterAccess.
    }

    // This replaces a parent method.
    @Override
    // Called after a new entry is added.
    void afterInsert(Node<K, V> node) {
        // If the rule says the oldest should go...
        if (head != null && removeEldestEntry(head)) {
            // remove it by its key.
            removeNode(head.key);
        // End of the if block.
        }
    // End of the method afterInsert.
    }

    // This replaces a parent method.
    @Override
    // Called after an entry is removed.
    void afterRemove(Node<K, V> node) {
        // Take it out of the order list too.
        unlink((Linked<K, V>) node);
    // End of the method afterRemove.
    }

    // This replaces a parent method.
    @Override
    // Empties the map.
    public void clear() {
        // Empty the hash table.
        super.clear();
        // Forget the order list.
        head = tail = null;
    // End of the method clear.
    }

    // This replaces a parent method.
    @Override
    // Used when copying: the copy starts with a blank order list.
    void resetOrder() {
        // Forget both ends.
        head = tail = null;
    // End of the method resetOrder.
    }

    // This replaces a parent method.
    @Override
    // Where to start when walking the map.
    Node<K, V> firstNode() {
        // The oldest entry.
        return head;
    // End of the method firstNode.
    }

    // This replaces a parent method.
    @Override
    // Which entry comes next.
    Node<K, V> nextNode(Node<K, V> node) {
        // Follow the after link.
        return ((Linked<K, V>) node).after;
    // End of the method nextNode.
    }

    // Helper that adds an entry at the end of the order list.
    private void append(Linked<K, V> node) {
        // It comes after the current newest.
        node.before = tail;
        // Nothing comes after it.
        node.after = null;
        // If the list was empty...
        if (tail == null) {
            // it is also the oldest.
            head = node;
        // Otherwise...
        } else {
            // the old newest points to it.
            tail.after = node;
        // End of the else block.
        }
        // It is now the newest.
        tail = node;
    // End of the method append.
    }

    // Helper that takes an entry out of the order list.
    private void unlink(Linked<K, V> node) {
        // If it was the oldest...
        if (node.before == null) {
            // the next one becomes oldest.
            head = node.after;
        // Otherwise...
        } else {
            // the previous one skips over it.
            node.before.after = node.after;
        // End of the else block.
        }
        // If it was the newest...
        if (node.after == null) {
            // the previous one becomes newest.
            tail = node.before;
        // Otherwise...
        } else {
            // the next one points back past it.
            node.after.before = node.before;
        // End of the else block.
        }
    // End of the method unlink.
    }
// End of the class LinkedHashMap.
}
