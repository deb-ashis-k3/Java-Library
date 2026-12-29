// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// A program that adds the smallest and the biggest number.
public class SumOfMinAndMax {

    // The main method is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbers).
        int[] arr = { 1, 2, 3, 4, 5, 6, 7, 8 };
        // Find the answer and print it.
        System.out.println(solve(arr));
    // End of the method main.
    }

    // Return smallest plus biggest; long holds very big results.
    static long solve(int[] arr) {
        // If there are no numbers...
        if (arr == null || arr.length == 0)
            // ...answer 0.
            return 0;
        // Start "min" as the biggest possible int, so any number beats it.
        int min = Integer.MAX_VALUE;
        // Start "max" as the smallest possible int, so any number beats it.
        int max = Integer.MIN_VALUE;
        // Look at each number one by one (a loop).
        for (int value : arr) {
            // Keep the bigger of this number and max.
            max = Math.max(value, max);
            // Keep the smaller of this number and min.
            min = Math.min(value, min);
        // End of the loop.
        }
        // Turn max into a long before adding, so the sum cannot overflow.
        return (long) max + min;
    // End of the method solve.
    }
// End of the class SumOfMinAndMax.
}
