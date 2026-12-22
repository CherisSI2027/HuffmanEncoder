package edu.meredith.cs301.greedy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.datastructures.LinkedBinaryTree;
import net.datastructures.Position;

/**
 * Tests for the Huffman encoding class and for collections that it uses.
 */
public class HuffmanTests {

    // Example from DSAJ Ch13 Greedy Algorithms Powerpoint slides 4-5.
    final String ENC1_TEXT = "abracadabra";  
    // Example from DSAJ Textbook Ch13 - Figure 13.4.1
    final String ENC2_TEXT = "a fast runner need never be afraid of the dark";

    private LinkedBinaryTree<String> t;
    private PriorityQueue<String> pqAlphabetic;
    private PriorityQueue<String> pqLen;
    private HuffmanEncoder enc1;
    private HuffmanEncoder enc2;

    @BeforeEach
    /**
     * Set up complex objects for use in any tests.
     */
    public void setUp() {
        // Fixture for binary tree tests.
        t = new LinkedBinaryTree<>();

        // Fixtures for priority queue tests.
        Comparator<String> alphabetic = Comparator.naturalOrder();
        Comparator<String> reverseAlphabetic = alphabetic.reversed();
        pqAlphabetic = new PriorityQueue<>(reverseAlphabetic);

        // Use the Java 9 functional interface to compare strings by length
        Comparator<String> compareLen = (str1, str2) -> (str1.length() - str2.length());
        pqLen = new PriorityQueue<>(compareLen);

        // Fixtures for the Huffman encoding/decoding tests.
        // DONE: uncommented these two as the constructor is fully implemented.
        enc1 = new HuffmanEncoder(ENC1_TEXT);
        enc2 = new HuffmanEncoder(ENC2_TEXT);
    }

    @AfterEach
    /**
     * Clean up complex objects after each test.
     */
    public void tearDown() {
        t = null;
        pqAlphabetic = null;
        pqLen = null;
        enc1 = null;
        enc2 = null;
    }

    /**
     * Exercise the LinkedBinaryTree collection from DSAJ.
     */
    @Test
    public void treePrimitives() {
        Position<String> levA = t.addRoot("A1");
        Position<String> levBLeft = t.addLeft(levA, "B1");
        Position<String> levBRight = t.addRight(levA, "B2");

        // Add three more nodes.
        // DONE: student implemented this.
        Position<String> levCMostLeft = t.addLeft(levBLeft, "C1");
        Position<String> levCRight = t.addRight(levBLeft, "C2");
        Position<String> levCLeft = t.addLeft(levBRight, "C3");
        // END student code

        assertEquals(6, t.size(), "tree size");
        assertEquals("B1", t.left(t.root()).getElement(), "l child of root" );
        assertTrue(t.isInternal(levBRight),"one child, still interior");

        // Six more (distinct) assertions.
        // DONE: student implements this.
        assertEquals("C2", t.sibling(levCMostLeft).getElement(), "C2 is a sibling to C1.");
        assertEquals(2, t.depth(levCRight), "Tree has 2 levels down from the root." );
        assertTrue(t.isExternal(levCLeft),"zero children, external node(leaf)");
        assertEquals("A1", t.parent(levBRight).getElement());
        assertEquals(2, t.numChildren(levA),"two direct children of root");
        assertEquals("C2", t.right(levBLeft).getElement());
        // END student code

    }

    @Test
    /**
     * Some basic tests of priority queues with comparators.
     */
    public void priorityQueuePrimitives() {
        // Add the 10 words of "a fast runner ..." to each priority queue.
        String[] wordList = ENC2_TEXT.split(" ");
        for (String word : wordList) {
            pqAlphabetic.add(word);
            pqLen.add(word);
        }

        // Test that we retrieve them in reverse alphabetic order.
        String prior = "zzzzzzz"; // Greater than all English words
        System.out.println("\nWords alphabetized(descending): ");
        int counter = 0;
        while (!pqAlphabetic.isEmpty()) {
            String cur = pqAlphabetic.remove();
            counter++;
            System.out.println(cur);
            // Check descending alphabetization using String natural order
            assertTrue(prior.compareTo(cur)>=0);
            prior = cur;
        }
        assertEquals(wordList.length, counter);

        // Test the word-length ordered queue.

        // get shortest word without removing it.
        System.out.println("\nWords by length:");
        assertEquals("a", pqLen.peek());
        assertEquals(wordList.length, pqLen.size());

        // Remove and check all elements in priority queue (similar to previous)
        // DONE: student implemented this.
        // Test that we retrieve them in reverse numeric order.
        int least = -1; // Less chars than any English words 
        System.out.println("\nWords ordered by character count(ascending): ");
        int counter2 = 0;
        while (!pqLen.isEmpty()) {
            String cur2 = pqLen.remove();
            counter2++;
            System.out.println(cur2);
            // Check descending char count using Numeric natural order
            assertTrue(least <= cur2.length());
            least = cur2.length();
        }

        // END student code

        assertEquals(wordList.length, counter);

    }

    @Test
    // DONE: Enable attempted. Test failed and travels up to previous two(2) test.
    /**
     * Test encoding/decoding of "abracadabra"
     */
    public void abracadabra() {
        System.out.println(enc1.dumpEncoding());

        // Check that we saved the text correctly.
        assertEquals(ENC1_TEXT, enc1.getText());

        // Encode the original text.
        ArrayList<Boolean> bits = enc1.encode(enc1.getText());
        // Print an analysis of the encoded string.
        ArrayList<Integer> offsets = enc1.getFollowingOffsets(enc1.getText());
        System.out.println(enc1.analyzeEncoding(ENC1_TEXT, bits, offsets));

        // Decode the bit string back into text.
        String decoded = enc1.decode(bits);
        assertEquals(ENC1_TEXT, decoded);
    }


    @Test
    /**
     * Test encoding/decoding of the "fast runner ..." text.
     */
    public void fastRunner() {
        System.out.println(enc2.dumpEncoding());

        // Encode, decode, dump, decode and check - similar to above.
        // DONE: student implemented this and enabled the test.
        System.out.println(enc2.dumpEncoding());

        // Check that we saved the text correctly.
        assertEquals(ENC2_TEXT, enc2.getText());

        // Encode the original text.
        ArrayList<Boolean> bits2 = enc2.encode(enc2.getText());
        // Print an analysis of the encoded string.
        ArrayList<Integer> offsets2 = enc2.getFollowingOffsets(enc2.getText());
        System.out.println(enc2.analyzeEncoding(ENC2_TEXT, bits2, offsets2));

        // Decode the bit string back into text.
        String decoded2 = enc2.decode(bits2);
        assertEquals(ENC2_TEXT, decoded2);

        // END student code
    }

}
