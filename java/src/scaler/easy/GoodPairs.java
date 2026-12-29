// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Borrow all the ready-made tools from java.util.
import java.util.*;

// Problem: are there two numbers in the list that add up to a target? Each method answers 1 for yes, 0 for no.
public class GoodPairs {

    // The program starts running here.
    public static void main(String[] args) {
        // An array (a row of numbered boxes) of numbers.
        int[] arr = { 1, 2, 3, 4, 5, 6, 7, 8 };
        // The sum we are looking for.
        int target = 7;
        // Print the answer from the first way.
        System.out.println(approach1(arr, target));
        // Print the answer from the second way.
        System.out.println(approach2(arr, target));
        // Print the answer from the third way.
        System.out.println(approach3(arr, target));
    // End of the method main.
    }

    // Way 1: try every pair (simple but slow for big lists).
    static int approach1(int[] arr, int target) {
        // How many numbers there are.
        int size = arr.length;
        // Loop (repeat): pick the first number, stopping before the last one.
        for (int i = 0; i < size - 1; i++) {
            // Pick a second number that comes after the first.
            for (int j = i + 1; j < size; j++) {
                // Do the two add up to the target?
                if (arr[i] + arr[j] == target)
                    // Yes, so answer 1 right away.
                    return 1;
            // End of the loop.
            }
        // End of the loop.
        }
        // No pair worked.
        return 0;
    // End of the method approach1.
    }

    // Way 2: sort the numbers, then close in from both ends.
    static int approach2(int[] arr, int target) {
        // Copy the array so the original is not changed.
        int[] sorted = arr.clone();
        // Sort the copy from small to big.
        Arrays.sort(sorted);
        // A finger on the smallest number.
        int left = 0;
        // A finger on the biggest number.
        int right = sorted.length - 1;
        // Keep going while the fingers are on two different boxes.
        while (left < right) {
            // Add the two numbers.
            int sum = sorted[left] + sorted[right];
            // Is it the target?
            if (sum == target) {
                // Yes.
                return 1;
            // Is the sum too small?
            } else if (sum < target) {
                // Move the left finger to a bigger number.
                left++;
            // Otherwise it is too big...
            } else {
                // so move the right finger to a smaller number.
                right--;
            // End of the else block.
            }
        // End of the loop.
        }
        // No pair found.
        return 0;
    // End of the method approach2.
    }

    // Way 3: remember numbers already seen (usually the fastest).
    static int approach3(int[] arr, int target) {
        // A HashSet is a bag with very quick "is it there?" checks.
        HashSet<Integer> hSet = new HashSet<>();
        // Look at each number once.
        for (int value : arr) {
            // The partner this number needs to reach the target.
            int complement = target - value;
            // Have we already seen the partner?
            if (hSet.contains(complement)) {
                // Then a pair exists.
                return 1;
            // End of the if block.
            }
            // Remember this number for later.
            hSet.add(value);
        // End of the loop.
        }
        // No pair found.
        return 0;
    // End of the method approach3.
    }
// End of the class GoodPairs.
}
