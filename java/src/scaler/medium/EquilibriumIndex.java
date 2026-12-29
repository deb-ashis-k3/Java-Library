// This file lives in the folder (package) called scaler.medium.
package scaler.medium;

// A class (blueprint) that finds a balance point in an array (a row of numbers).
public class EquilibriumIndex {
    // The program starts here.
    public static void main(String[] args) {
        // Make a sample array.
        int[] arr = { -7, 1, 5, 2, -4, 3, 0 };
        // Print the balance position.
        System.out.println(getEquilibriumIndex(arr));
    // End of the method main.
    }

    // Find the first position where the left total equals the right total.
    static int getEquilibriumIndex(int[] arr) {
        // If there is no array or it is empty...
        if (arr == null || arr.length == 0)
            // ...return -1, meaning "none".
            return -1;

        // The number of items.
        int n = arr.length;
        // Total of everything; long holds very big numbers.
        long totalSum = 0;
        // Total of the items to the left.
        long leftSum = 0;

        // Visit every number (a loop repeats steps).
        for (int value : arr) {
            // Add it to the total.
            totalSum += value;
        // End of the loop.
        }

        // Check each position.
        for (int i = 0; i < n; i++) {
            // Right total = everything minus left minus this number.
            long rightSum = totalSum - leftSum - arr[i];
            // Are both sides equal?
            if (leftSum == rightSum) {
                // Return this position.
                return i;
            // End of the if block.
            }
            // Move this number to the left total.
            leftSum += arr[i];
        // End of the loop.
        }
        // No balance point found.
        return -1;

    // End of the method getEquilibriumIndex.
    }
// End of the class EquilibriumIndex.
}
