// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// A class (blueprint) that finds the best profit from buying and later selling once.
public class SellStock {
    // The program starts here.
    public static void main(String[] args) {
        // Sample prices, one per day, in an array (a row of numbers).
        int [] arr = {1, 4, 5, 2, 4};
        // Print the best profit.
        System.out.println(maxProfit(arr));
        
    // End of the method main.
    }

    // Work out the biggest profit.
    static int maxProfit(int[] arr) {
        // If there are no prices...
        if (arr == null || arr.length == 0)
            // ...the profit is 0.
            return 0;

        // The cheapest price seen so far.
        int minPrice = arr[0];
        // The best profit seen so far.
        int maxProfit = 0;
        // Look at each day's price (a loop repeats steps).
        for (int value : arr) {
            // Is this price cheaper than the cheapest?
            if (value < minPrice) {
                // Remember it as the new cheapest.
                minPrice = value;
            // Otherwise...
            } else {
                // ...see if selling today beats the best profit.
                maxProfit = Math.max(maxProfit, value - minPrice);
            // End of the else block.
            }
        // End of the loop.
        }
        // Return the best profit.
        return maxProfit;

    // End of the method maxProfit.
    }
// End of the class SellStock.
}
