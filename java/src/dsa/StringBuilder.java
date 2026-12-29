// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made Serializable from Java so we can use it here.
import java.io.Serializable;

// A StringBuilder is text you can change. It keeps the letters in an array (a numbered row of boxes) instead of making a new String each time.
public final class StringBuilder implements Appendable, CharSequence, Comparable<StringBuilder>, Serializable {
    // A version number used when saving the object to a file.
    private static final long serialVersionUID = 1L;

    // The array of characters; it may have spare room at the end.
    private char[] value;
    // How many characters are actually in use.
    private int count;

    // Make an empty builder.
    public StringBuilder() {
        // Start with room for 16 characters.
        value = new char[16];
    // End of the method StringBuilder.
    }

    // Make an empty builder with a chosen amount of room.
    public StringBuilder(int capacity) {
        // Create that array.
        value = new char[capacity];
    // End of the method StringBuilder.
    }

    // Make a builder that starts with some text.
    public StringBuilder(String text) {
        // Room for the text plus 16 spare.
        value = new char[text.length() + 16];
        // Put the text in.
        append(text);
    // End of the method StringBuilder.
    }

    // Start from any CharSequence (anything that is a row of characters).
    public StringBuilder(CharSequence sequence) {
        // Room for it plus 16.
        value = new char[sequence.length() + 16];
        // Put it in.
        append(sequence);
    // End of the method StringBuilder.
    }

    // @Override means this replaces a method promised by a parent type.
    @Override
    // length tells how many characters there are.
    public int length() {
        // Give the used count.
        return count;
    // End of the method length.
    }

    // capacity tells how much room there is.
    public int capacity() {
        // It is the array's size.
        return value.length;
    // End of the method capacity.
    }

    // isEmpty asks: is there no text?
    public boolean isEmpty() {
        // True if the count is 0.
        return count == 0;
    // End of the method isEmpty.
    }

    // Make sure the array has at least this much room.
    public void ensureCapacity(int minimumCapacity) {
        // Is it too small?
        if (minimumCapacity > value.length) {
            // Plan to double the size, plus 2.
            int doubled = value.length * 2 + 2;
            // Copy into a bigger array: the doubled size, or the requested size if that is larger. ? : is a short if-else.
            value = java.util.Arrays.copyOf(value, doubled < minimumCapacity ? minimumCapacity : doubled);
        // End of the if block.
        }
    // End of the method ensureCapacity.
    }

    // trimToSize throws away spare room.
    public void trimToSize() {
        // Is there any spare?
        if (count < value.length) {
            // Copy only the used part.
            value = java.util.Arrays.copyOf(value, count);
        // End of the if block.
        }
    // End of the method trimToSize.
    }

    // setLength makes the text a chosen length.
    public void setLength(int newLength) {
        // A negative length is impossible.
        if (newLength < 0) {
            // Raise an error.
            throw new StringIndexOutOfBoundsException("Negative length: " + newLength);
        // End of the if block.
        }
        // Make room.
        ensureCapacity(newLength);
        // Getting longer?
        if (newLength > count) {
            // Fill the new places with the blank character '\0'.
            java.util.Arrays.fill(value, count, newLength, '\0');
        // End of the if block.
        }
        // Record the new length.
        count = newLength;
    // End of the method setLength.
    }

    // Replaces the parent's version.
    @Override
    // charAt reads the character at a position (positions start at 0).
    public char charAt(int index) {
        // Check the position.
        checkIndex(index);
        // Give the character.
        return value[index];
    // End of the method charAt.
    }

    // setCharAt changes one character.
    public void setCharAt(int index, char character) {
        // Check the position.
        checkIndex(index);
        // Write the new one.
        value[index] = character;
    // End of the method setCharAt.
    }

    // A code point is a character's number; some, like emoji, use two boxes. Read the one starting here.
    public int codePointAt(int index) {
        // Check the position.
        checkIndex(index);
        // Let Java's Character helper work it out.
        return Character.codePointAt(value, index, count);
    // End of the method codePointAt.
    }

    // Read the code point that ends just before this position.
    public int codePointBefore(int index) {
        // The box before must exist.
        checkIndex(index - 1);
        // Let Character work it out.
        return Character.codePointBefore(value, index);
    // End of the method codePointBefore.
    }

    // Count the real characters between two positions.
    public int codePointCount(int beginIndex, int endIndex) {
        // Check the range.
        checkRange(beginIndex, endIndex, count);
        // The helper takes a start and how many boxes.
        return Character.codePointCount(value, beginIndex, endIndex - beginIndex);
    // End of the method codePointCount.
    }

    // Copy part of the text into your own array.
    public void getChars(int sourceBegin, int sourceEnd, char[] destination, int destinationBegin) {
        // Check the range.
        checkRange(sourceBegin, sourceEnd, count);
        // Copy the chosen characters across.
        System.arraycopy(value, sourceBegin, destination, destinationBegin, sourceEnd - sourceBegin);
    // End of the method getChars.
    }

    // append adds to the end; this one takes any object.
    public StringBuilder append(Object object) {
        // Turn it into text, then append that.
        return append(String.valueOf(object));
    // End of the method append.
    }

    // Append a String.
    public StringBuilder append(String text) {
        // Turn null (nothing) into the word "null".
        String source = String.valueOf(text);
        // How many characters to add.
        int length = source.length();
        // Make room.
        ensureCapacity(count + length);
        // Copy them to the end.
        source.getChars(0, length, value, count);
        // Update the count.
        count += length;
        // Give back this builder, so calls can be chained.
        return this;
    // End of the method append.
    }

    // Replaces the parent's version.
    @Override
    // Append any row of characters.
    public StringBuilder append(CharSequence sequence) {
        // Use the word "null" if it is missing.
        CharSequence source = sequence == null ? "null" : sequence;
        // Append all of it.
        return append(source, 0, source.length());
    // End of the method append.
    }

    // Replaces the parent's version.
    @Override
    // Append part of it: start included, end not.
    public StringBuilder append(CharSequence sequence, int start, int end) {
        // Use "null" if missing.
        CharSequence source = sequence == null ? "null" : sequence;
        // Check the range.
        checkRange(start, end, source.length());
        // Make room.
        ensureCapacity(count + end - start);
        // A loop: go through the chosen characters.
        for (int i = start; i < end; i++) {
            // Add each one at the end (count++ moves the end along).
            value[count++] = source.charAt(i);
        // End of the loop.
        }
        // Give back this builder.
        return this;
    // End of the method append.
    }

    // Append a whole char array.
    public StringBuilder append(char[] characters) {
        // Append all of it.
        return append(characters, 0, characters.length);
    // End of the method append.
    }

    // Append part of a char array: from offset, for length characters.
    public StringBuilder append(char[] characters, int offset, int length) {
        // Check the range.
        checkRange(offset, offset + length, characters.length);
        // Make room.
        ensureCapacity(count + length);
        // Copy them in.
        System.arraycopy(characters, offset, value, count, length);
        // Update the count.
        count += length;
        // Give back this builder.
        return this;
    // End of the method append.
    }

    // Append true or false.
    public StringBuilder append(boolean flag) {
        // Append it as text.
        return append(String.valueOf(flag));
    // End of the method append.
    }

    // Replaces the parent's version.
    @Override
    // Append one character.
    public StringBuilder append(char character) {
        // Make room for one more.
        ensureCapacity(count + 1);
        // Store it and move the end.
        value[count++] = character;
        // Give back this builder.
        return this;
    // End of the method append.
    }

    // Append a whole number.
    public StringBuilder append(int number) {
        // Append it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Append a very large whole number (long).
    public StringBuilder append(long number) {
        // Append it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Append a decimal number (float).
    public StringBuilder append(float number) {
        // Append it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Append a more precise decimal (double).
    public StringBuilder append(double number) {
        // Append it as text.
        return append(String.valueOf(number));
    // End of the method append.
    }

    // Append a character given by its code point number.
    public StringBuilder appendCodePoint(int codePoint) {
        // Turn the number into one or two chars and append them.
        return append(Character.toChars(codePoint));
    // End of the method appendCodePoint.
    }

    // insert puts text into the middle, at position offset.
    public StringBuilder insert(int offset, String text) {
        // The position may be anywhere from 0 to the end.
        checkPosition(offset);
        // Turn null into "null".
        String source = String.valueOf(text);
        // How many characters to insert.
        int length = source.length();
        // Make room.
        ensureCapacity(count + length);
        // Slide the later characters right to open a gap.
        System.arraycopy(value, offset, value, offset + length, count - offset);
        // Copy the new text into the gap.
        source.getChars(0, length, value, offset);
        // Update the count.
        count += length;
        // Give back this builder.
        return this;
    // End of the method insert.
    }

    // Insert any object.
    public StringBuilder insert(int offset, Object object) {
        // Turn it into text and insert.
        return insert(offset, String.valueOf(object));
    // End of the method insert.
    }

    // Insert a row of characters.
    public StringBuilder insert(int offset, CharSequence sequence) {
        // Turn it into text and insert.
        return insert(offset, String.valueOf(sequence));
    // End of the method insert.
    }

    // Insert part of a row of characters.
    public StringBuilder insert(int offset, CharSequence sequence, int start, int end) {
        // Use "null" if missing.
        CharSequence source = sequence == null ? "null" : sequence;
        // Check the range.
        checkRange(start, end, source.length());
        // Cut out that part and insert it.
        return insert(offset, source.subSequence(start, end).toString());
    // End of the method insert.
    }

    // Insert a char array.
    public StringBuilder insert(int offset, char[] characters) {
        // Turn it into a String and insert.
        return insert(offset, new String(characters));
    // End of the method insert.
    }

    // Insert part of a char array at position index.
    public StringBuilder insert(int index, char[] characters, int offset, int length) {
        // Check the range.
        checkRange(offset, offset + length, characters.length);
        // Make a String from that part and insert it.
        return insert(index, new String(characters, offset, length));
    // End of the method insert.
    }

    // Insert true or false.
    public StringBuilder insert(int offset, boolean flag) {
        // Insert it as text.
        return insert(offset, String.valueOf(flag));
    // End of the method insert.
    }

    // Insert one character.
    public StringBuilder insert(int offset, char character) {
        // Insert it as text.
        return insert(offset, String.valueOf(character));
    // End of the method insert.
    }

    // Insert a whole number.
    public StringBuilder insert(int offset, int number) {
        // Insert it as text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Insert a large whole number.
    public StringBuilder insert(int offset, long number) {
        // Insert it as text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Insert a float.
    public StringBuilder insert(int offset, float number) {
        // Insert it as text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // Insert a double.
    public StringBuilder insert(int offset, double number) {
        // Insert it as text.
        return insert(offset, String.valueOf(number));
    // End of the method insert.
    }

    // delete removes characters from start up to (not including) end.
    public StringBuilder delete(int start, int end) {
        // If end is past the text, stop at the end of the text.
        int limit = end > count ? count : end;
        // Check the range.
        checkRange(start, limit, count);
        // Slide the later characters left over the gap.
        System.arraycopy(value, limit, value, start, count - limit);
        // Shorten the count.
        count -= limit - start;
        // Give back this builder.
        return this;
    // End of the method delete.
    }

    // Remove one character.
    public StringBuilder deleteCharAt(int index) {
        // Check the position.
        checkIndex(index);
        // Delete just that one.
        return delete(index, index + 1);
    // End of the method deleteCharAt.
    }

    // replace swaps the characters from start to end with new text.
    public StringBuilder replace(int start, int end, String text) {
        // Keep the end inside the text.
        int limit = end > count ? count : end;
        // Check the range.
        checkRange(start, limit, count);
        // Length of the new text.
        int length = text.length();
        // Make room for the result.
        ensureCapacity(count - (limit - start) + length);
        // Move the tail to where it belongs after the new text.
        System.arraycopy(value, limit, value, start + length, count - limit);
        // Write the new text in.
        text.getChars(0, length, value, start);
        // Adjust the count by the difference.
        count += length - (limit - start);
        // Give back this builder.
        return this;
    // End of the method replace.
    }

    // reverse turns the text backwards.
    public StringBuilder reverse() {
        // Start one finger at each end and move them towards the middle.
        for (int low = 0, high = count - 1; low < high; low++, high--) {
            // Swap the two characters.
            swap(low, high);
        // End of the loop.
        }
        // Look again for two-box characters (like emoji) that are now back to front.
        for (int i = 0; i < count - 1; i++) {
            // A surrogate is one half of such a character; are the halves in the wrong order?
            if (Character.isLowSurrogate(value[i]) && Character.isHighSurrogate(value[i + 1])) {
                // Swap them back.
                swap(i, i + 1);
                // Skip past the pair just fixed.
                i++;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give back this builder.
        return this;
    // End of the method reverse.
    }

    // indexOf finds where a piece of text first appears.
    public int indexOf(String text) {
        // Search from the start.
        return indexOf(text, 0);
    // End of the method indexOf.
    }

    // Search from a chosen position.
    public int indexOf(String text, int fromIndex) {
        // Length of what we look for.
        int length = text.length();
        // Try each possible start (no lower than 0) where it still fits.
        for (int i = fromIndex < 0 ? 0 : fromIndex; i + length <= count; i++) {
            // Does it match here?
            if (matches(i, text)) {
                // Give that position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // Empty text searched past the end gives the length; otherwise -1 means not found.
        return length == 0 && fromIndex >= count ? count : -1;
    // End of the method indexOf.
    }

    // lastIndexOf finds where the text last appears.
    public int lastIndexOf(String text) {
        // Search from the very end.
        return lastIndexOf(text, count);
    // End of the method lastIndexOf.
    }

    // Search backwards from a chosen position.
    public int lastIndexOf(String text, int fromIndex) {
        // The latest place where the text could still fit.
        int last = count - text.length();
        // Walk backwards from there.
        for (int i = fromIndex < last ? fromIndex : last; i >= 0; i--) {
            // Does it match here?
            if (matches(i, text)) {
                // Give that position.
                return i;
            // End of the if block.
            }
        // End of the loop.
        }
        // -1 means not found.
        return -1;
    // End of the method lastIndexOf.
    }

    // substring copies from start to the end.
    public String substring(int start) {
        // Use the two-position version.
        return substring(start, count);
    // End of the method substring.
    }

    // Copy the part from start up to (not including) end.
    public String substring(int start, int end) {
        // Check the range.
        checkRange(start, end, count);
        // Make a new String from that part.
        return new String(value, start, end - start);
    // End of the method substring.
    }

    // Replaces the parent's version.
    @Override
    // Same job, under the CharSequence name.
    public CharSequence subSequence(int start, int end) {
        // Use substring.
        return substring(start, end);
    // End of the method subSequence.
    }

    // Replaces the parent's version.
    @Override
    // compareTo says which builder comes first in dictionary-like order.
    public int compareTo(StringBuilder other) {
        // Let CharSequence compare them.
        return CharSequence.compare(this, other);
    // End of the method compareTo.
    }

    // Replaces the parent's version.
    @Override
    // toString turns the builder into an ordinary String.
    public String toString() {
        // Copy just the used characters.
        return new String(value, 0, count);
    // End of the method toString.
    }

    // Helper: does the text appear at this position?
    private boolean matches(int start, String text) {
        // Check every character.
        for (int i = 0; i < text.length(); i++) {
            // Any difference?
            if (value[start + i] != text.charAt(i)) {
                // Then no match.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // All matched.
        return true;
    // End of the method matches.
    }

    // Helper: swap two characters.
    private void swap(int first, int second) {
        // Keep one aside.
        char temporary = value[first];
        // Move the other into its place.
        value[first] = value[second];
        // Put the saved one in the second place.
        value[second] = temporary;
    // End of the method swap.
    }

    // Helper: check a position that must hold a character.
    private void checkIndex(int index) {
        // Outside the text?
        if (index < 0 || index >= count) {
            // Raise an error.
            throw new StringIndexOutOfBoundsException("Index: " + index + ", length: " + count);
        // End of the if block.
        }
    // End of the method checkIndex.
    }

    // Helper: check a position for inserting (the end is allowed).
    private void checkPosition(int offset) {
        // Outside 0 to length?
        if (offset < 0 || offset > count) {
            // Raise an error.
            throw new StringIndexOutOfBoundsException("Offset: " + offset + ", length: " + count);
        // End of the if block.
        }
    // End of the method checkPosition.
    }

    // Helper: check that a start-to-end range is sensible.
    private static void checkRange(int start, int end, int length) {
        // Negative start, backwards range, or too far?
        if (start < 0 || start > end || end > length) {
            // throw raises an error...
            throw new StringIndexOutOfBoundsException(
                    // ...with a message showing the bad numbers.
                    "Range: " + start + ", " + end + ", length: " + length);
        // End of the if block.
        }
    // End of the method checkRange.
    }
// End of the class StringBuilder.
}
