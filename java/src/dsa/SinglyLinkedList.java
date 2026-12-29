// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// A list made of linked boxes, each pointing only to the next; E is a generic, a stand-in for the item type. "Iterable" lets you loop over it.
public class SinglyLinkedList<E> implements Iterable<E> {
    // A Node is one box in the chain.
    private static final class Node<E> {
        // The item inside.
        private E value;
        // An arrow to the next box.
        private Node<E> next;

        // Constructor (setup code) for a box.
        private Node(E value) {
            // Put the item in.
            this.value = value;
        // End of the method Node.
        }
    // End of the class Node.
    }

    // The first box.
    private Node<E> head;
    // The last box.
    private Node<E> tail;
    // How many boxes.
    private int size;

    // How many items?
    public int size() {
        // Return the count.
        return size;
    // End of the method size.
    }

    // Is the list empty?
    public boolean isEmpty() {
        // True when the count is 0.
        return size == 0;
    // End of the method isEmpty.
    }

    // Add an item at the front.
    public void addFirst(E value) {
        // Make a new box.
        Node<E> node = new Node<>(value);
        // Point it at the old first box.
        node.next = head;
        // It is now the first.
        head = node;
        // If the list was empty...
        if (tail == null) {
            // ...it is also the last.
            tail = node;
        // End of the if block.
        }
        // Count it.
        size++;
    // End of the method addFirst.
    }

    // Add an item at the end.
    public void addLast(E value) {
        // Make a new box.
        Node<E> node = new Node<>(value);
        // If the list is empty...
        if (tail == null) {
            // ...the box is both first and last.
            head = tail = node;
        // Otherwise...
        } else {
            // ...link the old last box to it,
            tail.next = node;
            // and make it the last.
            tail = node;
        // End of the else block.
        }
        // Count it.
        size++;
    // End of the method addLast.
    }

    // Add an item at a position (index 0 is the first).
    public void add(int index, E value) {
        // A position below 0 or past the end is invalid...
        if (index < 0 || index > size) {
            // ...so throw an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
        // At the start?
        if (index == 0) {
            // Use addFirst.
            addFirst(value);
        // At the very end?
        } else if (index == size) {
            // Use addLast.
            addLast(value);
        // Somewhere in the middle:
        } else {
            // find the box just before the spot,
            Node<E> previous = nodeAt(index - 1);
            // make a new box,
            Node<E> node = new Node<>(value);
            // point it at the box after,
            node.next = previous.next;
            // point the earlier box at it,
            previous.next = node;
            // and count it.
            size++;
        // End of the else block.
        }
    // End of the method add.
    }

    // Get the first item.
    public E getFirst() {
        // Fail if the list is empty.
        ensureNotEmpty();
        // Return it.
        return head.value;
    // End of the method getFirst.
    }

    // Get the last item.
    public E getLast() {
        // Fail if empty.
        ensureNotEmpty();
        // Return it.
        return tail.value;
    // End of the method getLast.
    }

    // Get the item at a position.
    public E get(int index) {
        // Find that box and return its item.
        return nodeAt(index).value;
    // End of the method get.
    }

    // Replace the item at a position.
    public E set(int index, E value) {
        // Find the box.
        Node<E> node = nodeAt(index);
        // Keep the old item.
        E previous = node.value;
        // Put in the new one.
        node.value = value;
        // Return the old one.
        return previous;
    // End of the method set.
    }

    // Remove and return the first item.
    public E removeFirst() {
        // Fail if empty.
        ensureNotEmpty();
        // Keep the item.
        E value = head.value;
        // The second box becomes first.
        head = head.next;
        // If the list is now empty...
        if (head == null) {
            // ...there is no last box either.
            tail = null;
        // End of the if block.
        }
        // One fewer.
        size--;
        // Return the item.
        return value;
    // End of the method removeFirst.
    }

    // Remove and return the last item.
    public E removeLast() {
        // Fail if empty.
        ensureNotEmpty();
        // If there is only one box...
        if (size == 1) {
            // ...removing the first does the job.
            return removeFirst();
        // End of the if block.
        }
        // Find the box before the last (this means walking the list).
        Node<E> previous = nodeAt(size - 2);
        // Keep the last item.
        E value = tail.value;
        // Cut the link.
        previous.next = null;
        // That box is now last.
        tail = previous;
        // One fewer.
        size--;
        // Return the item.
        return value;
    // End of the method removeLast.
    }

    // Remove the item at a position.
    public E remove(int index) {
        // Check the position is valid.
        checkElementIndex(index);
        // Position 0?
        if (index == 0) {
            // Use removeFirst.
            return removeFirst();
        // End of the if block.
        }
        // Find the box before it.
        Node<E> previous = nodeAt(index - 1);
        // The box to remove.
        Node<E> removed = previous.next;
        // Skip over it.
        previous.next = removed.next;
        // If it was the last box...
        if (removed == tail) {
            // ...the earlier one is now last.
            tail = previous;
        // End of the if block.
        }
        // One fewer.
        size--;
        // Return its item.
        return removed.value;
    // End of the method remove.
    }

    // Is the value in the list?
    public boolean contains(E value) {
        // Yes if a position is found.
        return indexOf(value) >= 0;
    // End of the method contains.
    }

    // Find the first position of a value.
    public int indexOf(E value) {
        // Start counting at 0.
        int index = 0;
        // Loop (repeat) along the boxes.
        for (Node<E> current = head; current != null; current = current.next) {
            // "equals" compares safely, even with null.
            if (Objects.equals(current.value, value)) {
                // Found: give the position.
                return index;
            // End of the if block.
            }
            // Count up.
            index++;
        // End of the loop.
        }
        // -1 means not found.
        return -1;
    // End of the method indexOf.
    }

    // Remove the first matching value. Careful: in a list of Integers, remove(2) means position 2, not the number 2.
    public boolean remove(E value) {
        // Find it.
        int index = indexOf(value);
        // If missing...
        if (index < 0) {
            // ...say false.
            return false;
        // End of the if block.
        }
        // Remove it by position.
        remove(index);
        // Report success.
        return true;
    // End of the method remove.
    }

    // Empty the list.
    public void clear() {
        // Forget both ends, so all boxes are dropped.
        head = tail = null;
        // Count zero.
        size = 0;
    // End of the method clear.
    }

    // "@Override" means this replaces an inherited method.
    @Override
    // Give an iterator: a helper that hands out items one at a time.
    public Iterator<E> iterator() {
        // Create it right here.
        return new Iterator<E>() {
            // Start at the first box.
            private Node<E> current = head;

            // Replaces an inherited method.
            @Override
            // Any items left?
            public boolean hasNext() {
                // Yes if we have a box.
                return current != null;
            // End of the method hasNext.
            }

            // Replaces an inherited method.
            @Override
            // Give the next item.
            public E next() {
                // If none are left...
                if (!hasNext()) {
                    // ...throw an error.
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Take this box's item,
                E value = current.value;
                // step to the next box,
                current = current.next;
                // and return the item.
                return value;
            // End of the method next.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Helper: walk to the box at a position.
    private Node<E> nodeAt(int index) {
        // Check the position.
        checkElementIndex(index);
        // Start at the front.
        Node<E> current = head;
        // Step forward "index" times.
        for (int i = 0; i < index; i++) {
            // Move to the next box.
            current = current.next;
        // End of the loop.
        }
        // Return the box.
        return current;
    // End of the method nodeAt.
    }

    // Helper: check a position points at an existing item.
    private void checkElementIndex(int index) {
        // Below 0 or too big...
        if (index < 0 || index >= size) {
            // ...throw an error.
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        // End of the if block.
        }
    // End of the method checkElementIndex.
    }

    // Helper: make sure there is something to take.
    private void ensureNotEmpty() {
        // If empty...
        if (isEmpty()) {
            // ...throw an error.
            throw new NoSuchElementException("List is empty");
        // End of the if block.
        }
    // End of the method ensureNotEmpty.
    }
// End of the class SinglyLinkedList.
}
