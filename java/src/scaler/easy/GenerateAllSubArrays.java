// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made Arrays from Java so we can use it here.
import java.util.Arrays;

// Puzzle: list every subarray (a run of neighbouring items).
public class GenerateAllSubArrays {
    // main is where the program starts.
    public static void main(String[] args) {
        // An array is a numbered row of values.
        int[] arr = { 1, 2, 3, 4, 5, 6, 7 };
        // Build all the runs and print them.
        System.out.println(Arrays.deepToString(getAllSubArrays(arr)));
    // End of the method main.
    }

    // Takes an array and returns an array of arrays.
    public static int[][] getAllSubArrays(int[] arr) {
        // No array, or an empty one?
        if (arr == null || arr.length == 0)
            // Then there are no runs.
            return new int[0][0];

        // How many numbers there are.
        int arrLen = arr.length;
        // The number of runs is n x (n + 1) / 2.
        int subArrayLen = (arrLen * (arrLen + 1)) / 2;
        // The next free slot in the answer.
        int idx = 0;
        // The answer: one slot per run.
        int[][] response = new int[subArrayLen][];
        // A loop repeats code: choose where a run starts.
        for (int i = 0; i < arrLen; i++) {
            // Choose where it ends.
            for (int j = i; j < arrLen; j++) {
                // Its length, counting both ends.
                int len = j - i + 1;
                // Make an array of that size.
                response[idx] = new int[len];
                // Copy that stretch of numbers into it.
                System.arraycopy(arr, i, response[idx], 0, len);
                // Move to the next slot.
                idx++;
            // End of the loop.
            }
        // End of the loop.
        }
        // Give back all the runs.
        return response;

    // End of the method getAllSubArrays.
    }
// End of the class GenerateAllSubArrays.
}
