package scaler.medium;

import java.util.Arrays;

public class EvenNumberInRange {
    public static void main(String[] args) {

        int[] arr = { 1, 2, 3, 4, 5 };
        int[][] queries = { { 0, 2 }, { 2, 4 }, { 1, 4 } };
        System.out.println(Arrays.toString(getEvenNumberRange(arr, queries)));


    }

    static int[] getEvenNumberRange(int[] arr, int[][] queries) {
        if (arr == null || queries == null)
            return new int[0];

        int n = arr.length;
        int[] prefixArr = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            prefixArr[i] = prefixArr[i - 1] + (arr[i-1] % 2 == 0 ? 1 : 0);
        }
        System.out.println(Arrays.toString(prefixArr));

        int [] result = new int[queries.length];

        for(int i=0; i< queries.length; i++){
            int left = queries[i][0];
            int right = queries[i][1];
            result[i]= prefixArr[right+1]+ prefixArr[left];

        }

        return result;

    }
}
