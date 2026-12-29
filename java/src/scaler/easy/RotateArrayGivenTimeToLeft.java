// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// A program that rotates a list of numbers to the left: items leaving the front come back at the end.
public class RotateArrayGivenTimeToLeft {

    // "main" is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) holding 1 to 6.
        int[] arr = { 1, 2, 3, 4, 5, 6 };
        // Rotate it 3 steps and print the result as text.
        System.out.println(Arrays.toString(solve(arr, 3)));
    // End of the method main.
    }

    // Rotate the array left by "queries" steps and return it.
    static int[] solve(int[] arr, int queries) {
        // If there is no array, or it is empty...
        if (arr == null || arr.length == 0) {
            // ...there is nothing to rotate.
            return arr;
        // End of the if block.
        }
        // How many numbers there are.
        int size = arr.length;
        // Turning a full circle changes nothing, so keep only the remainder. Careful: a negative number of steps would crash below.
        queries = queries % size;
        // Reverse the back part (from position "queries" to the end).
        reverse(arr, queries, size - 1);
        // Reverse the front part.
        reverse(arr, 0, queries - 1);
        // Reverse everything; now the array is rotated left.
        reverse(arr, 0, size - 1);
        // Return the same array, now changed.
        return arr;
    // End of the method solve.
    }

    // Flip the order of the numbers between positions "start" and "end".
    static void reverse(int[] arr, int start, int end) {
        // Loop (repeat) while the two ends have not met.
        while (start < end) {
            // Keep the left number safe in "temp".
            int temp = arr[start];
            // Put the right number on the left.
            arr[start] = arr[end];
            // Put the saved number on the right.
            arr[end] = temp;
            // Move the left marker inward.
            start++;
            // Move the right marker inward.
            end--;
        // End of the loop.
        }
    // End of the method reverse.
    }
// End of the class RotateArrayGivenTimeToLeft.
}
