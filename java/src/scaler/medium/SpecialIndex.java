package scaler.medium;

public class SpecialIndex {
    public static void main(String[] args) {
        int[] arr = { 2, 1, 6, 4 };
        System.out.println(getSpecialIndexCount(arr));
        System.out.println(getSpecialIndex(arr));
    }

    static int getSpecialIndexCount(int[] arr) {
        if (arr == null || arr.length == 0)
            return 0;
        int n = arr.length;

        int leftEven = 0;
        int leftOdd = 0;
        int rightEven = 0;
        int rightOdd = 0;
        int count = 0;

        for (int i = 0; i < n; i++) {
            if (i % 2 == 0) {
                rightEven += arr[i];
            } else {
                rightOdd += arr[i];
            }
        }
        for (int i = 0; i < n; i++) {
            if (i % 2 == 0) {
                rightEven = rightEven - arr[i];
            } else {
                rightOdd = rightOdd - arr[i];
            }
            int newEven = leftEven + rightOdd;
            int newOdd = leftOdd + rightEven;
            if (newEven == newOdd)
                count = +1;
            if (i % 2 == 0) {
                leftEven += arr[i];
            } else {
                leftOdd += arr[i];
            }
        }
        return count;
    }

    static int getSpecialIndex(int[] arr) {

        if (arr == null || arr.length == 0)
            return 0;
        int leftEven = 0;
        int leftOdd = 0;
        int rightEven = 0;
        int rightOdd = 0;
        int count = 0;
        int N = arr.length;
        for (int i = 0; i < N; i++) {
            if (i % 2 == 0) {
                rightEven += arr[i];
            } else {
                rightOdd += arr[i];
            }
        }

        for (int i = 0; i < N; i++) {
            if (i % 2 == 0) {
                rightEven -= arr[i];
            } else {
                rightOdd -= arr[i];
            }
            int newEven = leftEven + rightOdd;
            int newOdd = leftOdd + rightEven;
            if (newEven == newOdd)
                count += 1;

            if (i % 2 == 0) {
                leftEven += arr[i];
            } else {
                leftOdd += arr[i];
            }
        }
        return count;
    }
}