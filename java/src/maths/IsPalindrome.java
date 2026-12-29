package maths;

import dsa.StringBuilder;

public class IsPalindrome {
    public static void main(String[] args) {

        int n = 1223221;
        System.out.println(new IsPalindrome().isPalindrome(n));

        System.out.println(new IsPalindrome().reverse(n));
    }

    public boolean isPalindrome(int x) {
        String s1 = String.valueOf(x);
        String s2 = new StringBuilder(s1).reverse().toString();
        return s1.equals(s2);
    }

    public boolean reverse(int n) {
        if (n < 0 || (n != 0 && n % 10 == 0)) {
            return false;
        }
        int reverseHalf = 0;
        while (n > reverseHalf) {
            reverseHalf = reverseHalf * 10 + n % 10;
            n /= 10;
        }
        return (n == reverseHalf || n == reverseHalf / 10);
    }

    public boolean isPalindrome2(int x) {

        if (x < 0) {
            return false;
        }

        int original = x;
        int reverse = 0;

        while (x > 0) {
            int digit = x % 10;
            reverse = reverse * 10 + digit;
            x = x / 10;
        }

        return original == reverse;
    }
}
