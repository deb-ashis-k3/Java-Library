// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Condition from Java so we can use it here.
import java.util.concurrent.locks.Condition;

// A Handoff is one pending exchange of an item between two threads (workers running at the same time); E is a generic, the item type.
final class Handoff<E> {
    // The item being handed over.
    E item;
    // Becomes true when the exchange has happened.
    boolean done;
    // A Condition is a bell that can wake the sleeping thread.
    final Condition signal;

    // Constructor (the object maker).
    Handoff(E item, Condition signal) {
        // Store the item.
        this.item = item;
        // Store the bell (may be null if nobody will wait).
        this.signal = signal;
    // End of the method Handoff.
    }

    // Mark the exchange as finished.
    void complete() {
        // Set the finished flag.
        done = true;
        // If someone is waiting on a bell...
        if (signal != null) {
            // ...ring it to wake them up.
            signal.signal();
        // End of the if block.
        }
    // End of the method complete.
    }

    // Wait in line until our exchange finishes; line is the queue and node is our spot; the caller should already hold the lock.
    static <E> boolean await(NodeDeque<Handoff<E>> line, NodeDeque.Node<Handoff<E>> node, boolean timed, long nanos)
            // InterruptedException means someone may ask the waiting thread to stop.
            throws InterruptedException {
        // Get our handoff from our spot in line.
        Handoff<E> handoff = node.item;
        // Keep waiting (a loop) until it is done.
        while (!handoff.done) {
            // If there is a time limit and it has run out...
            if (timed && nanos <= 0) {
                // ...leave the line...
                line.remove(node);
                // ...and report failure.
                return false;
            // End of the if block.
            }
            // "try" lets us react if we are interrupted while sleeping.
            try {
                // If there is a time limit...
                if (timed) {
                    // ...sleep at most that long and keep the time that is left.
                    nanos = handoff.signal.awaitNanos(nanos);
                // Otherwise...
                } else {
                    // ...sleep until the bell rings.
                    handoff.signal.await();
                // End of the else block.
                }
            // Someone interrupted our sleep.
            } catch (InterruptedException exception) {
                // If the exchange had not happened yet...
                if (!handoff.done) {
                    // ...leave the line...
                    line.remove(node);
                    // ...and pass the interruption on to our caller.
                    throw exception;
                // End of the if block.
                }
                // It had already happened, so just keep the "interrupted" flag set for later.
                Thread.currentThread().interrupt();
            // End of the part that handles an error.
            }
        // End of the loop.
        }
        // The exchange succeeded.
        return true;
    // End of the method await.
    }
// End of the class Handoff.
}
