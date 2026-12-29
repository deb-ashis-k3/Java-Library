// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;

// Our own StringBuffer: text you can change. final means no one can extend it; synchronized methods below make it safe for threads (programs' parallel workers).
public final class StringBuffer implements Appendable, CharSequence, Comparable<StringBuffer>, Serializable {
    // A version number Java checks when loading a saved copy.
    private static final long serialVersionUID = 1L;

    // An array (row of boxes) holding one character in each box; it may have spare room.
    private char[] value;
    // How many boxes are really used (the length of the text).
    private int count;

    // Makes empty text.
    public StringBuffer() {
        // Start with room for 16 characters.
        value = new char[16];
    // End of the method StringBuffer.
    }

    // Makes empty text with room you choose.
    public StringBuffer(int capacity) {
        // Create that many boxes.
        value = new char[capacity];
    // End of the method StringBuffer.
    }

    // Makes a buffer starting with a String.
    public StringBuffer(String text) {
        // Room for the text plus 16 spare.
        value = new char[text.length() + 16];
        // Put the text in.
        append(text);
    // End of the method StringBuffer.
    }

    // Makes a buffer from any sequence of characters.
    public StringBuffer(CharSequence sequence) {
        // Room for it plus 16 spare.
        value = new char[sequence.length() + 16];
        // Copy the characters in.
        append(sequence);
    // End of the method StringBuffer.
    }

    // This replaces a method promised by CharSequence.
    @Override
    // Gives the text length; synchronized means only one thread at a time may use this object.
    public synchronized int length() {
        // Return the used count.
        return count;
    // End of the method length.
    }

    // Tells how many characters fit before growing.
    public synchronized int capacity() {
        // That is the array size.
        return value.length;
    // End of the method capacity.
    }

    // Is the text empty?
    public synchronized boolean isEmpty() {
        // Yes if nothing is used.
        return count == 0;
    // End of the method isEmpty.
    }

    // Makes sure there is room for at least this many characters.
    public synchronized void ensureCapacity(int minimumCapacity) {
        // If it does not fit...
        if (minimumCapacity > value.length) {
            // try a size a bit more than double.
            int doubled = value.length * 2 + 2;
            // Copy into the bigger of the doubled size and the needed size.
            value = java.util.Arrays.copyOf(value, doubled < minimumCapacity ? minimumCapacity : doubled);
        // End of the if block.
        }
    // End of the method ensureCapacity.
    }

    // Removes spare room.
    public synchronized void trimToSize() {
        // If there is spare room...
        if (count < value.length) {
            // copy into an array of exactly the used size.
            value = java.util.Arrays.copyOf(value, count);
        // End of the if block.
        }
    // End of the method trimToSize.
    }

    // Makes the text longer or shorter.
    public synchronized void setLength(int newLength) {
        // A negative length is impossible...
        if (newLength < 0) {
            // so report an error.
            throw new StringIndexOutOfBoundsException("Negative length: " + newLength);
        // End of the if block.
        }
        // Make room if growing.
        ensureCapacity(newLength);
        // If the text gets longer...
        if (newLength > count) {
            // fill the new places with the empty character '\0'.
            java.util.Arrays.fill(value, count, newLength, '\0');
        // End of the if block.
        }
        // Record the new length.
        count = newLength;
    // End of the method setLength.
    }

    // This replaces a promised method.
    @Override
    // Gives the character at a position (counting from 0).
    public synchronized char charAt(int index) {
        // Check the position.
        checkIndex(index);
        // Return that box.
        return value[index];
    // End of the method charAt.
    }

    // Changes one character.
    public synchronized void setCharAt(int index, char character) {
        // Check the position.
        checkIndex(index);
        // Write the new character.
        value[index] = character;
    // End of the method setCharAt.
    }

    // Gives the full character number (code point) at a position; some symbols like emoji use two boxes.
    public synchronized int codePointAt(int index) {
        // Check the position.
        checkIndex(index);
        // Let Java work it out within the used text.
        return Character.codePointAt(value, index, count);
    // End of the method codePointAt.
    }

    // Gives the code point just before a position.
    public synchronized int codePointBefore(int index) {
        // Check that there is a character before it.
        checkIndex(index - 1);
        // Let Java work it out.
        return Character.codePointBefore(value, index);
    // End of the method codePointBefore.
    }

    // Counts real characters (an emoji counts once) in a range.
    public synchronized int codePointCount(int beginIndex, int endIndex) {
        // Check the range.
        checkRange(beginIndex, endIndex, count);
        // Let Java count.
        return Character.codePointCount(value, beginIndex, endIndex - beginIndex);
    // End of the method codePointCount.
    }

    // Copies part of the text into another array.
    public synchronized void getChars(int sourceBegin, int sourceEnd, char[] destination, int destinationBegin) {
        // Check the range.
        checkRange(sourceBegin, sourceEnd, count);
        // Copy those characters to the destination.
        System.arraycopy(value, sourceBegin, destination, destinationBegin, sourceEnd - sourceBegin);
    // End of the method getChars.
    }

    // Adds any object to the end.
    public synchronized StringBuffer append(Object object) {
        // Turn it into text, then append.
        return append(String.valueOf(object));
    // End of the method append.
    }

    // Adds a String to the end; returning the buffer lets calls be chained.
    public synchronized StringBuffer append(String text) {
        // A null (nothing) becomes the word "null".
        String source = String.valueOf(text);
        // Its length.
        int length = source.length();
        // Make room.
        ensureCapacity(count + length);
        // Copy its characters after the current text.
        source.getChars(0, length, value, count);
        // Grow the length.
        count += length;
        // Return this buffer.
        return this;
    // End of the method append.
    }

    // This replaces a promised method.
    @Override
    // Adds any character sequence.
    public synchronized StringBuffer append(CharSequence sequence) {
        // Use "null" if nothing was given.
        CharSequence source = sequence == null ? "null" : sequence;
        // Add all of it.
        return append(source, 0, source.length());
    // End of the method append.
    }

    // This replaces a promised method.
    @Override
    // Adds only part of a sequence.
    public synchronized StringBuffer append(CharSequence sequence, int start, int end) {
        // Use "null" if nothing was given.
        CharSequence source = sequence == null ? "null" : sequence;
        // Check the range.
        checkRange(start, end, source.length());
        // Make room.
        ensureCapacity(count + end - start);
        // Loop (repeat) over the chosen characters.
        for (int i = start; i < end; i++) {
            // Put each at the end and grow the length.
            value[count++] = source.charAt(i);
        // End of the loop.
        }
        // Return this buffer.
        return this;
    // End of the method append.
    }

    // Adds a whole array of characters.
    public synchronized StringBuffer append(char[] characters) {
        // Add from 0 to its full length.
        return append(characters, 0, characters.length);
    // End of the method append.
    }

    // Adds part of a character array.
    public synchronized StringBuffer append(char[] characters, int offset, int length) {
        // Check the range.
        checkRange(offset, offset + length, characters.length);
        // Make room.
        ensureCapacity(count + length);
        // Copy the piece onto the end.
        System.arraycopy(characters, offset, value, count, length);
        // Grow the length.
        count += length;
        // Return this buffer.
        return this;
    // End of the method append.
    }

    // Adds true or false.
    public synchronized StringBuffer append(boolean flag) {
        // Turn it into text and add.
        return append(String.valueOf(flag));
    // End of the method append.
    }

    // This replaces a promised method.
    @Override
    // Adds a single character.
    public synchronized StringBuffer append(char character) {
        // Make room for one more.
        ensureCapacity(count + 1);
        // Put it at the end.
        value[count++] = character;
        // Return this buffer.
        return this;
    // End of the method append.
    }

    // Adds a whole number.
    public synchronized StringBuffer append(int number) {
        // Add it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Adds a big whole number (long).
    public synchronized StringBuffer append(long number) {
        // Add it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Adds a decimal number (float).
    public synchronized StringBuffer append(float number) {
        // Add it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Adds a more precise decimal number (double).
    public synchronized StringBuffer append(double number) {
        // Add it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Adds a character by its code point number.
    public synchronized StringBuffer appendCodePoint(int codePoint) {
        // Turn it into one or two chars and add them.
        return append(Character.toChars(codePoint));
    // End of the method appendCodePoint.
    }

    // Inserts text into the middle at a position.
    public synchronized StringBuffer insert(int offset, String text) {
        // The position may be from 0 to the end.
        checkPosition(offset);
        // Null becomes "null".
        String source = String.valueOf(text);
        // Its length.
        int length = source.length();
        // Make room.
        ensureCapacity(count + length);
        // Shift the later characters right to open a gap.
        System.arraycopy(value, offset, value, offset + length, count - offset);
        // Write the new text in the gap.
        source.getChars(0, length, value, offset);
        // Grow the length.
        count += length;
        // Return this buffer.
        return this;
    // End of the method insert.
    }

    // Inserts any object.
    public synchronized StringBuffer insert(int offset, Object object) {
        // Turn it into text first.
        return insert(offset, String.valueOf(object));
    // End of the method insert.
    }

    // Inserts a character sequence.
    public synchronized StringBuffer insert(int offset, CharSequence sequence) {
        // Turn it into text first.
        return insert(offset, String.valueOf(sequence));
    // End of the method insert.
    }

    // Inserts part of a sequence.
    public synchronized StringBuffer insert(int offset, CharSequence sequence, int start, int end) {
        // Use "null" if nothing was given.
        CharSequence source = sequence == null ? "null" : sequence;
        // Check the range.
        checkRange(start, end, source.length());
        // Cut out that part and insert it.
        return insert(offset, source.subSequence(start, end).toString());
    // End of the method insert.
    }

    // Inserts a whole character array.
    public synchronized StringBuffer insert(int offset, char[] characters) {
        // Make a String from it and insert.
        return insert(offset, new String(characters));
    // End of the method insert.
    }

    // Inserts part of a character array.
    public synchronized StringBuffer insert(int index, char[] characters, int offset, int length) {
        // Check the range.
        checkRange(offset, offset + length, characters.length);
        // Make a String from that part and insert.
        return insert(index, new String(characters, offset, length));
    // End of the method insert.
    }

    // Inserts true or false.
    public synchronized StringBuffer insert(int offset, boolean flag) {
        // As text.
        return insert(offset, String.valueOf(flag));
    // End of the method insert.
    }

    // Inserts one character.
    public synchronized StringBuffer insert(int offset, char character) {
        // As text.
        return insert(offset, String.valueOf(character));
    // End of the method insert.
    }

    // Inserts a whole number.
    public synchronized StringBuffer insert(int offset, int number) {
        // As text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Inserts a long number.
    public synchronized StringBuffer insert(int offset, long number) {
        // As text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Inserts a float number.
    public synchronized StringBuffer insert(int offset, float number) {
        // As text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Inserts a double number.
    public synchronized StringBuffer insert(int offset, double number) {
        // As text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Removes characters from start up to (not including) end.
    public synchronized StringBuffer delete(int start, int end) {
        // If end is past the text, stop at the text's end.
        int limit = end > count ? count : end;
        // Check the range.
        checkRange(start, limit, count);
        // Shift the later characters left over the removed ones.
        System.arraycopy(value, limit, value, start, count - limit);
        // Shrink the length.
        count -= limit - start;
        // Return this buffer.
        return this;
    // End of the method delete.
    }

    // Removes one character.
    public synchronized StringBuffer deleteCharAt(int index) {
        // Check the position.
        checkIndex(index);
        // Delete that one-character range.
        return delete(index, index + 1);
    // End of the method deleteCharAt.
    }

    // Swaps a range of characters for new text.
    public synchronized StringBuffer replace(int start, int end, String text) {
        // Don't go past the end.
        int limit = end > count ? count : end;
        // Check the range.
        checkRange(start, limit, count);
        // Length of the new text.
        int length = text.length();
        // Make room for the final size.
        ensureCapacity(count - (limit - start) + length);
        // Move the tail to sit right after the new text.
        System.arraycopy(value, limit, value, start + length, count - limit);
        // Write the new text.
        text.getChars(0, length, value, start);
        // Fix the length.
        count += length - (limit - start);
        // Return this buffer.
        return this;
    // End of the method replace.
    }

    // Reverses the text.
    public synchronized StringBuffer reverse() {
        // Start one finger at each end and move them toward each other.
        for (int low = 0, high = count - 1; low < high; low++, high--) {
            // Swap the two characters.
            swap(low, high);
        // End of the loop.
        }
        // Emoji-like pairs are now backwards, so check neighbours.
        for (int i = 0; i < count - 1; i++) {
            // If a pair is in the wrong order...
            if (Character.isLowSurrogate(value[i]) && Character.isHighSurrogate(value[i + 1])) {
                // swap it back,
                swap(i, i + 1);
                // and skip past the pair.
                i++;
            // End of the if block.
            }
        // End of the loop.
        }
        // Return this buffer.
        return this;
    // End of the method reverse.
    }

    // Finds where some text first appears.
    public synchronized int indexOf(String text) {
        // Search from the start.
        return indexOf(text, 0);
    // End of the method indexOf.
    }

    // Finds the first appearance at or after a position.
    public synchronized int indexOf(String text, int fromIndex) {
        // Length of what we seek.
        int length = text.length();
        // Try each starting position where it could still fit.
        for (int i = fromIndex < 0 ? 0 : fromIndex; i + length <= count; i++) {
            // If the text matches here...
            if (matches(i, text)) {
                // return the position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found gives -1 (an empty search past the end gives the length).
        return length == 0 && fromIndex >= count ? count : -1;
    // End of the method indexOf.
    }

    // Finds where some text last appears.
    public synchronized int lastIndexOf(String text) {
        // Search backwards from the end.
        return lastIndexOf(text, count);
    // End of the method lastIndexOf.
    }

    // Finds the last appearance at or before a position.
    public synchronized int lastIndexOf(String text, int fromIndex) {
        // The latest position where it could fit.
        int last = count - text.length();
        // Walk backwards from the smaller of the two starting points.
        for (int i = fromIndex < last ? fromIndex : last; i >= 0; i--) {
            // If it matches here...
            if (matches(i, text)) {
                // return the position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // Not found.
        return -1;
    // End of the method lastIndexOf.
    }

    // Gives the text from a position to the end.
    public synchronized String substring(int start) {
        // Reuse the two-number version.
        return substring(start, count);
    // End of the method substring.
    }

    // Gives the text from start up to (not including) end.
    public synchronized String substring(int start, int end) {
        // Check the range.
        checkRange(start, end, count);
        // Build a new String from that part.
        return new String(value, start, end - start);
    // End of the method substring.
    }

    // This replaces a promised method.
    @Override
    // Gives part of the text as a CharSequence.
    public synchronized CharSequence subSequence(int start, int end) {
        // Same as substring.
        return substring(start, end);
    // End of the method subSequence.
    }

    // This replaces a promised method.
    @Override
    // Compares with another buffer in dictionary (character code) order.
    public int compareTo(StringBuffer other) {
        // Use Java's ready-made comparison.
        return CharSequence.compare(this, other);
    // End of the method compareTo.
    }

    // This replaces the standard method.
    @Override
    // Turns the buffer into a normal String.
    public synchronized String toString() {
        // Copy only the used characters.
        return new String(value, 0, count);
    // End of the method toString.
    }

    // Helper: does the text appear starting at this position?
    private boolean matches(int start, String text) {
        // Check each character.
        for (int i = 0; i < text.length(); i++) {
            // If any differs...
            if (value[start + i] != text.charAt(i)) {
                // it is not a match.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // All matched.
        return true;
    // End of the method matches.
    }

    // Helper that swaps two characters.
    private void swap(int first, int second) {
        // Keep the first one safe.
        char temporary = value[first];
        // Move the second into the first place.
        value[first] = value[second];
        // Put the saved one in the second place.
        value[second] = temporary;
    // End of the method swap.
    }

    // Guard for a character position.
    private void checkIndex(int index) {
        // It must be from 0 to length-1.
        if (index < 0 || index >= count) {
            // Otherwise report an error.
            throw new StringIndexOutOfBoundsException("Index: " + index + ", length: " + count);
        // End of the if block.
        }
    // End of the method checkIndex.
    }

    // Guard for an insert position.
    private void checkPosition(int offset) {
        // It may equal the length (the very end).
        if (offset < 0 || offset > count) {
            // Otherwise report an error.
            throw new StringIndexOutOfBoundsException("Offset: " + offset + ", length: " + count);
        // End of the if block.
        }
    // End of the method checkPosition.
    }

    // Guard for a range.
    private static void checkRange(int start, int end, int length) {
        // The start and end must be in order and inside the length.
        if (start < 0 || start > end || end > length) {
            // Otherwise report an error
            throw new StringIndexOutOfBoundsException(
                    // with the numbers in the message.
                    "Range: " + start + ", " + end + ", length: " + length);
        // End of the if block.
        }
    // End of the method checkRange.
    }
// End of the class StringBuffer.
}
