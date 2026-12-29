// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow the ready-made HashMap from Java so we can use it here.
import java.util.HashMap;

// Puzzle: how many numbers must be changed so that all numbers become the same?
public class TimeToEquality3 {

    // "main" is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) of example numbers.
        int[] arr = { 2, 4, 1, 3, 2 };
        // Work out the answer and print it.
        System.out.println(solution(arr));
    // End of the method main.
    }

    // Return how many numbers need changing.
    static int solution(int[] arr) {
        // If there is no array, or it is empty...
        if (arr == null || arr.length == 0) {
            // ...nothing needs changing.
            return 0;
        // End of the if block.
        }
        // A HashMap is a lookup table: here it stores number -> how many times seen.
        HashMap<Integer, Integer> frequency = new HashMap<>();
        // The highest count so far.
        int maxFrequency = 0;
        // Loop (repeat) over each number.
        for (int value : arr) {
            // Its old count (0 if new) plus one.
            int count = frequency.getOrDefault(value, 0) + 1;
            // Save the new count.
            frequency.put(value, count);
            // Keep the biggest count.
            maxFrequency = Math.max(maxFrequency, count);
        // End of the loop.
        }
        // Keep the most common number and change all the others.
        return arr.length - maxFrequency;
    // End of the method solution.
    }
// End of the class TimeToEquality3.
}
