package scaler.medium;

public class ClosestMinAndMax {
    public static void main(String[] args) {
        int[] arr = { 2, 6, 1, 6, 9 };
        System.out.println("count " + getClosestMinAndMaxLength(arr));
        System.out.println("count " + getClosestMinAndMaxLength1(arr));
    }

    static int getClosestMinAndMaxLength(int[] arr) {
        if (arr == null || arr.length == 0)
            return 0;
        int n = arr.length;
        int max = arr[0];
        int min = arr[0];
        for (int value : arr) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        if (max == min)
            return 1;

        int ans = n;

        for (int i = 0; i < n; i++) {
            boolean hasMin = false;
            boolean hasMax = false;
            for (int j = i; j < n; j++) {
                if (arr[j] == min)
                    hasMin = true;
                if (arr[j] == max)
                    hasMax = true;
                if (hasMin && hasMax) {
                    ans = Math.min(ans, j - i + 1);
                    break;
                }
            }
        }
        return ans;
    }

    static int getClosestMinAndMaxLength1(int[] arr) {
        if (arr == null || arr.length == 0)
            return 0;

        int n = arr.length;
        int min = arr[0];
        int max = arr[0];

        for (int value : arr) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        if (min == max)
            return 1;

        int ans = Integer.MAX_VALUE;
        int minIndex = -1;
        int maxIndex = -1;

        for (int i = 0; i < n; i++) {
            if (arr[i] == min) {
                minIndex = i;
                if (maxIndex != -1) {
                    ans = Math.min(ans, i - maxIndex + 1);
                }
            }
            if (arr[i] == max) {
                maxIndex = i;
                if (minIndex != -1) {
                    ans = Math.min(ans, i - minIndex + 1);
                }
            }
        }
        return ans;
    }
}
