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
// Borrow the ready-made Comparator from Java so we can use it here.
import java.util.Comparator;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made SortedMap from Java so we can use it here.
import java.util.SortedMap;

// A TreeMap stores key-value pairs (like word and meaning) with the keys kept in sorted order. K and V are generics: any key type and value type.
public class TreeMap<K, V> extends NavigableMapView<K, V> implements Cloneable, Serializable {
    // A version number used when saving.
    private static final long serialVersionUID = 1L;

    // The tree that holds the data; transient means it is saved by our own code.
    private transient Tree<K, V> tree;

    // Make an empty map using the keys' natural order.
    public TreeMap() {
        // Call the builder below with null, meaning "no special comparing rule".
        this((Comparator<? super K>) null);
    // End of the method TreeMap.
    }

    // Make an empty map with your own comparator (a rule for which key comes first).
    public TreeMap(Comparator<? super K> comparator) {
        // Create the tree with that rule.
        tree = new Tree<>(comparator);
    // End of the method TreeMap.
    }

    // Make a map holding the pairs of another map.
    public TreeMap(Map<? extends K, ? extends V> map) {
        // Start empty, in natural order.
        this((Comparator<? super K>) null);
        // Copy every pair in.
        putAll(map);
    // End of the method TreeMap.
    }

    // Make a map from an already sorted map.
    public TreeMap(SortedMap<K, ? extends V> map) {
        // Keep its ordering rule.
        this(map.comparator());
        // Copy the pairs.
        putAll(map);
    // End of the method TreeMap.
    }

    // @Override means this replaces a parent's method.
    @Override
    // Tells the parent class where the data is stored.
    Store<K, V> store() {
        // The tree.
        return tree;
    // End of the method store.
    }

    // Replaces the parent's version.
    @Override
    // Tells the parent which keys are visible.
    Range<K> range() {
        // All of them.
        return Range.all();
    // End of the method range.
    }

    // Replaces the parent's version.
    @Override
    // Makes a window showing only some keys.
    NavigableMapView<K, V> view(Range<K> range) {
        // It shares the same tree, so changes show in both.
        return new View<>(tree, range);
    // End of the method view.
    }

    // Replaces the parent's version.
    @Override
    // clone makes a copy of the map.
    public Object clone() {
        // New empty map with the same ordering.
        TreeMap<K, V> copy = new TreeMap<>(tree.ordering);
        // Copy every pair.
        copy.putAll(this);
        // Give back the copy.
        return copy;
    // End of the method clone.
    }

    // Java calls this when saving the map to a file (throws means it may raise an error).
    private void writeObject(ObjectOutputStream output) throws IOException {
        // Save the normal fields.
        output.defaultWriteObject();
        // Save the ordering rule.
        output.writeObject(tree.ordering);
        // A helper writes all the pairs.
        MapIO.write(output, this);
    // End of the method writeObject.
    }

    // Silence a warning about a type change.
    @SuppressWarnings("unchecked")
    // Java calls this when loading the map.
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        // Load the normal fields.
        input.defaultReadObject();
        // Rebuild an empty tree with the saved ordering.
        tree = new Tree<>((Comparator<? super K>) input.readObject());
        // Read the pairs back in.
        MapIO.read(input, this);
    // End of the method readObject.
    }

    // A View is a window onto part of the tree.
    private static final class View<K, V> extends NavigableMapView<K, V> {
        // The shared storage.
        private final Store<K, V> store;
        // The limits of the window.
        private final Range<K> range;

        // Build a view.
        private View(Store<K, V> store, Range<K> range) {
            // Remember the storage.
            this.store = store;
            // Remember the limits.
            this.range = range;
        // End of the method View.
        }

        // Replaces the parent's version.
        @Override
        // Where the data is.
        Store<K, V> store() {
            // Give the storage.
            return store;
        // End of the method store.
        }

        // Replaces the parent's version.
        @Override
        // What the limits are.
        Range<K> range() {
            // Give them.
            return range;
        // End of the method range.
        }

        // Replaces the parent's version.
        @Override
        // Make a new window.
        NavigableMapView<K, V> view(Range<K> newRange) {
            // Same storage, new limits.
            return new View<>(store, newRange);
        // End of the method view.
        }
    // End of the class View.
    }

    // A Branch is one node (box) of the tree, holding one pair.
    private static final class Branch<K, V> extends Node<K, V> {
        // The child with smaller keys.
        private Branch<K, V> left;
        // The child with bigger keys.
        private Branch<K, V> right;
        // The node above.
        private Branch<K, V> parent;
        // How tall the part of the tree hanging from here is; a lone node is 1.
        private int height = 1;

        // Build a node under a given parent.
        private Branch(K key, V value, Branch<K, V> parent) {
            // The base class stores the key and value.
            super(key, value);
            // Remember the parent.
            this.parent = parent;
        // End of the method Branch.
        }
    // End of the class Branch.
    }

    // The tree itself: a binary search tree that keeps itself balanced (an AVL tree), so searching stays quick.
    private static final class Tree<K, V> extends Store<K, V> {
        // The top node.
        private Branch<K, V> root;
        // How many pairs.
        private int size;
        // Counts changes, so loops can notice the tree changed under them.
        private int modCount;

        // Build an empty tree with an ordering rule.
        private Tree(Comparator<? super K> ordering) {
            // The base class keeps the rule.
            super(ordering);
        // End of the method Tree.
        }

        // Replaces the parent's version.
        @Override
        // find looks for the node with a key.
        Branch<K, V> find(Object key) {
            // Start at the top.
            Branch<K, V> node = root;
            // Empty tree?
            if (node == null) {
                // Compare the key with itself, just to raise an error if it cannot be compared.
                compare(key, key);
            // End of the if block.
            }
            // A loop: walk down until we run out of nodes.
            while (node != null) {
                // Negative means smaller, positive bigger, zero equal.
                int comparison = compare(key, node.key);
                // Found it?
                if (comparison == 0) {
                    // Give this node.
                    return node;
                // End of the if block.
                }
                // Go left for smaller keys, right for bigger ones.
                node = comparison < 0 ? node.left : node.right;
            // End of the loop.
            }
            // Not found.
            return null;
        // End of the method find.
        }

        // Replaces the parent's version.
        @Override
        // ceiling finds the smallest key that is bigger (or equal, if inclusive).
        Node<K, V> ceiling(Object key, boolean inclusive) {
            // Start at the top.
            Branch<K, V> node = root;
            // The best answer so far.
            Branch<K, V> best = null;
            // Walk down.
            while (node != null) {
                // Compare.
                int comparison = compare(key, node.key);
                // Exact match, and equal is allowed?
                if (comparison == 0 && inclusive) {
                    // That is the answer.
                    return node;
                // End of the if block.
                }
                // Is this node's key bigger than ours?
                if (comparison < 0) {
                    // It is a candidate.
                    best = node;
                    // Look left for a closer one.
                    node = node.left;
                // Otherwise it is too small.
                } else {
                    // Look right.
                    node = node.right;
                // End of the else block.
                }
            // End of the loop.
            }
            // Give the best found.
            return best;
        // End of the method ceiling.
        }

        // Replaces the parent's version.
        @Override
        // floor finds the biggest key that is smaller (or equal, if inclusive).
        Node<K, V> floor(Object key, boolean inclusive) {
            // Start at the top.
            Branch<K, V> node = root;
            // Best so far.
            Branch<K, V> best = null;
            // Walk down.
            while (node != null) {
                // Compare.
                int comparison = compare(key, node.key);
                // Exact match allowed?
                if (comparison == 0 && inclusive) {
                    // Done.
                    return node;
                // End of the if block.
                }
                // Is this node's key smaller than ours?
                if (comparison > 0) {
                    // It is a candidate.
                    best = node;
                    // Look right for a closer one.
                    node = node.right;
                // Otherwise it is too big.
                } else {
                    // Look left.
                    node = node.left;
                // End of the else block.
                }
            // End of the loop.
            }
            // Give the best found.
            return best;
        // End of the method floor.
        }

        // Replaces the parent's version.
        @Override
        // The node with the smallest key.
        Node<K, V> first() {
            // Nothing if empty, else the leftmost node.
            return root == null ? null : minimum(root);
        // End of the method first.
        }

        // Replaces the parent's version.
        @Override
        // The node with the biggest key.
        Node<K, V> last() {
            // Nothing if empty, else the rightmost node.
            return root == null ? null : maximum(root);
        // End of the method last.
        }

        // Replaces the parent's version.
        @Override
        // after finds the next node in key order.
        Node<K, V> after(Node<K, V> current) {
            // Treat it as a tree node.
            Branch<K, V> node = (Branch<K, V>) current;
            // Is there a right side?
            if (node.right != null) {
                // The next one is the smallest over there.
                return minimum(node.right);
            // End of the if block.
            }
            // Otherwise climb while we are a right child.
            while (node.parent != null && node.parent.right == node) {
                // Go up one.
                node = node.parent;
            // End of the loop.
            }
            // The parent reached is next (null if none).
            return node.parent;
        // End of the method after.
        }

        // Replaces the parent's version.
        @Override
        // before finds the previous node in key order.
        Node<K, V> before(Node<K, V> current) {
            // Treat it as a tree node.
            Branch<K, V> node = (Branch<K, V>) current;
            // Is there a left side?
            if (node.left != null) {
                // The previous one is the biggest over there.
                return maximum(node.left);
            // End of the if block.
            }
            // Otherwise climb while we are a left child.
            while (node.parent != null && node.parent.left == node) {
                // Go up one.
                node = node.parent;
            // End of the loop.
            }
            // The parent reached is previous (null if none).
            return node.parent;
        // End of the method before.
        }

        // Replaces the parent's version.
        @Override
        // put adds a pair, or updates the value of an existing key.
        V put(K key, V value) {
            // Start at the top.
            Branch<K, V> node = root;
            // Where a new node would hang.
            Branch<K, V> parent = null;
            // The last comparison result.
            int comparison = 0;
            // Empty tree?
            if (node == null) {
                // Check the key can be compared.
                compare(key, key);
            // End of the if block.
            }
            // Walk down.
            while (node != null) {
                // Remember this node.
                parent = node;
                // Compare.
                comparison = compare(key, node.key);
                // Key already there?
                if (comparison == 0) {
                    // Just change its value and give back the old one.
                    return node.setValue(value);
                // End of the if block.
                }
                // Go left or right.
                node = comparison < 0 ? node.left : node.right;
            // End of the loop.
            }
            // Make the new node.
            Branch<K, V> added = new Branch<>(key, value, parent);
            // No parent means the tree was empty.
            if (parent == null) {
                // The new node is the top.
                root = added;
            // Smaller than the parent?
            } else if (comparison < 0) {
                // Hang it on the left.
                parent.left = added;
            // Otherwise...
            } else {
                // ...on the right.
                parent.right = added;
            // End of the else block.
            }
            // One more pair.
            size++;
            // Note the change.
            modCount++;
            // Fix the balance on the way up.
            rebalanceUp(parent);
            // There was no old value.
            return null;
        // End of the method put.
        }

        // Replaces the parent's version.
        @Override
        // delete removes the node with a key.
        Node<K, V> delete(Object key) {
            // Find it.
            Branch<K, V> node = find(key);
            // Not there?
            if (node == null) {
                // Give null (nothing).
                return null;
            // End of the if block.
            }
            // Where the rebalancing must begin.
            Branch<K, V> start;
            // No left child?
            if (node.left == null) {
                // Start at the parent.
                start = node.parent;
                // The right child takes its place.
                replace(node, node.right);
            // No right child?
            } else if (node.right == null) {
                // Start at the parent.
                start = node.parent;
                // The left child takes its place.
                replace(node, node.left);
            // Two children.
            } else {
                // The successor is the next bigger key: smallest on the right side.
                Branch<K, V> successor = minimum(node.right);
                // Is it directly below the node?
                if (successor.parent == node) {
                    // Balance from the successor.
                    start = successor;
                // Otherwise it is deeper down.
                } else {
                    // Balance from its old parent.
                    start = successor.parent;
                    // Fill its old spot with its right child.
                    replace(successor, successor.right);
                    // It takes over the node's right side.
                    successor.right = node.right;
                    // Tell that child its new parent.
                    successor.right.parent = successor;
                // End of the else block.
                }
                // Put the successor where the node was.
                replace(node, successor);
                // It takes over the left side too.
                successor.left = node.left;
                // Tell that child its new parent.
                successor.left.parent = successor;
                // Copy the height.
                successor.height = node.height;
            // End of the else block.
            }
            // One fewer pair.
            size--;
            // Note the change.
            modCount++;
            // Rebalance upwards.
            rebalanceUp(start);
            // Give back the removed node.
            return node;
        // End of the method delete.
        }

        // Replaces the parent's version.
        @Override
        // How many pairs.
        int size() {
            // Give the count.
            return size;
        // End of the method size.
        }

        // Replaces the parent's version.
        @Override
        // The change counter.
        int modCount() {
            // Give it.
            return modCount;
        // End of the method modCount.
        }

        // Replaces the parent's version.
        @Override
        // clear empties the tree.
        void clear() {
            // Drop the top node, so everything below goes too.
            root = null;
            // Count is zero.
            size = 0;
            // Note the change.
            modCount++;
        // End of the method clear.
        }

        // Helper: the smallest node under this one.
        private Branch<K, V> minimum(Branch<K, V> node) {
            // Keep going left.
            while (node.left != null) {
                // Step left.
                node = node.left;
            // End of the loop.
            }
            // Give the leftmost.
            return node;
        // End of the method minimum.
        }

        // Helper: the biggest node under this one.
        private Branch<K, V> maximum(Branch<K, V> node) {
            // Keep going right.
            while (node.right != null) {
                // Step right.
                node = node.right;
            // End of the loop.
            }
            // Give the rightmost.
            return node;
        // End of the method maximum.
        }

        // Helper: put replacement where node hangs.
        private void replace(Branch<K, V> node, Branch<K, V> replacement) {
            // Was the node the top?
            if (node.parent == null) {
                // The replacement becomes the top.
                root = replacement;
            // Was it a left child?
            } else if (node.parent.left == node) {
                // Attach on the left.
                node.parent.left = replacement;
            // Otherwise...
            } else {
                // ...attach on the right.
                node.parent.right = replacement;
            // End of the else block.
            }
            // If the replacement exists...
            if (replacement != null) {
                // ...set its parent.
                replacement.parent = node.parent;
            // End of the if block.
            }
        // End of the method replace.
        }

        // Helper: height of a node.
        private int height(Branch<K, V> node) {
            // A missing node has height 0.
            return node == null ? 0 : node.height;
        // End of the method height.
        }

        // Helper: recalculate a node's height.
        private void update(Branch<K, V> node) {
            // 1 plus the taller of its two sides.
            node.height = 1 + Math.max(height(node.left), height(node.right));
        // End of the method update.
        }

        // Restore balance from a node up to the top.
        private void rebalanceUp(Branch<K, V> node) {
            // Keep climbing.
            while (node != null) {
                // Refresh the height.
                update(node);
                // Left height minus right height.
                int balance = height(node.left) - height(node.right);
                // Left side too tall (by 2 or more)?
                if (balance > 1) {
                    // Is the extra weight on the left child's inner side?
                    if (height(node.left.left) < height(node.left.right)) {
                        // Turn the child first.
                        rotateLeft(node.left);
                    // End of the if block.
                    }
                    // Rotate this node to the right to even things out.
                    node = rotateRight(node);
                // Right side too tall?
                } else if (balance < -1) {
                    // Is the weight on the right child's inner side?
                    if (height(node.right.right) < height(node.right.left)) {
                        // Turn the child first.
                        rotateRight(node.right);
                    // End of the if block.
                    }
                    // Rotate left.
                    node = rotateLeft(node);
                // End of the else-if block.
                }
                // Move up.
                node = node.parent;
            // End of the loop.
            }
        // End of the method rebalanceUp.
        }

        // A rotation turns a small part of the tree: the right child moves up and the node moves down left. Order stays correct.
        private Branch<K, V> rotateLeft(Branch<K, V> node) {
            // The right child that will move up.
            Branch<K, V> pivot = node.right;
            // Its left side moves to the node.
            node.right = pivot.left;
            // If that exists...
            if (node.right != null) {
                // ...update its parent.
                node.right.parent = node;
            // End of the if block.
            }
            // The pivot takes the node's place.
            replace(node, pivot);
            // The node becomes the pivot's left child.
            pivot.left = node;
            // Update the node's parent.
            node.parent = pivot;
            // Recalculate the lower node first.
            update(node);
            // Then the upper one.
            update(pivot);
            // Give the new top of this part.
            return pivot;
        // End of the method rotateLeft.
        }

        // The mirror image: the left child moves up.
        private Branch<K, V> rotateRight(Branch<K, V> node) {
            // The left child that will move up.
            Branch<K, V> pivot = node.left;
            // Its right side moves to the node.
            node.left = pivot.right;
            // If that exists...
            if (node.left != null) {
                // ...update its parent.
                node.left.parent = node;
            // End of the if block.
            }
            // The pivot takes the node's place.
            replace(node, pivot);
            // The node becomes the pivot's right child.
            pivot.right = node;
            // Update the parent.
            node.parent = pivot;
            // Recalculate the lower node.
            update(node);
            // Then the upper one.
            update(pivot);
            // Give the new top.
            return pivot;
        // End of the method rotateRight.
        }
    // End of the class Tree.
    }
// End of the class TreeMap.
}
