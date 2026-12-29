// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// Reverses part of a list of numbers.
public class ReverseInRange {

    // The program starts running here.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) of numbers.
        int[] arr = { 1, 2, 3, 4, 5, 6 };
        // Reverse positions 0 to 2 (counting from 0) and print the whole array.
        System.out.println(Arrays.toString(reverse(arr, 0, 2)));
    // End of the method main.
    }

    // Flips the numbers from position start to end, changing the original array; positions must be inside the array.
    static int[] reverse(int[] arr, int start, int end) {
        // Loop (repeat) while the two ends have not met.
        while (start < end) {
            // Keep the left number safe.
            int temp = arr[start];
            // Copy the right number to the left.
            arr[start] = arr[end];
            // Put the saved number on the right.
            arr[end] = temp;
            // Move the left end inward.
            start++;
            // Move the right end inward.
            end--;
        // End of the loop.
        }
        // Return the same, now changed, array.
        return arr;
    // End of the method reverse.
    }
// End of the class ReverseInRange.
}
