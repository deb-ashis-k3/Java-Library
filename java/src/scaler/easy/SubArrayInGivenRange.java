// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow all the ready-made tools from java.util.
import java.util.*;

// This program copies a chosen part of an array (a numbered row of boxes) into a new array.
public class SubArrayInGivenRange {
    // main is where the program starts running.
    public static void main(String[] args) {
        // The array of numbers; positions start at 0.
        int[] arr = { -2, 4, 1, 5, 2 };

        // Copy positions 0 to 2, turn them into text and print. System.err is the error output, so it may show in red.
        System.err.println(Arrays.toString(getSubArrayInRange(arr, 0, 2)));

    // End of the method main.
    }

    // Takes an array and a start and end position, and gives back the numbers between them, both ends included.
    static int[] getSubArrayInRange(int[] arr, int start, int end) {
        // If there is no array, or it is empty...
        if (arr == null || arr.length == 0)
            // ...give back an empty array.
            return new int[0];

        // Make a new array with just enough boxes. Careful: start and end are not checked, so wrong values can crash the program.
        int[] rangeSubArray = new int[end - start + 1];
        // The next free box in the new array.
        int idx = 0;
        // A loop: visit every position from start to end.
        for (int i = start; i <= end; i++) {
            // Copy the number across, then move to the next free box (idx++).
            rangeSubArray[idx++] = arr[i];
        // End of the loop.
        }
        // Give back the copied part.
        return rangeSubArray;
    // End of the method getSubArrayInRange.
    }
// End of the class SubArrayInGivenRange.
}
