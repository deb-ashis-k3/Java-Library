// This file lives in the folder (package) called scaler.easy.
package scaler.easy;

// This program counts the pairs where the first letter appears before the second letter in a word.
public class SpecialSubsequences {
    // main is where the program starts running.
    public static void main(String[] args) {
        // The word (a string is a row of letters) we will search.
        String str = "GABG";
        // The letter that must come first.
        char seq1 = 'A';
        // The letter that must come later.
        char seq2 = 'G';

        // Count the pairs and print the number.
        System.out.println(countSubsequences(str, seq1, seq2));
    // End of the method main.
    }

    // Takes the word and the two letters, and gives back how many pairs there are (long holds very big whole numbers).
    static long countSubsequences(String str, char seq1, char seq2) {

        // If there is no word, or it has no letters...
        if (str == null || str.length() == 0)
            // ...there are no pairs.
            return 0;

        // How many first letters we have passed so far.
        long count = 0;
        // How many pairs we have found so far.
        long totalCount = 0;

        // A loop: look at each letter (char) of the word from left to right.
        for (char value : str.toCharArray()) {
            // Is this the second letter? It is checked first, so a letter never pairs with itself.
            if (value == seq2) {
                // This second letter makes a new pair with every first letter seen before it.
                totalCount += count;
            // End of the if block.
            }
            // Is this the first letter? (Both checks can be true when the two letters are the same.)
            if (value == seq1) {
                // Remember that we saw one more.
                count++;
            // End of the if block.
            }
        // End of the loop.
        }
        // Give back the number of pairs.
        return totalCount;

    // End of the method countSubsequences.
    }
// End of the class SpecialSubsequences.
}
