// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// Our own list where each item links to both its neighbours. E is a generic, a stand-in for any item type; Iterable lets for-loops walk it.
public class DoublyLinkedList<E> implements Iterable<E> {
    // A Node is one link of the chain.
    private static final class Node<E> {
        // The item held here.
        private E value;
        // Link to the node before.
        private Node<E> previous;
        // Link to the node after.
        private Node<E> next;

        // Builds a node around an item.
        private Node(E value) {
            // Store the item.
            this.value = value;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The first node.
    private Node<E> head;
    // The last node.
    private Node<E> tail;
    // How many items are in the list.
    private int size;

    // Tells the number of items.
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // Is the list empty?
    public boolean isEmpty() {
        // Yes if the count is zero.
        return size == 0;
    // End of the method isEmpty.
    }

    // Adds an item at the front.
    public void addFirst(E value) {
        // Make a new node.
        Node<E> node = new Node<>(value);
        // The old first node comes after it.
        node.next = head;
        // If the list was empty...
        if (head == null) {
            // the new node is also the last.
            tail = node;
        // Otherwise...
        } else {
            // the old first node points back to the new one.
            head.previous = node;
        // End of the else block.
        }
        // The new node is now first.
        head = node;
        // One more item.
        size++;
    // End of the method addFirst.
    }

    // Adds an item at the end.
    public void addLast(E value) {
        // Make a new node.
        Node<E> node = new Node<>(value);
        // The old last node comes before it.
        node.previous = tail;
        // If the list was empty...
        if (tail == null) {
            // the new node is also the first.
            head = node;
        // Otherwise...
        } else {
            // the old last node points forward to it.
            tail.next = node;
        // End of the else block.
        }
        // The new node is now last.
        tail = node;
        // One more item.
        size++;
    // End of the method addLast.
    }

    // Inserts an item at a position (counting from 0).
    public void add(int index, E value) {
        // The position must be from 0 to size.
        if (index < 0 || index > size) {
            // Otherwise report an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
        // At the very front?
        if (index == 0) {
            // Use addFirst.
            addFirst(value);
        // At the very end?
        } else if (index == size) {
            // Use addLast.
            addLast(value);
        // Somewhere in the middle...
        } else {
            // find the node now at that position.
            Node<E> next = nodeAt(index);
            // Make the new node.
            Node<E> node = new Node<>(value);
            // It points back to the earlier neighbour.
            node.previous = next.previous;
            // It points forward to the node it pushes along.
            node.next = next;
            // The earlier neighbour now points to the new node.
            next.previous.next = node;
            // The later node now points back to it.
            next.previous = node;
            // One more item.
            size++;
        // End of the else block.
        }
    // End of the method add.
    }

    // Looks at the first item.
    public E getFirst() {
        // Fail if the list is empty.
        ensureNotEmpty();
        // Return it.
        return head.value;
    // End of the method getFirst.
    }

    // Looks at the last item.
    public E getLast() {
        // Fail if the list is empty.
        ensureNotEmpty();
        // Return it.
        return tail.value;
    // End of the method getLast.
    }

    // Gets the item at a position.
    public E get(int index) {
        // Find its node and return the item.
        return nodeAt(index).value;
    // End of the method get.
    }

    // Replaces the item at a position.
    public E set(int index, E value) {
        // Find the node.
        Node<E> node = nodeAt(index);
        // Remember the old item.
        E previous = node.value;
        // Put in the new one.
        node.value = value;
        // Return the old one.
        return previous;
    // End of the method set.
    }

    // Removes and returns the first item.
    public E removeFirst() {
        // Fail if the list is empty.
        ensureNotEmpty();
        // Remember the item.
        E value = head.value;
        // The second node becomes first.
        head = head.next;
        // If nothing is left...
        if (head == null) {
            // there is no last node either.
            tail = null;
        // Otherwise...
        } else {
            // cut the link back to the removed node.
            head.previous = null;
        // End of the else block.
        }
        // One item less.
        size--;
        // Return the removed item.
        return value;
    // End of the method removeFirst.
    }

    // Removes and returns the last item.
    public E removeLast() {
        // Fail if the list is empty.
        ensureNotEmpty();
        // Remember the item.
        E value = tail.value;
        // The node before becomes last.
        tail = tail.previous;
        // If nothing is left...
        if (tail == null) {
            // there is no first node either.
            head = null;
        // Otherwise...
        } else {
            // cut the link to the removed node.
            tail.next = null;
        // End of the else block.
        }
        // One item less.
        size--;
        // Return the removed item.
        return value;
    // End of the method removeLast.
    }

    // Removes the item at a position. Careful: in a list of numbers (Integer), remove(5) picks this one (position 5), not the value 5.
    public E remove(int index) {
        // Find the node.
        Node<E> node = nodeAt(index);
        // Is it the first?
        if (node.previous == null) {
            // Use removeFirst.
            return removeFirst();
        // End of the if block.
        }
        // Is it the last?
        if (node.next == null) {
            // Use removeLast.
            return removeLast();
        // End of the if block.
        }
        // The node before now skips over this one.
        node.previous.next = node.next;
        // The node after points back past it.
        node.next.previous = node.previous;
        // One item less.
        size--;
        // Return the removed item.
        return node.value;
    // End of the method remove.
    }

    // Is the value in the list?
    public boolean contains(E value) {
        // Yes if a position is found.
        return indexOf(value) >= 0;
    // End of the method contains.
    }

    // Finds the first position of a value.
    public int indexOf(E value) {
        // Start counting at 0.
        int index = 0;
        // Loop (repeat) along the chain.
        for (Node<E> current = head; current != null; current = current.next) {
            // Equal (null-safe)?
            if (Objects.equals(current.value, value)) {
                // Return its position.
                return index;
            // End of the if block.
            }
            // Count the next position.
            index++;
        // End of the loop.
        }
        // -1 means not found.
        return -1;
    // End of the method indexOf.
    }

    // Removes the first matching value.
    public boolean remove(E value) {
        // Find where it is.
        int index = indexOf(value);
        // If not found...
        if (index < 0) {
            // say false.
            return false;
        // End of the if block.
        }
        // Remove by position.
        remove(index);
        // Say true.
        return true;
    // End of the method remove.
    }

    // Empties the list.
    public void clear() {
        // Forget both ends, so all nodes are dropped.
        head = tail = null;
        // No items.
        size = 0;
    // End of the method clear.
    }

    // This replaces the method promised by Iterable.
    @Override
    // Gives an iterator, a helper that hands out items one by one.
    public Iterator<E> iterator() {
        // Make one right here, without naming its class.
        return new Iterator<E>() {
            // It starts at the first node.
            private Node<E> current = head;

            // This replaces a promised method.
            @Override
            // Is there another item?
            public boolean hasNext() {
                // Yes if the current node exists.
                return current != null;
            // End of the method hasNext.
            }

            // This replaces a promised method.
            @Override
            // Gives the next item.
            public E next() {
                // If none are left...
                if (!hasNext()) {
                    // report an error.
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Read the item.
                E value = current.value;
                // Step to the next node.
                current = current.next;
                // Return the item.
                return value;
            // End of the method next.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Helper that finds the node at a position.
    private Node<E> nodeAt(int index) {
        // The position must be from 0 to size-1.
        if (index < 0 || index >= size) {
            // Otherwise report an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
        // If it is in the first half, start from the front.
        if (index < size / 2) {
            // Begin at the first node.
            Node<E> current = head;
            // Step forward until we reach it.
            for (int i = 0; i < index; i++) {
                // Move to the next node.
                current = current.next;
            // End of the loop.
            }
            // Return it.
            return current;
        // End of the if block.
        }
        // Otherwise start at the end.
        Node<E> current = tail;
        // Step backward until we reach it.
        for (int i = size - 1; i > index; i--) {
            // Move to the previous node.
            current = current.previous;
        // End of the loop.
        }
        // Return it.
        return current;
    // End of the method nodeAt.
    }

    // Helper that guards against an empty list.
    private void ensureNotEmpty() {
        // If empty...
        if (isEmpty()) {
            // report an error.
            throw new NoSuchElementException("List is empty");
        // End of the if block.
        }
    // End of the method ensureNotEmpty.
    }
// End of the class DoublyLinkedList.
}
