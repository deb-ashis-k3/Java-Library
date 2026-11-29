package scaler.easy;

public class SellStock {
    public static void main(String[] args) {
        int [] arr = {1, 4, 5, 2, 4};
        System.out.println(maxProfit(arr));
        
    }

    static int maxProfit(int[] arr) {
        if (arr == null || arr.length == 0)
            return 0;

        int minPrice = arr[0];
        int maxProfit = 0;
        for (int value : arr) {
            if (value < minPrice) {
                minPrice = value;
            } else {
                maxProfit = Math.max(maxProfit, value - minPrice);
            }
        }
        return maxProfit;

    }
}
