// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made MethodHandles from Java so we can use it here.
import java.lang.invoke.MethodHandles;
// Borrow the ready-made VarHandle from Java so we can use it here.
import java.lang.invoke.VarHandle;
// Borrow the ready-made AbstractQueue from Java so we can use it here.
import java.util.AbstractQueue;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made AtomicReference from Java so we can use it here.
import java.util.concurrent.atomic.AtomicReference;

// A queue (first in, first out) that many threads (workers running at once) can share without locks. E is a generic: any item type.
public class ConcurrentLinkedQueue<E> extends AbstractQueue<E> implements Serializable {
    // A version number Java checks when loading saved data.
    private static final long serialVersionUID = 1L;

    // A Node is one box in the chain.
    private static final class Node<E> {
        // A special handle to change "item" safely in one step.
        private static final VarHandle ITEM;
        // A handle to change "next" safely in one step.
        private static final VarHandle NEXT;

        // This block runs once, when the class is first loaded.
        static {
            // try: run this and be ready for an error.
            try {
                // A tool for finding fields inside this class.
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                // Get the handle for "item".
                ITEM = lookup.findVarHandle(Node.class, "item", Object.class);
                // Get the handle for "next".
                NEXT = lookup.findVarHandle(Node.class, "next", Node.class);
            // If Java could not find the fields...
            } catch (ReflectiveOperationException exception) {
                // ...stop the program from using this class by throwing an error.
                throw new ExceptionInInitializerError(exception);
            // End of the part that handles an error.
            }
        // End of this block.
        }

        // The item; "volatile" means all threads see changes right away.
        private volatile E item;
        // The next box, also visible to all threads.
        private volatile Node<E> next;

        // A constructor builds a box.
        private Node(E item) {
            // Store the item.
            this.item = item;
        // End of the method Node.
        }

        // Try to take the item out of this box.
        private boolean claim(E expected) {
            // compareAndSet: set it to null only if it is still the expected item, so only one thread wins.
            return ITEM.compareAndSet(this, expected, null);
        // End of the method claim.
        }

        // Try to change the next link.
        private boolean replaceNext(Node<E> expected, Node<E> replacement) {
            // Change it only if it still points where we expect.
            return NEXT.compareAndSet(this, expected, replacement);
        // End of the method replaceNext.
        }
    // End of the class Node.
    }

    // The front marker; an AtomicReference is a box that can be swapped safely.
    private final transient AtomicReference<Node<E>> head;
    // A pointer to the back, or close to it.
    private final transient AtomicReference<Node<E>> tail;

    // Build an empty queue.
    public ConcurrentLinkedQueue() {
        // A sentinel is an empty placeholder box that makes the code simpler.
        Node<E> sentinel = new Node<>(null);
        // The front starts at the sentinel.
        head = new AtomicReference<>(sentinel);
        // So does the back.
        tail = new AtomicReference<>(sentinel);
    // End of the method ConcurrentLinkedQueue.
    }

    // Build a queue from a collection.
    public ConcurrentLinkedQueue(Collection<? extends E> collection) {
        // First make it empty.
        this();
        // A loop repeats code: visit each item.
        for (E element : collection) {
            // Add it.
            offer(element);
        // End of the loop.
        }
    // End of the method ConcurrentLinkedQueue.
    }

    // @Override means we are replacing a method promised by a parent type.
    @Override
    // Add an item at the back.
    public boolean offer(E element) {
        // Make its box; null (nothing) is not allowed.
        Node<E> node = new Node<>(Objects.requireNonNull(element));
        // Keep trying until it works.
        while (true) {
            // Read the back pointer.
            Node<E> last = tail.get();
            // See if something is already after it.
            Node<E> next = last.next;
            // Is the back pointer behind?
            if (next != null) {
                // Help move it forward.
                tail.compareAndSet(last, next);
            // Otherwise try to hook our box on; this works only if nobody beat us.
            } else if (last.replaceNext(null, node)) {
                // Move the back pointer to our box.
                tail.compareAndSet(last, node);
                // true: added.
                return true;
            // End of the else-if block.
            }
        // End of the loop.
        }
    // End of the method offer.
    }

    // This replaces a promised method.
    @Override
    // Take the oldest item out.
    public E poll() {
        // Keep trying until it works.
        while (true) {
            // Read the placeholder at the front.
            Node<E> sentinel = head.get();
            // The first real box is after it.
            Node<E> first = sentinel.next;
            // Nothing there?
            if (first == null) {
                // The queue is empty.
                return null;
            // End of the if block.
            }
            // Read its item.
            E item = first.item;
            // Was it already taken?
            if (item == null) {
                // Move the front past this box.
                head.compareAndSet(sentinel, first);
            // Otherwise try to claim the item for ourselves.
            } else if (first.claim(item)) {
                // The claimed box becomes the new placeholder.
                head.compareAndSet(sentinel, first);
                // Give back the item.
                return item;
            // End of the else-if block.
            }
        // End of the loop.
        }
    // End of the method poll.
    }

    // This replaces a promised method.
    @Override
    // Look at the oldest item without removing it.
    public E peek() {
        // Walk the boxes from the front.
        for (Node<E> node = head.get().next; node != null; node = node.next) {
            // Read the item.
            E item = node.item;
            // Still there?
            if (item != null) {
                // Return it.
                return item;
            // End of the if block.
            }
        // End of the loop.
        }
        // Nothing found.
        return null;
    // End of the method peek.
    }

    // This replaces a promised method.
    @Override
    // Is the queue empty?
    public boolean isEmpty() {
        // Yes if there is nothing to peek at.
        return peek() == null;
    // End of the method isEmpty.
    }

    // This replaces a promised method.
    @Override
    // Count the items; this walks the whole chain.
    public int size() {
        // Start at zero.
        int count = 0;
        // Visit each box.
        for (Node<E> node = head.get().next; node != null && count < Integer.MAX_VALUE; node = node.next) {
            // Does it still hold an item?
            if (node.item != null) {
                // Count it.
                count++;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give the count (it may be slightly old if threads are busy).
        return count;
    // End of the method size.
    }

    // This replaces a promised method.
    @Override
    // Remove one matching item.
    public boolean remove(Object value) {
        // null is never stored.
        if (value == null) {
            // Nothing removed.
            return false;
        // End of the if block.
        }
        // Keep track of the box behind us.
        Node<E> previous = head.get();
        // Walk the chain, moving both pointers together.
        for (Node<E> node = previous.next; node != null; previous = node, node = node.next) {
            // Read the item.
            E item = node.item;
            // Does it match, and can we claim it?
            if (item != null && value.equals(item) && node.claim(item)) {
                // Cut the emptied box out.
                unlink(previous, node);
                // Removed.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return false;
    // End of the method remove.
    }

    // Helper: skip over an emptied box.
    private void unlink(Node<E> previous, Node<E> node) {
        // Find the box after it.
        Node<E> next = node.next;
        // Never cut the last box, so new items can still be added there.
        if (next != null) {
            // Make the previous box point past it.
            previous.replaceNext(node, next);
        // End of the if block.
        }
    // End of the method unlink.
    }

    // This replaces a promised method.
    @Override
    // Give an iterator: a finger that visits items one at a time.
    public Iterator<E> iterator() {
        // Create it right here.
        return new Iterator<E>() {
            // The box before the next one.
            private Node<E> nextPrevious;
            // The next box to give.
            private Node<E> nextNode;
            // The next item, saved early in case another thread takes it.
            private E nextItem;
            // The box before the last one given.
            private Node<E> lastPrevious;
            // The last box given.
            private Node<E> lastNode;

            // This block runs when the iterator is created.
            {
                // Find the first item.
                advance(head.get());
            // End of this block.
            }

            // Helper: find the next box that still has an item.
            private void advance(Node<E> from) {
                // Remember the box we start from.
                Node<E> previous = from;
                // Walk forward.
                for (Node<E> node = from.next; node != null; previous = node, node = node.next) {
                    // Read the item.
                    E item = node.item;
                    // Is there one?
                    if (item != null) {
                        // Save the box before it.
                        nextPrevious = previous;
                        // Save its box.
                        nextNode = node;
                        // Save its item.
                        nextItem = item;
                        // Stop searching.
                        return;
                    // End of the if block.
                    }
                // End of the loop.
                }
                // No more boxes.
                nextNode = null;
                // No more items.
                nextItem = null;
            // End of the method advance.
            }

            // This replaces a promised method.
            @Override
            // Is there another item?
            public boolean hasNext() {
                // Yes if we saved a box.
                return nextNode != null;
            // End of the method hasNext.
            }

            // This replaces a promised method.
            @Override
            // Give the next item.
            public E next() {
                // Nothing left?
                if (nextNode == null) {
                    // Throw an error (stop and complain).
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Take the saved item.
                E item = nextItem;
                // Remember the box before it.
                lastPrevious = nextPrevious;
                // Remember its box.
                lastNode = nextNode;
                // Get ready for the following one.
                advance(nextNode);
                // Give the item.
                return item;
            // End of the method next.
            }

            // This replaces a promised method.
            @Override
            // Remove the item given out last.
            public void remove() {
                // Was there none?
                if (lastNode == null) {
                    // Throw an error.
                    throw new IllegalStateException();
                // End of the if block.
                }
                // Read what is in that box now.
                E item = lastNode.item;
                // Still there and we can claim it?
                if (item != null && lastNode.claim(item)) {
                    // Cut the box out.
                    unlink(lastPrevious, lastNode);
                // End of the if block.
                }
                // It cannot be removed twice.
                lastNode = null;
            // End of the method remove.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Java calls this when saving: save a simple stand-in instead.
    private Object writeReplace() {
        // The stand-in holds the items.
        return new Proxy(toArray());
    // End of the method writeReplace.
    }

    // The stand-in class used only for saving.
    private static final class Proxy implements Serializable {
        // Version number for saving.
        private static final long serialVersionUID = 1L;
        // The saved items.
        private final Object[] items;

        // Build the stand-in.
        private Proxy(Object[] items) {
            // Keep the items.
            this.items = items;
        // End of the method Proxy.
        }

        // Java calls this after loading, to rebuild the queue.
        private Object readResolve() {
            // Make a new queue from the saved items.
            return new ConcurrentLinkedQueue<Object>(java.util.Arrays.asList(items));
        // End of the method readResolve.
        }
    // End of the class Proxy.
    }
// End of the class ConcurrentLinkedQueue.
}
