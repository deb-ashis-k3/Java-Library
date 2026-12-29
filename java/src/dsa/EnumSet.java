// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made AbstractSet from Java so we can use it here.
import java.util.AbstractSet;
// Borrow the ready-made Collection from Java so we can use it here.
import java.util.Collection;
// Borrow the ready-made ConcurrentModificationException from Java so we can use it here.
import java.util.ConcurrentModificationException;
// Borrow the ready-made Iterator from Java so we can use it here.
import java.util.Iterator;
// Borrow the ready-made NoSuchElementException from Java so we can use it here.
import java.util.NoSuchElementException;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;

// A set (no repeats) for enum values. An enum is a fixed list of names, like the days of the week. <E> is a generic: the particular enum type.
public final class EnumSet<E extends Enum<E>> extends AbstractSet<E>
        // It can be copied (Cloneable) and saved to a file (Serializable).
        implements Cloneable, Serializable {
    // A version number used when saving.
    private static final long serialVersionUID = 1L;

    // Which enum this set holds.
    private final Class<E> elementType;
    // An array (numbered row of boxes) of all the enum's values, in order.
    private final E[] constants;
    // The set stored as bits: each long number holds 64 on/off switches, one per value.
    private final long[] words;
    // How many values are switched on now.
    private int size;
    // Counts changes, so a loop can notice the set changed under it. It is not saved (transient).
    private transient int modCount;

    // Private builder: make an empty set for one enum type.
    private EnumSet(Class<E> elementType) {
        // Store the type, raising an error if it is null (nothing).
        this.elementType = Objects.requireNonNull(elementType, "Enum type cannot be null");
        // Get all the values of that enum.
        constants = elementType.getEnumConstants();
        // A null result means this is not really an enum.
        if (constants == null) {
            // Raise an error.
            throw new ClassCastException(elementType.getName() + " is not an enum type");
        // End of the if block.
        }
        // Make enough longs: divide the count by 64, rounding up (>>> 6 divides by 64).
        words = new long[(constants.length + 63) >>> 6];
    // End of the method EnumSet.
    }

    // noneOf makes an empty set.
    public static <E extends Enum<E>> EnumSet<E> noneOf(Class<E> elementType) {
        // Use the private builder.
        return new EnumSet<>(elementType);
    // End of the method noneOf.
    }

    // allOf makes a set containing every value.
    public static <E extends Enum<E>> EnumSet<E> allOf(Class<E> elementType) {
        // Start empty.
        EnumSet<E> result = noneOf(elementType);
        // A loop: go through every value.
        for (E constant : result.constants) {
            // Switch it on.
            result.add(constant);
        // End of the loop.
        }
        // Give back the full set.
        return result;
    // End of the method allOf.
    }

    // of makes a set with one value.
    public static <E extends Enum<E>> EnumSet<E> of(E value) {
        // Make an empty set of that value's enum.
        EnumSet<E> result = noneOf(enumType(value));
        // Add the value.
        result.add(value);
        // Give back the set.
        return result;
    // End of the method of.
    }

    // Tells Java not to warn about the "..." generic list below; it is used safely.
    @SafeVarargs
    // of with many values: E... means any number of extra values.
    public static <E extends Enum<E>> EnumSet<E> of(E first, E... rest) {
        // Start with the first value.
        EnumSet<E> result = of(first);
        // Go through the others.
        for (E value : rest) {
            // Add each one.
            result.add(value);
        // End of the loop.
        }
        // Give back the set.
        return result;
    // End of the method of.
    }

    // range makes a set of every value from one to another, both included.
    public static <E extends Enum<E>> EnumSet<E> range(E from, E to) {
        // Start with the first end.
        EnumSet<E> result = of(from);
        // Is the start listed after the end?
        if (from.compareTo(to) > 0) {
            // That is backwards, so raise an error.
            throw new IllegalArgumentException(from + " > " + to);
        // End of the if block.
        }
        // Visit every position between them; ordinal() is a value's position number.
        for (int i = from.ordinal(); i <= to.ordinal(); i++) {
            // Add the value at that position.
            result.add(result.constants[i]);
        // End of the loop.
        }
        // Give back the set.
        return result;
    // End of the method range.
    }

    // complementOf makes the opposite set: everything the source does not have.
    public static <E extends Enum<E>> EnumSet<E> complementOf(EnumSet<E> source) {
        // Start with a copy.
        EnumSet<E> result = source.clone();
        // Go through each long of bits.
        for (int i = 0; i < result.words.length; i++) {
            // ~ flips every switch: on becomes off and off becomes on.
            result.words[i] = ~result.words[i];
        // End of the loop.
        }
        // If the last long has spare switches that match no value...
        if ((result.constants.length & 63) != 0 && result.words.length > 0) {
            // ...switch those spares off again.
            result.words[result.words.length - 1] &= (1L << (result.constants.length & 63)) - 1;
        // End of the if block.
        }
        // The new count is all values minus the old count.
        result.size = result.constants.length - source.size;
        // Note that the set changed.
        result.modCount++;
        // Give back the opposite set.
        return result;
    // End of the method complementOf.
    }

    // copyOf another EnumSet.
    public static <E extends Enum<E>> EnumSet<E> copyOf(EnumSet<E> source) {
        // Just clone (copy) it.
        return source.clone();
    // End of the method copyOf.
    }

    // copyOf any collection of enum values.
    public static <E extends Enum<E>> EnumSet<E> copyOf(Collection<E> source) {
        // Is it already an EnumSet?
        if (source instanceof EnumSet<?>) {
            // Silence a warning about the type change on the next line.
            @SuppressWarnings("unchecked")
            // Treat it as an EnumSet.
            EnumSet<E> enumSource = (EnumSet<E>) source;
            // Copy it directly.
            return enumSource.clone();
        // End of the if block.
        }
        // Otherwise, if it is empty...
        if (source.isEmpty()) {
            // ...we cannot tell which enum it is, so raise an error.
            throw new IllegalArgumentException("Collection is empty");
        // End of the if block.
        }
        // Take one item to learn the enum type.
        E first = source.iterator().next();
        // Make a set holding it.
        EnumSet<E> result = of(first);
        // Add all the rest.
        result.addAll(source);
        // Give back the set.
        return result;
    // End of the method copyOf.
    }

    // @Override means this replaces a parent's method.
    @Override
    // size tells how many values are in the set.
    public int size() {
        // Return the stored count.
        return size;
    // End of the method size.
    }

    // Replaces the parent's version.
    @Override
    // contains asks: is this value in the set?
    public boolean contains(Object value) {
        // If it is not an enum value at all...
        if (!(value instanceof Enum<?>)) {
            // ...the answer is no.
            return false;
        // End of the if block.
        }
        // Treat it as an enum value.
        Enum<?> constant = (Enum<?>) value;
        // Does it belong to a different enum?
        if (constant.getDeclaringClass() != elementType) {
            // Then it is not here.
            return false;
        // End of the if block.
        }
        // Get its position number.
        int ordinal = constant.ordinal();
        // Find its long (position / 64) and test its switch; 1L << n is a number with only switch n on.
        return (words[ordinal >>> 6] & (1L << ordinal)) != 0;
    // End of the method contains.
    }

    // Replaces the parent's version.
    @Override
    // add puts a value into the set.
    public boolean add(E value) {
        // Refuse null.
        Objects.requireNonNull(value, "Enum value cannot be null");
        // Is it from the wrong enum?
        if (value.getDeclaringClass() != elementType) {
            // Raise an error naming that type.
            throw new ClassCastException(value.getDeclaringClass().getName());
        // End of the if block.
        }
        // Its position number.
        int ordinal = value.ordinal();
        // A number with only that value's switch on.
        long mask = 1L << ordinal;
        // Which long holds the switch.
        int word = ordinal >>> 6;
        // Is the switch already on?
        if ((words[word] & mask) != 0) {
            // Then nothing changes; answer false.
            return false;
        // End of the if block.
        }
        // Switch it on (|= turns bits on).
        words[word] |= mask;
        // One more value.
        size++;
        // Note the change.
        modCount++;
        // Answer true: it was added.
        return true;
    // End of the method add.
    }

    // Replaces the parent's version.
    @Override
    // remove takes a value out.
    public boolean remove(Object value) {
        // If it is not in the set...
        if (!contains(value)) {
            // ...answer false.
            return false;
        // End of the if block.
        }
        // Get its position number.
        int ordinal = ((Enum<?>) value).ordinal();
        // Switch it off (&= ~ turns one bit off).
        words[ordinal >>> 6] &= ~(1L << ordinal);
        // One value fewer.
        size--;
        // Note the change.
        modCount++;
        // Answer true: it was removed.
        return true;
    // End of the method remove.
    }

    // Replaces the parent's version.
    @Override
    // clear empties the set.
    public void clear() {
        // Only do work if there is something in it.
        if (size != 0) {
            // Set every long to 0: all switches off.
            java.util.Arrays.fill(words, 0L);
            // The count is now zero.
            size = 0;
            // Note the change.
            modCount++;
        // End of the if block.
        }
    // End of the method clear.
    }

    // Replaces the parent's version.
    @Override
    // An iterator hands out the values one at a time, in enum order.
    public Iterator<E> iterator() {
        // Make a new iterator, written right here.
        return new Iterator<E>() {
            // The next position to start looking from.
            private int cursor;
            // Position of the value just handed out; -1 means none.
            private int lastReturned = -1;
            // Remember the change count when we started.
            private int expectedModCount = modCount;

            // Replaces the iterator's version.
            @Override
            // hasNext asks: is there another value?
            public boolean hasNext() {
                // Yes if a switched-on position exists at or after the cursor.
                return findNext(cursor) < constants.length;
            // End of the method hasNext.
            }

            // Replaces the iterator's version.
            @Override
            // next hands out the following value.
            public E next() {
                // Make sure nobody else changed the set.
                checkForModification();
                // Jump to the next switched-on position.
                cursor = findNext(cursor);
                // Past the end?
                if (cursor >= constants.length) {
                    // Raise an error: nothing left.
                    throw new NoSuchElementException();
                // End of the if block.
                }
                // Remember which one we are handing out.
                lastReturned = cursor;
                // Give that value, then move the cursor one step (cursor++).
                return constants[cursor++];
            // End of the method next.
            }

            // Replaces the iterator's version.
            @Override
            // remove deletes the value just handed out.
            public void remove() {
                // Make sure nobody else changed the set.
                checkForModification();
                // Nothing handed out yet, or already removed?
                if (lastReturned < 0) {
                    // Raise an error.
                    throw new IllegalStateException();
                // End of the if block.
                }
                // Remove it from the outer set.
                EnumSet.this.remove(constants[lastReturned]);
                // Forget it, so it cannot be removed twice.
                lastReturned = -1;
                // We made this change ourselves, so update our expected count.
                expectedModCount++;
            // End of the method remove.
            }

            // Helper: find the first switched-on position from start.
            private int findNext(int start) {
                // Begin at start.
                int index = start;
                // Keep looking while still inside the enum.
                while (index < constants.length) {
                    // Is this switch on?
                    if ((words[index >>> 6] & (1L << index)) != 0) {
                        // break stops the loop: found it.
                        break;
                    // End of the if block.
                    }
                    // Otherwise try the next position.
                    index++;
                // End of the loop.
                }
                // Give the position (equal to the length if none).
                return index;
            // End of the method findNext.
            }

            // Helper: detect outside changes.
            private void checkForModification() {
                // Did the change count move?
                if (expectedModCount != modCount) {
                    // Raise an error, because looping would be unreliable.
                    throw new ConcurrentModificationException();
                // End of the if block.
                }
            // End of the method checkForModification.
            }
        // End of this small class that was written in place.
        };
    // End of the method iterator.
    }

    // Replaces the parent's version.
    @Override
    // clone makes a separate copy of the set.
    public EnumSet<E> clone() {
        // Start with an empty set of the same enum.
        EnumSet<E> copy = new EnumSet<>(elementType);
        // Copy all the bits across.
        System.arraycopy(words, 0, copy.words, 0, words.length);
        // Copy the count.
        copy.size = size;
        // Give back the copy.
        return copy;
    // End of the method clone.
    }

    // Helper: find which enum a value belongs to.
    private static <E extends Enum<E>> Class<E> enumType(E value) {
        // Refuse null.
        Objects.requireNonNull(value, "Enum value cannot be null");
        // Ask the value for its enum type.
        Class<E> type = value.getDeclaringClass();
        // Give it back.
        return type;
    // End of the method enumType.
    }
// End of the class EnumSet.
}
