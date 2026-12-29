// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made EmptyStackException from Java so we can use it here.
import java.util.EmptyStackException;

// A Stack is a pile like a stack of plates: the last thing put on is the first taken off. <E> is a generic, a stand-in for any item type. It reuses all of Vector.
public class Stack<E> extends Vector<E> {
    // A version number used when saving the object to a file and reading it back.
    private static final long serialVersionUID = 1L;

    // push puts an item on top. synchronized means only one thread (a helper running code) can use this stack's locked methods at a time.
    public synchronized E push(E item) {
        // Add the item to the end of the list, which is the top of the stack.
        addElement(item);
        // Give back the same item that was pushed.
        return item;
    // End of the method push.
    }

    // pop removes the top item and gives it back.
    public synchronized E pop() {
        // The top item sits at the last position, size minus 1 (positions start at 0).
        int index = size() - 1;
        // A position below 0 means the stack is empty.
        if (index < 0) {
            // Throw an error, because there is nothing to take.
            throw new EmptyStackException();
        // End of the if block.
        }
        // Remember the top item before removing it.
        E item = elementAt(index);
        // Remove the top item from the list.
        removeElementAt(index);
        // Give back the removed item.
        return item;
    // End of the method pop.
    }

    // peek looks at the top item without removing it.
    public synchronized E peek() {
        // Find the position of the top item.
        int index = size() - 1;
        // Below 0 means the stack is empty.
        if (index < 0) {
            // Throw an error, because there is nothing to look at.
            throw new EmptyStackException();
        // End of the if block.
        }
        // Give back the top item; it stays on the stack.
        return elementAt(index);
    // End of the method peek.
    }

    // empty answers: is the stack empty?
    public synchronized boolean empty() {
        // Ask the list whether it has no items.
        return isEmpty();
    // End of the method empty.
    }

    // search tells how far an item is from the top (top counts as 1).
    public synchronized int search(Object item) {
        // Find the last place the item appears, the one nearest the top.
        int index = lastIndexOf(item);
        // If found, turn the position into a distance from the top; if not found, give -1.
        return index >= 0 ? size() - index : -1;
    // End of the method search.
    }
// End of the class Stack.
}
