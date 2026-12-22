package edu.meredith.cs301.greedy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Frequency counter which can count occurrences for a single character or
 *    of total occurences (individually) from characters of a set.
 * The 
 */
public class CharFreqElement implements Comparable<CharFreqElement> {
    final private Character[] chars;
    private int freq;

    // The bit encoding for the node - computed after all nodes have been
    //    placed in the tree.
    // For individual characters, this will be the encoding of the character.
    // For sets of characters, it will be the common prefix which they share.
    //   (and length zero for the root node)
    final private ArrayList<Boolean> encoding;

    /**
     * Create a counter representing the first time we see a character.
     * @param c
     */
    public CharFreqElement(Character c) {
        this(c, 1);
    }

    /**
     * Create a counter given a single character and its frequency so far.
     * @param c the single character we aree counting
     * @param freq observed frequency of that character
     */
    public CharFreqElement(Character c, int freq) {
        this.chars = new Character[1];
        this.chars[0] = c;
        this.freq = freq;
        this.encoding = new ArrayList<>();
    }

    /**
     * Create counter of multiple characters from two existing counters.
     * The caller is responsible for ensuring that the two sets are 
     *   disjoint (have no common characters).
     */
    public CharFreqElement(CharFreqElement a, CharFreqElement b) {
        int newLen = a.chars.length + b.chars.length;
        this.chars = Arrays.copyOf(a.chars, newLen);
        for (int i=0; i<b.chars.length; i++) {
            this.chars[a.chars.length+i] = b.chars[i];
        }
        this.freq = a.getFreq() + b.getFreq();
        this.encoding = new ArrayList<>();
    }

    /**
     * Get the set of characters that we are counting.
     * @return
     */
    public Character[] getChars() {
        return chars;
    }

    /**
     * Define the encoding for this character.
     * @return
     */
    public void setEncoding(Collection<Boolean> bits) {
        if (this.encoding.size()>0)
           throw new IllegalStateException(String.format("The encoding for '%s' has already be set", this.toString()));
        this.encoding.addAll(bits);
    }

    /**
     * Get the combined frequency for the individual characters from
     *   this counter's character set.
     * @return total frequency 
     */
    public int getFreq() {
        return freq;
    }

    /**
     * Get the encoding of this node.
     *   For single-character nodes this will be the encoding of the character.
     *   For multi-character nodes it will be the common prefix among all their encodings.
     * @return node encoding
     */
    public ArrayList<Boolean> getEncoding() {
        return this.encoding;
    }

    /**
     * Increment the frequency of a set.
     * Use this, when another instance of the set is encountered.
     */
    public void incFreq() {
        this.freq++;
    }

    /**
     * Order instances by increasing frequency.
     */
    @Override
    public int compareTo(CharFreqElement other) {
        int myFreq = this.getFreq();
        int otherFreq = other.getFreq();
        if (myFreq<otherFreq) return -1;
        else if (myFreq==otherFreq) return 0;
        else return 1;
    }

    @Override
    public String toString() {
        return "CharFreqElement [chars=" + Arrays.toString(chars) + ", freq=" + freq + ", encoding=" + encoding + "]";
    }

}
