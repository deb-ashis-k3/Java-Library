// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Counts how many numbers have at least one bigger number in the list.
public class CountOfElementsGreaterThanItself {

    // The main method is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbers).
        int[] arr = { 2, 1, 3 };
        // Find the answer and print it.
        System.out.println(solve(arr));
    // End of the method main.
    }

    // Return how many numbers are smaller than the biggest one.
    static int solve(int[] arr) {
        // Start the biggest-so-far as the smallest possible int.
        int max = Integer.MIN_VALUE;
        // How many times we have seen that biggest number.
        int maxCount = 0;
        // Look at each number one by one (a loop).
        for (int value : arr) {
            // Found a new biggest number?
            if (value > max) {
                // Remember it.
                max = value;
                // We have seen it once so far.
                maxCount = 1;
            // Otherwise, is it equal to the biggest?
            } else if (value == max) {
                // Then count one more copy.
                maxCount++;
            // End of the else-if block.
            }
        // End of the loop.
        }
        // Every number except the copies of the biggest has something bigger than it.
        return arr.length - maxCount;
    // End of the method solve.
    }
// End of the class CountOfElementsGreaterThanItself.
}
