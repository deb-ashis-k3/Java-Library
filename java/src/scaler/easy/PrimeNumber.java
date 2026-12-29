// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// Checks whether a number is prime: only divisible by 1 and itself.
public class PrimeNumber {
    // main is where the program starts.
    public static void main(String[] args) {
        // The number we want to test.
        int n = 4;
        // Print true or false.
        System.out.println(isPrime(n));

    // End of the method main.
    }

    // boolean means the answer is true or false.
    static boolean isPrime(int n) {
        // Is it 1 or less?
        if (n <= 1) {
            // Those are not prime.
            return false;
        // End of the if block.
        }
        // Is it 2 or 3?
        if (n <= 3) {
            // Those are prime.
            return true;
        // End of the if block.
        }
        // Does 2 or 3 divide it? (% gives the remainder)
        if (n % 2 == 0 || n % 3 == 0) {
            // Then it is not prime.
            return false;
        // End of the if block.
        }
        // A loop repeats code: try divisors 5, 11, 17... up to the square root (i <= n / i).
        for (int i = 5; i <= n / i; i += 6) {
            // Check i and i + 2; other numbers are already covered by 2 and 3.
            if (n % i == 0 || n % (i + 2) == 0) {
                // Found a divisor: not prime.
                return false;
            // End of the if block.
            }
        // End of the loop.
        }
        // No divisor found: prime.
        return true;
    // End of the method isPrime.
    }

// End of the class PrimeNumber.
}
