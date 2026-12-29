// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// A program that answers "what is the sum from here to there?" many times.
public class RangeSumQuery {
    // The main method is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbered boxes, counted from 0) of numbers.
        int[] arr = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        // Questions: each pair is a first and last position to add up.
        int[][] queries = { { 1, 3 }, { 4, 6 } };
        // Work out all the answers and print them as text.
        System.out.println(Arrays.toString(rangeSum(arr, queries)));

    // End of the method main.
    }

    // Return one sum for each question; A holds the numbers and B the questions.
    public static long[] rangeSum(int[] A, int[][] B) {
        // If either input is missing (null)...
        if (A == null || B == null)
            // ...give back an empty array.
            return new long[] {};

        // How many numbers there are.
        int aSize = A.length;
        // A prefix-sum array: box i holds the total of the first i numbers (box 0 is 0); long holds very big numbers.
        long[] prefixArr = new long[aSize + 1];

        // Visit positions 1 to the end (a loop repeats the step).
        for (int i = 1; i <= aSize; i++) {
            // New total = previous total plus the next number.
            prefixArr[i] = prefixArr[i - 1] + A[i - 1];
        // End of the loop.
        }

        // How many questions there are.
        int querySize = B.length;
        // A box for each answer.
        long[] result = new long[querySize];
        // Handle each question.
        for (int i = 0; i < querySize; i++) {
            // The first position of this question.
            int left = B[i][0];
            // The last position of this question (included).
            int right = B[i][1];
            // Total up to right minus total before left gives the sum in between; bad positions are not checked.
            result[i] = prefixArr[right + 1] - prefixArr[left];
        // End of the loop.
        }
        // Give back all the answers.
        return result;

    // End of the method rangeSum.
    }
// End of the class RangeSumQuery.
}
