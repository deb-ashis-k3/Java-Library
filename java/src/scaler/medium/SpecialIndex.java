// This file lives in the folder (package) called scaler.medium.
package scaler.medium;

// A class (blueprint) that counts "special" positions in an array (a row of numbers).
public class SpecialIndex {
    // The program starts here.
    public static void main(String[] args) {
        // Make a sample array.
        int[] arr = { 2, 1, 6, 4 };
        // Print how many positions are special.
        System.out.println(getSpecialIndex(arr));
    // End of the method main.
    }

    // Count positions where removing that number makes the even-position and odd-position totals equal.
    static int getSpecialIndex(int[] arr) {

        // If there is no array or it is empty...
        if (arr == null || arr.length == 0)
            // ...the answer is 0.
            return 0;
        // Total of even positions to the left.
        int leftEven = 0;
        // Total of odd positions to the left.
        int leftOdd = 0;
        // Total of even positions to the right.
        int rightEven = 0;
        // Total of odd positions to the right.
        int rightOdd = 0;
        // How many special positions found.
        int count = 0;
        // The number of items.
        int N = arr.length;
        // Go through every position (a loop repeats steps).
        for (int i = 0; i < N; i++) {
            // Is the position even? (% gives the remainder.)
            if (i % 2 == 0) {
                // Add to the even total.
                rightEven += arr[i];
            // Otherwise...
            } else {
                // ...add to the odd total.
                rightOdd += arr[i];
            // End of the else block.
            }
        // End of the loop.
        }

        // Now try removing each position in turn.
        for (int i = 0; i < N; i++) {
            // Is this position even?
            if (i % 2 == 0) {
                // Take it out of the right-side even total.
                rightEven -= arr[i];
            // Otherwise...
            } else {
                // ...take it out of the right-side odd total.
                rightOdd -= arr[i];
            // End of the else block.
            }
            // After removal, later numbers shift one place, so right odds become evens.
            int newEven = leftEven + rightOdd;
            // And right evens become odds.
            int newOdd = leftOdd + rightEven;
            // Are the two totals equal?
            if (newEven == newOdd)
                // Count this position.
                count += 1;

            // Now this number moves to the left side: is its position even?
            if (i % 2 == 0) {
                // Add it to the left even total.
                leftEven += arr[i];
            // Otherwise...
            } else {
                // ...add it to the left odd total.
                leftOdd += arr[i];
            // End of the else block.
            }
        // End of the loop.
        }
        // Return the count.
        return count;
    // End of the method getSpecialIndex.
    }
// End of the class SpecialIndex.
}