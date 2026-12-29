// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Puzzle: take exactly B numbers from the two ends of a list so their total is as big as possible.
public class PickFromBothSides {
    // "main" is where the program starts.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) of example numbers.
        int[] arr = { 5, -2, 3, 1, 2 };
        // We must take 3 numbers.
        int b = 3;
        // Work out the best total and print it.
        System.out.println(solve(arr, b));
    // End of the method main.
    }

    // Return the biggest total; A is the numbers, B is how many to take.
    public static int solve(int[] A, int B) {

        // N is how many numbers there are.
        int N = A.length;
        // Will hold the sum of all numbers.
        int totalSum = 0;
        // The numbers we do NOT take form one unbroken block (a "window") of this length.
        int windowSize = N - B;
        // Sum of the current window.
        int windowSum = 0;
        // Smallest window sum seen so far.
        int minWindowSum = 0;

        // Loop (repeat) over every number...
        for (int value : A)
            // ...adding it to the total.
            totalSum += value;

        // Go through the first window.
        for (int i = 0; i < windowSize; i++) {
            // Add up its numbers.
            windowSum += A[i];
        // End of the loop.
        }
        // So far it is the smallest.
        minWindowSum = windowSum;

        // Now slide the window one step at a time to the end.
        for (int i = windowSize; i < N; i++) {
            // Add the number entering and subtract the one leaving.
            windowSum += A[i] - A[i - windowSize];
            // Remember the smallest sum.
            minWindowSum = Math.min(minWindowSum, windowSum);
        // End of the loop.
        }

        // Total minus the smallest left-behind block gives the biggest total we can take.
        return totalSum - minWindowSum;

    // End of the method solve.
    }
// End of the class PickFromBothSides.
}
