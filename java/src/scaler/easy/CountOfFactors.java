// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// This program counts the factors of a number: the whole numbers that divide it with nothing left over.
public class CountOfFactors {

    // main is where the program starts running.
    public static void main(String[] args) {
        // Count the factors of 4 and print the answer.
        System.out.println(solve(4));
    // End of the method main.
    }

    // solve takes a number n and gives back how many factors it has.
    static int solve(int n) {
        // If n is 0 or less...
        if (n <= 0)
            // ...we answer 0.
            return 0;
        // The number of factors found so far.
        int counter = 0;
        // A loop: try i = 1, 2, 3 ... only up to the square root of n, because factors come in pairs.
        for (int i = 1; i <= n / i; i++) {
            // % gives the remainder; 0 means i divides n exactly.
            if (n % i == 0) {
                // Are i and its partner n / i the same number (like 2 x 2 = 4)?
                if (i == n / i) {
                    // Then count it only once.
                    counter++;
                // Otherwise the two factors are different.
                } else {
                    // Count both i and its partner.
                    counter += 2;
                // End of the else block.
                }
            // End of the if block.
            }
        // End of the loop.
        }
        // Give back the total number of factors.
        return counter;
    // End of the method solve.
    }
// End of the class CountOfFactors.
}
