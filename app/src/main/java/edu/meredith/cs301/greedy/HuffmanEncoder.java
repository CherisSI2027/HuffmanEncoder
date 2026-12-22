package edu.meredith.cs301.greedy;

import java.util.ArrayList;
import java.util.PriorityQueue;

import net.datastructures.LinkedBinaryTree;
import net.datastructures.Position;

/**
 * Create a Huffman encoding based on a given text.
 */
public class HuffmanEncoder {

    // the original text used to create the code.
    final private String text;

    // a comparator based on character (or character set) frequency
    final private CharFreqComparator comparator;

    // provides a slot for each of the 64K characters in the basic multi-lingual plane
    // characters not encountered (most of them) will be left null.
    // (A map would be more efficient, but we haven't studied maps yet.)
    // Note: when accessing elements by array index, make sure to use an *int* for the index variable.
    final private CharFreqElement[] characters = new CharFreqElement[(int)Character.MAX_VALUE + 1]; 

    // a binary tree that describes the Huffman code
    final private LinkedBinaryTree<CharFreqElement> encodingTree;

    /**
     * Create an encoder/decoder instance for the Huffman code
     *   based on (the character frequencies of) a given text.
     * Other strings can be encoded/decoded, but they must not
     *   use characters that were not in the original text.
     * 
     * @param text reference text which provides character frequencies.
     */
    public HuffmanEncoder(String text) {
        this.text = text;
        this.comparator = new CharFreqComparator();

        // Create CharFreqElement objects that individually count the characters appearing in the text.
        // The elements for characters which don't appear will remain null.
        // DONE: student implemented this.
        for (int i = 0; i < text.length(); i++) 
        {
           char c = text.charAt(i);
           CharFreqElement cfe = this.characters[(int)c];
           if (cfe == null)
           {
                cfe = new CharFreqElement(c);
                this.characters[(int)c] = cfe;
           }
           else
                cfe.incFreq(); 
        } 
        // END student code

        // Build the encoding as a binary tree using the Huffman algorithm.
        this.encodingTree = buildEncodingTree();

        // record the encoding for each node starting at root - which will have an empty encoding.
        computeEncodings(this.encodingTree.root(), new ArrayList<Boolean>(0));
    }


    /**
     * Fetch the text that was originally used to build the encoding.
     * @return original text string
     */
    public String getText() {
        return text;
    }
    
    // Implement the Huffman algorithm to compute the encoding.
    private LinkedBinaryTree<CharFreqElement> buildEncodingTree() {

        // We use a priority-queue ordered on increasing frequency
        final PriorityQueue<LinkedBinaryTree<CharFreqElement>> buildQ = new PriorityQueue<>(this.comparator);

        // The Huffman algorithm.

        // (1) Enqueue individual character frequencies as single-node trees.
        // DONE: student implemented this.
        for (CharFreqElement n : this.characters)
        {
            if (n != null)
            {
                LinkedBinaryTree<CharFreqElement> treeNode = new LinkedBinaryTree<CharFreqElement>();
                treeNode.addRoot(n);
                buildQ.add(treeNode);
            }
            
        }
        // END student code

        // (2) Keep combining lowest freq trees until only one tree left
        // DONE: student implemented this.
        while (buildQ.size() > 1)
        {
            LinkedBinaryTree<CharFreqElement> tree1 = buildQ.remove();
            LinkedBinaryTree<CharFreqElement> tree2 = buildQ.remove();
            CharFreqElement comboNodes = new CharFreqElement(tree1.root().getElement(), tree2.root().getElement());
            LinkedBinaryTree<CharFreqElement> newT = new LinkedBinaryTree<CharFreqElement>();
            newT.addRoot(comboNodes);
            newT.attach(newT.root(), tree1, tree2);
            buildQ.add(newT);
        }
        // END student code

        // Remove and return the single tree that is left.
        return buildQ.remove();
    }

    /**
     * Recursively traverse the encoding tree - saving encodings in the element at each position.
     * 
     * @param subtree position in tree from which to start
     * @param prefix boolean for bits implied by path down the overal tree to this starting point
     */
    private void computeEncodings(Position<CharFreqElement> subtree, ArrayList<Boolean> prefix) {
        CharFreqElement cur = subtree.getElement();

        // The CharFreqElement at the current position should be encoded using the given prefix.
        // Left and right children are handled by recursive calls with false (0 binary digit) and true (1 binary
        //    digit) respectively added to the prefix..
    
        // DONE: student implemented this.
        cur.setEncoding(prefix);
        Position<CharFreqElement> leftPosition = this.encodingTree.left(subtree);
        Position<CharFreqElement> rightPosition = this.encodingTree.right(subtree);
        if (leftPosition != null)
        {
            ArrayList<Boolean> newPrefix = new ArrayList<>(prefix);
            newPrefix.add(false);
            computeEncodings(leftPosition, newPrefix);
        }
        if (rightPosition != null)
        {
            ArrayList<Boolean> newPrefix = new ArrayList<>(prefix);
            newPrefix.add(true);
            computeEncodings(rightPosition, newPrefix);
        }
        // END student code
    }

    /**
     * Return Huffman code for a text
     * 
     * @param text
     * @return the text encoded as a sequence of booleans
     */
    public ArrayList<Boolean> encode(String text) {
        ArrayList<Boolean> result = new ArrayList<>();
        // Create a sequence of encodings of each character in the input text
        // Use the single character overload of the encode() routine to handle each character.

        // DONE: student implemented this.
        for (int c = 0; c < text.length(); c++)
        {
            ArrayList<Boolean> parResult = new ArrayList<>(encode(text.charAt(c)));
            result.addAll(parResult);
        }
        // END student code

        return result;
    }

    /**
     * Return Huffman code for a single character
     * 
     * @param c
     * @return the character encoded as a sequence of booleans
     */
    public ArrayList<Boolean> encode(char c) {
        ArrayList<Boolean> result;

        // Look up the encoding for the given character

        // DONE: student implemented this.
        result = this.characters[(int)c].getEncoding();
        // END student code

        return result;
    }

    /**
     * Return an array giving bit offset after all bits of each encoded character.
     * This is a diagnostic routine for analyzing the encoded bit string.
     * 
     * @param text
     * @return  an array of integers giving the bit offsets <em>following</em> each character
     */
    public ArrayList<Integer> getFollowingOffsets(String text) {
        ArrayList<Integer> result = new ArrayList<>(text.length());
        int currOffset = 0;
        for (int i=0; i<text.length(); i++) {
            int currLen = this.encode(text.charAt(i)).size(); 
            int nextOffset =  currOffset+currLen;
            result.add(i, nextOffset);
            currOffset = nextOffset;
        }
        return result;
    }

    /**
     * A diagnostic routine for analyzing the encoded bit string.
     * 
     * @param text
     * @return  an array of integers giving the bit offset of each char in original string
     */
    public String analyzeEncoding(String text,
                                  ArrayList<Boolean> bits,
                                  ArrayList<Integer>offsets) {
        StringBuilder textBuilder = new StringBuilder();
        StringBuilder binaryBuilder = new StringBuilder();
        StringBuilder combinedBuilder = new StringBuilder();

        int currOffset = 0;
        int col = 0;
        for (int i=0; i<text.length(); i++) {
            int nextOffset = offsets.get(i);
            int nBits = nextOffset - currOffset;

            textBuilder.append(text.charAt(i));
            // we used 1 col for the character.
            // Provide spaces for cols of remaining bits.
            for (int pad=0; pad<nBits-1; pad++) {
                textBuilder.append(' ');
            }
            for (int b=0; b<nBits; b++) {
                boolean currBit = bits.get(currOffset+b);
                binaryBuilder.append(currBit ? '1':'0');
            }
            col += nBits;
            currOffset = nextOffset;

            if (col<70 && i!=(text.length()-1)) {
                // Leave one column of space between bits for each character
                textBuilder.append(' ');
                binaryBuilder.append(' ');
                col++;
            }
            else {
                // end of a line due to length or due to completed listing.
                // Complete these two lines and start on new ones.
                textBuilder.append('\n');
                binaryBuilder.append('\n');
                combinedBuilder.append(textBuilder).append(binaryBuilder);
                textBuilder = new StringBuilder();
                binaryBuilder = new StringBuilder();
                col = 0;
            }

        }
        combinedBuilder.append('\n');
        return combinedBuilder.toString();
    }

    /**
     * A diagnostic which shows encodings for all supported characters
     * 
     * @return  A multi-line string listing of the encoding dictionary
     */
    public String dumpEncoding() {
        StringBuilder lines = new StringBuilder();
        StringBuilder heading = new StringBuilder();
        int maxWidth = 0;

        // First traverse all characters and build lines such as:
        // a [         5]: 0
        // b [         2]: 10
        // c [         1]: 1110

        // For technical reasons (wraparound of addition from 65535 to 0), we can't
        //   use a char variable as the loop index. But we can interchange between
        //   char and int with a cast.
        for (int i=0; i<this.characters.length; i++) {
            char c = (char) i;

           // DONE: student implemented this.
          if (this.characters[(int)c] != null)
          {
             Character curChar = this.characters[(int)c].getChars()[0];
             int curFreq = this.characters[(int)c].getFreq();
             ArrayList<Boolean> curCodeWord = this.characters[(int)c].getEncoding();
             String dumpedCode1 = String.format("%c [%d]: ", curChar, curFreq);
             lines.append(dumpedCode1);
            for (Boolean b : curCodeWord)
            {
                lines.append(b ? "1" : "0");
            }
            lines.append("\n");
          }
           // END student code
        }

        lines.append("== end of dictionary ===\n\n");

        // Now build heading use max bit width
        heading.append("\nHuffman encoding dictionary");
        if (this.getText().length()<80) {
            heading.append(" for [");
            heading.append(this.getText());
            heading.append(']');
        }
        heading.append('\n');
        heading.append("C [   freq   ] Bits\n");
        heading.append("===================");
        for (int w=0; w<maxWidth; w++) {
            heading.append('=');
        }
        heading.append('\n');

        return heading.append(lines).toString();
    }

    /**
     * Decode a bit string to reconstruct a text
     * @param bits the input bit string as a boolean array
     * @return the text that was encoded by the given bit string
     */
    public String decode(ArrayList<Boolean> bits) {
        StringBuilder result = new StringBuilder();  // Concatenate characters as we go.
        int pos = 0;  // Index within the overall bit string.

        // Each iteration of this (outer) loop should scans enough bits to process one character.
        while (pos<bits.size()) {

            // Scan bits to find the next character.
            // Start at the root of the encoding tree.
            Position<CharFreqElement> cur = this.encodingTree.root();

            // Write an inner loop that descends until we have reached a leaf node in the tree.
            // Each bit will tell us whether to go left or right on internal nodes.

            // DONE: student implemented this.
            while (!this.encodingTree.isExternal(cur))
            {
                if (bits.get(pos) == true)
                    cur = this.encodingTree.right(cur);
                else
                    cur = this.encodingTree.left(cur);

                pos++;

            }
            // END student code

            // Once we find a leaf node - we have decoded the character.
            // Elements in leaf nodes represent only one character and so have a charList length of 1.
            // Append that one character to the resultant string.
            // ( Note that an array containing only one character is still an array. )

            // DONE: student implemented this.
            Character[] decodedChar = cur.getElement().getChars();
            result.append(decodedChar[0]);
            // END student code


        }
        return result.toString();
    }

    @Override
    public String toString() {
        return "HuffmanEncoder [text=" + text + ", encodingTree="
                + encodingTree + "]";
    }

}
