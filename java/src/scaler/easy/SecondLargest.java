// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Finds the second biggest number in a list.
public class SecondLargest {
    // The program starts running here.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) of numbers.
        int[] arr = { 12, 3, 4, 5, 6, 7 };
        // Work out the answer and print it.
        System.out.println(solve(arr));
    // End of the method main.
    }

    // Returns the second biggest different value, or -1 if there is none.
    static int solve(int[] arr) {
        // Biggest so far; starts as the smallest possible long (a big-range whole number).
        long max = Long.MIN_VALUE;
        // Second biggest so far, starting the same way.
        long secondMax = Long.MIN_VALUE;
        // Loop (repeat) over every number.
        for (int value : arr) {
            // Is it bigger than the biggest?
            if (value > max) {
                // The old biggest drops to second place.
                secondMax = max;
                // This is the new biggest.
                max = value;
            // Or is it below the biggest but above second place? (A repeat of the biggest is ignored.)
            } else if (max > value && secondMax < value) {
                // Then it is the new second.
                secondMax = value;
            // End of the else-if block.
            }
        // End of the loop.
        }
        // If second never changed answer -1, otherwise turn it back into an int.
        return secondMax == Long.MIN_VALUE ? -1 : (int) secondMax;
    // End of the method solve.
    }
// End of the class SecondLargest.
}