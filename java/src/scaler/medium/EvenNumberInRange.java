// This file lives in the folder (package) called scaler.medium.
package scaler.medium;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// For each question "how many even numbers are between two positions?", find the answer quickly.
public class EvenNumberInRange {
    // The program starts running here.
    public static void main(String[] args) {

        // An array (a row of numbered boxes) of numbers.
        int[] arr = { 1, 2, 3, 4, 5 };
        // Each question is a pair: first position and last position (both included, counting from 0).
        int[][] queries = { { 0, 2 }, { 2, 4 }, { 1, 4 } };
        // Solve all the questions and print the answers.
        System.out.println(Arrays.toString(getEvenNumberRange(arr, queries)));


    // End of the method main.
    }

    // Returns one answer for each question.
    static int[] getEvenNumberRange(int[] arr, int[][] queries) {
        // If either input is missing (null)...
        if (arr == null || queries == null)
            // return an empty array.
            return new int[0];

        // How many numbers there are.
        int n = arr.length;
        // A running total array: box i says how many evens are in the first i numbers.
        int[] prefixArr = new int[n + 1];
        // Loop (repeat) over the numbers.
        for (int i = 1; i <= n; i++) {
            // Previous total, plus 1 if this number is even (% 2 == 0 means it divides by 2).
            prefixArr[i] = prefixArr[i - 1] + (arr[i-1] % 2 == 0 ? 1 : 0);
        // End of the loop.
        }
        // Room for one answer per question.
        int [] result = new int[queries.length];

        // Go through the questions.
        for(int i=0; i< queries.length; i++){
            // First position of this question.
            int left = queries[i][0];
            // Last position of this question.
            int right = queries[i][1];
            // Evens up to the last position minus evens before the first leaves the evens in between.
            result[i]= prefixArr[right+1] - prefixArr[left];

        // End of the loop.
        }

        // Return all the answers.
        return result;

    // End of the method getEvenNumberRange.
    }
// End of the class EvenNumberInRange.
}
