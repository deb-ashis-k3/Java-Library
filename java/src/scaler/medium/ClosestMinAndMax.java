// This file lives in the folder (package) called scaler.medium.
package scaler.medium;

// Puzzle: find the shortest run of neighbours that holds both the smallest and the biggest number.
public class ClosestMinAndMax {
    // main is where the program starts.
    public static void main(String[] args) {
        // An array is a numbered row of values.
        int[] arr = { 2, 6, 1, 6, 9 };
        // Print the answer from the first (slower) method.
        System.out.println("count " + getClosestMinAndMaxLength(arr));
        // Print the answer from the second (faster) method.
        System.out.println("count " + getClosestMinAndMaxLength1(arr));
    // End of the method main.
    }

    // Method 1: try every starting point.
    static int getClosestMinAndMaxLength(int[] arr) {
        // No array, or an empty one?
        if (arr == null || arr.length == 0)
            // Then the answer is 0.
            return 0;
        // n is how many numbers there are.
        int n = arr.length;
        // Start by guessing the first number is the biggest.
        int max = arr[0];
        // And also the smallest.
        int min = arr[0];
        // A loop repeats code: look at each number.
        for (int value : arr) {
            // Keep the smaller one.
            min = Math.min(min, value);
            // Keep the bigger one.
            max = Math.max(max, value);
        // End of the loop.
        }
        // Are all numbers the same?
        if (max == min)
            // Then one number is enough.
            return 1;

        // The best length so far; the whole array always works.
        int ans = n;

        // Try each starting position.
        for (int i = 0; i < n; i++) {
            // Have we seen the smallest yet? (a boolean is true or false)
            boolean hasMin = false;
            // Have we seen the biggest yet?
            boolean hasMax = false;
            // Stretch the run to the right.
            for (int j = i; j < n; j++) {
                // Is this the smallest number?
                if (arr[j] == min)
                    // Yes, we saw it.
                    hasMin = true;
                // Is this the biggest number?
                if (arr[j] == max)
                    // Yes, we saw it.
                    hasMax = true;
                // Do we have both?
                if (hasMin && hasMax) {
                    // Keep the shorter length (j - i + 1 counts both ends).
                    ans = Math.min(ans, j - i + 1);
                    // Stop stretching; longer cannot be better.
                    break;
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the loop.
        }
        // Give the shortest length.
        return ans;
    // End of the method getClosestMinAndMaxLength.
    }

    // Method 2: go through the array just once.
    static int getClosestMinAndMaxLength1(int[] arr) {
        // No array, or an empty one?
        if (arr == null || arr.length == 0)
            // Then the answer is 0.
            return 0;

        // How many numbers.
        int n = arr.length;
        // First guess for the smallest.
        int min = arr[0];
        // First guess for the biggest.
        int max = arr[0];

        // Look at each number.
        for (int value : arr) {
            // Keep the smaller.
            min = Math.min(min, value);
            // Keep the bigger.
            max = Math.max(max, value);
        // End of the loop.
        }
        // All the same?
        if (min == max)
            // Then the answer is 1.
            return 1;

        // The best length, starting with a huge number.
        int ans = Integer.MAX_VALUE;
        // Where we last saw the smallest; -1 means not yet.
        int minIndex = -1;
        // Where we last saw the biggest.
        int maxIndex = -1;

        // Walk along the array.
        for (int i = 0; i < n; i++) {
            // Is this the smallest?
            if (arr[i] == min) {
                // Remember its position.
                minIndex = i;
                // Have we already seen the biggest?
                if (maxIndex != -1) {
                    // Measure from there to here and keep the shortest.
                    ans = Math.min(ans, i - maxIndex + 1);
                // End of the if block.
                }
            // End of the if block.
            }
            // Is this the biggest?
            if (arr[i] == max) {
                // Remember its position.
                maxIndex = i;
                // Have we already seen the smallest?
                if (minIndex != -1) {
                    // Measure from there to here and keep the shortest.
                    ans = Math.min(ans, i - minIndex + 1);
                // End of the if block.
                }
            // End of the if block.
            }
        // End of the loop.
        }
        // Give the answer.
        return ans;
    // End of the method getClosestMinAndMaxLength1.
    }
// End of the class ClosestMinAndMax.
}
