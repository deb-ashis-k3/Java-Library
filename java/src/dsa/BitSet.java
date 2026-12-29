// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;
// Borrow the ready-made IntStream from Java so we can use it here.
import java.util.stream.IntStream;

// BitSet: a long row of on/off switches (bits), numbered from 0. It can be copied and saved.
public class BitSet implements Cloneable, Serializable {
    // A version number Java checks when loading a saved copy.
    private static final long serialVersionUID = 1L;
    // -1 written as a long has all 64 bits switched on.
    private static final long ALL = -1L;

    // An array (row of boxes) of longs; each long is a number holding 64 switches.
    private long[] words;
    // How many boxes are needed to reach the last "on" switch.
    private int wordsInUse;

    // Makes an empty BitSet.
    public BitSet() {
        // Start with one box (64 switches).
        words = new long[1];
    // End of the method BitSet.
    }

    // Makes a BitSet with room for a chosen number of switches.
    public BitSet(int bitCount) {
        // A negative size makes no sense...
        if (bitCount < 0) {
            // so report an error.
            throw new NegativeArraySizeException("bitCount < 0: " + bitCount);
        // End of the if block.
        }
        // 64 switches fit in one box; >> 6 means divide by 64, rounding up here.
        words = new long[bitCount == 0 ? 0 : ((bitCount - 1) >> 6) + 1];
    // End of the method BitSet.
    }

    // Builds a BitSet from an array of longs. static means you call it on the class itself.
    public static BitSet valueOf(long[] source) {
        // Start with an empty one.
        BitSet result = new BitSet(0);
        // Copy the given boxes so later changes don't affect the original.
        result.words = java.util.Arrays.copyOf(source, source.length);
        // Assume all are used for now.
        result.wordsInUse = source.length;
        // Drop empty boxes at the end.
        result.recalculate();
        // Return the result.
        return result;
    // End of the method valueOf.
    }

    // Builds a BitSet from bytes (a byte holds 8 switches).
    public static BitSet valueOf(byte[] source) {
        // Start empty.
        BitSet result = new BitSet(0);
        // 8 bytes fit in one long, so round up.
        result.words = new long[(source.length + 7) / 8];
        // Loop (repeat) over each byte.
        for (int i = 0; i < source.length; i++) {
            // Slide the byte to its place inside its long and switch those bits on.
            result.words[i >> 3] |= (source[i] & 0xffL) << (8 * (i & 7));
        // End of the loop.
        }
        // All boxes may be in use.
        result.wordsInUse = result.words.length;
        // Drop empty boxes at the end.
        result.recalculate();
        // Return the result.
        return result;
    // End of the method valueOf.
    }

    // Switches one bit on.
    public void set(int index) {
        // Negative positions are not allowed.
        checkIndex(index);
        // Find which box holds it (divide by 64).
        int word = index >> 6;
        // Make sure that box exists.
        expandTo(word + 1);
        // 1L << index makes a number with just that one switch on; |= turns it on.
        words[word] |= 1L << index;
    // End of the method set.
    }

    // Sets a bit to on or off as asked.
    public void set(int index, boolean value) {
        // If true...
        if (value) {
            // switch it on.
            set(index);
        // Otherwise...
        } else {
            // switch it off.
            clear(index);
        // End of the else block.
        }
    // End of the method set.
    }

    // Switches on every bit from fromIndex up to (not including) toIndex.
    public void set(int fromIndex, int toIndex) {
        // Make sure the range makes sense.
        checkRange(fromIndex, toIndex);
        // An empty range...
        if (fromIndex == toIndex) {
            // needs no work.
            return;
        // End of the if block.
        }
        // Box holding the first bit.
        int first = fromIndex >> 6;
        // Box holding the last bit.
        int last = (toIndex - 1) >> 6;
        // Make sure those boxes exist.
        expandTo(last + 1);
        // Go through each box in the range.
        for (int word = first; word <= last; word++) {
            // Switch on just the part of this box inside the range (the mask picks it).
            words[word] |= mask(word, first, last, fromIndex, toIndex);
        // End of the loop.
        }
    // End of the method set.
    }

    // Turns a whole range on or off.
    public void set(int fromIndex, int toIndex, boolean value) {
        // If true...
        if (value) {
            // switch them on.
            set(fromIndex, toIndex);
        // Otherwise...
        } else {
            // switch them off.
            clear(fromIndex, toIndex);
        // End of the else block.
        }
    // End of the method set.
    }

    // Switches one bit off.
    public void clear(int index) {
        // Check the position.
        checkIndex(index);
        // Find its box.
        int word = index >> 6;
        // Boxes beyond the used ones are already off.
        if (word < wordsInUse) {
            // ~ flips the number, and &= keeps every switch except this one.
            words[word] &= ~(1L << index);
            // Update the used-box count.
            recalculate();
        // End of the if block.
        }
    // End of the method clear.
    }

    // Switches off a range of bits.
    public void clear(int fromIndex, int toIndex) {
        // Check the range.
        checkRange(fromIndex, toIndex);
        // Empty range...
        if (fromIndex == toIndex) {
            // nothing to do.
            return;
        // End of the if block.
        }
        // First box.
        int first = fromIndex >> 6;
        // Last box.
        int last = (toIndex - 1) >> 6;
        // Visit only boxes in the range that are in use.
        for (int word = first; word <= last && word < wordsInUse; word++) {
            // Keep everything outside the mask and switch off the rest.
            words[word] &= ~mask(word, first, last, fromIndex, toIndex);
        // End of the loop.
        }
        // Update the used-box count.
        recalculate();
    // End of the method clear.
    }

    // Switches off everything.
    public void clear() {
        // Fill every box with 0.
        java.util.Arrays.fill(words, 0L);
        // No boxes are in use now.
        wordsInUse = 0;
    // End of the method clear.
    }

    // Flips one bit: on becomes off, off becomes on.
    public void flip(int index) {
        // Check the position.
        checkIndex(index);
        // Find its box.
        int word = index >> 6;
        // Make sure the box exists.
        expandTo(word + 1);
        // ^= (exclusive or) flips just that switch.
        words[word] ^= 1L << index;
        // Update the used-box count.
        recalculate();
    // End of the method flip.
    }

    // Flips a whole range.
    public void flip(int fromIndex, int toIndex) {
        // Check the range.
        checkRange(fromIndex, toIndex);
        // Empty range...
        if (fromIndex == toIndex) {
            // nothing to do.
            return;
        // End of the if block.
        }
        // First box.
        int first = fromIndex >> 6;
        // Last box.
        int last = (toIndex - 1) >> 6;
        // Make sure boxes exist.
        expandTo(last + 1);
        // For each box...
        for (int word = first; word <= last; word++) {
            // flip the bits picked by the mask.
            words[word] ^= mask(word, first, last, fromIndex, toIndex);
        // End of the loop.
        }
        // Update the used-box count.
        recalculate();
    // End of the method flip.
    }

    // Asks whether a bit is on.
    public boolean get(int index) {
        // Check the position.
        checkIndex(index);
        // Find its box.
        int word = index >> 6;
        // True if the box is in use and that switch is on.
        return word < wordsInUse && (words[word] & (1L << index)) != 0;
    // End of the method get.
    }

    // Copies a range of bits into a new BitSet.
    public BitSet get(int fromIndex, int toIndex) {
        // Check the range.
        checkRange(fromIndex, toIndex);
        // Start empty.
        BitSet result = new BitSet(0);
        // Jump from one "on" bit to the next inside the range.
        for (int i = nextSetBit(fromIndex); i >= 0 && i < toIndex; i = nextSetBit(i + 1)) {
            // Switch it on in the new set, shifted so the range starts at 0.
            result.set(i - fromIndex);
        // End of the loop.
        }
        // Return the copy.
        return result;
    // End of the method get.
    }

    // Finds the first "on" bit at or after a position.
    public int nextSetBit(int fromIndex) {
        // Check the position.
        checkIndex(fromIndex);
        // Find its box.
        int word = fromIndex >> 6;
        // If past the used boxes...
        if (word >= wordsInUse) {
            // there is none: answer -1.
            return -1;
        // End of the if block.
        }
        // Take this box but ignore bits before our start.
        long bits = words[word] & (ALL << fromIndex);
        // Keep looking until we return.
        while (true) {
            // If any switch is on here...
            if (bits != 0) {
                // count the zeros at the low end to find the first one.
                return word * 64 + Long.numberOfTrailingZeros(bits);
            // End of the if block.
            }
            // Move to the next box; if there are no more...
            if (++word == wordsInUse) {
                // answer -1.
                return -1;
            // End of the if block.
            }
            // Look at the whole next box.
            bits = words[word];
        // End of the loop.
        }
    // End of the method nextSetBit.
    }

    // Finds the first "off" bit at or after a position.
    public int nextClearBit(int fromIndex) {
        // Check the position.
        checkIndex(fromIndex);
        // Find its box.
        int word = fromIndex >> 6;
        // Past the used boxes everything is off...
        if (word >= wordsInUse) {
            // so the start itself is the answer.
            return fromIndex;
        // End of the if block.
        }
        // Flip the box so "off" looks like "on", ignoring earlier bits.
        long bits = ~words[word] & (ALL << fromIndex);
        // Keep looking.
        while (true) {
            // If there is an off bit here...
            if (bits != 0) {
                // return its position.
                return word * 64 + Long.numberOfTrailingZeros(bits);
            // End of the if block.
            }
            // Move to the next box; if none are left...
            if (++word == wordsInUse) {
                // the first bit after them is off.
                return word * 64;
            // End of the if block.
            }
            // Flip the next box and check it.
            bits = ~words[word];
        // End of the loop.
        }
    // End of the method nextClearBit.
    }

    // Finds the nearest "on" bit at or before a position.
    public int previousSetBit(int fromIndex) {
        // -1 is allowed and means nothing is before...
        if (fromIndex == -1) {
            // so answer -1.
            return -1;
        // End of the if block.
        }
        // Check the position.
        checkIndex(fromIndex);
        // Find its box.
        int word = fromIndex >> 6;
        // If past the used boxes...
        if (word >= wordsInUse) {
            // the highest "on" bit is the answer (-1 if none).
            return length() - 1;
        // End of the if block.
        }
        // Keep only bits up to our position (>>> slides bits right, filling with zeros).
        long bits = words[word] & (ALL >>> (63 - (fromIndex & 63)));
        // Keep looking.
        while (true) {
            // If any bit is on...
            if (bits != 0) {
                // find the highest one.
                return word * 64 + 63 - Long.numberOfLeadingZeros(bits);
            // End of the if block.
            }
            // Go to the previous box; if we were at the first...
            if (word-- == 0) {
                // there is none.
                return -1;
            // End of the if block.
            }
            // Look at that whole box.
            bits = words[word];
        // End of the loop.
        }
    // End of the method previousSetBit.
    }

    // Finds the nearest "off" bit at or before a position.
    public int previousClearBit(int fromIndex) {
        // -1 means nothing is before...
        if (fromIndex == -1) {
            // answer -1.
            return -1;
        // End of the if block.
        }
        // Check the position.
        checkIndex(fromIndex);
        // Find its box.
        int word = fromIndex >> 6;
        // Past the used boxes everything is off...
        if (word >= wordsInUse) {
            // so the start is the answer.
            return fromIndex;
        // End of the if block.
        }
        // Flip the box and keep only bits up to our position.
        long bits = ~words[word] & (ALL >>> (63 - (fromIndex & 63)));
        // Keep looking.
        while (true) {
            // If there is an off bit...
            if (bits != 0) {
                // return the highest one.
                return word * 64 + 63 - Long.numberOfLeadingZeros(bits);
            // End of the if block.
            }
            // Go back one box; if we were at the first...
            if (word-- == 0) {
                // there is none.
                return -1;
            // End of the if block.
            }
            // Flip that box and check it.
            bits = ~words[word];
        // End of the loop.
        }
    // End of the method previousClearBit.
    }

    // The position of the highest "on" bit, plus 1.
    public int length() {
        // If nothing is on...
        if (wordsInUse == 0) {
            // the length is 0.
            return 0;
        // End of the if block.
        }
        // 64 per used box, minus the empty zeros at the top of the last one.
        return 64 * wordsInUse - Long.numberOfLeadingZeros(words[wordsInUse - 1]);
    // End of the method length.
    }

    // How many switches there is room for.
    public int size() {
        // Each box holds 64.
        return words.length * 64;
    // End of the method size.
    }

    // Is every bit off?
    public boolean isEmpty() {
        // Yes if no box is in use.
        return wordsInUse == 0;
    // End of the method isEmpty.
    }

    // Counts the "on" bits.
    public int cardinality() {
        // Start at zero.
        int count = 0;
        // Go through each used box.
        for (int i = 0; i < wordsInUse; i++) {
            // Add how many bits are on in it.
            count += Long.bitCount(words[i]);
        // End of the loop.
        }
        // Return the total.
        return count;
    // End of the method cardinality.
    }

    // Do two BitSets share any "on" bit?
    public boolean intersects(BitSet other) {
        // Compare the boxes both have.
        for (int i = 0; i < Math.min(wordsInUse, other.wordsInUse); i++) {
            // & keeps only bits on in both.
            if ((words[i] & other.words[i]) != 0) {
                // Found one, so yes.
                return true;
            // End of the if block.
            }
        // End of the loop.
        }
        // None shared.
        return false;
    // End of the method intersects.
    }

    // AND: keep only bits that are on in both.
    public void and(BitSet other) {
        // Go through our used boxes.
        for (int i = 0; i < wordsInUse; i++) {
            // Combine with the other box, or with 0 if it has none.
            words[i] &= i < other.wordsInUse ? other.words[i] : 0L;
        // End of the loop.
        }
        // Update the used-box count.
        recalculate();
    // End of the method and.
    }

    // OR: turn on bits that are on in either one.
    public void or(BitSet other) {
        // Make room for the other set's boxes.
        expandTo(other.wordsInUse);
        // Go through its boxes.
        for (int i = 0; i < other.wordsInUse; i++) {
            // Add its "on" bits to ours.
            words[i] |= other.words[i];
        // End of the loop.
        }
    // End of the method or.
    }

    // XOR: keep bits that are on in exactly one of the two.
    public void xor(BitSet other) {
        // Make room.
        expandTo(other.wordsInUse);
        // Go through its boxes.
        for (int i = 0; i < other.wordsInUse; i++) {
            // Flip our bits wherever it has one.
            words[i] ^= other.words[i];
        // End of the loop.
        }
        // Update the used-box count.
        recalculate();
    // End of the method xor.
    }

    // AND NOT: switch off our bits that are on in the other.
    public void andNot(BitSet other) {
        // Compare the boxes both have.
        for (int i = 0; i < Math.min(wordsInUse, other.wordsInUse); i++) {
            // Remove the other's bits from ours.
            words[i] &= ~other.words[i];
        // End of the loop.
        }
        // Update the used-box count.
        recalculate();
    // End of the method andNot.
    }

    // Gives a stream (a conveyor belt of values) of the positions of "on" bits.
    public IntStream stream() {
        // Start at the first "on" bit and continue while the position is not -1.
        return IntStream.iterate(nextSetBit(0), i -> i >= 0,
                // Get the next one, avoiding going past the biggest whole number.
                i -> i == Integer.MAX_VALUE ? -1 : nextSetBit(i + 1));
    // End of the method stream.
    }

    // Gives the boxes as an array.
    public long[] toLongArray() {
        // Copy only the used ones.
        return java.util.Arrays.copyOf(words, wordsInUse);
    // End of the method toLongArray.
    }

    // Gives the bits as bytes.
    public byte[] toByteArray() {
        // Enough bytes for the length, rounded up.
        byte[] result = new byte[(length() + 7) / 8];
        // Fill each byte.
        for (int i = 0; i < result.length; i++) {
            // Slide the wanted 8 bits down and keep them.
            result[i] = (byte) (words[i >> 3] >>> (8 * (i & 7)));
        // End of the loop.
        }
        // Return the bytes.
        return result;
    // End of the method toByteArray.
    }

    // This replaces the standard method.
    @Override
    // Makes a number summarising the bits (hash code), used by hash tables.
    public int hashCode() {
        // A starting number.
        long hash = 1234;
        // Go through used boxes from the last to the first.
        for (int i = wordsInUse - 1; i >= 0; i--) {
            // Mix each box into the number.
            hash ^= words[i] * (i + 1);
        // End of the loop.
        }
        // Squash the long into a smaller int.
        return (int) ((hash >> 32) ^ hash);
    // End of the method hashCode.
    }

    // This replaces the standard method.
    @Override
    // Are two BitSets the same?
    public boolean equals(Object object) {
        // The very same object...
        if (this == object) {
            // is equal.
            return true;
        // End of the if block.
        }
        // Something that is not a BitSet...
        if (!(object instanceof BitSet)) {
            // is not equal.
            return false;
        // End of the if block.
        }
        // Treat it as a BitSet.
        BitSet other = (BitSet) object;
        // Compare the used boxes of both.
        return java.util.Arrays.equals(words, 0, wordsInUse, other.words, 0, other.wordsInUse);
    // End of the method equals.
    }

    // This replaces the standard method.
    @Override
    // Makes a copy.
    public Object clone() {
        // Try to copy.
        try {
            // Ask Java for a basic copy.
            BitSet copy = (BitSet) super.clone();
            // Give the copy its own boxes.
            copy.words = words.clone();
            // Return it.
            return copy;
        // This should never happen because copying is allowed.
        } catch (CloneNotSupportedException exception) {
            // If it does, crash loudly.
            throw new AssertionError(exception);
        // End of the part that handles an error.
        }
    // End of the method clone.
    }

    // This replaces the standard method.
    @Override
    // Turns the set into readable text like {1, 5}.
    public String toString() {
        // A helper that joins pieces with commas inside braces.
        java.util.StringJoiner joiner = new java.util.StringJoiner(", ", "{", "}");
        // Visit every "on" bit.
        for (int i = nextSetBit(0); i >= 0; i = i == Integer.MAX_VALUE ? -1 : nextSetBit(i + 1)) {
            // Add its position as text.
            joiner.add(Integer.toString(i));
        // End of the loop.
        }
        // Return the finished text.
        return joiner.toString();
    // End of the method toString.
    }

    // Makes sure there are enough boxes.
    private void expandTo(int required) {
        // If the array is too small...
        if (required > words.length) {
            // make a bigger copy (at least double).
            words = java.util.Arrays.copyOf(words, Math.max(words.length * 2, required));
        // End of the if block.
        }
        // If more boxes are now in use...
        if (required > wordsInUse) {
            // record that.
            wordsInUse = required;
        // End of the if block.
        }
    // End of the method expandTo.
    }

    // Forgets empty boxes at the end.
    private void recalculate() {
        // While the last used box is all zeros...
        while (wordsInUse > 0 && words[wordsInUse - 1] == 0) {
            // count one box fewer.
            wordsInUse--;
        // End of the loop.
        }
    // End of the method recalculate.
    }

    // Builds a mask: a number whose "on" bits mark the part of a box inside the range.
    private static long mask(int word, int first, int last, int fromIndex, int toIndex) {
        // Start with all bits on.
        long mask = ALL;
        // If this is the first box...
        if (word == first) {
            // remove bits before the start.
            mask &= ALL << fromIndex;
        // End of the if block.
        }
        // If this is the last box...
        if (word == last) {
            // remove bits from the end position onwards.
            mask &= ALL >>> -toIndex;
        // End of the if block.
        }
        // Return the mask.
        return mask;
    // End of the method mask.
    }

    // Guard for one position.
    private static void checkIndex(int index) {
        // Negative is wrong...
        if (index < 0) {
            // so report an error.
            throw new IndexOutOfBoundsException("Negative index: " + index);
        // End of the if block.
        }
    // End of the method checkIndex.
    }

    // Guard for a range.
    private static void checkRange(int fromIndex, int toIndex) {
        // Negative values or a backwards range are wrong...
        if (fromIndex < 0 || toIndex < 0 || fromIndex > toIndex) {
            // so report an error.
            throw new IndexOutOfBoundsException("Range: " + fromIndex + ", " + toIndex);
        // End of the if block.
        }
    // End of the method checkRange.
    }
// End of the class BitSet.
}
