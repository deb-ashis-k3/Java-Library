// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Puzzle: each second you may add 1 to one number; how many seconds until all numbers are equal?
public class TimeToEquality {

    // "main" is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) of example numbers.
        int[] arr = { 2, 4, 1, 3, 2 };
        // Work out the answer and print it.
        System.out.println(solution(arr));
    // End of the method main.
    }

    // Return the seconds needed; "long" holds very big whole numbers.
    static long solution(int[] arr) {
        // If there is no array, or it is empty...
        if (arr == null || arr.length == 0)
            // ...no time is needed.
            return 0;
        // Start the biggest value at the smallest possible int.
        int max = Integer.MIN_VALUE;
        // The running total.
        long sum = 0;
        // Loop (repeat) over each number.
        for (int value : arr) {
            // Keep the biggest one.
            max = Math.max(value, max);
            // Add it to the total.
            sum += value;
        // End of the loop.
        }
        // Every number must rise to the biggest: (count x biggest) minus the current total.
        return (long) arr.length * max - sum;
    // End of the method solution.
    }
// End of the class TimeToEquality.
}
