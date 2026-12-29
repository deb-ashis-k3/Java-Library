// This file lives in the folder (package) called scaler.easy.
package scaler.easy;


// A program that uses prefix sums (running totals) to add up part of a list.
public class PrefixSum {
    // The main method is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbers, positions counted from 0).
        int[] arr = { -2, 4, 1, 5, 2 };
        // Print the sum from position 1 to position 2 (that is 4 + 1).
        System.out.println(getIndexBasedSum(arr, 1, 2));
    // End of the method main.
    }

    // Return the sum of the numbers from position left to right, both included.
    static long getIndexBasedSum(int[] arr, int left, int right) {
        // If there are no numbers...
        if (arr == null || arr.length == 0) {
            // ...answer 0 (the L means a long, a big whole number).
            return 0L;
        // End of the if block.
        }
        // Box i will hold the total of the first i numbers; box 0 stays 0.
        long[] prefixArr = new long[arr.length + 1];
        // Fill the totals one by one (a loop).
        for (int i = 1; i <= arr.length; i++) {
            // New total = previous total plus the next number.
            prefixArr[i] = prefixArr[i - 1] + arr[i - 1];
        // End of the loop.
        }

        // Total up to right minus total before left; bad positions are not checked.
        return prefixArr[right + 1] - prefixArr[left];
    // End of the method getIndexBasedSum.
    }
// End of the class PrefixSum.
}
