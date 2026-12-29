// This file lives in the folder (package) called scaler.medium.
package scaler.medium;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// This program adds up the numbers at even positions inside chosen parts of an array (a numbered row of boxes).
public class SumOfEvenIdxRange {
    // main is where the program starts running.
    public static void main(String[] args) {

        // The array of numbers we will work with; positions start at 0.
        int[] arr = { 1, 2, 3, 4, 5, 6, 7, 8 };
        // Each query is a pair {left, right}: the first and last position to look at.
        int[][] queries = { { 1, 3 }, { 1, 4 } };

        // Work out all the answers, turn them into text and print them.
        System.out.println(Arrays.toString(getEvenIndexElE(arr, queries)));
    // End of the method main.
    }

    // Takes the numbers and the queries, and gives back one sum per query (long holds very big whole numbers).
    static long[] getEvenIndexElE(int[] arr, int[][] queries) {
        // If the numbers or the queries are missing (null means nothing)...
        if (arr == null || queries == null)
            // ...give back an empty array.
            return new long[0];

        // A prefix array stores running totals: box i holds the sum of even-position numbers among the first i numbers. long avoids overflow.
        long[] prefixArr = new long[arr.length + 1];
        // One answer box for each query.
        long[] response = new long[queries.length];
        // Before looking at any number, the total is 0.
        prefixArr[0] = 0;
        // A loop repeats work: here i counts from 1 up to the number of items.
        for (int i = 1; i <= arr.length; i++) {
            // idx is the position in the original array that matches this total.
            int idx = i - 1;
            // If the position is even (no remainder when divided by 2), add its number to the last total; otherwise just copy the last total.
            prefixArr[i] = ((idx) % 2 == 0) ? prefixArr[idx] + arr[idx] : prefixArr[idx];
        // End of the loop.
        }
        // Now answer the queries one by one.
        for (int i = 0; i < queries.length; i++) {
            // The first position of this query.
            int left = queries[i][0];
            // The last position of this query.
            int right = queries[i][1];
            // Total up to right minus total before left leaves only the part we want, without adding again.
            response[i] = prefixArr[right + 1] - prefixArr[left];
        // End of the loop.
        }
        // Give back all the answers.
        return response;
    // End of the method getEvenIndexElE.
    }
// End of the class SumOfEvenIdxRange.
}
