// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// A class (blueprint) that slides an array (a row of numbers) around to the right.
public class RotateArrayGivenTimeToRight {

    // The program starts here.
    public static void main(String[] args) {
        // Make a sample array.
        int[] arr = { 1, 2, 3, 4, 5, 6 };
        // Rotate it by 2 and print it.
        System.out.println(Arrays.toString(solve(arr, 2)));
    // End of the method main.
    }

    // Rotate the array right by "queries" steps.
    static int[] solve(int[] arr, int queries) {
        // If there is no array or it is empty...
        if (arr == null || arr.length == 0)
            // ...return an empty array.
            return new int[] {};
        // How many items there are.
        int size = arr.length;
        // Skip full circles by keeping the remainder (%). Careful: a negative number stays negative and causes a crash.
        queries = queries % size;
        // Step 1: flip the whole array.
        rotate(arr, 0, size - 1);
        // Step 2: flip the first "queries" items back.
        rotate(arr, 0, queries - 1);
        // Step 3: flip the rest back; the array is now rotated.
        rotate(arr, queries, size - 1);

        // Return the changed array.
        return arr;
    // End of the method solve.
    }

    // Helper: flip the items between two positions.
    static int[] rotate(int[] arr, int start, int end) {
        // While the two ends have not met (a loop repeats steps)...
        while (start < end) {
            // Keep the left item safe.
            int temp = arr[start];
            // Move the right item to the left.
            arr[start] = arr[end];
            // Put the saved item on the right.
            arr[end] = temp;
            // Move the left end inward.
            start++;
            // Move the right end inward.
            end--;
        // End of the loop.
        }
        // Return the array.
        return arr;
    // End of the method rotate.
    }
// End of the class RotateArrayGivenTimeToRight.
}
