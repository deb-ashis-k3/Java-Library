// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// Puzzle: how many +1 or -1 steps make all the numbers equal?
public class TimeToEquality2 {

    // main is where the program starts.
    public static void main(String[] args) {
        // An array is a numbered row of values.
        int[] arr = { 2, 4, 3, 2 };
        // Work out the answer and print it.
        System.out.println(solve(arr));
    // End of the method main.
    }

    // long holds very large whole numbers.
    static long solve(int[] arr) {
        // No array, or an empty one?
        if (arr == null || arr.length == 0)
            // Then no steps are needed.
            return 0;
        // Make a copy so the original stays unchanged.
        int[] sorted = arr.clone();
        // Sort the copy from small to big.
        Arrays.sort(sorted);
        // The median (middle value) is the best number to meet at.
        int median = sorted[sorted.length / 2];
        // A running total of steps.
        long operations = 0;
        // A loop repeats code: visit each number.
        for (int value : sorted)
            // Add its distance from the median (abs ignores the minus sign).
            operations += Math.abs((long) value - median);
        // Give the total.
        return operations;
    // End of the method solve.
    }
// End of the class TimeToEquality2.
}
