// This file lives in the folder (package) called scaler.medium.
package scaler.medium;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// Puzzle: for many ranges, add up the numbers that sit at odd positions (1, 3, 5...).
public class SumOfOddIndexEleInRange {
    // main is where the program starts.
    public static void main(String[] args) {
        // An array is a numbered row of values; positions start at 0.
        int[] arr = { 2, 8, 3, 9, 15 };
        // Each query is a pair: left and right end of a range.
        int[][] queries = { { 1, 4 }, { 0, 2 }, { 2, 3 } };
        // Work out all the answers and print them.
        System.out.println(Arrays.toString(sumOfOddIndexedElements(arr, queries)));
    // End of the method main.
    }

    // The method that answers every query; long holds very large numbers.
    static long[] sumOfOddIndexedElements(int[] arr, int[][] queries) {
        // No array, or an empty one?
        if (arr == null || arr.length == 0)
            // Then give back an empty answer.
            return new long[0];

        // N is how many numbers there are.
        int N = arr.length;
        // A prefix array: slot i holds the odd-position total of the first i numbers.
        long[] prefixArr = new long[N + 1];
        // One answer slot per query.
        long[] response = new long[queries.length];

        // A loop repeats code: fill the prefix array.
        for (int i = 1; i <= N; i++) {
            // The matching position in the original array.
            int idx =i-1;
            // If the position is odd, add the number; otherwise copy the previous total.
            prefixArr[i] = (idx % 2 != 0) ? prefixArr[idx] + arr[idx] : prefixArr[idx];
        // End of the loop.
        }
        // Go through each query.
        for (int i = 0; i < queries.length; i++) {
            // Left end of the range.
            int left = queries[i][0];
            // Right end of the range.
            int right = queries[i][1];
            // Total up to right, minus total before left, gives the range.
            response[i] = prefixArr[right + 1] - prefixArr[left];
        // End of the loop.
        }
        // Give back the answers.
        return response;
    // End of the method sumOfOddIndexedElements.
    }

// End of the class SumOfOddIndexEleInRange.
}
