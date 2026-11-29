package scaler.medium;

import java.util.Arrays;

public class SumOfOddIndexEleInRange {
    public static void main(String[] args) {
        int[] arr = { 2, 8, 3, 9, 15 };
        int[][] queries = { { 1, 4 }, { 0, 2 }, { 2, 3 } };
        System.out.println(Arrays.toString(sumOfOddIndexedElements(arr, queries)));
    }

    static int[] sumOfOddIndexedElements(int[] arr, int[][] queries) {
        if (arr == null || arr.length == 0)
            return new int[0];

        int N = arr.length;
        int[] prefixArr = new int[N + 1];
        int[] response = new int[queries.length];

        for (int i = 1; i <= N; i++) {
            int idx =i-1;
            prefixArr[i] = (idx % 2 != 0) ? prefixArr[idx] + arr[idx] : prefixArr[idx];
        }
        System.out.println(Arrays.toString(prefixArr));

        for (int i = 0; i < queries.length; i++) {
            int left = queries[i][0];
            int right = queries[i][1];
            response[i] = prefixArr[right + 1] - prefixArr[left];
        }
        return response;
    }

}
