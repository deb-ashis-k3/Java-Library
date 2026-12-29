// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made ArrayDeque from Java so we can use it here.
import java.util.ArrayDeque;
// Borrow the ready-made List from Java so we can use it here.
import java.util.List;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Queue from Java so we can use it here.
import java.util.Queue;

// A tree where smaller values go left and bigger go right; <E extends Comparable> means any type whose items can be compared.
public class BinarySearchTree<E extends Comparable<? super E>> {
    // One box (node) in the tree.
    private static final class Node<E> {
        // The value in this box.
        private E value;
        // The child box on the left (smaller values).
        private Node<E> left;
        // The child box on the right (bigger values).
        private Node<E> right;

        // Constructor (builds a box).
        private Node(E value) {
            // Store the value.
            this.value = value;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The top box of the tree.
    private Node<E> root;
    // How many values the tree holds.
    private int size;

    // Tell how many values there are.
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // Is the tree empty?
    public boolean isEmpty() {
        // True when the count is zero.
        return size == 0;
    // End of the method isEmpty.
    }

    // Add a value; answer true if it was new.
    public boolean add(E value) {
        // Is the value null (nothing)?
        if (value == null) {
            // Nulls are not allowed, so stop with an error.
            throw new NullPointerException("Tree values cannot be null");
        // End of the if block.
        }
        // Is the tree empty?
        if (root == null) {
            // The new box becomes the top.
            root = new Node<>(value);
            // Count it.
            size++;
            // It was added.
            return true;
        // End of the if block.
        }
        // Start at the top and walk down.
        Node<E> current = root;
        // A loop (repeating steps) that runs until we return.
        while (true) {
            // Compare: negative means smaller, zero same, positive bigger.
            int comparison = value.compareTo(current.value);
            // Is it already in the tree?
            if (comparison == 0) {
                // No duplicates, so answer false.
                return false;
            // End of the if block.
            }
            // Is the value smaller?
            if (comparison < 0) {
                // Is the left spot free?
                if (current.left == null) {
                    // Place a new box there.
                    current.left = new Node<>(value);
                    // Count it.
                    size++;
                    // It was added.
                    return true;
                // End of the if block.
                }
                // Otherwise step down to the left.
                current = current.left;
            // Otherwise the value is bigger.
            } else {
                // Is the right spot free?
                if (current.right == null) {
                    // Place a new box there.
                    current.right = new Node<>(value);
                    // Count it.
                    size++;
                    // It was added.
                    return true;
                // End of the if block.
                }
                // Otherwise step down to the right.
                current = current.right;
            // End of the else block.
            }
        // End of the loop.
        }
    // End of the method add.
    }

    // Is the value in the tree?
    public boolean contains(E value) {
        // Start at the top.
        Node<E> current = root;
        // Walk while there is a box.
        while (current != null) {
            // Compare the value with this box.
            int comparison = value.compareTo(current.value);
            // Same?
            if (comparison == 0) {
                // Found it.
                return true;
            // End of the if block.
            }
            // Go left if smaller, else right.
            current = comparison < 0 ? current.left : current.right;
        // End of the loop.
        }
        // Fell off the tree: not found.
        return false;
    // End of the method contains.
    }

    // Remove a value; answer true if it was there.
    public boolean remove(E value) {
        // The box above the current one.
        Node<E> parent = null;
        // Start at the top.
        Node<E> current = root;
        // Walk down looking for the value.
        while (current != null) {
            // Compare.
            int comparison = value.compareTo(current.value);
            // Found it?
            if (comparison == 0) {
                // Stop walking.
                break;
            // End of the if block.
            }
            // Remember the box above.
            parent = current;
            // Go left or right.
            current = comparison < 0 ? current.left : current.right;
        // End of the loop.
        }
        // Did we fall off the tree?
        if (current == null) {
            // The value was not there.
            return false;
        // End of the if block.
        }

        // Does the box have two children?
        if (current.left != null && current.right != null) {
            // Track the box above the successor.
            Node<E> successorParent = current;
            // Look in the right side for the next bigger value.
            Node<E> successor = current.right;
            // Keep going left to find the smallest there.
            while (successor.left != null) {
                // Remember the box above.
                successorParent = successor;
                // Step left.
                successor = successor.left;
            // End of the loop.
            }
            // Copy that next bigger value into the box being removed.
            current.value = successor.value;
            // Now remove the successor box instead.
            current = successor;
            // And its parent.
            parent = successorParent;
        // End of the if block.
        }

        // The box now has at most one child; that child (or nothing) takes its place.
        Node<E> replacement = current.left != null ? current.left : current.right;
        // Are we removing the top box?
        if (parent == null) {
            // The child becomes the new top.
            root = replacement;
        // Is it the left child of its parent?
        } else if (parent.left == current) {
            // Hook the child onto the left.
            parent.left = replacement;
        // Otherwise...
        } else {
            // ...hook the child onto the right.
            parent.right = replacement;
        // End of the else block.
        }
        // One value fewer.
        size--;
        // Say it was removed.
        return true;
    // End of the method remove.
    }

    // Find the smallest value.
    public E minimum() {
        // Is the tree empty?
        if (root == null) {
            // There is no smallest, so stop with an error.
            throw new NoSuchElementException("Tree is empty");
        // End of the if block.
        }
        // Start at the top.
        Node<E> current = root;
        // The smallest is as far left as possible.
        while (current.left != null) {
            // Step left.
            current = current.left;
        // End of the loop.
        }
        // Return it.
        return current.value;
    // End of the method minimum.
    }

    // Find the biggest value.
    public E maximum() {
        // Is the tree empty?
        if (root == null) {
            // Stop with an error.
            throw new NoSuchElementException("Tree is empty");
        // End of the if block.
        }
        // Start at the top.
        Node<E> current = root;
        // The biggest is as far right as possible.
        while (current.right != null) {
            // Step right.
            current = current.right;
        // End of the loop.
        }
        // Return it.
        return current.value;
    // End of the method maximum.
    }

    // How many levels tall is the tree?
    public int height() {
        // Measure from the top.
        return height(root);
    // End of the method height.
    }

    // List values left, self, right (which gives sorted order).
    public List<E> inOrder() {
        // Make a list to collect them.
        List<E> values = new java.util.ArrayList<>(size);
        // Fill it, starting at the top.
        inOrder(root, values);
        // Return the list.
        return values;
    // End of the method inOrder.
    }

    // List values self, left, right.
    public List<E> preOrder() {
        // Make a list.
        List<E> values = new java.util.ArrayList<>(size);
        // Fill it from the top.
        preOrder(root, values);
        // Return it.
        return values;
    // End of the method preOrder.
    }

    // List values left, right, self.
    public List<E> postOrder() {
        // Make a list.
        List<E> values = new java.util.ArrayList<>(size);
        // Fill it from the top.
        postOrder(root, values);
        // Return it.
        return values;
    // End of the method postOrder.
    }

    // List values level by level, top to bottom.
    public List<E> levelOrder() {
        // Make a list.
        List<E> values = new java.util.ArrayList<>(size);
        // Is the tree empty?
        if (root == null) {
            // Return the empty list.
            return values;
        // End of the if block.
        }
        // A queue (first in, first out line) of boxes still to visit.
        Queue<Node<E>> queue = new ArrayDeque<>();
        // Start with the top box.
        queue.add(root);
        // While boxes are waiting...
        while (!queue.isEmpty()) {
            // ...take the next one.
            Node<E> current = queue.remove();
            // Record its value.
            values.add(current.value);
            // Has it a left child?
            if (current.left != null) {
                // Line it up.
                queue.add(current.left);
            // End of the if block.
            }
            // Has it a right child?
            if (current.right != null) {
                // Line it up.
                queue.add(current.right);
            // End of the if block.
            }
        // End of the loop.
        }
        // Return the list.
        return values;
    // End of the method levelOrder.
    }

    // Empty the tree.
    public void clear() {
        // Forget the top box, so all boxes are dropped.
        root = null;
        // No values left.
        size = 0;
    // End of the method clear.
    }

    // Helper: height of a box, using recursion (the method calls itself).
    private int height(Node<E> node) {
        // No box?
        if (node == null) {
            // Height is zero.
            return 0;
        // End of the if block.
        }
        // One for this box plus the taller side.
        return 1 + Math.max(height(node.left), height(node.right));
    // End of the method height.
    }

    // Helper for left, self, right order.
    private void inOrder(Node<E> node, List<E> values) {
        // Only if there is a box.
        if (node != null) {
            // First visit the left side.
            inOrder(node.left, values);
            // Then record this value.
            values.add(node.value);
            // Then visit the right side.
            inOrder(node.right, values);
        // End of the if block.
        }
    // End of the method inOrder.
    }

    // Helper for self, left, right order.
    private void preOrder(Node<E> node, List<E> values) {
        // Only if there is a box.
        if (node != null) {
            // Record this value first.
            values.add(node.value);
            // Then the left side.
            preOrder(node.left, values);
            // Then the right side.
            preOrder(node.right, values);
        // End of the if block.
        }
    // End of the method preOrder.
    }

    // Helper for left, right, self order.
    private void postOrder(Node<E> node, List<E> values) {
        // Only if there is a box.
        if (node != null) {
            // Left side first.
            postOrder(node.left, values);
            // Then right side.
            postOrder(node.right, values);
            // Then record this value.
            values.add(node.value);
        // End of the if block.
        }
    // End of the method postOrder.
    }
// End of the class BinarySearchTree.
}
